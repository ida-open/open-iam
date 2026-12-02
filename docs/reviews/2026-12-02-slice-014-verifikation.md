# Verifikation slice-014: Review Identitäten und Governance — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§1,
§3, §6, §7) und die Spezifikation auf dem heutigen Stand von `main`, nicht gegen die Zusage im Plan. Der Slice liefert
keinen Code, sondern einen Spec-Review-Bericht; geprüft wird deshalb, ob der Bericht tut, was die DoD sagt, ob seine
Fundstellen stimmen, ob die HIGH behandelt sind und ob die Closure-Pflichten Belege haben.

**Gegenstand:** `slice-014-review-identitaeten-governance` aus `wave-009-spec-review`, geschlossen am 2026-11-30
(Plan-Stand `16fc373`, Move nach `done/` `9cf84e8`). Der Volltext von Plan und Bericht liegt im Archiv
`docs/plan/planning/done/wave-009-spec-review/archive.zip`; geprüft wurde eine entpackte, schreibgeschützte Kopie. Der
Bericht `docs/reviews/2026-11-30-slice-014.md` ist dort byte-gleich zum Commit `bd44583` (SHA-256 `b4faa04f…`). Eine
Implementer-Datei liegt nicht vor; die Behauptung sind die ausgefüllten DoD-Kästchen und §7 des Plans.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2 · Arbeitsbaum `verif-w009` auf `7b184e2`.

**Vorbehalt:** Nachverifikation am 2026-12-02 durch w2; w2 war an slice-014 nicht beteiligt (Verantwortlich laut Plan:
Claude Code, Zweig slice-014). Der Slice ist ohne eigenen Verifikationslauf geschlossen worden; §7 sagt das selbst.
Anlass ist die Forderung des Menschen vom 2026-12-02, die DoD nach dem Regelwerk der Verifier-Rolle zu prüfen.

**Eingang:**

- Plan `slice-014` (§1 bis §8) und Welle `wave-009-spec-review` im Archiv; Ergebnisnotiz
  `docs/plan/planning/done/wave-009-spec-review-results.md`
- Bericht `docs/reviews/2026-11-30-slice-014.md` (im Archiv; H-1 bis H-4, M-1 bis M-10, L-1, L-2, I-1, I-2)
- Plan `slice-031` (Korrekturen) und dessen Nachschau-Bericht `2026-11-30-slice-031-nachschau.md` im Archiv
- `spec/lastenheft.md`, `spec/specification.md`, `spec/architecture.md` auf dem heutigen Stand und, für den Vorzustand,
  auf `89afd60` (der Stand, den der Bericht als Gegenstand nennt)
- `.harness/skills/reviewer.md` §Spec-Review, [MR-005](../../harness/conventions/MR-005-spec-review.md),
  Beobachtungs-Register `docs/plan/planning/observations/`
- [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)

## Urteil

**Die Lieferung ist bestätigt, die Closure-Pflichten sind es mit Lücken, und `make gates` ist es nicht.**

Der Bericht tut, was der erste Liefer-Punkt der DoD sagt: Jede der dreizehn Kennungen aus §Bezug steht mit Befund oder
Negativbefund in der Tabelle „Je Kennung“, die Zahlen der Summary (4 HIGH, 10 MEDIUM, 2 LOW, 2 INFO) gleichen den
Tabellen, das Ungeprüfte ist benannt. Seine Fundstellen halten: Alle 18 wörtlichen Zitate der Spalte „Pfad“ stehen im
Stand `89afd60` genau einmal in der Spezifikation bzw. der Sicht, und jeder genannte `SPEC-*`-Abschnitt ist der, der den
Satz trägt (P3). Die drei HIGH, die ein Korrektur-Slice behandeln sollte, waren im Vorzustand real (P4) und sind heute
behoben, jeweils mit Spezifikationsstelle und Pflichtfall (P8). Das vierte, H-4, ist **offen**: Der Wortlaut ist
unverändert, `slice-009` führt es, hat aber keinen Verantwortlichen und keinen erfüllten Punkt (V-2).

Nicht bestätigt sind drei Behauptungen: `make gates` grün (kein Lauf, kein Beleg, V-1), „14 Agentenminuten“ (der Bericht
selbst sagt, sie seien nicht gemessen; V-4) und die drei Paarungen (Kästchen offen, keine Prüfung in der
Welle-Closure vermerkt; ich habe sie nachgeholt, V-3). Zwei Befunde betreffen das Ungeprüfte und die MEDIUM: Der Rest
des Gebiets, den der Bericht nicht gelesen hat, hat keinen Träger (V-5); die zehn MEDIUM stehen unverändert im Bestand
(V-6).

**Kein Befund blockiert die Closure im Sinne der DoD (kein HIGH).** Drei MEDIUM, drei LOW, vier INFO; die
Aufstellung steht unter §Befunde.

**Was die Selbstbestätigung wert war.** In allem, was zählbar oder auflösbar ist, hielt sie: Kennungen, Summary,
Fundstellen, Budget-Zahl 6663, Register-Verzeichnisse, Folge-Slices, Risiko-Ausgänge (formal). Ohne Beleg blieb, was nur
ein Lauf beweist (`make gates`) oder was der Bericht selbst verneint (Aufwand). Der Satz „ein eigener Verifikationslauf
fand nicht statt“ war ehrlich und hat genau die Lücken offen gelassen, die diese Verifikation fand (V-1, V-3, V-4);
seine Bestätigung „Jede Kennung aus §Bezug steht im Bericht (mechanisch nachgezählt)“ habe ich wiederholt und bestätigt.

## DoD je Punkt

| DoD-Punkt (Plan §2) | Urteil | Beleg |
|---|---|---|
| **1** Bericht unter `docs/reviews/`: je Kennung aus §Bezug Befund oder Negativbefund, nennt Ungeprüftes | bestätigt | P1: 13 von 13 Kennungen je einmal in „Je Kennung“ und im Kopf; zwei Zeilen ohne Befund ([LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)) tragen „Gelesen ohne weiteres Finding“; Summary 4/10/2/2 gleich Tabellen; Abschnitt „Ungeprüft“ mit sieben Punkten. P2: Bericht im Archiv gleich Commit `bd44583`. P3: 18 von 18 Zitaten gefunden, Abschnitt je Zitat stimmt. P5: Budget 6663 Zeilen nachgerechnet. Der Bericht liegt heute nicht unter `docs/reviews/`, sondern im Archiv der Welle; das ist die Ablage nach Modul 6 Schritt 4. |
| **2** `make gates` grün | **nicht bestätigt** | Weder §7 noch die Commits nennen einen Lauf; der Abschluss-Commit `16fc373` folgt dem Berichts-Commit `bd44583` nach 52 Sekunden. Beide Commits ändern allein Dateien unter `docs/`. Mein `make docs-check` auf dem heutigen Stand (P14) belegt nicht den Stand vom 2026-11-30. V-1 |
| **3** Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt, mit V-7 | Der Plan setzt diesen Punkt gleich dem ersten: Der Bericht ist das Review. Ein getrennter Implementer-Lauf existiert nicht, weil der Slice keine Spec ändert; „kein Self-Review“ trägt nur insofern, als der Bericht keine eigene Arbeit prüft. Der Bericht sagt selbst, er ersetze keine Verifikation |
| **4** Closure-Notiz mit Steering-Loop-Lerneintrag | bestätigt, mit V-3 | §7 trägt den Eintrag (benannte Spec-Lücke zu H-3) und die übrigen Zeilen der Vorlage. Der Eintrag nennt keine `LH-*`-Kennung, das Gegenstück der Spec-Lücke nach dem Regelwerk (V-3) |
| **5** Beobachtungs-Register fortgeschrieben | bestätigt | P11: `evidence/slice-014.md` liegt in `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` und `BEO-ALL/zusage-ohne-prueffall`, beide Verzeichnisse mit `observation.md` und `state.md`; Zähler 5× bzw. 6×, wie die Welle-Closure ihn nennt |
| **6** Jedes Risiko aus §6 trägt einen Ausgang | bestätigt in der Form, mit V-5 | Beide Risiken haben genau einen Ausgang (siehe §Risiken). Dass Risiko 1 eingetreten ist und als „weiter offen“ steht, ist V-5 |
| **7** Drei Paarungen getragen (Kästchen `[ ]`) | **offen** | Das Kästchen steht offen in einem Plan, der in `done/` liegt. Der Plan überlässt die Prüfung der nächsten Welle-Closure; deren Ergebnisnotiz nennt keine Paarungsprüfung (anders als die von `wave-001-geruest-und-gates`). Nachgeholt in P12; V-3 |

## HIGH des Berichts am heutigen Repo-Stand

Geprüft ist der Wortlaut auf `main`, nicht die Behauptung der Nachschau. Der Korrektur-Commit ist `35cdbff`
(`slice-031`); die Nachschau hat H-1 bis H-3 als „behoben“ und H-4 als „getragen“ gemeldet.

| HIGH | Vorzustand `89afd60` | Heutiger Stand | Urteil |
|---|---|---|---|
| H-1 Antragsfrist wirkt erst mit dem Lauf | `SPEC-310` Nr. 4 prüft Berechtigung, Existenz, Version, Zustand, Bedingung, Vier-Augen-Regel, nicht `dueAt`; `SPEC-315` Nr. 6 „Stand ohne Lauf“ nennt keine Anfragen | `SPEC-310` Nr. 4: „Zustand `REQUESTED` und `now` < `dueAt` (`ACCESS_REQUEST_STATE_INVALID`)“, mit Ausfall, Mandantensperre und `APPROVAL_LAPSED`; `SPEC-315` Nr. 6 letzter Satz nennt die Anfrage; [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) e) trägt „weder genehmigt noch abgelehnt“; Pflichtfall `GOV-E2E-004` fährt `APPROVE` und `REJECT` zu und nach `dueAt` vor dem Lauf | **behoben**, belegt |
| H-2 Ruhende Benennung am Angebot | `kind` ohne `OFFER_APPROVER` (0 Treffer); `SPEC-425` Nr. 3 a) „gelten wie bei Rollen“ | `OFFER_APPROVER` in der Kind-Menge von `SPEC-340`, `SPEC-423` Nr. 1 c), Zuordnung nach `SPEC-346` Nr. 9 und Angebotsänderung schreiben Ruheeinträge; `SPEC-310` Nr. 4 a) „ruhende Benennung des Angebots bestimmt nicht“; Pflichtfall `GOV-E2E-043` | **behoben**, belegt |
| H-3 Audit-Liste kürzer als die Kriterien | `SPEC-314` Nr. 4 a) ohne `ROLE_APPROVAL_REQUIRED`, `CAMPAIGN_INVALID`, `ACCESS_OFFER_IN_USE`, `UNIQUENESS_VIOLATED` | alle vier stehen in `SPEC-314` Nr. 4 a); `GOV-E2E-010` und `IDN-E2E-015` nennen `CAMPAIGN_INVALID`, `GOV-E2E-029` die beiden Angebots-Codes, `GOV-E2E-042` `ROLE_APPROVAL_REQUIRED`, je mit „auditiert“ | **behoben**, belegt |
| H-4 Gelöschte Identität bei anderem Korrelationsmerkmal | [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) „Kein Lauf legt sie neu an“; `SPEC-362` Nr. 3 letzter Satz nimmt die Quelle aus; `SPEC-356` Nr. 3 f) sperrt den Wechsel allein bei „Verknüpfungen oder Sperren“ | **unverändert**: dieselben drei Stellen im selben Wortlaut; `THR-043` führt `SEC-43` weiter ohne diese Grenze | **offen**, Träger `slice-009` (V-2) |

Die Behebung stammt für H-1 bis H-3 aus einem Commit (`35cdbff`, `git log -S` auf `now` < `dueAt`, `OFFER_APPROVER`,
dem Satz zu `UNIQUENESS_VIOLATED` und dem Satz im Lastenheft). Die Nachschau hat diese Stellen gelesen; ich habe sie auf
`main` gegen den heutigen Wortlaut gehalten, nicht gegen ihre Tabelle. Bewusstes Brechen im Sinn von Modul 11 gilt nur
für Testbehauptungen; der Slice hat keine. Das Gegenstück ist hier der reale Vorzustand: Jede der drei Lücken ist im
Stand `89afd60` nachgestellt (P4), die Befunde sind also nicht erfunden.

## Risiken aus §6 und ihr Ausgang in §7

| Risiko (Plan §6) | Ausgang im Plan | Prüfung | Urteil |
|---|---|---|---|
| Gebiet für einen Lauf zu groß, Befunde bleiben unentdeckt | weiter offen → `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` | Verzeichnis und `evidence/slice-014.md` liegen; der Bericht belegt den Eintritt („Teile … ungelesen“, 6663 Zeilen bei 3000 als später gesetzter Grenze) | formal getragen; der Ausgang beschreibt den Eintritt als „weiter offen“, V-5 |
| HIGH `F2-X-1` des Folgelaufs zu `slice-013` ist als H-4 bestätigt | eingetreten: slice-009 | `F2-X-1` (HIGH) steht im Folgelauf-Bericht zu `slice-013`; `slice-009` liegt in `open/` und führt `THR-043` | getragen; der Nehmer hat keinen Verantwortlichen (V-2) |

§7 trägt beide mit „eines weiter offen, eines eingetreten“. Das stimmt mit §6 überein.

## Closure-Pflichten: Register, Paarungen, Anker

- **Register:** die zwei Verzeichnisse liegen, je mit Beleg `slice-014`; `evidence/slice-014.md` sagt in `zusage-ohne-
  prueffall` „Zusagen zu Fristen und Maskierung hatten keinen Prüffall“, was H-1 und M-2, M-5 des Berichts deckt. Die
  Beobachtung aus §8, `BEO-ALL/urheberregeln-oeffnen-ketten`, liegt (heute 2×: `slice-002`, `slice-013`).
- **Paarungen (P12, nachgeholt):** (a) Anker: §7 trägt kein `liegt in`; der Eintrag ist eine benannte Spec-Lücke und
  nimmt ohne Feld teil, sein Gegenstück ist die `LH-*`-Kennung, und die fehlt (V-3). Die vier Anker der Welle-Closure
  (`.harness/skills/reviewer.md` §Spec-Review) lösen auf und tragen `seit wave-009-spec-review`. (b) Folge-Slice:
  `slice-031` (Stub in `done/`) und `slice-009` (`open/`) existieren. (c) Register: beide in §6 und §7 genannten
  Beobachtungen existieren mit Beleg. - **Art der Änderung:** Beide Commits des Slice (`bd44583`, `16fc373`) berühren
  allein `docs/`; ein Beleg der drei Durchstich-Targets ist nach dem Verifier-Typ dieses Repos nicht verlangt.

## Befunde

| ID | Kategorie | Befund |
|---|---|---|
| V-1 | MEDIUM | `make gates` grün steht ohne Beleg (kein Lauf, kein Hash, keine Zeit in §7 oder im Commit); Details unten |
| V-2 | MEDIUM | H-4 ist offen; der Träger `slice-009` ist nicht begonnen und nennt `SPEC-356` nicht |
| V-3 | LOW | Paarungen: Kästchen offen in `done/`, keine Prüfung vermerkt; der Spec-Lücken-Eintrag trägt keine `LH-*`-Kennung |
| V-4 | LOW | „14 Agentenminuten gegen 53“ widerspricht dem Bericht („nicht gemessen“) und vergleicht mit der falschen Hälfte |
| V-5 | MEDIUM | Der ungelesene Rest des Gebiets hat keinen Träger; Risiko 1 steht auf „weiter offen“, obwohl es eingetreten ist |
| V-6 | LOW | Zehn MEDIUM, zwei LOW, zwei INFO stehen im Bestand unverändert; kein Slice trägt sie, darunter ein Widerspruch (M-3) |
| V-7 | INFO | Review-Punkt der DoD ist mit Punkt 1 identisch; die Trennung der Rollen ist nicht zeigbar |
| V-8 | INFO | „Gelesen“ je SPEC-Abschnitt ist nicht auditierbar: 46 von 71 zugeordneten Abschnitten kommen im Bericht nicht vor |
| V-9 | INFO | Zusage aus §8 an die Nachschau („prüft … auf geöffnete Ketten“) steht in keinem Plan und keinem Bericht |
| V-10 | INFO | Prüffragen P2 und P3 stehen im Bericht „ohne Befund“; dazu ist hier nichts nachgeprüft |

**V-1 (MEDIUM): `make gates` ohne Beleg.** Eine Behauptung ohne Bestätigung, die Klasse, für die es diese Rolle gibt.
Der Slice ändert allein Markdown unter `docs/`; ein rotes Gate ist unwahrscheinlich, aber nicht belegt. Die
Ergebnisnotiz der Welle nennt „`make gates` grün“ für den Stand `f4719cb`, das ist ein Anker der Welle, nicht der
Berichts-Commit. Ich habe auf Auftrag keinen Gate-Lauf gefahren; belegt ist allein `make docs-check` auf dem heutigen
Stand (P14), ohne die Aussage über den Stand von 2026-11-30.

**V-2 (MEDIUM): H-4 offen.** `slice-009` (Welle: ohne, `Verantwortlich: —`, §7 „Offen.“, jedes DoD-Kästchen leer)
nennt den Kern, „eine Quelle mit anderem Korrelationsmerkmal erkennt gelöschte Identitäten nicht und legt sie neu an
(`THR-043`)“, und führt unter „Berührte Spec-Stellen“ `SPEC-361`, `SPEC-362` und `SPEC-365`, nicht `SPEC-356`. Die
zweite Hälfte von H-4 ist der Wechsel des Merkmals nach `SPEC-356` Nr. 3 f), der Sperrvermerke nicht nennt. Ob §1 von
`slice-009` ihn deckt, ist Auslegung; eine Adresse hat er nicht. Der Wortlaut in
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) („Kein Lauf legt sie
neu an“) gilt unterdessen als Zusage ohne die Grenze. Das erfüllt das Ziel der Welle (ein offenes HIGH führt ein Slice
in `open/`), nicht den Zweck des Befunds.

**V-3 (LOW): Paarungen.** Der Plan lässt das Kästchen offen und verweist auf die nächste Welle-Closure. Die
Ergebnisnotiz von `wave-009-spec-review` hat keinen Absatz zu den Paarungen. Das Ergebnis der Prüfung ist oben unter
„Closure-Pflichten“; es ist grün bis auf eine Form: Der Eintrag „Benannte Spec-Lücke: Die Liste der erfassten
Abweisungen ist kürzer als die Akzeptanzkriterien …“ nennt `H-3` und `slice-031`, aber keine der Kennungen
([LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)), die laut Regelwerk das
Gegenstück einer Spec-Lücke ist. Die Lücke selbst ist durch `35cdbff` geschlossen.

**V-4 (LOW): Aufwand.** §7 schreibt „14 Agentenminuten gegen 53 je Gebiet für Prüfung und Korrektur“. Der Bericht
schreibt „Die Agentenminuten hat der Lauf nicht gemessen“; im Repo steht keine Quelle der 14. Die 53 sind das
Gesamtbudget (6663 × 8 / 1000 = 53,3, P5), von dem `slice-031` laut seinem Plan „die zweite Hälfte“ trägt; ein
Prüf-Slice misst gegen die erste. Die vier Zahlen der Prüf-Slices (14, 15, 13, 14) ergeben 56, die Ergebnisnotiz der
Welle rechnet mit 53 (124 minus 71 für `slice-031`). Der Ertrag (4 HIGH gegen rund 9) ist dagegen belegt.

**V-5 (MEDIUM): ungelesener Rest ohne Träger.** Der Bericht nennt unter „Ungeprüft“ unter anderem `SPEC-333`,
`SPEC-343`, `SPEC-334`, `SPEC-380` (nicht gelesen), die Fehlercode-Tabellen `SPEC-120`, `SPEC-129`, `SPEC-318`,
`SPEC-345`, `SPEC-368` (stichprobenweise) und ADR-Alternativen und -Fitness-Functions. Keine dieser Kennungen steht in
einem Plan unter `open/` oder `in-progress/` (Suche je Kennung: 0 Treffer). Das Ziel der Welle, jede Anforderung samt
ihren zugeordneten Stellen einmal zu prüfen, ist für diese Teile nicht erreicht; die Closure-Notiz nennt die Lücke
(„nennt Ungelesenes“), sagt aber nicht, wer sie schließt. Die Regel „Gebiet über 3.000 Zeilen wird geteilt“ (verkörpert
im Reviewer-Leitfaden) verhindert eine Wiederholung, schließt diesen Rest nicht. Der Risiko-Ausgang „weiter offen →
Register“ ist formal zulässig; das Risiko ist aber eingetreten, und ein eingetretenes Risiko nennt nach Modul 5 den
Nehmer.

**V-6 (LOW): die übrigen Befunde.** Die Closure der Welle ordnet M-1 bis M-10 „für den Bau“ zu und gibt ihnen keinen
Slice. Ich habe zwölf Zitate der Spalte „Pfad“ (M-1, M-2, M-3, M-5 bis M-10, I-2, L-1, L-2) gegen `main` gehalten:
alle stehen im selben Wortlaut. M-3 ist ein Widerspruch zum Lastenheft, kein Mangel an Prüfung:
[LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) („Principal mit Dienstidentität“)
verlangt für eine Kampagne mit einer Dienstidentität als Prüfendem eine Zugriffsverweigerungs-Fehlerkennung, `SPEC-312`
Nr. 2 a) liefert `CAMPAIGN_INVALID`. Nach der Konfliktregel gilt das Lastenheft; die Entscheidung bleibt trotzdem
dem Bau überlassen. Bei M-4 und M-8 habe ich zusätzlich nachgesehen, ob ein Pflichtfall die Lücke füllt:
`GOV-E2E-012` prüft allein Pseudonyme, `GOV-E2E-038` die Freigabe gleichzeitig mit einer Sperre; die Lücken bestehen.

**V-7 (INFO): Review gleich Bericht.** Die DoD zählt den Bericht zweimal (Punkt 1 und 3). Dass der Slice „kein
Self-Review“ sei, ist trivial erfüllt, weil nichts Eigenes geprüft wird. Die Frische des Kontexts („Ein Lauf in frischem
Kontext“, Leitfaden) ist weder im Bericht noch im Plan belegt; der Bericht nennt Modell und Stand, keinen Lauf.

**V-8 (INFO): Lesenachweis.** `SPEC-280` ordnet den dreizehn Kennungen 71 `SPEC-*`-Abschnitte zu (dazu zwölf
`LH-FA-NN.a`, zusammen mit den Lastenheft-Abschnitten 6663 Zeilen). Der Bericht nennt 25 davon beim Namen; „Je Kennung“
führt Themen, keine Abschnitte. Welche der übrigen 46 gelesen sind, ist Zusage, nicht Beleg. Das widerlegt nichts;
es erklärt, warum ich die Vollständigkeit der Prüfung nicht bestätige (siehe „Nicht geprüft“).

**V-9 (INFO): Zusage an die Nachschau.** §8 von `slice-014` hält fest, dass die Nachschau Korrekturen an Regeln zu
auslösenden Personen „auf geöffnete Ketten“ prüft. `slice-031` (§1, §3, §8) und der Nachschau-Bericht enthalten weder
„Ketten“ noch „Urheber“; die Beobachtung steht auf „offen“. Ob die Korrekturen von `35cdbff` solche Regeln berührten,
habe ich nicht untersucht.

**V-10 (INFO): P2 und P3.** Der Bericht führt beide Prüffragen „ohne Befund“. Ich habe weder Belege unter
`docs/plan/adr/belege/` noch Lastenheft-Abschnitte auf Begründungen und Szenarien durchsucht.

## Sensoren und Proben

Alle Läufe im Arbeitsbaum `verif-w009`, Stand `7b184e2`. Der Vorzustand stammt aus `git show 89afd60:spec/…`. Es wurde
nichts geändert außer dieser Datei; kein Gate-Lauf, kein Container (Auftrag).

| Probe | Erwartet | Ergebnis |
|---|---|---|
| P1 Zählung: dreizehn Kennungen aus Plan §Bezug gegen den Bericht; Zeilen der Tabellen gegen Summary | 13 von 13; 4/10/2/2 | je Kennung eine Zeile in „Je Kennung“ und im Kopf; 4 H, 10 M, 2 L, 2 I; Zuordnung Finding→Kennung zwischen den Tabellen stimmig; „Je Prüffrage“ stimmt zu den Quellenspalten (P1: H-1 bis H-4, M-2, M-3, L-1; P4: H-1, H-2, M-1, M-4 bis M-9; P5: M-10, I-2) |
| P2 Hash: Bericht und Plan im Archiv der Welle | gleich dem Commit | Bericht `b4faa04f…` gleich `git show bd44583:docs/reviews/2026-11-30-slice-014.md`; Plan im Archiv gleich der entpackten Kopie |
| P3 Fundstellen: die 18 Zitate der Spalte „Pfad“ gegen `89afd60:spec/specification.md` und `spec/architecture.md` (Leerraum normiert); Abschnitt je Zitat | je genau 1 Treffer im genannten Abschnitt | 18 von 18, je 1 Treffer; Abschnitt gleich dem genannten bei H-1 (`SPEC-310`), H-2 (`SPEC-340`), M-2 (`SPEC-363`), M-3 (`SPEC-312`), M-6 (`SPEC-361`), M-7 (`SPEC-125`), M-8 (`SPEC-308`), M-9 (`SPEC-224`), M-10 (`SPEC-311`), H-3 (`SPEC-314`), H-4 (`SPEC-362`); M-1 steht in `SPEC-359` und nennt `SPEC-461`, M-4 steht in `SPEC-313` und nennt `SPEC-126` |
| P4 Inhalt der HIGH im Vorzustand | Lücke vorhanden | H-1: `SPEC-310` Nr. 4 ohne `dueAt`, `SPEC-315` Nr. 6 ohne Anfragen; H-2: `OFFER_APPROVER` 0 Treffer, `SPEC-425` Nr. 3 a) „wie bei Rollen“; H-3: Liste ohne vier Codes; H-4: Satz in [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i), `SPEC-362` Nr. 3, `SPEC-356` Nr. 3 f) wortgleich zum Befund |
| P5 Budget: Zeilen der Lastenheft-Abschnitte der 13 Kennungen plus der von `SPEC-280` zugeordneten Abschnitte in `89afd60` | 6663 | 1670 + 4993 = 6663; 8 Minuten je 1000 Zeilen = 53,3; 1,3 HIGH je 1000 Zeilen = 8,7 („rund 9“) |
| P6 Buchstaben-Verweise des Berichts im Lastenheft in `89afd60` | 16 lösen auf | 16 von 16 ([LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) e) und i); [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) c) bis e); [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c), h), i), l); [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e); [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) e); [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f); [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c), d); [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) c); [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b)) |
| P7 Genannte Pflichtfälle in `89afd60` | alle vorhanden | `GOV-E2E-042`, `IDN-E2E-015`, `GOV-E2E-029`, `GOV-E2E-012`, `BES-E2E-005`, `BES-E2E-010`, `QUE-E2E-016`, `QUE-E2E-020` je 1 Zeile |
| P8 HIGH auf `main` (siehe Tabelle oben) | H-1 bis H-3 behoben | Wortlaut der Spezifikation, Pflichtfälle `GOV-E2E-004`, `-010`, `-029`, `-042`, `-043`, `IDN-E2E-015`; Satz in [LH-FA-39](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) e); `git log -S` nennt `35cdbff` für alle vier Stellen |
| P9 M-4, M-8: Pflichtfall mit `identityAttributes` bzw. Freigabe gleichzeitig mit Zuweisung | keiner (Befund hält) | `GOV-E2E-012` prüft Pseudonyme; kein Pflichtfall nennt `identityAttributes`; `assignmentRevision` in keinem Pflichtfall; `GOV-E2E-038` allein mit Sperre |
| P10 Zwölf Zitate zu M, L, I auf `main` | im Wortlaut vorhanden | 12 von 12 genau einmal; `SPEC-312` Nr. 2 führt weiter a), c), b); das Diagramm führt weiter `ARC-076, ARC-077, ARC-091, ARC-092` |
| P11 Register: Verzeichnis, `state.md`, `evidence/slice-014.md`, Zähler | liegt | beide Beobachtungen mit `slice-014` und Fund; `gebiet-fuer-einen-lauf-zu-gross` 5 Belege (`slice-013` bis `slice-017`), `zusage-ohne-prueffall` 6 (`slice-012` bis `slice-017`), gleich den Zahlen der Welle-Closure |
| P12 Paarungen (a) bis (c) für `slice-014` | grün | (a) kein `liegt in`, Spec-Lücke ohne `LH-*`; vier Anker der Welle lösen auf; (b) `slice-031`, `slice-009` existieren; (c) beide Beobachtungen existieren mit Beleg |
| P13 Dateien der Commits `bd44583`, `16fc373` außerhalb `docs/` | keine | keine; Durchstich-Beleg nicht verlangt |
| P14 `make docs-check` mit diesem Bericht | kein Befund zu dieser Datei | 0 Befunde zu dieser Datei nach dem Umbruch (zuvor 4 Zeilen über 120 Zeichen und eine Kennung ohne Link, behoben). Der Gesamtlauf meldete zugleich Befunde in der Datei eines anderen Verifiers im selben Arbeitsbaum (zwei ADR-Kennungen ohne Link), nicht in dieser |

## Nicht geprüft

- `make gates` zum Stand des Abschluss-Commits: kein Lauf, auf Auftrag. Der Gate-Lauf der Welle (`f4719cb`) ist nicht
  der des Slice.
- Ob die Spezifikationsabschnitte, die der Bericht „gelesen“ nennt, gelesen wurden (V-8), und die Prüffragen P2 und P3
  (V-10). Ebenso die Güte der Klassifikation (HIGH gegen MEDIUM); stichprobenweise passte sie zur Anker-Liste des
  Leitfadens.
- Die MEDIUM-Befunde M-1, M-2, M-5, M-6, M-7, M-9, M-10 und die INFO inhaltlich über den Wortlaut hinaus: Ich habe den
  Wortlaut an der Fundstelle bestätigt, nicht jede Behauptung über die Wirkung („kein Pflichtfall prüft …“) durch eine
  Suche in allen Fallzeilen ersetzt; gesucht habe ich bei M-4, M-7, M-8, M-9.
- Ob die Nachschau-Aussagen zu H-1 bis H-3 auch in der Sicht und in `docs/user/` durchgezogen sind; ich habe
  Spezifikation, Lastenheft und Pflichtfälle gelesen.
- Welche Stände die Entscheidungen des Nutzers vom 2026-11-30 haben; die „Freigaben des Nutzers“ in §7 sind eine
  Behauptung des Plans.
- Die Messung der Agentenminuten (V-4) und die Frage, ob der Bericht-Lauf in frischem Kontext lief (V-7).
