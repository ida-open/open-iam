# Review-Report: slice-303 — 2026-12-30

**Review-Art:** Code, gezielte Nachschau zu F-1 bis F-4

**Gegenstand:** slice-303 auf Basis `5a043f04a` von main. Die Nachschau erfasst die Korrekturen am
Durchstich, an den beiden Prozessfällen und den Anleitungen einschließlich Plan, Sensoren und Zuordnung der Fälle.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Erstbericht zu slice-303, Nacharbeit des Implementers und Plan §§1 bis 4, insbesondere D2 bis D4.
  Zur Abgrenzung des Entzugs im Zweifel wurden slice-648 und slice-790 Z11 gelesen.
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
  einschließlich der Grenzfälle, [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz),
  ARC-004, [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 3 und 5.
- `AGENTS.md` §§3.7, 3.8 und 4, `.claude/commands/implement-slice.md` Schritte 13, 17 bis 22.
- Suchausdrücke im gesamten Spezifikationsdokument waren `REG-E2E-013`, `SPEC-491`, `SPEC-401`,
  `REVOKED_IN_DOUBT`, `ProcessInstanceView`, `decisionId` und `matchedRuleIds`.
  Der Abgleich umfasst SPEC-123 „Ausgewertete Regeln“, SPEC-401 Nr. 3 a), e) und Nr. 4 a) (7),
  SPEC-461 Nr. 1 und 4, SPEC-462 Nr. 3, SPEC-466 und SPEC-491 Nr. 2.

## Findings

| ID | Kategorie im Erstbericht | Ausgang | Prüfung |
|---|---|---|---|
| F-1 | HIGH | geschlossen | Der Fall „eine angeforderte Aktion bestimmt den Zweig und steht mit den Pruefungen des Befehls im Audit“ trägt [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ohne Kriterium und REG-E2E-013. Die Fallliste nennt den Wechsel nach abgeschlossener Auswertung. Die Matrix lässt [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) Boundary im Abschnitt „Ohne Nachweis“. |
| F-2 | MEDIUM | geschlossen | `ValidierungDurchstichTest` führt bei SPEC-123 allein a) und b) für den ausgeführten Befehl. Die Fälle ohne Treffer enden vor der Änderung. Die tatsächlichen Prüfungen stimmen mit allen Tags des Falls überein. |
| F-3 | MEDIUM | geschlossen | `betrieb-audit.md` grenzt die Instanzansicht gemäß SPEC-491 Nr. 2 ab. `regelpakete.md` ordnet die neue Kennung der maßgeblichen Auswertung zu. Bei Abweisung verlässt der Ablauf `ProcessCommandStep.candidate` vor der Übernahme der Resultate. `ProcessKernel.fail` schreibt das Abweisungsereignis mit dem Fehlerübergang. |
| F-4 | MEDIUM | geschlossen | `ProcessCommandStepTest` prüft die Abbildung eines vorgegebenen Wegresultats unter ObjectChanged.v2 direkt am Eingang von `commandContext`. `ProcessUndeterminedAttributeTest` prüft getrennt am wirkenden Handler die erneute Wahl auf O und die neue Kennung im Kontext sowie im Eintrag. |

### Nachweis für D3

Die Bedingung im isolierten Fall liest ein Attribut. Der positive Zweig führt zum Entzug.
Das vorgegebene Ergebnis ohne Entscheidung liefert im Kontext und im Eintrag keine Kennung und
keine getroffene Regel. V2 startet mit `k = nein` auf der Ereignisversion und unbestimmtem `k`
am gesperrten Stand. Der Regelschritt hält den Nichttreffer von O fest. Am Entzug muss die neue
Kennung auf O von der festgehaltenen abweichen und mit der Instanz und beiden Angaben am Handler
übereinstimmen. Die Erzeugung des Resultats im Zweifel bei offener Position auf O ist in der
Satztabelle mit slice-648 und für die Verbindung mit unbestimmtem N mit slice-790 Z11 abgegrenzt.

Die JUnit-Berichte der Gegenproben weisen drei unterschiedliche Fehler aus. Bei fehlender Prüfung
der Kennung erscheint `test` als Treffer. Die Übergabe der älteren Resultate am Kandidatenweg ergibt
die falsche Kennung im Kontext. Die getrennte Übernahme der älteren Resultate allein für
`evaluations` lässt den Vergleich des Kontexts bestehen und scheitert erst am Eintrag.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process/` | geprüft, ohne Befund. An beiden Testklassen zeigen die Laufbelege für JDK 21 und 25 erfolgreiche Tests. |
| `docs/user/` | geprüft, ohne Befund zur Sichtbarkeit, erneuten Auswertung und Abweisung. |
| `docs/plan/planning/`, `harness/` | geprüft, ohne Befund. Plan und Sensor unterscheiden Kontextbildung und erneute Auswertung. |
| `referenzanwendung/src/durchstich/`, `docs/developer/` | geprüft, ohne offenen Befund. Zum wiederkehrenden Muster „Kommentar sagt mehr als der Code“ wurden sämtliche Tags des korrigierten Falls samt Klassentags, alle vier Bedingungsfälle, die Versionen vor und nach dem Wechsel und die erzeugte Zuordnung abgeglichen. Der Wechsel während laufender Auswertung ist außerhalb von D4. |
| `stempel/` | geprüft, ohne Befund zu den geänderten Testeinheiten. |

**Laufbelege**

Gelesen wurden die vorhandenen Protokolle von `make test` auf beiden JDKs, `make contract-test`,
`make integration-test`, `make spec-abdeckung` und `make gates` zur Nacharbeit sowie die JUnit-Berichte
der erfolgreichen und mutierten Prozessfälle. Die Gates am Zwischenstand mit den korrigierten
Prozessfällen und Anleitungen melden Exit 0. Die anschließende Präzisierung von F-1 betrifft nur
den KDoc, die Abgrenzung in §3, die generierte Matrix und die Stempel der Referenzanwendung.
Der erneute Lauf von `make spec-abdeckung` meldet keine Befunde. Die Nachschau umfasst für diese
letzte Präzisierung keinen neuen vollständigen Gate-Lauf. Der ausführbare Teil des Durchstichs
ist seit dem erfolgreichen Vorablauf unverändert.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Keine offenen Befunde. Die in der Nachschau erneut aufgetretene
Klasse „Kommentar sagt mehr als der Code“ betraf die Zuordnung zum Kriterium und ist vor Abschluss
der Nachschau geklärt.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-4 sind geschlossen.

**Übergabe:** Der Verifier prüft die Lieferpunkte und Laufbelege separat. Die gemeinsame Prüfung von
R3/O6 und die Zusammenführung verbleiben beim später integrierenden Slice.
