# Slice slice-489: Restweg der Persistenz zum Zeilenziel entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-015-restabdeckung](../wave-015-restabdeckung.md).

**Bezug:** [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6.

**Berührte Spec-Stellen:** `SPEC-537` Anm. 8 Nr. 5, 6, 7 und 9 · `SPEC-538` · `SPEC-539` — gelesen; geändert
nur, soweit die Entscheidung sie ändert.

**Verantwortlich:** Claude · Zweig `slice-489`

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Architect entscheidet, auf welchem Weg `blf-persistence-postgresql` das Zeilenziel von 80 % nach
`SPEC-538` erreicht, und belegt die rechnerische Reichweite des gewählten Wegs an einer eigenen Messung. Ausgang ist
die [Ergebnisnotiz von wave-011-testabdeckung](../done/wave-011-testabdeckung-results.md): 71,6 % (2.319/3.240) bei
Untergrenze 70, bis 80 % fehlen 273 Zeilen; fünf JDBC-Klassen sind nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 ausgenommen, die größte mit 29 Zeilen.
[slice-350](../in-progress/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) fand
keinen
Zuschnitt,
der die Lücke rechnerisch schließt; seine §3 hält die Versuche fest. Abzuwägen sind drei Wege:

- (a) Weitere Trennung der JDBC-Bindung wie in
  [slice-474](../done/wave-011-testabdeckung/slice-474-jdbc-bindung-von-outbox-leselogik-trennen.md),
  [slice-478](../done/wave-011-testabdeckung/slice-478-jdbc-bindung-von-outbox-markierungen-und-loeschung-trennen.md)
  und [slice-482](../done/wave-011-testabdeckung/slice-482-jdbc-bindung-von-zaehlersitzung-und-audit-kopf-trennen.md):
  Logik hinter eine Naht des Moduls, Unit-Fälle gegen Fakes der Naht nach Nr. 7.
- (b) Mehr ausgenommene JDBC-Klassen nach Nr. 8. Grenzen: keine Klasse mit einem Zweig, Logik nur Abfrage und
  Zuordnung, jede Operation mit Integrationsträger nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6; über zehn Klassen oder eine Klasse über 50
  Zeilen tritt der Re-Evaluierungs-Trigger der ADR ein.
- (c) Eine Folge-ADR, etwa ein anderes Ziel oder eine andere Bezugsgröße für das Modul. Das ist eine Lockerung nach
  [AGENTS.md](../../../../AGENTS.md) §3.6 und braucht die Zustimmung des Menschen.

Kombinationen sind zulässig. Ergebnis ist eine Folge-ADR oder eine begründete Bestätigung nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) mit einem Zuschnitt, dessen Reichweite die Lücke
schließt, und der Zuschnitt in slice-350 oder einem Folge-Slice.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle und kein Umbau von Hauptcode — den Bau trägt slice-350 oder der Slice, den die Entscheidung nennt; wer
  entscheidet, baut nicht.
- Keine Ziele oder Untergrenzen anderer Module — sie erreichen das Ziel nach der Ergebnisnotiz der Welle 011.
- Keine Entscheidung zur Klassen-Kennung der Messdatei bei inkrementeller Übersetzung — das trägt
  [slice-486](../open/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md) ohne
  Welle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Startmessung in §3: Commit, Messbefehl, gedeckte und gemessene Zeilen, Zweige, die Klassenausnahmen und der
      Abstand zum Ziel; je Weg (a) bis (c) die Klassen mit ungedeckten Zeilen und die Zeilen, die er rechnerisch
      erreicht. Die Werte stehen in der Rundung des Berichts.
- [x] Eine Folge-ADR oder eine bestätigende Fortschreibung nach
      [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`, wägt die Wege (a) bis (c)
      mit Trade-off und nennt ihre Fitness Function; `SPEC-537`, `SPEC-538` und `SPEC-539` ziehen nach, soweit die
      Entscheidung sie ändert.
- [x] [slice-350](../in-progress/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
  nennt in
  §3 und
      §4 den Zuschnitt aus der Entscheidung, oder ein Folge-Slice in `open/` trägt ihn; jeder Folge-Slice nennt den
      Teil, den er übernimmt.

### Abnahme- und Closure-Pflichten

- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel.
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) und [ADR-Index](../../adr/README.md) | neu, update | Entscheidung nach (c); der Index führt 0116 und bei 0099 und 0101 „teils abgelöst durch 0116“ |
| `docs/plan/adr/belege/0116/` | neu | Bericht der Startmessung, Proben und Einteilung als Beleg der ADR ([MR-001](../../../../harness/conventions/MR-001-belege-der-adrs.md)) |
| `tools/repo/environment-inventory.txt` | update | `timeout` und `systemd-run` als optionale Werkzeuge der Probe `messen.sh` |
| [Spezifikation](../../../../spec/specification.md) (`SPEC-537` Anm. 8 Nr. 5, 6, 7 und 9, `SPEC-538`, Historie) | update | Ziel 75 % für das Modul und Zeile `ziele:` der Konfiguration; `SPEC-539` bleibt, weil (c) Untergrenze und Ausnahmeregel nicht ändert |
| [slice-350](../in-progress/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) §2 bis §5 | update | Ziel 75 %, Zuschnitt nach (c), Gate-Zeile der Dateitabelle und Start-Trigger aus der Entscheidung |
| `docs/reviews/` (Review-Bericht des Slice) | neu | Review und Nachschau der Rolle Reviewer |
| `docs/plan/planning/open/` (Folge-Slice) | entfällt | Der Bau einschließlich Gate liegt in slice-350; ein eigener Folge-Slice trägt nichts zusätzlich |

**Startmessung.** Auf dem Stand von `main` nach dem letzten Merge, in einem frischen Arbeitsbaum des committeten
Stands ([AGENTS.md](../../../../AGENTS.md) §6):

```bash
make test && make coverage-check
```

§3 hält aus `build/reports/coverage-check/coverage-check.json` die Modulzeile `blf-persistence-postgresql`, das Feld
`klassenausnahmen` und den Abstand `ceil(0,8 × gemessene Zeilen) − gedeckte Zeilen` fest. Der Bericht und `roh.txt`
führen Module, keine Klassen. Die ungedeckten Zeilen je Klasse gewinnt der Lauf aus den Messdateien
`stempel/test-blf-persistence-postgresql-jdk*.abdeckung` mit dem Werkzeug, das `make test` unter
`build/stempel/abdeckung/werkzeug` ablegt, und nennt den Befehl im Plan. Der Vergleich mit den Werten aus §3 von
slice-350 steht nur auf gleicher Messbasis; weicht der Commit ab, nennt §3 die Dateien, die sich bis dahin
geändert haben.

### Startmessung

Stand `3744d2605` (Hauptzweig nach dem letzten Merge), eigener Arbeitsbaum ohne Änderungen; `make test` und
`make coverage-check` je Exit 0, beide Stempel des Moduls übernommen. Werte in der Rundung des Berichts:

| Größe | Wert |
|---|---|
| Zeilen gedeckt / gemessen | 2319 / 3240 (71.5 %) |
| Zweige gedeckt / gemessen | 1413 / 1988 (71.0 %) |
| Untergrenze, Abstand zum Ziel | 70 %, 8.5 Prozentpunkte |
| Abstand `ceil(0,8 × 3240) − 2319` | 273 Zeilen |
| `klassenausnahmen` des Moduls | `JdbcAuditRow` 0/6, `JdbcCounterErasure` 0/15, `JdbcOutboxReadAccess` 0/22, `JdbcOutboxWriteAccess` 0/21, je 0 Zweige; dazu `JdbcArchiveWrites` 0/29 in `blf-archive-postgresql`: fünf von zehn |

Die Werte gleichen der Lieferung von slice-483 in §3 von
[slice-350](../in-progress/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md); deren
Commit
nennt §3 dort nicht, ein Vergleich der Ursachen entfällt.

Zeilen je Datei, Klasse und Methode mit dem abgelegten Werkzeug, aus der Wurzel des Arbeitsbaums:

```bash
bash docs/plan/adr/belege/0116/messen.sh docs/plan/adr/belege/0116/KlassenAbdeckung.java allein.tsv alle.tsv
awk -v wurzel=blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin \
  -f docs/plan/adr/belege/0116/einteilung.awk alle.tsv > einteilung.tsv
```

`messen.sh` ruft die Klasse mit JDK und Klassenpfad aus `build/stempel/abdeckung/werkzeug`, einmal mit
`stempel/test-blf-persistence-postgresql-jdk*.abdeckung` (2293 Zeilen gedeckt) und einmal mit allen Messdateien der
Herkunft; die zweite Summe ist die Modulzeile des Gates, 26 Zeilen deckt nur die Messdatei eines anderen Moduls.
Ungedeckt sind 921 Zeilen. `einteilung.awk` hält das Urteil je Zeile und sein Kriterium im Kopf: 165 Logik, die
selbst kein Objekt aus `java.sql` braucht; 50 Messung über JFR (`PostgresJfr.kt`, `PostgresMessmarken.kt`); 706 JDBC.
Jeder `java`-Lauf in `messen.sh` endet nach 300 Sekunden und hat höchstens 2 GiB Speicher. Ausgaben,
Klassentabelle und Rechnung stehen im [Messbericht](../../adr/belege/0116/messbericht-startmessung.md).

**Je Weg, Klassen mit ungedeckten Zeilen und rechnerische Reichweite:**

- (a) Nähte und Unit-Fälle: Logik liegt vor allem in `PostgresStores.kt` 29 (Mandantenregister, nicht umgesetzte
  Operationen des Objektspeichers, Löschbudget, Standardzweige), `PostgresUnitOfWork.kt` 16, `PostgresAuditLog.kt` 14,
  `PostgresAuditChain.kt` 13, `PostgresOutboxStore.kt` 12, `PostgresPolicyDataSource.kt` 12,
  `PostgresCounterStore.kt` 10, `PostgresRecalculationStandUpgrade.kt` 9, `PostgresPolicyBudget.kt` 8, Rest 42.
  Reichweite höchstens 165 Zeilen, mit Messung 215; gegen 273 fehlende.
- (b) innerhalb der Grenzen: fünf weitere verzweigungsfreie Klassen, die größten `JdbcRecordSql` 19, Schreibteil von
  `JdbcObjectDeletionLogAccess` 18, Schreibteil von `JdbcRecalculationStandAccess` 15, `JdbcCommandBatch` 14,
  `JdbcRecalculationAccess` 11 (77 Zeilen). Der Abstand sinkt auf 212, über der Reichweite von (a) ohne Messung.
  Alle übrigen JDBC-Klassen haben Zweige.
- (b) über die Grenzen: bei voll gedeckter Logik mindestens 135 ausgenommene Zeilen; die acht zweiglosen Kandidaten
  tragen 97, der Rest verlangt umgebaute Klassen, zusammen mehr als zehn Klassen. Bei 60 % der Logik 218 Zeilen.
- (c) Ziel 75 %: Abstand 111 ohne, 54 mit den fünf Klassen aus (b); zwei Drittel bzw. ein Drittel der Logik.

Entscheidung: [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md), `Accepted`: (c) mit (a) und (b)
innerhalb der Grenzen, Ziel 75 %, nach Wahl des Menschen vom 2026-12-17; (b) über die Grenzen entfällt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-015-restabdeckung` ist eröffnet, und kein Slice in `in-progress/` ändert
Hauptcode unter `blf/adapters/driven/blf-persistence-postgresql/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die ungedeckten Zeilen je Klasse lassen sich mit dem
  abgelegten Werkzeug nicht gewinnen; dann trägt ein vorgezogener Werkzeug-Slice die Ausgabe je Klasse.
- `in-progress` → `open` (blockiert — Carveout?): Ein Slice aus `wave-004-kern` beansprucht Hauptcode von
  `blf-persistence-postgresql`; die Messung wäre nicht stabil, bis er geschlossen ist.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Entscheidung ist angenommen, slice-350 oder ein Folge-Slice trägt den Zuschnitt, die DoD ist bestätigt, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Weder (a) noch (b) erreicht 80 %, ohne Logik in eine ausgenommene Klasse zu legen; dann bleibt allein (c), eine
  Lockerung mit ADR und Zustimmung des Menschen. — **Ausgang:** eingetreten, Lockerung per
  [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) mit Zustimmung des Menschen vom 2026-12-17.
- Der Weg (b) führt über zehn ausgenommene Klassen oder eine Klasse über 50 Zeilen; der Re-Evaluierungs-Trigger von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) tritt ein und gehört in dieselbe Entscheidung.
  — **Ausgang:** entfallen; der Mensch hat (b) über die Grenzen nicht gewählt, mit (c) bleiben es höchstens zehn
  Klassen.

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

**Ergebnis:** [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) ist `Accepted`: Für
`blf-persistence-postgresql` gilt das Ziel 75 % auf derselben Bezugsgröße, mit fünf weiteren JDBC-Ausnahmen in den
Grenzen von [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) und Unit-Fällen für die Logik (Option
C, Wahl des Menschen vom 2026-12-17). Die Startmessung auf `3744d2605`: 2319/3240 Zeilen, 921 ungedeckt, davon 165
Logik, 706 JDBC, 50 Messung; bis 75 % fehlen mit den fünf Klassen 54 Zeilen. `SPEC-537` Anm. 8 und `SPEC-538` sind
nachgezogen. Den Bau trägt
[slice-350](../in-progress/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md): Fälle,
Ausnahmen, die Zeile `ziele:` im Gate mit Pin oder benannter Grenze und die Festlegung zum Wert 80.

**Belege:** [Review](../../../reviews/2026-12-17-slice-489-review.md) mit Nachschau (`f7a763420`), Nachreview nach
der Annahme (`4ef62e15c`, `e78877b97`) und Nachschau zu R-1 auf `2ffadda39` (nicht blockierend) ·
[Verifikation](../../../reviews/2026-12-17-slice-489-verifikation.md) auf `e78877b97` (nicht blockierend; F-1 bis F-4
in `2ffadda39` behoben) · `make gates` auf dem Stand für `main`, Commit in der Closure-Meldung. Der Diff ändert
Dokumente, Belege und `tools/repo/environment-inventory.txt` (optionale Werkzeuge der Belegproben), keinen Auslöser
nach `SPEC-542` Anm. 10 Nr. 7; E2E-Läufe entfallen. `make stempel-check` nennt keine Einheit ohne gültigen Stempel.

**Risiken:** beide mit Ausgang in §6 (eingetreten: Lockerung per ADR mit Zustimmung des Menschen; entfallen: B nicht
gewählt).

**Steering-Loop:** Eine Empfehlung an den Menschen rechnete mit einer Obergrenze, die ihr eigenes Kriterium nicht
hielt; erst das Review zog sie vor der Wahl zurück. Damit erreicht `BEO-ALL/empfehlung-auf-ungepruefter-annahme` drei
Belege und geht in die Steering-Loop-Einträge der Closure von
[wave-015-restabdeckung](../wave-015-restabdeckung.md). Zweiter Lerneintrag: Eine Entscheidung, die den Zielwert
ändert, zieht jede normative Nennung im Bau-Slice nach, nicht nur DoD und Trigger; die Klasse ist als
`BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` schon verkörpert und hielt hier erst im Nachreview.

**Register:** neue Belege in `BEO-ALL/empfehlung-auf-ungepruefter-annahme` (3×, F-1),
`BEO-ALL/plan-abschnitte-nennen-eine-verlassene-ausgangsmenge` (F-2, R-1), `BEO-ALL/kopf-des-plans-hinter-diff-und-dod`
(V F-1, F-2) und `BEO-ALL/zahl-in-zwei-rundungen` (V F-8, 2×).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Entscheidung über
das Abdeckungsziel eines Adapters, ADR und Spezifikation, keinen Code.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17
gesichtet. Treffer:

- `BEO-ALL/umschnitt-verliert-entschiedenes` (offen, 2×) — der Lauf übernimmt die Messungen und die Entscheidungen des
  Operators vom 2026-12-16 aus §3 von slice-350 vollständig, statt sie zu verkürzen.
- `BEO-ALL/untergrenze-haengt-an-zeile-ohne-zusicherung` (offen, 1×) — die Reichweite zählt allein Zeilen, deren
  Ergebnis ein Fall zusichert, nicht Zeilen, die ein Testhelfer nebenbei ausführt.
- `BEO-ALL/zahl-in-zwei-rundungen` (offen, 1×) und `BEO-ALL/ursache-vor-gleicher-messbasis-genannt` (offen, 1×) — die
  Messwerte stehen in der Rundung des Berichts; Vergleiche nur auf gleicher Messbasis.
- `BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums` (geplant,
  [slice-486](../open/slice-486-klassen-kennung-der-messdatei-bei-inkrementeller-uebersetzung-entscheiden.md)) —
  gemessen
  wird in einem frischen Arbeitsbaum des committeten Stands.

Alle berührten Sub-Areas GF.
