# Slice slice-434: Speicherantworten und Sperren der Objektpfade der Engine bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice baut, was `SPEC-300`, `SPEC-440` und
`SPEC-441` an den fünf Stellen festlegen. Die Ausgangsfälle stammen aus
[slice-334](../done/wave-011-testabdeckung/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md), die später
hinzugekommenen
bezeichnet §1 an der jeweiligen Stelle.

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[ADR-0049](../../adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) ·
[ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-172` · `SPEC-235` Nr. 3 · `SPEC-236` Nr. 5 und Nr. 8 · `SPEC-240` Nr. 1 ·
`SPEC-300` Nr. 5 · `SPEC-366` Nr. 1 a) · `SPEC-386` Nr. 5 und Nr. 9 a) (2) · `SPEC-388` Nr. 1 a) und d) ·
`SPEC-440` Nr. 5 d) und Nr. 6 b) · `SPEC-441` Nr. 1 a) und b), Nr. 4 c) und Nr. 6 d) · `SPEC-461` Nr. 6.

**Verantwortlich:** Claude (Implementer), Zweig slice-434.

**Autor:** Claude (Implementer, aus slice-334 §3 „Zeilen und Zweige ohne Fall“). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Schnitt** (2026-12-19, Planner, Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md); Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Zeile slice-434): Die achtzehn
Stellen sind drei Liefer-Punkte zu groß für einen Lauf. Dieser Slice baut die Stellen zu Antworten der Speicher und
Sperren, **Nr. 3, 4, 5, 7 und 17**;
[slice-568](../open/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) baut Nr. 6, 8, 9, 11 und
18
(Rechte und Prüfungen),
[slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md)
Nr. 1, 2, 10 und 12 bis 16 (Auswertung, Tresor, Pseudonyme). Tabelle und Liste unten bleiben hier vollständig, weil
beide Folge-Slices auf sie zeigen.

**Ziel:** Ein Fall belegt jede Reaktion und Portzusage, die die Spezifikation an den Stellen Nr. 3, 4, 5, 7 und 17 der
Objektpfade festlegt; wo die Festlegung vom Ist abweicht, folgt der Code ihr. Die Stellen 1 bis 16 kommen aus slice-334,
Nr. 17 aus
slice-438 und Nr. 18 aus slice-439. Die Liste beschreibt die Frage und das Ist bei Aufnahme; die Antwort steht an der
Stelle in der Tabelle darunter
([slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3, 2026-12-18).

| Nr. | Festgelegte Stelle | Erwartung für den Bau |
|---|---|---|
| 1 | `SPEC-172`, `SPEC-388` Nr. 1 d) | ein Schritt je über einen Pfad gelesenem Zielobjekt, auch in der Vorschau; das Ist (14 statt 10) gilt |
| 2 | `SPEC-235` Nr. 3 | ungültige gespeicherte Form: `PSEUDONYMIZATION_UNAVAILABLE`, keine Wirkung, Form nicht im Log |
| 3 | `SPEC-441` Nr. 1 a) | vertragswidrige Antwort: Rollback, `PERSISTENCE_UNAVAILABLE`, bei Entscheidung oder Prüfung auf Vorteile `POLICY_UNAVAILABLE`; kein Programmfehler; eine Zeile eines anderen Mandanten ist keine, sie folgt Nr. 17 |
| 4 | `SPEC-441` Nr. 6 d) | `removeBlock` mit Compare-and-Set; `false` aus `putBlock` oder `removeBlock` ist `CONFLICT` mit Wiederholung |
| 5 | `SPEC-441` Nr. 4 c) | `StoreViolation` mit dem Code, wenn die Operation, an der sie steht, ihn meldet, für jeden Aufrufer (Ports, Prozessbefehle, `ObjectWriter`), sonst nach Nr. 1 a) |
| 6 | `SPEC-388` Nr. 1 a) | anderer Code im `Reject` wirkt wie `POLICY_UNAVAILABLE`, auch bei der Neuberechnung |
| 7 | `SPEC-440` Nr. 5 d) | `update` und `delete` sperren ihr Objekt mit `forUpdate` in der Sperrreihenfolge vor g) |
| 8 | `SPEC-386` Nr. 9 a) (2) | ohne bisherige `causes` prüft allein die Prüfung, die den Vermerk beendet; jede andere nimmt die `causes` aller Vermerke hinzu |
| 9 | `SPEC-386` Nr. 4 f) und Nr. 5 | Eingabe eines berechneten Attributs ohne Prüfung nach Nr. 4 f) im Befehl eines Principals oder Prozesses: `POLICY_UNAVAILABLE`, auditiert; ein Lauf einer führenden Quelle, auch zeitgesteuert, hält die Änderung nach `SPEC-361` Nr. 2 zurück; Zurückschreiben, übrige zeitgesteuerte Übergänge, Aktivierung, Einschränkungsprotokoll und andere Wege eines Systemakteurs ohne Abweisung und ohne Wiederholung (`ObjectWriteBack` ist dafür Beleg, nicht Maßstab) |
| 10 | `SPEC-461` Nr. 6 | Fehler eines Pfads wirkt erst beim Lesen, mit eigenem Code; fehlender vorbereiteter Pfad `EVALUATION_ERROR` statt `PORT_NOT_CONFIGURED` |
| 11 | `SPEC-440` Nr. 6 b) | verletzte Vorbedingung, auch leeres `actors`: `IllegalArgumentException` vor Datenzugriff; mehrere Änderungen und Handelnde sind zulässig, das Ist mit genau einer ist eine Lücke; `actor` des Audits ist der erste Eintrag von `actors`: Principal, Eintrag der Verarbeitung, Anfordernder bzw. `source-scheduler` eines Laufs, sonst Systemakteur der Stelle oder Name der Arbeit; Systemakteur ohne Identität und ohne Prüfung im Befehl; Urheber einer Verarbeitung allein in `causes`; Fall je Weg, darunter fälliger Austritt mit `lifecycle-scheduler` und Einschränkungsprotokoll bei nicht auswertbarer Policy ohne Abweisung |
| 12 | `SPEC-240` Nr. 1 | Freigaben nach `attributeId`, dann Token nach UTF-8-Bytefolge |
| 13 | `SPEC-236` Nr. 5, 5 c) und 8 | Ausnahme der Tresoroperation: `PSEUDONYMIZATION_UNAVAILABLE`; `TransactionFailed` nach `SPEC-441` Nr. 2 e), auch am Tresor |
| 14 | `SPEC-385` Nr. 7 d), `SPEC-440` Nr. 4 a), `SPEC-236` Nr. 2 (festgelegt 2026-12-19, slice-558 F17) | Frage zum Objekt zuerst, dann je Attribut aufsteigend nach `attributeId` (UTF-8); die erste Antwort, an der die Operation endet, setzt den Code, keine weitere Frage; `HIDE` beim Lesen beendet nichts; `addRef` in derselben Ordnung; das Ist gilt |
| 15 | `SPEC-461` Nr. 2 (festgelegt 2026-12-19, slice-558 F18) | `INTEGER` für ein berechnetes `DECIMAL` als `DECIMAL` desselben Zahlenwerts; `precision` und `scale` nach `SPEC-460` Nr. 7 c); gleicher Zahlenwert ohne neue Version; das Ist gilt |
| 16 | `SPEC-461` Nr. 6; `SPEC-460` Nr. 3 c) (Elementtyp festgelegt 2026-12-19, slice-558 F19) | unbekanntes Attribut des Zieltyps `EVALUATION_ERROR`; Sammlung für jeden skalaren Typ nach Wert geordnet (Zahlen numerisch, sonst Bytefolge der kanonischen Textform), Typ `LIST<T>`; ein `LIST`-Attribut am Ende eines solchen Pfads weist die Typprüfung ab; `EVALUATION_ERROR` für andere Elementtypen im Ist ist eine Lücke |
| 17 | `SPEC-300` Nr. 5 und 6, `SPEC-441` Nr. 1 a) und Nr. 4 a) (2), `SPEC-387` Nr. 7 | fremde Zeile wird beim Lesen verworfen, bevor etwas aus ihr entsteht: nicht gefolgt, nicht gelesen, kein Guard; nach Kennung `OBJECT_NOT_FOUND` bzw. `RELATION_INVALID` wie für eine unbenutzte Kennung; in einer Seite von Relationen kein Treffer, zählt nicht gegen `limit` oder `max`, nennt keinen Cursor, und die Seite liest hinter ihr weiter; Logeintrag ohne Werte und Kennungen. Erkennbar ist sie allein, wo die Antwort einen Mandanten trägt: an Objekten, Versionen, Relationen und der Lesesicht, nicht an `ObjectEntry`. Ist die fremde Zeile das Ende einer eigenen Relation, gilt `SPEC-441` Nr. 1 b), wie bei einem fehlenden Objekt |
| 18 | `SPEC-366` Nr. 1 a) | drei Zustände: gleich (genannt, gespeicherte Form), verschieden (genannt, neue Form), Vergleich fehlt (nicht genannt); ein geführtes Attribut ohne Pseudonymisierung `ATTRIBUTE_SOURCE_MANAGED` |

1. **Aufwand der Vorschau:** `SPEC-388` Nr. 1 d) zählt jede geprüfte Beziehung, `SPEC-172` jeden
   ausgewerteten Ausdrucksknoten; die Engine zählt zusätzlich einen Schritt je gelesenem Zielobjekt (`Evaluator`,
   Lesen über den Pfad). Eine Vorschau mit zwei Beziehungen kostet so 14 statt 10, eine Anlage mit einer Beziehung
   3 statt 2.
2. **Ungültige Form im Tresorverweis** beim Löschen: Eine Form, die weder `D1.` noch `T1.` mit gültigem Token ist,
   endet heute mit `PSEUDONYMIZATION_UNAVAILABLE`; `SPEC-235` Nr. 3 nennt die Formen, nicht die Reaktion auf eine
   andere.
3. **Vertragswidrige Eingaben der Lesesicht** (`SPEC-388` Nr. 1: jede Kennung höchstens einmal, Vorher und Nachher
   behalten Typ und Kennung; `SPEC-441` Nr. 4 e): Seiten höchstens `limit`, aufsteigend): Die Engine bricht mit einem
   Programmfehler ab; die Spezifikation nennt keine Reaktion.
4. **Verlorenes Compare-and-Set eines Vermerks** der Neuberechnung: `putBlock` meldet `false` (`SPEC-441` Nr. 6 d)),
   für `removeBlock` nennt die Spezifikation auch das Ergebnis nicht; die Reaktion der Engine steht nirgends.
5. **Weitere `StoreViolation`-Codes** beim Schreiben und Löschen eines Objekts (etwa `RELATION_INVALID` bei `delete`):
   `SPEC-441` Nr. 4 c) nennt `UNIQUENESS_VIOLATED` und `OBJECT_REFERENCED`.
6. **Andere Ablehnungscodes der Rechteprüfung der Neuberechnung** als `OWN_ADVANTAGE_REJECTED`,
   `POLICY_LIMIT_EXCEEDED` und `POLICY_UNAVAILABLE` (etwa `ACCESS_DENIED`): `SPEC-386` Nr. 9 a) (3) nennt nur diese.
7. **Sperre des Objekts beim Aktualisieren** (`forUpdate`): `SPEC-440` Nr. 5 g) verlangt Existenz und erwartete
   Version, keine Sperre; `SPEC-441` Nr. 4 b) sagt „`forUpdate` sperrt die Zeile bis zum Ende der Transaktion“ und
   `SPEC-386` Nr. 6 nennt die Objektzeilen in der Sperrreihenfolge („aufsteigend nach `typeId` und Kennung“).
8. **Urheber bei einem bestehenden Vermerk:** Die Prüfung nimmt die `causes` der behaltenen Vermerke zu den Handelnden
   hinzu; `SPEC-386` Nr. 9 a) (2) sagt „mit den offenen Urhebern ohne die bisherigen `causes`“.
9. **Eingabe eines berechneten Attributs ohne Rechteprüfung:** Ohne Prüfung des Aufrufers endet die Änderung mit
   `POLICY_UNAVAILABLE`; die Spezifikation nennt den Fall nicht.
10. **Fehler eines aufgelösten Relationspfads** beim Lesen im `Evaluator`: Die Engine wirft ihn weiter, und ein
    fehlender vorbereiteter Pfad endet mit `PORT_NOT_CONFIGURED`; die Spezifikation nennt die Reaktion nicht.
11. **Vorbedingungen des Schreibpfads:** genau eine Änderung, genau ein Handelnder, `validations` gleich `APPLY`; die
    Spezifikation nennt `APPLY`, nicht die Reaktion auf die anderen.
12. **Reihenfolge der Freigaben** beim Löschen: Die Engine gibt die Token nach Attribut und Token geordnet frei;
    `SPEC-240` Nr. 1 nennt keine Reihenfolge.
13. **Fehlercode bei Ausfall des Tresors** beim Zählen und Freigeben von Token: `SPEC-236` Nr. 8 sagt „Wo kein
    Ausnahmetyp festgelegt ist, … behandelt das Framework den Ausfall nach Nr. 5 (`PSEUDONYMIZATION_UNAVAILABLE`)“;
    `SPEC-441` Nr. 2 e) sagt „bei `UNAVAILABLE` und bei `OUTCOME_UNKNOWN` ist das Ergebnis
    `PERSISTENCE_UNAVAILABLE`“; `SPEC-236` Nr. 5 und Nr. 5 c) nennen den Ausfall des Tresors ausdrücklich: „Die
    erforderlichen Tresoroperationen bleiben Teil derselben Transaktion. Ihr Ausfall führt zu
    `PSEUDONYMIZATION_UNAVAILABLE`“. Die Engine bildet `UNAVAILABLE` des Tresors auf `PSEUDONYMIZATION_UNAVAILABLE` ab.
    Die Fälle von slice-334 prüfen allein, dass der Vorgang abbricht. Festgelegt in der Tabelle oben, Nr. 13 (F16):
    Eine Ausnahme der Tresoroperation ist `PSEUDONYMIZATION_UNAVAILABLE`, `TransactionFailed` folgt `SPEC-441` Nr. 2 e),
    auch am Tresor.
14. **Reihenfolge der Fragen und Zählungen:** Die Engine stellt `attribute.write` und `attribute.read` je Attribut
    nach Kennung geordnet (`SPEC-385` Nr. 7, `SPEC-440` Nr. 4 a)) und zählt die Token der Attribute einer Version nach
    Kennung geordnet (`SPEC-236` Nr. 2); keine Stelle nennt eine Reihenfolge.
15. **Ganzzahl für ein berechnetes `DECIMAL`-Attribut:** Die Engine wandelt ein `INTEGER`-Ergebnis in
    `DECIMAL` (`ObjectComponent.calculatedChange`); die Spezifikation nennt die Umwandlung nicht.
16. **Sammlung mit anderem Elementtyp als `TEXT`, `INTEGER`, `DECIMAL`** und unbekanntes Attribut des Zieltyps im
    `Evaluator`: `SPEC-460` Nr. 3 c) ordnet „jeden anderen Typ nach der Bytefolge der kanonischen Textform“, die
    Engine endet mit `EVALUATION_ERROR`; zum unbekannten Attribut nennt die Spezifikation die Reaktion nicht.
17. **Zeile oder Objekt eines anderen Mandanten aus dem Speicher:** `SPEC-300` Nr. 5 verbietet dem Speicher, eine
    Zeile eines anderen Mandanten zu liefern, und Nr. 6 lässt einen solchen Datensatz sich wie nicht vorhanden
    verhalten; welche Antwort die Engine gibt, wenn ein Speicher es dennoch tut, steht nirgends. Betroffen sind
    `check` in `ObjectMutationRights` (Objekt eines anderen Mandanten im Delta: im Ist `IllegalStateException` vor dem
    Guard),
    `readTarget` in `RelationExpressionReads` (Kante und Zielobjekt) und `addSources` in `ReverseRelationReads` (im Ist
    `EVALUATION_ERROR` „Ungültiger Relationspfad“). Offen ist die Form der Reaktion (ablehnen mit `ScopeViolation`,
    `RELATION_INVALID` oder dem Fehler der Auswertung, oder übergehen); `SPEC-388` Nr. 1 nennt `ScopeViolation` für eine
    übergebene Instanz an einen Vertrag, nicht für die Engine vor dem Guard. Die Wirkung (die fremde Zeile wird weder
    gefolgt noch gelesen, kein Guard-Aufruf) belegen schon `RelationRowsOfForeignTenantTest` und der Fall zum Delta in
    `ObjectMutationRightsTest` (slice-438); beide lassen die Form offen und legen sich nach der Festlegung auf sie fest.
    Aufgenommen mit der Closure von slice-438 (Planänderung 2026-12-14, Planner).
18. **Vergleichsinformation am `MutationGuard`** (N-4 aus
    [slice-439](../done/wave-011-testabdeckung/slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md)
    §1 Nr. 3, 2026-12-14). `SPEC-366` Nr. 1 a) verlangt den Aufruf bei Anlage, Änderung und Löschung,
    jeweils nach Berechtigung und Versionsprüfung in der Transaktion. `SPEC-356` Nr. 7 bestimmt den Quellschutz und
    hält einen pseudonymisierten Wert für unverändert, wenn eine Gleichheitsform die gespeicherte Form ist.
    Der Wortlaut lässt den Inhalt der Vergleichsinformation in `change` offen. Im Bestand liefert die Engine
    bei einer Objektänderung die Kennungen verglichener Attribute zum betreffenden Objekt. Bei einem abweichenden
    geplanten Attributzustand unterscheidet der Identitätswächter mit dieser Information `ATTRIBUTE_SOURCE_MANAGED`
    nach durchgeführtem Vergleich von `PSEUDONYMIZATION_UNAVAILABLE` bei fehlendem Vergleichsergebnis.
    Die Präzisierung bestimmt, welche Aussage der Guard zur Gleichheit, zur bestätigten Abweichung und bei fehlendem
    Vergleichsergebnis für den Quellschutz benötigt. Sie hält den fachlichen Umgang mit unveränderten Werten und die
    Fehlerreaktionen gegen `SPEC-356` Nr. 7, `SPEC-236` und den Portvertrag. Die konkrete Datenstruktur ist eine
    gesonderte Frage der öffentlichen API nach
    [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
    Ein Fall erhält den fachlichen Tag aus der geschärften Stelle, sobald seine Assertions diese Aussage belegen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Stellen Nr. 6, 8, 9, 11 und 18 —
  [slice-568](../open/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md); die Stellen Nr. 1, 2,
  10 und
  12 bis 16 — [slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md).
  Schnitt vom
  2026-12-19, je Gruppe ein Lauf.
- Keine Änderung des Hauptcodes über das hinaus, was eine festgelegte Reaktion verlangt — wo die Spezifikation das Ist
  bestätigt, bleibt der Code.
- Keine Änderung der Spezifikation — die Stellen sind festgelegt; eine Lücke, die der Bau findet, geht als Frage an die
  Spezifikation (Rückführung in §4), nicht in diesen Diff.
- `restrictedToReadable`, `POLICY_QUERY_SCAN_SIZE` und Prüfwerte (`SPEC-300` Nr. 5, `SPEC-387` Nr. 7) — die Slices,
  die diese Ports bauen; heute hat keiner eine Umsetzung.
- Die Lesesicht im Entscheidungsweg der Policy (`ModelPath` und `ModelEvaluation` in `blf-policy`) —
  [slice-762](../in-progress/slice-762-fremde-zeilen-in-der-policy-verwerfen.md), nach diesem; dieser Slice
  filtert die
  Lesesicht allein in `MutationReadView`.
- Aufträge, Vermerke und offene Urheber eines anderen Mandanten aus `RecalculationStore` —
  [slice-762](../in-progress/slice-762-fremde-zeilen-in-der-policy-verwerfen.md); sie sind keine Objektpfade.
- Keine Fälle zu Zeilen, die kein Befehl der Spezifikation erreicht (nicht erreichbar, gleichwertig) — sie stehen mit
  Begründung in slice-334 §3.
- Kein Anheben einer Untergrenze — das tut slice-334 nach der Sperrklinke.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Je Stelle Nr. 3, 4, 5, 7 und 17 der Tabelle in §1 folgt der Code ihr. Nr. 4 und Nr. 7 sind im
      Hauptcode gebaut, dort fehlen allein Fälle.
- [x] Je dieser Stellen ein Fall mit seiner Spezifikationsstelle im KDoc und eine rote Mutation, die in einem eigenen
      Arbeitsbaum läuft (`AGENTS.md` §6). Zu Nr. 17 legt sich `RelationRowsOfForeignTenantTest` fest: Eine fremde
      Relation ergibt keinen Fehler und kein Ziel. Ein fremdes Zielobjekt ergibt einen Fehler nach `SPEC-441` Nr. 1 b)
      und kein Ziel. Der Fall zum Delta in `ObjectMutationRightsTest` bleibt ein Programmfehler ohne Aufruf des Guards
      und verliert den Verweis auf diesen Slice. In `ObjectDeletionCleanupTest` bleibt `ScopeViolation` bei fremder
      Transaktion und fremdem Objekt; die letzte Teilprüfung mit einer fremden Version aus dem Speicher folgt Zelle R7.
      Zu Nr. 4 bekommt `PERS-CT-25` in `RecalculationStoreContract.keysAndPutBlock` einen eigenen Fall in
      `RecalculationStoreBlockCases`: `removeBlock` mit veralteter und mit passender `version` und ohne Vermerk.
      `ContractViolationTest` erwartet `BLOCK_REMOVE_STALE_ACCEPTED` danach unter `PERS-CT-12` und `PERS-CT-25`.
      `blocksCompareAndSet` bleibt unter `PERS-CT-12`. Jede Zelle aus §3 hat ihren Fall.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [x] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); der Vertragslauf gegen PostgreSQL ändert
      sich, die Closure fährt `make integration-test`. Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7,
      fährt die Closure die E2E-Targets nach Nr. 1 dort. — `make gates` Exit 0 auf `50482f7a6`, Stempel gültig; beide
      E2E-Targets Exit 0. Auf `main`
      Exit 0 (`104e3c702`), siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen der Tabelle in §1) | read | Constraint; der Slice ändert sie nicht |
| `blf/core/blf-engine/src/main/` | update | Nr. 17: Eine Stelle verwirft fremde Zeilen für alle Leser der Objektpfade, vor `ObjectStoreReads` und `RelationStore`. Eine Seite füllt sie bis `limit` nach oder endet, wenn der Speicher endet. Sie steht vor `ObjectComponent.get`, `EngineObjectWriter.open`, `ObjectRelationWriter`, `ObjectListings`, den beiden Prozessbefehlen, `ValidationReads`, `RelationExpressionReads`, `ReverseRelationReads`, `ObjectDeletionCleanup` und `ArchivedObjectDeletion`. `MutationReadView` verwirft ebenso, was die Lesesicht liefert. Ob eine Seite die letzte ist, entscheidet die Zahl der **gelieferten** Zeilen vor dem Verwerfen. `after` der nächsten Lesung ist die letzte gelieferte Zeile, auch eine fremde; `nextCursor` nennt allein Treffer. `max` und `limit` zählen nach dem Verwerfen. `readTarget` meldet ein fehlendes oder verworfenes Ziel als `TransactionFailed` mit `CONFLICT`. `ResolvedRelationPath.failure` trägt auch diesen Fehler, damit er erst beim Lesen des Pfads wirkt (`SPEC-461` Nr. 6). Festgehalten werden dort allein `BlfException` und `TransactionFailed`; jede andere Ausnahme, auch das Signal der Vorschau für ein fehlendes Objekt, geht sofort weiter. `RecalculationPreparation` und `ObjectWriteBack` tragen den Fehler eines Pfads als Ausnahme statt als `ErrorCode`, damit `CONFLICT` wiederholt wird. Unverändert bleiben die Prüfungen auf einen fremden Mandanten im Delta (`ObjectMutationRights`, Konstruktor von `MutationReadView`): Dorthin gelangt keine Zeile mehr, ein Verstoß ist ein Programmfehler. Nr. 3: Seiten über `limit`, außer der Ordnung oder mit doppelter Kennung sowie andere Art, Quelle, Kennung oder anderer Typ als verlangt enden an derselben Stelle mit `PERSISTENCE_UNAVAILABLE`, in der Lesesicht der Prüfung auf Vorteile mit `POLICY_UNAVAILABLE`. Nr. 5: `EngineObjectWriter`, `ObjectComponent.deleteObjectRow`, `ObjectRelationWriter` und `ObjectWriteBack`. Nr. 4 und Nr. 7: keine Änderung, allein Fälle. |
| `blf/core/blf-engine/src/test/` | update | Fälle zur Matrix, darunter `RelationRowsOfForeignTenantTest`, `ObjectMutationRightsTest`, `ObjectDeletionCleanupTest` |
| `blf/testing/blf-testing/src/main/` (`RecalculationStoreContract.kt`, `RecalculationStoreBlockCases.kt`) | update | Eigener Fall zu `PERS-CT-25` (Nr. 4) |
| `blf/testing/blf-testing/src/test/` (`ContractViolationTest.kt`) | update | `BLOCK_REMOVE_STALE_ACCEPTED` unter `PERS-CT-12` und `PERS-CT-25` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/` | update | Matrix; Beschreibung, wo sich ändert, was ein Target fährt |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Matrix** (Stufe überall Unit in `blf-engine`, außer R3):

| Zelle | Lage | Erwartung | Rote Mutation |
|---|---|---|---|
| A1 | Nr. 3: Speicher liefert eine Seite mit a) mehr als `limit` Zeilen, b) falscher Ordnung, c) einer Kennung zweimal; je beim Pfad vorwärts, rückwärts, `listRelations` und beim Löschen | `PERSISTENCE_UNAVAILABLE`, nichts geschrieben | je Prüfung entfällt; `EVALUATION_ERROR` bleibt |
| A2 | Nr. 3: `find` liefert ein Objekt anderen Typs bzw. anderer Kennung | `PERSISTENCE_UNAVAILABLE` | Prüfung entfällt |
| A3 | Nr. 3: Lesesicht der Prüfung auf Vorteile liefert eine Seite wie in A1 | `POLICY_UNAVAILABLE`, auditiert, nichts geschrieben | Seite wird verwendet |
| A4 | Nr. 3 und Nr. 17: Auswertung liest einen von zwei Pfaden; der andere hätte a) eine vertragswidrige Seite, b) eine Relation ohne Ende wie in R6, c) ein Ziel über der Grenze der Eingabe. Zwei Regeln lesen je einen der Pfade, in beiden Reihenfolgen des Vorablesens | der Befehl gelingt; gelesen `PERSISTENCE_UNAVAILABLE`, bei c) `EVALUATION_BUDGET_EXCEEDED`; die zweite Regel rechnet richtig, auch wenn ihr Pfad nach dem gescheiterten steht | Fehler wirkt ohne Lesen; Vorablesen endet nach dem ersten gescheiterten Pfad |
| A5 | Nr. 3: Vorschau berechneter Werte, der Wert ist allein wegen einer offenen Eingabe ausstehend; die Lesesicht liefert an seinem Pfad a) die Seite umgekehrt, b) ein Objekt mit anderer Kennung; je an der Vorschau (`blf-engine`) und am ausgelieferten Rechtevergleich (`blf-testing`); dazu c) am Rechtevergleich ein Fehler der Auswertung, zwei Beziehungen bei `max` 1 | `POLICY_UNAVAILABLE`, der Vergleich lässt die Änderung nicht zu; mit heiler Sicht ist der Wert ausstehend und der eigene Vorteil abgewiesen; bei c) behält der Wert seinen Stand, die Änderung gelingt | Fehler des Pfads übergangen; jeder Fehler des Pfads beendet die Vorschau |
| V1 | Nr. 4: `putBlock` bzw. `removeBlock` liefert einmal `false`, danach `true`; je beim Zurückschreiben (Anlegen, Ersetzen durch einen weiteren Auftrag, Entfernen) und beim Löschen des Objekts | zweiter Versuch gelingt, der erste schrieb nichts; der ersetzte Vermerk führt beide Aufträge | `false` übergangen |
| V2 | Nr. 4: immer `false` beim Löschen | `PERSISTENCE_UNAVAILABLE` nach der Höchstzahl der Versuche | `false` übergangen |
| S1 | Nr. 5: je Operation (`insert`, `update`, `delete` am Objekt; `insert`, `delete` an der Relation) jeder der drei Codes, am Objektport | der eigene Code allein nach `SPEC-441` Nr. 4 c), sonst `PERSISTENCE_UNAVAILABLE`; nichts geschrieben | fremder Code weitergereicht; eigener Code als Ausfall |
| S2 | Nr. 5: dieselben Paare an einem Objekt- und einem Relationsbefehl eines Prozesses | eigener Code als `CommandRejected`, sonst `PERSISTENCE_UNAVAILABLE`, keine Abweisung | wie S1 |
| L1 | Nr. 7: `update` ohne Relationen, mit zwei Relationen, deren Ziele vor und hinter dem Objekt stehen; `delete` ebenso | Objekt mit `forUpdate`, Folge nach `typeId` und Kennung, vor der Prüfung der Version | `forUpdate` falsch; Objekt vor allen Zielen gesperrt |
| R1 | Nr. 17: Speicher liefert zur Kennung ein fremdes Objekt: `get`, `update`, `delete`, `UPDATE_OBJECT`, Quelle eines Relationsbefehls | `OBJECT_NOT_FOUND`, kein Guard, kein Wächter | Zeile nicht verworfen |
| R2 | Nr. 17: `getRelation` und zu entfernende Relation fremd; Ziel einer neuen Relation fremd | wie eine unbenutzte Kennung | Zeile nicht verworfen |
| R3 | Nr. 17: `listRelations` mit `limit` 2 und den Zeilen eigen, fremd, eigen, eigen; dieselbe Liste ohne die fremde | Einträge und `nextCursor` gleich | gekürzte Seite gilt als Ende; Cursor nennt die fremde Zeile |
| R4 | Nr. 17: volle erste Seite allein aus fremden Relationen, danach eine eigene; je Pfad vorwärts, rückwärts, Validierung, Löschen und Lesesicht; dazu eine volle Seite, deren letzte Zeile fremd ist | die eigene wird gelesen, jede Zeile genau einmal | Ende nach der Zahl der verbliebenen Zeilen bestimmt; `after` ist die letzte eigene Zeile |
| R5 | Nr. 17: `max` 1, eine eigene und eine fremde Relation derselben Quelle; je beim Pfad und beim Anlegen; beim Pfad stehen vor der eigenen mehr fremde Zeilen, als eine Seite fasst | der Pfad liest die eigene; ohne eigene gelingt das Anlegen | fremde zählt gegen `max` |
| R6 | Nr. 17: eigene Relation auf ein a) fremdes, b) fehlendes Ziel, daneben eine gültige; je beim Pfad einer Regel und einer Validierung und einer Neuberechnung | a) und b) gleich: kein Ergebnis aus dem gültigen Ziel allein; nach `TRANSACTION_MAX_ATTEMPTS` `PERSISTENCE_UNAVAILABLE`, nichts geschrieben; bei der Neuberechnung nach den Versuchen ein gescheiterter Versuch des Auftrags, der Wert bleibt unverändert; bei a) ein Logeintrag nach R8 | Relation ausgelassen; `EVALUATION_ERROR`; ohne Wiederholung |
| R7 | Nr. 17: fremde Version beim Löschen eines Objekts mit Tresorverweis | ihr Token wird nicht freigegeben, das Löschen gelingt | Token freigegeben; `ScopeViolation` |
| R8 | Nr. 17: Log zu R1 und R4 | ein Eintrag je Verstoß, ohne Kennung, Wert und Mandant; die Antwort nennt ihn nicht | Eintrag fehlt; Kennung im Text |
| R9 | wie R6, beim ersten Versuch fehlt das Ziel, beim zweiten auch die Relation | der Befehl gelingt ohne die Relation | erster Versuch endet mit `PERSISTENCE_UNAVAILABLE` |
| R10 | Vorschau berechneter Werte (`CalculatedValuePreview`): Eine Regel liest über eine eigene Relation ein a) fremdes, b) fehlendes Objekt, je im Vorher und im Nachher | `MissingInput`, damit `POLICY_UNAVAILABLE`, auditiert, nichts geschrieben; bei a) ein Logeintrag nach R8 | Relation ausgelassen: Werte ohne das Objekt; `find` von `MutationReadView` liefert die fremde Zeile |
| R11 | Nr. 3 und Nr. 17 im Prozessschritt, je am Kandidaten und am gespeicherten Objekt: a) fremde Kante, b) fremdes und fehlendes Ende, c) doppelte Kante und Objekt anderer Kennung, d) fremdes auslösendes Objekt (allein gespeichert); dazu e) fremde Kante auf ein eigenes Ziel bei der Neuberechnung | a) wie ohne Kante; b) `CONFLICT`; c) `PERSISTENCE_UNAVAILABLE`; d) `EVALUATION_ERROR` wie beim fehlenden Objekt; e) Wert wie ohne die Kante | Prüfung im Konstruktor entfällt, je für Objekte und für Relationen |
| R12 | Nr. 3 und Nr. 17 an den übrigen Diensten mit eigener Prüfung: fremde Zeile an `EngineObjectWriter`, `RecalculationScheduler`, `RecalculationCatchup` und `CalculationBrokerRole`; anderes Objekt an `EngineObjectWriter`; vertragswidrige Seite an `RuleActivationWork`; einmal fehlendes Objekt bzw. Nebenobjekt an `ArchivedObjectDeletion` | fremd wie nicht vorhanden: `OBJECT_NOT_FOUND` bzw. kein Auftrag; vertragswidrig `PERSISTENCE_UNAVAILABLE` ohne Wirkung; fehlend: der Eintrag wird wiederholt und wirkt einmal | Prüfung im Konstruktor entfällt, je Dienst; fehlendes Objekt als Programmfehler |

**Abgleich mit dem Bau** (2026-12-25):

- Die gemeinsame Stelle ist `CheckedStores.kt` in `blf-engine`. Sie prüft auch die Codes nach Nr. 5; die Aufrufer
  übersetzen allein ihren eigenen. Eine volle Seite endet dort stets mit einer eigenen Zeile, deshalb bleiben die
  Schleifen der Leser unverändert.
- V1 und V2 laufen in `blf-testing` mit Läufer, Objektport und Rechtevergleich, ebenso A3 am ausgelieferten Guard; die
  Lesesicht allein prüft `blf-engine`. Das Audit einer Abweisung `POLICY_UNAVAILABLE` halten die Bestandsfälle.
- A4 ist an der Auflösung belegt: Ein Befehl oder Auftrag bereitet allein Pfade vor, die sein Ausdruck auch liest.
- Die Vorbereitung einer Neuberechnung wird unter der Sperre verglichen. Zwei Pfadfehler gelten dort als gleich, wenn
  Art und Code gleich sind.
- Ein Logeintrag entsteht je Antwort des Speichers mit fremden Zeilen, nicht je Zeile.
- `deleteRelation` mit eigener Relation und fehlender oder fremder Quelle ist `OBJECT_NOT_FOUND`; vorher war es ein
  Programmfehler.

**Nach dem Review** ([Report](../../../reviews/2026-12-25-slice-434-review.md), F-1): `pendingInputs` der Vorschau
beendet die Vorschau mit dem Fehler eines Pfads. Ein Fehler der Auswertung selbst (`EVALUATION_ERROR`,
`EVALUATION_BUDGET_EXCEEDED`) beendet sie nicht: Der Wert behält dann seinen gespeicherten Stand, auch im Auftrag.

Alle Leser eines aufgelösten Pfads in `blf-engine`, danach durchgesehen:

| Leser | Fehler des Pfads |
|---|---|
| `Evaluator.readAttribute` | wirft ihn beim Lesen; jedes Argument eines Ausdrucks wird gelesen |
| `RuleGraphCalculationPreview.pendingInputs` | war übergangen, jetzt A5 |
| `RuleGraphCalculationPreview.evaluate` | bleibt am Pfad, der Evaluator wirft ihn |
| `RecalculationPreparation` | hält ihn je Attribut fest, `ObjectWriteBack.causes` wirft ihn |
| `ValidationReads.stands` | liest ihn nicht; dieselben Sichten wertet `ValidationRules` danach aus und endet mit ihm |
| `AttributeNode.reads` in `ProcessStepEvaluation` | läuft erst nach der gelungenen Auswertung desselben Ausdrucks |

Die Suche lief nach dem Merge von slice-296 erneut, ohne weiteren Leser. `recordedPaths` bildet Pfade aus gespeicherten
Objekten und wirft selbst.

Mutationen zu A5 an `ee28c3aa5` in einer Wegwerfkopie, unverändert grün:

| Mutation | rot |
|---|---|
| `pendingInputs` übergeht den Fehler des Pfads | Vorschau mit beiden Lagen (`entries` leer) und Rechtevergleich mit beiden Lagen (`Allow` statt Abweisung) |
| `POLICY_UNAVAILABLE` gilt als Fehler der Auswertung | dieselben vier Lagen |
| jeder Fehler des Pfads beendet die Vorschau | Rechtevergleich bei c): `POLICY_UNAVAILABLE` statt `Allow` |

**Nach der Verifikation** ([Report](../../../reviews/2026-12-25-slice-434-verifikation.md)): V-1 schließt der vierte
Teil des Falls zu V1, V-2 die Zelle R11, V-3 die Zelle R12. Zu V-4 führt der Vertragsfall zu `PERS-CT-25` einen zweiten
Vermerk desselben Objekts. Der Hauptcode bleibt unverändert.

Mutationen an `2a980190d` in einer Wegwerfkopie, unverändert grün:

| Mutation | rot |
|---|---|
| V1: `false` beim Ersetzen übergangen | der Fall zu V1: ein Versuch statt zweier |
| R11: Prüfung in `ProcessStepEvaluation` entfällt, je für Objekte und für Relationen | der Fall zum Prozessschritt |
| R11: Prüfung der Relationen in `RecalculationRunner` entfällt | der Fall zur Neuberechnung |
| R12: Prüfung entfällt in `EngineObjectWriter`, `RecalculationScheduler`, `RecalculationCatchup`, `CalculationBrokerRole` und `RuleActivationWork`, je einzeln | je allein der Fall des Dienstes |
| R12: fehlendes Objekt und fehlendes Nebenobjekt in `ArchivedObjectDeletion` als Programmfehler, je einzeln | der Fall zur Wiederanwendung |

Zu V-4 färbt die bestehende Verletzung `BLOCK_REMOVE_IGNORES_ATTRIBUTE` in `ContractViolationTest` jetzt auch
`PERS-CT-25` rot.

**Grenze zu R10:** Der Fall gilt allein, wo die Engine das Objekt selbst liest. Zwischenobjekte eines Beziehungswegs
der Policy liest niemand; `SPEC-441` Nr. 1 b) verlangt es nicht. Was `blf-policy` selbst liest, trägt
[slice-762](../in-progress/slice-762-fremde-zeilen-in-der-policy-verwerfen.md). `MutationReadView` verwirft
fremde
Zeilen und liest für niemanden zusätzlich.

R3 läuft gegen den Objektport mit einem Speicher-Double, das die fremde Zeile einstreut. Vor dem Bau prüft der
Implementer den Bestand zu V1 (`RecalculationRightCheckTest`, bisher allein `putBlock`) und S1
(`ObjectMutationCommandRightsTest`, `ObjectProcessRelationCommandsTest`, `ObjectRelationUniquenessTest`);
ein Fall, der die Zelle schon trägt, bekommt nur den Tag.

**Satztabelle:**

| Satz | Zellen |
|---|---|
| `SPEC-441` Nr. 1 a) | A1 bis A5, R11, R12 |
| `SPEC-441` Nr. 6 d), `PERS-CT-25` | V1, V2 und der Vertragsfall |
| `SPEC-441` Nr. 4 c), `SPEC-401` Nr. 3 e) | S1, S2 |
| `SPEC-440` Nr. 5 d) | L1 |
| `SPEC-300` Nr. 5 und Nr. 6 | R1 bis R8, R11, R12 |
| `SPEC-441` Nr. 1 b), `SPEC-461` Nr. 6 | R6, R9 bis R12, A4, A5 |
| `SPEC-441` Nr. 1 b), `getRelation` und `listRelations` mit fehlendem Ende | Ausnahme: `SPEC-440` Nr. 4 c) gilt unverändert, die Lesbarkeit entscheidet der Autorisierungsschritt |
| `SPEC-441` Nr. 4 a) (2) | R3, R4 für Relationen; `page` und `pageByValue`: Ausnahme, ohne Mandant in der Antwort |
| `SPEC-387` Nr. 7 | Ausnahme: Port ohne Umsetzung |

**Bestandsfall zu Nr. 18** `ObjectMutationCommandRightsTest` „eine Aktualisierung mit Relationen gibt die verglichenen
Pseudonyme an den Guard“ sichert das vorhandene Guard-Argument ab. Nach der Präzisierung bestimmt das Orakel, ob der
Bestandsfall die Portzusage selbst belegt oder ein eigener Fall die Reaktion des Identitätswächters prüfen muss.
Die getrennten Zustände (gleich · nach Vergleich verschieden · Vergleichsergebnis fehlt) und die Zuordnung zum
betreffenden Objekt sind der Ausgang für den Fall und seine rote Gegenprobe. Die Testquelle für die Reaktion des
Identitätswächters bestimmt der Plan vor dem Code anhand des Orakels und der vorhandenen Modulgrenze.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md),
[slice-545](../done/slice-545-eigenaenderungen-mit-positionsbelegen.md) und
[slice-061](../done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) liegen in `done/` —
alle drei ändern die
Schreibwege der Engine (`ObjectComponent`, `EngineObjectWriter`), auf denen die Stellen hier liegen. Dazu:

- `SPEC-441` Nr. 1 b) steht auf `main` (erfüllt am 2026-12-25).
- Das Planreview samt Nachschau ist bestanden (Ort: `docs/reviews/`).
- Kein Slice in `in-progress/` ändert den Hauptquelltext von `blf-engine` (Ort: die Pläne in `in-progress/` und ihre
  Zweige). **Ausnahme:** [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md) darf daneben
  laufen. Er ändert dort eine Zeile in `ProcessStepEvaluation.kt`, die dieser Slice nicht berührt; wer als Zweiter nach
  `main` geht, holt vorher `main` in seinen Zweig.
- [slice-561](../open/slice-561-angebotslage-und-staende-der-waechter-bauen.md) und
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  liegen nicht in `in-progress/`: slice-561 ändert die Prozessbefehle und Validierungen der Engine und folgt nach diesem
  Slice, slice-448 ändert die Vertragsfälle zu `PERS-CT-12`.

Der Nutzer hat den Bau am 2026-12-25 freigegeben, ausdrücklich auch neben slice-296 (nach Angabe des Koordinators); die
Freigabe gilt ab bestandenem Planreview. Das [Planreview](../../../reviews/2026-12-25-slice-434-plan-review.md) ist
eingearbeitet, auch F-1 mit der Festlegung in `SPEC-441` Nr. 1 b), ebenso N-1 bis N-3 der Nachschau vom selben Tag.

Die Bedingung für
`open` → `next`
([slice-334](../done/wave-011-testabdeckung/slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md)
und [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) in `done/`) ist erfüllt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Stelle verlangt eine Änderung an einem Port in `blf-api`; sie geht in einen
  eigenen Slice davor.
- `in-progress` → `next` (zu groß): Wird die gemeinsame Stelle zu Nr. 17 zu groß, geht Nr. 17 allein in einen eigenen
  Slice; Nr. 3, 4, 5 und 7 bleiben zusammen.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lücke an einer der Stellen; sie geht als Frage an die
  Spezifikation.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Festlegung ändert das Ist einer Stelle (etwa den Aufwand der Vorschau); dann ändern sich Fälle, die ihn
  ausgeben, und ein Lauf mit Testumgebung kann betroffen sein. — **Ausgang:** eingetreten und im Slice behandelt.
  `deleteRelation` mit fehlender oder fremder Quelle endet mit `OBJECT_NOT_FOUND` statt mit einem Programmfehler, und
  Testdoubles, die gegen den Vertrag ordneten, ordnen jetzt nach den Bytes der Kennung. Der geänderte Vertragsfall zu
  `PERS-CT-25` lief in `make integration-test`. Den ganzen Weg belegen die E2E-Läufe in §7.
- Eine Stelle bleibt ohne Reaktion, weil die Festlegung dem Lastenheft widerspräche; sie wird eine benannte Grenze.
  — **Ausgang:** entfallen. Alle fünf Stellen sind gebaut; die Verifikation fand keine Abweichung.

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

**Closure am 2026-12-25.** Die Objektpfade von `blf-engine` vertrauen dem Speicher nicht mehr blind. Eine
Zeile eines anderen Mandanten wird verworfen, bevor etwas aus ihr entsteht. Eine vertragswidrige Antwort endet mit
Rollback und einem festgelegten Code. Verlorene Vermerke, fremde Fehlercodes und die Sperre des Objekts folgen der
Spezifikation.

- **Auf `main` nach dem Merge (`104e3c702`):** `make test`, `make spec-abdeckung` und `make gates` Exit 0, 2026-12-25.
- **E2E und Matrix:** Beide E2E-Targets liefen gemeinsam für slice-434, slice-742 und slice-782. Nach `50482f7a6` ändern
  sich allein Dateien unter `docs/`, auch durch den letzten Merge von `main`; sie lösen nach `SPEC-542` Anm. 10 Nr. 6
  keinen Lauf aus. Die Matrix ist nach diesem Merge neu erzeugt.
- **Was hat funktioniert:** Eine gemeinsame Hülle (`CheckedStores.kt`) trägt die Prüfung für alle Leser. Die Schleifen
  der Leser blieben unverändert, weil eine volle Seite stets mit einer eigenen Zeile endet.
- **Was ging anders als geplant:**
  - Das Review fand einen Leser, der den Fehler eines Pfads überging: Die Prüfung auf Vorteile sah einen ausstehenden
    Wert nicht (F-1). Vor dem Slice brach dieselbe Lage als Programmfehler ab.
  - Die Verifikation schaltete die Prüfung je Klasse einzeln ab und fand Klassen ohne Fall (V-2, V-3), dazu eine Lücke
    beim Ersetzen eines Vermerks (V-1). R11, R12 und der Fall zu V1 kamen danach; der Hauptcode blieb unverändert.
- **Review und Verifikation:** [Review](../../../reviews/2026-12-25-slice-434-review.md) mit
  [Nachschau](../../../reviews/2026-12-25-slice-434-nachschau.md) frei,
  [Verifikation](../../../reviews/2026-12-25-slice-434-verifikation.md) mit
  [Nachverifikation](../../../reviews/2026-12-25-slice-434-nachverifikation.md) frei; der Vorbehalt zu E2E ist mit den
  Läufen erfüllt. F-1 und V-1 bis V-4 sind behoben.
- **Lerneintrag, benannte Lücke:** Die Zellen folgten den Lagen des Speichers und den Pfaden am Objektport. Die Prüfung
  sitzt aber je Klasse, die einen Speicher annimmt. Fiel sie im Prozessschritt weg, folgte er einer fremden Beziehung,
  und alles blieb grün. Eine gemeinsame Hülle belegt sich nicht selbst: Jede Stelle, die sie anlegt, braucht einen Fall.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Baut ein Slice eine Prüfung als Hülle, nennt §3 jede Stelle,
  die sie anlegt, und die Mutation entfernt sie je Stelle einzeln. Hält ein Datensatz einen Fehler fest, statt ihn zu
  werfen, nennt §3 jeden Leser und was er mit dem Fehler tut.
- **Verkörpert:** nichts. Die Regel zur tragenden Stelle ohne Fall besteht schon.
- **Beobachtungs-Register:** Beleg zu
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-434.md) (V-1 bis V-3);
  neu
  [Festgehaltener Fehler übergangen](../observations/BEO-ALL/festgehaltener-fehler-uebergangen/evidence/slice-434.md)
  (F-1); Beleg zu
  [Erzeugte Matrix veraltet](../observations/BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet/evidence/slice-434.md).
  V-4 ohne Eintrag: im Slice behoben.
- **Folge-Slices:**
  - F-2, Leser außerhalb von `blf-engine`:
    [slice-791](../open/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md) für `blf-process` und
    `blf-security`, [slice-794](../open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md) für die IAM-Module.
  - F-3, Aufwand beim Nachlesen: slice-791 §6. Er trifft allein bei einem Verstoß des Adapters zu und endet immer.
  - V-3 lässt für slice-791 nichts übrig.
  - Policy und Neuberechnung: [slice-762](../in-progress/slice-762-fremde-zeilen-in-der-policy-verwerfen.md) und
    [slice-783](../open/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md). Übrige Stellen aus §1:
    [slice-568](../open/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md) und
    [slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md).
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slices und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** eines eingetreten, eines entfallen; Ausgänge dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make gates`, slice-434 mit slice-296 | `54c6de901` | 0 |
| `make integration-test` | `45ed2e7b8` | 0 |
| `make gates`, gemeinsam mit slice-742 und slice-782 | `50482f7a6` | 0 |
| `make e2e-embedded` | `50482f7a6` | 0 |
| `make keycloak-e2e-embedded` | `059e172df` | 0 |
| `make test`, nach dem letzten Merge von `main` | `e6ca2b744` | 0 |
| `make spec-abdeckung`, nach dem letzten Merge von `main` | `e6ca2b744` | 0 |
| `make gates` auf `main` | `104e3c702` | 0 |

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer: keiner.

Alle berührten Sub-Areas GF.
