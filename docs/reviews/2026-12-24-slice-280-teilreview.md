# Review-Report: slice-280 — Schlüsselbestand abgleichen und Läufe anlegen (Teilreview) — 2026-12-24

**Review-Art:** Code — Diff gegen Plan, ADRs, Spezifikation und Hard Rules.

**Gegenstand:** `slice-280`, Zweig `slice-280`, Stand `fa4e88d07`, Diff `main...slice-280` mit `main` bei `8f356bb1f`.
Gebaut sind der Abgleich, die Anlage der Läufe, die Lauftabelle mit Migrationspaar, der Worker und die Doku.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: Kennung, nicht Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand ist davon nicht betroffen.

**Nicht geprüft, nach Auftrag:** Verdrahtung in der Basiskomposition, A5, A9 und A16 (offen), A7 (Fehlercode, beim
Architect). Die Lesarten zu Akteur, `startedAt`, `compromisedFrom`, Siegelzeile und ungültigen Einträgen prüft der
Architect.

**Eingangs-Kontext:**

- Plan von `slice-280` §1 bis §8
- SPEC-236 Nr. 3 bis 7, SPEC-241 Nr. 2, SPEC-486, SPEC-495, dazu das Tabellenverzeichnis der Persistenz
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- `AGENTS.md` §3

**Selbst gefahren.** Eine Wegwerfkopie auf `fa4e88d07`, je Lauf `PseudonymAbgleichTest`, `PseudonymLaufanlageTest` und
`PseudonymKeyWorkTest` auf JDK 21. `make gates`, `make integration-test` und die E2E-Targets sind hier nicht gefahren;
was an PostgreSQL hängt, ist gelesen.

| Lauf | Ergebnis |
|---|---|
| Unveränderter Stand | grün |
| `sealKeyId` aus dem Stand vor dem Wechsel | rot |
| erstes `compromisedFrom` eines `VAULT`-Schlüssels ist kein Anlass | rot |
| Zeile entsteht mit einem Schlüssel, dessen Stand eine Marke trägt | rot |
| `activeMac` ohne Filter auf den Zweck `MAC` | **grün**, F-1 |
| Zustand des Mandanten in der Transaktion nicht erneut geprüft | **grün**, F-1 |
| Rechtezähler nicht gesperrt | **grün**, F-1 |
| Anspruch einer Instanz auf den fälligen Abgleich ohne Wirkung | **grün**, F-1 |
| Mandantensatz ohne Sperre gelesen | **grün**; trägt A5, offen |
| Reihenfolge `MAC` vor `VAULT` entfernt | **grün**; ohne Folge, siehe „Zwei Instanzen“ |
| `it.keyId in recorded` im Filter entfernt | **grün**; ohne Folge, der Bestand lässt den Fall nicht zu |
| Aufräumen der Fälligkeiten entfernt | **grün**; ohne Folge für die Erfassung |
| Zwei Probefälle nach Vorschlag (a) und (b) | grün am unveränderten Stand, je rot unter ihrer Mutation |

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Code ist an diesen Stellen richtig, aber kein Fall hält sie. (a) Der Filter auf `MAC` in `activeMac`: Fällt er weg, verdeckt ein `VAULT`-Schlüssel mit jüngerem `validFrom` den Wechsel des aktiven `MAC`-Schlüssels. Der Lauf `REKEY_VAULT` entsteht dann nie, und alle Fälle bleiben grün, weil ihr `VAULT`-Schlüssel nie jünger ist. (b) Die zweite Prüfung des Mandanten in der Transaktion: Ohne sie schreibt ein Abgleich, dessen Mandant nach dem Auflisten in den Löschlauf geht, noch Stand, Ereignis und Läufe. A5 prüft den umgekehrten Fall. (c) Sperre des Rechtezählers und Anspruch der Instanz nennt das KDoc als Zusage; auch sie hält kein Fall. | SPEC-241 Nr. 2 a), SPEC-236 Nr. 4 a); Reviewer-Skill „Tragende Stelle ohne Fall“ | `PseudonymKeyReconciliation.kt` · „it.purpose == KeyPurpose.MAC && it.activatedAt != null“; `PseudonymKeyWork.kt` · „val open = tenants.find“, „counters.lock(tx, tenantId“, „if (!claim(“ | ja — Mutationen oben | Tragende Stelle ohne Fall |
| F-2 | LOW | `attempt` fängt jede `Exception`, auch `InterruptedException`, und stellt das Unterbrechen nicht wieder her. Hält `close` den Worker während eines Provider-Aufrufs an, gilt dieser Mandant als bearbeitet, und der Faden geht die übrigen Mandanten noch mit vollen Provider-Aufrufen durch. `close` wartet so lange. Daten gehen nicht verloren. | Maintainability; KDoc von `close` | `PseudonymKeyView.kt` · „catch (_: Exception)“ | ja — Fall mit unterbrochenem Provider | Unterbrechen verschluckt |
| F-3 | LOW | Der Satz „In diesem Stand vernichten Sie keinen Schlüssel“ gilt ohne Ausnahme. Beim Löschen eines Mandanten verlangt das Handbuch aber gerade die Vernichtung seiner Schlüssel; ein Betreiber, der dem Verbot folgt, lässt den Mandanten in `DELETION_PENDING` stehen. Außerdem gilt „Ein Wechsel ohne Vernichtung ist möglich“ nicht für das Zurückführen, wenn der alte Tresorschlüssel widerrufen oder kompromittiert ist: Er öffnet dann allein im Lauf `REKEY_VAULT`, den noch niemand ausführt. | SPEC-236 Nr. 3 b); Plan §1 | `docs/user/pseudonymisierung.md` · „In diesem Stand vernichten Sie keinen Schlüssel“ | nein | Grenze ohne ihre Ausnahme |

## Vorschlag

**F-1**, drei Fälle, der vierte Punkt im KDoc oder als Fall:

> (a) In `je Anlass entstehen die Läufe einmal` ein weiterer Anlass: `VAULT`-Schlüssel mit `validFrom` nach dem beider
> `MAC`-Schlüssel, danach wechselt der aktive `MAC`-Schlüssel; erwartet ist `rekey("vault-1")`.
>
> (b) `geht der Mandant nach dem Auflisten in den Löschlauf, erfasst der Abgleich nichts`: Die Sicht setzt im Aufruf
> von `keys` am Mandanten `erasureStartedAt`; erwartet sind `WorkResult(0, false)`, kein Datensatz, kein Ereignis, kein
> Lauf.
>
> (c) Ein `CounterStore`, der die Aufrufe festhält: `RIGHTS` wird mit `SHARED` vor dem Mandantensatz gesperrt. Zum
> Anspruch: Während `keys` eines ersten Aufrufs läuft, ruft ein zweiter dieselbe Instanz auf und erhält
> `WorkResult(0, false)`.

**F-2**, in `attempt` vor dem allgemeinen Fang:

> `catch (_: InterruptedException) { Thread.currentThread().interrupt(); null }`

In `allTenants` endet die Schleife vor dem nächsten Mandanten, wenn der Faden unterbrochen ist.

**F-3**, Handbuch:

> **In diesem Stand vernichten Sie keinen Schlüssel**, weder einen Pseudonym- noch einen Tresorschlüssel. Ausgenommen
> ist das Löschen eines Mandanten (mit Link auf `mandanten-verwalten.md`, „Schlüssel nach dem Löschen vernichten“).

und nach „neue Werte entstehen unter dem neuen.“:

> Einträge unter einem widerrufenen oder kompromittierten Tresorschlüssel lassen sich bis dahin nicht zurückführen.

## Prüffragen des Auftrags

- **Atomarität: hält.** Stand, Siegelzeile, Läufe und Ereignisse schreibt ein Aufruf in einer Transaktion des
  Mandanten; der Provider wird davor gelesen. Ein verlorener Vergleich wirft, ein Ausfall beim zweiten Lauf rollt alles
  zurück (Fall im Speicher). Unter PostgreSQL trägt es A5, offen.
- **Zwei Instanzen: ein Lauf je Anlass, soweit gelesen.** Jeder Anlass hängt an einer Fortschreibung mit
  Compare-and-Set oder am Wechsel der Zeile unter ausschließlicher Sperre. Wer verliert, liest neu und findet nichts
  mehr zu tun. Aktivieren zwei Instanzen gleichzeitig verschiedene neue `MAC`-Schlüssel, entsteht je Aktivierung ein
  Lauf; den Wechsel auf den jüngeren sieht immer die Instanz, die ihn schreibt. Ein Deadlock endet als `CONFLICT` und
  wird wiederholt.
- **Neustart: hält.** Die Fälligkeit liegt nur im Speicher, der Anlass im erfassten Stand. Nach einem Neustart läuft der
  Abgleich sofort und findet allein, was noch nicht erfasst ist.
- **Kein verlorener Anlass: keinen gefunden.** Eine ältere Sicht erfasst höchstens frühere Aktivierungen. Scheitert
  `keys`, bleibt der Stand; scheitert die Datenhaltung, bleibt der Abgleich fällig.
- **Schlüsselmaterial und Klartext: kein Fund.** Das Ereignis trägt `keyId` und Grund, die Tabelle Kennungen, Zahlen
  und Zeiten. Der Abgleich ruft allein `keys` und `activeKeyId` auf und liest keine Meldung des Providers.
- **Mandantentrennung: hält.** Jeder Zugriff prüft den Geltungsraum; der Primärschlüssel beginnt mit `tenant_id`. Der
  Löschlauf erfasst die neue Tabelle, weil der Satzspeicher jede deklarierte Mandantentabelle leert.
- **Tabelle und Migration: passen.** Schlüssel und Index entsprechen dem Verzeichnis der Spezifikation, Pflicht- und
  leere Spalten SPEC-241 Nr. 2. `pseudonym-state-upgrade` endet am Schema ohne Lauftabelle, danach folgt
  `pseudonymization-run-upgrade`; die Anleitung nennt dieselbe Folge. Beide Skripte sind aus den neutralen Schemas
  erzeugt, der Integrationsfall vergleicht den Katalog mit der Neuinstallation. Hier gelesen, nicht gefahren.
- **Worker: Ende und Fristen passen**, bis auf F-2. Er wartet nach jedem Aufruf ohne Rest, ein Ausfall hält ihn nicht
  an.
- **Tests ohne Aussage: keinen gefunden.** Die Erwartungen stehen feldgenau im Fall; die Lücken nennt F-1.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-security` (`main`) | geprüft; F-2 |
| `blf/core/blf-security` (`test`) | geprüft, ohne Befund |
| `blf/testing/blf-testing` (`test`) | geprüft; F-1 |
| `blf/adapters/driven/blf-persistence-postgresql` (`test`, `integration`, DDL-Stände) | geprüft, ohne Befund |
| `referenzanwendung` (`test`) | geprüft, ohne Befund |
| `docs/user` | geprüft; F-3 |
| `docs/referenzanwendung`, `harness/sensors` | geprüft, ohne Befund |
| `stempel/` | nur gelesen; geändert allein in Commits „Stempel aus make test“ |

## Verdikt

**Blockiert:** nein. Kein HIGH, ein MEDIUM, zwei LOW. Der Code hält, was der Plan für diesen Teil zusagt; F-1 betrifft
allein fehlende Fälle.

F-1 gehört in diesen Slice, bevor er an die Verifikation geht, F-3 vor den Merge. Das Verdikt gilt für den Teilstand:
Verdrahtung, A5, A7, A9 und A16 brauchen danach ein eigenes Review.

**Übergabe:** Die Findings gehen an den Implementer. Der Report ersetzt keine Verifikation.
