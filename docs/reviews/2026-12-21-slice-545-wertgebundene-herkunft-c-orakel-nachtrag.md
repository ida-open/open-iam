# Review-Report: slice-545 – isolierte C-Orakel-Nacharbeit – 2026-12-21

**Review-Art:** Gezielter Nachtrag zur Code-Nachschau nach dem tatsächlichen E2E-Lauf.

**Gegenstand:** `2488756aa..e498f1f61` auf `e498f1f61`.

**Skill:** `.harness/skills/reviewer.md` Version 12
**Modell:** GPT-6 (Codex) · **Datum:** 2026-12-21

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

- `slice-545` §3, verbindlicher R2-Bau- und Nachweisplan, Code-Nachschau auf `2488756aa`.
- [ADR-0143](../plan/adr/0143-wertgebundene-herkunft-der-standwahl.md),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-401 Nr. 4 i), SPEC-441 Nr. 4 f) (3).
- Tatsächlich beobachteter Fehler im zuvor ausgeführten regulären E2E-Lauf auf `2488756aa`.

---

## Findings

Keine neuen Befunde. Die isolierte Orakelkorrektur entspricht dem schon vor dem Lauf geltenden Feldbelegvertrag.
Das bisher unbedingte Vorhandensein eines Kopierfeldbelegs war für einen fachlich gleichbleibenden gewöhnlichen
Wert eine zu starke Erwartung. SPEC-441 Nr. 4 f) (3) verlangt beim `apply` die Feldbelege der geänderten und
entfernten Positionen. Der Korrekturdiff bestimmt die erwartete Kopierwirkung mit beobachtetem Vorwert und
unabhängigem Sollwert. Für die geänderte Kopie prüft er weiterhin den vollständigen Positionsbeleg gegen die
vorher beobachtete Eingabeversion. In beiden regulären Fällen prüft er den vollständigen Beleg der literalen
Markierung. Diese Markierung ist in der vorhandenen Testgrundlage zuvor ungesetzt. Die vollständige erwartete
Feldbelegmenge wird auf Größe und Gleichheit geprüft, einschließlich des fehlenden Eintrags der unveränderten
gewöhnlichen Kopie. Die bisherige Zuordnung von Instanz, Schritt, Entscheidung, Wirkung und Urheber bleibt
maßgeblich. Die Beschreibung in §3 des Plans folgt der tatsächlichen Assertion.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ProzessStandwahlPostgresTest.kt`, erwartete Feldbelegmenge | geprüft, ohne Befund |
| Produkt-, Schutz- und Fachhandlungen | keine Änderung im Diff |
| Plan- und Stempelnachzug | geprüft, ohne Befund am Diff |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein für die isolierte Korrektur. Der konkrete reguläre C-Träger behält seine übrigen
vollständigen Wirkungs- und Herkunftsassertionen. Die grüne Ausführung der korrigierten Probe auf dem aktuellen
Stand ist noch unabhängig zu verifizieren. Der ursprüngliche fachliche Schutzdurchstich und seine Abnahmepflicht
behalten ihre Geltung.

**Übergabe:** Verifier erhält die Bewertung des korrigierten Orakels und prüft die tatsächlichen Laufbelege.
Keine Tests ausgeführt und keine Produktdateien geändert.
