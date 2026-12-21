# Review-Report: slice-564 — Test-Fixtures-Kante — 2026-12-21

**Review-Art:** Code, statischer Abgleich der Test-Fixtures-Kante gegen Entscheidungen und Konventionen.

**Gegenstand:** `slice-564`, `f8fcb93ddb4de1ca3c6681b4dbee7e855fd0bc4f`; Kante eingeführt auf `77f5d8242`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6.2-sol · **Datum:** 2026-12-21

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

**Eingangs-Kontext:**

- `slice-564` am geprüften Stand; `referenzanwendung/build.gradle.kts` und `.a-check.yml`.
- [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)
  Nr. 2, Alternative A4, Fitness Function; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1.
- [ADR-0015](../plan/adr/0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md), Alternative C.
- `SPEC-061`, `SPEC-107`, `SPEC-110`, `SPEC-542` Anm. 10 Nr. 1, `SPEC-082` (`ARCH-NEG-33`).
- [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- `harness/sensors/architecture-check.md`, §Grenze (fehlende shapes-Zeile der Referenzanwendung).
- `AGENTS.md` (Hard Rules)

---

## Findings

Jedes Finding folgt dem Output-Schema des Reviewer-Skills.
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Referenzanwendung bindet Test-Fixtures von `blf-testing`; die geltende Entscheidung lässt diese Testkante allein für die vier IAM-Anwendungsmodule zu. | [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) Nr. 2 a–c, Fitness Function; SPEC-061 | `referenzanwendung/build.gradle.kts` Z. 39 · `testImplementation(testFixtures(project(":blf-testing")))` | nein — statischer Abgleich; `make architecture-check` hat für diese Build-Datei keine shapes-Zeile | Testkante außerhalb der erlaubten Modulmenge |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Deklarierte Kante der Referenzanwendung | `testImplementation`, keine neu hinzugefügte produktive Konfiguration. |
| Geltende Abhängigkeitsentscheidung | Index: Accepted; keine Deckung der Referenz-Testkante belegt. |
| Teststufen | SPEC-542 Anm. 10 Nr. 1 geprüft; der Mehrmodul-Fall hat dort keinen Unit-Ort im Fachmodul. |
| Prüfdeckung der konkreten Kante | Die Sensorbeschreibung benennt die fehlende shapes-Bindung. |

Die Untersuchung beschränkt sich auf die Architekturabhängigkeit und Teststufen. Es wurden keine Tests ausgeführt
und keine Produktänderungen vorgenommen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Testkante außerhalb der erlaubten Modulmenge

## Verdikt

**Merge-blockierend:** ja (HIGH, Abweichung von einer angenommenen Architekturentscheidung).

**Übergabe:** Der Befund gehört in den laufenden `slice-564`. Der Architect prüft eine mögliche gemeinsame
Folgeentscheidung für eine eng begrenzte Test-Fixtures-Kante sowie die Unit-Bindung der Referenzanwendung gegen
vertragstreue in-memory Fakes. Eine solche Folgeentscheidung ist auf dem geprüften Stand nicht angenommen.
Eine Freigabe erfordert einen nachprüfbaren Testklassenpfad, einen Architekturbeleg und die fortgeltenden
Pflichten für Adapterintegration und E2E gegen reale Testumgebungen. Die Verifikation der Slice-DoD ist nicht
Gegenstand dieses Reviews.
