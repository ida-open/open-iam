# Verifikation slice-004: Architektur-Gate `make architecture-check` — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und
die Spezifikation, nicht gegen den Diff; das haben Review und Nachschau getan.

**Gegenstand:** die Commits von `slice-004` ab `517242e` bis `ef773df` (Welle `wave-001-geruest-und-gates`), Stand
`ef773df`, Arbeitsbaum `verif-004`. Eine Implementer-Datei liegt nicht vor; die Behauptung ist die DoD selbst und die
Commit-Folge.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · frischer Kontext, ohne Anteil an Code, Review oder ADR.

**Vorbehalt:** [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) und Nr. 7 von
[ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md), gegen die dieser Bericht unter anderem prüft, hat ein
Architect-Lauf auf derselben Maschine geschrieben, auf der diese Verifikation lief. Die Kontexte sind getrennt; ob das
genügt, bewertet die Closure. Geprüft ist die Konformität des Codes mit diesen ADRs, nicht die ADRs selbst. Was an einer
ADR auffiel, steht unter „An den Architect“, unbewertet.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-004-architecture-check.md` (§1, §2, §3, §6)
- Reviews [2026-12-01-slice-004.md](2026-12-01-slice-004.md) und
  [2026-12-01-slice-004-nachschau.md](2026-12-01-slice-004-nachschau.md)
- [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- `SPEC-061`, `SPEC-075`, `SPEC-076`, `SPEC-079` (nur gelesen, Gegenstand von `wave-008-release`), `SPEC-080`,
  `SPEC-081`, `SPEC-082`, `SPEC-121` Nr. 4, `SPEC-254`, `SPEC-279` Nr. 1 bis 5
- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) (Accepted),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) und
  [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) (Proposed);
  [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md),
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
- `harness/sensors/architecture-check.md`, `.a-check.yml`, `a-check.mk`, `repo.mk`, `tools/repo/architecture/`,
  `build-logic/…/architecture/`; `AGENTS.md` §3

## Urteil

**Die drei Liefer-Punkte der DoD und `make gates` sind bestätigt, jeder mit eigenem Rot-Beleg; ein Fixture der DoD
belegt aber nicht den Fall, den `SPEC-082` unter seiner Kennung nennt (V-1, MEDIUM).** Das Gate weist jede geprobte
verbotene Kante mit Regel, Modul, Datei und verletzter Abhängigkeit ab; zwei Mutationen am Prüfer selbst fangen die
Fixtures aus dem richtigen Grund. Offen bleibt eine Kante, die `SPEC-082` zu `ARCH-NEG-09` zählt und die das Gate als
Werkzeugfehler (Exit 2) statt als Befund meldet, ohne dass die Akzeptanz in
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) sie deckt (V-2, MEDIUM). N5 der
Nachschau: `ARCH-NEG-18` weist `SPEC-082` in der Sache nach, nicht im Wortlaut (V-6). Beide LOW aus dem Blick auf den
Nachtrag sind bestätigt (V-4, V-5). Vor der Closure brauchen V-1 und V-2 einen Ausgang.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Modulgraph und Importverbote: `ARCH-NEG-01`, `-02`, `-08`, `-09`, `-10`, `-18`, `-21` Exit 1; Target an `GATE_CHECKS` | bestätigt, Einschränkung V-1 (`-08`), V-2 (`-09` am Rand), V-6 (`-18`) | `make architecture-fixtures` je Fixture `OK … (Exit 1)`: `ARCH-NEG-01` vier Fälle (Spring, Micronaut, Kafka, NATS) je `HEX-02` mit Importzeile aus a-check; `-02` `HEX-01` Kante und Zyklus; `-08` `HEX-02 open-iam-identity … io.opentelemetry:opentelemetry-exporter-otlp`; `-09` `HEX-05 blf-engine …Auswertung.kt:3`, a-check-Regel `wrong-direction: kern -> iam-app` (Probe FX-09); `-10` Kern (`org.postgresql:postgresql`) und Anwendungsschicht (`com.unboundid:unboundid-ldapsdk`) je `HEX-02`; `-18` `SPEC-076.e` und Zyklus `HEX-01`; `-21` `SPEC-076.g`. `repo.mk` Z. 78: `GATE_CHECKS += a-check-verify architecture-check architecture-fixtures`. Eigene Rot-Belege P3, P4c |
| Hexagon-Regeln `HEX-01` bis `HEX-05` je Rolle und Paket: `ARCH-NEG-14` bis `-17`, `-22` rot; Modul ohne Rolle Exit 2 | bestätigt | `-14` `HEX-01` (a-check `app-impurity`, Probe FX-06 zeigt dieselbe Regel), `-15` `HEX-03`, `-16` `HEX-04`, `-17` je ein Fall in Kern (`PolicyPort`), Adaptermodul (`TenantRegistry`) und Domain-Modell (`IdentitySource`) `HEX-05`, `-22` `HEX-04`; Paket: `BYTECODE-ZWEITE-ROLLE`, `PAKET-OHNE-ZWEITE-ROLLE` je `HEX-01`; `OHNE-ROLLE` Exit 2 mit „hat keine Rolle in … rollen.txt (SPEC-279 Nr. 2)“. Eigene Rot-Belege P1, P2a, Gegenprobe P2b; Prüfer-Mutationen M-G1, M-G2 |
| Bericht JSON und JUnit XML mit Regel-ID, Modul, Datei, verletzter Abhängigkeit; Ausnahmen nur nach `SPEC-080`, abgelaufene (`ARCH-NEG-06`) blockiert | bestätigt, Einschränkung V-3 | `build/reports/architecture-check/architecture-check.json`: `ruleId`, `component`, `file`, `line`, `dependency`, `result`, `exceptionId`, `source`, `message`, dazu `scope` (Prüfmenge); `architecture-check.xml` 11 Fälle, je Regel einer oder einer je Befund. `ARCH-NEG-06`: Exit 1, drei `FAIL` mit `exceptionId=AUS-901`, davon `SPEC-080 … ausnahmen.txt:6` (Probe FX-06, JSON gelesen). Eigene Proben P5a, P5b (abgelaufen blockiert, auch ohne Befund und auch neben einer Ausnahme für `SPEC-080`), P5c (Exit 2), `GEGENPROBE-AUSNAHME` (Exit 0, `PASS … exceptionId=AUS-902` aus allen drei Prüfern) |
| `make gates` grün | bestätigt | Exit 0, Tabelle Sensoren |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt bis `870aa30`; offen für den Nachtrag (V-7) | Report und Nachschau liegen vor, andere Läufe als der Implementer. `743b503`, `a545992`, `fb9b4d2`, `ef773df` haben keinen Report |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | `harness/README.md` §Sensors (`a-check-verify`, `architecture-check`, `architecture-fixtures`), §Werkzeuge (`a-check-fetch`), „Nicht behauptet“ nachgezogen; `harness/sensors/architecture-check.md`; `docs/developer/bauen-und-testen.md` Z. 26 f. |
| Closure-Notiz mit Steering-Loop-Lerneintrag | offen bis Closure | §7 „Offen.“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | offen bis Closure | V-8 ist ein weiteres Auftreten von `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` |
| Jedes Risiko aus §6 mit Ausgang | offen bis Closure | zehn Risiken: acht „bei Closure“, F-3/F-5/F-11 „entfallen“ (setzt die Annahme beider Proposed-ADRs voraus, siehe Plan gegen Code), N1 „weiter offen“ |
| Drei Paarungen | offen bis Closure der Welle | — |

## Rot-Belege (bewusstes Brechen)

Jede Mutation in einer Kopie des Arbeitsbaums im Scratchpad (Dateiliste wie `architecture-fixtures.sh`, Werkzeuge über
`.harness/state/tools`), gefahren mit `tools/repo/architecture-check.sh <kopie>` und dem Digest aus `a-check.mk`. Der
Arbeitsbaum `verif-004` blieb unverändert. M-G1 und M-G2 ändern den Prüfer in einem lokalen Klon von `ef773df` und
fahren drei Fixtures mit `architecture-fixtures.sh` dort.

| ID | Mutation (trägt die Regel) | Erwartet | Ergebnis |
|---|---|---|---|
| P1 | `blf-testing` (Werkzeug) implementiert eine Schnittstelle in `blf-rules` (Kern, kein Port-Modul), erlaubte Projektkante | `HEX-05` aus dem Bytecode ([ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 7 b), Werkzeug) | Exit 1, `FAIL HEX-05 blf-rules …/rules/Regelquelle.kt …Regelquelle`, `source: bytecode`, Meldung nennt `Testregeln (implementiert)` |
| P2a | Referenzanwendung implementiert eine Schnittstelle in `open-iam-domain` | `HEX-05` (Domain-Modell: Implementierung zählt) | Exit 1, `FAIL HEX-05 open-iam-domain …/domain/Fristgeber.kt` |
| P2b | Gegenprobe: Referenzanwendung ruft dieselbe Schnittstelle nur auf | Exit 0 (Domain-Modell: Aufruf zählt nicht) | Exit 0, Bytecode gelaufen, 102 Klassen |
| P3 | Kern-Kante nach Matrix verboten: `blf-catalog` → `blf-process` mit Projektkante und Import | `SPEC-061` | Exit 1, `FAIL SPEC-061 blf-catalog …/build.gradle.kts :blf-process`; a-check ohne Befund (eine Schicht) |
| P3b | dieselbe Klassenkante ohne Projektkante | nie Grün | Exit 2, Übersetzung scheitert, „kein Bericht … Gradle brach vor der Pruefung ab“ |
| P4a | `io.micrometer:micrometer-registry-otlp` im OTLP-Adapter `blf-observability-otel` | (V-5) | Exit 1, `FAIL HEX-04 blf-observability-otel … io.micrometer:micrometer-registry-otlp` |
| P4c | `runtimeOnly("com.h2database:h2")` in `blf-rules` | `HEX-02` (Technik-Liste, Klasse Datenbanktreiber) | Exit 1, `FAIL HEX-02 blf-rules … com.h2database:h2` |
| P5a | abgelaufene Ausnahme ohne Befund plus gültige Ausnahme mit `ruleId` `SPEC-080` | Exit 1 | Exit 1, `FAIL SPEC-080 … exceptionId=AUS-990`; die Ausnahme für `SPEC-080` deckt den Ablauf nicht |
| P5b | abgelaufene Ausnahme allein | Exit 1 | Exit 1, wie P5a |
| P5c | Ausnahme für `HEX-02` in `blf-engine` | Exit 2 (`SPEC-076` b)) | Exit 2, „eine Ausnahme fuer HEX-02 im Hexagon legitimiert eine Kernabhaengigkeit“ |
| P5d | Ausnahme für `HEX-02` in `open-iam-identity` | (V-3) | Exit 2, dieselbe Meldung |
| P6 | `blf-engine` → `open-iam-identity-types` mit Projektkante und Import | Exit 1 (`ARCH-NEG-09`: „Import eines IAM-Moduls im generischen Kern“) | Exit 2: `ERROR a-check: Befund ohne Zuordnung … wrong-direction: kern -> iam-types`, daneben `FAIL SPEC-061 blf-engine … :open-iam-identity-types` (V-2) |
| P7 | Datenklasse in `open-iam-identity-types` mit Feldern `java.lang.reflect.Method?` und `java.lang.Thread?`, voll qualifiziert | `SPEC-076.d` nach Plan §3 N2 | Exit 0, Bytecode gelaufen, 101 Klassen (V-8) |
| N5a | `ARCH-NEG-18` nur mit `aenderung.sh` (Projektkante), ohne den Import aus `baum/` | — | Exit 1, dieselben zwei Zeilen wie das Fixture (V-6) |
| N5b | `ARCH-NEG-18` nur mit dem Import aus `baum/`, ohne Projektkante | — | Exit 2, Übersetzung scheitert, kein Bericht (V-6) |
| M-G1 | Prüfer: Zeile `quelle == Rolle.KERN && ziel == Rolle.ANWENDUNG -> "HEX-05"` aus `hexRegelDerKante` entfernt | `ARCH-NEG-09` weicht ab | `ABWEICHUNG ARCH-NEG-09: Exit 2, erwartet 1`, „Befund ohne Zuordnung … wrong-direction: kern -> iam-app“ |
| M-G2 | Prüfer: `if (nach.modul.art == Art.DOMAIN && !implementiert) continue` entfernt | `GEGENPROBE-DOMAIN-AUFRUF` weicht ab, `HEX05-GRENZE-DOMAIN` bleibt | `ABWEICHUNG GEGENPROBE-DOMAIN-AUFRUF: Exit 1, erwartet 0` (`FAIL HEX-05 blf-model …Schluesselquelle.kt`); `OK HEX05-GRENZE-DOMAIN` |

Rot wird jede Mutation aus dem behaupteten Grund, mit der erwarteten Regel-ID, nicht irgendwie. Die Ausnahmen P5d, P6
und P7 sind Befunde unten.

## N5 der Nachschau: weist `ARCH-NEG-18` `SPEC-082` nach?

**In der Sache ja, im Wortlaut nicht.** `SPEC-082` fasst `ARCH-NEG-18` als „`open-iam-access` importiert eine Klasse
von `open-iam-governance`; Befund der Regel nach `SPEC-076` e)“ und verlangt von jedem Fixture, dass es „nur die
genannte Kante einführt“, mit Exit 1, Regel-ID, Modul, Datei und verletzter Abhängigkeit.

- Das Fixture liefert Exit 1 mit `SPEC-076.e`, Modul `open-iam-access`, Datei `build.gradle.kts`, Abhängigkeit
  `:open-iam-governance`. `SPEC-076` e) ist eine Regel über die Abhängigkeit („hängt nicht … ab, weder direkt noch
  transitiv“), und ein Import übersetzt nur mit einer solchen Abhängigkeit (N5b: ohne sie Exit 2, kein Bericht). Jede
  übersetzbare Form des Imports wird also mit der richtigen Regel-ID rot; Grün ist sie nie.
- Der Import selbst trägt nichts bei: Ohne die Dateien aus `baum/` ist das Ergebnis Zeile für Zeile dasselbe (N5a).
  Gemeldet wird die Projektkante, nicht die importierte Klasse; das folgt aus
  [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 2 (die vier Fachmodule
  sind eine a-check-Schicht) und ist dort so entschieden.
- „Nur die genannte Kante“ hält nur zusammen mit einem zweiten Befund: Die Kante schließt mit der erlaubten Kante
  `open-iam-governance` → `open-iam-access` zwingend einen Zyklus (`HEX-01`). Das ist unvermeidlich, kein Fehler des
  Fixtures.

Ergebnis: bestätigt mit dieser Lesart (V-6, INFO an den Planner).

## Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| V-1 | MEDIUM | Das Fixture mit der Kennung `ARCH-NEG-08` führt nicht die Kante ein, die `SPEC-082` unter dieser Kennung nennt („Vendor-Exporter-Abhängigkeit in einem Fachmodul oder Service“). Es nutzt `io.opentelemetry:opentelemetry-exporter-otlp`, also die Technik des OTLP-Adapters, über den `SPEC-076` c) den Export gerade verlangt. Rot wird es zu Recht (`HEX-02`, Telemetrie-Client im Hexagon), aber als anderer Fall. Den Fall von `SPEC-082` belegt `TECHNIK-DATADOG` (`com.datadoghq:dd-trace-api` in `open-iam-governance`, `HEX-02`) unter fremdem Namen. Das Review nannte die Stelle in F-4; die Korrektur ergänzte `TECHNIK-DATADOG`, ließ `ARCH-NEG-08` aber stehen. | DoD §2 Punkt 1; `SPEC-082` (`ARCH-NEG-08`), `SPEC-076` c), `SPEC-279` Nr. 4 (Zeile `HEX-02`); [LH-RB-03](../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) | `tools/repo/architecture/fixtures/ARCH-NEG-08/aenderung.sh` · `io.opentelemetry:opentelemetry-exporter-otlp:1.0.0`; `tools/repo/architecture/fixtures/TECHNIK-DATADOG/` | Die Closure hakt `ARCH-NEG-08` auf einem Fixture ab, das den genannten Fall nicht enthält; wer `SPEC-279` Nr. 4 von `HEX-02` zu `ARCH-NEG-08` folgt, findet OTLP statt eines Anbieter-Exporters. Ein Umbau, der OTLP im Fachmodul freigäbe, ließe die Zuordnung unbemerkt brechen |
| V-2 | MEDIUM | Ein Import eines IAM-Typmoduls im generischen Kern endet mit Exit 2 („Befund ohne Zuordnung“), nicht mit Exit 1. `SPEC-082` zählt jeden „Import eines IAM-Moduls im generischen Kern“ zu `ARCH-NEG-09`, und `SPEC-076` a) verbietet dem Kern IAM-Module. Die Akzeptanz in [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) §Konsequenzen und der Ausgang von N1 in Plan §6 nennen „einen a-check-Befund in einem Modul ohne HEX-Rolle (Typmodul, Testkit)“, also die Quellseite; hier ist die Quelle der Kern und das Ziel das Typmodul. Ebenso beschreibt Sensor §Grenze Nr. 5 nur Importe „dort“ (in Typmodulen und im Testkit), und `.a-check.yml` Z. 6 sagt, Kanten ohne HEX-Regel melde der Modulgraph. Dazu passt die Regel-ID des Modulgraphs nicht zu `SPEC-076`: Befunde nach a) tragen die Regel-ID nach `SPEC-279` Nr. 3, der Modulgraph meldet `SPEC-061`, und Nr. 3 hat keine Regel für Kern → Typmodul. Dieselbe Klasse betrifft nach der Nachschau (Probe H) Connector → Typmodul; nicht nachgefahren. | `SPEC-082` (`ARCH-NEG-09`), `SPEC-076` a) und Schlusssatz, `SPEC-121` Nr. 4; Plan §6 letztes Risiko; [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) §Konsequenzen | `.a-check.yml` · `iam-types: {globs: ["iam/types/**"], role: app}` (Z. 32) ohne Kante vom Kern; `Regeln.kt` `hexRegelDerKante` (Z. 58 ff.) ohne Fall Kern → Deklaration, `regelDerKante` (Z. 34 ff.) endet in `SPEC-061` | Probe P6: Exit 2 mit `ERROR a-check: Befund ohne Zuordnung … wrong-direction: kern -> iam-types` und `FAIL SPEC-061`. Der Bericht trägt für den Import keine Regel-ID, für einen Werkzeugfehler gibt es keinen Ausnahmeweg, und der Ausgang „weiter offen“ in §6 deckt den Fall dem Wortlaut nach nicht. Rot ist das Gate dennoch, nie Grün |
| V-3 | LOW | Eine Ausnahme für `HEX-02` in einem IAM-Fachmodul ist Exit 2 (Probe P5d). Plan §3 Z. 126 und der Kopf von `ausnahmen.txt` sagen „für `HEX-02` im Kern“, der Code prüft „im Hexagon“, und die Meldung sagt „Kernabhaengigkeit“. `SPEC-076` b) verbietet eine Ausnahme, die eine „fachliche Kernabhängigkeit“ legitimiert; `SPEC-279` Nr. 5 lässt Ausnahmen für jede `HEX-nn`-Regel nach `SPEC-080` zu. Das Gate ist hier schärfer als Plan und Spezifikation, und der Kopfkommentar beschreibt nicht, was der Code tut (`AGENTS.md` §3.7). | `SPEC-076` b), `SPEC-279` Nr. 5, `SPEC-080`; Plan §3 Z. 125 f. | `build-logic/…/architecture/Konfiguration.kt` Z. 59 · `f[1] == "HEX-02" && rolle.rolle.hexagon`; `tools/repo/architecture/ausnahmen.txt` Z. 4 | Eine begründete, befristete Ausnahme für Technik in einem Fachmodul, die `SPEC-080` zulässt, macht das Gate zum Werkzeugfehler statt sie zu decken |
| V-4 | LOW | Bestätigt (Blick auf den Nachtrag, erstes LOW): Im Import und im Bytecode trifft die Klasse „Exporter der Anbieter“ (Besitzer `keiner`) nur die neun genannten Pakete `io.micrometer.<anbieter>.`. Jede andere Registry, etwa CloudWatch, Stackdriver, Azure Monitor oder Graphite, und die OTLP-Registry, deren Paket `io.micrometer.registry.otlp` ist, nicht das gelistete `io.micrometer.otlp.`, fällt unter `micrometer` mit Besitzer Starter und Micronaut. Im Modulgraph trifft dagegen das Präfix `io.micrometer:micrometer-registry-` jede Registry. Im Hexagon entsteht keine Lücke (jedes `io.micrometer.` ist dort `HEX-02`); in den beiden Integrationen bleibt ein solcher Import still, braucht aber die Koordinate, die der Modulgraph abweist. | `SPEC-076` c); Sensor §Grenze Nr. 3 | `tools/repo/architecture/technik.txt` Z. 37 f.; `.a-check.yml` Z. 186–205; `Konfiguration.kt` `technikFuerPaket` | Paketnamen nach Micrometer, nicht im lokalen Gradle-Cache belegt (dort liegt kein Micrometer). Kommt eine Registry transitiv in eine Integration, meldet sie nur der Modulgraph nicht und der Import nicht |
| V-5 | LOW | Bestätigt (zweites LOW): Die OTLP-Registry von Micrometer steht in der Verbotsliste der Anbieter-Exporter (Koordinate über `io.micrometer:micrometer-registry-`, Paket `io.micrometer.otlp.`, Besitzer `keiner`). OTLP ist kein Anbieter-Exporter, sondern der Weg, den `SPEC-076` c) und [LH-RB-03](../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp) vorgeben; verboten ist sie damit auch im OTLP-Adapter selbst. Gleiche Klasse wie N3 der Nachschau. | `SPEC-076` c), [LH-RB-03](../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp); `technik.txt` Kopf („Exporter der Anbieter“) | `tools/repo/architecture/technik.txt` Z. 37 | Probe P4a: Exit 1, `HEX-04 blf-observability-otel … io.micrometer:micrometer-registry-otlp`. Rot mit Regel-ID; der Ausweg ist eine Ausnahme nach `SPEC-080` |
| V-6 | INFO | `ARCH-NEG-18`: Antwort auf N5 im Abschnitt darüber. Der Import im Fixture ist wirkungslos (N5a), gemeldet wird die Projektkante. Zuständig: Planner, ob `SPEC-082` die Fixture als Abhängigkeit fasst oder das Fixture den Grund nennt. | `SPEC-082`, `SPEC-076` e) | `tools/repo/architecture/fixtures/ARCH-NEG-18/` | — |
| V-7 | LOW | Für den Nachtrag nach der Nachschau (`743b503`, `a545992`, `fb9b4d2`, `ef773df`: Spezifikation `SPEC-279` Nr. 5, Erkennung an der Grenze im Bytecode, Typmodule, Technik-Liste) liegt kein Review-Report vor; der kurze Blick darauf hinterließ keine Datei. Die Rot-Belege oben decken die Funktion, ein Review ersetzen sie nicht. | DoD §2 „Review durchgeführt“ | `docs/reviews/` | Ob eine Nachschau nötig ist, entscheidet der Planner vor der Closure |
| V-8 | LOW | Plan §3 N2 und Sensor Z. 24 sagen, ein Typmodul hänge im Bytecode allein an Annotationen aus `blf-api`, der Kotlin-Standardbibliothek und den JDK-Datentypen nach `SPEC-254`, „jede andere Klassenkante ist ein Befund“. Der Prüfer lässt das ganze Paket `java.lang.` durch, also auch `java.lang.reflect.*`, `Thread`, `ProcessBuilder`; `SPEC-254` führt aus `java.lang` nur die Wrapper von `String`, `Long`, `Int`, `Short`, `Boolean` und Enums. `ARCH-NEG-12` liegt nach §1 außerhalb; die Zusage aus N2 steht aber in §3. Weiteres Auftreten von `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`. | `SPEC-076` d), `SPEC-254`; Plan §3 N2 | `build-logic/…/architecture/Bytecode.kt` Z. 134 · `listOf("kotlin.", "java.lang.", "org.jetbrains.annotations.")` | Probe P7: Exit 0 |
| V-9 | INFO | Plan §3 legt `SPEC-279` Nr. 2 c) (Paket der zweiten Rolle in einem Modul ohne sie) in den Bytecode; der Code prüft es im Quelltext (`PAKET-OHNE-ZWEITE-ROLLE`, `source: quelltext`). Die Sensor-Beschreibung sagt es richtig. Abweichung ohne Wirkung. | Plan §3 „Bytecode“ | `Vorpruefung.kt` `quelltext()` | — |
| V-10 | INFO | Ein Befund `HEX-05` an der Grenze nennt im Bericht Modul und Datei der Schnittstelle und als `dependency` ihren Namen; die nutzende Klasse steht allein in `message`. `SPEC-075` verlangt „verletzte Abhängigkeit“; die Kante Nutzer → Schnittstelle ist so nur aus dem Freitext lesbar. | `SPEC-075`, `SPEC-081` | `Bytecode.kt` Z. 68 f. | Eine Ausnahme nach `SPEC-080` kann nur auf Modul und Pfad der Schnittstelle zielen, nicht auf den Nutzer |

Offen aus Review und Nachschau, nicht Gegenstand dieser Verifikation und unverändert: F-7 (GNU-Fähigkeiten nicht im
Inventar), F-8 (`SPEC-280` ohne `ARCH-NEG-21` und `-22`, `spec/specification.md` Z. 6574 ff. nennen sie, die Zeilen in
`SPEC-280` nicht), F-9 (`SPEC-061` und `SPEC-080` als Regel-ID nur im Prüfaufbau), F-10 (Ablauf ohne Obergrenze, keine
Fixture für eine unvollständige und eine scope-fremde Ausnahme), F-12.

## Plan gegen Code

| Plan §3 | Code | Stand |
|---|---|---|
| Rollen an einer Stelle, Abgleich mit `settings.gradle.kts`, Verzeichnis und `SPEC-279` Nr. 2; Exit 2 bei Abweichung | `rollen.txt`, `verzeichnisse.txt`; `Vorpruefung.pruefaufbau()`; Fixtures `OHNE-ROLLE`, `VERZEICHNIS-AUSSERHALB` | konform |
| Modulgraph: Zyklen, Matrix, Fremdkoordinaten je Rolle; Regel-ID aus Rollen beider Enden, sonst Adresse der Festlegung | `Vorpruefung.modulgraph()`, `Regeln.regelDerKante`; P3, P4c | konform; Rand V-2 |
| a-check: Schichten je Rolle und Paket, Pin, `a-check-verify`; Überführung allein auf HEX, ohne Zuordnung Exit 2 | `.a-check.yml`, `a-check.mk` (Digest), `Vorpruefung.zuordnen` Z. 221 ff.; `A-CHECK-KONFIGURATION`, P6, M-G1 | konform zu [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 1 bis 4 |
| Bytecode: Kanten je Paket, Technik, `HEX-05` für Adapter-Schnittstellen und an der Nutzung an der Grenze, `SPEC-279` Nr. 2 c); nur nach Vorprüfung ohne Befund | `Bytecode.kt`; `ArchitectureCheck.einrichten` (`bytecodeAktiv = offen == 0`) | konform; Nr. 2 c) im Quelltext (V-9) |
| Ausnahmen nach `SPEC-080`: abgelaufen Exit 1 mit `exceptionId`; unvollständig, scope-fremd, `HEX-02` im Kern Exit 2 | `Konfiguration.ausnahmen`, `Bericht.ausnahmenAnwenden`; P5a bis P5d | konform, aber schärfer: `HEX-02` im ganzen Hexagon (V-3) |
| Bericht JSON und JUnit XML, Prüfmenge, leerer Modulsatz Exit 2 | `Bericht.kt`; `"scope"` mit Modulen, Kanten, Quelldateien, a-check-Befunden, Ports, Bytecode, Klassen | konform |
| Ablauf und Fixtures, Gegenprobe mit gültiger Ausnahme | `architecture-check.sh`, `architecture-fixtures.sh`; 41 Fixtures | konform |
| Targets in `repo.mk`, Zeilen in §Sensors, `a-check-fetch` über `.viper.sh` | `repo.mk` Z. 65–78; `.viper.sh` Z. 156; `harness/README.md` Z. 69–71, 79 | konform |
| Nachtrag F-1, F-2, F-4, F-6, F-5 (Grenze) | wie Nachschau; F-4 ohne Wechsel des Inhalts von `ARCH-NEG-08` | konform bis auf V-1 |
| Folgepflichten [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 7 und [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md): `SPEC-279` Nr. 5, Bytecode-Zweig, Fixtures, Grenze Nr. 4, `.a-check.yml` unverändert | `743b503` (Spezifikation, eigener Commit), `Bytecode.kt` Z. 53–71, Fixtures `ARCH-NEG-17-domain`, `HEX05-GRENZE-KOMPOSITION`, `HEX05-GRENZE-DOMAIN`, drei Gegenproben; Sensor Grenze Nr. 4 | konform; P1, P2a, P2b, M-G2 |
| Nachschau N2, N3, N4 | `TYPMODUL-JDK`, `GEGENPROBE-TYPMODUL`; `org.xerial:sqlite-jdbc`, `GEGENPROBE-MICROMETER-STARTER`, `GEGENPROBE-SNAPPY`; `HEX-05-ADAPTER-SCHNITTSTELLE-KERN` | konform; Rand von N2: V-8; Rand von N3: V-4, V-5 |
| Out-of-Scope §1 | kein `ARCH-NEG-03`, `-04`, `-07`, `-11`, `-12`, `-19`, `-20`, kein `module-boundary-check`, kein Suppression-Gate, `HEX-06` und `SPEC-279` Nr. 2 d) als „nicht geprüft“ benannt | konform |

**Ausgänge in §6 (F-3, F-5, F-11, N1) gegen die ADRs:**

- F-3: [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 1 bis 4 tragen ihn.
  Der Code entspricht ihnen (Kern `app`, Port-Module `port`, Kanten nach innen, Regel-ID aus den Rollen, Regelname nur
  als Mitglied der Menge; ARCH-NEG-09 meldet a-check als `wrong-direction`, das Gate als `HEX-05`).
- F-5 und F-11: [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 7 und ihre Folgepflichten tragen
  sie; der Code entspricht ihnen (P1, P2a, P2b, Fixtures). „Setzt keinen Anwendungsfall um“ prüft nichts, wie die ADR
  es als Negativ akzeptiert.
- „Entfallen“ setzt die Annahme beider ADRs voraus; beide sind `Proposed`. Bis dahin gilt
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) (Accepted) mit der Rolle `domain` für den
  Kern im Wortlaut, und der Code weicht davon ab. Wird eine der beiden nicht angenommen, ist der Ausgang „weiter
  offen“. Offen bis Closure.
- N1: Der Ausgang „weiter offen“ mit Trigger (`ARCH-NEG-12`) entspricht dem ersten Re-Evaluierungs-Trigger von
  [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md). Er deckt die Quellseite;
  Kern → Typmodul (Nachschau Probe G, hier P6) und Connector → Typmodul (Probe H) deckt er nicht (V-2).

## Entscheidungs-Konformität

| Entscheidung bzw. Regel | Ergebnis |
|---|---|
| [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) (Accepted), soweit nicht durch [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) abgelöst | gehalten: drei Prüfer in einem Gate und einem Bericht; Regel-ID eines a-check-Befunds allein `HEX-01` bis `HEX-05`, ohne Zuordnung Werkzeugfehler (P6, M-G1); a-check-Exit 1 Befund, Exit 2 Werkzeugfehler (`A-CHECK-KONFIGURATION`), Docker-Exit 125 bis 127 und fehlender Bericht Exit 2 (`architecture-check.sh` Z. 30–42); a-check per Digest, `--network none`, nur lesend; keine Unterdrückung in `.a-check.yml` (`exclude` nennt nur Build, Tests, Test-Fixtures und Werkzeugbäume); Ausnahmen allein über `ausnahmen.txt`; jede Negativfixture mit ihrer Regel-ID im Bericht. Die abgelösten Teile (Rolle `domain`, Regel-ID aus dem Regelnamen) folgen [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), die `Proposed` ist (siehe oben). ADR-Datei unverändert |
| [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 1 bis 4 und Fitness Function | gehalten: Rollen in `.a-check.yml` Z. 26–46, Kanten Z. 47–120, keine Rolle `domain`; Fitness-Zeilen nachgefahren: `ARCH-NEG-09` `wrong-direction` → `HEX-05`, `ARCH-NEG-06` (derselbe Import wie `-14`) `app-impurity` → `HEX-01`, `-15` `HEX-03`, `-16` `HEX-04`, `A-CHECK-KONFIGURATION` Exit 2. Folgepflicht „mit der Annahme“ (Zeiger in `.a-check.yml` Z. 1 und `harness/README.md` Z. 70, Vermerk im ADR-Index bei 0014) offen bis zur Annahme |
| [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 7 a) und b), Folgepflichten, Fitness Function | gehalten: Name in jedem Modul außer den Port-Modulen (`Vorpruefung.kt` `quelltext()`, `ARCH-NEG-17` in Kern, Adapter, Domain-Modell); Nutzung an der Grenze durch Adapter, Paket der zweiten Rolle, Werkzeug, Komposition (`Bytecode.kt` Z. 131), im Domain-Modell allein die Implementierung (Z. 64); Typverweis und Vertrag zwischen Fachmodulen ohne Befund; `ARCH-NEG-21` `SPEC-076.g`, `ARCH-NEG-22` `HEX-04` |
| [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) (Accepted) | gehalten: Rolle je Modul aus einer Tabelle; a-check per Digest, ArchUnit 1.5.1 in `gradle/libs.versions.toml` mit Prüfsummen |
| `AGENTS.md` §3.2 Suppression | gehalten: kein `@Suppress`, `@SuppressWarnings` oder Linter-Abschaltung in `build-logic/…/architecture/`, Skripten, Tabellen und Fixtures |
| §3.5 Accepted-ADRs | gehalten: `git diff 517242e ef773df` berührt keine Accepted-ADR; geändert sind allein [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) (Proposed) und neu [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), dazu ihre Zeile im Index |
| §3.6 Gates nicht ohne ADR lockern | gehalten: Das Gate entsteht mit diesem Slice; die Lücke der Nachschau N2 ist geschlossen (`TYPMODUL-JDK`, Exit 1). Was es heute nicht prüft, ist benannt (Sensor §Grenze, §Sensors „Nicht behauptet“), außer V-2 und V-8 |
| §3.7 Kommentare | gehalten bis auf V-3 (`ausnahmen.txt` Z. 4 sagt Kern, der Code Hexagon) und den Satz in `.a-check.yml` Z. 6, den V-2 am Rand widerlegt; übrige Kommentare im Indikativ, Klassen Zusage, Kopplung, Grenze |
| §3.4, Decken-Regel der Spec | gehalten: Der Diff an `spec/` nennt keine ADR, keinen Slice, keine Welle, keinen Commit, auch nicht in der Historie |
| Kennungen in Commits | gehalten: jeder Commit des Slice nennt `slice-004`, der ADR-Commit `60ff7c8` [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) |

## Sensoren

Alle Läufe im Arbeitsbaum `verif-004`. Auf dem Rechner lief zugleich `make gates` eines anderen Arbeitsbaums
(`slice-036`); die Laufzeiten sind deshalb keine Messung.

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `make gates` (Stand `ef773df`, sauber) | 0 | `environment-check: grün — 5/5` und `15/15`; `baseline-verify: v7.0.0 OK — 55 Dateien`; `d-check: 276 Datei(en) geprüft, 0 Befund(e)`; Build `82 actionable tasks: 82 executed`, `BUILD SUCCESSFUL`; `compose-pin-check: 5 Image-Zeile(n) geprueft`; `architecture-check: Pruefmenge {modules=44, edges=197, sourceFiles=18, aCheckFindings=0, ports=45, bytecode=RUN, classes=100}`, `Exit 0`; `architecture-fixtures: 41 Fixture(s), alle wie erwartet`; 22 min 23 s |
| `make architecture-check` | 0 | dieselbe Prüfmenge; JSON `"status": "PASS"`, `"results": []`; JUnit `tests="11" failures="0" errors="0"` |
| `make architecture-fixtures` | 0 | `architecture-fixtures: 41 Fixture(s), alle wie erwartet` (41 × `OK`: 30 mit Exit 1, 8 Gegenproben mit Exit 0, 3 Prüfaufbau mit Exit 2); 16 min 43 s |
| `tools/repo/architecture-check.sh <kopie>` je Probe P1 bis P7, N5a, N5b, FX-06, FX-09, FX-18 | wie Tabelle Rot-Belege | Berichte (JSON, XML) gelesen |
| `tools/repo/architecture-fixtures.sh ARCH-NEG-09 GEGENPROBE-DOMAIN-AUFRUF HEX05-GRENZE-DOMAIN` im Klon mit M-G1, M-G2 | 1 | zwei `ABWEICHUNG`, ein `OK` (Tabelle Rot-Belege) |
| `make docs-check` mit diesem Bericht | 0 | `d-check: 277 Datei(en) geprüft, 0 Befund(e)` |

## Nicht geprüft

- Connector → Typmodul (Nachschau Probe H) nicht nachgefahren; V-2 stützt sich dort auf die Nachschau.
- Paketnamen der Micrometer-Registries (V-4) nicht am Artefakt belegt; im Gradle-Cache liegt kein Micrometer.
- Lauf auf einem Rechner ohne GNU-Werkzeuge (F-7); ein Paket der zweiten Rolle über eine transitive `api`-Kante.
- Bytecode-Kanten aus `inline`-Funktionen anderer Module und Schnittstellen, die eine Klasse nur über eine abstrakte
  Oberklasse implementiert (`rawInterfaces` liest allein die direkten).
- Java-Quellen mit `static interface` (die Namensprüfung kennt `static` nicht als Modifizierer); es gibt heute keine
  Java-Quelle.
- Die Konformität der ADRs selbst, siehe Vorbehalt.

## An den Architect (unbewertet)

- [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 2 sagt „So hat jeder
  a-check-Befund eine HEX-Regel“. Mit der Konfiguration nach Nr. 1 und 2 meldet a-check den Import eines Typmoduls im
  Kern als `wrong-direction: kern -> iam-types` ohne HEX-Regel (P6). Nr. 1 nennt die Rolle der Typmodule und des
  Testkits nicht; die Konsequenz zum Werkzeugfehler nennt nur die Quellseite (V-2).

## Übergabe

An den Planner: V-1 und V-2 brauchen vor der Closure einen Ausgang. V-1 ist eine Zuordnung (Inhalt von `ARCH-NEG-08`
nach `SPEC-082`, OTLP-Fall als eigene Fixture); V-2 berührt den Ausgang von N1 in §6 und die Regel-ID nach
`SPEC-076` a). Über V-7 (Nachschau des Nachtrags) entscheidet der Planner; V-3, V-4, V-5, V-8 sind LOW, V-6, V-9, V-10
INFO. Die Annahme von [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) und
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) ist Voraussetzung des Ausgangs
„entfallen“ in §6. Die Closure-Pflichten in §2 sind offen bis Closure.

## Nachtrag (7dcfd80)

**Gegenstand:** die Korrekturen nach diesem Bericht, `fcd4ec7`, `6a73595` (V-1, V-3, V-4, V-5, V-8), der Nachzug von
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) (`5dcd890`, weiter
`Proposed`) für V-2 und seine Folgepflichten `d7214d1`, `1602a15`, `7dcfd80`; dazu `812d13b` (Nachtrag-Report des
Reviews). Geprüft auf dem Zweig `verif-004b`, Stand `origin/main` `7dcfd80`.

**Vorbehalt:** Den Nachzug von
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) schrieb nach seinem Kopf ein
Architect-Lauf auf der Maschine, die auch das Review von `slice-004` geführt hat; diese Verifikation lief auf einer
anderen. Geprüft ist wieder die Konformität des Codes mit der ADR, nicht die ADR.

**Vorgehen:** Jede Probe in einer Kopie des Arbeitsbaums im Scratchpad wie oben (P-Proben), die Prüfer-Mutationen in
einem lokalen Klon von `7dcfd80`, gefahren mit `architecture-fixtures.sh` dort. Der Arbeitsbaum `verif-004b` blieb
unverändert. Kein voller `make gates`; für die Urteile genügten `make architecture-check`, `make architecture-fixtures`
und die Proben.

### Urteil je Befund

| Befund | Urteil | Beleg |
|---|---|---|
| V-1 `ARCH-NEG-08` | behoben, bestätigt | Fixture führt `io.micrometer:micrometer-registry-datadog` in `open-iam-identity` ein (`SPEC-082`). Eigene Proben: `micrometer-registry-prometheus` in `open-iam-access` Exit 1, `HEX-02 … io.micrometer:micrometer-registry-prometheus`; der OTLP-Exporter im selben Fachmodul bleibt `HEX-02` (Telemetrie-Client im Hexagon) |
| V-2 Kanten in ein Typmodul | behoben, bestätigt gegen [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) Nr. 2 und 3 und `SPEC-279` Nr. 5 | Kern mit Projektkante und Import (`blf-security` → `open-iam-access-types`): Exit 1, zweimal `HEX-05 blf-security` (Modulgraph und a-check, `wrong-direction: kern -> iam-types`). Kern nur mit Import (Form von `ARCH-NEG-09`): Exit 1, einmal `HEX-05` aus a-check. Port-Modul `blf-api` → `open-iam-provisioning-types`: zweimal `HEX-05`, dazu Zyklus `HEX-01` (das Typmodul hängt an `blf-api`). Connector (`open-iam-connector-keycloak` → `open-iam-access-types`): Exit 1, allein `HEX-04` aus dem Modulgraph, `aCheckFindings=0`. Fachmodul (`open-iam-access` → `open-iam-access-types`): Exit 1, allein `SPEC-061`, `aCheckFindings=0`. `.a-check.yml` führt 17 Kanten nach `iam-types`, aus jeder Schicht außer `kern-port`, `kern-domain`, `kern`; Kopfkommentar nennt sie. Mutationen MG-3, MG-4 unten |
| V-3 Ausnahme für `HEX-02` | behoben, bestätigt | MySQL-Treiber in `open-iam-governance` mit Ausnahme für `HEX-02`: Exit 0, `PASS … exceptionId=AUS-980`. Ausnahme für `HEX-02` in `blf-api`: Exit 2 („im Kern“). Ausnahme in `open-iam-api`: angenommen, Exit 0. Kopf von `ausnahmen.txt` und Meldung sagen jetzt beide „im Kern“, der Code prüft `Rolle.KERN`. Mutation MG-6 |
| V-4 Micrometer im Import | behoben, bestätigt | Import `io.micrometer.azuremonitor.AzureMonitorMeterRegistry` im Starter ohne Koordinate: Exit 1, `HEX-03`, a-check `tech-leak: Tech io.micrometer außerhalb referenzanwendung/`. Koordinate `micrometer-registry-cloudwatch2` in `blf-micronaut`: Exit 1, `HEX-03`. Import und Koordinate tragen jetzt dieselbe Regel. Rand: W-1 |
| V-5 OTLP-Registry | behoben, bestätigt | `runtimeOnly("io.micrometer:micrometer-registry-otlp")` im OTLP-Adapter: Exit 0. Dieselbe Koordinate im Starter: `HEX-03`; Import `io.micrometer.registry.otlp.OtlpMeterRegistry` im Starter: `HEX-03` (a-check `tech-leak … außerhalb blf/adapters/driven/blf-observability-otel`). Der Export über OTLP bleibt dem OTLP-Adapter, wie `SPEC-076` c) es sagt |
| V-6 `ARCH-NEG-18` | offen beim Planner, unverändert | Probe ohne den Import aus `baum/`: dieselben zwei Zeilen (`SPEC-076.e`, Zyklus `HEX-01`). `SPEC-082` fasst die Fixture weiter als Import; INFO, kein Hindernis der Closure |
| V-7 Review des Nachtrags | teilweise behoben | `docs/reviews/2026-12-01-slice-004-nachtrag.md` deckt `bfc5348` bis `ef773df`, als Lesen ohne Proben. Für die Korrekturen nach diesem Bericht (`6a73595` bis `7dcfd80`) liegt kein Review vor (W-2) |
| V-8 `java.lang` im Typmodul | behoben, bestätigt | Datenklasse in `open-iam-identity-types` mit `java.lang.reflect.Method?` und `java.lang.ClassLoader?`: Exit 1, je `SPEC-076.d`. Gegenprobe ohne Fehlbefund: Datenklasse mit `UUID`, `String`, `Long`, `Int?`, `Short`, `Boolean`, `BigDecimal`, `LocalDate`, `Instant?`, `enum class`, `List<String>` mit Vorgabe `emptyList()`, `List<Long>`, dazu ein `@JvmRecord`: Exit 0, Bytecode gelaufen. Mutation MG-5 |
| V-9, V-10 | unverändert, INFO | nicht angefasst, nicht nötig für die Closure |

### Prüfer-Mutationen (Klon, je Fixture aus dem richtigen Grund)

| ID | Mutation | Ergebnis |
|---|---|---|
| MG-3 | `hexRegelDerKante`: `ziel == Rolle.DEKLARATION` aus dem Fall `HEX-05` entfernt | `ABWEICHUNG ARCH-NEG-09-typmodul: Exit 2`, „Befund ohne Zuordnung … wrong-direction: kern -> iam-types“; die Zeile des Modulgraphs bleibt `HEX-05` |
| MG-4 | `.a-check.yml`: Kante `{from: iam-driven, to: iam-types}` entfernt | `ABWEICHUNG TYPMODUL-ALS-ZIEL: Exit 2`, „Befund ohne Zuordnung … iam-driven -> iam-types“ |
| MG-5 | `TYPMODUL_ERLAUBT` wieder mit `java.lang.` | `ABWEICHUNG TYPMODUL-JAVA-LANG: Exit 0, erwartet 1` |
| MG-6 | Ungültigkeit der Ausnahme für `HEX-02` wieder für das ganze Hexagon | `ABWEICHUNG GEGENPROBE-AUSNAHME-HEX02-ANWENDUNG: Exit 2, erwartet 0` |
| Kontrolle | — | `OK ARCH-NEG-09 (Exit 1)` im selben Lauf |

### §6 gegen ADR-0067 und ADR-0068

Inhaltlich führt §6 die Ausgänge jetzt so, wie die ADRs sie tragen: F-3 nach
[ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md), F-5 und F-11 nach
[ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 7, beide als `Proposed` benannt; N1 auf die
Quellseite begrenzt, mit den drei ersten Triggern der ADR (`ARCH-NEG-12`, Kante aus `kanten.txt` in ein Typmodul,
Deklaration außerhalb der IAM-Module); V-2 nach Nr. 2 und 3 mit beiden Fixtures. Der Ausgang „entfallen“ hängt nicht
mehr unausgesprochen an der Annahme. Die Form ist noch keiner der drei Ausgänge: „entschieden … Entfällt mit deren
Annahme“ und „geschlossen mit der Annahme der ADR“ sind bedingt (W-3). Offen bis Closure.

### Neue Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| W-1 | LOW | Plan §3 (Verifikation, V-4/V-5) zählt `tracing` zu den produktneutralen Teilen von Micrometer, die den Integrationen und dem OTLP-Adapter gehören. `technik.txt` und `.a-check.yml` führen `micrometer-tracing` und `io.micrometer.tracing.` nicht; damit fällt die Fassade unter „Exporter eines Anbieters“ (Besitzer `keiner`). Sensor §Grenze Nr. 3 nennt die Klasse solcher Fehlbefunde allgemein, nicht diesen Fall. | Plan §3 „Verifikation von `slice-004`“; `SPEC-076` c) | `tools/repo/architecture/technik.txt` · Zeile `micrometer`; `.a-check.yml` Z. 203–210 | Probe: `io.micrometer:micrometer-tracing` im Starter Exit 1, `HEX-03`. Rot mit Regel-ID, Ausweg Ausnahme; Plan und Prüfer sagen Verschiedenes |
| W-2 | LOW | Für `6a73595` bis `7dcfd80` (Prüfer, Konfiguration, Spezifikation, ADR-Nachzug) liegt kein Review-Report vor. Der Nachtrag-Report `812d13b` heißt im Commit „zu den Korrekturen nach Nachschau und Verifikation“, sein Gegenstand endet aber bei `ef773df`. | DoD §2 „Review durchgeführt“ | `docs/reviews/2026-12-01-slice-004-nachtrag.md` · „Gegenstand“ | Die Proben hier belegen die Funktion, ein Review ersetzen sie nicht; ob eine Runde nötig ist, entscheidet der Planner |
| W-3 | INFO | §6 führt für F-3/F-5/F-11 und V-2 bedingte Ausgänge („entschieden … Entfällt mit deren Annahme“, „geschlossen mit der Annahme“). Die Closure verlangt je Risiko einen von drei Ausgängen; vor `done/` wird daraus „entfallen“ (nach Annahme beider ADRs) oder „weiter offen“. | Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken; DoD §2 | Plan §6 | — |

### Sensoren

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `make architecture-check` (Stand `7dcfd80`, sauber) | 0 | `Pruefmenge {modules=44, edges=197, sourceFiles=18, aCheckFindings=0, ports=45, bytecode=RUN, classes=100}`; JUnit `tests="11" failures="0" errors="0"` |
| `make architecture-fixtures` | 0 | `architecture-fixtures: 48 Fixture(s), alle wie erwartet` (34 mit Exit 1, 10 Gegenproben mit Exit 0, 4 mit Exit 2) |
| `tools/repo/architecture-check.sh <kopie>` je Probe (19 Proben) | wie Tabelle Urteil | Konsolenzeilen und `a-check.out` gelesen |
| `tools/repo/architecture-fixtures.sh` im Klon mit MG-3 bis MG-6, fünf Fixtures | 1 | vier `ABWEICHUNG`, ein `OK` (Tabelle Prüfer-Mutationen) |
| `make docs-check` mit diesem Nachtrag | 0 | `d-check: 281 Datei(en) geprüft, 0 Befund(e)` |

### Nicht geprüft

- Voller `make gates` auf `7dcfd80`; `make test` mit dem geänderten Prüfer nicht gefahren (der Prüfer übersetzte in
  jedem Lauf von `architecture-check`).
- Kanten in ein Typmodul aus einem Driving Adapter, aus dem Testkit und aus einem Paket der zweiten Rolle eines
  Kern-Moduls; die Belege P2 der ADR nicht nachgefahren.
- Paketnamen weiterer Micrometer-Module am Artefakt (kein Micrometer im Gradle-Cache).
- Die ADRs selbst, siehe Vorbehalt.

### Übergabe

V-1, V-2, V-3, V-4, V-5 und V-8 sind behoben und bestätigt; die beiden MEDIUM sind damit erledigt, vorbehaltlich der
Annahme von [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md). An den Planner:
W-1 (Plan oder `technik.txt` angleichen), W-2 (Review der Korrekturen) und vor `done/` W-3; V-6 bleibt INFO. Die
Closure-Pflichten in §2 sind offen bis Closure.
