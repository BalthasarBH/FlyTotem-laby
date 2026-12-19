# FlyTotem Warn

LabyMod 4 Addon für **horstblocks.de** (Minecraft **1.21.11 – 26.3**).

Überwacht das **Totem der Flugkraft** in der Nebenhand (`minecraft:totem_of_undying` mit `horstblocks:tool = "fly_totem"`) und warnt den Spieler einmalig per Actionbar (und optionalem Warnton), sobald die verbleibende Flugkraft (`horstblocks:fly_charge`) den konfigurierten Schwellenwert unterschreitet.

## Funktionen

- **Data-Component-Erkennung:** Liest `minecraft:custom_data` -> `PublicBukkitValues` über die offizielle LabyMod 4 `DataComponentContainer`-API aus (ohne Reflection, ohne Streams, komplett versionsunabhängig).
- **Lore-Fallback:** Erkennt alternativ `"Flugkraft: <charge> / <capacity>"` in der Item-Lore.
- **Anti-Spam:** Warnt pro Unterschreitung genau einmal, bis das Totem wieder über den Schwellenwert aufgeladen wurde.
- **Konfigurierbar in den LabyMod-Einstellungen:**
  - Addon aktivieren/deaktivieren (`enabled`)
  - Warn-Schwellenwert: `50` bis `500` in `50`er-Schritten (Standard: `100`)
  - Optionaler Warnton (`soundEnabled`)
  - Optionaler Server-Filter für `horstblocks.de` (`onlyOnHorstBlocks`)
  - Optionaler Autofill-Hotkey (`enableAutofillHotkey` & `autofillHotkey` zum Ausführen von `/totem fill`)
- **Mehrsprachig:** Deutsch (`de_de.json`) und Englisch (`en_us.json`).

## Build

```bash
./gradlew build
```

Für ein Release-JAR:

```bash
./gradlew createReleaseJar
```
