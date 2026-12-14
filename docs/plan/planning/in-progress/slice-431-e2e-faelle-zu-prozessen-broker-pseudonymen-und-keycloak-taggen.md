# Slice slice-431: E2E-Fälle zu Prozessen, Broker, Pseudonymen, Keycloak taggen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Accepted; Nr. 1 f) und
Nr. 5) · [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (Nr. 4) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).

**Berührte Spec-Stellen:** —

**Verantwortlich:** Codex (Implementer, Zweig `slice-431`).

**Autor:** Claude (Planner, Schnitt aus
[slice-410](../done/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md)). **Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die E2E-Fälle der Referenzanwendung zu Prozessen, Prozesskorrelation, Nachrichteneingang, Pseudonymschlüsseln
und zum Keycloak-Ziel tragen ihr Szenario und ihre Anforderung als `@spec`: elf Dateien mit 56 Fällen (`ProzessTest`,
`ProzessArbeitsTest`, `ProzessBrokerDurchstichTest`, `ProzessKorrelationDurchstichTest`,
`ProzessLadeauditDurchstichTest`, `BrokerIntakePostgresTest`, `PseudonymKeyStoreDurchstichTest`,
`PostgresPseudonymVaultDurchstichTest`, `KeycloakDurchstichTest`, `GanzerWegTest` und
`BetreibergebundenesKeycloakZielTest`; die zwei Dateien mit den Tags `keycloak` und `ganzer-weg`,
`KeycloakDurchstichTest` und `GanzerWegTest`, laufen in `make keycloak-e2e-embedded`. Die übrigen neun laufen in
`make e2e-embedded`).

**Übernimmt:** `slice-410` (der Teil, den §3 nennt; die übrigen Teile tragen die Slices der Welle, die §3 in der
Tabelle der Abgrenzung nennt).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Tags in den zwei Dateien ohne Fall im Quellsatz `src/durchstich` (`BrokerIntakePostgresFixture.kt`,
  `BrokerDigestProbe.kt`) — sie sind Hilfsdateien; ein Tag an einer Klasse ohne Fall gilt für keinen Fall und das
  Werkzeug meldet ihn als Hinweis.
- Keine neuen Fälle und keine geänderten Assertions — der Slice ändert nur Kommentare und KDoc
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5). Ein Fall, den kein
  Szenario des Katalogs trägt, bleibt ohne Katalog-Kennung; §7 nennt ihn.
- Kein neues Szenario im Katalog der Spezifikation und keine Änderung an `make e2e-report` — der Katalog ist
  Fortschreibung des Architects; der Slice meldet, was fehlt (Spec-Lücke mit Träger), und erfindet keine Kennung.
- Kein Verschieben eines Falls in eine andere Teststufe — das ist Umbau und gehört in einen Slice nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md), nicht in ein Nachtaggen.
- Kein Ergebnis der E2E-Fälle in der Matrix der Festlegungen — Art E2E zählt getaggt, nicht bestanden
  ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3 c)); das Ergebnis je
  Szenario liefert `make e2e-report`, die Aufnahme in die Matrix trägt
  [slice-432](../open/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
- Kein strenger Modus — Re-Evaluierungs-Trigger der ADR, nach dem letzten Nachtag-Slice.
- Die verbleibenden Unit-Testkommentare unter `referenzanwendung/src/test` übernimmt
  [slice-459](../open/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md)
  nach Slice 353. Die E2E-Zuordnung unter `src/durchstich` hat einen eigenen Start-Trigger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Tags: Jeder Fall der elf Dateien unter `src/durchstich`, den ein Szenario des Katalogs trägt, trägt `@spec` mit
      Anforderung (`LH-FA-<NN>` mit Kriterium) und der Katalog-Kennung seines Szenarios
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); jeder andere Fall bleibt ohne Katalog-Kennung
      und steht mit Datei in §7.
- [ ] Matrix und Bericht: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form, die Matrix liegt mit Commit vor;
      `make e2e-report` meldet den Befund `ohne-szenario` allein für die Fälle, die §7 als ohne Szenario nennt, und
      keinen Befund `nicht-ausgefuehrt` für einen Fall dieses Slice.
- [ ] Läufe: `make gates` grün; die Stempel sind committet; jedes bestehende E2E-Target nach `SPEC-542` Anm. 10 Nr. 1
      ist auf dem Stand grün, der nach `main` geht
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); Exit und Commit in §7);
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel. Bei einem Befund
      fährt die Closure `make integration-test` und committet die entstandenen Stempel.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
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
| 11 Dateien unter `referenzanwendung/src/durchstich/kotlin/…/referenzanwendung/` (Liste in §1) | update | Tag-Form, Anforderung und Szenario nach Nr. 1 f) und Nr. 5 der ADR; nur KDoc und Kommentare |
| `harness/sensors/e2e-report.md` | update | Als letzter E2E-Nachtag-Slice den Satz zum Bestand ohne Tags auf den Ist-Stand bringen |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig |
| `stempel/` | update | Stempel der Einheiten, deren Eingang sich mit den Kommentaren ändert (`AGENTS.md` §3.8) |

**Dateien des Gegenstands** — am gepushten Planstand `7a8e195b7` mit `git ls-files` über die in §1
genannten Dateien und die Hilfsdateien daneben in `referenzanwendung/src/durchstich` (`.kt` und `.java`); Fälle sind die
Zeilen mit `@Test`, `@TestFactory`, `@ParameterizedTest` oder `@RepeatedTest` am Zeilenanfang, Kennungen die `LH-`,
`SPEC-` und Katalog-Kennungen im Text der Datei. Summe: 11 Dateien mit Fall (56 Fälle), davon 0 mit `@spec` (0 Fälle), 4
mit Kennung im Kommentar (34) und 7 ohne Kennung (22); 2 Hilfsdateien ohne Fall. Der Lauf misst am Start neu (Schritt 12
von `implement-slice.md`); weicht die Messung ab, gilt sie, und §1 und die DoD ziehen im selben Commit nach.

| Datei | Fälle | `@spec`-Zeilen | Kennungen im Kommentar | erwartete Festlegungen |
|---|---|---|---|---|
| `ProzessTest.kt` | 17 | 0 | [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) SPEC-268 SPEC-401 SPEC-465 | Prozessanlage und Wiederholung `SPEC-124`, Rollenbefehle `SPEC-401`/`SPEC-309`, Hülle `SPEC-465`, Lese- und Ausführungsports `SPEC-491`/`SPEC-454`, Warteschritte `SPEC-462` |
| `ProzessArbeitsTest.kt` | 3 | 0 | — | Wake und Wiederaufnahme `SPEC-454`, vorgemerkte Ereignisse und Frist `SPEC-462` |
| `ProzessBrokerDurchstichTest.kt` | 2 | 0 | — | Rollen und Quittung `SPEC-429`, Aufbewahrungsfrist und Urheberspur `SPEC-402`, Prozessanlage `SPEC-124` |
| `ProzessKorrelationDurchstichTest.kt` | 4 | 0 | SPEC-042 | Form, Bestand und Vergleich `SPEC-042` h), Vormerkung und Verbrauch `SPEC-462` |
| `ProzessLadeauditDurchstichTest.kt` | 4 | 0 | — | Ladeabweisung `SPEC-041`, gültige Lease und Ergebnis des Schritts `SPEC-454` |
| `BrokerIntakePostgresTest.kt` | 6 | 0 | — | Rollen und Quittung `SPEC-429`, Erklärung `SPEC-492`, Spur `SPEC-402`, Transaktionsgrenzen `SPEC-026`/`SPEC-441` und `SPEC-428` |
| `PseudonymKeyStoreDurchstichTest.kt` | 2 | 0 | — | Erstbindung und Sperre der Siegelzeile `SPEC-236`, Konflikt `SPEC-441` |
| `PostgresPseudonymVaultDurchstichTest.kt` | 3 | 0 | — | Atomarität `SPEC-026`/`SPEC-236`, wertfreier Tresorfehler `SPEC-236` |
| `KeycloakDurchstichTest.kt` | 12 | 0 | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) SPEC-166 | Zielbindung `SPEC-357`, Verifikation und Wiederaufnahme `SPEC-119`/`SPEC-450`, Abgleich `SPEC-220`/`SPEC-365` |
| `GanzerWegTest.kt` | 1 | 0 | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) SPEC-187 SPEC-249 | Ablauf der Basiskomposition `SPEC-187`, Rollenbefehle `SPEC-401`, Zielverifikation `SPEC-119`, Auditkette `SPEC-222`/`SPEC-249` |
| `BetreibergebundenesKeycloakZielTest.kt` | 2 | 0 | — | Wirksame Betreiberbindung `SPEC-357`, Geltungsbereich `SPEC-095`, Zielkonfiguration `SPEC-452` |
| `BrokerIntakePostgresFixture.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |
| `BrokerDigestProbe.kt` | 0 | — | — | kein Fall, kein Tag-Ziel |

**Startabgleich:** `862e7e357` bestätigt 56 Fälle in 11 Testdateien ohne `@spec` sowie zwei Hilfsdateien.
Die Fälle prüfen Zustandsübergänge und Pfadabschnitte. Der Abgleich je Fall prüft zusätzlich die vollständigen
Orakel der Framework-, Regelpaket-, Keycloak-, Provisionierungs- und Pseudonymisierungs-Kataloge.

Kosten der Läufe: Jede Datei unter `referenzanwendung/` ist ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7; die Closure
fährt jedes bestehende E2E-Target nach Nr. 1 dort (`make help` nennt sie), nacheinander und nie zugleich mit einem
anderen Slice ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)): `make e2e-embedded`
und `make keycloak-e2e-embedded` auf dem Stand, der nach `main` geht (nach dem letzten Merge von `main` in den Zweig).
Zur Größenordnung nennt die Closure von wave-012-teststufen 335 s und 175 s; Exit und Commit stehen in §7. Eine
Kommentaränderung in `src/durchstich` ändert zudem den Hash der Test-Einheit `test-referenzanwendung-jdk<z>`
(Verzeichnis des Projekts): `make test` fährt sie neu und `make gates` schreibt den Stempel. Nach den E2E-Läufen fährt
der Lauf `make e2e-report` auf dem sauberen Stand: Für die Fälle dieses Slice meldet er den Befund `ohne-szenario`
allein für die, die §7 als ohne Szenario nennt. Offene Nachweise aus Slice 429 oder aus §7 dieses Slice können im
Gesamtbericht weiter zu Exit 1 führen. Die Closure ordnet die Befunde ihren Fallmengen zu.

- Vorgehen ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f)): Ein Fall der
  E2E-Stufe trägt `@spec LH-FA-<NN>` mit Kriterium und die Katalog-Kennung seines Szenarios (`<PRÄFIX>-E2E-<NNN>`,
  Tabellen der Spezifikation; `make e2e-report` liest das Szenario aus der Kennung, die weder mit `SPEC-` noch mit
  `LH-` beginnt). Der Lauf liest je Fall: Welches Szenario des Katalogs führt dieser Fall aus? Der Bestand nennt
  Szenarien fast nie (nur zwei Dateien), also ist das Zuordnung, nicht Umformen: Szenario und Anforderung folgen dem
  Wortlaut der Szenario-Zeile, nicht dem Ist des Falls.
- Trägt kein Szenario den Fall, bleibt er ohne Katalog-Kennung und steht in §7 als Befund `ohne-szenario` mit Datei
  und Fall; der Architect entscheidet über ein neues Szenario oder einen anderen Ort des Falls (Folge-Slice aus der
  Closure). Die Zahl ist ein Ergebnis dieses Slice, keine Schätzung.
- Ein Szenario, das mehrere Fälle tragen, steht an jedem von ihnen; `make e2e-report` bewertet es als bestanden, wenn
  jeder Fall mit dem Szenario in jeder Komposition `PASS` ist.
- Satztabelle und Zustandsraum der DoD eines Test-Slice entfallen: Der Slice schreibt keinen Fall.
- Die Closure gleicht den Bestandssatz im Sensor `harness/sensors/e2e-report.md` mit dem Bericht für die gesamte
  E2E-Fallmenge ab.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
ist `Accepted`, `make spec-abdeckung` und `make e2e-report` liegen auf `main`. Slice 429 liegt in `done/` und ist auf
`main` gemergt. §3 hält den Startabgleich der 11 E2E-Testdateien fest. Kein Slice in `in-progress/` ändert die
betroffenen Testdateien oder die Referenzkomposition in großem Umfang. Die Closure fährt ihre E2E-Targets, sobald
kein anderer Slice den Docker-Slot hält. Slice 416 führt im Plan Testquellen von `open-iam-identity` und
`open-iam-access`. Betrifft sein Diff einen E2E-Auslöser, laufen die E2E-Targets der beiden Closures nacheinander.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zuordnung zu Szenarien passt nicht in einen Lauf; dann
  teilt der Planner nach Dateien.
- `in-progress` → `open` (blockiert): Ein Slice in `in-progress/` ändert dieselben E2E-Dateien oder die
  Referenzkomposition in großem Umfang. Die Zuordnung wartet auf deren gemeinsamen Stand. Die E2E-Läufe selbst
  werden seriell ausgeführt.
- Zurück an den Implementer (E2E-Lauf der Closure rot): Ist ein E2E-Target rot, geht der Slice nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) zurück, auch wenn der Diff nur Kommentare
  ändert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

`make spec-abdeckung` endet ohne Befund der Form, die Matrix liegt mit Commit vor, `make e2e-report` meldet für die
Fälle des Slice den Befund `ohne-szenario` allein für die Fälle, die §7 nennt, `make gates` ist grün, und die
bestehenden E2E-Targets sind auf dem Stand grün, der nach `main` geht.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Zuordnung zu Szenarien ist ein Urteil: Ein falsches Szenario lässt `make e2e-report` ein bestandenes Szenario
  melden, das der Fall nicht ausführt (`BEO-ALL/test-belegt-nicht-was-sein-name-sagt`). Das Review liest jede
  Katalog-Kennung gegen die Szenario-Zeile der Spezifikation.
- Viele Fälle des Bestands können ohne Szenario bleiben, weil der Durchstich Verhalten prüft, das der Katalog nicht
  als Szenario führt. Das ist kein Fehler des Slice, sondern eine benannte Spec-Lücke mit Träger (Architect); §7 zählt
  sie je Datei.
- Die E2E-Läufe der Closure dauern zusammen rund neun Minuten und laufen allein, mit gedeckeltem Speicher; sie sind
  der teuerste Teil des Slice.
- Die Matrix im Repo ist nach einem Merge von `main` veraltet; sie wird neu erzeugt, nie von Hand gelöst.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Kommentare
in Testquellen des Quellsatzes `durchstich`, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` — ein Tag ist dieselbe Behauptung wie ein Name, das Review liest ihn
gegen den Wortlaut; `BEO-ALL/zusage-ohne-prueffall` — die Matrix macht sie sichtbar;
`BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` — die Matrix wird nach dem letzten Merge von `main` neu erzeugt.

Alle berührten Sub-Areas GF.
