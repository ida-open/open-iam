# CO-007: SecretProvider ohne alle Arten und ohne Anbindung in der Komposition

**Status:** Aufgelöst.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-03. **Aufgelöst:** 2026-12-03.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `blf-api` (`Secrets.kt`: `SecretValue`); Basiskomposition der Referenzanwendung (Bindung des Ziels
`keycloak` mit `SecretRef`).

**Folge-Slice:** [`slice-056`](../../planning/done/wave-002-ports/slice-056-secretprovider-in-der-komposition.md).

**Abgedeckte Befunde:**
[Review von `slice-041`](../../planning/done/wave-010-durchstich/archive.zip) F-6 (`SecretValue`)
und F-8 (`SecretProvider`); Closure von
[`slice-041`](../../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §7, Liste Nr. 5.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Im Einzelnen:

- `SecretValue` kennt allein `ClientCredentials`; `SPEC-095` f) verlangt `PASSWORD`, `BEARER_TOKEN`,
  `CLIENT_CREDENTIALS` und `KEY_AND_CERTIFICATE_CHAIN`. Der Weg braucht allein `CLIENT_CREDENTIALS`.
- Die Basiskomposition nimmt keinen `SecretProvider` an: Sie erhält einen fertigen Connector, der seinen Provider im
  Konstruktor trägt. Eine Referenz ohne angebundenen Port kann so nicht auftreten, und `PORT_NOT_CONFIGURED` (`SPEC-095`
  f) (2)) hat keinen Ort.

Woher der Provider der Referenzanwendung die Werte nimmt, entscheidet
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9: aus Dateien des Betriebs. Ihre Annahme samt dem
Format der Datei je Art in der Spezifikation ist Bedingung für den Start des Folge-Slice, nicht Teil dieser Ausnahme.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

`slice-056` liegt in `done/`, und es gilt: `SecretValue` führt die vier Arten nach `SPEC-095` f); die Basiskomposition
nimmt einen `SecretProvider` an, und eine Referenz ohne angebundenen Provider endet in der Initialisierung mit
`PORT_NOT_CONFIGURED`. Voraussetzung des Starts ist [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) auf
`Accepted`, mit Nr. 9 und dem Format der Datei je Art in der Spezifikation.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `blf-api` · `Secrets.kt` | Z. 7 `sealed interface SecretValue` | allein `ClientCredentials` | ja, KDoc Z. 15 |
| Referenzanwendung · `Basiskomposition.kt` | Z. 179 `fun keycloak`, Z. 195 `KEYCLOAK_SECRET` | Referenz ohne Provider in der Komposition | nein |

## Verifikation (nach Auflösung)

- [x] Fall je Art und Fall `PORT_NOT_CONFIGURED`, rot unter Mutation (Review und Verifikation von `slice-056`).
- [x] `slice-056` liegt in `done/`. <!-- d-check:ignore (Move folgt) -->
- [x] `make gates` grün.
- [x] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`). <!-- d-check:ignore (Move folgt) -->

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notiz von [`slice-041`](../../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §7, Liste Nr. 5; Spezifikation entschieden, Code folgt nicht |
| 2026-12-02 | Bedingung des Starts ist [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9 statt einer Ergänzung von [ADR-0062](../../adr/0062-zugangsdaten-ueber-secretprovider.md) | [Nachtrag des Reviews](../../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-18 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
| 2026-12-02 | Statusvermerk der Entscheidung entfällt: [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ist angenommen, das Format steht in der Spezifikation; die Bedingung des Starts ist erfüllt | — |
| 2026-12-03 | Aufgelöst, `slice-056` in `done/`: `SecretValue` führt die vier Arten, die Basiskomposition nimmt den `SecretProvider` an, eine Referenz ohne Provider oder ohne Pfad endet mit `PORT_NOT_CONFIGURED`; der Provider der Referenzanwendung liest aus Dateien des Betriebs ([ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 9) | [Review](../../../reviews/2026-12-03-slice-056.md), [Verifikation](../../../reviews/2026-12-03-slice-056-verifikation.md), Closure-Notiz von [`slice-056`](../../planning/done/wave-002-ports/slice-056-secretprovider-in-der-komposition.md) |
