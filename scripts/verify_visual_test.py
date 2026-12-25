#!/usr/bin/env python3
import json
import math
import sys
from pathlib import Path

from PIL import Image


def check(condition, message):
    if not condition:
        raise AssertionError(message)


def sample_gui(image, scale, gui_x, gui_y):
    width, height = image.size
    x = int(round((gui_x + 0.5) * scale))
    y = int(round((gui_y + 0.5) * scale))
    x = max(0, min(width - 1, x))
    y = max(0, min(height - 1, y))
    return image.getpixel((x, y))[:3]


def heart_samples(image, record, slot, scale):
    col = slot % 10
    row = slot // 10
    gx = record["baseX"] + col * 8
    gy = record["baseY"] - row * record["rowHeight"]
    offsets = [(2, 3), (3, 3), (4, 3), (2, 4), (3, 4), (4, 4), (3, 5), (4, 5)]
    return [sample_gui(image, scale, gx + ox, gy + oy) for ox, oy in offsets]


def is_purple_heart(rgb):
    r, g, b = rgb
    return b >= 110 and r >= 70 and g <= 80 and b >= r * 1.03 and b >= g * 3


def is_red_heart(rgb):
    r, g, b = rgb
    return r >= 170 and g <= 90 and b <= 90 and r >= b * 2


def heart_is(image, record, slot, scale, predicate):
    samples = heart_samples(image, record, slot, scale)
    hits = sum(1 for rgb in samples if predicate(rgb))
    return hits >= 6, samples


def timer_violet(rgb):
    r, g, b = rgb
    return b >= 110 and b > r * 1.2 and b > g * 1.6


def timer_count_in_row(image, record, scale):
    left = record["timerLeft"]
    y = record["timerY"]
    width = image.size[0]
    x0 = max(0, int((left - 1) * scale))
    x1 = min(width - 1, int((left + 181) * scale))
    fy = int((y + 0.5) * scale)
    fy = max(0, min(image.size[1] - 1, fy))
    count = 0
    for x in range(x0, x1 + 1):
        r, g, b = image.getpixel((x, fy))[:3]
        if timer_violet((r, g, b)):
            count += 1
    return count


def expected_gradient(index, width):
    t = index / (width - 1) if width > 1 else 1.0
    red = int(44.0 + t * (148.0 - 44.0))
    green = int(10.0 + t * (48.0 - 10.0))
    blue = int(78.0 + t * (228.0 - 78.0))
    return red, green, blue


def is_separator(index):
    return (
        index == 89
        or index == 90
        or (index < 89 and index % 10 == 9)
        or (index > 90 and index % 10 == 0)
    )


def close(rgb, expected, tolerance):
    return all(abs(rgb[i] - expected[i]) <= tolerance for i in range(3))


def assert_timer_bar(image, record, scale):
    width = record["timerWidth"]
    check(width > 92, f"timerWidth too small: {width}")
    left = record["timerLeft"]
    y = record["timerY"]
    start = sample_gui(image, scale, left, y)
    check(close(start, (44, 10, 78), 4), f"timer start color {start} expected (44,10,78)")
    for separator in (9, 89, 90):
        if separator < width - 1:
            rgb = sample_gui(image, scale, left + separator, y)
            check(close(rgb, (16, 4, 26), 4),
                  f"timer separator at {separator} color {rgb} expected (16,4,26)")
    body = sample_gui(image, scale, left + width - 2, y)
    check(close(body, expected_gradient(width - 2, width), 4),
          f"timer body color {body} expected {expected_gradient(width - 2, width)}")
    tip = sample_gui(image, scale, left + width - 1, y)
    r, g, b = tip
    check(164 <= r <= 188 and 60 <= g <= 84 and abs(b - 240) <= 4,
          f"timer tip color {tip} outside expected range")
    return {"start": start, "body": body, "tip": tip, "separators": [9, 89, 90]}


def assert_no_timer_bar(image, record, scale):
    count = timer_count_in_row(image, record, scale)
    check(count <= 12, f"baseline/zero-progress timer bar has {count} violet pixels")


def average_region(image, x0, y0, size):
    width, height = image.size
    total_r = total_g = total_b = 0
    count = 0
    for y in range(max(0, y0), min(height, y0 + size)):
        for x in range(max(0, x0), min(width, x0 + size)):
            r, g, b = image.getpixel((x, y))[:3]
            total_r += r
            total_g += g
            total_b += b
            count += 1
    check(count > 0, "empty corner region")
    return total_r / count, total_g / count, total_b / count


def is_overlay_magenta(rgb):
    r, g, b = rgb
    return (
        90 <= r <= 245
        and g <= 150
        and b >= 180
        and (r - g) >= 25
        and (b - r) >= 15
    )


def overlay_counts(image, record, scale, exclude_timer):
    width, height = image.size
    center_x = (record["highlightX"] + 4) * scale
    center_y = (record["highlightY"] + 4) * scale
    radius_gui = record["ringSize0"] / 2.0 + 12.0 if record["ringSize0"] > 0 else 110.0
    radius = radius_gui * scale
    timer_top = (record["timerY"] - 1) * scale
    timer_bottom = (record["timerY"] + 3) * scale
    near_limit = 12.0 * scale
    far_min = 25.0 * scale
    near = 0
    far = 0
    total = 0
    for y in range(max(0, int(center_y - radius)), min(height, int(center_y + radius) + 1)):
        if exclude_timer and timer_top <= y <= timer_bottom:
            continue
        for x in range(max(0, int(center_x - radius)), min(width, int(center_x + radius) + 1)):
            dx = x - center_x
            dy = y - center_y
            distance_sq = dx * dx + dy * dy
            if distance_sq > radius * radius:
                continue
            r, g, b = image.getpixel((x, y))[:3]
            if not is_overlay_magenta((r, g, b)):
                continue
            total += 1
            if distance_sq <= near_limit * near_limit:
                near += 1
            if distance_sq >= far_min * far_min:
                far += 1
    return total, near, far


def verify(loader, out_dir):
    out_path = Path(out_dir)
    result_file = out_path / "result.json"
    check(result_file.is_file(), f"missing result.json at {result_file}")
    result = json.loads(result_file.read_text())
    check(result.get("loader") == loader, f"result loader {result.get('loader')} != {loader}")
    check(result.get("success") is True, f"driver reported failure: {result.get('error')}")
    scenarios = result.get("scenarios", [])
    check(len(scenarios) == 4, f"expected 4 scenarios, got {len(scenarios)}")
    expected_names = ["baseline", "bonus-timer", "gain-overlay", "max-health-modifier"]
    expected_files = [
        "01-baseline.png",
        "02-bonus-timer.png",
        "03-gain-overlay.png",
        "04-max-health-modifier.png",
    ]
    images = {}
    records = {}
    for index, scenario in enumerate(scenarios):
        check(scenario["name"] == expected_names[index],
              f"scenario {index} name {scenario['name']} != {expected_names[index]}")
        check(scenario["file"] == expected_files[index],
              f"scenario {index} file {scenario['file']} != {expected_files[index]}")
        path = out_path / scenario["file"]
        check(path.is_file(), f"missing screenshot {path}")
        size = path.stat().st_size
        check(size > 1000, f"screenshot too small: {path} ({size} bytes)")
        with Image.open(path) as raw:
            check(raw.format == "PNG", f"screenshot not PNG: {path}")
            raw.verify()
        with Image.open(path) as raw:
            raw.load()
            check(raw.width == scenario["width"] and raw.height == scenario["height"],
                  f"size mismatch for {path}: {raw.size} vs {scenario['width']}x{scenario['height']}")
            check(raw.width >= 320 and raw.height >= 240, f"screenshot too small: {path} {raw.size}")
            rgb = raw.convert("RGB")
            images[index] = rgb.copy()
        records[index] = scenario

    for index, scenario in enumerate(scenarios):
        check(scenario["clientMaxHealth"] > 0, f"scenario {index} missing client max health")
        check(abs(scenario["clientHealth"] - scenario["clientMaxHealth"]) <= 0.01,
              f"scenario {index} client health not full: {scenario['clientHealth']}/{scenario['clientMaxHealth']}")
        expected_max = 20.0 + scenario["bonus"] + (1.0 if index == 3 else 0.0)
        check(abs(scenario["clientMaxHealth"] - expected_max) <= 0.01,
              f"scenario {index} max health {scenario['clientMaxHealth']} != {expected_max}")
        expected_hearts = math.ceil(expected_max / 2.0)
        check(scenario["heartCount"] == expected_hearts,
              f"scenario {index} heartCount {scenario['heartCount']} != {expected_hearts}")
        expected_purple_start = (
            math.floor((expected_max - scenario["bonus"]) / 2.0)
            if scenario["bonus"] > 0
            else expected_hearts
        )
        check(scenario["purpleStart"] == expected_purple_start,
              f"scenario {index} purpleStart {scenario['purpleStart']} != {expected_purple_start}")
        check(scenario["purpleEnd"] == expected_hearts,
              f"scenario {index} purpleEnd {scenario['purpleEnd']} != {expected_hearts}")
        check(scenario["hasHighlight"] == (scenario["bonus"] > 0),
              f"scenario {index} highlight flag wrong")

    scale = records[0]["guiScale"]
    for index in range(4):
        check(abs(records[index]["guiScale"] - scale) < 1e-6, f"guiScale drifted in scenario {index}")

    baseline_image = images[0]
    baseline = records[0]
    check(baseline["bonus"] == 0, f"baseline bonus {baseline['bonus']} != 0")
    check(baseline["timerProgress"] <= 0.0001, f"baseline timerProgress {baseline['timerProgress']} != 0")
    check(baseline["timerWidth"] == 0, f"baseline timerWidth {baseline['timerWidth']} != 0")
    for slot in range(baseline["heartCount"]):
        ok, samples = heart_is(baseline_image, baseline, slot, scale, is_red_heart)
        check(ok, f"baseline heart slot {slot} not red: {samples}")
        bad, bad_samples = heart_is(baseline_image, baseline, slot, scale, is_purple_heart)
        check(not bad, f"baseline heart slot {slot} unexpectedly purple: {bad_samples}")
    assert_no_timer_bar(baseline_image, baseline, scale)

    bonus_image = images[1]
    bonus = records[1]
    check(bonus["bonus"] == 5, f"bonus-timer bonus {bonus['bonus']} != 5")
    check(abs(bonus["timerProgress"] - 0.55) <= 0.02,
          f"bonus-timer progress {bonus['timerProgress']} not near 0.55")
    check(bonus["heartCount"] == 13, f"bonus-timer heartCount {bonus['heartCount']} != 13")
    check(bonus["purpleStart"] == 10 and bonus["purpleEnd"] == 13,
          f"bonus-timer purple range {bonus['purpleStart']}..{bonus['purpleEnd']}")
    for slot in (0, 9):
        ok, samples = heart_is(bonus_image, bonus, slot, scale, is_red_heart)
        check(ok, f"bonus-timer normal heart slot {slot} not red: {samples}")
    for slot in (10, 11, 12):
        ok, samples = heart_is(bonus_image, bonus, slot, scale, is_purple_heart)
        check(ok, f"bonus-timer purple heart slot {slot} missing tint: {samples}")
    timer_metrics = assert_timer_bar(bonus_image, bonus, scale)

    overlay_image = images[2]
    overlay = records[2]
    check(overlay["bonus"] == 5, f"gain-overlay bonus {overlay['bonus']} != 5")
    check(abs(overlay["timerProgress"] - 0.55) <= 0.02,
          f"gain-overlay progress {overlay['timerProgress']} not near 0.55")
    check(overlay["overlayAnimating"] is True, "gain-overlay not animating")
    elapsed = overlay["overlayElapsedMs"]
    check(250 <= elapsed <= 800, f"gain-overlay elapsed {elapsed} out of window")
    check(overlay["ringSize0"] > 0 and overlay["ringSize1"] > 0,
          f"gain-overlay rings inactive: {overlay['ringSize0']}, {overlay['ringSize1']}")
    check(overlay["ringAlpha0"] > 0 and overlay["ringAlpha1"] > 0,
          f"gain-overlay ring alpha zero: {overlay['ringAlpha0']}, {overlay['ringAlpha1']}")
    check(overlay["vignetteAlpha"] > 0.1,
          f"gain-overlay vignette alpha {overlay['vignetteAlpha']} too low")
    check(overlay["highlightFade"] > 0.5,
          f"gain-overlay highlight fade {overlay['highlightFade']} too low")

    corner_size = max(12, int(12 * scale))
    corner_positions = [
        (0, 0),
        (overlay_image.width - corner_size, 0),
        (0, overlay_image.height - corner_size),
        (overlay_image.width - corner_size, overlay_image.height - corner_size),
    ]
    corner_deltas = []
    for corner_index, (x0, y0) in enumerate(corner_positions):
        b_rgb = average_region(baseline_image, x0, y0, corner_size)
        o_rgb = average_region(overlay_image, x0, y0, corner_size)
        delta_bg = (o_rgb[2] - o_rgb[1]) - (b_rgb[2] - b_rgb[1])
        delta_rg = (o_rgb[0] - o_rgb[1]) - (b_rgb[0] - b_rgb[1])
        corner_deltas.append((round(delta_bg, 2), round(delta_rg, 2)))
        check(delta_bg > 15.0,
              f"vignette corner {corner_index} blue-green shift {delta_bg:.2f} too small")
        check(delta_rg > 10.0,
              f"vignette corner {corner_index} red-green shift {delta_rg:.2f} too small")

    overlay_total, overlay_near, overlay_far = overlay_counts(overlay_image, overlay, scale, True)
    baseline_total, baseline_near, baseline_far = overlay_counts(baseline_image, overlay, scale, True)
    check(overlay_total >= 1500,
          f"overlay magenta pixels too few: {overlay_total} (baseline {baseline_total})")
    check(overlay_total > baseline_total + 1000,
          f"overlay pixels {overlay_total} not clearly above baseline {baseline_total}")
    check(overlay_near >= 40, f"overlay highlight pixels too few: {overlay_near}")
    check(overlay_far >= 1000,
          f"overlay ring pixels too few: {overlay_far} (baseline far {baseline_far})")

    modifier_image = images[3]
    modifier = records[3]
    check(modifier["bonus"] == 3, f"modifier bonus {modifier['bonus']} != 3")
    check(modifier["timerProgress"] <= 0.0001,
          f"modifier timerProgress {modifier['timerProgress']} != 0")
    check(modifier["timerWidth"] == 0, f"modifier timerWidth {modifier['timerWidth']} != 0")
    check(abs(modifier["clientMaxHealth"] - 24.0) <= 0.01,
          f"modifier max health {modifier['clientMaxHealth']} != 24")
    check(modifier["heartCount"] == 12, f"modifier heartCount {modifier['heartCount']} != 12")
    check(modifier["purpleStart"] == 10 and modifier["purpleEnd"] == 12,
          f"modifier purple range {modifier['purpleStart']}..{modifier['purpleEnd']}")
    for slot in (0, 9):
        ok, samples = heart_is(modifier_image, modifier, slot, scale, is_red_heart)
        check(ok, f"modifier normal heart slot {slot} not red: {samples}")
    for slot in (10, 11):
        ok, samples = heart_is(modifier_image, modifier, slot, scale, is_purple_heart)
        check(ok, f"modifier purple heart slot {slot} missing tint: {samples}")
    for slot in range(10):
        bad, bad_samples = heart_is(modifier_image, modifier, slot, scale, is_purple_heart)
        check(not bad, f"modifier slot {slot} unexpectedly purple: {bad_samples}")
    assert_no_timer_bar(modifier_image, modifier, scale)

    print(
        f"[visual-test] {loader} verified: 4 PNGs {baseline_image.width}x{baseline_image.height}, "
        f"timer={timer_metrics['start']}..{timer_metrics['tip']}, "
        f"corner_shifts={corner_deltas}, "
        f"overlay_pixels total={overlay_total} baseline={baseline_total} "
        f"near={overlay_near} far={overlay_far}"
    )


def main():
    if len(sys.argv) != 3:
        print("usage: verify_visual_test.py <loader> <output-dir>", file=sys.stderr)
        return 2
    loader = sys.argv[1]
    out_dir = sys.argv[2]
    try:
        verify(loader, out_dir)
    except Exception as exception:
        print(f"[visual-test] {loader} VERIFY FAILED: {exception}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
