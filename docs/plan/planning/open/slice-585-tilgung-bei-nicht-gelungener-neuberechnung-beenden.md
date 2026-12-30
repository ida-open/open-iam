# Slice slice-585: Tilgung bei nicht gelungener Neuberechnung beenden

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
berechneter Wert“ · [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h), l) und m) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 2, Nr. 5 und Nr. 6 ·
[ADR-0083](../../adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md)

**Berührte Spec-Stellen:** `SPEC-998` Nr. 3 c), Nr. 4 und Nr. 5 · `SPEC-386` Nr. 9 a) · `SPEC-403` Nr. 4 · `SPEC-404`
Nr. 3 · `SPEC-441` Nr. 6 i) · `SPEC-004` d), e) und l) · `SPEC-085` (`E2E-064`) — gelesen, nicht geändert.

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

**Ziel:** Auch wenn die Neuberechnung nach einer Löschung nicht gelingt, bleibt kein Wert des gelöschten Objekts
stehen: Der berechnete Wert wird unbestimmt, und jedes Recht aus einem späteren neuen Wert gilt als Vorteil, bis eine
unbeteiligte Person ihn bestätigt.

**Herkunft:** [ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) und Lastenheft
0.115.0; das Review fand den Fehler „kein Ende der Tilgung“ dreimal und verlangt volle Abdeckung der Auftragszustände
(Nachschau, `docs/reviews/2026-12-22-adr-0158-spec-0115-nachschau.md`).

**Warum ein eigener Slice:** Er trägt die zweite Hälfte der Tabelle in `SPEC-998` Nr. 4 mit `E2E-064` und braucht das
Bestätigen aus [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) sowie Wiederaufnahme und
Verwerfen aus [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau von `RecalculationJobPort` und kein Ende des Vermerks des Verwerfens bei gelungener Berechnung — sie tragen
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) und
  [slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md); beide liegen vorher.
- Kein Bestätigen der Stände — es tragen
  [slice-562](../in-progress/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) (Speicher) und
  [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md).
- Keine Tilgung in Aufträgen der Provisionierung — sie trägt
  [slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Enden ohne Wert:** Jeder Ausgang der Tabelle in `SPEC-998` Nr. 4 ohne neuen oder bestätigten Wert ist
      eingeordnet: Ende mit unbestimmtem Wert und Tilgung oder kein Ende. Je Zeile ein Fall, auch für die ausgelassene
      Position eines Auftrags in `QUARANTINED`.
- [ ] **Vergleich ohne früheren Wert:** Entfällt `baseline`, trägt der Vermerk `baselineErased`, und Neuberechnung,
      Bestätigen und Folgen für Konten und Zuordnungen vergleichen mit einem unbestimmten Wert (`SPEC-998` Nr. 5 a)).
- [ ] **Nachweis:** `E2E-064` mit den Läufen (a) bis (j) und der offene Teil von `E2E-063` Lauf (8) in
      `make e2e-embedded`, je mit den dort genannten roten Mutationen.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/core/blf-engine/src/main/` (`RecalculationRunner.kt`, `RecalculationRightCheck.kt`, Bestätigen aus [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md)) | update | Enden der Tilgung, Vergleich ohne `baseline` |
| `blf/ports/blf-api/src/main/` (`PortableRecalculationBlocks.kt`) | update | `baselineErased`; Signaturstand |
| `blf/adapters/driven/blf-persistence-postgresql/`, `blf/testing/blf-testing/` | update | Feld am Vermerk, Vertragsfälle |
| `referenzanwendung/src/durchstich/` | neu | `E2E-064` |
| `docs/user/betrieb-restore.md`, `docs/user/regelpakete.md` | update | Unbestimmte Werte nach einer Löschung und der Weg heraus |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

Die Satztabelle mit den Zellen trägt der Planner vor `next` → `in-progress` hier ein. Die Fälle und roten Mutationen
der in §2 genannten Prüfformen stehen in der Spezifikation und sind ihr Mindestumfang.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md),
[slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md),
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) und
[slice-417](slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) liegen in `done/`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Läufe (a) bis (j) gehen nicht in einem Review durch;
  dann bekommen die Läufe mit Bestätigung nach Restore (g, i, j) einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Auftrag bleibt in einem Zustand, den die Tabelle in `SPEC-998` Nr. 4 nicht
  als Ende nennt und aus dem kein Weg führt.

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

- Eine Löschung kann viele Werte zugleich unbestimmt machen; Erlaubnisse daran entfallen, bis je Wert jemand
  bestätigt. Die Anleitung nennt das. Lauf (e) belegt, dass nur gescheiterte Objekte betroffen sind. — **Ausgang:**
  bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, `blf-api`,
die Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder` (die Klasse
„kein Ende der Tilgung“) und `BEO-ALL/abschliessende-liste-unvollstaendig` (die Tabelle der Ausgänge).

Alle berührten Sub-Areas GF.
