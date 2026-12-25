# Slice slice-785: Provisionierungsaufträge in der festgelegten Sperrfolge bearbeiten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 6 · `SPEC-441` Nr. 2 und Nr. 3 · `SPEC-119` Nr. 3 · `SPEC-210` · `SPEC-301`
Nr. 1 f) und Nr. 6 a) · `SPEC-365` Nr. 3 · `SPEC-057` (`SEC-31` (c)) — im Slice nicht geändert; die Sätze zu `SPEC-386`
Nr. 6, `SPEC-301` und `SPEC-210` legt der Architect vorher fest (§4).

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

**Ziel:** Jede ändernde Transaktion von `PROVISIONING_ORDER` sperrt den Rechtezähler zuerst und danach Objektzeilen,
Paar, Auftrag und Nachweis der Anlage in der Reihenfolge nach `SPEC-386` Nr. 6, sodass sie weder mit einem Befehl noch
mit dem Abschluss einer Activity in einen Deadlock gerät, und gibt nach einer Sperre des Mandanten keinen Zielaufruf
mehr frei.

**Herkunft:** Befund F-1 des [Reviews zu den Sperren im Abschluss einer
Activity](../../../reviews/2026-12-25-spec-462-sperren-review.md).

**Ist, gelesen am 2026-12-25** (kein Deadlock ist nachgestellt):

1. **Rechtezähler fehlt.** Keine Transaktion von `OrderProcessor` sperrt ihn (`SPEC-386` Nr. 6).
2. **Die Zeilen stehen verkehrt.** Der Worker sperrt den Auftrag, dann das Paar, dann `account`. Das Überholen
   (`DesiredStateRecorder` · `record`) sperrt nach den Objektzeilen das Paar, dann den Auftrag. Zwei geteilte Sperren
   schließen einander nicht aus: Bei einem gewöhnlichen einzelnen Befehl bliebe der Deadlock auch mit geteiltem
   Rechtezähler. Behoben ist er erst, wenn alle dieselbe Folge nehmen.
3. **Eine Transaktion braucht womöglich mehr als die geteilte Sperre.** Das Ergebnis `VERIFIED` schreibt `account` und
   `account_of`. Liest das aktive Modell oder eine Regel sie als rechterelevant, verlangt `SPEC-386` Nr. 6 die Erhöhung.

Kein Deadlock liefert heute ein falsches Ergebnis; er kostet eine Wiederholung. Die Übernahme (`claim`) wiederholt nie:
Sie lässt den Auftrag bis zum nächsten Lauf liegen, auch einen Entzug.

**Sperre des Mandanten während eines laufenden Versuchs:**

- **Verlangt:** `SPEC-301` Nr. 6 a) sagt ohne Ausnahme „kein Zielaufruf findet statt“ und „Aufträge … bleiben
  unverändert“; `SEC-31` (c) prüft beides, und
  [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) lässt Aufträge ruhen, auch Entzüge.
  Das gilt also auch für einen begonnenen Versuch; ausgeführt ist es nirgends. `SPEC-450` Nr. 6 b) und `SPEC-119` Nr. 3
  zählen auf, was `beforeWrite` prüft, und nennen den Mandanten nicht.
- **Code:** `OrderProcessor` liest den Mandanten allein bei der Auswahl fälliger Aufträge (`runTenant`), für die ganze
  Gruppe einmal. `beforeWrite` prüft vor jedem schreibenden Aufruf Ausnehmung, Überholung und Lease, nicht den
  Mandanten. Auch die übrigen Aufträge der Gruppe laufen nach einer Sperre weiter.
- **Günstig:** `beforeWrite` öffnet unmittelbar vor jedem schreibenden Aufruf schon eine Transaktion, die die Lease
  verlängert. Dort steht die Prüfung ohne zusätzliche Transaktion.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `account` über `ObjectWriter` schreiben und den Bedarf der Erhöhung genau bestimmen —
  [slice-190](slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md).
- Umzug auf die Bibliothek — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) übernimmt die
  Reihenfolge und die Zellen.
- Keine Prüfung des Mandanten in der Bibliothek `blf-provisioning` —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) (Zelle ZL-13).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Rechtezähler:** Jede ändernde Transaktion sperrt ihn als erste Anweisung. P1 bis P3 und P8 sind belegt, ihre
      Mutationen rot.
- [ ] **Folge der Zeilen:** Worker, Überholen und Löschen sperren in derselben Folge. P4 bis P6 sind belegt.
- [ ] **Zielaufruf und Mandant:** Kein Zielaufruf hält eine Sperre, und nach einer Sperre des Mandanten wird keiner mehr
      freigegeben. P7 und P10 bis P13 sind belegt, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [ ] Die Messwerte zu P9 stehen in der Closure-Notiz.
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
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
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
| `OrderProcessor.kt` · `claim`, `releaseUnbound`, `whileLeased`, `recordDelivered`, `writeTransition` | update | ein gemeinsamer Eingang für ändernde Transaktionen, der den Rechtezähler sperrt; danach den Mandantensatz geteilt sperrt und bei jedem Zustand außer `ACTIVE` nichts schreibt (Ausnahme: `recordDelivered`, allein Nachweis und Paar); dieselbe Prüfung in eigener kurzer Transaktion am Anfang von `read`; Paar vor Auftrag; `claim` und `releaseUnbound` wiederholen bei `CONFLICT` wie die übrigen |
| `OrderWriter.kt`, `Accounts.kt` | update | Objektzeile, Paar, Auftrag, Nachweis in dieser Folge sperren, bevor geschrieben wird; das Schreiben bleibt an der `leaseVersion` |
| `OrderStateMachine.kt` · `claim` | update | Ablauf der Lease nach einer Sperre zählt nicht als lesende Wiederholung |
| `ProvisioningMutationParticipant.kt` · `replayDeletion`, Löschen des Quellobjekts | update | Paar vor Auftrag |
| `Basiskomposition.kt` | update | `CounterStore` an `OrderProcessor` |
| Fälle in `open-iam-provisioning/src/test/`, ein Fall gegen PostgreSQL in `referenzanwendung/src/durchstich/` | neu | Zellen der Matrix |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Art der Sperre:** geteilt; erhöhend allein, wenn die Transaktion `account` oder `account_of` ändert. Sie liest
Paar und Konto vorab ohne Sperre, bestimmt daraus, ob sich etwas ändert, und vergleicht nach den Sperren. Zeigt sich
eine Änderung erst dann, beginnt sie mit erhöhender Sperre neu. Ein `VERIFIED` ohne Änderung am Konto bleibt geteilt.

**Warum nicht `ObjectWriter.prepare`** (am Code geprüft): Es nimmt `account` an und beantwortet den Bedarf für dessen
Attribute, genügt aber aus drei Gründen nicht:

- Für Relationen fragt es nichts: `EngineObjectWriter.prepare` übergibt eine leere Menge, `account_of` bleibt offen. Die
  Frage dazu, `prepareRelation`, ist `internal`.
- Es liefert allein die Art der Sperre. Die gelesenen Stände, die nach der Sperre zu vergleichen sind, und der Vergleich
  selbst (`ObjectMutationRights.verify`) bleiben in `blf-engine`.
- `ObjectComponent` bildet den Schreiber privat; die Komposition kann ihn `OrderProcessor` heute nicht reichen.

Die genaue Bestimmung braucht also eine Erweiterung des Vertrags. Sie gehört zu
[slice-190](slice-190-anwendungsfaelle-des-fuehrenden-moduls-ueber-objectwriter-mit-version-des-snapshots.md), der
`account` ohnehin über `ObjectWriter` schreibt; bis dahin erhöht der Worker bei jeder Änderung am Konto. Das ist sicher
und kostet Durchsatz allein bei neuen und geänderten Konten.

Lesende Transaktionen (`superseded`, `refreshEvidence`, die Auswahl fälliger Aufträge) ändern nichts und sperren den
Rechtezähler nicht.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | je ändernde Transaktion ein Lauf: Übernahme; Verwerfen, Quarantäne und Warten in der Übernahme; ungebundenes Ziel; Nachweis vor der Anlage; gelieferte Kennung mit und ohne Lease; `activationPending`; jedes Ergebnis; `VERIFIED`; Folgetransaktion nach gescheitertem `VERIFIED` | erste Speicheroperation ist die Sperre des Rechtezählers im Mandanten des Auftrags | Unit | je Transaktion: Sperre entfällt; Sperre erst nach der ersten Lesung |
| P2 | `VERIFIED` legt `account` und `account_of` an; ändert allein ein Attribut; ersetzt `account_of`; lässt beides gleich; jedes andere Ergebnis | erhöhend in den ersten drei, sonst geteilt | Unit | stets geteilt; stets erhöhend; allein bei der Anlage erhöhend |
| P3 | das Konto ändert sich zwischen der Lesung vorab und den Sperren, sodass erst danach etwas zu schreiben ist | Neubeginn mit erhöhender Sperre, kein Schreiben unter geteilter | Unit | Vergleich nach der Sperre entfällt |
| P4 | Aufzeichnung der Sperren je Transaktion aus P1, beim Überholen und beim Löschen des Quellobjekts | Folge Rechtezähler, Mandantensatz, Objektzeile, Paar, Auftrag, Nachweis, Kettenkopf | Unit | Auftrag vor Paar; Paar vor Objektzeile |
| P5 | **nachgestellter Deadlock,** einzelner Befehl: Übernahme eines Auftrags, während `UPDATE_OBJECT` ihn überholt; beide halten nach ihrer ersten Zeilensperre an, in beiden Folgen | beide schreiben fest, kein `CONFLICT`; der überholte Auftrag ist `DISCARDED` oder seine Lease verloren, genau ein offener Auftrag bleibt | Integration mit PostgreSQL | Auftrag vor Paar im Worker, Rechtezähler bleibt geteilt |
| P6 | wie P5 mit `VERIFIED` samt Konto gegen das Überholen; mit dem Abschluss einer Activity mit zwei Befehlen, sobald [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) in `done/` liegt, sonst mit einer Transaktion, die den Rechtezähler ausschließlich hält | kein Deadlock; der Worker wartet, bis der andere festschreibt | Integration mit PostgreSQL | Objektzeile nach Paar; Rechtezähler fehlt |
| P7 | **langer Zielaufruf,** je in `find`, `apply` und vor der Antwort angehalten: Rolle zuweisen, Regelpaket aktivieren, denselben Auftrag überholen | alles schreibt fest, bevor der Zielaufruf endet; keine offene Transaktion des Workers; danach verwirft der Lauf sein überholtes Ergebnis | Unit, E2E | Zielaufruf in der Transaktion; Sperre über den Aufruf gehalten |
| P8 | `CONFLICT` in Übernahme und ungebundenem Ziel: einmal, bis zur Höchstzahl | wiederholt, der Auftrag ist im selben Lauf übernommen; bei der Höchstzahl unverändert und im nächsten Lauf wieder fällig, der nächste Auftrag läuft | Unit | `claim` gibt nach dem ersten `CONFLICT` auf |
| P10 | **gesperrter Mandant:** Sperre nach der Auswahl, vor der Übernahme, je `SUSPENDED` und `DELETION_PENDING`; danach Aufheben; daneben ein Mandant dahinter | keine Übernahme, kein Zielaufruf, Auftrag samt `leaseVersion` und Zählern unverändert, `processed` 0; nach dem Aufheben läuft er; der Mandant dahinter wird bearbeitet | Unit, Integration mit PostgreSQL | Mandant allein bei der Auswahl geprüft; Mandantensatz ohne Sperre gelesen |
| P11 | **laufender Versuch:** Sperre je (a) vor dem ersten Lesen, (b) nach dem Lesen, vor dem ersten schreibenden Aufruf, (c) zwischen zwei schreibenden Aufrufen, (d) nach dem letzten, vor dem Lesen danach, (e) nach diesem Lesen, vor dem Ergebnis; je `SUSPENDED` und `DELETION_PENDING`; dazu ein zweiter Auftrag derselben Gruppe; ein Entzug und eine Erweiterung | kein weiterer Zielaufruf, `beforeWrite` ist `STOP`; Auftrag samt Zählern, Paar und Konto wie vor der Sperre, kein Ereignis; der zweite Auftrag wird nicht übernommen; nach dem Aufheben und Ablauf der Lease liest ein Worker zuerst, der Auftrag wird `VERIFIED`, jede Wirkung entsteht einmal | Unit; (b) und (c) E2E | je Stelle: Prüfung entfällt; Prüfung allein vor dem ersten schreibenden Aufruf; Ergebnis trotz Sperre geschrieben |
| P12 | Sperre, während die Antwort auf eine Anlage aussteht, an einem Ziel ohne Kennzeichen; dasselbe mit Active Directory | Kennung und `activationPending` stehen an Nachweis und Paar, der Auftrag ist unverändert; nach dem Aufheben genau ein Konto, als eigenes erkannt | Unit | Kennung verworfen; Auftrag mitgeschrieben |
| P13 | `readRetries` auf der Höchstzahl, Sperre während der Lease vor dem ersten schreibenden Aufruf, Aufheben; Gegenlauf: Sperre begann und endete vor der Übernahme, dann Absturz | der Auftrag läuft weiter, `readRetries` unverändert; im Gegenlauf `QUARANTINED` mit `RETRIES_EXHAUSTED` | Unit | Ablauf zählt; jede Sperre in `locks` zählt |
| P9 | **Durchsatz:** gleicher Bestand an Aufträgen mit einem Zielfake ohne Wartezeit, ein und zwei Replikate, daneben gewöhnliche Änderungen; vor und nach der Änderung; je mit neuen Konten und mit unveränderten | Bericht mit Aufträgen je Sekunde, Haltezeit und Wartezeit am Rechtezähler; gleiche Endstände. Kein Zielwert: Die Spezifikation nennt für Aufträge keinen | Messlauf außerhalb der Gates, je Konfiguration fünf Läufe, Median | — |

**Grenze, unvermeidbar:** Zwischen dem Commit von `beforeWrite` und dem Senden kann die Sperre festschreiben. Der Aufruf
wirkt dann noch, regulär längstens Verbindungs- plus Anfragezeitgrenze nach der Freigabe. Schließen ließe sich das
allein mit einer Sperre des Mandantensatzes über den Zielaufruf; dann wartete das Sperren des Mandanten
auf ein fremdes System.
P11 prüft deshalb Aufrufe, die nach dem Commit der Sperre freigegeben würden, nicht solche davor.

P5 und P6 halten beide Seiten über Haltepunkte an, ohne Wartezeit (`SOLID-ZEIT-01`). Fällt der Durchsatz mit
unveränderten Konten in P9 um mehr als ein Zehntel, geht der Befund vor der Closure an den Architect.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-386` Nr. 6: Rechtezähler zuerst | P1 |
| `SPEC-386` Nr. 6: Erhöhung | P2, P3 |
| `SPEC-386` Nr. 6: Reihenfolge der Zeilen | P4 bis P6 |
| `SPEC-301` Nr. 6 a): keine Übernahme im gesperrten Mandanten | P10 |
| `SPEC-301` Nr. 6 a) (1): laufender Versuch; `SPEC-301` Nr. 1 f), `SPEC-210`: Zählung | P11, P13 |
| `SPEC-301` Nr. 6 a) (2): Beleg einer Anlage | P12 |
| `SPEC-301` Nr. 6 a) (3): Grenze | Ausnahme: hingenommen, unter der Matrix |
| `SEC-31` (c), Teil Zielaufruf | P10, P11 |
| `SPEC-441` Nr. 2 e): Wiederholung bei `CONFLICT` | P8 |
| `SPEC-441` Nr. 2 f): kein Aufruf nach außen in der Transaktion | P7 |
| DoD Rechtezähler / Folge der Zeilen / Zielaufruf und Mandant | P1 bis P3, P8 / P4 bis P6 / P7, P10 bis P13 |
| Messwerte | P9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Auf `main` nennt `SPEC-386` Nr. 6 Zielpaare, deren Aufträge und Nachweise der Anlage
in der Reihenfolge der Sperren und die Erhöhung, wenn der Bedarf nicht bestimmbar ist. `SPEC-301` Nr. 6 a) (1) bis (3)
und Nr. 1 f) und `SPEC-210` nennen die Sperre des Mandanten während eines laufenden Versuchs; Nr. 6 a) (2), den Beleg
einer Anlage, hat der Nutzer bestätigt.

**Start** (`next` → `in-progress`): Kein Slice in `in-progress/` nennt in §3 `open-iam-provisioning` (Ort: die Pläne in
`in-progress/`), auch nicht [slice-777](slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md): Er
ändert `runDue` derselben Klasse. Ein Planreview dieses Slice liegt unter `docs/reviews/` und ist eingearbeitet, und der
Nutzer gibt den Bau eigens frei.

**Reihenfolge zu [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md):** davor; dessen Bindung an
die übrigen Slices von `open-iam-provisioning` gilt für diesen nicht. Beginnt
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) vorher, entfällt dieser Slice, und P1 bis P13
gehen in dessen Matrix. [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) wartet nicht auf ihn.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): P11 bis P13 gehen als eigener Slice unmittelbar danach; P10 bleibt. Oder die Folge
  der Zeilen verlangt einen Umbau von `Accounts` über das Sperren hinaus.
- `in-progress` → `open`: Eine Transaktion kennt ihr Paar erst, nachdem sie den Auftrag gesperrt hat.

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

- Ein Zielaufruf, der vor dem Commit der Sperre freigegeben ist, wirkt noch danach (Grenze in §3). — **Ausgang:** bei
  der Closure.
- Der Rechtezähler kann den Durchsatz senken; P9 misst es. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-provisioning` und
die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/uebergebener-befund-ohne-traeger` und
`BEO-ALL/tragende-stelle-ohne-fall`.

Alle berührten Sub-Areas GF.
