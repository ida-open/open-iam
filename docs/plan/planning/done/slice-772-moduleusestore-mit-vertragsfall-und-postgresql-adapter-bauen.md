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

**Verantwortlich:** Codex (slice-772)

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
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Bindung einer Komposition und kein Werkzeuglauf —
  [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).
- Kein Nachweis der Tabellen —
  [slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md); `provenEmpty`
  liest ihn.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Port:** `ModuleUseStore` steht in `blf-api` mit KDoc und Signaturstand.
- [x] **Vertrag:** `PERS-CT-30` läuft über das veröffentlichte Testkit am Speicherdouble und am PostgreSQL-Adapter (U1 a
      bis U1 h, U8) und steht im Katalog der Vertragsfälle.
- [x] **PostgreSQL:** Schutz und Ausschluss halten auch bei Verlust der Bindung, und die Bindung nimmt dem Arbeitsvorrat
      keinen Platz (U2 bis U7, U9 bis U11).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
| `blf/adapters/driven/blf-persistence-postgresql/src/main/`, `src/integration/` | neu / update | Adapter mit eigener Sitzung; U2 bis U7, U9 bis U11 |
| `tools/repo/ports/driven.tsv` | update | `blf-testing`, `module-use-store`, `ModuleUseStore`; dazu ein Lauf ohne den Adapter, der `make contract-test` rot macht |
| `docs/user/eigenen-adapter-schreiben.md` | update | Vertrag und zusätzliche Sitzung für eigene Persistenzadapter |
| `README.md`, `docs/plan/adr/README.md` | update | Anleitung zum neuen Port auffindbar machen |
| `harness/README.md` §Sensors, `harness/sensors/` | update | Vertragsfall und Sitzungsbedarf |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix, Stempel aus den Läufen |
| `blf/testing/blf-testing/src/testFixtures/`, `src/test/` | neu / update | Speicherdouble, Fehlerprobe und Erwartung des Vertragsberichts |
| `tools/repo/ports/katalogpruefung.awk`, `src/integration/ports` des PostgreSQL-Adapters | update | Umfang der geschlossenen Liste um einen Port erhöhen und denselben Port in der Adapterliste fordern |

**Abgleich auf `ff8f35448`:** `MemoryContracts` und `PersistenzVertragsfaelleTest` binden die beiden Aufbauten ein.
Die Vertragsliste unter dem Integrationsquellsatz, `ContractGateTest` und `ContractViolationTest` tragen die Kennung
und die negative Probe. Die Sperrzuordnung des Ausschlusses lebt je Transaktion in `JdbcTransaction` und
`MemoryTransaction`. Der Adapter prüft die Sitzung unter derselben Sperre wie die Freigabe mit fester Frist.

**Benannt statt gebaut:** Die drei Lieferpunkte betreffen allein den Port, seinen Vertrag und den Adapter.
Die Bindung der Komposition und die fachlichen Verbote der Mandantenverwaltung außerhalb der Modulsperre trägt für die
Austragung [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).
Der eigene Adapter läuft über U1 und U8, die fehlerhafte Ausführung über die negative Probe am Testdouble. Die
Freigabe einer inkompatiblen Version und die Verträge der übrigen Ports bleiben beim Release und ihren Vertragsfällen.
Die in §1 genannte Tabellenherkunft übernimmt der Adapter nach dem Stand von slice-771.

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 a | zwei Bindungen desselben Artefakts, je eine geschlossen; eine abweichende allein | Ausschluss `false`, solange eine der beiden besteht; mit der abweichenden allein `true` | Vertrag, beide Adapter | erste Freigabe löst alle; Name nicht verglichen |
| U1 b | geschützte Transaktion mit zwei Namen offen, Bindung geschlossen, je in Mandant und Installation, je Commit und Rollback | Ausschluss `false` bis zum Ende, danach `true` | Vertrag, beide Adapter | Schutz endet mit der Bindung oder umfasst nur einen Namen |
| U1 c | alte Bindung nach `close`, ein Replikat bindet neu | `protect` der alten bleibt `UNAVAILABLE` | Vertrag, beide Adapter | Prüfung über den Namen |
| U1 d | Ausschluss besteht, neue Bindung | Ablehnung vor Ende des Wartefensters unter Ausschluss; danach gelingt die Bindung | Vertrag, beide Adapter | `bind` wartet auf die Freigabe |
| U1 e | erste Bindung zweimal geschlossen, zweite offen | Ausschluss `false` | Vertrag, beide Adapter | zweites Schließen gibt die andere frei |
| U1 f | `provenEmpty` unter eigenem Ausschluss: leer mit Nachweis, ohne Nachweis, mit Daten, unbekanntes Artefakt | `true`, `false`, `false`, `false`; die Transaktion bleibt verwendbar | Vertrag, beide Adapter | fehlender Nachweis zählt als leer; Abbruch statt `false` |
| U1 g | `provenEmpty` ohne eigenen Ausschluss | Programmfehler vor dem Zugriff | Vertrag, beide Adapter | Prüfung entfernt |
| U1 h | `tryExclude` und `provenEmpty` im Mandantenraum | je `ScopeViolation` vor dem Zugriff | Vertrag, beide Adapter | Geltungsraum nicht geprüft |
| U2 | Geschützte Transaktion offen, Bindung geschlossen, Werkzeug versucht den Ausschluss | `false` bis Commit bzw. Rollback, danach `true` | Integration | Schutz hängt nur an der Sitzung |
| U3 | Bindungssitzung vom Server beendet, Arbeitsverbindung lebt | nächstes `protect` ist `UNAVAILABLE`, bevor `work` läuft; keine Zeile geschrieben | Integration | Bestätigung ausgelassen |
| U4 | Haltepunkt zwischen Schutz und Bestätigung, dazwischen Verlust und Ausschlussversuch | Ausschluss `false`; `protect` `UNAVAILABLE` | Integration | Bestätigung vor dem Schutz |
| U5 | Neue Bindung gleichen Namens, alte Bindung versucht zu schreiben | `UNAVAILABLE` | Integration | Bestätigung prüft den Namen statt der Sitzung |
| U6 | Verbindung der Bindung bricht, eigene Quelle liefert sofort eine neue | alte Bindung bleibt ungültig | Integration | stilles Wiederverbinden |
| U7 | Arbeitsvorrat der Größe eins | Arbeit gelingt; die Bindung belegt keinen Platz | Integration | Bindung aus dem Vorrat |
| U8 | `bind` mit mehreren Namen, einer ist ausgeschlossen | `bind` scheitert sofort mit `TransactionFailed(UNAVAILABLE)`; kein Name bleibt gesperrt, keine Sitzung offen | Vertrag, beide Adapter | Teilsperren bleiben; `bind` wartet |
| U9 | Sitzungsdouble liefert sofort `false` und zeichnet die Prüffrist auf | `UNAVAILABLE`, Sitzung geschlossen, kein zweiter Versuch, Argument exakt fünf Sekunden | Integration | Bestätigung ohne Frist oder Wiederverwendung einer ungültigen Bindung |
| U10 | `close` gleichzeitig mit einer Bestätigung | Schließen kehrt erst nach positiver Bestätigung zurück; die geschützte Arbeit hält den Ausschluss bis zum Ende auf | Integration | Bestätigung und Freigabe ohne gegenseitigen Ausschluss |
| U11 | `provenEmpty` unter eigenem Ausschluss bei leeren Tabellen: Nachweis verändert, Nachweis eines anderen Stands, Tabelle des Nachweises fehlt | je `false`; die Transaktion bleibt verwendbar | Integration | Ausnahme aus dem Lesen des Nachweises bricht ab |

U9 setzt die Antwort des Treibers auf `false` und liest am Aufruf die gesetzte Frist von fünf Sekunden.
U1 d prüft beide Mengen mit `Background` und dem Wartefenster von `ContractTiming`. U8 begrenzt den Aufruf
unter Ausschluss im Integrationslauf. U10 lässt die Freigabe nach positiver Antwort während der noch offenen Bestätigung
anlaufen und beobachtet ihre Rückkehr erst nach dem Ende der Bestätigung.

**Festlegungen:** `bind` wartet nicht: Hält ein Werkzeug den Ausschluss, scheitert es sofort und gibt frei, was es schon
hält. Die Komposition macht daraus in
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md)
`PORT_UNAVAILABLE`. Die Schlüssel der Sperren bildet `AdvisoryLockKeys` in einem eigenen Namensraum, in dem Bindung,
Schutz und Ausschluss denselben Schlüssel verwenden.

`provenEmpty` teilt mit `inspect` das Lesen von Nachweis und Tabellen, nicht das Fehlerverhalten: Ein fehlender oder
unvollständiger Nachweis ist `false` ohne Abbruch; allein ein Lesefehler der Datenbank bricht ab. Den Nachweis liest
`ModuleOriginProof.read`; es liefert ohne Zeile `null` und wirft bei verändertem oder standfremdem Nachweis, was
`provenEmpty` als `false` meldet. Fehlt die Tabelle `blf_installation_module_origin`, ist das ebenso `false`; die
Abfrage darf die Transaktion nicht abbrechen (`ModuleOriginProof.exists`). `provenEmpty` kennt allein den Namen des
Artefakts: Ob der Nachweis jede deklarierte Tabelle nennt, prüft weiter `inspect`. Den Nachweis im Aufbau von U1 f
richtet dieselbe Fixture ein wie bei `PERS-CT-33`.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 2 i): Bindung, Schutz, Ausschluss, Leerheit, Prüffrist, Ausschluss von Bestätigung und Freigabe | U1 a bis U11 |
| `SPEC-441` Nr. 9, `PERS-CT-30` | U1 a bis U1 h |
| `SPEC-428` Nr. 8 a): Schutz bis Commit, Bestätigung auf der ursprünglichen Sitzung | U2 bis U6, U9, U10 |
| `SPEC-386` Nr. 6: Stellung zum Rechtezähler | Ausnahme: [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) K3 und K9 |
| DoD Port / Vertrag / PostgreSQL | U1 a bis U1 h / U1 a bis U1 h, U8 / U2 bis U7, U9 bis U11 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) liegt in `done/`.
Kein Slice in `in-progress/` ändert den Hauptquelltext von `blf-api` (Ort: die Pläne in `in-progress/`). Das
[Planreview](../../../reviews/2026-12-25-slice-772-plan-review.md) ist bestanden und eingearbeitet. Der Nutzer hat den
Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-771.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der PostgreSQL-Adapter (U2 bis U7, U9 bis U11) geht als eigener Slice nach Port und
  Vertrag.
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
  **Ausgang:** weiter offen. Die Messung von Durchsatz und Sitzungen im selben Schreibprofil liegt bei
  [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) §2 und §3.
  [Beleg](../observations/BEO-ALL/aufwand-der-modulschreibbindung-ungemessen/evidence/slice-772.md).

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

**2026-12-28** · Der Port und sein Vertrag stehen Adapterautoren zur Verfügung. Derselbe Vertragsfall läuft im
Speicher und auf PostgreSQL. Die Bindung belegt eine eigene Sitzung. Nach Sitzungsverlust weist der Adapter neue
Schreibarbeit ab. Bereits geschützte Namen bleiben bis zum Ende der Transaktion gesperrt.

Das [Review](../../../reviews/2026-12-28-slice-772.md) führte zu engeren Proben für die Wartezeit, den
Zeitpunkt der Freigabe und den Schutz mehrerer Namen.
Die [Nachschau](../../../reviews/2026-12-28-slice-772-nachschau.md)
schließt F-1 bis F-5.
Die [Verifikation](../../../reviews/2026-12-28-slice-772-verifikation.md) bestätigt die drei Lieferpunkte
und die Gegenproben mit 30 erkannten Fehlern und zwei grünen Kontrollen.
Die [Validierung](../../../reviews/2026-12-28-slice-772-validierung.md) belegt den Vertrag aus Sicht der Adapterautoren.
Die persönliche Betreiberabnahme steht aus. Die Einbindung beim Start und das Austragen übernimmt
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).

**Läufe** · Das Testkit und der PostgreSQL-Adapter bestanden den Vertrag im Lauf mit 602 erfolgreichen Fällen.
Alle fünf Integrationseinheiten bestanden. Auf `main` bei `3a9514a90` liefen `make stempel-check` und
`make gates` mit Exit 0. Alle Integrations- und Generatoreinheiten hatten gültige Stempel. Der Vergleich mit dem
Startstand berührt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die E2E-Läufe entfallen.

**Lerneintrag** · Für eine Zusage zur Reihenfolge prüft der Test die Rückkehr des konkurrierenden Aufrufs,
während er die Bestätigung noch offen hält. Die Sperre der Transaktion kann eine vorzeitige Freigabe der
Sitzung verdecken. U10 beobachtet deshalb beide Zeitpunkte getrennt. Bei mehreren Namen braucht jeder Name
vor und nach Commit und Rollback eine eigene Ausschlussprobe.

**Register** · F-4 ist neu. Die übrigen Belege ergänzen die bestehenden Klassen. Die Wellen-Closure prüft
die drei Paarungen.

- [F-1 und F-2](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-772.md)
- [F-3](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-772.md)
- [F-4](../observations/BEO-ALL/falltabelle-beschreibt-anderen-ablauf/evidence/slice-772.md)
- [F-5](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-772.md)
- [§6](../observations/BEO-ALL/aufwand-der-modulschreibbindung-ungemessen/evidence/slice-772.md)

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

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, gegen das
[Register](../observations/README.md) auf `61f87b5aa` geprüft: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`.

Alle berührten Sub-Areas GF.
