# Review-Report: slice-545 · Nachschau des Positionsnachweises — 2026-12-20

**Review-Art:** Code, gezielte Nachschau zu F-1 bis F-5.

**Gegenstand:** `slice-545-eigenaenderungen-mit-positionsbelegen`, Korrekturen in `bb9983896` und `7027a4e8d`
auf dem Zweig `slice-545`. Geprüfter Stand ist `7027a4e8d`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- [Erstbericht](2026-12-20-slice-545-positionsnachweis-code-review.md), F-1 bis F-5, und die Nacharbeit in §3 des
  Slice-Plans.
- [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
  Maßgeblich sind SPEC-401 Nr. 4 g), SPEC-440 Nr. 2 c) und d), SPEC-441 Nr. 4 a) und f) und SPEC-428 Nr. 3 a).

## Findings

**F-1 · HIGH · Pflichtvertrag beim Schreiber optional — geschlossen.**
`EngineObjectWriter.requiredProvenance` prüft die Bindung vor `storeObject`. Bei der Nachberechnung prüft
`ObjectWriteBack.write` dieselbe Bindung vor `objects.update`. Beide Pfade übergeben einen erforderlichen
Herkunftsport an `ObjectWriteEffects.write`, das bei jeder neuen Version `record` in derselben Transaktion aufruft.
Die Gegenfälle in `EngineObjectWriterTest` und `ObjectWriteBackTest` prüfen den Fehlercode und den Objekt-,
Historien- und Outboxstand. Die Adapteranleitung beschreibt auch die getrennte Portbindung.
Die Nachweise betreffen die erste Versionsschreibung. Die allgemeine Prüfung der Pflichtports beim Bootstrap
ist ein eigener Vertrag nach SPEC-428 Nr. 3 a).

**F-2 · HIGH · Entfernte Position bleibt im Suchindex — geschlossen.**
Bei der tatsächlichen Entfernung eines Attributs mit `DETERMINISTIC` übergibt `storeObject` eine leere Liste
unter genau dieser Kennung an `ObjectStore.update`. Der PostgreSQL-Adapter löscht so die Formen dieser Position.
`ObjectVersionProvenancePostgresTest` liest die Objektkennung vor der Entfernung über `FORM_TABLE`, entfernt
den Wert über den regulären Objektport und prüft das leere Suchergebnis, den neuen Objektstand und die Positionsmenge.

**F-3 · MEDIUM · Veränderliche Eingabe bleibt an festgeschriebener Herkunft gebunden — geschlossen.**
`MemoryVersionProvenance` kopiert die Positionsmenge bei `record` und bei `read`. Der Vertragsfall
`PERS-CT-20` leert das übergebene veränderliche Set nach dem Commit und liest die Version erneut über den Port.
Das Orakel enthält weiterhin die zuvor geschriebene Kennung.

**F-4 · MEDIUM · Testfälle trennen vollständige Menge und fremden Prozessbeleg — geschlossen.**
`ProcessOwnWritesTest` verwendet dieselbe frische Fremdprozessversion mit vollständiger Menge für drei Vergleiche.
Mit Feldbeleg für die gelesene Position folgen die Fremdurheber und die Rückwechselgrenze öffnet. Fehlt dieser
Feldbeleg, melden beide Leser fehlende Herkunft. Bei Lesung des unberührten Nachbarn bleibt die Urhebermenge leer
und die Grenze geschlossen.

**F-5 · HIGH · Nennung einer leeren Pseudonymposition bleibt ohne Version — geschlossen.**
`EngineObjectWriter.open` erfasst im Objektbefehl jede ausdrücklich genannte Pseudonymposition anhand des
Map-Schlüssels. `ObjectPositionCommandTest` beginnt mit vorhandenem optionalem Wert und ruft den öffentlichen
Objektport auf. Die erste Entfernung und die erneute ausdrückliche Nennung mit `null` erzeugen je eine Version
mit der Kennung in der Positionsmenge. Replay und ein frischer Befehl ohne diese Position belassen die Historie
bei den beiden geschriebenen Versionen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Objektwriter, Nachberechnung, Adapteranleitung | Hinsichtlich F-1, F-2 und F-5 geprüft, ohne offenen Befund. |
| Speichervertrag und Prozessleser | Hinsichtlich F-3 und F-4 geprüft, ohne offenen Befund. |

## Summary

| Offene Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen. Die fünf Klassen des Erstberichts sind am korrigierten Stand geprüft.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind geschlossen.

**Übergabe:** Freigegeben für den Verifier. Der statische Abgleich der beiden Korrekturcommits und
`git diff --check` erfolgten gegen den geprüften Stand. Für diesen Stand meldete der Implementer
`make gates`, 589 Vertragsfälle und fünf Integrationen grün. Die Nachschau hat keinen eigenen Testlauf ausgeführt.
