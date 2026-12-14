# Verifikationsbericht zu slice-416 — 2026-12-14

**Prüfart:** DoD, Entscheidungs-Konformität und Abgleich von Plan und Diff.

**Gegenstand:** `slice-416`, fachlicher Diff `feb527fe6..a5063b3927b936ebcfa860fe9ad022399c8f5164`.
Die eigene Sensorprüfung lief auf `f45793cec7ae148c1e3fa9c7a6dc07c4646bf664`. Dessen einziger Zusatz
zum geprüften Stand ist der Nachschau-Bericht.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-14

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

- `slice-416` §1 bis §7, Fallmatrix und Grenzen von `slice-333` und `slice-413`, Liefergrenzen der
  `slice-460`, `slice-461` und `slice-462`, Welle 011 §5 und `AGENTS.md` §3 und §6.
- Fachliche Kriterien im Lastenheft.
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte) und
  [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).
- Technische Festlegungen `SPEC-235`, `SPEC-236`, `SPEC-314`, `SPEC-337`, `SPEC-340`, `SPEC-341`, `SPEC-346`,
  `SPEC-356`, `SPEC-362`, `SPEC-366`, `SPEC-386`, `SPEC-388`, `SPEC-440`, `SPEC-441` und `SPEC-542` Anm. 10.
- Rollenfolge und Nachweisform nach `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen
  für DoD-Testbehauptungen. Entscheidungen zu Schnitt, Quellen, Transaktionen, Stempeln, Teststufen,
  Test-Fixtures, Umzugsbilanz, Tags und E2E-Träger.
  [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Review `2026-12-14-slice-416-review.md` (`202b5eedf`), Nachschau `2026-12-14-slice-416-nachreview.md`
  (`f45793cec`) und die Arbeitsbelege unter `slice-416` im lokalen Laufverzeichnis des Implementers.

---

## Abgleich der Definition of Done

| Kriterium in §2 | Befund | Abgleich mit dem Beleg |
|---|---|---|
| Zähler und Schreibreihenfolge (G1, G3, G4, G7) | Erfüllt | Drei getrennte Wurzelbelege, exklusive Zählerschreibung vor dem Lesen beim isolierten Löschanlass, getrenntes Löschskript für Abweisung, Rücknahme und Replay. Endpunkthook, Sperrart und Wirkung eines leeren Deltas haben getrennte Prüforte. G4 beobachtet die Konfiguration derselben Quelle unter erhöhtem Quellenzähler des Mandanten. `advance` prüft tatsächliche Werte, vorzeichenlose Bytefolge und Dublette. |
| Grenzen von Teilnehmer und Wächter (G2, G8, G9, G10, G13) | Erfüllt | Falscher Tenant und Installation werden an Audit-Umformung und Wächter vor der fachlichen Antwort abgewiesen. Der Audit-Fall prüft die Aktion und bekannte optionale Kennungen. Das Ruhe-Orakel gibt das Relationsdelta einer bereits ausgetretenen Identität vor. Für G13 haben Vergleichsausgänge, Quellwächter und technischer Abbruch getrennte Belege. |
| Zugriffssicht (G5, G6, G11, G12) | Erfüllt | `rolesOf` und `ownersOf` prüfen fehlendes und leeres `owners` in getrennten Tenant-Beständen. Bestehende Fälle unterscheiden ungültige Owner von gültigen Ownern ohne Identität. UUID-Großschrift und syntaktisch ungültiger Text liefern leer bei unverändertem Zugriffszähler. Fremde und fehlende Rollenverweise, echte Speicherfehler sowie gespeicherte und bereits als offen gelieferte Beiträge werden über die Anwendungsports beobachtet. |
| Getaggte Unit-Nachweise, Einzelmutationen und Historie | Erfüllt | Die Satztabelle und die Fälle trennen tatsächliche Wirkung und technischen Auslöser. Die späteren Proben zur Audit-Kennung und zum leeren Callback prüfen zulässige Alternativen. Die acht neuen Historienzeilen ordnen die geänderten technischen Klauseln dem Gegenstand zu. |
| Tags und erzeugte Matrix | Erfüllt | Die Prüfung erfasst die geänderten Fälle und ihre tatsächlich beobachteten Teilklauseln. Die Matrix auf dem Nacharbeitsstand folgt dem letzten Hauptzweig-Merge im Zweig (`9cb3de14b`). Der eigenständige Nachtag für den Bestand bleibt bei `slice-421`. |
| Vollgate, Stempel und E2E-Auslöser | Am Prüfstand erfüllt | Grünes `make -j2 gates` auf `52da825f2` und gültige Integrations- und Generatorstempel auf `f45793cec`. Nach dem Vollgate änderten sich ausschließlich der Plan und ein Bericht. Der Hauptzweiglauf gehört zur Closure. Auslöserprüfung siehe unten. |
| Review, Verifikation, Closure-Notiz, Lerneintrag und Register | Teilweise zur Closure | Review und Nachschau liegen vor. Dieser Bericht erbringt die Verifikation. Die Closure verankert die Berichte, den Hauptzweiglauf und den Lerneintrag im Plan sowie die Beobachtungen im Register. |
| Ausgang jedes Risikos | Erfüllt | §6 weist die beobachteten Reihenfolgegrenzen als entfallen aus. Der fehlende Produktaufruf ist eingetreten und hat drei auflösbare IAM-Träger. |

### Zuordnung der Fallbelege

- **G1, G3, G4 und G7.** `MutationParticipantTest` prüft vor dem Lesen der Identität drei getrennte
  exklusive Satzschreibungen und danach unveränderte Stände im Teilnehmer. Das separat gebundene Testskript
  prüft Rücknahme und Wiederholung ohne neue Wirkung. Der BLF-Wurzelfall beobachtet die Aufrufspur aus
  Rechtezähler, Ledger, Testteilnehmer und Einfügen. Der IAM-Fall beobachtet die einmalige
  Organisationszählerschreibung. Der bestehende `PrincipalIdentityDurchstichTest` belegt im JUnit-Lauf von
  `make e2e-embedded` auf `1c8e678cf` Berechtigung, Revision und Replay der realen Referenzkomposition.
  Dieser Fall ist ein Bestandsbeleg auf dem Hauptzweig. Das Protokoll des Objektports und die isolierten
  Endpunktproben halten den Relationsweg getrennt. `G1-source-shared-write`, `G1-double-principal`,
  `G3-root-before-ledger`, `G3-root-before-rights`, `G4-without-shared-source` sowie `G7-signed` und
  `G7-duplicate` zeigen die zugehörigen roten Abweichungen.
- **G2, G8, G9, G10 und G13.** `MutationParticipantTest` und `MutationGuardTest` halten die Scope-Prüfung
  an den jeweiligen gebundenen Aufrufen. Die Audit-Feldprobe bleibt bei erlaubtem fehlendem Relationsfeld
  und bei passender Einheitskennung grün. Ein Relationsfeld an einer Einheit wird rot. Die als verwaltet
  markierte Testrelation verliert den vorgeschriebenen Ruheeintrag. Der vorhandene Security-Fall prüft
  Gleichheitsformen, der vorhandene Writer-Fall die Vergleichsausgänge. Der IAM-Wächter trennt die Codes für
  nachgewiesene Ungleichheit und ausstehenden Vergleich. Der BLF-Fall prüft typisierten Portfehler und
  unveränderte Objekt-, Ledger-, Auftrags-, Audit- und Outbox-Sicht. `G13-ignore-marker` und `G13-hide-outage`
  brechen unterschiedliche Orakel.
- **G5, G6, G11 und G12.** Der neue Owner-Fall isoliert beide Defekte pro Tenant, einschließlich einer gezielten
  roten Probe, die nur `rolesOf` verändert. Der Rollenformtest enthält ein erfolgreiches kanonisches Pendant
  zur ungültigen Form. Der Vertragsfall für offene Anfragen prüft den fehlenden Rollenstand in `unended`,
  der Fall für gespeicherte Zuweisungen zusätzlich `effective` und den fremden Stand. Der technische
  Speicherfehler kommt als dieselbe `TransactionFailed`-Instanz an. Die G12-Orakel halten Beiträge und Anzahl
  bei gebundenem oder fehlendem Anfrageport und den Ausschluss einer Anfrage in `planned`. Der Port liefert
  die offenen Beiträge als Eingabe. Auswahl und Übergänge der Governance-Zustände bleiben eigenständig.

### Laufbelege

| Sensor bzw. Probe | Stand und Beobachtung |
|---|---|
| `make stempel-check` | Eigener Lauf `f45793cec`, Exit 0. Selbstprobe und Stempel gültig. Keine ungültige Integrations- oder Generator-Einheit. |
| `make umzugsbilanz` | Eigener Lauf `f45793cec`, Exit 0, Basis `feb527fe6`. Ein bilanzpflichtiger Fall hat eine gültige Zuordnung. Null Befunde. |
| `make spec-abdeckung` | Eigener Lauf `f45793cec`, Exit 0. 1.977 Fälle mit Kennung, null Formbefunde. Die erzeugte Matrix ist bytegleich mit der eingecheckten Matrix. |
| `make -j2 gates` | Implementer-Lauf auf `52da825f2`, Exit 0, bestätigter `gates-passed.head`. Gate-Ausgabe mit 558 bestandenen Port- und Modulvertragsfällen. `52da825f2..f45793cec` ergänzt Plan und Nachschau-Bericht. |
| `make integration-test` | Auf `bf17bc568` fünf Einheiten PASS. Archiv-, Persistenz- und Keycloak-Integration neu. Zwei gültige Generatorbelege, davon einer als Stichprobe. `ebac2eed9` trägt die drei erneuerten Integrationsstempel. |
| `make test` in getrennten Mutationsarbeitsbäumen | Die Protokolle enthalten 13 rote Varianten auf `2c0681963`, 19 auf `e22e03448`, danach fünf rote und vier grüne Ziel-Fälle auf `c087f87ef`. Die gewählte F3-Feldprobe reagiert allein auf den unzulässigen Zustand. Die bei den älteren Ständen strengere Prüfung der Anwesenheit des Relationsfelds ist als Nacharbeitsbefund verzeichnet. |

Der Diff enthält weder einen Pfad unter `referenzanwendung/` noch eine Änderung am Rahmen aus `SPEC-513` Anm. 6
Satz 3 oder an einem der in `SPEC-542` Anm. 10 Nr. 7 benannten Skripte. Die Slice-Closure hat daher keinen
E2E-Pflichtlauf. Die Wellen-Closure behält ihre Pflichtläufe.
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

## Plan-vs-Code und Entscheidungen

Der fachliche Diff enthält Teilnehmerlogik in `open-iam-identity` sowie Rollenauflösung und Owner-Prüfung in
`open-iam-access`. In `blf-testing` betrifft der Diff den Testquellsatz mit gebundener Objektkomponente und
beobachtenden Ports. Die zugehörigen Unit-Fälle, `spec/specification.md`, Sensor-Dokumentation, erzeugte Matrix,
Stempel und Plan sind im Diff getrennt erkennbar. Transaktionsführung, Portgrenzen und Fixtures entsprechen
den angenommenen Entscheidungen.
[ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md).

Die Prüfung von §2 gegen die Ausschlüsse in §1 und die Vorgängergrenzen bestätigt den lokalen Teilnehmer-, Wächter-
und Leseschnitt. Quellenvermerk, produktive Identitätslöschung und Restore tragen `slice-460`. Die wirksamen
Organisationsbefehle und die Identitätsanlage mit Organisations- oder Verantwortungsbezug tragen `slice-461`
und `slice-462`. Die Fälle zur gelöschten Identitätssicht aus `slice-413` behalten ihren Träger.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Die Nachschau N-2 zeigt einen unveränderten Bestandsfall mit fester Phasenliste. Beim weitergereichten leeren Delta bleibt der aktuelle Zielfall grün. Der Altfall ist bereits in `d5071dac2` vorhanden und gehört zur Planabgrenzung von `slice-437`. | Welle 011 §5 Nr. 2, `SPEC-440` Nr. 2 e) | `ObjectMutationCommandRightsTest.kt` · „eine bestehende Relation anzulegen prüft nicht“ | ja, getrennte JUnit-Ausgaben der F5-Gegenprobe | Fall schreibt Ist fest, wo die Spezifikation schweigt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klasse dieses Laufs:** Fall schreibt Ist fest, wo die Spezifikation schweigt.

## Verdikt

**Merge-blockierend:** nein. Die Implementierungs- und Nachweispflichten von `slice-416` sind bestätigt.

**Übergabe:** Der Planner verankert die Berichte und den Vollgate-Lauf des kombinierten Hauptzweigs in §7,
trägt den Lerneintrag ins Beobachtungs-Register ein und ordnet den unveränderten Altfall dem Prüfauftrag von
`slice-437` zu. Die Produktträger 460 bis 462 bleiben mit ihrer Abnahmegrenze benannt.
