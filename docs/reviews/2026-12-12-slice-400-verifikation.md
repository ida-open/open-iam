# Verifikation: slice-400 — 2026-12-12

**Gegenstand:** slice-400, Zweig `slice-400`, Stand `099f5ed71` (Basis `4c43853fa` auf `main`; `main` trägt
seither allein Plandokumente von slice-401 und [ADR-0106](../plan/adr/0106-steuerbare-uhr-im-testkit.md), keine Datei
dieses Diffs).

**Prüfgrundlage:** DoD und §3 des Plans, `SPEC-446` Nr. 2 und Nr. 3 h), i), Review von slice-400 (F-1 bis F-3),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

- `make gates` (MemoryMax=12G), Arbeitsbaum `slice-400`: Exit 0; `stempel-check: Selbstprobe und Stempel gueltig`;
  contract-test 556 Fälle PASS.
- `make integration-test` (8G), Arbeitsbaum `slice-400`: Exit 0, 4 Einheiten PASS; die Einheit der Persistenz per
  gültigem Stempel übernommen.
- Mutation 1, `require(...)` in `connectionFor` entfernt (6G, Wegwerf-Arbeitsbaum): rot, allein der Gegenfall mit
  „get auf blf_allowlist über blf-security … nothing was thrown“; die 12 übrigen Fälle grün.
- Mutation 2, `provisioningRecords` aus `recordStores` entfernt (6G, Wegwerf-Arbeitsbaum): rot,
  `AustrittUeberAlleModuleTest` mit `iam_provisioning_order` erwartet 0, ist 1.

Mutation 2 lief über `tools/repo/durchstich.sh` mit `--tests "*AustrittUeberAlleModuleTest"`, nicht als Durchstich.
Der Wegwerf-Arbeitsbaum ist entfernt, keine Compose-Projekte stehen. Die Durchstiche sind nicht gefahren (Closure).

Hinweis zum ersten Gate-Lauf: Sein Protokoll war mit dem Lauf eines anderen Arbeitsbaums vermischt; der Lauf wurde in
ein eigenes Protokoll wiederholt, das allein `slice-400` nennt. Der erste Lauf hinterließ eine geänderte
`stempel/test-blf-testing-jdk21.abdeckung` (ein Zweigbit in `TenantRegistryContractKt`, Stichprobe); nach dem
zweiten Lauf ist der Arbeitsbaum sauber.

## DoD

- **Nr. 2 im Speicher, Gegenfall je Operation, Mutation:** erfüllt. `SatzspeicherTabellen` prüft sieben Operationen
  auf `blf_allowlist` und `blf_outbox`; Mutation 1 rot.
- **Komposition je Modul, Austritt über alle Module, Mutation:** erfüllt. `Basiskomposition.recordStores` mit sechs
  Speichern; `AustrittUeberAlleModuleTest`; Mutation 2 rot. Der grüne Lauf des Falls kommt an der Closure.
- **`make gates` grün:** erfüllt. Durchstiche und `stempel-check` auf dem Stand nach `main`: Closure.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-12-slice-400-review.md`.
- **Doku bei öffentlichem Vertrag:** erfüllt (KDoc `PostgresRecordStore`; `harness/README.md` §Sensors,
  `harness/sensors/durchstich.md`, `harness/sensors/integration-test.md`).
- **Closure-Notiz, Register, Risiken mit Ausgang:** offen, Closure.

DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“: keine Zeile sagt zu, was dort ausgeschlossen ist (der
Konstruktor ohne Modulressourcen bleibt, kein Aufrufer des Löschlaufs). Ohne Befund.

## Review-Befunde

- **F-1 behoben.** `PostgresRecordValuesDurchstichTest` bindet zusätzlich `durchstich-record-values`; die Ressource
  deklariert alle sechs Tabellen, die der Fall im Mandantenpfad über den Speicher anspricht
  (`blf_record_values_optional`, `_correlation_marker`, `_rank_order` sind Indexnamen). Grünen Beleg liefert
  `make durchstich` an der Closure.
- **F-2 behoben.** `harness/README.md` §Sensors nennt „Austritt“, `harness/sensors/durchstich.md` beschreibt den Fall.
- **F-3 behoben.** Der Speicher ohne Modulressourcen führt dieselben sieben Aufrufe auf `blf_outbox` ohne Ausnahme aus;
  damit weist auf `blf_outbox` allein die Deklaration ab.

## Mandantengrenze

- `connectionFor` prüft im Mandantenpfad nach Präfix und Geltungsraum die deklarierte Tabelle, vor jedem Zugriff;
  alle sieben Operationen laufen hindurch, `eraseTenant` erreicht über `RecordErasure` allein deklarierte Tabellen.
- `src/main` baut `PostgresRecordStore` allein mit Modulressourcen (`Basiskomposition.moduleRecords`,
  `BlfModelComposition` mit `blf-catalog`). Abgleich der Tabellen-Literale im Hauptcode der sechs Module gegen ihre
  Ressource: jedes Literal außerhalb der Ressource ist ein Indexname. Kein Speicher erreicht eine fremde Modultabelle.
- Die Mandantentrennung selbst (`tx.jdbc(tenantId)`) ist unverändert.
- Grenze: Der Konstruktor ohne Modulressourcen bedient weiter jede Tabelle; Aufrufer allein in Testquellsätzen
  (benannt in §3, Risiko in §6).

## Verdikt

**Bestanden, ohne blockierenden Befund.**

**Auflagen an die Closure:**

1. `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` auf dem Stand nach `main` grün; darin
   `AustrittUeberAlleModuleTest` und `PostgresRecordValuesDurchstichTest` (F-1).
2. `make stempel-check` auf diesem Stand ohne Einheit ohne gültigen Stempel.
3. Merge mit slice-399 nach §6: der umgezogene `PostgresRecordValuesDurchstichTest` bekommt die Bindung an
   `durchstich-record-values` samt Modulkopie.
4. §6-Risiko „Konstruktor ohne Modulressourcen“ bekommt einen Ausgang (Träger benannt oder weiter offen).
5. Closure-Notiz mit Lerneintrag (Klasse aus F-1 wiederholt sich: Durchstich-Fall außerhalb des Schnitts),
   Beobachtungs-Register.
