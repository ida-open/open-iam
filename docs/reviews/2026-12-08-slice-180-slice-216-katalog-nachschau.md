# Review-Report: slice-180 und slice-216, Katalog-Nachschau — 2026-12-08

**Review-Art:** Code + Konventionen
**Gegenstand:** Fester Stand `6bb85616`, getrennte Katalog-Diffs `84796eaa` und `cb20146f`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-180` §3 G-3, `SPEC-440` Nr. 4 c), `ARC-008`,
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- `slice-216` §3, `SPEC-443` Nr. 7, `SPEC-484` Nr. 1, `ARC-061`,
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) und `AGENTS.md` §3
- Je Slice eigene vorangehende Code-Reviews. Protokoll des JDK-21-Laufs auf `d749cc7f`.

## Findings

Keine offenen Findings in den geprüften Katalog-Diffs.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `slice-180` · Objektabfrage und Katalog | Geprüft, ohne Befund. `OQP-SC-06` listet nach einem lesbaren Ziel, an dem zwei lesbare und zwei unlesbare Quellen hängen. `QRY_RELATION_SOURCE_UNREADABLE_ACCEPTED` überspringt in `readable` die Quellprüfung auch für die Listenabfrage. Dadurch belegt eine unlesbare Relation Seitenplatz, und ein weiterer solcher Treffer kann einen Folgecursor begründen. Der Prüffall entdeckt das. Der Katalog behält `OQP-SC-05` und nimmt zusätzlich `OQP-SC-06` auf. |
| `slice-216` · Rückführungszustand und Katalog | Geprüft, ohne Befund. `PSEUDO-E2E-006.18` wiederholt `REJECT` nach dem Ablauf der Aufzeichnung auf dem bereits abgelehnten Grant. Der Weg erreicht die Zustandsprüfung einer neuen Ausführung. `REID_APPROVE_AFTER_REJECT` öffnet im Double `REJECTED` für beide Entscheidungsarten. Der Fall erwartet `REIDENTIFICATION_GRANT_INVALID` und erfasst die unzulässige Ausführung. Der Katalog behält `.7` und `.15` und ergänzt `.18`. |
| Beide Testdateien | Geprüft, ohne Befund. Die Diffs ändern allein zwei erwartete Fallmengen. Fallorakel, Fehlerdaten und Testdouble bleiben gleich. `git diff --check` ist für beide Einzelcommits grün. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine

## Verdikt

- **slice-180:** Kein blockierender Befund in `84796eaa`.
- **slice-216:** Kein blockierender Befund in `cb20146f`.

**Übergabe:** Der vorherige JDK-21-Lauf meldet die beiden betreffenden Katalogtests als fehlgeschlagen. Die Zuordnung
der beiden ergänzten Vertragsfälle ist statisch am eingefrorenen Diff nachvollzogen. Der separat gestartete
Gate-Nachlauf liefert den Ausführungsbeleg für die korrigierten Erwartungen.
