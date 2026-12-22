# Slice slice-559: Connector-Identität und Version in der Zielbindung festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-016-fachdomaenenunabhaengiges-blf` (geplant, [Roadmap](../in-progress/roadmap.md#nächste-wellen)).
Spec-Slice der Welle; er liegt vor
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), der den Signaturstand von
`blf-provisioning-api` festlegt und den Bau trägt.

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und i)
(tragend), c) (Überschneidung) und l) (Fachdomäne `iam`); k) ist genannt, trägt die Ergänzung nach der Bewertung des
Architects aber nicht ·
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) ·
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) (die Ergänzung ist eine neue ADR neben
ihr, §3).

**Berührte Spec-Stellen:**
[SPEC-675](../../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und 5 ·
[SPEC-678](../../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und 2 ·
[SPEC-681](../../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung) ·
[SPEC-453](../../../../spec/specification.md#spec-453--zielkonfiguration-und-wahl-des-connectors) Nr. 1 (Vorbild,
gelesen) ·
[SPEC-674](../../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 4 ·
[SPEC-677](../../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 a)
(Prüfung je Versuch), Nr. 3 und 5 gelesen ·
[SPEC-682](../../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (neue Fälle `PRV-CT`, `PTC-CT`) ·
`ARC-222`, `ARC-223`, wo die Sicht die Zuordnung von Connector und Bindung zeigt.

**Verantwortlich:** Codex (Architect), Zweig slice-559.

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Bevor [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) den
Signaturstand von `blf-provisioning-api` festlegt, legen Spezifikation und, wo nötig, Sicht fest: die Identität eines
Connectors im `ConnectorDescriptor`, die Connector-Version in der Zielbindung mit Sperre bei Abweichung und die
Zuordnung von Connector und Bindung. Eine neue ADR begründet die Festlegung.

**Rolle:** Architect. Er schreibt die ADR (Status `Proposed`) und die Stellen der Spezifikation und zieht §3 von
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) nach. Danach folgt ein
Spec-Review
nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md). Der Slice schreibt keinen Code.

**Eingang — Anliegen von Open NET vom 2026-12-19.** Open NET ist die Fachdomäne `net` und nutzt
`blf-provisioning-api`. Das Anliegen ist Material eines Dritten. Es enthält Bitten, keine Vorgaben; was davon gilt,
entscheidet dieser Slice. Es steht hier sinngemäß vollständig:

- *Art nach Open NET:* Ergänzung der Spezifikation, kein Change Request; das Lastenheft trage die Zusage bereits
  ([LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) und k),
  [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)). Betroffen
  seien `SPEC-675` Nr. 3 und 5, `SPEC-678` Nr. 2, `SPEC-681` und sinngemäß `SPEC-453` Nr. 1. Erbetener Zeitpunkt: bevor
  `slice-541` den Signaturstand von `blf-provisioning-api` festlegt.
- *Anlass:* Open NET bindet Zieladapter ein, die in eigenen Repositories entwickelt und versioniert werden. Fünf sind
  als Projekte angelegt: Kubernetes, nftables, OVN, OVS und SR Linux. Das Lastenheft von Open NET verlangt: Ein Adapter
  lässt sich aktualisieren, ohne dass sich Framework oder andere Adapter ändern. Eine Freigabe gilt für eine bestimmte
  Adapterversion. Nach einem Wechsel wird abgeglichen, bevor erneut geschrieben wird. `SPEC-678` Nr. 2 lässt eine
  Garantie erst gelten, wenn die Vertragsfälle „im Kontext von Produkt, Version und Konfiguration“ bestanden sind. Die
  Version des Connectors selbst benennt aber keine Struktur der Bibliothek. Die Bibliothek erkennt deshalb nicht, dass
  eine freigegebene Bindung inzwischen von einer anderen Connector-Version bedient wird, für die keine Fälle bestanden
  sind.
- *Bitte 1 — Connector-Identität im Deskriptor:* `ConnectorDescriptor` erhält `connectorId: Text` (stabil über
  Versionen) und `connectorVersion: Text` (SemVer).
- *Bitte 2 — Version in der Bindung:* `approveBinding` hält `connectorId` und `connectorVersion` an der Bindung fest.
  Beim Start vergleicht die Bibliothek beides je Bindung mit dem eingebundenen Connector. Bei einer Abweichung wird die
  Bindung `BLOCKED` mit einem neuen Code in `SPEC-681`, etwa `CONNECTOR_VERSION_CHANGED`. Aufgehoben wird die Sperre
  allein durch erneutes `approveBinding`. Offene Aufträge, Schreibsperren und unbekannte Ausgänge (`SPEC-677` Nr. 3
  und 5) bleiben unverändert.
- *Bitte 3 — Zuordnung von Connector und Bindung:* Für `TargetConnector` gilt analog zu `SPEC-453` Nr. 1: Je
  `targetKind` ist höchstens ein Connector ausdrücklich in der Komposition eingebunden. Er bedient alle Bindungen dieses
  `targetKind` über `TargetSession`. Fehlt er, kann eine Bindung dieses `targetKind` nicht freigegeben werden. Heute
  legt die Spezifikation das nur für `ProvisioningTarget` der Fachdomäne `iam` fest.
- *Nicht erbeten:* Eine Laufzeitprüfung, ob ein extern gebauter Connector zur laufenden `blf-provisioning-api` passt.
  Dafür genügen nach Open NET die Build-Kompatibilität nach
  [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) und die
  BLF-Versionsspanne; die Version seiner Netzwerk-Erweiterung prüft Open NET selbst. Ebenso keine Zulassungsliste für
  Connector-Code; es genügen die ausdrückliche Einbindung in der Komposition und die Freigabe der Bindung im
  Vier-Augen-Prinzip (`SPEC-675` Nr. 5).
- *Bis dahin bei Open NET:* Es führt die Adapterversion je Bindung in einem eigenen Nachweis und sperrt bei einer
  Abweichung über `blockBinding`. Das geht mit den heutigen Ports, gilt aber nur für `net`. Mit Bitte 2 läge die
  Prüfung für alle Fachdomänen an einer Stelle, und Open NET baute seine eigene zurück.
- *Offene Frage an open-iam:* Wird die Fachdomäne `iam` nach `SPEC-674` Nr. 4 auf `TargetConnector` umgestellt? Wenn
  ja, gälte Bitte 2 auch für die IAM-Connectoren und änderte dort das Verhalten beim Update; ob das gewollt ist,
  entscheidet open-iam.

**Bewertung des Architects (2026-12-19), Grundlage dieses Slice:**

- Eine Ergänzung der Spezifikation reicht, ohne Change Request. Getragen ist sie von
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) (Prüfung der
  technischen Ausführungsberechtigung einschließlich Zielbindung vor jedem Schreibaufruf) und i) (Garantien eines
  Connectors dokumentiert und nachgewiesen); k) trägt sie nicht.
- Eine neue ADR mit Status `Proposed` ergänzt
  [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), ohne sie abzulösen. Ihr `Schärft:` nennt
  `SPEC-674` Nr. 4, `SPEC-675` Nr. 3 und 5, `SPEC-677` Nr. 2 a), `SPEC-678` Nr. 1 und 2, `SPEC-681` und `SPEC-682`.
  Fitness Function: die neuen Vertragsfälle und `make port-signaturen-check`.
- Die acht Festlegungen stehen in §3 *Festlegungen*. Bitte 1 und 3 nimmt der Slice auf. Bitte 2 nimmt er mit anderer
  Aufhebung auf (§3 Nr. 3) und für `iam` mit eigener Freigabe (§3 Nr. 6). Die nicht erbetenen Punkte bleiben als
  akzeptierte Negative ausgeschlossen (§3 Nr. 7).

**Eingang — zweite Rückmeldung von Open NET (2026-12-19), nach Lesen dieses Plans.** Auch das ist Material eines
Dritten. Es sind drei Hinweise ohne bindende Wirkung, gegen die Spezifikation geprüft in §3 Nr. 9 bis 11:

- *Zu Festlegung Nr. 2:* Sie stoppt auch Entzüge. Bei abweichender Version gibt es keinen Schreibaufruf, also auch
  keinen einschränkenden; während eines Adapterwechsels liefe kein Entzug. Vorschlag von Open NET: Einschränkende
  Aufrufe (Entzug, Sperre, Löschen) laufen weiter, wenn der neue Connector die Operation im Deskriptor als sicher
  meldet; sonst geht der Auftrag nach `QUARANTINED` mit Meldung, ohne stilles Warten.
- *Zu Festlegung Nr. 3:* Sie kann Ressourcen verwaisen lassen. Der Weg über `PROPOSED` muss die `bindingId` erhalten,
  sonst hängen Aufträge, Ressourcen und Eigentumsnachweise an der alten Bindung. Vorschlag: Dieselbe Bindung wechselt
  den Zustand; neu sind nur Version, Vorlage und Freigabe, und ein Fall prüft das.
- *Zu Festlegung Nr. 4:* Offen sei, wie eine Schreibsperre nach `SPEC-677` Nr. 3 aufgehoben wird, solange die Bindung
  nicht `ACTIVE` ist. Vorschlag: erst nach der Freigabe der neuen Version, gestützt auf deren Garantie; bis dahin
  bleibt die Sperre, und Entzüge laufen nach dem ersten Hinweis.

Open NET verweist dabei auf einen eigenen Review-Bericht, der nicht im Repo liegt; seine Kennungen nennt dieser Plan
nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Bau, Fälle und Tags: Ports, Zustände, Prüfungen und die neuen Vertragsfälle baut
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md); dieser Slice zieht
  dort nur §3
  mit den Bau-Zellen nach. Die Spec-Arbeit liegt nicht dort, damit dessen Signaturstand gegen festgelegte
  Stellen entsteht.
- Laufzeitprüfung der Passung eines extern gebauten Connectors zur Bibliothek und eine Zulassungsliste für
  Connector-Code: von Open NET nicht erbeten. Die Passung trägt die Build-Kompatibilität nach
  [LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases); sie steht
  als Grenzsatz in `SPEC-678` (§3 Nr. 7).
- Änderung des Lastenhefts: Nach der Bewertung trägt
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und i) die Ergänzung.
  Zeigt das Spec-Review das Gegenteil, gilt die Rückführung nach §4.
- Die Antwort an Open NET ist ein anderer Vorgang außerhalb des Repos. Sie stützt sich auf die festgelegten Stellen.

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

### Liefer-Punkte

- [ ] **ADR:** Eine neue ADR mit Status `Proposed` ergänzt
      [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ohne `Supersedes`. Sie hat drei
      verglichene Alternativen. Ihr `Schärft:` nennt die Stellen nach §3, ihre Fitness Function sind die neuen
      Vertragsfälle und `make port-signaturen-check`. Der ADR-Index ist nachgezogen. Den Wechsel auf `Accepted` gibt
      der Mensch nach dem Spec-Review frei.
- [ ] **Spezifikation und Sicht:** `spec/specification.md` trägt die Festlegungen Nr. 1 bis 8 und die Entscheidungen
      zu Nr. 9 bis 11 aus §3 an den Stellen der Datei-Tabelle, mit Historie-Zeile ohne ADR- oder Slice-Verweis. Die
      Zeile von [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in der
      Anforderungsmatrix ist nachgezogen. Zeigt die Sicht die Zuordnung von Connector und Bindung, sind `ARC-222` und
      `ARC-223` nachgezogen; sonst nennt §7 den Grund.
- [ ] **Bau-Zellen in slice-541:** §3 von
      [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) trägt die Zellen
      nach §3
      *Bau-Zellen* dieses Plans, je mit der Mutation, die rot werden muss, und die neuen Kennungen `PRV-CT`/`PTC-CT`.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor der ersten Änderung der Spezifikation jeden Satz von `SPEC-675` Nr. 3 und 5,
      `SPEC-677` Nr. 2 a), `SPEC-678` Nr. 1 und 2 und `SPEC-674` Nr. 4. Zu jedem steht der Ausgang: bleibt, geändert
      nach Festlegung Nr. x, oder neu.
- [ ] Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) mit höchstens einer Nachschau;
      Report unter `docs/reviews/`. Geprüft werden ADR und Spezifikation zusammen, auch gegen
      [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 6.
- [ ] Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7; §7 belegt das mit der Dateiliste des Diffs. Ändert
      er doch einen, fährt die Closure jedes E2E-Target nacheinander auf dem Stand für `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] `make gates` grün.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/<NNNN>-connector-identitaet-und-version-in-der-zielbindung.md` | neu | ADR `Proposed` nach §2; die Nummer vergibt der Architect über den ADR-Index |
| `docs/plan/adr/README.md` | update | ADR-Index |
| `spec/specification.md` `SPEC-678` Nr. 1 und 2 | update | `connectorId`, `connectorVersion` im `ConnectorDescriptor`; „Produkt, Version“ als Zielprodukt getrennt von der Connector-Version (Nr. 8); Grenzsatz der akzeptierten Negative (Nr. 7) |
| `spec/specification.md` `SPEC-675` Nr. 3 und 5 | update | Felder von `TargetBinding` (Connector-Version, `proposedBy`, `approvedBy`, `blockedCode`); Startprüfung, Aufhebung über `PROPOSED` und Vier-Augen-Freigabe (Nr. 1, 3); Zuordnung je `(domainId, targetKind)` und Überschneidung unabhängig von `targetKind` (Nr. 5) |
| `spec/specification.md` `SPEC-677` Nr. 2 a) | update | Prüfung der Connector-Version je Versuch, ohne Schreibaufruf und ohne verbrauchten Versuch (Nr. 2); Schreibsperre und `UNKNOWN` nach Wechsel (Nr. 4) |
| `spec/specification.md` `SPEC-674` Nr. 4 | update | Fachdomäne `iam`: `connectorId = adapterType`, Version aus dem IAM-Release-Train, Freigabe durch die Komposition, Bindung bleibt `ACTIVE` mit Befund (Nr. 6) |
| `spec/specification.md` `SPEC-681` | update | neuer Code `CONNECTOR_VERSION_CHANGED`; Verweise auf `CONNECTOR_CONFIGURATION_INVALID` und `PORT_NOT_CONFIGURED` für die Startfehler |
| `spec/specification.md` `SPEC-682` | update | neue Fälle `PRV-CT` und `PTC-CT` zu den Festlegungen Nr. 1 bis 6 |
| `spec/specification.md` Anforderungsmatrix, Historie | update | Zeile von [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) mit den neuen Fällen; Historie-Zeile |
| `spec/architecture.md` `ARC-222`, `ARC-223` | update, wenn nötig | Zuordnung von Connector und Bindung, falls die Sicht sie zeigt |
| `docs/plan/planning/open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md` | update | §3 Bau-Zellen und Mutationen nach *Bau-Zellen* unten |

**Festlegungen** (Bewertung des Architects vom 2026-12-19; Wortlaut und Ort entscheidet der Architect beim Schreiben):

1. **Version:** Die Bibliothek vergleicht die Connector-Version auf exakte Textgleichheit; auch ein Downgrade sperrt.
   Eine leere oder ungültige Version ist der Startfehler `CONNECTOR_CONFIGURATION_INVALID`. Eine Bindung ohne Version
   gilt außer bei `iam` als abweichend und wird gesperrt. Die Version ist Pflichtfeld ab dem ersten Schema der
   Bibliothek.
2. **Mehrere Instanzen:** Die Prüfung läuft zusätzlich je Versuch (`SPEC-677` Nr. 2 a)). Ohne Übereinstimmung gibt es
   keinen Schreibaufruf und keinen verbrauchten Versuch. Alle Instanzen führen dieselben Versionen.
3. **Aufheben der Sperre:** Die gesperrte Bindung geht nach `PROPOSED` mit der neuen Version. Danach folgen
   `proposeBinding` und `approveBinding` durch eine andere Person (Vier-Augen, `SPEC-675` Nr. 5). Dafür erhält
   `TargetBinding` die Felder `proposedBy`, `approvedBy` und `blockedCode`. Das weicht von Bitte 2 ab, nach der allein
   ein erneutes `approveBinding` die Sperre aufhebt.
4. **Schreibsperre und `UNKNOWN`:** Die Aufhebung einer Schreibsperre stützt sich nach dem Wechsel auf die Garantie
   des neuen Connectors. Meldet er nicht dieselbe Garantie, wird der Auftrag `QUARANTINED`.
5. **Zuordnung:** Die Komposition bindet je `(domainId, targetKind)` höchstens einen Connector ein; ein zweiter ist
   ein Startfehler. Fehlt der Connector, gilt `PORT_NOT_CONFIGURED`. Die Überschneidungsprüfung nach `SPEC-675` Nr. 3
   läuft unabhängig von `targetKind`, über `endpoint` und `container` oder über eine normierte Zielart. Diese Wahl ist
   die eigentliche Entscheidung der ADR. Hintergrund: `kubernetes` ist für IAM vorbehalten (`SPEC-453` Nr. 2), und
   [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) verlangt die
   Abgrenzung über Fachdomänen hinweg.
6. **Fachdomäne `iam`:** Über `IamTargetConnector` gilt die Prüfung mit. Er meldet `connectorId = adapterType` und als
   Version den IAM-Release-Train. Die Freigabe ist die Komposition des Betreibers. Bei einer Abweichung schreibt die
   Initialisierung die Version neu und gibt den Befund `CONNECTOR_VERSION_CHANGED` aus; die Bindung bleibt `ACTIVE`.
   Das verlangen [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) und
   [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 6. Die Prüfung je Versuch (Nr. 2)
   gilt auch für `iam`.
7. **Akzeptierte Negative,** als Grenzsatz in `SPEC-678`: Ein Neubau unter gleicher Version fällt nicht auf. Die
   Passung eines Connectors zur Bibliothek wird zur Laufzeit nicht geprüft.
8. **Nebenbefund:** „Produkt, Version“ in `SPEC-678` Nr. 2 meint das Zielprodukt, nicht den Connector. Die neue Stelle
   trennt beide Bedeutungen.

**Zu entscheiden** (zweite Rückmeldung von Open NET, §1; geprüft gegen die Spezifikation, Empfehlung des Planners; die
Entscheidung trifft der Architect vor dem Schreiben der Stellen und hält sie hier fest):

9. **Entzüge bei abweichender Version.** *Befund:* Der Hinweis trifft zu, und schon heute. Eine Bindung, die nach Nr. 1
   `BLOCKED` ist, stoppt nach `SPEC-677` Nr. 2 a) jeden Schreibaufruf mit `BINDING_NOT_ACTIVE`, auch einen
   einschränkenden; Nr. 2 tut dasselbe je Versuch. Die Spezifikation kennt das Gegenmuster schon: Unter der
   Restore-Sperre laufen einschränkende Operationen sofort (`SPEC-677` Nr. 2 f),
   [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j)). Für `iam` bleibt die
   Bindung nach Nr. 6 `ACTIVE`, aber die Prüfung je Versuch hielte Entzüge zwischen Instanzen verschiedener Version an.
   [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nennt diesen Fall nicht unter den
   Ausnahmen, für die ein Entzug ausbleiben darf. Damit trägt l) den Hinweis für `iam`.
   [LH-FA-57](../../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) betrifft den
   Notfallentzug von Identitätsnachweisen, nicht Schreibaufrufe der Provisionierung, und trägt hier nicht. *Grenze des
   Vorschlags:* „Der Deskriptor meldet die Operation als sicher“ genügt nicht. Nach `SPEC-678` Nr. 2 zählt eine
   behauptete Garantie ohne bestandene Vertragsfälle als `NONE`, und
   [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) verlangt vor jedem
   Schreibaufruf die technische Ausführungsberechtigung einschließlich Zielbindung. *Empfehlung:* Ist eine Bindung
   allein mit `blockedCode = CONNECTOR_VERSION_CHANGED` gesperrt oder weicht die Version je Versuch ab, laufen
   einschränkende Aufträge (`SPEC-677` Nr. 1 a)) weiter. Bedingung ist, dass die neue Version die Operation und die
   Garantie nach `SPEC-678` Nr. 2 mit bestandenen Fällen trägt; die übrigen Prüfungen nach Nr. 2 b) bis g) gelten
   unverändert. Sonst geht der Auftrag nach `QUARANTINED` und wird gemeldet. Erweiternde und neutrale Aufträge bleiben
   gesperrt. Die ADR begründet, warum ein einschränkender Aufruf durch eine nicht freigegebene Version zulässig ist,
   weil e) sonst entgegensteht. Ein Fall prüft den Entzug bei abweichender Version, ein zweiter die Quarantäne ohne
   Nachweis.
10. **`bindingId` beim Weg über `PROPOSED`.** *Befund:* Der Hinweis trifft zu. `TargetBinding` trägt `bindingId` und
    `version` (`SPEC-675` Nr. 3), Aufträge, Ressourcen und Eigentumsnachweise hängen an der Bindung. Ob
    `proposeBinding` eine bestehende `bindingId` erneut vorlegen darf, sagt `SPEC-675` Nr. 5 nicht. Für `iam` hält
    `SPEC-674` Nr. 4 d) die `bindingId` beim Upgrade schon fest. *Empfehlung:* Dieselbe Bindung wechselt den Zustand
    `BLOCKED` → `PROPOSED` → `ACTIVE` mit `expectedVersion`. Neu sind allein Connector-Version, `proposedBy` und
    `approvedBy`; `bindingId`, `target`, `scope` und `classes` bleiben. Eine Änderung von Ziel oder Bereich ist eine
    neue Vorlage mit Prüfung der Überschneidung. Ein Fall prüft, dass Aufträge und Eigentumsnachweise nach der
    Freigabe an derselben `bindingId` weiterlaufen.
11. **Schreibsperre, solange die Bindung nicht `ACTIVE` ist.** *Befund:* Offen. `SPEC-677` Nr. 3 hebt eine Sperre
    allein durch den Nachweis nach der Garantie des Connectors auf; `RESUME` nach Nr. 5 hebt keine ohne ihn auf. Mit
    welcher Version der Nachweis gelesen wird, während die Bindung gesperrt ist, sagt keine Stelle. *Empfehlung:* Die
    Aufhebung ist erst nach der Freigabe der neuen Version möglich und stützt sich auf deren Garantie (Nr. 4); bis
    dahin bleibt die Sperre. *Grenze des Vorschlags:* Ein Entzug derselben Ressource läuft nach Nr. 9 nicht, solange
    die Schreibsperre besteht. `SPEC-677` Nr. 3 lässt keinen Auftrag der Ressource schreiben, auch keinen
    einschränkenden, und Nr. 9 ändert das nicht. Die Stelle sagt das ausdrücklich, und ein Fall prüft es.

**Zustandsraum (vorläufig, für Satztabelle und Bau-Zellen):**

| Achse | Stände |
|---|---|
| Version an der Bindung | gleich der des Connectors · anders, höher · anders, niedriger · fehlt (Bestand) |
| Version des Connectors | gültig · leer · ungültig |
| Zeitpunkt der Prüfung | Start · je Versuch |
| Fachdomäne | `iam` · andere |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED` aus anderem Grund |
| Connector je `(domainId, targetKind)` | keiner · einer · zwei |
| Garantie des neuen Connectors bei offener Schreibsperre | dieselbe · schwächere |
| Freigebende Person | andere als die vorlegende · dieselbe |
| Art des Auftrags (Nr. 9) | einschränkend · erweiternd · neutral |
| Garantie der neuen Version für die einschränkende Operation (Nr. 9) | mit bestandenen Fällen · nur behauptet |
| `bindingId` beim erneuten Vorlegen (Nr. 10) | dieselbe, Ziel und Bereich gleich · dieselbe, Ziel oder Bereich geändert |
| Schreibsperre der Ressource (Nr. 11) | keine · besteht, Bindung gesperrt · besteht, Bindung wieder `ACTIVE` |

**Bau-Zellen für §3 von `slice-541`** (je mit der Mutation, die rot werden muss):

- Abweichung beim Start sperrt die Bindung mit `CONNECTOR_VERSION_CHANGED`.
- Downgrade sperrt ebenso.
- Abweichung je Versuch: kein Schreibaufruf, kein verbrauchter Versuch.
- Dieselbe Person bei der Freigabe gibt `FOUR_EYES_VIOLATION`.
- `iam` bleibt `ACTIVE` mit Befund `CONNECTOR_VERSION_CHANGED`.
- Ein zweiter Connector je `(domainId, targetKind)` ist ein Startfehler.
- Mutation „Prüfung je Versuch entfernt“ wird rot.
- Nach der Entscheidung zu Nr. 9 bis 11 kommen deren Fälle dazu: Entzug bei abweichender Version, Quarantäne ohne
  Nachweis, dieselbe `bindingId` nach der Freigabe, Schreibsperre bis zur Freigabe.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Welle `wave-016-fachdomaenenunabhaengiges-blf` ist eröffnet (ihre Welle-Datei
liegt flach unter `docs/plan/planning/` auf `main`), oder die unabhängig geprüfte Umplanung zur Vorabfestlegung
dieses Spec-Slice ist durch den Operator freigegeben. Bei Vorabfestlegung liegen die angenommene
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) und die fachliche Grundlage nach §1 auf
`main`; der Architect hält die konkrete Reservierung der in §3 genannten Spezifikationsabschnitte, Sichtstellen
und Planbauzellen gegenüber den aktiven Slices fest. Die gemeinsamen Spec-Historien-, Anforderungsmatrix- und
ADR-Indexänderungen folgen der tatsächlichen Übergabe des integrierten Normstands. Alle Norm- und
Reviewentscheidungen sowie die vollständige Abnahme nach §2 und §5 gelten. Die Vorabfestlegung bleibt als
Spec-Slice dem W16-Bündel zugeordnet.

Die Wellen-Eröffnung und alle W16-Produktstarts setzen weiterhin die W4-Closure und die geltenden jeweiligen
Trigger voraus. [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) beginnt nach
der tatsächlichen W16-Eröffnung und 559 in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Überschneidungsprüfung nach Festlegung Nr. 5 verlangt
  eine normierte Zielart über alle Fachdomänen. Diese ändert die Zielbindungen von `iam` nach `SPEC-674` Nr. 4 a)
  über die Felder hinaus, die dieser Slice nennt. Dann trägt ein eigener Spec-Slice die Zielart, und dieser behält
  Nr. 1 bis 4 und 6 bis 8.
- `in-progress` → `open` (blockiert): Das Spec-Review stellt fest, dass
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und i) die Sperre
  bei Abweichung oder die Ausnahme für einschränkende Aufträge nach §3 Nr. 9 nicht tragen. Dann braucht es eine
  eigene, reviewte Änderung des Lastenhefts; der Slice wartet, bis sie freigegeben auf `main` liegt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Liefer-Punkte sind belegt, das Spec-Review hat kein offenes Finding, und `make gates` ist grün. Die
Closure-Notiz verankert Review-Report und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

Die vier offenen Punkte beim Anlegen hat der Architect am 2026-12-19 bewertet (§1, §3 *Festlegungen*):

- Reicht die Spezifikation, oder braucht es eine Änderung des Lastenhefts? — **Ausgang:** entfallen durch die
  Bewertung: Die Spezifikation reicht, ohne Change Request. Getragen ist sie von
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und i), nicht von k).
  Bestreitet das Spec-Review das, gilt die Rückführung nach §4.
- Ist eine ADR nötig? — **Ausgang:** entfallen durch die Bewertung: ja. Eine neue ADR `Proposed` ergänzt
  [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ohne `Supersedes`. Sie ist Liefer-Punkt
  dieses Slice; die Entscheidung über die Überschneidung (Festlegung Nr. 5) trägt sie.
- Gilt Bitte 2 auch für IAM-Connectoren? — **Ausgang:** entfallen durch die Bewertung: Die Prüfung gilt über
  `IamTargetConnector` mit, beim Start und je Versuch. Die Freigabe für `iam` ist aber die Komposition des Betreibers.
  Die Bindung bleibt `ACTIVE` mit Befund `CONNECTOR_VERSION_CHANGED`, damit
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) und
  [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 6 gelten (Festlegung Nr. 6).
- Bestandsbindungen ohne Version und Downgrade? — **Ausgang:** entfallen durch die Bewertung: Die Version ist
  Pflichtfeld ab dem ersten Schema der Bibliothek. Eine Bindung ohne Version gilt außer bei `iam` als abweichend und
  wird gesperrt. Der Vergleich ist exakte Textgleichheit, auch ein Downgrade sperrt (Festlegung Nr. 1).

Offene Punkte aus der zweiten Rückmeldung von Open NET (§1). Die Entscheidung des Architects steht aus; bis zur
Closure trägt jeder einen Ausgang:

- Laufen einschränkende Aufträge bei abweichender Version weiter, und unter welchem Nachweis (§3 Nr. 9)? Die
  Empfehlung verlangt eine Garantie mit bestandenen Fällen statt einer Meldung im Deskriptor. Die ADR begründet sie
  gegen [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e). Trägt e) sie
  nicht, gilt die Rückführung `in-progress` → `open` nach §4.
- Behält der Weg über `PROPOSED` die `bindingId`, und was gilt bei geändertem Ziel oder Bereich (§3 Nr. 10)?
- Wie wird eine Schreibsperre aufgehoben, solange die Bindung gesperrt ist, und wie verhält sich das zu Entzügen
  derselben Ressource (§3 Nr. 11)?

Risiken:

- Festlegung Nr. 5 entscheidet die Überschneidung unabhängig von `targetKind`. Sie kann die Zielbindungen von `iam`
  nach `SPEC-674` Nr. 4 a) und d) berühren, also auch den Übergang beim Upgrade. Die Satztabelle führt dazu jeden Satz
  von Nr. 4 a) und d). Wird die Änderung größer, gilt die Rückführung nach §4.
- Die Aufhebung über `PROPOSED` mit Vier-Augen-Freigabe (Festlegung Nr. 3) weicht von Bitte 2 ab. Open NET baut seine
  eigene Prüfung erst zurück, wenn es den Weg trägt. Dieser Slice entscheidet das nicht; die Antwort an Open NET nennt
  die Abweichung. Ausgang bei Closure.
- Der Nachzug von [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
  vergrößert dessen
  Bau, gemessen an den Liefer-Punkten dort. Ob er dort noch in drei Liefer-Punkte passt, prüft der Planner beim
  Nachzug; sonst gilt dessen Rückführung nach `next`.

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

Die Closure-Notiz entsteht aus den Review-Belegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)). Der Slice berührt die
Spezifikation, gegebenenfalls die Sicht, das ADR-Verzeichnis und den Plan von `slice-541`.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist beim Anlegen am
2026-12-19 gesichtet. Treffer:

- `BEO-ALL/lesart-einer-port-klausel-auf-andere-ports-uebertragen` (offen, 1×): Bitte 3 überträgt `SPEC-453` Nr. 1 von
  `ProvisioningTarget` auf `TargetConnector`. Die Festlegung Nr. 5 schreibt die Zuordnung deshalb eigens für
  `TargetConnector` fest und verweist nicht nur auf `SPEC-453`.
- `BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` (offen, 3×): Das Spec-Review prüft, ob die
  Sonderregel für `iam` (Festlegung Nr. 6) die Zusage von
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) für `iam` einschränkt.

Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
