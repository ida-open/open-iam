# Belege zu ADR-0023

| Probe | Verzeichnis | Images |
|---|---|---|
| Serialisierung der Audit-Appends am Kettenkopf (Lauf vom 2026-11-30, vorläufig) | `audit-kette-pg19/` | `postgres:19-alpine@sha256:cac45fb483caee3668946088a1c0532db89d5285c28dbfeac889b4068296e06f` |

Gemessen ist mit reinem SQL, nicht über Driving Ports; Schema und Anweisungen sind keine Vorlage für das Framework.
Aufruf: `bash docs/plan/adr/belege/0023/audit-kette-pg19/lauf.sh [protokolldatei]`; er braucht Docker Compose, dauert
rund 25 Minuten und überschreibt ohne Angabe [`protokoll/messlauf.txt`](audit-kette-pg19/protokoll/messlauf.txt).
Beim Ablegen geändert: allein die Aufrufzeile im Kopf von `lauf.sh`; dieses `README.md` ersetzt das der Probe.
Was die Ausgabe zeigt und was nicht, steht im
[Messbericht](../../../planning/messbericht-slice-001-stufe-1.md).

## Dateien in `audit-kette-pg19/`

| Datei | Inhalt |
|---|---|
| `compose.yaml` | Datenbank (3 vCPU, 4 GB) und Lastgenerator (1 vCPU, 1 GB) im internen Netz |
| `schema.sql` | Objekte (100000 zu je 10 Attributen), Rechtezähler, Kettenkopf, Ereignisse, Outbox |
| `mutation.sql` | eine Mutationstransaktion für `pgbench` |
| `lesen.sql` | Lesen eines Objekts |
| `pruefen.sql` | Prüfung der Kette |
| `messen.sh` | Messreihen und Gegenproben im Container |
| `lauf.sh` | Auf- und Abbau der Umgebung |

## Was eine Transaktion tut

1. Rechtezähler: geteilt gesperrt (`geteilt`) oder erhöht (`exklusiv`).
2. Objekt lesen; Rechenzeit je Auftrag als Pause des Lastgenerators (er verbraucht dabei keine CPU).
3. Objekt mit Version schreiben, Outbox-Zeile einfügen.
4. Kettenkopf sperren, Ereignis mit Vorgänger-Hash und SHA-256 einfügen, Kettenkopf fortschreiben, Commit.

Jede Anweisung ist ein eigener Umlauf zwischen Lastgenerator und Datenbank.

## Messgrößen

| Name im Protokoll | Spanne |
|---|---|
| `warten` | Sperre am Kettenkopf angefragt bis erhalten |
| `halten_bis_commit` | erhalten bis vor dem Commit |
| `commit` | vor dem Commit bis zur nächsten Anweisung danach, einschließlich eines Umlaufs |
| `seriell` | erhalten bis nach dem Commit; um höchstens einen Umlauf länger als die Sperrdauer |

Die Zeitpunkte entstehen am Datenbankserver. Die Läufe, die sie schreiben, führen nach dem Commit eine Anweisung
mehr aus; Durchsatz und Beschleunigung stammen deshalb aus Läufen ohne Messzeilen.
