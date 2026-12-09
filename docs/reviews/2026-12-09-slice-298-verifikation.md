# Verifikation zu slice-298 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-298`, Quellstand `947fb37dc102b69cf4b58c182b7a5b6c51c3f587` (R5).
Gemeinsamer Prüfstand `417560c3cbd46fe3a814838c175abbb4e4b5ef9e` auf Hauptstand `d8734c54`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen in `slice-298`; Abschnitt 3.9 in `AGENTS.md`.
- SPEC-339 Nr. 2 und Nr. 3 a), SPEC-340 Nr. 3, SPEC-341 Nr. 1 f), SPEC-346 Nr. 3 und Nr. 9 sowie SPEC-348.
- [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- Unabhängiger R5-Nachreview auf `947fb37d`; Baseline `v7.0.0` ·
  `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Abgleich mit der Definition of Done

Die Assertions der PostgreSQL-Suite `PrincipalIdentityDurchstichTest` decken die drei Lieferpunkte ab.

| Lieferpunkt | Beleg |
|---|---|
| Mandantengebundene Principal-Auflösung und Entscheidungsfähigkeit | Die PostgreSQL-Fälle beginnen am regulären Objekteinstieg und lesen dieselbe Principal-Kennung in zwei Mandanten als zwei Identitäten. Sie beobachten die abweichende Identitätsangabe vor Objektprüfung, ein anonymisiertes historisches Mapping mit fehlendem Ziel, fehlenden Suchschlüssel, inaktive Identität, fälligen Austritt und den Fehler bei fehlender Mandantenzeitzone. Der interne Principal-Leser liefert für fehlende Zuordnung keinen `ActorRecord`; der entscheidende Pfad meldet `IDENTITY_CONTEXT_MISSING`. Die gültige Person besteht die Entscheidungsvoraussetzung. |
| Personenvergleich und `identitiesOfActors` | Der PostgreSQL-Fall vergleicht historische, aktuelle und projizierte Zuordnungen und liest die zugehörige Dienstidentität über `identity_responsible`. Eine konkurrierende Änderung wartet beobachtbar an `iam_principal_state.revision`. Nach Abschluss der lesenden Transaktion wird der neue Zuordnungsstand sichtbar. |
| Ruhesicht für Relationen und Stellungen | Der PostgreSQL-Fall liest `iam_dormant_link` über dieselbe Transaktion und belegt die Eingabereihenfolge mit wiederholtem Paar, das Ruhen nach einem Zuordnungswechsel sowie leeren Bestand und `PRINCIPAL_KEY_UNAVAILABLE` als unterschiedliche Ergebnisse. Beide internen Einstiege verwenden die Mandantenprüfung derselben Sicht. |

Im PostgreSQL-Fall zur Wertsemantik sind lange Unicode-Paare und die alternative zulässige
JSON-Kodierung desselben Paars enthalten. Der Leser findet denselben Principal; die
Datenbank weist das gleiche Paar auch bei verändertem Suchdigest als Duplikat ab.
Ein anderes langes Paar bleibt auflösbar. Ein ergänzender PostgreSQL-Fall belegt den
registrierten Relationsport am regulären Basiseinstieg.

`slice-299` bindet diese internen Leser an die Policy. `slice-301` trägt die
Pflichtbindungen für Start und Schreibpfade. Die Antrags- und Freigabewege zur
Principal-Zuordnung bleiben in Welle 005.

## Laufbelege

- `make gates` liefert Exit 0, 556 bestandene Vertragsfälle und null SOLID-Befunde. Die Stempelprüfung besteht.
  Das JUnit-Archiv enthält 13 636 ausgeführte Fälle in 244 Suiten ohne Fehlschläge, Fehler und Auslassungen.
- `RecordIdentityDirectoryTest` enthält auf JDK 21 und JDK 25 je neun bestandene Fälle. Beide Rohsuiten
  belegen die Fälligkeit vor, an und nach der historischen Frist sowie die Grenze bei `LocalDate.MAX`.
- `make durchstich` liefert Exit 0 und 288 bestandene PostgreSQL-Fälle in 53 Suiten. Die Suite
  `PrincipalIdentityDurchstichTest` besteht mit sieben Fällen. Die Rohberichte enthalten null Fehlschläge, Fehler
  oder Auslassungen.
- `make durchstich-keycloak` liefert Exit 0 mit 13 bestandenen Fällen. `make durchstich-ganzer-weg` liefert
  Exit 0 mit einem bestandenen Fall. Die Rohberichte enthalten null Fehlschläge, Fehler oder Auslassungen.
- Der OOM-Kill-Zähler blieb in allen vier Läufen bei 268.

Die archivierten R4- und R5-Rohbelege stimmen mit allen Einträgen ihrer SHA-256-Manifeste
überein. Der frühere gezielte PostgreSQL-Lauf enthält sieben bestandene Fälle auf R4
`b7c6a0b0` mit dem separaten Testfilter `e69a33ee5`. Maßgeblich
für den gemeinsamen Prüfstand sind die oben ausgewerteten Läufe und ihre Roh-XML.

## Gezielte Gegenprobe

Eine getrennte Vergleichsprobe mit der historischen Zeitzone `America/St_Johns` berechnet
für den Austritt am 31. Oktober 2009 den Beginn des Folgetags bei
`2009-11-01T02:30:00Z`. Eine Sekunde davor ergibt die Probe erwartungsgemäß „ausstehend“.
Zur Frist und nach dem Rücksprung der Ortszeit auf den Vortag ergibt der Vergleich der
Zeitpunkte jeweils „fällig“. Die Vergleichsbedingung allein auf Basis des Ortsdatums
ergibt nach dem Rücksprung „ausstehend“ und verletzt dort genau eine Erwartung.

Die Vergleichsprobe verwendet `java.time` aus den gepinnten JDKs 21.0.13.1 und 25.0.5.1;
beide Läufe liefern Exit 0 und dieselben Ergebnisse. Sie ruft keinen Produkteinstieg auf.
Der SHA-256 des Skripts ist `3ddaa408a22c4c6ec190a0f6baea3b71c815279642becd815f7f36d40cb3beb1`.
Die Ausgaben tragen SHA-256 `952f1825315ab47368ed640fb30c2ae3a0264c038c2af5e0801592b7b5dc6f44`
(JDK 21) und `b393298ab8ef1e3664f8405a9eb08f0baf4da19068584ee2632c7b9ee0750b10` (JDK 25).

Für die übrigen Zusagen stützt sich die Verifikation auf die beobachteten PostgreSQL-Fälle
und die Auswertung ihrer Assertions im Quellstand.

## Verdikt

Die drei technischen Lieferpunkte im abgegrenzten Principal- und Ruhenssichtumfang sind
bestätigt. Die formale Closure verankert Review, Verifikation, Risikoausgänge
und den Lerneintrag.
