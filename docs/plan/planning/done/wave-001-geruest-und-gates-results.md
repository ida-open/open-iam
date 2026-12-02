# Welle wave-001-geruest-und-gates — Gerüst, Gates und Messung vor dem Bau — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-001-geruest-und-gates
**Abschluss:** 2026-12-02
**Verantwortlich:** Claude Code (Planner, open-iam-w1), Entscheidungen beim Operator

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- Das Modulgerüst nach der Modulmatrix mit `make test` auf jeder JDK ab dem Ziel, ohne Netz (`slice-003`;
  [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
  [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-RB-01](../../../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle)).
- `make gates` weist verbotene Abhängigkeiten ab: `make architecture-check` allein mit a-check und
  `make architecture-fixtures` mit neunzehn Beispielen (`slice-004`, umgebaut in `slice-047`;
  [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)).
- `make gates` weist Inline-Suppression ab und hält die vier SOLID-Schwellen: `make solid-check` und
  `make solid-fixtures` (`slice-005`;
  [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)). Der Bestand
  besteht über sieben befristete Ausnahmen `AUS-001` bis `AUS-007` (Ablauf 2027-03-31, Entscheidung des Operators,
  Option A); `slice-064` baut sie ab. Ab 2027-04-01 ist `make gates` rot, wenn sie noch stehen.
- Eingecheckte Stempel je Test-Task und Fixture-Satz mit rotierender Stichprobe (`slice-045`, `slice-046`;
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md)): Ein frischer Klon übernimmt 24 von 26 Einheiten.
- Gemessen vor dem Bau von Persistenz und Audit: Messberichte von `slice-001` (Skalierung und Audit-Kette im
  Prototyp) und `slice-036` (Latenzen mit 1.000.000 Objekten) unter `docs/plan/adr/belege/0023/`.
- Meilenstein M1 ist erreicht.

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Die Frage des Operators, ob ein Gate über das Ziel hinausschießt, und die Antwort als ADR
  ([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md)): Der Lauf der Beispiele fiel von rund
  zehn Minuten auf rund eine Sekunde; die Prüfung der Typmodule ist dabei herabgestuft, mit angenommenen Negativen
  ([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 7; `slice-047` §7, Zuordnung der 48
  Fixtures).
- Je Gate ein Satz negativer Beispiele mit erwarteter Befundmenge, gestempelt, und daneben ein ungestempelter Lauf
  seines Werkzeugs (`slice-005`, Antwort des Architects zu F-4).
- Billiger Risikotest vor dem Prototyp, jede Stufe reviewt (`slice-001`).

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- `slice-004` baute die Spezifikation des Architektur-Gates wörtlich, auch was kein Kriterium des Lastenhefts verlangt;
  `slice-047` baute es zurück (Drift-Log der Roadmap, 2026-12-01). Die Beobachtung steht 1× im Register
  (`BEO-ALL/spezifikation-ueber-das-lastenheft-gebaut`).
- Der Bestand war beim SOLID-Gate nicht leer (acht Befunde), und das Gate entstand zunächst außerhalb von
  `make gates`; die Entscheidung fiel mitten im Lauf. Konsequenz: Regel in der Slice-Planung (Lerneinträge unten).
- Die Welle wuchs um `slice-036`, `slice-045`, `slice-046` und `slice-047` (Drift-Log der Roadmap).
- Die Spec-Lücke aus `slice-036` blieb ohne Träger; erst diese Closure legte ihn an (`slice-070`, Steering-Loop unten).

## Closure-Kriterien der Welle (§3 der Welle-Datei)

| Kriterium | Ausgang |
|---|---|
| Alle Slices aus §4 in `done/` | erfüllt: `slice-001`, `slice-003`, `slice-004`, `slice-005`, `slice-036`, `slice-045`, `slice-046`, `slice-047`, je `Welle:` dieser Welle |
| Frischer Klon ohne Netz: `make gates` grün mit `make test`, `make architecture-check`, `make architecture-fixtures`, `make solid-check`; keines unter einem Carveout | erfüllt (Verifikation); `CO-002` bis `CO-008` nehmen kein Gate aus. Grenze: Das Netz war nicht abgeschaltet; ohne Netz laufen Gradle (`--offline`, Proxy auf einem geschlossenen Port) und a-check (Image lokal unter dem Digest, `make a-check-verify`) durch ihre Aufrufe |
| Zwei Klone gleichzeitig ohne Störung | erfüllt: beide Läufe Exit 0, je Arbeitsbaum danach ohne Änderung (Verifikation) |
| Messberichte von `slice-001` und `slice-036`; jede nicht haltende Zusage mit entschiedener Folge | erfüllt mit Lesart, s. unten |
| Closure-Notiz in `done/` | diese Datei |

**Lesart zum vierten Kriterium.** `slice-036`: keine gemessene Zusage hält nicht (Messbericht §7). `slice-001`: Im
Prototyp verfehlt die Quote von
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) bei rechterelevanten
Werten; für die übrigen ist sie nicht entschieden. Die Folge auf `main`: Die Messung am Code des Frameworks
(`slice-043`) hält die Quote; der Operator hat die Vorschläge 1 bis 5 aus `slice-043` angenommen (`589974b`), die
Zusage bleibt unverändert, und `slice-049` misst rechterelevante Werte mit gebautem Rechtezähler. Das ist eine
entschiedene Folge, aber keine der drei Formen, die das Kriterium nennt (ADR auf `Accepted`, geänderte Anforderung,
Carveout): Kein Gate ist rot, und am Code des Frameworks ist kein Verfehlen gemessen. Die Bestätigung dieser Lesart
liegt beim Operator (Punkte an den Operator, Nr. 1).

## Trigger-Audit

- **Carveouts:** `CO-002` bis `CO-008` — kein Auflösungs-Trigger eingetreten; jeder hängt an einem Folge-Slice in
  `open/` bzw. `in-progress/` (`slice-048`, `slice-052`, `slice-053`, `slice-051`, `slice-054`, `slice-056`,
  `slice-058` und die Folge-Slices in `CO-008`). Keiner nimmt ein Gate aus. `CO-001` ist mit `slice-047` aufgelöst.
- **Gates mit Reifestufen:** keine. Eine Frist trägt `make solid-check`: Die Ausnahmen `AUS-001` bis `AUS-007` laufen
  am 2027-03-31 ab, danach ist das Gate rot; Träger `slice-064`, dessen Start spätestens davor liegt.
- **Hard Rules:** `AGENTS.md` §3.1 nannte für die Versionen der Build-Werkzeuge kein Gate („bis dahin hält der
  Reviewer“); `make build-tools-verify` steht seit `slice-003` in `make gates`. Die Bedingung ist eingetreten, die
  Durchsetzung nennt jetzt das Gate (`4d16612`). §3.2 nennt `make solid-check` schon. §3.8: Auflösungs-Trigger nicht
  eingetreten ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Accepted). Die übrigen tragen
  „permanent“.
- **ADRs** — Auswahl wie in `wave-010-durchstich`: jede ADR, die in `Bezug` oder `Schärft` eine `LH-*` der Slices
  dieser Welle nennt, oder deren Trigger ein Ergebnis der Welle nennt. Das sind 33 ADRs, 12 davon Accepted:
  - [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md): Der Trigger „ein Werkzeug läuft mit den
    unterstützten Kotlin-Versionen nicht“ trat bei der Einführung ein: Die letzte stabile Version von Detekt (1.23.8)
    parst mit Kotlin 2.0.21. Geprüft und bestätigt: Detekt bleibt, gepinnt ist die Vorabversion `2.0.0-alpha.6`
    (Entscheidung des Operators, `slice-005` §3); keine Folge-ADR. Feststellung zu F-13 aus dem Review von
    `slice-005` (Antwort des Architects): Die ADR entscheidet die Regel `SOLID-ISP-01` und ihre Schwelle; welches der
    beiden gepinnten Werkzeuge im selben Gate sie misst, ist Umsetzung. Die Regel gilt unverändert, der Trigger ist
    nicht eingetreten, keine Folge-ADR. Grenze: Der Wortlaut der ADR (§Konsequenzen, Fitness Function) nennt Konsist,
    gebaut zählt Detekt (`TooManyFunctions`); die ADR ist Accepted und bleibt. Die übrigen Trigger: Jedes Beispiel löst
    seinen Befund aus (`make architecture-fixtures`, `make solid-fixtures`); Ausnahmen über zwei Releases gibt es
    nicht, es gibt kein Release.
  - [ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md): Die Messgröße des Triggers zum Lastenheft
    ist eingetreten: Lastenheft 0.93.0 (`80acba0`) ändert
    [LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) und
    [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung).
    Geprüft: Beide Messmethoden sind unverändert, allein der Ort der Durchsetzung ist neu benannt; nichts ist strenger
    gefasst. Bestätigt. Die übrigen Trigger nicht eingetreten: Pin von a-check `v0.24.0`, kein Befund braucht eine
    Ausnahme, kein Review fand eine Verletzung hinter einer akzeptierten Lücke, `THR-031` ist nicht höher eingestuft,
    `make architecture-check` braucht rund 1,2 s. Die Folgepflicht an den Security Owner zu `THR-031` ist fällig
    (Punkte an den Operator, Nr. 2).
  - [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): nicht eingetreten. Die Stichprobe fand in
    keinem Lauf eine Einheit ohne `PASS` (`slice-045` F-5; Verifikation unten); übernommen werden 24 von 26 Einheiten;
    `make gates` mit gültigen Stempeln braucht im Mittel der Welle unter 60 s (27 s bis 45,6 s, ein Lauf unter
    paralleler Last 64,1 s); kein Merge-Commit unter `stempel/` (`slice-045` V-9); kein CI-Runner, kein zweiter
    Mensch.
  - [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): nicht eingetreten. Der Pflichtlauf
    fand keinen Bruch; `slice-005` schloss als einziger Slice der Welle nach der Annahme der ADR, mit Beleg des
    Pflichtlaufs; die drei Targets brauchen zusammen 128 s.
  - [ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md): nicht eingetreten. Detekt und Konsist kamen
    mit Version und Prüfsumme; die Gates fanden auf drei Rechnern mit denselben Pins dasselbe Ergebnis. Die Herkunft
    der Prüfsummen fasst der Trigger nicht; sie ist jetzt eine Regel in `AGENTS.md` §3.1 (Steering-Loop unten).
  - [ADR-0001](../../adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../../adr/0008-generischer-framework-kern.md),
    [ADR-0067](../../adr/0067-port-module-und-domain-modelle.md),
    [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md): nicht eingetreten;
    `make architecture-check` meldet 0 Befunde, kein Port führt einen Framework- oder Adaptertyp, kein neuer Pin von
    a-check.
  - [ADR-0012](../../adr/0012-maven-modularisierung-bom-versionierung.md),
    [ADR-0057](../../adr/0057-laufzeitversionen-je-baustein.md),
    [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md): nicht eingetreten; es gibt kein Release,
    `blf-micronaut` ist nicht übersetzt, `make architecture-check` erfasst die Referenzanwendung.
  - [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
    [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md): Proposed; die Messberichte, auf die die Welle-Datei
    §5 sie warten ließ, liegen vor. Ihre Annahme steht am Start von `wave-002-ports`; eine Korrektur danach nur als
    Folge-ADR. Der Trigger der zweiten zur Serialisierung je Mandant bleibt offen bis `slice-049`, der der ersten zur
    Lastmessung ist für das Release-Gate scharf.
  - Die übrigen 19 ADRs der Menge sind Proposed; ihre Trigger nennen kein Ergebnis dieser Welle.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

- **AGENTS.md** ergänzt: Eine Target-Zeile oder Sensor-Beschreibung nennt eine Zahl aus dem Bestand nur, wenn ein Lauf
  sie hält.
  — liegt in `AGENTS.md §4 Quality Gates`.
  Auslöser: `BEO-ALL/bestandszahl-ohne-pruefung` (`slice-004`, `slice-005`, `slice-047` — 3×).
- **AGENTS.md** ergänzt: Eine neue Abhängigkeit nennt im Plan Version, Repository und geprüfte Signatur; Vorabversion
  oder ungeprüfte Herkunft entscheidet der Mensch vor dem Commit der Prüfsumme.
  — liegt in `AGENTS.md §3.1 Gepinnte Werkzeuge`.
  Auslöser: `BEO-ALL/pruefsummen-ohne-herkunftspruefung` (`slice-003`, `slice-005`, `slice-039` — 3×). Als Instruktion
  verkörpert; der Sensor wäre die Prüfung der Signaturen beim Schreiben der Prüfsummen und ist der Auflösungs-Trigger
  der Regel.
- **Implementer-Ablauf** ergänzt: Was die Closure-Notiz nicht selbst schließt, nennt seinen Träger als Kennung, sonst
  legt die Closure den Slice an.
  — liegt in `.claude/commands/implement-slice.md Schritt 24`.
  Auslöser: `BEO-ALL/uebergebener-befund-ohne-traeger` (`slice-017`, `slice-005`, `slice-036` — 3×; der dritte Beleg
  ist die Spec-Lücke von `slice-036`, gefunden bei dieser Closure).

**Weitere Lerneinträge der Closure — unter der Schwelle, auf Vorschlag der Slices:**

- **Planungs-Ablauf** geschärft: Baut ein Slice ein Gate über vorhandenen Code, misst der Plan den Bestand vorher, und
  §4 nennt die Entscheidung des Menschen über roten Bestand als Start-Bedingung.
  — liegt in `.claude/commands/plan-welle.md Schritt 6`.
  Auslöser: Lerneintrag von `slice-005`; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (1×) bleibt `offen`,
  ein weiteres Auftreten zeigt, dass die Regel nicht griff.
- **Benannte Spec-Lücke** (`slice-005` F-12): `SPEC-081` und `SPEC-111` nennen für dieselben JSON-Berichte zwei
  Feldmengen — offen, Träger `slice-069`;
  [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung).
- **Benannte Spec-Lücke** (`slice-036`): `SPEC-203` Nr. 1 führt den Rechtezähler nicht als serielle Grenze — offen,
  Träger `slice-070`; [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance).
- Nicht übernommen, weil 1× und ohne Entscheidung: die Vorschläge von `slice-047` (Festlegung der Spezifikation gegen
  das Lastenheft halten; Mutationen einer Fitness Function vor der Annahme proben), `slice-045` (Selbstprobe mit den
  Formen beider Bäume) und `slice-046` (eine Funktion für die Dateimenge von Hash und Lauf). Sie stehen im Register
  und warten auf den Sichtungs-Schritt der Planung.

## Was den Bestand überlebt hat

Neunzehn Slices in `open/` stammen von vor `wave-010-durchstich` und überstehen diese Closure unverändert:

- **Ausgänge offener Bedrohungen** (`slice-006` bis `slice-010`, `slice-018`): bestätigt. Jeder trägt den Ausgang
  *offen* einer Bedrohung des Registers; die Freigabeschwelle zum Release verlangt sie.
- **Spec-Lücken aus dem Spec-Review** (`slice-019` bis `slice-023`, `slice-028` bis `slice-030`, `slice-032`):
  bestätigt. Je ein Gegenstand der Spezifikation; keiner ist durch eine spätere Änderung entfallen (Stichprobe am Ziel
  je Slice nicht gefahren, Grenze).
- **Sicht** (`slice-024` bis `slice-027`): dieselbe Ursache, dieselbe Datei — Kandidat für einen Sammel-Slice. Nicht
  konsolidiert; die Entscheidung liegt beim Operator (Nr. 4).

## Punkte an den Operator

1. **Lesart des vierten Closure-Kriteriums** (oben): **Festgestellt, vom Operator bestätigt am 2026-12-02.** Ein
   entschiedener Folge-Slice für die nicht haltende Zusage aus `slice-001` genügt, auch wenn er keine der drei Formen
   des Kriteriums ist: Die Folge ist entschieden (`589974b`, `slice-049`), und eine Folge-ADR oder ein Carveout hätten
   heute keinen Gegenstand, weil am Code des Frameworks nichts verfehlt ist. M1 bleibt erreicht.
2. **Neubewertung von `THR-031`** durch den Security Owner
   ([ADR-0069](../../adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 7, fällig seit `slice-047`):
   **Entschieden am 2026-12-02.** Jetzt weder herabsetzen noch Risikoakzeptanz: `residualRisk` bleibt Hoch und `status`
   `OPEN`. Träger der Neubewertung ist `slice-074` (`open/`). Grund: Nach `SPEC-039` gleicht `residualRisk` dem
   inhärenten Risiko, solange `SEC-26` für den Commit keinen `PASS`-Report hat; `SEC-26` (b) (kein DDL aus der
   Anwendung) ist nicht gebaut, und ein Security-Report nach `SPEC-055` entsteht erst zum Release. Eine
   Risikoakzeptanz nach `SPEC-056` kann einen fehlenden Test nicht ersetzen und begänne ihre Frist ohne Not. Ein
   Eintrag ohne `reviewDate` blockiert die Release-Stufe (`SPEC-113`), ein `residualRisk` Hoch ohne Akzeptanz die
   Freigabe (`SPEC-202` Nr. 5); beides fängt `wave-008-release`.
3. **SOLID-Ausnahmen:** **Entschieden am 2026-12-02.** `AUS-001` bis `AUS-007` gelten bis 2027-03-31 (Option A); ab
   2027-04-01 ist `make gates` rot, solange sie stehen. `slice-064` (`open/`, wellenlos) steht nach den
   sicherheitsrelevanten Slices (`slice-054`, `slice-065`, `slice-066`, `slice-060`, `slice-048`, `slice-058`,
   `slice-051`, `slice-056`, `slice-050`) und vor der Sicht (`slice-076`), mit der Frist 2027-03-31; die Umplanung steht
   im Drift-Log der Roadmap.
4. **Sicht-Slices** `slice-024` bis `slice-027`: **Entschieden am 2026-12-02.** Zu einem Slice zusammengelegt:
   `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` (`open/`, wellenlos) mit drei Liefer-Punkten
   (Zustandsmaschinen und Abläufe, Weg der Telemetrie, Verlinkung der Kennungen); die zehn Liefer-Punkte der vier
   Slices gehen vollständig darin auf (Tabelle in §3 des neuen Slice). In den vier Slices trägt §7 die Zeile
   `Gegenstand:`, jedes Risiko hat seinen Ausgang; der Übergang nach `done/` steht aus, weil das Doku-Gate für einen
   Plan in `done/` mit Review-Zusage einen Bericht verlangt, der seine Nummer nennt
   ([ADR-0065](../../adr/0065-pruefung-der-review-zusagen.md)).

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*. Danach führt kein Eintrag mit drei oder mehr Belegen den Stand `offen`; die schon
verkörperten Einträge, die seither weitere Belege bekamen, verkörpert diese Closure nicht erneut.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

- `slice-064` (Bestand unter die Schwellen von `make solid-check`) — wellenlos, vor dem 2027-03-31.
- `slice-069` (Eine Feldmenge für die Berichte der Gates) — wellenlos, neu mit dieser Closure.
- `slice-070` (Rechtezähler im Bericht der Lastmessung) — wellenlos, neu mit dieser Closure.
- `slice-049` (Skalierungsmessung mit rechterelevanten Werten) — mit Startbedingung, aus `wave-010-durchstich`.

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

- Die acht Slices der Welle liegen in `done/`, je mit `Welle:` dieser Welle.
- Pflichtlauf nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b), je einmal
  auf einem frischen Klon von `18eff96` auf `main`, Rechner w1, Last 2,9 bis 3,7: `make durchstich` Exit 0 in 58,1 s,
  `make durchstich-keycloak` Exit 0 in 38,0 s, `make durchstich-ganzer-weg` Exit 0 in 32,4 s. Die Commits dieser
  Closure danach ändern allein Markdown und `archive.zip`; keines davon lesen die drei Targets.
- `make gates` gleichzeitig auf zwei frischen Klonen von `18eff96`: Exit 0 in 45,6 s und 64,1 s (Last am Ende 6,4).
  In beiden: `d-check` 491 Dateien, 0 Befunde; `make architecture-check` 0 Befunde; `make solid-check` 8 Befunde,
  0 `FAIL`, je mit `AUS-001` bis `AUS-007`; `fixtures-architecture-check` und `fixtures-solid-check` übernommen `PASS`;
  24 von 26 Einheiten übernommen, Stichprobe `test-blf-api-jdk25` und `test-blf-persistence-postgresql-jdk21` `PASS`;
  `stempel-check` gültig. Danach `git status` in beiden leer.
- Archiv: `make archive-welle` (mit einer `LH`-Kennung; der `commit-msg`-Hook nimmt `wave-*` nicht an) nahm die acht
  Slices der Welle, den Plan und 19 Review-Reports nach `done/wave-001-geruest-und-gates/archive.zip`; wellenlose Slices
  seit der letzten Closure gab es keine. Danach von Hand: Kurzfassungen der Reports und die zwei Umzugs-Stubs für
  `slice-001` und `slice-036` entfernt; die Verweise aus den Messberichten unter `docs/plan/adr/belege/0023/` zeigen auf
  die Kurzfassungen der Slices bzw. auf das Archiv, der Verweis in
  [ADR-0068](../../adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) auf das Archiv
  (Referenz-Nachzug); `Hervorgegangen:` der Kurzfassungen gegen das Register abgeglichen, dazu `slice-069` und
  `slice-070`.
- Drei Paarungen: (a) Anker — jeder Zielort mit `liegt in` trägt `seit wave-001-geruest-und-gates`; (b) Folge-Slice —
  `slice-049`, `slice-064`, `slice-069`, `slice-070` liegen als Dateien in `open/`; (c) Register — jede genannte
  Kennung ist ein Verzeichnis unter `observations/BEO-ALL/`, und jedes Verzeichnis dort trägt ein nicht leeres
  `evidence/`.

## Nachtrag

Nach dem Gegenlesen (`docs/reviews/2026-12-02-wave-001-results.md`; der Verweis verfällt mit dem Bericht):

- **Viertes Closure-Kriterium (F-1):** Die Lesart ist vom Operator am 2026-12-02 bestätigt (Punkt 1): Ein
  entschiedener Folge-Slice (`slice-049`) für die nicht haltende Zusage aus `slice-001` genügt, auch wenn er keine der
  drei Formen ist. Der Vorbehalt entfällt; M1 bleibt erreicht.
- **`THR-031` (F-2):** Die Neubewertung hat einen Träger mit Kennung: `slice-074` (`open/`, wellenlos), Start spätestens
  vor `wave-008-release`. Der Operator hat am 2026-12-02 entschieden (Punkt 2): jetzt nicht herabsetzen, keine
  Risikoakzeptanz; `residualRisk` Hoch, `status` `OPEN`.
- **Antwort zu F-13 aus dem Review von `slice-005` (F-3):** Sie steht in `harness/sensors/solid-check.md`, Abschnitt
  „Grenze“, mit dem Satz, dass die Regel `SOLID-ISP-01` in der Fassung von
  [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) bei Konsist steht und der Lauf sie mit Detekt
  zählt.
- **Beleg-Hash (F-4), Ortsangabe der Carveouts (F-5) und „ohne verlorene Prüfschärfe“ (F-7):** im Text berichtigt.
- **Netz (F-6):** bleibt als Grenze: Die Kriterien belegt der Aufruf (`--offline`, Image unter dem Digest), kein Lauf
  ohne Netz.
- **Vermerke A-1 bis A-3 aus `slice-045` (F-8):** Sie gelten für die nächste ADR, die
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) berührt; sie stehen im Archiv der Welle unter
  `slice-045-stempel-der-test-tasks.md` §7.
- **F-9 bis F-12:** ohne Änderung; die Befunde sind INFO bzw. gelten für das Register und die Auswahlregel.
- **Entscheidungen des Operators vom 2026-12-02** (Freigabe 07:36, „ok“ zu allen vier Punkten): (1) Lesart des vierten
  Closure-Kriteriums bestätigt, M1 bleibt erreicht; (2) `THR-031` weder herabgesetzt noch akzeptiert, `residualRisk`
  Hoch, `status` `OPEN`, Träger `slice-074`; (3) `slice-064` nach den sicherheitsrelevanten Slices und vor der Sicht,
  Frist 2027-03-31; (4) `slice-024` bis `slice-027` aufgegangen in
  `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie`.

### Nachtrag vom 2026-12-02 — Ausgänge der Risiken von `slice-001` und `make gates` am Stand der Closure

Nach der Nachverifikation von `slice-001` (`docs/reviews/2026-12-02-slice-001-verifikation.md`, F-1 und F-3; der
Verweis verfällt mit dem Bericht). Der Plan von `slice-001` liegt im Archiv und bleibt, wie er ist; die Ausgänge, die
gelten, sind diese:

| Risiko in §6 von `slice-001` | Ausgang, der gilt | Anker |
|---|---|---|
| 1: Serialisierung je Mandant drückt den Durchsatz der Mutationen unter den Zielwert | entfallen für den Zielwert der Mutation: Sie hält p95 14,3 ms gegen 500 ms ([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance), Messbericht von `slice-036` §7) | `slice-036` |
| 1, Quote: die Skalierung mit zwei Workern verfehlt den Schnitt bei rechterelevanten Werten | weiter offen: gemessen 1,23 gegen 1,6 nach [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung); die Messung nach dem Rechtezähler trägt `slice-049` | `slice-049` |
| 3: große Änderungen werden an der Aufwandsgrenze abgewiesen | weiter offen: nicht gemessen, entscheiden kann es der Pflichtfall POL-E2E-035 am Framework | `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (Stand `offen`) |
| 4: das Laden des Bestands dauert so lange, dass der Lauf nicht wiederholbar ist | entfallen: Der Bestand von 1.000.000 Objekten lud über die Ports in einem Lauf in 39 Minuten und trug Hauptlauf und Nachmessung; die 39 Minuten gelten für den ersten Stand, der abgelegte Stand ist nur mit 20.000 Objekten geladen | `slice-036` §6 und §7 |

Die Risiken 2 (entfallen) und 5 (weiter offen, `BEO-ALL/messaufbau-legt-offene-entscheidung-fest`) tragen, wie sie in
`slice-001` stehen. Wo §6 von `slice-001` „eingetreten“ nennt, gilt die Tabelle.

**`make gates` am Stand der Closure von `slice-001`:** Der Plan nennt keinen Lauf mit Commit. Der Beleg ist der
Pflichtlauf der Welle unter *Verifikation* oben: `make gates` Exit 0 auf zwei frischen Klonen von `18eff96`, das den
Stand des Slice enthält; ein Lauf allein für `slice-001` gibt es nicht und ist nicht nachholbar. Für Closures ab jetzt
verlangen den Lauf mit Commit `.claude/commands/implement-slice.md` Schritt 16 und 18; den Pflichtlauf der drei
Durchstich-Targets regelt [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3.
