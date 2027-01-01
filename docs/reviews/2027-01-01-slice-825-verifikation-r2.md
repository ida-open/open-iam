# Verifikation von slice-825, Nachschau am Stand 8c9ffe37b — 2027-01-01

**Review-Art:** Nachschau der Verifikation vor der Closure, letzte Runde.

**Gegenstand:** `285a8abbd..8c9ffe37b` auf dem Zweig `slice-825`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.

**Eingangs-Kontext:** Bericht der ersten Runde (V-1 bis V-3), Plan mit RF-10 a) bis d), `SPEC-125` g) (8),
`SPEC-301` Nr. 5 b), `SPEC-441` Nr. 2, `SPEC-446` Nr. 5, `SPEC-984` Nr. 1 a), Plan von slice-510.

## Verdikt

**Bestanden für den geprüften Umfang.** V-1 und V-3 sind behoben, kein Befund blockiert. Ein LOW-Befund am Plan (N-1).
Die Closure braucht noch die Läufe unter „Offen für die Closure“.

## Ergebnis der fünf Punkte

| Punkt | Ergebnis |
|---|---|
| 1. V-1 | behoben. Fälle für die Relations- und Objektbefehle des Prozesses und für das Beenden der Zuweisung, je mit `CONFLICT` und `UNAVAILABLE`, beim Vorbereiten und Ausführen, ohne Schreiben |
| 1. V-3 | behoben. `requireReplayBinding` gibt `TransactionFailed` in der Transaktion des Eintrags unverändert weiter; der Eintrag wird bei `CONFLICT` wiederholt |
| 2. RF-10 a) bis d) | erfüllt. Eigene Transaktion der Prüfung: bei `CONFLICT` höchstens `TRANSACTION_MAX_ATTEMPTS` Läufe, sonst einer; danach `PERSISTENCE_UNAVAILABLE` mit Ursache. Ein nicht lesbares Verzeichnis bleibt `PORT_NOT_CONFIGURED`. Das ist `SPEC-125` g) (8) |
| 3. Zeile in `lockDirectory` | gedeckt durch `SPEC-446` Nr. 5 („auch beim Nehmen der Verzeichnissperre“). Keine Nebenwirkung: Eingestuft wird allein die `SQLException`; eine fehlende oder verdeckte Tabelle bleibt `ManifestUnreadable`, und `ModuleOriginProof.publish` reicht weiter die `SQLException` heraus |
| 4. `inspect` | zulässig, keine Lücke. `SPEC-446` Nr. 5 verlangt für `inspect` nach technisch abgebrochener Transaktion ausdrücklich `ManifestUnreadable(cause)` und danach `IN_USE`. Die Ausnahme für `TransactionFailed` gilt für die Lesung des Verzeichnisses und seine Sperre |
| 5. Teilbeleg zu `SPEC-301` Nr. 5 b) | vertretbar. Der Löschlauf ist nicht gebaut, `deletionBinding()` hat im Hauptquellsatz keinen Aufrufer. RF-10 d) belegt, dass `TransactionFailed` keine Freigabe ergibt und als Ursache erhalten bleibt. Die DoD von slice-510 verlangt den ausbleibenden Lauf, `DELETION_PENDING`, das `WARN` mit Ursache und die Metrik |

## Selbst gefahren

In einem eigenen Klon von `8c9ffe37b`, jede Mutation im Hauptquelltext.

| Lauf | Ergebnis |
|---|---|
| fünf Unit-Klassen ohne Änderung | grün |
| `TransactionFailed` als `POLICY_UNAVAILABLE` in Relationsbefehlen, Objektbefehlen bzw. `AssignmentGate` (drei Mutationen; in der ersten Runde grün) | rot, je im zugehörigen Fall |
| `requireReplayBinding(tx)` meldet `TransactionFailed` wieder als nicht lesbares Verzeichnis | rot, drei Fälle |
| ein Lauf zu viel; Wiederholung jeder Art; Ursache fehlt (drei Mutationen) | rot |
| `ModulverzeichnisLesefehlerIntegrationTest` (1 Fall) und `ModuleWriteIntegrationTest` (15 Fälle) gegen PostgreSQL ohne Änderung | grün |
| Einstufung an der Prüfung der Tabellen in `lockDirectory` entfällt | rot, Stelle „Prüfung der Tabellen“ |
| `readComplete` meldet jede Ausnahme als `ManifestUnreadable` | rot, Stelle „Zählung der Einträge“ |

Nicht gefahren: `make gates`, `make stempel-check`, die volle Integrationseinheit und E2E.

## Befund

### N-1 — Satztabelle nennt den falschen Bestandsbeleg (LOW, Plan)

- **Quelle:** Plan §3, Satztabelle, Zeile zu `SPEC-446` Nr. 5 (fehlende oder nicht vorgesehene Tabelle)
- **Befund:** Genannt ist `InstallationModulesIntegrationTest`. Diese Klasse führt nur zwei Fälle zum
  Leerheitsnachweis. Den Satz belegt `ModuleWriteIntegrationTest` (fehlende Pflichtquelle, verdeckte
  Verzeichnistabellen).
- **Folge:** Der Beleg besteht und ist grün; zu ändern ist allein der Name. Eine weitere Nachschau braucht es nicht.

## Offen für die Closure

- Auf dem Stand für `main`: `make integration-test-blf-persistence-postgresql`, `make gates` und ein
  `make stempel-check`, das keine Integrations- oder Generator-Einheit nennt. Der Zweig hat nach `8c9ffe37b` weiter
  `main` übernommen; diesen Stand hat die Nachschau nicht geprüft.
- **E2E:** Der Diff gegen `main` enthält an `8c9ffe37b` keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Kommt bis zum
  Stand für `main` keiner hinzu, ist kein Lauf geschuldet.
- Name des Belegs nach N-1, Bestätigung von RF-9 c) durch den Planner, Closure-Notiz.
