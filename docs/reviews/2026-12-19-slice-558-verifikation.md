# Verifikation für Slice 558 vom 2026-12-19

**Review-Art:** Verifikation, gegen DoD, Plan und Entscheidungen (`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `55e574748` auf Zweig `slice-558` (Diff `git diff main...HEAD`, Basis `git merge-base main HEAD`).
Der Slice schreibt keinen Code; geprüft sind Lastenheft, Spezifikation, Sicht, ADRs, Pläne, Register, Reviews und
die beiden Regelträger.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-19.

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

**Eingangs-Kontext:**

- slice-558 §1 bis §8 am Stand `55e574748`: „Ausdrücklich NICHT“ mit Planänderung, DoD, Fragentabelle F01 bis F77,
  Festlegungstabellen, sechs Satztabellen, Mengentabelle, §6, Entwurf der Closure-Notiz in §7.
- Die angenommenen ADRs des Slice:
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md); im
  Slice abgelöst [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) und
  [ADR-0126](../plan/adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md). Die ADRs mit
  kleinerer Nummer liegen schon auf `main`; der Diff ändert sie nicht.
- Lastenheft 0.110.0 (`cd577baff`):
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m), Kriterien, Glossar,
  Historie.
- Die Reports `2026-12-18-slice-558-*` und `2026-12-19-slice-558-*` unter `docs/reviews/`.
- `AGENTS.md` §3.4, §3.5, §3.7, §5, §6; `harness/conventions.md` MR-005, MR-006.

---

## Laufbelege

| Lauf | Ort | Exit | Ergebnis |
|---|---|---|---|
| `make gates` | nicht erneut gefahren (Auftrag) | — | Nachweis `.harness/state/gates-passed.head` nennt `55e574748`; `tools/harness/working-tree-hash.sh` stimmt mit `gates-passed.diffsha` überein, der Lauf deckt also diesen Stand |
| `make stempel-check` (`systemd-run`, 3G) | Worktree | 0 | „Selbstprobe und Stempel gueltig“; 47 von 49 Einheiten übernommen; keine Integrations- oder Generator-Einheit ohne gültigen Stempel; Arbeitsbaum danach sauber |
| Abschnittszuordnung des Spec-Diffs | `git diff -U0 main...HEAD -- spec/`, je geänderte Zeile die Überschrift `SPEC-*`, `LH-*` oder `ARC-*` darüber | — | 95 Abschnitte der Spezifikation; im Lastenheft Kopf, die vier Punkte aus dem Eingangs-Kontext, Kriterien, Glossar, Historie; in der Sicht Kopf, `ARC-002`, `ARC-004`, `ARC-086`, `ARC-088`, Pflichtverträge, Vertragstabelle, Abschnitt `ARC-008`; Grundlage von V-3 bis V-5 |
| Decken-Regel | alle 1815 hinzugefügten Zeilen von `spec/` gegen `ADR`, `slice-`, `wave-`, „Welle“, „Slice“, Commit-Hashes, `docs/plan`, `MR-` | — | kein Treffer; „Commit“ steht allein als Commit der Datenhaltung |
| Herkunft des Lastenheft-Wortlauts | `cmp` der geänderten Zeilen von `cd577baff` gegen den reviewten Patch (Fassung 2026-12-19 09:31, Scratchpad des Auftraggebers) | 0 | 106 Zeilen, identisch |
| Hashes der Reports | jeder neunstellige Hash in `2026-12-19-slice-558-*` gegen `git cat-file` und `git merge-base --is-ancestor … HEAD` | — | 51 Nennungen in 11 Reports, alle vorhanden und Vorfahren von `55e574748` |

E2E-Targets sind nach `SPEC-542` Anm. 10 Nr. 1 nicht gefahren. Der Diff ändert keinen Auslöser nach Nr. 7 dort:
Er berührt allein `spec/`, `docs/`, `.harness/skills/` und `.claude/agents/`.

## Abgleich je DoD-Punkt

Die Kästchen setzt die Verifikation nicht.

| DoD-Punkt | Beleg | Ergebnis |
|---|---|---|
| Liefer-Punkt Prozesskern | F01 bis F30, F76, F01b, F01c festgelegt oder erledigt; slice-061, slice-290, slice-434, slice-528, slice-530, slice-446 im Diff; slice-297 und slice-545 nennen F25 und F27 | belegt bis auf slice-545 §3 (V-1) |
| Liefer-Punkt Policy, Modell, Provisionierung und IAM | F31 bis F49 und F77 festgelegt; alle Herkunfts-Slices im Diff | **nicht belegt:** slice-375 und slice-377 tragen den Architect-Teil in §1, §2 und §3 weiter, slice-378 und slice-436 haben veraltete Zeilen (V-1) |
| Liefer-Punkt Persistenz, API, Archiv und Testkit | F50 bis F75 festgelegt; slice-448, slice-446, slice-557 im Diff | belegt bis auf slice-446 §3 (V-1) |
| Satztabelle | sechs Satztabellen, darunter die neue zu F01 (Stand `04ac7e707`, danach kein Spec-Commit) | teilweise: drei geänderte Stellen fehlen, zwei genannte sind unverändert (V-5) |
| Lastenheft | `cd577baff` ändert allein `spec/lastenheft.md`, Version 0.110.0, Wortlaut gleich dem reviewten Patch; Freigabe des Operators in der Commit-Nachricht und in §1 | inhaltlich belegt; **die DoD-Zeile selbst sagt das Gegenteil** (V-2); Historie-Zeile V-7 |
| ADR | Status, Index, Supersedes und Geschichte (unten) | belegt; `Schärft:` V-3 |
| Spec-Review | 22 Reports; jeder blockierende Befund ist in einer späteren Runde geschlossen oder von einer angenommenen ADR getragen; N-3 des CR-Abgleichs mit Träger slice-560 | belegt (Planänderung an der Zeile) |
| `make gates`, `make stempel-check`, E2E | Laufbelege | belegt; E2E an der Closure: nein |
| Halt aufgehoben | `c9eaddf8b` entfernt die Anschlussbedingung aus wave-004-kern §4 | belegt; eigener Commit vor der Closure statt im Closure-Commit, §7 nennt das |
| Closure-Notiz mit Steering-Loop-Lerneintrag | Entwurf in §7; Regel in `.harness/skills/reviewer.md` §Spec-Review und `.claude/agents/architect.md` „In diesem Repo“, je mit Herkunftsanker und Durchsetzung | belegt; §7 trägt veraltete Sätze (V-6) |
| Beobachtungs-Register | `evidence/slice-558.md` in allen acht genannten Einträgen; Zähler 4, 26, 3, 17, 2, 1, 1, 1 wie in §7; `state.md` bei den verkörperten nachgezogen | belegt |
| Risiken aus §6 | vier Risiken, je ein Ausgang (entfallen, entfallen, eingetreten mit Träger slice-560, entfallen) | belegt |
| Drei Paarungen | Sache der Wellen-Closure | nicht Gegenstand |

**ADR-Einzelprüfung.** Jede ADR des Slice trägt Status, `Schärft:`, mindestens drei Alternativen, Fitness Function
und Re-Evaluierungs-Trigger. Die Indexzeilen 0124 bis 0132 stimmen mit dem Kopf überein. Nach der Annahme gab es
an den ADRs zu F01, F47, F77 und F01b (Liste oben) nur zwei Arten von Änderung: Teil-Ablösungen im Statusfeld und
Referenz-Nachzüge. Jede steht mit einer Zeile in der Geschichte (`7f85ac2c2`, `29e1c4274`, `fa6b18ee8`, `70ff7b095`,
`d3fbdff9f`, `4a3fb582a`, `b633d585c`). Keine ändert die Entscheidung.

**Folgepflichten und Träger.** Die Träger:

- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md): slice-061.
- [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md): slice-446 Nr. 6.
- [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md): slice-530.
- [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md): slice-315.
- [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md): slice-561.
- [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md): slice-562.
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md): slice-563,
  slice-564 und slice-565.
- N-3 des CR-Abgleichs: slice-560.
- F03: slice-290 (Vermerk im Plan, der Planner schneidet den Bau vor dessen Start).

slice-560 bis slice-565 liegen in `open/` mit Welle, DoD und Startbedingung; die Folge steht in wave-004-kern §5.
Jede Folgepflicht hat einen Träger mit Kennung.

**DoD gegen „Ausdrücklich NICHT“.** Kein Code und kein Lifecycle-Wechsel eines Herkunfts-Slice: geprüft, ohne
Befund. Die Annahme der ADRs liegt beim Operator: ohne Befund. Die Lastenheft-Änderung ist in §1 als Planänderung
erlaubt, die DoD-Zeile „Lastenheft“ wurde nicht nachgezogen (V-2).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Herkunfts-Slices sind nicht vollständig nachgezogen; der Slice hängte meist einen Absatz „Festgelegt“ an und ließ die alten Zeilen stehen. slice-375 und slice-377: §1 („Zuerst legt ein **Architect-Durchgang** … fest“), §2 („Festlegung: Eine Entscheidung des Architects legt …“ als offener Liefer-Punkt) und §3 (`spec/specification.md` „update · Festlegung des Architects“) bleiben. slice-378: §1 (zwei Sätze „Architect-Durchgang“); §2 und §3 nennen F39 und F40 als „in `SPEC-385` … nach dem Merge von slice-556“, festgelegt sind sie in `SPEC-382` Nr. 1 h). slice-436 §3: „je nach Lesart“, ADR „nur bei Lesart 3“. slice-446 §3: drei Zeilen „update (bedingt) … je Lesart“. slice-545 §3: „falls die Antwort zu Frage d) die Form erweitert“, F27 ist entschieden. Ein Bau-Slice würde so die Festlegung erneut schreiben. Auch das Closure-Kriterium in §5 (Suche nach „Architect“ in §1, §2, §4) trifft slice-375, slice-377 und slice-378. | slice-558 §2 (Form der Liefer-Punkte) und §5 | `docs/plan/planning/open/slice-375-…` §2 · „Eine Entscheidung des Architects legt die Lesart von `SPEC-385` Nr. 4 fest“; `slice-377-…` §3 · „Festlegung des Architects“ | ja — `grep` nach „Architect“, „Lesart“, „bedingt“, „falls“ in §1 bis §4 der offenen Pläne der Welle | Nachzug der Herkunfts-Slices unvollständig |
| V-2 | MEDIUM | Die DoD-Zeile „Lastenheft“ lautet weiter „Der Diff ändert `spec/lastenheft.md` nicht“, der Diff ändert es (`cd577baff`). Die Planänderung vom 2026-12-19 steht allein in §1. §7 behauptet, sie stehe „an den DoD-Zeilen „Lastenheft“, „ADR“ und „Spec-Review““; an der ersten fehlt sie. Die Closure würde ein Kästchen über einer falschen Aussage setzen. | slice-558 §1 und §2; Verifier-Regel DoD gegen „Ausdrücklich NICHT“ · seit slice-113 | slice-558 §2 · „Der Diff ändert `spec/lastenheft.md` nicht“ | ja — `git diff --stat main...HEAD -- spec/lastenheft.md` | DoD-Zeile widerspricht Planänderung |
| V-3 | MEDIUM | Das `Schärft:`-Feld deckt nicht jede Stelle, die der Diff für die Entscheidung bewegt. [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) fehlt `SPEC-446` Nr. 1 (Zeile `StandCauseStore`); die Satztabelle F01 ordnet sie F01 zu. [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) fehlen `SPEC-301` Nr. 5 f): die Metrik zählt jetzt ab `deletionDueAt` und auch ohne laufenden Prozess. Ebenso fehlt `SPEC-446` Nr. 1 (Modulverzeichnis in der Port-Tabelle), das Feld nennt nur Nr. 5 b) bzw. Nr. 5. [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) fehlt `SPEC-107`: `blf-engine` setzt `UnknownCausesPort` um. Umgekehrt nennt [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) `SPEC-315` Nr. 3 und 7 und `SPEC-312` als geschärft, der Diff ändert beide nicht. Die übrigen Stichproben ohne Befund: [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md), [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md), [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) und die Zeilen F01b, F01c, F77. | slice-558 §2 Zeile „ADR“; `BEO-ALL/schaerft-feld-deckt-bewegte-stellen-nicht` | `docs/plan/adr/0132-…` · „`SPEC-301`] Nr. 5 b)“; `spec/specification.md` `SPEC-446` Nr. 1 · „Urhebermengen der Stände, Einrichtungsstand“ | ja — Abschnittszuordnung des Diffs gegen die `Schärft:`-Felder | Schärft-Feld deckt die bewegten Stellen nicht |
| V-4 | LOW | Der Kopf „Berührte Spec-Stellen“ weicht vom Diff ab. Es fehlen `SPEC-532` Anm. 7 Nr. 1 (F62), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) (19 geänderte Zeilen) und [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) m). In der Sicht nennt er `ARC-060`, `ARC-081` und `ARC-087`; ihre Zeilen sind unverändert, sie stehen nur im Umfeld oder als Verweis. Die Datei-Tabelle in §3 nennt slice-534 nicht, `55e574748` ändert ihn. | slice-558 Kopf und §3; Caller-Prüfpunkt 5 | slice-558 Kopf · „Lastenheft 0.110.0:“ (nennt je einen Punkt) | ja — Abschnittszuordnung | Kopf weicht vom Diff ab |
| V-5 | LOW | Die Satztabellen nennen nicht jeden geänderten Satz. Es fehlen `SPEC-107`, die Zeilen von [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) in `SPEC-280` (Verweis auf `SPEC-994`, `CAU-E2E-22`) und `SPEC-399` c) („`CAU-E2E-01` bis `CAU-E2E-22`“). Alle drei sind Rückverfolgbarkeit oder Modulzeile, eine Ausnahme mit Grund genügt. Die Zeile F01b nennt `SPEC-315` Nr. 3 und 7 und `SPEC-312` als Stellen; der Diff ändert sie nicht. | slice-558 §2 Zeile „Satztabelle“ | slice-558 §3 · Satztabelle F01 | ja — Abschnittszuordnung gegen die Stellen aller Satztabellen | Satztabelle unvollständig |
| V-6 | LOW | §7 ist hinter dem Stand. „Offen für die Closure: … die Prüfung der DoD-Zeile „Satztabelle“ … die bisher nur die Festlegungszeilen … nennen“ gilt nach `55e574748` (Satztabelle F01) nicht mehr. „Alle 75 Fragen“ übersieht F76 und F77, die Tabelle führt 77. Die „Zählung je Gebiet“ (PK 30, PI 7) und die Liefer-Punkte (30, 19 Fragen) sind nach den Planänderungen zu F76 und F77 nicht nachgezogen. | `AGENTS.md` §3.7 (Zustandsfelder) | slice-558 §7 · „Offen für die Closure“; §3 · „Zählung je Gebiet“ | ja — Lesen | Zustandsangabe hinter dem Stand |
| V-7 | LOW | Die Historie-Zeile 0.110.0 trägt in der Spalte „Verweis“ „Änderung „Bestätigung von Angaben …““. Der Kopf der Historie erlaubt dort den Titel eines angenommenen Change Requests oder „—“; einen CR unter `docs/plan/cr/` gibt es nicht. Die Freigabe des Operators steht, wie der Kopf es vorsieht, nicht in der Historie, sondern in der Commit-Nachricht von `cd577baff` und in slice-558 §1. | `spec/lastenheft.md` §7 Kopf; MR-006 | `spec/lastenheft.md` §7 · „\| Änderung „Bestätigung von Angaben mit nicht feststellbarem Auslöser“ \|“ | ja — Lesen | Form der Verweis-Spalte |
| V-8 | INFO | Sechs neue Zeilen der Historie der Spezifikation tragen eine dritte Zelle „—“ in einer Tabelle mit zwei Spalten (`\| Datum \| Änderung \|`); auf `main` tun es schon vier. Keine verletzt die Decken-Regel. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `spec/specification.md` §19 · „\| — \|“ | ja — Spaltenzahl je Zeile | Form der Historie |
| V-9 | INFO | §7 nennt als Eingang der Einsortierung nach dem Merge den Einordnungsbericht „außerhalb des Repos“. Er liegt im Scratchpad und überlebt keinen Neustart. Der reviewte Lastenheft-Patch liegt ebenso dort; seine Gleichheit mit `cd577baff` hält dieser Bericht fest (Laufbelege). | `AGENTS.md` §6 (Beleg mit Commit) | slice-558 §7 · „(`einordnung.md`, außerhalb des Repos)“ | nein | Eingang ohne dauerhaften Ort |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel über alle hinzugefügten Zeilen von `spec/` | geprüft, ohne Befund |
| Lastenheft: ein Commit allein in `spec/lastenheft.md`, Version, Wortlaut gleich dem reviewten Patch, Review CR-Abgleich mit Nachschau | geprüft, ohne Befund außer V-2 und V-7 |
| ADR-Status, Index, Supersedes, Geschichte, Unveränderlichkeit nach der Annahme | geprüft, ohne Befund |
| Reports: Gegenstand-Hashes, Verdikte, Schließen der blockierenden Befunde (Nachreview zu [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md): H-2, H-3, M-1 bis M-4 im gemeinsamen Review, H-1 und H-4 über [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)) | geprüft, ohne Befund |
| Historie der Spezifikation: je Festlegung eine Zeile, `SPEC-*` der Zeilen decken die geänderten Abschnitte | geprüft, ohne Befund außer V-8 |
| Rücknahme des Halts in wave-004-kern §4, Folge in §5 | geprüft, ohne Befund |
| slice-560 bis slice-565: Welle, DoD, Start, ADR-Bezug | geprüft, ohne Befund |
| Beobachtungs-Register: `evidence/slice-558.md` je Eintrag, Zähler, `state.md` | geprüft, ohne Befund |
| Regel „ADR erst gemeinsam mit Spec-Entwurf prüfen“ in `.harness/skills/reviewer.md` und `.claude/agents/architect.md` | geprüft, ohne Befund; Wortlaut deckungsgleich, Herkunftsanker und Durchsetzung genannt |
| Risiken in §6 je mit Ausgang | geprüft, ohne Befund |
| `make stempel-check` ohne Docker | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Nachzug der Herkunfts-Slices unvollständig (sechs Pläne) · DoD-Zeile widerspricht
Planänderung · Schärft-Feld deckt die bewegten Stellen nicht (`BEO-ALL/schaerft-feld-deckt-bewegte-stellen-nicht`,
mit diesem Lauf wieder) · Kopf weicht vom Diff ab · Satztabelle unvollständig · Zustandsangabe hinter dem Stand ·
Form der Verweis-Spalte · Form der Historie · Eingang ohne dauerhaften Ort

## Verdikt

**NICHT BESTÄTIGT.** Der Liefer-Punkt „Policy, Modell, Provisionierung und IAM“ ist nicht erfüllt: slice-375 und
slice-377 tragen den Architect-Teil in §1, §2 und §3 weiter, und das Closure-Kriterium in §5 trifft sie (V-1). Die
DoD-Zeile „Lastenheft“ sagt das Gegenteil des Diffs (V-2). Die Spezifikation selbst hält die Decken-Regel. Ihre
Festlegungen sind reviewt, angenommen und mit Trägern versehen; keine Spec-Stelle muss sich ändern.

V-1 ist eine Klasse, keine Einzelstelle. Verlangt ist daher die vollständige Abdeckung: jeder offene Plan der Welle,
den der Diff berührt, in §1 bis §4 gegen „Architect“, „Lesart“, „bedingt“, „falls“ und „nach dem Merge von“ gelesen.
Jede Zeile nennt danach die festgelegte Stelle statt der offenen Wahl. Ebenso V-3: Das `Schärft:`-Feld jeder ADR des
Slice wird gegen die Abschnittszuordnung des Diffs gehalten, nicht nur an den drei hier gefundenen Stellen. Wie ein
Feld einer angenommenen ADR nachgezogen wird (Referenz-Nachzug mit Zeile in der Geschichte oder benannte Grenze),
entscheidet der Planner mit dem Operator. V-4 bis V-7 sind vor der Closure in Kopf, §3, §7 und Lastenheft-Historie zu
beheben, V-8 und V-9 nach Wahl.

**E2E an der Closure:** nein — der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

**Übergabe:** V-1 bis V-6 an den Planner bzw. Architect (Pläne, Kopf, §3, §7, `Schärft:`), V-7 an den Architect mit
Freigabe durch den Operator (Lastenheft), V-8 und V-9 zur Kenntnis. Die Klassen gehen in die Closure §7.
