# ADR-0126: Löschung teilnehmerpflichtiger Typen über den Modulteilnehmer

**Status:** Superseded durch [ADR-0127](0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md)

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md).

**Schärft:**
[`SPEC-440`](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 5 h) und Nr. 6 i),
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)
Nr. 1 c),
[`ARC-002`](../../../spec/architecture.md#arc-002).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Eine Identität wird über `ObjectCommandPort.delete` gelöscht (SPEC-125 b)). Ihr Typ trägt die Markierung
teilnehmerpflichtig (SPEC-253 Nr. 12 d)); SPEC-440 Nr. 6 i) sagt seit dieser Fassung, dass die Markierung keine Löschung
abweist und das Modul des Typs vor der Prüfung der eingehenden Referenzen (Schritt h) nach SPEC-440 Nr. 5) die Folgen
nach SPEC-125 h) und i) ausführt: Zuweisungen beenden, Zugriffe aus Anfragen entfernen, Konten und Freigaben entfernen,
über `IdentityRemovalParticipant` (SPEC-314 Nr. 1, SPEC-341 Nr. 10 d)).

Die Object-Komponente (`blf-engine`) kennt `open-iam-identity` nicht; sie erreicht es allein über die Verträge in
`blf-api`. `MutationParticipant` hat `lock` in Schritt d), vor Berechtigung und Version, und `apply` in Schritt l), nach
der Prüfung der Referenzen. Keine der beiden Stellen liegt zwischen g) und h). Der Hauptcode weist die Löschung eines
teilnehmerpflichtigen Typs deshalb mit `POLICY_UNAVAILABLE` ab; eine Identität ist heute nicht löschbar.

## Entscheidung

1. `MutationParticipant` erhält die Operation `removing(tx, tenantId, typeId, objectId, causes)`. Die Object-Komponente
   ruft sie beim Löschen eines Objekts eines teilnehmerpflichtigen Typs nach Schritt g) und vor Schritt h), in der
   Transaktion der Löschung, bei jedem gebundenen Teilnehmer. Bei einem anderen Typ ruft sie sie nicht.
2. `open-iam-identity` führt in `removing` die Folgen nach SPEC-125 h) und i) aus und ruft dabei
   `IdentityRemovalParticipant`. Eine `BlfException` aus `removing` bricht die Löschung ab (SPEC-341 Nr. 10 d)).
3. Die Prüfung der Referenzen in h) sieht den Stand nach `removing`. Eine Abweisung danach rollt alles zurück
   (SPEC-440 Nr. 5).
4. Dass ein Teilnehmer gebunden ist, sichert weiter die Initialisierung (SPEC-341 Nr. 1). Ohne Teilnehmer gibt es keine
   Löschung eines teilnehmerpflichtigen Typs, weil die Initialisierung dann scheitert.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — neue Operation `removing` an `MutationParticipant`** | ein bestehender Vertrag, keine neue Modulkante; die Reihenfolge g) → `removing` → h) steht an einer Stelle | ändert einen Vertrag in `blf-api`; jede Umsetzung des Vertrags bekommt eine Operation, die nur `open-iam-identity` mit Inhalt füllt |
| B — Löschung allein über einen Port des Moduls (`IdentityPort.delete`), `ObjectCommandPort.delete` weist ab | Modul führt den ganzen Ablauf | zweiter Weg für dieselbe Operation nach [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-125 und die Fälle der Löschung hängen am Objektport |
| C — die Folgen in `lock` (Schritt d)) ausführen | keine neue Operation | läuft vor Berechtigung und Version; ein abgewiesener Aufruf hätte vor der Prüfung geschrieben und gelesen |
| D — Abweisung mit `POLICY_UNAVAILABLE` beibehalten | kein Bau | eine Identität ist nie löschbar; SPEC-125 h) und i) liefen leer |

## Konsequenzen

- Positiv: Eine Identität ist über den Objektport löschbar, mit den Folgen nach SPEC-125 h) und i) in einer Transaktion.
- Negativ: Jede Umsetzung von `MutationParticipant` führt `removing`; die übrigen IAM-Module setzen sie leer um.
- Die Sicht behält die Kante `MutationParticipant` zwischen Object-Komponente und IAM-Modulen; eine neue Kante entsteht
  nicht.
- Folgepflicht nach Annahme: Signatur und Schritt in SPEC-440 Nr. 5 und Nr. 6, die Operation in SPEC-341 Nr. 1 c);
  danach der Bau. Bis zur Annahme bleibt der Hauptcode, wie er ist.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Port-Contract-Fall | Löschen eines teilnehmerpflichtigen Typs ruft `removing` nach der Version und vor der Prüfung der Referenzen; ein anderer Typ ruft es nicht; eine Ausnahme aus `removing` lässt den Stand unverändert | `make contract-test` |
| Durchstich | Löschen einer Identität mit beendeten Zuweisungen und bestätigtem Konto gelingt; mit einer aktiven Zuweisung `OBJECT_REFERENCED` | `make e2e-embedded` |
| Architekturprüfung | `blf-engine` hängt nicht von `open-iam-*` ab | `make architecture-check` |

## Re-Evaluierungs-Trigger

Ein weiterer Typ erhält die Markierung teilnehmerpflichtig (die Liste in SPEC-253 Nr. 12 d) nennt mehr als `identity`),
oder ein Change Request ändert das Löschen nach
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed | slice-558 |
| 2026-12-18 | Accepted | Annahme durch den Operator |
| 2026-12-19 | Abgelöst durch ADR-0127 (Entscheidung übernommen, Signaturen und Wirkung geändert) | [ADR-0127](0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) |
