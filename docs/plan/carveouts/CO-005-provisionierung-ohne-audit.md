# CO-005: Provisionierung ohne Audit, Nachweis über die Positivliste hinaus

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-02.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichung fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** `open-iam-provisioning` (`OrderProcessor.kt`, `OrderStateMachine.kt`: die Ausgänge eines Auftrags);
`GanzerWegTest` der Referenzanwendung.

**Folge-Slice:** [`slice-051`](../planning/in-progress/slice-051-provisionierung-schreibt-ihr-audit.md).

**Abgedeckte Befunde:** [Verifikation von `slice-044`](../planning/done/wave-010-durchstich/archive.zip) V-7
(`slice-041` Plan §3 Nr. 9); [Verifikation von `slice-041`](../planning/done/wave-010-durchstich/archive.zip) V-1.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Im Einzelnen:

- V-7 bricht [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) c): Kein Ausgang eines Auftrags schreibt
  ein Audit-Ereignis, und die Messmethode von
  [LH-QA-24](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) verlangt Audit-Assertions.
  Der Ausgang steht im Datensatz des Auftrags (Zustand, `lastReasonCode`, `verification`), nicht in der
  manipulationsgeschützten Kette ([ADR-0023](../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)).
- V-1: `verification.assignments` führt auch Rollen außerhalb der Positivliste (`SPEC-451` Nr. 3). Der Weg liest
  `verification` nirgends; die fremden Rollen stehen allein im Datensatz des Auftrags.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

`slice-051` liegt in `done/`, und es gilt: Je Ausgang eines Auftrags (`VERIFIED`, `PERMANENT_FAILURE`, `QUARANTINED`,
Verwerfen als überholt) belegt ein Fall der Provisionierung das Ereignis; `make durchstich-ganzer-weg` prüft die
Ereignisse `VERIFIED` von Zuweisung und Entzug in der nachgerechneten Kette; `verification.assignments` führt keine
Rolle außerhalb der Positivliste.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der
Code. Zeilen nach Stand `d14d7a0`. „Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt.

| Datei | Zeile/Section | Wert | Grenze im Code |
|---|---|---|---|
| `open-iam-provisioning` · `OrderProcessor.kt` | Z. 219 `finish`, Z. 182 `verified` | kein Audit-Ereignis; Nachweis ungefiltert (V-1) | nein |
| `open-iam-provisioning` · `OrderStateMachine.kt` | Z. 76 `discard`, Z. 80 `verified`, Z. 119 `applyFailed`, Z. 160 `quarantine` | Ausgänge ohne Ereignis | nein |
| Referenzanwendung · `GanzerWegTest.kt` | Z. 255 Nachrechnung der Kette | prüft kein Ereignis der Provisionierung | nein |

## Verifikation (nach Auflösung)

- [ ] Je Ausgang ein Fall, rot unter Mutation (Review von `slice-051`).
- [ ] `slice-051` liegt in `done/`.
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | Closure-Notizen von [`slice-044`](../planning/done/wave-010-durchstich/slice-044-ganzer-weg-als-ein-target.md) und [`slice-041`](../planning/done/wave-010-durchstich/slice-041-rolle-in-keycloak.md) §7 |
| 2026-12-02 | Geltungs-Konfiguration mit Zeilen und Spalte „Grenze im Code“; die Stelle hält der Carveout | [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) F-11 |
