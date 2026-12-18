# Slice slice-446: Abweichungen zwischen Fällen und Festlegungen von blf-testing entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md) — der Slice ändert Spezifikation und, wo die Entscheidung das Ist
ändert, Hauptcode und Double wie die übrigen Träger der Welle (etwa
[slice-444](../done/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md)).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-443` Nr. 7 · `SPEC-357` Nr. 2 · `SPEC-336` Nr. 4 · `SPEC-087` · `SPEC-236` Nr. 5
mit der Zeile `PSEUDONYMIZATION_UNAVAILABLE` in `SPEC-120` und `SPEC-235` Nr. 4 · `SPEC-440` Nr. 6 i) ·
`SPEC-455` Nr. 7 · `SPEC-429` Nr. 11 i) mit `SPEC-299` Nr. 2 c) ·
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
**Datum:** 2026-12-13; fortgeschrieben 2026-12-14 und 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Je Stelle aus der Liste unten steht danach eine Entscheidung: Die Spezifikation legt die
Reaktion fest, oder der Fall prüft nur noch, was die Stelle sagt, oder der Fall entfällt mit Entscheidung als Ziel der
Umzugsbilanz. Die Stellen sind beim Review und der Verifikation von slice-420 (Nr. 1 bis 4: Abweichungen 1 bis 3,
V-5), von slice-447 (Nr. 5 bis 8: Abweichungen 1 bis 4 des Reviews, V-3), von slice-407 (Nr. 9) und von slice-153
(Nr. 10: §6, drittes Risiko) aufgefallen;
dort bekam keine eine Entscheidung, weil keiner dieser Slices die Spezifikation entscheidet. Die KDocs der
Fälle nennen die Festlegung und das Ist
(„die Spezifikation nennt … nicht; der Fall hält … fest“) ohne Nummer des Trägers; die Entscheidung löst sie
auf oder ergänzt die Nummer (wave-011-testabdeckung §5, Regel 7 des Eintrags „seit slice-424“).

1. **Altbestand mit `subjects` beim Löschen:** `ObjectPortDeletionReplayTest` „ein Altbestand mit Objekt-Subject wird
   auch bei unbekanntem Wertanteil entzogen“ legt ein `ObjectUpdate` mit leerer Wertemenge und einem Altbefehl mit
   `subjects=[id]` an und erwartet den Entzug des Digests. `SPEC-443` Nr. 7: „Das Löschen eines Objekts entfernt den
   Digest jeder Aufzeichnung, in deren Inhalt Werte des Objekts eingegangen sind.“ Lesart A: Die Spezifikation nennt
   auch Aufzeichnungen, die das Objekt in `subjects` führen, ohne bekannten Wertanteil. Lesart B: Der Fall bleibt Ist
   ohne Tag.
   **Festgelegt** (slice-558 §3, F70, 2026-12-18): mit `SPEC-443` Nr. 7: Maßgeblich ist `subjects` (`SPEC-440` Nr. 6
   e)). Das Löschen entzieht den Digest jeder Aufzeichnung des Mandanten, deren `subjects` das Objekt nennen, auch eines
   Altbestands ohne Wert des Objekts im Inhalt; eine Aufzeichnung eines anderen Mandanten mit derselben `objectId`
   behält ihren Digest. Der Fall trägt diese Stelle und bekommt den Gegenfall im anderen Mandanten.
2. **Quelltyp ohne Profil:** `OperatorBindingAdoptionTest` „unbekannte Quellprofile werden abgewiesen, bevor sie einen
   Wert belegen“ erwartet `OPERATOR_BINDING_INVALID` für eine Quellbindung mit unbekanntem `adapterType` (`ghost`).
   `SPEC-357` Nr. 2 nennt ein Quellprofil unter `csv`, `successfactors` oder einer anderen Kennung als Programmfehler
   der Komposition, weder diesen Fall noch den Code. Lesart A: Nr. 2 nennt den Fall mit Code. Lesart B: Der Fall bleibt
   Ist ohne Tag. Dieselbe Nummer entscheidet
   [slice-412](slice-412-offene-fragen-der-betreiberbindung-entscheiden.md) (Q1, Quellprofil unter der Kennung eines
   ausgelieferten Connectors); beide Entscheidungen fallen zusammen.
   **Festgelegt** (slice-558 §3, F46, 2026-12-18): Lesart A mit `SPEC-357` Nr. 2. Eine Quellbindung, deren
   `adapterType` weder `csv` noch `successfactors` ist und unter dem die Komposition kein Quellprofil übergibt, ist
   ungültig (`OPERATOR_BINDING_INVALID`); der Fall trägt den Tag. Q1: Ein Quellprofil unter der Kennung eines
   Connectors bleibt zulässig, weil eine Quellbindung nie einen Connector wählt.
3. **Zahl der Lesungen der Schlüsselhistorie:** `TenantAllowlistCatalogTest` (zwei Fälle: „warmer Paketladeaufruf …“,
   „verschiedene historische Versionen …“) hält fest, dass ein Ladeaufruf die Historie einer Version einmal liest,
   jeder Folgeaufruf neu liest und nach einer früh gescheiterten Unterschrift keine spätere Version gelesen wird.
   `SPEC-336` Nr. 4 nennt die Schlüsselhistorie („Entfernte Schlüssel bleiben in der Schlüsselhistorie“), keine Zahl der
   Lesungen. Lesart A: Die Spezifikation nennt die Zahl. Lesart B: Die Fälle prüfen nur das Ergebnis
   (`RULE_PACKAGE_INTEGRITY_FAILED`), nicht die Zahl.
   **Festgelegt** (slice-558, 2026-12-18): Lesart B mit `SPEC-336` Nr. 4. Jeder Lade- oder Aktivierungsaufruf liest den
   übernommenen Stand in eigener Transaktion, die Zahl der Lesungen ist offen. Die Fälle prüfen das Ergebnis und dass
   ein im Stand entfernter Schlüssel beim nächsten Aufruf wirkt, nicht die Zahl. Verworfen: Lesart A, weil die Zahl
   der Lesungen innerhalb eines Aufrufs das Ergebnis nicht ändert.
4. **Gewöhnliche Ausnahme des Adapters im Vertragsbericht:** `ContractReportTest` „ein Fall mit Ausnahme des Adapters
   ist FAIL mit dem Namen der Ausnahme“ trägt `@spec SPEC-087`. `SPEC-087` nennt `java.lang.Error` am Aufruf als
   `ERROR`, eine verletzte Testaussage als `FAIL` und sagt, jeder Fall prüfe die fachliche Abweisung, sobald der
   Adapter eine `Exception` liefert; die Einstufung einer gewöhnlichen Ausnahme als `FAIL` mit dem Namen der Ausnahme
   steht dort nicht. Lesart A: `SPEC-087` nennt sie. Lesart B: Der Fall verliert den Tag und bleibt Ist.
   **Festgelegt** (slice-558 §3, F72, 2026-12-18): Lesart A mit `SPEC-087` und `SPEC-299` Nr. 2 d) (1): Nicht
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
   der Stellen nennt den ungebundenen Tresor. Lesart A: Eine der Stellen nennt den ungebundenen Tresor als Ausfall.
   Lesart B: Der Fall bleibt Ist ohne Tag.
   **Festgelegt** (slice-558, 2026-12-18): Lesart A mit `SPEC-236` Nr. 5. Ein ungebundener Tresor, wo die Operation
   einen braucht, ist ein fehlgeschlagener Aufruf: `PSEUDONYMIZATION_UNAVAILABLE`, Historie unverändert. Der Fall trägt
   den Tag `SPEC-236`. Verworfen: Lesart B, weil sonst ein Löschen ohne Freigabe der Token durchginge.
   Dieselbe Stelle `SPEC-236` Nr. 5 entscheidet
   [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) (Nr. 2 und Nr. 13,
   Tresor in den Objektpfaden der Engine); beide Entscheidungen fallen zusammen.
6. **Pflichtteilnehmer und Löschung:** `ObjectPortMutationBoundaryTest` „pflichtiger Modulteilnehmer lässt die
   Objektlöschung bis zur Löschanbindung offen“ erwartet für einen Typ mit `participantRequired`
   `POLICY_UNAVAILABLE` beim Löschen, bis die Markierung fehlt; der Fall trägt keinen Tag. `SPEC-440` Nr. 6 i) nennt
   `participantRequired` als Markierung des Zieltyps, `SPEC-253` Nr. 12 d) `@ParticipantRequired` für `identity`; eine
   Folge der Markierung für die Löschung nennt kein Satz (gesucht: `participantRequired`, Löschanbindung,
   Modulteilnehmer in `SPEC-440`, `SPEC-253`, `SPEC-341`, `SPEC-125`; `SPEC-253` Nr. 10 d) und `SPEC-341` Nr. 1 nennen
   die Kennzeichnung `teilnehmerpflichtig` und die Initialisierung ohne Teilnehmer, nicht die Löschung). Lesart A: Die
   Folge steht in der Festlegung. Lesart B: Der Fall bleibt Ist ohne Tag. Die Zeile von `wave-005-iam` der Roadmap führt
   das Löschen teilnehmerpflichtiger Typen mit `POLICY_UNAVAILABLE` bei aktivem Modell als Bau-Aufgabe (Trigger: Start
   des Slice, der das Löschen einer Identität über ihr IAM-Modul baut); die Entscheidung gehört vor diesen Bau.
   **Festgelegt** (slice-558 §3, F47, 2026-12-18): Lesart A mit `SPEC-440` Nr. 6 i). Die Markierung weist keine
   Löschung ab; das Modul des Typs führt vor der Prüfung der Referenzen die Folgen nach `SPEC-125` h) und i) aus, über
   `MutationParticipant.removing` (`SPEC-341` Nr. 1 c), `SPEC-440` Nr. 5 g)) nach dem angenommenen
   [ADR-0126](../../adr/0126-loeschung-teilnehmerpflichtiger-typen-ueber-den-modulteilnehmer.md).
   Handelnde, Audit und Rückfluss in die Prüfung auf eigene Vorteile legt die vorgeschlagene
   [ADR-0127](../../adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md) fest; bis zu ihrer
   Annahme entsteht für `removing` kein Code;
   beim Anwenden des Löschprotokolls läuft `removing` nicht (`SPEC-125` g) (1)). Der Fall mit Ziel F47 entfällt in
   der Umzugsbilanz, und der Bau-Slice der Zeile `wave-005-iam` belegt die Löschung.
7. **Aufrufer nach dem vollen Puffer:** `EngineContractsTest` „nach dem Fall haelt ein voller Puffer keinen Aufrufer
   des Testdoubles mehr“ trägt `SPEC-299` Nr. 2 c) und `SPEC-455` Nr. 7 für den ersten Teil (`OBS-CT-03` schlägt bei
   der Verletzung als einziger fehl; „keine Ausnahme, keine Blockade“); dass danach kein Aufrufer gehalten wird
   (`held == 0`), nennt kein Satz. Lesart A: `SPEC-455` Nr. 7 nennt die Folge nach dem Fall. Lesart B: Die Zusicherung
   ist Ist des Doubles, der Tag trägt allein die erste. Denselben Fall macht
   [slice-414](../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md)
   unter Last stabil, ohne die Zusicherung zu
   ändern; die Entscheidung gilt für den Fall in der Form nach slice-414.
   **Festgelegt** (slice-558 §3, F73, 2026-12-18): Lesart A mit `SPEC-455` Nr. 7: „Keine Blockade“ heißt, kein Aufrufer
   des Ports wartet auf Empfänger oder Puffer, auch nicht nach dem Ende des Falls.
8. **Teil-Vermerk des Doubles:** `EngineContractsTest` „ohne Mittel fuehrt der Bericht MSG-CT-15 als nicht ausfuehrbar
   und gegen das Double keinen Teil-Vermerk“ trägt `SPEC-429` Nr. 11 i) („nicht ausführbar, gilt im Bericht nicht als
   bestanden“) für den ersten Teil; „kein `teil` beim Double“ steht in keinem Satz, `SPEC-299` Nr. 2 c) erklärt nur,
   wann ein `teil` steht. Lesart A: `SPEC-299` Nr. 2 c) nennt den Bericht des Doubles ohne `teil`. Lesart B: Der zweite
   Teil ist Ist; der Tag trägt allein den ersten.
   **Festgelegt** (slice-558 §3, F74, 2026-12-18): Lesart A mit `SPEC-299` Nr. 2 c): `teil` steht allein in den zwei
   genannten Bedingungen; ein Fall, der seine ganze Zeile prüft, und ein nicht ausführbarer Fall führen keines.
9. **Ende der Vormerkung in `planned`:** `AccessSourcesContractTest` (`open-iam-access`) „Vormerkungsquelle
   liefert allein geplante Vormerkungen vor ihrem Ende“ hält fest, dass `planned` eine `SCHEDULED`-Vormerkung
   mit `validTo` ≤ `now` nicht liefert, eine mit `validTo` > `now` und eine ohne Ende schon. `SPEC-388` Nr. 1 e) (2)
   nennt kein Ende der Vormerkung und keinen Zeitpunkt (`planned` hat kein `at`). `SPEC-424` Nr. 4 sagt, Berichte,
   Katalog und Prüfungen behandelten einen Datensatz mit `validTo` ≤ `now` als beendet; `SPEC-315` Nr. 6 nennt
   Berichte, Prüfungen der Schranke und die Sollzustandsberechnung. `planned` nennt keine der Stellen (Suche in
   `spec/specification.md` nach `planned`, `PlannedRelationSource`, `vorgemerkt`, `validTo`, `beendet`, `Vormerk`).
   Lesart A: `SPEC-388` Nr. 1 e) (2) nennt das Ende: Eine Vormerkung mit `validTo` ≤ `now` liefert `planned` nicht; der
   Katalog braucht dafür eine Uhr der Umsetzung oder einen Zeitpunkt. Lesart B: Der Fall ist Ist der ausgelieferten
   Quelle ohne Tag; die Vormerkung bleibt bis zum Lauf der Zeitsteuerung in `planned`. Der Katalogfall `PRS-CT-01`
   prüft allein den Zustand und entscheidet das nicht.
   **Festgelegt** (slice-558 §3, F48, 2026-12-18): Lesart A mit `SPEC-388` Nr. 1 e) (2). `planned` nimmt `at`
   (`RightsChange.at`); allein die Prüfung auf eigene Vorteile ruft `planned`, eine Entscheidung liest keinen
   vorgemerkten Zugriff ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b)). Ein
   vorgemerkter Zugriff mit `validTo` ≤ `at` trägt nicht bei. `PRS-CT-01` führt die Grenze `validTo` gleich `at`;
   `RecordPlannedAccess` und der Fall der Quelle folgen.
10. **Mittel des Aufrufers der Fälle von `ProcessExecution`:** `ProcessExecutionContract.kt` (`blf-testing`,
    `src/main`) verlangt vom Aufrufer `ProcessEngineFixture` mit `restart()` (`PRC-CT-04`, Neustart von Engine und
    Worker) und `setReachable(Boolean)` (`PRC-CT-06`, Engine nicht erreichbar). `SPEC-454` Nr. 12 nennt den Ersatz von
    `ProcessStepPort` mit vorgegebenen Antworten und Aufrufjournal, „der Aufrufer die Engine“, und in a) die
    Wartezeit; Neustart und Erreichbarkeit nennt kein Satz. `SPEC-429` Nr. 11 e) und `SPEC-455` Nr. 7 führen die
    Mittel ihrer Fälle. Lesart A: Nr. 12 nennt die beiden Mittel und ihre Wirkung, wie die Nachbarstellen. Lesart B:
    Die Mittel sind Ist des Testkits; Nr. 12 verweist für sie auf die öffentliche Schnittstelle des Testkits.
    Register: `BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation`.
    **Festgelegt** (slice-558 §3, F75, 2026-12-18): Lesart A mit dem neuen `SPEC-454` Nr. 12 f): Der Einstieg der Fälle
    verlangt `ProcessEngineFixture` mit `restart()` und `setReachable(erreichbar)`; ohne sie lässt er sich nicht rufen,
    die Signatur bleibt. Wirft ein Mittel, ist der Fall `ERROR` (nicht ausführbar, `SPEC-081`).

Die KDocs von Nr. 5 bis 8 nennen das Ist ohne Nummer dieses Slice (der Fall von Nr. 9 trägt keinen Tag);
die Entscheidung löst sie auf oder ergänzt die Nummer (Regel 7 des Eintrags „seit slice-424“ in
`wave-011-testabdeckung` §5).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Fälle für neue Festlegungen über die hinaus, die eine Entscheidung verlangt — wo die Lesart B gilt, ändert der
  Slice den Tag, nicht den Fall.
- Keine Entscheidung zwischen den Lesarten durch den Slice-Autor — sie steht je Nummer als Festlegung bei der Nummer
  (slice-558).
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

- [x] Entscheidung: Je Nummer 1 bis 10 steht eine Festlegung bei der Nummer (slice-558); wo die Spezifikation die
      Reaktion nennt, steht sie in `spec/specification.md` (`SPEC-443`, `SPEC-357`, `SPEC-336`, `SPEC-087`, `SPEC-236`,
      `SPEC-120`, `SPEC-235`, `SPEC-440`, `SPEC-455`, `SPEC-429`, `SPEC-299`, `SPEC-388`, `SPEC-454`), ohne ADR und
      Slice im Text.
- [ ] Angleichung: Hauptcode und Fälle stimmen mit der Entscheidung überein; je Nummer trägt der Fall den Tag nur für
      den Teil, den die Festlegung nennt, oder die Abweichung steht im KDoc mit der Nummer dieses Slice, bis sie
      aufgelöst ist. Eine Mutation je geänderter Reaktion wird in einem eigenen Arbeitsbaum rot gesehen.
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
| `spec/specification.md` | keine | die Festlegungen stehen dort (slice-558) |
| `blf/testing/blf-testing/src/test/` (`ObjectPortDeletionReplayTest`, `OperatorBindingAdoptionTest`, `TenantAllowlistCatalogTest`, `ContractReportTest`, `ObjectPortMutationBoundaryTest`, `EngineContractsTest`) | update | die Fälle der Nummern 1 bis 8, ihre KDocs und Tags |
| `blf/core/blf-security/src/main/`, `blf/core/blf-catalog/src/main/`, `blf/core/blf-engine/src/main/`, `blf/testing/blf-testing/src/main/` | update (bedingt) | nur wo die Entscheidung das Ist ändert |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProcessExecutionContract.kt` | update (bedingt) | Nr. 10: KDoc von `ProcessEngineFixture` nennt die Festlegung nach der Lesart; die Signatur bleibt |
| `iam/application/open-iam-access/src/test/` (`AccessSourcesContractTest`), `iam/application/open-iam-access/src/main/` (`RecordPlannedAccess`) | update (bedingt) | Nr. 9: Tag oder Anpassung je Lesart; bei Lesart A mit Uhr oder Zeitpunkt im Katalog |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ContractCases.kt` (`runCases`, neu `ContractEnvironment`), Integrationsaufbauten mit eigener Testinstanz außer der Datenbank | update | Nr. 4: Probe der Testinstanz vor und nach dem Fall, das Kriterium `IOException` entfällt (slice-558 §3, F72) |
| `docs/plan/adr/` | neu (bedingt) | nur bei einer Entscheidung mit Architektur-Wirkung |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix nach `make spec-abdeckung`; Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Vor dem Code: Die Festlegung je Nummer ist die Erwartung; wo slice-558 §3 eine rote Mutation nennt (F46 bis F48,
  F70, F72 bis F75), sieht der Lauf sie in einem eigenen Arbeitsbaum rot.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-420](../done/wave-011-testabdeckung/slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md) liegt in
`done/` und ist auf
`main` gemergt (die KDocs des Ist stehen dort); [slice-412](slice-412-offene-fragen-der-betreiberbindung-entscheiden.md)
liegt nicht in `in-progress/`, oder beide Entscheidungen zu `SPEC-357` Nr. 2 fallen zusammen; kein Slice in
`in-progress/` ändert die sechs Testdateien aus §3, insbesondere
[slice-414](../done/wave-011-testabdeckung/slice-414-fall-zum-vollen-puffer-unter-last-stabil-machen.md)
`EngineContractsTest` (Ort: die Pläne in
`in-progress/`).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung der Schnittstelle eines Moduls nach sich; dann
  trennt der Planner sie ab.
- `in-progress` → `open` (blockiert): Eine Lesart verlangt eine Änderung des Lastenhefts (Change Request).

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

- Die Entscheidung ändert das Ist des Hauptcodes (Nr. 1 oder 3, Lesart A mit anderem Verhalten); dann ändern sich die
  Stempel der Einheit des Moduls und jeder Einheit, die es im Klassenpfad nennt.
- Nr. 7, Nr. 8 oder Nr. 10, Lesart A mit anderem Verhalten des Doubles oder des Testkits, ändert
  `blf/testing/blf-testing/src/main/`; dann ändern sich die Stempel der Einheiten, die `blf-testing` im Klassenpfad
  nennen (wie Nr. 1 und Nr. 3).
- Nr. 5 und [slice-434](slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md) (Nr. 2 und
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
Spezifikation, Testquellen von `blf-testing`, bedingt Hauptcode, Stempel und die Matrix dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice;
`BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` — der Tag am Fall, dessen Rumpf die Festlegung nicht nennt (Nr. 4).

Alle berührten Sub-Areas GF.
