# Verifikation von slice-776 am Stand 24a8f809b — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `ec2af1723..24a8f809b` auf dem Zweig `slice-776`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-776; [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md)
- `SPEC-401` Nr. 3 d), `SPEC-279` Nr. 1, `SPEC-486` Nr. 1 b) und Nr. 3, `SPEC-336` Nr. 1, `SPEC-357` Nr. 2,
  `SPEC-128`, `SEC-57`
- Protokolle des Implementers zu `make gates`, `make integration-test`, `make spec-abdeckung`, `make stempel-check` und
  den Mutationen

---

## Verdikt

Der Code erfüllt beide Liefer-Punkte. Kein Befund blockiert. V-1 (Anwenderdokumentation) ist vor der Closure zu
beheben, weil `SPEC-401` Nr. 3 d) die Angabe verlangt.

| DoD | Verdikt | Beleg |
|---|---|---|
| Kontext (G2 bis G4) | bestätigt | Code gelesen; eigene Mutationen M1, M2, M12 rot |
| Sperre (G1, G6) | bestätigt | Jede Umsetzung gelesen und mit eigener Suche abgeglichen; M3 bis M11 und M13 bis M17 rot |
| Jede Zelle aus §3 hat ihren Fall und wird rot; Satztabelle stimmt | bestätigt mit V-1 und V-2 | Zellen gegen Fälle und Mutationslisten gelesen; drei verlangte Mutationen ohne Beleg selbst gefahren, rot |
| `@spec` und Matrix | bestätigt | Tags an allen neuen Fällen; Protokoll 0 Befunde, Matrix im Diff |
| `make stempel-check` | bestätigt | Selbst gefahren: Exit 0, „Selbstprobe und Stempel gueltig“, 53 von 53 Testeinheiten übernommen, keine Integrations- oder Generator-Einheit genannt |
| `make gates` | bestätigt am Stand `24a8f809b` | Protokoll gelesen; alle 53 Testeinheiten aus gültigen Stempeln, 14 davon im Lauf unmittelbar davor mit `PASS` gefahren |
| Review | bestätigt | Report zu `fc4da7701` ohne blockierenden Befund |
| E2E-Targets, Closure-Notiz, Register, Risiko, Paarungen | offen | Closure; der Diff ändert Dateien unter `referenzanwendung/`, der Lauf ist fällig |

**Einstufung.** Beide Liefer-Punkte sind sicherheitskritisch. Fehlt die Sperre, ändert eine Activity Daten mit eigenem
Principal, und die auslösenden Personen fehlen in der Prüfung auf eigene Vorteile. Die Verifikation hat den Rot-Beleg
deshalb selbst erbracht. Logtext, Sensor-Beschreibungen und Matrix sind unkritisch.

**Abgrenzung.** Keine Zeile der DoD sagt zu, was unter „Ausdrücklich NICHT“ steht. Der Diff enthält weder den Aufruf
einer Activity noch `ProcessCommands` oder eine Regel zu `ARCH-NEG-19`.

## Eigene Mutationen

Wegwerfkopie von `24a8f809b`, je Lauf `ActivityPortsTest`, `DrivingPortInventoryTest`, `ActivityObjectPortTest`,
`ActivityDoublesTest` und `ActivityAllowlistTest`. Jedes Muster traf genau einmal. Ohne Änderung davor und danach
Exit 0.

| Lauf | Mutation | Ergebnis |
|---|---|---|
| M1 | Kind eines inneren Aufrufs sieht den äußeren nicht mehr | rot, `ActivityAllowlistTest` |
| M2 | Vererbung endet an einem virtuellen Thread | rot, 2 Fälle |
| M3 | Modulanlage über `BoundObjectCreator` ausgenommen | rot, 3 Fälle |
| M4 | Log der Abweisung nennt den Principal | rot |
| M5 | Abweisung mit Stufe `INFO` | rot, 3 Fälle |
| M6 | `record` prüft erst beim Bilden des Audit-Ereignisses, nach dem Zähler | rot, 3 Fälle |
| M7 | Zusammenfassung der Abweisungen in der Installation ausgenommen | rot, 3 Fälle |
| M8 | Betreiberübergabe nennt den Wert von `changedBy` | rot |
| M9 | `submit` prüft erst in der Transaktion | rot, 3 Fälle |
| M10 | `PROCESS_CLEANUP` ausgenommen | rot, 3 Fälle |
| M11 | Provisionierung mit allen Mandanten ausgenommen | rot, 3 Fälle |
| M12 | Innerer Aufruf beendet seine Marke nicht | rot, `ActivityAllowlistTest` |
| M13 | Abgewiesene Übergabe sperrt die Aktivierung | rot, 7 Fälle |
| M14 | `ReidentificationPort.read` als lesend eingeordnet | rot, `DrivingPortInventoryTest` |
| M15 | Neue Klasse in `open-iam-governance` setzt `AccessGrantPort` um | rot, `DrivingPortInventoryTest` |
| M16 | `resume` der Läufe prüft erst in der Transaktion | rot, 3 Fälle |
| M17 | Nachricht wird erst verarbeitet, dann abgewiesen | rot, 3 Fälle |
| M18 | Neue Umsetzung von `IamBackgroundWorkPort` als Lambda | grün, siehe V-3 |

Die beiden Listen des Implementers führen 119 und 63 Mutationen, alle mit genau einem Treffer und rotem Fall.

## Befunde

### V-1 — Anwenderdokumentation nennt eine der vier Grenzen nicht (LOW, vor der Closure)

- `pfad`: `docs/user/autorisierung-einrichten.md` · „**Grenze:** Arbeit, die eine Activity an bestehende Thread-Pools“
- **Quelle:** `SPEC-401` Nr. 3 d): Das Framework erkennt Arbeit nicht „in einem Thread, der den Kontext seines Erzeugers
  nicht übernimmt“, „und die Anwenderdokumentation nennt das“. Die Satztabelle des Plans verweist dafür auf sie.
- **Befund:** Der Text nennt Thread-Pools, andere Prozesse und REST, diesen Fall nicht. Der Satz davor sagt ohne
  Einschränkung, die Sperre gelte für Threads, die die Activity startet.
- **Szenario:** Eine Activity startet einen Thread mit `inheritInheritableThreadLocals(false)` und ruft daraus
  `ObjectCommandPort.update`. Aus dem Code gelesen, nicht gefahren: Der Aufruf ist nicht gesperrt.
  Nach der Dokumentation müsste er `ACCESS_DENIED` sein.
- **Verlangt:** die Grenze um diesen Fall ergänzen.

### V-2 — Drei Mutationen aus §3 ohne Beleg im Plan (INFO)

§3 verlangt auch „Kontext nur an direkten Kindern“ (A3), „bei `record` allein das Audit unterdrücken“ (G1d) und „nennt
den Wert“ (G1c). Die Tabelle der gesehenen Mutationen führt sie nicht. M2, M6 und M8 brechen diese Zusagen und sind rot.
Ein Nachtrag genügt, ein neuer Fall ist nicht nötig.

### V-3 — G6 sieht eine Umsetzung als Lambda nicht (INFO)

Vier Driving Ports lassen sich als Lambda umsetzen (`BackgroundWorkPort`, `IamBackgroundWorkPort`, `MessageIntakePort`,
`ProcessStepPort`). M18 bleibt deshalb grün. KDoc und `harness/sensors/test.md` nennen die Grenze; die heutigen Lambdas
der Hauptquellen reichen alle an gesperrte Klassen weiter. Der Ausgang des Risikos in §6 des Plans soll sie nennen, denn
§6 sagt ohne Einschränkung, G6 finde die Umsetzungen.

## Plan gegen Diff

- Jede Datei der Hauptquellen und Testquellen im Diff steht in §3 A oder B. `harness/sensors/test.md` steht allein in
  Teil A, `harness/sensors/process-proof-check.md` in keiner Tabelle; beide verlangt `AGENTS.md` §4. Ohne Auflage.
- `ProcessEntry` und `ObjectCallForm` verschieben bestehende Prüfungen; Reihenfolge, Muster und Codes sind gleich
  geblieben.
- Die Warnung der Betreiberübergabe vor der Bereitschaft steht als Nachtrag in §1 und folgt `SPEC-357` Nr. 2.
- Code ohne Zeile im Plan: keiner gefunden.

**Spezifikation gegen Code.** Die in `SPEC-279` Nr. 1 genannten Ports stimmen mit der Einordnung in `DrivingPorts`
überein, soweit die API-Module sie führen. Als lesend eingeordnet ist keine Operation, deren Vertrag eine Änderung
nennt. Alle Module mit Hauptquellen liegen auf dem Klassenpfad von `DrivingPortInventoryTest`.

## Läufe

**Selbst gefahren:** die Mutationen oben, zwei Läufe der fünf Testklassen ohne Änderung, `make stempel-check`,
`make docs-check-host`.

**Nur gelesen:** `make gates` an `24a8f809b`, `make integration-test` an `caf8ec420` (5 Einheiten `PASS`),
`make spec-abdeckung`. Zwischen `caf8ec420` und `24a8f809b` ändern sich allein drei Stempel und die Matrix; der
Integrationslauf trägt den Endstand. Die Protokolle nennen weder Commit noch Exit; der Commit folgt aus dem Skript des
Laufs und den Stempeln. E2E fuhr die Verifikation nicht.

## Offen für die Closure

- V-1, dazu die Nachträge aus V-2 und V-3
- jedes E2E-Target einmal auf dem Stand, der nach `main` geht, mit Exit und Commit in §7
- Ausgang des Risikos aus §6, Closure-Notiz mit Lerneintrag, Register, Paarungen der Welle
