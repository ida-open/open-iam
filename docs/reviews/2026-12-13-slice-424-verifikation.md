# Verifikations-Report: slice-424 — 2026-12-13

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8).
Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-13-slice-424-review.md`). Es folgt keine weitere Nachschau; dies ist die letzte Prüfung vor der Closure.

**Gegenstand:** slice-424, Zweig `slice-424`, Kopf `3a285a20b`, Basis `0cd436d17` (Anspruchs-Commit; `main` steht
unverändert auf `0cd436d17`).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-13

**Eingang:** DoD-Bestätigung und Sensor-Belege des Implementers (laut Auftrag), Plan, Review mit der Nacharbeit zu F-1,
F-3, F-8 und F-9. Die Belege habe ich nicht übernommen, sondern die Läufe unten selbst gefahren. Kein `make gates`,
kein E2E-Target, kein Push (Auftrag).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei, Baseline-Stellen als Tag und Pfad in Inline-Code.

---

## Läufe (selbst gefahren, in einem Wegwerf-Arbeitsbaum auf `3a285a20b`, unter `systemd-run --scope` mit `MemoryMax`
und `timeout`; je ein schwerer Lauf, vorher `free -g` und `pgrep -ax make`: 19 GB verfügbar; ein fremdes `make` lief
bis zum Ende abgewartet, danach keines mehr bei meinem Start eines Gradle-Laufs)

| Lauf | Ergebnis |
|---|---|
| Quellen ohne Kommentare und Leerraum, Basis gegen Kopf (eigenes Wegwerfskript: Zeichenketten, Raw-Strings, Zeichenliterale, geschachtelte Blockkommentare) | alle 13 geänderten Quelldateien `SAME`; `git diff --name-status`: nur `M` und das neue Review (`A`), keine Datei umbenannt oder gelöscht |
| `make umzugsbilanz` | PASS; Fälle der Basis 2229, des Arbeitsbaums 2229; bilanzpflichtig 0, Befunde 0 |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“; 46 von 48 stempelbaren Einheiten übernommen, die Stichprobe fuhr `test-blf-process-jdk21` und `test-open-iam-domain-jdk21`; keine Integrations- oder Generator-Einheit ohne gültigen Stempel ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) |
| `make solid-check` | Exit 0, 0 FAIL; der eine Befund (`SOLID-ZEIT-01`, `TenantModelPolicyTest`) ist PASS einer Ausnahme und liegt nicht im Diff |
| `make spec-abdeckung` (fährt `make test`, 8G) | Exit 0; 518 Fälle mit Kennung, 625 Festlegungen ohne Nachweis, 0 Befunde; ein Hinweis (Verbraucher-Projekt, V-7); `git status` danach leer, die Matrix ist byte-gleich zum Commit |
| `make docs-check-host` (mit diesem Report, vor dem Commit) | Exit 0, 0 Befunde |
| `git merge-tree --write-tree HEAD main` | konfliktfrei (`main` ist die Basis), siehe „Rückführung“ |

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Umformen: keine Kennung allein im Kommentar, wo der Fall sie prüft; jede Ausnahme mit Datei in §7 | **offen** | Nur Kommentare und alle 13 Dateien getaggt (Tags gelesen, unten). Offen aus zwei Gründen: §7 trägt noch die Vorlage (keine Ausnahme steht dort), und `JavaCallersTest.java` (31 Fälle, in den 14 Dateien von §1) trägt `JAV-01`, `SPEC-104`, `SPEC-441` Nr. 10 b) und `SPEC-181` allein als Prosa; sie ist weder „Kennung ohne Prüfung“ noch „Fall ohne Kennung“, die einzigen zwei Ausnahme-Klassen der DoD (V-1, V-2) |
| 2 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund der Form; Matrix mit Commit, nach dem letzten Merge von `main` erzeugt | erfüllt | Exit 0, 0 Befunde, Matrix byte-gleich; `main` hat sich seit der Basis nicht bewegt, also liegt kein Merge dazwischen. Ein späterer Merge von slice-334 vor diesem Slice macht sie veraltet (V-8) |
| 3 | `make gates` grün; Stempel committet; `make stempel-check` ohne Einheit ohne Stempel; `make umzugsbilanz` ohne Wegfall | teilweise belegt | `make stempel-check` Exit 0 und `make umzugsbilanz` 0 Befunde (beides selbst). `make gates` nicht gefahren (Auftrag, Closure-Lauf). Der Stempel der Integrationseinheit (`integration-open-iam-connector-keycloak-jdk21`) ist gültig gegen den Eingang; ihr `PASS` habe ich ohne Docker nicht nachgefahren (V-3) |
| 4 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-13-slice-424-review.md`; F-1, F-3, F-8, F-9 sind im Kopf behoben (Prüfung unten) |
| 5 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | Der Diff ändert nur Testkommentare, die Matrix, Stempel und den Review-Report |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 leer |
| 7 | Beobachtungs-Register fortgeschrieben, §7 nennt Beleg oder Ausgang | offen (Closure) | nichts im Diff unter `docs/plan/planning/observations/` |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | Vorschläge unten „Risiken aus §6“ |
| 9 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Slice-Laufs |

**Prüfung der DoD gegen „Ausdrücklich NICHT“ (§1) und die Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1
ausschließt. Punkt 1 verlangt keine Zuordnung für Fälle ohne Kennung (dritter Ausschluss: die Ausnahmen nur zu nennen);
Punkt 2 und 3 verlangen keinen strengen Modus und keine Formprüfung in `make gates` (vierter Ausschluss); kein Fall
wurde umbenannt (fünfter Ausschluss, belegt durch `make umzugsbilanz` und den Vergleich ohne Kommentare); kein Modul
außerhalb der drei und kein Quellsatz `integration` oder `durchstich` berührt (sechster Ausschluss). Die Zeile 1 kennt
nur zwei Ausnahme-Klassen; die Datei `JavaCallersTest.java` fällt in keine (V-1) — das ist eine Lücke an der DoD, nicht
am Code.

**Risiken aus §6** (Ausgang vorgeschlagen, setzt die Closure): (1) Klassen-Tag über Fälle mit verschiedenen
Festlegungen: nicht eingetreten in den gelesenen Klassen; die Tags sitzen an den Fällen, wo Fälle Verschiedenes prüfen
(`KeycloakTargetKindsTest`, `SourcePortTypesTest`); das Klassen-Tag an `ProvisioningTargetCapabilityTest` trägt sieben
Fälle desselben Gegenstands. (2) Eingang vieler Einheiten: eingetreten, 14 von 48 Test-Einheiten geändert (siehe
„Kosten“). (3) Matrix nach Merge veraltet: noch offen, tritt mit dem Merge von slice-334 ein (V-8).

---

## Nur Kommentare (Plan §1, erster Ausschluss; ADR-0111 Nr. 5)

Verglichen: je Datei der Quelltext ohne Zeilen- und Blockkommentare und ohne Leerraum außerhalb von Literalen,
`0cd436d17` gegen `3a285a20b`. Ergebnis: 13 von 13 gleich (Keycloak-Connector: `KeycloakTargetKindsTest`,
`…OwnershipTest`, `…RejectedTest`, `…RevocationTest`, `…TargetTest`, `…VerbotTest`, `…VergleichTest`; `open-iam-api`:
`FieldKeyTest`, `SourcePortTypesTest`; `open-iam-testing`: `ContractGateTest`, `OneRunnerTest`,
`ProvisioningTargetCapabilityTest`, `Vertragsprobe.kt`). Damit ist kein Fall umbenannt, keine Assertion, Annotation
oder Literal geändert. Dateien des Diffs außerhalb von `src/test`, `stempel/` und `docs/`: keine; nichts unter
`spec/`, `harness/`, `tools/repo/solid/`, kein Hauptcode. Kein neues `@Suppress`/`@SuppressWarnings`; kein
`slice-`, `ADR-` oder Befund-Kennung in den neuen Testkommentaren.

## Kosten der Stempel (ADR-0111, Plan §3)

Der Diff ändert 22 Stempeldateien: je Familie `test-open-iam-access`, `-api`, `-connector-keycloak`, `-identity`,
`-provisioning`, `-testing`, `test-referenzanwendung` in `-jdk21`, `-jdk21.abdeckung` und `-jdk25` (7 mal 3 gleich 21)
und `integration-open-iam-connector-keycloak-jdk21`. Das sind 14 Test-Einheiten von 48, übereinstimmend mit der Aussage
des Implementers; die Lauf-Herkunft („gelaufen“ gegen „übernommen“) habe ich nicht gelesen, sie steht in dessen Beleg.
Im Wegwerf-Arbeitsbaum sind alle 46 von 48 Einheiten gültig übernommen, eine fehlende oder ungültige gibt es nicht;
`make stempel-check` meldet keine Integrations- oder Generator-Einheit ohne gültigen Stempel
([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
`make integration-test` ist nicht Teil dieser Verifikation (Docker, Auftrag).

## E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7)

`git diff --name-only 0cd436d17 3a285a20b` nennt allein `iam/**/src/test`, `stempel/` und `docs/`. Nichts unter
`referenzanwendung/` außer dem Stempel, kein Skript, Rahmen, Compose, keine Schwelle. Bestätigt: kein Auslöser, kein
E2E-Lauf nötig.

## Nacharbeit der Review-Befunde (geprüft im Kopf)

| Befund | Stand im Kopf |
|---|---|
| F-1 (KDoc zu `TGT-CT-12` gegen `SPEC-450` Nr. 10) | behoben. Die beiden Sätze „Dritter bis achter Fall: `notApplicable`, das Ziel führt kein freischaltbares Feld“ und „Abgewiesener Wert: `notApplicable` …“ sind entfernt. Neu: erster Fall „ein abgewiesener Wert kommt im Fall nicht vor“; zweiter Fall „Die Vorgabe nennt kein freigeschaltetes Feld (`emailVerified` bleibt ungenannt); dessen Nichtschreiben prüft der Fall nicht“, Tag `@spec TGT-CT-12 zweiter Fall, ohne das freigeschaltete Feld`. Gegen `SPEC-450` Nr. 10 gelesen: Der zweite Fall verlangt Abweisung des ersten Entzugs, Übergehen der neuen Zuordnung und des Aktivierens, das Feld ungeschrieben; der Rumpf prüft die ersten beiden Teile (`failure` `INSUFFICIENT_RIGHTS`, allein beide Entzüge in den Aufrufen), den Teil „Feld“ nicht, und der Kommentar sagt das. Die Kommentare widersprechen der Festlegung nicht mehr (V-5 zum Tag selbst) |
| F-3 (zwei Kennungen in einer Tag-Zeile) | behoben: `@spec SPEC-220 Nr. 4 mehr als ein Benutzer ist mehrdeutig`; die Abweichung zu `SPEC-450` Nr. 5 steht als Prosa im KDoc („Der Fall erwartet `failure` AMBIGUOUS; `SPEC-450` Nr. 5 verlangt … kein `failure`“), nicht als Tag |
| F-8 (`SourcePortTypesTest`) | behoben: `SPEC-356 Nr. 3 e)` am Fall `SourceConfigurationContent` entfernt (der Fall prüft `null` für nicht genannte Felder, keine Voreinstellung; Tags jetzt `SPEC-366 Nr. 10 a)` und `SPEC-356 Nr. 1 b)`); der Begleitkommentar sagt „`tenantId` und `sourceId` sind Felder von `SourceConfiguration`, die `content` im Fall nicht trägt“, ohne die zu weite Aussage über Nr. 1 b) |
| F-9 (`KeycloakTargetVergleichTest`, Tag `SPEC-452`) | behoben: `@spec SPEC-452 Nr. 2 e)` am Fall „Pfad einer Gruppe“ und am Fall „Art und Client“ |

## Tags gegen Wortlaut (Stichprobe)

**Gelesen: 37 Fälle, davon 33 ohne Vorbehalt tragend, 4 knapp oder teilweise, 0 nicht tragend.** Gewählt nach
`random.seed(424)` über die 148 getaggten Fälle der drei Module (ohne die fünf Fälle, die der Review ausdrücklich
las, Abweichungen 1 bis 4 und 6): 20 zufällig; dazu 12 gezielt (die vier Fälle zu `TGT-CT-12`; F-3 und F-8 und F-9
nach der Nacharbeit; alle Fälle mit drei und mehr Tag-Zeilen; ein Pfad-Fall) und 5 Fälle mit zwei Tags aus
`KeycloakTargetTest` (Lesart von „alle Fälle mit mehreren Tags“: Fälle mit zwei Tag-Zeilen gibt es rund 60; ich habe die
mit drei und mehr vollständig und fünf mit zwei gelesen, nicht alle). Je Fall: Name, KDoc, Rumpf gegen den Wortlaut in
`spec/specification.md` bzw. `spec/lastenheft.md`; die Stellennummer jedes Tags habe ich gegen die Spezifikation
geöffnet.

| Klasse | Fälle | Festlegung (Wortlaut gelesen) | Urteil |
|---|---|---|---|
| `KeycloakTargetKindsTest` `TGT-CT-12` | vier (nicht vorhandene Definition, fehlende Fähigkeit, Timeout, zweiter Fall) | `SPEC-450` Nr. 10 `TGT-CT-12`; `SPEC-220` Nr. 5 b) (Art unbekannt: Entzüge gehen, die Zuordnung nie, Lesen danach `MAPPING_VIOLATION`) | trägt, 3; der zweite Fall teilweise (Tag nennt die Auslassung des Felds, Matrix zählt ihn trotzdem für „zweiter Fall“), V-5 |
| `KeycloakTargetKindsTest` übrige | „Gruppe oder Client-Rolle, die das Ziel nicht führt“ (drei Tags: `SPEC-135` 404 auf Rolle oder Gruppe, `SPEC-220` Nr. 2, [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)); „genannter Client, den das Ziel nicht führt“ (`SPEC-220` Nr. 10 b)); „Abweisung zuerst, Entzug mit unbekanntem Ausgang danach“ (`SPEC-137` Nr. 11 c) (3)); `TGT-CT-14` erster Fall; Gruppe nach Pfad zweimal (`SPEC-452` Nr. 3) | `SPEC-135` Tabelle (404, `TARGET_DEFINITION_MISSING`, nicht angelegt, nicht zugeordnet); `SPEC-220` Nr. 2 und Nr. 10 b); `SPEC-137` Nr. 11 c) (3) „der erste Fehler, der nicht dauerhaft war, sonst die erste Abweisung“; `TGT-CT-14` erster Fall | trägt, 5; die Pfad-Fälle tragen knapp: Nr. 3 nennt `GROUP` mit dem Pfad als `name`, die Gleichheit regelt Nr. 2 e) (V-6) |
| `KeycloakTargetTest` | „zwei Benutzer … mehrdeutig“ (`SPEC-220` Nr. 4); „verlangte Rolle, die das Ziel nicht führt“ (drei Tags); „lesender 5xx und 429 … 403 dauerhaft“ (`SPEC-135`, [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)); „schreibender 5xx unbekannter Ausgang, 409 `ALREADY_PRESENT`“ (`SPEC-135`, `SPEC-450` Nr. 6 a)); „Anlage meldet die Kennung vor dem nächsten Aufruf, Entzüge vor neuen Zuordnungen“ (`SPEC-450` Nr. 6 c) und f)); „bei DISABLED deaktiviert zuerst“ (`SPEC-220` Nr. 5, `SPEC-450` Nr. 6 f)); „ohne Anmeldung ist das Deaktivieren nicht abgewiesen“ (`SPEC-137` Nr. 11 d), `SPEC-135` 401); „Entzug der Rollen mit 403“ (`SPEC-137` Nr. 11 e), `SPEC-220` Nr. 5 a)); „Zeitgrenze je Aufruf folgt TargetTimeouts, auch beim Token“ (`SPEC-163`, `SPEC-135`) | `SPEC-220` Nr. 4 (mehr als ein Benutzer: `MATCH_AMBIGUOUS`), Nr. 5 a), Nr. 5; `SPEC-135` Tabelle; `SPEC-137` Nr. 11 d), e); `SPEC-450` Nr. 6 a), c), f); `SPEC-163` (`TARGET_REQUEST_TIMEOUT`, Budget je Aufruf) | trägt, 9; der Fall „zwei Benutzer“ trägt `SPEC-220` Nr. 4 mittelbar (der Fall prüft die Fehlerklasse des Lesens, die Festlegung nennt den Ausgang des Auftrags) und sagt die Abweichung zu `SPEC-450` Nr. 5 als Prosa (Review F-2, Abweichung 1) |
| `KeycloakTargetRejectedTest` | „Lesen führt bei ASSIGN und REVOKE den `grant`, bei ACTIVATE keinen“ (`SPEC-450` Nr. 5); „abgewiesener REVOKE ohne `grant`, ganze Liste null“ (`SPEC-450` Nr. 2 h), `TGT-CT-14` sechster Fall) | `SPEC-450` Nr. 5 (`grant` Pflicht bei `ASSIGN` und `REVOKE`, fehlt sonst); Nr. 2 h) („ein Ziel, das bei einem `REVOKE` kein `grant` nennt, liefert null“) | trägt, 2 |
| `KeycloakTargetRevocationTest` | OCSP-Rückruf, Sperrliste statt ausgefallenem OCSP, Blatt ohne Verteilpunkt, Statusdienste ohne Antwort, Statusdienst über der Frist, `OFF` mit abgelaufenem Zertifikat | `SPEC-267` Nr. 7 a) („gestapelte OCSP-Antwort, sonst OCSP, sonst die Sperrliste“; Status nicht ermittelbar: `TRANSPORT_NOT_SECURED`); `SPEC-293` (`OFF`: Rückrufstatus nicht geprüft, die übrige Prüfung gilt unverändert) | trägt, 6 |
| `KeycloakTargetOwnershipTest` | „Lesen meldet das Kennzeichen“ (`SPEC-365` Nr. 3 c)); „jede Anlage wählt ein anderes Kennzeichen“ (`SPEC-365` Nr. 3 c) Zufallswert) | `SPEC-365` Nr. 3 c) („Zufallswert (mindestens 128 Bit) … vor dem ersten Senden am Paar“; „Zeigt das Lesen … das Kennzeichen“) | trägt, 1; „anderes Kennzeichen“ knapp: Verschiedenheit zweier Werte ist notwendig, nicht hinreichend für „Zufallswert“ (V-5) |
| `FieldKeyTest` | türkische Locale; Fehlen einer Eigenschaft im `selector`; dotloses `i` und Kelvin-Zeichen; `ß` gleicht `SS` nicht | `SPEC-509` Nr. 1 b) („türkisch ändert nichts“, `ı` gleicht `i`, `K` gleicht `k`, `ß` gleicht `SS` nicht), Nr. 1 c) („kein Eintrag mit dem Namen des anderen, kein Unterschied“) | trägt, 4 |
| `SourcePortTypesTest` | `Zustaende, Arten und Gruende` (`SPEC-356` Nr. 1, `SPEC-359` Nr. 1, `SPEC-362` Nr. 1); `Mengen des Berichts` (`SPEC-360` Nr. 4, `SPEC-359` Nr. 6 und Nr. 10 a)); `HeldValue und SourceBlockView` (`SPEC-360` Nr. 6 a), `SPEC-366` Nr. 10, `SPEC-362` Nr. 4 d)); `SourceReportView` (`SPEC-366`/`SPEC-359` Nr. 10); `SourceConfigurationContent` (F-8) | die Aufzählungen und Felder in `SPEC-356` Nr. 1, `SPEC-359` Nr. 1/6/10, `SPEC-360` Nr. 4 und 6 a), `SPEC-362` Nr. 1 und 4 d), `SPEC-366` Nr. 10 | trägt, 5 |
| `KeycloakTargetVergleichTest` | „Pfad einer Gruppe gilt genau“ (`SPEC-452` Nr. 2 e)) | `SPEC-452` Nr. 2 e): „nach den Vergleichsregeln des Ziels (`SPEC-138` Nr. 7)“; der Tag sagt, dass die Festlegung die Schreibweise nicht festlegt | trägt (F-9 behoben) |

**Zu den sieben Abweichungen (Fall gegen Festlegung, im Review-Report):** Ich habe jede gegen den Wortlaut gelesen.
(1) `SPEC-450` Nr. 5 steht wörtlich so: „`readState` meldet mehr als einen Treffer nie als `failure`“; der Fall erwartet
`failure` `AMBIGUOUS`; Lesart B („Festlegung gilt für das Double“) trägt der Wortlaut „nie“ nicht, wie der Report
sagt. (2) `SPEC-220` Nr. 6 a): Positivliste ohne Standard-Rolle gibt `PRIVILEGE_EXCEEDED`, mit ihr `MAPPING_VIOLATION`;
der Fall `auch außerhalb der Positivliste` erwartet `MAPPING_VIOLATION`; die Tags nennen es („ohne den Code
`PRIVILEGE_EXCEEDED` der Festlegung“). (3) `SPEC-365` Nr. 3 c) nennt `CONNECTOR_CONFIGURATION_INVALID` für eine
Abbildung ohne den Nachweis oder mit unzulässigem Feld; zum `apply` sagt der Satz nichts; Wortlaut und beide Lesarten
stimmen. (4) `SPEC-220` Nr. 1 a): `checkMapping` am Feld `scope`, Vorlegen und Freigeben
`CONNECTOR_CONFIGURATION_INVALID`,
keine Verbindung; der Fall prüft `readState` mit `MAPPING_VIOLATION` und `tokens == 0`; stimmt. (5) `SPEC-450` Nr. 10
`TGT-CT-12`: „`keycloak` führt mit `emailVerified` ein freischaltbares Feld“ und „führt den dritten bis achten Fall also
`notApplicable` allein aus einer der Eigenschaften dieses Satzes, nicht aus einem fehlenden Feld“; Wortlaut stimmt,
die Kommentare der Abweichung sind behoben. (6) `SPEC-138` Nr. 7: „soweit der Standard der Familie es vorsieht“, für
Keycloak nennt `SPEC-220` Nr. 3 nur den Benutzernamen; stimmt. (7) `SPEC-450` Nr. 10: `TGT-CT-01` bis `TGT-CT-15`;
`expectedFixtures` führt `1, 2, 3, 4, 5, 6, 11, 12, 14` (neun); stimmt. **Der Report fällt keine Entscheidung**: Er
nennt je Abweichung Lesarten und einen Träger-Vorschlag („Folge-Slice“, „Spec-Klarstellung“), ohne zu wählen; die
Zuordnung zum Folge-Slice ist eine Empfehlung an den Planner. Eine Einschränkung: Für Abweichung 6 sagt der Report, die
Tags nennten die Abweichung im Freitext. Das gilt für „Art und Client, ohne die Schreibweise des Clients“ und für „die
Schreibweise legt die Festlegung nicht fest“, nicht für den Tag am Fall „Rollennamen gelten ohne Groß-Kleinschreibung“:
„Groß-/Kleinschreibung von Rollennamen, soweit das Ziel sie vorsieht“ zeigt nicht, dass die Festlegung für Keycloak nur
den Benutzernamen nennt (V-4).

## Falsche Tags — Mutationsprobe

Nicht gefahren, wie beauftragt: Das Werkzeug erkennt Form und Existenz der Kennung, nicht ob der Fall sie prüft
([ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6, im Verifikations-Report von
slice-423 mit drei von drei Mutationen belegt). Das Urteil trägt allein die Stichprobe oben.

## Rückführung von `main` (`git merge-tree --write-tree HEAD main`)

Gegen `main` (`0cd436d17`, die Basis): konfliktfrei; der Zweig geht als Fast-Forward-fähiger Merge. Erwartete Konflikte
**nach** dem Merge von slice-334 (Zweig auf `d5071dac2`, vor slice-411 und slice-423 auf `main`), simuliert mit
`git merge-tree --write-tree --name-only slice-424 slice-334`: Inhaltskonflikt in `docs/developer/spec-abdeckung.md`
(beide Seiten schreiben die Matrix; wird neu erzeugt, nie von Hand) und in `spec/specification.md` (kommt aus dem
Basisunterschied von slice-334 gegen `main`, nicht aus diesem Slice). Beide Zweige ändern
`stempel/test-referenzanwendung-jdk21`,
`….abdeckung` und `…-jdk25`; `git merge-tree` mischt sie ohne Konflikt, der Merge-Treiber behält die eigene Seite, die
Stempel sind danach ungültig und werden von `make test` neu geschrieben. Aus diesem Slice ebenso ungültig, sobald ein
Eingang von `main` hineinwirkt: `test-open-iam-access`, `-api`, `-connector-keycloak`, `-identity`, `-provisioning`,
`-testing` und `integration-open-iam-connector-keycloak-jdk21`, falls slice-334 Projekte im Klassenpfad dieser Einheiten
ändert; das habe ich nicht gerechnet. `wave-004-kern.md` und `wave-011-testabdeckung.md` sind in dieser Simulation
**keine** Konflikte (dieser Slice ändert beide Dateien nicht; die beiden Pläne ändern sie an verschiedenen Stellen).

---

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | DoD Punkt 1 ist für `JavaCallersTest.java` (31 Fälle, zählt zu den 14 Dateien von §1) weder erfüllt noch als Ausnahme geführt: Die Klasse trägt `JAV-01` (`SPEC-104`), `SPEC-441` Nr. 10 b) und `SPEC-181` allein im KDoc; die Fälle `keinPortTraegtMehrAlsElfOperationen` und `sourcePortBestehtAusDreiTeilenOhneEigeneOperation` prüfen sie; das Werkzeug liest `.java`. Die DoD kennt zwei Ausnahme-Klassen („Kennung ohne Prüfung“, „Fall ohne Kennung“); diese Datei fällt in keine. Der Review führt sie als F-5 (LOW, „Plan nennt die Datei nicht“): §1 nennt sie über die Zahl 14 sehr wohl (7 Keycloak-Dateien, 2 in `open-iam-api` ohne die Java-Datei, 4 in `open-iam-testing`, plus `JavaCallersTest`). Ob die Datei in diesem Slice getaggt wird oder die DoD um eine dritte Ausnahme (Folge-Slice) erweitert wird, entscheidet der Planner | Plan §1 und §2 Punkt 1; [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | `iam/ports/open-iam-api/src/test/java/io/github/pt9912/openiam/iam/api/JavaCallersTest.java` · KDoc „Fall {@code JAV-01} (SPEC-104)“ | ja — `git grep -n "@spec" -- <Datei>` ist leer | DoD-Zusage ohne Träger (Gegenstand ohne Tag und ohne passende Ausnahme) |
| V-2 | LOW | §7 des Plans trägt noch die Vorlage. Die Liste der Kennungen, die aus Kommentaren ohne Tag entfielen (Review F-4), steht nirgends. Gegen den Diff gezählt: entfallen sind [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) (`SourcePortTypesTest`) und im Kommentar `expectedFixtures` von `ContractGateTest` `SPEC-304`, `SPEC-450`, `SPEC-500`, `SPEC-501`. `REF-CT-01` und `SRC-CT-03`, die der Review nennt, stehen unverändert als Code-Literale in `ContractGateTest` (`"REF-CT-01"`, `"OWN-ADAPTER-06 SRC-CT-03"`), und `Vertragsprobe.kt` verliert keine Kennung; sie gehören nicht in die Liste. Dazu `JavaCallersTest.java` (V-1) und je Datei die Zahl der Fälle ohne Kennung (Revocation vier; `FieldKeyTest` `equals` einer; `ViolationTests.kt` 45 Fälle mit Kennung im Namen, nicht im Kommentar) | Plan §2 Punkt 1; §1 dritter Ausschluss | `docs/plan/planning/in-progress/slice-424-…md` · §7 | ja — Lesen von §7, `git diff` auf die Kennungen | DoD-Ausnahme ohne Eintrag (Auflage an die Closure) |
| V-3 | LOW | `make gates` ist weder im Plan noch im Review belegt; ich habe es nicht gefahren (Auftrag). Gefahren und grün sind die Gates, die ein Kommentar berühren kann (`make stempel-check`, `make umzugsbilanz`, `make solid-check`, `make spec-abdeckung`). Der Stempel `integration-open-iam-connector-keycloak-jdk21` ist gegen den Eingang gültig (`make stempel-check`); dass sein `PASS` aus einem Lauf stammt (`AGENTS.md` §3.8), belegt allein `make integration-test` mit Docker, das die Closure fährt | Plan §2 Punkt 3; `AGENTS.md` §3.8 | wie oben | nein — `make gates` und `make integration-test` auf dem Stand, der nach `main` geht | Gate-Beleg steht aus (an der Closure) |
| V-4 | LOW | Der Tag am Fall `Rollennamen gelten ohne Groß-Kleinschreibung, in beiden Arten` (`KeycloakTargetVergleichTest`) lautet `SPEC-138 Nr. 7 Groß-/Kleinschreibung von Rollennamen, soweit das Ziel sie vorsieht`; er zeigt die Abweichung 6 nicht, anders als seine zwei Geschwister („ohne die Schreibweise des Clients“, „die Schreibweise legt die Festlegung nicht fest“). Der Review sagt, die Tags (2) bis (4) und (6) nennten die Abweichung im Freitext; für diesen Fall trifft das nicht zu: Wer den Tag liest, erfährt nicht, dass `SPEC-220` Nr. 3 für Keycloak nur den Benutzernamen nennt und der Fall damit Ist ohne Festlegung schreibt. Gleiche Klasse wie F-2 im Review („Fall schreibt Ist fest, wo die Festlegung schweigt“); die Nacharbeit hat F-2 nicht angefasst (Abweichungen 1 bis 4, 6 gehören Folge-Slices), diesen dritten Fall des Musters hat sie nicht erfasst | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5; Review F-2 | `KeycloakTargetVergleichTest.kt` · `@spec SPEC-138 Nr. 7 Groß-/Kleinschreibung von Rollennamen` | ja — Tag gegen `SPEC-138` Nr. 7 und `SPEC-220` Nr. 3 lesen | Fall schreibt Ist fest, wo die Festlegung schweigt (Tag zeigt es nicht) |
| V-5 | INFO | Drei Tags tragen knapp. (a) `@spec TGT-CT-12 zweiter Fall, …` zählt in der Matrix für den ganzen zweiten Fall, obwohl der Teil „Feld ungeschrieben“ nicht geprüft ist; der Kommentar sagt es, die Matrix nicht (Grenze 1 von [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)). (b) `jede Anlage wählt ein anderes Kennzeichen` (`SPEC-365` Nr. 3 c) Zufallswert): Verschiedenheit zweier Werte ist keine Zufälligkeit von 128 Bit; den Teil „128 Bit“ prüft ein Nachbarfall. (c) Der Tag am Fall `Realm master ist kein Ziel` lautet „kein Ziel und keine Verbindung, ohne den Code MAPPING_VIOLATION“; gemeint ist, dass die Festlegung den Code nicht nennt, der Fall ihn aber erwartet; der Satz lässt sich auch gegenteilig lesen (anders als „ohne den Code `PRIVILEGE_EXCEEDED` der Festlegung“ beim Standard-Rollen-Fall) | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5, Grenze 1 | `KeycloakTargetKindsTest.kt`, `KeycloakTargetOwnershipTest.kt`, `KeycloakTargetTest.kt` | ja | Tag trägt nur mittelbar / Tag mehrdeutig formuliert |
| V-6 | INFO | Dieselbe Gleichheit nach Pfad trägt zwei Stellennummern: `SPEC-452` Nr. 3 an den beiden Pfad-Fällen in `KeycloakTargetKindsTest` („Gruppe nach Pfad“, „der Gruppenpfad gilt genau …“), `SPEC-452` Nr. 2 e) am Fall „der Pfad einer Gruppe gilt genau“ in `KeycloakTargetVergleichTest` (F-9). Nr. 3 nennt `GROUP` mit dem Pfad als `name`; wer die Gleichheit regelt, ist Nr. 2 e) (mit `SPEC-138` Nr. 7). Der Review hat die Kinds-Fälle als in Ordnung gelesen; gleiche Klasse wie F-9 („Tag nennt falschen Absatz“), hier in der Nachbardatei. Kein Eingriff verlangt (Nr. 3 trägt „Art und Name der Zuordnung“) | `SPEC-452` Nr. 2 e) und Nr. 3 | `KeycloakTargetKindsTest.kt`, Zeilen der beiden Pfad-Fälle | ja | Tag nennt falschen Absatz (Randlage) |
| V-7 | INFO | Der Tag in `iam/testing/open-iam-testing/verbraucher/src/test/kotlin/beispiel/Vertragsprobe.kt` zählt nichts: Das Projekt `verbraucher` hat keine Zeile in der Herkunft; `make spec-abdeckung` nennt es als Hinweis in jedem Lauf (Review F-7). Eine Entscheidung für den Planner, nicht für diesen Slice | `harness/sensors/spec-abdeckung.md` | Ausgabe von `make spec-abdeckung` | ja — Lauf | Tag ohne Wirkung |
| V-8 | INFO | Rückführung (siehe oben): jetzt konfliktfrei; nach slice-334 entstehen Konflikte in der Matrix (neu erzeugen) und gemischte, ungültige Stempel von `test-referenzanwendung-*`; `make spec-abdeckung` und `make gates` nach dem Merge. Die DoD Punkt 2 („nach dem letzten Merge von `main`“) gilt erst danach | Plan §2 Punkt 2, §6 dritter Punkt | `docs/developer/spec-abdeckung.md`, `stempel/` | ja — `git merge-tree` | Rückführung nach Basiswechsel |
| V-9 | INFO | Der Review-Report nennt als Kosten „zwei Einheiten als Stichprobe, 20 übernommen“ (F-11); mein Lauf nennt 46 von 48 übernommen und zwei als Stichprobe (anderer Stand des Arbeitsbaums, andere Rotation). Die Zahl der geänderten Einheiten (14 von 48 Test-Einheiten und eine Integrationseinheit) stimmt mit dem Beleg des Implementers überein | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) | `stempel/` im Diff | ja | — |

Keine Befunde der Klassen „Kommentar widerspricht der Festlegung“ und „Tag-Form (zwei Kennungen in einer Zeile)“
in den 37 gelesenen Fällen nach der Nacharbeit. **Klasse, die wiederkehrt:** „Fall schreibt Ist fest, wo die
Festlegung schweigt oder anders sagt“ (Review F-2 mit fünf Fällen; hier V-4 als sechster Fall des Musters, dessen Tag
die Abweichung nicht zeigt). Vorschlag zur Abdeckung statt Einzelkorrektur: Beim Folge-Slice zu den Abweichungen 1 bis
4, 6 und 7 alle `@spec`-Tags der Keycloak-Datei `KeycloakTargetVergleichTest` und die Fälle mit „ohne den Code …“ im
Freitext in einem Zug durchsehen; das ist keine Nachverifikation dieses Slice und blockiert nichts.

**Offene Punkte aus dem Review (nennen, nicht lösen):** F-2 mit den Abweichungen 1 bis 4, 6 und 7 (Träger-Kandidaten für
Folge-Slices des Planners), F-5 (jetzt V-1), F-6 (Rand von `tools/repo/spec-abdeckung.sh` bei eingerückten Tabellen,
`OWN-ADAPTER-06`), F-7 (V-7), F-10 (`ContractGateTest.expectedFixtures` gegen neun von fünfzehn Fällen). F-4 gehört
nach V-2 in §7.

**Vorschläge für den Lerneintrag der Closure-Notiz (nicht gesetzt):** (1) Ein Tag mit Freitext, der die
Abweichung zeigt, ist ehrlich, aber nicht einheitlich: die Tags der Abweichungen 2 bis 4 und zwei der drei Tags der
Abweichung 6 tragen sie ausgeschrieben, der dritte nicht (V-4). (2) Eine
Datei, die das Werkzeug liest, aber der Plan mit keiner DoD-Ausnahme führt, fällt in der Zählung auf; die Zahl in §1
(„14 Testdateien“) hätte sie benannt. (3) Die Liste „entfallene Kennungen“ prüft sich gegen den Diff, nicht gegen den
Eindruck (V-2: zwei der sieben Kennungen des Reviews stehen im Code weiter).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (V-1) |
| LOW | 3 (V-2, V-3, V-4) |
| INFO | 5 (V-5, V-6, V-7, V-8, V-9) |

## Verdikt

**Konform mit Auflagen.** Der Diff tut, was der Plan nennt, und nicht mehr: Nur Kommentare (13 von 13 Dateien gleich
ohne Kommentare, 2229 gegen 2229 Fälle, `make umzugsbilanz` 0 Befunde), `make spec-abdeckung` Exit 0 ohne Befund und mit
unveränderter Matrix, `make stempel-check`, `make solid-check` grün, kein E2E-Auslöser, keine Datei außerhalb von
`src/test`, `stempel/` und `docs/`. Die vier nachgearbeiteten Befunde (F-1, F-3, F-8, F-9) sind im Kopf behoben. Von 37
gelesenen Fällen trägt keiner nicht; vier tragen knapp oder teilweise. Offen sind die Punkte, die an der Closure
entstehen (§7, Notiz, Register, `make gates`, Integrationslauf) und eine Lücke an der DoD, die der Planner
schließt (V-1).

Auflagen (in dieser Reihenfolge, vor dem Merge nach `main`): (1) Der Planner entscheidet über `JavaCallersTest.java`
(V-1): taggen in diesem Slice, oder die DoD um eine dritte Ausnahme erweitern und die Datei mit Grund in §7 führen;
(2) §7 mit der Liste aus V-2 füllen (Zahlen je Datei, entfallene Kennungen), Closure-Notiz und Register; (3) V-4 am
Tag zu den Rollennamen auf den Freitext der Geschwister bringen, wenn der Planner es in diesem Slice will (ein
Kommentar, kein Code); (4) `make gates` und `make integration-test` auf dem Stand, der nach `main` geht, Stempel und
Matrix nicht von Hand, nach dem Merge von slice-334 neu erzeugen (V-8).

Der Report ist ein Lauf-Beleg (dieser Diff, dieser Stand, dieses Modell, dieses Verdikt) und ersetzt weder die
Validierung gegen den Bedarf noch den Review. Es folgt keine Nachschau dieses Verifiers.
