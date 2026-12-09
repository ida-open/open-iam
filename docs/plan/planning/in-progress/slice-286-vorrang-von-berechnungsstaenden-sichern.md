# Slice slice-286: Vorrang von Berechnungsständen sichern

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
· [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)

**Berührte Spec-Stellen:** SPEC-004 · SPEC-027 · SPEC-386 · SPEC-441

**Verantwortlich:** Codex (Zweig `slice-286`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der neuere bereits festgeschriebene Berechnungsstand bleibt je Attribut beim Abschluss eines älteren
Auftrags wirksam.

**Abgrenzung**

- Die Anlage von Aktivierungsaufträgen trägt Slice 283. Den manuellen Verwerfungsfall trägt Slice 174.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Persistenz und Worker vergleichen und schreiben die Aktivierungsfolge atomar einschließlich unveränderter
      Werte. Der erfolgreiche Lease-CAS schließt die Aufgabe und ihre offenen Einträge ab.
- [ ] E2E-053 belegt die Konkurrenzprobe, die ausstehende Berechnung, die entfallene Regel und den fehlenden
      gepinnten Paketstand.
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
| PostgreSQL-Berechnungsstand, `RecalculationRunner` und Abschlusstransaktion | update | Fencing der Schreibwirkung und Auftragsabschluss |
| Produktiver Durchstich und Gegenfälle | neu / update | Die Lieferpunkte aus §2. |

Die verifizierte Quittung des gepinnten Paketstands liefert `RuleStand.sequence`. In der
Abschlusstransaktion bestimmt der Worker nach Rechtezähler, aktivem Stand und Objektsperre für jedes
berechnete Attribut den Vorrang gegenüber dem gespeicherten Stand desselben Pakets. Die Objektsperre
serialisiert auch den ersten Eintrag für das Attribut. Der Speichervertrag hält Mandant, Objekt,
Attribut und Paket als Schlüssel und löscht den Stand mit dem Objekt. Die produktive Schemaquelle
bleibt neutral. Der alte Paketstand kommt aus der geprüften Quittung, auch bei Aufträgen aus Objektänderungen.

Die Vorbereitung behält die Ergebnismenge bei gleicher Objektversion und identischen Werten. Der
Abschluss bestätigt Werte und Stand mit gültiger Lease und bereinigt die zugehörigen offenen Einträge
in derselben Transaktion. Ein gleiches Ergebnis schreibt keine neue Objektversion und kein zusätzliches
Ereignis. Ein älterer Stand und eine mittlerweile entfallene Regel können den gespeicherten Wert nicht
verdrängen. Erzwungener Lease-Verlust prüft den Rollback von Marker, Werten und offenen Einträgen.

Die Vorbereitung filtert Ausgaben des gepinnten Stands vor der Auswertung nach
aktivem Regelpaket und gespeichertem Marker. Der Worker bestätigt die aktiven Stände unter dem Rechtezähler
und liest die Marker erneut unter der Objektsperre. Hat ein konkurrierender Auftrag inzwischen Vorrang,
wiederholt er die Vorbereitung mit den verbleibenden Ausgaben und bestimmt den benötigten Sperrmodus neu.
Der typisierte Port `RecalculationStoreStands` bindet diesen Schritt. Beide PostgreSQL-Objektspeicher
entfernen die Marker in derselben Transaktion wie das Objekt. Der bisherige Zählvertrag der
Auftragstilgung bleibt erhalten, weil die Marker zum Objekt gehören.

Der Schema-Übergang beginnt mit leeren Berechnungsstand-Markern. Der Upgrade-Einstieg prüft unter
Tabellensperren mögliche Überschneidungen zwischen alten offenen Aufträgen oder Aktivierungscursorn
und höheren Abschlüssen. Bei Überschneidung oder nicht belegbarer Folge nennt er den Konflikt und
bricht vor dem DDL ab. Ein sicherer Altbestand behält seine Aufträge. Der Übergangsbeleg prüft
erhaltene und fehlende Quittungen sowie die Abweisung einer bereits vorhandenen Zieltabelle.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Produktionspfad für das Rückschreiben gepinnter Aufgaben ist belegt. Die
gruppenweise Aktivierung aus Slice 283 stellt die Aufgaben für E2E-053 bereit.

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

- Eine gleichwertige Berechnung darf keine Objektversion erzwingen, muss aber den späteren älteren Schreibvorgang
  sperren.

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
