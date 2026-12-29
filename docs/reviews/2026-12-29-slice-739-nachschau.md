# Review-Report: Nachschau slice-739 — 2026-12-29

**Review-Art:** Code

**Gegenstand:** slice-739 auf Basis e11cf7758 von main, Lieferdiff einschließlich der Prüfbelege nach B15

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** Codex · **Datum:** 2026-12-29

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

Slice-739 mit Planreview und Nachtrag,
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), ARC-061,
[ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und AGENTS.md §§3–4.
Suche nach `PSEUDONYMIZATION_RUN`, `resume`, `PURGE_KEY_FORMS` und `REJECTED` in der Spezifikation.
Gelesen wurden SPEC-123 e), SPEC-241 Nr. 2, SPEC-442, SPEC-443 Nr. 4, SPEC-484 Nr. 3 bis 8 und SPEC-486.
Vergleich mit slice-279 zu Wiederholung und Audit. Die Tresorumstellung trägt slice-740. Statische Prüfung.

## Findings

| ID | Ergebnis | Beleg |
|---|---|---|
| F-1 | geschlossen | DefaultPseudonymizationRuns prüft vor der Rückgabe der Wiederholung die gespeicherten Fragen. ACCESS_DENIED führt bei beiden Wegen zum Ereignis aus RunEvents.rejected. |
| F-2 | geschlossen | AuditedAuthorizationRejection verlässt die Arbeitstransaktion. recordRejection nimmt in einer neuen Transaktion den geteilten Rechtezähler und schreibt das Ereignis. Ein Schreibausfall führt zu einem Log mit Fehlercode und PERSISTENCE_UNAVAILABLE. |
| F-3 | geschlossen | PseudonymizationRunPortTest prüft RESUMED, REJECTED und REJECTED für Erfolg, entzogene Berechtigung bei Wiederholung und neue Kennung. Der Fall vergleicht Transaktionen und Sperre und injiziert einen Schreibausfall. |

Das Orakel B15 vergleicht pro Transaktionsmandant, Zielmandant und Schlüssel die Häufigkeit der Aufrufe von
removeForms mit den dauerhaft abgeschlossenen Läufen. Die Gegenprobe mit fremder Kennung traf laut Übergabe
BGW-SC-02 bis 04 sowie 06 bis 08. Die Prüfprotokolle des Implementers nennen 602 bestandene Vertragsfälle,
fünf bestandene Integrationseinheiten und den erfolgreichen Embedded-Lauf vor dem Abschlussreview.

## Negativbefunde

- `blf/core/blf-security` und `blf/testing/blf-testing` geprüft, ohne weiteren Befund zu Lease,
  Gruppenfortschritt und Mandantengrenze.
- `blf/ports/blf-api` und `blf/domain/blf-model` geprüft, ohne Befund zum fehlenden Gesamtwert beim Entfernen.
- `blf/adapters/driven` und `referenzanwendung/src` geprüft, ohne Befund zur Übernahme der Formtabellen,
  Komposition und Rücknahme einer verlorenen Gruppe.
- `docs/user`, `docs/developer` und `harness` geprüft, ohne Befund zur Grenze der Laufarten und Sensorbindung.

## Summary

HIGH 0 · MEDIUM 0 · LOW 0 · INFO 0

**Finding-Klassen dieses Laufs:** keine

## Verdikt

**Merge-blockierend:** nein. Übergabe an den Verifier mit den Laufbelegen des Implementers.
