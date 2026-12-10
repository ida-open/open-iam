# Slice slice-291: Rechtewirksame Objektmutation und Sperrwahl anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** SPEC-341 · SPEC-386 · SPEC-388 · SPEC-404 · SPEC-440

**Verantwortlich:** Claude (Zweig `slice-291`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der produktive Objektpfad führt Änderungen an Eingaben des aktiven Berechtigungsmodells über die
abgestimmte Sperr- und Vorteilsprüfung.

**Abgrenzung**

- Den Writer für den bestehenden abgegrenzten Create-/Update-Pfad liefert Slice 287. Die lesende Policy samt
  PostgreSQL-Sicht liefert [Slice 294](../done/slice-294-signiertes-mandantenmodell-und-policy-lesesicht.md).
  Den Modellersatz im gemeinsamen Durchstich trägt Slice 073.
- [Slice 298](../done/slice-298-mandantengebundene-principal-und-ruhenssicht-anbinden.md)
  trägt die Principal- und Ruhenssicht.
  [Slice 301](../done/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md)
  bindet die Wächter und Mitschreiber am Identity-Objektpfad. Die Access-Pflichtquellen liefert
  [Slice 299](../done/slice-299-produktive-policy-leser-fuer-zugriffsdaten-binden.md).
  [Slice 300](../open/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md)
  bindet Zuweisung und Entzug im Prozess an.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] ObjectWriter.prepare bestimmt die Sperrart aus dem aktiven Modell und den Regelständen. Die Komposition
      prüft die vorbereitete Version unter der Sperre und beginnt bei Abweichung neu.
- [ ] Aufrufer und Writer binden die Mitschreibenden, den MutationGuard und den RightsChangeGuard in der
      vorgesehenen Reihenfolge. Eine abgewiesene Änderung hinterlässt keine Teilmutation.
- [ ] Erlaubte und abgewiesene rechtewirksame Änderungen einschließlich konkurrierender Aktivierung belegen
      Objekt, Aufträge, Outbox und Audit am produktiven Einstieg.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| ObjectWriter, Autorisierung, `RightsChangeGuard`, `MutationGuard` und Komposition | update | Dynamische Sperrwahl und Prüfungen am produktiven Mutationspfad |
| Produktiver Durchstich und Gegenfälle | neu / update | Die Lieferpunkte aus §2. |
| `ObjectWriteBack` (neu, aus `ObjectComponent`) und `RecalculationRunner` | neu / update | `solid-check` (`SPEC-180`, `SPEC-178`): Die Rückschreibung des Workers liegt in eigener Klasse; `complete` gibt Eingabeabgleich und Schreibzweig an eigene Funktionen ab. |
Der produktive Objektpfad verwendet den registrierten Typ `identity` und die Kundenrelation aus dem Rollenweg.
Er gleicht Modell-, Regel- und gegebenenfalls Abbildungsstand nach der Rechtezählersperre ab. Er öffnet den
RightsChangeGuard vor dem ersten Lesen von Objekten und Relationen und hält die Sperrfolge nach SPEC-386 Nr. 6.
Autorisierung und Versionsprüfung gehen den fachlichen Wächtern voraus. Die Vorschau und der Guard verwenden
wirkliche Akteure, berechnete Abhängigkeiten und das vollständige Delta des Mandanten. Der Rückschreibepfad
führt die offenen Urheber tatsächlich gelesener Kanten und Endobjekte nach SPEC-386 Nr. 8 b) und e) in die
Prüfung zusammen. Mitschreiben, Aufträge, Outbox und Audit schließen mit der Wirkung atomar ab. Der Gegenfall
beobachtet eine unzulässige Begünstigung und das Audit der Abweisung bei unverändertem Fachbestand.


**Prüfplan.** Vor dem Schreibversuch erfasst die Komposition den aktiven Modellstand, die Regelstände,
die wirksamen Abbildungen und die typisierten Eingaben der betroffenen Pfade. Nach dem Rechtezähler
gleicht sie die Stände ab. Ein Replikatwechsel der Modellversion prüft in PostgreSQL, dass der zweite
Versuch mit der zum neuen Modell gehörigen Sperre läuft. Die Berechnung verwendet ein getrenntes
Vorher- und Nachherbild derselben sichtbaren Objekt- und Relationsdaten.

- Ein zulässiger Schreibversuch belegt Objektzustand, eingebettete Relation, Auftrag, Outbox und Audit gemeinsam.
- Eine fachliche Abweisung belegt den unveränderten Mandantenbestand, den unveränderten Rechtezähler und das
  getrennt geschriebene Abweisungsaudit. Beide Fälle verwenden dieselbe reguläre Berechtigung und dieselbe
  registrierte Kundenrelation.
- Die lesende Vorschau verfolgt die tatsächlich verwendeten Kanten und Endobjekte. Der Fall mit einem offenen
  Urheber am Endobjekt unterscheidet sich vom Fall mit einem Urheber auf einer unbenutzten Kante.

**Benannt statt gebaut.** Die Slice-eigenen Belege betreffen den Objektbefehl und seine eingebetteten
Relationen. Der Modellersatz im gemeinsamen Durchstich, die Standwahl beim Prozessbefehl, Governance-Listen
und produktive Befehle zur Prozesszuweisung behalten ihre benannten Träger.

**Abgleich vor dem weiteren Code.** Stand des Zweigs nach dem Zusammenführen mit Slice 319: Die fünf Fälle in
`MutationRightsPostgresTest` (`make durchstich`) belegen den zulässigen und den abgewiesenen Änderungsbefehl, den
Modellwechsel zwischen Vorbereitung und Sperre, die Versuchsschranke und den offenen Urheber der gelesenen Kante.
`ObjectMutationRights`, `ModelRightsChangeGuard` und `MutationModelComparison` haben keinen Fall in `make gates`.
Je Liefer-Punkt fehlt:

| Liefer-Punkt | Fehlender Fall | Rot unter |
|---|---|---|
| 1 | Sperrwahl in `blf-engine`: eine Änderung außerhalb der rechterelevanten Attribute und Relationen ergibt `SHARED`; ein rechterelevantes Attribut, eine Relation eines Wegs, eine Eingabe eines Regelstands oder einer Abbildung und das Anlegen ergeben `ADVANCE` | konstanter Sperrmodus; Wegfall einer der Quellen in `prepare` |
| 1 | Abgleich in `blf-engine`: eine geänderte Version von Modell, Regelstand oder Abbildung nach der Sperre ergibt `CONFLICT` | Wegfall einer Komponente in `Versions` |
| 1, 3 | PostgreSQL: Aktivierung eines Regelpakets zwischen Vorbereitung und Sperre wiederholt den Befehl mit `ADVANCE` | Abgleich ohne Regelstände |
| 2 | `blf-engine`: Eine Abweisung der Versionsprüfung oder eines `MutationGuard` erreicht den `RightsChangeGuard` nicht; eine Abweisung des `RightsChangeGuard` hinterlässt weder Objekt noch Relation, Auftrag, Outbox oder Befehlseintrag | Prüfung der Rechte vor Versions- bzw. Wächterprüfung |
| 3 | PostgreSQL: Der Fall mit Modellwechsel belegt zusätzlich Aufträge, Outbox und Audit der Wirkung | — (Beleglücke, keine Mutation) |
| 3 | PostgreSQL: Anlegen mit eingebetteter Relation, das über eine Regel ohne Wertbedingung allein am neuen Objekt ein Recht gibt, gelingt mit Objekt, Relation, Auftrag, Outbox und Audit (SPEC-386 Nr. 4 e) Satz 1) | angelegtes Objekt zählt als Gegenstand eines Vorteils |
| 3 | PostgreSQL: Anlegen mit eingebetteten Relationen, das über einen Weg durch das neue Objekt ein Recht an einer bestehenden Identität gibt, wird ohne Objekt, Auftrag und Outbox abgewiesen und auditiert ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) „Negative (Anlegen zu eigenen Gunsten)“) | Anlegen ohne Rechteprüfung; jedes Ziel hinter dem neuen Objekt als angelegt |
| 2, 3 | `blf-engine` und PostgreSQL: Die erste Bestimmung eines berechneten Attributs aus der Anlage, deren Urheber allein die der Anlage sind, prüft das Rückschreiben mit dem Objekt als angelegt, auch im Auftrag einer eingebetteten Relation; ein fremder Urheber, eine spätere Version oder ein bestimmter Vorwert prüft es als bestehendes (SPEC-386 Nr. 4 e) Satz 2) | Rückschreiben mit Guard ohne die Ausnahme |
| 1 | Sperrwahl in `blf-engine`: Eine Relation auf dem Leseweg eines aktiven Regelstands ergibt `ADVANCE` | Wegfall der Lesewege in `prepare` |
| 2 | `blf-policy`: Ein ohne Vorherbild geplantes Objekt zählt nicht als `x`, eine so geplante Identität des Handelnden wird als `i` weiter geprüft (SPEC-386 Nr. 4 e) Satz 1) | Subjektregel nur für Objekte mit Vorherbild |
| 3 | PostgreSQL: Ein offener Urheber am gelesenen Endobjekt geht in die Prüfung des Rückschreibens ein, einer an einem nicht gelesenen Objekt nicht | Zusammenführung allein über Kanten |

Gegen die Kriterien im Bezug: [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
„Negative (eigene Vorteile)“ hält dieser Slice für die Relation eines Wegs am Objektbefehl. Gruppenmitgliedschaft,
Vorgesetztenverhältnis, Abteilungsattribut und der zweite Principal stehen ohne Fall in diesem Slice. Ebenso ohne Fall
bleiben „Boundary (Hintergrundverarbeitung)“ mit Prozess, „Boundary (Zusammenwirken)“ und „Boundary
(Aktivierung eines Regelpakets)“ mit zwei Unterzeichnenden. Die Closure nennt für jedes dieser Kriterien einen Träger
mit Kennung oder legt einen Slice in `open/` an.
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary“ (Versionskonflikt) und
„Negative (autoritativer Writer)“ halten die bestehenden Fälle der Objektports und `make architecture-check`; der Fall
zur Versionsprüfung aus Zeile 4 der Tabelle belegt den Konflikt am geänderten Pfad.
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation): Der Wächter öffnet je Mandant; einen
Fall über die Mandantengrenze baut dieser Slice nicht.

**Beobachtete Mutationsproben.** Gefahren in einem eigenen Arbeitsbaum des committeten Stands mit
`ObjectMutationRightsTest` und `ObjectMutationRightsOrderTest`; der unveränderte Stand ist grün.

| Mutation | Ergebnis |
|---|---|
| `prepare` wählt immer `SHARED` | rot: Sperrwahl und alle vier Reihenfolgefälle |
| `verify` vergleicht die Versionen nicht | rot: Abgleich der Versionen |
| Rechteprüfung vor `MutationGuard` | rot: drei der vier Reihenfolgefälle |
| `validateVersion` am Anfang von `applyWrite` entfällt | grün: `writer.validate` prüft die Version vor `MutationGuard` und Rechteprüfung, die Reihenfolge nach SPEC-440 Nr. 5 bleibt |
| `prepare` übergeht die Lesewege der Regelstände | rot: Sperrwahl über den Leseweg |
| `RecalculationRightCheck` übergibt immer das Vorherbild | rot: Erstbestimmung aus der Anlage (`RecalculationRightCheckTest`) |
| Die Erstbestimmung vergleicht die Urheber nicht | rot: fremder Urheber (`RecalculationRightCheckTest`) |
| Die Erstbestimmung vergleicht allein die Handelnden | rot: fremde Herkunftsart (`RecalculationRightCheckTest`) |
| `MutationModelComparison` prüft die Subjektregel ohne angelegte Objekte | rot: `MutationModelComparisonTest` (vor der Korrektur beobachtet) |

Die Proben der PostgreSQL-Zeilen der oberen Tabelle sind nicht gefahren; ihre Fälle laufen in `make durchstich`.
Der Fall zum Rückschreiben der Erstbestimmung war dort vor der Korrektur in `RecalculationRightCheck` rot
(`UndeterminedValue` mit Vermerk), der Gruppenfall schon vorher grün.
`MutationRightsModel` nennt das Ziel der Relationsregel und erlaubt das Lesen der Zielidentität, weil der Regelleser
und die Relationsprüfung beides verlangen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slices 287, 294, 298, 299 und 301 liegen in `done/`. Ein aktives Modell liest im
Mandantenstand einen tatsächlich zugeordneten Principal und die drei Access-Pflichtquellen. Die W4-Komposition
bindet kein Governance-Modul. Die produktive `identity`-Mutation bindet Schutz, Ruhenssicht und Mitschreiber
nach SPEC-341 und SPEC-366. Der Aufbau kann die für die Prüfung gewählte Rolle und Kundenrelation lesbar anlegen.
Der portable Blockspeicher aus [Slice 319](../done/slice-319-portable-neuberechnungsbasis-speichern.md)
liefert den bestimmten Ausgangswert für die Rechteprüfung der Rückschreibung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Der Produktionspfad benötigt einen eigenen vorgelagerten Slice.
  Der skalare Blockvertrag trägt derzeit keinen portablen Ausgangswert. Der Implementierungsstand bleibt auf
  dem Zweig `slice-291`. [Slice 319](../done/slice-319-portable-neuberechnungsbasis-speichern.md) liefert
  die fehlende Persistenzbindung.
- `in-progress` → `open` (blockiert): Eine genannte Vorbedingung ist nicht erfüllt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle Lieferpunkte sind belegt, `make gates` ist grün und die Closure-Notiz verankert den Review.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Beim Wechsel des aktiven Modells darf eine Mutation die zuvor bestimmte Sperrklasse nicht mit dem neuen Modell
  weiterverwenden.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen.** Regelprüfung und produktive Verarbeitung sind durch eigene Verträge
und Prüfpfade getrennt. Der Slice arbeitet auf einem Bestand aus Reader, Ports und Repository-Gates.

**Vorgelagert — offene Beobachtungen sichten.** Die Welle führt die Sichtung unter §4. Für diesen Slice sind
die vorhandenen Erwartungen aus den produktiven Durchstichen und die Abdeckung der Gegenfälle relevant.

### Sub-Area: Regelverarbeitung im Framework

- **Modus:** GF.
- **Konventionen-Dichte:** Der Kern verwendet vorhandene Typregistratur, Ports und Testaufbauten.
- **Phase-Reife:** Der neue Pfad wird am bestehenden Persistenz- und Durchstichaufbau gebunden.
- **Evidenz-/Diskrepanz-Risiko:** Die E2E-Fälle unterscheiden angebundene und bloß vorhandene Funktionen.
- **Reconciliation-Aufwand:** Der Slice erfasst Abweichungen zwischen seinem Produktionspfad und den Lieferpunkten.
