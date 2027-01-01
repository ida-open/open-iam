# Slice slice-831: Beziehungen trotz beschädigtem Regelpaket entfernen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant). Der Slice folgt auf
[slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) und geht den Entzügen dieser Welle voraus.
`wave-004-kern` kann ihn nicht tragen: slice-705 beginnt erst nach deren Abschluss.

**Bezug:** [LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) b) und e) ·
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) f) und g) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete). Die ADR zu dieser
Ausnahme gibt es noch nicht (§4).

**Berührte Spec-Stellen:** `SPEC-041` i) · `SPEC-124` · `SPEC-440` Nr. 5 und Nr. 6 · `SPEC-004` · `SPEC-388`. Die Texte
ändert der Architect vor dem Start; der Slice baut sie.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Entfernt das System eine Beziehung, weil ein Recht endet, gelingt das auch dann, wenn ein aktives Regelpaket
des Mandanten nicht lädt. Was das Paket danach noch zu prüfen oder zu berechnen hat, bleibt geschuldet und wird
nachgeholt, sobald ein ladbarer Stand aktiv ist.

**Heutiges Verhalten** (am Code gelesen; ohne neuen Lauf am Stand nach slice-642): `RuleStands.active` lädt jeden
aktiven Stand des Mandanten. Lädt einer nicht, endet der Aufruf mit `RULE_SNAPSHOT_UNAVAILABLE` oder
`RULE_PACKAGE_INTEGRITY_FAILED`, auch wenn das Paket keine Regel zu dieser Beziehung hat. Beim Entfernen laden drei
Stellen die Stände: `ObjectMutationRights`, `ObjectValidations` und `RecalculationScheduler.relationChanged`. Betroffen
ist eine Instanz, die den Stand noch nicht geladen hat, etwa nach einem Neustart. Ein Prozess, der eine Beziehung
entfernen soll, zählt dabei Versuche, endet `FAILED`, und der Entzug bleibt aus. Es entsteht kein zusätzliches Recht;
ein bestehendes bleibt länger, als es darf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Entfernen durch einen Aufrufer über den Objektport — Umfang nach der Entscheidung des Nutzers vom 2027-01-01 ist
  allein der Entzug durch das System. Ein Aufrufer erhält den Fehler und kann wiederholen.
- Anlegen und Ändern — sie können ein Recht erweitern; ohne ladbare Regeln bleiben sie abgewiesen.
- Das Ersetzen des beschädigten Stands —
  [slice-829](../in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md).
- Das Warten eines Schritts bei der Frage nach berechneten Eingängen —
  [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) hat es gebaut.
- Die Entzüge selbst — Fristende, Widerruf, Rezertifizierung und Austritt bauen die Slices in §4.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Entzug:** Ein Entzug durch das System entfernt die Beziehung und schreibt Audit und Ereignis, auch wenn ein
      aktiver Stand nicht lädt (EB-1 bis EB-3).
- [ ] **Nachholen:** Ausgelassene Prüfung und Neuberechnung sind dauerhaft vermerkt, im Betrieb sichtbar und laufen,
      sobald ein ladbarer Stand aktiv ist (EB-4, EB-5).

### Abnahme- und Closure-Pflichten

- [ ] §3 trägt je Satz der angenommenen Spezifikation und je Zeile der Fitness Function der ADR eine Zelle mit Teststufe
      und roter Mutation.
- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), und jede Zelle wird unter ihrer Mutation rot;
      die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die ersten beiden Zeilen gehen dem Bau voraus.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/` | create, vor dem Start | Wann ein Entzug ohne geladene Regeln gelingt und was geschuldet bleibt |
| `spec/specification.md` (Stellen im Kopf) | update, vor dem Start | Ausgang je Ladestelle, Kennzeichen des Entzugs durch das System, Vermerk und Nachholen |
| `blf/core/blf-engine/src/main/` (`RuleStands.kt`, `ObjectMutationRights.kt`, `ObjectValidations.kt`, `RecalculationScheduler.kt`) | update | die drei Ladestellen beim Entfernen |
| `blf/core/blf-engine/src/main/` (`ObjectProcessRelationCommands.kt`, `EngineObjectWriter.kt`) | update | Wege, auf denen das System Beziehungen entfernt |
| Testquellen von `blf-engine` und `blf-testing` | create, update | EB-1 bis EB-7 |
| `referenzanwendung/src/durchstich/` (eigene Klasse) | create | EB-1 nach einem Neustart gegen PostgreSQL |
| `docs/user/regelpakete.md` | update | Folge eines nicht ladbaren Pakets für Entzüge |
| `harness/README.md`, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Zeilen der geänderten Targets, Matrix und Stempel aus den Läufen |

**Vorab zu klären** (Architect):

1. Woran der Kern einen Entzug durch das System erkennt, ohne dass ein Aufrufer sich darauf berufen kann.
2. Was an die Stelle der Prüfungen tritt, die das nicht ladbare Paket verlangt, und wie Urheber und Neuberechnung
   dauerhaft geschuldet bleiben.
3. Ob ein Entzug, dessen Prüfung ein anderes, ladbares Paket abweist, weiter abgewiesen wird.

**Zellen** (vorläufig; der Zustandsraum ist Auslöser mal Zustand des Pakets mal Bezug seiner Regeln, endgültig nach der
Spezifikation):

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| EB-1 | Instanz ohne geladene Stände; ein aktives Paket lädt nicht, a) mit, b) ohne Regel zur Beziehung; das System entfernt sie | entfernt, auditiert, Ereignis geschrieben | je Ladestelle: Fehler beendet den Entzug | Unit, E2E |
| EB-2 | wie EB-1, Prozessschritt `DELETE_RELATION` mit Höchstzahl 1 | Schritt gelingt, Beziehung genau einmal entfernt | Instanz endet `FAILED` | Unit |
| EB-3 | wie EB-1, je `RULE_SNAPSHOT_UNAVAILABLE` und `RULE_PACKAGE_INTEGRITY_FAILED` | gleich; das Ereignis der Ladeabweisung entsteht nach `SPEC-041` i) | nur ein Code behandelt | Unit |
| EB-4 | nach EB-1 a) wird ein ladbarer Stand aktiv | geschuldete Neuberechnung läuft einmal; Werte wie ohne Störung | nichts vermerkt | Unit |
| EB-5 | das Paket bleibt unladbar | Vermerk bleibt, Metrik oder Logeintrag nennt ihn | Auslassen ohne Spur | Unit |
| EB-6 | Gegenfall: Anlegen einer Beziehung, Ändern eines Objekts, Entfernen durch einen Aufrufer | abgewiesen wie im Bestand | Ausnahme gilt für jeden Befehl | Unit |
| EB-7 | Gegenfall: alle Pakete laden | Prüfung und Neuberechnung wie im Bestand | Prüfung immer ausgelassen | Unit |

**Satztabelle:** Sie entsteht mit den Texten des Architects vor `next` → `in-progress`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Freigegeben sind allein Spezifikation und ADR (Nutzer, 2027-01-01). Der Bau ist es nicht.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Der Nutzer hat die ADR angenommen; zuvor hat ein Review ADR und Spezifikation gemeinsam gelesen. Beide liegen auf
  `main`.
- Der Nutzer hat den Bau freigegeben.
- [slice-829](../in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md) (erfüllt)
  und [slice-705](slice-705-entzug-ohne-validierung-im-objectwriter.md) liegen in `done/`; 705 ändert dieselben Stellen
  für Entzüge ohne Validierung.
- §3 trägt Zellen und Satztabelle nach den angenommenen Texten.
- Kein anderer laufender Slice ändert den Hauptquelltext von `blf-engine`.

Spezifikation und ADR können vorher entstehen; sie warten auf keinen Slice.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-750](slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md),
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md),
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) und
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) beginnen; sie entziehen zeitgesteuert,
beim Austritt oder auf Widerruf. Dieser Slice liegt vor dem ersten Release in `done/`
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `next`: Das Nachholen verlangt einen neuen Datensatz oder Port; dann geht es als eigener Slice voraus.
- `in-progress` → `open`: Eine Ladestelle lässt sich nicht auslassen, ohne dass ein Recht entstehen kann; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine zu weite Ausnahme lässt eine Änderung ohne ihre Regeln durch. EB-6 prüft es. — **Ausgang:** bei der Closure.
- Entfernt der Entzug eine Beziehung, von der andere Werte abhängen, bleiben diese bis zum Nachholen veraltet. EB-4 und
  EB-5 prüfen Vermerk und Nachholen. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-engine`, einen Fall der Referenzanwendung und eine Seite der Anwenderdoku.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig ist
`BEO-ALL/entzug-im-zweifel-mit-manueller-wiedervergabe`. Die übrigen Einträge sichtet
der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
