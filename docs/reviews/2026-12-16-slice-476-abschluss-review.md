# Review-Report: Slice 476 — 2026-12-16

**Review-Art:** Code und begleitende Dokumentation gegen Slice-Plan und Konventionen.

**Gegenstand:** `slice-476`, veröffentlichter Anspruch `d12718ce89f2479461a0620549c123689954fea5`,
geprüfter Technikcommit `e64c3e35d1f358d00ddd9766ed843fa1eafc0d67` und Quellstand `40d96767e`.
Die Nachschau umfasst die zwei Befunde am ersten Vorentwurf.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · <!-- d-check:ignore (Repo-spezifischer Skill-Pfad) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- Slice 476 §1 bis §3, §5 und §8, Welle 011, ursprünglicher und korrigierter Vorentwurf sowie Lieferdiff.
- Berechnete Attribute und dauerhafte Neuberechnung mit den Kriterien Happy, Boundary und Negative.
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- `SPEC-011`, `SPEC-085` (`E2E-018`), `SPEC-461` Nr. 2, `SPEC-513` Anm. 6 Nr. 3,
  `SPEC-542` Anm. 10 und `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-003` und `ARC-019`. [Architektur](../../spec/architecture.md)
- Stempel, Teststufen, Testquelltext-Tags und E2E-Auslöser.
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.7, §3.8, §4 und §6 sowie die Reviews zu
  [Slice 470](2026-12-16-slice-470-abschluss-review.md) und
  [Slice 475](2026-12-16-slice-475-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der erste Vorentwurf nannte den paketübergreifenden Zweierzyklus einen transitiven Zyklus. `E2E-018` unterscheidet den direkten Zweierzyklus von der transitiven Kette über drei Attribute. | [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Negative · `SPEC-085` Fall `E2E-018` | Vorentwurf · „Negative, transitiver Zyklus“ | ja · Abgleich der Regelabhängigkeiten | Aussage über den Messumfang hinaus |
| F-2 | MEDIUM | Der erste Vorentwurf verglich den über Paketkennung und Version geladenen Inhalt. Eine Abweichung von Digest oder Sequenz im aktiven Zeiger blieb durch diesen Vergleich unbeobachtet. | [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) Negative · `AGENTS.md` §3.7 | Vorentwurf · `activeContents()` | ja · Vergleich von `activeStands` und `standContent` | Orakel erfasst den zugesagten Zustand unvollständig |
| F-3 | LOW | Der Plan nennt für einen hypothetischen E2E-Auslöser den Verifikationsstand. `SPEC-542` bindet diesen Lauf an den Stand, der nach dem letzten Main-Abgleich nach `main` geht. | `SPEC-542` Anm. 10 Nr. 6 b) · [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) | Slice 476 §3 · „auf dem Verifikationsstand“ | ja · Abgleich des Wortlauts | Plan nennt abweichenden E2E-Prüfstand |

| Finding | Ausgang der Nachschau auf `e64c3e35d` |
|---|---|
| F-1 | Geschlossen. Der Entwurf schließt den Dreierzyklus über `sort_name`, `search_name` und `display_name` erst beim Zusammenführen mit den anderen aktiven Ständen. |
| F-2 | Geschlossen. Der Test vergleicht jeden gelesenen Stand mit seinem aktiven Zeiger und hält bei der Abweisung sowohl die tatsächlichen Zeiger als auch die kanonischen Bytes fest. |
| F-3 | Redaktionell offen. Für den geprüften Diff liegt kein E2E-Auslöser vor. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Engine-Orakel zu Happy | Geprüft, ohne offenen Befund. Das bestehende Unit-Orakel beobachtet den gültigen aktiven Stand als Voraussetzung, unveränderte Auftragszahl beim ungelesenen E-Mail-Feld, den ausstehenden Auftrag mit `causeVersion = 4` beim geänderten Familiennamen und den regulären Worker mit `Ada Byron` in Version 5. Der Diff ergänzt allein die Zuordnung zu Happy. |
| Katalog-Orakel zu Negative | Geprüft, ohne offenen Befund. Die Selbstreferenz scheitert mit `RULE_CYCLE_DETECTED` bei `submit`. Der für sich azyklische Nachfolger wird übernommen und schließt erst bei `activate` die Kette aus drei berechneten Textattributen. Beide Fälle vergleichen die aktiven Zeiger mit Version, Digest und Sequenz sowie die kanonischen Bytes und unveränderte Katalogdatensätze. Die Basis für die Aktivierungsabweisung liegt nach der Übernahme des Entwurfs. Das separate Abweisungsaudit gehört nicht zum Datensatzvergleich. |
| Fixture, Sensoren und Scope | Geprüft, ohne offenen Befund. Die bestehende Katalog-Fixture verwendet für unveränderte Aufrufer denselben Standard-Snapshot. Die zusätzliche Eigenschaft gilt für den neuen Testaufbau. Sensorindex und Beschreibung benennen Katalogzyklen und Neuberechnung. Der Diff umfasst keine Produktionsquellen oder Quellpfade von Slice 474. |
| Matrix und Abnahmekriterien | Geprüft, ohne offenen Befund. Eine Happy-Methode und zwei Negative-Methoden stehen als Unit-`PASS` in der Fallliste. Genau die beiden zugehörigen Schlüssel gehen aus dem offenen Matrixblock ab. Boundary, Broker-Doppelzustellung und E2E-018 tragen ihre bestehenden Nachweise. |
| Trigger und E2E-Auslöser | Geprüft, ohne offenen Befund am Lieferdiff. Slice 475 ist im veröffentlichten Anspruch abgeschlossen. Der Diff `d12718ce8..e64c3e35d` enthält drei Unit-Testdateien, Sensor- und Matrix-Markdown sowie erzeugte Unit-Stempel. Er berührt weder `referenzanwendung/` noch E2E-Skripte oder den Rahmen nach `SPEC-513` Anm. 6 Nr. 3. Damit liegt kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 vor. |

### Beobachtete Laufbelege

Der korrigierte Vorablauf auf `6c55333b8` endete um 17:10:44 MEZ mit Exit 0. Der Lieferlauf
`make solid-check coverage-check spec-abdeckung` endete auf dem Quellcommit `40d96767e` um 17:35:41 MEZ
mit Exit 0. `RecalculationTest` und `RulePackageCycleTest` führen je JDK 21 und 25 jeweils 30 und zwei Fälle
ohne Auslassungen und Fehler. Der archivierte Testquell-Diff ist bytegleich mit den Teständerungen in
`d12718ce8..e64c3e35d`.

Die Archivmatrix ist bytegleich mit der Matrix auf `e64c3e35d`. Der Vergleich mit dem veröffentlichten Anspruch
ergibt 495 → 493 offene Positionen, Happy und Negative zu
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
als einzige Abgänge sowie null Zugänge
und null Befunde. Die drei Integrationsstempel werden in der Matrix als `Einheit PASS` ausgewiesen.
`make contract-test` im Vollgate meldet 558 bestandene Fälle. Das Vollgate auf `e64c3e35d` hat einen
Startbeleg. Seine Abschlussquittung und die Gegenproben hält der Verifier fest.

## Summary

| Kategorie | Anzahl | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 2 | 0 |
| LOW | 1 | 1 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Aussage über den Messumfang hinaus ·
Orakel erfasst den zugesagten Zustand unvollständig ·
Plan nennt abweichenden E2E-Prüfstand.

## Verdikt

**Merge-blockierend:** nein im Code-Review auf `e64c3e35d`. Die Nachschau schließt F-1 und F-2. Der offene
redaktionelle Punkt F-3 betrifft einen in diesem Diff ausbleibenden Auslöser.

**Übergabe:** Dieser Bericht begleitet den Technikstand zur unabhängigen Verifikation. Der Verifier hält DoD,
Gültigkeit der Stempel, Gegenproben, Vollgate und Prüfstand in seinem getrennten Bericht fest. §7 übernimmt
Befundklassen und Ausgänge in die Registersichtung.
