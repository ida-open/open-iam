# Verifikation zu slice-313 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-313`, Quellstand `71af05a53588de2fd76e5e457a9a71e970a92bcf`.
Gemeinsamer Prüfstand `20ae82fa8d0a0b31684689f97562136b69b0f1b7` auf Hauptstand
`2e2a1701c62df159939d070410ea5ba8a9c70d8e`.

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

- Definition of Done und Liefergrenzen in `slice-313`. Befund F-2 aus dem Review zur Vorbereitung von `slice-057`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- SPEC-041, SPEC-401 Nr. 4, SPEC-457 Nr. 3 und SPEC-462 Nr. 1 a).
- `AGENTS.md` sowie `v7.0.0` · `regelwerk/modul-11-verification.md`.
  Unabhängige Code-Nachschau `2026-12-09-slice-313-code.md`.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Paketzulassung und erreichbare Schritte | Der reguläre Katalog prüft die Rückkehrbereiche vor Übernahme und Aktivierung des Kandidaten im betroffenen Objektereignisprofil. Die Übergabefälle belegen die Abweisung bei direktem Ziel, expliziter und impliziter Fortsetzung und verschachteltem Branch. Jeder Fall prüft `PROCESS_DEFINITION_INVALID`, das Ablehnungsereignis und das Ausbleiben einer gespeicherten Fassung. Der zulässige Aufbau mit früher Anlage wird übergeben und aktiviert. |
| Vorbestehender Entwurf und historische Lesesicht | Der PostgreSQL-Fall verwendet einen gültig signierten gespeicherten Entwurf und einen gültig signierten aktiven Altstand. Die reguläre Aktivierung weist den Entwurf mit `PROCESS_DEFINITION_INVALID` und genau einem Ablehnungsereignis ab. Sie erhält `DRAFT` und `PUBLISHED`, die aktive Liste und die Inhaltslesesicht. Der Lauf beobachtet den leeren Neuberechnungs- und Aktivierungsbestand. Das später abgewiesene konkurrierende Paket belegt die weiter wirksame Teilnahme des Altstands am Abhängigkeitsgraph. |

Der Einsatz eines Altstands in laufenden Prozessen und der produktive Prozesswirkpfad verbleiben bei
`slice-057`. Für die Paketzulassung liegen die Katalog- und PostgreSQL-Belege vor. Der Port-Baum und der
eingecheckte Signaturstand sind bytegleich zum Anspruchsstand. Der `StepEvaluation`-Vertrag bleibt in
diesem Lieferumfang unverändert.

## Laufbelege

- `make gates` liefert auf `20ae82fa` Exit 0. Das JUnit-Archiv enthält 10.715 Fälle in 107 Suiten.
  Der Vertragsbericht zählt 556 bestandene Fälle. SOLID meldet null Befunde und die Stempelprüfung besteht.
- Die Rohsuiten `RulePackageCatalogTest` auf JDK 21 und JDK 25 enthalten je 13 bestandene Fälle.
  Die Abweisung im Rückkehrbereich und die Zulassung der früheren Anlage sind auf beiden JDKs belegt.
- Auf demselben Prüfstand liefern `make durchstich` 316 bestandene PostgreSQL-Fälle in 59 Suiten,
  `make durchstich-keycloak` 13 und `make durchstich-ganzer-weg` einen bestandenen Fall.
  Alle vier Läufe liefern Exit 0 und ihre Rohberichte weisen null Fehlschläge, Fehler und Auslassungen aus.
- Die sieben Fälle der `RuleActivationPostgresTest` bestehen sowohl im regulären als auch im
  isolierten PostgreSQL-Lauf. Die neun Manifest-Einträge des isolierten Laufs stimmen. Sein Filterstand
  `75b5eb1f2` wählt allein die Aktivierungssuite.
- Der OOM-Kill-Zähler bleibt über alle vier Läufe bei 268. Der Stempelcommit
  `0af3319b471f68a2aa061a72ee5197f316a7ee3a` entspricht exakt den zwölf Dateien des Gate-Diffs.
  Der Arbeitsbaum-Inhaltshash stimmt vor und nach dem Commit mit dem Gate-Nachweis überein.

Die behandelten Zulassungsfehler werden über die regulären Katalogeinstiege beobachtet. Die Verifikation
prüft die zugehörigen Assertions, Rohberichte und Prüfsummen in beiden Testumgebungen.

## Verdikt

Die beiden technischen Lieferpunkte im abgegrenzten Katalogumfang sind bestätigt. Die formale Closure
verankert Produktintegration, Review, Risikoausgang und Lerneintrag. Der Laufzeitnachweis der Standwahl
und seiner Fachwirkungen folgt in `slice-057`.
