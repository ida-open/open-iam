# Review-Report: slice-816 und ADR-0241 — 2026-12-30

**Review-Art:** Design und Plan mit Nachschau

**Gegenstand:** Gemeinsamer Entwurf von
[ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md),
ADR-Index und Spezifikation auf Basis von
`a56478e38` auf `main` sowie der Plan von slice-816. Die feste Kopie der Nachschau trägt die Git-Blob-ID
`c1b90d7e3c6d86a8b6219275e9f4134c8e564f7b` für den Plan.

**Skill:** `.harness/skills/reviewer.md` Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- slice-816 §§1–8, `AGENTS.md` §§3–6, `.claude/agents/reviewer.md` und `harness/README.md`.
- [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-FA-22](../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises),
  [ARC-037 bis ARC-040](../../spec/architecture.md#e2e-verifikationsarchitektur).
- [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md) und
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) im Entwurf.
- [Paarproben](../plan/adr/belege/0239/README.md), Review und Nachschauen zu
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  Übergaben zu slice-316 und slice-648 sowie Pilotbericht mit Laufnachweisen zu slice-304.

## Abgleich

Die Suche über die gesamte Spezifikation nach `SPEC-542`, `SPEC-540`, `e2e-embedded`, `durchstichTest`,
`durchstich-abdeckung`, `Target-Paar`, `E2E-Läufe`, `Rechnerprofil`, `RAM-Budget` und `Laufnachweis`
führt für die Aufteilung zu [SPEC-542](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
Anm. 10 Nr. 1. Nr. 5 bis 7, SPEC-054 und SPEC-088 halten Stempelprüfung, Auslöser und Reihenfolge.
SPEC-540 Anm. 9 gilt für den seriellen Messlauf. SPEC-086 bis SPEC-089, SPEC-121 Nr. 4 und SPEC-283 Nr. 4
halten Testumgebung, Fristen, Status und Berichte. Der Entwurf ändert allein die in „Schärft“ genannte Stelle.

Die serielle Kontrolle und beide Gruppen des Piloten weisen zusammen jeweils 470 Fälle in 90 Klassen aus.
Die Zeitdifferenz beträgt 948 Sekunden. Die beiden geänderten Arbeitsbäume tragen unterschiedliche Digests.
§1 begrenzt die Aussage der Messung entsprechend. §2 A trägt Profil und Isolation, B den aktuellen Fallbestand,
C den gemeinsamen Beleg am selben Stand. Die Freigabe zur Vorarbeit in §6 lässt die Annahme der ADR offen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Seriell ausgeführte Gruppen mit getrennten Umgebungen können dieselben Ergebnisse liefern. Der Erstplan misst die Überschneidung der Testfälle nicht. | [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Entscheidung | slice-816 §3 · „Gleicher Stand und gleiche Ergebnisse“ | nein, Messprobe | Tragende Stelle ohne Fall |
| F-2 | MEDIUM | Die Proben unter dem Budget-Runner erfassen einen direkten Start zweier Gruppen mit veralteter Freigabe nicht. | [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 1 | slice-816 §3 · „unter dem Runner“ | nein, Startprobe | Wächter-Rand |
| F-3 | MEDIUM | Eine sofortige Abweisung bei belegtem Budget oder der Vorrang eines neuen Vorabtests vor einem wartenden Abschluss bleibt im Erstplan unentdeckt. | [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Startentscheidung Nr. 5 | slice-816 §3 · „Vor dem Start zwei Gruppen, eine oder warten“ | nein, Startprobe | Tragende Stelle ohne Fall |

## Nachschau

- **F-1 geschlossen.** §3 B fordert positive Überschneidung einzelner Testfälle über beide Prozesse.
  Serielle Tests und bloße Überlappung beim Aufbau sind Gegenproben.
- **F-2 geschlossen.** §3 A prüft den direkten Aufruf ohne Runner und mit fehlender, fremder oder
  abgelaufener Reservierung. Eine Umgebungsvariable oder ein alter Beleg allein darf keine zwei Gruppen starten.
- **F-3 geschlossen.** §3 A prüft erneutes Messen unter der Startsperre, Warten und Vorrang nach der Freigabe.
- Der Hinweis zur Zeitgrenze ist erledigt.
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) Nr. 4 trennt die Laufzeitgrenze
  aus [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) Nr. 2
  von fachlichen Fristen aus SPEC-087 und den Berichts- und Statusregeln.
- §2 B und der Pfad zur Budgetprüfung in §3 sind in der nachgezogenen Fassung geprüft.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| ADR-Index, Bezug, Alternativen, Schärft-Feld und Decken-Regel | Ohne Befund, keine Historienzeile im Spec-Entwurf |
| Budget und Isolation | RAM einschließlich Diensten, CPU-Einzelgrenzen, Abbruch, Restbestände und Paarfreigabe erfasst |
| Fallauswahl und Nachweis | Tag-Filter, neue Klassen, Methoden, Parameterinstanzen und ein Eintrag für `durchstichTest` erfasst |
| Build und Abschluss | Sollform und Beispiel B41, Agent, Keycloak, Pflichtläufe und Sensorpflege berücksichtigt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3, alle geschlossen |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Wächter-Rand

## Verdikt

**Merge-blockierend:** nein. Die Nachschau schließt alle Planbefunde. ADR und Spec-Entwurf können dem
Auftraggeber zur Annahme vorgelegt werden.

**Übergabe:** An Planner und Architect. Das Review prüft Entwürfe und Prüfformen. Es gab keinen Build,
keine Ausführung der geplanten Proben und keine Verifikation der Umsetzung.
