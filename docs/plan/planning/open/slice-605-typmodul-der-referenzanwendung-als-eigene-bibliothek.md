# Slice slice-605: Typmodul der Referenzanwendung als eigene Bibliothek führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle, wie slice-075).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0002](../../adr/0002-code-first-objektmodell.md) · [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)

**Berührte Spec-Stellen:** `SPEC-253` Nr. 1, Nr. 4 und Nr. 8 b) · `SPEC-076` d) · `SPEC-082` (`ARCH-NEG-12`) ·
`SPEC-428` Nr. 8 · `SPEC-542` Anm. 10 Nr. 7 — gelesen, nicht geändert.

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

**Ziel:** Die zusätzlichen Attribute, mit denen die Referenzanwendung `identity` erweitert, stehen in einem eigenen
Typmodul. Dieselben Prüfungen wie bei den Typmodulen der IAM-Module gelten dann auch dort.

**Herkunft:** [slice-075](../in-progress/slice-075-test-fuer-logik-im-typmodul.md) §6, Frage an den Architect; geprüft
an Spezifikation und Code am 2026-12-22. Es gibt noch kein Release.

**Warum ein eigener Slice:** Heute liegen `ReferenceIdentityTypes` und `ReferenceIdentity` im Hauptquellsatz der
Referenzanwendung. `SPEC-253` Nr. 1 verlangt eine eigene Bibliothek und Nr. 8 b) die Erweiterung im Typmodul der
Anwendung; eine Ausnahme für die Referenzanwendung steht dort nicht. Der Umzug ändert kein Attribut und ist allein
prüfbar.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Beschreibung statt Klassen und kein Laden über `ServiceLoader` in der Basiskomposition —
  [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) stellt das für alle Typmodule um.
- Kein Umzug von `NeutralTypes` (`BlfModelComposition.kt`) — eine zweite Liste von Typen für die Messung, die nicht in
  den Bestand der Basiskomposition geraten darf. Ob auch sie eine eigene Bibliothek wird, fragt §6.
- Kein Umzug der Typen in den Testquellsätzen — sie gehören zum jeweiligen Fall.
- Kein neues oder geändertes Attribut — ein anderer Vorgang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Modul:** Ein eigenes Gradle-Projekt führt `ReferenceIdentity` und seinen Provider und hängt allein von `blf-api`
      ab. Die Basiskomposition bindet es als eigenes Artefakt; Snapshot und Version von `identity` bleiben gleich.
- [ ] **Prüfungen:** Die Regeln für Typmodule in `.a-check.yml` (Allowlist, Sperrliste, Liste der Importe, soweit schon
      da) und der Test auf Logik aus [slice-075](../in-progress/slice-075-test-fuer-logik-im-typmodul.md) erfassen das
      Modul; je ein Beispiel bzw. eine Gegenprobe wird rot.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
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
- [ ] Trigger-Audit: §7 nennt den Ausgang zu
      [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) §Re-Evaluierungs-Trigger:
      Trigger „ein Modul mit der Rolle Deklaration, das kein IAM-Modul ist“ eingetreten durch die Typmodule der
      Referenzanwendung. Ausgang: bestätigt. Das Verbot der Kante Kern → Typmodul trägt `SPEC-279` Nr. 5 für jedes
      Typmodul; die neuen Module stehen in der Schicht der Typmodule, ohne neue Kante aus dem Kern. Die ADR bleibt
      unverändert.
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
| Gradle-Projekt des Typmoduls (Vorschlag `referenzanwendung-typen/`, siehe §6) | neu | `ReferenceIdentity`, Provider, Diensteintrag |
| `settings.gradle.kts`, `tools/repo/architecture-settings.gradle.kts`, `tools/repo/architecture-referenzanwendung.gradle.kts`, `referenzanwendung/build.gradle.kts` | update | Projekt und Abhängigkeit |
| `.a-check.yml`, Beispiele von `make architecture-fixtures` | update | Schicht der Typmodule, Allowlist der Build-Datei, Quellwurzel, Zonen |
| `referenzanwendung/src/main/` (`ReferenceIdentityTypes.kt`, `Basiskomposition.kt`, `ReferenceModuleRegistry.kt`) | update | Datei entfällt; Import; Name des Artefakts |
| Test aus slice-075 in `blf/testing/blf-testing/` | update | Sollmenge der Module führt das neue Verzeichnis |
| `referenzanwendung/src/test/`, `referenzanwendung/src/durchstich/` | update | Fälle, die den Artefaktnamen nennen (`KompositionsStartTest.kt`, `ModuleRegistryPostgresTest.kt`) |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Schema (Unit) | Snapshot und Version von `identity` vor und nach dem Umzug gleich | ein Attribut fehlt; `x_display_name` ohne `@Calculated` |
| Registrierung | Basiskomposition mit dem Artefakt; Artefakt nicht gebunden | Provider nicht übergeben; alter Artefaktname |
| Architektur | Adaptermodul in der Build-Datei; gesperrter Name im Quelltext | Modul fehlt in der Schicht; Zone schließt das Verzeichnis aus |
| Logik | Getter mit Rumpf im neuen Modul, in einer Wegwerfkopie | Modul fehlt in der Sollmenge des Tests |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-075](../in-progress/slice-075-test-fuer-logik-im-typmodul.md) liegt in
`done/`, der Architect hat Ort und Name des Moduls bestätigt (Antwort hier in §3), und kein Slice in `in-progress/`
nennt in §3 `.a-check.yml` oder `Basiskomposition.kt` als Datei, die er ändert.

**Bindung nach außen:** [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) startet erst, wenn dieser
Slice in `done/` liegt. [slice-604](slice-604-schalter-von-a-check-uebernehmen.md) und
[slice-078](slice-078-zonenregeln-fuer-audit-pseudonym-schluessel-und-processstepport.md) ändern ebenfalls
`.a-check.yml`; sie laufen nacheinander, in freier Reihenfolge.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Wechsel des Artefaktnamens braucht ein Upgrade des Modulverzeichnisses; es geht
  in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Die Architekturprüfung kann das Modul nicht als Typmodul führen, ohne die Regel zu
  ändern; der Architect entscheidet.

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

- **Fragen an den Architect:** (1) Ort: Unter `referenzanwendung/` nimmt `composition_root` das Modul aus den Regeln;
  daneben fehlt es in den Auslösern der E2E nach `SPEC-542` Anm. 10 Nr. 7. Empfehlung: `referenzanwendung-typen/` neben
  der Referenzanwendung und ein Eintrag bei den Auslösern. (2) Gilt `SPEC-253` Nr. 1 auch für `NeutralTypes` der
  Messung? — **Ausgang:** bei der Closure.
- Eine bestehende Entwicklungsdatenbank führt im Modulverzeichnis den bisherigen Artefaktnamen `referenzanwendung`. Es
  gibt noch kein Release; die Closure nennt, ob eine Neueinrichtung nötig ist — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert das neue Typmodul, die
Referenzanwendung und die Architekturprüfung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
Typmodule aufgezählt sind).

Alle berührten Sub-Areas GF.
