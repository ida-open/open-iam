# Review-Report: slice-187 — 2026-12-08

**Review-Art:** Code gegen Slice-Plan, Spezifikation und Repository-Konventionen.

**Gegenstand:** `slice-187`, `84f0df43..965e4f3d`. Vor-Code-Plan `2dc2464d`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-08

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

- `slice-187` §1–3 und §4, die ausgegliederte Speicher-Ausnahme in `slice-242` und die früheren
  Reviews von `slice-185`, `slice-186`, `slice-187`, `slice-237` und `slice-238`.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  `ARC-056`, `ARC-071`, `ARC-072` und [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- `SPEC-087`, `SPEC-222` Nr. 2–5, `SPEC-241` Nr. 2 c), `SPEC-301` Nr. 4, `SPEC-340` Nr. 2,
  `SPEC-341` Nr. 3, `SPEC-359` Nr. 10, `SPEC-366` Nr. 3, `SPEC-408` Nr. 9, `SPEC-458` und `SPEC-482`.
- `AGENTS.md` §3 und §4.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neutrale Abweisung einer fremden oder unbekannten Schlüsselkennung verwendet den Helfer für injizierte Ausfälle. Ein Adapter, der bei einem erreichbaren Schlüsselbestand mit `Error` statt der neutralen Exception antwortet, ergibt in `AKP-CT-02` bzw. `ISO-01` `ERROR` statt des fachlichen `FAIL`. | `SPEC-458` Nr. 3 und 5, `SPEC-087` | `AuditKeyContract.kt` · `attemptWithException("sign ohne Schlüssel im Geltungsraum"` | ja, Gegenadapter in `make test` | Fachliche Abweisung als Infrastrukturfehler |
| F-2 | MEDIUM | Mit `MANAGED_WRITE` akzeptiert `ORGANISATION_CHANGE` auch eine angegebene Relation `account_of`. `RESPONSIBLE_CHANGE` akzeptiert einen eindeutig als `org_unit` bezeichneten Objektbezug mit `unitId`, solange keine Relationsart gesetzt ist. | `SPEC-341` Nr. 3 und b) | `AuditOrganisationFields.kt` · `private fun AuditOrganisationChange.matchesAction` | ja, API-Test in `make test` | Wächter akzeptiert eine fachfremde Audit-Feldform |
| F-3 | MEDIUM | Die neue Feldform für Stellungen akzeptiert jeden nichtleeren Text als `linkRef`. Die Tests bestätigen etwa `campaign-1` als Kampagnenkennung, obwohl der Port eine UUID-Kennung führt, und ein Name ließe sich genauso eintragen. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), h), `SPEC-341` Nr. 3 a), `SPEC-340` Nr. 2 | `AuditOrganisationFields.kt` · `!linkRef.isNullOrBlank()` und `AuditIdentityChangesTest.kt` · `linkRef = "campaign-1"` | ja, API-Test in `make test` | Freitext in einem Audit-Kennungsfeld |
| F-4 | MEDIUM | Ein quarantänierter Pseudonymisierungslauf akzeptiert einen frei erfundenen, codeförmigen Fehlergrund wie `INTERNAL_PROVIDER_DETAIL`. Derselbe Übergang kann die gesamte Laufgruppe und den Grund auslassen, da die Prüfung allein in `pseudonymizationRun?.let` läuft. | `SPEC-241` Nr. 2 c), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) | `AuditIdentityChanges.kt` · `reasonCode?.matches(RUN_FAILURE_CODE)` | ja, API-Test in `make test` | Fachlich erforderliche Audit-Felder zu schwach geprüft |
| F-5 | MEDIUM | Ein erfolgreicher `HOLD` akzeptiert beliebige nichtleere Texte als Schlüssel seiner Zählwerte. Der Test lässt einen Teilbericht mit allein `MISSING` bestehen, obwohl der Vollbericht die geschlossenen Ergebnis-, Grund- und Kennzeichenmengen inklusive der Nullwerte führt. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), h), `SPEC-366` Nr. 3 d), `SPEC-359` Nr. 10 b) | `AuditSourceAndTargetChanges.kt` · `counts.orEmpty().all` und `(change.counts != null) == reportCompleted` | ja, API-Test in `make test` | Geschlossene Audit-Feldmenge als offene Texteingabe |
| F-6 | MEDIUM | Die Zieländerungsprüfung lässt bei einer abgewiesenen `PROPOSE`-Aktion eine `derivationId` sowie einen beliebigen Text in `state` zu. Die Kennung kann zum Vorschlag nicht gehören, und ein ermittelter Zustand muss der Zustandsmenge des betroffenen Datensatzes folgen. | `SPEC-408` Nr. 2, Nr. 4 und Nr. 9 d) | `AuditSourceAndTargetChanges.kt` · `Eine Abweisung übernimmt keine freigeschalteten Felder` | ja, API-Test in `make test` | Abweisung erlaubt fachfremde Audit-Felder |
| F-7 | INFO | `AuditOrganisationChange` behält den alten JVM-Konstruktor samt Defaultmaske über die verborgene Überladung. Die generierten `copy`- und `copy$default`-Deskriptoren wachsen um `linkRef`, und die synthetische alte Überladung steht für bereits übersetzten JVM-Code. | `SPEC-079`, Plan §3 | `AuditIdentityChanges.kt` · `DeprecationLevel.HIDDEN` | ja, ABI-Diff einer öffentlichen Referenzversion | Additive Änderung einer öffentlichen Kotlin-Datenklasse |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/ports/blf-api` · Installation, Migrationsende und Inventarbezug | Geprüft, ohne Befund. `TENANT_CHANGE` in der Installation erfasst die Abweisung ohne Zustandsgruppe. Das Migrationsende der Rückführung verlangt `EXECUTED`. Inventarübergänge haben passende Referenzarten, und die Ablösung verlangt den Suchwert. |
| `blf/testing/blf-testing` · Signatur und Schlüsselprüfung | Geprüft, ohne Befund zur Signaturform. Die Gegenproben betreffen PKI-Austauschform, falsche Kurve und gültiges rohes ECDSA separat. Der Vertrag verifiziert beide Verfahren mit einem aus SPKI rekonstruierten Schlüssel. Schlüssel bleiben an den Test-Geltungsraum gebunden, und die Vergleichsfälle halten die Fehlerneutralität mit separatem Mutanten. F-1 betrifft deren Verdikt. |
| `blf/testing/blf-testing` · Prüfbericht und Lifecycle | Geprüft, ohne Befund zur Ergebnis- und Sortierprobe. `AVR-SC-02` prüft je isolierten Manipulations- und NOTICE-Weg mit exakter Befundart und Schwere. Die Grenze weiterer Befunde und des CLI-Exits steht im Teil-Vermerk. `AVR-SC-03` vergleicht den vollständigen `NOT_EXECUTED`-Bericht. `FLC-SC-08` prüft die ASCII-Teilmenge der UTF-8-Byteordnung gegen die umgekehrte Eingabefolge, mit Installation abschließend. |
| `blf/core/blf-security` | Geprüft, ohne Befund. Der Diff passt Testdaten der bestehenden Writer-Vorprüfung an. Die Produktionsprüfoperation, die Ermittlung fachlicher Herkunft und die kanonische Kodierung bleiben beim jeweils zuständigen Produktionspfad. |
| `harness/` · `docs/developer/` · Slice-Plan | Geprüft, ohne Befund zur Sensor-Aktualisierung und zum Schnitt. G-10 liegt in `slice-242`. Prüfoperation und CLI-Exit fehlen folgerichtig im Testkit-Diff. `git diff --check 84f0df43 965e4f3d` endete mit Exit 0. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Fachliche Abweisung als Infrastrukturfehler · Wächter akzeptiert eine fachfremde
Audit-Feldform · Freitext in einem Audit-Kennungsfeld · Fachlich erforderliche Audit-Felder zu schwach geprüft ·
Geschlossene Audit-Feldmenge als offene Texteingabe · Abweisung erlaubt fachfremde Audit-Felder ·
Additive Änderung einer öffentlichen Kotlin-Datenklasse.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-6 betreffen Vertragsorakel oder fachliche Formen am geänderten Port.

**Übergabe:** Implementer erhält den festen Diff und die Anker der Findings. Der Review erfolgte statisch.
Vollgates und die Verifikation des korrigierten Stands werden unabhängig belegt.
