# Slice slice-619: Folgen des Zurückschreibens mit den Urhebern der geänderten Attribute

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md) ·
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md) ·
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ·
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Berührte Spec-Stellen:** `SPEC-386` Nr. 8 d) und e) · `SPEC-402` Nr. 7 c) (2) und Nr. 9 c) · `SPEC-441` Nr. 4 f)
(3) · `POL-E2E-060` — gelesen, nicht geändert.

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

**Ziel:** Schreibt eine Berechnung Werte zurück, tragen Ereignis, Folgeaufträge und Versionsherkunft genau die
Urheber der Attribute, die sich geändert haben. Unbeteiligte halten keine Folge mehr auf.

**Stand 2026-12-23, neu gefasst:** Die frühere Zusage „allein die Ursachen des Auftrags“ gilt nicht mehr.
[ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md) Nr. 1 legt fest: je geändertem Attribut die
Urheber seiner Beiträge. Damit sind die früheren Fragen 1 und 2 beantwortet.

**Heute:** `RecalculationRunner.writeCompared` gibt die vereinigten Urheber der Prüfung weiter, samt fremden
Vermerken und `checked`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an der Prüfung und ihren Urhebern — [slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md)
  hat sie gebaut.
- Keine Änderung an der Urhebermenge des Attributs — sie hat eine eigene Regel (`SPEC-402` Nr. 7 c) (2)).
- Keine Ereignisse aus Prozessbefehlen — ihre Urheber folgen der Wirkung
  ([ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)).
- Keine Korrektur schon geschriebener Ereignisse — es gibt noch kein Release, und mehr Urheber machen eine Prüfung
  strenger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Ereignis und Versionsherkunft:** Sie nennen die Urheber der Beiträge jedes geänderten Attributs, bei
      entstehendem oder endendem Vermerk alle seine Beiträge, und sonst niemanden.
- [ ] **Folgen:** Folgeaufträge tragen die Urheber des Ereignisses, der offene Eintrag eines Attributs allein dessen
      Urheber. Das Zurückschreiben setzt kein `checked`.
- [ ] **Nachweis:** `POL-E2E-060` (a) bis (e) besteht, (a) und (c) auch in `make e2e-embedded`.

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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/RecalculationRunner.kt`, `RecalculationRightCheck.kt` | update | Urheber je geändertem Attribut statt der vereinigten Menge der Prüfung |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectWriteBack.kt`, `EngineObjectWriter.kt` | update | Ereignis, Eintrag, Folgeauftrag und Versionsherkunft getrennt versorgen |
| `blf/core/blf-engine/src/test/` (`ObjectWriteBackTest.kt`, `RecalculationRightCheckTest.kt`), `blf/testing/blf-testing/src/test/` (`RecalculationAuthorsTest.kt`) | update | Zellen |
| `referenzanwendung/src/durchstich/` (`ModelRecalculationPostgresTest.kt`, `RuleActivationProcessTest.kt`) | update | Zelle D1 |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, I `make integration-test`, D `make e2e-embedded`). A ist das
berechnete Attribut, E1 bis E3 sind seine Eingaben; U und V sind handelnde, C und D unbeteiligte Personen.

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| E1 | Auftrag von V, offener Eintrag von W an einer gelesenen Eingabe, Wert ändert sich | Ereignis und Versionsherkunft nennen V und W | Ereignis allein mit den Ursachen des Auftrags | U |
| E2 | Auftrag rechnet X1 und Y1, X1 bleibt gleich, `unknown` allein an X1 | Ereignis ohne `unknown` | Einträge aller Eingaben der Berechnung | U |
| E3 | Vermerk entsteht; endet; besteht fort; wird ergänzt und bleibt | alle Beiträge; alle nicht abgelösten; keiner; keiner | je eine: Beiträge des endenden Vermerks fehlen; Beiträge jedes Vermerks | U |
| E4 | Zwei geänderte Attribute mit verschiedenen Urhebern | Ereignis vereinigt; je Eintrag allein die eigenen | Einträge mit der Menge des Ereignisses | U |
| E5 | Guard gebunden; kein Guard; `unknown` und `onlyBy` am Beitrag | gleiches Ereignis; Angaben unverändert | nur ein Weg wird geändert; Eintrag neu gebildet | U |
| E6 | Prüfung nennt einen Urheber als geprüft | kein `checked` in Ereignis, Eintrag und Versionsherkunft | das Zurückschreiben setzt `checked` | U |
| E7 | Gemeinsame Prüfung weist ab, an einem anderen Attribut steht ein Vermerk von C | Ereignis nennt C nicht | Urheber aller Vermerke im Ereignis ([slice-582](../in-progress/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), V-5) | U |
| E8 | Wert gleich, Urhebermenge wächst | kein Ereignis; Urhebermenge vereinigt | Ereignis bei jeder Bestätigung | U |
| K1 | X fließt in Y, offener Eintrag von B an einer Eingabe von X, Y gibt B ein Recht | Y unbestimmt, B steht am Eintrag zu X | Folgeauftrag ohne B | U |
| Z1 | `POL-E2E-060` (a) bis (e), je mit ihrer genannten roten Mutation | wie dort | wie dort, je Teilfall | U |
| D1 | `POL-E2E-060` (a) und (c) gegen PostgreSQL, Ereignis aus der Outbox gelesen | wie dort | wie Z1 | D |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| Nr. 8 d) Satz 1: Ereignis, Folgeaufträge und Versionsherkunft je geändertem Attribut mit den Urhebern seiner Beiträge | E1, E4, K1 |
| Satz 1: entsteht oder endet der Vermerk, alle Beiträge | E3 |
| Satz 2: gleich gebliebenes Attribut trägt nichts bei | E2, E8 |
| Satz 3: offener Eintrag allein mit den Urhebern seines Attributs | E4 |
| Satz 4: nicht die Urhebermengen der Eingangsstände, entfernte Beiträge und fortbestehende Vermerke | E3, E7, Z1 (d) |
| Satz 5: Ereignisse aus Prozessbefehlen und `EMIT_EVENT` | Ausnahme: gebaut mit [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) |
| `SPEC-402` Nr. 9 c): `checked` allein durch Befehl oder Lauf | E6, Z1 (e) |
| `SPEC-441` Nr. 4 f) (3): Der Kern übergibt beim Zurückschreiben die Menge des Ereignisses | E1 |
| [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md), Fitness Function `POL-E2E-060` a) bis d); Trigger: Ein Prozess liest ein Attribut ohne dessen Urhebermenge | Z1; der Trigger ist nicht eingetreten, [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ist gebaut |
| DoD Ereignis / Folgen / Nachweis | E1 bis E3, E5, E7, E8 / E4, E6, K1 / Z1, D1 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet,
[slice-628](slice-628-vermerk-beenden-und-beitraege-abloesen.md) und
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegen in `done/`, und
kein Slice in `in-progress/` nennt in §3 `RecalculationRunner.kt`, `RecalculationRightCheck.kt` oder
`ObjectWriteBack.kt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Versionsherkunft verlangt eine eigene Änderung am Port `ObjectStore`; sie
  geht in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Prozess liest ein Attribut, ohne dass dessen Urhebermenge in seine Wirkung
  eingeht (Trigger aus [ADR-0166](../../adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md)).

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

- Ein zu enges Ereignis schwächt die Prüfung auf eigene Vorteile in Prozessen; K1 und Z1 (a), (c) halten das —
  **Ausgang:** bei der Closure.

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
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` (Zelle E5).

Alle berührten Sub-Areas GF.
