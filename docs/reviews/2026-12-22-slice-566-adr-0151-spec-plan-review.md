# Review-Report: slice-566 — bekannte leere Regelresultat-Herkunft — 2026-12-22

**Review-Art:** Norm-, Design- und Plan-Review vor Bau.

**Gegenstand:** R1, kombinierte Fassung auf `2edfba701` und Normbasis `e23ef45d8`.
SHA-256 `ecd55b46822eaa0c0ebaddb43c0e98bd853bdf0af506e8f7eb01d83504cac8e5`.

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

- R1-Spec-/ADR- und kombinierter Planpatch, jeweilige Architect- und Planner-Prüfübergabe.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), ARC-004 und ARC-087.
- SPEC-120, SPEC-124, SPEC-401 Nr. 4, SPEC-402 Nr. 1/5/7/8, SPEC-441 Nr. 4 f),
  SPEC-454, SPEC-457 Nr. 1, 5 b)–e), SPEC-461/462, SPEC-491, SPEC-531, SPEC-082.
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md),
  [ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) (angenommener Normstand).
- Pläne 061, 315, 566, 302, 312 und die tatsächlichen Auswertungs-, Prozess-, Codec- und Testträger am festen
  Ausgangsstand. AGENTS.md §§3/6, Reviewer-Skill und Baseline v7.0.0 Modul 4/5/10.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die vollständige fachliche Herkunftsübergabe aus der tatsächlich gebundenen Auswertung an den Prozesskern ist als technische Zusage offen. Die heutigen Verträge tragen keine fachlichen Pfad-/Kanten-Standmengen, und der Plan verschiebt die konkrete Schnittstelle auf einen späteren Architect-Abgleich. | SPEC-457 Eingangssatz und Nr. 1/5, SPEC-402 Nr. 7 d)/e), Reviewer-Skill „Handlung ohne Port“ | R1-Plan 566 §3 `blf-api` „read / Abgleich“; `Process.kt`, `ProcessCandidates.kt` | nein, Norminhalt; im Bau regulärer Vertrags- und Kompositionsbeleg | Fehlende normative Schnittstellenbindung |
| F-2 | HIGH | Für eine ungültige gespeicherte Ergebnisursachenform nennt SPEC-124 allein `CAUSES_MISSING ohne Wirkung`. Die konkrete per-Instanz-Fehler-/Audit-/Worker-Folge bei dauerhaft ungültiger Form bleibt offen, obwohl der vorhandene Record-Codec auch vor dem eigentlichen Schritt beim Claim und in Folgepfaden gelesen wird. | [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), SPEC-124, SPEC-401 Nr. 4 g), SPEC-402 Nr. 8, SPEC-454, SPEC-531 | R1 SPEC-124, Plan 566 §3 Fehlerausgang; `ProcessInstances`, `ProcessKernel` | nein, Norminhalt; im Bau regulärer Codec-/Worker-/Wiederanlaufbeleg | Unvollständige Fehlerfolge |
| F-3 | MEDIUM | Die neue Prüfung setzt bei konstantem Ausdruck eine tatsächlich leere Ursachenvereinigung voraus. Die gewöhnliche Auswertung liest zur bestehenden Objektgrundlage auch beim konstanten Ausdruck das auslösende Objekt; die Abgrenzung einer tatsächlichen fachlichen Bestehenslesung (`$id`) von technischen bzw. rein vorbereitenden Zugriffen bleibt im Normtext offen. | SPEC-402 Nr. 7 a)/d)/e), SPEC-462 Nr. 2 c), SPEC-457 Nr. 5 e), [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 4/5 | R1 SPEC-124 Leere; `ProcessStepEvaluation.evaluate`; Plan 566 §3 | nein, Norminhalt; im Bau regulärer Ausdrucks-/Objektlesebeleg | Unvollständig abgegrenzte Lesesemantik |
| F-4 | MEDIUM | Die Planbelege nennen Erzeugen und Wiederlesung des Resultats, jedoch nicht ausdrücklich beide tatsächlichen Ergebniserzeuger und die bewahrende Fortführung vorhandener Ursachenformen bei erneuter Festschreibung der Ergebnisliste. Im PG-Abschnitt ist außerdem die bestehende speichergebundene Memory-Kompositionsprobe neben dem PG-Träger genannt, ohne die tatsächlichen Laufbindungen zu unterscheiden. | SPEC-124, SPEC-401 Nr. 4 e)/i), SPEC-402 Nr. 7 e)/i), Reviewer-Skill „Tragende Stelle ohne Fall“ | Plan 566 §3; `ProcessKernel`, `ProcessStandwahl`, `ProcessInstances.StepResult`, `ProcessTransitions`, `ProzessHerkunftSpeicherTest` | im Bau reguläre Ergebnis-/Weg-/PG-Belege | Unvollständige reguläre Nachweiszuordnung |
| F-5 | LOW | Der ADR-Entwurf benennt im Body eine technische Teilablösung der angenommenen Entscheidung 0125. Der explizite, begrenzte Supersedes-Kopf fehlt. | AGENTS.md §3.5; v7.0.0 · `regelwerk/modul-04-adrs.md` §Hard Rule für Accepted-ADRs | ADR-Kandidat 0151 Kopf und Entscheidung | nein, Dokumentform | Fehlender Teilablösungsanker |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| R1-Basis / Patches | Alle drei SHA-256 stimmen; die feste Prüfbasis stimmt bytegleich mit den bezeichneten Commitdateien überein. `git apply --check --whitespace=error-all` der kombinierten Fassung ist erfolgreich. |
| Notwendigkeit / Darstellung | Die geltende `CauseSet`-Form verlangt nichtleere `origins`; das fehlende alte Ergebnisfeld bedeutet `unknown`. Eine ausdrücklich bekannte leere Vereinigung braucht eine unterscheidbare interne Form. Der R1-Vorschlag ist sachlich geeignet, sofern ihre tatsächliche fachliche Bindung vollständig festgelegt ist. |
| Bestehende Schutz-/Herkunftssemantik | R1 erhält die geltenden Erzeuger- und CauseSet-Grenzen, die Instanzursachen, die aktuell zu lesenden Mengen, alte unbekannte Ergebnisangaben und die unabhängigen direkten Positions-/Wert-/Versionsbelege. Der explizite bekannte Leerzustand ist allein für tatsächlich vollständig belegte leere Ergebnisursachen vorgesehen. F-1 und F-3 betreffen die vollständige konkrete Bindung. |
| Öffentliche Abfrage / Datenort | SPEC-491 gibt keine Ergebnisursachen und keine Regelergebnisse aus. Die vorgeschlagene interne Darstellungsänderung ergänzt die bestehende Ergebnisliste, führt keine zusätzliche dauerhafte Datenhaltung ein. Die öffentliche Abfrageform bleibt in der vorgesehenen Norm unverändert. F-2 betrifft den vollständigen Fehlerweg. |
| 302 / 566 / 312 | Die neue Schreibübergabe auf der unveränderten Zweigfolge ist konsistent. 566 baut auf integriertem 061/315-main; der geprüfte 302-Teil verbleibt bis zur vollständigen Lieferung auf seinem Zweig. 302 übernimmt anschließend den integrierten 566-Stand; die vollständige result-/Compiler-/Typ-/Pfadabnahme bleibt 312 zugeordnet. |
| Liefer- und Abnahmepflichten | Die bestehenden Schutz-, Audit-, Fall-, Gate- und E2E-Pflichten bleiben vollständig zugeordnet. Keine Schwellen- oder Ausnahmeänderung im Patch. Die Produktfälle und die endgültige vollständige Abnahme sind noch geschuldet. |
| Fehlendes `when` | SPEC-461 Nr. 1 setzt fehlendes `when` auf wahr. Die Korrektur des konkreten Bestandsbefunds ist bereits geltende Fachsemantik und der tatsächlichen 566-Auswertung zugeordnet. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlende normative Schnittstellenbindung · Unvollständige Fehlerfolge ·
Unvollständig abgegrenzte Lesesemantik · Unvollständige reguläre Nachweiszuordnung · Fehlender Teilablösungsanker.

## Verdikt

**Merge-blockierend:** ja. Die eng begrenzte technische Darstellungsentscheidung und die Zuordnung der drei Slices
sind tragfähig. Die konkrete Norm und der Bau-/Nachweisplan benötigen die bezeichneten Präzisierungen vor Annahme.

**Übergabe:** Architect und Planner haben die Befunde während des Reviews erhalten. Gemeinsame R2-Nachschau nach
Korrektur, anschließend tatsächliche Operatorentscheidung. Lesender Plan-/Normabgleich, keine Änderung des Repos,
keine Produkttests. Die Verifikation der tatsächlichen späteren Produktlieferung bleibt eigenständig geschuldet.
