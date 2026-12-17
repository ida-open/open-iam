# Slice slice-313: Rückkehrbereiche bei der Paketzulassung prüfen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).

**Berührte Spec-Stellen:** SPEC-041 · SPEC-401 · SPEC-457 · SPEC-462.

**Verantwortlich:** Codex (Zweig `slice-313`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Paketzulassung prüft das zulässige `CREATE_OBJECT` für Prozessprofile mit Rückkehr.
Ein in diesem Bereich unzulässiger Ablauf wird vor der Aktivierung abgewiesen.

**Abgrenzung**

- Die Katalogprüfung umfasst Übergabe und Aktivierung. Bereits gespeicherte Stände bleiben für die
  Kataloglesesicht und ihren Abhängigkeitsgraph zugänglich; die Behandlung laufender Instanzen folgt
  der akzeptierten ADR und dem Prozesspfad.
- Die produktive Standwahl und die K-Fälle bleiben in
  [Slice 057](../in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
  Die neue Katalogprüfung ändert den Vertrag von `StepEvaluation` nicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der produktive Katalog prüft beim Übergeben und Aktivieren die Rückkehrbereiche erreichbarer
      Branches nach SPEC-462 Nr. 1 a). Tests führen direkte Ziele, explizite und implizite Fortsetzungen
      sowie verschachtelte Branches. Eine Anlage außerhalb des Rückkehrbereichs ist zulässig.
- [x] Eine bereits gespeicherte Definition bleibt in der geprüften Kataloglesesicht und ihrem
      Abhängigkeitsgraph verfügbar. Beim erneuten Zulassen und beim Aktivieren eines gespeicherten
      Entwurfs gilt die neue Prüfung. Die Abweisung verändert den aktiven Stand nicht.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-catalog` und `blf-rules` | Update | Prüfung am Übergabe- und Aktivierungseinstieg. |
| Katalog- und Durchstichfälle | Update | Pfadvarianten, vorhandener Entwurf und historischer Lesestand. |

**Ist-Abgleich und Prüfplan**

- Der allgemeine Katalogleser prüft weiterhin Struktur, Ausdruckstypen, Signaturen und Abhängigkeiten.
  Die zusätzliche Prüfung der Rückkehrbereiche bleibt an Übergabe und Aktivierung. Sie folgt den
  erreichbaren Schritten des Ereignisprofils nach SPEC-401 Nr. 4.
- Die Katalogfälle prüfen Ziele, explizite und implizite Fortsetzungen, verschachtelte Branches und
  eine erlaubte Anlage vor dem Rückkehrbereich. Der PostgreSQL-Aufbau beginnt mit einem gespeicherten
  Entwurf mit gültigen Unterschriften. Ein regulärer Aktivierungsaufruf weist ihn ab, erhält
  Entwurf und aktiven Stand und erfasst die Abweisung. Eine vorhandene aktive Fassung bleibt lesbar.

**Benannt statt gebaut:** Standwahl, Befehlswirkung und Behandlung offener Altinstanzen bleiben
bei [Slice 057](../in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).


## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die oben verlinkte ADR ist angenommen. Der produktive Regelkatalog
und der Prozesscompiler sind in der Kernwelle eingebunden.

**Rückführungen**

- `in-progress` → `next`: Ein für die Zulassungsprüfung maßgebliches Prozessprofil braucht einen eigenen Träger.
- `in-progress` → `open`: Regelkatalog und Prozessdefinitionen sind nicht am regulären Einstieg bindbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Neuzulassung könnte die historische Lesesicht beschädigen oder einen erlaubten frühen Schritt abweisen.
  **Ausgang:** entfallen. PostgreSQL belegt den zulässigen frühen Anlageschritt und den erhaltenen
  aktiven Stand samt Abhängigkeitsgraph nach Abweisung des gespeicherten Entwurfs.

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

- **Was hat funktioniert:** Die Katalogprüfung weist unzulässige Rückkehrbereiche im vorgesehenen
  Prozessprofil bei Übergabe und Aktivierung ab. Ein zulässiger früher Anlageschritt bleibt möglich.
  Der bisherige aktive Stand und sein Abhängigkeitsgraph bleiben bei einer Abweisung erhalten.
- **Was ging anders als geplant:** Der gespeicherte Entwurf wurde zusätzlich am regulären
  Aktivierungseinstieg geprüft. Bereits gespeicherte aktive Stände bleiben für ihre Lesesicht verfügbar.
- **Review:** [Prüfung](../../../reviews/2026-12-09-slice-313-code.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-313-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Zulassungsregel an drei regulären Wegen prüfen. Übergabe, Aktivierung
  eines gespeicherten Entwurfs und Lesen eines bereits aktiven Stands erwarten jeweils ihre eigene Wirkung.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-313.md).
- **Folge-Slice:** [Slice 057](../in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) bindet
  die produktive Standwahl. Die Katalogprüfung verändert weder den öffentlichen Port noch dessen Signatur.
- **Risiken aus §6:** Der produktive Katalogfall belegt die zulässige frühere Anlage, die Abweisung des
  gespeicherten Entwurfs und die weiter verwendbare Lesesicht des bisherigen aktiven Stands.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
