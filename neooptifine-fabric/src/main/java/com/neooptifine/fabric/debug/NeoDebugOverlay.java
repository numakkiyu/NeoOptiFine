package com.neooptifine.fabric.debug;

import com.neooptifine.config.NeoOptiFineConfig;
import com.neooptifine.fabric.mixin.client.LevelRendererAccessor;
import com.neooptifine.util.EmbeddedBackendModIds;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class NeoDebugOverlay {
    private static final int SAMPLE_COUNT = 240;
    private static final int LEFT_CHART_HEIGHT = 64;
    private static final int RIGHT_CHART_HEIGHT = 116;
    private static final int BORDER_COLOR = 0xFFFFFFFF;
    private static final int BACKGROUND_COLOR = 0x6A000000;
    private static final int LABEL_COLOR = 0xFFE0E0E0;
    private static final int FRAME_BAR_COLOR = 0xFFE8E8E8;
    private static final int FRAME_BAR_SLOW_COLOR = 0xFFB5B5B5;
    private static final int TICK_FAST_COLOR = 0xFF86FF2A;
    private static final int TICK_WARN_COLOR = 0xFFF6E04B;
    private static final int TICK_SLOW_COLOR = 0xFFFF4D3F;
    private static final int TARGET_LINE_COLOR = 0xFFFF8A1E;
    private static final int ALLOCATION_COLOR = 0xFFF08A1E;
    private static final String NEO_RELEASE = "G1";

    private final long[] frameSamples = new long[SAMPLE_COUNT];
    private final long[] tickSamples = new long[SAMPLE_COUNT];
    private int nextIndex;
    private long tickStartNanos;
    private long lastTickDurationNanos;
    private long lastHeapBytes = usedHeapBytes();
    private long lastHeapSampleNanos = System.nanoTime();
    private double allocationRateMbPerSecond;

    public List<String> appendGameInformation(Minecraft minecraft, List<String> originalLines) {
        List<String> lines = sanitizeDebugLines(originalLines);
        String signatureLine = buildSignatureLine(minecraft);
        if (signatureLine == null) {
            return lines;
        }

        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).startsWith("E: ")) {
                lines.set(index, signatureLine);
                return lines;
            }
        }

        int insertIndex = Math.min(4, lines.size());
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).startsWith("C: ")) {
                insertIndex = index + 1;
                break;
            }
        }

        lines.add(insertIndex, signatureLine);
        return lines;
    }

    public List<String> sanitizeSystemInformation(List<String> originalLines) {
        return sanitizeDebugLines(originalLines);
    }

    public void onTickStart() {
        tickStartNanos = System.nanoTime();
    }

    public void onTickEnd() {
        if (tickStartNanos != 0L) {
            lastTickDurationNanos = System.nanoTime() - tickStartNanos;
            tickStartNanos = 0L;
        }
    }

    public void render(GuiGraphics guiGraphics, Minecraft minecraft, NeoOptiFineConfig config) {
        int sampleIndex = nextIndex;
        frameSamples[sampleIndex] = minecraft.getFrameTimeNs();
        tickSamples[sampleIndex] = lastTickDurationNanos;
        nextIndex = (nextIndex + 1) % SAMPLE_COUNT;
        updateAllocationRate();

        if (config.showFpsEnabled() && !minecraft.getDebugOverlay().showDebugScreen()) {
            guiGraphics.drawString(minecraft.font, buildFpsLine(minecraft), 2, 2, 0xFFE0E0E0, false);
        }

        if (!minecraft.getDebugOverlay().showDebugScreen() || !config.lagometerEnabled()) {
            return;
        }

        drawLagometer(guiGraphics, minecraft);
    }

    private String buildFpsLine(Minecraft minecraft) {
        LevelRenderer levelRenderer = minecraft.levelRenderer;
        int currentFps = Math.max(1, minecraft.getFps());
        int minimumFps = minimumFps();
        int renderedSections = Math.max(0, levelRenderer.countRenderedSections());
        int renderedEntities = 0;
        int blockEntities = 0;
        if (levelRenderer instanceof LevelRendererAccessor accessor) {
            renderedEntities = Math.max(0, accessor.neooptifine$getRenderedEntities());
            blockEntities = countBlockEntities(accessor);
        }

        int uploads = levelRenderer.getSectionRenderDispatcher().getToUpload();
        return String.format(
            Locale.ROOT,
            "%d/%d fps, C: %d, E: %d+%d, U: %d",
            currentFps,
            minimumFps,
            renderedSections,
            renderedEntities,
            blockEntities,
            uploads
        );
    }

    private String buildSignatureLine(Minecraft minecraft) {
        if (minecraft.level == null) {
            return null;
        }

        LevelRenderer levelRenderer = minecraft.levelRenderer;
        int renderedEntities = 0;
        int totalEntities = minecraft.level.getEntityCount();
        int blockEntities = 0;
        if (levelRenderer instanceof LevelRendererAccessor accessor) {
            renderedEntities = Math.max(0, accessor.neooptifine$getRenderedEntities());
            blockEntities = countBlockEntities(accessor);
        }

        return String.format(
            Locale.ROOT,
            "E: %d/%d, B: %d, %s",
            renderedEntities,
            totalEntities,
            blockEntities,
            buildBrandSignature()
        );
    }

    private void drawLagometer(GuiGraphics guiGraphics, Minecraft minecraft) {
        int guiWidth = guiGraphics.guiWidth();
        int guiHeight = guiGraphics.guiHeight();
        int leftChartWidth = Math.min(guiWidth / 2 - 8, SAMPLE_COUNT);
        int leftChartLeft = 0;
        int leftChartBottom = guiHeight - 1;
        int leftChartTop = leftChartBottom - LEFT_CHART_HEIGHT;

        drawFrameChart(guiGraphics, leftChartLeft, leftChartTop, leftChartWidth, leftChartBottom);

        String footer = "Debug: Pie [shift]: hidden FPS [alt]: visible";
        guiGraphics.drawString(minecraft.font, footer, 2, guiHeight - LEFT_CHART_HEIGHT - 30, LABEL_COLOR, false);

        String allocation = String.format(Locale.ROOT, "%.0f MB/s", allocationRateMbPerSecond);
        int allocationX = Math.max(2, leftChartLeft + (leftChartWidth / 2) - (minecraft.font.width(allocation) / 2));
        guiGraphics.drawString(minecraft.font, allocation, allocationX, guiHeight - 16, ALLOCATION_COLOR, false);

        int rightChartWidth = Math.min(240, guiWidth / 2 - 12);
        int rightChartRight = guiWidth - 1;
        int rightChartLeft = rightChartRight - rightChartWidth;
        int rightChartBottom = guiHeight - 1;
        int rightChartTop = rightChartBottom - RIGHT_CHART_HEIGHT;

        drawTickChart(guiGraphics, minecraft, rightChartLeft, rightChartTop, rightChartWidth, rightChartBottom);
    }

    private void drawFrameChart(GuiGraphics guiGraphics, int left, int top, int width, int bottom) {
        for (int index = 0; index < width; index++) {
            long sample = frameSample(index, width);
            int barHeight = scaleHeight(sample, 50_000_000L, LEFT_CHART_HEIGHT);
            int color = sample >= 33_333_333L ? FRAME_BAR_SLOW_COLOR : FRAME_BAR_COLOR;
            guiGraphics.fill(left + index, bottom - barHeight, left + index + 1, bottom, color);
        }
        guiGraphics.fill(left, bottom - 1, left + width, bottom, BORDER_COLOR);
    }

    private void drawTickChart(GuiGraphics guiGraphics, Minecraft minecraft, int left, int top, int width, int bottom) {
        guiGraphics.fill(left, top, left + width, bottom, BACKGROUND_COLOR);
        guiGraphics.fill(left, top, left + width, top + 1, BORDER_COLOR);
        guiGraphics.fill(left, bottom - 1, left + width, bottom, BORDER_COLOR);
        guiGraphics.fill(left, top, left + 1, bottom, BORDER_COLOR);
        guiGraphics.fill(left + width - 1, top, left + width, bottom, BORDER_COLOR);

        int innerHeight = RIGHT_CHART_HEIGHT - 2;
        int innerWidth = width - 2;
        int targetLineY = bottom - 1 - scaleHeight(50_000_000L, 150_000_000L, innerHeight);
        guiGraphics.fill(left + 1, targetLineY, left + width - 1, targetLineY + 1, TARGET_LINE_COLOR);

        for (int index = 0; index < innerWidth; index++) {
            long sample = tickSample(index, innerWidth);
            int barHeight = scaleHeight(sample, 150_000_000L, innerHeight);
            int color = sample >= 75_000_000L
                ? TICK_SLOW_COLOR
                : sample >= 50_000_000L ? TICK_WARN_COLOR : TICK_FAST_COLOR;
            int x = left + 1 + index;
            guiGraphics.fill(x, bottom - 1 - barHeight, x + 1, bottom - 1, color);
        }

        SampleStats stats = summarizeSamples(tickSamples);
        String min = String.format(Locale.ROOT, "%.0f ms min", nanosToMillis(stats.minNanos()));
        String avg = String.format(Locale.ROOT, "%.0f ms avg", nanosToMillis(stats.averageNanos()));
        String max = String.format(Locale.ROOT, "%.0f ms max", nanosToMillis(stats.maxNanos()));
        guiGraphics.drawString(minecraft.font, min, left + 4, top + 4, LABEL_COLOR, false);
        guiGraphics.drawString(minecraft.font, avg, left + (width / 2) - (minecraft.font.width(avg) / 2), top + 18, LABEL_COLOR, false);
        guiGraphics.drawString(minecraft.font, max, left + width - minecraft.font.width(max) - 4, top + 4, LABEL_COLOR, false);
        guiGraphics.drawString(minecraft.font, "20 TPS", left + 4, top + (RIGHT_CHART_HEIGHT / 2), LABEL_COLOR, false);
    }

    private long frameSample(int index, int width) {
        int offset = SAMPLE_COUNT - Math.min(width, SAMPLE_COUNT) + index;
        return frameSamples[(nextIndex + offset) % SAMPLE_COUNT];
    }

    private long tickSample(int index, int width) {
        int offset = SAMPLE_COUNT - Math.min(width, SAMPLE_COUNT) + index;
        return tickSamples[(nextIndex + offset) % SAMPLE_COUNT];
    }

    private int minimumFps() {
        long slowestFrame = 0L;
        for (long sample : frameSamples) {
            if (sample > slowestFrame) {
                slowestFrame = sample;
            }
        }

        if (slowestFrame <= 0L) {
            return 1;
        }

        return Math.max(1, (int) Math.round(1_000_000_000D / slowestFrame));
    }

    private void updateAllocationRate() {
        long now = System.nanoTime();
        long elapsed = now - lastHeapSampleNanos;
        if (elapsed < 250_000_000L) {
            return;
        }

        long heapBytes = usedHeapBytes();
        long deltaBytes = Math.max(0L, heapBytes - lastHeapBytes);
        allocationRateMbPerSecond = deltaBytes == 0L ? 0.0D : (deltaBytes / 1024.0D / 1024.0D) / (elapsed / 1_000_000_000.0D);
        lastHeapBytes = heapBytes;
        lastHeapSampleNanos = now;
    }

    private static int countBlockEntities(LevelRendererAccessor accessor) {
        int count = 0;
        for (BlockEntity ignored : accessor.neooptifine$getGlobalBlockEntities()) {
            count++;
        }
        return count;
    }

    private static List<String> sanitizeDebugLines(List<String> originalLines) {
        List<String> filtered = new ArrayList<>(originalLines.size());
        for (String line : originalLines) {
            if (!shouldHideDebugLine(line)) {
                filtered.add(line);
            }
        }
        return filtered;
    }

    private static boolean shouldHideDebugLine(String line) {
        return EmbeddedBackendModIds.shouldHideDebugLine(line);
    }

    private static String buildBrandSignature() {
        return String.format(
            Locale.ROOT,
            "NeoOptiFine_%s_Next_%s",
            SharedConstants.getCurrentVersion().getName(),
            NEO_RELEASE
        );
    }

    private static SampleStats summarizeSamples(long[] samples) {
        long min = Long.MAX_VALUE;
        long max = 0L;
        long total = 0L;
        int counted = 0;
        for (long sample : samples) {
            if (sample <= 0L) {
                continue;
            }
            min = Math.min(min, sample);
            max = Math.max(max, sample);
            total += sample;
            counted++;
        }

        if (counted == 0) {
            return new SampleStats(0L, 0L, 0L);
        }

        return new SampleStats(min, total / counted, max);
    }

    private static int scaleHeight(long sample, long maxSample, int chartHeight) {
        if (sample <= 0L || maxSample <= 0L) {
            return 0;
        }
        return (int) Math.min(chartHeight, Math.round((double) sample / (double) maxSample * chartHeight));
    }

    private static double nanosToMillis(long nanos) {
        return nanos / 1_000_000.0D;
    }

    private static long usedHeapBytes() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private record SampleStats(long minNanos, long averageNanos, long maxNanos) {
    }
}
