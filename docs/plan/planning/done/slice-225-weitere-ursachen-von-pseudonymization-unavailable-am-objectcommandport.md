# Slice slice-225: Weitere Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md);
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-236` Nr. 5, 7 und 8 · `SPEC-246` · `SPEC-237` Nr. 4 · `SPEC-242`
(`PSEUDO-E2E-011`) · `SPEC-443` Nr. 3 bis 5

**Verantwortlich:** Codex (Zweig `slice-225`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Herkunft:** `slice-218`, §3 „Benannt statt gebaut“, Review- und Verifikationsbericht von `slice-218` (F-3, V-1, V-3).

**Ziel:** Die Ursachen von `PSEUDONYMIZATION_UNAVAILABLE` am `ObjectCommandPort`, die `slice-218` benannt statt gebaut
hat, haben Fälle: der Ausfall eines Aufrufs von Provider oder Tresor (`PSEUDO-E2E-011`, erste Hälfte; `SPEC-236` Nr. 5
und Nr. 8), der Vorrang der Siegelzeile (`SPEC-236` Nr. 7 a): neuer Schlüssel aktiv, Abgleich noch nicht gelaufen, und
die Wiederverwendung eines Tokens ohne aktiven `VAULT`-Schlüssel, die die Spezifikation ausdrücklich mit
`UNAVAILABLE` entscheidet), die zurückgerollte Siegelung (`SPEC-246`), der zweimal doppelte Suchschlüssel
(`SPEC-237` Nr. 4) und die Wiederholung mit vernichtetem `MAC`-Schlüssel der Aufzeichnung (`SPEC-443` Nr. 3). Es fehlt
ein Double, das eine Siegelzeile führt, Aufrufe von Provider und Tresor scheitern lässt und Eindeutigkeit der
Suchschlüssel oder Regeln als Aufbau kennt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Entscheidung von `G-218-1` bis `G-218-4` (Verfügbarkeit nach `SPEC-236` Nr. 5, Reihenfolge nach `SPEC-440`
  Nr. 5 c)) — Spezifikation und Architect, `slice-169`; dieser Slice ändert keine Stelle der Spezifikation.
- Der Tresoreintrag, das Ereignis und das Log von `PSEUDO-E2E-011` — am Port nicht sichtbar; Prüfung am Kern und
  Szenarien mit dem Tresor, `wave-004-kern` (Audit und Outbox wie in `slice-170` §1).
- Die Zahl 2^32 selbst — der Provider zählt (`SPEC-246`), das Framework zählt nicht; die Fälle prüfen am Rest.
- Umsetzung von Siegelung und Schlüsselbestand im Kern — `wave-004-kern`; hier Fälle gegen Testdoubles.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Fixture und das Double von `ObjectPortFixture` und `MemoryObjectPseudonyms` führen eine Siegelzeile
      (Schlüssel der Zeile), lassen einen Aufruf von Provider oder Tresor scheitern und kennen Eindeutigkeit der
      Suchschlüssel und das Zurückrollen einer Siegelung als Aufbau.
- [x] Je Ursache ein Fall mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Wirkung am Objekt, rot gegen ein Double mit
      Verletzung (Katalog `ObjectPortDefect`): Ausfall von Provider und Tresor, Vorrang der Siegelzeile (auch
      Wiederverwendung ohne aktiven `VAULT`-Schlüssel), zurückgerollte Siegelung, zweimal doppelter Suchschlüssel.
- [x] Die Wiederholung mit vernichtetem `MAC`-Schlüssel der Aufzeichnung hat einen Fall (`SPEC-443` Nr. 3), und der
      Teil-Vermerk von `OCP-SC-17` bis `-19` nennt, was nach diesem Slice noch fehlt.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/main` (`ObjectPseudonymFixture`, `ObjectPseudonymScenarios`, `ObjectPseudonymSupport`, `ObjectPseudonymFailureScenarios`) | update | Additive Fehler- und Konfliktsteuerung, Portfälle und Grenzen der Abdeckung |
| `blf/testing/blf-testing/src/test` (`MemoryObjectPseudonyms`, `MemoryObjectVault`, `MemoryObjectCommands`, `ObjectWorld`, `ObjectPortDefect`, `ObjectPortMemoryContracts`, `ObjectPortViolationTest`) | update | Siegelzeile und Tresor teilen eine Speichertransaktion, Providerbudget bleibt außerhalb. Das Command-Ledger speichert die MAC-ID und den maskierten Vergleichsinhalt. |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Die neu gebundenen Fälle und die Grenze des Speicherbelegs |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

| Fall | Eingriff und Orakel |
|---|---|
| OCP-SC-20 | Ein Fehler am MAC-Aufruf bei verwendbaren Schlüsseln endet neutral. Die Wiederholung derselben Befehle nach Wiederherstellung gelingt. |
| OCP-SC-21 | Ausfälle von `find`, `insert` sowie `addRef` bei unveränderter Fortführung enden neutral. Bei Fortführung bleibt der aktive MAC nutzbar und VAULT deaktiviert. |
| OCP-SC-22 | Eine bekannte Zeile geht vor einem allein beim Provider aktivierten neueren Schlüssel. Nach Abgleich gelingen Neuanlage und Wiederverwendung des bekannten Tokens. Eine erfasst beendete Zeile hält die Mutation an. Die optionale Fixture beobachtet bei beiden Zeilenfehlern, dass der Port vor der Tresorsuche abweist. |
| OCP-SC-23 | Neu genannter bekannter TOKENIZED-Klartext braucht den aktiven VAULT. Ohne VAULT gelingen deterministische Werte und unveränderte Tokenfortführung bei verwendbarem MAC. |
| OCP-SC-24 | Ein fehlgeschlagenes Einfügen rollt den ersten Zeileneintrag zurück. Das verbrauchte Seal-Budget fehlt auch danach. |
| OCP-SC-25 | Ein doppelter Suchschlüssel führt beim erneuten Versuch zum bekannten Gewinner. Zwei Fehler enden ohne Mutation. |
| OCP-SC-26 | Ein lesbarer früherer MAC lässt Replay zu. Nach seiner Vernichtung bleibt die gespeicherte Antwort unerreichbar. Ein neuer Befehl nutzt den aktiven MAC. |

Gelesen wurden auch `SPEC-235` Nr. 3 und 4, `SPEC-240` Nr. 1 und `SPEC-440` Nr. 5.

Fehler liefern `PSEUDONYMIZATION_UNAVAILABLE` ohne Klartext in der Antwort. Anlagen, Objektversion samt
Eigenschaften und neue Relationen bleiben bei einem Fehler unverändert. Die Ausfallfälle von Provider und Tresor
unterdrücken auch die interne Meldung der Adapterausnahme. Gezielte Gegenproben stellen den
Katalogbefund je Zusage fest. Der Produktbeleg für persistierte Transaktion, Sperren, Ereignis und Log bleibt
bei `PSEUDO-E2E-011` in `wave-004-kern`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-218` liegt in `done/`, `slice-169` hat `G-218-1` bis `G-218-4`
entschieden (die Spezifikation auf `main` trägt sie), und kein Slice, der dieselben Dateien in `blf-testing` ändert,
liegt in `in-progress/` (`slice-216` bis `slice-219` und `slice-176` laufen nacheinander).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Siegelzeile und Ausfälle verlangen je einen Umbau des
  Doubles; der Slice teilt sich dann nach Ursache.
- `in-progress` → `open` (blockiert — Carveout?): `SPEC-236` Nr. 5, Nr. 7 oder Nr. 8 ändert sich vor dem Start.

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

- Die optionale Fixture beobachtet die zurückgerollte Siegelzeile, das verbrauchte Providerbudget und die
  zweite Kollision eines Suchschlüssels — **Ausgang:** entfallen für die Situationen im Testdouble.
  Der produktive Nachweis bleibt in der Roadmap-Zeile zu `wave-004-kern`.
- Die Festlegung zu G-218-4 steht in der Spezifikation. Die neuen Fälle ergänzen die zugänglichen
  Fehlerwege von `ObjectCommandPort` — **Ausgang:** entfallen.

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

- **Was hat funktioniert:** Die sieben neuen Fälle trennen Provider- und Tresorfehler, die maßgebliche Siegelzeile,
  Tokenfortführung, zurückgerollte Zeilenablage, zweimalige Kollision und die Wiederholung mit vernichtetem MAC.
  Das Providerbudget bleibt nach einem Transaktionsabbruch verbraucht. Nach Wiederherstellung gelingt dieselbe
  Mutation.
- **Was ging anders als geplant:** Die Nachschau verfolgte den ersten Tresorzugriff und die tatsächlich von Provider
  oder Tresor gelieferte Diagnose. Die Gegenproben ändern nur die Reihenfolge oder die ausgegebene Meldung.
  Die Nachschau hält F-5 als LOW zur Länge eines Konstruktoraufrufs fest.
- **Belege:** `make gates` hatte auf `038cb368` Exit 0 und 556 grüne Vertragsfälle.
  Das BLF-Testkit führte je 4170 Tests auf JDK 21 und 25. Die drei Durchstiche hatten auf demselben Stand
  Exit 0 mit 73, 13 und einem Test.
  [Review](../../../reviews/2026-12-08-slice-225-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-225-code-review-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-225-verifikation.md).
- **Steering-Loop-Eintrag:** Ein Fehlercode belegt keine Reihenfolge. Die Abweisung beobachtet den Zähler an der
  Grenze vor dem ersten Tresorzugriff, die erfolgreiche Kontrolle erhöht ihn. Eine markierte fremde Diagnose prüft
  die Neutralität unabhängig vom Fehlercode.
- **Beobachtungs-Register:** Beleg in `BEO-ALL/pruefumfang-kleiner-als-die-zusage` für die Zugriffsschranke und
  die Übernahme fremder Fehlertexte.
- **Folge-Slices:** Die Roadmap-Zeile zu `wave-004-kern` führt `PSEUDO-E2E-011` beim Bau der produktiven
  Pseudonymisierung. Der Nachweis erfasst Objekt, Tresor, Outbox, Antwort und Log bis zur erfolgreichen
  Wiederholung nach Wiederherstellung.
- **Risiken aus §6:** Produktive Speicherung und Nebenwirkungen prüft der Framework-Durchstich der Kernwelle.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke, die der Lauf findet, bekommt einen Träger als Datei; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Sicherung ein
Fall, der unter ihrem Bruch rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
