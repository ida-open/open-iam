# Slice slice-650: Pseudonymisierte Werte im Prozessbefehl schreiben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 1 e) (2), Nr. 3 b) und e) · `SPEC-236` Nr. 1, Nr. 7 b) und
Nr. 8 · `SPEC-237` Nr. 4 · `SPEC-356` Nr. 7 · `SPEC-366` Nr. 1 a) · `SPEC-388` Nr. 1 b) · `SPEC-441` Nr. 2 e) ·
`SPEC-242` (`PSEUDO-E2E-024`) — gelesen, nicht geändert. `SPEC-401` Nr. 4 d) und `SPEC-440` Nr. 5 — geändert: Der eigene
Vorteil und der Ausfall seiner Prüfung gehen der Eindeutigkeit vor.

**Verantwortlich:** Claude (Implementer), Zweig slice-650.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess setzt mit `CREATE_OBJECT` und `UPDATE_OBJECT` neue Werte pseudonymisierter Attribute. Eigene
Vorteile und Eindeutigkeit prüft der Schritt mit genau der Form, die er danach schreibt. Der `MutationGuard` sieht bei
gleichem Klartext dagegen die gespeicherte Form (`SPEC-366` Nr. 1 a)). Verwirft der Schritt den Befehl, bleibt im Tresor
nichts zurück.

**Ist:** `prepare` und `apply` sind seit
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) getrennt. Ein neuer Wert
scheitert erst in `apply` mit `PSEUDONYMIZATION_UNAVAILABLE`, nachdem N gewählt ist.

**Herkunft:** aus [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
herausgelöst.
Dieser baut den Schreibweg am Objektport; `prepare` braucht zusätzlich eine Formbildung, die nichts schreibt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein ungezählter Versuch bei Ausfall: Dieser Slice liefert den Code ohne Rückgriff auf O; das Zählen und Warten baut
  [slice-633](../in-progress/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
  danach.
- Keine echte Validierung am Schreibweg —
  [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md).
  Hier weist ein gestellter `MutationGuard` ab.
- Kein Wert auf der Ereignisgrundlage ohne Tresoreintrag (`PSEUDO-E2E-024` (f)) —
  [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md).
- Keine Szenarien `PSEUDO-E2E-024` (d) und (e) — sie brauchen Validierung und ungezählten Versuch;
  [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) trägt sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Prüfen und Schreiben getrennt:** `propose` nennt die vorgesehene Form und schreibt nichts, `record` schreibt
      genau diese; beides gilt nur in einer Transaktion. (P2, P4, P10)
- [x] **Prozessbefehl:** Beide Befehle schreiben neue Werte; `prepare` prüft eigene Vorteile und Eindeutigkeit mit der
      vorgesehenen Form. Der Satz in
      [`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) „Einen neuen Wert
      eines pseudonymisierten Attributs, auch beim Anlegen, schreibt ein Befehl noch nicht“ fällt im selben Commit.
      (P1, P3, P5, P11 bis P13, P18, P20 bis P20 b)
- [x] **Konflikt und Ausfall:** Ein Konflikt der Pseudonymisierung wiederholt den ganzen Schritt samt Wahl genau
      einmal. Ein Ausfall endet ohne Rückgriff auf O und ohne Teilzustand: bei den Schlüsseln und bei jeder anderen
      Ausnahme des Tresors mit `PSEUDONYMIZATION_UNAVAILABLE`, bei `TransactionFailed` der Art `UNAVAILABLE` aus dem
      Tresor in der Datenhaltung mit `PERSISTENCE_UNAVAILABLE` als gescheiterter Versuch. (P6 bis P9, P14 bis P17, P19)

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Ändert der Diff die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht; die Läufe an der Closure bleiben geschuldet.
- [x] `make gates` grün: Exit 0 auf `de168e5c4`; auf `main` Exit 0 auf `f99b4e156`, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security`: `PseudonymWriteForms.kt`, `PseudonymSealBinding.kt` | update | `propose` und `record` je Version; die Siegelzeile lässt sich sperren und prüfen, ohne eine fehlende anzulegen; das Schreiben am Objektport bleibt |
| `blf-engine`: `EngineObjectWriter.kt`, `PseudonymVersionForms.kt`, `ObjectProcessObjectCommands.kt` | update | `prepare` bildet die Form vor `plan` und `checkRights`, `Prepared` trägt sie, `write` schreibt sie; der Wächter erhält den Plan mit der gespeicherten Form, die Rechteprüfung den mit der vorgesehenen (P18); `execute` bleibt `apply` nach `prepare` |
| `blf-process`: `ProcessKernel.kt`, `StepConflicts.kt` | update / neu | Die Zählung der Wiederholungen steht in einer eigenen Klasse: ein `CONFLICT` bis zur Höchstzahl, ein Konflikt der Pseudonymisierung genau einmal |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen; Abschnitt 2 ändert sie nicht |
| `referenzanwendung`: `Basiskomposition.kt`, `ObjectPseudonymForms.kt` | update / neu | Formbildung für Objektport und Prozessbefehl in einer eigenen Klasse; Parameter `processTransactionAttempts` für den zweiten Lauf von P17 mit E |
| `blf-engine`: `ObjectComponent.kt` | update | KDoc zur Formbildung nennt den Prozessbefehl |
| `PseudonymProposalTest.kt`, `ObjectPseudonymProcessTest.kt` (`blf-testing`) mit der Welt aus `ProcessPseudonymWorld.kt`, `ObjectPseudonymWorld.kt` und `ObjectPortKernelPseudonyms.kt` | neu / update | Abschnitt 1: `propose` und `record` allein; Abschnitt 2: beide Befehle mit der Formbildung des Frameworks, Tresor und Siegelzeile im Speicher |
| `ObjectVersionProvenancePostgresTest.kt` | update | gestellte Formbildung nach der erweiterten Schnittstelle |
| `ObjektFallbackFixture.kt` | update | Siegelschlüssel in der gestellten Schlüsselverwaltung: `propose` prüft ihn vor dem Tresor, auch zum gespeicherten Klartext |
| `ObjectProcessObjectCommandsTest.kt`, `ProcessKernelTest.kt`, `ObjectCommandsFixture.kt`, `InMemory.kt` (`blf-engine`) | update | Unit-Fälle; der Speicher beantwortet die Eindeutigkeit; „ein pseudonymisiertes Attribut ist nie NO_EFFECT“ hält die Abweisung ohne gebundene Formbildung, der Fall zu O19 aus slice-317 erwartet danach die Wirkung |
| `StepConflictsTest.kt` (`blf-process`) | neu | Code nach dem Konflikt in P9, P14, P15, P17 |
| `ProcessPseudonymStepTest.kt` mit `ProcessPseudonymKernelWorld.kt` (`blf-testing`) | neu | Abschnitt 3 mit U: Prozesskern über den echten Objektbefehlen |
| `ProzessPseudonymDurchstichTest.kt` mit `ProzessPseudonymFixture.kt` (`referenzanwendung`) | neu | Zellen mit E |
| `spec/specification.md` | update | `SPEC-401` Nr. 4 d), `SPEC-440` Nr. 5 und Historie: Vorrang des eigenen Vorteils vor der Eindeutigkeit |
| `ProcessValidationLockTest.kt` (`blf-engine`) | update | Vergebener Wert ohne Vorteil vor der Sperre bei aktiver Validierung |
| `docs/user/regelpakete.md`, `docs/user/pseudonymisierung.md` | update | Befehle schreiben neue Werte; Verhalten bei Ausfall mit beiden Codes; der Satz „Ein Prozessbefehl setzt keine neuen pseudonymisierten Werte“ fällt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 6 Dateien im Hauptcode, 5 in den Tests, 22 Zellen. **Gemeinsame Dateien:** `ProcessKernel.kt`,
`soll.tsv` und `Basiskomposition.kt` mit slice-633, der auf diesen Slice folgt; `ProcessKernel.kt`, `soll.tsv` und
`ProzessStandwahlPostgresTest.kt` mit slice-617; `EngineObjectWriter.kt`, `Basiskomposition.kt` und `soll.tsv` mit dem
Objektschreibpfad von slice-302. `ProcessStandwahl.kt` und `ProcessCommandStep.kt` ändert dieser Slice nicht.

**Reihenfolge des Baus:**

| Abschnitt | Dateien | Zellen | Beginn |
|---|---|---|---|
| 1 | `blf-security` | `propose` und `record` allein: P10, P16 und die Anteile an P2, P4, P12 | mit dem Start |
| 2 | `blf-engine`, `Basiskomposition.kt`, deren Zeilen in `soll.tsv` | P1 bis P5, P7, P8, P10 bis P13, P16, P18 bis P20 b mit U am Befehl | nach Abschnitt 1; der Teil am Schritt folgt in Abschnitt 3 |
| 3 | `ProcessKernel.kt` mit seinen Zeilen in `soll.tsv`, alle Fälle am Schritt und mit E | P6, P9, P14, P15, P17; Zählung in P19; in P20 das Wirken von O und das Rollenende, in P20 a der ungezählte Versuch; alle Zellen mit E | slice-617 liegt auf `main` und ist eingearbeitet |

An `EngineObjectWriter.kt` und `Basiskomposition.kt` arbeiten dieser Slice und slice-302 an verschiedenen Stellen: hier
die Formbildung, dort der Aufruf der Validierung nach Formbildung und Eindeutigkeit. Wer als Zweiter nach `main` geht,
arbeitet `main` ein und fährt die Fälle beider Slices an diesen Dateien neu.

**Stufen in `prepare`:** Version und Schema, `propose`, `MutationGuard`, eigene Vorteile, Eindeutigkeit; `apply` ruft
`record` unmittelbar vor dem Schreiben der Objektversion. Eigene Vorteile gehen der Eindeutigkeit vor,
anders als am Objektport (`SPEC-401` Nr. 4 d), `SPEC-440` Nr. 5): Weist ihre Prüfung ab oder fällt sie aus, gilt ihr
Ergebnis, ebenso `POLICY_UNAVAILABLE` ohne gebundene Prüfung bei aktivem Modell. `execute` nutzt dieselbe
Vorbereitung. `propose` steht nach `SPEC-401` Nr. 3 b) vor allen drei. Die Eindeutigkeit gilt damit in `prepare`
auch für Attribute ohne Pseudonymisierung; die Datenhaltung prüft sie beim Schreiben weiter.

**Matrix nach Klassen** (U ist `make test`, E `make e2e-embedded`; D ist ein stabiles Attribut (`DETERMINISTIC`), T ein
rückführbares (`TOKENIZED`); in den Spalten „Klasse“ und „Erwartung“ ist U die auslösende Person):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `CREATE_OBJECT` und `UPDATE_OBJECT`, je mit D und T und neuem Wert; gespeicherter Wert erneut | wirkt; neue Version, nie `NO_EFFECT` | U, E | Abweisung wie heute; gleicher Wert ohne Version |
| P2 | `prepare` allein, je D, T mit und ohne Eintrag, ohne Siegelzeile | kein Eintrag, keine Zeile, keine Referenz, keine Form; `apply` schreibt sie | U | `prepare` ruft die schreibende Formbildung |
| P3 | `PSEUDO-E2E-024` (a): N setzt den Klartext, den die Identität von U trägt, O einen anderen | `OWN_ADVANTAGE_REJECTED` für N, es wirkt O | U, E | `prepare` prüft stets mit einem neuen Token |
| P4 | `PSEUDO-E2E-024` (b): N setzt einen Klartext ohne Eintrag, ohne Vorteil für U | gespeicherte Form bytegleich mit der in `after` geprüften, ein Eintrag mit Zahl 1 | U, E | `apply` bildet die Form neu |
| P5 | `PSEUDO-E2E-024` (c): kein Eintrag, keine Siegelzeile; N setzt X und ein gewöhnliches Attribut zu Gunsten von U, O ein unbeteiligtes | es wirkt O; danach weder Eintrag noch Siegelzeile | U, E | `prepare` legt Eintrag oder Zeile an |
| P6 | `PSEUDO-E2E-024` (d): N setzt statt X das Attribut Y (T), das **kein Modell liest**; Klartext ohne Eintrag; eine Validierung verlangt **`ne`** zwischen Y des Objekts und Y eines verbundenen Objekts V; zwischen `prepare` und `apply` schreibt eine zweite Transaktion denselben Klartext in Y von V fest | kein Teilzustand des ersten Durchlaufs; der Schritt läuft genau einmal neu, mit der Form des fremden Eintrags; die Validierung weist ab, Y bleibt, Zahl bleibt 1 | U mit gestellter Validierung am `MutationGuard`; E erst mit echter Validierung, siehe Satztabelle | `apply` übernimmt das fremde Token ohne neue Prüfung |
| P7 | `PSEUDO-E2E-024` (e): wie P4, in `prepare` kein nutzbarer Siegelschlüssel; Tresor mit einer anderen Ausnahme als `TransactionFailed`; am geführten D aus P18 die Schlüssel für den Vergleich nicht lesbar; danach je wieder nutzbar | `PSEUDONYMIZATION_UNAVAILABLE` aus `prepare`, kein Rückgriff auf O, kein Teilzustand; nach der Behebung wirkt N einmal; ein Ereignis `REJECTED` allein, wenn der Wächter abweist | U am Befehl und am Schritt; ungezählter Versuch siehe Satztabelle | ein Ausfall löst den Rückgriff auf O aus |
| P8 | Siegelschlüssel und Tresor aus P7 fallen erst in `apply` aus | wie P7, kein Rückgriff | U | Rückgriff nach begonnener Wirkung |
| P9 | Konflikt in `apply` an Siegelzeile, Suchschlüssel, Token; nach dem ersten Durchlauf ändert eine fremde Transaktion die Wahl; zweiter Konflikt | der ganze Schritt samt Wahl läuft genau einmal neu und wählt neu; danach `PSEUDONYMIZATION_UNAVAILABLE` | U | allein `apply` wird wiederholt; Wiederholung bis zur allgemeinen Höchstzahl; der Code verlässt die Wiederholung ohne `StepSourceFailure` |
| P14 | Eine gemeinsame Wiederholung: Siegelzeile, dann Suchschlüssel; Siegelzeile, dann Token in `record` | je `PSEUDONYMIZATION_UNAVAILABLE` nach zwei Durchläufen, kein Teilzustand; der erste Teil ist `PSEUDO-E2E-024` (h) | U, E | jede Ursache wird für sich einmal wiederholt |
| P15 | Konflikt an der Siegelzeile, in der Wiederholung ein Deadlock, danach Erfolg | der Schritt gelingt im dritten Durchlauf; der Deadlock folgt `SPEC-441` Nr. 2 e), alle Durchläufe zählen gegen dessen Höchstzahl | U | jeder zweite Konflikt endet mit `PSEUDONYMIZATION_UNAVAILABLE` |
| P17 | Erster Konflikt der Pseudonymisierung im letzten erlaubten Durchlauf: nach vier Deadlocks; mit `TRANSACTION_MAX_ATTEMPTS` 1 (`PSEUDO-E2E-024` (h), zweiter Lauf) | `PERSISTENCE_UNAVAILABLE` ohne weiteren Durchlauf und ohne Teilzustand | U; der zweite Teil auch E | Durchlauf über die Höchstzahl; Code `PSEUDONYMIZATION_UNAVAILABLE` |
| P16 | Token schon vergeben: beim Ziehen in `propose`; erst in `record`, weil es zwischen `propose` und `record` vergeben wurde | neues Token im selben Durchlauf, keine Wiederholung; der Schritt läuft genau einmal neu und zieht dann ein neues Token | U | `propose` meldet einen Konflikt; `record` schreibt ein anderes als das geprüfte Token |
| P10 | vorbereitete Form in einer anderen Transaktion oder an einem fremden Writer benutzt; Textausgabe des Vorbereiteten | abgewiesen ohne Wirkung; ohne Klartext | U | vorbereiteter Befehl ist übertragbar; eine fremde Komponente nimmt `NO_EFFECT` an |
| P11 | Befehl aus einer Activity (`execute`) mit neuem Wert, je D und T | wirkt wie P1 mit denselben Prüfungen | U | `execute` umgeht die Vorbereitung |
| P12 | `PSEUDO-E2E-024` (g): wie P3 mit D; die Identität von U trägt ihren Wert allein mit einer Form unter S1, danach ist S2 aktiv und S1 lesbar; zweiter Lauf mit einem Klartext, den keine Identität trägt | `OWN_ADVANTAGE_REJECTED` für N, es wirkt O; im zweiten Lauf wirkt N, und die gespeicherten Gleichheitsformen sind die der Prüfung | U, E | `propose` nennt allein die Form des aktiven Schlüssels; `propose` nennt keine Gleichheitsformen |
| P13 | Eindeutigkeit im Prozessbefehl: Klartext eines anderen Objekts ohne Vorteil für U, je D unter anderem Schlüssel und T | `UNIQUENESS_VIOLATED` schon in `prepare`, ohne Ereignis und ohne Tresorzustand | U | Prüfung erst in `apply`; Prüfung gegen die aktive Form allein |
| P18 | Gegenstück zu O20 aus slice-317: `UPDATE_OBJECT` setzt ein geführtes D einer verknüpften Identität nach einem Schlüsselwechsel auf denselben Klartext; Gegenfall: anderer Klartext | zugelassen: Der `MutationGuard` erhält die gespeicherte Form, die Prüfung eigener Vorteile und `record` die vorgesehene unter dem aktiven Schlüssel; Objektzustand und `applied` tragen sie, `version` steigt um 1, nie `NO_EFFECT`; Gegenfall `ATTRIBUTE_SOURCE_MANAGED` ohne neue Version und ohne neue Form | U, E | der Wächter erhält die vorgesehene Form; `record` schreibt die gespeicherte Form; die Prüfung eigener Vorteile oder `applied` erhält die gespeicherte Form |
| P19 | `TransactionFailed` der Art `UNAVAILABLE` aus dem Tresor in der Datenhaltung, je Tresoraufruf in `prepare` und in `apply`; danach wieder nutzbar; Ausfall bis zur Höchstzahl der Versuche | die Ausnahme erreicht den Prozesskern unverändert (`PERSISTENCE_UNAVAILABLE`), kein `CommandRejected`, kein Ereignis `REJECTED`, kein Rückgriff auf O, kein Teilzustand; der Durchlauf zählt als gescheiterter Versuch, nach der Behebung wirkt N genau einmal; mit erschöpften Versuchen `FAILED` | U; E mit einem SQL-Fehler der Tresorfunktion, dessen SQLSTATE kein Konflikt ist (nicht `40001`, nicht `40P01`), je einmal in `prepare` und in `apply` | `TransactionFailed` wird zu `PSEUDONYMIZATION_UNAVAILABLE` umgedeutet; der Durchlauf zählt nicht; `TransactionFailed` löst den Rückgriff auf O aus |
| P20 | N setzt einen `@Unique`-Wert, den ein anderes Objekt trägt und der U nützt, O einen freien ohne Vorteil; auf dem Weg von O folgt `END_ASSIGNMENT` für eine Rolle von U; je ein gewöhnliches, ein D- und ein T-Attribut | `OWN_ADVANTAGE_REJECTED` für N; Ergebnis, Audit und Log sind dieselben wie bei einem freien Wert mit demselben Vorteil (P3); es wirkt O mit `OWN_ADVANTAGE_FALLBACK`, die Rolle wird beendet, von N bleibt kein Zustand, auch nicht im Tresor | U, mit der wirklichen Vorbereitung | Eindeutigkeit bricht vor der Vorteilsprüfung ab; der Eindeutigkeitsfehler hängt an der Abweisung oder steht im Log |
| P20 a | wie P20, die Vorteilsprüfung von N scheitert mit `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`; zweiter Lauf ohne gebundene Rechteprüfung bei aktivem Modell | der Fehler der Prüfung bzw. `POLICY_UNAVAILABLE`, kein Rückgriff, kein gezählter Versuch | U | der Eindeutigkeitsfehler verdeckt den Ausfall; `checkActiveModel` läuft nach der Eindeutigkeit |
| P20 b | `execute` mit vergebenem Wert und Vorteil für U | `OWN_ADVANTAGE_REJECTED` mit dem Ereignis `REJECTED`, ohne Wirkung | U | `execute` meldet die Eindeutigkeit zuerst |

Den Code nach einem Konflikt (P9, P14, P17) prüft ein Fall an der Klasse, die im Prozesskern über die Wiederholung
entscheidet: Der zweite Konflikt endet mit `StepSourceFailure` um `PSEUDONYMIZATION_UNAVAILABLE`, der erste im letzten
erlaubten Durchlauf mit dem unveränderten `TransactionFailed`. Am Schritt und in E prüfen diese Zellen die Zahl der
Durchläufe, die neue Wahl und den fehlenden Teilzustand.

**Konflikte mit E:** Der Prozessschritt hält unter einem freigegebenen Modell die Rechtesperre, sodass kein Objektbefehl
desselben Mandanten dazwischen festschreibt. Die Fälle zu P14 und P17 legen Siegelzeile und Tresoreintrag deshalb in
einer zweiten Transaktion über die Speicherports an, ausgelöst beim Zugriff des Schritts auf die Schlüsselverwaltung.

**Ausfall des Tresors mit E:** Nach einem SQL-Fehler nimmt die PostgreSQL-Transaktion keine Anweisung mehr an. Ein
Rückgriff auf O endete dort mit demselben Ergebnis, und die Umdeutung des Codes zählt bis slice-633 denselben Versuch;
beide roten Mutationen zu P19 hält deshalb allein der Fall mit U. Mit E wird P19 rot, wenn der Durchlauf nicht zählt.

**Bekannte Grenze:** `processTransactionAttempts` setzt `TRANSACTION_MAX_ATTEMPTS` allein für den Prozesskern, obwohl
`SPEC-445` den Wert je Installation führt. Ohne Angabe gilt an jedem Baustein der Standardwert 5. Träger der
gemeinsamen Einstellung:
[slice-715](../open/slice-715-hoechstzahl-der-transaktionsversuche-je-installation-einstellen.md).

**Zusätzliche Läufe vor dem Review:** `make e2e-embedded` auf `53b779bb5` Exit 0 nach Abschnitt 2 und auf `6218e42f7`
Exit 0 nach Abschnitt 3.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-236` Nr. 1: `propose` schreibt nichts, nennt Form und bei D die Gleichheitsformen, sperrt und prüft zuerst die Siegelzeile | P2, P12; Ausfall P7 |
| `SPEC-236` Nr. 1: Eintrag gebunden nach Nr. 8 j), dessen Form ist die vorgesehene; ohne Eintrag ein neues Token | P3, P4 |
| `SPEC-236` Nr. 1: fehlende Zeile legt erst `record` an | P2, P5 |
| `SPEC-236` Nr. 1: `record` liefert stets die vorgesehene Form; Treffer auf Vorhandenes rollt zurück und wiederholt | P4, P6, P9 |
| `SPEC-236` Nr. 1: gilt allein in seiner Transaktion, gibt den Klartext nicht preis | P10 |
| `SPEC-237` Nr. 4: neues Token bei `record` erst in der Wiederholung | P9, P16 |
| `SPEC-237` Nr. 4: Suchschlüssel, Siegelzeile und Token teilen sich eine Wiederholung; jeder andere Fehler folgt `SPEC-441` Nr. 2 e) | P14, P15 |
| `SPEC-237` Nr. 4: erster Konflikt im letzten erlaubten Durchlauf | P17 |
| `PSEUDO-E2E-024` (h) | P14, P17 mit E |
| `SPEC-388` Nr. 1 b), `SPEC-235` Nr. 4: `afterEqualityForms` vor der Prüfung auf eigene Vorteile | P12 |
| `SPEC-253` Nr. 6 am Prozessbefehl | P13 |
| `SPEC-366` Nr. 1 a): Nachher mit der gespeicherten Form allein für die Wächter; geschrieben wird auch bei gleichem Klartext, Objektzustand und `applied` mit der Form unter dem aktiven Schlüssel | P18; T mit dem Token des Eintrags P1 |
| `SPEC-356` Nr. 7: gleicher Klartext eines geführten Attributs unverändert, ein anderer `ATTRIBUTE_SOURCE_MANAGED`, über `APPLY_COMMAND` wie über den Objektport | P18 |
| `SPEC-356` Nr. 7: fehlendes oder gescheitertes Vergleichsergebnis `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung | P7 am geführten D; scheitert der Vergleich mit `TransactionFailed`, P19 |
| `SPEC-236` Nr. 8 vor a): `TransactionFailed` ist kein Ausfall der Operation, bei jeder Tresoroperation | P19; `CONFLICT` P15 |
| `SPEC-401` Nr. 1 e) (2): pseudonymisiertes Attribut zulässig, nie `NO_EFFECT` | P1 |
| `SPEC-401` Nr. 3 b): `propose` vor den Prüfungen, `record` in `apply` | P2 bis P5, P12 |
| `SPEC-401` Nr. 3 b): Ausfall in Vorbereitung oder `apply` ohne Rückgriff | P7, P8, P19 |
| `SPEC-401` Nr. 3 b): Wiederholung umfasst den ganzen Schritt samt Wahl | P6, P9 |
| `SPEC-401` Nr. 3 b): `execute` außerhalb der Standwahl | P11 |
| `SPEC-401` Nr. 3 e) (3): Abweisung mit `PSEUDONYMIZATION_UNAVAILABLE` ist kein Versuch | Ausnahme: slice-633; der Code entsteht in P7 bis P9 |
| `SPEC-401` Nr. 3 e): Ausfall der Datenhaltung ist keine Abweisung und ein gescheiterter Versuch | P19 |
| `SPEC-401` Nr. 4 d): Rückgriff auf O allein bei `OWN_ADVANTAGE_REJECTED`; verworfener Versuch schreibt nichts | P3, P5, P7 |
| `SPEC-401` Nr. 4 d): Der eigene Vorteil und der Ausfall seiner Prüfung gehen der Eindeutigkeit vor | P20, P20 a; ohne Vorteil P13; Vorrang vor einer Validierung: Ausnahme slice-696, bis dahin endet ein Befehl unter aktiver Validierung danach mit `PORT_NOT_CONFIGURED` |
| `SPEC-440` Nr. 5: Vorrang auch bei `execute` | P20 b |
| `SPEC-401` Nr. 4 a) (2): Auswerten auf der Ereignisgrundlage legt keine Form an | Ausnahme: slice-641 |
| `PSEUDO-E2E-024` (a), (b), (c), (g) | P3, P4, P5, P12 mit E |
| `PSEUDO-E2E-024` (d), (e) | P6, P7 mit U; als Szenario slice-636 |
| `PSEUDO-E2E-024` (f) | Ausnahme: slice-641 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 1 (`VLT-CT-07` und `VLT-CT-01` bis `-06`) | Vorleistung: slice-638; hier bleiben sie grün (`make contract-test`, `make integration-test-blf-persistence-postgresql`) |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 2 (geschriebene Version, Referenzen, gemeinsamer Commit und Rollback, Wiederholung) | Prozessweg: P1, P4 mit E, P9 mit U; Objektport: slice-317; Lauf: slice-280 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 3 (Signaturen, Matrix, Gates) | `make gates`, `make spec-abdeckung` |
| DoD Prüfen und Schreiben getrennt / Prozessbefehl / Konflikt und Ausfall | P2, P4, P10 / P1, P3, P5, P11 bis P13, P18, P20 bis P20 b / P6 bis P9, P14 bis P17, P19 |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ObjectProcessObjectCommandsTest` „ein Prozessbefehl bildet auch mit gebundener Formbildung keine neue Form“ | `ObjectProcessObjectCommandsTest` „ein Prozessbefehl schreibt mit gebundener Formbildung die vorgesehene Form“ | `ObjectProcessObjectCommandsTest` „ein pseudonymisiertes Attribut ist nie NO_EFFECT“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
liegt in `done/`, und die Befunde F-7 (`SPEC-366` Nr. 1 a)) und F-8 (`SPEC-239` Nr. 4 b)) aus dessen
[Code-Review](../../../reviews/2026-12-23-slice-317-review.md) sind in der Spezifikation entschieden. Beides ist am
2026-12-23 erfüllt, F-7 und F-8 mit Commit `46e82e1a3`. Danach folgen
[slice-633](../in-progress/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
und der Prozessanschluss von [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md).

**Neben slice-617:** Dieser Slice kann beginnen, solange slice-617 gebaut wird, aber nicht vor ihm schließen.
`ProcessKernel.kt` gehört bis zu dessen Closure allein ihm; Abschnitt 3 aus §3 wartet deshalb, bis slice-617 auf
`main` liegt. Die Abschnitte 1 und 2 berühren von den Dateien aus dessen §3 allein `soll.tsv`, an anderen Zeilen; nach
dem Einarbeiten von `main` wird das Delta neu gelesen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): P6, P9, P14, P15 und P17 gehen mit `ProcessKernel.kt` und dessen Zeilen in
  `soll.tsv` in einen eigenen Slice vor slice-633.
- `in-progress` → `open` (blockiert): Die vorgesehene Form lässt sich nicht bilden, ohne in den Tresor zu schreiben.

**Konflikt erkennen:** Eine Änderung am Port braucht es nicht. Den Konflikt stellt das Framework selbst fest und
kennzeichnet ihn über `cause` von `TransactionFailed`; daran unterscheidet ihn der Prozesskern vom gewöhnlichen
`CONFLICT`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Zwischen `prepare` und `apply` hält der Schritt die Siegelzeile geteilt; ein wartender Abgleich des Schlüssels wartet
  so lange mit — **Ausgang:** entfallen. `SPEC-236` Nr. 7 a) verlangt die geteilte Sperre bis zum Commit, am Objektport
  wie hier. Der Abgleich wartet allein auf Transaktionen, die die Zeile beim Anfordern schon halten; spätere warten auf
  ihn (Nr. 7 e), `PERS-CT-09`). Neu ist allein, dass die Prüfungen des Schritts in diese Zeit fallen. Eine lange
  gehaltene Sperre verzögert den Wechsel, ohne Verlust von Daten; diesen Rest führt `THR-096`.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Closure, 2026-12-23.** Ein Prozess setzt mit `CREATE_OBJECT` und `UPDATE_OBJECT` neue Werte pseudonymisierter
Attribute. Geprüft wird genau die Form, die danach gespeichert wird; ein verworfener Befehl hinterlässt nichts im
Tresor.

- **Was hat funktioniert:** Die Abschnitte 1 und 2 liefen neben slice-617, ohne `ProcessKernel.kt` zu berühren. Das
  Startreview fand vor dem Bau, dass der Prozesskern den Code nach einem Konflikt nicht ausgibt; `StepConflicts` hat
  deshalb einen eigenen Unit-Test.
- **Was ging anders als geplant:**
  - F-1 (HIGH): Die Vorbereitung prüfte die Eindeutigkeit vor dem eigenen Vorteil. Ein vergebener Wert, der auch der
    auslösenden Person nützt, verhinderte so den Rückgriff auf die Ereignisgrundlage und damit einen Entzug. Der
    Architect hat den Vorrang festgelegt (`f07d9e92f`), der Code folgt ihm (`c4621a416`); P20 bis P20 b kamen hinzu.
  - Zwei Mutationen zu P19 bleiben gegen PostgreSQL grün, weil die Transaktion nach einem SQL-Fehler nichts mehr
    annimmt. Beide hält der Fall in `make test` (§3).
- **Berichte:** [Startreview](../../../reviews/2026-12-23-slice-650-startreview.md): 1 MEDIUM, 5 LOW, eingearbeitet.
  [Review der Abschnitte 1 und 2](../../../reviews/2026-12-23-slice-650-abschnitte-1-2-review.md) mit Nachschau: 1 HIGH,
  1 MEDIUM, 1 LOW, behoben; 2 INFO.
  [Schluss-Review](../../../reviews/2026-12-23-slice-650-abschnitt-3-review.md): mergereif, 2 LOW, 1 INFO.
  [Verifikation](../../../reviews/2026-12-23-slice-650-verifikation.md): bestätigt, 3 LOW, 1 INFO.
  G-1 (zugleich V-4), G-2, V-2 und V-3 sind mit `33d8f5dad` behoben, V-1 im Plan von slice-633 mit `22899f377`; G-3
  trägt slice-715.
- **Läufe zur Closure,** nach dem letzten Merge von `main` (`acd7a34b2`):

  | Lauf | Commit | Exit | Nachweis |
  |---|---|---|---|
  | `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung` | `3cb4a367e` | je 0 | Angabe des Koordinators; dazu Stempel und Matrix in `de168e5c4` |
  | `make gates` | `de168e5c4` | 0 | Gate-Nachweis nennt diesen Commit |
  | `make e2e-embedded` | `de168e5c4` | 0 | Laufnachweis: 264 Fälle, kein Fehler, keiner übersprungen |
  | `make keycloak-e2e-embedded`, danach | `de168e5c4` | 0 | Laufnachweis: 14 Fälle und der ganze Weg, kein Fehler, keiner übersprungen |

  Zwischen `3cb4a367e` und `de168e5c4` ändern sich allein Matrix und `stempel/`. Nach `de168e5c4` ändert die Closure
  allein Dateien unter `docs/` (`SPEC-542` Anm. 10 Nr. 6 b)). `tools/repo/stempel.sh check`, die Prüfung von
  `make stempel-check`, nennt keine Einheit ohne gültigen Stempel.

  Der Lauf `make gates` auf `main` nach dem Merge endete auf `f99b4e156` mit Exit 0, vor dem Push.
- **Lerneintrag, benannte Spec-Lücke:** `SPEC-401` Nr. 4 d) band den Rückgriff auf die Ereignisgrundlage an einen
  einzigen Fehlercode und sagte nicht, was gilt, wenn zugleich ein anderer Fehler vorliegt. Damit entschied die
  Reihenfolge der Prüfungen über einen Entzug. Geschlossen für die Eindeutigkeit in `SPEC-401` Nr. 4 d) und `SPEC-440`
  Nr. 5. Schema, Wächter und Validierung führt slice-699 (R2), die Reihenfolge zur Validierung slice-696.
- **Beobachtungs-Register:** neu
  [früherer Fehler](../observations/BEO-ALL/frueherer-fehler-verdeckt-den-rueckgriff/evidence/slice-650.md) (F-1).
  Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-650.md) (F-2, G-1),
  [Kotlin-Zeile über 120](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-650.md) (G-2),
  [Kopf hinter dem Diff](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/evidence/slice-650.md) (V-3) und
  [Nachweis ohne Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-650.md) (G-3).
- **Träger des Übrigen:**
  [slice-633](../in-progress/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
  (Zählung bei `PSEUDONYMIZATION_UNAVAILABLE`, samt den Fällen aus V-1),
  [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) (P6 mit echter
  Validierung als E9, `PSEUDO-E2E-024` (e) als E10),
  [slice-696](../in-progress/slice-696-validierungen-am-prozessbefehl-auswerten.md) (Validierungen am Prozessbefehl),
  [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) (`PSEUDO-E2E-024` (f)) und
  [slice-715](../open/slice-715-hoechstzahl-der-transaktionsversuche-je-installation-einstellen.md)
  (Höchstzahl je Installation).
- **Risiken aus §6:** eines, entfallen; Begründung dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-security`,
`blf-engine`, `blf-process` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
