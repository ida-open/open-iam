# Slice slice-795: Läufe der Pseudonymisierung mit dem Kern und im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-33](../../../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

**Berührte Spec-Stellen:** `SPEC-299` Nr. 2 b) bis d) (Driving-Port-Szenarien und Bericht) ·
`SPEC-242` (`PSEUDO-E2E-009`, `-020`) · `SPEC-239` Nr. 7 b) · `SPEC-241` Nr. 2 und Nr. 3 ·
`SPEC-484` · `SPEC-081` · `SPEC-542` Anm. 10 Nr. 6 und 7 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-795)

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `PSEUDO-E2E-009` läuft mit 501 Objekten in der Basiskomposition mit PostgreSQL, die Rückführung über den Port
gelingt nach jeder Vernichtung, und die Szenarien von `PseudonymizationRunPort` laufen gegen den Kern.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die übrigen Schritte von `PSEUDO-E2E-020` und nicht die Fälle mit kleiner Gruppengröße —
  [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) (C11 bis C15).
- Nicht die Szenarien der Rückführung —
  [slice-168](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md).
- Nicht `BGW-SC` mit dem Kern und nicht `list`, `read` und `resume` als eigene Kernfälle —
  [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
   (B10 bis B12, B15).
- Die weitere Komposition gehört zu
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine Änderung am Hauptcode; ein Befund geht an den Slice, der die Stelle gebaut hat.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Port:** `make contract-test` weist die in `make test` ausgeführten Fälle `PSEUDO-E2E-009.1` bis `.11`
      für Double und Kern aus (L1).
- [x] **E2E:** `PSEUDO-E2E-009` läuft vollständig, `-020` endet mit der Rückführung über den Port (L2 bis L6).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Der Diff ändert `referenzanwendung/` (`SPEC-542` Anm. 10 Nr. 7). Nach Nr. 6 b) laufen alle E2E-Targets
      nacheinander auf dem Stand für `main`. §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig
      laufende Targets, Wartezeit bis zum Start und Laufzeit.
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
| `blf/testing/blf-testing/src/test`: `PseudonymizationRunPortTest.kt`, `ContractGateTest.kt` | update | L1. Den bestehenden Lauf mit `RunFixture` für den zusätzlichen Adapter `core` des `GateCatalog` nutzen. Der Port bleibt einmal registriert |
| `referenzanwendung/src/durchstich/`: `TresorumstellungDurchstichTest.kt` | neu | L2 bis L4, L6; eigener Mandant je Fall, L2 und L4 mit genau 501 Objekten, L3 mit einem |
| ebenda, `PseudonymRekeyDurchstichTest.kt` aus [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) zu `PSEUDO-E2E-020` | update | L5, L6 · C11 führt bereits beide Attribute eines Objekts über den Port zurück. Ein zweites mit eigenem Klartext und der Scanner kommen hinzu |
| ebenda, `ProtectedValuesDurchstichTest.kt`, `ProtectedValuesFixture.kt` | update | Stabiler Wechsel mit Gleichheitsabfrage am Port. `beforeClaim` hält vor der Übernahme, `heldAtCommit` nach dem Commit der ersten Gruppe |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md`, `harness/sensors/contract-test.md` | update | neue Fälle der Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix; Stempel schreibt allein der Lauf |
| `referenzanwendung/src/durchstich/`: `ReidentificationScanner.kt` | update | L6 · gemeinsame Suche nach Text, Form und Bytefolge sowie Öffnen des Tresoreintrags |
| ebenda, `PseudonymSignals.kt` | neu | L6 · Eingaben am Telemetrieport vor der Puffergrenze des Testadapters |

**Abgleich vor Code.** In L1 teilen sich der Einzeltest und der Katalog den Lauf mit `RunFixture`. In L2 und L4
steht der Lauf für `pin` an. Der unabhängige Lauf für `phone` wird mit `ProtectedValuesFixture.pinFirst` getrennt
gesteuert und vor der
Vernichtung ebenfalls abgeschlossen. Für die Gleichheitsabfrage wechseln Such- und Siegelschlüssel zusammen.
Die Reihenfolge der Objekte folgt den vorzeichenlosen Kennungen. L3 und L4 unterbrechen den Tresor beim
gebundenen Lesen. L6 prüft die Ausgaben und die gespeicherten Zeilen des Mandanten nach jedem der Fälle.

**Gelesen wurden** außerdem `SPEC-087`, `SPEC-236` Nr. 7 und `SPEC-486` Nr. 1.

**Benannt statt gebaut.** Die Grenzen des Schlüsselwechsels und das Offenlegungsverbot sind hier für die
Abläufe der Satztabelle belegt. Gleichzeitige Anlagen und Löschungen beim Siegelwechsel gehören zu slice-463.
Die übrigen Kriterien außerhalb der Szenarien und die weitere Komposition bleiben gemäß §1 ausgeklammert.

**Größe:** etwa 7 Kotlin-Dateien (Schätzung).

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | `PseudonymizationRunScenarios` am Kern mit der `RunFixture` aus `PseudonymizationRunPortTest` und am Double | Je Adapter alle 11 `PASS` im Bericht, mit Teil-Vermerk zu Gruppen und Ereignis | Unit (`make test`, Bericht `make contract-test`) | Kennungen vorzeichenbehaftet geordnet (`.6`), `resume` ohne Recht (`.3`), zusätzlicher Adapter fehlt im Bericht |
| L2 | 501 Objekte, je eigener Klartext, Gruppengröße 500; Worker angehalten vor der Übernahme und nach dem Commit der ersten Gruppe; danach zu Ende, alter Schlüssel vernichtet | `read`: `PENDING` ohne `total` und `unreadable`; `RUNNING` mit 500 und 501; `COMPLETED` mit 501, 501 und 0. Objektzustand unverändert. Gleichheitsabfrage und Rückführung über den Port vor dem Lauf, an beiden Haltepunkten und nach `COMPLETED` am ersten, 500. und 501. Objekt gleich; nach der Vernichtung an jedem Objekt. Genau ein Ereignis `MIGRATION` mit `objectCount` 501 | E2E | zweite Gruppe entfällt; Suche allein unter dem neuen Schlüssel während des Laufs; `total` schon bei der Anlage |
| L3 | Tresor fällt aus bis `QUARANTINED`; `resume` ohne und mit `pseudonymization.run.resume` | ohne Recht `ACCESS_DENIED`, der Lauf bleibt `QUARANTINED`; mit Recht `COMPLETED` | E2E | Recht nicht geprüft |
| L4 | Ausfall nach dem Commit der ersten Gruppe bis `QUARANTINED`, danach `resume` | `COMPLETED`; genau zwei Ereignisse `MIGRATION` mit 500 und 1 | E2E | Wiederaufnahme beginnt von vorn |
| L5 | Ende von `PSEUDO-E2E-020` nach der Vernichtung von V0 und V1 | `execute` liefert je Objekt den Klartext | E2E | Eintrag bleibt unter V0 gesiegelt |
| L6 | Scanner beim stabilen Wechsel und nach L2 bis L5 | Canary und Formen fehlen an den jeweils für sie genannten Orten nach `SPEC-242`, der Klartext liegt im Tresor allein versiegelt | E2E | Form im Suchereignis, Klartext oder Token im Migrationsereignis, Preisgabe hinter der Puffergrenze |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `PSEUDO-E2E-009`, stabil | bestehender Fall in `ProtectedValuesDurchstichTest` mit Abfrage am Port, gesteuerten Token, Scanner und Tag |
| `PSEUDO-E2E-009`, rückführbar; zweiter Fall; dritter Fall | L2; L3; L4 |
| `PSEUDO-E2E-009.1` bis `.11` | L1 |
| `PSEUDO-E2E-020`: Rückführung am Ende | L5; übrige Schritte [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md), C11 |
| `SPEC-241` Nr. 3: gleiche Ergebnisse vor, während und nach dem Lauf | L2 |
| `SPEC-239` Nr. 7 b) | L2, L3, L4 |
| `SPEC-242`: Scanner | L6 |
| `SPEC-299` Nr. 2 b) bis d) und `SPEC-081` (Fallkatalog, Bericht je Umsetzung, Teil-Vermerke) | L1 |
| DoD Port / E2E | L1 / L2 bis L6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-168](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md),
[slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
[slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md)
liegen in `done/`: L2 bis L5 führen über den Port
der Rückführung zurück,
[slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
  baut
den Laufpfad,
[slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) `REKEY_VAULT` und die Klasse zu
`PSEUDO-E2E-020`. Kein anderer Slice wartet auf diesen.
Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): L1 und L2 bis L6 trennen sich.
- `in-progress` → `open` (blockiert): Ein Szenario zeigt einen Fehler im Hauptcode; der Slice wartet auf dessen
  Korrektur.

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

- **Weiter offen.** Die beiden Fälle mit 501 Objekten beanspruchen zusammen 39,845 Sekunden.
  Die [Laufdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-795.md)
  bleibt Gegenstand der Wellen-Closure. §7 nennt die Messwerte.

## 7. Closure-Notiz

**Ergebnis am 30.12.2026.** Der Vertragsbericht weist für `core` und `memory` je elf bestandene
Szenarien des Laufports aus. Die Teilvermerke grenzen die Prüfung der Gruppen und Ereignisse ab.
Diese Prüfung übernimmt der Durchstich mit PostgreSQL. Nach dem ersten Commit stehen 500 von
501 Objekten im Lauf. Nach einem Ausfall an dieser Grenze öffnet die Wiederaufnahme genau das
letzte Objekt. Ohne das Recht zur Wiederaufnahme bleibt der Lauf in Quarantäne.

Nach der Vernichtungsmeldung findet die Gleichheitsabfrage in L2 jedes der 501 Objekte und die
Rückführung liefert den ursprünglichen Klartext. In C11 gelingt das für beide Attribute beider
Objekte nach der Meldung für V0 und V1. Das Testmodell setzt `destroyedAt` in der Schlüsselsicht.
Die physische Löschung beim Betreiber liegt außerhalb des Nachweises.

**Rollen und Gegenproben.** Die [Übergabe](../../../reviews/2026-12-30-slice-795-uebergabe.md)
ordnet die Mutationen L1 bis L6 zu. Die [Nachschau](../../../reviews/2026-12-30-slice-795-nachschau.md)
bestätigt die [Korrekturen](../../../reviews/2026-12-30-slice-795-korrekturen.md) zu F-1 bis F-3
aus dem [Review](../../../reviews/2026-12-30-slice-795-review.md). In der letzten Gegenprobe
scheiterten alle 20 mutierten Varianten und alle 26 Kontrollen bestanden.
Die [Verifikation](../../../reviews/2026-12-30-slice-795-verifikation.md) bestätigt beide Lieferpunkte.
Die Validierung entfällt, weil der Slice bestehendes Verhalten durch Tests belegt und weder die
Bedienung noch das Verhalten der Anwendung ändert.

**Lerneintrag für den Steering Loop.** Wenn ein Adapter Signale verwerfen darf, muss der Scanner
für das Offenlegungsverbot die Eingaben am Port vor der Pufferung lesen. Die Auslieferung lässt
sich weiterhin am Empfänger prüfen. Die sieben späten Signale in der Gegenprobe enthielten eine
geschützte Form, die den Empfänger jeweils nicht erreichte. `PseudonymSignals` machte sie beim
stabilen Wechsel für den Scanner sichtbar.

**Register.** [wave-004-kern](../wave-004-kern.md) prüft die drei Paarungen und wägt T3 nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.
Die beiden E2E-Läufe dauerten zusammen 1997 Sekunden. Auf die Fälle mit je 501 Objekten
entfielen 28,865 Sekunden für L2 und 10,980 Sekunden für L4, zusammen 39,845 Sekunden.

- [Lesepunkt nach der Vernichtung](../observations/BEO-ALL/falltabelle-beschreibt-anderen-ablauf/evidence/slice-795.md)
- [Tokenstrom](../observations/BEO-ALL/zufallsstrom-des-pflichtfalls-nicht-steuerbar/evidence/slice-795.md)
- [Scanner und Puffergrenze](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-795.md)
- [Szenario am stabilen Wechsel](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-795.md)
- [Dauer der Durchstiche](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-795.md)

### Prüfläufe

Auf dem [gemeinsamen Stand](../../../reviews/2026-12-30-slice-795-zusammenfuehrung.md) `a3489a759`
endete `make -k test contract-test spec-abdeckung integration-test stempel-check gates` mit Exit 0.
Alle 637 Vertragsfälle bestanden. Archiv, Persistenz und Keycloak liefen frisch. Beide DDL-Stempel
waren gültig. `make stempel-check` meldete keine offene Integrations- oder Generatoreinheit.
`282e4d88b` enthält die erzeugten Stempel. Nach der Übernahme der Dokumentation von `main`
in `d58654509` endete `make spec-abdeckung docs-check-host` mit Exit 0. Die
[Matrix](../../../developer/spec-abdeckung.md) in `674c28663` berücksichtigt alle 53 stempelbaren Einheiten.
Seit dem geprüften Baum änderte sich ausschließlich Dokumentation.

Die E2E-Läufe starteten nacheinander auf dem sauberen Stand für `main`.
Die Wartezeit zählt ab der ersten Anfrage. Das RAM-Limit in der Tabelle umfasst die Dienste.

| Target | Stand | Start MEZ | Exit | Bestanden | Wartezeit | Laufzeit | RAM |
|---|---|---|---|---|---|---|---|
| `make keycloak-e2e-embedded` | `674c28663` | 07:29:42 | 0 | 15 von 15 | 0,481 s | 183 s | 6,5 GiB |
| `make e2e-embedded` | `674c28663` | 07:32:46 | 0 | 438 von 438 | 0,340 s | 1814 s | 6 GiB |

Der Rechner 82Y3 mit Intel Core i9-13900H hatte 20 logische CPUs und nach 2 GiB Reserve
31.215.067.136 Byte gemeinsames RAM-Budget. Je Scope galten 300 % CPU und 3 GiB RAM ohne Swap,
für PostgreSQL 200 % und 1 GiB, je Archiv 100 % und 512 MiB, für Keycloak 200 % und 1,5 GiB.
Keycloak hatte zwei Archivplätze, Embedded vier. CPU-Zeit und Drosselung im Scope betrugen
151,18 s und 5,46 s bei Keycloak sowie 719,46 s und 3,06 s bei Embedded. Getrennte Arbeitsbäume,
Gradle-Ablagen und Compose-Projekte sicherten die Parallelität nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Beim Start von Keycloak lief für slice-636
`make -k test contract-test spec-abdeckung integration-test stempel-check gates`.
Während Keycloak kamen die Werkzeugprüfung von slice-789 und die drei bei Beginn von Embedded
laufenden Prüfungen hinzu. Das waren `make gates` für slice-636, `make hooks-install test` für
slice-789 und `make -k test process-proof-check` für slice-312. Ab 07:33:56 lief auch
`make e2e-embedded` für slice-636. Während Embedded liefen zeitweise `make test` für slice-312
und slice-789, erneut `make -k test process-proof-check` für slice-312 sowie
`make -k test contract-test integration-test spec-abdeckung stempel-check gates` für slice-789.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Tests von `blf-testing` und
der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-29 im [Register](../observations/README.md)
gesichtet. Die Matrix berücksichtigt `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/falltabelle-beschreibt-anderen-ablauf`. Für die Laufbelege gilt
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`. Zum Start am 2026-12-30 erneut gesichtet.

Alle berührten Sub-Areas GF.
