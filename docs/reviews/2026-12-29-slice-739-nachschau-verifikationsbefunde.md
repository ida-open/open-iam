# Review-Report: Nachschau zu den Verifikationsbefunden von slice-739 — 2026-12-29

**Review-Art:** Code, unabhängige Nachschau zu V-1 bis V-3 der
[Nachverifikation](2026-12-29-slice-739-nachverifikation.md)

**Gegenstand:** slice-739 auf Basis `ba0d7988e` von main. Seit der
[Merge-Nachschau](2026-12-29-slice-739-merge-nachschau.md) ändern sich im Kotlin-Code allein die Tests
`PseudonymLaufanlageTest`, `PseudonymizationRunPortTest`, `PseudonymizationWorkContractTest`, `PurgeGroupsTest`
und `PseudonymPurgeDurchstichTest`. Hinzu kommen §3 des Plans, die Sensorbeschreibungen, Matrix und Stempel.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex · **Datum:** 2026-12-29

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

## Eingangs-Kontext

- slice-739 §§1–3, Abgrenzung zu slice-740, ARC-061 und AGENTS.md §§3–4.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary
  „Löschen und Vernichten“, [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1, 3 und 5.
- Suche in der Spezifikation nach `PSEUDO-E2E-008`, `PSEUDO-E2E-015`, `REKEY_VAULT`, `PURGE_KEY_FORMS`,
  `PseudonymizationRunPort`, `destroyedAt`, `equalityForms`, `PSEUDONYM_REKEY_BATCH_SIZE` und `@spec`.
  Gelesen wurden SPEC-004 d) und e), SPEC-213, SPEC-236 Nr. 3 und 4, SPEC-240 Nr. 1–4, SPEC-241 Nr. 2,
  SPEC-242 (008, 009, 012 und 015), SPEC-248, SPEC-484 Nr. 3–6 und 8, SPEC-486 Nr. 1, 4 und 5
  und SPEC-545 Anm. 12.

## Findings

| ID | Ausgang | Nachweis |
|---|---|---|
| V-1 | geschlossen | Je Tag-Zeile steht eine Kennung. Die Fallliste führt für beide B7a-Fälle je SPEC-004, SPEC-213, SPEC-241 und SPEC-484. B6 trägt SPEC-248 für 0, 499, 500 und 501 Formen. Der Cursorfall nennt SPEC-484 Nr. 3, 5 und 6. B9 nennt die Mandantensperre als Teilfall. Die Matrix zählt B14 unter Boundary als E2E-Fall. |
| V-2 | geschlossen | `verifyCandidate` sucht „danach“ über `findByAttribute`. Vor der Vernichtung kommen beide Objekte, danach nur das zweite. Die Aufzeichnung der MAC-Aufrufe beginnt nach der Initialisierung und enthält allein `mac-2`. Die frühere Form liegt nach der Suche noch vor. Ohne den Filter auf `destroyedAt` liefert die Suche beide Kennungen. |
| V-3 | geschlossen | B7 prüft alle vier Folgen aus Leaseablauf und Datenhaltungsfehler. B7a vergleicht den Anlagezeitpunkt mit der Sicht nach erneuter Übernahme bei Fälligkeit. B11 und B12 prüfen am Tresorlauf die fehlende Gesamtzahl vor der ersten Gruppe und nach der Wiederaufnahme eine Stunde später, den unveränderten Anlagezeitpunkt und am Datensatz den Wechsel von acht Versuchen auf null. |

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | INFO | Der neue Fall hat je Objekt eine Version. Die Freigabe je Version unterscheidet der bestehende Fall „die Zahl der Verweise folgt den Versionen und das Löschen gibt sie frei“ in `ProtectedValuesDurchstichTest` mit sechs Versionen. | slice-739 B14, SPEC-240 Nr. 1 | `PseudonymPurgeDurchstichTest.kt` · `private fun ProtectedValuesFixture.deleteToken()` | ja, `make e2e-embedded` | Träger des Teilfalls außerhalb der Zelle |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security` | geprüft, ohne Befund zu Filter, Versuchszähler, Zeitpunkten und Fehlercode |
| `blf/testing/blf-testing` | geprüft, ohne Befund zu Laufanlage, Übernahme, Wiederaufnahme und Tags |
| `referenzanwendung/src/durchstich` | Kandidatensuche vor der Bereinigung geprüft, ohne Befund |
| `docs/plan/planning` | geänderte Erwartungen zu V-1 bis V-3 geprüft, ohne Befund |
| `harness` | geänderte Zeilen zu Unit und Embedded geprüft, ohne Befund |
| `harness/sensors` | Beschreibungen zu den geänderten Fällen geprüft, ohne Befund |
| `docs/developer` | Matrix gegen die Fallliste geprüft, ohne Befund |
| `stempel` | geänderte Einheiten und Messdateien der Korrektur geprüft, ohne Befund |

## Laufbelege

Die sechs Gegenproben `739-verify-*` wurden anhand der angewandten Änderungen und der XML-Berichte gelesen.
B7 vertauscht beide erwarteten Codes bei wechselnder Fehlerart. B7a zeigt in beiden Fällen die Zeit der
Übernahme. B11total, B11resume und B12 scheitern jeweils an einem Vergleich. B14 scheitert an der zweiten
Treffermenge. Die frühere Probe `739-red-E2E2` verdoppelt die Freigabe. Die Zuordnung zur Variante
„je Objekt statt je Version“ ist bei der Verifikation getrennt zu lesen (F-1).

Die zwölf Unit- und drei Integrationsstempel der Korrektur stimmen mit den PASS-Hashes in `recheck739.log`
und `int739v.log` überein, die sechs Messdateien mit den zugehörigen Prüfsummen. `gates739v.log` endet
mit Exit 0 und weist 602 bestandene Vertragsfälle aus. Die Fallliste führt E2E als „nicht bewertet“.
Der positive Lauf auf dem Abschlussstand gehört zur Verifikation. Keine eigenen Builds oder Mutationsläufe.

## Summary

HIGH 0 · MEDIUM 0 · LOW 0 · INFO 1

**Finding-Klassen dieses Laufs:** Träger des Teilfalls außerhalb der Zelle

## Verdikt

**Merge-blockierend:** nein. Übergabe an die unabhängige Verifikation mit dem Hinweis auf den bestehenden
Fall zur Freigabe je Version.
