# Integrationsnachschau: slice-561 — 2026-12-28

**Review-Art:** Code
**Gegenstand:** slice-561, Diff `66a6a5605..3f7d5a7d1`.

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

Slice 561 nach Slice 279,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), ARC-004,
[ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
SPEC-402 Nr. 7 d) und SPEC-441 Nr. 2.

Vergleich mit dem Diff `fc6ddeaa8..9611eea74` vor der Übernahme von Slice 279.

## Findings

Keine Befunde.

## Negativbefunde

- Referenzanwendung, geprüft ohne Befund. Der geänderte Kontext von `schemaRead` lässt die Freigabe von
  Mandant, Transaktionsbereich und Verbindung für die Sperrprobe unverändert. Die Basiskomposition ändert
  gegenüber dem kombinierten Stand allein die Sichtbarkeit von `objectCommands`.
- PostgreSQL und API, geprüft ohne Befund. Das Referenzschema lockert nur den Objektbezug der Standtabelle.
  Die Signaturänderungen betreffen die verlangten Eingaben, die Pflichtmethode und die Angebotslage.
- Testkit, geprüft ohne Befund. Der Vertrag liest die zweite Art und den zweiten Mandanten bereits nach der
  ersten Vereinigung und vor deren eigenen Schreibvorgängen.
- Reviewberichte, geprüft ohne Befund. Die Verweise führen die Anforderungen und Entscheidungen nach.

## Summary

HIGH 0, MEDIUM 0, LOW 0, INFO 0. Statischer Vergleich beider Änderungsreihen mit `git range-diff`.
Keine eigenen Builds.

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Implementer zur Übernahme des Berichts.
