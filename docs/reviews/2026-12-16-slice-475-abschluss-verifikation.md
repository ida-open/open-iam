# Verifikation zu Slice 475 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-475`, veröffentlichte Anspruchsbasis `7f5234edb04e2e57ca820aa71776f184913d8249`.
Technischer Prüfstand `c525ccee2477dbebc0c02595b65bb79f2f3a6eb8`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

**Eingangs-Kontext**

- Slice 475 §1–3 und §5–7, Welle 011 §3 und §5, `SPEC-030`, `SPEC-457` Nr. 2, `SPEC-463` Nr. 5,
  `SPEC-542` Anm. 10 Nr. 6 und 7 und `SPEC-545` Anm. 12.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) und
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Fehlender gebundener Stand.** Die Fixture hält zwei Stände. Das Digest-Begleitorakel läuft mit der noch
  verfügbaren gebundenen Version. Danach entfernt der Test diese Version und hält den neueren Stand verfügbar.
  Der unveränderte `StepRef` liefert `RULE_SNAPSHOT_UNAVAILABLE`. Der `finally`-Vergleich prüft dabei die
  unveränderte Schreibmenge der Aufrufertransaktion vor deren Ende.
- **Nicht mehr typprüfbarer aktiver Stand.** Die ursprüngliche Objektanlage liefert einen Nachberechnungsauftrag
  für dieselbe Objekt-ID. Die neu aufgebaute Komponente verwendet das unveränderte gespeicherte Regelpaket und
  einen neu aufgebauten Typkatalog mit Boolean statt Text für `display_name`. Die reguläre Objektanlage führt
  zur produktiven Typprüfung in `RuleStands` und liefert `RULE_SNAPSHOT_UNAVAILABLE` mit der Typursache.
  Der Snapshot-Vergleich nach Transaktionsende beobachtet unveränderte Objekte, Historie, Outbox, Befehlsbuch und
  Aufträge. Er belegt den sichtbaren Endzustand nach der Rücknahme.
- **Unit-Läufe, Matrix und Sensoren.** Beide JDKs führen die zwei zugesagten Orakel aus. Beide Tags benennen den
  jeweils geprüften Teil von `SPEC-030`. Die Matrix weist zwei direkte Unit-Zuordnungen aus. Sensorindex und
  Unit-Sensor beschreiben die Regelstand-Fallbindung. Die regulär geprüften Testquellen stimmen bytegenau mit
  den Testquellen des technischen Prüfstands und mit der Basis der getrennten Gegenprobe überein.
- **Native Einheiten und Vertragslauf.** Drei Integrationsstempel wurden neu erzeugt. Die beiden DDL-Einheiten
  sind gültig übernommen. Die Vertragsberichte enthalten 558 bestandene Fälle aus übernommenen gültigen Eingängen.
- **E2E-Auslöser.** Der Nettodiff von der Anspruchsbasis zum technischen Prüfstand umfasst
  `RecalculationRuleStandTest.kt`, `ProcessStepEvaluationTest.kt`, Markdown und erzeugte Stempel. Die Pfade
  liegen außerhalb der geschlossenen Auslöserliste aus `SPEC-542` Anm. 10 Nr. 7.
- **Berichte und Closure.** Der Reviewer-Bericht und dieser Verifier-Bericht stammen aus getrennten Kontexten.
  §7 verankert die Berichte, den Registerabgleich, die Ausgänge der zwei Risiken und den Steering-Loop-Lerneintrag.
  Die drei Paarungen prüft die Wellen-Closure.

## Laufbelege

- Der Vorablauf `make coverage-check spec-abdeckung` endete auf der Basis `d85f4f8dd` mit den vorgesehenen
  Unit-Änderungen um 16:32:30 MEZ mit Exit 0. Die XML-Suiten enthalten auf JDK 21 und 25 je 31 Fälle aus
  `RecalculationTest` und fünf aus `ProcessStepEvaluationTest`, ohne Fehler und Auslassungen.
- `make contract-test` endete auf Anspruchsbasis mit Unit-Testdiff um 16:35:38 MEZ mit Exit 0. Der aggregierte
  JUnit-Bericht enthält 558 Fälle, null Fehlschläge und null Fehler. Die Herkunftsdatei weist beide Testkits
  als gültig übernommen aus.
- `make integration-test` endete auf diesem Quellstand um 16:40:19 MEZ mit Exit 0. Die nativen XML-Berichte
  enthalten acht Archiv-, 143 Persistenz- und sechs Keycloak-Fälle, ohne Fehlschläge, Fehler oder Auslassungen.
  Die drei protokollierten `gelaufen PASS`-Hashes stimmen mit den jeweils archivierten Stempeln überein.
- `make spec-abdeckung` endete um 16:40:55 MEZ mit Exit 0. Der Vergleich der Git-Matrix auf `d85f4f8dd`
  und der erzeugten Matrix ergibt 496 auf 495 Einträge in *Ohne Nachweis*, nur den Abgang `SPEC-030`,
  keine Zugänge und null Formbefunde. Beide Fälle stehen in der Fallliste mit `PASS`. Die drei
  Integrationsstempel stehen in der erzeugten Matrix auf `Einheit PASS`.
- `make stempel-check` endete um 16:41:24 MEZ mit Exit 0 und bestätigte Stempel und Selbstprobe.
- `make gates` auf `f5ecc43ab` endete um 16:42:51 MEZ mit Exit 2. `make solid-check` meldete
  `MAX_LINES_PER_CLASS FAIL` in `RecalculationTest.kt` Zeile 46. Die Korrektur gliedert den neuen Fall in
  `RecalculationRuleStandTest.kt` aus. Der Methodenrumpf samt `@spec` ist bytegleich zum Erststand. Die ursprüngliche
  `RecalculationTest.kt` entspricht bytegenau der Anspruchsbasis.
- Auf `f5ecc43ab` mit dem korrigierten Testquellendiff endete `make solid-check coverage-check spec-abdeckung`
  um 16:47:15 MEZ mit Exit 0. `make solid-check` meldete null Fehler. Die frischen XML-Suiten enthalten auf beiden
  JDKs je einen Fall aus `RecalculationRuleStandTest` und fünf aus `ProcessStepEvaluationTest`, ohne Fehlschläge,
  Fehler oder Auslassungen. Der technische Prüfstand übernimmt denselben Quellendiff und dieselbe Matrix. Der
  erneute unabhängige Matrixvergleich bestätigt 496 auf 495, einzig `SPEC-030` als Abgang und null Formbefunde.
  Die Integrations- und DDL-Stempel sind gegenüber `f5ecc43ab` bytegleich und die Matrix bestätigt die drei
  Integrationseinheiten weiterhin als `Einheit PASS`.
- `make gates` lief auf dem sauberen Stand `c525ccee2` von 16:47:15 bis 16:54:31 MEZ und endete mit Exit 0.
  Das Doku-Gate prüfte 2.816 Dateien ohne Befund. Der Vertragslauf bestätigte erneut 558 Fälle aus beiden gültig
  übernommenen Testkit-Berichten. `make stempel-check` meldete gültige Selbstprobe und Stempel. Die Commit-ID
  und der unabhängig erneut ermittelte Inhalts-Hash
  `56405cad57f76357563746037566d288778a15bd9266794f0152a6d5fe1fd66a` stimmen mit den Gate-Quittungen überein.

## Empfindlichkeit der Orakel

Die getrennte Prüfkopie der Nacharbeit verwendet `f44cf86f975931903d4fb36dd7ffa672af90b6d3`. Der Commit
enthält gegenüber `7f5234edb` die bytegleichen Testquellen des technischen Prüfstands `c525ccee2`. Die Probe
ändert je einen Sollwert für den Fehlercode zu `RULE_PACKAGE_INTEGRITY_FAILED`. `make test` endete um 16:49:51 MEZ
mit Exit 2. Die vier XML-Suiten belegen in beiden JDKs jeweils genau die erwartete `AssertionFailedError`
pro Suite mit dem Istwert `RULE_SNAPSHOT_UNAVAILABLE`. Die vier anderen Fälle in `ProcessStepEvaluationTest`
bestanden je JDK, bei null Laufzeitfehlern und Auslassungen. Die Probe belegt die Empfindlichkeit der
Fehlercode-Orakel. Die regulären Tests vergleichen zusätzlich die fachlichen Schreibzustände.

## Verdikt

Die technische DoD ist auf `c525ccee2` bestätigt. Dazu gehören die fachlichen Orakel auf beiden JDKs, der gemeinsame
Matrixabgang, gültige native Stempel, Gegenprobe und Vollgate. Die formale Closure verankert die beiden Berichte,
Risikoausgänge, Registersichtung, Lerneintrag und den Lieferabgleich in §7.
