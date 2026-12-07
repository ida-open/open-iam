# Slice slice-197: Lücken der Rollen-, Zuweisungs-, Angebots- und Grant-Ports: Architect-Entscheid, danach Fälle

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
[LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod);
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-299` · `SPEC-300` · `SPEC-308` · `SPEC-309` · `SPEC-314` · `SPEC-315` · `SPEC-423` ·
`SPEC-424` · `SPEC-441` · `SPEC-443` · `SPEC-126` · `SPEC-288` · `SPEC-402`

**Verantwortlich:** open-iam-w1 (Zweig slice-197)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-178` bei `RoleCatalogPort`, `RoleAssignmentPort`, `AccessOfferPort` und
`AccessGrantPort` als „Architect-Fragen“ ohne Träger führte, stehen — soweit sie Lücken sind — in der Spezifikation
fest, und Fälle, Doubles und Teil-Vermerke in `open-iam-testing` folgen ihr, soweit die Festlegung am Port sichtbar
ist; dazu die Szenarien der Liste „In Punkt 1“ aus „Benannt statt gebaut“ in `slice-178`, soweit sie ohne Entscheid
des Architects baubar sind. Der Architect entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-52](../../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wo es schweigt, schärft die
Spezifikation und kennzeichnet die Lesart. Quelle ist §3 „Architect-Fragen“ von `slice-178` nach der Bereinigung durch
die Verifikation `docs/reviews/2026-12-04-slice-178-verifikation.md` (V-4, V-6 bis V-8). Die Nummern sind die des
Plans von `slice-178`; die Fragen 5, 13 und 15 stehen bereinigt unter der Liste:

1. Form der Mittel des Aufrufers (`SPEC-299` Nr. 2 d)): `AccessFixture` (Identitäten, Zuordnung der Principals,
   Rollen, Angebote, Zugriffe, Beziehungsarten), Berechtigung über `SecurityContext.permissions`, und für
   `relation.delete` mit Quellobjekt, Art und Ziel (`SPEC-424` Nr. 4 a)) fehlt ein Mittel. Der Entscheid gehört mit
   Lücke 5 von `slice-183` zusammen (Form des Aufbaus für einen Driving Adapter), die die Fixture nicht nennt.
2. Code von `withdraw` durch einen Principal, der nicht `requestedBy` ist (`SPEC-308` Nr. 2, `SPEC-423` Nr. 2), und ob
   `requestedBy` den Principal oder die Person meint.
3. Code von `propose` (`UPDATE`, `DELETE`) und `withdraw` bei falscher `expectedVersion` (`SPEC-308` Nr. 3 nennt
   `OBJECT_VERSION_CONFLICT` allein für `decide`).
4. Wert von `baseVersion` bei `UPDATE` und `DELETE` (`SPEC-308` Nr. 2).
6. Berechtigung von `RoleCatalogPort.change` (`SPEC-314` Nr. 2 nennt keine).
7. Beginn und Schritt von `version` einer Zuweisung und eines Zugriffs (`SPEC-309` Nr. 1, `SPEC-424` Nr. 1).
8. `origin.causes` einer direkten Zuweisung (`SPEC-309` Nr. 4, `SPEC-402`): Ursprünge und Handelnde.
9. Code von `assign` bei unbekannter Rolle oder Identität (`SPEC-309` Nr. 3 b), c) verweist auf `SPEC-126`); dazu der
   Rest von Frage 15: `assignments` für eine unbekannte Identität im eigenen Mandanten, Abweisung oder leere Seite.
10. `assignments`: ob beendete Zuweisungen in der Liste stehen (`SPEC-314` Nr. 2 „dieselben Zuweisungen wie der
    Bericht“, `SPEC-313` Nr. 2), Voreinstellung und Obergrenze von `limit` (`SPEC-288`).
11. Reihenfolge von `IDENTITY_CONTEXT_MISSING` und Berechtigung bei einer entscheidenden Handlung (`SPEC-314` Nr. 3,
    `SPEC-443` Nr. 4, `SPEC-126`).
12. `proposed` bei `DELETE` und `roleId` bei `CREATE` (`SPEC-314` Nr. 8): ob ein Wert, der nicht stehen soll,
    abgewiesen wird.
14. `UPDATE` mit abweichender `relationTypeId` (`SPEC-423` Nr. 1 b)): Abweisung oder Ignorieren, und mit welchem Code
    (`ACCESS_OFFER_INVALID` nach Nr. 1 f)?); die enge Lücke, die die Verifikation bestätigt.

**Nach der Bereinigung keine Fragen dieses Slice:** Frage 5 (`REJECT` durch den Vorschlagenden) ist keine Lücke, die
Tabelle in `SPEC-308` Nr. 2 und Nr. 3 liest sie. Frage 13 (Ordnung der Kennungen) liest `SPEC-441` Nr. 4 e) zusammen
mit `SPEC-314` Nr. 8 e); es bleibt allenfalls ein Querverweis in `SPEC-314` Nr. 8 e), den der Architect setzen kann,
ohne zu entscheiden. Frage 15 gilt für den Fremdmandanten als gelesen (`SPEC-300` Nr. 6, `SPEC-126`); ihr Rest steht in
Frage 9.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-183` trägt die Form des Aufbaus für einen Driving Adapter
(Lücke 5) und schließt Frage 1 an derselben Stelle der Spezifikation nicht ein; beide Entscheide gehören zusammen, die
Lücken sind verschieden. `slice-194` und `slice-195` tragen die Szenarien der übrigen neun Ports und nennen die
Punkte der Liste „In Punkt 1“ nicht (die Verifikation von `slice-178`, V-4, prüfte es mit `grep`).

**Szenarien der Liste „In Punkt 1“** (Quelle: Plan `slice-178` §3, „Benannt statt gebaut“): die eigene Rolle des
Freigebenden (`SPEC-308` Nr. 3 d)), Selbstbenennung und Vorteil (Nr. 3 e)), Mehrnutzer- und Service-Account-Rechte
(Nr. 3 f), `SPEC-309` Nr. 8), `ROLE_IN_USE` (Nr. 4), Ruheeintrag, Neuberechnungsauftrag, Audit und Ereignisse (Nr. 5,
`SPEC-314` Nr. 4, 5), der Weg über Objekt- und Relationsports (Nr. 6), `AssignmentGate`, Funktionstrennung der
Zuweisung (`SPEC-309` Nr. 3 g) bis j)), Zeitsteuerung (`SPEC-315` Nr. 4 bis 7), `ACCESS_OFFER_IN_USE`, die
Zugriffsschranke (`SPEC-424` Nr. 2 bis 3) und das Mandanten-Szenario von `access-grant`. Gebaut wird je Eintrag, was
`AccessFixture` herstellt und wofür `ErrorCode` den Code führt; ein Eintrag, der einen Code oder Zustand verlangt, den
nur `wave-005-iam` bringt, steht mit diesem Träger im Teil-Vermerk; ein Eintrag, der eine Lücke der Spezifikation
berührt, wird eine Frage an den Architect.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Szenarien, die `slice-178` gebaut hat (Zugriff und Rollen, vier Ports) — sie bleiben; dieser Slice trägt nur,
  was dort mangels Festlegung als Teil-Vermerk oder „benannt statt gebaut“ steht. Die Nachzüge aus der Verifikation
  (Teil-Vermerke zu `commandId`, `SCHEDULED`, `REJECTED`, Titel und DoD) sind die Closure von `slice-178`.
- Die Szenarien der Governance-, Provisionierungs- und Bestandsaufnahme-Ports — `slice-194`, `slice-195`.
- Die Fehlercodes, die `ErrorCode` für Rollen, Zuweisungen und Angebote nicht führt (`ROLE_DEFINITION_INVALID`,
  `ROLE_CHANGE_PENDING`, `ROLE_APPROVAL_REQUIRED` und weitere) und die Umsetzung der Ports in `open-iam-access` —
  `wave-005-iam`; ein Fall nennt nur Codes, die `ErrorCode` führt.
- Eine Änderung des Lastenhefts — der Architect prüft es zuerst; braucht eine Lücke eine Zusage, die dort fehlt, ist
  das ein Change Request mit Version-Bump und eine eigene, reviewte Änderung, nicht Teil dieses Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Die Lücken 2 bis 4, 6 bis 12 und 14 aus §1 stehen fest (`SPEC-308`, `SPEC-309`, `SPEC-313`, `SPEC-314`,
      `SPEC-423`, `SPEC-424`, `SPEC-288`; Architect, Lastenheft zuerst, mit Lesart-Kennzeichnung je Lücke); Lücke 1
      steht offen und ist nicht Teil dieses Punktes (§3, Abstimmung mit `slice-183`); eine Lücke, die der Architect
      hinter den Port legt, steht mit dieser Angabe in §7.
- [x] Je Festlegung, die am Port sichtbar ist, ein Fall oder eine Schärfung eines Falls in `open-iam-testing` mit einer
      Verletzung, die ihn und nur die Szenarien färbt, die dieselbe Zusage prüfen oder deren Aufbau die Operation ruft;
      die Teil-Vermerke von `slice-178` fallen weg, wo die Festlegung sie schließt.
- [x] Je Eintrag der Liste „In Punkt 1“ ein Szenario mit Verletzung, soweit er ohne Entscheid des Architects baubar ist
      (`AccessFixture` stellt den Zustand her, `ErrorCode` führt den Code); jeder andere Eintrag steht im Teil-Vermerk
      ohne Slice-Kennung (der Code nennt keinen Träger, `AGENTS.md` §3.7) und mit seinem Träger in der Tabelle von §3
      (`wave-005-iam`, `slice-194`, `slice-195`; für die Reste von Lücke 1 der Slice, den §3 nennt) oder als Frage an
      den Architect.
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
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update (Architect) | die Festlegungen in `SPEC-299`, `SPEC-308`, `SPEC-309`, `SPEC-314`, `SPEC-423`, `SPEC-424`, `SPEC-288`; nicht dieser Lauf |
| `iam/testing/open-iam-testing/src/main` | update | Fälle der vier Ports, `AccessFixture`, Doubles und Szenarien der Liste „In Punkt 1“ |
| `iam/testing/open-iam-testing/src/test` | update | Katalog der Verletzungen je Festlegung und je Szenario, Mengengleichheit in den `ViolationTests` |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Entscheide des Architect zu Liefer-Punkt 1** (Lastenheft zuerst; Stellen in `spec/specification.md`; keine Lücke
liegt hinter dem Port, jeder Entscheid ist am Port sichtbar; eine Entscheidung mit Architektur-Wirkung gibt es nicht,
daher keine ADR). „Lesart“ heißt: Das Lastenheft schweigt, die Spezifikation legt fest und kennzeichnet es.

| Lücke | Stelle | Entscheid | Lesart |
|---|---|---|---|
| 1 | `SPEC-299` Nr. 2 d) | **offen**, gemeinsam mit Lücke 5 von `slice-183` (Form des Aufbaus, Mittel des Aufrufers) | — |
| 2 | `SPEC-308` Nr. 2 c) und f), `SPEC-423` Nr. 2 | `requestedBy` ist der Principal; ein anderer, auch derselben Person, ist `ACCESS_DENIED`; Reihenfolge Berechtigung, Existenz, Urheberschaft, Version, Zustand; Existenz des Vorschlags nach `SPEC-126` mit `role.read` bzw. `access.offer.read`, `propose`, `approve` machen ihn nicht lesbar (unbekannt ohne Lesen `ACCESS_DENIED`, auch bei `decide`); die Urheberschaft hinter der Existenz verrät nichts | ja |
| 3 | `SPEC-308` Nr. 2 e) | `OBJECT_VERSION_CONFLICT` bei `propose` (`UPDATE`, `DELETE`) und `withdraw`; bei `propose` nach Berechtigung und Existenz, vor `ROLE_CHANGE_PENDING` | ja |
| 4 | `SPEC-308` Nr. 2 e) | `baseVersion` ist `expectedVersion` ist die `version` der Rolle; bei `CREATE` fehlt beides | ja |
| 6 | `SPEC-314` Nr. 2 | `change` verlangt `role.read` | ja |
| 7 | `SPEC-309` Nr. 1 d), `SPEC-424` Nr. 1 f) | `version` ist 1 bei der Anlage, jeder Übergang und der Entzug erhöhen um 1 | ja |
| 8 | `SPEC-309` Nr. 4 | keine Lücke: Zeile `COMMAND` von `SPEC-402` Nr. 2, `origins` `[COMMAND]`, `actors` der Aufrufer | nein |
| 9 | `SPEC-309` Nr. 3 b), c), `SPEC-313` Nr. 1, `SPEC-314` Nr. 2 | unbekannte Rolle oder Identität (auch fremder Mandant) bei `assign` `OBJECT_NOT_FOUND`, ohne uneingeschränkte Leseberechtigung des Typs `ACCESS_DENIED`, auch eine nicht freigegebene Rolle; `assignments` einer unbekannten Identität wie der Bericht: mit `access.report.read` `OBJECT_NOT_FOUND`, ohne `ACCESS_DENIED`, ohne weitere Leseberechtigung; einer bekannten ohne Zuweisung leere Seite | ja |
| 10 | `SPEC-314` Nr. 2 und Nr. 8 e), `SPEC-288` | nur nicht beendete Zuweisungen in der Liste; `limit` nach `SPEC-288` (Gegenstand um die Listen der Governance-Ports erweitert), außerhalb `SCHEMA_VALIDATION_FAILED`, nach der Berechtigung der Operation und vor Existenz und Auswertung | ja |
| 11 | `SPEC-314` Nr. 3 | keine Lücke: Berechtigung vor Bedingung, `IDENTITY_CONTEXT_MISSING` hinter Existenz, Version und Zustand | nein |
| 12 | `SPEC-308` Nr. 2 d) | Form je Art, jede andere Kombination `SCHEMA_VALIDATION_FAILED` vor der Berechtigung | ja |
| 14 | `SPEC-423` Nr. 1 b) | `ACCESS_OFFER_INVALID` mit Pfad `relationTypeId`, vor `UNIQUENESS_VIOLATED` | ja |

Codes, die `ErrorCode` führt und die diese Entscheide tragen: `ACCESS_DENIED`, `OBJECT_NOT_FOUND`,
`OBJECT_VERSION_CONFLICT`, `SCHEMA_VALIDATION_FAILED`; `ACCESS_OFFER_INVALID` führt es nicht (Lücke 14: Teil-Vermerk
`wave-005-iam`). Die Fälle von `slice-178` widersprechen keinem Entscheid (gegen den Code gelesen); nachzuziehen
sind die Gegenprobe zu Lücke 2 (Principal derselben Person), die Beendeten in der Liste (`ASG-SC-07`) und die Codes
in `ROL-SC-05`, `ROL-SC-07`, `ASG-SC-02` und `ASG-SC-07`.

**Nachzug nach Review und Zweitlesen** (Spezifikation: Existenz des Vorschlags `SPEC-308` Nr. 2 f), `SPEC-313` Nr. 1,
`SPEC-314` Nr. 2, Nr. 3 und Nr. 8 e), `SPEC-288`, `SPEC-423` Nr. 2): `decide` einer unbekannten `changeId` ist ohne
`role.read` bzw. `access.offer.read` `ACCESS_DENIED` (Lesart: das Lastenheft nennt kein Lesen für Freigeben); der
Orakel- und der Verletzungsfall von `ROL-SC-07` und `OFR-SC-07` zieht der Implementer danach nach.
`assignments` folgt dem Bericht: `access.report.read` allein genügt für `OBJECT_NOT_FOUND`, ohne sie
`ACCESS_DENIED` (`ASG-SC-07` hielt die strengere Lesart). Der Satz „steht sie dort hinter Existenz, Version und
Zustand“ in `SPEC-314` Nr. 3 meint die Bedingung.

**Liste „In Punkt 1“: entschieden die Spezifikation, baubar oder Träger** (Vermerk für Punkt 2 und 3):

| Eintrag | Spezifikation | Baubar mit `AccessFixture` und `ErrorCode` | Sonst |
|---|---|---|---|
| eigene Rolle des Freigebenden (`SPEC-308` Nr. 3 d)) | entscheidet | ja für die nicht beendete und die beendete Zuweisung, auch einer verantworteten Dienstidentität (Fixture braucht die Zuweisung; `FOUR_EYES_VIOLATION`) | Halter einer offenen Anfrage: `slice-194` |
| Selbstbenennung und Vorteil (Nr. 3 e)) | entscheidet | nein: `SELF_APPOINTMENT_REJECTED` fehlt in `ErrorCode`; der Vorteil gilt mit der ausgelieferten Policy | `wave-005-iam` |
| Mehrnutzer- und Service-Account-Rechte (Nr. 3 f), `SPEC-309` Nr. 8) | entscheidet | nein: Ziel mit Abbildung nicht herstellbar, `ROLE_APPROVAL_REQUIRED` fehlt | `wave-005-iam`, `slice-195` |
| `ROLE_IN_USE` (Nr. 4) | entscheidet | nein: Code fehlt; Zuweisung als Zustand wäre herstellbar | `wave-005-iam` |
| Ruheeintrag (Nr. 5) | entscheidet | nein: keiner der vier Ports liest ihn | Szenarien der Ports der Identität |
| Neuberechnungsauftrag, Audit, Ereignisse (Nr. 5, `SPEC-314` Nr. 4, 5) | entscheidet | erst nach Lücke 1: Mittel, den Zustand zu lesen, und `IamBackgroundWorkPort` (`SPEC-531`, `ROLE_RECALCULATION`) im Aufbau | Lücke 1 |
| Weg über Objekt- und Relationsports (Nr. 6) | entscheidet | nein: `MANAGED_TYPE_WRITE_REJECTED` fehlt, Aufbau ohne `ObjectCommandPort` | `wave-005-iam` |
| `AssignmentGate` | entschieden: kein Port nach `SPEC-299` Nr. 1 b), `SPEC-314` Nr. 1 | **entfällt** als Szenario dieses Slice | geprüft von den Fällen der Umsetzung |
| Funktionstrennung der Zuweisung (`SPEC-309` Nr. 3 g) bis j)) | entscheidet | `i` Selbstzuweisung: gebaut (`ASG-SC-02`); `g`, `h`, `j`: nein, `SOD_CONFLICT` fehlt, Regelpaket und Ausnahme nicht herstellbar, `RULE` über `assign` nicht erreichbar | `wave-005-iam`, `slice-194` |
| Zeitsteuerung (`SPEC-315` Nr. 4 bis 7) | entscheidet | erst nach Lücke 1: verstellbare Uhr und `IamBackgroundWorkPort` (`ASSIGNMENT_DUE`) im Aufbau | Lücke 1 |
| `ACCESS_OFFER_IN_USE` | entscheidet | nein: Code fehlt, offene Anfrage nicht herstellbar | `wave-005-iam`, `slice-194` |
| Zugriffsschranke (`SPEC-424` Nr. 2 bis 3) | entscheidet | nein: Weg über Relationsports ohne `ObjectCommandPort` im Aufbau, Codes fehlen | `wave-005-iam` |
| Mandanten-Szenario von `access-grant` | entscheidet (`SPEC-300` Nr. 6: wie unbekannte `grantId`) | erst nach Lücke 1 (Berechtigung an Quellobjekt, Art und Ziel); `ACCESS_NOT_GRANTED` fehlt | `wave-005-iam`, Lücke 1 |

**Abstimmung mit `slice-183`:** Lücke 1 und Lücke 5 von `slice-183` entscheiden dieselbe Stelle (`SPEC-299` Nr. 2 d),
`SPEC-304` Nr. 1) und sind nicht getrennt zu treffen; sie bleiben offen, bis ein Lauf beide entscheidet. Drei Einträge
der Liste hängen an Lücke 1 (Audit und Ereignisse, Zeitsteuerung, Mandanten-Szenario), ebenso die Bindung der
Berechtigung von `GRT-SC-03` an Quellobjekt, Art und Ziel.

**Träger der Reste von Lücke 1:** `slice-183` entscheidet allein die Form des Aufbaus und baut die Reste nicht
(`slice-199` nennt die Zeitsteuerung nur für zwei Ports der Governance). Die vier Reste (Neuberechnungsauftrag, Audit
und Ereignisse der vier Ports; Zeitsteuerung der Zuweisung und des Zugriffs; Mandanten-Szenario von `access-grant`;
Bindung der Berechtigung von `GRT-SC-03`) baut ein Slice in `open/`, den der Lauf nach dem Entscheid zu Lücke 5 von
`slice-183` anlegt; seine Kennung trägt §7 `Folge-Slices:` ein, und ohne sie geht dieser Slice nicht nach `done/`. Die
Teil-Vermerke im Code nennen keine Slice-Kennung (`AGENTS.md` §3.7). Die Reste mit `wave-005-iam` werden baubar, sobald
`ErrorCode` den Code der Spalte „Sonst“ führt; die Umsetzung deklariert ihn vor der ersten Verwendung (`SPEC-314`
Nr. 8 b)), darunter `ACCESS_OFFER_INVALID` (steht in der Codeliste, nicht in `ErrorCode`).

**Akzeptierte Negative** (kein Träger nötig): die `version` eines Zugriffs liest keine Operation, sie ist nur über
`OBJECT_VERSION_CONFLICT` prüfbar (bestehende Lesart, kein Fall wäre mehr als diese Probe); die Reihenfolge mehrerer
Verstöße von `ACCESS_OFFER_INVALID` untereinander ist nicht zugesagt und kein Fall pinnt sie; die Lesart „ein Wert, der
nicht stehen soll, wird abgewiesen“ (`SPEC-308` Nr. 2 d)) verengt kein Kriterium des Lastenhefts und braucht keinen
Change Request; die doppelte Überschrift `### SPEC-367` gehört dem Gebiet der Bestandsaufnahme, nicht diesem Slice.

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken 2 bis 4, 6 bis 12 und 14
(Lücke 1 steht offen, §3),
`slice-178` liegt in `done/`, und kein Slice, der dieselben Dateien in `open-iam-testing` ändert (`slice-183`,
`slice-194`, `slice-195`), liegt in `in-progress/`. Der Slice geht `slice-147` voraus, damit der Signaturstand keine
ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei der vier Ports, oder die
  Szenarien der Liste „In Punkt 1“ brauchen mehr als einen Zustand, den `AccessFixture` nicht herstellt; der Slice teilt
  sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Fall von
  `slice-178` sie auslässt oder liest, und ändert damit eine `SPEC-*` der Fälle.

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

- Der Architect entscheidet eine Lücke anders, als ein Fall von `slice-178` sie auslässt oder liest; Fälle und Doubles
  von `slice-178` sind dann nachzuziehen — **Ausgang:** eingetreten. Die Festlegung zu `decide` einer unbekannten
  Kennung ohne Lesen (`ROL-SC-07`, `OFR-SC-07`) und die Liste `assignments` (`ASG-SC-07`) widersprachen den Fällen von
  `slice-178`; beide sind samt Doubles nachgezogen.
- Eine Festlegung ist am Port nicht sichtbar oder verlangt Zustand, den `AccessFixture` nicht herstellt; sie steht als
  Teil-Vermerk statt als Fall — **Ausgang:** eingetreten. Die nicht freigegebene Rolle bei `assign` (`ASG-SC-02`) und
  `ACCESS_OFFER_INVALID` (`OFR-SC-10`) stehen als Teil-Vermerk; die Reste von Lücke 1 (Zustand lesen, Zeitsteuerung,
  Mandanten-Szenario, Berechtigung von `GRT-SC-03`) trägt [slice-202](../in-progress/slice-202-reste-der-ports-von-zugriff-und-rollen-zustand-lesen-zeitsteuerung-mandanten-szenario-und-grant-berechtigung.md).
- Ein Eintrag der Liste „In Punkt 1“ verlangt einen Fehlercode, den `ErrorCode` erst mit `wave-005-iam` führt; sein
  Szenario läuft erst dann, und der Teil-Vermerk nennt den Träger — **Ausgang:** eingetreten. Selbstbenennung,
  Mehrnutzer-Rechte, `ROLE_IN_USE`, Weg über Objekt- und Relationsports, `SOD_CONFLICT`, `ACCESS_OFFER_IN_USE` und
  Zugriffsschranke stehen als Teil-Vermerke; der Träger `wave-005-iam` (bzw. `slice-194`, `slice-195`) steht in der
  Tabelle von §3, nicht im Code.
- Zwei Lesarten der Spezifikation stehen offen gegen Wortlaut und Lastenheft: die Entscheidung von `decide` ohne
  `role.read` gegen die Existenzaussage von `SPEC-126` (V-3 der Verifikation) und die zwei Lesarten mit neuer Zusage
  ohne Kriterium im Lastenheft, Zurückziehen allein durch `requestedBy` und Abweisung eines Werts, der nicht stehen
  soll (V-8) — **Ausgang:** weiter offen; Träger ist die Entscheidung des Operators über die Lesart, ein Change
  Request am Lastenheft folgt allein, wenn er sie zusagen will.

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

- **Was hat funktioniert:** Bau (Implementer-Subagent), Review, Zweitlesen der Spezifikation (andere Maschine) und
  Verifikation je in frischem Kontext. Die Verifikation fuhr den Ausgangsstand grün (671 Tests) und färbte mit drei von
  vier Mutationen genau die erwarteten Szenarien. Der Review fand das `decide`-Orakel (F-1), das strenger war als
  `SPEC-126`; die Spezifikation wurde vor dem Code nachgezogen, nicht der Fall gegen sie gebaut.
- **Was ging anders als geplant:** Lücke 1 steht offen statt festgestellt (Plan-Änderung nach dem Review, DoD und
  Start-Trigger sind angeglichen), und ihre Reste trägt `slice-202`. Die Verifikation fand die Reihenfolge von `limit`
  ohne Fall (V-1) und `revoke` mit kleinerer `expectedVersion` ohne Fall (V-6); beide behob der Implementer in
  `1ddb40b3`. **Vorbehalt:** Diese Nacharbeit hat kein Verifier nachgelesen; die Mutation M4 lief nach ihr nicht neu.
  V-4 ist mit dem Wortlaut von DoD Punkt 3 nachgezogen, V-2 mit dem Verweis in Lücke 5 von `slice-183`.
- **Beleg der Durchstiche (V-5):** `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`
  endeten nach dem Bericht des Implementers mit Exit 0 auf dem Stand vor dem Rebase (`a939365c`, Vorgänger auf dem
  Hauptzweig: `0fda50ab`). Danach änderten sich in diesem Slice allein die Entwicklerdoku (`6a7057cc`), der Stempel
  (`72eec29b`) und Testkit-Code samt Stempel (`1ddb40b3`). Der Beleg ist ein **Bericht des Implementers**
  (Logdateien im Scratchpad, ohne Commit); der Verifier fuhr die Durchstiche nicht, und dieser Lauf auch nicht.
- **Berichte:** [Review](../../../reviews/2026-12-04-slice-197.md),
  [Zweitlesen der Spezifikation](../../../reviews/2026-12-04-slice-197-spec-zweitlesen.md),
  [Verifikation](../../../reviews/2026-12-04-slice-197-verifikation.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Legt die
  Spezifikation in einem Slice eine Reihenfolge fest (`limit` nach der Berechtigung und vor Existenz und Auswertung),
  bekommt sie im selben Slice je Nachbar einen Fall, der sie vertauscht färbt, oder einen namentlichen Teil-Vermerk;
  eine Festlegung, die der Architect trifft, ist erst mit ihrem Folge-Fall im Slice getragen, nicht mit der Zeile in der
  Spezifikation. Der Verifier fand beides, die Reihenfolge ohne Fall und die Festlegung ohne Folge-Fall, erst nach dem
  Review. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Auftreten eine Datei `evidence/slice-197.md` unter
  `BEO-ALL/pflichtfall-widerspricht-der-zusage` (Review F-1, V-3), `BEO-ALL/dod-sagt-ungebautes-zu` (F-2, V-4),
  `BEO-ALL/spec-luecke-ohne-traeger` (F-3, V-2), `BEO-ALL/auslassung-ohne-benennung` (F-4, V-1),
  `BEO-ALL/kommentar-beschreibt-nicht-den-code` (F-5), `BEO-ALL/tragende-stelle-ohne-fall` (F-6, V-6),
  `BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle` (F-7, F-9), `BEO-ALL/beleg-und-gelaufener-stand-getrennt`
  (V-5) und `BEO-ALL/kennung-doppelt-ohne-gate` (F-12, V-7). Kein Zähler gesetzt. Mit mindestens drei Dateien und noch
  ohne Ausgang stehen `pflichtfall-widerspricht-der-zusage` und `spec-luecke-ohne-traeger`; die Welle-Closure liest
  sie. Ohne eigenen Eintrag bleibt die Lesart „Wert, der nicht stehen soll“ (F-10, V-8): INFO, im Plan als
  akzeptiertes Negativ geführt.
- **Folge-Slices:** [slice-202](../in-progress/slice-202-reste-der-ports-von-zugriff-und-rollen-zustand-lesen-zeitsteuerung-mandanten-szenario-und-grant-berechtigung.md)
  (Reste von Lücke 1);
  [slice-183](../done/slice-183-luecken-der-iam-vertragsfaelle-architect-entscheid-danach-faelle.md) (Lücke 5, jetzt gemeinsam mit Lücke 1 zu entscheiden); [slice-200](../open/slice-200-luecken-der-governance-ports-vertretung-ausnahme-bericht-architect-entscheid-danach-faelle.md)
  (Punkt 12: doppelte Überschrift `### SPEC-367`, V-7). Offene Fragen an den Operator ohne Slice: V-3 (Entscheidung von
  `decide` ohne `role.read` gegen die Existenzaussage von `SPEC-126`) und V-8 (zwei Lesarten mit neuer Zusage ohne
  Kriterium im Lastenheft), siehe §6.
- **Risiken aus §6:** Die drei Risiken des Slice sind eingetreten und tragen ihre Ausgänge in §6; die vierte Zeile
  (Lesarten V-3, V-8) steht weiter offen mit dem Operator als Träger.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (offen): die Liste „In Punkt 1“
von `slice-178` hat hier ihren Träger; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Architect-Fragen
von `slice-178` stehen hier, nicht als „Architect-Slice folgt“; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen):
ein Orakel bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
