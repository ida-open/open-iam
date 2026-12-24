# Review-Report: slice-726 — Zeitlimit der Policy ohne Warten prüfen, Plan — 2026-12-24

**Review-Art:** Design — Slice-Plan vor dem Bau gegen Spezifikation, ADR, Bestandscode und Gates.

**Gegenstand:** `slice-726`, Plan auf `886ead2c4`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- `slice-726` §1 bis §6
- [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- SPEC-385 Nr. 6, SPEC-393, SPEC-080, SPEC-081, SPEC-111, SPEC-542 Anm. 10 Nr. 7
- [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)
- `TenantModelPolicy.kt`, `ModelEvaluation.kt`, `TenantModelPolicyTest.kt`, `DecisionFixture.kt`
- `tools/repo/solid-check.sh`, `tools/repo/solid-fixtures.sh`, `tools/repo/solid/ausnahmen.txt`,
  `tools/repo/process-proof/`, `harness/sensors/solid-check.md`, `harness/sensors/process-proof-check.md`
- `AGENTS.md` (Hard Rules)

**Belege:** Kein `make`-Lauf. Außerhalb des Repos lief eine verkleinerte Klasse gleicher Konstruktorform mit dem
Kotlin-Compiler 2.4.21: übersetzt, mit `javap -public` verglichen und aus Java mit vier und fünf Argumenten übersetzt.
Die Rechnungen zu ZP-1 und ZP-2 liefen in Java. Alles Übrige ist gelesen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | §3 nennt `tools/repo/process-proof/soll.tsv` nicht. Die Datei hält Prüfwerte der Klasse `TenantModelPolicy`, ihrer drei Konstruktoren und von `attempt`; der Umbau ändert sie und fügt Zeilen hinzu. `make process-proof-check` und damit `make gates` werden rot, und das Fortschreiben der Sollform ist nicht geplant. | [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md); `ExpressionProofPolicy.java`, Eintrag `TenantModelPolicy` | `slice-726` §3, Dateitabelle; `soll.tsv` · `TenantModelPolicy.attempt` | ja — `make process-proof-check` | Sollform eines Prüfers im Plan nicht genannt |
| F-2 | LOW | ZP-1 und ZP-2 stellen die Zeit „beim Lesen“ vor. Eine Entscheidung ruft `find` zweimal: für die Identität und für das Dokument. Stellt jeder Aufruf vor, sind es in ZP-1 2000 ms und `FAILED` statt `ALLOW`; in ZP-2 bleibt die Mutation „ganze Millisekunden“ grün. | Maintainability; SPEC-385 Nr. 6 | `slice-726` §3, ZP-1 · „Die Lesesicht stellt die Zeit beim Lesen um genau 1000 ms vor“; `ModelEvaluation.kt` · `view.find("identity", it)` | ja — Mutationslauf | Zelle ohne eindeutigen Aufbau |
| F-3 | LOW | Die Mutation des eigenen Laufs in ZP-1 ist mehrdeutig. `jetzt > start + Grenze` wird rot. `jetzt - Grenze > start` vergleicht ebenfalls Zeitpunkte und bleibt mit den genannten Werten grün. | Maintainability | `slice-726` §3, ZP-1 · „Zeitpunkte statt ihrer Differenz verglichen“ | ja — Mutationslauf | Mutation nicht eindeutig |
| F-4 | LOW | Der Vergleich mit `javap -public` hat kein Soll und zeigt einen Unterschied: einen synthetischen Konstruktor mit `DefaultConstructorMarker` für die Fabrik, den Getter der `internal` Zeitquelle und, bei einer Fabrik im Companion, das Feld `Companion`. Der Companion ist heute `private`, die Fabrik darin also nicht erreichbar. | Maintainability | `slice-726` §3 · „vergleicht der Implementer vorher und nachher mit `javap -public`“ | ja — `javap` | Nachweis ohne erwartetes Ergebnis |
| F-5 | LOW | `make port-signaturen-check` liest allein `blf-api` und `open-iam-api`. Der DoD-Punkt ist unabhängig vom Umbau grün und belegt nichts über `TenantModelPolicy`. | [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) | `slice-726` §2 · „zeigt den Signaturstand unverändert“ | nein | Nachweis deckt den Gegenstand nicht |
| F-6 | LOW | §4 sagt, der Slice überschneide sich nicht mit slice-578 und slice-696. slice-578 schreibt `soll.tsv` fort, slice-696 unter einer Bedingung; mit F-1 gilt der Satz nicht mehr. Die Zeilen sind verschieden. | Maintainability | `slice-726` §4 · „Er überschneidet sich nicht mit slice-578 und slice-696“ | nein | Überschneidung nicht genannt |
| F-7 | INFO | Der Slice ging ohne `next/` von `open/` nach `in-progress/`; dieser Bericht ist Bedingung der Einplanung und entsteht danach. Das Drift-Log der Roadmap sagt noch „Der Bau ist nicht freigegeben“, der Plan nennt die Freigabe. | `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Lifecycle als State Machine | `slice-726` §4; Roadmap, Zeile vom 2026-12-24 zu `slice-726` | nein | Lifecycle-Schritt übersprungen |
| F-8 | INFO | ZP-4 nennt für `make solid-check` Exit 1. Das Skript endet mit 1, `make` meldet 2. Außerdem ist die Zone aus [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md) Nr. 3 a) durch [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) teilweise abgelöst; `src/test/` bleibt in ihr. | `harness/sensors/solid-check.md` §Vertrag | `slice-726` §3, ZP-4 und Satztabelle | ja | Exit-Code des Aufrufwegs verwechselt |

## Wortlaut zu den Findings

- **F-1, §3, neue Tabellenzeile:**

  > `tools/repo/process-proof/soll.tsv` · update · Sollform von `TenantModelPolicy`: Klasse, Konstruktoren, `attempt`,
  > Feld der Zeitquelle; das Delta wird vor dem Fortschreiben gelesen und nennt keine andere Klasse

  **§2, Abnahme-Pflichten, neuer Punkt:**

  > `make process-proof-check` ist grün. Das Delta von `soll.tsv` nennt allein `TenantModelPolicy`; die Schlüssel der
  > drei bisherigen Konstruktoren bleiben.

- **F-2, ZP-1, erster Satz ersetzt durch:**

  > Die Lesesicht stellt die Zeit genau einmal je Entscheidung vor, beim Lesen des Dokuments, um genau 1000 ms:
  > `ALLOW` wie ohne Verzögerung.

  **ZP-2:** „Ebenso einmal vorgestellt um 1000 ms und 1 ns“.

- **F-3, ZP-1, Mutation ersetzt durch:**

  > Vergleich mit `>=`; eigener Lauf: `jetzt > start + Grenze` statt `jetzt - start > Grenze`

- **F-4, §3, Absatz zu `javap` ersetzt durch:**

  > Der Implementer vergleicht `javap -public` vorher und nachher; die Ausgabe steht in §7. Die drei bisherigen
  > Konstruktoren stehen unverändert da, in Kotlin auch mit Parameternamen und der Vorgabe von `snapshots`. Hinzu
  > kommen allein ein synthetischer Konstruktor mit `DefaultConstructorMarker`, den weder Java- noch Kotlin-Quelltext
  > aufrufen kann, und die Bytecode-Form der `internal` Mitglieder für Fabrik und Zeitquelle. Die Fabrik steht in
  > einem `internal` Objekt; der Companion mit den Konstanten bleibt `private`.

- **F-5, §2, Punkt ersetzt durch:**

  > Die öffentlichen Konstruktoren von `TenantModelPolicy` sind unverändert, belegt durch `javap` nach §3.
  > `make port-signaturen-check` bleibt grün; es liest `blf-policy` nicht.

- **F-6, §4, Satz ersetzt durch:**

  > slice-578 und bedingt slice-696 ändern `soll.tsv` in anderen Zeilen; wer später nach `main` geht, fährt
  > `make process-proof-check` nach dem Merge erneut.

- **F-8, ZP-4:** „`SOLID-ZEIT-01` `FAIL`, `solid-check.sh` mit Exit 1“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ZP-1, Grenzwert | geprüft, ohne Befund außer F-2: `>` lässt genau 1000 ms zu, wie „länger als“ in SPEC-385 Nr. 6; `>=` wird rot |
| ZP-1, Überlauf | geprüft, ohne Befund außer F-3: Beim Anfangswert 600 ms vor `Long.MAX_VALUE` läuft `start + Grenze` über, die Differenz bleibt richtig |
| ZP-2 | geprüft: Beide Mutationen werden rot, wenn die Zeit einmal vorgestellt wird. Beide ineinander liegenden Aufrufe von `attempt` messen, die erwartete Entscheidung ohne Stand stimmt |
| ZP-3, Vorgabe `System.nanoTime` | geprüft, ohne Befund: Fester Wert und `System.currentTimeMillis()` liegen nicht zwischen den Lesungen. Mit ZP-1 und ZP-2 fällt auch auf, wenn `attempt` nur einen der beiden Zeitpunkte aus der Quelle liest |
| ZP-4, leere Ausnahmeliste | geprüft, ohne Befund: `solid-check.sh` läuft mit einer Datei allein aus Kommentaren durch alle Schleifen und meldet `0 Befund(e)`; `solid-fixtures` fährt schon mit leerer Datei. Der einzige heutige Befund ist der des Tests |
| Umbau der Konstruktoren | geprüft, ohne Befund: Übersetzt in Kotlin; die Formen mit drei, vier und fünf Argumenten samt angehängtem Lambda bleiben eindeutig, Java ruft die mit vier und fünf |
| Übrige Aufrufer von `TenantModelPolicy` | geprüft, ohne Befund: `blf-testing` und Referenzanwendung nutzen allein die öffentlichen Konstruktoren |
| Wartezeiten in `blf-policy` | geprüft, ohne Befund: `Thread.sleep(1_100)` ist die einzige |
| Schwellen von `make solid-check` | geprüft, ohne Befund: Klasse und Testklasse liegen weit unter 600 Zeilen |
| Texte, die die Ausnahme nennen | geprüft, ohne Befund: Außer `ausnahmen.txt`, Plan und Roadmap nennen sie nur Messbelege, die bleiben. `harness/README.md`, `harness/sensors/solid-check.md` und `docs/developer/bauen-und-testen.md` brauchen keine Änderung |
| E2E-Auslöser | geprüft, ohne Befund: Kein Pfad aus §3 steht in SPEC-542 Anm. 10 Nr. 7 |
| Hard Rules `AGENTS.md` §3 | geprüft, ohne Befund: Keine Schwelle sinkt, keine Suppression, keine neue Abhängigkeit |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 5 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Sollform eines Prüfers im Plan nicht genannt · Zelle ohne eindeutigen Aufbau ·
Mutation nicht eindeutig · Nachweis ohne erwartetes Ergebnis · Nachweis deckt den Gegenstand nicht · Überschneidung
nicht genannt · Lifecycle-Schritt übersprungen · Exit-Code des Aufrufwegs verwechselt

## Verdikt

**Merge-blockierend:** ja, allein F-1. Mit der Zeile zu `soll.tsv` kann der Bau beginnen; F-2 bis F-6 gehören in
dieselbe Planänderung, halten ihn aber nicht auf.

**Übergabe:** Findings gehen an den Verfasser des Plans, die Finding-Klassen in die Closure §7. Der Report ersetzt
keine Verifikation gegen DoD und Spezifikation.
