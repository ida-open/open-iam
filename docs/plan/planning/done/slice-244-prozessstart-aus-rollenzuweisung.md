# Slice slice-244: Prozessstart aus Rollenzuweisung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0021](../../adr/0021-workflow-engine.md) Nr. 5 a).

**Berührte Spec-Stellen:** `SPEC-005` Nr. 1–3 und 5 · `SPEC-440` Nr. 6 g) · `SPEC-457` Nr. 3
· `SPEC-462` Nr. 2 · `SPEC-465` Nr. 4
(`RoleAssignmentChanged.v1`).

**Verantwortlich:** Codex (Zweig `slice-244`).

**Autor:** Codex (Planner). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Im lokalen Pfad startet `RoleAssignmentChanged.v1` aus der Outbox eine Prozessinstanz aus einer passenden
wirksamen Prozessdefinition am auslösenden Objekt `identity`.

**Übernimmt:** [slice-071](../done/wave-002-ports/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) §2 und §6.
Der Nachweis gilt für die Instanzanlage mit passender wirksamer Definition.
[CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) führt sie als R-31b.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Den Start über `MessageIntakePort` trägt
  [slice-277](../in-progress/slice-277-produktiven-nachrichteneingang-anbinden.md). Die Brokerprodukte folgen in der
  Adapterwelle. R-31b betrifft den Aufruf des `ProcessStarter` durch `EventWriter` in der Transaktion ohne
  Messaging-Adapter.
- Die übrigen Ereignistypen und ihre Filter, die Felder `schemaVersion` und `validTo?` aus R-44 sowie allgemeine
  Fehlformen in `EventTrigger.of` folgen den Trägern in §6 von `slice-071`. Der Teilumfang von R-31b betrifft die
  Aufnahme des festen Typs `identity` in den Lade- und Startpfad.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Reader und der Checker lassen `RoleAssignmentChanged.v1` nach `SPEC-005` Nr. 5 und `SPEC-462` Nr. 2
      bei eingebundenem Erzeugermodul mit ausgelassenem `typeId` oder dem festen Typ `identity` zu. Ein fremder
      Typ, `relationTypeId`, `change` und der Typ ohne eingebundenes Erzeugermodul werden wie spezifiziert mit
      `PROCESS_DEFINITION_INVALID` abgewiesen. Die Fälle prüfen die Übergabe der Definition an den Ladepfad,
      einschließlich einer Definition, die am festen Objekttyp eine Regel auswertet.
- [x] Ein lokaler Fall lädt eine passende Definition aus einem wirksamen Regelpaket und führt die gespeicherte
      Outbox-Zeile über `EventWriter` und den echten `ProcessStarter` zur Instanz. Er prüft die Bindung an
      `(packageId, version, digest)` und `payload.identityId` bei davon verschiedener `aggregateId`. Eine
      erneuter Aufruf des `ProcessStarter` mit derselben Outbox-Zeile erzeugt für dieselbe Definition keine
      weitere Instanz. Ein Fall mit der Definition ausschließlich in einem unwirksamen Stand belegt die Auswahlgrenze.

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update zum lokalen Ereignisstart, falls die öffentliche Beschreibung berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. Wenn keine Beobachtung angefallen ist, steht das
      in §7. Die Anzahl folgt aus den Belegen im Register.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure getragen.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` · `ProcessDeclarations` und `AssignmentGate.DECLARATIONS` | update | Ereignisverfügbarkeit aus der expliziten produktiven Modulbindung (`SPEC-457`). |
| `blf-api`, `open-iam-access`, Basiskomposition und `blf-process` | update | Dieselbe Ereignismenge erreicht Katalog und Prozesskern aus der Bindung des Erzeugermoduls (`SPEC-457`). |
| `blf-model`, `blf-rules` und `blf-catalog` | update | Struktur des Auslösers, typgeprüfter Prozess mit gebundenem Kern und Aktivierungsgrenze ohne Prozesskern. |
| `RulePackageReaderTest`, `RuleCheckerTest`, `RulePackageCatalogTest` und `ProzessTest` | update | Reader, Checker, öffentliche Abweisung und lokaler Start gegen PostgreSQL. |
| `harness/README.md` und Sensor `durchstich` | update | Der PostgreSQL-Durchstich führt den Startfall und seine Gegenproben. |

Der Reader löst die ausgelassene `typeId` des Rollenereignisses auf `identity` auf. Die Prozessschritte
nutzen danach denselben Typ wie der Startfilter. Bei `ObjectChanged.v2` bleibt die bisherige Eingabegrenze
mit verlangter `typeId` erhalten. Der Checker bindet das Ereignis an die Deklaration des Erzeugermoduls.
Die Komposition übergibt den Stand der Deklarationen an Katalog, Regelauswertung und Prozesskern.

Die Paketfälle prüfen den festen Typ mit und ohne Angabe, den fremden Typ, die beiden unzulässigen Filter
und den fehlenden Erzeuger bei gebundenem Prozesskern. Ohne Prozesskern prüft der Katalog bei der Übergabe
nur die Struktur der Prozessdefinition und weist ihre Aktivierung ab. Die PostgreSQL-Fälle laden ein signiertes
Paket und lassen den echten
Zuweisungsbefehl das Ereignis erzeugen. Das Orakel liest Paketstand und Subjekt der Instanz aus der Datenbank.
Die Wiederholung verwendet die gespeicherte Zeile erneut. Der Gegenfall aktiviert vor dem Ereignis einen
Folgestand, der die Definition ausgelassen hat.

Die Wiederholung nach gespeichertem Schritt und die Dauerhaftigkeit des Messaging-Brokers aus
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) bleiben bei den Worker- und
Messaging-Pfaden. Dieser Slice hält die Eindeutigkeit der neu angelegten Instanz beim erneuten Startaufruf.
Der allgemeine Aktivierungsteilnehmer mit Prozessabbrüchen und gespeichertem Wirkbeginn bleibt beim Prozesskern
der Welle. Die aktuelle Struktur unterstützt `processAborts` nicht.

Sensoren: `make test`, `make gates`, `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`.
Gegenmutationen lösen nacheinander den festen Typ, die Ereignisbindung, den Payload-Objektbezug und den Replay-Schutz.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-004-kern` ist eröffnet und
[slice-071](../done/wave-002-ports/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) liegt in `done/`.
Der Planner stimmt Datei-Berührungen mit
[slice-061](../open/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) und
[slice-062](../open/slice-062-pruefungen-von-kern-und-regelpaket.md) ab.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Modulprüfung erfordert den Ausweis weiterer Ereignistypen
  über die Definition zu `RoleAssignmentChanged.v1` hinaus.
- `in-progress` → `open` (blockiert — Carveout?): Der verbindliche Weg zur Ermittlung der eingebundenen
  Erzeugermodule kann aus dem vorhandenen Initialisierungsstand nicht abgeleitet werden. Der Architect entscheidet den
  Vertrag vor der Implementierung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die zwei Liefer-Punkte sind auf dem Prüfstand in §2 mit ihren Fällen belegt und die Gates auf dem Hauptzweig grün.
Die unabhängige Verifikation bestätigt die Instanzanlage und die Grenzen der Definitionsauswahl.
Der Lerneintrag steht in §7 und das Review belegt die Auflösung von R-31b.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Fall mit direkt konstruierter Definition umgeht den Reader oder Checker und bestätigt nur den bereits
  vorhandenen Startmechanismus (`BEO-ALL/pruefumfang-kleiner-als-die-zusage`). **Ausgang:** eingetreten und behoben.
  Reader, Checker und Paketaktivierung sind im produktiven Fall gebunden. Der Reviewbefund zur Identität
  ist durch die Gegenprobe mit drei verschiedenen Kennungen aufgelöst.
- Die Prüfung des festen Objekttyps kann dieselbe Vorgabe für `ObjectChanged.v2` aufweichen.
  **Ausgang:** entfallen. Der Reader weist `ObjectChanged.v2` ohne `typeId` weiterhin ab.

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

- **Was hat funktioniert:** Reader und Checker führen `RoleAssignmentChanged.v1` für das eingebundene Access-Modul.
  Ein wirksames signiertes Paket startet die Instanz zur Payload-Identität am lokalen Outbox-Pfad. Wiederholung,
  unzulässige Filter, fehlender Erzeuger und eine nicht wirksame Definition sind belegt. Der Altstandsgraph bleibt
  nach Wechsel zu einer Komposition ohne Prozesskern für Kollisionsprüfungen verfügbar.
- **Prüfstand:** Produktstand `cdb253900` mit `make gates` und drei Durchstichen. PostgreSQL 204 Fälle,
  Keycloak 13 und der ganze Weg ein Fall. Vier gezielte Mutationen wurden erkannt. Der integrierte Hauptstand
  `85a98e78b` bestand `make gates`. Der Stempelnachweis ist `99f15774d`.
- **Was ging anders als geplant:** Die Nachschau trennte Strukturannahme, Erzeugerbindung und Aktivierung. Die
  Gegenprobe unterscheidet Routing-Kennung, Aggregatkennung und Identität im Payload.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-244-review.md),
  [Nachschau](../../../reviews/2026-12-09-slice-244-review-r2.md) und
  [Prüfung des Fixpunkts](../../../reviews/2026-12-09-slice-244-review-r3.md).
- **Verifikation:** [Fixpunkt, Durchstiche und Gegenproben](../../../reviews/2026-12-09-slice-244-verifikation.md).
- **Steering-Loop-Eintrag:** Quellen desselben Testwerts erhalten verschiedene Kennungen, wenn ihre Auswahl
  Teil der Zusage ist. Die Leserprobe macht die Verwechslung beobachtbar.
- **Beobachtungs-Register (`../observations/`):**
  [Beleg] per `BEO-ALL/pruefumfang-kleiner-als-die-zusage`.
- **Folge-Slices:**
  [slice-277](../in-progress/slice-277-produktiven-nachrichteneingang-anbinden.md) für den Nachrichteneingang.
  [slice-289](../open/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)
  für die Prozesswirkung der Paketaktivierung.
- **Risiken aus §6:** Die Ausgänge stehen bei den beiden Risiken.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).
Die Unterscheidung der Module begründet für den gemeinsamen Lade- und Startvertrag keine eigene Konvention und keinen
eigenen Reconciliation-Bestand.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/pruefumfang-kleiner-als-die-zusage` (5× beim Zuschnitt) in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

[Beleg]: ../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-244.md
