package de.horstblocks.flytotem.core;

import de.horstblocks.flytotem.core.hud.FlyTotemHudWidget;
import de.horstblocks.flytotem.core.listener.FlyTotemActionBarListener;
import de.horstblocks.flytotem.core.listener.FlyTotemKeyListener;
import de.horstblocks.flytotem.core.listener.FlyTotemTickListener;
import de.horstblocks.flytotem.core.totem.FlyTotemTracker;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.client.gui.screen.widget.Widget;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget;
import net.labymod.api.configuration.settings.Setting;
import net.labymod.api.configuration.settings.SettingHandler;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class FlyTotemWarnAddon extends LabyAddon<FlyTotemConfiguration> {

  private static final float DEFAULT_MAX_THRESHOLD = 500.0F;
  private static final float MIN_THRESHOLD = 10.0F;

  private final FlyTotemTracker tracker = new FlyTotemTracker();

  @Override
  protected void enable() {
    this.registerSettingCategory();
    this.configureDynamicThresholdSlider();

    this.labyAPI().hudWidgetRegistry().register(new FlyTotemHudWidget(this));
    this.registerListener(new FlyTotemTickListener(this));
    this.registerListener(new FlyTotemKeyListener(this));
    this.registerListener(new FlyTotemActionBarListener(this));
  }

  @Override
  protected Class<FlyTotemConfiguration> configurationClass() {
    return FlyTotemConfiguration.class;
  }

  public FlyTotemTracker tracker() {
    return this.tracker;
  }

  private void configureDynamicThresholdSlider() {
    Setting thresholdSetting = this.labyAPI().coreSettingRegistry()
        .findSetting(new CharSequence[]{"horstblocks_flytotem", "settings", "warningThreshold"})
        .orElse(null);
    if (thresholdSetting == null || !thresholdSetting.isElement()) {
      return;
    }

    thresholdSetting.asElement().setHandler(new SettingHandler() {
      @Override
      public void created(Setting setting) {
      }

      @Override
      public void initialized(Setting setting) {
        int maxCapacity = FlyTotemWarnAddon.this.tracker.maxCapacity();
        float maxSlider = maxCapacity >= 20
            ? Math.max(MIN_THRESHOLD, ((maxCapacity / 2) / 10) * 10.0F)
            : DEFAULT_MAX_THRESHOLD;

        Widget[] widgets = setting.asElement().getWidgets();
        if (widgets == null) {
          return;
        }

        for (int i = 0; i < widgets.length; i++) {
          if (widgets[i] instanceof SliderWidget slider) {
            slider.range(MIN_THRESHOLD, maxSlider);
            if (slider.getValue() > maxSlider) {
              slider.setValue(maxSlider);
            }
          }
        }
      }
    });
  }
}
