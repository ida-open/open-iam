# Slice slice-696: Validierungen am Prozessbefehl auswerten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h) ·
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-461` Nr. 3 a) bis d) und f), Nr. 6 · `SPEC-401` Nr. 1, Nr. 2, Nr. 3 b) und e), Nr. 4 d)
· `SPEC-440` Nr. 5 · `SPEC-123`, „Ausgewertete Regeln“ a) bis c) · `SPEC-340` Nr. 3 d) · `SPEC-402` Nr. 7 f) — gelesen,
nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-696.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ändert ein Prozess ein Objekt oder eine nicht verwaltete Relation, gelten dieselben Validierungen wie bei
der Änderung durch eine Person. Eine verletzte Validierung verhindert die Änderung, und das Audit nennt sie. Ein eigener
Vorteil geht dabei vor: Verletzt der gesperrte Stand N eine Validierung und nützte er der auslösenden Person, wirkt der
Stand des Ereignisses O.

**Ausgangslage:** [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) wertet
Validierungen allein an den Objektbefehlen aus. Ein Prozessbefehl auf einen Typ mit aktiver `REJECT`-Regel ist dort
gesperrt: Er endet ohne Wirkung mit `PORT_NOT_CONFIGURED`. Das gilt auch für `DELETE_RELATION`; bis zu diesem Slice
scheitert damit auch ein Entzug durch einen Prozess an solchen Typen. Dieser Slice ersetzt die Sperre durch die
Auswertung. Die Zelle PB-1 aus slice-302 kehrt sich um: Eine Regel, die nicht zutrifft, lässt den Befehl jetzt wirken
(A1, A2). PB-2 bis PB-5 bleiben grün, ebenso die Zellen S1 bis S6 zu den beiden Sichten.

**Urheber der gelesenen Stände:** Eine Person kann eine Validierung öffnen, indem sie ein verbundenes Objekt ändert. Die
Urheber jedes Stands, den eine Validierung am Prozessbefehl liest, gehen deshalb in die Prüfung auf eigene Vorteile und
in die Wirkung ein. Die gelesenen Stände stehen vor der Vorteilsprüfung fest; das Ergebnis der Validierung wird erst
danach gemeldet. Scheitert schon das Ermitteln, wirkt der Befehl nicht. Am Objektport zählt weiter allein der aufrufende
Principal.

**Reihenfolge in der Vorbereitung:** Zuerst liest sie Zielobjekte und Beziehungen für beide Sichten, danach die Urheber
dieser Stände. Dann folgen Vorteil, Eindeutigkeit und Validierung. Die Validierung rechnet auf den schon gelesenen
Werten und liest nicht erneut (`SPEC-402` Nr. 7 d)): Verbundene Objekte sind nicht gesperrt, und eine zweite Lesung
könnte den Wert einer Person nutzen, die in der Vorteilsprüfung fehlt.

**Im Code:** `ObjectProcessObjectCommands.kt` und `ObjectProcessRelationCommands.kt` lesen und rechnen die
Validierungen in der Vorbereitung vor der Vorteilsprüfung (`CommandValidation.read`) und melden ihr Ergebnis hinter
der letzten Prüfung (`CommandValidation.report`); `execute` ist `apply` nach `prepare`. `ObjectValidations.kt` nennt
die gelesenen Stände. `ObjectComponent` reicht die Validierungen an beide Handler, `Basiskomposition` und
`BlfModelComposition` binden sie.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Vergleich pseudonymisierter Werte über Gleichheitsformen —
  [slice-704](../done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) bindet ihn
  danach an beide Wege.
- Keine ungezählte Wiederholung bei `PSEUDONYMIZATION_UNAVAILABLE` —
  [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md).
  Dieser Slice
  hält allein fest, dass der Code keinen Rückgriff auf O auslöst.
- Kein `DECIDE` und kein `REQUEST_ACTION` —
  [slice-303](../in-progress/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md).
- Keine Szenarien `PSEUDO-E2E-024` (d) und (e) —
  [slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
- Kein eigener Vorteil einer neuen, ruhenden Beziehung —
  [slice-623](../open/slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md).
- Kein Weiterlaufen mit O, wenn N ohne eigenen Vorteil an einer Validierung scheitert, und keines nach einem endgültigen
  eigenen Vorteil ([ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md)) —
  [slice-699](../open/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md). Er folgt auf diesen Slice.
- Keine Validierung bei `ASSIGN_ROLE`, `END_ASSIGNMENT` und `REQUEST_ASSIGNMENT`: Sie schreiben keine nicht verwaltete
  Relation (`SPEC-461` Nr. 3 a)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Objektbefehle:** `CREATE_OBJECT` und `UPDATE_OBJECT` eines Prozesses werten die Validierungen am vorgesehenen
      Stand aus. Eine Verletzung ist `CommandRejected` mit `VALIDATION_RULE_REJECTED`, ohne Teilzustand.
- [x] **Relationsbefehle:** Dasselbe gilt für `CREATE_RELATION`, `DELETE_RELATION` und `REPLACE_RELATION` am
      Objekt der Quelle.
- [x] **Eigener Vorteil:** Die Urheber der gelesenen Stände zählen (D2a bis D2n). Verletzt N eine Validierung und bringt
      einen eigenen Vorteil, wirkt O (`OWN_ADVANTAGE_FALLBACK`); fällt die Vorteilsprüfung aus, gilt ihr Fehler.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Bestand: PB-2 bis PB-5 und S1 bis S6 aus slice-302 bleiben grün. PB-1 ersetzen A1 und A2; „Fall → Ziel“ in §3
      nennt jeden Fall, der wegfällt oder den Namen wechselt (`make umzugsbilanz`).
- [x] `docs/user/regelpakete.md` nennt die Folgen: Validierungen gelten auch für Prozesse. Wer einen gelesenen Stand je
      geschrieben hat, wird als Begünstigter abgewiesen. Liest eine Validierung einen Stand mit unbekannten Urhebern,
      entzieht ein Prozess nur noch, bis zwei Personen den Stand bestätigt haben. Der Hinweis auf die Sperre aus
      slice-302 entfällt.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert Dateien unter `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die
      Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Ändert der Diff entgegen §3 den Start oder die Verdrahtung der Komposition, fährt der Implementer
      `make e2e-embedded` einmal zusätzlich vor dem Review; die Läufe an der Closure bleiben geschuldet.
- [x] `make gates` grün: Exit 0 auf `db82d1e7d` und auf `main` auf `0a8038a95`, siehe §7.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessObjectCommands.kt` | update | gelesene Stände vor der Vorteilsprüfung, Auswertung nach Vorteil und Eindeutigkeit statt der Sperre; `evaluations` am Ereignis; KDoc „Grenze“ |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectProcessRelationCommands.kt` | update | gelesene Stände vor, Auswertung nach der Vorteilsprüfung statt der Sperre; `evaluations` am Ereignis; KDoc „Grenze“ |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` | update | allein das KDoc „Grenze“ zu `processCommands`; die Bindung besteht |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectValidations.kt` (mit `CommandValidation`), `ValidationReads.kt`, `ValidationRules.kt` | update | nennen die gelesenen Stände, lesen und rechnen getrennt; `checkProcess` entfällt |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ProcessCommandChecks.kt` | update | vereinigt die Urheber der gelesenen Stände mit denen des Befehls |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` | update | `position` wird `internal`; `ValidationReads` bildet damit die gelesenen Positionen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RelationExpressionReads.kt` | update | ein gescheiterter Pfad behält die bis dahin gelesenen Kantenmengen |
| `ProcessValidationFixture.kt`, `ProcessValidationTest.kt`, `ProcessValidationCausesTest.kt`, `ProcessValidationPathCausesTest.kt` (`blf-engine`), `ObjectValidationFixture.kt` | neu, update | Zellen der Stufe Unit: Auswertung (A, B1, D1) und Urheber (D2), beide Handler über Objekten mit Beziehungen; die vorhandene Fixture bekommt Rechtevergleich und Eingriffe zwischen den Lesungen |
| `ProcessValidationLockTest.kt`, `ProcessValidationLockRelationTest.kt` (`blf-engine`) | umbenannt, update | werden `ProcessValidationOrderTest`, `ProcessValidationOrderRelationTest`: PB-2 bis PB-5 und A8; PB-1 entfällt; dazu das KDoc in `ValidationPackages.kt` |
| `ProcessValidationKernelWorld.kt`, `ProcessValidationStepTest.kt`, `ObjectPortKernelFixture.kt` unter `blf/testing/blf-testing/src/test/` | neu, update | W1 bis W5, B2, B3 und die Läufe von A7 und D2a mit Aussage zu Rückgriff oder `FAILED`: der Kern mit den wirklichen Handlern für Objekt- und Relationsbefehle und gebundenen Validierungen |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessValidierungPostgresTest.kt` (neu), `ValidierungDurchstichTest.kt` (aus slice-302), `ObjektFallbackFixture.kt`, `ProzessRechteFixture.kt`, `MutationRightsFixture.kt` | update | Zellen der Stufe E2E; die Prüfaufbauten bekommen einen Relationsbefehl, eigene Regelpakete und den Blick auf Versuche und Audit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/MutationRightsBackgroundPostgresTest.kt` | update | KDoc des Falls „nach der abgewiesenen eigenen Berechnung endet die Rolle aus dem Stand des Ereignisses“: `x_display_name` ergibt beim Ereignis „gesperrt“; „nein“ ist das Ergebnis der Regel (aus slice-651, §6) |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessKorrelationDurchstichTest.kt` | update | Der Zähler der Verbindungsleihen lässt den Faden des Archivtransports aus. Dessen Leihen fielen im ersten vollen E2E-Lauf in die Messung; der Fehler bestand schon auf `main` und hängt nicht an diesem Slice |
| `docs/user/regelpakete.md` | update | Folgen für Prozesse nach §2 |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

### Verfeinerung am Code

Gelesen am Stand `9c49f9210`.

1. **Lesen:** `prepare` stellt nach Plan und `MutationGuard` fest, ob der Befehl wirkt. Wirkt er, lädt
   `ObjectValidations` die aktiven Stände, liest für jede zutreffende Regel beide Sichten und hält sie fest. Ein
   Ladefehler und eine fehlende Bindung enden hier, vor der Vorteilsprüfung (A7, A8).
2. **Rechnen:** Im selben Aufruf rechnet `ValidationRules` auf den festgehaltenen Sichten. Das Ergebnis (Auswertungen,
   Befunde oder Fehler) bleibt im Objekt der Lesung und wird noch nicht gemeldet. Eine zweite Lesung gibt es damit
   nicht. Allein `PSEUDONYMIZATION_UNAVAILABLE` wird sofort gemeldet: `SPEC-401` Nr. 4 d) nimmt den Code vom Vorrang des
   eigenen Vorteils aus (W5).
3. **Stände:** Je `attr`-Knoten der Regel die Position am Objekt oder an jedem Ziel des Pfads, je Pfad jede
   durchlaufene Kantenmenge, aus beiden Sichten. Es fehlen die vom Befehl genannten Positionen, auch wenn ein Pfad zum
   Objekt zurückführt, und jeder Stand eines Objekts, das der Befehl anlegt.
4. **Urheber:** Danach vereinigt `ProcessCommandChecks.reading` die Mengen dieser Stände mit denen des Befehls. Mit
   `unknown` endet jeder Befehl außer `DELETE_RELATION` mit `CAUSES_MISSING`. Aus der vereinigten Menge entstehen die
   auslösenden Urheber und die `causes` der Wirkung.
5. **Melden:** Nach Vorteil und Eindeutigkeit trägt der Handler die Auswertungen in das Abweisungsziel ein und meldet
   Fehler oder Befunde; bei Erfolg stehen sie am `WriteContext`.

`ObjectComponent` liest und rechnet weiter je Regel in einem Zug.

**Träger der E2E-Anteile:** `ValidierungDurchstichTest` führt A1, A2, A7 und D1, `ProzessValidierungPostgresTest` W1,
W2, B3, D2a und die Rollenbefehle aus A9, je mit eigenem Vorteil bzw. Urheber für den Objekt- und den Relationsbefehl.
B3 steht dort, weil erst `ProzessRechteFixture` die Uhr stellt. Die Klasse ist neu, weil
`ProzessStandwahlPostgresTest` mit ihnen über der Klassengrenze von `make solid-check` läge.

**Abweichung zu A9:** `blf-engine` kennt `ASSIGN_ROLE` und `END_ASSIGNMENT` nicht. Ihren Teil trägt ein Fall der Stufe
E2E in `ProzessValidierungPostgresTest`, den Teil zum Ziel ein Unit-Fall.

**Zu A7:** Neben der Validierung lädt auch der gebundene Rechtevergleich die aktiven Regelstände und weist denselben
Ladefehler vorher ab. Der Unit-Fall fährt deshalb zusätzlich ohne Rechtevergleich; dort lädt allein die Validierung.
Führt O zum selben Befehl, lädt er denselben Stand und scheitert gleich; die Mutation „der Ladefehler führt zu O“
bleibt dort ohne Folge. Liegt O auf einem anderen Weg, wechselt der Schritt den Weg, ohne zu laden. Diese Lage hat je
Befehlsart einen eigenen Lauf in `ProcessValidationStepTest`, der unter der Mutation rot wird. In der Stufe E2E lädt
außerdem die Ereignisannahme des Prozesskerns jeden aktiven Stand; der Fall wird dort erst rot, wenn alle diese
Stellen den Ladefehler übergehen.

**Zu W5:** `PSEUDONYMIZATION_UNAVAILABLE` aus der Validierung ist an Objekt- und Relationsbefehl `CommandRejected`
ohne Ereignis (`SPEC-401` Nr. 3 e) (3)); ein Unit-Fall hält das je Befehl außer `CREATE_OBJECT`. Die Wiederholung ohne
Versuch baut
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md).

**Zu B3:** Die Mutation „die Abweisung ist als Ergebnis aufgezeichnet“ fuhr der Reviewer; „eine Verletzung ueber alle
Versuche endet FAILED und eine behobene wirkt einmal“ wurde rot
([Review](../../../reviews/2026-12-24-slice-696-review.md)).

**Prüferlisten von `make process-proof-check`:** nach diesem Plan ohne Änderung. Ändert der Bau doch `ProcessKernel`,
`ProcessCommandStep` oder den Konstruktor von `Basiskomposition`, zieht er `tools/repo/process-proof/soll.tsv` nach und
liest das Delta vor dem Fortschreiben; ein dort herausgezogener Körper kommt in die Namenslisten von
`JvmProofPolicy.java`.

### Fall → Ziel

Den Vertrag der beiden PB-1-Fälle, die Abweisung mit `PORT_NOT_CONFIGURED`, löst die Auswertung ab; ihre Ziele halten
die Befehlsarten und den unveränderten Bestand nach der Abweisung.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessValidationLockTest` „ein wirksamer Objektbefehl auf einen Typ mit aktiver Validierung endet mit PORT_NOT_CONFIGURED“ | `ProcessValidationTest` „Objektbefehle schreiben am zugelassenen neuen Wert und weisen am verletzten ab“ | Ziel hält alles |
| `ProcessValidationLockTest` „ohne aktive Validierung fuer den Typ schreibt der Objektbefehl“ | `ProcessValidationOrderTest` „ohne aktive Validierung fuer den Typ schreibt der Objektbefehl“ | Ziel hält alles |
| `ProcessValidationLockTest` „ein Objektbefehl ohne Wirkung bleibt bei aktiver Validierung NO_EFFECT“ | `ProcessValidationOrderTest` „ein Objektbefehl ohne Wirkung bleibt bei aktiver Validierung NO_EFFECT“ | Ziel hält alles |
| `ProcessValidationLockTest` „der eigene Vorteil geht der Sperre vor und O ohne Wirkung wird vorbereitet“ | `ProcessValidationOrderTest` „der eigene Vorteil geht der Validierung vor und O ohne Wirkung wird vorbereitet“ | Ziel hält alles |
| `ProcessValidationLockTest` „ein vergebener Wert geht der Sperre vor“ | `ProcessValidationOrderTest` „ein vergebener Wert geht der Validierung vor“ | Ziel hält alles |
| `ProcessValidationLockTest` „ohne gebundene Validierungen sperrt jeder aktive Regelstand den Objektbefehl“ | `ProcessValidationOrderTest` „ohne gebundene Validierungen weist jeder aktive Regelstand den Objektbefehl ab“ | Ziel hält alles |
| `ProcessValidationLockRelationTest` „ein wirksamer Relationsbefehl mit aktiver Validierung der Quelle endet mit PORT_NOT_CONFIGURED“ | `ProcessValidationTest` „Relationsbefehle zaehlen die neue Beziehung mit und die entfernte nicht“ | Ziel hält alles |
| `ProcessValidationLockRelationTest` „ohne aktive Validierung fuer den Typ der Quelle schreibt der Relationsbefehl“ | `ProcessValidationOrderRelationTest` „ohne aktive Validierung fuer den Typ der Quelle schreibt der Relationsbefehl“ | Ziel hält alles |
| `ProcessValidationLockRelationTest` „ein Relationsbefehl ohne Wirkung bleibt bei aktiver Validierung NO_EFFECT“ | `ProcessValidationOrderRelationTest` „ein Relationsbefehl ohne Wirkung bleibt bei aktiver Validierung NO_EFFECT“ | Ziel hält alles |
| `ProcessValidationLockRelationTest` „der eigene Vorteil geht der Sperre vor und O ohne Wirkung wird vorbereitet“ | `ProcessValidationOrderRelationTest` „der eigene Vorteil geht der Validierung vor und O ohne Wirkung wird vorbereitet“ | Ziel hält alles |
| `ProcessValidationLockRelationTest` „ohne gebundene Validierungen sperrt jeder aktive Regelstand den Relationsbefehl“ | `ProcessValidationOrderRelationTest` „ohne gebundene Validierungen weist jeder aktive Regelstand den Relationsbefehl ab“ | Ziel hält alles |
| `ValidierungDurchstichTest` „ein Prozessbefehl schreibt nicht auf einen Typ mit aktiver Validierung“ | `ValidierungDurchstichTest` „Prozessbefehle wirken am zugelassenen neuen Stand und weisen am verletzten ab“ | Ziel hält alles |

### Umfang und Matrix

**Größe:** 27 Kotlin-Dateien, davon neun im Hauptcode, 32 Zellen, drei Liefer-Punkte.

**Zustandsraum:** Befehlsart (fünf) × Ergebnis der Validierung (zugelassen, verletzt, Auswertungsfehler, keine Regel,
keine Wirkung) × Weg (Standwahl mit `prepare`/`apply`, `execute`) × eigener Vorteil (nein, ja, Prüfung fällt aus) ×
Eindeutigkeit (frei, verletzt) × gelesener Stand (von der begünstigten Person, von einer anderen, unbekannt, leere
Kantenmenge, hinter einer ruhenden Beziehung, am Objekt selbst, vom Befehl selbst geschrieben, während der Vorbereitung
geändert). Rangfolge: eigener Vorteil vor
Eindeutigkeit vor Validierung.

U ist die auslösende Person, N der gesperrte Stand, O der Stand des Ereignisses. In D2a bis D2n ist Z ein verbundenes
Objekt, dessen Wert die Validierung liest; dort löst P den Prozess aus, U und V sind weitere Personen. In B3, W2, W5,
D1 (Abweisung), D2a, D2c, D2g bis D2n und den E2E-Läufen von A1 und A2 mit verletzter Validierung folgt auf dem Weg
von O kein
Entzug; nur dann bleibt es nach
[ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) bei dieser Erwartung. Folgt einer, trägt
den Fall [slice-699](../open/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A1 | `CREATE_OBJECT` und `UPDATE_OBJECT`, je zugelassen und verletzt; die Regel liest den neuen Wert | zugelassen: geschrieben; verletzt: `CommandRejected` mit `VALIDATION_RULE_REJECTED`, kein Objekt, keine Version, kein Ereignis der Änderung; der angelegte Stand führt allein die Urheber der Instanz und der geschriebenen Werte | Unit, E2E | keine Auswertung; sie liest den gespeicherten Wert; das angelegte Objekt bringt `unknown` ein |
| A2 | `CREATE_RELATION` und `DELETE_RELATION`, je zugelassen und verletzt; die Regel zählt die Beziehungen der Quelle | wie A1, die neue Beziehung zählt mit, die entfernte nicht | Unit, E2E | ein Relationsbefehl ist ausgenommen; `DELETE_RELATION` gilt als Entzug ohne Validierung |
| A3 | `REPLACE_RELATION`, verletzt allein der Zwischenstand; verletzt der Endstand | geschrieben, eine Auswertung je Regel; abgewiesen, die bisherige Beziehung bleibt | Unit | Auswertung nach dem Entfernen vor dem Anlegen |
| A4 | Zwei Pakete, zwei Regeln verletzt, eine nicht zutreffend, eine ohne `when` | alle ausgewertet; `rejections` nach `packageId`, `ruleId` | Unit | Abbruch nach der ersten; Folge der Aktivierung |
| A5 | Befehl ohne Wirkung an einem Objekt, das eine Validierung verletzt; `UPDATE_OBJECT`, `CREATE_RELATION`, `DELETE_RELATION`, `REPLACE_RELATION`; eigener Lauf: U schrieb Z, das die Validierung liest | `NO_EFFECT`, keine Auswertung, kein Ereignis; U steht danach nicht an den genannten Positionen | Unit | die Auswertung läuft vor der Entscheidung über die Wirkung; die Stände der Validierung zählen auch ohne Wirkung |
| A6 | Ruhende Beziehung: Die Validierung lehnt allein in einer Sicht ab, je Sicht ein Lauf. Eigener Lauf: Ausdruck scheitert (`EVALUATION_ERROR`). Beides auch bei `DELETE_RELATION` | `VALIDATION_RULE_REJECTED` bzw. `EVALUATION_ERROR`, nichts geschrieben | Unit | allein eine der beiden Sichten zählt; der Fehler gilt als „nicht verletzt“ |
| A7 | Regelstand nicht ladbar | keine Wirkung; der Versuch erfasst die Ladeabweisung wie am Objektport. Nützt N zugleich U: gleich, kein Rückgriff auf O | Unit, E2E | der Ladefehler gilt als leerer Regelbestand; der Ladefehler führt zu O |
| A8 | Handler ohne gebundene Validierungen, mit und ohne aktiven Regelstand | `PORT_NOT_CONFIGURED`, keine Wirkung; ohne Regelstand geschrieben | Unit | fehlende Bindung schreibt |
| A9 | `ASSIGN_ROLE` und `END_ASSIGNMENT` mit verletzter Validierung auf `identity`; `CREATE_RELATION`, deren Ziel eine Validierung verletzt, die Quelle nicht | alle wirken, keine Auswertung an `identity` bzw. am Ziel | E2E (Rollenbefehle), Unit (Ziel) | die Auswertung hängt am gemeinsamen Befehlsweg; das Ziel wird geprüft |
| B1 | Objektbefehl verletzt Eindeutigkeit und Validierung, ohne Vorteil | `UNIQUENESS_VIOLATED` ohne Ereignis, auch wenn die Validierung mit `EVALUATION_ERROR` endete | Unit | Validierung vor Eindeutigkeit |
| B2 | Befehl über `execute` (anderer Auslöser als `ObjectChanged.v2`), je Handler zugelassen und verletzt | wie A1 und A2; verletzt gilt der Versuch als gescheitert | Unit | allein `prepare` der Standwahl wertet aus |
| B3 | Verletzung über alle Versuche; Verletzung, die vor dem zweiten Versuch behoben ist; auf dem Weg von O folgt kein Entzug | nach dem letzten Versuch `FAILED`; der zweite Versuch wirkt genau einmal; keine Aufzeichnung der `commandId` vor der Wirkung | Unit, E2E | ungezählte Wiederholung; die Abweisung ist als Ergebnis aufgezeichnet |
| W1 | N verletzt eine Validierung und nützt U, O nicht; je ein Objekt- und ein Relationsbefehl | O wirkt (`OWN_ADVANTAGE_FALLBACK`), der folgende `END_ASSIGNMENT` für U wirkt; von N bleibt kein Zustand | Unit, E2E | **die Validierung bricht vor der Vorteilsprüfung ab** |
| W2 | dieselbe Verletzung ohne Vorteil; auf dem Weg von O folgt kein Entzug | `VALIDATION_RULE_REJECTED`, kein Rückgriff, gescheiterter Versuch | Unit, E2E | jeder Fehler von N führt zu O |
| W3 | N verletzt eine Validierung, die Vorteilsprüfung fällt aus: `POLICY_UNAVAILABLE`, `POLICY_LIMIT_EXCEEDED` | deren Fehler, kein Rückgriff, kein gezählter Versuch | Unit | der Validierungsfehler verdrängt den Ausfall |
| W4 | N nützt U, und die Validierung endet mit `EVALUATION_ERROR` bzw. `EVALUATION_BUDGET_EXCEEDED` | O wirkt | Unit | allein `VALIDATION_RULE_REJECTED` tritt hinter den Vorteil zurück |
| W5 | Rückgriff auf O, O verletzt selbst eine Validierung; N endet mit `PSEUDONYMIZATION_UNAVAILABLE` (gestellter Fehler). Auf dem Weg von O folgt kein Entzug | `VALIDATION_RULE_REJECTED` für O, keine Wirkung; kein Rückgriff | Unit | O wirkt ungeprüft; der Ausfall führt zu O |
| D1 | Audit bei Erfolg, bei Abweisung je Versuch und nach dem Rückgriff | `evaluations` nennt jede Validierung des gewählten Kandidaten, auch ohne Treffer, und das Berechtigungsmodell, wenn es in der Vorteilsprüfung eine Frage entschied; am Ereignis zu `OWN_ADVANTAGE_REJECTED` steht allein das Modell; Abweisung `REJECTED` mit Code und abweisender Regel, Handelndem, Paket und `decisionId` der Instanz; kein Attributwert in Audit und Fehler; der Slice fügt keine Logausgabe hinzu | Unit, E2E | Auswertungen fehlen; das Modell fehlt am Erfolg; die Validierung läuft vor der Vorteilsprüfung; die von N stehen am Ereignis von O; der Wert steht im Fehler |
| D2a | U ändert Z so, dass die Validierung nicht mehr abweist; P löst den Prozess aus. Er schreibt U einen Wert, der ein Recht gibt; N und O lesen Z. Eigener Lauf: `CREATE_RELATION` legt eine Beziehung an, die U ein Recht gibt. Danach folgt auf dem Weg von O kein Entzug | `OWN_ADVANTAGE_REJECTED`, `FAILED` ohne Wiederholung, nichts geschrieben | Unit, E2E | die Menge von Z ist nicht vereinigt; sie ist erst nach der Vorteilsprüfung vereinigt; je Handler |
| D2b | wie D2a, begünstigt ist V | gelingt; Ereignis und geschriebener Stand führen U | Unit | die Menge geht nur in die Prüfung ein, nicht in die Wirkung |
| D2c | die Validierung trifft nicht zu; ihr Pfad ist leer, weil U die Beziehung entfernte; auch hier folgt kein Entzug | wie D2a | Unit | nur Stände abweisender Validierungen zählen; die leere Kantenmenge ist ausgelassen |
| D2d | der Stand von Z trägt `unknown`; `UPDATE_OBJECT` und `DELETE_RELATION` | `CAUSES_MISSING`; das Entfernen gelingt und trägt `unknown` weiter | Unit | `unknown` geht beim Vereinigen verloren |
| D2e | U schrieb früher das Attribut, das der Befehl jetzt überschreibt; die Validierung liest nur dieses | gelingt | Unit | der alte Stand der geschriebenen Position zählt |
| D2f | U öffnet die Validierung über Z, V schreibt selbst am Objektport zugunsten von U | gelingt, Urheber ist allein V | Unit | die Vereinigung gilt auch am Objektport |
| D2g | Zusatz nach `SPEC-402` Nr. 7 f): Z ist allein über eine ruhende Beziehung erreichbar, sonst wie D2a, auch hier ohne folgenden Entzug | wie D2a | Unit | allein die Sicht ohne ruhende Beziehungen bringt Stände ein |
| D2h | wie D2a, aber U ändert Z erst während der Vorbereitung; je Handler zwei Läufe: (a) nach der Lesung der Urheber, (b) zwischen der Lesung des Werts und der seiner Urheber | (a) die Validierung sieht den alten Wert und weist mit `VALIDATION_RULE_REJECTED` ab; (b) ebenso der alte Wert, und U zählt als Urheber: `OWN_ADVANTAGE_REJECTED` | Unit, Speicher mit Eingriff zwischen den Lesungen | die Auswertung liest nach der Vorteilsprüfung erneut; die Urheber werden vor dem Wert gelesen |
| D2i | wie D2a, die Validierung liest statt Z ein Attribut des Objekts selbst, das U früher schrieb und der Befehl nicht schreibt; `UPDATE_OBJECT`, `CREATE_RELATION` | wie D2a | Unit | allein Stände über Pfade zählen |
| D2j | wie D2a über einen zweistufigen Pfad; U änderte die Beziehung am ersten Schritt, die am zweiten oder den Wert am Ende, je ein Lauf; hier und in D2k bis D2m je `UPDATE_OBJECT`, `CREATE_RELATION`, `DELETE_RELATION` | `OWN_ADVANTAGE_REJECTED`, nichts geschrieben | Unit | nur die letzte Kantenmenge zählt; nur die erste; nur Ziele einstufiger Pfade zählen |
| D2k | zwei Validierungen; U schrieb den Wert, den allein die zweite liest | wie D2j | Unit | nur die Stände der ersten Validierung zählen |
| D2l | Pfad mit zwei Zielen; U schrieb den Wert des zweiten | wie D2j | Unit | nur das erste Ziel zählt |
| D2m | die Validierung liest `$id` des Ziels; U legte es an | wie D2j | Unit | `$id` am Ziel zählt nicht |
| D2n | die Lesung des Ziels scheitert mit `EVALUATION_BUDGET_EXCEEDED`; U schrieb die Kantenmenge davor; `UPDATE_OBJECT`, `CREATE_RELATION` | wie D2j | Unit | ein gescheiterter Pfad verliert seine Kantenmengen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-461` Nr. 3 a): Anlegen und Ändern, Relation anlegen und entfernen, gleich wer schreibt; am neuen Stand | A1 bis A3, B2 |
| a), Satz aus slice-302: ohne Wirkung keine Auswertung, auch keine Urheber der Validierung | A5 |
| b): `when` wahr oder fehlend; alle Validierungen; `rejections`; Reihenfolge nach der Eindeutigkeit; nichts gespeichert | A4 · A4 · A4 · B1 · A1, A2 |
| c): Relation, die nicht beim Objekt beginnt | A9 |
| Nr. 6: Fehler der Auswertung | A6 |
| d): `DELETE_RELATION` und `REPLACE_RELATION` eines Prozesses bleiben geprüft | A2, A3 |
| e): Zurückschreiben | Ausnahme: kein Befehl eines Prozesses |
| `SPEC-401` Nr. 3 b): Vorbereitung führt alle fachlichen Prüfungen aus und schreibt nichts | A1, W1 |
| Nr. 3 e): `CommandRejected` mit `event`; Rollback; keine Aufzeichnung; Folge nach `retryPolicy` | A1, D1; A1, B2; B3; B3 |
| Nr. 3 e) (1): gefangene Ausnahme und frühere Befehle einer Activity | Ausnahme: [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md); der Prozesskern führt noch keine Activity aus |
| Nr. 3 e) (3): Ausfall der Vorteilsprüfung ohne Versuch | W3 |
| Nr. 3 e) (3): `PSEUDONYMIZATION_UNAVAILABLE` ohne Versuch | Ausnahme: [slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md); kein Rückgriff W5 |
| Nr. 4 d) mit `SPEC-440` Nr. 5: der eigene Vorteil und der Ausfall seiner Prüfung gehen der Validierung vor, sonst gilt der zuerst gefundene Fehler | W1, W3, W4; W2 |
| `SPEC-123`, „Ausgewertete Regeln“ a) bis c) | D1; ausgeführte `EVALUATE_RULE` der Instanz [slice-303](../in-progress/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) |
| `SPEC-041` i): Ladeaudit | A7 |
| `SPEC-402` Nr. 7 f), `SPEC-401` Nr. 2: gelesene Positionen und Kantenmengen, auch leere, gleich ob zutreffend; geschriebene Position; vor der Vorteilsprüfung; allein am Prozessbefehl | D2a bis D2c, D2i bis D2n; D2e; D2a; D2f |
| `SPEC-402` Nr. 7 d): Urheber nach dem Wert, in derselben Transaktion | D2h |
| Nr. 7 f): beide Sichten; ein angelegtes Objekt bringt keine Menge mit | D2g; A1 |
| `SPEC-402`: `unknown` | D2d |
| [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 5 | W1, W2 |
| [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), Fitness Function, Zeile „Prozess-Durchstich“ (E2E): N ohne Wirkung scheitert am eigenen Vorteil; wirksames O ohne Rest von N; endgültig abgewiesenes O | Bestand: `ProzessStandwahlPostgresTest` „die Fallback-Probe gleicht der alleinigen Ausfuehrung von O“; W1; D2a, dazu W5 in Unit |
| Fitness Function, übrige Zeilen: Herkunft, Wegwechsel, Folgeinstanz, Zulassung, Rollback | Ausnahme: Dieser Slice ändert sie nicht; ihre Fälle bleiben im Bestand grün |
| DoD Objektbefehle / Relationsbefehle / Vorrang | A1, A4 bis A9, B1 bis B3, D1 / A2 bis A6, D1 / W1 bis W5, D2a bis D2n |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md),
[slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md),
[slice-650](../done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) und
[slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) liegen in
`done/`, die
Klarstellung zu `SPEC-402` Nr. 7 f) und `SPEC-401` Nr. 2 vom 2026-12-23 liegt auf `main`, und der Operator hat den Bau
freigegeben (erfüllt am 2026-12-24). §3 ist gegen `main` am Stand `e51c80c4b` gelesen; die
Befunde F-1 bis F-7 des [Startreviews](../../../reviews/2026-12-24-plan-slice-696-startreview.md) sind eingearbeitet.
slice-651 geht voraus, weil er die Wahl zwischen N und O ändert, die W1 bis W5 prüfen, dazu
`ProzessStandwahlPostgresTest.kt`; eine Zusage von ihm braucht dieser Slice nicht.
[slice-633](../done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
und
[slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md)
ändern den Prozessschritt, den W1 bis W5
und B3
prüfen, slice-641 auch `ObjectProcessObjectCommands.kt` und `ProzessStandwahlPostgresTest.kt`; dieser Slice läuft nicht
neben ihnen.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) beginnt, bevor
[slice-699](../open/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md) beginnt, bevor
`wave-004-kern`
schließt und damit vor dem ersten Release (`wave-008-release`): Bis dahin ist ein Prozessbefehl auf Typen mit aktiver
`REJECT`-Regel gesperrt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Relationsbefehle (A2, A3 und ihr Teil von W1) gehen in einen eigenen Slice, der
  dieselbe Bindung nach außen trägt.
- `in-progress` → `open` (blockiert): Die Auswertung aus slice-302 lässt sich in der Vorbereitung nicht ohne Schreibung
  aufrufen; der Architect entscheidet.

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

- Bringt ein Stand, den eine Validierung am Prozessbefehl liest, seine Urheber ein? Ja; der Architect hat es am
  2026-12-23 beantwortet, `SPEC-402` Nr. 7 f) nennt es ausdrücklich — **Ausgang:** entfallen; D2a bis D2n tragen es.
- Ein Prozess, der heute wirkt, kann an einer Validierung oder an den Urhebern eines gelesenen Stands scheitern. Es gibt
  noch kein Release; `docs/user/regelpakete.md` nennt die Folge — **Ausgang:** entfallen; das
  Verhalten ist so festgelegt, und die Anleitung nennt alle drei Folgen.
- Aus slice-651 übernommen: Das KDoc des Falls „nach der abgewiesenen eigenen Berechnung endet die Rolle aus dem Stand
  des Ereignisses“ in `MutationRightsBackgroundPostgresTest.kt` sagt, `x_display_name` ergebe beim Ereignis „nein“. Der
  Wert ist „gesperrt“, „nein“ ist das Ergebnis der Regel. Dieser Slice berichtigt den Satz vor seinen E2E-Läufen (Zeile
  in §3), wenn kein früherer die Datei geändert hat — **Ausgang:** eingetreten und behoben; das KDoc
  nennt jetzt „gesperrt“.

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

**Closure, 2026-12-24.** Ändert ein Prozess ein Objekt oder eine nicht verwaltete Relation, gelten jetzt dieselben
Validierungen wie bei einer Änderung von Hand. Die Sperre mit `PORT_NOT_CONFIGURED` ist weg. Wer einen Stand geschrieben
hat, den eine Validierung liest, zählt als Urheber des Befehls.

- **Was hat funktioniert:** Lesen und Rechnen stehen vor der Vorteilsprüfung, gemeldet wird danach. Damit brauchte es
  keine zweite Lesung, und Review und Verifikation fanden am Code nur F-2.
- **Was ging anders als geplant:**
  - F-1: Der Fall zu A7 blieb unter seiner Mutation grün, und die Begründung im Plan war falsch. Liegt O auf einem
    anderen Weg, lädt der Schritt nicht; dafür gibt es jetzt je Befehlsart einen Lauf.
  - V-1, V-2: Die Urheber waren nur für eine Regel, einen Pfadschritt und ein Ziel belegt. D2j bis D2n ergänzen sieben
    Fälle; der Hauptcode blieb gleich.
  - Der erste volle E2E-Lauf war rot durch einen Messfehler eines Bestandsfalls, siehe unten.
- **Berichte:** [Startreview](../../../reviews/2026-12-24-plan-slice-696-startreview.md): F-1 bis F-7 eingearbeitet.
  [Review](../../../reviews/2026-12-24-slice-696-review.md) mit zwei Nachschauen: 1 MEDIUM, 1 LOW, behoben mit
  `f2a19d0d5`. [Verifikation](../../../reviews/2026-12-24-slice-696-verifikation.md) mit Nachverifikation: 1 MEDIUM,
  1 LOW, 1 INFO, behoben mit `d1d50462f`; nicht mehr merge-blockierend.
- **Läufe zur Closure:**

  | Lauf | Commit | Exit | Nachweis |
  |---|---|---|---|
  | `make gates` | `db82d1e7d` | 0 | Gate-Nachweis nennt diesen Commit |
  | `make e2e-embedded` | `db82d1e7d` | 0 | Laufnachweis, Arbeitsbaum sauber: 272 Fälle, kein Fehler, keiner übersprungen |
  | `make keycloak-e2e-embedded`, danach | `db82d1e7d` | 0 | Laufnachweis, Arbeitsbaum sauber: 14 Fälle und der ganze Weg, kein Fehler, keiner übersprungen |

  Danach kam `main` (`1d73fc4db`) in den Zweig. Der Merge und die Closure ändern allein Dateien unter `docs/` und
  `spec/`; nach `SPEC-542` Anm. 10 Nr. 6 b) gelten beide E2E-Läufe weiter. `stempel.sh check` nennt keine Einheit
  ohne gültigen
  Stempel.

  **Lauf auf `main`:** `make gates` Exit 0 auf `0a8038a95`, dem Merge dieses Slice.
- **Lerneintrag, benannte Lücke:** `SPEC-402` Nr. 7 f) sagt „jede“ Position und „jede“ Kantenmenge. Die Satztabelle
  nannte dafür Zellen mit nur einer Regel, einem Schritt und einem Ziel und galt damit als vollständig. Fünf Mutationen
  blieben grün. Der Code war richtig; ein späterer Bruch hätte einer Person über einen fremden Prozess ein Recht geben
  können, ohne dass ein Fall rot wird. Geschlossen mit D2j bis D2n.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Sagt ein Satz „jede“ oder „alle“ über eine Menge, braucht
  seine Zeile in der Satztabelle einen Fall mit mindestens zwei Elementen, in dem allein das erste bzw. das letzte
  zählt.
- **Beobachtungs-Register:** Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-696.md) (F-1, V-1, V-2),
  [Hintergrundlauf im Test](../observations/BEO-ALL/hintergrundlauf-aendert-den-testaufbau/evidence/slice-696.md)
  (roter E2E-Lauf) und
  [Plan-Tabelle neben dem Code](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-696.md) (V-3).
  F-2 ohne Eintrag: Die beiden Handler meldeten denselben Ausfall in zwei Formen; das ist im Slice behoben, und ein Fall
  hält beide.
- **Folge für andere Slices:**
  - slice-633 findet `PSEUDONYMIZATION_UNAVAILABLE` an Objekt- und Relationsbefehlen einheitlich als `CommandRejected`
    ohne Ereignis. Er nimmt diesen Stand über `main` auf.
  - slice-636, slice-699, slice-704 und slice-728 warten nicht mehr auf diesen Slice; ihre übrigen Vorgänger bleiben.
- **Risiken aus §6:** zwei entfallen, eines eingetreten und behoben; Begründung dort.

### Belege des Baus

**E2E auf `7726bf7aa`:** `make e2e-embedded` endete mit Exit 2, 271 von 272 Fällen waren grün.
`make keycloak-e2e-embedded` lief danach nicht. Rot war `ProzessKorrelationDurchstichTest` „neue Aufrufe halten die
konfigurierte Form und bewahren die Schreibweise“ (erwartet 16 Leihen, gezählt 17). Der Zähler nahm die Leihen des
Archivtransports mit, der im Hintergrund auf der echten Uhr läuft. Die Formprüfung selbst leiht keine Verbindung.

Belegt an Wegwerfkopien von `main` (`061dc64fe`), je mit 1,2 s Wartezeit nach dem abgewiesenen Aufruf:

| Lauf | Ergebnis |
|---|---|
| Zähler unverändert | rot, erwartet 14, gezählt 20; die Aufrufketten zeigen den Archivtransport |
| Zähler ohne den Archivtransport | grün |
| dazu eine Transaktion vor der Formprüfung in `checkForm` | rot, erwartet 16, gezählt 17, Leihe auf dem Faden des Aufrufers |

Mit der Korrektur ist die ganze Klasse grün, alle vier Fälle (gezielter Lauf auf `7726bf7aa` mit der geänderten
Testdatei). Behoben mit `ea19c79c6`; die beiden vollen E2E-Läufe danach sind grün (Tabelle oben).

**Mutationen zu D2j bis D2n:** Die Verifikation fand die Stände an Pfaden mit mehreren Schritten oder Zielen und an
mehreren Validierungen ohne Fall. `ProcessValidationPathCausesTest` hält sie. Alle sieben Mutationen dieser Zellen
wurden rot, je allein am eigenen Fall; am unveränderten Code sind die Fälle grün (Wegwerfkopie, Fälle
`*ProcessValidation*` in `blf-engine`).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, dazu
Tests in `blf-testing` und der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
