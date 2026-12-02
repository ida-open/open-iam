# CO-002: Keycloak-Ziel ohne Mandantenbindung, Verbote und Pflichteinrichtung

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** Keycloak-Ziel des Durchstichs: Bindung des Ziels in `open-iam-provisioning`,
`open-iam-connector-keycloak`, Basiskomposition und Keycloak-Testinstanz der Referenzanwendung.

**Folge-Slice:** [`slice-048`](../planning/open/slice-048-mandantenbindung-und-verbote-am-keycloak-ziel.md); für
`manage-users` [`slice-058`](../planning/in-progress/slice-058-keycloak-testinstanz-mit-pflichteinrichtung.md).

**Abgedeckte Befunde:** [Verifikation von `slice-041`](../planning/done/wave-010-durchstich/archive.zip) V-2, V-3, V-5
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
  `slice-058` um. Dazu führt die Testinstanz `view-clients`, das `SPEC-212` ausschließt: ohne es findet die Suche nach
  `clientId` keinen Client, ohne Berechtigung am Client. Der Release-Nachweis nach
  [LH-QA-24](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) verlangt sie.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Beides ist eingetreten:

1. `slice-048` liegt in `done/`, mit je einem Fall zu V-2, V-3 und V-5, der unter Mutation rot wird.
2. `referenzanwendung/keycloak/realm-openiam-ziel.json` gibt dem Service-Account aus `realm-management` allein die
   Rollen nach `SPEC-095` b), ohne `manage-users` und ohne `view-clients`, und `make durchstich-keycloak` und
   `make durchstich-ganzer-weg` laufen damit grün; Träger ist `slice-058`.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `open-iam-provisioning` · `DesiredStateRecorder.kt` | Z. 25 `ProvisioningTargetBinding`, Z. 63 `for (binding in bindings)` | Bindung ohne Mandant (V-3) | nein |
| `open-iam-provisioning` · `OrderProcessor.kt` | Z. 114 `bindings[current.targetId]` | Bindung ohne Mandant (V-3) | nein |
| Referenzanwendung · `Basiskomposition.kt` | Z. 179 `fun keycloak`, Z. 195 `KEYCLOAK_SECRET` | eine Bindung und dieselbe `SecretRef` für alle Mandanten (V-3) | nein |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | Z. 151 `create` | `service-account-` wird nicht abgewiesen (V-2) | teilweise: Z. 47 nennt Konten von Programmen als nicht geführt, nicht das Verbot |
| `open-iam-connector-keycloak` · `KeycloakTarget.kt` | Z. 60 `followRedirects(HttpClient.Redirect.NEVER)`, Z. 244 `else -> permanent("OPERATION_REJECTED")` | Weiterleitung endet mit `OPERATION_REJECTED` (V-5) | nein |
| `referenzanwendung/keycloak/realm-openiam-ziel.json` | Z. 39 `"manage-users"` | Rolle außerhalb der Pflichteinrichtung (V-8) | nein; JSON trägt keinen Kommentar |
| `referenzanwendung/keycloak/realm-openiam-ziel.json` | `"view-clients"` | Rolle, die `SPEC-212` ausschließt; Client-Rollen werden damit gefunden | nein; JSON trägt keinen Kommentar |

## Verifikation (nach Auflösung)

- [ ] Fälle zu V-2, V-3 und V-5 liegen vor und werden unter Mutation rot (Review von `slice-048`).
- [ ] Die Testinstanz trägt kein `manage-users` und kein `view-clients`; `make durchstich-keycloak` und
      `make durchstich-ganzer-weg` grün.
- [ ] `slice-048` und `slice-058` liegen in `done/`.
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notiz von [`slice-041`](../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §7 |
| 2026-12-02 | Träger für `manage-users` ist `slice-058` statt `slice-006` | [Review der Carveouts](../../reviews/2026-12-02-carveouts-wave-010.md) F-4 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
| 2026-12-02 | Zeile für `view-clients` in der Testinstanz, eingeführt mit `slice-065` | [Review von `slice-065`](../../reviews/2026-12-02-slice-065.md) F-4 |
