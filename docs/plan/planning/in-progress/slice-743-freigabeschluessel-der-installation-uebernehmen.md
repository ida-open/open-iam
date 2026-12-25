# Slice slice-743: Freigabeschlüssel der Installation übernehmen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — die Welle verlangt die Übernahme in §4 vor ihrer Closure.

**Bezug:**
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
(Freigabeschlüssel, Festlegungen für die Installation) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) j) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) Nr. 8

**Berührte Spec-Stellen:** `SPEC-336` Nr. 1 bis Nr. 5 · `SPEC-446` Nr. 3 a) und Nr. 5 · `SPEC-352` Nr. 1 und Nr. 6 ·
`SPEC-354` · `SPEC-128` · `SEC-36` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-743.

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Anwendung übergibt die Freigabeschlüssel der Installation über denselben Port wie die eines Mandanten. Das
Framework übernimmt sie, erfasst jede Änderung im Audit der Installation und stellt den geltenden Stand bereit.

**Herkunft:** [wave-004-kern](../wave-004-kern.md) §4 verlangt die Übernahme und hatte dafür keinen Slice. Dort steht
auch der nebenläufige Fall zu Übernahme und Aktivierung (I13); dieser Slice ändert die Sperre `ordered` und trägt ihn
deshalb.

**Ist, geprüft am Code von `main` am 2026-12-24:**

- `TenantAllowlist` weist `INSTALLATION` mit `PORT_NOT_CONFIGURED` ab. `SPEC-336` nennt diesen Code nicht.
- Die Tabelle `blf_installation_allowlist` (`SPEC-446` Nr. 5) fehlt in der Schemaressource von `blf-catalog`.
- Lesen des Stands und die Sperre nach einem Fehlschlag gibt es nur je Mandant.
- `ALW-SC-01` bis `ALW-SC-10` laufen allein am Double, das die Installation schon kennt. Am Kern läuft keines davon.
- Schon da sind die Prüfung der Liste, die Kette der Installation und ihr `ALLOWLIST_CHANGE` im Audit.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Übergabe und keine Aktivierung von Paketen der Installation —
  [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) baut sie und prüft dort die
  Unterschriften gegen den Stand aus diesem Slice.
- Keine Freigabe der Konfiguration der Installation (`SPEC-554`) —
  [slice-538](../open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) liest denselben Stand.
- Kein `actor` und kein `WARN` für den Mandanten und keine gemeinsame Prüfung der Angabe —
  [slice-782](../done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md) Nr. 11; dieser
  Slice wendet beides auf die Installation an.
- Kein `FrameworkLifecycle` —
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md). Hier zählt allein, dass
  die Übergabe vor der Initialisierung mit `NOT_INITIALIZED` endet.
- Keine eigene Prüfung der Zeichen in `keyId` und `principal` — sie baut
  [slice-782](../done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md) Nr. 12 in der
  gemeinsamen Prüfung der Liste; hier belegt I5, dass sie auch für die Installation gilt.
- Kein Upgrade vorhandener Entwicklungsdatenbanken und kein eigenes Target dafür — sie werden neu angelegt (Entscheidung
  des Nutzers vom 2026-12-24, nach Angabe des Koordinators). Es gibt noch kein Release, und einen Stand der
  Installation, der zu übernehmen wäre, gibt es nicht.
- Kein verteilter Lauf — [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Übernahme:** `AllowlistPort.apply` nimmt `INSTALLATION` an: gültige Kennung, geprüfte Liste, eigener Stand mit
      eigener `version` in `blf_installation_allowlist`, je Änderung genau ein `ALLOWLIST_CHANGE` in der Kette der
      Installation, auch bei Abweisung, mit `actor` und `WARN` nach `SPEC-336` Nr. 1.
- [x] **Stand und Sperre:** `blf-catalog` liest den geltenden und jeden früheren Stand der Installation und kennt ihre
      Sperre nach einem Fehlschlag. Stand und Sperre der Installation und jedes Mandanten berühren einander nicht.
- [x] **Nachweis am Kern:** `ALW-SC-01` bis `ALW-SC-10` laufen auch gegen die Umsetzung in `blf-catalog`; die
      Übernahme für die Installation läuft über die Referenzkomposition mit PostgreSQL.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (`referenzanwendung/`); die Closure fährt alle
      E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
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
| `blf/core/blf-catalog/src/main/` (`TenantAllowlist.kt`, `PackageApprovals.kt`) | update | Geltungsraum Mandant oder Installation für Übernahme, Lesen, Sperre und Reihenfolge; Kennung der Installation als Parameter; der Name der Klasse bleibt |
| `blf/core/blf-catalog/src/main/resources/META-INF/open-iam/schema/blf-catalog.yaml` | update | Tabelle `blf_installation_allowlist`: `version` als Schlüssel, `entries` |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistTest.kt`, `TenantAllowlistInputTest.kt`, `CatalogFixture.kt`; neu `TenantAllowlistInstallationTest.kt`, `TenantAllowlistOrderTest.kt`) | neu, update | Einheitsfälle: Installation I1 bis I9, I11, I12; Reihenfolge beim Mandanten I13 |
| `blf/testing/blf-testing/src/main/` (`AllowlistScenarios.kt`) | update | Teil-Vermerk: Der Träger „wave-004-kern beim Anschluss der produktiven Übernahme“ entfällt; genannt sind die Fälle dieses Slice und für die Aktivierung in der Installation [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) |
| `blf/testing/blf-testing/src/test/` (`AllowlistKernelContractTest.kt`) | neu | `ALW-SC-01` bis `ALW-SC-10` gegen `TenantAllowlist` |
| `blf/testing/blf-testing/src/test/` (`KatalogWelt.kt`, `ModellWelt.kt`) | update | Kennung in den Aufbauten |
| `blf/testing/blf-testing/src/testFixtures/` (`MemoryPersistence.kt`) | update | Neue Tabelle im Tabellenbestand, soweit dort aufgezählt |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` (Fixtures unter `ddl/`, Fälle, die Tabellen aufzählen) | update | Neutrales Schema und DDL mit `make integration-ddl-schreiben-blf-persistence-postgresql` |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` (`Basiskomposition.kt`, `BlfModelComposition.kt`) | update | Kennung an `TenantAllowlist` übergeben |
| `referenzanwendung/src/test/` (`ReferenzschemaTest.kt`, `ProzessHerkunftSpeicherTest.kt`) | update | Tabelle im Sollbestand; Aufruf des Konstruktors |
| `referenzanwendung/src/durchstich/` (`TenantPolicyGraphFixture.kt`; neu `TenantAllowlistInstallationPostgresTest.kt`) | neu, update | Fälle für die Installation; Aufruf des Konstruktors |
| `tools/repo/process-proof/soll.tsv` | update | Sollform des Konstruktors von `Basiskomposition`: Er übergibt die Kennung der Installation an `TenantAllowlist`; die übrigen Formen bleiben |
| `docs/user/autorisierung-einrichten.md`, `docs/referenzanwendung/identity-provider-und-active-directory.md` | update | „Die Liste der Freigabeschlüssel übergeben“: Stand, Sperre und Referenzkomposition gelten auch für die Installation |
| `docs/developer/bauen-und-testen.md`, `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Sperre der Installation:** Die Installation hat keinen Mandantensatz, den die Übergabe sperren könnte. Zwei
Übernahmen trennt der Primärschlüssel `version`; die unterlegene endet mit Konflikt und beginnt neu. Eine Abweisung
liest den geltenden Stand und sperrt danach den Schlüssel der nächsten `version` ausschließlich (`get` mit Sperre auf
einen Schlüssel ohne Datensatz, `SPEC-446` Nr. 3 d)). Ist er inzwischen belegt, ist das ein Konflikt, und die
Transaktion beginnt neu. Beide Wege nehmen diese Sperre vor dem Kettenkopf des Audits, der die letzte Sperre bleibt
(`SPEC-386` Nr. 6). Beim Mandanten bleibt es bei der Sperre des Mandantensatzes.

**Warten in I13:** Die Übernahme läuft weiter, sobald die Aktivierung beendet ist oder an einem Monitor wartet, den der
Faden der Übernahme hält (`ThreadInfo.lockOwnerId`). Ein anderes kurzes Blockieren löst die Freigabe nicht aus.

**Zustandsraum:** Initialisierung (davor, `READY`) × Kennung (gültig, fehlt, ungültig) × Liste (leer, gültig, ungültig)
× Stand (keiner, gleich, umsortiert, anders) × Transaktion (gelingt, Konflikt, scheitert) × `changedBy` (fehlt, nennt
einen Principal, nennt keinen). Rangfolge: Initialisierung vor Kennung vor Liste.

**Matrix.** Wo nichts anderes steht, ist der Geltungsraum die Installation. „Vertrag“ läuft am Double und am Kern.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| I1 | nicht initialisiert, dazu Kennung fehlt | `NOT_INITIALIZED` | Unit | Kennung vor der Initialisierung geprüft |
| I2 | Kennung fehlt; leer; 65 Zeichen; mit `/`; je mit gültiger und mit ungültiger Liste; Gegenprobe 64 Zeichen; Übergabe für einen Mandanten ohne Kennung | je `INSTALLATION_CONFIGURATION_INVALID`, kein Ereignis, keine Sperre; Gegenprobe und Mandant wie bisher | Unit; fehlt und ungültig auch Vertrag | Liste vor der Kennung geprüft; Form nicht geprüft; Prüfung auch beim Mandanten |
| I3 | erste Übergabe leer; erste Übergabe gültig; dieselbe umsortiert; geändert; danach leer | `version` 0 ohne Änderung; 1; 1 ohne Änderung; 2; 3 | Unit; leer und erste auch Vertrag | leere Erstübergabe gespeichert; Reihenfolge zählt; leere Liste gilt als „keine Übergabe“ |
| I4 | Schlüssel hinzugefügt, entfernt, geändert, allein der Principal geändert | je genau ein `ALLOWLIST_CHANGE` mit `EXECUTED`, `id` gleich der Kennung, `version` und den Kennungen der Schlüssel, in der Kette der Installation und in keiner eines Mandanten | Unit; E2E eine Änderung | Ereignis in der Kette eines Mandanten; `id` fest oder leer; `tenantId` gesetzt |
| I5 | ungültige Liste ohne und mit geltendem Stand: doppelte `keyId`, ein Schlüssel mit zwei Principals, `keyId` mit U+FFFF | `ALLOWLIST_INVALID`; genau ein `REJECTED` mit der `version` des geltenden Stands, zuerst 0; Stand bleibt; keine Sperre; die Meldung der Ausnahme ist allein der Name des Codes | Unit; Abweisung auch Vertrag | Liste übernommen; Ereignis fehlt; `version` der Übergabe; Sperre gesetzt; Zeichenprüfung allein beim Mandanten; `keyId` oder Principal in der Meldung |
| I6 | `changedBy` und Fälle (a) bis (d) und (f) wie Zelle Nr. 11 von [slice-782](../done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md) | wie dort; `WARN` trägt `scope` gleich `installation` und kein `tenant_id` | Unit | `tenant_id` im Eintrag; `scope` fehlt; Wert im Log |
| I7 | Speichern scheitert; Erfassen der Übernahme scheitert; Commit scheitert; danach eine ungültige Liste, dann Übergabe ohne Änderung | je `PERSISTENCE_UNAVAILABLE` allein mit dem Namen des Codes als Meldung, Stand und Kette unverändert, Installation gesperrt; die ungültige Liste hebt die Sperre nicht auf, die nächste gelungene Übergabe hebt die Sperre auf | Unit; E2E Erfassen scheitert | Sperre fehlt; bleibt nach Erfolg; Stand ohne Ereignis gespeichert; ungültige Liste hebt die Sperre auf; Liste in der Meldung |
| I8 | Erfassen einer Abweisung scheitert | `PERSISTENCE_UNAVAILABLE`, keine Sperre | Unit | Sperre gesetzt |
| I9 | Sperre der Installation; Sperre eines Mandanten; Mandant `SUSPENDED` | der jeweils andere Geltungsraum bleibt frei und übernimmt weiter | Unit; getrennte Stände auch Vertrag | gemeinsame Sperre; Zustand eines Mandanten geprüft |
| I10 | zwei Instanzen übergeben gleichzeitig: dieselbe Liste; verschiedene Listen | ein Stand und ein Ereignis; zwei Stände 1 und 2, je ein Ereignis mit den Änderungen gegen den Vorgänger | E2E (PostgreSQL) | Compare-and-Set entfällt; Konflikt nicht wiederholt; Änderungen gegen den alten Stand berechnet |
| I11 | Konflikt bis zur Höchstzahl der Versuche | `PERSISTENCE_UNAVAILABLE`, gesperrt | Unit | Wiederholung ohne Grenze |
| I12 | geltender Stand nach Übernahme durch eine andere Instanz; früherer Stand mit entferntem Schlüssel; nicht vorhandene `version` | neuer Stand in der nächsten Transaktion; früherer Stand unverändert; nichts | Unit; E2E andere Instanz | Stand zwischengespeichert; früherer Stand überschrieben |
| I13 | Mandant, nebenläufig: Eine Übernahme hält vor dem Schreiben des neuen Stands an; dann beginnt eine Aktivierung desselben Mandanten; danach läuft die Übernahme weiter und (a) scheitert, (b) gelingt und entfernt den Schlüssel einer Unterschrift, (c) gelingt und nimmt einen Schlüssel wieder auf, der bei der Entgegennahme des Pakets im Stand war und seither fehlt | (a) `RULE_PACKAGE_NOT_APPROVED`; (b) `RULE_PACKAGE_INTEGRITY_FAILED`; (c) aktiviert | Unit | Sperre `ordered` entfernt; je Aufruf neu angelegt |
| I14 | eine Instanz hält ihre Übernahme nach dem Audit-Ereignis und vor dem Commit an; eine zweite übergibt eine ungültige Liste und wartet; danach Commit der ersten | erst `EXECUTED` mit der neuen `version`, dann `REJECTED` mit derselben `version`; der Stand bleibt | E2E (PostgreSQL) | Abweisung liest die `version` ohne Sperre |

Der Test zu I13 lässt die Übernahme erst weiterlaufen, wenn der Faden der Aktivierung an der Sperre wartet oder beendet
ist. Er liest das am Zustand des Fadens ab, ohne Wartezeit (`SOLID-ZEIT-01`).

Die E2E-Fälle der Installation teilen sich je Datenbank einen Stand und eine Kette. Sie laufen in einer eigenen
Testklasse auf einer eigenen Datenbank (`installDerivedSchema`), die jeder Fall leer beginnt.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-336` Nr. 1: `scope` ist `INSTALLATION`; vollständige Liste; `AllowlistState` | I3 |
| Nr. 1: Fehlercodes; Kennung vor der Liste | I1, I2, I5, I7; die Meldung jeder Ausnahme der Übergabe hält `handoverCode`, auch beim Mandanten |
| Nr. 1: Prüfung der Liste samt Form der Schlüssel | I5; die Prüfung ist dieselbe wie beim Mandanten, ihre Randformen belegen die bestehenden Fälle und `ALW-SC-06` am Kern |
| Nr. 1: `REJECTED` mit `reasonCode`, `objectRef` ohne `allowlistChange` | I5, I14 |
| Nr. 1: Abweisung nicht erfassbar | I8 |
| Nr. 1, `SPEC-128`: `actor`, `WARN` mit `scope` | I6 |
| Nr. 1: Mandant gesperrt oder gelöscht | Ausnahme: gilt allein für Mandanten, Bestand; I9 belegt, dass er die Installation nicht berührt |
| Nr. 2: Vergleich, Zählung, leere Übergabe | I3 |
| Nr. 3: eine Transaktion, Compare-and-Set, Ereignis | I4, I7, I10 |
| Nr. 4: geltender Stand je Aufruf, Schlüsselhistorie | I12; Prüfung einer Unterschrift der Installation: Ausnahme, [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) |
| Nr. 5: Fehlschlag und Sperre | I7, I9, I11; Reihenfolge von Übernahme und Aktivierung beim Mandanten I13; `RULE_PACKAGE_NOT_APPROVED` beim Aktivieren in der Installation: Ausnahme, [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) |
| `SPEC-446` Nr. 3 a) und Nr. 5: Tabelle ohne Mandant, Schlüssel `version` | I3 am Tabellenbestand, I10 an PostgreSQL; Sollbestand in `ReferenzschemaTest` |
| `SPEC-352` Nr. 1 und Nr. 6: Tabelle und Kette der Installation | I4 |
| `SPEC-354`: Form der Kennung | I2 |
| `SEC-36`: geänderte Liste der Installation | I4 (E2E); verteilter Lauf: Ausnahme, [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) |
| [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Boundary und Negative (Freigabeschlüssel), für die Installation | I3 mit I6; I7 bis zur Sperre, die Aktivierung in [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) |
| [ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) Fitness Function, `SEC-36` | I4 bis I7 |
| DoD Übernahme / Stand und Sperre / Nachweis am Kern | I1 bis I8, I10, I11, I14 / I7, I9, I12, I13 / Vertragszellen, I4, I7, I10 |

**Rote Proben.** Je Mutation in einer Wegwerfkopie; ohne Mutation sind die Fälle grün. Unit- und Vertragsstufe liefen
auf `63bdb66e6`, I13 auf `f2b95a72a`, E2E auf `f2b95a72a`. Die Probe der E2E-Zelle I12 lief auf `f2b95a72a` mit der
Prüfung, dass die erste Instanz ihren gespeicherten Stand liest, bevor die zweite ihn ändert; ohne diese Prüfung blieb
der Fall unter der Mutation grün. Die Proben zur Meldung (I5, I7) und zur ungültigen Liste nach einem Fehlschlag (I7)
liefen auf `b76129aff`; dieselben Proben zur Meldung beim Mandanten färben Fälle in `TenantAllowlistTest` rot.

| Zelle | Mutation | Rot |
|---|---|---|
| I4 | `id` fest | Unit „jede Aenderung steht einmal in der Kette der Installation“; E2E „eine Aenderung steht in der Kette der Installation und gilt in jeder Instanz“ |
| I4 | `tenantId` gesetzt; Ereignis in der Kette eines Mandanten | Unit je „jede Aenderung steht einmal in der Kette der Installation“, dazu Vertragszellen am Kern |
| I5 | `keyId` in der Meldung; Principal in der Meldung | Unit je „eine ungueltige Liste laesst Stand und Aktivierung der Installation unberuehrt“ |
| I7 | Sperre fehlt; Sperre bleibt nach Erfolg | Unit je „eine gescheiterte Uebernahme sperrt die Installation bis zur naechsten gelungenen“ |
| I7 | Stand ohne Ereignis gespeichert | Unit derselbe Fall; E2E „scheitert das Erfassen, bleiben Stand und Kette der Installation“ |
| I7 | ungültige Liste hebt die Sperre auf | Unit allein „eine gescheiterte Uebernahme sperrt die Installation bis zur naechsten gelungenen“ |
| I7 | Liste in der Meldung nach einem Fehlschlag | Unit derselbe Fall |
| I10 | Compare-and-Set entfällt | E2E beide Fälle „zwei Instanzen uebernehmen gleichzeitig …“ (dieselbe Liste, verschiedene Listen) |
| I10 | Konflikt nicht wiederholt | E2E dieselben beiden Fälle und „eine Abweisung waehrend einer Uebernahme nennt deren Version“ |
| I10 | Änderungen gegen den alten Stand berechnet | E2E allein „zwei Instanzen uebernehmen gleichzeitig verschiedene Listen nacheinander“ |
| I12 | Stand zwischengespeichert | Unit „der geltende und jeder fruehere Stand der Installation sind lesbar“; E2E „eine Aenderung steht in der Kette der Installation und gilt in jeder Instanz“ |
| I12 | früherer Stand überschrieben | Unit „der geltende und jeder fruehere Stand der Installation sind lesbar“ |
| I13 | Sperre `ordered` entfernt; je Aufruf neu angelegt | Unit je alle drei Fälle in `TenantAllowlistOrderTest` |
| I14 | Abweisung liest die `version` ohne Sperre | Unit „eine inzwischen gespeicherte Version laesst Uebernahme und Abweisung neu beginnen“; E2E „eine Abweisung waehrend einer Uebernahme nennt deren Version“ |

Die E2E-Proben zu I4, I7 und I14 liefen in einem gemeinsamen Lauf, je Mutation mit eigenem rotem Fall der Installation.
Das entfallene Compare-and-Set (I10) lief zusammen mit dem zwischengespeicherten Stand (I12); dieser allein färbt die
beiden Fälle zu I10 nicht rot.
Die Mutationen der übrigen Zellen sind auf Unit- und Vertragsstufe ebenfalls rot.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-782](../done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md) liegt in `done/`;
er ändert `TenantAllowlist.kt`, das Double und die Szenarien und führt `actor` und `WARN` ein. Der Teil ist am
2026-12-25 aus slice-446 herausgelöst. Das [Planreview](../../../reviews/2026-12-24-slice-743-plan-review.md) ist
eingearbeitet. Der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-782.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) und der Teil von
[slice-538](../open/slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md) zur Freigabe der Konfiguration
beginnen; beide liegen in anderen Wellen.

**Berührungen — sie halten den Start nicht an; wer als Zweiter auf `main` geht, zieht nach:**

- [slice-715](../open/slice-715-hoechstzahl-der-transaktionsversuche-je-installation-einstellen.md) ändert den
  Konstruktor von `TenantAllowlist`, nach dieser Welle.
- Jeder Slice, der eine Tabelle hinzufügt, schreibt dieselben Schema-Fixtures neu; sie werden neu erzeugt, nicht von
  Hand gemischt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vertragslauf am Kern deckt eine Abweichung beim Mandanten
  auf, deren Behebung mehr als `TenantAllowlist.kt` ändert; Lauf und Behebung werden dann ein eigener Slice.
- `in-progress` → `open` (blockiert): Eine Festlegung für die Installation fehlt in `SPEC-336` oder `SPEC-352`; der
  Architect entscheidet.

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

- **Stand ohne Nutzer:** Bis [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) liest kein
  produktiver Weg den Stand der Installation; Lesen und Sperre sind allein in `blf-catalog` belegt. — **Ausgang:**
  weiter offen, übernommen von
  [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md): K11 prüft
  Unterschriften der Installation gegen diesen Stand, K12 die Sperre nach einer gescheiterten Übernahme.
- Der Vertragslauf am Kern kann beim Mandanten Abweichungen zeigen, die bisher kein Fall sah. — **Ausgang:**
  entfallen; `ALW-SC-01` bis `ALW-SC-10` sind am Kern grün, und keine Abweichung ist festgehalten.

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

**Closure am 2026-12-25.** Die Installation übernimmt ihre Freigabeschlüssel wie ein Mandant: eigener Stand mit
eigener `version`, je Änderung ein Ereignis in ihrer Audit-Kette und nach einem Fehlschlag eine Sperre bis zur nächsten
gelungenen Übernahme. Verwendet wird der Stand erst mit slice-712.

- **E2E und Matrix:** Beide E2E-Targets liefen auf `7f31d99a9`: `make e2e-embedded` mit 315 Fällen, davon 5 zur
  Freigabeliste der Installation und 7 zu der eines Mandanten, `make keycloak-e2e-embedded` mit 14 + 1 Fällen. Danach
  ändern sich allein Dateien unter `docs/`, auch durch den Merge von `main`; sie lösen nach `SPEC-542` Anm. 10 Nr. 6
  keinen Lauf aus. Die Matrix ist auf diesem Stand erzeugt.
- **Was hat funktioniert:** Der Vertragskatalog der Freigabeliste läuft jetzt am Double und am Kern. Die Prüfung der
  Liste, `actor` und `WARN` aus slice-782 gelten für die Installation ohne zweite Fassung.
- **Was ging anders als geplant:** Der Lauf mit zwei Instanzen blieb unter der Mutation „Stand zwischengespeichert“
  zuerst grün, weil die erste Instanz vor der Änderung keinen gespeicherten Stand las. Der Fall prüft das jetzt.
- **Review und Verifikation:** [Review](../../../reviews/2026-12-25-slice-743-review.md) ohne Befund,
  [Verifikation](../../../reviews/2026-12-25-slice-743-verifikation.md): frei. V-1 steht mit K11, K12 und der
  Startbedingung im Plan von slice-712. V-2 (eine ungültige Liste hebt die Sperre nicht auf) und V-3 (Text der
  Ausnahme) halten die Fälle seit `b76129aff`.
- **Nebenfund, nicht Teil des Slice:** Die Audit-Kette der Installation weist ein Ereignis mit der `installationId`
  einer anderen Installation zwar ab, aber kein Fall hält das, und `SPEC-441` Nr. 7 sagt es nicht ausdrücklich. Das
  Double nimmt ein solches Ereignis an. Die Prüfoperation in PostgreSQL liest nur Zeilen der eigenen Kennung und meldet
  eine eingefügte fremde nicht. Ein Entwurf liegt vor, die Entscheidung des Nutzers steht aus; einen Slice gibt es
  noch nicht.
- **Lerneintrag, benannte Lücke:** Die Satztabelle gab die Prüfung der Sperre an slice-712 ab, dessen Plan nannte sie
  nicht. Review und Gates blieben ohne Befund; erst die Verifikation las den Plan des Empfängers.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Gibt eine Satztabelle einen Satz an einen anderen Slice ab,
  nennt sie dessen Zelle, und der Plan des Empfängers führt sie im selben Commit.
- **Verkörpert:** nichts; dazu genügt das Register.
- **Beobachtungs-Register:** Belege zu [Benannt statt gebaut, ohne
  Träger](../observations/BEO-ALL/benannt-statt-gebaut-ohne-traeger/evidence/slice-743.md) (V-1) und zu
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-743.md) (V-2, V-3).
  `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` aus §8 trat nicht neu ein.
- **Folge-Slice:** [slice-712](../open/slice-712-berechtigungsmodell-der-installation-bauen.md) liest Stand und Sperre
  bei der Aktivierung.
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slice und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** eines weiter offen bei slice-712, eines entfallen.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make process-proof-check` | `50d7e583b` | 0 |
| `make test` | `50d7e583b` | 0 |
| `make contract-test` | `50d7e583b` | 0 |
| `make spec-abdeckung` | `50d7e583b` | 0 |
| `make stempel-check`, keine Integrationseinheit genannt | `50d7e583b` | 0 |
| `make gates` | `7f31d99a9` | 0 |
| `make e2e-embedded` | `7f31d99a9` | 0 |
| `make keycloak-e2e-embedded` | `7f31d99a9` | 0 |
| `make gates` auf `main` | folgt nach dem Merge | folgt nach dem Merge |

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-catalog`, das Testkit,
die Fixtures der Persistenz, die Referenzanwendung und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-24, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (die Bedingung der
Welle ohne Slice, die dieser Slice auflöst) und `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (die Umsetzung
weist einen Geltungsraum ab, den der Port zusagt).

Alle berührten Sub-Areas GF.
