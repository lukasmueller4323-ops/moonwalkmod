# Moonwalk-Mod (Fabric, Minecraft Java 26.3)

## Was die Mod macht
- **Numpad-+** schaltet die Mod ein/aus (Standardtaste). Ändern: *Optionen > Steuerung > Tastenbelegung > Moonwalk*.
- Mod an + **S gedrückt halten** (rückwärts laufen):
  - Beine machen den Moonwalk (Fuß gleitet flach nach hinten, anderes Bein auf dem Ballen)
  - weißer Hut erscheint in der rechten Hand, wird auf den Kopf gesetzt, Hand bleibt am Hutrand
  - Billie Jean läuft
  - **Free Look**: Kamera wechselt nach hinten und lässt sich mit der Maus frei um die Figur drehen, während du weiterläufst
- S loslassen oder Mod ausschalten: Hut weg, Musik aus, Kamera wie vorher.
- Voraussetzung im Spiel: Fabric Loader + **Fabric API** für 26.3.

## Schritt 1: Dein Lied einbauen (optional, aber ohne geht es nur stumm)
Das Lied liegt nicht bei (Urheberrecht). Du brauchst eine eigene Datei im Format **OGG**
(MP3 -> OGG z. B. mit Audacity: *Datei > Exportieren > OGG*).
Nenne sie exakt `billie_jean.ogg` und lege sie hier ab:

    src/main/resources/assets/moonwalk/sounds/billie_jean.ogg

Alternativ nachträglich in die fertige .jar: Die .jar ist ein ZIP. Mit 7-Zip öffnen und die Datei
nach `assets/moonwalk/sounds/` ziehen. Bitte die .jar mit dem Lied nicht weitergeben.

## Schritt 2: Die .jar bauen lassen (ohne Programmieren, über GitHub)
1. Kostenloses Konto auf github.com erstellen.
2. Oben rechts **+ > New repository**, Name z. B. `moonwalk`, **Create repository**.
3. **uploading an existing file** klicken, den **gesamten Inhalt** dieses Ordners hineinziehen
   (auch den Ordner `.github`, `src` usw.) und **Commit changes** klicken.
4. Oben auf den Reiter **Actions**. Der Bau startet automatisch (2 bis 5 Minuten).
5. Wenn der Lauf einen grünen Haken hat: anklicken, unten bei **Artifacts** auf `moonwalk-mod` klicken.
   Du bekommst ein ZIP mit der fertigen `moonwalk-1.0.0.jar`.
6. Die .jar in den Ordner `mods` deines Minecraft-Ordners legen (zusammen mit Fabric API).

**Wenn der Lauf rot ist:** Auf den roten Lauf klicken, den Fehlertext kopieren und mir schicken.
Ich passe den Code an. Bei neuen Minecraft-Versionen kommt das vor, weil ich den Code
nicht selbst übersetzen und testen konnte.

## Alternative: lokal bauen
JDK 25 und Gradle 9.7 installieren, im Projektordner `gradle build` ausführen.
Die .jar liegt dann in `build/libs/` (die Datei ohne `-sources`).
