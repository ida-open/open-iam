# Review-Report: slice-315 — 2026-12-22 (Nachschau R4 zu ADR-0157 und Spezifikation) <!-- d-check:ignore -->

**Review-Art:** gezielte unabhängige Nachschau des ADR-/Spec-/Plan-Entwurfs (MR-005, Modul 10).

**Gegenstand:** ADR-0157 Proposed, Entwurf R4 auf `98da58ea5`. <!-- d-check:ignore -->
Patch `315-adr0157-r4.patch`, SHA-256 `1852da9309bb66d3cff50ef1e6a2e5219ee0db075046b24f32dcd7fb25171987`
(nachgerechnet).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** Claude Opus 5.6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- [R3-Bericht](2026-12-22-slice-315-adr-0157-spec-r3-nachschau.md) (R3-1 bis R3-5), `r3-r4.diff`, Übergabe des
  Verfassers mit Matrix (als Behauptung gelesen).
- Entscheidung des Operators vom 2026-12-22, wie im Auftrag wiedergegeben: „Änderungen und neue Rechte an verwalteten
  Konten warten, solange nicht feststeht, ob eine Ausnehmung greift; Entzüge laufen.“
- Lastenheft [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) und p) samt
  „Negative (Rechtegrenze)“,
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b) samt
  Kriterien.
- Spezifikation mit angewandtem R4: SPEC-119 Nr. 3, SPEC-137 Nr. 11, SPEC-139, SPEC-363 Nr. 3 und 7, SPEC-364 Nr. 5 bis
  8, SPEC-365 Nr. 2, SPEC-366 Nr. 11, SPEC-367 (`BES-E2E-007`), SPEC-450 Nr. 1, 2, 5 bis 8. Dazu die Basis von SPEC-364
  Nr. 5 und SPEC-365 Nr. 2.
- Pläne slice-315 (§2, §3) und slice-510, soweit R4 sie ändert.
- Code der geschlossenen Codemenge: `OrderWriter.kt` in `open-iam-provisioning`.
- `AGENTS.md` (Hard Rules).
- Suchausdrücke: `MATCH_VALUE_UNDETERMINED`, `exemptionUnresolved`, `BINDING_VIOLATION` (Stellen, die die Codemenge
  aufzählen), `failureReason`, `UNAVAILABLE`, `Ausnehmung`.
- Keine Gates, keine Testläufe. Der Patch wurde nur in einer Wegwerfkopie angewandt.

---

## Ausgang der R3-Findings

| [R3](2026-12-22-slice-315-adr-0157-spec-r3-nachschau.md) | Ausgang | Fundstelle |
|---|---|---|
| R3-1 HIGH (Wert-Treffer sperrt Entzüge) | **behoben** | SPEC-364 Nr. 5 a) trennt den Treffer über die Kennung vom Treffer allein über den Abgleichswert. SPEC-365 Nr. 2 g): Entzug bei `trifft` allein über den Abgleichswert „wird ausgeführt (h))“, über die Kennung a). SPEC-137 Nr. 11 d) ist angeglichen. Zellen A-4, A-5, A-7. |
| R3-2 MEDIUM (`matchValueUndetermined` ohne Anzeichen) | **behoben für die gemeldete Ursache** | Eigener Code `MATCH_VALUE_UNDETERMINED` in SPEC-139, eigene Zeile in SPEC-364 Nr. 8, Zelle A-8. Die Klasse besteht für `UNAVAILABLE` fort (R4-1). |
| R3-3 MEDIUM (alle Konten `AMBIGUOUS`) | **behoben** | SPEC-363 Nr. 7: „allein statt `ASSIGNABLE` steht `AMBIGUOUS`“; `exemptionUnresolved` weist die Einstufung als vorläufig aus. |
| R3-4 LOW (Tabellenzeilen ohne Fall) | **behoben** | A-2 (Attribut, Aktivieren), A-3 (bestätigte Zuordnung), A-11 (Ausgang e)). |
| R3-5 INFO (Grenze nur in der ADR) | **behoben** | SPEC-365 Nr. 2 f) (2) nennt beide Grenzen. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R4-1 | MEDIUM | Liefert `matchKey` `UNAVAILABLE`, führt der genannte Ausweg nicht zum Ziel oder fehlt. Bei dauerhaftem `OPERATION_UNSUPPORTED` ist `matchVerifiable` falsch, und SPEC-364 Nr. 8 a) rät zum neuen Ausnehmen; ein neuer Suchwert setzt aber die bekannte Vergleichskennung voraus, und welchen Fehler `exempt` dann liefert, steht nirgends. Für `MAPPING_VIOLATION` und einen vorübergehenden Fehler aus `matchKey` gibt es keine passende Zeile. | SPEC-364 Nr. 5 und Nr. 8; SPEC-450 Nr. 1; Klasse aus R3-2 | `spec/specification.md`, SPEC-364 Nr. 5: „Ein neu erzeugter MATCH-Suchwert setzt die bekannte Vergleichskennung voraus“ | nein | Fehlerausgang ohne benannten Ausweg |
| R4-2 | MEDIUM | Die ADR stützt die Sperre beim Wert-Treffer darauf, es stehe nicht fest, ob die Ausnehmung diesem Konto gilt. Nach SPEC-365 Nr. 2 f) (2) ist die Kennung in diesem Fall aber für jede Ausnehmung verneint. Der Satz steht im Absatz der Operatorentscheidung und nennt weder die Ableitung noch den Preis des Auswegs. | SPEC-365 Nr. 2 f) (2); Entscheidung des Operators vom 2026-12-22 | ADR-0157, „Der Rest wartet“: „Auch dort steht nicht fest, dass die Ausnehmung diesem Konto gilt“ | nein | Abgeleitete Regel als entschieden dargestellt | <!-- d-check:ignore (ADR liegt in diesem Stand nicht vor) -->
| R4-3 | MEDIUM | Der Code führt die geschlossene Menge der Ursachencodes selbst und ersetzt einen unbekannten im Audit durch `OPERATION_REJECTED`. Der Plan nennt diese Menge nicht als Änderung, und A-8 prüft allein den Auftrag. | SPEC-139 (Audit-Ergebnis folgt allein dem `reasonCode`) | `OrderWriter.kt`, `PERMANENT` und `reasonCode(order)`; Plan slice-315 §3, Zelle A-8 | nein | Geschlossene Menge an zweiter Stelle nicht nachgezogen |
| R4-4 | LOW | Der Patch ändert die Spezifikation an vielen Stellen, führt aber keine Zeile in ihrer Historie. Das galt schon für R3 und wurde dort nicht gemeldet. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `spec/specification.md`, Historie | nein | Historie nicht fortgeschrieben |
| R4-5 | INFO | Sechs Felder der Matrix haben keine eigene Zelle. Am ehesten fehlt „Übernahme, Abgleichswert nicht bestimmbar“, weil dort eine falsche Wertung ein fremdes Konto übernähme. | Reviewer-Skill, „Tragende Stelle ohne Fall“ | Plan slice-315 §3; Matrix der Übergabe | nein | Tabellenzeile ohne Fall |

**Failure-Szenario R4-1:** Nach einem Release kann der Connector die Vergleichsregel eines Zielfelds nicht mehr belegen.
Anlagen und Änderungen enden mit `OPERATION_UNSUPPORTED`, `exemptions` zeigt `matchVerifiable` falsch. Der Betreiber
folgt Nr. 8 a) und nimmt neu aus; das gelingt nicht. Es bleibt allein das Aufheben, also der Verlust des Schutzes.
Die Klasse ist die von R3-2. Verlangt ist ihre vollständige Abdeckung: jede Zeile der Fehlertabelle in SPEC-364 Nr. 5 c)
gegen ein Anzeichen und einen gangbaren Ausweg, auch für `exempt` selbst.

**Failure-Szenario R4-2:** Der Operator nimmt die ADR an und geht davon aus, dass jede Wartezeit mit einer Klärung
endet. Beim Wert-Treffer gibt es nichts zu klären: Das verwaltete Konto erhält keine Änderung und kein neues Recht, bis
jemand die Ausnehmung des anderen Kontos aufhebt. Nimmt er das andere Konto danach wieder aus, beginnt es von vorn.

**Failure-Szenario R4-3:** Eine Änderung endet mit `MATCH_VALUE_UNDETERMINED`. Der Auftrag trägt den Code, das
Audit-Ereignis nennt `OPERATION_REJECTED`. Alle Zellen A-1 bis A-16 bleiben grün.

## Antworten auf die Prüfaufträge

**1. Entzüge beim Wert-Treffer: ja, und die Kennung bleibt geschützt.** SPEC-365 Nr. 2 g) führt alle vier Entzüge aus;
A-7 prüft jeden einzeln. Der Treffer über die Kennung verweist auf a), also „`SCOPE_VIOLATION` ohne Schreiben“ (A-5).
Fehlt der Schlüssel zum Vergleich der Kennung, wartet auch der Entzug (A-6), selbst neben einem Wert-Treffer.

**2. Sperre des Rests beim Wert-Treffer: von Variante A nicht gedeckt, eigene Bestätigung nötig.**

- Der vorgelegte Satz gilt, „solange nicht feststeht, ob eine Ausnehmung greift“. Hier ist die Prüfung abgeschlossen
  und die Kennung verneint (R4-2).
- Die Basis sperrte den Fall schon: „Ausgenommen ist ein Konto, dessen `externalId` oder Abgleichswert dem Suchwert
  gleicht“ (SPEC-364 Nr. 5), geprüft „vor jedem schreibenden Aufruf“ (SPEC-365 Nr. 2). R4 lockert allein die Entzüge und
  führt keine neue Sperre ein.
- Das Lastenheft verlangt weder das Sperren noch das Ausführen. Deshalb blockiert der Punkt nicht als Widerspruch.
- Der Preis steht in SPEC-364 Nr. 8: „das Konto, für das sie entstand, ist danach nicht mehr ausgenommen“. Gemildert
  ist er, solange die Identität ihr verwaltetes Konto hat: Das andere Konto wird dann nicht selbsttätig übernommen, und
  der Bericht stuft es als `AMBIGUOUS` ein, nicht als zuordenbar (SPEC-363 Nr. 7).

**3. j) gegen p): Die Lesart trägt.** Der Satz in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)
j) führt mit Doppelpunkt aus, dass ein ausgenommenes Konto „nicht über die Erstübernahme verwaltet“ wird. Auch wörtlich
auf jeden Auftrag bezogen entsteht kein Widerspruch: Nach „Negative (Rechtegrenze)“ sind dann „allein zugleich verlangte
zulässige Entzüge … ausgeführt (p))“. Der Ausgang von R4, Entzug ausgeführt und Rest `SCOPE_VIOLATION`, erfüllt beide
Lesarten. Die Begründung der Übergabe, wörtlich widerspräche j) dem p), ist zu stark; am Ergebnis ändert das nichts.

**4. Neuer Code und neues Feld.**

- Offenlegung: kein Befund. Beide nennen keinen Wert. `exemptionId` an einem `MANAGED` verrät, dass ein anderes Konto
  denselben Abgleichswert trägt; der Leser braucht `inventory.read` und darf damit auch `exemptions` lesen.
- Codemengen: In der Spezifikation ist SPEC-139 in Liste und Tabelle nachgezogen, `docs/user/ziele-und-quellen.md` steht
  im Plan. Die Menge im Code fehlt dort (R4-3).
- Vertragsfälle: `TGT-CT-16` (Angabe am Treffer), `TGT-CT-17` (Fehler mit dem Code) und `BES-E2E-007` passen zueinander.

**5. Matrix: vollständig in den Ausgängen.** Jedes Feld folgt aus SPEC-365 Nr. 2. Die Felder ohne eigene Zelle sind
vertretbar, weil dieselbe Funktion entscheidet und A-3, A-6, A-8 und A-16 ihre falschen Wertungen treffen (R4-5).

**6. Grenze nach Restore: vertretbar, aber weiter als in R3 und vom Operator zu bestätigen.**

- [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) sagt:
  „die nach der Sicherung angelegte Ausnehmung gilt weiter“. Sie gilt auch in R4 weiter, erkennt das Konto unter seiner
  neuen Kennung aber nicht sicher.
- Der wiederhergestellte Stand führt das Konto als verwaltet. Ein gleicher Abgleichswert unterscheidet es nicht von
  einem zweiten Konto, und dort verlangt p) den Entzug. Beides zugleich ist ohne weitere Angabe nicht erfüllbar.
- Der Fall braucht dreierlei: Ausnehmen nach der Sicherung, neue Kennung im Ziel und Restore. Wo das Paar eine
  `stableId` führt, muss auch sie passen (SPEC-365 Nr. 2 f) (1)). Folge kann auch ein Löschen sein. Änderungen und neue
  Rechte bleiben gesperrt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-365 Nr. 2 a), b), g), h) untereinander und gegen SPEC-137 Nr. 11 c) und d) | geprüft, ohne Befund |
| SPEC-364 Nr. 5 c), Rang mehrerer Ursachen | geprüft, ohne Befund |
| SPEC-363 Nr. 7, Reihenfolge der Einstufung, `exemptionId` und `exemptionUnresolved` | geprüft, ohne Befund |
| SPEC-450 Nr. 2 g) (1) gegen SPEC-365 Nr. 2 (verschwundenes Konto, A-15) | geprüft, ohne Befund |
| SPEC-119 Nr. 3 c) und f): Verwerfen und Neustellen als Ausweg | geprüft, ohne Befund |
| `Schärft:` der ADR gegen die geänderten Abschnitte | geprüft, ohne Befund |
| Decken-Regel in `spec/specification.md` | geprüft, ohne Befund: keine ADR, kein Slice und keine Welle in den hinzugefügten Zeilen |
| Plan slice-510 | geprüft, ohne Befund: gegenüber der Basis nur ergänzt, kein Wort entfallen |
| Lastenheft, `spec/architecture.md` | vom Patch nicht geändert |
| Anwendbarkeit des Patches | auf `98da58ea5` ohne Befund, auch ohne Leerraumfehler |
| Unveränderte Teile aus R1 bis R3, übriger Code | nicht erneut geprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Fehlerausgang ohne benannten Ausweg · Abgeleitete Regel als entschieden dargestellt ·
Geschlossene Menge an zweiter Stelle nicht nachgezogen · Historie nicht fortgeschrieben · Tabellenzeile ohne Fall

## Verdikt

**Freigabe-blockierend:** nein. R3-1 bis R3-5 sind im gemeldeten Umfang behoben; ein Widerspruch zu Lastenheft oder
angenommener ADR, ein Verstoß gegen die Decken-Regel oder eine Zusage ohne Prüfform wurde nicht gefunden.

**Übergabe:** an den Architect mit R4-1, R4-2 und R4-4, an den Planner mit R4-3 und R4-5. Vor der Annahme der ADR
bestätigt der Operator zwei Punkte, die seine Entscheidung vom 2026-12-22 nicht umfasst: die Sperre des Rests beim
Wert-Treffer (Antwort 2) und die erweiterte Grenze nach einem Restore (Antwort 6).
