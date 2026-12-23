# Review-Report: Berechnungsstand, portable Vermerke, fremde Kennung (slice-582, slice-417) — 2026-12-23

**Review-Art:** Design — Spezifikation gegen Lastenheft, übrige Spezifikation und angenommene ADRs.

**Gegenstand:** `90f37a536` auf dem Zweig `spec-vermerk` (nicht auf `main`), allein `spec/specification.md`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md),
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md),
  [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md),
  [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l)
- SPEC-004, SPEC-238, SPEC-386, SPEC-388, SPEC-441; `AGENTS.md`

Alle Abläufe sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Ein zurückgehaltenes Ergebnis eines neueren Stands sperrt die noch wartende Aufgabe des Vermerks, wenn sie den älteren Stand trägt. Die neuere Berechnung legt ohne neuen Beitrag keine eigene Aufgabe an. Der Wert bleibt unbestimmt, obwohl alles neu geschrieben ist (Ablauf 1). | [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung); [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l); SPEC-386 Nr. 9 a) (1) und (3) | `spec/specification.md` · „eine mit niedrigerer Aktivierungs-`sequence` beendet ihren Vermerk nicht“ | nein — kein Prüffall in `POL-E2E-058` bis `POL-E2E-063` verbindet Warten und Aktivierung | Sperre trifft den einzigen Auftrag, der den Zustand beendet |

### Ablauf 1 zu F-1

A liest E1 und den berechneten Zwischenwert Z eines anderen Objekts. A ist unbestimmt, weil U sich mit E1 ein Recht
verschafft hätte; der Beitrag von U ist `rejected`. Aktiv ist Stand S1.

1. Eine Änderung an einer Eingabe von Z ist noch nicht verarbeitet. T, unbeteiligt, schreibt E1 neu. Der Beitrag von T
   löst den von U ab, und die Aufgabe des Vermerks entsteht mit Stand S1.
2. Der gewöhnliche Auftrag aus der Änderung von T läuft und ist fertig. Die Aufgabe läuft auch, wartet aber in
   `PENDING`: Solange Z aussteht, bleibt der abgelöste Beitrag von U stehen (Nr. 9 a) (1) und (3)).
3. Stand S2 desselben Pakets wird aktiv. Er ändert die Regel eines anderen Attributs desselben Typs. Sein Auftrag
   rechnet alle Attribute am Objekt, auch A (SPEC-004 i)), und hält A wegen des noch zählenden Beitrags von U zurück.
   Er trägt keinen neuen Beitrag ein: Die Regel von A ist unverändert und kein offener Eintrag geht ein. Also ändert er
   den Vermerk nicht und legt keine Aufgabe an.
4. Z wird verarbeitet und bleibt gleich. Daraus entsteht kein Auftrag für A.

- **Bisheriger Text:** Der Berechnungsstand von A bleibt bei S1. Die wartende Aufgabe rechnet A mit derselben Regel,
  entfernt den Beitrag von U und beendet den Vermerk.
- **Neuer Text:** Für A steht S2 fest. Das Ergebnis der Aufgabe wird nach dem Vorrang ausgelassen, der Vermerk endet
  nicht. A bleibt unbestimmt, bis jemand bestätigt oder zufällig eine weitere Eingabe ändert. Alle verlieren die Rechte
  daraus, und jedes Verbot darauf trifft zu.

Niemand gewinnt dabei ein Recht. Statt der Aktivierung genügt in Schritt 3 jeder andere Auftrag mit S2 am Objekt, der A
mitrechnet. Der Grund für die neue Regel bleibt richtig: Ohne sie könnte ein älterer Auftrag nach einer geänderten Regel
den alten Wert schreiben. Es fehlt, wer den Vermerk danach mit dem neuen Stand beendet.

## Antworten auf die Prüffragen

1. **Berechnungsstand:** Mit [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) und
   [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) verträglich. Die Urheber der Aktivierung
   gehen nicht verloren: Die erste Berechnung trägt sie auch beim Zurückhalten am Vermerk ein, dort zählen sie bis zu
   einer geänderten Regel. Auch das Bestätigen prüft gegen sie. Ein fälliges Ergebnis kann aber ausbleiben (F-1).
2. **Portabler Zugang:** Die Pflicht folgt aus [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l):
   Der abgewiesene Wert gilt ohne Ausnahme für einen Datentyp als unbestimmt. Ohne den Zugang endete die Berechnung mit
   `POLICY_UNAVAILABLE`, und der alte Wert gab weiter Rechte.
   [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) verlangt die Pflicht nicht
   selbst, aber einen Vertrag mit Vertragsfällen für jeden Adapter; dazu passt sie. Nachgezählt: 10 + 10 + 6 + 2 + 4 =
   32 Operationen in fünf Teilen, jede genau einmal. Keine angenommene ADR widerspricht.
3. **Fremder Mandant:** `null` passt zu [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)
   (Fitness Function zu `PDS-CT-07`), SPEC-388 Nr. 7 b), `PDS-CT-07` und
   [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c). `PDS-CT-06` prüft die
   andere Operation `equalityForms`; dort ergeben beide Fälle gleich die leere Liste. Vorher widersprach Nr. 1 b)
   SPEC-388.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Unbestimmtes Ergebnis und überschrittene Grenze: Berechnungsstand | geprüft, ohne Befund; beide setzen `UndeterminedValue` |
| Älterer Auftrag ausgelassen: seine Beiträge | geprüft, ohne Befund; sie kommen nach SPEC-386 Nr. 9 a) (1) an den Vermerk |
| Name und Schnitt des fünften Teils nach SPEC-441 Nr. 10 | geprüft, ohne Befund |
| Reste des optionalen Zugangs und des alten Namens in der Spezifikation | geprüft, ohne Befund; allein die Historie vom 2026-12-13 nennt ihn |
| Referenz-Richtung und Historie-Zeilen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Sperre trifft den einzigen Auftrag, der den Zustand beendet

## Verdikt

**Merge-blockierend:** ja, allein wegen F-1 und damit allein für die Änderung an SPEC-004 j). Die Änderungen an SPEC-441
Nr. 6 mit `PERS-CT-25` und an SPEC-238 Nr. 1 b) sind ohne Befund.

**Übergabe:** F-1 geht an den Verfasser. Zu schließen sind Text und Prüffall gemeinsam; betroffen ist auch der Plan zu
slice-629, der das Warten der Aufgabe baut. Dieser Report ersetzt keine Verifikation.

---

# Letzte Nachschau zu F-1 — 2026-12-23

**Gegenstand:** `8bc59df70` auf `spec-vermerk` (nicht auf `main`), verglichen mit `90f37a536`, allein
`spec/specification.md`. Hergeleitet, nicht ausgeführt.

**F-1:** geschlossen. In Ablauf 1 lässt die Aufgabe mit S1 ihr Ergebnis aus und legt im selben Commit eine mit S2 an.
Diese rechnet A, entfernt den abgelösten Beitrag und beendet den Vermerk. `POL-E2E-059` (j) hält das; mit (k) ist auch
belegt, warum ein zurückgehaltenes Ergebnis den Berechnungsstand festhalten muss.

| Prüffrage | Ergebnis |
|---|---|
| Endlosschleife | Nein. Aktiviert wird allein ein Stand mit höherer `sequence` als jeder frühere (SPEC-041 f)). Die neue Aufgabe wird deshalb nur nach einer weiteren Aktivierung wieder ausgelassen. Jede ausgelassene legt höchstens eine an, und ohne Vermerk keine |
| Dauerhaft hängender Wert | Nein, solange der aktive Stand das Attribut führt. Die neue Aufgabe trägt die neue `version` und wartet selbst auf offene Zwischenwerte |
| Alter Wert durch älteren Auftrag | Nein. Sein Ergebnis wird ausgelassen, und er entfernt keinen Beitrag. Hat der neuere Stand A noch nicht gerechnet, gilt der Schreibpfad aus [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md), und bei geänderter Regel folgt der Auftrag der Aktivierung |
| Aktiver Stand führt das Attribut nicht | Vermerk und unbestimmter Wert bleiben. Es gibt keine Regel, also nichts zu berechnen und nichts zu bestätigen; wie in SPEC-998 Nr. 3 c). Führt ein späterer Stand das Attribut wieder ein, rechnet sein Auftrag es neu, und der Vermerk kann enden. Ein Recht entsteht bis dahin nicht |
| [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md), [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md), [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) | Verträglich. Der ausgelassene Auftrag schließt regulär ab, der neuere Stand behält Vorrang, und kein Beitrag geht verloren |

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-2 | LOW | Die ausgelassene Aufgabe erhöht die `version` des Vermerks, ohne einen Beitrag zu ändern. Der letzte Satz von (2) sagt, eine solche Berechnung schreibe den Vermerk nicht. Gemeint ist die Ausnahme in (1); am Ablauf ändert sich nichts. | SPEC-386 Nr. 9 a) (1) und (2) | `spec/specification.md` · „setzt, schreibt weder den Vermerk noch die Urhebermenge“ | nein | Allgemeiner Satz nennt neue Ausnahme nicht |

**Merge-blockierend:** nein. F-2 geht an den Verfasser.
