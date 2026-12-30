# Slice 636 · Übergabe der Nacharbeit an die Nachschau

Gegenstand ist der Diff `cdaa6c51a..2fb434e03` im Zweig `slice-636`. Der Ausgangsreport liegt in
[Review](2026-12-30-slice-636-review.md). Plan und weitere Belege stehen in der Übergabe
[Übergabe](2026-12-30-slice-636-uebergabe.md).
Die Nacharbeit betrifft die Tests der Referenzanwendung, Plan, Sensoren und erzeugte Stempel.
Es gibt keine Änderung am Hauptcode oder an der Verdrahtung der Komposition.

## F-1 · Vorgegebene Tokenfolge

`b4a16dc26` verwendet in `GestellteSchluessel` den vorhandenen Einstieg `FailingKeys.tokenBytes`.
Je Aufbau beginnt ein eigener Strom mit `Random(242)`. Der konkurrierende Schreiber für E9 verwendet
denselben Provider. E9 bildet aus einem unabhängigen Strom mit dem vorgegebenen Startwert die erwarteten
vier Token und vergleicht sowohl die Folge als auch den gespeicherten Stand. E10 prüft das erste Token
nach der Wiederherstellung. Der bestehende Konfliktfall verwendet denselben Strom für seinen Tresoreintrag.

## F-2 · Vorhandener Vergleichspartner

In `b4a16dc26` besitzt V einen eigenen dritten Testwert. Die erste Vorbereitung vergleicht den neuen
Vorschlag mit einer vorhandenen, verschiedenen Form. Wenn der Partner denselben Klartext festschreibt,
prüft der wiederholte Befehl auf Gleichheit mit dessen neuer Form und weist ab. Der Test prüft die
Version von V, den unveränderten Stand des Ziels und die drei verbleibenden Tresoreinträge mit je einem
Verweis. Darunter ist der Eintrag für die historische erste Version von V. Der temporäre Vorschlag fehlt.

## F-3 · Signalaufzeichnung

`4012b133d` übernimmt `PseudonymSignals.kt` inhaltsgleich aus `07c883cdf` von slice-795 sowie die
zugehörige Erfassung in `ProtectedValuesFixture`. Beide Aufbauten führen die Signale vor der
Puffergrenze in den Scanner. Sie berücksichtigen auch die vom gebundenen Testadapter exportierten Signale.
Die Prozess-Fixture zeichnet ihre typisierten Zähler und Logs zusätzlich für die Fachprüfungen auf.

## F-4 · Beschreibung des Prüfzeitpunkts

`b4a16dc26` nennt bei `ProzessPseudonymFixture.deferred` den tatsächlichen Zeitpunkt nach jedem Durchlauf.
Der Rumpf ruft zuerst `drain()` auf, prüft danach Status, Versuche, Rückstellungen, Zähler und nächsten Termin
und stellt die Uhr auf diesen Termin. Die Änderung an F-4 ist ausschließlich eine Korrektur des KDoc.

## Laufbelege

- `make -k test spec-abdeckung gates` auf `4012b133d` mit Exit 0 in `/tmp/636-rgates.log`.
  Die Referenzanwendung lief auf beiden JDKs. Die Matrix blieb nach Erzeugung unverändert.
- `make e2e-embedded` mit dem Klassenfilter in der getrennten Wegwerfkopie vor
  und nach Einbindung der gemeinsamen Signalaufzeichnung aus `4012b133d`, jeweils Exit 0 und
  20 bestandene Fälle. Belege in `/tmp/636-r1.log`, `/tmp/636-rgreen.log` und den gleichnamigen
  Verzeichnissen mit JUnit-XML. Der Inhalt von `referenzanwendung/` im zweiten Lauf entspricht `2fb434e03`.
- `make gates` auf dem Stempelcommit `2fb434e03` mit Exit 0 in `/tmp/636-rhead.log`.
  Der Stempelcheck ist gültig. Arbeitsbaum und `git diff --check cdaa6c51a HEAD` sind sauber.

## Gezielte Rotproben

- F-1 und F-3 in der Probe zu `2fb434e03` mit der Mutation rma. Der Partner zieht Tokenbytes aus dem ungebundenen
  Generator.
  E9 scheitert an der unerwarteten Form beim Partner, vor der Scannerprüfung. Beide Testaufbauten
  füllen den Puffer des Adapters mit `MemoryObservability.CAPACITY` Verteilungswerten.
  Im Regelaufbau folgt eine gespeicherte Form im Attribut eines Spans. Im Prozessaufbau folgt
  eine gezogene Tokenform als Ergebnis eines Spans. Neun weitere Fälle scheitern mit
  „Geschützter Wert in Ausgabe“. Insgesamt zehn von 20 Fällen rot, Make-Exit 2.
  Belege in `/tmp/636-rma.diff`, `/tmp/636-rma.log` und `/tmp/636-rma/`.
- F-2 in der Probe zu `2fb434e03` mit der Mutation rmb. `ProtectedEquality.equal` behandelt zwei vorhandene Token
  des Vergleichstyps
  beim Ändern unabhängig von ihrer Form als gleich. Nur E9 scheitert. Die verfrühte Abweisung lässt
  den Partner in Version 1 statt 2, Make-Exit 2. Belege in `/tmp/636-rmb.diff`,
  `/tmp/636-rmb.log` und `/tmp/636-rmb/`.
- F-4 ist durch direkten Vergleich der Beschreibung mit der Schleife in `deferred` prüfbar.
  Die ausführbaren Fälle E6, E7 und E10 haben beide Kontrollläufe bestanden.

Die Rotproben liefen in der Wegwerfkopie mit eigenen Werkzeugablagen und Reservierung.
Die abschließende Assertion des Laufbeobachters bei absichtlich rotem Make-Aufruf erwartet
einen grünen Lauf. Die eigentlichen Fehler stehen im Buildlog und in den JUnit-Dateien.
Die Nachschau, die Verifikation und die vollständigen Abschlussläufe auf dem gemeinsamen Stand mit 303
stehen separat an. Kein Abschlusslauf wurde in dieser Nacharbeit gestartet.
