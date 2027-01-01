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
`PRV-CT-225`, Form und Ablage, `PRV-CT-227`, Deskriptor) · `SPEC-428` Nr. 1 und Nr. 3 e) · `SPEC-446` Nr. 7 d) ·
`SPEC-532` · `ARC-005`, `ARC-043`, `ARC-222`, `ARC-223`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Eine Kotlin/JVM-Anwendung ohne IAM-Abhängigkeit bindet die Provisionierung als optionale BLF-Bibliothek ein,
definiert eigene Ressourcentypen, lässt Zielbindungen freigeben und erfasst ihren Bedarf in der Transaktion ihrer
eigenen Änderung. Die Bibliothek führt ihn zusammen und hält den Auftrag dauerhaft bereit.

**Schnitt:** Der bisherige Slice hat vierzig Teile, dieser ist der erste. Die Grenze zum zweiten,
[slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md), ist der Zielaufruf: Hier verlässt kein
Auftrag `PENDING`, dort führt ihn der Worker aus; der dritte,
[slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md), regelt das Verhältnis mehrerer
Aufträge, Abweichung und manuelle Entscheidung. Reihenfolge und Lieferwert der übrigen stehen in
[Welle 016](../wave-016-fachdomaenenunabhaengiges-blf.md) §5. Berührt ein Fall zwei Teile, trägt ihn der spätere. Der
Vertrag von `blf-provisioning-api` ist mit dem letzten Teil vollständig; davor gibt es kein Release. Den Anlass der
Teilung nennt das [Plan-Review](../../../reviews/2027-01-01-slice-541-plan-review.md) (F-2).

**Vorläufer:** [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) legt
`blf-provisioning-api` mit `TargetConnector` und den Typen an, die ein Connector liest oder nennt, und baut den
Connector-Vertrag mit dem Fake-Connector. Dieser Slice ergänzt das Port-Modul um `DomainProvisioningPort` und die Ports
der Fachdomäne und legt `blf-provisioning` an.

**Zwei Umsetzungen im Übergang:** Bis [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
führt `open-iam-provisioning` seine Aufträge mit der heutigen Zustandsmaschine aus. Keine Komposition mit `iam` bindet
die Bibliothek ein (G-4). Die Prüfung auf Überschneidung genügt dafür nicht, weil die Bindungen von `iam` bis zum Umzug
nicht in `blf_prov_binding` stehen.

**Herkunft:** angenommener Antrag
[CR — Fachdomänenunabhängige Provisionierung](../../cr/CR-fachdomaenenunabhaengige-provisionierung.md). Bestand: Die
Zustandsmaschine liegt in `open-iam-provisioning` (`ProvisioningOrder.kt`, `OrderProcessor.kt`), ihr Port in
`open-iam-api` (`ProvisioningOrders.kt`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Worker, Schleife, Lease, Vorab-Abgleich, jeder Aufruf eines Connectors, Anlage, Verifikation, Quarantäne und
  Auswertung der Nachweise für eine Operation —
  [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md); Reihenfolge mehrerer Aufträge,
  Abweichung und manuelle Entscheidung mit `ProvisioningOrderDecisionPort` —
  [slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md). Zusammen war es für ein Review zu
  groß.
- `TargetConnector`, seine Typen und die Fälle `PTC-CT-01` (ohne den Teil von slice-678), `PTC-CT-02`, `PTC-CT-04` bis
  `PTC-CT-07`, `PTC-CT-12`, `PTC-CT-19`, `PTC-CT-22` und `PTC-CT-38` am Fake-Connector —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) davor.
- Situationsklassifikation, Vollständigkeitsbeleg, letzter Bedarf und Erstübernahme —
  [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md).
- Schutzmaßnahme, Erweiterungssperre und Bedarf mit `DISABLED` (`PRV-CT-19`, `PRV-CT-155`, `PRV-CT-156`) —
  [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md).
- Restore-Sperre, `RestoreHold`, gemischter Auftrag und jede Fortsetzung nach unbekanntem Ausgang —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md).
- Übergehen und Melden eines nicht lesbaren Auftrags (`PRV-CT-229` (1), (8)) — slice-839, sein Verhältnis zu anderen
  Aufträgen ((2), (4)) — slice-840; hier liefert der `OrderStore` ihn (NP-5). `HELD` und offener Aufruf ((4) Teilfall,
  (5)) — slice-674; Löschen und Leeren ((7), (9)) — slice-666; Übernahme (3) — slice-695; Stilllegen (14) — slice-697.
- Folge, Zähler, Grund und Wartezeit je Ergebnis eines Zielaufrufs, Nachweis je Feld (`PRV-CT-144`, `PRV-CT-145`,
  `PRV-CT-157`, `PTC-CT-17`, `PTC-CT-18`, `PTC-CT-01` je Feld ohne E-6 und E-7) —
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md).
- Zeitgrenze am Connector (`PTC-CT-28`), Prüfung der Zeitgrenzen beim Start (`PRV-CT-204`) und zu kurzer Rest der
  Lease (ZL-5, ZL-7) — [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md); Frist nach der Übernahme eines
  hängenden Aufrufs (ZL-4) — slice-674. Ende einer Sperre am Ziel (SP-1 bis SP-9) — slice-741. Offener Aufruf ohne Lease
  (OA-1 bis OA-10) — slice-734. Meldung einer verlorenen Lease (ZL-9, ZL-10, ZL-12) — slice-716.
- Bestandslauf, `DriftHandler` und Rückführung — [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md).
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
  Entfernen als einschränkend (E-10).
- Ablösung und Stilllegung, auch die Teilfälle aus `PRV-CT-115` und `PRV-CT-117` —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Stilllegung mit Rest und belegter Bereich danach (`PRV-CT-202`, `PRV-CT-203`) —
  [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) und
  [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md).
- Arbeitsbereich für eigene Datensätze — [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md)
  davor; hier liegt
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

- [ ] **Bindung, Bedarf und Auftrag:** Modul `blf-provisioning` und die Verträge der Fachdomäne in
      `blf-provisioning-api`, beide ohne IAM-Typen, mit Vorlage und Freigabe einer Bindung, `checkBindings`, Erfassung
      und Zusammenführung des Bedarfs, Auftrag in `PENDING` und gemeinsamem Commit, dazu Übergabe und Auswertung der
      Nachweise eines Connectors (NW-1, NW-5 bis NW-7); belegt mit einer Beispiel-Fachdomäne ohne IAM-Abhängigkeit durch
      die Zellen in §3, auch an PostgreSQL (E-5, NP-5).
- [ ] **Port-Modul und Schreibgrenze:** Die Ergänzung des Signaturstands, die Architekturregeln für
      `blf-provisioning`, G-2, G-4 und die Übergangsfälle sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt Einbindung, Bindung und Freigabe, Bedarf, die Grenzen aus §1
      und dass noch kein Auftrag ausgeführt wird. Zu `proofs` nennt sie, dass die Komposition die Nachweise für alle
      Produkte ihrer Ziele verantwortet, und den Satz: „Eine neue Version des Connectors oder eine neue Konfiguration
      ohne mitgelieferten Nachweis hält jede Operation an ihrem Ziel an, auch Entzüge; sie bleiben geschuldet und
      gemeldet.“ Für `iam` gilt er nicht. Die Regeln der Connector-Dokumentation zu leeren Feldern, eigenen Grenzen und
      `notApplicable` liefert slice-824 (D-1 bis D-4).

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
| `blf/ports/blf-provisioning-api/` | update | Die Verträge und Datentypen nach „Erster Signaturstand“, die slice-824 nicht anlegt: `DomainProvisioningPort`, `ProvisioningRestorePort`, Ports der Fachdomäne, `ConnectorBinding` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | Die Codes der Bibliothek aus `SPEC-681`, die slice-824 nicht anlegt, darunter `PROVISIONING_CONFLICT`, `OPERATION_NOT_RELEASED`, `BINDING_NOT_ACTIVE` und `SCOPE_VIOLATION` |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Erfassung, Zusammenführung, Konfliktsperre, Auftrag |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/TargetBindings.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Vorlage, Freigabe, Überschneidung, `checkBindings` |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/RecordOrderStore.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `OrderStore` über `RecordStore` für Fachdomänen ohne eigenen Speicher (`SPEC-674` Nr. 3 a)): `create`, `load`, `claim`, `byResource`, `compareAndSet`, `changeUnreadable`; `held` mit seinem Fall in slice-674 |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | neu | Bindung, Bedarf, Ressource, Auftrag mit der Spalte zu `adoption`, Sperren |
| `blf/ports/blf-api/`, `blf/core/blf-engine/` | update | `InitializationParticipant.checkBindings` mit `BindingFinding`, darin `overlaps` mit `BindingKey`, und ihr Aufruf (`SPEC-428` Nr. 1 und Nr. 3 e)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `PRV-CT-12`, `PRV-CT-16`, `PRV-CT-20`, `PRV-CT-28`, `PRV-CT-30`, `PRV-CT-31`, `PRV-CT-33`, `PRV-CT-34`, `PRV-CT-103`, `PRV-CT-141` (Liste), `PRV-CT-211` (Pflichtangabe), `PRV-CT-225` (Form, Ablage), `PRV-CT-227` (Deskriptor), je mit den Teilfällen der Zellen unten; `PRV-CT-20` ohne die Teile über Mandanten (slice-667) und gegen ein Ziel von `iam` (slice-660, U-7), `PRV-CT-34` ohne die Trennung nach Teilen (slice-663); dazu die Übergangsfälle |
| Testkit in `blf/testing/blf-testing/src/main/` und sein Unit-Test | update | Bildung von `ConnectorProof` aus dem Ergebnis des Connector-Vertrags und Vergleich einer geführten Angabe mit der neu gebildeten (NW-1, NW-6, NW-7) |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ConnectorProofs.kt` <!-- d-check:ignore (geplante Datei) --> und sein Unit-Test | neu | Auswertung: welche Operation, welches Feld und welche Garantie ein Nachweis belegt (NW-6) |
| `referenzanwendung/src/durchstich/`, `referenzanwendung/build.gradle.kts`, `tools/repo/architecture-referenzanwendung.gradle.kts` | update | Träger P: E-5 und NP-5 an PostgreSQL; die zwei Kanten auf die Bibliothek allein am Quellsatz `durchstich`; mit eigener Beispiel-Fachdomäne, die Fixture aus `blf-testing` ist dort nicht sichtbar. Der Test erzeugt das DDL der Bibliothek selbst aus ihrer Schemaressource; `Referenzschema` bleibt unverändert |
| `harness/sensors/durchstich.md`, `harness/sensors/contract-test.md` | update | neue Fälle in `make e2e-embedded` und `make contract-test` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningDomainFixture.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Beispiel-Fachdomäne ohne eigenen Speicher mit `ReleaseCheck` und `ProvisioningAuthority`; sie zeichnet die Aufrufe an `RecordOrderStore` auf und stellt die nicht lesbare Zeile (NP-5) |
| Connector-Vertrag und Fake-Connector aus slice-824 | update | nur wenn die Bibliothek eine Ausprägung des Fake-Connectors braucht, die dort fehlt; die Fälle bleiben |
| `tools/repo/ports/signaturstand.txt` | update | Textstand mit den ergänzten Verträgen; Modulliste und Selbstprobe führt slice-824 (`SPEC-532`) |
| `settings.gradle.kts`, `.a-check.yml`, `tools/repo/architecture/beispiele/`, `harness/sensors/architecture-check.md` | update | Modul `blf-provisioning` mit seiner Hälfte von `ARCH-NEG-38`; die vier weiteren Port-Namen und das Beispiel mit allen fünf (`HEX-05`, `ARCH-NEG-17`); das Port-Modul selbst kennt die Konfiguration seit slice-824; `RestrictionLogArchive`, `StandCauseStore` und `DerivationStore` in allen Verbotslisten; Beispiele nach `SPEC-082` |
| `harness/README.md` §Sensors | update | Neue Fälle in `make contract-test` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/README.md` | neu / update | dritter Liefer-Punkt, Ablage nach [MR-002](../../../../harness/conventions/MR-002-dokumentation-nach-zielgruppe.md) |
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Erster Signaturstand:** Er entsteht in zwei Schritten: Was ein Connector liest oder nennt, legt slice-824 an (Liste
dort in §3), alles Übrige dieser Slice. Zusammen legen sie jede Angabe an, die ein Connector liest oder nennt, und jeden
Typ, den ein späterer Teil nur noch auswertet, darunter `ConnectorDescriptor` mit `partsGuarded`, `TargetBinding` mit
Umfang aus Teilen, `configurationDigest` und `unguardedClasses`, `releaseRemoval` mit `RemovalRelease`, `adopt`,
`RestoreHold` mit `HoldState` und `HoldSplit`, `RestrictionLedger`, `ProvisioningRestorePort`, `AttemptValues` mit
`RestrictingValues` und `CompleteValues`, `readRetries`, `reasonCode`, `outcomeUnknown` und `visibleUntil` am Auftrag,
`apply` mit `WriteGuard`, die Ergebnisse `STOPPED` und `ALREADY_PRESENT`, `reasonCode` und `retryAfter` an den
Fehlerergebnissen, `reasonCodes` und `fields` im Deskriptor, `DesiredState` mit `DISABLED`, `absentEntries` und
`absentMembers`, `active` und `ownershipMarker`, je in `ReadResult.FOUND` und `InventoryItem`, `initialSecret` und
`identityField` in `ConnectorClass`, `initialSecretClasses` in `TargetBinding`, `targetIdentity` in `WriteOperation` und
an `adopt`, `releaseOwnership` mit `OWNERSHIP_RELEASE`, `unprovenOperations` mit `ClassOperations` und leerbare
`connectorId` und `connectorVersion` in `TargetBinding`, `confirmAbsence` mit `ABSENCE_CONFIRM`, `reasonCode` und
`retryAfter` an `STOPPED`, `adoption`, `waitingSince` und `lockId` am Auftrag, `ConnectorAdmission` mit
`AdmissionRequest`, `Admission` und `AdmissionBinding`, `DeferredConnector`, `confirmedState` in `WriteOperation` mit
`ConfirmedState` und `ContentState`, `ConnectorBinding` mit `proofs`, `timeouts` und `bindingTimeouts`, `ConnectorProof`
mit `PassedCase` und `ClosedWhenEmpty`, `ConnectorTimeouts`, `BindingTimeouts` und `TargetSession.timeouts`,
`fullyManaged` in der Ressourcenklasse, `undeclared` in `ReadResult.FOUND` und `InventoryItem` mit `UndeclaredContent`,
`persistence` mit `Persistence` an `FOUND`, `ABSENT` und `InventoryItem`, `fields` in `ConnectorClass` als Liste aus
`ConnectorField` mit `whenEmpty`, `membersWhenEmpty` und `EmptyMeaning`. `OrderStore` trägt `changeUnreadable` mit
`UnreadableChange`; `claim`, `byResource` und `held` liefern `StoredOrder`. Eine Angabe, die angenommen und nicht
beachtet würde, ist abgewiesen; je Angabe steht unten ein Übergangsfall. `adoption` schreibt allein die Bibliothek: Hier
ist es an jedem Auftrag falsch, wahr wird es mit slice-695. Bis dahin vergleicht die Fachdomäne bei `create` jeden
Auftrag einer übernommenen Ressource mit der Freigabe. Vor slice-658 schließt kein Slice, der einen Connector
unmittelbar gegen `TargetConnector` baut. Was ein solcher Slice in seine DoD übernimmt, steht in der
[Roadmap](../in-progress/roadmap.md#nächste-wellen).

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
| slice-839 | Arbeit `DOMAIN_PROVISIONING_ORDER` in `blf-api` | Umsetzung und Aufrufstelle entstehen dort mit dem Worker |
| slice-840 | `ProvisioningOrderDecisionPort` mit `RESUME` und `DISCARD`; `ProvisioningOrderPort` von `iam` bleibt daneben bestehen | Umsetzung und Aufrufstelle entstehen dort |
| slice-671 | `DomainInventoryPort`, `InventoryRun`, `DriftHandler`, `Drift` mit seinen Teilen und `undeclaredContent`, `DriftDecision`, Arbeit `DOMAIN_INVENTORY_RUN` in `blf-api` | Kein Connector setzt sie um; hier hätten sie keine Aufrufstelle |
| slice-677 | `DomainInventoryPort.findings`, `InventoryFindings`, `FindingsState`, `InventoryFinding`, `FindingOwnership` | Wie bei slice-671: kein Connector setzt sie um |
| slice-681, slice-673, slice-675, slice-674, slice-678, slice-733, slice-741, slice-734, slice-716, slice-666, slice-676, slice-682, slice-691, slice-695, slice-683, slice-684, slice-685, slice-688, slice-721, slice-778, slice-669, slice-802, slice-689, slice-690, slice-694, slice-698, slice-687 | nichts | Sie bauen die Wirkung der Typen von hier |
| slice-663 | `ConnectorProof.successions` mit `ProvenSuccession` (`PTC-CT-08`) | Der erste Lauf und die erste Regel dazu entstehen dort |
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
genannte Mitglied“, „Anlage neben einem Vorhandenen“, die Zeile zu `PTC-CT-06` und `PTC-CT-07`, „Stand mit drei
Modulen“ (`SIG-01`), „Voreinstellung in einem Konstruktor“ (`SIG-04`), „Modul ohne Quelldatei“ (`SIG-06`) und die
Anteile von `HEX-05`, `ARCH-NEG-38` und `ARCH-NEG-39` zu `blf-provisioning-api`. Von `HEX-05`, `ARCH-NEG-38` und
`ARCH-NEG-39` liefert dieser Slice allein die Anteile zu `blf-provisioning`. Alle stehen unten weiter mit ihrem
Wortlaut; hier laufen sie als Bestand mit.

**Träger:** B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, V eine
Prüfung am Quelltext oder Build, P ein Lauf an PostgreSQL als E2E aus `referenzanwendung/` hinter `make e2e-embedded`:
Er bindet Bibliothek und Persistenzadapter (`SPEC-542` Anm. 10 Nr. 1 c)).

**Nachweise des Connectors** (`SPEC-678` Nr. 2, „Übergabe der Nachweise“, `SPEC-682` Nr. 2 h)). NW-2 bis NW-4 trägt
slice-839.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NW-1 Angabe aus dem Nachweis | Unit am Testkit, `SPEC-682` Nr. 2 h) (1), (4), (5) | Je eigener Nachweis: alle Zeilen zu Klasse, Operation und Feld `PASS`: genannt; eine davon `FAIL` bzw. `ERROR`: nicht genannt, die andere Klasse bleibt; gescheiterte Zeile ohne Klasse: kein Eintrag des Falls; allein `OMITTED`: nicht genannt; `NOT_APPLICABLE`: genannt; `OPENS`: nicht in `closedWhenEmpty`, der Eintrag zum Lesen des Felds bleibt. Kein Text aus `detail` in der Angabe | `OMITTED` zählt als bestanden; `FAIL` ohne Klasse übergangen; `OPENS` streicht den Eintrag zum Lesen |
| NW-5 Keine Laufzeitabhängigkeit | V, `make architecture-check` und Build | `blf-provisioning` nennt `blf-testing` allein in Testquellen | Kante in den Hauptquellen |
| NW-6 Nur das Genannte | Unit an der Auswertung und am Testkit, `SPEC-678` Nr. 2 c), `SPEC-682` Nr. 2 h) (1), (2) | **Auswertung:** Eintrag `PTC-CT-01` allein mit Klasse: keine Operation und kein Feld nachgewiesen; mit Klasse und `UPDATE`: `CREATE` und jedes Feld nicht. Fehlen allein `PTC-CT-24`, `PTC-CT-31` und `PTC-CT-37` zur Klasse, bleibt `REMOVE_MEMBER` nachgewiesen. `PTC-CT-12` für `ADD_MEMBER` und `REMOVE_MEMBER`: `VERSION_TAG` nachgewiesen; eine fehlt oder der Deskriptor nennt `NONE`: nicht. **Testkit:** Zeile „Feld lesen“ fehlt, die zweite zum selben Feld ist `PASS`: kein Eintrag für das Feld. `PTC-CT-36` mit einer Zeile `OMITTED`: kein Eintrag der Klasse, die andere Klasse bleibt; `PTC-CT-29` und `PTC-CT-30` ebenso ohne Angabe. `PTC-CT-04` mit `OMITTED` zum Seitenwechsel: Eintrag der Klasse | Leere Angabe gilt für alles; jeder fehlende Fall der Klasse hält jede Operation an; fehlende Zeile übergangen; `OMITTED` zählt bei `PTC-CT-36` nicht oder überall wie `FAIL` |
| NW-7 Vergleich | Unit am Testkit, `SPEC-682` Nr. 2 h) (6), und die Beispiel-Komposition in `make test` | Gleiche und schwächere Angabe bestehen. Je eigener Lauf scheitert: anderer Kontext, ein Eintrag mehr in `passed`, `closedWhenEmpty`, abweichende `retrySafety`, kürzere Grenze, Grenze statt keiner, stärkere `readAfterWrite`. Die Beispiel-Komposition vergleicht ihre geführte Angabe mit der aus dem Lauf des Fake-Connectors gebildeten | Je Angabe: nicht verglichen; die Komposition führt einen Fall, den der Lauf nicht besteht |

**Übergänge:** Bis slice-839 bleibt jeder Auftrag `PENDING`. Bis slice-675 ist jede Schutzmaßnahme und jeder Bedarf mit
`DISABLED` abgewiesen, bis slice-673 jede Übernahme, bis slice-666 jede Löschfreigabe. Wo ein Übergangsfall von der
Spezifikation abweicht, ist das zulässig, weil hier kein Zielsystem erreicht wird und danach G-1 bis G-4 jedes
ausschließen. Den genannten Slice nennt je Zeile die Zelle; er ersetzt den Fall.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Kennzeichen am Auftrag bis slice-695 | B, Übergangsfall ohne Kennung | Jeder gespeicherte und jeder an `OrderStore.create` übergebene Auftrag trägt `adoption` falsch. In slice-695 ersetzt EA-37 den Fall für Aufträge einer Übernahme | Spalte fehlt oder ist leer; `adoption` ist wahr |
| Beleg aufgeben bis slice-682 | B, Übergangsfall ohne Kennung | `releaseOwnership` mit und ohne `OWNERSHIP_RELEASE`: ohne Berechtigung `ACCESS_DENIED`, sonst `OPERATION_NOT_RELEASED`, je auditiert; Beleg und Aufträge unverändert | Aufruf angenommen; Audit-Ereignis fehlt |
| Anfangsgeheimnis bis slice-683 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Vorlage mit einer Klasse, deren Umsetzung `initialSecret` angibt; Vorlage, in der der Aufrufer `initialSecretClasses` füllt: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert. Bei jeder anderen Bindung ist die Liste leer | Klasse angenommen: `CREATE` erzeugt einen Wert, den die Freigabe nicht nannte; Liste des Aufrufers übernommen |
| Abwesenheit bestätigen bis slice-686 | B, Übergangsfall ohne Kennung | `confirmAbsence` ohne `ABSENCE_CONFIRM`: `ACCESS_DENIED`; mit ihr `OPERATION_NOT_RELEASED`, je auditiert; Ressource und Aufträge unverändert | Aufruf angenommen; Audit-Ereignis fehlt |
| Bindung ohne Klassen bis slice-687 | B, Übergangsfall ohne Kennung | Vorlage mit leeren `classes` und `scope.classes`: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert; jede gespeicherte Bindung trägt `connectorId` und `connectorVersion` | Vorlage angenommen; Bindung ohne Umsetzung wird `ACTIVE` |
| Zulassung bis slice-689 | B, Übergangsfall ohne Kennung | Je eigener Lauf: (1) Initialisierung mit einer `AdmissionBinding`; (2) mit einem `DeferredConnector` ohne sie: Sie scheitert mit `PORT_NOT_CONFIGURED` und `ConnectorAdmission`, kein `create`, kein Auftrag läuft. In slice-689 ersetzt ZU-1 den Lauf (1), ZU-21 übernimmt (2) unverändert. Sonst ist `lockId` an jedem Auftrag und Audit-Ereignis leer | Umsetzung angenommen und nie gefragt: Ein gesperrter Connector läuft; `DeferredConnector` angenommen und sofort erzeugt |
| Personenvergleich bis slice-694 | B, Übergangsfall ohne Kennung | Identitätsverwaltung eingebunden, zwei Principals derselben Identität: Freigabe durch den vorlegenden `FOUR_EYES_VIOLATION`, durch den anderen gelingt sie | Freigabe durch den vorlegenden Principal gelingt |
| Schutzmaßnahme und Deaktivieren bis slice-675 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Bedarf mit `protective = true`, Bedarf mit `DISABLED`, `absentEntries` bzw. `absentMembers` nicht leer: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert | je Angabe: angenommen und nicht beachtet |
| Restore bis slice-674 | B, Übergangsfall ohne Kennung | Je eigener Lauf: gebundene Umsetzung von `RestoreHold`, von `RestrictionLedger`, Initialisierung mit `RestoreNotice`: Sie scheitert mit `PORT_NOT_CONFIGURED`, kein Auftrag läuft. `ProvisioningRestorePort.release`: `OPERATION_NOT_RELEASED`, auditiert | je Lauf: angenommen; erweiternder Auftrag läuft nach dem Restore |
| Umfang und Konfiguration bis slice-663 | B, Übergangsfall ohne Kennung | Je eigener Lauf: anderer Umfang als ein Teil der Art `target`, `leftParts` nicht leer, `configurationDigest` gesetzt, Vorlage einer `ACTIVE`-Bindung: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert, eine geltende Bindung unverändert | je Angabe: angenommen |
| Werte je Versuch bis slice-669 | B, Übergangsfall ohne Kennung | Die Initialisierung mit einer gebundenen Umsetzung von `AttemptValues` scheitert mit `PORT_NOT_CONFIGURED`; kein Auftrag läuft | Umsetzung angenommen und nie gerufen |
| Pflichtangabe `fullyManaged` | B, `PRV-CT-211`, letzter Satz | Vorlage mit einer Klasse ohne die Angabe: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert. Der Fall bleibt nach slice-671 | Fehlende Angabe gilt als `false` |
| Überschneidung über Mandanten bis slice-667 | B, Übergangsfall ohne Kennung | Eine Bindung eines anderen Mandanten ist im selben Bereich `ACTIVE`: Die Freigabe gelingt, `checkBindings` meldet keine Überschneidung und nennt die andere nicht | Befund nennt die Bindung des anderen Mandanten; Freigabe abgewiesen |
| Fehlende Umsetzung bis slice-656 | B, Übergangsfall ohne Kennung | Initialisierung mit einer `ACTIVE`-Bindung ohne Umsetzung scheitert mit `PORT_NOT_CONFIGURED`; kein Auftrag läuft | Initialisierung übergeht die fehlende Umsetzung |
| Übernahme bis slice-673 | B, Übergangsfall ohne Kennung | `adopt`: `OPERATION_NOT_RELEASED`, auditiert, nichts gespeichert | Aufruf angenommen |
| Gründe und Felder des Deskriptors bis slice-678 | B, Übergangsfall ohne Kennung | (1) Deskriptor mit `reasonCodes` oder `readAfterWrite = BOUNDED`: `CONNECTOR_CONFIGURATION_INVALID` beim Start. (2) Vorlage mit einem Feld, das `fields` nicht nennt: Freigabe `CAPABILITY_MISSING` | (1) angenommen und nicht beachtet. (2) freigegeben |
| Löschfreigabe bis slice-666 | B, Übergangsfall ohne Kennung | Je eigener Lauf mit `RELEASE` und `KEEP`, je mit lebendem und ohne lebenden Bedarf: `OPERATION_NOT_RELEASED`, auditiert, nichts gespeichert. | je `decision`: angenommen |
| Nicht deklarierter Inhalt bis slice-671 | B, Übergangsfall ohne Kennung | Vorlage mit einer Klasse mit `fullyManaged = true`: `SCHEMA_VALIDATION_FAILED`, nichts gespeichert. In slice-671 ersetzt V-22 den Fall | `true` angenommen und nicht beachtet |
| Listen des Aufrufers bis slice-684 und slice-663 | B, Übergangsfall ohne Kennung | Der Aufrufer füllt je eigener Lauf `unprovenOperations` und `unguardedClasses`: Die gespeicherte Liste ist leer, auch ohne Nachweis für `CREATE` bzw. für `partsGuarded`; die Freigabe gelingt | je Liste: Angabe des Aufrufers übernommen |
| Kein Zielaufruf bis slice-839 | B und V, Übergangsfall ohne Kennung | Freigegebene Bindung und je ein fälliger einschränkender, erweiternder und neutraler Auftrag; Initialisierung, Neustart und Uhr um mehr als eine Lease vorgestellt: Jeder Auftrag bleibt `PENDING` mit unveränderten Zählern, auch nachdem der Test jede Arbeit aufgerufen hat, die die Komposition bindet. `BackgroundWork` führt `DOMAIN_PROVISIONING_ORDER` noch nicht, und die Bibliothek setzt `BackgroundWorkPort` nicht um (Träger V, `make port-signaturen-check` und Quelltext). `SecretProvider` und Fake-Connector zeichnen nichts auf. In slice-839 ersetzt „Schleife führt aus“ den Fall | Ein Auftrag verlässt `PENDING`; eine Session entsteht |

**Mehrere Einträge je Feld** (`SPEC-675` Nr. 1; [ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md)).
`fields` in Bedarf, Istzustand, Bestand und Schreibaufruf ist `Map<Text, Set<TypedValue>>`, ebenso `absentEntries`,
`sets` und `ContentState.fields`; so entsteht der Signaturstand. Die Ablage hält jeden Eintrag einzeln, in der Ordnung
nach `SPEC-675` Nr. 1. Die übrigen Teilfälle von `PRV-CT-225` tragen slice-839 (Zusammenführung, Leeren), slice-675
(Schutzmaßnahme), slice-671 (Istzustand), slice-658 (Löschen mit `absenceGrants`, `ports` unter der Sperre) und
slice-659 (Ablösung).

E-7 bis E-10 belegen, dass der Connector nennt, was leer unbeschränkt wirkt (`SPEC-678` Nr. 1 und Nr. 2;
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)). Den Abgleich mit der Bindung baut
slice-658; seine Zelle L-1 ersetzt E-10.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| E-1 Form | B, `PRV-CT-225`, Abgewiesen, ohne `absentEntries` | `SCHEMA_VALIDATION_FAILED`, nichts gespeichert | Leere Menge, zweiter Eintrag bei `EXCLUSIVE`, falscher Typ oder `UndeterminedValue` angenommen (je eine) |
| E-5 Ablage | B und P, `PRV-CT-225`, Ablage | Bedarf und Sollzustand unverändert nach Neustart | Gekürzt; Zahl gerundet |
| E-6 Connector | Connector-Vertrag am Fake-Connector, `PTC-CT-01`, mehrere Einträge | Wie im Fall | Ein Vorkommen bleibt; Menge über der Höchstzahl gekürzt; ausgefallene Seite ergibt kürzere Menge |
| E-7 Leer im Ziel | Connector-Vertrag am Fake-Connector, `PTC-CT-01`, leeres Feld und letztes Mitglied | `NOT_UNRESTRICTED` und das Ziel öffnet: Fall für diese Angabe nicht bestanden, der Nachweis des Lesens bleibt; `UNRESTRICTED` und `UNKNOWN` bestehen; „alle“ wird gelesen | Fake-Connector nennt `NOT_UNRESTRICTED` für ein öffnendes Feld bzw. öffnende Mitglieder; Wert für „alle“ weggelassen; „keine“ als Wert gemeldet |
| E-8 Pflichtangabe | V, Signaturstand | `whenEmpty` und `membersWhenEmpty` ohne Voreinstellung | Je Angabe: Voreinstellung ergänzt |
| E-9 Deskriptor | B, `PRV-CT-227`, „Deskriptor“ | `REMOVE_MEMBER` ohne `membersWhenEmpty` und umgekehrt: `CONNECTOR_CONFIGURATION_INVALID` | Angenommen (je eine) |
| E-10 Übergang bis slice-658 | B, Zusatz | Die Klasse kann die Wirkung des Entfernens noch nicht angeben; jedes Entfernen gilt als nicht öffnend. Nennt der Connector für ein Feld einer Klasse mit `UPDATE` oder für Mitglieder einer mit `REMOVE_MEMBER` `UNRESTRICTED` oder `UNKNOWN`: Vorlage `SCHEMA_VALIDATION_FAILED` | Vorlage angenommen; `UNKNOWN` angenommen |

**Schreibgrenze:** Hier entsteht keine `TargetSession`, und es gibt keine Stelle zum Binden einer Quelle. G-1 und G-3
kommen mit slice-839.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| G-2 | V, `make port-signaturen-check` und `make architecture-check` | Kein Port in `blf-api` und `blf-provisioning-api` nimmt je Bindung außer `iam` Zugangsdaten entgegen; keine Hauptquelle außerhalb von `blf-provisioning` baut eine `TargetSession` | Port nimmt eine `SecretRef` je Bindung an; Hauptquelle eines anderen Moduls baut eine `TargetSession` |
| G-4 | V, `make architecture-check` | Weder ein Modul unter `iam/` noch eine Hauptquelle der Referenzanwendung hat eine Projektkante auf `blf-provisioning` oder `blf-provisioning-api`; die Build-Form lässt sie dort allein am Quellsatz `durchstich` zu (Träger P) | Projektkante aus `open-iam-provisioning` oder der Referenzanwendung |

G-4 gilt bis slice-660; der Quellsatz `durchstich` bindet die Bibliothek allein für Träger P. G-2 gilt bis slice-657,
der sie durch die Prüfung der Zuordnung ersetzt.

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
| 674 Nr. 3/4 c), 675 Nr. 5, `PRV-CT-30/31` | Erneute Vorlage mit gültigem Revisionsstand, Zustimmung anderer Person und unveränderten Referenzen; bei unabhängiger Überlappungs- oder manueller Sperre Behebung nachgewiesen bzw. gesondert autorisiert, andernfalls Sperrgrund, Vorlage und Revision erhalten, korrekter Befund | Falsche Revision/Person/Referenz oder falscher Befund einer unabhängig geprüften Sperre |
| 678 Nr. 1, `PRV-CT-33` | Eindeutige Zuordnung, Startfehler bei Mehrdeutigkeit oder ungültiger Beschreibung | Fehlercode oder Zuordnungsbefund fehlt |
| 675 Nr. 3 a), `PRV-CT-34` | Gemeinsame Abgrenzung und Nachweis der Koordination, auch fachdomänenübergreifend | Bereichsbefund weicht von freigegebener Zuordnung ab |
| 678 Nr. 1/2, `PTC-CT-06/07` | Identität, Version und Nachweiszuordnung der Connector-Fälle vollständig | Versions-/Kontextangabe ist ungültig oder fehlt |

**Bindung im Bestand** (`SPEC-428` Nr. 1, `SPEC-675` Nr. 3 a)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Überschneidung im Befund | B, Zusatz nach `SPEC-428` Nr. 1 | `checkBindings` nennt bei `BINDING_OVERLAP` in `overlaps` jede überschneidende Bindung desselben Mandanten, auch die einer anderen Fachdomäne; bei jedem anderen Code ist die Liste leer. Die eines anderen Mandanten trägt slice-667 (O-16) | Allein Bindungen der eigenen Fachdomäne genannt; `overlaps` stets leer |
| Je `ACTIVE` | B, Zusatz nach `SPEC-675` Nr. 3 a) | `blf_prov_binding` hält fest, dass eine Bindung `ACTIVE` war, auch nach Sperre und erneuter Vorlage; eine nur vorgelegte trägt das Merkmal nicht. Die Wirkung für `iam` prüft slice-660 (U-12) | Erneute Vorlage löscht das Merkmal; Vorlage setzt es |

**Nicht lesbarer Auftrag** (`SPEC-674` Nr. 3), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md); NP-1 bis NP-4 trägt
slice-839, NP-7 und NP-8 slice-840:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NP-5 | B und P, Vertrag des `OrderStore` gegen `RecordOrderStore` | `claim` und `byResource` mit einer nicht lesbaren Zeile vor lesbaren, `limit` 1: Sie steht ohne `order` und ohne Lease im Ergebnis, und `claim` übernimmt die nächste lesbare. `held`: slice-674 | Zeile fehlt; Zeile zählt in `limit`; Lease gesetzt |

**Fälle der Bibliothek** (`SPEC-682` Nr. 1); die übrigen tragen slice-839 und slice-840:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| PRV-CT-12 Konflikt | B, `PRV-CT-12` | Zwei Bedarfe mit ungleichem Wert eines Felds mit `EXCLUSIVE`, eigener Lauf mit verschiedener `presence`: Konfliktsperre, kein Auftrag entsteht, `PROVISIONING_CONFLICT` genau einmal auditiert und gemeldet; nach der Änderung eines Bedarfs endet die Sperre, und ein Auftrag entsteht | Ein Wert gewinnt; Auftrag trotz Sperre; Meldung fehlt |
| PRV-CT-16 Kundenlogik | B, `PRV-CT-16` | Abbildung in der Vorlage und, eigener Lauf, Ableitung eines Bedarfs mit ausführbarem Code: `PROVISIONING_MAPPING_REJECTED`, nichts gespeichert | je Stelle: angenommen |
| PRV-CT-20 Überschneidung | B, `PRV-CT-20` | Zweite Bindung im selben Bereich, derselben und, eigener Lauf, einer anderen Fachdomäne desselben Mandanten: Freigabe `BINDING_OVERLAP`, die erste bleibt `ACTIVE`. Mandanten: slice-667; Ziel von `iam`: slice-660 (U-7) | Freigabe gelingt; allein Bindungen derselben Fachdomäne verglichen |

**Anlage ohne Wirkung auf Vorhandenes** (`SPEC-678` Nr. 1;
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Nur das genannte Mitglied | Connector-Vertrag am Fake-Connector, `PTC-CT-12` | Allein das genannte Mitglied ändert sich, wenn ein früheres fehlt und ein fremdes zusätzlich steht; mit `VERSION_TAG` wird bei einer Änderung zwischen Lesen und Schreiben nicht geschrieben oder neu gelesen | Gemerkte Liste geschrieben; trotz geändertem Stand geschrieben |
| Anlage neben einem Vorhandenen | Connector-Vertrag am Fake-Connector, `PTC-CT-22` | Je Klasse mit `CREATE`: Der Test legt nach dem letzten Lesen und vor der Wirkung ein Objekt mit demselben Schlüssel und anderem Inhalt an, ebenso bei einer Anlage, die nach verlorener Antwort wirkt. Es bleibt unverändert, auch in nicht geführten Feldern; `ALREADY_PRESENT` oder `RETRYABLE`, bei verlorener Antwort `UNKNOWN`. Vergibt das Ziel die Kennung selbst, nennt der Nachweis das als Grund | Liest und legt dann überschreibend an; meldet danach `APPLIED` |
| Art einer Anlage | B, Zusatz nach `SPEC-677` Nr. 1 b) | Klasse mit `presenceGrants = false`: Eine Anlage mit einem Wert eines Felds mit `grants` und, eigener Lauf, mit einem Mitglied bei `membersGrant` ist ein einziger Auftrag `EXTENDING`; ohne beides ist er `NEUTRAL`. Dass er mit einem `CREATE` läuft: slice-839 (E-2). Zurückhalten, `narrowToWide` und `ENABLE`: [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) (`PRV-CT-94`) | Art allein aus `presenceGrants`; Anlage in zwei Aufträge geteilt; jede Anlage gilt als erweiternd |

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
| Anlage bei `presenceGrants = false` | mit Wert eines Felds mit `grants` · mit Mitglied bei `membersGrant` · ohne beides |
| Umfang und Konfiguration | ein Teil der Art `target` ohne Prüfwert · alles andere abgewiesen bis slice-663 |
| Umsetzung des Connectors in der Instanz | freigegebene · andere Identität oder Version · fehlt |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED`; je schon einmal `ACTIVE` · nie |
| Komposition | ohne IAM (G-4) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`), erfüllt: Ein Reviewer hat die Übergangsfälle, E-1, E-5, E-9 und E-10, NW-1 und NW-5
bis NW-7 und die Aufteilung der Zellen auf slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734 und 716 gegen die
Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`. Berichte: erstes
[Plan-Review](../../../reviews/2027-01-01-slice-541-plan-review.md) mit Nachschau und [Plan-Review zur
Teilung](../../../reviews/2027-01-01-slice-541-839-840-plan-review.md); dessen Befunde F-1 bis F-4 stehen in §3.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Die Welle ist eröffnet. Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung (Entscheidung des
  Nutzers vom 2027-01-01); der Slice setzt nichts aus ihren offenen Lieferungen voraus. Dasselbe gilt für
  die Teile von 681 bis 716; die Teile ab 671 warten auf sie.
- [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md),
  [slice-661](../in-progress/slice-661-eigene-datensaetze-externer-module.md),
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
- Erfüllt: Der Ausgang einer nicht lesbaren Zeile eines fälligen Auftrags steht gegengelesen in der Spezifikation
  ([slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md)).
- Die Antwort zur Übergabe der Nachweise steht gegengelesen in der Spezifikation.
- Kein Slice in `in-progress/` ändert `.a-check.yml` oder den Signaturstand der Ports; das betrifft
  [slice-781](slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md),
  [slice-823](slice-823-regel-kennungen-im-befund-von-architecture-check.md) und
  [slice-828](slice-828-entscheidungs-schnittstellen-und-vertragstests-fuer-enforcement-points.md).
- Erfüllt: Der Nutzer hat den Bau dieses Slice am 2027-01-01 freigegeben; die Freigabe umfasst auch slice-839 und
  slice-840.

**Bindung nach außen:** in `done/`, bevor [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md)
beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Bindung und Bedarf gehen nicht in einem Review durch; die Naht
  liegt zwischen Vorlage und Freigabe einer Bindung und der Erfassung des Bedarfs. Verlangt der Bau eine Änderung, die
  jeder gebaute Connector umsetzen muss, trägt ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis zum Umzug bestehen zwei Zustandsmaschinen. Ein Fehler, den der Bau hier in der heutigen findet, wird an beiden
  Stellen behoben oder als Vermerk an slice-660 gegeben. — **Ausgang:** bei der Closure.
- Bis slice-839 entstehen Aufträge, die niemand ausführt. Eine Fachdomäne, die früher einbindet, sieht sie in `PENDING`;
  mit slice-839 laufen sie an. Die Anwenderdokumentation nennt es, und ein Release gibt es nicht. — **Ausgang:** bei der
  Closure.
- Die folgenden Teile lösen die Übergangsfälle aus §3 ab; bis dahin folgt die Bibliothek der Spezifikation nur mit
  ihnen. Die Folge ist durch G-1 bis G-4 und das fehlende Release verhindert. — **Ausgang:** bei der Closure.
- **Frage an den Architect, Übergabe der Nachweise:** Über welche Angabe erhält die Bibliothek die Nachweise, die
  `SPEC-678` Nr. 2 verlangt? — **Ausgang:** entfallen: `SPEC-678` Nr. 1 nennt `ConnectorBinding.proofs` mit
  `ConnectorProof`, Nr. 2 die Auswertung, `SPEC-682` Nr. 2 h) Bildung und Vergleich im Testkit; NW-1 bis NW-7 prüfen es.
  Kein Typ aus slice-824 ändert sich. Keine ADR: Modulgrenze, Kanten und Zuständigkeit der Komposition bleiben.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells`: Schlüssel und Sperren der neuen Tabellen brauchen Mandant,
  Ziel, Umfang und Version. — **Ausgang:** bei der Closure.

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
