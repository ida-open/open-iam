# ADR-0102: Teststufen: Unit, Integration, E2E

**Status:** Accepted

**Datum:** 2026-12-11

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md), je allein in den Stellen, die §Umfang der Ablösung nennt: bei
der 0070 die geschlossene Menge der Prüfeinheiten und „nie gestempelt“ für die Integrationseinheiten; bei der 0071
„nie gestempelt“ für dieselben und der Pflichtlauf an der Closure (Nr. 3 Satz 1, a) und b)) — für einen Slice, der
allein umgestellte Adapter und den Core berührt, ab der Umstellung des Adapters, sonst ab der vollständigen
Umstellung (§Übergang); bei der 0101 Nr. 5 und der Bezug auf die Durchstiche in Nr. 4, Nr. 7 und Nr. 8 mit denselben
Zeitpunkten. Alles Übrige der drei gilt fort, darunter Nr. 5 der 0071 (Release-Gate) und Nr. 1 der 0101
(Abdeckungsziel allein an `make test`).

**Bezug:**
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e),
[`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e),
[`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
[ADR-0057](0057-laufzeitversionen-je-baustein.md), [ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md),
[ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md),
[ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) — unberührt;
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) — teilweise abgelöst, siehe `Supersedes`

**Schärft:** [`SPEC-024`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-513`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-540`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge),
[`SPEC-054`](../../../spec/specification.md#spec-054--gate-stufen-und-exit-codes),
[`SPEC-088`](../../../spec/specification.md#spec-088--ci-stufen-make-targets-und-exit-codes) und ein neuer Eintrag in
§7 der Spezifikation mit eigener `SPEC`-Kennung (Teststufen). Diese ADR ändert keine Spec-Datei; die Schärfungen stehen
als Folgepflicht in §Folgen für die Spezifikation und landen mit dem ersten Slice nach §Übergang.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Heute gibt es zwei Arten von Tests. `make test` fährt die Test-Tasks ohne Testumgebung gegen Fakes, gestempelt je
Gradle-Projekt und JDK ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 a)). Alles mit Testumgebung
liegt im Quellsatz `durchstich` der Referenzanwendung: 440 Testmethoden in 89 Dateien (gezählt `@Test`, Stand
`49f08193a`). `make durchstich` fährt sie über die ganze Komposition gegen PostgreSQL, `make durchstich-keycloak` die
Connector-Fälle ebenfalls über die ganze Komposition mit PostgreSQL und Keycloak, `make durchstich-ganzer-weg` einen
Fall über den ganzen Weg. Im Quellsatz gemischt sind drei Dinge: Logik des Core, Verhalten eines Adapters gegenüber
seinem System und Verdrahtung. Je Testklasse laufen ein eigener Schema-Generator (`docker run`) und ein eigenes
PostgreSQL für das Archiv (Compose).

[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt die drei Targets an jeder
Slice-Closure, deren Diff etwas außerhalb der Doku ändert — auch bei einem reinen Core- oder Test-Slice; nach
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 5 auch, wenn sich allein `src/test/` eines Moduls ändert.
Sie sind nie gestempelt ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 3,
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1). Ein Durchgang dauert nach Angabe des
Operators rund 15 Minuten; [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) setzt bei 20 Minuten einen Trigger.
Ein Fehler im Durchstich nennt nicht, ob Logik, Adapter oder Verdrahtung bricht.

Vorgabe des Operators (2026-12-11): Integrationstests des Frameworks und E2E-Tests werden getrennt. Damit ist der
Trigger der [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) zur Ablösung von Nr. 3 der
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ausgelöst; ihre Wahl T1 (Testquellen bleiben
Auslöser) wird hier neu gewogen.

Was das Lastenheft verlangt:

- **Vertragsfälle je Adapter:** Jeder Adapter und Connector eines Release erfüllt seine Port-Contracts; ein fehlender,
  nicht ausgeführter oder fehlgeschlagener Contract-Test blockiert die Veröffentlichung
  ([`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)). Das Lastenheft sagt
  nicht, dass ein Contract-Test eine Komposition braucht.
- **E2E je Komposition und in jedem Release:**
  [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) verlangt die Matrix
  LH-FA → Szenario je Komposition, für jeden Baustein eines Release „seine Testumgebung und seine E2E“, und jeder
  fehlende Lauf blockiert die Freigabe;
  [`LH-FA-22`](../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) und
  [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) dasselbe für ihre Funktionen.
- **„Integrations-E2E … für jede Komposition“:**
  [`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
  [`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e),
  [`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e) und die
  gleichlautenden Anforderungen der übrigen Ziele verlangen die Fälle des Connectors je Komposition, in jedem Release.
  Ein Lauf ohne Komposition erfüllt das nicht; der Name „Integrations-E2E“ kollidiert mit der Stufe „Integration“.
- **Schema gegen reale Datenbank:**
  [`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) verlangt die Schemadatei gegen
  eine reale Testdatenbank und die Gleichheit von Snapshot und Schemadatei je Komposition, in jedem Release.
- **Prozesswirkungen:** [`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen)
  verlangt E2E-Assertions über Zustand, Audit, Outbox und externe Effekte; Konkurrenz- und Crash-Fixtures nennt sie in
  der Messmethode, ohne Stufe.

Daraus: Alles, was das Lastenheft „je Komposition“ und „in jedem Release“ verlangt, bleibt E2E an der Freigabe. Die
Integrationsstufe ersetzt keinen dieser Läufe; sie zieht die Prüfung eines Adapters vor, an den Ort, an dem ein
Fehler den Adapter nennt, und macht sie stempelbar, weil ihr Eingang klein ist. Wo der Wortlaut des Lastenhefts eine
Stufe verlangt, die fachlich nicht trägt, steht das in §Folgen für das Lastenheft; diese ADR ändert es nicht.

Annahmen wie in [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md): Linux x86_64, gepinnte Werkzeuge und Images
([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)), ein schreibender Mensch plus Agenten, kein CI-Runner.
Gebaut wird heute allein die Basiskomposition; „je Komposition“ heißt hier: jede Komposition, die die
Referenzanwendung bildet.

## Entscheidung

Wir wählen **drei Teststufen mit geschlossener Zuordnung — Unit in `make test`, Integration je Adapter gegen sein
echtes System ohne Komposition und gestempelt, E2E über die Referenzanwendung ohne Stempel — mit Pflichtläufen je
Stufe nach Auslöser** (Option E).

1. **Stufen, geschlossen.** Jeder Test gehört genau einer Stufe an; sie folgt daraus, was er bindet, nicht aus seinem
   Namen oder Ort.
   - a) **Unit:** Logik eines Moduls gegen Fakes, im Test-Task nach
     [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 a), ohne Testumgebung (kein Docker, kein Netz,
     kein laufender Dienst). Ein Fake eines Ports, für den das Testkit Vertragsfälle führt, besteht sie in
     `make test` ([ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md),
     [ADR-0094](0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md)); das bindet den Fake an das
     Verhalten des Ports.
   - b) **Integration:** genau ein Adapter oder Connector gegen genau sein echtes System — der Persistenzadapter
     gegen PostgreSQL, das Archiv gegen PostgreSQL, der Keycloak-Connector gegen Keycloak, jeder weitere gegen die
     Testumgebung seines Ziels. Sie fährt dieselben Vertragsfälle des Testkits, die der Fake besteht, dazu die Fälle,
     die nur das System hat (Sperren, Konkurrenz, Abbruch, Schema, Fehlerantworten). Sie lädt keine Komposition:
     Ihr Klassenpfad hat das Adapter-Projekt, seine Gradle-Hülle, das Testkit und Testbibliotheken, nie
     `:referenzanwendung`, kein zweites Adapter- oder Connector-Projekt. Der Core — die Projekte unter `blf/core/`
     und `iam/application/` — gehört weder in den Klassenpfad noch in den Eingang des Stempels. Sie liegt im
     Projekt des Adapters in einem eigenen Quellsatz und hat je Adapter ein eigenes Target, dazu eines, das alle
     fährt (Aggregat). Sie läuft auf einer JDK, dem Übersetzungsziel des Adapters; die Spreizung über die JDKs nach
     [ADR-0057](0057-laufzeitversionen-je-baustein.md) trägt `make test`.
   - c) **E2E:** die Referenzanwendung über den ganzen Weg, je Komposition, mit Szenarien nach der Matrix von
     [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) (je LH-FA mindestens
     eines oder die Begründung der Ausnahme). Die Integrations-E2E der Ziele
     ([`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) und gleichlautende)
     sind Szenarien dieser Stufe. Ihre Targets sind die der Spezifikation (`make e2e-embedded` und Folgende); die
     Durchstich-Targets gehen in ihnen auf.
2. **Stempel der Integration.** Eine Integrationseinheit (ein Adapter, sein System, eine JDK) bekommt einen Stempel
   nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 5 und Nr. 7 unter `stempel/`. Das ist eine
   Lockerung nach `AGENTS.md` §3.6, und diese ADR ist die dort verlangte. **Eingänge:**
   - a) der Rahmen nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a);
   - b) das ganze Verzeichnis jedes Projekts der Hülle des Integrations-Quellsatzes ohne Build-Ausgaben, aus dem
     aufgelösten Klassenpfad wie dort; ein Core-Projekt liegt nach Nr. 1 b) nie darin, und darin liegen auch die
     Fixtures des Quellsatzes, die DDL nach Nr. 8 eingeschlossen;
   - c) die Compose-Datei der Einheit, jede Datei, auf die sie zeigt, und der Digest jedes Images, wie der Lauf ihn
     erhält;
   - d) Aufruf- und Laufskript der Einheit;
   - e) die Hash-Funktion samt Eingangsliste ([ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 c)).

   Die Referenzanwendung, der Core und der Schema-Generator sind kein Eingang. „Nicht stempelbar“ gilt wie dort. Den
   Stempel schreibt allein der Lauf der Einheit nach beobachtetem `PASS` (`AGENTS.md` §3.8).
3. **Stichprobe der Integration.** Jeder Lauf des Aggregats fährt die Einheiten mit ungültigem Stempel und zusätzlich
   eine mit gültigem, als gäbe es ihn nicht; die Auswahl folgt dem Hash des Arbeitsbaums wie
   [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 8. Ist sie nicht `PASS`, löscht der Lauf ihren
   Stempel und endet mit Exit 1. `make gates` nimmt Integrationseinheiten nicht in seine Stichprobe: Sie brauchen
   Docker ([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1 gilt).
4. **Pflichtläufe.**
   - a) **Slice-Closure, Integration:** Am Stand der Verifikation ist jeder Integrationsstempel gültig. Ist einer
     ungültig, fährt der Implementer das Aggregat und committet die Stempel, die es schreibt. Beleg sind die gültigen
     Stempel selbst, ohne Docker nachrechenbar; `make stempel-check` nennt jede Integrationseinheit mit ungültigem
     Stempel, ohne deshalb rot zu sein (Zwischenstände dürfen sie haben).
   - b) **Slice-Closure, E2E:** nur, wenn der Diff eine Datei der Komposition oder der E2E-Quellen ändert
     (im Übergang mit der Einschränkung nach §Übergang):
     `referenzanwendung/` (Komposition, E2E-Quellsatz, Compose-Dateien), die Skripte der E2E-Targets unter
     `tools/repo/` oder den Rahmen nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 a). Die
     geschlossene Liste führt die Spezifikation. Dann laufen alle E2E-Targets auf dem Stand der Verifikation, nie
     gestempelt, Beleg Exit 0 mit Commit.
   - c) **Welle-Closure:** alle E2E-Targets auf einem frischen Klon des Closure-Stands wie
     [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b), dazu das Aggregat (Stempel und
     Stichprobe).
   - d) **Release:** unverändert [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 5 — das
     Release-Gate fährt Contract-Tests und E2E selbst, nie übernommen. Für die Integrationseinheiten heißt das: Sie
     fahren im Release ohne Stempel, weil
     [`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) den nicht
     ausgeführten Contract-Test ausschließt.
5. **`make gates` unverändert:** ohne Docker und ohne Netz. Das Übersetzen aller Quellsätze, auch der Integrations-
   und E2E-Quellsätze, läuft in jedem Lauf wie
   [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 2.
6. **Abdeckung:** Das Ziel misst weiter allein `make test`
   ([ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 bis 3). Eine JDBC-Klasse, die nach Nr. 7 und Nr. 8
   dort ausgenommen ist, trägt ab der Umstellung ihres Adapters dessen Integrationseinheit, nicht der Durchstich. Der
   Messlauf nach Nr. 4 dort bleibt Diagnose; sein Gegenstand sind die Integrationseinheiten der umgestellten Adapter,
   dazu bis zur vollständigen Umstellung die Durchstich-Targets, danach die E2E-Targets.
7. **Kein Zuwachs im Durchstich:** Ab Annahme kommt ein neuer Test in seine Stufe nach Nr. 1. In den Quellsatz
   `durchstich` kommt nur noch, was E2E nach Nr. 1 c) ist, bis eine eigene Integrationseinheit für seinen Adapter
   besteht; bis dahin ist ein Adapterfall dort zulässig und in der Inventur als „Integration“ markiert.
8. **DDL der Integration als Fixture.** Eine Integrationseinheit, die ein vom Schema-Generator erzeugtes DDL
   installiert, liest es als eingecheckte Datei ihres Quellsatzes; sie ruft den Generator nicht. Dass das DDL zur
   Ableitung passt, prüfen zwei Läufe außerhalb der Integration:
   - a) **Ableitung, in `make test`:** Ein Unit-Test im Projekt des Adapters leitet aus den Testtypen der Einheit,
     dort als Snapshot gegeben, mit dem Adapter das neutrale Schema ab und vergleicht es byte-gleich mit dem
     eingecheckten neutralen Schema neben dem DDL. Die Ableitung liegt im Adapter und braucht nur `blf-model`, also
     keinen Core und kein Docker; sie läuft in jedem `make gates`.
   - b) **Generator, eigene Einheit:** Ein Lauf außerhalb von `make gates` erzeugt mit dem gepinnten Image des
     Generators, ohne Netz, aus dem eingecheckten neutralen Schema das DDL und vergleicht es byte-gleich mit dem
     eingecheckten; abweichend ist Exit 1. Er ist eine gestempelte Einheit wie Nr. 2 mit den Eingängen neutrales
     Schema, DDL, Digest des Images, Aufruf- und Laufskript und Hash-Funktion, hat die Pflicht nach Nr. 4 a), fährt im
     Aggregat vor den Einheiten, die das DDL lesen, und im Release ohne Stempel
     ([`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung)).

   Grund für diesen Ort: In `make gates` ginge b) nicht, weil der Generator ein Image ist und Docker braucht
   ([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1); in der Integrationseinheit selbst
   machte das Image ihren Stempel abhängig vom Generator und jeder Lauf zahlte ihn. Getrennt bleibt die Integration
   frei von Core und Generator, a) hält die Ableitung in jedem Lauf, und b) fährt nur, wenn sich Schema, DDL oder Pin
   des Generators ändern. Ein Schreibtarget außerhalb von `make gates` erzeugt beide Dateien neu.

## Übergang

Umgestellt wird **je Adapter**. Ein Adapter ist **umgestellt**, sobald er einen Integrations-Quellsatz mit gültigem
Stempel hat und die Menge seiner Vertragsfälle dort gleich der des Fake-Laufs ist (Fitness Function); die
Spezifikation führt die umgestellten Adapter als Liste, und der Slice, der die Bedingungen herstellt, trägt seinen
Adapter ein. Die **vollständige Umstellung** ist die Closure des Slice, nach dem der Quellsatz `durchstich` allein
Fälle der Stufe E2E enthält und die E2E-Targets der Spezifikation bestehen.

- **Slice, dessen Diff allein in umgestellten Adapter-Projekten und im Core liegt** (Nr. 1 b)): Pflicht nach Nr. 4 a)
  und b), sobald mindestens ein Adapter umgestellt ist; ein Diff allein im Core genügt dafür. Er fährt die
  Durchstiche nicht; ein Diff dieser Art berührt keine Datei nach Nr. 4 b), also auch keine E2E.
- **Jeder andere Slice mit Code:** [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
  und [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 5 wörtlich, bis zur vollständigen Umstellung; dazu
  Nr. 4 a) für die Integrationseinheiten, die es schon gibt.
- **Welle-Closure:** bis zur vollständigen Umstellung
  [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b) wörtlich, dazu das Aggregat; danach
  Nr. 4 c).

Nr. 1, 2, 3, 5, 7 und 8 dieser ADR gelten ab Annahme. Ein Slice, der nur den Core berührt, fährt also schon nach dem
ersten umgestellten Adapter keine Durchstiche mehr, auch solange Core-Logik noch allein dort geprüft ist; das
Negativ steht in §Konsequenzen.

Vorgeschlagene Folge; die Nummern vergibt der Planner, die Schnitte darf er teilen:

1. **Spezifikation:** die Schärfungen aus §Folgen für die Spezifikation, mit leerer Liste der umgestellten Adapter.
   Ohne sie wird nichts gestempelt.
2. **Inventur:** jede Testklasse des Quellsatzes `durchstich` bekommt ihre Stufe nach Nr. 1 mit einem Satz Grund, dazu
   die Liste der Fixtures, die ein Fall außerhalb seiner Stufe liest (etwa Dateien unter `src/test/` eines Moduls).
   Ergebnis im Slice-Plan, nicht in der Spezifikation.
3. **Rahmen der Integration, Umstellung des Archivs:** Quellsatz-Konvention in `build-logic`, Einheitenart in Stempel
   und `make stempel-check`, Aggregat, Vergleich der Vertragsfälle, die Fitness Functions unten, ein PostgreSQL je
   Einheit und Lauf; `blf-archive-postgresql` als erster Adapter, Eintrag in die Liste. Mit ihm die Träger der
   Closure-Pflicht (`.claude/commands/implement-slice.md`, `.claude/agents/verifier.md`) für die Regel je Adapter.
4. **Logik nach `make test`:** Fälle, die die Inventur als Unit führt, laufen gegen Fakes; je Modul schneidbar,
   parallel zu 5 und 6. Vorrang hat Logik des Core, die heute allein der Durchstich prüft.
5. **Umstellung des PostgreSQL-Persistenzadapters:** Vertragsfälle und Systemfälle in die Integration, DDL als Fixture
   mit Ableitung und Generator-Einheit nach Nr. 8, Eintrag in die Liste.
6. **Umstellung des Keycloak-Connectors:** Vertragsfälle und Systemfälle gegen Keycloak allein, Eintrag in die Liste.
7. **E2E-Matrix und vollständige Umstellung:** Rest des Quellsatzes als E2E-Szenarien hinter den Targets der
   Spezifikation, Matrix nach [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)
   im Bericht; `.claude/commands/close-welle.md`, die Träger aus 3 und die Zeilen in `harness/README.md` §Sensors auf
   die E2E-Targets. Seine Closure ist die vollständige Umstellung.

Der Change Request zum Lastenheft (§Folgen für das Lastenheft) ist keine Voraussetzung der Folge; er entscheidet nur,
ob die Pflichtfälle der Ziele im Release weiter vollständig je Komposition laufen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts tun: [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) wie heute | Kein Aufwand; jeder Code-Slice fährt den ganzen Weg | Rund 15 Minuten an jeder Code-Closure, auch für reine Core- und Test-Slices, wachsend mit jedem Adapter; ein roter Lauf nennt nicht, ob Logik, Adapter oder Verdrahtung bricht; Core-Logik bleibt ohne Unit-Fall, weil der Durchstich sie schon ausführt |
| B — Nur Durchstich-Stempel: den Quellsatz `durchstich` als Einheit stempeln, Eingang die Hülle der Referenzanwendung samt Compose-Digests | Keine Verlagerung, ein Mechanismus, den es schon gibt | Die Hülle der Referenzanwendung erreicht fast jedes Projekt, fast jeder Code-Diff macht den Stempel ungültig — kaum Ersparnis ([ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Option E); E2E bleibt am Release ohnehin ungestempelt; die Vermischung bleibt |
| C — Nur Pfadregel: Durchstiche an der Slice-Closure allein, wenn der Diff Adapter oder Referenzanwendung ändert | Sofort wirksam, nichts zu bauen | Der Durchstich prüft heute auch Core-Logik: Gerade der Core-Slice, dessen Bruch er fände, fährt ihn nicht; die Liste rät, was der Durchstich liest (dieselbe Schwäche wie T2 und T3 der [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md)) |
| D — Drei Stufen, Integration ohne Stempel, ausgelöst über eine Pfadliste je Adapter | Kein Stempel für Läufe mit Docker | Die Pfadliste je Adapter ist eine von Hand geführte Hülle; Gradle kennt sie genauer, und der Stempel nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) nutzt genau das |
| **E — Drei Stufen, Integration gestempelt, E2E an Komposition-Auslöser, Welle und Release (gewählt)** | Ein Core-Slice fährt keinen Lauf mit Docker; ein Adapter-Slice nur seine Einheit; ein roter Lauf nennt seine Stufe; Vertragsfälle binden Fake und Adapter an dasselbe Verhalten; Beleg der Slice-Closure ohne Docker nachrechenbar | Umbau von 89 Dateien in mehreren Slices; eigener Code für Quellsatz, Einheitenart und Aggregat; ein Bruch der Verdrahtung aus einem Core-Slice fällt erst an der nächsten Welle-Closure oder einem Slice mit Komposition-Diff auf |
| F — Wie E, dazu ein Smoke-Subset der E2E an jeder Slice-Closure mit Code (Zeile „Closure“ in `SPEC-088` wie heute) | Fängt Brüche der Verdrahtung aus Core-Slices am Slice; die Spezifikation bleibt in dieser Zeile | Docker an jeder Code-Closure; die Auswahl des Subsets ist eine eigene Entscheidung; gegen die Vorgabe, dass ein Core-Slice keine Testumgebung braucht |
| G — Testumgebung in `make test` (Testcontainers) | Eine Stufe weniger | Docker in `make gates`, gegen [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 1 und netzlose Gates |

## Umfang der Ablösung

„Je Adapter“ heißt: für einen Slice, dessen Diff allein in umgestellten Adapter-Projekten und im Core liegt, sobald
mindestens ein Adapter umgestellt ist; für jeden anderen ab der vollständigen Umstellung (§Übergang). Davor gilt die
Stelle wörtlich.

| ADR | Stelle | Ausgang |
|---|---|---|
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Nr. 2, „Prüfeinheiten, geschlossen“ | ergänzt um die Integrationseinheit (Nr. 2 hier), ab Annahme |
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Nr. 3, „jeder Test mit Testumgebung über Docker Compose …, jeder Contract-Test“, soweit er eine Integrationseinheit nach Nr. 1 b) hier trifft | abgelöst durch Nr. 2 hier: gestempelt, außer im Release (Nr. 4 d)); `make durchstich`, jeder E2E-Lauf und jeder übrige Test mit Testumgebung bleiben nie gestempelt |
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Nr. 4, Eingänge | ergänzt um Nr. 2 a) bis e) hier |
| [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) | Nr. 8, Stichprobe | gilt für `make gates` unverändert; Integrationseinheiten haben ihre eigene nach Nr. 3 hier |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) | Nr. 1, „Sie bleiben nie gestempelt“, soweit es Integrationseinheiten trifft | abgelöst durch Nr. 2 hier, ab Annahme; „kein Teil von `make gates`“ gilt fort |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) | Nr. 3 Satz 1, die drei Durchstich-Targets | je Adapter abgelöst: Integration nach Nr. 4 a), E2E-Targets nach Nr. 4 b) und c) |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) | Nr. 3 a), Slice-Closure | je Adapter abgelöst durch Nr. 4 a) und b) |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) | Nr. 3 b), Welle-Closure | ab der vollständigen Umstellung abgelöst durch Nr. 4 c); frischer Klon und Träger bleiben |
| [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) | Nr. 3 c) | ergänzt: Integrationseinheiten sind Einheiten mit Stichprobe nach Nr. 3 hier; E2E-Targets sind keine |
| [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) | Nr. 4, Gegenstand des Messlaufs „die drei Durchstich-Targets“ | je umgestelltem Adapter ergänzt, ab der vollständigen Umstellung abgelöst durch Nr. 6 hier; Diagnose ohne Pflichtlauf bleibt |
| [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) | Nr. 5, Pflichtlauf samt „ein Diff allein unter `src/test/` … löst den Pflichtlauf aus“ (T1) | je Adapter abgelöst durch Nr. 4 a) und b): `src/test/` eines Moduls macht den Stempel jeder Integrationseinheit ungültig, deren Hülle das Modul enthält; E2E löst es nicht aus |
| [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) | Nr. 7, „mit den Durchstichen an seiner Closure“; Nr. 8, Grund „trägt der Durchstich“ | ab der Umstellung des Adapters abgelöst durch Nr. 6 hier: seine Integrationseinheit |

Unberührt: [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 1, 5, 6, 7 und die Konsequenz „Contract-Tests,
E2E-Läufe … nie gestempelt“ für das Release;
[ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 2, 4 und 5;
[ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 bis 3 und 6.

## Folgen für das Lastenheft

Das Lastenheft ist Draft; eine Änderung ist ein eigener, reviewter Change Request, nicht Teil dieser ADR. Ohne ihn gilt
diese ADR unverändert: Jeder Pflichtfall, den das Lastenheft „je Komposition“ verlangt, läuft als E2E im Release; die
Integrationsstufe ergänzt, ersetzt nicht.

| Stelle | Wortlaut | Befund | Vorgeschlagene Klarstellung |
|---|---|---|---|
| Titel und Anforderung von [`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e), [`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e), [`LH-QA-28`](../../../spec/lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e), [`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e), [`LH-QA-30`](../../../spec/lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e), [`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e), [`LH-QA-41`](../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e); [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) g) und Boundary/Negative „Lieferung“ | „Die Integrations-E2E des …-Connectors laufen in jedem Release … für jede Komposition“; „seine Integrations-E2E“ | Begriff kollidiert mit der Stufe Integration (Nr. 1 b)); gemeint ist E2E | Glossar ergänzen statt umbenennen: „Integrations-E2E — E2E-Szenarien eines Connectors oder Quell-Adapters über eine Komposition gegen die Testumgebung seines Ziels“ und „Integrationstest — Vertragsfälle und Systemfälle eines Adapters gegen sein reales System, ohne Komposition“. Alternative: Umbenennung in „Ziel-E2E“ an allen Stellen |
| Messmethode von [`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e), gleichlautend 27, 28, 29, 30, 36, 41 | „Zielzustands- und Audit-Assertions je Komposition einschließlich Joiner, Änderung, Leaver, … Rechtegrenze …, dem abgewiesenen Realm `master` …“ | Jeder Pflichtfall je Komposition, auch Fälle, die allein den Connector gegenüber dem Ziel betreffen und in jeder Komposition gleich ausgehen; das macht die E2E schwer und doppelt die Integration | „Das Verhalten des Connectors gegenüber dem Ziel (Pflichtfälle …) weist der Integrationstest gegen die reale Testinstanz in jedem Release nach; je Komposition weisen E2E-Szenarien den Weg vom Auftrag bis zur Wirkung im Ziel und im Audit nach, mindestens Joiner, Leaver und Entzug.“ |
| [`LH-QA-34`](../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), Anforderung | „in jedem Release je Komposition reproduzierbar nachgewiesen … Die Schemadatei ist gegen eine reale Testdatenbank nachgewiesen“ | Zwei Nachweise in einem Satz: Gleichheit über Kompositionen (E2E) und Verhalten der Schemadatei gegen PostgreSQL (Integration des Persistenzadapters) | „Gleichheit von Snapshot, Versionskennung und Schemadatei weist jede Komposition nach; Anwendung auf die leere Testdatenbank, Speichern und Lesen, Eindeutigkeit und Index weist der Integrationstest des Persistenzadapters in jedem Release nach.“ |
| [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), Anforderung; [Lastenheft §1](../../../spec/lastenheft.md#1-zweck-und-geltungsbereich) e) | „Jeder Baustein eines Release … hat in jedem Release seine Testumgebung und seine E2E“ | Kein Widerspruch; offen, ob der Integrationstest eines Bausteins ohne Komposition „seine E2E“ sein kann | „… seine Testumgebung, seinen Integrationstest, soweit er ein System anbindet, und seine E2E über eine Komposition oder einen Testaufbau“; der Release-Nachweis führt Baustein → Testumgebung → Integrationslauf → E2E-Lauf |
| [`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), Messmethode | „Crash-/Replay- und Konkurrenz-Fixtures, isolierte Testumgebungen“ | Ohne Stufe; Konkurrenz und Abbruch eines Adapters gehören in die Integration, die Wirkung über den Prozess in die E2E | „Konkurrenz- und Abbruchfälle eines Adapters laufen im Integrationstest gegen sein reales System; Crash und Replay über den Prozess als E2E.“ |
| [`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), Messmethode | „Gemeinsame Contract-Tests … ein fehlender, nicht ausgeführter oder fehlgeschlagener Contract-Test eines Adapters oder Connectors blockiert die Veröffentlichung“ | Kein Konflikt: gemeinsame Vertragsfälle für Fake (Unit) und Adapter (Integration); im Release ungestempelt (Nr. 4 d)) | optional: „Die Contract-Tests eines Adapters laufen gegen sein reales System.“ |
| [`LH-QA-40`](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung), Anforderung | „in jedem Release in der Basiskomposition und in jeder weiteren Komposition durch E2E-Szenarien“ | Kein Konflikt: E2E im Release; die Datenquelle der Policy gegen PostgreSQL kommt als Integration dazu | keine |

## Folgen für die Spezifikation

Folgepflicht, umgesetzt in einem Slice (Nr. 1 in §Übergang), bevor eine Integrationseinheit gestempelt wird:

- **Neuer Eintrag in §7** mit eigener `SPEC`-Kennung: die drei Stufen nach Nr. 1, Einheit und Eingänge der
  Integration nach Nr. 2, Stichprobe nach Nr. 3, die Pflichtläufe nach Nr. 4 samt der geschlossenen Liste der
  Auslöser für E2E an der Slice-Closure, die Targets je Stufe; die Projekte des Core; die Liste der umgestellten
  Adapter mit den Bedingungen nach §Übergang; DDL-Fixture, Ableitung und Generator-Einheit nach Nr. 8.
- **`SPEC-024`:** `make test` sind die Unit-Tests ohne Testumgebung; „Unit- und Integrationstests“ wird
  „Unit-Tests“, die Fälle der Schema-Ableitung ohne Datenbank bleiben.
- **`SPEC-513` Anm. 6:** Einheitenart Integration, ihre Eingänge, Stichprobe im Aggregat statt in `make gates`;
  `make stempel-check` nimmt Integrationsstempel an, nennt ungültige, bleibt für einen Stempel eines E2E- oder
  Durchstich-Laufs rot.
- **`SPEC-054`:** Zeile „Closure“ und Absatz „Stufen vor dem Release“ trennen Slice-Closure (Nr. 4 a) und b)) und
  Welle-Closure (Nr. 4 c)); die Stufe „Main / Integration“ bekommt einen Namen ohne „Integration“.
- **`SPEC-088`:** Zeile „Closure“ nach Nr. 4 b) statt des Smoke-Subsets an jeder Closure; dieselbe Umbenennung der
  Stufe; die Zeile „Release“ nennt die Integrationseinheiten ohne Stempel.
- **`SPEC-540`:** Gegenstand des Messlaufs nach Nr. 6.

Die Spezifikation nennt diese ADR nicht; die Kante zeigt aufwärts über `Schärft:`.

## Konsequenzen

- Positiv: Ab der Umstellung des ersten Adapters fährt ein Core-Slice an seiner Closure keinen Lauf mit Docker, nach
  der vollständigen Umstellung auch kein Slice ohne Diff an Komposition oder Rahmen außer den Integrationseinheiten,
  deren Stempel er ungültig macht. Der Beleg der
  Integration an der Slice-Closure ist ein Stempel im Diff, ohne Docker nachrechenbar.
- Positiv: Ein roter Lauf nennt seine Stufe: Unit die Logik, Integration den Adapter, E2E die Verdrahtung. Fake und
  Adapter bestehen dieselben Vertragsfälle; ein Fake, der vom Adapter abweicht, fällt in der Integration auf.
- Negativ, akzeptiert: Ein Bruch der Verdrahtung, den ein Core-Slice verursacht, fällt erst an der nächsten
  Welle-Closure oder am nächsten Slice mit Diff an der Komposition auf. Grund: Logik halten die Unit-Tests in jedem
  `make gates`, Adapter die Integration; was dann bleibt, ist Verdrahtung, und die ändert ein Core-Slice selten.
  Trigger unten; Alternative F ist die vorbereitete Antwort.
- Negativ, akzeptiert: Der Docker-Daemon und der Kernel des Rechners sind kein Eingang des Stempels; ein Verhalten,
  das allein von ihnen abhängt, hält ein altes `PASS`, bis die Stichprobe die Einheit trifft oder das Release sie
  ohne Stempel fährt. Grund: Die Images sind per Digest gepinnt
  ([ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md)), der Rest ist Rechnerzustand wie in
  [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md).
- Negativ, akzeptiert: Eine Integrationseinheit läuft auf einer JDK. Grund: JDK-Unterschiede des Adapters liegen in
  seinem Code, den `make test` auf jeder JDK übersetzt und prüft; der Treiber ist gepinnt.
- Negativ, akzeptiert: Ein Fixture unter `src/test/` eines Moduls, das ein E2E-Szenario liest, löst an der
  Slice-Closure keine E2E aus. Grund: Die Inventur nennt diese Kanten, und der E2E-Quellsatz bringt seine Fixtures
  selbst mit wie die Beispiele nach [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4 b); was übrig
  bleibt, findet die Welle-Closure.
- Negativ, akzeptiert (Entscheidung des Menschen, 2026-12-11): Im Übergang fährt ein Core-Slice keine Durchstiche
  mehr, sobald ein Adapter umgestellt ist, obwohl Core-Logik dort noch zum Teil allein der Durchstich prüft. Ein
  solcher Bruch fällt am nächsten Slice mit Durchstich-Pflicht oder an der Welle-Closure auf. Grund: Die
  Entlastung soll mit dem ersten Adapter beginnen; Schritt 4 der Folge zieht diese Logik vorrangig nach `make test`.
- Negativ: Ein Slice an einem noch nicht umgestellten Adapter kostet die Durchstiche und, wo es sie schon gibt,
  Integrationseinheiten. Akzeptiert, weil der Übergang je Adapter endet.
- Negativ: Das DDL steht als Fixture neben dem neutralen Schema, zwei Dateien mehr je Einheit; ein Wechsel des
  Generator-Pins fährt die Generator-Einheit, nicht die Integration.
- Negativ: Umbau über mehrere Slices; eigener Code für Quellsatz-Konvention, Einheitenart und Aggregat.
- Folgepflicht (Spezifikation): §Folgen für die Spezifikation.
- Folgepflicht (Planner): die Folge in §Übergang als Slices; offene Slices, die neue Fälle im Quellsatz `durchstich`
  planen, gleichen §1 und §3 an Nr. 7 an.
- Folgepflicht (mit der Umstellung des ersten Adapters): die Regel je Adapter in
  `.claude/commands/implement-slice.md` und `.claude/agents/verifier.md`; Zeilen der neuen Targets in
  `harness/README.md` §Sensors samt Sensor-Beschreibungen. Mit der vollständigen Umstellung:
  `.claude/commands/close-welle.md`, die Zeilen der E2E-Targets, `make durchstich-abdeckung` nach Nr. 6.
- Folgepflicht (Mensch): Entscheidung über den Change Request nach §Folgen für das Lastenheft.
- Folgepflicht (bei Annahme, erledigt): Der ADR-Index vermerkt bei
  [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) und
  [ADR-0101](0101-abdeckungsziel-allein-an-make-test.md) die Teilablösung.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Laufrahmen der Test-Tasks (`tools/repo/gradle.sh`, `build-logic`) | Hält Nr. 1 a): Die Test-Tasks von `make test` starten ohne `docker` im `PATH` und mit `DOCKER_HOST` auf einen Socket, den es nicht gibt; ein Unit-Test, der Docker ruft, schlägt fehl. Probe: ein gestellter Test mit Docker-Aufruf ist rot | `make test`, `make stempel-probe` |
| a-check `shapes` | Hält Nr. 1 b): Die Build-Datei jedes Adapters mit Integrations-Quellsatz trägt dessen Projektkanten als Allowlist — das eigene Projekt, sein Port-Modul, `blf-model`, das Testkit; jede weitere Kante ist eine Änderung der Allowlist und hält das Review | `make architecture-check` |
| Konvention des Integrations-Quellsatzes in `build-logic` | Hält Nr. 1 b): Die Konfiguration endet mit Fehler, wenn der aufgelöste Klassenpfad `:referenzanwendung`, ein Projekt unter `blf/core/` oder `iam/application/` oder ein zweites Adapter- oder Connector-Projekt enthält | `make test` (Übersetzen) |
| Unit-Test der Ableitung im Adapter | Hält Nr. 8 a): neutrales Schema aus den Testtypen byte-gleich mit dem Fixture, sonst rot | `make test` |
| Generator-Einheit | Hält Nr. 8 b): DDL aus dem Fixture des neutralen Schemas mit dem gepinnten Image byte-gleich mit dem DDL-Fixture, sonst Exit 1 | Aggregat der Integration |
| Bericht der Integrationseinheit | Hält Nr. 1 b): Die Menge der Vertragsfälle je Port ist die des Fake-Laufs im Bericht von `make contract-test`; eine abweichende Menge ist Exit 1 | Aggregat der Integration |
| Stempel-Prüfung | Hält Nr. 2 und 4 a): nimmt Integrationsstempel an, nennt ungültige; ein Stempel für einen E2E- oder Durchstich-Lauf ist rot | `make stempel-check` |
| Abdeckungsmatrix | Hält Nr. 1 c): Matrix LH-FA → Szenario je Komposition mit den Gegenproben von [`LH-QA-21`](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) | `make e2e-report` |
| Grenze, kein Gate | Nr. 4 a) und b) und die Regel je Adapter an der Slice-Closure: Verifikation; Nr. 4 c): Schritt 1 von `close-welle.md`; die Zuordnung eines Tests zu seiner Stufe über die Regeln oben hinaus: Review | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Welle-Closure oder ein Slice mit Durchstich-Pflicht einen Bruch der E2E oder des Durchstichs findet, den ein
  Slice ohne diesen Lauf nach Nr. 4 b) oder §Übergang verursacht hat (Messgröße: zwei Fälle in einer Welle) — dann ist
  Alternative F zu wägen, im Übergang die Regel je Adapter für Core-Slices;
- die Stichprobe eine Integrationseinheit nicht `PASS` findet, deren Stempel passte (ein Fall) — der Eingang nach Nr. 2
  ist unvollständig oder ein Test wackelt;
- nach der vollständigen Umstellung in einer Welle weniger als die Hälfte der Slice-Closures mit Code ohne E2E-Lauf
  auskommt — dann ist die Liste der Auslöser zu weit, und die Entscheidung trägt ihre Kosten nicht;
- das Aggregat mit lauter ungültigen Stempeln länger braucht als alle E2E-Targets zusammen;
- der Change Request nach §Folgen für das Lastenheft angenommen oder abgelehnt wird;
- die Referenzanwendung eine weitere Komposition bildet, ein CI-Runner mit Docker und Netz hinzukommt oder ein
  zweiter Mensch schreibt;
- [ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 4, 5 oder 8 oder
  [ADR-0071](0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 5 abgelöst oder `Deprecated` wird.

## Belege

Keine eigenen. Gezählt: `@Test` im Quellsatz `durchstich` auf `49f08193a`. Nicht gemessen: Dauer je Stufe, Anteil der
Fälle je Stufe (Ergebnis der Inventur), Dauer einer Integrationseinheit gegen ihren heutigen Anteil am Durchstich.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-11 | Proposed | — |
| 2026-12-11 | Accepted (Mensch): Core-Slice ohne E2E und Integration im Release ohne Stempel wie entworfen; Umstellung je Adapter statt auf einmal; DDL als Fixture mit Ableitung in `make test` und Generator-Einheit (Nr. 8) | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
