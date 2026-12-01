# Nachschau slice-004, Commits 21dd3ba bis 870aa30 (ein Lauf, geprüft allein F-1 bis F-12 und neue Lücken daraus)

**Gegenstand:** `git diff 40f7de2..870aa30` (vier Commits des Implementers: `21dd3ba` Plan §3 und §6, `ca444fb`
Überführung, `.a-check.yml` und `technik.txt`, `9f72230` Fixtures, `870aa30` Sensor-Beschreibung); Stand `870aa30`.
**Skill:** `.harness/skills/reviewer.md` Version 6 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-01.
Bezugsreport: `docs/reviews/2026-12-01-slice-004.md`. Die DoD ist nicht geprüft.

Verdikt
Beide HIGH (F-1, F-2) sind behoben, F-4 ebenfalls; F-6 zur Hälfte. F-3, die Erkennung aus F-5 und F-11 liegen
beim Architect (Plan §6). Die Korrektur zu F-1 öffnet zwei Lücken: Eine Verletzung ohne HEX-Regel endet jetzt als
Werkzeugfehler (N1), im Bytecode gar nicht mehr (N2). Dazu kommt eine Fixture außerhalb von `SPEC-279` Nr. 5 (N4). Neu
sind 3 MEDIUM, 1 LOW und 1 INFO, kein HIGH.

## Stand der Findings

| Befund der ersten Runde | Stand | Beleg |
|---|---|---|
| F-1 HIGH Regel-IDs außerhalb von `HEX-01` bis `HEX-06` aus a-check | behoben, neu N1 und N2 | `Vorpruefung.zuordnen` vergibt allein `hexRegelDerKante`/`hexRegelDerTechnik`, sonst Exit 2, wie es [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) §Entscheidung verlangt. `ARCH-NEG-18` ohne a-check-Zeile, rot über `SPEC-076.e` und den Zyklus (`HEX-01` nach `SPEC-076` a)). Probe C: a-check meldet `HEX-01` für Fachmodul → Adapter. Spezifikation unverändert (`git diff 40f7de2..870aa30 -- spec/` leer). Wo die a-check-Konfiguration weiter verbietet, was keine HEX-Regel trägt, endet das Gate mit Exit 2 (N1). Die Einschränkung des Bytecodes auf HEX verlangt die ADR nicht; sie lässt Typmodule frei (N2) |
| F-2 HIGH Kommentar im Konjunktiv | behoben | `.a-check.yml` Z. 9 f.: „Ihr Port-Scope ist damit blf/ports bzw. iam/ports … port-locality bleibt fuer sie inert“, Indikativ, Klasse Kopplung. Die neuen Zeilen 4 bis 6 sind Indikativ; was sie zusagen, stimmt für Testkit und Typmodule nicht (N1) |
| F-3 MEDIUM Kern als `app` statt `domain`, Trigger | übergeben, offen | Plan §3 entscheidet den Trigger nicht mehr („entscheidet der Architect (§6)“); §6 führt F-3 mit Ausgang bei Closure. [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) unverändert |
| F-4 MEDIUM Technik nur nach Liste | behoben, Rest N3 | Probe D1: `com.mysql`, `org.xerial:sqlite-jdbc` in Fachmodulen `HEX-02`; D2 `import java.sql.Connection` (a-check) und D3 voll qualifiziert (Bytecode) je `HEX-02`; Fixtures `TECHNIK-MYSQL`, `TECHNIK-JNDI`, `TECHNIK-DATADOG` grün im Gate-Lauf. Plan §3 nennt die Klassen, Sensor §Grenze Nr. 3 die verbleibende Grenze. Neu falsch-positiv: N3 |
| F-5 MEDIUM Port-Erkennung am Namen | Beschreibung behoben; Erkennung übergeben, offen | Sensor §Grenze Nr. 4 nennt `TenantAdministrationPort` und die Speicher als grün und den Fall im Adaptermodul richtig („erst auf, wenn ein anderes Modul außer der Komposition sie nutzt“). Probe E1: `interface UnitOfWork` im Persistenzadapter, von der Komposition implementiert, `HEX-05` aus dem Quelltext. Erkennung bei Architect (Plan §6) |
| F-6 MEDIUM Adapter-Schnittstelle ohne Fixture, Komposition | zur Hälfte behoben, neu N4 | Ausnahme der Komposition in `Bytecode.kt` vor dem Zweig; Probe E2: Komposition ohne Befund, Kern und anderer Adapter `HEX-05`. `GEGENPROBE-KOMPOSITION` grün. Die rote Fixture prüft das Testkit, das Nr. 5 nicht nennt; für Kern, Anwendungsschicht und Adapter fehlt sie weiter (N4). Rest aus F-6: Unter der Ausnahme `HEX-01` meldet der Kern `HEX-05` (E2); das ist die Regel nach Nr. 5, ohne eigenes Gewicht |
| F-7 LOW GNU-Fähigkeiten nicht im Inventar | offen | `architecture-fixtures.sh` und `environment-inventory.txt` unverändert; Plan nennt F-7 nicht |
| F-8 LOW `SPEC-280` ohne `ARCH-NEG-21`, `-22` | offen | Spezifikation unverändert |
| F-9 INFO `SPEC-061`, `SPEC-080` nur im Prüfaufbau | offen (Planner) | unverändert; Sensor §Regel-IDs ordnet sie jetzt dem Modulgraph zu. Probe G zeigt den Rand: Kern → IAM-Typmodul ist im Modulgraph `SPEC-061`, `SPEC-076` a) verlangt eine HEX-ID |
| F-10 INFO Ablauf ohne Obergrenze | offen (Planner, Verifier) | unverändert |
| F-11 INFO Folgepflicht [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) | übergeben | Plan §6, Architect |
| F-12 INFO Vorprüfung in jedem Gradle-Lauf | unverändert | keine Aktion erwartet |

## Zu den Fragen des Auftrags

- **Neue erlaubte Kanten in `.a-check.yml` gegen HEX-01 bis HEX-05:** Keine der neuen Kanten erlaubt eine Kante, für die
  `hexRegelDerKante` eine HEX-Regel kennt. Fachmodul → Kern (`iam-app → kern`), Port ↔ Domain, Driven Adapter →
  `iam-domain` und Driving Adapter → `iam-app` sind nach Nr. 3 nach innen. Kanten in ein Paket der zweiten Rolle sieht
  a-check nicht, auch nicht zwischen zwei Fachmodulen derselben Schicht (C2: `aCheckFindings=0`); der Bytecode weist
  sie ab (C2: `HEX-01`).
- **Matrix `SPEC-107`/`SPEC-110` und `SPEC-076`:** Was allein Matrix oder `SPEC-076` verbietet und a-check jetzt
  durchlässt, meldet der Modulgraph, weil eine Klassenkante eine Projektkante braucht. Probe A
  `open-iam-identity` → `open-iam-access` ergibt `SPEC-061`, Probe B Starter → `blf-policy` `SPEC-076.f`, je Exit 1 mit
  `aCheckFindings=0`. Die Lücken liegen dort, wo es keine Projektkante gibt: bei JDK-Paketen und Paketen der zweiten
  Rolle (N2). Die a-check-Konfiguration verbietet zudem weiter Kanten ohne HEX-Regel (N1).
- **Technik-Liste:** Kein neuer falsch-negativer Fall, die Liste wuchs nur. Neu falsch-positiv: N3.
- **Komposition-Ausnahme:** Sie greift nicht weiter als Nr. 5. Sie nimmt allein Kanten aus der Komposition aus; Kern
  und ein anderer Adapter bleiben `HEX-05` (E2), ein Port-Name im Adaptermodul bleibt `HEX-05` auch bei Implementierung
  durch die Komposition (E1). Sie greift enger: Testkit und Typmodule fallen weiter unter den Zweig (N4).

## Neue Findings

N1  MEDIUM  Die a-check-Konfiguration verbietet weiter Kanten ohne HEX-Regel; eine Verletzung endet als Werkzeugfehler
- quelle: [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) §Entscheidung („Ein Befund ohne
  Zuordnung ist ein ungültiger Prüfaufbau“), `SPEC-121` Nr. 4, `SPEC-082` (`ARCH-NEG-09`: „Import eines IAM-Moduls im
  generischen Kern“), Plan §3 Nachtrag F-1 („Die Kanten in `.a-check.yml` folgen darum den HEX-Regeln“)
- pfad: `.a-check.yml` · `iam-types: {globs: ["iam/types/**"], role: app}` und
  `werkzeug: {globs: ["blf/testing/**"], role: app}` samt fehlender Kanten zu `iam-types`; Kommentar Z. 6
  „Kanten, die allein die Matrix oder SPEC-076 verbietet, meldet der Modulgraph“;
  `harness/sensors/architecture-check.md`
  §Grenze Nr. 5 · „der Modulgraph meldet dieselbe Kante mit ihrer Regel-ID“
- befund: a-check meldet weiter Importe in Schichten und zwischen Schichten, für die die Überführung keine HEX-Regel
  hat. Das Gate endet dann mit Exit 2 „Befund ohne Zuordnung“. Betroffen sind Kern → Typmodul (G), Connector → Typmodul
  (H), JDK-Technik im Typmodul (F2) und H2 im Testkit (I). Am Stand `40f7de2` endeten G und H mit Exit 1 (`SPEC-061`
  bzw. `HEX-04` auch aus a-check). Die Grenze Nr. 5 nennt nur Typmodule und Testkit als Quelle; bei G und H ist die
  Quelle Kern bzw. Adapter. Ihr Satz über den Modulgraph gilt bei F2 und I nicht, dort gibt es keine Koordinate.
- Szenario: Eine Kern-Klasse importiert einen Typ aus `open-iam-identity-types`. Das Gate meldet einen
  Werkzeugfehler statt der Verletzung, der Bericht trägt dafür keine Regel-ID, und nach
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) ist der Prüfaufbau ungültig. Das Testkit
  nutzt H2 für eine Conformance-Fixture, was die Matrix erlaubt („Öffentliche Test-/Runtime-APIs“) und `technik.txt`
  mit Besitzer `-` nicht verbietet: Exit 2. Eine Ausnahme nach `SPEC-080` braucht eine `ruleId` und deckt den Befund
  nicht.
- verifizierbar: ja — Mutation, `architecture-check` Exit 2 (G, H, F2, I) · klasse: Prüfaufbau erzeugt Befund ohne
  Zuordnung

N2  MEDIUM  Der Bytecode meldet JDK-Technik im Typmodul nicht mehr
- quelle: `SPEC-076` („prüft alle Gradle-Projektkanten und Bytecode-/Import-Abhängigkeiten“) und d), `SPEC-254`
  (zulässige JDK-Datentypen); [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) beschränkt allein
  die a-check-Befunde auf HEX-IDs
- pfad: `build-logic/src/main/kotlin/io/github/pt9912/openiam/build/architecture/Bytecode.kt` ·
  `konfiguration.technikFuerPaket(ziel.name)?.let { regeln.hexRegelDerTechnik(von, it) }`; `Regeln.kt` ·
  `regelDerTechnik(ort, technik)?.takeIf { it.startsWith("HEX-") }`; Bytecode-KDoc · „Kanten ohne HEX-Regel meldet
  allein der Modulgraph“
- befund: Ein voll qualifiziertes `java.sql.Timestamp` in `open-iam-identity-types` lässt das Gate grün (F1: Exit 0,
  Bytecode gelaufen). Am Stand `40f7de2` war es `SPEC-076.d` mit Exit 1. Für ein JDK-Paket hat der Modulgraph keine
  Koordinate; die Sätze in KDoc und Sensor-Grenze Nr. 5 gelten hier nicht. `ARCH-NEG-12` liegt nach Plan §1 außerhalb
  des Slice, die Prüfung bestand aber schon. Fünftes Auftreten der Klasse (slice-003 F-3, slice-039 F-8, slice-004 F-4,
  F-5).
- Szenario: Eine Datenklasse eines Typmoduls bekommt ein Feld `java.sql.Timestamp` ohne Import; `make gates` bleibt
  grün, obwohl `SPEC-254` den Typ nicht führt und `SPEC-076` d) die Abhängigkeit abweist.
- Einordnung: kein HIGH nach AGENTS.md §3.6, weil der Wächter mit diesem Slice entsteht und noch nicht abgenommen ist;
  nach der Closure wäre derselbe Diff eine Lockerung ohne ADR.
- verifizierbar: ja — Mutation, `architecture-check` Exit 0 · klasse: Zusage eines Wächters gilt am Rand nicht

N3  LOW  Technik-Liste verbietet über die Klassen der Spezifikation hinaus
- quelle: `tools/repo/architecture/technik.txt` Kopf („Die Klassen folgen SPEC-061, SPEC-076 a) und c) und HEX-02“);
  `SPEC-076` c) (Vendor-Exporter in Fachmodulen und Services),
  [LH-RB-03](../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp)
- pfad: `tools/repo/architecture/technik.txt` · `telemetrie-anbieter|com.datadoghq,io.micrometer,` (Besitzer
  `keiner`) und `jdbc-treiber|com.mysql,mysql,org.mariadb,com.microsoft.sqlserver,com.oracle.database,com.h2database,org.hsqldb,org.xerial,`
- befund: `io.micrometer` umfasst neben den Registries der Anbieter die neutrale Fassade (`io.micrometer.observation`).
  Mit Besitzer `keiner` ist sie in jedem Adapter verboten: Probe J, Starter importiert `ObservationRegistry`, ergibt
  `HEX-03`. Die Gruppe `org.xerial` trifft `org.xerial.snappy`: Probe D1, `snappy-java` in einem Fachmodul, ergibt
  `HEX-02` als JDBC-Treiber. Das Rot trägt eine Regel-ID, der Ausweg ist eine Ausnahme nach `SPEC-080`.
- verifizierbar: ja — Mutation, `architecture-check` Exit 1 · klasse: Wächter verbietet über die Klasse der Spec hinaus

N4  MEDIUM  Die rote Fixture zur Adapter-Schnittstelle prüft einen Fall, den `SPEC-279` Nr. 5 ausnimmt
- quelle: `SPEC-279` Nr. 5 („`HEX-05` und `ARCH-NEG-17` betreffen Schnittstellen, die Kern, Anwendungsschicht oder ein
  anderer Adapter implementiert oder aufruft“); Plan §3 Nachtrag F-6
- pfad: `tools/repo/architecture/fixtures/HEX-05-ADAPTER-SCHNITTSTELLE/erwartet` ·
  `FAIL HEX-05 blf-testing`; `Bytecode.kt` ·
  `zielModul != m.name && nach.modul.rolle.adapter && ziel.name in schnittstellen ->`
- befund: Der Zweig nimmt allein die Komposition aus und meldet `HEX-05` auch für Testkit und Typmodule. Die einzige
  rote Fixture dazu ist das Testkit, das Nr. 5 nicht nennt. Für Kern, Anwendungsschicht und Adapter, die Nr. 5 meint,
  gibt es keine Fixture; sie sind rot (E2), aber ungesichert.
- Szenario: Wer den Zweig auf Nr. 5 zuschneidet, bekommt die Fixture rot und dreht zurück. Bricht der Zweig für Kern
  oder Adapter, etwa durch eine weitere Ausnahme davor, fällt das keinem Lauf auf.
- verifizierbar: ja — Mutation E2 und Fixture-Lauf · klasse: Fixture belegt einen Fall außerhalb der Regel

N5  INFO  `ARCH-NEG-18` belegt die Projektkante, nicht den Import
- pfad: `tools/repo/architecture/fixtures/ARCH-NEG-18/erwartet` · `FAIL SPEC-076.e open-iam-access`
- befund: `SPEC-082` beschreibt `ARCH-NEG-18` als „importiert eine Klasse von `open-iam-governance`“. Seit beide
  Fachmodule eine a-check-Schicht sind, trägt der Import nichts zum Ergebnis bei (Probe A: Import zwischen Fachmodulen,
  `aCheckFindings=0`); rot machen Projektkante und Zyklus. Ohne Projektkante übersetzt der Import nicht. Ob die Fixture
  `SPEC-082` damit nachweist, prüft der Verifier.

## Proben

Klon von `870aa30` im Scratchpad, je Probe eine Kopie mit verlinktem `.harness/state/tools`; dieselben Proben G, H, F1
auf einem Klon von `40f7de2`. Im Repository nur `make gates` und `make docs-check`.

| Probe | Ergebnis |
|---|---|
| `make gates` im Repository (`870aa30`) | grün (Exit 0, 9 min 29 s); d-check 273 Dateien, 0 Befunde; `architecture-check` Exit 0, 44 Module, 197 Kanten, 100 Klassen, Bytecode gelaufen; `architecture-fixtures` 30 von 30 wie erwartet |
| A Projektkante und Import `open-iam-identity` → `open-iam-access` (nur Matrix) | Exit 1, `SPEC-061` aus dem Modulgraph; `aCheckFindings=0` |
| B Projektkante und Import `blf-spring-boot-starter` → `blf-policy` | Exit 1, `SPEC-076.f`; `aCheckFindings=0` |
| C Projektkante und Import `open-iam-identity` → `blf-persistence-postgresql` | Exit 1, `HEX-01` aus Modulgraph und a-check |
| C2 `open-iam-access` → Paket `adapter.driving` von `open-iam-identity`, Projektkante unter Ausnahme `SPEC-061` | Exit 1, `HEX-01` aus dem Bytecode; a-check ohne Befund |
| D1 `com.mysql`, `org.xerial:sqlite-jdbc`, `org.xerial.snappy:snappy-java` in drei Fachmodulen | Exit 1, je `HEX-02` (snappy: N3) |
| D2 `import java.sql.Connection` in `open-iam-access` | Exit 1, `HEX-02` aus a-check |
| D3 voll qualifiziertes `java.sql.Connection` in `open-iam-provisioning` | Exit 1, `HEX-02` aus dem Bytecode |
| E1 `interface UnitOfWork` in `blf-persistence-postgresql`, implementiert von der Referenzanwendung | Exit 1, `HEX-05` aus dem Quelltext |
| E2 Schnittstelle in `blf-persistence-postgresql`, implementiert von Referenzanwendung, `blf-engine` (Ausnahme `HEX-01`) und `blf-archive-postgresql` (Ausnahme `HEX-04`) | Exit 1, `HEX-05` für `blf-engine` und `blf-archive-postgresql`, kein Befund für die Referenzanwendung |
| F1 voll qualifiziertes `java.sql.Timestamp` in `open-iam-identity-types` | Exit 0, Bytecode gelaufen (N2); an `40f7de2` Exit 1, `SPEC-076.d` aus Bytecode und a-check |
| F2 dasselbe mit Import | Exit 2, „Befund ohne Zuordnung … app-impurity“ (N1) |
| G Projektkante und Import `blf-engine` → `open-iam-identity-types` | Exit 2, „Befund ohne Zuordnung … wrong-direction: kern -> iam-types“, dazu `SPEC-061` aus dem Modulgraph (N1); an `40f7de2` Exit 1, `SPEC-061` aus Modulgraph und a-check |
| H Projektkante und Import `open-iam-connector-keycloak` → `open-iam-identity-types` | Exit 2, „Befund ohne Zuordnung … iam-driven -> iam-types“, dazu `HEX-04` (N1); an `40f7de2` Exit 1, `HEX-04` aus Modulgraph und a-check |
| I `import org.h2.Driver` in `blf-testing` | Exit 2, „Befund ohne Zuordnung … app-impurity“ (N1) |
| J `import io.micrometer.observation.ObservationRegistry` in `blf-spring-boot-starter` | Exit 1, `HEX-03` (N3) |

## Ungeprüft

- Ein Fachmodul, das ein Paket der zweiten Rolle über eine transitive `api`-Kante eines erlaubten Moduls sieht.
- Die übrigen neuen Muster in `technik.txt` einzeln (nur MySQL, SQLite, Snappy, JDBC-API, H2, Micrometer geprobt).
- Lauf auf einem Rechner ohne GNU-Werkzeuge (F-7).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `.a-check.yml` Kanten | geprüft; N1. Keine neue Kante erlaubt eine Kante mit HEX-Regel (Fragen des Auftrags) |
| `.a-check.yml` Block `tech:` | geprüft, ohne Befund: gleiche Präfixe, Reihenfolge und Besitzer wie `technik.txt`; der Prüfaufbau hält jedes Präfix (Gate-Lauf grün) |
| `tools/repo/architecture/technik.txt` | geprüft; N3. Spezifischere Einträge stehen vor allgemeineren (`com.unboundid.scim2.` vor `com.unboundid.`, `com.sap.cloud.sdk` vor `com.sap`) |
| `build-logic/…/architecture/` (`Regeln.kt`, `Vorpruefung.kt`, `Bytecode.kt`, `Modell.kt`, `Konfiguration.kt`) | geprüft; N1, N2, N4. `hexRegelDerKante` nimmt die Komposition aus wie `klassenkanteErlaubt`; `regelDerKante` im Modulgraph unverändert |
| `tools/repo/architecture/fixtures/` (neu und geändert) | geprüft; N4, N5. Je Fixture eine Kante; `HEX-05-ADAPTER-SCHNITTSTELLE` hebt die Projektkante über eine Ausnahme auf, damit der Bytecode läuft |
| `harness/sensors/architecture-check.md` | geprüft; N1, N2 (Grenze Nr. 5). Grenze Nr. 4 jetzt zutreffend |
| Plan §3, §6 | geprüft, ohne Befund außer N1 (Zusage zu den Kanten): Nachtrag je Finding, offene Punkte beim Architect mit Ausgang |
| Kommentare (AGENTS.md §3.7) | geprüft, ohne Befund außer N1 (inhaltlich): Indikativ, Klassen Kopplung, Abgrenzung, Grenze |
| Suppression (§3.2), `git mv` (§3.3), Commit-Kennungen | geprüft, ohne Befund: keine Inline-Suppression, keine Umbenennung; jede Nachricht nennt slice-004 und eine `ADR-*`- oder `LH-*`-Kennung |
| `spec/`, `docs/plan/adr/` | nicht geändert; keine Accepted-ADR berührt (§3.5) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Prüfaufbau erzeugt Befund ohne Zuordnung · Zusage eines Wächters gilt am Rand nicht ·
Wächter verbietet über die Klasse der Spec hinaus · Fixture belegt einen Fall außerhalb der Regel

## Verdikt

**Merge-blockierend:** nein, kein HIGH offen. Vor der Closure offen: N1, N2 und N4 (MEDIUM), dazu F-3, die Erkennung aus
F-5 und F-11 beim Architect. N1 und N2 sind Folgen der Korrektur zu F-1; am Stand `40f7de2` endeten G, H und F1 mit
Exit 1.

**Übergabe:** N1 bis N5 an den Implementer; N5 an den Verifier. Ob Testkit und Typmodule in `.a-check.yml` Kanten und
Technik nach HEX bekommen oder der Bytecode die Festlegungen außerhalb von HEX wieder meldet, berührt
[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) nur, soweit es a-check betrifft. Das gehört zum
Architect-Lauf zu F-3. N2 ist das fünfte Auftreten der Klasse „Zusage eines Wächters gilt am Rand nicht“; Reviewer-Skill
§Pflege greift weiter. Widerspricht der Implementer einem MEDIUM, genügt Begründung im Plan; ein Konflikt-Pfad ist erst
ab HIGH oder beim dritten gleichen Konflikt nötig.
