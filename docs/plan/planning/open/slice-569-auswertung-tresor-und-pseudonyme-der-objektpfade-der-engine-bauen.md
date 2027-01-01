# Slice slice-569: Auswertung, Tresor und Pseudonyme der Objektpfade der Engine bauen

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
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

**Berührte Spec-Stellen:** `SPEC-172` · `SPEC-388` Nr. 1 d) · `SPEC-235` Nr. 3 · `SPEC-461` Nr. 2 und Nr. 6 ·
`SPEC-240` Nr. 1 · `SPEC-236` Nr. 2, Nr. 5, 5 c) und Nr. 8 · `SPEC-441` Nr. 2 e) · `SPEC-385` Nr. 7 d) ·
`SPEC-440` Nr. 4 a) · `SPEC-460` Nr. 3 c) und Nr. 7 c).

**Verantwortlich:** —

**Autor:** Claude (Planner, Schnitt aus
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)). **Datum:**
2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Stellen **Nr. 1, 2, 10 und 12 bis 16** der Tabelle in §1 von
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md), geschnitten bei
der
Einsortierung
nach [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 434c). Frage, Ist bei Aufnahme
und Erwartung für den Bau stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Ein Pfad, der ein unbekanntes Attribut nennt, ist immer ein Auswertungsfehler. Für die übrigen Stellen steht
der Code; ein Fall belegt jede ihrer Reaktionen, wo noch keiner es tut.

**Ist, gelesen am 2026-12-25** — die Nummern sind die der Tabelle in
[slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md):

- Nr. 1: Der Schritt je gelesenem Zielobjekt steht in `Evaluator`; `RuleGraphCalculationPreviewTest` prüft die Grenze,
  aber keine Zahl über einen Pfad.
- Nr. 2: `objectToken` in `ObjectDeletionCleanup.kt` weist jede andere Form mit `PSEUDONYMIZATION_UNAVAILABLE` ab, beim
  Löschen und beim Zählen in `EngineObjectWriter`. Kein Fall stellt eine solche Form.
- Nr. 10: `Evaluator.readAttribute` wirft den Fehler eines Pfads erst beim Lesen und meldet einen fehlenden Pfad als
  `EVALUATION_ERROR`. Belegt in `ValidationRulesTest`, `ValidationReadsTest` und `RecordedFieldEvaluationTest`.
- Nr. 12: `ObjectDeletionCleanup` ordnet nach Attribut und Token. `ObjectDeletionCleanupTest` zählt die Freigaben und
  prüft ihre Folge nicht.
- Nr. 13: `release` und `addRef` trennen `TransactionFailed` von jeder anderen Ausnahme. Für `release` belegt es
  `ObjectDeletionCleanupTest`; für `addRef` prüft `EngineObjectWriterTest` allein, dass eine Ausnahme kommt.
- Nr. 14: `ObjectComponent` fragt zuerst zum Objekt und dann nach Kennung geordnet, `addTokenReferences` zählt ebenso.
  Die Fälle vergleichen Mengen; ein KDoc in `EngineObjectWriterTest` sagt noch, die Spezifikation lege die Folge nicht
  fest.
- Nr. 15: `calculatedChange` bildet `INTEGER` auf `DECIMAL` ab; die vorhandenen Fälle prüfen die Wahl der Zweige, nicht
  diesen Weg.
- Nr. 16: `CollectionExpressions` ordnet jeden skalaren Elementtyp. Belegt sind `TEXT`, `INTEGER` und `DECIMAL`
  (`EvaluatorTest`) und die Abweisung eines `LIST`-Attributs (`RuleCheckerRelationspfadTest`). Offen ist das unbekannte
  Attribut bei einem Pfad mit höchstens einem Ziel.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Stellen der Tabelle —
  [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) (Nr. 3, 4, 5,
  7, 17)
  und
  [slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md)
  (Nr. 6, 8, 9, 11, 18).
- Die Fälle von
  [slice-446](../done/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md),
  Nr. 5 dort (ungebundener Tresor) — sie bleiben dort; beide folgen derselben Festlegung in `SPEC-236` Nr. 5, und
  keiner setzt den Code des anderen voraus.
- Keine Änderung der Spezifikation — eine Lücke geht als Frage an die Spezifikation (Rückführung in §4).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Unbekanntes Attribut (Nr. 16): Ein Pfad mit höchstens einem Ziel endet wie eine Sammlung mit `EVALUATION_ERROR`,
      auch ohne Ziel und an einem festgehaltenen Feldwert (UA-1 bis UA-4).
- [ ] Belege: Jede übrige Zelle aus §3 hat ihren Fall mit seiner Spezifikationsstelle im KDoc und einer roten Mutation,
      die in einem eigenen Arbeitsbaum läuft (`AGENTS.md` §6). Ein vorhandener Fall, der eine Zelle ganz trägt, bekommt
      allein den Tag. Der Hauptcode bleibt dort; ein roter Fall ist eine Planänderung.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (Stellen im Kopf) | read | Constraint; der Slice ändert sie nicht |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/Evaluator.kt`, `RelationExpressionReads.kt` (`ResolvedRelationPath`), `RecordedFieldForms.kt` | update | Unbekanntes Attribut des Zieltyps (Nr. 16); ein Pfadbild ohne Fehler trägt den Zieltyp immer, ohne Vorgabewert, damit keine Stelle ihn vergisst |
| `blf/core/blf-engine/src/test/` (`EvaluatorTest`, `RuleGraphCalculationPreviewTest`, `ObjectDeletionCleanupTest`, `EngineObjectWriterTest`, `ObjectWriteBackTest`, `ObjectAttributeChecksTest`, `RecalculationTest`) | update | Fälle zur Matrix; KDoc zur Folge der Zählungen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Unbekanntes Attribut des Zieltyps (Nr. 16),** F-5 aus dem
Bericht zum Kern von slice-302 (2026-12-23): Bei einem Pfad mit höchstens
einem Ziel liefert der `Evaluator` heute einen fehlenden Wert statt `EVALUATION_ERROR` (`SPEC-461` Nr. 6). Die Prüfung
beim Laden weist ein solches Paket vorher ab; die Fälle stellen deshalb das Pfadbild.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| UA-1 | Pfad mit höchstens einem Ziel, ein Attribut, das der Zieltyp im gelesenen Stand nicht führt; je einmal mit einem und ohne Ziel | `EVALUATION_ERROR`; ebenso, wenn der Ausdruck einen fehlenden Wert auffinge (`coalesce`) | fehlender Wert statt Fehler (so der heutige Code); Prüfung allein, wenn ein Ziel besteht | Unit |
| UA-2 | derselbe Pfad, ein geführtes Attribut ohne Wert und `id`; dazu ein geführtes Attribut ohne Ziel | fehlender Wert bzw. Kennung, kein Fehler | jeder fehlende Wert ist ein Fehler; `id` gilt als unbekannt | Unit |
| UA-3 | Sammlung mit unbekanntem Attribut, auch ohne Ziel | `EVALUATION_ERROR` wie im Ist | Prüfung der Sammlung entfernt | Unit |
| UA-4 | festgehaltene Eingaben eines Befehlsfelds über einen Pfad mit höchstens einem Ziel, unbekanntes Attribut, mit und ohne Ziel | `EVALUATION_ERROR` | Pfadbild ohne Zieltyp gilt als fehlender Wert | Unit |
| VA-1 | Nr. 1: Vorschau über einen Pfad mit zwei Beziehungen; Anlage mit einer Beziehung | Aufwand genau 14 bzw. 3 | Schritt je Zielobjekt entfällt | Unit |
| TV-1 | Nr. 2: gespeicherte Form ohne `D1.` und `T1.`; `T1.` mit ungültigem Token; je beim Löschen und beim Zählen einer neuen Version | `PSEUDONYMIZATION_UNAVAILABLE`; keine Freigabe, keine Version, offene Urheber bleiben; die Form steht weder in Meldung noch Log | Form übergangen; Form im Text der Ausnahme | Unit |
| PF-1 | Nr. 10: zwei Regeln eines Objekts, je mit eigenem Pfad; der erste nennt mehr Ziele, als seine Relation zulässt; a) Vorschau; b) Neuberechnung, beide in einem Paket; c) Neuberechnung, je in einem eigenen Paket | a) das erste Attribut behält seinen bisherigen Wert, das zweite trägt den neu berechneten; b) der Auftrag schreibt keines und zählt einen Versuch; c) der Auftrag des zweiten Pakets schreibt seinen Wert | a) der Fehler beendet die Vorschau oder gilt für beide; b) das zweite wird allein geschrieben | Unit |
| FR-1 | Nr. 12: zwei Versionen, zwei Attribute, mehrere Token, in anderer Folge gespeichert | Freigaben genau nach `attributeId`, dann Token nach UTF-8-Bytefolge | Ordnung entfällt; Token vor Attribut | Unit |
| TA-1 | Nr. 13: `addRef` scheitert mit einer beliebigen Ausnahme und mit `TransactionFailed` je Art; je beim Objektbefehl und beim Zurückschreiben | `PSEUDONYMIZATION_UNAVAILABLE` bzw. nach `SPEC-441` Nr. 2 e): am Port `PERSISTENCE_UNAVAILABLE` bei `UNAVAILABLE` und `OUTCOME_UNKNOWN`, Wiederholung bei `CONFLICT`; beim Zurückschreiben schreibt er nichts; `PSEUDONYMIZATION_UNAVAILABLE` und `UNAVAILABLE` zählen einen Versuch, `CONFLICT` wiederholt die Transaktion, nach `OUTCOME_UNKNOWN` bleibt der Auftrag bis zum Ablauf seiner Lease stehen | `TransactionFailed` als Ausfall der Pseudonymisierung; jede Ausnahme als Ausfall der Datenhaltung | Unit |
| FO-1 | Nr. 14: `get` und `update` mit drei Attributen; eine Antwort in der Mitte beendet die Operation; dasselbe mit `HIDE` beim Lesen; `addRef` für drei Attribute | Objekt zuerst, dann aufsteigend nach `attributeId`; nach der beendenden Antwort keine Frage mehr; `HIDE` beendet nichts; `addRef` in derselben Folge | Folge der gespeicherten Werte; nach der Abweisung weitergefragt | Unit |
| DZ-1 | Nr. 15: Regel ergibt `INTEGER` für ein berechnetes `DECIMAL`-Attribut; gleicher Zahlenwert schon gespeichert; `precision` überschritten | `DECIMAL` desselben Zahlenwerts; keine neue Version; `EVALUATION_ERROR` | `INTEGER` gespeichert; gleicher Wert als Änderung | Unit |
| SE-1 | Nr. 16: Sammlung je übrigem skalaren Typ (`BOOLEAN`, `DATE`, `DATETIME`, `UUID`, `ENUM`) | `LIST<T>` in der Bytefolge der kanonischen Textform | Folge der Beziehungen | Unit |

`EvaluatorTest` „ein Pfad ohne Sammlung liefert den Wert seines Ziels, ohne Ziel keinen“ erwartet zu einem Attribut, das
das Ziel nicht führt, heute keinen Wert. Der Fall bekommt den Zieltyp und legt sich auf UA-1 und UA-2 fest.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-172`, `SPEC-388` Nr. 1 d): Aufwand | VA-1; Grenze: Bestand |
| `SPEC-235` Nr. 3: Form | TV-1 |
| `SPEC-461` Nr. 6, `SPEC-004` i) und j): Fehler wirkt beim Lesen, eigener Code, fehlender Pfad | PF-1; Bestand; vertragswidrige Seite und Relation ohne Ende: Ausnahme, [slice-434](../done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md) A4 und R6 |
| `SPEC-461` Nr. 6: unbekanntes Attribut; `SPEC-401` Nr. 4 a) (2) | UA-1 bis UA-3; UA-4 |
| `SPEC-240` Nr. 1: Folge der Freigaben | FR-1 |
| `SPEC-236` Nr. 5, 5 c) und Nr. 8, `SPEC-441` Nr. 2 e) | TA-1; Freigabe: Bestand; ungebundener Tresor: Ausnahme, [slice-446](../done/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md) Nr. 5 |
| `SPEC-385` Nr. 7 d), `SPEC-440` Nr. 4 a), `SPEC-236` Nr. 2 | FO-1 |
| `SPEC-461` Nr. 2, `SPEC-460` Nr. 7 c) | DZ-1 |
| `SPEC-460` Nr. 3 c) | SE-1; `TEXT`, `INTEGER`, `DECIMAL` und `LIST`-Attribut: Bestand |
| DoD Unbekanntes Attribut / Belege | UA-1 bis UA-4 / VA-1 bis SE-1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-568](../done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md)
liegt in `done/` (erfüllt); beide ändern
den Hauptquelltext von `blf-engine`. Ebenso liegen
[slice-825](../in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md) und danach
[slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) in `done/`: 825 ändert
`RelationExpressionReads.kt` und legt mit `SPEC-461` Nr. 6 den Ausgang fest, auf dem PF-1 und TA-1 aufsetzen, 774 ändert
Tests der Neuberechnung, die auch dieser Slice ändert. Zwischen 825 und 774 geht
[slice-833](slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md), und nach 774
[slice-837](slice-837-pruefung-nach-dem-letzten-versuch.md). Auch
[slice-835](slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md),
[slice-822](slice-822-pruefung-am-lesbaren-bestand-und-vorhanden-allein-unter-dem-genannten-typ.md) und
[slice-832](../in-progress/slice-832-gespeicherte-form-am-waechter-des-objektports.md)
liegen vorher in `done/`; alle ändern den Hauptquelltext von `blf-engine`, und 832 verlegt die Formbildung vor den
Wächter, an der FO-1 und TA-1 Folge und Fehler von `addRef` belegen. Kein Slice in `in-progress/` ändert den
Hauptquelltext von `blf-engine` (Ort: die Pläne in `in-progress/`).
Das [Planreview](../../../reviews/2026-12-25-slice-568-569-plan-review.md) ist bestanden und eingearbeitet. Der Nutzer
hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-568.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Beleg wird rot und verlangt Hauptcode außerhalb von `Evaluator.kt`,
  `RelationExpressionReads.kt` und `RecordedFieldForms.kt`; er geht in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lücke an einer der Stellen; sie geht als Frage an die
  Spezifikation.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- UA-1 ändert das Ergebnis eines Pfadbilds, das ohne Zieltyp gestellt ist; Fälle anderer Module, die solche Bilder
  stellen, ändern sich mit. — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` — jede Zelle der Matrix in §3 trägt eine Mutation.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
