# Slice slice-706: Entzugswege unter Validierungen im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
(Entzug trotz Validierung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) (Fitness Function, Zeile „Regel-E2E“)

**Berührte Spec-Stellen:** `SPEC-466` (`REG-E2E-014`) · `SPEC-461` Nr. 3 b), d), e) und f) · `SPEC-340` Nr. 3 d) (2)
und Nr. 7 · `SPEC-403` Nr. 4 · `SPEC-424` Nr. 4 und Nr. 6 a) · `SPEC-312` Nr. 3 b) und Nr. 4 · `SPEC-123` — gelesen,
nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `REG-E2E-014` läuft vollständig mit PostgreSQL in der Basiskomposition: Keine Validierung hält einen Entzug
oder das Zurückschreiben eines berechneten Werts auf, gleich auf welchem Weg. Jedes andere Entfernen bleibt geprüft.

**Warum ein eigener Slice:** Das Szenario braucht alle Entzugswege, den Quellenlauf und das Bestätigen zusammen. Jeder
Weg entsteht in einem anderen Slice und ist dort für sich belegt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Keine Fälle anderer Teststufen — die Wege belegen
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) (V1 bis V3) und
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) (V1), den Schreibvertrag
  [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md).
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das den Fall dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Entzugswege:** Jeder Entzug aus `REG-E2E-014` gelingt unter jeder der drei Validierungen (W1 bis W7).
- [ ] **Quellenlauf und Zurückschreiben:** Der Lauf setzt allein das Austrittsdatum; das berechnete Attribut folgt dem
      Entzug bis in Recht und Zuordnung, auch unbestimmt und bestätigt (Q1, Q2, B1 bis B3).
- [ ] **Gegenproben:** `deleteRelation`, `DELETE_RELATION` und die Übergabe eines Pakets werden abgewiesen
      (G1 bis G3).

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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (zwei neue Testklassen und ein gemeinsamer Aufbau; `ValidierungDurchstichTest.kt` als Vorbild) | neu | W1 bis W7; Q1, Q2, B1 bis B3, G1 bis G3 |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 3 Kotlin-Dateien, keine im Hauptcode.

**Zustandsraum:** Weg (W1 bis W7, Q1, Q2) × Validierung auf `identity`:

- (a) sie trifft nach dem Entzug zu,
- (b) sie lehnt bei ruhender Beziehung allein in einer der beiden Sichten ab,
- (c) ihre Auswertung scheitert.

Jede Zelle W, Q und B läuft je einmal unter (a), (b) und (c), an einer Identität mit einem Zugriff aus einer Anfrage.

**Gemeinsame Erwartung E** für W, Q und B: kein `VALIDATION_RULE_REJECTED`, kein Fehler der Auswertung, und
`evaluations` nennt keine Validierung.

**Matrix nach Klassen** (alle in `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W1 | Austritt von Hand: `DEACTIVATE` mit `LEFT` | E; `DISABLED` mit `LEFT`, Zugriff `ENDED` mit `LIFECYCLE`, Beziehung entfernt | E2E | Austritt entfernt mit `APPLY` |
| W2 | fälliger Austritt: `EXIT_DUE` | wie W1 | E2E | allein der Weg von Hand nutzt `NONE` |
| W3 | Fristende des Zugriffs | E; Zugriff `ENDED` mit `EXPIRED`, Beziehung entfernt | E2E | Worker entfernt mit `APPLY` |
| W4 | `AccessGrantPort.revoke` | E; Beziehung entfernt | E2E | `revoke` mit `APPLY` |
| W5 | Ausführung einer Anfrage `REVOKE` | E; Beziehung entfernt | E2E | Ausführung mit `APPLY` |
| W6 | Kampagne: Entscheidung `REVOKE` | E; Position `REVOKED`, Beziehung entfernt | E2E | Entscheidung mit `APPLY` |
| W7 | Kampagne: `autoRevoke` nach der Frist | E; Beziehung entfernt | E2E | allein die Entscheidung nutzt `NONE` |
| Q1 | Quellenlauf mit Austrittsdatum und abgewiesenem Attributwert, verknüpfte Identität | E; allein das Austrittsdatum ist gesetzt; `REJECTED` mit `INVALID` und `EXIT_APPLIED` | E2E | Ablehnung verwirft auch das Datum; Attributwert wird geschrieben |
| Q2 | wie Q1, unverknüpfte Identität | wie Q1, zusätzlich `LINKED` | E2E | Verknüpfung oder ihr Ausgang fehlt |
| B1 | berechnetes Attribut aus den entzogenen Beziehungen, das Berechtigungsmodell und Abbildung lesen | E; Auftrag der Neuberechnung `COMPLETED`; Recht und Zuordnung folgen dem neuen Wert | E2E | Zurückschreiben mit `APPLY` |
| B2 | wie B1, der neue Wert ist `UndeterminedValue` | E; Auftrag `COMPLETED`; das Recht entfällt, die Zuordnung folgt der Abbildung | E2E | Setzen des unbestimmten Werts mit `APPLY`; alter Wert gewährt weiter |
| B3 | wie B2, danach bestätigt eine berechtigte Person den Wert | E; Bestätigung gelingt; Recht und Zuordnung folgen dem Wert | E2E | Bestätigen mit `APPLY` |
| G1 | `deleteRelation` unter (a), (b) und (c) | (a), (b) `VALIDATION_RULE_REJECTED`; (c) Fehlercode der Auswertung; die Beziehung besteht | E2E | jedes Entfernen nutzt `NONE`; bei (b) zählt allein eine Sicht |
| G2 | `DELETE_RELATION` eines Prozesses unter (a), (b) und (c) | wie G1 | E2E | Prozessweg nutzt `NONE` |
| G3 | Übergabe eines Pakets, dessen Validierung ein berechnetes Attribut nennt: am Objekt selbst; über einen Pfad | `RULE_PACKAGE_REJECTED` mit `ruleId`; der aktive Stand bleibt | E2E | allein das eigene Objekt wird geprüft |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `REG-E2E-014`, Aufbau: Validierungen je einmal zutreffend, mit ruhender Beziehung, mit scheiternder Auswertung | (a), (b), (c) in jeder Zelle W, Q, B, G1 und G2 |
| `DEACTIVATE` mit `LEFT`; `EXIT_DUE`; Fristende; `AccessGrantPort.revoke`; Anfrage `REVOKE`; Entzug und `autoRevoke` einer Kampagne | W1; W2; W3; W4; W5; W6 und W7 |
| Lauf einer führenden Quelle, verknüpft und unverknüpft | Q1; Q2 |
| berechnetes Attribut, auch mit `UndeterminedValue` und bestätigtem Wert | B1; B2; B3 |
| Gegenproben `deleteRelation` und `DELETE_RELATION` | G1; G2 |
| Übergabe eines Pakets, am Objekt selbst und über einen Pfad | G3 |
| Erwartung: kein `VALIDATION_RULE_REJECTED`, keine Validierung in `evaluations` | E in W, Q und B |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function, Zeile „Regel-E2E“: `REG-E2E-014` in `make e2e-embedded` | alle Zellen; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Entzugswege / Quellenlauf und Zurückschreiben / Gegenproben | W1 bis W7 / Q1, Q2, B1 bis B3 / G1 bis G3 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und in `done/` liegen:

- [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) (Entzug ohne Validierung) und
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) (Austritt): W1, W2,
- [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) (Zugriffe, Fristende,
  Widerruf, Anfrage `REVOKE`): W1 bis W5,
- [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) (Kampagne): W6, W7,
- der Teil von [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) mit dem
  Quellenlauf und [slice-460](slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) (Verknüpfung): Q1, Q2,
- [slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) (Abbildung): B1 bis B3;
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) aus `wave-014-nachtraege-am-kern`
  (Bestätigen): B3,
- [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
  [slice-696](../in-progress/slice-696-validierungen-am-prozessbefehl-auswerten.md) (Validierung am Objektport und am
  Prozessbefehl): G1 bis G3.

Der Planner liest §3 dann gegen den Stand auf `main`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das den Fall in der
verteilten Komposition wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Q1, Q2 und B1 bis B3 gehen in einen eigenen Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Ein Fall wird durch den Hauptcode rot; der Befund bekommt einen eigenen Slice, auf
  den dieser wartet.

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

- Der Start hängt am letzten von zehn Slices; bis dahin ist jeder Weg allein in seinem Slice belegt —
  **Ausgang:** bei der Closure.
- Der Aufbau zu (b) braucht je Weg eine ruhende Beziehung, die der Entzug nicht selbst entfernt; sonst prüft der Fall
  (b) nichts. Der Aufbau belegt je Fall, dass `deleteRelation` dort abgewiesen würde (G1) — **Ausgang:** bei der
  Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein den E2E-Quellsatz
unter `referenzanwendung/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (das
Szenario stand in der Spezifikation und in keinem Plan).

Alle berührten Sub-Areas GF.
