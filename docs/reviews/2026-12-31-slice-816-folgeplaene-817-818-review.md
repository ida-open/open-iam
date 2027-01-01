# Review-Report für die Folgepläne von slice-816 am 2026-12-31

**Review-Art:** Plan · **Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** OpenAI GPT-6 Codex

**Gegenstand:** Erste Entwürfe von slice-817 (SHA-256 beginnt mit `27d55962c1e7`)
und slice-818 (`79189eb27d5f`). Abgleich gegen die Archivkopie des Baums
`2216c2f56ad0d0158370dea7df75bcbd247e5c4d` auf Basis von `761c08470` auf main.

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

**Eingang:** AGENTS.md §§3–6, Modul 10,
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises), ARC-037,
ARC-040, [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md), slice-816 §§1–4, Reviews zu 808, 809
und 816,
die Vorprüfung zur Closure von slice-816, die Befundlisten und die Matrix des ersten Vergleichs.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Probe entfernt eine ganze Methode. Verliert die Zuordnung nur A[2] bei erhaltener A[1] und gleichlautender B[2], kann A trotz fehlenden Einzelergebnisses PASS erhalten und die genannten Proben bestehen. | SPEC-089, §2 „Fehlende oder uneindeutige Nachweise“ | slice-817 · „mit fehlender Methode und mit mehrdeutigem Ergebnis“ | nein, Planprüfung | Wächter-Rand |
| F-2 | MEDIUM | Ein Diff allein an den Berichtsskripten löst keine E2E aus. §3 fordert den echten Abgleich dennoch für jeden Weg, während der Bericht frühere Laufnachweise mit anderem Commit abweist und damit auch der Eingang für slice-818 §4 fehlen kann. | SPEC-542 Anm. 10 Nr. 6 b) und 7, SPEC-513 Anm. 6 Nr. 3 | slice-817 · „am sauberen Stand nach `make spec-abdeckung` und den zugehörigen E2E-Läufen“ | nein, Planprüfung | Prüfbeleg ohne Lauf |
| F-3 | LOW | §2 nennt SPEC-054 und SPEC-542 Anm. 10 Nr. 6 a). Beide fehlen im Kopf. | `.claude/commands/implement-slice.md` Schritt 18, seit slice-093 | slice-818 · „Berührte Spec-Stellen“ | nein | DoD-Verweise fehlen im Plankopf |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Erster Vergleich und `docs/plan/adr/belege/0241/` | geprüft, ohne Befund. Beide Listen sind bytegleich. Prüfsumme, 63 Matrixzeilen, 43 fehlende Szenarionachweise, 361 Meldungen aus 80 Klassen und sechs Methoden mit 15 Instanzen stimmen. |
| `docs/plan/planning/` | geprüft, ohne Befund bei Lifecycle, Pfaden, Register und Zuschnitt. 606 trägt die Laufliste, 512 und 513 Parität und Release, 710 und 766 Teilfälle. Für die Methodenzuordnung und die lückenlose Einzelzuweisung ist kein bestehender Auftrag ersichtlich. |
| `spec/`, `docs/plan/adr/`, `docs/reviews/` | geprüft, ohne Befund zur Abgrenzung. Keine neue fachliche Vorgabe, Freigabe oder Änderung des Berichtvertrags. |
| `harness/sensors/`, `tools/repo/`, `referenzanwendung/` | geprüft, ohne Befund zur Beschreibung der Namensgrenze und der aktuellen Pfade. |

## Summary

HIGH 0 · MEDIUM 2 · LOW 1 · INFO 0

**Finding-Klassen dieses Laufs:** Wächter-Rand · Prüfbeleg ohne Lauf · DoD-Verweise fehlen im Plankopf

## Verdikt

**Merge-blockierend:** ja, F-1 und F-2 am Entwurf von slice-817. F-3 an slice-818 ist formal.
Übergabe an den Planner. Keine Entscheidung zur Closure von slice-816, keine Verifikation oder Ausführung.
