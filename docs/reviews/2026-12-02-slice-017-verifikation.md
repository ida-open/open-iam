# Verifikation slice-017: Review: Qualitätsanforderungen, Randbedingungen und Rahmen — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §4, §6,
§7) und Spezifikation am heutigen Stand, nicht gegen die Zusage im Plan. Der Slice ist ein Spec-Review: Seine Lieferung
ist der Bericht, nicht ein Diff; „Plan gegen Code“ heißt hier „Plan gegen Bericht“.

**Gegenstand:** slice-017 (Plan, Bericht `2026-11-30-slice-017.md` und Folge-Slice slice-031 liegen im Archiv von
wave-009-spec-review: `docs/plan/planning/done/wave-009-spec-review/archive.zip`, ausgepackt in eine schreibgeschützte
Ablage; die Berichte im Archiv sind hier nicht verlinkt). Bericht `bd44583`, Closure-Notiz `16fc373`, Move nach `done/`
`7459159`, Archiv `1f157fa`. Geprüft im Arbeitsbaum `open-iam-verif-w009` auf `7b184e2` (Zweig `verif-w009`);
`origin/main` steht eine Review-Datei weiter (`67e05df`), die weder `spec/` noch `docs/user/` noch die Planung berührt.
Eine Implementer-Datei liegt nicht vor; die Behauptung sind die DoD-Häkchen und §7 des Plans („ein eigener
Verifikationslauf fand nicht statt“).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2.

**Vorbehalt:** Nachverifikation am 2026-12-02 durch w2; w2 war an slice-017 nicht beteiligt (Verantwortlich laut Plan:
Claude Code, Zweig slice-017). Der Slice ging ohne Verifikation nach `done/`; der Mensch (operator) hat die Prüfung am
2026-12-02 gefordert. Geprüft ist die DoD des Slice, nicht die Güte jedes einzelnen Befunds; ein Befund des Berichts
gilt hier als belegt, wenn seine Fundstelle auf dem Stand des Laufs (`89afd60`) eindeutig auffindbar ist.

**Eingang:**

- Plan slice-017 (§1 bis §8) und Welle wave-009-spec-review (§1, §3, §4); Ergebnisnotiz
  `docs/plan/planning/done/wave-009-spec-review-results.md`
- Bericht `2026-11-30-slice-017.md` (275 Zeilen) im Archiv; Plan und Nachschau von slice-031
  (`docs/plan/planning/done/wave-009-spec-review/slice-031-korrekturen-spec-review.md`, Nachschau
  `2026-11-30-slice-031-nachschau.md`, beide im Archiv)
- Spezifikation heute: [`LH-QA-05`](../../spec/lastenheft.md#lh-qa-05--api-performance),
  [`LH-QA-06`](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
  [`LH-QA-18`](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
  [`LH-FA-19`](../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
  [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); `SPEC-070`, `SPEC-127`,
  `SPEC-194`, `SPEC-195`, `SPEC-203`, `SPEC-250`, `SPEC-280`; Spezifikation auf `89afd60` für die Zitate
- Beobachtungs-Register `docs/plan/planning/observations/BEO-ALL/`; `.harness/skills/reviewer.md` §Spec-Review;
  [MR-005](../../harness/conventions/MR-005-spec-review.md); `.claude/commands/implement-slice.md` Schritt 22 bis 25
- `docs/user/autorisierung-einrichten.md` (Anker von X-1)

## Urteil

**Die DoD ist in der Substanz erfüllt, in einzelnen Punkten nur der Form nach, und `make gates` ist ohne Beleg.** Der
Bericht liegt vor und tut, was die DoD sagt: Jede der 55 Kennungen aus §Bezug (39 Qualitätsanforderungen, die Nummer 35
ist entfallen, und 16 Randbedingungen) steht mit einer Zeile in „Je Kennung“; die Zahlen der Summary (3 HIGH, 17 MEDIUM,
9 LOW, 2 INFO, dazu ein MEDIUM außerhalb des Gebiets) stimmen mit den Tabellen und mit der Closure-Notiz überein; 41 von
41 geprüften Zitate der Spalte „Pfad“ sind auf `89afd60` genau einmal auffindbar; sechs Sachaussagen des Berichts (22
Register-Zeilen ohne `DF`/`TB`, vier fehlende Abschnitte in `SPEC-204`, zwei Zeilen „20“ in `SPEC-251`, `ARCH-NEG-13`
und `-20`, 106 Kennungen genau einmal in `SPEC-280`, keine ADR-, Slice- oder Wellen-Kennung in `spec/`) stimmen.

**Alle drei HIGH sind auf dem heutigen Stand behoben** (H-1:
[`LH-QA-18`](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b) und Messmethode,
`SPEC-195`, `SC-08` sprechen jetzt dasselbe; H-2: `SPEC-127` Nr. 2 nimmt `SPEC-284`, `SPEC-285` und `SPEC-188` bis
`SPEC-190` als fest heraus, `PERF-GATE-01` bis `-04` prüfen die Grenzen; H-3: `SPEC-250` sagt, die Löschung ändere kein
Ereignis). slice-031 hat sie behoben, und die Nachschau hat es gesagt; hier ist es am Text belegt. Offen ist keines.

**Nicht bestätigt oder nur formal:**

- `make gates` grün (DoD 2) hat keinen Beleg im Repo; der Stempel des Laufs ist nicht versioniert (V-4).
- Die Verifikation, die `.claude/commands/implement-slice.md` Schritt 22 und 24 vor `done/` verlangen, fand nicht statt;
  dieser Bericht holt sie nach (V-1).
- „Befund oder Negativbefund“ je Kennung gilt für 50 von 55; bei fünf
  ([`LH-RB-08`](../../spec/lastenheft.md#lh-rb-08--scim-20-standard),
  [`LH-RB-09`](../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard),
  [`LH-RB-11`](../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele),
  [`LH-RB-16`](../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff) und
  [`LH-QA-07`](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)) steht allein, die Zuordnung sei vorhanden und
  die Abschnitte gehörten einem anderen Gebiet, dessen Bericht sie nicht nennt (V-2).
- Der übergebene MEDIUM X-1 hat nach der Closure keinen Träger; die Stelle der Anleitung ist unverändert (V-3).
- DoD 7 (Paarungen) blieb offen; die Welle-Closure hat sie nicht dokumentiert. Nachgeprüft: zwei von drei tragen, bei
  der dritten fehlt die Kennung der Spec-Lücke (V-5).

**Kein HIGH, drei MEDIUM (V-1 bis V-3), drei LOW (V-4 bis V-6), vier INFO.**

**Was die Selbstbestätigung wert war.** Die Häkchen 1, 4, 5 und 6 trugen, soweit sie die Form betreffen; Häkchen 2 war
nicht belegbar und Häkchen 3 beruht auf der Definition, der Bericht sei das Review. Der Satz der Closure-Notiz „Jede
Kennung aus §Bezug steht im Bericht (mechanisch nachgezählt)“ ist wörtlich richtig (55 gleich 55, Probe P1) und zugleich
schwächer als die DoD, die einen Befund oder Negativbefund verlangt; die Welle hat diese Zählung („106 Anforderungen,
mechanisch nachgezählt“) als Deckung gelesen. Der Satz „ein eigener Verifikationslauf fand nicht statt“ ist ehrlich und
steht, anders als bei einem Häkchen, wo er hingehört; er ist trotzdem die Lücke, für die es diese Rolle gibt. Die
Substanz hat dem Nachprüfen standgehalten: Wo ich zählte, stimmte die Zahl; wo ich nachschlug, stand die Stelle.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| **1** Bericht unter `docs/reviews/`: je Anforderung aus §Bezug Befund oder Negativbefund, nennt Ungeprüftes | bestätigt für 50 von 55, mit V-2 für 5 | P1: §Bezug nennt 55 Kennungen, die Tabelle „Je Kennung“ 55, `diff` leer; 60 Zeilen (55 plus §1/§2, §5, §6, Spec ohne Zuordnung, Sicht). §Bezug gegen das Lastenheft auf `89afd60`: 51 FA, 39 QA, 16 RB, also fehlt keine QA oder RB (Nummer 35 der Reihe `QA` entfallen). Abschnitt „Ungeprüft“ (Zeilen 204 bis 234 des Berichts) und „Stellen ohne Prüfung“ (neun Einträge, je einem Finding zugeordnet) vorhanden. §7 „zwölf Qualitätsanforderungen“ gleich der Aufzählung im Bericht (QA-07, 24, 27 bis 30, 32, 33, 36 bis 38, 40 = 12). P4: 31 der 32 Findings sind in der Tabelle „Je Kennung“ geführt, X-1 liegt außerhalb des Gebiets; keine Zeile nennt ein unbekanntes Finding; jede im Befund genannte `LH-*`-Kennung führt das Finding in ihrer Zeile |
| **2** `make gates` grün | **nicht bestätigt** (V-4) | Weder Plan noch Commit noch Closure nennen einen Lauf, Hash oder Stand. Der Nachweis `.harness/state/gates-passed.*` ist nicht versioniert. Der Slice ändert allein Markdown (Bericht, Plan, Register): `make docs-check` wäre das Gate, das etwas gesehen hätte. Hier nicht gefahren (Auftrag), außer für diesen Bericht (P10) |
| **3** Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt als Definition; unabhängige Verifikation fehlte (V-1) | Der Bericht ist laut DoD das Review („ein zweites volles Review gibt es nicht“). Kopf nennt Skill-Version 5 auf `89afd60` (`.harness/skills/reviewer.md` trug auf diesem Stand `Version: 5`), Stand des Gebiets und Modell. Kein anderer Lauf hat den Bericht gelesen; die Nachschau von slice-031 prüfte allein die HIGH-Behebungen |
| **4** Closure-Notiz mit Steering-Loop-Lerneintrag | bestätigt, mit V-5 | §7 trägt alle Felder der Vorlage: funktioniert, anders, Aufwand, Freigaben, verschobene Befunde, Steering-Loop-Eintrag (benannte Spec-Lücke), Register, Folge-Slice, Risiken. Zahlen gegen den Bericht geprüft (P4). Die benannte Spec-Lücke nennt keine `LH-*`-Kennung (V-5) |
| **5** Beobachtungs-Register fortgeschrieben | bestätigt | P8: `evidence/slice-017.md` liegt in allen vier genannten Beobachtungen (`gebiet-fuer-einen-lauf-zu-gross`, `zusage-ohne-prueffall`, `uebergebener-befund-ohne-traeger`, `zugesagte-grenze-als-verstellbarer-default`), je mit `**Vorgang:**` und `**Fund:**`; zugesetzt in `16fc373`, kein Zähler gesetzt. `observation.md` von `uebergebener-befund-ohne-traeger` ist in `16fc373` neu (§7: „neu“). Zähler heute: 5, 6, 3, 3 Belege |
| **6** Jedes Risiko aus §6 trägt einen Ausgang | formal bestätigt, mit V-3 und V-6 | §6 nennt zwei Risiken, jedes mit „weiter offen“ und der Kennung seiner Beobachtung; beide Verzeichnisse existieren, beide tragen den Beleg. Ob die Ausgänge tragen, ist das Urteil von V-3 (X-1) und V-6 (Gebiet zu groß) |
| **7** Drei Paarungen getragen | **offen geblieben**, hier nachgeprüft (V-5) | Das Kästchen steht auch im Archiv auf `[ ]`; nach der Vorlage ist es im Repo mit Wellen die Sache der Welle-Closure. Deren Ergebnisnotiz nennt keine Paarungsprüfung. P9: Anker-Paarung nicht anwendbar (kein `liegt in`), die Spec-Lücke trägt keine `LH-*`-Kennung; Folge-Slice-Paarung trägt (slice-031 als Datei in `done/`); Register-Paarung trägt (vier Verzeichnisse, vier Belege) |
| Liefer-Punkte ≤ 3 (Modul 5) | bestätigt | Ein Liefer-Punkt (der Bericht); Gate, Review-Report, Notiz, Register, Risiken, Paarungen zählen nicht |
| Durchstich-Targets (`verifier.md`) | nicht gefordert | Die Commits des Slice (`bd44583`, `16fc373`, `7459159`) ändern allein Dateien unter `docs/`; keine Datei außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` |

## Sensoren und Proben

Alle Läufe im Arbeitsbaum `open-iam-verif-w009`, Stand `7b184e2`; der Hauptbaum und das Archiv blieben unberührt. Die
Zitate und Sachaussagen sind gegen `git show 89afd60:spec/<datei>.md` (Stand des Laufs) geprüft, die HIGH gegen den
heutigen Stand. Kein `make gates`, kein Docker (Auftrag).

| Probe | Erwartet | Ergebnis | Maßgebliche Zahlen |
|---|---|---|---|
| P1 Kennungen aus §Bezug (`LH-QA-*`, `LH-RB-*`) gegen die Zeilen „Je Kennung“ | gleiche Menge | gleich, `diff` leer | 55 und 55; Lastenheft heute 57 (neu seit dem Lauf: [`LH-QA-41`](../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e), [`LH-RB-17`](../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle); die Nummer 35 der Reihe `QA` ist seit 0.36.0 entfallen) |
| P2 Zeilen der Tabelle „Je Kennung“ | 55 plus Sammelzeilen | bestätigt | 60 Zeilen |
| P3 Findings je Kategorie gegen Summary und §7 | gleich | bestätigt | HIGH 3, MEDIUM 18 (17 im Gebiet, X-1 außerhalb), LOW 9, INFO 2 |
| P4 Querprobe Findings gegen „Je Kennung“ | jedes Finding geführt, keine unbekannte Referenz | bestätigt | 31 von 32 geführt, X-1 liegt außerhalb des Gebiets; keine Kennung nennt ein unbekanntes Finding |
| P5 Zitate der Spalte „Pfad“ (Anker) auf `89afd60`, whitespace-normalisiert | je genau 1 Treffer | bestätigt | 41 Zitate, alle genau einmal; auf `7b184e2`: 33 gefunden, 8 nicht mehr (H-1 ×2, H-2, H-3, M-2 ×2, L-3, L-5: Wortlaut ist nach slice-031 und danach geändert). X-1: Anker steht in `docs/user/autorisierung-einrichten.md` auf beiden Ständen (Zeile 397 heute) |
| P6 Sachaussagen gegen `89afd60` | stimmen | bestätigt | M-6: 59 Zeilen `THR-0…`, 22 ohne `DF`/`TB`, `DF-06` und `DF-12` bis `DF-16` in keiner; M-12: `SPEC-345`, `-350`, `-368`, `-389` fehlen in der Aufzählung von `SPEC-204`; L-2: zwei Zeilen „20“ in `SPEC-251`; L-3: `ARCH-NEG-13` kommt nicht vor, `ARCH-NEG-20` ist definiert; Negativbefund: 106 Kennungen je genau einmal in `SPEC-280` (51+39+16); `spec/`: 0 Treffer für ADR-, Slice-, Wellen-Kennung |
| P7 HIGH-Behebung am heutigen Stand | siehe Tabelle unten | alle drei behoben | siehe „Die HIGH heute“ |
| P8 Beobachtungen und Belege im Register | vorhanden | bestätigt | 4 Verzeichnisse, 4 Dateien `evidence/slice-017.md`; `state.md` ist `verkörpert`: in `.harness/skills/reviewer.md` §Spec-Review (Prüffrage 4; „Budget und Ende“ Nr. 1) und §Klassifikation, bei `uebergebener-befund-ohne-traeger` in `.claude/commands/implement-slice.md` Schritt 24; die Ziele tragen „seit wave-009-spec-review“, „seit wave-010-durchstich“ bzw. „seit wave-001-geruest-und-gates“ |
| P9 Paarungen nachgeprüft | a, b, c | a offen (V-5), b und c tragen | slice-031 als Datei in `done/` (Archiv-Kurzfassung unter `done/wave-009-spec-review/`) |
| P10 `make docs-check` mit diesem Bericht | grün | grün (Exit 0) | `d-check: 513 Datei(en) geprüft, 0 Befund(e)`; Zeilenlänge der Prosa höchstens 120 Zeichen |

## Die HIGH heute

Prüfung am Text der Spezifikation auf `7b184e2`, nicht an der Behauptung („behoben“ in der Nachschau von slice-031). Der
Ausgang laut Plan: HIGH gehen an slice-031 (§7, „Verschobene Befunde“); dessen Entscheidungstabelle führt 017 H-1 und
nennt 017 H-2 als gleiche Ursache wie 016 H-13; 017 H-3 hat „eine durch das Lastenheft vorgegebene Richtung“.

| HIGH | Gesagt war | Heute | Ergebnis |
|---|---|---|---|
| H-1 CVSS 6,9 | [`LH-QA-18`](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) Messmethode nennt 6,9 „nicht blockiert“, b) blockiert ab 7,0, `SC-08` lässt 6,9 scheitern | [`LH-QA-18`](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b) „ab 4,0, mit oder ohne verfügbare Korrektur“; Messmethode „4,0 und 6,9 (ohne Ausnahme blockiert, mit einer Ausnahme von höchstens 30 Tagen zulässig)“; `SPEC-195` Anm. 3 „ein Basiswert ab 4,0“; `SC-08` „4,0, 6,9 und 7,0 ohne Ausnahme: FAIL“; `SPEC-194` 30 Tage für mittlere Schwere, gleich a). Entscheidung des Nutzers laut slice-031: „Mittlere Schwere braucht eine Ausnahme“ | behoben, Lastenheft, Spezifikation und `SC-08` stimmen überein |
| H-2 Zugesagte Werte als Default | `SPEC-127` erklärt jeden nicht als fest ausgewiesenen Default für konfigurierbar; `SPEC-284`, `-285`, `-189`, `-190` nicht ausgewiesen | `SPEC-127` Nr. 1 „außer in den Fällen nach Nr. 2“; Nr. 2 nennt `SPEC-188` bis `SPEC-190`, `SPEC-284`, `SPEC-285` als fest, Gate-Konfiguration setzt einen davon: `ERROR` (Exit 2); `SPEC-203` Nr. 8 mit `PERF-GATE-01` (199/200 ms, 499/500 ms), `-02` (1,60/1,59; 59/60 s), `-03`, `-04`; `SC-14` für die Supply-Chain-Werte | behoben; die Grenzen haben Fälle |
| H-3 Art. 17 DSGVO | Abgleich nennt „nicht abgeschlossenen Ereignissen“ als Löschumfang, `SPEC-125` d) lässt das Ereignis unverändert | `SPEC-250`, Zeile Art. 17 Abs. 1: „Ereignisse tragen keine Attributwerte, und die Löschung ändert keines, auch kein nicht versandtes (SPEC-125 d))“; `SPEC-125` d) unverändert | behoben; Abgleich und Löschregel widersprechen sich nicht mehr |

Eine Randbemerkung zu H-1 steht unter INFO (V-7). Die Nachschau von slice-031 führt ihr HIGH N-H-1 für slice-033; es ist
nicht dieses Slice und hier nicht geprüft.

## Plan gegen Bericht

| Plan-Stelle | Bericht | Ergebnis |
|---|---|---|
| Kopf: §Bezug (55 Kennungen), Berührte Spec-Stellen (Spezifikation und Sicht je Zuordnung, Lastenheft §1, §2, §5, §6, nicht zugeordnete Stellen) | je Kennung, §1 und §2, §5, §6, „Spec-Abschnitte ohne Zuordnung“, „Sicht ohne Gebiet“ | konform |
| §1 Ziel: einmal geprüft, nennt Befunde und Ungeprüftes | Abschnitte „Findings“, „Je Kennung“, „Ungeprüft“, „Stellen ohne Prüfung“, „Negativbefunde“ | konform, mit V-2 |
| §1 Out-of-Scope: keine Korrektur an `spec/`, ADRs, Anleitungen | `git diff 89afd60 bd44583 -- spec docs/plan/adr docs/user` leer; der Bericht ist die einzige neue Datei des Slice | konform |
| §1 Out-of-Scope: keine neuen Messungen, keine neuen Zusagen, `slice-006` bis `slice-010` bleiben in `open/` | kein Lauf, kein Container, kein Netz (Abschnitt „Ungeprüft“); die fünf Slices liegen heute in `open/` | konform |
| §3 Datei `docs/reviews/<Datum>-slice-017.md`, „Kein Code, keine Testdatei“ | `docs/reviews/2026-11-30-slice-017.md`; Commits `bd44583` und `16fc373` ändern allein Markdown | konform |
| §4 Start: `slice-011` in `done/` | liegt in `done/` (Archiv) | konform |
| §4 Budget: Gebiet rund 9334 Zeilen, 75 Agentenminuten, erwartet rund 12 HIGH | Bericht: 3 HIGH; §7: „14 Agentenminuten gegen 75 je Gebiet für Prüfung und Korrektur“ | die Zeilenzahl ist nicht nachgerechnet (Zählregel offen); 8 und 1,3 je 1.000 Zeilen ergeben 74,7 und 12,1; die 14 Minuten haben keinen Beleg im Repo (V-8) |
| §4 Rückführung `in-progress` → `next` „entfällt; Ungeprüftes nennt der Bericht“ | Abschnitt „Ungeprüft“ (10 Aufzählungspunkte) | konform; Folge in V-6 |
| §5 Closure-Trigger: DoD, `make gates`, Lerneintrag | Lerneintrag ja; `make gates` ohne Beleg | V-4 |
| §6 zwei Risiken | je ein Ausgang | formal konform, V-3 und V-6 |
| §7 „Jede Kennung aus §Bezug steht im Bericht“ | P1 | wörtlich richtig, V-2 |
| §7 „3 HIGH, 18 MEDIUM (einer außerhalb des Gebiets), 9 LOW, 2 INFO“ | P3 | konform |
| §7 „Folge-Slices: slice-031“ | Datei liegt in `done/`; Ziel und Bezug nennen slice-017 | konform |
| Lifecycle (`AGENTS.md` §3.3) | `5e3b0f8` open→next, `765c56d` Verantwortlich, `5c79cb5` next→in-progress, `16fc373` Inhalt, `7459159` in-progress→done; jeder Move ein eigener Commit, die Notiz vor dem Move | konform |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | MEDIUM | Der Slice ging nach `done/`, ohne dass ein Verifier die DoD bestätigt hatte. `.claude/commands/implement-slice.md` Schritt 22 verlangt „→ Verifier (Modul 11): in getrenntem Kontext“, Schritt 24 schließt erst, „wenn der Review konform und die Verifikation die DoD bestätigt hat“ (Wortlaut schon auf `16fc373`). §7 sagt „ein eigener Verifikationslauf fand nicht statt“, der Bericht „Der Report ersetzt keine Verifikation“, die Ergebnisnotiz der Welle wiederholt es für `slice-014` bis `slice-017` und `slice-031` ohne Entscheidung. [MR-005](../../harness/conventions/MR-005-spec-review.md) nimmt allein den Reviewer-Leitfaden aus; für die Verifikation gibt es keine Ausnahme. Folge: Die DoD-Häkchen waren Selbstaussage; dieser Bericht ist die Nachholung | `.claude/commands/implement-slice.md` Schritt 22, 24; Plan §7 „Was hat funktioniert“ | Plan §7 · „ein eigener Verifikationslauf fand nicht statt“ |
| V-2 | MEDIUM | Für fünf Kennungen liefert der Bericht keinen Negativbefund. [`LH-RB-08`](../../spec/lastenheft.md#lh-rb-08--scim-20-standard), [`LH-RB-09`](../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard), [`LH-RB-11`](../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele), [`LH-RB-16`](../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff) nennen allein, die Zuordnung in `SPEC-142` bis `SPEC-154` bzw. `SPEC-319`, `SPEC-320`, `SPEC-267` sei vorhanden und die Abschnitte seien „nicht gelesen“ bzw. „nicht erneut gelesen“ (Gebiete `slice-013`, `slice-015`); [`LH-QA-07`](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) nennt die Zuordnung und „Fälle nicht einzeln abgeglichen“. Suche über alle Berichte im Archiv der Welle: Keiner der 21 anderen Dateien nennt eine dieser fünf Kennungen. Die Gebiete, an die der Bericht verweist, haben sie nicht geprüft; nur einzelne `SPEC` der Abschnitte erscheinen in deren Findings. DoD 1 sagt „Befund oder Negativbefund“ und „nennt, was ungeprüft blieb“: Die zweite Hälfte ist erfüllt, die erste für diese fünf nicht. Die Ergebnisnotiz der Welle zählt „alle 106 Anforderungen ... mit Befund oder Negativbefund (mechanisch nachgezählt)“; das Zählen sieht den Namen, nicht den Inhalt. Welle-Ziel „jede ... einmal geprüft“ ist für diese fünf nicht erreicht, und kein Slice führt sie | Plan §2 Punkt 1; Welle §1 und §3 | Bericht „Je Kennung“ · „Zuordnung zu `SPEC-142`, `SPEC-143`: Abschnitte nicht gelesen (`slice-015`)“ |
| V-3 | MEDIUM | X-1 (MEDIUM, außerhalb des Gebiets: die Anleitung zur eigenen Policy nennt die Rechte für auslösende Personen nicht) hat nach der Closure keinen Träger. §6 gibt dem Risiko „weiter offen“ und die Beobachtung `uebergebener-befund-ohne-traeger`; die Ergebnisnotiz der Welle führt X-1 in der Zeile „Anleitung eigene Policy“ der Tabelle „Die übrigen für den Bau“, ohne Slice. Auf dem heutigen Stand: Der Anker „bei den Änderungen eines Principals, für“ steht unverändert in `docs/user/autorisierung-einrichten.md` Zeile 397; die Datei wurde zuletzt von slice-013 geändert (`d6cd0e8`, vor dem Bericht); kein Slice in `open/`, `next/` oder `in-progress/` nennt die Anleitung oder X-1. Die Regel, die aus diesem Fall wuchs („nennt seinen Träger als Kennung“, Schritt 24, seit `wave-001-geruest-und-gates`), gilt für künftige Closures und holt X-1 nicht ein. Das Risiko-Ausgang-Urteil („trägt der Ausgang?“) fällt hier negativ aus, obwohl die Form stimmt | Modul 5 §Offene Risiken; Bericht X-1 | `docs/user/autorisierung-einrichten.md` · „bei den Änderungen eines Principals, für“ |
| V-4 | LOW | `make gates` grün (DoD 2, §5) ist Behauptung ohne Beleg: Plan, Closure-Notiz und die Commits `bd44583`, `16fc373`, `7459159` nennen weder Lauf noch Stand; der Nachweis `gates-passed` liegt unter `.harness/state/` und ist nicht versioniert. Plausibel (der Slice ändert nur Markdown; die Tabellenzeilen über 120 Zeichen des Berichts kommen in `docs/reviews/` auch heute vor), aber nicht belegt; hier nicht nachgefahren (Auftrag), ein heutiges Grün sagt nichts über den 2026-11-30 | Plan §2 Punkt 2 | Plan §2 · „`make gates` grün.“ |
| V-5 | LOW | Zu DoD 7: Die Welle-Closure dokumentiert keine Prüfung der drei Paarungen (Ergebnisnotiz „Verifikation“ nennt Gates und `make doc-trace`, nicht die Paarungen); das Kästchen steht im Archiv auf `[ ]`. Nachgeprüft: Der Steering-Loop-Eintrag („Benannte Spec-Lücke: Zugesagte Werte sind in der Spezifikation als verstellbare Defaults geführt (H-2, slice-031)“) trägt keine `LH-*`-Kennung; die Vorlage verlangt für die benannte Spec-Lücke die Kennung als Gegenstück zum Zielort (hier [`LH-QA-05`](../../spec/lastenheft.md#lh-qa-05--api-performance) und [`LH-QA-06`](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)). Folge-Slice und Register tragen | `.harness/baseline/v7.0.0/templates/docs/plan/planning/slice.template.md` §7 | Plan §7 · „Benannte Spec-Lücke: Zugesagte Werte sind in der Spezifikation“ |
| V-6 | LOW | Risiko 1 („Das Gebiet ist für einen Review-Lauf zu groß; Befunde bleiben unentdeckt“) ist nach dem eigenen Bericht eingetreten: zwölf Pflichtfall-Reihen, `SPEC-057` und weitere Abschnitte unabgeglichen, „Hier ist mit unentdeckten Befunden zu rechnen“. Gewählt ist „weiter offen“ mit der Beobachtung `gebiet-fuer-einen-lauf-zu-gross`; sie ist inzwischen verkörpert (Budget und Ende Nr. 1, Gebiet über 3.000 Zeilen wird geteilt). Die Regel schützt künftige Läufe, das Ungelesene dieses Gebiets bleibt ohne Träger: Ein Slice in `open/`, der die zwölf Pflichtfall-Reihen nennt, ist nicht zu finden (Suche in `open/`). Der Skill schließt den Folgelauf aus („einen Folgelauf gibt es nicht“), das Ungeprüfte hat damit keinen Weg zurück in die Prüfung | Modul 5 §Offene Risiken; Bericht „Ungeprüft“ | Bericht „Ungeprüft“ · „Hier ist mit unentdeckten Befunden zu rechnen.“ |
| V-7 | INFO | Zu H-1: [`LH-FA-19`](../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) nennt im Boundary-Fall „ohne Korrektur, ohne Bewertung, ungeklärt“ allein den Fall „CVSS-3.1-Basiswert ab 7,0 ohne verfügbare Korrektur“; [`LH-QA-18`](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b) blockiert ab 4,0, mit oder ohne Korrektur. Kein Widerspruch (der Fall ist eine Teilmenge, der Satz „Eine andere Form der Freigabe gibt es nicht“ gilt für beide), aber der Fall prüft die neue Schwelle nicht; `SC-08` prüft sie | [`LH-FA-19`](../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) | [`LH-FA-19`](../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft) · „Eine Schwachstelle mit CVSS-3.1-Basiswert ab 7,0“ |
| V-8 | INFO | Zwei Angaben in §7 haben keinen Beleg im Repo: „14 Agentenminuten“ (die Commit-Zeiten von `89afd60` und `bd44583` liegen 37 Minuten auseinander und decken vier gleichzeitige Läufe) und die Freigaben „Zuschnitt als reiner Prüf-Slice“ und „Ablage der Berichte“ (die Entscheidungen zu den HIGH stehen in slice-031, der Zuschnitt im Drift-Log der Roadmap vom 2026-11-30). „gegen 75 je Gebiet für Prüfung und Korrektur“ vergleicht die Hälfte (Prüfung) mit dem Ganzen | Plan §7 „Aufwand und Ertrag“, „Freigaben“ | Plan §7 · „14 Agentenminuten gegen 75 je Gebiet“ |
| V-9 | INFO | Die Ergebnisnotiz der Welle führt von den 18 MEDIUM des Slice 15 in ihren Tabellen; M-2, M-3 und M-6 stehen in keiner, gemeint sind sie vermutlich unter den „8 erledigt“. Auf dem heutigen Stand: M-2 (`disposition` ohne Rolle) gibt es nicht mehr (kein Treffer), M-6 ist erledigt (62 Register-Zeilen, keine ohne `DF`/`TB`, `DF-06` und `DF-12` bis `DF-16` je mindestens einmal); M-3 deckt `SC-13` (Genehmigung ohne Signatur, fremder Schlüssel, andere Komponente oder Version, nachträglich verändert) im Wesentlichen, nicht Fall für Fall geprüft | Welle-Ergebnisnotiz „Entscheidungen der Closure“ | `docs/plan/planning/done/wave-009-spec-review-results.md` · „gesichtet am Stand `f4719cb`“ |
| V-10 | INFO | Die übrigen MEDIUM und LOW des Berichts sind nicht Gegenstand dieser Verifikation; sie gehen laut Plan („Verschobene Befunde“) an die Welle-Closure, die sie nach Teilen für den Bau sortiert hat. M-9 (keine Obergrenze der Fehlerrate) ist auf dem heutigen Stand nicht erkennbar behoben: `SPEC-203` Nr. 1 nennt die Fehlerrate im Bericht und lässt Fehler in die Perzentile zählen, eine Grenze nennt der Text nicht (nicht weiter verfolgt) | Welle-Ergebnisnotiz | `SPEC-203` Nr. 1 · „die Fehlerrate, Commit, Artefakt-Digest und Umgebung“ |

### An den Planner (unbewertet)

- A-1: Für V-2 braucht jede der fünf Kennungen ([`LH-RB-08`](../../spec/lastenheft.md#lh-rb-08--scim-20-standard),
  [`LH-RB-09`](../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard),
  [`LH-RB-11`](../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele),
  [`LH-RB-16`](../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff),
  [`LH-QA-07`](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)) einen Träger, der sie liest, oder die Zeile
  „ohne Befund“ wird vor ihrer Nennung als Deckung nicht mehr gezählt.
- A-2: Für V-3 gibt es keinen Träger in `open/`; die Wahl ist ein Slice oder die ausdrückliche Entscheidung, den Hinweis
  der Anleitung offen zu lassen.
- A-3: Ob das Ungeprüfte aus V-6 (zwölf Pflichtfall-Reihen) einen Slice bekommt, ist offen; der Leitfaden kennt keinen
  Folgelauf.

## Nicht geprüft

- `make gates` des 2026-11-30 (V-4); die Zählregel hinter „rund 9334 Zeilen“ (Plan §4).
- Jedes einzelne Finding des Berichts auf Richtigkeit seiner Aussage: geprüft sind die Anker (41 Zitate), sechs
  Sachaussagen und die drei HIGH am heutigen Stand; die MEDIUM, LOW und INFO sind nicht einzeln gegen Spezifikation oder
  Lastenheft gelesen.
- Ob die Einordnung der Kategorie (HIGH, MEDIUM) dem Leitfaden entspricht; das ist Sache des Reviewers.
- Die Güte der Entscheidungen in slice-031 und die Nachschau selbst (nur ihre Wirkung auf die drei HIGH).
- Ob X-1 inhaltlich noch zutrifft: Hier ist festgestellt, dass der Anker unverändert ist und kein Slice ihn trägt,
  nicht, ob die Anleitung heute die Rechte der Auslösenden nennen müsste.
- Kein Docker, kein Durchstich (der Slice ändert keine Datei außerhalb von `docs/`).
- ADRs und die Belege unter `docs/plan/adr/belege/`: für diesen Slice nicht gefordert.

## Offen bis Closure

Nicht zutreffend: Der Slice liegt in `done/`, seine Welle ist geschlossen und archiviert. Was dieser Bericht ändert: Er
hält für die Akte fest, dass die Verifikation nachgeholt ist (V-1) und was sie fand. Eine Änderung an Plan, DoD,
Register oder Spec nimmt dieser Bericht nicht vor.
