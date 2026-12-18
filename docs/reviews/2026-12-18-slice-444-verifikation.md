# Verifikation für Slice 444 vom 2026-12-18

**Review-Art:** Verifikation — DoD und Entscheidungen des Plans gegen Code und Spezifikation (Modul 11).

**Gegenstand:** `29ee51f39` auf Zweig `slice-444`, Diff `f478e07e3..29ee51f39` (Basis ist `git merge-base HEAD main`).
Das Code-Review `6318df5fa` entstand parallel und ist weder gelesen noch geprüft.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- slice-444 §1 bis §8 am Stand `29ee51f39`: Stellen Nr. 1 bis 13, „Ausdrücklich NICHT“, DoD, Datei-Tabelle,
  Entscheidungen des Architects, geschlossene Mengen, akzeptierte Negative, Umsetzung je Nummer, Fall → Ziel, §6.
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- `SPEC-253` Nr. 4 f) und g), `SPEC-255` Nr. 3, `SPEC-300` Nr. 3 b), `SPEC-354`, `SPEC-440` Nr. 6 h), `SPEC-041` e),
  g) (4), h), `SPEC-386` Nr. 6, `SPEC-401` Nr. 3 c), `SPEC-462` Nr. 1 a), Nr. 4, Nr. 6 e), `SPEC-486` Nr. 1 a),
  `SPEC-513` Anm. 6 Nr. 3, `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md);
  `AGENTS.md` §3.7, §3.8, §6; `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Spec-Review `2026-12-18-slice-444-spec.md`; Belege des Implementers in Commits und unter `.harness/state/`.

---

## Laufbelege

Selbst gefahren, nicht aus dem Plan übernommen:

- **Gate-Nachweis.** `.harness/state/gates-passed.head` nennt `29ee51f39`; `tools/harness/working-tree-hash.sh` im
  sauberen Arbeitsbaum ergibt `f0c592cc…ce1bf`, gleich `gates-passed.diffsha`. `make gates` deckt `29ee51f39`; danach
  kamen allein Review-Reports unter `docs/reviews/`. `main` ist seit der Basis um drei Commits weiter (eine neue ADR
  und ihr Träger-Slice), ohne eine Datei dieses Diffs.
- **`make stempel-check`** (3 GB) Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49 stempelbaren Einheiten
  übernommen. Keine Zeile nennt eine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make umzugsbilanz`** (3 GB) Exit 0: Basis `f478e07e3`, Fälle 3062 → 3065, bilanzpflichtig 1, Befunde 0; Hinweis
  „Ziel haelt alles“ für den umbenannten Fall von Nr. 9. Die drei neuen Fälle sind die von Nr. 6, 10 und 13.
- **`make spec-abdeckung`** (3 GB) Exit 0, „0 Befunde“; die erzeugte Matrix ist gleich der eingecheckten, der
  Arbeitsbaum blieb sauber.
- **Mutationen** in einer Wegwerfkopie von `29ee51f39` (`git archive`), ein Lauf `:blf-catalog:test` mit den Klassen
  `FreigabenachweisTest`, `SchemaQueryTest`, `SnapshotComparatorTest` unter `MemoryMax=6G`, vorher 9 GB verfügbar und
  kein anderer schwerer Lauf:
  - M-8 (`PackageApprovals` mit `require` statt `InitializationFailed`): rot, „eine INSTALLATION_ID ausserhalb der Form
    nimmt die Komposition nicht an“ (`IllegalArgumentException`).
  - M-4 (`SchemaQuery.checkForm` öffnet bei einer Kennung ohne Form erst eine Transaktion, dann `TENANT_UNKNOWN`):
    rot, „ohne Mandant oder mit ungültiger Kennung entsteht keine Transaktion“ an `assertEquals(0, executions)`.
  - M-5 (`SnapshotComparator` ohne `isNotEmpty()` vor dem Versionsvergleich): rot, „gleiche version ist kompatibel mit
    leerer Liste, ohne version zählt der Inhalt“ an der zweiten Hälfte, dazu jeder Fall mit leerer `version`.
  - Die Kopie ist entfernt.

## Orakel je Nummer

| Nr. | Festlegung am Stand | Fall und Rechnung | Ergebnis |
|---|---|---|---|
| 1 | f) (1), (2): Provider ist Deklaration seines Typmoduls; Feldpfad `Class.getName` bzw. `TypeModuleProvider` | drei Fälle prüfen Code und `startsWith("<Pfad>: ")`; `TypeModuleProvider` beim ServiceLoader, sonst `javaClass.name` | stimmt |
| 2 | f) (3): Meldung beginnt mit Feldpfad und `: `, Wortlaut frei | Volltexte entfallen; `assertRejections` prüft Code und Präfix (`two_constructors`, `java_ambiguous`, `java_mismatch`) | stimmt |
| 3 | f) (4): kleinster Feldpfad, kein Folgefehler | `decimal_missing.a` vor `range_bad.a` in beiden Reihenfolgen; `identity.GivenName` statt `identity`, `follow_b.1st` statt `follow_a.to_b` | stimmt |
| 4 | `SPEC-300` Nr. 3 b): ohne Form `TENANT_UNKNOWN` vor der Transaktion | `a b` und leer → `TENANT_UNKNOWN`, `executions` 0; M-4 rot | stimmt |
| 5 | `SPEC-255` Nr. 3: gleiche, nicht leere `version` kompatibel; leere nach Inhalt | `sha256:x` gleich → `COMPATIBLE` leer; leer mit verschiedenem Inhalt → `INCOMPATIBLE`; leer gleich → `COMPATIBLE`; M-5 rot | stimmt |
| 6 | `SPEC-440` Nr. 6 h): nicht lesbare Zeile, Ausnahme ohne Code beim Schreiber, keine Instanz | `EventTrigger.of` → `UnreadableEvent` mit `field` `identityId`; `start` mit `change` `MOVED` → `UnreadableEvent`, `rows` leer in der Transaktion | stimmt |
| 7 | `SPEC-041` g) (4): Verweigerung der Policy ohne Ereignis nach h) | Fall unverändert; `DefaultAuthorizationStep` wirft bei `DENY` `BlfException(ACCESS_DENIED)`, `AuditedAuthorizationRejection` nur bei Ladeabweisung und `IDENTITY_CONTEXT_MISMATCH` | stimmt |
| 8 | `SPEC-354`: `INSTALLATION_CONFIGURATION_INVALID` bei der Initialisierung | `InitializationFailed` mit `parameter` `INSTALLATION_ID`; `""`, `a b`, 65 Zeichen abgewiesen, 64 angenommen; M-8 rot | stimmt |
| 9 | `SPEC-486` Nr. 1 a) mit `SPEC-301` Nr. 6 a), Abfrage frei | drei Mandanten mit je einer Instanz (`accept` prüft den Zustand nicht, also drei Zeilen); allein `c-t1` ändert sich | stimmt |
| 10 | `SPEC-462` Nr. 6 e): eine Arbeit hält die andere nicht auf, Worker endet nicht | je zwei Aufrufe beider Arbeiten bei Fehler der einen, `lastFailure` gesetzt, alle mit `AllTenants` | stimmt |
| 11 | `SPEC-401` Nr. 3 c) mit `SPEC-386` Nr. 6 | Sperrfolgen `ADVANCE, tenant, ledger, SHARED, tenant, ledger` bzw. `SHARED, tenant, ledger`; Rechtestand unverändert; Limit gemeinsam | stimmt; Rest F-1 |
| 12 | `SPEC-462` Nr. 4 (`UUID`) | Deklaration der Spezifikation weist `given_name` ab; Gegenproben `TEXT` je Feld | stimmt |
| 13 | `SPEC-462` Nr. 1 a): Prüfung bei Übergabe und Aktivierung, nicht beim Laden und Lesen | Altstand geladen und beim Aktivieren eines anderen Pakets gelesen; neue Version `PROCESS_DEFINITION_INVALID`; aktive Stände unverändert | stimmt |

**Geschlossene Mengen gegen den Bestand:**

- Nr. 4: Jede Stelle mit `TENANT_CONTEXT_MISSING` aus einem `String`-Mandanten (`SchemaQuery`, `RulePackageCatalog`,
  `ObjectComponent`, `ProcessInstanceQueries`) prüft `TenantId.isValid` vor der Transaktion; `DefaultAuthorizationStep`
  wie im Plan. `BrokerDelivery` nimmt den Mandanten des Brokers, keinen `SecurityContext`. Die IAM-Kerne nehmen
  `ProcessCommandContext` mit `TenantId`. Stimmt.
- Nr. 8: `PackageApprovals`, `BrokerIntakeBinding`, `AuditJson`, `PostgresAuditChain` wie im Plan; dazu liest
  `AuditChainVerification` der Referenzanwendung eine Installationskennung aus der Umgebung (F-3).
- Nr. 13: `checkCreationPaths` allein in `checkedPackage` (Übergabe) und in der Aktivierung. Stimmt.
- Nr. 1: Fehlerwege ohne `typeId` mit Feldpfad nach f) (2) in den drei Provider-Fällen und in „eine Klasse ohne
  Annotation oder mit ungültiger typeId nennt den Klassennamen“. Stimmt.

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Entscheidung je Nr. 1 bis 13, Spezifikation ohne ADR und Slice | erfüllt | §3; Hunks in `SPEC-253`, `-255`, `-300`, `-440`, `-041`, `-401`, `-462` (zwei), Historie; kein ADR- oder Slice-Verweis im neuen Text |
| Angleichung: Hauptcode und Fälle, Tags, KDoc ohne Ist | teilweise | Orakel oben stimmt je Nummer; der dritte Fall von Nr. 11 nennt ein Ist ohne Festlegung (F-1) |
| Mutation Nr. 8 rot im eigenen Arbeitsbaum | erfüllt durch diese Verifikation | M-8 rot; ein Beleg des Implementers liegt nicht vor (F-2) |
| `make gates`, Stempel, `make spec-abdeckung` | erfüllt | Nachweis deckt `29ee51f39`; `make stempel-check` Exit 0; Matrix gleich, 0 Befunde |
| Review | liegt vor | Spec-Review `2026-12-18-slice-444-spec.md`; Code-Review `6318df5fa` parallel |
| Doku-Update | erfüllt | Spezifikation mit Historie; kein weiterer öffentlicher Vertrag berührt |
| Closure-Notiz, Register, Risiken, Wellen-Paarungen | offen | Closure; §6 Risiko 1 eingetreten (Stempel geändert), Risiko 3 ohne Umzug (Gates grün) |

Kopf und Datei-Tabelle gegen `git diff --stat`: Jede geänderte Datei steht in einer Zeile (Hauptcode allein
`PackageApprovals`, Testquellen der drei Module, Spezifikation, Matrix, Stempel); `docs/plan/adr/` bleibt unberührt,
wie die akzeptierten Negative sagen. Die geschärften Stellen im Kopf decken sich mit den Hunks.

Abgleich der DoD mit „Ausdrücklich NICHT“: Keine DoD-Zeile sagt `RelationChanged.v2`, eine Formprüfung in
`DefaultAuthorizationStep.resolve`, Fälle in `blf-engine`, Persistenz oder Keycloak-Connector oder eine Änderung des
Lastenhefts zu. Die zwei zusätzlichen Tags an `TypeRegistryInvalidTest` sind dort als Ausnahme benannt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Das KDoc nennt ein Ist ohne Festlegung: Nach mehr als `transactionAttempts` Moduswechseln endet der Schritt mit `CONFLICT`. `SPEC-401` Nr. 3 c) sagt allein, dass der Neubeginn nicht gegen `TRANSACTION_MAX_ATTEMPTS` zählt; die Grenze nennt keine Stelle, kein Slice in `open/` trägt sie. | DoD §2 Angleichung; §5 „Jede der dreizehn Nummern hat einen Träger außerhalb des Codes“ | `ProcessKernelTest` · „das ist Ist ohne Zusage der Spezifikation“; `ProcessKernel.applyWithRights` · `if (++changes > transactionAttempts)` | ja — Lesen von KDoc und `SPEC-401` Nr. 3 c) | Ist im KDoc neben der Festlegung |
| F-2 | LOW | Die DoD verlangt, dass die Mutation von Nr. 8 rot gesehen wird; Plan, Commits und Bericht nennen keinen Lauf. Belegt ist sie erst durch M-8 dieser Verifikation. | DoD §2 Angleichung | Slice-Plan §3 Nr. 8 · „Mutation (`require` zurück) rot“ | ja — M-8 | Behauptete Mutation ohne Beleg |
| F-3 | INFO | Die geschlossene Menge Nr. 8 nennt `AuditChainVerification` nicht, obwohl die Referenzanwendung dort `OPENIAM_AUDIT_VERIFY_INSTALLATION_ID` liest. Es ist ein Betreiberwerkzeug mit eigenem Ausgang (`NOT_EXECUTED`, Exit 2), keine Initialisierung der Komposition. | §3 geschlossene Mengen | `AuditChainVerification.kt` · `required(readEnv, "OPENIAM_AUDIT_VERIFY_INSTALLATION_ID")` | ja — Lesen | Geschlossene Menge ohne Betreiberwerkzeug |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Spezifikation: Hunks gegen Entscheidungen, keine Abwärtsverweise, Historie | geprüft, ohne Befund |
| `PackageApprovals` gegen `SPEC-354` und das Muster in `BrokerIntakeBinding` | geprüft, ohne Befund |
| Fälle von `blf-catalog` (Nr. 1 bis 5, 7, 8, 13): Tags, KDoc, Rumpf | geprüft, ohne Befund |
| Fälle von `blf-process` (Nr. 6, 9, 10, erste zwei von Nr. 11), `ProcessKernelFixture` je Mandant | geprüft, ohne Befund |
| `RuleCheckerTest` (Nr. 12): KDoc gegen Rumpf und Hilfsfunktion `process` | geprüft, ohne Befund |
| `ProcessWorkerTest`: Warten ohne Wanduhr, Grenze über `@Timeout` | geprüft, ohne Befund |
| Fall → Ziel und Umzugsbilanz | geprüft, ohne Befund |
| Stempel nach `AGENTS.md` §3.8 | geprüft, ohne Befund |
| E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7 | geprüft, keiner |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Ist im KDoc neben der Festlegung · Behauptete Mutation ohne Beleg · Geschlossene
Menge ohne Betreiberwerkzeug

## Verdikt

**Merge-blockierend:** ja, allein F-1. Für die Grenze der Moduswechsel von Nr. 11 sind die DoD-Zeile „kein KDoc
nennt mehr ein Ist neben der Festlegung“ und der Closure-Trigger nicht erfüllt. §3 (Umsetzung je Nummer, Review F-4)
lässt das Ist bewusst stehen, die DoD ist nicht angepasst. Die Spezifikation ist das Zielbild: Die Reaktion
entscheidet der Architect in `SPEC-401` Nr. 3 c), danach folgen Code oder Fall der Festlegung. Der Wechsel zurück auf
die erhöhende Sperre folgt schon aus `SPEC-386` Nr. 6, offen ist allein die Grenze. Die übrigen zwölf Nummern und der
Rest von Nr. 11 sind belegt. F-2 ist mit M-8 erledigt und gehört in die Closure-Notiz; F-3 ist ein Hinweis.

**E2E an der Closure:** nein. Kein Pfad des Diffs liegt unter `referenzanwendung/`, im Rahmen nach `SPEC-513` Anm. 6
Nr. 3 (`build-logic/`, `gradle/`, `tools/repo/gradle.sh`, `*.mk` und weitere) oder in den Skripten der E2E-Targets.
Die Stempel `stempel/test-referenzanwendung-*` liegen unter `stempel/`; der Hauptcode in `blf-catalog` ist kein
Auslöser nach Nr. 7.

**Übergabe:** an den Planner; F-1 an den Architect (Satz in `SPEC-401` Nr. 3 c)), danach Nachverifikation allein
dieser Stelle. Die Finding-Klassen gehen in §7 und von dort ins Beobachtungs-Register.
