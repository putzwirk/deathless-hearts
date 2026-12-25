#!/usr/bin/env bash
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

current_java_home="${JAVA_HOME:-}"
JAVA_HOME=""
if [[ -n "$current_java_home" && -x "$current_java_home/bin/java" ]] \
    && "$current_java_home/bin/java" -version 2>&1 | grep -q 'version "25'; then
    JAVA_HOME="$current_java_home"
fi
if [[ -z "$JAVA_HOME" ]]; then
    for candidate in "$HOME/.jdks"/jdk-25* "$HOME/.jdks"/temurin-25* /usr/lib/jvm/java-25-* /usr/lib/jvm/temurin-25*; do
        if [[ -x "$candidate/bin/java" ]]; then
            JAVA_HOME="$candidate"
            break
        fi
    done
fi
if [[ -z "$JAVA_HOME" && -n "$current_java_home" && -x "$current_java_home/bin/java" ]]; then
    JAVA_HOME="$current_java_home"
fi
if [[ -z "$JAVA_HOME" ]]; then
    for candidate in "$HOME/.jdks"/jdk-21* "$HOME/.jdks"/temurin-21* /usr/lib/jvm/java-21-* /usr/lib/jvm/temurin-21*; do
        if [[ -x "$candidate/bin/java" ]]; then
            JAVA_HOME="$candidate"
            break
        fi
    done
fi
if [[ -z "${JAVA_HOME:-}" || ! -x "$JAVA_HOME/bin/java" ]]; then
    echo "[visual-test] Set JAVA_HOME to a JDK 25 installation" >&2
    exit 2
fi
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
export WAYLAND_DISPLAY="${WAYLAND_DISPLAY:-wayland-1}"
export DISPLAY="${DISPLAY:-:0}"
export XDG_RUNTIME_DIR="${XDG_RUNTIME_DIR:-/run/user/$(id -u)}"

LOADERS=("$@")
if [[ ${#LOADERS[@]} -eq 0 ]]; then
    LOADERS=(fabric neoforge)
fi

for loader in "${LOADERS[@]}"; do
    if [[ "$loader" != "fabric" && "$loader" != "neoforge" ]]; then
        echo "usage: $0 [fabric|neoforge ...]" >&2
        exit 2
    fi
done

OUT_ROOT="$ROOT/build/visual-test"
CLIENT_TIMEOUT_MS="${VISUAL_TEST_TIMEOUT_MS:-90000}"
LAUNCH_TIMEOUT_SECONDS="${VISUAL_TEST_LAUNCH_TIMEOUT:-180}"
overall_status=0

for loader in "${LOADERS[@]}"; do
    out="$OUT_ROOT/$loader"
    rm -rf "$out"
    mkdir -p "$out"
    gradle_log="$out/gradle.log"
    timeout_flag="$out/.timed-out"
    task=":$loader:runClient"
    props="-Ddeathless_hearts.visualTest=1 -Ddeathless_hearts.visualTest.out=$out -Ddeathless_hearts.visualTest.loader=$loader -Ddeathless_hearts.visualTest.timeoutMs=$CLIENT_TIMEOUT_MS"

    echo "[visual-test] $loader: running $task"
    setsid env JAVA_TOOL_OPTIONS="$props" "$ROOT/gradlew" "$task" --offline --no-daemon --console=plain >"$gradle_log" 2>&1 &
    pid=$!
    (
        sleep "$LAUNCH_TIMEOUT_SECONDS"
        : > "$timeout_flag"
        kill -TERM -- "-$pid" 2>/dev/null || true
        sleep 3
        kill -KILL -- "-$pid" 2>/dev/null || true
    ) >/dev/null 2>&1 &
    watchdog=$!

    wait "$pid"
    gradle_status=$?
    kill "$watchdog" 2>/dev/null || true
    wait "$watchdog" 2>/dev/null || true

    if [[ -f "$timeout_flag" ]]; then
        kill -KILL -- "-$pid" 2>/dev/null || true
        echo "[visual-test] $loader: TIMEOUT after ${LAUNCH_TIMEOUT_SECONDS}s" >&2
        tail -n 40 "$gradle_log" >&2 || true
        overall_status=1
        continue
    fi

    if [[ ! -f "$out/result.json" ]]; then
        echo "[visual-test] $loader: FAILED without result.json (gradle exit $gradle_status)" >&2
        tail -n 60 "$gradle_log" >&2 || true
        overall_status=1
        continue
    fi

    verify_status=0
    if ! python3 "$ROOT/scripts/verify_visual_test.py" "$loader" "$out"; then
        verify_status=1
    fi

    result_ok="$(python3 -c 'import json,sys; d=json.load(open(sys.argv[1])); print("1" if d.get("success") is True else "0")' "$out/result.json" 2>/dev/null || echo 0)"
    if [[ "$gradle_status" -ne 0 || "$verify_status" -ne 0 || "$result_ok" != "1" ]]; then
        echo "[visual-test] $loader: FAILED (gradle=$gradle_status verify=$verify_status result=$result_ok)" >&2
        grep -E '^\[visual-test\]|Exception|ERROR|Caused by' "$gradle_log" | tail -n 40 >&2 || true
        overall_status=1
        continue
    fi

    echo "[visual-test] $loader: PASS"
    grep -E '^\[visual-test\]' "$gradle_log" | tail -n 15 || true
    echo "[visual-test] $loader: screenshots in $out"
done

if [[ "$overall_status" -eq 0 ]]; then
    echo "[visual-test] ALL PASS"
else
    echo "[visual-test] FAILURES PRESENT" >&2
fi
exit "$overall_status"
