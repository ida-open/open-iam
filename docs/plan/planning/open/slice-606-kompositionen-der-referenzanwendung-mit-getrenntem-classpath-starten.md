# Slice slice-606: Kompositionen der Referenzanwendung mit getrenntem Classpath starten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** — (ohne Welle, wie slice-605).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0002](../../adr/0002-code-first-objektmodell.md) · [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md)

**Berührte Spec-Stellen:** `SPEC-283` Nr. 6 d) und e) · `SPEC-253` Nr. 4 · `SPEC-542` Anm. 10 · `SPEC-513` — gelesen,
nicht geändert.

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

**Ziel:** Kein Prozess kann beide Kompositionen aus einem Classpath starten. Die Mess-Komposition läuft mit
`referenzanwendung-messung-types` als einzigem Typmodul, jede andere Komposition ohne dieses Modul, auch in Tests, E2E
und Messung.

**Herkunft:** `SPEC-283` Nr. 6 d) und das Review dazu vom 2026-12-22; Tests und Profile sind am selben Tag im Code
geprüft. Es gibt noch kein Release.

**Warum ein eigener Slice:** Beide Kompositionen liegen im Hauptquellsatz, und `test`, `durchstich` und die Messung
haben je einen gemeinsamen Classpath. Sobald [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) die
Typmodule über `ServiceLoader` lädt, bekäme jede Komposition die Typen der anderen. Die Trennung ist vorher ohne die
neue Registratur prüfbar.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Laden über `ServiceLoader` in den Kompositionen —
  [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md).
- Keine neue Messgröße und keine geänderte Grenze der Messung — ein anderer Vorgang.
- Kein geändertes Verhalten der Kompositionen — allein Ort und Classpath ändern sich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Kompositionen und Unit:** Die Mess-Komposition samt ihrem Schemaprofil `modell` und ihren Fällen läuft mit
      eigenem Classpath. Je Komposition hält ein Fall die Typen ihres Snapshots und die Typmodule seines Classpath gegen
      die erwartete Menge.
- [ ] **E2E:** Die Fälle der Mess-Komposition laufen in `make e2e-embedded` als eigener Lauf mit eigenem Classpath; kein
      Fall geht verloren, und `make e2e-report` erwartet beide Läufe.
- [ ] **Messung:** Steuerung und Replikat laufen je Profil mit eigenem Klassenpfad; ein Lauf je Profil endet mit Exit 0.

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
| `referenzanwendung/src/main/` (`BlfModelComposition.kt`, `BlfModelMeasurement.kt`) | umziehen | Eigene Übersetzungseinheit der Mess-Komposition (Form siehe §6) |
| `referenzanwendung/src/main/` (`Referenzschema.kt`) | update | Die Profile `modell` in `main` und in `standCauseProfile` nennen `BlfModelComposition`; sie brauchen einen Einstieg auf der Seite der Mess-Komposition |
| `referenzanwendung/build.gradle.kts`, `settings.gradle.kts` und ihre Sollformen unter `tools/repo/` | update | Heute bringt `main` das Typartefakt `open-iam-identity-types` in jeden abgeleiteten Classpath; der Classpath der Mess-Komposition darf es nicht führen |
| `KompositionsStartTest.kt`, `BasiskompositionTest.kt` (`src/test`) | teilen | Starten beide Kompositionen in einem Prozess |
| `BlfModelCompositionTest.kt`, `BlfModelMeasurementTest.kt`, `PolicyLesesichtTest.kt`, `StandCauseUpgradePlanTest.kt`, `ObjectVersionProvenanceUpgradePlanTest.kt`, `ReferenzschemaOfflineProfileTest.kt` (`src/test`) | umziehen oder teilen | Nutzen die Mess-Komposition oder ihr Schema; der Teil zum Profil `legacy` bleibt |
| `ManifestWiringTest.kt` (`src/test`) | update | Liest den Bytecode beider Kompositionen, startet keine; braucht beide Ausgaben als Daten |
| `RuleActivationPostgresTest.kt` (`src/durchstich`) | teilen | Ein Fall startet beide Kompositionen |
| `ModelRecalculationPostgresTest.kt`, `TenantModelPostgresTest.kt`, `StandCauseUpgradePostgresTest.kt`, `ModelWritePermissionFixture.kt` (`src/durchstich`) | umziehen oder teilen | Laufen allein mit der Mess-Komposition; `StandCauseUpgradePostgresTest` nutzt daneben Bestand der Basis |
| `tools/repo/gradle.sh`, `tools/repo/durchstich.sh`, `tools/repo/durchstich-abdeckung.sh`, `tools/repo/e2e-report/laeufe.tsv` | update | Zweiter Lauf von `make e2e-embedded`; `openiam.durchstich.childClasspath` je Lauf |
| `referenzanwendung/src/messung/` (`Messprofil.kt`, `Steuerung.kt`, `Replikat.kt`) | update | Nennen beide Kompositionen; `Messprofil.B` lädt Klassen der Mess-Komposition auch in Profil A |
| `tools/repo/skalierungsmessung.sh`, `tools/repo/messarchiv.sh`, `referenzanwendung/compose-messung.yaml`, `referenzanwendung/compose-messung-identity.yaml` | update | `MESSUNG_KLASSENPFAD` je Profil statt eines Verzeichnisses; auch die Hilfsdienste lesen es |
| `docs/developer/bauen-und-testen.md`, `docs/user/autorisierung-einrichten.md` | update | Nennen die Mess-Komposition |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Prüfformen und rote Mutationen** (Mindestumfang; je Mutation wird mindestens ein Fall rot):

| Prüfform | Umfang hier | Rote Mutationen |
|---|---|---|
| Typen je Komposition | Basiskomposition; Mess-Komposition; je Snapshot und Typmodule des Classpath | `referenzanwendung-messung-types` im Classpath der Basis; `open-iam-identity-types` im Classpath der Mess-Komposition |
| Umzug der Fälle | jeder Fall vorher und nachher, je Task gezählt | ein Fall steht in keinem Lauf; ein Lauf fehlt in `laeufe.tsv` |
| Kindprozess | `RuleActivationProcessTest` mit dem Classpath seines Laufs | Classpath des anderen Laufs |
| Messung | Profil A und Profil B, je Steuerung und Replikat | beide Profile mit einem Verzeichnis; Profil A ohne die Klassen der Mess-Komposition bricht am Start ab |

Die Matrix je Eingang und die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-605](slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md) liegt
in `done/`, der Architect hat die Frage in §6 beantwortet (Antwort in §3), und kein Slice in `in-progress/` nennt in §3
eine der Dateien, die dieser Slice umzieht oder teilt, oder `Basiskomposition.kt`.

**Bindung nach außen:** [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md) startet erst, wenn dieser
Slice in `done/` liegt. [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) und
[slice-572](slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) ändern `BlfModelComposition.kt`; wer später
startet, arbeitet am neuen Ort.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Messung braucht mehr als getrennte Klassenpfade; sie geht in einen eigenen
  Slice, der ebenfalls vor `slice-595` liegt.
- `in-progress` → `open` (blockiert): Ein Fall braucht beide Kompositionen in einem Prozess, um seine Zusage zu belegen;
  der Architect entscheidet.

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

- **Frage an den Architect:** Stempel gibt es nur für `test` und `testJdk<n>` eines Projekts
  (`openiam.stempel.gradle.kts`). Ein zweiter Test-Task in `referenzanwendung` liefe deshalb nicht unter `make test`.
  Empfehlung: ein eigenes Gradle-Projekt der Mess-Komposition unter `referenzanwendung/`; dort gelten `composition_root`
  und die Auslöser der E2E schon. Ist ein zweites Projekt nach `SPEC-283` und `SPEC-107` zulässig, und wie heißt es? —
  **Ausgang:** bei der Closure.
- Der Testclasspath der Referenzanwendung führt zusätzlich `open-iam-access-types` und `open-iam-provisioning-types`.
  Das verletzt `SPEC-283` Nr. 6 d) nicht, aber mit [slice-595](slice-595-typregistratur-auf-beschreibungen-umstellen.md)
  lädt die Basiskomposition im Test dann mehr Typen als im Betrieb. Der Fall zur erwarteten Menge macht das sichtbar —
  **Ausgang:** bei der Closure.
- Umgezogene Fälle fallen in `make umzugsbilanz` auf; §3 führt vor dem Start die Tabelle „Fall → Ziel“ — **Ausgang:**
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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Referenzanwendung, ihre
Tests, die E2E und die Messung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (die Orte, an denen
die Mess-Komposition genannt ist).

Alle berührten Sub-Areas GF.
