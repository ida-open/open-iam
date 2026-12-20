# Review-Report: Nachschau zur Modulbindung und Abnahme der Löschpfade in Welle 004 — 2026-12-20

**Review-Art:** Plan-Review, gezielte Nachschau zu F-1 bis F-5.

**Gegenstand:** Gesamtpatch `gesamt-beschlossen-r2.patch` gegen `f0cbd40fe`.
Geprüfte SHA-256: `79e9f66995de4f13762d17605c6193be92f27b374b5c3d534332dfc416b83f65`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** GPT-6 (Codex, unabhängiger Reviewer) · **Datum:** 2026-12-20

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

- [Erstbericht](2026-12-20-wave-004-modulverzeichnis-planreview.md) und die Korrekturen in `slice-510`,
  `slice-315` und `slice-564`.
- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
  Nr. 3 und 7 mit den Fitnessfällen zur Bindung beim Start, zum Löschlauf und zum Austragen.
- SPEC-125 g) (8), SPEC-301 Nr. 5 b) und f), SPEC-428 Nr. 8 b),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und [AGENTS.md](../../AGENTS.md).

---

## Findings

Alle fünf Befunde des Erstberichts sind am korrigierten Plan geschlossen.

## Negativbefunde

| Befund und Bereich | Ergebnis |
|---|---|
| F-1 · `slice-510` §2 | Geschlossen. Nach dem Austragen muss der Worker den Mandanten auch in einer Komposition ohne dieses Modul auf `DELETED` setzen. Zusätzlich bleibt der Fall mit allen Modulen erhalten. |
| F-2 · `slice-510` §2 | Geschlossen. Jeder auslassende Prozess warnt je fälligem Mandanten mit Kennung und Ursache. Eine steuerbare Uhr belegt die Sekunden je Mandant bei ruhendem Worker. Vor Löschbeginn zählt die Zeit seit Fälligkeit, danach seit `erasureStartedAt`. |
| F-3 · `slice-315` und `slice-510` §§2/4 | Geschlossen. Beide Pläne verlangen `make test`. 315 prüft am produktiven Einstieg die Wirkung des offenen Eintrags vor READY. 510 prüft die Worker-Ausgänge mit beiden roten Gegenproben. Bei einem Schnitt folgt der Nachweis jeweils dem Teil mit dem produktiven Aufruf. |
| F-4 · `slice-564` §3 | Geschlossen. Eine Komposition ohne das Modul versucht die Austragung. Anschließend muss der zugehörige Eintrag im gelesenen Verzeichnis weiter bestehen. |
| F-5 · `slice-564` §3 | Geschlossen. Für fehlendes Pflichtmodul und fehlenden Mutationsteilnehmer prüft `make test` Vertragsnamen und Mandanten am Initialisierungseinstieg. Die Abweisung muss vor der Wiederanwendung erfolgen. Der allgemeine Archivfehler erfüllt diese Prüfung nicht. |

## Summary

| Kategorie | Offen |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-5 sind im geprüften Plan korrigiert.

**Übergabe:** Der Planner kann die freigegebene Zuordnung übernehmen. Die Abnahme des Kernentscheids liegt bei 564,
die Abnahme der tatsächlichen Anwendung vor READY bei 315 und die der produktiven Worker-Ausgänge bei 510.
Gegenstand der Nachschau war die Planung. Die Laufbelege werden bei den jeweiligen Slices fällig.
