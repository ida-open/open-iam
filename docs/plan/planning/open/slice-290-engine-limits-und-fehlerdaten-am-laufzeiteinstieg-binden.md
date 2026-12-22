# Slice slice-290: Engine-Limits und Fehlerdaten am Laufzeiteinstieg binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-FA-12](../../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik)
· [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) ·
[LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) ·
[ADR-0003](../../adr/0003-deklarative-ausdruckssprache.md) ·
[ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)
· Träger des Nachweises in der Basiskomposition zu
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) Boundary
und [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4). Den
kompositionsübergreifenden Nachweis und die zugehörigen LH-Matrixeinträge trägt
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

**Berührte Spec-Stellen:** SPEC-043 · SPEC-047 · SPEC-127 · SPEC-173 · SPEC-186 · SPEC-456 —
Träger von `SPEC-047` und `SPEC-173` nach slice-491 (Klasse Produkt).

**Verantwortlich:** —

**Autor:** Codex. **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die produktiven Auswertungseinstiege wenden die verifizierten Engine-Grenzen an und führen die benannte
Grenze im Fehlerbeleg. Die Basiskomposition liefert den ersten SEC-05-Lauf.
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) führt denselben Satz in der weiteren
Komposition aus.

**Abgrenzung**

- Skalare Relationspfade und die deterministischen Prüfungen ihres ersten Produktionspfads liefert Slice 281.
  Mehrfachpfade führt Slice 285.
- Die Behandlung eines `java.lang.Error` am Worker-Einstieg (F03 aus
  [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §6) —
  [slice-567](slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md), am 2026-12-19 aus diesem Slice
  geschnitten, weil sie ein vierter Liefer-Punkt wäre.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Basiskomposition bindet die nach SPEC-127 bestätigten Einstellungen für `maxDepth`, `maxSteps`,
      `maxInputBytes`, `maxValueBytes` und `maxDuration` an die produktive Regelauswertung.
- [ ] Der produktive Einstieg meldet für jede überschrittene deterministische Grenze
      `EVALUATION_BUDGET_EXCEEDED` mit dem zugehörigen `limit` nach SPEC-047. Der Schutz auf Basis der
      Monotonuhr meldet `EVALUATION_TIMEOUT`. In beiden Fällen bleiben Teilmutation und Outbox-Effekt aus.
- [ ] SEC-05 (a)–(f) nach SPEC-057 Anm. 1/2 läuft in der Basiskomposition, einschließlich Abschluss an der
      Grenze sowie der Fälle zu Regel- und Relationszyklen. Fixtures, Einstellungen und deterministische
      Ergebnisse sind für den Vergleich in
      [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) verfügbar. (d) prüft den
      Laufzeitschutz einzeln.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Der Bericht der Basiskomposition ordnet die bestätigten Grenzen und den Fehlerausgang der Teilprüfung von
      [LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
      Boundary und [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) zu. Die
      Basisfälle tragen
      die geprüften SPEC-Stellen als Tags. Für `SPEC-047` und `SPEC-173` weist die erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis)
      je mindestens einen bestandenen Fall aus, der ihren Wortlaut prüft. Die LH-Tags für den vollständigen
      Paritätsnachweis und dessen Matrixbeleg entstehen mit dem Vergleich in 512.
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
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt` und `BusinessLogicRuntime.evaluate` aus slice-304 | update | Der Konfigurationseingang der Basiskomposition übernimmt die fünf Einstellungen nach SPEC-127 und übergibt sie über den echten Runtime-Einstieg an die Auswertung. |
| Produktiver Durchstich und Gegenfälle | neu / update | Die Lieferpunkte aus §2. |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der skalare Relationsausdruck aus Slice 281 ist belegt.
[Slice 304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) liegt nach 302 und 303 in `done/` auf `main`.
Die Basiskomposition wertet über `BusinessLogicRuntime.evaluate` am gebundenen Paketstand aus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zurück zur Zerlegung): Der Produktionspfad benötigt einen eigenen vorgelagerten Slice.
- `in-progress` → `open` (blockiert): Eine genannte Vorbedingung ist nicht erfüllt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Lieferpunkte am produktiven Einstieg der Basiskomposition sind belegt, `make gates` ist grün und die Closure-Notiz
verankert den Review.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine frühzeitige Zeitüberschreitung in einem Paritätslauf muss als Ausführungsfehler erkennbar bleiben.
- Die Betriebsfolge eines unverändert weitergereichten `java.lang.Error` am Worker-Einstieg ist festgelegt
  (2026-12-19, nach der Antwort des Betreibers auf F03,
  [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) §3 und §6):
  SPEC-486 Nr. 5, SPEC-531 Nr. 5 und SPEC-359 Nr. 8, Erwartung und rote Mutationen in der Zeile F03 dort. Quelle
  [Slice 062](../done/slice-062-pruefungen-von-kern-und-regelpaket.md) §6. — **Ausgang:** entfallen: der Bau ist am
  2026-12-19 als [slice-567](slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) geschnitten, der nach
  diesem Slice startet; dieser Slice ändert die Fehlerbehandlung am Worker-Einstieg nicht.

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
