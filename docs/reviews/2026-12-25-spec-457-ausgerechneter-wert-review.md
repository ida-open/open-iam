# Review-Report: SPEC-457 — Auf der Ereignisgrundlage ausgerechneter pseudonymisierter Wert

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-787-ausgerechneter-wert.patch` (SHA-256 `32a112f4…`) auf `8274fd7c5`; Bau in slice-787
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- `s-787-planwortlaute.md` und das Planreview zu slice-787.
- SPEC-238 Nr. 1, SPEC-401 Nr. 4 a), SPEC-457 Nr. 5 und Nr. 6 h), SPEC-460 Nr. 10.
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute).

**Nicht gefahren:** Tests, Datenbank, `make gates`. Gefahren ist d-check auf dem Stand mit allen drei Patches der Reihe:
0 Befunde.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Liste der Stellen, an denen der Klartext nie steht, nennt Fehlertext und Ereignis nicht. Zelle O22 prüft den Fehlertext schon. | [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | SPEC-457 Nr. 5 a) | ja, O22 | Aufzählung unvollständig |

**Wortlaut zu F-1**, „in keinem Eintrag, keiner Beobachtung, keinem Trace, Log oder Audit“ ersetzen:

> in keinem Eintrag, keiner Beobachtung, keinem Ereignis, Fehlertext, Trace, Log oder Audit

## Antworten auf die Fragen

- **Klartext an neuer Stelle:** nein. Er entsteht aus Eingaben, die selbst nicht pseudonymisiert sind; ein
  pseudonymisierter Wert ist als Eingabe eines anderen Felds unzulässig (SPEC-238 Nr. 1). `evaluatedAttributes` nennt
  Kennungen, keinen Wert.
- **Verwechslung mit Altbestand:** ausgeschlossen. Ohne Nennung in `evaluatedAttributes` ist jeder Klartext ein Wert
  ohne Form und der Vergleich nicht entscheidbar. Die Pflichtangabe verhindert, dass ein Aufrufer sie vergisst. `paths`
  führt allein gespeicherte Werte, auch wenn ein Pfad auf das auslösende Objekt zurückführt.
- **Ergebnis von `evaluateRecorded`:** richtig. Der frühere Satz verlangte die Form des Schreibers; bei `TOKENIZED` ohne
  Tresoreintrag gibt es keine, ohne eine anzulegen.
- **Gleicher Wert auf beiden Wegen:** richtig getrennt. Nicht entscheidbar heißt offen; ein Ausfall der
  Schlüsselverwaltung bleibt `PSEUDONYMIZATION_UNAVAILABLE` und führt zu keiner Wahl (SPEC-238 Nr. 1 f)).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-238 Nr. 1 c) bis f) | kein Widerspruch |
| Lastenheft | keine Änderung nötig |
| Decken-Regel | kein Verweis auf ADR oder Slice |
| Prüfform | `PSEUDO-E2E-024` und die Zellen O2 bis O22 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

## Verdikt

**Frei: ja.** F-1 blockiert nicht.
