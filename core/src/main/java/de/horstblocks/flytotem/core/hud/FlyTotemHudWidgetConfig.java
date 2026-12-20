package de.horstblocks.flytotem.core.hud;

import java.util.List;
import java.util.Set;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.hud.hudwidget.HudWidgetConfig;
import net.labymod.api.client.gui.screen.widget.widgets.input.ButtonWidget.ButtonSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget.TextFieldSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.color.ColorPickerWidget.ColorPickerSetting;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.Setting;
import net.labymod.api.configuration.settings.annotation.SettingRequires;
import net.labymod.api.util.Color;
import net.labymod.api.util.MethodOrder;

/**
 * Streamlined, German-localized configuration for {@link FlyTotemHudWidget}.
 */
public class FlyTotemHudWidgetConfig extends HudWidgetConfig {

  private static final Set<String> APPEARANCE_SETTING_IDS = Set.of(
      "showIcon",
      "customLabel",
      "labelColor",
      "valueColor",
      "dynamicLowColor",
      "backgroundEnabled",
      "backgroundColor",
      "showProgressBar",
      "barThickness",
      "dynamicBarColor",
      "barFullColor",
      "barEmptyColor",
      "barColor"
  );

  @SwitchSetting
  private final ConfigProperty<Boolean> showIcon = new ConfigProperty<>(true);

  @TextFieldSetting(maxLength = 32)
  private final ConfigProperty<String> customLabel = new ConfigProperty<>("");

  @ColorPickerSetting(chroma = true, chromaSpeed = true)
  private final ConfigProperty<Color> labelColor = new ConfigProperty<>(Color.WHITE);

  @ColorPickerSetting(chroma = true, chromaSpeed = true)
  private final ConfigProperty<Color> valueColor = new ConfigProperty<>(Color.WHITE);

  @SwitchSetting
  private final ConfigProperty<Boolean> dynamicLowColor = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> backgroundEnabled = new ConfigProperty<>(true);

  @SettingRequires("backgroundEnabled")
  @ColorPickerSetting(alpha = true, chroma = true, chromaSpeed = true)
  private final ConfigProperty<Color> backgroundColor = new ConfigProperty<>(Color.of(0x66000000));

  @SwitchSetting
  private final ConfigProperty<Boolean> showProgressBar = new ConfigProperty<>(true);

  @SettingRequires("showProgressBar")
  @SliderSetting(min = 1.0F, max = 8.0F, steps = 1.0F)
  private final ConfigProperty<Integer> barThickness = new ConfigProperty<>(3);

  @SettingRequires("showProgressBar")
  @SwitchSetting
  private final ConfigProperty<Boolean> dynamicBarColor = new ConfigProperty<>(true);

  @ColorPickerSetting(chroma = true, chromaSpeed = true)
  private final ConfigProperty<Color> barFullColor = new ConfigProperty<>(Color.of(0xFF55FF55));

  @ColorPickerSetting(chroma = true, chromaSpeed = true)
  private final ConfigProperty<Color> barEmptyColor = new ConfigProperty<>(Color.of(0xFFFF3B30));

  @ColorPickerSetting(chroma = true, chromaSpeed = true)
  private final ConfigProperty<Color> barColor = new ConfigProperty<>(Color.GREEN);

  public FlyTotemHudWidgetConfig() {
    this.barFullColor.visibilitySupplier(() ->
        Boolean.TRUE.equals(this.showProgressBar.get())
            && Boolean.TRUE.equals(this.dynamicBarColor.get()));
    this.barEmptyColor.visibilitySupplier(() ->
        Boolean.TRUE.equals(this.showProgressBar.get())
            && Boolean.TRUE.equals(this.dynamicBarColor.get()));
    this.barColor.visibilitySupplier(() ->
        Boolean.TRUE.equals(this.showProgressBar.get())
            && !Boolean.TRUE.equals(this.dynamicBarColor.get()));
  }

  public ConfigProperty<Boolean> showIcon() {
    return this.showIcon;
  }

  public ConfigProperty<String> customLabel() {
    return this.customLabel;
  }

  public ConfigProperty<Color> labelColor() {
    return this.labelColor;
  }

  public ConfigProperty<Color> valueColor() {
    return this.valueColor;
  }

  public ConfigProperty<Boolean> dynamicLowColor() {
    return this.dynamicLowColor;
  }

  public ConfigProperty<Boolean> backgroundEnabled() {
    return this.backgroundEnabled;
  }

  public ConfigProperty<Color> backgroundColor() {
    return this.backgroundColor;
  }

  public ConfigProperty<Boolean> showProgressBar() {
    return this.showProgressBar;
  }

  public ConfigProperty<Integer> barThickness() {
    return this.barThickness;
  }

  public ConfigProperty<Boolean> dynamicBarColor() {
    return this.dynamicBarColor;
  }

  public ConfigProperty<Color> barFullColor() {
    return this.barFullColor;
  }

  public ConfigProperty<Color> barEmptyColor() {
    return this.barEmptyColor;
  }

  public ConfigProperty<Color> barColor() {
    return this.barColor;
  }

  @MethodOrder(after = "barColor")
  @ButtonSetting
  public void resetToDefaults(Setting buttonSetting) {
    this.showIcon.reset();
    this.customLabel.reset();
    this.labelColor.reset();
    this.valueColor.reset();
    this.dynamicLowColor.reset();
    this.backgroundEnabled.reset();
    this.backgroundColor.reset();
    this.showProgressBar.reset();
    this.barThickness.reset();
    this.dynamicBarColor.reset();
    this.barFullColor.reset();
    this.barEmptyColor.reset();
    this.barColor.reset();

    Setting parent = buttonSetting != null ? buttonSetting.parent() : null;
    if (parent != null) {
      List<Setting> children = parent.values();
      for (int i = 0; i < children.size(); i++) {
        Setting child = children.get(i);
        if (child != null && APPEARANCE_SETTING_IDS.contains(child.getId())) {
          child.reset();
        }
      }
    }

    Laby.labyAPI().hudWidgetRegistry().saveConfig();
    Laby.labyAPI().hudWidgetRegistry().updateHudWidgets("reset");
  }
}
