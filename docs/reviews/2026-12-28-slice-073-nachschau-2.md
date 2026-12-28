# Review-Report: slice-073 — 2026-12-28

**Review-Art:** Code, abschließende statische Nachschau
**Gegenstand:** slice-073 auf `571c69c02` gegen den übernommenen Hauptzweig `fc6ddeaa8`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** Codex · **Datum:** 2026-12-28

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

- [Erstbericht](2026-12-28-slice-073.md), [Nachschau](2026-12-28-slice-073-nachschau.md), slice-073 §3 Z-5, Z-8 und Z-9,
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md).
- Suche nach `requireActive`, `ruleApproval`, `assertRejected`, `OWN_ADVANTAGE_REJECTED` und `connectionQuery`.
  Gelesen dazu `SPEC-041` h), `SPEC-384` Nr. 6 c), `SPEC-386` Nr. 8 und `SEC-53`.
- Statische Nachschau der Änderungen ab der ersten Nachschau einschließlich beider Übernahmen von `main`.
  Die erste Übernahme führt die Planung der Referenzanwendung und den Anspruch von slice-279 mit,
  die zweite den Anspruch von slice-561. Der Vergleich mit `main` grenzt die Lieferdateien von diesen Ansprüchen ab.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Geschlossen. Auch im kombinierten Stand greifen die beiden Aktivitätsprüfungen auf die Abweisung mit Übergang, Version und Digest zu. Z-5 vergleicht je Aufruf genau ein neues Ereignis mit dem Stand. | `SPEC-041` h), `SPEC-384` Nr. 6 c) | `RulePackageCatalog.kt` · `if (model) rejection.requireActive()` und `if (model) unknown.requireActive()` | ja, `make e2e-embedded` | Abweisung verliert Modellbezug |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-catalog` | Geprüft, ohne weiteren Befund an der Modellfreigabe. |
| `referenzanwendung/src/durchstich` | Z-9 geprüft, ohne Befund. U setzt selbst die Relation zur Einheit für Berichte. Der berechnete Bereich passt. Die Probe prüft leere Zuweisung, Auditgrund, gescheiterte Prozessinstanz und abgewiesenen Lesezugriff. Der Typbezug bei der Suche passt zu `SPEC-254`. |
| `referenzanwendung/src/test` | Geprüft, ohne Befund. Das SQL-Doppel prüft die vier Sonderabfragen vor der allgemeinen Anweisungswahl. Die getrennten Profilproben tragen den Fallwechsel. |
| `tools/repo/process-proof` | Geprüft, ohne Befund. Die drei geänderten Sollzeilen betreffen die interne Aktivierung sowie die beiden Konstruktorformen der Basiskomposition. |
| `docs/plan/planning`, `docs/developer` | Geprüft, ohne Befund am Bezug der Matrix, dem Fallwechsel und den übernommenen Verweisen. |
| `harness`, `stempel` | Geprüft, ohne Befund zu Sensorumfang und Zuordnung der Stempel. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Abweisung verliert Modellbezug, geschlossen.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Verifier zur Prüfung der Laufbelege und Gegenproben auf dem gemeinsamen Stand.
