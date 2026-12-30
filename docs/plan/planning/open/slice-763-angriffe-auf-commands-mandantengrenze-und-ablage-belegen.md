# Slice slice-763: Angriffe auf Commands, Mandantengrenze und Ablage im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)

**Berührte Spec-Stellen:** `SPEC-057` (`SEC-03`, `SEC-04`, `SEC-07E`, `SEC-11`, `SEC-12`, `SEC-65`, `SEC-78`, `SEC-117`)
· `SPEC-126` · `SPEC-300` Nr. 6 · `SPEC-443` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Acht Security-Fälle zu Commands, Mandantengrenze, Datenhaltung und Ablage laufen vollständig in der
Basiskomposition mit PostgreSQL.

**Herkunft:** Abgleich der Fälle der Spezifikation mit Plänen und Tags am 2026-12-25: Diese Fälle trug allein der
Sammellauf slice-518.

**Warum ein eigener Slice:** Die Funktionen sind in [wave-004-kern](../wave-004-kern.md) gebaut oder entstehen dort.
[slice-518](slice-518-security-negativtests-mit-runner-fixtures-und-bericht-bauen.md) führt am Ende den ganzen Katalog
aus; hier entstehen die Fälle bei der Funktion.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung am Hauptcode: Ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.
- Keine Verwaltung der Mandanten (`SEC-31`) —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Kein Abschalten der Ablage (`SEC-70`) —
  [slice-316](../in-progress/slice-316-explizite-archivabschaltung-anbinden.md); kein Zugriff
  vor und während der Initialisierung (`SEC-70`) —
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md).
- Kein Bericht nach `SPEC-055` und kein eigenes Target — beides baut slice-518.
- Kein Lauf in der verteilten Komposition — sie baut
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), das die Fälle dort wiederholt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Mandant und Kennung:** `SEC-12`, `SEC-78` laufen vollständig.
- [ ] **Commit und Wiederaufnahme:** `SEC-03`, `SEC-07E`, `SEC-11`, `SEC-117` laufen vollständig.
- [ ] **Geheimnisse und Ablage:** `SEC-04`, `SEC-65` laufen vollständig.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` | neu | drei neue Testklassen, mit den Fixtures dazu |
| `docs/developer/spec-abdeckung.md`, `harness/sensors/durchstich.md`, `harness/README.md` §Sensors | update | Matrix und Beschreibung der neuen Fälle |

**Größe:** drei neue Testklassen, keine Datei im Hauptcode.

**Schon belegt:** Kein Fall trägt eine dieser Kennungen im Tag. Beim Zerlegen (§4) sucht der Planner vorhandene Fälle.
Deckt einer einen Teilfall ganz, bleibt er, wo er ist, und bekommt allein das Tag des Szenarios.

**Matrix je Szenario.** Eine Zeile nennt den Kern eines Szenarios; maßgeblich ist sein Wortlaut in der Spezifikation.
Vor `next` zerlegt der Planner jede Zeile in ihre Teilfälle (§4).

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `SEC-12`: Lesen, Ändern, Löschen, Auswahl, Relation, Auftrag, Ereignis und Regelpaket mit Kennungen des anderen Mandanten; Kontext ohne, mit widersprüchlichem Mandanten und für die Verwaltung; Hintergrundkontext mit eigenem und mit fremdem Mandanten | jeder Zugriff wie auf eine nicht vorhandene Kennung, im anderen Mandanten keine Spur; Kontextfehler vor dem ersten Tabellenzugriff; der eigene Hintergrundkontext gelingt | E2E, `make e2e-embedded` | je Weg: Abfrage ohne Mandant |
| S2 | `SEC-78`: `commandId` mit anderem Inhalt, Kennung eines anderen Principals bzw. Mandanten, Wiederholung nach Entzug und nach dem Löschen | `COMMAND_ID_CONFLICT` ohne früheres Ergebnis; die fremde Kennung ist ein eigener Aufruf; nach Entzug `ACCESS_DENIED`; kein Attributwert in Antwort, Aufzeichnung und Log | E2E, `make e2e-embedded` | Kennung gilt über Principals hinweg; Ergebnis vor der Berechtigung geliefert |
| S3 | `SEC-03`: privilegierte Änderung, das Audit scheitert | nichts festgeschrieben; der gelungene Weg hat ein korrelierbares Ereignis | E2E, `make e2e-embedded` | Audit nach dem Commit geschrieben |
| S4 | `SEC-07E`: lokaler Outbox-Auftrag nach einem Abbruch erneut ausgeführt | genau ein fachlicher Effekt | E2E, `make e2e-embedded` | Wiederaufnahme ohne Prüfung der Aufzeichnung |
| S5 | `SEC-11`: Schreiben außerhalb der `UnitOfWork` | die Rechte der Datenbank oder das Architektur-Gate weisen es ab | E2E, `make e2e-embedded` | Rolle der Anwendung darf die Tabelle frei schreiben |
| S6 | `SEC-117`: Wechsel der Schlüsselzeile unter überlappenden Schreibern, eine Mutation fordert sie zweimal an | der Wechsel kommt zustande, danach nutzt niemand den bisherigen Schlüssel; keine Verklemmung | E2E, `make e2e-embedded` | wartender Abgleich hat keinen Vorrang |
| S7 | `SEC-04`: Canary als Geheimnis in der Eingabe | in keinem Log, Trace und Bericht; das fachliche Audit liest nur, wer berechtigt ist | E2E, `make e2e-embedded` | Eingabe im Fehlertext wiederholt |
| S8 | `SEC-65`: Ablage ändern und löschen, fremder Mandant, Datenhaltung als Ablage, ungesicherte Verbindung, beim Restore nicht lesbar | Rechte weisen ab; je Lage der festgelegte Code ohne Bedienung; Canary in keinem Log | E2E, `make e2e-embedded` | schreibende Rolle darf löschen; Start bei nicht lesbarer Ablage |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Mandant und Kennung | S1 bis S2 |
| DoD Commit und Wiederaufnahme | S3 bis S6 |
| DoD Geheimnisse und Ablage | S7 bis S8 |
| Je Szenario: jeder Teilfall seines Wortlauts | eine Zelle je Teilfall vor `next` (§4) |
| Je Szenario: verteilter Lauf, wo der Katalog ihn verlangt | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): §3 führt je Teilfall jedes Wortlauts eine Zelle mit eigener Mutation. Trägt ein Review
sie nicht, wird der Slice an seinen Liefer-Punkten geteilt.

**Start** (`next` → `in-progress`): Der Operator gibt den Bau eigens frei.
[wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen) ist eröffnet, und
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegt in `done/` (`SEC-117`).

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) beginnt, das die Fälle in der
verteilten Komposition wiederholt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Ein Liefer-Punkt geht nicht mit den anderen in einem Review durch; er wird ein
  eigener Slice mit derselben Bindung nach außen.
- `in-progress` → `open` (blockiert): Ein Fall wird durch den Hauptcode rot; der Befund bekommt einen eigenen Slice,
  auf den dieser wartet.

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

- `SEC-117` verweist auf `PSEUDO-E2E-021`, dessen Träger
  [slice-463](slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) benennt. Ist es ein anderer Slice,
  zieht `SEC-117` dorthin um — **Ausgang:** bei der Closure.
- `SEC-78` überschneidet sich mit [slice-708](slice-708-objektbefehle-wiederholung-und-audit-ausfall-im-e2e-belegen.md).
  Deckt ein Fall dort einen Teilfall, bekommt er das Tag — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein den E2E-Quellsatz
unter `referenzanwendung/`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (die Szenarien
standen in der Spezifikation und in keinem Plan) und `BEO-ALL/bestandsfall-ohne-kennung-bleibt-ohne-nachweis`
(vorhandene Teilfälle tragen die Kennung nicht).

Alle berührten Sub-Areas GF.
