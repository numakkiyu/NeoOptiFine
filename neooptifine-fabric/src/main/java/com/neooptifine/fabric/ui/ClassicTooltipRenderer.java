package com.neooptifine.fabric.ui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

final class ClassicTooltipRenderer {
    private static final long HOVER_DELAY_MS = 2000L;
    private static final int PADDING = 6;
    private static final int LINE_GAP = 1;
    private static final int BACKGROUND_COLOR = 0xC0000000;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static Object lastOwner;
    private static HoveredTooltip lastHoveredTooltip;
    private static PanelBounds lastPanelBounds;
    private static Object hoverOwner;
    private static AbstractWidget hoverWidget;
    private static long hoverStartMillis;

    private ClassicTooltipRenderer() {
    }

    static void render(
        Object owner,
        List<? extends GuiEventListener> children,
        Font font,
        GuiGraphics guiGraphics,
        int mouseX,
        int mouseY,
        PanelBounds upperArea,
        PanelBounds lowerArea
    ) {
        long now = System.currentTimeMillis();
        HoveredTooltip hoveredTooltip = hoveredTooltip(owner, children, mouseX, mouseY);
        if (hoveredTooltip == null || hoveredTooltip.lines().isEmpty()) {
            if (lastOwner == owner && isWithinLastPanel(mouseX, mouseY) && lastHoveredTooltip != null) {
                hoveredTooltip = lastHoveredTooltip;
            } else {
                clearHoverState(owner);
                clearLastTooltip(owner);
                return;
            }
        } else {
            updateHoverState(owner, hoveredTooltip.widget(), now);
            if (!hoverDelayElapsed(owner, hoveredTooltip.widget(), now)) {
                clearLastTooltip(owner);
                return;
            }
        }

        PanelBounds displayArea = selectDisplayArea(hoveredTooltip.widget(), upperArea, lowerArea);
        int left = displayArea.left();
        int top = displayArea.top();
        int right = displayArea.right();
        int bottom = displayArea.bottom();
        int panelWidth = Math.max(120, right - left);
        int panelHeight = Math.max(20, bottom - top);
        int textWidth = Math.max(40, panelWidth - (PADDING * 2));
        List<FormattedCharSequence> wrappedLines = new ArrayList<>();
        for (Component line : hoveredTooltip.lines()) {
            wrappedLines.addAll(font.split(line, textWidth));
        }

        if (wrappedLines.isEmpty()) {
            return;
        }

        int lineHeight = font.lineHeight + LINE_GAP;
        lastOwner = owner;
        lastHoveredTooltip = hoveredTooltip;
        lastPanelBounds = new PanelBounds(left, top, right, bottom);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 400.0F);
        guiGraphics.fill(left, top, right, bottom, BACKGROUND_COLOR);

        int textY = top + PADDING;
        int maxTextY = top + panelHeight - PADDING - font.lineHeight;
        for (FormattedCharSequence line : wrappedLines) {
            if (textY > maxTextY) {
                break;
            }
            guiGraphics.drawString(font, line, left + PADDING, textY, TEXT_COLOR, false);
            textY += lineHeight;
        }
        guiGraphics.pose().popPose();
    }

    private static PanelBounds selectDisplayArea(AbstractWidget widget, PanelBounds upperArea, PanelBounds lowerArea) {
        if (lowerArea.intersects(widget)) {
            return upperArea;
        }
        return lowerArea;
    }

    private static HoveredTooltip hoveredTooltip(Object owner, List<? extends GuiEventListener> children, int mouseX, int mouseY) {
        AbstractWidget hoveredWidget = null;
        for (int index = children.size() - 1; index >= 0; index--) {
            GuiEventListener child = children.get(index);
            if (!(child instanceof AbstractWidget widget) || !child.isMouseOver(mouseX, mouseY)) {
                continue;
            }

            hoveredWidget = widget;
            if (!(child instanceof ClassicTooltipAccessor accessor)) {
                return null;
            }

            List<Component> tooltipLines = accessor.neooptifine$tooltipLines();
            if (!tooltipLines.isEmpty()) {
                return new HoveredTooltip(widget, tooltipLines);
            }
            return null;
        }

        if (hoveredWidget == null && lastOwner == owner && isWithinLastPanel(mouseX, mouseY) && lastHoveredTooltip != null) {
            return lastHoveredTooltip;
        }

        return null;
    }

    private static boolean isWithinLastPanel(int mouseX, int mouseY) {
        return lastPanelBounds != null
            && mouseX >= lastPanelBounds.left()
            && mouseX < lastPanelBounds.right()
            && mouseY >= lastPanelBounds.top()
            && mouseY < lastPanelBounds.bottom();
    }

    private static void clearLastTooltip(Object owner) {
        if (lastOwner != owner) {
            return;
        }

        lastOwner = null;
        lastHoveredTooltip = null;
        lastPanelBounds = null;
    }

    private static void updateHoverState(Object owner, AbstractWidget widget, long now) {
        if (hoverOwner == owner && hoverWidget == widget) {
            return;
        }

        hoverOwner = owner;
        hoverWidget = widget;
        hoverStartMillis = now;
    }

    private static boolean hoverDelayElapsed(Object owner, AbstractWidget widget, long now) {
        return hoverOwner == owner
            && hoverWidget == widget
            && now - hoverStartMillis >= HOVER_DELAY_MS;
    }

    private static void clearHoverState(Object owner) {
        if (hoverOwner != owner) {
            return;
        }

        hoverOwner = null;
        hoverWidget = null;
        hoverStartMillis = 0L;
    }

    static PanelBounds panelBounds(int left, int top, int right, int bottom) {
        return new PanelBounds(left, top, right, bottom);
    }

    static final class PanelBounds {
        private final int left;
        private final int top;
        private final int right;
        private final int bottom;

        private PanelBounds(int left, int top, int right, int bottom) {
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
        }

        int left() {
            return left;
        }

        int top() {
            return top;
        }

        int right() {
            return right;
        }

        int bottom() {
            return bottom;
        }

        boolean intersects(AbstractWidget widget) {
            return widget.getX() < right
                && widget.getX() + widget.getWidth() > left
                && widget.getY() < bottom
                && widget.getY() + widget.getHeight() > top;
        }
    }

    private record HoveredTooltip(AbstractWidget widget, List<Component> lines) {
    }
}
