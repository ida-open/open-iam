# Slice slice-838: Nicht lesbare Zeile in Provisionierung, Zuweisung und Rollenneuberechnung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md). Der erste Träger der
Regel ist der Worker der Provisionierungsbibliothek
([slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md)).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-41](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) ·
[LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-125` e) · `SPEC-128` · `SPEC-225` Nr. 3 · `SPEC-315` Nr. 5 e) ·
`SPEC-450` Nr. 2 d) · `SPEC-451` Nr. 1 · `SPEC-455` · `SPEC-483` Nr. 9 c) · `SPEC-486` Nr. 1 d) · `SPEC-531` Nr. 1 und
Nr. 4 · `SPEC-674` Nr. 3 · `SPEC-675` Nr. 7 f) (2) · `SPEC-677` Nr. 1 e), Nr. 3 und Nr. 6 d) · `SPEC-679` Nr. 4 b) ·
`SPEC-682` (`PRV-CT-229`) · `SPEC-989` Nr. 2 und Nr. 3 · `SPEC-998` Nr. 6 · `SPEC-999` Nr. 2 · `SPEC-1016` ·
`SPEC-1017`. Die Texte liegen auf `main`; der Slice baut sie und ändert sie nicht.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lässt sich die gespeicherte Zeile eines fälligen Provisionierungsauftrags, einer fälligen Zuweisung oder eines
Auftrags der Rollenneuberechnung nicht lesen, hält sie die übrigen fälligen Einheiten ihres Mandanten nicht auf, und der
Betreiber erfährt, welche Zeile es ist. Den Vertragsfall `BGW-SC-10` und das Signal für die Aufträge anderer Fachdomänen
baut slice-839 mit seinem Worker; dieser Slice liefert die Vertragsfälle für die Arbeiten der IAM-Module, bevor sie
gebaut werden.

**Ausgangslage:** `SPEC-486` Nr. 1 d) legt das für Neuberechnung, Prozessschritt und Abbruch fest;
[slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) baut es. Für Provisionierungsaufträge und die
Arbeiten der IAM-Module, die ein Recht entziehen können, gilt es seit der Festlegung ebenso; gebaut ist es dort nicht.

**Träger des Baus:** Den Speicher der Aufträge baut
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), ihren Worker
[slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md), die Folge mehrerer Aufträge
[slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md), den Umzug von `iam`
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), die fälligen Zuweisungen
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md). Die Rollenneuberechnung baut
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md), Löschen und Leeren der Aufträge
[slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md), die Freigabe nach einem Restore
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md), die Tilgung
berechneter Werte [slice-587](slice-587-berechnete-werte-geloeschter-objekte-in-auftraegen-und-bericht-tilgen.md).
Fällige Übergänge des Lebenszyklus (`LIFECYCLE_DUE`) baut
[slice-623](slice-623-lebenszyklus-datierung-und-ruheeintraege-der-identitaet-bauen.md), fällige Anfragen und Fristen
(`GOVERNANCE_DUE`, `REQUEST_EXECUTION`) slice-508, die Neuableitung nach einer Zielfreigabe (`TARGET_DERIVATION`)
slice-507.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neuberechnung, Prozessschritt und Abbruch — [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md).
- `TENANT_ERASURE`, `PRINCIPAL_LINK_EXPIRY`, `SOURCE_*`, `INVENTORY_RUN`, `DRIFT_CHECK`, `EXEMPTION_EXPIRY` und die
  übrigen Arbeiten des Kerns — für sie bleibt das Scheitern des Mandanten mit Signal. Für `LIFECYCLE_DUE`,
  `GOVERNANCE_DUE`, `REQUEST_EXECUTION` und `TARGET_DERIVATION` gilt die Regel; `BGW-SC-10` steht für sie bereit.
- `BGW-SC-10` in `blf-testing` samt der Schnittstelle, die eine Zeile unlesbar macht, und `blf.work.row.unreadable` für
  `DOMAIN_PROVISIONING_ORDER` — slice-839, weil sein Worker sie zuerst braucht.
- Die Umsetzung in den Arbeiten — sie liegt bei ihren Trägern; der heutige Worker der IAM-Provisionierung entfällt
  mit slice-660.
- Das Reparieren der Zeile — dafür ist der Betreiber zuständig.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Vertragsfälle:** `open-iam-testing` führt `BGW-SC-10` für die Arbeiten der IAM-Module und die Fälle zum fälligen
      Ende und zur Ableitung des Sollzustands; eine gestellte Umsetzung besteht sie, jede gezielte Verletzung wird rot
      (NP-1 bis NP-4, NP-6 und NP-16).

### Abnahme- und Closure-Pflichten

- [ ] §3 nennt je Zelle den Ausgang am Stand vor dem Bau (rot oder grün), und jede Zelle wird unter ihrer Mutation rot;
      die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
      `make e2e-embedded` startet dafür über den Budget-Runner im Modus `auto` mit `--closure`; §7 nennt auch
      Betriebsart und Grund.
- [ ] `make gates` grün.
- [ ] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/testing/blf-testing/src/main/` (`BackgroundWorkScenarios.kt`) | read | `BGW-SC-10` samt optionaler Schnittstelle der Fixture liefert slice-839 |
| `iam/testing/open-iam-testing/src/main/` (`RoleRecalculationScenarios.kt`, `AccessDueScenarios.kt`, `GovernanceDue.kt`, `MemoryAccessWork.kt`) | update | NP-1 bis NP-4, NP-6 mit gezielter Verletzung |
| `iam/testing/open-iam-testing/src/main/` (`ProvisioningOrderContract.kt`) | read | den Auftrag deckt `PRV-CT-229`, Träger slice-839, slice-840 und slice-660 |
| `harness/README.md`, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | Zeilen der geänderten Targets, Matrix und Stempel aus den Läufen |

### Festlegung

Sie steht in der Spezifikation (Stellen im Kopf, [Review](../../../reviews/2027-01-01-slice-838-plan-review.md)).

**Provisionierungsaufträge (Vorrang für slice-541 und slice-839).** Wie slice-836: Die Zeile bleibt, kein Worker
übernimmt sie, die übrigen laufen, Zähler und Warnung nennen sie, nach der Heilung läuft sie nach ihrem gespeicherten
Stand weiter. Angaben, die trotz des Defekts lesbar sind, gelten wie in jedem Auftrag.

**Reihenfolge je Konto:** Andere Konten warten nie. Im selben Konto darf ein **späterer** Auftrag (größere
`desiredVersion`) vorbei, sobald die Lease der nicht lesbaren Zeile abgelaufen ist.

- Der spätere trägt den ganzen aktuellen Sollzustand samt allen früheren Entzügen. Müsste er warten, hielte eine defekte
  Zeile jeden weiteren Entzug des Kontos auf
  ([`LH-FA-62`](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e),
  [`LH-QA-02`](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf)).
- Ein alter Stand überholt keinen Entzug: Mit dem Beginn des jüngeren ist die alte Zeile `DISCARDED`, ihre Lease endet.
  Ihr Worker verliert so auch den Nachtrag seiner gelieferten Kennung, wenn der jüngere schon eine eingetragen hat.
- Ein offener Aufruf des alten bleibt in `calls`. Ein Entzug läuft trotzdem (`SPEC-677` Nr. 3 e)), eine Erweiterung
  wartet.
- Löschauftrag vor einer Reaktivierung (`SPEC-225` Nr. 3 d)): Auch er endet mit dem Beginn des jüngeren; sonst löschte
  er nach der Heilung ein wieder aktives Konto. Das entspricht dem Ausgang bei `QUARANTINED`.
- Kommt es auf den Inhalt an, gilt die Zeile als anlegend und ihr Sollzustand als abweichend. Eine Sperre erzeugt so
  immer einen jüngeren Auftrag.
- Gleiche `desiredVersion` (Fachdomänen mit getrennten Aufträgen je Art): Die vorhandene Reihenfolge gilt mit Zustand
  und Art der Zeile. Der Entzug läuft; die Erweiterung wartet auf einen nicht lesbaren Entzug. Bei einer Übernahme
  sendet keiner ihrer Aufträge.

**Löschen und Tilgen.** Ein Vorgang, der Werte oder externe Kennungen entfernt, scheitert an der Zeile nicht und
erreicht sie in jedem Zustand. Ist die Angabe lesbar, gilt der normale Weg. Sonst leert er alles, was solche Angaben
tragen kann, ohne es zu lesen.

- Ein abgeschlossener Auftrag behält seinen Zustand, Kennungen, Codes, Zeitpunkte und lesbare Nachweise bleiben.
- Ein geleerter offener ist überholt und `DISCARDED`. Gibt es keinen jüngeren, entsteht in derselben Transaktion einer
  mit dem heutigen Sollzustand; so geht kein ausstehender Entzug verloren.
- Das gilt für das gelöschte Objekt (`SPEC-125` e)), für Ressourcen mit weiterem Bedarf (`SPEC-679` Nr. 4) und für
  berechnete Werte in Aufträgen anderer Objekte (`SPEC-999`).

**Freigabe nach einem Restore.** Die Zeile hält die Freigabe der übrigen nicht auf.

- Betrifft sie eine andere Person, geht sie wie jede andere nach `PENDING`; dafür muss ihr Inhalt nicht lesbar sein.
- Betrifft sie die eigene Person, bleibt sie `HELD`, und ihr Paar erhält `retainedHold`. Der Vorbehalt gilt auch für
  jeden jüngeren Auftrag; dessen Entzüge laufen.
- Ist die festgehaltene Person nicht lesbar, entscheidet bei einer `PERSON` das Subjekt des Paars. Bei einer
  Dienstidentität gilt die Zeile als eigene Person, weil eine frühere Verantwortliche nicht auszuschließen ist. Das
  endet mit der Heilung oder mit dem nächsten jüngeren Auftrag und der Freigabe durch eine andere Person.

**Zuweisungen und Zugriffe.** Ein Beginn wartet. Ein fälliges **Ende wirkt trotzdem**, wenn die Spalten dafür lesbar
sind. Das folgt aus [`LH-FA-41`](../../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen) b) und `SPEC-402` Nr.
8 (fehlende Urheber halten einen Entzug nicht auf). Eine andere, nicht lesbare Zuweisung derselben Identität hält weder
das Ende noch eine Sperre auf: Gelesen werden von ihr allein Rolle, `state` und `validTo`. Ist davon etwas nicht lesbar,
erhält sie, was die jüngste Zielvorgabe schon trägt, und fügt nichts hinzu. Kein wirksames Recht entfällt.

**Rollenneuberechnung.** Wie slice-836; die übrigen Rollenaufträge laufen.

**Weitere Arbeiten.** Dieselbe Regel gilt für `LIFECYCLE_DUE`, `GOVERNANCE_DUE`, `REQUEST_EXECUTION` und
`TARGET_DERIVATION`: Auch dort trägt eine andere Einheit desselben Mandanten einen Entzug. Produktiv gebaut ist keine
davon. Nicht betroffen sind `TENANT_ERASURE`, `PRINCIPAL_LINK_EXPIRY`, `SOURCE_*`, `INVENTORY_RUN`, `DRIFT_CHECK` und
`EXEMPTION_EXPIRY` sowie die übrigen Arbeiten des Kerns: Für sie bleibt das Scheitern des Mandanten mit Signal.

**Signal.** Eigener Zähler `iam.work.row.unreadable` (`SPEC-1017`), weil `SPEC-130` das Präfix trennt und
`…tenant.failed` schon so geteilt ist. Aufträge anderer Fachdomänen zählt `blf.work.row.unreadable`.
Übergehen und Melden nutzt den gemeinsamen Baustein in `blf-model`; wer zuerst baut, slice-836 oder slice-839, legt ihn
an. Der Name des Zählers ist sein Parameter.

**Portform.** `claim`, `byResource` und `held` des `OrderStore` liefern `StoredOrder`, nach dem Vorbild von `StoredJob`;
neu ist `changeUnreadable` (freigeben, Lease beenden, leeren, verwerfen; je ohne den Inhalt zu lesen). Den
Port baut slice-541; der Connector-Vertrag aus slice-824 enthält ihn nicht.

### Hingenommen

- Trägt die Zeile den jüngsten Entzug, bleibt er bis zur Heilung oder bis zur nächsten Änderung aus. Ein automatischer
  Ersatzauftrag ginge über slice-836 hinaus.
- Abfragen einzelner Aufträge und der Verlauf einer Ressource können an der Zeile scheitern (`load`, `history`).
- Eine neue Übernahme ist `WRITE_LOCKED`, solange die nicht lesbare Zeile in `IN_PROGRESS` oder `RECONCILING` steht.
- Leert das Löschen den letzten erfolgreichen Auftrag, fehlt der früher geschriebene Wert. Ein Ziel, das ein Konto nur
  als Ganzes ersetzt, ein solches Pflichtfeld verlangt und es beim Lesen nicht liefert, kann den nächsten Entzug
  ablehnen; er ist dann gemeldet und von Hand auszuführen. Der Wert war vorher nicht lesbar; behalten hieße, ihn nicht
  zu löschen.
- Ein Recht mit nicht lesbarem Ende kann bis zur Heilung über seine Frist bestehen; es ist gemeldet. Das gilt für die
  Zeile selbst ohnehin.
- Der Entzug von Hand an einer nicht lesbaren Zuweisung (`revoke`) bleibt ungeregelt.

### Zellen

| Zelle | Aufbau | Erwartung | Rote Mutation | Träger, Stufe |
|---|---|---|---|---|
| NP-1 | `BGW-SC-10` je Arbeit: drei fällige Einheiten, Zeile der ersten nicht lesbar (bei `ASSIGNMENT_DUE` ein Beginn), eine übrige ist ein Entzug | `WorkResult(2, false)`, der Entzug wirkt genau einmal, die Zeile ist unverändert | a) Lesefehler beendet die Gruppe; b) Zeile zählt in `more` | 839 Fall, Schnittstelle und Umsetzung seiner Arbeit; 838 Vertrag der IAM-Arbeiten; 507, 508 an ihrer Umsetzung |
| NP-2 | NP-1 dreimal in 300 s, einmal danach | Zähler steigt je Aufruf um 1; zwei Warnungen mit `order_id` bzw. `table` und `record_id`, ohne Inhalt und Ausnahmetext | a) still übergangen; b) Warnung je Aufruf | wie NP-1, Unit |
| NP-3 | NP-1, danach Zeile lesbar | nach gespeichertem Stand bearbeitet, genau einmal | Übergehen ändert Zustand, Versuche oder Lease | wie NP-1 |
| NP-4 | `TransactionFailed` beim Lesen | Mandant gescheitert, `…row.unreadable` unverändert | Ausfall gilt als nicht lesbare Zeile | wie NP-1, Unit |
| NP-5 | `claim`, `byResource`, `held` mit einer nicht lesbaren Zeile vor lesbaren, `limit` 1; `PRV-CT-229` (8): `TransactionFailed` beim Lesen | `claim` liefert sie ohne `order`, ohne Lease, und übernimmt die nächste lesbare; (8) Mandant gescheitert | a) Zeile fehlt; b) Zeile zählt in `limit`; c) Lease gesetzt; d) Ausfall gilt als nicht lesbare Zeile | 541, Vertrag und PostgreSQL; (8) an der Arbeit 839; `held` 674 |
| NP-6 | fälliges Ende von Zuweisung und Zugriff, a) Urheber nicht lesbar, b) `validTo` lesbar, `version` nicht | a) beendet, Relation entfernt, genau ein `CAUSES_UNKNOWN`, gemeldet; b) bleibt, gemeldet | a) Ende wartet; b) Ende ohne Compare-and-Set | 838 Vertrag; 508 |
| NP-7 | `PRV-CT-229` (1), (4), (5): alter Auftrag nicht lesbar, jüngerer entzieht R; danach alter lesbar | jüngerer `VERIFIED`, bei laufender Lease erst nach ihrem Ablauf; alter mit dessen Beginn `DISCARDED`, auch nach der Heilung ohne Schreibaufruf; R fehlt | a) jüngerer wartet auf die Heilung; b) Lease nicht beachtet; c) alter schreibt nach der Heilung; d) `endedAt` bleibt leer | (1) 839; (4) 840, Unit; `HELD` und (5) 674; 660 für `iam` |
| NP-8 | `PRV-CT-229` (2), (3): gleiche `desiredVersion`; Übernahme | Erweiterung wartet, Entzug läuft; bei der Übernahme sendet keiner | a) Erweiterung überholt den Entzug; b) Entzug wartet auf die Erweiterung; c) Teil der Übernahme gesendet | 840; (3) 695 |
| NP-9 | `PRV-CT-229` (6): Löschauftrag nicht lesbar, Reaktivierung | Konto wird aktiviert; die Heilung danach löscht nichts; Heilung davor: Löschauftrag läuft zuerst | alter bleibt beim Beginn des jüngeren offen | 660 |
| NP-10 | `PRV-CT-229` (7), (14): Löschen des Quellobjekts mit offener und mit `VERIFIED` Zeile; Stilllegen mit Zeile in `IN_PROGRESS` | offene `DISCARDED`, `VERIFIED` bleibt, kein synthetischer Wert in der Tabelle; Stilllegen erst nach Ablauf der Lease möglich | a) Löschen scheitert an der Zeile; b) Wert bleibt in der abgeschlossenen; c) `VERIFIED` wird `DISCARDED`; d) `IN_PROGRESS` sperrt auf Dauer | 666, PostgreSQL; `iam` 660; (14) 697 |
| NP-11 | `PRV-CT-229` (9): weiterer Bedarf bleibt, ältere Zeilen in `VERIFIED`, `HELD`, `IN_PROGRESS` | kein Wert mehr in den alten Zeilen, der jüngere entzieht | alte Zeile bleibt beim Entstehen des jüngeren unverändert | 666, PostgreSQL |
| NP-12 | `PRV-CT-229` (10): Tilgung eines berechneten Werts in Aufträgen eines anderen Objekts | `erased` gelingt, Wert in keiner Zeile, `VERIFIED` bleibt, der neue Auftrag entzieht | a) Transaktion scheitert; b) Zeile übergangen; c) kein neuer Auftrag, Entzug fehlt; d) lesbare Angaben mit geleert | 587, PostgreSQL |
| NP-13 | `PRV-CT-229` (11): Freigabe nach Restore, Zeile zur eigenen und zu einer anderen Person, Dienstidentität ohne lesbare Person | übrige laufen; eigene bleibt `HELD`, `retainedHold` am Paar; der jüngere entzieht und wartet mit dem Recht bis zur Freigabe durch eine andere Person; nach der Heilung ist `held` der freigegebenen leer | a) Freigabe scheitert ganz; b) kein `retainedHold`; c) Dienstidentität gilt als fremd; d) Entzug wartet mit; e) `held` bleibt nach der Heilung stehen | 535 |
| NP-14 | `PRV-CT-229` (12): Anlage in `PENDING` nicht lesbar, `SECURITY_HOLD`, Heilung | jüngerer mit `DISABLED`, kein aktives Konto | Zeile gilt nicht als anlegend | 660 |
| NP-15 | `PRV-CT-229` (13): Worker nach `CREATE` angehalten, jüngerer legt an, Worker kehrt zurück | gelieferte Kennung des jüngeren bleibt | `leaseVersion` bleibt beim Beginn des jüngeren gleich | 660 |
| NP-16 | lesbare Zuweisung fällig, eine andere derselben Identität nicht lesbar: a) Rolle, `state`, `validTo` lesbar, b) `validTo` nicht; dazu Sicherheitssperre | Ende und Sperre wirken; a) und b) das Recht der anderen bleibt, auch wenn beide Rollen dieselbe Gruppe verlangen; b) nach einer Sperre und ihrem Aufheben kommt es ohne lesbare Angaben nicht neu hinzu | a) Ableitung scheitert an der Zeile; b) Zeile zählt nicht; c) Zeile fügt ein Recht hinzu | 838 Vertrag; 508 |

### Satztabelle

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 d), `SPEC-531` Nr. 1: hält keine andere Einheit auf | NP-1, NP-3 |
| `SPEC-486` Nr. 1 d): Lesen scheitert oder Angabe fehlt | NP-4 |
| `SPEC-486` Nr. 1 d) (2), `SPEC-531` Nr. 1, `SPEC-1016`, `SPEC-1017`, `SPEC-128`, `SPEC-455` | NP-2 |
| `SPEC-531` Nr. 4 | NP-1 |
| `SPEC-674` Nr. 3: `StoredOrder`, `claim`, `byResource`, `held`, `changeUnreadable` | NP-5, NP-7, NP-10, NP-13 |
| `SPEC-119` Nr. 3, „Nicht lesbarer Auftrag“ a), c); `SPEC-225` Nr. 3; `SPEC-677` Nr. 1 e) und Nr. 3 | NP-7 |
| ebenda b) | NP-8 |
| ebenda d); `SPEC-225` Nr. 3 d) | NP-7, NP-9 |
| ebenda a): Lease des alten endet | NP-15 |
| ebenda e), f); `SPEC-125` e), `SPEC-451` Nr. 1 | NP-10 |
| ebenda c), f); `SPEC-679` Nr. 4 b) | NP-11 |
| ebenda f); `SPEC-998` Nr. 6, `SPEC-999` Nr. 2, `SPEC-450` Nr. 2 d) | NP-12 |
| ebenda g); `SPEC-225` Nr. 3; `SPEC-675` Nr. 7 f) (2) | NP-14, NP-10 |
| ebenda h); `SPEC-989` Nr. 2 und Nr. 3, `SPEC-677` Nr. 6 d), `SPEC-483` Nr. 9 c) | NP-13; `SPEC-483` Nr. 9 c) als weiterer Teilfall in 660 |
| ebenda i) | Grenze |
| `SPEC-315` Nr. 5 e) | NP-6, NP-16 |

### Anwenderdokumentation

`docs/user/auftraege-und-warteschlangen.md`, Abschnitt „Nicht lesbare Zeile“ aus slice-836, ergänzt der Slice, der die
jeweilige Arbeit baut:

> Dasselbe gilt für Provisionierungsaufträge. Aufträge anderer Konten laufen weiter. Ein neuerer Auftrag
> desselben Kontos läuft ebenfalls; der ältere wird dabei verworfen.
>
> - **Erkennen:** `iam.work.row.unreadable` steigt fortgesetzt, bei Aufträgen anderer Fachdomänen
>   `blf.work.row.unreadable`. Die Warnung nennt `order_id` bzw. Tabelle (`table`) und Schlüssel (`record_id`).
> - **Dringender Entzug:** Trägt der nicht lesbare Auftrag selbst den Entzug, bleibt das Recht im Ziel bestehen.
>   Entziehen Sie es dort von Hand oder stellen Sie die Zeile wieder her.
> - **Befristete Zuweisung:** Ihr Ende wirkt auch dann, wenn nur die Angaben zur Herkunft beschädigt sind.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2027-01-01 freigegeben.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Erfüllt: Die Festlegung liegt gegengelesen auf `main`, und §3 trägt Zellen und Satztabelle danach.
- Erfüllt: Die Rollenneuberechnung trägt slice-507.
- Erfüllt: Das unabhängige Planreview liegt samt Nachschau vor
  ([Bericht](../../../reviews/2027-01-01-slice-838-plan-review.md)); sein letzter Satz steht in der Spezifikation.
- `wave-004-kern` liegt in `done/`.
- slice-839 liegt in `done/`: Er liefert `BGW-SC-10` und die Schnittstelle der Fixture.
- Kein anderer laufender Slice ändert eine der genannten Dateien.

**Bindung nach außen:** Die Festlegung steht in der Spezifikation, bevor
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) beginnt. Dieser Slice liegt in
`done/`, bevor slice-507, [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) und
slice-623 beginnen. Die Träger fahren NP-1 bis NP-4 gegen ihre Arbeit. Er liegt außerdem vor dem ersten Release in
`done/` ([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`).

**Rückführungen:**

- `in-progress` → `open`: Eine Zeile lässt sich nicht übergehen, ohne dass ein Entzug auf einem anderen als dem unter
  „Hingenommen“ genannten Weg verloren geht; der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine übergangene Zeile trägt selbst einen Entzug, der dann ausbleibt.
  Festgelegt: Er bleibt bis zur Heilung oder bis zum nächsten jüngeren Auftrag aus, und die Zeile ist gemeldet (NP-2). —
  **Ausgang:** bei der Closure.
- [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) baut den Worker vor diesem Slice. —
  **Ausgang:** entfallen: Die Festlegung steht vor slice-541, und slice-839 baut `BGW-SC-10` und das Signal für seine
  Arbeit selbst.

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

Die Closure-Notiz entsteht aus den Lauf- und Review-Belegen.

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
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
das Testkit `open-iam-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Einschlägig ist
`BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`. Die übrigen Einträge sichtet
der Übergang nach `next/`.

Alle berührten Sub-Areas GF.
