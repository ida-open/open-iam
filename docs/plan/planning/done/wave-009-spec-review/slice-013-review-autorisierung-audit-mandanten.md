# Slice slice-013-review-autorisierung-audit-mandanten: Review: Autorisierung, Audit, Mandanten und Pseudonymisierung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-009-spec-review.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).

**Berührte Spec-Stellen:** die Abschnitte von `spec/specification.md` und `spec/architecture.md`, die die
Rückverfolgbarkeit der
Spezifikation den Anforderungen aus §Bezug zuordnet.

**Verantwortlich:** Claude Code (Zweig `main`)

**Autor:** Claude Code. **Datum:** 2026-11-29.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Anforderungen aus §Bezug samt ihren Stellen in Spezifikation und Sicht sind einmal geprüft, und kein
HIGH ist offen,
das nicht ein Slice in `open/` führt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Anforderungen anderer Gebiete — eigene Slices der Welle.
- Neue Messungen an Zielsystemen oder Werkzeugen — sie gehören in den Slice, der das Teil baut. Abweichung: Die Messung
  der Signaturschlüssel zweier Aussteller (`docs/plan/adr/belege/0029/`) fiel trotz dieses Ausschlusses und des
  Ausschlusses der Welle an; der Nutzer hat sie danach bestätigt.
- Neue Zusagen und Funktionen — ein Review prüft den Bestand. Abweichung auf Weisung des Nutzers: Seine Entscheidungen
  zu den Befunden schärfen Zusagen und ergänzen Operationen und Ports (§3); weitere Festlegungen der Korrekturen sind
  in den Berichten an den Nutzer als zu bestätigen genannt.
- Die Gegenstände von `slice-006` bis `slice-010` — sie bleiben in `open/`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Ein Bericht unter `docs/reviews/` führt zu jeder Anforderung aus §Bezug einen Befund oder Negativbefund.
- [x] Jedes HIGH ist behoben oder wird von einem Slice in `open/` außerhalb der Welle geführt;
      jedes MEDIUM ist behoben oder in der Closure-Notiz
      begründet verschoben, mit Slice in `open/`.
- [x] Der Bericht der Nachschau allein der behobenen Stellen liegt unter `docs/reviews/`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8). Für diesen
      Slice ist es der Bericht aus dem ersten Punkt; ein zweites volles Review gibt es nicht.
- [x] Doku-Update in `docs/user/`, falls eine Korrektur ein dort beschriebenes Verhalten berührt.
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
| `docs/reviews/<Datum>-slice-013.md` | neu | Bericht nach der Vorlage des Review-Berichts |
| `spec/` | update | allein Stellen mit HIGH oder MEDIUM |
| `docs/plan/adr/`, `docs/user/` | update | allein, soweit eine Korrektur in `spec/` sie berührt |
| `docs/plan/planning/open/` | neu / update | verschobene Befunde |

Kein Code, keine Testdatei; geprüft wird mit `make gates`.

**Korrektur nach Review und Folgelauf.** Behoben werden alle HIGH und alle MEDIUM des Gebiets; LOW und INFO bleiben in
den Berichten, die Berichte bleiben unverändert. Entscheidungen des Nutzers liegen zu H-2, H-3, H-4, H-7, F2-H-1,
F2-H-2 und F2-H-3 vor. Soweit sie Zusagen schärfen oder eine Operation an einem Port ergänzen, weicht das von §1
(„Neue Zusagen und Funktionen“) auf Weisung des Nutzers ab. Der Slice wird nicht geteilt: ADRs und Belege sind Eingang,
nicht Gegenstand.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` (0.87.0) | update | H-2, H-3, H-4, M-8, F2-H-1 bis F2-H-3, H-6, F2-M-1; allein, was zugesagt ist |
| `spec/specification.md` | update | H-1 bis H-8, M-1 bis M-9, F2-H-1 bis F2-H-3, F2-M-1, F2-M-2; Pflichtfälle zu M-10 bis M-15 und F2-M-3 bis F2-M-9; Historie |
| `spec/architecture.md` | update | M-1 und die Abläufe, Ports und Invarianten, die die Korrekturen ändern |
| `docs/plan/adr/` | update | ADRs im Status `Proposed`: der geänderte Stand; 0027 und 0029 tragen zudem neue Entscheidungsinhalte |
| `docs/user/`, `docs/referenzanwendung/` | update | allein, wo sich beschriebenes Verhalten ändert |
| `docs/plan/planning/open/slice-014…`, `slice-017…` | update | §6: F2-X-1 und F2-X-2 (Leitfaden, Spec-Review „Ende“ Nr. 6) |

**Wege der Korrektur** (Details stehen in der Spezifikation, nicht hier):

1. Werte, an denen eine Zusage hängt, sind fest: Online-Aufbewahrung, Uhrzeittoleranz, JWKS-Werte (H-1, M-3).
2. Entfernen einer Audit-Kette und globale TLS-Abweichungen stehen im Audit der Installation (H-2, M-6).
3. Pseudonymisierungsschlüssel: Port nennt den Bestand und vernichtet; Suchschlüssel des Tresors je lesbarem Schlüssel
   (H-3, H-5, H-6).
4. Wiedergekehrter gelöschter Mandant: dauerhaft gesperrt bis zum Entfernen, mit Signal (H-4).
5. Suchwert allein im Anfragerumpf; vorgeschlagene Werte pseudonymisierter Attribute erreichen die Policy nicht
   (H-7, H-8).
6. Kennungsbildende Felder aus pseudonymisierten Attributen werden abgewiesen (F2-H-1).
7. Jede Anfrage braucht Zustimmende; beim Entzug zählt die antragstellende Person (F2-H-2, F2-H-3).

**Prüfung:** je Zusage ein Pflichtfall mit Eintreten und Verbot; `make gates` und `make doc-trace`; danach eigene
Durchsicht auf Widersprüche, Sperrreihenfolge und Aussperrungen.

**Nachtrag, drei Entscheidungen des Nutzers (A bis C).** Sie ändern Zusagen und weichen auf Weisung von §1 ab. C ersetzt
die in H-1 gewählte feste Online-Aufbewahrung; A ersetzt die in M-9 benannte Grenze „ohne Abweichung“.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` | update | A: [`LH-FA-24`](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) neue Nummer und Kriterien; B: [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Ausnahmen; C: [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) b), [`LH-QA-13`](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) e), Kriterien; eigene Historienzeile |
| `spec/specification.md`, `spec/architecture.md` | update | A: Mindestlänge je Aussteller, Audit, Bericht, Abgleich, Pflichtfall; C: Default mit Untergrenze; Historie |
| `docs/plan/adr/` 0023, 0029, 0030 | update | geltender Stand; 0029 nennt den Beleg P1; `docs/plan/adr/belege/0029/` ist in diesem Slice neu entstanden (Messung, siehe §1) |
| `docs/user/` | update | OIDC-Konfiguration, TLS-Seite, Audit-Betrieb, Pseudonymisierung |

**Prüfung:** A je ein Pflichtfall zu Voreinstellung, Abweichung und Untergrenze; C zu Verlängerung und Untergrenze;
`make gates` und `make doc-trace`.

**Zweite Korrektur nach der Nachschau** (`docs/reviews/2026-11-30-slice-013-nachschau.md`): NS-H-1 und NS-M-1 bis
NS-M-6; LOW und INFO bleiben. Entscheidungen des Nutzers zu NS-H-1 (Voraussetzung für neue Schlüssel) und NS-M-5
(Abweisung am Aussteller im Audit der Installation).

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` | update | NS-H-1: [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Voraussetzung und Kriterien; NS-M-5: [`LH-FA-36`](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar |
| `spec/specification.md`, `spec/architecture.md` | update | alle sieben Befunde samt Pflichtfällen |
| `docs/plan/adr/0027…`, `docs/user/` | update | allein, soweit der beschriebene Stand sich ändert |

**Wege:** Der erfasste Schlüsselstand wächst nur; `REKEY_VAULT` entfernt allein Suchschlüssel vernichteter Schlüssel
und läuft nur mit dem erfassten aktiven Schlüssel; Abstand mit Obergrenze; Absenkungen als Datensatz der Installation
über den Vertrag der Initialisierung; `AttributeQuery` nennt, ob die Adresse Werte trug; neuer Driving Port für die
Abweisung am Aussteller; Entzug vor der Abweisung.

**Dritte Korrektur nach der Nachschau 2** (`docs/reviews/2026-11-30-slice-013-nachschau-2.md`): allein NS2-H-1.
NS2-M-1 bis NS2-M-3 führt `slice-028`; LOW bleiben, den Tippfehler NS2-L-2 berichtigt dieser Lauf.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` | update | [`LH-FA-33`](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) und Kriterien zur Verschlüsselung allein unter dem erfassten Schlüssel; NS2-L-2 |
| `spec/specification.md`, `spec/architecture.md` | update | Siegeln allein unter dem erfassten Schlüssel, Vernichtungsbedingung, Pflichtfall `PSEUDO-E2E-017` |
| `docs/plan/adr/0027…` | update | geltender Stand samt der neuen Entscheidung zum Siegelschlüssel |
| `docs/user/pseudonymisierung.md`, `docs/user/eigenen-adapter-schreiben.md` | update | geltender Stand |
| `docs/plan/planning/open/slice-028…` | neu | NS2-M-1 bis NS2-M-3 |
| `docs/plan/planning/open/slice-029…` | neu | NS3-M-1 und NS3-M-2 der Nachschau 3 |

**Weg:** Eine Zeile je Mandant hält den erfassten Siegelschlüssel; jede Transaktion, die einen Eintrag anlegt, nutzt
oder neu siegelt, sperrt sie geteilt, der Abgleich ändert sie ausschließlich. Ein wiederverwendeter Eintrag unter
anderem Schlüssel wird dabei neu gesiegelt.

**Vierte Korrektur nach der Verifikation**
(`docs/reviews/2026-11-30-slice-013-review-autorisierung-audit-mandanten-verifikation.md`). Zwei Entscheidungen des
Nutzers (V-2 und Anheben der Mindestlänge) und V-5 bis V-7; die Messung nach V-1 hat der Nutzer bestätigt (§1).

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/user/pseudonymisierung.md` | update | V-2: der alte Tresorschlüssel bleibt, bis der Wechsel nachweisbar ist; der Nachweis bleibt `slice-029` |
| `spec/lastenheft.md` | update | [`LH-FA-24`](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) und Kriterien: auf 2048 bis 4096 einstellbar; [`LH-FA-06`](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), Glossar, Historie |
| `spec/specification.md`, `spec/architecture.md` | update | Anheben samt Audit, Bericht, Wirkung und Pflichtfall; V-6, V-7; Historie |
| `docs/plan/adr/0029…`, `docs/user/` | update | Entscheidung zum Anheben, Anleitung |

**Fünfte Korrektur nach der Nachschau 4** (`docs/reviews/2026-11-30-slice-013-nachschau-4.md`): allein NS4-H-1, nach
Entscheidung des Nutzers fail closed in beide Richtungen. Eine nicht erfasste Abweichung lässt kein Token des
Ausstellers zu.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` | update | [`LH-FA-24`](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) i) und Kriterium |
| `spec/specification.md`, `spec/architecture.md` | update | `SPEC-480` Nr. 6 d), `SPEC-497`, `SEC-82` samt Fällen ohne Aussperrung; `ARC-055` |
| `docs/plan/adr/0029…`, `docs/user/komposition.md` | update | geltender Stand |
| `docs/plan/planning/open/slice-029…` | update | veralteter Stand der Anleitung in §1 und §6 (NS4-L-3) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-011-review-leitfaden-spec` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Auch ein Folgelauf deckt die ungeprüften Teile des Gebiets
  nicht.
- `in-progress` → `open` (blockiert — Carveout?): Ein HIGH verlangt eine Entscheidung des Nutzers, die nicht vorliegt.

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

- Das Gebiet ist für einen Review-Lauf zu groß; Befunde bleiben unentdeckt. — **Ausgang:** weiter offen:
  → `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`.
- Die Korrekturen erzeugen Fehler, die die Nachschau der behobenen Stellen nicht sieht. — **Ausgang:**
  eingetreten: slice-028, slice-029, slice-030.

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

- **Was hat funktioniert:** Review und Folgelauf fanden 11 HIGH und 24 MEDIUM; die Prüfungen der Korrekturen fanden
  weitere HIGH, darunter einen möglichen Verlust von Klartext beim Schlüsselwechsel. Alle HIGH bis auf NS5-H-1 sind
  behoben.
- **Was ging anders als geplant:** Fünf Prüfungen nach Korrekturen. Abweichungen vom Plan: eine Messung der
  Signaturschlüssel zweier Anbieter trotz Ausschluss (belege/0029); während des ersten Laufs entstanden Planänderungen
  zu anderen Gegenständen; der Slice ist trotz ungelesener ADRs, Belege und Fallreihen nicht geteilt. Die Korrekturen
  zu fünf MEDIUM der ersten Nachschau hat kein Lauf geprüft.
- **Freigaben des Nutzers:** 2026-11-30: Entscheidungen zu H-2, H-3, H-4, H-7, F2-H-1 bis -3, NS-H-1, NS-M-5;
  Nicht-Teilen; Token-Schlüssel 3000 Bit je Aussteller auf 2048 bis 4096; Audit-Ausnahmen; verlängerbare Aufbewahrung;
  Behalten des alten Tresorschlüssels bis zum Nachweis; NS5-H-1 in slice-030. Die Festlegungen des Bearbeiters wurden
  vorgelegt, ohne Widerspruch.
- **Verschobene Befunde:** NS2-M-1 bis M-3 in slice-028 und NS3-M-1, M-2 in slice-029: MEDIUM aus Prüfungen nach der
  Nachschau, nach dem Leitfaden in Slices. NS5-H-1 in slice-030: Das Audit der Installation und der Bericht nennen die
  Abweichung; offen ist allein das Ereignis im Audit eines neu angelegten Mandanten.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücken: `SPEC-386` führt die Zeile des Siegelschlüssels nicht in der
  Sperrreihenfolge (slice-029); der Gleichlauf der Konfiguration mehrerer Prozesse ist nicht Voraussetzung
  (slice-030).
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-013.md` ergänzt in
  `BEO-ALL/zugesagte-handlung-ohne-port` (2×), `BEO-ALL/zusage-ohne-prueffall` (2×),
  `BEO-ALL/korrektur-erzeugt-neue-luecke` (2×), `BEO-ALL/regel-verweist-auf-fehlende-zuordnung` (3×, Lese-Schritt der
  Welle-Closure) und `BEO-ALL/urheberregeln-oeffnen-ketten` (2×); neu `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` und
  `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie`.
- **Folge-Slices:** slice-028, slice-029, slice-030.
- **Risiken aus §6:** eines weiter offen, eines eingetreten.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/urheberregeln-oeffnen-ketten` (1×) berührt das Gebiet:
Korrekturen an Regeln zu auslösenden Personen
prüft die Nachschau auf geöffnete Ketten.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
