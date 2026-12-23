# Slice slice-457: Regelaktivierung und Rückschreibvorrang im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-053`) · `SPEC-004` j) · `SPEC-041` · `SPEC-441` Nr. 6 und 7 · `SPEC-087`.

**Verantwortlich:** —

**Autor:** Codex (Architect, mit Planungsauftrag). **Datum:** 2026-12-14.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Beide Kompositionen belegen die Aktivierung und Auftragsanlage je Typ und Paketstand,
die atomare Abweisung und die Wiederaufnahme nach Prozessabbruch sowie den Vorrang bei der Rückschreibung.

Ausgang in §3 von
[slice-455](../done/wave-011-testabdeckung/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md)
und in §7 von
[slice-429](../done/wave-011-testabdeckung/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Worker-Vertrag und seine Unit-Gegenproben liegen in
  [slice-346](../done/wave-011-testabdeckung/slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md).
  Abweichungen zu Restarbeit
  und Leerlauf trägt [slice-454](../done/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md).
- Die Prüfung des Schema-Upgrades für historische Aufträge bleibt im vorhandenen Upgrade-Fall. `E2E-053` misst den
  fachlichen Ablauf nach Aktivierung.

Kompositionen nutzen die gemeinsamen Fixtures der freigegebenen Referenzanwendung. Die bereits beobachteten
Embedded-Teilbelege bleiben einzeln kenntlich. Daten und Orakel stehen in einem Fixture für beide Laufwege nach
`SPEC-084`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

Für beide Läufe gilt: Jeder erfolgreich aktivierte Stand ist mit dem Commit wirksam, bevor der Worker für
diesen Stand Aufgaben anlegt. Nach jedem Schritt prüft der Lauf den aktiven Stand und die gespeicherten
Datensätze der Aktivierungsaufträge und der Aufgaben nach Paket, Stand und Typ, auch nach deren Abschluss.

- [ ] Lauf 1: T1 größer, T2 kleiner als die konfigurierte Gruppe, T3 ohne Regel. Stand 1 schreibt genau die zwei
      offenen Typaufträge im Aktivierungs-Commit. Erst der Worker legt Aufgaben an. Nach der ersten festgeschriebenen
      Gruppe von T1 hält er an. Stand 2 ergänzt genau einen offenen T1-Auftrag. Nach Freigabe schließen beide
      T1-Aufträge getrennt mit exakter Objektmenge und Ursachenversion ab. `openActivations` führt beide T1-Aufträge
      jeweils bis zu ihrem eigenen Abschluss, T2 nur solange offen und T3 zu keinem Zeitpunkt. T2 schließt
      unabhängig ab, T3 bleibt ohne Aufgabe. Erst danach wird Stand 3 mit allein geänderter Prozessdefinition
      ohne Auftrag wirksam.
- [ ] Lauf 2: Allein Stand 1 dreimal aktivieren. Beide Fehlversuche, vor dem Commit und beim Audit, behalten
      den bisherigen aktiven Stand. Jeder erzeugt weder Aktivierungsauftrag noch Aufgabe noch ein
      `RULE_PACKAGE_CHANGE` für die Aktivierung. Die gespeicherten Auftrags- und Aufgabendatensätze bleiben
      unverändert. Der erfolgreiche Commit erzeugt genau
      die offenen Aufträge für T1 und T2 aus Stand 1, ohne bereits erzeugte Aufgaben. Den Prozess nach der ersten
      festgeschriebenen T1-Gruppe abbrechen und neu starten. Je Objekt von T1 und T2 entsteht genau eine Aufgabe
      mit `causeId` gleich `packageId` und `causeVersion` gleich `sequence` von Stand 1. Jeder Typauftrag schließt
      mit seiner eigenen letzten Aufgabe. Eine kontrollierte Ausführung belegt den Abschluss von T2 bei offenem
      T1. Die reguläre Bearbeitungsreihenfolge bleibt offen. T3 hat weder Auftrag noch Aufgabe. Prüfe nach jedem
      Schritt die Menge in `openActivations` nach Paket, Stand und Typ: T1 und T2 stehen jeweils bis zum eigenen
      Abschluss darin, T3 nie. Am Ende des Wiederanlaufs sind alle Aufgaben einmal vorhanden und alle
      Aufträge abgeschlossen.
- [ ] Rückschreiben nach `SPEC-004` j): älterer Auftrag schreibt bei ausstehendem neuerem. Bei zuerst wirksamem
      neuerem Ergebnis bleibt dieses erhalten, auch bei Bestätigung des vorhandenen Werts. Beobachte den
      atomaren Konkurrenzfall mit pausiertem altem Vergleich. Entfällt die Regel für die einzige Berechnung
      des Altauftrags, bleiben Wert und Objektversion unverändert. Fehlt der gepinnte Stand, meldet der Worker
      `RULE_SNAPSHOT_UNAVAILABLE`. Unter diesem Fehler bleibt das Objekt ohne Rückschreiben unverändert.
      Bei vollständig ausgelassenen Ergebnissen bleiben Objekt und Objektversion unverändert. Es entsteht kein
      Objektänderungsereignis. Der Auftrag endet in `COMPLETED` und verschwindet aus den offenen Einträgen.

- [ ] Jeder neue oder geänderte Fall ist fachlich getaggt. Die Katalogkennung wird erst am vollständigen
      Szenarionachweis vergeben. `make spec-abdeckung` endet ohne Formbefund und die erzeugte Matrix liegt vor.
- [ ] Dieselben Fixtures laufen mit denselben fachlichen Ergebnissen in `embedded` und `distributed`. Der
      E2E-Bericht weist das jeweilige Szenario pro Komposition als `PASS` aus und führt Commit und Artefakt-Digest.
- [ ] Die Closure fährt die bestehenden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1 sequenziell auf dem gemeinsamen
      Stand, hält Exit und Commit fest und prüft gültige Integrations- und Generatorstempel.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt wird.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Fixture-Verzeichnis nach `SPEC-083` | neu oder ergänzen | Gemeinsames Fixture für T1, T2, T3, beide Abläufe und die Gegenproben. |
| `RuleActivationPostgresTest.kt`, `RuleActivationProcessTest.kt` und `RecalculationPriorityPostgresTest.kt` | Teilbelege anbinden | Aktiven Stand, Auftrags- und Aufgabendatensätze je Schritt prüfen. Kontrollierten Haltepunkt, Prozessabbruch und Rückschreibvorrang belegen. |
| `docs/developer/spec-abdeckung.md` | erzeugen | Katalogkennung erst nach dem vollständigen Nachweis. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen) ist eröffnet und
beide Kompositionen starten mit dem gemeinsamen Runner nach `SPEC-084`. Beide Kompositionen erlauben beobachtete
Aktivierung und den in `SPEC-087`
beschriebenen Haltepunkt und Prozessneustart. Die Fixture-Konfiguration setzt die Gruppengröße so, dass T1 mehrere
und T2 weniger als eine Gruppe haben. Außerdem liegt
[slice-621](slice-621-urheber-zwischen-aktivierung-und-neuberechnung-zaehlen.md) in `done/`: Er kann ändern, wann ein
Auftrag mit ausgelassenen Ergebnissen aus den offenen Einträgen entfällt (dritter Liefer-Punkt).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Prozess-Haltepunkt und Vorrangproben lassen sich fachlich nur in getrennten
  Laufpaketen beobachten. Der Planner hält ihre gemeinsame Vollständigkeit unter demselben Katalogorakel fest.
- `in-progress` → `open`: Ein Fault-Injection-Punkt oder der getrennt lesbare Auftragsstatus fehlt in einer
  Komposition. Der Aufbau wartet auf deren bindbaren Testzugang.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Bericht weist je Komposition die in §2 benannten Szenarien als `PASS` aus. Review, Verifikation und
`make gates` sind grün. §7 hält den Laufbeleg und den Lerneintrag fest.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Nachweis eines Prozessabbruchs braucht Prozessidentität und persistierten Cursor vor Abbruch und
  nach Neustart.
- Ein bestimmter globaler Ablauf kann die unabhängige Fertigstellung je Typ vortäuschen. Die Orakel vergleichen
  Menge und Abschluss je Auftrag anhand des persistierten Zustands.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Dieser Slice berührt die Sub-Area `*` (`ALL`)
mit E2E-Fixtures für Aktivierung, Auftragsverarbeitung und persistierte Ergebnisse.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-14 gesichtet.
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` führt den Auslöser in
[slice-429](../done/wave-011-testabdeckung/slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md). Die Orakel stehen in §2.

Alle berührten Sub-Areas GF.
