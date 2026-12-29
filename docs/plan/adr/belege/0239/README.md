# Paarprobe zum Rechnerbudget

Die Probe gilt nur für zwei `make e2e-embedded` auf dem protokollierten Host. Beide Bäume stehen auf derselben
Revision. Das Experiment liefert keine Abschlussstempel. Jeder Fachlauf behält seine eigenen Abschlussnachweise.

## Aufbau

- Von einem sauberen Repository aus zwei eigene Bäume „../adr239-a“ und „../adr239-b“ am selben Liefercommit mit
  `bash tools/repo/worktree-add.sh` anlegen. Gradle-Verzeichnisse, temporäre Dateien und Testberichte trennen.
- Der Versuchsleiter reserviert das Zeitfenster gegenüber anderen schweren Prüfungen. Die Sperrdatei im
  Benutzerverzeichnis koordiniert Teilnehmer des Versuchs. Für andere Benutzer oder nicht teilnehmende
  Startskripte gibt es keine automatische Sperre. Nur mit exklusiver Koordination des Rechners messen.
- Je Aufruf: Gradle mit allen Kindprozessen 300 % CPU, 3 GiB, kein Swap; PostgreSQL 200 %, 1 GiB;
  Archiv je 100 %, 512 MiB. Vier Archivplätze (Anwendung und bis zu drei Fixtures) sind berücksichtigt.
  Das ergibt 900 % und 6 GiB je Lauf. Zwei Läufe beanspruchen 1.800 % und 12 GiB vor der Hostreserve.
  Das Beispiel für Keycloak im Messskript ist ein separates Profil ohne Paarfreigabe.
- Compose-Dateien der Referenzanwendung am gemessenen Commit bestimmen die genauen Image-Digests.
  Die Tools verwenden die lokalen Docker- und systemd-Benutzerdienste. Ein Runner mit gemeinsamem Speicherpfad,
  gleicher Portbelegung oder gleichem Volume scheidet aus.

## Ablauf

In einem eigenen Benutzer-Scope mit 384 MiB und 100 % CPU sowie einer äußeren Laufzeitgrenze von 7600 Sekunden
`python3 -I` mit dem Verzeichnis dieser Probe im Modulpfad ausführen. `budget.py` führt die Negativkontrollen aus.
`paar.py` erwartet einen neuen Ausgabeordner und die Gruppen `econtrol epaira,epairb esurvivor,eabort`.
Die Standardausgabe und den Fehlerstrom nach `<Ausgabeordner>.log` umleiten. In einem zweiten begrenzten Scope
`trennung.py <Ausgabeordner> <PID-des-Beobachters>` aufrufen. Der Beobachter protokolliert nur Ressourcenkennungen.
Ein Exit ungleich null des Treibers sperrt die Freigabe. Nach einem Abbruch die Labels der eigenen Compose-Projekte
auf verbliebene Container, Netze und Volumes prüfen. Eine verwaiste Reservierung erst nach belegtem Abbau lösen.

`vergleich.py <Ausgabeordner>` gleicht die sortierten JUnit-Fälle einschließlich Klassen, Namen und Status ab.
Anschließend prüft `beleg.py <Ausgabeordner>` zusätzlich die Zeitfenster und Messwerte. Die Namen der Läufe geben an,
welcher Lauf abgebrochen wird. Im zweiten Paar muss der linke Lauf nach dem Abbruch des rechten weiterarbeiten.
Die Rohdaten enthalten temporäre Pfade und Laufkennungen. Ins Repository kommen die Auswertung und die Prüfbelege
ohne Zugangsdaten. Von der Probe erzeugte Gradle-Caches, Testberichte und Konsolenprotokolle verbleiben lokal.

## Gemessenes Paar

[Messbericht](messbericht-embedded.md) für Embedded × Embedded.
PostgreSQL und die Archivinstanzen verwenden dasselbe Image aus `referenzanwendung/compose.yaml` und
`compose-archive.yaml`, jeweils im gemessenen Worktree. Der Keycloak-Versuch ist nicht freigegeben.
Laufbelege, Scope-Protokolle, JUnit-Daten und Docker-Ereignisse liegen lokal unter `/tmp/adr239p4` und
`/tmp/adr239p4.log`. Die Auswertung nennt keine zufälligen Geheimnisse.

Für die Negativproben im ausgelieferten Skript wurde der CPU-Spielraum des zusätzlichen RAM-Falls berichtigt.
Die erste Version überschritt in diesem Fall gleichzeitig das CPU-Budget. Die korrigierten Kontrollen liefen
separat erneut. Die Profile der gemessenen vier vollständigen Läufe blieben gleich.
