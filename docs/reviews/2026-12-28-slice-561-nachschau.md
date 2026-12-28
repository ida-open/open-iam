# Nachschau: slice-561 — 2026-12-28

**Review-Art:** Code
**Gegenstand:** slice-561, Diff `f4f7eea00..d0bcea5a4`.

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

Slice 561 L8 und L9,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), ARC-004,
[ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
SPEC-402 Nr. 7 d) und SPEC-441 Nr. 2.
Statische Nachschau des Deltas zum Erstbericht.

## Findings

Keine Befunde.

## Negativbefunde

- PostgreSQL-Adapter, geprüft ohne Befund. Der Schlüssel bleibt vor der Abfrage gesperrt. Im Rechtesnapshot
  fordert die gesperrte Lesung zusätzlich die Zeilensperre an. Das erfasst bei L9 die zwischenzeitliche
  Fortschreibung der bestehenden Revision. Die erste Anlage außerhalb des Snapshots bleibt eine eigene Grenze.
- Referenzanwendung, geprüft ohne Befund. Die Probe bindet die Wartebeobachtung an die Backend-ID des zweiten
  Zugriffs und begrenzt beide Wartephasen. Der erneute Versuch nach dem Konflikt prüft die fachliche Ablehnung.
- Engine-Test und Planung, geprüft ohne Befund. Der Ausgangswert für das geänderte Attribut ist gesetzt.
  Die Planabgrenzung entspricht der vorhandenen Zeile im Test.

## Summary

HIGH 0, MEDIUM 0, LOW 0, INFO 0. Der Koordinator meldet L9 gezielt grün. Keine eigenen Builds.

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Implementer zur Übernahme der Nachschau.
