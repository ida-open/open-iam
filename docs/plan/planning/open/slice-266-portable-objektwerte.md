# Slice slice-266: Portable Objektwerte nach registriertem Datentyp

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md).

**Berührte Spec-Stellen:** `SPEC-001` · `SPEC-253 Nr. 5` · `SPEC-254` · `SPEC-255 Nr. 1` ·
`SPEC-364 Nr. 3` · `SPEC-440 Nr. 1 und 2` · `SPEC-441 Nr. 4` · `SPEC-443 Nr. 3` · `SPEC-456` · `SPEC-532`.

**Verantwortlich:** —

**Autor:** Codex (Architect und Planungsentwurf). **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Objekt trägt an den öffentlichen Objektgrenzen den vollständigen portablen Wert seines
registrierten Attributtyps und der vorhandene Objekt-Portpfad belegt den Wert und seine Validierung.

Die Registry-Abbildung für PostgreSQL, Live-/Historienwerte, native Suche, Formen und Löschgrenzen trägt
[slice-257](slice-257-objekt-und-relationsspeicher-am-abgeleiteten-schema.md). Slice 181 trägt die
allgemeinen Objekt- und Relationspfade. Dieser Schnitt verändert deren Reihenfolge und Abdeckung nicht.
Die Typprüfung und Auswertung der erweiterten Regelsprache folgen in Wave 004. Der skalare Zielvertrag
und seine mehrwertige Differenzform folgen weiterhin SPEC-364 und SPEC-450.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die öffentliche Objektwertform umfasst DECIMAL, DATE, DATETIME, ENUM und beide LIST-Elementtypen nach
      SPEC-001 und SPEC-254. Vorhandene Skalare und Schutzformen bleiben verwendbar. Die Signaturen der
      skalaren Zielwerte und der Recordspeicherwerte behalten ihre Bedeutung.
- [ ] Der vorhandene Objekt-Portpfad prüft den vollständigen Snapshot. Vertragstests belegen Anlegen,
      Ändern und Lesen mit beiden Listenarten sowie den weiteren Wertarten, leere Liste und Entfernen als
      getrennte Zustände, fehlerhaften Enum-Namen und falschen Elementtyp. Alte und neue Befehle behalten
      jeweils ihren kanonischen Digest bei Wiederholung.
- [ ] Der Signaturstand und seine Prüfung erfassen die betroffenen Ports. Der Vergleich dokumentiert
      Kotlin-/Java-Nutzbarkeit, den auslösbaren Versionsentscheid und gegebenenfalls Bump und Migrationsnotiz.

- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update für den öffentlichen Objektwertvertrag.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. Ein neuer Beleg liegt in `evidence/` des
      zugehörigen Eintrags. §7 nennt den Beleg oder hält fest, dass keine Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen aus Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` und `blf-api` | update | portable Objektwertform gemäß Snapshot und explizite Beziehung zur skalaren Zielform |
| vorhandener Objekt-Portpfad und kanonische Wert-/Digest-Kodierung | update | typisierte Eingaben, Validierung und Rückgabe ohne neue Anwendungsfälle |
| öffentliche Port-Signaturen, Testkit und Anwenderdokumentation | update | Test auf erlaubte Werte, Fehler, Rücklesbarkeit und unveränderte Bestandsverträge |

`ObjectValue` hält die bisherigen Objektwerte von `TypedValue` sowie die zusätzlichen Objektvarianten.
Der ENUM-Wert bleibt der im Snapshot deklarierte Konstantenname. UUID behält die kanonische Textform des
bestehenden Objektvertrags. Eine Liste von Texten bzw. Ganzzahlen trägt den deklarierten Elementtyp.
`properties` wird gegen `propertyDefinitions` geprüft. Die Aufnahme der neuen Wertformen verwendet
die bereits festgelegten Typregeln und zieht nur die dadurch betroffenen Verbraucher nach.

Die Portprobe verwendet einen registrierten Typ mit den zusätzlichen Feldern. Sie beobachtet bei
gültigen Daten die Werte im Ergebnis, beim Löschen eines Werts dessen Abwesenheit und bei einer
ungültigen Eingabe Fehler und unveränderten Stand. Beim Digest vergleicht ein Bestandsorakel die
bereits geltende Bytefolge. Ein weiteres Orakel unterscheidet leere Liste, Text und fehlenden Wert
und prüft einen wiederholten Command mit denselben neuen Werten. Die typfremde Listenbelegung und
ein nicht deklarierter Enum-Wert dürfen keine Mutation erzeugen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 059 liefert seine physische RecordStore-Wertgrundlage auf
`main`. Die technische Objektwert-Präzisierung ist geprüft und der Vergleichsstand der öffentlichen
Signaturen benannt.

- `in-progress` → `next`: Ein für den Nachweis nötiger Verbraucher verlangt eine eigenständige
  Erweiterung der Regelsprache oder der Objektanwendungsfälle.
- `in-progress` → `open`: Eine festgestellte Inkompatibilität mit einem veröffentlichten Port
  braucht den Versionsentscheid nach SPEC-079.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Objektwert- und Kompatibilitätsorakel, der unabhängige Review und der Nachweis auf `main` liegen
vor. Slice 257 nennt diesen Stand als Voraussetzung für die produktive Adapterbindung.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein gemeinsamer Typ zieht Listen in den skalaren Zielvertrag oder RecordStore-Werte in die
  Objektpopulation. Signaturvergleich und Fall mit falscher Wertfamilie halten die Grenze.
  **Ausgang:** bei Closure.
- Eine neue Kodierung ändert einen vorhandenen Command-Digest. Der Fall mit einem bestehenden
  Befehlsinhalt beobachtet die bisherige Bytefolge. **Ausgang:** bei Closure.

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

Offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Default-Sub-Area `*` des Repos trägt den Vertrag.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` betrifft die
unabhängigen Wert- und Digest-Orakel.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
