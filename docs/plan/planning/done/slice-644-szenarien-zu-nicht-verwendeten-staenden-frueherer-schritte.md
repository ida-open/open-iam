# Slice slice-644: Szenarien zu nicht verwendeten Ständen früherer Schritte

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)

**Berührte Spec-Stellen:** `SPEC-057` (`SEC-53` (n), (o) und (p)) · `SPEC-402` Nr. 7 e) — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-644)

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Drei Fälle der Spezifikation laufen mit PostgreSQL. Beseitigt eine Person nur ein Hindernis für einen
früheren Schritt, bekommt sie die Rolle, die ein späterer Schritt vergibt. Hängt der spätere Schritt an ihrer Angabe
oder führt sie das erwartete Ereignis herbei, bekommt sie sie nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md),
  das die Fälle dort wiederholt.
- Keine übrigen Buchstaben von `SEC-53` — ihre Träger stehen in
  [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) §3.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Szenarien:** `SEC-53` (n), (o) und (p) laufen mit ihren Gegenproben in `make e2e-embedded`, ausgenommen
      „`result` im Feld“ ([slice-312](../in-progress/slice-312-produktive-prozessausdruecke-anbinden.md));
      jede übrige dort genannte
      Mutation wird rot.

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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (neue Testklasse mit eigener Datenbank) | neu | Zellen N1 bis N6 |
| ebenda `ProzessUrheberFixture.kt` | update | verstellbare Uhr und Ereignislauf wie `ProzessRechteFixture`, Zahlenattribut an `UrheberIdentitaet`, Lesen von `origin_causes` |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 2 bis 3 Kotlin-Dateien.

**Gemeinsamer Aufbau:** Auslöser ist `RelationChanged.v2` mit `CREATED` zu `urheber_mitglied_person`: V hängt den
Eintrag an die Identität von U, alles andere legt X an. Der zweite Schritt ist `ASSIGN_ROLE` für diese Identität. So
greift die Standwahl nicht, und keine Handlung von U löst den Prozess aus. Die Beziehung in N3 ist
`urheber_mitglied_einheit`. „Nach dem ersten Versuch“ heißt: Die Instanz steht mit einem gezählten Versuch auf
`RUNNING`, U handelt, dann rückt die Uhr über das Backoff.

**Matrix nach Klassen** (alle in `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| N1 | (n): Regel des ersten Schritts teilt über den Pfad durch ein Zahlenattribut der Identität von U mit dem Wert 0; U setzt es vor bzw. nach dem ersten gescheiterten Versuch auf 1; kein Schritt verwendet das Resultat | U trägt die Rolle, `origin_causes` der Zuweisung nennt V und nicht U; im zweiten Lauf vorher `RUNNING` mit einem Versuch | E2E | jedes Regelresultat zählt |
| N2 | N1 mit einem `BRANCH` über das Resultat | `OWN_ADVANTAGE_REJECTED`, keine Rolle, `FAILED` | E2E | Regelresultat am `BRANCH` ohne Urheber |
| N3 | (o): erster Schritt legt mit `CREATE_RELATION` die Beziehung zur Einheit aus `ziel` an (`max` 1, kein Vorteil für U); U entfernt die bestehende vor bzw. nach dem ersten gescheiterten Versuch | Beziehung besteht, U trägt die Rolle, `origin_causes` nennt V und nicht U; im zweiten Lauf vorher `RUNNING` mit einem Versuch | E2E | geprüfte Kantenmenge eines früheren Schritts zählt |
| N4 | N3 mit Feld des zweiten Schritts, das die Beziehung über einen Pfad liest | `OWN_ADVANTAGE_REJECTED` | E2E | Pfadlesung ohne Kantenmenge |
| N5 | (p): erster Schritt wartet mit `WAIT_FOR_EVENT` auf `ObjectChanged.v2`, `UPDATED`; U ändert mit der Korrelation von V ein Objekt, das kein Schritt liest | vorher `RUNNING` am Warteschritt; danach `OWN_ADVANTAGE_REJECTED`, `causes` der Instanz nennen V und U | E2E | Urheber des konsumierten Ereignisses werden nicht vereinigt |
| N6 | N5 mit X statt U | U trägt die Rolle | E2E | jede Person am Ereignis führt zur Abweisung |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SEC-53` (n): Ablauf und Orakel; Gegenproben | N1; N2 |
| `SEC-53` (o): Ablauf und Orakel; Gegenprobe | N3; N4 |
| `SEC-53` (p): Ablauf und Orakel; Gegenprobe | N5; N6 |
| Teilfall „`result` im Feld“ in (n) | Ausnahme: [slice-312](../in-progress/slice-312-produktive-prozessausdruecke-anbinden.md), Zelle R-2; liegt er vorher ohne R-2 in `done/`, trägt dieser Slice die Zelle |
| DoD Szenarien | N1 bis N6 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt in `done/`. Kein Slice in
`in-progress/` nennt in §3 `ProzessUrheberFixture.kt`. Weitere Vorgänger gibt es nicht. Der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben. Das
[Planreview](../../../reviews/2026-12-25-slice-644-plan-review.md) ist eingearbeitet.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): (o) geht mit N3 und N4 in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Fall wird am heutigen Code rot; der Befund bekommt einen eigenen Slice.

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

Keine offenen Risiken.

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

**Lieferung.** N1 und N3 belegen die Zuweisung an U nach einem beseitigten Hindernis vor dem ersten Versuch und
nach einem gezählten Fehlversuch. N2 und N4 belegen die Abweisung, sobald der Zweig das Ergebnis verwendet oder
der Rollenbefehl die Beziehung liest. N5 und N6 trennen den Beitrag von U zum konsumierten Ereignis vom Beitrag
von X. Den Feldzugriff auf `result` trägt [slice-312](../in-progress/slice-312-produktive-prozessausdruecke-anbinden.md)
in R-2. Die verteilte Wiederholung liegt bei
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

[Code-Review](../../../reviews/2026-12-28-slice-644-code-review.md),
[Verifikation](../../../reviews/2026-12-28-slice-644-verifikation.md) und
[Validierung](../../../reviews/2026-12-28-slice-644-validierung.md) belegen Fälle und Mutationen.
Auf `429fe980f` meldete `make gates spec-abdeckung` Exit 0, gültige Stempel und 4500 Fälle mit Kennung
bei null Befunden. Die Teststempel stehen in `13fab1294`. Auf `main` bestand `make gates` auf `53f2a69b2` mit Exit 0.
Seit dem E2E-Stand änderte sich bis dahin ausschließlich die Planungsdokumentation.

**Abschlussläufe.** Von 20 logischen CPUs und 31 GiB RAM blieben zwei CPUs und 2 GiB reserviert.
Je Target galten 300 % CPU, 3 GiB RAM, kein Swap und 3600 Sekunden, für PostgreSQL 200 % und 1 GiB,
für vier Archivplätze je 100 % und 512 MiB. Nach [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md)
lief Embedded parallel zu Embedded von slice-645 auf `d40b98192` mit getrennten Arbeitsbäumen, Gradle-Verzeichnissen
und Compose-Projekten. Beide reservierten Profile zusammen beanspruchten 18 CPUs und 12 GiB.
Keycloak lief als einziger Durchstich mit zusätzlich 200 % und 1,5 GiB für Keycloak, neben den Gates auf
`main` und dem Testlauf von slice-635.

| Ziel | Commit | Exit | Laufzeit |
|---|---|---:|---|
| `make e2e-embedded` | `ac161c8a8` | 0 | 21:04:31 bis 21:26:01, 1290 s |
| `make keycloak-e2e-embedded` | `ac161c8a8` | 0 | 21:32:38 bis 21:35:27, 169 s |

**Beobachtung.** `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` hat einen
[Beleg](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-644.md).
Die Wellen-Closure prüft T3 und die drei Paarungen. §6 führt keine offenen Risiken.

**Steering-Loop.** Neuer Sensor in `ProzessHindernisDurchstichTest`. Der gezählte Fehlversuch macht sichtbar,
ob der Prozessstand die Person, die ein Hindernis beseitigt, als Urheber übernimmt. Die Gegenprobe liest denselben
Wert über den Zweig oder den Rollenbefehl und verlangt die Abweisung wegen eigenen Vorteils.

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
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
