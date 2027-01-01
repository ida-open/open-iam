# Gesamtverifikation von slice-799 am 31.12.2026

**Ergebnis** Die drei Lieferpunkte sind im vereinbarten Umfang bestätigt. Kein neuer Befund.
Die Pflichten der Slice- und Wellen-Closure bleiben bei den zuständigen Rollen.

**Gegenstand** Eigene Archivkopie auf Grundlage von `a822abc44995c4ecf232bdc5cf0f286d21124d60`
auf `main` mit den Änderungen der Tabellen A und B von slice-799 einschließlich Nacharbeit,
Plan, Matrix und Stempeln. Der Baum ist `23d316bef63a844ff5dfc7b901c2554e7423580f`.
Der Gesamtdiff mit `git hash-object --stdin` ergibt `bf5d9228df69cc3004cbb7d78e41ac6c5097a15a`.
Beide Kennungen entsprechen der unabhängigen Nachschau. `git diff --check` meldet keinen Fehler.

**Rolle** Verifier gemäß `.claude/agents/verifier.md`, `.claude/commands/implement-slice.md` Schritt 22
und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform** `.harness/skills/reviewer.md` @ 18 · **Modell** GPT-6 (Codex) · **Datum** 2026-12-31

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

- slice-799 §§1 bis 8, Grenze von slice-434, Übergabe nach slice-572 sowie die Abgrenzung zu
  slice-791, slice-796 und slice-798. AGENTS.md §§3 bis 6 und `harness/README.md`.
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) a) bis c),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), ARC-071 bis ARC-073, SPEC-300 Nr. 2 b), 3
  b), d)
  und e), 4 und 5, SPEC-301 Nr. 1 und 2, SPEC-302, SPEC-304 Nr. 1, SPEC-382 Nr. 2 a) und b),
  SPEC-386 Nr. 6, SPEC-440 Nr. 5 a) und b), SPEC-441 Nr. 1 a), 2 und 3, SPEC-542 Anm. 10.
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) und
  [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md).
- Übergaben des Implementers, Review, Nacharbeit, Nachschau und Teilverifikation von A,
  Gesamtbericht und Nachschau zu F-1 bis F-3. Lokale Belegpakete `799-a-belege-NBtEcpDL`,
  `799-an-iqPUTSvB`, `799B.F875xDFe` einschließlich `post` und `review`, der Konstruktorvergleich
  `799b/vergleich` und der Vorabtest `799-vorab.log.CBrSoRrW`.

## Abgleich von Plan, DoD und Code

### Vorprüfung

Die fünf Befehle in `ObjectComponent` führen bei gebundenem `rightsMutation` über
`plannedMutation` zu `executePrepared`. In `ObjectTransactions.attempts` liegt die Vorbereitung innerhalb
der Wiederholung. `prepareObjectMutation` führt zuerst in `unitOfWork` allein
`find(tx, tenantId, NONE)` im Raum des genannten Mandanten aus. Erst nach erfolgreicher Rückkehr öffnet
es `readUnitOfWork`. Bei gebundenem Modell kann dieser Zugang schon zu Beginn den Rechtezähler sperren.
Die Basiskomposition bindet dieselbe Registry für Vorprüfung und Autorisierung. Der technische Schutz durch
`ModuleWriteSession` bleibt am regulären Eingang vor der Facharbeit. Ohne `rightsMutation` bleibt der
Weg über `mutation` erhalten. Der Konstruktor weist die gebundene Sperrwahl ohne Registry vor dem Binden
der Anlagen mit `PORT_NOT_CONFIGURED` ab.

| Zelle | Nachgerechneter Aufbau und Beobachtung |
|---|---|
| A1, A2 | Ein aktiver Satz hat Version 1. Sperre und Vormerkung sind jeweils unmittelbar mit Version 2 erreichbar. Bei der Vormerkung liegt die Fälligkeit einen Tag später. Die Löschung zum Fristende ergibt Version 3. Fehlender Satz oder Löschung bei aktivem B ergeben `TENANT_UNKNOWN`, beide Sperrzustände `TENANT_SUSPENDED`. Die erste Transaktion endet nach einem `find`. |
| A3 | Die gespeicherte Kennung hat denselben Wert in einer eigenen Instanz. Der einmalige Leseauftrag erhält die zweite Transaktion und liefert dasselbe Ergebnisobjekt zurück. Nach dem Update von Version 1 auf 2 scheitert der nächste Aufruf schon in der Vorprüfung. |
| A4 | Für das gesperrte A liest der Beobachter den Satz und ersetzt die Antwort durch B in jedem Zustand. `workReturned` bleibt falsch. Die falsche Kennung führt im Auftrag zu `PERSISTENCE_UNAVAILABLE`. |
| V1 bis V4, V10 | Je fünf Befehle für die vier Abweisungszustände und für das nicht verfügbare Modell bei Sperre. Spur nur regulärer Aufruf und Mandant mit `NONE`. Code als Meldung, keine Berechtigungsfrage und unveränderter Snapshot einschließlich Objekten, Relationen, Befehlen, Aufträgen, Audit und Outbox. Bei aktivem Mandanten erreicht die Kontrolle in V3 das Modell und erhält `POLICY_UNAVAILABLE`. |
| V7, V10 | Je frischem Aufbau liegen Quelle und Ziel in A, vor der Entfernung auch die Relation in Version 1. Das gezählte Attribut von `note` und die gezählte Relation `link` bewirken `ADVANCE`, leere Mengen `SHARED`. Die fünf Befehle gelingen in beiden Modi und über beide Wege mit Ereignis. Die Spur trennt regulären Zugang, Lesezugang und regulären Schreibversuch. |
| V11 | Aufbau mit beiden Bindungen und Aufbau ohne beide gelingen. Nur die fehlende Registry bei gebundener Sperrwahl ergibt den erwarteten Konfigurationsfehler. |

### Zweite Prüfung

`commandAccess` nimmt den Rechtezähler im vorbereiteten Modus. In derselben Transaktion prüfen
`beginMutation` oder `resolve` mit `SHARED` den Mandanten. Danach vergleicht `verify` Modell,
Regelstände und Abbildungen. `IdentityReadAuthorization` trennt davon die spätere Principalzuordnung.
Die gemeinsame Prüfung in `DefaultAuthorizationStep.resolve` vergleicht jede vorhandene Kennung vor
der Zustandsauswertung nach Wert. Der Vergleich gilt im Code für jeden Sperrmodus. V12 übt die
zweite Lesung mit `SHARED` aus.

Die Mandantensätze gehören zur Installation. Ein falscher Schlüssel der Registry ist eine
vertragswidrige Antwort nach SPEC-441 Nr. 1 a) und 3 f). Bei einem Objekt eines fremden Mandanten
gilt die eigene Regel von SPEC-300 Nr. 5. Die Grenzen von slice-434 und slice-791 bleiben gewahrt.

| Zelle | Nachgerechneter Aufbau und Beobachtung |
|---|---|
| V5 | A startet aktiv in Version 1. Nach der abgeschlossenen Lesetransaktion schreibt eine eigene Transaktion die Sperre in Version 2. Die zweite Prüfung weist nach dem Zähler mit `TENANT_SUSPENDED` ab, auch wenn der Modellstand inzwischen von 1 auf 2 gewechselt hat. Keine erneute Standlesung. Der im Versuch bei `ADVANCE` gelesene Wert 1 ist anschließend wieder 0. |
| V6 | Beim Wechsel des Modellstands bleibt A zunächst aktiv. Nach der geteilten Lesung erkennt `verify` die Abweichung. Auf den zurückgerollten Konflikt folgt die Sperre von A. Der nächste Versuch endet nach `find` mit `NONE` und `TENANT_SUSPENDED`. Es gibt nur eine Lesetransaktion zur Sperrwahl. Der Zähler steht danach auf 0. |
| V7 | In allen 20 Kombinationen stehen Zähler und geteilte Mandantenprüfung zwischen den beiden Abschnitten der Standlesungen. |
| V12 | Nach der Sperre liest der Beobachter tatsächlich A mit `SHARED`. Auf beiden Wegen und bei beiden Zählermodi liefert er dann B in jedem der vier Zustände. Alle 16 Kombinationen enden vor Versionsvergleich und Zuordnung mit `PERSISTENCE_UNAVAILABLE`. Eine neue wertgleiche Kennung ergibt `TENANT_SUSPENDED`, ein fehlender Satz `TENANT_UNKNOWN`. Die Outbox bleibt leer und der Zähler steht auf 0. |

### Anlagewege und Testbindung

V8 und V9 rufen die gebundenen Anlagen `PersonCreation.create` und `OrganisationRootCreation.create`
mit den Operationsnamen `IdentityPort.create` und `OrganisationPort.createUnit` auf. Die Bindung
von `org_unit` trägt die verwaltete Berechtigung. Person und Organisationseinheit gehen über
`moduleCreations` in den geprüften Anlagepfad. Bei gesperrtem oder fehlendem Mandanten endet die
Spur nach dem ungesperrten Lesen, vor Modell und Principalzuordnung. Code und Meldung stimmen,
der Zähler bleibt auf 0 und die Outbox leer. V12 prüft die zweite Lesung an der Person.

Gemäß [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) entscheidet der Anwendungsfall über die
Sperrfolge und Wiederholung. Die Adapter bleiben
unverändert. A und die Objektfälle laufen im Testkit. Die Referenzprobe nutzt die bestehende
Test-Fixtures-Kante mit der Fabrik für den vertragsgeprüften Rechte-Guard. Die Speicherbeobachter
geben Transaktion, Schlüssel und Sperrmodus an die gebundenen Doubles weiter. Das entspricht
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) und
[ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md). Die bestehenden Engine-Aufbauten nutzen ihre
lokale Registry als Vorbedingung.
Keiner trägt hier einen V-Nachweis.

`ObjectPortKernelFixture` legt beim Einrichten des Principals einen fehlenden Mandanten im selben
Speicher an. Die Prozessaufbauten prüfen beim Aktivieren den vorhandenen Startsatz auf Gleichheit.
Die Konfliktberichte zeigen je JDK 30 Fehlschläge bei Pseudonymisierung und 17 bei Validierung.
Die grünen Berichte enthalten alle 47 Fälle ohne Fehlschlag. Keine fachliche Probe ist entfallen.
Die Nacharbeit an der gemeinsamen Autorisierung, den Doubles und der Bedingung im Sensor zu
`make test` deckt F-1 bis F-3 des Gesamtreviews. Die zusätzlichen Pfade sind in §3 und §4 erfasst.

## Gegenproben und Sensoren

Ich habe die vorliegenden Protokolle, Prüfsummen, Diffs, XML- und Vertragsberichte ausgewertet.
Die drei Paketverzeichnisse bestanden die Prüfung ihrer jeweiligen `SHA256SUMS`. Die Nacharbeit
unter `review` ist anhand ihrer eigenen Dateien geprüft. Ihr `mutations.diff` besteht
`git apply --check` in der Archivkopie. Der Code von A und der Rumpf der sechs Fälle entsprechen
der Teilverifikation. Seit dem geprüften Quellstand änderten sich allein Plan, Matrix und Stempel.
Es waren keine erneuten Build-, Test- oder Docker-Läufe erforderlich.

| Stand | Abgleich je JDK 21 und 25 |
|---|---|
| A nach Nacharbeit | Sechs grüne Fälle, im Mutationslauf sechs grüne Kontrollen und 73 Fehlschläge aus 29 Varianten. Die Gegenproben erfassen Zustand, Schlüssel, Raum, Wertgleichheit, Transaktionsende, Sperrart, Lesezugang und Wiederverwendung des Ergebnisses. |
| B vor Nacharbeit | Zehn grüne Kontrollen und 91 Fehlschläge aus 32 Varianten. Die Namen aller 91 Proben finden sich auch im Nachlauf. |
| B nach Nacharbeit | Zwölf grüne Kontrollen, 148 Fehlschläge aus 72 Varianten. Davon 52 an Befehlen und Aufbau, 33 an Sperre und Wiederholung, 63 an den Anlagen einschließlich 57 zu V12. Der Mutationslauf endet mit Exit 2, der Abgleich mit Exit 0. Fallnamen und Fehlermeldungen stimmen zwischen beiden JDKs überein. |

Die Zuordnung der roten Proben in §3 stimmt mit den XML-Berichten überein. Für die Reichweite gelten
folgende Einzelheiten.

- V1 bis V4 erkennen eine übergangene Vorprüfung je Befehl an der Spur oder am falschen Modellfehler.
  V10 trennt die Transaktionszugänge in V1, V2 und V7. V11 erkennt einen fälschlich zugelassenen Aufbau ohne
  Registry und einen abweichenden Code. V8 und V9 erkennen auch die vorgezogene Principalzuordnung.
- V5 bis V7 erkennen das Vorziehen, Auslassen oder Vertauschen der zweiten Prüfung und am direkten
  Weg eine ungesperrte Lesung. V6 erkennt bei `skipRetry` die zweite Lesetransaktion und bei
  `skipVerify` den falschen Ausgang `ACCESS_DENIED`. Bei V7 fehlt ohne `verify` der Abschnitt ab
  Index 9. Der Zugriff auf die zu kurze Liste löst die einzige `IndexOutOfBoundsException` aus.
  Die übrigen 147 roten Proben melden `AssertionFailedError`.
- Bei `keepCounter` zeigen V5 und beide V12-Fälle unmittelbar 1 statt 0. Die zusätzliche Probe
  `V6_keepCounter` endet schon mit `ACCESS_DENIED`. Das Abfangen im Auftrag lässt den
  Konfliktbeobachter außerhalb des Auftrags aus, der die Sperre setzen soll. Diese Probe belegt
  keinen konkreten Zählerwert. V6 liest nach dem Konflikt im grünen Lauf den Wert 0.
- V12 unterscheidet ausgelassene, verspätete und falsche Kennungsprüfungen, falschen Fehlercode,
  Referenzvergleich und fehlenden Satz. V7 und V12 vergleichen die Standlesungen je Abschnitt
  sortiert. V5 und V6 vergleichen die konkrete Spur. Die interne Reihenfolge der drei Stände ist
  keine zusätzliche Anforderung.

### Übrige Abnahmepunkte

- `nachci2.log` belegt `make contract-test` mit 637 PASS und `make integration-test` mit zwei
  übernommenen DDL-Einheiten und drei neu bestandenen Integrationen für Archiv, Persistenz und
  Keycloak. Alle fünf Hashes stimmen mit den Stempeln im Archiv überein. Die Vertragsberichte nennen
  ISO-07 für `unit-of-work` und `tenant-registry` jeweils im Speicher und in PostgreSQL mit PASS.
  Die bestehende Sperrprobe ergänzt die Reihenfolge am Objektport.
- `make spec-abdeckung` meldet 5058 Fälle mit Kennung, 565 Festlegungen ohne Nachweis im Gesamtbestand
  und null Befunde. Die Fallliste führt die 18 neuen Fälle als Unit mit PASS. Die Tags passen zu den
  geprüften Teilen der Festlegungen nach
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Der kombinierte Lauf
  scheiterte danach an einer
  zu langen Planzeile. Der korrigierte Stand bestand den Gate-Lauf.
- `nachci3.log` belegt `make gates` mit Exit 0 auf dem geprüften Baum. Die Baumkennung stimmt mit
  `gates-passed.tree` überein. `make stempel-check` nennt keine Integrations- oder Generator-Einheit
  ohne gültigen Stempel. Die offene Stempelfrage aus A ist damit erledigt. Das Protokoll belegt die
  Vertragsfälle, den übernommenen Selbsttest der Matrix, SOLID ohne Befund und die Umzugsbilanz
  von 5454 auf 5472 Fälle ohne bilanzpflichtigen Fall.
- Der Vergleich der beiden Konstruktorformen ergibt je JDK allein die geänderte reguläre Form der
  Basiskomposition. `make process-proof-check` meldet je 4056 Formen ohne Befund. Portsignaturen,
  Architekturgrenzen, Abhängigkeiten und Gate-Schwellen bleiben unverändert.
- Der Vorabtest der Verdrahtung mit `make e2e-embedded` ist im Implementerbericht und im Lauf
  `openiam-durchstich-1993915-3322` vor dem Gesamtreview belegt. `lauf.tsv` nennt den sauberen Stand
  und Exit 0. Die Gruppenliste und die XML-Berichte bestätigen 478 bestandene Fälle. Der Vorabtest
  wird wegen geänderter Eingänge und fehlendem lokalem Stempel nach
  [ADR-0242](../plan/adr/0242-vorabtest-als-ersten-embedded-abschlusslauf-anrechnen.md) nicht angerechnet.

## Grenzen, Risiken und Übergabe

Keiner der drei Lieferpunkte beansprucht die in §1 oder unter „Benannt statt gebaut“ abgegrenzten
Teile. Die Nachweise betreffen die Aufrufreihenfolge und die beobachteten Wirkungen der gebundenen
Pfade. In den Referenzfällen sind die Speicherbeobachtungen auf Outbox und Rechtezähler begrenzt.
Die vollständige Datenbankspur einschließlich M7 von E2E-020 gehört zu slice-798. Dort bleibt auch
die erneute Probe S7 nach der Übergabe. Fehlender oder mehrdeutiger Kontext, Verwaltungsübergänge,
die übrige Rollenmatrix und die Abnahme weiterer Worker und Kompositionen bleiben außerhalb.

- **Zusätzliche Lesung** Die Auswirkung je Versuch auf die Skalierung ist weiter offen. Ein Messwert
  aus `make skalierungsmessung` liegt für diese Änderung nicht vor.
- **Modellfehler bei gesperrtem Mandanten** Der in §6 beschriebene Vorrang ist eingetreten und durch
  V3 samt aktiver Kontrolle belegt. Der Versuch mit Sperre erreicht das Modell nicht.
- **Closure** Nach SPEC-542 Anm. 10 Nr. 6 b) und 7 sowie
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) trägt die Closure die
  vollständige
  E2E-Folge mit Ressourcenbelegen auf dem Integrationsstand. Keine eigenen E2E-Läufe und keine
  Bestätigung dieser Folge durch die Verifikation. Der Planner übernimmt die Berichte, dokumentiert die
  Risikoausgänge, den Lerneintrag und die Registerpflege und belegt die Gates auf `main`. Die Prüfung
  der drei Paarungen bleibt bei der Wellen-Closure.

**Verdikt** Die Liefer-DoD ist bestätigt. Kein neuer Rücklauf an den Implementer. Die Bestätigung
gilt für den angegebenen Baum und umfasst keine eigenständige Mergefreigabe.
