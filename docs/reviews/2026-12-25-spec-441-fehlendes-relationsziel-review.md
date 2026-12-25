# Review-Report: SPEC-441 — Relation ohne Ende

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-434-fremde-zeile.patch` (SHA-256 `07674ba6…`) gegen `574a861b2`; Bau in slice-434
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Patch, Begründung mit Planwortlaut, Befund F-1 des Plan-Reviews zu slice-434.
- SPEC-441 Nr. 1, 2 und 4 c), SPEC-300 Nr. 5 und 6, SPEC-461 Nr. 6, SPEC-440 Nr. 4, SPEC-383 Nr. 3, SPEC-385 Nr. 6 und
  10, SPEC-382 Nr. 1 b) und 7, SPEC-386 Nr. 4 bis 6, SPEC-388 Nr. 1 b) und 7, SPEC-125 a) bis g), SPEC-126.
- Code: `RelationExpressionReads.kt`, `ModelPath.kt`, `MutationReadView.kt`, `PostgresUnitOfWork.kt`.

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Alle Aussagen folgen aus dem Lesen. Gefahren ist
allein d-check auf dem gepatchten Stand.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der letzte Satz grenzt allein `getRelation` und `listRelations` aus. Für das Anlegen und Entfernen einer Relation gilt bei fehlendem Ziel schon `RELATION_INVALID`; nach b) wäre es zugleich `CONFLICT`. Beim Auflisten sagt SPEC-440 Nr. 4 c) nur, was bei einem nicht lesbaren Ende gilt; bei einem fehlenden entscheidet nach SPEC-126 die Policy auf Typebene, der Eintrag erschiene also. | SPEC-383 Nr. 3; SPEC-440 Nr. 4 c) und Nr. 5 e); SPEC-126 | SPEC-441 Nr. 1 b), letzter Satz | ja | Zwei Reaktionen für einen Fall |
| F-2 | LOW | Der Text sagt nicht, warum die Prüfung auf Vorteile nicht wiederholt. | SPEC-385 Nr. 10; SPEC-386 Nr. 6 | SPEC-441 Nr. 1 b) | nein | Grund fehlt |

### F-1: Wortlaut

Den letzten Satz ersetzen:

> Für `getRelation` und `listRelations` gilt SPEC-440 Nr. 4 c); ein fehlendes Ende ist dort nicht lesbar. Legt ein
> Aufruf eine Relation an oder entfernt er sie, gelten für deren eigene Enden SPEC-383 Nr. 3 und SPEC-402 Nr. 7 f).

### F-2: Wortlaut

Nach „`POLICY_UNAVAILABLE` wie nach a)“ ergänzen:

> : Eine Entscheidung liest aus einem Lesestand (SPEC-385 Nr. 10), und während einer Prüfung auf Vorteile hält der
> Rechtezähler jede Transaktion auf, die eine ihrer Relationen entfernt (SPEC-386 Nr. 6)

## Antworten auf die Fragen

- **Blockiert ein regulärer Zustand dauerhaft?** Nein. Ein Objekt lässt sich erst löschen, wenn keine Relation es mehr
  führt (SPEC-441 Nr. 4 c)). Das gilt auch beim Löschen mit Teilnehmer und beim Anwenden des Löschprotokolls: Beide
  entfernen die Relationen vor dem Objekt in derselben Transaktion. Ein neuer Versuch sieht beides nicht mehr.
- **Löschen selbst:** nicht betroffen. Der Vergleich vorher und nachher nennt entfernte Objekte und Relationen
  gemeinsam; im Nachher fehlen beide.
- **Entzüge:** Regulär kommt höchstens eine Wiederholung hinzu. Dauerhaft scheitern sie allein bei einem Bestand, der
  SPEC-441 Nr. 4 c) verletzt, und nur, wenn die Auswertung diesen Pfad liest. Ein Prozessschritt wiederholt bei
  `POLICY_UNAVAILABLE` ohne Höchstzahl, bei `PERSISTENCE_UNAVAILABLE` nach seiner Regel für Ausfälle. Das ist sichtbar
  und besser als eine still falsche Entscheidung.
- **Restore:** kein Widerspruch. SPEC-125 g) (4) entfernt jede Relation des gelöschten Objekts.
- **Vorteilsprüfung ohne Wiederholung:** richtig. Unter dem Rechtezähler entsteht die Lücke regulär nicht; sie zeigt
  dort einen Verstoß. Der Grund sollte im Text stehen (F-2).
- **Nicht lesbares Ziel:** bleibt davon getrennt. Es wird ausgelassen und setzt gegebenenfalls `restrictedToReadable`;
  b) betrifft allein, was der Speicher nicht liefert.
- **Lesungen ohne Schreibwirkung:** ja, die Regel gilt auch dort, etwa für `evaluate` und die Vorschau. SPEC-441
  Nr. 2 e) gilt für jeden Anwendungsfall. Ausgenommen sind allein `getRelation` und `listRelations`.
- **Neuberechnung:** verträglich; der Auftrag scheitert wie bei einem Konflikt und wird wiederholt.
- **Wege des Berechtigungsmodells:** `ModelPath` folgt Kennungen und liest Zwischenobjekte nicht. b) verlangt das auch
  nicht: Es greift nur, wo der Speicher zu einem gelesenen Objekt nichts liefert, und ein Verbot über den Weg wirkt
  weiter. R10 für `ModelPath` sollte deshalb allein Enden prüfen, deren Attribute eine Bedingung liest.
- **ADR:** keine nötig.

## Negativbefunde

- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- SPEC-300 Nr. 5 und SPEC-461 Nr. 6 verweisen richtig; ein nicht gelesener Pfad bleibt ohne Wirkung.
- Fremde und fehlende Zeile gleich zu behandeln folgt aus „als gäbe es sie nicht“.
- Die Zellen R6, R9, R10 und A4 decken den Text; der Patch lässt sich anwenden, d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Zwei Reaktionen für einen Fall; Grund fehlt.

## Verdikt

**Frei.** F-1 blockiert nicht, weil jede der beiden Reaktionen ohne Wirkung endet; der Satz sollte aber im selben Zug
übernommen werden. Der Bau kann beginnen, sobald der Text auf `main` steht.

## Nachtrag: Nachschau zu r2

**Gegenstand:** `s-434-fremde-zeile-r2.patch` (SHA-256 `752819fb…`) gegen `c755716b3`; geprüft ist allein der
Unterschied zu r1, dazu die Zellen R10, P2 und P6 in `s-434-planwortlaute-r2.md`.

- **F-1 und F-2 behoben:** Beide Wortlaute stehen in SPEC-441 Nr. 1 b).
- **Bedingung „liest er das Objekt am anderen Ende“:** richtig. Ein nicht gelesenes Objekt kann nichts Falsches in das
  Ergebnis bringen; die Relation wird auch dann nicht ausgelassen.
- **Zwischenobjekt allein mit seiner Kennung:** schwächt keine Prüfung.
  - Ein Verbot über den Weg trifft zu, und die Prüfung auf Vorteile sieht den Weg.
  - Eine Erlaubnis über den Weg trifft ebenfalls zu. Sie beruht allein auf Relationen des eigenen Mandanten; Werte des
    fremden Objekts gehen nicht ein. Die Lage setzt einen Bestand voraus, der SPEC-441 Nr. 4 c) schon verletzt. Dass
    der Anwendungsfall eine nicht gelieferte Zeile nicht erkennt, ist die Grenze nach SPEC-300 Nr. 5.
  - Ob eine Beziehung ruht, steht an der Relation und hängt nicht vom Zwischenobjekt ab.
- **Eindeutig für den Bau:** ja. `ModelPath` liest keine Zwischenobjekte; die Engine liest sie und fällt damit unter die
  Regel. Ein Unterschied zwischen beiden entsteht allein bei verletztem Bestand.
- **Zellen:** R10, P2 und P6 decken den Text. P2 hält Verbot und Erlaubnis fest, P6 trennt den Verstoß von einem in
  derselben Änderung angelegten oder gelöschten Objekt.

**Verdikt zu r2: frei**, keine neuen Befunde. d-check auf dem gepatchten Stand: 0 Befunde. Nicht gefahren sind
`make gates`, Tests und Mutationen.
