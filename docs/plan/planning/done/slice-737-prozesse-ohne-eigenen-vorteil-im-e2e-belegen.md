# Slice slice-737: Prozesse ohne eigenen Vorteil im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) (Fitness Function, Zeile „Autorisierungs-E2E“)

**Berührte Spec-Stellen:** `SPEC-399` (`POL-E2E-033`) · `SPEC-386` Nr. 1 bis 4 und Nr. 9 b) · `SPEC-388` · `SPEC-382`
Nr. 7 · `SPEC-402` Nr. 3 und Nr. 7 · `SPEC-462` Nr. 6 — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-737)

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** `POL-E2E-033` läuft mit PostgreSQL: Wer eine Verarbeitung auslöst, erhält durch sie keine Rechte, gleich über
welchen Weg; für eine andere Person wirkt dieselbe Verarbeitung.

**Herkunft:** Das Szenario stand allein im Plan von
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md). Das Plan-Review dort hat es abgetrennt:
Fünf der Teilfälle brauchen kein `EMIT_EVENT`, und der Teilfall zu `APPLY_COMMAND` traf den Wortlaut nicht (P7 hier in
neuer Fassung). Die Kennungen P1 bis P7 sind die von dort.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- P3, der Teilfall über `EMIT_EVENT` — [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md),
  weil er die Urheber des erzeugten Ereignisses belegt.
- Den Lauf in der verteilten Komposition —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md)
  wiederholt das Szenario dort.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Auslösewege:** Die Teilfälle über Ereignis, Neuberechnung, `WAIT_FOR_EVENT` und den Befehl eines ersten
      Prozesses laufen je für die begünstigte und für eine andere Person (P1, P2, P4, P7).
- [x] **Command:** Der eigene Command, der erst über das berechnete Attribut zu Gunsten wirkt, ist abgewiesen; der für
      eine andere wirkt (P5).
- [x] **Ausfall:** Bei nicht auswertbarem Modell wiederholt der Prozess ohne gezählten Versuch (P6).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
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
- [x] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `ProzessEreignisVorteilDurchstichTest.kt` aus slice-296 | update | P1, P2, P4 bis P7 neben P3; der Name der Klasse nennt bisher allein das Ereignis |
| ebenda `MutationRightsFixture.kt` (`prepareEmittedLink` aus slice-296 als Muster), `MutationRightsModel.kt` | update | Regelpaket mit berechnetem Attribut und Prozess, zwei Personen, Modell ohne Erlaubnis und nicht auswertbares Modell |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Target-Zeile, Matrix, Stempel aus den Läufen |

**Größe:** kein Hauptcode, eine Testklasse und ihr Aufbau.

**Aufbau vor dem Bau:** P1, P2, P4, P6 und P7 verwenden dieselbe Berechtigung aus der Relation und dieselbe
Zielidentität. Der Prozess schreibt beide Kennungen als Literale. Ein weiterer Befehl hinter der Beziehung zeigt,
ob der Prozess bei Abweisung endet. P4 korreliert zwei Objektänderungen, P7 prüft den geänderten Stand des
Zwischenobjekts. P2 vergleicht den Stand vor und nach dem Rückschreiben des Prüftyps über eine Beziehung zur Eingabe.
In P2 entstehen die Prüfobjekte nach der Aktivierung. Die Berechnung reagiert auf die Änderung der
Eingabe. In P5 trägt nur die zweite Identität die Rolle mit dem Löschrecht. Beide Personen ändern dasselbe Objekt.
P5 verwendet die Regel für das Löschrecht an der Identität, die deren berechneten Anzeigenamen liest. P6 führt den
Befehl mit einer kalten Komposition bei beschädigtem Berechtigungsmodell aus und stellt den Inhalt vor der Wiederholung
wieder her. Für die Gruppe P1 bis P7 genügen die bestehenden Rechte- und Archivfixtures ohne Änderung am Hauptcode.

**Bestand:** `MutationRightsBackgroundPostgresTest` belegt eine Beziehung aus einem Prozess nach zwei Schritten für die
auslösende und eine andere Person. Er nennt weder das Szenario noch die Wege dieser Tabelle; sein Aufbau dient als
Vorlage.

**Zustandsraum:** auslösende Person (begünstigt, andere) × Weg (Ereignis, Neuberechnung, `WAIT_FOR_EVENT`, Ereignis
eines Befehls, Command) × Modell (ohne Erlaubnis für die Beziehung, nicht auswertbar, wieder auswertbar). Die Person
steht in jeder Zelle mit beiden Ständen; das nicht auswertbare Modell ist vom Weg unabhängig und läuft an P1.

Gemeinsamer Aufbau: freigegebenes Regelpaket mit einem berechneten Attribut und einem Prozess, der eine Beziehung
anlegt; das Modell enthält keine Erlaubnis dafür. „Wie P1“ meint beide Ausgänge. „E2E“ läuft in `make e2e-embedded`.
Die Zellen sind im Planreview gelesen ([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md));
gefahren ist noch keine.

In P2, P4 und P7 liest der Prozess, der die Beziehung anlegt, keinen Wert, den die jeweilige Person geschrieben oder
bewirkt hat, weder in `EVALUATE_RULE` noch in einem Befehlsfeld; sonst bringt schon der gelesene Stand ihre Urheber
mit (`SPEC-402` Nr. 7 e)). Ihn löst allein das Ereignis des genannten Wegs aus: In P2 liegt die Eingabe des
berechneten Attributs an einem Objekt eines anderen Typs, in P7 ändert der erste Prozess ein Objekt eines anderen Typs
als das seines Auslösers.

| Zelle | Teilfall | Erwartung (Stelle) | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | Die andere bzw. die begünstigte Person löst den Prozess über ein Ereignis aus | für die andere besteht die Beziehung; für die begünstigte keine Änderung, Audit `REJECTED`, Instanz ohne Wiederholung `FAILED`, spätere Schritte laufen nicht (`SPEC-386` Nr. 9 b)) | E2E | Prüfung auf eigene Vorteile entfällt |
| P2 | dasselbe, ausgelöst über die Neuberechnung des Attributs | wie P1 | E2E | Ereignis der Neuberechnung ohne Urheber des Auftrags |
| P4 | eine unbeteiligte Person löst aus, die jeweilige Person allein das zweite Ereignis, auf das `WAIT_FOR_EVENT` wartet | wie P1 | E2E | verbrauchtes Ereignis bringt keine Urheber mit |
| P5 | Command der begünstigten Person, der über das berechnete Attribut zu ihren Gunsten wirkt; derselbe für eine andere | der erste mit `OWN_ADVANTAGE_REJECTED` abgewiesen und auditiert, Zustand unverändert; der andere wirkt | E2E | Vorschau ohne berechnetes Attribut |
| P6 | Modell nicht auswertbar, je Person; danach wieder auswertbar | keine Änderung, der Schritt wird ohne gezählten Versuch wiederholt; danach Ausgang wie P1 (`SPEC-382` Nr. 7) | E2E | Ausfall zählt als Versuch |
| P7 | Ein erster Prozess ändert auf ein Ereignis der jeweiligen Person mit `APPLY_COMMAND` ein Objekt; dessen Ereignis löst den zweiten Prozess aus, der die Beziehung anlegt | wie P1; die Änderung des ersten Prozesses bleibt | E2E | Ereignis des Befehls ohne die Urheber der ersten Instanz |

**Satztabelle:**

| Satz | Zelle oder Ausnahme mit Grund |
|---|---|
| `POL-E2E-033`: Auslösung über Ereignis, Neuberechnung, `WAIT_FOR_EVENT`, `APPLY_COMMAND` | P1, P2, P4, P7 |
| ebenda: über `EMIT_EVENT` | Ausnahme: P3 in [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) |
| ebenda: Command der begünstigten Person über das berechnete Attribut | P5 |
| ebenda: für die andere ausgeführt; abgewiesen, auditiert, Instanz `FAILED` | P1 |
| ebenda: nicht auswertbares Modell, Wiederholung ohne Versuch | P6 |
| `SPEC-386` Nr. 9 b): spätere Schritte laufen nicht | P1 |
| `SPEC-402` Nr. 3 und Nr. 7: Urheber aus Ereignis, Auftrag und verbrauchtem Ereignis | P2, P4, P7 |
| [ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md), Fitness Function, Zeile „Autorisierungs-E2E“, `POL-E2E-033` | P1, P2, P4 bis P7 in `make e2e-embedded`; das Soll-Target der ADR ist nicht gebaut. Übrige Kennungen der Zeile: Ausnahme, andere Szenarien |
| ebenda, übrige Zeilen (`CAUSES_MISSING` und `PERS-CT`, `ARCH-NEG-19`, `REG-E2E-015`, `E2E-027`, Security-Negativtests) | Ausnahme: Dieser Slice ändert keinen Hauptcode; die gebauten Fälle laufen in ihren Targets weiter |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-25 freigegeben, sobald slice-296 in `done/` liegt.

**Einplanung** (`open` → `next`): Planreview bestanden
([Bericht](../../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)).

**Start** (`next` → `in-progress`):
[slice-735](../done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) liegt in
`done/`, weil P4 auf
ein Ereignis nach dem Commit wartet. [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md)
liegt in `done/`: Er legt die Testklasse mit P3 an, und die Closure dieses Slice belegt das Szenario als Ganzes. Kein
Slice in `in-progress/` nennt in §3 `MutationRightsFixture.kt`.

**Bindung nach außen:** in `done/`, bevor [wave-004-kern](../wave-004-kern.md) schließt. Zu
[slice-736](../done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md) und
[slice-738](../in-progress/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md) besteht keine Reihenfolge; an
`harness/README.md` und der Matrix gleicht ab, wer als Zweiter nach `main` geht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): P5 oder P6 verlangt einen eigenen Aufbau, den die übrigen
  Teilfälle nicht teilen.
- `in-progress` → `open` (blockiert): Ein Teilfall ist am heutigen Hauptcode rot; der Slice an der verursachenden Stelle
  geht voraus.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- **Entfallen.** Alle acht Fälle der Testklasse bestanden auf dem Hauptcode. P1 bis P7 decken auch die
  Gegenproben mit der anderen Person ab.
- **Eingetreten.** Die Testklasse mit P3 aus slice-296 und den sechs neuen Teilfällen beanspruchte laut JUnit
  31,089 Sekunden. Die Wellen-Closure von [wave-004-kern](../wave-004-kern.md) prüft T3 anhand der Laufzeiten in §7.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Lieferung.** P1, P2, P4 und P7 prüfen die Urheber über Ereignis, Neuberechnung, verbrauchtes Ereignis und
Prozessbefehl. P5 belegt die Abweisung schon beim eigenen Befehl über ein berechnetes Attribut. P6 belegt die
Zurückstellung ohne gezählten Versuch. Zusammen mit P3 aus
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) lief damit `POL-E2E-033` vollständig in
Embedded. Die verteilte Wiederholung trägt
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

[Code-Review](../../../reviews/2026-12-28-slice-737-code-review.md),
[Verifikation](../../../reviews/2026-12-28-slice-737-verifikation.md) und
[Validierung](../../../reviews/2026-12-28-slice-737-validierung.md) belegen Fälle, Gegenproben und Bedarf.
`make stempel-check` meldete auf `0f8a94b64` gültige Stempel. Auf `main` bestand `make gates` auf `3dd0770b2`
mit Exit 0. Zwischen beiden Ständen änderte sich nur die Planungsdokumentation von slice-644.

**Abschlussläufe.** Von 20 logischen CPUs und 31 GiB RAM blieben zwei CPUs und 2 GiB reserviert.
Je Target galten 300 % CPU, 3 GiB RAM, kein Swap und 3600 Sekunden, für PostgreSQL 200 % und 1 GiB,
für vier Archivplätze je 100 % und 512 MiB. Nach [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md)
lief Embedded parallel zu Embedded von slice-635 auf `6bd1b5de2` mit getrennten Arbeitsbäumen, Gradle-Verzeichnissen
und Compose-Projekten. Beide Profile zusammen beanspruchten 18 CPUs und 12 GiB.
Keycloak lief als einziger Durchstich mit zusätzlich 200 % und 1,5 GiB für Keycloak, neben den Gates von slice-646.

| Ziel | Commit | Exit | Laufzeit |
|---|---|---:|---|
| `make e2e-embedded` | `0f8a94b64` | 0 | 21:44:48 bis 22:06:38, 1311 s |
| `make keycloak-e2e-embedded` | `0f8a94b64` | 0 | 22:08:08 bis 22:11:02, 174 s |

**Beobachtung.** `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger` hat einen
[Beleg](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-737.md).
Die Wellen-Closure prüft T3 und die drei Paarungen.

**Steering-Loop.** Neuer Sensor in `ProzessEreignisVorteilDurchstichTest`. P7 prüft nach dem zweiten Prozess
erneut Version und Abteilung des Zwischenobjekts. Damit belegt der Fall, dass die erste Änderung bestehen bleibt,
wenn der zweite Prozess den eigenen Vorteil abweist.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert allein
Fälle der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
