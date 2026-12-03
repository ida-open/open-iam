# Verifikation slice-105: Sicht der Abläufe Drift und Quarantäne

**Rolle:** Verifier. **Lauf:** gleiche Maschine, anderer Kontext (frischer Kontext, Wegwerfkopie von `origin/main`,
Stand `8bf3f576`). **Datum:** 2026-12-03.

**Gegenstand:** `slice-105` (`in-progress/`), Bezug [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit). Geprüft: Commits `40863857`
(Spezifikation und Anwenderdoku), `799997e0` (Sicht), `8bf3f576` (Plan), dazu der Review-Report
`docs/reviews/2026-12-03-slice-105.md` mit F-1 bis F-9.

**Urteil: bestätigt, mit zwei LOW-Funden und drei INFO.** Kein HIGH, kein MEDIUM. Die DoD ist nach ihrem eigenen
Wortlaut noch offen (Review nach der Korrektur, Closure, Register, Ausgang je Risiko); die Liefer-Punkte
Drift, Entscheidung und Abgleich sind geliefert, kein Kästchen ist ohne Beleg gesetzt (alle sind leer).

## 1. Funde des Reviews, je Fund

| Fund | Stufe | Behoben | Beleg | Neue Lücke |
|---|---|---|---|---|
| F-1 | MEDIUM | ja | `SPEC-138` Nr. 6 und `SPEC-450` Nr. 8 sagen dieselbe Grenze (Konten und Zuordnungen gemeldet, fremde Gruppe als Objekt nicht gelesen); Sicht nennt sie in Diagramm und Prosa; `PROV-E2E-007` führt den Fall; Plan §6 Nr. 7 | keine |
| F-2 | MEDIUM | ja | Plan §6: `LF-105-1` mit Kennung, Ausgang „weiter offen“ und Trigger (erster Slice mit Code für `DRIFT_CHECK` oder Änderung des Persistenzschemas); die übrigen Lücken sind geschlossen (Ausgang „entfallen“) | LOW-1 |
| F-3 | MEDIUM | ja | DoD „Entscheidung“ nennt `PROVISIONING_DECISION` für Berechtigung, Bedingung und nach c), die Abweisung wegen Version oder Zustand ohne; `SPEC-119` Nr. 3 c) und `SPEC-483` Nr. 6 c), f) tragen den überholten Auftrag; Diagramm zeichnet den Pfeil nach der Audit-Komponente | keine |
| F-4 | LOW | ja | Reihenfolge und Transaktion stehen als Lesart 3 und 5 in der Spezifikation (`SPEC-123` g), `SPEC-119` Nr. 3 b)), Pflichtfälle `PROV-E2E-006`, `PROV-E2E-003` | keine |
| F-5 | LOW | ja | Sicht: „Ohne Identitätsverwaltung entfallen die Bedingung und der Ausschluss der eigenen Person; die Abweisung bei `RESUME` gilt in jeder Konfiguration“ | keine |
| F-6 | LOW | ja | Plan §6: Wortwahl „Paar“ steht mit Ausgang „entfallen“ und ausdrücklich als keine Lücke; die Abgrenzung zu `SPEC-004` steht in §1, nicht mehr als Lücke | keine |
| F-7 | INFO | ja | Sicht: `resumeTarget` steht in einem eigenen `rect`; die Fehler `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED`, `COMMAND_ID_CONFLICT` stehen in der Prosa | keine |
| F-8 | INFO | ja | Diagramm: „IamBackgroundWorkPort runDue DRIFT_CHECK“ | keine |
| F-9 | INFO | ja | Plan-Kopf nennt jetzt `SPEC-138` Nr. 7, `SPEC-140`, `SPEC-348`, `SPEC-408` Nr. 1, `SPEC-450` Nr. 8 und `ARC-017`, `ARC-049`, `ARC-056`, `ARC-089`, `ARC-098` | INFO-1 |

## 2. DoD Punkt für Punkt

- **Drift** (Sequenz, `ARC-008`, `ARC-005`, `SPEC-531`, `SPEC-183`): geliefert. Prüfung je Paar, `RECONCILE_MANAGED`
  mit neuem Auftrag in `PENDING` und `DRIFT_DETECTED`, `REPORT_ONLY` ohne Auftrag, Konten und Zuordnungen außerhalb der
  Abbildung als `DRIFT_REPORTED`; jede Nachricht gegen `SPEC-119` Nr. 3, `SPEC-182`, `SPEC-138` Nr. 6, `SPEC-450`
  Nr. 8, `SPEC-531` gelesen, ohne Widerspruch.
- **Entscheidung** (Sequenz, `ARC-043`, `ARC-006`): geliefert. Reihenfolge Berechtigung, Version, Zustand, Bedingung,
  eigene Person, unzulässiger Auftrag bei `RESUME` entspricht `SPEC-483` Nr. 5 und `SPEC-119` Nr. 3;
  `RESUME`, `DISCARD`,
  `RENEW` (`RESUMED` mit `reasonCode` `RENEWED`, `SPEC-119` Nr. 3 f)) und `resumeTarget` (`SPEC-483` Nr. 6 a) bis f)).
- **Abgleich:** geliefert. Der Plan hält je Kante die tragende Stelle (§3), die Lücken stehen als Lesart in §6 und sind
  in der Spezifikation geschlossen.
- Die übrigen Zeilen (`make gates`, Review nach der Korrektur, Doku-Update, Closure, Register, Ausgang je Risiko,
  Paarungen) sind offen und nicht gesetzt. Das Doku-Update liegt im Diff (`docs/user/ziele-und-quellen.md`),
  das Kästchen
  setzt erst die Closure. Die Korrekturen nach dem Review hat noch kein zweiter Review gelesen; dieser Bericht ersetzt
  ihn nicht.

## 3. Lesarten in §6 gegen den Lastenheft-Wortlaut

- Lesart 1 (`DRIFT_DETECTED` bei `REPORT_ONLY`) gegen „Boundary (Drift)“ von
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung): Das Kriterium verlangt „erkannt
  und als Audit-Ereignis erfasst“ in beiden Ausprägungen; die Lesart erfüllt es, ohne etwas zu erweitern. `SPEC-182`
  sagt für `REPORT_ONLY` „erkennt und meldet nur“ und widerspricht nicht.
- Lesart 7 (Grenze der Meldung) gegen „Boundary (Fremdbestand)“: „höchstens gemeldet“ ist eine Obergrenze; die
  Grenze der Spezifikation widerspricht ihr nicht.
- Lesart 4 (Lesefehler): `SPEC-531` Nr. 3 verweist für die übrigen Fehler auf `SPEC-486` Nr. 3, dessen Liste keinen Code
  für ein Lesen am Ziel führt; „ohne Fehlercode“ ist damit gedeckt. Lesart 5 und 6 gegen
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) („Quarantäne und manuelle Entscheidung“) und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (Audit jeder
  Entscheidung): keine Erweiterung.
- Die Spezifikation ändert das Lastenheft nicht (`git diff` über `spec/lastenheft.md`: leer).

## 4. Sicht und Spezifikation

- `spec/architecture.md`: keine ADR-, Slice-, Wellen- oder Hash-Nennung in den neuen Abschnitten (Suche; die
  Treffer sind die Hard-Rule-Zeile im Kopf und Wörter wie „Schutzschwellen“ an anderer Stelle). Alle zehn
  `ARC-*` der Diagramme (003, 005, 006, 008, 017, 043, 049, 056, 089, 098) tragen einen Anker. Die neuen Diagramme
  enthalten kein Semikolon; die drei Semikola der Datei stehen in älteren Diagrammen (Zeilen 89, 2345, 3646),
  in Anführungszeichen. `Letzte Änderung` steht auf `2026-12-03`.
- Widerspruchsfreiheit (Suche nach `DRIFT_DETECTED`, `DRIFT_REPORTED`, `REPORT_ONLY` in `spec/`, `docs/user/`):
  `SPEC-123` a) und g), `SPEC-119` Nr. 3, `SPEC-138` Nr. 6, `SPEC-450` Nr. 8, `SPEC-483` Nr. 6 f), `SPEC-182`,
  `PROV-E2E-003`, `-006`, `-007`, `-016`, `SF-E2E-016`, Historie und Anwenderdoku sagen dasselbe. Die Stellen mit
  unqualifiziertem „nur als `DRIFT_REPORTED` gemeldet“ (`SPEC-182`, `SPEC-119` Nr. 3, `SPEC-139`-Verweis, `SPEC-138`
  Nr. 6 Satz 1) werden durch `SPEC-138` Nr. 6 und `SPEC-450` Nr. 8 eingegrenzt (INFO-2).
- `make docs-check-host` in der Kopie: bricht zuerst an der Werkzeug-Ablage (`environment-check`, dann
  `build-tools-verify`: `.harness/state/tools` fehlt). Nach Kopie des Binärs aus dem Hauptverzeichnis und
  direktem Lauf von
  `.harness/state/bin/d-check`: 1117 Dateien, 0 Befunde, Exit 0. `make gates` ist nicht gefahren (Plan ohne Code,
  `make gates` bleibt DoD der Closure); die Durchstich-Targets entfallen, der Slice ändert nur Markdown.

## 5. Funde

| # | Stufe | Fundstelle | Befund |
|---|---|---|---|
| LOW-1 | LOW | Plan §6 `LF-105-1` | Der Trigger „erster Slice mit Code für `DRIFT_CHECK`“ hat keinen Leser: Weder die Roadmap noch ein Slice in `open/` nennt `LF-105-1`; nach der Closure liegt die Kennung allein in `done/` (Suche nach `LF-105-1`: ein Treffer). Der Review-Fund F-2 ist formal erfüllt (Kennung und Trigger), der Träger bleibt schwach. Die Closure-Notiz oder die Roadmap-Zeile des Slice mit dem Code von `DRIFT_CHECK` trägt ihn weiter. |
| LOW-2 | LOW | Plan §6 Lesart 1, 4, 5, 6 | Vier Lesarten ändern Festlegungen der Spezifikation (`DRIFT_DETECTED` bei `REPORT_ONLY` ersetzt die frühere Zuordnung von `DRIFT_REPORTED` zur Abbildung, Transaktion, Lesefehler, überholter Auftrag mit Ereignis). Das ist zulässig (fortschreibbar), aber ein Verhalten, das ein Code-Slice bauen muss; die Roadmap oder die Closure-Notiz nennt es nicht als Folge. Die Pflichtfälle tragen es, ein Slice mit Code liest sie. |
| INFO-1 | INFO | Plan-Kopf | `SPEC-483` Nr. 5 (DoD) und `SPEC-442` (zitiert in `SPEC-483` Nr. 6 f)) stehen nicht im Kopf; der Kopf nennt Nr. 6. |
| INFO-2 | INFO | `SPEC-182`, `SPEC-119` Nr. 3, `SPEC-138` Nr. 6 Satz 1 | „Zielobjekte außerhalb der Abbildung … nur gemeldet“ ohne die Grenze; eine Leserin von `SPEC-182` allein erwartet `DRIFT_REPORTED` auch für eine fremde Gruppe. Die Grenze steht in Nr. 6 Satz 2 und `SPEC-450` Nr. 8. |
| INFO-3 | INFO | `SPEC-450` Nr. 8 | Umbruch „Zielobjekte, die weder / ein Konto sind“ mit einer kurzen Zeile; kein Gate meldet es. |

Ein Ergebnis für die Closure: LOW-1 und LOW-2 gehören in die Closure-Notiz (Folge-Slices), keine hält die Lieferung
des Slice auf.
