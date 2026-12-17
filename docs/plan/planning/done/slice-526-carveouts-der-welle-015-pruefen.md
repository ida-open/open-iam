# Slice slice-526: Carveouts der Welle 015 prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Audit-Kennung:** `slice-CO-AUDIT-wave-015-restabdeckung`.

**Bezug:**
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md).

**Berührte Spec-Stellen:** SPEC-080, SPEC-081 und SPEC-082 als Bezug zum Ausnahmerahmen — gelesen, nicht geändert.

**Verantwortlich:** Claude (Planner), Zweig `main`.

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die aktiven Carveouts der Closure von `wave-015-restabdeckung` erhalten je einen aktuellen, unabhängig
geprüften Ausgang mit dem verbleibenden Träger. Der Audit betrifft die beiden aktiven Akten und den Index.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Auflösung eines Punkts — die Akten lösen sich mit ihren Folge-Slices auf; der Audit liest deren Stand.
- Kein Trigger-Audit der ADRs, Gates und Hard Rules — den trägt die Ergebnisnotiz der Welle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Jeder aktive Carveout ist gegen den veröffentlichten Prüfstand, seinen Auflösungs-Trigger und seinen
      verbleibenden Folge-Träger geprüft. Die Akten und ihr Index führen dasselbe Prüfdatum.
- [x] Der Statusausgang ist je Akte ausdrücklich bestätigt. Der Auditblock in §7 trägt den Beleg für die
      Ergebnisnotiz zur Wellen-Closure.
- [x] Die Ergebnisnotiz der Welle enthält den Auditblock vor dem reinen Wellen-Move.
- [x] `make gates` und `make stempel-check` sind auf dem exakten Lieferstand grün. Getrennte Review- und
      Verifier-Berichte liegen in `docs/reviews/`.
- [x] Closure-Notiz mit Risikoausgang, Registersichtung und Steering-Loop-Eintrag.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Auditdatum und Beleg | Belegung je Mandant, offene Gegenstellenbindung und Träger slice-250 abgleichen. |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Auditdatum und Beleg | Je offener Zeile den Folge-Träger gegen den Lifecycle lesen; Code-Stellen gegen den Diff der Welle. |
| [Carveout-Index](../../carveouts/README.md) | Auditdaten | Status, Folgeschnitt und Prüftermin gegen die Akten abgleichen. |

Maßgeblich ist der veröffentlichte Hauptzweig. Das Audit liest alle aktiven Akten und den Diff der Welle seit dem
letzten Audit (`ada0ed7ed..69a700f04`) gegen die Code-Stellen der Akten. Für eine ausgelöste Variante unterscheidet es
den Beginn eines Folge-Slice vom bestandenen Auflösungsbeleg.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Alle Slices aus §4 der Welle liegen in `done/`, und der Stand ist auf dem
veröffentlichten Hauptzweig.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Eine Akte braucht wegen eines entfallenen Triggers eine
  Folgeentscheidung.
- `in-progress` → `open` (blockiert — Carveout?): Ein anderer Lauf ändert eine der aktiven Akten gleichzeitig.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die geprüften Ausgänge stehen in beiden Akten, im Index und in §7 dieses Slice. Getrennte Rollenberichte,
Vollgate und Stempelprüfung bestätigen den Lieferstand. Der Abschluss setzt die Übernahme in die Ergebnisnotiz der
Welle voraus.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein begonnener Träger kann den Eindruck einer Auflösung erzeugen (slice-454 in `in-progress/`). Das Audit bindet
  den Ausgang an den Auflösungsbeleg der Akte. — **Ausgang:** in §7.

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

### Carveout-Audit

Die aktiven Akten wurden am 17. Dezember 2026 auf dem veröffentlichten Stand `69a700f04` geprüft, dem Stand nach dem
letzten Slice der Welle. Gelesen ist der Diff seit dem letzten Audit (`ada0ed7ed..69a700f04`): Code ändert allein
`slice-350` in `blf/adapters/driven/blf-persistence-postgresql`; die übrigen Slices der Welle ändern Dokumente,
Belege und Werkzeuge der Abdeckung. Die folgenden Ausgänge bestätigen den weiteren Status beider Akten ausdrücklich.

| Carveout | Ausgang | Verbleibender Nachweis |
|---|---|---|
| [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Weiter aktiv. Der Diff der Welle berührt den Keycloak-Connector nicht; Slice 249 belegt Orte und Zugangsdaten je Mandant, die Bedingungen 1 und 2 tragen Slices 048 und 058. | [Slice 250](../open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md) in `open/` trägt Gegenstellenbindung und Tokenabruf aus Trigger 3. |
| [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Weiter aktiv. Das Register führt 49 Kennungen. In `blf-persistence-postgresql` nennt die Tabelle allein R-7, aufgelöst mit Slice 059. | Kein Folge-Slice eines offenen Punkts liegt neu in `done/`. Die Slice-Träger offener Punkte stehen in `open/` und [Slice 454](../in-progress/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md) in `in-progress/`; R-6b, R-34b und R-41b führen ausdrücklich keinen Slice, R-19, R-37, R-39, R-40, R-44 und R-45 eine Zeile der Roadmap oder die Anschlussbedingungen der Kernwelle, deren Trigger nicht eingetreten sind. Den Auflösungsbeleg zu R-46 trägt [slice-488](../open/slice-488-budgets-unter-eins-als-installationsfehler-abweisen.md). |

Die Zuordnungs-Slices 491 und 492 gaben Slice 247 und Slice 297, beide Träger in CO-008, weitere Stellen der
Spezifikation in Bezug und DoD; ihr Gegenstand als Folge-Träger ist unverändert. Slice 454 liegt seit dem letzten
Audit unverändert in `in-progress/`; der Starttrigger zu R-46 ist eingetreten, die Auflösung nicht.

Der [Index](../../carveouts/README.md) weist zwei aktive und sechs aufgelöste Akten aus; beide aktiven Akten und der
Index tragen das Prüfdatum 2026-12-17. Keine Akte nimmt ein Gate aus.

**Risikoausgang.** Entfallen: Der Beginn von Slice 454 ist im Audit als eingetretener Starttrigger erfasst, nicht als
Auflösung; die Auflösung von R-46 trägt erst der Produktnachweis von slice-488.

**Belege.** [Review](../../../reviews/2026-12-17-slice-526-carveouts-der-welle-015-pruefen-review.md) ohne HIGH
und MEDIUM; F-1 (LOW, Satz über die Träger von CO-008 weiter als die Akte) ist in der Tabelle oben behoben, F-2 bis
F-5 sind INFO ohne Änderung am Ausgang.
[Verifikation](../../../reviews/2026-12-17-slice-526-carveouts-der-welle-015-pruefen-verifikation.md): alle drei
Liefer-Punkte bestätigt; 49 Kennungen, Code allein in `blf-persistence-postgresql`, Lage von Slice 250, 454 und 488
und das Prüfdatum nachgerechnet; derselbe F-1 als LOW, F-2 (R-14 und R-31b) älter als die Welle. `make stempel-check`
Exit 0 ohne Einheit ohne gültigen Stempel; `make gates` Exit 0 auf `3d53d788d` und auf dem Stand dieser Closure im
Gate-Nachweis des Repos. E2E entfällt, der Slice ändert allein Dokumente.

**Steering-Loop.** Keine neue Regel: Der einzige Befund war ein Satz, den Review und Verifikation gleich fanden und
der vor der Closure behoben ist.

**Register.** Keine Beobachtung angefallen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Aktenablage hat einen eigenen Prüfprozess nach Modul 7 und ist an die
Wellen-Closure gebunden.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17 auf
Auditabweichungen gesichtet; Treffer: `BEO-ALL/uebergebener-befund-ohne-traeger` — ein Audit, das einen eingetretenen
Trigger feststellt, nennt im selben Zug den ausführenden Slice.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.

