# Review-Report: slice-308 — Verifikation der regulären E2E-Läufe 2026-12-21

**Review-Art:** unabhängiger Verifier, tatsächliche reguläre Durchstichbelege gegen Plan und Spec.

**Prüfstand:** `89efaf2519685057eb255b7657d6eea10d779979`.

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

**Maßstab:** slice-308 §§2–5, SPEC-460 Nr. 3–9, SPEC-461 Nr. 2, SPEC-340 Nr. 7, REG-E2E-016,
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
[ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) und
[ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md).
Die bereits einzeln geprüften sechs technischen Kausalaussagen tragen die unabhängige konstruktive
Gesamtverifikation auf `3a871f01a48e0603c90a1105aebe19e8754a526b`.

## Tatsächlich ausgeführte E2E-Läufe

Die drei `lauf.tsv`-Nachweise unter `build/e2e/embedded/` wurden persönlich neu gelesen.
Alle nennen den obigen exakten Commit, `sauber ja`, `runtime embedded`, `gradle-9.9.3-bin`,
`exit 0` und denselben Artefaktdigest:
`sha256:06b4f8cb2ae33c054784c6ef9090c3694518421f6826f76602568293af21146b`.
Die 49 XML-Suiteberichte der drei Laufverzeichnisse wurden unabhängig ausgewertet.

| Target | Tatsächlicher Träger | Suites | Testfälle | PASS | Fehler/Fail/Skip |
|---|---|---:|---:|---:|---:|
| `make e2e-embedded` | `durchstichTest` | 47 | 204 | 204 | 0/0/0 |
| `make keycloak-e2e-embedded` | `keycloakTest` | 1 | 13 | 13 | 0/0/0 |
| `make keycloak-e2e-embedded` | `ganzerWegTest` | 1 | 1 | 1 | 0/0/0 |
| Gesamt | | 49 | 218 | 218 | 0/0/0 |

Die vollständigen Target-Logs liegen in `/tmp/308-89efaf251-e2e-pg.log` und
`/tmp/308-89efaf251-e2e-keycloak.log`. Beide Target-Protokolle melden BUILD SUCCESSFUL.
Beide gemessenen Intervalle der Target-Prozesse in den zugehörigen `.timing`-Dateien besitzen Exit 0.
Die PG-Ausführung dauerte 509,609310820 s. Die anschließende Keycloak-Ausführung einschließlich
`ganzerWegTest` dauerte 161,704110104 s. Die gesamte gemessene Prozesszeit beträgt 671,313420924 s.
Die beiden Intervalle überlappen sich nicht. Die drei Laufnachweise und alle 49 XML-Berichte
sind durch das unabhängig erzeugte 52-Zeilen-Manifest `/tmp/308-89efaf251-e2e-SHA256SUMS` gebunden.
Der SHA-256 dieses Manifests lautet `d575e693e3507e1f6845bdc77640aa345cf8ad4848bc1ebd9689a640f5938706`.

## Fachlicher Abgleich der ausgeführten Fälle

| Tatsächliche Suite | PASS | Beobachtete reguläre Wirkung |
|---|---:|---|
| `MultiRelationPathDurchstichTest` | 2/2 | REG-E2E-016. Die normale PostgreSQL-Komposition und aktivierte Regel schreiben typisierte Text-, Integer- und Dezimallisten samt fachlichem Zugehörigkeitswert in die Objekthistorie. Leere Listen, Mehrfachwege und Wertänderungen werden in den vollständigen gespeicherten Zuständen beobachtet. |
| `NeuberechnungTest` | 13/13 | Reguläre Aktivierung, Arbeitsübernahme, abgeschlossene Neuberechnung und lesbarer tatsächlich gespeicherter DATE-Wert am Monatsende. |
| `TenantPolicyRuleDurchstichTest` | 3/3 | Signiertes Modell, UTC-Zeit- und Monatsendwert in der tatsächlichen Policy-Auswertung mit gebundenen zeitlichen und numerischen Wertorakeln. |
| `TenantPolicyGraphDurchstichTest` | 5/5 | Tatsächlicher Graph der Mandantendaten, Sichtbarkeit regulärer Commits und fachlicher Lesefehler, beobachtete Transaktions- und Fehlerfolgen. |
| `ProzessStandwahlPostgresTest` | 9/9 | Reguläre Standwahl und tatsächlicher gültiger Rollenvergabezustand, die weiter unten beschriebene Herkunfts- und Wirkungsbeobachtung. |
| `ProzessAktivierungDurchstichTest` | 8/8 | Reguläre Aktivierungszeit, Commitreihenfolge, Atomarität, erste maßgebliche Festlegung, Audit, Restore, Wartezustand und Wiederaufnahme. |
| `MutationRightsPostgresTest` | 3/3 | Die regulären Fähigkeiten des tatsächlichen Sperrträgers. |
| `ProzessBrokerDurchstichTest` | 3/3 | Reguläre Broker- und Aufbewahrungsvorgänge am tatsächlichen integrierten Prozessstand. |

Die konkrete REG-E2E-016-Regel aktiviert das gebundene Schema in `Basiskomposition`. Zwei getrennte,
normal belegte Graphen liefern dieselben sortierten typisierten Mehrfachpfadergebnisse. Die gespeicherten
Historien enthalten anfangs den Ausgangszustand und danach das erste berechnete Ergebnis. Nach einer durch
reguläre Arbeit verarbeiteten Wertänderung bleibt das frühere Ergebnis in der Historie erhalten. Der
weitere reguläre Relationsvorgang beobachtet Ursache, Ursachenversion, Regelstand und das neue tatsächliche
Listenergebnis. Der Mengenvergleich prüft sämtliche gespeicherten Ausgaben und die Objektversionen.
Die zweite Suite-Beobachtung trägt die fachliche Fehlerfolge einer unbestimmten Entscheidungsgrundlage.

Die neue DATE-Neuberechnung benutzt ein registriertes DATE-Schema, reguläre Paketfreigabe,
Objektanlage und tatsächliche Worker-Verarbeitung. Der normale Query liest danach den erwarteten
Februar-Monatsendwert als `ObjectValue.Date` aus PostgreSQL. Die neue UTC-Policy-Beobachtung bindet
Normalfälle vor, auf und nach der berechneten Zeitgrenze an das installierte signierte Modell.
Der fachliche Wert- und Typabgleich der Handlerwirkung für DATE, DATETIME und ENUM wurde bereits im
regulären integrierten `ObjectCommandLiteralUpdateTest` auf beiden JDKs beobachtet. Dieser separate
Vertragstest gehört zur gewöhnlichen Testmatrix und liefert eine zusätzliche Handlerbeobachtung.

Die gültige tatsächliche Prozess-Rollenvergabe nach Eigenkopie im `ProzessStandwahlPostgresTest`
prüft die gespeicherte Kopie, ihren Herkunftsbeleg, das Ziel der abgeschlossenen Zuweisung, Ursprünge
und handelnde Principals, gewählten Stand und gemeldete Wirkung. Der persistierte Rollenvergabezustand
stimmt mit der konkret gewählten Quelle überein. Das ist die reguläre tatsächliche PG-Wirkungsbeobachtung
zur bereits unabhängig bestätigten historischen Schutzwirkung aus slice-545 und
[ADR-0146](../plan/adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md).
Die regulären Policy-/Graphfälle und die bereits auf beiden JDKs positiv beobachteten 29 Fälle des
`ModelPathDecisionTest` bestätigen die weiterverwendete Wert-/Pfadsemantik aus slice-377.

Alle acht Aktivierungsdurchstiche aus slice-289 sind erneut grün. Die tatsächlichen fachlichen
Beobachtungen umfassen insbesondere Commitreihenfolge, atomare Aktivierung mit Audit, Wiederanlauf
aus Restore, neue Aktivierung nach Altbestandseinrichtung, die spätere Verarbeitung fälliger Arbeit,
Wiederaufnahme gesperrter Mandanten und Ereigniszeitgrenzen. Die Audit-Beobachtung liest den persistenten
Actor aus der je Instanz ersten erfassenden Festlegung sowie den separat gemessenen tatsächlichen
Abbruch-Auditzeitpunkt aus der Datenbank. Die vollständige technische Formprüfung auf dem kombinierten
Stand war zuvor auf beiden JDKs mit 3521 Formen (2625 erhalten, 896 ergänzt) und je 0 Befunden grün.
Die erneute tatsächliche PG-/Broker-Wirkungsbeobachtung ergänzt diese erhaltenen Strukturketten.

## Tatsächlicher Katalogbericht und Zuordnung

Der zusätzliche tatsächliche Lauf `make e2e-report` auf dem identischen sauberen Prüfstand ist in
`/tmp/308-89efaf251-e2e-report.log` belegt. Der Erzeuger meldete Exit 1, `make` Exit 2. Die erneuerte
Festlegungsmatrix meldete 3011 Fälle mit Kennung, 589 Festlegungen ohne Nachweis und 0 Formbefunde.
Die unabhängig gelesenen drei Laufberichte unter `build/e2e-report/berichte/` und `bericht.json`
tragen genau denselben Commit und Artefaktdigest wie die tatsächlichen E2E-Läufe. Der Katalogbericht
nennt 61 Anforderungszeilen und 265 Zuordnungsbefunde (49 `fehlend`, 216 `ohne-szenario`).
Alle 218 ausgeführten Fälle sind PASS. Es gibt keinen Lauf-, Artefakt- oder JUnit-Fehlerbefund.

Die fachliche Zuordnung der drei in §2 und §5 ausdrücklich geschuldeten Durchstichwirkungen ist geprüft.

| Gegenstand | Tatsächliche Katalogzuordnung und fachliches Orakel |
|---|---|
| REG-E2E-016 nach SPEC-466 und [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | `MultiRelationPathDurchstichTest` mit zwei Graphen, Text-/Integer-/Decimal-Liste, Mehrfachwegen, leerer Liste, Rücklesen und Neuberechnung. Vollständiges Katalogorakel mit `scenarioId` REG-E2E-016 und `status` PASS. `functionCoverage` für [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) nennt E2E-002 und REG-E2E-016. |
| Typkorrekt zurückgeschriebener DATE-Wert | Die tatsächliche neue `NeuberechnungTest`-Beobachtung deckt die von §2 verlangte Datumswirkung vollständig ab. REG-E2E-004 enthält den Monatsendfall innerhalb einer erheblich größeren vollständigen Wertetabelle. Der tatsächliche Bericht führt für den neuen Einzelfall `scenarioId: []`, `status: PASS`. |
| Zeitbedingung in regulärer Policy | `TenantPolicyRuleDurchstichTest` belegt die von §2 verlangte Semantik der Zeitbedingung an der UTC-Monatsendgrenze. POL-E2E-001 enthält zusätzlich die umfassende Rollen-, Eigentümer- und Gruppenfolge mit tatsächlicher Änderungswirkung. Der neue Einzelfall führt `scenarioId: []`, `status: PASS`; die globale Zeile [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) meldet `fehlend`. |
| Fachliche Objektbefehlswirkung nach §5 | Das tatsächliche reguläre Unit-Orakel des gebundenen Handlers ist der im Slice ausdrücklich bestimmte Träger. |
| Ressourcengrenzen [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) | SPEC-280 ordnet hierfür SEC-05 und REG-E2E-004 zu; die Spalte Referenzanwendung führt ein „—“. Die konkreten typisierten Fehler- und Wertorakel von §2 sind durch die geprüften regulären Test- und Vertragsfälle gebunden. |

Das vollständige REG-E2E-004-Orakel enthält zusätzlich arithmetische, textbezogene, numerische und
weitere Datums-/Fehlerfälle. Der DATE-Einzelnachweis ist sein fachlicher Teilbeleg. Der UTC-Einzelnachweis
trägt die zeitbezogene Teilwirkung aus dem Policy-Katalog. Die geprüften Einzelfälle begründen jeweils
keinen vollständigen Szenario-PASS für diese umfassenderen Katalogzeilen.

Die Tagpflicht nach [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
Nr. 1 f) gilt auch für neue E2E-Fälle. Die zwei neuen DATE-/UTC-Fälle tragen derzeit je genau eine
in der Fallliste erkannte SPEC-460-Kennung. Beim DATE-Fall steht SPEC-461 Nr. 2 im Freitext derselben
Tagzeile. Der eigene SPEC-461-Tag fehlt dadurch in der Fallliste. Dieser konkrete lokale Tagrest ist durch
eine separate Zeile `@spec SPEC-461 Nr. 2` neben `@spec SPEC-460 Nr. 9` am DATE-Fall zu korrigieren.
Der UTC-Tag `@spec SPEC-460 Nr. 9` trägt die tatsächlich geprüfte Zeitwertsemantik vollständig.
Die Kriterien von [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)
(das konkret beschriebene Texttemplate, wiederholte Zustellung bzw. Zyklus)
und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) umfassen jeweils andere bzw. weitere
Beobachtungen. Die beiden Einzelfälle erfordern
keinen zusätzlichen LH-Kriterien-Tag. Die vorhandenen REG-E2E-016-Tags sind vollständig gebunden.
Die lokalen fachlichen Wirkungsbelege von §2 und §5 sind vollständig. Die Teilbelege sind fachlich als solche
festzuhalten. Eine vollständige Szenariozuordnung erfordert das jeweils vollständige Katalogorakel.

Die vollständige Zuordnung aller Release-Szenarien in den Kompositionen nach SPEC-280/283 und
[LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) bleibt bei den im
E2E-Berichtssensor §Grenze und in der Roadmap aufgeführten Trägern
`wave-007-kompositionen` und `wave-008-release`, wie bereits in slice-545 §7 festgehalten. Der
vollständige Katalogbericht bleibt rot. Die Closure-Notiz führt die tatsächlichen Zuordnungsreste
einschließlich der zwei neuen Teilevidenzen und ihrer offenen vollständigen Szenariozuordnung.

## Bindung des tatsächlichen Prüfstands und Ergebnis

Der unabhängig gelesene Diff zwischen dem vollständigen kombinierten Gate-/Integrationsprüfstand
`3a871f01a48e0603c90a1105aebe19e8754a526b` und dem jetzt ausgeführten E2E-Prüfstand umfasst
16 Dateien. Alle liegen unter `docs/plan/planning/` oder `docs/reviews/`. Die Produkt-,
Build-, Werkzeug-, Test- und Spec-Eingänge sind identisch. Die drei E2E-Nachweise tragen exakt den
sauberen E2E-Prüfstand und denselben tatsächlichen Artefaktdigest. Die 218 regulären Fälle sind vollständig grün.

**Findings:** Keine offenen fachlichen Wirkungsbefunde aus den regulären E2E-Belegen. Die oben
konkretisierten Zuordnungsreste bleiben im Katalogbericht sichtbar.

**Verdikt:** Die reguläre E2E-Pflicht von slice-308 ist auf dem bezeichneten Stand erfüllt.
Die spezielle normative Fitness-/DoD-Entscheidung über die sechs konstruktiven Nachweisketten
und die abschließende Gesamtprüfung auf dem endgültigen Lieferstand bleiben der Abschlussverifikation
nach angenommener Entscheidung vorbehalten.
