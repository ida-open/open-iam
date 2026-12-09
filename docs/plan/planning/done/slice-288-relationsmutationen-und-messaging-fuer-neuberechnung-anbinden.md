# Slice slice-288: Relationsmutationen und Messaging für die Neuberechnung anbinden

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
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[ADR-0006](../../adr/0006-transaktionale-outbox.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)

**Berührte Spec-Stellen:** SPEC-026 · SPEC-085 · SPEC-123 · SPEC-125 · SPEC-291 · SPEC-386 · SPEC-402

**Verantwortlich:** Codex (Zweig `slice-288`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der lokale Relationspfad und der Calculation-Consumer bestimmen die betroffenen Objekte über dieselbe
Rückwärtssuche.

**Abgrenzung**

- Den lokalen Attributpfad über vorhandene Kanten trägt Slice 282. Den fachlichen gemeinsamen Rollennachweis
  schließt die Welle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Relationsanlage und -löschung bestimmen die Betroffenen ab dem betroffenen Pfadschritt. Beim lokalen Löschen
      gilt der Stand vor der Änderung. Der Consumer liest die gelöschten Endpunkte aus dem Ereignis.
- [x] Pro Objekt, Regelstand und Ursache entsteht genau eine Aufgabe. Wiederholungen und mehrere Routen erhalten
      die Urheber und lösen keine zweite wirksame Verarbeitung aus.
- [x] E2E-002 belegt beide Betriebswege und bei allen verarbeiteten Änderungen das gleiche fachliche Ergebnis.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `RecalculationScheduler`, `ObjectComponent`, `ObjectWriteEffects` | update | Gemeinsame Suche, lokales Vorherbild und offene Eingaben |
| `CalculationBrokerRole`, `CalculationEvent`, Basiskomposition | neu / update | Geprüfte Nachricht, Quellsperre und Fachwirkung vor der Empfangsquittung |
| `RecalculationPreparation`, `RecalculationRunner`, Rückschreib-Audit | update | Ausgewerteter Stand und rechnende Regeln je tatsächlich geschriebenem Objekt |
| Produktiver Durchstich und Sensor | neu / update | Fachende, Mehrfachpfad, erneute Zustellung, Löschreihenfolge und Audit |

**Gelesen wurden** SPEC-004, SPEC-429, SPEC-441, SPEC-456 und SPEC-461. Der Calculation-Consumer sperrt seine
Quelle über den bestehenden Objektport und bindet offene Einträge über den bestehenden Auftragsspeicher.
Das Nachholen aus fehlender oder abgelaufener Outbox-Zeile trägt Slice 284. Die vollständige Rechte- und
Vorteilsvorschau trägt Slice 073. Der kontrollierte Transport im Durchstich reicht die ursprüngliche
Nachricht an den produktiven Eingang weiter. Ein Brokerprodukt und die Versandsteuerung haben eigene Träger.

| Grenze | Gegenfall im gebauten Weg |
|---|---|
| Mandant, falsche Kante, getrennte Ursachen bei gleicher Version | Zweiter Mandant, unbeteiligte Kante und zwei Endobjekte je Betriebsweg |
| Mehrere Löschungen, zeitversetzte Zustellung | Lokales Vorherbild, aktuelle Broker-Pfade, gleiche Endwerte |
| Anlage eines Blatts vor dem Verbinden | Getrennte Ursachen für Blatt und Kante bei später Broker-Zustellung |
| Wiederholung und Herkunft | Konkurrierende Zustellung, Wiederholung nach Abschluss, Urheber und Auftragsbezüge in PostgreSQL |
| Kandidat, der nichts neu schreibt | Der zweite Auftrag der gleichen Eingabegruppe endet ohne erneuten Rückschreib-Audit |

Die Schema-, Zyklus-, Kardinalitäts- und Anmeldegegenfälle der bestehenden Ports bleiben bei ihren Sensoren.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 282 liefert die gemeinsame Suche. Die Relationsmutationen aus Slice 181
und der Anschluss der Rolle Calculation aus Slice 277 sind fertig.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Der Produktionspfad benötigt einen eigenen vorgelagerten Slice.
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

- Zeitversetzte Kantenänderungen dürfen das zugesagte gemeinsame Endergebnis beider Betriebswege nicht verändern.
  **Ausgang:** entfallen.
- Beim Zusammenfassen bleiben die Urheber der gelesenen Kanten und Endobjekte verfügbar. Der Consumer bindet
  sie an die offenen Einträge nach `SPEC-386` Nr. 8 b) und e). **Ausgang:** entfallen.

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

- **Was hat funktioniert:** Der lokale Relationsweg und die Calculation-Rolle verwenden denselben Pfadleser.
  Der Rückschreib-Audit bindet die bestimmende Regel und den Decision Trace an die tatsächlich erzeugte Version.
- **Was ging anders als geplant:** Der Broker liest den bei der Verarbeitung verfügbaren Graphen. Der
  PostgreSQL-Fall verwendet dieselbe Mehrfachlöschung in beiden Modi und prüft je Lesestand die expliziten
  Ursachentupel. Ein Blatt-Anlageereignis erhält einen eigenen Auftrag, sobald die verarbeitende Sicht
  das Blatt über eine Kante erreicht.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-288-code.md) und
  [Nachschau](../../../reviews/2026-12-09-slice-288-code-r2.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-288-verifikation.md).
- **Prüfstand:** `6cd4b58c`. Der Sensorindex nennt die beiden neuen Fälle im integrierten Stand.
- **Steering-Loop-Eintrag:** Getrennte Auftragsursachen und Endwert am produktiven Einstieg prüfen.
  Eine
  Blatt-Anlage ohne eigene Berechnung und eine Mehrfachlöschung mit vertauschter Zustellung prüfen.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/urheberregeln-oeffnen-ketten/evidence/slice-288.md).
- **Folge-Slices:** [Slice 284](../done/slice-284-neuberechnung-aus-offenen-urhebern-nachholen.md),
  [Slice 291](../in-progress/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) und
  [Slice 073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
- **Risiken aus §6:** Das erste Risiko entfällt durch den gleichen Endwert nach beiden Broker-Reihenfolgen.
  Das zweite entfällt durch den Nachweis der getrennten Ursache, der gelesenen Urheber und der
  wiederholungsfesten Auftragswirkung am gespeicherten Zustand.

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
