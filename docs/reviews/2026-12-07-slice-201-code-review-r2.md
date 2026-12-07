# Review-Report: slice-201, Nachschau — 2026-12-07

**Review-Art:** Code. Nachschau zu F-1 bis F-6.

**Gegenstand:** `slice-201`, Diff `cf195a08..4a35c46a`, Stand `4a35c46afba69b2d80e07e78c2e211a11b3cfc33`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-201` §1 und §3, F-1 bis F-6 des Reviews zu `cf195a08`, [AGENTS.md](../../AGENTS.md).
- [SPEC-123, SPEC-299, SPEC-311, SPEC-313, SPEC-314, SPEC-315, SPEC-348 und SPEC-402](../../spec/specification.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-40](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 | MEDIUM | Die neue Prüfung im Konfliktbericht erkennt einen falschen `EXPIRED`-Stand. Sie liest `ENDED` erst nach der Rückkehr; eine Umsetzung, die am Austritt `ENDED` auditiert und den Datensatz erst bei der Rückkehr beendet, erfüllt das Orakel trotz der Zusage des Plans, dass die Beendigung in derselben Änderung wie der Austritt erfolgt. | `SPEC-311` Nr. 4 e) und 6 d), `slice-201` §3 `SOD-SC-08` | `SodExceptionContract.kt` · `subject.fixture.returnToActive(person.identityId)` vor `run.conflicts()` | ja — `make contract-test` mit spätem Zustandswechsel und unverändertem Audit zum Austritt | Audit ersetzt die Zustandsbeobachtung |
| F-4 | MEDIUM | Die Orakel prüfen den Scheduler als Audit-Actor und den menschlichen Principal samt Identität in den Urhebern. `containsMember` ignoriert `personId`, während die neuen Outbox- und Meldungspfade über `MemoryGovernanceWorld.actorRecord` einen berechneten Wert statt der eigenen Identitätskennung der `PERSON` liefern. | `SPEC-348` Nr. 4 und 5, `SPEC-402` Nr. 1 und 2 `SCHEDULE` | `GovernanceDue.kt` · `containsMember`; `MemoryGovernanceWorld.kt` · `identity?.let(::person)?.let(::personId)` | ja — `make contract-test` mit fehlender oder falscher `personId` in `causes.actors` | Unvollständige Prüfung des fachlichen Urhebers |
| F-7 | MEDIUM | Die neuen Audit-Fälle verlangen `SUCCESS`, das außerhalb der geschlossenen Ergebnismenge liegt. Ein Adapter, der erfolgreiche Vertretungs- und SoD-Änderungen mit dem spezifizierten `EXECUTED` erfasst, scheitert an diesen neuen Fällen. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), `SPEC-123` d), `SPEC-314` Nr. 4 | `DeputyContract.kt` · `record.outcome == "SUCCESS"`; `SodExceptionContract.kt` · `checksSystemAudit`; `AccessObservations.kt` · `outcome == "SUCCESS"` | ja — `make contract-test` mit spezifikationskonformen Audit-Ergebnissen | Vertragsfall verlangt einen Wert außerhalb der Ergebnismenge |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1 · Fixture-Form | Behoben. `GovernanceChangeFixture` vereinigt die Auslöser mit `GovernanceFixture`; je Subject bleiben der zu prüfende Port, die Fixture und der separat vorgesehene Arbeitsport. |
| F-3 · Ablauf ohne Konflikt | Behoben für die geprüfte Ausgabe. `SOD-SC-09` ruft einen tatsächlich fälligen Ablauf ohne Zuweisungskonflikt auf und prüft Konfliktabruf, Audit und Outbox. Die eigene Gegenprobe erzeugt Meldung und Begleitwirkungen und ist allein diesem Fall zugeordnet. |
| F-5 · Physische Wirkung | Behoben. Abgelaufene Ausnahme und rein lesender Bericht lassen die jeweiligen Datensatzsichten und die Zuweisungs- bzw. Zugriffsrelationen unverändert. Separate Gegenproben entfernen allein die Relation und sind `SOD-SC-06` bzw. `RPT-SC-10` zugeordnet. |
| F-6 · Gemeinsame Beziehung | Behoben. Der Bericht und `relationExists` lesen die bestehende Beziehung aus `MemoryAccessWorld`. `RPT-SC-09` beobachtet sie vor und nach den Berichtszugriffen. |
| Teilgrenzen | Die bestehende Abgrenzung für Gruppengröße, weitere Lebenszyklus-Anlässe, Berichtsfelder und die portübergreifende SoD-Trennung bleibt im Zwischenstand sichtbar. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Audit ersetzt die Zustandsbeobachtung ·
Unvollständige Prüfung des fachlichen Urhebers · Vertragsfall verlangt einen Wert außerhalb der Ergebnismenge.

## Verdikt

**Merge-blockierend:** ja. F-2 und F-4 sind teilweise behoben. F-7 betrifft den öffentlichen Audit-Vertrag.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch.
