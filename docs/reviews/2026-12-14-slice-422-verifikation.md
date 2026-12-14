# Verifikationsbericht für slice-422 · 2026-12-14

**Rolle** Verifier in einem eigenen Arbeitsbaum, Codex (GPT-6), nach `v7.0.0` ·
`regelwerk/modul-11-verification.md`.

**Stand** Basis `1c42bd929` auf `main`, geprüfter Kopf `231397cb5` des Zweigs `slice-422`.
`git merge-base HEAD main` ergab die Basis. Der Bereich enthält keinen weiteren Merge von `main`.

**Eingang** Slice-Plan §1 bis §7, wave-011-testabdeckung §5, Review `3970bb94f` und Nachschau `e15faecff`,
Implementer-Belege aus `nacharbeit` und `nachschau-fix` sowie der vollständige Diff.
Maßstab sind `SPEC-545` Anm. 12, [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a).

**Ergebnis** Die Tags, die erzeugte Matrix und die Gate-Belege tragen den geprüften Stand. Die erste DoD-Zeile
bleibt wegen der fehlenden Zeile im Inventar von §7 offen (V-1).

## Sensorbelege

| Beleg | Ergebnis |
|---|---|
| `make gates -j2` des Implementers | Exit 0 auf `231397cb5`. Alle acht Dateien des finalen `SHA256SUMS` stimmen. `gates-passed.head` entspricht dem geprüften Kopf und `gates-passed.diffsha` dem frisch berechneten Arbeitsbaum-Hash `a6ad58509e42a30bfebcc71010f5dee5fb326cef13284893452ca71f1cb70423`. Der Lauf meldet erfolgreiches Gradle-Build, null Abdeckungsunterschreitungen und gültige Stempel. |
| `make spec-abdeckung` im Verifikations-Arbeitsbaum | Exit 0 ohne Formbefund. Die erzeugte Matrix ist bytegleich mit der Matrix im Commit und dem archivierten Exemplar des Implementers. Die Fallliste zählt 348 getaggte Policy-Fälle und 28 getaggte Modellfälle, alle `PASS` nach Herkunft der Testeinheit. |
| `make spec-abdeckung-selbsttest` im Verifikations-Arbeitsbaum | Gestellte Eingänge und Mutationen bestanden. Die Prüfung umfasst u. a. KDoc-Ort, verwaiste Tags, unbekannte Kennungen und die Herkunftsauswertung. |
| `make umzugsbilanz` im Verifikations-Arbeitsbaum | Exit 0, Basis `1c42bd929`, 2379 Fälle auf beiden Ständen und null bilanzpflichtige Fälle. |
| `make stempel-check` im Verifikations-Arbeitsbaum | Exit 0, „Selbstprobe und Stempel gueltig“. Keine Integrations- oder Generator-Einheit ohne gültigen Stempel. |

Für die unabhängigen Sensorläufe lagen die unveränderten Laufmetadaten, Messdateien und Vertragsberichte des
Implementer-Laufs im lokalen `build/`-Verzeichnis. Beim Stempel-Target waren `test` und die vier bereits belegten
Fixture-Targets über `make -o` ausgenommen. Der Stempel-Sensor selbst lief vollständig und prüfte die Integration
gegen den Stand des isolierten Arbeitsbaums. Die Testsuite ist durch den eingesehenen Implementer-Lauf belegt.

## DoD und Planabgleich

| # | DoD aus §2 | Stand und Beleg |
|---|---|---|
| 1 | Kommentare umformen und verbleibende Fälle und Kennungen in §7 benennen | **Offen (V-1).** Der Quellstand enthält die korrigierten Tags. Die Bestandszählung je Datei stimmt bis auf `AuditStoredGroupsTest.kt` mit der Tabelle in §7 überein. |
| 2 | Matrix erzeugt und committet, Formprüfung grün | Erfüllt. Unabhängig am geprüften Kopf mit denselben Laufdaten erzeugt. Matrix und Fallliste bilden die Audit-Korrektur ab. |
| 3 | Gates grün, Stempel committet und gültig, null Wegfälle | Erfüllt am geprüften Kopf. Vier Unit-Projekte mit je zwei Teststempeln und je einem Abdeckungsbeleg sind im Diff. Es gibt keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |
| 4 | Unabhängiges Review mit Bericht | Erfüllt. Erstbericht und Nachschau liegen unter `docs/reviews/` in ihren eigenen Berichts-Commits `3970bb94f` und `e15faecff`. Zur finalen Korrektur siehe unten. |
| 5 | Öffentliche Vertragsdoku bei Änderung | Entfällt. Der Diff enthält ausschließlich Test-KDoc, generierte Matrix, Plan und Unit-Belege. |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | Offen für die Slice-Closure. |
| 7 | Beobachtungs-Register und Beleg in §7 | Offen für die Slice-Closure. §8 nennt die bereits bestehenden Beobachtungen. |
| 8 | Ausgang zu jedem Risiko aus §6 | Offen für die Slice-Closure. Die Laufbelege zeigen neu gefahrene Einheiten und den Matrix-Stand. Die Nacharbeit und die Audit-Gegenfälle belegen das eingetretene Zuordnungsrisiko. |
| 9 | Paarungen Anker · Folge-Slice · Register prüfen | Pflicht der Wellen-Closure. |

Die sieben Ausschlüsse in §1 stehen im Einklang mit der DoD. Im Diff der 23 Testdateien ändern sich ausschließlich
KDoc-Zeilen. Anzahl und Namen der Fälle sind stabil (360 in `blf-policy`, 62 in `blf-model-tests`), die sechs
Hilfsdateien und die Dateien ohne Kennung im Kommentar sind unverändert. Die Quellsätze `integration` und `durchstich`,
die Gate-Bindung, die Spec-Strata und die Abdeckungsuntergrenzen sind außerhalb des Diffs. Die erneute Abdeckungsmessung
von `blf-testing` hat bei identischen Klassen-Kennungen einzelne zusätzliche Treffer in `MemoryLocks` und
`MemoryProcessEngine$Worker`. Die Gate-Ausgabe weist für alle Module eingehaltene Untergrenzen aus.

Die Abgrenzung des Vorgängers slice-410 bleibt auf die Form vorhandener Kommentare begrenzt. Die von slice-411
benannten Lücken an der Leseregel, unter anderem Doppel innerhalb eines Eintrags (slice-415) und der dritte
Ordnungsschlüssel `code`, erhalten durch diesen Slice weder neue Fälle noch neue Nachweisbehauptungen. Abweichung A1
von slice-330 unter `isNull` und beiden `coalesce`-Positionen sowie die Frage nach der 38-Stellen-Grenze bei einem
gelesenen `DECIMAL` bleiben beim Träger slice-375. Die Tags in `ModelConditionNestingTest.kt` und
`MutationConditionMatrixTest.kt` zählen die beobachteten Stände und Größenproben.

## Review-Findings und Audit-Matrix

| Finding | Prüfung am finalen Stand |
|---|---|
| F-1 | Der Freitext zu SPEC-460 Nr. 10 im Schachtelungstest beschränkt sich für den Stand `FEHLT` auf `not`. Der Rumpf lässt bei `expected == null` die drei Kombinationen unter `isNull` und `coalesce` aus. |
| F-2 | Die zwei Kandidatenfälle beobachten die übergebene Auswahl nach SPEC-388 Nr. 1 d). Der Vorfilter nutzt die fertigen Vorschauwerte mit `pending = false`. Das Prozess-Fixture liefert die Frage ohne Principal bereits. Der doppelte `deleteTenant`-Aufruf wird allein mit der Entscheidung für den anderen Mandanten beobachtet und bleibt ohne Tag. |
| F-3 | Der Klassentag in `AuditStoredGroupsTest.kt` entfällt. Der `policyChange`-Fall prüft die Werteform beim Rücklesen und das JSON der Token-Einstellung unter SPEC-123 Sicherheitsrichtlinie. |
| N-1 | Beide Lesecodec-Gegenfälle erwarten `IllegalArgumentException`. Die eine Probe verwendet unbekannte oder fehlende Felder und die Großschreibung der UUID, die andere explizites `null` und ungültige Gruppen- oder Listenformen. Der finale Diff entfernt genau ihre zwei `SPEC-123`-Tags und ändert kein Orakel. SPEC-123 Manipulationserkennung a) (2) bis (4) betrifft kanonischen Inhalt und Neubildung. `verificationRecords` nach SPEC-441 Nr. 7 und `HASH_MISMATCH` nach SPEC-222 Nr. 4 e) liegen außerhalb der Proben. |

Im Vergleich zur Fallliste aus `nacharbeit` entfallen genau die zwei Unit-Zuordnungen aus N-1, und die Matrixzeile
für SPEC-123 fällt von 28 auf 26 Unit-Nachweise. Die fünf getaggten Audit-Fälle tragen die getrennten Aussagen zur
Rekonstruktion gültiger Mandanten- und Installationsdaten, zu Zeitpunkten und Anzahl in der Projektion, zur
weggelassenen leeren Liste sowie zur Feldform von `policyChange`. Die Installationsprobe liest `installationId` aus
dem Kopf. Ihr zusätzlicher `reasonCode`-Gegenfall bleibt im KDoc als Codec-Abweisung abgegrenzt.

## Befund V-1 · Unvollständige DoD-Inventarisierung

`AuditStoredGroupsTest.kt` hat sieben Fälle. Die erzeugte Fallliste enthält fünf davon, und die beiden Fälle aus N-1
stehen nach der Korrektur ohne Tag im Quelltext. §7 erläutert ihre fachliche Grenze, führt die Datei in der Tabelle
„Fälle ohne Tag nach der Umformung“ aber nicht auf. Die erste DoD-Zeile verlangt dort die verbleibende Anzahl je Datei.
In der sechs Spalten breiten Dateitabelle von §3 steht stattdessen eine zusätzliche Zeile mit vier Spalten und der
Anzahl zwei. §7 summiert so 44, der unabhängige Abgleich aus 422 Quellannotationen minus 376 getaggten Fällen ergibt 46.
Der dateiweise Abgleich findet dieselbe Differenz allein bei dieser Datei.

Die fachliche Befundklasse aus F-3 und N-1 ist im geprüften Stand bereinigt. Für V-1 gehört die Zeile über die zwei
isolierten Codec-Abweisungen in die Tabelle von §7. Vor der Closure sind außerdem die offenen DoD-Punkte 6 bis 8
zu belegen und die Review-Berichte zu übernehmen. Der Gate-Beleg gilt für `231397cb5`; die Closure führt ihren
Beleg auf den Stand des Hauptzweigs zurück oder prüft den geänderten Stand erneut (`AGENTS.md` §6).
