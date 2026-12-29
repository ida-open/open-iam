# Slice slice-736: Prozess durch ein deklariertes Ereignis beginnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) („Ereignisse eines
Prozesses“, „Negative (Kreis deklarierter Ereignisse)“) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[ADR-0021](../../adr/0021-workflow-engine.md)

**Berührte Spec-Stellen:** `SPEC-005` Nr. 5 b) und d), Nr. 6 · `SPEC-386` Nr. 6 · `SPEC-402` Nr. 3 ·
`SPEC-440` Nr. 6 h) · `SPEC-457` Nr. 3 · `SPEC-461` Nr. 2 a) · `SPEC-462` Nr. 2, Nr. 3 und Nr. 6 d) ·
`SPEC-465` Nr. 1 und Nr. 4 · `SPEC-466` (`REG-E2E-020`) · `SPEC-542` Anm. 10 Nr. 6 b) und Nr. 7 —
gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-736)

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein `trigger` nennt einen Ereignistyp, den die Anwendung deklariert hat. Erzeugt ein Prozess dieses Ereignis,
beginnt der andere am selben Objekt. Pakete, deren Prozesse einander so ohne Ende beginnen lassen könnten, weist die
Aktivierung ab.

**Ausgangslage vor dem Bau.**
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) erzeugt deklarierte
Ereignisse, und `WAIT_FOR_EVENT` nimmt sie an; den Inhalt baut `ProcessEventStep.kt`, die Namen prüft
`DeklarierteEreignistypen.kt`. Bei `trigger` weist der Reader sie ab, und `EventTrigger` nennt für sie kein Objekt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `trigger` auf die übrigen Ereignisse des Frameworks —
  [slice-738](../in-progress/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md):
  eigene Tabelle je Typ und ohne
  Bezug zur Kreis-Regel; zusammen wären es zwei Reviews.
- Kreise über Änderungen von Daten, Activities und Verbraucher — die Zusage schließt sie aus (K9 hält die Grenze).
- Den Lauf in der verteilten Komposition —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)
  wiederholt `REG-E2E-020` dort.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Auslöser:** Der Reader nimmt deklarierte Typen an und weist jede unzulässige Form ab (T1 bis T3).
- [x] **Beginn:** Aus dem Ereignis entsteht je Definition genau eine Instanz am richtigen Objekt, mit seinen Urhebern,
      im Commit des erzeugenden Schritts (T4 bis T10).
- [x] **Kein Kreis:** Übergabe und Aktivierung weisen Kreise deklarierter Typen ab, und nur diese (K1 bis K10);
      `REG-E2E-020` läuft vollständig in `make e2e-embedded`.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [x] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `make
      process-proof-check` ist grün.
- [x] Die Anwenderdokumentation nennt `trigger` auf deklarierte Typen, die Regel gegen Kreise und was sie nicht erfasst.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      jedes E2E-Target nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/RulePackage.kt` | update | `trigger` mit deklariertem Typ, KDoc der Grenze |
| `blf/domain/blf-model/src/main/java/io/github/pt9912/openiam/blf/model/ProcessStateFacts.java`, `tools/repo/process-proof/soll.tsv` | update | Übereinstimmung von Auslöser und Ereignis: ohne `typeId` passt jeder Typ |
| `blf/core/blf-rules/src/main/kotlin/io/github/pt9912/openiam/blf/rules/RuleChecker.kt` | update | fester Typ des Objekts, Kreis-Prüfung über eine Menge von Paketen |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalog.kt`, `PackageContentReader.kt` | update | Kreis-Prüfung bei Übergabe (Paket) und Aktivierung (alle aktiven Stände) |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/EventTrigger.kt`, `ProcessExecutionAuthority.kt`, `ProcessKernel.kt` | update | Objekt und `typeId` aus dem Ereignis; Beginn auch ohne Objekt |
| `blf/testing/blf-model-tests/src/test/kotlin/io/github/pt9912/openiam/blf/model/`, `blf/core/blf-rules/src/test/kotlin/io/github/pt9912/openiam/blf/rules/`, `blf/core/blf-catalog/src/test/kotlin/io/github/pt9912/openiam/blf/catalog/` | neu | T1 bis T3; K1 bis K9 in der Stufe Unit |
| `Festschreibungen.kt` im PostgreSQL-Durchstich | update | T10 erfasst die Reihenfolge der exklusiven Lesezugriffe der sendenden Seite |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProcessWorld.kt` und neue Klasse daneben | update / neu | T4 bis T10 in der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (neue Klasse zu `REG-E2E-020` und zum Beginn) | neu | E2E-Zellen |
| `docs/user/regelpakete.md`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Verhalten, Target-Zeilen, Matrix, Stempel aus den Läufen |

**Größe:** etwa 8 Dateien im Hauptcode, keine Tabelle, keine DDL, kein neuer Port. `Basiskomposition.kt` bleibt
unverändert: Die Menge der deklarierten Typen reicht slice-296 schon an alle Stellen.

**Zustandsraum:** Typ (deklariert, unbekannt) × `typeId` am `trigger` (fehlt, gleich, anders) × `typeId` im Ereignis
(steht, fehlt) × Objekt (besteht, gelöscht, keines) × Definition (liest das Objekt, liest es nicht) × `occurredAt` (vor,
gleich, nach Wirkbeginn) × Zustellung (im Commit, über den Broker, doppelt). Für Kreise: Kante (deklarierter Typ,
Framework-Ereignis, `WAIT_FOR_EVENT`) × `typeId` im Kreis (gleich, eines fehlt, verschieden) × Länge (1, 2, 3) × Ort
(ein Paket, mehrere, zwei Mandanten) × Zeitpunkt (Übergabe, Aktivierung, zugleich).

„E2E“ läuft in `make e2e-embedded`, „Unit“ in `make test`. Die Zellen sind im Planreview gelesen
([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)).
Die [Nachverifikation](../../../reviews/2026-12-29-slice-736-nachverifikation.md)
ordnet die Ergebnisse und Gegenproben den Zellen zu.

| Zelle | Lage | Erwartung (Stelle) | Teststufe | Rote Mutation |
|---|---|---|---|---|
| T1 | `trigger` auf deklarierten Typ, je mit und ohne `typeId`; Übergabe auch ohne Teilnehmer | gelesen; kanonische Form trägt `eventType` und allein ein genanntes `typeId`; ohne Teilnehmer prüft die Übergabe allein die Struktur (`SPEC-457` Nr. 3) | Unit | der Reader weist deklarierte Typen weiter ab; fehlende Deklarationen gelten als leere Menge |
| T2 | unbekannter Typ; `change` bzw. `relationTypeId` am deklarierten Typ; `typeId` leer oder außerhalb des Musters | je `PROCESS_DEFINITION_INVALID` am Feld (`SPEC-005` Nr. 5 b), `SPEC-462` Nr. 2 a)) | Unit | je Feld: Prüfung entfällt |
| T3 | ohne `typeId`: `EVALUATE_RULE`, `resource` in einem Befehlsfeld, keines von beiden; mit `typeId`: Regel desselben und eines anderen Typs | die ersten beiden und die Regel des anderen Typs `PROCESS_DEFINITION_INVALID`, die übrigen gültig (`SPEC-462` Nr. 2 b) und Nr. 3) | Unit | Typ des Objekts gilt ohne `typeId` als bestimmt |
| T4 | Ereignis mit `typeId` `ticket`; Definitionen mit `ticket`, ohne `typeId` und mit einem anderen Typ | je eine Instanz der ersten beiden am Objekt der erzeugenden Instanz, keine der dritten (`SPEC-462` Nr. 2 a), `SPEC-465` Nr. 4) | Unit, E2E | `trigger` ohne `typeId` passt zu keinem Ereignis; Objekt ist `instanceId` der Quelle |
| T5 | `occurredAt` vor, gleich und nach dem Wirkbeginn; dasselbe Ereignis über den Broker zweimal zugestellt | keine, eine, eine; je Ereignis und Definition genau eine Instanz (`SPEC-005` Nr. 6) | Unit, E2E für die doppelte Zustellung | Vergleich mit `<=`; Schlüssel der Instanz ohne `eventId` |
| T6 | Kette aus drei Definitionen: `ObjectChanged.v2` → X → Y; Fehler nach dem Anhängen von X | je Definition eine Instanz im Commit des erzeugenden Schritts, jeder Schritt in eigener Transaktion; der Fehler hinterlässt weder Zeile noch Instanz, die Wiederholung genau eine | Unit, E2E | Instanz entsteht in eigener Transaktion; der erste Schritt läuft im Commit des Erzeugers |
| T7 | Urheber der erzeugenden Instanz samt verbrauchtem Ereignis einer zweiten Person; zweiter Mandant mit gleicher Definition | `causes` der neuen Instanz sind die der Zeile; im anderen Mandanten keine Instanz (`SPEC-402` Nr. 3) | Unit, E2E für den Mandanten | allein der Auslöser der ersten Instanz; Suche der Stände ohne Mandant |
| T8 | Objekt vor dem erzeugenden Schritt gelöscht; Ereignis einer Instanz ohne Objekt (`aggregateId` gleich `instanceId`, ohne `typeId`); Objekt gelöscht, und der `trigger` der erzeugenden Instanz legt keinen Typ fest (`aggregateId` ungleich `instanceId`, ohne `typeId`) | im ersten Fall Instanz am gelöschten Objekt, ein Schritt, der es liest, `EVALUATION_ERROR`; im zweiten beginnt allein eine Definition ohne `typeId`, ihre Instanz hat kein Objekt; im dritten beginnt allein eine Definition ohne `typeId`, ihre Instanz hat das gelöschte Objekt (`SPEC-462` Nr. 2 c), `SPEC-465` Nr. 4) | Unit | Beginn verlangt ein bestehendes Objekt; `instanceId` gilt als Objekt; fehlendes `typeId` gilt als kein Objekt |
| T9 | Zeile eines deklarierten Typs ohne `aggregateId`, mit ungültiger UUID, mit `typeId`, das kein Text ist, ohne `payload.instanceId` oder mit ungültigem | nicht lesbar: ohne Broker Ausnahme ohne Fehlercode an den Schreiber und keine Instanz, über den Broker nicht lesbare Nachricht (`SPEC-440` Nr. 6 h)) | Unit | das Feld gilt als fehlend |
| T10 | Schritt `EMIT_EVENT`, dessen Ereignis eine Instanz beginnt; zugleich `EVENT_PROCESSING` für ein anderes Ereignis derselben Korrelation, auf das die erzeugende Instanz später wartet. Barriere wie in I8 (slice-735) | beide enden, keine Transaktion mit `40P01`; genau eine neue Instanz, das andere Ereignis einmal vorgemerkt, kein Versuch verbraucht (`SPEC-462` Nr. 6 d)) | E2E | eigene Instanz vor der Korrelation gesperrt |
| K1 | `REG-E2E-020`: aktiv A → B für `ticket`; ein zweites Paket mit B → A für `ticket` und ein drittes mit B → A ohne `typeId` | je `PROCESS_DEFINITION_INVALID` mit dem Fehlerpfad des `EMIT_EVENT` im aktivierten Paket, auditiert; der aktive Stand bleibt, danach entsteht keine Instanz (`SPEC-005` Nr. 5 d)) | Unit, E2E | Prüfung allein innerhalb des Pakets; `trigger` ohne `typeId` bildet keine Kante |
| K2 | wie K1, B → A für einen anderen Typ | aktiv | Unit, E2E | `typeId` bleibt unbeachtet |
| K3 | wie K1, der zweite Prozess für `ticket` beginnt auf `ObjectChanged.v2`, wartet auf B und erzeugt A | aktiv | Unit, E2E | `WAIT_FOR_EVENT` bildet eine Kante |
| K4 | Prozess, der sein Auslöseereignis erzeugt, unmittelbar und hinter einem `BRANCH` | schon die Übergabe weist ab | Unit, E2E für `BRANCH` | Kante auf sich selbst zählt nicht; Suche folgt allein dem ersten Weg |
| K5 | ein Paket, das den Kreis allein enthält | die Übergabe weist ab, kein Stand gespeichert | Unit, E2E | Prüfung erst bei der Aktivierung |
| K6 | zwei Pakete, die erst zusammen einen Kreis bilden, zugleich aktiviert | genau eines wird aktiv | E2E | Prüfung vor der Sperre des Mandanten |
| K7 | dasselbe Paar in zwei Mandanten verteilt | beide aktiv | Unit, E2E | Stände ohne Mandant gelesen |
| K8 | Kreis über drei Pakete: alle `ticket`; `ticket`, ohne, `ticket`; alle ohne; `ticket`, ohne, anderer Typ | die ersten drei abgewiesen, der vierte aktiv | Unit | Vergleich allein benachbarter Kanten; Kreis allein der Länge 2 gesucht; Suche allein je genanntem `typeId` |
| K9 | zwei Prozesse, die einander über `ObjectChanged.v2` ihrer Befehle auslösen | aktiv: Die Regel erfasst allein deklarierte Typen | Unit | jede Kante über ein Ereignis zählt |
| K10 | aktives Paket P1 mit A → B; Kandidat P2 mit B → A abgewiesen; danach ein neuer Stand von P1 ohne `EMIT_EVENT` B, dann P2 erneut | der neue Stand von P1 und danach P2 werden aktiv: Es zählt der Stand nach der Aktivierung | Unit | der abgelöste Stand desselben Pakets zählt mit |

**Satztabelle:**

| Satz | Zelle oder Ausnahme mit Grund |
|---|---|
| `SPEC-005` Nr. 5 b): `trigger` nennt Typen der Menge | T1, T2; Ereignisse nicht eingebundener Module: [slice-738](../in-progress/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md) |
| `SPEC-005` Nr. 5 d): Kante zu jeder Definition, deren `trigger` einen erzeugten deklarierten Typ nennt, gleich welcher Weg | K1, K4, K9 |
| ebenda: Kreis allein bei gleichen `typeId`; ohne `typeId` passt zu jeder | K1, K2, K8 |
| ebenda: über alle aktiven Pakete des Mandanten, auch eine Kante auf sich selbst | K1, K4, K7, K8 |
| ebenda: `WAIT_FOR_EVENT` bildet keine Kante | K3 |
| ebenda: Aktivierung in ihrer Transaktion, je Mandant serialisiert, am Stand nach ihr | K6, K10 |
| ebenda: Fehlerpfad, ohne Änderung, auditiert | K1 |
| ebenda: die Übergabe weist einen Kreis im Paket ab | K4, K5 |
| `SPEC-005` Nr. 6: Wirkbeginn gegen `occurredAt` der Zeile | T5 |
| `SPEC-462` Nr. 2 a): `typeId` filtert, `change` und `relationTypeId` nicht hier | T1, T2, T4 |
| `SPEC-462` Nr. 2 b): Typ des Objekts steht fest | T3 |
| `SPEC-462` Nr. 2 c): gelöschtes Objekt | T8 |
| `SPEC-462` Nr. 6 d), `SPEC-386` Nr. 6: Sperrfolge | T10 |
| `SPEC-465` Nr. 4, Spalte Objekt der Zeile deklarierter Typ | T4, T8 |
| `SPEC-440` Nr. 6 h): Ableitung aus Umschlag und Inhalt, nicht lesbare Zeile | T4, T9; mit Broker: T5 |
| `SPEC-402` Nr. 3: Urheber aus der Zeile | T7 |
| [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Negative (Kreis deklarierter Ereignisse)“ | K1, K2, K4 |
| `REG-E2E-020`, jeder Teilfall | K1 bis K7 in E2E |
| [ADR-0021](../../adr/0021-workflow-engine.md), Fitness Function, Zeile „Test der Anlage je Ereignistyp“ | T4 in `make test` für deklarierte Typen; übrige Typen: [slice-738](../in-progress/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md) |
| ebenda, übrige Zeilen (Architekturtests, `PRC-CT`, `PRC-E2E-001`, Konformität, `E2E-004`, `E2E-005`, Smoke) | Ausnahme: gelten Prozess-Adapter, Modulgrenze und Wiederanlauf; dieser Slice ändert sie nicht, der Architekturtest läuft in `make gates` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-25 freigegeben, sobald slice-296 in `done/` liegt.

**Einplanung** (`open` → `next`): Planreview bestanden
([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)).

**Start** (`next` → `in-progress`): [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt in `done/`; er erzeugt die Ereignisse und bringt die Menge der deklarierten Typen in die Komposition. Damit liegt
auch [slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) auf
`main`. Kein Slice
in `in-progress/` nennt in §3 `RulePackage.kt`, `ProcessKernel.kt` oder `RulePackageCatalog.kt`.

**Bindung nach außen:** in `done/`, bevor [wave-004-kern](../wave-004-kern.md) schließt und bevor
[slice-738](../in-progress/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md) startet.
[slice-737](../done/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md) läuft unabhängig davon.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Diff geht nicht in einem Review durch; die Naht liegt
  zwischen Kreis-Regel und Beginn, und die Kreis-Regel geht voraus. Ohne sie nimmt der Reader keinen deklarierten
  `trigger` an.
- `in-progress` → `open` (blockiert): T10 zeigt eine Verklemmung, die sich mit der Sperrfolge nach `SPEC-386` Nr. 6
  nicht auflösen lässt.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- **Prüfaufwand bei der Aktivierung bleibt weiter offen.** In `RulePackageCatalog.kt` verwendet `checkActivation`
  die bereits geladenen Stände des Mandanten auch für die Kreisprüfung. In `RuleChecker.kt` durchsucht
  `DeclaredEventCycles.closes` die erreichbaren Ereignisse je Sendeschritt des Kandidaten. Der zusätzliche
  Zeitbedarf unter der Sperre bei vielen aktiven Paketen ist ungemessen.
- **Rückkopplungen durch Datenänderungen bleiben weiter offen.** K9 belegt, dass zwei schreibende Definitionen
  zulässig sind. Ob deren Befehle einander fortlaufend auslösen, müssen Regelautoren gesondert prüfen.
  Die [Anleitung](../../../user/regelpakete.md) grenzt diese Fälle, Activities und externe Verbraucher ab.
- **Fehlender Beginn entfällt.** T4 und T6 zeigen den Start durch den Sendeschritt, T5 den Beginn am
  Brokereingang. §7 verlinkt die Belege der beiden offenen Risiken.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Was funktioniert hat.** `declaredTrigger` in `RulePackage.kt` liest den Namen und einen optionalen
Typfilter. Bei einer Meldung zur Identität beginnen die passende und die offene Definition am selben Objekt.
Die Definition für Organisationseinheiten bleibt aus. In `ProcessKernel.kt` reichen `start` und `receive`
die Deklaration an `EventTrigger` weiter. Bei der Rücknahme fehlen sowohl die Zeile als auch die
Folgeinstanzen. Nach der Wiederholung und erneuten Zustellung besteht je passender Definition eine Instanz.

`RuleChecker.checkTyped` prüft das einzelne Paket. `RulePackageCatalog.checkActivation` prüft es mit den
übrigen aktiven Paketen des Mandanten. Beim Kreis nennt `DeclaredEventCycles.check` den Sendeschritt des
Kandidaten. K1 bis K7 belegen in `REG-E2E-020` auch die Ablehnung im Audit, den erhaltenen aktiven Stand,
die gleichzeitige Aktivierung mit genau einem Erfolg und die unabhängigen Aktivierungen in zwei Mandanten.

**Was anders lief.** `PackageContentReader.kt` nutzt den Reader im Modell unverändert. Die Tests verwenden
`ProcessWorld` unverändert und erweitern die bestehenden Durchstiche für Ereignisse und Broker.
Bei K6 schützte die äußere Serialisierung die Lesung auch nach dem ersten Eingriff. Erst die gemeinsame
Lesung beider Seiten vor `approvals.ordered` ließ beide Aktivierungen gelingen. Bei T10 erkannte der
Durchstich die vorgezogene Instanzsperre am ersten Tabellenzugriff der sendenden Seite.

**Review und Verifikation.** Die [erste Verifikation](../../../reviews/2026-12-29-slice-736-verifikation.md)
fand nach dem [Review](../../../reviews/2026-12-29-slice-736-review.md) offene Zellen und mehrdeutige
Mutationsbelege. Die Nachschauen in [Runde 2](../../../reviews/2026-12-29-slice-736-review-r2.md)
und [Runde 3](../../../reviews/2026-12-29-slice-736-review-r3.md) führten zu getrennten Prüfungen.
[Runde 4](../../../reviews/2026-12-29-slice-736-review-r4.md) bestätigt die Korrekturen von F-3 und F-6,
[Runde 5](../../../reviews/2026-12-29-slice-736-review-r5.md) den Abschluss von F-1 bis F-8.
Die [Nachverifikation](../../../reviews/2026-12-29-slice-736-nachverifikation.md) belegt die Lieferpunkte
und die Gegenproben für T1 bis T10 und K1 bis K10. Das
[Merge-Review](../../../reviews/2026-12-29-slice-736-merge-review.md) bestätigt die Korrektur von F-9.
Die [Merge-Nachschau](../../../reviews/2026-12-29-slice-736-merge-nachschau.md) schließt F-10 am Sensorindex.

**Validierung.** Die [Validierung](../../../reviews/2026-12-29-slice-736-validierung.md) bestätigt den
Bedarf der Regelautoren. Die Anleitung trennt die Abweisung bei Übergabe wegen fehlender fester `typeId`
bei `EVALUATE_RULE` oder einem Zugriff auf `resource` vom späteren Lesefehler `EVALUATION_ERROR`
bei einem inzwischen gelöschten Objekt.

**Steering-Loop-Eintrag.** Bei mehreren Zusicherungen in einem Fall zählt als Gegenprobe die erste
fehlgeschlagene Zusicherung mit ihrem tatsächlich erreichten Zustand. Für K8 ließ der Vergleich benachbarter
Typen die Probe zuerst grün, weil die Schließkante den Typ der Quelle noch kannte. Erst als die Suche auch
diesen Typ verlor, scheiterte die erlaubte Dreierkette mit offenem Zwischenfilter. Die Zweierkette davor
blieb grün. Damit lässt sich der Fehler der Typweitergabe vom Fehler am direkten Vergleich trennen.

**Beobachtungs-Register und Risiken aus §6.** Die beiden offenen Risiken und die Befunde stehen unter
`BEO-ALL`. Die [Welle](../wave-004-kern.md) prüft die drei Paarungen und wägt T3 aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.

- [Prüfaufwand](../observations/BEO-ALL/aufwand-der-kreispruefung-bei-aktivierung-ungemessen/evidence/slice-736.md)
- [Datenänderungen](../observations/BEO-ALL/prozesskreise-ueber-datenaenderungen/evidence/slice-736.md)
- [Ungültiger Aufbau](../observations/BEO-ALL/pflichtfall-aufbau-nicht-herstellbar/evidence/slice-736.md)
- [Fehlende Zellen und verdeckte Fehler](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-736.md)
- [Aussagekraft der Gegenprobe](../observations/BEO-ALL/fall-rot-an-anderer-stelle/evidence/slice-736.md)
- [Zeilenlänge](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-736.md)
- [Sensorindex](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-736.md)
- [Länge der Sensorzellen](../observations/BEO-ALL/sensorzelle-nach-merge-zu-lang/evidence/slice-736.md)
- [Satzzeichen im KDoc](../observations/BEO-ALL/satzzeichen-im-kdoc/evidence/slice-736.md)
- [Dauer der Durchstiche](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-736.md)

**Folge-Slices.** [slice-738](../in-progress/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md)
trägt den Beginn durch weitere Framework-Ereignisse,
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) die Wiederholung
von `REG-E2E-020` in der verteilten Komposition.

**Laufbelege.** `make contract-test` meldete 602 bestandene Fälle. `make integration-test` führte die drei
Integrationseinheiten erfolgreich aus und übernahm zwei gültige Generatorstempel. Beim Zusammenführen mit
slice-739 überschritten zwei Sensorzellen die Längengrenze. Nach der Kürzung bestand `make gates` auf
`32694123c`.
Nach der Korrektur von F-10 bestand `make docs-check-host` auf `a99fc809c`. Der Merge `0b8b94f4d` mit
`263fa5dc8` übernahm ausschließlich Dokumentation für slice-168 und slice-563. Dort bestätigte
`make spec-abdeckung` mit Exit 0 die unveränderte [Matrix](../../../developer/spec-abdeckung.md)
aus `1eaf0ed6c` mit 4588 Fällen mit Kennung, 589 Festlegungen ohne Nachweis und 0 Befunden.
Auf `0b8b94f4d` endete auch `make gates` mit Exit 0. `make port-signaturen-check` bestätigte unveränderte
Ports und `make process-proof-check` meldete auf JDK 21 und 25 je 3955 Formen ohne Befund.
`make stempel-check` bestätigte alle Integrations- und Generatorstempel.

### E2E-Läufe der Closure

Die Läufe folgten aufeinander. Seit `a99fc809c` änderten sich ausschließlich Markdown-Dateien unter
`docs/`. Damit gilt die Ausnahme in `SPEC-542` Anm. 10 Nr. 6 b) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1.

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | `a99fc809c` | 0 | 402 | rund 15 s | 1384 s |
| `make keycloak-e2e-embedded` | `a99fc809c` | 0 | 15 | 0,098 s | 152 s |

Die erste Startprüfung um 09:50:25 MEZ wies die Zuordnung des parallel laufenden Scopes ab.
Die erneute Anfrage um 09:50:40 benötigte 0,046 s bis zum Start. Die erste Anfrage für Keycloak folgte
um 10:13:47 nach Abschluss von Embedded. Die Laufzeit beider Targets zusammen betrug 1536 s.

Auf dem Rechner mit 20 logischen CPUs und 31 GiB RAM blieben nach Reserve von zwei Kernen und 2 GiB
rund 29 GiB für gemeinsame RAM-Reservierungen. Je Scope galten 300 % CPU, 3 GiB RAM, kein Swap und
3600 s Zeitlimit. PostgreSQL erhielt 200 % und 1 GiB, jedes Archiv 100 % und 512 MiB.
Embedded reservierte mit vier Archivplätzen 6 GiB. Der zweite Lauf reservierte mit zwei Archivplätzen
und Keycloak (200 % und 1,5 GiB) insgesamt 6,5 GiB. Die CPU-Limits galten einzeln gemäß
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Mit Embedded überschnitten sich zeitweise der Vorablauf `make e2e-embedded` von slice-745,
`make integration-test spec-abdeckung stempel-check gates` von slice-446 und
`make test` von slice-168. Beim Anlegen der Mutationskopie von slice-168 lief die Werkzeugprüfung.
Arbeitsbäume, Gradle-Verzeichnisse, Berichte, Compose-Projekte, Ports, Netze und Volumes waren getrennt
([Paarversuch](../../adr/belege/0239/README.md) zu
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md)).
Während des Keycloak-Laufs lief kein weiteres Testtarget.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-model`, `blf-rules`, `blf-catalog`, `blf-process` und Fälle der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
