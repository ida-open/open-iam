# CO-008: Gebaute Abweichungen des Durchstichs (Sammel-Carveout)

**Status:** Aktiv.

**Datum angelegt:** 2026-12-02. **Letzte Prüfung:** 2026-12-03.

**Betroffenes Gate:** keines; kein Gate ist rot. Ausgenommen ist die Konformität des Codes gegen die Spezifikation. Die
Abweichungen fangen heute allein Review und Verifikation (`.harness/skills/reviewer.md`); kein Gate hält sie.

**Geltungsbereich:** die Code-Stellen der Tabelle unten in `blf-api`, `blf-model`, `blf-engine`, `blf-process`,
`blf-rules`, `blf-catalog`, `blf-persistence-postgresql`, `open-iam-provisioning`, `open-iam-access`,
`open-iam-connector-keycloak` und in Schema und Basiskomposition der Referenzanwendung.

**Folge-Slice:** je Punkt in der Tabelle:
[`slice-048`](../planning/done/slice-048-mandantenbindung-und-verbote-am-keycloak-ziel.md),
[`slice-051`](../planning/done/slice-051-provisionierung-schreibt-ihr-audit.md),
[`slice-052`](../planning/done/slice-052-signaturen-der-persistenz-ports.md),
[`slice-054`](../planning/done/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md),
[`slice-055`](../planning/done/slice-055-audit-ereignis-nach-der-spezifikation.md),
[`slice-057`](../planning/open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md),
[`slice-059`](../planning/open/slice-059-werte-und-typen-der-datenhaltung.md),
[`slice-060`](../planning/done/slice-060-konto-und-sollzustand-der-provisionierung.md),
[`slice-062`](../planning/open/slice-062-pruefungen-von-kern-und-regelpaket.md),
[`slice-065`](../planning/done/slice-065-keycloak-ziel-fuehrt-alle-arten-der-zuordnung.md),
[`slice-066`](../planning/done/slice-066-freigabenachweis-der-regelpakete.md),
[`slice-071`](../planning/done/slice-071-eventwriter-fuer-die-ereignisse-der-module.md),
[`slice-072`](../planning/done/slice-072-hintergrundarbeit-der-iam-module.md),
[`slice-073`](../planning/open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md),
[`slice-083`](../planning/done/slice-083-rueckrufpruefung-des-keycloak-ziels.md),
[`slice-108`](../planning/done/slice-108-spec-luecken-aus-dem-review-von-slice-065.md),
[`slice-107`](../planning/done/slice-107-pflichtfaelle-von-tgt-ct-14-und-prov-e2e-022-als-code.md),
[`slice-110`](../planning/done/slice-110-kanonische-base64-form-im-freigabenachweis.md),
[`slice-113`](../planning/done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md),
[`slice-116`](../planning/done/slice-116-abgewiesene-entzuege-im-ergebnis-von-apply.md),
[`slice-118`](../planning/done/slice-118-standard-rolle-ausserhalb-der-positivliste.md);
Träger ohne Slice sind Zeilen der [Roadmap](../planning/in-progress/roadmap.md) (`wave-002-ports`,
`wave-005-iam`, `wave-006-adapter`).

**Abgedeckte Befunde:** [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md) R-1 bis R-23
ohne R-11, R-22 und R-24; F-16 und F-23. [Review der Closure](../../reviews/2026-12-02-wave-010-results.md) F-1 und F-2
als R-25 bis R-30. [Vorlage zur ADR-Annahme](../../reviews/2026-12-02-adr-annahme-wave-002.md) §5 als R-31 bis
R-33. [Review von `slice-054`](../../reviews/2026-12-02-slice-054.md) F-2 als R-34.
[Review von `slice-066`](../../reviews/2026-12-02-slice-066.md) INFO-6 als R-35.
[Review von `slice-060`](../../reviews/2026-12-02-slice-060.md) F-4 und der Review von `slice-107` als R-36 bis R-42,
[Review von `slice-106`](../../reviews/2026-12-02-slice-106.md) F-1 und
[Verifikation](../../reviews/2026-12-02-slice-106-verifikation.md) V-7 als R-43,
[Verifikation von `slice-060`](../../reviews/2026-12-02-slice-060-verifikation.md) V-1 als R-6b,
[Review von `slice-116`](../../reviews/2026-12-03-slice-116.md) F-8 als R-41b,
[Review von `slice-083`](../../reviews/2026-12-03-slice-083.md) F-3 als R-34b,
[Verifikation von `slice-055`](../../reviews/2026-12-03-slice-055-verifikation.md) V-3 als R-14b.

Regeln: Baseline-Regelwerk `modul-07-carveouts.md` §Ziel-Form: Carveout — ein
Carveout braucht immer einen Auflösungs-Trigger **und** einen Folge-Slice.

---

## Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — technische Begründung, keine
„noch nicht geschafft"-Aussagen.

Bootstrap: Reifegrad Meilenstein M3 (Durchstich), unter M4 (Funktionsumfang). Es gibt kein Release (`wave-008-release`),
und der Code läuft allein gegen Testinstanzen aus Docker Compose ohne fremde Daten. Jede Stelle hat der Durchstich
gebaut, damit der Weg läuft; jede ändert ihr Folge-Slice ohnehin, eine Korrektur vorher baute sie zweimal.

**Maß:** Aufgenommen ist jeder Punkt, an dessen Stelle der Code anders handelt als die Spezifikation, gleich ob eine
Liste „benannt statt gebaut“ ihn führt. Was fehlt, ohne anders zu handeln, ist keine Abweichung; es trägt die Welle,
deren Zeile in der Roadmap den Gegenstand führt.

Wirkung über die Form hinaus haben R-4 (ein Konto bliebe nach dem Austritt aktiv) und R-6 (eine verlorene Anlage endet
in Quarantäne statt in der Erstübernahme). R-4 ist im Durchstich nicht erreichbar: `open-iam-identity` führt keinen
Übergang aus `ACTIVE`. Ein Schutz fällt still aus bei R-25 (ein Entzug einer `CLIENT_ROLE` oder `GROUP` endet
`VERIFIED`, das Recht bleibt im Ziel) und R-26 (ein Paket ohne Unterschriften wird aktiviert, gegen `THR-006` und
`THR-051`). R-25 ist im Durchstich nicht erreichbar, die Positivliste der Referenzanwendung führt allein `REALM_ROLE`;
R-26 läuft in jedem Durchstich, dort gegen eine Testinstanz ohne fremde Daten. Ihre Folge-Slices stehen deshalb früh in
der Reihenfolge der Roadmap. R-34 ist ein Schutz, der still ausfällt: Der Connector nimmt ein zurückgerufenes
Zertifikat an und sendet ihm seine Zugangsdaten (`THR-022`); im Durchstich läuft das gegen eine Testinstanz mit
selbstsigniertem Zertifikat ohne fremde Daten. `slice-083` folgt deshalb auf `slice-065`.

R-23 ist eine Abweichung erst, wenn [ADR-0072](../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) angenommen
und die Spezifikation nachgezogen ist; bis dahin ist der Punkt ein bedingter Teil dieses Carveouts.

## Auflösungs-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-07-carveouts.md`
§Ziel-Form: Carveout — konkret und prüfbar. „Wenn Zeit ist" ist kein Trigger.

Je Punkt der Tabelle: Er ist aufgelöst, wenn sein Folge-Slice in `done/` liegt und dessen Review die Stelle als konform
mit der Spec-Stelle belegt; die Geschichte vermerkt es. Für R-10b gilt der Punkt erst ab `SPEC-531` auf `main`,
aufgelöst ist er mit `slice-054` in `done/`. Für R-23 gilt der Punkt erst ab
„[ADR-0072](../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) Accepted und Spezifikation nachgezogen“,
aufgelöst ist er mit `slice-057` in `done/`. Wird
[ADR-0072](../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) abgelehnt oder ersetzt, geht R-15 an
`slice-059`, der `SPEC-454` Nr. 11 schon führt.
Für die Punkte mit einer Zeile der Roadmap als Träger (R-6b, R-34b, R-37, R-39, R-40, R-41b) gilt: aufgelöst, wenn die
Welle den Slice schneidet, der die Stelle ändert, und dieser in `done/` liegt, dessen Review die Stelle als konform
belegt. Nach `done/` geht der Carveout, wenn jeder Punkt aufgelöst ist.

## Geltungs-Konfiguration

Kein Gate führt die Ausnahme, und keine Code-Stelle nennt die Kennung: Die Stelle hält dieser Carveout, nicht der Code.
Zeilen nach Stand `d14d7a0`, R-25 bis R-30 nach `650f605`, R-34 nach `684b357`, R-35 nach `eb475f3`,
R-6b und R-36 bis R-42 nach `0b67ce4`, R-34b nach `0a278dac`, R-43 nach `ab81101` (aufgelöst nach `aebeba6`),
R-41 und R-41b nach `c760f40`.
„Grenze im Code“ sagt, ob eine KDoc-Zeile die Abweichung an der Stelle nennt. Die Tabelle ist zugleich die
Zuordnung Punkt → Ausgang für die Closure von `wave-010-durchstich`.

| Punkt | Quelle/Befund | Code-Stelle | Abweichung | Spec-Stelle | Folge-Slice | Grenze im Code |
|---|---|---|---|---|---|---|
| R-1 | `slice-039` §7 Nr. 13; Verifikation V-1, V-2 | `blf-engine` · `ObjectComponent.kt` Z. 144 `checkForm` | prüft die UUID-Form statt der Form nach `CORRELATION_ID_TOKEN_MAX_LENGTH` | `SPEC-494` | [`slice-062`](../planning/open/slice-062-pruefungen-von-kern-und-regelpaket.md) | ja, Z. 142 |
| R-2 | Verifikation `slice-039`, Nachtrag | `durchstich.sql` Z. 65, 219, 273 `correlation_id text` | Spalte ohne Längengrenze | `SPEC-042` h) | [`slice-059`](../planning/open/slice-059-werte-und-typen-der-datenhaltung.md) | nein |
| R-3 | `slice-039` §7 Nr. 14 | `blf-api` · `Persistence.kt` Z. 56 `class CauseSet` | allein der Principal als freie Art, ohne `origins` und `actors` | `SPEC-402` Nr. 1, 2 | [`slice-052`](../planning/done/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-4 | `slice-041` §3 Nr. 1 | `open-iam-provisioning` · `DesiredStateRecorder.kt` Z. 83 | Sollzustand stets `ACTIVE`, Lebenszyklus nicht gelesen | `SPEC-341` Nr. 1 a), `SPEC-225` Nr. 2, 3 | aufgelöst mit [`slice-060`](../planning/done/slice-060-konto-und-sollzustand-der-provisionierung.md) (Rest: `allowDelete`, R-37) | ja, Z. 46 |
| R-5 | `slice-041` §3 Nr. 3 | `open-iam-provisioning` · `ProvisioningOrder.kt` Z. 86 `PAIR_TABLE`; `durchstich.sql` Z. 185 | externe Kennung am Paar auch für Identitäten, ohne `everManaged` | `SPEC-451` Nr. 4, `SPEC-253` Nr. 10 | aufgelöst mit [`slice-060`](../planning/done/slice-060-konto-und-sollzustand-der-provisionierung.md) | nein |
| R-6 | `slice-041` §3 Nr. 8 | `open-iam-provisioning` · `OrderProcessor.kt` Z. 128 bis 129 | verlorene Anlage endet `QUARANTINED` mit `SCOPE_VIOLATION`; ohne `lockShared`, `recordCreation` | `SPEC-365` | aufgelöst mit [`slice-060`](../planning/done/slice-060-konto-und-sollzustand-der-provisionierung.md) für den Eigentumsnachweis und `recordCreation` (Rest: `lockShared`, R-6b; Grenzen bei vorhandenem `account` aus [`slice-114`](../planning/done/slice-114-nacharbeit-zu-konto-und-sollzustand.md): [`slice-125`](../planning/done/slice-125-eigentumsnachweis-bei-vorhandenem-account.md), Start-Trigger „ein Weg kann `account` schreiben“) | nein |
| R-6b | Verifikation `slice-060` V-1; `slice-041` §3 Nr. 8 | `open-iam-api` · `Provisioning.kt` Z. 134 `interface ApplySession` | der Port kennt `lockShared` nicht, der Keycloak-Connector sperrt gemeinsame Zielobjekte nicht (Mitglieder einer Gruppe, Zuordnungen eines Zielobjekts) | `SPEC-450` Nr. 6 g), `SPEC-137` Nr. 12 | Zeile `wave-006-adapter` der [Roadmap](../planning/in-progress/roadmap.md) („je Connector mit gemeinsamen Zielobjekten `lockShared` mit dem Pflichtfall `TGT-CT-13`“); kein Slice | nein |
| R-7 | `slice-041` §3 Nr. 10 | `blf-persistence-postgresql` · `PostgresStores.kt` Z. 457 `bind`, Z. 268 `get` | Werte als Text, Zeit in ms, JSON als Text; `get` sperrt keinen fehlenden Schlüssel | `SPEC-470` Nr. 4, `SPEC-446` Nr. 3 d) | [`slice-059`](../planning/open/slice-059-werte-und-typen-der-datenhaltung.md) | nein |
| R-8 | `slice-041` §3 Nr. 13; Restliste R-8 | `open-iam-provisioning` · `DesiredStateRecorder.kt` Z. 77 `?: return null` | ohne Wert des Abgleichsmerkmals entsteht kein Auftrag | `SPEC-340` Nr. 7 d) | aufgelöst mit [`slice-060`](../planning/done/slice-060-konto-und-sollzustand-der-provisionierung.md) (Rest: Connector bei `DISABLED`, R-39) | nein |
| R-9 | `slice-041` §3 Nr. 14; Review F-1 | `open-iam-provisioning` · `OrderProcessor.kt` Z. 131 `it !in ref.mapping.positiveList` | Positivliste nach Gleichheit von `TargetGrant` | `SPEC-452` Nr. 2 e) | aufgelöst mit [`slice-051`](../planning/done/slice-051-provisionierung-schreibt-ihr-audit.md) | nein |
| R-10 | `slice-041` §3 Nr. 15; Review F-10 | `open-iam-provisioning` · `OrderStateMachine.kt` Z. 11 `LEASE`, Z. 64 | Lease wird während der Bearbeitung nicht verlängert | `SPEC-119` Nr. 3 | aufgelöst mit [`slice-054`](../planning/done/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) | nein |
| R-10b | Restliste R-10 (Gruppengröße) | `open-iam-provisioning` · `OrderProcessor.kt` Z. 258 `GROUP_SIZE = 50` | feste Gruppengröße; Abweichung erst mit `SPEC-531` auf `main` | `SPEC-531` (bedingt) | aufgelöst mit [`slice-054`](../planning/done/slice-054-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) (bedingt) | nein |
| R-12 | `slice-042` §3; Review F-5 (a) | `blf-api` · `Process.kt` Z. 81 `class CommandRejected` | Abweisung als Ausnahme mit Ereignis statt nach Vertrag | `SPEC-401` Nr. 3 e) | [`slice-135`](../planning/done/slice-135-persistenz-ports-zaehler-audit-kette-und-commands.md) | nein |
| R-13 | `slice-042` §3; Review F-5 (b) | `blf-model` · `RulePackage.kt` Z. 118 `val COMMANDS` | Felder der Befehle als feste Tabelle statt aus `ProcessDeclarations` | `SPEC-457` | [`slice-052`](../planning/done/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-14 | `slice-042` §3; Review F-5 (c) | `open-iam-access` · `AssignmentGate.kt` Z. 164, 181 | `RoleAssignmentChanged.v1` ohne `validFrom` im Body; aufgelöst für `validFrom` im flachen Body in der Form nach `SPEC-268`, Rest als R-14b | `SPEC-465` Nr. 4 | [`slice-055`](../planning/done/slice-055-audit-ereignis-nach-der-spezifikation.md) | nein |
| R-14b | Verifikation `slice-055` V-3; `slice-055` §3 | `open-iam-access` · `AssignmentGate.kt` `changed`, Body der Nachricht | flacher Body statt Hüllform: kein `payload`, kein `aggregateVersion`, `occurredAt` als `Instant.toString()` neben `validFrom` nach `SPEC-268` | `SPEC-465` Nr. 1, 2 und 4 | aufgelöst mit [`slice-071`](../planning/done/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) | nein |
| R-15 | `slice-042` §3; Review F-5 (d) | `blf-process` · `ProcessKernel.kt` Z. 178 `records.find(tx, tenantId, TABLE, due)` | Übernahme fälliger Instanzen ohne `EXCLUSIVE` | `SPEC-454` Nr. 11 | [`slice-057`](../planning/open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) | nein |
| R-16 | `slice-042` §3; Review F-5 (e) | `open-iam-access` · `AssignmentGate.kt` Z. 111 `end` | `END_ASSIGNMENT` ohne Sperre der Identität; Sperre statt `assignmentRevision` | `SPEC-309` Nr. 3 a) | [`slice-057`](../planning/open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) | ja, Z. 45 |
| R-17 | `slice-042` §3 | `blf-process` · `ProcessKernel.kt` Z. 138, 177, 184 `toEpochMilli` | Zeit in ms, Kennungen und `UUID` als Text | `SPEC-454` Nr. 11, `SPEC-268` | [`slice-059`](../planning/open/slice-059-werte-und-typen-der-datenhaltung.md) | nein |
| R-18 | `slice-042` §3, Fortgeschrieben | `blf-api` · `Process.kt` Z. 41 `StepEvaluation.evaluate` | ohne Parameter `correlationId` | `SPEC-457` | [`slice-052`](../planning/done/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-19 | `slice-040` §3 | `blf-rules` · `RuleChecker.kt` Z. 99, 168 | `RULE_PACKAGE_REJECTED` für Gültiges außerhalb der gelesenen Teilmenge | `SPEC-460`, `SPEC-461` Nr. 1, 3 bis 5 | [`slice-062`](../planning/open/slice-062-pruefungen-von-kern-und-regelpaket.md) | teilweise: Z. 118 nennt die Teilmenge |
| R-20 | `slice-040` §3 | `blf-catalog` · `RulePackageCatalog.kt` Z. 184 `standContent` | Laden scheitert ohne Ereignis | `SPEC-041` i) | [`slice-062`](../planning/open/slice-062-pruefungen-von-kern-und-regelpaket.md) | nein |
| R-21 | `slice-040` §3 | `blf-engine` · `RecalculationRunner.kt` Z. 67 | andere Arbeit endet mit `SCHEMA_VALIDATION_FAILED` | `SPEC-486` | [`slice-062`](../planning/open/slice-062-pruefungen-von-kern-und-regelpaket.md) | nein |
| R-23 | `slice-042` §7 Nr. 2, `slice-044` Nr. 1; Nachtrag F-23 | `blf-process` · `ProcessKernel.kt` Z. 214 `is Step.ApplyCommand` | wertet beim Befehl nicht unter Sperre neu aus; Abweichung erst ab Annahme | `SPEC-462` Nr. 2 c) | [`slice-057`](../planning/open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) (bedingt) | nein |
| R-25 | Review der Closure F-1 a); `slice-041` §3 Nr. 7 | `open-iam-connector-keycloak` · `KeycloakTarget.kt` Z. 134, 136 `filter { it.kind == REALM_ROLE }`; `open-iam-provisioning` · `OrderProcessor.kt` Z. 131, 133 | allein `REALM_ROLE` gelesen und verglichen; Entzug anderer Art endet `VERIFIED` | `SPEC-452` Nr. 3, `SPEC-137` Nr. 8 | aufgelöst mit [`slice-065`](../planning/done/slice-065-keycloak-ziel-fuehrt-alle-arten-der-zuordnung.md) | nein |
| R-26 | Review der Closure F-1 b); `slice-040` §3 | `blf-catalog` · `RulePackageCatalog.kt` Z. 76 `submit`, Z. 125 `activate` | aktiviert ein Paket ohne Freigabenachweis und Unterschriften | `SPEC-041` a) bis e) | aufgelöst mit [`slice-066`](../planning/done/slice-066-freigabenachweis-der-regelpakete.md) | ja, Z. 55 |
| R-27 | Review der Closure F-2; `slice-039` Nr. 10 | Referenzanwendung · `Basiskomposition.kt` Z. 145 `AttributeDeclaration("given_name", …)`; `durchstich.sql`, `anzeigename.json` | Erweiterung von `identity` ohne Präfix `x_`, mit Pflichtattributen | `SPEC-253` Nr. 8 c) | [`slice-052`](../planning/done/slice-052-signaturen-der-persistenz-ports.md) | nein |
| R-28 | Review der Closure F-2; `slice-041` §3 Nr. 2 | `open-iam-provisioning` · `DesiredStateRecorder.kt` Z. 39 `typealias RolePermissions` | Zuordnungen aus einer Funktion der Komposition statt aus `permissions` | `SPEC-308` Nr. 1 a), `SPEC-253` Nr. 10 a) | aufgelöst mit [`slice-060`](../planning/done/slice-060-konto-und-sollzustand-der-provisionierung.md) (Rest: Form der Liste, R-36) | nein |
| R-29 | Review der Closure F-2; `slice-041` §3 Nr. 12 | `open-iam-provisioning` · `ProvisioningOrder.kt` Z. 35; `DesiredStateRecorder.kt` Z. 57 `causes`, Z. 139 `correlationId` | Auftrag ohne `causes`, `bindingId`, `subjectTypeId`, `subjectPersonIds`; neue `correlationId` | `SPEC-451`, `SPEC-119` Nr. 3 | aufgelöst mit [`slice-060`](../planning/done/slice-060-konto-und-sollzustand-der-provisionierung.md) | nein |
| R-30 | Review der Closure F-2; `slice-041` §3 Nr. 5 | `open-iam-connector-keycloak` · `KeycloakTarget.kt` Z. 181 bis 188 Zuordnung; Z. 195 blendet die Standard-Rolle allein beim Lesen aus | ordnet `default-roles-<realm>` zu, wenn die Vorgabe sie nennt | `SPEC-220` Nr. 6 a) | aufgelöst mit [`slice-048`](../planning/done/slice-048-mandantenbindung-und-verbote-am-keycloak-ziel.md) (Rest: Ausgang am Auftrag, `slice-108`) | nein |
| R-31 | Vorlage zur ADR-Annahme §5 | `open-iam-access` · `AssignmentGate.kt` Z. 174 `outbox.append` (Feld Z. 53) | hängt `RoleAssignmentChanged.v1` über `OutboxStore.append` an statt über `EventWriter`; aufgelöst für den Weg des Anhängens und den Aufruf des `ProcessStarter` mit der Zeile, Rest als R-31b. Lesen, Zustellen und Löschen sind nicht betroffen | [ADR-0021](../adr/0021-workflow-engine.md) Nr. 5 und 5 a), `SPEC-440` Nr. 6 h) | aufgelöst mit [`slice-071`](../planning/done/slice-071-eventwriter-fuer-die-ereignisse-der-module.md) | nein |
| R-31b | Verifikation `slice-071` V-2; `slice-071` §3 | `blf-process` · `EventTrigger.kt` `ROLE_ASSIGNMENT_CHANGED`; `blf-model` · `RulePackage.kt` `RulePackageReader`; `blf-rules` · `RuleChecker.kt` | das Ereignis `RoleAssignmentChanged.v1` legt mit passender Definition keine Instanz an: Reader und Checker tragen den Auslöser nicht (`PROCESS_DEFINITION_INVALID`); gebaut ist das Objekt aus der Nachricht (`typeId` `identity`) | `SPEC-005` Nr. 5, `SPEC-462` Nr. 2 | [slice-244](../planning/open/slice-244-prozessstart-aus-rollenzuweisung.md) in `wave-004-kern`. Aufgelöst bei `done/` mit Review der Ladeprüfung und der Instanz aus wirksamer Definition im lokalen Startpfad | ja, KDoc von `RulePackageReader` („Grenze“) |
| R-32 | Vorlage zur ADR-Annahme §5; Results F-14 | `blf-policy` · `GrantPolicy.kt` Z. 18; Referenzanwendung · `Basiskomposition.kt` Z. 90 | feste Zuteilung ohne Berechtigungsmodell, deny-by-default | [ADR-0043](../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 4, [ADR-0044](../adr/0044-vertrag-des-policy-ports.md) Nr. 1, `SPEC-384` | [`slice-073`](../planning/open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) | ja, Z. 15 |
| R-33 | Vorlage zur ADR-Annahme §5 | `open-iam-api` · `Provisioning.kt` Z. 143 `ProvisioningWorkPort`; `ProvisioningWorker.kt` Z. 12 | Worker hängt an einem Port je Modul statt an `IamBackgroundWorkPort` | [ADR-0060](../adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7, `SPEC-531` | aufgelöst mit [`slice-072`](../planning/done/slice-072-hintergrundarbeit-der-iam-module.md) | nein |
| R-34 | Review von `slice-054` F-2; `slice-054` §3 Nr. 1 | `open-iam-connector-keycloak` · `KeycloakTarget.kt` Z. 384 bis 386 `tls`: `TrustManagerFactory` `PKIX` ohne `PKIXRevocationChecker` | prüft den Rückrufstatus nicht und nimmt ein zurückgerufenes Zertifikat und einen nicht ermittelbaren Status an, ohne Abweichung `OFF` nach Nr. 11; verlangt ist `REQUIRE` | `SPEC-267` Nr. 7 a), `SPEC-293` | aufgelöst mit [`slice-083`](../planning/done/slice-083-rueckrufpruefung-des-keycloak-ziels.md) (Rest: `OFF` ohne den Weg nach Nr. 11, R-34b) | teilweise: Z. 50 nennt den Rückrufstatus als Grenze, nicht die Annahme und `REQUIRE` |
| R-34b | Review `slice-083` F-3; `slice-083` §1 | `open-iam-connector-keycloak` · `KeycloakTarget.kt` Z. 95 `val revocation` | `OFF` ist am Konstruktor ohne Begründung, Audit-Ereignis und Eintrag in `tlsDeviations` setzbar | `SPEC-267` Nr. 11 b) bis f) | Zeile `wave-006-adapter` der [Roadmap](../planning/in-progress/roadmap.md) („Sichtbarkeit des abgeschalteten Rückrufs“); kein Slice | ja, Z. 70 bis 71 |
| R-35 | Review von `slice-066` INFO-6; `slice-066` §6 | `blf-catalog` · `PackageApprovals.kt` Z. 230 `decode` (benutzt Z. 203, 214) | nimmt Base64 ohne Auffüllzeichen und nicht kanonische Kodierung an; ein so kodierter Wert gilt als neue Unterschrift | `SPEC-463` Nr. 6 c) | aufgelöst mit [`slice-110`](../planning/done/slice-110-kanonische-base64-form-im-freigabenachweis.md) | ja: KDoc von `decode` nennt die kanonische Form |
| R-36 | Review `slice-060` F-4 (b) | `Role.permissions`, `SchemaSnapshot.propertyDefinitions`, `DesiredStateRecorder.permissions` | Deklaration als `LIST<TEXT>` steht im kanonischen Snapshot, belegt durch `slice-144`/`slice-145` und `TypartefakteTest`. Der produktive Sollzustand liest `permissions` als JSON in `TypedValue.Text`. | `SPEC-254`, `SPEC-253` Nr. 10 a) | [`slice-246`](../planning/open/slice-246-rollenberechtigungen-als-typisierte-liste.md) in `wave-005-iam` nach dem typisierten Objektpfad in `wave-004-kern` | ja, `DesiredStateRecorder.permissions` |
| R-37 | Review `slice-060` F-4 (c) | `open-iam-provisioning` · `DesiredStateRecorder.kt` Z. 92 `intent`, Z. 99 | liest `allowDelete` nie; mit `true` verlangt die Spezifikation `DELETED`, einen Löschauftrag und das Entfernen von `account`, der Code bleibt bei `DISABLED` | `SPEC-225` Nr. 2, 4, 6 | Zeile `wave-005-iam` der [Roadmap](../planning/in-progress/roadmap.md) (`open-iam-provisioning`); kein Slice | ja, Z. 56 |
| R-38 | Review `slice-060` F-4 (d) | `ProvisioningTarget`, `OrderProcessor.openVisibilityWindow`, `OrderStateMachine` | `checkMapping` fehlt. Der Worker öffnet das Sichtbarkeitsfenster nach `apply` aus der Bindung und wartet mit festem `backoff(1)`. | `SPEC-138` Nr. 5, `SPEC-450` Nr. 3, `SPEC-452` | [`slice-247`](../planning/open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md) trägt API, Worker und Keycloak in `wave-005-iam`. Die übrigen Connectoren folgen in `wave-006-adapter` nach Verfügbarkeit dieser API. `slice-141` und `slice-152` halten die Port- und Fallgrenze der Port-Welle. | teilweise, `DesiredStateRecorder` nennt die Bindung als Quelle |
| R-39 | Review `slice-060` F-4 (f) | `open-iam-connector-keycloak` · `KeycloakTarget.kt` Z. 122 | ohne Kennung und ohne Abgleichswert endet `find` mit `MAPPING_VIOLATION`, auch bei Sollzustand `DISABLED`; verlangt ist ein Lauf ohne das Feld | `SPEC-340` Nr. 7 d) | Zeile `wave-006-adapter` der [Roadmap](../planning/in-progress/roadmap.md); kein Slice | teilweise: Z. 59 bis 63 nennen `MAPPING_VIOLATION` ohne Abgleichswert |
| R-40 | Review `slice-060` F-4 (g) | `open-iam-provisioning` · `Accounts.kt` Z. 18 bis 24, `ProvisioningOrder.kt` Z. 107 `CREATION_TABLE` | der Nachweis der Anlage (`AccountCreation`) entfällt nicht mit dem `account` (der `RecordStore` kennt kein Löschen) und führt `grant`, `deliveredId`, `stableId` nicht | `SPEC-365` Nr. 3 | Zeile `wave-005-iam` der [Roadmap](../planning/in-progress/roadmap.md); kein Slice | ja, Z. 22 |
| R-41 | Review `slice-107`; `slice-113` §1; Review und Verifikation `slice-113` F-1, V-1 | `open-iam-provisioning` · `OrderProcessor.kt` Z. 239 `readBeforeEnd`, Z. 264 `afterRead` | das Lesen vor dem Ende wertet allein „Treffer ohne Fehler“: ein abgewiesener Entzug ist von einem angenommenen, aber wirkungslosen oder noch nicht sichtbaren nicht zu unterscheiden, das Sichtbarkeitsfenster `TARGET_VISIBILITY_WINDOW` wird nicht befragt; der Auftrag endet mit der Abweisung, obwohl ein Entzug steht | `SPEC-137` Nr. 11 c) (1), (3) | aufgelöst mit [`slice-113`](../planning/done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md) für das Lesen vor dem Ende (`PERMANENT`, gesendetes Schreiben, verlangter Entzug) und mit [`slice-116`](../planning/done/slice-116-abgewiesene-entzuege-im-ergebnis-von-apply.md) für Keycloak (`rejectedRevocations` im Ergebnis von `apply`, Wertung nach `kind`, `name` und `grant`, Sichtbarkeitsfenster befragt; je rot unter Mutation, Verifikation, Review und Nachschau); Rest: ein Ziel ohne die Angabe, R-41b; [`slice-107`](../planning/done/slice-107-pflichtfaelle-von-tgt-ct-14-und-prov-e2e-022-als-code.md) trägt die Teilfälle als Tests (`PROV-E2E-022` Fall 3, `PROV-E2E-019` (b), zwei Entzüge mit abgewiesenem ersten) | nein |
| R-41b | Review `slice-116` F-8; `slice-116` §1 | `open-iam-provisioning` · `OrderProcessor.kt` Z. 264 `afterRead`, Liste `null` | ein Ziel, das `rejectedRevocations` nicht liefert (`null`), verhält sich wie vor `slice-116`: abgewiesen und ausstehend sind nicht zu unterscheiden, das Sichtbarkeitsfenster wird nicht befragt; der Auftrag endet mit der Abweisung, obwohl ein Entzug steht | `SPEC-450` Nr. 2 h), `SPEC-137` Nr. 11 c) (3) | Zeile `wave-006-adapter` der [Roadmap](../planning/in-progress/roadmap.md) („je Connector, der Entzüge ausführt, die Angabe `rejectedRevocations`“); kein Slice | ja, KDoc von `ProvisioningResult` |
| R-42 | Review `slice-060` F-4; Verifikation V-2 | `open-iam-api` · `Provisioning.kt` Z. 99 `matchValue: TypedValue?` | nullbar, `SPEC-450` Nr. 2 führt `matchValue: TypedValue`; Spec-Lücke zu `SPEC-340` Nr. 7 d), die Spezifikation nennt den Fall ohne Wert nicht in der Signatur | `SPEC-450` Nr. 2, `SPEC-340` Nr. 7 d) | [`slice-108`](../planning/done/slice-108-spec-luecken-aus-dem-review-von-slice-065.md) | nein |
| R-43 | Review `slice-106` F-1; Verifikation V-7 | `open-iam-provisioning` · `OrderStateMachine.kt` Z. 22 bis 25 `ProvisioningLimits.backoff`, Z. 32 bis 34 `wait` | Backoff ohne Jitter; `blf` (`RecalculationRunner`, `ProcessKernel`) führt ihn | `SPEC-166` (Jitter ±20 %, Höchstwartezeit nach dem Jitter) | aufgelöst mit [`slice-117`](../planning/done/slice-117-jitter-im-backoff-der-provisionierung.md) | nein |
| R-44 | Verifikation `slice-071` V-3; `slice-071` §3 | `blf-engine` · `OutboxEventWriter.kt`, `ObjectComponent.kt`; `open-iam-access` · `AssignmentGate.kt` | `ObjectChanged.v2` trägt kein `schemaVersion` (`SchemaSnapshot` trägt keine Version), `RoleAssignmentChanged.v1` kein `validTo?` (der Weg schreibt keine Gültigkeit) | `SPEC-465` Nr. 1 und 4 | Zeile `wave-003-persistenz` der [Roadmap](../planning/in-progress/roadmap.md) (Träger `slice-145`; Trigger: der Snapshot führt eine Version); kein Slice | nein |

Zwei Punkte sind bedingt: R-10b gilt ab `SPEC-531` auf `main`, R-23 ab
[ADR-0072](../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md) Accepted mit nachgezogener Spezifikation. R-15
und R-16 trägt [`slice-057`](../planning/open/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md); er startet erst
mit der Annahme von [ADR-0072](../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md), bis dahin bleiben sie hier.

## Verifikation (nach Auflösung)

- [ ] Jeder Punkt ist aufgelöst und in der Geschichte vermerkt.
- [ ] Je Punkt ein Fall, rot unter Mutation (Review des Folge-Slice).
- [ ] `make gates` grün.
- [ ] Datei wird nach `docs/plan/carveouts/done/` bewegt (reiner `git mv`).

R-36 löst sich mit dem belegten produktiven Rundlauf für `role.permissions` aus
[`slice-246`](../planning/open/slice-246-rollenberechtigungen-als-typisierte-liste.md) auf.
R-38 löst sich mit der belegten Connector-Antwort und ihrer Auswertung im Worker aus
[`slice-247`](../planning/open/slice-247-connector-mapping-und-sichtbarkeitsfenster.md) auf.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Angelegt für den dritten Closure-Punkt von `wave-010-durchstich` | [Nachtrag des Reviews](../../reviews/2026-12-02-carveouts-wave-010-nachtrag.md), Restliste |
| 2026-12-02 | Kennungen `slice-059`, `slice-060`, `slice-062` für die Gruppen A, B, D; Gruppe C an `slice-057`; R-8 aufgenommen, R-10b bedingt | Spezifikation `SPEC-340` Nr. 7 d) |
| 2026-12-02 | R-10b gilt: `SPEC-531` liegt auf `main` | Spezifikation `1fc5039` |
| 2026-12-02 | R-25 bis R-30 aufgenommen, `slice-065` und `slice-066` neu; Ausweg für R-15, falls die ADR nicht angenommen wird | [Review der Closure](../../reviews/2026-12-02-wave-010-results.md) F-1, F-2, F-12 |
| 2026-12-02 | R-31 bis R-33 aufgenommen, `slice-071` bis `slice-073` neu | [Vorlage zur ADR-Annahme](../../reviews/2026-12-02-adr-annahme-wave-002.md) §5 |
| 2026-12-02 | R-34 aufgenommen, `slice-083` neu: Nach der Auflösung von [CO-006](done/CO-006-keycloak-ziel-vertrauensanker-deaktivieren-schreibbudget.md) trägt allein der Name `wave-006-adapter` die Rückrufprüfung; der gebaute Connector handelt anders als `SPEC-267` Nr. 7 a) | [Review von `slice-054`](../../reviews/2026-12-02-slice-054.md) F-2 |
| 2026-12-02 | R-10 und R-10b aufgelöst: `slice-054` liegt in `done/`; die Lease wird mit jeder Schreibzusage verlängert, die Gruppengröße eines Laufs ist 500 nach `SPEC-531` Nr. 1 (je rot unter Mutation, Verifikation D7 bis D10). R-34 und die übrigen Punkte bleiben | [Verifikation von `slice-054`](../../reviews/2026-12-02-slice-054-verifikation.md) |
| 2026-12-02 | R-25 aufgelöst: `slice-065` führt `CLIENT_ROLE` und `GROUP` beim Lesen, in der Differenz, beim Zuordnen und beim Entzug; `VERIFIED` erst nach dem Zurücklesen (je rot unter Mutation, Verifikation M-01 bis M-29). R-26 und R-34 bleiben | [Verifikation von `slice-065`](../../reviews/2026-12-02-slice-065-verifikation.md) |
| 2026-12-02 | R-26 aufgelöst: `slice-066` prüft Digest, `installationId`, `scope` und beide Unterschriften bei Übergabe, Aktivierung und Laden; eine fehlende Unterschrift, ein Schlüssel ohne Principal, derselbe Schlüssel oder Principal ist `RULE_PACKAGE_NOT_APPROVED` (je rot unter Mutation, Verifikation und Nachschau). Ohne Abweichung offen: dieselbe Person (`SPEC-041` c) zweiter Satz), `THR-006` und `THR-051` bleiben im Register offen. R-20 und R-34 bleiben | [Verifikation von `slice-066`](../../reviews/2026-12-02-slice-066-verifikation.md), [Nachschau](../../reviews/2026-12-02-slice-066-nachschau.md) |
| 2026-12-02 | R-35 aufgenommen, `slice-110` neu: Verifikation und Nachschau von `slice-066` haben die Abweichung nicht gesehen, sie gilt dort nicht als verifiziert; `slice-066` §6 trug sie bei `wave-004-kern`, dessen Zeile in der Roadmap sie nicht führt | [Review von `slice-066`](../../reviews/2026-12-02-slice-066.md) INFO-6 |
| 2026-12-02 | R-35 aufgelöst: `slice-110` verlangt in `decode` die kanonische Form (Auffüllzeichen, erneute Kodierung gleich dem Wert); sieben Fälle je Eingang und Stelle, je rot unter Mutation (Verifikation M1 bis M3). Die Übernahme der Allowlist (`SPEC-336` Nr. 1) bleibt bei `wave-004-kern` | [Verifikation von `slice-110`](../../reviews/2026-12-02-slice-110-verifikation.md), [Review](../../reviews/2026-12-02-slice-110.md) |
| 2026-12-02 | R-4, R-5, R-8, R-28 und R-29 aufgelöst, R-6 geteilt: `slice-060` liest Zustand und Grund, führt `account` mit `everManaged`, leitet die Zuordnungen aus `permissions` und trägt `causes`, `bindingId`, `subjectTypeId`, `subjectPersonIds` und `correlationId` im Auftrag; `recordCreation` und der Eigentumsnachweis stehen (je rot unter Mutation, Verifikation). `lockShared` bleibt als R-6b bei `wave-006-adapter`; die Reste von R-4, R-8 und R-28 stehen als R-37, R-39 und R-36. R-38, R-40 bis R-42 neu; §2 von `slice-108` führt den Punkt R-42 noch nicht | [Verifikation von `slice-060`](../../reviews/2026-12-02-slice-060-verifikation.md) V-1, V-2, [Review](../../reviews/2026-12-02-slice-060.md) F-4 |
| 2026-12-02 | R-43 aufgenommen, Träger `slice-117`: Die Provisionierung führt das Backoff ohne Jitter; `slice-106` hält die Höchstwartezeit als äußerste Operation und löst den Jitter nicht | [Review von `slice-106`](../../reviews/2026-12-02-slice-106.md) F-1 |
| 2026-12-02 | R-41 geteilt: `slice-113` liest vor dem Ende des Auftrags (Zeilen vorher `Outcome.FAILED` ohne Lesen; heute `execute` Z. 197, `settleFailed` Z. 204 bis 211, `readBeforeEnd` Z. 219 bis 230; je rot unter Mutation, Verifikation M-1, M-2, M-5, X-1 bis X-4). Rest als R-41 weitergeführt, Träger `slice-116`: abgewiesen und ausstehend sind nicht unterscheidbar (Probe P-1), das Sichtbarkeitsfenster wird nicht befragt | [Review von `slice-113`](../../reviews/2026-12-02-slice-113.md) F-1, [Verifikation](../../reviews/2026-12-02-slice-113-verifikation.md) V-1 |
| 2026-12-02 | R-43 aufgelöst: `slice-117` führt Jitter ±20 % im Backoff der Provisionierung, die Höchstwartezeit nach dem Jitter und die Zufallsquelle als Parameter (je rot unter Mutation, Verifikation V1 bis V8; Rundung auf Millisekunden und der obere Rand der Test-Quelle sind benannte Grenzen) | [Verifikation von `slice-117`](../../reviews/2026-12-02-slice-117-verifikation.md), [Review](../../reviews/2026-12-02-slice-117.md) |
| 2026-12-02 | R-30 aufgelöst: `slice-048` ordnet `default-roles-<realm>` nie zu, auch außerhalb der Positivliste und in anderer Schreibweise, und blendet sie beim Lesen aus (je rot unter Mutation, Verifikation V8 bis V10). Der Ausgang am Auftrag (`MAPPING_VIOLATION`) ist Lücke der Spezifikation, `slice-108`; `checkMapping` bleibt `wave-006-adapter` | [Verifikation von `slice-048`](../../reviews/2026-12-02-slice-048-verifikation.md), [Review](../../reviews/2026-12-02-slice-048.md) F-11 |
| 2026-12-03 | R-41 aufgelöst für das Gebaute, Rest als R-41b: `slice-116` führt die abgewiesenen Entzüge im Ergebnis von `apply`, `KeycloakTarget` füllt sie, `readBeforeEnd` hält einen sichtbaren, nicht abgewiesenen Entzug offen, auch im Sichtbarkeitsfenster (je rot unter Mutation, Tabelle in §3, von Verifikation, Nachschau und Nachverifikation gegengefahren; Review F-1 bis F-4 behoben). R-41b führt ein Ziel mit `null`, Träger `wave-006-adapter` | [Review](../../reviews/2026-12-03-slice-116.md), [Nachschau](../../reviews/2026-12-03-slice-116-nachschau.md), [Nachverifikation](../../reviews/2026-12-03-slice-116-nachverifikation.md) |
| 2026-12-03 | R-6 und R-36 berührt, keine Zeile aufgelöst: `slice-114` hält die Fälle zu Fehlerwegen von Konto und Zuweisung und führt die Grenzen bei einem vorhandenen `account` (geänderter `external_id` bei verwaltetem Paar, zweites Zielobjekt nach Änderung des Abgleichsmerkmals; Träger `wave-005-iam`, Trigger „ein Weg kann `account` schreiben“) und zu `permissions` (defekte Form blockiert den Entzug einer anderen Rolle, ab `MAX_ASSIGNMENTS` Zuweisungen scheitert die Zuweisung; Träger `wave-005-iam`). `byTarget` ohne `after?` bleibt bei `wave-003-persistenz`, `lockShared` (R-6b) bei `wave-006-adapter` | [Review](../../reviews/2026-12-03-slice-114.md), [Nachschau](../../reviews/2026-12-03-slice-114-nachschau.md), [Verifikation](../../reviews/2026-12-03-slice-114-verifikation.md) |
| 2026-12-03 | R-6: Träger der Grenzen bei einem vorhandenen `account` ist `slice-125` statt der Zeile `wave-005-iam`; der Rest der Bedrohung ist offen, nicht akzeptiert (Berichtigung der Closure von `slice-114`, `modul-04-adrs.md` verlangt für „akzeptiert“ eine ADR) | [Nachtrag an `slice-114` §7](../planning/done/slice-114-nacharbeit-zu-konto-und-sollzustand.md) |
| 2026-12-03 | R-34 aufgelöst, Rest als R-34b: `slice-083` schaltet die Rückrufprüfung im Trust-Manager des Keycloak-Ziels ein (`REQUIRE` ist die Voreinstellung; zurückgerufenes Zertifikat und nicht ermittelbarer Status enden `TRANSPORT_NOT_SECURED` vor dem Geheimnis, je rot unter Mutation, Verifikation V1 bis V9); die gestapelte OCSP-Antwort wertet die Plattform, kein Fall hält es. R-34b führt `OFF` am Konstruktor ohne den Weg nach `SPEC-267` Nr. 11 b) bis f), Träger `wave-006-adapter`. | [Verifikation](../../reviews/2026-12-03-slice-083-verifikation.md), [Review](../../reviews/2026-12-03-slice-083.md) F-3 |
| 2026-12-03 | R-9 aufgelöst: `slice-051` liegt in `done/`; Positivliste, Nachweis, Entzugsvorgabe und abgewiesene Entzüge vergleichen nach `sameGrant` des Ziels (je rot unter Mutation, Verifikation V7 bis V9, V11, V12, V18). Die übrigen Punkte bleiben | [Verifikation von `slice-051`](../../reviews/2026-12-03-slice-051-verifikation.md) |
| 2026-12-03 | R-30, Rest geschlossen: `slice-118` reicht dem Ziel keine Zuordnung außerhalb der Positivliste, weder zum Lesen noch zum Schreiben; die Standard-Rolle außerhalb endet nach den Entzügen mit `PRIVILEGE_EXCEEDED` (je rot unter Mutation, Verifikation M01, M02, M05, M06). Der Rest „Ausgang am Auftrag“ der Zeile R-30 ist damit erledigt; die Antwort des Connectors auf die Standard-Rolle in der Vorgabe hält kein Durchstich (Träger: Zeile `wave-006-adapter` der Roadmap). Die übrigen Punkte bleiben | [Verifikation von `slice-118`](../../reviews/2026-12-03-slice-118-verifikation.md) |
| 2026-12-03 | R-18 und R-27 aufgelöst, R-3 und R-13 teils: `slice-052` führt `correlationId` in `StepEvaluation.evaluate`, die Felder der Befehle aus `ProcessDeclarations`, `CauseSet` mit `origins` und `actors` und die Erweiterungen von `identity` mit Präfix `x_` (je rot unter Mutation, Review und Verifikation). Rest von R-3: `onlyBy`, `checked`, `exemptAt`, Vereinigung, `unknown`, `PrincipalIdentity`; Rest von R-13: `eventTypes`, `activities`, `validFrom?`, `validTo?`, `StepInputs.trace` (Träger: Zeile `wave-004-kern`, Trigger: Start des Slice, der sie liest); die Typregistratur bleibt bei `slice-145`; R-12 liegt bei `slice-135` | [Verifikation von `slice-052`](../../reviews/2026-12-03-slice-052-verifikation.md) |
| 2026-12-03 | R-33 aufgelöst: `slice-072` führt `IamBackgroundWorkPort` mit den fünfzehn Arbeiten nach `SPEC-531` in `open-iam-api`; `open-iam-provisioning` setzt ihn für `PROVISIONING_ORDER` um, `ProvisioningWorker` ruft allein ihn mit `ALL_TENANTS`, `ProvisioningWorkPort` entfällt (je rot unter Mutation, Verifikation V1 bis V9). Die Arbeit der übrigen IAM-Module, die vier eigenen ungebauten Arbeiten von `open-iam-provisioning` und die Folgen des Bereichs „alle Mandanten“ bleiben bei `wave-005-iam` | [Verifikation von `slice-072`](../../reviews/2026-12-03-slice-072-verifikation.md) |
| 2026-12-03 | R-14 aufgelöst für `validFrom`, Rest als R-14b: `slice-055` schreibt `validFrom` in der Form nach `SPEC-268` in den flachen Body von `RoleAssignmentChanged.v1`; die Hüllform nach `SPEC-465` Nr. 1 und 2 trägt `slice-071` als eigenen Punkt (§1 und §2; vorher wies `slice-071` den Inhalt `slice-055` zu, und `slice-055` die Hüllform `slice-071`: Kreisverweis, kein Träger) | [Verifikation von `slice-055`](../../reviews/2026-12-03-slice-055-verifikation.md) V-3, [Review](../../reviews/2026-12-03-slice-055.md) F-3 |
| 2026-12-03 | R-14b aufgelöst, R-31 aufgelöst für den Weg des Anhängens, Rest als R-31b, R-44 aufgenommen: `slice-071` führt `EventWriter` in `blf-api`, `OutboxEventWriter` bildet die Hüllform nach `SPEC-465` Nr. 1 und 2 und ruft `ProcessStarter` mit der Zeile (je rot unter Mutation, Verifikation M1 bis M12, M15, M16); die Anlage der Instanz aus `RoleAssignmentChanged.v1` und `schemaVersion`/`validTo?` bleiben mit Träger in der Roadmap | [Verifikation](../../reviews/2026-12-03-slice-071-verifikation.md) V-1 bis V-3 |
| 2026-12-04 | R-44 teils: `SchemaSnapshot` führt mit `slice-145` die Version (`SPEC-259`); `schemaVersion` von `ObjectChanged.v2` setzt der `OutboxEventWriter` noch nicht, Träger ist die Zeile `wave-004-kern` der [Roadmap](../planning/in-progress/roadmap.md) (Trigger: Start des Slice, der den `EventWriter` an die Typregistratur bindet), `validTo?` bleibt in `wave-003-persistenz` | [Verifikation](../../reviews/2026-12-04-slice-145-verifikation.md) V-1 |
