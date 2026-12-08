# Slice slice-205: Lücken der Ports von Provisionierung und Zielkonfiguration – Architect-Entscheid, danach Fälle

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
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`),
[ADR-0067](../../adr/0067-port-module-und-domain-modelle.md).

**Berührte Spec-Stellen:** `SPEC-408` · `SPEC-483` · `SPEC-119` · `SPEC-348` · `SPEC-288` · `SPEC-314` · `SPEC-126`

**Verantwortlich:** Codex (Zweig `slice-205`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-195` bei `TargetMappingPort`, `TargetAdoptionPort` und `ProvisioningOrderPort` als
„Architect-Frage, Träger offen“ führte, stehen — soweit sie Lücken sind — in der Spezifikation fest, und Fälle, Doubles
und Teil-Vermerke in `open-iam-testing` folgen ihr, soweit die Festlegung am Port sichtbar ist. Der Architect
entscheidet je Lücke, das Lastenheft zuerst
([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)); wo es schweigt, schärft die
Spezifikation und kennzeichnet die Lesart. Quelle der Fragen 1 bis 10 ist §3 „Architect-Fragen“ von `slice-195` samt
der Verifikation (V-2, V-3, V-4); die Nummern sind die dort geführten, der Wortlaut ist übernommen. Quelle der
Fragen 11 bis 22 ist §3 „Architect-Fragen“ von `slice-204` (dort die Nummern 10 bis 19, hier um eins verschoben, weil
Nummer 10 schon belegt ist; dort sind 21 und 22 schon mit diesen Nummern geführt):

1. Reihenfolge von Berechtigung, `limit` und Existenz bei `list` und `readDerivation` (`SPEC-288` führt diese Listen
   nicht, `SPEC-314` Nr. 8 e) gilt für die Ports der Governance); `POR-SC-02` und `-03` halten sie als Teil-Vermerk.
3. `SPEC-408` Nr. 3 bindet `openChange` an die `PENDING`-Änderung der Art des Ports. Der Fall prüft `null`, wenn
   die Änderung dieser Art abgeschlossen ist. Die Fälle für dieselbe und für die andere offene Art bleiben erhalten.
4. `REJECT` durch den Vorlegenden: `SPEC-408` Nr. 5 c) nennt keinen Personenvergleich, `SPEC-348` Nr. 8 nennt
   „Freigebender“.
5. `version` einer beendeten Änderung nach einem Übergang: nicht lesbar, die Zustandsabweisung nutzt die Version und
   die nächsthöhere.
6. `TARGET_CHANGE_PENDING`, `TARGET_CHANGE_STATE_INVALID`, `PROVISIONING_ORDER_STATE_INVALID`,
   `PROVISIONING_RESUME_REJECTED`: `ErrorCode` führt sie nicht; die Fälle prüfen die Abweisung ohne Code.
7. `decide` erhöht die `version` des Auftrags: `SPEC-483` Nr. 5 nennt es nicht, es folgt aus dem Compare-and-Set;
   `POR-SC-04` nimmt es an.
8. Eine offene Änderung der Erstübernahme verfällt auch bei schon ausgeschalteter Einstellung: `SPEC-408` Nr. 4 a)
   nennt für diesen Fall allein, dass die Version bleibt; `ADP-SC-10` nimmt es an.
9. Zweite `PERSON`-Identität derselben Person bei `ProvisioningOrderPort.decide` auf einen Auftrag zur eigenen Person
   (Verifikation von `slice-195`, V-4): Schließt `SPEC-348` Nr. 13 („jede Regel, die zwei Handelnde unterscheidet oder
   einen Betroffenen ausschließt“) die Regel von `SPEC-119` Nr. 3 e) ein, oder gilt allein die Aufzählung, die
   `SPEC-119` nicht nennt? Für Abbildung und Erstübernahme ist der Fall gebaut (`SPEC-408` Nr. 6); bei `decide` prüft
   `POR-SC-05` allein die Identität des Aufrufers.
10. Die übrigen Zeilen „Architect-Frage, Träger offen“ aus §3 von `slice-195`: Fehleinträge der Neuableitung
    (`failures`, `QUARANTINED`, `resumeDerivation` mit Wirkung), Audit, Ereignisse, Systemkontext, Wiederholung nach
    Abweisung, Berechtigung je Auftrag am Quellobjekt bei `decide`. Der Architect nennt je Punkt, ob die Spezifikation
    ihn schon festlegt (dann fehlt nur der Fall) oder eine Lücke bleibt.
11. `resumeTarget` (`slice-204` Nr. 10): Form der Berechtigung `provisioning.order.decide` als `ANY_OF_TYPE` je
    `sourceTypeId` der Abbildung (`SPEC-483` Nr. 6 a)); `SecurityContext.permissions` ist flach, die Fälle fahren
    allein Ziel mit und ohne Abbildung.
12. `resumeTarget` (Nr. 11): Die Ordnung von `items` legt Nr. 6 nicht fest.
13. `resumeTarget` (Nr. 12): ein Principal mit `provisioning.order.decide` ohne `provisioning.order.read` und ein
    Auftrag, den er entscheiden, aber nicht lesen darf: aufgenommen oder nicht, und ob in `items` (Nr. 6 b), e)).
14. `resumeTarget` (Nr. 13): Bedingung nach `SPEC-348` Nr. 2 bei leerer Menge; Nr. 6 f) nennt sie nicht.
15. `resumeTarget` (Nr. 14): `version` der aufgenommenen Aufträge, wie Frage 7 bei `decide`.
16. `releasableTargets` und `confirmAccountRelease` (Nr. 15): Ziele mit bestehender Freigabe in der Liste; ein zweites
    Bestätigen derselben Identität mit anderer `commandId` (`SPEC-483` Nr. 9 d) „je Ziel eine Freigabe“, Nr. 10
    „genau die Ziele nach Nr. 9 b)“).
17. `confirmAccountRelease` (Nr. 16): `targetIds` mit doppelten Kennungen, und ob die Reihenfolge der Liste zählt
    (Nr. 9 b) „genau die Ziele“).
18. `releasableTargets` (Nr. 17): „aufsteigend nach `targetId`“ (Nr. 10): Bytefolge, Kollation oder Groß- und
    Kleinschreibung; die Fälle fahren kleingeschriebenes ASCII, dessen Textordnung von der Zahlenordnung abweicht.
19. `confirmAccountRelease` (Nr. 18): Identität in `PLANNED` oder einem anderen Zustand außer `DELETED`; der Aufbau
    führt `ACTIVE` und `DISABLED` mit `LEFT`.
20. `releasableTargets` und `confirmAccountRelease` (Nr. 19): auf einzelne Objekte eingeschränkte Berechtigung;
    `SPEC-126` verlangt dann `ACCESS_DENIED` statt `OBJECT_NOT_FOUND`, `SecurityContext.permissions` ist flach.
21. `confirmAccountRelease` (`slice-204` Nr. 21): ob die Freigabe Ziele, Paare und `account` unverändert lässt
    (`SPEC-483` Nr. 9 e) „ändert nichts in den Zielen, an Aufträgen oder an `account`“); die Fixture liest weder Ziel
    noch Paar nach dem Bestätigen, kein Fall prüft es.
22. `confirmAccountRelease` (`slice-204` Nr. 22): `confirmedBy` der Freigabe ist die `principalId` des Aufrufers
    (Lesart; Nr. 9 d) nennt das Feld ohne Inhalt, `ActorRecord` führt Issuer, `principalId` und Identität).

**Vorprüfung der Fragen 11 bis 22 gegen die Spezifikation** (Lesung des Planners, keine Entscheidung): Lücken im Sinn
von oben sind 12 (Nr. 6 führt keine Ordnung, `list` Nr. 4 ordnet nach `orderId`), 14 (Nr. 6 f) schweigt zur leeren
Menge nach a)), 15 (Beginn und Schritt von `version`, vgl. `slice-197`), 16 (Nr. 9 b) „nicht neu freigegeben“ nennt
die Wiederholung nicht), 17 („genau die Ziele“ nennt Duplikate nicht) und 18 (`SPEC-483` Nr. 10 nennt keine
Ordnung des Textes). Die Spezifikation liest schon: 11 (a) nennt `ANY_OF_TYPE` je `sourceTypeId`; offen ist allein, wie
der flache `SecurityContext` es zeigt, also eine Frage an den Aufbau, nicht an die Spezifikation), 13 (Nr. 6 e) „items
nennt allein die lesbaren“ und b) „je Auftrag die Berechtigung“ tragen die Lesart: aufgenommen, in `items` nur
lesbare), 19 (Nr. 9 b) „Die Identität ist `DELETED` … sonst `ACCOUNT_RELEASE_INVALID`“; es fehlt der Fall für `PLANNED`)
und 20 (`SPEC-126` entscheidet; offen ist wieder der flache Kontext). Zu 21 und 22 gegen `SPEC-483` Nr. 9: 21 ist
keine Lücke der Festlegung — Nr. 9 e) schließt Änderungen an Zielen, Aufträgen und `account` ausdrücklich aus; es
fehlt der Fall, und offen ist allein, ob das Paar über den Port beobachtbar ist (sonst Teil-Vermerk). 22 ist eine
Lücke: Nr. 9 d) nennt `confirmedBy` ohne Typ und Inhalt, während `SPEC-348` Nr. 4 den `ActorRecord` des Principals
führt; die `principalId` des Aufrufers ist die Lesart des Doubles. Der Architect bestätigt oder verwirft je Frage.

**Teil-Vermerk-Träger ohne Eintrag in `ErrorCode`.** `ACCOUNT_RELEASE_INVALID` und `PROVISIONING_RESUME_REJECTED`
stehen in `SPEC-483` Nr. 7, fehlen aber in `ErrorCode` (Träger: `wave-005-iam`, Umsetzung in `open-iam-provisioning`);
dieser Slice führt sie als Träger der Teil-Vermerke von `POR-SC-07` bis `POR-SC-16` (Fragen 14, 15, 17, 19): Ein Fall
prüft die Abweisung ohne Code, der Vermerk nennt den Code, den die Spezifikation verlangt. Frage 6 entscheidet das
Muster für alle vier fehlenden Codes zugleich.

Die Nummer 2 der Fragen aus `slice-195` ist **von der Spezifikation entschieden** (`SPEC-126`, `SPEC-483` Nr. 5:
Berechtigung vor Existenz): Kein Architect-Anlass, der Fall für `decide` und `resumeDerivation` — eine unbekannte
Kennung ohne Berechtigung ist `ACCESS_DENIED`, vor jeder Aussage über Existenz — gehört in die Fälle (Punkt 2 der DoD).
Baut `slice-195` den Fall in seiner Nacharbeit schon (Verifikation V-3), entfällt er hier.

**Vorprüfung gegen die Spezifikation** (Lesung des Planners; der Architect entscheidet über die offenen Fragen):
Frage 3 ist nach `SPEC-408` Nr. 2 bis 4 festgelegt. Bei den übrigen Fragen fehlt die jeweils benannte Festlegung.
Frage 9 entscheidet erst die Lesart des Architects; der Planner schlägt keine vor, weil die Aufzählung in
`SPEC-348` Nr. 13 auch Fälle nennt, die ihr erster Satz allein schon trüge.

**Geprüft vor dem Schnitt, nicht doppelt getragen:**

- `slice-200` trägt die elf Fragen der Governance-Ports; Frage 9 dort (Voreinstellung und Obergrenze von `limit`,
  `SPEC-288`) und Frage 1 hier fallen in dieselbe Klasse (Listen mit `limit`), und der Entscheid kann beide zugleich
  beantworten. `slice-200` Frage 3 (Code bei unbekannter Kennung) ist verwandt mit der Klärung am Ende der Fragen,
  die Kennungen sind verschieden.
- `slice-197` (`done/`) hat Frage 7 (Beginn und Schritt von `version`) und Frage 10 (`SPEC-288`) für die Ports von
  Zugriff und Rollen behandelt: Der Architect liest dort zuerst, ob dieselbe Regel die Fragen 5 und 7
  (`version` einer beendeten Änderung, `version` nach `decide`) und Frage 1 trägt, bevor er eine zweite Regel setzt.
- `slice-204` trägt die übrigen Operationen von `ProvisioningOrderPort` (`InventoryPort` geht an dessen Folge-Slice)
  und schließt die Fragen 1 bis 22 ausdrücklich aus; die Fragen 11 bis 22 nennt er in §3 mit diesem Slice als Träger;
  was der Lauf dort an weiteren Lücken findet, steht in dessen §7.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Neue Abläufe außerhalb der geklärten Fragen. Der Slice schärft die bestehenden Szenarien aus `slice-195` und
  `slice-204` zu den Fragen 1, 3 bis 9 und 11 bis 22 sowie zur Berechtigung vor Existenz bei `decide` und
  `resumeDerivation`.
- Die Szenarien von `InventoryPort` trägt der Folge-Slice von `slice-204` (§4 der Welle) mit eigenem Aufbau für Konten
  und Bestandsaufnahme-Läufe. Dessen §7 hält die dabei gefundenen Lücken.
- Fehlercodes, die `ErrorCode` nicht führt, und die Umsetzung der Ports in `open-iam-provisioning` — `wave-005-iam`;
  ein Fall nennt nur Codes, die `ErrorCode` führt (Frage 6 entscheidet, ob die Fälle bei der Abweisung ohne Code
  bleiben).
- Szenarien zu den Punkten aus Frage 10, die die Spezifikation schon festlegt — sie sind neue Szenarien, keine Fälle zu
  einer Lücke; der Planner legt dafür bei der Closure einen Folge-Slice an (Datei in `open/`), sobald der Architect
  sie benennt.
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

- [x] Die Fragen 1, 3 bis 22 aus §1 sind entschieden — als Festlegung in `SPEC-408`, `SPEC-483`, `SPEC-119`,
      `SPEC-348`, `SPEC-288` und `SPEC-314` oder als bestätigte Lesart (Architect, Lastenheft zuerst, mit
      Lesart-Kennzeichnung je Lücke); eine Lücke, die der Architect hinter den Port legt, steht mit dieser Angabe in
      §7. Frage 2 ist von der Spezifikation entschieden (`SPEC-126`, `SPEC-483` Nr. 5) und braucht keinen Entscheid.
- [x] Je Festlegung, die am Port sichtbar ist, ein Fall oder eine Schärfung eines Falls (`MAP-SC`, `ADP-SC`, `POR-SC`)
      in `open-iam-testing` mit einer Verletzung, die ihn und nur die Szenarien färbt, die dieselbe Zusage prüfen; dazu
      der Fall „unbekannte Kennung ohne Berechtigung ist `ACCESS_DENIED`“ für `decide` und `resumeDerivation`; die
      Teil-Vermerke und Lesarten von `slice-195` und `slice-204` fallen weg, wo die Festlegung sie schließt; wo ein
      Code fehlt (`ACCOUNT_RELEASE_INVALID`, `PROVISIONING_RESUME_REJECTED`), bleibt der Vermerk (§1).
- [x] Doku und Register: Teil-Vermerke in `docs/developer/bauen-und-testen.md`, die Zeile von `make contract-test` in
      `harness/README.md` bei geänderter Bindung.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `spec/specification.md` | update (Architect) | die Festlegungen in `SPEC-408`, `SPEC-483`, `SPEC-119`, `SPEC-348`, `SPEC-288`, `SPEC-314`; nicht dieser Lauf |
| `iam/testing/open-iam-testing/src/main` | update | Szenarien `MAP-SC`, `ADP-SC`, `POR-SC` und die Fixtures, soweit eine Festlegung sie ändert; Teil-Vermerke |
| `iam/testing/open-iam-testing/src/test` | update | Doubles der drei Ports, Kataloge und Mengengleichheit in `ViolationTests` je Festlegung |
| `docs/developer/bauen-und-testen.md`, `harness/README.md` | update | Teil-Vermerke und Zeile von `make contract-test`, soweit die Bindung sich ändert |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Die Festlegung liegt auf `main` in `f1ad3bd4`, für `openChange` in `81563eb3`.
Die Vertragsfälle bleiben in `open-iam-testing`.

| Sicht oder Übergang | Fälle und Gegenproben |
|---|---|
| Abbildung und Erstübernahme | `MAP-SC`/`ADP-SC` belegen offene Änderung, Start- und Endversion, Selbstablehnung und Berechtigung vor `limit` vor Ziel. `ADP-SC-10` beobachtet den Verfall auch bei bereits ausgeschalteter Erstübernahme. Der vorhandene Aufbau trägt beide Ports. |
| Aufträge | `POR-SC-02` bis `-09` belegen Berechtigung am gemeinsamen Quelltyp, begrenzte Rechte, geordnete Ergebnisse, Version und die aktive Identität bei leerer Menge. Der Aufbau für unterscheidbare Typen gehört allein zu `ProvisioningOrderPort`. |
| Kontofreigaben | `POR-SC-11` bis `-16` belegen Byteordnung, wirksame Freigabe, Duplikate, geordnete Wiederholung und beschränkte Rechte. Ein optionaler Zusatz hält die beobachtbare Projektion von `ActorRecord` und unveränderten Daten. |

Die Typfälle brauchen ihr Aufbaumittel. Fehlt es, ist der Fall nicht ausführbar. Das Zusatzinterface zur Beobachtung
lässt die Aufrufe des bisherigen `ReleaseRecord` bestehen und benennt die ausgelassene Beobachtung im Teil-Vermerk.
Die Gegenproben prüfen die betroffene Zusage bei sonst gültigem Aufbau. Die Kataloge halten die erwartete Fallmenge.
Die im Kopf genannten Anforderungen werden so am Driving Port geprüft. Die Grenzen für Zielaufrufe,
Produktionsaudit, Quarantäne der Neuableitung und Fehlercodes stehen in §1. Die zusätzlichen Szenarien aus
Frage 10 folgen im vorgesehenen Folge-Slice.

## 4. Trigger

<!-- BEDIENHINWEIS: Beispiele — "Wenn Welle X done." / "Wenn Carveout CO-NN
aufgeloest." -->

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` entscheidet die Fragen 1, 3 bis 22,
`slice-195` und `slice-204` liegen in `done/`, und kein Slice, der dieselben Dateien in `open-iam-testing` ändert
(`slice-199`, `slice-200`, `slice-201`, `slice-202`), liegt in `in-progress/`. Der Slice geht `slice-147` voraus, damit
der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als einen der drei Ports in der
  Form des Aufbaus; der Slice teilt sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als ein Fall von
  `slice-195` sie auslässt oder liest, und ändert damit eine `SPEC-*` der Fälle, oder `slice-143` ändert eine
  Signatur nach.

## 5. Closure-Trigger

<!-- BEDIENHINWEIS: z.B. "DoD vollstaendig + PR gemerged + Closure-Notiz
geschrieben." -->

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Festlegung ändert ein Szenario von `slice-195` — **Ausgang:** eingetreten und behoben. Die Fälle
  unterscheiden Eigenablehnung und Vieraugen-Freigabe sowie die beiden Leserechte der Neuableitung.
- Eine Festlegung ist am Port nicht sichtbar — **Ausgang:** weiter offen für die im Bericht genannten
  Produktionswirkungen und Felder. Für die beobachtbare Endversion dient die nächste Konfliktprobe. Die optionale
  Beobachtung der Freigabe erfasst den handelnden Principal und die tatsächlich sichtbaren Ziel- und Kontodaten.
- Datensatz- und Fehlerreihenfolge unterscheiden sich von `slice-197` und `slice-200` — **Ausgang:** entfallen.
  Die Fälle verwenden die jeweils spezifizierten Leserechte, Versionen und fachlichen Zustände.
- Eine Festlegung ändert ein Szenario von `slice-204` — **Ausgang:** eingetreten und behoben. `POR-SC-07` bis
  `POR-SC-16` prüfen die Ordnung, Versionsgrenze, Zustände und Zeitabschnitte der ausgeführten Operationen.
- Unbekannte Kennung ohne Berechtigung könnte doppelt belegt sein — **Ausgang:** entfallen. Die bestehenden
  Fallkennungen und bereits vorhandenen positiven und negativen Aufbauten werden fortgeführt.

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

- **Was hat funktioniert:** Die Vertragsfälle unterscheiden Datenzugriff, Typentscheidung und Objektberechtigung.
  Die leere Auftragsmenge setzt eine berechtigte Quelle voraus. Getrennte Quellobjekte desselben Typs belegen
  die beiden eigenständigen Leserechte. Kontofreigaben werden als Zielmenge beobachtet, während die Befehlswiederholung
  die geordnete Eingabe berücksichtigt. Die autorisierte Person entscheidet über den Auftrag einer eigenständigen
  Identität mit gleich lautendem Personenmerkmal, wenn keine kanonische Verbindung besteht. Die Beobachtungs-Fixture
  kontrolliert den handelnden Principal und die aufgesetzten Daten von Ziel, Paar und Konto.
- **Was ging anders als geplant:** Der Review entkoppelte Typberechtigung von gespeicherten Aufträgen und erweiterte die
  beobachteten Felder der Kontofreigabe. Die Gegenproben unterscheiden ein leeres fachliches Resultat von einem
  fehlenden Recht und verändern einzelne Werte bei unveränderter Existenz.
- **Nachweis:** `make gates` endete auf `136b529a` mit Exit 0. Die drei Durchstiche liefen auf dem
  Vorgänger `567519d0` erfolgreich. Bis zum Gate-Stand änderten sich in `open-iam-testing` nur
  `ProvisioningOrderContract.kt`, `ProvisioningOrderCatalog.kt`, `MemoryProvisioningOrders.kt` und das
  KDoc in `AccessFixture.kt`. Die Belegdateien schrieb der jeweilige Gate-Lauf.
  [Erstreview](../../../reviews/2026-12-08-slice-205-code-review.md) ·
  [Letzte Nachschau](../../../reviews/2026-12-08-slice-205-code-review-r5.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-205-verifikation.md).
- **Steering-Loop-Eintrag:** Rechte am Quelltyp werden mit bereits bekannten Quellen und leerem Auftragsbestand
  beobachtet. Verschiedene autorisierte Objekte desselben Typs prüfen die beiden Rechte unabhängig von der Liste.
- **Beobachtungs-Register:** Neuer Beleg in `BEO-ALL/pflichtfall-widerspricht-der-zusage`.
- **Folge-Slices:** [`slice-248`](../open/slice-248-produktive-neuableitung-und-auftragsentscheidungen-belegen.md)
  trägt die produktiven Nachweise aus Frage 10. `slice-220` benutzt die geklärten Zielkonfigurationen in der
  eigenen Fixture für den Bestandsaufnahme-Port.
- **Risiken aus §6:** Die Restgrenzen sind im Vertragsbericht und in den Voraussetzungen der Produktions-Slices
  beschrieben.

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
`slice-195` stehen hier, nicht als „Architect-Frage, Träger offen“; `BEO-ALL/pflichtfall-widerspricht-der-zusage`
(offen): ein Orakel bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
