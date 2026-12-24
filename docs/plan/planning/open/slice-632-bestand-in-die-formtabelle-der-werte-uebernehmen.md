# Slice slice-632: Bestand in die Formtabelle der Werte übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln,
c)) · [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Konsequenzen)

**Berührte Spec-Stellen:** `SPEC-256` Nr. 9 f) · `SPEC-235` Nr. 7 e) · `SPEC-124` — gelesen, nicht geändert.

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

**Ziel:** Richtet eine Bereitstellung die Tabelle `pfv_` an einem Typ mit Objekten ein, übernimmt sie den Bestand.
Läuft dabei noch ein Prozess oder ist ein Ereignis zu einer Objektänderung offen, bricht sie ohne Wirkung ab.

**Warum ein eigener Slice:** Der Schritt läuft einmal je Installation und berührt weder Speicher noch Auswertung. Es
gibt noch kein Release; betroffen sind heute nur Entwicklungsbestände.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Formen für frühere Werte unter weiteren Schlüsseln — sie sind ohne Klartext nicht bildbar; eine frühere
  Version erhält nur ihre eigene Form.
- Keine Spalte für `stepDeferrals` —
  [slice-633](../in-progress/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übernahme:** Ein Target richtet `pfv_` in einer Transaktion ein und füllt sie nach `SPEC-256` Nr. 9 f).
- [ ] **Abbruch:** Eine Instanz in `RUNNING` oder ein offenes `ObjectChanged.v2` bricht den Lauf vor jeder Wirkung ab;
      die Meldung nennt Art und Zahl, keine Werte.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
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
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/` (neuer Lauf nach dem Muster von `ObjectVersionProvenanceUpgrade.kt`) | neu | Prüfung, DDL aus der Ableitung, Übernahme |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/` (neue Klasse für Prüfung und Übernahme nach dem Muster von `PostgresStandCauseUpgrade.kt`) | neu | SQL des Adapters |
| `tools/repo/`, `repo.mk` | neu / update | Target und Skript |
| Integrationstest neben `StandCauseUpgradeIntegrationTest.kt`, Ausgangsstand unter `src/integration/fixtures/ddl/` | neu | Zellen B1 bis B6 |
| `docs/referenzanwendung/registry-text-upgrade.md`, `harness/README.md` §Sensors | update | Bedienung und Targetzeile |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 6 Kotlin-Dateien.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | Objekt mit geltendem Wert und Formen unter `k1` und `k2` | beide Zeilen aus `pfm_` stehen unter der Form des geltenden Werts | Integration | Ablage unter der jeweiligen Form |
| B2 | frühere Version mit anderem Wert; dieselbe Form in mehreren Versionen | je verschiedener Form eine Zeile unter sich selbst, mit der `keyId` aus der Form | Integration | frühere Versionen fehlen; Lauf scheitert an der doppelten Form |
| B3 | Version ohne Wert, `TOKENIZED`-Wert, zweiter Mandant mit gleicher Kennung | keine Zeile für die ersten beiden; Zeilen je Mandant getrennt | Integration | jede Form wird übernommen; Mandant fehlt |
| B4 | Instanz in `RUNNING`; je eine in `COMPLETED`, `FAILED`, `ABORTED` | `RUNNING` bricht ab, Tabelle nicht angelegt; die übrigen nicht | Integration | Prüfung nach der Einrichtung; jede Instanz bricht ab |
| B5 | `ObjectChanged.v2` ungesendet; gesendet, aber bei einem Verbraucher noch offen; ganz verarbeitet; anderes Ereignis offen | die ersten beiden brechen ab, die übrigen nicht | Integration | nur `sentAt` zählt |
| B6 | Abbruch mitten in der Übernahme; zweiter Lauf nach Erfolg; Typ ohne Objekte | keine Teilwirkung; zweiter Lauf ändert nichts; leere Tabelle | Integration | mehrere Transaktionen; zweiter Lauf scheitert |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-256` Nr. 9 f) Satz 1: Zeilen aus `pfm_` unter der Form des geltenden Werts | B1 |
| f) Satz 1: jede Form einer früheren Version unter sich selbst | B2, B3 |
| f) Satz 2: Abbruch bei `RUNNING` oder offenem `ObjectChanged.v2`, ohne Wirkung | B4, B5, B6 |
| f) Satz 3: Grund | Ausnahme: Begründung, keine Zusage |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Konsequenzen: Zeitpunkt ohne laufende Instanz und ohne offenes Ereignis; nur eigene Form | B2, B4, B5 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function | Ausnahme: Keine Zeile dort prüft den Bestand; Träger ist diese Matrix |
| DoD Übernahme / Abbruch | B1 bis B3, B6 / B4, B5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) liegt
in `done/`. Der Slice hält
[slice-615](slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
[slice-635](slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) nicht auf.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Bedienung (Target, Skript, Doku) und Übernahme trennen sich.
- `in-progress` → `open` (blockiert): Ob ein Ereignis abgeschlossen verarbeitet ist, lässt sich an der Datenhaltung
  nicht ablesen; dann geht die Frage an den Architect.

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

- Zwischen Prüfung und Übernahme könnte ein Prozess starten; der Lauf hält die Anlage so lange gesperrt oder läuft bei
  angehaltener Anwendung — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert
`blf-persistence-postgresql`, die Referenzanwendung und `tools/repo`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: keine passende offene Beobachtung.

Alle berührten Sub-Areas GF.
