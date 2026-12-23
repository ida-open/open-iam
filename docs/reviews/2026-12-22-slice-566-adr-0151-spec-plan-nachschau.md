# Review-Report: slice-566 — aufrufgebundene Standursachen — Nachschau R2

**Review-Art:** Norm-, Design- und Plan-Review, gezielte Nachschau der fünf R1-Befunde.

**Gegenstand:** R2, gemeinsame Fassung auf `2edfba701` und Normbasis `e23ef45d8`.
SHA-256 `dde4ef60283ae626f9dd8e915bb858c7413fdba061744eae2580bba9e7311139`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- R1-Bericht `2026-12-22-slice-566-adr-0151-spec-plan-review.md`, feste R1- und R2-Fassungen sowie
  Architect- und Planner-Übergaben.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), ARC-004 und ARC-087.
- SPEC-120/124/402/457/461/462 und die bestehenden Fehler-, Herkunfts- und Formverträge SPEC-401, SPEC-454,
  SPEC-491, SPEC-486, SPEC-531, SPEC-082, SPEC-123/442.
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md),
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) (angenommener Normstand).
- Pläne 061, 315, 566, 302, 312, dieselben tatsächlichen Auswertungs-, Prozess-, Codec- und Testträger wie R1;
  AGENTS.md §§3/6, Reviewer-Skill und Baseline v7.0.0 Modul 4/5/10.

## Findings der Nachschau

| R1-Befund | Ausgang | Nachgeprüfter Beleg in R2 |
|---|---|---|
| F-1 HIGH | geschlossen | SPEC-457 Nr. 6 definiert die beiden aufrufgebundenen internen Auswertungsformen `StepCauseEvaluation` und `ProcessCandidateCauseEvaluation` mit konkreten Ein- und Ausgängen. Der Prozesskern verwendet die nötige Form obligatorisch für den regulären Schritt bzw. die Kandidatenauswertung, eine fehlende Bindung führt bei Initialisierung zu `PORT_NOT_CONFIGURED`. Die vollständige fachliche Standursachenform und die tatsächlich ausgewerteten früheren Ergebnisbezüge stammen aus demselben einmaligen transaktionsgebundenen Aufruf. Bei gebundener direkter Beobachtung steht die beobachtete reguläre Ergebnisform, sonst allein das reguläre Kandidatenergebnis. Der alte vollständige Vergleich und die bestehende direkte Wert-/Positions-/Versionsbindung bleiben erhalten. Die drei Pläne verankern die konkreten Vertrags-, Kompositions- und Produktprüfträger. |
| F-2 HIGH | geschlossen | SPEC-457 Nr. 6 e) ordnet die dauerhaft ungültige Form der tatsächlich betroffenen Instanz und ihrer fälligen Weiterverarbeitung zu. Metadatenlesung für Übernahme, Abbruch und Statusabfrage hängt nicht von der Ursachenform ab. Fehlerhafte Herkunft führt unter geltender Transaktions-, Sperr-, Abbruch- und Lease-Bindung zu `FAILED` ohne Wiederholung, nach bestätigtem Abschluss zu `advance DONE` und Fortsetzung des Gruppenworkers. Vor Fälligkeit, fremder Lease, bereits feststehendem Abbruch, Versuchszählung und ausstehender Commit-Bestätigung gelten die bezeichneten bestehenden Folgen. Tatsächlicher Ladefehler, vorübergehende Persistenzstörung und fehlender historischer Herkunftsbeleg behalten ihre unterschiedlichen Fehler-/Retry-/Auditwege. Die Auditierung folgt der wirklichen abgewiesenen Aktion. 566 §3 ordnet die regulären Kompositions-, Speicher-, Fehler-, Worker- und Abfrage-/Abbruchbelege konkret zu. |
| F-3 MEDIUM | geschlossen | SPEC-402 Nr. 7 e), SPEC-462 Nr. 2 c), SPEC-124 und SPEC-457 Nr. 6 b) verlangen bei jeder tatsächlichen `EVALUATE_RULE`-Auswertung den fachlich nötigen `$id`-Stand des vorhandenen typgebundenen auslösenden Objekts. Der tatsächliche Objektbezug trägt eine gültige `CAUSES`-Menge. Ein nachweislich leerer Ausdrucksbeitrag ist allein aufruflokal `KNOWN_EMPTY`; das vollständige neue Regelresultat hat weiterhin ein gültiges `CauseSet`. Semantische `$id`-Lesung, tatsächliche gelesene Abwesenheit, leere Kantenmengen, Ersatzmengen und `unknown` bleiben fachliche Beiträge. Nur technische Größen-, Typ- und Deklarationslesungen tragen keinen Beitrag. Die bestehende Objektfehler-/Kandidatenbindung gilt. SPEC-461 Nr. 4 und Nr. 1 sind hinsichtlich syntaktisch fehlendem `when` und fehlendem ausgewertetem Wert nun eindeutig. Die tatsächlichen Regel-, Root- und Feldformen sind den regulären Tests beider Eingänge zugeordnet. |
| F-4 MEDIUM | geschlossen | SPEC-124 und SPEC-457 Nr. 6 f) verlangen sowohl die tatsächliche Neuanlage des Ergebnisses als auch den bewahrenden erneuten Eintrag bereits festgeschriebener Ursachen. 566 §3 nennt die beiden wirklichen Ergebniserzeuger in `ProcessKernel` und `ProcessStandwahl`, die Codec-/Copy-/Transition-/Wegwechselpfade und die bereits vorhandenen Testträger der regulären Fortführung. Die gültige neue Ergebnisform, ein tatsächlicher `unknown`-Beitrag und das ältere Ergebnis ohne Ursachenzuordnung sind separat getragen. Die Memory-Kompositionsprobe hat einen eigenen sachlich passenden Nachweis. Die wirklichen PostgreSQL-Fälle `ProzessTest` und `ProzessStandwahlPostgresTest` tragen Speicherung, Wiederanlauf, reguläre Folgewirkung und die bestehenden Wert-, Ereignis-, Audit-, Positions-, Entscheidungs- und Versionsbelege. Der vollständige spätere `result`-Knoten-Vertrag bleibt in 312 zugeordnet. |
| F-5 LOW | entfallen | R2 erhält die tatsächlich geltende Entscheidung 0125 zur nichtleeren vollständigen Herkunft eines Regelresultats. Die R1-Teilablösung der Darstellungsform entfällt sachlich. Die neue ADR legt die ergänzende interne Aufrufbindung und deren konkretisierte Fehlerfolge fest. Bestehende akzeptierte ADRs bleiben inhaltlich erhalten. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| R2-Basis und Patch | SHA-256 der drei Prüffassungen stimmt. Die feste Prüfbasis wurde bytegleich gegen die bezeichneten Commitdateien gehalten. Der kombinierte `git apply --check --whitespace=error-all` endet erfolgreich. |
| Datendarstellung und Modulgrenze | Bestehende `CauseSet`- und Resultatdarstellung bleiben gültig. Die belegte leere Menge wird ausschließlich im internen aufruflokalen Standbeitrag geführt. Die Auswertung erreicht den Prozesskern weiterhin über `blf-api`. Keine zusätzliche dauerhafte Ablage und kein externer Driving Port. |
| Lieferung und Dateibesitz | 566 baut nach integrierten und abgeschlossenen 061/315 auf main. Der separat geprüfte erste 302-Teil verbleibt bis zur vollständigen 302-Lieferung auf seinem Zweig. 566 übernimmt den Parser-/Checker-Schreibzugriff für seine bestehende minimale reale Prozesslesebindung; 302 integriert später den tatsächlich gelieferten 566-Stand, führt beide fachlichen Änderungen zusammen und schließt erst nach voller REJECT-Bindung. 312 behält die vollständige Compiler-/Typ-/Pfad- und `result`-Abnahme. |
| Bisherige Produkt- und Abnahmeverträge | Die bestehende Schutzentscheidung, die geschlossene direkte Beobachtung und die vollständigen öffentlichen Formen, Instanzabfragen, Audit-/Ereignis-, Fehler- und Transaktionsverträge gelten fort. Alle zuvor zugeordneten regulären Fach-, Integrations-, Gate-, Form- und E2E-Pflichten bleiben vollständig zugeordnet. Keine Schwellen- oder Ausnahmeänderung. Produktbau und unabhängige Verifikation des tatsächlichen integrierten Stands bleiben geschuldet. |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

Vier R1-Befunde geschlossen. Der Teilablösungsanker aus F-5 entfällt aufgrund der sachlich revidierten
Darstellungsentscheidung. Keine weiteren fachlichen Befunde.

## Verdikt

**Merge-blockierend:** nein. Die präzisierte interne Aufrufbindung, vollständige gültige Ergebnisursachenform,
Fehlerfolge und konkrete Dateizuordnung sind gemeinsam freigabefähig. Die tatsächliche Operatorfreigabe bleibt
Bedingung für die Annahme der neuen Entscheidung. Die Nachschau erfolgt lesend auf fester Basis; keine
Repository-Änderung und kein Produktlauf. Die spätere unabhängige Produktverifikation bleibt geschuldet.
