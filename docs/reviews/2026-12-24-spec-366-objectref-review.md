# Review-Report: SPEC-366 — Bezugsobjekt einer Abweisung, das nicht feststeht — 2026-12-24

**Review-Art:** Spezifikation — ein Patch gegen Lastenheft und übrige Spezifikation.

**Gegenstand:** `s-366-objectref-r1.patch` (SHA-256 beginnt mit `d1be0dd6`) auf `main`, Commit `a50212474`
(SPEC-366 Nr. 3 c), SPEC-408 Nr. 9 d)).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), k) und n),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
- SPEC-123, 300, 357, 364, 366, 382, 408, 481, 501, `SEC-43`, `SEC-61`, `BES-E2E-006`
- Code: `Audit.kt`, `AuditSourceAndTargetChanges.kt`, `PostgresAuditLog.kt`, `InventoryContract.kt`,
  `MemoryInventoryWorld.kt`; Begründung des Architects

**Nicht gefahren.** Kein Test und keine Datenbank; die Aussagen zum Code sind gelesen.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | **Ausnehmen bei schon geltender Ausnehmung ist zweideutig.** Die Abweisung liest dann genau eine Ausnehmung im Mandanten. Nach dem ersten Satz ließe sich deren Kennung eintragen, nach „beim Ausnehmen ohne angelegte Ausnehmung“ auch der Strich. Gemeint ist laut Begründung der Strich: Bezugsobjekt ist die neue Ausnehmung, und die entsteht nicht. | SPEC-364 Nr. 5 | SPEC-366 Nr. 3 c) · „beim Ausnehmen ohne angelegte Ausnehmung“ | ja — Vertragsfall zum doppelten Ausnehmen | Zwei Lesarten eines Satzes |
| F-2 | LOW | **Kein Fall im Katalog prüft den Objektbezug.** `BES-E2E-006`, `SEC-43` und `SEC-61` erwarten allein „auditiert“. Die geplanten Zellen in `slice-510` decken die Bestandsaufnahme ab, nicht Quellen und Zielkonfiguration. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) | `BES-E2E-006`, `SEC-43`, `SEC-61` | nein — Lesart am Katalog | Zusage ohne Fall im Katalog |
| F-3 | INFO | **`-` ist als `targetId` nicht ausgeschlossen.** Weder SPEC-300 noch SPEC-357 noch der Code beschränkt die Form. Ein Betreiber, der ein Ziel `-` nennt, macht beide Fälle bei `TARGET_SETTING` und `MAPPING` schwer unterscheidbar. SPEC-501 Nr. 7 e) hat dieselbe Lage schon auf `main`. | SPEC-501 Nr. 7 e) | `OperatorBindingValidation.kt` · `targetId.isNullOrBlank()` | ja — Einheitsfall | Ersatzwert im zulässigen Wertebereich |

**Klasse „Zusage ohne Fall im Katalog“ zum dritten Mal am selben Tag** (nach den Reports zu SPEC-440 und SPEC-347).
F-2 nennt deshalb alle drei betroffenen Fälle, nicht einen. F-2 blockiert nicht: Die Erfassung selbst hat Fälle, neu
ist allein die Form eines Felds.

## Wortlaut

**F-1, SPEC-366 Nr. 3 c):** „beim Ausnehmen ohne angelegte Ausnehmung“ ersetzen durch:

> bei jedem abgewiesenen Ausnehmen, auch wenn für das Konto schon eine Ausnehmung gilt,

**F-2, Erwartung, jeweils nach „auditiert“:**

- `BES-E2E-006`:

> ; ohne Erlaubnis und bei jedem abgewiesenen Ausnehmen trägt `objectRef` die Art nach SPEC-366 Nr. 3 c), `id` `-` und
> keine `version`, nie eine Kennung der Anfrage

- `SEC-43` und `SEC-61`:

> , ohne feststehendes Bezugsobjekt mit `id` `-` und ohne `version` (SPEC-366 Nr. 3 c))

**F-3:** keine Änderung in diesem Patch. Will der Architect die Lücke schließen, gehört sie an die Form von `targetId`
in SPEC-300 Nr. 9 b) und gilt dann auch für SPEC-501.

## Antworten auf die gestellten Fragen

| Frage | Antwort |
|---|---|
| Form von `objectRef.id` in SPEC-123 | Verträglich. SPEC-123 c) legt für `id` keine allgemeine Form fest, `version` ist wahlfrei. Im Code ist `id` Text, der PostgreSQL-Speicher schreibt ihn als Text. |
| SPEC-501 Nr. 7 e) | Gleiche Regel mit gleichem Zeichen und gleichem Grund: kein ungeprüfter Wert der Anfrage im Ereignis. |
| Widerspruch zur Tabelle | Keiner. Die Art folgt der Zeile, allein die `id` weicht ab. `OPERATOR_BINDING` ist richtig ausgenommen, weil der Mandant immer feststeht. |
| Abweisung, die heute eine Kennung nennt | Keine Stelle gefunden, der die Regel sie nimmt. Eine gelesene Ausnehmung beim Aufheben, ein gelesener Lauf und ein geführtes Ziel bleiben genannt. SPEC-408 Nr. 9 c) (`RESUME_DERIVATION`) bleibt unberührt, dort steht das Ziel fest. |
| Mehrere Einträge beim Zuordnen | Der Strich ist richtig: Die ganze Anfrage wird abgewiesen, und `objectRef` fasst nur ein Objekt. |
| Verallgemeinerung über `INVENTORY_ACTION` hinaus | Nötig. SPEC-366 Nr. 3 c) verlangt das Ereignis für `ACCESS_DENIED` jeder Anforderung nach Nr. 2, auch für Läufe und Quellen; dort fehlt ohne die Regel ebenso eine zulässige `id`. Weniger ließe die gleiche Frage offen. |
| Können Auswertungen die Fälle unterscheiden | Teilweise. `action` und `kind` trennen Zuordnen von Ausnehmen und Aufheben, `reasonCode` den Grund. Fehlt `inventory`, sind Ausnehmen, Aufheben und das Lesen der Ausnehmungen nicht zu trennen, ebenso Zuordnen und seine Vorschau. Das Lastenheft verlangt nur, dass die Handlungen auditiert sind. Kein Befund. |
| Folge im Code | Bestätigt: `checkInventory` verlangt mit `inventory` stets eine UUID und weist den verlangten Entwurf ab. Das Double verwendet die Art `UNRESOLVED`, die SPEC-123 c) nicht kennt. Beides nennt die Begründung für `slice-510`. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Anwendbarkeit auf `a50212474` | `git apply` Exit 0 |
| Doku-Werkzeug auf dem gepatchten Stand | 0 Befunde |
| Gemeinsamer Einbau | die Fassung nach den Patches zu SPEC-440 und SPEC-347 passt und hat denselben Inhalt |
| Decken-Regel | weder ADR noch Slice noch Welle, auch nicht in der Historie |
| SPEC-366 Nr. 3 e), SPEC-382 Nr. 4 | kein Widerspruch: ungültiger Kontext ohne `inventory`, mit `id` `-` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zwei Lesarten eines Satzes · Zusage ohne Fall im Katalog · Ersatzwert im zulässigen
Wertebereich

## Verdikt

**Frei, nicht blockierend.** F-1 und F-2 sollten vor dem Einbau in denselben Patch; der Wortlaut steht oben, eine
weitere Lesung ist dafür nicht nötig.

**Übergabe:** F-1 bis F-3 an den Architect; die Zuordnung von `MAPPING_CHANGE` und `TARGET_SETTING_CHANGE` an den
Planner, naheliegend ist `slice-507`.
Der Report ersetzt keine Verifikation.
