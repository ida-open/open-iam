# Slice slice-815: Simulation von Regeländerungen vor Aktivierung klären

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle. Die Klärung hat einen eigenen Abschluss mit der Entscheidung und ihren Nachweisen.

**Bezug:**
[LH-QA-11](../../../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz) ·
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md).

**Berührte Spec-Stellen:** `SPEC-025`, `SPEC-027`, `SPEC-038`, `SPEC-041`, `SPEC-085` (`E2E-019`),
`SPEC-387`, `SPEC-456` Nr. 3 und 6, `SPEC-466` (`REG-E2E-012`), `ARC-019`, `ARC-023`, `ARC-025`.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-30.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect klärt, wie Fachverantwortliche eine geänderte fachliche Regel vor Aktivierung ihrer
neuen Version validieren und simulieren können und welcher Fall die Wirkung dieser Änderung belegt.

**Anlass.** Die Validierung von
[slice-304](../in-progress/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
belegt eine Objektänderung unter veröffentlichten Regeln. Bei festem Objekt und geändertem Regelentwurf
stellt sich eine eigene Frage. Der Katalog nimmt das Paket mit `submit` entgegen und veröffentlicht es
mit `activate`. Eine nie aktivierte Version weist `evaluate` nach `SPEC-456` Nr. 3 auch mit `simulate` ab.
`SPEC-038` nennt die Simulation ohne Persistenz. Aus dieser Zeile allein geht der Zugang zum Entwurf
für den Anwender nicht hervor.

**Abgrenzung**

- Die Laufzeitbindung und ihre Abweisung in `REG-E2E-012` bleiben bestehen. Die Klärung nimmt keine
  Entscheidung für eine bestimmte Schnittstelle vorweg.
- Die Entwurfssimulation nach `SPEC-387` betrifft das Berechtigungsmodell. Dessen Abfragen haben einen
  eigenen Vertrag und belegen keine allgemeine fachliche Regeländerung.
- Dieser Slice klärt Vertrag und Nachweis. Bau und ausführbare Fälle hängen von der Klärung ab.
  Eine Änderung des Lastenhefts braucht eine eigene Entscheidung des Auftraggebers.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vertrag.** Die Entscheidung benennt den Weg von der Prüfung des Entwurfs zur Vorschau vor
      seiner Aktivierung. Sie ordnet Auswertungsstand, Berechtigungen, Ergebnis und ausbleibende
      Fachwirkungen den geltenden Festlegungen zu. Offene Lesarten sind mit dem Auftraggeber geklärt.
- [ ] **Nachweis.** Der Gegenfall aus §3 unterscheidet den Entwurf vom aktiven Stand. Für jeden Teil
      nennt die Festlegung einen bestehenden Fall oder einen angelegten Bau- oder Test-Slice mit
      dem konkreten Nachweis in der DoD.

### Abnahme- und Closure-Pflichten

- [ ] `make gates` ist grün. Für einen reinen Dokumentenstand gilt `make docs-check-host`.
- [ ] `make stempel-check` nennt keine Integrations- oder Generatoreinheit ohne gültigen Stempel.
      Andernfalls läuft `make integration-test` nach `SPEC-542` Anm. 10 Nr. 6 a).
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation mit Gegenlesung zur Anforderung liegen vor.
- [ ] Die Sicht und die Zuordnung der Nachweise entsprechen dem vereinbarten Vertrag.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/lastenheft.md` | lesen | Vor der Aktivierung geänderte Regel und Teständerung eines Objekts getrennt betrachten |
| `spec/specification.md` | abgleichen, bei Bedarf präzisieren | Katalog, Laufzeit, Nachweis und Rückverfolgbarkeit |
| `spec/architecture.md` | abgleichen, bei Bedarf nachziehen | Zustandsübergang und Aufrufweg in beiden Kompositionen |
| `docs/plan/adr/` und Index | prüfen | Bindung an veröffentlichte Stände und Fitness Function der Katalogentscheidung |
| `docs/plan/planning/` | zuordnen | Fehlende Umsetzung oder Fälle erhalten eigene Träger |

Die Gegenlesung prüft je Zeile, ob ein Anwender das Ergebnis am vereinbarten Eingang unterscheiden kann.

| Zelle | Prüfauftrag an den Architect und das Review | Gegenprobe |
|---|---|---|
| K1 | Welche Prüfung gilt bei Übergabe, welche vor Aktivierung, und wie wird ein unzulässiger Entwurf gemeldet? | Allein die Prüfung beim Aktivieren gilt als Vorabprüfung. |
| K2 | Dasselbe Objekt ergibt unter dem aktiven Stand eine andere fachliche Wirkung als unter dem Entwurf. Woran erkennt der Anwender, welche Version ausgewertet wurde? | Der Fall ändert das Objekt oder verwendet in beiden Läufen die aktive Regel. |
| K3 | Welche Rechte, Auskünfte und Auditpflichten gelten, und was belegt das Ausbleiben der Veröffentlichung und produktiver Wirkungen? | Der Entwurf wird für den Vergleich wirksam oder löst die erwartete Folgeaktion aus. |
| K4 | Welcher Fall sichert die getrennten Verträge von Laufzeit, Regelentwurf und Berechtigungsmodell? | Allein `E2E-019`, die Ablehnung in `REG-E2E-012` oder die Modellsimulation gilt als positiver Nachweis für K2. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): slice-304 liegt in `done/`. Kein laufender Slice bearbeitet gleichzeitig
die Katalog- oder Laufzeitfestlegungen aus §3.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Mehrere unabhängige Vertragsentscheidungen werden nötig.
- `in-progress` → `open` (blockiert): Eine nötige Klärung des Lastenhefts steht aus.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der vereinbarte Wortlaut und die Nachweiszuordnung liegen auf `main`. Review und Verifikation
bestätigen K1 bis K4. §7 nennt das Lernergebnis.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Nachweis einer Objektänderung könnte die offene Frage zum Regelentwurf verdecken (K2 und K4).
  **Ausgang:** bei der Closure.
- Die Vorschau könnte stillschweigend eine Aktivierung voraussetzen (K1 und K3).
  **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Klärung betrifft die gemeinsame Spezifikation und Sicht
in der einzigen Sub-Area `*` (ALL).

**Vorgelagert — offene Beobachtungen sichten:** Im [Register](../observations/README.md) am 2026-12-30
`BEO-ALL/satz-der-festlegung-fehlt-in-der-satztabelle` mit fünf Belegen auf `b49f5dfac` geprüft.
K1 und K2 trennen Prüfung und Auswertung. K4 hält die beiden verschiedenen Gegenstände der Vorschau auseinander.
Die verkörperte Regel zu `BEO-ALL/zugesagte-handlung-ohne-port` gilt für den konkreten Aufrufweg.

Alle berührten Sub-Areas GF.
