# Verifikationsbericht · slice-198 — 2026-12-08

**Review-Art:** Verifikation von DoD und Spec mit Plan-vs.-Code-Abgleich.

**Gegenstand:** `slice-198` auf `038cb368c68c2fee8b7b5c3e1259038f30cf65ce`.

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

- `slice-198` §§1–3 und §6, einschließlich der Grenzen aus `slice-171` und `slice-173`.
- `SPEC-299` Nr. 7, `SPEC-336`, `SPEC-354`, `SPEC-357` Nr. 1–4, `SPEC-358`, `SPEC-463` Nr. 6 c)
  und `SPEC-506` Nr. 1. `AGENTS.md` §§3.8, 4 und 6.
- Code-Review und beide Nachschauen auf `c88441e9`, `e667c74e` und `46b27fcf`.

## Ausgeführte Sensoren und ausgewertete Belege

- `make -j4 gates` endete auf `038cb368` mit Exit 0. `gates-passed.head` nennt den gemeinsamen Commit.
- Der zusammengeführte JSON-Bericht trägt 556 bestandene Vertragsfälle. Er enthält zehn `ALW-SC`- und elf `OBP-SC`-Fälle
  mit ihren Teil-Vermerken. `stempel-check` bestätigt Prüfeinheiten und Belege.
- Die BLF-Testkit-XML enthalten je 4170 Tests auf JDK 21 und 25. In beiden Matrizen stehen dieselben
  119 hier ausgewerteten Gegenadapter-Läufe ohne JUnit-Fehler, Skip oder Abbruch. Die Test-Factory
  verlangt bei jeder Mutation die protokollierte exakte rote Fallmenge ohne Adapter-Harness-Fehler.
- `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf demselben Stand mit
  Exit 0. Die XML belegen in dieser Reihenfolge 73, 13 und einen bestandenen Test.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| `ALW-SC`, Versionsstand | `ALW-SC-02` und `-09` unterscheiden ungespeicherten Anfangsstand 0, erste Übernahme 1 und spätere Änderungen. `-02` beobachtet auch das Leeren und die Wiederholung der leeren Liste. `AL_INITIAL_EMPTY_VERSION_ONE` und `AL_FIRST_VERSION_TWO` variieren jeweils eine Versionsgrenze. |
| `ALW-SC`, Schlüssel und Installation | `-04`, `-06` und `-07` verwenden echte Ed25519- und P-256-SPKIs. Die Gegenproben trennen Base64-Kanonisierung, DER mit Restbyte, den falschen Algorithmus und die falsche EC-Kurve. `-09` stellt fehlende oder ungültige `INSTALLATION_ID` mit einer gültigen und einer ungültigen Liste vor den Listenfehler und prüft bei gültiger Konfiguration die Kennung im Ereignis. Der Teil-Vermerk begrenzt diese Konfigurationsprobe bei einer Basis-Fixture. |
| `ALW-SC`, Fehlschreiber | `-10` beobachtet den unveränderten Stand und die bisherigen Ereignisse beim Scheitern. Die Wiederholung prüft die ganze beantragte Liste, nächste Version und hinzugefügte Schlüsselkennung. `AL_FAILURE_RETRY_LEAVES_STAND` erhält die frühere Liste trotz scheinbar erfolgreicher Wiederholung. |
| `OBP-SC`, Gleichheit und Quellenform | `OBP-SC-02` vertauscht dieselben Bindungs-IDs und vergleicht Stand und Audit. `-04` trennt relative CSV-Pfade, fehlende Netzwerkdaten und die SuccessFactors-URI-Fehlformen, darunter die leere Portangabe. Der gezielte Gegenadapter erlaubt zusätzlich die Authority mit leerem Port. Der positive Aufbau übernimmt die vollständige gültige Liste. Die Zusatz-Fixture stellt eigene lokale und netzgebundene Quellenprofile. |
| `OBP-SC`, wirksames Entfernen | `-08` beobachtet zwei physische Ziele derselben Kennung, das einzelne `EXECUTED` und die Menge mit genau dieser wirksamen Kennung. Ein getrennter Aufruf prüft die wirkungslose Kennung, ein gemischter Aufruf schützt den Ersatz. `OB_UNKNOWN_ID_REMOVES_ONE` entfernt nur eines von zwei Zielen. Die Audit-Fixture projiziert Kennungen als Menge. |
| `OBP-SC`, Fehlschreiber und Mandant | `-10` prüft Stand, Ereignisse und Zielbeobachtungen vor und nach dem Fehlschlag. Ein zweiter Mandant belegt den ursprünglich beanspruchten und den nach Abweisung frei gebliebenen Ort getrennt. `-11` hält den bereits verifizierten Test zur Abweisung ohne fremde Kennung. |
| IDs und Dokumentation | `make contract-test` registriert `allowlist` und `operator-binding`; bestehende IDs bleiben zugeordnet. Sensor und Entwicklerdoku nennen die Testkit-Bindung und die produktiven Grenzen von Initialisierung, Registrierung, Aktivierung, Laufstart und konkurrierender Übernahme. |
| Formale Closure | Review und beide Nachschauen belegen F-1 bis F-5. Die Closure hält Ausgänge, Registerbeleg, konkreten Träger und Lerneintrag fest. Die Wellen-Closure prüft die drei Paarungen. |

## Befunde und Übergabe

Der Planner trägt die produktiven Nachweise bei `wave-004-kern` ein. Der Anschluss der Ports löst die im
Teil-Vermerk genannten Prüfungen aus.

**Verdikt:** Die fachlichen Lieferpunkte sind bestätigt. §7, Risikoausgänge, Registerbelege und die spätere
Wellen-Paarung sind Planner-Aufgaben. Die unabhängige Verifikation meldet keine weiteren blockierenden Befunde.
