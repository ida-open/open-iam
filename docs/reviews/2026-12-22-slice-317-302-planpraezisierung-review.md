# Review-Report: slice-317 und slice-302 — Planpräzisierung R1 — 2026-12-22

**Review-Art:** Plan-Review vor weiterem Bau.

**Gegenstand:** R1, `main` `2edfba701`, angenommener 061-Normstand `e23ef45d8`,
061-Produktstand `f4a32ce9a`, 302-Teilstand `f2cdb8e83`.
SHA-256 `c3b58cfe3c410cb02258ef89d5607db9096cc2283d11bc08a255be663ad35ef4`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- R1-Planpatch und Planner-Prüfübergabe sowie Vorausabgleich 317/572. Bestehende Pläne 061, 315, 566,
  561, 563, 562, 317, 302, 303, 312, 304, 434, 568, 569, 279 und 280; Wellenplan und Roadmap.
- SPEC-235 Nr. 1/3/4/7, SPEC-238 Nr. 1, SPEC-253 Nr. 6, SPEC-440 Nr. 5 j)–l), SPEC-461 Nr. 3,
  SPEC-542 Anm. 10 Nr. 7; die zugeordneten regulären Fach-, Audit-, PostgreSQL- und E2E-Belege.
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) (angenommener Stand).
- AGENTS.md §§3/6, Harness-Konventionen, Reviewer-Skill und Baseline v7.0.0 Modul 5/10.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | R1 ordnet die erstmalige fachliche Eindeutigkeitsprüfung im Anwendungsfall ausdrücklich dem späteren 302-Anschluss zu, während 317 schon vorher die vollständige reguläre geschützte Schreibwirkung mit gültiger Prüfreihenfolge liefert. Der vorhandene Writer bildet nur die Eindeutigkeitsverletzung der Datenhaltung ab. Damit fehlt der eigenständigen 317-Lieferung die konkrete vorgelagerte Anwendungsfallprüfung des neuen geschützten Speicherstands samt Abnahmeträger. | SPEC-253 Nr. 6, SPEC-235 Nr. 4, SPEC-440 Nr. 5 j), 317 §2 | R1 302 §3 „Nach deren Integration bindet 302 die fachliche Eindeutigkeitsprüfung vor REJECT“; 317 §3 „Der spätere vollständige 302-Anschluss … belegt die fachliche Eindeutigkeitsstufe“ | nein, Planinhalt; im Bau regulärer Fach-/PG-Nachweis | Tragende Stelle ohne Fall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Tatsächliche Vorläuferrelation 314/317/302 | geprüft, ohne Befund: `Basiskomposition.bindPseudonymEquality` trägt den Vergleich der geführten Bestandswerte; `EngineObjectWriter.plan` liefert auch in `f4a32ce9a` keine neuen Gleichheitsformen. 317 bildet die tatsächlichen neuen geschützten Werte, 302 nutzt sie im regulären späteren REJECT-Writer. |
| Ordentliche Abgrenzung der Teilstände | geprüft, ohne Befund: die REJECT-Annahme, die 302 im eigenen Zweig gebaut hat, wird nicht isoliert auf main veröffentlicht. 317 kann am dann geltenden integrierten Produktstand seinen eigenständigen Schreibgegenstand schließen. Der 302-Anschluss muss danach sämtliche zugeordneten Regelwirkungen liefern. |
| Scope und Lieferpunkte | geprüft, ohne Befund außer F-1: sämtliche ursprünglichen §2-Zeilen sind in beiden Plänen unverändert. Die geänderten §3-/§4-/§5-Stellen verankern denselben Lieferwert, keine neue Norm und keine Teil-Closure. |
| Dateiübergaben und Zyklen | geprüft, ohne Befund: 315 und 566 beanspruchen tatsächliche Objekt-/Prozess-/Kompositionsdateien; 561/563/562 bauen die bereits priorisierten Urheberwege. Ihre Vorrangregel ist auf tatsächlich gemeinsame Dateien begrenzt. 434/568/569 behalten ihren eigenen Ausschluss paralleler Engine-Hauptquelltextänderungen, werden nicht zu neuen Vorbedingungen. Kein gerichteter Rückverweis 317 → 302 → 317 im Start-/Closure-Graphen festgestellt. |
| WIP und nachfolgende Slices | geprüft, ohne Befund: kein Anspruch oder Closure eines bloßen 317-Teilpakets. Die Regel-/Runtime-Folge 302 → 303 → 312 → 304 → 290 → 567 bleibt, 279/280 erhalten die zuvor geschuldete vollständige 317-Lieferung. 572 wird nicht umgeplant. |
| Fach-, Audit-, Versions-, Rollback- und E2E-Pflichten | geprüft, ohne Befund außer F-1: die ursprünglichen gelieferten §2-Pflichten einschließlich PSEUDO-E2E-011, SEC-530, PG, regulärer Prozessbefehle und Dokumentationskorrektur sowie REG-E2E-013, Standherkunft und Sperren bleiben vollständig in ihren jeweiligen Plänen. Die globale Closure-Regel für alle durch Referenzanwendungsänderungen ausgelösten bestehenden E2E-Targets gilt weiterhin für 317; 302s explizite Closure-Zeile bleibt unverändert. |
| §3-Pfad-Kandidaten | geprüft, ohne Befund: sämtliche konkret genannten Produktions- und Testdateien existieren auf der geprüften Basis. Der genaue Bestand beider Kompositionen und tatsächlicher Writer-/Portverträge ist vor Anspruch anhand des dann integrierten Standes zu bestätigen, wie in der Übergabe benannt. |
| Basis und Patch | SHA-256 unabhängig bestätigt; `git apply --check --whitespace=error-all` auf `2edfba701` und dem 302-Teilstand `f2cdb8e83` erfolgreich. Auf einer eigenständig aus `main` gelesenen festen Plankopie lief zuerst der 566/312-Planpatch R2 (SHA-256 `851d7b84b6d67c2cbf7654559e9011e5c1e2cf87dae57a3a2bfb3e985bf81c91`), anschließend der Apply-Check für 317/302 R1 erfolgreich. |

Suchausdrücke: `SPEC-235`, `SPEC-238`, `SPEC-253 Nr. 6`, `SPEC-440`,
`SPEC-461`, `Eindeutigkeit`, `UNIQUENESS_VIOLATED`, `PlannedObjectChange`,
`bindPseudonymEquality`, `afterEqualityForms`, `PSEUDO-E2E-011`, `SEC-530`, die genannten Slice-Kennungen.
Lesender Planreview. Keine Produktläufe und keine Repository-Änderung.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall

## Verdikt

**Merge-blockierend:** ja, bis zum konkreten F-1-Abgleich der 317-Eindeutigkeitsstufe und ihrer Abnahme.
Die Vorläuferrelation und die bestehenden Liefer- und Schreibübergaben sind sachlich bestätigt.
Der Befund betrifft allein die Zuordnung einer bereits geltenden Pflicht zum tatsächlich zuerst liefernden
regulären Writer.

**Übergabe:** Planner für R2. Danach eine gezielte unabhängige Nachschau des korrigierten Diffs. 
Anschließend die konkrete Planfreigabe.
