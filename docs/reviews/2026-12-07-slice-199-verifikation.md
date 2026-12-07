# Verifikation von slice-199 — 2026-12-07

**Rolle:** Verifier · **Modell:** Codex (GPT-6)

**Gegenstand:** `8954201a` auf `slice-199` gegen den Vorgänger `ebf78e49` auf `main`. Der Spec-Commit `8aa30de3`
legt die Zielbindung der Fixture fest. `cfbfab64` setzt sie um. `8954201a` korrigiert die Vergleiche der
Kampagnensicht. `e0f78b9a` enthält die beiden vom Lauf erneuerten IAM-Stempel.

**Eingang:** Slice-Plan §§1–7, [AGENTS.md](../../AGENTS.md) §6, Implementierungs-Workflow Schritte 18 und 21–25 und
unabhängige Reviews. Die Verifikation las feste Git-Objekte, die archivierte Baseline und die Belege des finalen Laufs.
[Spec-Review](2026-12-07-slice-199-spec-review.md) ·
[Nachschau zu Anfragen](2026-12-07-slice-199-access-review-r3.md) ·
[Nachschau zur Kampagnenbindung](2026-12-07-slice-199-recertification-review-r3.md) ·
[Nachschau zur Kampagnensicht](2026-12-07-slice-199-recertification-review-r4.md).

## Sensor-Belege

| Sensor | Beleg |
|---|---|
| `make gates` mit fester Stichprobe der beiden Modelltest-Einheiten | Exit 0 auf `8954201ac7768fe82bf3ca8a19dfd278b38e3913` in 75,35 s. Beide IAM-Testkit-JDKs liefen frisch, 40 von 44 Einheiten wurden übernommen. Dokumentation, Architektur und SOLID meldeten 0 Befunde. Die Stempelprobe meldete 254 Prüfungen ohne Abweichung. Log `open-iam-slice-199-f7-gates.log`. |
| Vertragsbericht des Gate-Laufs | 500 `PASS`, davon 369 BLF und 131 IAM. Der Abgleich bestätigt alle bisherigen Fallidentitäten. JSON und JUnit XML des IAM-Testkits stimmen für die Fallidentitäten und Teil-Kennzeichnung überein. Alle 38 Fälle aus `slice-178` und 22 aus `slice-194` stimmen mit der Baseline überein. |
| `ViolationTests` · frische JUnit-Berichte | Je JDK 21 und 25 1.389 Tests ohne Fehler, Fehlschläge oder Auslassungen. Der Abgleich prüfte die Baseline-Namen mit ihren Häufigkeiten und die sechs Gruppen des `ApprovalCatalog` in Katalogreihenfolge. |
| `git diff --check ebf78e49 e0f78b9a` | Exit 0 und leere Ausgabe im Verifier-Kontext. |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | Je Exit 0 auf `8954201ac7768fe82bf3ca8a19dfd278b38e3913`, Gradle-Zeiten 21 s, 21 s und 11 s. Die drei Logs `open-iam-slice-199-8954201a-durchstich*.log` melden `BUILD SUCCESSFUL`. |

## DoD-Konformität

| DoD aus §2 | Befund |
|---|---|
| `FixtureClock` und `FixtureRights`, Kataloge und Szenarien der Vorgänger | `AccessFixture` erbt die Uhr, `GovernanceFixture` erbt die Berechtigungsmittel. `allow` fordert ein öffentliches `ResourceRef`. `AccessCatalog` und `GovernanceCatalog` blieben bytegleich. Die positive Baseline und die bisherigen dynamischen Testnamen blieben auf beiden JDKs erhalten. |
| Anfrage `ARQ-SC-01` bis `ARQ-SC-09` | Alle neun Kennungen bestanden unter `access-request`. Die Gegenproben prüfen exakte Fehlermengen für Stufen, Rechte, Zustände, Fristen, Cursor und Wiederholung. Der Bericht weist die Teilabdeckung je Fall aus. |
| Rezertifizierung `REC-SC-01` bis `REC-SC-07` | Alle sieben Kennungen bestanden unter `recertification`. Die Gegenproben prüfen unter anderem Zielbindung, Nachwirkung des Entzugs auf den späteren Kampagnenumfang und fehlenden Fortschritt bei der Paginierung. Der Bericht weist die Teilabdeckung je Fall aus. |
| `make gates` grün | Exit 0 auf `8954201a`. `e0f78b9a` enthält die erzeugten Stempel. Die frischen Vertragsberichte sind inhaltlich identisch mit den abgelegten Berichten in `84009109`. |
| Unabhängiger Review unter `docs/reviews/` | Der Spec-Review deckt `8aa30de3` einschließlich Commit-Hash ab. Die Anfrage-Nachschau auf `cfbfab64` bestätigt die Behebung der neun Befunde. Die Rezertifizierungs-Nachschauen prüfen die neue Zielbindung auf `cfbfab64` und die Kampagnensicht auf `8954201a`. Der abschließende Review zu REC-F7 ist konform. |
| Doku-Update | Die Entwickleranleitung beschreibt Uhr und zielgebundene Fixture-Erlaubnis. Die Sensorzeile von `make contract-test` benennt die Szenarien. [Anleitung](../developer/bauen-und-testen.md#tests) · [Sensor-Index](../../harness/README.md#sensors-feedback-gates). |
| Closure-Notiz mit Steering-Loop-Lerneintrag | Closure-Entwurf enthält den Lerneintrag zu Zielbindung und Multimengenvergleich; Ablage folgt in der Planner-Closure. |
| Beobachtungs-Register | Der Closure-Entwurf ordnet die Beobachtung dem bestehenden Registereintrag zum Prüfumfang zu. |
| Jedes Risiko aus §6 mit Ausgang | Vier Ausgänge im Closure-Entwurf geprüft. Fehlercodes und offene Fragen behalten benannte Träger. |
| Anker, Folge-Slice und Register verknüpft | Die offenen Träger `slice-229` bis `slice-234` sind angelegt und in §3 verlinkt. Die nächste Welle-Closure prüft die Paarungen. |

## Zielbindung der Kampagnenerlaubnis

`ResourceRef` unterscheidet Objekt, Relation und `CampaignProposal`. Der Kampagnenvorschlag verwendet `RECORD`,
`CAMPAIGN` und `DRAFT` mit der vollständigen Liste `links.reviewers`. Die Fixture bindet die Erlaubnis an
Mandant, Aussteller, Principal, Aktion und den Vorschlag. Die Frage enthält kein `call` und keinen
`principalType`, aber die `REVIEWER`-Verknüpfung der Identität zum konkreten Vorschlag in `assumed`.
`reset` entfernt die eingerichteten Erlaubnisse. Die Vorschlagskennung verbindet die Teile der Frage.
[SPEC-299](../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten) ·
[SPEC-312](../../spec/specification.md#spec-312--rezertifizierung) Nr. 2 c) ·
[SPEC-382](../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) ·
[SPEC-383](../../spec/specification.md#spec-383--aktionen).

`REC-SC-02` hält den Principal und die Aktion gleich und ändert die zusätzliche Prüfer-Verknüpfung des Vorschlags.
Die jeweils weiteren Prüfenden erhalten ihre eigene Erlaubnis. Der erlaubte Vorschlag gelingt auch bei umgekehrter
Reihenfolge der Erlaubnisliste. Andere Prüfer, andere Häufigkeit und ein anderer Ruhezustand führen zur Ablehnung.
Der bestehende Datensatz bleibt unverändert. Eine abgewiesene Kennung ist für den später erlaubten Aufruf mit
geändertem Inhalt wiederverwendbar. Die Bestandszählung nach einer Abweisung bleibt im Teil-Vermerk ausgewiesen.
`REC-SC-01` und `REC-SC-02` vergleichen die Aussteller- und Principal-Paare in der Kampagnensicht einschließlich
ihrer Häufigkeiten. Bei Ganzobjekt-Vergleichen bleiben alle übrigen Felder Teil des Orakels. Das Double gibt eine
stabil sortierte Sicht aus, während beide Fälle anders geordnete Eingaben verwenden.

| Gruppe | Gegenproben je JDK |
|---|---:|
| Anfrage, `commandId`, Seiten | 138 / 10 / 11 |
| Kampagne, `commandId`, Seiten | 116 / 10 / 13 |
| Summe, ohne die sechs Vollständigkeitsprüfungen | 298 |

Die vier zusätzlichen Kampagnen-Gegenproben gegenüber `e3c207a1` lauten `REVIEWER_PROPOSAL_IGNORED`,
`REVIEWER_PROPOSAL_ORDER_SENSITIVE`, `REVIEWER_PROPOSAL_COUNTS_IGNORED` und `REVIEWER_PROPOSAL_DORMANCY_IGNORED`.
Jede färbt laut `ApprovalCatalog` allein `REC-SC-02`. Die JUnit-Berichte beider JDKs belegen alle vier Namen in der
Kampagnengruppe. Das Testorakel verlangt die exakte Menge fehlschlagender Fälle und keine Berichtsfälle mit `ERROR`.

## Plan, Entscheidungen und offene Übergaben

Der Diff liefert die drei in §2 geplanten Lieferpunkte. Die Szenarien prüfen die öffentlichen Ports mit
Speicher-Doubles. Signaturstand und Gesamtvollständigkeit des Portkatalogs bleiben bei `slice-147`. Die
produktive Ausführung, Zeitsteuerung und Audit-Nachweise sind als Folgeumfang ausgewiesen.

| Entscheidung | Ergebnis |
|---|---|
| [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md#entscheidung) | Das zusätzliche Ziel nutzt das vorhandene Mittel `allow`. Die Kampagnenbindung ist kanonisch in der Spezifikation verankert. Der ADR-Status ist `Proposed`. |
| [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md#entscheidung) | Die erneuerten IAM-Stempel stammen aus dem erfolgreichen Lauf auf `8954201a`. Die Fallberichte wurden frisch erzeugt. |
| [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md#entscheidung) | Die Kotlin-Änderungen verlangen alle drei Durchstiche nach Nr. 3 a). Ihre Belege stehen im Sensor-Abschnitt. |

Die Architect-Fragen 1, 5 und 8 haben eine Antwort im Plan und einen zugehörigen Fall. Frage 1 betrifft die
Zielbindung, Frage 5 `get` mit `recertification.approve` ohne Berichtsberechtigung und Frage 8 den Fehlercode
bei veralteter erwarteter Version. Der Plan verlinkt die Folgearbeiten in `slice-229` bis `slice-234`.
`slice-234` trägt ausdrücklich die Fragen 2, 3, 4, 6 und 7. `slice-229` bis `slice-233` tragen Katalog und
Sammelanträge, zweite Person beim Start, wirksame Vertretung, Hintergrundarbeit entlang der Fristen sowie
Ausführung, Lebenszyklus und Nachweise. Der Closure-Entwurf nennt die vier Risikoausgänge und den Lerneintrag.

## Verdikt

Die drei fachlichen Lieferpunkte, der unabhängige Review mit Nachschauen und alle Pflichtläufe sind belegt.
Die Befunde zur Zielbindung und zur Reihenfolge der Kampagnensicht sind behoben. Die Folgeaufträge stehen in den
sechs verlinkten Planslices. Die Ablage der Planner-Closure sowie die Integration auf `main` und der Nachweis des
integrierten Stands folgen auf die verifizierte Lieferung.
