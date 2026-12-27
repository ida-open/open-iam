# Slice slice-809: Audit-Daten ohne Mandantensatz melden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:**
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-222` Nr. 4 a), e), g) und i), Nr. 5 (a) · `SPEC-441` Nr. 7, Nr. 10, `PERS-CT-16` und
`PERS-CT-18` · `SPEC-482` Nr. 1, Nr. 5 und `AVR-SC-04` · `SPEC-352` Nr. 4 · `SPEC-300` Nr. 6 b) · `SPEC-057` (`SEC-13`
(l)) — gelesen, nicht geändert.

**Verantwortlich:** Codex (main)

**Autor:** Claude (Planner). **Datum:** 2026-12-26.

---

## 1. Ziel und Abgrenzung

**Ziel:** Liegen im Bestand Ereignisse, Prüfpunkte oder ein Kettenkopf unter der Kennung eines Mandanten, den die
Installation nicht führt, meldet die Prüfung der Installation das dem Betreiber.

**Anlass:** Die Prüfung läuft je geführtem Mandanten. Eine Kette ohne Mandantensatz sieht niemand, auch wenn jemand
den Satz entfernt hat ([Review](../../../reviews/2026-12-26-audit-ohne-mandantensatz-spec-review.md)). Der Text der
Spezifikation ist seit dem 2026-12-26 ergänzt; er gehört nicht zum Diff dieses Slice.

**Ist, gelesen auf `38babb70e`:**

- `StoredAuditVerifier` liest für die Installation allein deren Kette. Er fängt allein `TransactionFailed` und
  `AuditCursorNotFound`.
- `AuditChainStore` hat zehn Operationen; keine nennt die Kennungen im Bestand.
- `PostgresTenantRegistry.list` wirft bei einer Kennung ohne zulässige Form `IllegalArgumentException`. Auch andere
  beschädigte Felder des Satzes werfen, teils mit dem gespeicherten Text in der Meldung.
- Prüfkommando und Restore lesen die Mandantensätze schon vor der Prüfung. Sie scheitern an einem solchen Satz bereits
  heute: das Prüfkommando mit Exit 2 ohne Ergebnis je Kette, der Restore mit der Initialisierung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Prüfung der Kette unter einer solchen Kennung — `verifyChain` bleibt dort `TENANT_UNKNOWN` (`SPEC-222` Nr. 4
  i) (1)).
- Keine fremde Kennung der Installation und keine Zeile mit `sequence` 0 oder kleiner —
  [slice-808](../open/slice-808-fremde-und-verdeckte-zeilen-in-der-audit-pruefung-melden.md).
- Kein Entfernen der Daten und kein Nachtragen des Satzes — die Prüfung meldet, der Betreiber untersucht.
- Kein DDL und kein neuer Index — die Abfrage nutzt die Primärschlüssel (§3, Aufwand).
- Kein geändertes Verhalten von Prüfkommando und Restore, wenn die Mandantensätze schon vorher nicht lesbar sind — es
  scheitert sichtbar.
- Keine Umsetzung von `AuditRetention` —
  [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md);
  `runInstallation`
  ruft diese Prüfung und erhält den Befund ohne eigene Arbeit.

## 2. Definition of Done

### Liefer-Punkte

- [x] **Lesen der Kennungen am Port:** C1 bis C5; `AuditChainStore` hat `chainTenantIds` in beiden Umsetzungen.
- [x] **Befund der Prüfung:** M1 bis M9, auch bei nicht lesbaren Mandantensätzen.
- [x] **Meldung an den Betreiber:** O1 und O2; `docs/user/betrieb-audit.md` und
      `docs/referenzanwendung/audit-pruefung.md` nennen Befund, Ursache und Grenze.

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Der Adapter ist Eingang der Einheit
      der Persistenz; C1 bis C5 laufen dort.
- [x] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (Haupt- und Testquellen unter
      `referenzanwendung/`): Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je
      Target Exit und Commit ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

**Erster Schritt:** Alle Tests suchen, die Ereignisse ohne Mandantensatz anlegen und danach die Installation prüfen.
Sie legen den Satz künftig an. Kein Fall wird gelockert, um grün zu bleiben.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `Audit.kt` (`blf-api`) | update | `chainTenantIds(tx): List<String>`, ohne Voreinstellung im Interface; die elfte Operation |
| `AuditVerification.kt` (`blf-api`) | update | `TENANT_RECORD_MISSING` in `FindingCode`; `tenantId` als letztes Feld von `Finding`, sonst leer; KDoc |
| `tools/repo/ports/signaturstand.txt` | update | `make port-signaturen-schreiben` |
| `StoredAuditVerifier.kt` (`blf-security`) | update | Abgleich nach den Befunden der Kette, im selben Lesebild; Fehlerfang beim Lesen der Mandantensätze |
| `PostgresAuditChainStore.kt`, `PostgresAuditChainStoreTest.kt` | update | Abfrage; die Probe folgt der internen Schnittstelle |
| `AuditChainStoreContract.kt`, `AuditVerifierContract.kt` (`blf-testing`) | update | `PERS-CT-16`, `PERS-CT-18`, `AVR-SC-04`; `FixtureAuditVerifier` legt ein Ereignis ohne Mandantensatz an |
| `MemoryRegistryAndAudit.kt`, `MemoryAuditVerifier.kt`, `MemoryDrivingAudit.kt` | update | die Doubles liefern Kennungen und Befund |
| `Defect.kt`, `AuditDrivingDefect.kt` und ihre Fälle `ContractViolationTest.kt`, `AuditDrivingViolationTest.kt`, `AuditDrivingMemoryContracts.kt` | update | je Vertragsfall ein Defekt, der ihn rot macht; Sollmenge um `AVR-SC-04` |
| `StoredAuditVerifierTest.kt`, `AuditVerificationTest.kt`, `AuditPruefBestand.kt` | update | M1 bis M8 |
| `PersistenzVertragsfaelleTest.kt`, `AuditPruefLesebildIntegrationTest.kt`, soweit nötig `PersistenzTestumgebung.kt` | update | C1 bis C5; C4 braucht eine Datenbank mit ICU-Sortierung |
| `AuditChainVerification.kt` (Referenzanwendung) | update | `tenantId` am Befund ausgeben |
| `AuditVerificationCompositionTest.kt`, `TabellenDatenbank.kt` | update | die Installation liest einmal mehr, dazu die Mandantensätze; die erwarteten Zahlen folgen |
| `AuditVerifierDurchstichTest.kt`, `AuditVerifierPostgresFixture.kt` | update | M1 und M9 gegen PostgreSQL, O1, O2 |
| `harness/README.md`, `harness/sensors/test.md` | update | Zuordnung der Fälle zur Teststufe |
| `docs/user/betrieb-audit.md` | update | Zeile der Befundtabelle; Schritt 1 nennt, dass die Prüfung der Installation nicht ausgelassen werden darf; „Nennt der Befund keine Kennung, steht im Speicher ein Text ohne zulässige Form. Suchen Sie ihn mit Leserecht direkt in den Audit-Tabellen.“; der Logeintrag beim Restore nennt die Kennung nicht, sie steht im Ergebnis der Prüfung |
| `docs/referenzanwendung/audit-pruefung.md` | update | „Die Datenbankrolle der Prüfung liest alle Zeilen des Mandantenbestands und der Audit-Tabellen. Verbirgt ein Zeilenfilter Mandantensätze, meldet die Prüfung `TENANT_RECORD_MISSING`, obwohl nichts verändert ist.“ |
| `harness/sensors/contract-test.md`, `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md` | update | die Läufe belegen Kennungen ohne Mandantensatz |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | schreibt der Lauf |

**Lösung:**

- `chainTenantIds` vereinigt die Kennungen aus `blf_audit`, `blf_audit_checkpoint` und den Kettenköpfen mit
  `audit_id`, jede einmal, geordnet nach der UTF-8-Bytefolge (`convert_to`). Über die beiden großen Tabellen springt
  die Abfrage rekursiv von Kennung zu Kennung am Primärschlüssel.
- Sie liefert Text, nicht `TenantId`: Ein eingefügter Text kann jede Form haben.
- Der Verifier liest Kennungen und Mandantensätze in der Transaktion, in der er die Kette der Installation liest. Ein
  Satz in jedem Zustand genügt.
- Jeder Fehler beim Lesen der Mandantensätze ergibt `NOT_EXECUTED` mit leeren `findings`. Weder Ausnahme noch `cause`
  geht nach außen, denn die Meldung kann den gespeicherten Text enthalten. `TransactionFailed` und `NOT_INITIALIZED`
  wirken wie bisher. Gefangen wird allein um das Lesen der Sätze; ein Programmfehler in der Kettenprüfung bleibt
  sichtbar.
- Mit elf Operationen ist der Port nach `SPEC-181` voll. Eine zwölfte verlangt Teile nach `SPEC-441` Nr. 10.

**Aufwand:** Beim Entwurf gemessen an PostgreSQL 19.0 mit 2 Mio. Ereignissen, 1002 Kennungen und 365.000 Prüfpunkten:
35 ms je Prüfung der Installation. Bei diesem Abfrageplan steigt der Aufwand mit der Zahl der Kennungen.
`SELECT DISTINCT` allein über die Ereignisse brauchte 107 ms.

**Matrix.** „Ohne Satz“ heißt: kein Mandantensatz unter dieser Kennung. Wo nichts anderes steht, prüft der Fall die
Installation.

| Zelle | Fall | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| C1 | `PERS-CT-16`: A mit Archiv, nach dem Entfernen allein der Kopf, B mit Ereignis, C mit leerem Kopf, `contract-d` und `contract-E` allein mit Prüfpunkt | A, B, `contract-E` und `contract-d` je einmal in Bytefolge, C nie | Vertrag mit Double und PostgreSQL, leerer Kopf in PostgreSQL | Kopf ohne `auditId` zählt, Prüfpunkte ausgelassen, belegte Köpfe ausgelassen |
| C2 | `PERS-CT-18`: `chainTenantIds` in `TENANT(A)` | `ScopeViolation`, die Meldung nennt keine Kennung | wie C1 | Geltungsraum nicht geprüft |
| C3 | Ereignis unmittelbar im Speicher, ohne Kettenkopf | seine Kennung ist genannt | Integration | Suche allein in Köpfen und Prüfpunkten |
| C4 | `contract-d` und `contract-E` in einer Datenbank mit ICU-Sortierung (`en`) | `contract-E` zuerst | Integration | Sortierung der Datenbank statt der Bytefolge |
| C5 | zwei Texte ohne zulässige Form im Speicher | beide unverändert genannt | Integration | Umwandlung in `TenantId` am Adapter |
| M1 | `AVR-SC-04`: Ereignis ohne Satz, daneben aktiver, gesperrter und gelöschter Mandant | genau ein `TENANT_RECORD_MISSING` (`MANIPULATION`) mit `tenantId`, ohne `auditId` und `sequence`; `verifyChain` für die Kennung `TENANT_UNKNOWN`; die drei anderen Ketten `OK` | Vertrag: Double in `make contract-test`, Verifier in `make test`; PostgreSQL im E2E | Abgleich entfällt |
| M2 | Satz eines Mandanten mit Kette entfernt | ein Befund mit seiner `tenantId` | Unit | gesucht wird allein nach Ketten ohne Kopf |
| M3 | ohne Satz je ein Prüfpunkt allein und ein Kopf mit `auditId` nach Archivieren und Entfernen | je ein Befund | Unit, leerer Kopf über C1 in PostgreSQL | Prüfpunkte oder belegte Köpfe übergangen |
| M4 | je ein Mandant in jedem Zustand mit Ereignis, dazu ein gelöschter Mandant mit leerem Kopf nach `lockHead` | `OK` | Unit | allein aktive Mandanten berücksichtigt, gelöschte übergangen |
| M5 | Kettenbefund und die Kennungen aus M6, danach eine gültige Kennung ohne Satz | erst `CHECKPOINT_NEWEST_MISSING`, dann drei `TENANT_RECORD_MISSING`, allein der letzte mit Kennung | Unit | Abgleich vor der Kette |
| M6 | zwei verschiedene Texte ohne zulässige Form | zwei Befunde ohne `tenantId`; kein Text im Ergebnis | Unit | Text ausgegeben; Abbruch mit Ausnahme; beide zu einem Befund zusammengefasst |
| M7 | Lesen der Mandantensätze scheitert, je eigener Lauf: `TransactionFailed`; Kennung ohne zulässige Form; beschädigter Zustand mit dem Text in der Meldung | `NOT_EXECUTED`, leere `findings`, keine Ausnahme | Unit, unmittelbarer Aufruf von `verifyInstallationChain` | Fehler verschluckt, Ergebnis `OK`; Ausnahme nicht gefangen |
| M8 | `verifyChain` eines geführten Mandanten neben einer Kennung ohne Satz | kein `TENANT_RECORD_MISSING` | Unit | Abgleich in jeder Prüfung |
| M9 | nach Beginn des Lesebilds entfällt ein alter Satz vor der Registerabfrage, zwischen Register und Kennungen kommen ein Mandant und sein erstes Ereignis hinzu | `OK` im ersten Lesebild, Befund bei neuer Prüfung | E2E gegen PostgreSQL | getrennte Lesebilder |
| O1 | `SEC-13` (l) über das Prüfkommando | drei Befunde, zwei mit `tenantId`, Exit 1; der dritte Text fehlt in der gemeinsamen Standard- und Fehlerausgabe; der gelöschte Mandant ohne Befund | E2E | `tenantId` am Befund nicht ausgegeben |
| O2 | Prüfkommando zunächst mit ungültiger Kennung im Mandantensatz, danach mit gültiger Kennung und beschädigtem Status `corrupt-state` | je Exit 2, der jeweilige Rohtext fehlt in der Ausgabe | E2E | Ausnahmemeldung ausgegeben |

C4 braucht die eigene Datenbank, weil das gepinnte Image in der Voreinstellung wie die Bytefolge sortiert; die
Mutation bliebe dort grün. M9 liegt im E2E, weil die Einheit der Persistenz den Verifier nicht kennt; dort belegt sie
allein den Port.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Lesen der Kennungen / Befund / Meldung | C1 bis C5 / M1 bis M9 / O1, O2; Text der Anleitungen: Review |
| `SPEC-441` Nr. 7, `chainTenantIds`: Ereignis, Prüfpunkt oder Kettenkopf mit `auditId`, jede Kennung einmal, gleich ob ein Satz besteht | C1, C3 |
| ebenda: aufsteigend nach der UTF-8-Bytefolge | C1, C4 |
| ebenda: gespeicherter Text auch ohne zulässige Form | C5 |
| ebenda: allein in `INSTALLATION` | C2 |
| ebenda: im selben Lesebild wie die Kette der Installation | M9 |
| `SPEC-222` Nr. 4 i): je Kennung ein `TENANT_RECORD_MISSING`; Nr. 4 e): Schwere, allein `tenantId`, jeder andere Befund ohne sie | M1, M2, M3; bestehende Befundfälle mit leerer `tenantId` |
| Nr. 4 i) (1): allein die Prüfung der Installation, nach ihrer Kette, in der Reihenfolge; `verifyChain` ist `TENANT_UNKNOWN` | M8, M5, M1 |
| Nr. 4 i) (1) und g): Mandantensätze nicht lesbar oder Kennung ohne zulässige Form ist `NOT_EXECUTED`, ohne den Text | M7, O2 |
| Nr. 4 i) (2): ohne zulässige Form fehlt `tenantId`, der Text steht nirgends | M6, O1 |
| Nr. 4 i) (3): ein Satz in jedem Zustand schließt den Befund aus | M4; Anlegen: M9; die übrigen Wege folgen, weil der Satz bestehen bleibt |
| Nr. 4 i) (4): Grenze | Ausnahme: beschreibt, was ausbleibt; Anleitung: Review |
| `SPEC-222` Nr. 4 a): das Ergebnis nennt je Befund die Stelle | M1, O1 |
| `SPEC-222` Nr. 5 (a): ein Restore ohne `INSTALLATION_ID` lässt die Prüfung der Installation aus | Ausnahme: unverändert, bestehende Fälle |
| `SPEC-352` Nr. 4, `SPEC-300` Nr. 6 b): die Prüfung der Installation nennt Kennungen, keine Daten eines Mandanten | M1, O1 |
| `SPEC-482` Nr. 1: `TENANT_UNKNOWN` auch, wenn Ereignisse unter der Kennung liegen; Nr. 5: Rechte des Aufrufs | M1; Nr. 5: Ausnahme, unverändert |
| `SEC-13` (l) und Anm. 4 (l) | O1; das Ereignis mit formwidriger Kennung liegt ohne Kopf im Speicher |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, a-check: allein anfügende Anwendungsfälle | `make architecture-check` in `make gates`; `chainTenantIds` liest |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, Security-Negativtest `SEC-13` | O1 für (l); die übrigen Buchstaben: [slice-766](../open/slice-766-angriffe-auf-audit-kette-und-berechtigungsabfragen-belegen.md) |
| [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), Fitness Function, E2E, Konfigurationsprüfung, Lastmessung | Ausnahme: ihr Gegenstand ändert sich nicht |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), Fitness Function, `PERS-CT` je Persistenzadapter | C1, C2, `make contract-test` und die Integration der Persistenz |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md), Fitness Function, übrige Zeilen | Ausnahme: keine neue Kante, kein geänderter Worker; die Importregeln hält `make architecture-check` |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `AuditVerifierDurchstichTest` „die produktive Prüfung erfüllt die drei Fahrszenarien gegen PostgreSQL“ | `AuditVerifierDurchstichTest` „die produktive Prüfung erfüllt die Fahrszenarien gegen PostgreSQL“ | Ziel hält alles |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Stand der Freigabe:** Der Nutzer hat nach Angabe des Koordinators am 2026-12-26 den Text der Spezifikation und
diesen Plan freigegeben. Der Nutzer hat den Bau am 2026-12-27 mit „ok jetzt 809 umsetzen“ freigegeben.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau freigegeben, und das Planreview ist bestanden und
eingearbeitet. [slice-807](../open/slice-807-fremde-installation-in-der-audit-kette-abweisen-und-belegen.md) und
[slice-808](../open/slice-808-fremde-und-verdeckte-zeilen-in-der-audit-pruefung-melden.md) stehen in `open/`.
Der direkte Auftrag zieht slice-809 vor.
Kein anderer Slice in
`in-progress/` ändert `Audit.kt`, `AuditVerification.kt`, `StoredAuditVerifier.kt` oder `PostgresAuditChainStore.kt`
(Ort: §3 der Pläne dort).

**Berührungen:**

- [slice-589](../open/slice-589-uebergaben-zu-fehlerhaften-vermerken-anwenden.md) ändert ebenfalls `Audit.kt`; nicht
  nebeneinander.
- [slice-514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) startet später.
  Braucht es am `AuditChainStore` eine weitere Operation, teilt es den Port.
- [slice-766](../open/slice-766-angriffe-auf-audit-kette-und-berechtigungsabfragen-belegen.md) führt `SEC-13` ohne (l);
  (l)
  belegt O1.
- [slice-303](../open/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md),
  [slice-648](../open/slice-648-entzug-im-zweifel.md) und
  [slice-789](../open/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md) ändern
  `docs/user/betrieb-audit.md`
  an anderer Stelle; [slice-707](../open/slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) ergänzt in
  `AuditVerifierDurchstichTest.kt` allein Tags. Gleichzeitig möglich.
- [slice-606](../open/slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) teilt die
  Kompositionen der Referenzanwendung. Wer später kommt, zieht nach.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Port, beide Umsetzungen und ihre Vertragsfälle (C1 bis C5) gehen zuerst; Befund
  und Ausgabe folgen.
- `in-progress` → `open` (blockiert): Der erste Schritt findet einen Weg des Produktcodes, der ohne Mandantensatz in
  eine Mandantenkette schreibt. Dann meldete die Prüfung einen regulären Zustand, und der Architect entscheidet.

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

- Der Fehlerfang um die Mandantensätze verdeckt einen Programmfehler dort als `NOT_EXECUTED`; der Betreiber sieht Exit
  2 ohne Ursache. — **Ausgang:** weiter offen. M7 und O2 belegen die Wirkung auf Ergebnis und Ausgabe.
  Bei reproduzierbarem Exit 2 trotz lesbarer Sätze prüft [wave-004-kern](../wave-004-kern.md) den Fehlerfang.
- Der Abfrageplan springt mit anderer Verteilung nicht über den Index, und die Prüfung liest alle Ereignisse. —
  **Ausgang:** weiter offen. §3 misst eine Verteilung. Bei einer Prüfung mit vollständigem Scan der Ereignistabelle
  prüft [wave-004-kern](../wave-004-kern.md) den Abfrageplan anhand der betroffenen Verteilung.
- Ein eigener Adapter außerhalb des Repos baut ohne `chainTenantIds` nicht mehr. Es gibt noch kein Release; der erste
  Versionshinweis muss die Operation nicht als Bruch nennen. — **Ausgang:** entfallen.
  Der erste Release enthält die Operation von Beginn an.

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

**2026-12-27** · [Review](../../../reviews/2026-12-27-slice-809.md), F-1 in `6c904236d` behoben,
[Nachreview](../../../reviews/2026-12-27-slice-809-nachreview.md),
[Verifikation](../../../reviews/2026-12-27-slice-809-verifikation.md) und
[Validierung](../../../reviews/2026-12-27-slice-809-validierung.md).

**Läufe auf `main`** · `make gates` und `make integration-test` mit Exit 0. Die Verifikation auf `82a61d70e`
belegt `make stempel-check` mit Exit 0 und gültige Stempel für Integration und Generatoren.
`make spec-abdeckung` meldet 4 312 Fälle mit Kennung, 599 Festlegungen ohne Nachweis und null Befunde.

| Stand | Target | Exit |
|---|---|---|
| `f01f8f5e6` | `make e2e-embedded` vor der Ergänzung von O2 | 0 |
| `82a61d70e` | `make e2e-embedded` mit PostgreSQL | 0 |
| `82a61d70e` | `make keycloak-e2e-embedded` mit beiden Keycloak-Läufen | 0 |
| `82a61d70e` | `make e2e-report` für die gesonderte Szenariomatrix | 2 |

Die Verifikation nennt die offenen Zuordnungen der Matrix. O1 belegt `SEC-13` (l) für
[slice-766](../open/slice-766-angriffe-auf-audit-kette-und-berechtigungsabfragen-belegen.md). Die Fallliste liest
die Kennung als Freitext. Die Zuordnung der Provisionierung trägt slice-710, die vollständige Matrix wave-007,
die Release-Abnahme wave-008.

**Rote Gegenproben zu §3** · Die Verifikation ordnet die Fehler den Fällen zu.

- C1 erkennt ausgelassene Prüfpunkte und belegte Köpfe. In PostgreSQL zählt der mutierte Adapter auch den leeren
  Kopf. C2 erkennt den Zugriff im Mandantenbereich. C3 verliert ohne Ereignisse die Kennungen, C4 vertauscht mit
  Datenbanksortierung die Reihenfolge und C5 scheitert an der Umwandlung der gespeicherten Texte.
- M1 und M2 verlieren ohne Abgleich den Befund. M3 verliert Kopf oder Prüfpunkt. M4 wird bei der Beschränkung auf
  aktive Mandanten und beim Auslassen gelöschter Mandanten rot. M5 erkennt die vertauschte Reihenfolge, M6 die
  Zusammenfassung oder den Abbruch bei ungültiger Form. M7 erkennt ein erfolgreiches Ergebnis und die entkommende
  Ausnahme. M8 trifft den Abgleich bei der Mandantenprüfung. M9 ergibt mit getrennter Sicht `NOT_EXECUTED`.
- O1 vermisst die gültige Kennung, O2 findet den weitergereichten Text in der Ausgabe.

**Lerneintrag** · Für eine Probe auf die Weitergabe von Rohtext muss die ausgelöste Ausnahme den Text tragen.
Die ungültige Kennung löst eine feste Meldung aus. Erst mit dem beschädigten Status in `82a61d70e` macht die
Ausgabe der Ausnahmemeldung O2 rot.
[Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-809.md) zu
`BEO-ALL/tragende-stelle-ohne-fall`.

**M9** · Der Name versprach den Schreibzugriff zwischen den Abfragen. F-1 fand ihn vor beiden Abfragen.
[Beleg](../observations/BEO-ALL/test-belegt-nicht-was-sein-name-sagt/evidence/slice-809.md) zu
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt`.

**Risiken** · `BEO-ALL/lesefehler-verdeckt-programmfehler` und `BEO-ALL/abfrageplan-bei-anderer-verteilung-offen`.

**Paarungen** · Die bestehende Mutationsregel greift. Die Träger der Risiken stehen in §6. Das Register hält die
[Grenze der Lesefehler](../observations/BEO-ALL/lesefehler-verdeckt-programmfehler/evidence/slice-809.md) und die
[Verteilung der Kennungen](../observations/BEO-ALL/abfrageplan-bei-anderer-verteilung-offen/evidence/slice-809.md).
Die Wellen-Closure prüft die drei Paarungen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Port, `blf-security`, den
PostgreSQL-Adapter, Testkit, Referenzanwendung und Anleitungen.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-26, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/double-und-adapter-weichen-an-randform-ab` (Reihenfolge
und leerer Kettenkopf; C1 und C4) und `BEO-ALL/indirekter-erzeuger-verletzt-neue-vorbedingung` (Aufbauten ohne
Mandantensatz; erster Schritt in §3).

Alle berührten Sub-Areas GF.
