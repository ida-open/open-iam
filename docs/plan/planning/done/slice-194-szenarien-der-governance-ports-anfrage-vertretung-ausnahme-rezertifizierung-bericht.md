# Slice slice-194: Szenarien der Ports von Vertretung, Ausnahme der Funktionstrennung und Bericht in `open-iam-testing`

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
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen);
[LH-FA-43](../../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte);
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-311` · `SPEC-313` · `SPEC-412` · `SPEC-299`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-194`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Drei der fünf Use-Case-Ports der Governance von `open-iam-api` aus `slice-143` — `DeputyPort`,
`SodExceptionPort` und `AccessReportPort` — führen Contract-Szenarien in `open-iam-testing`, die gegen ein
vertragskonformes Testdouble laufen und unter eingespielter Verletzung rot werden. `AccessRequestPort` und
`RecertificationPort` baut dieser Slice nicht (siehe „Ausdrücklich NICHT“ und §3 „Benannt statt gebaut“).

`SPEC-299` Nr. 2 b) verlangt die Szenarien je Driving Port. `slice-178` trägt die Liefer-Punkte 2 und 3 seines Plans
(Governance, Provisionierung) nicht: Er hat allein Liefer-Punkt 1 (Zugriff und Rollen) gebaut und die übrigen unter
„Benannt statt gebaut“ einem Folge-Slice zugewiesen; dieser Slice trägt davon drei Ports der Governance-Hälfte,
`slice-195` die Provisionierung. Die Szenarien folgen dem Muster von `slice-178` (Fixture-Kennung `<KÜRZEL>-SC-nn`,
`portId` je Port, Katalog der Verletzungen je Zusage) und leiten sich aus Wirkung und Fehlern des jeweiligen Abschnitts
ab; Kennungen und Formen, die die Spezifikation nicht festlegt, wählt der Plan nicht, er nennt sie als Lücke an den
Architect. Die Doubles brauchen Vorgesetzte, Zuweisungen mit Gültigkeit und Regeln der Funktionstrennung, die
`AccessFixture` nicht herstellt; `GovernanceFixture` ergänzt sie, ohne die Form von Liefer-Punkt 1 zu ändern.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Signaturen und Typen der Ports — `slice-143`; der Slice startet erst, wenn sie in `done/` liegen.
- Das Modul `open-iam-testing`, `make contract-test` über beide Testkit-Module — `slice-148`.
- Die Szenarien von `AccessRequestPort` (mit Bestellkatalog und Sammelanfrage) und `RecertificationPort` —
  `slice-199`; sie brauchen Rollen mit Genehmigungsstufen,
  Zustimmende mit Eigenschaft, Kampagnenzustand und Zeitsteuerung, die der Lauf nicht herstellt (§3).
- Die Szenarien von `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und `AccessGrantPort` (Liefer-Punkt 1) —
  `slice-178`; er legt Form des Aufbaus (`AccessFixture`), Kürzel- und Katalogform fest, der Slice folgt ihr und
  erfindet keine zweite.
- Die Szenarien von `ProvisioningOrderPort`, `InventoryPort`, `TargetAdoptionPort` und `TargetMappingPort` —
  `slice-195`; die Ports sind getrennt lieferbar und teilen keinen Zustand der Doubles.
- Umsetzung der Ports in `open-iam-governance` und `open-iam-provisioning` — `wave-005-iam`; die Szenarien laufen
  gegen Doubles des Testkits, nicht gegen eine Umsetzung.
- Die zwölf Architect-Fragen aus `slice-178` §3 und was beim Ableiten dieser Szenarien an Lücken der Spezifikation
  hinzukommt — sie gehen nach der Verifikation von `slice-178` als Architect-Slice an den Planner; dieser Slice nennt
  sie in §6 als offen und wählt keine Antwort (erfundener Vertrag). Frage 1 (Form der Mittel des Aufrufers) ist mit
  Lücke 5 von `slice-183` verwandt (Form des Aufbaus für Driving Adapter).
- Fehlercodes, die `ErrorCode` noch nicht führt — `wave-005-iam`; ein Szenario nennt nur Codes, die `ErrorCode` führt.
- Signaturstand und Vollständigkeit von `make contract-test` gegen die Portliste — `slice-147`.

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

- [x] Vertretung: `DeputyPort` führt einen Satz Szenarien mit Fixture-Kennung und `portId` (Tabelle in §3), grün gegen
      ein vertragskonformes Testdouble und rot gegen eines mit Verletzung (je Szenario mindestens eine, die es und die
      Szenarien färbt, die dieselbe Zusage oder denselben Aufbau prüfen); was ein Szenario nicht prüft, steht als
      Teil-Vermerk im Bericht.
- [x] Ausnahme der Funktionstrennung: ebenso für `SodExceptionPort`.
- [x] Bericht: ebenso für `AccessReportPort`.
- Nicht Gegenstand dieses Slice, deshalb ohne Kästchen: `AccessRequestPort` und `RecertificationPort` liegen bei
  `slice-199`.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `iam/testing/open-iam-testing/src/main` | neu | `GovernanceFixture` (erweitert `AccessFixture`), `DeputyContract`, `SodExceptionContract`, `AccessReportContract` |
| `iam/testing/open-iam-testing/src/test` | neu | `MemoryGovernanceWorld` (Hülle um `MemoryAccessWorld`), `MemoryDeputies`, `MemorySodExceptions`, `MemoryAccessReports`, `GovernanceSupport` (`commandId`, Seiten), `GovernanceCatalog`; `MemoryContracts`, `ContractGateTest` und `ViolationTests` nehmen die drei Ports auf |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die Szenarien ohne Zahl (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Liefer-Punkte dieses Laufs.** Der Plan nennt drei, und jeder trägt einen Port: (1) `DeputyPort` (`DEP-SC`), (2)
`SodExceptionPort` (`SOD-SC`), (3) `AccessReportPort` (`RPT-SC`). `AccessRequestPort` und `RecertificationPort` bauen
den Lauf nicht (siehe „Benannt statt gebaut“). Alle Ports ziehen die Hilfen von `slice-178` (`Cast`, `Member`,
`IamCase`, `expectCode`, `expectRejected`, `UNSIGNED_ID_ORDER`, `CommandLog`, `violationTests`); keine zweite Form.
`GovernanceFixture` ergänzt, was `AccessFixture` nicht herstellt: die Vorgesetzte einer Identität, Zuweisungen mit
Gültigkeit, Regeln der Funktionstrennung mit Paketversion.

**Szenarien.** Quellen: `SPEC-412` (Vertretung), `SPEC-311` (Ausnahme), `SPEC-313` (Bericht), dazu `SPEC-314` Nr. 2, 3,
8, `SPEC-443`, `SPEC-126`, `SPEC-300` Nr. 6, `SPEC-348` Nr. 2, 5, 6 und `SPEC-299` Nr. 2 b).

| Kennung | `portId` | Zusage (Quelle) | Teil-Vermerk |
|---|---|---|---|
| `DEP-SC-01` | `deputy` | `appoint` durch die vertretene Person: `ACTIVE`, `SELF`, Beginn `now` ohne `validFrom`, Gültigkeit, `appointedBy`; `get` liefert dasselbe (`SPEC-412` Nr. 1, 3) | `version`, Audit, Ereignis, `assignmentRevision` |
| `DEP-SC-02` | `deputy` | Stellung: die vertretene Person oder ihre wirksame Vorgesetzte (`MANAGER`), jeder andere, eine frühere Vorgesetzte und eine Vorgesetzte, die `LEFT` ist, `ACCESS_DENIED` (`SPEC-412` Nr. 3, `SPEC-337` Nr. 5) | `SECURITY_HOLD`, `TEMPORARY_ABSENCE`, `PLANNED` der Vorgesetzten |
| `DEP-SC-03` | `deputy` | Berechtigung `deputy.appoint` vor Bedingung und vor Existenz, Existenz vor Bedingung, Bedingung (`IDENTITY_CONTEXT_MISSING`, nicht `ACTIVE`, nicht `PERSON`) (`SPEC-412` Nr. 3, `SPEC-348` Nr. 2, `SPEC-126`) | Code der Abweisung bei unbekannter Identität, fälliger Austritt |
| `DEP-SC-04` | `deputy` | Selbstbenennung: die eigene Identität als vertretende, auch als Vorgesetzte (`SPEC-412` Nr. 3 a)) | Code der Abweisung, Reihenfolge gegen die Eingaben; zweite Identität der Art `PERSON` derselben Person (Lesart offen, Frage 8) |
| `DEP-SC-05` | `deputy` | Eingaben: Art, `LEFT`, gleiche Identität (Vorgesetzte), `validTo` gegen `validFrom` und `now`, Höchstdauer 90 Tage an der Grenze ab `now` und ab `validFrom` (`SPEC-412` Nr. 3 b), `SPEC-433`) | Code der Abweisung, `DELETED`, fälliger Austritt, Höchstdauer nicht gleich 90, Art der vertretenen Identität |
| `DEP-SC-06` | `deputy` | Überschneidung je vertretener Identität in `[validFrom, validTo)`, Anschluss zulässig, andere vertretene Identität und beendete Vertretung sperren nicht (`SPEC-412` Nr. 3 c)) | Code der Abweisung |
| `DEP-SC-07` | `deputy` | `end`: vertretene und vertretende Person ohne Erlaubnis, Vorgesetzte mit `deputy.end`, jeder andere abgewiesen; `ENDED`, `TERMINATED`, `endedBy`, `endedAt`; genau diese Vertretung, auch neben einer zweiten aktiven; eine Vorgesetzte mit `LEFT` beendet nicht; beendete nicht erneut, falsche Version ohne Wirkung (`SPEC-412` Nr. 4 a)) | Code der Abweisung, Audit, Ereignis |
| `DEP-SC-08` | `deputy` | `get` und `list`: Beteiligte ohne Erlaubnis, andere mit `deputy.read`; `list` je Identität als vertretene und vertretende, aufsteigend, seitenweise, Mandant (`SPEC-412` Nr. 7, `SPEC-314` Nr. 8 e)) | Verhalten von `list` einer fremden Identität ohne Erlaubnis (Frage 2) |
| `DEP-SC-09` | `deputy` | `commandId` von `appoint` und `end`: Form, Wiederholung, anderer Inhalt, je Principal, je Operation, Wiederholung ohne Berechtigung (`SPEC-443` Nr. 1 bis 4) | — |
| `SOD-SC-01` | `sod-exception` | `approve`: `ACTIVE`, Felder, `identityIds` mit der Identität und ihrer Dienstidentität, `grantedBy` (`SPEC-311` Nr. 4 b), c)) | `version`, Audit (`SOD_EXCEPTION_CHANGE`) |
| `SOD-SC-02` | `sod-exception` | `sod.exception.approve` vor Existenz und Bedingung vor Selbstausschluss vor Eingaben; Bedingung (`IDENTITY_CONTEXT_MISSING`, `ACCESS_DENIED`); Selbstausschluss `FOUR_EYES_VIOLATION` auch für die Dienstidentität der eigenen Person (`SPEC-311` Nr. 4 a)) | Zuteilung allein an die Systemrolle, Vergleich mit Zustimmenden (Nr. 5 b)), zweite Identität der Art `PERSON` derselben Person (Lesart offen, Frage 8) |
| `SOD-SC-03` | `sod-exception` | Eingaben: Begründung 1 bis 2000, `validUntil` nach `now` und höchstens 90 Tage, aktive und bekannte Regel, `LEFT`-Identität, Mandant (`SPEC-311` Nr. 4 b), e), `SPEC-324`) | Code der Abweisung, `DELETED`, Höchstdauer nicht gleich 90 |
| `SOD-SC-04` | `sod-exception` | `commandId` von `approve`: Form, Wiederholung, anderer Inhalt, je Principal, Wiederholung ohne Berechtigung (`SPEC-443` Nr. 1 bis 4) | Geltung je Operation: der Port hat eine schreibende Operation |
| `SOD-SC-05` | `sod-exception` | `conflicts`: `sod.conflict.read`; Konflikt bei zwei Rollen einer Regel an Identitäten einer Person mit überlappender Gültigkeit; Felder, Ausnahmen mit Stand (Paket und Regel); beendete Zuweisung und Anschluss ohne Konflikt; Ordnung, Seiten, Mandant (`SPEC-311` Nr. 2, 6, `SPEC-314` Nr. 8 e)) | `EXCEPTION_EXPIRED`, `causes`, `detectedAt`, Audit und Ereignis der Meldung, Nachholen nach Ausfall |
| `RPT-SC-01` | `access-report` | `byIdentity`: Zuweisungen und Zugriffe der Identität mit den Feldern des Eintrags, nicht die einer anderen (`SPEC-313` Nr. 1, 2) | `identityAttributes`, `responsible`, `lastRecertification`, `exceptions`, `origin` außer `DIRECT` der Zuweisung |
| `RPT-SC-02` | `access-report` | `byRole` nennt allein die Zuweisungen der Rolle, `byOffer` allein die Zugriffe der Beziehungsart des Angebots (`SPEC-313` Nr. 1) | wie `RPT-SC-01` |
| `RPT-SC-03` | `access-report` | Stand: `SCHEDULED` und `ACTIVE` stehen, `ENDED` und `validTo` ≤ Abruf fehlen, an der Grenze (`SPEC-313` Nr. 4) | Zugriffe mit `validTo` |
| `RPT-SC-04` | `access-report` | `access.report.read` vor Existenz je Operation, unbekannte Kennung `OBJECT_NOT_FOUND`, Mandant (`SPEC-313` Nr. 1, `SPEC-126`) | — |
| `RPT-SC-05` | `access-report` | ohne Zuweisung und ohne Zugriff leer, kein Fehler; die Abrufe ändern nichts (`SPEC-313` Nr. 1) | Audit, Log |
| `RPT-SC-06` | `access-report` | Ordnung (`identityId`, Rolle bzw. Angebot, `assignmentId`), Seiten, `limit` (`SPEC-288`), `nextCursor` allein bei weiterem Eintrag (`SPEC-313` Nr. 5, `SPEC-314` Nr. 8 e)) | Ordnung von `kind` über beide Arten |
| `RPT-SC-07` | `access-report` | `export`: dieselben Einträge wie die Sichten, `tenantId`, `generatedAt`, `filter`; genau ein Feld, sonst `SCHEMA_VALIDATION_FAILED` (`SPEC-313` Nr. 5, `SPEC-314` Nr. 8 a)) | Form des JSON, konsistenter Lesestand |
| `RPT-SC-08` | `access-report` | `version` des Eintrags ist die des Datensatzes von Zuweisung und Zugriff (`SPEC-313` Nr. 2) | `PREEXISTING` ohne `version` |

**Benannt statt gebaut** (Träger: `slice-199` für die beiden Ports, `slice-201` für die Punkte zu den gebauten Ports
(den legt w1 an), `slice-200` für die Lücken der Spezifikation; Trigger: die Closure dieses Slice, für `slice-200` die
Antwort des Architect):

- `AccessRequestPort` samt Bestellkatalog und Sammelanfrage (`SPEC-310`, `SPEC-413`, `SPEC-425`, `SPEC-436`). Grund: Die
  Szenarien brauchen Rollen mit Genehmigungsstufen, Zustimmende mit Eigenschaft (`owners`, `approvers`, Vorgesetzte),
  Vertretung als Entscheidende, Frist und die Prüfungen der Schranke samt Funktionstrennung; `AccessFixture` und
  `GovernanceFixture` stellen das nicht her, und der Umfang der drei gebauten Ports trägt den Lauf.
- `RecertificationPort` (`SPEC-312`). Grund: Kampagnenzustand, Positionen, Start mit Vorlage und Zustimmung,
  Zeitsteuerung des Fristendes; wie bei `AccessRequestPort` fehlt die Form der Mittel.
- Zu den gebauten Ports (Träger `slice-201`): Zeitsteuerung der Vertretung und der Ausnahme
  (`EXPIRED`, `SPEC-315` Nr. 4, 5), Wirkung des Lebenszyklus und des Wechsels der Vorgesetzten auf Vertretung und
  Ausnahme (`SPEC-412` Nr. 4 b) bis e), `SPEC-311` Nr. 4 e)), Entscheidung in Vertretung (`SPEC-412` Nr. 6, gehört zu
  `AccessRequestPort` und `RecertificationPort`), Trennung der Ausnahme von Anfrage und Zuweisung (`SPEC-311` Nr. 5),
  Audit und Ereignisse (`SPEC-314` Nr. 4, 5), Meldung nach Ablauf einer Ausnahme (`SPEC-311` Nr. 6), die Fehlercodes,
  die `ErrorCode` nicht führt (`DEPUTYSHIP_INVALID`, `DEPUTYSHIP_CONFLICT`, `DEPUTYSHIP_STATE_INVALID`,
  `SELF_APPOINTMENT_REJECTED`, `SOD_EXCEPTION_INVALID`; Träger `wave-005-iam`; die Szenarien prüfen die Abweisung ohne
  Zustandsänderung, die Doubles tragen den Code in der Meldung von `SCHEMA_VALIDATION_FAILED`).

**Kopplungen im Katalog** (`GovernanceCatalog`): Eine Verletzung färbt mehr als ihr Szenario, wo andere Szenarien die
Wirkung zum Aufbau brauchen; die Zeile des Katalogs nennt die Szenarien, und der Test hält die Menge gleich, nicht
Teilmenge. Welche, steht nach dem Lauf im Katalog selbst, nicht hier.

**Gegenbeispiele je Feld:** Je Eingabe mit Grenze (Höchstdauer, Länge der Begründung, `validTo`, Überschneidung,
`limit`, `commandId`) steht ein Fall auf der Grenze und einer einen Schritt darüber bzw. darunter, je Fall eine
Verletzung im Katalog. Je Operation mit Berechtigung steht ein Fall ohne sie mit unbekannter Kennung (Berechtigung
vor Existenz), je Zustand (`ACTIVE`, `ENDED`, `SCHEDULED`) ein Fall.

**Architect-Fragen** (Lücken der Spezifikation, die der Lauf nicht gewählt hat; Träger offen, Trigger: die Antwort des
Architect):

1. Code der Abweisung von `appoint` bei unbekannter vertretener oder vertretender Identität (`SPEC-412` Nr. 3 verweist
   auf `SPEC-126`, das den Code von der Leseberechtigung des Typs abhängig macht); `DEP-SC-03` prüft die Abweisung ohne
   Code.
2. Wer `list(identityId)` einer fremden Identität ohne `deputy.read` ruft (`SPEC-412` Nr. 7 „anderen allein mit
   `deputy.read`“): Abweisung oder Seite mit allein den eigenen Vertretungen; `DEP-SC-08` hält allein fest, dass nichts
   Fremdes erscheint, auch bei einer unbekannten Identität (Abweisung oder leere Seite).
3. Code von `end` bei falscher `expectedVersion` und bei unbekannter Kennung mit `deputy.end` (`SPEC-412` Nr. 4 a) nennt
   beides nicht); die Szenarien prüfen die Abweisung ohne Code. Ohne `deputy.end` ist eine unbekannte Kennung
   `ACCESS_DENIED` (`SPEC-126`, Berechtigung vor Existenz).
4. Beginn und Schritt von `version` einer Vertretung und einer Ausnahme (`SPEC-412` Nr. 1, `SPEC-311` Nr. 4); die
   Szenarien prüfen allein, dass `end` sie erhöht.
5. Ob `validFrom` in der Vergangenheit zulässig ist (`SPEC-412` Nr. 3 b) fordert `validTo` nach `validFrom` und nach
   `now`, nennt keine Grenze für `validFrom`); kein Szenario nimmt eine Vertretung mit `validFrom` vor `now` an. Zwei
   Abweisungen in `DEP-SC-05` nennen `validFrom` vor `now`, sie hängen allein an `validTo` und fallen unter jeder
   Antwort gleich aus.
6. Wie ein Aufrufer die Systemrolle `security-officer` ausweist (`SPEC-311` Nr. 4 a), `SPEC-314` Nr. 2): Der Kontext
   trägt allein `permissions`; `SOD-SC-02` prüft die Berechtigung, nicht die Zuteilung allein an die Systemrolle.
7. Form der Mittel des Aufrufers für Governance (`SPEC-299` Nr. 2 d)): `GovernanceFixture` ist Bau-Setzung dieses Slice
   (Vorgesetzte, Zuweisungen, Regeln mit Paketversion); Verwandtschaft mit Frage 1 von `slice-178` und Lücke 5 von
   `slice-183`.
8. `identityId` einer Meldung, wenn die Person mehrere Identitäten der Art `PERSON` trägt (`SPEC-311` Nr. 6: „Identität
   der Person“); `SOD-SC-05` baut den Konflikt mit einer Identität `PERSON` und ihrer Dienstidentität. Verwandt:
   `IdentitySeed.person` führt zwei Identitäten der Art `PERSON` zu einer Person (der Aufbau von `slice-178`:
   `sameAsProposer`, `sameAsApprover`), `SPEC-348` Nr. 5 nennt als Person einer `PERSON`-Identität sie selbst;
   die Pflichtmenge der Szenarien verlangt sie nicht: Der Fall „zweite Identität der Art `PERSON` derselben Person“
   fehlt in `DEP-SC-04` und `SOD-SC-02`, und `SOD-SC-01` prüft von `identityIds` allein die Identität und ihre
   Dienstidentität; die Teil-Vermerke nennen „nicht geprüft, Lesart offen“. `SPEC-412` Nr. 9 und `SPEC-348` Nr. 5 nehmen
   zwei Identitäten, die das System nicht als dieselbe Person erkennt, ausdrücklich aus (`slice-200`).
9. Ordnung von `kind` im Bericht über beide Arten (`SPEC-313` Nr. 5 nennt `kind`, nicht seine Ordnung) und
   `RPT-SC-06` prüft die Ordnung je Art allein. `limit` (Voreinstellung 100, Grenzen 1 bis 1000) prüfen `DEP-SC-08`,
   `SOD-SC-05` und `RPT-SC-06` nach `SPEC-288` mit `checksTheLimit` von `slice-197`.
10. `origin` und `version` eines Zugriffs ohne Datensatz und die Herkunft eines Zugriffs aus `AccessFixture.grant`
    (`SPEC-424` Nr. 1 c): ein vor dem Angebot entstandener Zugriff hat keinen Datensatz, `SPEC-313` Nr. 2 sagt
    `PREEXISTING` ohne `version`); die Szenarien lesen `origin` allein bei der Zuweisung.
11. `byIdentity` und `byRole` einer Rolle bzw. Identität, deren Typ ein anderer Mandant führt: Code `OBJECT_NOT_FOUND`
    steht in `SPEC-313` Nr. 1, `SPEC-126` macht ihn von der Leseberechtigung des Typs abhängig; `RPT-SC-04` hält den
    Code von `SPEC-313`.

**Gebaut** (Stand des Laufs): die Szenarien `DEP-SC-01` bis `-09`, `SOD-SC-01` bis `-05`, `RPT-SC-01` bis `-08` mit
`GovernanceFixture`, den Doubles und dem Katalog; `GovernanceCatalog` führt je Verletzung die Menge der roten Szenarien,
`ViolationTests` hält sie gleich. `end` beendet genau eine Vertretung, auch gegen eine zweite aktive derselben
vertretenen Identität (`DEP-SC-07`); eine Vorgesetzte mit `LEFT` beendet nicht (`DEP-SC-07`); die Ausnahmen eines
Konflikts tragen `packageId` und `sodRuleId` (`SOD-SC-05`); der Bericht ordnet nach `assignmentId` (`RPT-SC-06`);
`limit` der fünf Listen prüft `checksTheLimit`; eine Wiederholung ohne Berechtigung ist `ACCESS_DENIED`, mit anderem
Inhalt `COMMAND_ID_CONFLICT` (`DEP-SC-09`, `SOD-SC-04`). Eine Verletzung ohne rotes Szenario führt der Katalog
allein bei der Geltung der
`commandId` je Operation von `sod-exception` (leere Menge, Teil-Vermerk von `SOD-SC-04`).


**Mutationsprobe** (Wegwerf-Kopie des committeten Stands, Szenario geändert, `tools/repo/gradle.sh test`, der engste
Lauf der Szenarien; der Katalog verlangt
rot, das Szenario färbt nicht mehr): (1) die Ausnahme mit genau 90 Tagen aus `SOD-SC-03` entfernt: rot ist
`DURATION_LIMIT_EXCLUSIVE`; (2) die Zuweisung mit `validTo` gleich `now` aus `RPT-SC-03` auf eine Sekunde davor gesetzt:
rot ist `EXPIRED_AT_BOUNDARY_SHOWN`; (3) der Abruf mit `limit` gleich der Zahl der Einträge aus `RPT-SC-06` entfernt:
rot ist `CURSOR_AT_LIMIT`; (4) die beiden Fälle „andere Identität der eigenen Person“ aus `DEP-SC-04` entfernt: rot ist
`SELF_BY_IDENTITY_ONLY`; (5) die Zuweisung mit `validTo` gleich `now` aus `SOD-SC-05` auf einen Zeitpunkt vor `now`
gesetzt: rot ist `CONFLICT_ENDS_INCLUSIVE`; (6) der Abruf von `end` einer unbekannten Kennung ohne `deputy.end` aus
`DEP-SC-07` entfernt: rot ist `END_EXISTENCE_BEFORE_PERMISSION`. Probe (4) mit nur dem Fall `sameAsProposer` färbte
nichts: `SELF_BY_IDENTITY_ONLY` fängt auch der Fall der Vorgesetzten mit einer zweiten Identität ihrer Person, beide
Fälle prüfen dieselbe Zusage.

**Mutationsprobe der Nacharbeit** (Wegwerf-Kopie des committeten Stands, Szenario geändert): (7) `fourth` in `DEP-SC-07`
erst nach dem letzten gelingenden `end` angelegt: rot ist `END_ENDS_ALL_ACTIVE_OF_REPRESENTED`; (8) der Aufruf von
`endsNotByAFormerManager` entfernt: rot ist `MANAGER_LEFT_EFFECTIVE`; (9) die Ausnahme in einem zweiten Paket mit
derselben Regelkennung aus `SOD-SC-05` entfernt: rot ist `EXCEPTIONS_IGNORE_PACKAGE`; (10) der Aufruf von
`limitsTheList` aus `DEP-SC-08` entfernt: rot sind alle sechs Verletzungen von `limit` bei `deputy`; (11) die
Wiederholung von `appoint` ohne Berechtigung aus `DEP-SC-09` entfernt: rot ist `REPLAY_SKIPS_PERMISSION`; (12) der Fall
ohne `deputy.appoint` und ohne Identität aus `DEP-SC-03` entfernt: rot ist `CONDITION_BEFORE_PERMISSION`. Die
Verletzung `CONDITION_BEFORE_PERMISSION` prüfte zuerst vor der Existenz und färbte damit auch den Fall der Existenz;
sie prüft jetzt nach der Existenz. Probe (13) mit nur einem statt vier weiteren Zugriffen des Angebots in `RPT-SC-06`
färbte `ORDER_WITHOUT_ASSIGNMENT_ID` nicht: Zwei Zugriffe derselben Art ordnen sich auch ohne den vierten Schlüssel
zufällig richtig, vier tun es nicht.

**Mutationsprobe der Nachträge** (Wegwerf-Kopie, `tools/repo/gradle.sh test`): (14) der Aufruf von
`checksTheLimitOrder` aus `RPT-SC-04` entfernt: rot sind `LIMIT_BEFORE_PERMISSION`, `LIMIT_AFTER_EXISTENCE` und
`ZERO_ACCEPTED` von `access-report`; (15) der Fall „conflicts mit limit 0 ohne `sod.conflict.read`“ entfernt: rot ist
`LIMIT_BEFORE_PERMISSION` von `sod-exception`; (16) der Fall „list im Mandanten B mit limit 0“ aus `DEP-SC-08`
entfernt: rot ist `LIMIT_AFTER_EXISTENCE` von `deputy`; (17) der Fall der Dienstidentität der eigenen Person aus
`SOD-SC-02` entfernt: rot ist `SELF_BY_IDENTITY_ONLY` von `sod-exception`, der Fall ist seit dem Wegfall der zweiten
`PERSON`-Identität der einzige, der ihn färbt.

**Gelesen wurden** (nicht geändert): die Anforderungen des Bezugs im Lastenheft ganz (Vertretung, Funktionstrennung,
befristete Zuweisungen, Berichte), `SPEC-126`, `SPEC-288`, `SPEC-299` Nr. 2, `SPEC-300` Nr. 6, `SPEC-304` Nr. 1,
`SPEC-310` Nr. 1 bis 4 (nur zur Abgrenzung), `SPEC-311`, `SPEC-312` (nur zur Abgrenzung), `SPEC-313`, `SPEC-314` Nr. 1
bis 3, 8, `SPEC-324`, `SPEC-337` Nr. 5, `SPEC-348`, `SPEC-412`, `SPEC-424` Nr. 1, `SPEC-433`, `SPEC-436` (nur zur
Abgrenzung), `SPEC-443` Nr. 1 bis 4.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-178` liegt in `done/` (Form des Aufbaus, des Katalogs und der Kennungen ist
gebaut und verifiziert), `slice-148` und `slice-143` liegen in `done/`, und kein Slice, der dieselben Dateien in
`open-iam-testing` ändert, liegt in `in-progress/`. Der Slice geht `slice-147` voraus: `make contract-test` führt dann
jeden Port der Liste mit Szenarien.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt wächst über seine Ports hinaus, etwa weil
  die Doubles der Rezertifizierung eine eigene Zeitsteuerung brauchen; er trennt sich dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert, `slice-143` ändert eine Signatur nach, oder die Antwort des Architect auf die Fragen aus `slice-178` ändert
  die Form des Aufbaus.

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

- Die Architect-Fragen aus `slice-178` §3 und die elf aus §3 dieses Plans sind offen; die Antwort ändert Form des
  Aufbaus oder Codes, die Szenarien dieses Slice nennen — **Ausgang:** weiter offen; Träger: für Rollen, Zuweisung,
  Angebot und Zugriff `slice-197` (in `done/`, Reste in `slice-202`), für die Fragen dieses Plans `slice-200`; Trigger:
  Start von `slice-200`.
- `AccessRequestPort` und `RecertificationPort` haben nach diesem Slice keine Szenarien; `SPEC-299` Nr. 2 b) bleibt für
  beide offen — **Ausgang:** weiter offen; Träger: `slice-199`; Trigger: Start von `slice-199`.
- Die Doubles der Governance tragen Zeit nur als feste Uhr; was Zeitsteuerung braucht (`EXPIRED`, Fristende),
  Lebenszyklus, Audit, Ereignisse, Meldung nach Ablauf und die Berichtsfelder, die `slice-194` nicht fährt, ist „Benannt
  statt gebaut“ — **Ausgang:** weiter offen; Träger: `slice-201`; Trigger: Start von `slice-201`.
- Die Szenarien zur zweiten `PERSON`-Identität derselben Person (`DEP-SC-04`, `SOD-SC-01`, `SOD-SC-02`) sind aus der
  Pflichtmenge genommen: `SPEC-412` Nr. 9 und `SPEC-348` Nr. 5 nehmen sie aus — **Ausgang:** weiter offen; Träger:
  `slice-200` (Frage 8); Trigger: die Antwort des Architect.
- Die Fehlercodes `DEPUTYSHIP_INVALID`, `DEPUTYSHIP_CONFLICT`, `DEPUTYSHIP_STATE_INVALID`, `SELF_APPOINTMENT_REJECTED`
  und `SOD_EXCEPTION_INVALID` stehen nicht in `ErrorCode`; die Szenarien prüfen die Abweisung ohne Zustandsänderung —
  **Ausgang:** weiter offen; Träger: `wave-005-iam`; Trigger: Start des ersten Slice, der den Port umsetzt.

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

Gegenstand: `AccessRequestPort` und `RecertificationPort` gehen an `slice-199`, Zeitsteuerung, Lebenszyklus, Audit,
Ereignisse und Berichtsfelder der gebauten Ports an `slice-201`, die Architect-Fragen an `slice-200`.

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review und Verifikation je in frischem Kontext, die
  Verifikation auf einer anderen Maschine als der Bauer. `make contract-test` führt 424 Fälle PASS (`open-iam-testing`
  79); `ViolationTests` prüft je Verletzung die Menge der roten Szenarien als Gleichheit. Das Muster von `slice-178`
  trug: Berechtigung vor Existenz, `commandId` je Principal und Operation, vorzeichenlose Ordnung und `limit` je Liste
  haben Fälle. Die Verifikation fuhr Mutationen, drei rot wie erwartet, die Reihenfolge von `limit` zur Berechtigung
  färbte kein Szenario und hat jetzt Fälle. Beleg: Die drei Durchstich-Targets enden auf `main` (b2988b66, Vorfahr des
  Closure-Stands; seither änderten sich allein Testkit, Doku und Stempel) mit Exit 0; `make gates` auf dem Closure-Stand
  mit Exit 0.
- **Was ging anders als geplant:** Der Plan nannte fünf Ports; gebaut sind drei, `AccessRequestPort` und
  `RecertificationPort` brauchen Genehmigungsstufen, Kampagnenzustand und Zeit in der Fixture. Der Review fand neun
  MEDIUM, darunter `end`, das alle aktiven Vertretungen beendet, ohne Fall, und `limit` je Liste ohne Fall; die
  Verifikation fand vier Fälle, die für eine zweite `PERSON`-Identität derselben Person eine Abweisung verlangten, die
  `SPEC-412` Nr. 9 und `SPEC-348` Nr. 5 ausnehmen; sie sind aus der Pflichtmenge genommen. Alles Code-Mögliche ist
  behoben.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-194-review.md),
  [Verifikation](../../../reviews/2026-12-04-slice-194-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Fall, der
  eine Abweisung für eine Konstellation verlangt, hat die Stelle der Spezifikation gelesen, die die Konstellation
  ausdrücklich ausnimmt oder einschließt; eine Lesart, die das Gegenteil des Wortlauts ist, steht als Frage, nicht als
  Pflichtfall. Und eine Zusage „A vor B“ hat je Paar von Prüfungen einen Fall, der nur die Reihenfolge ändert. Es wurde
  nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** `BEO-ALL/tragende-stelle-ohne-fall` (Review F-1 bis F-5, Verifikation
  F-1) trat wieder auf; der Fund steht als Datei unter `evidence/`.
- **Folge-Slices:** `slice-199`, `slice-200`, `slice-201`; die übrigen Punkte stehen mit Träger und Trigger in §6.
- **Risiken aus §6:** siehe die Ausgänge dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger`:
dieser Slice ist der Träger, den `slice-178` §3 unter
„Benannt statt gebaut“ nannte; `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): die DoD sagt nur zu, was die Abschnitte
tragen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): je Zusage ein Fall mit Einbau im Katalog;
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`: die Szenarien je Port werden gegen die Fälle gelesen;
`BEO-ALL/abschliessende-liste-unvollstaendig`: die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
