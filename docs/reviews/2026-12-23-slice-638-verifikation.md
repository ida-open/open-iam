# Review-Report: slice-638 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-638` @ `21ef1678c`, Diff gegen `main` @ `f796b7657` (im Zweig enthalten).

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-638, Code-Review vom selben Tag samt Fix-Nachweis zu F-1, F-3 und F-6
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- SPEC-236 Nr. 1 und 8, SPEC-256 Nr. 7, SPEC-441 Nr. 2, SPEC-500 (`VLT-CT-01` bis `VLT-CT-07`), SPEC-542 Anm. 10
- Pläne von slice-280 und slice-317, dieser auf seinem Zweig @ `6aa9b7496`
- Lauf- und Mutationsprotokolle des Implementers; Closure-Entwurf (`entwurf.md`, `closure.patch`, `move638.sh`)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Die Satztabelle zählt die Sätze von Nr. 8 j) falsch. „Satz 5 bis 10“ endet vor dem gemeinsamen Commit, den die Zeile nennt; er ist Satz 11. `REKEY_VAULT` ist Satz 12, nicht der letzte. Ohne Zeile sind Satz 13 (Tresor-Varianten von `ISO-01`, `-02`, `-03`, `-06` prüfen b)) und Satz 14 (Auswahl der aktiven Schlüssel ist keine Operation des Ports). Der Code hält Satz 13: `ISO-03` ruft `getForUpdate` auf. | DoD, Zeile „Zellen“; SPEC-236 Nr. 8 j) | Plan slice-638 §3 · „j) Satz 5 bis 10“, „j) letzter Satz“ | nein — Abzählen | Satztabelle weicht vom Wortlaut der Spezifikation ab |
| V-2 | LOW | Der Träger des Risikos aus §6 steht nur auf dem Zweig von slice-317. Auf `main` nennt dessen Plan weder L8 und L9 noch slice-638 und führt `getForUpdate` noch als eigenen Bauteil. Geht slice-638 allein nach `main`, zeigt der Ausgang auf einen Plan ohne den Gegenstand. | Plan slice-638 §6; `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst | Plan slice-317 @ `f796b7657` · „wird im gemeinsamen Port-/Writerabschnitt umgesetzt“ | ja — Suche nach „L8“ im Plan auf `main` | Verschobener Gegenstand fehlt im Ziel-Slice |

## DoD-Punkte

Beide Liefer-Punkte sind korrektheitskritisch: Ohne die Sperre geht ein Verweis oder ein Suchschlüssel verloren, und ein
Eintrag wird entfernt, den eine Objektversion noch braucht; sein Klartext ist dann nicht rückführbar. V3 und V8 sind
sicherheitskritisch (Mandant, Rechte am Tresor).

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Port und Adapter | bestätigt | siehe „Port und Adapter“ |
| Vertrag | bestätigt | `VLT-CT-01` bis `-07` in beiden Berichten `PASS`, am Speicher und an PostgreSQL |
| Zellen, Mutationen, Satztabelle | bestätigt bis auf V-1 | siehe „Rote Belege“ und „Satztabelle“ |
| `@spec` und Matrix | bestätigt | alle neuen Fälle tragen Tags; `make spec-abdeckung` auf `21ef1678c` Exit 0, 0 Befunde, Baum unverändert |
| `make stempel-check` | bestätigt, selbst gefahren | auf `21ef1678c` Exit 0; keine Einheit „ohne Stempel“ oder „ungueltig“ |
| E2E bei Auslöser | bestätigt | siehe „Läufe“ |
| `make gates` | bestätigt | Exit 0 auf `21ef1678c`, sauberer Arbeitsbaum |
| Review | bestätigt | Bericht liegt vor, kein HIGH oder MEDIUM; F-1, F-3, F-5 und F-6 behoben |
| Closure-Notiz, Register, Risiko | ausstehend | Entwurf geprüft, siehe „Closure-Entwurf“ |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

### Port und Adapter

- **PostgreSQL:** `get_entry_for_update` sperrt die Zeile mit `FOR UPDATE` und liest danach in einer eigenen Anweisung.
  Damit sind auch die Suchschlüssel der vorigen Transaktion sichtbar. Ohne Zeile gibt es kein Ergebnis, der Adapter
  liefert `null`. `accessFor` prüft Mandant und Kontext vor dem Aufruf.
- **Ändernde Operationen:** `add_ref`, `release_ref`, `reseal_entry` und `erase_tenant` sperren dieselbe Zeile von
  `blf_vault_entry`, bevor sie Suchschlüssel anfassen.
- **Speicher:** `getForUpdate`, `addRef`, `release`, `reseal` und `eraseTenant` nehmen dieselbe ausschließliche Sperre
  und lesen danach erneut.
- **Rechte:** Die Laufzeitrolle hat allein `EXECUTE`, `PUBLIC` ist entzogen.

## Rote Belege

Gelesen sind alle `mut-*.txt` mit Diff und Meldung; der Exit 2 der gefilterten Läufe zählt nicht. Die SQL-Datei ist seit
den Mutationen (`118f4a88d`) unverändert, am Vertragsfall änderte sich seither die Reihenfolge und der Abbruch.

| Zelle | Speicher | PostgreSQL | Urteil |
|---|---|---|---|
| V1 | Suchschlüssel, Referenzzahl | dieselben zwei | trägt |
| V2 | Ausnahme, Platzhalter, Sperre auf Unbekanntes | Ausnahme, Platzhalter | trägt |
| V3 | Geltungsraum ungeprüft: `VLT-CT-07` und `ISO-03` | dieselben, dazu der Fall vor dem Funktionsaufruf | trägt |
| V4 | ohne Sperre, Stand vor dem Warten | ohne Sperre, `FOR SHARE`, `FOR KEY SHARE`, Stand vor dem Warten | trägt |
| V5 | Schreiben entweicht der Transaktion | Abbruch schreibt fest | trägt |
| V6 | je Operation eine übergangene Sperre | je Operation eine; dazu die Mutation unten | trägt |
| V7 | `get` und `find` warten, je mit Meldung geprüft | beide; `get` seit `8bb67df35` an der eigenen Prüfung | trägt |
| V8 | entfällt | ohne Recht, Recht an der Tabelle, `PUBLIC`; in I und E2E | trägt |

**Abbruch bei ändernden Operationen an PostgreSQL:** Der Beleg reicht ohne eigene Mutation. Wartet eine Operation nicht,
wird sie vor dem Ende der Bindung rot; dieser Teil der Prüfung ist für Commit und Abbruch derselbe Code (V6). Danach
bleibt als Bruch nur ein Stand, der den Abbruch überlebt; ihn stellt die Mutation zu V5 am `rollback` her, das jede
Operation durchläuft. Wer vor der Sperre liest, sieht nach einem Abbruch den richtigen Stand; diesen Bruch zeigt
allein der Commit.

**Nachgetragen:** Für den Teil „setzt auf dem dann geltenden Stand auf“ (V6) fehlte an PostgreSQL ein roter Beleg: Alle
vier Mutationen brachen am Warten. Eigene Mutation in einer Wegwerfkopie von `21ef1678c`: `release_ref` liest ohne
`FOR UPDATE`, `add_ref` rechnet mit einem vor der Sperre gelesenen Wert. Beide warten und verlieren einen Verweis.
Von 177 Fällen wird genau `VLT-CT-07` rot: „addRef setzt nach Commit nicht auf deren Stand auf; release setzt nach
Commit nicht auf deren Stand auf“. Nach dem Abbruch meldet der Fall nichts, wie oben begründet.

## Satztabelle

| Zeile | Ergebnis |
|---|---|
| SPEC-236 Nr. 8 j) Satz 1 bis 4, `VLT-CT-07` | Fälle V1 bis V7 vorhanden und rot belegt |
| j) Satz 5 bis 11, slice-317 | auf seinem Zweig genannt: O5, O8, O14, L3, L5; Zählung V-1, Stand auf `main` V-2 |
| j) Satz 12, slice-280 | genannt: §3 „Gebundene Tresorlesung“, Startbedingung slice-638 |
| [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md), Fitness Function Zeile 1 | beide Targets gefahren, Exit 0 |
| Zeile 2 | Ausnahme; slice-317 führt sie in seiner Satztabelle, den Gruppenfortschritt slice-280 |
| Zeile 3 | `make gates` und `make spec-abdeckung`, Exit 0 |

## Fixes zu F-1 und F-3

- **F-1:** `readsDoNotWait` läuft vor jedem Teil, der `get` neben einer Bindung aufruft. Der Fall „eine wartende Lesung
  des Tresors wird an ihrer eigenen Prüfung rot“ hält die Meldung für `get` und `find`; an PostgreSQL bestätigt
  `mut-it-fix-get-wartet`.
- **F-3:** Das KDoc nennt die Frist für Antworten und die zehnfache der haltenden Transaktion; `HOLD_FACTOR` ist 10.
  `changesWait` beendet je Operation mit Commit und mit Abbruch. Damit stimmen die Sätze in den Beschreibungen von
  `make contract-test` und `make integration-test`.

## Läufe

| Lauf | Stand | Exit | Fälle |
|---|---|---|---|
| `make contract-test` | `923368fbb` | 0 | 599 `PASS`, 0 `FAIL` |
| `make integration-test` | `923368fbb` | 0 | 195, keiner übersprungen; 5 Einheiten `PASS` |
| `make e2e-embedded` | `923368fbb` | 0 | 237, keiner übersprungen |
| `make keycloak-e2e-embedded` | `21ef1678c` | 0 | 15 (14 und 1), keiner übersprungen |
| `make spec-abdeckung`, `make gates` | `21ef1678c` | 0 | — |

Von `923368fbb` bis `21ef1678c` ändern sich allein Dateien unter `docs/`, `spec/` und `stempel/` (geprüft mit
`git diff --name-only`). Das ist die Ausnahme nach SPEC-542 Anm. 10 Nr. 6; der Merge von `main` danach verlangt keinen
neuen Lauf. Die Begründung deckt den Endstand. Ausgelöst sind die E2E-Targets durch
`PostgresPseudonymVaultDurchstichTest.kt` (Nr. 7), und zwar alle bestehenden: `make e2e-embedded` und
`make keycloak-e2e-embedded`. Bringt `main` vor dem Merge eine Datei außerhalb der Ausnahme, laufen beide erneut.

## Risiko „bestehende Tresore kennen die Funktion nicht“

L8 und L9 tragen den Ausgang „weiter offen, Träger slice-317“. L8 beginnt beim Tresor ohne `get_entry_for_update` und
prüft Nachtrag, Wiederholung, Rechte und Fehler ohne Teilwirkung in der Integration; L9 hält Rollenprüfung und gleichen
Text der Funktion. Tragende Stelle ist SPEC-256 Nr. 7. Ein zweiter Aufrufer kommt nicht zuvor: slice-280 startet nach
slice-317. Bis dahin ruft kein Produktpfad die Funktion auf. Offen ist allein V-2.

## Plan gegen Diff

Jede Datei des Diffs steht in §3 und umgekehrt; 17 Kotlin-Dateien wie angegeben. `find` und `get` sind unverändert, ein
Aufruf aus Objektschreiber oder Lauf ist nicht dazugekommen.

## Closure-Entwurf

Häkchen, Ausgang, Zahlen (14 Verletzungen am Speicher, 19 und 1 Mutationen an PostgreSQL, 3 in E2E), Tabelle der Läufe,
Lerneintrag und Register-Belege stimmen mit den Belegen überein. Zu ergänzen:

1. **Satztabelle (V-1)** fehlt im Patch: „Satz 5 bis 11“, „Satz 12: `REKEY_VAULT`“, neue Zeilen für Satz 13 (`ISO-03`
   mit `getForUpdate`, dazu V3) und Satz 14 (Abgrenzung, kein Fall).
2. **Plan von slice-317 (V-2):** Seine Fassung mit L8 und L9 geht vor oder mit slice-638 nach `main`, allein die
   Plandatei. Der Beleg zu „Benannt statt gebaut ohne Träger“ sagt „dort ergänzt“; auf `main` stimmt das erst dann.
3. **Mutationen:** die nachgetragene zu V6 nennen.
4. **`make stempel-check`:** `21ef1678c`, Exit 0.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Port, Signaturstand, beide Adapter, SQL | geprüft, ohne Befund |
| `VLT-CT-07`, `ISO-03`, gezielte Verletzungen | geprüft, ohne Befund |
| Integration und E2E zu V8 | geprüft, ohne Befund |
| Anleitung für eigene Adapter, Sensor-Beschreibungen | geprüft, ohne Befund |
| Stempel der Integrations- und Generator-Einheiten | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Satztabelle weicht vom Wortlaut der Spezifikation ab · Verschobener Gegenstand fehlt
im Ziel-Slice

Die zweite Klasse trat schon als F-2 im Review auf. Geprüft ist deshalb jeder Verweis der Satztabelle und aus
§6: Allein slice-317 fehlt der Gegenstand auf `main`, slice-280 führt ihn dort.

## Verdikt

**Merge-blockierend:** nein. Port, Adapter und Vertrag erfüllen DoD und Spezifikation. V-1 und V-2 behebt die Closure in
Plandateien; eine Nachverifikation braucht es dafür nicht.
Alle Pflichtläufe liegen mit Exit 0 vor.

**Übergabe:** an den Planner für die Closure; V-1 und V-2 gehen in §7.
