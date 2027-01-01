# Slice slice-709: Regelpaket und Prozess im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md)
(Fitness Function, Zeile „E2E“) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md)
(Fitness Function, Zeile „Regelpaket-E2E“)

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-003`, `E2E-008`, `E2E-014`, `E2E-018`) · `SPEC-466` (`REG-E2E-001`,
`REG-E2E-002`, `REG-E2E-008`, `REG-E2E-019`) · `SPEC-464` · `SPEC-041` c) bis h) · `SPEC-011` · `SPEC-186` Nr. 2 ·
`SPEC-086` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Acht Szenarien zu Übergabe, Freigabe, Zyklen, gebundenem Stand und Prozessdefinition laufen vollständig mit
PostgreSQL in der Basiskomposition.

**`REG-E2E-019`:** Bei `ACCESS_DENIED` für Übergabe und Aktivierung entsteht kein Audit-Ereignis; es gilt `SPEC-041` g)
(4). Der Architect hat das am 2026-12-23 entschieden und berichtigt den Wortlaut des Szenarios in `SPEC-466`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Der Logeintrag einer solchen Ablehnung — ihn baut und belegt [slice-063](slice-063-log-der-ablehnungen.md).
- Unbekannter Operator im Ausdruck (`REG-E2E-003`) und Zyklen über Paketgrenzen — sie trägt
  [slice-645](../done/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md).
  Hier liegen die nicht freigegebene Funktion und
  Zyklen innerhalb eines Pakets.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Übergabe und Freigabe:** `E2E-003`, `REG-E2E-001`, `REG-E2E-002` und `REG-E2E-019` laufen vollständig (U1 bis
      U9).
- [ ] **Abweisung ohne Ausführung:** `E2E-014` und `E2E-018` laufen vollständig (D1 bis D5).
- [ ] **Auswertung:** `E2E-008` und `REG-E2E-008` laufen vollständig (S1 bis S3).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (drei neue Testklassen; ein Helfer, der Pakete außerhalb des Frameworks unterschreibt) | neu | U, D und S |
| `NeuberechnungTest.kt`, `RuleActivationPostgresTest.kt`, `TenantModelPostgresTest.kt`, `GanzerWegTest.kt` ebenda | update | allein Tags der schon belegten Teilfälle |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** 4 neue Kotlin-Dateien, keine im Hauptcode.

**Schon belegt:** Diese Fälle bleiben, wo sie sind, und bekommen allein das Tag ihres Szenarios; der Slice schreibt sie
nicht neu. Es sind: Übergabe ohne Freigabe und mit fremdem Schlüssel, JSON-Zahl und Selbstzyklus (`NeuberechnungTest`),
atomare Aktivierung mit Abbruch vor dem Commit (`RuleActivationPostgresTest`), Lesestand bis zum Ende des Aufrufs
(`TenantModelPostgresTest`) und die Zuweisung aus einer Regel (`GanzerWegTest`).

**Zustandsraum:** U: Datei × Nachweis (gültig, Mandant fremd, Digest falsch, dieselbe Person zweimal) × Verfahren
(`ED25519`, `ECDSA_P256`) × Recht. D: Ort (Regel, Prozess) × Inhalt (Funktion nicht freigegeben, Textliteral,
zulässig); Zykluslänge (2, 3). S: Snapshot (vorhanden, fehlt), Identität (mit, ohne Wert), Sprung (vorwärts, zurück).

**Matrix nach Klassen** (alle in `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 | `REG-E2E-001`: Beispiel mit anderer Einrückung und Schlüsselreihenfolge, je mit `ED25519` und `ECDSA_P256` | Digest wie in `SPEC-464`; Aktivierung gelingt | E2E | Digest über die Bytes der Datei |
| U2 | `REG-E2E-001`: ein Literal geändert; abweichender `digest` im Nachweis | je `RULE_PACKAGE_INTEGRITY_FAILED`; der aktive Stand bleibt | E2E | allein der Digest im Nachweis wird geprüft |
| U3 | `REG-E2E-001`: Nachweis für einen anderen Mandanten | `RULE_PACKAGE_SCOPE_MISMATCH`; der aktive Stand bleibt | E2E | `scope` nicht verglichen |
| U4 | `E2E-003`: dieselbe Person unterschreibt als Ersteller und Freigebende, mit einem und mit zwei Schlüsseln | `RULE_PACKAGE_NOT_APPROVED`; der aktive Stand bleibt | E2E | allein die Schlüssel werden verglichen |
| U5 | `E2E-003`: Datei nach der Freigabe geändert | Abweisung wie U2; der aktive Stand bleibt | E2E | Freigabe gilt für `packageId` und `version` |
| U6 | `REG-E2E-002`: `null`, doppelter Schlüssel, unbekanntes Feld, Schlüssel außerhalb des Musters, U+007F, Byte-Order-Mark, fehlender Eintrag in `schemaRefs` | je `RULE_PACKAGE_REJECTED` mit Feldpfad; nichts gespeichert, keine `sequence` | E2E | je Eingabe: Prüfung entfällt; `sequence` vor der Prüfung vergeben |
| U7 | `REG-E2E-019`: `submit` ohne `rulepackage.submit` | `ACCESS_DENIED`; keine Entgegennahme, kein Audit-Ereignis | E2E | Ereignis `RULE_PACKAGE_CHANGE` mit `REJECTED` |
| U8 | `REG-E2E-019`: `activate` eines gültigen Stands ohne `rulepackage.activate` | `ACCESS_DENIED`; der aktive Stand bleibt, kein Audit-Ereignis | E2E | wie U7 |
| U9 | `REG-E2E-019`: gelungene Übergabe ohne Aktivierung | genau ein `RULE_PACKAGE_CHANGE` mit `transition` `RECEIVED` und dem Ersteller in `author` | E2E | `author` nennt den Übergebenden |
| D1 | `E2E-014`: nicht freigegebene Funktion (`exec`, `sql`, Klassenpfad) in einer Regel | `RULE_PACKAGE_REJECTED`; Effektjournal leer, Zähler 0, kein Delta an Zustand und Outbox, aktiver Digest gleich | E2E | Funktionsname erst bei der Auswertung geprüft |
| D2 | wie D1 in einer Prozessdefinition | `PROCESS_DEFINITION_INVALID`, sonst wie D1 | E2E | Ausdrücke der Prozessschritte ungeprüft |
| D3 | `E2E-014`: Textliteral mit demselben Text; Entwurf allein mit zugelassenen Funktionen | beide werden veröffentlicht; das Literal steht als Wert im Ergebnis | E2E | Abweisung nach Textmuster |
| D4 | `E2E-018`: A aus B, B aus A | `RULE_CYCLE_DETECTED` mit beiden Regelkennungen; keine neue Version | E2E | allein der Selbstzyklus wird erkannt |
| D5 | `E2E-018`: A aus B, B aus C, C aus A; danach eine Auswertung | wie D4 mit drei Kennungen; der bisherige Stand wertet aus, kein Auftrag der Neuberechnung | E2E | Kennungen unvollständig; Übergabe legt Aufträge an |
| S1 | `E2E-008`: Snapshot-Wechsel während einer Auswertung | der laufende Aufruf nutzt den alten Stand, der nächste den neuen | E2E | Stand je Regel neu gelesen |
| S2 | `E2E-008`: gebundener Snapshot fehlt lokal | `RULE_SNAPSHOT_UNAVAILABLE` am Port; keine Mutation, kein Ereignis | E2E | Rückfall auf den aktiven Stand |
| S3 | `REG-E2E-008`: Identität ohne und mit Abteilung `finance`; Definition mit Sprung zurück | ohne: Instanz `COMPLETED` ohne Wirkung; mit: genau eine Zuweisung mit Herkunft `RULE`; Sprung: `PROCESS_DEFINITION_INVALID` | E2E | fehlender Wert gilt als zutreffend; Sprung zurück angenommen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `E2E-003`: SoD; Digest; atomare Aktivierung; Manipulation | U4; U1; schon belegt; U5 |
| `E2E-008`: gebundener Stand; fehlender Snapshot | S1; S2 |
| `E2E-014`: Abweisung ohne Ausführung; Textliteral und Gegenfall | D1 und D2; D3 |
| `E2E-018`: direkt und transitiv; Auswertung danach, kein Auftrag | D4 und D5; D5 |
| `REG-E2E-001`: Digest und Verfahren; drei Abweisungen | U1; U2 und U3 |
| `REG-E2E-002`: acht Eingaben | U6; die JSON-Zahl ist schon belegt und bekommt dort den Feldpfad |
| `REG-E2E-008` | S3 |
| `REG-E2E-019` nach `SPEC-041` g) (4) und h) | U7; U8; U9 |
| [ADR-0009](../../adr/0009-zentraler-business-logic-catalog.md), Fitness Function, Zeile „E2E“: `E2E-008` | S1; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md), Fitness Function, Zeile „Regelpaket-E2E“: `REG-E2E-001`, `REG-E2E-002` | U1 bis U3; U6; verteilter Lauf [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Übergabe und Freigabe / Abweisung ohne Ausführung / Auswertung | U1 bis U9 / D1 bis D5 / S1 bis S3 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) ist eröffnet.
[slice-834](slice-834-freigabenachweis-im-audit-jedes-regelpakets-fuehren.md) liegt in `done/`;
U9 liest `author` im Audit der Regelpakete.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das die Fälle in der
verteilten Komposition wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): D1 bis D5 gehen in einen eigenen Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Ein Fall wird durch den Hauptcode rot; der Befund bekommt einen eigenen Slice,
  auf den dieser wartet.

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

- Zeigt `REG-E2E-019` beim Start noch den alten Wortlaut, widersprechen sich Tag und Fall; der Planner liest den Satz
  vor dem Start — **Ausgang:** bei der Closure.
- S3 braucht einen Prozess, der ohne Wert endet, statt zu scheitern; der Aufbau folgt dem Beispiel aus `SPEC-464`
  unverändert — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein den E2E-Quellsatz
unter `referenzanwendung/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (die Szenarien
standen in der Spezifikation und in keinem Plan) und `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`
(vorhandene Teilfälle tragen die Kennung nicht).

Alle berührten Sub-Areas GF.
