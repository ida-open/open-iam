# Slice slice-340: Audit und Tresor der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-441` Nr. 2, Nr. 4 f) und Nr. 7 · `SPEC-300` Nr. 5 und 6 ·
`SPEC-222` Nr. 1 und 2 · `SPEC-352` Nr. 1 · `SPEC-236` Nr. 1, 2 und 8 · `SPEC-500` (Tresor-Vertragsfälle) ·
`SPEC-539` (Untergrenze) · `SPEC-537` (bei der ersten JDBC-Klassenausnahme).

**Verantwortlich:** Codex · Zweig: `slice-340`.

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Fälle in `blf-persistence-postgresql` belegen die Adapterentscheidungen für Kettenkopf, Audit-Zeilen und
Prüfpunkte, für die Herkunft geschriebener Objektversionen und für die Operationen des Tresors. Die vorhandenen
PostgreSQL-Fälle in §3 belegen Transaktionen, Datenbank-Prädikate, Sperren, Constraints und Datenbankrollen.

**Ist und Ziel:** Die Vorabmessung steht in §1 von
[slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md#1-ziel-und-abgrenzung).
Nach der Closure von slice-339 trägt §3 die neue Messung für Modul und Klassen mit Commit und Untergrenze.
Die Reihe bis [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md)
trägt das Ziel von 80 % aus `make test`. Der Diagnosebericht aus `make durchstich-abdeckung` zählt nicht zum Ziel.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Berechtigung, Kürzung und öffentliche Cursorfehler des `AuditQueryPort` liegen nach `SPEC-481` in `blf-security`.
  `SPEC-482` und `SPEC-222` tragen dort auch Signatur, Verifikation, Fristen und Restore. Die Persistenz liefert den
  unveränderten Inhalt und den Speicherfehlervertrag aus `SPEC-441` Nr. 7.
- [slice-341](../done/slice-341-postgresql-archiv-abdecken.md) trägt die externe Ablage mit Verbindung und TLS
  nach
  `SPEC-411`. `AuditChainStore.archive` gehört hierher. Es führt das Präfix im Auditspeicher derselben Installation.
- Den Inhalt der Versionsherkunft bestimmt der Kern nach `SPEC-441` Nr. 4 f) (3). Objektmutation und ihre
  Registrierungswege tragen
  [slice-348](../done/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) und
  [slice-338](../done/slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md). Der gemeinsame
  Herkunftsspeicher und sein Codec tragen hier Lesen und Ergänzen des fertigen Belegs. Schema-Upgrades für die
  Versionsherkunft gehören zur Referenzanwendung in
  [slice-353](../in-progress/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md).
- Verfahren, Schlüsselbestand und Rückführung gehören zum Fachvertrag der Pseudonymisierung
  ([ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md)). Den Tresor erreicht nur das fertige Artefakt aus
  Token, Suchschlüsseln und gesiegelten Bytes. Einrichtung der Rolle und DDL bleiben bei den vorhandenen
  Integrationsträgern. Ausgang, Policy-Daten und Mandanten trägt
  [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
- Der Hauptcode dieses Slice trägt die Testnähte aus §3. Fälle gegen Fakes belegen die Entscheidungen oberhalb des
  JDBC-Zugriffs ([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7). Eine Vertragsabweichung
  erhält einen Träger. Die konkrete SQL-Form und das bloße Ausführen von Zeilen sind kein Orakel.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] Audit: Die Adapterfälle belegen den zum Geltungsraum gewählten Kopf, seinen Übergang beim Anhängen, die
      Seiten- und Präfixausgänge sowie die Unterscheidung vollständiger und beschädigter Speicherzeilen.
- [x] Herkunft: Die Adapterfälle unterscheiden im Bereich fehlende Version, Version ohne Beleg und Version mit Beleg.
      Sie belegen die Bindung der einmaligen Ergänzung an die eigene Transaktion und die vollständige Feldzuordnung.
- [x] Tresor: Die Adapterfälle prüfen Bereich, Zahlengrenzen, Zuordnung unveränderter Werte und die getrennten
      Ausgänge bei Fund, Fehlen, Eindeutigkeitsverletzung und begrenzter Löschung.

### Abnahme und Closure

- [x] Jede Zelle der Zustands- und Satztabelle in §3 hat einen konkreten Fall, einen beobachteten Integrationsträger
      oder eine begründete Grenze. Vorgängerzustände und beide Seiten einer zugesagten Grenze sind getrennt geprüft.
- [x] Eine JDBC-Klassenausnahme ist gemäß §3 mit JaCoCo und realem Integrationsträger belegt. Bei der ersten
      Ausnahme bringt der Lauf die Gate-Bindung und ihre Gegenproben mit. Ohne Ausschluss bleibt eine ausstehende
      Folgepflicht nach Welle §5 beim ersten tatsächlichen Ausschluss.
- [x] Untergrenze: Die Zeilen von `blf-persistence-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7: größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit
      Zeile in der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere
      Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jedes normative Orakel nennt im KDoc die
      geprüfte `LH-*`- oder `SPEC-*`-Stelle. §3 begründet die technischen Proben für unlesbare Herkunft und
      Byteform anhand der Fehlerzuordnung der Codecs und die bestehende technische Prüfung des Audit-Entwurfs.
- [x] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [x] `git diff --stat` vom Start- bis zum Closure-Commit belegt den Schnitt in §7. Der Diff umfasst Plan und
      Review sowie den Testquellsatz des Moduls, `spec/specification.md` (`SPEC-539`, Historie),
      `tools/repo/coverage/untergrenzen.txt`, `docs/developer/spec-abdeckung.md` und `stempel/`. Hinzu kommen allein
      die Testnähte und Sensorbindungen nach §3 sowie bei der ersten JDBC-Klassenausnahme deren Gate-Bindung.
- [x] Tags: Jeder neue oder geänderte normative Fall trägt seine Kennungen als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Integrationsbestand tragen
      [slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) und
      [slice-427](../done/slice-427-integrationsfaelle-der-persistenz-zu-objekten-datensaetzen-und-sperren-taggen.md).
- [x] `make gates` ist grün. `make stempel-check` meldet auf dem Verifikationsstand gültige Integrations- und
      Generator-Stempel. Gibt es eine ungültige Einheit, fährt der Implementer `make contract-test` und
      `make integration-test` und committet die erzeugten Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [x] Enthält der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand, der nach `main` geht. §7 verankert Exit und Commit je Target
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Die Kotlin-Dateien liegen im Paket `io.github.pt9912.openiam.blf.persistence.postgresql` des Moduls
`blf/adapters/driven/blf-persistence-postgresql`. Neue Fälle neben den bestehenden Fällen in `src/test/`.

| Datei / Komponente in diesem Modul | Änderungs-Art | Begründung |
|---|---|---|
| `PostgresAuditChain.kt`, `PostgresAuditLog.kt` | update | Kettenauswahl und Anhängen über eine gemeinsame Kettennaht |
| `PostgresAuditChainStore.kt`, `PostgresAuditRows.kt` | update | Seiten, Prüfpunkte, Präfixe und Zeilenabbildung |
| `PostgresObjectVersionProvenance.kt`, `ObjectVersionProvenanceJson.kt` | update bei Bedarf | Herkunft und Codec |
| `PostgresPseudonymVault.kt` | update | Funktionszugriff und Ergebnisabbildung an der Tresornaht |
| JDBC-Umsetzungen im selben `src/main/`-Paket | neu bei Bedarf | Rohwerte, Bindung und Ressourcen je Naht |
| `PostgresAuditLogTest.kt` und neue Unit-Fälle im `src/test/`-Paket | update, neu | Unit-Orakel aus §2 |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/integration-test.md` | update | Unit-Fälle und bestehende native Träger in den Sensorbindungen |
| `spec/specification.md`, `tools/repo/coverage/untergrenzen.txt` | update | Sperrklinke aus `make coverage-check` |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach letztem Merge und Belege der Testläufe |
| Abdeckungsgate mit Sensor, erste JDBC-Ausnahme | bedingt | Auswertung, Gegenproben und Bindung nach §3 |

**Startmessung auf `bc61acfd1`.** `make test` und `make coverage-check` im Liefergate des Vorgängers
messen 63,3 % Zeilen (1985/3133) und 63,6 % Zweige (1258/1976) bei 60 % Untergrenze der Persistenz. Die
Klassenauswertung nutzt die gültigen Unit-Messdateien und zählt Binnenklassen und Dateifassaden mit.
Der Startwert erfasst alle Persistenzklassen.

| Klassenfamilie | Zeilen gedeckt / gesamt | Zeilen ungedeckt | Zweige gedeckt / gesamt |
|---|---:|---:|---:|
| `PostgresAuditChain` | 41 / 61 | 20 | 20 / 58 |
| `PostgresAuditLog` | 64 / 84 | 20 | 14 / 24 |
| `PostgresAuditChainStore` | 0 / 104 | 104 | 0 / 36 |
| `PostgresAuditRows` | 0 / 70 | 70 | 0 / 18 |
| `PostgresObjectVersionProvenance` | 5 / 35 | 30 | 0 / 10 |
| `ObjectVersionProvenanceJson` | 0 / 49 | 49 | 0 / 14 |
| `PostgresPseudonymVault` | 0 / 102 | 102 | 0 / 32 |

Die bestehende PostgreSQL-Einheit des Vorgängers belegt Audit-Schreiben, Lesewege, Versionen und Tresoroperationen
mit `AuditSchreibpfadIntegrationTest`, `AuditPruefLesebildIntegrationTest`, `AuditLesepfadIntegrationTest`,
`AuditSupplementIntegrationTest`, `AuditCheckpointSignaturenIntegrationTest`,
`ObjectVersionProvenanceIntegrationTest` und `PostgresPseudonymVaultIntegrationTest`. Der Träger für die
Vertragsfälle ist `PersistenzVertragsfaelleTest`. §3 ordnet jeder geprüften Wirkung den passenden Fall zu.

Der bestehende `PostgresAuditLogTest` beobachtet JDBC-Aufrufe und SQL-Bindungen. Dessen Zusagen an Kopf, Ereignis und
Reihenfolge erhalten ein Orakel an der Naht. Die echten Bindungen belegen die PostgreSQL-Fälle weiter.

**Schmale Nähte.** Die öffentlichen Ports und die Transaktion des Aufrufers bleiben der Einstieg. JDBC-Umsetzungen
binden die vorhandene Verbindung dieser Transaktion. Fakes liefern ausschließlich definierte Rohwerte und Ergebnisse
oder beobachten Aufträge an der Naht.

- Audit: Ein gemeinsamer Zugriff in `PostgresAuditChain.kt` nimmt den gewählten Kettengeltungsraum für Kopfanlage,
  Kopfsperre und schreibfreies Kopflesen an. Er liefert die Zähler-, Kennungs-, Hash- und gegebenenfalls Bindungswerte.
  `PostgresAuditLog.kt` übergibt den Kopf an `seal`, hält das Ergebnis unverändert, bestimmt den nächsten Stand und
  reicht Ereignis und Fortschreibung weiter. Die Naht für `PostgresAuditChainStore.kt` liefert Seiten samt
  Cursorstatus, Prüfpunkt- und Befundrohdaten sowie den aufgelösten Präfix aus dem jeweiligen Lesebild.
  `PostgresAuditRows.kt` unterscheidet beim Abbilden der Rohwerte Dekodierfehler vom Datenzugriffsfehler.
  Die Codecs und die Auswahl der betroffenen Kette bleiben oberhalb von JDBC, die SQL-Prädikate im Zugriff.
- Herkunft: `PostgresObjectVersionProvenance.kt` übergibt den gewählten Historienpfad, Mandant, Objekt und
  Bereich bzw. Einzelversion an die Naht. Sie liefert vorhandene Versionen mit optionalem Rohbeleg und die Zahl der
  tatsächlich ergänzten Zeilen. Der Schlüssel aus Mandant, Typ, Objekt und Version wird gegen den transaktionalen
  Schreibnachweis geprüft. `ObjectVersionProvenanceJson.kt` verarbeitet Eingabewerte direkt.
- Tresor: Der Zugriff in `PostgresPseudonymVault.kt` erhält Kontext und den typisierten Auftrag an die bestehende
  Tresorfunktion. Oberhalb bleiben Validierung, Abbildung von Fund, Fehlen, Duplikat und Fehler sowie die
  Zuordnung der gespeicherten Werte. Bindung, vorhandene Funktionssignaturen und die Datenbankrolle liegen an JDBC.
  `Connection`, `PreparedStatement` oder `ResultSet` sind keine Fake-Grenze.

**Erster Schreibschnitt.** `PostgresAuditLog.kt` führt den typisierten Append-Zugriff zum bestehenden Kettenkopf
in `PostgresAuditChain.kt`. Der Zugriff liefert Folge und Kopf und nimmt Ereignisauftrag sowie Kopffortschreibung
in derselben Transaktion an. `PostgresAuditLogTest.kt` im Unit-Quellsatz verwendet einen Mitschnitt dieser
Aufträge. Er hält die bisher beobachteten kanonischen Ergänzungen, den Zeitwert für die Spalte, Folge, Kennung,
Hash und die gewöhnliche Abweisung eines unpassenden Entwurfs. Die beiden ausgewiesenen Ketten erhalten
ihren jeweiligen Bindungsauftrag. Bei abgewiesener Bindung bleibt der Mitschnitt leer. `PERS-CT-18`
trägt die wirkliche Scope-Abweisung. `PERS-CT-01/07` sowie `AuditSchreibpfadIntegrationTest` tragen
Kopfanlage, echte Kopfsperre, SQL-Bindung und Rückrollen. Die betroffenen Unit-Fälle und Bindungen stehen in
`harness/README.md` und `harness/sensors/test.md`; den nativen Träger nennt `harness/sensors/integration-test.md`.

Die erhaltenen vier Methoden in `PostgresAuditLogTest.kt` heißen:

- „der gebundene Wert fuer governance liest sich unveraendert zurueck, geschachtelt, mit Zeilenumbruch und Gleichheit“
- „die Folgenummer des Eintrags und des Kopfs ist die des Kopfs plus eins, seal sieht den Kopf“
- „der Kopf nimmt Audit-Id und Hash des Eintrags auf“
- „ein Entwurf eines anderen Mandanten führt zu keinem Ereignis-Insert“

`KetteMitDriftIntegrationTest` prüft die tatsächlichen optionalen Spaltenwerte einschließlich SQL-NULL.
`AuditSchreibpfadIntegrationTest` prüft Inhalt, Zeit und Rollback an PostgreSQL. Die Unit-Probe
zur Folge beobachtet den vom Zugriff gelieferten Kopf für `seal` und zusätzlich die technische Folgenummer
der beiden Aufträge. Der Spec-Tag bezieht sich auf den an `seal` übergebenen Kopf.

Die neun Audit-Schreibfälle bestanden auf beiden JDKs am 2026-12-16 um 07:12 MEZ auf `11e268df9`.
Die Umzugsbilanz hält drei Fallwechsel ohne Befund. `make coverage-check` misst 60,3 % (1914/3170).
Die beiden Quellfamilien gehen beim Wechsel vom JDBC-Proxy zur Unit-Naht von 41/61 auf 0/61
(`PostgresAuditChain`) und von 64/84 auf 39/121 (`PostgresAuditLog`). Die SQL-Bindungen und Kopfsperren
tragen die genannten PostgreSQL-Fälle. Der Zwischenstand prüft gegen die damals gültigen 60 %.


### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PostgresAuditLogTest` „drift steht als kanonisches JSON in der Spalte drift, ohne drift ohne Wert“ | `PostgresAuditLogTest` „Drift und Governance gehen als kanonische Werte an den Ereignisauftrag“ | `AuditSchreibpfadIntegrationTest` „beide Audit-Ketten binden ihre Wurzel, schreiben Rohwerte und rollen Ereignis samt Kopf zurück“ |
| `PostgresAuditLogTest` „occurred_at traegt den Zeitpunkt in der Form des Hashes, auf Millisekunden abgeschnitten“ | `PostgresAuditLogTest` „Ereignisauftrag hält den kanonischen Millisekundenanteil“ | `AuditSchreibpfadIntegrationTest` „beide Audit-Ketten binden ihre Wurzel, schreiben Rohwerte und rollen Ereignis samt Kopf zurück“ |
| `PostgresAuditLogTest` „die Kette entsteht in der Reihenfolge Kopf anlegen, Kopf sperren, einfuegen, Kopf fortschreiben“ | `PostgresAuditLogTest` „Anhängen fordert den Kopf vor seal und das Ereignis vor der Kopffortschreibung an“ | `AuditSchreibpfadIntegrationTest` „beide Audit-Ketten binden ihre Wurzel, schreiben Rohwerte und rollen Ereignis samt Kopf zurück“ · `AuditSchreibpfadIntegrationTest` „der konkurrierende Installationsappend wartet am SELECT des vorhandenen Kopfs“ |

**Leseschnitt.** Die Fallgruppe in `PostgresAuditChainStoreTest.kt` beobachtet einen schreibfreien Kopfauftrag,
Cursor, Seitengröße und Präfixauflösung sowie die Schlüssel der Prüfpunktaufträge. `PostgresAuditRows.kt`
liest typisierte Rohspalten aus der gebundenen Zeile. Die Prüfsicht behält Kennung oder Sequenz bei einer
unlesbaren Struktur; ein Datenzugriffsfehler bleibt ein Speicherfehler. `AuditPruefLesebildIntegrationTest`,
`AuditLesepfadIntegrationTest`, `AuditSupplementIntegrationTest` und `PERS-CT-16` tragen die Datenbankwirkung.
Die bestehende Abfrage liefert weiterhin Cursor und Seite gemeinsam sowie Installationsbindung und Prüfpunkt
im selben Lesebild. Die Sensorbindung folgt im selben Commit mit den neuen Fällen.

Die neun Lese- und neun Schreibfälle bestanden auf beiden JDKs am 2026-12-16 um 07:16 MEZ auf
`9b2324dfc`. Die Persistenz erreicht 63,0 % Zeilen (2015/3196) bei 60 % Untergrenze.
Matrix (2251 Fallkennungen, 0 Formbefunde) und Umzugsbilanz waren grün. Die Dokumentationsprüfung
meldete zuerst eine Sensorzelle über der Zeilengrenze. Sie endete auf `4bb599cb1` mit Exit 0;
dieser Stand ergänzt die Sensorbeschreibungen. Der Herkunftsschnitt ergänzt die Probe für den Feldlesefehler
nach gelesener Ereigniskennung beziehungsweise Prüfpunktsequenz.

**Herkunftsschnitt.** `PostgresObjectVersionProvenanceTest.kt` beobachtet Historienpfad, Schlüssel und
beide Bereichsgrenzen, die gelesene Version ohne bzw. mit Beleg und die Schreibwirkung genau einer Zeile.
Eine fehlende Schreibbindung liefert keinen Auftrag; der Nachweis bleibt erhalten, wenn der Schreibauftrag
null Zeilen meldet. `ObjectVersionProvenanceJsonTest.kt` hält Urheber, Ereigniszeit, Entscheidungs- und
Wegbezüge sowie abwesende optionale Werte. Die unlesbare Speicherform bleibt eine technische Bestandsprobe.
`ObjectVersionProvenanceIntegrationTest` trägt die tatsächliche Historienauswahl und Transaktionsbindung.
Die Unit- und Integrationsbindungen werden mit den Fällen fortgeschrieben.

Die sieben Herkunfts- und Codec-Fälle sowie die Audit-Nachprüfung bestanden auf JDK 21 und JDK 25 am
2026-12-16 um 07:21 MEZ auf `6b39e7355`. Der Audit-Fall beobachtet den Zugriff auf ein Feld nach der
gelesenen Ereigniskennung beziehungsweise Prüfpunktsequenz und erhält den Speicherfehler. Die Persistenz
misst 64,8 % Zeilen (2082/3212) und 1280/1986 Zweige. Die Matrix meldet keine Formbefunde, die
Umzugsbilanz hält drei Fallwechsel ohne Befund.

**Tresorschnitt.** `PostgresPseudonymVaultTest.kt` beobachtet am gebundenen Zugriff die Kontext- und
Schlüsselweitergabe, unveränderte Bytewerte als Speicherform und die getrennten Ausgänge bei Fund, Fehlen,
Duplikat und zulässiger Freigabe. Die Proben halten positive Eingangsgrenzen und beschränkte Rückgaben bei
der Tilgung. Die Unit-Probe zur gewöhnlichen Zugriffsunterbrechung hält den wertfreien Fehlerausgang.
`PostgresPseudonymVaultIntegrationTest` und `VLT-CT-01` bis `VLT-CT-06` belegen Funktionswirkung,
referenzielle Grenzen, Transaktion und Rollenrechte. Der Unit-Fake modelliert keinen Datenbankzustand.

### Zustands- und Satztabelle

A und B sind unterschiedliche Testmandanten. Der Plan reicht ausschließlich synthetische Kennungen und Bytewerte an
diese Prüfungen. Die Orakel folgen fachlicher Gleichheit. Speicherformen sind eigene Fälle nur bei einem benannten
Vertrag. Formvalidierung geht dem fachlichen Vergleich voraus (AGENTS.md §3.9).

**Audit** nach `SPEC-441` Nr. 2 und 7, `SPEC-222` Nr. 1 und 2 und `SPEC-352` Nr. 1.

| Stelle | Eingänge | Orakel am Adapterrand |
|---|---|---|
| Nr. 2 g), Nr. 7 c) | `TENANT(A)` zu A, B oder Installation | A erlaubt, die anderen `ScopeViolation` |
| Nr. 2 g), Nr. 7 c) | `INSTALLATION` zu A, B oder Installation | Auftrag nimmt den ausdrücklich gewählten Raum |
| Nr. 7 c) | Prüfpunkt für A, B oder ohne Mandant | Nur passende Form gilt. Sonst kein Speicherzugriff |
| Nr. 7, Bindung der Installation | Leerer Kopf, passender Kopf oder abweichende Bindung | Leer, lesbar oder Abweisung |
| Nr. 7, `append` | Erstes und folgendes Ereignis, je beide Ketten | `seal` erhält Kopf, Ereignis bleibt vollständig |
| Nr. 7, Kopf | Leer, vorhanden und vollständig entfernt | Lesen ohne Anlage, nach Entfernen derselbe Kopf |
| Nr. 7 a) | Kein, bekannter, letzter, entfernter, fremder oder unbekannter Cursor | Grenze und Menge bleiben getrennt |
| Nr. 7 b) | Prüfpunkte 10, 2, 3, getrennte Ketten, entfernter Bestand | Zahlenordnung 2, 3, 10 und passender Bestand |
| Nr. 7 d), e) | Anfang, Mitte, Ende, wiederholte Überführung oder Entfernung | Präfixoperation und stabiler Kopf |
| Nr. 7, Lesebild | Vollständige Zeile, Strukturschaden, Zugriffsfehler | Vollständig, nur Kennung oder Speicherfehler |

Beim letzten Cursor ergibt sich eine leere Seite. Ein unbekannter, entfernter oder fremder Cursor liefert denselben
`AuditCursorNotFound` ohne Ursache oder fremden Kontext. Die gewöhnlichen Leser melden unlesbare Zeilen als
Speicherfehler. Prüfleser führen nur `auditId` bzw. `sequence`, falls der Datenzugriff gelungen, die Struktur aber
beschädigt ist. Vollständigkeit schließt die fachlichen Zeitpunkte, Ergänzungen, Hashes, Signatur und optionalen Gap
ein. Die Signatur selbst bleibt ein unveränderter Eingabewert. Bei einem Präfix, das die Kette nicht führt,
ist die Abweisung ohne Wirkung ausschlaggebend. Typ und Wortlaut sind nur dort Teil des Orakels, wo die Spezifikation
sie festlegt.

**Versionsherkunft** nach `SPEC-441` Nr. 4 f).

| Absatz | Eingänge | Orakel am Adapterrand |
|---|---|---|
| (1) | Unter, auf und über beiden Grenzen, Lücke und Altversion | Grenzen inklusiv, Reihenfolge, fehlender Beleg |
| (1), Nr. 2 g) | Gleiche Kennung in A und B, falscher Raum | Vollständiger Schlüssel, Scopefehler vor Zugriff |
| (2) | Eigene neue, fremde, fehlende oder schon belegte Version | Genau eine Ergänzung der eigenen Version |
| (3) | Urheber, Ereignis und Prozessbeleg mit/ohne optionale Felder | Alle gelieferten Fachfelder bleiben |
| (4) | Altversion ohne Beleg, Löschung und pseudonymisierter Zustand | Keine Rekonstruktion aus aktuellen Werten |
| (5) | Komposition mit Outbox-Bereinigung und Historienlöschung | Kompositionsbeleg in §3, separat vom Codec |

Bei (3) umfasst der Rundweg Ereigniszeit, Entscheidungs- und Wegbezüge, Positionslisten und optionale
Entscheidungskennungen. Eine unlesbare Herkunft ergibt einen Datenhaltungsfehler. JSON-Layout und SQLSTATE gehören zur
internen Speicherabbildung.

**Tresor** nach `SPEC-236` Nr. 1, 2 und 8 sowie `SPEC-500`.

| Absatz | Eingänge | Orakel am Adapterrand |
|---|---|---|
| Nr. 8 a), b) | Fund, Fehlen, zwei Kontexte | Werte bleiben gebunden, Fehlen ergibt `null` |
| Nr. 8 b) | Passender/fremder Kontext, beide Räume | Falscher Raum/Kontext ergibt `ScopeViolation` vor Zugriff |
| Nr. 8 c) | `refCount` −1, 0, 1, neuer/belegter Schlüssel | Grenze vor Zugriff, Duplikatfehler |
| Nr. 8 d), e) | Zähler 1 oder höher, Eintrag unbekannt | Erhöhen scheitert bei Fehlen, Freigabe bleibt wirkungslos |
| Nr. 8 f) | Erfolg, fehlender Eintrag, Eindeutigkeitsverletzung | Austausch der Siegelung und aller Suchschlüssel |
| Nr. 8 g) | Limit −1, 0, 1, Teilmenge, letzter Treffer, keine Zeile | Vorprüfung und Zahl gelöschter Einträge |

`insert` mit `refCount` kleiner als 1 und `eraseTenant` mit nicht positivem `limit` werfen vor dem Speicherzugriff
`IllegalArgumentException`. Die `ScopeViolation` nennt weder Mandantenkennung noch Daten oder Schlüsselkennung.
Beim Duplikat folgen `StoreViolation`, `UNIQUENESS_VIOLATED`, Typ- und Attributkennung aus dem Kontext. Weitere
Ausfälle folgen dem jeweils zugesagten Ausgang aus Nr. 8. Meldungen enthalten weder Klartext noch Schlüsselmaterial.
Die unveränderten Teile eines ausgetauschten Eintrags bleiben Kontext, Token und Zähler. Die Bereiche „bei 0 entfernt“
und „unbekannt ohne Wirkung“ beobachtet der Datenbankträger. Lebenszyklus und Auswahl der Schlüssel (Nr. 8 h), i))
gehören zum Provider und zur Komposition. Die Isolation umfasst auch identische fachliche Schlüssel in A und B.

**Vorhandene Träger und Grenzen.**

- `PersistenzVertragsfaelleTest` bindet `AuditLogContract` und `AuditChainStoreContract` an PostgreSQL.
  `PERS-CT-01` und `PERS-CT-07` tragen Rollback, Kopfsperre und konkurrierenden Append. `PERS-CT-16` hält die
  Seitengrenzen, Zahlenordnung, Präfixe und den Kopf nach Entfernung. `PERS-CT-18` hält die Bereichsgrenze.
- `AuditSchreibpfadIntegrationTest` trägt Commit/Rollback und wartenden Installationsappend.
  `AuditPruefLesebildIntegrationTest` hält dasselbe Lesebild über Seiten, Kopf und Prüfpunkte, auch beim
  parallelen Ändern. Es trennt außerdem den beschädigten Prüfpunkt vom Zugriffsfehler.
  `AuditLesepfadIntegrationTest` und `AuditSupplementIntegrationTest` belegen vollständige Felder und die
  gespeicherte Altform. `AuditCheckpointSignaturenIntegrationTest` trägt Datenerhalt mit externer Prüfinstanz.
  Abweichende Form-orientierte Orakel bleiben bei
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  Nr. 9 und 10. Das bereits ungetaggte Übergangsdetail des ersten Installationsprüfpunkts aus 426 begründet
  keinen neuen Fachvertrag.
- `ObjectVersionProvenanceIntegrationTest` nutzt das Referenzschema und prüft Bereich, Altversion, Doppelbelegung,
  Rollback, Mandant und Löschung. `ObjectVersionProvenancePostgresTest` in der Referenzanwendung trägt den
  Kompositionsfall nach Outbox-Bereinigung und die gebundenen Registry- und Legacy-Upgrades. Das sind vorhandene
  Belege der Komposition. Die Persistenzmessung zählt sämtliche Klassen.
- `PersistenzVertragsfaelleTest` führt `VLT-CT-01` bis `VLT-CT-06` und die Tresor-Isolation mit eingeschränktem
  Anwendungslogin. `PostgresPseudonymVaultIntegrationTest` prüft getrennte Datenbankrollen, die Vorprüfungen und
  unveränderten Bestand nach Kollision. Funktionssemantik, Endpunkt des Zählers, Datenbank-Constraints und Rollenrechte
  werden dort beobachtet. Ein Fake dieser Funktion weist keine dieser Datenbankgarantien nach.

**Geprüfter Stand.** Die 33 Fälle in `PostgresAuditLogTest` (9), `PostgresAuditChainStoreTest` (9),
`PostgresObjectVersionProvenanceTest` (4), `ObjectVersionProvenanceJsonTest` (3) und
`PostgresPseudonymVaultTest` (8) bestanden auf JDK 21 und JDK 25. Die XML-Suiten tragen je JDK 33 Fälle,
0 Fehler, 0 Fehlschläge und 0 übersprungene Fälle. `make coverage-check` misst 65,9 % Zeilen (2130/3230)
und 65,4 % Zweige (1302/1990) auf dem vollständigen Persistenznenner. Die Untergrenze folgt mit 65 %.
`make contract-test` meldet 558 bestandene Vertragsfälle. Architektur, Units, Vertrag und Abdeckung endeten
auf `9fb4ed104` am 2026-12-16 um 07:47:36 MEZ mit Exit 0. Die Architekturprüfung meldet beim internen
Typnamen `AuditStoreAccess` null Befunde.

**Nativer Prüfstand.** `make integration-test` fuhr die PostgreSQL-Stichprobe auf `9fb4ed104` und endete
am 2026-12-16 um 07:49:42 MEZ mit Exit 0. PostgreSQL meldet 143 von 143 Fällen in 30 Suiten, ohne
Fehler, Fehlschläge oder übersprungene Fälle. Das Target meldet fünf gültige Einheiten. Die Unit-Korrekturen
aus `0414cef30` und die Umbenennung der internen Naht zählen zum Eingang derselben nativen Einheit. Der
erzeugte Stempel hält den Eingang `10e270be271493fce0d8de96d10b25594246c8abdc24fda7a8faa9b61d09f292`.
Die anschließend erzeugte Matrix enthält drei gültige Integrationseinheiten, 2264 Fallkennungen und null
Formbefunde. Die PostgreSQL-Spalte bindet die nativen Fälle an diesen Prüfstand. Der Kompositionsfall in
`ObjectVersionProvenancePostgresTest` bleibt ein vorhandener Beleg der Referenzanwendung. Der Slice-Diff
berührt keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

| Zusage oder Fehlerklasse | Gezielter Unit-Fall und beobachteter Ausgang | PostgreSQL-Träger und dessen Wirkung |
|---|---|---|
| Audit-Raum und erster Kopf | „Installationsauftrag übernimmt Bindung und Ereigniswert“, „Kopflesen liefert leeren oder vorhandenen Kopf ohne Sperrauftrag“: gebundener Raum und leerer oder gelieferter Kopf | `PERS-CT-18` und `AuditPruefLesebildIntegrationTest`: Geltungsraum und schreibfreies Lesebild |
| Audit-Bindung und fremder Entwurf | „Abgewiesene Bindung hinterlässt die Audit-Operationen leer“: `ScopeViolation` ohne Ereignisauftrag | `PERS-CT-18`: mandantengebundene und installationsweite Transaktionssicht |
| Unpassender Ereignisentwurf | „ein Entwurf eines anderen Mandanten führt zu keinem Ereignis-Insert“: `IllegalStateException` nach Kopfauftrag, ohne Ereignis oder Fortschreibung | Vorhandene technische Probe für die Prüfung des von `seal` gelieferten Entwurfs; `PERS-CT-18` prüft die fachliche Transaktionsbindung |
| Audit-Anhängen und Folge | „Anhängen fordert den Kopf vor seal und das Ereignis vor der Kopffortschreibung an“, „der Kopf nimmt Audit-Id und Hash des Eintrags auf“: richtiger Kopf, Ereignis vor Fortsetzung | `AuditSchreibpfadIntegrationTest`, `PERS-CT-01/07`: echte Wurzelbindung, Kopf-Sperre, Append und Rollback |
| Zusatzfelder und Zeit | „Drift und Governance gehen als kanonische Werte an den Ereignisauftrag“, „Ereignisauftrag hält den kanonischen Millisekundenanteil“: gespeicherte Fachfelder und kanonische Zeit | `KetteMitDriftIntegrationTest`, `AuditSupplementIntegrationTest`: SQL-NULL, Inhalte und ihre lesbare Speicherform |
| Cursor und Seitengrenze | „Seite reicht Cursor und Limit durch und erhält den vollständigen Eintrag“, „Unbekannter Cursor meldet AuditCursorNotFound“: letzter Cursor leer, unbekannter Cursor mit `AuditCursorNotFound` | `PERS-CT-16`: Anfang und Ende, unbekannter, entfernter und fremder Cursor |
| Installationsseite | „Installationsseite erhält Kennung und Nutzdaten aus der gebundenen Zeile“: Installationsbindung und Ergebniswerte vollständig | `AuditLesepfadIntegrationTest`: Altform und Installationsbindung |
| Beschädigte Struktur | „Beschädigte Ereignisstruktur liefert in der Prüfsicht allein ihre Kennung“: vollständiges Ereignis und `Damaged(id)`; im gewöhnlichen Lesen `SQLException` | `AuditSupplementIntegrationTest`: unlesbare Speicherzeile mit fehlerhafter Ergänzung |
| Prüfpunkt nach Sequenz | „Prüfpunkte behalten Folge und Signaturdaten und unterscheiden beschädigte Struktur“: gelieferte Prüfpunktfolge und `Damaged(sequence)` im Prüfbild, `SQLException` im gewöhnlichen Lesen | `AuditPruefLesebildIntegrationTest` und `AuditCheckpointSignaturenIntegrationTest`: Zahlen, Signaturzeit, Gap und beschädigter Gap |
| Feldlesefehler | „Fehler beim Datenzugriff liefert keinen beschädigten Eintrag“: dieselbe `SQLException` nach gelesener Ereigniskennung beziehungsweise Prüfpunktsequenz | `AuditPruefLesebildIntegrationTest`: nicht lesbare Kette ergibt `TransactionFailed` und Daten im gemeinsamen Lesebild |
| Prüfpunktbindung | „Prüfpunktänderung fordert den passenden Kopf vor dem Schreibauftrag an“: fremder Fall `ScopeViolation`, gültiger Auftrag nach Kopfsperre | `AuditLesepfadIntegrationTest`: Lesesicht des Prüfpunktes an der Installationsbindung; `PERS-CT-16`: Kettenauswahl und Kopf |
| Unpassendes Audit-Präfix | „Präfixauflösung lässt eine leere oder unbekannte Kette ohne Auftrag“ beobachtet einen Aufruferfehler ohne Code und ohne Archiv- oder Löschauftrag. `IllegalArgumentException` hält zusätzlich die technische Adapterform. Der gültige Fall reicht die aufgelöste Folge weiter. | `PERS-CT-16` und `AuditLesepfadIntegrationTest`: echtes Präfix, wiederholte Überführung, Kopf und Transaktion |
| Herkunft lesen | „Lesen reicht beide Grenzen und den Historienpfad durch und ordnet gelieferte Belege zu“: beide Grenzen, leere Rückgabe und Version mit beziehungsweise ohne Beleg | `ObjectVersionProvenanceIntegrationTest`: reale Grenzen, Lücke, Altversion, falscher Mandant und gleiche Kennung |
| Herkunft schreiben | „Eine ergänzte Version verbraucht genau ihren Schreibnachweis“: ein Auftrag, Wiederholung ergibt eine Aufruferausnahme | `ObjectVersionProvenanceIntegrationTest`: eigenes Schreiben, unveränderte Altversion, Doppelbelegung und Rollback |
| Fehlender Herkunftsschlüssel | „Ein ungebundener Versionsschlüssel lässt den Schreibauftrag aus“: Aufruferausnahme ohne Auftrag, Nachweis bleibt | `ObjectVersionProvenanceIntegrationTest`: fremde Transaktion und unveränderte fehlende beziehungsweise alte Version |
| Herkunft ohne Schreibwirkung | „Schreibwirkung null meldet Fehler und erhält den Transaktionsnachweis“: Ausnahme, ausstehender Nachweis bleibt | `ObjectVersionProvenanceIntegrationTest`: tatsächlich gebundener Beleg und Transaktionswirkung |
| Herkunfts-Fachfelder | „Codec erhält Urheber Ereignis und alle Felder des Prozessbelegs“, „Abwesende Ereignis- und Prozessbezüge bleiben abwesend“: Werte und Optionals im Rundweg | `ObjectVersionProvenancePostgresTest`: fachliche Herkunft über Outbox-Bereinigung und Historienlöschung |
| Unlesbare Herkunft | „Unlesbare Herkunft ergibt einen Speicherfehler“: `SQLException` für unvollständiges gespeichertes JSON | Technische Bestandsprobe der Codec-Fehlerzuordnung; der Fachvertrag legt keine JSON-Feldform fest |
| Tresor-Fund und Bereich | „Suchschlüssel und Token liefern den Eintrag im Aufrufkontext oder null“: Bytewerte; „Unpassender Kontext und abgewiesene Mandantenbindung lassen Aufträge aus“: `ScopeViolation` | `VLT-CT-01` und `PostgresPseudonymVaultIntegrationTest`: echte Funktionswirkung, getrennte Mandanten und Rollen |
| Tresor-Anfangsstand und Duplikat | „Anlage prüft den Anfangszähler und ordnet die Eindeutigkeitsverletzung zu“: `IllegalArgumentException` vor Zugriff und `UNIQUENESS_VIOLATED` mit Kontext | `VLT-CT-02/06` und `PostgresPseudonymVaultIntegrationTest`: Vorprüfung, Duplikat und Bestand nach der Kollision |
| Tresor-Referenz und Fehlen | „Erhöhung und Freigabe geben den Schlüssel weiter und behandeln Fehlen getrennt“: Ausnahme bei fehlender Erhöhung, Freigabe endet regulär | `VLT-CT-03/06`: Referenzgrenze, Löschen bei null und wirkungslose Freigabe bei Fehlen |
| Tresor-Fehler bei Zugriff | „Eine unterbrochene Referenzoperation ergibt den wertfreien Tresorfehler“: Ausnahme ohne synthetisches Speicherdetail, Referenzauftrag beobachtet | Framework-Ausgang `PSEUDONYMIZATION_UNAVAILABLE` in `EngineObjectWriterTest`; native Fälle tragen den Funktionsaufruf |
| Tresor-Wechsel und Kollision | „Neusiegelung übergibt die neuen Werte und unterscheidet Fehlen von Duplikat“: Ausnahme bei Fehlen, `UNIQUENESS_VIOLATED` bei Kollision, gültiger Auftrag mit neuen Bytes | `VLT-CT-04/06` und `PostgresPseudonymVaultIntegrationTest`: Siegelwechsel, Suchschlüssel und unveränderter Bestand nach Kollision |
| Tresor-Tilgungsgrenze | „Begrenzte Tilgung reicht nur zulässige Grenzen weiter und gibt die Anzahl zurück“: nicht positives Limit vor Zugriff abgewiesen, Ausgänge 2, 1 und 0 | `VLT-CT-05/06`: beschränkte Tilgung, Endmenge und zweiter Mandant |
| Unlesbare Tresor-Byteform | „Ungültige Byteform ergibt einen Lesefehler ohne Speicherwert“: `IllegalStateException` mit wertfreier Meldung | Technische Bestandsprobe der Codec-Fehlerzuordnung; der Fachvertrag legt keine Base64-Speicherform fest |

**Bedingte JDBC-Ausnahme.** Nach
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 gilt für jede konkret auszulagernde Klasse:
JaCoCo zählt auf dem übersetzten Stand 0 Zweige. Die Integrationseinheit des Persistenzadapters belegt nach
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6 die Zugriffe der jeweiligen Klasse.
Eine Klasse mit verbleibender Logik oder ohne vollständigen Träger bleibt im Nenner. Beim ersten Ausschluss baut
der Lauf zusätzlich den quellpfadbezogenen Eintrag, Auswertung und Bericht sowie die Gegenfälle zu Zweig,
unbekannter übersetzter Klasse und falschem Modul. `SPEC-537` und `SPEC-539` benennen die Regel. Besteht die Bindung
auf `main`, reicht der an ihr geprüfte, begründete Klasseneintrag.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`. Die Folgeentscheidung
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist `Accepted`. Auch
[slice-339](../done/slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md)
liegt in `done/` und der
Modul-WIP-Platz nach Welle §5 ist frei. Keiner aus `wave-004-kern`, der dieselbe Komponente ändert
(slice-279, slice-280, slice-317), liegt in `in-progress/`. Vor dem Code stehen Startmessung, Nähte und Abgleich
zur ersten JDBC-Ausnahme in §3.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Schnitt braucht einen Umbau außerhalb der Nähte
  aus §3 oder die Entscheidungen, Einzelproben und Träger passen in keinen gemeinsamen Review. Der Planner teilt
  dann die Lieferpunkte nach ihren eigenständigen Speicherverträgen.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Testnähte mit Ortswechsel von Speicherentscheidungen können einen Lieferpunkt sprengen. §4 bestimmt die Rückführung.
- Eine tragende PostgreSQL-Eigenschaft braucht einen realen Integrationsbeleg. §3 hält den konkreten Träger fest oder
  lässt den Zugriff im Nenner. Ein offener Vertragsbefund erhält bei der Closure einen Träger.
- Ein Test bindet die Spaltenform, den Wortlaut eines Fehlers oder die Ausgabereihenfolge ohne Zusage. Review prüft
  die Zustands- und Satztabelle gegen die technischen Stellen und gegen ihre tatsächlichen Orakel.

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

### Lieferung und Prüfbelege

Der technische Lieferdiff `ce27940fc..a868fa845` umfasst laut `git diff --stat` 25 Dateien.
Der Slice belegt Audit-Schreiben sowie Audit-Lesen mit Seiten, Prüfpunkten und Präfixen, die Historien- und
Codec-Orakel der Versionsherkunft und die Zuordnung der Tresoroperationen. Die öffentliche Transaktionsbindung
trägt die realen PostgreSQL-Fälle. Drei umbenannte Altfälle sind in §3 ihren Unit- und PostgreSQL-Trägern
zugeordnet. Die Umzugsbilanz liefert dazu null Befunde.

Bis zum Commit der Closure-Notiz umfasst der Diff 29 Dateien. Zwei Rollenberichte und zwei Registerbelege
ergänzen den technischen Diff. Der Lifecycle-Move und seine Verweise folgen in eigenen Commits.

Die abschließenden Prüfungen bestätigen je JDK 33 Fälle in fünf Suiten. Der Vertragsbericht umfasst
558 bestandene Fälle. Die Persistenz erreicht 2.130 von 3.230 Zeilen (65,9 %) im vollständigen
Klassennenner. Die Regel ergibt 65 % Untergrenze in Gate und Spezifikation. Die Archivabdeckung von
80,8 % erfüllt ihre Untergrenze von 80 %. Das Persistenzziel trägt die weitere Folge.

`make integration-test` endete auf `9fb4ed104` mit Exit 0. Die frische
PostgreSQL-Stichprobe führte 143 Fälle in 30 Suiten aus. Alle fünf Integrations- und Generator-Einheiten
meldeten PASS. Der erneute Lauf bindet den nativen Eingang nach der Korrektur des internen Audit-Typnamens.
Der neue Persistenzeingang beginnt mit `10e270be27`. Audit, Versionsherkunft und Tresor haben ihre nativen
Träger in §3. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergab null E2E-Auslöser.

Die abschließend erzeugte Matrix enthält 2.264 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und
0 Formbefunde. Alle drei nativen Integrationseinheiten erscheinen als `Einheit PASS`.

Der in §3 verlinkte Slice 448 trägt in §1 Nr. 1 den aus `seal` gelieferten Entwurf mit abweichendem Mandanten
und den technischen Abbruch nach der Kopfoperation.
`PERS-CT-18` trägt die zugesagte Transaktionsbindung. Die technische Probe in §3 hält den tatsächlichen Ausgang
beim abweichenden Entwurf.

Das Vollgate auf `a868fa845` endete nach 335 s mit Exit 0. Die Stempelprüfung und alle 22 Modulprüfungen
waren grün. Der Doku-Lauf prüfte 2.751 Dateien ohne Befund. Der Gate-Inhaltshash
`bc7bec7e279eb4573ca5aaac2c8ed13dd1c05e2a950e0b96840061594f2bfb1c` enthält eine von der Testkit-Stichprobe
neu erzeugte Messdatei. Bei unverändertem Eingang und PASS-Stempel wurde dieser einzelne Messdatei-Diff
gemäß Schritt 18 der Implementer-Anweisung zurückgenommen. Das Liefergate bindet den sauberen Closure-Commit.

Das [Code-Review](../../../reviews/2026-12-16-slice-340-abschluss-review.md) und die unabhängige
[Verifikation](../../../reviews/2026-12-16-slice-340-abschluss-verifikation.md) bestätigen die Fallzuordnungen.
Der öffentliche Speichervertrag liegt im geprüften Bestand. Der separate Validator ist für den internen
Testschnitt ohne neue Anwenderwirkung nicht anwendbar.

### Risikoausgänge

- **Entfallen.** Die Testnähte bleiben in den vorgesehenen Klassenfamilien. Die reale Verbindungs- und
  Transaktionsbindung trägt den gleichen PostgreSQL-Vertrag.
- **Entfallen.** Die Satztabellen benennen die real beobachteten PostgreSQL-Wirkungen für Audit, Herkunft
  und Tresor. Alle Persistenzklassen bleiben im gemessenen Nenner. Die Form-orientierten Bestandsfälle
  haben in §3 ihre konkrete Grenze und ihren benannten Träger.
- **Entfallen.** Die geprüfte Unit-Beschreibung nennt den Kopf- oder Ereignisauftrag. Der Tagsatz für die
  Tresor-Neusiegelung nennt die getrennten Zusagen für Fehlen, Austausch und
  Eindeutigkeit. Technische Formproben haben ihre Grenze in §3.

### Lerneintrag und Beobachtungs-Register

Beim Prüflesen erreicht ein regulärer Test die gelesene Audit-Kennung oder Sequenz, bevor ein weiterer
Feldzugriff den Speicherfehler liefert. Damit bleiben Speicherfehler und strukturell beschädigte Zeilen an
verschiedenen Ausgängen beobachtbar. Bei einem Proxy-Ersatz hält die Umzugsbilanz den tatsächlichen Träger
jedes früheren Orakels fest.

- [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-340.md)
- [Reichweite des Abdeckungstags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-340.md)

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
den ausgewählten Befund beobachtbar machen. `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×)
begrenzt den Slice auf drei Liefer-Punkte. Zu `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×)
legt die Folge-ADR aus slice-328 die Bezugsgröße vor den Fällen fest.
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) — den eigenen Nachweis der
Datenbankwirkung führen die Integrationsträger in §3; verkörpert und weiter zu beachten:
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`,
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
