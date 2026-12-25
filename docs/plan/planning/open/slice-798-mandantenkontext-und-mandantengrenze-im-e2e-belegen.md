# Slice slice-798: Mandantenkontext, Mandantengrenze und Leserechte im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-010`, `E2E-020`) · `SPEC-300` · `SPEC-301` · `SPEC-302` · `SPEC-126` ·
`SPEC-123` · `SPEC-086` · `SPEC-125` · `SPEC-057` (`SEC-29`) — gelesen, nicht geändert.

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

**Ziel:** In der Basiskomposition mit PostgreSQL laufen `E2E-020` bis auf den Aufruf mit zwei verschiedenen Mandanten,
`E2E-010` bis auf die Gleichheitsauswahl und `SEC-29` (a) bis (e) samt (g) am Objektport.

**Bestand zu `SEC-29`:** Kein Fall trägt die Kennung, und kein E2E-Fall prüft die Rollenmatrix. Teile laufen in
`make test` am Kern mit einer Test-Policy: `OQP-SC-01` zu (d), `OCP-SC-07` und `OCP-SC-08` zu (e),
`ObjectAttributeChecksTest` zu `HIDE` in (a). Sie prüfen weder das Modell noch die fünf Principals; den Tag tragen
deshalb die Zellen S1 bis S6.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Gleichheitsauswahl aus `E2E-010` — [slice-797](slice-797-objekte-nach-gleichem-wert-auswaehlen.md) baut die
  Operation und trägt den Teilfall (Q18), ebenso
  `SEC-29` (f) am Port (Q17); den Teil von (f) über die Schnittstelle trägt
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Nicht die sieben Szenarien zu Typen, Mandanten und Pseudonymen aus
  [slice-707](slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) — sie liegen in einer anderen Welle.
- Nicht die weitere Komposition — [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Nicht der Aufruf mit zwei verschiedenen Mandanten aus `E2E-020`: Nur die Eingaben der Laufzeit tragen einen eigenen
  Mandanten; [slice-796](slice-796-regelabhaengigkeiten-abfragen.md) baut die erste davon und trägt den Teilfall (A2).
- Keine Änderung am Hauptcode; allein das Testkit folgt dem Text zu `OBJECT_REFERENCED` (S5, S7). Ein Befund geht als
  eigener Slice an die Stelle, die ihn verursacht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Mandantenkontext:** `E2E-020` läuft bis auf den Aufruf mit zwei verschiedenen Mandanten (M1, M3 bis M7).
- [ ] **Mandantengrenze:** `E2E-010` läuft bis auf die Gleichheitsauswahl (T1 bis T5).
- [ ] **Leserechte:** `SEC-29` (a) bis (e) und (g) laufen am Objektport, und das Testkit
      verlangt `OBJECT_REFERENCED` ohne Referenzierer (S1 bis S7).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Der Diff ändert `referenzanwendung/`: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`;
      §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (je eine neue Klasse zu `E2E-020`, `E2E-010` und `SEC-29`; Fixture der fünf Principals) | neu | M1, M3 bis M7; T1 bis T5; S1 bis S6 |
| ebenda, Mitschnitt der Anweisungen an der Verbindungsquelle der Komposition | neu | M7 |
| `blf/testing/blf-testing/src/testFixtures`: `MemoryObjectCommands.kt` (`checkReferences`), `ObjectPortDefect.kt` | update | das Double nennt keinen Referenzierer; `CMD_DELETE_REFERENCED_NAMES_ALL` nennt ihn (S7) |
| `blf/testing/blf-testing/src/main`: `ObjectRelationWriteScenarios.kt` (`namesOnlyReadableReferencers`) | update | der Fall verlangt, dass auch die lesbare Kennung fehlt (S7) |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** etwa neun Kotlin-Dateien (Schätzung), 18 Zellen.

**Folge für die Stempel:** Das Testkit ist Eingang der Einheiten, die seine Fälle fahren. `make gates` fährt deren
Tests neu; nennt `make stempel-check` danach Integrationseinheiten, fährt die Closure `make integration-test` (§2).

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | `E2E-020`: Aufruf ohne `tenantId` | `TENANT_CONTEXT_MISSING` | E2E | fehlender Mandant fällt auf den einzigen bestehenden zurück |

| M3 | unbekannter Mandant | `TENANT_UNKNOWN` | E2E | Prüfung entfällt |
| M4 | Verwaltungskontext an einem Datenport | `TENANT_CONTEXT_MISSING` | E2E | Verwaltungskontext gilt für jeden Mandanten |
| M5 | A über `TenantRegistry` auf `SUSPENDED`, danach auf `ACTIVE`; Aufrufe in B vor, während und nach der Sperre | in A `TENANT_SUSPENDED`, danach gelingt derselbe Aufruf; in B nie abgewiesen | E2E | Sperre wirkt nicht; Sperre gilt für die Installation; Sperre bleibt nach der Aufhebung |
| M6 | Ereignis ohne `tenantId` am Nachrichteneingang; Basiskomposition mit gebundenem Nachrichteneingang wie in `BrokerIntakePostgresTest` | Antwort `ACKNOWLEDGE`; `blf.events.rejected` zählt einmal mit `code` `TENANT_CONTEXT_MISSING`; der Handler läuft nicht | E2E | Eingang nimmt den Mandanten des Consumers |
| M7 | Wirkung bei M1 und M3 bis M6; in A ist ein Modell aktiv, M3 und M5 je lesend und ändernd, die Änderung in A erhöht nach dem Modell den Rechtezähler; danach derselbe Aufruf nach der Aufhebung | keine Mutation, kein Ereignis, kein Auftrag, keine Daten eines Mandanten in der Antwort; bei M1, M4 und M6 keine Anweisung an die Datenbank; bei M3 und M5 lesend allein Mandantensatz und Rechtezähler, ändernd allein der Mandantensatz, je Anweisung mit der `tenantId` des Aufrufs. Gegenprobe: Der gelingende Aufruf nennt im Mitschnitt das Modell und die Objekttabelle | E2E | Modell vor dem Mandantensatz gelesen; Mandantensatz bei fehlendem Mandanten gelesen; Anweisung ohne `tenantId`; der Mitschnitt bleibt leer |
| T1 | `E2E-010`: aus A Lesen, Ändern und Löschen mit der Kennung eines Objekts aus B, je neben einer nicht vorhandenen Kennung | beide Antworten gleich | E2E | Mandant fehlt in der Abfrage des Objektspeichers; eigener Code für die fremde Kennung |
| T2 | aus A eine Relation auf ein Objekt in B; Ändern und Löschen der Relation in B | `RELATION_INVALID`; wie nicht vorhanden | E2E | Ziel ohne Mandanten gelesen |
| T3 | Bestand in B nach T1 und T2: Objekt, Relation, Regelpaket, Outbox-Ereignis | Versionen und Historie unverändert, kein Ereignis und kein Audit in B | E2E | Abweisung wird in der Kette von B erfasst |
| T4 | derselbe `@Unique`-Wert in A und in B, danach ein zweites Mal in A | gelingt; gelingt; `UNIQUENESS_VIOLATED` | E2E | Eindeutigkeit über Mandanten hinweg |
| T5 | Audit-Ketten von A und B | eigene Kettenwurzel; keine Kette nennt den anderen Mandanten | E2E | gemeinsame Kette |
| S1 | `SEC-29` (a), fünf Principals nach Anm. 7: O lesen, je mit `HIDE`, mit `DENY` und ohne Festlegung für A | wer A nicht lesen darf: bei `HIDE` und ohne Festlegung fehlt A, die übrigen Attribute sind da; bei `DENY` `ACCESS_DENIED`; wer A lesen darf, erhält es; (3) je `ACCESS_DENIED` | E2E | `HIDE` liefert den Wert; `DENY` lässt ihn nur weg; ohne Festlegung wird er geliefert |
| S2 | (b), je Principal: A ohne Festlegung schreiben, neben einem erlaubten Attribut | `ACCESS_DENIED`; Objekt und Version unverändert | E2E | das Schreibrecht am Attribut wird nicht gefragt; das erlaubte Attribut wird geschrieben |
| S3 | (c), je Principal: Objekt eines Typs, zu dem das Modell keine Regel nennt | `ACCESS_DENIED` ohne Werte | E2E | ohne Regel gilt `ALLOW` |
| S4 | (d), je Principal: nicht vorhandene Kennung; nicht lesbares Objekt | nicht vorhanden: (1) und (5) `OBJECT_NOT_FOUND`, sonst `ACCESS_DENIED`; nicht lesbar: immer `ACCESS_DENIED`; für (2) bis (4) Code und Text beider Antworten gleich | E2E | Existenz vor dem Recht geprüft; (2) gilt als uneingeschränkt |
| S5 | (e), je Principal mit Schreibrecht: Relation auf ein nicht vorhandenes und auf ein nicht lesbares Ziel; Löschen eines Objekts, auf das allein ein nicht lesbares, und eines, auf das ein lesbares Objekt zeigt | je `RELATION_INVALID` mit gleichem Text; `OBJECT_REFERENCED` in beiden Fällen mit gleichem Text, ohne Kennung, Typ und Zahl der Referenzierer | E2E | nicht lesbares Ziel ergibt `ACCESS_DENIED`; die Antwort nennt die Kennung des lesbaren Referenzierers |
| S6 | (g) nach S1 bis S5: Antworten, Fehlermeldungen, Outbox und Log; Bestand vor und nach jedem abgewiesenen Aufruf | der Canary fehlt überall; keine Mutation, kein Ereignis | E2E | Canary in der Fehlermeldung von S2; Ereignis bei einer Abweisung |
| S7 | Vertragsfall `OCP-SC-07`: Löschen mit einem lesbaren und einem nicht lesbaren Referenzierer, gegen Double und Kern | `OBJECT_REFERENCED` ohne eine der beiden Kennungen | Unit (`make contract-test`) | `CMD_DELETE_REFERENCED_NAMES_ALL`: das Double nennt die Referenzierer |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `E2E-020`: Aufrufe | M1, M3 bis M6 |
| `E2E-020`: Kontext und Eingabe nennen verschiedene Mandanten | Ausnahme: [slice-796](slice-796-regelabhaengigkeiten-abfragen.md), A2; der Objektport nimmt den Mandanten allein im Kontext |
| `E2E-020`: vor jedem Zugriff; Anweisungsprotokoll (Text ausstehend, §4) | M7 |
| `E2E-020`: nach der Aufhebung; Mandant B | M5 |
| `E2E-010`: Lesen, Ändern, Löschen | T1 |
| `E2E-010`: Gleichheitsauswahl | Ausnahme: [slice-797](slice-797-objekte-nach-gleichem-wert-auswaehlen.md), Q18 |
| `E2E-010`: Relation | T2 |
| `E2E-010`: B unverändert | T3 |
| `E2E-010`: `@Unique`-Wert; Ketten | T4; T5 |
| `SEC-29` (a) / (b) / (c) / (d) / (e) | S1 / S2 / S3 / S4 / S5, S7 |
| `SPEC-126`: `OBJECT_REFERENCED` nennt keinen Referenzierer | S5, S7 |
| `SEC-29` (f) | Ausnahme: [slice-797](slice-797-objekte-nach-gleichem-wert-auswaehlen.md), Q17; Schnittstelle: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md), LR-1 |
| `SEC-29` (g); in allen Fällen keine Mutation, keine Outbox | S6 |
| `SEC-29`, Spalte „beide“: weitere Komposition | Ausnahme: [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| DoD Mandantenkontext / Mandantengrenze / Leserechte | M1, M3 bis M7 / T1 bis T5 / S1 bis S7 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Für M7 liegt
[slice-799](slice-799-mandanten-vor-modell-regelstaenden-und-abbildungen-pruefen.md) in `done/`; er ändert den
Hauptcode, den M7 belegt. Die übrigen Zellen haben keinen Vorgänger. Beide Texte liegen auf `main`:

1. `SPEC-126` und `SEC-29` (e) zu `OBJECT_REFERENCED`; Review und Freigabe des Nutzers stehen aus.
2. `SPEC-085` (`E2E-020`) und `SPEC-300` Nr. 3 zum Anweisungsprotokoll; der Text ist geprüft, die Freigabe des Nutzers
   steht aus. T1 bis T5 und S1 bis S7 hängen nicht daran.

Der Nutzer hat den Bau noch nicht freigegeben. Den Aufbau der fünf Principals nutzt auch
[slice-797](slice-797-objekte-nach-gleichem-wert-auswaehlen.md); wer zuerst baut, legt ihn an.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): M1 und M3 bis M7 gehen als eigener Slice direkt danach, ebenso, wenn
  [slice-799](slice-799-mandanten-vor-modell-regelstaenden-und-abbildungen-pruefen.md) beim Start noch
  nicht in `done/` liegt.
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

- Teile beider Szenarien könnten schon belegt sein, ohne ihre Kennung zu tragen; dann bekommt der bestehende Fall den
  Tag statt eines zweiten — **Ausgang:** bei der Closure.
- Offen war, ob `OBJECT_REFERENCED` lesbare Referenzierer nennen muss — **Ausgang:** entfallen; nach dem Text des
  Architects nennt die Antwort keinen, der Kern bleibt, und das Testkit zieht nach (S5, S7).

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Tests der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
