# Verifikation von slice-446 am 2026-12-29

**Rolle** Verifier im unabhängigen Kontext, OpenAI Codex. Geprüft ist der Zweig `slice-446` ab `ba0d7988e` auf
`main` bis einschließlich „Integrationsbelege nach Wiederherstellung der Brokersteuerung aktualisieren“.
Grundlage sind §§1–6 und §8 des Plans, die Festlegungen aus slice-558, der [Erstbericht](2026-12-29-slice-446.md),
die [Nachschau](2026-12-29-slice-446-nachschau.md) und die Nacharbeit zu F-2.

## Befund V-1 · MEDIUM · offen

**Fallinterne Auswertung verliert die Ausnahme vor der Einstufung.** Nach Nr. 4 und `SPEC-087` entscheidet bei
unerwarteten Ausnahmen die Art des Fehlers über Urteil und Detail. `ContractReportTest` belegt das für Ausnahmen,
die `observe` in `ContractCases.kt` erreichen. In folgenden Pfaden sieht `observe` nur eine `ContractViolation`.
Die Gegenfälle ergeben sich aus dem Kontrollfluss. Die vorliegenden Läufe enthalten diese Eingriffe nicht.

| Fall und Eingriff bei positiver Probe | Ergebnis des Codes im geprüften Stand | Erwartung |
|---|---|---|
| `MSG-CT-10` mit `satisfiesDurability = false`. Bei `REQUIRED` wirft `verify` eine `IllegalStateException("kaputt")`. | `MessagingContract.kt` in `expectInvalid` (407–409) liest nach dem gescheiterten Cast auf `BlfException` den Rückgabewert über `getOrNull()`. Im Bericht steht „verify liefert null …“. | `FAIL` mit `IllegalStateException: kaputt` und dem dynamischen Teilvermerk. |
| Derselbe Aufruf wirft `TransactionFailed(UNAVAILABLE)` oder `TransactionFailed(OUTCOME_UNKNOWN)`. | Der gleiche Zweig liefert `FAIL` mit Teilvermerk. Auch `MSG-CT-12` nutzt den Helfer nach dem Wiederanlauf. | `ERROR` ohne Teilvermerk nach `SPEC-299` Nr. 2 c). |
| `TGT-CT-06`. Nach `loseNextCreationResponse` wirft die Fixture bei `writes()` in `recordCreation`. | `ProvisioningTargetContract.kt` (164–166, 378–388) fängt auch den `ContractError` des Mittels als verlorene Antwort ab. Der Nachweis steht in `created`, der Schreibzähler fehlt. Sein Vergleich erzeugt `FAIL`. | `ERROR` wegen des fehlgeschlagenen Mittels. Die gewöhnliche verlorene Antwort bleibt Gegenstand des Orakels. |
| `OBS-CT-04`. Nur das zweite `unregister()` wirft `IllegalStateException("kaputt")`. | `ObservabilityContract.kt` (228) wertet allein `isSuccess` aus. Das Detail lautet „das zweite unregister wirft“. | `FAIL` mit Klasse und Meldung. |
| `SRC-CT-03` beim Lesen oder `SRC-CT-04` beim ersten `fieldKeys` ohne Verbindung. Der Adapter wirft `TransactionFailed(UNAVAILABLE)`. | `IdentitySourceContract.kt` (188–195, 228–231) wertet den Fehler als abweichenden Fehlercode der Quelle bzw. als Bruch der Zusage für `fieldKeys`. Das ergibt `FAIL`. | `ERROR` wegen der Transaktionsstörung. |

**Rückgabe an den Implementer.** Die Klasse über die betroffenen Verträge abdecken, einschließlich der
Abgrenzung zwischen ausdrücklich erwarteten fachlichen Fehlern und unerwarteten Ausnahmen. Gegenproben am
jeweiligen Einstieg des Katalogs müssen auf dem jetzigen Stand aus dem angegebenen Grund rot werden. Die
Einstufung im gemeinsamen Runner allein erfasst diese Fälle nicht.

## Lieferpunkte, Entscheidungen und Planvergleich

Die Entscheidungen zu Nr. 1 bis 10 stehen in der Spezifikation. Der Diff lässt die drei Spec-Straten unverändert.
Die Abgrenzung in §1 und „Benannt statt gebaut“ in §3 stimmen mit den Übergaben aus slice-420, slice-447,
slice-407 und slice-153 überein. Die Stabilisierung aus slice-414 bleibt erhalten. Der Lieferpunkt
„Angleichung“ ist wegen V-1 offen.

| Nr. | Abgleich mit Code, Tags und Gegenproben |
|---|---|
| 1–2 | `ObjectPortDeletionReplayTest` prüft den Entzug nach `subjects` und den vollständigen fremden Satz. Die Inhaltsprüfung verliert den Konflikt, ohne Mandantenfilter fehlt der fremde Digest. Die Übernahme von `ghost` statt `OPERATOR_BINDING_INVALID` lässt `OperatorBindingAdoptionTest` scheitern. Die Zulassung eines Profils unter einer Connector-Kennung bleibt erhalten. |
| 3 | Beide Ziele von „Fall → Ziel“ prüfen die Wirkung der Schlüsselstände und die verfälschte Signaturzeit. Die Wiederverwendung des ersten Stands lässt eine verbotene Aktivierung zu. Die erste Liste für beide Unterschriften verhindert eine zulässige Aktivierung. |
| 4 | Alle sechs Berichtsfälle aus F72 sind vorhanden. Die Mutationen ändern die Urteile für gewöhnliche Ausnahmen, Transaktion, `ConnectException`, ausbleibende Probe und Nachprobe bei Vertragsbruch. Auch die ausgelassene Vorprobe fällt auf. `KeycloakZiel` liest direkt über die Admin-API. V-1 betrifft die Auswertung vor dem Runner. |
| 5–6 | Die historische Tokenreferenz ohne Tresor sperrt das Löschen, die beiden Versionen werden vor und nach der Ablehnung verglichen. Allein die aktuelle Version zu prüfen oder die Teilnehmersperre zu entfernen lässt jeweils die erwartete Abweisung fehlen. Nr. 6 kennzeichnet den Zwischenstand ohne Tag der endgültigen Regel. `removing` und der Wegfall der Sperre liegen bei slice-460. |
| 7–8 | Der blockierte Aufrufer fällt bei ausbleibender Freigabe am Puffer von `OBS-CT-03` auf. Ein Teilvermerk bei `ERROR` scheitert im Bericht und bei `MSG-CT-15`. Der vollständige Durchlauf des Doubles hat keinen Teilvermerk. |
| 9 | Port, Signaturstand, Guard, Satzspeicher, Double und Basiskomposition verwenden den übergebenen Zeitpunkt. `PRS-CT-01` unterscheidet den Stand vor und am Ende. Fehlende und inklusive Zeitgrenze liefern einen Zugriff zu viel. Verschobene Prüfzeit erlaubt den Vorteil. Die zur bestehenden Beziehung gezählte Vormerkung kippt `DENY` zu `ALLOW`. `DerivedEffectGuard` bleibt bei slice-523. |
| 10 | Beide Mittel von `ProcessEngineFixture` sind Pflicht. Ohne Schutz von `restart` bzw. `setReachable` fehlt jeweils `PRC-CT-04` bzw. `PRC-CT-06` unter den Fehlern des Aufbaus. |

Die öffentliche Anleitung beschreibt Probe, Bericht, Prozessmittel und Zeitgrenze. Die Portaufteilung aus
`ARC-034` und `ARC-085` bleibt erhalten. Beide Testkits führen den gemeinsamen Fallablauf nach
[ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md).
Die Tags folgen [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
Nr. 5. Die geänderten Läufe sind im Sensorindex und in den zugehörigen Beschreibungen ausgewiesen.

## Nacharbeit und Sensorbelege

- Die Mutationsgruppen A bis C aus `446-rotbelege.tsv` und die getrennten Nacharbeitsgruppen aus
  `reviewmut446.log` sind gebündelte Läufe. Ich habe Eingriffe und Fehlermeldungen für JDK 21 und 25 verglichen.
  F-1 und F-3 sind für die beanstandeten Pfade geschlossen. Die Trennung von Export, Kontextmittel und
  Adapterblock sowie der dynamische Teilvermerk bei einem falschen `VERIFIED` sind belegt.
- **F-2 geschlossen.** Die ersten Gegenproben zeigen fehlende Rücksetzungen am Ziel, an Knoten, Verbrauchern,
  Leserecht und Brokerzielen. Der Testpatch von `red446f2` ist identisch mit der Ergänzung in
  `EngineContractsTest`. Vor der Korrektur melden beide JDKs die fehlgeschlagene Nachprobe zur Speichersperre
  in `MSG-CT-02` und zu den übrigen Eingriffen in `MSG-CT-02`, `-06`, `-07`, `-10`, `-12`, `-13` und `-14`.
  `duringOutage` schützt bereits das Abschalten, auch für `refusesPublish` und je Knoten einzeln.
  Die dauerhafte Entfernung in `MSG-CT-14` bleibt wirksam. Die Wiederherstellung selbst kann weiterhin scheitern.
  Die JUnit-Berichte beider JDKs zeigen jeweils 16 Fälle der Klasse ohne Fehler und ohne übersprungene Fälle.
- `green446f2.log` zeigt Exit 0 und drei abgelaufene Integrationsstempel. `int446full.log` belegt anschließend
  `make integration-test spec-abdeckung stempel-check gates` mit Exit 0. Die drei Integrationen liefen auf JDK 21,
  beide DDL-Einheiten wurden übernommen. Die Eingänge der 44 Unit- und drei Integrationsstempel stimmen mit dem
  Protokoll überein. 602 Vertragsfälle bestanden, 4556 Fälle mit Kennung, null Formbefunde.
- Eigenes `make stempel-check` mit Exit 0 ohne Hinweis auf eine fehlende oder ungültige Integration oder
  Generatoreinheit. `git diff --check` blieb ohne Befund.

## Übergabe

**Verifikation offen bis zur Nacharbeit und erneuten Verifikation von V-1.** Die Closure fährt wegen der
Referenzanwendung `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander auf dem Lieferstand nach
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
Der Planner hält je Lauf Stand und Exit fest, bewertet die vier Risiken aus §6 und ergänzt Register und
Lerneintrag. Die drei Paarungen prüft die Wellen-Closure.
