<div align="center">

<img src="https://cdn.balthasarbh.de/FlyTotem-Totem.jpeg" alt="FlyTotem Banner" width="100%" />

# 🪶 FlyTotem

**Dein LabyMod-4-Addon für das Totem der Flugkraft auf `horstblocks.de`.**

![LabyAddon Build](https://github.com/BalthasarBH/FlyTotem-laby/actions/workflows/build.yml/badge.svg)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11%20--%2026.3-brightgreen)
![LabyMod](https://img.shields.io/badge/LabyMod-4-blue)
![Server](https://img.shields.io/badge/Server-horstblocks.de-orange)

</div>

---

## ✨ Kurz erklärt

Mit dem **FlyTotem-Addon** fällst du auf `horstblocks.de` nicht mehr aus Versehen vom Himmel, weil dein Totem leer ist:

* **Live-Anzeige (HUD-Widget):** Zeigt dir deine aktuelle Flugkraft als Balken direkt im Spiel an – frei verschiebbar über den LabyMod-HUD-Editor.
* **Rechtzeitige Warnung:** Warnt dich einmalig per Chat oder schlichtem Subtitle (+ wählbarem Sound), sobald deine Flugkraft knapp wird. Kein Spam!
* **Frei einstellbar:** Du wählst die Warnschwelle in **10er-Schritten** bis maximal zur Hälfte deiner Totem-Kapazität.
* **Doppelte Anzeige ausblendbar:** Die serverseitige `Flugkraft:`-Zeile unten lässt sich auf Wunsch direkt in den Einstellungen ausblenden.
* **Optionaler Autofill-Hotkey:** Ein Tastendruck sendet `/totem fill`, damit du nicht erst den Chat öffnen musst (standardmäßig unbelegt).
* **Nur auf `horstblocks.de`:** Auf anderen Servern hält das Addon automatisch die Füße still.

---

<details>
<summary><b>🛠️ Technische Details (für Interessierte)</b></summary>

* **NBT / Data Components:** Liest `minecraft:custom_data` → `PublicBukkitValues` (`horstblocks:tool`, `horstblocks:fly_charge`, `horstblocks:fly_capacity`) direkt über die offizielle LabyMod 4 `DataComponentContainer`-API aus.
* **Lore-Fallback:** Falls nötig, werden beide Werte aus `"Flugkraft: <charge> / <capacity>"` in der Item-Lore geparst.
* **Dynamischer Schwellenwert:** `min = 10`, `max = fly_capacity / 2`, Schrittweite `10`.
* **Kein Spam (Edge-Trigger):** Löst pro Unterschreitung genau einmal aus und setzt sich erst zurück, wenn `fly_charge` wieder über dem Schwellenwert liegt.
* **Store-konform:** Komplett ohne Java Streams, ohne Reflection und ohne `System.out.println`. Keine zusätzlichen Berechtigungen (`permissions`) erforderlich.
* **Sprachen:** Vollständig lokalisiert über `de_de.json` und `en_us.json`.

</details>

## 🚀 Selbst bauen

```bash
# Projekt bauen
./gradlew build

# Release-JAR erstellen
./gradlew createReleaseJar
