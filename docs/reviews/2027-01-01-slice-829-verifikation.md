# Verifikation von slice-829 am Stand 4eba36844 — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `b38555e25..4eba36844` auf dem Zweig `slice-829`

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-829, Code-Review vom selben Tag
- [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
- `SPEC-041` d) bis i), `SPEC-005` Nr. 4, [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4,
  `SPEC-004`, `SPEC-461` Nr. 2 a), `SPEC-463` Nr. 5, `SPEC-044`, `SPEC-466`, `SPEC-542` Anm. 10
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)
- Protokolle des Implementers zu `make contract-test`, `make integration-test`, `make spec-abdeckung`, `make gates` und
  zu seinen Mutationen

Selbst gefahren, in einem eigenen Klon von `4eba36844`: `make stempel-check`, `make spec-abdeckung`,
`make docs-check-host`, zwölf eigene Mutationen und ein Lauf ohne Änderung. `make gates`, E2E und Integration fuhr die
Verifikation nicht.

---

## Verdikt

**Bestanden, mit offenem E2E.** Die ersten beiden Liefer-Punkte sind bestätigt, der dritte bis auf seine Stufe E2E
(RP-15). Kein Befund blockiert. Nach `done/` geht der Slice erst mit dem E2E-Beleg und den Schritten der Closure.

| DoD | Verdikt | Beleg |
|---|---|---|
| **Ablösen** (RP-1 bis RP-7, RP-17) | bestätigt | Code und Fälle gelesen; eigene Mutationen A1 bis A4, A8, A10 und A11 rot |
| **Nachweis** (RP-1, RP-8, RP-9) | bestätigt, V-1 | Code und Fälle gelesen; A6 und A10 rot, A7 grün |
| **Anderes Paket und Abbruchangaben** (RP-10 bis RP-14, RP-16) | bestätigt | A5, A9 und A12 rot |
| Derselbe Punkt, „Der Weg läuft im E2E“ (RP-15) | offen | Fall gelesen, folgt `REG-E2E-021`, übersetzt in `make spec-abdeckung`; nicht gefahren |
| Jede Zelle rot unter ihrer Mutation, Satztabelle stimmt | bestätigt außer RP-15 | 58 Mutationen im Protokoll, allein M13 grün; der Plan begründet sie als gleichwertig, M13b ist rot. Zellen gegen die drei Testklassen gelesen |
| Zusätzlicher Lauf von `make e2e-embedded` vor dem Review | offen, V-2 | kein Beleg am Stand |
| Anwenderdoku nach §3 | bestätigt, V-4 | vier Schritte, Abhilfe und Text zum Abbruch gegen Code und `SPEC-041` f) gelesen |
| `@spec` und Matrix | bestätigt | Matrix neu erzeugt, bytegleich, 0 Befunde |
| `make stempel-check` | bestätigt | Exit 0; 53 von 53 Test-Einheiten übernommen, keine lief; die Hashes aller fünf Integrations- und Generator-Einheiten neu gebildet, gleich den Stempeln |
| E2E-Targets an der Closure (`SPEC-542` Anm. 10 Nr. 7) | offen | Auslöser liegt vor: Dateien unter `referenzanwendung/` |
| `make gates` | bestätigt für `4eba36844` | Nachweis nennt Commit und Tree dieses Stands, der Inhalts-Hash ist neu gebildet und gleich; Protokoll Exit 0. Auf dem Stand für `main` neu |
| Review und Verifikation | offen bis zum Eintrag | Review-Report liegt; der Report der Nachschau zu F-1 und F-2 fehlt am Stand |
| Closure-Notiz, Register, Risiken aus §6, Paarungen | offen | Closure |

**Einstufung** nach `harness/conventions.md` §Kritikalität von DoD-Punkten:

| Punkt | Stufe | Geschützte Eigenschaft und Folge |
|---|---|---|
| Ablösen | sicherheitskritisch | Allein ein vollständig geprüfter Stand ersetzt den aktiven, und ein Fehler der Datenhaltung löst keinen ab. Bliebe ein alter Auftrag offen oder ein Attribut unberechnet, wirkten veraltete Werte in Berechtigungen |
| Nachweis | sicherheitskritisch | Ein manipulierter Stand steht im Audit. Fehlt das Ereignis, verschwindet die Manipulation mit der Ablösung |
| Anderes Paket, Abbruchangaben | korrektheitskritisch | Ohne lesbaren Inhalt ist nicht feststellbar, ob die Stände zusammen zulässig sind; ein unbelegter Abbruch beendete Instanzen ohne Grundlage |
| Matrix, Sensor-Texte, Anwenderdoku | unkritisch | ändern keine Entscheidung |

**Abgrenzung.** Keine Zeile der DoD sagt zu, was unter „Ausdrücklich NICHT“ steht. Die Ablösung mehrerer nicht ladender
Pakete, die Felder `attributeIds` und `revision` (slice-626) und die Modellaktivierung sind nicht gebaut und nicht
behauptet. Aufgaben, die den alten Stand pinnen, bleiben nach `SPEC-004` unberührt: Der Diff ändert `blf-engine` nicht.

## Eigene Mutationen

Je Lauf 251 Fälle aus `RegelpaketAbloesung*` in `:blf-testing:test` und `:blf-catalog:test`, JDK 21. Ohne Änderung ist
keiner rot. Alle Mutationen stehen in `RulePackageCatalog.kt`. A4 fuhr auch der Implementer (M37b), die übrigen nicht.
Die roten Fälle scheitern an ihrer fachlichen Prüfung.

| Lauf | Zelle | Mutation | Ergebnis | Darunter |
|---|---|---|---|---|
| A1 | RP-7 | Allein die Aufträge des jüngsten früheren Stands schließen ab | rot | „offene Auftraege bis zum abgeloesten Stand enden …“ |
| A2 | RP-17 | Der abgeschlossene Auftrag behält seine `version` | rot | „ein gleichzeitig ersetzter Auftrag wiederholt die Abloesung“ |
| A3 | RP-7 | Allein Aufträge zu Typen, die der neue Stand rechnet, schließen ab | rot | „offene Auftraege bis zum abgeloesten Stand enden …“ |
| A4 | RP-17 | Ohne Zugang zu den Aufträgen und ohne Regel wird der alte Stand nicht geladen | rot | „ohne Zugang zu den Auftraegen bleibt …“ |
| A5 | RP-5 | Geduldet wird auch nach dem Code `RULE_PACKAGE_INTEGRITY_FAILED` | rot | „ein nicht ladender Stand aus der Schluesselquelle …“ |
| A6 | RP-9, RP-17 | Das Ereignis der Abweisung steht vor dem zum geduldeten Stand | rot | „das Ereignis zum geduldeten Stand uebersteht …“ |
| A7 | RP-9 | Weist danach das Laden eines weiteren Stands ab, entfällt das vorgemerkte Ereignis | **grün** | V-1 |
| A8 | RP-3 | Der abgelöste Stand wird ohne deklarierte Ereignistypen gelesen | rot | „ein nicht ladbarer oder nicht typpruefbarer Stand …“ |
| A9 | RP-11 | Ein nicht typprüfbarer Stand von Q wird übergangen | rot | „ein nicht ladender Stand eines anderen Pakets …“ |
| A10 | RP-9, RP-17 | `TransactionFailed` nach der Prüfung gilt als Abweisung | rot | „ein Fehler an den Aktivierungsauftraegen …“ |
| A11 | RP-6 | Der neue Stand wird ohne die Prüfungen der Aktivierung gelesen | rot | drei Bestandsfälle in `:blf-catalog:test` |
| A12 | RP-8, RP-13 | Ein nicht lesbarer früherer Stand weist auch einen belegten Abbruch ab | rot | „ein heiler frueherer Stand belegt den Abbruch …“ |

## Befunde

### V-1 — Ein Zweig zum vorgemerkten Ereignis hat keinen Fall (LOW, Test, vor der Closure)

- **Quelle:** `SPEC-041` i); Reviewer-Skill, „Tragende Stelle ohne Fall“
- **Stelle:** `RulePackageCatalog.kt` · `return AuditedRejection(failure, toleratedEvents + event)`
- **Befund:** Steht ein Ereignis zu einem geduldeten Stand an und scheitert danach das Laden eines dritten Stands,
  hinterlässt die Abweisung beide Ereignisse. A7 entfernt das erste und lässt jeden Fall grün. Erreichbar ist der Zweig
  allein über einen Teilnehmer, der in `activated` einen Stand lädt; der ausgelieferte Prozesskern tut das nicht. Der
  Code ist richtig, belegt ist er nicht. Die Klasse ist die von F-2 bis F-4 des Reviews.

### V-2 — Der zusätzliche E2E-Lauf liegt nicht vor dem Review (LOW, Ablauf, §7)

- **Quelle:** DoD, „einmal zusätzlich vor dem Review“
- **Befund:** Review und Nachschau liefen ohne ihn. Der Lauf kann den Punkt nur noch der Sache nach erfüllen; §7 nennt
  die Abweichung.

### V-3 — Zwei geänderte Dateien fehlen in §3 (LOW, Plan, vor der Closure)

- **Quelle:** Plan §3, Dateitabelle
- **Befund:** `FreigabenachweisTest.kt` in `blf-catalog` ändert die Erwartung eines Bestandsfalls: Die Aktivierung mit
  beschädigtem Vorgänger gelingt jetzt. `ProzessHerkunftSpeicherTest.kt` in `referenzanwendung/src/test/` zieht den
  Zugang nach. Die Tabelle nennt keine der beiden; die Änderungen selbst sind ohne Beanstandung.

### V-4 — Zwischenstand in der Anwenderdoku (INFO)

- **Stelle:** `docs/user/regelpakete.md` · „nennt das Audit bei Regelpaketen noch nicht“
- **Befund:** Der Satz stimmt mit dem Code überein, „noch“ kündigt aber eine Änderung an. slice-834 zieht ihn nach.

### V-5 — Erster Integrationslauf endete mit `ERROR` (INFO, §7)

- **Befund:** Die Einheit des Keycloak-Connectors scheiterte beim Aufbau der Testumgebung, vor dem ersten Fall. Der
  zweite Lauf mit gleichem Eingangs-Hash ist `PASS` und schrieb den Stempel. Der Diff berührt den Connector nicht.

## Plan gegen Diff

| Gegenstand | Ergebnis |
|---|---|
| `SPEC-041` f) (4) | Duldung nach Herkunft; der neue Stand ist vorher vollständig geprüft; jede Regel gilt als geändert; offene Aufträge aller früheren Stände des Pakets schließen ab; geladen wird bei Regel oder offenem Auftrag |
| `SPEC-041` f) (5) | Code des Stands von Q, bei nicht typprüfbarem `RULE_SNAPSHOT_UNAVAILABLE`; Ereignis zu Q anstelle des nach h) |
| `SPEC-041` h) | `EXECUTED` ohne `ruleApproval` bestand vorher; der Plan nennt es, slice-834 behebt es |
| `SPEC-041` i) | je Stand ein Ereignis, vor Aktivierung oder Abweisung, in derselben Transaktion |
| `SPEC-005` Nr. 4 | Lesen allein auf den Aufbau, Code des zuerst gelesenen nicht lesbaren Stands, Weg in zwei Schritten belegt |
| [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 | gebaut ohne `attributeIds` und `revision`, wie in §1 ausgeschlossen |
| `spec/` im Diff | unverändert, wie geplant. Die neueren Änderungen an `SPEC-004` auf `main` berühren keine Stelle des Slice |
| Kompositionen | beide binden die drei Operationen; der PostgreSQL-Adapter liefert alle offenen Aufträge ohne Grenze und ersetzt nur bei gleicher `version` |
| [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | Auswahlliste wächst um `prove` und `loadedWitness`, keine Methode entfällt; `AuthorityRules.java` unverändert |
| `docs/user/` | Codes, Folge der Ereignisse, `PORT_NOT_CONFIGURED`, Grenze bei zwei nicht ladenden Paketen und Abbruch in zwei Schritten stimmen mit dem Code überein |
| `harness/README.md`, `harness/sensors/` | geänderte Zeilen und Beschreibungen passen zu den Fällen |

## Offen: was der E2E-Lauf belegen muss

1. `make e2e-embedded` über den Budget-Runner auf dem Stand nach der Übernahme von `main`, Exit 0. Der Bericht nennt
   Commit, Betriebsart und bei einem seriellen Lauf den Grund des Runners.
2. `RegelpaketAbloesungDurchstichTest`, „ein geaenderter Regelpaketstand wird abgeloest und sperrt allein andere
   Pakete“, ist gefahren und `PASS`, nicht übersprungen. Damit ist gegen PostgreSQL belegt:
   - B 2 ist mit `RULE_PACKAGE_INTEGRITY_FAILED` und genau einem Ereignis `LOADED` zu A 1 abgewiesen, aktiv bleiben
     A 1 und B 1.
   - A 2 ist aktiv, das Ereignis zu A 1 steht vor dem der Aktivierung, und beide Objekte von A sind neu berechnet, auch
     das mit gleicher Regel. Danach gelingt B 2.
   - Sind die Inhalte von A 2 und B 2 geändert, sind A 3 und B 3 abgewiesen, jede mit dem Ereignis zum anderen Paket.
3. Zwei Mutationen färben diesen Fall rot. Zu RP-1: Der nicht ladende Stand wird nicht geduldet, rot an der Aktivierung
   von A 2; oder allein geänderte Regeln erhalten einen Auftrag, rot an der Menge der neu berechneten Objekte. Zu RP-10:
   Ein nicht ladender Stand von Q wird übergangen, rot, weil die Aktivierung von B 2 gelingt.
4. `RuleActivationPostgresTest` ist mit dem neuen Zugang zu den Aufträgen `PASS`.
5. An der Closure fährt auch `make keycloak-e2e-embedded` (`SPEC-542` Anm. 10 Nr. 7). §7 nennt je Target Exit und
   Commit.

Danach: V-1 bis V-3, Report der Nachschau eintragen, `make gates` auf dem Stand für `main`, Closure-Notiz mit
Lerneintrag, Register, Ausgang der drei Risiken aus §6.
