# Review-Report: slice-220, Nachschau — 2026-12-08

**Review-Art:** Nachschau der vier Befunde aus dem Code-Review.

**Gegenstand:** `353462e7..20f9ae9a`

**Skill:** `.harness/skills/reviewer.md` @ `20f9ae9a` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-220` §3 und Erstbericht zum Kandidaten `353462e7`.
- `SPEC-042` Nr. 9 b), `SPEC-364` Nrn. 1 bis 5, `SPEC-366` Nrn. 2 und 11 d), `BES-E2E-008`.
- `AGENTS.md` §§3.7, 3.8 und 4. Kandidaten-Logs und JUnit-Ergebnisse der Mutantenmatrix auf JDK 21 und 25.

---

## Befunde aus dem Erstbericht

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 · Sensorbeschreibung | behoben | `harness/README.md` nennt das beobachtete Inventarverhalten und die Teil-Vermerke. Sensorzeile und Beschreibung stimmen überein. |
| F-2 · Leserecht am eigenen Ziel | behoben | `InventoryExemptionScenarios.list` prüft das zuvor erfolgreich gelesene Ziel ohne Recht, allein mit Ausnehmen-Recht und allein mit Aufheben-Recht. Ohne Leserecht erlaubt der Mutant den eigenen Zugriff. Der getrennte Mutant zur verfrühten Zielsuche trifft die Mandantengrenze. |
| F-3 · Digest-Prüfumfang | behoben | `checkDigestInputs` variiert die stabile Kontokennung und die Versionen von Abbildung, Sollstand, Identität und Lebenszyklus bei gleichen angezeigten Änderungen. Vor dem Test mit veränderten Solländerungen wird der Ausgangsstand wiederhergestellt. Der Teil-Vermerk nennt den produktiven Abgleich per ID und MATCH als Voraussetzung für die restliche Probe zum Ausnehmungsstand. |
| F-4 · Änderungsposten der Zuordnung | behoben | `assertConfirmed` liest die gespeicherten Posten je Zuordnung unabhängig von der Portantwort zurück und vergleicht Art, Name und Vielfachheit mit der Vorschau. Der Mutant speichert eine leere Liste bei sonst gleicher Zuordnung und färbt genau `INV-SC-04`. |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill
— Tag einsetzen, denn diese Zeile wandert in den eingefrorenen Report.

<!-- Kein Fließtext, kein Lösungsvorschlag im Befund — je ein Finding pro
     Zeile, 1-2 Sätze. Absichtlich (noch) nicht gate-geprüft: d-check
     `structure` (`table.column[].cell-max-chars`) könnte die Spalten
     `Befund`/`Klasse` zellenlängen-prüfen, sobald genug reale Reports
     zeigen, welche Grenze die gelebte Praxis trägt — verfrüht gesetzt,
     bricht sie am ersten gründlichen Befund. -->

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine neuen Findings | — | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `harness/`, `docs/developer/` | Geprüft, ohne Befund. Die Beschreibung unterscheidet den Vertragsfall und die produktiven Nachweise. |
| `iam/testing/open-iam-testing/src/main` | Geprüft, ohne Befund. Der Vorschauvergleich und die abgewiesenen Lesezugriffe treffen die im Erstbericht benannten Grenzen. |
| `iam/testing/open-iam-testing/src/test` | Geprüft, ohne Befund. In beiden JDK-Berichten stehen die einzelnen Digest-, Berechtigungs- und Speicher-Mutanten mit der zugeordneten Szenarienmenge. `PREVIEW_ONLY_ADDS` färbt auch die Bestätigung, die eine vollständige Speicherung gegen die Vorschau liest. |

Der Kandidatenlauf meldet 548 bestandene Vertragsfälle. `make docs-check-host` und `make solid-check` melden keine
Befunde. Die zwei IAM-Testkit-Einheiten liefen neu und die Mutantenmatrix blieb auf JDK 21 und 25 grün.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** —

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-4 sind auf dem Prüfstand der Nachschau behoben.

**Übergabe:** Der Verifier prüft die integrierte Fassung gegen die Lieferpunkte und die vollständigen Laufnachweise.
