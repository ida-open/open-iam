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
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Nr. 7, Nr. 8) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-253` Nr. 4 f) und g) · `SPEC-255` Nr. 3 · `SPEC-300` Nr. 3 b) · `SPEC-465` Nr. 4 ·
`SPEC-440` Nr. 6 h) · `SPEC-041` e) und h) · `SPEC-354` · `SPEC-486` Nr. 1 a) · `SPEC-454` Nr. 4 und Nr. 7 ·
`SPEC-462` Nr. 1 a), Nr. 4, Nr. 6 e) und Nr. 7 · `SPEC-386` Nr. 6 · `SPEC-441` Nr. 2 e) · `SPEC-445`. Geschärft
(§3): `SPEC-253` Nr. 4 f) (1) bis (4) · `SPEC-300` Nr. 3 b) · `SPEC-255` Nr. 3 · `SPEC-440` Nr. 6 h) · `SPEC-041` g)
(4) · `SPEC-401` Nr. 3 c), auch Rückwechsel auf die erhöhende Sperre und Grenze der Wechsel je Ausführung ·
`SPEC-462` Nr. 1 a) und Nr. 6 e).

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

Die Nummern 7 bis 13 stammen aus Review und Verifikation von slice-445 (Abweichungen der Closure). Die Entscheidung
je Nummer steht in §3 unter *Entscheidungen des Architects*; geändert wird Hauptcode allein für Nr. 8.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Entscheidung zwischen den Lesarten durch den Slice-Autor — Sache des Architects; sie steht in §3.
- Kein Auslöser `RelationChanged.v2` mit auslösendem Objekt (`EventTrigger` liest dort kein Objekt, die Tabelle von
  `SPEC-465` Nr. 4 nennt `sourceId`) — das trägt
  [slice-061](../in-progress/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md); Nr. 6 legt allein
  die Reaktion
  auf eine nicht lesbare Zeile fest.
- Keine Prüfung der Form von `tenantId` in `DefaultAuthorizationStep.resolve` — jeder Driving Port mit
  Sicherheitskontext prüft sie vor ihm (§3, Nr. 4); der Schritt ist kein Driving Port.
- Keine Änderung anderer Fälle der Dateien aus §3 — sie tragen ihre Tags nach slice-418 und slice-445 und stehen nicht
  im Widerspruch zu ihrer Festlegung. Ausnahme: zwei Fälle von `TypeRegistryInvalidTest` bekommen den Tag der neuen
  Sätze f) (2) und f) (3), die ihr Rumpf schon prüft (§3, *Umsetzung je Nummer*).
- Keine Fälle, die ein Ist in `blf-engine`, `blf-persistence-postgresql` oder dem Keycloak-Connector festschreiben —
  die tragen [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) und
  [slice-440](../done/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md).
- Keine Änderung des Lastenhefts — [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)
  nennt keine dieser Reaktionen; ein Widerspruch dort wäre ein Change Request. Keine der Entscheidungen in §3 verlangt
  einen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: Der Architect legt je Nummer 1 bis 13 eine Lesart fest (§3, *Entscheidungen des Architects*);
      wo die Spezifikation die Reaktion nennt, steht sie in `spec/specification.md` (`SPEC-253`, `SPEC-255`,
      `SPEC-300`, `SPEC-440`, `SPEC-041`, `SPEC-401`, `SPEC-462`; für Nr. 8, 9 und 12 trägt der Bestand der
      Spezifikation die Entscheidung), ohne ADR und Slice im Text.
- [x] Angleichung: Hauptcode und Fälle stimmen mit der Entscheidung überein (§3, Spalte *Folge*); je Nummer trägt der
      Fall den Tag nur für den Teil, den die Festlegung nennt, und kein KDoc nennt mehr ein Ist neben der Festlegung.
      Die Mutation der geänderten Reaktion (Nr. 8), der Grenze der Sperrwechsel (Nr. 11) und des Abstands des
      Entfernens (Nr. 10) wird in einem eigenen Arbeitsbaum rot gesehen (§3 *Mutationen*).
- [x] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| `spec/specification.md` (`SPEC-253` Nr. 4 f), `SPEC-300` Nr. 3 b), `SPEC-255` Nr. 3, `SPEC-440` Nr. 6 h), `SPEC-041` g) (4), `SPEC-401` Nr. 3 c), `SPEC-462` Nr. 1 a) und Nr. 6 e), Historie) | update (Architect) | je Nummer die Reaktion, siehe Tabelle unten |
| `blf/core/blf-catalog/src/main/` (`PackageApprovals`) | update | Nr. 8: Code der Festlegung statt `IllegalArgumentException` |
| `blf/core/blf-catalog/src/test/` (`TypeRegistryTest`, `TypeRegistryBoundariesTest`, `TypeRegistryInvalidTest`, `SchemaQueryTest`, `SnapshotComparatorTest`) | update | die Fälle der Nummern 1 bis 5 und ihre KDocs |
| `blf/core/blf-process/src/test/` (`EventTriggerTest`, `ProcessKernelTest`, `ProcessKernelFixture`, `ProcessWorkerTest`) | update | die Fälle der Nummern 6 und 9 bis 11; die Fixture führt Zustand und Instanzen je Mandant (Nr. 9) |
| `blf/core/blf-catalog/src/test/` (`RulePackageCatalogTest`, `FreigabenachweisTest`) | update | die Fälle der Nummern 7, 8 und 13 |
| `blf/core/blf-rules/src/test/` (`RuleCheckerTest`) | update | der Fall der Nummer 12 |
| `docs/plan/adr/` | neu (bedingt) | nur bei einer Entscheidung mit Architektur-Wirkung |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: der Architect entscheidet je Nummer; der Plan wird um die Lesarten fortgeschrieben.

### Entscheidungen des Architects

Lesarten wie in §1; „C“ ist die Lesart des Architects, wo keine aus §1 trägt. Folge nennt, was der Implementer an
Fall, KDoc und Hauptcode zieht; „KDoc ohne Ist“ heißt, der Satz „gilt so im Code; die Spezifikation nennt …“ entfällt.

| Nr. | Stelle | Entscheidung | Folge für Fall, KDoc, Hauptcode |
|---|---|---|---|
| 1 | `SPEC-253` Nr. 4 f) | **A.** Nr. 4 a) zählt den Provider zum Typmodul; das Negative (Typdeklaration) von [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) verlangt den strukturierten Fehler mit Feldpfad und fail-closed. Ein eigener Code (B) erweiterte die Fehlertabelle ohne Anlass im Lastenheft, C ließe einen fail-closed-Weg ungenannt. Neu: f) (1) Provider, f) (2) Feldpfad ohne `typeId` (Klassenname, `TypeModuleProvider`). | Drei Fälle: Tag `SPEC-253 Nr. 4 f) (1) und (2)`; geprüft werden Code und Feldpfad (`TypeModuleProvider: `, `<Providerklasse>: `) statt des Grunds; KDoc ohne Ist. Hauptcode unverändert. |
| 2 | `SPEC-253` Nr. 4 f) und g) | **B** mit Form: Neu f) (3): Meldung beginnt mit Feldpfad und `: `, der Wortlaut des Grunds ist nicht festgelegt. Den Text festzulegen (A) machte eine Diagnose zum Vertrag. Die Ursache vor der Folge trägt f) (4). | „Fehler einer Klasse steht allein“: Feldpfade wie bisher, Volltext entfällt, Tag `SPEC-253 Nr. 4 f) (3) und (4)`. „Zwei Konstruktoren“: Code und Feldpfad `two_constructors`. Java-Fall: Code `TYPE_REGISTRATION_INVALID` und Feldpfade `java_ambiguous`, `java_mismatch` (Nr. 4 g)), ohne Texte. KDocs ohne Ist. |
| 3 | `SPEC-253` Nr. 4 f) | **A.** Neu f) (4): kleinster Feldpfad (UTF-16), kein Folgefehler über Relation oder Erweiterung; trägt Nr. 4 d) (Reihenfolge ohne Wirkung) auf den Fehler. | Fall-Tag `SPEC-253 Nr. 4 f) (4)` neben dem Klassen-Tag; KDoc ohne Ist. |
| 4 | `SPEC-300` Nr. 3 b) | **A.** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a): Ein Mandant, den es nicht gibt, wird abgewiesen, „bevor ein Zugriff auf Daten erfolgt“; eine Kennung ohne Form ist nach `SPEC-301` Nr. 1 a) nie im Mandantensatz. Neu in b): `TENANT_UNKNOWN` vor der Transaktion, ohne den Satz zu lesen. B öffnete eine Transaktion ohne Erkenntnisgewinn. | KDoc ohne „lässt offen“; Tag `SPEC-300 Nr. 3 a) und b)`. Hauptcode unverändert (Menge unten). |
| 5 | `SPEC-255` Nr. 3 | **A.** `SchemaSnapshot` hat eine zweite Form mit leerer `version`, und `compare` ist öffentlich; zwei leere Versionen sagen über den Inhalt nichts. Neu: gleiche, nicht leere `version` ⇒ kompatibel mit leerer Liste; leere `version` ⇒ Vergleich des Inhalts. | KDoc ohne Ist; der Fall prüft beide Hälften unter `SPEC-255 Nr. 3`. |
| 6 | `SPEC-440` Nr. 6 h) | **A.** Neu in h): Fehlt ein Feld, das `ProcessStarter` liest, oder verletzt es die Form (`SPEC-465` Nr. 1, Nr. 4), ist die Zeile nicht lesbar — ohne Messaging-Adapter eine Ausnahme ohne Fehlercode in der Transaktion des Schreibers, über den Broker eine nicht lesbare Nachricht (`SPEC-429` Nr. 6). | Fall bekommt Tags `SPEC-440 Nr. 6 h)` und `SPEC-465 Nr. 4`; erwartet bleibt `UnreadableEvent`. |
| 7 | `SPEC-041` e), g) (4), h) | **C — die Festlegung gilt, der Befund las falsch.** „Jede Abweisung“ in e) meint die Codes von e); `SPEC-123` e) nennt die Abweisungen „der Regelpakete (SPEC-041 e))“, übrige protokolliert das Log. Der Code erfasst eine Verweigerung der Policy ebenfalls ohne Ereignis (`DefaultAuthorizationStep` wirft `BlfException`; `AuditedAuthorizationRejection` trägt allein die Abweisung beim Laden nach `SPEC-041` i)). Neu in g) (4) ein Satz, der das sagt, weil Review und Verifikation dieselbe Fehllesung hatten. | Name, Rumpf und Tag `SPEC-041 g) (4)` bleiben, kein Umzug; KDoc nennt allein die Festlegung. |
| 8 | `SPEC-354` | **A.** Die Zeile von `SPEC-354` und die Tabelle der Codes nennen für einen ungültigen Wert `INSTALLATION_CONFIGURATION_INVALID`; B schwächte eine bestehende Festlegung ab. Spezifikation unverändert. | Hauptcode: `PackageApprovals` wirft `InitializationFailed(INSTALLATION_CONFIGURATION_INVALID, parameter = "INSTALLATION_ID")` statt `require` (Muster `BrokerIntakeBinding`). Fall erwartet Code und `parameter`; KDoc ohne Ist; Mutation (`require` zurück) rot. |
| 9 | `SPEC-486` Nr. 1 a) | **B, ohne Lücke.** Nr. 1 a) (ohne `DELETED`) mit `SPEC-301` Nr. 6 a) (Prozesse ruhen im gesperrten Mandanten) ergibt dieselbe Wirkung wie das Ist; welche Zustände die Umsetzung abfragt, sagt keine Stelle und bleibt frei. Spezifikation unverändert. | Der Fall prüft die Wirkung: Mandanten in `ACTIVE`, `SUSPENDED` und `DELETED` mit je einer fälligen Instanz; `PROCESS_STEP` über `ALL_TENANTS` führt allein die des aktiven aus. Die Abfrage nach `ACTIVE` wird nicht mehr geprüft. Tags `SPEC-486 Nr. 1 a)`, `SPEC-301 Nr. 6 a)`. Wand aus §6 beachten. |
| 10 | `SPEC-462` Nr. 6 e) | **A.** Neu in e): Führt derselbe Worker auch `PROCESS_STEP` bzw. `PROCESS_WAKE`, hält ein gescheiterter Aufruf der einen Arbeit die andere nicht auf, der Worker endet nicht; das Entfernen nach dem Abstand erneut, die andere Arbeit im nächsten Durchlauf. Trägt [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Wiederanlauf). | Beide Fälle behalten ihre Tags; KDoc ohne Ist. |
| 11 | `SPEC-386` Nr. 6, `SPEC-401` Nr. 3 c) | **A, zum Teil schon Bestand.** Die Sperre der Aufzeichnung steht in der Sperrreihenfolge von Nr. 6 („Schlüssel der `commandId`“ nach dem Mandantensatz); der Modus je Befehl folgt Nr. 6 (Beenden einer Zuweisung durch einen Prozess erhöht, sonst die vorab bestimmte Sperre, ohne Angabe geteilt). Neu in `SPEC-401` Nr. 3 c): Die Wiederholung sperrt geteilt; nach erhöhender Sperre und gefundener Aufzeichnung Neubeginn mit geteilter, der nicht gegen `TRANSACTION_MAX_ATTEMPTS` zählt; Konflikte davor und danach zählen gemeinsam. Deckt sich mit Entscheidung Nr. 5 von [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md). Nach der Verifikation (F-1) ebenfalls in c): Verlangt ein geteilt sperrender Schritt eine Erhöhung, beginnt er erhöhend neu; höchstens `TRANSACTION_MAX_ATTEMPTS` Wechsel je Ausführung des Schritts, gleich welcher Auslöser, danach `CONFLICT` als gescheiterter Versuch nach `retryPolicy` (`SPEC-462` Nr. 7). | Erste zwei Fälle: KDoc ohne Ist (die Behauptung „nicht die Sperre der Aufzeichnung“ war falsch). Dritter Fall: Tag `SPEC-401 Nr. 3 c)` dazu, KDoc ohne Ist. Neuer Fall zur Grenze der Wechsel mit Tag `SPEC-401 Nr. 3 c)`; Mutationen der Grenze rot. Hauptcode unverändert. |
| 12 | `SPEC-462` Nr. 4, `SPEC-457` Nr. 3 | **A und B in einem Fall.** Der Fall prüft schon mit der Deklaration der Spezifikation (`identityId` `UUID`, Zeile mit `declarations`); die abweichenden Deklarationen sind Gegenproben dafür, dass der Typ aus `ProcessDeclarations` kommt. Spezifikation unverändert. | Tags bleiben; KDoc nennt die abweichenden Deklarationen als Gegenprobe, nicht als Abweichung. |
| 13 | `SPEC-462` Nr. 1 a) | **A.** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse): Eine Instanz läuft nach dem Stand, mit dem sie begann; Nr. 1 a) setzt aktive betroffene Fassungen bis zur Nachfolgefassung voraus. Neu: Die Prüfung läuft bei Übergabe und Aktivierung, nicht beim Laden und nicht beim Lesen aktiver Stände anderer Pakete (`SPEC-461` Nr. 2 a)). | Tag bleibt; KDoc ohne Ist. Hauptcode unverändert. |

**Geschlossene Mengen gegen den Bestand** (Regel seit wave-012-teststufen):

- Nr. 4 — jeder Driving Port, der den Mandanten aus `SecurityContext.tenantId` (dem einzigen `String`-Mandanten der API)
  nimmt: `SchemaQuery`, `RulePackageCatalog`, `ObjectComponent`, `ProcessInstanceQueries` prüfen die Form vor der
  Transaktion mit `TENANT_UNKNOWN` — konform. `DefaultAuthorizationStep.resolve` ist kein Driving Port und läuft nach
  dieser Prüfung. Die IAM-Module lesen keinen `String`-Mandanten aus dem Kontext. Alle anderen Eingänge nehmen
  `TenantId`, dessen Form der Typ sichert.
- Nr. 8 — jede Stelle, die `INSTALLATION_ID` als Konfiguration annimmt: `BrokerIntakeBinding` (`InitializationFailed`),
  `AuditJson` und `PostgresAuditChain` (`BlfException` mit dem Code) konform; `PackageApprovals` (`require`) weicht ab
  und wird angeglichen. Die Invariante in `AuditEvent` (`require`) prüft einen schon angenommenen Wert und ist keine
  Annahme der Konfiguration.
- Nr. 13 — Aufrufe von `RuleChecker.checkCreationPaths`: Übergabe und Aktivierung in `RulePackageCatalog`, sonst
  keiner — konform.
- Nr. 1 — Fehlerwege der Typregistratur ohne `typeId`: nicht ladbarer Provider, nicht lesbare und nicht ladbare
  Typliste, Klasse ohne oder mit ungültiger `@ObjectType` — alle mit Feldpfad nach f) (2), konform.

**Akzeptierte Negative:**

- Bei gleichem Feldpfad zweier Fehler entscheidet im Code der Grund; f) (4) legt das nicht fest, weil der Wortlaut des
  Grunds nach f) (3) frei ist. Kein Fall soll es festschreiben; wer zwei Gründe auf einem Pfad prüft, prüft den Pfad.
- Ob `DefaultAuthorizationStep.resolve`, direkt mit einer Kennung ohne Form gerufen, `TENANT_UNKNOWN` meldet, bleibt
  offen: Kein Driving Port ruft ihn so, und eine eigene Umsetzung eines Ports prüft nach `SPEC-300` Nr. 3 b) vorher.
- Eine ADR entsteht nicht: Keine Entscheidung hat Architektur-Wirkung, und keine weicht von einer Accepted-ADR ab
  (Nr. 11 setzt Entscheidung Nr. 5 von [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) um).

### Umsetzung je Nummer (Implementer)

Neue Fälle, weil kein bestehender die neue Festlegung prüfte (Lauf-Ergänzung nach den Entscheidungen; Review F-2 des
Spec-Reviews für Nr. 13):

- Nr. 6: `ProcessKernelTest` „eine nicht lesbare Zeile legt keine Instanz an und erreicht den Schreiber“ — `start` ohne
  Messaging-Adapter wirft `UnreadableEvent` in der Transaktion des Schreibers, ohne Instanz.
- Nr. 10: `ProcessWorkerTest` „ein Fehler der Prozessarbeit hält das Entfernen nicht auf“; die beiden bestehenden Fälle
  prüfen zusätzlich, dass der Worker nicht endet und das Entfernen nach dem Abstand erneut ruft. Alle drei zählen das
  Entfernen in den ersten zwanzig Durchläufen ohne Wartezeit gegen die Obergrenze der halben Zahl (Review F-1): Ein
  Worker, der es nach einem Fehler in jedem Durchlauf ruft, wird rot, ohne Wanduhr im Test.
- Nr. 13: `RulePackageCatalogTest` „ein aktiver Altstand mit Anlage im Rueckkehrbereich bleibt ladbar, seine neue
  Version nicht aktivierbar“ — über den Katalog: Laden (`standContent`) und Lesen des aktiven Stands bei der
  Aktivierung eines anderen Pakets ohne Prüfung der Rückkehrziele, Aktivierung einer neuen Version mit Prüfung. Den
  Altstand schreibt der Fall in die Datensätze, weil `submit` ihn abweist.
- Nr. 1 bis 3: Tag `SPEC-253 Nr. 4 f) (2)` an `TypeRegistryInvalidTest` „eine Klasse ohne Annotation oder mit
  ungültiger typeId nennt den Klassennamen“ und `f) (3)` an „die Meldung nennt einen Grund und keinen Wert der
  Deklaration“ — beide Fälle prüfen diese Sätze schon.
- Nr. 9: Der Fall prüft die Wirkung; die Abfrage nach `ACTIVE` prüft nach der Entscheidung keiner mehr.
- Nr. 11: Das KDoc des dritten Falls nennt allein die Festlegung und verweist für die Grenze der Wechsel auf den neuen
  Fall `ProcessKernelTest` „nach transactionAttempts Wechseln der Sperre endet der Schritt als Konflikt mit gezaehltem
  Versuch“ (Tags `SPEC-401 Nr. 3 c)`, `SPEC-462 Nr. 7`): Die Sperrwahl verlangt abwechselnd erhöhend und geteilt; nach
  `TRANSACTION_MAX_ATTEMPTS` Wechseln endet der Schritt mit `RETRY`, ohne Handleraufruf und Rechtestand, mit einem
  gezählten Versuch.

**Mutationen** (je eine Wegwerfkopie des committeten Stands des Zweigs; rot heißt, der genannte Fall scheitert):

| Nr. | Mutation | Rot |
|---|---|---|
| 8 | `PackageApprovals` mit `require` statt `InitializationFailed` | `FreigabenachweisTest` „eine INSTALLATION_ID ausserhalb der Form nimmt die Komposition nicht an“ — im Implementer-Lauf und als M-8 der Verifikation |
| 10 | ein gescheitertes Entfernen meldet weitere Arbeit, `nextCleanup` rückt nicht vor | beide Fälle „Bereinigungsfehler hält … nicht auf“ |
| 10 | das Entfernen läuft in jedem Durchlauf, ohne Abstand | alle drei Fälle von `ProcessWorkerTest` mit Fehler |
| 11 | Grenze `>=` statt `>` | „nach transactionAttempts Wechseln der Sperre endet der Schritt als Konflikt mit gezaehltem Versuch“ |
| 11 | Grenze verdoppelt | derselbe Fall |
| 11 | nach der Grenze ruhend statt `CONFLICT` | derselbe Fall |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ProcessKernelTest` „der Lauf ueber alle Mandanten fragt allein die aktiven“ | `ProcessKernelTest` „der Lauf ueber alle Mandanten fuehrt allein die Instanz des aktiven aus“ | Ziel hält alles |

Die Wirkung des alten Falls hält das Ziel; die Abfrage nach `ACTIVE` prüft nach Entscheidung Nr. 9 keiner mehr. Ein
Verweis auf diese Entscheidung als Rest hat keine Form: Der Rest nennt eine Testmethode oder einen anderen Plan, der
eigene ist kein Träger (`traeger-selbst`, [Sensor](../../../../harness/sensors/umzugsbilanz.md#die-tabelle-im-plan)),
und *Gegenstand entfällt* verlangt eine ADR. Deshalb bleibt „Ziel hält alles“ (Review F-3).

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

- Die Entscheidung ändert das Ist des Hauptcodes von `blf-catalog` (Nr. 8, `PackageApprovals`); damit ändern sich
  die Stempel der Einheit `test-blf-catalog` und jeder Einheit, die das Modul im Klassenpfad nennt.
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

**Belege.** Spec-Review: [Report](../../../reviews/2026-12-18-slice-444-spec.md) in `6b34358a4` an `fb9a94ffd` (drei
MEDIUM, ein INFO). Code-Review: [Report](../../../reviews/2026-12-18-slice-444-code.md) in `6318df5fa` an `29ee51f39`
(zwei MEDIUM, vier INFO). Verifikation: [Bericht](../../../reviews/2026-12-18-slice-444-verifikation.md) in
`3ad57d854` an `29ee51f39`, blockierend allein wegen F-1; M-4, M-5 und M-8 selbst gefahren und rot. Nachschau:
[Report](../../../reviews/2026-12-18-slice-444-nachschau.md) in `dd5b9f28c` an `5172f4e8d`, nicht blockierend, vier
INFO; sie prüft den Spec-Commit nach dem Review `928f588fe` (`SPEC-401` Nr. 3 c)) und schließt Code F-1, F-2 und
Verifikation F-1, F-2; die eigene Mutation (Ende ohne gezählten Versuch) ist rot. Den Spec-Commit `3c195bfd6` nach dem
Spec-Review hat das Code-Review gelesen. Validator: entfällt, der Slice ändert Festlegungen und Fälle, keinen
Nutzwert, den ein realer Bedarf prüfen könnte.

**Gates und Stempel.** `main` ist in `2c13693b6`, nach der Closure von slice-544 in `f90ea2ba9` und nach der von
slice-364 in `2c127c238` zusammengeführt; die beiden letzten Merges hatten allein in der Matrix einen Konflikt,
`spec/specification.md` und `ProcessKernelFixture` liefen ohne Konflikt zusammen (slice-544 und slice-364 ändern die
Spezifikation nicht; `SPEC-401` Nr. 3 c) steht in der Fassung dieses Slice, der Fall „Wechsel der Sperrmodi endet an
der Grenze der Versuche“ von slice-544 prüft dieselbe Grenze für den Auslöser „Ergebnis des Schritts“). `make gates`
ist auf `f90ea2ba9` und auf dem Stand nach `2c127c238` grün (Exit 0); die Stempel jedes Laufs und die Matrix aus
`make spec-abdeckung` (Exit 0, 0 Befunde) sind in den Commits danach committet. `make stempel-check` darin meldet
„Selbstprobe und Stempel gueltig“ und nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); `make integration-test` war nicht nötig.

**E2E.** Kein Lauf. Der Diff gegen `main` nach dem letzten Merge berührt nichts unter `referenzanwendung/`, nichts
vom Rahmen nach `SPEC-513` Anm. 6 Satz 3 und kein Skript eines E2E-Targets; nach `SPEC-542` Anm. 10 Nr. 7 löst er
kein E2E aus ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b),
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)). Code-Review und Verifikation
kamen zum selben Ergebnis.

**Ausgang je Befund:**

- Spec-Review F-1 (Log-Halbsatz in `SPEC-041` g) (4) ohne Träger): geschlossen in `3c195bfd6`, der Halbsatz entfällt.
  Die Zusage selbst steht in `SPEC-123` e); Träger
  [slice-063](../open/slice-063-log-der-ablehnungen.md), dessen §1 seit `3cdafa91f` die ganze Menge der Ablehnungen
  von `DefaultAuthorizationStep` ohne Ereignis und ohne Log nennt (Systemaussteller, `TENANT_CONTEXT_MISSING`,
  `TENANT_UNKNOWN`, `TENANT_SUSPENDED`, reservierte Aktion, `DENY`, `POLICY_UNAVAILABLE` ohne Lesesicht und bei `HIDE`,
  Code einer gescheiterten Entscheidung ohne Stand) und §3 die Zeile für `blf-security`.
- Spec-Review F-2 (Nr. 13 nur auf Einheitsebene): geschlossen, Fall über den Katalog („Umsetzung je Nummer“ Nr. 13).
- Spec-Review F-3 (zwei Lesarten von „voll qualifiziert“): geschlossen in `3c195bfd6` (`Class.getName`).
- Spec-Review F-4 und Code-Review F-2 und Verifikation F-1 (Rückwechsel und Grenze der Sperrwechsel als Ist im KDoc):
  geschlossen in `928f588fe` und `9b14a748f` (Satz in `SPEC-401` Nr. 3 c), neuer Fall, Mutationen der Grenze rot).
- Code-Review F-1 (Abstand des Entfernens ungeprüft): geschlossen in `9b14a748f`, Obergrenze in zwanzig Durchläufen,
  beide Mutationen rot (Nachschau).
- Code-Review F-3 (Rest ohne Form): beantwortet in §3 „Fall → Ziel“.
- Code-Review F-4 (Log-Zusage ohne Code): Träger slice-063 wie bei Spec-Review F-1.
- Code-Review F-5 („kein Ereignis“ bei `DENY` nur am Testdouble): Träger slice-063, §1 seit `4373dacb2`: Der Fall zu
  `DENY` prüft zugleich, dass keine `AuditedAuthorizationRejection` entsteht.
- Code-Review F-6 (`InitializationFailed` beim Aufbau): ohne Handlung, das Muster besteht in `Basiskomposition` und
  `BrokerIntakeBinding`.
- Verifikation F-2 (Mutation Nr. 8 ohne Beleg): geschlossen mit M-8 der Verifikation, die Tabelle „Mutationen“ nennt
  beide Läufe.
- Verifikation F-3 (`AuditChainVerification` fehlt in der Menge Nr. 8): ohne Handlung, ein Betreiberwerkzeug mit
  eigenem Ausgang, keine Initialisierung der Komposition; die Menge in §3 gilt der Komposition.
- Nachschau F-1 (`CONFLICT` neben `PERSISTENCE_UNAVAILABLE` aus `SPEC-441` Nr. 2 e)) und F-2 (Zeile von `SPEC-445`
  ohne die Grenze der Wechsel): Spec-Schärfung, Träger
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  Nr. 21 (`3cdafa91f`), mit beiden Lesarten; der Slice entscheidet schon `SPEC-441` und liegt in derselben Welle.
- Nachschau F-3 (Auslöser „gefundene Aufzeichnung“ der Grenze ohne Fall): geschlossen ohne neuen Fall. Den Auslöser
  „Ergebnis des Schritts“ prüft seit dem Merge `f90ea2ba9` der Fall von slice-544 oben; beide Auslöser laufen durch
  dieselbe Stelle in `applyWithRights`, eine Mutation trennt sie nicht.
- Nachschau F-4 (KDoc „nach dem Abstand“): geschlossen in `2696b9783`, die KDocs nennen die geprüfte Obergrenze.
- Nebenbefund aus §1 (`RelationChanged.v2` ohne auslösendes Objekt in `EventTrigger`, `SPEC-465` Nr. 4 nennt
  `sourceId`): Träger
  [slice-061](../in-progress/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md), Ziel seit
  `3cdafa91f` mit diesem Satz.

**Risiken aus §6:**

- Risiko 1 (Stempel von `blf-catalog` ändern sich): eingetreten, erledigt im Slice; die geänderten Stempel sind mit
  den Läufen committet (`AGENTS.md` §3.8), kein Folge-Slice nötig.
- Risiko 2 (Tag am Fall schmaler als der Klassen-Tag): entfallen; die Tags stehen je Fall, `make spec-abdeckung`
  endet ohne Befund.
- Risiko 3 (Wand von `ProcessKernelTest`): entfallen; der neue Fall passt unter `MAX_LINES_PER_CLASS`,
  `make solid-check` ist in `make gates` grün, kein Umzug.

- **Was hat funktioniert:** Die Entscheidung je Nummer vor dem Code, mit Lesarten und geschlossenen Mengen: Zwölf der
  dreizehn Nummern gingen ohne Rücklauf durch Review und Verifikation, und das Spec-Review fand vor dem Code die
  einzige Zusage ohne Träger (Log in `SPEC-041` g) (4)).
- **Was ging anders als geplant:** Nr. 11 brauchte zwei Runden. Der Plan sagte für denselben Fall „KDoc ohne Ist“ und
  ließ in „Umsetzung je Nummer“ das Ist stehen; erst die Verifikation blockierte. Die Spezifikation ist das Zielbild:
  Die Grenze der Wechsel kam als Satz in `SPEC-401` Nr. 3 c) dazu, der Code entsprach ihm schon, und ein Fall prüft
  sie. Der Satz verwendet `TRANSACTION_MAX_ATTEMPTS` ein zweites Mal, ohne dass die Zeile der Konstante oder das Ende
  in `SPEC-441` Nr. 2 e) folgte (Nachschau F-1, F-2).
- **Steering-Loop-Eintrag:**
  - *Benannte Spec-Lücke mit Träger:* Das Ende einer Ausführung über der Grenze der Sperrwechsel heißt in `SPEC-401`
    Nr. 3 c) `CONFLICT`, das Ende erschöpfter Wiederholungen in `SPEC-441` Nr. 2 e) `PERSISTENCE_UNAVAILABLE`, und die
    Zeile von `SPEC-445` nennt die zweite Verwendung der Konstante nicht. Träger: slice-448 Nr. 21.
  - *Register erreicht 3×:* `BEO-ALL/praezisierung-laesst-lesart-offen` steht mit diesem Slice bei drei
    Evidence-Dateien (slice-363, slice-380, slice-444); die Closure von [wave-004-kern](../wave-004-kern.md) liest den
    Eintrag in ihren Steering-Loop-Einträgen.
- **Beobachtungs-Register (`../observations/`):** `evidence/slice-444.md` angelegt in
  `BEO-ALL/praezisierung-laesst-lesart-offen` (Spec-Review F-3; jetzt 3×),
  `BEO-ALL/praezisierung-quantifiziert-weiter-als-ihr-traeger` (Spec-Review F-1, Code-Review F-4),
  `BEO-ALL/tragende-stelle-ohne-fall` (Spec-Review F-2, Code-Review F-5, Nachschau F-3),
  `BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` (Code-Review F-2, Verifikation F-1),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (Code-Review F-1, Nachschau F-4),
  `BEO-ALL/abschliessende-liste-unvollstaendig` (Verifikation F-3) und
  `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (Verifikation F-2). Keine neue Klasse. Ohne Eintrag: Code-Review F-3
  und F-6 (ohne Handlung) und Nachschau F-1 und F-2 (Spec-Schärfung mit Träger slice-448, oben).
- **Folge-Slices:** keiner neu. Getragen von bestehenden Slices, je mit dem Satz im Plan: slice-063 (§1, §3),
  slice-061 (Ziel), slice-448 (Nr. 21).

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
