# Review-Report: slice-040 — Nachschau — 2026-12-01

**Review-Art:** Code, kurzer Blick auf die Korrekturen nach dem Review
(`docs/reviews/2026-12-01-slice-040.md`); keine volle Runde.
**Gegenstand:** slice-040, Commits `1dabf8b`, `a197907`, `7cc1fd3`, `ed37348`, `5fe8c58`, `5d869e7` (Stand `5d869e7`).
**Skill:** `.harness/skills/reviewer.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-01
**Eingangs-Kontext:** Review-Befunde F-1 bis F-8; Diff `eb8caa8..5d869e7` von `RulePackageCatalog.kt`,
`RecalculationRunner.kt`, `PostgresUnitOfWork.kt`, `Audit.kt` und der Statistik der Tests.
**Vorbehalt:** Review auf w1, Implementer auf w3.
**Grenze dieses Blicks:** Gelesen wurde der Diff des Produktionscodes. Tests und Mutationen sind nicht nachgefahren;
belegt ist der Stand durch die Meldung von w3 (`make gates` und `make durchstich` 16 von 16 auf `5d869e7`) und durch
`make gates` auf w1 auf dem Stand dieses Berichts.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Ein Auftrag, den der Läufer in einem ruhenden Mandanten mit `RESTING` stehen lässt, bleibt `IN_PROGRESS` mit seiner Lease; er wird erst nach Ablauf der Lease wieder übernommen. Das ist sicher (keine Wirkung im ruhenden Mandanten), verzögert aber die Wiederaufnahme nach dem Entsperren um höchstens eine Lease. | `SPEC-301` Nr. 6 a) | `RecalculationRunner.kt` · `process`, `fail` | ja | — |
| N-2 | INFO | Die Abbildung von `23505` auf `CONFLICT` gilt für jede Eindeutigkeitsverletzung im Adapter, auch eine aus einem Fehler des Aufrufers; der Kommentar nennt das als Grenze, §3 ebenso. Folge im Fehlerfall: bis zu fünf Wiederholungen, dann `PERSISTENCE_UNAVAILABLE` statt eines Fehlers des Aufrufers. | `SPEC-441` Nr. 2 d), `SPEC-446` Nr. 3 g) | `PostgresUnitOfWork.kt` · `CONFLICT_STATES` | ja | — |

## Bestätigt ohne Befund

| Bereich | Ergebnis |
|---|---|
| F-1 (HIGH) | `activate` prüft über dieselbe Funktion wie `submit`, ob zu `(packageId, version)` ein anderer Digest aktiviert ist, vor der Prüfung der `sequence`; die Abweisung läuft über das Audit-Ereignis. Geschlossen. |
| F-2 (MEDIUM) | `process` und `fail` lesen den Mandantensatz geteilt gesperrt in ihrer eigenen Transaktion, vor Auftrag und Objekt; ein nicht `ACTIVE` Mandant ändert nichts. Geschlossen. |
| F-3 (MEDIUM) | Katalog und Läufer wiederholen bei `CONFLICT` bis `TRANSACTION_MAX_ATTEMPTS`, danach und bei `UNAVAILABLE` und `OUTCOME_UNKNOWN` `PERSISTENCE_UNAVAILABLE`; das Audit-Ereignis einer Abweisung läuft ebenfalls mit Wiederholung. Gleichzeitiges Anlegen desselben Schlüssels wird über `23505` zu `CONFLICT`. Geschlossen. |
| Hard Rules | Kein `@Suppress`, Kommentare im Indikativ über den Zustand, keine Slice-Nummer als Begründung im Code. |

## Ergebnis

Keine neuen HIGH, MEDIUM oder LOW. Die Korrekturen sind für die Verifikation bereit.
