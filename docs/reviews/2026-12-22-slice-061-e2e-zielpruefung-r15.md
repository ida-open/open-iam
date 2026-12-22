# Review-Report: slice-061 E2E-Zielprüfung R15 — 2026-12-22

**Review-Art:** Code, gezielte Prüfung der zwei E2E-Korrekturen gegen Plan, Entscheidungen und Konventionen.

**Gegenstand:** `3027edee8..872cda42b`, fester Commit `872cda42b25d0c34f56bfd7a69087b205b88bd3b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** Codex · **Datum:** 2026-12-22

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

- slice-061 §2/3,
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) und
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md), SPEC-402 Nr. 7 und 9, SPEC-309,
  SPEC-386 Nr. 4 f), 5, 8 b) und 9 a),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), ARC-004/087.
- AGENTS.md §3 und 6, `harness/README.md` §Sensors, `harness/conventions.md`,
  v7.0.0 · `regelwerk/modul-10-review-harness.md` §Reviewer berichtet auch, was er nicht gefunden hat.
- Vorheriger gezielter Review vom 2026-12-22 auf `dab60d80f`, R14-E2E-Laufbelege
  `/tmp/061-closure-e2e-r14-fail`, unabhängiger fachlicher Architect-Abgleich der zwei offenen Ursachen,
  R15-Laufprotokolle `/tmp/061-closure-*-r15.log`.
- Zielprüfung auf festem Diff und tatsächlichen vorhandenen Laufbelegen. Die Produktdateien sind im Diff unverändert.

## Findings

Keine konkreten Findings im geprüften Diff.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `MutationRightsBackgroundPostgresTest.kt`, `MutationRightsFixture.kt`, `MutationRightsModel.kt` | geprüft, ohne Befund. R14 meldet die direkte Schutzabweisung im regulären Befehl. Die Änderung prüft diese Abweisung ausdrücklich, einschließlich unveränderten Objektbestands, Zähler, Aufträgen, Ausgängen und REJECTED-Audit. Der separate reguläre Aktivierungsanlass für den Worker nutzt die wirkliche Regelannahme, signierte Freigabe und Aktivierung. Der daraus tatsächlich materialisierte Auftrag wird anhand der Aktivierungsfassung bestimmt. Der Fall prüft PENDING und COMPLETED, Aktivierungsurheber, fehlendes unknown, unbestimmten Wert und Vermerk, objektbezogenes REJECTED-Audit sowie den gegen die vorab gelesenen Herkunftsträger verglichenen gespeicherten Stand und die unveränderte Auftragsmenge am geprüften Objekt. Rollenbestand und Relation bleiben geprüft. Die anderen direkten und mehrstufigen Hintergrundfälle bleiben erhalten. |
| `RegistryLegacyDurchstichTest.kt` | geprüft, ohne Befund. Das R14-XML belegt fehlende Kataloginitialisierung im regulären Relationsschreiber. Die lokale Schemafixture ergänzt die vollständige physische Legacy-Inventur, deren Typ- und Relationsbestand mit `LegacyStandCauseSetup.inventory()` übereinstimmt. Die reguläre Katalog-Einrichtungsfunktion schreibt Manifest und Prüfwert. Ursprüngliche Versions-, Relations-, Übertragungs- und reguläre Writer-Orakel bleiben erhalten. |
| `harness/README.md`, `harness/sensors/durchstich.md` | geprüft, ohne Befund. Die Sensorbeschreibung führt die direkte Schutzabweisung und eigenständige reguläre Aktivierungsverarbeitung. Der Gate-Index folgt der Testbindung. |
| R14-E2E-Lauf und R15-Sensorbelege | geprüft, ohne Befund. R14-HEAD `3027edee8` und 209 Fälle mit 2 FAIL sind aus HEAD-Datei, Laufprotokoll und XML ersichtlich. Die zwei R15-Teststempel stimmen mit den tatsächlichen gelaufen-PASS-Meldungen für die Referenzanwendung beider JDKs überein. Das Testprotokoll enthält die Durchstich-Kompilation. R15 meldet 596 Vertragsfälle PASS/0 FAIL, 5 Integrationseinheiten PASS, 3043 getaggte Fälle/0 Befunde, 3531 geprüfte Formen/0 Befunde je JDK, 0 Dokumentationsbefunde und 0 SOLID FAIL. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein. Die zwei beobachteten E2E-Fehlerursachen sind im gezielten Korrekturdiff fachlich
zugeordnet und die Prüforakel sind getragen. Das Produktverhalten auf dem R15-Stand wird durch den regulären erneuten
Embedded-Durchstich überprüft. Die tatsächlichen E2E-Ausgänge, die verbleibende Gate-Ausführung und die unabhängigen
Verifikationsbelege sind weiterhin Closure-Voraussetzungen.

**Übergabe:** Implementer und Koordination, Ergebnis zur fortlaufenden regulären Abnahme. Dieser gezielte Code-Review
wurde lesend durchgeführt und verwendet die vorhandenen Laufbelege. Der vollständige Verifikationsbericht bleibt das
eigenständige DoD-Artefakt.
