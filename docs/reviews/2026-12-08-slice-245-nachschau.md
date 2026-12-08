# Review-Report: slice-245-carveout-audit-wave-002-ports — 2026-12-08

**Review-Art:** Code und Plan-Dokumentation, Nachschau

**Gegenstand:** `e0c20076ff5d9c988581a6ce89089631aad7b259..57a974e01c7ffcf807a406be7266b65fbe762269`

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · **Modell:** GPT-6 · **Datum:** 2026-12-08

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

- Ausgangsreview auf `e0c20076`, F-1 bis F-3.
- Slice-245 §§2–5, Slice-249 §§2–4, Slice-053 §§2–4 und CO-004 Teil 2.
- SPEC-357 Nr. 2 a) und 3, SPEC-446 Nr. 3 a), g) und 5.
- Baseline v7.0.0 Modul 07 §Carveout-Audit-Slice, `.claude/commands/close-welle.md` Schritte 2–3.
- `AGENTS.md` (Hard Rules).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | LOW | Die DoD von Slice-249 verlangt eine produktive mandantenlose Belegung. Sein Komponentenplan nennt bereits Schemaressource und Einbindung, führt den zum gleichen Lieferwert nötigen mandantenlosen Store-Zugriff jedoch nicht als betroffene Stelle. | SPEC-357 Nr. 2 a), SPEC-446 Nr. 3 a); Slice-249 §2 | Slice-249 §3 · „Schemaressource und ihre Einbindung“; `blf/ports/blf-api` · `RecordStore.insertIfAbsent` verlangt `TenantId`; `PostgresRecordStore.insertIfAbsent` verwendet `tenant_id` | Ja, API- und SQL-Abgleich. §4 blockiert diesen Lieferwert nicht mehr. | Verbindlicher Lieferwert hat unvollständigen Komponentenplan |

## Negativbefunde

| Befund | Status auf `57a974e0` | Beleg |
|---|---|---|
| F-1 · Ort des Audit-Belegs | Behoben | Slice-245 §2 verlangt die registrierte flache `done/wave-002-ports-results.md` mit geprüftem Audit-Block vor dem Slice-Move. §5 führt den unabhängigen Prüfbeleg, Übernahme und Registrierung, reinen Slice-Move und reinen Wellen-Move in dieser Reihenfolge auf. Der Prüfbeleg beschreibt dieselbe Reihenfolge. Die tatsächliche Übernahme bleibt die Fälligkeitsbedingung für die Closure. |
| F-2 · Zirkulärer Starttrigger | Behoben | Slice-249 §4 setzt nun die W003-Eröffnung und die vorhandene PostgreSQL-Testumgebung voraus. Er liefert die Übernahmetransaktion und die Ressource `blf_installation_binding_claim` samt Einbindung selbst. F-4 betrifft die Benennung der dafür ebenfalls benötigten Store-Stellen im Komponentenplan. |
| F-3 · Fehlerabbildung | Behoben | Slice-053 §§2/3 und CO-004 Teil 2 unterscheiden bereits belegten Schlüssel in derselben oder einer früher festgeschriebenen Transaktion, reguläres `insertIfAbsent = false` und die Eigenschaft konkurrierender Neuanlagen. Der behobene Rückführungssatz ist eindeutig. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Verbindlicher Lieferwert hat unvollständigen Komponentenplan.

## Verdikt

**Integrationsblockierend:** nein. Die drei Ausgangsbefunde sind im geprüften Stand behoben. Die vereinbarte
Übernahme des Audit-Blocks in die registrierte flache Ergebnisnotiz bleibt Voraussetzung für den Audit-Move.

**Übergabe:** Bei Übernahme des Audit-Blocks relativen ADR-Link für den neuen Ort nachziehen. Die Nachschau
änderte den festen Arbeitsbaum nicht und führte keinen erneuten Gate-Gesamtlauf aus.
