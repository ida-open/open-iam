# `make coverage-check` — hält die Zeilenabdeckung der Hauptquellen je Modul über seiner Untergrenze

## Vertrag

Rot heißt: Ein Modul mit Hauptcode deckt weniger Zeilen, als seine Untergrenze in `tools/repo/coverage/untergrenzen.txt`
verlangt (Exit 1); die Ausgabe nennt Modul, Ist und Untergrenze. Exit 2 heißt Werkzeugfehler oder ungültiger
Prüfaufbau, nie grün: Herkunft, Module, Werkzeug oder Konfiguration fehlen oder sind unlesbar, die Konfiguration
folgt nicht ihrer Form, ein anderes Modul als `blf-testing` und `open-iam-testing` trägt `testkit`, die Herkunft nennt
keine Einheit, eine Kennung der Herkunft ist keine gemessene Einheit (`test-<Projekt>-jdk<z>` mit `<z>` dem
Übersetzungsziel des Projekts, entschieden von `tools/repo/stempel.sh gemessen`) oder keine Einheit des letzten
`make test` (`build/stempel/einheiten`), etwa die Messdatei eines Laufs von `make durchstich-abdeckung`, Liste der
Einheiten oder Zieldatei
fehlen, eine gemessene Einheit ist nicht `PASS`, ihre Messdatei fehlt oder trägt einen fremden Kopf,
eine Messdatei ist unlesbar (auch ohne LF an der letzten Zeile), eine Klassen-Kennung passt nicht zur übersetzten
Klasse, eine Klasse liegt in zwei Modulen,
ein Modul mit Hauptcode hat keinen Eintrag oder ein Eintrag kein Modul mit Hauptcode, oder ein Eintrag der Zeile
`ziele:` verletzt seine Form (Abschnitt Ziele). Exit-Codes nach
[`SPEC-121`](../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 4; Vertrag, Messdatei
und Bericht nach [`SPEC-537`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 8), Ziel
[`SPEC-538`](../../spec/specification.md#3-defaults-und-konstanten), Untergrenzen und Regel
[`SPEC-539`](../../spec/specification.md#3-defaults-und-konstanten); Entscheidung
[ADR-0099](../../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md); Bezugsgröße des
Ziels allein `make test`: [ADR-0101](../../docs/plan/adr/0101-abdeckungsziel-allein-an-make-test.md); Formprüfung der
Zeile `ziele:`: [ADR-0116](../../docs/plan/adr/0116-restweg-der-persistenz-zum-zeilenziel.md).

`make coverage-check` steht in `make gates` nach `make test` und fährt keinen Test. Gemessen wird in den Test-Tasks von
`make test`, allein auf dem Übersetzungsziel jedes Projekts; der Lauf legt die Messdatei `stempel/<Kennung>.abdeckung`
neben den Stempel, eine übernommene Einheit liefert ihre
([`SPEC-513`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 6 Satz 2). Ausgewertet wird
mit `openiam.abdeckung.Abdeckung` aus `build-logic`, ohne Gradle, mit dem JDK und dem Klassenpfad, die `make test`
unter `build/stempel/abdeckung/werkzeug` ablegt.

Bericht unter `build/reports/coverage-check/`
([`SPEC-081`](../../spec/specification.md#spec-081--ci-gates-und-reports)): je Modul eine Zeile auf stdout,
`coverage-check.json`, `coverage-check.xml` (JUnit) und `roh.txt` der Auswertung. Das JSON-Feld
`klassenausnahmen`, die Rohdaten und die Ausgabe führen die Werte jeder JDBC-Klassenausnahme separat.

## Untergrenzen

Die Untergrenze ist das größte Vielfache von 5 unter dem Ist, bei einem Ist von 0 % die 0. Anheben schreibt
`SPEC-539` und die Konfiguration fort; Senken braucht eine ADR (`AGENTS.md` §3.6). Ergibt die Regel eine höhere
Untergrenze als die geltende, nennt die Ausgabe sie als Hinweis, Exit 0. Die Zeile der Konfiguration und der Code-Span
in `SPEC-539` hält der Pin `coverage-line-floor` des Moduls `pinsync` von `make docs-check` gleich. `blf-testing` und
`open-iam-testing` tragen `testkit`: ihr `src/main` ist Testcode, sie werden berichtet, nicht geprüft. Die Menge ist
geschlossen; `testkit` an jedem anderen Modul endet mit Exit 2, eine weitere Ausnahme braucht eine ADR.

Die Abdeckung von `open-iam-governance` stammt aus dem Startvertrag des Governance-Teilnehmers. Der Test in der
Referenzanwendung fährt die vollständige Bindung und prüft jeden fehlenden Pflichtport einzeln.

## Ziele

Das Ziel jedes Moduls ist 80 %; kein Modul hat ein eigenes Ziel, die Konfiguration führt darum keine Zeile `ziele:`,
und kein Pin hält eine. Zulässig bleibt die Zeile: Sie nennt jedes Modul mit anderem Ziel, aufsteigend nach Modul, je
Eintrag Modul und ganze Zahl von 0 bis 100 außer 80. Ein Eintrag senkt oder hebt das Ziel eines Moduls und braucht eine
ADR; mit ihm kommen Wert und Pin nach `SPEC-538` und `.d-check.yml`. Das Gate prüft das Ziel nicht, es nennt je Modul
den Abstand dazu in Prozentpunkten: in der Ausgabe als `Abstand zum Ziel <Ziel> %: <Abstand>`, im JSON-Bericht in
`ziel` und `abstandZiel` je Befund. Ein Modul mit `testkit` hat kein Ziel (`ohne Ziel`, im Bericht `null`). Exit 2:
zwei Zeilen `ziele:`, eine Zeile ohne Eintrag oder mit leerem Eintrag, ein Eintrag in anderer Form, ohne Modul mit
Hauptcode, an einem Modul mit `testkit`, mit einem Wert über 100 oder gleich 80, außer Ordnung oder doppelt. Eine Zeile
`untergrenzen:` ohne Eintrag oder mit leerem Eintrag endet ebenso mit Exit 2.

## JDBC-Klassen

`tools/repo/coverage/jdbc-ausnahmen.tsv` führt Modul, genauen Quelldateipfad und den Grund `trägt der Durchstich`.
Die gemeinsame JaCoCo-Auswertung nimmt eine übersetzte Klasse ohne Zweige aus den Zeilen- und Zweigzählern
ihres Moduls. Nur die drei Module aus [ADR-0101](../../docs/plan/adr/0101-abdeckungsziel-allein-an-make-test.md)
Nr. 7 sind zugelassen. Der kanonische Quellpfad bezeichnet eine reguläre Datei im vom Build gemeldeten
Projektverzeichnis. Exit 2 meldet einen ungültigen Eintrag, eine fehlende Quelle oder Klasse, falsche
Modulzugehörigkeit oder einen JaCoCo-Zweig. Der reguläre Integrationslauf hält die Wirkung der JDBC-Anweisungen.

## Beispiele

`make coverage-fixtures` ist der Fixture-Satz `fixtures-coverage-check`: Zwei Beispielmodule unter
`tools/repo/coverage/fixtures/quelle/` werden übersetzt, mit dem Agent gefahren und umgewandelt; dann fährt das Gate
mit gestellter Herkunft und Konfiguration. Die JDBC-Beispiele halten auch die Auflösung von gleichnamigen Klassen
in verschiedenen Paketen und die Ablehnung eines Zweigs, eines falschen Moduls und einer fehlenden Klasse. Die Beispiele
der Zeile `ziele:` halten das eigene Ziel mit seinem Abstand in Ausgabe und Bericht und je Abweisung einen Fall; die
Zeile `untergrenzen:` hat je einen Fall ohne Eintrag und mit leerem letzten Eintrag.
Die Fälle nennt `SPEC-537` Anm. 8 Nr. 9. Ein passender Stempel wird übernommen.

## Grenze

- Die Tests mit Testumgebung (Integrationseinheiten und E2E-Targets) zählen im Gate nicht; ihre Abdeckung berichtet
  [`make durchstich-abdeckung`](durchstich-abdeckung.md) ohne Schwelle. Für `blf-persistence-postgresql`,
  `blf-archive-postgresql` und `referenzanwendung` hält das Gate die Untergrenze aus den Tests ohne Testumgebung —
  eine Sperrklinke, kein Maß ihrer Prüfung.
- Pfade, die nur unter einer anderen JDK als dem Übersetzungsziel laufen, zählen nicht.
- Eine von Hand geänderte Messdatei weist [`make stempel-check`](stempel-check.md) über die Prüfsumme im Stempel ab.
  Ist auch sie von Hand nachgetragen, bleibt die Änderung, bis ein Eingang sich ändert; das Gate wird rot, wenn
  `STICHPROBE` die Einheit nennt und das Modul mit ihrer frischen Messung unter der Untergrenze liegt.
- Abdeckung sagt, dass Code lief, nicht, dass ein Test einen Fehler darin fände.
- Das erste Element des Klassenpfads in `build/stempel/abdeckung/werkzeug` ist die Kopie von `build-logic.jar` im
  Cache von Gradle, eine interne Lage, die jedes `make test` neu schreibt. Fehlt sie bei einem einzeln gerufenen
  `make coverage-check` (Cache bereinigt, anderer Arbeitsbaum), endet das Gate mit Exit 2, nie grün.
