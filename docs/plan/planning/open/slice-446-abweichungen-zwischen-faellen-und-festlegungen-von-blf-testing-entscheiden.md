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

**Berührte Spec-Stellen:** `SPEC-443` Nr. 7 · `SPEC-357` Nr. 2 · `SPEC-336` Nr. 1, Nr. 3 und Nr. 4 · `SPEC-128` ·
`SEC-36` · `SPEC-087` · `SPEC-236` Nr. 5 mit der Zeile `PSEUDONYMIZATION_UNAVAILABLE` in `SPEC-120` und `SPEC-235` Nr. 4
· `SPEC-440` Nr. 6 i) · `SPEC-455` Nr. 7 · `SPEC-429` Nr. 11 i) mit `SPEC-299` Nr. 2 c) ·
`SPEC-388` Nr. 1 e) (2) mit `SPEC-424` Nr. 4 und `SPEC-315` Nr. 6 · `SPEC-454` Nr. 12.

**Verantwortlich:** —

**Autor:** Claude (Planner, Closure von
[slice-420](../done/wave-011-testabdeckung/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md); die Nummern
5 bis 8 aus der
Closure von
[slice-447](../done/wave-011-testabdeckung/slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md); die Nummer
9 aus
[slice-407](../done/wave-011-testabdeckung/slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md); die
Nummer 10 aus der Closure von
[slice-153](../done/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)).
**Datum:** 2026-12-13; fortgeschrieben 2026-12-14, 2026-12-17 und 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Je Stelle aus der Liste unten steht die Festlegung bei der Nummer (slice-558 §3); der Slice gleicht Code,
Fälle und Tags an sie an: Der Fall prüft, was die festgelegte Stelle sagt, oder er entfällt mit der Festlegung als Ziel
der Umzugsbilanz (Nr. 6). Die Stellen sind beim Review und der Verifikation von slice-420 (Nr. 1 bis 4:
Abweichungen 1 bis 3, V-5), von slice-447 (Nr. 5 bis 8: Abweichungen 1 bis 4 des Reviews, V-3), von slice-407 (Nr. 9)
und von slice-153 (Nr. 10: §6, drittes Risiko) aufgefallen; Nr. 11 stammt aus dem [Review vom
2026-12-24](../../../reviews/2026-12-24-spec-336-357-382-handelnder-review.md), Nr. 12 aus dem
[Review](../../../reviews/2026-12-24-spec-382-aussteller-review.md) zum Aussteller; dort bekam keine eine Entscheidung,
weil keiner dieser Slices die Spezifikation entscheidet. Die KDocs der Fälle nennen die Festlegung und das Ist („die
Spezifikation nennt … nicht; der Fall hält … fest“) ohne Nummer des Trägers; die Angleichung löst sie auf
(wave-011-testabdeckung §5, Regel 7 des Eintrags „seit slice-424“).

1. **Altbestand mit `subjects` beim Löschen:** `ObjectPortDeletionReplayTest` „ein Altbestand mit Objekt-Subject wird
   auch bei unbekanntem Wertanteil entzogen“ legt ein `ObjectUpdate` mit leerer Wertemenge und einem Altbefehl mit
   `subjects=[id]` an und erwartet den Entzug des Digests. `SPEC-443` Nr. 7: „Das Löschen eines Objekts entfernt den
   Digest jeder Aufzeichnung, in deren Inhalt Werte des Objekts eingegangen sind.“
   **Festgelegt** (slice-558 §3, F70, 2026-12-18) in `SPEC-443` Nr. 7: Maßgeblich ist `subjects` (`SPEC-440` Nr. 6
   e)). Das Löschen entzieht den Digest jeder Aufzeichnung des Mandanten, deren `subjects` das Objekt nennen, auch eines
   Altbestands ohne Wert des Objekts im Inhalt; eine Aufzeichnung eines anderen Mandanten mit derselben `objectId`
   behält ihren Digest. Der Fall trägt diese Stelle und bekommt den Gegenfall im anderen Mandanten.
2. **Quelltyp ohne Profil:** `OperatorBindingAdoptionTest` „unbekannte Quellprofile werden abgewiesen, bevor sie einen
   Wert belegen“ erwartet `OPERATOR_BINDING_INVALID` für eine Quellbindung mit unbekanntem `adapterType` (`ghost`).
   `SPEC-357` Nr. 2 nennt ein Quellprofil unter `csv`, `successfactors` oder einer anderen Kennung als Programmfehler
   der Komposition, weder diesen Fall noch den Code. Dieselbe Nummer entscheidet
   [slice-412](slice-412-offene-fragen-der-betreiberbindung-entscheiden.md) (Q1, Quellprofil unter der Kennung eines
   ausgelieferten Connectors); beide Entscheidungen fallen zusammen.
   **Festgelegt** (slice-558 §3, F46, 2026-12-18) in `SPEC-357` Nr. 2. Eine Quellbindung, deren
   `adapterType` weder `csv` noch `successfactors` ist und unter dem die Komposition kein Quellprofil übergibt, ist
   ungültig (`OPERATOR_BINDING_INVALID`); der Fall trägt den Tag. Q1: Ein Quellprofil unter der Kennung eines
   Connectors bleibt zulässig, weil eine Quellbindung nie einen Connector wählt.
3. **Zahl der Lesungen der Schlüsselhistorie:** `TenantAllowlistCatalogTest` (zwei Fälle: „warmer Paketladeaufruf …“,
   „verschiedene historische Versionen …“) hält fest, dass ein Ladeaufruf die Historie einer Version einmal liest,
   jeder Folgeaufruf neu liest und nach einer früh gescheiterten Unterschrift keine spätere Version gelesen wird.
   `SPEC-336` Nr. 4 nennt die Schlüsselhistorie („Entfernte Schlüssel bleiben in der Schlüsselhistorie“), keine Zahl der
   Lesungen.
   **Festgelegt** (slice-558, 2026-12-18) in `SPEC-336` Nr. 4. Jeder Lade- oder Aktivierungsaufruf liest den
   übernommenen Stand in eigener Transaktion, die Zahl der Lesungen ist offen. Die Fälle prüfen das Ergebnis und dass
   ein im Stand entfernter Schlüssel beim nächsten Aufruf wirkt, nicht die Zahl.
4. **Gewöhnliche Ausnahme des Adapters im Vertragsbericht:** `ContractReportTest` „ein Fall mit Ausnahme des Adapters
   ist FAIL mit dem Namen der Ausnahme“ trägt `@spec SPEC-087`. `SPEC-087` nennt `java.lang.Error` am Aufruf als
   `ERROR`, eine verletzte Testaussage als `FAIL` und sagt, jeder Fall prüfe die fachliche Abweisung, sobald der
   Adapter eine `Exception` liefert; die Einstufung einer gewöhnlichen Ausnahme als `FAIL` mit dem Namen der Ausnahme
   steht dort nicht.
   **Festgelegt** (slice-558 §3, F72, 2026-12-18) in `SPEC-087` und `SPEC-299` Nr. 2 d) (1): Nicht
   erreichbare Infrastruktur zeigen allein `TransactionFailed` mit `UNAVAILABLE` oder `OUTCOME_UNKNOWN`, eine Ausnahme
   aus Fabrik oder Mittel des Aufrufers, das Ende einer Frist und die Probe der Testinstanz an (`ERROR`, die Probe auch
   statt `PASS`). Die Probe ist `ContractEnvironment.reachable()` am Aufbau; das Testkit ruft sie vor und nach dem Fall,
   ein Fall hebt einen selbst hergestellten Ausfall vor seinem Ende auf. Jede andere `Exception` des Adapters, die das
   Orakel nicht erwartet, ist `FAIL`, und das Detail nennt einfachen Klassennamen und Meldung; das heutige Kriterium
   `IOException` in der Ursachenkette entfällt. Ein `FAIL` bleibt `FAIL`, wenn die Probe danach `false` liefert;
   das Detail nennt dann die Testinstanz. Die Integrationsaufbauten dieses Repos mit einer Testinstanz außer der
   Datenbank setzen die Probe um.
5. **Ungebundener Tresor beim Löschen:** `ObjectPortMutationBoundaryTest` „eine historische Tokenreferenz braucht beim
   Löschen einen gebundenen Tresor“ löscht ein Objekt, dessen frühere Version ein Token trägt, ohne gebundenen Tresor
   und erwartet `PSEUDONYMIZATION_UNAVAILABLE` bei unveränderter Historie; der Fall trägt keinen Tag. `SPEC-236` Nr. 5:
   „ist ein Aufruf des Providers oder des Tresors fehlgeschlagen … endet die Operation mit
   `PSEUDONYMIZATION_UNAVAILABLE`“; `SPEC-240` Nr. 1 verlangt `release` je Token jeder Version (den Erfolgsweg prüft
   der Fall nicht). Näher am Fall stehen die Zeile `PSEUDONYMIZATION_UNAVAILABLE` in `SPEC-120` („Schlüssel oder Tresor
   nicht verfügbar“) und `SPEC-235` Nr. 4 („Ist die Pseudonymisierung nicht möglich, scheitert die Mutation …“); keine
   der Stellen nennt den ungebundenen Tresor.
   **Festgelegt** (slice-558, 2026-12-18) in `SPEC-236` Nr. 5. Ein ungebundener Tresor, wo die Operation
   einen braucht, ist ein fehlgeschlagener Aufruf: `PSEUDONYMIZATION_UNAVAILABLE`, Historie unverändert. Der Fall trägt
   den Tag `SPEC-236`.
   Dieselbe Stelle `SPEC-236` Nr. 5 entscheidet
   [slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) (Nr. 2 und Nr. 13,
   Tresor in den Objektpfaden der Engine); beide Entscheidungen fallen zusammen.
6. **Pflichtteilnehmer und Löschung:** `ObjectPortMutationBoundaryTest` „pflichtiger Modulteilnehmer lässt die
   Objektlöschung bis zur Löschanbindung offen“ erwartet für einen Typ mit `participantRequired`
   `POLICY_UNAVAILABLE` beim Löschen, bis die Markierung fehlt; der Fall trägt keinen Tag. `SPEC-440` Nr. 6 i) nennt
   `participantRequired` als Markierung des Zieltyps, `SPEC-253` Nr. 12 d) `@ParticipantRequired` für `identity`; eine
   Folge der Markierung für die Löschung nennt kein Satz (gesucht: `participantRequired`, Löschanbindung,
   Modulteilnehmer in `SPEC-440`, `SPEC-253`, `SPEC-341`, `SPEC-125`; `SPEC-253` Nr. 10 d) und `SPEC-341` Nr. 1 nennen
   die Kennzeichnung `teilnehmerpflichtig` und die Initialisierung ohne Teilnehmer, nicht die Löschung). Die Zeile von
   `wave-005-iam` der Roadmap führt das Löschen teilnehmerpflichtiger Typen mit `POLICY_UNAVAILABLE` bei aktivem Modell
   als Bau-Aufgabe (Trigger: Start des Slice, der das Löschen einer Identität über ihr IAM-Modul baut); die Entscheidung
   gehört vor diesen Bau. **Festgelegt** (slice-558 §3, F47, 2026-12-18) in `SPEC-440` Nr. 6 i). Die Markierung weist
   keine Löschung ab; das Modul des Typs führt vor der Prüfung der Referenzen die Folgen nach `SPEC-125` h) und i) aus,
   über `MutationParticipant.removing` (`SPEC-341` Nr. 1 c), `SPEC-440` Nr. 5 g)); Handelnde, Audit und Rückfluss in die
   Prüfung auf eigene Vorteile legt
   [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) fest (`SPEC-440` Nr. 6 i)
   (1) bis (6)); beim Anwenden des Löschprotokolls läuft `removing` nicht (`SPEC-125` g) (1)). Der Fall mit Ziel F47
   entfällt in der Umzugsbilanz, und der Bau-Slice der Zeile `wave-005-iam` belegt die Löschung.
7. **Aufrufer nach dem vollen Puffer:** `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer
   des Testdoubles mehr“ trägt `SPEC-299` Nr. 2 c) und `SPEC-455` Nr. 7 für den ersten Teil (`OBS-CT-03` schlägt bei
   der Verletzung als einziger fehl; „keine Ausnahme, keine Blockade“); dass danach kein Aufrufer gehalten wird
   (`held == 0`), nennt kein Satz. Denselben Fall macht
   [slice-414](../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md)
   unter Last stabil, ohne die Zusicherung zu
   ändern; die Entscheidung gilt für den Fall in der Form nach slice-414.
   **Festgelegt** (slice-558 §3, F73, 2026-12-18) in `SPEC-455` Nr. 7: „Keine Blockade“ heißt, kein Aufrufer
   des Ports wartet auf Empfänger oder Puffer, auch nicht nach dem Ende des Falls.
8. **Teil-Vermerk des Doubles:** `EngineContractsTest` „ohne Mittel fuehrt der Bericht MSG-CT-15 als nicht ausfuehrbar
   und gegen das Double keinen Teil-Vermerk“ trägt `SPEC-429` Nr. 11 i) („nicht ausführbar, gilt im Bericht nicht als
   bestanden“) für den ersten Teil; „kein `teil` beim Double“ steht in keinem Satz, `SPEC-299` Nr. 2 c) erklärt nur,
   wann ein `teil` steht.
   **Festgelegt** (slice-558 §3, F74, 2026-12-18) in `SPEC-299` Nr. 2 c): `teil` steht allein in den zwei
   genannten Bedingungen; ein Fall, der seine ganze Zeile prüft, und ein nicht ausführbarer Fall führen keines.
9. **Ende der Vormerkung in `planned`:** `AccessSourcesContractTest` (`open-iam-access`) „Vormerkungsquelle
   liefert allein geplante Vormerkungen vor ihrem Ende“ hält fest, dass `planned` eine `SCHEDULED`-Vormerkung
   mit `validTo` ≤ `now` nicht liefert, eine mit `validTo` > `now` und eine ohne Ende schon. `SPEC-388` Nr. 1 e) (2)
   nennt kein Ende der Vormerkung und keinen Zeitpunkt (`planned` hat kein `at`). `SPEC-424` Nr. 4 sagt, Berichte,
   Katalog und Prüfungen behandelten einen Datensatz mit `validTo` ≤ `now` als beendet; `SPEC-315` Nr. 6 nennt
   Berichte, Prüfungen der Schranke und die Sollzustandsberechnung. `planned` nennt keine der Stellen (Suche in
   `spec/specification.md` nach `planned`, `PlannedRelationSource`, `vorgemerkt`, `validTo`, `beendet`, `Vormerk`).
   Der Katalogfall `PRS-CT-01` prüft allein den Zustand und entscheidet das nicht.
   **Festgelegt** (slice-558 §3, F48, 2026-12-18) in `SPEC-388` Nr. 1 e) (2). `planned` nimmt `at`; es rufen allein
   die Prüfung auf eigene Vorteile mit `RightsChange.at` (`SPEC-386` Nr. 4 c)) und die Prüfung eigener Vorteile in
   Zielen mit dem Prüfzeitpunkt, den `DerivedEffectGuard.check` einmal je Aufruf aus `Clock` liest (`SPEC-404` Nr. 3
   a)). Eine Entscheidung liest keinen vorgemerkten Zugriff
   ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b)). Ein vorgemerkter Zugriff mit `validTo`
   ≤ `at` trägt nicht bei. `PRS-CT-01` führt die Grenze `validTo` gleich `at`; `RecordPlannedAccess` und der Fall der
   Quelle folgen.
10. **Mittel des Aufrufers der Fälle von `ProcessExecution`:** `ProcessExecutionContract.kt` (`blf-testing`,
    `src/main`) verlangt vom Aufrufer `ProcessEngineFixture` mit `restart()` (`PRC-CT-04`, Neustart von Engine und
    Worker) und `setReachable(Boolean)` (`PRC-CT-06`, Engine nicht erreichbar). `SPEC-454` Nr. 12 nennt den Ersatz von
    `ProcessStepPort` mit vorgegebenen Antworten und Aufrufjournal, „der Aufrufer die Engine“, und in a) die
    Wartezeit; Neustart und Erreichbarkeit nennt kein Satz. `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7 führen die
    Mittel ihrer Fälle.
    Register: `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation`.
    **Festgelegt** (slice-558 §3, F75, 2026-12-18) in dem neuen `SPEC-454` Nr. 12 f): Der Einstieg der Fälle
    verlangt `ProcessEngineFixture` mit `restart()` und `setReachable(erreichbar)`; ohne sie lässt er sich nicht rufen,
    die Signatur bleibt. Wirft ein Mittel, ist der Fall `ERROR` (nicht ausführbar, `SPEC-081`).
11. **Handelnder der Freigeberschlüssel:** `TenantAllowlist` setzt `changedBy ?: SYSTEM` und übernimmt damit auch eine
    Angabe, die keinen Principal nennt.
    **Festgelegt** in `SPEC-336` Nr. 1 (2026-12-24): Dann ist `actor` der Systemakteur, und das Log meldet die Angabe
    mit `WARN`. Die Zelle Nr. 11 steht in §3.
12. **Zeichen in Freigeberschlüsseln:** `TenantAllowlist` nimmt `keyId` und `principal` mit Zeichen an, die ein
    Audit-Ereignis nicht führen kann; das Erfassen scheitert dann, und die Instanz sperrt Aktivierungen.
    **Festgelegt** in `SPEC-336` Nr. 1 und `SEC-36` (2026-12-24): Eine solche Liste ist `ALLOWLIST_INVALID`. Die Zelle
    Nr. 12 steht in §3.

Die KDocs von Nr. 5 bis 8 nennen das Ist ohne Nummer dieses Slice (der Fall von Nr. 9 trägt keinen Tag);
die Angleichung löst sie auf (Regel 7 des Eintrags „seit slice-424“ in
`wave-011-testabdeckung` §5).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle über die hinaus, die die Festlegung je Nummer oder die Zellen Nr. 11 und Nr. 12 nennen — bei Nr. 3
  prüfen die Fälle das Ergebnis, nicht die Zahl der Lesungen.
- Keine Übergabe der Freigeberschlüssel der Installation (Nr. 11) — `TenantAllowlist` nimmt sie heute nicht an
  (`PORT_NOT_CONFIGURED`); [slice-743](slice-743-freigabeschluessel-der-installation-uebernehmen.md) baut sie.
- Keine Änderung der Spezifikation — die Festlegungen stehen je Nummer bei der Nummer (slice-558).
- Kein Code für `MutationParticipant.removing` (Nr. 6) — er gehört zum Bau-Slice der Zeile `wave-005-iam`, der das
  Löschen einer Identität über ihr IAM-Modul baut; hier entfällt allein der Fall.
- Kein Aufrufer `DerivedEffectGuard` von `planned` (Nr. 9) — ihn baut
  [slice-523](slice-523-derivedeffectguard-gegen-eigene-vorteile-in-zielen-bauen.md) mit der Signatur aus diesem
  Slice.
- Keine Fälle anderer Module und keine Fälle ohne Tag aus dem Bestand von `blf-testing` — die trägt
  [slice-447](../done/wave-011-testabdeckung/slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md).
- Keine Änderung der Fragen von slice-412 über Nr. 2 hinaus (Q2, Reaktivierung des Mandanten) — der Slice entscheidet
  allein den Fall des unbekannten `adapterType`.
- Keine Änderung des Lastenhefts — keine dieser Reaktionen steht dort; ein Widerspruch wäre ein Change Request.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Entscheidung: Je Nummer 1 bis 12 steht eine Festlegung bei der Nummer (Nr. 1 bis 10 slice-558); wo die
  Spezifikation die Reaktion nennt, steht sie in `spec/specification.md` (`SPEC-443`, `SPEC-357`, `SPEC-336`,
  `SPEC-087`, `SPEC-236`, `SPEC-120`, `SPEC-235`, `SPEC-440`, `SPEC-455`, `SPEC-429`, `SPEC-299`, `SPEC-388`,
  `SPEC-454`), ohne ADR und Slice im Text.
- [ ] Angleichung: Hauptcode und Fälle stimmen mit der Festlegung je Nummer überein; je Nummer trägt der Fall den Tag
      der festgelegten Stelle, der Fall zu Nr. 6 entfällt mit Ziel F47 in der Umzugsbilanz. Eine Mutation je geänderter
      Reaktion wird in einem eigenen Arbeitsbaum rot gesehen.
- [ ] `make gates` grün; die Stempel sind committet; `make spec-abdeckung` endet ohne Befund der Form.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | keine | die Festlegungen stehen dort (Nr. 1 bis 10 slice-558) |
| `blf/testing/blf-testing/src/test/` (`ObjectPortDeletionReplayTest`, `OperatorBindingAdoptionTest`, `TenantAllowlistCatalogTest`, `ContractReportTest`, `ObjectPortMutationBoundaryTest`, `EngineContractsTest`) | update | die Fälle der Nummern 1 bis 8, ihre KDocs und Tags |
| `blf/core/blf-security/src/main/`, `blf/core/blf-engine/src/main/` | read | Nr. 1, 2 und 5 bestätigen das Ist (F70, F46, `SPEC-236` Nr. 5); ein roter Fall ist eine Planänderung |
| `blf/core/blf-catalog/src/main/` (`TenantAllowlist.kt`) | update | Nr. 11: `actor` und `WARN`, mit `ActingPrincipal.of` aus `blf-model` (slice-602); Nr. 12: Zeichenprüfung der Liste |
| `blf/domain/blf-model/src/main/` (`AuditJson.kt`) | update | Nr. 12: `isIJsonText` aus slice-602 ist `internal`; `blf-catalog` und das Double brauchen dieselbe Prüfung für `keyId` und `principal` |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistTest.kt`) | update | Nr. 11 und Nr. 12: Einheitsfälle |
| `blf/testing/blf-testing/` (`MemoryAllowlist.kt`, `DrivingDefect.kt`, `DrivingViolationTest.kt`, `AllowlistScenarios.kt`) | update | Nr. 11: Regel im Double, je Mutation der Vertragszellen eine Verletzung; `ALW-SC-05`, `ALW-SC-06`, `ALW-SC-09`; Nr. 12: Zeichenprüfung im Double mit einer Verletzung |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Allowlist.kt` | update | Nr. 11: KDoc („auch `changedBy` nicht“); Signaturstand, falls er sich ändert |
| `docs/user/autorisierung-einrichten.md` | update | Nr. 11: wann statt der Person „System“ im Audit steht und dass das Log es meldet |
| `blf/testing/blf-testing/src/testFixtures/` (Doubles, `MemoryAccessSources`) | update | Nr. 1 Gegenfall im anderen Mandanten, Nr. 7 kein gehaltener Aufrufer nach dem Fall, Nr. 8 kein `teil`, Nr. 9 `planned` mit `at` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProcessExecutionContract.kt` | update | Nr. 10: KDoc von `ProcessEngineFixture` nennt Pflicht und Wirkung der Mittel nach `SPEC-454` Nr. 12 f); die Signatur bleibt |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/AccessSources.kt`, `tools/repo/ports/signaturstand.txt` | update | Nr. 9: `planned` nimmt `at` (`SPEC-388` Nr. 1 e) (2)); Signaturstand mit `make port-signaturen-schreiben` |
| `blf/core/blf-policy/src/main/` (`ModelRightsChangeGuard`) | update | Nr. 9: ruft `planned` mit `RightsChange.at` (`SPEC-386` Nr. 4 c)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PlannedRelationSourceContract.kt` | update | Nr. 9: `PRS-CT-01` mit `validTo` gleich `at` (nicht geliefert) und nach `at` (geliefert) |
| `iam/application/open-iam-access/src/test/` (`AccessSourcesContractTest`), `iam/application/open-iam-access/src/main/` (`RecordPlannedAccess`) | update | Nr. 9: `RecordPlannedAccess` mit `at`, der Fall der Quelle mit Tag `SPEC-388` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractCases.kt` (`runCases`, neu `ContractEnvironment`), Integrationsaufbauten mit eigener Testinstanz außer der Datenbank | update | Nr. 4: Probe der Testinstanz vor und nach dem Fall, das Kriterium `IOException` entfällt (slice-558 §3, F72) |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Matrix zu Nr. 11:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Nr. 11 | `changedBy` wie in P9 von [slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md); jeweils (a) geänderte gültige Liste, (b) ungültige Liste (doppelte `keyId`), (c) unveränderte Liste; dazu (d) wie (a), der erste Versuch endet mit einem Konflikt; (e) wie (a), der Mandant ist `SUSPENDED`; (f) wie (a), das Ereignis lässt sich nicht erfassen | (a) übernommen, genau ein `ALLOWLIST_CHANGE` mit `EXECUTED`, danach sperrt die Instanz keine Aktivierung; (b) `ALLOWLIST_INVALID`, genau eines mit `REJECTED`, Stand unverändert; (c) kein Ereignis; (d) wie (a), genau ein `WARN`; (e) `TENANT_SUSPENDED`, (f) `PERSISTENCE_UNAVAILABLE`, je ohne Ereignis und mit genau einem `WARN`, wenn die Angabe keinen Principal nennt. `actor` ist der übergebene Principal, wenn die Angabe einen nennt, sonst `{ system, allowlist }`. `WARN` wie in P9 | Unit (Mandant); `{ system, provisioning-worker }` und U in (a) und (b) auch Vertrag, ohne Log, für den Mandanten und, wo der Aufbau sie anbietet, die Installation | wie P9, auch „`WARN` je Versuch“, dazu: die Angabe macht die Liste ungültig |

Den Eintrag schreibt derselbe Weg wie in
[slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md);
`operation` ist `applyAllowlist`.

**Matrix zu Nr. 12:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| Nr. 12 | `keyId` je mit Surrogat, U+FFFF, U+FDD0; `principal.issuer` ebenso und mit U+0000; `principal.principalId` je mit Surrogat, U+FFFF, U+FDD0; Gegenproben `keyId` und `principalId` mit U+0000 | `ALLOWLIST_INVALID`, genau ein Ereignis `REJECTED` ohne `allowlistChange`, bisheriger Stand gilt, Aktivierung gegen ihn gelingt; Gegenproben übernommen | Unit; U+FFFF in `keyId` auch Vertrag | Prüfung entfällt (`PERSISTENCE_UNAVAILABLE` und Aktivierungssperre); je Feld entfällt; U+0000 in `keyId` oder `principalId` abgewiesen |

**Satztabelle zu Nr. 11 und Nr. 12:**

| Satz | Ausgang |
|---|---|
| `SPEC-336` Nr. 1 und Nr. 3, `SEC-36`: `actor` in `ALLOWLIST_CHANGE` bei `EXECUTED` und `REJECTED`; eine Angabe, die keinen nennt, steht nicht im Ereignis und macht die Liste nicht ungültig | Nr. 11 |
| `SPEC-336` Nr. 1: genau ein Logeintrag `WARN` je Übergabe, auch abgewiesen und ohne Änderung, ohne den Wert | Nr. 11 |
| `SPEC-336` Nr. 1, `SEC-36`: Zeichen in `keyId` und `principal`; das Ereignis nennt keines von beiden | Nr. 12 |
| `SPEC-336` Nr. 1, `SPEC-128`: für die Installation mit `scope` statt `tenant_id` | Ausnahme: [slice-743](slice-743-freigabeschluessel-der-installation-uebernehmen.md) |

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
[slice-602](../done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md) liegen in `done/`; slice-602 baut die
gemeinsame Prüfung der Angabe in `blf-model`, und beide ändern die Doubles und Verträge in `blf-testing`, die auch
dieser Slice ändert.
[slice-448](slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md) ist
kein Vorgänger: Er ändert allein `blf-api` und dessen Tests; beide laufen nicht zugleich. Dazu:
[slice-420](../done/wave-011-testabdeckung/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md) liegt in
`done/` und ist auf `main` gemergt (die KDocs des Ist stehen dort);
[slice-412](slice-412-offene-fragen-der-betreiberbindung-entscheiden.md) liegt nicht in `in-progress/`, oder beide
Entscheidungen zu `SPEC-357` Nr. 2 fallen zusammen; kein Slice in `in-progress/` ändert die sechs Testdateien aus §3,
insbesondere [slice-414](../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md)
`EngineContractsTest` (Ort: die Pläne in `in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung der Schnittstelle eines Moduls über die Signatur von
  `planned` (Nr. 9) und `ContractEnvironment` (Nr. 4) hinaus nach sich; dann trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht einer Festlegung so, dass sie eine Änderung des Lastenhefts
  verlangt (Change Request).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der elf Nummern hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist grün.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Nr. 9 ändert `blf-api` (Signatur von `planned`) und den Hauptcode von `blf-policy` und `open-iam-access`; dann
  ändern sich die Stempel jeder Einheit, die diese Module im Klassenpfad nennt.
- Nr. 1, 4, 7, 8, 9 und 10 ändern `blf/testing/blf-testing/src/main/` oder die Doubles; dann ändern sich die Stempel
  der Einheiten, die `blf-testing` im Klassenpfad nennen.
- Nr. 5 und [slice-569](slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md) (Nr. 2 und
  Nr. 13) ändern dieselbe Stelle `SPEC-236` Nr. 5; getrennt entschieden, widersprächen sie sich. Gemeinsam
  festgelegt in `SPEC-236` Nr. 5 und Nr. 8 (slice-558).
- Nr. 2 und
  [slice-412](slice-412-offene-fragen-der-betreiberbindung-entscheiden.md) Q1 ändern denselben Satz von `SPEC-357` Nr.
  2; getrennt entschieden, widersprächen sie sich. Gemeinsam festgelegt in `SPEC-357` Nr. 2 (slice-558, F46).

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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
