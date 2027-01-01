# `make vorabversion` und `make vorabversion-probe` — legen eine lokale Vorabversion der BLF-Module ab und prüfen sie

## Vertrag

Beide Targets sind kein Gate. `make vorabversion` stellt die BLF-Module eines Commits für andere Repositorys desselben
Rechners bereit. `make vorabversion-probe` belegt an einem eigenen Klon des Commits `HEAD`, dass die Ablage den Inhalt
nach [`SPEC-1015`](../../spec/specification.md#spec-1015--lokale-vorabversion) trägt und dass ein Verbraucher mit
Gradle und einer mit Maven sie außerhalb des Checkouts nutzen. Die Anleitung für Verbraucher steht in
[Lokale Vorabversion](../../docs/developer/bauen-und-testen.md#lokale-vorabversion).

`make vorabversion` und alles andere in der Probe laufen ohne Netz; Maven lädt beim ersten Lauf der Probe Plugins und
Kotlin aus Maven Central. Die Gates laufen ohne Netz, deshalb gehört die Probe nicht zu `make gates`.

Der Ablageprüfer hält die Ablage gegen Verzeichnisse und Build-Dateien des Checkouts, nicht gegen die Modulliste von
Gradle. Persönliche Ignore-Quellen des Benutzers stellt die Probe selbst. · seit slice-827

## Grenze — was das Grün nicht abdeckt

1. **Betrieb gegen PostgreSQL** — Die Probe lädt Persistenzadapter und JDBC-Treiber und leitet ein Schema ab; sie
   startet keine Datenbank. Den Betrieb belegen die E2E-Läufe der Referenzanwendung. Permanent.
2. **Release** — Signatur, SBOM, Provenienz und Kompatibilität prüft sie nicht; `SPEC-1015` Nr. 1 schließt sie aus.
   Permanent.
3. **Änderungen im Arbeitsbaum** — Gegenstand ist der Commit; die Probe meldet Änderungen, prüft sie aber nicht.
   Permanent.
4. **Plugins des Maven-Verbrauchers** — Ihre Version ist gepinnt, eine Prüfsumme trägt das Repository nicht. Sie gehören
   allein zum Verbraucher der Probe, nicht zum Build, und kein Artefakt enthält sie. Permanent.
5. **Nicht versionierte `.gitignore`** — Nennt eine solche Datei sich selbst, sieht `make vorabversion` weder sie noch
   die Dateien, die sie ausblendet; in einem Quellverzeichnis können diese im JAR liegen. Der Fall entsteht allein durch
   eine eigens dort angelegte Datei, und die Probe stellt ihn nicht. Permanent.

## Ausgabe und Ausgänge

`make vorabversion` nennt die Version, ihr Verzeichnis und je Modul der Matrix ohne Hauptquelle eine Zeile.

| Exit des Skripts | `tools/repo/vorabversion.sh` | `tools/repo/vorabversion-probe.sh` |
|---|---|---|
| 0 | abgelegt oder schon vorhanden | jede Zelle `PASS` |
| 1 | der Bau scheitert, nichts abgelegt | mindestens eine Zelle `FAIL`, mit Befund |
| 2 | Stand nicht vollständig committet, Historie gekürzt, Ablage im Checkout oder Werkzeug fehlt | der Aufbau scheitert |

`make` selbst meldet jeden Fehlschlag mit 2. Die Probe schreibt je Zelle eine Zeile `PASS V-<n>` oder `FAIL V-<n>`. Eine
Zeile `Gegenprobe` ist `PASS`, wenn der Verbraucher an der veränderten Ablage aus dem genannten Grund scheitert.

`bash tools/repo/vorabversion-probe.sh ablage` lässt die Verbraucher aus. `VORABVERSION_PROBE_ARBEIT` nennt ein
Arbeitsverzeichnis außerhalb des Checkouts, das liegen bleibt; ein späterer Lauf nutzt Klon und Übersetzung darin.

## Sperren

- `der Arbeitsbaum weicht vom Commit ab` — eine geänderte, gelöschte oder neue Datei → committen oder entfernen; eine
  Datei, die allein `core.excludesFile` oder `.git/info/exclude` nennt, zählt als neu
- `Module mit Hauptquellen fehlen in der Matrix` — ein Projekt unter `blf/` ohne Zeile in `SPEC-107` → Zeile ergänzen
- `die Historie ist gekuerzt` — der Klon kennt nicht jeden Commit → `git fetch --unshallow`
- `Gradle-Distribution … fehlt` → `make build-fetch`
- Maven findet ein Plugin nicht → ein Lauf der Probe mit Netz; danach liegt es unter `build/vorabversion-probe/m2`

## Bindung

Kein Gate · [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) ·
[LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) ·
[ADR-0063](../../docs/plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
