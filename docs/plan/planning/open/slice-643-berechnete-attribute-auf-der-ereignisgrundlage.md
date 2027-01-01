# Slice slice-643: Berechnete Attribute auf der Ereignisgrundlage bestimmen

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
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) (vierter Bauschritt,
zweiter Teil) ·
[ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 1 (Attribut auf O offen) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 4 a) (4), (5) und (7), h) viertens, sechstens, siebtens und
neuntens · `SPEC-997` ·
`SPEC-683` — gelesen, nicht geändert.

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

**Ziel:** Hängt ein Prozessschritt an einem berechneten Attribut, das eine eigene Schreibung betrifft, bestimmt der
Kern dessen Wert auf der Ereignisgrundlage O nach festen Regeln: aus der Ereignisversion, aus der gesperrten Version
oder als offen. Er stellt dazu fest, ob nach dem Ereignis jemand anderes einen Eingang geändert hat. Mit diesem Slice
ist [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) bis auf das
Warten auf die Aufgabe eines Vermerks gebaut; das baut
[slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md).

Erreicht `REQUEST_ACTION` eine ruhende Beziehung über ein berechnetes Attribut, prüft der Prozess den Wert auf O
in beiden Sichten nach `SPEC-340` Nr. 3 d) (3). Nur wenn beide Sichten die Aktion ergeben, gilt sie als Treffer.

**Warum in dieser Welle:** Die Feststellung liest die Quellmengen berechneter Werte, die
[slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md) baut, und einen getilgten Wert, den
[slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md) erzeugt. Beide liegen in dieser Welle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bilden oder Speichern der Quellmengen — [slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md).
- Kein Warten — gebaut mit [slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md); keine Urheber über
  berechnete Attribute — gebaut mit [slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md).
- Kein Beleg aus dem Rechtezähler (`startRevision`, `ownWrites`) und keine Frist —
  [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md).
- Keine Änderung an den Ausgängen einer offenen Position —
  [slice-641](../done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) und
  [slice-648](../done/slice-648-entzug-im-zweifel.md); hier entsteht nur ein weiterer Grund für sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Wert auf O:** Für jedes berechnete Attribut mit einer geschriebenen Position als Eingang gilt der erste
      zutreffende Punkt aus `SPEC-401` Nr. 4 a) (4), über jede Stufe; verglichen wird nach (8) (C21, C22).
- [ ] **Feststellung:** Fremde Änderung, keine und „nicht feststellbar“ folgen den Belegen aus (5); hinzugekommen
      sind allein Identitäten aus solchen Änderungen und Aktivierungen. Verglichen wird nach (8) (C23, C24).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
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
| `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessStandwahl.kt`; neue Datei für die Feststellung | update / neu | Wert auf O, Belege |
| Lesezugriff auf Quellmengen, Fremdversionen und Aktivierungszeitpunkte (Ports aus [slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md), `ObjectVersionProvenanceStore`, Regelstände) | update | Belege aus (5) |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt` | update | Zugriffe an den Prozesskern |
| neue Klasse für die Zellen der Stufe Unit in `blf-process`; Integrationsklasse der Persistenz | neu | Zellen Unit und Integration |
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessStandwahlPostgresTest.kt`, `ProzessUrheberDurchstichTest.kt` | update | Zellen der Stufe E2E |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 12 Kotlin-Dateien.

Ob eine Aktivierung die Regel eines Attributs einführt oder ändert (`SPEC-401` Nr. 4 a) (5)), liest der Slice aus
`attributeIds` des Aktivierungsauftrags
([LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).a Nr. 4).

**Matrix nach Klassen** (U ist die betroffene Person, X eine unbeteiligte; O ist die Ereignisgrundlage, N der
gesperrte Stand):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| C1 | Position auf O wie beim Ereignis; U ändert das verbundene Objekt (Fall viertens) | Wert der Ereignisversion, die Zuweisung endet | Unit, E2E | O liest den heutigen Wert |
| C2 | Position auf O geändert, sonst wie C1 | offen, `REVOKED_IN_DOUBT`, Folgeinstanz | Unit, E2E | O behält den alten Wert; Instanz hält |
| C3 | wie C2, die Änderung stammt allein von einem Dritten; N an U abgewiesen | `REVOKED_IN_DOUBT` | Unit | hinzugekommene betroffene Person wird verlangt |
| C4 | Prozess ändert einen Eingang, das Attribut bleibt gleich, danach ändert niemand etwas; U setzte eine gelesene Angabe vor dem Ereignis (Fall sechstens) | O und N gleich, Abweisung des eigenen Vorteils, bestehende Rolle bleibt; weder `REVOKED_IN_DOUBT` noch `PROVENANCE_MISSING` | Unit, E2E | Attribut ist ohne fremde Änderung offen |
| C5 | wie C4, das Attribut ändert sich, seine neue Version trägt U aus der alten Angabe; Befehl ohne Vorteil | N gleich O, Befehl wirkt, keine Folgeinstanz | Unit, E2E | U zählt über die Neuberechnung als hinzugekommen |
| C6 | U ändert `s`, der Prozess kopiert nach `c`, `k` wird aus `c` berechnet; dasselbe mit vorheriger Schreibung eines Dritten und `NO_EFFECT` (Fall siebtens) | Rolle A endet beide Male, U zählt als hinzugekommen | Unit, E2E | nur die Urheber von `c` zählen; `adoptedCauses` wird nicht gelesen |
| C7 | je Beleg einzeln: anderer Wert an einer Position; Fremdversion nach dem Ereignis; Quellmenge mit anderem Objekt; Fremdversion eines Objekts daraus; Aktivierung danach | offen | Unit, E2E | je Beleg: er wird nicht gelesen |
| C7a | am Speicher: Fremdversion, Quellmenge, geänderte Relation und Aktivierungszeitpunkt, von einer zweiten Transaktion festgeschrieben; Quellmenge `unknown`; Zeitpunkt fehlt | jeder Beleg kommt unverändert zurück; `unknown` und fehlend bleiben von „keine Änderung“ unterscheidbar | Integration | je Beleg: der Speicher liefert ihn nicht; `unknown` wird als leere Quellmenge gelesen |
| C8 | Objekt kam allein durch eine eigene Änderung in die Quellmenge oder entfiel | keine fremde Änderung | Unit | jeder Unterschied der Mengen zählt |
| C9 | je Grund einzeln: Quellmenge `unknown`; Zeitpunkt fehlt; Zeitpunkt genau im Abstand, davor, dahinter; Pfad allein zu `$id`; Pfad über mehrere Relationen mit mehreren Zielen | Wert der Ereignisversion, kein Zweifel; Urheber jeder Version danach zählen für c); Zeitpunkt hinter dem Abstand ist festgestellt | Unit, E2E | je Grund: er gilt als „keine Änderung“ oder als „offen“ |
| C10 | zweistufige Berechnung; Attribut ohne geschriebene Position als Eingang | Regel gilt über beide Stufen; wie bisher | Unit | nur eine Stufe; Regel gilt für jedes Attribut |
| C11 | berechneter Wert einer früheren Version getilgt | Position offen | Unit | getilgter Wert gilt als „fehlt“ |
| C12 | Neuberechnung trägt fremde Urheber, kein Eingang ist fremd geändert | keine fremde Änderung | Unit | Version der Neuberechnung zählt als fremd |
| C13 | N liest `k` unbestimmt, der Prozess schrieb einen Eingang von `k`, U ändert danach eine andere direkte Angabe am auslösenden Objekt, die Berechnung weist sie ab, keine Aufgabe steht aus; je am `EVALUATE_RULE` und am `APPLY_COMMAND` (neuntens, mit eigener Schreibung) | Rolle endet mit `REVOKED_IN_DOUBT`, `stepAttempts` gleich, eine Folgeinstanz | Unit, E2E | der Versuch scheitert; O nimmt den Wert der Ereignisversion; der Regelschritt ist ausgenommen |
| C14 | wie C13, als nächster Befehl kommt allein eine Zuweisung in Betracht; dasselbe, wenn keine fremde Änderung feststeht | keine Rolle, `FAILED` mit `PROVENANCE_MISSING`; Entzug aus der Ereignisversion oder gescheiterter Versuch nach dem zutreffenden Punkt aus (4) | Unit | Zuweisung aus dem Wert der Ereignisversion |
| C16 | wie C13, der Entzug höbe ein Verbot zu Gunsten von V auf; V ist allein belegt durch die Fremdversion eines verbundenen Objekts, durch die Aktivierung, durch den Unterschied der Quellmengen | `FAILED`, keine Wirkung, je Beleg; beim Unterschied der Quellmengen zählt die Urhebermenge des Attributs | Unit | die Urheber dieses Belegs fehlen in der Prüfung |
| C17 | berechnetes Attribut, dessen Berechnung eine offene Position liest | auf O offen; es gelten die Ausgänge nach (5) | Unit | O trägt den Wert der gesperrten Version |
| C18 | `k` liest eine offene Position, die eigene Schreibung blieb ohne Wirkung; V machte die Position offen, und der Entzug beendete ein Verbot zu Gunsten von V | `FAILED`, keine Wirkung | Unit | Urheber der offenen Position fehlen |
| C19 | aus [slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) (A8 c)): Ein Parameter einer Activity oder eine Bedingung auf ihrem Weg liest ein berechnetes Attribut; danach liest ein Schritt den Wert, den sie schrieb; je mit und ohne festgestellte fremde Änderung daran, und nicht feststellbar | offen; Wert der Objektversion nach dem Befehl; `PROVENANCE_MISSING`, nach der Feststellung aus (5) | Unit | jedes berechnete Attribut als Eingang gilt als nicht feststellbar; Eingänge des Attributs ungeprüft |
| C20 | aus [slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) (dort A10): Ein berechnetes Attribut liest eine Position, die eine Activity der Instanz änderte, ohne fremde Änderung | O trägt nicht den Wert der Ereignisversion | Unit | allein Positionen mit Eintrag zählen |
| C21 | (4) erster Punkt, dieselbe Version: `k` liest `exists(s)`; U ändert `p`, N nimmt deshalb einen Zweig, der `s` schreibt, O erreicht ihn nicht; der Schlüssel der Form aus der Ereignisversion ist danach vernichtet | O trägt `k` aus der Ereignisversion | Unit | der Vergleich läuft auch bei derselben Version, `k` ist offen |
| C22 | (4) erster Punkt, nicht entscheidbar: `k` ist `eq(s, m.s)`; `s` wurde vor dem Wechsel auf K2 geschrieben und trägt allein eine Form unter K1, `m.s` einen anderen Wert mit Formen unter K1 und K2; `k` ist beim Ereignis falsch. Der Prozess schreibt in `s` als Literal den Klartext, den auch `m.s` trägt, `k` wird wahr; K1 wird vernichtet; niemand ändert etwas | O trägt `k` aus der gesperrten Version, wahr | Unit | nicht entscheidbar gilt als gleich, O trägt „falsch“ |
| C23 | „Festgestellt“, dieselbe Version: `k` liest `exists(s)` und `c`; der Prozess ändert allein `c`; der Schlüssel von `s` ist vernichtet; niemand ändert etwas | keine fremde Änderung, O trägt `k` aus der gesperrten Version; kein `REVOKED_IN_DOUBT` | Unit | der Vergleich läuft auch bei derselben Version, `k` ist offen |
| C24 | „Festgestellt“, nicht entscheidbar: Ein eigener Schritt zu `s` wurde bei gleichen Kandidaten ausgelassen, niemand ändert etwas; `k` liest `exists(s)` und `c`, der Prozess ändert `c`; der Schlüssel der gespeicherten Form von `s` ist vernichtet | `k` auf O offen | Unit | nicht entscheidbar gilt als gleich |

In den Zellen zum Vergleich ist `s` `DETERMINISTIC`, K1 der ältere, K2 der neuere `MAC`-Schlüssel; der lesende Schritt
verwendet `exists(s)`, nicht `eq`, sofern die Zelle nichts anderes nennt.

C24 braucht das Auslassen
([slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)) und den
Vergleich ausgerechneter Werte
([slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md)); beide
liegen vor dem Start in `done/` (§4).

**Teststufen von C7 und C9:** Die Fitness Function von
[ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) nennt
`make test` und `make integration-test`. Die Feststellung trifft der Prozesskern; der Core gehört nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b) und `SPEC-542` Anm. 10
Nr. 2 nicht in die Integration eines Adapters. `make integration-test` belegt deshalb den Teil des Speichers (C7a). Was
der Kern aus den Belegen folgert, belegen C7 und C9 in `make test` und mit PostgreSQL in `make e2e-embedded`.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| (4): geht eine Position mit Eintrag ein, unmittelbar oder über andere Attribute; Position aus einer Activity | C10; C20 |
| (4) Punkt 1 bis 4 | C1; C4, C5; C2; C9 |
| (5): fremd ist auch eine Aktivierung; Neuberechnung ist nie fremd; Eingänge in jeder Stufe | C7, C12, C10 |
| (5): hinzugekommen über ein Attribut sind allein Urheber solcher Änderungen und Aktivierungen | C5, C6 |
| (5) „Festgestellt“, je Beleg | C7, C8 |
| (5) „Nicht feststellbar“, je Grund; Urheber für c) | C9 |
| (5) „Offen“: Attribut nach (4) drittem Punkt; getilgter Wert | C2; C11 |
| `SPEC-401` Nr. 4 a) (5) „Offen“: berechnetes Attribut aus einer offenen Position | C17 |
| (5) „Activity“: berechnetes Attribut als Eingang | C19; übrige Eingänge: Ausnahme, [slice-780](slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md) |
| (7): Attribut nach (4) auf O offen; aus der Ereignisversion trotz eigener Schreibungen | C13, C14, sie ersetzen C15 b) aus [slice-790](slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md), dort scheitert der Versuch noch; C15 a): Ausnahme, derselbe |
| (7): Urheber der fremd festgestellten Änderungen für d) | C16; offene Position C18; Vermerk [slice-790](slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md) Z12, Beiträge und offene Einträge [slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) B4 |
| `SPEC-401` Nr. 4 h), neuntens, „hat er einen Eingang von `k` geschrieben“ und „allein eine Zuweisung“ dazu | C13, C14 |
| [ADR-0167](../../adr/0167-ende-des-wartens-bei-fremder-aenderung.md), Fitness Function: „Neuntens“ (`make test`, `make e2e-embedded`), Teil mit eigener Schreibung | C13, C14 |
| `SPEC-401` Nr. 4 h), viertens, sechstens, siebtens | C1, C2; C4, C3; C6 |
| `SPEC-401` Nr. 4 a) (8) an (4) erstem Punkt | C21, C22 |
| (8) an „Festgestellt“ | C23, C24 |
| `SPEC-997`: Bilden und Schreiben der Quellmenge | Ausnahme: [slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Berechnetes Attribut mit Eingang über eine Relation“ · „Position auf O geändert“ · „Prozess ändert einen Eingang …“ · „das berechnete Attribut ändert sich …“ · „U ändert `s` …“ (je `make test`, `make e2e-embedded`) | C1 · C2 · C4 · C5 · C6 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Änderung allein von einem Dritten“ (`make test`) | C3 |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Fremde Änderung am verbundenen Objekt …“ (`make test`, `make integration-test`) | C7, C9 in `make test` und `make e2e-embedded`; C7a in `make integration-test` (Absatz „Teststufen von C7 und C9“) |
| [ADR-0164](../../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), Fitness Function: „Eingabe gelöscht, getilgt …“, Teil „getilgt“ | C11 |
| DoD Wert auf O / Feststellung | C1 bis C4, C10, C11, C13, C14, C16 bis C18, C20 bis C22 / C5 bis C9, C12, C19, C23, C24 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-014-nachtraege-am-kern` ist eröffnet;
[slice-642](../in-progress/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) (erfüllt),
[slice-767](slice-767-neuberechnung-vor-der-standwahl-abwarten.md),
[slice-648](../done/slice-648-entzug-im-zweifel.md),
[slice-790](slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md),
[slice-581](slice-581-quellmengen-berechneter-werte-fuehren.md),
[slice-626](slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) (`attributeIds`),
[slice-584](slice-584-berechnete-werte-geloeschter-objekte-tilgen.md),
[slice-699](../done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md) und
[slice-787](../done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md)
(beide für C24) liegen in `done/`.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-652](slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): C7 bis C9 gehen als eigener Slice zur Feststellung; bis dahin gilt „nicht
  feststellbar“.
- `in-progress` → `open` (blockiert): Ein Beleg aus (5) ist an keinem Port lesbar; der Architect nennt den Ort.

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

- Bis zu diesem Slice liest O berechnete Attribute wie bisher. Ein fälliger Entzug kann in den Fällen C1, C2 und C6
  ausbleiben; vor dem ersten Release muss er deshalb in `done/` liegen — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-process`, die
Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/dod-sagt-ungebautes-zu`.

Alle berührten Sub-Areas GF.
