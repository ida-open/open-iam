# Paarprobe zum Rechnerbudget

Die Probe vergleicht Embedded × Embedded und Embedded × Keycloak getrennt. Beide Bäume stehen auf derselben
Revision. Das Experiment liefert keine Abschlussstempel. Jeder Fachlauf behält seine eigenen Abschlussnachweise.

Die Startprüfung folgt [ADR-0240](../../0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
Die Messberichte beschreiben den damaligen Stand. Den Treiber mit der früheren CPU-Summenprüfung enthält
der Commit `c783a9ad1`. Die geänderte Startentscheidung allein ersetzt keinen Paarversuch.

## Aufbau

- Von einem sauberen Repository aus zwei eigene Bäume „../adr239-mix-a“ und „../adr239-mix-b“ am selben Liefercommit mit
  `bash tools/repo/worktree-add.sh` anlegen. Gradle-Verzeichnisse, temporäre Dateien und Testberichte trennen.
- Der Versuchsleiter reserviert das Zeitfenster gegenüber anderen schweren Prüfungen. Die Sperrdatei im
  Benutzerverzeichnis koordiniert Teilnehmer des Versuchs. Für andere Benutzer oder nicht teilnehmende
  Startskripte gibt es keine automatische Sperre. Nur mit exklusiver Koordination des Rechners messen.
  Reservierungen enthalten PID, Startzeit des Prozesses und Boot-Kennung. Ein verwaister oder unlesbarer Platz
  blockiert auch dann, wenn noch genug Budget für den nächsten Lauf frei wäre.
- Der Gradle-Scope umfasst alle Kindprozesse und erhält 300 % CPU, 3 GiB und keinen Swap.
  PostgreSQL erhält 200 % und 1 GiB.
  Je Archiv sind 100 % und 512 MiB angesetzt.
  Embedded berücksichtigt vier Archivplätze (Anwendung und bis zu drei Fixtures).
  Ein Embedded-Lauf reserviert 6 GiB, zwei Läufe reservieren 12 GiB vor der Hostreserve.
  Keycloak reserviert zwei Archivplätze sowie 200 % und 1,5 GiB für Keycloak selbst.
  Ein Keycloak-Lauf reserviert 6,5 GiB. Zusammen mit Embedded und 2 GiB Hostreserve sind es 14,5 GiB.
  Die CPU-Kapazität und die Hostreserve von 200 % beschreiben den Messrechner. Der erste Wert in `limits`
  einer Platzdatei dokumentiert die CPU-Limits. Nur der zweite Wert belegt RAM im gemeinsamen Budget.
  Der Treiber prüft die tatsächlichen Grenzen von Scope und Diensten weiterhin gegen das jeweilige Profil.
- Compose-Dateien der Referenzanwendung am gemessenen Commit bestimmen die genauen Image-Digests.
  Der lokale Linux-Versuch verwendet `pgrep` für die Prozessliste und `systemctl --user` für den Scope-Pfad.
  Das Werkzeuginventar führt beide mit einer optionalen Anwesenheitsprüfung.
  Die Tools verwenden die lokalen Docker- und systemd-Benutzerdienste. Ein Runner mit gemeinsamem Speicherpfad,
  gleicher Portbelegung oder gleichem Volume scheidet aus.

## Ablauf

In einem eigenen Benutzer-Scope mit 384 MiB und 100 % CPU sowie einer äußeren Laufzeitgrenze von 15.000 Sekunden
`python3 -I` mit dem Verzeichnis dieser Probe im Modulpfad ausführen. `budget.py` führt die Negativkontrollen aus.
`paar.py` erwartet einen neuen Ausgabeordner und die Gruppen des gewählten Profils.

| Profil | Gruppen in Aufrufreihenfolge |
|---|---|
| `embedded` | `econtrol epaira,epairb esurvivor,eabort` |
| `mix` | `epair,kpair kcontrol econtrol ksurvivor,eabort esurvivor,kabort` |

Beispiel für den Treiber aus der Repository-Wurzel im begrenzten Scope.

```bash
probe="$PWD/docs/plan/adr/belege/0239"
python3 -IB - "$probe" /tmp/adr239-mix epair,kpair kcontrol econtrol ksurvivor,eabort esurvivor,kabort <<'PY'
import runpy
import sys
sys.path.insert(0, sys.argv.pop(1))
runpy.run_module("paar", run_name="__main__")
PY
```

Die Standardausgabe und den Fehlerstrom nach `<Ausgabeordner>.log` umleiten. Der Treiber vergleicht selbst
die Container, Netze, Volumes, veröffentlichten Ports und beschreibbaren Mounts beider Läufe. Dabei zählen
pro Target nur neue Laufkennungen aus dem jeweiligen Arbeitsbaum. In einem zweiten begrenzten Scope zusätzlich
`trennung.py <Ausgabeordner> <PID-des-Treibers>` aufrufen. Der Beobachter protokolliert nur Ressourcenkennungen.
Ein Exit ungleich null des Treibers sperrt die Freigabe. Die Sperre gilt bis zur Fehleranalyse, zum belegten
Ressourcenabbau und zur erfolgreichen Wiederholung der betroffenen und aller folgenden Gruppen. Nach einem Abbruch
die Labels der eigenen Compose-Projekte auf verbliebene Container, Netze und Volumes prüfen. Eine verwaiste
Reservierung erst nach belegtem Abbau lösen.

Eine frühere Gruppe darf nur zählen, wenn sie vor dem Fehler isoliert mit Exit 0 abgeschlossen wurde und der Fehler
sie nachweislich nicht betrifft. Commit, Rechner und Limits müssen übereinstimmen, die Falllisten vollständig und
der Abbau geprüft sein. Bei jeder Unklarheit die gesamte Messreihe wiederholen.

Der kontrollierte Abbruch setzt ein SIGINT an die eigene Prozessgruppe. Nach dem Prozessende sucht der Treiber
verbliebene Archiv-Fixtures des abgebrochenen Laufs. Er akzeptiert nur eine seit dem Start neue Laufkennung
aus dem eigenen Arbeitsbaum mit dem Zusatz `-iam-` und acht kleinen Hexadezimalstellen. Für den gezielten Abbau
mit `docker compose down -v` muss das Compose-Projektlabel genau übereinstimmen. Bei Fehler oder Restbeständen
bleibt der Platz gesperrt. Der Nachweis betrifft diesen kontrollierten Abbruch im Versuchstreiber.

`vergleich.py <Ausgabeordner> <Profil>` gleicht die sortierten JUnit-Fälle einschließlich Klassen, Namen und Status ab.
Anschließend prüft `beleg.py <Ausgabeordner> <Profil>` Zeitfenster, Messwerte, Fallzahlen und SHA-256
der JSON-Dateien gegen das Treiberprotokoll. Die Namen geben an,
welcher Lauf abgebrochen wird. In jeder Abbruchprobe muss der linke Lauf nach dem Abbruch des rechten weiterarbeiten.
Für Keycloak zählen nur vollständige Falllisten von `keycloakTest` und `ganzerWegTest` gemeinsam.
Jedes Target hat seine eigene serielle Referenz. Die Auswertung setzt alle abgeschlossenen Gruppen voraus.
Der Modulpfad für `beleg.py` und `vergleich.py` wird wie beim Treiber gesetzt, jeweils mit dem Modulnamen
`beleg` oder `vergleich` und dem Profil als letztem Argument. Ein Exit ungleich null der Begleitmessung
oder der Auswertung sperrt ebenfalls die Freigabe.
Die Rohdaten enthalten temporäre Pfade und Laufkennungen. Ins Repository kommen die Auswertung und die Prüfbelege
ohne Zugangsdaten. Von der Probe erzeugte Gradle-Caches, Testberichte und Konsolenprotokolle verbleiben lokal.

## Wartezeit und Rechenzeit

Der Treiber misst `Wartezeit_s` ab der Gruppenanfrage vor der Startprüfung bis zum jeweiligen Start.
Ein abgelehnter Versuch beendet den Treiber. Bei einem Wiederanlauf muss der Aufrufer die Wartezeit seit der
ersten Anfrage mitführen. Für die verstrichene Wartezeit über mehrere Läufe zählen überlappende Intervalle einmal.
Die Zeit bis zum nächsten erforderlichen Test derselben Closure gehört zur Reihenfolge der Tests.
`beleg.py` weist CPU-Zeit und Drosselung getrennt aus. Die Messberichte vor der Änderung enthalten
keine Zeit der ersten Anfrage.

## Gemessene Paare

[Embedded × Keycloak](messbericht-mix.md) ist auf dem gemessenen Rechner unter den dokumentierten Profilen
mit gemeinsamer Startprüfung, kontrolliertem Abbruch und geprüftem Abbau freigegeben. Bei Änderungen an Host,
Diensten oder Limits setzt die Freigabe einen neuen Nachweis voraus. Andere Kombinationen bleiben seriell,
bis ihr eigener Nachweis vorliegt.

### Embedded × Embedded

[Messbericht](messbericht-embedded.md) für Embedded × Embedded.
PostgreSQL und die Archivinstanzen verwenden dasselbe Image aus `referenzanwendung/compose.yaml` und
`compose-archive.yaml`, jeweils im gemessenen Worktree.
Laufbelege, Scope-Protokolle, JUnit-Daten und Docker-Ereignisse liegen lokal unter `/tmp/adr239p4` und
`/tmp/adr239p4.log`. Die Auswertung nennt keine zufälligen Geheimnisse.

Für die Negativproben im damaligen Skript wurde der CPU-Spielraum des zusätzlichen RAM-Falls berichtigt.
Die erste Version überschritt in diesem Fall gleichzeitig das CPU-Budget. Die korrigierten Kontrollen liefen
separat erneut. Die Profile der gemessenen vier vollständigen Läufe blieben gleich.
