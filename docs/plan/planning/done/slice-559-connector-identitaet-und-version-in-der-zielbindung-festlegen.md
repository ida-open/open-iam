# Slice slice-559: Connector-Identität und Version in der Zielbindung festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).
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
Nr. 3 und 4 ·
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

- [x] **ADR:** Eine neue ADR mit Status `Proposed` ergänzt
      [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ohne `Supersedes`. Sie hat drei
      verglichene Alternativen. Ihr `Schärft:` nennt die Stellen nach §3, ihre Fitness Function sind die neuen
      Vertragsfälle und `make port-signaturen-check`. Der ADR-Index ist nachgezogen. Den Wechsel auf `Accepted` gibt
      der Mensch nach dem Spec-Review frei.
- [x] **Spezifikation und Sicht:** `spec/specification.md` trägt die Festlegungen Nr. 1 bis 8 und die Entscheidungen
      zu Nr. 9 bis 11 aus §3 an den Stellen der Datei-Tabelle, mit Historie-Zeile ohne ADR- oder Slice-Verweis. Die
      Zeile von [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in der
      Anforderungsmatrix ist nachgezogen. Zeigt die Sicht die Zuordnung von Connector und Bindung, sind `ARC-222` und
      `ARC-223` nachgezogen; sonst nennt §7 den Grund.
- [x] **Bau-Zellen in slice-541:** §3 von
      [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) trägt die Zellen
      nach §3
      *Bau-Zellen* dieses Plans, je mit der Mutation, die rot werden muss, und die neuen Kennungen `PRV-CT`/`PTC-CT`.

### Abnahme- und Closure-Pflichten

- [x] Satztabelle: §3 nennt vor der ersten Änderung der Spezifikation jeden Satz von `SPEC-675` Nr. 3 und 5,
      `SPEC-677` Nr. 2 a), `SPEC-678` Nr. 1 und 2 und `SPEC-674` Nr. 4. Zu jedem steht der Ausgang: bleibt, geändert
      nach Festlegung Nr. x, oder neu.
- [x] Spec-Review nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) mit höchstens einer Nachschau;
      Report unter `docs/reviews/`. Geprüft werden ADR und Spezifikation zusammen, auch gegen
      [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 6.
- [x] Der Diff ändert keinen Auslöser nach `SPEC-542` Anm. 10 Nr. 7; §7 belegt das mit der Dateiliste des Diffs. Ändert
      er doch einen, fährt die Closure jedes E2E-Target nacheinander auf dem Stand für `main`
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) | neu | ADR `Proposed` nach §2 |
| `docs/plan/adr/README.md` | update | ADR-Index |
| `spec/specification.md` `SPEC-678` Nr. 1 und 2 | update | `connectorId`, `connectorVersion` im `ConnectorDescriptor`; „Produkt, Version“ als Zielprodukt getrennt von der Connector-Version (Nr. 8); Grenzsatz der akzeptierten Negative (Nr. 7) |
| `spec/specification.md` `SPEC-675` Nr. 3 und 5 | update | Felder von `TargetBinding` (`connectorId`, `connectorVersion`, `proposedBy`, `approvedBy`, `blockedCode`); Startprüfung, Aufhebung über `PROPOSED` und Vier-Augen-Freigabe (Nr. 1, 3); Zuordnung je `(domainId, targetKind)` und Überschneidung unabhängig von `targetKind` (Nr. 5) |
| `spec/specification.md` `SPEC-677` Nr. 2 a) und 3 | update | Prüfung der Connector-Version je Versuch, ohne Schreibaufruf und ohne verbrauchten Versuch (Nr. 2); Schreibsperre und `UNKNOWN` nach Wechsel (Nr. 4) |
| `spec/specification.md` `SPEC-674` Nr. 3 und 4 | update | Gesonderte Autorisierung `BINDING_REOPEN` für manuelle generische Bindungssperre; IAM verweigert diese Operation; Fachdomäne `iam`: `connectorId = adapterType`, Version aus dem IAM-Release-Train, Freigabe durch die Komposition, gültig belegte aktive Bindung bleibt `ACTIVE` mit Befund, andere Sperrgründe bleiben (Nr. 6) |
| `spec/specification.md` `SPEC-681` | update | neuer Code `CONNECTOR_VERSION_CHANGED`; Verweise auf `CONNECTOR_CONFIGURATION_INVALID` und `PORT_NOT_CONFIGURED` für die Startfehler |
| `spec/specification.md` `SPEC-682` | update | neue Fälle `PRV-CT` und `PTC-CT` zu den Festlegungen Nr. 1 bis 11 |
| `spec/specification.md` Anforderungsmatrix, Historie | update | Zeile von [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) mit den neuen Fällen; Historie-Zeile |
| `spec/architecture.md` `ARC-222`, `ARC-223` | update | Zuordnung von Connector und Bindung, Sequenz und Vertrauensgrenze |
| `docs/plan/planning/open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md` | update | §3 Bau-Zellen und Mutationen nach *Bau-Zellen* unten |

**Festlegungen (freigegebene Fassung R2 vom 2026-12-22):**

1. Stabile Connector-Identität und vollständige SemVer-Version sind Teil der technischen Zielbindung. Der Vergleich
   gilt einschließlich Build-Metadaten und Downgrade. Fehlende frühere Angaben bei Nicht-IAM-Bindungen bedeuten
   Abweichung (SPEC-675 Nr. 3, SPEC-678 Nr. 2).
2. Die Identität/Version wird beim Start und vor jedem Schreibaufruf geprüft. Abweichung wird auditiert,
   ohne vor einem Schreibaufruf abgebrochenen Versionsversuch zu verbrauchen. Alle Instanzen verwenden dieselben
   Connector-Stände. Der Mandanten- und Fachdomänenabgleich geht vor, dann unabhängige Sperrgründe, dann
   die Versionssperre und der lokale Versionsabgleich. Der reguläre mehrteilige Auftrag prüft die tatsächliche
   Bindungsrevision vor dem nächsten Schreibaufruf und erhält bereits erfasste Teilwirkungen (SPEC-677 Nr. 2 a)).
3. Erneute Vorlage und unabhängige Freigabe derselben Bindung nach SPEC-675 Nr. 5 sind erforderlich; Zustand,
   Freigabepersonen und Sperrgrund folgen allein der regulären Bibliotheksoperation. Andere Sperrgründe bleiben
   bis zu ihrer unabhängigen Behebung bestehen. Die Freigabe verlangt die nachgewiesene sichere Abgrenzung oder
   Koordination bei Überlappung und die ausdrücklich gesonderte Authority-Entscheidung `BINDING_REOPEN` bei
   manueller Sperre. Eine unbelegte Behebung führt zur Abweisung ohne Freigabe oder Revisionsänderung.
4. Der Aufrufkontext unbekannter Ausgänge bleibt dauerhaft mit der Schreibsperre verbunden. Die sichere Fortsetzung
   verlangt den Nachweis des früheren und aktuellen Aufrufkontexts sowie die aktuell freigegebene Bindung.
   Eine gleich benannte neue Garantie allein trägt die Aufhebung nicht (SPEC-677 Nr. 3).
5. Eindeutige Kompositionszuordnung je Fachdomäne und Zielart, weiterhin gemeinsame Bereichsprüfung unabhängig
   von diesen Namen. Die Abgrenzung nach Zieladresse, Teilbaum und nachgewiesen gemeinsamer Klassensemantik ist
   konservativ, einschließlich bekannter Aliasbeziehungen. Nicht sicher abgegrenzte Bereiche verlangen belegte
   Koordination. Die bestehende konservative IAM-Prüfung bleibt (SPEC-674 Nr. 4 a), SPEC-675 Nr. 3 a)).
6. Für `iam` bleibt die ausdrückliche Betreiberkomposition die Freigabe. Der Adapter meldet `adapterType` und
   IAM-Release-Version; der gültig belegte Betreiberwechsel erhält aktive Bindungen ohne zusätzliche
   Principal-Freigabe, mit Befund im Bericht und Audit. Andere Sperrgründe bleiben (SPEC-674 Nr. 4 e)).
7. Die Build-Kompatibilität trägt die API-Passung. Laufzeitprüfungen der API-Version und Zulassungslisten
   für Connector-Code gehören nicht zur Festlegung (SPEC-678 Nr. 2).
8. Der Nachweis der Operation und Garantie bindet die Connector-Identität/-Version und getrennt davon Zielprodukt,
   Zielproduktversion und Konfiguration.
   [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
   bleibt Grundlage für die eigene spätere Klassifikation. Ihr bestehender öffentlicher Portvertrag bleibt erhalten;
   die noch nicht veröffentlichte generische Portform wird hier erstmals festgelegt.
9. **Entzüge:** Die technische Freigabe nach
   [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) gilt für jede
   Auftragart. Der von Open NET vorgeschlagene Entzug während einer Nicht-IAM-Versionssperre wird nicht freigegeben:
   eine belegte Operation allein erteilt keine technische Bindungsfreigabe. Versionssperre führt zu Quarantäne
   mit Versionsbefund; eine allein lokale Versionsabweichung bleibt unter gültigem Stand wiederaufnehmbar.
   Der unabhängig bestehende Sperrgrund hat Vorrang. Der maßgebliche Auftragscode bleibt erhalten, die geschuldete
   Sicherheitsmeldung bei nicht ausführbarer Schutzmaßnahme kommt ausdrücklich hinzu. Bei gültiger technischer
   Bindung laufen Entzüge auch während einer Restore-Sperre. Für IAM übernimmt allein die Betreiberkomposition
   den gültig belegten Wechsel nach Nr. 6; der zulässig gebundene Entzug bleibt ohne zusätzliche fachliche
   Freigabe ausführbar. Das entspricht auch
   [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p).
10. **Bindungsreferenzen:** Die erneute Versionsvorlage behält `bindingId`, Ziel, Verwaltungsbereich, Klassen und
    Koordinierungsbezug. Ziel-/Bereichsänderung erhält eine gesonderte neue Vorlage. Aufträge, Ressourcen und
    Eigentumsbelege bleiben referenzierbar; ihre belegte Tragfähigkeit und die aktuellen Prüfungen gelten fort.
    Der regulär offene Auftrag ohne unbekannten Ausgang belegt den tatsächlichen Vorab-Abgleich mit der aktuell
    freigegebenen Umsetzung vor dem ersten neuen Schreibaufruf und die anschließende vollständige Verifikation.
11. **Schreibsperre:** Erst unter freigegebener aktueller Bindung mit einem Nachweis, der die frühere und aktuelle
    Umsetzung im Aufrufkontext trägt, ist Aufhebung möglich. Bis dahin bleibt die Ressource für jede Auftragart
    gesperrt und bei fehlendem Nachweis quarantänisiert, einschließlich geschuldeter Sicherheitsmeldung.

**Satztabelle, vor dem Spec-Entwurf erfasst:**

| Stelle | Geltender Satz, Gegenstand | Ausgang |
|---|---|---|
| SPEC-674 Nr. 3, AuthorityOperation und Autorisierungssätze | vorhandene getrennte Autorisierungsoperationen | R2, F-1: gesonderte Entscheidung zur Aufhebung manueller Bindungssperre durch die zuständige Fachdomäne; bisherige Autorisierungen bleiben |
| SPEC-674 Nr. 4, Satz 1 | Quell-/Binärkompatibilität von open-iam-api und ProvisioningTarget/ProvisioningOrderPort | bleibt |
| Nr. 4, Satz 2 | HELD/listHeld/releaseHeld ändern IAM-Signatur allein aus bestehender Zusage | bleibt |
| Nr. 4, Satz 3 | IamTargetConnector adaptiert die ProvisioningTargets und Garantien aus SPEC-137/138 | Nr. 6, Deskriptoridentität und IAM-Release sowie Nachweisbindung ergänzt |
| Nr. 4, Satz 4 | IAM-Signatur bleibt, neue BLF-Signatur kommt hinzu | bleibt |
| Nr. 4 a), Satz 1 | dieselbe bindingId, targetKind, Endpunkte, Klassen | bleibt; Nr. 5 gemeinsame Bereichsprüfung |
| Nr. 4 a), Satz 2 | container und coordinationRef aus settings, Default ganzes Ziel | bleibt |
| Nr. 4 a), Satz 3 | IAM-Ziele bei gleichem endpoint überschneidend | Nr. 5 genau auf gemeinsame Bereichsprüfung beziehen, bestehende konservative IAM-Grenze erhalten |
| Nr. 4 b), Satz 1 | Betreiberübergabe und dieselbe Transaktion mit Überlappungsprüfung | bleibt; Nr. 6 aktuelle technisch belegte Connector-Version übernehmen |
| Nr. 4 b), Satz 2 | ACTIVE, bei Überlappung BLOCKED ohne Scheitern der Übergabe | bleibt |
| Nr. 4 b), Satz 3 | entfernte Bindung BLOCKED | bleibt |
| Nr. 4 b), Satz 4 | Principal darf keine IAM-Bindung ändern | bleibt |
| Nr. 4 c), Satz 1 | Zuordnung aller AuthorityOperation, DENY für Bindungs- und Restore-Freigaben | R2, F-1: `BINDING_REOPEN` ebenfalls DENY; bestehende IAM-Zuständigkeit bleibt |
| Nr. 4 c), Satz 2 | keine neue Aktion | bleibt |
| Nr. 4 d), Satz 1 | erste Migration ohne zusätzliche Freigabe | bleibt |
| Nr. 4 d), Satz 2 | ACTIVE ohne Unterbrechung und bestehende Referenzen | bleibt |
| Nr. 4 d), Satz 3 | Überlappungen BLOCKED/PENDING und Bericht | bleibt |
| Nr. 4 d), Satz 4 | Auflösen durch Betreiberübergabe, container/coordinationRef | bleibt, Nr. 5 gemeinsame Prüfung gilt |
| Nr. 4 d), Satz 5 | zweite Initialisierung überträgt Bestand nicht erneut | bleibt, Nr. 6 eigene Versionsfortschreibung bei Releasewechsel |
| SPEC-675 Nr. 3, Typen | TargetBinding, TargetRef, BindingScope, Version | Nr. 1/3/6 connectorId, connectorVersion, proposedBy, approvedBy, blockedCode ergänzen; bestehende Felder bleiben |
| Nr. 3, Satz 1 | normalisierte Adresse und Teilbaum; Überlappung nur bei gleicher Zielart, Adresse, Containerüberlappung und Klassen | Nr. 5 Zielart und fachdomänenfremde Klassen kein Trennungsbeleg; gemeinsame konservative Bereichsprüfung |
| Nr. 3, Satz 2 | Vorlage/Freigabe, prüft alle Bindungen inkl. IAM/Mandanten; gleiche coordinationRef | bleibt, explizite Nachweisbindung der Version ergänzt |
| Nr. 3, Satz 3 | Betreiberpflicht bei unabhängigen Installationen | bleibt, auch bekannte Adressaliasse einbeziehen |
| SPEC-675 Nr. 5, Portform | propose/approve/block/adopt/releaseRemoval/resource | bleibt; Nr. 10 erneute Vorlage mit vorhandener bindingId und version als erwarteter Revisionsstand |
| Nr. 5, Satz 1 | jede Operation Autorisierung, approve andere Person | bleibt, Nr. 3 getrennte Vorlage und Freigabe auch nach Wechsel; R2, F-1/F-4: unabhängig behobene Sperrgründe und tatsächlich beobachteter Vorab-Abgleich |
| SPEC-677 Nr. 2 a), Satz 1 | Mandant und ACTIVE, sonst keine Ziel-/Secret-Zugriffe | bleibt, Nr. 2/9 Version/Identität je Aufruf, bei unfreigegebener Version abweisen, Entzug sichtbar behandeln; R2, F-2/F-3: disjunkte Rangfolge, Auftrags- plus Sicherheitsbefund, Bindungsrevision im laufenden Auftrag |
| SPEC-678 Nr. 1, Portform | descriptor/read/list/apply, Ergebnisformen, Session | bleiben |
| Nr. 1, Satz 1 | Session enthält Mandant, Bindung und SecretRef | bleibt |
| Nr. 1, Satz 2 | secrets nur Referenz je Versuch | bleibt |
| Nr. 1, Satz 3 | keine fachliche Entscheidung; technische Grenzen und unsupported | bleibt, Nr. 5 eindeutige Kompositionszuordnung |
| SPEC-678 Nr. 2, Satz 1 | Deskriptorform und ConnectorClass | Nr. 1/8 Identität/Version hinzufügen |
| Nr. 2, Satz 2 | Garantie erst bei bestandenem Vertrag in Produkt/Version/Konfiguration | Nr. 8 explizite Connector- und Zielproduktversion, Versionsgleichheit allein trägt keinen Nachweis |
| Nr. 2, Satz 3 | kein allgemeines CRUD | bleibt |
| SPEC-677 Nr. 3, alle Sätze | unbekannter Ausgang sperrt; Nachweise je Garantie; ohne Garantie Quarantäne | Nr. 4/11 alter Aufrufkontext bestimmt sichere Fortsetzung; neuer Connector bedarf freigegebener Bindung und nachweisbarer Kontinuität |
| SPEC-677 Nr. 5, RESUME | autorisiert, Lesen, keine Prüfung oder Sperre ohne Nachweis aufgehoben | bleibt, explizites Querverweis auf Nr. 3 |
| SPEC-679 Nr. 1/2/3 | Inventur, Audit, vorhandene Datensätze | bleiben, vorhandene Audit- und Datenform tragen die Versionssperre und den beleggebundenen Sperrkontext |
| SPEC-680 Nr. 2/4, SPEC-988 Nr. 4 | Restore hält nur erlaubende Änderungen zurück, Entzüge sofort | bleibt unter geltenden technischen Ausführungsprüfungen; kein Wechsel der Restore-Regel |
| SPEC-453 Nr. 1–3 | IAM-Komposition, reservierte Zielarten, ein Connector, bestehende Startprüfungen | bleibt |
| SPEC-119 Nr. 3, SPEC-139 | Auftragszustände, Lease, Fehlerklassen | bleibt; versionsbedingte Abweisung vor Versand nutzt vorhandene Retry-/Quarantäne-Ausgänge mit ausdrücklich nicht verbrauchter Versuchszahl bei Versionsabweichung |
| SPEC-681 | Fehlercodes | neuer Versionsabweichungscode; vorhandene Startfehler referenzieren |
| SPEC-682 | PRV-CT-01–27 und PTC-CT-01–05 | alle bleiben; separate neue Fälle ab 28/06 |
| Anforderungsmatrix [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); Verfeinerung [LH-FA-62.a](../../../../spec/specification.md#lh-fa-62a--fachdomänenunabhängige-provisionierung) | Verweise und Fallbereich, Prüfreihenfolge | geänderte technische Prüfung und erweiterter Fallbereich; bestehende Nachweise bleiben |
| ARC-222, ARC-223, §4 Sequenz und Vertrauensgrenze | Bestand aller Bindungen und Prüfungen vor Schreiben | Versionsbindung und Sperrkontext einfügen, vorhandene Kanten bleiben |

**Bau-Zellen:** Der vollständige Anschluss steht in §3 von
[slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Die neuen Fälle
`PRV-CT-28` bis `PRV-CT-39` und `PTC-CT-06` bis `PTC-CT-07` binden die dort genannten Erwartungs- und
Gegenprobenzellen. Die bisherigen Fälle bleiben erhalten. Die drei Liefer-Punkte des 541-Plans tragen weiterhin
Bibliothek, Restore-Vertrag und IAM-Migration; die neuen Zellen konkretisieren diese.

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

Zum Start dieses Slice setzte der damalige Wellenplan die W4-Closure für die Wellen-Eröffnung und alle
W16-Produktstarts voraus. Der nun geltende [Wellenplan](../wave-016-fachdomaenenunabhaengiges-blf.md) zieht
die Eröffnung vor; die W16-Produktstarts setzen weiterhin die W4-Closure und die geltenden jeweiligen
Trigger voraus. [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) beginnt nach
der tatsächlichen W16-Eröffnung und 559 in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Überschneidungsprüfung nach Festlegung Nr. 5 verlangt
  eine normierte Zielart über alle Fachdomänen. Diese ändert die Zielbindungen von `iam` nach `SPEC-674` Nr. 4 a)
  über die Felder hinaus, die dieser Slice nennt. Dann trägt ein eigener Spec-Slice die Zielart, und dieser behält
  Nr. 1 bis 4 und 6 bis 8.
- `in-progress` → `open` (blockiert): Das Spec-Review stellt fest, dass
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und i) die Sperre
  bei Abweichung oder die Behandlung einschränkender Aufträge nach §3 Nr. 9 nicht tragen. Dann braucht es eine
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

Die Prüfung der vier offenen Punkte ist in §3 dokumentiert:

- Reicht die Spezifikation, oder braucht es eine Änderung des Lastenhefts? — **Ausgang:** entfallen durch die
  Bewertung: Die Spezifikation reicht, ohne Change Request. Getragen ist sie von
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und i), nicht von k).
  Bestreitet das Spec-Review das, gilt die Rückführung nach §4.
- Ist eine ADR nötig? — **Ausgang:** entfallen; die angenommene
  [ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) ergänzt
  [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ohne `Supersedes`. Sie ist Liefer-Punkt
  dieses Slice; die Entscheidung über die Überschneidung (Festlegung Nr. 5) trägt sie.
- Gilt Bitte 2 auch für IAM-Connectoren? — **Ausgang:** entfallen durch die Bewertung: Die Prüfung gilt über
  `IamTargetConnector` mit, beim Start und je Versuch. Die Freigabe für `iam` ist aber die Komposition des Betreibers.
  Die technisch gültige, bisher aktive Bindung bleibt `ACTIVE` mit Befund `CONNECTOR_VERSION_CHANGED`, damit
  [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) und
  [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 6 gelten (Festlegung Nr. 6).
- Bestandsbindungen ohne Version und Downgrade? — **Ausgang:** entfallen durch die Bewertung: Die Version ist
  Pflichtfeld ab dem ersten Schema der Bibliothek. Eine Bindung ohne Version gilt außer bei `iam` als abweichend und
  wird gesperrt. Der Vergleich ist exakte Textgleichheit, auch ein Downgrade sperrt (Festlegung Nr. 1).

Die zweite Rückmeldung von Open NET hat drei konkrete Entscheidungen in §3 Nr. 9 bis 11 erhalten. R2 ist nach
der [gezielten Nachschau](../../../reviews/2026-12-22-slice-559-adr-0154-spec-nachschau-r2.md)
mit allen vier Befunden geschlossen vom Operator am 2026-12-22 freigegeben.

Risiken:

- Festlegung Nr. 5 entscheidet die Überschneidung unabhängig von `targetKind`. Sie kann die Zielbindungen von `iam`
  nach `SPEC-674` Nr. 4 a) und d) berühren, also auch den Übergang beim Upgrade. Die Satztabelle führt dazu jeden Satz
  von Nr. 4 a) und d). Die konservative Bereichsprüfung benötigt keine neue öffentliche Zielart.
  Wird die Änderung größer, gilt die Rückführung nach §4.
  — **Ausgang:** entfallen; die geprüfte R2-Festlegung trägt die konservative gemeinsame Bereichsprüfung,
  erhält die Betreiberbindung und benötigt keine neue öffentliche Zielart (Nachschau, Negativbefund
  IAM-Betreiberbindung und Portgrenze).
- Die Aufhebung über `PROPOSED` mit Vier-Augen-Freigabe (Festlegung Nr. 3) weicht von Bitte 2 ab. Open NET baut seine
  eigene Prüfung erst zurück, wenn es den Weg trägt. Dieser Slice entscheidet das nicht; die Antwort an Open NET nennt
  die Abweichung. — **Ausgang:** entfallen für die Lieferung dieses Slice; die geprüfte technische Entscheidung
  erfordert kein vorgelagertes Zurückbauen der Prüfung von Open NET. §7 dokumentiert die Abweichung für den
  separaten Antwortvorgang gemäß §1.
- Der Nachzug von [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
  vergrößert dessen
  Bau, gemessen an den Liefer-Punkten dort. Ob er dort noch in drei Liefer-Punkte passt, prüft der Planner beim
  Nachzug; sonst gilt dessen Rückführung nach `next`. — **Ausgang:** entfallen im geprüften Stand R2; die
  541-Bau-Zellen erweitern die bestehenden drei Liefer-Punkte. Die Nachschau bestätigt den vollständigen
  Bauanschluss und bisherigen Abnahmeumfang.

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

**Freigegebener Prüfstand `074240028`:** Die fachliche Nachschau ist abgeschlossen. Der Operator
hat die gemeinsam geprüfte Fassung R2 am 2026-12-22 freigegeben. Annahme der ADR und die Spezifikationshistorie
sind im Annahmecommit verankert. Die unabhängige Vorabverifikation bestätigt die drei Liefer-Punkte;
der abschließende unabhängige Verifikationsbericht bestätigt die vollständigen Gate- und Closure-Belege.

- **Was hat funktioniert:** Die gemeinsam geprüfte
  [ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md) legt die Connector-Identität,
  vollständige Version und die technische Freigabe der gebundenen Umsetzung fest. Die R2-Spezifikation und Sicht
  tragen die technische Bindungsrevision, den vollständigen Abgleich und den Nachweis der sicheren Fortsetzung.
  Der Normabgleich hat die vorhandenen IAM-Zusagen einschließlich Betreiberbindung, die fachlichen Freigaben,
  die Scope-Prüfung und die Restore-Schutzregeln gemeinsam geprüft. Die Satztabelle und 541-Bau-Zellen sind im
  geprüften Entwurf verankert. Der Scope der Bibliothek bleibt produktneutral. Die tatsächliche Implementierung
  und reguläre Abnahme der neuen Vertragsfälle liegen in 541.
- **Was ging anders als geplant:** Die zwei HIGH- und zwei MEDIUM-Befunde im
  [gemeinsamen R1-Review](../../../reviews/2026-12-22-slice-559-adr-0154-spec-r1-review.md) betrafen die
  durchgehend zu tragenden Sperrgründe, eindeutige Fehlerfolge und zwei neue Pflichtfallorakel. Der Architect hat
  sie im R2-Diff geschlossen. Die
  [gezielte Nachschau](../../../reviews/2026-12-22-slice-559-adr-0154-spec-nachschau-r2.md) bestätigt 0 offene
  Befunde. Sie verankert die Prüfung der sechs geänderten Dokumente mit R1 `39a5bcf8f` und R2 `ec92bcbf2`.
- **Abweichung zum Anliegen von Open NET:** Die erneute technische Freigabe nutzt dieselben Bindungsreferenzen
  mit regulärer Vorlage/Freigabe. Die technische Zulassung und der tatsächlich gebundene Aufrufkontext sind auch
  bei einschränkenden Aufträgen verbindlich; ein unfreigegebener technischer Stand erhält eine nachvollziehbare
  Sperr- und Meldefolge. Die sichere Fortsetzung unbekannter früherer Ergebnisse erfordert die tatsächliche
  Belegbindung der alten und der neuen Umsetzung. Die separate Rückmeldung an Open NET stützt sich auf §3
  und die akzeptierte ADR; sie ist ein anderer Vorgang gemäß §1.
- **Verankerung der Bau- und Nachweiszellen:** Der 541-Plan enthält die vollständigen neuen Fallkennungen
  `PRV-CT-28` bis `PRV-CT-39` und `PTC-CT-06` bis `PTC-CT-07` sowie zugehörige Erwartungs- und Gegenprobenzellen.
  Die bisherigen Pflichtfälle und seine drei Liefer-Punkte bleiben erhalten. Die Anforderungsmatrix enthält
  die erweiterten Fallbereiche. Produktcode, öffentliche IAM-Ports und bestehende Signatur-Baseline blieben
  beim R2-Entwurf unverändert. Die reguläre Fallausführung und der neue generische Signaturstand sind
  Abnahmepflichten in [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- **Nachweis der E2E-Auslöser:** Der Annahmediff `2f0691ed5..074240028` enthält genau diese acht Dateien:
  ```text
  docs/plan/adr/0154-connector-identitaet-und-version-in-der-zielbindung.md
  docs/plan/adr/README.md
  docs/plan/planning/done/slice-559-connector-identitaet-und-version-in-der-zielbindung-festlegen.md
  docs/plan/planning/open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md
  docs/reviews/2026-12-22-slice-559-adr-0154-spec-nachschau-r2.md
  docs/reviews/2026-12-22-slice-559-adr-0154-spec-r1-review.md
  spec/architecture.md
  spec/specification.md
  ```
  Der unabhängige [Verifikationsbericht](../../../reviews/2026-12-22-slice-559-verifikation-vorab.md) bestätigt
  alle acht Dateien, die drei Liefer-Punkte, den Vorab-Satzabgleich und die Abwesenheit eines E2E-Auslösers nach
  `SPEC-542` Anm. 10 Nr. 7. Der Abschlussdiff ergänzt nur Plan-, Review- und Registerdokumente sowie die drei
  tatsächlich erneuerten
  JDK21-Messdateien unter `stempel/`. Der abschließende Verifier bestätigt die Abwesenheit eines E2E-Auslösers.
- **Laufbeleg:** `git diff --check` und `make docs-check-host` auf R2 `ec92bcbf2` mit Exit 0, Dokumentenprüfung
  3396 Dateien, 0 Befunde (im Handoff und der unabhängigen Nachschau verankert). Der Lauf am Annahmestand
  nennt ebenfalls 0 Befunde bei 3398 Dateien. `make stempel-check spec-abdeckung` auf `074240028` Exit 0,
  3043 Fälle mit Kennung, 589 offene Festlegungen, 0 Befunde, Matrix bytegleich. Die drei JDK21-Messdateien
  wurden wegen verschiedener kompilierten Klassenkennungen im ersten Gate-Lauf regulär erneut durch
  `make test` mit entsprechender Stichprobe und `coverage-check` erzeugt (Commit `d83012825`); 23 Module PASS.
  Der vollständige erneute Gate-Lauf
  auf `9d2ee6142` endete mit Exit 0 und gültigem HEAD-Nachweis.
  596 Vertragsfälle PASS, 23 Module über der Untergrenze und je JDK 3531 Prozessformen ohne Befund.
  Die erneuerte JDK21-Messdatei von `blf-testing` trägt den tatsächlichen Stichprobenlauf. Der
  [Abschlussbericht](../../../reviews/2026-12-22-slice-559-verifikation-abschluss.md) bestätigt sämtliche
  fachlichen DoD-Punkte, Gate- und gültige Integrations-/Generatorstempel.
- **Steering-Loop-Eintrag:** Die vollständige Normbindung umfasst bei einer neuen technischen Freigabe sowohl
  sämtliche vorrangigen Sperrgründe als auch die regulären Fehlerfolgen. Jede neue zeitliche Nachweispflicht
  erhält ein konkret beobachtbares reguläres Pflichtfallorakel. Die Beobachtungen aus R1 sind mit den vorhandenen
  Registerkennungen erfasst; R2 korrigiert die betroffenen Festlegungen und die zugehörigen Fälle.
- **Beobachtungs-Register:** Beleg `evidence/slice-559.md` in
  `BEO-ALL/zwei-stellen-derselben-festlegung-ohne-abgleich` (F-1 und F-2) und
  `BEO-ALL/zusage-ohne-prueffall` (F-3 und F-4); beide Beobachtungen sind bereits verkörpert. Die zugehörigen
  Befunde sind durch den geprüften R2-Diff geschlossen.
- **Folge-Slices:** [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md)
  übernimmt den Bau und die vollständige Abnahme gemäß §3. Die neue Situationsklassifikation aus
  [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) erhält eine
  getrennte technische Festlegung in `slice-573` nach 559 und vor 541. Der Operator hat den geprüften Folgeplan
  mit anschließendem Start nach 559 freigegeben. Der Plan wird separat integriert und beansprucht.
- **Risiken aus §6:** Die Risikoausgänge sind nach den geprüften und freigegebenen Norm- und Planbelegen
  in §6 festgehalten.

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

Beim Start erneut gesichtet: Beide Beobachtungen treffen die Entscheidungsprüfung in §3. Die unabhängige Prüfung
prüft die endgültigen Aussagen gegen die tragenden Anforderungen und vorhandenen Connector-Verträge.

Alle berührten Sub-Areas GF.
