# Verifikationsbericht: slice-437 — 2026-12-15

**Review-Art:** Unabhängige DoD-, Spec- und Entscheidungs-Verifikation nach Modul 11.

**Gegenstand:** `slice-437` · Diff `587dd63f0f246fddd955cfcb645ac74f602d772e..757ec790acaf5d676de4d1d5ecb469439ecd03a2`.
Erstreview `d1902f1f4b993d174c6c2a4a95566b81f52bbfb8`, Nachreview `bde845926e5ae7ae4f2ff887aa22d08a31357b60`.

**Rolle:** .claude/agents/verifier.md · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-15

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

- `slice-437` §1–§3 und §6, Welle 011 §5. Grenzen der Vorgänger `slice-334`, `slice-416` und `slice-438` sowie
  der offenen Träger `slice-434` und `slice-439`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
- `SPEC-004` j), `SPEC-042` e), `SPEC-123` a), `SPEC-125` d), `SPEC-236` Nr. 2 und Nr. 5 c) Satz 2,
  `SPEC-240` Nr. 1, `SPEC-341` Nr. 1 c), `SPEC-386` Nr. 6 und 9 a), `SPEC-388` Nr. 1, 3 und 7,
  `SPEC-440` Nr. 2 und 5, `SPEC-441` Nr. 2, 4 und 6, `SPEC-542` Anm. 10, `SPEC-545` Anm. 12.
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3 bis §6. `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen. Unabhängige Laufbelege aus Matrix, Fallliste, Stempeln, Patches und JUnit-Ausgaben.

---

## Abgleich der Definition of Done

| DoD aus §2 | Ausgang | Beleg |
|---|---|---|
| Klasse und Satztabelle vor Eingriff | Bestätigt | `d5071dac2..6ef552c44` umfasst zehn Engine-Testdateien. §3 grenzt 82 Fälle und den Altfall (d) ein. 16 Tabellenzeilen sind umgestellt. `6a7ded8a1` und `88f51189b` sind Plan-Commits vor dem ersten Testdiff `e7c50cdd2`. Die Ergänzungen aus Erst- und Nachreview stehen in Plan-Commits vor den zugehörigen Korrekturen. |
| Fälle zu Reihenfolge, Menge, Zustand und Vertrag | Bestätigt | Beide JDKs belegen erlaubte Reihenfolgen oder leeres Mitschreiben sowie gezielte Verletzungen. In (d) sind Relationskennung und Version, ausbleibender Vorteilscheck, unveränderter Fachstand und die Teilfolge vor dem Guard getrennt beobachtbar. |
| Tags und erzeugte Matrix | Offen · V-1 | Eigene Fallliste und Matrix sind bytegleich mit den abgelegten Ausgaben auf dem Prüfstand, 0 Formbefunde. V-1 betrifft die fachliche Zuordnung von geerbten Tags. Die direkten Tags der Korrekturen zu Freigabe und Guard behalten ihre bestätigten Bezüge. |
| Reiner Test-Slice | Am Prüfstand bestätigt | 7 Engine-Testdateien, 2 Markdown-Dateien (Plan und Matrix), 12 Unit-Stempeldateien einschließlich Messdateien. Der Diff enthält keine Hauptquelle, Build-Datei, Schwelle oder Spezifikation. Die Closure verankert den endgültigen `git diff --stat` in §7. |
| Gates, Stempel und E2E-Auslöser | Am Prüfstand bestätigt | `make -j2 gates` auf `757ec790` Exit 0. Der eigene Stempellauf bestätigt alle Integrations- und Generatorbelege. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt 0 Auslöser. Das Vollgate auf dem gemeinsamen Hauptzweig gehört zur Closure. |
| Unabhängiger Review | Bestätigt | Erst- und Nachreview liegen auf den im Gegenstand genannten Commits. F-1, F-2 und N-1 sind dort geschlossen. V-1 ergänzt die Prüfung der DoD. |
| Doku-Update bei öffentlichem Vertrag | Auslöser entfallen | Der Diff betrifft interne Testorakel und ihre Nachweise. |
| Closure-Notiz mit Steering-Loop-Eintrag | Closure | §7 wartet auf den Planner. Dessen Beleg bindet Review, Verifikation und Hauptzweiglauf. |
| Beobachtungs-Register | Closure | V-1 gehört zur Befundklasse „Tag nennt mehr als der Fall prüft“. Der Planner prüft den bestehenden Registereintrag. |
| Ausgänge der Risiken | Closure | §6 führt zwei Risiken. Die 41 Einzelproben und die Findings liefern die Ausgänge für §7. |
| Anker, Folge-Slice und Register | Wellen-Closure | Die fachlichen Träger sind unten aufgelöst. Die drei Paarungen prüft die Wellen-Closure. |

## Plan-vs-Code und Entscheidungen

- **(a) Audit-Kennungen.** Beide Fälle prüfen die Menge und die Anzahl. Das leere Relationsfeld und der Fall ohne
  `rightsChange` haben eigene Orakel. Der Wechsel der Reihenfolge ist grün, eine fehlende oder doppelte Kennung rot.
- **(b) Rückschreiben.** Der Test beobachtet Objekt, Outbox, Mitschreiben und Aufruferschritt je einmal und das Audit
  zuletzt. Der Fixture-Aufruferschritt vollendet den Auftrag in derselben `UnitOfWork`. Einzelproben verschieben ihn
  in einer zulässigen Vorfolge oder lassen ihn fehlen und wiederholen ihn.
  Der CAS der Worker-Lease hat ein eigenes Orakel außerhalb dieses Tests.
- **(c) Rücknahme.** Beim Zähl- oder Freigabefehler steht ein bestätigter Zustand vor dem absichtlich geworfenen Fehler.
  Referenzzahl und je Fall offene Urheber oder Version, Historie und Outbox werden nach Rücknahme verglichen.
  Der verlorene Objekt-CAS erhält bestätigte Version, Historie, Outbox, Mitschreibstand und Audit. Ein bloßer Versuch
  innerhalb der abgebrochenen Transaktion ist zulässig. Bleibende Referenz-, Urheber-, Outbox- oder Auditwirkung
  schlägt fehl.
- **(d) Bestehende Relation.** Der Test hält vorbereiteten `ADVANCE`, Mandantensatz und Teilnehmersperre in
  Vertragsfolge. Teilnehmersperre und Rechteöffnung liegen vor dem ersten Lesen. Die beiden konkreten Policyfragen und
  der gelesene Relationssatz sind beim `MutationGuard` sichtbar. Kennung, Version, ausbleibender Vorteilscheck und
  Fachstand sind getrennte Orakel. Das leere Mitschreibdelta bleibt grün.
- **Weitere Zeilen.** Seitenlauf, Cursor, UUID-Ordnung und Limit folgen dem Ergebnis. Der Freigabe- und beide
  Vermerkfälle prüfen Häufigkeit und Inhalt. Die Zuordnung beider umbenannten Fälle steht in §3. Die Umzugsbilanz meldet
  zwei zugeordnete Fälle und 0 Befunde.

§2 und §1 halten die Grenzen der Vorgänger. Die Reaktion auf einen verlorenen Vermerk-CAS und die Reichweite der
Vorschau bleiben bei `slice-434` Nr. 4 und Nr. 1. Dessen Nr. 12 bis 14 tragen Freigabereihenfolge, Fehlercode beim
Tresorausfall und Reihenfolge der Fragen bzw. Zählungen. Der Diff entscheidet keinen dieser Punkte. Das referenzierte
Löschen und die Rechteentscheidung bleiben bei `slice-439`. Dessen Bestandsfall zum Guard-Argument ist im Diff allein
an den typisierten Mitschnitt angepasst und behält seine ursprünglichen beiden Assertions. Die Fälle der
Mandantentrennung behalten ihre Bezüge aus `slice-438`.

Der Plan führt Unit-Orakel, Fallliste und Stempel nach den Entscheidungen zur Transaktionsgrenze, zur Auditfolge und
zum Test-Schnitt. Die Prüfläufe beobachten Auswirkungen im Unit-Aufbau. Die gemeldeten Gegenproben betreffen dieselbe
jeweils begrenzte Beobachtung am veränderten Produkt- oder Fixture-Pfad. Der Diff trifft 0 Pfade der geschlossenen
E2E-Liste aus `SPEC-542` Anm. 10 Nr. 7 einschließlich des dort genannten Rahmens. Die Wellen-Closure behält ihre Läufe.

### Laufbelege

| Sensor bzw. Probe | Stand und Beobachtung |
|---|---|
| `make -j2 stempel-check spec-abdeckung` | Eigener Lauf auf `757ec790` in 82 s, Exit 0. Festgelegte Stichproben `test-blf-api-jdk21` und `test-open-iam-api-jdk21` PASS. Selbstprobe, drei Integrations- und zwei Generatorstempel gültig und bytegleich. 1.997 Fälle mit Kennung, 512 Festlegungen ohne Nachweis, 0 Formbefunde. Matrix und Fallliste bytegleich zum Implementer-Lauf. |
| `make -j2 gates` | Implementer-Lauf auf exakt `757ec790`, Exit 0. Arbeitsbaum-Inhaltshash unabhängig nachgerechnet `47bb07fe65b0506104a2ca2ab7156ec3e0bc38bc7e3bbbdb1cdefcbb1a6c369a`. Diff-SHA-256 nachgerechnet `493d7c5026a3df2f9e563fbcd67f5dbfa202d00336bcf64688ca1ead97bd87e8`. SOLID und Umzugsbilanz 0 Befunde, 22 Module erfüllen die Schwellen. |
| Erste Gegenproben | 8 grün und 18 gezielt rot auf Teststand `e7c50cdd2`. Patch und frisches JUnit-Ergebnis je JDK und Probe. Bis `e4bd1286d` bleibt der Folge-Diff in den Testquellen bei KDoc. |
| Nacharbeitsproben | 1 grün und 7 gezielt rot auf `78ed3e588` mit Stempelbasis `784488e07`. Nach dateilokaler Auslagerung 1 grün und 6 gezielt rot auf `95dc77e44`. Die vier Öffnungs-, Guard- und Fragen-Assertions bleiben erhalten. Die JUnit-Berichte beider JDKs weisen jeweils die vorgesehene Assertion aus. |

Der vorherige Fehllauf `5fa6e2489` nennt `MAX_LINES_PER_CLASS`. Die dateilokale Auswertung behebt den Befund,
wie der enge Lauf auf `59b229b6b` und das Vollgate auf `757ec790` zeigen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die Fallliste führt geerbte Klassen-Tags auch an Fällen ohne entsprechende Vertragsbeobachtung. Die Formprüfung akzeptiert diese Zeilen als PASS. | `slice-437` §2 Tags, Welle 011 §5 Regel 3, [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 e), 5 | `ObjectDeletionCleanupTest.kt`, `ObjectWriteBackTest.kt`, `EngineObjectWriterTest.kt` · effektive Tags in nachstehender Tabelle | ja, Fallliste für die Tag-Erbschaft, Lesen der jeweiligen Assertions für den Vertrag | Tag nennt mehr als der Fall prüft |

| Datei und Fallgruppe | Zeilen der auf `757ec790` erneut erzeugten `build/spec-abdeckung/faelle.tsv` und Beobachtung |
|---|---|
| `ObjectDeletionCleanupTest` · Rücknahme und Geltungsraum | 1059 und 1070 erben `SPEC-125` d) und beobachten nach dem Abbruch den erhaltenen Bestand. 1067 und 1068 erben d) sowie `SPEC-240` Nr. 1 im reinen Scope-Fall. Dieser beobachtet `ScopeViolation` und ausbleibenden Zugriff bzw. Freigabe. Die Freigabeprobe 1052/1053 beobachtet dagegen das Freigeben je Token und Version. |
| `ObjectWriteBackTest` · verlorener CAS und Kennungen im Audit | 1126 und 1135 erben `SPEC-042` e), doch weder CAS-Rücknahme noch der Kennungsfall prüfen Actor oder Scope. In 1138 erbt der Kennungsfall zudem `SPEC-440` Nr. 5 und prüft den Inhalt des Audits. Die Teilfolge des Schreibskripts steht als eigenes Orakel in 1117. |
| `EngineObjectWriterTest` · direkter Tresoraufruf und fremde Transaktion | 978 und 998 erben `SPEC-440` Nr. 5 bei isoliertem `addTokenReferences`. 1000 erbt Nr. 5 bei Prüfung der fremden Transaktion. Diese Fälle beobachten Tresoroperationen und Scope. 980 beobachtet dagegen bei einem Fehler die Rücknahme des Writer-Ablaufs entsprechend dem letzten Satz von Nr. 5. Der zweite Klassen-Tag derselben Kennung mit Nr. 6 wird in diesen Zeilen nicht emittiert. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Übrige effektive Klassen-Tags der Diff-Dateien | Die geänderten Seitentests prüfen die Überlagerung nach `SPEC-388` Nr. 1 b) in 1034, 1036, 1038 und 1042. Die Scope-Fälle überschreiben mit Nr. 1. In den geänderten Testklassen von `ObjectMutationCommandRightsTest` und `RecalculationRightCheckTest` stehen keine Klassen-Tags. `InMemory.kt` ist eine Fixture-Datei. |
| Mutation, Scope und Stempel | Die sichtbaren Probeausgänge, die Ausgabe der Fallliste und die gültigen Stempel passen zum angeführten Stand. Die beiden Tag-Korrekturen des Nachreviews sind in der emittierten Fallliste sichtbar. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klasse dieses Laufs:** Tag nennt mehr als der Fall prüft.

## Verdikt

**Merge-blockierend:** ja. V-1 betrifft §2 Tags.
Fallorakel, Test-Schnitt und Laufbelege am Prüfstand sind bestätigt.

**Übergabe:** Der Implementer ordnet die Klassen-Tags den Fällen mit beobachteter Teilzusage zu und erzeugt die
Fallliste sowie Matrix erneut. Die Verifikation liest die emittierten Zuordnungen und prüft die Stempel danach am
korrigierten Stand. Der Planner verankert die Berichte und den gemeinsamen Hauptzweiglauf in §7.
