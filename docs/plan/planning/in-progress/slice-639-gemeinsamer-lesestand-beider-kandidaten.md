# Slice slice-639: Gemeinsamer Lesestand beider Kandidaten eines Prozessschritts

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
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (erster Bauschritt)

**Berührte Spec-Stellen:** `SPEC-457` Nr. 5 a) und b) · `SPEC-401` Nr. 4 · `SPEC-402` Nr. 7 d) und e) ·
`SPEC-542` Anm. 10 Nr. 2 und 7 — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig `slice-639`

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozessschritt wertet seine Felder zweimal aus: auf der Ereignisgrundlage O und auf dem gesperrten
Stand N. Was die eine Auswertung über Relationen gelesen hat, verwendet die andere unverändert. Ein Unterschied
zwischen O und N kommt dann nie daher, dass jemand zwischen den beiden Lesungen etwas geändert hat.

**Ist:** Jede Auswertung liest Kanten, Zielobjekte und Urhebermengen neu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Einträge in `originalState` —
  [slice-640](../in-progress/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md)
  und
  [slice-617](../open/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md); dieser Slice ändert allein,
  wie
  oft gelesen wird.
- Kein gemeinsamer Stand über mehrere Schritte oder Transaktionen: Die Spezifikation bindet ihn an einen Schritt.
- Keine Sperre auf Relationen oder Zielobjekte — nicht verlangt; eine Änderung durch andere bleibt möglich.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Lesestand:** Kantenmenge, Zielobjekt und Urhebermenge liest ein Schritt in seiner Transaktion je einmal; O, N
      und der Ausweichkandidat verwenden dieselben Werte und Urheber.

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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/CandidateReads.kt` | neu | Speicherleser, die jede Lesung einer Transaktion einmal ausführen, und ihre Bindung an das Objekt der Transaktion |
| `ProcessStepEvaluation.kt` (ebenda) | update | Kandidaten lesen über den Lesestand, das gespeicherte Objekt über die Speicher; `RelationExpressionReads.kt`, `RecalculationPreparation.kt` und `RuleGraphCalculationPreview.kt` bleiben unverändert |
| `CandidateReadsTest.kt` (`blf-engine`), `CandidateReadStandTest.kt` (`blf-testing`) | neu | Zellen der Stufe Unit an der Bindung bzw. an der Auswertung |
| `ProcessStandwahlTest.kt`, `ProcessOwnWritesTest.kt`, `StandwahlFixture.kt` (`blf-process`) | update | beide Kandidaten und die Nachprüfung früherer Schreibungen erhalten dasselbe Objekt der Transaktion |
| `ObjektUndRelationsspeicherIntegrationTest.kt` (`blf-persistence-postgresql`) | update | Zelle L4a; die Build-Datei bleibt |
| `KandidatenLesestandDurchstichTest.kt` (`referenzanwendung/src/durchstich/`) | neu | Zelle L4 |
| `tools/repo/process-proof/` (`soll.tsv`, `soll-jdk21.tsv`, `soll-jdk25.tsv`) | update, soweit der Lauf ein Delta zeigt | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/` (`test.md`, `integration-test.md`, `durchstich.md`), `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Bindung des Lesestands:** Jeder Versuch eines Schritts mit Standwahl läuft in einer eigenen Transaktion
(`ProcessKernel.retrying`). Der Lesestand hängt deshalb am Objekt der Transaktion, nach Identität, und liegt in
`ProcessStepEvaluation` (Klasse `CandidateReads`); die Verträge in `blf-api` bleiben. Er gilt allein für die
Auswertung eines Kandidaten; die Auswertung über das gespeicherte Objekt liest wie bisher, auch bei der Übernahme von
Instanzen (`ProcessClaimPlanner`). Er gilt allein für diese Transaktion und hält sie nicht
fest; entfernt wird er beim nächsten Zugriff, nachdem die Speicherbereinigung ihr Objekt freigegeben hat.
Braucht der Bau doch eine Änderung am Port, ist das eine Planänderung vor dem Code.

**Teststufe von L4:** Die Fitness Function von
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) nennt
`make test` und `make integration-test`. Den Lesestand hält die Engine; der Core gehört nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b) und `SPEC-542` Anm. 10
Nr. 2 nicht in die Integration eines Adapters. `make integration-test` belegt deshalb den Teil des Speichers (L4a):
Eine zweite Lesung sieht die fremde Änderung. Dass die Auswertung sie nicht verwendet, belegen L1 bis L3 in `make test`
und L4 mit Engine und PostgreSQL in `make e2e-embedded`. Zusammen decken sie die Zeile; die ADR bleibt unverändert.

**Schlüssel und Fehler:** Gemerkt wird je Mandant das Zielobjekt nach Typ und Kennung, auch seine Abwesenheit, die
Kantenseite nach Relationsart, Quelle und Seitenanfang und die Urhebermenge je Stand. Eine Lesung, die mit einem Fehler
endet, wird nicht gemerkt. Gemerkt wird unterhalb der Pfadauflösung: Aufwand und Prüfungen eines Pfads laufen je
Auswertung vollständig. Die Reihenfolge nach `SPEC-402` Nr. 7 d) bleibt: Die Menge eines Stands wird erst gelesen, wenn
eine Auswertung ihre Werte gelesen hat, und jede spätere verwendet diese Werte.

**Größe:** 9 Kotlin-Dateien. **Gemeinsame Dateien mit laufenden Slices:** `tools/repo/process-proof/` mit
[slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md).
Mit [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) und
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) gibt es keine gemeinsame
Kotlin-Datei; Matrix, Sensor-Beschreibungen und Stempel entstehen nach dem letzten Merge von `main` neu.

**Gemeinsame Dateien mit späteren Slices:** `ProcessStepEvaluation.kt` mit
[slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md),
[slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) und
[slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md); `ProcessStandwahl.kt` mit
[slice-617](../open/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md). Alle folgen diesem Slice oder
gleichen beim Merge ab.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | Zielobjekt wird zwischen den Auswertungen von O und N geändert | gleicher Wert auf beiden | Unit | zweite Auswertung liest neu |
| L2 | Kante wird dazwischen entfernt bzw. angelegt | gleiche Kantenmenge auf beiden | Unit | wie L1, nur Kanten |
| L3 | Urhebermenge des Zielobjekts oder der Kantenmenge wächst dazwischen | gleiche Urheber auf beiden | Unit | wie L1, nur Urheber |
| L4 | L1 bis L3 mit Engine und PostgreSQL; eine zweite Verbindung schreibt dazwischen fest | wie dort | E2E (`make e2e-embedded`) | Zielobjekt, Kanten bzw. Urheber werden neu gelesen, je einzeln rot |
| L4a | Zielobjekt, Kante und Urhebermenge zweimal in einer Transaktion gelesen; eine zweite schreibt dazwischen fest | die zweite Lesung am Speicher liefert den neuen Stand | Integration | die Transaktion liest aus einem festen Schnappschuss (`REPEATABLE READ`) |
| L5 | nächster Schritt; Wiederholung nach Rollback; anderer Mandant; zwei zugleich offene Transaktionen; beendete Transaktion | jede liest neu, keine sieht den Stand der anderen; der Lesestand hält die beendete nicht fest | Unit | Lesestand überlebt die Transaktion; er hängt an einem gleichen statt am selben Transaktionsobjekt; der Schlüssel ohne Mandant; starker Verweis auf die Transaktion |
| L6 | O und N werten verschiedene Schritte mit verschiedenen Pfaden aus (ein Schritt liest alle seine Pfade für jeden Kandidaten) | jeder Pfad wird gelesen, keiner fehlt | Unit | zweite Auswertung liest nur, was die erste las |
| L7 | Lesung scheitert bei der ersten Auswertung | Fehler wie bisher, kein leerer Stand für die zweite | Unit | Fehler wird als „nichts gefunden“ gemerkt |
| L8 | der Befehl desselben Schritts ändert Zielobjekt oder Kante; die Berechnung danach in derselben Transaktion | liest den neuen Stand | Unit | Berechnung benutzt den Lesestand der Kandidaten |
| L10 | Auswertung über das gespeicherte Objekt, zweimal in einer Transaktion, dazwischen geändert | liest neu wie bisher | Unit | der Lesestand gilt auch dort |
| L9 | zweite Auswertung mit Aufwand an der Grenze und darüber | gleiche Zählung und gleicher Fehler wie ohne gemerkte Lesung | Unit | gemerkte Lesungen zählen nicht zum Aufwand |
| L11 | Standwahl mit früherer Eigenschreibung | die Auswertungen beider Kandidaten und die Nachprüfung laufen am selben Transaktionsobjekt, der nächste Schritt an einem anderen | Unit | N wird an einem anderen Transaktionsobjekt ausgewertet |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-457` Nr. 5 a): gemeinsamer Lesestand, auch wenn inzwischen jemand anderes geändert hat | L1 bis L4a |
| ebenda: „in der Transaktion gelesen“ | L5 |
| ebenda: Zielobjekte bleiben an der bisherigen Lesesicht | L6, L7 |
| ebenda: Mandant vor jedem Zugriff | bestehender Fall, bleibt grün; dazu L5 |
| ebenda: direkte Lesungen am auslösenden Objekt, `inputObjectVersion`, überlagertes Entfernen | unverändert, bestehende Fälle bleiben grün |
| `SPEC-457` Nr. 5 b): Fehler und Auswertungsgrenzen wie bei Nr. 1 | L7, L9 |
| `SPEC-402` Nr. 7 d): Mengen aus dem neuesten Stand ihres Trägers | L3, L5; der erste gelesene Stand des Schritts gilt nach `SPEC-457` Nr. 5 a) für beide Kandidaten |
| `SPEC-457` Nr. 5 a): Vergleich pseudonymisierter Werte | Ausnahme: [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function, Zeile „Zielobjekt wird zwischen den Auswertungen von O und N geändert“ (`make test`, `make integration-test`) | L1 bis L3 in `make test`; L4a in `make integration-test`, L4 in `make e2e-embedded` (Absatz „Teststufe von L4“) |
| ebenda, übrige Zeilen | Ausnahme: Träger in §1 von [slice-617](../open/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md) |
| DoD Lesestand | L1 bis L11 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt in `done/`, und kein
Slice in `in-progress/` nennt in §3 `ProcessStepEvaluation.kt` oder `ProcessStandwahl.kt`.
Der Operator hat den Bau am 2026-12-23 freigegeben; der Slice beginnt, sobald einer der drei Plätze frei ist.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): L4 geht als eigener Durchstich in einen eigenen Slice vor slice-617.
- `in-progress` → `open` (blockiert): Der Lesestand lässt sich ohne Änderung an den Verträgen in `blf-api` nicht
  binden; der Architect entscheidet über die Form.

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

- Der gemerkte Stand verdeckt eine Änderung, die derselbe Schritt selbst schreibt. Der Schritt schreibt erst nach der
  Wahl, und die Berechnung nach der Schreibung hat ihren eigenen Leser; L8 prüft es — **Ausgang:** entfallen.
  `ProcessCommandStep` wählt, bereitet vor und schreibt zuletzt; danach wertet dieselbe Transaktion keinen Kandidaten
  mehr aus. Beide Mutationen zu L8 sind rot.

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

**Closure, 2026-12-23.**

- **Was hat funktioniert:** Ein Prozessschritt liest Kantenmenge, Zielobjekt und Urhebermenge je Transaktion einmal. O,
  N und der Ausweichkandidat verwenden dieselben Werte und Urheber, auch wenn dazwischen jemand anderes festschreibt.
  Der Lesestand liegt allein in der Engine (`CandidateReads.kt`); die Verträge in `blf-api` sind unverändert.
- **Was ging anders als geplant:** Der Fall zu L7 blieb unter „gescheiterte Urheberlesung wird gemerkt“ zuerst grün.
  Seit `67682be11` unterscheidet er jeden gelesenen Stand am Handelnden und wird rot. L11 kam vor dem Bau hinzu.
- **Träger, die §3 anders oder nicht nennt:**
  - Fitness Function von
    [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (F-3): Für „rot,
    wenn die zweite neu liest“ nennt sie `make test` und `make integration-test`. Die Bedingung tragen `make test` (L1
    bis L3) und `make e2e-embedded` (L4). In `make integration-test` liegt die Engine nicht im Klassenpfad; L4a belegt
    dort allein, dass eine zweite Lesung am Speicher die fremde Änderung sieht. Die ADR ist angenommen und bleibt
    unverändert; die nächste ADR zu diesem Gegenstand nennt `make e2e-embedded`.
  - L10 (V-1): Dass auch das auslösende Objekt selbst neu gelesen wird, hält `ProcessStepEvaluationTest` über die Liste
    der Zugriffe. Der neue Fall ändert Ziel, Kante und Urheber.
  - L4 (V-2): Der E2E-Fall entfernt eine Kante, legt aber keine an. Das Anlegen tragen L2 an der Engine und L4a am
    Speicher.
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-639-review.md): 0 HIGH, 0 MEDIUM, 2 LOW, 2 INFO; F-1 und
  F-2 sind mit `05aa61ffd` behoben, F-4 mit den Läufen unten.
  [Verifikation](../../../reviews/2026-12-23-slice-639-verifikation.md): 2 INFO, im Nachtrag abschlussreif.
- **Mutationen:** 28 in der Stufe Unit, drei am E2E-Fall, eine an L4a, alle rot, die zu L7 nach der Schärfung; die
  Verifikation fuhr acht eigene, ebenfalls rot. Kontrollläufe grün. Seither ändert sich am Code allein das KDoc von
  `CandidateReads.kt`.
- **Läufe:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make test`, `make contract-test`, `make integration-test` | `434378897` | je 0 |
  | `make stempel-check`, `make spec-abdeckung` | `ae93afd1f` | je 0 |
  | `make e2e-embedded` (238 Fälle) | `81ac1ffbf` | 0 |
  | `make keycloak-e2e-embedded` (14 Fälle, dazu einer im zweiten Testlauf) | `81ac1ffbf` | 0 |
  | `make gates` | `81ac1ffbf` | 0 |

  `434378897` ist der Merge von `main` (`b5a89d298`). Die Integrationseinheit der Persistenz mit L4a lief zuletzt auf
  `67682be11`; `make integration-test` übernahm sie danach über ihren gültigen Stempel. Auslöser der E2E-Läufe ist
  `KandidatenLesestandDurchstichTest.kt` (`SPEC-542` Anm. 10 Nr. 7). Nach `81ac1ffbf` ändern sich allein Dateien unter
  `docs/`; das löst nach Nr. 6 dort keinen neuen E2E-Lauf aus.

  `make gates` auf `main` (§5) steht aus: Der Zweig geht ohne Squash nach `main`, und der Lauf erfolgt dort vor dem
  Push. Bringt `main` vorher eine Datei außerhalb dieser Ausnahme, etwa mit slice-640, laufen auch die E2E-Targets und
  `make spec-abdeckung` erneut.
- **Lerneintrag, benannte Spec-Lücke:** `SPEC-457` Nr. 5 a) regelt den Lesestand bei Änderungen durch andere.
  Was gilt, wenn dieselbe Transaktion zuerst schreibt und danach einen Kandidaten auswertet, sagt die Stelle nicht; der
  gebaute Lesestand lieferte dann den Stand vor der Schreibung. Heute kommt das nicht vor. Träger sind slice-617 und
  slice-651: Beide werten Kandidaten nur vor der ersten Schreibung aus. Ihre Pläne nennen das samt Zelle auf dem Zweig
  `plan-start`. Braucht ein Slice die andere Reihenfolge, entscheidet vorher der Architect.
- **Beobachtungs-Register:** Belege zu
  [Mutation der Fitness Function](../observations/BEO-ALL/fitness-mutation-wirkungslos/evidence/slice-639.md) (zweiter
  Beleg), [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-639.md),
  [Zeile eines Targets](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-639.md) und
  [Kommentar](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-639.md).
- **Folge-Slice:** slice-617, zusammen mit slice-640.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`,
`blf-process`, einen Integrationsfall der Persistenz und einen Durchstich der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` (L4).

Alle berührten Sub-Areas GF.
