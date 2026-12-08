# CO-006: Keycloak-Ziel ohne Trust-Manager des Frameworks, Entzug allein und konfigurierbares Schreibbudget

**Status:** Aufgelöst.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02. **Aufgelöst:** 2026-12-02.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `open-iam-connector-keycloak` (`KeycloakTarget.kt`: Konstruktor), `open-iam-provisioning`
(`OrderProcessor.kt`: Zielvorgabe nach Abweisung; `OrderStateMachine.kt`: `ProvisioningLimits`) und die Durchstich-Tests
der Referenzanwendung, die einen eigenen `SSLContext` bauen.

**Folge-Slice:**
[`slice-054`](../../planning/done/wave-002-ports/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md).

**Abgedeckte Befunde:** [Nachschau von `slice-041`](../../planning/done/wave-010-durchstich/archive.zip) N-2 und N-3;
[Review von `slice-041`](../../planning/done/wave-010-durchstich/archive.zip) F-10.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Im Einzelnen:

- N-2: Die Naht nimmt einen beliebigen `SSLContext` der Komposition (Voreinstellung `SSLContext.getDefault()`), gegen
  `SPEC-267` Nr. 7 a), Nr. 11 b) und e). Repo, Komposition und Tests übergeben keinen Kontext, der die Prüfung von Kette
  oder Servername abschaltet (Closure von `slice-041`, Risiko 2).
- N-3 bricht [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p): Nach einer Abweisung behält die
  Zielvorgabe `state`, `attributes` und `container`, und ein Aktivieren wird mitgesendet, gegen `SPEC-137` Nr. 8, Nr. 11
  a) und e). Zudem zählt die Bedingung allein den Rollenentzug: Ein verlangtes Deaktivieren ohne ihn endet ohne Aufruf,
  und das Konto bleibt aktiv. Auf dem Weg weist allein die Positivliste ab.
- F-10: Das Schreibbudget (`SPEC-119` Nr. 3, `SPEC-450` Nr. 6 g)) und die Zeitgrenzen des Connectors sind zwei feste
  Kopien von `SPEC-162` und `SPEC-163`, gegen `SPEC-127` Nr. 1. Sie tragen heute dieselben Werte; der Test setzt die
  Zeitgrenze kürzer, also innerhalb des Budgets.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Drei Teile mit je eigenem Trigger, Träger `slice-054`. Ein Teil ist aufgelöst, wenn sein Trigger eingetreten und im
Review belegt ist; die Geschichte vermerkt es. Nach `done/` geht der Carveout, wenn alle drei aufgelöst sind.

1. **Entzug allein** (N-3): Nach einer Abweisung ruft `OrderProcessor` `apply` allein mit den Entzügen, ein verlangtes
   Deaktivieren eingeschlossen.
2. **Trust-Manager** (N-2): `KeycloakTarget` nimmt keinen `SSLContext` mehr. Geht der Punkt nach der Rückführung von
   `slice-054` in einen eigenen Slice, trägt ihn dieser.
3. **Schreibbudget** (F-10): `ProvisioningLimits` und `KeycloakTarget` führen keine feste Kopie von `SPEC-162` und
   `SPEC-163`.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `open-iam-provisioning` · `OrderProcessor.kt` | Z. 139 Bedingung `DifferenceKind.REVOKE`, Z. 140 `current.desired.copy(...)` | `state`, `attributes`, `container` bleiben; Deaktivieren nicht als Entzug (N-3, Teil 1) | nein |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | Z. 52 `sslContext: SSLContext = SSLContext.getDefault()` | Trust-Manager der Komposition (N-2, Teil 2) | nein; Z. 40 bis 42 beschreiben den übergebenen Kontext als Prüfweg |
| Referenzanwendung · `GanzerWegTest.kt` Z. 66, `KeycloakDurchstichTest.kt` Z. 72 | `private val tls: SSLContext` | eigener Kontext statt Vertrauensanker (N-2, Teil 2) | nein |
| `open-iam-provisioning` · `OrderStateMachine.kt` | Z. 14 `WRITE_BUDGET` | fest `5 + 30` s (F-10, Teil 3) | nein |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | Z. 53 `connectTimeout`, Z. 54 `requestTimeout` | feste Voreinstellungen 5 s und 30 s (F-10, Teil 3) | nein |

## Verifikation (nach Auflösung)

- [x] Je Zusage ein Fall, rot unter Mutation (Review von `slice-054`; Verifikation: Mutationen A1 bis A7, B1 bis B5, C1
      bis C5, D1 bis D12 je rot).
- [x] `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün (Verifikation auf `cecc254`, Exit 0, 47 s und
      36 s).
- [x] `slice-054` liegt in `done/`.
- [x] `make gates` grün.
- [x] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`). <!-- d-check:ignore (Move folgt) -->

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notiz von [`slice-041`](../../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §7, Liste Nr. 6, 7 und 9 |
| 2026-12-02 | Trigger je Teil; Entzug allein zuerst und unabhängig vom Trust-Manager | [Nachtrag des Reviews](../../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-19 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
| 2026-12-02 | Alle drei Teile aufgelöst, `slice-054` in `done/`: (1) Entzug allein, auch ein Deaktivieren ohne Rollenentzug, `Revocations`; (2) `KeycloakTarget` nimmt Vertrauensanker und keinen `SSLContext`, Konstruktor `KeycloakTarget(secrets, trustAnchors, timeouts)`, der `SSLContext` der Durchstich-Tests ist die Kontrolle, nicht der Connector; (3) `WRITE_BUDGET` entfällt, die Zeitgrenzen stehen einmal in `TargetTimeouts`. Rest: Rückrufprüfung als R-34 in [CO-008](../CO-008-gebaute-abweichungen-des-durchstichs.md) mit [`slice-083`](../../planning/done/wave-002-ports/slice-083-rueckrufpruefung-des-keycloak-ziels.md) | [Verifikation](../../../reviews/2026-12-02-slice-054-verifikation.md), Closure-Notiz von [`slice-054`](../../planning/done/wave-002-ports/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) |
