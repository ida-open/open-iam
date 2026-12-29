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
  [slice-795](../open/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md): Sie brauchen
  [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
  [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md), die Rückführung nicht.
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

- [ ] **Port:** `make test` führt `PSEUDO-E2E-006.1` bis `.24` am Double und am Kern aus.
      `make contract-test` weist beide Umsetzungen aus (S1 bis S3, S8). S4 prüft den Speicher in `make test`.
- [ ] **E2E:** `PSEUDO-E2E-006` und `SEC-24` (a) bis (d) und (f) laufen in `make e2e-embedded` (S5 bis S7, S9).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Der Diff ändert `referenzanwendung/` (`SPEC-542` Anm. 10 Nr. 7). Nach Nr. 6 b) laufen alle E2E-Targets
      nacheinander auf dem Stand für `main`. §7 nennt je Target Exit, Commit, Rechnerprofil, Limits, gleichzeitig
      laufende Targets, Wartezeit bis zum Start und Laufzeit.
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

[slice-795](../open/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md) wartet auf diesen Slice.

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

- Der Kern lässt eine Zuordnung vor der Einbindung der Identitätsverwaltung nicht zu, und S3 entfällt mit diesem Grund —
  **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Testkit und Tests von
`blf-testing` und der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-29 im [Register](../observations/README.md)
gesichtet. Die Matrix berücksichtigt `BEO-ALL/szenario-der-nachweisliste-ohne-fall` und
`BEO-ALL/falltabelle-beschreibt-anderen-ablauf`. Für die Laufbelege gilt
`BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`.

Alle berührten Sub-Areas GF.
