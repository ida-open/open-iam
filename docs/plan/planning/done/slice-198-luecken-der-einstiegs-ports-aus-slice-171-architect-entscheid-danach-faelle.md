# Slice slice-198: Einstiegsverträge von Freigabeschlüsseln und Betreiberbindungen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0007](../../adr/0007-deploymentunabhaengiges-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-336` · `SPEC-357` · `SPEC-299` Nr. 7 · `SPEC-463` Nr. 6 c)

**Verantwortlich:** Codex (Zweig `slice-198`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Fälle von `AllowlistPort` und `OperatorBindingPort` prüfen Version, Übernahmefehler und
Gleichheit der Eingaben nach den veröffentlichten Verträgen. Die öffentliche Portform bleibt bestehen.

**Herkunft:** `slice-171` §3 (G-171-1, G-171-2, G-171-5 und die Bindungsliste aus G-171-8), Verifikation V-6
und der Entscheid `f2d662f4`. `SPEC-299` Nr. 7 führt die vorhandenen Kennungen `ALW-SC-nn` und `OBP-SC-nn`.

- `SPEC-336` bindet `version = 1` an die erste Übernahme, `version = 0` an den ungespeicherten Anfangsstand,
  kanonisches DER-`SubjectPublicKeyInfo` an Algorithmus und Kurve, die Konfiguration an `INSTALLATION_ID`
  und den fehlgeschlagenen Schreibweg an `PERSISTENCE_UNAVAILABLE`.
- `SPEC-357` bindet fremde Adaptertypen an ihren Vertrag und nennt ausgelieferte Typen und die Form einer
  Quellenbindung mit Netzdienst. Gleichheit der Bindungen ist unabhängig von der Listenreihenfolge. Eine
  entfernte Kennung ohne Stand erscheint beim wirksamen Entfernen. Der fehlgeschlagene Schreibweg meldet
  `PERSISTENCE_UNAVAILABLE` und behält den Stand.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `BusinessLogicRuntime`, `UndeterminedValuePort`, `OWN-ADAPTER-02` und G-196-1/2 übernimmt
  `slice-243`. Der ursprüngliche Schnitt berührte vier Portverträge.
- G-6 von `slice-173` trägt die Übereinstimmung des Aufrufmandanten mit dem in `OperatorBinding`.
- Die produktive Übernahme und Betriebsanbindung der Ports entstehen in `wave-004-kern`. Hier gelten die
  beobachtbaren Fälle und die benannten Grenzen ihres Aufbaus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `ALW-SC` und `OBP-SC` prüfen die beobachtbaren Festlegungen aus §1. Je Zusage färbt mindestens ein
      gezielter Gegenadapter genau die betroffenen Fälle. Der Vertrag nennt die beobachtbaren Eingaben und Ausgänge.
- [x] Die vorhandenen IDs, zugehörigen Teil-Vermerke und Sensorbeschreibung entsprechen dem Vertrag. Eine
      unzugängliche Beobachtung bleibt mit ihrem Träger und ihrem Auslöser belegt.

- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-testing` · `AllowlistScenarios`, `OperatorBindingScenarios` | update | Stand, Fehler, Form und Listenvergleich nach SPEC-336/357 |
| `blf-testing` · Speicheradapter und Gegenproben | update | Isolierte Störung je beobachtbarer Zusage |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Sensor-Bindung und verbleibende Grenzen |
| `stempel/` | update | schreibt der Lauf der betroffenen Einheit |

- `ALW-SC-02/09/10`: Version 0 für den ungespeicherten Anfangsstand, 1 für den ersten
  erfolgreichen Schreibgang, Fortschritt nur bei einer Änderung. Der Fehlschreiber lässt
  schon übernommene Versionen, Stand und Audit intakt. Die erfolgreiche Wiederholung übernimmt
  die ganze beantragte Liste und erfasst die hinzugefügte Schlüsselkennung. Ein optionaler
  Fixture-Aufbau prüft fehlende und ungültige `INSTALLATION_ID` vor der Listenvalidierung.
- `ALW-SC-04/06/07`: echte Ed25519- und P-256-SPKIs in gültigen Listen. Je ein
  Gegenfall trennt DER-Form, Kodierung, Schlüsselalgorithmus und Kurve.
- `OBP-SC-02/04/08/10`: Permutation stabiler Bindungs-IDs, isolierte Fehler an ausgelieferten
  CSV- und Netzquellen, eigene Profile über einen optionalen Fixture-Aufbau. Die SuccessFactors-Übergabe
  prüft die HTTPS-Form mit kleingeschriebenem Host, ohne Portangabe und mit einem Pfadsegment
  für die `companyId`. Alle von derselben wirksamen Kennung benannten Ziele werden entfernt.
  Die Menge entfernter Kennungen des Audit-Ereignisses enthält genau diese Kennung.
  Fehlgeschlagenes Schreiben lässt Stand und Ansprüche intakt. `OBP-SC-11` hält die
  neutrale Mandantenabweisung aus `slice-173`.
- `make contract-test` prüft die positiven Speicherläufe und die genauen Treffermengen der
  Gegenadapter. Die produktive Initialisierung und Registrierung sind beim Anschluss in
  `wave-004-kern` zu prüfen.

**Gelesen wurden:** `SPEC-354` zur Installationskennung, `SPEC-358` zu den Adapterkennungen und
`SPEC-506` zur Bindung von SuccessFactors.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Entscheid `f2d662f4` auf `main`, `slice-171` und `slice-173` in
`done/`. Kein weiterer Lauf ändert dieselben Testkit-Dateien. Der Slice geht `slice-147` voraus.

**Rückführungen — vorab benennen:**

- `in-progress` → `next`: Die Arbeit erfordert einen dritten Portvertrag.
- `in-progress` → `open`: Eine in §1 festgehaltene Entscheidung geht erneut auf.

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

- Der ungespeicherte Anfangsstand und die erste Übernahme sind am getrennten Zustand mit Version 0 und 1
  geprüft — **Ausgang:** entfallen.
- Fehler, Wiederholung und bindungsbezogene Zielmenge sind über Port und Fixture sichtbar. Der produktive
  Übernahmepfad nach Schreibfehler und bei konkurrierender Änderung, die Registrierung und tatsächliche
  Quellen- oder Zielläufe gehören zur Kernwelle — **Ausgang:** weiter offen für diese Produktnachweise.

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

- **Was hat funktioniert:** Die Fälle prüfen Versionen, kanonische Ed25519- und P-256-Schlüssel sowie den
  Vorrang bei fehlender Installationskennung. Der Speicherfehler erhält den alten Stand. Die Wiederholung prüft
  die tatsächlich übernommene Liste mit ihrem Audit. Beim Entfernen einer Bindung beobachtet die Fixture
  alle zugehörigen Ziele und genau ein Ereignis mit der erwarteten Menge entfernter Kennungen.
- **Was ging anders als geplant:** Die Nachschauen ergänzten den erfolgreichen Wiederholstand, Zielmengen mit mehreren
  Zielen je Kennung und die HTTPS-Form der SuccessFactors-URI.
  Der Gegenadapter lässt gezielt eine leere Portangabe passieren.
  Das Audit-Orakel prüft eine Menge.
- **Belege:** `make gates` hatte auf `038cb368` Exit 0 und 556 grüne Vertragsfälle.
  Das BLF-Testkit führte je 4170 Tests auf JDK 21 und 25. Die drei Durchstiche hatten auf demselben Stand
  Exit 0 mit 73, 13 und einem Test.
  [Review](../../../reviews/2026-12-08-slice-198-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-198-code-review-r2.md) ·
  [Zweite Nachschau](../../../reviews/2026-12-08-slice-198-code-review-r3.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-198-verifikation.md).
- **Steering-Loop-Eintrag:** Der Erfolgsweg nach einem Schreibfehler prüft den fachlichen Stand, dessen Version
  und das Audit zusammen. Wenn eine Kennung mehrere Ziele adressiert, stellt die Gegenprobe mehrere Ziele her.
- **Beobachtungs-Register:** Beleg in `BEO-ALL/pruefumfang-kleiner-als-die-zusage` zur beobachteten Übernahme und
  wirksamen Zielmenge.
- **Folge-Slices:** `slice-243` trägt die Verträge von Runtime und unbestimmten Werten. Installation, Übernahme
  und Betriebsbindung der Allowlist und Operatorbindungen gehören zu `wave-004-kern`.
- **Risiken aus §6:** Die Fälle dokumentieren Registrierung, Produktwirkung nach entferntem Ziel und die
  konkurrierende produktive Übernahme als Grenzen der Fixture.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Lücken von
`slice-171` stehen hier, nicht als „Architect-Frage, Träger offen“; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
