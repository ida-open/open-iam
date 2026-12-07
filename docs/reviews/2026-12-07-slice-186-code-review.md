# Review-Report: slice-186 — 2026-12-07

**Review-Art:** Code.

**Gegenstand:** `slice-186`, Diff `2939b6f3..17799019`, Stand `17799019dd7f2be08caa2bfa50050d4e4eefe88b`.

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

- `slice-186` §1 und §3, `slice-187` zur Installationsabweisung, [AGENTS.md](../../AGENTS.md).
- [SPEC-123, SPEC-227, SPEC-267, SPEC-301, SPEC-352, SPEC-441, SPEC-480 und SPEC-481](../../spec/specification.md).
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die Vorprüfung prüft den Draft, aber nicht die für `append` angegebene Kette. Ein Mandantenereignis mit `scope = INSTALLATION` oder mit der Kette eines anderen Mandanten erreicht `AuditLog.append`; ein Adapter, der den übergebenen Scope zum Anfügen nutzt, erhält dabei Mandanten-JSON und gegebenenfalls die falsche Kettenwurzel. | `SPEC-123` a), `SPEC-352` Nr. 1, [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) | `ChainedAuditWriter.kt` · `events.forEach { tenantForEncoding(it) }` | ja — `make test` mit Zähl-`AuditLog`, unpassendem Ziel-Scope und einer gemischten Liste, jeweils null Append-Aufrufe | Audit-Schreiber prüft die Zielkette erst am Adapterrand |
| F-2 | MEDIUM | Die vier zusätzlichen Konstruktorparameter haben Kotlin-Vorgaben und ersetzen den bisherigen öffentlichen JVM-Konstruktor mit 13 Parametern. Ein Java-Consumer, der einen unveränderten Mandanten-Draft mit dieser Signatur konstruiert, kann den Aufruf nicht mehr übersetzen. | `slice-186` §3 „unveränderte Mandanten-Aufrufform“, `SPEC-104` | `Audit.kt` · `data class AuditEventDraft(` | ja — `make test` mit dem bisherigen Aufruf aus Java | Kotlin-Vorgabe ersetzt keine Java-Aufrufform |
| F-3 | MEDIUM | Der neu beanspruchte Vertragsnachweis für Installationszeilen verwendet weiter `contract.action` und `SUCCESS`. Diese Werte liegen außerhalb der geschlossenen Mengen; ein Audit-Store, der nur spezifikationskonforme Ereignisse annimmt, würde den Installationsfall ablehnen. | `SPEC-123` b) und d), `SPEC-352` Nr. 1, `slice-186` §3 | `AuditLogContract.kt` · `action = "contract.action"`, `outcome = "SUCCESS"` | ja — Audit-Vertragsfall mit Prüfung der fachlichen Aktion und des Ergebnisses vor der Speicherung | Installationsfixture verwendet vertragsfremde Ereigniswerte |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Scope im DTO und Lesefälle | Der Draft prüft die exklusive Kettenkennung und das Format der Installationskennung. Der Chain-Store-Fall liest die echte Installationszeile mit `installationId` und ohne `tenantId`. Die Einschränkung von `AuditQueryPort` auf die Mandantenkette verbleibt in `SPEC-481`. |
| Lebenszyklus und Mandantenwechsel | Übergänge, Zustände, Gründe und Auslöser sind typisiert; die geschützten Gründe und Kalendertage bleiben unabhängig optional. Bekannte Mandantenereignisse führen `tenantChange`. Für die abgewiesene Installationsaktion lässt die API die Zustandsgruppe optional; ihre genaue Form ist in `slice-187` benannt. |
| Sicherheitsrichtlinie | Die vier Parameter binden Zahl und getrennte Enum-Werte an den passenden Parameter. Die RSA-Spanne und der Begründungsverweis folgen der Spezifikation. `scope` ist gemäß Plan Text. `issuer:<issuer>` mit altem Wert 3000 und abweichendem Neuwert sowie die TLS-Scope-Regeln sind verbindliche Erzeugungsregeln, die dieser DTO-Konstruktor nicht vollständig prüft. |
| Mandanten-Hash und API-Grenze | Die bisherige kanonische Mandanten-Kodierung und ihre festen Vektoren bleiben im Diff erhalten; die neuen Gruppen werden vor dem ersten Append geprüft. Kotlin-Konstruktoraufrufe mit den bisherigen Parametern bleiben durch Vorgaben möglich. Kotlin-Leser behandeln `tenantId` jetzt als optional. Der Signaturstand folgt in `slice-147`. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Audit-Schreiber prüft die Zielkette erst am Adapterrand ·
Kotlin-Vorgabe ersetzt keine Java-Aufrufform · Installationsfixture verwendet vertragsfremde Ereigniswerte.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft die Kettenisolation, F-2 die Java-Aufrufform und F-3 den Vertragsnachweis.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Prüfung war statisch.
