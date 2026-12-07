# Review-Report: slice-185 — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-185`, Diff `6bc535cd..9e6e6050`, Stand `9e6e6050d579f3e3ed9b82a4b7d0d4175a2087f0`.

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

- `slice-185` §1 und §3 ab Planstand `1b7871b9`, Implementer-Übergabe, [AGENTS.md](../../AGENTS.md).
- [SPEC-123, SPEC-222, SPEC-227, SPEC-300, SPEC-382, SPEC-480, SPEC-481 und SPEC-482](../../spec/specification.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0087](../plan/adr/0087-abweichender-aussteller-erst-mit-ereignis-in-der-kette-des-mandanten.md) (Proposed).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Kette von A wächst in derselben Ordnung wie die Audit-Kennungen und die Ereigniszeiten. Eine Umsetzung, die anhand von Kennungen oder anhand von Ereigniszeit und Kennung paginiert, besteht `AUQ-SC-01`. | `SPEC-481` Nr. 2–3, `slice-185` §3 | `AuditQueryContract.kt` · `val online = (2L..DEFAULT_LIMIT + 1L).map` | ja — `make contract-test` mit Kettenpositionen, Kennungen und Ereigniszeiten in verschiedenen Reihenfolgen | Kettenordnung mit Eingabereihenfolge verwechselt |
| F-2 | MEDIUM | `AUQ-SC-02` beobachtet den Rückgabecode der Abweisung. Eine Umsetzung, die den Cursor vor `audit.read` im Speicher auflöst und den ermittelten Fehler bei verweigertem Lesen durch `ACCESS_DENIED` ersetzt, besteht. | `SPEC-481` Nr. 1 und 3, `slice-185` §3 | `AuditQueryContract.kt` · `expectDenied("kein audit.read vor der Cursorprüfung")` | ja — Fall mit beobachtetem Lesezugriff oder fehlschlagendem Leseweg und verweigerter Policy | Früher Datenzugriff bleibt hinter richtigem Fehlercode verborgen |
| F-3 | MEDIUM | Jede Lebenszykluszeile führt höchstens ein geschütztes Datum. Eine Umsetzung, die beim Ausblenden eines Datums sämtliche Datumsfelder desselben Ereignisses leert, erfüllt das Orakel. | `SPEC-481` Nr. 4, `SPEC-227` Nr. 2 | `AuditQueryContract.kt` · `dateChanges`, `withoutField` | ja — Fall mit mindestens zwei gesetzten Datumsfeldern und gezieltem `HIDE` oder `DENY` für eines | Feldschutz ohne unabhängigen Nachbarwert |
| F-4 | MEDIUM | Die Fixture nennt für `FAILED` keinen Fehlercode, das Orakel verlangt aber `POLICY_UNAVAILABLE`. Eine Fixture, die `FAILED` durch eine überschrittene Policy-Grenze herstellt, müsste den laut Vertrag richtigen Fehler `POLICY_LIMIT_EXCEEDED` ausgeben und würde den Fall verlieren. | `SPEC-382` Nr. 1 b), `SPEC-481` Nr. 4–5 | `AuditQueryContract.kt` · `AuditFieldAccess.FAILED`, `expectCode(ErrorCode.POLICY_UNAVAILABLE` | ja — Testlauf mit einer Fixture, die den konkreten Policy-Fehler bestimmt | Mehrdeutiges Fehlermittel mit festem Fehlerorakel |
| F-5 | MEDIUM | `AVR-SC-01` prüft jeden Geltungsraum unmittelbar nachdem er dafür neue Prüfdaten angelegt hat. Eine Umsetzung, die die zuletzt befüllte Kette prüft und die angefragte Kennung in den Bericht schreibt, besteht die positive Prüfung aller Status und Geltungsräume. | `SPEC-222` Nr. 4 b), `SPEC-482` Nr. 1, `slice-185` §3 | `AuditVerifierContract.kt` · `forEachIndexed`, `checkHealthy(verify(scope, checkpoint.sequence)` | ja — alle Ketten vor dem ersten Aufruf bestücken und einen falschen Scope-Leseweg einspielen | Geltungsraumtest ohne gleichzeitigen Gegenbestand |
| F-6 | MEDIUM | Nach Entfernen nur des jüngsten Prüfpunkts bleibt dessen sichtbares `AUDIT_CHECKPOINT`-Ereignis in der Kette; der Fall verlangt ohne `lastKnownSequence` `OK`. Die Zusage zur unerkannten Kürzung in der Spezifikation betrifft das Entfernen des jüngsten Prüfpunkts samt nachfolgenden Ereignissen. | `SPEC-222` Nr. 4 e), `slice-185` §3 | `AuditVerifierContract.kt` · `fixture.removeLatestCheckpoint(auditB)`, `verify(auditB, null).result == VerificationResult.OK` | ja — klar getrennter Aufbau für die vollständige Kürzung bzw. ein Orakel, das sich auf `CHECKPOINT_NEWEST_MISSING` beschränkt | Pflichtfall verwendet einen stärkeren Prüfstand als die Zusage |
| F-7 | MEDIUM | `ART-SC-01` hat genau eine abgelaufene Zeile, die zugleich den Kettenanfang bildet. Ein Lauf, der sämtliche abgelaufenen archivierten Zeilen unabhängig von deren Position löscht, besteht den Fall. | `SPEC-123` „Append-only und Aufbewahrung“ b), `slice-185` §3 | `AuditRetentionContract.kt` · `val expired`, `val toArchive`, `val young` | ja — Fall mit abgelaufener archivierter Zeile hinter einer noch aufzubewahrenden Zeile | Kettenpräfix ohne abgelaufene Zeile hinter der Grenze |
| F-8 | MEDIUM | `ART-SC-02` vergleicht den gemeinsamen Ketteninhalt und die Anzahl der Löschungen. Eine Umsetzung, die bei fehlender Signatur die junge Onlinezeile fälschlich überführt und unveränderte Kettenwerte meldet, besteht ohne Prüfung von Archivlage und `archived`. | `SPEC-123` „Append-only und Aufbewahrung“ a), `SPEC-482` Nr. 4 | `AuditRetentionContract.kt` · `signingUnavailable`, `remaining.take(2)` | ja — Gegenprobe, die ohne Löschung allein die unerlaubte Archivierung ausführt | Ketteninhalt verdeckt eine Änderung der Archivlage |
| F-9 | LOW | Die Fixture des Ausstellerschlüsselnachweises verwendet für initialisierungsbedingte `SECURITY_POLICY_RELAXED`-Ereignisse den System-Principal `initialization`. Der Vertrag nennt dafür `bootstrap`. | `SPEC-123` „Sicherheitsrichtlinie“, `SPEC-480` Nr. 6 b) | `IssuerAuditContracts.kt` · `Actor("system", "initialization")` | nein — die fehlerhafte Eingangsdarstellung ist am Fixture-Code ablesbar | Nichtnormativer System-Principal in der Fixture |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| AuditQuery | Die Fälle prüfen Archiv- und Online-Anteil, Seitengröße, leeres Ende, die öffentliche Fehlerform für drei fehlende Cursor und unveränderte Kettenwerte nach Projektion. Der durchgehende Ausnahmevertrag des Driven Ports ist ausgenommen. |
| AuditVerifier und AuditRetention | Der Kopfversatz wird mit einem eigens signierten Prüfpunkt aufgebaut. `NOT_EXECUTED` entsteht durch einen nicht geladenen Schlüsselbestand und wird mit leeren Befunden und fehlenden Grenzen verglichen. Ein NOTICE-Ergebnis wird nicht festgelegt. Die Retention-Fixture unterscheidet Commit- und Ereigniszeit, liest Prüfpunkt, Archiv und Kette getrennt und prüft das Installationsereignis beim Entfernen einer gelöschten Kette. |
| IssuerRejection und IssuerKeyRecord | Erfassung in der Installation, genaue Felder der Einzelabweisung, Fristgrenze und separate Aussteller, Fehlercodes und fortbestehendes Limit sind ausgeführt. Die Schlüsselfälle unterscheiden Mandant, Archiv, Aussteller und Bitzahl und beobachten den Fehler bei gestörtem Zugriff nach einem positiven Treffer. Das nicht typisierte Sammelfeld und der OIDC-Pfad bleiben abgegrenzt. |
| Registrierung und Gegenproben | Fünf verschiedene, frisch aufgebaute Ports tragen vierzehn Fallkennungen. `ContractGateTest` übernimmt Fälle und Katalog; die Mutationschleife vergleicht die exakte Menge der `FAIL`-Kennungen und verlangt eine leere `ERROR`-Menge. Die Ausführung der Gegenproben ist ein separater Nachweis. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 8 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Kettenordnung mit Eingabereihenfolge verwechselt ·
Früher Datenzugriff bleibt hinter richtigem Fehlercode verborgen · Feldschutz ohne unabhängigen Nachbarwert ·
Mehrdeutiges Fehlermittel mit festem Fehlerorakel · Geltungsraumtest ohne gleichzeitigen Gegenbestand ·
Pflichtfall verwendet einen stärkeren Prüfstand als die Zusage · Kettenpräfix ohne abgelaufene Zeile hinter der Grenze ·
Ketteninhalt verdeckt eine Änderung der Archivlage · Nichtnormativer System-Principal in der Fixture.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-8 betreffen die aussagekräftige Prüfung der Vertragszusagen.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
