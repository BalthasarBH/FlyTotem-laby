package de.horstblocks.flytotem.core.hud;

import de.horstblocks.flytotem.core.FlyTotemAddon;
import de.horstblocks.flytotem.core.totem.FlyTotemTracker;
import de.horstblocks.flytotem.core.util.HorstBlocksServerCheck;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.component.format.TextColor;
import net.labymod.api.client.gui.hud.binding.category.HudWidgetCategory;
import net.labymod.api.client.gui.hud.hudwidget.SimpleHudWidget;
import net.labymod.api.client.gui.hud.hudwidget.text.Formatting;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.util.Color;

/**
 * Compact, customizable HUD widget displaying the current FlyTotem charge,
 * capacity, formatting, and an optional smooth-gradient progress bar.
 */
public class FlyTotemHudWidget extends SimpleHudWidget<FlyTotemHudWidgetConfig> {

  private static final Icon TOTEM_ICON = Icon.texture(
      ResourceLocation.create("minecraft", "textures/item/totem_of_undying.png")
  );

  private static final float PADDING = 4.0F;
  private static final float ICON_SIZE = 14.0F;
  private static final float GAP = 4.0F;
  private static final float BAR_GAP = 3.0F;
  private static final float MIN_WIDTH_WITH_BAR = 110.0F;

  private static final int DEFAULT_BACKGROUND_COLOR = 0x66000000;
  private static final int BRACKET_COLOR = Color.GRAY.get();
  private static final int BAR_TRACK_COLOR = 0x88222222;
  private static final int TEXT_WHITE = 0xFFFFFFFF;

  private static final int PREVIEW_CHARGE = 100;
  private static final int PREVIEW_CAPACITY = 1000;

  private final FlyTotemAddon addon;

  public FlyTotemHudWidget(FlyTotemAddon addon) {
    super("flytotem_charge", FlyTotemHudWidgetConfig.class);
    this.addon = addon;
    this.bindCategory(HudWidgetCategory.INGAME);
    this.setIcon(TOTEM_ICON);
  }

  @Override
  public boolean isVisibleInGame() {
    return this.addon.configuration().enabled().get()
        && HorstBlocksServerCheck.isOnHorstBlocks()
        && this.addon.tracker().isHoldingTotem();
  }

  @Override
  public void render(
      RenderPhase phase,
      ScreenContext context,
      boolean isEditorContext,
      HudSize size
  ) {
    FlyTotemHudWidgetConfig widgetConfig = this.getConfig();
    FlyTotemTracker tracker = this.addon.tracker();
    boolean holding = tracker.isHoldingTotem();
    int charge = holding ? tracker.currentCharge() : PREVIEW_CHARGE;
    int capacity = holding ? tracker.maxCapacity() : PREVIEW_CAPACITY;

    int threshold = FlyTotemTracker.effectiveThreshold(
        this.addon.configuration().warningThreshold().get(),
        capacity
    );
    boolean low = charge <= threshold;
    long now = System.currentTimeMillis();

    Component display = this.buildFormattedComponent(widgetConfig, charge, capacity, low, now);

    boolean showIcon = widgetConfig.showIcon().get();
    boolean showBar = widgetConfig.showProgressBar().get();
    float barHeight = widgetConfig.barThickness().get();
    float padding = PADDING;

    ScreenCanvas canvas = context.canvas();
    float textWidth = canvas.getTextWidth(display);
    float textHeight = canvas.getLineHeight();
    float topRowHeight = showIcon ? Math.max(ICON_SIZE, textHeight) : textHeight;
    float iconOffset = showIcon ? ICON_SIZE + GAP : 0.0F;

    float contentWidth = iconOffset + textWidth;
    float totalWidth = padding + contentWidth + padding;
    if (showBar) {
      totalWidth = Math.max(MIN_WIDTH_WITH_BAR, totalWidth);
    }

    float totalHeight = padding + topRowHeight + padding;
    if (showBar) {
      totalHeight += BAR_GAP + barHeight;
    }

    size.set(totalWidth, totalHeight);
    if (!phase.canRender()) {
      return;
    }

    if (Boolean.TRUE.equals(widgetConfig.backgroundEnabled().get())) {
      Color bgColor = widgetConfig.backgroundColor().get();
      int resolvedBg = bgColor != null ? resolveColor(bgColor, now) : DEFAULT_BACKGROUND_COLOR;
      canvas.submitRelativeRect(0.0F, 0.0F, totalWidth, totalHeight, resolvedBg);
    }

    if (showIcon) {
      float iconY = padding + (topRowHeight - ICON_SIZE) * 0.5F;
      canvas.submitIcon(TOTEM_ICON, padding, iconY, ICON_SIZE, ICON_SIZE);
    }

    float textX = padding + iconOffset;
    float textY = padding + (topRowHeight - textHeight) * 0.5F;
    canvas.submitComponent(display, textX, textY, TEXT_WHITE, 0);

    if (showBar) {
      float progress = capacity > 0
          ? Math.max(0.0F, Math.min(1.0F, (float) charge / (float) capacity))
          : 0.0F;

      float barY = padding + topRowHeight + BAR_GAP;
      float barWidth = Math.max(0.0F, totalWidth - (padding * 2.0F));
      canvas.submitRelativeRect(padding, barY, barWidth, barHeight, BAR_TRACK_COLOR);

      if (progress > 0.0F) {
        float filledWidth = barWidth * progress;
        int barColor;
        if (Boolean.TRUE.equals(widgetConfig.dynamicBarColor().get())) {
          float gradientT = capacity > threshold
              ? Math.max(0.0F, Math.min(1.0F, (float) (charge - threshold) / (float) (capacity - threshold)))
              : (charge > threshold ? 1.0F : 0.0F);
          int thresholdColor = resolveColor(widgetConfig.barEmptyColor().get(), now);
          int fullColor = resolveColor(widgetConfig.barFullColor().get(), now);
          barColor = interpolateColor(thresholdColor, fullColor, gradientT);
        } else {
          barColor = resolveColor(widgetConfig.barColor().get(), now);
        }
        canvas.submitRelativeRect(padding, barY, filledWidth, barHeight, barColor);
      }
    }
  }

  private Component buildFormattedComponent(
      FlyTotemHudWidgetConfig widgetConfig,
      int charge,
      int capacity,
      boolean low,
      long now
  ) {
    int labelRgb = resolveColor(widgetConfig.labelColor().get(), now);
    TextColor labelColor = TextColor.color(labelRgb);

    String customLabel = widgetConfig.customLabel().get();
    Component keyComponent = (customLabel != null && !customLabel.isBlank())
        ? Component.text(customLabel.trim(), labelColor)
        : Component.translatable("horstblocks_flytotem.hudWidget.flytotem_charge.label", labelColor);

    TextColor valueColor = (low && Boolean.TRUE.equals(widgetConfig.dynamicLowColor().get()))
        ? NamedTextColor.RED
        : TextColor.color(resolveColor(widgetConfig.valueColor().get(), now));
    Component valueComponent = Component.text(charge + " / " + capacity, valueColor);

    return Formatting.COLON.build(keyComponent, valueComponent, false, BRACKET_COLOR);
  }

  private static int resolveColor(Color color, long now) {
    if (color == null) {
      return TEXT_WHITE;
    }

    if (color.isChroma()) {
      float speed = color.getChromaSpeed();
      if (speed <= 0.0F) {
        speed = 1.0F;
      }
      long cycleMs = Math.max(400L, (long) (4000.0F / speed));
      float hue = (now % cycleMs) / (float) cycleMs;
      int rgb = Color.HSBtoRGB(hue, 0.85F, 1.0F) & 0x00FFFFFF;
      return (color.getAlpha() << 24) | rgb;
    }

    return color.get();
  }

  /**
   * Smoothly interpolates between {@code startArgb} (at {@code t = 0}) and
   * {@code endArgb} (at {@code t = 1}) in HSB space so transitions like Red -> Green
   * pass naturally through Orange and Yellow, falling back to RGB interpolation
   * when either color has near-zero saturation.
   */
  private static int interpolateColor(int startArgb, int endArgb, float t) {
    float clamped = Math.max(0.0F, Math.min(1.0F, t));
    int startA = (startArgb >>> 24) & 0xFF;
    int endA = (endArgb >>> 24) & 0xFF;
    int alpha = Math.round(startA + (endA - startA) * clamped);

    int startR = (startArgb >>> 16) & 0xFF;
    int startG = (startArgb >>> 8) & 0xFF;
    int startB = startArgb & 0xFF;
    int endR = (endArgb >>> 16) & 0xFF;
    int endG = (endArgb >>> 8) & 0xFF;
    int endB = endArgb & 0xFF;

    int[] startHsb = Color.RGBtoHSB(startR, startG, startB);
    int[] endHsb = Color.RGBtoHSB(endR, endG, endB);

    if (startHsb[1] < 5 || endHsb[1] < 5) {
      int r = Math.round(startR + (endR - startR) * clamped);
      int g = Math.round(startG + (endG - startG) * clamped);
      int b = Math.round(startB + (endB - startB) * clamped);
      return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    float startHue = startHsb[0] / 360.0F;
    float endHue = endHsb[0] / 360.0F;
    float hueDiff = endHue - startHue;
    if (hueDiff > 0.5F) {
      hueDiff -= 1.0F;
    } else if (hueDiff < -0.5F) {
      hueDiff += 1.0F;
    }
    float hue = startHue + hueDiff * clamped;
    if (hue < 0.0F) {
      hue += 1.0F;
    } else if (hue >= 1.0F) {
      hue -= 1.0F;
    }

    float saturation = (startHsb[1] + (endHsb[1] - startHsb[1]) * clamped) / 100.0F;
    float brightness = (startHsb[2] + (endHsb[2] - startHsb[2]) * clamped) / 100.0F;
    int rgb = Color.HSBtoRGB(hue, saturation, brightness) & 0x00FFFFFF;
    return (alpha << 24) | rgb;
  }
}
