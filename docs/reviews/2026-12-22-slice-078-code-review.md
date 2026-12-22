# Review-Report: slice-078 — 2026-12-22 (Code)

**Review-Art:** Code — geprüft gegen Plan, ADRs, Spezifikation und Hard Rules.

**Gegenstand:** slice-078, Zweig `slice-078`, Diff `8e8e14c2b..18b1f5320`

**Skill:** `.harness/skills/reviewer.md` @ Version 16 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

**Eingangs-Kontext:**

- Plan slice-078; Plan slice-606 (Überschneidung bei den Zonen)
- [ADR-0021](../plan/adr/0021-workflow-engine.md), [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f) und Nr. 8
- [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- SPEC-076, SPEC-082, SPEC-279, SPEC-283 Nr. 6 und 7, SPEC-388 Nr. 7 b), SPEC-432, SPEC-454
- `AGENTS.md` (Hard Rules)

**Eigene Läufe** in einer Wegwerfkopie von `18b1f5320`, mit dem gepinnten a-check:

- `tools/repo/architecture-fixtures.sh`: Exit 0, 43 Beispiele, 73 Befunde wie erwartet.
- 37 Probedateien gegen beide Regeln, Ergebnis unter „Proben“.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Steht in einer mehrzeiligen Rohzeichenkette (Kotlin) oder einem Textblock (Java) ein `/*` ohne `*/`, etwa das Pfadmuster `/api/**`, meldet a-check danach keinen der neuen Namen mehr, bis ein `*/` folgt. Ein REST-Adapter der Referenzanwendung mit `import …blf.api.*`, diesem Pfadmuster und `class X(val v: ProcessStepPort)` bleibt grün, ebenso ein IAM-Modul mit `PseudonymVault`. Die Grenze steht weder in SPEC-082 noch in der Sensor-Beschreibung; deren Nr. 12 sagt „Geprüft wird der Name je Zeile, auch in einer Zeichenkette“. Das Muster zu `AuditLog` (mit `strings: ignore`) meldet in derselben Lage, `forbidden_constructs` nicht. Der Bestand hat keine solche Stelle. | Reviewer-Skill „Wächter-Rand“; [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) | `harness/sensors/architecture-check.md` · „Geprüft wird der Name je Zeile,“ (Z. 198); `.a-check.yml` Z. 339, 342 | ja — Beispiel in `make architecture-fixtures` | Randform des Wächters weder Fall noch Grenze |
| F-2 | LOW | Ein `typealias` in einer Zone (`typealias EngineKeys = PseudonymKeyProvider` in `blf-engine`) und seine Nutzung in `blf-policy` bleiben ohne Befund, ebenso wäre es bei einer Unterschnittstelle. Spezifikation und Skill decken das mit „ohne Namen“ dem Sinn nach, ihre Klammern und die Sensor-Beschreibung nennen nur inferierten Typ und weitergereichtes Objekt. | Reviewer-Skill „Wächter-Rand“ | `harness/sensors/architecture-check.md` · „Ohne Befund bleiben auch ein inferierter Typ“ | ja — Probe | Aufzählung einer Grenze unvollständig |
| F-3 | LOW | Der Einleitungssatz zu `HEX-03` sagt weiter, geprüft werde „allein, was [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) trägt: Ein Driving Adapter ruft Driving Ports auf und nennt keinen Driven Port“. b) verbietet jetzt einen Driving Port, gestützt auf SPEC-454 Nr. 9. f) begründet das Fehlen eines weiteren Verbots damit, dass das Lastenheft es nicht trüge. Der Absatz nennt nicht, dass `ProcessStepPort` auf einer anderen Grundlage steht. | SPEC-279 Nr. 4, SPEC-454 Nr. 9 | `spec/specification.md` · „Geprüft wird der Name, nicht der Aufruf, und allein, was“ | nein | Einleitungssatz nach Ausnahme nicht nachgezogen |
| F-4 | LOW | Die Zeile von `make architecture-fixtures` nennt als grüne Gegenproben allein die zu Audit. Mit den Beispielen 42 und 43 kommen grüne Gegenproben zu Pseudonym-Ports und `ProcessStepPort` hinzu; die Zeile ist im Diff nicht nachgezogen, und §3 des Plans führt sie nicht. | `AGENTS.md` §4 | `harness/README.md` · „grünen Audit-Gegenproben“ | nein | Target-Zeile nicht nachgezogen |
| F-5 | INFO | Die Zeile zu `ARCH-NEG-11` weist mehr ab als der Fall in SPEC-082: Er nennt Connector, IAM-Modul der Anwendungsschicht und Lesepfad; die Zeile trifft auch die Referenzanwendung außerhalb von `komposition`, die übrigen Adapter und `open-iam-testing`. SPEC-082 zählt die erlaubten Orte nicht auf. Ebenso ist das Paket der Messkomposition (SPEC-283 Nr. 7 b)) heute rot, obwohl es Verdrahtung ist. slice-606 verschiebt `BlfModelComposition.kt` dorthin, die `PostgresPseudonymVault` nennt, führt in §3 aber nur die Orte zu `ARCH-NEG-29` und `ARCH-NEG-30`. Die Frage der erlaubten Orte liegt beim Architect. | SPEC-082, SPEC-283 Nr. 7 | `.a-check.yml` Z. 339, 342 | ja — `make architecture-check` nach dem Umzug | Regel weiter als ihre Festlegung |

## Proben

| Form | Ergebnis |
|---|---|
| Typalias außerhalb der Zone, Sternimport mit Nutzung (Kotlin, Java), voll qualifizierter Name, Name in Backticks, Name auf Folgezeile, Name nach Blockkommentar | Befund |
| `//`, `/*` oder `"` in einer einzeiligen Zeichenkette, Rohzeichenkette oder einem Zeichenliteral davor | Befund |
| `/*` ohne `*/` in mehrzeiliger Rohzeichenkette, Textblock oder in `"${"/*"}"` davor | kein Befund (F-1) |
| Typalias aus der Zone, Nutzung außerhalb | kein Befund (F-2) |
| Gleichnamiger eigener Typ | Befund (als Fehlbefund benannt) |
| `ProcessStepPort` in `blf-spring-boot-starter` und im Consumer-Paket von `blf-messaging-nats` | Befund |
| Worker von `blf-process`: ausgeschriebener Name | Befund |
| Worker von `blf-process`: Sternimport | kein Befund, benannt in SPEC-279 Nr. 4 e) |
| Java-Klasse im Paket `komposition` | Befund, strenger als Kotlin, wie bei den Audit-Zeilen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/specification.md`, SPEC-279 Nr. 4 b), f) und `HEX-03` | Präzisierung, keine neue Festlegung: SPEC-454 Nr. 9 verbietet den Import jedem Driving Adapter außer dem eines Prozess-Adapters, Nr. 2 d) nennt allein dessen Worker, und Nr. 2 b) ordnet die Pakete `adapter.driving` als Driving Adapter ein. „Jeder Driving Port ist zulässig“ widersprach dem; der Diff löst das zur strengeren Stelle auf. Nichts wird gelockert (`AGENTS.md` §3.6): kein Name entfällt aus einer Liste, keine Zone wächst |
| `spec/specification.md`, gleiche Festlegung an anderer Stelle | gesucht nach `ProcessStepPort`, `PseudonymVault`, `PseudonymKeyProvider`, `ARCH-NEG-11`, `ARCH-NEG-20`; gelesen SPEC-076, SPEC-082, SPEC-236, SPEC-279, SPEC-388 Nr. 7 b), SPEC-432, SPEC-454, SEC-95, THR-073; kein weiterer Widerspruch. Decken-Regel gehalten |
| `tools/repo/architecture/beispiele/` | jedes Beispiel trifft genau seine Zeile; das Protokoll der Mutationen zeigt jede Zelle der Matrix rot, auch K8, S5 und `blf-micronaut`. Die Lage unter `kompositionsnah` hält das Trennzeichen am Ende der Zone |
| `.a-check.yml`, Zonen gegen Bestand | jede Zone hat Bestand oder Beispiel, beide Ports haben keine Teil-Schnittstelle |
| `.harness/skills/reviewer.md` | Version erhöht; es entfällt nur, was die Zeilen halten, der Rest ist benannt |
| Kommentare (`AGENTS.md` §3.7), Suppression, Stempel | geprüft, ohne Befund; der Stempel stammt aus dem Lauf, der Satz ist auf demselben Stand nachgefahren |
| Plan gegen Diff | geprüft, ohne Befund außer F-4; Matrix, Satztabelle und Tabelle in §7 stimmen mit Konfiguration und Beispielsatz überein |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Randform des Wächters weder Fall noch Grenze · Aufzählung einer Grenze unvollständig ·
Einleitungssatz nach Ausnahme nicht nachgezogen · Target-Zeile nicht nachgezogen · Regel weiter als ihre Festlegung

## Verdikt

**Merge-blockierend:** ja — allein F-1. Die Lücke liegt im Werkzeug und trifft auch ältere Zeilen; unbenannt sagt das
Grün hier mehr zu, als der Lauf hält. F-2 bis F-5 blockieren nicht.

**Übergabe:** Findings an den Implementer, F-5 zusätzlich an den Architect und an slice-606. Die Finding-Klassen gehen
in §7 des Slice. DoD und Spezifikation prüft der Verifier.

## Nachschau — 2026-12-23

**Gegenstand:** `f70ef5876..2886d4125` · **Skill:** Version 17 · **Modell:** claude-opus-5-6

Eigene Läufe in einer Wegwerfkopie von `2886d4125`: `tools/repo/architecture-fixtures.sh` Exit 0 (43 Beispiele, 73
Befunde wie erwartet), dazu zehn Probedateien und zwei veränderte Konfigurationen.

| ID | Ausgang | Beleg |
|---|---|---|
| F-1 | behoben als benannte Grenze | Nr. 13 der Sensor-Beschreibung stimmt in jedem geprobten Satz: `/*` und `//` in mehrzeiliger Zeichenkette, Code hinter dem schließenden `"""`, Zeichenkette in einer Vorlage, Java auch mit `strings: ignore`, `forbidden_constructs`, Datei-Annotation vor dem Import. In Kotlin meldet das Muster zu `AuditLog` weiter. Die Begründung in §6 des Plans trifft zu: Ein Muster auf `/*` trifft eine einzeilige Zeichenkette, nicht die mehrzeilige; ein Muster auf `"""` trifft den Bestand; eine zweite Zeile mit `strings: ignore` schließt Kotlin, nicht Java, meldet doppelt und widerspricht [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 3 f) |
| F-2 | behoben | Typalias und Unterschnittstelle stehen in SPEC-082, Skill und Sensor-Beschreibung |
| F-3 | behoben | Einleitung und f) nennen für `ProcessStepPort` die eigene Grundlage; [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) „Fortsetzung durch einen Prozess-Adapter“ trägt sie |
| F-4 | behoben | Target-Zeile nennt die Gegenproben zu Audit-, Pseudonym- und Prozess-Ports |
| F-5 | beantwortet | SPEC-082 „Orte in der Referenzanwendung“ stimmt mit beiden Zonen überein: `komposition` und `src/durchstich/`. Die Orte der Messkomposition kommen mit slice-606; dessen §3 nennt weiter nur `ARCH-NEG-29` und `ARCH-NEG-30` |

`src/durchstich/` für `ARCH-NEG-20` weitet die in diesem Slice neue Zeile vor ihrer Übernahme und lockert keine
geltende Schwelle; das Beispiel `B43ErlaubterDurchstich.kt` hält die Zone, ihre Mutation ist rot.

**Neu, nicht blockierend:**

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6 | LOW | SPEC-082 und §6 des Plans nennen von der Grenze allein das `/*` in einer mehrzeiligen Zeichenkette. Der Rest der Zeile nach `//` und die Zeichenkette in einer Kotlin-Vorlage stehen nur in Sensor-Beschreibung und Skill. | Maintainability | `spec/specification.md` · „einem `/*` in einer mehrzeiligen Zeichenkette“ | nein | Aufzählung einer Grenze unvollständig |

**Verdikt der Nachschau:** nicht merge-blockierend. Offen bleiben F-6 und der Hinweis an slice-606.
