# Slice slice-529: Zeitzone der Installation lesen und bei der Initialisierung erfassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant) — verschoben am 2026-12-19 bei der
Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md): der Start setzt
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) aus `wave-005-iam` voraus, und
`wave-004-kern` schließt nicht vor ihm.

**Bezug:** [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) §Zeitzone und
„Boundary (Zeitzone)“ ·
[LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) a) (dieselbe Zeitzone für
Eintritts- und Austrittsdatum).

**Berührte Spec-Stellen:** `SPEC-339` Nr. 2 (Sätze zur Konfiguration, zur Initialisierung und zum Anlegen) ·
`SPEC-231` · `SPEC-428` Nr. 3 e) und Nr. 4 · Zeile `LIFECYCLE_CONFIGURATION_INVALID` in `SPEC-120` · Szenario
`IDN-E2E-012` (Teile Initialisierung und Konfiguration) · `LC-E2E-012` (Teil Zeitzone) · `SPEC-341` Nr. 3
(`zoneChange`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von
[slice-453](../done/slice-453-zeitzonen-und-principals-ohne-utf8-form-der-identitaetssicht-entscheiden.md) §6).
**Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Zeitzone der Installation kommt aus der Konfiguration in die Ablage je Mandant. Das Framework liest
`LIFECYCLE_TIME_ZONE` (`SPEC-231`, Default UTC) und weist eine unbekannte Zone mit `LIFECYCLE_CONFIGURATION_INVALID`
ab, ohne die erfasste Zone eines Mandanten zu ändern. Bei der Initialisierung (`SPEC-428` Nr. 3 e)) schreibt es für
jeden nicht gelöschten Mandanten mit abweichender Zone `LIFECYCLE_TIME_ZONE_CHANGE` und den neuen Wert in
`iam_tenant_time_zone`. Ein neuer Mandant erhält die konfigurierte Zone ohne Ereignis.

Heute liest der Hauptcode allein die Zeile in `iam_tenant_time_zone` (`RecordIdentityDirectory.zone`); keine Stelle
liest `LIFECYCLE_TIME_ZONE` oder schreibt die Zeile. Die Sätze aus `SPEC-339` Nr. 2, die der Slice umsetzt:

1. „Weicht bei der Initialisierung (SPEC-428 Nr. 3 e)) die konfigurierte Zeitzone ab, schreibt das Framework je
   Mandant, der nicht `DELETED` ist, auch einem gesperrten, in einer Transaktion dieses Mandanten
   `LIFECYCLE_TIME_ZONE_CHANGE` mit alter und neuer Zeitzone und den neuen Wert; ein schon angepasster Mandant bleibt
   unverändert.“
2. „Scheitert ein Mandant, scheitert die Initialisierung, und die nächste holt die übrigen nach.“
3. „Ein Mandant erhält beim Anlegen die konfigurierte Zeitzone ohne Ereignis.“
4. „Die Instanzen einer Installation tragen dieselbe Konfiguration; weichen sie ab, setzt jede Initialisierung den
   Wert ihrer Instanz, und jeder Wechsel ist erfasst.“
5. „Nennt die Konfiguration (`LIFECYCLE_TIME_ZONE`) eine unbekannte Zeitzone, wird sie mit
   `LIFECYCLE_CONFIGURATION_INVALID` abgewiesen, und die je Mandant erfasste Zeitzone bleibt.“
6. „Eine Änderung gilt für noch nicht vollzogene Daten; ein vollzogener Übergang bleibt.“

**Herkunft:**
[slice-453](../done/slice-453-zeitzonen-und-principals-ohne-utf8-form-der-identitaetssicht-entscheiden.md)
hat die zwei Sätze zur unbekannten Zeitzone in `SPEC-339` Nr. 2 nach ihrem Gegenstand getrennt. Den Weg über die
Konfiguration setzt der Hauptcode nicht um, und kein Slice trug ihn (slice-453 §6, zweiter Punkt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Fall zur Zeile des Mandanten (fehlend oder mit einer Zone, die die Laufzeit nicht kennt, ergibt
  `PERSISTENCE_UNAVAILABLE`). Den Satz trägt `RecordIdentityDirectory.zone`, belegt durch den Fall „eine fehlende oder
  unbekannte Zeitzone des Mandanten ergibt PERSISTENCE_UNAVAILABLE“ (`@spec SPEC-339 Nr. 2`).
- Keine Umsetzung von `FrameworkLifecycle` und `TenantAdministrationPort`. Beide baut ein anderer Slice:
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) die Initialisierung,
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) das Anlegen eines Mandanten.
  Dieser Slice hängt Schritt e) und das Anlegen an ihre Umsetzung (Start-Trigger in §4).
- Keine Zeitumstellung mit Daten an beiden Umstellungstagen (erster Teil von `IDN-E2E-012`) und keine datierten
  Übergänge. Ihr Träger ist [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md)
  ([LH-FA-48](../../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt)); Satz 6 prüft dieser
  Slice an einem datierten Übergang, den slice-623 liefert.
- Keine Targets `make identity-e2e-embedded`, `make identity-e2e-distributed` und `make identity-e2e-report` aus
  `SPEC-344` c) und kein Vergleich zweier Kompositionen. Ihr Träger ist
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) (`SPEC-344`). Dieser Slice belegt
  seine Teile von `IDN-E2E-012` in `make test` und `make e2e-embedded`.
- Keine Löschfrist (`LIFECYCLE_DELETION_PERIOD`, `SPEC-229`), obwohl sie denselben Code
  `LIFECYCLE_CONFIGURATION_INVALID` trägt. Sie gehört zum Lebenszyklus in
  [slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md) (`SPEC-229` in seinen
  berührten Stellen).
- Keine Änderung von Lastenheft und Spezifikation. Die Sätze 1 bis 6 sind festgelegt; eine Zelle der Matrix, die
  keiner von ihnen entscheidet, geht vor dem Code als Frage an die Spezifikation (§4); die Zelle „ohne Zeile“ ist
  festgelegt (§2).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Konfiguration.** Die Komposition liest `LIFECYCLE_TIME_ZONE` als IANA-Zone (fehlt sie, UTC; `SPEC-231`).
      Eine unbekannte Zone beendet die Initialisierung mit `InitializationFailed` und dem Code
      `LIFECYCLE_CONFIGURATION_INVALID` (Satz 5, `SPEC-428` Nr. 4). Keine Zeile in `iam_tenant_time_zone` und kein
      Audit-Ereignis ändert sich (Fall in `make test`).
- [ ] **Erfassen und Anlegen.** Schritt e) der Initialisierung erfasst die Zone nach Satz 1, 2 und 4. Das Anlegen eines
      Mandanten schreibt sie nach Satz 3. Die Fälle in `make test` folgen aus der Matrix unten: je Stand des Mandanten
      (aktiv, gesperrt, `DELETED`), Stand der Zeile (gleich, abweichend) und Ausgang der Transaktion (gelingt, scheitert
      beim zweiten Mandanten, dann neue Initialisierung). Dazu zwei Initialisierungen mit verschiedenen Zonen und Satz 6
      an einem noch nicht und einem schon vollzogenen datierten Übergang. Jeder Fall prüft Zeile, Ereignis mit alter und
      neuer Zone und dessen Mandant. Eine Mutation „Prüfung auf `DELETED` entfällt“ und eine Mutation „Vergleich mit der
      erfassten Zone entfällt“ werden in einem eigenen Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [ ] **PostgreSQL.** Ein Fall in `make e2e-embedded` hält die Teile von `IDN-E2E-012` zu Initialisierung und
      Konfiguration gegen PostgreSQL: Änderung der Zone vor einer Initialisierung mit aktivem, gesperrtem und gelöschtem
      Mandanten; Fehler beim zweiten Mandanten und erneuter Start; unbekannte Zone in der Konfiguration. Orakel ist die
      Zeile von `IDN-E2E-012`: je nicht gelöschtem Mandanten genau ein `LIFECYCLE_TIME_ZONE_CHANGE`, auch nach dem
      Wiederholen; `LIFECYCLE_CONFIGURATION_INVALID`, die erfasste Zone bleibt. §3 nennt die Dauer des Falls mit Stand.

**Matrix (Zustandsraum aus dem Wortlaut der Sätze 1 bis 6):**

| Eingang | Stände |
|---|---|
| `LIFECYCLE_TIME_ZONE` | fehlt (UTC) · bekannte Zone · unbekannte Zone |
| Mandant | aktiv · gesperrt · `DELETED` |
| Zeile in `iam_tenant_time_zone` | gleich der konfigurierten Zone · abweichend |
| Transaktion eines Mandanten | gelingt · scheitert (beim zweiten von mindestens drei) |
| Initialisierung | erste · folgende nach einem Fehler · folgende mit anderer Zone (Satz 4) |
| Datierter Übergang | noch nicht vollzogen · vollzogen (Satz 6) |

Rangfolge, die die Sätze setzen: unbekannte Zone vor jedem Schreiben (Satz 5 vor Satz 1); `DELETED` vor „weicht ab“
(Satz 1); „schon angepasst“ vor dem Schreiben (Satz 1). Je Paar dieser Rangfolgen steht ein Fall. Ein Mandant ohne Zeile
bei der Initialisierung ist festgelegt (slice-558 §3, F45): Er weicht ab, erhält die konfigurierte Zone mit
`LIFECYCLE_TIME_ZONE_CHANGE`, und `zoneChange.from` fehlt; ein `DELETED` Mandant ohne Zeile bleibt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor dem ersten Code-Commit jeden Satz der Stellen aus „Berührte Spec-Stellen“ mit seinem
      Ausgang: Zelle mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet ohne Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten
      Merge von `main` in den Zweig.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (mit der Komposition und dem Fall in
      `make e2e-embedded` ist das erwartet), fährt die Closure jedes E2E-Target nacheinander auf dem Stand für `main`;
      §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8); unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update: Die Betreiber-Doku der Referenzanwendung nennt `LIFECYCLE_TIME_ZONE`, den Default und den Ausgang
      einer unbekannten Zone.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die Tabelle nennt die Komponenten am Stand der Planung (`main` = `96da8c611`). Die Umsetzungen von `FrameworkLifecycle`
und `TenantAdministrationPort` entstehen erst mit slice-522 und slice-510. Der Implementer ersetzt die Zeilen
deshalb beim Start durch die Dateien dieser Umsetzungen; das ist eine Planänderung vor dem Code, kein Nachtrag.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-identity/src/main/` (Erfassen der Zone je Mandant, Ereignis `LIFECYCLE_TIME_ZONE_CHANGE`) | neu | Sätze 1, 2, 4 und 6; Teilnehmer an Schritt e) nach `SPEC-428` Nr. 3 e) |
| Umsetzung von `TenantAdministrationPort` (aus slice-510) | update | Satz 3: Zeile beim Anlegen ohne Ereignis |
| Umsetzung von `FrameworkLifecycle` (aus slice-522) | update | Schritt e) ruft das Erfassen; Abbruch mit `LIFECYCLE_CONFIGURATION_INVALID` (Satz 5) |
| `referenzanwendung/…/komposition/Basiskomposition.kt` | update | liest `LIFECYCLE_TIME_ZONE`, bindet das Erfassen |
| `iam/application/open-iam-identity/src/test/` | neu | Liefer-Punkte 1 und 2 ([LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Boundary (Zeitzone)“) |
| `referenzanwendung/src/durchstich/` | neu | Liefer-Punkt 3 (`IDN-E2E-012`, Teile Initialisierung und Konfiguration) |
| `docs/referenzanwendung/`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Betreiber-Doku, Grenze und Zeile des Durchstichs, Matrix, Stempel aus `make gates` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) liegt in `done/`, ebenso
[slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) und
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md). Der erste liefert
`FrameworkLifecycle` in `src/main`, der zweite das Anlegen eines Mandanten, der dritte die datierten Übergänge.
Kein Slice in
`in-progress/` ändert die Umsetzung von `FrameworkLifecycle` oder `open-iam-identity` (Ort: die Pläne in
`in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Schritt e) der Umsetzung aus slice-522 hat keine Stelle für
  Teilnehmer aus IAM-Modulen, und sie anzulegen ändert `blf-api`. Dann schneidet der Planner diese Stelle als eigenen
  Slice vor diesem ab.
- `in-progress` → `open` (blockiert): Die Matrix in §2 enthält eine Zelle, die kein Satz entscheidet. Der Slice
  wartet, bis die Spezifikation sie festlegt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` und die E2E-Targets nach §2 sind grün, und die Closure-Notiz verankert
Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Welle `wave-004-kern` schließt erst, wenn dieser Slice in `done/` liegt. Sein Start hängt an slice-522
  (`wave-014-nachtraege-am-kern`) und slice-510 (`wave-005-iam`), beide geplant. Die Wellen-Closure entscheidet, ob er
  in der Welle bleibt oder mit Drift-Log-Zeile der Roadmap in eine der beiden wandert. — **Ausgang:** eingetreten: am
  2026-12-19 nach `wave-005-iam` verschoben, mit Zeile im Drift-Log der Roadmap; `wave-004-kern` wartet nicht mehr
  auf ihn.
- Der Fall in `make e2e-embedded` verlängert den Durchstich und nähert die E2E-Targets dem Trigger T3 von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)
  (`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`).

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
`open-iam-identity`, die Umsetzungen von `FrameworkLifecycle` und `TenantAdministrationPort`, die Referenzanwendung und
ihren Durchstich in dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-17 durchgegangen. Treffer:
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` (§6); `BEO-ALL/randwert-ohne-fall` (Matrix in §2).

Alle berührten Sub-Areas GF.
