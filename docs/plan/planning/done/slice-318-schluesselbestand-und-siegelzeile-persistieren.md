# Slice slice-318: Schlüsselbestand und Siegelzeile produktiv binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** SPEC-236 · SPEC-237 · SPEC-441 · SPEC-486.

**Verantwortlich:** Codex (Zweig `slice-318`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die produktive Kernkomposition liest die zuvor erfassten Mandanten-Schlüsselstände und führt die
konsistente Siegelzeile, die Vergleich, Schreiben und Schlüsselabgleich gemeinsam benötigen.

**Abgrenzung**

- Dieser Slice liefert Bestand, transaktionale Schreibgrenze für die Initialisierung der Siegelzeile und
  die gebundene Lesesicht. [Slice 280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) trägt
  den periodischen Abgleich, die weiteren Aktualisierungen mit Audit und Laufanlage sowie den Worker.
- Die Verwahrung und die Bestätigung der Vernichtung erfolgen über den vorhandenen Betreiber-Port.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Neutrale Datenhaltung und ein mandantenbezogener Leser liefern ausschließlich den erfassten Bestand
      und die Siegelzeile. PostgreSQL belegt vorhandenen Zustand nach Neustart und einen echten Erststart
      am leeren Bestand. Der Produktpfad unterscheidet einen erfassten fehlenden Schlüssel von einer neuen
      noch nicht erfassten Meldung des Providers nach SPEC-236 Nr. 3 bis 5.
- [x] Die initiale Bindung steht allein der ersten versiegelnden Mutation in ihrer Transaktion zur Verfügung.
      Konkurrierende Prüftransaktionen und ein abweichender Provider-Stand belegen die Fortsetzung und
      den atomaren Abbruch nach SPEC-236 Nr. 7.
- [x] Der austauschbare transaktionale Bestandsvertrag unterstützt den Abgleich aus Slice 280.
      Ein Prüfstand belegt Lesen und bedingtes Fortführen des Mandantenzustands. Die produktive Anwendung
      übernehmen Slice 314 für den Vergleich, Slice 317 für die Mutation und Slice 280 für den Abgleich.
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
| Neutrale Schlüsselzustands-Ressource und `blf-security` | Update | Erfasster Bestand und Siegelzeile je Mandant. |
| PostgreSQL-Durchstich | Update | Leerer Start, vorhandener Bestand, Konkurrenz und abweichender Provider. |

Der Leser `RecordedMacKeys` liefert die gebrauchten und noch nicht vernichteten MAC-Kennungen aus
dem neutralen Modulbestand. Die Datenhaltung speichert Zustandszeitpunkte in kanonischer Instant-Textform
mit voller Genauigkeit. Die erste Siegelzeile entsteht ausschließlich unter der exklusiven Datensatzsperre.
Bemerkt ein wartender Erstschreiber die inzwischen festgeschriebene Zeile, erhält er `CONFLICT` für
den erneuten Aufruf. Auf eine bestehende Zeile nimmt der schreibende Anwendungsfall die geteilte Sperre
vor dem Tresorzugriff und prüft darunter den aktuellen und den erfassten Schlüsselstand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `PseudonymKeyProvider` und der PostgreSQL-Tresor sind bindbar.
Der neutrale Generator und die generische Transaktions-/Sperrsicht sind verfügbar.

**Rückführungen**

- `in-progress` → `next`: Die notwendige Bestandsanbindung an den Schlüsselabgleich braucht einen eigenen Träger.
- `in-progress` → `open`: Der sichere produktive Schlüssel- oder Transaktionszugang fehlt.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein neutral gespeicherter Bestand könnte fälschlich als ausschließliche Auskunft des Providers behandelt werden.
  **Ausgang:** entfallen. Der Leser verwendet die erfassten Zustände und weist fehlende bekannte Schlüssel ab.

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

- **Was hat funktioniert:** Ein neutrales Schema-Upgrade erhält den Bestand. Die produktive
  Gleichheitsbindung liest den pro Mandant dauerhaft erfassten Schlüsselbestand. PostgreSQL belegt
  Erstbindung, Wiederöffnung, konkurrierende Bindungen und den abgebrochenen Wechsel.
- **Was ging anders als geplant:** Die Persistenz verwendet für die zeitliche Ordnung einen kanonischen
  Instant-Text und vergleicht gelesene Zeitpunkte. Die Probe mit einer Nanosekunde Abstand belegt diese
  Ordnung auch nach persistenter Ablage.
- **Review:** [Code-Prüfung](../../../reviews/2026-12-09-slice-318-code.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-318-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Probe für die Ordnung gespeicherter Schlüssel wählt den
  kleinsten unterscheidbaren Zeitpunkt und liest beide Werte durch den regulären Leser wieder.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-318.md).
- **Folge-Slices:** [Slice 317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
  übernimmt die Siegelbindung im produktiven Writer.
  [Slice 280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)
  bindet den periodischen Abgleich.
- **Risiken aus §6:** Die Zustands- und Fehlerproben sind im Verifikationsbericht erfasst.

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
