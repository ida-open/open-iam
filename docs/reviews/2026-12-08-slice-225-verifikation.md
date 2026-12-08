# Verifikationsbericht · slice-225 — 2026-12-08

**Review-Art:** Verifikation von DoD und Spec mit Plan-vs.-Code-Abgleich.

**Gegenstand:** `slice-225` auf `038cb368c68c2fee8b7b5c3e1259038f30cf65ce`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

> **Zitier-Form***(dieser Block bleibt stehen — er ist Norm, kein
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

- `slice-225` §§1–3 und §6, Übergabe aus `slice-218` und Entscheidungen aus `slice-169`.
- `SPEC-235` Nr. 4, `SPEC-236` Nr. 4–8, `SPEC-237` Nr. 4, `SPEC-242`, `SPEC-246`, `SPEC-440` Nr. 5
  und `SPEC-443` Nr. 3–5. `AGENTS.md` §§3.8, 4 und 6.
- Erstreview auf `5709045a`, Nachschau auf `bb71dd3d` und Planungsträger aus `f2190f4c`.

## Ausgeführte Sensoren und ausgewertete Belege

- `make -j4 gates` endete auf `038cb368` mit Exit 0. `gates-passed.head` nennt den gemeinsamen Commit.
- Der zusammengeführte JSON-Bericht trägt 556 bestandene Vertragsfälle. Er enthält die zehn Fälle `OCP-SC-17` bis
  `OCP-SC-26` mit
  ihren Teil-Vermerken. `stempel-check` bestätigt Prüfeinheiten und Belege.
- Die BLF-Testkit-XML enthalten je 4170 Tests auf JDK 21 und 25. In beiden Matrizen stehen dieselben
  51 hier ausgewerteten Gegenadapter-Läufe ohne JUnit-Fehler, Skip oder Abbruch. Die Test-Factory
  verlangt bei jeder Mutation die protokollierte exakte rote Fallmenge ohne Adapter-Harness-Fehler.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf demselben Stand mit
  Exit 0. Die XML belegen in dieser Reihenfolge 73, 13 und einen bestandenen Test.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Aufbau | `ObjectPseudonymFixture` erweitert `ObjectPortFixture` um Ausfallsteuerung, Tresorbeobachtung und den gezielten Suchschlüsselkonflikt. Die Speicher-Fixture bindet Zeilen- und Tresorzustand an eine Transaktion, das gezählte Budget an den Provider und die MAC-Kennung an die Befehlsaufzeichnung. Die Basis-Fixture mit delegiertem Port belegt die genau ausgewiesenen Teilgrenzen bei `-20`, `-21`, `-22`, `-24` und `-25`. |
| `OCP-SC-20` und `-21` | Ausfälle am MAC sowie an `find`, `insert` und `addRef` liefern den neutralen Fehler mit unverändertem Objekt-/Relationsstand. Verschiedene Adapter-Marker grenzen fremde Meldungen vom Befehlsinhalt ab. Die Wiederholung nach Wiederherstellung gelingt. Die `addRef`-Probe hält MAC verwendbar und VAULT deaktiviert und beobachtet Version, gleichen Token und genau eine Relation nach Wiederholung. |
| `OCP-SC-22` und `-23` | Die gespeicherte Siegelzeile hat Vorrang vor dem nur beim Provider neu aktiven Schlüssel. Bei Abweisung erscheint kein Tresor-Leseversuch. Nach Abgleich steigt der Zähler im Positivpfad. Erneut genannter Klartext verlangt VAULT; D1-Bildung mit gültigem MAC und unveränderte T1-Fortführung gelingen ohne aktiven VAULT. |
| `OCP-SC-24` und `-25` | Eine erzwungen scheiternde Einfügung folgt auf die Siegelung. Dieselbe und eine andere Klartexteingabe bleiben bei verbrauchtem Budget unverändert; nach Aktivieren eines anderen Schlüssels gelingt der erneute Versuch. Getrennte Gegenproben rollen Budget falsch mit zurück oder lassen die Siegelzeile aus der Transaktion entweichen. Ein doppelter Suchschlüssel übernimmt den erwarteten Gewinner; zwei Konflikte weisen den Befehl ohne Mutation ab. |
| `OCP-SC-26` | Lesbarer früherer MAC lässt die genaue Wiederholung zu und weist abweichenden Inhalt als `COMMAND_ID_CONFLICT` ab. Vernichtung betrifft beide Wiederholungswege mit unverändertem Objekt und unveränderter Relation. Eine neue Befehlskennung verwendet den aktiven MAC und erhöht die Version. |
| IDs und Produktgrenzen | `OCP-SC-17` bis `-19` behalten ihre Kennungen und weisen persistierten Tresor, Ereignis, Audit, Log, echte Sperren und produktive Zählung aus. F-3 ist über die W004-Roadmap konkret getragen: Bau der produktiven Kern-Pseudonymisierung löst `PSEUDO-E2E-011` mit Objekt, Tresor, Outbox, Antwort/Log und Wiederholung aus. F-5 betrifft die akzeptierte Formatierung einer 122-Zeichen-Zeile. |
| Formale Closure | Review und Nachschau belegen F-1, F-2 und F-4. Der konkrete Auslöser zu F-3 ist im integrierten Stand vorhanden. Die Closure hält Ausgänge, Registerbelege und Lerneintrag fest. Die Wellen-Closure prüft die drei Paarungen. |

## Befunde und Übergabe

**Verdikt:** Die fachlichen Lieferpunkte sind bestätigt. §7, Risikoausgänge, Registerbelege und die spätere
Wellen-Paarung sind Planner-Aufgaben. Die unabhängige Verifikation meldet keine weiteren blockierenden Befunde.
