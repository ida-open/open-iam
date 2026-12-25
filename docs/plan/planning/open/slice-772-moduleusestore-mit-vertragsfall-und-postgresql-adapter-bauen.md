# Slice slice-772: ModuleUseStore mit Vertragsfall und PostgreSQL-Adapter bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) ·
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2 i) und Nr. 9 (`PERS-CT-30`) · `SPEC-428` Nr. 8 a) · `SPEC-386` Nr. 6 ·
`SPEC-532` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `ModuleUseStore` nach `SPEC-441` Nr. 2 i) steht in `blf-api`, mit Umsetzungen im Speicher und in PostgreSQL.
Keine Komposition bindet ihn schon.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-572-plan-review.md)): Teil B aus
[slice-572](slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Bindung einer Komposition und kein Werkzeuglauf —
  [slice-572](slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).
- Kein Nachweis der Tabellen — [slice-771](slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md);
  `provenEmpty` liest ihn.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Port:** `ModuleUseStore` steht in `blf-api` mit KDoc und Signaturstand.
- [ ] **Vertrag:** `PERS-CT-30` läuft über das veröffentlichte Testkit am Speicherdouble und am PostgreSQL-Adapter (U1,
      U8).
- [ ] **PostgreSQL:** Schutz und Ausschluss halten auch bei Verlust der Bindung, und die Bindung nimmt dem Arbeitsvorrat
      keinen Platz (U2 bis U7).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert Start oder Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/ports/blf-api/src/main/`, `tools/repo/ports/signaturstand.txt` | neu / update | Port und Signaturstand |
| `blf/testing/blf-testing/src/main/` | neu / update | `PERS-CT-30`, Speicherdouble, getrennte Bindungen und Transaktionen am Aufbau |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/`, `src/integration/` | neu / update | Adapter mit eigener Sitzung; U2 bis U7 |
| Anleitung für externe Adapter unter `docs/`, `harness/README.md` §Sensors, `harness/sensors/` | update | Vertragsfall und Sitzungsbedarf |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix, Stempel aus den Läufen |

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 | `PERS-CT-30` in ganzer Breite | wie `SPEC-441` Nr. 9 | Vertrag, beide Adapter | je Teilsatz eine |
| U2 | Geschützte Transaktion offen, Bindung geschlossen, Werkzeug versucht den Ausschluss | `false` bis Commit bzw. Rollback, danach `true` | Integration | Schutz hängt nur an der Sitzung |
| U3 | Bindungssitzung vom Server beendet, Arbeitsverbindung lebt | nächstes `protect` ist `UNAVAILABLE`, bevor `work` läuft; keine Zeile geschrieben | Integration | Bestätigung ausgelassen |
| U4 | Haltepunkt zwischen Schutz und Bestätigung, dazwischen Verlust und Ausschlussversuch | Ausschluss `false`; `protect` `UNAVAILABLE` | Integration | Bestätigung vor dem Schutz |
| U5 | Neue Bindung gleichen Namens, alte Bindung versucht zu schreiben | `UNAVAILABLE` | Integration | Bestätigung prüft den Namen statt der Sitzung |
| U6 | Verbindung der Bindung bricht, eigene Quelle liefert sofort eine neue | alte Bindung bleibt ungültig | Integration | stilles Wiederverbinden |
| U7 | Arbeitsvorrat der Größe eins | Arbeit gelingt; die Bindung belegt keinen Platz | Integration | Bindung aus dem Vorrat |
| U8 | `bind` mit mehreren Namen, einer ist ausgeschlossen | kein Name bleibt gesperrt | Vertrag, beide Adapter | Teilsperren bleiben |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 2 i): Bindung, Schutz, Ausschluss, Leerheit | U1 bis U8 |
| `SPEC-441` Nr. 9, `PERS-CT-30` | U1 |
| `SPEC-428` Nr. 8 a): Schutz bis Commit, Bestätigung auf der ursprünglichen Sitzung | U2 bis U6 |
| `SPEC-386` Nr. 6: Stellung zum Rechtezähler | Ausnahme: [slice-572](slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) K3 und K9 |
| DoD Port / Vertrag / PostgreSQL | U1 / U1, U8 / U2 bis U7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-771](slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) liegt in `done/`. Kein Slice in
`in-progress/` ändert den Hauptquelltext von `blf-api` (Ort: die Pläne in `in-progress/`). Ein Planreview dieses Slice
liegt unter `docs/reviews/` und ist eingearbeitet, und der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-572](slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der PostgreSQL-Adapter (U2 bis U7) geht als eigener Slice nach Port und Vertrag.
- `in-progress` → `open` (blockiert): Eine Zusage aus `SPEC-441` Nr. 2 i) lässt sich mit einer eigenen Sitzung nicht
  halten; der Architect entscheidet.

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

- Die Bestätigung auf der ursprünglichen Sitzung begrenzt womöglich den Durchsatz; die Messung trägt slice-572. —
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-testing`
und die Persistenz.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
