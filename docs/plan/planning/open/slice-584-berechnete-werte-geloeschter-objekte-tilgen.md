# Slice slice-584: Berechnete Werte gelöschter Objekte tilgen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Löschumfang,
berechneter Wert“ ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 2 und Nr. 3

**Berührte Spec-Stellen:** `SPEC-998` Nr. 1 bis Nr. 4, Nr. 6 bis Nr. 10 · `SPEC-125` k) · `SPEC-004` j) („Ausgelassene
Position“) · `SPEC-486` · `SPEC-301` Nr. 5 · `SPEC-085` (`E2E-063`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nach dem Löschen eines Objekts verschwinden die Werte, die allein über Berechnungen aus ihm stammen, mit dem
Ende ihrer Neuberechnung aus allen Versionen anderer Objekte. Das gilt auch, wenn die Beziehung schon früher entfernt
war, und nach einem Restore.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und Lastenheft
0.115.0; heute behält eine frühere Version den berechneten Wert eines gelöschten Objekts.

**Warum ein eigener Slice:** Die Tabelle in `SPEC-998` Nr. 4 hat Ausgänge mit geschriebenem Wert und solche ohne.
Beide Gruppen mit ihren Läufen `E2E-063` und `E2E-064` wären mehr als drei Liefer-Punkte; die zweite trägt
[slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ausgänge ohne neuen oder bestätigten Wert (Vorteil, überschrittene Grenze, Quarantäne, kein aktiver Stand, Vermerk
  ohne `baseline`) — sie trägt [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md). Bis dahin
  bleibt dort die Tilgung offen und der alte Wert in den früheren Versionen stehen; das ist sichtbar und wird mit
  [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) aufgelöst.
- Keine Tilgung in Aufträgen der Provisionierung und im Bericht — sie trägt
  [slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md); hier entsteht
  allein der Vertrag `DerivedValueParticipant` und sein Aufruf.
- Keine produktive Löschung von Identitäten über eine Quelle — sie trägt
  [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md).
- Keine Werte in nicht berechneten Attributen (`SPEC-998` Nr. 10) und keine Sicherungskopien.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Löschung und Worker:** Die Löschung, auch die erneut angewendete, legt allein eine Tilgung ohne Werte an. Die
      Arbeit `DERIVED_VALUE_ERASURE` stellt je betroffenem Objekt höchstens einen offenen Auftrag, tilgt allein
      betroffene frühere Versionen sofort, setzt nach einem Abbruch fort und schließt die Tilgung.
- [ ] **Ende je Position:** Ein anderer, kein oder ein gleicher Wert beendet die Neuberechnung einer Position und
      tilgt sie in derselben Transaktion. Eine Position, die auf eine andere wartet, wird ausgelassen und nachgeholt,
      ohne einen Versuch zu zählen. Der Teilnehmer nach `SPEC-998` Nr. 6 wird in derselben Transaktion gerufen; fehlt
      er trotz Eintrag im Modulverzeichnis, ist das `PORT_NOT_CONFIGURED`.
- [ ] **Nachweis:** `E2E-063` mit den Läufen (1) bis (8) in `make e2e-embedded`; in Lauf (8) gilt für die unbestimmte
      Position das Ende aus [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md), deshalb
      läuft ihr Teil dort. Ein Scanner findet den Wert in keiner Schreibweise der Regeln.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich
      vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/` (Löschweg, `ArchivedObjectDeletion.kt`, `RecalculationRunner.kt`, `ObjectWriteBack.kt`) | update | Tilgung anlegen, Position auslassen, Ende je Position |
| `blf/core/blf-engine/src/main/` (Hintergrundarbeit) | neu | Worker `DERIVED_VALUE_ERASURE` |
| `blf/ports/blf-api/src/main/` (`Work.kt`, neuer Teilnehmer) | update | Art der Arbeit, `DerivedValueParticipant`; Signaturstand |
| `blf/testing/blf-testing/`, `referenzanwendung/` | update | Szenarien der Hintergrundarbeit, Bindung, `E2E-063` |
| `docs/user/betrieb-restore.md`, `docs/user/auftraege-und-warteschlangen.md` | update | Was nach einer Löschung noch läuft und wie man es erkennt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Satztabelle mit den Zellen trägt der Planner vor `next` → `in-progress` hier ein. Die Fälle und roten Mutationen
der in §2 genannten Prüfformen stehen in der Spezifikation und sind ihr Mindestumfang.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md) und
[slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) liegen in
`done/`, und
kein Slice in `in-progress/` ändert den Löschweg oder den Auftragslauf der Neuberechnung in `blf-engine`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Auslassen und Nachholen einer Position verlangt einen Umbau
  des Auftragslaufs; dann trägt ein eigener Slice ihn vorab.
- `in-progress` → `open` (blockiert): Ein Ausgang der Neuberechnung fehlt in der Tabelle von `SPEC-998` Nr. 4.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zwischen diesem Slice und [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) bleibt eine
  Tilgung offen, wenn die Neuberechnung nicht gelingt.
  [slice-585](slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md) folgt deshalb unmittelbar. —
  **Ausgang:** bei der Closure.
- Der gelöschte Wert kann in umgeformter Schreibweise stehen; der Scanner braucht die Schreibweisen aus den Regeln des
  Szenarios, nicht nur die Zeichenfolge. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-api`
und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/zusage-ohne-prueffall` und
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` (die geteilte Sperre auf Quellobjekte).

Alle berührten Sub-Areas GF.
