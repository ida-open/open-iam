# Review-Report: Planreview slice-745 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-745 auf `main` `2e2a37650`; Zweig slice-280 `2607c6921`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-300 Nr. 2 e), SPEC-352 Nr. 7, SPEC-446 Nr. 3 und 5, SPEC-486;
[ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md); slice-280, slice-739,
slice-777; `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** wie im Plan genannt: Port, Audit-Feld, Szenarien, Fixture und Double. Auf keinem Zweig liegen Tabelle,
Umsetzung oder Worker. slice-280 legt den ersten Worker in `blf-security` an.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die `BGW-SC`-Szenarien laufen nicht gegen eine Umsetzung, die allein `ISSUER_REJECTION_SUMMARY` führt. `BGW-SC-07` bis `BGW-SC-09` nehmen die erste Arbeit mit Mandant; die Liste ist hier leer, und der Fall endet mit einer Ausnahme. Der Plan nennt `BackgroundWorkScenarios.kt` nicht. | SPEC-486 Nr. 4 „Je Umsetzung prüfen sie“ | `BackgroundWorkScenarios.kt` · „val work = tenantWork().first()“ | ja — Lauf mit dieser Menge | Szenarien setzen Mandantenarbeit voraus |
| F-2 | LOW | Offen ist, was bei unbekanntem Ausgang des Commits gilt. Eine Wiederholung zählte die Abweisung womöglich doppelt; R13 deckt allein den Konflikt. | SPEC-441 Nr. 2 e) | Plan §3 · R11, R13 | ja — R13 | Randlage fehlt |
| F-3 | LOW | Liest die Umsetzung die Uhr vor der Sperre, trägt eine wartende Abweisung einen früheren Zeitpunkt als die vor ihr festgeschriebene; `over_to` liegt dann vor `over_from`. | SPEC-352 Nr. 7 d) „der letzten davon“ | Plan §3 · R3, R16 | ja — R16 | Uhr vor der Sperre |
| F-4 | LOW | „Kein Upgrade … wie bei slice-743“: Die Entscheidung des Nutzers galt slice-743. slice-280, slice-279 und slice-774 rüsten ihre Tabellen und Spalten nach; ein Bestand nach slice-280 bekäme hier keine Tabelle, und der Worker scheiterte bei jedem Lauf. | `docs/referenzanwendung/registry-text-upgrade.md` | Plan §1, letzter Ausschluss | nein — Entscheidung | Uneinheitliche Nachrüstung |
| F-5 | LOW | In §4 fehlen slice-777 (ändert `BGW-SC-07` und die Fixture) und slice-279 (ändert dieselbe Schemaressource und die Basiskomposition). | `AGENTS.md` §6 | Plan §4, Berührungen | nein — Review | Berührung nicht genannt |

## Wortlaute

**§3, Dateitabelle (F-1):**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `BackgroundWorkScenarios.kt`, `BackgroundWorkOwnershipTest.kt` in `blf-testing` | update | Umsetzung ohne Arbeit mit Mandant: `BGW-SC-08` prüft sie mit `INSTALLATION`; `BGW-SC-07` und `BGW-SC-09` haben dort keinen Gegenstand und tragen das als Teil-Vermerk |

**§3, neue Zelle (F-1):**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R19 | `BGW-SC-01` bis `BGW-SC-09` gegen Double und Kern, die allein `ISSUER_REJECTION_SUMMARY` führen; dazu die Umsetzungen mit Mandantenarbeit wie bisher | grün; Teil-Vermerk allein an `BGW-SC-03`, `BGW-SC-04`, `BGW-SC-07` und `BGW-SC-09`; vor `READY` `NOT_INITIALIZED` mit unveränderter Zeile | Vertrag | Prüfung auf `READY` entfällt; Teil-Vermerk auch bei Mandantenarbeit |

In der Satztabelle nennt die Zeile zu Nr. 7 g), `SPEC-486` und `SPEC-536` auch R19, ebenso die DoD-Zeile unter
„Sammelereignis“.

**R13 (F-2):** Klasse ergänzen „; Commit mit unbekanntem Ausgang“, Erwartung „; dabei `PERSISTENCE_UNAVAILABLE` ohne
Wiederholung und ohne Metrik“, Mutation „; unbekannter Ausgang wird wiederholt“.

**R16 (F-3):** Erwartung ergänzen „; `from` liegt nicht nach `to`“, Mutation „; Uhr vor der Sperre gelesen“.

**§1, letzter Ausschluss (F-4),** falls der Nutzer nichts anderes entscheidet, streichen und in §3 ergänzen:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `DdlFixtureQuellen.kt`, Migrationspaar, `NeutralesUpgradeIntegrationTest.kt`, `docs/referenzanwendung/registry-text-upgrade.md` | update | Tabelle im Bestand nachrüsten, Form wie in slice-280 |

**§4, Berührungen (F-5):**

> - slice-777 ändert `BGW-SC-07` und die Fixture der Szenarien; slice-279 ändert `blf-security.yaml` und die
>   Basiskomposition. Wer als Zweiter auf `main` geht, gleicht an.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| R1 bis R12, R14, R15, R17, R18 | geprüft gegen SPEC-352 Nr. 7 und SPEC-300 Nr. 2 e), ohne Befund |
| Sperre einer fehlenden Zeile | gesichert: `RecordStore.get` sperrt den Schlüssel auch ohne Datensatz, auch bei `blf_installation_` (SPEC-446 Nr. 3 a) und d)); die Rückführung „blockiert“ ist nicht zu erwarten |
| Backoff nach SPEC-486 Nr. 1 b) | gilt allein für `ALL_TENANTS`, nicht für diesen Worker |
| Abgrenzung zu slice-510, slice-511, slice-512, slice-747 | stimmt |
| slice-296, slice-434, slice-775 | keine gemeinsame Datei außer `Basiskomposition.kt` |
| Größe | passt in einen Slice; der in §4 genannte Schnitt trägt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen:** Szenarien setzen Mandantenarbeit voraus · Randlage fehlt · Uhr vor der Sperre · Uneinheitliche
Nachrüstung · Berührung nicht genannt

## Verdikt

**Baubar:** ja, sobald F-1 eingearbeitet ist, slice-280 in `done/` liegt und der Nutzer den Bau freigibt. Zu F-4 genügt
ein Satz des Nutzers. Eine Nachschau ist nicht nötig, wenn die Wortlaute unverändert übernommen werden.
