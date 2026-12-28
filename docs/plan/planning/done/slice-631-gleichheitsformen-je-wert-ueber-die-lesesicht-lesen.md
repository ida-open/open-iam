# Slice slice-631: Gleichheitsformen je Wert über die Lesesicht lesen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Regeln,
c)) · [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Nr. 1 bis 3) ·
[ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md)

**Berührte Spec-Stellen:** `SPEC-388` Nr. 7, 7 a), 7 b) und `PDS-CT-07` · `SPEC-238` Nr. 1 d) · `SPEC-236` Nr. 3 a) ·
`SPEC-393` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-631.

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lesesicht nennt mit `valueEqualityForms` die Gleichheitsformen zu einer gelesenen Form, auch wenn das
Objekt inzwischen einen anderen Wert trägt. Der Dekorator der Pseudonymisierung lässt dabei Formen vernichteter
Schlüssel weg.

**Warum ein eigener Slice:** Die neue Operation trifft jede Umsetzung von `PolicyReadView`; die meisten Änderungen
sind eine Zeile. Zusammen mit Speicher und Engine wäre das zu viel für einen Lauf.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Aufruf durch die Engine —
  [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
  [slice-635](../open/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md).
- Keine Änderung an `equalityForms` und am Vergleich der Policy — gebaut nach
  [ADR-0123](../../adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md).
- Keine Regel gegen den Aufruf von `keys` —
  [slice-634](../done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Operation:** `PolicyReadView.valueEqualityForms` ist in PostgreSQL und im Double umgesetzt; `PDS-CT-07` läuft
      gegen beide.
- [x] **Filter:** Der Dekorator nennt allein Formen unter lesbaren `MAC`-Schlüsseln und wirft bei einem Ausfall von
      `keys` `POLICY_UNAVAILABLE`, wie bei `equalityForms`.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün. — Exit 0 auf `6da1121fc` und auf `main` `f5a2aa576`, siehe §7.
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/PolicyData.kt` | update | Neue Operation mit KDoc |
| `blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PostgresPolicyDataSource.kt`, `PostgresRegisteredObjectStore.kt` | update | Lesen aus `pfv_` |
| `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/pseudonym/ReadableEqualityForms.kt` | update | Filter; ohne eigene Umsetzung reicht die Delegation ungefiltert durch |
| `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/MutationReadView.kt` | update | Reicht über die Delegation schon durch; allein KDoc, Fall in `MutationReadViewTest.kt` |
| `blf/core/blf-policy/src/main/kotlin/io/github/pt9912/openiam/blf/policy/ModelCaseState.kt` | update | Umsetzung der Lesesicht eines Prüffalls: leere Liste am Objekt, sonst `null`; Fall in `ModelCaseStateTest.kt` |
| `NoPolicyData.kt`, `BlfObjectPolicyData.kt` (Referenzanwendung) | update | `null` ohne Objekte bzw. `PORT_NOT_CONFIGURED` wie bei den Nachbarn; Fälle in `PolicyLesesichtTest.kt` |
| `blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPolicyData.kt`, `PolicyDefect.kt`; `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyDataSourceContract.kt` | update | Double, eingespielte Verletzungen, `PDS-CT-07` |
| `MemoryValueFormsView.kt`, `PolicyValueFormsCase.kt` (`blf-testing`) | neu | Lesen je Wert im Double und Rumpf von `PDS-CT-07` in eigener Datei |
| `Defect.kt`, `MemoryValueForms.kt`, `MemoryPolicySystem.kt` | update | Verletzung „nur die Formen der ersten Mutation“; Lesesicht über einem verletzten Objektspeicher |
| `PolicyViolationTest.kt`, `ContractViolationTest.kt`, `ContractGateTest.kt` | update | Sollmenge der Verletzungen, `PDS-CT-07` in der Fallliste |
| Testsichten in `blf-policy`, `blf-engine`, `blf-security`, der Referenzanwendung und `BeispielPolicy.kt` | update | je eine Zeile; die Übersetzung nennt sie |
| `ReadableEqualityFormsTest.kt`, `PostgresPolicyDataSourceTest.kt`, `PostgresRegisteredObjectStoreTest.kt`, `PolicyDatenSicht.kt` | update | Zellen; `PolicyDatenSicht` übersetzt den Typ auch für `update`, `versions`, `delete` und `removeForms` |
| `tools/repo/ports/signaturstand.txt` | erzeugt | `make port-signaturen-schreiben` |
| `docs/user/eigenen-adapter-schreiben.md` | update | Neue Pflicht der Lesesicht |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** etwa 24 Kotlin-Dateien, davon rund 12 mit einer Zeile. **Gemeinsame Dateien:** `MutationReadView.kt` und
`signaturstand.txt` auch mit
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md); wer als Zweiter nach `main`
geht, gleicht ab.

**Abgleich mit dem Stand vom 2026-12-24:** slice-604, 650, 696, 722, 727 und 728 ändern keine Umsetzung von
`PolicyReadView`. slice-317 liegt in `done/`, ein Abgleich mit ihm entfällt. `PersistenzVertragsfaelleTest.kt` fährt den
Vertrag der Lesesicht bereits und bleibt unverändert. Die Zellen L4a, L4b, L9a, L10a und L11 bis L13 kommen hinzu.

**Matrix nach Klassen:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | `PDS-CT-07`, Versionen 1 bis 3 und 5: Abruf je mit der Form aus der Version | Version 1 nur `k1`; 2, 3 und 5 die Formen ihres Werts unter beiden Schlüsseln, aufsteigend nach `keyId` | Contract und Integration; Ordnung in PostgreSQL: Unit | Formen des geltenden Werts; ohne Ordnung |
| L2 | `PDS-CT-07`: zweites Objekt, derselbe Wert zweimal gesetzt | beide Formen für beide Versionen | Contract und Integration | nur die Formen der ersten Mutation |
| L3 | `PDS-CT-07`: nie gesetzte Form; Form des einen Objekts am anderen | leere Liste | Contract und Integration | Objekt fehlt in der Bedingung |
| L4 | `PDS-CT-07`: unbekannte Kennung; anderer Mandant; anderer Typ | `null` | Contract und Integration | Mandantenbedingung entfernt; leere Liste statt `null` |
| L4a | `PDS-CT-07`: Mandant B führt ein Objekt gleicher Kennung mit derselben Ablageform und einem dritten Schlüssel, dazu ein eigenes Objekt | A nennt nie die Form unter dem dritten Schlüssel, B nur seine; nach Entfernen und Löschen in A bleibt B unberührt | Contract und Integration | Mandantenbedingung an den Formen bzw. am Objekt entfernt |
| L4b | `PDS-CT-07`: Attribut ohne abgelegte Formen am Objekt eines anderen Mandanten | `null` | Contract und Integration | Mandantenbedingung am Attribut ohne Formtabelle entfernt |
| L5 | `PDS-CT-07`: Abruf nach `update` in derselben Transaktion mit einer zuvor gebildeten Sicht | nennt die eben geschriebenen Formen | Contract und Integration | Lesen aus eigener Verbindung; Sicht hält den Stand |
| L6 | `PDS-CT-07`: `removeForms` für `k1` bis 0; danach Löschen | keine Form unter `k1`, die unter `k2` weiter unter derselben Ablageform; danach `null` und keine gespeicherte Zeile | Contract und Integration; Zählung nach dem Löschen: Contract | `removeForms` nur am geltenden Stand; Zeilen beim Löschen stehen lassen |
| L7 | Sicht mit `scope = INSTALLATION` | `null`, `keys` nicht gelesen, auch wenn die Quelle Formen nennt | Unit | `keys` wird gerufen |
| L8 | Dekorator: Schlüssel aktiv, abgelöst, widerrufen, kompromittiert, vernichtet, mit Zweck `VAULT`, nicht in `keys` | Formen der ersten vier bleiben, die übrigen fehlen | Unit | Filter fehlt an der neuen Operation (Delegation); `destroyedAt` ungeprüft |
| L9 | Dekorator: `keys` wirft, überschreitet 1000 ms, liefert keine Liste, Provider fehlt; danach neue Sicht | `POLICY_UNAVAILABLE`, nie leere Liste; die nächste Sicht liest neu | Unit | Ausfall als leere Menge; Ausfall wird gehalten |
| L9a | Dekorator: Ausfall von `keys`, Quelle liefert `null` | `POLICY_UNAVAILABLE` | Unit | `keys` allein bei gefundenem Objekt gelesen |
| L10 | Dekorator: beide Operationen in einer Sicht; Quelle liefert `null` | `keys` höchstens einmal gelesen; `null` bleibt `null` | Unit | zweites Lesen; `null` wird zur leeren Liste |
| L10a | Ein Dekorator, mehrere Sichten: Schlüssel zwischen zwei Sichten vernichtet; Sicht eines zweiten Mandanten mit anderem Schlüsselbestand; je Operation | jede Sicht folgt dem Schlüsselbestand ihres Mandanten bei ihrem ersten Abruf | Unit | Menge lesbarer Schlüssel im Dekorator gehalten, gemeinsam oder je Mandant |
| L11 | Objektspeicher PostgreSQL: Anweisung je Attribut mit und ohne Formtabelle, fremder Geltungsraum | Mandant, Objekt und Ablageform gebunden, Ordnung nach `key_id`; fremder Geltungsraum vor jeder Anweisung abgewiesen | Unit | Bedingung oder Ordnung aus der Anweisung entfernt |
| L12 | Vorher- und Nachherbild einer Mutation (`MutationReadView`) | Antwort der Lesesicht, auch `null` | Unit | leere Liste statt Durchreichen |
| L13 | Prüffall (`ModelCaseState`), `NoPolicyData`, `BlfObjectPolicyData` | leere Liste oder `null`; `null`; `PORT_NOT_CONFIGURED` | Unit | stets leere Liste bzw. `null` |

**Grenzen der Belege:**

- L1, Ordnung: Ohne `ORDER BY` bleibt die Integration grün. In PostgreSQL wird allein der Unit-Fall rot, der den
  Wortlaut der Anweisung hält (L11); eine absteigende Ordnung wird auch in der Integration rot.
- L5, eigene Verbindung: Die Mutation hat der Verifier gegen PostgreSQL gefahren, sie ist rot
  ([Verifikation](../../../reviews/2026-12-24-slice-631-verifikation.md)).
- L6, Löschen: Bleiben die Formen je Wert stehen, endet der Fall in PostgreSQL am Fremdschlüssel (`OBJECT_REFERENCED`).
  Die Zählung der Restzeilen wird allein am Double rot.
- L11, fremder Geltungsraum: Die Mutation hat der Reviewer gefahren, sie ist rot
  ([Review](../../../reviews/2026-12-24-slice-631-review.md), „Selbst gefahren“).

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-388` Nr. 7: Signatur, Ordnung nach `keyId`, `null` bei fehlendem Objekt | L1, L4 |
| 7 a): gilt allein in ihrer Transaktion, liest deren eigene Schreibvorgänge | L5 |
| 7 b): Formen unter `form`, auch wenn nicht der geltende Wert; leere Liste; `null` | L1, L3, L4 |
| 7 b): Klartext trägt sie nie | Ausnahme: `EqualityForm` führt allein `keyId` und `form` |
| 7 b): allein lesbare `MAC`-Schlüssel, `keys` beim ersten Abruf, `destroyedAt` ab der Vernichtung | L8, L9a, L10, L10a |
| 7 b): `scope = INSTALLATION` | L7 |
| 7 b): Persistenzadapter filtert nicht | L1, L11: Der Vertrag läuft ohne Dekorator und ohne `keys` |
| 7 b): Frist, Ausfall, nicht gehalten | L9; Frist in einer Entscheidung unverändert, bestehende Fälle |
| `PDS-CT-07`, jeder Teil | L1 bis L6, L4a, L4b |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile `PDS-CT-07`: alle sechs Mutationen | L1 bis L6 und [slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) S3, S6, S7 |
| `SPEC-238` Nr. 1 b) in der Fassung vom 2026-12-23: Die Kennung eines anderen Mandanten ergibt wie eine unbekannte `null`, die leere Liste gehört allein zu einem Objekt des eigenen Mandanten | L3, L4; dass die Engine beide gleich behandelt: [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) (V9) |
| DoD Operation / Filter | L1 bis L6 / L7 bis L10 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) liegt
in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Der Dekorator geht mit L7 bis L10 in einen eigenen Slice; bis dahin wirft seine
  Umsetzung der neuen Operation.
- `in-progress` → `open` (blockiert): `PDS-CT-07` verlangt eine Zusage, die `SPEC-441` am Objektspeicher ausschließt.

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

- Eine Testsicht, die Aufrufe weiterreicht, könnte ungefiltert antworten und einen Fehler verdecken — **Ausgang:**
  weiter offen. Heute ruft weder Engine noch Policy die Operation. `GuardFixture` und `DecisionFixture` stellen aber
  allein `equalityForms` und reichen `valueEqualityForms` an die innere Sicht weiter. Ab dem ersten Aufrufer kann das
  einen Fehler verdecken;
  [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)
  führt es in §6. Register:
  [eigener Fake ohne Vertragslauf](../observations/BEO-ALL/fake-eines-ports-ohne-vertragslauf/evidence/slice-631.md).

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

**Closure, 2026-12-24.** Die Lesesicht nennt mit `valueEqualityForms` die Gleichheitsformen zu einer gelesenen Form,
auch wenn das Objekt inzwischen einen anderen Wert trägt. Formen vernichteter Schlüssel lässt der Dekorator weg; fällt
die Schlüsselverwaltung aus, wirft er. Noch ruft keine Regel die Operation; das baut slice-615.

- **Was hat funktioniert:** Review und Verifikation fanden im Produktivcode keinen Fehler. Der Vertragsfall `PDS-CT-07`
  läuft gleich gegen Double und PostgreSQL.
- **Was ging anders als geplant:** Die Zellen L10a und L4b kamen erst durch Review und Verifikation dazu. Beide Zusagen
  hielt der Code, aber kein Fall.
- **Läufe und Befunde:** Abschnitte unten. Gate-Nachweis und Laufnachweise nennen `6da1121fc` mit sauberem Arbeitsbaum:
  `make e2e-embedded` 276 Fälle, `make keycloak-e2e-embedded` 14 Fälle und der ganze Weg, kein Fehler, keiner
  übersprungen. Danach ändern sich allein Markdown-Dateien unter `docs/` und `spec/`, auch durch den Merge von `main`
  (`b5b3e2dda`). Nach `SPEC-542` Anm. 10 Nr. 6 b) gelten beide E2E-Läufe weiter. `stempel.sh check` nennt keine Einheit
  ohne gültigen Stempel.
- **Auf `main`:** `make test`, `make spec-abdeckung` und `make gates` auf `f5a2aa576` je Exit 0, ohne geänderte Dateien.
- **Übergaben an slice-615:** W3 mit dem Vorrang von `afterEqualityForms` (F-3) und das Risiko aus §6.
- **Lerneintrag, benannte Lücke:** Der Fall „eine zweite Sicht liest neu“ baute je Aufruf einen neuen Dekorator. Hält
  der Dekorator die lesbaren Schlüssel für immer, blieb der Fall deshalb grün; in der Anwendung hätte ein vernichteter
  Schlüssel bis zum Neustart weiter gezählt. L10a benutzt jetzt einen Dekorator für mehrere Sichten und Mandanten.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Sagt eine Zusage etwas über den nächsten Aufruf, benutzt der
  Fall dasselbe Objekt weiter, so lange wie die Komposition es hält.
- **Beobachtungs-Register:** Belege zu
  [tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-631.md) (F-1, V-1, V-2),
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-631.md) (F-1,
  V-3) und zum Risiko aus §6. F-2 und F-3 ohne Eintrag: im Plan bzw. in slice-615 nachgetragen.
- **Risiken aus §6:** eines, weiter offen; Begründung dort.

### Läufe

Nacheinander gefahren am 2026-12-24 auf dem Stand mit `main` `4ce502cbe`. Zwischen `3f417bd6d` und `6da1121fc` ändern
sich allein Stempel und Matrix, danach allein Markdown-Dateien unter `docs/` und `spec/`.

| Target | Commit | Exit |
|---|---|---|
| `make process-proof-check` | `3f417bd6d` | 0 |
| `make test` | `3f417bd6d` | 0 |
| `make contract-test` | `3f417bd6d` | 0 |
| `make integration-test` | `3f417bd6d` | 0 |
| `make spec-abdeckung` | `3f417bd6d` | 0 |
| `make gates` | `6da1121fc` | 0 |
| `make e2e-embedded` | `6da1121fc` | 0 |
| `make keycloak-e2e-embedded` | `6da1121fc` | 0 |

### Befunde aus Review und Verifikation

- **F-1, V-1** ([Review](../../../reviews/2026-12-24-slice-631-review.md)): behoben mit `fd438948a`, Zelle L10a. Hält
  der Dekorator die Menge lesbarer Schlüssel gemeinsam, je Mandant oder allein für `valueEqualityForms`, wird der
  Fall auf JDK 21 und 25 rot.
- **F-2:** Die Grenzen zu L1, L5, L6 und L11 stehen in §3.
- **F-3:** Der Plan von
  [slice-615](../in-progress/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)
  nennt in W3
  den Vorrang von `afterEqualityForms` und das angelegte Objekt.
- **V-2** ([Verifikation](../../../reviews/2026-12-24-slice-631-verifikation.md)): behoben, Zelle L4b. Ohne
  Mandantenbedingung am Attribut ohne Formtabelle wird `PDS-CT-07` am Double und gegen PostgreSQL (Mutation auf
  `3f417bd6d`) rot.
- **V-3:** bleibt als Grenze: Der Fristfall belegt, dass der Aufruf endet, nicht den Wert 1000 ms außerhalb einer
  Entscheidung.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`,
`blf-security`, `blf-persistence-postgresql`, `blf-testing` und Durchreichungen in weiteren Modulen.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Bau am
2026-12-24 gegen das [Register](../observations/README.md) wiederholt: `BEO-ALL/fake-eines-ports-ohne-vertragslauf` und
`BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`, beide verkörpert.

Alle berührten Sub-Areas GF.
