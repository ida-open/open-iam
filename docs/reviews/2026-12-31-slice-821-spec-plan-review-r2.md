# Review-Report: slice-821, Nachschau — 2026-12-31

**Review-Art:** Plan, Nachschau zu Spezifikationstext und Plan vor dem Bau.

**Gegenstand:** Commits `82fef5134` (`spec/specification.md`, `SPEC-542` Anm. 10 Nr. 1) und `52e370334` (Plan von
slice-821) auf dem Zweig `slice-821`. Code liegt noch nicht vor.

**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Erster Report (`ee8292d98`) mit F-1 bis F-11, Plan von slice-821, `SPEC-542` Anm. 10 Nr. 1, `SPEC-513` Anm. 6
- [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md), `AGENTS.md`
- `embedded.py`, `durchstich.sh`, `durchstich-schema.sh`, `e2e-lauf.sh`, `e2e-report.sh`, `gradle.sh`, `stempel.sh`,
  `worktree-add.sh`, `referenzanwendung/build.gradle.kts`, der Quellsatz `durchstich`

---

## Ausgang der Befunde

| ID | Ausgang | Beleg |
|---|---|---|
| F-1 | behoben | `"docker"` und `openiam.embedded` treffen vier Dateien. Ohne `KeycloakDurchstichTest` bleiben `ArchivePostgresFixture`, `DerivedSchemaProbe` und `EmbeddedSession`, wie der Plan sagt. Nachgezählt ohne Merges: 139 Commits bisher, 15 neu. |
| F-2 | behoben | b) gilt in jeder Phase, d) nur, wenn b) nicht greift. Beginn ist die Einrichtung der zweiten Umgebung; `durchstich.sh` schreibt `2/project` unmittelbar vor deren Start. |
| F-3 | behoben | Die Fallmenge steht nicht mehr in b), sie folgt c). |
| F-4 | behoben | Die Zeile liegt je Arbeitsbaum, ein fremder roter Lauf überschreibt sie nicht. Löschen und Zeile stehen vor der Freigabe des Platzes. Ränder in N-1. |
| F-5 | behoben | c) und der Weg in §3 B sagen, dass die Kontrolle kein Abschlusslauf ist und der Slice zurückgeht. |
| F-6 | behoben | Die Übersetzung endet im Gradle-Aufruf des Schemas vor den Testprozessen, der Freigabelauf misst sie ohne Vorstand. |
| F-7 | behoben | Alle drei Dateien sind fest gebunden. |
| F-8 | behoben | `gradle.sh` bleibt unverändert, die Abdeckungsmessung behält ihren Heap. Die Reihenfolge der Läufe steht im Plan. Rest in N-2. |
| F-9 | behoben | Zelle „Abbruch verhindert Freigabe“. |
| F-10 | behoben | Spezifikation und Plan nennen den Wechsel des Grundes, der Satz der Bauanleitung wird ersetzt. |
| F-11 | behoben | §6 nennt die Grenze der Erkennung. |

## Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Zwei Ränder der Zeile `kontrolle` fehlen. `execute` löscht `lauf.tsv` nach dem Buchen, erst `e2e-lauf.sh beginn` legt sie neu an. Endet die Kontrolle dazwischen oder durch SIGTERM, hängt die Zeile an einem Weg ohne Zelle. Ein direkter Aufruf von `make e2e-embedded` am selben Stand räumt sie ab, ohne die Kontrolle auszuwerten; c) nennt aber den nächsten Aufruf ohne Einschränkung. | `SPEC-542` Anm. 10 Nr. 1 c) | Plan §3 B · „sonst übernimmt er die Zeile“; `embedded.py` · `(REPORT / "lauf.tsv").unlink(missing_ok=True)` | nein | Zustand mit ungeprüftem Rand |
| N-2 | LOW | Der Plan nennt nicht, welche Stempel die Änderungen unter `referenzanwendung/` ungültig machen. Es sind die Testeinheiten der Referenzanwendung und wegen der Sollform der Satz `fixtures-architecture-check`. Keine Integrationseinheit hat das Projekt in ihrer Hülle. | `SPEC-513` Anm. 6 Nr. 3 | Plan §3 · „Sollform und Beispiel zur Build-Datei“ | ja, `make stempel-check` | Nebenwirkung im Plan nicht genannt |
| N-3 | INFO | Die Ausnahme nach Tag gilt je Datei. Eine Datei, in der nur eine Methode `keycloak` trägt und eine andere in Embedded einen Dienst startet, bliebe ungebunden. Der Bestand hat keine solche Datei, beide Tags stehen an der Klasse. | Maintainability | `spec/specification.md` · „sie trägt keinen Tag, den das Target ausschließt“ | nein | Wächter-Rand |

**Korrekturvorschläge.** Sie passen in den Bau und brauchen kein weiteres Review des Plans.

- **N-1:** Die Zeile vor dem Löschen im Speicher halten und in `finally` schreiben, auch wenn `lauf.tsv` fehlt. Eine
  Zelle: SIGTERM während der Kontrolle, der nächste Aufruf ist wieder die Kontrolle. In c) „Der nächste Aufruf des
  Runners“ schreiben.
- **N-2:** Einen Satz in §3 aufnehmen. `make integration-test` übernimmt dann die gültigen Stempel.
- **N-3:** Keine Handlung nötig.

## Antworten auf die Prüffragen

- **Zeile im Laufnachweis.** Sie überlebt bis zum nächsten Aufruf. Warten, Fehlbedarf und ein abgewiesener zweiter
  Aufruf berühren die Datei nicht, weil erst `execute` nach dem Buchen löscht. Der Digest steht seit `beginn` darin,
  `build/` geht nicht in ihn ein. `make e2e-report` liest Felder nach Namen und duldet die Zeile. Nach bestandener
  Kontrolle fehlt sie, der Weg ist frei; die Freigabe ist dann erloschen. Nach roter Kontrolle bleibt der Stand seriell,
  bis er sich ändert.
- **Beginn der Gruppen.** Speicherabbruch vor dem Beginn fällt unter b), jeder andere Fehler dort unter d), danach c).
  Der serielle Rückfall bei knappem RAM hat kein `2/project` und bleibt ohne Wirkung. Der Runner muss die Datei während
  des Laufs beobachten, weil der Abbau das Arbeitsverzeichnis entfernt; das leistet seine Abfrage alle 0,25 s.
- **3 GiB ohne kleineren Heap.** Der Beleg reicht. `worktree-add.sh` legt den Cache an und übersetzt nichts, der
  Arbeitsbaum ist also ohne Vorstand. Die volle Übersetzung ist der größte Fall, spätere Vorstände übersetzen weniger.
  Wächst der Bedarf später, meldet b) den Speicherabbruch laut. `make build-fetch` darf vor `qualify` in diesem
  Arbeitsbaum nicht laufen, es übersetzt.
- **`gradle.sh` und Stempel.** Die Begründung stimmt. Das Skript steht im Rahmen jeder Einheit, `GRADLE_OPTS` entfernt
  es. Auch die Aussage zu offenen Zweigen stimmt: Mit `main` kommen passende Stempel für unveränderte Einheiten. F-8 war
  hier zu weit gefasst.
- **Build-Datei.** Sollform und Beispiel stehen im Plan, die Stempelfolge fehlt (N-2).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Geänderter Text von `SPEC-542` Anm. 10 Nr. 1 a) bis e) und Historie, Decken-Regel | geprüft, ohne Befund |
| Verträglichkeit mit [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 2, [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) | geprüft, ohne Befund, keine Folge-ADR |
| Zellen und Mutationen zu a) bis e) | geprüft, außer N-1 ohne Befund |
| Keycloak und serielles Profil | geprüft, `referenzschema` ändert sich nur mit `OPENIAM_EMBEDDED_PROJECT`, ohne Befund |
| E2E-Läufe | nicht gefahren, auftragsgemäß |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zustand mit ungeprüftem Rand · Nebenwirkung im Plan nicht genannt · Wächter-Rand

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-11 sind behoben. N-1 und N-2 nimmt der Implementer im selben Slice mit. Der
Startpunkt „Review ohne offenen Befund“ aus §4 ist damit aus Sicht des Reviews erfüllt.

**Übergabe:** Findings gehen an Verfasser und Implementer. Die DoD prüft der Verifier getrennt.
