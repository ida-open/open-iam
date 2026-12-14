# Review-Report: slice-422 — Nachschau — 2026-12-14

**Review-Art:** Code-Review der Nacharbeit gegen Slice-Plan, Entscheidungen und Hard Rules.

**Gegenstand:** slice-422, Hauptzweigbasis `1c42bd929`. Geprüfter Korrektur-Diff `2e960eb8f..14a03a45f`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-14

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

- Erstbericht zu slice-422 vom 14. Dezember, F-1 bis F-3 und der Nacharbeitsauftrag für dieselbe Befundklasse.
- Slice-Plan §3 und §7 sowie wave-011-testabdeckung §5, insbesondere Regeln 3, 7, 9 und 11.
- [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 5 und 6,
  `SPEC-545` Anm. 12, `AGENTS.md` §3.7 und die nachstehend zitierten Festlegungen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die zwei neuen Audit-Tags rechnen Codec-Abweisungen den Regeln für die kanonische Hashprojektion und deren Rekonstruktion zu. Beide Fälle bleiben grün, wenn die Projektion einer verarbeitbaren Gruppe die UUID in Großbuchstaben ausgibt oder optionalen Inhalt als JSON-`null` projiziert: Sie beobachten ausschließlich die `IllegalArgumentException` der Lesefunktion für beschädigten Speichertext. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 und 6, AGENTS.md §3.7, SPEC-123 Manipulationserkennung a) (2) bis (4) | `AuditStoredGroupsTest.kt` · `ein fremder Schluessel, ein fehlendes Pflichtfeld und eine nicht kanonische UUID sind unlesbar` sowie `ein verschachteltes null und eine falsche Wertform sind unlesbar` | nein, Quelltext gegen die Festlegung lesen | Tag nennt mehr, als der Fall prüft |

Die erste Probe verändert gespeicherten Supplement-Text und erwartet die Ausnahme von `readTenant` für einen fremden
Schlüssel, ein fehlendes Pflichtfeld und eine UUID in Großbuchstaben. SPEC-123 Manipulationserkennung a) (3) verlangt
Kleinschreibung für die **Ausgabe** im kanonischen Inhalt. Die zweite Probe erwartet dieselbe Ausnahme für explizites
`null` und falsche Strukturen. a) (2) regelt das Weglassen im kanonischen Inhalt. a) (4) fordert die Neubildung aus
einem gespeicherten Ereignis. Beide Fälle enden vor einer Neubildung. SPEC-441 Nr. 7 regelt die Rückgabe beschädigter
Strukturen über `verificationRecords`, SPEC-222 Nr. 4 e) deren Befund in der Kettenprüfung. Die Fälle rufen beide
Operationen nicht auf und prüfen den vorgelagerten Decoder isoliert.

Die Befundklasse aus F-3 ist damit in zwei neuen Zuordnungen wieder aufgetreten. Die Nacharbeit umfasst alle in der
Korrektur neu gesetzten Audit-Tags. Für jeden Tag zählt die direkt beobachtete Operation, etwa Codec-Abweisung,
kanonische Projektion, Wiederherstellung aus gültiger Speicherung oder Kettenprüfung.

## Ausgang der ursprünglichen Findings

| Finding | Ausgang und Beleg |
|---|---|
| F-1 | Behoben. In `ModelConditionNestingTest.kt` ist der Freitext zu SPEC-460 Nr. 10 auf fehlendes Ergebnis unter `not`, vorhandene und fehlerhafte Argumente begrenzt. Das KDoc nennt die drei beim Stand `FEHLT` ausgelassenen Wrapper-Varianten und slice-375. |
| F-2 | Behoben. `ChangeEvaluationGuardTest.kt` E8 und `GuardPreviewTest.kt` V14 führen die tatsächlich übergebene Auswahl nach SPEC-388 Nr. 1 d). V8 nennt den Vergleich mit Werten der Vorschau nach SPEC-386 Nr. 4 f) und `pending = false`. `ModelDecisionTest.kt` behält beim Principal die Auswertungs-Tags. Die Erstellung der Prozessfrage steht als Fixture im KDoc. `TenantModelPolicyTest.kt` nennt den zweimaligen Aufruf und die einzige Entscheidung für den anderen Mandanten. Der Fall erscheint in §7 ohne Tag. |
| F-3 | Die ursprüngliche Zuordnung ist behoben. Der Klassen-Tag in `AuditStoredGroupsTest.kt` entfällt. `policyChange liest je Parameter die Werteform zurueck` prüft die Feldform unter SPEC-123 Sicherheitsrichtlinie. Die beiden neuen Abweisungs-Tags derselben Klasse bilden den Restbefund N-1. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-policy/src/test`, geänderte Fall-Tags und Teilregeln | Geprüft, ohne weiteren Befund. Der Vorteilsvergleich für Identitäten steht ausdrücklich in SPEC-384 Nr. 2 g). Bei gleicher Aufwandgrenze nennt der Tag in `ChangeKindGuardTest` den gemessenen Aufwand. Der Abbruchfall vergleicht Dokumente eines Typs. `TenantModelPolicyTest` misst die übergebene Frist und den Besuch des Katalogs im Budget-Aufruf. Die Fallliste führt die korrigierten Vorschau- und Principal-Zuordnungen. |
| `blf/core/blf-policy/src/test`, geänderte Klassen-Tags und Empfänger | Geprüft, ohne weiteren Befund. `AssignmentEndComparisonTest` beobachtet den Verlust oder Fortbestand eines Verbotsnamens am Zeitraum ab dem Prüfzeitpunkt. `MutationModelComparisonTest` unterscheidet in seinen Empfängern neu angelegte Identität und gelöschten Gegenstand. `OwnAdvantageSourcesTest` begrenzt den Tag auf den Guard-Vergleich für die vom Double gelieferten Identitäten. `RightsRelevanceTest` prüft in beiden Empfängern Attributquellen des Modells. |
| `blf/testing/blf-model-tests/src/test`, weitere Änderungen | Geprüft, ohne weiteren Befund. In `AuditStoredGroupsTest` beobachten die übrigen Ereignisfälle die jeweils bezeichneten Inhalts- oder Rekonstruktionsmerkmale. Der `NumericExpressionsTest` hält Zahlenvergleich und Textgleichheit in der Routine und `min` und `max` mit leerer Sammlung fest. |
| Testquellen im Diff und Plan | Geprüft, ohne Befund zum Umfang. `git diff --unified=0` zeigt ausschließlich Änderungen an KDoc unter den Testquellen. §7 grenzt die weggefallenen Prüfaussagen ein. Die Matrix und die Stempel sind die übrigen geänderten Artefakte. |
| Übergebene Implementer-Belege | Der Laufkopf entspricht dem geprüften Korrekturstand. `make spec-abdeckung`, `make umzugsbilanz` und `make gates -j2` sind mit Exit 0 belegt. Die Umzugsbilanz zählt 0 Wegfälle. Die Tests wurden in der Nachschau anhand ihres Rumpfs beurteilt. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tag nennt mehr, als der Fall prüft.

## Verdikt

**Merge-blockierend:** ja. Die neuen Tags zu N-1 zählen die kanonische Hashprojektion als geprüft.

**Übergabe:** Implementer zur Korrektur von N-1 und zum Abgleich der Tag-Zuordnungen der Audit-Fälle. Verifier nach
unabhängiger Bestätigung der Korrektur.
