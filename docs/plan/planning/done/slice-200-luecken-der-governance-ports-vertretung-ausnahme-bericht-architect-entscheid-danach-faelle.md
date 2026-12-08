# Slice slice-200: Lücken der Governance-Ports (Vertretung, Ausnahme, Bericht) – Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung);
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod);
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-412` · `SPEC-311` · `SPEC-313` · `SPEC-126` · `SPEC-288` · `SPEC-299` · `SPEC-314` ·
`SPEC-367`

**Verantwortlich:** Codex (Zweig `slice-200`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-194` bei `DeputyPort`, `SodExceptionPort` und `AccessReportPort` als „Architect-Frage,
Träger offen“ führte, stehen — soweit sie Lücken sind — in der Spezifikation fest, und Fälle, Doubles und Teil-Vermerke
in `open-iam-testing` folgen ihr, soweit die Festlegung am Port sichtbar ist. Der Architect entscheidet je Lücke, das
Lastenheft zuerst
([LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wo es schweigt, schärft die
Spezifikation und kennzeichnet die Lesart. Die Fragen 1 bis 11 folgen der Nummerierung in §3 „Architect-Fragen“ von
`slice-194`. Die Liste führt die zugehörigen Festlegungen und offenen Punkte.

1. Code der Abweisung von `appoint` bei unbekannter vertretener oder vertretender Identität (`SPEC-412` Nr. 3 verweist
   auf `SPEC-126`, das den Code von der Leseberechtigung des Typs abhängig macht); `DEP-SC-03` prüft die Abweisung ohne
   Code.
2. Wer `list(identityId)` einer fremden Identität ohne `deputy.read` ruft (`SPEC-412` Nr. 7 „anderen allein mit
   `deputy.read`“): Abweisung oder Seite mit allein den eigenen Vertretungen; `DEP-SC-08` hält allein fest, dass nichts
   Fremdes erscheint.
3. Code von `end` bei falscher `expectedVersion` und bei unbekannter Kennung mit `deputy.end` (`SPEC-412` Nr. 4 a) nennt
   beides nicht); die Szenarien prüfen die Abweisung ohne Code. Ohne `deputy.end` ist eine unbekannte Kennung
   `ACCESS_DENIED` (`SPEC-126`, Berechtigung vor Existenz).
4. Beginn und Schritt von `version` einer Vertretung und einer Ausnahme (`SPEC-412` Nr. 1, `SPEC-311` Nr. 4); die
   Szenarien prüfen allein, dass `end` sie erhöht.
5. Ob `validFrom` in der Vergangenheit zulässig ist (`SPEC-412` Nr. 3 b) fordert `validTo` nach `validFrom` und nach
   `now`, nennt keine Grenze für `validFrom`); kein Szenario nennt `validFrom` vor `now`.
6. Wie ein Aufrufer die Systemrolle `security-officer` ausweist (`SPEC-311` Nr. 4 a), `SPEC-314` Nr. 2): Der Kontext
   trägt allein `permissions`; `SOD-SC-02` prüft die Berechtigung, nicht die Zuteilung allein an die Systemrolle.
7. Form der Mittel des Aufrufers für Governance (`SPEC-299` Nr. 2 d)): `GovernanceFixture` ist Bau-Setzung von
   `slice-194` (Vorgesetzte, Zuweisungen, Regeln mit Paketversion); Verwandtschaft mit Frage 1 von `slice-178` und
   Lücke 5 von `slice-183`.
8. `identityId` einer Meldung, wenn die Person mehrere Identitäten der Art `PERSON` trägt (`SPEC-311` Nr. 6: „Identität
   der Person“); `SOD-SC-05` baut den Konflikt mit einer Identität `PERSON` und ihrer Dienstidentität. Verwandt:
   `IdentitySeed.person` führt zwei Identitäten der Art `PERSON` zu einer Person (der Aufbau von `slice-178`:
   `sameAsProposer`, `sameAsApprover`), `SPEC-348` Nr. 5 nennt als Person einer `PERSON`-Identität sie selbst;
   `SOD-SC-01` zählt `sameAsApprover` zu `identityIds`.
9. Offen ist die Ordnung der Werte von `kind` im Bericht über beide Arten (`SPEC-313` Nr. 5). `RPT-SC-06` prüft die
   Ordnung je Art. `SPEC-288` bestimmt für Berichtsseiten `limit` als 100 ohne Angabe und 1000 als Obergrenze.
10. `origin` und `version` eines Zugriffs ohne Datensatz und die Herkunft eines Zugriffs aus `AccessFixture.grant`
    (`SPEC-424` Nr. 1 c): ein vor dem Angebot entstandener Zugriff hat keinen Datensatz, `SPEC-313` Nr. 2 sagt
    `PREEXISTING` ohne `version`); die Szenarien lesen `origin` allein bei der Zuweisung.
11. `SPEC-313` Nr. 1 legt für `byIdentity` und `byRole` die Leseberechtigung `access.report.read` fest. Mit diesem
    Recht liefert eine in diesem Mandanten unbekannte Kennung `OBJECT_NOT_FOUND`, auch wenn ein anderer Mandant sie
    führt. `RPT-SC-04` prüft diesen Code. Bei fehlendem `access.report.read` gilt vorher `ACCESS_DENIED`.
12. `SPEC-367` trägt eine Überschrift für Quellen und Bestandsaufnahme (`e47df09f`). Bezug ist Befund V-7 der
    [Verifikation von slice-197](../../../reviews/2026-12-04-slice-197-verifikation.md).

**Vorprüfung gegen die Spezifikation** (Lesung des Planners, keine Entscheidung; der Architect bestätigt oder
verwirft die Lesart in seinem Entscheid, eine bestätigte Lesart ist keine Lücke mehr und bleibt ein Fall):

- Als gelesen vorgeschlagen: Frage 1 (`SPEC-412` Nr. 3 führt die Existenz beider Identitäten über `SPEC-126`; der Code
  folgt der Leseberechtigung des Aufrufers für den Typ, `ACCESS_DENIED` ohne sie, `OBJECT_NOT_FOUND` mit
  uneingeschränkter), der erste Teil von Frage 3 (unbekannte Kennung, `SPEC-126`; der Plan von `slice-194` nennt es
  selbst), Frage 6 (die Zuteilung an `security-officer` ist Sache der Policy, `SPEC-311` Nr. 4 a) mit `SPEC-202`
  Nr. 12; am Port ist allein `permissions` sichtbar, offen bleibt die Form des Aufbaus, siehe Frage 7), Frage 8
  (`SPEC-348` Nr. 5: Die Person einer Identität der Art `PERSON` ist sie selbst; zwei Identitäten dieser Art sind nie
  dieselbe Person, die Frage betrifft den Aufbau `IdentitySeed.person`, nicht den Vertrag), Frage 10 (`SPEC-313`
  Nr. 2: `PREEXISTING` steht für eine Beziehung ohne Datensatz, ohne `version`; ob `AccessFixture.grant` einen Zugriff
  vor dem Angebot anlegt, ist Sache des Aufbaus).
- Für den Seitenumfang von Frage 9 und die Existenz- und Leseberechtigungsprüfung von Frage 11 gilt die Festlegung
  aus `SPEC-288`, `SPEC-313` Nr. 1 und 5 und `SPEC-314` Nr. 8 e).
- Lücken: Frage 2 (der Wortlaut „anderen allein mit `deputy.read`“ trifft Abweisung und Seite mit eigenen
  Vertretungen gleichermaßen), der zweite Teil von Frage 3 (Code bei falscher `expectedVersion`; `SPEC-412` Nr. 4 a)
  nennt nur `DEPUTYSHIP_STATE_INVALID`), Frage 4 (kein Beginn, kein Schritt), Frage 5 (keine Grenze für `validFrom`)
  und Frage 9 (Ordnung der Werte von `kind`; `SPEC-313` Nr. 5 nennt die Schlüsselfolge `identityId`, `kind`, `roleId`
  bzw. `offerId`, `assignmentId`, `RPT-SC-06` prüft allein `identityId`, `assignmentId`: der Abgleich mit der Folge
  gehört in den Entscheid).
- Frage 7 trägt dieser Slice nicht (siehe unten).

**Abgleich mit benachbarten Slices:** Für Versionen behandelt Frage 4 die Vertretung und Ausnahme, Frage 7 von
`slice-197` die Zuweisung und den Zugriff. Bei falscher `expectedVersion` betrifft der zweite Teil von Frage 3
das Beenden einer Vertretung, Frage 3 von `slice-197` die Rollen- und Zugriffs-Ports. Für `limit` gilt `SPEC-288`
in beiden Bereichen. Frage 7 verbindet den Aufbau mit Frage 1 von `slice-197` und Lücke 5 von `slice-183`.
`GovernanceFixture` folgt der dortigen Festlegung. `slice-199` baut `AccessRequestPort` und `RecertificationPort`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Frage 7 (Form der Mittel des Aufrufers) — `slice-183` Lücke 5 und `slice-197` Frage 1 tragen den Entscheid; ein
  Gegenstand hat einen Träger.
- Die Szenarien, die `slice-194` gebaut hat — sie bleiben; dieser Slice trägt nur, was dort mangels Festlegung als
  Teil-Vermerk steht.
- Die Szenarien von `AccessRequestPort` und `RecertificationPort` — `slice-199`.
- Zeitsteuerung, Lebenszyklus und Wechsel der Vorgesetzten für Vertretung und Ausnahme, Audit, Ereignisse, Meldung nach
  Ablauf (`slice-194` §3 „Zu den gebauten Ports“) — der Folge-Slice, den die Closure von `slice-194` anlegt; hier
  keine Lücke der Spezifikation, sondern fehlende Szenarien.
- Die Umsetzung der Ports in `open-iam-governance` und Fehlercodes, die `ErrorCode` nicht führt (`DEPUTYSHIP_INVALID`,
  `DEPUTYSHIP_CONFLICT`, `DEPUTYSHIP_STATE_INVALID`, `SELF_APPOINTMENT_REJECTED`, `SOD_EXCEPTION_INVALID`) —
  `wave-005-iam`; ein Fall nennt nur Codes, die `ErrorCode` führt.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung, nicht Teil dieses Slice.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen; die vier Klassen sind ein Suchraster, keine
Ausfüll-Liste. Suchreihenfolge: Was übernimmt ein **Folge-Slice** (mit
Kennung — und die Kennung muss den Punkt auch annehmen)? Was bleibt als
**Bestand** bewusst stehen (mit Begründung)? Was wäre ein **anderer Vorgang**?
Welche **Schicht** rührt der Slice nicht an?

Was hier steht, ist die Grenze, an der ein wachsender Slice sich messen lässt:
Wer später etwas mitnimmt, das hier ausgeschlossen war, hat den Plan
**geändert**, nicht nur ergänzt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Fragen 1 bis 6 und 8 bis 11 aus §1 sind entschieden — als Festlegung in `SPEC-412`, `SPEC-311`, `SPEC-313`,
      `SPEC-314` und `SPEC-288` oder als bestätigte Lesart (Architect, Lastenheft zuerst, mit Lesart-Kennzeichnung je
      Lücke); eine Lücke, die der Architect hinter den Port legt, steht mit dieser Angabe in §7. Frage 7 trägt
      `slice-183`. Dazu Punkt 12: Die doppelte Überschrift `### SPEC-367` ist behoben.
- [x] Je Festlegung, die am Port sichtbar ist, ein Fall oder eine Schärfung eines Falls (`DEP-SC`, `SOD-SC`, `RPT-SC`)
      in `open-iam-testing` mit einer Verletzung, die ihn und nur die Szenarien färbt, die dieselbe Zusage prüfen oder
      deren Aufbau die Operation ruft; die Teil-Vermerke und Lesarten von `slice-194` fallen weg, wo die Festlegung sie
      schließt.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `DeputyContract.kt`, `MemoryDeputies.kt` | update | Berechtigung vor Existenzaussagen, Konflikt, Version, Gültigkeit |
| `MemoryGovernanceWorld.kt`, `MemoryAccessWorld.kt` | update | objektgebundene Erlaubnisse im vorhandenen Fixture |
| `SodExceptionContract.kt`, `MemorySodExceptions.kt` | update | Anfangsstand und Personenbezug einer Ausnahme |
| `AccessReportContract.kt`, `MemoryAccessReports.kt` | update | Reihenfolge und gleiches Orakel für Seite und Export |
| `GovernanceCatalog.kt`, `ContractGateTest.kt` | update | Fallmengen der Gegenproben und der Teil-Vermerke |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Sensor-Bindung |
| `stempel/` | update | schreibt der Lauf der betroffenen Prüfeinheit |

**Entscheid und Grenzen:** `39c584c7` präzisiert Vertretung, Ausnahmen und Bericht.
Fragen 1 und 3 folgen bei fehlenden Kennungen `SPEC-126`: ohne unbeschränktes Leserecht kommt `ACCESS_DENIED`,
mit diesem Recht `OBJECT_NOT_FOUND`. Frage 6 betrifft die Zuordnung der Erlaubnis zur Systemrolle in der Policy.
Am Port ist die wirksame Berechtigung prüfbar. Zu Frage 8 gilt `SPEC-348` Nr. 5: Eine `PERSON` ist ihre eigene
Person, ihre Dienstidentität zählt über die Verantwortung, ein zweiter Principal kann derselben Identität
zugeordnet sein. Frage 10 ist bereits in `RPT-SC-09` beobachtbar: `PREEXISTING` entspringt der Beziehung ohne
Zugriffsdatensatz und hat keine Version. `AccessFixture.grant` legt einen Datensatz an. Frage 11 prüft `RPT-SC-04`
mit fremdem Mandanten und fehlendem Berichtsrecht. Im gemischten Bericht steht `ACCESS` vor `ROLE`.
Punkt 12 führt `e47df09f`, einmal `SPEC-367`. Frage 7 verbleibt bei `slice-183` und `slice-197`.

- `DEP-SC-03` verwendet für beide Identitätsseiten fehlende, objektgebundene und uneingeschränkte
  Leseberechtigung. Die Existenzprüfung folgt der Anlegeberechtigung und liegt vor der Identitätsbedingung.
  Die objektgebundene Erlaubnis gilt an einer vorhandenen anderen Kennung.
- `DEP-SC-01`, `.07`, `.10` bis `.12` prüfen Version 1 und genau einen Schritt bei beobachtbaren Übergängen.
  Beim Ende sichert der aktive Stand die Abweisung einer niedrigeren und einer höheren Version. Beim beendeten
  Stand hat die Zustandsabweisung Vorrang auch bei falscher Version. Der fehlende Zustands-Code bleibt Teil-Vermerk.
  Die Abweisungen lassen den Stand gleich. Für dieselbe unbekannte Kennung prüft `DEP-SC-07` vier Kombinationen:
  allein Leseerlaubnis, allein Beendigungserlaubnis, Beendigung mit objektgebundener und mit uneingeschränkter
  Leseerlaubnis. Die objektgebundene Erlaubnis gilt für eine vorhandene Vertretung, die der Aufrufer damit liest.
- `DEP-SC-05` legt eine Vertretung mit Beginn vor `now` an. Der Port liefert Beginn und Zeitpunkt der Festlegung.
  Entscheidungen von vor dem Commit beobachtet `DeputyPort` nicht. `DEP-SC-08` prüft fremde und unbekannte Kennung
  ohne Leserecht sowie ungültige Seitengröße in Verbindung mit fehlendem Zugriff.
- `SOD-SC-01` zeigt den ersten Stand und die Identitäten einer Person mit ihrer Dienstidentität. `SOD-SC-02`
  prüft weiterhin die wirksame Berechtigung. Konfliktsichten nach Ablauf und Ende tragen nur Kennung, Zustand
  und Frist der Ausnahme. Ihr Versionsschritt ist ein Teil-Vermerk für die Umsetzung in `wave-005-iam`.
- `RPT-SC-06` liest beide Arten einer Identität über die Seitengrenze und im Export. `RPT-SC-09` hält die
  Projektion einer Beziehung ohne Datensatz. `RPT-SC-04` und `.06` behalten Berichtsrecht vor Existenzaussage
  sowie die Grenzen von `limit` (100 ohne Angabe, 1 bis 1000).
- **Gegenproben:** fehlende Existenzaussage-Grenze, fehlerhafter Versionsbeginn und -schritt, Versionsprüfung
  vor Zustand, Verbot des rückdatierten Beginns, fremde Seite ohne Erlaubnis und umgekehrte Reihenfolge
  der Berichtarten. Separate Mutanten lassen die objektgebundene Erlaubnis bei `appoint` bzw. `end` als
  Typentscheidung gelten, lassen beim Ende allein das Leserecht gelten oder akzeptieren die niedrigere Version.
  Für die bestehenden Zusagen bleibt der Fallkatalog aktiv.

**Gelesen wurden:** `SPEC-202` Nr. 12, `SPEC-348` Nr. 5, `SPEC-383`, `SPEC-424` Nr. 1 und
`SPEC-441` Nr. 4 e). Die Grenzen aus §1 und `slice-194` bleiben im Testbericht. Der fachliche Nachweis
bleibt auf den Ports und ihren bestehenden öffentlichen Fixture-Formen in der IAM-Linie.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` entscheidet die Fragen 1 bis 6 und 8 bis 11,
`slice-194` liegt in `done/`, und kein Slice, der dieselben Dateien in `open-iam-testing` ändert (`slice-195`,
`slice-197`, `slice-199`), liegt in `in-progress/`. Der Slice geht `slice-147` voraus, damit der Signaturstand keine
ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei der drei Ports in der
  Form des Aufbaus; der Slice teilt sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Fall von
  `slice-194` sie auslässt oder liest, und ändert damit eine `SPEC-*` der Fälle, oder der Entscheid zu Lücke 5 von
  `slice-183` ändert die Form von `GovernanceFixture`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Architect entscheidet eine Lücke anders, als ein Szenario von `slice-194` sie liest (etwa `DEP-SC-08` zu Frage 2
  oder `RPT-SC-06` zur Ordnung); Fälle und Doubles von `slice-194` sind dann nachzuziehen — **Ausgang:** eingetreten
  und behoben. Die Fälle folgen der festgelegten Abweisung und Berichtsortierung.
- Eine Festlegung ist am Port nicht sichtbar (etwa Beginn und Schritt von `version`, wenn das Double sie fest setzt);
  sie steht als Teil-Vermerk statt als Fall — **Ausgang:** weiter offen mit Träger. Die produktive SoD-Folgeversion
  und Rollenzuteilung gehören in wave-005-iam.
- Die Entscheide zu den Fragen 3 (Version), 4 und 9 fallen von denen zu `slice-197` (Fragen 3, 7, 10) auseinander
  (verschiedene Muster für dieselbe Klasse von Datensätzen) — **Ausgang:** entfallen. Die Versions- und Seitengrenzen
  folgen den etablierten Mustern aus slice-197.
- Der Entscheid zu Lücke 5 von `slice-183` ändert die Form von `GovernanceFixture` (Frage 7), und die Szenarien dieses
  Slice sind nachzuziehen — **Ausgang:** entfallen. Die Fälle verwenden vorhandene Fixture-Rechte aus slice-183.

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

- **Was hat funktioniert:** Die Vertretungsfälle prüfen Kontext, objektgebundene Leserechte, Abweisungen und beide
  Versionsabweichungen. SoD-Fälle prüfen die Anlegeversion und den fachlichen Personenbezug. Der Bericht
  ordnet `ACCESS` vor `ROLE` und prüft die Schlüsselfolge der gemischten Sicht.
- **Was ging anders als geplant:** Das Review ergänzte die öffentlich einstellbaren Objekt-Rechte und den Fall mit
  Leserecht allein
  für dieselbe unbekannte Kennung. Die Gegenprobe für eine niedrigere Version bestätigt den unveränderten Stand.
  Die nachfolgenden SoD-Versionen und die Zuteilung von Systemrollen sind Produktionsnachweise.
- **Nachweis:** `make gates` und die drei Durchstich-Targets endeten auf `6bb85616` mit Exit 0.
  [Code-Review](../../../reviews/2026-12-08-slice-200-code-review.md) ·
  [Nachschau](../../../reviews/2026-12-08-slice-200-code-review-r2.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-200-verifikation.md).
- **Steering-Loop-Eintrag:** Die Kombination aus Schreibrecht, freier Leseerlaubnis und objektgebundener Leseerlaubnis
  entscheidet über die Existenzaussage. Das Orakel baut jede Stufe am selben Objektbezug auf.
- **Beobachtungs-Register:** `BEO-ALL/pflichtfall-widerspricht-der-zusage` führt den Beleg dieses Slice.
- **Folge-Slices:** `wave-005-iam` trägt die Systemrollen-Bindung, persistierte SoD-Folgeversion und die produktiven
  Zustandsfehler. `slice-205` nutzt dieselben Grundregeln für Versions- und Listengrenzen.
- **Risiken aus §6:** Die Ausgänge stehen bei den einzelnen Risiken.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Fragen aus
`slice-194` stehen hier, nicht als „Architect-Frage, Träger offen“; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
Konventionendichte und Reife folgen dem IAM-Testkit aus `slice-194`. Fall und Gegenprobe mindern das Risiko,
einem Ergebnis eine unbewiesene Zusage zuzuschreiben. Die bestehenden Fixture-Einstiege halten den
Reconciliation-Aufwand für Adapter gering. Die geänderten Szenarien setzen keine neue Fixture-Signatur voraus.
