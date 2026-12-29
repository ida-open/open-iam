# Slice slice-446: Abweichungen zwischen Fällen und Festlegungen von blf-testing entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Hauptcode und Double nach den Festlegungen wie die
übrigen Träger der Welle (etwa
[slice-444](../done/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-443` Nr. 7 · `SPEC-357` Nr. 2 · `SPEC-336` Nr. 4 · `SPEC-087` · `SPEC-236` Nr. 5 mit
der Zeile `PSEUDONYMIZATION_UNAVAILABLE` in `SPEC-120` und `SPEC-235` Nr. 4 · `SPEC-440` Nr. 6 i) · `SPEC-455` Nr. 7 ·
`SPEC-429` Nr. 11 und 14 b) · `SPEC-299` Nr. 2 c) und d) · `SPEC-450` Nr. 10 ·
`SPEC-388` Nr. 1 e) (2) mit `SPEC-424` Nr. 4 und `SPEC-315` Nr. 6 ·
`SPEC-454` Nr. 12 f) · `SPEC-304` Nr. 1 · `SPEC-386` Nr. 4 c) · `SPEC-081` · `SPEC-542` Anm. 10 · `SPEC-041` d).

**Verantwortlich:** Codex (slice-446)

**Autor:** Claude (Planner, Closure von
[slice-420](../done/wave-011-testabdeckung/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md); die Nummern
5 bis 8 aus der
Closure von
[slice-447](../done/wave-011-testabdeckung/slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md); die Nummer
9 aus
[slice-407](../done/wave-011-testabdeckung/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md); die
Nummer 10 aus der Closure von
[slice-153](../done/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)).
**Datum:** 2026-12-13; fortgeschrieben 2026-12-14, 2026-12-17, 2026-12-24 und 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Je Stelle aus der Liste unten steht die Festlegung bei der Nummer (slice-558 §3); der Slice gleicht Code,
Fälle und Tags an sie an: Der Fall prüft, was die festgelegte Stelle sagt. Die Stellen sind beim Review und der
Verifikation von slice-420 (Nr. 1 bis 4: Abweichungen 1 bis 3, V-5), von slice-447 (Nr. 5 bis 8: Abweichungen 1 bis 4
des Reviews, V-3), von slice-407 (Nr. 9) und von slice-153 (Nr. 10: §6, drittes Risiko) aufgefallen; dort bekam keine
eine Entscheidung, weil keiner dieser Slices die Spezifikation entscheidet.

1. **Altbestand mit `subjects` beim Löschen:** `ObjectPortDeletionReplayTest` „ein Altbestand mit Objekt-Subject wird
   auch bei unbekanntem Wertanteil entzogen“ legt ein `ObjectUpdate` mit leerer Wertemenge und einem Altbefehl mit
   `subjects=[id]` an und erwartet den Entzug des Digests.
   **Festgelegt** (slice-558 §3, F70, 2026-12-18) in `SPEC-443` Nr. 7: Maßgeblich ist `subjects` (`SPEC-440` Nr. 6
   e)). Das Löschen entzieht den Digest jeder Aufzeichnung des Mandanten, deren `subjects` das Objekt nennen, auch eines
   Altbestands ohne Wert des Objekts im Inhalt; eine Aufzeichnung eines anderen Mandanten mit derselben `objectId`
   behält ihren Digest. Der Fall prüft beide Mandanten.
2. **Quelltyp ohne Profil:** `OperatorBindingAdoptionTest` „unbekannte Quellprofile werden abgewiesen, bevor sie einen
   Wert belegen“ erwartet `OPERATOR_BINDING_INVALID` für eine Quellbindung mit unbekanntem `adapterType` (`ghost`).
   Den Fall der Connector-Kennung führt auch
   [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md)
   (Q1, Quellprofil unter der Kennung eines
   ausgelieferten Connectors); beide Entscheidungen fallen zusammen.
   **Festgelegt** (slice-558 §3, F46, 2026-12-18) in `SPEC-357` Nr. 2. Eine Quellbindung, deren
   `adapterType` weder `csv` noch `successfactors` ist und unter dem die Komposition kein Quellprofil übergibt, ist
   ungültig (`OPERATOR_BINDING_INVALID`); der Fall trägt den Tag. Q1: Ein Quellprofil unter der Kennung eines
   Connectors bleibt zulässig, weil eine Quellbindung nie einen Connector wählt.
3. **Schlüsselhistorie:** Die zwei Fälle in `TenantAllowlistCatalogTest` stehen in §3 unter „Fall → Ziel“.
   **Festgelegt** (slice-558, 2026-12-18) in `SPEC-336` Nr. 4. Jeder Lade- oder Aktivierungsaufruf liest den
   übernommenen Stand in eigener Transaktion, die Zahl der Lesungen ist offen. Die Fälle prüfen das Ergebnis und dass
   ein im Stand entfernter Schlüssel beim nächsten Aufruf wirkt, nicht die Zahl.
4. **Gewöhnliche Ausnahme des Adapters im Vertragsbericht:** `ContractReportTest` „ein Fall mit Ausnahme des Adapters
   ist FAIL mit dem Namen der Ausnahme“ trägt `@spec SPEC-087`.
   **Festgelegt** (slice-558 §3, F72, 2026-12-18) in `SPEC-087` und `SPEC-299` Nr. 2 d) (1): Nicht
   erreichbare Infrastruktur zeigen allein `TransactionFailed` mit `UNAVAILABLE` oder `OUTCOME_UNKNOWN`, eine Ausnahme
   aus Fabrik oder Mittel des Aufrufers, das Ende einer Frist und die Probe der Testinstanz an (`ERROR`, die Probe auch
   statt `PASS`). Die Probe ist `ContractEnvironment.reachable()` am Aufbau; das Testkit ruft sie vor und nach dem Fall,
   ein Fall hebt einen selbst hergestellten Ausfall vor seinem Ende auf. Jede andere `Exception` des Adapters, die das
   Orakel nicht erwartet, ist `FAIL`, und das Detail nennt einfachen Klassennamen und Meldung.
   Das gilt auch für `IOException`. Ein `FAIL` bleibt `FAIL`, wenn die Probe danach `false` liefert;
   das Detail nennt dann die Testinstanz. Die Integrationsaufbauten dieses Repos mit einer Testinstanz außer der
   Datenbank setzen die Probe um.
5. **Ungebundener Tresor beim Löschen:** `ObjectPortMutationBoundaryTest` „eine historische Tokenreferenz braucht beim
   Löschen einen gebundenen Tresor“ löscht ein Objekt, dessen frühere Version ein Token trägt, ohne gebundenen Tresor
   und erwartet `PSEUDONYMIZATION_UNAVAILABLE` bei unveränderter Historie.
   **Festgelegt** (slice-558, 2026-12-18) in `SPEC-236` Nr. 5. Ein ungebundener Tresor, wo die Operation
   einen braucht, ist ein fehlgeschlagener Aufruf: `PSEUDONYMIZATION_UNAVAILABLE`, Historie unverändert. Der Fall trägt
   den Tag `SPEC-236`.
   Dieselbe Stelle `SPEC-236` Nr. 5 entscheidet
   [slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md)
   (Nr. 2 und Nr. 13,
   Tresor in den Objektpfaden der Engine); beide Entscheidungen fallen zusammen.
6. **Pflichtteilnehmer und Löschung:** `ObjectPortMutationBoundaryTest` „pflichtiger Modulteilnehmer lässt die
   Objektlöschung bis zur Löschanbindung offen“ erwartet für einen Typ mit `participantRequired`
   `POLICY_UNAVAILABLE` beim Löschen, bis die Markierung fehlt.
   **Festgelegt** (slice-558 §3, F47, 2026-12-18) in `SPEC-440` Nr. 6 i). Die Markierung weist
   keine Löschung ab; das Modul des Typs führt vor der Prüfung der Referenzen die Folgen nach `SPEC-125` h) und i) aus,
   über `MutationParticipant.removing` (`SPEC-341` Nr. 1 c), `SPEC-440` Nr. 5 g)); Handelnde, Audit und Rückfluss in die
   Prüfung auf eigene Vorteile legt
   [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) fest (`SPEC-440` Nr. 6 i)
   (1) bis (6)); beim Anwenden des Löschprotokolls läuft `removing` nicht (`SPEC-125` g) (1)). Der Fall bleibt, bis der
   Bau-Slice der Zeile `wave-005-iam` `removing` einführt; so lange hält die Object-Komponente die Löschung eines
   teilnehmerpflichtigen Typs auf. Sein KDoc sagt: „Zwischenstand: Ohne `removing` hält der Objektport die Löschung an;
   die Markierung allein weist nach SPEC-440 Nr. 6 i) keine Löschung ab.“ Der Bau-Slice entfernt Sperre und Fall
   zusammen; das ist [slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) (LO-3).
7. **Aufrufer nach dem vollen Puffer:** `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer
   des Testdoubles mehr“ trägt `SPEC-299` Nr. 2 c) und `SPEC-455` Nr. 7.
   Denselben Fall macht
   [slice-414](../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md)
   unter Last stabil, ohne die Zusicherung zu
   ändern; die Entscheidung gilt für den Fall in der Form nach slice-414.
   **Festgelegt** (slice-558 §3, F73, 2026-12-18) in `SPEC-455` Nr. 7: „Keine Blockade“ heißt, kein Aufrufer
   des Ports wartet auf Empfänger oder Puffer, auch nicht nach dem Ende des Falls.
8. **Teil-Vermerk des Doubles:** `EngineContractsTest` „ohne Mittel fuehrt der Bericht MSG-CT-15 als nicht ausfuehrbar
   und gegen das Double keinen Teil-Vermerk“ trägt `SPEC-429` Nr. 11 i) („nicht ausführbar, gilt im Bericht nicht als
   bestanden“) und `SPEC-299` Nr. 2 c) für den Teilvermerk.
   **Festgelegt** (slice-558 §3, F74, 2026-12-18) in `SPEC-299` Nr. 2 c): `teil` steht allein in den zwei
   genannten Bedingungen; ein Fall, der seine ganze Zeile prüft, und ein nicht ausführbarer Fall führen keines.
   Ein teilweise geprüfter Fall nennt auch bei einem Vertragsbruch den ausgelassenen Teil.
9. **Ende der Vormerkung in `planned`:** `AccessSourcesContractTest` (`open-iam-access`) prüft die
   Vormerkungsquelle zu einem übergebenen Zeitpunkt. `PRS-CT-01` prüft Zustand und Ende im selben Mandanten.
   **Festgelegt** (slice-558 §3, F48, 2026-12-18) in `SPEC-388` Nr. 1 e) (2). `planned` nimmt `at`; es rufen allein
   die Prüfung auf eigene Vorteile mit `RightsChange.at` (`SPEC-386` Nr. 4 c)) und die Prüfung eigener Vorteile in
   Zielen mit dem Prüfzeitpunkt, den `DerivedEffectGuard.check` einmal je Aufruf aus `Clock` liest (`SPEC-404` Nr. 3
   a)). Eine Entscheidung liest keinen vorgemerkten Zugriff
   ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b)). Ein vorgemerkter Zugriff mit `validTo`
   ≤ `at` trägt nicht bei. `PRS-CT-01` führt die Grenze `validTo` gleich `at`; `RecordPlannedAccess.planned` nutzt den
   übergebenen Zeitpunkt für den Vergleich.
10. **Mittel des Aufrufers der Fälle von `ProcessExecution`:** `ProcessExecutionContract.kt` (`blf-testing`,
    `src/main`) verlangt vom Aufrufer `ProcessEngineFixture` mit `restart()` (`PRC-CT-04`, Neustart von Engine und
    Worker) und `setReachable(Boolean)` (`PRC-CT-06`, Engine nicht erreichbar).
    Register: `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation`.
    **Festgelegt** (slice-558 §3, F75, 2026-12-18) in dem neuen `SPEC-454` Nr. 12 f): Der Einstieg der Fälle
    verlangt `ProcessEngineFixture` mit `restart()` und `setReachable(erreichbar)`; ohne sie lässt er sich nicht rufen,
    die Signatur bleibt. Wirft ein Mittel, ist der Fall `ERROR` (nicht ausführbar, `SPEC-081`).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle über die hinaus, die die Festlegung je Nummer nennt — bei Nr. 3
  prüfen die Fälle das Ergebnis, nicht die Zahl der Lesungen.
- Kein Handelnder und keine Zeichenprüfung der Freigeberschlüssel —
  [slice-782](../done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md), geschnitten am
  2026-12-25 nach dem
  [Planreview](../../../reviews/2026-12-25-slice-446-plan-review.md) (F-1).
- Keine Änderung der Spezifikation — die Festlegungen stehen je Nummer bei der Nummer (slice-558).
- Kein Code für `MutationParticipant.removing` (Nr. 6) — er gehört zum Bau-Slice der Zeile `wave-005-iam`, der das
  Löschen einer Identität über ihr IAM-Modul baut; hier ändert sich allein das KDoc des Falls.
- Kein Aufrufer `DerivedEffectGuard` von `planned` (Nr. 9) — ihn baut
  [slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md)
  mit der Signatur aus diesem
  Slice.
- Über Nr. 9 hinaus keine Fälle anderer Module und keine Fälle ohne Tag aus dem Bestand von `blf-testing` — die trägt
  [slice-447](../done/wave-011-testabdeckung/slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md).
- Keine Änderung der Fragen von slice-412 über Nr. 2 hinaus (Q2, Reaktivierung des Mandanten) — der Slice entscheidet
  allein den Fall des unbekannten `adapterType`.
- Keine Änderung des Lastenhefts — keine dieser Reaktionen steht dort; ein Widerspruch wäre ein Change Request.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: Je Nummer 1 bis 10 steht eine Festlegung bei der Nummer (slice-558); wo die
  Spezifikation die Reaktion nennt, steht sie in `spec/specification.md` (`SPEC-443`, `SPEC-357`, `SPEC-336`,
  `SPEC-087`, `SPEC-236`, `SPEC-120`, `SPEC-235`, `SPEC-440`, `SPEC-455`, `SPEC-429`, `SPEC-299`, `SPEC-388`,
  `SPEC-454`), ohne ADR und Slice im Text.
- [x] Angleichung: Hauptcode und Fälle stimmen mit der Festlegung je Nummer überein; je Nummer trägt der Fall den Tag
      der geprüften Stelle. Nr. 6 hält den in §1 beschriebenen Zwischenstand im KDoc. Eine Mutation je geänderter
      Reaktion wird in einem eigenen Arbeitsbaum rot gesehen.
- [x] Nr. 9 ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle
  E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit.
- [x] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | keine | die Festlegungen stehen dort (slice-558) |
| `blf/testing/blf-testing/src/test/` (`ObjectPortDeletionReplayTest`, `OperatorBindingAdoptionTest`, `TenantAllowlistCatalogTest`, `ContractReportTest`, `ObjectPortMutationBoundaryTest`, `EngineContractsTest`) | update | die Fälle der Nummern 1 bis 8 und 10, ihre KDocs und Tags |
| `blf/core/blf-security/src/main/`, `blf/core/blf-engine/src/main/` | read | Nr. 1, 2 und 5 bestätigen das Ist (F70, F46, `SPEC-236` Nr. 5); ein roter Fall ist eine Planänderung |
| `blf/testing/blf-testing/src/testFixtures/` (Doubles, `MemoryAccessSources`) | update | Nr. 4 Brokerprobe, Nr. 9 `planned` mit `at` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProcessExecutionContract.kt` | update | Nr. 10: KDoc von `ProcessEngineFixture` nennt Pflicht und Wirkung der Mittel nach `SPEC-454` Nr. 12 f); die Signatur bleibt |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AccessSources.kt`, `tools/repo/ports/signaturstand.txt` | update | Nr. 9: `planned` nimmt `at` (`SPEC-388` Nr. 1 e) (2)); Signaturstand mit `make port-signaturen-schreiben` |
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard`) | update | Nr. 9: ruft `planned` mit `RightsChange.at` (`SPEC-386` Nr. 4 c)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PlannedRelationSourceContract.kt` | update | Nr. 9: `PRS-CT-01` mit `validTo` gleich `at` (nicht geliefert) und nach `at` (geliefert) |
| `iam/application/open-iam-access/src/test/` (`AccessSourcesContractTest`), `iam/application/open-iam-access/src/main/` (`RecordPlannedAccess`) | update | Nr. 9: `RecordPlannedAccess` mit `at`, der Fall der Quelle mit Tag `SPEC-388` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractCases.kt` (`runCases`, neu `ContractEnvironment`), Integrationsaufbauten mit eigener Testinstanz außer der Datenbank | update | Nr. 4: Probe der Testinstanz vor und nach dem Fall, das Kriterium `IOException` entfällt (slice-558 §3, F72) |
| `GuardFixture.kt`, `UnknownCausesGuardTest.kt`, `ModelRightsGuardWorld.kt`, `PendingValueRightsTest.kt`, `AccessReadDurchstichTest.kt` | update | Nr. 9: Umsetzungen und Aufrufer von `planned` mit `at` |
| `PseudonymKeyContract.kt` | update | Nr. 4: nutzt dieselbe Einstufung; ein vom Fall erwarteter Ausfall bleibt erwartet |
| `ProvisioningTargetContract.kt`, `IdentitySourceContract.kt`, `KeycloakZiel.kt`, `MessagingContract.kt`, `MessagingFixtures.kt`, `MemoryBroker.kt` | update | Nr. 4: Probe der Testinstanz und Abgrenzung von Fehlern der Mittel |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |
| `referenzanwendung/` (`Basiskomposition.kt`) | update | Bei Nr. 9 entfällt die Uhr am Konstruktor von `RecordPlannedAccess`. Vor dem Review läuft zusätzlich `make e2e-embedded`. |
| `ContractReport.kt`, Aufbauten und Ausfallfälle von Schlüssel-, Tresor-, Rollen-, Archiv-, Prozess- und Observability-Ports | update | Nr. 4 und 8, Ausfall vor Nachprobe aufheben, Fehler des Aufbaus trennen, `ERROR` ohne `teil` |
| `docs/user/eigenen-adapter-schreiben.md`, `harness/README.md`, `harness/sensors/` | update | Öffentliche Verträge und Läufe nachziehen |

**Nacharbeit zum [Review](../../../reviews/2026-12-29-slice-446.md) vom 2026-12-29.** Für Nr. 4 und 8 prüfen die
Fälle auch den abweichenden Adapter und die gestörte Testinstanz. Die Signaturen bleiben gleich.

| Befund und Dateien | Erwartung im Unit-Test | Rote Mutation |
|---|---|---|
| F-1 · `ObservabilityContract.kt`, `EngineContractsTest.kt` | `SPEC-087`, `SPEC-455` Nr. 7 · Export im Fall und im Hintergrund sowie Kontextmittel ergeben bei Ausnahme `ERROR`, der Fehler im Adapterblock ergibt `FAIL` | Export oder Kontextmittel ungeschützt, Exportfehler zum Orakelbruch machen, Block als Mittel einstufen |
| F-2 · `ProvisioningTargetContract.kt`, `MemoryProvisioningTarget.kt`, `ProvisioningTargetCapabilityTest.kt` | `SPEC-299` Nr. 2 d) (1) · Ziel nach `TGT-CT-01` wieder lesbar, auch nach Orakelbruch | Lesefehler bestehen lassen |
| F-2 · `MessagingContract.kt`, `MemoryBroker.kt`, `EngineContractsTest.kt` | `SPEC-299` Nr. 2 d) (1), `SPEC-429` Nr. 11 · vor der Nachprobe laufen die angehaltenen Knoten und Verbraucher, die Ziele sind lesbar und wiederhergestellt. Der dauerhaft entfernte Knoten bleibt entfernt. | Knoten, Verbraucher, Leserecht oder Ziel nicht wiederherstellen |
| F-3 · `ContractCases.kt`, `EngineContractsTest.kt` | `SPEC-299` Nr. 2 c), `SPEC-429` Nr. 14 b) · bei fehlerhafter Annahme von `REQUIRED` ist `MSG-CT-10` ein `FAIL` mit dynamischem Teilvermerk | dynamischen Vermerk auf bestandene Fälle beschränken |

**Nacharbeit zur [Nachschau](../../../reviews/2026-12-29-slice-446-nachschau.md) F-2.** Wirft das Mittel nach der
Zustandsänderung, meldet der Fall `ERROR` mit der Ursache (`SPEC-087`). `duringOutage` in `ContractCases.kt` schützt
bereits den Aufruf des Mittels. Auch `refusesPublish` in `MessagingContract.kt` nutzt diesen Ablauf.
`EngineContractsTest.kt` prüft die Wiederherstellung vor der Nachprobe (`SPEC-299` Nr. 2 d) (1)).

| Störung mit anschließender Ausnahme | Erwartung an die Nachprobe | Rote Mutation |
|---|---|---|
| `MSG-CT-02` · Speicher voll | Speicher frei | Speicher vor dem geschützten Block sperren |
| `MSG-CT-02`, `MSG-CT-12` · Broker unerreichbar | Broker erreichbar | Verbindung vor dem Block trennen |
| `MSG-CT-06`, `MSG-CT-07`, `MSG-CT-14` · Verbraucher angehalten | Verbraucher laufen | Verbraucher vor dem Block anhalten |
| `MSG-CT-10` · Leserecht entzogen | Ziele lesbar | Leserecht vor dem Block entziehen |
| `MSG-CT-13` · zweiter Knoten angehalten | Beide angehaltenen Knoten laufen | Knoten vor dem Block anhalten |

**Nacharbeit zur [Verifikation](../../../reviews/2026-12-29-slice-446-verifikation.md) V-1.** Nr. 4 und 8 prüfen
die Einstufung am öffentlichen Einstieg der betroffenen Kataloge. Nach `SPEC-087` erhält eine unerwartete
Adapterausnahme `FAIL` mit Klasse und Meldung. Eine gescheiterte Transaktion mit `UNAVAILABLE` oder
`OUTCOME_UNKNOWN` und ein Fehler des Mittels ergeben `ERROR` ohne Teilvermerk (`SPEC-299` Nr. 2 c)).
Die Unit-Fälle in `EngineContractsTest.kt` und `AdapterFailureTest.kt` laufen zur Gegenprobe mit den bisherigen
Verträgen im getrennten Arbeitsbaum. `MemoryContracts.kt` lässt die Kontrolle des Schreibzählers ersetzen.

| Vertrag und Fall | Erwartung | Rote Mutation |
|---|---|---|
| `MessagingContract.kt` · `MSG-CT-10`, `-12`, `-13`, `-14` | `verify` mit unerwarteter Ausnahme ergibt das Urteil nach Nr. 4. Bei `FAIL` behält `-10` den Teilvermerk. | Ausnahme als fehlendes Ergebnis melden |
| `MessagingContract.kt` · `MSG-CT-02`, `-13` | Gewöhnlicher Laufzeitfehler bei `publish` erfüllt das Orakel. Andere Ausnahmen und Ausfälle der Transaktion erreichen den Bericht. | Nur den Typ `RuntimeException` prüfen |
| `ObservabilityContract.kt` · `OBS-CT-04` | Der Bericht unterscheidet beim zweiten Abmelden den Fehler des Adapters von einer gestörten Transaktion. | Nur den Erfolg der Abmeldung prüfen |
| `IdentitySourceContract.kt`, `IamCaseHelpers.kt` · `SRC-CT-02`, `-03`, `-04` | Die leere Grundmenge und das gestörte Lesen verlangen den fachlichen Code. Bei `fieldKeys` bleibt ein Fehler des ersten Aufrufs sichtbar. | Transaktionsfehler als falschen Code oder instabile Schlüssel melden |
| `ProvisioningTargetContract.kt` · `TGT-CT-06` | Verlust der Antwort erlaubt die Wiederholung. Fehler beim Lesen des Schreibzählers und Transaktionsausfälle ergeben `ERROR`. | Jede Ausnahme als verlorene Antwort behandeln |

**Bestandsabgleich vor Code.** `AccessSourcesContractDurchstichTest` führt den Katalog der Verantwortungsquelle.
Der einzige direkte Durchstich von `planned` ist in `AccessReadDurchstichTest`. `MessagingContract.run` wird im
Bestand mit `MemoryBroker` aufgerufen. Die Integration mit realem Ziel läuft über `KeycloakZiel`.
Die Testdaten von `PlannedAccess.reserve` unterscheiden die beiden festen Beziehungsarten des Katalogs.
Die eine endet am Prüfzeitpunkt und die andere danach. Der Fall in A prüft beide mit demselben Aufruf.
Die Reihenfolge der Einrichtung spielt keine Rolle. Die Fixture behält ihre Signatur.

| Testdatei | Methoden vor Code | Kennungen im Bestand | Erwartung im betroffenen Fall |
|---|---:|---|---|
| ObjectPortDeletionReplayTest | 3 | SPEC-441, SPEC-443 | SPEC-443 Nr. 7 |
| OperatorBindingAdoptionTest | 3 | SPEC-357 | SPEC-357 Nr. 2 |
| TenantAllowlistCatalogTest | 10 | SPEC-041, SPEC-336 | SPEC-336 Nr. 4, SPEC-041 |
| ContractReportTest | 9 | SPEC-081, SPEC-087 | SPEC-087, SPEC-299 Nr. 2 c) und d) |
| ObjectPortMutationBoundaryTest | 21 | SPEC-125, SPEC-235, SPEC-341, SPEC-386, SPEC-388, SPEC-440, SPEC-441, SPEC-443 | SPEC-236 Nr. 5, Zwischenstand Nr. 6 ohne Tag der endgültigen Regel |
| EngineContractsTest | 9 | SPEC-081, SPEC-299, SPEC-429, SPEC-454, SPEC-455 | zusätzlich SPEC-087, Nr. 10 mit SPEC-454 Nr. 12 f) |
| AccessSourcesContractTest | 14 | SPEC-304, SPEC-314, SPEC-388 | SPEC-388 Nr. 1 e) (2) |
| AccessReadDurchstichTest | 3 | SPEC-315, SPEC-388 | SPEC-388 Nr. 1 e) (2) |
| UnknownCausesGuardTest | 15 | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), SPEC-386, SPEC-388, SPEC-392 | Prüfzeitpunkt nach SPEC-388 Nr. 1 e) (2) |

**Benannt statt gebaut.** Die Tabelle prüft aus dem Löschumfang den Digest und die historische Tokenreferenz,
aus den Unterschriften die Zulassung beim nächsten Aufruf und die Integrität beim Laden, aus dem eigenen Adapter
die Fehlersemantik und aus der Prüfung eigener Vorteile den Beitrag einer Vormerkung. Die übrigen Boundary- und
Negative-Kriterien der Anforderungen im Bezug sind hier ungehalten, darunter die fachlichen Löschfolgen (Nr. 6),
Brokerbetrieb und Provisionierung, Freigabe und Audit, Release-Freigabe, Rückführung und weitere Rechtewirkungen.
Die Angleichung in §2 gilt für die in §1 abgegrenzten Reaktionen. Nr. 6 belegt den Zwischenstand.
Gelesen wurden auch `OperatorBindingOperationsTest` (Aufbau mit Profil unter `keycloak`), die F46 bis F48,
F70 und F72 bis F75 aus slice-558 §3 und das Planreview. Die Fälle zu `removing` und `DerivedEffectGuard`
bleiben bei den in §1 benannten Trägern.

### Satz, Teststufe und rote Mutation

| Nr. und Zusage | Teststufe und Fall | Rote Mutation |
|---|---|---|
| 1 · Entzug nach `subjects` im Mandanten | Unit · Altbestand ohne Wert und dieselbe Kennung im zweiten Mandanten | Inhalt durchsuchen oder Mandantenfilter entfernen |
| 2 · Quellbindung braucht ein passendes Profil | Unit · `ghost` ohne Profil und Connector-Kennung mit Profil | Profilprüfung entfernen |
| 3 · Ein neuer Aufruf nutzt den aktuellen Stand, jede Unterschrift ihre Version | Unit · beide Ziele der folgenden Tabelle | Stand wiederverwenden oder beide Unterschriften gegen die erste Liste prüfen |
| 4 · Ausfall, Adapterfehler und Probe vor und nach dem Fall | Unit · sechs Berichtsfälle aus slice-558 §3 F72, Integration · Keycloak, Unit · Broker, Fälle zu Vorprobe, Nachprobe und Vertragsbruch getrennt | fünf Mutationen aus F72 |
| 5 · Historisches Token ohne Tresor sperrt das Löschen, die Historie bleibt | Unit · Löschung ohne gebundenen Tresor | historische Tokenreferenz überspringen |
| 6 · Sperre bis zur Anbindung von `removing` | Unit · teilnehmerpflichtiger Typ | Sperre entfernen |
| 7 · Kein wartender Aufrufer nach Fallende | Unit · voller Puffer | bei vollem Puffer warten |
| 8 · Ganze Zeile und nicht ausführbarer Fall ohne `teil` | Unit · Bericht des Doubles | `teil` bei `ERROR` setzen |
| 9 · Prüfzeitpunkt und Grenze des vorgemerkten Zugriffs | Unit · Guard, Quelle und `PRS-CT-01`, E2E · Durchstiche aus der Dateitabelle | Zeitvergleich entfernen, bei Gleichheit liefern, Prüfzeit verändern, Vormerkung zur bestehenden Beziehung zählen |
| 10 · Pflichtmittel der Engine, Ausnahme eines Mittels ergibt `ERROR` | Unit · `PRC-CT-04` und `PRC-CT-06` mit werfenden Mitteln | Ausnahme als `FAIL` werten |

Die Fitness Function von [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) prüft
die Form und Mutationen am Werkzeug mit `make spec-abdeckung-selbsttest`, den Bestand mit `make spec-abdeckung`.
Das Review hält jeden Tag gegen den Fall. Die Gate- und Closure-Belege aus §2 nennen Lauf und Ergebnis in §7.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `TenantAllowlistCatalogTest` „warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder Folgeaufruf liest neu“ | `TenantAllowlistCatalogTest` „ein entfernter Schluessel wirkt bei der naechsten Aktivierung, ein aktiver Stand laedt weiter“ | Ziel hält alles |
| `TenantAllowlistCatalogTest` „verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen ab“ | `TenantAllowlistCatalogTest` „verschiedene historische Versionen gelten je fuer ihre Unterschrift“ | Ziel hält alles |

Beide Ziele prüfen weiter, dass eine verfälschte Signaturzeit `RULE_PACKAGE_INTEGRITY_FAILED` ergibt. Rote Mutationen:
Die Aktivierung nutzt den Stand, den ein früherer Aufruf gelesen hat; die zweite Unterschrift wird gegen die Liste der
ersten geprüft.

Zu Nr. 4 gelten die sechs Fälle und fünf Mutationen aus slice-558 §3, Zeile F72.

- Vor dem Code: Die Festlegung je Nummer ist die Erwartung; wo slice-558 §3 eine rote Mutation nennt (F46 bis F48,
  F70, F72 bis F75), sieht der Lauf sie in einem eigenen Arbeitsbaum rot.
- **Planänderung 2026-12-19** (Planner): Die Festlegungen aus slice-558 sind je Nummer eingearbeitet; die Lesarten
  bei Aufnahme und die bedingten Zeilen in §3 entfallen, §3 nennt die Änderung je Nummer. Nr. 9 ändert die Signatur
  von `planned` in `blf-api`; den zweiten Aufrufer baut slice-523.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md) (erfüllt am 2026-12-22) und
[slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md) liegen in `done/`; beide
ändern die Doubles und Verträge in `blf-testing`, die auch
dieser Slice ändert.

[slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
ist
kein Vorgänger; beide haben keine gemeinsame Datei. Dazu:
[slice-420](../done/wave-011-testabdeckung/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md) liegt in
`done/` und ist auf `main` gemergt (die KDocs des Ist stehen dort);
[slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md)
liegt nicht in `in-progress/`, oder beide
Entscheidungen zu `SPEC-357` Nr. 2 fallen zusammen; kein Slice in `in-progress/` ändert die sechs Testdateien aus §3,
insbesondere [slice-414](../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md)
`EngineContractsTest` (Ort: die Pläne in `in-progress/`).

[slice-782](../done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md) ist unabhängig und kann
daneben laufen:
keine gemeinsame Quelldatei. Das [Planreview](../../../reviews/2026-12-25-slice-446-plan-review.md) ist eingearbeitet;
der Nutzer hat den Bau nach Angabe des Koordinators am 2026-12-25 freigegeben, sobald ein Platz für den Lauf frei ist.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung der Schnittstelle eines Moduls über die Signatur von
  `planned` (Nr. 9) und `ContractEnvironment` (Nr. 4) hinaus nach sich; dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht einer Festlegung so, dass sie eine Änderung des Lastenhefts
  verlangt (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der zehn Nummern hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- **Nr. 9, veraltete Stempel nach dem Wechsel von `planned` — entfallen.** Die Testläufe auf beiden JDKs
  erfassten den geänderten Klassenpfad von `blf-api`, `blf-policy` und `open-iam-access`. Der Vergleich mit
  den Eingängen des gemeinsamen Stands und `make stempel-check` bestätigen die Stempel aus §7.
- **Nr. 1, 4, 7 bis 10, veraltete Stempel der Nutzer von `blf-testing` — entfallen.** Nach der Änderung
  liefen beide Testkits sowie die Integrationen von Archiv, Persistenz und Keycloak. Auch die beiden
  Generatorstempel sind gültig.
- **Nr. 5, widersprechende Tresorregeln — entfallen.** `SPEC-236` Nr. 5 und 8 gilt auch für
  [slice-569](../open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md).
  Eine historische Tokenreferenz ohne gebundenen Tresor stoppt die Löschung. Beide Versionen bleiben erhalten.
- **Nr. 2, widersprechende Regeln für die Quellbindung — entfallen.** Für Q1 von
  [slice-412](../open/slice-412-offene-fragen-der-betreiberbindung-entscheiden.md)
  gilt dieselbe Festlegung aus `SPEC-357` Nr. 2. Ein Quellprofil darf eine Connector-Kennung tragen.
  Für den unbekannten Typ `ghost` fehlt ein Profil, daher scheitert die Bindung.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Was funktioniert hat.** `ContractCases.kt` prüft in `observe` die Erreichbarkeit vor dem Fall und vor dem
Schließen. Eine negative Nachprobe ergänzt die Diagnose eines Vertragsbruchs. War der Fall erfolgreich,
ergibt die fehlgeschlagene Probe `ERROR`. Bei `FAIL` bleibt ein dynamischer Teilvermerk erhalten, bei
`ERROR` entfällt er. Die [Anleitung](../../../user/eigenen-adapter-schreiben.md) erläutert, wie der
Adapterentwickler den Fehler am Adapter von einer Störung des Aufbaus unterscheidet.

`ModelRightsChangeGuard` übergibt `RightsChange.at` an `planned`. In `RecordPlannedAccess.kt` endet eine
Vormerkung mit `valid_to` genau an dieser Grenze. In `PRS-CT-01` bleibt von zwei Vormerkungen am ersten Ende
nur die eine Sekunde länger gültige übrig. Eine zweite Uhr in der Basiskomposition entfällt.

**Was anders lief.** Das [Review](../../../reviews/2026-12-29-slice-446.md) fand Fehler bei Export und
Kontextmittel, bei der Wiederherstellung vor der Nachprobe und beim Teilvermerk. Die
[Nachschau](../../../reviews/2026-12-29-slice-446-nachschau.md) zeigte, dass ein Mittel zuerst den Broker
abschalten und dann werfen kann. `duringOutage` schützt deswegen schon das Abschalten. Die
[Verifikation](../../../reviews/2026-12-29-slice-446-verifikation.md) bestätigt F-1 bis F-3. Sie fand
außerdem in vier Katalogen abgefangene Ausnahmen. So konnte ein Transaktionsausfall bei `publish` den
erwarteten Versandfehler vortäuschen. Die [Nachverifikation](../../../reviews/2026-12-29-slice-446-nachverifikation.md)
schließt V-1 für diese Kataloge.

**Lerneintrag, ergänzte Fälle in `make test`.** Ein Gegenfall am gemeinsamen Bericht erreicht die Fangstelle
im Katalog nicht. `EngineContractsTest` und `AdapterFailureTest` lösen die Fehler über die öffentlichen
Kataloge aus. Vor der Korrektur scheiterten auf JDK 21 und 25 je drei Methoden in jeder Klasse. Jetzt
unterscheiden sie am Bericht den erwarteten Fehler, die unerwartete Adapterausnahme mit Klasse und Meldung
und den Ausfall der Transaktion. Die Gegenproben zu F-2 prüfen zusätzlich den Zustand bei der Nachprobe.

**Validierung.** Der Validator verglich die Anleitung mit den Ergebnissen zu `MSG-CT-10`, `TGT-CT-06` und
`PRS-CT-01` sowie den Gegenproben. Entwickler können anhand des Berichts den Adapter korrigieren oder
die Ausführbarkeit wiederherstellen und erneut prüfen. Ein Bau zweier eigener Adapter durch Dritte allein
anhand der Anleitung steht als Abnahme von
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) aus.

**Register.** Je ein Beleg für die
[Ausnahmezuordnung](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/evidence/slice-446.md),
[Wiederholung von F-2](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-446.md)
und die [Laufdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-446.md)
ergänzt die vorhandene Klasse. Neu erfasst sind die
[aktive Störung vor der Nachprobe](../observations/BEO-ALL/ausfall-bleibt-bis-zur-nachprobe/evidence/slice-446.md)
und der [verlorene Teilvermerk](../observations/BEO-ALL/teilvermerk-fehlt-bei-vertragsbruch/evidence/slice-446.md).
Die [Wellen-Closure](../wave-004-kern.md) prüft T3 aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut.

**Folge-Slices.** Bei Nr. 6 bleibt die Sperre ein Zwischenstand.
[slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) bindet
`MutationParticipant.removing` an und entfernt Sperre und Fall gemeinsam.
[slice-523](../open/slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) trägt die Prüfung
eigener Vorteile in Zielen. Alle Risiken aus §6 sind entfallen.

**Laufbelege.** Der Zusatzlauf von `make e2e-embedded` vor dem Review auf `2b3bc2fc5` endete nach 1460 s
mit Exit 0 und 392 bestandenen Fällen. Die drei Mutationsgruppen im getrennten Arbeitsbaum ergaben für
alle zehn Nummern die erwarteten Fehler auf beiden JDKs. Die Berichte der Verifikation belegen auch die
roten Gegenproben der Nacharbeit.

Auf dem Merge `b036b8a30` mit `2078f632b` endete
`make test contract-test integration-test spec-abdeckung stempel-check gates` mit Exit 0.
44 Testeinheiten und 602 Vertragsfälle bestanden. `make stempel-check` bestätigte alle Integrations- und
Generatorstempel. `make process-proof-check` prüfte je JDK 3955 Formen ohne Befund. `make umzugsbilanz`
bestätigte den Erhalt beider Fälle aus §3. `3429882ba` enthält die erzeugten Stempel, Messdateien und die
[Matrix](../../../developer/spec-abdeckung.md) mit 4614 Fällen mit Kennung, 589 Festlegungen ohne Nachweis
und null Formbefunden.

### E2E-Läufe der Closure

Die Targets folgen aufeinander gemäß `SPEC-542` Anm. 10 Nr. 6 b) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
Der Abgleich mit `main` auf `1b99bff4a` betrifft seit `2078f632b` nur Markdown unter `docs/`.
Für diese Änderungen gilt die Ausnahme in Nr. 6 b).

Der erste Embedded-Versuch ab 12:54:31 MEZ endete nach 1533 s mit Abbruch (Exit −2). Beim Abbau eines
Containers lieferte das Lesen von `memory.peak` den Betriebssystemfehler `ENODEV`. Die erste Anfrage
hatte 0,069 s bis zum Start benötigt. Dieser Versuch zählt nicht als Nachweis. Die Tabelle nennt die
beiden vollständigen Läufe ab der erneuten Anfrage um 13:29:02 MEZ.

| Target | Commit | Exit | Fälle | Wartezeit ab erster Anfrage | Laufzeit |
|---|---|---|---|---|---|
| `make e2e-embedded` | `3429882ba` | 0 | 402 | 0,048 s | 1508 s |
| `make keycloak-e2e-embedded` | `3429882ba` | 0 | 15 | 0,172 s | 196 s |

Beide Läufe zusammen dauerten 1704 Sekunden. Der Rechner hat 20 logische CPUs und rund 31 GiB RAM.
Nach 2 GiB Reserve blieben rund 29 GiB für gemeinsame Reservierungen. Je Scope galten 300 % CPU, 3 GiB RAM,
kein Swap und 3600 s Zeitlimit. PostgreSQL erhielt 200 % und 1 GiB, jedes Archiv 100 % und 512 MiB.
Embedded reservierte mit vier Archivplätzen 6 GiB. Für den zweiten Lauf mit zwei Archivplätzen und
Keycloak (200 % und 1,5 GiB) waren es 6,5 GiB. Die CPU-Limits galten je Scope und Dienst nach
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Mit Embedded überschnitten sich zeitweise folgende Läufe und Prüfungen.

- slice-168 mit `make docs-check-host`
- slice-563 mit `make e2e-embedded`
- slice-704 mit `make test process-proof-check`, `make docs-check-host` und `make test`
- slice-738 mit `make port-signaturen-check test contract-test integration-test spec-abdeckung stempel-check gates`,
  `make docs-check-host gates`, `make architecture-check architecture-fixtures docs-check-host gates` und
  `make e2e-embedded`
- slice-745 mit `make docs-check-host`, `make test contract-test integration-test spec-abdeckung gates` und
  einer Gegenprobe mit `make test`

Ab 13:35:43 MEZ liefen die drei Embedded-Targets für slice-446, slice-563 und slice-738 gleichzeitig.

Während des Keycloak-Laufs liefen zeitweise `make e2e-embedded` von slice-563 und slice-738 sowie
`make test` von slice-704 im Arbeitsbaum und in der getrennten Gegenprobe.

Die [Paarversuche](../../adr/belege/0239/README.md) zu
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) belegen die Isolation der
Arbeitsbäume, Gradle-Ablagen, Berichte, Compose-Projekte, Ports, Netze und Volumes für das Rechnerprofil.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt
Testquellen und Hauptcode von `blf-testing`, `blf-api`, `blf-policy` und `open-iam-access`, Stempel und die Matrix
dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice;
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` — der Tag am Fall, dessen Rumpf die Festlegung nicht nennt (Nr. 4).

Alle berührten Sub-Areas GF.
