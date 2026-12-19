package de.horstblocks.flytotem.core;

import net.labymod.api.addon.AddonConfig;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.KeybindWidget.KeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.configuration.loader.annotation.ConfigName;
import net.labymod.api.configuration.loader.property.ConfigProperty;

@ConfigName("settings")
public class FlyTotemConfiguration extends AddonConfig {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @SliderSetting(min = 50.0F, max = 500.0F, steps = 50.0F)
  private final ConfigProperty<Integer> warningThreshold = new ConfigProperty<>(100);

  @SwitchSetting
  private final ConfigProperty<Boolean> soundEnabled = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> onlyOnHorstBlocks = new ConfigProperty<>(false);

  @SwitchSetting
  private final ConfigProperty<Boolean> enableAutofillHotkey = new ConfigProperty<>(false);

  @KeyBindSetting
  private final ConfigProperty<Key> autofillHotkey = new ConfigProperty<>(Key.NONE);

  @Override
  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<Integer> warningThreshold() {
    return this.warningThreshold;
  }

  public ConfigProperty<Boolean> soundEnabled() {
    return this.soundEnabled;
  }

  public ConfigProperty<Boolean> onlyOnHorstBlocks() {
    return this.onlyOnHorstBlocks;
  }

  public ConfigProperty<Boolean> enableAutofillHotkey() {
    return this.enableAutofillHotkey;
  }

  public ConfigProperty<Key> autofillHotkey() {
    return this.autofillHotkey;
  }
}
