# Review-Report: SPEC-401 — Sperre im Kontext einer Activity

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-776-access-denied.patch` (SHA-256 `adbe029f…`) gegen `2e2a37650`, darauf `s-781-arch-neg-19.patch`
(`ff8f6f83…`), dazu `arch-neg-19-planwortlaut.md`; Bau in slice-776 und slice-781
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation mit beiden Patches.

## Eingangs-Kontext

- SPEC-401 Nr. 3 b) bis d), SPEC-462 Nr. 5, SPEC-486 Nr. 1 b) und Nr. 3, SPEC-531 Nr. 3, SPEC-123 e), SPEC-366 Nr. 3
  c), SPEC-279 Nr. 1, SPEC-299 Nr. 2, SPEC-082 (`ARCH-NEG-19`, `ARCH-NEG-20`), `SEC-57`, `THR-051`.
- [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md) und
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) Nr. 4; Plan slice-776 und sein Planreview.

**Nicht gefahren:** `make gates`, Tests, Mutationen. Alle Aussagen folgen aus dem Lesen. Gefahren ist allein d-check auf
dem Stand mit beiden Patches.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `s-776`: Dass die Abweisung kein Audit-Ereignis erzeugt, steht nicht im Text. Mehrere Ports verlangen für jedes `ACCESS_DENIED` eines, etwa die für Quellen und Bestandsaufnahme. Nach dem Wortlaut müsste die Sperre dort vor jeder anderen Prüfung abweisen und zugleich ein Ereignis schreiben, das sonst erst nach dem Kontext entsteht. | SPEC-366 Nr. 3 c); SPEC-123 e) | SPEC-401 Nr. 3 d) | ja, am Text | Zwei Reaktionen für einen Fall |
| F-2 | LOW | `s-776`: „Ändernd“ ist nicht bestimmt. Manche lesende Operation erfasst ein Audit-Ereignis, etwa der Abruf gehaltener Werte. slice-776 ordnet jede Operation ein und braucht dafür ein Merkmal. | SPEC-442 Nr. 4; Plan slice-776, Zelle G6 | SPEC-401 Nr. 3 d) | nein — Entscheidung | Begriff ohne Festlegung |

### Wortlaut

**F-1**, SPEC-401 Nr. 3 d), nach „auch ein Port, dessen Abschnitt diesen Code nicht nennt“:

> . Die Abweisung ist keine Entscheidung der Policy: Sie erzeugt an keinem Port ein Audit-Ereignis, auch wo dessen
> Abschnitt eines für `ACCESS_DENIED` verlangt; das Log nennt sie ohne Inhalt (SPEC-128)

**F-2**, ebenda, im Anschluss:

> . Ändernd ist jede Operation, die mehr schreibt als ein Audit-Ereignis über ihr eigenes Lesen

## Antworten auf die Fragen

- **SPEC-123 e):** Das Lastenheft verlangt für diesen Fall kein Audit-Ereignis, allein die Protokollierung. Der Verzicht
  ist zulässig, muss aber im Text stehen (F-1).
- **SPEC-486 Nr. 1 b):** kein Widerspruch. Der Verweis auf SPEC-401 Nr. 3 d) trennt den Fehler des Aufrufs von einem
  `ACCESS_DENIED` aus der Arbeit eines Mandanten; das zweite bleibt ein Scheitern des Mandanten.
- **SPEC-531:** Nr. 3 verweist auf SPEC-486 Nr. 3 und gilt damit mit.
- **[ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md):** kein Widerspruch. Das Ende des Kontexts ist
  unverändert.
- **Fälschlich gesperrte Ports:** keiner. `ProcessCommands` ist kein Driving Port; `submit` bleibt während der Activity
  zulässig. Lesende Operationen bleiben zur Laufzeit offen. Die Befehle wirken erst nach dem Ende von `execute`, also
  außerhalb des Kontexts, und über interne Handler.
- **Reihenfolge:** Unmittelbar nach `NOT_INITIALIZED` ist richtig; davor läge nur ein Port, der nichts ausführt.
- **`ARCH-NEG-19`, Entscheidung:** trägt. Der Ort der geladenen Klasse ist aus der Registrierung ableitbar und braucht
  keine zweite Angabe. Ein Fehler des Aufrufs bei leerer Liste oder unlesbarem Ort verhindert ein stilles Bestehen. Die
  Grenzen stehen im Text; die Sperre zur Laufzeit wirkt davon unabhängig.
- **ADR:** für beide keine nötig.
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) nennt den Weg über a-check und über das Testkit schon.

## Negativbefunde

- `s-781`: Die Zwischenlage bis zur gebauten Regel ist benannt („hält sie das Review“). Beispielzeile, `SEC-57` und
  SPEC-299 Nr. 2 g) passen zusammen; der Buchstabe g) war frei.
- `s-781`: Lesende Ports im Modul einer Activity zu nennen ist weiter verboten, obwohl die Laufzeit sie nicht sperrt.
  Das ist die geltende Regel, kein neuer Widerspruch.
- Decken-Regel: Kein Patch nennt eine ADR, einen Slice oder eine Welle.
- Beide Patches lassen sich nacheinander anwenden; d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Zwei Reaktionen für einen Fall; Begriff ohne Festlegung.

## Verdikt

- **`s-776-access-denied.patch`: nicht frei** wegen F-1. Mit dem Satz zu F-1 eingesetzt ist er frei, ohne weitere
  Nachschau. F-2 blockiert nicht.
- **`s-781-arch-neg-19.patch`: frei.** Er setzt `s-776` voraus.

## Übergabe

F-1 und F-2 an den Verfasser.
