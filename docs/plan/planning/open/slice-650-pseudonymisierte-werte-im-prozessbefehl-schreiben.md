# Slice slice-650: Pseudonymisierte Werte im Prozessbefehl schreiben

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
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 1 e) (2), Nr. 3 b) und e), Nr. 4 d) · `SPEC-236` Nr. 1, Nr. 7 b) und
Nr. 8 j) · `SPEC-237` Nr. 4 · `SPEC-388` Nr. 1 b) · `SPEC-242` (`PSEUDO-E2E-024`) — gelesen, nicht geändert.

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

**Ziel:** Ein Prozess setzt mit `CREATE_OBJECT` und `UPDATE_OBJECT` neue Werte pseudonymisierter Attribute. Der Schritt
prüft mit genau der Form, die er danach schreibt. Verwirft er den Befehl, bleibt im Tresor nichts zurück.

**Ist:** `prepare` und `apply` sind seit
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) getrennt. Ein neuer Wert
scheitert erst in `apply` mit `PSEUDONYMIZATION_UNAVAILABLE`, nachdem N gewählt ist.

**Herkunft:** aus [slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
herausgelöst.
Dieser baut den Schreibweg am Objektport; `prepare` braucht zusätzlich eine Formbildung, die nichts schreibt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein ungezählter Versuch bei Ausfall: Dieser Slice liefert den Code ohne Rückgriff auf O; das Zählen und Warten baut
  [slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md) danach.
- Keine echte Validierung am Schreibweg —
  [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md).
  Hier weist ein gestellter `MutationGuard` ab.
- Kein Wert auf der Ereignisgrundlage ohne Tresoreintrag (`PSEUDO-E2E-024` (f)) —
  [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md).
- Keine Szenarien `PSEUDO-E2E-024` (d) und (e) — sie brauchen Validierung und ungezählten Versuch;
  [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) trägt sie.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Prüfen und Schreiben getrennt:** `propose` nennt die vorgesehene Form und schreibt nichts, `record` schreibt
      genau diese; beides gilt nur in einer Transaktion. (P2, P4, P10)
- [ ] **Prozessbefehl:** Beide Befehle schreiben neue Werte; `prepare` prüft eigene Vorteile und Eindeutigkeit mit der
      vorgesehenen Form. Der Satz in
      [`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) „Einen neuen Wert
      eines pseudonymisierten Attributs, auch beim Anlegen, schreibt ein Befehl noch nicht“ fällt im selben Commit.
      (P1, P3, P5, P11 bis P13)
- [ ] **Konflikt und Ausfall:** Ein Konflikt der Pseudonymisierung wiederholt den ganzen Schritt samt Wahl genau
      einmal; ein Ausfall endet mit `PSEUDONYMIZATION_UNAVAILABLE` ohne Rückgriff auf O. (P6 bis P9, P14 bis P17)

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
- [ ] Ändert der Diff die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht; die Läufe an der Closure bleiben geschuldet.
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
| `blf-security`: `PseudonymWriteForms.kt` | update | `propose` und `record`; das Schreiben am Objektport bleibt |
| `blf-engine`: `EngineObjectWriter.kt`, `ObjectProcessObjectCommands.kt` | update | `prepare` bildet die Form vor `plan` und `checkRights`, `Prepared` trägt sie, `write` schreibt sie; `execute` bleibt `apply` nach `prepare` |
| `blf-process`: `ProcessKernel.kt` | update | `Conflicts` wiederholt heute jeden `CONFLICT` bis zur Höchstzahl; für den Konflikt der Pseudonymisierung gilt genau eine Wiederholung |
| `tools/repo/process-proof/soll.tsv` | update | Sollform der geänderten Klassen; das Delta wird vor dem Fortschreiben gelesen |
| `referenzanwendung`: `Basiskomposition.kt` | update | Formbildung am Prozessbefehl |
| `PseudonymWriteFormsTest.kt`, `ObjectProcessObjectCommandsTest.kt`, `ProcessKernelTest.kt` | update | Unit-Fälle; „ein pseudonymisiertes Attribut ist nie NO_EFFECT“ erwartet für einen neuen Wert danach die Wirkung |
| `ProzessStandwahlPostgresTest.kt`, Fixture mit Modell über ein pseudonymisiertes Attribut | update / neu | Zellen mit E |
| `docs/user/regelpakete.md` | update | Befehle schreiben neue Werte; Verhalten bei Ausfall |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 5 Dateien im Hauptcode, 5 in den Tests, 13 Zellen. **Gemeinsame Dateien:** `ProcessKernel.kt`,
`soll.tsv` und `Basiskomposition.kt` mit slice-633; `EngineObjectWriter.kt`, `ObjectProcessObjectCommands.kt` und
`Basiskomposition.kt` mit slice-302. Beide folgen auf diesen Slice.

**Matrix nach Klassen** (U ist `make test`, E `make e2e-embedded`; D ist ein stabiles Attribut (`DETERMINISTIC`), T ein
rückführbares (`TOKENIZED`); in den Spalten „Klasse“ und „Erwartung“ ist U die auslösende Person):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `CREATE_OBJECT` und `UPDATE_OBJECT`, je mit D und T und neuem Wert; gespeicherter Wert erneut | wirkt; neue Version, nie `NO_EFFECT` | U, E | Abweisung wie heute; gleicher Wert ohne Version |
| P2 | `prepare` allein, je D, T mit und ohne Eintrag, ohne Siegelzeile | kein Eintrag, keine Zeile, keine Referenz, keine Form; `apply` schreibt sie | U | `prepare` ruft die schreibende Formbildung |
| P3 | `PSEUDO-E2E-024` (a): N setzt den Klartext, den die Identität von U trägt, O einen anderen | `OWN_ADVANTAGE_REJECTED` für N, es wirkt O | U, E | `prepare` prüft stets mit einem neuen Token |
| P4 | `PSEUDO-E2E-024` (b): N setzt einen Klartext ohne Eintrag, ohne Vorteil für U | gespeicherte Form bytegleich mit der in `after` geprüften, ein Eintrag mit Zahl 1 | U, E | `apply` bildet die Form neu |
| P5 | `PSEUDO-E2E-024` (c): kein Eintrag, keine Siegelzeile; N setzt X und ein gewöhnliches Attribut zu Gunsten von U, O ein unbeteiligtes | es wirkt O; danach weder Eintrag noch Siegelzeile | U, E | `prepare` legt Eintrag oder Zeile an |
| P6 | `PSEUDO-E2E-024` (d): N setzt statt X das Attribut Y (T), das **kein Modell liest**; Klartext ohne Eintrag; eine Validierung verlangt **`ne`** zwischen Y des Objekts und Y eines verbundenen Objekts V; zwischen `prepare` und `apply` schreibt eine zweite Transaktion denselben Klartext in Y von V fest | kein Teilzustand des ersten Durchlaufs; der Schritt läuft genau einmal neu, mit der Form des fremden Eintrags; die Validierung weist ab, Y bleibt, Zahl bleibt 1 | U mit gestellter Validierung am `MutationGuard`; E erst mit echter Validierung, siehe Satztabelle | `apply` übernimmt das fremde Token ohne neue Prüfung |
| P7 | `PSEUDO-E2E-024` (e): wie P4, kein nutzbarer Siegelschlüssel, danach wieder | `PSEUDONYMIZATION_UNAVAILABLE` aus `prepare`, kein Rückgriff auf O, kein Teilzustand; nach der Behebung wirkt N einmal | U; ungezählter Versuch siehe Satztabelle | ein Ausfall löst den Rückgriff auf O aus |
| P8 | Schlüssel oder Tresor fallen erst in `apply` aus | wie P7, kein Rückgriff | U | Rückgriff nach begonnener Wirkung |
| P9 | Konflikt in `apply` an Siegelzeile, Suchschlüssel, Token; nach dem ersten Durchlauf ändert eine fremde Transaktion die Wahl; zweiter Konflikt | der ganze Schritt samt Wahl läuft genau einmal neu und wählt neu; danach `PSEUDONYMIZATION_UNAVAILABLE` | U | allein `apply` wird wiederholt; Wiederholung bis zur allgemeinen Höchstzahl |
| P14 | Eine gemeinsame Wiederholung: Siegelzeile, dann Suchschlüssel; Siegelzeile, dann Token in `record` | je `PSEUDONYMIZATION_UNAVAILABLE` nach zwei Durchläufen, kein Teilzustand; der erste Teil ist `PSEUDO-E2E-024` (h) | U, E | jede Ursache wird für sich einmal wiederholt |
| P15 | Konflikt an der Siegelzeile, in der Wiederholung ein Deadlock, danach Erfolg | der Schritt gelingt im dritten Durchlauf; der Deadlock folgt `SPEC-441` Nr. 2 e), alle Durchläufe zählen gegen dessen Höchstzahl | U | jeder zweite Konflikt endet mit `PSEUDONYMIZATION_UNAVAILABLE` |
| P17 | Erster Konflikt der Pseudonymisierung im letzten erlaubten Durchlauf: nach vier Deadlocks; mit `TRANSACTION_MAX_ATTEMPTS` 1 (`PSEUDO-E2E-024` (h), zweiter Lauf) | `PERSISTENCE_UNAVAILABLE` ohne weiteren Durchlauf und ohne Teilzustand | U; der zweite Teil auch E | Durchlauf über die Höchstzahl; Code `PSEUDONYMIZATION_UNAVAILABLE` |
| P16 | Token schon vergeben: beim Ziehen in `propose`; erst in `record`, weil es zwischen `propose` und `record` vergeben wurde | neues Token im selben Durchlauf, keine Wiederholung; der Schritt läuft genau einmal neu und zieht dann ein neues Token | U | `propose` meldet einen Konflikt; `record` schreibt ein anderes als das geprüfte Token |
| P10 | vorbereitete Form in einer anderen Transaktion oder an einem fremden Writer benutzt; Textausgabe des Vorbereiteten | abgewiesen ohne Wirkung; ohne Klartext | U | vorbereiteter Befehl ist übertragbar |
| P11 | Befehl aus einer Activity (`execute`) mit neuem Wert, je D und T | wirkt wie P1 mit denselben Prüfungen | U | `execute` umgeht die Vorbereitung |
| P12 | `PSEUDO-E2E-024` (g): wie P3 mit D; die Identität von U trägt ihren Wert allein mit einer Form unter S1, danach ist S2 aktiv und S1 lesbar; zweiter Lauf mit einem Klartext, den keine Identität trägt | `OWN_ADVANTAGE_REJECTED` für N, es wirkt O; im zweiten Lauf wirkt N, und die gespeicherten Gleichheitsformen sind die der Prüfung | U, E | `propose` nennt allein die Form des aktiven Schlüssels; `propose` nennt keine Gleichheitsformen |
| P13 | Eindeutigkeit im Prozessbefehl: Klartext eines anderen Objekts, je D unter anderem Schlüssel und T | `UNIQUENESS_VIOLATED` schon in `prepare`, ohne Ereignis und ohne Tresorzustand | U | Prüfung erst in `apply`; Prüfung gegen die aktive Form allein |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-236` Nr. 1: `propose` schreibt nichts, nennt Form und bei D die Gleichheitsformen, sperrt und prüft zuerst die Siegelzeile | P2, P12; Ausfall P7 |
| `SPEC-236` Nr. 1: Eintrag gebunden nach Nr. 8 j), dessen Form ist die vorgesehene; ohne Eintrag ein neues Token | P3, P4 |
| `SPEC-236` Nr. 1: fehlende Zeile legt erst `record` an | P2, P5 |
| `SPEC-236` Nr. 1: `record` liefert stets die vorgesehene Form; Treffer auf Vorhandenes rollt zurück und wiederholt | P4, P6, P9 |
| `SPEC-236` Nr. 1: gilt allein in seiner Transaktion, gibt den Klartext nicht preis | P10 |
| `SPEC-237` Nr. 4: neues Token bei `record` erst in der Wiederholung | P9, P16 |
| `SPEC-237` Nr. 4: Suchschlüssel, Siegelzeile und Token teilen sich eine Wiederholung; jeder andere Fehler folgt `SPEC-441` Nr. 2 e) | P14, P15 |
| `SPEC-237` Nr. 4: erster Konflikt im letzten erlaubten Durchlauf | P17 |
| `PSEUDO-E2E-024` (h) | P14, P17 mit E |
| `SPEC-388` Nr. 1 b), `SPEC-235` Nr. 4: `afterEqualityForms` vor der Prüfung auf eigene Vorteile | P12 |
| `SPEC-253` Nr. 6 am Prozessbefehl | P13 |
| `SPEC-401` Nr. 1 e) (2): pseudonymisiertes Attribut zulässig, nie `NO_EFFECT` | P1 |
| `SPEC-401` Nr. 3 b): `propose` vor den Prüfungen, `record` in `apply` | P2 bis P5, P12 |
| `SPEC-401` Nr. 3 b): Ausfall in Vorbereitung oder `apply` ohne Rückgriff | P7, P8 |
| `SPEC-401` Nr. 3 b): Wiederholung umfasst den ganzen Schritt samt Wahl | P6, P9 |
| `SPEC-401` Nr. 3 b): `execute` außerhalb der Standwahl | P11 |
| `SPEC-401` Nr. 3 e) (3): Ausfall ist kein Versuch | Ausnahme: slice-633; der Code entsteht in P7 bis P9 |
| `SPEC-401` Nr. 4 d): Rückgriff auf O allein bei `OWN_ADVANTAGE_REJECTED`; verworfener Versuch schreibt nichts | P3, P5, P7 |
| `SPEC-401` Nr. 4 a) (2): Auswerten auf der Ereignisgrundlage legt keine Form an | Ausnahme: slice-641 |
| `PSEUDO-E2E-024` (a), (b), (c), (g) | P3, P4, P5, P12 mit E |
| `PSEUDO-E2E-024` (d), (e) | P6, P7 mit U; als Szenario slice-636 |
| `PSEUDO-E2E-024` (f) | Ausnahme: slice-641 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 1 (`VLT-CT-07` und `VLT-CT-01` bis `-06`) | Vorleistung: slice-638; hier bleiben sie grün (`make contract-test`, `make integration-test-blf-persistence-postgresql`) |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 2 (geschriebene Version, Referenzen, gemeinsamer Commit und Rollback, Wiederholung) | Prozessweg: P1, P4 mit E, P9 mit U; Objektport: slice-317; Lauf: slice-280 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 3 (Signaturen, Matrix, Gates) | `make gates`, `make spec-abdeckung` |
| DoD Prüfen und Schreiben getrennt / Prozessbefehl / Konflikt und Ausfall | P2, P4, P10 / P1, P3, P5, P11 bis P13 / P6 bis P9, P14 bis P17 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-317](../in-progress/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
liegt in `done/` (erfüllt am 2026-12-23), und der Architect hat zwei Befunde aus dessen
[Code-Review](../../../reviews/2026-12-23-slice-317-review.md) entschieden: F-7 (`SPEC-366` Nr. 1 a), Bezug von „Dieses
Nachher“) und F-8 (`SPEC-239` Nr. 4 b), Code bei Ausfall des Tresors in der Datenhaltung). Ort der Entscheidung ist die
Historie der Spezifikation oder, wenn der Text bleibt, §3 dieses Plans. Danach folgen
[slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
und der Prozessanschluss von [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): P9 geht mit `ProcessKernel.kt` und `soll.tsv` in einen eigenen Slice vor slice-633.
- `in-progress` → `open` (blockiert): Die vorgesehene Form lässt sich nicht bilden, ohne in den Tresor zu schreiben.

**Konflikt erkennen:** Eine Änderung am Port braucht es nicht. Den Konflikt stellt das Framework selbst fest und
kennzeichnet ihn über `cause` von `TransactionFailed`; daran unterscheidet ihn der Prozesskern vom gewöhnlichen
`CONFLICT`.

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

- Zwischen `prepare` und `apply` hält der Schritt die Siegelzeile geteilt; ein wartender Abgleich des Schlüssels wartet
  so lange mit — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-security`,
`blf-engine`, `blf-process` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`.

Alle berührten Sub-Areas GF.
