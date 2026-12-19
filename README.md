<div align="center">

<!-- Falls du ein Banner hast, speichere es als .github/banner.png und entferne die Kommentar-Zeichen:
<img src=".github/banner.png" alt="FlyTotem Banner" width="100%" />
-->

# 🪶 FlyTotem

**Dein Sicherheitsnetz für das Totem der Flugkraft auf `horstblocks.de`.**

![Build](https://github.com/BalthasarBH/FlyTotem-laby/actions/workflows/build.yml/badge.svg)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11%20--%2026.3-brightgreen)
![LabyMod](https://img.shields.io/badge/LabyMod-4-blue)
![Server](https://img.shields.io/badge/Server-horstblocks.de-orange)

</div>

---

## ✨ Features

* **Smarte NBT-Erkennung:** Liest `minecraft:custom_data` → `PublicBukkitValues` direkt über die offizielle LabyMod 4 `DataComponentContainer`-API (ohne Reflection, ohne Streams).
* **Lore-Fallback:** Erkennt alternativ `"Flugkraft: <charge> / <capacity>"` in der Item-Lore.
* **Kein Spam:** Warnt pro Unterschreitung genau einmal – erst wieder, nachdem das Totem über den Schwellenwert aufgeladen wurde.
* **Voll konfigurierbar:**
  * Addon aktivieren/deaktivieren (`enabled`)
  * **Warn-Modus:** Chat (`FlyTotem » Dein Totem ist unter ... gefallen!`) oder Minecraft-Subtitle (`warningMode`)
  * **Warnschwelle:** `50` bis `500` Blöcke in `50`er-Schritten (Standard: `100`)
  * **Warnton:** Kein Ton, Pling, Glocke, Amboss, Level-Up oder Erfahrungskugel (`warningSound`)
  * **Optionaler Autofill-Hotkey:** Standardmäßig unbelegt, sendet auf Tastendruck `/totem fill` (`autofillHotkey`)
  * **Server-Filter:** Optional nur auf `horstblocks.de` aktiv (`onlyOnHorstBlocks`)
* **Mehrsprachig:** Deutsch (`de_de.json`) und Englisch (`en_us.json`).

## 🛠️ Build

```bash
# Projekt bauen
./gradlew build

# Release-JAR erstellen
./gradlew createReleaseJar
