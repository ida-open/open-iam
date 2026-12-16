# Review-Report: slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken — 2026-12-16

**Review-Art:** Code-Nachschau zur nativen Nacharbeit.

**Gegenstand:** `slice-338`. Prüfdiff `ba5065527..aa4eed92c`, Laufstand `c93659bb9`,
Plan- und Stempelbindung `4b5ef3c3b`.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16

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

- `slice-338` §1 und §3, [Spezifikation](../../spec/specification.md) mit `SPEC-441` Nr. 4 b), c) und Nr. 6 h).
- [Architektur](../../spec/architecture.md) mit `ARC-009` und `ARC-072`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- `AGENTS.md` §3.8 und §4. [Code-Review der Teillieferung](2026-12-16-slice-338-teillieferung-review.md)
  und [Verifikation der Teillieferung](2026-12-16-slice-338-teillieferung-verifikation.md), V-1.

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.
Die Nachschau enthält keine neuen Findings. F-1 bis F-3 aus dem Review der Teillieferung bleiben behoben.

## Nachschau

- **Zeilensperre.** `ObjektUndRelationsspeicherIntegrationTest` liest mit `forUpdate`, beobachtet den vom Halter
  blockierten regulären Schreibzugriff in PostgreSQL und bestätigt den erfolgreichen Versionswechsel nach dem
  Commit. Die Kontrolllese prüft den noch festgeschriebenen Zustand. Warteproben, SQL-Abfragen und Futures sind
  begrenzt. Transaktionen und Executor werden geschlossen.
- **Objektlöschung.** `ObjektUndRelationsspeicherIntegrationTest` prüft den Fortbestand von Objekt und
  Berechnungsstand bei veralteter Version. Beim passenden Löschen sind beide in der Löschtransaktion entfernt,
  für eine unabhängige Lese-Transaktion bis zum Commit sichtbar und danach gemeinsam abwesend.
- **Relationseindeutigkeit.** `PersistenzVertragsfaelleTest` prüft den doppelten Primärschlüssel einer
  registrierten Relation mit vorhandenen Enden und ohne `max` 1. Der Adapter meldet `UNIQUENESS_VIOLATED`.
  Die festgeschriebene Relation bleibt im anschließenden Lesen erhalten.

Die drei Fälle nutzen reguläre Adapterzugänge. Ihre Tags zu Sperre, Versionsvergleich, Berechnungsstand und
Eindeutigkeitsmeldung entsprechen den beobachteten Folgen. Der Diff der Nacharbeit umfasst Integrationsfälle, Plan,
Testbindung, Matrix und erzeugte Stempel. Die Produktionsquellen bleiben gegenüber der geprüften Teillieferung gleich.

## Laufbeleg

`make integration-test-blf-persistence-postgresql` endete auf `c93659bb9` um 05:11:19 MEZ am 16. Dezember 2026
mit Exit 0. Die 30 JUnit-Suiten melden auf JDK 21 insgesamt 142 Tests, 0 Fehler und 0 übersprungene Tests.
Alle drei neuen Methoden sind einzeln als bestanden belegt. Die DDL-Einheit übernahm ihren gültigen PASS.
Der Hash des frischen Integrationslaufs stimmt mit dem auf `4b5ef3c3b` eingecheckten Stempel überein.

`git diff --check ba5065527..c93659bb9` und `git diff --check c93659bb9..4b5ef3c3b` endeten mit Exit 0.
`4b5ef3c3b` ergänzt die beobachteten Ausgänge in §3 und §7 sowie den vom Lauf geschriebenen Integrationsstempel.
Die bereits geprüften Testquellen und Sensorpfade sind auf beiden Ständen gleich.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Nativer Quellsatz von `blf-persistence-postgresql` | Geprüft, ohne Befund. |
| Plan und Sensorbindung | Geprüft, ohne Befund. |
| Plan- und Stempelbindung auf `4b5ef3c3b` | Geprüft, ohne Befund. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Review-Urteil:** Die native Nacharbeit auf `c93659bb9` mit dem Belegstand `4b5ef3c3b` ist konform.
Die Bestätigung von V-1 und der DoD liegt beim unabhängigen Verifier.
