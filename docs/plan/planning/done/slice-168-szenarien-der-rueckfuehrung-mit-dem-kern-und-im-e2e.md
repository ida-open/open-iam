# Slice slice-168: Szenarien der Rückführung mit dem Kern und im E2E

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
[LH-QA-33](../../../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)

**Berührte Spec-Stellen:** `SPEC-081` (Bericht) · `SPEC-299` Nr. 2 b) bis d) (Driving-Port-Szenarien) ·
`SPEC-242` (`PSEUDO-E2E-006`) · `SPEC-057` (`SEC-24`) · `SPEC-239` Nr. 3 bis Nr. 5 ·
`SPEC-484` · `SPEC-446` Nr. 5 · `SPEC-443` Nr. 4 und 5 · `SPEC-300` Nr. 3 b) und d) · `SPEC-346` Nr. 3 f) —
gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-168)

**Autor:** Claude (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien von `ReidentificationPort` laufen gegen den Kern, und `PSEUDO-E2E-006` läuft in der
Basiskomposition mit PostgreSQL, mit Scanner und je Versuch einem Ereignis.

**Umfang einer Freigabe:** Objekt, Attribute und Zweck stehen mit der Anforderung fest, und `execute` nimmt sie allein
aus der Freigabe. Eine Abweisung wegen eines anderen Objekts oder Attributs gibt es deshalb nicht; geprüft wird der
gelieferte Umfang (S8, S9).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht `SEC-24` (e), der Auftrag —
  [slice-664](../open/slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md):
  Der Port der Rückführung kennt
  keine Aufträge.
- Nicht die Läufe `REKEY_VAULT` und `PURGE_KEY_FORMS` und nicht `PSEUDO-E2E-009` —
  [slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md): Sie brauchen
  [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
  [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md), die Rückführung nicht.
- Nicht die weitere Komposition und nicht der Teil von `SEC-24` (d) über die Schnittstelle nach `SPEC-252` —
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine eigenen Kernfälle zu Berechtigung, Frist, Schlüsselzustand und Wiederholung —
  [slice-279](../done/slice-279-produktive-rueckfuehrung-anbinden.md)
  belegt sie (G2 bis G10).
- Keine Änderung am Hauptcode; ein Befund geht an den Slice, der die Stelle gebaut hat.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Port:** `make test` führt `PSEUDO-E2E-006.1` bis `.24` am Double und am Kern aus.
      `make contract-test` weist beide Umsetzungen aus (S1 bis S3, S8). S4 prüft den Speicher in `make test`.
- [x] **E2E:** `PSEUDO-E2E-006` und `SEC-24` (a) bis (d) und (f) laufen in `make e2e-embedded` (S5 bis S7, S9).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Der Diff ändert `referenzanwendung/` (`SPEC-542` Anm. 10 Nr. 7). Nach Nr. 6 b) laufen alle E2E-Targets
      nacheinander auf dem Stand für `main`. §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig
      laufende Targets, Wartezeit bis zum Start und Laufzeit.
- [x] `make gates` grün.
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
| `blf/testing/blf-testing/src/test`: `ReidentificationKernelContractTest.kt`, `ReidentificationKernelFixture.kt` | neu | S1 bis S4 und S8, je Fall ein frischer Aufbau |
| ebenda, `ObjectPortKernelPseudonyms.kt` | update | Zähler je Backend erfassen auch fehlgeschlagene Versuche und Mandantenoperationen. `ReidentificationKernelContractTest` prüft die Zähler |
| ebenda, `ObjectPseudonymWriteTest.kt` | update | Bei Wiederholung des Objektbefehls die Folge der Provideraufrufe für die beiden geschützten Attribute prüfen |
| ebenda, `ContractGateTest.kt` | update | S1, S2 und S3. Ein `GateCatalog` für die Rückführung mit zusätzlichem Adapter `core`. Adaptermenge, Kennungen je Adapter und Teil-Vermerke prüfen, auch mit der bisherigen Fixture |
| `blf/testing/blf-testing/src/main`: `ReidentificationPersonScenarios.kt`, `ReidentificationRepetitionScenarios.kt` | update | S2, S3; das Leserecht je Objekt als eigenes, zusätzliches Mittel, damit bestehende Fixtures weiter laufen (`SPEC-299` Nr. 2 c)) |
| `blf/testing/blf-testing/src/main`: `ReidentificationScenarios.kt` | update | S8 im Fall `.1` und gültige Attributkennung `nationalId` statt `national-id` in `.6` (Formprüfung vor der Stabilität). Die Teilnummern bleiben |
| `blf/testing/blf-testing/src/testFixtures` und `src/test`: `MemoryReidentification.kt`, `RepetitionDefect.kt`, `RepetitionViolations.kt` | update | Verletzungen zu S2 und S3 |
| ebenda, `ReidentificationPersonDefect.kt`, `ReidentificationPeople.kt`, `PseudonymDefect.kt`, `PseudonymViolationTest.kt` | update | Verletzung zu S3 und drei Verletzungen zu S8 |
| `referenzanwendung/src/durchstich/`: `ReidentificationDurchstichTest.kt`, `ReidentificationScanner.kt` | neu | S5 bis S7 und S9 in der Beispieldomäne ohne IAM-Bezug (`SPEC-242`). Die Gegenproben in `ReidentificationPostgresTest.kt` bleiben erhalten |
| ebenda, `ProtectedValuesFixture.kt` | update | `protected_probe` mit `phone` und `pin` (rückführbar) sowie `mail` (stabil), Leserecht je Attribut, steuerbare Uhr, Testschlüssel, steuerbarer Zufallsstrom und Beobachtung der Ausgaben |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/durchstich.md`, `harness/sensors/contract-test.md` | update | neue Fälle der Targets |
| `docs/developer/bauen-und-testen.md` | update | optionale Zugriffsmöglichkeiten der Fixture für `.19` und `.22` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix; Stempel schreibt allein der Lauf |

**Gelesen wurden** ferner `SPEC-126` (Leserecht am Typ), `SPEC-348` (Person), `SPEC-542` (Teststufen),
die Übergaben aus slice-279 und slice-739 sowie die Kriterien der drei Anforderungen im Bezug.

**Benannt statt gebaut:** Die Lieferpunkte betreffen die Rückführung auf Anforderung. Die übrigen Grenzen und
Verbote aus dem Bezug (Validierung, Regeln, Abfragen und Policy, Abbildungen und Provisionierung, Schlüsselwechsel
und Ausfälle bei der Anlage, Umstellung, Löschen, Mandantentrennung und Restore) gehören zu den anderen Szenarien
von `SPEC-242`. §1 grenzt die Aufträge und die weitere Komposition ab. Die Prüfung des Release-Runners
und der Vergleich zwischen Kompositionen gehören zum Release-Gate.

**Prüfgrenze S6:** Der Aufruf erzeugt keine separaten Aufträge, Exporte, Berichte oder Decision Traces.
Der Scanner prüft den Tabellenexport aller Mandantenzeilen in Anwendung und Tresor, die Fehlerantworten,
Logausgaben und Telemetrie. Im Tabellenexport sucht er Klartext auch in der Hexdarstellung der Bytes.
Er öffnet die Siegel mit den Testschlüsseln und vergleicht den jeweiligen Klartext. In Audit, Fehlerantworten,
Logs und Telemetrie sucht er auch das Token ohne sein Präfix.

**Größe:** 18 Kotlin-Dateien.

**Matrix nach Klassen** (A fordert an, B gibt frei, C hat keine Berechtigung):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | `ReidentificationScenarios` am Double und am Kern mit `ReidentificationIdentityObservations` und `ReidentificationResolutionObservations`, daneben die bisherige Fixture | Je Adapter alle 24 `PASS` im Bericht. Die Hinweise auf fehlende Beobachtung bei `.16` und `.20` stehen allein bei der bisherigen Fixture. Die Grenzen der Portprüfung bleiben benannt | Unit (`make test`, Bericht `make contract-test`) | Person beim `APPROVE` nicht verglichen (`.19`), Frist mit `<=` (`.3`), zusätzlicher Adapter fehlt im Bericht. In `.16` vorgezogene Schlüsselabfrage, ausgelassene Zählung bei `keyState`, `randomBytes`, `destroyKeys` oder `eraseTenant`, zusätzlicher Aufruf von `keyState` beim Wiederholen des Objektbefehls |
| S2 | `G-219-1` in `.22`. A fordert O1 erfolgreich an und erhält die `grantId`. A beschränkt das Leserecht auf O1 und danach auf O2 desselben Typs. Vor und nach dem Löschen von O1 prüft A mit beiden Kontexten die Anforderung und die Wiederholung bei gleicher `commandId` und gleichem Inhalt | Am bestehenden O1 greift das Recht für O1. Der Wechsel auf O2 entzieht es. Nach dem Löschen liefern beide Objektleserechte `ACCESS_DENIED`. Bei uneingeschränktem Leserecht für den Typ liefert die Wiederholung die alte `grantId`. Der Teil-Vermerk zum fehlenden Leserecht je Objekt steht nur bei der bisherigen Fixture | Unit (`make test`, Bericht `make contract-test`) | Wechsel behält beide Rechte. Recht am gelöschten Objekt genügt bei Wiederholung oder neuer Anforderung. Recht am anderen Objekt genügt nach dem Löschen (`REPEAT_AFTER_DELETE_OBJECT_LEVEL`) |
| S3 | `G-217-2`: Zuordnung von A und B zu derselben Person, Identitätsverwaltung nicht eingebunden; B gibt frei | `APPROVED`, Fall in `.19`. Die Fixture bereitet die Zuordnung vor, der Kern erhält den Identitätsport erst mit der Einbindung. Fehlt der Fixture das Mittel zur Vorbereitung, steht ein Teil-Vermerk | Unit (`make test`, Bericht `make contract-test`) | Person auch ohne Einbindung verglichen (`PERSON_CHECKED_UNBOUND`) |
| S4 | `G-219-2` am Kern. Frisches `request` je in `SUSPENDED` und `DELETION_PENDING` | `TENANT_SUSPENDED`, Zahl der Zeilen in `blf_reidentification_grant` unverändert | Unit (`make test`) | Trotz Abweisung bleibt eine Freigabe gespeichert |
| S5 | `PSEUDO-E2E-006`: Anforderung, Freigabe, Ausführung; Selbstfreigabe; zweite Ausführung; C ruft `request`, `decide` und `execute`; stabiles Attribut; Ausführung nach `expiresAt` | Codes nach `SPEC-242`; je Versuch von `request`, `decide` und `execute` genau ein Ereignis `REIDENTIFICATION` mit Phase und Ergebnis, abgewiesene mit `REJECTED` und Code; Klartext genau einmal, in der Antwort der Ausführung | E2E | abgewiesener Aufruf ohne Ereignis; zweites Ereignis bei der Ausführung |
| S6 | Scanner nach S5, S7 und S9 sowie nach einer mit `PERSISTENCE_UNAVAILABLE` gescheiterten Ausführung | Der Canary fehlt in Objektspeicher, Historie, Outbox, Aufträgen, Exporten, Audit, Logs, Spans, Metriken, Decision Traces, Berichten und Fehlerantworten. Im Tresor liegt er allein versiegelt. `D1` und `T1` fehlen in Audit, Logs, Spans, Metriken, Decision Traces und Fehlerantworten | E2E | Klartext im Ereignis oder in der Fehlermeldung, Token im Ereignis |
| S7 | `PSEUDO-E2E-006.23` und `.24`: Frist verstrichen, je `REQUESTED` und `APPROVED`; zuerst Aufruf durch C, danach berechtigt je `read`, `decide` und `execute`; Uhr zurückgestellt; frische Verbindung | nach C steht der alte Zustand in der Zeile, nach dem berechtigten Aufruf `EXPIRED`, auch nach dem Zurückstellen | E2E | Ablauf mit der Abweisung zurückgerollt; Frist vor der Berechtigung |
| S8 | `PSEUDO-E2E-006.1`, erweitert: O1 und O2 desselben Typs mit je zwei rückführbaren Attributen und vier verschiedenen Klartexten, die A alle lesen darf; für A eine Freigabe für O1 mit dem ersten Attribut und eine für O2 mit beiden, beide `APPROVED`; A führt die erste aus | allein der Klartext des ersten Attributs von O1; `read` nennt vor und nach der Freigabe Objekt, Attribute und Zweck der Anforderung; die Freigabe für O2 bleibt `APPROVED` | Unit (`make test`, Bericht `make contract-test`) | am Double und am Kern je: `execute` liefert alle rückführbaren Attribute des Objekts; die Freigabe wird über den Anfordernden statt über die `grantId` gewählt; `decide` ändert die Attribute |
| S9 | `SEC-24` (d): Aufbau wie S8 in der Basiskomposition | wie S8; das Ereignis `REIDENTIFICATION` nennt O1 und das erste Attribut, ohne Klartext | E2E | wie S8; dazu: das Ereignis nennt alle Attribute |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `PSEUDO-E2E-006` | S5, S6; Freigabe für eines von zwei rückführbaren Attributen neben einem zweiten Objekt: S8, S9 |
| `PSEUDO-E2E-006.1` bis `.24` | S1; `.1` auch S8, `.19` S3, `.22` S2, `.23` und `.24` auch S7 |
| `SEC-24` (a), (b), (c), (f) | S5 |
| `SEC-24` (d): Port | S9 |
| `SEC-24` (d): Schnittstelle nach `SPEC-252` | Ausnahme: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), Zelle RF-1 |
| `SPEC-239` Nr. 3 b): Objekt, Attribute und Zweck stehen fest; `execute` liefert genau sie | S8, S9 |
| `SEC-24` (e) | Ausnahme: [slice-664](../open/slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) |
| `SEC-24`, Spalte „beide“: weitere Komposition | Ausnahme: [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| `SPEC-239` Nr. 5: ein Ereignis je Versuch | S5 |
| `SPEC-239` Nr. 3 g): gespeicherter Ablauf | S7 |
| `SPEC-242`: Scanner, gesteuerte Uhr | S6; S5, S7 |
| `SPEC-300` Nr. 3 b) und d) | S4 |
| `SPEC-446` Nr. 5 (Freigabetabelle) | S4, S7 |
| `SPEC-126` (Leserecht am Typ nach dem Löschen), `SPEC-443` Nr. 4 und 5, `SPEC-484` Nr. 1 (Wiederholung und Berechtigung) | S2 |
| `SPEC-346` Nr. 3 f) (ohne eingebundene Identitätsverwaltung) | S3 |
| `SPEC-299` Nr. 2 b) bis d) und `SPEC-081` (Fallkatalog, Bericht je Umsetzung, Teil-Vermerke) | S1 bis S3, S8 |
| DoD Port / E2E | S1 bis S4, S8 / S5 bis S7, S9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`), beide:

1. [slice-279](../done/slice-279-produktive-rueckfuehrung-anbinden.md)
  liegt in `done/`: Er baut den Port der Rückführung und
   seine Fälle im E2E.
2. Der Text des Architects zu `SPEC-239` Nr. 3 b) und Nr. 4, `SEC-24` (d) und `PSEUDO-E2E-006` liegt auf `main`; der
   Nutzer hat ihn am 2026-12-25 angenommen.

Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben.

[slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md) wartet auf diesen Slice.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Portfälle (S1 bis S4, S8) und die E2E-Fälle (S5 bis S7, S9) trennen sich.
- `in-progress` → `open` (blockiert): Ein Szenario zeigt einen Fehler im Hauptcode; der Slice wartet auf dessen
  Korrektur.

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

- **S3, Zuordnung vor Einbindung der Identitätsverwaltung. Ausgang entfallen.** Die Fixture ordnet beide
  Principals vorab derselben Person zu. Solange der Kern den Identitätsport nicht erhält, kann B den Antrag
  von A freigeben. Erst die Einbindung aktiviert den Vergleich der Personen. Die Gegenprobe mit vorzeitigem
  Vergleich scheitert in `.19`.

## 7. Closure-Notiz

Regeln dieser Sektion nach Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Ergebnis.** Der [Vertragsbericht](../../../../harness/sensors/contract-test.md) weist für
`PSEUDO-E2E-006.1` bis `.24` je einen bestandenen Fall an `memory` und `core` aus. Zwei Freigaben desselben
Anfordernden machen die Auswahl sichtbar. Bei der ersten erhält A genau das freigegebene Attribut von O1.
Die Freigabe für beide Attribute von O2 bleibt `APPROVED`. Objekt, Attribute und Zweck stehen mit der
Anforderung fest. S9 prüft am Port der Basiskomposition auch den Umfang im Ereignis.

`ReidentificationDurchstichTest` prüft mit PostgreSQL für jeden Versuch von `request`, `decide` und
`execute` ein Ereignis mit Phase und Ergebnis. Ein berechtigter Aufruf nach Ablauf der Frist setzt
`EXPIRED` dauerhaft. Die frische Verbindung zeigt diesen Zustand auch nach Zurückstellen der Uhr.
Nach einem unberechtigten Aufruf bleibt der Zustand erhalten. Der [Scanner](../../../../harness/sensors/durchstich.md)
prüft unter anderem die Fehlerausgabe beim Commit-Abbruch und den versiegelten Wert im Tresor.

**Review und Verifikation.** Das [Review](../../../reviews/2026-12-29-slice-168.md) zeigte in F-1, dass das
Double nach der Löschung das Recht am gelöschten Objekt noch anerkannte. F-2 zeigte, dass beide Fixtures
bei einem Wechsel das bisherige Leserecht behielten. `.22` prüft deshalb neue Anforderung und Wiederholung
mit beiden Rechten vor und nach der Löschung. Nach der Löschung genügt keines der Einzelrechte.
Ein uneingeschränktes Leserecht am Typ erlaubt die Wiederholung mit der ursprünglichen `grantId`.
Die [Nachschau](../../../reviews/2026-12-29-slice-168-nachschau.md) schließt F-1 bis F-3.
Die [Verifikation](../../../reviews/2026-12-29-slice-168-verifikation.md) bestätigt S1 bis S9.
Je JDK zeigten die Gegenproben zuerst 13, bei der Nacharbeit 17 gezielte Fehlschläge.
Bei den PostgreSQL-Gegenproben scheiterten alle 13 Eingriffe und die vier regulären Fälle bestanden.

**Lerneintrag, neue Prüfungen in `make test`.** Ein Vergleich der Aufrufliste übersah eine vorgezogene
Prüfung des Schlüsselzustands (F-3). Die Liste enthielt diesen Aufruf nicht. In `.16` zählt jetzt jeder
Versuch schon beim Eintritt in Provider oder Tresor. `ReidentificationKernelContractTest` prüft die
Zähler selbst für `keyState`, `randomBytes`, `destroyKeys` und `eraseTenant`. Beim Replay eines
Objektbefehls prüft `ObjectPseudonymWriteTest` die Folge `keyState, mac, keyState, mac`.
Eine zusätzliche Abfrage vor dem ersten MAC macht den Test rot.
Der Nachweis für die Zähler liegt in `harness/sensors/test.md`.
Die Unterscheidung der beiden Umsetzungen liegt in `harness/sensors/contract-test.md`.
Die Scannerprüfung liegt in `harness/sensors/durchstich.md`.

**Validierung und Grenzen.** Der Validator hat die Berichte zu getrennten Freigaben, Rechtewechsel
und Abbruch gegen das Risiko einer unbeabsichtigten Offenlegung geprüft. Das Testkit macht diese
Prüfung für Integratoren wiederholbar. Eine neue Endnutzerfunktion ist nicht Gegenstand des Slice.
Die Schnittstelle für `SEC-24` (d) und die weitere Komposition prüft
[slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) mit RF-1.
Den Auftrag aus (e) übernimmt
[slice-664](../open/slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md).
Den Tresor stellt [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) um.
Die Läufe und die Rückführung danach prüft
[slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md).

**Register.** Ergänzt sind die Belege zum
[Abweichung am Double](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/evidence/slice-168.md),
zum [Rechtewechsel](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-168.md),
zur [fehlenden Gegenprobe](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-168.md)
und zur [Laufdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-168.md).
Die [Wellen-Closure](../wave-004-kern.md) prüft T3 aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut.

**Gemeinsamer Stand.** Auf `4aa80d7eb` mit dem Code aus slice-446 und slice-563 bestand
`make test contract-test integration-test spec-abdeckung stempel-check gates`.
Alle 626 Vertragsfälle und fünf Integrations- und Generatoreinheiten bestanden.
`make stempel-check` bestätigte die Stempel. `make process-proof-check` prüfte 3955 Formen je JDK ohne
Befund. Keines der 23 Module lag unter der Abdeckungsgrenze. `make spec-abdeckung` zählte 4636 Fälle
mit Kennung und meldete null Formbefunde. Im Gesamtbestand blieben 586 Festlegungen ohne Nachweis.
Der Commit `bbe117316` enthält die erzeugten Stempel, Messdateien und die
[Matrix](../../../developer/spec-abdeckung.md). Der geprüfte Baum stimmt mit diesem Commit überein.

### E2E-Läufe der Closure

Die Targets liefen nacheinander gemäß `SPEC-542` Anm. 10 Nr. 6 b) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
Seit dem übernommenen Stand von slice-563 (`5ecd4ee6b`) änderte sich auf `main` bis `4c4a3ca23`
allein Markdown unter `docs/`. Für diesen Abgleich gilt die Ausnahme in Nr. 6 b).

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | `bbe117316` | 0 | 412 | 0,071 s | 1469 s |
| `make keycloak-e2e-embedded` | `bbe117316` | 0 | 15 | 0,075 s | 182 s |

Beide Läufe dauerten zusammen 1651 Sekunden. Der Rechner hat 20 logische CPUs und rund 31 GiB RAM.
Nach 2 GiB Reserve blieben rund 29 GiB für gemeinsame Buchungen. Je Scope galten 300 % CPU, 3 GiB RAM,
kein Swap und ein Zeitlimit von 3600 s. PostgreSQL erhielt 200 % und 1 GiB, jedes Archiv 100 % und 512 MiB.
Embedded reservierte mit vier Archivplätzen 6 GiB. Mit zwei Archivplätzen und Keycloak (200 % und 1,5 GiB)
betrug die Reservierung 6,5 GiB. Die CPU-Limits galten je Scope und Dienst gemäß
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).
Die [Paarversuche](../../adr/belege/0239/README.md) nach
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) belegen die Isolation der Arbeitsbäume,
Gradle-Ablagen, Berichte, Compose-Projekte, Ports, Netze und Volumes auf diesem Rechner.

Während `make e2e-embedded` liefen zeitweise folgende Targets.

- Für slice-448 liefen auf `main` die Übergabe per `make slice-mv` und `make docs-check-host`.
  Der eigene Arbeitsbaum führte `make environment-check-repo d-check-verify build-tools-verify`,
  `make port-signaturen-check` und
  `make docs-check-host umzugsbilanz test contract-test integration-test spec-abdeckung stempel-check gates` aus.
  Dazu kam `make test` in einer getrennten Kopie.
- Für slice-704 liefen `make docs-check-host` und
  `make test contract-test integration-test spec-abdeckung stempel-check gates`.
- Für slice-738 lief `make docs-check-host`.
- Für slice-745 liefen `make process-proof-check` und
  `make test contract-test integration-test spec-abdeckung stempel-check`, `make gates` und `make e2e-embedded`.

Mit `make keycloak-e2e-embedded` überschnitten sich die beiden Prüfungen von slice-448
(`make docs-check-host umzugsbilanz test contract-test integration-test spec-abdeckung stempel-check gates`
und `make test` in der Gegenprobe) sowie `make e2e-embedded` von slice-745.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Testkit und Tests von
`blf-testing` und der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-29 im [Register](../observations/README.md)
gesichtet. Die Matrix berücksichtigt `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/falltabelle-beschreibt-anderen-ablauf`. Für die Laufbelege gilt
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.

Alle berührten Sub-Areas GF.
