# Review-Report: slice-439 — Nachschau — 2026-12-15

**Review-Art:** Unabhängige Nachschau zu F-1 gegen Plan, Spezifikation, ADRs und Hard Rules.

**Gegenstand:** `slice-439`, Erstbericht `a6da169010992c8aa22e5f6adc167369fe916715`.
Erstprüfstand `f0ddb1a9094054f1c4231d6910ea73edc6fac4e5`.
Geprüfter Korrekturstand `4139de2236259fb9cb356302f1c46eaf2d6a839c`.
Veröffentlichte Hauptzweigbasis `2498d9bca2e3fea742f8b7a21839922c96bd34e5`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex, unabhängiger Reviewer) · **Datum:** 2026-12-15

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

- `slice-439` §3, Audit-Nacharbeit, und der Erstbefund F-1.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Negative (Löschen) und
  Boundary (Löschen), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  und `ARC-008` für die Use Cases an den Driving Ports.
- `SPEC-123` b) bis e), `SPEC-125` b), `SPEC-440` Nr. 2 f) und h) sowie `SPEC-442` Nr. 1 b) und c).
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- `AGENTS.md` §3.7, §3.8, §4 und §6. Die Nachschau gleicht Patches, Laufnachweise und JUnit-XMLs beider JDKs ab.

---

## Findings

Keine neuen Befunde.

## Nachschau der Befunde

| Befund | Ausgang | Beobachtung |
|---|---|---|
| F-1 · MEDIUM · Tragende Stelle ohne Fall | geschlossen | `assertRejected` erfasst im lokalen Audit-Speicher unmittelbar um jeden Löschaufruf die vollständige Liste der Entwürfe mit `OBJECT_DELETE` und `EXECUTED`. Bei der Abweisung werden beide Listen verglichen. Auch ein erfolgreiches Lösch-Audit, das der Kennung eines Referenzierers zugeordnet ist, verändert die Liste. Die Auswahl bindet allein Aktion und Ausgang. |

`SPEC-123` d) unterscheidet `EXECUTED` von `REJECTED`. Die grüne Fixture-Variante zeigt, dass das Orakel einen
Abweisungsentwurf mit Fehlergrund zulässt. Die fachliche Auditpflicht und die Ausführung der Abweisungsfolge stehen
in `SPEC-123` e) und `SPEC-442` Nr. 1. Der Test beobachtet Entwürfe im lokalen Speicher.

## Laufbelege und geprüfte Commits

`cf6b9e5e164dd9158cea5bc891420baa274d36dc` benennt den Gegenstand vor Code.
`1fa9de311116ae3ec9dc1d8149315f579f39e60b` trägt den Audit-Vergleich. Der archivierte
`make -j2 solid-check test`-Lauf endet dort nach 83 s mit Exit 0. Die XML-Berichte weisen auf JDK 21 und JDK 25
je zwei bestandene Löschfälle aus.

`1adf73d981f7aa405418774722ff84fe58f6cc0e` enthält die erzeugten Unit-Stempel und ist die Basis der drei
getrennten Proben. Der in den Proben protokollierte Git-Blob der Testdatei entspricht dem geprüften Kopf.
Zwischen dieser Basis und `4139de2236259fb9cb356302f1c46eaf2d6a839c` ergänzt allein die Slice-Datei
die Laufbelege. Beide JDK-Tests sind über frische XML-Zeitstempel dem jeweiligen Einzelpatch zugeordnet.

| Beobachtete Variante | JDK 21 | JDK 25 | Make-Exit |
|---|---|---|---:|
| `OBJECT_DELETE/EXECUTED` mit der Kennung eines Referenzierers | Audit-Vergleich rot | Audit-Vergleich rot | 2 |
| `OBJECT_DELETE/EXECUTED` mit der Kennung des Löschziels | Audit-Vergleich rot | Audit-Vergleich rot | 2 |
| `OBJECT_DELETE/REJECTED` mit `OBJECT_REFERENCED` als Fehlergrund | zwei Fälle PASS | zwei Fälle PASS | 0 |

Die Nachschau hat die drei Patch-Prüfsummen nachgerechnet. Beide roten XMLs je JDK nennen den Negative-Fall
und `assertRejected` als Ort der fehlgeschlagenen Audit-Assertion. Der Erfolgsfall bleibt in diesen Läufen grün.
Die archivierte Stempel- und Spec-Matrix-Prüfung auf dem geprüften Kopf endete mit Exit 0. Die Matrix meldet
1.999 Fälle mit Kennung und 0 Formbefunde. Das Implementer-Vollgate zum Erstprüfstand endete mit Exit 0.
Auf dem Korrekturstand endete `make -j2 gates` nach 319 s mit Exit 0. Der Gate-Inhaltshash lautet
`2ad695f0f843435ec9a7a3fc55cb1d76cb165b8199f3d51d781dded5f65f637b`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ObjectReferencedDeleteTest.kt` | Fehlercode, ausgelesene Objektinstanzen, sichtbare Kanten und Outbox bleiben eigenständige Orakel der Abweisung. Der erfolgreiche Aufruf vergleicht Zielkennung, Korrelation und Löschereignis. Beide Aufrufarten verwenden denselben Filter auf erfolgreiche Lösch-Audits. Geprüft, ohne offenen Befund. |
| `docs/plan/planning/`, direkte Tags und Sensor-Bindung | Die Nacharbeit ergänzt den Planbeleg zur Audit-Beobachtung. Die direkten Tags zu Restrict und den beobachteten Löschereignissen passen weiterhin zu den Testkörpern. Die veröffentlichte Sensor-Aussage beschreibt das Ausbleiben erfolgreicher Löschwirkungen. Geprüft, ohne Befund. |
| `stempel/` | Der Diff enthält die beobachteten neuen Unit-Stempel und die zugehörigen Messdateien. Der archivierte Folgelauf weist gültige Stempel aus. Geprüft, ohne Befund. |

## Summary

| Kategorie | Anzahl neuer Befunde |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (Erstbefund F-1 geschlossen).

## Verdikt

**Merge-blockierend:** nein. F-1 ist geschlossen.

**Übergabe:** Der geprüfte Kopf geht zur unabhängigen Verifikation. Die Closure erhält die Befundklasse für §7.
