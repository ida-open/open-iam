# Review-Report: SPEC-440 — Abweisungen der Mandantenverwaltung im gemeinsamen Zähler — 2026-12-24

**Review-Art:** Spezifikation — ein Patch gegen Lastenheft, Entscheidungen und übrige Spezifikation.

**Gegenstand:** `s-issuer-folge-r1.patch` (SHA-256 beginnt mit `f70d9fa1`) auf `main`, Commit `a50212474`
(SPEC-107, 301, 352, 366, 440 und die Vertragstabelle der Sicht).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), j) und n),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) d) und e)
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)
- SPEC-042 h), 107, 123, 300, 301, 302, 341, 352, 354, 366, 382, 440, 441, 442, 535, `SEC-112` bis `SEC-114`, `E2E-056`
- Code: `Audit.kt`, `AuditSourceAndTargetChanges.kt`; Begründung des Architects

**Nicht gefahren.** Kein Test und keine Datenbank. Die Umsetzung von `TenantRejectionRecorder` gibt es noch nicht;
Aussagen zu ihr sind am Text gelesen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | **Falscher Typ im Vertrag.** `AuditEvent` führt `previousHash` und `eventHash`; beide bildet erst `AuditWriter` beim Anfügen. Der Aufrufer kann den Wert nicht bilden. `AuditWriter.append` im Code und `RemovalEffect` in SPEC-341 verwenden `AuditEventDraft`. | SPEC-123, SPEC-440 Nr. 6 d) | SPEC-440 Nr. 6 · „record(event: AuditEvent)“ | ja — Signatur beim Bau | Vertrag nennt falschen Typ |
| F-2 | LOW | **Fall, der nicht eintreten kann.** Mit eingebundener Mandantenverwaltung ist `INSTALLATION_ID` Pflicht; fehlt sie, scheitert schon die Initialisierung. Eine Aktion kann also nicht erst danach mit `INSTALLATION_CONFIGURATION_INVALID` enden. Die geplante Zelle Z-9 lässt sich über eine Komposition nicht aufbauen. | SPEC-354, SPEC-301 Nr. 4 | SPEC-440 Nr. 6 n) · „wie am `IssuerRejectionPort`“ | nein — Lesart am Text | Festlegung ohne erreichbaren Fall |
| F-3 | LOW | **Zwei Aussagen ohne Fall im Katalog.** Kein Fall prüft die `correlationId` des Sammelereignisses, und `SEC-114` prüft den Ausfall allein an der Abweisung am Aussteller. Die Pläne sehen Zellen vor (R6, R7, Z-5), der Katalog nicht. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), n) | `SEC-112` (d), `SEC-114` (a) und (b) | nein — Lesart am Katalog | Zusage ohne Fall im Katalog |

F-3 blockiert nicht: Die Regel zum Ausfall gilt schon auf `main` für beide Wege (SPEC-352 Nr. 7 h)), beide Aussagen sind
am Ereignis beobachtbar, und die Zellen sind geplant.

## Wortlaut

**F-1, SPEC-440 Nr. 6:**

> `TenantRejectionRecorder { record(event: AuditEventDraft) }` // Umsetzung blf-security, n)

**F-2, SPEC-440 Nr. 6 n), Ende des Einleitungssatzes** (statt „; ohne `INSTALLATION_ID` endet …“):

> (SPEC-442 Nr. 2). `INSTALLATION_ID` ist mit eingebundener Mandantenverwaltung Pflicht (SPEC-354); fehlt sie, scheitert
> die Initialisierung.

Z-9 im Plan von `slice-510` prüft dann die Initialisierung: `INSTALLATION_CONFIGURATION_INVALID`, Zustand nicht
`READY`.

**F-3, `SEC-112`, Erwartung (d), Ergänzung:**

> , die `correlationId` des Sammelereignisses ist eine UUID und eine andere als die der Abweisung

**F-3, `SEC-114`, Aufbau und Erwartung (a) und (b), Ergänzung:**

> (a) und (b) je auch mit `SUSPEND` eines nicht vorhandenen Mandanten durch die Mandantenverwaltung |
> … für die Mandantenverwaltung `PERSISTENCE_UNAVAILABLE` statt des Codes ihrer Abweisung

## Antworten auf die gestellten Fragen

| Frage | Antwort |
|---|---|
| SPEC-366 Nr. 3 e) gegen SPEC-382 Nr. 4 | Kein Widerspruch. Der ungültige Kontext wird vor der Prüfung des Ziels abgewiesen, also fehlt `inventory`. Das Verbot des Systemakteurs hängt an `EXEMPTED` und `LIFTED` und damit am Feld. Der Code prüft den Akteur nur, wenn `inventory` gesetzt ist. |
| Berichtigung eines früheren Befunds | F-3 aus `2026-12-24-spec-382-aussteller-review` war falsch: `checkSource` und `checkExemptionActor` greifen bei dieser Abweisung nicht, weil `source` und `inventory` fehlen. Beide bleiben unverändert. |
| Herleitung | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) verlangt für beide Abweisungsarten dieselbe Obergrenze, ein Sammelereignis und die Metrik. Der Vertrag liefert den fehlenden Weg und sagt nichts Neues zu. |
| Was sieht der Aufrufer, wenn `record` scheitert | `PERSISTENCE_UNAVAILABLE` statt des Codes der Abweisung. Die Aktion selbst ist da schon zurückgerollt. |
| Verlust von Ereignis oder Zählung | Ereignis und Zählerstand stehen in einer Transaktion, sie laufen nicht auseinander. Zwei Grenzen gelten schon für den `IssuerRejectionPort`: ein Prozessabbruch vor `record` (SPEC-442 Nr. 6) und ein Commit mit unklarem Ausgang, der festgeschrieben sein kann, ohne dass die Metrik zählt. |
| Modulgrenzen | Vertrag in `blf-api`, Umsetzung in `blf-security`, das die Tabelle führt. Keine neue Kante; der Kern nennt kein IAM-Modul. |
| Einfacherer Weg | Keiner gefunden. Der `IssuerRejectionPort` ist ein Driving Port und bildet ein anderes Ereignis. `AuditWriter` kennt weder Zähler noch Metrik. |
| ADR nötig | Nein. [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 3 sieht interne Verträge vor und nennt seine Liste mit „darunter“ offen. [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) legt den gemeinsamen Zähler fest. Die eigene Transaktion folgt [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 4; sie führt die Anwendungsschicht von `blf-security`. |
| `correlationId` | Vereinbar mit SPEC-042 h). Die Kennung des Aufrufs bleibt an dessen eigenem Ereignis. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Anwendbarkeit auf `a50212474` | `git apply --check` Exit 0 |
| Doku-Werkzeug auf dem gepatchten Stand (`d2fa86ee2`; `spec/` ist seitdem unverändert) | 0 Befunde |
| Decken-Regel | weder ADR noch Slice noch Welle, auch nicht in der Historie |
| Aussteller `system` im Zähler (SPEC-382 Nr. 4) | passt zu `actor.issuer` |
| Reihenfolge der Sperren, zwei Transaktionen zugleich | eingehalten: `record` läuft nach dem Rollback, Zeile vor Kettenkopf |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Vertrag nennt falschen Typ · Festlegung ohne erreichbaren Fall · Zusage ohne Fall im
Katalog

## Verdikt

**Frei, nicht blockierend.** F-1 bis F-3 sollten vor dem Einbau in denselben Patch; der Wortlaut steht oben,
eine weitere
Lesung ist dafür nicht nötig.

**Übergabe:** F-1 bis F-3 an den Architect; die Zelle Z-9 an den Planner. Der Report ersetzt keine Verifikation.
