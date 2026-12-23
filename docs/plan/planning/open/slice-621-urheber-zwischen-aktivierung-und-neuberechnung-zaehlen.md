# Slice slice-621: Urheber einer Aktivierung bei der ersten Berechnung zählen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ·
[ADR-0128](../../adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) ·
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 8 b), Nr. 9 a) (1) (Regel als Beitrag) · `SPEC-402` Nr. 7 c) (2) und e) ·
`SPEC-004` j) · `POL-E2E-062` (a) bis (e), (g), (h), (j) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Wer eine Regel aktiviert, zählt bei ihrer ersten Berechnung an einem Objekt als Urheber, gleich welcher
Auftrag sie rechnet. Danach zählt er nicht mehr.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`): Eine Person verschafft sich ein Recht, weil die Berechnung, die es
begründet, sie nicht als Urheberin kennt. P aktiviert allein als Person eine Regel zu eigenen Gunsten. Bevor der
Auftrag der Aktivierung läuft, ändert C eine Eingabe. Cs Auftrag rechnet schon mit der neuen Regel und kennt P nicht;
der Auftrag der Aktivierung ergibt danach denselben Wert und prüft nichts mehr.

**Stand 2026-12-23, neu gefasst** nach der angenommenen
[ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md). Die frühere Lücke 1 ist keine. Dass das
Ergebnis bei früheren geprüften Änderungen vom Zeitpunkt abhängt, trägt
[slice-624](slice-624-ergebnis-nach-einer-aktivierung-unabhaengig-vom-zeitpunkt.md).

**Zuerst belegen:** Zelle A1 läuft auf dem Ausgangsstand, bevor Hauptcode geändert wird; §7 nennt Commit und
Ergebnis.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung des Vorrangs beim Rückschreiben und kein Warten eines Auftrags auf einen anderen —
  [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) Nr. 3.
- Keine Teilfälle mit Bestätigen (`POL-E2E-062` (f), (i), in (j) der Lauf mit Bestätigen) und kein Berechnungsstand
  beim Bestätigen — [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).
- Keine Ausnahme für zwei unterzeichnende Personen —
  [slice-356](slice-356-ausnahme-aus-aktivierung-und-zielfreigabe-an-die-personenbedingung-binden.md) bindet sie;
  hier wird belegt, dass sie im fremden Auftrag gilt.
- Keine Unabhängigkeit vom Zeitpunkt —
  [slice-624](slice-624-ergebnis-nach-einer-aktivierung-unabhaengig-vom-zeitpunkt.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Erste Berechnung:** Rechnet ein beliebiger Auftrag eine neue oder geänderte Regel an einem Objekt erstmals,
      ist sie Beitrag mit den Urhebern ihrer jüngsten passenden Aktivierung, in Prüfung, Vermerk und Urhebermenge,
      auch bei einem selbst berechneten Attribut.
- [ ] **Später eingehender Zwischenwert:** Geht danach ein berechneter Zwischenwert ein, der eine Änderung von vor
      der Aktivierung nennt, ist die Regel noch einmal Beitrag. Sonst zählt die Aktivierung nicht mehr.
- [ ] **Nachweis:** `POL-E2E-062` (a) bis (e), (g), (h) und (j) ohne den Lauf mit Bestätigen bestehen; (a), (b) und
      (g) auch in `make e2e-embedded`.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationInputs.kt` | update | Regel als Beitrag bestimmen |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationPriority.kt`, `RecalculationPreparation.kt` | update | Berechnungsstand je Attribut und passende Aktivierung lesen, unter der Sperre |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRightCheck.kt`, `ObjectWriteBack.kt` | update | Prüfung und Urhebermenge |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/MutationReadView.kt`, `ProcessStepEvaluation.kt` | update | Urheber der Regel eines selbst berechneten Attributs |
| `blf/core/blf-engine/src/test/` (`RecalculationRightCheckTest.kt`), `blf/testing/blf-testing/src/test/` (`RuleActivationWorkTest.kt`, `RecalculationWorkFixture.kt`, `RecalculationAuthorsTest.kt`) | update | Zellen |
| `referenzanwendung/src/durchstich/` (`RuleActivationPostgresTest.kt`, `RuleActivationProcessTest.kt`) | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| A1 | `POL-E2E-062` (a), Auftrag aus der Änderung zuerst; Auftrag der Aktivierung zuerst; er steht in `QUARANTINED` | unbestimmt, kein Recht für P | Urheber der Aktivierung zählen allein in ihrem Auftrag | U |
| R1 | Wahl der Aktivierung: jüngste desselben Pakets, die das Attribut nennt; `sequence` nicht über der des gepinnten Stands | deren Urheber und `revision` | je eine: jüngste des Pakets ohne Blick auf das Attribut (d); anderes Paket; höhere `sequence` | U |
| R2 | Erstmals: Berechnungsstand fehlt; liegt darunter; gleich; darüber | Beitrag; Beitrag; keiner; keiner | je Vergleich eine; zählt bis zum Ende des Auftrags der Aktivierung (e) | U |
| R3 | Objekt nach der Aktivierung angelegt, mit und ohne Erhöhung des Rechtezählers; vor ihr angelegt (c) | kein Beitrag, zweimal; Beitrag | jedes Objekt des Typs; allein eine höhere `revision` | U |
| R4 | Aktivierungsauftrag ohne die neuen Felder | zählt für jedes berechnete Attribut des Typs mit 0 | fehlende Felder heißen „kein Attribut“ | U |
| R5 | Zwei Personen haben unterschrieben (b); dazu eine einzelne geprüfte frühere Änderung | geschrieben, in jeder Reihenfolge | `onlyBy` geht beim Vereinigen verloren | U |
| R6 | P aktiviert mit einem zweiten Principal derselben Person; als Ersteller; als Freigebender | unbestimmt | Principal statt Person; allein der Aktivierende | U |
| M1 | Ergebnis der ersten Berechnung geschrieben; gleich geblieben; unbestimmt; nach dem Vorrang ausgelassen | Regel in der Urhebermenge, dreimal; nicht beim ausgelassenen | Urheber der Regel fehlen in der Urhebermenge (g) | U |
| M2 | Prozess liest Y; eine Sicht berechnet Y selbst (g) | Zuweisung `OWN_ADVANTAGE_REJECTED` | fehlen beim selbst berechneten Attribut | U |
| N1 | Eintrag eines berechneten Attributs mit niedrigerer `revision` geht nach der ersten Berechnung ein, unmittelbar und über ein weiteres (h) | Regel ist noch einmal Beitrag | zählt allein bei der ersten Berechnung; allein unmittelbar gelesener Eintrag | U |
| N2 | wie N1 mit gleicher und höherer `revision`; Eintrag eines nicht berechneten Attributs | kein Beitrag | jeder Eintrag zählt | U |
| Q1 | Anderes Attribut W desselben Auftrags gibt P ein Recht (j); danach schreibt T E3 neu | W für alle unbestimmt, in beiden Reihenfolgen; danach bestimmt | Urheber der Regel zählen allein für ihr eigenes Attribut | U |
| S1 | Aktivierung wird zwischen Vorbereitung und Abschluss festgeschrieben | Konflikt und neue Vorbereitung, kein Urheber fehlt | Lesung vor der Sperre | U, I |
| Z1 | `POL-E2E-062` (a) bis (e), (g), (h), (j) ohne Bestätigen, je mit ihrer genannten roten Mutation | wie dort | wie dort, je Teilfall | U |
| D1 | `POL-E2E-062` (a), (b) und (g) über Befehl, Aktivierung und Worker mit erzwungener Reihenfolge | wie dort | wie Z1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Nr. 9 a) (1) Regel: Beitrag bei jedem Auftrag, wenn die Berechnung sie an diesem Objekt erstmals rechnet | A1, R2 |
| Ihr Aktivierungsauftrag ist der jüngste desselben Pakets, der das Attribut nennt, mit `sequence` nicht über dem gepinnten Stand | R1 |
| Nicht an einem Objekt, dessen Eintrag der Anlage keine niedrigere `revision` hat | R3 |
| Danach Beitrag, wenn der Eintrag eines berechneten Attributs mit niedrigerer `revision` eingeht | N1, N2 |
| Fehlen die Felder, gelten jedes berechnete Attribut des Typs und 0 | R4 |
| Nr. 8 b): Urheber jeder Regel, die ein Beitrag ist, zählen in der Prüfung | A1, Q1 |
| `SPEC-402` Nr. 7 c) (2): ihre Urheber in der Urhebermenge, auch bei gleichem Ergebnis und `UndeterminedValue` | M1 |
| `SPEC-402` Nr. 7 e): Urheber der Regel eines selbst berechneten Attributs | M2 |
| `SPEC-004` j): Berechnungsstand für gesicherte und gesetzte Werte | R2; Ausnahme: ein zurückgehaltenes Ergebnis, §6 |
| [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) Nr. 3: Ausnahme für zwei Personen, kein Warten | R5; A1 mit `QUARANTINED` |
| [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md), Fitness Function a) bis e), g), h), j) | Z1, D1; f), i) und j) mit Bestätigen: [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) |
| [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md), offene Grenze | Ausnahme: [slice-624](slice-624-ergebnis-nach-einer-aktivierung-unabhaengig-vom-zeitpunkt.md) |
| DoD Erste Berechnung / Später eingehender Zwischenwert / Nachweis | A1, R1 bis R6, M1, M2, Q1, S1 / N1, N2 / Z1, D1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-619](slice-619-ereignis-des-zurueckschreibens-mit-den-ursachen-des-auftrags.md) liegt in `done/`, die
angenommene [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) liegt mit ihrem Wortlaut auf
`main`, und kein Slice in `in-progress/` nennt in §3 `RecalculationRightCheck.kt`, `ObjectWriteBack.kt` oder
`ProcessStepEvaluation.kt`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-457](slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md),
[slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) und
[slice-624](slice-624-ergebnis-nach-einer-aktivierung-unabhaengig-vom-zeitpunkt.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das selbst berechnete Attribut (M2, `POL-E2E-062` (g)) geht in einen eigenen
  Slice; die Lücke dort bleibt bis dahin, wie sie auf `main` ist.
- `in-progress` → `open` (blockiert): A1 zeigt einen anderen Ablauf, als
  [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) voraussetzt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Mehr Werte bleiben nach einer Aktivierung durch eine Person unbestimmt, auch für Unbeteiligte (Q1);
  [ADR-0165](../../adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) nimmt das hin — **Ausgang:** bei der
  Closure.
- `SPEC-004` j) sagt nicht ausdrücklich, ob ein zurückgehaltenes Ergebnis den Berechnungsstand festhält. Der Code tut
  es ([slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md),
  W13 und W14). Für die Regel als Beitrag ist beides gleich, denn gleiche Stelle und `revision` werden vereinigt. Die
  Klarstellung geht an den Architect und hält den Start nicht auf — **Ausgang:** bei der Closure.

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

Entsteht bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-engine`, dessen
Tests, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle R3).

Alle berührten Sub-Areas GF.
