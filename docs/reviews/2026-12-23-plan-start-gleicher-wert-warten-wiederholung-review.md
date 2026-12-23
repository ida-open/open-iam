# Review-Report: Gleicher Wert am Vermerk, Warten, eine Wiederholung, Pläne (Zweig plan-start) — 2026-12-23

**Review-Art:** Design — Spezifikation gegen Lastenheft, übrige Spezifikation und angenommene ADRs; dazu Pläne gegen
die Spezifikation.

**Gegenstand:** `f191c60a1`, `71649b5b6`, `37f95806d` und `ffee623b0` auf `plan-start`, Basis `main` `e0a9353d2`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md),
  [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l)
- SPEC-004, SPEC-124, SPEC-128, SPEC-166, SPEC-236 bis SPEC-238, SPEC-382, SPEC-386, SPEC-401, SPEC-440, SPEC-441,
  SPEC-684, SPEC-1000
- Pläne zu slice-317 (Zweig `slice-317`, `68ead6fa1`), slice-625, slice-627, slice-628, slice-629, slice-642 und
  slice-650; `AGENTS.md`

Alle Abläufe sind aus Text und Code hergeleitet, keiner ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert `71649b5b6` | Ein nicht entscheidbarer Vergleich gilt als derselbe Wert, auch wenn der neue Wert ein anderer ist. Eine solche Änderung kommt nur über eine Berechnung an den Vermerk. Liegt die geführte Stelle gerade nicht auf dem Weg, entsteht kein Auftrag, der offene Eintrag entfällt, und der Urheber ist verloren (Ablauf 1). | [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) Nr. 2; SPEC-386 Nr. 8 e) und Nr. 9 a) Grundsatz | `spec/specification.md` · „an den Vermerk bringt ihn erst die Berechnung, die ihn liest“ | ja, durch einen Teilfall wie `POL-E2E-058` (g) mit pseudonymisiertem Attribut | Allgemeiner Satz trifft auf Sonderregel |
| F-2 | MEDIUM, blockiert nicht | Für das Ablösen mit `sameValue` und für das Warten auf die Aufgabe eines Vermerks nennt die Spezifikation keinen Pflichtfall; `PERS-CT-25` prüft allein die Speicherung. Prüfformen stehen nur in den Plänen (Tabelle unten). Fällt eine der Regeln später still aus, hält kein Szenario der Spezifikation sie. | Reviewer-Skill, Spec-Review Nr. 4 „Prüfbar“ | `spec/specification.md` · `POL-E2E-058`, SPEC-401 Nr. 4 a) (4) | ja, durch je einen Teilfall | Neue Zusage ohne Prüfform |
| F-3 | MEDIUM, blockiert nicht | Das Warten auf „auch eine jüngere“ Aufgabe schließt Aufgaben ein, die allein fremde Änderungen auslösen. Wer eine geführte Stelle schreiben darf, kann den eigenen Entzug aufschieben, solange er weiter schreibt (Ablauf 2). | [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 4 und „Warum im Zweifel entziehen“ | `spec/specification.md` · „auch eine jüngere, die an ihre Stelle trat“ | ja, durch eine Zelle in slice-627 | Warten ohne Ende durch fremde Handlung |
| F-4 | LOW, blockiert nicht | Woran der Schritt „eine Position, die diese Instanz geschrieben hat“ erkennt, steht nicht da. Bei `UPDATE_OBJECT` eines `APPLY_COMMAND` unter `ObjectChanged.v2` ist es die Versionsherkunft; für Schreibungen einer Activity fehlt die Angabe im gespeicherten Beleg. | SPEC-441 Nr. 4 f) (3), SPEC-401 Nr. 4 a) (4) | `ObjectProcessObjectCommands.kt` · `prepare(tx, context, …, persons, null)` in `execute` | ja, durch eine Zelle mit Activity | Kennzeichen ohne genannte Quelle |
| F-5 | LOW, blockiert nicht | Tritt der erste Konflikt der Pseudonymisierung im letzten erlaubten Durchlauf auf, sagt kein Satz ausdrücklich, welcher Code folgt. `TRANSACTION_MAX_ATTEMPTS` darf 1 sein, dann ist das der Regelfall. | SPEC-237 Nr. 4, SPEC-441 Nr. 2 e), SPEC-445 | `spec/specification.md` · „jeder Durchlauf zählt gegen dessen Höchstzahl“ | ja, durch einen Teil in O14 (slice-317) | Randform der Zählung nicht genannt |

### Ablauf 1 zu F-1

K vergleicht das pseudonymisierte Attribut S (`DETERMINISTIC`) eines über eine Relation gelesenen Objekts mit S der
eigenen Person. K trägt einen Vermerk, der S führt und an dem kein Beitrag `rejected` ist, etwa nach einer
überschrittenen Grenze. Der Schlüssel, unter dem der alte Wert von S gebildet ist, ist vernichtet.

1. C entfernt die Relation. S liegt nicht mehr auf dem Weg.
2. D setzt S auf den Klartext, den die eigene Identität trägt. Der Vergleich mit dem alten Wert ist nicht entscheidbar,
   also gilt `sameValue`. Die Transaktion trägt nichts in den Vermerk ein. Aus der Änderung entsteht kein Auftrag für K,
   und ohne Auftrag entfällt der offene Eintrag.
3. V, unbeteiligt, legt die Relation wieder an. Die Aufgabe des Vermerks rechnet K, der Vergleich ist jetzt wahr.
   Geprüft wird gegen die Urheber am Vermerk und V, nicht gegen D. Die Prüfung besteht, der Vermerk endet, und D erhält
   das Recht aus der eigenen Angabe.

Bei einem gewöhnlichen Attribut steht D nach Schritt 2 am Vermerk, und K bleibt unbestimmt (`POL-E2E-058` (g)). Die
hingenommenen Bedrohungen der ADR decken das nicht: Sie betreffen Stellen, die kein Vermerk führt.

Der Fall ist selten. Er verlangt einen vernichteten Schlüssel und zwei unbeteiligte Handlungen. Zu beheben ist er mit
einem Satz: Auch eine Änderung mit `sameValue` trägt ihren Beitrag sofort in jeden Vermerk ein, der die Stelle führt;
sie löst dort nur nichts ab. Dazu gehören ein Teilfall in `POL-E2E-058` und die Erwartung in N3 und N9 von slice-627.

### Ablauf 2 zu F-3

Ein Prozess schreibt S und beendet danach eine Rolle von U, wenn K „nein“ ergibt. K trägt einen Vermerk mit einem
Beitrag an S und führt auch E1. U darf E1 schreiben.

1. Der Schritt liest K und wartet auf die Aufgabe des Vermerks.
2. U ändert E1 fortlaufend. Jede Änderung erhöht die `version` des Vermerks und legt eine neue Aufgabe an.
3. Bei jedem Durchlauf des Schritts steht deshalb eine Aufgabe in `PENDING` oder `IN_PROGRESS`. Die Rolle bleibt,
   solange U weiterschreibt.

Es entsteht kein neues Recht. Jede Änderung steht im Audit, ab dem neunten Durchlauf (nach rund achteinhalb Minuten)
zählt der Zähler, und nach dem Ende der Änderungen wirkt der Entzug. Beim gewöhnlichen Auftrag gibt es das nicht:
Dort wartet der Schritt allein auf Aufträge aus der eigenen Schreibung, und deren Zahl ist begrenzt.

## Antworten auf die Prüffragen

1. **Eine Wiederholung (`f191c60a1`):** Ohne blockierenden Befund; slice-317 kann darauf bauen.
   - *Zählung:* Eindeutig. Der erste Konflikt dieser Art wiederholt, der zweite endet mit
     `PSEUDONYMIZATION_UNAVAILABLE`, gleich welche der drei Ursachen. Alles andere folgt SPEC-441 Nr. 2 e), das der
     engeren Regel den Vorrang gibt. Offen ist allein der Rand aus F-5. Ich lese ihn als `PERSISTENCE_UNAVAILABLE`:
     Die Wiederholung ist nicht gescheitert, sie fand nicht statt.
   - *Kennzeichen in `cause`:* Reicht ohne Port-Änderung. `TransactionFailed` nimmt schon heute eine Ursache auf. Alle
     drei Konflikte stellt das Framework selbst fest: an der Siegelzeile in `PseudonymSealBinding`, am Suchschlüssel in
     `PseudonymWriteForms` (Zweig `slice-317`) nach einer `StoreViolation` des Tresors, am Token künftig in `record`.
     `pseudonymOperation` und der Adapter reichen `TransactionFailed` unverändert weiter. `blf-security`,
     `blf-engine` und `blf-process` sehen alle `blf-model`.
   - *Deadlock:* Sperren sich zwei Transaktionen am Tresor gegenseitig, meldet der Adapter einen `CONFLICT` ohne
     Kennzeichen. Das ist nach dem neuen Satz richtig so.
2. **`sameValue` (`71649b5b6`):**
   - *Vereinigen:* Kein Urheber geht verloren, `rejected` bleibt. Bei gleicher `revision` ist der vereinigte Beitrag zu
     Recht eine echte Änderung, denn eine davon hat den Wert ersetzt.
   - *Ablösen und spät eintreffende ältere Änderung:* Kein Urheber geht verloren. Zu streng kann es werden: Sind zwei
     Beiträge mit `sameValue` schon vereinigt und trifft eine echte Änderung ein, die dazwischen lag, bleibt auch der
     frühere der beiden stehen. Das endet mit der nächsten echten Änderung.
   - *Nicht entscheidbar:* Auf dem Weg der Berechnung sicher, daneben F-1.
   - *Dauerhaft zu Unrecht:* Nein. Nach einem vernichteten Schlüssel löst das erste Neuschreiben noch nichts ab, ein
     zweites mit wieder anderem Wert schon, denn dann ist der Vergleich entscheidbar. Daneben bleibt das Bestätigen. Die
     Anwenderdokumentation sollte das nennen.
   - *Eigene ADR:* Nicht nötig. [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) verlangt
     „andere Werte“, [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) spricht von Änderungen
     und überlässt die Beiträge der Folgepflicht. Das Feld führt beides aus. Mit
     [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) ist es verträglich: Der abgewiesene Wert
     bleibt unbestimmt, bis jemand ihn bestätigt oder ersetzt.
3. **Warten auf den Vermerk:**
   - *Bestimmbar:* Für den Hauptfall ja. Die Version trägt `processWrite` mit `instanceId` und die geänderten
     Positionen; `ProcessVersionHistory` unterscheidet damit schon heute eigene und fremde Versionen.
     Nicht bestimmbar ist es für Schreibungen einer Activity (F-4). Dort wartet der Schritt nicht, wie bisher.
   - *Dauerhaft verzögert:* Quarantäne und überschrittene Grenze beenden das Warten; ein Ausfall der Policy hält es an,
     solange er dauert, sichtbar am Zähler. Gezielt geht es, solange jemand weiterschreibt (F-3).
   - *Grenze:* Die Standwahl gilt allein für `ObjectChanged.v2` und das auslösende Objekt. Ein Prozess mit anderem
     Auslöser oder mit K an einem verbundenen Objekt wartet weiterhin nicht und endet sichtbar mit `FAILED`.
4. **Sichtbarkeit:** Ohne Befund. Mit 2 s und Faktor 2 erreicht das Backoff vor dem Jitter im neunten Durchlauf die
   Höchstwartezeit; W6 in slice-642 rechnet ebenso. Die Code-Liste von SPEC-1000 ist vollständig:
   `PSEUDONYMIZATION_UNAVAILABLE` ist bei der Neuberechnung ein gezählter Versuch und endet in der Quarantäne, die einen
   eigenen Zähler hat. Zähler und Logeinträge nennen weder Werte noch Personen. `SPEC-1000` ist auf keinem der offenen
   Zweige anders vergeben.
5. **Pläne:** Ohne blockierenden Befund. Die Zellen geben den Text wieder; N3 und N9 folgen der Behebung von F-1.
   - *slice-642 vor slice-627:* Schlüssig. slice-642 liegt in `wave-004-kern`, slice-627 in der Welle, die erst nach
     deren Abschluss beginnt, und nennt slice-642 zusätzlich als Startbedingung.
   - *DoD:* Keine verlangt etwas, das erst ein späterer Slice baut. slice-642 nimmt die Aufgabe des Vermerks aus,
     slice-627 stellt in W2 die Zustände, die slice-629 erzeugt, und slice-650 lässt (d) und (e) als Szenario bei
     slice-636.

**Prüfformen der neuen Regeln (Klasse „Neue Zusage ohne Prüfform“, schon im vorigen Lauf):**

| Regel | Pflichtfall in der Spezifikation | Zelle im Plan |
|---|---|---|
| eine gemeinsame Wiederholung | `PSEUDO-E2E-024` (d), ein Konflikt | O14 (slice-317), P9, P14 bis P16 (slice-650) |
| `sameValue`: speichern | `PERS-CT-25` | V6 (slice-625) |
| `sameValue`: setzen, nicht ablösen, vereinigen | fehlt | N3, N9 (slice-627), A6, A7 (slice-628) |
| Warten auf die Aufgabe des Vermerks | fehlt | W1 bis W3 (slice-627) |
| beide Zähler und Logeinträge | fehlt, unkritisch | W6, W7 (slice-642), W1 (slice-629) |

## Was blockiert, was später genügt

| Punkt | Wann | Was |
|---|---|---|
| `f191c60a1` | kann sofort nach `main` | nichts; F-5 kann slice-317 als weiteren Teil in O14 aufnehmen |
| F-1 | vor dem Merge von `71649b5b6` | Satz zum sofortigen Eintragen, ein Teilfall, N3 und N9 |
| F-2 | vor dem Bau von slice-627 | je ein Teilfall zum Ablösen und zum Warten; der erste lässt sich mit F-1 verbinden |
| F-3 | vor dem Bau von slice-627 | Entscheidung: Verzögerung ausdrücklich hinnehmen oder das Warten auf fremd ausgelöste Aufgaben begrenzen |
| F-4 | vor dem Bau von slice-627 | Quelle nennen und Schreibungen einer Activity ausdrücklich ausnehmen |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel und Historie-Zeilen der drei neuen Einträge | geprüft, ohne Befund |
| SPEC-440 Nr. 2 d) gegen SPEC-386 Nr. 9 a) | geprüft, der frühere Widerspruch ist behoben |
| Bestand ohne `sameValue` | geprüft, ohne Befund; Beiträge gibt es erst ab slice-625, abgelöst wird erst ab slice-628 |
| slice-650: Schnitt gegen slice-317, slice-633, slice-636 und slice-641 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Allgemeiner Satz trifft auf Sonderregel · Neue Zusage ohne Prüfform · Warten ohne Ende
durch fremde Handlung · Kennzeichen ohne genannte Quelle · Randform der Zählung nicht genannt

## Verdikt

**Merge-blockierend:** ja, allein wegen F-1. `f191c60a1` und `ffee623b0` sind davon nicht betroffen.

**Übergabe:** F-1, F-2, F-4 und F-5 an den Verfasser, F-3 an den Architect. Dieser Report ersetzt keine Verifikation.

---

# Fix-Nachweis zu F-1, F-2, F-4 und F-5 — 2026-12-23

Eintrag des Verfassers (Architect), keine Nachschau. Hergeleitet, nicht ausgeführt.

| Punkt | Behebung |
|---|---|
| F-1 | SPEC-386 Nr. 9 a) (1) „Führen“: Auch eine Änderung mit `sameValue` trägt ihren Beitrag sofort in jeden Vermerk ein, der die Stelle führt, und löst dort nichts ab. `POL-E2E-058` (q) baut Ablauf 1 nach; rot, wenn der Beitrag erst nach einer Berechnung am Vermerk steht. N3 und N9 in slice-627 erwarten den Beitrag im Commit der Änderung |
| F-2 | Je Regel ein Pflichtfall, siehe Tabelle unten |
| F-4 | SPEC-441 Nr. 4 f) (3): `execute`, auch aus einer Activity, schreibt `processWrite` mit Instanz-, Schritt- und Befehlskennung und leerem `fields`. SPEC-401 Nr. 4 a) (4) „Warten“ erkennt daran und an `changedAttributeIds` die eigene Position. Grenze für Bestandsversionen ohne diese Angabe samt Folge steht dort. Zellen: O15 in slice-641, W1 und W3 in slice-627 |
| F-5 | SPEC-237 Nr. 4: Ein erster Konflikt im letzten erlaubten Durchlauf endet mit `PERSISTENCE_UNAVAILABLE`, bei `TRANSACTION_MAX_ATTEMPTS` 1 schon im einzigen. `PSEUDO-E2E-024` (h), zweiter Lauf; P17 in slice-650 |

F-3 ist offen; der Architect beantwortet die Frage, bevor etwas eingetragen wird. Kein neuer Fall setzt eine Antwort
voraus.

**Vollständigkeitsprobe:**

| Regel | Pflichtfall in der Spezifikation | Zelle im Plan |
|---|---|---|
| eine gemeinsame Wiederholung | `PSEUDO-E2E-024` (h), erster Lauf | P14, P15 (slice-650) |
| erster Konflikt im letzten Durchlauf | `PSEUDO-E2E-024` (h), zweiter Lauf | P17 (slice-650) |
| `sameValue`: speichern | `PERS-CT-25` | V6 (slice-625) |
| `sameValue`: setzen und sofort eintragen, auch nicht entscheidbar | `POL-E2E-058` (q) | N3, N9 (slice-627), Z1 (slice-628) |
| `sameValue`: nicht ablösen, vereinigen, abgelöst werden | `POL-E2E-058` (r) | A6, A7, Z1 (slice-628) |
| Warten auf die Aufgabe des Vermerks, samt Quarantäne und fremden Beiträgen | SPEC-401 Nr. 4 h), achtens | W1 bis W3 (slice-627) |
| eigene Position erkennen, auch aus einer Activity | SPEC-401 Nr. 4 h), achtens | O15 (slice-641), W1, W3 (slice-627) |
| `blf.process.step.deferred` mit `RECALCULATION_PENDING` | SPEC-401 Nr. 4 h), achtens | W6 (slice-642) |
| `blf.recalculation.deferred` | `POL-E2E-061` (h) | W7 (slice-642), W1 (slice-629) |

Nicht als Szenario, allein als Zelle: eine echte Änderung, die zwischen zwei vereinigten Beiträgen lag
und spät eintrifft (A7), und das Token (P16).

---

# Nachschau zu `1f2fe8d6b` — 2026-12-23

Einmalige Nachschau durch den Reviewer an Spezifikation und Plänen. Die Abläufe sind am Text hergeleitet, nicht
ausgeführt; Code gibt es dazu noch nicht.

| Punkt | Ergebnis | Begründung |
|---|---|---|
| F-1, Relation | behoben | D setzt S, während die Relation fehlt. Der Vermerk führt S, also steht D im selben Commit mit `sameValue` an S. Legt V die Relation wieder an, zählt die Prüfung D mit und hält den Wert zurück |
| F-1, Attribut | behoben | Nimmt eine Attributänderung statt der entfernten Relation S vom Weg, gilt dasselbe: SPEC-386 Nr. 9 a) (1) knüpft an die geführte Stelle an, nicht an den Weg. Eine Stelle, die kein Vermerk führt, bleibt die hingenommene Grenze aus [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) |
| F-1, Prüfform | passt | `POL-E2E-058` (q) lässt erst nach dem Wiederanlegen rechnen; die Mutation „`sameValue` steht erst nach einer Berechnung am Vermerk“ wird dadurch rot. (r) deckt Nichtablösen und Vereinigen. N3 und N9 erwarten den Beitrag im Commit, N9 auch ohne Weg |
| F-4 | behoben | `processWrite` mit leerem `fields` nennt allein die schreibende Instanz. Damit ist „fremd“ in SPEC-401 Nr. 4 a) (5) auch für Schreibungen einer Activity entscheidbar; deren eigene Regel (Eingänge, sonst g)) gilt unverändert. [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) lässt den Feldbeleg unverändert, und das bleibt so. Bestand ohne die Angabe wartet nicht und kann mit `FAILED` enden, ohne ein Recht zu geben |
| F-2 | behoben | Jede der nachgetragenen Regeln hat einen Pflichtfall und eine Zelle |
| F-5 | behoben | `PERSISTENCE_UNAVAILABLE` ist festgelegt, `PSEUDO-E2E-024` (h) belegt es im zweiten Lauf |
| F-3 | offen beim Architect | blockiert den Merge nicht |

**Hinweis für den Bau von slice-641, kein Finding:** Der heutige Leser `ProcessVersionHistory` behandelt eine eigene
Version ohne passende Feldbelege als fehlende Herkunft. Schreiber und Leser ändern sich deshalb gemeinsam; O15 verlangt
das mit der Mutation „leeres `fields` gilt als Feldbeleg oder als fehlende Herkunft“.

Neue Befunde: keine.

**Verdikt der Nachschau:** merge-reif.
