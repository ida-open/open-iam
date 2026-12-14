# Verifikationsbericht für slice-335 — 2026-12-14

**Review-Art:** Verifikation nach Modul 11 · DoD, Spec, Entscheidungen und Plan gegen Code.

**Gegenstand:** slice-335, Zweig `slice-335`, Basis `10d2f7b33`, Implementer-Stand `1d522f46f`,
Diff `10d2f7b33..1d522f46f`. Die Ausgangsmessung `76f20ea9a` liegt auf `main`. Bis `10d2f7b33`
änderten sich allein drei Plan-Dokumente zu slice-346, slice-438 und zur Roadmap.

**Rolle:** Verifier nach `.claude/agents/verifier.md` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-14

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

- Plan slice-335 §§1–3 und §§5–8, Grenzen von slice-334, slice-438 und slice-346, `AGENTS.md` §§3–6.
- Erstbericht und Nachschau in `docs/reviews/2026-12-14-slice-335-review.md` und
  `docs/reviews/2026-12-14-slice-335-review-nachschau.md`.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1–3 und Nr. 5, `SPEC-004` i),
  `SPEC-026`,
  `SPEC-300` Nr. 4, `SPEC-386` Nr. 4 e), Nr. 8 b) und e) und Nr. 9 a), `SPEC-402` Nr. 3 c),
  `SPEC-440` Nr. 2 a), `SPEC-441` Nr. 2, Nr. 6 e) und i), `SPEC-445`, `SPEC-486`,
  `SPEC-539` und `SPEC-542` Anm. 10.
- [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4,
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Gate-Ausgabe des Implementers und drei Sätze roher Mutationsergebnisse mit Protokollen und den dazugehörigen
  Änderungen. Die Verifikation hat die Git-Objekte, die Ausgabe der Sensoren und die Zuordnung der roten
  Fälle unabhängig geprüft.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Drei einzeln entfernte Vergleiche der Erstbestimmung bleiben grün. Die Anlage und die Bindung der offenen Anlagezeile, des Auftrags und des geladenen Objekts erzwingen ihre Aussagen bereits über die jeweils verbliebenen Vergleiche. | `SPEC-386` Nr. 8 e), `SPEC-440` Nr. 2 a), [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 | `InitialCalculationProof.checkFirstWrite` und `checkOrigins` | ja, grüne Einzelläufe auf `302004baa` und Abgleich mit den anderen Bedingungen | Äquivalente Mutation |

## DoD und Entscheidungen

| DoD | Ergebnis | Beleg |
|---|---|---|
| Planung | erfüllt | `RecalculationSchedulerTest` vergleicht Auftragsursache, Version und Regelstand, schließt unbeteiligte Stände und fremde Endtypen aus und prüft gelesene Eingaben und Anlagemarker im Brokerbetrieb. Die Literalregel prüft die Wurzel ohne Lesepfad sowohl bei lokaler Planung als auch über den Anlagemarker im Brokerbetrieb. `RecalculationTest` prüft die erreichte Wurzel und gebundene Auftragskennung beim Nachholen einer Anlage. |
| Nachholen | erfüllt | `RecalculationCatchupTest` beobachtet fehlende, abgelaufene, noch wirksame und ungesendete Outbox-Zeilen, einmalige Bindung über Seitengrenzen hinweg, den Rest nach einer vollen Gruppe, Mandantenisolation und die Transaktionsgrenze von fünf Versuchen. |
| Erstbestimmung | erfüllt | `InitialCalculationProofTest` vergleicht die gelesenen offenen Eingaben und den Outbox-Nachweis mit den Urhebern der Anlage. Fehlende, abweichende oder ungebundene Belege, ein bereits bestimmter Vorwert, ein fehlendes oder unbestimmtes Ergebnis und Vermerke werden durch Gegenfälle erfasst. Der Ablehnungscode ist `POLICY_UNAVAILABLE`. |
| Untergrenze nach SPEC-539 | erfüllt | `make coverage-check` meldet 87,5 % (2801 von 3201 Zeilen), 1903 von 2584 Zweigen und Untergrenze 85 % mit PASS. Das größte Vielfache von fünf unter dem Ist ist 85. `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` führen beide 85. |
| Erwartungen und Tags | erfüllt | Die neuen Fälle benennen ihre Festlegungen im KDoc. `make spec-abdeckung` endet mit 0 Befunden der Form und 1311 Fällen mit Kennung. Die generierte Matrix liegt auf `1d522f46f` vor und blieb im letzten Lauf bytegleich. |
| Mutationsproben | erfüllt für die im Plan bezeichneten fachlichen Bedingungen | 37 rote Gegenproben mit dem vorgesehenen JUnit-Fall, drei grüne Einzelläufe mit den unten aufgeführten Invarianten. Die Rohdaten halten je Probe den tatsächlich gefahrenen Stand fest. Die Tabelle liegt in §3 des Slice-Plans vor. |
| Reiner Test-Slice | erfüllt | Im Diff liegen vier Testdateien unter `blf/core/blf-engine/src/test/`, die Matrix und die beiden Sensor-Dokumente, Plan- und Review-Dokumente sowie von `make test` erzeugte Stempel und Messdaten. §7 erhält die Diff-Statistik an der Closure. |
| Repo-weite Gates | erfüllt auf dem Implementer-Stand | `make -j2 gates spec-abdeckung` endet mit Exit 0. Beide `blf-engine`-JDK-Einheiten sind im letzten Lauf gefahren und melden PASS. Die Gate-Bestätigung auf `main` gehört zur Closure. |
| Integration und E2E | erfüllt für den geprüften Diff | `make stempel-check` meldet gültige Stempel und keine Integrations- oder Generator-Einheit ohne gültigen Stempel. Der Diff enthält keinen der geschlossenen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. |
| Review | erfüllt | Erstbericht und Nachschau liegen vor. Der letzte Fixture-Diff ergänzt die offene `given_name`-Zeile derselben Änderung. Die einschlägigen Orakel bleiben Auftragskennung, Ursachenversion und Bindung. |
| Öffentlicher Vertrag | kein Doku-Nachzug erforderlich | Der Diff führt Testfälle und deren Nachweise. Die kanonischen Verträge und die Gate-Konfiguration haben im Diff denselben Inhalt. |
| Closure-Notiz, Register, Risiken und Wellen-Paarungen | am jeweiligen Übergang | Der Planner verankert Diff, Sensoren, Review und Verifikation in §7 und vermerkt die Ausgänge der Risiken. Die drei Paarungen gehören zur Wellen-Closure. |

## Mutationsnachweise

| Beobachtung | Herkunft | Ergebnis |
|---|---|---|
| Planung, Fälligkeit, Gruppengrenze und Transaktionswiederholung | `ecb43633f`, roher Lauf in `/tmp/slice-335-mutationen-belege` | Die vorgesehene Gegenprobe meldet bei jedem in §3 daraus zitierten Mutanten eine JUnit-Fehlermeldung. |
| Endtyp der Planung, unbeteiligter Stand, Mandantenrest, Mandantenzustände, Transaktionsgrenzen und bestimmte Erstergebnisse | `13b57ff7a`, roher Lauf in `/tmp/slice-335-einzelmutationen-belege` | JUnit meldet für jede daraus zitierte Einzeländerung den vorgesehenen roten Fall. |
| Literalregel, nachgeholte Anlage, Seitenfortsetzung und Herkunft der Erstbestimmung | `302004baa`, roher Lauf in `/tmp/slice-335-letzte-mutationen-belege` | Zehn rote Gegenproben und die drei unten belegten grünen Einzelläufe. Der Seitenmutant beendet nach einer vollen Seite und fällt im Fälligkeitsfall rot. |
| Wiederholung der Pfadprobe mit der korrigierten Fixture | `1d522f46f`, roher Lauf in `/tmp/slice-335-fixture-mutation-belege` | Der unveränderte Quellstand ist grün. Die Einzelmutation in `affected` ist im erwarteten Nachholfall rot. Mit Anlagezeile und `given_name` wird weiterhin `changed = null` an die Rückwärtssuche gegeben. |

Eine nach der Anlage entstandene, fachlich zulässige zweite Änderung liefert die Gegenprobe für `sameChange`.
Ihre Ursachendaten und Ereigniskennung gehören zusammen. Die Mutation, welche die Gleichheit der Urheber allein
genügen lässt, ist rot. Die zwei Urheberproben beobachten getrennt den Eintrag und die Outbox-Zeile. Die Suite
verwendet für fehlende und unbestimmte Erstergebnisse getrennte Werte. Für den direkten Helper stellt sie auch
synthetische Vorwerte in Objektversion eins bereit.

| Grüner Einzelmutant in `checkFirstWrite` | Invariante im übrigen Nachweis |
|---|---|
| `stored.version != 1L` entfernt | Die offene Anlagezeile trägt als Ursache die Version eins. `sameChange` verlangt diese Version für den Auftrag. Der übrige Vergleich verlangt Gleichheit von Auftrags- und Objektversion. |
| `job.causeVersion != stored.version` entfernt | Der Vergleich mit Version eins fixiert die Objektversion. `sameChange` bindet die Auftragsversion an die Ursache der Anlagezeile, also ebenfalls an eins. |
| `job.cause != original` entfernt | `openCauses` liest die Zeilen zum Objekt des Auftrags. Die gültige Anlagezeile trägt die Objektkennung als Ursache. `sameChange` bindet die Ursache des Auftrags daran. |

Diese Äquivalenzen gelten für zulässige Anlagezeilen und bei jeweils genau einer entfernten Bedingung.
`SPEC-440` Nr. 2 a) legt die erste Objektversion fest.
[LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 1 legt Ursache und Version
der Änderung fest. `SPEC-386` Nr. 8 e) bindet jede Änderungskennung an ihre Ursache und höchstens eine Ereigniskennung.

## Plan gegen Diff

- Planung, Nachholen und Erstbestimmung liegen in den Unit-Quellen des Engine-Moduls. Es bleiben die vorhandenen
  Testnähte. Der zusätzliche Nachholfall übt die Rückwärtssuche mit einem nach der Anlage bestehenden Pfad aus.
- Übernahme und Leerlauf verbleiben in slice-346. Seine DoD nennt den übernommenen Gegenstand mit
  `SPEC-004` j), `SPEC-510` und `SPEC-512`. Besitz- und Rechteprüfungen aus slice-334,
  Cache-Schlüssel aus slice-438, die `SPEC-489`-Operationen und die Zyklenprüfung bei Veröffentlichung sind
  außerhalb der getesteten Zusagen.
- `make test` ist die Grundlage für die Sperrklinke. Die Ausgangsmessung mit Testumgebung dient der Diagnose.
- Die E2E-Auslöser umfassen Dateien unter `referenzanwendung/`, den Rahmen nach `SPEC-513` Anm. 6 Satz 3
  und die benannten E2E-Skripte. Die Stempel von Unit-Tests der Referenzanwendung liegen unter `stempel/`.
- `git diff --check 10d2f7b33 1d522f46f` endet mit Exit 0.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| DoD gegen §1, §3 und Grenzen der Vorgänger | Die drei Lieferpunkte bleiben in der vereinbarten Abgrenzung. |
| Hauptquellen und öffentliche Verträge | Ohne Änderung im geprüften Diff. |
| Gültigkeit der Integrations- und Generatorstempel | Ohne Befund im Stempel-Check des letzten Gate-Laufs. |
| E2E-Auslöser | Keiner im geprüften Diff. |

## Zusammenfassung

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klasse dieses Laufs:** Äquivalente Mutation.

## Verdikt

**Verifikation bestanden.** Die inhaltlichen DoD-Punkte sind auf `1d522f46f` belegt. Der Planner erhält
den Bericht für die Closure mit Gate-Beleg auf `main` und Abschlussnachweisen in §7.
