# Review-Report: slice-540, Sperre und Restore (Entwurf) — 2027-01-01

**Review-Art:** Design — Spezifikation und Pläne gegen Lastenheft 0.139.0, ADRs und Hard Rules.

**Gegenstand:** Patch zu `SPEC-647`, `SPEC-652`, `SPEC-653`, `SPEC-655`, `SPEC-657` bis `SPEC-659` und den Plänen
`slice-540` und `slice-828`, angewendet auf `bde175a19`.

**Skill:** `.harness/skills/reviewer.md` @ Version 19 (`bde175a19`) ·
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code statt als Link. Ein `pfad`-Feld auf den geprüften Gegenstand ist davon
> nicht betroffen: Es zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- der Patch, `slice-540`, `slice-828`
- [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
- `SPEC-440` Nr. 6 d), `SPEC-646`, `SPEC-647`, `SPEC-652` bis `SPEC-655`, `SPEC-657` bis `SPEC-660`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| S-1 | MEDIUM | Der Sprung „um 2^32 über der bekannten“ findet den Vergleich mit 32 Bit nicht sicher: Bekannt 4, `INVALIDATE` mit 4 + 2^32 wird übergangen, `TERMINATE` mit 5 + 2^32 zählt abgeschnitten als 5 und beendet den Zugriff; der Fall bleibt grün. `blf-decision` kann den Wert auch nicht erzeugen, denn es beginnt bei `e` · 2^32; `slice-540` könnte den Fall so nicht fahren. | `slice-828` P-2, `slice-540` (P-1 bis P-7 mit `blf-decision`) | `spec/specification.md` · „in einem eigenen Lauf um 2^32 über der bekannten“ (`PEP-CT-02`) | ja — Mutation aus P-2 | Rote Mutation bleibt grün |
| S-2 | MEDIUM | Die Fassung „nein“ ist mit den genannten zwei Änderungen nicht stimmig. Der Zugriff stünde in `TERMINATED_VERIFIED`, und das Paar bliebe gesperrt; das Lastenheft sagt für einen verifiziert beendeten Zugriff das Gegenteil. Zudem gäbe es keinen Weg, die Sperre je zu beenden. | [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) e), „Boundary (verbleibende Exposition)“ | `slice-540` · „ändern sich `SPEC-653` Nr. 5 e) und die Erwartung in SP-3“ | nein | Alternative unvollständig beschrieben |
| S-3 | LOW | „Über jedem Wert“ stimmt in einem Fall nicht: Folgt ein zweiter Restore aus derselben Sicherung, bevor der Vermerk `DECISION_EPOCH` bestätigt ist, entsteht dieselbe Epoche erneut. Ein Schaden folgt nicht: Bis dahin gibt es keine Erlaubnis, der Enforcement Point hat in dieser Epoche also allein Einschränkungen und Beendigungen erhalten. | `SPEC-655` Nr. 1 | `spec/specification.md` · „So liegt sie über“ (SPEC-652 Nr. 3 b)) | nein | Zusage weiter als ihr Träger |
| S-4 | LOW | Der Patch ändert Festlegungen der Spezifikation ohne Zeile in der Historie. Er geht ohne spätere Annahme auf den Hauptzweig, also gehört sie hinein. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `spec/specification.md` · Historie | ja — `git diff` | Historie-Zeile fehlt |

## Ersatztexte

- **S-1, `PEP-CT-02`:** „Invalidierung mit `sequence`, in einem eigenen Lauf mit genau 2^32, während der Enforcement
  Point 4 oder mehr kennt; …“. **P-2:** „…, auch wenn `sequence` von mindestens 4 auf 2^32 springt; …“. In `slice-540`
  bei SP-6 ergänzen: „`PEP-CT-02` erhält den Sprung hier durch die Erhöhung der Epoche auf 1“.
- **S-2, `slice-540`:** „Bei ‚nein‘ ändern sich: `SPEC-652` Nr. 5 d), `TERMINATION_VERIFIED` eines gesperrten wird
  gespeichert und führt nach `EFFECT_UNKNOWN`, nicht nach `TERMINATED_VERIFIED`; `SPEC-653` Nr. 5 e), der Satz zum
  gesperrten entfällt; SP-3. Das Paar bleibt dann gesperrt, bis ein anderer, noch festzulegender Nachweis vorliegt.“
- **S-3, SPEC-652 Nr. 3 b):** „So liegt sie über jedem Wert, mit dem der Enforcement Point vor dem Restore eine
  Erlaubnis
  erhalten hat; eine neue Epoche erteilt keine, bevor ihr Vermerk bestätigt ist (SPEC-655 Nr. 1).“
- **S-4, Historie:** „| 2027-01-01 | Gesperrter Enforcement Point: Jede Sperre invalidiert seine Zugriffe, die
  Maßnahme ist
  `TERMINATE`, er darf deren Ende melden und wird nach einem Restore nach seinem Bestand gefragt (SPEC-647 Nr. 2 b),
  SPEC-652 Nr. 5 d), SPEC-653 Nr. 2 h) und Nr. 5, SPEC-655 Nr. 4, SPEC-657, SPEC-658); `sequence` beginnt nach einer
  Erhöhung der Epoche bei `e` · 2^32 (SPEC-652 Nr. 3 b), `PEP-CT-02`) (Link auf die Anforderung) |“, in einer Zeile.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Vier Lücken: Bericht des gesperrten, Neubewertung mit `PERMIT`, Sperre über `block` und Ablage, Bestand nach Restore | geprüft, geschlossen |
| Kein neuer Weg: `open`, `decide`, `fulfil`, `CONTINUING`, `RESTRICTION_VERIFIED` und `CLOSED` bleiben abgewiesen; `INVENTORY` führt allein zur Beendigung | geprüft, ohne Befund |
| Gleichzeitig laufendes `open` und Sperre: Beide ändern die Zeile des Zugriffs; gewinnt `open`, trifft ihn die Sperre danach | geprüft, ohne Befund |
| Sperre vor der Erhöhung der Epoche in derselben Initialisierung: Die spätere `TERMINATE` trägt die neue Untergrenze | geprüft, ohne Befund |
| `e` · 2^32: bis `e` = 2.097.151 höchstens 2^53 − 1, also im Audit darstellbar; 2^32 Übergänge je Zugriff und Epoche reichen | geprüft, ohne Befund |
| Zwei Restores aus derselben Sicherung bei bestätigtem Vermerk: Die Ablage führt die höhere Epoche, der zweite liegt darüber | geprüft, ohne Befund außer S-3 |
| SP-1 bis SP-7 | geprüft, entscheidbar; zu SP-6 siehe S-1 |
| `slice-828` ohne `slice-540` baubar: Den Sprung gibt die Gegenseite des Testkits vor, Sperre und Epoche bleiben draußen | geprüft, ohne Befund |
| Lastenheft 0.139.0: Ein gesperrter Enforcement Point ist ausgewiesen und gehört zum Mandanten; sein Bericht ist keine Freigabe | geprüft, kein Widerspruch; Fassung „ja“ in sich stimmig, „nein“ siehe S-2 |
| d-check in der gepinnten Fassung über den angewendeten Stand | geprüft, 0 Befunde |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Rote Mutation bleibt grün · Alternative unvollständig beschrieben · Zusage weiter als
ihr Träger · Historie-Zeile fehlt

## Verdikt

**Merge-blockierend:** ja, allein S-1, weil `slice-828` danach baut. Mit dem Ersatztext ist es behoben, ohne weitere
Runde. S-4 gehört in denselben Commit. S-2 muss vor der Entscheidung des Auftraggebers stehen, S-3 geht an den
Verfasser.

**Übergabe:** an den Architect als Verfasser. Der Report ersetzt keine Verifikation.
