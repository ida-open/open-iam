# Review-Report: SPEC-424 — Ereignis der Abweisung

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-424-objectref-r1.patch` (SHA-256 `ec11bfab…`) gegen `89b70d7e1`; Bau in slice-750 und slice-747
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Patch und Begründung des Verfassers samt Planwortlaut für slice-750 und slice-747.
- SPEC-123 a) bis f), SPEC-300 Nr. 2 e), SPEC-314 Nr. 4, SPEC-341 Nr. 1 c) und Nr. 3, SPEC-366 Nr. 1 a) und Nr. 3,
  SPEC-401 Nr. 3 e), SPEC-424 Nr. 1, 2 und 5, SPEC-440 Nr. 5, SPEC-442.
- Code: `Mutation.kt`, `ObjectMutationHooks.kt`, `ObjectTransactions.kt`, `ProcessCommandChecks.kt`,
  `IdentityMutationParticipant.kt`, `AssignmentGate.kt`, `RulePackageCatalog.kt`, `IssuerAuditContracts.kt`.

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Alle Aussagen folgen aus dem Lesen. Gefahren ist
allein d-check auf dem gepatchten Stand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | „leer ist `id` nie“ gilt ohne Einschränkung und widerspricht der Festlegung zu `ISSUER_TENANT_REJECTED`: Fehlt `tenantId`, ist `id` leer. `IRP-SC-01` prüft genau das. | SPEC-300 Nr. 2 e) | SPEC-123 c) | ja, `IssuerAuditContracts.kt` | Allgemeine Regel gegen bestehende Einzelregel |
| F-2 | MEDIUM | „Ein Wächter außerhalb des Frameworks setzt `event` nicht“ ist eine Zusage ohne Prüfform. `MutationGuard` ist ein öffentlicher Vertrag; setzt ein fremder Wächter `event`, ersetzt er das verlangte Ereignis des Commands durch jede Aktion und bringt eigene Texte in `objectRef` und `governance`. | SPEC-123 e) und f) | SPEC-366 Nr. 1 a) | ja, Fall unten | Zusage ohne Prüfform |
| F-3 | LOW | Die Regel trifft auch `RULE_PACKAGE_CHANGE` ohne `packageId`; der Code bildet dort eine leere `id`. Der Planwortlaut nennt nur Objekt und Relation. | SPEC-123 c) | slice-747, Eingang | ja, `RulePackageCatalog.event` | Betroffene Stelle fehlt im Plan |

### F-1: Wortlaut

In SPEC-123 c) den letzten Halbsatz „; leer ist `id` nie.“ ersetzen durch:

> . Leer ist `id` allein bei `ISSUER_TENANT_REJECTED` nach SPEC-300 Nr. 2 e). Schon gespeicherte Ereignisse bleiben
> unverändert und gültig.

Der zweite Satz hält fest, dass niemand die Regel beim Lesen der Kette durchsetzt: Ereignisse mit leerer `id` stehen
schon in Ketten der Entwicklung.

### F-2: Wortlaut

In SPEC-366 Nr. 1 a) den Satz „Ein Wächter außerhalb des Frameworks setzt `event` nicht.“ ersetzen durch:

> Zulässig ist allein `ACCESS_GRANT_CHANGE` mit `objectRef` vom `kind` `OBJECT`, `typeId` `identity` und einer UUID als
> `id`, ohne `version`, und mit `governance`, das allein die Felder nach SPEC-424 Nr. 2 trägt. Bei jedem anderen `event`
> erfasst die Objektkomponente das Ereignis der Aktion des Commands; Code und Abweisung bleiben. Ein Wächter außerhalb
> des Frameworks setzt `event` nicht.

In GOV-E2E-031 oder als Einheitsfall in slice-750 (Zelle S11):

> ein Wächter nennt in `event` eine andere Aktion, einen Text als `id` bzw. `before` in `governance`: Ereignis der
> Aktion des Commands, kein Text des Wächters im Ereignis, rot unter „`event` ungeprüft übernommen“

Grenze: Ein fremder Wächter, der genau die zulässige Form liefert, bleibt unerkannt. Er bringt damit nur Kennungen ein.

### F-3: Wortlaut für slice-747

> - Abweisung eines Regelpakets ohne `packageId`: `objectRef.id` ist `-` statt leer (`SPEC-123` c);
>   `RulePackageCatalog`).

## Antworten auf die Fragen

- **Bedarf:** vorhanden. SPEC-424 Nr. 2 verlangt `ACCESS_GRANT_CHANGE` mit der Identität. `check` liefert nur einen
  Code, und die Objektkomponente bildet daraus das Ereignis des Commands. `MutationParticipant.rejected` läuft allein
  nach `MANAGED_TYPE_WRITE_REJECTED`. Das Feld `event` ist der kleinste Weg.
- **Unterdrücken und ungeprüfte Werte:** ja, durch einen fremden Wächter, siehe F-2. Der Wächter des Frameworks nennt
  allein Kennungen.
- **Genau ein Ereignis:** richtig. Die erste Abweisung bricht ab, weitere Wächter laufen nicht. Bei mehreren Beziehungen
  nennt die Schranke die erste.
- **`stands`:** verträglich. Eine Abweisung endet vor der zweiten Lesung; ein `CONFLICT` erfasst kein Ereignis.
- **SPEC-341 Nr. 1 c):** verträglich. `rejected` wirkt allein bei `MANAGED_TYPE_WRITE_REJECTED`; die Schranke liefert
  diesen Code nicht.
- **SPEC-401 Nr. 3 e):** verträglich. Handelnder, Paket, `decisionId` und `correlationId` der Instanz bleiben.
- **SPEC-440 und SPEC-442:** verträglich. Das Ereignis entsteht wie bisher nach dem Rollback in eigener Transaktion.
- **Leere `id` im heutigen Code:** Die Regel bricht keine Kette, weil der Hash gespeicherter Ereignisse bleibt. Einen
  Test, der bei der abgewiesenen Anlage eine leere `id` erwartet, habe ich bei der Suche nicht gefunden. `IRP-SC-01`
  bräche nach dem bisherigen Wortlaut (F-1).
- **ADR:** keine nötig. Aktion und Bezug stehen schon fest; der Patch ergänzt den Übergabeweg.

## Negativbefunde

- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- SPEC-314 Nr. 4 a), SPEC-366 Nr. 3 c), SPEC-408 und SPEC-412 Nr. 7 gehen als Einzelregeln vor; kein Widerspruch.
- `typeId` `identity` und das Fehlen der `version` stimmen mit der Zuweisungsschranke (`AssignmentGate.rejected`)
  überein.
- Der Patch lässt sich anwenden; d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Allgemeine Regel gegen bestehende Einzelregel; Zusage ohne Prüfform; betroffene Stelle fehlt im
Plan.

## Verdikt

**Nicht frei** wegen F-1 und F-2. Mit beiden Wortlauten eingesetzt ist der Patch frei, ohne weitere Nachschau. F-3
blockiert nicht.

## Übergabe

F-1 und F-2 an den Verfasser der Spec-Änderung, F-3 an den Planner für slice-747.

## Nachtrag: Nachschau zu r2

**Gegenstand:** `s-424-objectref-r2.patch` (SHA-256 `b0472332…`) gegen `5d726d247`; geprüft ist allein der Unterschied
zu r1 und die Ergänzung zu F-2.

- **F-1 behoben:** Der Wortlaut steht in SPEC-123 c).
- **F-2 behoben:** Der Wortlaut steht in SPEC-366 Nr. 1 a), die Einheitsfälle stehen in `GOV-E2E-031`.
- **Ergänzung (`transition` mit `CREATE`, jede Kennung als UUID): richtig.** Ein zulässiges Ereignis der
  Zugriffsschranke scheitert daran nicht:
  - `identityId` und `targetId` sind die Enden der abgewiesenen Beziehung, also Objekte. Objektkennungen sind UUIDs
    (SPEC-300 Nr. 4 c), SPEC-001), auch die einer in derselben Änderung angelegten Identität. `RelationRef` führt beide
    als `UUID`.
  - Die textförmige `targetId` einer Zielkonfiguration (etwa in `targetSetting`) ist eine andere Angabe. Die Schranke
    prüft keine Zielkonfiguration und nennt sie nie.
  - `offerId` ist die Kennung des Objekts `access_offer` und als `UUID` deklariert.
  - Ohne wirksames Angebot fehlt `offerId`. „Jede Kennung als UUID“ gilt für die Kennungen, die stehen; SPEC-424 Nr. 2
    lässt das Feld in diesem Fall ausdrücklich weg.

**Verdikt zu r2: frei.** d-check auf dem gepatchten Stand: 0 Befunde. Nicht gefahren sind `make gates`, Tests und
Mutationen.
