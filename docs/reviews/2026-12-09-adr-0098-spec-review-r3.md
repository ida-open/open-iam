# Review-Report: ADR-0098 Spezifikationsnachzug, dritte Nachschau — 2026-12-09

**Review-Art:** Unabhängige Nachschau der Befunde F-6, F-10 und F-11.

**Gegenstand:** `3da8b1356..4dec30854`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10
**Modell:** GPT-6 · **Datum:** 2026-12-09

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

- [Zweite Nachschau](2026-12-09-adr-0098-spec-review-r2.md) und
  [angenommene Entscheidung](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).
- `slice-295` vor `slice-057`, `AGENTS.md` §3 und `ARC-004`, `ARC-087`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6a | MEDIUM | `coalesce(result(R), false)` liefert bei einem nie ausgeführten R einen gültigen Feldwert. Der Beleg fordert hier eine gespeicherte Entscheidung, obwohl es für R keine gibt. | [ADR-0098 Nr. 1–2 und 7](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-457](../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) · `an die konkrete gespeicherte Entscheidung` | Ja, später `make durchstich` | Herkunftsbeleg ohne darstellbaren Randfall |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-6, ausgewertetes Regelergebnis | Geschlossen für tatsächlich ausgeführte Regeln. Das Auswertungsergebnis liefert pro Regel und Feld die wirklich ausgewerteten `result`-Bezüge und verbindet sie mit der jeweiligen Entscheidung und deren Lesepositionen. |
| F-10, atomare Ersatzwirkung | Geschlossen. Der N-Versuch bis zur Prüfung auf eigene Vorteile schreibt nichts. Der Kern ruft `apply` nur für den abschließend gewählten Kandidaten auf. Der Gegenfall vergleicht Zähler, Tresorreferenzen und Audit mit einem alleinigen O-Lauf. |
| F-11, Identität des N-Zweigs | Geschlossen. Zweigziel und Versionsgrenze stehen im gleichen Datensatz. Ein Wechsel der Kandidatengrundlage bei gleichem Ziel verbraucht keinen Rückwechsel. |
| Vorherige Schließungen | Geprüft, ohne Widerspruch des Korrekturdiffs zu den acht in der zweiten Nachschau geschlossenen Befunden. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Herkunftsbeleg ohne darstellbaren Randfall.

## Verdikt

**Merge-blockierend:** ja. Offen ist die Unterscheidung zwischen einem belegbar nicht ausgeführten Schritt und
einer ausgeführten Regel ohne erforderlichen Herkunftsbeleg.

**Übergabe:** Statische Nachschau und Dokumentationsprüfung. Der nachgezogene Randfall braucht einen kurzen
Abgleich.
