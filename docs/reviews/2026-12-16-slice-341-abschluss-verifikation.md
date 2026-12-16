# Verifikation zu Slice 341 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der Laufbelege vor der Closure.

**Gegenstand:** `slice-341`, öffentliche Teillieferung `fd4f68976`, Basis `c773308a7`,
Technikstand `16b6bf246819b4c57bc6280ed24c8bf8c8200a2d` und Nachweisstand `de1b13c44`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- Slice 341 §1–3 und §5–7. Bestätigung des Operators vom 16. Dezember für die vorhandenen Gegenproben
  und passenden regulären Tests. `SPEC-267`, `SPEC-411` Nr. 3–9, `SPEC-416`, `SPEC-417`,
  `SPEC-537` bis `SPEC-539` und `SPEC-542` Anm. 10.
- Ablage und Mandantentrennung.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Archiv, Unit-Messung, Teststufen und Nachweise an der Closure.
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Verifikation der Teillieferung und unabhängige Code-Nachschau bis `16b6bf246`.
  unter `.harness/state/runs/slice-341/` im Archiv-Arbeitsbaum. `AGENTS.md` §4 und §6.
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee.

## Abgleich mit der Definition of Done

### Nachweisregel des Operators

- §3 ordnet alle Nummern 1–95 überschneidungsfrei zu. 65 nummerierte Varianten tragen je einen
  historischen Unit-Gegenbeleg, darunter die Ersatzprobe für Nr. 54. Zwei zusätzliche Gegenproben
  halten die Voreinstellungen der Zeitbudgets. Zu den 67 archivierten Unit-Proben liegen je zwei
  XMLs mit beobachtetem Fehler vor. Der native Bestandsbeleg steht gesondert.
- Drei Dubletten zeigen auf ihre beobachtete Vergleichsstelle (65 → 66, 74 → 73, 76 → 75).
  Die übrigen 27 Tabellenzeilen ordnen das zuständige reguläre Orakel zu. Die zehn referenzierten
  Unit-Methoden stehen in den grünen XMLs beider JDKs. Die ergänzenden nativen Fälle belegen die
  Verbindungs- und Rollenwirkung. Die regulären Orakel tragen die freigegebene Zuordnung.
- Je 36 Archiv-Unit-Fälle auf JDK 21 und 25 bestanden ohne Fehler und Auslassungen. Gegenüber
  dem historischen Prüfeingang blieb das Delta im Archiv-Hauptcode auf die Schreibnaht und die
  gemeinsame JDBC-Zeitbindung begrenzt. Die Tests üben Ports, Werte, Aufträge, Rollen, Verbindung,
  TLS-Parameter und Konfigurationsgrenzen aus. Der Nachweis verbindet Feldargumente und
  erlaubte Ergebnisse mit den echten PostgreSQL- und TLS-Wirkungen.

### Erste JDBC-Klassenausnahme

- `JdbcArchiveWrites.kt` liegt im aufgelösten Archivprojekt und enthält die übersetzte
  Implementierung von `ArchiveWrites`. Die Klasse bindet Werte und führt die drei
  Schreibanweisungen aus. Der gemeinsame JDBC-Zeitbinder und die fachlichen Entscheidungen
  bleiben im Nenner. Die JaCoCo-Messung belegt 0 von 29 Unit-Zeilen und 0 von 0 Zweigen.
- Das neue native Zeilenorakel prüft getrennte Mikrosekundenwerte und Nanosekundenreste für
  Löschzeit, Aufnahmezeit und Vermerk. Die vorhandenen Archivfälle prüfen Schreibausgänge,
  wiederholtes Anhängen, Schlüssel, Rollenrechte, Mandantentrennung und Purge gegen PostgreSQL.
  Der letzte Lauf meldet 8 von 8 Archivfällen ohne Fehler und Auslassungen.
- Der Gate-Eintrag nennt den echten Quellpfad und den Grund „trägt der Durchstich“. Die Fixtures
  belegen die Paketauflösung bei gleichnamiger Klasse und Exit 2 bei Zweigen, fehlender Klasse,
  fehlender Quelldatei, falschem Projektpfad sowie falschem oder unzulässigem Modul. Das Protokoll
  `jdbc-review-956875caf/sensoren.log` hält die Fälle fest. Die geprüfte Auswertung und die
  Fixture-Implementierung stimmen mit dem Lieferkandidaten überein.
- Gate und `make durchstich-abdeckung` übergeben dieselbe Ausnahmenliste an die JaCoCo-Auswertung.
  Die Diagnose ordnet die Ausnahme jedem der drei Messsätze zu. Der vorhandene Diagnosebeleg
  `jdbc-review-956875caf/diagnose-testdateien.tsv` bestätigt die Ausgabe für die Unit-Messdateien.
  Sensor-Index und Sensorbeschreibungen führen Gate, Fixtures und Diagnose nach.

### Messwert, Untergrenzen und Umfang

- `lieferstand-c773308a7/messung.log` hält 300 von 371 Archivzeilen (80,8 %) und 150 von 177 Zweigen fest.
  `SPEC-539` und Gate-Konfiguration sind bytegleich, einschließlich Archiv 80 % und Persistenz
  50 %. Der Persistenz-Lauf meldet 1618 von 3190 Zeilen (50,7 %). Alle 22 Modulprüfungen sind
  grün. Die Historie verankert die Archiv-Anhebung.
- Seit Basis `c773308a7` ändern sich im Lieferumfang die interne Archivnaht, der native
  Archivtest, die JDBC-Auswertung und ihre Bindung, Berichte, Stempel und Dokumentation.
  Der E2E-Auslöser liegt durch `build-logic/` im Rahmen aus `SPEC-513` Anm. 6 Nr. 3.
  Der offene Kompositionsnachweis für das konfigurierbare `archive`-Profil bleibt bei Welle 007.

## Laufbelege auf der finalen Basis

- Auf der Basis `c773308a7` meldete die neue Matrix 2.199 Fälle mit Kennung bei 0 Formbefunden.
  Gegenüber der Basis erhöht der neue native Fall den Integrationswert zu `SPEC-411` von 7 auf 8.
  `make contract-test` meldete 558 PASS. `make docs-check-host` meldete nach der Korrektur des
  Zeilenumbruchs in §7 auf `de1b13c44` 0 Befunde.
- Die Archiv- und Keycloak-Läufe auf `a20c5587f` tragen die unveränderten Eingänge für 8 und 6
  native Fälle. Ein früherer Archiv-Anlauf endete mit Exit 2. Der erneute Archivlauf endete mit Exit 0.
  Die Persistenz hat einen neuen Eingang. Der reguläre Lauf auf `ee0450ffe` von 05:24:18 bis
  05:26:18 MEZ endete mit Exit 0 und 142 bestandenen Fällen. Er schrieb den Eingang `b7dccbb9…`.
  Der Commit `16b6bf246` übernimmt allein diesen Stempel. Beide DDL-Stempel sind gültige PASS-Übernahmen.
- Die fünf Eingangs-Hashes entsprechen den fünf Git-Stempeln unter `16b6bf246` und `de1b13c44`.
  `integrationseingaenge.tsv`, `native-lieferlauf.tsv` und `native-stempel.tsv` halten die Zuordnung fest.
  `git diff --check c773308a7..de1b13c44` ist grün. Der Archivquelltext und die Zuordnung 67/27/3
  entsprechen dem zuvor verifizierten Stand.

## E2E-Belege der Planner-Closure

Beide Targets liefen am 16. Dezember auf dem sauberen Technikstand `16b6bf246` nacheinander.
Der Verifier hat die Abschluss-Evidenz der Planner-Rolle gelesen.

| Target | Beginn bis Ende (MEZ) | Exit | JUnit-Fälle |
|---|---|---:|---|
| `make e2e-embedded` | 05:26:34–05:30:55 | 0 | 172 |
| `make keycloak-e2e-embedded` | 05:31:07–05:33:29 | 0 | 12 Keycloak und ein Ganzer-Weg-Fall |

Die drei Laufnachweise nennen denselben Commit und Digest sowie jeweils Exit 0 und einen sauberen
Arbeitsbaum. Die XML-Suiten enthalten keine Fehler oder Auslassungen. In `de1b13c44` enthält §7 die
Zeit- und Commitanker. Seit `16b6bf246` kommt allein diese Markdown-Dokumentation hinzu.
Die E2E-Belege gelten damit nach der Ausnahme in `SPEC-542` Anm. 10 Nr. 6 b) weiter.

## Vollgate des Implementers

`make gates` endete am 16. Dezember von 05:36:37 bis 05:41:15 MEZ auf dem HEAD
`de1b13c44cfc0075dd9b7f2e91d4eeed4b3ac1b2` mit Exit 0. Die Datei `gates-r2.tsv`
hält Commit, Zeit und Exit fest. `make stempel-check` meldete gültige Stempel.
Der Lauf schrieb den Arbeitsbaum-Hash
`88c448e1328168bee89856fff8fd67fc0e77efde2111c2c5e5d538aaa0072a44`.
Der beobachtete Arbeitsbaum enthält die vom Lauf erneuerte Testkit-Messdatei.
`a2f2dbc69` übernimmt allein diese Messdatei. Die unabhängige Neuberechnung am sauberen Arbeitsbaum
ergibt denselben Inhalts-Hash. Der Gate-HEAD bleibt `de1b13c44`.
`783c7fabc` nimmt allein die Stichprobenänderung der Messdatei gemäß
`.claude/commands/implement-slice.md` §18 zurück. Sein Git-Baum ist mit `de1b13c44` identisch.
Die E2E-, Stempel-, Coverage- und Pfadbelege behalten damit dieselben Eingänge. Das Vollgate
auf dem endgültigen Lifecycle-Liefercommit steht aus.

## Verdikt

Die Verifikation bestätigt Lieferumfang, Operatorzuordnung, JDBC-Ausnahme, Messung und die
fünf Integrations- und DDL-Stempel. Die beiden E2E-Belege am maßgeblichen Technikstand und
der grüne Vollgate-Lauf des Implementers liegen vor. Der Planner kann die Closure vorbereiten.
Vor Veröffentlichung ist das Vollgate auf dem tatsächlichen Liefer-Commit nachzuweisen.
