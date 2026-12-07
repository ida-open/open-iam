# Slice slice-202: Reste der Ports von Zugriff und Rollen (Zustand, Zeit, Mandanten-Szenario, Grant)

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
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog);
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte);
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-300` · `SPEC-314` · `SPEC-315` · `SPEC-424` · `SPEC-531`

**Verantwortlich:** Codex (Zweig `slice-202`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die vier Reste, die `slice-197` §3 („Träger der Reste von Lücke 1“) als Liste für den Träger-Slice führt,
stehen als Szenarien, Fixture-Mittel und Doubles in `open-iam-testing`, soweit `ErrorCode` und die Spezifikation sie
tragen: (1) Neuberechnungsauftrag, Audit und Ereignisse der vier Ports von Zugriff und Rollen (`SPEC-314` Nr. 4, 5),
mit Mitteln im Aufbau, den Zustand zu lesen, und `IamBackgroundWorkPort` mit `ROLE_RECALCULATION` (`SPEC-531`);
(2) Zeitsteuerung von Zuweisung und Zugriff nach `SPEC-315` Nr. 4 bis 7, mit verstellbarer Uhr und
`IamBackgroundWorkPort` mit `ASSIGNMENT_DUE`; (3) das Mandanten-Szenario von `access-grant` (Berechtigung am
Quellobjekt, an der Art und am Ziel; `SPEC-300` Nr. 6: wie eine unbekannte `grantId`) und die Bindung der Berechtigung
von `GRT-SC-03` an Quellobjekt, Art und Ziel (`SPEC-424` Nr. 4 a)). Was `ACCESS_NOT_GRANTED` braucht, das `ErrorCode`
noch nicht führt, steht als Teil-Vermerk mit Träger `wave-005-iam`, nicht als Lieferung.

Der Aufbau mit Mitteln des Aufrufers folgt dem Entscheid zu Lücke 5 von `slice-183` (Form des Aufbaus für einen Driving
Adapter, gemeinsam mit Lücke 1 von `slice-197`); dieser Slice entscheidet ihn nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Entscheid zu Lücke 5 von `slice-183` (Form des Aufbaus, Mittel des Aufrufers) — ein Gegenstand hat einen Träger;
  dieser Slice baut auf ihm auf und startet erst danach.
- Die Einträge der Liste „In Punkt 1“ von `slice-197`, die `wave-005-iam` tragen (Selbstbenennung, Mehrnutzer-Rechte,
  `ROLE_IN_USE`, Weg über Objekt- und Relationsports, `SOD_CONFLICT`, `ACCESS_OFFER_IN_USE`, Zugriffsschranke) — die
  Codes fehlen in `ErrorCode`, die Umsetzung deklariert sie vor der ersten Verwendung (`SPEC-314` Nr. 8 b)).
- `ACCESS_NOT_GRANTED` und alles, was einen Code braucht, den `ErrorCode` nicht führt — `wave-005-iam`; ein Fall nennt
  nur Codes, die `ErrorCode` führt.
- Zeitsteuerung, Audit und Ereignisse der Ports von Vertretung, Ausnahme, Anfrage und Rezertifizierung — `slice-199`
  und `slice-200` (Governance); dieser Slice trägt allein Zuweisung und Zugriff.
- Eine Änderung der Spezifikation oder des Lastenhefts — die Spezifikation entscheidet die Reste schon (`slice-197`
  §3); braucht ein Szenario eine neue Festlegung, ist das eine Lücke mit eigenem Träger, kein Teil dieses Slice.
- Die Umsetzung der Ports und Werte, die allein die Umsetzung kennt — `wave-005-iam`.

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

- [x] Neuberechnungsauftrag, Audit und Ereignisse der vier Ports von Zugriff und Rollen (`SPEC-314` Nr. 4, 5): Der
      Aufbau liest den Zustand und führt `IamBackgroundWorkPort` mit `ROLE_RECALCULATION`; je Zusage ein Fall in
      `open-iam-testing` mit einer Verletzung, die ihn und nur die Szenarien färbt, die dieselbe Zusage prüfen
      ([LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
      [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)).
- [x] Zeitsteuerung von Zuweisung und Zugriff (`SPEC-315` Nr. 4 bis 7): verstellbare Uhr und `IamBackgroundWorkPort`
      mit `ASSIGNMENT_DUE` im Aufbau, je Zusage ein Fall mit Verletzung
      ([LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
      [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)).
- [x] Mandanten-Szenario von `access-grant` (Berechtigung an Quellobjekt, Art und Ziel; `SPEC-300` Nr. 6) und
      Bindung der Berechtigung von `GRT-SC-03` an Quellobjekt, Art und Ziel (`SPEC-424` Nr. 4 a)), soweit `ErrorCode`
      den Code führt; der Rest steht als Teil-Vermerk mit Träger `wave-005-iam`
      ([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
      [LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung; `docs/user/eigenen-adapter-schreiben.md` nennt je Port Aufbau und
      Mittel (Folgepflicht von
      [ADR-0095](../../adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md), einmal für alle Ports:
      Driving Adapter nach `slice-183`, die Mittel aus `slice-199`, `slice-201` und diesem Slice).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/testing/open-iam-testing/src/main` | update | Aufbau (`AccessFixture`) mit Mitteln, den Zustand zu lesen, verstellbarer Uhr und `IamBackgroundWorkPort`; Szenarien zu Neuberechnung, Audit, Ereignissen, Zeitsteuerung, `access-grant` und `GRT-SC-03` |
| `iam/testing/open-iam-testing/src/test` | update | Doubles, Katalog der Verletzungen je Szenario, Mengengleichheit in den `ViolationTests` |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `docs/user/eigenen-adapter-schreiben.md` | update | öffentliche Aufbauten und Mittel je betroffenem Port |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Die Aufbauten der vier Ports verwenden die bestehenden Mittel von `AccessFixture`, `FixtureClock` und `FixtureRights`.
Hinzu kommen Lesemittel für Datensatz, Relation, Audit, ungesendete Outbox und ausstehende Rollenaufträge. Über
`forTenant` baut der Fall den zweiten Mandanten auf. Die Szenarien der Hintergrundarbeit erhalten den Port desselben
Adapters im Subject. Die
Fixture-Uhr läuft nur mit `setNow`. Die Worker laufen in diesen Fällen über den Aufruf von `work.runDue`.

| Fall | Geprüfte Wirkung | Gegenprobe im Double |
|---|---|---|
| `ROL-SC-15` | Rollenänderung mit Audit der alten und neuen Definition und korreliertem `RoleChanged.v1`; Freigabe einer Berechtigungsänderung legt einen Rollenauftrag mit Identität und Person beider Urheber an, eine reine Metadatenfreigabe derselben zugewiesenen Rolle lässt den Bestand unverändert; `ROLE_RECALCULATION` wirkt allein im Mandanten und ein Wiederaufruf hat keine Wirkung; getrennte Freigaben können gleiche Auftragssichten hinterlassen | Audit oder Outbox fehlt; falscher Gegenstand; Auftrag fehlt, entsteht zu früh oder bei Metadaten, trägt falsche Rolle oder Urheber, erscheint oder läuft mandantenfremd, bleibt nach Bearbeitung bestehen, wird erneut verarbeitet oder verliert gleiche Listeneinträge |
| `OFR-SC-13` | Angebotsänderung mit Audit der alten und neuen Definition und korreliertem `AccessOfferChanged.v1`; Vorschlag und tatsächliche Freigabe sind unterscheidbar | Audit oder Outbox fehlt oder liest den falschen Gegenstand oder Mandanten |
| `ASG-SC-08` | Zuweisung und Zeitsteuerung mit Zustand, Relation, Version, Audit, `RoleAssignmentChanged.v1` und `RelationChanged.v2`; vor und auf den Grenzen | Beginn oder Ende verfrüht, verspätet, nur genau auf der Grenze oder wiederholt; Relation oder Nachweis fehlt |
| `GRT-SC-06` | Vorgemerkter Zugriff und Zeitsteuerung mit Zustand, Relation, Version, Audit, `AccessGrantChanged.v1` und `RelationChanged.v2`; physischer Stand am erreichten Ende vor dem Worker | Beginn oder Ende verfrüht, verspätet, nur genau auf der Grenze oder wiederholt; Relation oder Nachweis fehlt |
| `GRT-SC-02` | Mandant B kann seinen eigenen Zugriff beenden; fremde und unbekannte Kennung ergeben denselben Fehlercode und Fehlertext, ohne Wirkung in A oder B | Fremde Kennung wird verarbeitet oder durch Code bzw. Fehlertext verraten |
| `GRT-SC-03` | Ohne `relation.delete` im Kontext zählt die konkrete `ResourceRef.Relation`; drei Negativkontrollen unterscheiden allein Quellobjekt, allein Art oder allein Ziel | Je eine Gegenprobe ignoriert eines der drei Felder; Abweisung mit entfernten Relationen oder mit Outbox-Eintrag fällt auf; die exakte Erlaubnis ist die Positivkontrolle |

Die vorhandenen Fallkennungen und ihre Orakel bleiben erhalten. `ACCESS_NOT_GRANTED` bleibt im Teil-Vermerk, solange
`ErrorCode` den Code nicht führt. Die Adapter-Dokumentation nennt je Einstieg die Pflicht-Mittel, den gesteuerten
Uhrstand und die Herkunft der Diagnose. Die übrigen Wege der Zugriffsschranke und die vorhandenen Teil-Vermerke
zu fremden Governance-Ports behalten ihre Träger. Die gezeigten Worker-Aufrufe prüfen die genannten Lebenszyklen,
und lassen den Arbeitskatalog anderer IAM-Module, Gruppen mit Rest und den Wiederanlauf nach einem Abbruch offen.

**Geprüfter Teilstand.** `eb2f2135` liefert die Audit- und Outbox-Fälle, `ASSIGNMENT_DUE` und die Grant-Fälle.
Der [Checkpoint-Review](../../../reviews/2026-12-07-slice-202-checkpoint-review.md) und das
[Nachreview](../../../reviews/2026-12-07-slice-202-checkpoint-review-r2.md) dokumentieren die Korrekturen.
Die [Verifikation](../../../reviews/2026-12-07-slice-202-checkpoint-verifikation.md) belegt den Lauf.

**Lesesicht für `ROL-SC-15`.** `FixtureReads.pendingRoleRecalculationJobs()` liefert je ausstehendem Auftrag des
Mandanten eine `RoleRecalculationJobView` mit Rollenkennung und `CauseSet` (SPEC-299 Nr. 2 d) (2) b)).
[slice-235](../done/slice-235-lesesicht-fuer-iam-rollen-neuberechnungsauftraege-festlegen.md) hat diese IAM-Sicht für
den Fall festgelegt. Die Fallprobe liest die Einträge vor der Bearbeitung, führt den Worker des Aufbaus aus und liest
den Bestand erneut.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` hat die Form des Aufbaus entschieden (Lücke 5 von
`slice-183`, gemeinsam mit Lücke 1 von `slice-197`), `slice-197` liegt in `done/`, und kein Slice, der dieselben
Dateien in `open-iam-testing` ändert (`slice-195`, `slice-199`, `slice-200`), liegt in `in-progress/`. Der Slice geht
`slice-147` voraus, damit der Signaturstand keine ungeklärte Form ablegt.

Für `ROL-SC-15` liegt die Lesesicht aus
[slice-235](../done/slice-235-lesesicht-fuer-iam-rollen-neuberechnungsauftraege-festlegen.md)
in `done/` und die Festlegung auf `main`. Die IAM-Sicht für `ROL-SC-15` übernimmt die Rollenkennung und
Urheber des ausstehenden Auftrags nach `SPEC-299`. Damit ist die in der Formtabelle von `slice-183`
vorgesehene BLF-Sicht für diesen Fall konkretisiert.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Zeitsteuerung braucht eine Uhr, die mehr als den Aufbau
  der Ports von Zugriff und Rollen ändert; der Slice teilt sich dann nach Liefer-Punkt.
- `in-progress` → `open` (blockiert — Carveout?): Der Entscheid zu Lücke 5 von `slice-183` lässt Mittel zum Lesen
  des Zustands oder einen `IamBackgroundWorkPort` im Aufbau nicht zu.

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

- Form des Aufbaus nach Lücke 5 von `slice-183` — **Ausgang:** entfallen.
  `SPEC-299` trägt die lesenden Fixture-Mittel. `slice-235` legt die IAM-Projektion ausstehender Rollenaufträge
  fest. `ROL-SC-15` weist auf `04a9c8b9` die Projektion und die Bearbeitung über `ROLE_RECALCULATION` nach.
- Fehlendes `ACCESS_NOT_GRANTED` — **Ausgang:** weiter offen. In `GRT-SC-02` ist der exakte
  Fehlercode ein Teil-Vermerk. `GRT-SC-03` prüft Quelle, Art und Ziel getrennt und liest den Abweisungszustand.
  Träger des verbleibenden Codes und der Fallergänzung ist `wave-005-iam` in der
  [Roadmap](../in-progress/roadmap.md#nächste-wellen). Trigger: erster Umsetzungs-Slice zum Entzug ohne Zugriff.
- Doppelte verstellbare Uhr — **Ausgang:** entfallen. `AccessFixture` verwendet die bereits
  in `slice-199` eingeführte `FixtureClock.setNow`. `ASG-SC-08` und `GRT-SC-06` nutzen dieselbe Uhr.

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

- **Was hat funktioniert:** Drei Lieferpunkte auf `04a9c8b9`. Audit und korrelierte Outbox-Ereignisse
  der vier Ports sowie Rollenaufträge in `ROL-SC-15`. Zeitsteuerung von Zuweisung und Grant mit `ASSIGNMENT_DUE`
  und der gemeinsamen Fixture-Uhr. `GRT-SC-02` vergleicht fremde und unbekannte Kennung nach Fehlercode und Text.
  `GRT-SC-03` prüft je abweichender Ressourcenerlaubnis Datensatz, Relation und Outbox nach der Abweisung.
- **Was ging anders als geplant:** Die BLF-Sicht der Formtabelle aus `slice-183` führte Objekt und Regelversion.
  [Slice 235](../done/slice-235-lesesicht-fuer-iam-rollen-neuberechnungsauftraege-festlegen.md) lieferte die
  mandantengebundene Rollenprojektion vor der Umsetzung. `ROL-SC-15` prüft den Auftrag mit Rolle und Urhebern,
  die Metadatenfreigabe ohne neuen Auftrag sowie Bearbeitung und ruhenden Folgelauf über `ROLE_RECALCULATION`.
  Der [Teilstand-Nachreview](../../../reviews/2026-12-07-slice-202-checkpoint-review-r2.md) schloss F-1 bis F-5 auf
  `eb2f2135`. Betroffen waren Audit-Vollständigkeit, Fehlertext, Abweisungszustand, Korrelations-ID
  und das Nachholen bereits fälliger Übergänge.
  Das [Nachreview zum Rollenauftrag](../../../reviews/2026-12-07-slice-202-code-review-r2.md) schloss F-6 und F-7
  auf `04a9c8b9`. Der Fall vergleicht den vollständigen Urheberstand und prüft eine Metadatenfreigabe an derselben
  zugewiesenen Rolle.
- **Belege:** Auf `04a9c8b9` endete `make gates` in 81,085 s mit Exit 0. Die erzeugten Belege stehen in
  `7608ec12`. Der Vertragsbericht meldet 504 Fälle `PASS` (369 BLF, 135 IAM). Beide IAM-Läufe bestanden
  auf JDK 21 und 25 mit je 1.472 JUnit-Tests, darunter 1.467 `ViolationTests`.
  `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten dort mit Exit 0.
  [Code-Review](../../../reviews/2026-12-07-slice-202-code-review.md) und
  [Verifikation](../../../reviews/2026-12-07-slice-202-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt).** Vertragsorakel beziehen ihre
  Sollwerte aus dem Aufruf oder einer unabhängigen Lesesicht. Gegenproben verändern je eine zugesagte
  Beobachtung. Bei Fälligkeit prüfen sie auch die erste Verarbeitung nach verstrichener Grenze.
- **Beobachtungs-Register:** `BEO-ALL/pruefumfang-kleiner-als-die-zusage` hält die Befunde des Teilstands
  und ihre Gegenproben fest.
  [Registerbeleg](../observations/BEO-ALL/pruefumfang-kleiner-als-die-zusage/evidence/slice-202.md)
- **Folge-Slices:** `slice-147` übernimmt den Signaturstand nach den Port-Slices. Den offenen Code und die
  anschließende Fallergänzung trägt `wave-005-iam` in der [Roadmap](../in-progress/roadmap.md#nächste-wellen).
- **Risiken aus §6:** Aufbauform und doppelte Uhr entfallen. Der fehlende exakte Fehlercode bleibt mit
  Teil-Vermerk und Träger offen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
dieser Slice trägt die Reste von Lücke 1 aus `slice-197` als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger`
(verkörpert): die Reste stehen hier, nicht als „Folge-Slice, den die Closure anlegt“.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
