package de.horstblocks.flytotem.core.hud;

import de.horstblocks.flytotem.core.FlyTotemWarnAddon;
import de.horstblocks.flytotem.core.totem.FlyTotemTracker;
import de.horstblocks.flytotem.core.util.HorstBlocksServerCheck;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.gui.hud.binding.category.HudWidgetCategory;
import net.labymod.api.client.gui.hud.hudwidget.HudWidgetConfig;
import net.labymod.api.client.gui.hud.hudwidget.SimpleHudWidget;
import net.labymod.api.client.gui.hud.position.HudSize;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.state.ScreenCanvas;
import net.labymod.api.client.resources.ResourceLocation;

/**
 * Compact HUD widget displaying the current FlyTotem charge, capacity,
 * and a color-coded progress bar while holding a FlyTotem in the off-hand.
 */
public class FlyTotemHudWidget extends SimpleHudWidget<HudWidgetConfig> {

  private static final Icon TOTEM_ICON = Icon.texture(
      ResourceLocation.create("minecraft", "textures/item/totem_of_undying.png")
  );

  private static final float PADDING = 4.0F;
  private static final float ICON_SIZE = 14.0F;
  private static final float GAP = 4.0F;
  private static final float BAR_GAP = 3.0F;
  private static final float BAR_HEIGHT = 3.0F;
  private static final float MIN_WIDTH = 110.0F;

  private static final int BACKGROUND_COLOR = 0x66000000;
  private static final int BAR_TRACK_COLOR = 0x88222222;
  private static final int TEXT_NORMAL_COLOR = 0xFFFFFFFF;
  private static final int TEXT_LOW_COLOR = 0xFFFF5555;

  private static final int BAR_COLOR_HIGH = 0xFF55FF55;
  private static final int BAR_COLOR_MEDIUM = 0xFFFFD700;
  private static final int BAR_COLOR_LOW = 0xFFFF9500;
  private static final int BAR_COLOR_CRITICAL = 0xFFFF3B30;

  private static final int PREVIEW_CHARGE = 100;
  private static final int PREVIEW_CAPACITY = 1000;

  private final FlyTotemWarnAddon addon;

  public FlyTotemHudWidget(FlyTotemWarnAddon addon) {
    super("flytotem_charge", HudWidgetConfig.class);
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
    FlyTotemTracker tracker = this.addon.tracker();
    boolean holding = tracker.isHoldingTotem();
    int charge = holding ? tracker.currentCharge() : PREVIEW_CHARGE;
    int capacity = holding ? tracker.maxCapacity() : PREVIEW_CAPACITY;

    Component label = Component.translatable(
        "horstblocks_flytotem.hudWidget.flytotem_charge.display",
        Component.text(String.valueOf(charge)),
        Component.text(String.valueOf(capacity))
    );

    ScreenCanvas canvas = context.canvas();
    float textWidth = canvas.getTextWidth(label);
    float textHeight = canvas.getLineHeight();
    float topRowHeight = Math.max(ICON_SIZE, textHeight);
    float totalWidth = Math.max(MIN_WIDTH, PADDING + ICON_SIZE + GAP + textWidth + PADDING);
    float totalHeight = PADDING + topRowHeight + BAR_GAP + BAR_HEIGHT + PADDING;

    size.set(totalWidth, totalHeight);
    if (!phase.canRender()) {
      return;
    }

    int configuredThreshold = this.addon.configuration().warningThreshold().get();
    int maxAllowed = capacity >= 20
        ? Math.max(10, ((capacity / 2) / 10) * 10)
        : configuredThreshold;
    int threshold = Math.min(configuredThreshold, maxAllowed);
    boolean low = charge <= threshold;
    float progress = capacity > 0
        ? Math.max(0.0F, Math.min(1.0F, (float) charge / (float) capacity))
        : 0.0F;

    int textColor = low ? TEXT_LOW_COLOR : TEXT_NORMAL_COLOR;
    int barColor = resolveBarColor(charge, threshold, low, progress);

    canvas.submitRelativeRect(0.0F, 0.0F, totalWidth, totalHeight, BACKGROUND_COLOR);

    float iconY = PADDING + (topRowHeight - ICON_SIZE) * 0.5F;
    canvas.submitIcon(TOTEM_ICON, PADDING, iconY, ICON_SIZE, ICON_SIZE);

    float textX = PADDING + ICON_SIZE + GAP;
    float textY = PADDING + (topRowHeight - textHeight) * 0.5F;
    canvas.submitComponent(label, textX, textY, textColor, 0);

    float barY = PADDING + topRowHeight + BAR_GAP;
    float barWidth = totalWidth - (PADDING * 2.0F);
    canvas.submitRelativeRect(PADDING, barY, barWidth, BAR_HEIGHT, BAR_TRACK_COLOR);
    if (progress > 0.0F) {
      canvas.submitRelativeRect(PADDING, barY, barWidth * progress, BAR_HEIGHT, barColor);
    }
  }

  private static int resolveBarColor(int charge, int threshold, boolean low, float progress) {
    if (low) {
      return charge <= threshold / 2 ? BAR_COLOR_CRITICAL : BAR_COLOR_LOW;
    }
    return progress > 0.5F ? BAR_COLOR_HIGH : BAR_COLOR_MEDIUM;
  }
}
