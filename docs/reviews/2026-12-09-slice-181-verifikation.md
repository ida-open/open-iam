# Verifikation von Slice 181 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** Produktstand `7fe5909cf6932d0d95e7eb63adda4dbe7a872854` und Integrationsstand
`b7f6ffc01aed8e162133683af8a811e7380882a5`.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Prüfkontext:** `slice-181` §1 bis §7, `slice-170` §3, G-170-8 aus `slice-180`,
`SPEC-125`, `SPEC-126`, `SPEC-253`, `SPEC-428`, `SPEC-440`, `SPEC-441`, `SPEC-442`,
`SPEC-443`, `SEC-103` (a) und die Hard Rules aus `AGENTS.md`.
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).

## Lieferpunkte und Belege

1. **Gebundene Ports.** `ObjectComponent` führt Delete, eigenständige und eingebettete Relationsbefehle
   und die Listen- und Relationsabfragen aus. `ObjectListings` prüft Typ- und Endberechtigung und zählt
   sichtbare Einträge. `ObjectRelationWriter` sperrt betroffene Enden in einer gemeinsamen Reihenfolge
   und liest die Grundlage von vorbereiteten Änderungen erneut. Objektwerte und Relationen nutzen
   dieselbe Transaktion. `CatalogView.deletionDeclarations` liefert die vollständige Rückwärtssicht und
   Teilnehmermarkierung aus derselben Typregistrierung wie der Objekt- und Relationskatalog. Fehlende
   Sicht für einen bekannten Typ bricht vor der Löschung ab. Eine belegte leere Sicht erlaubt die
   Löschung eines gewöhnlichen Objekts, sofern seine übrigen Vorbedingungen erfüllt sind.
2. **Allgemeine Vertragsfälle.** `ObjectPortKernelContractTest` führt `OCP-SC-01` bis `OCP-SC-16` und
   `OQP-SC-01` bis `OQP-SC-07` mit der echten `ObjectComponent` und Speichern im Speicher aus. Die
   Objekte in der Fixture haben getrennte Typ- und Einzelrechte. Der Rollback-Fall erzwingt einen
   Ausfall des Abschlussaudits nach der Wert- und Relationsänderung. Er vergleicht Objekt, Relation,
   Outbox, Ledger und Audit und wiederholt danach denselben Befehl erfolgreich.
3. **Verwaltete Typen und Relationen.** Die Kernfälle erzwingen getrennt die Abweisung aus fehlender
   Berechtigung und danach die Abweisung aus der Markierung. Veraltete Versionen machen die
   Prüfreihenfolge beobachtbar. Direkte Relationsbefehle sowie eingebettetes Anlegen, Hinzufügen und
   Entfernen prüfen `MANAGED_TYPE_WRITE_REJECTED`, genau ein Abweisungsaudit und unveränderte
   Objekt-, Relations-, Outbox-, Auftrags- und Ledgerdaten.

## Produktgrenzen und Betreibervertrag

Der Löschpfad hält Objektzeile, Relationswirkung, Löschprotokoll, Digest-Entzug, Outbox und Audit in einer
Transaktion. Werttragende Befehle behalten nach Löschung keinen Replay-Digest. Reine Kennungsbefehle und
reine Null-Änderungen bleiben bei erneuter Erlaubnis wiederholbar. Frühere Aufzeichnungen mit Objekt-Subject
werden konservativ behandelt. Der PostgreSQL-Lookup hält den vollständigen Befehlsschlüssel bis zum Commit
mit einem Advisory Lock. Er liest die Befehlszeile ohne Zeilensperre. Die Zeilensperre für die Objektwirkung
und das separate Statement für den Digest-Entzug tragen die beobachteten Reihenfolgen.

Die drei Fälle in `ObjectMutationLockDurchstichTest` beobachten die tatsächlichen PostgreSQL-Wartebeziehungen.
Sie beobachten die Löschung bei einem wartenden abgelaufenen Wertbefehl, den Entzug eines erst während
der Löschplanung festgeschriebenen Digests und dieselbe erste Sperre bei gegenläufigen Relationen.
Der Legacy-Durchstich prüft zuerst `ACCESS_DENIED` und für einen berechtigten Aufrufer
`POLICY_UNAVAILABLE` am Pflichtteilnehmer. Beide Antworten gelingen bei fehlender Relationstabelle.
Der Modell-Durchstich prüft `NOT_INITIALIZED` für Liste und Update vor der Datenhaltung. Die Anbindung eines
Replikats prüft die Existenz des angegebenen Mandanten und gibt anschließend die Objektports frei.
Der zugelassene Port erreicht danach die eigene Schranke für rechtewirksame Eingaben.

Die freigegebene Komposition deckt den modellneutralen Objektpfad. `slice-291` trägt die Rechtevorschau und
Sperrwahl bei aktiven Modellen. `slice-293` trägt die transaktionale Bereinigung von offenen Aufträgen,
Urhebern, Berechnungsvermerken und Tresorreferenzen. Die Löschschranken halten diese Daten bis zu deren
Bindung. Die Teilnehmerwirkung bei Identitätslöschung verbleibt beim zuständigen Modul. Die allgemeinen
OCP/OQP-Szenarien prüfen den Kern im Speicher. PostgreSQL belegt die eigens gebundenen Sperr-,
Digest-, Legacy- und Replikatfälle.

## Gegenmutationen

`v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

Ein fokussierter `make test` im Wegwerfklon von `b7f6ffc0` führte die beiden Kernklassen mit den
folgenden gezielten Änderungen aus. Der Mutationspatch hat SHA-256
`6d40e41ff7bad637e7d71f7d5ee52fff96243e16961b061a4fdcdcad9592e127`.
Der Lauf endete mit Exit 2 und 19 roten von 39 ausgeführten Fällen. Die JUnit-Berichte zeigen die
gezielten Abweichungen.

| Zusage | Eingriff im Schlüsselpfad | Rot-Beleg |
|---|---|---|
| Löschversion | Die Rückgabe behält die letzte Objektversion. | `OCP-SC-06` liest Version 3 anstelle von 4. |
| Gemeinsame Transaktion | Der Fehler des abschließenden Audits verlässt die Arbeitseinheit erst nach deren Rückkehr. | Nach der erwarteten Abweisung scheitert der Rollback-Fall an der ersten Zustandsprüfung. Der Objektwert blieb in Version 2. |
| Eingehende Referenz | Der Prüfschritt meldet `OBJECT_NOT_FOUND` anstelle von `OBJECT_REFERENCED`. | `OCP-SC-07` weist den abweichenden Code aus. |
| Kardinalität | Die Mindestprüfung entfällt. | `OCP-SC-10` beobachtet eine bestätigte Anlage ohne die erforderliche Relation. |
| Cursor | Eine volle Liste mit explizitem Limit 2 verliert ihren Cursor. | `OQP-SC-02` liest null am Ende der ersten und damit keine zweite Seite. |
| Limit | Die voreingestellte Seitengröße sinkt auf 99. | `OQP-SC-03` weist die Abweichung von Seiten mit 100 und einem Eintrag aus. |
| Mandantentrennung | Die Objektsuche nutzt den Mandanten A auch für den Aufruf aus B. | `OCP-SC-16` findet nach dem Update aus A beim Lesen aus B die veränderte Version. |

Der Rollback-Gegenfall liegt in `ObjectPortMutationBoundaryTest` bei der Objektstandsprüfung in Zeile 308.
Im grünen Referenzlauf folgten dort die Vergleiche der Relationen, Outbox, Befehlsdaten und des Audits.
Die Fehler sind in `TEST-io.github.pt9912.openiam.blf.engine.ObjectPortKernelContractTest.xml` und
`TEST-io.github.pt9912.openiam.blf.engine.ObjectPortMutationBoundaryTest.xml` jeweils als Assertions erfasst.

## Sensorbelege

Die integrierten JUnit-Berichte belegen auf JDK 21 und 25 je 23 Kernverträge, 16 Grenzfälle und drei
Replay- und Digest-Fälle. Es gab keine Fehlschläge, Fehler oder ausgelassenen Fälle.

`make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `7fe5909c`
mit Exit 0. Die XML-Suites enthalten 215 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen
Ende-zu-Ende-Fall. Es gab keine Fehlschläge, Fehler oder ausgelassenen Fälle. Die rohen Suites
`TEST-io.github.pt9912.openiam.referenzanwendung.ObjectMutationLockDurchstichTest.xml`,
`TEST-io.github.pt9912.openiam.referenzanwendung.DurchstichTest.xml` und
`TEST-io.github.pt9912.openiam.referenzanwendung.ModelRecalculationPostgresTest.xml`
enthalten die oben beschriebenen Prüfungen.

Der Diff `7fe5909c..b7f6ffc0` umfasst 21 Planungs- und Review-Dokumente, `spec/specification.md` sowie
42 Teststempel aus dem integrierten `main`-Stand. Produktcode, Tests, Komposition, Build und Sensoren
sind zwischen beiden Commits bytegleich. Die Änderung der Spezifikation betrifft die kanonische
Governance- und Auditprüfung aus `slice-273`. Der Löschvertrag von `slice-181` bleibt bytegleich.

`make gates` endete auf `b7f6ffc0` mit Exit 2. Die Tests auf beiden JDKs liefen erfolgreich durch.
`architecture-check` meldete an `blf/core/blf-engine/build.gradle.kts:5` einen Befund
`shape-unlisted` für den Block mit den neuen Testabhängigkeiten `:blf-testing` und `:blf-security`.
Die dortige Regel in `.a-check.yml` führt `:blf-api`, `:blf-model` und `:blf-rules` als erlaubte
Projektabhängigkeiten. Der fehlgeschlagene Vollgate-Lauf belegt allein seinen geprüften Kandidaten.
Im separaten Prüfklon meldete `make docs-check` null Befunde. `git diff --check` war für Kandidatendiff
und Bericht grün.

## Verdikt

Die drei fachlichen Lieferpunkte sind auf den geprüften Ständen mit produktiven Durchstichen,
Kernfällen und Gegenmutationen belegt. Die DoD verlangt zusätzlich das grüne Vollgate. Die
Architekturabweichung blockiert die Closure bis zur Korrektur der Testbindung und zum Vollgate auf
dem korrigierten Stand. Danach folgen Closure-Notiz, Registerbezug, Risikoausgänge und Wellen-Paarungen.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
