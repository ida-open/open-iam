# Slice slice-788: Mandantensperre während eines Provisionierungsauftrags beachten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) (Abgrenzung)

**Berührte Spec-Stellen:** `SPEC-301` Nr. 1 f) und Nr. 6 a) · `SPEC-210` · `SPEC-119` Nr. 3 · `SPEC-057` (`SEC-31` (c))
· `SPEC-483` (`attempts`) · `SPEC-165` · `SPEC-451` Nr. 5 und Nr. 7 · `SPEC-542` Anm. 10 Nr. 8
· `SPEC-253` Nr. 10 b) · `SPEC-319` Nr. 6 · `SPEC-386` Nr. 6 · `SPEC-402` Nr. 7 h) · `SPEC-542` Anm. 10 Nr. 7
· `SPEC-674` Nr. 3 · `SPEC-677` Nr. 2 h) (2) · `SPEC-679` Nr. 3.
Der Architect präzisiert die Zählung und die Abgrenzung zu Fachrückfragen nach dem Review in `SPEC-301`,
`SPEC-119`, `SPEC-165`, `SPEC-451`, `SPEC-674`, `SPEC-677` und `SPEC-679`.

**Verantwortlich:** Codex (slice-788)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wird ein Mandant gesperrt, während ein Worker einen seiner Aufträge bearbeitet, beginnt kein weiterer Aufruf
am Zielsystem. Der Auftrag bleibt unverändert und läuft nach dem Aufheben weiter; ein schon angelegtes Konto erkennt das
System danach als eigenes.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-785-plan-review.md), F-1): aus
[slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md), der den
gemeinsamen Eingang für ändernde Transaktionen baut. Dieser Slice ergänzt ihn um die Prüfung des Mandanten.

**Stand der Bearbeitung:**

- `OrderProcessor.runTenant` prüft den Mandanten bei der Auswahl der Gruppe. `OrderTransactions` liest ihn unter
  geteilter Sperre nach dem Rechtezähler und vor jeder Änderung, auch bei der Übernahme und bei `VERIFIED`.
  Vor dem Aufruf von `readState` endet eine eigene Transaktion mit der Prüfung.
- `OrderProcessor.recordDelivered` hält die gelieferte Kennung am Nachweis und bei Active Directory
  `activationPending` am Paar fest. Auch die getrennte Änderung am Auftrag selbst verlangt einen aktiven Mandanten.
- Beim Ablauf der Lease gilt für `OrderStateMachine.claim` das halboffene Fenster vom Beginn der Lease einschließlich
  bis zu ihrem Ende ausschließlich. Eine darin begonnene Sperre lässt die letzte Schreibmöglichkeit für die Fortsetzung
  frei. Die Übernahme führt dafür `retryAfterSuspension` am Auftrag. Der erste freigegebene Schreibaufruf
  verbraucht die Möglichkeit. Ein bloßer Abgleich lässt den gezählten Versuch bestehen.
  Erst der nächste Schreibversuch erhöht den Zähler, auch über die reguläre Grenze hinaus.
  Bei ausgeschöpften Versuchen prüft der Worker das Ziel, bevor er eine verbleibende Differenz meldet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Sperrfolge und die Prüfung bei der Übernahme bleiben bestehen —
  [slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md).
- Kein Bestandslauf und keine Drift-Prüfung (`SPEC-301` Nr. 6 a) (1), letzte zwei Sätze) —
  [slice-671](../open/slice-671-bestandslauf-und-vorlage-von-abweichungen.md) für die Bibliothek,
  [slice-517](../open/slice-517-drift-pruefung-und-seitenweises-lesen-des-zielbestands-bauen.md)
  für die Drift-Prüfung und
  [slice-510](../open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)
  für die Bestandsaufnahme von
  `iam`.
- Kein ungeklärter Ausgang eines Aufrufs während der Sperre — das Kriterium betrifft Fachdomänen ohne IAM; ihn trägt
  [slice-674](../open/slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md).
- Keine Prüfung in der Bibliothek `blf-provisioning` —
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) (ZL-13).
- Kein Umzug auf die Bibliothek — [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
  übernimmt
  die Zellen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Laufender Versuch:** Nach einer Sperre des Mandanten wird kein Zielaufruf mehr freigegeben, und der Auftrag
      bleibt unverändert. P11 und P13 samt a und b sind belegt, ihre Mutationen rot.
- [x] **Beleg einer Anlage:** Die Kennung eines vor der Sperre begonnenen Kontos und das ausstehende Aktivieren stehen
      fest. P12 ist belegt, seine Mutationen rot.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und [slice-802](../open/slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) | update | W2 mit ZL-13 übernimmt für die Bibliothek den Nachweis, ob der weitere Versuch nach ausbleibender Fachantwort schon verbraucht ist. |
| `spec/specification.md` | update | Die Klarstellung des Architect trennt die Sperre während des letzten Versuchs von der ausbleibenden Fachantwort außerhalb von IAM. |
| `OrderTransactions.kt` · gemeinsamer Eingang für ändernde Transaktionen; `OrderProcessor.kt` · `read`, `recordDelivered`, `writeTransition` | update | sperrt nach dem Rechtezähler den Mandantensatz geteilt und schreibt bei jedem Zustand außer `ACTIVE` nichts (Ausnahme: `recordDelivered`, allein Nachweis und Paar); dieselbe Prüfung in eigener kurzer Transaktion am Anfang von `read` |
| `ProvisioningOrder.kt`, `OrderWriter.kt`, `open-iam-provisioning.yaml` | update | `retryAfterSuspension` bleibt über erneute Übernahmen erhalten. Historische Datensätze ohne Wert gelten als `false`. |
| `blf-persistence-postgresql` · `DdlFixtureQuellen.kt`, `Provisionierungsauftrag.kt`, `PostgresRecordMigrationIntegrationTest.kt`, `src/integration/fixtures/ddl/` | neu und update | Modulkopie, Generator und Migrationspaar `order-suspension-upgrade` nach `account-creation-upgrade`, Bestand und Katalog gegen Neuinstallation |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Reihenfolge der beiden Schritte und Lesart für den Bestand |
| `OrderStateMachine.kt` · `claim`, `writeStarted`, `verified`, `quarantine`, `discard` | update | Ablauf der Lease nach einer Sperre zählt nicht als lesende Wiederholung; war der unterbrochene Versuch der letzte zulässige, ist einer mehr erlaubt |
| Fälle in `open-iam-provisioning/src/test/`, Fälle in `referenzanwendung/src/durchstich/` | neu und update | Zellen der Matrix und Sperrprotokoll der ändernden Transaktionen |
| `durchstich.sql`, `stand-cause-legacy-layouts.yaml`, `LegacyStandCauseSetup.kt`, `StandCauseUpgradePlanTest.kt` | update | P12 braucht `activation_pending` im Konto, seiner Historie und der Deklaration. Die Ergänzung folgt der unveränderten Altform. Der Einrichtungssatz liest auch das historische Profil ohne diese Spalte. Die AD-Probe scheitert sonst beim ersten Schreiben des Kontos in `Accounts.writeAccount`. |
| `docs/user/` (Mandant sperren, Provisionierung) | update | was während der Sperre mit laufenden Aufträgen geschieht, samt Grenze |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Nummern aus
[slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md)):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P11 | **laufender Versuch:** Sperre je (a) vor dem ersten Lesen, (b) nach dem Lesen, vor dem ersten schreibenden Aufruf, (c) zwischen zwei schreibenden Aufrufen, (d) nach dem letzten, vor dem Lesen danach, (e) nach diesem Lesen, vor dem Ergebnis; je `SUSPENDED` und `DELETION_PENDING`; auch (b) nach `CONFLICT` mit Aufheben noch vor der Rückgabe von `STOPPED`; dazu ein zweiter Auftrag derselben Gruppe; ein Entzug und eine Erweiterung | kein Zielaufruf, der nach dem Commit der Sperre freigegeben ist, `beforeWrite` ist `STOP`; Auftrag samt Zählern, Paar und Konto wie vor der Sperre, kein Ereignis; der zweite Auftrag wird nicht übernommen; nach dem Aufheben und Ablauf der Lease liest ein Worker zuerst, der Auftrag wird `VERIFIED`, jede Wirkung entsteht einmal | Unit; (b) und (c) E2E | je Stelle: Prüfung entfällt; Prüfung allein vor dem ersten schreibenden Aufruf; Ergebnis trotz Sperre geschrieben; die abgebrochene Freigabe bleibt nach `CONFLICT` maßgeblich |
| P12 | Sperre, während die Antwort auf eine Anlage aussteht, an einem Ziel ohne Kennzeichen; dasselbe mit Active Directory | Kennung und `activationPending` stehen an Nachweis und Paar, der Auftrag ist unverändert; nach dem Aufheben genau ein Konto, als eigenes erkannt | Unit, E2E | Kennung verworfen; Auftrag mitgeschrieben |
| P13 | `readRetries` auf der Höchstzahl, Sperre während der Lease vor dem ersten schreibenden Aufruf, Aufheben; eigener Lauf: `attempts` auf der Höchstzahl, Sperre zwischen zwei schreibenden Aufrufen eines Entzugs; Sperre bei vollständig wirksamem letztem Versuch vor dem Lesen oder vor dessen Commit; Gegenlauf: Sperre begann und endete vor der Übernahme, dann Absturz | der Auftrag läuft weiter, `readRetries` unverändert; der Entzug wird danach `VERIFIED`, der zweite Entzug wirkt einmal; nach zwei wirksamen Entzügen bleibt der Versuch auch ohne weiteres Schreiben gezählt; im Gegenlauf `QUARANTINED` mit `RETRIES_EXHAUSTED` | Unit | Ablauf zählt; der weitere Versuch entfällt; Zähler bei der Übernahme gesenkt; jede Sperre in `locks` zählt |
| P13 a | Erneute Sperre beim weiteren Schreiben, mehrere Sperren einer Lease, reine Lesefehler, Absturz ohne Schreiben, Erschöpfung der Lesegrenze und regulärer Misserfolg | Weiterer Versuch genau bis zum ersten `PROCEED`, genau einmal gezählt, kein Ansparen bei bloßen Lesungen, Möglichkeit erlischt bei Abschluss und Quarantäne | Unit | Möglichkeit geht beim Lesen verloren, überlebt den ersten Aufruf oder entsteht beim bloßen Lesen |
| P13 b | Übernahme eines Satzes ohne Wert und Aufrüstung beider Vorgängerstände | SQL-NULL gilt als falsch, frühere Werte erhalten, Katalog wie beim Neuaufbau | Unit, Integration | Bestand gilt als freigegeben oder Migration fehlt |

**Grenze, unvermeidbar:** Zwischen dem Commit von `beforeWrite` und dem Senden kann die Sperre festschreiben. Der Aufruf
geht dann noch hinaus, regulär längstens Verbindungs- plus Anfragezeitgrenze nach der Freigabe; wie lange er wirken
kann, folgt `SPEC-677` Nr. 3. Schließen ließe sich das
allein mit einer Sperre des Mandantensatzes über den Zielaufruf; dann wartete das Sperren des Mandanten
auf ein fremdes System.
P11 prüft deshalb Aufrufe, die nach dem Commit der Sperre freigegeben würden, nicht solche davor.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-301` Nr. 6 a) (1): laufender Versuch; `SPEC-301` Nr. 1 f), `SPEC-210`: Zählung | P11, P13 |
| `SPEC-301` Nr. 6 a) (2): Beleg einer Anlage | P12 |
| `SPEC-253` Nr. 10 b), `SPEC-319` Nr. 6: `activationPending` am verifizierten Konto | P12 |
| `SPEC-119` Nr. 3 a), `SPEC-483`: Versuchszähler des erfolgreich abgeschlossenen Auftrags | P13 |
| `SPEC-301` Nr. 6 a) (1), `SPEC-119` Nr. 3 a), `SPEC-165`: weiterer Versuch, Lesefehler und Grenzen | P13 a |
| `SPEC-451` Nr. 5 und Nr. 7: `retryAfterSuspension` und Altbestand | P13 a und b |
| `SPEC-386` Nr. 6: Rechtezähler vor der Prüfung des Mandanten | P11 |
| `SPEC-402` Nr. 7 h): historische Kontopositionen im Einrichtungsstand | `StandCauseUpgradePlanTest` |
| `SPEC-301` Nr. 6 a) (3): Grenze | Ausnahme: hingenommen, unter der Matrix |
| `SEC-31` (c): Auftrag in Bearbeitung und Zielaufruf | P11; vor der Übernahme: [slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) P10 |
| [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), Kriterium „Sperre während eines Auftrags“ | P11 (c) und P12, beide auch in E2E |
| DoD Laufender Versuch / Beleg einer Anlage | P11, P13 samt a und b / P12 |

### Gegenproben

Alle Mutationen laufen in getrennten Kopien. `AuftragsunterbrechungTest` prüft die Unterbrechungen in der Unit,
`AuftragssperrfolgeDurchstichTest` die Freigaben und Nachweise am Speicherziel mit PostgreSQL.
Je Mutation scheitert die zugehörige Prüfung.

| Zelle | Änderung in der Probe | Beobachtung |
|---|---|---|
| P11 | Mandant ohne geteilte Sperre, Prüfung vor dem Lesen oder ersten Schreiben entfällt, nur der erste Schreibaufruf prüft, Ergebnis trotz Sperre | Sperrprotokoll, zusätzliche Zielaufrufe oder geänderter Auftrag |
| P11 | Freigabe der zurückgerollten Transaktion gilt nach dem Konflikt weiter | Der Auftrag ändert sich nach sofortigem Aufheben |
| P12 | Kennung oder ausstehende Aktivierung entfällt, Auftrag erhält die Kennung während der Sperre | Nachweis oder Paar unvollständig, Auftrag verändert |
| P13 | Ablauf zählt, Zähler sinkt nach wirksamem letzten Versuch, letzte Schreibmöglichkeit fehlt, Sperre vor der Übernahme oder ab Leaseende zählt, Sperre zu Leasebeginn entfällt | Zustand, Zähler oder Zahl der Entzüge weicht ab |
| P13 a | Möglichkeit entfällt, bleibt nach Verbrauch oder entsteht bei reinem Lesen, falsche Zählung oder fehlende Quarantäne | Freigabe, Zahl der Entzüge, Versuchszähler oder Auftragszustand weicht ab |
| P13 b | Fehlendes Merkmal gibt einen weiteren Versuch frei, Schritt `order-suspension-upgrade` entfällt | Gelesener Auftrag oder gespeicherter Satz weicht ab |

Die PostgreSQL-Probe für P11 und P12 greift je Testmandant ein. Die übrigen Mandanten derselben Testklasse
bleiben ohne Eingriff. Bei P13 b prüft `PostgresRecordMigrationIntegrationTest` den migrierten Auftrag.

### Wiederholung der Messung P9

`bash tools/repo/auftragsmessung.sh <protokoll>` auf `41cce2bb7` und auf demselben Stand mit der Mandantenprüfung
in `OrderTransactions.kt`, `OrderProcessor.kt` und `OrderStateMachine.kt`. Der Vergleich umfasst die neue Sperrfolge
vor der Korrektur des Konfliktfalls in `writeTransition`. Messprogramm, Schema und Speicherziel sind identisch.
JDKs, Gradle-Ablage und Schalter sind gegen `tools/repo/gradle.sh` geprüft. Der Messlauf hat einen eigenen
Arbeitsbaum, PostgreSQL und Archiv. Beide Replikate laufen in derselben JVM.

Pro Stand und Zeile fünf Messungen mit je 230 Aufträgen, daneben ein Thread mit gewöhnlichen Änderungen.
Vorher zwei und drei Runden, nachher fünf, je Start ein zusätzlicher Aufwärmlauf außerhalb der Wertung.
Jeder Lauf prüft den Endstand der Aufträge (`VERIFIED`) und die Zahl der Zielkonten. Alle Prüfungen waren grün.
Die Werte nennen Median und Spannweite, Warte- und Haltezeit je Sperre des Rechtezählers.

| Stand | Konten | Replikate | Aufträge/s | Änderungen/s | Warten (µs) | Halten (µs) |
|---|---|---|---|---|---|---|
| vorher | neu | 1 | 13,4 (10,3–18,7) | 66,4 (53,3–77,1) | 940 (823–1103) | 7252 (5023–9554) |
| nachher | neu | 1 | 16,3 (14,9–17,2) | 78,2 (69,9–89,7) | 774 (690–953) | 5288 (4991–5773) |
| vorher | neu | 2 | 18,6 (12,2–25,1) | 58,3 (47,6–61,8) | 3373 (2885–4139) | 8190 (5682–13474) |
| nachher | neu | 2 | 22,2 (19,6–23,6) | 70,1 (59,5–76) | 2857 (2629–3353) | 6057 (5720–6763) |
| vorher | unverändert | 1 | 38,6 (32,1–47,7) | 83 (73,8–97,7) | 149 (131–174) | 8120 (6574–10014) |
| nachher | unverändert | 1 | 43 (39,5–45,5) | 99,5 (92,3–109,1) | 145 (132–162) | 6121 (5949–6635) |
| vorher | unverändert | 2 | 51 (45,8–73,1) | 74,1 (57,9–91,5) | 148 (146–174) | 9226 (6160–10185) |
| nachher | unverändert | 2 | 64 (55,6–66,3) | 95,8 (81,3–101,1) | 145 (138–189) | 6473 (6046–7281) |

Kein Median der Aufträge je Sekunde ist gesunken. Bei wechselnder Last durch parallele Prüfläufe und überlappenden
Spannweiten lässt sich daraus kein Geschwindigkeitsgewinn durch die Änderung ableiten.

Alle 100 ms erfasste `pg_stat_activity` aktive Sitzungen der Messdatenbank ohne die Abfrage selbst. Beobachtet
wurden `IO/WalSync` (vorher 2499, nachher 1773), `Lock/advisory` (907, 679), `Client/ClientRead` (498, 478) und
`LWLock/WALWrite` (741, 374). `Lock/transactionid` trat 50 und 18 Mal auf. Gezählt sind die Beobachtungen,
einschließlich Aufbau und Aufwärmen. Sie messen weder die Zahl einzelner Sperren noch deren Dauer.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Das Lastenheft 0.136.0 und der Text zu `SPEC-301` Nr. 1 f) und Nr. 6 a) (1) bis (3),
`SPEC-210` und `SEC-31` stehen auf `main`. Erfüllt am 2026-12-25.

**Start** (`next` → `in-progress`):
[slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `open-iam-provisioning` (Ort: die Pläne in `in-progress/`), auch nicht
[slice-777](../done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md). Das
[Planreview](../../../reviews/2026-12-25-slice-785-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben.

**Reihenfolge zu [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md):** davor;
dessen Bindung an
die übrigen Slices von `open-iam-provisioning` gilt für diesen nicht. Beginnt
[slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) vorher, entfällt dieser Slice,
und P11 bis P13
gehen in dessen Matrix.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Beleg einer Anlage (P12) geht als eigener Slice danach; vorher kein Release.
- `in-progress` → `open` (blockiert): Ein Zielaufruf lässt sich nicht hinter der Prüfung freigeben, ohne eine Sperre
  über ihn zu halten; der Architect entscheidet.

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

- Ein Zielaufruf, der vor dem Commit der Sperre freigegeben ist, geht noch hinaus und kann wirken (Grenze in §3). —
  **Ausgang** eingetreten im Fall P12. Die Bestätigung der vor der Sperre freigegebenen Anlage trifft danach
  ein. Der Nachweis bleibt erhalten. Die Grenze nach `SPEC-301` Nr. 6 a) (3) gilt weiter.
  [slice-660](../open/slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
  übernimmt P11 und P12 beim Umzug auf die Bibliothek.
- Die geteilte Sperre des Mandantensatzes in jeder schreibenden Transaktion kann Durchsatz kosten. Der Slice wiederholt
  die Messung P9 aus
  [slice-785](../done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md)
  und erfasst dabei die Warteereignisse von PostgreSQL. `tools/repo/auftragsmessung.sh` führt JDKs und Schalter von
  `gradle.sh` selbst; vor der Messung sind beide abzugleichen.
  **Ausgang** entfallen für die gemessenen Lastfälle. In keiner Kombination in §3 sank der Durchsatzmedian.
  Der Abgleich der JDKs und Schalter ergab keine Abweichung. Die Fremdlast begrenzt die Aussage.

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

**30. Dezember 2026.** P11 und P12 belegen die Sperre und die Löschvormerkung während der Verarbeitung.
Nach dem Commit gibt der Worker keinen neuen Zielaufruf frei. Er hält die gelieferte Kontokennung und bei
Active Directory die ausstehende Aktivierung fest. Beide Aufträge ruhen unverändert. Nach dem Aufheben und
dem Ablauf der Lease erkennt er das Konto als eigenes und holt den zweiten Entzug nach.

**Ausgang der Prüfungen.** Die [Nachschau](../../../reviews/2026-12-29-slice-788-nachschau.md) schließt
F-1 bis F-3 des [Code-Reviews](../../../reviews/2026-12-29-slice-788.md). Die
[Architekturklärung](../../../reviews/2026-12-29-slice-788-architektur.md) trennt die beiden Ausnahmen von der
Versuchsgrenze. Das [Design-Review](../../../reviews/2026-12-29-slice-788-spec-review.md) bestätigt die
Korrektur in `97365b309`. Die [Verifikation](../../../reviews/2026-12-29-slice-788-verifikation.md)
bestätigt beide Lieferpunkte einschließlich P13 a und b. Die
[Validierung](../../../reviews/2026-12-30-slice-788-validierung.md) bestätigt den Ablauf für den Betreiber
anhand der vorliegenden Fälle mit Speicherziel.

**Lerneintrag.** Ein bereits wirksamer Schreibversuch und die Erlaubnis für einen weiteren Versuch können
gleichzeitig bestehen. P13 prüft den Zähler nach dem abschließenden Lesen an beiden Haltepunkten.
Sind beide Entzüge wirksam, bleibt es bei acht Versuchen. Fehlt einer, zählt erst die Freigabe des
nachgeholten Entzugs neun. P13 a prüft, dass ein Lesefehler die Erlaubnis bestehen lässt. P13 b prüft
den Altbestand ohne Wert für `retryAfterSuspension`.

**Offene Spezifikationslücke.** Außerhalb von `iam` müssen zwei Aufträge mit demselben Zähler nach einem
Neustart unterscheidbar bleiben, wenn nur einer die Ausnahme wegen einer unbeantworteten Fachrückfrage
schon verbraucht hat. [slice-802](../open/slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) W2
trägt die Klärung vor dem Bau und die Gegenprobe mit Versuch elf aus dem Design-Review F-1.
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) ZL-13
bindet diese Probe an die Bibliothek.

**Beobachtungs-Register.** Die Belege zum Code-Review betreffen den
[Versuchszähler](../observations/BEO-ALL/wirksamer-versuch-aus-dem-zaehler-entfernt/evidence/slice-788.md)
(F-1), den Abgleich der
[Festlegungen](../observations/BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich/evidence/slice-788.md)
(F-2) und den [Klassenkommentar](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-788.md)
(F-3). Das Design-Review belegt die
[Grenze ohne Träger im Datensatz](../observations/BEO-ALL/grenze-ohne-traeger-im-datensatz/evidence/slice-788.md).
Die Wellen-Closure prüft die drei Paarungen und wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.
Die [Laufzeiten](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-788.md)
liegen zusammen mit 1717 Sekunden über der Schwelle von 1200 Sekunden.

**Gemeinsamer Stand.** Mit den Änderungen aus slice-448 und slice-740 liefen `make spec-abdeckung`,
`make contract-test`, `make process-proof-check`, `make integration-test` und `make stempel-check`
mit Exit 0. Die Generatoren und Integrationen haben gültige Stempel. `make gates` endete auf `a4e217bf1`
mit Exit 0. Die Änderungen an der Referenzanwendung lösen nach `SPEC-542` Anm. 10 Nr. 7 beide E2E-Läufe aus.

### E2E-Läufe der Closure

Die Targets liefen nacheinander. Alle drei Laufnachweise nennen denselben sauberen Stand und dasselbe Artefakt.
Seit `a4e217bf1` änderten sich ausschließlich Markdown-Dateien unter `docs/`. Nach Übernahme von `0741be7ea`
bestätigte `make spec-abdeckung` die Matrix auf `2ea9b8de6` ohne Änderung. Die Stempel stimmen mit dem
geprüften Stand überein.

| Target | Commit | Exit | Bestandene Fälle | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | `a4e217bf1` | 0 | 433 | 0,218 s | 1558 s |
| `make keycloak-e2e-embedded` | `a4e217bf1` | 0 | 15 | 0,184 s | 159 s |

Der Rechner hatte 20 logische CPUs und rund 31 GiB RAM. Nach 2 GiB Reserve blieben 31 215 067 136 Byte
gemeinsames RAM-Budget. Embedded belegte davon 6 GiB und Keycloak 6,5 GiB. Je Scope galten 300 % CPU,
3 GiB RAM, kein Swap und 3600 s Zeitlimit. PostgreSQL erhielt 200 % und 1 GiB, jeder Archivdienst 100 %
und 512 MiB, Keycloak 200 % und 1,5 GiB. Der Runner erfasste CPU-Zeit und Drosselung je Scope und Dienst.
Im Embedded-Scope waren es 624,94 s CPU-Zeit und 4,63 s Drosselung, im Keycloak-Scope 126,59 s und 5,42 s.
Die [Paarversuche](../../adr/belege/0239/README.md) belegen die Isolation nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md). Die CPU-Limits folgen
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Mit Embedded überschnitten sich für slice-787 `make e2e-embedded`, `make process-proof-check`,
`make docs-check-host`, `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung`,
`make port-signaturen-check` und `make gates`. Für slice-740 lief zuerst `make keycloak-e2e-embedded`,
danach `make e2e-embedded`.
Während des Keycloak-Laufs lief für slice-740 `make e2e-embedded`.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning` und
die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-29 gegen das
[Register](../observations/README.md) geprüft: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
