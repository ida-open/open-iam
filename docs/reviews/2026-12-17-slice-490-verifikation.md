# Verifikation zu Slice 490 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Plan (Rolle Verifier).

**Gegenstand:** `slice-490`, Basis `deb62e3fa`, Prüfstand `77579e6d7` (Diff `deb62e3fa..77579e6d7`, Zweig
`slice-490`).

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

- Plan slice-490 §1 bis §8 (DoD, Datei-Tabelle und Zuordnungstabelle in §3, Mengenvergleich in §7).
- [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 (sechs Klassen, Trägerform);
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- Die eingecheckte Matrix `docs/developer/spec-abdeckung.md` (Block „Ohne Nachweis“), `spec/lastenheft.md`,
  `spec/specification.md` (`SPEC-040`, `SPEC-114`, `SPEC-204`), `harness/README.md` §Sensors, Roadmap
  „Nächste Wellen“.
- Die elf angepassten Träger (slice-075, slice-279, slice-280, slice-290, slice-303, slice-315, slice-317, slice-325,
  slice-458, slice-461, slice-462) und die fünfzehn neuen (slice-500 bis slice-514).
- `AGENTS.md` §3.3, §4 und §6.

**Selbst gefahrene Sensoren:**

- Prüfskript `verify490.py` im Scratchpad des Laufs (nicht eingecheckt): erzeugt die Positionsliste nach dem
  Messbefehl aus §3 selbst aus der Matrix, vergleicht sie mit der ersten Spalte der Tabelle in beide Richtungen,
  sucht Dubletten, prüft Klasse und Trägerform je Zeile, die Annahme jeder Position in Bezug bzw. Berührten
  Spec-Stellen und DoD aller 26 Träger-Slices, `Welle:` der neuen Slices gegen „Nächste Wellen“ und die Umkehrung
  (ein neuer Slice nennt in Bezug keine Position eines anderen Trägers). Ergebnis: 185 Positionen (147 `LH-FA`,
  38 `LH-QA`), 185 Zeilen, Differenz in beide Richtungen leer, keine Dublette; Test 33, Produkt 142, Gate 7,
  Verfahren 3; 0 Befunde.
- Gegenprobe des Skripts an einer Kopie mit sechs Mutationen (Zeile gelöscht, Klasse verfälscht, Kriterium aus Bezug
  entfernt, DoD-Zeile entfernt, Welle verfälscht): jede Mutation ergab ihren Befund.
- `git diff --stat deb62e3fa..HEAD`: 27 Dateien, alle unter `docs/plan/planning/`; Lastenheft, Spezifikation, Matrix
  und Roadmap ohne Änderung.
- `make stempel-check` ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“; keine Integrations- oder
  Generator-Einheit ohne gültigen Stempel genannt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) steht ganz in der Klasse Verfahren (`SPEC-204`). Die Hälfte zu Fehlercode und Hinweis schreibt `SPEC-204` Nr. 2 aber einem Gate `make usability-check` zu, das es nicht gibt. Kein Slice, auch nicht slice-513, nimmt es an. Der Grund „Fehlercodes mit Hinweis prüfen Fälle der Kriterien“ nennt keinen Fall. | [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4 d), e); Plan §6 (Risiko) | slice-490 §3 · „Die Quickstart-Läufe unabhängiger Entwickler sind eine Abnahme nach `SPEC-204`; Fehlercodes mit Hinweis prüfen Fälle der Kriterien.“ | ja — `make help` führt kein `usability-check`; `grep -l SPEC-204 docs/plan/planning/open/` trifft keinen Träger | Bleibende Klasse für eine Position mit ungebautem Teil |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Liefer-Punkt 1: Mengenvergleich Matrix ↔ Tabelle, beide Richtungen, Dubletten | geprüft (Skript, alle 185), ohne Befund |
| Liefer-Punkt 1: Klasse je Zeile aus den sechs nach [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4, Grund nicht leer | geprüft (Skript), ohne Befund |
| Liefer-Punkt 1: Trägerform (Slice-Link in `open/` existiert; Gate als `make`-Target mit Sensors-Link; Verfahren als `SPEC-*`-Link auf eine bestehende Überschrift) | geprüft (Skript), ohne Befund |
| Liefer-Punkt 2: Annahme in Bezug oder Berührten Spec-Stellen und in der DoD, alle 26 Träger, je Kennung und Kriterium | geprüft (Skript, keine Stichprobe), ohne Befund; die neuen Slices nehmen in der DoD „jede Position aus **Bezug**“ an |
| Liefer-Punkt 2: `Welle:` der fünfzehn neuen Slices | geprüft, ohne Befund — `wave-005-iam`, `wave-006-adapter`, `wave-007-kompositionen`, `wave-008-release`, `wave-014-nachtraege-am-kern` stehen unter „Nächste Wellen“ |
| Liefer-Punkt 2: Targets der Klasse Gate | geprüft, ohne Befund — `make architecture-check`, `make contract-test`, `make solid-check` stehen in der Gate-Tabelle von §Sensors |
| Liefer-Punkt 2: Verfahren `SPEC-114` ([LH-FA-13](../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) Happy, Boundary) | geprüft, ohne Befund — Nr. 1 bis 3 schreiben Änderungsantrag, STRIDE-Bewertung und Abbildung auf Tests vor; der Security Impact Record (`SPEC-040`) trägt `modelUpdateRequired`, `rationale` und `reviewer` |
| Liefer-Punkt 2: Verfahren `SPEC-204` ([LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)) | Quickstart-Teil (Nr. 1) schreibt die Handlung vor; Fehlerkatalog-Teil siehe F-1 |
| Liefer-Punkt 3: keine Spec-Lücke | Stichprobe [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [LH-FA-13](../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling), [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), [LH-QA-09](../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur), [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) und der Messmethoden der `LH-QA`; jedes Kriterium ist als prüfbarer Satz geschrieben, ohne Befund |
| Grund der Klasse Test: genannte Testklassen | geprüft (30 Namen), alle im Repo vorhanden |
| Plan gegen Diff: Datei-Tabelle §3 | 1 Plan + 11 bestehende + 15 neue = 27 Dateien, deckungsgleich mit dem Diff; Roadmap-Zeile „entfällt“ eingehalten |
| Ausschlüsse §1 | Lastenheft, Spezifikation, Matrix unverändert; kein Code, keine neue Welle; keine `SPEC`-Position in der Tabelle |
| Neue Slices aus der Vorlage | acht Abschnitte je Datei; `<Ziel>` in slice-503 ist ein Namensmuster je Ziel, kein Platzhalter |
| DoD-Zeilen gegen „Ausdrücklich NICHT“ und Grenzen der Vorgänger | ohne Befund — keine DoD-Zeile sagt Code oder eine Spec-Änderung zu |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Bleibende Klasse für eine Position mit ungebautem Teil

## Verdikt je DoD-Punkt

| DoD-Punkt | Verdikt |
|---|---|
| Liefer-Punkt 1 (Tabelle, Mengenvergleich, §7) | erfüllt; Mengenvergleich selbst nachgemessen. Die Klasse von [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) ist falsch (F-1) |
| Liefer-Punkt 2 (Annahme durch die Träger, Welle, Gate, Verfahren) | erfüllt bis auf F-1 — der ungebaute Teil von [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) hat keinen Träger |
| Liefer-Punkt 3 (Spec-Lücke) | erfüllt (Stichprobe) |
| `make stempel-check` ohne ungültigen Integrationsstempel | auf dem Prüfstand bestätigt; an der Closure erneut |
| E2E nach `SPEC-542` Anm. 10 Nr. 7 | entfällt — der Diff ändert allein Planungsdokumente, keinen Auslöser |
| `make gates` grün | Closure |
| Review-Report | Closure (Reviewer-Lauf parallel) |
| Closure-Notiz, Register, Risiko-Ausgang, drei Paarungen | Closure |

## Verdikt

**Merge-blockierend:** ja — F-1 ist eine falsche Zuordnung nach
[ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4: Verfahren ist eine bleibende
Klasse, und der Teil der Position, den ein noch ungebautes Gate halten soll, hätte so keinen Träger.

**Übergabe:** an den Planner. Plan-vs-Code-Diff: keine Abweichung außer F-1; die Datei-Tabelle deckt den Diff, die
Ausschlüsse halten.
