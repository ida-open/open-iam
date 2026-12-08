# Review-Report: slice-205 — 2026-12-08

**Review-Art:** Code.
**Gegenstand:** `slice-205` · `6f972287..6faa11d7`.
**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex · **Datum:** 2026-12-08.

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

- `slice-205` §§1, 3 und 4, Festlegungen `81563eb3` und `f1ad3bd4` und deren Spezifikations-Nachschau.
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- `SPEC-408`, `SPEC-483`, `SPEC-119` Nr. 3, `SPEC-348`, `SPEC-385` Nr. 8, `SPEC-126`, `SPEC-443`, `SPEC-288`.
  `ARC-005` und `ARC-096` für die Anwendungsschicht und deren Rechteprüfung.
- [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md), `AGENTS.md` §3.
- Handoff des Implementers und frühere Prüfungen zu `slice-195` und `slice-204` in den Befundankern des Plans.

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Typentscheidung hängt an vorhandenen Aufträgen. Hat ein Principal das objektgebundene Entscheidungsrecht an einem Quellobjekt des gemappten Typs ohne eigenen Auftrag, meldet das Double für die leere Zielmenge `ACCESS_DENIED`; der Fall für die leere Menge nutzt allein flach vergebene Rechte. | SPEC-385 Nr. 8 h), SPEC-483 Nr. 4 und 6 a)/f) | `MemoryProvisioningOrders.kt` · „`orders.values.any {`“ in `typePermission`; `ResumeTargetScenarios.kt` · „`private fun emptyNeedsAnIdentity`“ | ja · `make contract-test` mit einem typgebundenen Recht für ein Quellobjekt ohne Auftrag | Typentscheidung hängt an Ergebnissen |
| F-2 | MEDIUM | Der Teil-Vermerk entfällt für Ziel-, Paar- und Kontodaten vollständig, sobald die optionale Sicht vorhanden ist. Eine Änderung der externen Kennung eines bestehenden Kontos lässt beide Existenzbits und `pairKind` gleich und bleibt grün. | SPEC-483 Nr. 9 e), `slice-205` Q21 | `ProvisioningOrderFixture.kt` · „`data class ReleasePairSnapshot`“; `ProvisioningOrderContract.kt` · „`subject.fixture is ProvisioningReleaseObservation`“ | ja · Gegenprobe mit Änderung des Feldes bei gleichbleibender Existenz in `make contract-test` | Prüfumfang kleiner als die Zusage |
| F-3 | MEDIUM | Der Teil-Vermerk von `MAP-SC-09` und `ADP-SC-09` nennt die Ablösung als ausgelassen. Dieselben Fallkörper beobachten nach der zweiten Freigabe die neue Kennung und die Abweisung der abgelösten Neuableitung. | SPEC-408 Nr. 7 d) (4), `slice-205` §3 | `TargetMappingContract.kt` · „ohne die Ablösung durch eine spätere Freigabe“; `TargetChangeScenarios.kt` · „`resumeDerivation einer abgelösten Neuableitung`“ | ja · Bericht von `make contract-test` gegen Körper lesen | Kommentar sagt mehr als der Code |
| F-4 | MEDIUM | Das KDoc für `listsUtf8` behauptet die Prüfung von Berechtigung vor Existenz, Mandant B und Handlungsart. Der Fallkörper vergleicht allein zwei unterschiedlich sortierende Textkennungen. | `AGENTS.md` §3.7 | `AccountReleaseScenarios.kt` · „Berechtigung vor Existenz, Mandant B, keine entscheidende Handlung“ vor `listsUtf8` | nein · KDoc und Fallkörper im Review abgleichen | Kommentar sagt mehr als der Code |
| F-5 | LOW | Die Abgrenzung schließt die Szenarien von `resumeTarget`, `releasableTargets` und `confirmAccountRelease` pauschal aus, während §3 und der Diff an genau diesen Szenarien die Fragen 11 bis 22 umsetzen. | `slice-205` §§1 und 3 | Slice-Plan · „Die Szenarien von `resumeTarget`, `releasableTargets` und `confirmAccountRelease`“ | nein · Plan gegen Diff | Ausschluss und Lieferung widersprechen sich |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `src/main` · Abbildung und Erstübernahme | Berechtigung, Limit und Ziel sind mit konkurrierenden Fehlern gestaffelt. Ausschalten bei schon ausgeschalteter Erstübernahme sowie offene Änderung der anderen Art bleiben unterscheidbar. |
| `src/main` · Ablehnung und Auftrag | Eigene Ablehnung verlangt weiterhin Freigaberecht und aktive Identität. Die Vier-Augen-Probe bleibt bei der Freigabe. Alte und nächste Version werden unterschieden. Beim neuen Auftrag nach `RENEW` bleibt die Altversion erhalten. |
| `src/main` · Auftragslisten und Aufnahme | Positivfall mit gemeinsamem Quelltyp, Kontrolle mit Rechten an verschiedenen Typen und Filter am einzelnen Quellobjekt sind getrennt. Leserecht steuert die Ausgabe, der Fall beobachtet die unsichtbare Aufnahme je Auftrag. |
| `src/main` · Kontofreigaben | UTF-8 trennt sich von UTF-16. Duplikate, Mengeninhalt, erneuter Befehl und geordneter Replay sind unterscheidbar. Bei `PLANNED` und bei fehlender eingeschränkter Erlaubnis bleiben Freigaben aus. |
| Öffentliche Fixture-Oberfläche | `ReleaseRecord.confirmedBy: String`, `OrderSeed` und bestehende Methoden bleiben erhalten. Die Quelltyp-Fälle behandeln den fehlenden Aufbau als nicht ausführbar. Für den vollen `ActorRecord` wird die vorhandene Identität als PERSON verwendet. |
| `src/test` · Gegenproben | Eigenständige Mutanten für die Typentscheidung der belegten Quelltypen, Versionsdelta, doppelte Ziele, Reihenfolge beim Replay und fehlenden Actor-Kontext liegen im Katalog. |
| Q10 · produktive Nachweise | Der vorhandene Entwurf für `slice-248` deckt Worker, Fehleinträge, Quarantäne, Berechtigung, Audit, Wiederholung, Systemkontext und Ereignisgrenze ab. Der Plan ist bei Closure als Träger im Repository abzulegen. |

**Ausführung:** Statischer Diff- und Vertragsabgleich im getrennten Review-Arbeitsbaum. `git diff --check 6f972287`
endete erfolgreich. Die vorliegende Matrix gehört zum Implementer-Handoff.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Typentscheidung hängt an Ergebnissen · Prüfumfang kleiner als die Zusage · Kommentar
sagt mehr als der Code · Ausschluss und Lieferung widersprechen sich

## Verdikt

**Merge-blockierend:** ja. F-1 misst das falsche Entscheidungskriterium im Double. F-2 verschweigt eine verbleibende
Grenze der Beobachtung. F-3 und F-4 betreffen die Nachweisaussage an der geänderten Stelle.

**Übergabe:** Findings an den Implementer. Scope-Angabe und produktiver Folgeslice gehören zur Planung.
