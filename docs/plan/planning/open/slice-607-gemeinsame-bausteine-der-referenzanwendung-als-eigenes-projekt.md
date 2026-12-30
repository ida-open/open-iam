# Slice slice-607: Gemeinsame Bausteine der Referenzanwendung als eigenes Projekt führen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-018-aufteilung-der-referenzanwendung](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 7 c) und d) · `SPEC-061` · `SPEC-076` · `SPEC-279` Nr. 2 · `SPEC-539` ·
`SPEC-542` Anm. 10 Nr. 2 — gelesen, nicht geändert.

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

**Ziel:** Was beide Kompositionen für ihre Verdrahtung brauchen, steht in `referenzanwendung-bausteine`: Aufbau des
Modulverzeichnisses, Einrichtung und Upgrade des Schemas, Freigabe von Regelpaketen. Das Projekt kennt weder eine
Komposition noch ein Typmodul oder ein IAM-Modul.

**Herkunft:** `SPEC-283` Nr. 6 d) und Nr. 7 mit dem Review dazu vom 2026-12-22 (Nachtrag 2); der Bestand ist am selben
Tag im Code geprüft. Es gibt noch kein Release.

**Warum ein eigener Slice:** Ohne die Bausteine müsste die Mess-Komposition von der Basiskomposition abhängen. Der
Auszug ist ohne neues Verhalten allein prüfbar;
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) setzt darauf auf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Umzug der Mess-Komposition —
  [slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md).
- Kein weiterer Baustein — die Liste der drei Aufgaben ist in `SPEC-283` Nr. 7 c) geschlossen. Was nur eine Komposition
  nutzt, bleibt bei ihr. Den Quellsatz `messung` der Bausteine legt slice-606 beim Umzug der Messung an; einen Driving
  Adapter wie `RecalculationWorker` kennt das Projekt in keinem Quellsatz.
- Kein geändertes Verhalten — allein Ort und Parameter ändern sich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Projekt:** `referenzanwendung/referenzanwendung-bausteine/` führt die drei Aufgaben im Paket nach `SPEC-283` Nr.
      7 c). Modulverzeichnis und Einrichtungspläne bekommen Artefakte, Teilnehmer und Typen von der Komposition; kein
      Name einer Komposition oder eines IAM-Moduls steht mehr darin.
- [ ] **Prüfungen:** Sollform, Quellwurzeln, Textmuster zu `ARCH-NEG-29` und `ARCH-NEG-30`, die verbotenen Kanten der
      Integration und die Abdeckung kennen das Projekt; je Regel wird eine Gegenprobe rot.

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
| `referenzanwendung/referenzanwendung-bausteine/` | neu | Build-Datei; Hilfen und ihre Unit-Fälle |
| `ReferenceModuleRegistry.kt` | teilen | Der Aufbau zieht um. Die Zuordnung von IAM-Klassen und Providern zu Artefakten und der Name `Basiskomposition` im Klassenlader bleiben bei der Basiskomposition und werden übergeben |
| `Freigabe.kt` | umziehen | Die Vorgabewerte `Basiskomposition.INSTALLATION_ID` und `Basiskomposition.PROZESS_DEKLARATIONEN` entfallen; alle Aufrufer übergeben beide Werte |
| `StandCauseUpgradePlan.kt`, `komposition/StandCauseUpgrade.kt`, `ObjectVersionProvenanceUpgrade.kt`, `RegistryTextUpgrade.kt`, `RegistryTextUpgradePlan.kt` | umziehen oder bleiben | Einrichtung und Upgrade; was allein die Basis nutzt, bleibt. `CatalogBoundUpgradePlan` steht heute in einer dieser Dateien |
| `Referenzschema.kt`, `LegacyStandCauseSetup.kt` | teilen | Die allgemeinen Ergänzungen ziehen um. Die Profile `legacy`, `modell` und `registry` nennen Kompositionen und bleiben vorerst |
| `settings.gradle.kts`, `referenzanwendung/build.gradle.kts`, `tools/repo/architecture-settings.gradle.kts`, Sollformen `tools/repo/architecture-<Projekt>.gradle.kts` | update | Projekt, Kanten nach `SPEC-283` Nr. 7 d), eine Sollform je Projekt; die Testkante auf die Test-Fixtures bleibt allein bei `referenzanwendung` (`SPEC-061`) |
| `.a-check.yml` | update | Quellwurzeln, Sollform; erlaubte Orte zu `ARCH-NEG-29` und `ARCH-NEG-30`: in den Bausteinen allein `ARCH-NEG-30` und allein im Paket für Einrichtung und Upgrade des Schemas; zu `ARCH-NEG-11` und `ARCH-NEG-20` kein erlaubter Ort in den Bausteinen |
| `tools/repo/architecture/beispiele/`, `tools/repo/architecture-fixtures.sh`, `tools/repo/stempel.sh` | update | Rotes Beispiel zur neuen Sollform; beide Skripte nennen heute allein `architecture-referenzanwendung.gradle.kts` |
| `build-logic/src/main/kotlin/openiam.integration.gradle.kts`, `tools/repo/integration-probe.sh` | update | Verbotene Kante ist heute allein `:referenzanwendung`; gemeint ist jedes Projekt nach `SPEC-283` Nr. 6 und Nr. 7 |
| `tools/repo/coverage/untergrenzen.txt` mit dem Pin zu `SPEC-539` | update | Eintrag des neuen Projekts nach der Regel dort; `referenzanwendung` bleibt bei 80, die Tests der umgezogenen Klassen ziehen deshalb mit |
| `referenzanwendung/src/test/`, `referenzanwendung/src/durchstich/`, `referenzanwendung/src/messung/` | update | Importe und Aufrufe von `Freigabe`; Fälle, die umziehen, mit „Fall → Ziel“ |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Modulverzeichnis | ein Provider je Artefakt; zwei Provider mit einem Namen; Provider ohne Eigentümer | übergebene Zuordnung wird nicht gelesen; doppelter Name geht durch |
| Freigabe | Nachweis je Installationskennung und Deklarationen beider Kompositionen | fester Vorgabewert der Basis |
| Kanten | Bausteine mit Kante auf ein Typmodul, ein IAM-Modul, eine Komposition und auf die Test-Fixtures; Integration mit Kante auf die Bausteine | Sollform fehlt unter `shapes`; Prüfung nennt allein `:referenzanwendung` |
| Textmuster | in den Bausteinen je Regel (`ARCH-NEG-29`, `ARCH-NEG-30`) im Schemapaket und außerhalb; erlaubt ist allein `ARCH-NEG-30` im Schemapaket; zu `ARCH-NEG-11` und `ARCH-NEG-20` je ein roter Fall im Schemapaket und außerhalb | ganzes Projekt statt Paket erlaubt; `ARCH-NEG-29`, `-11` oder `-20` im Schemapaket erlaubt |
| Abdeckung | Werte beider Projekte vor und nach dem Umzug | Eintrag fehlt; Tests bleiben zurück |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-605](slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md) liegt
in `done/`, `SPEC-283` Nr. 7 steht auf `main`, und kein Slice in `in-progress/` nennt in §3 `.a-check.yml` oder eine der
Dateien, die dieser Slice umzieht oder teilt.

**Bindung nach außen:** [slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md)
startet erst, wenn dieser Slice in `done/` liegt.
[slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md)
ändert `ReferenceModuleRegistry.kt`,
[slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) die Werkzeuge zu
Schemabereitstellung und Migration; wer später startet, arbeitet am neuen Ort.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Einrichtung und Upgrade des Schemas gehen in einen eigenen Slice, ebenfalls vor
  `slice-606`.
- `in-progress` → `open` (blockiert): Ein geteilter Teil passt in keine der drei Aufgaben; der Architect entscheidet, ob
  er zur Komposition gehört oder `SPEC-283` Nr. 7 c) ihn nennt.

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

- Fällt `referenzanwendung` nach dem Umzug unter 80 % der Zeilen, ist Senken eine Lockerung und braucht eine ADR. Der
  Lauf misst deshalb vor dem ersten und nach dem letzten Umzug — **Ausgang:** bei der Closure.
- JDBC-Ausnahmen der Abdeckung sind nach `SPEC-537` Anm. 8 Nr. 5 a) allein für `referenzanwendung` und zwei Adapter
  zulässig. Heute hat die Referenzanwendung keine; Klassen mit JDBC in den Bausteinen brauchen Fälle in `make test` —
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung, die
Architekturprüfung und die Abdeckung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
Projekte und Typen der Referenzanwendung aufgezählt sind).

Alle berührten Sub-Areas GF.
