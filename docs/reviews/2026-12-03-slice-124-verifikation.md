# Verifikations-Report: slice-124 — 2026-12-03

**Rolle:** Verifier (Modul 11). Frage: Bauen wir es richtig, gegen Plan und DoD. Keine Code-Review, keine Validierung.

**Vorbehalt:** gleiche Maschine (open-iam-w1), anderer Kontext. Kein Beleg des Implementers ist ungeprüft übernommen.

**Stand:** Commit `dd7cb09f` auf `origin/main` (Arbeitsbaum `../open-iam-ver124`, Handprobe im eigenen Klon
`../open-iam-ver124-klon`, beide nach dem Lauf entfernt). **Modell:** claude-sonnet-5-5.

**Gegenstand:** Plan `docs/plan/planning/in-progress/slice-124-viper-sh-vergleicht-keine-version-nach-dem-ablegen.md`,
Review `docs/reviews/2026-12-03-slice-124.md`.

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| `grep -c 'linked_version\|checks\|wird verdeckt' .viper.sh` | 0 |
| `shellcheck .viper.sh` (0.11.0 aus dem Werkzeugverzeichnis) | Exit 0, ohne Meldung |
| `make gates` im Arbeitsbaum | Exit 0 (90 s) |
| `make docs-check-host` | Exit 0, 0 Befunde |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | je Exit 0, auf `dd7cb09f` (siehe V-2) |
| Handprobe nach Plan §5 im eigenen Klon, Netz vorhanden (Pin-URL antwortet 200) | wiederholt, siehe DoD 3 |

## Diff seit dem belegten Stand

`git diff 294a1a80..HEAD -- .viper.sh` ändert allein Kopfkommentarzeilen (4 Zeilen, keine Code-Zeile). `294a1a80` liegt
auf `main`. Seit `294a1a80` ändert `spec/` nichts an `SPEC-487` (Diff ohne Treffer auf `SPEC-487`,
`build-tools-verify`);
`docs/plan/adr/0063-…` unverändert.

## DoD, Zeile für Zeile

1. **Skript und Kommentar — bestätigt.** `.viper.sh` enthält weder `linked_version` noch `checks` noch die
   Verdeckungs-Schleife noch einen Vergleich nach dem Laden; `version_of` und der Vergleich vor dem Laden stehen
   (`if [ "$(version_of "$name" "$dir")" = "$version" ]`). Kopfkommentar und Schlussausgabe nennen „abgelegt“ und zeigen
   auf `make build-tools-verify`. Grep 0, shellcheck sauber. Der Kommentar nennt den Vergleich vor dem Laden jetzt
   ausdrücklich (Review F-1).
2. **Dokumentation — bestätigt.** `docs/developer/bauen-und-testen.md` §Einrichten sagt: legt ab und verknüpft; Exit 0
   „abgelegt“, Exit 1 unter anderem bei falschem d-check-Image (stimmt mit `die "abgelegtes d-check ist nicht $image"`
   überein); Vergleich vor dem Laden; die gemeldete Version prüft `make build-tools-verify` (Teil von `make gates`).
3. **Handprobe — bestätigt, wiederholt am 2026-12-03 auf `dd7cb09f`.** Eigener Klon, `VIPER_HOME`, `VIPER_BIN`,
   `VIPER_PINS` auf Wegwerf-Orte, Pins gekürzt auf shellcheck und bats. Lauf 1: beide „laden“. Lauf 2: beide
„vorhanden“.
   Lauf 3 (shellcheck-Programm durch eines mit `version: 9.9.9` ersetzt): „shellcheck 0.11.0 laden“, „bats 1.14.0
   vorhanden“. Übereinstimmung mit dem Beleg in Plan §5. Verknüpfungen in `VIPER_BIN` zeigen nach `VIPER_HOME`.
   Das Häkchen setzt der Implementer; die Closure-Notiz (Plan §7) ist noch offen (siehe Offen für die Closure).
4. **[ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 2 — bestätigt, Häkchen gesetzt.** Urteil
   unten.
5. `make gates` grün — bestätigt (eigener Lauf). Das Häkchen setzt der Implementer.
6. Review durchgeführt — Report liegt vor (`docs/reviews/2026-12-03-slice-124.md`, 0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO);
   F-1 bis F-4 behandelt, siehe unten.
7. Closure-Notiz — offen (Plan §7 trägt „offen bis zur Closure“); nicht Gegenstand dieser Bestätigung.
8. Risiken aus §6 — Ausgänge stehen als Vorschlag oder „bei Closure“; die Closure schreibt sie. Offen.

## Abgleich mit „Benannt statt gebaut“ und „Ausdrücklich NICHT“

Keine DoD-Zeile sagt zu, was dort steht: Keine neue PATH- oder Verknüpfungsprüfung (DoD 1 verlangt Entfernen, nicht
Neubau), kein bats-Fall zu `.viper.sh` (DoD 3 ist Handprobe, ausdrücklich „kein Gate“), `build-tools-verify.sh` und
`spec/` unberührt (Diff `294a1a80~1..HEAD` auf diese Pfade ohne Änderung durch slice-124; die Spec-Historie-Zeile stammt
vom Spec-Commit davor). Kein Befund an der DoD. Die Grenzen der Vorgänger-Slices (Sensor-Grenze
„nicht, was im PATH liegt“) sind unverändert.

## Review-Befunde F-1 bis F-4

| # | Behandlung | Beleg |
|---|---|---|
| F-1 | behandelt | Kopfkommentar und Doku nennen den Vergleich vor dem Laden; „allein“ bezieht sich auf die abgelegte Version |
| F-2 | behandelt | Plan §5: Aufruf, Wegwerf-Orte, Austausch der Version, Erwartung je Lauf, eigener Klon statt Arbeitsbaum, Beleg |
| F-3 | behandelt | Doku nennt Exit 1 bei falschem d-check-Image |
| F-4 | behandelt | Entscheidung steht in Plan §1 und §6 |
| F-5 bis F-9 | INFO, ohne Handlung nötig | F-9 (PATH-Verdeckung): Ausgang „akzeptiert“ ist in §6 als Vorschlag, die Closure schreibt ihn |

## Urteil zu [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 2 (Plan trägt
Architect-Entscheid)

Der Plan trägt ihn. Nr. 2 sagt „legt ab, verknüpft und vergleicht die gemeldete Version“; das Skript tut das vor dem
Laden
(Stand: Zeile des Vergleichs, Verhalten in der Handprobe belegt). Der Plan sagt das in §1 („Vor und nach dem Ablegen,
einmal ausdrücklich“), erklärt, dass Titel und Wortwahl „nach dem Ablegen“ meinen, nennt „keine Folge-ADR
(Entscheidung des Architects)“ und führt den Ausgang in §6. Die Hard Rule (Accepted nicht überschrieben) ist gewahrt;
die ADR führt zudem selbst die Prüfung der Versionen als Gate („Folgepflicht … ein Gate, das die Versionen …
vergleicht“), das `make build-tools-verify` ist. Der Slice entfernt nur ein Mehr an Verhalten, das die ADR nicht
zusagte.
Zwei Reste, die das Urteil nicht kippen, stehen als V-1 und V-3.

## Befunde

| # | Stufe | Befund |
|---|---|---|
| V-1 | LOW | Plan §4 widerspricht §1: „die Folge-ADR aus Punkt 4 kann parallel entstehen, der Code folgt ihr“ und die Rückführung „blockiert … Architect hält [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) Nr. 2 für Zusage und verlangt den Vergleich“ setzen eine Folge-ADR voraus, die §1 ausschließt. Der Trigger ist nach dem Architect-Entscheid entfallen, der Satz steht noch. Vor der Closure nachziehen (Plan, nicht Code). |
| V-2 | LOW | Der Beleg der drei Durchstiche ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a: `.viper.sh` ist eine Datei außerhalb der Ausnahmen) steht nirgends im Plan; die Behauptung „lief auf `294a1a80` mit Exit 0“ liegt dem Verifier nur als Aussage vor, `grep -i durchstich` im Plan und im Review ohne Treffer. Der Änderungsumfang seitdem ist belegt nur Kommentar und Doku, dennoch war die Behauptung nicht belegt, und die Bedingung „wenn belegt, nicht neu fahren“ trifft nicht zu. Darum gefahren: alle drei Exit 0 auf `dd7cb09f`. Der Mangel ist behoben, der Beleg gehört in die Closure-Notiz (Commit `dd7cb09f`, Datum). |
| V-3 | INFO | Die Historie-Zeile der Spezifikation (2026-12-03) sagt „vergleicht keine Version“, das Skript vergleicht vor dem Laden. Der Plan klärt die Lesart („nach dem Ablegen“); die Spezifikation ist nicht Gegenstand des Slice. Wer die Zeile ohne den Plan liest, versteht mehr, als gilt. Kein Handlungsbedarf im Slice. |
| V-4 | INFO | In der Handprobe endet `.viper.sh` mit Exit 2, weil `make build-fetch` bei den gekürzten Pins keine JDK findet („JDK 21.0.13.1 fehlt … ./.viper.sh“). Das ist der letzte, dokumentierte Schritt und beeinflusst die Schleifenzeilen nicht; Plan §5 erwartet allein die Zeilen der Schleife. Mit vollen Pins zu erwarten: Exit 0. Plan §5 könnte es sagen. |

HIGH 0 · MEDIUM 0 · LOW 2 · INFO 2.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `.viper.sh` ohne Kommentarzeilen seit `294a1a80` | unverändert; geprüft über den Diff (nur Kommentar) |
| `SPEC-487` Anm. 4 | unverändert seit dem Spec-Commit; Text „`.viper.sh` legt sie ab; die gemeldete Version prüft `make build-tools-verify`“ deckt das Skript |
| [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | unverändert, keine Überschreibung |
| Rest-Verhalten (`link`, Verweigerung fremder Dateien, d-check, Träger, a-check, Hooks, Build) | in der Handprobe nicht auffällig; Verknüpfungen entstanden nur in `VIPER_BIN` |
| Grüne Gates ohne Netz-Abhängigkeit | `make gates` Exit 0 |
| Dateien außerhalb Plan §3 | keine; Diff `294a1a80~1..HEAD` für slice-124 berührt `.viper.sh`, die Doku und den Plan |
| Suppression | nicht gefunden |

## Offen für die Closure

Plan §7 (Closure-Notiz mit Steering-Loop-Eintrag), Ausgänge aus §6 (PATH-Verdeckung als akzeptiert mit den drei
Verweisen),
Nachzug V-1, Beleg V-2 samt Handprobe-Stand `dd7cb09f` in der Notiz, und die Häkchen der Zeilen 1, 2, 3, 5, 6.
Geändert hat dieser Lauf allein das Häkchen der DoD-Zeile 4 im Plan und legt diesen Report an.
