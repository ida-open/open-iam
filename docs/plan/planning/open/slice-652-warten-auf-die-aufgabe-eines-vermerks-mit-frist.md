# Slice slice-652: Warten auf die Aufgabe eines Vermerks mit Frist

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
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und l) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 2, 3 und 5 ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 4

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (4) „Warten“, (5) „Festgestellt“ und (7), h) achtens bis zwölftens ·
`SPEC-124` (`blockWaits`, `startRevision`, `ownWrites`) · `SPEC-386` Nr. 8 e) und Nr. 9 a) (1) · `SPEC-166` — gelesen,
nicht geändert.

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

**Ziel:** Hat der Prozess selbst einen Eingang eines unbestimmten Attributs geschrieben, wartet er auf die Aufgabe des
Vermerks. Ändert nach dem Auslöser jemand anderes eine Quelle, endet dieses Warten nach acht Durchläufen, und ein Entzug
wirkt im Zweifel. Ob eine Änderung fremd ist, belegt der Stand des Rechtezählers. Mit diesem Slice sind
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) und
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) vollständig gebaut.

**Warum ein eigener Slice:** Das Warten stand bis zum 2026-12-23 in
[slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md). Ohne Frist könnte U den eigenen Entzug
unbegrenzt aufschieben; die Frist braucht den Beleg einer fremden Änderung und den Ausgang im Zweifel. Beide baut erst
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Schreiben von `startRevision` und `ownWrites` —
  [slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md).
- Kein Warten auf gewöhnliche Aufträge und keine Signale dazu —
  [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md).
- Keine Änderung an Vermerken, ihren Beiträgen und Aufgaben —
  [slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md) bis
  [slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md).
- Keine Frist für Einträge und Aufträge aus der Änderung eines Zwischenwerts (`SPEC-401` Nr. 4 a) (4)) —
  [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md), weil erst er auf sie wartet. Die Frist entsteht hier
  so, dass er sie mitbenutzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Beleg:** Eine Änderung an einer Quelle, auch der eines Zwischenwerts, gilt nach Stand und Stelle als fremd oder
      eigen (`SPEC-401` Nr. 4 a) (5)); ihre Urheber zählen in der Prüfung auf eigene Vorteile.
- [ ] **Warten:** Ein Schritt, dessen eigene Schreibung am Vermerk steht, wartet auf dessen Aufgabe, ohne Versuch.
- [ ] **Frist:** Nach acht solchen Durchläufen und einer festgestellten fremden Änderung wartet er nicht länger, außer
      in den Fällen aus (4).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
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
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/`: Abfrage aus [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) und [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md); ihr Port in `blf-api`, `signaturstand.txt` | update | `lastCode` (aus [slice-774](slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md)) für den letzten Ausgang der Aufgabe und jedes Auftrags, auf den sie wartet (W2, T5); Aufgabe des Vermerks, Beiträge und offene Einträge je Stufe |
| Feststellung aus [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) (`blf-process`), `ProcessStandwahl.kt` | update | Beleg aus `startRevision` und `ownWrites`; Urheber der fremden Änderungen |
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt`, `ProcessTransitions.kt` | update | `blockWaits` zählen und bei neuem Schritt auf 0 setzen; Logeintrag am Ende des Wartens |
| neue Klasse für W1 bis B5 in `blf-process`; Fall zur Abfrage in `blf-engine` und im Testkit | neu / update | Zellen der Stufe Unit |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt` | update | Zellen der Stufe E2E |
| `docs/user/auftraege-und-warteschlangen.md` | update | wann das Warten endet und was `REVOKED_IN_DOUBT` danach bedeutet |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 10 Kotlin-Dateien.

**Matrix nach Klassen** (U ist die betroffene Person, V eine weitere; O ist die Ereignisgrundlage, N der gesperrte
Stand; `k` ist ein berechnetes Attribut des auslösenden Objekts, bei „nein“ endet eine Rolle von U):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| W1 | Prozess schreibt S, je mit `APPLY_COMMAND` und aus einer Activity, und liest danach K, das aus S berechnet ist und einen Vermerk trägt; die Definition hört nicht auf die Änderung von K; der gewöhnliche Auftrag ist fertig, die Aufgabe des Vermerks `PENDING`, `IN_PROGRESS`, durch eine jüngere ersetzt; danach ergibt sie `baseline` | keine Wahl, `WAIT`, je Stand; danach Wahl mit dem Wert, der Entzug wirkt | Unit | der Schritt kennt die Aufgabe des Vermerks nicht; allein die erste Aufgabe zählt |
| W2 | wie W1; die Aufgabe steht `PENDING`, ein Zwischenwert dahinter hat einen Auftrag in `QUARANTINED`; einen, der zuletzt mit `POLICY_LIMIT_EXCEEDED` endete (Zustände gestellt) | wartet nicht; seine `causes` zählen für O und N | Unit | der Schritt wartet ohne Ende |
| W3 | Vermerk allein mit Beiträgen an Stellen, die der Prozess nicht schrieb, auch von einer anderen Instanz; Version einer Activity ohne `processWrite` (Bestand); Vermerk mit der Regel einer nach dem Auslöser aktivierten Änderung | wartet nicht; wartet nicht; wartet | Unit | jeder Vermerk hält an; Aktivierung übergangen |
| T1 | zehntens: Aufbau wie achtens, vor jedem Durchlauf ändert jemand eine andere Angabe: U; ein Dritter V; U mit demselben pseudonymisierten Wert; U die Quelle eines Zwischenwerts, der gleich bleibt, während deren Eintrag offen ist | acht Durchläufe `WAIT`, im neunten endet die Rolle mit `REVOKED_IN_DOUBT`, V erhält nichts; der neunte erzeugt den Logeintrag `RECALCULATION_PENDING`, der Zähler `blf.process.step.deferred` bleibt gleich | Unit, E2E | wartet weiter; entscheidet früher; endet ohne Entzug; `sameValue` zählt nicht; allein Beiträge am Vermerk zählen; U muss selbst geändert haben |
| T2 | `stepDeferrals` steht zu Beginn schon hoch; dazwischen ein gezählter Versuch und eine Wiederholung aus anderem Grund; danach ein neuer Schritt | acht wartende Durchläufe; beide setzen `blockWaits` nicht zurück; der neue Schritt beginnt bei 0; fehlt der Wert, gilt 0 | Unit | Frist an `stepDeferrals`; Neubeginn nach einem Versuch; kein Neubeginn am neuen Schritt |
| T3 | elftens: eine einzelne Änderung, die Aufgabe wird vor dem Ende der Frist fertig | das berechnete Ergebnis wirkt | Unit | die erste Änderung beendet das Warten |
| T4 | elftens: Aufgabe steht aus, nach dem Auslöser ändert niemand etwas, mehr als neun Durchläufe | wartet weiter | Unit | die Frist allein genügt |
| T5 | elftens: jemand hat geändert, der letzte Durchlauf der Aufgabe endete mit `POLICY_UNAVAILABLE`; dasselbe an einem Auftrag, auf den sie wartet; dasselbe, während ein gewöhnlicher Auftrag aus der eigenen Schreibung aussteht; danach behoben | wartet weiter, je Grund; danach gilt die Frist | Unit | je Grund: er wird übergangen |
| B1 | neuntens: U ändert ein verbundenes Objekt innerhalb einer Stunde nach dem Auslöser, danach schreibt der Prozess eine Notiz, die den Rechtezähler nicht erhöht; beide tragen denselben Stand | Entzug im Zweifel | Unit, E2E | allein der Stand ohne die Stelle wird verglichen |
| B2 | neuntens: U ändert vor dem Auslöser, danach niemand | kein Entzug im Zweifel | Unit | eine Änderung vor dem Auslöser genügt; Vergleich mit „gleich“ statt „höher“ |
| B3 | elftens: eigene Schreibung an Attribut und Relation, auch aus einer Activity; der Prozess schreibt `s`, der Zwischenwert ändert sich, der Auftrag für `k` steht in `QUARANTINED`, der offene Eintrag des Zwischenwerts trägt einen höheren Stand | keine fremde Änderung, kein Entzug im Zweifel | Unit | eine eigene Schreibung zählt; der Stand des Eintrags zählt statt seiner Beiträge |
| B4 | zwölftens: Entzug höbe ein Verbot zu Gunsten von V auf, der geändert hat; V änderte allein die Quelle eines Zwischenwerts, der gleich blieb, belegt nur durch deren offenen Eintrag; durch den Eintrag der Anlage | `FAILED`, keine Wirkung, je Beleg | Unit | Urheber der Beiträge fehlen; nur Beiträge des Vermerks zählen |
| B5 | zwölftens: `startRevision` und `ownWrites` fehlen; allein eines fehlt; Eintrag eines berechneten Attributs ohne `contributions` | ein Beitrag gilt nicht allein wegen seiner `revision` als fremd; die Belege aus [slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) gelten weiter | Unit | ein fehlendes Feld gilt als Stand 0 oder leere Liste |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (4) „Warten“: Aufgabe des Vermerks, auch eine jüngere; Zwischenwert in `QUARANTINED` oder mit `POLICY_LIMIT_EXCEEDED`; `causes` für beide; Bestandsversion einer Activity | W1 bis W3 |
| (4), Frist: `blockWaits`, Höchstwartezeit nach `SPEC-166`, fremde Änderung | T1, T2, T4; für Folgen eines Zwischenwerts: Ausnahme, [slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) |
| (4), Frist gilt nicht bei gewöhnlichem Auftrag oder `POLICY_UNAVAILABLE` | T5 |
| (5) „Festgestellt“ durch die `revision`: höher als `startRevision`, Stelle und Stand nicht in `ownWrites`, auch mit `sameValue` | B1, B2, B3, T1 |
| (5): Beiträge am Vermerk und offene Einträge jeder Stufe; `contributions` allein; nicht berechnete Eingabe; Eintrag der Anlage; Bestand ohne `contributions` | T1, B3, B4, B5 |
| (7): Urheber der Beiträge und jeder fremd festgestellten Änderung für d); hinzugekommen | B4, T1 |
| (7) am `EVALUATE_RULE`: (4) und (5) gelten ebenso | T1 je am Regelschritt und am Befehl |
| `SPEC-124`: `blockWaits` zählt, Neubeginn, fehlend gilt 0; Logeintrag ohne Zählung am Ende | T1, T2 |
| `SPEC-124`: fehlt eines der Felder, gilt der Beleg nicht | B5 |
| `SPEC-401` Nr. 4 h), achtens | W1 bis W3; seine Signale [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md) W6 |
| `SPEC-401` Nr. 4 h), neuntens bis zwölftens, hier getragene Teile | B1, B2; T1, T2; T3 bis T5, B3; B4, B5; übrige Teile: Tabelle in §1 von [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Neuntens“, Teile „vor dem Auslöser“ und „Stand ohne die Stelle“ (`make test`, `make e2e-embedded`) | B2, B1 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Zehntens: Person verzögert“ · „Zehntens: Dritter“ (`make test`, `make e2e-embedded`) | T1, T2 · T1 mit V |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Elftens“ (`make test`) | T3 bis T5, B3 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Zwölftens“ (`make test`): Urheber der Beiträge · offener Eintrag · fehlendes Feld | B4 · B4 · B5; übrige Teile [slice-790](slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md) und [slice-651](../done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md) |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), hingenommene Bedrohungen | Ausnahme: hingenommen; der Dritte steht in T1, die übrigen haben keinen Beleg, den ein Fall prüfen könnte |
| DoD Beleg / Warten / Frist | B1 bis B5 / W1 bis W3 / T1 bis T5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet;
[slice-643](slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md),
[slice-653](slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md) und
[slice-629](slice-629-beitraege-ueber-berechnete-eingaben-abloesen.md) liegen in `done/`, damit alle Vorgänger
([slice-617](../done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md),
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt),
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
[slice-648](../done/slice-648-entzug-im-zweifel.md),
[slice-627](slice-627-aenderungen-gefuehrter-stellen-in-vermerke-eintragen.md)), und kein Slice in `in-progress/` nennt
in §3 `ProcessStandwahl.kt` oder `ProcessKernel.kt`.

**Bindung nach außen:** Dieser Slice liegt vor dem ersten Release in `done/`, und bevor
[slice-773](slice-773-warten-ueber-zwischenwerte-mit-frist.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): B1 bis B5 gehen als eigener Slice vor diesen; der Beleg wirkt auch ohne Warten.
- `in-progress` → `open` (blockiert): Der Bau findet eine Lage, die (4) oder (5) nicht nennt; der Architect entscheidet.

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

- Bis zu diesem Slice wartet der Schritt nicht auf die Aufgabe des Vermerks. Er kann früher als nötig entziehen oder,
  ohne belegte fremde Änderung, mit `FAILED` enden; ein Recht entsteht nicht — **Ausgang:** bei der Closure.
- Ein Dritter kann einen Entzug auslösen. [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) nimmt das
  hin und beobachtet es über ihren ersten Trigger — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
`blf-process`, das Testkit und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/dod-sagt-ungebautes-zu`.

Alle berührten Sub-Areas GF.
