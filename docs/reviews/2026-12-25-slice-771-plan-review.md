# Review-Report: Planreview slice-771 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, Entscheidungen und den Code, auf dem der Slice aufsetzt.

**Gegenstand:** `slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen`, Plan auf `plan-start`
`9df6f07e6`; Code auf slice-296 `a58d6f805`, slice-280 `2607c6921`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- SPEC-256 Nr. 1, SPEC-428 Nr. 8, SPEC-441 Nr. 9 (`PERS-CT-33`)
- [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 4 und Nr. 6
- [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten); `AGENTS.md` (Hard Rules)

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Lücke wird nur zur Hälfte geschlossen: Eine ältere Tabelle, die auch das Inventar nicht nennt, bleibt unsichtbar. Keine Zelle vergleicht die Zuordnung mit den Tabellen, die in der Datenbank wirklich stehen. Der heutige Bestandskatalog prüft nur, ob die **genannten** Tabellen vorhanden sind. Mit unvollständigen Unterlagen entstünde ein Nachweis, und `deregister` meldete weiter `DEREGISTERED`. | SPEC-256 Nr. 1 „prüft das physische Schema“, „Eine fehlende … Zuordnung … erlaubt keinen positiven Nachweis“ | `PostgresReplayCatalogSetup.kt` · „private fun lockAndCheck“; Plan §3 · H7 | ja — Zelle H9 | Prüfung nur in einer Richtung |
| F-2 | MEDIUM | Der Plan nennt keine Quelle für die Zuordnung Typ → Artefakt. Die Schemaableitung kennt nur Ressourcen und Snapshots, nicht den liefernden Provider; ihn kennt allein `referenceModuleRegistry`. | SPEC-256 Nr. 1 „Bindungen der Typprovider“ | `ReferenceModuleRegistry.kt` · „registry.typeIdsByProvider“; Plan §3, dritte Zeile | nein — Review | Herkunft der Angabe nicht benannt |
| F-3 | MEDIUM | „Migrations- und Restore-Werkzeuge“ ist nicht aufgezählt. Ein Upgrade-Target, das eine Modultabelle anlegt, ohne den Nachweis nachzuziehen, macht ihn falsch: Er wirkt vollständig, kennt die neue Tabelle aber nicht. | SPEC-256 Nr. 1 „veröffentlicht Schema und Nachweis gemeinsam“ | `PostgresProcessActivationUpgrade.kt`, `PostgresValueFormUpgrade.kt`; Plan §3, dritte Zeile | ja — Zelle H10 | Schreibwege nicht aufgezählt |
| F-4 | MEDIUM | slice-280 fehlt. Beide Slices ändern `DdlFixtureQuellen.kt` und dieselben erzeugten DDL-Stände; slice-280 ergänzt außerdem eine Modultabelle von `blf-security` samt Nachrüstung, die der Nachweis führen muss. Eine neue Tabelle im Adaptergrundschema ändert alle Stände, die das Grundschema enthalten. | Plan §4 | Diff slice-280: `DdlFixtureQuellen.kt`, `referenzschema/`, `berechnungsstand-vorher/`, `prozessaktivierung-vorher/`, `urheberstaende-vorher/`, `upgrade-vorher/` | ja — `make integration-test-blf-persistence-postgresql` | Gemeinsame Dateien nicht benannt |
| F-5 | MEDIUM | Der Vertragsfall `PERS-CT-33` verlangt heute Leere ohne Nachweis. Mit der neuen Regel wird er an beiden Adaptern rot, solange der Aufbau keinen Nachweis einrichtet. Der Plan nennt weder das veröffentlichte Testkit noch, dass `ModuleRegistry` und Port dafür unverändert bleiben können. | SPEC-441 Nr. 9 | `InstallationManifestContract.kt` · „private fun layoutObservations“; Plan §3, zweite Zeile | ja — `make contract-test` | Vertragsfall nicht nachgezogen |
| F-6 | LOW | „Der Start ändert ihn nicht“ (DoD) hat keine Zelle. Der Haken zum zusätzlichen E2E-Lauf behauptet eine Änderung am Start, §1 schließt sie aus. | Plan §1, §2 | Plan §2 · „Der Slice ändert Start oder Verdrahtung“ | ja — Zelle H11 | DoD-Satz ohne Zelle |

### Szenario zu F-1

Ein Modul legte früher `ext_auftrag_alt` an; die Tabelle steht noch mit Zeilen von Mandant A. Die Unterlagen des
Betreibers nennen sie nicht. Die Übernahme prüft nur die genannten Tabellen, schreibt den Nachweis, und das Austragen
gelingt. Beim Löschen von A bleiben die Zeilen stehen.

## Wortlaute

### §3, neue Zellen

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| H9 | Übernahme oder Migration, während in der Datenbank eine Tabelle mit einem der Präfixe des Frameworks steht, die weder das Grundschema noch die Zuordnung nennt | kein Nachweis; der Fehler nennt die Tabelle; Schema und Nachweis unverändert | Integration | allein geprüft, ob genannte Tabellen vorhanden sind |
| H10 | je Upgrade-Target aus der Liste unten, vorher mit Nachweis; danach eine Zeile allein in der neuen Tabelle | Nachweis führt die neue Tabelle; `deregister` ist `IN_USE` | Integration | Target schreibt den Nachweis nicht fort |
| H11 | Komposition mit weiterem Modul startet und trägt es ein | Nachweis unverändert; Austragen des nicht nachgewiesenen Moduls ist `IN_USE` | Integration | Eintragen ergänzt den Nachweis |

H4 ergänzen: „… fehlt, auch weil seine Tabelle fehlt, …“.

### §3, Festlegungen (F-1, F-2, F-3, F-5)

> **Vollständigkeit in beide Richtungen:** Die Bereitstellung liest unter ihren Sperren die vorhandenen Tabellen aus dem
> Systemkatalog (`PostgresCatalogDigest.tables`). Jede mit einem Präfix nach `SPEC-256` Nr. 5 (`obj_`, `rel_`, `pfm_`,
> `pfv_`, `blf_`, `iam_`, `ext_`) steht entweder im Adaptergrundschema oder in der Zuordnung; sonst entsteht kein
> Nachweis. Start und Austragen lesen den Systemkatalog nicht.
>
> **Quelle der Zuordnung:** Die Zuordnung entsteht aus denselben `CurrentModuleLayout` je Artefakt, die
> `referenceModuleRegistry` aus Providern, Snapshots und Ressourcen bildet, und aus den Tabellen des Ausgangsinventars.
> Der Aufbau ohne Typregister führt Rollen und Konten ohne Artefakt; für ihn entsteht kein Nachweis, und das Austragen
> ist dort `IN_USE`, bis slice-610 ihn ablöst.
>
> **Prüfung beim Austragen:** `inspect` nimmt als Solldomäne die Vereinigung aus dem Nachweis des Artefakts und der
> aktuellen Deklaration. Fehlt der Nachweis oder nennt er eine Tabelle der Deklaration nicht, endet `inspect` mit
> `ManifestUnreadable`; `deregister` macht daraus schon heute `IN_USE`. Port, Signaturstand und `ModuleRegistry` bleiben
> unverändert.
>
> **Schreibwege des Nachweises,** alle über eine gemeinsame Funktion der Bereitstellung in der Transaktion ihres DDL:
> Ersteinrichtung (`replay-layouts.sql` bzw. sein Gegenstück), `PostgresReplayCatalogSetup.adopt` und `migrate`,
> `make process-activation-upgrade`, `make value-form-upgrade` und die Nachrüstung der Lauftabelle aus slice-280. Ein
> Target, das nur Spalten oder Tabellen des Grundschemas ändert, lässt den Nachweis stehen. Fehlt der Nachweis vor dem
> Lauf, legt keines ihn an; das tut allein die Übernahme.

### §3, Tabelle der Dateien

Zeile `ModuleRegistry.kt` streichen. Ergänzen:

| `blf/testing/blf-testing/src/main/` (`InstallationManifestContract.kt`) | update | Aufbau von `PERS-CT-33` richtet den Nachweis ein; dazu ein Fall ohne Nachweis, der keine Leere belegt |
| `DdlFixtureQuellen.kt`, `src/integration/fixtures/ddl/` | update | Tabelle des Nachweises im Grundschema und Migrationspaar davor/danach; alle Stände mit Grundschema neu erzeugt (`make integration-ddl-schreiben-blf-persistence-postgresql`) |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Nachweis für einen vorhandenen Bestand einrichten |

### §3, Satztabelle, neue Zeilen

| `SPEC-256` Nr. 1: Vergleich mit dem physischen Schema | H9 |
| `SPEC-256` Nr. 1: Registrierung in der Laufzeit verändert den Nachweis nicht | H11 |
| `SPEC-256` Nr. 1: Ausschluss laufender Bindungen und Werkzeugläufe bei einer Änderung | Ausnahme: slice-572; bis dahin gilt die Anleitung, alle Instanzen anzuhalten |

### §2 (F-6)

Den Haken zum zusätzlichen E2E-Lauf vor dem Review streichen. Der Haken zu den E2E-Läufen an der Closure bleibt.

### §4, Berührungen (F-4)

> **Berührungen:** [slice-280](../plan/planning/in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)
> ändert
> `DdlFixtureQuellen.kt` und die DDL-Stände und geht voraus. Dieser Slice darf vorher beginnen, erzeugt die Stände aber
> erst nach dem Merge von slice-280 und nimmt dessen Lauftabelle auf. slice-316 ergänzt danach eine Tabelle in
> `blf-engine.yaml` und erzeugt die Stände neu.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ist-Angabe zu `deregister` und `PostgresInstallationModules` | stimmt |
| H1 bis H8 | geprüft; bis auf die Ergänzung zu H4 ohne Befund |
| Anleitung „Stillgelegtes Modul austragen“ | richtig und verständlich; sie warnt vor älteren Tabellen, bis dieser Slice baut |
| `Basiskomposition.kt` | wird nicht berührt; kein Konflikt mit slice-073, 316 und 615 |
| Größe | passt in einen Slice; wird die Übernahme (H7 bis H9) zu groß, ist der in §4 genannte Schnitt sicher, weil ohne Nachweis `IN_USE` gilt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Prüfung nur in einer Richtung · Herkunft der Angabe nicht benannt · Schreibwege nicht
aufgezählt · Gemeinsame Dateien nicht benannt · Vertragsfall nicht nachgezogen · DoD-Satz ohne Zelle

## Verdikt

**Baubar:** ja, sobald die Wortlaute eingearbeitet sind und slice-296 auf `main` liegt; vorher nein wegen F-1. Die
DDL-Stände entstehen erst nach slice-280. Eine Nachschau auf §3 und §4 genügt.

## Nachtrag: Nachschau

**Review-Art:** Plan, Nachschau auf §3 und §4 · **Gegenstand:** slice-771 auf `plan-start` `544a606a4` ·
**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6

Nur gelesen: kein Gate, kein Testlauf. Grundlage ist der Bericht `2026-12-25-slice-771-plan-review.md`.

| Gegenstand | Ausgang |
|---|---|
| F-1 (Vergleich mit dem Systemkatalog) | behoben: „Vollständigkeit in beide Richtungen“, H9 |
| F-2 bis F-6 (Schreibwege, Quelle der Zuordnung, Prüfung beim Austragen, Vertragsfall, Berührungen) | behoben: H4, H10, H11, Festlegungen in §3, Dateitabelle, §4 |
| Reihenfolge zu slice-280 und slice-316 | stimmt: Stände erst nach dem Merge von slice-280, slice-316 danach |

Neue Befunde: keine. Zwei Angleichungen ohne Wirkung auf den Bau:

- §3, Satztabelle, Zeile zu [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 4:
  „H4, H7, H8, H9“.
- §4, Start: „Das Planreview ist eingearbeitet, die Nachschau bestanden; der Nutzer gibt den Bau eigens frei.“

**Verdikt:** baubar, sobald slice-296 auf `main` liegt und der Nutzer den Bau freigibt. Die DDL-Stände und der Fall von
H10 zur Lauftabelle entstehen erst nach dem Merge von slice-280.
