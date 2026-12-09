# Slice slice-282: Betroffene Objekte rückwärts bestimmen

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
[ADR-0006](../../adr/0006-transaktionale-outbox.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)

**Berührte Spec-Stellen:** SPEC-026 · SPEC-027 · SPEC-125 · SPEC-386 · SPEC-402 · SPEC-441

**Verantwortlich:** Codex (Zweig `slice-282`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die lokale Änderung eines Zielattributs bestimmt über bestehende Relationspfade die betroffenen
Ausgangsobjekte und legt deren Aufträge für die Neuberechnung an.

**Abgrenzung**

- Änderungen der Kanten und den Messaging-Weg trägt
  [slice-288](../in-progress/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md).
- Der gemeinsame Durchstich mit produktiver Rollen-Policy ist der Abschlussnachweis der Welle. Die Policy trägt
  [slice-073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die paginierte Rückwärtssuche findet am geänderten Zielattribut die betroffenen Ausgangsobjekte im Mandanten.
      Ein vom Sucher unabhängiger Vollscan liefert die Sollmenge. Unbeteiligte Typen, Attribute und Pfade sowie ein
      zweiter Mandant belegen die Grenzen.
- [x] Der produktive Objektport legt in derselben Transaktion je betroffenem Objekt, Regelstand und Ursache einen
      Auftrag an. Mehrfache Routen und Wiederholungen deduplizieren. Gleiche Versionen verschiedener Ursachen
      ergeben eigene Aufträge.
- [x] Ein PostgreSQL-Durchstich ändert das Zielattribut über den öffentlichen Objektport und prüft nach Abarbeitung
      den berechneten Wert am erreichbaren Ausgangsobjekt. Der Aufbau setzt die Kanten über den Persistenzport.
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
| `RecalculationScheduler` und Rückwärtssuche | update / neu | Am Pfadende nach Typ und geändertem Attribut wählen, deklarierte Max-1-Schritte rückwärts seitenweise lesen, Aufträge je Stand und Wurzel zusammenfassen. |
| Sensor-Index und PostgreSQL-Sensorseite | update | Benennen die zusätzlichen Nachweise beider Targets. |
| Referenzkompositionen | update | Vorhandenen Relationsspeicher auch am Scheduler verdrahten. |
| PostgreSQL-Durchstich und Engine-Gegenfall | neu / update | Öffentlichen Objektport, Sollmenge aus Vorwärtsscan, Seitengrenze, Replay und Arbeitsergebnis prüfen. Engine-Fall beobachtet Mandant, offenen Endwert und gebundene Aufträge. |

Der bestehende Objektport ruft den Scheduler im Schreibcommit auf. Der Änderungsdatensatz trägt Kennung, Version und
Urheber des geänderten Endobjekts. Im Profil für offene Urheber hängt der Scheduler alle Auftragskennungen einmal an
dessen geänderte Eingaben. Die Anlage eigener Berechnungen bei Objektanlage bleibt erhalten.

Gelesen wurden SPEC-291 (Ereignis), SPEC-440 (Objektbefehl) und SPEC-460 (Max-1-Ausdrücke). Der bestehende
Befehlsweg, Kantenänderungen, Messaging und die Bindung aller vom Worker tatsächlich gelesenen Ursprünge bleiben bei
ihren Trägern. Kanten und Endobjekte der Suche werden über den bestehenden RelationStore im Mandanten bestimmt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Slice 281 belegt das Vorwärtslesen skalarer Relationspfade auf PostgreSQL.
Der bestehende Objektport und `RelationStore.byTarget` erlauben den Durchstich mit vorhandenen Relationen. Der Plan
stimmt die betroffenen Dateien im Objektport und Scheduler mit laufenden Änderungen daran ab.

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

- **Ausgang:** Entfallen. Der unabhängige Vollscan über die Seitengrenze belegt die deduplizierte Sollmenge.
- Rechtewirksame Ergebnisse aus Relationspfaden bleiben bis zur Bindung der Urheberprüfung geschützt. Die Suche
  bestimmt betroffene Wurzeln. Der lokale Commit hält das geänderte Endattribut nach SPEC-386 Nr. 8 e) fest.
  Die vollständige Bindung der vom Worker tatsächlich gelesenen Eingaben nach Nr. 8 b) bleibt bei
  [slice-288](../in-progress/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md).
  **Ausgang:** Weiter offen bei Slice 288.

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

- **Was hat funktioniert:** Die paginierte Relationssuche findet betroffene Wurzeln im Mandanten.
  Der lokale Objektbefehl legt Aufträge und offene Urheber in derselben Transaktion an. Ein unabhängiger
  Vollscan vergleicht die Sollmenge. PostgreSQL belegt den berechneten Wert am erreichbaren Ausgangsobjekt.
- **Prüfstand:** `776d55fcc` bestand `make gates` und die drei Durchstiche mit 211 PostgreSQL-Fällen,
  13 Keycloak-Fällen und einem Ende-zu-Ende-Fall. Der Lauf erneuerte die Prüfstempel
  in `2658bc4d6`.
- **Was ging anders als geplant:** Die Nachschau ergänzt den Urheberfall auf zwei persistierte Auftrags-IDs.
  Die Gegenprobe mit nur der ersten ID scheitert auf JDK 21 und 25. Die Gegenprobe ohne Folgeseite verfehlt
  drei erwartete Aufträge.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-282-review.md) und
  [Nachschau](../../../reviews/2026-12-09-slice-282-review-r2.md).
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-282-verifikation.md).
- **Steering-Loop-Eintrag:** Ein Orakel für Auftragsbündelung verwendet verschiedene persistierte Kennungen
  und prüft Bindung und Vollständigkeit getrennt.
- **Beobachtungs-Register:** [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-282.md).
- **Folge-Slices:** [Slice 284](../open/slice-284-neuberechnung-aus-offenen-urhebern-nachholen.md) verwendet die
  Suche für die Nachholung.
  [Slice 288](../in-progress/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md)
  bindet Relationsmutationen, den Consumer und die wirksamen Eingaben.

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
