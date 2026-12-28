# Slice slice-634: Quelle der Gleichheitsformen beim Start verlangen, Aufruf von `keys` abweisen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Nr. 7 und 8) ·
[ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)

**Berührte Spec-Stellen:** `SPEC-235` Nr. 1 · `SPEC-388` Nr. 1 · `SPEC-101` · `SPEC-082` (`ARCH-NEG-11`, Aufruf von
`keys`) — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-634.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Eine Installation mit einem stabil pseudonymisierten Attribut startet nur, wenn die Quelle der
Gleichheitsformen gebunden ist, auch ohne `blf-policy`. Mit einem pseudonymisierten Attribut an irgendeinem Typ startet
sie nur mit gebundenem `PseudonymKeyProvider`. Und die Architekturprüfung weist jeden Aufruf von `keys`
außerhalb von `blf-security` und Testkit ab.

**Warum beides zusammen:** Beides hält denselben Leseweg fest, bevor die Engine ihn benutzt, und beides ist klein.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Übergabe der Quelle an die Auswertung und kein Fall mit vernichtetem Schlüssel —

  [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md);
  ohne Leser
  gäbe
  es dort nichts zu beobachten.
- Keine Prüfung einer Funktion von `blf-security`, die den Bestand unter anderem Namen herausgibt — `SPEC-082` gibt
  sie dem Review.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Start:** Führt ein registrierter Typ ein `DETERMINISTIC`-Attribut und fehlt `PolicyDataSource`, endet die
      Initialisierung mit `PORT_NOT_CONFIGURED` und dem Namen des Ports. Dasselbe gilt für `PseudonymKeyProvider`, wenn
      ein registrierter Typ ein pseudonymisiertes Attribut führt.
- [x] **Architekturregel:** `.a-check.yml` weist den Aufruf von `keys` und den Verweis darauf nach `SPEC-082` ab, mit
      Beispiel und Gegenproben.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert den Start oder die Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün. — Exit 0 auf `d57e566fa` und auf `main` `cb3658e44`, siehe §7.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/EngineInitializationPorts.kt` | neu | Bedingte Pflicht von `PolicyDataSource` als Startteilnehmer von `blf-engine`, in der Form der Teilnehmer der IAM-Module |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/Basiskomposition.kt`, `PolicyQuellen.kt` | update | Quelle auch ohne `blf-policy` binden, wenn ein Typ sie braucht; Teilnehmer von `blf-engine` beim Start prüfen; `PseudonymKeyProvider` bei jedem Typ mit pseudonymisiertem Attribut verlangen |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/GleichheitsformenStartTest.kt`, `PolicyQuellenTest.kt`, `ParticipantPortsTest.kt` | neu / update | Zellen Q1 bis Q4 und Q8 |
| `ObjectDeletionCauseLockDurchstichTest.kt`, `ObjectDeletionCleanupDurchstichTest.kt`, `ObjectMutationLockDurchstichTest.kt`, `ObjectVersionProvenancePostgresTest.kt`, `ProzessKorrelationDurchstichTest.kt`, `RegistryObjectPortDurchstichTest.kt` (Quellsatz `durchstich` der Referenzanwendung) | update | Sie starten einen Typ mit pseudonymisiertem Attribut ohne `PseudonymKeyProvider` und binden ihn nun an; die Fälle bleiben gleich |
| `tools/repo/process-proof/soll.tsv` | update | Zeilen der geänderten Konstruktoren und des Startblocks der Basiskomposition |
| `.a-check.yml` | update | Textmuster mit erlaubten Orten |
| `referenzanwendung/src/messung/kotlin/io/github/pt9912/openiam/referenzanwendung/messung/MessLookup.kt` | update | Private Funktion `keys` heißt `storedKeys`: Die Regel trifft jede gleichnamige Funktion, ein anderer Name statt einer Ausnahme (`SPEC-082`) |
| `tools/repo/architecture/beispiele/baum/`, `erwartet.txt`, `tools/repo/architecture-fixtures.sh` | neu / update | Beispiel, Gegenproben, Zahl der Kennungen |
| `harness/sensors/architecture-check.md` | update | Zeile des Beispiels und Grenze |
| `docs/user/komposition.md`, `docs/user/pseudonymisierung.md` | update | neue bedingte Pflicht |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 6 Kotlin-Dateien und die Beispiele. **Gemeinsame Dateien:** `Basiskomposition.kt` und `soll.tsv` mit
[slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md), `Basiskomposition.kt` auch mit
[slice-316](../open/slice-316-explizite-archivabschaltung-anbinden.md).

**Abgleich mit dem Stand vor dem Bau (2026-12-24, `4ce502cbe`):**

- Die Prüfung zu `SPEC-235` Nr. 1 steht im `init` der Basiskomposition und gilt dem `PseudonymKeyProvider`. Sie liest
  allein den Typ `identity`. Die neue Pflicht liest jeden registrierten Typ, wie `SPEC-388` Nr. 1 es sagt. Die Prüfung
  des `PseudonymKeyProvider` liest nach dem Review ebenso jeden registrierten Typ (Q8).
- Die Basiskomposition bildet die Quelle selbst. „Fehlt“ ist dort ohne einen Eingang nicht herstellbar: Der Bau
  nimmt die Bildung der Quelle als Parameter mit der Umsetzung des Persistenzadapters als Voreinstellung an.
- `SPEC-388` Nr. 1 nennt die Pflicht auch für `blf-policy`. Beide Gründe stehen in einem Teilnehmer; die Klasse „mit
  `blf-policy`, ohne Quelle“ kommt als Q1c dazu.
- a-check (RE2) kennt keinen Rückblick. „Nicht nach `fun`“ steht als Muster über den Abschnitt der Zeile seit der
  letzten Klammer, der das Wort `fun` nicht enthält. An einer Probe gegen das gepinnte Image gemessen: Q5 und Q6 sind
  ausdrückbar.
- Erlaubte Orte: Das Muster `blf/testing/` träfe auch das Paket `io/github/pt9912/openiam/blf/testing/` in jedem Modul.
  Der Eintrag nennt deshalb den Hauptquellsatz von `blf-testing`. Der E2E-Quellsatz der Referenzanwendung ist keine
  Hauptquelle (`SPEC-082`), a-check liest ihn aber; er bekommt einen eigenen Eintrag wie bei den Schlüsselnamen.
  Die Referenzanwendung ist `composition_root`; ohne `composition_root: forbid` wäre die Komposition ausgenommen.

**Festgestellt im Bau:**

- Die Prüfung des Teilnehmers steht in der Basiskomposition vor dem Verbindungsvorrat. Im Startblock zuerst käme sie
  zu spät: Der Bau verbindet davor bereits.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung (Spec-Stelle) | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Q1a | Teilnehmer: `DETERMINISTIC`-Attribut an einem anderen Typ als `identity`, ohne `blf-policy`, Quelle fehlt | `PORT_NOT_CONFIGURED`, Port `PolicyDataSource` (`SPEC-388` Nr. 1, `SPEC-101`) | Unit | Pflicht nur an `blf-policy` gebunden; Pflicht nur für `identity` |
| Q1b | gebaute Basiskomposition mit demselben Typ, Quelle fehlt | derselbe Fehler vor der ersten Verbindung; es entsteht keine Komposition, die eine Anfrage annimmt (`SPEC-235` Nr. 1) | Unit | Teilnehmer nicht geprüft |
| Q1c | gebaute Basiskomposition mit `blf-policy`, ohne `DETERMINISTIC`, Quelle fehlt | derselbe Fehler (`SPEC-388` Nr. 1) | Unit | Pflicht nur an `DETERMINISTIC` gebunden |
| Q2 | wie Q1 mit Quelle; ohne und mit `blf-policy` | Start gelingt | Unit | Pflicht unabhängig von der Bindung |
| Q3 | nur `TOKENIZED`; kein pseudonymisiertes Attribut; keine Quelle, ohne `blf-policy` | Start gelingt | Unit | Pflicht bei jeder Pseudonymisierung bzw. immer |
| Q4 | Basiskomposition ohne `blf-policy` mit und ohne `DETERMINISTIC`-Typ; Sichten daraus | Quelle gebunden bzw. nicht gebunden; Sicht der Auswertung im Dekorator; ohne `blf-policy` liest die Autorisierung sie nicht, Vergleich und Vorschau fehlen (`SPEC-388` Nr. 1) | Unit | Quelle fehlt ohne `blf-policy`; Quelle immer gebunden; ohne Dekorator; Autorisierung liest die Quelle ohne `blf-policy` |
| Q5 | Klasse in `blf-engine`: `keyProvider.keys(tenantId)`, `keyProvider::keys`, `with(keyProvider) { keys(tenantId) }`, `return keys (tenantId)`, `keyProvider.` mit `keys(tenantId)` in der nächsten Zeile | je genau ein Befund (`SPEC-082`) | `make architecture-fixtures` | Regel auf `.keys(` verengt: die Fundstellen ohne Punkt in derselben Zeile fehlen |
| Q5r | Randformen in `blf-engine`: nach `->`, nach `>`, nach einem Wort, Aufruf im Rumpf einer Deklaration `keys`, Erweiterungsfunktion, Name in Backticks; Java-Aufruf, -Verweis und -Deklaration | je ein Befund (`SPEC-082`) | `make architecture-fixtures` | je Zweig des Musters entfernt |
| Q5o | Aufruf in Komposition, `blf-policy`, Persistenz, `open-iam-access` und im Paket `blf.testing` von `blf-engine` | je ein Befund (`SPEC-082`) | `make architecture-fixtures` | `composition_root: forbid` entfernt; Ort auf `blf/core/`, `blf/adapters/`, `iam/application/`, `blf/testing/` geweitet |
| Q6 | dieselbe Klasse: `entries.keys`, `keyProvider.mac(…)`, `override fun keys(…)`, `fun <T> keys(…)`; `keyProvider.keys(tenantId)` in `blf-security` | kein Befund (`SPEC-082`) | `make architecture-fixtures` | Ausnahme für `fun` entfernt; `blf-security` nicht erlaubt |
| Q7 | Arbeitsbaum | kein Befund | `make architecture-check` | Testkit bzw. E2E-Quellsatz nicht erlaubt |
| Q4b | gebaute Basiskomposition ohne `blf-policy`, Quelle gebunden, ihre Sicht wirft; autorisierte Anfrage | Anfrage gelingt, die Quelle wird nicht gelesen (`SPEC-388` Nr. 1) | Unit | `true` statt des Schalters der Policy an `PolicyQuellen` |
| Q8a | Basiskomposition mit `DETERMINISTIC` an einem anderen Typ als `identity`, ohne `PseudonymKeyProvider` | `PORT_NOT_CONFIGURED`, Port `PseudonymKeyProvider`, vor der ersten Verbindung (`SPEC-235` Nr. 1, `SPEC-101`) | Unit | Pflicht nur für `identity`; nur bei `TOKENIZED`; Prüfung entfernt |
| Q8b | wie Q8a mit `TOKENIZED` | derselbe Fehler | Unit | Pflicht nur für `identity`; nur bei `DETERMINISTIC` |
| Q8c | kein pseudonymisiertes Attribut, ohne `PseudonymKeyProvider` | Start gelingt | Unit | Pflicht immer |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-235` Nr. 1 und `SPEC-388` Nr. 1, Spalte Pflicht: `DETERMINISTIC` ohne Quelle scheitert | Q1, Q2, Q3 |
| `SPEC-235` Nr. 1: Wert ungleich `NONE` ohne die Ports nach `SPEC-236` scheitert | Q8a bis Q8c; `PseudonymVault` bindet die Basiskomposition immer; am Typ `identity` `SourcePseudonymEqualityDurchstichTest` |
| `SPEC-101`: Name des Ports im Fehler | Q1, Q8a, Q8b |
| `SPEC-388` Nr. 1: Pflicht mit `blf-policy` | Q1c, Q2 |
| `SPEC-388` Nr. 1: Policy und Engine getrennt gebunden, auch ohne `blf-policy` | Q4, Q4b; Übergabe an die Engine mit [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) |
| `SPEC-082`: Name `keys` mit `(`, auch nach Leerraum, Verweis `::keys`, jeder Empfänger, Zeile davor | Q5, Q5r |
| `SPEC-082`: Ausnahme der Deklaration nach `fun`, auch mit Typparametern; erlaubte Orte; `mac` erlaubt | Q5o, Q6, Q7 |
| `SPEC-082`: auch in der Komposition | Q5o |
| `SPEC-082`: mehr als nötig; Grenze beim Review | Ausnahme: Beschreibung der Grenze, steht im Sensor |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile a-check | Q5 bis Q6 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile „Test des Starts“ | Q1 bis Q3 |
| DoD Start / Architekturregel | Q1 bis Q4 und Q8 / Q5 bis Q7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Produktstand von
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt auf `main`.
Weitere Vorgänger gibt es nicht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Start und Architekturregel trennen sich.
- `in-progress` → `open` (blockiert): Der gepinnte a-check drückt die Ausnahme für `fun` nicht aus (Prüfung zuerst,
  §6); dann geht die Frage an den Architect.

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

- Kann das Muster in a-check „nicht nach `fun`“ nicht ausdrücken, ist die Regel so nicht baubar. Der Implementer prüft
  das als Erstes an Q6 — **Ausgang:** entfallen, das Muster ist ausdrückbar; Q5 und Q6 belegen es.
- Eine Testkomposition mit `DETERMINISTIC`-Typ ohne Quelle startet danach nicht mehr — **Ausgang:**
  entfallen. Beide E2E-Targets endeten auf `d57e566fa` mit Exit 0.
- Die Basiskomposition verlangte den `PseudonymKeyProvider` nur bei pseudonymisierten Attributen des Typs `identity`.
  `SPEC-235` Nr. 1 verlangt die Ports nach `SPEC-236` bei jeder solchen Definition. Nach dem Review schließt dieser
  Slice die Lücke selbst — **Ausgang:** entfallen, geschlossen mit Q8a bis Q8c.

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

**Closure, 2026-12-24.** Eine Installation mit einem stabil pseudonymisierten Attribut startet nur noch, wenn die Quelle
der Gleichheitsformen gebunden ist. Mit einem pseudonymisierten Attribut an irgendeinem Typ verlangt sie außerdem den
`PseudonymKeyProvider`. Der Fehler nennt den Port und kommt vor der ersten Verbindung. `make architecture-check` weist
jeden Aufruf von `keys` außerhalb der erlaubten Orte ab.

- **Was hat funktioniert:** Die Frage, ob a-check das Muster ausdrücken kann, war vor dem Bau am gepinnten Image
  geklärt. Review und Verifikation fanden an der Regel keinen Fehler.
- **Was ging anders als geplant:**
  - Die Prüfung steht vor dem Verbindungsvorrat statt im Startblock; dort wäre sie zu spät gekommen.
  - F-1: Die ältere Prüfung des `PseudonymKeyProvider` las allein den Typ `identity`. Der Slice schließt das mit. Sechs
    E2E-Klassen starteten ohne den Anbieter und binden ihn nun.
- **Läufe und Befunde:** Abschnitte unten. Der Gate-Nachweis und die drei Laufnachweise der E2E-Targets nennen
  `d57e566fa` mit sauberem Arbeitsbaum, kein Fehler, keiner übersprungen. Danach ändern sich allein Markdown-Dateien
  außerhalb der Referenzanwendung; nach `SPEC-542` Anm. 10 Nr. 6 b) gelten beide E2E-Läufe weiter. `stempel.sh check`
  nennt keine Einheit ohne gültigen Stempel.
- **Nachschau:** bestanden, nicht blockierend. N-1 ist mit der Closure behoben: `harness/sensors/test.md` nennt die
  Fälle zum Schlüsselanbieter und zur Anfrage ohne ausgelieferte Policy.
- **Auf `main`:** `make test`, `make spec-abdeckung` und `make gates` auf `cb3658e44` je Exit 0, ohne geänderte Dateien.
- **Übergaben:**
  - [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md):
    `PolicyQuellen.evaluation` ist gebunden und liegt im Dekorator, hat aber noch keinen Leser. slice-615 reicht sie an
    die Engine.
  - [slice-296](../done/slice-296-deklarierte-prozessereignisse-erzeugen.md)
    ändert ebenfalls `Basiskomposition.kt` und
    `soll.tsv`. Er geht als Zweiter nach `main`, führt beide zusammen und zieht die Sollform nach.
  - Architect, offen: `SPEC-082` sagt noch, das Review halte den Aufruf von `keys`, bis die Regel in `.a-check.yml`
    steht; sie steht jetzt dort. Unter „Mehr als nötig“ fehlen Deklarationen mit Klammer in den Typparametern oder mit
    dem Namen in Backticks (V-4). Der Sensor nennt beides.
- **Lerneintrag, benannte Lücke:** Die Spezifikation verlangt die Ports bei jeder solchen Typdefinition, die Prüfung las
  einen festen Typ. Kein Fall hatte einen eigenen Typ, deshalb blieb es seit dem 2026-12-09 unbemerkt. Der Start
  gelang, und erst das Schreiben des Attributs scheiterte. Q8a und Q8b benutzen einen eigenen Typ.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Gilt eine Pflicht für jeden Typ, benutzt mindestens ein Fall
  einen anderen Typ als `identity`.
- **Beobachtungs-Register:** Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-634.md) (F-1, V-1),
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-634.md) (F-1,
  V-5) und
  [Target-Zeile hinter dem Inhalt](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-634.md) (N-1).
  F-2, V-2 und V-4 ohne Eintrag: im Slice nachgetragen bzw. an den Architect.
- **Risiken aus §6:** alle drei entfallen; Begründung dort.

### Läufe

Vor dem Review, Basis `4ce502cbe`:

| Target | Commit | Exit |
|---|---|---|
| `make test`, `make contract-test`, `make integration-test`, `make spec-abdeckung` | `8f597fe37` | 0 |
| `make e2e-embedded` (276 Fälle) | `82f69a388` | 0 |
| `make gates` | `2b32a01ec` | 0 |

Abschlussläufe nach dem Merge von `main` (`8f21f8284`), nacheinander am 2026-12-24. Zwischen `a852790cc` und `d57e566fa`
ändern sich allein Stempel und Matrix, danach allein Markdown-Dateien.

| Target | Commit | Exit |
|---|---|---|
| `make process-proof-check` | `a852790cc` | 0 |
| `make test` | `a852790cc` | 0 |
| `make contract-test` | `a852790cc` | 0 |
| `make integration-test` (5 Einheiten aus gültigen Stempeln übernommen) | `a852790cc` | 0 |
| `make spec-abdeckung` | `a852790cc` | 0 |
| `make gates` | `d57e566fa` | 0 |
| `make e2e-embedded` (276 Fälle, keiner übersprungen) | `d57e566fa` | 0 |
| `make keycloak-e2e-embedded` (14 Fälle und der ganze Weg, keiner übersprungen) | `d57e566fa` | 0 |

### Befunde aus Review und Verifikation

- **F-1** ([Review](../../../reviews/2026-12-24-slice-634-review.md)), **V-3**
  ([Verifikation](../../../reviews/2026-12-24-slice-634-verifikation.md)): behoben mit `a1b8776df`, Zellen Q8a bis Q8c.
  Jede Mutation der Zellen ist rot. Sechs E2E-Klassen binden seitdem den `PseudonymKeyProvider` an, ihre Fälle sind
  unverändert.
- **F-2, V-4:** Der Sensor nennt den Quellsatz `src/messung`; die Grenze zu Typparametern und Backticks stand dort
  schon.
- **V-1:** behoben mit `a1b8776df`, Zelle Q4b. `true` statt des Schalters der Policy macht den Fall rot.
- **V-2:** die Tabellen oben.
- **V-5:** Name und KDoc des Falls sagen, dass die Voreinstellung eine Quelle bindet, nicht welche.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die Startprüfung, die
Referenzanwendung und die Architekturprüfung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23,
`BEO-ALL/festlegung-widerspricht-architekturregel-derselben-spezifikation`. Beim Bau am 2026-12-24 gegen das
[Register](../observations/README.md) wiederholt, dazu offen: `BEO-ALL/fitness-mutation-wirkungslos` (jede Mutation wird
vor dem Lauf auf Wirkung am Text geprüft) und `BEO-ALL/rot-bedingung-eines-falls-nicht-benannt` (Spalte „Rote
Mutation“ in §3).

Alle berührten Sub-Areas GF.
