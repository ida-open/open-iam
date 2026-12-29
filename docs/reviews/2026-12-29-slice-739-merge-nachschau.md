# Review-Report: Nachschau zur Zusammenführung von slice-739 und slice-777 — 2026-12-29

**Review-Art:** Code, gezielte Nachschau zum [Merge-Review](2026-12-29-slice-739-merge-review.md)

**Gegenstand:** slice-739 mit Hauptzweigstand c783a9ad1. Geprüft wurden die Korrekturen F-1 bis F-3,
die ausgelagerte Startprüfung und die Sollformen der Basiskomposition nach der Übernahme von slice-777.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** OpenAI Codex · **Datum:** 2026-12-29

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

## Eingangs-Kontext

- slice-739 §3, B7a, B16a und B19, slice-777 §3, AGENTS.md §§3–4, ARC-061 und ARC-007.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 6 und
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md).
- Suche in der Spezifikation nach `PSEUDONYMIZATION_RUN`, `PURGE_KEY_FORMS`, `PENDING`, `SPEC-486`,
  `PSEUDONYM_KEY_CHECK_INTERVAL`, `PSEUDONYM_REKEY_BATCH_SIZE` und `PseudonymKeyProvider`.
  Gelesen wurden SPEC-004 d), SPEC-213, SPEC-236 Nr. 6, SPEC-241 Nr. 2, SPEC-248, SPEC-484 Nr. 3,
  SPEC-486 Nr. 1 b) und SPEC-495.

## Findings

| ID | Ausgang | Nachweis |
|---|---|---|
| F-1 | geschlossen | `PseudonymKeyWork.process` liest nach dem Abgleich das Unterbrechungszeichen vor `groups.run`. B19 prüft für `TENANT` und `ALL_TENANTS` Zeichen, unveränderten Datensatz, ausbleibende Löschung und Ereignisse sowie die Bearbeitung beim nächsten Aufruf. In der Gegenprobe erreichen beide Läufe `COMPLETED` mit Lease-Version 1. |
| F-2 | geschlossen | `PurgeGroups.retry` schreibt vor Erreichen der Höchstzahl `PENDING`, die Freigabe der Lease und die nächste Fälligkeit im selben Versionsvergleich. B7a prüft bei `TransactionFailed` und `PERSISTENCE_UNAVAILABLE` die Sichten, den Versuchszähler, die Wartezeit bis eine Nanosekunde vor Fälligkeit und den Abschluss bei Fälligkeit. Die Gegenprobe zeigt beide Male `RUNNING`. |
| F-3 | geschlossen | Die Zeile zu `make test` und ihre Beschreibung enthalten Löschgruppen, Laufsicht, Mandantenausfall und Backoff. Die Zeilen zu `make integration-test` und `make integration-test-blf-persistence-postgresql` enthalten die Formlöschung aus B16a. |

## Negativbefunde

- `blf/core/blf-security` und `blf/testing/blf-testing` geprüft, ohne weiteren Befund zu F-1 und F-2.
- `harness` und `harness/sensors` geprüft, ohne weiteren Befund zu den geänderten Teststufen.
- `referenzanwendung/src/main` geprüft, ohne Befund. `requirePseudonymizationStart` steht vor der ersten
  Verbindung. Die Prüfung umfasst erst die Providerpflicht für pseudonymisierte Attribute, dann den Abstand
  und die positive Gruppengröße. Der Aufruf von `PseudonymKeyWork` bindet weiterhin Beobachtung,
  Objektspeicher und Gruppengröße.
- `referenzanwendung/src/test` geprüft, ohne Befund zu Providerpflicht und Abstand in
  `GleichheitsformenStartTest` und `KompositionsStartTest`. Die Prüfung der positiven Gruppengröße wurde
  beim Auslagern statisch verglichen.
- `tools/repo/process-proof` geprüft, ohne Befund. Gegenüber dem Hauptzweig ändern sich in `soll.tsv`
  allein der Konstruktor der Basiskomposition und seine Variante mit Standardargumenten. Beide erhalten
  nach dem Abstand den Parameter für die Gruppengröße. Der letzte Merge lässt die geprüften Kotlin-Quellen,
  Sensorbeschreibungen und Sollformen unverändert.

## Laufbelege

Gelesen wurden die übergebenen Protokolle `unit739.log`, `mut739r4.log`, `gate739c.log` und die
Ergebnisse `739-merge-F1.xml` und `739-merge-F2.xml`. Jede Gegenprobe meldet genau die beiden einschlägigen
Fälle unter elf Fällen von `PurgeGroupsTest` rot. Der Gate-Lauf vor dem letzten Merge endet mit Exit 0,
die beiden Prüfungen der Prozessformen melden jeweils null Befunde. Das Protokoll nennt ungültige
Integrationsstempel für Archiv, PostgreSQL-Persistenz und Keycloak. Der Nachweis der Integration am
Abschlussstand liegt außerhalb dieser Nachschau. Keine eigenen Build- oder Mutationsläufe.

## Summary

HIGH 0 · MEDIUM 0 · LOW 0 · INFO 0 offen

**Finding-Klassen dieses Laufs:** Weitere Einheit nach Fadenabbruch · Fehlerübergang bei Wiederholung fehlt ·
Sensor-Beschreibung nicht nachgezogen (alle geschlossen)

## Verdikt

**Merge-blockierend:** nein. Übergabe an die unabhängige Verifikation.
