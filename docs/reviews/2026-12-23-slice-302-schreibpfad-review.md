# Review-Report: slice-302 (zweiter Teil, Anschluss am Objektschreibpfad) — 2026-12-23

**Review-Art:** Code — gegen Plan, Entscheidungen und Hard Rules. Dazu der Entwurf des Architects zu ruhenden
Beziehungen, die dieselbe Änderung anlegt.

**Gegenstand:** Zweig `slice-302`, Stand `9c5ef7dc5` gegen `34ac03a3c` (Merge von `main` nach dem ersten Bericht):
`ac78d1b03`, `05317c4ea`, `acb8b5eb4`, `9aca54238`, `b119e949c`, `7f8189305`, `81c3324c9`, `c5a4a44bb`, `d31b82af7` und
`9c5ef7dc5`. Der Entwurf lag als Text vor und steht noch nicht im Repo.

**Skill:** `.harness/skills/reviewer.md` Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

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

- Plan slice-302, §3 mit der Matrix K1 bis H1 und §4; [Bericht zum ersten Teil](2026-12-23-slice-302-kern-review.md)
- `SPEC-461` Nr. 3 und 6, `SPEC-123` „Ausgewertete Regeln“, `SPEC-440` Nr. 2, 5 und 6, `SPEC-442`, `SPEC-340` Nr. 1, 3,
  5 und 6, `SPEC-341` Nr. 1 f), `SPEC-385` Nr. 9, `SPEC-386` Nr. 2 bis 6, `SPEC-388` Nr. 1
- [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), `AGENTS.md` §3
- Zweige `slice-617` (`efebe49e4`) und `slice-650` (`53b779bb5`), Pläne slice-434, slice-569 und slice-623

**Was lief (Wegwerfkopien, danach gelöscht):**

- der Kern von `make process-proof-check` (`tools/repo/process-proof.sh`) an `9c5ef7dc5`: Exit 0, 3651 Formen, 0 Befunde
- `javap` am Konstruktor der `Basiskomposition`, je eigener Neubau von `34ac03a3c` und `9c5ef7dc5`
- 18 Mutationen an `blf-engine`, je mit vier Testklassen (35 Fälle, unverändert grün): alle rot
- ein Probefall am `ModelRightsChangeGuard` zu F-3

Kein `make gates`, kein vollständiges `make test`, kein Lauf gegen PostgreSQL; `ValidierungDurchstichTest` ist gelesen,
nicht gefahren.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Eine Beziehung, die dieselbe Änderung anlegt und die ab ihrer Anlage ruht, zählt bei der Validierung als nicht ruhend. Ablauf: Die Regel lehnt ein Objekt ohne Verantwortliche ab; ein Befehl legt es mit einer ausgetretenen Identität als Verantwortlicher an. Es läuft allein die Sicht mit allen Beziehungen, und die Anlage gelingt statt mit `VALIDATION_RULE_REJECTED` zu enden. Nicht HIGH, weil heute kein Produktweg eine Identität in den Austritt überführt; der Ablauf wird mit slice-623 erreichbar. | `SPEC-340` Nr. 1 und Nr. 3 d) (2); `SPEC-461` Nr. 3 a) | `ObjectValidations.kt` · „gilt als ruhend allein, wenn [restricted] sie schon vor dem Schreiben nennt“ | ja — Fall G3 des Entwurfs | Geplanter Stand ohne Ruhen |
| F-2 | MEDIUM | Erreicht eine Validierung eine ruhende Beziehung, stehen in `evaluations` zwei Einträge für eine Regel. Ablauf: Regel trifft allein ohne die ruhende Beziehung zu; das Ereignis führt einen Eintrag ohne Treffer und einen mit Treffer, und wer das Audit liest, zählt zwei ausgewertete Regeln. `SPEC-340` nennt es eine Auswertung, die zweimal läuft; `SPEC-123` verlangt einen Eintrag je Auswertung. Drei Fälle schreiben die zwei Einträge fest. Mein erster Bericht hat das nicht bemerkt. | `SPEC-123` „Ausgewertete Regeln“; `SPEC-340` Nr. 3 d) | `ValidationRules.kt` · `record(evaluation(stand, rule, matched))` in `evaluateView` | ja — Fall G5 des Entwurfs | Audit zählt Durchläufe statt Auswertungen |
| F-3 | MEDIUM | **Am Entwurf des Architects:** Punkt 4 und Fall G4 erreichen ihr Ziel nicht. `MutationModelComparison` vergleicht jede Sicht für sich und weist ab, sobald eine einen Vorteil zeigt. Eine neue ruhende Beziehung ergibt ihn in der Sicht mit allen Beziehungen. Probefall mit neuer Beziehung zur eigenen Identität: `RelationState(true)` und `RelationState(false)` enden beide mit `OWN_ADVANTAGE_REJECTED`. „Ruhend: zugelassen“ bliebe rot. Der Text zu `SPEC-386` Nr. 4 a) („vergleicht das Framework je Sicht“) stützt den Code, Nr. 4 c) mit `SPEC-385` Nr. 9 stützt das Ziel; der Entwurf löst das nicht auf und nennt keine Änderung in `blf-policy`. | `SPEC-386` Nr. 4 a) und c); `SPEC-385` Nr. 9 | `MutationModelComparison.kt` · `for (includeDormant in listOf(true, false))` in `check` | ja — Fall in `RightsChangeGuardTest`, Probe gelaufen | Entwurf ohne die entscheidende Stelle |
| F-4 | LOW | Eine neue Zeile im Hauptquelltext ist länger als 120 Zeichen: die Parameterzeile von `CommandValidation`. | Reviewer-Skill, Zeilenlänge | `ObjectValidations.kt` · `private val validations: ObjectValidations?, private val catalog: CatalogView` | ja — Zeilenlänge zählen | Zeile über 120 Zeichen |
| F-5 | INFO | Der Plan von slice-623, der `DormancyPort.confirm` baut, nennt die Prüfung auf eigene Vorteile beim Bestätigen nicht. Sie ist die einzige Stelle, an der ein Vorteil aus einer neu angelegten ruhenden Beziehung wirksam werden kann (Antwort 8 b)). | `SPEC-386` Nr. 2 | Plan slice-623 · „`DormancyPort` hat eine Umsetzung mit `list` und `confirm` nach `SPEC-340` Nr. 5“ | ja — Plan lesen | Pflicht des Folge-Slice nicht genannt |
| F-6 | INFO | Die lesenden Objektports und jeder andere Aufrufer außer den Schreibbefehlen reichen `AuthorizationDenied` mit dem Modellstand an den Aufrufer weiter; am Schreibpfad wird er entfernt. Die Ausnahme trägt Paketkennung und Version, keine Attributwerte. | `SPEC-128`; KDoc im Fall „der Aufrufer erhält allein den Code“ | `DefaultAuthorizationStep.kt` · `throw AuthorizationDenied(decision.model)` | ja — Fall an `ObjectQueryPort.get` | Interne Angabe an der Ausnahme |

Die Klasse „Tragende Stelle ohne Fall“ aus dem ersten Bericht kommt nicht wieder vor. „Zeile über 120 Zeichen“ kommt
wieder vor; über alle neuen Zeilen im Hauptquelltext des Delta gezählt ist F-4 die einzige.

## Antworten zu den Schwerpunkten

1. **Wirkung auf den Schreibpfaden:** Anlegen, Ändern, `createRelation` und `deleteRelation` werten aus; die Anlagen der
   führenden Module laufen über denselben Weg. Zu Recht ohne Auswertung sind:
   - Löschen eines Objekts samt der mitgelöschten Beziehungen (`SPEC-461` Nr. 3 a) und c)), auch aus dem Löschprotokoll,
   - Rückschreiben berechneter Werte (Nr. 3 e)),
   - `account`, `account_of` und `role_assignment` in den IAM-Modulen: verwaltete Typen und Beziehungen, für die ein
     Paket keine Validierung führen darf.

   Einen Massenweg gibt es nicht. Offen und im Plan genannt sind allein die Prozessbefehle. Die Reihenfolge stimmt:
   Wächter, Eindeutigkeit, Validierung, eigene Vorteile.
2. **Abweisung:** Alle abweisenden Regeln stehen am Fehler, geordnet nach Paket und Regel. Es entsteht ein Ereignis in
   eigener Transaktion, sonst ändert sich keine Zeile; der Fall gegen PostgreSQL vergleicht dafür jede Tabelle. Fehler
   und Audit tragen Kennungen, Versionen und den Code der Regel, die Meldung den Fehlercode. Werte stehen nirgends.
3. **Befunde des ersten Berichts:** F-1 bis F-4 sind erledigt (K4; K5 und K6; Umbruch; B1 bis B6). Die drei
   Mutationen dazu, im ersten Bericht grün, sind jetzt je durch einen Fall rot.
   **Träger für F-5:** slice-569. Es ändert `Evaluator.kt` bereits und baut Zeile 16 aus slice-434 §1: „unbekanntes
   Attribut des Zieltyps `EVALUATION_ERROR`“. Das ist der Befund. Der Satz „ohne Träger“ in Plan §3 kann darauf zeigen.
4. **Lesarten:**
   - Ein Eintrag je ausgewerteter Regel und einer je Berechtigungsmodell: richtig, bis auf F-2.
   - Änderung ohne Wirkung wertet nichts aus: richtig, `SPEC-440` Nr. 2 d) und e) verlangt weder Ereignis noch Audit.
   - `PORT_NOT_CONFIGURED`: vertretbar. Der Port schreibt lieber nicht, als eine Regel still zu übergehen. Das gilt auch
     bei Ständen ohne `REJECT`; das KDoc sagt es. Beide Kompositionen binden die Validierungen.
5. **`soll.tsv`:** bestätigt. Die Konstruktoren unterscheiden sich nach Abzug der verschobenen Register und Sprungziele
   in zwei Punkten: `new ObjectValidations(stands, identity?.dormancy)` kommt hinzu, und der Aufruf des Konstruktors von
   `ObjectComponent` erhält dieses Argument.
6. **`d31b82af7`:** reiner Umzug. `calculatedChange` und der Körper der Validierung sind gleich, geändert sind Ort,
   Sichtbarkeit und Parameter; dazu eine Zeile im Plan.
7. **slice-650 und slice-617** (Probe-Merge ohne Arbeitsbaum):
   - Mit slice-650 zwei Konflikte: der KDoc-Satz „Grenze: Synchrone Validierungsregeln prüft der Schreibpfad nicht“ in
     `ObjectComponent.kt` und die Abdeckungsmatrix. slice-650 hat den Satz noch; nach dem Merge gilt der von slice-302.
   - Mit slice-617 ein Konflikt in `harness/README.md`. `soll.tsv` und der Signaturstand lassen sich als Text
     zusammenführen; ihr Ergebnis belegt erst ein neuer Lauf.
   - Keiner der Zweige ruft eine hier geänderte Signatur in neuem Code auf.

## Entwurf zu ruhenden Beziehungen

8. **Prüfung des Entwurfs:**
   - a) **Übereinstimmung und Vollständigkeit.** Die Sätze zu `SPEC-341`, `SPEC-461` und `SPEC-123` passen zum Bestand,
     nennen keine ADR und keinen Slice. Die Punkte 1, 2, 3 und 5 sowie G2, G3 und G5 stimmen mit dem Code. Es fehlt:
     - die Stelle aus F-3. Zu entscheiden ist, ob eine neue ruhende Beziehung ein Vorteil ist. Wenn nicht, braucht
       `SPEC-386` Nr. 4 den Satz und `MutationModelComparison` die Änderung; wenn doch, entfällt das Ziel von G4. Das
       lockert oder bestätigt eine Schutzprüfung und gehört zum Architect. Für F-1 und F-2 ist es nicht nötig.
     - `ObjectMutationRights` dient auch den Relationsbefehlen eines Prozesses. Punkt 4 wirkt dort mit; der Plan nennt
       Prozessbefehle als nicht berührt.
     - Eine unbekannte Relationsart: `RecordDormancy` muss dann wie heute allein nach dem Eintrag antworten.
     - `restricted` läuft für jede Seite der Policy-Lesesicht. Punkt 2 liest dort je Beziehung ohne Eintrag zusätzlich
       den Lebenszyklus. Für bestehende Beziehungen ändert das die Antwort nicht, es kostet nur Lesezugriffe.
     - Der Konstruktor der `Basiskomposition` und `identityBindings` ändern sich; `soll.tsv` ist danach neu zu prüfen.
   - b) **Eigener Vorteil.** Mit Punkt 4 allein wird keiner zugelassen, die Prüfung weist weiter ab (F-3). Würde sie
     gelockert, gilt:
     - Bis zur Bestätigung gewährt die Beziehung nichts. Der Ruheeintrag entsteht in derselben Transaktion,
       bleibt beim Entfernen der Beziehung und entfällt sonst nur mit einem der beiden Objekte.
     - Beim Bestätigen verlangt `SPEC-386` Nr. 2 die Prüfung mit dem Bestätigenden als Handelndem. Der Guard erkennt den
       Wechsel von ruhend zu wirksam als Vorteil; dafür gibt es Fälle. Legt jemand die Beziehung an und bestätigt sie
       selbst, wird er also abgewiesen.
     - `SPEC-340` Nr. 5 b) allein reicht dafür nicht: Sie schließt nur die Personen der beteiligten Identitäten aus.
       Beispiel: Die Vorgesetzte einer ausgetretenen Person erhält über diese ein Recht am Objekt. Deshalb F-5.
     - Bestätigt eine andere Person, entscheidet sie. Den früheren Anleger nennt `SPEC-386` Nr. 2 dort nicht als
       Handelnden. Das ist die Vier-Augen-Regel und kein Loch.
   - c) **Stabilität des gelesenen Zustands.** Ja, unter einer Bedingung.
     - Anlegen, Ändern mit Beziehungen, `createRelation`, `deleteRelation` und die Relationsbefehle eines Prozesses
       sperren über `lockCommandObjects` vor dem ersten Lesen beide bestehenden Enden, und davor die
       `assignmentRevision` der beteiligten Identitäten. Danach sieht die Lesung unter READ COMMITTED den neuen Stand.
     - Dazu hält jede dieser Transaktionen den Rechtezähler mindestens geteilt; ein Befehl des Lebenszyklus erhöht ihn
       und wartet.
     - `account_of` und `role_assignment` schreiben die IAM-Module ohne diesen Weg; sie ruhen nie.
     - Beim Ändern ohne Beziehungen und für weiter entfernte Kanten gibt es keine Sperre. Dort besteht die Beziehung
       schon, und ihr Eintrag entsteht zugleich mit dem Austritt.
     - Die Bedingung: Der Austritt muss die `assignmentRevision` vor dem Schreiben des Zustands sperren (`SPEC-386`
       Nr. 6). Gebaut ist er noch nicht; das trägt slice-623.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ObjectComponent.kt`, `CalculatedChange.kt`, `ObjectRelationWriter.kt` | geprüft, ohne Befund |
| `ObjectValidations.kt`: Überlagerung von Objekt und Kanten, Blättern | geprüft, außer F-1 und F-4 ohne Befund |
| `EvaluatedStands.kt`, `ObjectTransactions.kt`, `ObjectMutationRights.kt` | geprüft, ohne Befund |
| `blf-api` und `blf-security`: Fehler und verneinte Frage | geprüft, außer F-6 ohne Befund |
| Kompositionen der Referenzanwendung | geprüft, ohne Befund |
| Neue und geänderte Fälle; abgeschwächte Fälle | gelesen, keine Abschwächung; Erwartungen zu F-2 ändern sich |
| Sensor-Beschreibungen und Target-Zeilen | gelesen, ohne Befund |
| Inline-Suppression, ADR-Änderung, Schwellen | keine im Diff |
| Stempel und Matrix | nicht neu gefahren; drei Integrationsstempel stehen dort als nicht bewertet |

**Mutationen, alle rot:** Aufruf je Befehl entfernt (3) · Auswertung ohne Wirkung bei Ändern und `createRelation` (2) ·
Validierung vor der Eindeutigkeit · eigene Vorteile vor der Validierung · Stände nicht am Erfolg · Befunde nicht am
Fehler · Objekt bzw. Kanten nicht überlagert (2) · fehlende Bindung ohne Abweisung · Ruhestand nicht weitergereicht ·
Modell der Verneinung nicht erfasst · Modell trotz `POLICY_UNAVAILABLE` genannt · die drei Stellen aus F-1 und F-2 des
ersten Berichts (3)

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Geplanter Stand ohne Ruhen · Audit zählt Durchläufe statt Auswertungen · Entwurf ohne
die entscheidende Stelle · Zeile über 120 Zeichen · Pflicht des Folge-Slice nicht genannt · Interne Angabe an der
Ausnahme

## Verdikt

**Merge-blockierend:** ja, wegen F-1 und F-2; beide gehören in diesen Slice. Der Anschluss selbst ist richtig. F-3
blockiert allein Punkt 4 und G4 des Entwurfs: Dazu braucht es zuerst eine Entscheidung des Architects, die übrigen
Punkte kann der Implementer umsetzen. F-4 geht mit. F-5 geht an den Plan von slice-623, F-6 ist ohne Pflicht.

**Übergabe:** Findings gehen an den Implementer, F-3 an den Architect, die Klassen in die Closure §7. Der Report ersetzt
keine Verifikation.

## Nachtrag: gemeinsame Nachschau — 2026-12-23

**Gegenstand:** `f2a67e99b..bd026dda8`. **Eingang zusätzlich:** Plan slice-302 §3 (G2 bis G5, PB-1 bis PB-5) und Plan
slice-696 auf `main`; Belege des Implementers (Mutationen, `make gates`, `make e2e-embedded`), gelesen.

**Was lief (Wegwerfkopie von `bd026dda8`, danach gelöscht):** die Fälle zu Sperre, Validierung und Prozessbefehlen in
`blf-engine` sowie `DormancyTest` und `MutationParticipantTest`, unverändert grün; drei eigene Mutationen, zwei rot,
eine grün (N-1). Nicht selbst gefahren: PostgreSQL, `make gates`.

**Frühere Befunde**

- **F-1 behoben:** Teilnehmer und Ruhenssicht benutzen dieselbe Bedingung (`RestingRelations`). Ein Fall vergleicht je
  Relationsart und Zustand die Antwort vorher mit den Einträgen nachher. Eine bestehende Beziehung bekommt keine andere
  Antwort als bisher: Solange die Identität ausgetreten ist, lässt sich ihr Eintrag nicht bestätigen (`SPEC-340` Nr. 5
  a)).
- **F-2 behoben:** ein Eintrag je Regel, bei einem Fehler in einer der Sichten ohne Treffer.
- **F-4 behoben** an der genannten Zeile; die Klasse kommt wieder vor (N-2).
- **F-3 und F-5** stehen im Plan mit Träger slice-623.

**Neue Befunde**

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | Kein Fall in `blf-engine` hält fest, dass die Sperre alle aktiven Stände ansieht. Prüft `governs` allein den ersten Stand, bleiben alle Fälle grün; in PB-1 ist immer nur ein Stand aktiv. Der Code ist richtig. Es genügt, in PB-1 zusätzlich einen Stand ohne Validierung zu aktivieren, der in der Folge der Stände vorn steht. | Plan slice-302, PB-1 | `ProcessValidationLockTest.kt`, `ProcessValidationLockRelationTest.kt` | ja — Mutation gelaufen | Tragende Stelle ohne Fall |
| N-2 | LOW | Neue Zeilen über 120 Zeichen: im Hauptquelltext eine (`governs`), in Tests sechs. Die Klasse kommt zum dritten Mal vor; deshalb alle auf einmal: `ObjectValidations.kt` 27, `ProcessValidationLockRelationTest.kt` 99, `ProcessValidationLockTest.kt` 15, `PrincipalIdentityDurchstichTest.kt` 314, `ValidierungDurchstichTest.kt` 174, 175 und 216. | Reviewer-Skill, Zeilenlänge | wie genannt | ja — Zeichen der neuen Zeilen gezählt | Zeile über 120 Zeichen |
| N-3 | INFO | PB-4 hat keinen Fall über den ganzen Prozessschritt. Hinnehmbar, siehe Antwort 3. | Plan slice-302, PB-4 | `ProcessCommandStep.kt` · `OWN_ADVANTAGE_FALLBACK` | ja — W1 bis W5 in slice-696 | Zusammenspiel ohne eigenen Fall |

**Antworten**

1. **Sperre:** Sie trifft die richtigen Befehle.
   - Es zählt der Typ des Objekts bzw. der Quelle, wie in `SPEC-461` Nr. 3 a); der Typ des Ziels zählt nicht.
   - Sie greift allein bei einer Änderung, nach der Prüfung auf eigene Vorteile, über `prepare` und `execute`.
   - `DELETE_RELATION` und `REPLACE_RELATION` sind eingeschlossen. `END_ASSIGNMENT` ist nicht betroffen, weil
     `role_assignment` verwaltet ist.
   - **Entzug:** Dass er scheitert, ist richtig. `SPEC-461` Nr. 3 d) zählt die ausgenommenen Entzüge auf und nennt
     `DELETE_RELATION` und `REPLACE_RELATION` eines Prozesses ausdrücklich als geprüft. Ohne Auswertung bliebe nur, an
     der Validierung vorbei zu schreiben. Die Sperre selbst steht nicht in der Spezifikation, zu Recht: Sie ist ein
     Zwischenstand. Der Plan (§3), slice-696 und `docs/user/regelpakete.md` nennen sie samt Entzug und Endzustand
     `FAILED`.
   - **PB-5** ist für beide Handler gedeckt, mit und ohne aktiven Stand; die Mutation des Implementers ist rot.
2. **Geänderte E2E-Fälle:** Beide Erwartungen sind richtig.
   - `PrincipalIdentityDurchstichTest`: Die Antwort „ruhend“ vor dem Commit folgt aus `SPEC-341` Nr. 1 f). Was der
     Fall vorher über die Ruhenssicht belegte, belegt jetzt die Zahl der Einträge: null vor, einer nach dem Commit.
   - Relationsfall: Der frühere Fehlschlag kam vom Aufbau. Anlegen und Entfernen teilten sich eine Quelle, die
     höchstens ein Ziel zulässt, und die Prozesse laufen in beliebiger Folge. Jetzt hat jeder Relationsbefehl eine
     eigene Quelle. Die Erwartung ist nicht gelockert, das Entfernen ist nun für sich sichtbar.
3. **PB-4 im ganzen Prozessschritt:** hinnehmbar. Der Rückgriff hängt allein am Code `OWN_ADVANTAGE_REJECTED` aus der
   Vorbereitung; das prüft `ProcessStandwahlTest`. Dass beide Handler diesen Code vor der Sperre liefern, prüfen die
   Fälle PB-4. Fehlte die Reihenfolge, scheiterte der Schritt ohne Wirkung; geschrieben würde nichts. slice-696 baut die
   Stelle um und führt dafür W1 bis W5.

**Beim Merge:** `main` hat inzwischen Konflikte mit dem Zweig in `spec/specification.md` (`SPEC-461` Nr. 3 a) und b),
Historie), `harness/README.md` und `docs/developer/spec-abdeckung.md`. In `SPEC-461` gelten beide Zusätze: der Satz zum
Ruhen bei der Anlage aus diesem Zweig und der zu den beiden Sichten von `main`.

**Verdikt der Nachschau:** nicht blockierend; 0 HIGH, 0 MEDIUM, 2 LOW, 1 INFO. N-1 und N-2 gehen vor dem Merge mit, ohne
weitere Nachschau.
