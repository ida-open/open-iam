# Review-Report: slice-661 und slice-541, Plan — 2027-01-01

**Review-Art:** Plan, dazu die geänderten Stellen der Spezifikation — gegen Lastenheft, Spezifikation, Sicht, ADRs und
den Code.

**Gegenstand:** Diff `dc1284aa9..1479f8b72`, Plan von slice-661 ganz, von slice-541 allein die geänderten
Startbedingungen

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- Pläne slice-661, slice-541, slice-824, wave-004-kern, wave-016-fachdomaenenunabhaengiges-blf, Roadmap
- [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md),
  [ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md),
  [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- Spezifikation: `SPEC-446`, `SPEC-222` Nr. 5, `SPEC-256`, `SPEC-386` Nr. 6, `SPEC-482` Nr. 6, `SPEC-123`, `SPEC-682`
- Code: `StoredAuditRecovery.kt`, `RestoreInitialization.kt`, `PostgresSchema.kt`, `SchemaTableValidation.kt`
- `AGENTS.md` (Hard Rules), `harness/conventions.md`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan legt in `blf-api` einen öffentlichen Typ für den Anschluss zwischen `StoredAuditRecovery` und `blf-engine` an. Die Spezifikation nennt dafür weder Vertrag noch Operation: `SPEC-482` Nr. 6 führt allein `AuditRecovery`, `SPEC-446` Nr. 5 allein die Tabellen. Offen ist, wann er gerufen wird (Mandant in `DELETED`, Nachholen des Prüfpunkts, Kette der Installation) und was gilt, wenn er fehlt oder wirft. Zwei Umsetzungen nach demselben Text schrieben `blf_restore` verschieden; eine Komposition ohne Anschluss ließe eine alte Genehmigung still gelten. | Reviewer-Skill, „Handlung ohne Port“; [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | slice-661 §3 · „Ein Anschluss, den die Komposition übergibt und `blf-engine` umsetzt“ | nein | Handlung ohne Port |
| F-2 | LOW | Die Begründung zu `SchemaTableValidation.kt` stimmt nicht. Die Präfixliste dort prüft die zusammengesetzte Schemadatei und weist `ext_` mit „Unbekannter Tabellenpräfix“ ab. Eine fremde `ext_`-Tabelle in der Datenbank findet der Abgleich heute schon (`ModuleWriteIntegrationTest`, `ModultabellenNachweisIntegrationTest`). Die Änderung selbst ist nötig. | AGENTS.md §3.7 | slice-661 §3 · „ohne sie bleibt eine fremde `ext_`-Tabelle unerkannt“ | ja — `make integration-test-blf-persistence-postgresql` | Begründung trifft die Stelle nicht |
| F-3 | LOW | Der Plan nennt den ganzen zweiten Liefer-Punkt unabhängig von slice-824. W-13 bis W-15, W-17 und W-18 lesen aber `lastRestoreId` über `ModuleWorkspace` und entstehen erst nach der Übernahme. | slice-661 §3 | slice-661 §4 · „Der zweite Liefer-Punkt, die Präfixregeln (W-1, W-2) und das Audit-Feld (W-21) kommen ohne ihn aus“ | nein | Reihenfolge widerspricht den Zellen |
| F-4 | INFO | `ModuleWorkspace.restrictions` fehlt bis slice-801. Open NET weist einen Arbeitsbereich ohne diese Angabe beim Zusammensetzen ab; übersetzen und mit eigenem Ersatz testen kann es den übrigen Vertrag. | `SPEC-446` Nr. 7 f) | slice-661 §1 · „801 ergänzt sie“ | nein | Teilumfang für Verbraucher |
| F-5 | LOW | `wave-016` nimmt in §4 allein 541, 661 und 824 von der Closure von W4 aus; 827 und 828 fehlen in diesem Satz, in §2 und im gleichlautenden Absatz der Roadmap, obwohl andere Stellen sie nennen. | Maintainability | wave-016 §4 · „nicht für 541, 661 und 824“ | nein | zwei Stellen derselben Festlegung ohne Abgleich |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lieferungen von `wave-004-kern` | geprüft, ohne Befund: Kein offener Slice der Welle liefert 661 etwas. `MutationGuard`, `MutationParticipant`, `RecordStore.eraseTenant`, `CounterStore` und das Austragen liegen vor; die Zeitsteuerung des Löschlaufs (510) schließt §1 aus. slice-541 nennt keinen offenen Slice der Welle |
| Geschlossene Lücken | geprüft: `StoredAuditRecovery` schreibt `AUDIT_RESTORE` tatsächlich in eigener Transaktion; `blf_installation_restore`, `domainRecord` und die Präfixregeln stimmen mit `SPEC-446` Nr. 2, Nr. 5 und `SPEC-123` überein; allein F-1 fehlt |
| Zellen W-1 bis W-22 | geprüft, ohne Befund: je Zelle eine herstellbare Mutation; drei Liefer-Punkte; jede Zeile der Fitness Function von [ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) hat eine Zelle |
| Bedarf von Open NET und Open PAM | geprüft: eigene Datensätze, Audit und `lastRestoreId` sind gedeckt, siehe F-4 |
| Gemeinsame Dateien mit 568, 574, 642, 824 | geprüft am Diff der Zweige, ohne Befund: Keiner ändert `PostgresSchema.kt`, `RestoreInitialization.kt`, `StoredAuditRecovery.kt` oder `blf-engine.yaml` |
| slice-541, Startregel | geprüft, ohne Befund: Die Freigabe ist richtig wiedergegeben, 681 und folgende bleiben hinter W4. Die Bedingung zu den Nachweisen entspricht der offenen Frage in §6 |
| Roadmap | geprüft: Liste und Zahl (zweiundfünfzig) der wartenden Produktstarts stimmen überein, siehe F-5 |

**Baubar vor der Übernahme von slice-824:** Anschluss und Schreiben beider Restore-Tabellen (W-19, W-20, der schreibende
Teil von W-16), Präfixregeln (W-1, W-2) und Audit-Feld (W-21).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Handlung ohne Port · Begründung trifft die Stelle nicht · Reihenfolge widerspricht den
Zellen · Teilumfang für Verbraucher · zwei Stellen derselben Festlegung ohne Abgleich

## Verdikt

**Merge-blockierend:** slice-661 ja, wegen F-1. slice-541: Die Planänderung ist in Ordnung; startbereit ist er nicht,
weil 824, 661 und 574 nicht in `done/` liegen und die Frage zu den Nachweisen offen ist.

**Übergabe:** Die Findings gehen an den Verfasser der Pläne, die Klassen zusätzlich in die Closure des Slice. Es folgt
höchstens eine Nachschau, sie prüft allein die blockierenden Findings.
