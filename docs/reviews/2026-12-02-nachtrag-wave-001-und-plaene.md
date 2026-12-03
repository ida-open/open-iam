# Review-Report: Nachtrag wave-001, Register slice-003, Roadmap wave-007 und sechs offene Pläne — 2026-12-02

**Review-Art:** Plan/Konventionen — gegen Plan, Entscheidungen und Hard Rules gelesen, nicht gegen die DoD.

**Gegenstand:** `c28ee42` (Nachtrag wave-001), `94578ea` (Register slice-003), `ec027e5` (Roadmap wave-007),
`a702f6d` (slice-009, slice-018, slice-051, slice-060, slice-065, slice-069), auf `origin/main` (`c0775c8`).

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** Reviewer hat nichts davon geschrieben. Der Auftraggeber (w3) hat in wave-001 `slice-004` und `slice-047`
gebaut und die Closure gegengelesen; Aussagen zu ihnen und zu `CO-001` kommen in den vier Commits nicht vor, ein Befund
dazu entfällt. Die Archiv-Pläne `slice-001` und `slice-036` habe ich aus `archive.zip` in eine Wegwerfablage entpackt.

**Eingangs-Kontext:** die vier Diffs; die Verifikationsberichte zu `slice-001`, `slice-003`, `slice-031`; die Liste
vom 2026-12-02 (entfernt; Stand in `docs/reviews/2026-12-03-nacharbeit-inventur.md`; Z-01, Z-07, Z-08, Z-14,
Z-27, Z-43, Z-47, Z-50, Z-51, P1, P2); die
Results-Notiz von wave-001; Messbericht `docs/plan/adr/belege/0023/messbericht-slice-036.md`;
[ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md);
`spec/specification.md` an den genannten Stellen; `AGENTS.md`.

---

## Ergebnis

Kein HIGH, 2 MEDIUM, 3 LOW, 2 INFO. Messwerte, Zählungen und Registereinträge stimmen. Die beiden MEDIUM betreffen die
Form eines Ausgangs (Risiko 1) und eine falsch zugeordnete Quelle (Nr. 3 b) der ADR zu
den Tests mit Testumgebung).

## Nachgerechnet

| Aussage | Befund |
|---|---|
| p95 14,3 ms gegen 500 ms | Messbericht §5, Zeile „Nachmessung, rechterelevant, Ändern“: p95 14,30, Ziel unter 500; §7: „Abstand Faktor 35“ (500 / 14,3 = 35,0). Hauptlauf 13,45 ms. Stimmt. |
| 39 Minuten (Risiko 4) | `slice-036` §7 Risiko 1: „in 39 Minuten (Messbericht §3)“; Messbericht §1 und §7: 39 Minuten. §6 von `slice-036` führt das Risiko als „entfallen“. Stimmt. |
| Risiko 3 weiter offen | `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` liegt vor (`observation.md`, `state.md` „offen“, `evidence/slice-001.md`, `evidence/slice-036.md`); `POL-E2E-035` steht einmal in `spec/specification.md`. Stimmt. |
| Risiken 2 und 5 „tragen“ | Risiko 2 entfallen (`min(2, 1 / f)`), Risiko 5 → `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` (Stand „offen“, Beleg `slice-001.md`). Stimmt. |
| `make gates` auf `18eff96` | Results-Notiz Zeile „`make gates` gleichzeitig auf zwei frischen Klonen von `18eff96`: Exit 0 in 45,6 s und 64,1 s“; `7c5d6cb` (letzter inhaltlicher Commit von `slice-001`) ist Vorfahr von `18eff96`. Stimmt. |
| Register slice-003 | `evidence/slice-003.md` liegt in allen drei Klassen. Zählung über die Dateien: `tragende-stelle-ohne-fall` 9, `plan-tabelle-neben-dem-code` 5, `werkzeug-eines-skripts-ohne-inventar` 3 (`slice-003`, `slice-004`, `slice-043`). Die Funde decken F-2 (MEDIUM), F-4 und F-5 (LOW) des Reviews von `slice-003`. |
| Sechs Pläne | Je Plan der von der Liste zugewiesene Befund im Ziel und, außer `slice-018`, in der DoD; Zählung der Liefer-Punkte: `slice-009` 3, `slice-018` 3, `slice-051` 3, `slice-060` 3, `slice-065` 3, `slice-069` 2. `slice-009` führt weiter `Verantwortlich: —`. Kein Plan in `in-progress/` und kein Code berührt; `ec027e5` ändert dort allein die Roadmap, die der Auftrag nennt. |

## Findings

| Kategorie | Quelle | Pfad · Anker | Befund | verifizierbar | Klasse |
|---|---|---|---|---|---|
| MEDIUM | `modul-05-planning-harness.md` §Offene Risiken (genau ein Ausgang je Risiko) | `docs/plan/planning/done/wave-001-geruest-und-gates-results.md` · „entfallen für den Zielwert der Mutation“ | Risiko 1 aus `slice-001` („Serialisierung je Mandant drückt den Durchsatz … unter den Zielwert“) trägt „entfallen“, schränkt das aber auf die Latenz nach [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) ein und lässt die Quote nach [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) bei rechterelevanten Werten (in `slice-001` gemessen: 1,23 gegen 1,6) bei `slice-049`. Das sind zwei Ausgänge für ein Risiko; der gemessene Teil, den `slice-001` als „eingetreten“ führte, hat im Nachtrag keinen Ausgang mit Wort, nur den Verweis auf den offenen Slice. Ein Leser der Tabelle liest „entfallen“ und nimmt die Serialisierung als unkritisch. | nein | Ausgang schließt eine engere Frage als das Risiko |
| MEDIUM | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 | `docs/plan/planning/done/wave-001-geruest-und-gates-results.md` · „Für Closures ab jetzt verlangt es“ | Nr. 3 b) verlangt den Pflichtlauf der Durchstich-Targets an der Welle-Closure, nicht `make gates` mit Commit; die Notiz schreibt der ADR die Pflicht zu, den Gate-Lauf an der Closure zu belegen, und nennt „den Pflichtlauf der Welle“ als Beleg für `make gates`, obwohl die Results-Notiz „Pflichtlauf“ für die drei Durchstich-Targets führt und `make gates` in einem eigenen Punkt. Der Beleg selbst (Exit 0 auf `18eff96`) stimmt; die Quelle der Pflicht ist `.claude/commands/implement-slice.md` Schritt 16 und 18. | ja | Pflicht an falscher Quelle verankert |
| LOW | Maintainability (Plan trägt, was er berührt) | `docs/plan/planning/in-progress/slice-018-bedrohungsmodell-zustellung-ports.md` · „Berührte Spec-Stellen“ | Der Befund M-16 nennt `SPEC-222` Nr. 2 e); die Liste der berührten Spec-Stellen führt `SPEC-222` nicht. Dieselbe Lücke nannte Z-14 für `slice-009` (`SPEC-356`), dort ist sie geschlossen. | ja (d-check kennt die Stelle nicht) | Befund-Spec-Stelle fehlt im Kopf des Plans |
| LOW | Maintainability (Plan-Tabelle gegen DoD) | `docs/plan/planning/in-progress/slice-051-provisionierung-schreibt-ihr-audit.md` · „eigener, reviewter Commit an `spec/`“ | Der neue DoD-Punkt verlangt einen Commit an `spec/`; die Datei-Tabelle in §3 führt `spec/specification.md` nicht (`slice-069` hat die Zeile bei gleicher Lage ergänzt). Die Grenze „Umsetzung bei `wave-005-iam`“ steht allein im DoD-Punkt, nicht unter „Ausdrücklich NICHT“ mit Begründung. | ja | Plan-Tabelle neben dem Plan |
| LOW | `modul-05-planning-harness.md` §Zustandsfelder | `docs/plan/planning/done/wave-001-geruest-und-gates-results.md` · „Der Bestand von 1.000.000 Objekten lud über die Ports in einem Lauf in 39 Minuten“ | `slice-036` §7 schränkt die 39 Minuten auf den ersten Stand ein (der abgelegte Stand ist nur mit 20.000 Objekten geladen); der Nachtrag nennt die Einschränkung nicht, verweist aber auf `slice-036` §6 und §7. Kein falscher Wert, eine verkürzte Aussage. | nein | Einschränkung der Quelle fällt in der Zusammenfassung ab |
| INFO | `grundlagen-harness-dateien.md` (Roadmap-Form) | `docs/plan/planning/in-progress/roadmap.md` · „Closure-Kriterium: `blf-micronaut` trägt eine Klasse und einen Test“ | Das Kriterium steht in der Spalte „Wichtigste Slices“; die Roadmap führt keine Spalte für Closure-Kriterien. Es passt zur Zeile (`blf-micronaut` ist Inhalt von `wave-007-kompositionen`, [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) Nr. 2 setzt Java 25 für das Artefakt, SPEC-107 und SPEC-110 führen es als Artefakt) und trägt `slice-003` L-1; die Welle-Closure muss die Stelle lesen. | nein | Kriterium in Inhaltsspalte |
| INFO | Maintainability | `docs/plan/planning/done/slice-069-feldmenge-der-gate-berichte.md` · „SPEC-498 Nr. 5 und SPEC-090 verlangen“ | `commit` und `artifactDigest` verlangt `SPEC-090`; `SPEC-498` Nr. 5 verlangt `approvalAnchorDigest`, `approvalMode`, `approvals[]`. Der Satz schreibt beiden die ganze Liste zu. Die Feldlage von `SPEC-074` und `SPEC-079` stimmt mit dem Text überein. | ja | gemeinsame Zuschreibung zweier Quellen |

## Form

- Verfallsvermerk: der Nachtrag nennt den Bericht und sagt „der Verweis verfällt mit dem Bericht“. Ohne Befund.
- Verweise abwärts: die Results-Notiz, die Roadmap und die Pläne verweisen auf Lastenheft, ADRs, Slices derselben Ebene;
  kein Spec-Dokument ist berührt. Ohne Befund.
- Zeilenlänge: `make docs-check` grün (0 Befunde, 536 Dateien); über 120 Zeichen liegen nur Tabellenzeilen.
- Kennungen als Links: im Nachtrag alle verlinkt; der Verweis auf den Bericht steht in Inline-Code, passend zum
  Verfall.

## Geprüft, ohne Befund

- `docs/plan/planning/observations/BEO-ALL/` (drei Klassen, `zugesagte-versionsbreite-ungebaut`, Klassen der
  Risiken 3 und 5): Dateien, Zählung, Stand.
- `docs/plan/planning/open/` (`slice-009`, `slice-060`, `slice-065`, `slice-069`): Befund in Ziel und DoD, Liefer-Punkte
  höchstens drei, Bezug passend zur Spec-Stelle.
- `docs/plan/planning/in-progress/`: allein `roadmap.md`, wie beauftragt.
- `spec/`: nicht berührt.
- Hard Rules: keine Suppression, kein `git mv` in den vier Commits, Nachtrag statt Überschreibung der archivierten
  Slices, keine ADR geändert.
