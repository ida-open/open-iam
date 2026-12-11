# Review-Report: slice-382 — 2026-12-11 (Nachschau)

**Review-Art:** Design, Nachschau zum Review `docs/reviews/2026-12-11-slice-382-spec.md` (F-1 bis F-16):
Spezifikation gegen ADR, Lastenheft und unberührte Stellen; Prüffragen des Spec-Reviews nach MR-005 auf die
korrigierten Stellen angewandt.

**Gegenstand:** slice-382 · `git diff ff6e3f3aa..d5bdad27a` (Zweig `slice-382`, Korrektur in `7cc22b3f9`, Beleg des
Gate-Laufs in `d5bdad27a`): `spec/specification.md`, Slice-Plan

**Skill:** `.harness/skills/reviewer.md` @ Version 11 ·
**Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Erstes Review `docs/reviews/2026-12-11-slice-382-spec.md` ganz; slice-382 §2 (DoD-Zeile des Gate-Laufs), §3
  (Gewählte Form, Matrix, Weitere Stellen, Tabelle „Befunde des Reviews und ihr Ausgang“) und §6.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ganz, besonders Nr. 1 a) bis c), Nr. 2 b) und c),
  Nr. 4 a), §Übergang, §Konsequenzen, Fitness Function.
- [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) im Wortlaut (Anforderung und
  Messmethode).
- `SPEC-542` Anm. 10 Nr. 1 bis 11 ganz; die Stellen `SPEC-024`, `SPEC-054` (Tabelle und „Stufen vor dem Release“),
  `SPEC-088` (Tabelle und Absatz), `SPEC-111` (Satz unter der Matrix), `SPEC-136`, `SPEC-280` (Zeilen
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung)), `SPEC-307` (Tabelle, Absatz,
  `START-E2E`, `MSG-E2E`, `PRC-E2E-001`), `SPEC-299` Nr. 5, `SPEC-432` Nr. 7, `SPEC-050`, `SPEC-076`, `SPEC-081`
  (Absatz zu `OWN-ADAPTER`), `SPEC-513` Anm. 6 Satz 1 bis 3, 6 und 8, `SPEC-537` Anm. 8 Nr. 10, `SPEC-540` Anm. 9
  Nr. 1, Historie.
- Zur Prüfung der Aussagen gelesen: `tools/repo/compose-pin-check.sh`, `tools/repo/durchstich-schema.sh`,
  `gradle/jvm-targets.properties`, Namen unter `stempel/`, Build-Dateien von `blf-persistence-postgresql`,
  `blf-archive-postgresql`, `open-iam-connector-keycloak`, `blf-testing`, `open-iam-testing`, `open-iam-api`;
  Verzeichnisse `blf/core/`, `iam/application/`; Markdown-Dateien unter `blf/`, `iam/`, `build-logic/`, `gradle/`
  (keine); Berichte zu slice-328 auf „Anm. 10“.
- AGENTS.md §3.4, §3.7, §6 (Beleg mit Commit); MR-005; Skill §Spec-Review, MEDIUM „Wächter-Rand“, Regel „In diesem
  Repo“ (Klasse wiederkehrender Befunde, seit slice-330).

---

## Ausgang je Befund des ersten Reviews

| Befund | Ausgang | Begründung |
|---|---|---|
| F-1 | an den genannten Stellen geschlossen, Klasse offen | `START-E2E`, `MSG-E2E`, `LIB-E2E` und `OWN-ADAPTER` haben eine Stufe, Testaufbauten sind Auslöser nach Nr. 7. Dieselbe Klasse tritt neu auf: N-1 (Zuordnung über das Target gegen Nr. 1 Satz 2), N-2 (`make security-negative-test` und `SPEC-054`), N-6 (`PRC-E2E`) |
| F-2 | Digest geschlossen, Klasse offen | Digest allein aus dem Text, `compose-generator.yaml` trifft das Muster `compose*.yaml` von `make compose-pin-check`, Variable bricht den Pin-Check; Serialisierung als Datei nach `SPEC-513` Anm. 6 Satz 4. Offen bleibt der andere Teil desselben Eingangs: N-4 |
| F-3 | geschlossen | Nr. 6 a), Nr. 9, `SPEC-054` und Matrix sagen übereinstimmend „6 a) in jedem Fall“; Urteil zur Lesart unten |
| F-4 | geschlossen | Vorbedingungen vor Docker, Exit 2 ohne Lauf und ohne Stempeländerung, Probe in Nr. 10 |
| F-5 | geschlossen, Rest LOW | Liste gegen ihre Bedingung in `make stempel-check` (beide Richtungen, Probe), Zeile „Stand“ entfallen. Rest der Klasse: N-7 |
| F-6 | geschlossen | Bedingung „wenn es eine Einheit gibt“ in Nr. 6, Nr. 9, `SPEC-054`, `SPEC-088` gleichlautend |
| F-7 | geschlossen | Jeder der fünf Wächter hat Fall oder Gegenprobe in Nr. 10; der neue Wächter aus F-14 in N-12 (INFO) |
| F-8 | nicht geschlossen | Die Korrektur setzt ein Beispiel, das der Datei widerspricht: N-5 (Klasse wiederholt) |
| F-9 | in einer Richtung geschlossen, Rest LOW | `STICHPROBE_INTEGRATION` mit Exit 2 für fremde Kennung; Gegenrichtung N-9 |
| F-10 | geschlossen | Nr. 3 letzter Satz und `SPEC-540` Anm. 9 Nr. 1 gleichlautend |
| F-11 | geschlossen | Exit 0 und 2, Dateien bei 2 unverändert |
| F-12 | für „Integration“ geschlossen, Klasse offen | Die Doppelbelegung tritt mit „E2E“ erneut auf: N-3 |
| F-13 | geschlossen | `012351320` liegt auf `main` (`git merge-base --is-ancestor` erfolgreich); die DoD nennt Vorgänger und Dateien bis zum belegten Stand `7cc22b3f9`; `d5bdad27a` ändert allein den Plan |
| F-14 | geschlossen | Allowlist in Nr. 2, Docker-Probe in Nr. 10; Rest N-12 (INFO) |
| F-15 | Begründung angenommen | INFO, isoliert; der Satz „stets mit `SPEC-541`“ trifft nicht jede Stelle (`2026-12-11-slice-328-adr-r4.md` Z. 11 nennt „Anm. 10“ in der Gegenstandsliste), ändert das Ergebnis aber nicht |
| F-16 | geschlossen | Nr. 11 nennt die Verifikation als Träger |

## Findings

Jedes Finding folgt dem §Output-Schema des Reviewer-Skills; Quelle der gespiegelten Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

**Klassen, die diese Nachschau wiederfindet** (Regel „In diesem Repo“, seit slice-330): „Geschlossene Menge deckt
die Bestandsstellen nicht“ (F-1 → N-1, N-2, N-6), „Eingang des Stempels mit zwei Lesarten“ (F-2 → N-4), „Begriff
doppelt belegt“ (F-12 → N-3), „Kennungsform mit zwei Lesarten“ (F-8 → N-5), „Zustand in der Spezifikation ohne
Prüfung gegen seine Bedingung“ (F-5 → N-7), „Geteilte Steuervariable ohne Abgrenzung“ (F-9 → N-9). Verlangt ist je
Klasse die vollständige Abdeckung, keine Einzelkorrektur: für F-1 jedes Target mit Testumgebung der Spezifikation
mit Stufe und Pflichtlauf (`make security-negative-test`, `make conformance-check`, `make consumer-smoke`,
`make performance-test` neben den genannten); für F-2 jede Form, über die die Compose-Datei auf eine Datei oder ein
Image zeigt; für F-12 jede Spalte, Überschrift und Anforderung, die „E2E“ oder „Integration“ in anderem Sinn als die
Stufe führt.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Nr. 1 Satz 2 lässt die Stufe allein aus der Bindung folgen, „nicht aus seinem Namen oder Ort“; Nr. 1 c) setzt „Was ein E2E-Target fährt, ist E2E“, eine Zuordnung über den Lauf. Ein Fall reiner Core-Logik im Quellsatz der E2E ist nach Satz 2 Unit (und gehört nach Nr. 9 letzter Satz in `make test`), nach c) E2E; mit der zweiten Lesart hält ihn kein Unit-Lauf, und ein Core-Slice ohne Auslöser fährt ihn nicht (Nr. 6 b)) — die Annahme der ADR, dass Logik die Unit-Tests halten, fällt still. | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 Satz 2, §Konsequenzen (Negativ zur Verdrahtung); Skill §Spec-Review Prüffrage 1 | `spec/specification.md` · »Was ein E2E-Target fährt, ist« | nein — Lesung | Geschlossene Menge deckt die Bestandsstellen nicht |
| N-2 | MEDIUM | `SPEC-054` Zeile „Slice-Closure“ nennt als Inhalt von Nr. 6 b) „schnelle Negativtests der Basiskomposition“, Zeile „Welle-Closure“ ebenso; Nr. 6 b), 6 c) und `SPEC-088` nennen „alle E2E-Targets“, deren Menge Nr. 1 c) geschlossen festlegt. `make security-negative-test` (`SPEC-050`) ist kein E2E-Target, seine Fälle binden die Basiskomposition und sind nach Satz 2 E2E. Lesart A fährt an der Closure `make security-negative-test`, Lesart B allein die E2E-Targets; beide berufen sich auf `SPEC-054`. Vorbestehend im Diff `8836dbac4`, im ersten Review nicht gefunden. | `SPEC-054`, `SPEC-050`; Skill §Spec-Review Prüffrage 1, „Vollständige Zuordnung“ | `spec/specification.md` · »schnelle Negativtests der Basiskomposition, wenn der Diff einen Auslöser« | nein — Lesung | Geschlossene Menge deckt die Bestandsstellen nicht |
| N-3 | MEDIUM | Nr. 1 a) ordnet `OWN-ADAPTER` der Stufe Unit zu; `SPEC-307` führt dieselben Fälle in der Spalte „E2E“ als die E2E von `blf-testing` und `open-iam-testing`, und [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) verlangt für das Testkit „seine E2E“ mit der Gegenprobe „ein Baustein ohne E2E-Lauf lässt das Gate fehlschlagen“. Ob ein Fall der Stufe Unit als E2E-Lauf des Bausteins zählt (`componentCoverage`, `make e2e-report`), hat zwei Lesarten; §3 des Plans nennt den Wortlaut von `SPEC-307` „wahr“, §6 führt den Change Request allein für die Testaufbauten, nicht für das Testkit. Dieselbe Frage stellt `OBS-CT` in der Spalte „E2E“ von `blf-observability-otel` gegen Nr. 1 b). | [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) Anforderung und Messmethode; `SPEC-307`; Skill §Spec-Review Prüffrage 1 | `spec/specification.md` · »Zu dieser Stufe gehören auch die Fälle `OWN-ADAPTER` des Testkit-Tests« | nein — Lesung gegen `SPEC-307` und das Lastenheft | Begriff doppelt belegt |
| N-4 | MEDIUM | Nr. 3 c) nimmt „jede Datei außerhalb dieser Verzeichnisse, auf die `src/integration/compose.yaml` zeigt“ in den Hash, ohne die Formen zu nennen, an denen der Lauf ein Zeigen erkennt (`volumes` kurz und lang, `env_file`, `build`, `configs`, `secrets`, `extends`, `include`). Eine Form, die die Hash-Funktion nicht liest, lässt einen geänderten Eingang ohne neuen Lauf mit altem `PASS` stehen, bis die Stichprobe trifft. „Keine weitere Compose-Datei ersetzt ihn“ hält kein Wächter: `make compose-pin-check` prüft allein die Form der `image:`-Zeilen in Dateien mit `compose` im Namen; eine über `extends` gezogene Datei anderen Namens bleibt ungeprüft. | Skill MEDIUM „Wächter-Rand“; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 2 c) | `spec/specification.md` · »jede Datei außerhalb dieser Verzeichnisse, auf die `src/integration/compose.yaml` zeigt« | nein — erst mit dem Rahmen prüfbar | Eingang des Stempels mit zwei Lesarten |
| N-5 | LOW | Die Korrektur von F-8 nennt als Wert von `default` „etwa `jdk21`“; `gradle/jvm-targets.properties` trägt `default=21`, die Stempel heißen `test-<Projekt>-jdk21`. Wörtlich gelesen ergibt `jdk<z>` mit dem Beispiel `jdkjdk21`. | Maintainability; `SPEC-513` Anm. 6 Satz 1 und 2 | `spec/specification.md` · »sonst der Wert von `default` (etwa `jdk21`)« | ja — `grep default gradle/jvm-targets.properties` | Kennungsform mit zwei Lesarten |
| N-6 | LOW | Nr. 1 c) zählt `PRC-E2E` zu den „Szenarien je Baustein an einem eigenen Testaufbau nach SPEC-307“; `SPEC-307` lässt `PRC-E2E-001` in der weiteren Komposition laufen („Weitere Komposition mit Prozess-Adapter“, Testumgebung „Workflow-Engine der weiteren Komposition“). Die Stufe ändert sich nicht, der Satz nennt einen Testaufbau, den es nicht gibt. | Maintainability; `SPEC-307` | `spec/specification.md` · »`PRC-E2E`); ein solcher Testaufbau liegt unter `referenzanwendung/`« | nein | Geschlossene Menge deckt die Bestandsstellen nicht |
| N-7 | LOW | Die ADR legt die vollständige Umstellung als Ereignis fest („die Closure des Slice, nach dem …“), Nr. 9 als Zustand, dessen eine Hälfte („`make help` nennt jedes E2E-Target“) prüfbar ist und dessen andere („allein Fälle der Stufe E2E“) die Zuordnung je Test trägt, die nach Nr. 11 das Review hält. Nach der Spezifikation fällt der Zustand mit einem später falsch abgelegten Fall zurück, nach der ADR nicht; welche Pflichtläufe dann gelten, hat zwei Lesarten. | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) §Übergang; Maintainability | `spec/specification.md` · »**vollständige Umstellung** ist der Zustand, in dem der Quellsatz `durchstich` allein Fälle der Stufe E2E enthält« | nein | Zustand in der Spezifikation ohne Prüfung gegen seine Bedingung |
| N-8 | LOW | Bis zur vollständigen Umstellung zählen Dateien der Doku-Ausnahme „in keiner Diff-Art mit“ (Nr. 9); danach nennt Nr. 6 b) „jede Datei unter `referenzanwendung/`“ als Auslöser ohne diese Einschränkung, und `SPEC-054` nimmt allein einen Diff aus, der „allein“ Doku ändert. Eine Markdown-Datei unter `referenzanwendung/` in einem gemischten Diff löst im Übergang nichts aus, danach alle E2E-Targets. | Maintainability | `spec/specification.md` · »keiner Diff-Art mit; Nr. 6 a) gilt in jedem Fall« | nein | Ausnahme mit Geltung nur in einer Phase |
| N-9 | LOW | `STICHPROBE` wirkt nach Nr. 4 nicht auf `make integration-test`; was `make test` mit `STICHPROBE=<Kennung einer Integrations- oder Generator-Einheit>` tut, sagt weder Nr. 4 noch `SPEC-513` Anm. 6 Satz 6, das die Auswahl ohne diese Einheiten trifft, die Festlegung über die Variable aber nicht einschränkt. | Maintainability | `spec/specification.md` · »`STICHPROBE` nach SPEC-513 wirkt auf diesen Lauf nicht« | nein | Geteilte Steuervariable ohne Abgrenzung |
| N-10 | LOW | Die neue Historie-Zeile nennt „SPEC-513 Anm. 6 Nr. 8“; jede andere Stelle der Datei, auch die geänderte, adressiert diese Punkte als „Satz“ („SPEC-513 Anm. 6 Satz 8“). | Maintainability | `spec/specification.md` · »SPEC-540 Anm. 9 Nr. 1, SPEC-513 Anm. 6 Nr. 8)« | nein | Adressform uneinheitlich |
| N-11 | LOW | Die Matrix in §3 begründet die Spalte „Allein Doku“ mit „Doku-Ausnahme nach `SPEC-054` für Läufe mit Testumgebung“; dieselbe Zelle verlangt 6 a), und ein ungültiger Stempel verlangt dort `make integration-test`, einen Lauf mit Testumgebung. Der Text der Spezifikation (`SPEC-054`: „Prüfungen mit Testumgebung nach … Nr. 6 b)“) ist genauer als der Plan. | Maintainability | slice-382 §3 · »(Doku-Ausnahme nach `SPEC-054` für Läufe mit Testumgebung)« | nein | Begründung weiter als die Regel |
| N-12 | INFO | Die Allowlist der Projektkanten in Nr. 2 hält `make architecture-check` nach `SPEC-076`; ob a-check eine Kante in einer Konfiguration des Quellsatzes (`integrationImplementation`) als Projektkante liest, legt die Spezifikation nicht fest, und Nr. 10 nennt dafür kein Beispiel nach `SPEC-082`. Verweis an den Planner von slice-384 (Skill MEDIUM „Beispiel zur verbietenden Zeile“ greift dort). | [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Fitness Function, Zeile „a-check `shapes`“ | `spec/specification.md` · »trägt dessen Projektkanten als Allowlist« | nein | Wächter ohne Pflichtfall in der Festlegung |
| N-13 | INFO | Das Image des Generators steht künftig in `tools/repo/integration/compose-generator.yaml` und heute in `tools/repo/durchstich-schema.sh`; die Gleichheit hält nach Nr. 11 das Review. Benannte Grenze, kein Befund; ein Wechsel des Pins in nur einer Datei ließe Generator-Einheit und Durchstich verschiedene DDL prüfen. | Maintainability; `SPEC-261` | `spec/specification.md` · »das nach SPEC-261 ist, hält das Review« | nein | Pin an zwei Orten, vom Review gehalten |

## Urteil zu den zwei Lesarten des Architects

**F-3 — Nr. 6 a) an jeder Slice-Closure, auch bei reinem Doku-Diff: vom Wortlaut getragen.** Nr. 4 a) der
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) kennt keine Doku-Ausnahme, Nr. 2 b) nimmt „das ganze
Verzeichnis“ in den Eingang, also auch Markdown, und die erste Konsequenz nennt ausdrücklich „die
Integrationseinheiten, deren Stempel er ungültig macht“. Eine Doku-Ausnahme für 4 a) hätte Nr. 2 b) widersprochen.
Grenze der Tragweite: Nr. 4 gilt nach der ADR erst nach der vollständigen Umstellung (Nr. 4 fehlt in „Nr. 1, 2, 3,
5, 7 und 8 … gelten ab Annahme“), und §Übergang nennt Nr. 4 a) allein für Slices mit Code. Für einen Doku-Slice im
Übergang schweigt die ADR; die Spezifikation füllt die Lücke in der strengeren Richtung, die der Konsequenz folgt.
Das ist Präzisieren, kein Widerspruch; heute liegt unter `blf/`, `iam/`, `build-logic/` und `gradle/` keine
Markdown-Datei, die Regel greift also erst, wenn eine entsteht. Kein Befund außer N-11 zur Begründung im Plan.

**F-1 — `START-E2E`, `MSG-E2E`, `PRC-E2E`, `LIB-E2E` E2E, `OWN-ADAPTER` Unit: im Ergebnis getragen, in der Begründung
nicht.** Die Zuordnung folgt aus der Geschlossenheit nach Nr. 1 der ADR und aus der Bindung: Ein Testaufbau mit Kern
und mehreren Adaptern ist weder Integration (Nr. 1 b) schließt Core und zweiten Adapter aus) noch Unit (Testumgebung);
übrig bleibt E2E, und die ADR selbst schlägt für
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) „E2E über eine Komposition oder
einen Testaufbau“ vor. `OWN-ADAPTER` bindet Testkit und Beispiel-Adapter ohne Testumgebung und läuft in
`make contract-test` aus dem Test-Task (`SPEC-081`) — Unit nach Nr. 1 a). Nicht getragen ist der Satz, auf den die
Spezifikation die Zuordnung stützt: „Ihre Targets sind die der Spezifikation“ (ADR Nr. 1 c)) benennt, *welche*
Targets die E2E fahren, nicht, dass *alles*, was sie fahren, E2E ist; Nr. 1 Satz 2 der ADR schließt den Ort als
Kriterium aus (N-1). Die Lesart „`OWN-ADAPTER` ist Unit“ lässt außerdem die Spalte „E2E“ in `SPEC-307` und „seine
E2E“ des Testkits in [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) in zwei
Bedeutungen stehen (N-3).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, alle hinzugefügten Zeilen von `spec/specification.md` samt Historie-Zeile | geprüft, ohne Befund: keine ADR, kein Slice, keine Welle, kein Commit; „Review“ und „Verifikation“ nennen Rollen, keine Artefakte |
| Präzisieren statt Erweitern gegenüber dem Lastenheft (Anm. 10 Nr. 1 bis 11, `SPEC-054`, `SPEC-088`, `SPEC-540`) | geprüft, ohne Befund außer N-3: Release fährt Integrations- und Generator-Einheiten ohne Stempel und die E2E unverändert; keine neue Zusage gegenüber [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung); `LIB-E2E` bleibt bei der Ausnahme von [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) |
| Prüfform jeder Zusage der Korrektur (Nr. 10 Proben gegen Nr. 1 a), 2, 4, 5, 8, 9) | geprüft, ohne Befund außer N-4 und N-12: Docker im Test-Task, Klassenpfad direkt und transitiv mit Gegenfall, Vertragsfälle gleich/fehlend/zusätzlich, beide Vorbedingungen, `make stempel-check` mit Liste in beiden Richtungen, beide Byte-Vergleiche mit Gegenprobe |
| Nummerierung Anm. 10 (elf Nummern) gegen alle Verweise in `spec/`, Plan, `harness/`, `.claude/` | geprüft, ohne Befund: kein Verweis auf die alte Nr. 10 „Grenze“; `SPEC-513`, `SPEC-537`, `SPEC-540`, `SPEC-111`, `SPEC-280`, `SPEC-054`, `SPEC-088` verweisen auf Nummern, deren Inhalt sich nicht verschoben hat |
| `SPEC-024`, `SPEC-111`, `SPEC-136`, `SPEC-280`, `SPEC-537` Anm. 8 Nr. 10, `SPEC-540` Anm. 9 gegen Anm. 10 | geprüft, ohne Befund: `make help` als Träger der vollständigen Umstellung stimmt mit `SPEC-136` überein; „nie gestempelt“ des Messlaufs mit Nr. 3 |
| `SPEC-307`, `SPEC-432` Nr. 7, `SPEC-299` Nr. 5, `SPEC-105` gegen Nr. 1 | geprüft, Befunde N-1, N-3, N-6 |
| `SPEC-054`, `SPEC-088` gegen Nr. 6 und Nr. 9 | geprüft, ohne Befund außer N-2 und N-8: Bedingung der Welle-Closure, Release-Zeilen und Absatz „Stufen vor dem Release“ gleichlautend |
| Allowlist Nr. 2 gegen den Bestand der Build-Dateien | geprüft, ohne Befund: die beiden PostgreSQL-Adapter haben `blf-api` und `blf-model`, der Keycloak-Connector `open-iam-api` und `blf-testing`; `open-iam-testing` zieht `open-iam-domain`, das nicht unter `blf/core/` oder `iam/application/` liegt; der Klassenpfad-Wächter trifft heute kein Testkit |
| Compose-Namen Nr. 3 c) und Nr. 8 b) gegen `tools/repo/compose-pin-check.sh` | geprüft, ohne Befund: beide Namen beginnen mit `compose`, eine Variable statt Digest bricht das Muster (Rest N-4) |
| Plan §2, §3, §6 | geprüft, ohne Befund außer N-11; die Tabelle „Befunde … und ihr Ausgang“ nennt je Befund eine Stelle, die es gibt |
| Commits `7cc22b3f9`, `d5bdad27a` (`commit-msg`, AGENTS.md §3.3) | geprüft, ohne Befund: `slice-382` und ADR-Kennung, keine `SPEC-*`; kein Move |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 7 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Geschlossene Menge deckt die Bestandsstellen nicht (N-1, N-2, N-6) · Begriff
doppelt belegt (N-3) · Eingang des Stempels mit zwei Lesarten (N-4) · Kennungsform mit zwei Lesarten (N-5) · Zustand
in der Spezifikation ohne Prüfung gegen seine Bedingung (N-7) · Ausnahme mit Geltung nur in einer Phase (N-8) ·
Geteilte Steuervariable ohne Abgrenzung (N-9) · Adressform uneinheitlich (N-10) · Begründung weiter als die Regel
(N-11) · Wächter ohne Pflichtfall in der Festlegung (N-12) · Pin an zwei Orten, vom Review gehalten (N-13)

## Verdikt

**Merge-blockierend:** ja — vier MEDIUM, drei davon in Klassen des ersten Reviews (F-1, F-2, F-12). Von den sieben
MEDIUM des ersten Reviews sind F-3, F-4, F-6 und F-7 geschlossen, F-5 bis auf einen LOW-Rest; F-1 und F-2 sind an
ihren genannten Stellen geschlossen, ihre Klasse nicht. Verlangt ist die Abdeckung der Klasse (Absatz über der
Tabelle), keine weitere Einzelkorrektur.

**Übergabe:** Findings gehen an den Architect als Verfasser des Texts (Rückkante Review → Plan); N-1 und N-3 berühren
die Lesart von Nr. 1 der [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und den Change Request zu
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme). Die Finding-Klassen gehen in die
Slice-Closure §7. Der Report ersetzt keine Verifikation.
