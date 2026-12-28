# Slice slice-284: Neuberechnung aus offenen Urhebern nachholen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
· [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0006](../../adr/0006-transaktionale-outbox.md) ·
[ADR-0010](../../adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)

**Berührte Spec-Stellen:** SPEC-386 · SPEC-402 · SPEC-419 · SPEC-420 · SPEC-486

**Verantwortlich:** Codex (Zweig `slice-284`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `RECALCULATION_CATCHUP` verarbeitet offene Urheber bei fehlendem oder abgelaufenem Ereignis.

**Abgrenzung**

- [Slice 282](../done/slice-282-betroffene-objekte-rueckwaerts-bestimmen.md) liefert die Rückwärtssuche.
  [Slice 277](../done/slice-277-produktiven-nachrichteneingang-anbinden.md) bindet den Nachrichteneingang,
  [Slice 288](../done/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md) bindet den
  normalen Calculation-Consumer und die Steuerdaten aus Relationsänderungen.
- [Slice 073](../in-progress/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) trägt E2E-042 mit produktivem
  Berechtigungsmodell, verteiltem Nachrichteneingang und Prozesspfad. Hier wird der Nachhol-Worker am
  bestehenden PostgreSQL-Pfad geprüft.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Auswahl erfasst ungebundene Einträge mit fehlender oder abgelaufener Outbox-Zeile. Vorhandene
      ungesendete Zeilen und gesperrte Mandanten sind Gegenfälle.
- [x] Aufträge mit vereinigten Urhebern werden im selben Commit an die offenen Einträge gebunden. Wiederholung und
      verspätete Zustellung bleiben ohne doppelte Fachwirkung.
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
| `blf-engine`, Scheduler und Worker | update | Nachholen aus offenen Änderungen und periodischer Lauf |
| Referenzkomposition | update | Frist des Broker-Eingangs, Gruppenlimit, Bindung des Workports |
| Produktiver Durchstich und Gegenfälle | neu / update | Die Lieferpunkte aus §2. |


Eine Fälligkeitsgruppe enthält höchstens die konfigurierte Zahl offener Änderungen. Der BackgroundWork-Port sucht
seitenweise und prüft die gespeicherte Outbox-Frist. Nach dem geteilten Rechtezähler sperrt sie den Mandantensatz
für die Gruppe exklusiv. Der Satz schützt auch Änderungen ohne Quellenzeile. Anschließend nimmt sie die
Objektsperren in der Reihenfolge von Typ und Kennung. Alle Eingaben einer Änderung erhalten im selben Commit
dieselbe Liste ihrer Aufträge.
Der Worker beginnt das Nachholen beim Start und ruft anschließend die fälligen Gruppen nach SPEC-419 auf.

Der PostgreSQL-Fall verwendet die produktive Calculation-Komposition. Der vollständige E2E-042 verbleibt in §2.
Sein Rechteentzug benötigt die bereitgestellte rechtewirksame Relationsmutation und das aktive Modell aus
[Slice 291](../done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md) und
[Slice 073](../in-progress/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).
  Der Nachweis aus §2 verlangt außerdem
den produktiv gebundenen Prozesseingang für `ObjectChanged.v2`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der gemeinsame Betroffenen-Algorithmus aus Slice 282 steht bereit. Offene
Urheber und Outbox-Aufbewahrung sind angebunden.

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

- Die bereits vorhandene, aber noch unversandte Outbox-Zeile muss aus der Auswahl fallen.
  **Ausgang:** entfallen. Die PostgreSQL-Probe beobachtet die erhaltene Zeile und den offenen Urheber.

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

- **Was hat funktioniert:** Fehlende und abgelaufene Outbox-Zeilen werden nachgeholt. Bereits versandbereite
  ungesendete Zeilen und gesperrte Mandanten bleiben außerhalb der Auswahl.
  Auftrag, vereinigte Urheber und Bindung der offenen Einträge werden gemeinsam festgeschrieben.
- **Was ging anders als geplant:** Je Gruppe hält der Nachholpfad nach dem geteilten Rechtezähler eine exklusive
  Mandantensperre. Die Quellensperren folgen Typ und kanonischer UUID-Zeichenfolge.
- **Review:** [Erstprüfung](../../../reviews/2026-12-09-slice-284-code.md),
  [Nachschau](../../../reviews/2026-12-09-slice-284-code-r2.md) und
  [Merge-Nachschau](../../../reviews/2026-12-09-slice-278-code-r5.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-09-slice-284-verifikation.md).
- **Steering-Loop-Eintrag:** Für die Sperrfolge einen Typ und eine entgegengesetzt sortierende Kennung wählen.
  Bei einer fehlenden Quellenzeile die Wartekante vor der Auswahl und getrennte Bearbeitungszahlen beobachten.
- **Beobachtungs-Register:**
  [Beleg](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-284.md).
- **Folge-Slice:** [Slice 073](../in-progress/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) trägt E2E-042
  mit aktivem Modell, verteilter Nachricht und beobachtetem Prozesspfad.
- **Risiken aus §6:** PostgreSQL beobachtet die erhaltene ungesendete Zeile und den ausstehenden offenen Urheber.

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
