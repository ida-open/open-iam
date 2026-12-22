# Verifikation slice-559 — DoD-Vorabgleich nach Freigabe R2

**Verifikationsart:** Unabhängiger DoD- und Entscheidungs-Konformitätsabgleich des Spec-Slice.

**Prüfstand:** `0742400285e77fdbe30a41c1995b98c0fabf9540` im Worktree `open-iam-559`.
Basis `2f0691ed5`, geprüfter Entwurf R2 `ec92bcbf2`. Der Arbeitsbaum war zu Beginn des Abgleichs sauber.

**Datum:** 2026-12-22 · **Rolle:** Verifier · **Modell:** Codex.

**Eingang:** Slice 559 §§1–7, Slice 541 §§1–4, freigegebene Festlegungen und Satztabelle,
[ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
SPEC-674/675/677/678/681/682, ARC-222/223, SPEC-542 Anm. 10 Nr. 6/7, AGENTS.md,
`.claude/agents/verifier.md` und v7.0.0 · `regelwerk/modul-11-verification.md`.
[Gemeinsamer R1-Bericht](2026-12-22-slice-559-adr-0154-spec-r1-review.md),
[gezielte Nachschau R2](2026-12-22-slice-559-adr-0154-spec-nachschau-r2.md).
Die Operatorentscheidung hat ADR und Spezifikation R2 am 2026-12-22 angenommen und den geprüften Folgeplan 573
mit anschließendem Start nach 559 freigegeben. Die Verifikation las feste Commit-Dateien, die Diffs, die
originalen Reviewartefakte und den tatsächlichen Doku-Prüflog. Keine Änderungen oder schweren Läufe.

## Lieferpunkte und Entscheidungs-Konformität

| DoD | Unabhängig festgestellter Artefaktbeleg | Ausgang |
|---|---|---|
| ADR | [ADR-0154](../plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) ist Accepted, ergänzt [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ohne Supersedes. Ihre Tabelle vergleicht drei Alternativen, Schärft-Feld bindet alle betroffenen Normstellen, Fitness Function nennt die späteren Vertragsfälle und Signaturprüfung. Index, Annahmegeschichte und Review-Verweis liegen vor. | erfüllt |
| Spezifikation und Sicht | Die 11 Festlegungen liegen in SPEC-674 Nr. 3/4, SPEC-675 Nr. 3/5, SPEC-677 Nr. 2/3/5, SPEC-678 Nr. 1/2, SPEC-681 und SPEC-682. Die Verfeinerung und Anforderungsmatrix führen die neue Nachweisbindung; PRV-CT-01–39 sowie PTC-CT-01–07 sind erhalten bzw. vollständig ergänzt. ARC-222/223, Sequenz und Vertrauensgrenze sind nachgezogen. Die Annahme ergänzt eine Historienzeile ohne ADR-/Slice-Kennung. | erfüllt |
| Bau-Zellen in 541 | §3 nennt die regulären Erwartungen und je die rot zu erkennende Abweichung zu PRV-CT-28–39 und PTC-CT-06/07. Die Zellen tragen insbesondere die beiden in R1 vermissten zeitlich gebundenen Nachweise und die korrigierten Sperr-/Freigaberegeln. Die Signatur-, Persistenz- und Betreiberanleitungsaufgaben und die bisherigen drei Lieferpunkte sind erhalten. | erfüllt |

Die Normstellen des festen Stands wurden gegen die 11 Festlegungen gelesen. Die neuen Aussagen binden Identität und
Version an die freigegebene Zielbindung, erhalten die referenzierte Bindung bei erneuter Freigabe, tragen den
Nachweiskontext unbekannter Ausgänge und ordnen die technische Prüfung je Schreibaufruf. Die IAM-Betreiberbindung,
Restore-Grenzen, vorhandenen IAM-Portsignaturen sowie die akzeptierten Negativgrenzen bleiben erhalten. Die
Abgrenzung zur technischen Situationsklassifikation ist in ADR und Plan ausdrücklich verankert. Die 29 Kriterien
von [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) gehören nach
der gesonderten Freigabe zu 573 und der späteren Bauabnahme in 541.

`git diff ec92bcbf2 074240028` zeigt ausschließlich ADR-Status/Geschichte, Indexstatus, Planstatus/Reviewverweis,
die beiden Reviewberichte und eine Spec-Historienzeile. Architektursicht und übriger Normtext sind bytegleich mit
der geprüften Fassung R2. `git diff --check` auf diesem Annahmediff ergab Exit 0. Die eingefügten Reviewberichte
stimmen bytegleich mit den ursprünglichen Berichten in `/tmp` überein; ihre SHA-256-Werte lauten
`642a91d3fbe70939cbf50dfb6fe0b7bb5e0c47f769bea680bd083d65c8e67e48` (R1) und
`7e9383eb5563bdce84601905e3c6a366fea669db529360388888fcabe1af2e32` (R2).
Der unabhängige R2-Bericht schließt alle vier R1-Befunde, ohne neue Befunde auszuweisen.

## Abnahme- und Closure-Pflichten

| DoD | Artefakt bzw. noch fälliger Beleg | Ausgang am Prüfstand |
|---|---|---|
| Satztabelle vor erster Änderung | §3 enthält die Satztabelle mit Herkunft und Ausgang der einzelnen Sätze. Die Ursprungsfassung `/tmp/slice-559-r1/satztabelle.md` trägt 07:09:59, die Datei zur Textfortschreibung `schreiben.py` 07:11:54. Zwischen Basis des Vorab-Artefakts `3a66920be` und der Entwurfsbasis `2f0691ed5` haben sich Spec und Sicht nicht geändert. Die Satztabelle ist in Plan und Entwurf mitgeführt. | erfüllt |
| Spec-Review | R1 und genau eine Nachschau R2 liegen unter `docs/reviews/`. Die vier R1-Befunde sind im R2-Bericht geschlossen; Annahme nach Betreiberfreigabe. | erfüllt |
| Kein E2E-Auslöser | Die unten aufgeführten acht Dateien des Gesamtdiffs liegen ausschließlich unter `docs/` und `spec/`. Der geschlossene Auslöserkatalog SPEC-542 Anm. 10 Nr. 7 ist gelesen; kein dort benannter Pfad geändert. | erfüllt; §7 muss dies dokumentieren |
| `make stempel-check` | `/tmp/559-accepted-stempel-spec-abdeckung.log` zeigt den gestarteten Lauf mit automatisch angestoßener Testvorbereitung. Ein abgeschlossener Ergebnisnachweis lag bei diesem Abgleich noch nicht vor. | offen, Abschlussbeleg einsehen |
| `make gates` | Noch kein vollständiger Gate-Beleg auf dem akzeptierten Stand. | offen |
| Closure-Notiz, Steering-Loop-Lerneintrag | §7 enthält noch den Ausgangssatz zur späteren Notiz. | offen |
| Beobachtungs-Register | Die aus R1 belegten Finding-Klassen sind bei der Closure tatsächlich zuzuordnen. §7 muss Belege oder begründeten Ausgang ohne weitere Beobachtung nennen. | offen |
| Risiken §6 | Vier explizite Ausgänge sind vorhanden. Für bereichsübergreifende Prüfung, externe Rückmeldung und Bau-Zuschnitt sind die abschließenden Ausgänge in §6 noch zu dokumentieren. | offen |
| Paarungen bei Wellen-Closure | Die Pflicht ist im Plan enthalten; die spätere Wellen-Closure bleibt fällig. | später gebunden |

Der tatsächliche Dokumentenprüflog `/tmp/559-accepted-docs.log` meldet 3398 geprüfte Dateien und 0 Befunde.
Der Slice liefert Festlegungen und deren bindende Bau-/Prüfplanung. Die sicherheits- und korrektheitskritischen
Wirkungsbelege der künftigen Bibliothek bleiben deshalb nach §1 ausdrücklich dem Bau-Slice 541 zugeordnet.
Die neuen `PRV-CT`/`PTC-CT` wurden hier folgerichtig weder als gelaufen noch als bestanden gewertet.
Die produktive Situationsklassifikation bleibt eigener Gegenstand der genehmigten Folgeplanung.

## Plan-vs-Artefakt-Diff und E2E-Auslöser

`git diff --name-only 2f0691ed5 074240028` enthält:

- `docs/plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md`
- `docs/plan/adr/README.md`
- `docs/plan/planning/in-progress/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md`
- `docs/plan/planning/open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md`
- `docs/reviews/2026-12-22-slice-559-adr-0154-spec-nachschau-r2.md`
- `docs/reviews/2026-12-22-slice-559-adr-0154-spec-r1-review.md`
- `spec/architecture.md`
- `spec/specification.md`

Alle Dateien entsprechen den §3-Änderungsgegenständen oder der ausdrücklichen Reviewpflicht (§2).
Keiner der E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7 wurde geändert. Keine Produkt-, Testquell- oder
Signatur-/Gateänderung. Bei den späteren Closure-Artefakten ist die Pfadprüfung fortzuschreiben.

## Verdikt

Alle drei fachlichen Lieferpunkte sind belegt. Keine neue fachliche DoD-Verletzung gefunden.
Die endgültige Closure ist von den tatsächlich beobachteten Gate-/Integrations-/Generatorstempelbelegen und
vollständigen Closure-Artefakten abhängig. Nach Vorliegen derselben folgt die gezielte Endbestätigung.
