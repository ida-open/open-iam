# Slice slice-649: Offene Szenarien zu eigenen Vorteilen belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) (Fitness Function, Zeile „Autorisierungs-E2E“)

**Berührte Spec-Stellen:** `SPEC-399` (Szenarien in §3) · `SPEC-386` · `SPEC-402` · `SPEC-404`
— gelesen, nicht geändert.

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

**Ziel:** Jedes Szenario, mit dem [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) den Schutz vor Änderungen
zum eigenen Vorteil nachweist, läuft als Fall. Dieser Plan sammelt die Szenarien ohne Träger. Er ist für einen Lauf zu
groß und wird vor `next` klein geschnitten.

**Herkunft:** Befund V-11 der [Verifikation zu slice-582](../../../reviews/2026-12-23-slice-582-verifikation.md): Kein
Plan trägt diese Szenarien, und kein Fall nennt ihre Kennung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.
- Kein `POL-E2E-046` — das trägt
  [slice-647](slice-647-gleichzeitige-aenderungen-zum-eigenen-vorteil-in-zielen.md).
- Kein `REG-E2E-003` bis `REG-E2E-007` — sie tragen
  [slice-645](../in-progress/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md) und
  [slice-646](../in-progress/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md).
- Kein `SEC-55` und kein `SEC-56` — [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) und
  [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md). Den ganzen Katalog aus `SPEC-057`
  führt [slice-518](slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) aus.
- Kein eigenes Target für diese Szenarien: Das in der ADR genannte gibt es nicht; die Fälle laufen in `make
  e2e-embedded`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Szenarien:** Jedes Szenario aus §3 läuft in der Basiskomposition grün oder ist einem Slice zugewiesen, der es
      nennt. Die Liefer-Punkte je Teil legt der Schnitt vor `next` fest.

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
- [ ] **Security-Fälle:** `SEC-46`, `SEC-60` (`SPEC-057`) laufen vollständig in `make e2e-embedded`. Jeder Teilfall des
      Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle,
      bevor der Slice nach `in-progress/` geht.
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (neue Testklassen) | neu | Szenarien in §3 |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Szenarien und vorhandene Fälle** (gelesen am 2026-12-23). Kein vorhandener Fall belegt ein Szenario ganz; die
Unit-Fälle belegen die Prüfung, nicht Audit und Zustand am ganzen Weg. Ein Tag mit der Kennung des Szenarios fehlt
deshalb zu Recht. Der Schnitt gibt jeder Zeile ihre Zellen und roten Mutationen.

| Szenario | Schon durch Fälle belegt | Fehlt | Voraussetzung |
|---|---|---|---|
| `POL-E2E-014` | `OwnAdvantageSourcesTest`: Gruppe, Vorgesetzte, Abteilung, Dienstidentität, zweiter Principal, Gegenproben; `OwnAdvantageCommandTest`: neues Objekt | E2E-Lauf mit Audit; berechnetes Attribut im Befehl; Rollenänderung; zwei gleichzeitige Änderungen | Rollenänderung: `wave-005-iam`, übriges baubar |
| `POL-E2E-015` | `OwnAdvantageCommandTest`: Anlegen mit Relationen | Vertretung, Dienstidentität, `autoAdopt` | `wave-005-iam` |
| `POL-E2E-032` | `ProzessRechtePostgresTest`: Prozess beendet keine Zuweisung, die ein eigenes Verbot aufhebt | alle übrigen Wege des Entzugs, Rollenänderung, gleichzeitige Entzüge | `wave-005-iam` |
| `POL-E2E-035` | — | ganz; [slice-359](slice-359-aufwandsgrenze-bei-grossen-aenderungen-ohne-vorteil-messen.md) misst nur die Grenze und schließt das Szenario aus | Organisationsbefehle |
| `POL-E2E-037` | — | ganz; [slice-624](slice-624-ergebnis-nach-einer-aktivierung-unabhaengig-vom-zeitpunkt.md) schließt den Fall aus | keine bekannte |
| `POL-E2E-039` | — | ganz | Teil zu `beneficiary` prüfen |
| `POL-E2E-043` | — | ganz | [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) |
| `POL-E2E-044` | — | ganz | [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) |
| `POL-E2E-045` | Unit-Fälle zur Aufwandsgrenze und zu mehreren Aufträgen je Vermerk (slice-582, V3 bis V5) | E2E-Lauf, `QUARANTINED`, offene Restausdrücke mit ruhender Beziehung | keine bekannte |

**Satztabelle:** Der Schnitt vor `next` führt jeden Satz der Szenarien mit Zelle, Teststufe und roter Mutation.

| Satz | Ausgang |
|---|---|
| [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md), Fitness Function, Zeile „Autorisierungs-E2E“ | Szenarien der Tabelle darüber; `POL-E2E-046`: [slice-647](slice-647-gleichzeitige-aenderungen-zum-eigenen-vorteil-in-zielen.md) |
| dieselbe, Zeile „Security-Negativtests“ | `SEC-46`, `SEC-60`: DoD Security-Fälle; `SEC-55`: slice-583; `SEC-56`: slice-523; ganzer Katalog: slice-518 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Planner hat die Szenarien auf Slices mit je höchstens drei Liefer-Punkten
verteilt; jeder Teil nennt seine Zellen. Was heute baubar ist, kommt dabei in einen Teil für `wave-004-kern`.

**Start** (`next` → `in-progress`): Die Voraussetzungen des Teils nach der Tabelle in §3 liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Teil braucht mehr als einen Review.
- `in-progress` → `open` (blockiert): Ein Fall wird am gebauten Code rot; der Befund bekommt einen eigenen Slice.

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

- `POL-E2E-037` und Teile von `POL-E2E-014`, `-039` und `-045` prüfen Code, den es schon gibt; ein Fehler dort bliebe
  bis zu ihrem Fall unbemerkt. Der Schnitt zieht sie vor — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Durchstiche der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/folgepflicht-einer-adr-ohne-traeger`.

Alle berührten Sub-Areas GF.
