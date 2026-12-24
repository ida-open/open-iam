# Verifikations-Report: slice-632 — Bestand in die Formtabelle der Werte übernehmen — 2026-12-24

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-632`, Zweig `slice-632`, Stand `d72e6a5ef`, `main` `1559aa23c` eingemischt. Code, Skript,
Fixtures und Tests des Slices sind seit `7cba7376c` unverändert. `main` (`e2c197630`) hat seither allein Dateien unter
`docs/` und `spec/specification.md` geändert, dort keinen der hier geprüften Abschnitte.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den **geprüften Gegenstand** ist
> davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-632` §1 bis §8, Code-Review vom selben Tag, die Stellen zu ihm in `slice-739`
- SPEC-256 Nr. 2 und Nr. 9 d) bis f), SPEC-235 Nr. 7 e), SPEC-237 Nr. 3, SPEC-240 Nr. 3, SPEC-402 Nr. 3 c), SPEC-462
  Nr. 6 c), SPEC-492 Nr. 3, SPEC-542 Anm. 10 Nr. 6 und 7
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) Konsequenzen,
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

Laufprotokolle des Implementers lagen nicht vor. Mutationen und Lauf von Hand sind deshalb selbst gefahren.

---

## Kritikalität

- **Übernahme: sicherheits- und korrektheitskritisch.** Ein Fehler im Mandanten schriebe Formen eines anderen Mandanten
  ab ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)). Ein fehlender
  Musterfilter kopierte Klartext in die Formtabelle. Eine falsche Ablageform verfälschte spätere Vergleiche.
- **Abbruch: korrektheitskritisch.** Bliebe er aus, fehlten einem laufenden Prozess Formen für frühere Werte.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Übernahme | erfüllt | B1 bis B3, B6, B7, B9, B10 grün, rot unter ihren Mutationen; ganzer Weg über `make value-form-upgrade` selbst gefahren |
| Abbruch | erfüllt | B4, B5, B8 ebenso; die Meldung nennt Art und Zahl, im eigenen Lauf keine `pfv_` danach |
| Jede Zelle mit Fall und roter Mutation, Satztabelle stimmt | erfüllt | Tabellen unten; zwei Mutationen des Plans nicht wiederholt |
| `@spec` und Matrix | erfüllt | Neu erzeugt in der Kopie: 0 Befunde, Matrix unverändert |
| `make stempel-check` ohne ungültige Integrations- oder Generator-Einheit | erfüllt | selbst gefahren, ohne Docker |
| E2E an der Closure | erfüllt auf `d72e6a5ef` | Abschnitt „Läufe der E2E“ |
| `make gates` grün | erfüllt auf `d72e6a5ef` | Nachweis stimmt mit Commit und Baum überein; auf `main` nach dem Merge offen |
| Review | erfüllt | nicht blockierend; F-1 bis F-4 sind eingearbeitet und hier geprüft |
| Closure-Notiz, Register, Ausgang des Risikos | offen | §6 und §7 „bei der Closure“ |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt: Frühere Werte erhalten allein ihre eigene Form, und `stepDeferrals`
kommt im Diff nicht vor.

## Zellen

| Zelle | Eigene Mutationen | Ergebnis |
|---|---|---|
| B1 | Ablage unter der jeweiligen Form; Hexziffern aus dem Namen der Spalte; Schreibung nicht unterschieden | alle rot |
| B2 | frühere Versionen fehlen; ohne `ON CONFLICT` | beide rot |
| B3 | jeder Wert übernommen; Mandant fehlt bei `pfm_`; Mandant fehlt bei der Historie; geltende Version zählt als frühere | alle rot |
| B4 | Prüfung auf `RUNNING` fehlt; jede Instanz bricht ab | beide rot |
| B5, offen | Prüfung fehlt; `sent_at` gilt als verarbeitet; leerer `type` zählt nicht; Merkmal eines anderen Mandanten zählt; Nanosekunden am Fristende ignoriert | alle rot |
| B5, verarbeitet | `blf_expected_event`, `handled_at`, Frist bzw. Art nicht gelesen; Fristende selbst gilt als offen | alle rot |
| B6 | mehrere Transaktionen | rot |
| B7 | leere Menge gilt als Erfolg; fehlende `pfm_`; fehlende Objekttabelle; Vorgabe für Datei bzw. Frist; Frist 0; Schemapaar ohne Objekttabelle | alle rot |
| B8 | Prüfung vor der Sperre; ohne Tabellensperre; Isolationsstufe nicht gesetzt | alle rot |
| B9 | Attribut ohne Treffer übergangen; vorhandene Tabelle beendet den Lauf | beide rot |
| B10 | fehlende `pfm_` bricht ab; Historie nicht gelesen | beide rot |

36 Mutationen, alle rot, jeweils an der Aussage ihrer Zelle. Ohne Mutation sind die 14 Fälle der Integration und die 3
von `ValueFormUpgradePlanTest` grün, vor und nach der Reihe. Lesend geprüft sind die zwei übrigen Mutationen des Plans:
„der zweite Lauf füllt nach“ (B6) und „die leere `pfv_` wird angelegt“ (B10). Die Fälle vergleichen dort den Bestand
nach dem Lauf und die Liste der Tabellen.

## Sätze der Festlegung

| Satz | Code | Urteil |
|---|---|---|
| SPEC-256 Nr. 9 f) Satz 1: Zeilen aus `pfm_` unter der Form des geltenden Werts | Verbund über Mandant und Kennung mit der Spalte des Objekts | stimmt, B1 |
| f) Satz 1: jede Form einer früheren Version unter sich selbst | `version` kleiner als die geltende, `keyId` aus der Form | stimmt, B2, B3 |
| f) Satz 2: Abbruch ohne Wirkung | Prüfung nach Sperre des Upgrades und `ACCESS EXCLUSIVE`, vor dem DDL | stimmt, B4 bis B6, B8 |
| Nr. 9 e): Aufbau, vorhandene Zeile bleibt | DDL allein aus dem Generator; Primär- und Fremdschlüssel und Index im eigenen Lauf wie verlangt | stimmt |
| Nr. 2 und Nr. 9: Hexziffern aus der `attributeId` wie deklariert | Schlüssel aus `state`, den der Objektspeicher so schreibt | stimmt, B1, B9 |
| SPEC-235 Nr. 7 e), SPEC-237 Nr. 3, SPEC-241 Nr. 1 | Muster `D1.<keyId>.<43 Zeichen>` mit `keyId` nach SPEC-236 | stimmt, B3 |
| SPEC-240 Nr. 3: Entferntes entsteht nicht neu | Bestehen alle Tabellen, endet der Lauf ohne Prüfung | stimmt, B6 |
| SPEC-402 Nr. 3 c), SPEC-462 Nr. 6 c), SPEC-492 Nr. 3 a) | Ab dem Fristende gilt ein versandtes Ereignis als abgelaufen, ohne `sent_at` nie; Eintrag je Mandant; `handled_at` | stimmt, B5 |
| [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Konsequenzen | wie oben | stimmt |

## Selbst gefahren

Wegwerfkopie von `d72e6a5ef` außerhalb des Repos, danach gelöscht; eigene Container entfernt.

- **Mutationen:** umschaltbar in der Kopie, ein Gradle-Aufruf mit `integrationTest` der Persistenz und einem Fall in
  `:referenzanwendung:test`, Exit 0.
- **Ganzer Weg:** `make value-form-upgrade` an PostgreSQL 19 mit der Vorgabe `repeatable read`, Schema
  `formtabellen-vorher`, ein Objekt mit zwei Versionen, ein offenes `ObjectChanged.v2`:

| Aufruf | Exit | Wirkung |
|---|---|---|
| ohne Angabe der Frist | 2 | Meldung nennt die Angabe; keine `pfv_` |
| mit offenem Ereignis | 2 | „0 laufende Prozessinstanzen (RUNNING), 1 offene Ereignisse (ObjectChanged.v2)“; keine `pfv_` |
| nach `handled_at` | 0 | alle drei `pfv_` eingerichtet und genannt; geltende und frühere Form je unter sich selbst |
| Wiederholung | 0 | „Formtabellen der Werte bereits eingerichtet“ |

Das bestätigt die Angaben des Plans zum Lauf von Hand. Das Kennwort der Adresse steht in keiner der Ausgaben.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Der Lauf übernimmt auch Formen eines vernichteten Schlüssels; der Plan nennt es als Grenze und verweist auf `PURGE_KEY_FORMS`, ohne den Träger zu nennen. Das ist `slice-739` mit B16a und B16b, noch in `open/`. Bis dahin hält allein der Filter der Lesesicht solche Formen aus Vergleichen heraus | SPEC-240 Nr. 3, Plan §3 „Grenzen der Belege“ | `PostgresValueFormUpgrade.kt` | ja, lesend | Grenze ohne genannten Träger |

**Vorschlag zu V-1:** In §7 oder bei der Grenze ein Satz: „Den Nachweis führt `slice-739`, B16a und B16b.“

Die benannten Grenzen stimmen: Kein automatischer Fall fährt das Skript mit dem Generator, und zwei gleichzeitige
Läufe haben keinen Fall. Die Sensor-Beschreibung nennt die erste ebenso.

## Plan gegen Code

- Alle Dateien aus §3 sind geändert, keine weitere außer Reviews und Plan.
- Die Bedienung in `docs/referenzanwendung/registry-text-upgrade.md` nennt Reihenfolge, Pflichtangaben, die vier
  Abbrüche und die Teilfälle, wie der Code sich verhält. F-3 des Reviews ist dort umgesetzt.
- `harness/README.md` und beide Sensor-Beschreibungen sind nachgezogen.

## Läufe der E2E

Der Diff ändert Dateien unter `referenzanwendung/`, also einen Auslöser nach SPEC-542 Anm. 10 Nr. 7. Beide Targets
liefen nacheinander im Ordner des Slices, ohne zweiten Lauf dort:

| Target | Commit | Exit | Zeit | Fälle |
|---|---|---|---|---|
| `make e2e-embedded` | `d72e6a5ef` | 0 | 18:46 bis 19:09 | 276, kein Fehler, keiner übersprungen |
| `make keycloak-e2e-embedded` | `d72e6a5ef` | 0 | 19:12 bis 19:16 | 14 und 1, kein Fehler, keiner übersprungen |

Der Arbeitsbaum war vor und nach jedem Lauf unverändert; die Läufe schrieben keinen Stempel.

## Verdikt

**Nicht blockierend.** Beide Liefer-Punkte sind gebaut und belegt, jede Zelle hält ihre Aussage.

## Ausstehend für die Closure

1. Merge nach `main`. Ändert er gegenüber `d72e6a5ef` allein Dateien der Ausnahme nach SPEC-542 Anm. 10 Nr. 6, gelten
   die E2E-Läufe; sonst laufen sie erneut.
2. §7 mit Exit und Commit je Target, Lerneintrag und Beobachtungs-Register.
3. Ausgang des Risikos aus §6: entfallen. Die Sperren schließen den Start eines Prozesses aus, B8 belegt es, und ohne
   Sperre oder mit Prüfung davor wird der Fall rot.
4. V-1 mit einem Satz.
5. Dieser Report unter `docs/reviews/`, Häkchen der DoD, `make gates` auf `main`.
