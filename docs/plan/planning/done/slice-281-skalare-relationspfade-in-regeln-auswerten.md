# Slice slice-281: Skalare Relationspfade in Regeln auswerten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
· [ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler)

**Berührte Spec-Stellen:** SPEC-043 · SPEC-186 · SPEC-460 · SPEC-461

**Verantwortlich:** Codex (Zweig `slice-281`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein berechnetes Attribut liest über einen deklarierten Max-1-Relationspfad am Zielobjekt.
Die Teilmenge führt `TEXT`, `BOOLEAN`, `INTEGER` und `UUID`.

**Abgrenzung**

- Mehrfachpfade und Listen trägt Slice 285. Die Auswahl der neu zu berechnenden Objekte und die Bindung der Urheber
  des Relationspfads trägt Slice 282. Bis zu deren Bindung nutzt der Läufer `POLICY_UNAVAILABLE` für rechtewirksame
  Änderungen mit direkten oder transitiven Relationspfaden im aktiven oder gepinnten Graphen.
- Diese Lieferung wertet skalare Pfade für `SET_CALCULATED_ATTRIBUTE` aus. Die Prozess- und Policy-Eingänge sowie
  die geschützte Auswertung pseudonymisierter Werte behalten ihren bisherigen Umfang.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Paketleser und Prüfer übernehmen deklarierte `resource`-Pfade, prüfen Endtyp und Kardinalität und halten
      den Pfad je gelesener Kante fest.
- [x] Die Vorbereitung liest die Relation über `RelationStore`. Die reine Auswertung unterscheidet vorhandenen Wert,
      fehlenden Pfadschritt und ungültige Deklaration.
- [x] Ein PostgreSQL-Durchstich führt einen bereits angelegten Auftrag mit Relationsausdruck aus.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Paketleser, `RuleChecker`, `Evaluator` und lesender Relationsport | update | Vorwärtslesung für Berechnung und ihre Gegenfälle |
| `RecalculationRunner` und Referenzkomposition | update | Mandantengebundener Leser, Abgleich gesperrter Eingaben beim Abschluss |
| `RuleCheckerTest`, `RelationEvaluationBudgetTest`, `RelationPathDurchstichTest` | neu / update | Typgrenze, Eingabe- und Tiefengrenzen, vorhandener Auftrag im abgeleiteten PostgreSQL-Schema |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Kernwelle ist offen.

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

- Paketleser und Regelprüfung lassen Max-1-Pfade im Ausdruck für berechnete Attribute zu. **Ausgang:** Die
  Pfadsicht wird vor der Auswertung vorbereitet. Prozess- und Policy-Ausdrücke behalten ihre Eingabegrenze.
- Limitname im öffentlichen Fehlerbeleg und `maxDuration`. **Ausgang:** weiter offen bis
  [Slice 290][limits] die Laufzeiteinstiege bindet.
- Pfadvergleich beim Abschluss. **Ausgang:** Die PostgreSQL-Gegenprobe belegt das erneute Lesen. Neue
  Relationsschreiber halten ihre Quellzeile unter Sperre. Das prüft [Slice 288][relations] beim Anbinden.
- Urheber gespeicherter Zwischenwerte außerhalb des aktiven und gepinnten Graphen. **Ausgang:** weiter offen;
  der Urheberanschluss und die produktive Policy-Nutzung liegen bei [Slice 282][reverse] und [Slice 073][policy].
- Zyklusprüfung über Pfade. **Ausgang:** Der Prüfer erhält Endtyp und Attribut in der Kante; Pfadinformation und
  Endschlüssel dienen der Auswertung beziehungsweise der Abhängigkeitsprüfung.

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

- **Was hat funktioniert:** Reader und Prüfer übernehmen deklarierte Max-1-Pfade. PostgreSQL belegt den Wert aus
  dem Zielobjekt, den fehlenden Pfad und die konkurrierende Änderung. Die Auswertung erhält eine vorbereitete
  Pfadsicht. Die Gegenproben trennen UUID-Größe, formatgleichen Text und die vier deterministischen Grenznamen.
- **Prüfstand:** `e9316094e` bestand `make gates`. `403ea56c4` enthält die vom Lauf erneuerten Stempel.
  Der integrierte Hauptstand `77638520a` hat Vollgate sowie PostgreSQL-, Keycloak- und Gesamt-Durchstich bestanden.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-281-review.md) und
  [Nachschau](../../../reviews/2026-12-09-slice-281-review-r2.md).
- **Verifikation:** [Kandidat, Integration und Durchstiche](../../../reviews/2026-12-09-slice-281-verifikation.md).
- **Steering-Loop-Eintrag:** Eine Sperre und ein zweiter Lesevorgang sind am betroffenen Datenwechsel zwischen den
  beiden Transaktionen zu prüfen. Die Gegenprobe prüft den Wert aus dem zweiten Lesebild.
- **Beobachtungs-Register:** [Beleg] per `BEO-ALL/tragende-stelle-ohne-fall`.
- **Folge-Slices:** [Slice 282][reverse] bindet die lokale Rückwärtssuche.
  [Slice 285][many] liefert Mehrfachpfade. [Slice 288][relations] bindet Relationsmutationen und Messaging.
  [Slice 290][limits] bindet konfigurierbare Engine-Limits und Laufzeitfehler.
- **Risiken aus §6:** Die Ausgänge stehen bei den einzelnen Risiken.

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

[Beleg]: ../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-281.md
[reverse]: ../done/slice-282-betroffene-objekte-rueckwaerts-bestimmen.md
[many]: ../in-progress/slice-285-mehrfachpfade-und-listen-in-regeln-auswerten.md
[relations]: ../open/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md
[limits]: ../open/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md
[policy]: ../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md
