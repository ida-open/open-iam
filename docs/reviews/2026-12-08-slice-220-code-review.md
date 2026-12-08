# Review-Report: slice-220 — 2026-12-08

**Review-Art:** Code und Doku gegen Slice-Plan, Spezifikation und Konventionen.

**Gegenstand:** `22bcf5d9..353462e7`

**Skill:** `.harness/skills/reviewer.md` @ `353462e7` · **Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-220` §§1 und 3, Übergaben aus `slice-183`, `slice-204` und `slice-205`.
- `SPEC-042` Nr. 9 b), `SPEC-299` Nr. 2, `SPEC-348` Nrn. 2 und 5, `SPEC-363`, `SPEC-364`, `SPEC-366`
  Nrn. 1–3 und 11 sowie `BES-E2E-008` aus `SPEC-367`. Architektursicht `ARC-034`.
- Lastenheft zur Mandantentrennung, Bestandsaufnahme und zu Port-Contracts. Entscheidungen 0092 und 0095 zum
  IAM-Testkit.
- `AGENTS.md` §§3.7, 3.8 und 4. Frühere Reviews zu `slice-204` sowie die erste und folgenden Nachschauen zu `slice-205`.

---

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
| F-1 | MEDIUM | Die Sensor-Grenze behauptet null Fälle für den InventoryPort. Dieselbe Datei nennt im Sensor bereits die Inventory-Szenarien, und der Kandidatenbericht führt alle sieben. | `AGENTS.md` §4 | `harness/README.md` · „InventoryPort trägt keinen Fall“ | nein · Sensor und Bericht abgleichen | Widerspruch zwischen Sensor und Prüfumfang |
| F-2 | MEDIUM | `INV-SC-07` prüft fehlendes `inventory.read` allein am fremden Ziel. Ein Adapter, der am eigenen Ziel die Zugriffskontrolle für `exemptions` überspringt und sonst korrekt ablehnt, besteht den Fall. | `SPEC-366` Nrn. 2 und 11 d), `slice-220` §3 | `InventoryExemptionScenarios.kt` · „`run.deniedWithoutTarget(run.caller)`“ in `list` | ja · Gegenprobe im Vertragsfall | Prüfumfang kleiner als die Zusage |
| F-3 | MEDIUM | Der Teil-Vermerk beschreibt den Digest als zustandsbezogen. Das Orakel ändert allein den Aktivstatus eines Kontos, sodass ein Digest ohne Sollversion, Abbildung, Identitäts- und Lebenszyklusversion sowie Ausnehmungsstand den Fall besteht. | `SPEC-364` Nr. 3, `slice-220` §3 | `InventoryContract.kt` · „Stabilität und Zustandsbezug des Digests“ und `InventoryAssignmentScenarios.kt` · „Kontostand ändert den Digest nicht“ | ja · Digest-Eingänge getrennt mutieren | Prüfumfang kleiner als die Zusage |
| F-4 | MEDIUM | Das Lesemittel für jede gespeicherte Zuordnung führt keine gezeigten Änderungen. Ein Adapter, der beim Speichern von `AccountAdoption` alle Änderungsposten verliert, besteht `INV-SC-04`. Der Teil-Vermerk nennt diese Grenze nicht. | `SPEC-364` Nrn. 1 und 4 | `InventoryFixture.kt` · „`data class InventoryAdoptionRecord`“ und `InventoryContract.kt` · `INV-SC-04` | ja · Gegenprobe beim Schreiben der Änderungsposten | Prüfumfang kleiner als die Zusage |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `iam/testing/open-iam-testing/src/main` · Fixture-Injektion | geprüft, ohne Befund. Der Subject trägt einen Driving Port und getrennte Aufbaumittel. |
| `iam/testing/open-iam-testing/src/main` · Mandantengrenze | geprüft, ohne Befund. Der fremde, mit Ausnehmung besetzte Zielzustand ist aus A nicht lesbar. Verschiedene Zielkennungen entsprechen dem installationsweiten Schlüssel. |
| `iam/testing/open-iam-testing/src/test` · Katalog und Gate-Eintrag | geprüft, ohne weiteren Befund. Der Katalog hält die tatsächlich erwarteten Fallmengen, darunter die kontostandsabhängige Digest-Verletzung in Vorschau und Bestätigung. |
| `stempel/` | geprüft, ohne Befund. Der Kandidatenlauf meldet 548 bestandene Vertragsfälle. Er fährt das IAM-Testkit auf beiden JDKs. Die Änderung umfasst allein seine Stempel und Berichtsdateien. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Widerspruch zwischen Sensor und Prüfumfang · Prüfumfang kleiner als die Zusage

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-4 betreffen die belegte Reichweite der veröffentlichten Vertragsprüfung.

**Übergabe:** Findings an den Implementer. Die gezielte Nachschau liest den festgeschriebenen Korrekturstand.
