# Review-Report: slice-289 — Verifikation 2026-12-21

**Review-Art:** Verifikation gegen DoD, Spec und Plan, einschließlich früherer unabhängiger Kausalbelege.

**Gegenstand:** `slice-289` · committeter Prüfstand `796c8715d8514f5439d26137e7684d1ba2132ee1`.
Normstand `31f969938`, integrierte Hauptzweigbasis `edae4598f`. Kein eigener neuer Produkttest in diesem Lauf.

**Skill:** `.claude/agents/verifier.md` · `v7.0.0` · `regelwerk/modul-11-verification.md` ·
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §§1–7 einschließlich der freigegebenen Aktivierungs-/Sequenzpräzisierungen und
  des freigegebenen Einrichtungswegs für alte Entwicklungsdaten. Abgrenzung externer Activities bei slice-297.
- SPEC-005, SPEC-041 i), SPEC-440 Nr. 6, SPEC-441 Nr. 3, SPEC-457 Nr. 3, SPEC-462, SPEC-463, SPEC-486 Nr. 1.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- AGENTS.md §§3–6, Harness-Konventionen §Kritikalität von DoD-Punkten,
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- [Aktivierungs-/Spec-Nachschau](2026-12-21-slice-289-aktivierung-plan-und-spec-nachschau.md),
  [Sequenz-/Spec-Nachschau](2026-12-21-slice-289-sequenz-spec-plan-nachschau.md),
  [Code-Review](2026-12-21-slice-289-code-review.md) und
  [Ergänzung](2026-12-21-slice-289-code-review-ergaenzung.md), F-1 bis F-9, sowie
  [gezielte Nachschau](2026-12-21-slice-289-code-review-nachschau.md) auf `796c8715d`.
- [Verifikations-Zwischenbeurteilung](2026-12-21-slice-289-verifikation-zwischenstand.md) und
  [unabhängiger WorkResult-Vorzustandsbeleg](2026-12-21-slice-289-workresult-vorzustandsbeleg.md).
  Der abgestimmte Architect-Abnahmeweg liegt in der externen Arbeitsablage des 21.12.
- Tatsächlich beobachtete Implementer-Laufprotokolle, erzeugte Stempel und JUnit-Berichte des fixen
  Stands. Die neue Verifikation liest die committeten Quellen und die vorliegenden Prüfberichte.

---

## Findings

Die bisher getrennt dokumentierten Nachweislücken der Zwischenbeurteilung bestehen bezüglich der
folgenden qualifizierten Kausalbelege fort. Sie beruhen auf den DoD-Teilzusagen und der geschützten
fachlichen Eigenschaft, nicht auf einem neuen Abnahmekriterium. Sie stellen keinen neu festgestellten
Produktfehler dar. Die jeweilige reguläre Testbarkeit und die beobachteten Zwischenbelege sind unten
separat ausgewiesen.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | HIGH | §V-1 | SPEC-005, SPEC-440 | Lieferpunkte 1–3 | offen | Fehlender Kausalbeleg |
| V-2 | HIGH | §V-2 | SPEC-005, SPEC-441 | Lieferpunkt 3 | offen | Fehlender Kausalbeleg |
| V-3 | HIGH | §V-3 | SPEC-005, SPEC-463 | Lieferpunkte 2–3 | offen | Fehlender Kausalbeleg |
| V-4 | MEDIUM | §V-4 | SPEC-440, SPEC-005 | Lieferpunkt 3 | ja | Fehlender Kausalbeleg |

### V-1 — Geschützte Gültigkeits- und Entscheidungsbedingungen

Die nun vorhandenen normalen Katalog-, Sequenz-, Loader- und Prozessfälle prüfen die konkrete gültige
Bindung, Nichtzuordnungen und Scope-Abweisung, Fehlerbuchungen, Abbruch und Fortsetzung im vorgesehenen
Zustand. Ihre tatsächlichen Berichte sind grün. Es fehlt noch eine vollständige unabhängig bestätigte
Kausalprüfform für die einzelnen geschützten Zulassungs-, Bindungs- und Wirkungsbedingungen, insbesondere
das Verbot vorzeitiger oder bereits abgebrochener fachlicher Wirkungen. Die DoD behandelt damit
sicherheits- und korrektheitskritische Zustands- bzw. Vertrauensgrenzen nach Harness-Konventionen.
Ein positiv erwarteter legaler Start bzw. die erfolgreiche exakte Metadatenzuordnung kann bei einer
zu restriktiven gewöhnlichen Routine kausal geprüft werden. Der Rotbeleg dafür ist noch nicht gefahren
und würde die genannten eigenständigen Schutzbedingungen nicht abdecken. Eine Änderung der
Schutzprüfungen war auch in diesem Lauf kein Gegenstand.

### V-2 — Besondere Sperrwirkung und Commitordnung

Der neue PG-Test beobachtet die geteilte und exklusive Paketsperre der beiden regulären Aufrufe,
ihre Reihenfolge, die vorher festgeschriebene Schrittwirkung und die spätere Abbruchwirkung. Die
Testträger kompilieren. Der reguläre `ProcessKernelTest` beobachtet die Portbindung und der Speicherfall
die Reihenfolge von Ledger, Korrelation und Instanz. Ein tatsächlicher früherer Stand für die isolierte
neutrale Sperrportbeobachtung existiert (`6526f256c` vor `1dfa74e71`); deren kausale Rotprobe wurde
noch nicht ausgeführt. Auch bei positivem regulärem PG-Commitablauf bleibt die besondere kausale
Sperrwirkung unter Zeitüberlappung getrennt zu bestätigen. Eine vorgelagerte zulässige Sperre kann
ebenfalls einen beobachteten Aufschub der Aktivierung verursachen. Die vollständige qualifizierte
Kausalform für die korrektheitskritische Commitgarantie ist nicht bestätigt.

### V-3 — Rücklauf, Bestandswahrung und Restore

Die Ergänzung des PostgreSQL-Orakels zu F-5 enthält eine reguläre Aktivierung mit neuer Definition,
konkretem neuem Wirkbeginn und Snapshot vor dem Auditfehler. Sie hält den zurückgerollten Zustand
gegen Paketstatus, Lifecycle, Wirkbeginne, Abbruchmarke, Instanz und Audit. Dieser Träger kompiliert.
Die tatsächliche PG-Ausführung ist Teil der noch fälligen E2E-Closure.

Der reale PostgreSQL-Integrationsfall für den Einrichtungsweg beobachtet Altbestandszeilen und den
physischen Katalog beim Stopp und bei erfolgreicher Einrichtung. Alle vier Fälle wurden tatsächlich
bestanden. Die nun hinzugekommenen drei JDBC-Fälle beobachten die Einrichtungstransaktionsgrenze,
Commit, gewöhnliche DDL-Abweisung samt Rollback und Abweisung einer bereits offenen Transaktion.
Sie sind auf beiden JDKs grün. Die reguläre erfolgreiche Neueinrichtung und anschließend zulässige
Neuaktivierung einer früheren Definition haben einen konkret prüfbaren positiven Kausalweg. Der
neue PG-Neuaktivierungs- und Restoreträger ist vorhanden und kompiliert. Er ist noch nicht ausgeführt.

Die vollständige Kausalform für die atomare Rücknahme des Aktivierungsvorgangs, die Bestandswahrung
bei tatsächlich scheiternder oder abgewiesener Einrichtung und die Erhalteigenschaft des Restore
liegt bislang nicht unabhängig bestätigt vor. Die Verletzung dieser Zusagen könnte fachliche Zustände
verlieren oder verfälschen; sie sind korrektheitskritisch. Die vorhandenen regulären Zustands- und
Fehlertests tragen ihre tatsächlichen Beobachtungen. Die Kausalprüfung verlangt für die betreffenden
Invarianzen jeweils einen trennenden roten Fall am tatsächlichen Produktzustand.

### V-4 — Vollständige Herkunft und Auditdarstellung bei mehreren Abbruchfestlegungen

Der Korrekturtest F-7 liest die vollständige Abbruchmarke mit Actor, Issuer, Aktivierungszeitpunkt und
Urhebermenge und den späteren wirklichen Audit-Actor. Der vorhandene reguläre Katalogfall beobachtet
den Teilnehmeraufruf samt tatsächlicher Clock-Angabe; der Speicherfall die beiden unterschiedlichen
Actor-Zuordnungen und je einmal Audit. Diese Unit-Fälle sind tatsächlich bestanden. Der zusätzliche
PostgreSQL-Testkörper ist kompiliert. Seine tatsächliche Ausführung und der beobachtete rote Beleg
zur vollständigen Herkunftsspeicherung sind ausstehend. Die enge denkbare Kausalform neutraler
Herkunftsdarstellung bleibt an die unabhängige Bestätigung unveränderter Freigabe, Auswahl,
fachlicher Wirkung, Wirkbeginn und bestehender Auditbindung gebunden. Sie ist im vereinbarten
Abnahmeweg konkretisiert, jedoch noch nicht ausgeführt. Kein vollständiger Beleg dieser Teilzusage.

## Negativbefunde

### Lieferpunkt 1 — neutraler Aktivierungsteilnehmer, fehlende Bindung und Erzeuger

Die signierte Paketübergabe und Aktivierung verwenden den neuen neutralen Teilnehmerport der Katalog-
und Prozesskernbindung. Reader und Katalog prüfen fehlende Teilnehmer-/Erzeugerbindung. Die bestehende
Katalogprüfung unterscheidet strukturgeprüften Entwurf und abgewiesene Aktivierung ohne Prozesskern
von der bereits bei Übergabe abgewiesenen unzulässigen Definition mit gebundenem Kern. Der Versuch
mehrerer gleichzeitig aktiver gleichnamiger Prozessdefinitionen ist als regulärer Katalogfall belegt.
Die vormals separate Lücke der Modellkomposition ist durch zwei Träger geschlossen: `BlfModelCompositionTest`
prüft die tatsächlich abgeleitete Modell-Schemaform ohne Prozess-Tabellen; der PG-Test in
`ModelRecalculationPostgresTest` prüft normale Entgegennahme als DRAFT und Abweisung der Aktivierung
für Prozessdefinition und Abbruchangabe bei der produktiven Modellkomposition. Der Unit-Fall lief
auf beiden JDKs, der PG-Test kompiliert und steht zur Ausführung an.

### Lieferpunkt 2 — Reader, Wirksamkeitsbeginn und Einrichtung des Entwicklungsbestands

Der Readerfall trägt die gültige Abbruchliste für in einem neuen Stand nicht mehr enthaltene Definitionen
und die präzisen Strukturabweisungen. Der Katalogfall prüft die früher tatsächlich aktivierte Definition,
die Ablehnung einer unbekannten historischen ID und die genaue Aktivierungszeit. Die reine
Parser-Akzeptanz-/Diagnoseprobe am tatsächlich älteren Stand ist als zulässiger enger Weg vorhanden,
ihre Ausführung steht aus.

Der Speicherfall `ProcessActivationTest` beobachtet Wirkbeginn, genaue Zeitgrenze, Kontinuität und
Wiedereinführung. Die realen Durchstiche `ProzessBrokerDurchstichTest` (verspätete Zustellung aus
gewöhnlicher Outbox) und `ProzessAktivierungDurchstichTest` (direkte reguläre Ereignisse) prüfen jeweils
mit und ohne Prozessadapter die gespeichert beobachteten Ereigniszeitgrenzen. Die vormals fehlende
Nicht-Broker-Bindung hat damit einen eigenen produktiven Träger. Die vier Varianten werden im
regulären Durchstichlauf ausgeführt. Ein nachweislich zu restriktiv ausbleibender legaler Start ist ein
zulässiger enger Kausalweg. Der unabhängige Rotbeleg wurde noch nicht beobachtet.

Der neue Schemaeinrichtungsweg führte zu vier grünen PostgreSQL-Integrationsfällen, darunter Stopp
bei aktiver Definition/unklarem Stand und vorhandenen Zieltabellen sowie Erhalt des zuvor gebundenen
historischen Prozessbestands/Instanz. Die PG-Gesamtkomposition prüft die reguläre Neuaktivierung
nach der Einrichtung. Die Betriebsanleitung für unbekannten Commit-Ausgang und den begrenzten
Entwicklungsaltbestand ist vorhanden. Die drei tatsächlich ausgeführten JDBC-Fälle ergänzen die
mechanische Transaktionsbeobachtung, die unabhängige Kausallücke der Erhaltungszusagen bleibt V-3.

### Lieferpunkt 3 — Aktivierung, Abbruch, Worker, Metadaten und Wiederanlauf

Der Speicherkompositionstest hält zwei unterschiedliche Abbruchfestlegungen, Terminalzustände
`ABORTED`, je ein fachliches Abort-Audit mit dem vorgesehenen Actor, den persistierten CANCEL-Auftrag,
die tatsächliche Wiederanlaufzustellung und die gewöhnliche Fortsetzung der benachbarten Instanz fest.
Er beobachtet den ruhenden gesperrten Mandanten und zwei exakt bezeichnete Gruppenmeldungen. Die
eindeutig betroffenen Fälle bei ungeklärter anderer Zuordnung, die anschließende Klärung und die
zugehörigen `processed`/`more`-Ergebnisse sind ebenfalls tatsächlich grün.

Die R2-Katalog-/Prozesseinheiten beobachten gültige exakte aktivierte Sequenzmetadaten, DRAFT ohne
Zuordnung, normale Nichtzuordnungen und Scope-Abweisung, bekannte Markierung bei nicht verfügbarem
Inhalt, Ladefehler vor Übernahme und nach tatsächlicher Übernahme, Wiederholungsbuchung und Abschluss
erschöpfter Lease. Die ungeklärte Zuordnung bei ladbarem Inhalt hat eine eigene Fehlerbeobachtung ohne
fiktives Load-Audit. Timer und Ereignis halten den unveränderten Instanzstand bei ungeklärter Sequenz.
Der neue Abbruchweg belässt ungeklärte Fälle in der Gruppenarbeit und verarbeitet bekannte. Diese
sind sieben neue ausgeführte Fälle zusätzlich zu den bisherigen drei Aktivierungsfällen auf beiden JDKs.
Die spezifischen Funktionsbelege sind damit erreicht, die Kausal-/Schutzinvarianzprüfung bleibt V-1.

Die geänderten PG-Durchstiche tragen die tatsächliche parallele gewöhnliche Schritt-/Aktivierungs-
transaktion mit beobachtetem Paketsperraufruf, die wirklich wirksame Änderung und Rücknahme von
Beginn-/Abbruchdatensätzen beim Auditfehler, vollständige Marker- und Audit-Herkunft, zwei Festlegungen,
einen weiteren aktivierten Stand ohne neue Abbruchangabe, fälligen Timer vor Gruppenarbeit, nächstes
normales Objektereignis, Restore/Neuaktivierung, Installation des Altbestands, Adapter-CANCEL und
Wiederanlauf. Sie halten dabei die vorhandenen regulären Kompositionspfade. Sie sind kompiliert;
die echten PostgreSQL- und Broker-Läufe bleiben an der Closure fällig.

Der unabhängige [WorkResult-Vorzustandsbeleg](2026-12-21-slice-289-workresult-vorzustandsbeleg.md)
zeigt den kausalen F-3 auf unverändertem `3a38f85a1`: exakt je ein Fail in 4661 Tests pro JDK, Zeile 108,
erwartet `WorkResult(processed=1, more=false)`, tatsächlich `WorkResult(processed=1, more=true)`.
Alle vorherigen regulären Abbruch-, Audit-, persistenten CANCEL- und Nachbarfortsetzungsassertions
bestanden dabei. Das behobene Orakel ist durch die PASS-Stempel auf `b63750911` bestätigt und auf
`796c8715d` weiterhin enthalten und in der ausgeführten Aktivierungseinheit grün. Keine Änderung
an einer Produktions- oder Schutzprüfung für den Kausaltest. Dieser konkrete Teilbeleg ist erfüllt.

### Beobachtete Laufberichte und committeter Stand

- `iam-289-review-final-gates2.log` (noch vor Handoff-Commit): BUILD SUCCESSFUL für `make test`,
  589 Vertragsfälle PASS, 22 Module bei Coverage ohne Unterschreitung, übrige Gates bis zum
  Stempelprüfpunkt. Die damals noch ungültigen Integrationseinheiten wurden danach regulär gefahren.
- `iam-289-review-final-integration-all2.log`: fünf Integrations-/Generator-Einheiten PASS.
  Die Integration-XML `ProzessaktivierungsUpgradeIntegrationTest`: 4 Fälle, 0 Fail/Error/Skip.
- `iam-289-review-final-abdeckung-all.log`: `make spec-abdeckung` 2870 Fälle mit Kennung,
  592 Festlegungen ohne Nachweis, 0 Befunde. Die Matrixdatei ist in `796c8715d` eingecheckt;
  der integrierte Hauptzweigstand `edae4598f` ist Vorfahr des Prüfcommits.
- `iam-289-review-final-stempel-docs.log`: `stempel-check: Selbstprobe und Stempel gueltig`,
  keine ungültige Integrationseinheit, Dokumentationsprüfung 3226 Dateien, 0 Befunde.
- Die nachfolgend beobachteten JUnit-Klassenberichte aus `make test` ergeben je JDK 21 und 25
  null Fail, Error oder Skip. Die inhaltlich gelesenen Zusagen/Orakel stehen oben. Zusammenfassung:

| Klasse | JDK 21 | JDK 25 |
|---|---:|---:|
| RulePackageReaderTest | 17 | 17 |
| RulePackageCatalogTest | 19 | 19 |
| ProcessActivationTest | 10 | 10 |
| ProcessKernelLoadRejectionTest | 7 | 7 |
| PostgresProcessActivationUpgradeTest | 3 | 3 |
| BlfModelCompositionTest | 4 | 4 |

- Das vom Planner gestartete zusätzliche exakte `make gates` auf `796c8715d` ist abgeschlossen.
  Das zugehörige Protokoll ist `iam-289-796c8715d-gates.log`. Der vorangegangene
  Gate-Marker stammt vom Arbeitsstand `31f969938`. Der erneute Lauf endete laut Planner mit Exit 0;
  beobachtet sind `BUILD SUCCESSFUL in 28s`, 589 Vertragsfälle PASS, 22 Module ohne Coverage-Unterschreitung
  und gültige Stempel. Der tatsächlich gelesene Marker entspricht vollständig
  `796c8715d8514f5439d26137e7684d1ba2132ee1`. Prüfcommit und Arbeitsbaum sind unverändert und sauber.

### Weitere DoD-Punkte

| DoD | Beurteilung auf `796c8715d` |
|---|---|
| L1–L3 | Reguläre Träger und genannte Laufergebnisse vorhanden. V-1 bis V-4 und Closure-E2Es offen. |
| Tags und Matrix | Geänderte Fälle getaggt, Matrix in Prüfcommit, Shape-Sensor null Befunde. |
| Gates | Exakter HEAD-Lauf Exit 0, Marker gleich HEAD, Arbeitsbaum sauber. |
| Stempel | Fünf Integrationseinheiten PASS; späterer Stempel- und Dokulauf grün. |
| E2E-Auslöser | Durch `referenzanwendung/` erfüllt. Die beiden Targets sind fällig an der Closure. |
| Review | Plan-/Spec- und Produktreview samt Nachschau: 9 Befunde geschlossen, 0 neue. |
| Doku-Update | Spec, Architektursicht, Portsignaturstand, Sensorlinks, Einrichtungsanleitung fortgeschrieben. |
| Closure-Notiz, Register, Lerneintrag | Planner-Schritt nach Bestätigung ausstehend. |
| Risiko §6 | Zeitgrenzfälle in beiden Bindungsarten als Träger vorhanden. Ausgang nach Durchstich. |
| Wellen-Closure | Zuordnung der drei Paarungen nach Lifecycle-Closure. |

Die Verifikation hat die neuen und geänderten Fälle in den Testträgern gegen die jeweils beanspruchte
Zusicherung und die bestehende Abgrenzung gelesen. Eine Formprüfung der @spec-Zuordnung bestätigt die
2870 tagspezifischen Fälle. Kausale Testbehauptungen werden dadurch allein nicht bestätigt. Keine
vorgezogene E2E-Ausführung durch die Verifier-Rolle. Der Plan hält DoD-Häkchen und Closure-Notiz offen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fehlender Kausalbeleg.

## Verdikt

**Merge-blockierend:** ja. Kein neu festgestellter fachlicher Produktfehler im geprüften Umfang.
Die unabhängige Code-Nachschau auf `796c8715d` bestätigt F-1 bis F-9 geschlossen und null neue Befunde.
Der eigenständige F-3-Kausalbeleg ist erbracht, die beiden zuvor benannten statischen Trägerlücken
hinsichtlich Modellkomposition und nicht-Broker-Wirkbeginn sind im Produktdurchstich vorhanden.
Die tatsächlich ausgeführten Unit-, Vertrags- und Integrationsbelege bestätigen ihren Umfang.
V-1 bis V-4 bleiben hinsichtlich eigenständiger Kausalaussagen offen. Der abgestimmte Architect-
und Verifier-Preflight hat hierfür keine vollständige qualifizierte Prüfform festgestellt.

Die E2E-Ausführung ist gemäß SPEC-542 Anm. 10 Nr. 7 und den akzeptierten Teststufen-/Closure-
Entscheidungen für den Referenzanwendungs-Diff fällig. Sie läuft erst einmal an der tatsächlichen
Closure nacheinander (vorhandene Targets `make e2e-embedded` und `make keycloak-e2e-embedded`),
auf dem für main vorgesehenen Stand. Da die DoD und der vollständige Abnahmeweg wegen der konkret
benannten Nachweislücken gegenwärtig nicht bestätigt sind, ist der E2E-Closure-Lauf noch nicht fällig.
Die tatsächlichen Exit- und Commitwerte sind vom Planner in §7 aufzunehmen. Keine Umdeutung der
vorgezogenen üblichen Integrationsbelege in einen bestandenen Referenzdurchstich.

**Übergabe:** Dieser Bericht dokumentiert die unabhängige Verifikationsbeurteilung des committeten
Stands. Der Planner hält die Nachweislücken und die tatsächlichen noch fälligen Closure-Schritte bei
`slice-289`. Keine Lifecycle-Entscheidung, keine DoD-Häkchen, kein neuer Testlauf oder Produktpatch durch
den Verifier.
