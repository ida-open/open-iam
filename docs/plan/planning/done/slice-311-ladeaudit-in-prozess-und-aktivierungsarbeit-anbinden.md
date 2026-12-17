# Slice slice-311: Abgewiesene Regelladevorgänge in Prozess und Aktivierungsarbeit auditieren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).

**Berührte Spec-Stellen:** SPEC-041 · SPEC-042 · SPEC-043 · SPEC-442 · SPEC-454 · SPEC-457 · SPEC-486.

**Verantwortlich:** Codex (Zweig `slice-311`).

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Prozessschritt und Aktivierungsarbeit zeichnen einen abgewiesenen gespeicherten
Regelpaketstand nach SPEC-041 i) im Audit auf. Das Ereignis führt die Korrelationskennung des Vorgangs.

**Abgrenzung**

- [Slice 062](../done/slice-062-pruefungen-von-kern-und-regelpaket.md) liefert den gemeinsamen
  Ladefehler für bereits angebundene Aufrufpfade. Die Runtime-Leser tragen ihren Auditpfad in den Folge-Slices.
- Der Slice ändert weder die Prüfung des Freigabenachweises noch die bestehende Form der Wiederholung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der produktive Prozessschritt erhält den Ladefehler des gebundenen Stands. Die fehlgeschlagene
      Fachwirkung bleibt aus. Der Ende-zu-Ende-Fall liest die nach SPEC-442 festgeschriebene Abweisung
      mit Paketversion, Digest, Fehlercode und unveränderter Korrelationskennung.
- [x] Der Aktivierungsauftrag erhält beim Laden seines gebundenen Stands einen Ladefehler. PostgreSQL belegt
      den bereits vorhandenen Arbeitsstand ohne zusätzlichen Neuberechnungsauftrag und ohne fortgeschriebenen
      Cursor. Die erhaltene Abweisung trägt die Korrelationskennung des Vorgangs.
- [x] Beide Laufwege erfassen je abgewiesenem Vorgang einmal `RULE_PACKAGE_CHANGE` mit `REJECTED` und
      `LOADED`, Systemakteur `catalog` und den spezifizierten Feldern. Ein Audit-Speicherfehler bleibt
      nach SPEC-442 ein Fehler der Datenhaltung und der Vorgang verwendet seinen vorgesehenen Wiederholungsweg.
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
| `blf-process`, `blf-engine`, `blf-catalog` und `blf-model` | Update | Transaktionsübergabe, Audit und Diagnose. |
| `blf-api` und Portsignaturstand | Update | Bereits spezifizierter Auswertungs-Timeout als Fehlercode. |
| Referenzkompositionen | Update | Derselbe mandantengebundene Audit-Writer für die Aktivierungsarbeit. |
| Betreiberhandbuch und Harness-Sensor | Update | Verhalten von Laden, Audit und Wiederholung. |
| PostgreSQL-Durchstich | Update | Abweisung, Korrelationskennung und ausbleibende Fachwirkung. |

**Ist-Abgleich und Prüfplan**

- Die Prozessinstanz führt Paketversion, Digest und Korrelationskennung. Die Prüfung dieses Stands kann beim
  Einlesen der Definition vor der Übernahme oder in der Schrittauswertung abweisen. Beide Einstiege tragen
  den typisierten Ladefehler über den Rollback zum Audit. Die bereits übernommene Instanz benutzt ihre
  bestehende Lease und Wiederholung. Bei erschöpftem Budget prüft die nächste Übernahme aus der abgelaufenen
  Lease den gebundenen Stand über den lesenden Auswertungsvertrag erneut. Bestätigt dieser die Ladeabweisung, enden
  Instanz und Audit im selben Commit. Vor der Übernahme meldet `advance` nach dem Audit den ursprünglichen
  Abweisungscode. Hintergrundarbeit beantwortet einen nicht ausführbaren Vorgang gemäß SPEC-486.
  Sie zählt einen festgeschriebenen Endzustand aus der Prüfung einmal. Ein Auswertungs-Timeout lässt das
  zuvor ausgeschöpfte Versuchsbudget bestehen und endet mit `FAILED`.
- Der Aktivierungsworker liest den über Paket und Sequenz gebundenen Stand vor Cursor und Objektaufträgen.
  Seine bisherige Fehlerantwort bleibt `PERSISTENCE_UNAVAILABLE`. Der Ladefehler trägt den geprüften Stand und
  der abgewiesene Lauf schreibt das Audit erst nach dem Rollback. Die UUID-Korrelation des fälligen
  Systemvorgangs nach SPEC-486 Nr. 2 wird aus dem bestehenden mandantengebundenen Auftragsschlüssel gebildet.
  Das Aktivierungsereignis behält die Kennung des ursprünglichen Aufrufs. Ein neuer Versuch desselben Auftrags kann
  eine weitere Abweisung erfassen. Wiederholt der Anwendungsfall die Audit-Transaktion wegen eines Konflikts, bleibt
  ein Ereignis dieses Versuchs bestehen.
- PostgreSQL prüft Abweisungsgrund, Stand und unveränderte Kennung, ausbleibende Fachwirkung sowie einen
  nach dem Audit-Append ausgelösten Datenhaltungsausfall. Der Folgeversuch belegt, dass der Fehler keinen
  Audit-Eintrag zurücklässt und die nachfolgende Abweisung genau einen schreibt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Prozessschritt aus Slice 278 und Aktivierungsarbeit aus Slice 283
laden ihren gebundenen Regelstand im Produktaufbau. Der gemeinsame Ladefehler aus Slice 062 ist verwendbar.

**Rückführungen**

- `in-progress` → `next`: Ein für das Ereignis erforderliches Feld braucht einen eigenständigen Speichervertrag.
- `in-progress` → `open`: Eine der beiden Laufzeitbindungen kann den Ladefehler nicht an ihren Transaktionseigner geben.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Fachtransaktion könnte die mitgeführte Audit-Abweisung mit zurückrollen.
  **Ausgang:** entfallen. Die abgewiesene Fachtransaktion endet zuerst. Die Folgetransaktion schreibt Audit und
  Endzustand gemeinsam.
- Ein abgewiesener Ladevorgang könnte doppelt auditiert werden.
  **Ausgang:** entfallen. Audit-Ausfall, letzte Lease und Commit-Konflikt sind mit genau einem festgeschriebenen
  Ereignis belegt.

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

- **Was hat funktioniert:** Bei einer abgewiesenen Ladung schreibt die Folge-Transaktion das Audit mit
  Paketversion, Digest, Fehlercode und unveränderter Prozesskorrelation. Ein erfolgreich festgeschriebenes
  Audit erhält bei `advance` den ursprünglichen Fehlercode. Der Aktivierungsauftrag führt die vom System
  aus seiner Auftragskennung abgeleitete Korrelation.
- **Was ging anders als geplant:** Der Review ergänzte den Fall am letzten Schrittversuch. Nach einem
  vorübergehenden Auditausfall prüft der neue Versuch den gebundenen Regelstand im Lesepfad. Bleibt die
  Abweisung bestehen, werden Endzustand und Audit zusammen festgeschrieben. Ein regulärer Auswertungstimeout
  erreicht den vorgesehenen Budgetabschluss ohne zusätzliches Ladeaudit.
- **Review:** [Code-Prüfung](../../../reviews/2026-12-09-slice-311-code.md) ·
  [Erste Nachschau](../../../reviews/2026-12-09-slice-311-code-r2.md) ·
  [Zweite Nachschau](../../../reviews/2026-12-09-slice-311-code-r3.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-311-verifikation.md).
- **Steering-Loop-Eintrag:** Die Gegenprobe für den letzten Versuch verbindet einen vorübergehenden
  Auditausfall mit einer erneuten Abweisung und liest anschließend Lease, Arbeitszähler und Audit aus PostgreSQL.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-311.md).
- **Folge-Slices:** [Slice 304](../open/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) trägt
  den Audit-Nachweis am Runtime-Einstieg für Abhängigkeiten. Die produktive Standwahl liegt bei
  [Slice 057](../in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md).
- **Risiken aus §6:** Die zugehörigen Zustands- und Fehlerproben sind im Verifikationsbericht erfasst.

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
