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
  [slice-432](../done/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
- Kein strenger Modus — Re-Evaluierungs-Trigger der ADR, nach dem letzten Nachtag-Slice.
- Die verbleibenden Unit-Testkommentare unter `referenzanwendung/src/test` übernimmt
  [slice-459](../in-progress/slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md)
  nach Slice 353. Die E2E-Zuordnung unter `src/durchstich` hat einen eigenen Start-Trigger.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Tags: Jeder Fall der elf Dateien unter `src/durchstich`, den ein Szenario des Katalogs trägt, trägt `@spec` mit
      Anforderung (`LH-FA-<NN>` mit Kriterium) und der Katalog-Kennung seines Szenarios
      ([Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); jeder andere Fall bleibt ohne Katalog-Kennung
      und steht mit Datei in §7.
- [x] Matrix und Bericht: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form, die Matrix liegt mit Commit vor;
      `make e2e-report` meldet den Befund `ohne-szenario` allein für die Fälle, die §7 als ohne Szenario nennt, und
      keinen Befund `nicht-ausgefuehrt` für einen Fall dieses Slice.
- [x] Läufe: `make gates` grün; die Stempel sind committet; jedes bestehende E2E-Target nach `SPEC-542` Anm. 10 Nr. 1
      ist auf dem Stand grün, der nach `main` geht
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md); Exit und Commit in §7);
      `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel. Bei einem Befund
      fährt die Closure `make integration-test` und committet die entstandenen Stempel.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags entfällt (interne Testzuordnung).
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
| `PostgresPseudonymVaultDurchstichTest.kt` | 3 | 0 | — | Gemeinsame UnitOfWork `SPEC-441`, wertfreier Tresorfehler `SPEC-236` |
| `KeycloakDurchstichTest.kt` | 12 | 0 | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e) SPEC-166 | Mandantengrenze `SPEC-300`, Verifikation und Wiederaufnahme `SPEC-119`/`SPEC-450`, Abgleich `SPEC-220`/`SPEC-365` |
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
  Katalog-Kennung gegen die Szenario-Zeile der Spezifikation. **Ausgang: entfallen.** §7 und Bericht ordnen den
  Teilbelegen technische Festlegungen und die offenen Szenarien ihren Trägern zu.
- Die Durchstiche des Bestands prüfen Teilorakel, deren vollständiger Katalognachweis offen ist.
  **Ausgang:** eingetreten. Die [Trägerzuordnung in §7](#träger-der-offenen-nachweise) übernimmt die vorhandenen
  Produkt- und Portbelege. [Slice 463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md)
  trägt die noch offenen Entscheidungen zu den formalen Nachweisen.
- Die E2E-Läufe der Closure laufen sequenziell und mit gedeckeltem Speicher. **Ausgang: entfallen.**
  Beide Targets liefen in zusammen 443 s grün.
- Die Matrix des gemeinsamen Stands stammt aus dem Lauf in §7. **Ausgang: entfallen.** Die Neuerzeugung auf
  `1c8e678cf` bestätigte Fallliste und Matrix.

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

- **Fallliste:** Der Implementer-Stand `18447f523` trägt die 80 Tags an 56 Fällen aus elf Klassen. Die technische
  Zuordnung betrifft 25 Festlegungen. Die Träger der offenen Katalognachweise stehen unter der Fallliste.
- **Review und Verifikation:** [Review](../../../reviews/2026-12-14-slice-431-review.md),
  [Nachschau](../../../reviews/2026-12-14-slice-431-review-r2.md) und
  [Verifikation](../../../reviews/2026-12-14-slice-431-verifikation.md). Die Nachschau bestätigt F-1 bis F-10.
  Die drei Berichte sind in `1c8e678cf` übernommen.

| Lauf | Stand und Ergebnis |
|---|---|
| `make spec-abdeckung` und `make stempel-check` | `1c8e678cf`, Exit 0, Matrix ohne Formbefund und gültige Stempel. |
| `make e2e-embedded` | `1c8e678cf`, Exit 0, 171 Fälle PASS, 278 s. |
| `make keycloak-e2e-embedded` | `1c8e678cf`, Exit 0, 12 Keycloak-Fälle und der ganze Weg PASS, 165 s. |
| `make e2e-report` | `1c8e678cf`, Bericht Exit 1 (`make` Exit 2), 22 s. |
| `make -j2 gates` | `ae5e79053` auf `main`, Exit 0 nach 316 s einschließlich Stempelprüfung. |

Der gemeinsame Diff löst die beiden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 7 aus. Der Bericht nennt
182 Ergebnisse ohne Szenariozuordnung und 41 Anforderungen ohne bestandenes Szenario.
Die 56 Befunde `ohne-szenario` dieses Slice entsprechen nach Klasse und Name exakt der Fallliste. Der Bericht
nennt keinen Fall als `nicht-ausgefuehrt`, `nicht-bestanden` oder `fehler`.

**Steering-Loop-Eintrag:** Der Festlegungstag folgt dem beobachteten Orakel. Der Broker-Lesefehler führt zu
`RETRY` bei unveränderten Zählern. Der Tresorfall trägt den Siegelwechsel hinter der Lesesperre. Beim Mandanten
ohne Ziel entstehen keine Aufträge und kein Testbenutzer im Realm. Die formalen Katalognachweise führt
[Slice 463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).

**Beobachtungs-Register:** Die Nacharbeit an den Festlegungstags ist im Register belegt.
[Beleg](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-431.md)

### Fallzuordnung aus der Implementierung

Die 56 Fälle der elf Testdateien tragen technische Festlegungen mit ihrem beobachteten Teilorakel. Für die
folgenden Fälle fehlt in diesem Zuschnitt ein vollständig belegtes Katalogszenario. Die Closure gleicht die Liste
mit den JUnit-Befunden ab. Die Träger der offenen formalen Nachweise und die vorhandenen Teilbelege stehen
[unter der Fallliste](#träger-der-offenen-nachweise).

**`ProzessTest.kt`**

- „Anlage einer zutreffenden Identitaet - der Worker weist die Rolle mit Herkunft RULE zu“ (`ohne-szenario`). Die
  Zuweisung ist ein interner Prozessbefehl. E2E-004 verlangt eine idempotente Activity mit beobachtetem externem
  Effekt.
- „ein scheiternder Teilnehmer hinterlaesst weder Zuweisung noch Relation, Audit, Outbox oder Auftrag“
  (`ohne-szenario`). Der Abbruch liegt vor einer erfolgreichen Wirkung des Rollenbefehls. E2E-005 verlangt den
  Wiederanlauf nach einem Commit.
- „trifft die Regel nach einer Aenderung nicht mehr zu, endet die Zuweisung mit REVOKED“ (`ohne-szenario`). Der Entzug
  betrifft die vom Prozess angelegte Zuweisung. REG-E2E-014 verlangt weitere Entzugswege unter drei aktiven
  Validierungen.
- „gescheiterter Prozess-CAS rollt Entzug und überholten Auftrag vor dem Audit zurück“ (`ohne-szenario`). Die
  Fehlerinjektion verhindert den Abschluss-CAS beim Entzug. E2E-059 verlangt eine fachliche Befehlsabweisung mit den
  dort genannten Codes.
- „die Nachricht von RoleAssignmentChanged v1 ist der DomainEvent in Huellform, Zuweisung und Entzug“
  (`ohne-szenario`). Der Bytevergleich gilt RoleAssignmentChanged.v1. REG-E2E-011 verlangt die Erzeugung und Prüfung
  jedes dort aufgeführten Ereignistyps.
- „eine Rollenzuweisung startet die wirksame Definition an der Identitaet“ (`ohne-szenario`). Der Fall schaltet die
  Definition ab und stellt dasselbe Ereignis erneut zu. E2E-023 verlangt zusätzlich die drei Freigabeabweisungen und
  eine wartende Instanz beim Standwechsel.
- „ein doppelt zugestelltes Ereignis legt keine zweite Instanz an“ (`ohne-szenario`). Die erneute Zustellung prüft
  allein die Eindeutigkeit der Instanz. E2E-013 verlangt zudem Ablehnungen ungültiger Schritt-, Activity- und
  Ereignistypen.
- „ein wiederholter Schritt wirkt nicht erneut“ (`ohne-szenario`). Der wiederholte Befehl erzeugt keine weitere
  Zuweisung. Für E2E-005 fehlt ein Abbruch nach Commit mit anschließendem Wiederanlauf.
- „nach einem Abbruch setzt die Instanz am offenen Schritt fort“ (`ohne-szenario`). Der Worker übernimmt ohne
  Schrittausführung und setzt danach am offenen Schritt fort. Es fehlt ein Crash nach Commit mit Replay im Sinn von
  E2E-005.
- „eine Rolle mit Genehmigungskennzeichen weist die Schranke ab, die Instanz endet nach ihren Versuchen in FAILED“
  (`ohne-szenario`). Die Abweisung betrifft die Zuweisungsschranke. E2E-059 a) fordert eine endgültige Abweisung eigener
  Vorteile mit genau einem Versuch.
- „ohne gesetztes Genehmigungskennzeichen weist die Schranke ab“ (`ohne-szenario`). Dieser Fall hält die konservative
  Behandlung des fehlenden Kennzeichens fest. Die fachlichen Abweisungen von E2E-055 nutzen andere Befehle und
  Objektzustände.
- „END_ASSIGNMENT beendet allein eine Zuweisung RULE desselben Pakets“ (`ohne-szenario`). Die Gegenfälle prüfen die
  Herkunft der Zuweisung. REG-E2E-014 verlangt weitere Entzugswege und aktive Validierungen.
- „bricht der letzte Versuch ab, endet die Instanz bei der naechsten Uebernahme in FAILED“ (`ohne-szenario`). Die
  Übernahme endet nach Ablauf der letzten Lease. E2E-059 prüft fachliche Abweisung und Audit nach einem anderen
  Befehlsablauf.
- „der Prozessport zeigt nur freigegebene Objektkennungen und bindet seinen Cursor an die Filter“
  (`ohne-szenario`). E2E-040 verlangt zusätzlich COMPLETED, FAILED und ABORTED. Offen bleiben `get` ohne
  `process.read` und `list` ohne Objektleserecht.
- „Adapter sieht eine festgeschriebene Wake-Vormerkung und advance fuehrt nur seine Instanz aus“
  (`ohne-szenario`). Der Adapter zeichnet Wake auf. Die Statusmenge nach `advance` lässt offen, welche Instanz
  abschließt. E2E-004 verlangt die externe Wirkung einer idempotenten Activity.
- „wartende Prozessinstanz verbraucht eine fruehe Vormerkung und bereinigt abgelaufene Eintraege“ (`ohne-szenario`). Der
  Fall deckt die frühe doppelte Vormerkung und Bereinigung ab. REG-E2E-015 verlangt zusätzlich beide
  Entstehungsfolgen, Grenzzeiten, Gleichzeitigkeit und den gesperrten Mandanten.
- „spaete Wake-Quittung waescht die juengere Cancel-Vormerkung nicht aus“ (`ohne-szenario`). Der Test setzt ABORTED
  über den Speicher und prüft das Folgezeichen. E2E-024 verlangt die Abbruchentscheidungen mehrerer veröffentlichter
  Stände.

**`ProzessArbeitsTest.kt`**

- „zwei Worker rufen dieselbe Wake-Generation einmal auf“ (`ohne-szenario`). Der Fall beobachtet die Konkurrenz am
  Wake-Dispatch. REG-E2E-018 verlangt vier konkrete advance-Wartezustände mit Zustandsorakeln.
- „Wake bleibt nach Verlust des Workers bis zur Wiederaufnahme vorgemerkt“ (`ohne-szenario`). Der Wiederanlauf ruft
  Wake erneut auf. E2E-005 verlangt außerdem das Orakel zur einmaligen fachlichen Wirkung eines abgeschlossenen
  Schritts.
- „nur vor Frist vorgemerkte Ereignisse koennen einen Warteschritt nach Restart fortsetzen“ (`ohne-szenario`). Der
  Neustart prüft die Fristgrenze. REG-E2E-009 verlangt zusätzlich fremde Kennung, Doppel und WAIT_FOR_TIMER.

**`ProzessBrokerDurchstichTest.kt`**

- „derselbe Brokereingang bindet Prozess und Calculation je Rolle“ (`ohne-szenario`). Der Empfang erzeugt Instanz und
  Auftrag getrennt. E2E-002 verlangt die Wirkung auf berechnete Werte über einen geänderten Relationspfad.
- „Eingang und Prozessbereinigung halten dieselbe Aufbewahrungsfrist“ (`ohne-szenario`). Der Fall prüft die gemeinsame
  Frist. E2E-027 verlangt zusätzlich zwei Ereignisse, Neustart bei gesperrtem Mandanten und ungültige sowie
  voreingestellte Frist.

**`ProzessKorrelationDurchstichTest.kt`**

- „neue Aufrufe halten die konfigurierte Form und bewahren die Schreibweise“ (`ohne-szenario`). Der Formtest deckt
  Aufrufe ab. E2E-046 verlangt auch die drei ungültigen Initialisierungen und die Folgeläufe wartender Instanzen.
- „abgeschaltete Tokenform laesst gespeicherte Instanz und Nachrichtenkennung weiterlaufen“ (`ohne-szenario`). Der
  Fall belegt die Broker-Variante des Wechsels. E2E-046 verlangt zusätzlich ungültige Initialisierung und die
  vollständige Eingabe- und Vergleichsmatrix.
- „lokaler Wiederanlauf verbraucht einen gespeicherten Treffer mit alter Tokenform“ (`ohne-szenario`). Der Fall belegt
  die lokale Wiederaufnahme nach Konfigurationswechsel. E2E-046 verlangt zusätzlich die Initialisierungsfehler und die
  vollständige Eingabematrix.
- „wartende Instanz nimmt die UUID erst in derselben Schreibung an“ (`ohne-szenario`). Die abweichende Schreibweise
  lässt den Schritt warten. E2E-046 verlangt zusätzlich die ungültigen Initialisierungen und den Wechsel der
  Tokenform.

**`ProzessLadeauditDurchstichTest.kt`**

- „Ladeabweisung im Prozessschritt uebersteht Rollback und wiederholten Auditversuch“ (`ohne-szenario`). Der
  gespeicherte Paketstand wird beim Laden über ein Double abgewiesen. E2E-022 verlangt die authentischen Übergabe- und
  Signaturvarianten.
- „Ladeabweisung vor Prozessuebernahme schreibt Audit und behaelt die offene Instanz“ (`ohne-szenario`). Die Probe
  liegt vor der Übernahme. E2E-059 prüft die Folgen abgewiesener Prozessbefehle mit konkreter Objektwirkung.
- „nach letztem Versuch folgt FAILED erst mit dauerhafter Ladeabweisung im Audit“ (`ohne-szenario`). Der Fall betrifft
  den letzten Ladeversuch, keine abgewiesene Objektänderung nach E2E-059.
- „Auswertungszeitgrenze nach abgelaufener letzter Lease beendet den Prozess“ (`ohne-szenario`). Eine Zeitgrenze beim
  Laden endet ohne Ladeaudit. REG-E2E-018 prüft dagegen vier Fälle, die mit WAIT offen bleiben.

**`BrokerIntakePostgresTest.kt`**

- „vor Versand und nach Nutzinhaltentfall bis zur exakten Frist rollenbezogen zustellen“ (`ohne-szenario`). Für
  `E2E-027` fehlen der verteilte Lauf, die Mandantensperre und Varianten der Aufbewahrungskonfiguration.
  Ereigniszeit und Versandbestätigung teilen hier einen Zeitpunkt. Zugestellt werden intakte Bytes. Abweichender
  oder fehlender Prüfwert und `EVENT_MESSAGE_MISMATCH` bleiben eigene Gegenfälle.
- „erklaerte Verbraucher erhalten eigene gepruefte Huellen und koennen eigene Transaktionen oeffnen“
  (`ohne-szenario`). Für `E2E-049` fehlen parallele Instanzen, Broker-Ausfall, verfälschte Nachricht und gesperrter
  Mandant. Die Verbraucher erhalten intakte Bytes.
- „Speicherfehler bleibt wiederholbar und erreicht keinen Rollenhandler“ (`ohne-szenario`). Der Aufruf `trace` wirft
  `UNAVAILABLE` vor dem Prüfwertvergleich. `E2E-049` verlangt den Ausfall des Brokers und seine Wiederaufnahme.
- „Annahme wartet auf Commit und der Stopp laesst laufende Zustellung zu Ende gehen“ (`ohne-szenario`). Der Fall setzt
  `SHUTTING_DOWN` im Intake. Ablauf und Dauer des Abschalt-Timers sowie die weiteren Lebenszyklusphasen und Driving
  Ports von `E2E-028` bleiben offen.
- „Commit nach der Abschaltfrist bleibt ohne Quittung und die Wiederholung wirkt einmal“ (`ohne-szenario`). Der Fall
  setzt `CLOSED` während des offenen Commits und wiederholt die Zustellung direkt am neuen Intake. Für `E2E-028` fehlt
  der Ablauf des Abschalt-Timers. Für `E2E-005` fehlen Prozessabbruch und Replay eines fachlichen Anwendungsfalls.
- „Rollen RETRY rollt zurueck und ein unbekannter Commit bleibt wiederholbar“ (`ohne-szenario`). Für `E2E-005` fehlen
  Prozessabbruch und einmalige Fachwirkung nach Replay. Nach dem unbestätigten Commit erhöht der wiederholte Handler
  den Testzähler erneut.

**`PseudonymKeyStoreDurchstichTest.kt`**

- „wartende Erstbindung wiederholt einmal und sieht die zuvor bestätigte Siegelzeile“ (`ohne-szenario`). Für
  `PSEUDO-E2E-017` fehlen die konkurrierenden Objektmutationen und deren Ende-zu-Ende-Orakel. Der Fall prüft den
  Speicher der Siegelzeile.
- „Abgleich wartet auf einen Schreiber und spätere Sicht verwendet den fortgeschriebenen Schlüssel“
  (`ohne-szenario`). Der Fall prüft den direkten CAS der Siegelzeile. Produktiver Abgleich und Anlage von
  `REKEY_VAULT`-Läufen bleiben offen. `PSEUDO-E2E-021` verlangt außerdem konkurrierende und fortlaufend überlappende
  Objektmutationen.

**`PostgresPseudonymVaultDurchstichTest.kt`**

- „Objekt und Tresor sind vor Commit unsichtbar und rollen bei Abbruch gemeinsam zurück“ (`ohne-szenario`). Der Fall
  reicht dasselbe `tx` direkt an beide Speicher. Die Transaktionsbindung über `pseudonymize` und `release` bleibt
  offen. Für `E2E-032` fehlen die Fehlerproben je Schreibstelle und konkurrierende fachliche Mutationen.
- „Nicht verfügbare Tresorfunktion verwirft auch die Objektmutation“ (`ohne-szenario`). Die unmittelbare Ursache ist
  eine wertfreie `SQLException`. `PSEUDO-E2E-011` verlangt außerdem den fachlichen Fehlercode am Objektport und
  Varianten am Schlüsselprovider.
- „Nicht verfügbare Referenzerhöhung verwirft die Objektmutation wertfrei“ (`ohne-szenario`). Der direkte Speicherfall
  liest die fehlende Objektzeile und den Referenzzähler. `PSEUDO-E2E-011` verlangt auch Fehler am Objektport und am
  Schlüsselprovider, die weiteren beobachteten Ausgaben und die Wiederaufnahme.

**`KeycloakDurchstichTest.kt`**

- „ein Mandant ohne Zielkonfiguration bekommt keinen Auftrag, und Keycloak bleibt unberührt“
  (`ohne-szenario`). Die Szene hat keine Zielkonfiguration ihres Mandanten. Der Fall mit einem vorhandenen Ziel vor
  Freigabe seiner Abbildung bleibt offen. `KC-E2E-006` verlangt zusätzlich falsches Realm-Mapping und Drift.
- „ein Abgleichswert mit service-account- endet mit MAPPING_VIOLATION, in Keycloak entsteht kein Benutzer“
  (`ohne-szenario`). Für `KC-E2E-012` fehlen unter anderem die Erkennungs-, Zuordnungs- und Abweisungsvarianten am
  vorhandenen Service-Account sowie der zweite Präfix-Gegenfall.
- „Zuweisung legt Konto und Realm-Rolle an, der Auftrag ist erst nach dem Zurücklesen verifiziert“ (`ohne-szenario`).
  Für `KC-E2E-003` fehlen in diesem Fall Gruppen, der Entzug und das Audit-Orakel. Die getrennten Zuordnungsfälle führen
  keinen gemeinsamen Nachweis mit Audit.
- „Client-Rolle und Gruppe werden zugeordnet und entzogen, verifiziert erst nach dem Zurücklesen“ (`ohne-szenario`). Für
  `KC-E2E-003` fehlt das zugehörige Audit-Orakel. Der Audit-Fall `GanzerWegTest` betrifft eine Realm-Rolle ohne
  Gruppenzuordnung.
- „scheitert die Transaktion der Meldung, entsteht kein Auftrag“ (`ohne-szenario`). Für `PROV-E2E-004` fehlt der zuvor
  ausgeführte Zielaufruf. Hier scheitert bereits die Transaktion, die den Auftrag anlegt.
- „das gemeldete Ende entfernt die Realm-Rolle, belegt durch Zurücklesen“ (`ohne-szenario`). Für `KC-E2E-003` fehlen
  Gruppen und Audit. `PROV-E2E-008` verlangt die weiteren Konten-Lebenszykluszustände.
- „mit VERIFIED entsteht das Konto, und das Kennzeichen steht im Ziel wie im gespeicherten Nachweis“
  (`ohne-szenario`). Für `KC-E2E-008` fehlen zusätzlich Rollen, Gruppen, Stammdatenänderung und Paginierung.
  Der Fall belegt die Anlage mit Eigentumskennzeichen.
- „eine Anlage mit verlorener Antwort erkennt der nächste Versuch als eigene“ (`ohne-szenario`). Für `KC-E2E-004`
  beziehungsweise `PROV-E2E-014` fehlen der tatsächlich ausgelöste unbekannte Ausgang und das anschließende
  Replay-Orakel. Nachweis und Zielbenutzer sind vorab angelegt.
- „ein Benutzer mit gleichem Abgleichsmerkmal ohne oder mit fremdem Kennzeichen wird nicht übernommen“
  (`ohne-szenario`). Für `KC-E2E-010` fehlen die übrigen Konten- und Abgleichläufe am fremden Benutzer. Geprüft ist die
  abgewiesene Übernahme.
- „ein Realm ohne das Attribut openiam_owner zeigt das Kennzeichen nach der Anlage nicht,
  der Auftrag endet mit TARGET_DEFINITION_MISSING“
  (`ohne-szenario`). Für `KC-E2E-006` fehlen die Varianten der Zielbindung und Drift-Prüfung. Das User Profile des
  Test-Realms lässt das Kennzeichen nicht zu.
- „Wiederholung ist wirkungsgleich“ (`ohne-szenario`). Für `KC-E2E-004` fehlt der unbekannte Ausgang eines
  schreibenden Aufrufs. Die Wiederholung folgt hier auf eine bestätigte Anlage.
- „nach einem Ausfall des Ziels holt der Auftrag die Wirkung nach“ (`ohne-szenario`). Für `KC-E2E-005` fehlen die
  HTTP-Fehlerklassen und Quarantäne. Für `PROV-E2E-005` fehlt die Erschöpfung der Wiederholungen.

**`GanzerWegTest.kt`**

- „anlegen, Regel, Rolle, provisionieren und entziehen auf einem Weg“ (`ohne-szenario`). Für `E2E-004` fehlt die
  externe Prozess-Activity. Für `KC-E2E-003` fehlt die Gruppenzuordnung trotz geprüftem Audit des Realm-Rollenwegs.

**`BetreibergebundenesKeycloakZielTest.kt`**

- „Voreinstellung und explizite Referenzen gehen durch den installationsweiten Claim“ (`ohne-szenario`). Für
  `KC-E2E-006` fehlen ein echtes Ziel und das Drift-Orakel. Der Fall prüft die Betreiberbindung und den
  mandantenübergreifenden Claim.
- „der Dateiprovider benötigt nur die tatsächlich übernommene Referenz“ (`ohne-szenario`). Für `KC-E2E-006` fehlen die
  Ausführung und der Drift-Abgleich am echten Keycloak-Server. Beobachtet werden Auswahl und Prüfung der Zugangsdaten.

### Träger der offenen Nachweise

Die Tabelle ordnet die Fallmengen aus §7 ihren vorhandenen technischen Trägern und den verbleibenden
Katalognachweisen zu. Der Entscheid für die offenen formalen Orakel liegt bei
[slice-463 §3](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md#3-plan-vor-code)
in [wave-007-kompositionen](../in-progress/roadmap.md#nächste-wellen). Dessen Ergebnis trägt danach je offenem
Orakel den konkreten Prüfausgang und die erforderliche Komposition.

| Fallgruppe | Vorhandene Träger und Gegenprobe | Offener Nachweis |
|---|---|---|
| Prozess und Worker (`ProzessTest`, `ProzessArbeitsTest`, `ProzessLadeauditDurchstichTest`) | Der Ladeaudit mit Rollback und erneuter Ausführung steht in [slice-311 §7](../done/slice-311-ladeaudit-in-prozess-und-aktivierungsarbeit-anbinden.md#7-closure-notiz). [Slice 153 §2](../open/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md#2-definition-of-done) verlangt die vier `advance`-Wartezustände mit unverändertem Zustand und die Portfälle zu Status und Leserechten. Den Wirkbeginn und Abbruch, die Ereignisdeklaration und die registrierte Activity tragen [289](../open/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md), [296](../open/slice-296-deklarierte-prozessereignisse-erzeugen.md) und [297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md). | Slice 463 übernimmt die formale Zuordnung vor allem für externe Activity-Wirkung, Crash nach Commit und Replay, Standwechsel und Doppelzustellung sowie die Warte-, Frist- und Parallelfälle. Fehlgeschlagener Ladeversuch, entziehender Rollenbefehl und CAS-Rollback bleiben an ihrem beobachteten Übergang lesbar. |
| Korrelationskennung (`ProzessKorrelationDurchstichTest`) | [Slice 310 §7](../done/slice-310-korrelationskennungen-beim-prozesswiederanlauf-erhalten.md#7-closure-notiz) und seine Verifikation belegen auch die ungültigen Installationswerte, den Wechsel der konfigurierten Tokenform und den zeichengetreuen UUID-Vergleich am Produktpfad. | Slice 463 übernimmt den Nachweis der formalen Profile für E2E-046 mit den bereits beobachteten Teilorakeln. |
| Broker (`ProzessBrokerDurchstichTest`, `BrokerIntakePostgresTest`) | [Slice 336 §3](../done/slice-336-nachrichteneingang-der-engine-belegen.md#3-plan-vor-code) hält die Unit-Gegenproben zu Aufnahme, Prüfwert und Abschaltzuständen. [Slice 315 §2](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md#2-definition-of-done) trägt die Archivwiederanwendung bei Initialisierung. | Slice 463 übernimmt den Nachweis der Zustellung um die Frist, den Ausfall und das Nachholen am Broker, die Verbraucher- und Lebenszyklusvarianten und die vollständige Hüllenprüfung. |
| Tresor und Siegelzeile (`PseudonymKeyStoreDurchstichTest`, `PostgresPseudonymVaultDurchstichTest`) | [Slice 317 §2](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md#2-definition-of-done) trägt die UnitOfWork am produktiven Writer, seine Fehlerversuche und PSEUDO-E2E-011. [Slice 280 §2](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md#2-definition-of-done) trägt Schlüsselabgleich und die transaktionale Aufnahme der `REKEY_VAULT`-Läufe. | Slice 463 übernimmt den formalen Vergleich von Fehler- und Wiederanlauforakeln sowie den Katalognachweis der Konkurrenz beim Schlüsselwechsel. Objektversionskonflikt und Mandantenlöschlauf haben die eigenen Nachweise aus [456](../open/slice-456-versionskonflikt-und-objektloeschung-im-e2e-belegen.md) und [458](../open/slice-458-mandantenloeschlauf-im-e2e-belegen.md). |
| IAM-Ziel (`KeycloakDurchstichTest`, `GanzerWegTest`, `BetreibergebundenesKeycloakZielTest`) | Der installierte Connector und der verifizierte Zielzustand in den vorhandenen Läufen sind Teilbelege. [Slice 440 §1](../open/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md#1-ziel-und-abgrenzung) trägt die Entscheidungen am Connectorvertrag, etwa zu Mehrdeutigkeit und am Eigentumskennzeichen. | Slice 463 übernimmt die Zuordnung für die gemeinsamen Ziel- und Auditläufe mit Rollen und Gruppen, tatsächlich verlorener Antwort, Fehlerklassen, Drift, Fremdbestand und den Service-Account-Gegenfällen. |

[Slice 455](../done/slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md#trägerabgleich) trägt
die Planung der Nachweise zu Objektkonflikt und Objektlöschung, Regelaktivierung und Rückschreibvorrang
([slice-457](../open/slice-457-regelaktivierung-und-rueckschreibvorrang-im-e2e-belegen.md)) sowie Mandantenlöschung.
Die Form von Vertragsfall-Tags trägt
[slice-450](../done/slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md).
Die Fallliste beschreibt den beobachteten Prüfausgang. Eine Zuordnung allein ergänzt keinen formalen Laufbeleg.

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
