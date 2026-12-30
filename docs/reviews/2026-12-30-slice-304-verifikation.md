# Review-Report: slice-304 — Verifikation — 2026-12-30

**Review-Art:** Unabhängige Verifikation nach Modul 11 gegen Lieferpunkte, Spezifikation und Entscheidungen.

**Gegenstand:** slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen. Die Prüfung lief in einem
separaten Klon ab dem gemeinsamen Stand `cee6dedbd` auf `main`. Der Lieferbaum trägt die Git-Kennung
`1b2bde9a50a4bfab70a52d09977ed760dda770a5`. Der Binärdiff hat mit `git hash-object --stdin`
den Prüfwert `ebe20f105c94337f6c5121db39ee75e78cc52ab9` wie in der zweiten Nachschau.

**Rolle:** Verifier gemäß `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

**Eingangs-Kontext**

- Plan slice-304 §§1 bis 8, Übergabe und beide Korrekturberichte, Erstbericht und beide Nachschauen,
  Auslegungen zu Altwerten und Eingabegröße. Die Zuordnung der sieben Nachweise stammt aus
  slice-490 bis slice-492.
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) und
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz). Für die Eingabegrenze auch
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
  und [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler). ARC-008, ARC-019, ARC-023 und
  ARC-061.
- SPEC-001, SPEC-025, SPEC-029, SPEC-033, SPEC-041 i), SPEC-042 h), SPEC-043, SPEC-126, SPEC-186,
  SPEC-238, SPEC-300, SPEC-340, SPEC-428, SPEC-440, SPEC-456, SPEC-460, SPEC-461 und SPEC-542.
  REG-E2E-012, E2E-019, E2E-039 und SEC-79 zu THR-048.
- [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
  [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md).
  `AGENTS.md`, `harness/README.md`, `harness/conventions.md` §Kritikalität von DoD-Punkten,
  `.claude/commands/implement-slice.md`, `v7.0.0` · `regelwerk/modul-08-agentenrollen.md` und
  `regelwerk/modul-11-verification.md`.

## Lieferpunkte und Entscheidungen

| Punkt | Geschützte Eigenschaft | Plan und Ausführung |
|---|---|---|
| Prüfung | Sicherheits- und korrektheitskritisch. Ein falscher Vorrang verrät Existenz, ein übergangener Befund stellt eine abgewiesene Änderung als gültig dar. | `RuleRuntime.validate` prüft mit `RuntimeAccess.admit` und `RuntimeChange` das neue oder geänderte Bild. `ValidationRules.evaluate` läuft auch im Objektbefehl. E1 bis E4, E9, E11, V1 und V4 prüfen die Fehler und die ausbleibende Schreibwirkung. |
| Auswertung und Simulation | Sicherheits- und korrektheitskritisch. Der Trace könnte fremde Werte verraten, eine falsche Entscheidung erklären oder eine reale Aktion auslösen. | `RuleRuntime.evaluate` bestimmt Version und Regeln. `RuntimeImage.check` prüft Eingaben am geplanten Stand vor der Rechnung. `result` liefert die zutreffenden Wirkungen in Paketfolge und beschränkt die Objektliste. E5 bis E10, E12, V2 bis V6 und P1 bis P4 halten die Grenzen. |
| Bindung | Sicherheitskritisch. Vor Freigabe fehlten die Garantien der Initialisierung. | `RuntimeBinding.reserve` beansprucht die Bindung vor dem Datenzugriff. `Basiskomposition` veröffentlicht den Port nach dem Start. `BlfModelComposition` prüft den Lebenszyklus im gebundenen Port. L1 prüft die Startgrenze, N1 die beiden Korrelationen und B1 die Auswertungsgrenzen. |

**Abgleich mit dem Plan.** Von 70 Pfaden entfallen 34 auf Kotlin, 27 auf Stempel und Messdateien,
die übrigen auf Plan, Anleitung, Matrix, Sensoren und die Solltabelle. Zwei JVM-Konstruktorformen ändern
sich in `tools/repo/process-proof/soll.tsv`. Die Archivangaben und `OriginalStateRecording.inputs`
bleiben erhalten. Die Spezifikation, die öffentlichen Portmodule und die Schwellen bleiben unverändert.
`git diff --check` blieb ohne Beanstandung.

Der Abgleich jeder Zeile in §2 mit §1, „Benannt statt gebaut“ in §3 und den Vorgängern ergibt keine
doppelte Lieferzusage. Die Bindung verwendet die Komponenten von slice-796 und slice-797. Deren
Prüfungen zur Gleichheitsauswahl ergänzen REG-E2E-012. Die Formen und Validierungen aus slice-615
und slice-704 erhalten die eigenen Vorgaben des Aufrufs. Die gespeicherte Entscheidung samt
`processBasis` bleibt bei slice-303. Die Abschaltung des Archivs aus slice-316 und die Arbeiten aus
slice-648 sind in der Basis enthalten. Die Konfiguration der Grenzen trägt slice-290, die weitere
Komposition slice-512. Die Kriterien E2E-010 und E2E-020 bleiben gemäß §1 ausgeklammert.

**Entscheidungen.** Der Kern verwendet den deklarativen Auswerter mit den eingestellten Grenzen
([ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md)). In einem Versuch laufen Regel- und Objektlesungen in
einer Transaktion. Bei eigener Policy
ist das keine Zusage eines unveränderlichen Datenbankstands über mehrere Lesungen. Der Kern entscheidet
über Rechte, Regeln und Audit ([ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)). `ProtectedEquality`
nutzt für gespeicherte Formen die
mandantenbezogene Lesesicht, für eigene Vorgaben die Formen der Vorgabe
([ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)). Das Testkit
bindet die geprüften Speicherports über `EngineWorld`. Die Umzugstabelle erhält die 13 Fälle, die
Umzugsbilanz hat dazu 13 Hinweise und keinen Befund ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)).

## Nachgerechnete Fälle und rote Gegenproben

Die Prüfung vergleicht Quelltext, Filter, Mutationen und JUnit-XML der getrennten Proben. Innerhalb
jeder Gruppe stimmen Prüfauswahl und Ausgangsstand überein. Die unveränderten Auswahlen bestanden
mit 18 Unit-Fällen, elf PostgreSQL-Fällen und nach den Grenzkorrekturen 25 Unit-Fällen. Die roten
Gruppen liefen jeweils ohne übersprungene Fälle und ohne technische Testfehler.

| Zellen | Geprüfte Folge und beobachteter Bruch |
|---|---|
| E1, E2, V1, V4 | Ohne Recht bei fremder Version und fehlender Kennung gewinnt `ACCESS_DENIED`. u1 liefert `OBJECT_NOT_FOUND` und kürzt die Abweisungen. e2 verkürzt die vier Schemafeststellungen. e3 verliert den gespeicherten Pflichtwert. e1 lässt die abweichende Version an einer Operation durch. |
| E3, E3a, E11 | Der falsche Typ sperrt nur die betroffene Abweisung. Das unabhängige Argument mit Rechenfehler bricht den Aufruf ab. u1 nimmt den gespeicherten Wert, u2 liefert trotz Fehler eine Antwort und u6 lässt den unabhängigen Vergleich aus. e2 liefert beim Befehl eine Abweisung statt der beiden im Aufruf. |
| E4, E8, P1, P2, V6 | Das Recht am Ergebnis deckt die Eingaben seiner Berechnung nicht. u1 und e4 übergehen die Leserechte an den Eingaben. e2 nimmt die gespeicherte Relation nach dem Umhängen. er1 übergeht das gesperrte Ziel ohne Simulation. e3 gestattet die Simulation ohne Leserecht an der Quelle. |
| E5, E6, E7, V2, V3 | u6, u7 und u11 lassen unzulässige Vorgaben bis zur Rechnung gelangen. e5 behält den entfernten Wert. u4 liefert zwei Regeln statt der gewählten, u7 erzeugt bei unbekannter Regel zwei Abfrageereignisse. u10 vertauscht Recht und Regelwahl. e1 lässt die Änderung ohne Simulation zu und wählt den aktiven statt des früheren Stands. u1 und e4 liefern die umgekehrte Paketfolge. |
| E9, E10, E12, P3, P4 | u6 benutzt den Altwert. u9 scheitert am Token ohne Eintrag, e6 meldet dafür Ungleichheit. u3 liefert den Typfehler vor der Verweigerung, u1 lässt das Ablehnungsaudit aus. e5 verfälscht Grund und Korrelation. e2 unterlässt das Schreiben und liefert trotz simuliertem Auditausfall eine Antwort. e1 und e6 verlieren das Ladeaudit für die beiden Operationen. |
| L1, N1, B1 | Der lokale Typ `article` ergibt zweimal `publish`, `assign`, ohne Änderung danach keinen Treffer. u8 verliert die erste Wirkung im zweiten Aufruf. e1 erlaubt die Prüfung vor der Freigabe und eine unzulässige Eingabekorrelation. er1 ändert die Outbox. u1 übergeht das eingestellte Schrittbudget. |

**Grenzen der Vorschau.** Ohne Leserecht am Altwert ergeben gleiche, verschiedene, entfernte
und fehlende Kandidaten dieselbe Abweisung, wenn der Vergleich die betroffenen Berechnungen
bestimmt. Reine Vorgaben bleiben frei. er1, er2 und rev1 treffen die fehlende oder verspätete
Prüfung. rev2 zählt das verborgene Ziel bei der Kardinalität mit. rev1 lässt außerdem die
Überschreitung der Stellenzahl und das unbestimmte Zwischenergebnis einer ruhenden Kante durch.
Bei DECIMAL(3,1) passt 99, bei 1000 scheitert die Wandlung. Der Zwischenwert ist einmal wahr,
einmal falsch. Die gleiche Existenz in beiden Sichten genügt weder der Entscheidung noch der Aktion.

**Eingabebudget.** b1 meldet den Schritt- bzw. Tiefenfehler vor der Verweigerung am Ziel.
Bei 128 Byte Text und einem ungelesenen Boolean ergeben b2 und b3 fälschlich den Budgetfehler.
b4 lässt 129 Byte am Ziel durch. b5 zählt den gleichen Weg zweimal und lässt den berechneten Wert
für die Folgeregel aus. Der Abfragefall erreicht die Grenze mit 125 Byte Zieltext und drei Byte
Vorgabe. rev3 verliert das Audit der verweigerten Abfrage. Die Zählweise gilt hier je Regel und
Weg. Die Laufzeit der Rechteprüfung über alle erreichbaren Ziele wurde nicht gemessen.

**Ergänzende Mutationen am Lieferbaum.** Die ersten Proben fassten mehrere Änderungen zusammen.
Im wiederholten e1 bricht die Vorschau bereits am geschützten Altwert ab. Die Prüfung der
eingeschränkten Liste wird dort nicht mehr erreicht. Die Nachweise für diesen und weitere
Teile der Zellen wurden deshalb ergänzt. Unverändert bestehen alle 25 ausgewählten Unit-Fälle
und zehn PostgreSQL-Fälle. Für jede Gruppe stimmt der Filter mit ihrer grünen Kontrolle überein.

- `ulim` ändert den Vergleich der Eingabegröße von `>` in `>=`. Alle fünf Fälle von
  `RuntimeInputSizeTest` scheitern mit `maxInputBytes` an der zulässigen Grenze.
- E7 lässt in Unit und mit PostgreSQL getrennt eine zusätzliche unzutreffende Entscheidung
  und eine unzutreffende Aktion erscheinen. Die Kennungen der Treffer bleiben `z`, `a`.
  Der Vergleich der Wirkungen findet in Unit zusätzlich `b` bzw. `c`, mit PostgreSQL `d` bzw. `f`.
  Die beiden Gegenproben mit einem zweiten Paket finden dagegen in den Treffern zusätzlich
  `foreign` bzw. `outside`. Je Probe scheitert genau der Paketfall der jeweiligen Stufe.
- Bei E8 zeigt die ursprüngliche Probe e1 den fehlenden Hinweis auf die eingeschränkte Liste.
  Die zusätzliche Probe `e8-p1late-p3` lässt den Hinweis stehen und nennt trotzdem das
  verborgene dritte Objekt. Bei P1 erlaubt eine von der Auswertung abhängige Rechteprüfung
  die ungleiche Vorgabe. Bei P3 fehlt das erwartete einzelne Audit-Ereignis für `nick`.
  Die drei Fehler treffen getrennte Prüfungen in `RuntimePostgresTest`.
- `v5-e5-p1leak` lässt einen Testadapter nach der Antwort auf die Simulation den Prozess wecken
  bzw. ein Objekt tatsächlich ändern. V5 findet den Eintrag im Effektjournal und E5 den geänderten
  Tabellenstand. Bei P1 erkennt die Prüfung der Fehlermeldung `refuse` anstelle von `ACCESS_DENIED`.
  Die ergänzten Belege schließen die offenen Teilprüfungen am unveränderten Lieferbaum.

## Sensoren und Abdeckung

Der Implementerlauf mit `make -k test contract-test integration-test spec-abdeckung stempel-check gates`
auf dem Baum `362670c89e4941642296785693b9207932821847` endete nach 1006,30 Sekunden mit Exit 0.
Bis zum Lieferbaum ändern sich ausschließlich die erzeugte Matrix und die Stempel samt Messdateien.
Der Abgleich der Eingangshashes aller 19 geänderten Stempel mit dem Laufprotokoll stimmt überein.

- Von 53 Einheiten wurden 37 übernommen. Die geänderten Unit-Testeinheiten liefen mit JDK 21 und 25.
  637 Vertragsfälle bestanden. Die drei Integrationen liefen, die beiden Generatoren wurden übernommen.
  Die Quell- und JVM-Prüfung meldete auf beiden JDKs je 3968 Formen ohne Befund. Alle 23 Module
  halten die Abdeckungsgrenzen. Die Engine erreicht 97,1 Prozent Zeilen und 85,9 Prozent Zweige.
- Die Matrix umfasst 4926 Fälle mit Kennung und meldet null Befunde. Die Unit-Spalte führt für
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  Happy, [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  Happy und [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) jeweils einen bestandenen
  Fall. `LocalRuntimeTest`
  registriert den eigenen Typ, aktiviert das Paket, fragt die Lesungen ab und wiederholt die
  Vorschau der Rollenzuweisung ohne IAM-Modul. Die Prüfung umfasst die Erklärung und die Aktion.
  SPEC-025, SPEC-029, SPEC-033 und SPEC-456 tragen 2, 2, 1 und 34 bestandene Unit-Fälle.
  Bei [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  bleibt Negative offen, bei
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) Boundary
  und Negative. Keine der sieben
  geforderten Positionen steht unter „Ohne Nachweis“
  ([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)).
- Die E2E-Spalte zählt Tags. Der gesonderte Vorlauf der Portbindung auf dem Baum
  `1577dd94cbe7438ff41334851a26d669b1dd7cfd` hat die Kennung `openiam-durchstich-2080213-30014`.
  Der weitere Lauf `openiam-durchstich-3107174-2096` auf dem oben genannten Gate-Baum nach
  den Korrekturen ist sauber und endete mit Exit 0. Die 90 JUnit-Dateien ergeben 470 bestandene
  Tests ohne Auslassungen. Dazu gehören das vollständige `RuntimeScenarios.run` mit PostgreSQL,
  die zehn Fälle von `RuntimePostgresTest` und die Gleichheitsauswahl aus slice-797.
  Sie belegen REG-E2E-012, E2E-019, SEC-79 und den Anteil von E2E-039 an beiden Operationen.
  Beide Vorläufe zählen ausschließlich für die Übergabe.
- Der unabhängige Lauf von `make stempel-check` im sauberen Klon des Lieferbaums am 30. Dezember
  von 14:40:15 bis 14:47:26 MEZ übernahm 53 von 53 stempelbaren Einheiten. Die Selbstprobe bestand,
  der Lauf endete mit Exit 0 und nannte keine Integrations- oder Generatoreinheit ohne gültigen Stempel.
  Die Arbeitskopie blieb sauber. Der Scope lief mit 300 Prozent CPU und 4 GiB Speichergrenze
  nach 0,03 Sekunden Wartezeit für 431,33 Sekunden. Es lief kein eigener E2E-Aufruf.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Kein offener Befund nach Prüfung der ergänzten Gegenproben | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Engine und Testkit | Kein Widerspruch zwischen den Lieferpunkten und den ausgeschlossenen Arbeiten. |
| Referenzanwendung | Der PostgreSQL-Vertrag verwendet den produktiven Katalog. Keine verbleibende Abweichung an der Bindung festgestellt. |
| Dokumentation und Sensoren | `docs/user/regelpakete.md`, Sensorindex und Beschreibungen folgen der Bindung. Keine Lockerung eines Gates. |
| Nachschauen | Die Korrekturen zu F-1 bis F-11 sind im Lieferbaum erhalten. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine offenen Klassen.

## Verdikt

**Merge-blockierend:** nein. Die drei Lieferpunkte sind im vereinbarten Umfang bestätigt.

**Übergabe:** An den Planner. Die Abschlussläufe `make e2e-embedded` und `make keycloak-e2e-embedded`
gehören nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) nacheinander auf den
Stand für `main`. Die Closure prüft den endgültigen
Gate- und Stempelstand, übernimmt die Berichte und füllt §6 und §7 einschließlich Lerneintrag und
Beobachtungsregister aus. Für die drei Risiken belegen E8 die eingeschränkte Liste, V5 die
unveränderten Tabellen und das leere Effektjournal und E11 die gleichen Abweisungen von
Vorschau und Befehl. Die Prüfung der drei Paarungen verbleibt bei der Wellen-Closure.
