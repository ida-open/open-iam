# Verifikation: slice-399 — 2026-12-12

**Gegenstand:** slice-399, Zweig `slice-399`, Stand `7143777b3`; `main` (`7d0aae010`) ist hineingemergt und
Merge-Basis.

**Prüfgrundlage:** DoD, §3 und §6 des Plans; [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b),
Nr. 8, §Übergang; `SPEC-542` Anm. 10 Nr. 8 und Nr. 9; Review von slice-399 (F-1 bis F-5);
[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

- `make stempel-check`, Arbeitsbaum `slice-399` am Stand `7143777b3`: Exit 0, `stempel-check: Selbstprobe und Stempel
  gueltig`; Stichprobe `test-blf-engine-jdk25` und `test-open-iam-provisioning-types-jdk21` PASS, 45 von 47 übernommen.
  Arbeitsbaum danach sauber.
- `tools/repo/stempel.sh integration-hash` je Einheit gegen ihren Stempel:
  `integration-blf-persistence-postgresql-jdk21` (`94c7394a…`),
  `integration-blf-archive-postgresql-jdk21` (`37773787…`),
  `integration-open-iam-connector-keycloak-jdk21` (`c58bb420…`), `ddl-blf-persistence-postgresql` (`7cb112fc…`),
  `ddl-blf-archive-postgresql` (`2087d2a4…`) — jeder Hash gleicht dem Stempel. Review F-5 ist damit am Stand der
  Verifikation erledigt.
- Mutation (8G, Wegwerf-Arbeitsbaum `../open-iam-s399-ver` vom committeten Stand, danach entfernt): in
  `PostgresRecalculationStandUpgrade` fehlt `'QUARANTINED'` in der Statusliste des Auftragskonflikts.
  Vorlauf `make test` Exit 0 und `make contract-test` Exit 0; `make integration-test-blf-persistence-postgresql` Exit 1,
  135 Fälle, allein „hoehere erledigte Berechnung stoppt das Upgrade …“ rot (`assertThrows` im Status `QUARANTINED`,
  Zeile 61). Diese Mutation hat der Implementer nicht gefahren.

Keine Durchstiche, kein `make gates` (Closure).

## DoD

- **Systemfälle:** erfüllt mit Befund V-1. Abgleich jeder Klasse der Inventur mit `I P` gegen den Quellsatz
  `durchstich` (gezählt `@Test`): die verbleibenden Fälle je geteilter Klasse gleichen den Stufen `U` und `E` der
  Inventur, außer `AuditVerifierDurchstichTest` 3 (`I P`, Unit des Core mit Träger slice-393) und
  `RecalculationStandUpgradePostgresTest` 1 („d migrate erhaelt alte Auftraege …“, `I P`, umgestuft zu E2E).
  Satztabellen und Mutationen je Klasse stehen in §3; die Stichprobe unten bestätigt sie.
- **Paare:** erfüllt mit Befund V-2. Jedes neue DDL ist ein Paar oder Migrationspaar mit Ableitung in
  `DdlFixtureQuellen` und Eingang in `ddl-blf-persistence-postgresql`; der Stempel gilt.
- **Persistenz unter „Umgestellte Adapter“, Historie:** erfüllt. `SPEC-542` Anm. 10 Nr. 9 nennt sie, „Teilweise
  umgestellte Adapter: keine“, Historienzeile 2026-12-12. Inhaltlich trägt die Zeile, weil der Anteil des Adapters jedes
  verbleibenden `I P`-Falls in der Integration liegt (siehe Nr. 3 unten).
- **`make gates`, Durchstiche, `stempel-check`:** `stempel-check` am Stand der Verifikation erfüllt; Gate-Lauf und
  Durchstiche an der Closure.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-399-review.md`.
- **Doku bei öffentlichem Vertrag:** erfüllt (`harness/sensors/integration-test.md`, `harness/sensors/durchstich.md`,
  `docs/referenzanwendung/registry-text-upgrade.md`), mit Befund V-3.
- **Closure-Notiz, Register, Risiken mit Ausgang:** offen, Closure.

DoD gegen „Ausdrücklich NICHT“: Kein Hauptcode geändert (`git diff main..HEAD -- '*/src/main/*'` leer), kein
`@Suppress`, kein neuer E2E-Fall. Abweichung: Die DoD-Zeile 1 kennt als Ausgang neben der Integration allein „E2E mit
Träger slice-389“; die drei Fälle von `AuditVerifier…` gehen an die Unit-Stufe mit Träger slice-393. Das ist im Plan
begründet und im Auftrag so angenommen; die Closure-Notiz nennt es als Abweichung von der DoD.

## Review-Befunde

- **F-1 behoben.** `PostgresRecalculationStandUpgrade` hat vier Integrationsfälle in
  `BerechnungsstandUpgradeIntegrationTest` (Konflikt offener Aufträge in drei Status, historische Cursor, fehlende
  Quittung, vorinstallierte Zieltabelle, vorhandener Zielname); `PostgresRecalculationDurchstichTest` 2 liegen als
  `AuftragsspeicherUpgradeIntegrationTest` in der Integration. Der Anteil des Adapters am verbleibenden Fall
  „d migrate …“ (Installation erhält alte Aufträge, zweite Installation weist mit „Offener Auftrag … Abschluss …“ ab)
  steht im ersten und zweiten Integrationsfall.
- **F-2 teilweise behoben.** slice-393 nennt die drei Fälle von `AuditVerifier…` in §1 namentlich. Für den umgestuften
  Fall „d migrate …“ ist kein Träger eingetragen: V-1.
- **F-3 behoben.** `harness/sensors/integration-test.md` nennt beide Modulkopien und die zwei ganzen Kopien.
- **F-4 behoben.** §6 nennt Fixtures und Fälle getrennt und die Unit-Fälle von `PrincipalIdentityDurchstichTest`.
- **F-5:** keine Aktion; Hashes gleich (Läufe).

## Prüfpunkte

1. **Abdeckung beim Umzug, Stichprobe gegen `git show main:`** (Zusicherungen Zeile für Zeile, ohne Befund außer V-4):
   - `BerechnungsstandUpgradeIntegrationTest` 4 gegen `RecalculationStandUpgradePostgresTest`: jede Zusicherung zu
     Aufträgen, Cursor, Markern, Tabelle und Meldung unverändert; entfallen sind allein Werte des Objekts und
     Ereignisse, wie in der Satztabelle des neunten Teils begründet. Statt
     `Referenzschema.installRecalculationStands` ruft der Fall
     `PostgresRecalculationStandUpgrade.install` direkt; der Einstieg der Referenzanwendung bleibt im E2E-Fall.
   - `AuftragsspeicherUpgradeIntegrationTest` 2 gegen die zwei Fälle von `PostgresRecalculationDurchstichTest`: Rümpfe
     gleich, Aufbau über Paare, Migrationspaare und Altformen. Katalogvergleich: V-4.
   - `PostgresCounterStoreIntegrationTest` (erster Teil): Zusicherungen identisch.
   - `PostgresOutboxStoreIntegrationTest` (erster Teil): identisch, eine Zusicherung aus `assertAll` gelöst.
   - `ObjektUndRelationsspeicherIntegrationTest` (zweiter und dritter Teil): identisch, dazu die drei des
     hinzugezogenen Falls aus `DurchstichTest`.
   - `PostgresRecordMigrationIntegrationTest` (fünfter Teil): Zeitpunkte über eine gleichwertige Hilfsfunktion,
     Katalog in zwei Teile getrennt, Zieldokumente als Map — wie in der Satztabelle begründet.
2. **Zeile „Umgestellte Adapter“:** trägt (siehe DoD). Kein `I P`-Fall liegt ohne Integrationsfall für den Anteil des
   Adapters allein im Durchstich; ohne eingetragenen Träger liegt einer (V-1).
3. **Kopie `ddl/auftrag-historisch/quelle/registry-text-v2.yaml` gegen Nr. 8 a):** V-2.
4. **Stempel:** gültig (Läufe).
5. **Mutation:** siehe Läufe.

## Befunde

| ID | Klasse | Befund | Stelle | Auflage |
|---|---|---|---|---|
| V-1 | MEDIUM | Der Fall „d migrate erhaelt alte Auftraege …“ führt die Inventur als `I P`; slice-399 stuft ihn zu E2E um und lässt ihn im Durchstich, nennt aber keinen Träger, und slice-389 trägt ihn nicht ein. Dessen DoD verlangt, dass jede Klasse der Inventur mit anderer Stufe den Quellsatz verlassen hat; `RecalculationStandUpgradePostgresTest` steht dort als `I P 5`. Dieselbe Klasse wie Review F-2 („Träger genannt, beim Träger nicht eingetragen“), hier ohne Nennung. | Plan §3 Neunter Teil, „bleibt im Durchstich, Stufe E2E“; Plan von slice-389 §2, §3 „Abgleich mit der Inventur“ | Vor der Closure: Träger slice-389 in §3 nennen und in slice-389 eintragen (Fall, Umstufung, Grund Worker). Abdeckung der Klasse: Außer diesem Fall und den drei von `AuditVerifier…` weicht kein Fall von der Inventur ab (Abgleich aller 35 Klassen). |
| V-2 | MEDIUM | `auftrag-historisch` ist weder aus Testtypen mit dem Adapter abgeleitet noch die ausgelieferte Ressource des Adapters, die beiden Formen von Nr. 8 a); die Ableitung schneidet die Tabelle textuell aus einer Kopie einer Testressource der Referenzanwendung. Der fünfte Teil des Plans nennt genau diese Form „eine neue Form der Ableitung und damit eine Festlegung über den Slice hinaus (Architect)“; der neunte Teil nutzt sie ohne Änderung der Spezifikation. Sachlich gehalten ist sie: `DurchstichAltformTest` hält die Kopie Byte für Byte, die Generator-Einheit beide DDL. | `DdlFixtureQuellen.auftragHistorisch`; `SPEC-542` Anm. 10 Nr. 8 a) | Vor der Closure: Architect nimmt das eingefrorene Schema aus einer gekoppelten Kopie in Nr. 8 a) auf (mit Historienzeile), oder der Plan hält die Abweichung als Befund mit Träger fest. Kein Code-Lauf nötig. |
| V-3 | LOW | Die Sensor-Beschreibung sagt „Jeder Fall, den die Inventur der Teststufen als Integration der Persistenz führt, liegt in dieser Einheit“; vier solche Fälle liegen im Durchstich (V-1, slice-393). Ebenso widerspricht im Plan der Absatz nach „Offen:“ („eine Trägerzuweisung an slice-389 oder slice-393 haben sie nicht“) dem neunten Teil (Träger slice-393). | `harness/sensors/integration-test.md` vorletzter Absatz; Plan §3 nach „Offen:“ | Satz auf die Umstufungen einschränken; Planabsatz angleichen. |
| V-4 | LOW | Der eigene Katalog von `AuftragsspeicherUpgrade…` vergleicht Spalten, Constraints und Indizes ohne Kollation, Identität, Generierung, `convalidated`, `indisvalid`/`indisready` und Tabellenart, die `RegistryTextUpgrade.catalogDigest` hielt; die Satztabelle nennt den Ersatz, nicht die engere Menge. | `AuftragsspeicherUpgradeIntegrationTest` `KATALOG` | Felder nachziehen oder die engere Menge in der Satztabelle nennen. |
| V-5 | LOW | `referenzanwendung/src/durchstich/resources/schema/recalculation-job-legacy.sql` hat außer der Kopplung keinen Nutzer mehr; frühere Teile haben solche Ressourcen verschoben statt kopiert. | `referenzanwendung/build.gradle.kts` `processTestResources`; `DurchstichAltformTest.GANZE_KOPIEN` | Ressource verschieben und Kopplung auf `registry-text-v2.yaml` beschränken, oder in Folge-Slice. |

## Verdikt

**Bestanden mit Auflagen.** Der Code erfüllt die DoD; kein Abdeckungsverlust in der Stichprobe, Stempel gültig, die
Mutation am Upgrade des Berechnungsstands ist rot. V-1 und V-2 sind Dokument- bzw. Spezifikationsnachträge ohne
Code-Änderung und gehören vor die Closure; V-3 bis V-5 sind nicht blockierend.

**Auflagen an die Closure:**

1. V-1 und V-2 erledigt; eine Nachschau des Diffs genügt, kein erneuter Lauf.
2. `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` auf dem Stand nach `main` grün, darin
   `RecalculationStandUpgradePostgresTest` 1 und `AuditVerifierDurchstichTest` 12 Fälle.
3. `make stempel-check` auf diesem Stand ohne Einheit ohne gültigen Stempel.
4. Closure-Notiz: Abweichung der DoD-Zeile 1 (Ausgang Unit mit slice-393), Lerneintrag zur Klasse aus F-2/V-1,
   Beobachtungs-Register, Ausgang je Risiko aus §6.
