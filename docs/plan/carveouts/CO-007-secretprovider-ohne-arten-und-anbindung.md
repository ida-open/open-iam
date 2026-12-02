# CO-007: SecretProvider ohne alle Arten und ohne Anbindung in der Komposition

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `blf-api` (`Secrets.kt`: `SecretValue`); Basiskomposition der Referenzanwendung (Bindung des Ziels
`keycloak` mit `SecretRef`).

**Folge-Slice:** [`slice-056`](../planning/open/slice-056-secretprovider-in-der-komposition.md).

**Abgedeckte Befunde:** [Review von `slice-041`](../../reviews/2026-12-01-slice-041.md) F-6 (`SecretValue`) und F-8
(`SecretProvider`); Closure von [`slice-041`](../planning/done/slice-041-rolle-in-keycloak.md) §7, Liste Nr. 5.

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

Woher der Provider im Betrieb kommt, entscheidet eine Ergänzung von
[ADR-0062](../adr/0062-zugangsdaten-ueber-secretprovider.md) (Proposed). Sie ist Bedingung für den Start des
Folge-Slice, nicht Teil dieser Ausnahme: Wie die Komposition den Provider annimmt, hängt an ihr.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

`slice-056` liegt in `done/`, und es gilt: `SecretValue` führt die vier Arten nach `SPEC-095` f); die Basiskomposition
nimmt einen `SecretProvider` an, und eine Referenz ohne angebundenen Provider endet in der Initialisierung mit
`PORT_NOT_CONFIGURED`. Voraussetzung des Starts ist [ADR-0062](../adr/0062-zugangsdaten-ueber-secretprovider.md) samt
der Ergänzung zur Quelle auf `Accepted`.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme; die Stellen tragen keinen Verweis auf diesen Carveout.

| Datei | Zeile/Section | Wert |
|---|---|---|
| `blf-api` · `Secrets.kt` | `sealed interface SecretValue` | allein `ClientCredentials` |
| Referenzanwendung · `Basiskomposition.kt` | `fun keycloak`, `KEYCLOAK_SECRET` | Referenz ohne Provider in der Komposition |

## Verifikation (nach Auflösung)

- [ ] Fall je Art und Fall `PORT_NOT_CONFIGURED`, rot unter Mutation (Review von `slice-056`).
- [ ] `slice-056` liegt in `done/`.
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notiz von [`slice-041`](../planning/done/slice-041-rolle-in-keycloak.md) §7, Liste Nr. 5; Spezifikation entschieden, Code folgt nicht |
