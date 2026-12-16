# `make durchstich-abdeckung` — misst die Abdeckung der Hauptquellen durch die Tests mit Testumgebung

## Vertrag

Ein Werkzeug, kein Gate: Es berichtet und hat keine Schwelle, es ist nie gestempelt. Vertrag nach
[`SPEC-540`](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) (Anm. 9); Entscheidung
[ADR-0099](../../docs/plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 9. Der Lauf
ist ein Diagnosewerkzeug: Er zeigt je Modul, wie viele Zeilen die Integrationseinheiten und die E2E-Targets über
`make test` hinaus erreichen, und läuft bei Bedarf, ohne Pflichtlauf an der Closure: Die Pflichtläufe nach
[ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 nennen ihn nicht
([ADR-0101](../../docs/plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 4). Das Abdeckungsziel misst er
nicht, es gilt allein an `make test` (Nr. 1 derselben ADR). Er ersetzt die Pflichtläufe von `make integration-test`,
[`make e2e-embedded`](durchstich.md) und `make keycloak-e2e-embedded` nicht: Er fährt sie mit Agent, ohne Stempel.

Ablauf ([Skript](../../tools/repo/durchstich-abdeckung.sh)):

1. `make test` und `make contract-test` laufen zuerst (Ordnungskante in `repo.mk`); `make test` legt Herkunft, Module
   und Werkzeug unter `build/stempel/abdeckung/` und die Hülle jeder Integrationseinheit unter
   `build/stempel/integration/` ab. Das Skript prüft je Einheit der Herkunft `PASS` und den Kopf ihrer Messdatei.
2. Nacheinander, je mit eigener Testumgebung: jede Integrationseinheit aus ihrer Hülle mit
   `tools/repo/integration-test.sh integration` (ohne Übernahme, ohne Stempel), dann `tools/repo/durchstich.sh`
   (`make e2e-embedded`), dann `tools/repo/durchstich-keycloak.sh keycloak` und
   `tools/repo/durchstich-keycloak.sh ganzer-weg` (die zwei Läufe von `make keycloak-e2e-embedded`). Die
   Umgebungsvariable `OPENIAM_DURCHSTICH_ABDECKUNG` lässt `tools/repo/gradle.sh` die Gradle-Eigenschaft
   `openiam.durchstich.abdeckung` setzen; nur dann hängt `openiam.stempel` den Agent an `integrationTest`,
   `durchstichTest`, `keycloakTest` und `ganzerWegTest`.
3. Je Lauf die Messdatei `build/durchstich-abdeckung/<Lauf>.abdeckung` mit Kopf `format 1`, `einheit <Lauf>`,
   `hash -`; `<Lauf>` ist die Kennung der Integrationseinheit, `e2e-embedded`, `keycloak-e2e-embedded-keycloak` oder
   `keycloak-e2e-embedded-ganzer-weg`. Nie unter `stempel/`.
4. Dreimal `openiam.abdeckung.Abdeckung auswerten` gegen die Module aus `make test`: Läufe mit Testumgebung allein,
   `make test` allein, vereinigt. Die drei Auswertungen verwenden dieselben JDBC-Klassenausnahmen wie
   [`make coverage-check`](coverage-check.md#jdbc-klassen).

Bericht unter `build/reports/durchstich-abdeckung/`: `bericht.tsv` (Stand mit Commit und Arbeitsbaum, je Modul mit
Hauptcode Zeilen und Zweige gesamt und gedeckt für die Läufe mit Testumgebung, `make test` und vereinigt) und
`roh-*.txt` der drei Auswertungen. Rohdaten und Ausgabe nennen die Werte jeder JDBC-Ausnahme je Auswertung
in einer eigenen Zeile. Die Ausgabe nennt je Modul eine Zeile in Prozent.

## Ausgänge

- Exit 0 mit Bericht.
- Exit 2 ohne `bericht.tsv`: ein Aufruf mit Argument; Herkunft, Module oder Werkzeug fehlen (ohne vorigen
  `make test`); die JDBC-Ausnahmeliste fehlt oder ist unlesbar; eine Einheit der Herkunft ist nicht `PASS`, ihre
  Messdatei fehlt oder trägt einen fremden Kopf; die
  Hülle einer Integrationseinheit nennt kein Projekt; ein Lauf endet mit einem Exit außer 0 (kein Bericht über einen
  roten Lauf); die Messdatei eines Laufs fehlt oder nennt keine Klasse (der Agent lief nicht oder erfasste nichts);
  eine Auswertung scheitert oder meldet einen Befund, etwa eine fremde Klassen-Kennung; die drei Auswertungen zählen
  verschiedene Gesamtwerte; die Läufe decken keine Zeile.
- `make` selbst endet mit 2, wenn `make test` oder `make contract-test` rot ist; das Skript läuft dann nicht.

## Grenze

- Prozesse, die ein Test eines Laufs startet (der zweite Prozess der Regelaktivierung, die Prüfung der Auditkette),
  laufen ohne Agent; ihr Code zählt nicht.
- Gemessen wird auf der JDK, auf der ein Lauf fährt. Der Bericht nennt die Läufe vereinigt; einen Wert je Lauf und die
  Zeilen, die allein ein Lauf erreicht, nennt er nicht.
- Die Generator-Einheiten sind kein Gegenstand: Sie fahren keinen Kotlin-Code des Repos.
- `make test` vor dem Lauf kann Stempel unter `stempel/` neu schreiben, wie jeder `make test`.
- Direkt aufgerufen, ohne vorigen `make test`, liest das Skript die Herkunft des letzten Laufs: Eine seither geänderte
  Klasse fällt als fremde Klassen-Kennung auf (Exit 2), ein geänderter Test bei unveränderten Klassen nicht.
