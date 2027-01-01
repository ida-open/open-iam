# Slice slice-541: Provisionierung als optionale BLF-Bibliothek herauslösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a) bis k) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d), k),
[LH-QA-01](../../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-16](../../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md);
allein die Angaben im Signaturstand: [ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md),
[ADR-0187](../../adr/0187-werte-eines-auftrags-je-versuch.md),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md),
[ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md),
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md),
[ADR-0194](../../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md),
[ADR-0195](../../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
[ADR-0197](../../adr/0197-abwesenheit-einer-ressource-bestaetigen.md) und
[ADR-0198](../../adr/0198-zielbindung-ohne-ressourcenklassen.md),
[ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md),
[ADR-0201](../../adr/0201-warten-auf-ein-belegtes-ziel.md),
[ADR-0200](../../adr/0200-uebernahme-beendet-die-loeschfreigabe.md) und
[ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md),
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md),
[ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) ·
für Typen und Pflichtangabe [ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md),
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (Regel zu `notApplicable`) ·
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Form und Ablage) ·
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md) (Form und Übergang)

**Berührte Spec-Stellen:** `SPEC-674` bis `SPEC-679`, darin `SPEC-675` Nr. 1, `SPEC-681`, `SPEC-682` (darin
`PRV-CT-225`, Form, Zusammenführung, Leeren und Ablage, `PRV-CT-227`, Deskriptor, und `PRV-CT-229` (1), (2), (4) und
(8), nicht lesbarer Auftrag) · `SPEC-119` Nr. 3 · `SPEC-013`, `SPEC-164`, `SPEC-210` (Lease) · `SPEC-279` Nr. 2 b) ·
`SPEC-428` Nr. 1 und Nr. 3 e) · `SPEC-446` Nr. 7 d) · `SPEC-486` · `SPEC-531` Nr. 4 (`BGW-SC-10`) · `SPEC-1016` ·
`SPEC-532` · `ARC-005`, `ARC-043`, `ARC-222`, `ARC-223`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Eine Kotlin/JVM-Anwendung ohne IAM-Abhängigkeit bindet die Provisionierung als optionale BLF-Bibliothek ein,
definiert eigene Ressourcentypen, Sollzustände und Zieloperationen, und die Bibliothek führt ihre Aufträge aus,
verifiziert sie durch Lesen und stellt Unklares in Quarantäne.

**Schnitt:** Der bisherige Slice hat achtunddreißig Teile, dieser ist der erste. Reihenfolge und Lieferwert der
übrigen stehen in [Welle 016](../wave-016-fachdomaenenunabhaengiges-blf.md) §5. Berührt ein Fall zwei Teile, trägt ihn
der spätere. Der Vertrag von `blf-provisioning-api` ist mit dem letzten Teil vollständig; davor gibt es kein Release.

**Vorläufer:** [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) legt
`blf-provisioning-api`
mit `TargetConnector` und den Typen an, die ein Connector liest oder nennt, und baut den Connector-Vertrag mit dem
Fake-Connector. Dieser Slice ergänzt das Port-Modul um die Driving Ports und die Ports der Fachdomäne und baut
`blf-provisioning`.

**Zwei Umsetzungen im Übergang:** Bis [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
führt `open-iam-provisioning` seine Aufträge mit der heutigen Zustandsmaschine aus. Beide verwalten nie dasselbe Ziel:
Keine Komposition mit `iam` bindet die Bibliothek ein (G-4), und ohne Quelle für Zugangsdaten schreibt die Bibliothek
nirgends (G-1). Die Prüfung auf Überschneidung genügt dafür nicht, weil die Bindungen von `iam` bis zum Umzug nicht in
`blf_prov_binding` stehen.

**Herkunft:** angenommener Antrag
[CR — Fachdomänenunabhängige Provisionierung](../../cr/CR-fachdomaenenunabhaengige-provisionierung.md). Bestand: Die
Zustandsmaschine liegt in `open-iam-provisioning` (`ProvisioningOrder.kt`, `OrderProcessor.kt`), ihr Port in
`open-iam-api` (`ProvisioningOrders.kt`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `TargetConnector`, seine Typen und die Fälle `PTC-CT-01` (ohne den Teil von slice-678), `PTC-CT-02`, `PTC-CT-04` bis
  `PTC-CT-07`, `PTC-CT-12`, `PTC-CT-19`, `PTC-CT-22` und `PTC-CT-38` am Fake-Connector —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) davor.
- Situationsklassifikation, Vollständigkeitsbeleg, letzter Bedarf und Erstübernahme —
  [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md).
- Schutzmaßnahme, Erweiterungssperre und Bedarf mit `DISABLED` (`PRV-CT-19`, `PRV-CT-155`, `PRV-CT-156`) —
  [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md).
- Restore-Sperre, `RestoreHold`, gemischter Auftrag und jede Fortsetzung nach unbekanntem Ausgang —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md).
- Nicht lesbarer Auftrag in `HELD` oder mit offenem Aufruf (`PRV-CT-229` (4) Teilfall, (5)) — slice-674; Löschen und
  Leeren ((7), (9)) — slice-666; Übernahme (3) — slice-695; Stilllegen (14) — slice-697.
- Folge, Zähler, Grund und Wartezeit je Ergebnis eines Zielaufrufs, Nachweis je Feld (`PRV-CT-144`, `PRV-CT-145`,
  `PRV-CT-157`, `PTC-CT-17`, `PTC-CT-18`, `PTC-CT-01` je Feld ohne E-6 und E-7) —
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md).
- Zeitgrenze am Connector (`PTC-CT-28`), Prüfung der Zeitgrenzen beim Start (`PRV-CT-204`) und zu kurzer Rest der
  Lease (ZL-5, ZL-7) — [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md); Frist nach der Übernahme eines
  hängenden Aufrufs (ZL-4) — slice-674. Ende einer Sperre am Ziel (SP-1 bis SP-9) — slice-741. Offener Aufruf ohne Lease
  (OA-1 bis OA-10) — slice-734. Meldung einer verlorenen Lease (ZL-9, ZL-10, ZL-12) — slice-716. Hier entstehen das
  Verlängern der Lease, die Kennung der Instanz in `leaseOwner` (ZL-11) und die Zeitgrenzen je Ziel in der Session
  (ZG-10).
- Bestandslauf, `DriftHandler` und Rückführung — [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md).
  Bis dahin steht eine Abweichung im Audit, und nichts wird zurückgeführt.
- Aus `PRV-CT-209`: ungeklärter Aufruf eines überholten Auftrags —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md); kein Aufgeben durch `RESUME` —
  [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md); `FIELD_NOT_MANAGED` —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Nicht deklarierter Inhalt: Hier entstehen allein die Typen. Vorlage —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md); Nachweis am Connector (`PTC-CT-31`) —
  [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md); Lesesicht —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- Wirkung der Löschfreigabe, `KEEP`, jedes Löschen im Ziel und der Löschumfang nach dem Löschen eines Quellobjekts —
  [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md). Bis dahin bleiben Bedarfe und Aufträge
  stehen.
- Aufgeben eines Entzugs durch `DISCARD` (`PRV-CT-158`) —
  [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md). Bis dahin
  bleibt jeder verworfene Entzug geschuldet.
- Nicht geführte Objekte nennen und entfernen (`PRV-CT-150` bis `PRV-CT-153`, `PTC-CT-20`) —
  [slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md).
- Überschneidung mit einer Bindung eines anderen Mandanten und `TenantErasureParticipant` —
  [slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md). Hier vergleicht die Freigabe die
  Bindungen desselben Mandanten, auch die anderer Fachdomänen.
- Teile des Umfangs, neue Fassung einer geltenden Bindung, Prüfwert der Konfiguration, offene Klassen (`PRV-CT-105` bis
  `PRV-CT-109`, `PRV-CT-111`, `PRV-CT-141`, `PTC-CT-16`) —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Ablauf eines Versuchs mit `AttemptValues` (`PRV-CT-142`, `PRV-CT-143`) —
  [slice-669](slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md).
- Umzug von `iam`, Migration der API, Entfernen der heutigen Zustandsmaschine und der Teil jedes Falls für `iam` —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Leseoperationen des `DomainProvisioningPort`, `bindingFindings` im Bericht und Start bei fehlendem Connector —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- Zuordnung der Zugangsdaten außer `iam` — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md).
- Öffnendes Entfernen und Zurückhalten je Bindung —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md). Bis dahin gilt jedes
  Entfernen als einschränkend; G-1, danach G-5 hält fest, dass das keinen Zugang öffnet.
- Ablösung und Stilllegung, auch die Teilfälle aus `PRV-CT-115` und `PRV-CT-117` —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Stilllegung mit Rest und belegter Bereich danach (`PRV-CT-202`, `PRV-CT-203`) —
  [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) und
  [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md).
- Arbeitsbereich für eigene Datensätze — [slice-661](slice-661-eigene-datensaetze-externer-module.md) davor; hier liegt
  der gemeinsame Commit mit Bedarf und Auftrag (`PRV-CT-103`).
- `PTC-CT-23`, `PTC-CT-24` und der Vergleich der stabilen Kennung —
  [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md).
- `releaseOwnership` (`PRV-CT-164` bis `PRV-CT-166`) —
  [slice-682](slice-682-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md).
- Anfangsgeheimnis (`PRV-CT-160`, `PTC-CT-21`) — [slice-683](slice-683-anfangsgeheimnis-bei-der-anlage.md).
- Wirkung von `unprovenOperations` (`PRV-CT-167`) —
  [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md).
- Fehlen nach einer anderen Version des Connectors (`PRV-CT-168`, `PRV-CT-169`) —
  [slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md).
- `confirmAbsence` (`PRV-CT-171` bis `PRV-CT-173`) — [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md).
- Bindung ohne Klassen (`PRV-CT-180`) — [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).
- Warten auf ein belegtes Ziel (`PRV-CT-200`, `PRV-CT-201`, `PTC-CT-27`) —
  [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md).
- Wirkung von `ConnectorAdmission` und `DeferredConnector` (`PRV-CT-181` bis `PRV-CT-183`), beigelegte Beschreibung aus
  `PTC-CT-06` — [slice-689](slice-689-zulassung-eines-connectors-durch-die-fachdomaene.md) und
  [slice-690](slice-690-ausfall-der-quelle-fuer-zulassungen.md).
- Ende der Löschfreigabe mit einer Übernahme (`PRV-CT-174`, `PRV-CT-175`) —
  [slice-691](slice-691-uebernahme-beendet-die-loeschfreigabe.md).
- Aufträge und Ende einer Übernahme (`PRV-CT-177`, `PRV-CT-178`) —
  [slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md).
- `expectedIdentity`, `identityFinding`, `confirmRemoval` und die Wirkung von `confirmedState` (`PRV-CT-190` bis
  `PRV-CT-194`, `PTC-CT-26`) — [slice-692](slice-692-verlorene-kennung-anzeigen.md) und
  [slice-693](slice-693-entzug-bei-verlorener-kennung-bestaetigen.md).
- Vergleich von Personen statt Principals (`PRV-CT-176`) —
  [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md).
- Neue Connectoren — [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis
  [slice-505](slice-505-active-directory-connector-als-provisionierungsziel-bauen.md) und die übrigen Connector-Slices.
- Fachliche Ableitung des Sollzustands einer Fachdomäne — Sache der Anwendung. Veröffentlichung — `wave-008-release`.

## 2. Definition of Done

### Liefer-Punkte

- [ ] **Bibliothek:** Modul `blf-provisioning` und die Verträge der Fachdomäne in `blf-provisioning-api`, beide ohne
      IAM-Typen, mit Bindung, Bedarf und Sollzustand, Auftrag, Schleife, Verifikation, Quarantäne, Stand je Inhalt und
      gemeinsamem Commit; belegt mit einer Beispiel-Fachdomäne ohne IAM-Abhängigkeit durch die Zellen in §3.
- [ ] **Port-Modul und Schreibgrenze:** Die Ergänzung des Signaturstands, die Architekturregeln für
      `blf-provisioning`, G-1 bis G-4 und die Übergangsfälle sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt Einbindung, Grundablauf, die Grenzen aus §1 und dass `RESUME`
      einen überholten Auftrag beendet. Die Regeln der Connector-Dokumentation zu leeren Feldern, eigenen Grenzen und
      `notApplicable` liefert slice-824 (D-1 bis D-3).

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Spec-Review der Festlegungen nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) liegt vor dem
      ersten Code-Commit vor; ein Review einer übernommenen ADR zählt für deren Stellen.
- [ ] Bestand: Die Vertrags-, Integrations- und E2E-Fälle von `iam` laufen unverändert.
- [ ] Der Slice ändert Start und Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Die Bauform folgt der tatsächlichen Modulstruktur nach `SPEC-674`; ändert sie sich, zieht derselbe Commit die Tabelle
nach.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/` | update | Die Verträge und Datentypen nach „Erster Signaturstand“, die slice-824 nicht anlegt: Driving Ports, Ports der Fachdomäne, `ConnectorBinding` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | Die Codes der Bibliothek aus `SPEC-681`, die slice-824 nicht anlegt, darunter `PROVISIONING_CONFLICT`, `OPERATION_NOT_RELEASED`, `BINDING_NOT_ACTIVE` und `SCOPE_VIOLATION` |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Auftrag, Lease und ihr Verlängern, Prüfungen je Schreibaufruf, Vorab-Abgleich, Verifikation, Quarantäne |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Erfassung, Zusammenführung, Stand je Inhalt |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ResourceOwnership.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Stabile Kennung und lokaler Beleg der eigenen Anlage |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/adapter/driving/DomainProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Schleife über `BackgroundWorkPort` (`SPEC-279` Nr. 2 b), `SPEC-674` Nr. 2) |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | neu | Bindung, Bedarf, Ressource, Auftrag mit der Spalte zu `adoption`, Sperren |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Work.kt` | update | Arbeit `DOMAIN_PROVISIONING_ORDER` (`SPEC-486`) |
| `blf/ports/blf-api/`, `blf/core/blf-engine/` | update | `InitializationParticipant.checkBindings` mit `BindingFinding`, darin `overlaps` mit `BindingKey`, und ihr Aufruf (`SPEC-428` Nr. 1 und Nr. 3 e)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `PRV-CT-01`, `PRV-CT-02` (Anlage), `PRV-CT-03`, `PRV-CT-05`, `PRV-CT-11` bis `PRV-CT-14`, `PRV-CT-16`, `PRV-CT-18`, `PRV-CT-20` bis `PRV-CT-24`, `PRV-CT-26`, `PRV-CT-28` bis `PRV-CT-31`, `PRV-CT-33`, `PRV-CT-34`, `PRV-CT-37` bis `PRV-CT-39`, `PRV-CT-98` bis `PRV-CT-100`, `PRV-CT-103`, `PRV-CT-114`, `PRV-CT-141`, `PRV-CT-209`, `PRV-CT-211` (Pflichtangabe), `PRV-CT-229` (1), (2), (4) und (8), je mit den Teilfällen der Zellen unten; `PRV-CT-20` ohne die Teile über Mandanten (slice-667) und gegen ein Ziel von `iam` (slice-660, U-7), `PRV-CT-34` ohne die Trennung nach Teilen und `PRV-CT-37` ohne die Konfiguration (slice-663); dazu die Übergangsfälle; der Nachweis für `CREATE` als Zusatz nach `SPEC-678` Nr. 1 |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningDomainFixture.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Beispiel-Fachdomäne mit `OrderStore`, `ReleaseCheck` und `ProvisioningAuthority`, mit gestellter nicht lesbarer Zeile (NP-1 bis NP-8) |
| Connector-Vertrag und Fake-Connector aus slice-824 | update | nur wenn die Bibliothek eine Ausprägung des Fake-Connectors braucht, die dort fehlt; die Fälle bleiben |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` und sein Lauf gegen `blf-provisioning` | update | `BGW-SC` für `DOMAIN_PROVISIONING_ORDER` (`SPEC-486` Nr. 4) |
| `tools/repo/ports/signaturstand.txt` | update | Textstand mit den ergänzten Verträgen; Modulliste und Selbstprobe führt slice-824 (`SPEC-532`) |
| `settings.gradle.kts`, `.a-check.yml`, `tools/repo/architecture/beispiele/`, `harness/sensors/architecture-check.md` | update | Modul `blf-provisioning` mit seiner Hälfte von `ARCH-NEG-38`; die vier weiteren Port-Namen und das Beispiel mit allen fünf (`HEX-05`, `ARCH-NEG-17`); das Port-Modul selbst kennt die Konfiguration seit slice-824; `adapter.driving` von `blf-provisioning` als Zone mit Verbotsliste (`ARCH-NEG-23`); `RestrictionLogArchive`, `StandCauseStore` und `DerivationStore` in allen Verbotslisten; Beispiele nach `SPEC-082` |
| `harness/README.md` §Sensors | update | Neue Fälle in `make contract-test` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/README.md` | neu / update | dritter Liefer-Punkt, Ablage nach [MR-002](../../../../harness/conventions/MR-002-dokumentation-nach-zielgruppe.md) |
| `docs/developer/auftraege-und-warteschlangen.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Arbeit der Bibliothek, wartender Auftrag bei gesperrter Bindung, Bindung der Schleife |
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Erster Signaturstand:** Er entsteht in zwei Schritten: Was ein Connector liest oder nennt, legt slice-824 an (Liste
dort in §3), alles Übrige dieser Slice. Zusammen legen sie jede Angabe an, die ein Connector liest oder nennt, und
jeden Typ, den ein späterer Teil nur noch auswertet, darunter `ConnectorDescriptor` mit `partsGuarded`,
`TargetBinding` mit Umfang aus Teilen, `configurationDigest` und `unguardedClasses`, `releaseRemoval` mit
`RemovalRelease`, `adopt`, `RestoreHold` mit `HoldState` und `HoldSplit`, `RestrictionLedger`,
`ProvisioningRestorePort`, `AttemptValues` mit `RestrictingValues` und `CompleteValues`, `readRetries`, `reasonCode`,
`outcomeUnknown` und `visibleUntil` am Auftrag, `apply` mit `WriteGuard`, die Ergebnisse `STOPPED` und
`ALREADY_PRESENT`, `reasonCode` und `retryAfter` an den Fehlerergebnissen, `reasonCodes` und `fields` im Deskriptor,
`DesiredState` mit `DISABLED`, `absentEntries` und `absentMembers`, `active` und `ownershipMarker`, je in
`ReadResult.FOUND` und `InventoryItem`, `initialSecret` und `identityField` in `ConnectorClass`,
`initialSecretClasses` in `TargetBinding`, `targetIdentity` in `WriteOperation` und an `adopt`, `releaseOwnership` mit
`OWNERSHIP_RELEASE`, `unprovenOperations` mit `ClassOperations` und leerbare `connectorId` und `connectorVersion` in
`TargetBinding`, `confirmAbsence` mit `ABSENCE_CONFIRM`, `reasonCode` und `retryAfter` an `STOPPED`, `adoption`,
`waitingSince` und `lockId` am Auftrag, `ConnectorAdmission` mit `AdmissionRequest`, `Admission` und
`AdmissionBinding`, `DeferredConnector`, `confirmedState` in `WriteOperation` mit `ConfirmedState` und `ContentState`,
`ConnectorBinding` mit `timeouts` und `bindingTimeouts`, `ConnectorTimeouts`, `BindingTimeouts` und
`TargetSession.timeouts`, `fullyManaged` in der Ressourcenklasse, `undeclared` in `ReadResult.FOUND` und
`InventoryItem` mit `UndeclaredContent`, `persistence` mit `Persistence` an `FOUND`, `ABSENT` und `InventoryItem`,
`fields` in `ConnectorClass` als Liste aus `ConnectorField` mit `whenEmpty`, `membersWhenEmpty` und `EmptyMeaning`.
Dazu kommt der Driving Port `ProvisioningOrderDecisionPort` mit `RESUME` und `DISCARD`, umgesetzt in
`blf-provisioning`; `ProvisioningOrderPort` von `iam` bleibt daneben bestehen. `OrderStore` trägt
`changeUnreadable` mit `UnreadableChange`; `claim`, `byResource` und `held` liefern `StoredOrder`.
Eine Angabe, die angenommen und nicht beachtet würde, ist abgewiesen; je Angabe steht unten ein Übergangsfall.
`adoption` schreibt allein die Bibliothek: Hier ist es an jedem Auftrag falsch, wahr wird es mit slice-695. Bis dahin
vergleicht die Fachdomäne bei `create` jeden Auftrag einer übernommenen Ressource mit der Freigabe. Vor slice-658
schließt kein Slice, der einen Connector unmittelbar gegen `TargetConnector` baut. Was ein solcher Slice in seine DoD
übernimmt, steht in der [Roadmap](../in-progress/roadmap.md#nächste-wellen).

**Nicht im ersten Signaturstand:** TLS je Ziel, also `trustAnchors` und `bindingTransport` an `ConnectorBinding` und
`TargetSession.transport`. [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) ist entschieden; die
Felder kommen mit [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md). Ebenso fehlt SSH:
`TargetSession.ssh`, `BindingTransport.ssh` und `ssh` in `TargetSession.endpoints` kommen nach
[ADR-0217](../../adr/0217-ssh-zu-zielsystemen.md) mit
[slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md). Auch `BindingView.peerTrust` fehlt:
`PeerTrust` mit `tls` kommt mit slice-720, `ssh` mit slice-725. Die Operation `peerSecurity` mit `PeerSecurity` kommt
nach [ADR-0222](../../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) mit
[slice-729](slice-729-absicherung-einer-eigenen-lesung-der-fachdomaene.md). Alle drei liegen vor slice-687 und damit
vor dem ersten veröffentlichten Signaturstand von `blf-provisioning-api`; danach wäre jede dieser Angaben eine
Änderung des Vertrags.

Was ein späterer Teil ergänzt:

| Slice | Ergänzt | Warum nicht hier |
|---|---|---|
| slice-671 | `DomainInventoryPort`, `InventoryRun`, `DriftHandler`, `Drift` mit seinen Teilen und `undeclaredContent`, `DriftDecision`, Arbeit `DOMAIN_INVENTORY_RUN` in `blf-api` | Kein Connector setzt sie um; hier hätten sie keine Aufrufstelle |
| slice-677 | `DomainInventoryPort.findings`, `InventoryFindings`, `FindingsState`, `InventoryFinding`, `FindingOwnership` | Wie bei slice-671: kein Connector setzt sie um |
| slice-681, slice-673, slice-675, slice-674, slice-678, slice-733, slice-741, slice-734, slice-716, slice-666, slice-676, slice-682, slice-691, slice-695, slice-663, slice-683, slice-684, slice-685, slice-688, slice-721, slice-778, slice-669, slice-802, slice-689, slice-690, slice-694, slice-698, slice-687 | nichts | Sie bauen die Wirkung der Typen von hier |
| slice-667 | `TenantErasureParticipant` in `blf-api`, nichts in `blf-provisioning-api` | Die erste Umsetzung entsteht dort; hier hätte der Vertrag weder Umsetzung noch Fall |
| slice-660 | `TargetBindingParticipant` in `blf-api`, `RETIRED` | Beides dient allein der Übergabe von `iam`; in den Übergang nach `RETIRED` führt hier kein Weg |
| slice-656 | Leseoperationen des Driving Ports, `BindingView`, `ResourceView` mit `identityChanged`, `previousFoundElsewhere` und `undeclaredContent`, `OrderSummary` | Eigene Operationen, die kein Connector umsetzt; ohne Lesesicht wären sie ein Vertrag ohne Fall |
| slice-810 | `createdAt`, `firstTargetCallAt`, `closedAt`, `targetTime` und `timesComplete` an `ProvisioningOrder` und `OrderSummary`; `DomainProvisioningPort.orders`, `OrderStore.history` | Kein Connector setzt sie um; ohne die Lesesicht aus slice-656 zeigte sie niemand |
| slice-657 | `TargetSession.endpoints`, `BindingView.accessId` | Die Gegenstellen kommen aus der Zuordnung des Betreibers (`SPEC-357`), die dort entsteht; bis dahin läuft allein der Fake-Connector mit einer Quelle im Test |
| slice-720 | `ConnectorBinding.trustAnchors`, `ConnectorBinding.bindingTransport`, `BindingTransport`, `TargetSession.transport`, `BindingView.peerTrust` mit `PeerTrust.tls` | `BindingView` entsteht in slice-656. Der Typ der Einstellung kommt mit slice-717 aus `blf-api`. Bis slice-720 läuft allein der Fake-Connector, und eine Angabe, die niemand beachtet, wäre hier ein Übergangsfall. Slice-720 liegt vor slice-658, also vor dem ersten Connector, der unmittelbar gegen `TargetConnector` gebaut wird |
| slice-725 | `TargetSession.ssh`, `BindingTransport.ssh`, `ssh` in `TargetSession.endpoints`, `PeerTrust.ssh`; dazu `createSsh` und seine Typen in `blf-api` mit slice-724 | Wie bei slice-720: Schlüssel eines Geräts stehen in der Zuordnung aus slice-657, und vorher gibt es niemanden, der sie prüft. Slice-725 liegt vor slice-658 |
| slice-729 | `DomainProvisioningPort.peerSecurity`, `PeerSecurity` | Kein Connector setzt sie um; das Ergebnis besteht aus den Einstellungen, die erst mit slice-720 und slice-725 entstehen |
| slice-686 | `ResourceView.absenceUnconfirmed`, `ResourceView.absenceStatedBy` | `ResourceView` entsteht in slice-656; vorher gibt es keinen Zweifel, den die Felder zeigen |
| slice-692 | `expectedIdentity`, `IDENTITY_DISCLOSE`, `ResourceView.identityUnproven` | Eigene Operation, die kein Connector umsetzt; `ResourceView` entsteht in slice-656 |
| slice-693 | `identityFinding`, `confirmRemoval`, `IdentityFinding`, `REMOVAL_CONFIRM` | Wie bei slice-692; `confirmRemoval` liefert `OrderSummary` aus slice-656. `confirmedState` liest der Connector und steht deshalb hier |
| slice-658 | Angaben zur Wirkung des Entfernens (alle drei ohne Voreinstellung, [ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md)), `confirmationMaxAge`, `holdExtensions` und Verwandtes, `InitializationHoldCheck` | Eine Angabe wie `absenceGrants`, die niemand auswertet, stufte ein öffnendes Löschen als Entzug ein; sie abzuweisen verlangte je Angabe einen Übergangsfall |
| slice-801 | `ModuleWorkspace.restrictions`, `DomainRestrictions`, `RestrictionInput` in `blf-api`, nichts in `blf-provisioning-api` | Der Zugang braucht den Port der Ablage aus slice-800 und das Zurückhalten aus slice-658 |
| slice-803 | `InitializationParticipant.domainId` in `blf-api`, nichts in `blf-provisioning-api` | Die Prüfung je Fachdomäne umfasst auch `ConnectorAdmission` aus slice-689 |
| slice-659 | `replaces`, `BindingSuccession`, `retireBinding` | Eigene Operationen, deren Ablehnung kein Verhalten belegt |
| slice-697 | `bindingRemainder`, `abandonBinding`, `BindingRemainder`, `BINDING_ABANDON`; `connectorReason` am Audit-Block in `blf-api` | Wie bei slice-659; kein Connector setzt sie um |

Eine angenommene Entscheidung, die einen Typ dieses Stands ändert, steht vor dem Start in dieser Liste (§4).

**Zellen, die slice-824 liefert:** E-6, E-7 und E-8, der Anteil von G-2 und G-4 zu `blf-provisioning-api`, „Nur das
genannte Mitglied“, „Anlage neben einem Vorhandenen“ und die Zeile zu `PTC-CT-06` und `PTC-CT-07`. Sie stehen unten
weiter mit ihrem Wortlaut; hier laufen sie als Bestand mit.

**Träger:** B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, V eine
Prüfung am Quelltext oder Build. Fälle binden Quelle und Schleife allein im Test. Eine Fallkennung ohne eigene Zelle
gilt mit ihrem Wortlaut in `SPEC-682`; vor dem Start erhält sie nach §2 ihre Zelle.

**Anlage nur mit Nachweis:** Schon hier sendet die Bibliothek `CREATE` allein, wenn die Umsetzung `PTC-CT-22` für die
Klasse bestanden hat. Es gibt keinen Stand, in dem eine Anlage ohne diesen Nachweis läuft. Den zweiten Nachweis für
`CREATE` (`PTC-CT-24`) und den für jede andere Operation (`PTC-CT-23`) verlangt slice-681, der unmittelbar folgt; bis
dahin läuft allein der Fake-Connector im Test (G-1 bis G-4).

**Übergänge:** Bis slice-675 ist jede Schutzmaßnahme und jeder Bedarf mit `DISABLED` abgewiesen. Bis slice-673 gilt eine
Änderung am Inhalt eines geführten Bedarfs als belegt, ein ganz entfallener Bedarf löst keine Entfernung aus. Bis
slice-674 endet ein Auftrag nach unbekanntem Ausgang in `QUARANTINED`, und die Schreibsperre bleibt. Bis
slice-678 fragt der Connector schon vor jedem schreibenden Zielaufruf; ein Ergebnis, dessen Folge erst dort gebaut wird,
endet in `QUARANTINED`. Bis slice-666 ändert das Löschen eines Quellobjekts
nichts, und bis slice-676 bleibt ein verworfener Entzug geschuldet. Wo ein Übergangsfall von der Spezifikation
abweicht, ist das zulässig, weil G-1 bis G-4 jedes Zielsystem ausschließen. Den genannten Slice nennt je Zeile die
Zelle; er ersetzt den Fall.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Klassifikation bis slice-673 | B, Übergangsfall ohne Kennung | Je eigener Lauf: (1) Ein Bedarf entfällt ganz: Sein Inhalt bleibt im Ziel, kein Auftrag entfernt ihn, der Befund ist gemeldet, und noch nicht Gesendetes davon wird nicht gesendet. (2) `adopt`: `OPERATION_NOT_RELEASED`, auditiert, nichts gespeichert. (3) Der Vorab-Abgleich zeigt weder das eigene Objekt noch belegte Abwesenheit: `QUARANTINED` ohne Schreibaufruf | (1) Entfernung gesendet; Meldung fehlt. (2) angenommen. (3) Nicht lesbar gilt als abwesend: `CREATE` |
| Kennzeichen am Auftrag bis slice-695 | B, Übergangsfall ohne Kennung | Jeder gespeicherte und jeder an `OrderStore.create` übergebene Auftrag trägt `adoption` falsch. In slice-695 ersetzt EA-37 den Fall für Aufträge einer Übernahme | Spalte fehlt oder ist leer; `adoption` ist wahr |
| Stabile Kennung bis slice-681 | B, Übergangsfall ohne Kennung | Klasse mit `identityField`, Umsetzung mit `PTC-CT-22` und ohne `PTC-CT-23` und `PTC-CT-24`: Anlage und Änderung laufen, `targetIdentity` ist in jeder `WriteOperation` leer | `CREATE` läuft auch ohne `PTC-CT-22`; eine nicht verglichene Kennung steht in `targetIdentity` |
| Beleg aufgeben bis slice-682 | B, Übergangsfall ohne Kennung | `releaseOwnership` mit und ohne `OWNERSHIP_RELEASE`: ohne Berechtigung `ACCESS_DENIED`, sonst `OPERATION_NOT_RELEASED`, je auditiert; Beleg und Aufträge unverändert | Aufruf angenommen; Audit-Ereignis fehlt |
| Anfangsgeheimnis bis slice-683 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Vorlage mit einer Klasse, deren Umsetzung `initialSecret` angibt; Vorlage, in der der Aufrufer `initialSecretClasses` füllt: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert. Bei jeder anderen Bindung ist die Liste leer | Klasse angenommen: `CREATE` erzeugt einen Wert, den die Freigabe nicht nannte; Liste des Aufrufers übernommen |
| Nicht nachgewiesene Operationen bis slice-684 | B, Übergangsfall ohne Kennung | Umsetzung ohne Nachweis für `CREATE`, der Aufrufer füllt `unprovenOperations`: Die gespeicherte Liste ist leer, die Freigabe gelingt, `CREATE` endet ohne Aufruf `QUARANTINED`. Kommt der Nachweis hinzu, läuft es nach `RESUME` ohne neue Freigabe | Angabe des Aufrufers übernommen; `CREATE` ohne Nachweis gesendet |
| Versionswechsel bis slice-685 | B, Übergangsfall ohne Kennung | Nach der Freigabe einer anderen Version zeigt diese das eigene Objekt nicht: Ein offener Entzug ist ohne Aufruf `VERIFIED` | Der Entzug bleibt offen, oder ein Aufruf wird gesendet |
| Abwesenheit bestätigen bis slice-686 | B, Übergangsfall ohne Kennung | `confirmAbsence` ohne `ABSENCE_CONFIRM`: `ACCESS_DENIED`; mit ihr `OPERATION_NOT_RELEASED`, je auditiert; Ressource und Aufträge unverändert | Aufruf angenommen; Audit-Ereignis fehlt |
| Bindung ohne Klassen bis slice-687 | B, Übergangsfall ohne Kennung | Vorlage mit leeren `classes` und `scope.classes`: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert; jede gespeicherte Bindung trägt `connectorId` und `connectorVersion` | Vorlage angenommen; Bindung ohne Umsetzung wird `ACTIVE` |
| Zulassung bis slice-689 | B, Übergangsfall ohne Kennung | Je eigener Lauf: (1) Initialisierung mit einer `AdmissionBinding`; (2) mit einem `DeferredConnector` ohne sie: Sie scheitert mit `PORT_NOT_CONFIGURED` und `ConnectorAdmission`, kein `create`, kein Auftrag läuft. In slice-689 ersetzt ZU-1 den Lauf (1), ZU-21 übernimmt (2) unverändert. Sonst ist `lockId` an jedem Auftrag und Audit-Ereignis leer | Umsetzung angenommen und nie gefragt: Ein gesperrter Connector läuft; `DeferredConnector` angenommen und sofort erzeugt |
| Bestätigter Stand bis slice-693 | B, Übergangsfall ohne Kennung | `confirmedState` ist in jeder `WriteOperation` leer | Eine Operation trägt einen Stand, den niemand bestätigt hat |
| Personenvergleich bis slice-694 | B, Übergangsfall ohne Kennung | Identitätsverwaltung eingebunden, zwei Principals derselben Identität: Freigabe durch den vorlegenden `FOUR_EYES_VIOLATION`, durch den anderen gelingt sie | Freigabe durch den vorlegenden Principal gelingt |
| Aktivsein bis slice-673 | B, Übergangsfall ohne Kennung | Je eigener Lauf liefert `read` `active` falsch und kein `active`: weder `ENABLE` noch `DISABLE` gesendet, der Auftrag wird am übrigen Inhalt verifiziert | `ENABLE` gesendet; der Auftrag wartet auf `active` |
| Schutzmaßnahme und Deaktivieren bis slice-675 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Bedarf mit `protective = true`, Bedarf mit `DISABLED`, `absentEntries` bzw. `absentMembers` nicht leer: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert | je Angabe: angenommen und nicht beachtet |
| Unbekannter Ausgang bis slice-674 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Antwort `UNKNOWN`; Worker endet nach dem Senden ohne Ergebnis, danach Ablauf der Lease: Der Auftrag endet `QUARANTINED`, die Schreibsperre bleibt nach vorgestellter Uhr, Neustart und `decide`, und kein Auftrag der Ressource schreibt, auch kein Entzug | Aufruf wiederholt; Sperre endet mit der Quarantäne oder durch `decide`; gesendeter Aufruf ohne Ergebnis gilt als nicht gesendet |
| Ausgang eines Zielaufrufs bis slice-678 | B, Übergangsfall ohne Kennung | Je eigener Lauf: (1) `ALREADY_PRESENT`; `STOPPED` ohne `STOP`, auch mit Grund und Wartezeit; Ausnahme aus `apply`; Ergebnis mit `reasonCode` oder `retryAfter`; jedes Ergebnis ohne `PROCEED` außer `STOPPED` nach `STOP`: `QUARANTINED`, nie `VERIFIED`; der Grund steht weder am Auftrag noch im Audit. Nach einer Ausnahme mit `PROCEED` bleibt außerdem die Schreibsperre wie nach `UNKNOWN`. (2) Deskriptor mit `reasonCodes` oder `readAfterWrite = BOUNDED`: `CONNECTOR_CONFIGURATION_INVALID` beim Start. (3) Vorlage mit einem Feld, das `fields` nicht nennt: Freigabe `CAPABILITY_MISSING` | (1) `ALREADY_PRESENT` gilt als Erfolg; Grund gespeichert; Ausnahme nach `PROCEED` lässt die Ressource ohne Schreibsperre. (2) angenommen und nicht beachtet. (3) freigegeben |
| Rest der Lease und Startprüfung bis slice-716 | B, Übergangsfall ohne Kennung | `apply` liest 270 s: Die Bibliothek prüft den Rest nicht, `PROCEED` verlängert, der Aufruf wird gesendet und 60 s zurückgehalten; Worker 2 erhält den Auftrag währenddessen nicht. Eine `ConnectorBinding`, deren Summe gleich der Lease ist, startet. In slice-716 ersetzen ZL-5 und ZG-7 den Fall | `PROCEED` verlängert nicht: Worker 2 übernimmt nach 300 s |
| Restore bis slice-674 | B, Übergangsfall ohne Kennung | Je eigener Lauf: gebundene Umsetzung von `RestoreHold`, von `RestrictionLedger`, Initialisierung mit `RestoreNotice`: Sie scheitert mit `PORT_NOT_CONFIGURED`, kein Auftrag läuft. `ProvisioningRestorePort.release`: `OPERATION_NOT_RELEASED`, auditiert | je Lauf: angenommen; erweiternder Auftrag läuft nach dem Restore |
| Umfang und Konfiguration bis slice-663 | B, Übergangsfall ohne Kennung | Je eigener Lauf: anderer Umfang als ein Teil der Art `target`, `leftParts` nicht leer, `configurationDigest` gesetzt, Vorlage einer `ACTIVE`-Bindung: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert, eine geltende Bindung unverändert | je Angabe: angenommen |
| Werte je Versuch bis slice-669 | B, Übergangsfall ohne Kennung | Die Initialisierung mit einer gebundenen Umsetzung von `AttemptValues` scheitert mit `PORT_NOT_CONFIGURED`; kein Auftrag läuft | Umsetzung angenommen und nie gerufen |
| Löschfreigabe bis slice-666 | B, Übergangsfall ohne Kennung | Je eigener Lauf mit `RELEASE` und `KEEP`, je mit lebendem und ohne lebenden Bedarf: `OPERATION_NOT_RELEASED`, auditiert, nichts gespeichert. Der Fake-Connector zeichnet kein `DELETE` auf, auch bei freigegebener Operation | je `decision`: angenommen; `DELETE` ohne Löschfreigabe gesendet |
| Gelöschtes Quellobjekt bis slice-666 | B, Übergangsfall ohne Kennung | Das Quellobjekt eines Bedarfs wird gelöscht: Bedarf, Aufträge und Zielinhalt bleiben, der Fake-Connector zeichnet nichts auf | Bedarf entfällt ohne Entzug |
| Verworfener Entzug bis slice-676 | B, Übergangsfall ohne Kennung | `DISCARD` eines Entzugs: kein `REMOVAL_ABANDONED`, der Inhalt bleibt zu entfernen, die nächste Sollversion entzieht ihn | Entzug gilt als erledigt |
| Nicht deklarierter Inhalt bis slice-671 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Vorlage mit einer Klasse mit `fullyManaged = true`: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert. Klasse mit `false`, der Connector meldet `PRESENT`: Der Auftrag wird `VERIFIED`, keine Abweichung im Audit. In slice-671 ersetzt V-22 den Fall | `true` angenommen und nicht beachtet; `PRESENT` hält den Auftrag an |
| Pflichtangabe `fullyManaged` | B, `PRV-CT-211`, letzter Satz | Vorlage mit einer Klasse ohne die Angabe: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert. Der Fall bleibt nach slice-671 | Fehlende Angabe gilt als `false` |
| Überschneidung über Mandanten bis slice-667 | B, Übergangsfall ohne Kennung | Eine Bindung eines anderen Mandanten ist im selben Bereich `ACTIVE`: Die Freigabe gelingt, `checkBindings` meldet keine Überschneidung und nennt die andere nicht | Befund nennt die Bindung des anderen Mandanten; Freigabe abgewiesen |
| Fehlende Umsetzung bis slice-656 | B, Übergangsfall ohne Kennung | Initialisierung mit einer `ACTIVE`-Bindung ohne Umsetzung scheitert mit `PORT_NOT_CONFIGURED`; kein Auftrag läuft | Initialisierung übergeht die fehlende Umsetzung |
| Dauerhafte Speicherung bis slice-778 | B, Übergangsfall ohne Kennung | Der Fake-Connector nennt `PERSISTED`: `VERIFIED` wie bisher. Je eigener Lauf nennt er `TRANSIENT` und `UNDETERMINED`: nicht `VERIFIED`, zählt als lesende Wiederholung. In slice-778 ersetzt DS-1 den Fall | Eine andere Angabe gilt als `VERIFIED` |

**Mehrere Einträge je Feld** (`SPEC-675` Nr. 1; [ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md)).
`fields` in Bedarf, Istzustand, Bestand und Schreibaufruf ist `Map<Text, Set<TypedValue>>`, ebenso `absentEntries`,
`sets` und `ContentState.fields`; so entsteht der Signaturstand. Die Ablage hält jeden Eintrag einzeln, in der Ordnung
nach `SPEC-675` Nr. 1. Die übrigen Teilfälle von `PRV-CT-225` tragen slice-675 (Schutzmaßnahme), slice-671
(Istzustand), slice-658 (Löschen mit `absenceGrants`, `ports` unter der Sperre) und slice-659 (Ablösung).

E-7 bis E-10 belegen, dass der Connector nennt, was leer unbeschränkt wirkt (`SPEC-678` Nr. 1 und Nr. 2;
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)). Den Abgleich mit der Bindung baut
slice-658; seine Zelle L-1 ersetzt E-10.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| E-1 Form | B, `PRV-CT-225`, Abgewiesen, ohne `absentEntries` | `SCHEMA_VALIDATION_FAILED`, nichts gespeichert | Leere Menge, zweiter Eintrag bei `EXCLUSIVE`, falscher Typ oder `UndeterminedValue` angenommen (je eine) |
| E-2 Vereinigung | B, `PRV-CT-225`, Zusammenführung | `CREATE` mit genau {a, b, c}; nach dem Entfall von d1 genau {b, c} | Wert eines Bedarfs gewinnt; b geht mit d1 verloren |
| E-3 Gleichheit | B, `PRV-CT-225`, andere Reihenfolge und `keys` | Kein Auftrag; `VERIFIED` | Vergleich nach Reihenfolge |
| E-4 Leeren | B, `PRV-CT-225`, letzter Eintrag von `sources` entfällt | `UPDATE` mit leerer Menge allein für `sources`; beide Formen des Lesens `VERIFIED` | Feld fehlt in der Operation; `ports` mitgesendet; leere Menge gilt als Abweichung |
| E-5 Ablage | B, `PRV-CT-225`, Ablage, auch an PostgreSQL | Alles unverändert nach Neustart | Gekürzt; Zahl gerundet |
| E-6 Connector | Connector-Vertrag am Fake-Connector, `PTC-CT-01`, mehrere Einträge | Wie im Fall | Ein Vorkommen bleibt; Menge über der Höchstzahl gekürzt; ausgefallene Seite ergibt kürzere Menge |
| E-7 Leer im Ziel | Connector-Vertrag am Fake-Connector, `PTC-CT-01`, leeres Feld und letztes Mitglied | `NOT_UNRESTRICTED` und das Ziel öffnet: Fall für diese Angabe nicht bestanden, der Nachweis des Lesens bleibt; `UNRESTRICTED` und `UNKNOWN` bestehen; „alle“ wird gelesen | Fake-Connector nennt `NOT_UNRESTRICTED` für ein öffnendes Feld bzw. öffnende Mitglieder; Wert für „alle“ weggelassen; „keine“ als Wert gemeldet |
| E-8 Pflichtangabe | V, Signaturstand | `whenEmpty` und `membersWhenEmpty` ohne Voreinstellung | Je Angabe: Voreinstellung ergänzt |
| E-9 Deskriptor | B, `PRV-CT-227`, „Deskriptor“ | `REMOVE_MEMBER` ohne `membersWhenEmpty` und umgekehrt: `CONNECTOR_CONFIGURATION_INVALID` | Angenommen (je eine) |
| E-10 Übergang bis slice-658 | B, Zusatz | Die Klasse kann die Wirkung des Entfernens noch nicht angeben; jedes Entfernen gilt als nicht öffnend. Nennt der Connector für ein Feld einer Klasse mit `UPDATE` oder für Mitglieder einer mit `REMOVE_MEMBER` `UNRESTRICTED` oder `UNKNOWN`: Vorlage `SCHEMA_VALIDATION_FAILED` | Vorlage angenommen; `UNKNOWN` angenommen |

**Schreibgrenze:** `blf-provisioning` baut eine `TargetSession` allein aus einer gebundenen Quelle, und das Modul
liefert keine. Die Quelle wird an genau einer Stelle je Fachdomäne gebunden; außerhalb von Tests verwendet diese Stelle
allein `open-iam-provisioning` ab slice-660, und nur für `iam`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| G-1 | B, Fall „ohne Quelle“ | Komposition ohne `iam` über die öffentlichen Einstiege mit einer Fachdomäne, deren Bindung `ACTIVE` ist und je einen fälligen Entzug und einen erweiternden Auftrag hat: kein Aufruf von `SecretProvider` oder Connector für sie, auch kein lesender, kein Auftrag `VERIFIED` | Worker ruft den Connector ohne Quelle |
| G-2 | V, `make port-signaturen-check` und `make architecture-check` | Kein Port in `blf-api` und `blf-provisioning-api` nimmt je Bindung außer `iam` Zugangsdaten entgegen; `TargetSession` baut allein `blf-provisioning`. Die Stelle zum Binden der Quelle verwendet keine Hauptquelle außerhalb von `blf-provisioning` | Port nimmt eine `SecretRef` je Bindung an; Hauptquelle eines anderen Moduls bindet eine Quelle |
| G-3 | V, `make architecture-check` | Keine Hauptquelle und keine veröffentlichte Abhängigkeit verwendet die Testquelle; `make architecture-fixtures` führt dazu ein rotes Beispiel | Komposition bindet die Testquelle |
| G-4 | V, `make architecture-check` | Weder ein Modul unter `iam/` noch die Referenzanwendung hat eine Projektkante auf `blf-provisioning` oder `blf-provisioning-api`; die Build-Form in `.a-check.yml` lässt sie dort nicht zu | Projektkante aus `open-iam-provisioning` oder der Referenzanwendung |

G-4 gilt bis slice-660; ab slice-667 lässt die Build-Form der Referenzanwendung die zwei Kanten allein für den Quellsatz
`durchstich` zu. G-1 bis G-3 gelten bis slice-657, der sie durch die Prüfung der Zuordnung ersetzt.

**Port-Modul** (`SPEC-532`, `SPEC-279`): Skript, Selbstprobe und Textstand ändern sich in dem Commit, der
`blf-provisioning-api` anlegt.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Stand mit drei Modulen | V, `SIG-01` | Der Textstand führt `blf-api`, `blf-provisioning-api` und `open-iam-api` in dieser Folge und gleicht dem Soll-Text | Modul fehlt in der Modulliste; andere Folge |
| Voreinstellung in einem Konstruktor | V, `SIG-04` | `absent: Boolean = false` statt `absent: Boolean` in `Klasse` endet mit Exit 1 | Normalisierung entfernt Voreinstellungen |
| Modul ohne Quelldatei | V, `SIG-06` | `blf-provisioning-api` ohne Hauptquelldatei endet mit Exit 2 | Leeres Modul wird übergangen |
| Port außerhalb der Port-Module | V, `HEX-05`, `ARCH-NEG-17` | Das Beispiel in `blf-provisioning` deklariert die fünf Port-Namen aus `blf-provisioning-api`; Befund ist jede der Zeilen 3 bis 7. Dieselben Ports in `blf-provisioning-api` bleiben ohne Befund | je Port-Name: fehlt im Muster; `blf-provisioning-api` fehlt in der Liste der Port-Module |
| Kanten der zwei Module | V, `ARCH-NEG-38`, `ARCH-NEG-39` | Je Modul ist ein Import aus IAM ein Befund, ebenso `blf-model` in `blf-provisioning-api`, `blf-policy` in `blf-provisioning` und `blf-provisioning-api` in `blf-engine`; die erlaubten Kanten bleiben ohne Befund | je Kante: in der Allowlist erlaubt |

**Connector-Identität und -Version**
([ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md)):

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| 675 Nr. 3 b), `PRV-CT-28` | Identität/Version gebunden, Wechselbefund mit Sperre; übrige Gründe bleiben | Abweichungsbefund fehlt oder trifft falsche Bindung |
| 677 Nr. 2 a), `PRV-CT-29` | Regulärer Worker erhält den eindeutig priorisierten Mandanten-, Bindungs- oder Versionsbefund, Versionsabbruch vor Versand ohne zusätzlichen Versuch, bei Versionssperre Quarantäne und bei allein lokal abweichendem Stand Wiederaufnahme; `BINDING_NOT_ACTIVE` nach den Zellen „Wartender Entzug“ und „Freigabe weckt“ | Maßgeblicher Befund, Meldung, Auftragszustand oder Versuchszählung ist falsch |
| 674 Nr. 3/4 c), 675 Nr. 5, `PRV-CT-30/31` | Erneute Vorlage mit gültigem Revisionsstand, Zustimmung anderer Person und unveränderten Referenzen; bei unabhängiger Überlappungs- oder manueller Sperre Behebung nachgewiesen bzw. gesondert autorisiert, andernfalls Sperrgrund, Vorlage und Revision erhalten, korrekter Befund | Falsche Revision/Person/Referenz oder falscher Befund einer unabhängig geprüften Sperre |
| 678 Nr. 1, `PRV-CT-33` | Eindeutige Zuordnung, Startfehler bei Mehrdeutigkeit oder ungültiger Beschreibung | Fehlercode oder Zuordnungsbefund fehlt |
| 675 Nr. 3 a), `PRV-CT-34` | Gemeinsame Abgrenzung und Nachweis der Koordination, auch fachdomänenübergreifend | Bereichsbefund weicht von freigegebener Zuordnung ab |
| 678 Nr. 2, `PRV-CT-37` | Ausführungsgrundlage an tatsächlich nachgewiesenen Kontext gebunden | Diagnose der Fähigkeit bzw. nachgewiesene Ergebnisform weicht ab |
| 677 Nr. 2 a), `PRV-CT-38` | Mehrteiliger regulärer Auftrag mit bestätigter erster Teilwirkung: legitime zwischenzeitliche Bindungssperre hat neue Revision; nächste reguläre Ausführungsprüfung liefert `BINDING_NOT_ACTIVE`, Audit und erhält Teilwirkung, kein weiterer Zielaufruf, kein `VERIFIED` | Revision oder zugehöriger regulärer Auftragsbefund stimmt mit dem tatsächlichen Bindungsstand nicht überein |
| 675 Nr. 5 b), 677, `PRV-CT-39` | Regulär offener Auftrag ohne unbekannten Ausgang: nach Neufreigabe derselben Bindung tatsächlicher Vorab-Abgleich der freigegebenen Umsetzung vor erstem Schreiben, aktueller Befund berücksichtigt und vollständige Verifikation | Vorab-Abgleich oder seine Reihenfolge bzw. sein berücksichtigter Befund fehlt im beobachteten regulären Ablauf |
| 678 Nr. 1/2, `PTC-CT-06/07` | Identität, Version und Nachweiszuordnung der Connector-Fälle vollständig | Versions-/Kontextangabe ist ungültig oder fehlt |

**Schleife, Reihenfolge und wartender Auftrag** (`SPEC-279` Nr. 2 b), `SPEC-428` Nr. 1, `SPEC-486`, `SPEC-674` Nr. 2,
`SPEC-675` Nr. 3 a), `SPEC-677` Nr. 1 e) und Nr. 2 a)). Der Re-Evaluierungs-Trigger von
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) zu Nr. 6 tritt ein und ist bestätigt:
[Review der Spec-Lücken](../../../reviews/2026-12-23-spec-luecken-vor-slice-541-und-660-review.md), „Worker und Anstoß“.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Schleife führt aus | B, `PRV-CT-114` | Komposition ohne IAM-Module: Allein die gebundene Schleife führt einen fälligen Auftrag zu `VERIFIED` | Schleife nicht gebunden: Auftrag bleibt `PENDING` |
| Startsignal | B, `PRV-CT-114` | Vor dem Startsignal ruft die Schleife nichts auf | Startsignal nicht beachtet: Aufruf vor `READY` |
| Zwei Instanzen | B, `PRV-CT-114` | Ein Auftrag, ein Schreibaufruf | Übernahme ohne Compare-and-Set |
| Wartender Entzug | B, `PRV-CT-29` | Gesperrte Bindung, zwei Durchgänge: `RETRYABLE`, `attempts` unverändert, nicht `QUARANTINED`, der Befund genau einmal auditiert und gemeldet. Mit Schutzmaßnahme: slice-675 | `BINDING_NOT_ACTIVE` verbraucht einen Versuch; Meldung bei jedem Durchgang |
| Freigabe weckt | B, `PRV-CT-29` | Mit der Freigabe der Bindung ist der Entzug bei unveränderter Uhr fällig und wird `VERIFIED` | Freigabe setzt nicht auf fällig |
| Überschneidung im Befund | B, Zusatz nach `SPEC-428` Nr. 1 | `checkBindings` nennt bei `BINDING_OVERLAP` in `overlaps` jede überschneidende Bindung desselben Mandanten, auch die einer anderen Fachdomäne; bei jedem anderen Code ist die Liste leer. Die eines anderen Mandanten trägt slice-667 (O-16) | Allein Bindungen der eigenen Fachdomäne genannt; `overlaps` stets leer |
| Je `ACTIVE` | B, Zusatz nach `SPEC-675` Nr. 3 a) | `blf_prov_binding` hält fest, dass eine Bindung `ACTIVE` war, auch nach Sperre und erneuter Vorlage; eine nur vorgelegte trägt das Merkmal nicht. Die Wirkung für `iam` prüft slice-660 (U-12) | Erneute Vorlage löscht das Merkmal; Vorlage setzt es |
| Anstoß | B, `BGW-SC` für `DOMAIN_PROVISIONING_ORDER` | Die Szenarien nach `SPEC-486` Nr. 4 laufen gegen den Worker von `blf-provisioning`. `DOMAIN_INVENTORY_RUN`: slice-671 (V-15) | `more` stets falsch; gelöschter Mandant bearbeitet |
| Schleife allein über den Port | V, `ARCH-NEG-23` | Das Beispiel im Paket `adapter.driving` von `blf-provisioning` ist ein Befund `forbidden-construct` | `UnitOfWork` in der Schleife importiert; Zeile `blf-provisioning` fehlt in der Verbotsliste, Beispiel ohne Befund |
| Laufender Aufruf, `SPEC-677` Nr. 1 e) | B, `PRV-CT-05` | `ADD_MEMBER` für X gesendet, Wirkung und Antwort am Fake-Connector zurückgehalten: Der jüngere Entzug von X ruft bis zur Antwort, längstens bis zum Ablauf der Lease, nichts auf und endet nicht `VERIFIED`, bevor der ältere Auftrag abgeschlossen ist; danach fehlt X im Ziel | Die Prüfung auf ältere Aufträge in `IN_PROGRESS` und `RECONCILING` entfällt: Der Entzug liest X als abwesend und endet `VERIFIED`, danach wirkt `ADD_MEMBER` |
| Z-12, `SPEC-677` Nr. 1 e) (`RECONCILING`, jede Art) | B, `PRV-CT-05` | Der ältere Auftrag steht nach bekanntem Ausgang wegen abweichenden Istzustands in `RECONCILING`: Ein jüngerer einschränkender, erweiternder und neutraler Auftrag ruft je nichts auf, bis der ältere den Zustand verlässt | Prüfung nennt allein `IN_PROGRESS`; Prüfung gilt allein für `RESTRICTING` |
| Z-13, `SPEC-677` Nr. 1 e) (überholter Auftrag) | B, `PRV-CT-05` | Älterer Auftrag mit zwei Schreibaufrufen, der jüngere entsteht während des ersten: Der zweite wird nicht gesendet. Der ältere endet `DISCARDED`, nie `VERIFIED`, auch wenn er nur einen Schreibaufruf hat | Aktualität wird allein zu Beginn des Versuchs geprüft; überholter Auftrag verifiziert noch und endet `VERIFIED` |
| Z-15, `SPEC-677` Nr. 1 e) (andere Zustände) | B, `PRV-CT-05` | Älterer Auftrag je in `PENDING`, `RETRYABLE` mit laufendem Backoff, `QUARANTINED`, je ohne unbekannten Ausgang: Der jüngere Entzug läuft ohne Vorstellen der Uhr. `HELD`: slice-674 | Jeder nicht abgeschlossene ältere Auftrag hält den jüngeren auf |
| Z-16, `SPEC-677` Nr. 1 e) (Warten) | B, `PRV-CT-05` | Während des Wartens bleiben `attempts` und `code` des jüngeren unverändert, es entsteht keine Abweisung im Audit und keine Meldung | Warten endet als `RETRYABLE` mit gezähltem Versuch oder wird gemeldet |
| Z-25, `SPEC-677` Nr. 2 e) (Bindung des Befunds) | B, `PRV-CT-21`, `PRV-CT-38`, `PRV-CT-39` | Zwischen Vorab-Abgleich und Versand ändert sich der Bindungs- oder Eigentumsstand erkennbar: Vor dem Versand liest der Auftrag erneut und entscheidet nach dem neuen Befund; die übrigen Prüfungen laufen je Schreibaufruf | Befund des ersten Lesens gilt für den ganzen Auftrag |

**Manuelle Entscheidung** (`SPEC-677` Nr. 5, `SPEC-674` Nr. 2, `SPEC-119` Nr. 3) über `ProvisioningOrderDecisionPort`:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| WE-1 Schutzgrund | B, `PRV-CT-209`, Schutzgrund | Entzug zur aktuellen `desiredVersion` in `QUARANTINED`, je eigener Lauf mit `PRIVILEGE_EXCEEDED` und `SCOPE_VIOLATION`. `RESUME` bei fortbestehender Ursache: angenommen, erneut `QUARANTINED`, der Entzug bleibt geschuldet. Ursache behoben: derselbe Auftrag `VERIFIED`, keine neue `desiredVersion`. `FIELD_NOT_MANAGED`: slice-663 | `RESUME` weist bei einem der zwei Gründe mit `PROVISIONING_RESUME_REJECTED` ab |
| WE-2 Überholt | B, `PRV-CT-209`, Überholt | Auftrag 1 in `QUARANTINED`, der jüngere Auftrag 2 trägt den Entzug. `RESUME` zu 1: Die Antwort zeigt `DISCARDED` mit `ORDER_SUPERSEDED`, kein Lesen und kein Schreibaufruf für 1, auditiert; 2 wird `VERIFIED` | Überholter Auftrag abgewiesen; er geht nach `RECONCILING` |
| WE-3 Gleichzeitige Sollversion | B, `PRV-CT-209`, Überholt | Die neue Sollversion entsteht gleichzeitig mit `RESUME`: 1 endet in beiden Reihenfolgen `DISCARDED` | Überholt wird ohne Sperre der Ressource geprüft |
| WE-4 Unberechtigt | B, `PRV-CT-209`, Unberechtigt | Ohne `ORDER_DECISION`: unverändert `QUARANTINED`, auditiert | `ORDER_DECISION` nicht geprüft; Abweisung nicht auditiert |
| WE-5 Identitätsverwaltung eingebunden | B, `PRV-CT-209`, Identitätsverwaltung eingebunden | Gestelltes `PrincipalIdentity`, je bei `RESUME` und `DISCARD`: berechtigter Principal ohne Identität `IDENTITY_CONTEXT_MISSING`, mit Dienstidentität `ACCESS_DENIED`; unverändert `QUARANTINED`, auditiert | Bedingung nach `SPEC-348` Nr. 2 entfällt für andere Fachdomänen |
| WE-6 Gemeinsam | B, Zusatz nach `SPEC-119` Nr. 3 | Abbruch nach dem Zustandswechsel, vor dem Commit: weder neuer Zustand noch Audit-Ereignis, je bei `RESUME` und `DISCARD` | Ereignis in eigener Transaktion |

Dass ein Connector seine eigene Grenze in jedem `apply` erneut prüft, ist seine Pflicht: Der Fake-Connector tut es in
WE-1, die Connector-Dokumentation nennt es, und das Review jedes Connectors prüft es.

**Lease** (`SPEC-119` Nr. 3, `SPEC-678` Nr. 1 letzter Absatz). Uhr gestellt; Aufbau 5 s, Aufruf 30 s, Lease 300 s.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZL-1 Verlängern zwischen zwei Aufrufen | B, `PRV-CT-05` | `read` dauert 200 s, `apply` liest danach 200 s. Worker 2 versucht 350 s nach der Übernahme zu übernehmen: Er erhält den Auftrag nicht; `beforeWrite` liefert bei 400 s `PROCEED` | Verlängert allein mit `PROCEED`; Lease läuft ab der Übernahme durch: Worker 2 übernimmt bei 350 s |
| ZL-2 Verlängern mit `PROCEED`, nicht während eines Aufrufs | B, `PRV-CT-05` | Der Fake-Connector antwortet nach `PROCEED` nicht: 1 ms vor dem Ende der Lease ab diesem `PROCEED` übernimmt Worker 2 nicht, mit ihrem Ende schon | Verlängerung im Hintergrund, auch während des Aufrufs; `PROCEED` verlängert nicht |
| ZL-3 Rückkehr nach dem Verlust | B, `PRV-CT-05` | Der erste Aufruf kehrt nach der Übernahme zurück und fragt erneut: `STOP`, kein Aufruf, sein Ergebnis steht nicht am Auftrag | `beforeWrite` prüft die Übernahme nicht; Ergebnis ohne Vergleich der `leaseVersion` geschrieben |
| ZL-8 Ablauf ohne schreibenden Aufruf | B, `PRV-CT-05` | Der Worker endet nach der Übernahme, ohne zu schreiben: Nach Ablauf der Lease steigt `readRetries` um eins, `attempts` nicht, `CONNECTOR_RETRYABLE` steht am Auftrag | Code fehlt am Auftrag; Ablauf zählt als Versuch oder gar nicht |
| ZL-11 Kennung der Instanz | B, Zusatz nach `SPEC-674` Nr. 3 | Zwei Instanzen und eine zweite Initialisierung der ersten: drei verschiedene UUIDs, je genau ein Eintrag `INFO` mit `lease_owner`; ein übernommener Auftrag trägt als `leaseOwner` die Kennung der Instanz, die ihn übernahm | Name des Rechners oder Worker statt der Kennung; Kennung bleibt über die Initialisierung hinweg gleich; Eintrag fehlt |
| ZL-13 Sperre des Mandanten | B, Zusatz nach `SPEC-301` Nr. 6 a) | Der Mandant wird je eigener Lauf gesperrt: vor der Übernahme, vor `read`, vor dem ersten schreibenden Aufruf, zwischen zwei schreibenden Aufrufen, vor dem Ergebnis; je `SUSPENDED` und `DELETION_PENDING`. Danach kein Zielaufruf, `beforeWrite` liefert `STOP`, der Auftrag samt Zählern bleibt unverändert; eine vorher gesendete Anlage behält ihre Kennung am Nachweis. Nach dem Aufheben und Ablauf der Lease entsteht jede Wirkung einmal, `readRetries` ist unverändert, und war der unterbrochene Versuch der letzte zulässige, ist einer mehr erlaubt | je Stelle: Prüfung entfällt; Mandant allein bei der Auswahl geprüft; Ablauf zählt als lesende Wiederholung; Kennung verworfen; der weitere Versuch entfällt |
| ZG-10 Zeitgrenzen in der Session | B, `PRV-CT-204`, Teil „Session“ | Drei Zielbindungen derselben Art: eine mit Eintrag in `bindingTimeouts`; eine ohne, erst nach dem Start angelegt; eine ohne in einem zweiten Mandanten mit der `bindingId` der ersten. Die zweite und dritte erhalten `timeouts` der Einbindung. `read` und `apply` erhalten je die geltenden Werte | Eintrag nicht beachtet; Eintrag gilt für die ganze Art; Eintrag allein nach `bindingId` ohne Mandant gesucht: Die dritte erhält die Werte der ersten |

In ZL-2 endet der Auftrag nach der Übernahme nach dem Übergangsfall „Unbekannter Ausgang bis slice-674“; die Frist
nach der Übernahme trägt dort ZL-4.

**Nicht lesbarer Auftrag** (`SPEC-119` Nr. 3, `SPEC-674` Nr. 3, `SPEC-677` Nr. 1 e)), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NP-1 | B, `PRV-CT-229` (1), `BGW-SC-10` | Drei fällige Aufträge verschiedener Ressourcen, der erste nicht lesbar, ein übriger entzieht: `WorkResult(2, false)`, beide übrigen `VERIFIED`, der Entzug wirkt genau einmal, die Zeile ist unverändert | Lesefehler beendet die Gruppe; Zeile zählt in `more` |
| NP-2 | B, `BGW-SC-10` | NP-1 dreimal in 300 s und einmal danach: `blf.work.row.unreadable` steigt je Aufruf um 1; zwei Warnungen mit `order_id`, ohne Inhalt und Ausnahmetext | Still übergangen; Warnung je Aufruf |
| NP-3 | B, `BGW-SC-10` | NP-1, danach Zeile lesbar: nach gespeichertem Stand bearbeitet, genau einmal | Übergehen ändert Zustand, Versuche oder Lease |
| NP-4 | B, `PRV-CT-229` (8) | `TransactionFailed` beim Lesen: Mandant gescheitert, Zähler unverändert | Ausfall gilt als nicht lesbare Zeile |
| NP-5 | Vertrag des `OrderStore` an Double und PostgreSQL | `claim` und `byResource` mit einer nicht lesbaren Zeile vor lesbaren, `limit` 1: Sie steht ohne `order` und ohne Lease im Ergebnis, und `claim` übernimmt die nächste lesbare. `held`: slice-674 | Zeile fehlt; Zeile zählt in `limit`; Lease gesetzt |
| NP-7 | B, `PRV-CT-229` (4) | Alter Auftrag setzt R und ist nicht lesbar, der jüngere entzieht R; danach ist der alte lesbar: Der jüngere wird `VERIFIED`, bei laufender Lease des alten erst nach ihrem Ablauf; der alte ist mit dessen Beginn `DISCARDED` und schreibt nach der Heilung nicht; R fehlt. `HELD` und offener Aufruf: slice-674 | Jüngerer wartet auf die Heilung; Lease nicht beachtet; alter schreibt nach der Heilung |
| NP-8 | B, `PRV-CT-229` (2) | Gleiche `desiredVersion`: Die Erweiterung wartet auf den nicht lesbaren Entzug, der Entzug läuft neben der nicht lesbaren Erweiterung. Übernahme: slice-695 | Erweiterung überholt den Entzug; Entzug wartet auf die Erweiterung |

**Satztabelle zur Lease:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-119` Nr. 3 | Der Worker hält den Auftrag für die Dauer der Lease | ZL-2 |
| `SPEC-119` Nr. 3 | Verlängern allein zwischen zwei Aufrufen und mit `PROCEED`, solange kein anderer übernommen hat; nie während eines Aufrufs | ZL-1, ZL-2, ZL-3 |
| `SPEC-119` Nr. 3 | zu kurzer Rest vor dem ersten `PROCEED` und seine Zählung | Ausnahme: slice-716 (ZL-5, ZL-7); bis dahin der Übergangsfall |
| `SPEC-119` Nr. 3, `SPEC-210`, `SPEC-013` | Ablauf ohne schreibenden Aufruf zählt als lesende Wiederholung und trägt `CONNECTOR_RETRYABLE` | ZL-8 |
| `SPEC-119` Nr. 3 | „Verlorene Lease“: Logeinträge und Zähler | Ausnahme: slice-716 (ZL-9, ZL-10) |
| `SPEC-674` Nr. 3, `SPEC-128` | `leaseOwner` ist die Kennung der Instanz, je Initialisierung neu, mit Logeintrag | ZL-11 |
| `SPEC-301` Nr. 6 a) (1) bis (3), Nr. 1 f), `SPEC-210` | Nach einer Sperre des Mandanten kein Zielaufruf, Auftrag unverändert, Beleg einer Anlage, Zählung | ZL-13; zusammen mit einer unbeantworteten Rückfrage nach dem Neustart [slice-802](slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) W2; für `iam` slice-785, slice-788 und slice-660 |
| `SPEC-164` | Summe der Zeitgrenzen kleiner als die Lease | Ausnahme: slice-716 (ZG-7) |
| `SPEC-678` Nr. 1, „Zeitgrenzen je Ziel“ | Eintrag der Zielbindung vor `timeouts` der Einbindung, auch für eine spätere Zielbindung; jede Session trägt die geltenden Werte | ZG-10; Wirkung auf Startprüfung und Rest, Abweisung ungültiger Werte: Ausnahme, slice-716 (ZG-7, ZL-5); `iam`: slice-660 (ZG-9) |
| `SPEC-678` Nr. 1 | Die Bibliothek bricht den Connector nicht ab; jüngere Aufträge warten bis zum Ablauf der Lease, auch ein Entzug; danach übernimmt ein anderer Worker | ZL-2, „Laufender Aufruf“ |
| `SPEC-678` Nr. 1 | Ein gesendeter Aufruf folgt `SPEC-677` Nr. 3 | Ausnahme: slice-674 (ZL-4) |
| `SPEC-678` Nr. 1 | Senden nach dem Ende der Frist oder nach einem Stillstand hält keine Sperre auf; der Auftrag bleibt `VERIFIED` | Ausnahme: Grenze der Zusage, kein Verhalten der Bibliothek; slice-716 nennt sie dem Betreiber |

**Abweichung und gewollte Änderung** (`SPEC-677` Nr. 1 f), Nr. 4 und Nr. 7, `SPEC-679` Nr. 2;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)). Aktivsein und letzter
Bedarf: slice-673; Schutzmaßnahme: slice-675; unbekannter Ausgang: slice-674; Vorlage und Antworten: slice-671;
`inSync`: slice-656; Wechsel des Zugangs: slice-657; Rangfolge der Werte, `LAST` und Leeren vor dem Löschen: slice-658.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Keine stille Rückkehr | B, `PRV-CT-98` | Soll `{a, b, c}`, b fehlt im Ziel, neues Soll `{b, c}`: Das Journal zeigt genau `REMOVE_MEMBER` a, der Auftrag ist `VERIFIED`, b fehlt weiter. Danach `{b, c, d}`: genau `ADD_MEMBER` d. Vorlage und Rückkehr nach `RESTORE`: slice-671 (V-1) | Operationen aus Soll gegen Istzustand |
| Ohne Vorlage | B, `PRV-CT-100`, Teilfall „nicht umgesetzt“ | Findet ein Auftrag eine Abweichung, steht sie mit `DRIFT_DETECTED` und `REPORT_ONLY` im Audit, der Auftrag wird `VERIFIED`, und nichts wird zurückgeführt; ohne Namen von Mitgliedern und Feldwerte | Abweichung ohne Audit-Ereignis; ohne Umsetzung zurückgeführt; Name im Audit |
| Ganze Listenfelder | B, `PRV-CT-98`, `PRV-CT-100` | Feld mit `UNION`: Geschrieben werden `{c}`, dann `{c, d}`, nie b; ein zusätzliches x bleibt | Soll geschrieben; Schnittmenge aus Istzustand und Soll geschrieben |
| Verifikation des Teils | B, `PRV-CT-98` | Der Entzug ist neben einer Abweichung `VERIFIED`, aber erst nach dem Lesen seines Teils | Ganzes Soll verlangt; Teil ungeprüft `VERIFIED` |
| Geschuldetes bleibt | B, `PRV-CT-99` | Nach gescheitertem Hinzufügen von b fügt die nächste Version b ohne Vorlage hinzu. Nach gescheitertem Entzug von a entfernt die nächste Version a vor `ADD_MEMBER` d | Operationen allein aus zwei Sollversionen; Stand mit dem Auftrag verworfen; Fehlendes immer Abweichung |
| Ende des Entzugs | B, `PRV-CT-99` | a gelesen weg, c vorübergehend gescheitert, a wieder eingefügt: Der nächste Versuch entfernt a. Verspätete Wirkung und unbekannter Ausgang: slice-674 | „Zu entfernen“ endet mit dem ersten Lesen |
| Fehlende Ressource | B, `PRV-CT-99` | Der Entzug ist `VERIFIED` ohne Schreibaufruf; ein neues Mitglied endet `QUARANTINED` mit `DRIFT_DETECTED`, ohne Anlage. Anlage nach `RESTORE`: slice-671 (V-2) | Anlage trotz fehlender Ressource |
| Einzelwert entfällt | B, `PRV-CT-99` | Ein von Hand geändertes Feld ohne `UNION` ist nach dem Entfall leer | Von Hand geänderter Wert bleibt stehen |
| Geheimes Listenfeld | B, `PRV-CT-100` | Entfällt ein Eintrag eines Felds mit `UNION` und `secret`, enthält der geschriebene Wert ihn nicht | Kein Auftrag beim Entfall eines Eintrags |
| Nur das genannte Mitglied | Connector-Vertrag am Fake-Connector, `PTC-CT-12` | Allein das genannte Mitglied ändert sich, wenn ein früheres fehlt und ein fremdes zusätzlich steht; mit `VERSION_TAG` wird bei einer Änderung zwischen Lesen und Schreiben nicht geschrieben oder neu gelesen | Gemerkte Liste geschrieben; trotz geändertem Stand geschrieben |
| Liste offener Klassen bei der Art `target` | B, `PRV-CT-141`, Teilfall „Art `target`“ | Connector ohne Nachweis für `partsGuarded`: `unguardedClasses` ist leer, auch wenn der Aufrufer eine Klasse nennt; eine Anlage läuft. Erstübernahme: slice-673 | Bindung an das ganze Ziel nennt Klassen; Angabe des Aufrufers übernommen |

**Anlage ohne Wirkung auf Vorhandenes** (`SPEC-678` Nr. 1;
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Anlage neben einem Vorhandenen | Connector-Vertrag am Fake-Connector, `PTC-CT-22` | Je Klasse mit `CREATE`: Der Test legt nach dem letzten Lesen und vor der Wirkung ein Objekt mit demselben Schlüssel und anderem Inhalt an, ebenso bei einer Anlage, die nach verlorener Antwort wirkt. Es bleibt unverändert, auch in nicht geführten Feldern; `ALREADY_PRESENT` oder `RETRYABLE`, bei verlorener Antwort `UNKNOWN`. Vergibt das Ziel die Kennung selbst, nennt der Nachweis das als Grund | Liest und legt dann überschreibend an; meldet danach `APPLIED` |
| Art einer Anlage | B, Zusatz nach `SPEC-677` Nr. 1 b) | Klasse mit `presenceGrants = false`: Eine Anlage mit einem Wert eines Felds mit `grants` und, eigener Lauf, mit einem Mitglied bei `membersGrant` ist ein einziger Auftrag `EXTENDING` mit einem `CREATE`; ohne beides ist er `NEUTRAL`. Zurückhalten, `narrowToWide` und `ENABLE`: [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) (`PRV-CT-94`) | Art allein aus `presenceGrants`; Anlage in zwei Aufträge geteilt; jede Anlage gilt als erweiternd |
| Anlage nur mit Nachweis | B, Zusatz nach `SPEC-678` Nr. 1 | Umsetzung ohne bestandenen `PTC-CT-22`: Die Freigabe der Bindung gelingt; `CREATE` endet ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`, `UPDATE` derselben Klasse läuft. Eine Klasse mit Nachweis in derselben Bindung wird angelegt | `CREATE` ohne Nachweis gesendet; Nachweis einer anderen Klasse genügt; auch das Ändern abgewiesen |

**Gemeinsamer Commit mit eigenen Datensätzen** (`SPEC-446` Nr. 7 d);
[ADR-0179](../../adr/0179-arbeitsbereich-eines-externen-moduls.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Ein Commit | B, `PRV-CT-103` | Genehmigung, Bedarf und Audit in einem Commit; Fehler nach `audit` und `record`: nichts davon | `audit` schreibt in eigener Transaktion |
| Umgekehrte Reihenfolge | B, `PRV-CT-103` | Zwei gleichzeitige Transaktionen über dieselben Ressourcen: beide Ergebnisse vollständig | Konflikt nicht wiederholt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Sollzustand je Ressource | einer freigegeben · Konflikt |
| Bedarf | einer · mehrere; Inhalt geändert · ganz entfallen (Übergang) |
| Andere Bindung im selben Bereich | keine · nur vorgelegt · freigegeben; derselben · einer anderen Fachdomäne im selben Mandanten |
| Ausgang des Schreibaufrufs | bestätigt und gelesen · nur bestätigt · unbekannt (Übergang) |
| Anlage bei `presenceGrants = false` | mit Wert eines Felds mit `grants` · mit Mitglied bei `membersGrant` · ohne beides |
| Nachweis `PTC-CT-22` der Klasse | bestanden · fehlt; Bedarf verlangt Anlage · andere Operation |
| Älterer Auftrag der Ressource | keiner · ausstehend · Schreibaufruf läuft · `RECONCILING` nach bekanntem Ausgang · `QUARANTINED` |
| Manuelle Entscheidung | `RESUME` · `DISCARD`; Auftrag aktuell · überholt · gleichzeitig überholt; Ursache behoben · besteht fort; berechtigt · nicht · ohne Identität · Dienstidentität |
| Lease des Auftrags | verlängert zwischen zwei Aufrufen · mit `PROCEED` · läuft während eines Aufrufs ab · läuft ohne schreibenden Aufruf ab; übernommen · nicht |
| Umfang und Konfiguration | ein Teil der Art `target` ohne Prüfwert · alles andere abgewiesen bis slice-663 |
| Umsetzung des Connectors in der Instanz | freigegebene · andere Identität oder Version · fehlt |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED`; je schon einmal `ACTIVE` · nie |
| Anstoß | Schleife vor dem Startsignal · danach · zwei Instanzen · nicht gebunden |
| Quelle der Zugangsdaten | Test · keine (G-1) |
| Stand eines Inhalts | hinzuzufügen · bestätigt · zu entfernen; Inhalt ist Anwesenheit, Aktivsein, Mitglied, Eintrag eines Felds mit `UNION`, Wert eines anderen Felds oder ein Feld mit `secret` als Ganzes |
| Abweichung | keine · Inhalt fehlt · zusätzlich · beides · Ressource fehlt; gefunden durch einen Auftrag |
| Komposition | ohne IAM (G-4) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat die Übergangsfälle, E-1 bis E-10, WE-1 bis WE-6 und die Aufteilung
der Zellen auf slice-541, 681, 673, 675, 674, 678, 733, 741, 734 und 716 gegen die Spezifikation gelesen; der Bericht
liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Die Welle ist eröffnet. Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung (Entscheidung des
  Nutzers vom 2027-01-01); der Slice setzt nichts aus ihren offenen Lieferungen voraus. Dasselbe gilt für
  die Teile von 681 bis 716; die Teile ab 671 warten auf sie.
- [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md),
  [slice-661](slice-661-eigene-datensaetze-externer-module.md),
  [slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) und
  [slice-574](../done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md) (erfüllt) liegen in
  `done/`.
- Der Signaturstand steht fest: Über jede vorgelegte ADR, die einen Typ von `blf-provisioning-api` ändert, ist
  entschieden. Nimmt der Operator eine an, steht ihr Text gegengelesen in der Spezifikation, und §3 führt den Teil
  dieses Slice.
- Der Text von [ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md),
  [ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) und
  [ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) steht gegengelesen in der Spezifikation
  (Berichte [ADR-0206](../../../reviews/2026-12-23-uebernahme-adr-0206-review.md),
  [ADR-0209](../../../reviews/2026-12-23-adr-0209-verbotener-inhalt-waehrend-einer-uebernahme-review.md) und
  [ADR-0207](../../../reviews/2026-12-23-adr-0207-zielbindung-mit-rest-stilllegen-review.md)).
  [ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) ergänzt `ProvisioningOrder.adoption`, die
  beiden anderen ändern keinen Typ dieses Slice.
- Erfüllt: Das Lastenheft 0.136.0 ist freigegeben und steht auf `main`; `SPEC-301` Nr. 6 a) (1) bis (3) und Nr. 1 f),
  `SPEC-210`
  und `SEC-31` nennen dort die Sperre des Mandanten während eines laufenden Versuchs (ZL-13).
- Erfüllt: Der Ausgang einer nicht lesbaren Zeile eines fälligen Auftrags steht gegengelesen in der Spezifikation
  ([slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md)).
- Die Frage zur Übergabe der Nachweise (§6) ist beantwortet, und die Antwort steht gegengelesen in der Spezifikation.
- Erfüllt: Der Nutzer hat den Bau dieses Slice am 2027-01-01 freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Bibliothek und Port-Modul gehen nicht in einem Review
  durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten. Verlangt der Bau eine Änderung, die jeder gebaute
  Connector umsetzen muss, trägt ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zum Umzug bestehen zwei Zustandsmaschinen. Ein Fehler, den der Bau hier in der heutigen findet, wird an beiden
  Stellen behoben oder als Vermerk an slice-660 gegeben. — **Ausgang:** bei der Closure.
- Bis slice-681, 673, 675, 674, 678, 733, 741, 734, 716, 666, 676, 682 bis 695, 697 und 698 folgt die Bibliothek der
  Spezifikation nur mit den Übergangsfällen aus §3. Verhindert ist die Folge durch G-1 bis G-4 und dadurch, dass es kein
  Release gibt. — **Ausgang:** bei der Closure.
- **Frage an den Architect, Übergabe der Nachweise:** `SPEC-678` Nr. 2 verlangt, dass die Komposition die bestandenen
  Nachweise je Kontext bereithält und die Bibliothek allein sie berücksichtigt. `ConnectorBinding` hat dafür keine
  Angabe, und `ConnectorEvidence` (`SPEC-682` Nr. 2) liegt in `blf-testing`, das keine Laufzeitabhängigkeit ist. Über
  welche Angabe erhält die Bibliothek sie? Vor dem Start zu beantworten; „Anlage nur mit Nachweis“ hängt daran. —
  **Ausgang:** bei der Closure.
- **Frage an den Architect, Zeitgrenzen je Ziel:** Über welche Angabe erhält die Bibliothek die Zeitgrenzen eines
  Ziels? — **Ausgang:** entfallen: `SPEC-678` Nr. 1 nennt `ConnectorBinding` mit `timeouts` und `bindingTimeouts` und
  gibt die geltenden Werte in `TargetSession.timeouts` weiter; ZG-10 prüft es.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells`: Schlüssel und Sperren der neuen Tabellen brauchen Mandant,
  Ziel, Umfang und Version. — **Ausgang:** bei der Closure.
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`: Die Fehlerausgänge des Connectorpfads sind an der wirklichen
  Schnittstelle zu beobachten; slice-574 liefert die Regel davor. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17 gesichtet.
Treffer neben §6: `BEO-ALL/umsetzung-vor-der-abloesenden-adr` (verkörpert) und
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`. Beim Start erneut zu sichten.

Alle berührten Sub-Areas GF.
