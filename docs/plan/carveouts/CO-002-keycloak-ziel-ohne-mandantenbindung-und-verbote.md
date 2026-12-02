# CO-002: Keycloak-Ziel ohne Mandantenbindung, Verbote und Pflichteinrichtung

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** Keycloak-Ziel des Durchstichs: Bindung des Ziels in `open-iam-provisioning`,
`open-iam-connector-keycloak`, Basiskomposition und Keycloak-Testinstanz der Referenzanwendung.

**Folge-Slice:** [`slice-048`](../planning/open/slice-048-mandantenbindung-und-verbote-am-keycloak-ziel.md); für
`manage-users` [`slice-058`](../planning/open/slice-058-keycloak-testinstanz-mit-pflichteinrichtung.md).

**Abgedeckte Befunde:** [Verifikation von `slice-041`](../../reviews/2026-12-01-slice-041-verifikation.md) V-2, V-3, V-5
und V-8 (mit Review F-7, Plan §3 Nr. 6).

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Die Wirkung bis zur Auflösung ist
begrenzt:

- V-3 bricht [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i): Eine Bindung gilt in jedem Mandanten,
  mit derselben Geheimnis-Referenz. Jeder Mandant der Referenzanwendung erreicht damit denselben Realm der Testinstanz.
- V-2 bricht [LH-FA-25](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f): Ein Abgleichswert
  mit `service-account-` legt einen Benutzer an. Der Abgleichswert der Referenzanwendung ist `email`.
- V-5: Eine Weiterleitung endet mit `OPERATION_REJECTED` statt mit dem Grund-Code nach `SPEC-141` Nr. 5. Der Connector
  folgt nie; Zugangsdaten verlassen den Zielserver nicht.
- `manage-users` statt der Rollen nach `SPEC-095` b): Die Positivliste hält allein das System vor dem Aufruf, das Ziel
  begrenzt die technische Identität nicht. Die Pflichteinrichtung ist an Keycloak nicht erprobt; die Testinstanz stellt
  `slice-058` um. Der Release-Nachweis nach
  [LH-QA-24](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) verlangt sie.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Beides ist eingetreten:

1. `slice-048` liegt in `done/`, mit je einem Fall zu V-2, V-3 und V-5, der unter Mutation rot wird.
2. `referenzanwendung/keycloak/realm-openiam-ziel.json` gibt dem Service-Account aus `realm-management` allein die
   Rollen nach `SPEC-095` b), ohne `manage-users`, und `make durchstich-keycloak` und `make durchstich-ganzer-weg`
   laufen damit grün; Träger ist `slice-058`.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme; die Stellen tragen keinen Verweis auf diesen Carveout.

| Datei | Zeile/Section | Wert |
|---|---|---|
| `open-iam-provisioning` · `DesiredStateRecorder.kt` | `ProvisioningTargetBinding`, `for (binding in bindings)` | Bindung ohne Mandant (V-3) |
| `open-iam-provisioning` · `OrderProcessor.kt` | `bindings[current.targetId]` | Bindung ohne Mandant (V-3) |
| Referenzanwendung · `Basiskomposition.kt` | `KEYCLOAK_SECRET` | dieselbe `SecretRef` in jedem Mandanten (V-3) |
| Referenzanwendung · `Basiskomposition.kt` | `fun keycloak` | eine Bindung für alle Mandanten (V-3) |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | `create` | `service-account-` wird nicht abgewiesen (V-2) |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | `followRedirects(HttpClient.Redirect.NEVER)`, Abbildung der Statuscodes | Weiterleitung endet mit `OPERATION_REJECTED` (V-5) |
| `referenzanwendung/keycloak/realm-openiam-ziel.json` | Rollen des Service-Accounts | `manage-users` (V-8) |

## Verifikation (nach Auflösung)

- [ ] Fälle zu V-2, V-3 und V-5 liegen vor und werden unter Mutation rot (Review von `slice-048`).
- [ ] Die Testinstanz trägt kein `manage-users`; `make durchstich-keycloak` und `make durchstich-ganzer-weg` grün.
- [ ] `slice-048` und `slice-058` liegen in `done/`.
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notiz von [`slice-041`](../planning/done/slice-041-rolle-in-keycloak.md) §7 |
| 2026-12-02 | Träger für `manage-users` ist `slice-058` statt `slice-006` | [Review der Carveouts](../../reviews/2026-12-02-carveouts-wave-010.md) F-4 |
