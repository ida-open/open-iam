# Review-Report: slice-630 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-630` @ `4864effe9`, Diff gegen `main` @ `1ef8d8a37` (im Zweig enthalten).

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-630, Code-Review vom selben Tag samt Fix-Nachweis zu F-1 bis F-6
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- SPEC-235 Nr. 7, SPEC-240 Nr. 1 bis 3, SPEC-256 Nr. 5, 9 und 11, SPEC-441 Nr. 4, SPEC-542 Anm. 10
- Pläne von slice-280, slice-615 und slice-631 bis slice-636
- Lauf- und Mutationsprotokolle des Implementers

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Der Plan stimmt an drei Stellen nicht mit dem Diff überein. (1) „gelesen, nicht geändert“ gilt nicht für SPEC-441 Nr. 4 a) (1): `28398a6ee` ergänzt dort die Folge zu S9; die Dateitabelle nennt `spec/specification.md` nicht. (2) Die Dateitabelle nennt `MemoryDoublesTest.kt` als geändert; gegen `main` ist die Datei gleich, der Fall ist in `PERS-CT-21` aufgegangen. (3) Sie nennt Verletzungen zu S2 bis S7; `Defect.kt` führt auch zwei zu S9. | Plan §3 gegen Diff | Plan slice-630 · „gelesen, nicht geändert“, „gezielte Verletzungen zu S2 bis S7“ | ja — `git diff --stat` | Plan nach dem Fix nicht nachgezogen |
| V-2 | LOW | Der Plan sagt, der E2E-Fall zu S7 habe keine eigene Mutation. Das trifft nicht mehr zu: Die Verifikation hat drei nachgetragen, siehe „S7 am E2E-Fall“. | DoD, Zeile „Zelle“ | Plan slice-630 §3 · „Der E2E-Fall zu S7 hat keine eigene“ | ja | Plan nach dem Fix nicht nachgezogen |

## DoD-Punkte

Alle drei Liefer-Punkte sind kritisch. Schreiben ist korrektheitskritisch: Fehlen Formen eines früheren Werts oder
stehen sie unter der falschen Ablageform, vergleicht eine Regel später falsch. Entfernen ist korrektheits- und
sicherheitskritisch: Es geht um vollständige Löschung und die Trennung der Mandanten. Das Schema trägt beides mit
Primärschlüssel, Fremdschlüssel und Mandantenspalte.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Schreiben | bestätigt | `writtenForms` und `insertForms`; S2 bis S5, S8, S9 rot belegt; Double und PostgreSQL bestehen `PERS-CT-21` |
| Entfernen | bestätigt | `formTables` führt beide Tabellen für `delete` und `eraseTenant`; `removeForms` reicht den Rest von `limit` weiter; S6, S7 rot belegt |
| Schema | bestätigt | `valueFormTable` gegen SPEC-256 Nr. 9 e) gelesen; S1 vergleicht die ganze Tabelle; DDL von `referenzschema` gelesen |
| Zellen, Mutationen, Satztabelle | bestätigt | siehe „Rote Belege“ und „Satztabelle“ |
| `@spec` und Matrix | bestätigt, selbst gefahren | `make spec-abdeckung` auf `4864effe9`: 0 Befunde, Matrix unverändert |
| `make stempel-check` | bestätigt, selbst gefahren | auf `4864effe9` Exit 0; keine Einheit ohne gültigen Stempel genannt |
| E2E bei Auslöser | bestätigt | siehe „Läufe“ |
| `make gates` | bestätigt auf `b92e05060`, auf dem Merge ausstehend | Exit 0; der Lauf auf dem Merge folgt vor dem Push |
| Review | bestätigt | Bericht liegt vor, kein HIGH oder MEDIUM |
| Closure-Notiz, Register, Risiken | ausstehend | Sache der Closure |
| Drei Paarungen | ausstehend | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Rote Belege

Gelesen sind alle Protokolle mit Diff und Meldung. Der Produktcode des Objektspeichers ist seit den ersten Mutationen
(`d591e3690`) unverändert, die Läufe zu S5 und S9 kamen nach dem Fix. Beide Kontrollläufe sind grün.

| Zelle | Mutationen | Urteil |
|---|---|---|
| S1 | Schlüssel ohne `key_id`, Index mit `unique`, auch `TOKENIZED`, Präfix unbekannt | trägt, Unit |
| S2 | Ablage unter der eigenen Form | trägt, Unit und Integration |
| S3 | frühere Zeilen beim Setzen entfernt | trägt, Unit und Integration |
| S4 | Satz ersetzt, ohne `ON CONFLICT`, Zeile überschrieben | trägt, Unit und Integration |
| S5 | leere Liste löscht; jede Version schreibt | trägt; die zweite allein in Unit, dieselbe Zeile steht in der Datenbank schon |
| S6 | nur `pfm_`, `limit` je Tabelle, Auswahl nach Ablageform, ohne Mandant | trägt, Unit und Integration |
| S7 | Zeilen bleiben, ohne Mandant, ohne Objekt | trägt, Unit und Integration; E2E unten |
| S8 | `COMMIT` nach dem Schreiben | trägt, Integration; am Double `NO_ROLLBACK` |
| S9 | erfundene Ablageform, Prüfung nach dem Schreiben, Prüfung nach dem Versionsvergleich | trägt, Unit, Integration und `PERS-CT-21` |

### S7 am E2E-Fall

Die Begründung im Plan reicht nach den Regeln zur Kritikalität nicht ganz. Richtig ist: Die Eigenschaft ist in Unit und
Integration rot belegt, und Zeilen, die stehen bleiben, weist der Fremdschlüssel ab. Er schützt aber nicht vor dem
umgekehrten Fehler, dem Löschen fremder Zeilen. Die DoD verlangt Fall und Mutation je Zelle, und der Punkt ist kritisch.
Deshalb nachgetragen, in einer Wegwerfkopie von `4864effe9` allein mit `ObjectDeletionCleanupDurchstichTest`
(ohne Mutation grün):

| Mutation | Ergebnis |
|---|---|
| Löschen erfasst `pfv_` nicht | rot: `OBJECT_REFERENCED`, der Fremdschlüssel weist das Löschen ab |
| Löschen nimmt die Formen aller Objekte des Mandanten mit | rot: Die Form des verbleibenden Objekts fehlt |
| Formen je Wert werden nicht abgelegt | rot: 0 statt 3 Zeilen vor dem Löschen |

Die Mandantenbedingung hält der E2E-Fall nicht, er führt einen Mandanten; sie ist in Unit und Integration rot belegt.

## Satztabelle

Jeder Satz von SPEC-235 Nr. 7 e), SPEC-256 Nr. 9 e) und SPEC-441 Nr. 4 a) (1) und d) hat Zelle oder Träger; Zählung und
Zuordnung stimmen. Zu SPEC-441 Nr. 4 a) (1) steht der Satz über die Pflicht des Aufrufers unter „Zu S9“.
Die Fitness Function von [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) ist aufgeteilt;
slice-615, slice-631 und slice-633 bis slice-636 nennen ihre Zeile im eigenen Plan. Den Bestand trägt slice-632.

## Befunde des Reviews

| Punkt | Ergebnis |
|---|---|
| F-1 | behoben. Das Double ruft `requireValues` in `insert` und `update` vor dem ersten Lesen und Schreiben; der Adapter bildet die Formen vor `accessFor`. `PERS-CT-21` fängt die Ausnahme, schreibt fest und findet nichts; `update` läuft mit veralteter und geltender Version |
| F-2 | behoben. SPEC-441 Nr. 4 a) (1) nennt die Folge; Code, KDoc des Ports und Adapter-Anleitung sagen dasselbe |
| F-3 | behoben. Dieselbe Stelle weist die Zusage dem Aufrufer zu |
| F-4 | behoben. S5 vom Implementer gefahren, S7 am E2E-Fall hier |
| F-5 | übergeben. Das Risiko steht in §6 von slice-630 und von slice-280 |
| F-6 | behoben. Die Matrix ist auf dem Merge ohne Änderung neu erzeugt |

## Läufe

| Lauf | Stand | Exit | Fälle |
|---|---|---|---|
| `make test`, `make contract-test` | `84e20957e` | 0 | Vertragsfälle: 599 `PASS`, 0 `FAIL` |
| `make integration-test` | `84e20957e` | 0 | Persistenz: 184, keiner übersprungen |
| `make e2e-embedded` | `b92e05060` | 0 | 237, keiner übersprungen |
| `make keycloak-e2e-embedded` | `b92e05060` | 0 | 15 (14 und 1), keiner übersprungen |
| `make gates` | `b92e05060` | 0 | — |

Von `84e20957e` bis `b92e05060` ändern sich allein Stempel und Matrix, von dort bis `4864effe9` allein Dateien unter
`docs/` und `spec/` (geprüft mit `git diff --name-only`). Das ist die Ausnahme nach SPEC-542 Anm. 10 Nr. 6; der Merge
verlangt keinen neuen E2E-Lauf. Bringt `main` vor dem Push eine Datei außerhalb der Ausnahme, laufen beide erneut.

**Merge:** In der Historie der Spezifikation fehlt keine Zeile einer der beiden Seiten, und keine kam hinzu. Gegen
`main` ändert der Zweig dort allein SPEC-441 Nr. 4 a) (1) und die zugehörige Historie-Zeile.

## Restrisiken

- **Bestand ohne Formen je Wert:** offen bis slice-632, betrifft allein Entwicklungsbestände.
- **Schreibaufwand:** eine zusätzliche Zeile je Wert und Schlüssel, nicht gemessen.
- **Laufzeit von `removeForms`:** `pfm_` ohne Index auf `key_id`, nicht gemessen; Träger slice-280.
- **Falsche Ablageform vom Aufrufer:** Nennt er eine Form im Objektzustand, die nicht unter den übergebenen ist, legt
  der Speicher sie ungeprüft ab. Produktiv übergibt noch niemand Formen; den Weg baut slice-317.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Objektspeicher, Layout, Ableitung, Präfixprüfung | geprüft, ohne Befund |
| Double, gezielte Verletzungen, Sollmengen | geprüft, ohne Befund |
| Vertragsfälle `PERS-CT-01`, `-04`, `-21`, `-22`, `ISO-02`, `ISO-03` | geprüft, ohne Befund |
| Altform des Objektspeichers | geprüft, ohne Befund; sie weist Formen ab |
| Adapter-Anleitung, Sensor-Beschreibungen, `harness/README.md` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Plan nach dem Fix nicht nachgezogen

## Verdikt

**Merge-blockierend:** nein. Schreiben, Entfernen und Schema erfüllen DoD und Spezifikation. V-1 und V-2 behebt die
Closure im Plan; eine Nachverifikation braucht es dafür nicht. Vor dem Push steht `make gates` auf dem Merge aus.

**Übergabe:** an den Planner für die Closure.
