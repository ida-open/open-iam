# Slice slice-444: Reaktionen der Typregistrierung, der Schemaabfrage und des Snapshot-Vergleichs des Katalogs festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Spezifikation und, wo die Entscheidung das Ist
ändert, Hauptcode wie die übrigen Träger der Welle (etwa
[slice-440](../done/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-253` Nr. 4 f) und g) · `SPEC-255` Nr. 3 · `SPEC-300` Nr. 3 b) · `SPEC-465` Nr. 4 ·
`SPEC-440` Nr. 6 h) · `SPEC-041` e) und h) · `SPEC-354` · `SPEC-486` Nr. 1 a) · `SPEC-454` Nr. 4 und Nr. 7 ·
`SPEC-462` Nr. 1 a), Nr. 4 und Nr. 6 e) · `SPEC-386` Nr. 6 · `SPEC-441` Nr. 2 e).

**Verantwortlich:** pt9912 mit Claude, Zweig `slice-444`

**Autor:** Claude (Planner, Closure von
[slice-418](../done/wave-011-testabdeckung/slice-418-testkommentare-von-catalog-process-rules-und-security-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Je Stelle aus der Liste unten steht danach eine Entscheidung des Architects: Die Spezifikation legt die
Reaktion fest, oder der Fall prüft nur noch, was die Stelle sagt, oder der Fall entfällt mit Entscheidung als Ziel der
Umzugsbilanz. Die Stellen sind beim Nachtag der Testkommentare von `blf-catalog` und `blf-process` aufgefallen (Review
und Verifikation von slice-418, F-2, V-2, V-3, Abweichung 1; Nr. 7 bis 13 von slice-445: Review F-1 bis F-3,
Verifikation V-4, Abweichungen der Closure); dort bekam keine eine Entscheidung, weil der Slice nur
Kommentare ändert. Die KDocs der Fälle nennen das Ist („gilt so im Code; die Spezifikation nennt …“) ohne Nummer des
Trägers; die Entscheidung löst sie auf oder ergänzt die Nummer (wave-011-testabdeckung §5, Regel 7 des Eintrags „seit
slice-424“).

1. **Fehlercode eines Providers, der sich nicht laden lässt oder dessen Typliste sich nicht lesen lässt:**
   `TypeRegistryTest` (zwei Fälle) und `TypeRegistryBoundariesTest` („ein Provider, dessen Klassen sich nicht laden
   lassen …“) erwarten `TYPE_REGISTRATION_INVALID`, getaggt `SPEC-253` Nr. 4 f). Nr. 4 f) nennt den Fehler einer
   Deklaration; ein Provider ist keine Deklaration. Lesart A: Der Provider zählt als Deklaration, die Spezifikation
   sagt es. Lesart B: Sein Fehler hat einen eigenen Code. Lesart C: Der Rand bleibt als benannte Grenze.
2. **Meldungstext statt Code und Feldpfad:** `TypeRegistryBoundariesTest` „der Fehler einer Klasse steht allein …“
   prüft den vollen Meldungstext, „zwei Konstruktoren mit gleich vielen Parametern …“ die Meldung „kein eindeutiger
   Konstruktor“, „eine Java-Klasse mit vertauschten Parametern gleichen Typs …“ zwei Meldungstexte. `SPEC-253` Nr. 4 f)
   und g) nennen Code und Feldpfad ohne Wert, keinen Wortlaut und keine Ursache-vor-Folge-Regel. Lesart A: Die
   Spezifikation führt den Text oder seine Form. Lesart B: Die Fälle prüfen nur Code und Feldpfad.
3. **Welcher Fehler bei mehreren gemeldet wird:** `TypeRegistryInvalidTest` „mehrere Fehler melden den kleinsten
   Feldpfad, in jeder Reihenfolge der Klassen“ (Klassen-Tag `SPEC-253` Nr. 4 f)); die Festlegung sagt „scheitert als
   Ganzes“, nicht welcher Fehler gemeldet wird. Lesart A: Die Spezifikation legt die Ordnung fest. Lesart B: Der Fall
   prüft allein, dass genau einer gemeldet wird.
4. **Kennung des Mandanten ohne gültige Form:** `SchemaQueryTest` „ohne Mandant oder mit ungültiger Kennung entsteht
   keine Transaktion“ erwartet `TENANT_UNKNOWN` bei null Ausführungen für `a b` und die leere Kennung. `SPEC-300`
   Nr. 3 b): „Der Mandantensatz wird in der Transaktion des Aufrufs gelesen. Ein unbekannter oder gelöschter Mandant
   ergibt `TENANT_UNKNOWN`“. Lesart A: Eine Kennung ohne gültige Form ist unbekannt, ohne den Satz zu lesen. Lesart B:
   Auch sie wird gelesen, und der Code öffnet eine Transaktion.
5. **Leere `version` im Vergleich:** `SnapshotComparatorTest` „gleiche version ist kompatibel mit leerer Liste, ohne
   version zählt der Inhalt“: Die zweite Hälfte (zwei Snapshots ohne `version` mit verschiedenem Inhalt sind
   `INCOMPATIBLE`) schreibt das Ist fest; `SPEC-255` Nr. 3 sagt zu einer leeren `version` nichts. Lesart A: Die
   Spezifikation nennt den Vergleich des Inhalts. Lesart B: Der Fall prüft nur die erste Hälfte.
6. **Inhalt ohne `payload` des Typs:** `EventTriggerTest` „ein Inhalt ohne payload des Typs ist ein Fehler des
   Schreibers“ erwartet irgendeine `RuntimeException` aus `EventTrigger.of`; er trägt keinen Tag. `SPEC-465` Nr. 4
   nennt die Pflichtfelder je Ereignistyp, `SPEC-440` Nr. 6 h) die Anhängung über `EventWriter`; welche Reaktion
   `EventTrigger` auf einen Inhalt ohne Pflichtfeld zeigt, steht dort nicht. Lesart A: Die Spezifikation nennt die
   Reaktion und die Art des Fehlers; der Fall bekommt den Tag. Lesart B: Der Fall bleibt ohne Tag, das Ist bleibt
   benannte Grenze.
7. **Ereignis der Abweisung ohne Berechtigung:** `RulePackageCatalogTest` „ohne Berechtigung keine Wirkung und kein
   Ereignis“ (Tag `SPEC-041` g) (4)) erwartet `ACCESS_DENIED` ohne Wirkung und im Audit allein das Ereignis der
   Übergabe; der Autorisierungsschritt des Falls wirft eine einfache `BlfException` ohne Ereignis, der Code erfasst die
   Abweisung über `AuditedAuthorizationRejection` als Ereignis mit `REJECTED` (Review F-1, Verifikation V-4 von
   slice-445). `SPEC-041` e) und h) nennen es („Jede Abweisung … wird als Ereignis mit `REJECTED` erfasst“), ebenso
   `SPEC-123` e). Lesart A: Der Fall prüft das Ereignis `REJECTED` der Abweisung (der Aufbau erzeugt es), der Name
   „und kein Ereignis“ entfällt (Umzug mit Eintrag in `### Fall → Ziel`). Lesart B: Der Fall prüft allein „keine
   Wirkung“; das Ereignis der Abweisung hält ein anderer Fall.
8. **Fehler der `INSTALLATION_ID` außerhalb der Form:** `FreigabenachweisTest` „eine INSTALLATION_ID ausserhalb der Form
   nimmt die Komposition nicht an“ (Tag `SPEC-354`) erwartet `IllegalArgumentException` für `""`, `"a b"` und 65
   Zeichen; `SPEC-354` nennt `INSTALLATION_CONFIGURATION_INVALID` bei der Initialisierung. Lesart A: Die Komposition
   meldet den Fehlercode, der Fall folgt. Lesart B: Die Komposition weist mit einer Ausnahme ab, und die Spezifikation
   sagt es.
9. **Mandanten des Laufs über alle Mandanten:** `ProcessKernelTest` „der Lauf ueber alle Mandanten fragt allein die
   aktiven“ (Tag `SPEC-486` Nr. 1 a)) erwartet, dass der Lauf allein aktive Mandanten fragt; `SPEC-486` Nr. 1 a) nennt
   „ohne die in DELETED“. Lesart A: Die Spezifikation nennt „allein aktive“. Lesart B: Der Fall prüft nur den Ausschluss
   von `DELETED`, ein Zustand dazwischen bleibt ohne Fall.
10. **Ausfall der Bereinigung im Worker:** `ProcessWorkerTest` „Bereinigungsfehler hält den lokalen Prozessschritt nicht
    auf“ (`SPEC-454` Nr. 7, `SPEC-462` Nr. 6 e)) und „Bereinigungsfehler hält den Adapteraufruf nicht auf“ (`SPEC-454`
    Nr. 4, `SPEC-462` Nr. 6 e)): Der Ausfall einer Bereinigung hält die reguläre Arbeit des Workers nicht an;
    die Spezifikation nennt den Worker und seine Arbeiten, nicht den Ausfall einer davon. Lesart A: Die Spezifikation
    nennt es. Lesart B: Die Fälle verlieren den Tag, das Ist bleibt benannte Grenze.
11. **Sperren je Versuch und Umschalten bei der Wiederholung:** `ProcessKernelTest` „END_ASSIGNMENT wiederholt unter
    SHARED und entfernt die Aufzeichnung im Abschlusscommit“, „ASSIGN_ROLE wiederholt ohne zweiten Handler …“ (Sperrmodi
    je Versuch, Sperre der Aufzeichnung hinter dem Mandantensatz) und „Konflikte vor und nach Replay-Umschalten teilen
    das Limit von zwei Versuchen“ (Umschalten von `ADVANCE` auf `SHARED`): `SPEC-386` Nr. 6 nennt den Rechtezähler vor
    dem Mandantensatz und die vorab bestimmte Sperre mit Neubeginn bei Abweichung, nicht die Sperre der Aufzeichnung,
    nicht den Modus je Befehl und nicht das Umschalten. Lesart A: Nr. 6 nennt sie. Lesart B: Die Fälle prüfen nur das
    Ergebnis der Wiederholung, die Sperrfolge bleibt Ist.
12. **Typ von `identityId` in der Prüfung der Regelsprache:** `RuleCheckerTest` „den Typ eines Feldes nennt die
    Deklaration des Befehls“ (Tags `SPEC-457` Nr. 3, `SPEC-462` Nr. 4, `SPEC-401` Nr. 1 a)) gilt unter der eigenen
    Deklaration des Falls mit `identityId` als `TEXT`; `SPEC-462` Nr. 4 nennt `identityId` vom Typ `UUID`. Lesart A: Der
    Fall prüft mit der Deklaration der Spezifikation (`UUID`). Lesart B: Der Fall belegt allein, dass die Typen aus den
    `ProcessDeclarations` kommen, und verliert den Tag `SPEC-462` Nr. 4.
13. **Lesen einer gespeicherten Definition:** `RulePackageCatalogTest` „der Graph einer alten Definition bleibt lesbar“
    (Tag `SPEC-462` Nr. 1 a)): `RuleChecker.check` liest eine gespeicherte Definition mit erreichbarer Anlage, allein
    `checkCreationPaths` weist sie ab; `SPEC-462` Nr. 1 a) nennt die Zulassung bei der Paketübergabe und für aktive
    Fassungen eine Nachfolgefassung, nicht das Lesen. Lesart A: Nr. 1 a) nennt das Lesen. Lesart B: Der Fall verliert
    den Tag, das Ist bleibt benannte Grenze.

Die Nummern 7 bis 13 stammen aus Review und Verifikation von slice-445 (Abweichungen der Closure).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entscheidung zwischen den Lesarten durch den Slice-Autor — Sache des Architects.
- Keine Änderung anderer Fälle der Dateien aus §3 — sie tragen ihre Tags nach slice-418 und slice-445 und stehen nicht
  im Widerspruch zu ihrer Festlegung.
- Keine Fälle, die ein Ist in `blf-engine`, `blf-persistence-postgresql` oder dem Keycloak-Connector festschreiben —
  die tragen [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) und
  [slice-440](../done/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md).
- Keine Änderung des Lastenhefts — [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)
  nennt keine dieser Reaktionen; ein Widerspruch dort wäre ein Change Request.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Entscheidung: Der Architect legt je Nummer 1 bis 13 eine der Lesarten fest; wo die Spezifikation die Reaktion
      nennt, steht sie in `spec/specification.md` (`SPEC-253`, `SPEC-255`, `SPEC-300`, `SPEC-465`, `SPEC-041`,
      `SPEC-354`, `SPEC-486`, `SPEC-454`, `SPEC-462`, `SPEC-386`), ohne ADR und
      Slice im Text.
- [ ] Angleichung: Hauptcode und Fälle stimmen mit der Entscheidung überein; je Nummer trägt der Fall den Tag nur für
      den Teil, den die Festlegung nennt, oder die Abweichung steht im KDoc mit der Nummer dieses Slice, bis sie
      aufgelöst ist. Eine Mutation je geänderter Reaktion wird in einem eigenen Arbeitsbaum rot gesehen.
- [ ] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| `spec/specification.md` (`SPEC-253` Nr. 4, `SPEC-255` Nr. 3, `SPEC-300` Nr. 3, `SPEC-465` Nr. 4, Historie) | update | je Lesart: Reaktion genannt |
| `blf/core/blf-catalog/src/main/` (Typregistrierung, `SchemaQuery`, `SnapshotComparator`) | update (bedingt) | nur wo die Entscheidung das Ist ändert |
| `blf/core/blf-catalog/src/test/` (`TypeRegistryTest`, `TypeRegistryBoundariesTest`, `TypeRegistryInvalidTest`, `SchemaQueryTest`, `SnapshotComparatorTest`) | update | die Fälle der Nummern 1 bis 5 und ihre KDocs |
| `blf/core/blf-process/src/test/` (`EventTriggerTest`, `ProcessKernelTest`, `ProcessWorkerTest`) | update | die Fälle der Nummern 6 und 9 bis 11 |
| `blf/core/blf-catalog/src/test/` (`RulePackageCatalogTest`, `FreigabenachweisTest`) | update | die Fälle der Nummern 7, 8 und 13 |
| `blf/core/blf-rules/src/test/` (`RuleCheckerTest`) | update | der Fall der Nummer 12 |
| `docs/plan/adr/` | neu (bedingt) | nur bei einer Entscheidung mit Architektur-Wirkung |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: der Architect entscheidet je Nummer; der Plan wird um die Lesarten fortgeschrieben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-418](../done/wave-011-testabdeckung/slice-418-testkommentare-von-catalog-process-rules-und-security-in-tag-form-bringen.md)
liegt in `done/` und ist auf `main` gemergt (die KDocs des Ist stehen dort), und kein Slice in `in-progress/` ändert
die Testdateien aus §3 (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung der Schnittstelle der Typregistrierung nach sich;
  dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Eine Lesart verlangt eine Änderung des Lastenhefts (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der dreizehn Nummern hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist
grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Entscheidung ändert das Ist des Hauptcodes (Nr. 1 oder 4, Lesart B); dann ändern sich die Stempel der Einheit
  `test-blf-catalog` und jeder Einheit, die das Modul im Klassenpfad nennt.
- Der Tag eines Falls ist schmaler als der Klassen-Tag von `TypeRegistryInvalidTest` und `SnapshotComparatorTest`; die
  Entscheidung setzt ihn an die Fälle statt an die Klasse, wo die Fälle verschiedene Festlegungen prüfen.
- Wand `ProcessKernelTest`: Die Klasse hat ab der Zeile `class` 567 Zeilen und 33 Zeilen Spielraum unter
  `MAX_LINES_PER_CLASS` (600, `SPEC-180`; Verifikation V-1 von slice-445). Wer für Nr. 9 oder Nr. 11 KDoc verlängert
  oder Fälle ergänzt, misst den Spielraum vorher; reicht er nicht, ziehen Fälle mit Eintrag in `### Fall → Ziel` in eine
  Klasse desselben Pakets (Muster: `ChainedAuditWriterTest`), die Schwelle bleibt und eine Ausnahme entsteht nicht.
  Derselbe Hinweis steht bei
  [slice-337](../done/wave-011-testabdeckung/slice-337-prozesskern-belegen.md), dessen Fälle dieselbe Klasse erreichen
  können.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Spezifikation, Testquellen von `blf-catalog` und `blf-process`, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice;
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` — der Klassen-Tag über Fälle, die die Festlegung nicht nennt.

Alle berührten Sub-Areas GF.
