# Review-Report: slice-825, Nachzug von Plan und Spezifikation — 2027-01-01

**Review-Art:** Plan, dazu die geänderte Stelle der Spezifikation — gegen Lastenheft, Spezifikation, ADRs und den Code.

**Gegenstand:** Patch `slice-825-nachzug.patch` gegen `32c396da4`: `SPEC-461` Nr. 6, Plan von slice-825, §4 von
slice-569 und slice-774, `wave-004-kern`, Roadmap

**Skill:** `.harness/skills/reviewer.md` @ Version 19 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:**

- Plan slice-825 mit Patch, Pläne slice-569, slice-774 und slice-767
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- Spezifikation: `SPEC-004` h), `SPEC-238` Nr. 1 f), `SPEC-382` Nr. 1 b), `SPEC-388` Nr. 1 d) und Nr. 7 e),
  `SPEC-401` Nr. 3 e), `SPEC-441` Nr. 1 und 2, `SPEC-461` Nr. 6
- Code: Lesungen und Frist in `blf-persistence-postgresql`, `RelationExpressionReads`, `RuleGraphCalculationPreview`,
  `ProtectedEquality`, `RecalculationRunner`, `ProcessKernel`, `ModelRightsChangeGuard`, `DefaultAuthorizationStep`
- `AGENTS.md` (Hard Rules), `harness/conventions.md`

Gelesen, kein Test und kein Gate gefahren.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | RF-9 ist für die Vorschau so nicht baubar. (1) Der Gegenfall erwartet „ohne Wirkung“. Die Vorschau meldet ein fehlendes Ende dagegen als `MissingInput`, auch an einem Pfad, den die Auswertung nicht liest: Ihre Objektlesung wirft dafür einen eigenen Fehler, den `resolveOne` nicht festhält. (2) Die Mutation „Fehler am Pfad festgehalten“ bleibt dort bei einem bestehenden Objekt ohne ausstehende Neuberechnung grün: Vor der Rechnung löst die Vorschau alle Pfade der Regel auf und wirft den festgehaltenen `TransactionFailed` selbst. (3) Am Objektbefehl ist nicht `TransactionFailed` sichtbar, sondern `PERSISTENCE_UNAVAILABLE`, bei `CONFLICT` nach den Wiederholungen. | `SPEC-388` Nr. 1 d), `SPEC-441` Nr. 2 e) | slice-825 §3 · Zelle RF-9; `RuleGraphCalculationPreview.kt` · `pendingInputs`, `reads`; `RuleGraphCalculationPreviewTest` · R10 | ja — Test mit der Mutation in `make test` | Erwartung der Zelle trifft den Anwendungsfall nicht |
| F-2 | LOW | §2 sagt den sofortigen Ausgang am nicht gelesenen Pfad auch für Neuberechnung und Prozessschritt zu und nennt RF-9. RF-9 führt allein Objektbefehl und Vorschau. Die Korrekturstelle ist gemeinsam, der Code also gedeckt, der Satz nicht. | Zusage ohne Zelle | slice-825 §2 · „auch bei einem Pfad“ | ja — Zellentabelle | Teilsatz ohne Zelle |
| F-3 | LOW | §3 „Ort“ zählt Gleichheitsformen und Sperren der Zähler auf; RF-1 bis RF-3 nennen sie nicht. Eine ausgelassene Einstufung an den Gleichheitsformen ergäbe am Wächter weiter `POLICY_UNAVAILABLE`, ohne dass eine Zelle rot wird. | Zusage ohne Zelle | slice-825 §3 · „Ort“, Zellen RF-1 bis RF-3 | ja — Integrationstest je Lesung | Teilsatz ohne Zelle |
| F-4 | INFO | RF-8 erwartet nach einem einmaligen Konflikt „kein Versuch gezählt“. Die Übernahme erhöht `attempts` schon vorher; gemeint ist kein Versuch über die Übernahme hinaus. | Maintainability | slice-825 §3 · Zelle RF-8 | nein | Erwartung ungenau |

### Korrekturvorschläge

**F-1**, Zelle RF-9 ersetzen durch:

| RF-9 | Ausdruck mit zwei Pfaden, der zweite wird nicht gelesen; seine Lesung endet mit `CONFLICT` bzw. `UNAVAILABLE`; a) Objektbefehl; b) Vorschau eines Objekts mit offenem Auftrag der Neuberechnung; c) Relation ohne Ende am nicht gelesenen Pfad im Objektbefehl | a) `PERSISTENCE_UNAVAILABLE`, bei `CONFLICT` nach `TRANSACTION_MAX_ATTEMPTS` Läufen, nichts geschrieben; b) `TransactionFailed` mit der Art; c) der Befehl gelingt | Fehler am Pfad festgehalten (a, b); Relation ohne Ende endet sofort (c) | Unit |

Der offene Auftrag in b) ist nötig: Mit ihm entfällt das Auflösen vor der Rechnung, und allein die Rechnung liest den
Pfad. Das fehlende Ende in der Vorschau bleibt Bestand (`RuleGraphCalculationPreviewTest` R10, `MissingInput`).

**F-2:** In §2 „auch bei einem Pfad, den die Auswertung nicht liest (RF-9)“ als eigenen Satz führen: „Objektbefehl und
Vorschau enden ebenso, wenn die Auswertung den Pfad nicht liest (RF-9).“ Oder RF-9 um Neuberechnung und Prozessschritt
ergänzen.

**F-3:** In RF-2 „Objekt, Gleichheitsformen und Beziehung“ schreiben und die Mutation je Lesung führen; die Sperre der
Zähler in RF-1 ergänzen.

**F-4:** „kein Versuch über die Übernahme hinaus“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Satz in `SPEC-461` Nr. 6 | trägt: `SPEC-441` Nr. 2 a) lässt nach dem Abbruch keine Operation mehr zu; der neue Satz nennt die Ausnahme zum Grundsatz davor und hebt ihn sonst nicht auf |
| Eigener `CONFLICT` des Kerns | geprüft, ohne Befund: Die Relation ohne Ende nach `SPEC-441` Nr. 1 b) bildet der Kern, die Transaktion ist nicht abgebrochen; der Wortlaut „Lesen eines Speichers oder der Lesesicht selbst“ trennt beide |
| Gleichheitsformen, `SPEC-238` Nr. 1 f) | geprüft, ohne Befund: `ProtectedEquality` liest die Formen erst beim Vergleich; ein Fehler dort entsteht und wirkt am selben Punkt |
| `SPEC-004` h), `SPEC-401` Nr. 3 e) | geprüft, ohne Befund: Beide führen den Ausfall der Datenhaltung als gezählten Versuch; `RecalculationRunner` und `ProcessKernel` buchen `CONFLICT` nach den Wiederholungen und `UNAVAILABLE` so, `POLICY_UNAVAILABLE` ohne Versuch |
| RF-8 | geprüft: an Neuberechnung und Prozessschritt herstellbar, beide Mutationen werden rot |
| Eine Korrekturstelle | geprüft, ohne Befund: Objektbefehl, Laufzeit, Vorschau, Neuberechnung und Prozessschritt lösen Pfade allein über `RelationExpressionReads` auf |
| Aufzählung der Lesungen | vollständig für Wächter, Vorschau und Entscheidung: Rollen, Zuordnungen, geplante Zugriffe, ruhende Beziehungen, Modell- und Regelstände laufen über Datensätze. Der Mandant wird außerhalb der Fangstellen gelesen und braucht keine Einstufung |
| Übrige Fangstellen für `RuntimeException` | gelesen allein auf die Weitergabe von `TransactionFailed`: Außer `resolveOne` verdeckt keine ihn bei einer der genannten Lesungen. Ausnahmen, die keine `RuntimeException` sind, und Auswertungscodes aus der Lesesicht waren nicht Gegenstand; sie behandelt slice-833 |
| Schreibwege | geprüft, ohne Befund: Die Übersetzung in Verletzungen liegt an `insert`, `update` und `delete`; das gestrichene Risiko entfällt, solange allein Lesungen eingestuft werden |
| Folge 825, 774, 569 | stimmt: 825 teilt `RelationExpressionReads.kt` mit 569 und die Speicher der Neuberechnung mit 774, 774 und 569 teilen Tests der Neuberechnung. Kein Zirkel; slice-767 wartet allein auf 774; Welle, Roadmap und §4 der drei Pläne sagen dasselbe |
| Offene Lücken | geprüft, ohne Befund: Der Patch beschreibt den Ausgang zulässiger Handlungen bei Ausfall der Datenhaltung, keinen Weg zu einer unzulässigen Erlaubnis oder Auskunft |
| Decken-Regel, ADR, Form | geprüft, ohne Befund: Die Historienzeile nennt allein `SPEC-*` und `LH-*`; keine Entscheidung zur Architektur, also keine ADR; der Patch lässt sich anwenden, Fließtext höchstens 120 Zeichen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Erwartung der Zelle trifft den Anwendungsfall nicht · Teilsatz ohne Zelle · Erwartung
ungenau

## Verdikt

**Merge-blockierend:** ja, wegen F-1; zu beheben ist allein die Zelle RF-9. Der Satz in `SPEC-461` Nr. 6 ist ohne Befund
und kann auf `main`.

**Übergabe:** Die Findings gehen an den Verfasser des Plans, die Klassen zusätzlich in die Closure des Slice. Es folgt
höchstens eine Nachschau, sie prüft allein F-1.

**Nachtrag:** F-1 bis F-4 sind nach den Vorschlägen dieses Reports eingearbeitet, im selben Commit wie dieser Report;
bei F-2 mit dem eigenen Satz in §2.
