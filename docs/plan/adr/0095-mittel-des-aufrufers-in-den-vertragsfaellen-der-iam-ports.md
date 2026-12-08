# ADR-0095: Mittel des Aufrufers in den Vertragsfällen der IAM-Ports und öffentliche Hilfen der Fälle

**Status:** Accepted

**Datum:** 2026-12-04

**Autor:** Claude Code (Architect, w1)

**Bezug:**
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[`LH-QA-20`](../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md)

**Schärft:**
[`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten),
[`SPEC-304`](../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis),
[`ARC-034`](../../../spec/architecture.md#arc-034)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) (Boundary „eigener Adapter“)
verlangt, dass ein Anwender ohne Kenntnis des Quelltexts einen Driving Adapter und einen Driven Adapter schreibt und
die Vertragsfälle des Testkits gegen sie laufen lässt, mit öffentlichen APIs allein. `SPEC-299` Nr. 2 d) sagt dafür,
der Aufrufer übergebe „die Mittel, den `initialState` herzustellen und den Zustand nach dem Aufruf zu lesen“, nicht,
in welcher Form. Die Fälle der Use-Case-Ports (Rollen, Zuweisungen, Angebote, Zugriffe, Governance, Aufträge) haben
diese Form bisher je Port nach Bedarf gewählt: `AccessFixture`, `GovernanceFixture`, `ProvisioningOrderFixture` und
`DrivingAdapterHarness` sind Schnittstellen, die der Aufrufer **umsetzt**, also öffentliche API für Adapter-Autoren.
Offen blieben Mittel, die mehrere Ports zugleich brauchen: eine verstellbare Uhr (Fristen und Fälligkeiten,
`SPEC-315` Nr. 7), der Port der Hintergrundarbeit (`SPEC-531`), das Lesen von Audit, Outbox und Neuberechnungsaufträgen,
eine Berechtigung an Quellobjekt, Art und Ziel (`SPEC-383`), der Aufruf des `IssuerRejectionPort` durch einen Driving
Adapter (`ISO-09`) und das Anlegen von Zustand in einem zweiten Mandanten. Dazu steht die Sichtbarkeit der Hilfen der
Fälle in `blf-testing` offen: `runCases`, `ContractCase` und `oracle` sind `internal`, `open-iam-testing` führt eine
Kopie des Ablaufs, die gegen das Original driftet.

Warum das eine Entscheidung ist und keine Zeile der Spezifikation: Jede Schnittstelle, die der Aufrufer umsetzt, ist
nach außen sichtbar; eine Methode mehr bricht jeden Aufrufer, der sie umsetzt. Die Form legt fest, was künftig additiv
wachsen kann und was nicht. [ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md) nimmt an, dass die Fälle der
IAM-Ports von `blf-testing` „die Hilfen der Fälle“ brauchen; die Kopie widerspricht dieser Annahme.

Annahmen: Das Testkit steht vor 1.0; ein Bruch einer Fixture-Schnittstelle trifft heute allein die Doubles im Testkit.
[ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md) steht auf `Proposed`; fällt sie, fällt der Rahmen dieser
Entscheidung mit.

## Entscheidung

Wir wählen **Fixture-Schnittstellen, die der Aufrufer umsetzt, mit sechs festen Arten von Mitteln, einem Aufbau je Port
und einem Ersatz des `IssuerRejectionPort` aus dem Testkit; die Hilfen der Fälle in `blf-testing` werden öffentlich**
(Option A und Option E):

1. **Aufbau.** Je Port ein `<Port>Subject` aus dem Port des Adapters, einer Fixture und, wo ein Fall Fälliges auslöst,
   `work: IamBackgroundWorkPort` desselben Adapters. Eine Voraussetzung, die ein anderer Port herstellt, stellt die
   Fixture her; der Aufbau trägt nie mehrere Ports der Fälle.
2. **Teil-Interfaces je Art.** Eine Fixture besteht aus Teil-Interfaces, deren Vereinigung sie ist: dem Teil für das
   Herstellen (bei `AccessFixture` der Bestand) und je einem Teil für Uhr, Lesen, Berechtigung und zweiten Mandanten;
   jedes hält `MAX_FUNCTIONS_PER_INTERFACE` (`SPEC-181`). Das legt die Einheit „Interface“ aus wie bei den Teilen eines
   Ports (`SPEC-441` Nr. 10), lockert nichts und braucht keine Ausnahme nach `SPEC-080`. Der Aufrufer setzt die
   Vereinigung um.
3. **Sechs Arten von Mitteln**, geschlossen: Herstellen (im Mandanten A, `forTenant(B)` für B), Lesen (Sichten mit
   Typen aus `blf-api` und `blf-model`: `AuditEventDraft`, `OutboxEntry`, `RecalculationJobView` für die
   BLF-Neuberechnung; Datensatz-Sichten des Testkits und die öffentliche `RoleRecalculationJobView` in
   `open-iam-testing` für Rollenaufträge nach SPEC-299 Nr. 2 d) (2) b)), Uhr (`setNow(at)`; `reset` stellt
   `FIXED_NOW`), Hintergrundarbeit (allein über `work`), Auslösen (über
   den Weg des Frameworks, nie das Ergebnis schreiben), Berechtigung (`permissions` bei Aufrufen mit Kontext
   mandantenweit, `allow(actor, action, on)` an einer Ressource). `FixtureRights` nimmt als `on` ein `ResourceRef`.
   `Object(id)` und `Relation(sourceId, relationTypeId, targetId)` adressieren Objekt und Relation.
   `CampaignProposal(reviewers)` bezeichnet den Policy-Vorschlag beim Anlegen einer Kampagne. `reviewers` enthält
   `CampaignReviewerRef(identityId, dormant)` für jede sichtbare Prüfer-Verknüpfung. `ResourceRef` und
   `CampaignReviewerRef` sind öffentlich in `open-iam-testing`. Die Kennungen haben den Typ `UUID`, die Relationsart
   ist Text, `dormant` ist ein Wahrheitswert. Die Bindung der Policy-Frage folgt SPEC-299 Nr. 2 d) (2) f).
   Eine siebte Art von Mitteln ist eine Änderung dieser Entscheidung.
4. **Uhr als Methode der Fixture** (`AccessFixture.setNow`), nicht als Uhr aus dem Testkit: Der Aufrufer besitzt die
   Zeitquelle seines Adapters schon (`reset` setzt sie auf `FIXED_NOW`); `ClockSubject` führt dieselbe Form als Mittel
   des Aufrufers.
5. **Ersatz des `IssuerRejectionPort`** (`RecordingIssuerRejections`) aus dem Testkit, vom Aufrufer dem Adapter
   eingehängt und im `DrivingAdapterSubject` übergeben, wie `RecordingIntake` für `MessageIntakePort`; er liegt in
   `open-iam-testing`, weil `ISO-09` dort läuft.
6. **Pflicht je Mittel.** Fehlt ein Mittel, ist jeder Fall, der es braucht, nicht ausführbar und kein Bestanden.
7. **Hilfen der Fälle öffentlich:** `runCases`, `ContractCase` und `oracle` in `blf-testing` sind öffentlich;
   `open-iam-testing` entfernt seine Kopie (`IamCases.kt`) und nutzt sie. Ein Ablauf, eine Einstufung.

## Verglichene Alternativen

Form der Mittel:

| Option | Pro | Contra |
|---|---|---|
| **A — Fixture-Schnittstellen je Port-Familie, vom Aufrufer umgesetzt; Mittel in sechs Arten, Teil-Interfaces je Art (gewählt)** | Bestand von vier Fixtures und ihren Doubles bleibt; der Aufrufer setzt um, was sein System kennt (Datenhaltung, Zeitquelle); Orakel lesen typisierte Sichten; wächst additiv | Jede neue Methode bricht Umsetzer der Schnittstelle (vor 1.0 hinnehmbar); der Aufrufer schreibt Code je Familie |
| A′ — dieselbe Form, aber eine Schnittstelle je Fixture mit allen Mitteln und eine Ausnahme in `tools/repo/solid/ausnahmen.txt` | Kein Umbau des Bestands | `AccessFixture` hätte 16 Funktionen gegen 11; eine Ausnahme nach `SPEC-080` lockert die Regel für die Schnittstelle, die am häufigsten wächst, und braucht Begründung und Frist (`AGENTS.md` §3.6) |
| B — eine Weltbeschreibung als Datenstruktur, zwei Methoden `apply(world)` und `snapshot()` | Stabile Schnittstelle; Erweiterung additiv ohne Bruch | Zweites Modell neben den Port-Typen für Zuweisung, Zugriff, Anfrage, Kampagne, Audit; Lesen von Audit und Outbox nur als Schnappschuss; Neubau aller Fixtures und Doubles |
| C — der Aufrufer übergibt die Driven Ports (`RecordStore`, `OutboxStore`, `AuditChainStore`, `Clock`), das Testkit stellt Zustand selbst her und liest | Kein Fixture-Code beim Aufrufer | Das Testkit müsste die Datensatz-Layouts der Fachmodule kennen (Kante auf Fachmodul, [ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md) Nr. 2 verbietet sie); ein Adapter ohne eigene Datenhaltung (Client einer weiteren Komposition) kann es nicht |
| D — kein Mittel; Zustand nur über die Ports herstellen und lesen | Nichts Neues, nichts zu umsetzen | `everActive`, Person, Zuordnung der Principals, Zugriffe, Beziehungsarten, Audit und Outbox sind über keinen Port herstellbar oder lesbar; Pflichtfälle blieben unprüfbar |

Sichtbarkeit der Hilfen der Fälle:

| Option | Pro | Contra |
|---|---|---|
| **E — `runCases`, `ContractCase`, `oracle` öffentlich, Kopie entfällt (gewählt)** | Ein Ablauf, keine Drift; entspricht der Annahme von [ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md); drei Namen mehr in der API | Die drei Namen gehören zur öffentlichen Release-API von `blf-testing` (SPEC-079); `oracle` ist ein Name auf oberster Ebene des Pakets |
| F — Kopie behalten, per Test an das Original binden | Keine neue API | Der Test müsste das Verhalten des Originals ein zweites Mal beschreiben (zwei Tabellen driften gegeneinander) oder Quelltext lesen (spröde); die Kopie bleibt |
| G — Kopie behalten ohne Bindung | Kein Aufwand | Driftet, bis ein Fall rot wird oder, schlimmer, nicht rot wird: Ein Fall wird in einem Modul als `ERROR`, im anderen als `FAIL` berichtet |

## Konsequenzen

- Positiv: Ein Adapter-Autor findet für jeden Port dieselbe Form: Aufbau, Fixture, Uhr, `work`, Sichten. Die offenen
  Fälle der Zeitsteuerung, des Lebenszyklus, des Audits und der Ereignisse sind baubar, ebenso die Aufruf-Hälfte von
  `ISO-09` und die Bindung der Berechtigung an Quellobjekt, Art und Ziel.
- Positiv: `blf-testing` und `open-iam-testing` stufen Fälle gleich ein; die Kopie entfällt.
- Negativ: Jede neue Pflichtmethode einer Fixture-Schnittstelle bricht Aufrufer, die sie umsetzen. Sobald das
  Artefakt eine freigegebene Referenz hat, folgt ein Bruch der Versionsentscheidung nach SPEC-079, auch vor 1.0.
  Ein optionales neues Mittel kann über eine ergänzende Schnittstelle wachsen. Ab 1.0 gilt die Regel unten.
- Negativ: `blf-testing` führt drei Namen mehr in der öffentlichen API. Sie gehören zum Release-Vergleich nach
  SPEC-079, sobald eine freigegebene Referenzversion für das Artefakt vorliegt.
- Folgepflicht: Fixtures, Aufbauten, Doubles und Verletzungen in `open-iam-testing` ziehen nach (je Mittel ein Fall mit
  Verletzung); `IamCases.kt` entfällt; die Anwenderdokumentation nennt je Port Aufbau und Mittel
  ([`SPEC-299`](../../../spec/specification.md#spec-299--eigener-adapter-zugang-zu-ports-vertragsfällen-und-hilfsartefakten)
  Nr. 4).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| Fälle mit Verletzung (Mengengleichheit je Katalog) | Je Mittel ein Fall mit Verletzung: Uhr ohne Wirkung, `work` ohne Lauf, Adapter ohne Aufruf von `record`, Erlaubnis ohne Zielbindung. Der Kampagnenfall hält Principal und Aktion gleich und variiert eine sichtbare Prüfer-Verknüpfung. | `make contract-test` |
| Test in `blf-testing` (Sichtbarkeit) | `runCases`, `ContractCase` und `oracle` sind öffentlich (Reflexion auf den Modifikator) | `make test` |
| `OneRunnerTest` in `open-iam-testing` (keine zweite Fassung) | Die Kopie `IamCases.kt` entfällt; `open-iam-testing` führt keinen eigenen Läufer neben `runCases` | `make test` |
| a-check (`shapes`, Kanten) | Kanten von `open-iam-testing` unverändert nach [ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md); die Sichten nutzen allein Typen aus `blf-api` und `blf-model` | `make architecture-check` |
| Prüfung der Schnittstellenbreite | Jedes Teil-Interface einer Fixture hält `MAX_FUNCTIONS_PER_INTERFACE`; `iam/testing` liegt in der Prüfmenge, keine Ausnahme | `make solid-check` |

**Abgleich mit dem Release-ABI:** Die öffentlichen Testkit-Oberflächen sind nach
[`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag) Gegenstand des Release-Vergleichs
für beide veröffentlichten Artefakte. Das betrifft insbesondere `runCases`, `ContractCase`, `oracle`, Fall-Einstiege
und die öffentlichen Fixture-Schnittstellen. Neue beobachtbare Mittel können als optionales Zusatzinterface mit
Teil-Vermerk geführt werden, wenn die betreffende Beobachtung optional ist. Eine neue Pflichtmethode in einer
bestehenden Fixture wird als Bruch geprüft und folgt
der Versionsentscheidung nach SPEC-079. Bis zur ersten Freigabe gibt es keine ABI-Referenz je Artefakt.

## Re-Evaluierungs-Trigger

Die Entscheidung wird erneut geprüft, wenn eine dieser Bedingungen eintritt:

- das Testkit erscheint als 1.0, oder der ABI-Vergleich erfasst die Fixture-Schnittstellen (dann Nr. 2 und die Regel
  zum Wachstum);
- ein Adapter-Autor kann seinen Zustand über die Mittel nicht herstellen oder lesen (etwa ein Client einer weiteren
  Komposition ohne Zugriff auf die Datenhaltung): Option B oder C;
- ein Fall braucht eine siebte Art von Mittel;
- [ADR-0092](0092-testkit-der-iam-ports-als-eigenes-modul.md) wird abgelehnt oder abgelöst.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-04 | Proposed | — |
| 2026-12-08 | Accepted | Freigabe des Operators für die vorliegende Fassung |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
