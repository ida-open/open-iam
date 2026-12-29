# Slice slice-646: Regel-Szenarien zu fehlenden Werten und Validierungen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) (Fitness Function, Zeile „Regel-E2E“)

**Berührte Spec-Stellen:** `SPEC-466` (`REG-E2E-005`, `REG-E2E-006`) · `SPEC-460` · `SPEC-461` — gelesen, nicht
geändert.

**Verantwortlich:** Codex (slice-646)

**Autor:** Claude (Planner). **Datum:** 2026-12-23; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Zwei Regel-Szenarien der Spezifikation laufen mit PostgreSQL: Regeln mit fehlenden Eingabewerten verhalten
sich je Wirkung wie zugesagt, und Validierungen weisen eine Änderung vollständig ab.

**Ist:** F4 und F5 laufen in `ValidierungDurchstichTest`; sie erhalten die Kennung des Szenarios. F1 bis F3 und F7 sind
neu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Kein `REG-E2E-003`, `-004` und `-007` —
  [slice-645](../done/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md),
  eigene Szenarien, eigener Aufbau.
- Kein Löschen der Vorgesetzten (F6) —
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) in
  `wave-005-iam`; bis dahin weist der Objektport das Löschen einer Identität ab. `REG-E2E-006` ist erst mit ihm
  vollständig belegt.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md),
  das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Fehlende Werte:** `REG-E2E-005` läuft grün, je Wirkung mit und ohne `coalesce`.
- [x] **Validierungen:** `REG-E2E-006` läuft grün, ausgenommen das Löschen
      ([slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md)).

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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (eine neue Testklasse auf `MutationRightsFixture`) | neu | F1 bis F3, F7 |
| ebenda `ValidierungDurchstichTest.kt` | update | F4, F5: Tag am ersten Fall |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 2 Kotlin-Dateien.

**Abgleich vor Code:** `ValidierungDurchstichTest` führt fünf Fälle. Der erste Fall hält die Prüfung der Reihenfolge
und aller Zeilen außerhalb des Audits sowie die Relation. Er erhält den Tag mit der Grenze aus F6. Die neue Klasse
`FehlendeWerteDurchstichTest` nutzt für F1 und F2 je eine Identität ohne Nachnamen. F2 liest nach der Verzweigung
den vom Prozess geschriebenen Namen und die abgeschlossene Instanz. F3 belegt mit der gelöschten Beziehung die
Neuberechnung, mit dem nicht genommenen Zweig von `if` die strikte Auswertung. F7 prüft die Kennung und den
Bestand nach der Übergabe.

**Benannt statt gebaut:** F6 liegt bei slice-460, der verteilte Nachweis bei slice-512. Die beiden Lieferpunkte
halten die übrigen Fälle der Szenarien. Dauerhafte Zustellung, Paketintegrität und weitere Kompositionen bleiben
außerhalb der Matrix. Die Sichtung von `BEO-ALL/szenario-der-nachweisliste-ohne-fall` ergibt die Zuordnung F1 bis F7
einschließlich der offenen Zelle F6 in der Satztabelle.

**Matrix nach Klassen** (alle in `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| F1 | 005: `REJECT` am Typ `identity`, `when` vergleicht ein nicht gesetztes Attribut mit `a`; dasselbe mit `coalesce` auf `a` und auf `b` | abgewiesen; abgewiesen; angenommen | E2E | fehlender Wert gilt als falsch; `coalesce` liefert den fehlenden |
| F2 | 005: `DECIDE` mit denselben drei Bedingungen, danach `BRANCH` mit je einem Befehl | `otherwise`; `then`; `otherwise`; die Instanz endet ohne gescheiterten Versuch | E2E | fehlender Wert gilt als Fehler oder als wahr |
| F3 | 005: `SET_CALCULATED_ATTRIBUTE` aus einem Attribut am Ende eines Pfads: Beziehung besteht, dann entfernt; dasselbe mit `coalesce`; `if` mit wahrer Bedingung und fehlendem Wert im anderen Zweig | Wert, danach nicht gesetzt; Ersatzwert; nicht gesetzt | E2E | alter Wert bleibt; nur der gewählte Zweig zählt |
| F4, F5 | 006: zwei zutreffende Validierungen; Relation gegen eine Validierung der Quelle | wie gebaut; Tag `REG-E2E-006` | E2E, Bestand | erste beendet die Prüfung; Folge der Pakete; Relationsweg prüft nicht |
| F7 | 006: Übergabe mit `REJECT` auf den verwalteten Typ `role` | `RULE_PACKAGE_REJECTED` mit Regelkennung, kein Stand gespeichert | E2E | Paketprüfung lässt es zu |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `REG-E2E-005` | F1 bis F3 |
| `REG-E2E-006` | F4, F5, F7; Löschen des Ziels: Ausnahme, [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) |
| [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md), Fitness Function, Zeile „Regel-E2E“ | F1 bis F5, F7; Löschen des Ziels [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md); Übriges [slice-645](../done/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md); verteilter Lauf [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Fehlende Werte / Validierungen | F1 bis F3 / F4, F5, F7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Keine offene Bedingung;
[slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) liegt in `done/`, `DECIDE` ist angebunden.
Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben. Der Slice ändert
`MutationRightsFixture.kt` nicht; braucht er es doch, stimmt er sich mit
[slice-737](../done/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md) ab. Das
[Planreview](../../../reviews/2026-12-25-slice-646-plan-review.md) ist eingearbeitet.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `REG-E2E-006` geht mit F4, F5 und F7 in einen eigenen Slice.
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

- `REG-E2E-006` bleibt bis slice-460 unvollständig — **Ausgang:** weiter offen,
  [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md).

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

**Ergebnis.** Die Basiskomposition belegt F1 bis F5 und F7 für `REG-E2E-005` und `REG-E2E-006`.
[Review](../../../reviews/2026-12-28-slice-646.md),
[Verifikation](../../../reviews/2026-12-28-slice-646-verifikation.md) und
[Validierung](../../../reviews/2026-12-28-slice-646-validierung.md) bestätigen die Lieferpunkte.
Das Risiko aus §6 bleibt für F6 bei [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md)
offen. Den Vergleich der Kompositionen übernimmt
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
Die persönliche Betreiberabnahme steht aus.

**Abschlussläufe.** Auf `a301f35b7` bestand `make gates spec-abdeckung stempel-check`. Die Stempel der
Referenzanwendung liegen in `916fb28b9`. Auf `main` bestand `make gates` auf `c933fcb8f` mit Exit 0.

| Target | Commit | Exit | Laufzeit |
|---|---|---:|---:|
| `make e2e-embedded` | `a71faa1e4` | 0 | 1335,585 s |
| `make keycloak-e2e-embedded` | `a71faa1e4` | 0 | 174,536 s |

Beide Läufe folgten aufeinander mit je 300 % CPU, 3 GiB RAM, 0 Swap und 3600 Sekunden Zeitlimit.
Embedded lief parallel zu slice-635 auf `ff07c187a` mit getrennten Arbeitsbäumen, Gradle-Ablagen und
Compose-Projekten. Keycloak lief als einziger Durchstich neben den Gates von slice-635.
Der Vergleich von `a71faa1e4` mit `c933fcb8f` ergibt ausschließlich Änderungen unter `docs/`.
Damit trägt der E2E-Stand den Abschluss gemäß
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Beobachtung.** Die
[Messung](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-646.md)
zu `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` geht in die Abwägung von T3 ein.
Die Closure von [wave-004-kern](../wave-004-kern.md) prüft T3 und die drei Paarungen.

**Steering-Loop.** Neuer Sensor in `FehlendeWerteDurchstichTest`. F3 beginnt mit einem gesetzten
abgeleiteten Wert. Erst der Vergleich nach dem Lösen der Beziehung erkennt, ob die Neuberechnung
einen veralteten Wert stehen lässt oder den Ersatz aus `coalesce` einsetzt.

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
