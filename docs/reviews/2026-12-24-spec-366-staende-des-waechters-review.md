# Review-Report: SPEC-366 — Stände des Wächters

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-561-stands-r1.patch` (SHA-256 `00f8e521…`), vierter der Reihe auf `a50212474`; Bau in slice-561
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-24

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Patch, Begründung des Verfassers, Ausgangsbefunde F-4 und F-5 des Plan-Reviews zu slice-561.
- SPEC-401 Nr. 1 bis 3, SPEC-402 Nr. 7 bis 9, SPEC-386 Nr. 6, SPEC-424 Nr. 2, SPEC-365 Nr. 4, SPEC-356 Nr. 7,
  SPEC-348 Nr. 11, SPEC-440 Nr. 5, SPEC-441 Nr. 2 und Nr. 4 g), SPEC-461 Nr. 3, SEC-53.
- [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md), Entscheidung.
- Code: `Mutation.kt`, `ObjectMutationHooks.kt`, `ObjectProcessRelationCommands.kt`, `IdentityMutationGuard.kt`,
  Fundstellen in `ObjectProcessObjectCommands.kt` und `PostgresUnitOfWork.kt`.

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Alle Aussagen folgen aus dem Lesen. Gefahren ist
allein d-check auf dem gepatchten Stand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | `stands` erhält `change`, und das nennt allein Geändertes. Bei einem Befehl auf eine bestehende Beziehung ist es leer; der Wächter kann die Angebotslage der Art nicht nennen. Ebenso fehlt ein genanntes Attribut mit gleichem Wert, dessen Schutzlage zählt. | [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3; SPEC-402 Nr. 7 f) | SPEC-366 Nr. 1 a) | ja, Fall unten | Eingang trägt die geforderte Angabe nicht |
| F-2 | MEDIUM | Die Stände der Validierungen kommen erst nach dem Wächter hinzu. Seine Prüfung auf die eigene Person sieht deren Urheber nicht. Bestand schon vor dem Patch. | SPEC-402 Nr. 7 e) und f); SPEC-424 Nr. 2 a) | SPEC-440 Nr. 5 i) und j) | ja | Prüfung vor vollständigen Urhebern |
| F-3 | LOW | Die zweite Lesung vergleicht „einen Eintrag“; `unknown` ist ein eigenes Merkmal der Menge. | SPEC-402 Nr. 7 i) | SPEC-366 Nr. 1 a) | ja | Randform ungenannt |

### F-1: Wirkung und Wortlaut

U schlägt das Löschen des Angebots der Art R vor, A gibt frei. Ein Prozess aus Vs Ereignis verlangt eine Beziehung der
Art R, die schon besteht. Der Befehl endet mit `NO_EFFECT` und vereinigt seine Urheber trotzdem in die Kantenmenge
(SPEC-402 Nr. 7 b)). U gehört nach SPEC-402 Nr. 7 f) dazu, fehlt aber, weil `change` keine Relation nennt
(`RelationPlan.mutation`). Ein späterer Schritt, der die Kantenmenge zu Gunsten von U liest, weist U nicht ab. Die
Begründung des Verfassers nennt die Lücke und gibt sie an einen späteren Teil weiter; sie liegt aber im Vertrag, den
dieser Patch festlegt.

In SPEC-366 Nr. 1 a) nach „auch wenn dort nichts besteht.“ einfügen:

> `change` nennt dafür neben den Änderungen, was der Befehl zu schreiben verlangt, auch wenn es gleich bleibt: je
> Objekt die genannten Attribute und jede Relation, die er anzulegen oder zu entfernen verlangt, mit Art, Quelle und
> Ziel. `check` prüft diese Angaben nicht als Änderung.

In SEC-53 (q) nach „derselbe Aufbau mit einem Befehl ohne Änderung;“ einfügen:

> `CREATE_RELATION` für eine bestehende Beziehung und `UPDATE_OBJECT` mit einem gleich bleibenden neben einem
> geänderten Attribut, je mit einem Wächter, der den Stand der verlangten Relationsart bzw. des gleich bleibenden
> Attributs nennt und in dessen Menge U steht;

und in der Erwartung zu (q) nach „„Lesung nur bei Änderung“;“:

> die Kantenmenge bzw. die Position enthält danach U, rot unter „`stands` erhält allein die Änderungen“;

### F-2: Wortlaut für einen Folge-Slice

U ändert ein Attribut, das eine Validierung liest. Ein Prozess aus Vs Ereignis legt für U eine Beziehung einer
angebotenen Art ohne `approvalRequired` an. Die Zugriffsschranke läuft vor der Lesung der Validierungen und kennt U
nicht. Die spätere Prüfung auf eigene Vorteile erfasst U nur, wenn die Beziehung im aktiven Modell ein Recht gibt; die
Schranke gilt aber für jedes Angebot. Für die Stände der Policy-Frage gilt dieselbe Reihenfolge-Frage, die der
Verfasser schon nennt. Vorschlag für SPEC-366 Nr. 1 a), nach dem Satz zur Vereinigung:

> Vor dem ersten `check` stehen auch die Mengen fest, die der Befehl sonst nach SPEC-402 Nr. 7 f) liest, darunter die
> der Validierungen, die er auswertet, und die der Entscheidung der Policy.

Das ändert die Reihenfolge im bestehenden Code und gehört deshalb vor den Bau der Zugriffsschranke, nicht zwingend in
diesen Patch.

### F-3: Wortlaut

> Trägt eine dann einen Eintrag oder `unknown`, das die erste Lesung nicht trug, endet der Versuch …

## Antworten auf die Fragen

- **Angelegtes Objekt:** kein Schlupfloch. `CREATE_OBJECT` legt keine Beziehungen an (SPEC-401 Nr. 1). Ausgenommen sind
  allein Positionen, Kantenmengen, Zuweisungs- und Verknüpfungslagen dieses Objekts; Angebots- und Schutzlage zählen
  weiter.
- **`NO_EFFECT`:** Lücke nach F-1.
- **Leere Liste:** Ein falsch leerer Wächter bleibt unerkannt. Das ist als Grenze ausgewiesen; die Pflichtangabe ist
  besser als eine Voreinstellung.
- **Mehrere Befehle in einem Schritt:** richtig. Ein vom ersten Befehl angelegtes Objekt hat für den zweiten schon
  Träger mit den Urhebern der Anlage, und die Transaktion liest eigene Schreibungen.
- **`REPEATABLE READ`:** richtig. Die zweite Lesung sieht dort nichts Neues, aber auch der Wächter liest seinen Wert im
  selben Lesebild; Wert und Menge passen zusammen. Unter `READ COMMITTED` schließt die zweite Lesung das Fenster.
- **Dauerhaft `CONFLICT`:** nein. Der Befehl schreibt erst nach dem letzten `check`, löst den Vergleich also nicht
  selbst aus. Eine Wiederholung liest den neuen Eintrag schon beim ersten Mal.
- **Dauerhaft `CAUSES_MISSING`:** nur für Stände der Einrichtung, wie in SPEC-402 Nr. 7 k) beschrieben. Den Fall der
  Anlage einer Identität beseitigt der neue Satz.
- **Widersprüche:** SPEC-401, 386, 440 Nr. 5 d), 365 und 348 Nr. 11: keiner durch den Patch. SPEC-402 Nr. 7 f) und
  SPEC-424 Nr. 2: F-1.
- **Nur Prozessbefehle:** richtig. Direkte Änderungen tragen allein ihre eigenen `causes` (SPEC-402 Nr. 7 c) (1)), beim
  Zurückschreiben gehen die Eingangsmengen nicht in die Prüfung ein (c) (2)).
- **ADR:** keine nötig.
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) Nr. 3 und 4
  entscheidet, dass diese Stände zählen; der Patch legt die Vertragsform
  fest und lockert nichts.

## Negativbefunde

- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- Alle vier Patches lassen sich nacheinander anwenden; d-check meldet 0 Befunde.
- `stands` ohne `tx` in der Signatur ist richtig: SPEC-441 Nr. 2 b) lässt den Parameter in diesen Signaturen aus.
- Sperrreihenfolge: Die Lesungen nehmen keine neue Sperre.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Eingang trägt die geforderte Angabe nicht; Prüfung vor vollständigen Urhebern; Randform ungenannt.

## Verdikt

**Nicht frei** wegen F-1. Mit den Sätzen zu F-1 wörtlich eingesetzt ist der Patch frei, ohne weitere Nachschau. F-2 und
F-3 blockieren nicht.

## Übergabe

F-1 und F-3 an den Verfasser der Spec-Änderung. F-2 an den Architect, zu klären vor dem Bau der Zugriffsschranke.

## Nachtrag: Nachschau zu r2

**Gegenstand:** `s-561-stands-r2.patch` (SHA-256 `f269b1a1…`), vierter der Reihe auf `a50212474`; geprüft ist allein der
Unterschied zu r1, dazu die Zellen L10 und L12 bis L14 in `s-561-planwortlaute-r2.md`.

- **F-1 behoben:** Der Satz zu `change` steht wörtlich in SPEC-366 Nr. 1 a), Fall und Erwartung stehen in SEC-53 (q).
- **F-3 behoben:** „einen Eintrag oder `unknown`“ steht wörtlich, mit eigenem Fall in SEC-53 (q).
- **F-2 behoben, im selben Patch:** Die Mengen der Validierungen und der Policy-Entscheidung stehen vor den Wächtern
  fest, SPEC-402 Nr. 7 f) sagt dasselbe.
  - Zyklenfrei: Welche Stände Validierung und Policy-Bedingung lesen, folgt aus dem Befehl und den aktiven Regeln, nicht
    aus den Handelnden und nicht aus dem Ergebnis der Wächter.
  - SPEC-440 Nr. 5: verträglich. Die Policy wird schon in e) gefragt. Vorgezogen ist das Lesen der Validierungen; ihr
    Ergebnis bleibt in j).
  - SPEC-461 Nr. 3 a) und b): verträglich. Ohne Änderung wertet der Befehl keine Validierung aus („die er auswertet“),
    und das Ergebnis folgt weiter auf die Eindeutigkeit.
  - SPEC-401 Nr. 4 d): verträglich. Der Vorrang zwischen Validierung und eigenem Vorteil bleibt unberührt, weil beide
    nach den Wächtern gelten.
  - Trägt eine Validierungsmenge `unknown`, endet der Befehl nun vor den Wächtern mit `CAUSES_MISSING`. Das folgt
    SPEC-402 Nr. 8.
- **Zellen:** L10 deckt den Eintrag und `unknown`, L12 und L13 decken das gleich bleibend Verlangte, L14 die Mengen der
  Validierungen. Der Anteil der Policy ist im Plan ausdrücklich einem späteren Vorhaben zugewiesen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | LOW | L14 prüft die erfüllte und die verletzte Validierung, nicht den Fehler ihrer Auswertung, der ebenfalls erst nach den Wächtern gilt. | SPEC-366 Nr. 1 a) | Planwortlaut §3, L14 | ja | Randform ungenannt |

Wortlaut zu F-4, in L14 die Lage um „c) endet mit einem Fehler der Auswertung“ ergänzen und die Erwartung fassen als:

> Code des Wächters in a) bis c); ohne diesen Wächter in b) `VALIDATION_RULE_REJECTED`, in c) der Fehler der Auswertung

**Verdikt zu r2: frei.** F-4 blockiert nicht. d-check auf dem gepatchten Stand: 0 Befunde. Nicht gefahren sind
`make gates`, Tests und Mutationen.
