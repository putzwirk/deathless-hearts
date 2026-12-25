package com.putzwirk.deathless_hearts.devtest;

import com.mojang.blaze3d.platform.NativeImage;
import com.putzwirk.deathless_hearts.ClientState;
import com.putzwirk.deathless_hearts.DeathlessHeartsConfig;
import com.putzwirk.deathless_hearts.DeathlessHeartsLogic;
import com.putzwirk.deathless_hearts.GainOverlay;
import com.putzwirk.deathless_hearts.HeartRenderState;
import com.putzwirk.deathless_hearts.HeartsSavedData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class VisualTestDriver {
    private static final String ACTIVE_PROPERTY = "deathless_hearts.visualTest";
    private static final String OUT_PROPERTY = "deathless_hearts.visualTest.out";
    private static final String LOADER_PROPERTY = "deathless_hearts.visualTest.loader";
    private static final String TIMEOUT_PROPERTY = "deathless_hearts.visualTest.timeoutMs";
    private static final String EXISTING_WORLD_NAME = "New World";
    private static final String[] SCENARIO_NAMES = {"baseline", "bonus-timer", "gain-overlay", "max-health-modifier"};
    private static final String[] SCENARIO_FILES = {
            "01-baseline.png", "02-bonus-timer.png", "03-gain-overlay.png", "04-max-health-modifier.png"
    };
    private static final Identifier MODIFIER_ID =
            Identifier.fromNamespaceAndPath("deathless_hearts", "visual_test_modifier");
    private static final long DEFAULT_TIMEOUT_MS = 90_000L;
    private static final int WARMUP_TICKS = 20;
    private static final long OVERLAY_CAPTURE_ELAPSED_MS = 270L;
    private static final long OVERLAY_CAPTURE_LIMIT_MS = 800L;
    private static final long OVERLAY_TARGET_ELAPSED_MS = 380L;
    private static final long OVERLAY_RETRY_MAX_ELAPSED_MS = 520L;
    private static final int PHASE_START = 0;
    private static final int PHASE_WORLD_LIST = 1;
    private static final int PHASE_CREATE_SCREEN = 2;
    private static final int PHASE_WORLD_LOADING = 3;
    private static final int PHASE_WORLD_WARMUP = 4;
    private static final int PHASE_SCENARIO_SETUP = 5;
    private static final int PHASE_SCENARIO_WAIT_SERVER = 6;
    private static final int PHASE_SCENARIO_WAIT_CLIENT = 7;
    private static final int PHASE_SCENARIO_WAIT_OVERLAY = 8;
    private static final int PHASE_CLEANUP = 9;
    private static final int PHASE_FINISHED = 10;
    private static final int PHASE_SCENARIO_WAIT_SCREENSHOT = 11;

    private static boolean initialized;
    private static boolean finished;
    private static Path outDir;
    private static String loaderName = "unknown";
    private static long startWallMs;
    private static long deadlineMs;
    private static long timeoutMs;
    private static int phase = PHASE_START;
    private static int phaseTicks;
    private static int globalTicks;
    private static int scenarioIndex;
    private static int settleTicks;
    private static long settleStartMs;
    private static int warmupTicks;
    private static boolean guiScaleConfigured;
    private static boolean worldCreatedFresh;
    private static boolean visualTestSucceeded;
    private static String errorMessage;
    private static boolean serverTaskSubmitted;
    private static volatile boolean serverTaskDone;
    private static volatile String serverError;
    private static boolean cleanupSubmitted;
    private static ScenarioRecord pendingCapture;
    private static Path pendingCaptureFile;
    private static int pendingCaptureIndex;
    private static volatile boolean pendingCaptureDone;
    private static volatile String pendingCaptureError;
    private static long overlayAttemptRenderMs;
    private static final List<ScenarioRecord> records = new ArrayList<>();

    private VisualTestDriver() {
    }

    public static void tick(Minecraft mc) {
        if (finished) {
            return;
        }
        try {
            if (!initialized) {
                initialize(mc);
            }
            advance(mc);
        } catch (Throwable throwable) {
            fail("exception: " + stackTrace(throwable));
        }
    }

    private static void initialize(Minecraft mc) throws IOException {
        initialized = true;
        startWallMs = System.currentTimeMillis();
        loaderName = System.getProperty(LOADER_PROPERTY, "unknown");
        timeoutMs = parseTimeout(System.getProperty(TIMEOUT_PROPERTY));
        deadlineMs = startWallMs + timeoutMs;
        String configuredOut = System.getProperty(OUT_PROPERTY);
        if (configuredOut == null || configuredOut.isBlank()) {
            outDir = Paths.get("build", "visual-test", loaderName).toAbsolutePath();
        } else {
            outDir = Paths.get(configuredOut).toAbsolutePath();
        }
        Files.createDirectories(outDir);
        for (String fileName : SCENARIO_FILES) {
            Files.deleteIfExists(outDir.resolve(fileName));
        }
        Files.deleteIfExists(outDir.resolve("result.json"));
        if (System.getProperty(ACTIVE_PROPERTY) == null) {
            throw new IllegalStateException("visual test property missing");
        }
        mc.options.pauseOnLostFocus = false;
        mc.options.hideGui = false;
        log("started loader=" + loaderName + " out=" + outDir + " timeoutMs=" + timeoutMs);
    }

    private static long parseTimeout(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_TIMEOUT_MS;
        }
        try {
            long parsed = Long.parseLong(value.trim());
            return parsed > 0L ? parsed : DEFAULT_TIMEOUT_MS;
        } catch (NumberFormatException exception) {
            return DEFAULT_TIMEOUT_MS;
        }
    }

    private static void advance(Minecraft mc) throws Exception {
        if (System.currentTimeMillis() > deadlineMs) {
            throw new IllegalStateException("visual test timeout in phase " + phaseName() + " " + stateSummary(mc));
        }
        globalTicks++;
        phaseTicks++;
        mc.getToastManager().clear();
        if (phase != PHASE_WORLD_WARMUP && phase != PHASE_SCENARIO_WAIT_CLIENT && phase != PHASE_SCENARIO_WAIT_OVERLAY) {
            if (handleBlockingScreen(mc)) {
                return;
            }
        }
        switch (phase) {
            case PHASE_START -> stepStart(mc);
            case PHASE_WORLD_LIST -> stepWorldList(mc);
            case PHASE_CREATE_SCREEN -> stepCreateScreen(mc);
            case PHASE_WORLD_LOADING -> stepWorldLoading(mc);
            case PHASE_WORLD_WARMUP -> stepWorldWarmup(mc);
            case PHASE_SCENARIO_SETUP -> stepScenarioSetup(mc);
            case PHASE_SCENARIO_WAIT_SERVER -> stepScenarioWaitServer(mc);
            case PHASE_SCENARIO_WAIT_CLIENT -> stepScenarioWaitClient(mc);
            case PHASE_SCENARIO_WAIT_OVERLAY -> stepScenarioWaitOverlay(mc);
            case PHASE_SCENARIO_WAIT_SCREENSHOT -> stepScenarioWaitScreenshot(mc);
            case PHASE_CLEANUP -> stepCleanup(mc);
            default -> finishSuccess();
        }
    }

    private static void stepStart(Minecraft mc) {
        Screen screen = mc.screen;
        if (screen instanceof TitleScreen) {
            if (!clickButton(screen, "menu.singleplayer")) {
                throw new IllegalStateException("singleplayer button missing on TitleScreen");
            }
            log("opened singleplayer world list");
            enterPhase(PHASE_WORLD_LIST);
            return;
        }
        if (phaseTicks > 1200) {
            throw new IllegalStateException("timed out waiting for TitleScreen, screen=" + screenName(screen));
        }
    }

    private static void stepWorldList(Minecraft mc) {
        Screen screen = mc.screen;
        if (!(screen instanceof SelectWorldScreen selectScreen)) {
            if (screen instanceof CreateWorldScreen) {
                enterPhase(PHASE_CREATE_SCREEN);
                return;
            }
            if (phaseTicks > 300) {
                throw new IllegalStateException("unexpected screen while waiting for SelectWorldScreen: " + screenName(screen));
            }
            return;
        }
        WorldSelectionList list = findWorldList(selectScreen);
        if (list == null) {
            if (phaseTicks > 200) {
                throw new IllegalStateException("world selection list missing");
            }
            return;
        }
        boolean loading = false;
        WorldSelectionList.WorldListEntry target = null;
        for (WorldSelectionList.Entry entry : list.children()) {
            if (entry instanceof WorldSelectionList.LoadingHeader) {
                loading = true;
                break;
            }
            if (entry instanceof WorldSelectionList.WorldListEntry worldEntry
                    && EXISTING_WORLD_NAME.equals(worldEntry.getLevelName())) {
                target = worldEntry;
                break;
            }
        }
        if (loading) {
            if (phaseTicks > 400) {
                throw new IllegalStateException("world list stayed in loading state");
            }
            return;
        }
        if (target != null) {
            list.setSelected(target);
            log("joining existing world '" + target.getLevelName() + "'");
            target.joinWorld();
            enterPhase(PHASE_WORLD_LOADING);
            return;
        }
        log("world '" + EXISTING_WORLD_NAME + "' not found, opening CreateWorldScreen");
        if (!clickButton(selectScreen, "selectWorld.create")) {
            CreateWorldScreen.openFresh(mc, () -> mc.setScreen(selectScreen));
        }
        worldCreatedFresh = true;
        enterPhase(PHASE_CREATE_SCREEN);
    }

    private static void stepCreateScreen(Minecraft mc) {
        Screen screen = mc.screen;
        if (!(screen instanceof CreateWorldScreen)) {
            if (screen instanceof TitleScreen || screen instanceof SelectWorldScreen) {
                if (phaseTicks > 100) {
                    throw new IllegalStateException("left CreateWorldScreen unexpectedly to " + screenName(screen));
                }
            }
            return;
        }
        if (clickButton(screen, "selectWorld.create")) {
            log("creating fresh world");
            enterPhase(PHASE_WORLD_LOADING);
            return;
        }
        if (phaseTicks > 300) {
            throw new IllegalStateException("create button not available on CreateWorldScreen");
        }
    }

    private static void stepWorldLoading(Minecraft mc) {
        Screen screen = mc.screen;
        if (screen != null) {
            if (screen instanceof SelectWorldScreen && phaseTicks > 40) {
                throw new IllegalStateException("world load returned to SelectWorldScreen");
            }
            if (phaseTicks > 1200) {
                throw new IllegalStateException("timed out waiting for world load, screen=" + screenName(screen));
            }
            return;
        }
        if (mc.level == null || mc.player == null || mc.getConnection() == null || mc.getSingleplayerServer() == null) {
            if (phaseTicks > 1200) {
                throw new IllegalStateException("timed out waiting for integrated server and player, " + stateSummary(mc));
            }
            return;
        }
        log("world loaded, waiting for warmup");
        warmupTicks = 0;
        enterPhase(PHASE_WORLD_WARMUP);
    }

    private static void stepWorldWarmup(Minecraft mc) {
        if (!guiScaleConfigured) {
            mc.options.guiScale().set(3);
            mc.resizeDisplay();
            guiScaleConfigured = true;
            log("guiScale=3 applied");
        }
        if (mc.screen != null) {
            return;
        }
        warmupTicks++;
        if (warmupTicks < WARMUP_TICKS) {
            return;
        }
        scenarioIndex = 0;
        enterPhase(PHASE_SCENARIO_SETUP);
    }

    private static void stepScenarioSetup(Minecraft mc) {
        if (scenarioIndex >= SCENARIO_FILES.length) {
            enterPhase(PHASE_CLEANUP);
            return;
        }
        submitScenarioServer(mc, scenarioIndex);
        settleTicks = 0;
        log("scenario " + (scenarioIndex + 1) + "/" + SCENARIO_FILES.length + " setup " + SCENARIO_NAMES[scenarioIndex]);
        enterPhase(PHASE_SCENARIO_WAIT_SERVER);
    }

    private static void submitScenarioServer(Minecraft mc, int index) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) {
            throw new IllegalStateException("no integrated server or player");
        }
        UUID playerId = mc.player.getUUID();
        int bonus = expectedBonus(index);
        float progress = requestedProgress(index);
        double modifier = modifierAmount(index);
        serverTaskSubmitted = true;
        serverTaskDone = false;
        serverError = null;
        server.execute(() -> {
            try {
                ServerPlayer player = findServerPlayer(server, playerId);
                if (player == null) {
                    throw new IllegalStateException("server player not found");
                }
                DeathlessHeartsConfig config = DeathlessHeartsConfig.get();
                long neededTicks = config.ticksForBonus(bonus);
                if (progress > 0.0F && (neededTicks <= 0L || bonus >= config.maxBonus)) {
                    throw new IllegalStateException("config cannot represent progress: maxBonus=" + config.maxBonus
                            + " neededTicks=" + neededTicks + " bonus=" + bonus);
                }
                long ticks = progress > 0.0F ? (long) Math.floor((double) neededTicks * (double) progress) : 0L;
                player.setInvulnerable(true);
                player.setGameMode(GameType.SURVIVAL);
                player.removeAllEffects();
                player.setAbsorptionAmount(0.0F);
                player.setAirSupply(player.getMaxAirSupply());
                player.clearFire();
                AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
                if (maxHealth == null) {
                    throw new IllegalStateException("player has no max health attribute");
                }
                maxHealth.setBaseValue(20.0D);
                maxHealth.removeModifier(MODIFIER_ID);
                if (modifier > 0.0D) {
                    maxHealth.addTransientModifier(new AttributeModifier(
                            MODIFIER_ID, modifier, AttributeModifier.Operation.ADD_VALUE));
                }
                HeartsSavedData data = HeartsSavedData.get(server);
                HeartsSavedData.Entry entry = data.get(player.getUUID());
                entry.bonus = bonus;
                entry.ticks = ticks;
                entry.pendingBonusTick = Long.MAX_VALUE;
                data.setDirty();
                DeathlessHeartsLogic.onLogin(player);
                player.setHealth(player.getMaxHealth());
                if (Math.abs(player.getHealth() - player.getMaxHealth()) > 0.01F) {
                    throw new IllegalStateException("server health did not reach max: "
                            + player.getHealth() + "/" + player.getMaxHealth());
                }
            } catch (Throwable throwable) {
                serverError = stackTrace(throwable);
            } finally {
                serverTaskDone = true;
            }
        });
    }

    private static ServerPlayer findServerPlayer(IntegratedServer server, UUID playerId) {
        ServerPlayer player = server.getPlayerList().getPlayer(playerId);
        if (player != null) {
            return player;
        }
        for (ServerPlayer candidate : server.getPlayerList().getPlayers()) {
            return candidate;
        }
        return null;
    }

    private static void stepScenarioWaitServer(Minecraft mc) {
        if (!serverTaskDone) {
            if (phaseTicks > 200) {
                throw new IllegalStateException("server task did not finish for " + SCENARIO_NAMES[scenarioIndex]);
            }
            return;
        }
        if (serverError != null) {
            throw new IllegalStateException("server setup failed: " + serverError);
        }
        settleTicks = 0;
        settleStartMs = 0L;
        enterPhase(PHASE_SCENARIO_WAIT_CLIENT);
    }

    private static void stepScenarioWaitClient(Minecraft mc) throws Exception {
        if (!clientStateReady(mc, scenarioIndex)) {
            settleTicks = 0;
            settleStartMs = 0L;
            if (phaseTicks > 400) {
                throw new IllegalStateException("client state did not settle for " + SCENARIO_NAMES[scenarioIndex]
                        + " expected bonus=" + expectedBonus(scenarioIndex)
                        + " maxHealth=" + expectedMaxHealth(scenarioIndex)
                        + " hearts=" + expectedHeartCount(scenarioIndex)
                        + " purple=" + expectedPurpleStart(scenarioIndex) + ".." + expectedHeartCount(scenarioIndex)
                        + " " + stateSummary(mc));
            }
            return;
        }
        long now = System.currentTimeMillis();
        if (settleTicks == 0) {
            settleStartMs = now;
        }
        settleTicks++;
        if (settleTicks < 2 || now - settleStartMs < 100L) {
            return;
        }
        if (scenarioIndex == 2) {
            long interval = Math.max(250L, HeartRenderState.lastRenderMs - HeartRenderState.previousRenderMs);
            GainOverlay.showAt(HeartRenderState.lastRenderMs + interval - OVERLAY_TARGET_ELAPSED_MS);
            overlayAttemptRenderMs = HeartRenderState.lastRenderMs;
            log("triggered gain overlay");
            enterPhase(PHASE_SCENARIO_WAIT_OVERLAY);
            return;
        }
        startCapture(mc, scenarioIndex);
    }

    private static boolean clientStateReady(Minecraft mc, int index) {
        if (mc.screen != null || mc.player == null) {
            return false;
        }
        if (GainOverlay.animating()) {
            return false;
        }
        float expectedMax = expectedMaxHealth(index);
        if (Math.abs(mc.player.getMaxHealth() - expectedMax) > 0.01F) {
            return false;
        }
        if (Math.abs(mc.player.getHealth() - expectedMax) > 0.01F) {
            return false;
        }
        if (mc.player.getAbsorptionAmount() > 0.01F) {
            return false;
        }
        if (ClientState.bonus() != expectedBonus(index)) {
            return false;
        }
        float progress = ClientState.timerProgress();
        float requested = requestedProgress(index);
        if (requested <= 0.0F) {
            if (progress > 0.0001F) {
                return false;
            }
        } else if (Math.abs(progress - requested) > 0.02F) {
            return false;
        }
        int expectedHearts = expectedHeartCount(index);
        int expectedPurpleStart = expectedPurpleStart(index);
        if (HeartRenderState.heartCount != expectedHearts
                || HeartRenderState.purpleStart != expectedPurpleStart
                || HeartRenderState.purpleEnd != expectedHearts
                || HeartRenderState.hasHighlight != (expectedBonus(index) > 0)) {
            return false;
        }
        return HeartRenderState.baseX > 0 && HeartRenderState.baseY > 0 && HeartRenderState.rowHeight > 0;
    }

    private static int expectedHeartCount(int index) {
        return (int) Math.ceil(expectedMaxHealth(index) / 2.0F);
    }

    private static int expectedPurpleStart(int index) {
        int bonus = expectedBonus(index);
        int hearts = expectedHeartCount(index);
        return bonus > 0 ? (int) Math.floor((expectedMaxHealth(index) - bonus) / 2.0F) : hearts;
    }

    private static void stepScenarioWaitOverlay(Minecraft mc) throws Exception {
        if (HeartRenderState.lastRenderMs == overlayAttemptRenderMs) {
            if (phaseTicks > 200) {
                throw new IllegalStateException("timed out waiting for overlay render");
            }
            return;
        }
        long renderTime = HeartRenderState.lastRenderMs;
        long elapsed = GainOverlay.elapsedMs(renderTime);
        if (elapsed >= OVERLAY_CAPTURE_ELAPSED_MS && elapsed <= OVERLAY_RETRY_MAX_ELAPSED_MS) {
            startCapture(mc, 2);
            return;
        }
        if (phaseTicks > 200) {
            throw new IllegalStateException("timed out waiting for overlay elapsed=" + elapsed);
        }
        long interval = Math.max(250L, HeartRenderState.lastRenderMs - HeartRenderState.previousRenderMs);
        GainOverlay.showAt(renderTime + interval - OVERLAY_TARGET_ELAPSED_MS);
        overlayAttemptRenderMs = renderTime;
        log("retimed gain overlay from elapsed=" + elapsed);
    }

    private static void startCapture(Minecraft mc, int index) {
        assertScenarioState(mc, index);
        Path file = outDir.resolve(SCENARIO_FILES[index]);
        ScenarioRecord record = new ScenarioRecord();
        record.name = SCENARIO_NAMES[index];
        record.file = SCENARIO_FILES[index];
        record.guiScale = mc.getWindow().getGuiScale();
        record.guiWidth = mc.getWindow().getGuiScaledWidth();
        record.guiHeight = mc.getWindow().getGuiScaledHeight();
        record.bonus = ClientState.bonus();
        record.timerProgress = ClientState.timerProgress();
        record.clientMaxHealth = mc.player == null ? -1.0F : mc.player.getMaxHealth();
        record.clientHealth = mc.player == null ? -1.0F : mc.player.getHealth();
        record.heartCount = HeartRenderState.heartCount;
        record.purpleStart = HeartRenderState.purpleStart;
        record.purpleEnd = HeartRenderState.purpleEnd;
        record.hasHighlight = HeartRenderState.hasHighlight;
        record.baseX = HeartRenderState.baseX;
        record.baseY = HeartRenderState.baseY;
        record.rowHeight = HeartRenderState.rowHeight;
        record.highlightX = HeartRenderState.highlightX;
        record.highlightY = HeartRenderState.highlightY;
        record.timerLeft = record.guiWidth / 2 - 91 + 1;
        record.timerY = record.guiHeight - 32 + 3 + 4;
        record.timerWidth = record.timerProgress <= 0.0F
                ? 0
                : (int) Math.ceil(180 * Math.min(1.0F, record.timerProgress));
        if (index == 2) {
            long renderTime = HeartRenderState.lastRenderMs;
            record.overlayElapsedMs = GainOverlay.elapsedMs(renderTime);
            record.overlayAnimating = GainOverlay.animating(renderTime);
            record.ringSize0 = GainOverlay.ringSize(0, renderTime);
            record.ringSize1 = GainOverlay.ringSize(1, renderTime);
            record.ringAlpha0 = GainOverlay.ringAlpha(0, renderTime);
            record.ringAlpha1 = GainOverlay.ringAlpha(1, renderTime);
            record.vignetteAlpha = GainOverlay.vignetteAlpha(renderTime);
            record.highlightFade = GainOverlay.highlightFade(renderTime);
        }
        pendingCapture = record;
        pendingCaptureFile = file;
        pendingCaptureIndex = index;
        pendingCaptureDone = false;
        pendingCaptureError = null;
        Screenshot.takeScreenshot(mc.getMainRenderTarget(), image -> {
            try {
                record.width = image.getWidth();
                record.height = image.getHeight();
                if (record.width <= 0 || record.height <= 0) {
                    throw new IllegalStateException("screenshot has invalid size " + record.width + "x" + record.height);
                }
                image.writeToFile(file.toFile());
            } catch (Throwable throwable) {
                pendingCaptureError = stackTrace(throwable);
            } finally {
                image.close();
                pendingCaptureDone = true;
            }
        });
        enterPhase(PHASE_SCENARIO_WAIT_SCREENSHOT);
    }

    private static void stepScenarioWaitScreenshot(Minecraft mc) throws Exception {
        if (pendingCaptureError != null) {
            throw new IllegalStateException("screenshot failed: " + pendingCaptureError);
        }
        if (!pendingCaptureDone) {
            if (phaseTicks > 200) {
                throw new IllegalStateException("screenshot timed out for " + SCENARIO_NAMES[pendingCaptureIndex]);
            }
            return;
        }
        validateScreenshot(pendingCaptureFile);
        ScenarioRecord record = pendingCapture;
        records.add(record);
        if (pendingCaptureIndex == 2) {
            log("captured " + record.file + " overlayElapsedMs=" + record.overlayElapsedMs);
        } else {
            log("captured " + record.file + " " + record.width + "x" + record.height);
        }
        scenarioIndex++;
        enterPhase(PHASE_SCENARIO_SETUP);
    }

    private static void validateScreenshot(Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new IllegalStateException("screenshot missing: " + file);
        }
        long size = Files.size(file);
        if (size <= 100L) {
            throw new IllegalStateException("screenshot too small: " + file + " size=" + size);
        }
        try (InputStream input = Files.newInputStream(file)) {
            byte[] signature = input.readNBytes(8);
            byte[] expected = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
            if (signature.length != expected.length) {
                throw new IllegalStateException("screenshot signature truncated: " + file);
            }
            for (int i = 0; i < expected.length; i++) {
                if (signature[i] != expected[i]) {
                    throw new IllegalStateException("screenshot is not a PNG: " + file);
                }
            }
        }
    }

    private static void assertScenarioState(Minecraft mc, int index) {
        if (mc.player == null || mc.screen != null) {
            throw new IllegalStateException("not in game at capture for " + SCENARIO_NAMES[index] + " " + stateSummary(mc));
        }
        int bonus = expectedBonus(index);
        float progressRequested = requestedProgress(index);
        float progressActual = ClientState.timerProgress();
        float maxHealth = expectedMaxHealth(index);
        check(ClientState.bonus() == bonus,
                "ClientState.bonus expected " + bonus + " got " + ClientState.bonus());
        if (progressRequested <= 0.0F) {
            check(progressActual <= 0.0001F, "ClientState.timerProgress expected 0 got " + progressActual);
        } else {
            check(Math.abs(progressActual - progressRequested) <= 0.02F,
                    "ClientState.timerProgress expected " + progressRequested + " got " + progressActual);
        }
        check(Math.abs(mc.player.getMaxHealth() - maxHealth) <= 0.01F,
                "client max health expected " + maxHealth + " got " + mc.player.getMaxHealth());
        check(Math.abs(mc.player.getHealth() - maxHealth) <= 0.01F,
                "client health expected " + maxHealth + " got " + mc.player.getHealth());
        int expectedHearts = expectedHeartCount(index);
        int expectedPurpleStart = expectedPurpleStart(index);
        int expectedPurpleEnd = expectedHearts;
        check(HeartRenderState.heartCount == expectedHearts,
                "heartCount expected " + expectedHearts + " got " + HeartRenderState.heartCount);
        check(HeartRenderState.purpleStart == expectedPurpleStart,
                "purpleStart expected " + expectedPurpleStart + " got " + HeartRenderState.purpleStart);
        check(HeartRenderState.purpleEnd == expectedPurpleEnd,
                "purpleEnd expected " + expectedPurpleEnd + " got " + HeartRenderState.purpleEnd);
        check(HeartRenderState.hasHighlight == (bonus > 0),
                "hasHighlight expected " + (bonus > 0) + " got " + HeartRenderState.hasHighlight);
        check(HeartRenderState.baseX > 0 && HeartRenderState.baseY > 0 && HeartRenderState.rowHeight > 0,
                "invalid heart layout " + HeartRenderState.baseX + "," + HeartRenderState.baseY + "," + HeartRenderState.rowHeight);
        if (index == 2) {
            long renderTime = HeartRenderState.lastRenderMs;
            long elapsed = GainOverlay.elapsedMs(renderTime);
            check(GainOverlay.animating(renderTime), "gain overlay not animating at capture");
            check(elapsed >= 250L && elapsed <= OVERLAY_CAPTURE_LIMIT_MS,
                    "gain overlay elapsed out of range: " + elapsed);
            check(GainOverlay.ringSize(0, renderTime) > 0.0F && GainOverlay.ringSize(1, renderTime) > 0.0F,
                    "gain overlay rings not active");
            check(GainOverlay.vignetteAlpha(renderTime) > 0.0F, "gain overlay vignette not active");
            check(GainOverlay.highlightFade(renderTime) > 0.0F, "gain overlay highlight not active");
        } else {
            check(!GainOverlay.animating(), "gain overlay still animating in " + SCENARIO_NAMES[index]);
        }
    }

    private static void stepCleanup(Minecraft mc) {
        if (!cleanupSubmitted) {
            IntegratedServer server = mc.getSingleplayerServer();
            if (server == null || mc.player == null) {
                finishSuccess();
                return;
            }
            UUID playerId = mc.player.getUUID();
            cleanupSubmitted = true;
            serverTaskSubmitted = true;
            serverTaskDone = false;
            serverError = null;
            server.execute(() -> {
                try {
                    ServerPlayer player = findServerPlayer(server, playerId);
                    if (player != null) {
                        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
                        if (maxHealth != null) {
                            maxHealth.setBaseValue(20.0D);
                            maxHealth.removeModifier(MODIFIER_ID);
                        }
                        DeathlessHeartsLogic.clearBonus(player);
                        HeartsSavedData data = HeartsSavedData.get(server);
                        HeartsSavedData.Entry entry = data.get(player.getUUID());
                        entry.ticks = 0L;
                        entry.pendingBonusTick = 0L;
                        entry.lastWasdTick = server.overworld().getGameTime();
                        data.setDirty();
                        player.setHealth(player.getMaxHealth());
                        player.setInvulnerable(false);
                        player.setAirSupply(player.getMaxAirSupply());
                    }
                } catch (Throwable throwable) {
                    serverError = stackTrace(throwable);
                } finally {
                    serverTaskDone = true;
                }
            });
            return;
        }
        if (!serverTaskDone) {
            if (phaseTicks > 200) {
                throw new IllegalStateException("cleanup server task did not finish");
            }
            return;
        }
        if (serverError != null) {
            throw new IllegalStateException("cleanup failed: " + serverError);
        }
        finishSuccess();
    }

    private static void finishSuccess() {
        if (finished) {
            return;
        }
        finished = true;
        phase = PHASE_FINISHED;
        if (records.size() != SCENARIO_FILES.length) {
            failInternal("expected " + SCENARIO_FILES.length + " scenarios but captured " + records.size());
            return;
        }
        visualTestSucceeded = true;
        errorMessage = null;
        log("success loader=" + loaderName + " screenshots=" + records.size() + " elapsedMs="
                + (System.currentTimeMillis() - startWallMs));
        writeResult();
        System.out.flush();
        Runtime.getRuntime().halt(0);
    }

    private static void fail(String message) {
        if (finished) {
            return;
        }
        finished = true;
        visualTestSucceeded = false;
        errorMessage = message;
        log("FAIL loader=" + loaderName + " " + message);
        writeResult();
        System.out.flush();
        System.err.flush();
        Runtime.getRuntime().halt(1);
    }

    private static void failInternal(String message) {
        visualTestSucceeded = false;
        errorMessage = message;
        log("FAIL loader=" + loaderName + " " + message);
        writeResult();
        System.out.flush();
        System.err.flush();
        Runtime.getRuntime().halt(1);
    }

    private static void writeResult() {
        if (outDir == null) {
            return;
        }
        try {
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"loader\": \"").append(jsonEscape(loaderName)).append("\",\n");
            json.append("  \"success\": ").append(visualTestSucceeded).append(",\n");
            json.append("  \"error\": ").append(errorMessage == null ? "null" : "\"" + jsonEscape(errorMessage) + "\"").append(",\n");
            json.append("  \"elapsedMs\": ").append(System.currentTimeMillis() - startWallMs).append(",\n");
            json.append("  \"timeoutMs\": ").append(timeoutMs).append(",\n");
            json.append("  \"worldCreatedFresh\": ").append(worldCreatedFresh).append(",\n");
            json.append("  \"globalTicks\": ").append(globalTicks).append(",\n");
            json.append("  \"scenarios\": [\n");
            for (int i = 0; i < records.size(); i++) {
                json.append(records.get(i).toJson());
                if (i + 1 < records.size()) {
                    json.append(",");
                }
                json.append("\n");
            }
            json.append("  ]\n");
            json.append("}\n");
            Files.writeString(outDir.resolve("result.json"), json.toString());
        } catch (Throwable throwable) {
            System.err.println("[visual-test] failed to write result.json: " + throwable);
        }
    }

    private static void enterPhase(int nextPhase) {
        phase = nextPhase;
        phaseTicks = 0;
    }

    private static boolean handleBlockingScreen(Minecraft mc) {
        Screen screen = mc.screen;
        if (screen == null) {
            return false;
        }
        String simpleName = screen.getClass().getSimpleName();
        if (simpleName.contains("BackupConfirm")) {
            if (clickButton(screen, "selectWorld.backupJoinSkipButton")
                    || clickButton(screen, "selectWorld.backupJoinConfirmButton")) {
                log("acknowledged " + simpleName);
                return true;
            }
            return false;
        }
        if (simpleName.contains("Confirm") || simpleName.contains("Warning") || simpleName.contains("Notice")) {
            String[] keys = {"gui.proceed", "gui.continue", "gui.ok", "gui.yes", "selectWorld.proceed"};
            for (String key : keys) {
                if (clickButton(screen, key)) {
                    log("acknowledged " + simpleName + " via " + key);
                    return true;
                }
            }
            return false;
        }
        if (simpleName.equals("AccessibilityOnboardingScreen")) {
            List<Button> activeButtons = new ArrayList<>();
            for (GuiEventListener child : screen.children()) {
                if (child instanceof Button button && button.active && button.visible) {
                    activeButtons.add(button);
                }
            }
            if (!activeButtons.isEmpty()) {
                activeButtons.get(activeButtons.size() - 1).onPress(new KeyEvent(257, 0, 0));
                log("dismissed AccessibilityOnboardingScreen");
                return true;
            }
        }
        return false;
    }

    private static WorldSelectionList findWorldList(Screen screen) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof WorldSelectionList worldSelectionList) {
                return worldSelectionList;
            }
        }
        return null;
    }

    private static boolean clickButton(Screen screen, String translationKey) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof Button button && button.active && button.visible
                    && hasTranslationKey(button.getMessage(), translationKey)) {
                button.onPress(new KeyEvent(257, 0, 0));
                return true;
            }
        }
        return false;
    }

    private static boolean hasTranslationKey(Component message, String translationKey) {
        if (message.getContents() instanceof TranslatableContents contents
                && translationKey.equals(contents.getKey())) {
            return true;
        }
        for (Component sibling : message.getSiblings()) {
            if (hasTranslationKey(sibling, translationKey)) {
                return true;
            }
        }
        return false;
    }

    private static int expectedBonus(int index) {
        return switch (index) {
            case 1, 2 -> 5;
            case 3 -> 3;
            default -> 0;
        };
    }

    private static float requestedProgress(int index) {
        return index == 1 || index == 2 ? 0.55F : 0.0F;
    }

    private static double modifierAmount(int index) {
        return index == 3 ? 1.0D : 0.0D;
    }

    private static float expectedMaxHealth(int index) {
        return 20.0F + expectedBonus(index) + (float) modifierAmount(index);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    private static String stateSummary(Minecraft mc) {
        String screen = screenName(mc.screen);
        String bonus = String.valueOf(ClientState.bonus());
        String progress = String.valueOf(ClientState.timerProgress());
        String player = mc.player == null ? "null" :
                (mc.player.getHealth() + "/" + mc.player.getMaxHealth() + " absorption=" + mc.player.getAbsorptionAmount());
        return "screen=" + screen + " bonus=" + bonus + " progress=" + progress + " player=" + player;
    }

    private static String screenName(Screen screen) {
        return screen == null ? "null" : screen.getClass().getName();
    }

    private static String phaseName() {
        return switch (phase) {
            case PHASE_START -> "start";
            case PHASE_WORLD_LIST -> "world-list";
            case PHASE_CREATE_SCREEN -> "create-screen";
            case PHASE_WORLD_LOADING -> "world-loading";
            case PHASE_WORLD_WARMUP -> "world-warmup";
            case PHASE_SCENARIO_SETUP -> "scenario-setup";
            case PHASE_SCENARIO_WAIT_SERVER -> "scenario-wait-server";
            case PHASE_SCENARIO_WAIT_CLIENT -> "scenario-wait-client";
            case PHASE_SCENARIO_WAIT_OVERLAY -> "scenario-wait-overlay";
            case PHASE_SCENARIO_WAIT_SCREENSHOT -> "scenario-wait-screenshot";
            case PHASE_CLEANUP -> "cleanup";
            default -> "finished";
        };
    }

    private static void log(String message) {
        System.out.println("[visual-test] " + message);
    }

    private static String stackTrace(Throwable throwable) {
        StringBuilder out = new StringBuilder();
        out.append(throwable.getClass().getName());
        if (throwable.getMessage() != null) {
            out.append(": ").append(throwable.getMessage());
        }
        Throwable cause = throwable.getCause();
        int depth = 0;
        while (cause != null && depth < 4) {
            out.append(" <- ").append(cause.getClass().getName());
            if (cause.getMessage() != null) {
                out.append(": ").append(cause.getMessage());
            }
            cause = cause.getCause();
            depth++;
        }
        StackTraceElement[] frames = throwable.getStackTrace();
        for (int i = 0; i < Math.min(6, frames.length); i++) {
            out.append(" | ").append(frames[i]);
        }
        return out.toString();
    }

    private static String jsonEscape(String value) {
        StringBuilder out = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }

    private static final class ScenarioRecord {
        private String name;
        private String file;
        private int width;
        private int height;
        private double guiScale;
        private int guiWidth;
        private int guiHeight;
        private int bonus;
        private float timerProgress;
        private float clientMaxHealth;
        private float clientHealth;
        private int heartCount;
        private int purpleStart;
        private int purpleEnd;
        private boolean hasHighlight;
        private int baseX;
        private int baseY;
        private int rowHeight;
        private int highlightX;
        private int highlightY;
        private int timerLeft;
        private int timerY;
        private int timerWidth;
        private long overlayElapsedMs = -1L;
        private boolean overlayAnimating;
        private float ringSize0;
        private float ringSize1;
        private float ringAlpha0;
        private float ringAlpha1;
        private float vignetteAlpha;
        private float highlightFade;

        private String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("    {\n");
            json.append("      \"name\": \"").append(jsonEscape(name)).append("\",\n");
            json.append("      \"file\": \"").append(jsonEscape(file)).append("\",\n");
            json.append("      \"width\": ").append(width).append(",\n");
            json.append("      \"height\": ").append(height).append(",\n");
            json.append("      \"guiScale\": ").append(guiScale).append(",\n");
            json.append("      \"guiWidth\": ").append(guiWidth).append(",\n");
            json.append("      \"guiHeight\": ").append(guiHeight).append(",\n");
            json.append("      \"bonus\": ").append(bonus).append(",\n");
            json.append("      \"timerProgress\": ").append(timerProgress).append(",\n");
            json.append("      \"clientMaxHealth\": ").append(clientMaxHealth).append(",\n");
            json.append("      \"clientHealth\": ").append(clientHealth).append(",\n");
            json.append("      \"heartCount\": ").append(heartCount).append(",\n");
            json.append("      \"purpleStart\": ").append(purpleStart).append(",\n");
            json.append("      \"purpleEnd\": ").append(purpleEnd).append(",\n");
            json.append("      \"hasHighlight\": ").append(hasHighlight).append(",\n");
            json.append("      \"baseX\": ").append(baseX).append(",\n");
            json.append("      \"baseY\": ").append(baseY).append(",\n");
            json.append("      \"rowHeight\": ").append(rowHeight).append(",\n");
            json.append("      \"highlightX\": ").append(highlightX).append(",\n");
            json.append("      \"highlightY\": ").append(highlightY).append(",\n");
            json.append("      \"timerLeft\": ").append(timerLeft).append(",\n");
            json.append("      \"timerY\": ").append(timerY).append(",\n");
            json.append("      \"timerWidth\": ").append(timerWidth).append(",\n");
            json.append("      \"overlayElapsedMs\": ").append(overlayElapsedMs).append(",\n");
            json.append("      \"overlayAnimating\": ").append(overlayAnimating).append(",\n");
            json.append("      \"ringSize0\": ").append(ringSize0).append(",\n");
            json.append("      \"ringSize1\": ").append(ringSize1).append(",\n");
            json.append("      \"ringAlpha0\": ").append(ringAlpha0).append(",\n");
            json.append("      \"ringAlpha1\": ").append(ringAlpha1).append(",\n");
            json.append("      \"vignetteAlpha\": ").append(vignetteAlpha).append(",\n");
            json.append("      \"highlightFade\": ").append(highlightFade).append("\n");
            json.append("    }");
            return json.toString();
        }
    }
}
