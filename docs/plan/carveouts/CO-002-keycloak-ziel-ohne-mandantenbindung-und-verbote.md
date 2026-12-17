# CO-002: Keycloak-Ziel ohne Mandantenbindung, Verbote und Pflichteinrichtung

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-17.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation.
Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** Zugangsdaten des Keycloak-Ziels: die Referenz hinter der Bindung (`SecretProvider`) und die
Voreinstellung der Basiskomposition. Mandantenbindung, Verbote und Weiterleitung sind mit `slice-048` aufgelöst, die
Testinstanz mit `slice-058`.

**Folge-Slice:** [`slice-250`](../planning/open/slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md) für
die
Gegenstellenbindung. Die Belegung je Mandant trägt
[`slice-249`](../planning/done/wave-003-persistenz/slice-249-belegung-von-zugangsdaten-und-orten-je-mandant.md) .
Weitere Teilbelege sind
[`slice-048`](../planning/done/wave-002-ports/slice-048-mandantenbindung-und-verbote-am-keycloak-ziel.md) und
[`slice-058`](../planning/done/wave-002-ports/slice-058-keycloak-testinstanz-mit-pflichteinrichtung.md).

**Abgedeckte Befunde:** [Verifikation von `slice-041`](../planning/done/wave-010-durchstich/archive.zip) V-2, V-3,
V-5
und V-8 (mit Review F-7, Plan §3 Nr. 6).

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release
(`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Die Wirkung bis zur Auflösung
ist
begrenzt:

- V-3 bricht [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i). Aufgelöst mit `slice-048` ist,
  dass
  eine Bindung allein im Mandanten gilt, für den sie übergeben ist (`TargetRef.tenantId` und `access` aus der
  Bindung).
  `slice-249` belegt die exklusive Belegung von Zugangsdaten und Orten in der Betreiberübernahme
  sowie die Wirksamkeit der übernommenen Keycloak-Referenz. Offen bleibt die Bindung der Verwendung an
  die Gegenstelle. `slice-250` trägt diesen Nachweis im Zielpfad, einschließlich Tokenabruf.
- V-2 (aufgelöst mit `slice-048`): `service-account-` wird in `apply` vor jedem Aufruf mit `MAPPING_VIOLATION`
  abgewiesen ([LH-FA-25](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f)).
- V-5 (aufgelöst mit `slice-048`): Eine Weiterleitung endet vor dem Folgen mit `SCOPE_VIOLATION` oder
  `TRANSPORT_NOT_SECURED`; ein Ort am selben Server bleibt `OPERATION_REJECTED` (`wave-006-adapter`).
- Die Keycloak-Testinstanz verwendet die Rollen nach `SPEC-095` b) ohne `manage-users` und `view-clients`.
  `slice-058` belegt die Einrichtung mit beiden Keycloak-Durchstichen. Der Release-Nachweis nach
  [LH-QA-24](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) bleibt bei
  der dafür vorgesehenen Teststrecke.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Drei Bedingungen. Der zweite Teil von Nr. 3 ist offen.

1. `slice-048` liegt in `done/` , mit je einem Fall zu V-2, V-3 (Mandantenbindung) und V-5, der unter Mutation rot
   wird.
2. `referenzanwendung/keycloak/realm-openiam-ziel.json` gibt dem Service-Account aus `realm-management` allein die
   Rollen nach `SPEC-095` b), ohne `manage-users` und ohne `view-clients`, und `make keycloak-e2e-embedded`
   läuft damit grün; Träger ist `slice-058`.
3. `slice-249` weist dieselbe `SecretRef`, `workloadIdentity` oder `location` in zwei Mandanten einschließlich
   der Voreinstellung der Basiskomposition ab (`SPEC-357` Nr. 2 a)).
   `slice-250` weist die Gegenstellenbindung nach und hält die Zugangsdaten auch beim Tokenabruf von einer
   fremden Gegenstelle fern ([LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i)).

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Die fünf Zeilen des Stands `d14d7a0` (Bindung ohne Mandant, `service-account-`, Weiterleitung) entfallen mit
`slice-048`; die Zeilen nach dem Stand der Closure von `slice-048` (`0988f9a`). „Grenze im Code“ sagt, ob eine
KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `blf-api` · `Secrets.kt` | `SecretProvider.resolve(ref: SecretRef)` | bekommt allein die Referenz, ohne Mandant und Gegenstelle; die Gegenstellenbindung trägt der separate Zielpfad (V-3) | nein |

## Verifikation (nach Auflösung)

- [x] Fälle zu V-2, V-3 (Mandantenbindung) und V-5 liegen vor und werden unter Mutation rot (Verifikation von
      `slice-048`).
- [x] Die Testinstanz trägt kein `manage-users` und kein `view-clients`; `make durchstich-keycloak` und
      `make durchstich-ganzer-weg` grün.
- [x] `slice-048` und `slice-058` liegen in `done/`.
- [x] Die Belegung je Mandant aus Trigger 3 ist mit `slice-249` nachgewiesen.
- [ ] Der Gegenstellen-Nachweis zu V-3 aus Trigger 3 liegt vor (`slice-250`).
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notiz von [`slice-041`](../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §7 |
| 2026-12-02 | Träger für `manage-users` ist `slice-058` statt `slice-006` | [Review der Carveouts](../../reviews/2026-12-02-carveouts-wave-010.md) F-4 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
| 2026-12-02 | Zeile für `view-clients` in der Testinstanz, eingeführt mit `slice-065` | [Review von `slice-065`](../planning/done/wave-002-ports/archive.zip) F-4 |
| 2026-12-02 | Durch `slice-058` aufgelöst für `manage-users` und `view-clients` der Testinstanz (Trigger 2); der Carveout bleibt `Aktiv` wegen `slice-048`; die zwei Zeilen der Realm-Datei entfallen aus der Geltungs-Konfiguration | [Verifikation von `slice-058`](../planning/done/wave-002-ports/archive.zip) |
| 2026-12-02 | Durch `slice-048` aufgelöst für Mandantenbindung (V-3), `service-account-` (V-2) und Grund-Code der Weiterleitung (V-5), je rot unter Mutation; die Zeilen der Geltungs-Konfiguration entfallen. Der Rest von V-3 (Belegung der Zugangsdaten je Mandant, Gegenstelle) bleibt als Zeile mit Trägern in der Roadmap (`wave-003-persistenz`, `wave-005-iam`), kein Slice; der Carveout bleibt `Aktiv` | [Verifikation von `slice-048`](../planning/done/wave-002-ports/archive.zip) V-3, V-4, [Review](../planning/done/wave-002-ports/archive.zip) F-1, F-11 |
| 2026-12-08 | Weiter aktiv. `slice-249` belegt Zugangsdaten und Orte je Mandant, `slice-250` die Gegenstelle. | [Audit der Port-Welle](../planning/done/wave-002-ports-results.md#carveout-audit) |
| 2026-12-08 | Trigger 3 ist für die Belegung je Mandant belegt. Der Gegenstellenpfad bleibt offen. | [Verifikation von slice-249](../../reviews/2026-12-08-slice-249-verifikation.md) |
| 2026-12-09 | Weiter aktiv. Der Teilnachweis aus Slice 249 gilt für die Belegung. Slice 250 trägt die Gegenstellenbindung einschließlich Tokenabruf. | [Audit der Persistenzwelle](../planning/done/wave-003-persistenz-results.md#carveout-audit) |
| 2026-12-13 | Weiter aktiv. Die Teststufen-Welle stellt die Fälle des Keycloak-Connectors auf eine Integrationseinheit um und ändert am Code allein ein KDoc; `slice-250` liegt in `open/`, Trigger 3 ist für die Gegenstelle nicht eingetreten. | [Audit der Teststufen-Welle](../planning/done/wave-012-teststufen-results.md#trigger-audit) |
| 2026-12-16 | Weiter aktiv. Slice 249 belegt Zugangsdaten und Orte je Mandant. Slice 250 trägt die offene Gegenstellenbindung einschließlich Tokenabruf. | [Audit in Slice 484 §7](../planning/done/wave-011-testabdeckung/slice-484-carveouts-der-welle-011-pruefen.md) |
| 2026-12-17 | Weiter aktiv. Die Restabdeckungs-Welle ändert Code allein in `blf-persistence-postgresql`, nicht im Keycloak-Connector; `slice-250` liegt in `open/`, Trigger 3 ist für die Gegenstelle nicht eingetreten. | [Audit in Slice 526 §7](../planning/done/wave-015-restabdeckung/slice-526-carveouts-der-welle-015-pruefen.md) |
