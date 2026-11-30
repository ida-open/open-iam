# Slice slice-016-review-lieferung-nachweis: Review: Lieferung und Nachweis

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-009-spec-review.

**Bezug:** [LH-FA-13](../../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling),
[LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[LH-FA-18](../../../../spec/lastenheft.md#lh-fa-18--sbom-pro-veröffentlichtem-framework-artefakt-und-release),
[LH-FA-19](../../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[LH-FA-23](../../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
[LH-FA-26](../../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen).

**Berührte Spec-Stellen:** die Abschnitte von `spec/specification.md` und `spec/architecture.md`, die die
Rückverfolgbarkeit der
Spezifikation den Anforderungen aus §Bezug zuordnet.

**Verantwortlich:** Claude Code (Zweig `slice-016`)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Anforderungen aus §Bezug samt ihren Stellen in Spezifikation und Sicht sind einmal geprüft; der Bericht
nennt Befunde und Ungeprüftes.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Korrekturen an `spec/`, ADRs oder Anleitungen — Gegenstand von `slice-031`; so lassen sich die Prüfungen
  gleichzeitig führen.

- Anforderungen anderer Gebiete — eigene Slices der Welle.
- Neue Messungen an Zielsystemen oder Werkzeugen — sie gehören in den Slice, der das Teil baut.
- Neue Zusagen und Funktionen — ein Review prüft den Bestand.
- Die Gegenstände von `slice-006` bis `slice-010` — sie bleiben in `open/`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein Bericht unter `docs/reviews/` führt zu jeder Anforderung aus §Bezug einen Befund oder Negativbefund und
      nennt, was ungeprüft blieb.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Für diesen
      Slice ist es der Bericht aus dem ersten Punkt; ein zweites volles Review gibt es nicht.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **ohne** Wellen-Betrieb hier
      geprüft, im Repo **mit** Wellen von der nächsten Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/reviews/<Datum>-slice-016.md` | neu | Bericht nach der Vorlage des Review-Berichts |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-011-review-leitfaden-spec` liegt in `done/`.

**Budget:** Gebiet rund 3923 Zeilen; Aufwand 31 Agentenminuten; erwartet rund 5 HIGH.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): entfällt; Ungeprüftes nennt der Bericht.
- `in-progress` → `open` (blockiert — Carveout?): Der Prüfstand ändert sich während des Laufs.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Gebiet ist für einen Review-Lauf zu groß; Befunde bleiben unentdeckt. — **Ausgang:** weiter offen: →
  `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Ein Lauf, gleichzeitig mit drei weiteren: 14 HIGH (einen führt slice-005, zwei außerhalb
  des Gebiets), 10 MEDIUM, 5 LOW, 3 INFO. Jede Kennung aus §Bezug steht im Bericht (mechanisch nachgezählt; ein
  eigener Verifikationslauf fand nicht statt).
- **Was ging anders als geplant:** Neun Spezifikationsabschnitte und die Bewertung der Bedrohungen blieben ungelesen;
  der Bericht nennt sie.
- **Aufwand und Ertrag:** 13 Agentenminuten gegen 31 je Gebiet für Prüfung und Korrektur; 14 HIGH gegen erwartete rund
  5.
- **Freigaben des Nutzers:** 2026-11-30: Zuschnitt als reiner Prüf-Slice mit festem Budget; Ablage der Berichte;
  Entscheidungen zu den HIGH (slice-031).
- **Verschobene Befunde:** HIGH gehen an slice-031; MEDIUM, LOW und INFO bleiben im Bericht, die Closure der Welle
  entscheidet.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: Gates prüfen weniger, als zugesagt ist, oder binden Genehmigung und
  Veröffentlichtes nicht (H-1 bis H-9, slice-031).
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-016.md` ergänzt in
  `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`, `BEO-ALL/zusage-ohne-prueffall` und
  `BEO-ALL/regel-verweist-auf-fehlende-zuordnung`; neu `BEO-ALL/zugesagte-grenze-als-verstellbarer-default`.
- **Folge-Slices:** slice-031; slice-005 (H-12).
- **Risiken aus §6:** weiter offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine Treffer.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
