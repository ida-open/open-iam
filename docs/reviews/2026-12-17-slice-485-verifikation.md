# Verifikation zu Slice 485 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Plan (Rolle Verifier).

**Gegenstand:** `slice-485`, Basis `3744d2605`, Prüfstand `c66e50d71` (Diff `3744d2605..c66e50d71`; der letzte
Commit ergänzt allein die Nachschau des Reviews).

**Rolle:** `.claude/agents/verifier.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan slice-485 §1 bis §6 (DoD, §3-Tabelle, Kopf „Berührte Spec-Stellen“, Risiken); `wave-015-restabdeckung` §6.
- [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) (neu) gegen
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md),
  [ADR-0114](../plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md),
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) und
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); ADR-Index.
- `SPEC-545` Anm. 12 Nr. 3 bis 6 und die Zeile in §7 der Spezifikation; `tools/repo/spec-abdeckung.sh`,
  `tools/repo/stempel.sh`, `repo.mk`, `.gitattributes`; die eingecheckte Matrix `docs/developer/spec-abdeckung.md`.
- slice-495 gegen `v7.0.0` · `templates/docs/plan/planning/slice.template.md`; slice-490, slice-491, slice-492.
- Review-Report `2026-12-17-slice-485-review.md` mit Nachschau. Keine `LH-*` berührt.
- `AGENTS.md` §3.5, §3.6, §3.8, §4 und §6.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Die DoD von slice-490, slice-491 und slice-492 misst die Zuordnung an „Klasse nach Nr. 4 der ADR“ ([ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)); ihr Kopf **Bezug** und die Bezug-Spalte der Slice-Tabelle in §4 von `wave-015-restabdeckung` nennen weiter allein [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Die Kante steht nur in §1 der drei Pläne. | `AGENTS.md` §5 Nr. 1 (Kennung der berührten Entscheidung); `v7.0.0` · `templates/docs/plan/planning/slice.template.md` Kopf **Bezug** | slice-490 · Kopf **Bezug** (ebenso slice-491, slice-492) | nein — Review; `make doc-trace` führt die Kante nicht | Bezug-Kopf nach Folge-ADR nicht nachgezogen |
| V-2 | INFO | Die Messdatei `stempel/test-blf-testing-jdk21.abdeckung` wurde im Gate-Lauf bei gleichem Stempel anders geschrieben (`f9e8d2626`) und in `376f720b2` auf den Stand der Basis zurückgenommen; netto ist der Diff unter `stempel/` leer. `stempel.sh check` ist auf dem Prüfstand grün. Ob eine Messung bei gleichem Eingang schwankt, ist offen. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), `AGENTS.md` §3.8 | `stempel/test-blf-testing-jdk21.abdeckung` | nein — erst ein zweiter Lauf mit gleichem Eingang | Schwankende Messdatei bei gleichem Stempel |

## Abgleich mit der Definition of Done

| DoD-Punkt (slice-485 §2) | Verdikt | Beleg |
|---|---|---|
| Folge-ADR `Accepted`, beantwortet die drei Fragen aus §1 mit Alternativen und Fitness Function | erfüllt | [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md): Status `Accepted`; Frage 1 und 3 in Nr. 1 und 2 (Alternativen A1 bis A5), strenger Modus Nr. 3 (B1 bis B3), Klassen Nr. 4 (C1 bis C3), F3 gewogen in Nr. 5 (D1 bis D3); Fitness Function mit `make spec-abdeckung-check` und `make spec-abdeckung-selbsttest`, Grenze benannt; fünf Re-Evaluierungs-Trigger. |
| Spezifikation zieht nach, soweit die Entscheidung sie ändert; Bau-Slice liegt als Datei vor | erfüllt | `spec/specification.md` unverändert; begründet in §3 („Abgleich vor dem Text — Spezifikation“): Jede betroffene Stelle nennte ein Target, das es vor dem Bau nicht gibt (`AGENTS.md` §4). Der Wortlaut von Anm. 12 Nr. 4 und 6 ist auf dem heutigen Stand wahr. Der Nachzug ist Liefer-Punkt 3 von slice-495; slice-495 liegt in `open/`. |
| Review mit Report; unabhängige Verifikation | erfüllt | Review-Report mit Nachschau auf `a2b296ff8`: 0 HIGH, 0 MEDIUM offen. Die Verifikation ist dieser Bericht. |
| `make gates` grün | belegt auf `a2b296ff8`; Closure | `.harness/state/gates-passed.head` nennt `a2b296ff8`; der Arbeitsbaum-Hash des Prüfstands mit der Review-Datei in der Fassung von `a2b296ff8` ist gleich `gates-passed.diffsha` (`0e387411…`). Seither änderte sich allein der Review-Report. Ein Lauf auf dem Stand, der nach `main` geht, gehört zur Closure. |
| Closure-Notiz mit Lerneintrag | Closure | §7 „Entsteht bei der Closure.“ |
| Beobachtungs-Register fortgeschrieben, §7 nennt den Beleg | teils; Closure | `erzeugte-matrix-nach-dem-merge-veraltet/state.md` zeigt auf slice-495 und Nr. 1 und 2 der ADR. Die Klassen aus dem Review (Report-Zeile „Finding-Klassen“) und V-1/V-2 trägt die Closure ein. |
| Jedes Risiko aus §6 trägt einen Ausgang | Closure | Risiko 3 ist „eingetreten“ mit Beleg; Risiken 1, 2, 4 und 5 tragen „siehe §7“, §7 ist leer. |
| Drei Paarungen von der Wellen-Closure geprüft | Closure (Welle) | Gehört zur Closure von `wave-015-restabdeckung`. |

**DoD gegen die Ausschlüsse:** Keine Zeile sagt zu, was §1 „Ausdrücklich NICHT“ ausschließt (keine Zuordnung von
Positionen, kein Bau der Prüfung) oder was §6 von `wave-015-restabdeckung` ausschließt („Kein Bau des strengen
Modus“). Die zweite Zeile verlangt den Bau-Slice als Datei, nicht den Bau.

## Laufbelege

| Lauf (Prüfstand `c66e50d71`, Arbeitsbaum des Zweigs) | Ergebnis |
|---|---|
| `bash tools/repo/spec-abdeckung.sh` (Ablagen des letzten `make test` im Arbeitsbaum) | Exit 0 in rund 5 s: „2383 Faelle mit Kennung, 488 Festlegungen ohne Nachweis, 0 Befunde“; kein Hinweis; `git status` danach leer, die Matrix ist byte-gleich. |
| Zählung in `docs/developer/spec-abdeckung.md` (gegen Basis unverändert) | *Festlegungen mit Fällen* 702 Zeilen; *Ohne Nachweis* 488 = 303 `SPEC` + 147 `LH-FA` + 38 `LH-QA`; `SPEC-297` steht dort, Überschrift „SPEC-297 — zurückgezogen“. Stichprobe des Plans: `SPEC-003`, `-058`, `-076`, `-090`, `-251`, `-322` stehen unter *Ohne Nachweis*. |
| Fallliste `build/spec-abdeckung/faelle.tsv` | 2383 eindeutige Fälle mit Kennung, gezählt mit der Formel des Werkzeugs. |
| `bash tools/repo/stempel.sh check` (Rumpf von `make stempel-check`, ohne die Satz-Vorläufe) | Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder Generator-Einheit ohne gültigen Stempel genannt. |
| E2E-Targets | nicht gefahren: Der Diff ändert allein Dokumente unter `docs/`, keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |
| `make docs-check-host` | 0 Befunde (mit diesem Bericht). |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `AGENTS.md` §3.5 — [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), 0113, 0114, 0115, 0070 | geprüft, ohne Befund: im Diff unverändert; die Teilablösung steht allein in `Supersedes:` von [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) und im Status des Index. Die zitierten Stellen bestehen wörtlich: [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 4 und Konsequenz „Kein Gate hält sie gleich“, [ADR-0113](../plan/adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Nr. 4 letzter Satz, [ADR-0114](../plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md) Nr. 4 „bleibt ein Diagnosewerkzeug außerhalb von `make gates`“. |
| [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) gegen [ADR-0114](../plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md) Nr. 3 und [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) Nr. 4/5 | geprüft, ohne Befund: Linkbefund lässt die Matrix aus (Skript „Matrixausgabe wegen Linkbefund ausgesetzt“) — Nr. 1 c) nimmt den Vergleich dann aus; der Integrationshash bindet `uname -s`/`-m` (`stempel.sh integration-hash`); der Prüfmodus lässt den Block aus, Nr. 5 von [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) bleibt unberührt. |
| [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) gegen [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | geprüft, ohne Befund: Der Treiber `merge.stempel.driver true` aus `make stempel-treiber` ist dateiunabhängig; Nr. 2 übernimmt ihn für die Matrix, und das Prüfziel fängt die behaltene Seite. |
| Aussagen über das Werkzeug | geprüft, ohne Befund: `LC_ALL=C`, Block *Integrationsnachweis je Einheit* als `##`-Abschnitt zwischen *Allein außerhalb von `make test`* und *Festlegungen eines Werkzeugs*, Exit 1 allein bei Befunden, `SPEC-545` Anm. 12 Nr. 4 „einen strengen Modus gibt es nicht“ und Nr. 6 „kein Gate hält sie gleich“. |
| `AGENTS.md` §3.6 | geprüft, ohne Befund: kein Gate gelockert; ein Prüfziel kommt hinzu. |
| Plan-vs-Diff, §3-Tabelle | geprüft, ohne Befund: ADR, Index, slice-495, Register-State und slice-490 bis slice-492 je mit Zeile; Spezifikation als „keine Änderung“. Netto ohne Zeile sind allein der Review-Report (DoD-Gegenstand) und der Plan selbst; `stempel/` ist netto unverändert (V-2). |
| Kopf „Berührte Spec-Stellen“ | geprüft, ohne Befund: `SPEC-545` ist die Stelle, die [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) schärft; der Plan begründet, warum sie in diesem Slice unverändert bleibt. |
| Folgepflichten der ADR | geprüft, ohne Befund: Bau (Prüfmodus, Target, `.gitattributes`, Selbsttest, `SPEC-545` mit Historie, §Sensors, Sensor-Datei) trägt slice-495 Liefer-Punkt 2 und 3; Nr. 6 trägt Liefer-Punkt 1; Nr. 4 tragen slice-490 bis slice-492; das Register zeigt auf slice-495. |
| slice-495 gegen die Vorlage | geprüft, ohne Befund: Kopf (Lifecycle, Welle „ohne Welle“ mit Grund, Bezug, Berührte Spec-Stellen, Verantwortlich `—`, Autor/Datum), §1 bis §8 in Reihenfolge und Titel der Vorlage, Regel-Absätze erhalten, Template-Hinweis entfernt; ≤ 3 Liefer-Punkte; genannte Dateien bestehen. |
| Commit-Nachrichten | geprüft, ohne Befund: je `slice-485` und ADR-Kennung, keine `SPEC-*`/`ARC-*`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Bezug-Kopf nach Folge-ADR nicht nachgezogen · Schwankende Messdatei bei gleichem
Stempel

## Verdikt

**Merge-blockierend:** nein. Die Liefer-Punkte der DoD sind erfüllt, die Aussagen der ADR halten am Code und an der
Matrix. V-1 und V-2 blockieren nicht. Offen für die Closure: `make gates` auf dem Endstand, §7 mit Lerneintrag, Ausgang
der Risiken 1, 2, 4 und 5, Register mit den Klassen aus Review und Verifikation.

**Übergabe:** Findings gehen an den Implementer (Rückkante
Review → Plan bei Plan-Defekt); die **Finding-Klassen** gehen zusätzlich
in die Slice-Closure §7 und von dort in den Zähler. Dieser Report selbst
ist ein **Lauf-Beleg** (Audit: dieser Diff, dieses Modell,
dieses Verdikt) — er wird über Läufe hinweg nicht wieder gelesen, und
muss es nicht.
