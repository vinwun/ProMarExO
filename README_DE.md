# ProMarExO
###### Production Market Expansion Optimization
Ein dynamisches 2D-Strategie-Wirtschaftsspiel: Baue deine Produktion aus, verarbeite Rohstoffe und stelle Ausrüstung her, um gegen Gegner in der Kampagne zu bestehen.

Dies ist mein zweites Projekt, welches ich von Oktober 2022 bis Juli 2023 entwickelt und im November 2025 veröffentlicht habe.

## License
[![License: GPL-3.0-or-later](https://img.shields.io/badge/License-GPL--3.0--or--later-blue.svg)](LICENSE)
- Projektlizenz: `GPL-3.0-or-later` – Details siehe `LICENSE`
- Drittanbieter: Alle Bibliotheken in `libs/` stehen unter `Apache-2.0`

## Inhalt
- [Spielablauf](#spielablauf)
- [Strategiekonzept](#strategiekonzept)
- [Features](#features)
- [Ordnerstruktur](#ordnerstruktur)
- [Schnellstart](#schnellstart)
- [Speicherung](#speicherung)

## Spielablauf
- Ziel: Baue deine Produktion aus, verarbeite Rohstoffe und stelle Ausrüstung her, um gegen Gegner in der Kampagne zu bestehen
  ![Spielablauf](rsc/readme_img/city_small.png)
- Steuerung: Interaktionen mit Maus, Menü mit Esc, Keyboard-Shortcuts für [Features](#features) siehe Einstellungen im Spiel
- Fortschritt: Account‑basiert mit Zunahme der Produktionsfläche und Produktionsdiversität

## Strategiekonzept
- Vielerlei Produktionsketten mit verschiedenen Produktionsschritten
- Berücksichtigung von Input/Output-Verhältnissen, Produktionszeiten, Lagerkapazitäten und Transportwegen
- Stadtplanung notwendig für effiziente Platznutzung im verfügbaren Raster
- Ausbau der Produktionsfläche durch Besiegen von Gegnern in der Kampagne
  ![Strategiekonzept](rsc/readme_img/city_big.png)

## Features
- Bau-Menü zur Konstruktion von Produktionsstätten
- Lagerhaus als Speicherort für Rohstoffe und Produkte
- Kampagne zur Erweiterung der Produktionsfläche
- Runen zur Verbesserung der Produktion von Gebäuden
- Kommunikationsfunktion zwischen Spielern innerhalb des Spieles
- Szenarien mit speziellen Herausforderungen für Bonusbelohnungen
- Marktplatz zum Handeln mit anderen Spielern
  ![Features](rsc/readme_img/trading.png)
- Online‑Rangliste
- Einstellungen (Audio, Steuerung)

## Ordnerstruktur
- audio/: Audio-Dateien
- rsc/: Bild-Dateien
- saves/: lokaler Speicherort (Spielstände, Highscores), automatisch erstellt
- screenshots/: Screenshots, automatisch erstellt
- libs/: Drittanbieter-Bibliotheken (manuell eingebunden)
- src/: Quellcode
    - Main.java: Einstiegspunkt
    - game/: Spiellogik
    - managing/: Spielverwaltung (UI, Grafiken, Sounds)
    - saving/: Speicherung der Spielstände und Ranglisten

## Schnellstart
Variante 1: Quellcode klonen und in IDE importieren
1. Projektordner öffnen (`ProMarExO`)
2. Projekt‑SDK auf JDK 25+ setzen
3. Bibliotheken aus `libs/` als Projekt‑Libraries einbinden (falls nicht automatisch erkannt)
4. Run/Debug‑Konfiguration: Main‑Klasse `src/Main.java` ausführen

Variante 2: Exportiertes Projekt verwenden
1. Vorbereitetes ZIP (Release) von http://wunder-lich.de/promarexo/promarexo.html herunterladen und entpacken
2. JDK Version 25+ verfügbar haben
3. Unter Windows mit `ProMarExO.bat` starten

Erste Schritte im Spiel: Account anlegen (Benutzername, Passwort) und Tutorial abschließen

## Speicherung
- Online‑Speicherung (Spielstände, Ranglisten) via FTP nutzt `ProMarExO_FTP.properties` in der Projektwurzel
- Diese Datei ist NICHT im Repository (siehe `.gitignore`) und kann beim Besitzer angefragt werden
- Ohne diese Datei läuft das Spiel im Offline‑Modus (lokales Speichern)
- Beim nächsten Online‑Login wird der lokale Stand mit dem Serverstand ersetzt
