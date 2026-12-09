# Slice slice-285: Mehrfachpfade und Listen in Regeln auswerten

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
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)

**Berührte Spec-Stellen:** SPEC-001 · SPEC-186 · SPEC-254 · SPEC-255 · SPEC-443 · SPEC-460 · SPEC-461 · SPEC-466

**Verantwortlich:** Codex (Zweig `slice-285`).

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Relationspfade mit Mehrfachschritten liefern die typisierten Sammlungen für Text, Ganzzahlen und
Dezimalwerte.

**Abgrenzung**

- Der skalare Leseweg gehört zu Slice 281. Die Rückwärtssuche gehört zu Slice 282.
- Das bestehende Schemadateiformat `json` bleibt die Bindung der Dezimalliste. Bestandsmigrationen für den
  inkompatiblen Wechsel einer vorhandenen Elementart liegen bei der Anwendung (SPEC-255 Nr. 3).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Der Ausdruckstyp bildet Kardinalität und Elementtyp ab. Die Auswertung liefert die vorgegebene Sortierung
      und erhält Duplikate.
- [x] REG-E2E-016 belegt am produktiven PostgreSQL-Pfad leere und mehrfach belegte Pfade einschließlich
      Dezimalwerten. Nach dem Schreiben liest der Fall den aktuellen Wert und die Historie mit dem Adapter,
      stößt eine Neuberechnung durch eine Änderung an und liest anschließend beide Versionen.
- [x] Die Fälle in §6 belegen Grenzen, Decoderabweisung und unveränderte Text- und Ganzzahllisten.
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
| `RulePackageReader`, `RuleChecker`, `RelationExpressionReads`, `Evaluator` | update | Mehrfachpfade, Dezimalwerte und Reihenfolge nach REG-E2E-016 |
| `RecalculationPreparation`, `ObjectComponent`, `ObjectSnapshotValidation`, `ObjectCommandContent` | update | Typisierte Schreibwerte, elementweise Grenzen und Befehls-Digest |
| `ObjectValue`, `TypeMapping`, `AttributeReader`, `RegisteredObjectValues` | update | `LIST<DECIMAL>` von der Deklaration bis zu Rücklesen und Historie, Schemaformat `json` |
| `MultiRelationPathDurchstichTest`, Modell-, Katalog- und Kernproben | neu / update | Mehrfachpfade, Decoder, Grenzen und Bestandsvektoren |
| `harness/README.md`, `harness/sensors/durchstich.md`, Port-Signaturstand | update | Prüfabdeckung und neuer portabler Werttyp |

Der skalare Vorgänger prüft den Zieltyp über die skalare Attributsicht und reserviert je Pfadschritt genau ein
Ziel. Die Typprüfung verwendet künftig die Deklaration samt Elementtyp. Der Worker liest Mehrfachschritte in
begrenzten Seiten und zählt die Wege bis zum Endattribut. Die Tests unterscheiden Wertsortierung von
Kennungssortierung und den leeren Listenwert vom fehlenden Attribut. Die Zahlengrenzen prüfen getrennt die
Auswertung und die Zieldeklaration. Die Adapterproben vergleichen die Sprachwerte mit den rohen JSON-Werten
von Objektspalte und Historie. Die Rückwärtssuche für Mehrfachpfade folgt in einem
Folge-Slice. Der Durchstich plant den Folgeauftrag über ein lokal gelesenes Attribut ein.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der skalare Relationslesepfad aus Slice 281 ist eingebaut.
Die portable Wertart, die Typdeklaration und der Snapshot für Dezimallisten sind mit
`REG-E2E-016` abgeglichen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Der Produktionspfad benötigt einen eigenen vorgelagerten Slice.
- `in-progress` → `open` (blockiert): Eine genannte Vorbedingung ist nicht erfüllt.

[Vorabreview](../../../reviews/2026-12-09-slice-285-spec.md) und
[Nachschau](../../../reviews/2026-12-09-slice-285-spec-r2.md) belegen den Wert- und Speichervertrag.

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

- SPEC-254 Nr. 2 und 6 legen die elementweisen Grenzen und die genaue Speicherform fest. Die Probe verwirft
  Typersatz oder Werteverlust beim Rücklesen der aktuellen Version, der Historie und bei Neuberechnung. Sie belegt
  bei `(precision, scale) = (4, 2)` akzeptierte Werte `-2.50`, `0.00`, `0.0100` und `99.99` sowie
  `EVALUATION_ERROR` ohne Teilmutation bei `0.001`, `1.001` und `100.00`. Bei `(2, 2)` passen `0` und `0.99`,
  `1` wird abgewiesen. Bei einer Zieldeklaration mit Platz für 39 Ganzzahlstellen belegt ein berechnetes Ergebnis
  mit 38 Stellen den zulässigen Ausdruck. Eines mit 39 Stellen ohne führende oder abschließende Nullen belegt
  die unabhängige Ausdrucksgrenze. Der Port unterscheidet `[]` vom fehlenden Attribut. Bei geeigneter Deklaration
  belegen `9007199254740992.01` und `9007199254740992.02` den exakten Codec.
  **Ausgang: entfallen.**
  Die Grenzfälle und der produktive Leseweg belegen exakte Werte und vollständigen Rollback bei Grenzverletzung.
- Die Decoderprobe prüft Objektspalte und Historie. `"0"` und `"1E+3"` werden exakt gelesen. Die nichtkanonischen
  Strings `"-0"`, `"1000"` und `"-2.50"` sowie eine JSON-Zahl und `null` weisen jeweils die ganze Liste ab.
  **Ausgang: entfallen.**
  Beide Lesewege weisen fehlerhafte Dezimalformen je Zeile ab. Die Decoder-Mutation färbt den Fall rot.
- Verschieden vergebene Kennungen und numerisch verschieden sortierte Texte machen die Wertordnung prüfbar.
  Ein gemeinsames Ziel trägt über zwei Wege zweimal bei. Der positionsweise Vergleich behandelt `1.0` und `1`
  gleich. Die Digestprobe unterscheidet Elementfolge und Anzahl sowie die drei typisierten Leerlisten.
  **Ausgang: entfallen.**
  PostgreSQL belegt gleiche Ziele über mehrere Wege und die Sortierung der gelesenen Werte.
  Die Sortiermutation färbt ihn rot.
- Je ein fester Bestandsvektor für Text- und Ganzzahllisten belegt denselben Snapshot-Digest und dieselbe
  Listenform in der Objektspalte und der Historie einschließlich typisiertem Rücklesen. Kanonische Befehlsbytes
  und Inhalts-Digest bleiben für beide Vektoren gleich. Der Wechsel eines bestehenden Attributs auf einen anderen
  Elementtyp liefert `INCOMPATIBLE`, obwohl die Spalte bei allen drei Typen `type: json` führt.
  **Ausgang: entfallen.**
  Unabhängig berechnete Bestandsdigests und der Kompatibilitätsfall belegen die alten Formen und den Typwechsel.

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

- **Prüfstand:** `ba8ca8ee` bestand das Vollgate und die drei Durchstiche. Der separate Prüfstand
  `6d15595c` belegt im PostgreSQL-Durchstich REG-E2E-016 und die beiden ergänzenden Gegenfälle.
- **Was hat funktioniert:** Die Mehrfachpfade behalten ihren Elementtyp und ihre Mehrfachtreffer. Der
  Worker schreibt geordnete Listen sowie genau umgewandelte Dezimalwerte. PostgreSQL liest aktuelle und
  historische Werte exakt zurück. Beide Bestandsdigests und der skalare Pfadzähler sind belegt.
- **Was ging anders als geplant:** Ein unbestimmter Endwert macht die ganze Sammlung unbestimmt. Ein
  `DECIDE` auf unbestimmter Grundlage endet mit `EVALUATION_BASIS_DORMANT` vor dem Folgebefehl.
  Der Adapter liest fehlerhafte gespeicherte Dezimalformen als wertfreie Abweisung.
- **Steering-Loop-Eintrag:** Ein Dezimal-Codec-Fall vergleicht Objektspalte und Historie und liest beide
  über denselben produktiven Adapter. Der Prozessfall koppelt den Fehlercode an das Ausbleiben des
  Folgebefehls.
- **Review:** [Erstbericht](../../../reviews/2026-12-09-slice-285-code.md),
  [Nachschau](../../../reviews/2026-12-09-slice-285-code-r3.md).
- **Verifikation:** [Nachweis](../../../reviews/2026-12-09-slice-285-verifikation.md).
- **Beobachtungs-Register:** [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-285.md).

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
