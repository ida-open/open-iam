# Review-Report: slice-650, Abschnitte 1 und 2 — 2026-12-23

**Review-Art:** Code — geprüft gegen Plan, Entscheidungen und Konventionen (Modul 10 §Drei Review-Arten).

**Gegenstand:** slice-650, Zweig `slice-650` am Stand `53b779bb5`, Diff ab `9d80a8c0f` (einschließlich). Dazu der
Entwurf des Architects zur Reihenfolge von Eindeutigkeit und eigenem Vorteil (Text außerhalb des Repos).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein Pfad auf den
> geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-650, §1 bis §6
- [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- SPEC-235 Nr. 4 und 5, SPEC-236, SPEC-237 Nr. 4, SPEC-366 Nr. 1, SPEC-401 Nr. 3 und 4, SPEC-440 Nr. 5, SPEC-461
  Nr. 3; von SPEC-238 nur der Satz zu `UNIQUENESS_VIOLATED`
- `AGENTS.md` (Hard Rules)

**Vorgehen:** Produktionscode und Tests des Diffs gelesen. In einer Wegwerfkopie von `53b779bb5` liefen die
Testklassen `*Pseudonym*` aus `:blf-testing:test` mit einem zusätzlichen Fall (F-2), einmal ohne und zweimal mit
Mutation. Probe-Merge mit slice-302 (`9c5ef7dc5`) über `git merge-tree`. Nicht gefahren: `make gates`,
`make integration-test`, `make e2e-embedded`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | `prepare` prüft die Eindeutigkeit vor dem eigenen Vorteil. Bildet N einen vergebenen Wert, der zugleich U nützt, endet die Vorbereitung mit `UNIQUENESS_VIOLATED`. `ProcessCommandStep.candidate` greift nur bei `OWN_ADVANTAGE_REJECTED` auf O zurück, also wirkt O nicht, und ein Entzug auf dessen Weg bleibt aus. Der Architect hat entschieden: Der eigene Vorteil geht vor. | SPEC-401 Nr. 4 d), [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 | `ObjectProcessObjectCommands.kt` · `writer.requireUnique(handle)` | ja — Zelle P20 | anderer Fehler verdeckt den Rückgriff auf O |
| F-2 | MEDIUM | Die Besitzerprüfung in `apply` trägt, aber kein Fall hält sie. Auf dem Weg `NO_EFFECT` prüft `unitePositions` keinen Besitzer; ohne die Bedingung nimmt eine fremde Komponente den Befehl an und schreibt Urheber. Gemessen, siehe Frage 4. | Plan P10, Reviewer-Skill „Tragende Stelle ohne Fall“ | `ObjectProcessObjectCommands.kt` · `prepared.owner === this@ObjectProcessObjectCommands` | ja — Mutation und Fall unter Frage 4 | tragende Stelle ohne Fall |
| F-3 | LOW | Der Entwurf lässt `execute` bei SPEC-440 Nr. 5. `execute` ruft aber dasselbe private `prepare` auf. Der Implementer muss die Wege trennen, oder der Verweis gilt für jeden Prozessbefehl. Wortlaut unten. | Entwurf, Abschnitt 2 | `ObjectProcessObjectCommands.kt` · `ist \`apply\` nach` | nein | Festlegung und Codeweg verschieden |
| F-4 | INFO | Dieselbe Verdeckung besteht vor j): Schemaverstoß, `MutationGuard` und am Relationsbefehl `RELATION_INVALID` enden ebenfalls vor der Vorteilsprüfung. Das bestand schon vor slice-650 und hält ihn nicht auf. | SPEC-440 Nr. 5 h) und i) | `ObjectProcessRelationCommands.kt` · `relationWriter.plan(` | nein | anderer Fehler verdeckt den Rückgriff auf O |
| F-5 | INFO | Nach dem Rückfall auf O bleiben die Sperren der Vorbereitung von N. Sperrt O danach ein anderes Objekt, steht dessen Zeile hinter der Siegelzeile; ein Deadlock mit einem wartenden Abgleich ist möglich. Er endet als `CONFLICT` mit Wiederholung, wie SPEC-401 Nr. 4 d) es vorsieht. | SPEC-236 Nr. 7, SPEC-401 Nr. 4 d) | `PseudonymSealBinding.kt` · `LockMode.SHARED` | nein | Sperrreihenfolge nach Rückfall |

## Entwurf zur Reihenfolge

**Ergebnis:** richtig und ohne neue Preisgabe. Vollständig ist er für Eindeutigkeit und Validierung, also für j) vor k).
Die Fälle davor (F-4) deckt er nicht. Er kann nach den folgenden Ergänzungen umgesetzt werden.

**Richtig:**

- Der Satz passt zu [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5. Dort fehlt
  nur, was bei zwei Fehlern gilt; eine neue ADR ist nicht nötig.
- Erkennt erst der Index beim Schreiben den vergebenen Wert, ist die Vorteilsprüfung schon bestanden. Dafür braucht es
  keinen weiteren Satz.
- Fällt die Vorteilsprüfung aus, gilt ihr Fehler. `POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` zählen im Prozesskern
  nicht als Versuch; P20 a stimmt damit überein.

**Preisgabe:** Mit Vorteil ist das Ergebnis nun gleich, ob der Wert vergeben ist oder nicht. Bisher waren die Fälle zu
unterscheiden. Ohne Vorteil bleibt `UNIQUENESS_VIOLATED` wie am Objektport (SPEC-238, THR-028). Der zurückgehaltene
Fehler darf dann auch nicht als unterdrückte Ausnahme, im Log oder im Audit erscheinen.

**Ergänzungen:**

1. **P20**, Erwartung ergänzen:
   > Ergebnis, Audit und Log sind dieselben wie bei einem freien Wert mit demselben Vorteil (P3).

   Zusätzliche rote Mutation: der Eindeutigkeitsfehler hängt an der Abweisung oder steht im Log.
2. **P20 a**: ein zweiter Lauf ohne Rechteprüfung, in dem `checkActiveModel` `POLICY_UNAVAILABLE` meldet. Der Entwurf
   verlangt diese Reihenfolge im Text, aber keine Zelle hält sie.
3. **SPEC-440 Nr. 5** (F-3): Ich empfehle, beide Wege gleich zu halten, weil sich ohne O nur der gemeldete Fehler
   ändert. Wortlaut:
   > In der Vorbereitung eines Prozessbefehls gilt für den Vorrang zwischen j) und k) SPEC-401 Nr. 4 d), auch ohne
   > Standwahl.

   In der Historienzeile entfällt dann „unter der Standwahl“. Bleibt es beim Entwurf, brauchen die Trennung der Wege
   einen Fall und der KDoc-Satz zu `execute` eine Anpassung.
4. **Plan:** P20 und P20 a auch in die Tabelle der Abschnitte und in die Zuordnungen zu SPEC-401 Nr. 4 d) und zur DoD
   eintragen. Den Vorrang in `prepare` prüft Abschnitt 2, das Wirken von O und den Entzug der Fall am Schritt.
5. **Frage an den Operator:** Sie erfasst die Fälle aus F-4 schon, denn sie fragt allgemein nach einem gescheiterten
   Schritt. Der Architect sollte sie dort nennen, damit eine spätere Festlegung alle Fehler vor der Vorteilsprüfung
   abdeckt: Schema, Guard, Relation, Eindeutigkeit und Validierung.

## Antworten auf die gestellten Fragen

1. **`propose` schreibt und verrät nichts.** Es liest Siegelzeile und Tresor und sperrt nur. `toString` nennt allein
   Attributnamen, Fehler tragen nur den Code. Der Klartext bleibt bis `record` im Speicher, wie SPEC-236 Nr. 1 es
   zulässt. Die geteilte Sperre gilt bis zum Transaktionsende. Auf dem gewöhnlichen Weg gibt es keinen Zyklus mit dem
   Abgleich, denn er nimmt danach nur noch den Kopf der Auditkette. Rest: F-5. Ohne die geteilte Sperre wird ein Fall in
   `PseudonymSiegelTest` rot; `propose` nutzt dieselbe Funktion.
2. **`record` speichert die geprüfte Form.** Es schreibt das vorgesehene Token oder den gebundenen Eintrag, sonst
   entsteht ein Konflikt. Transaktion, Besitzer und einmalige Verwendung sind geprüft.
3. **Dieselbe Form überall.** Eindeutigkeit, eigene Vorteile und gespeicherter Stand nutzen die vorgesehene Form samt
   Gleichheitsformen. Der `MutationGuard` sieht bei gleichem Klartext die gespeicherte, wie SPEC-366 Nr. 1 a) es
   verlangt. Fälle dazu bestehen für D nach Schlüsselwechsel und für T.
4. **Besitzerprüfung behalten und belegen (F-2).** Ohne Mutation sind alle Fälle grün. Ohne die Bedingung wird allein
   der neue Fall rot; er steht unten fertig zum Übernehmen.
5. **Kein weiterer Integrationsfall in diesen Abschnitten.** Die Tresoraufrufe decken die Vertragsfälle gegen
   PostgreSQL ab, `propose` fährt in der Fallback-Probe von `make e2e-embedded` mit. Die E-Zellen aus Abschnitt 3 dürfen
   dafür nicht entfallen. Der Plan verlangt bei geänderter Verdrahtung einen Lauf von `make e2e-embedded` vor dem
   Review. Die Übergabe nennt keinen; bitte Stand und Exit nachreichen.
6. **Der Zwischenstand ist sicher.** Ein Konflikt rollt den ganzen Schritt zurück, Teilzustände bleiben nicht. Nur die
   Zahl der Wiederholungen und der abschließende Code weichen ab. slice-650 schließt erst mit Abschnitt 3.
7. **slice-302 verträgt sich.** `EngineObjectWriter.kt` ändert er nicht, `Basiskomposition.kt` führt git ohne Konflikt
   zusammen. Konflikte entstehen nur im Klassen-KDoc von `ObjectComponent.kt` (beide Aussagen behalten) und in der
   erzeugten Abdeckungsmatrix (neu erzeugen). Danach laufen die Fälle beider Slices erneut.

**Fall zu F-2** für `ObjectPseudonymProcessTest`, Name frei wählbar:

```kotlin
@Test
fun `ein fremder Handler nimmt NO_EFFECT nicht an`() {
    val id = world.create("title" to "gleich")
    val own = command(id, "title" to "gleich")
    val stranger = steps.Command(id, "title" to "gleich", component = steps.bind())
    assertThrows<IllegalArgumentException> {
        world.fixture.inTenant(TENANT) { tx ->
            val left = own.prepare(tx)
            assertEquals(CommandResult.Outcome.NO_EFFECT, left.outcome)
            stranger.apply(tx, left)
        }
    }
}
```

## Negativbefunde

- `blf/core/blf-security/`: Schreiben in `propose`, Klartext in Texten und Fehlern, Bindung und Einmaligkeit geprüft —
  kein Befund.
- `blf/core/blf-engine/`: Formen je Prüfung und Schreibreihenfolge geprüft — kein Befund außer F-1 bis F-3.
- `referenzanwendung/`: Verdrahtung und Fallback-Probe gelesen — kein Befund.
- `src/main` im Diff: keine neue Kotlin-Zeile über 120 Zeichen; keine Inline-Suppression gesehen.
- Umzugsbilanz des umbenannten Tests: Eintrag im Plan vorhanden.

## Verdikt

**Nicht mergereif.** Vor dem Merge sind F-1 nach dem ergänzten Entwurf und F-2 zu beheben. F-3 entscheidet sich mit dem
Wortlaut. F-4 und F-5 verlangen in slice-650 nichts. Die Nachschau umfasst nur diese Änderungen.

## Nachtrag: Nachschau am Stand `185264aa0`

**Gegenstand:** nur der Diff von `585f672a3` bis `185264aa0`, gelesen. Eigene Testläufe oder Mutationen gab es nicht.
Der Gate-Nachweis im Arbeitsordner nennt `185264aa0`.

| Befund | Stand | Beleg |
|---|---|---|
| F-1 | erledigt | `prepare` ruft `requireUnique` erst nach `checkActiveModel` und `checkRights` auf. Fälle zu P20 und P20 a je für ein gewöhnliches, ein D- und ein T-Attribut, für Anlegen und Ändern |
| F-2 | erledigt | Fall `ein fremder Handler nimmt NO_EFFECT nicht an`; ohne die Besitzerprüfung war er im Review rot |
| F-3 | erledigt | SPEC-440 Nr. 5 gilt nach dem berichtigten Satz auch bei `execute`; Fall zu P20 b, KDoc passt |

**Spezifikation:** SPEC-401 Nr. 4 d) trägt den Satz des Architects wörtlich, SPEC-440 Nr. 5 den berichtigten. Die
Historienzeile passt zu beiden.

**Erkennbarkeit:** Bei eigenem Vorteil oder Ausfall seiner Prüfung wird die Eindeutigkeit nicht mehr geprüft. Es gibt
also keinen Fehler, der in Antwort, Log oder Audit erscheinen könnte. Der Fall zu P20 vergleicht Code, Ereignis,
Ursache, unterdrückte Ausnahmen und Log mit denen eines freien Werts.

**Verdikt:** Abschnitte 1 und 2 sind frei. Abschnitt 3 kann beginnen, sobald slice-617 auf `main` liegt, `main`
eingearbeitet und das Delta neu gelesen ist, wie der Plan es verlangt.

**Offen, ohne die Abschnitte aufzuhalten:**

- Abschnitt 3 belegt für P20 das Wirken von O und das Rollenende, für P20 a den ungezählten Versuch.
- Die Abdeckungsmatrix enthält die neuen Fälle noch nicht. Sie wird nach dem Einarbeiten von `main` neu erzeugt.
- Für `make e2e-embedded` vor dem Review liegt weiter keine Angabe zu Stand und Exit vor.
