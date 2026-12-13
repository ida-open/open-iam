# Slice slice-400: Satzspeicher bedient nur deklarierte Tabellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md).

**Berührte Spec-Stellen:** `SPEC-446` Nr. 2 und Nr. 3 i) · `SPEC-301` Nr. 5 b).

**Verantwortlich:** Claude (Zweig `slice-400`).

**Autor:** Claude (Planner). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `PostgresRecordStore` setzt `SPEC-446` Nr. 2 durch: Ein Speicher mit Modulressourcen bedient im
Mandantenpfad allein die Tabellen, die diese Ressourcen deklarieren, und weist jede andere ab. Die Komposition bindet je
Modul die Artefakte, deren Tabellen es nutzt, sodass `eraseTenant` über alle Speicher jede Mandantentabelle erreicht.

**Sicherheitsrelevant**
([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)): Heute liest der
Mandantenpfad die Tabellen aus dem Datenbankkatalog. Ein Speicher, der an ein Modul gebunden ist, bedient so auch
Tabellen anderer Module, und sein `eraseTenant` leert allein die deklarierten. Die Mandantendaten der übrigen
überdauern den Austritt. Betroffen sind in `Basiskomposition.kt`:

- der Speicher für `blf-security` (Feld `records`), über den auch `TenantAllowlist` (`blf-catalog`), die Prozessteile
  (`blf-process`), der Ersatz von `RecordIdentityDirectory` und `RecordAssignmentRevision` (`open-iam-identity`) und
  `OrderProcessor` (`open-iam-provisioning`) laufen;
- die Speicher für `open-iam-access` und `open-iam-identity` in der Komposition der IAM-Module;
- dazu `BlfModelComposition.kt` mit dem Speicher für `blf-catalog` und jeder Speicher mit dem Konstruktor ohne
  Modulressourcen.

Aufgefallen beim Durchstich von
[slice-398](../done/wave-012-teststufen/slice-398-erase-tenant-des-satzspeichers-umsetzen.md), dessen Fall seine
Tabellen erst deklarieren musste, damit `eraseTenant` sie leert.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Aufrufer des Löschlaufs — die Verdrahtung von `SPEC-301` Nr. 5 ist ein eigener Gegenstand; dieser Slice
  schafft die Voraussetzung dafür.
- Keine Änderung an `RecordStore` in `blf-api` — Nr. 2 ist eine Pflicht des Adapters.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Nr. 2 im Speicher: Ein Speicher mit Modulressourcen weist im Mandantenpfad jede nicht deklarierte Tabelle ab
      (Programmfehler nach `SPEC-446` Nr. 3 h)); Gegenfall „nicht deklarierte Tabelle abgewiesen“ je Operation, mit
      Mutation, die den Gegenfall rot macht.
- [x] Komposition: Jeder `PostgresRecordStore` der Referenzanwendung ist an die Artefakte gebunden, deren Tabellen er
      bedient; ein Fall belegt den Austritt über alle Module: Nach `eraseTenant` auf jedem Speicher bis 0 hat keine
      Mandantentabelle der Installation mehr eine Zeile des Mandanten, ein zweiter Mandant bleibt unverändert; mit
      Mutation (ein Speicher ausgelassen).
- [x] `make gates` grün; die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und belegt
      `make stempel-check`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `…/blf-persistence-postgresql/src/main/…/PostgresStores.kt` (`PostgresRecordStore`) | update | Nr. 2 im Mandantenpfad |
| `referenzanwendung/src/main/…/komposition/Basiskomposition.kt`, `BlfModelComposition.kt` | update | Artefakte je Speicher |
| `referenzanwendung/src/durchstich/` | update | Speicher ohne Modulressourcen, Fall des Austritts |
| `stempel/` | update | Stempel der Läufe |

**Plan des Laufs** (Implementer, gegen den Stand `4c43853fa` gemessen). Die Tabelle oben folgt dem gebauten Stand:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `…/blf-persistence-postgresql/src/main/…/PostgresStores.kt` (`PostgresRecordStore`) | update | Nr. 2 im Mandantenpfad |
| `…/blf-persistence-postgresql/src/integration/…/SatzspeicherTabellen.kt` | neu | Gegenfall je Operation |
| `…/blf-persistence-postgresql/src/integration/…/PersistenzVertragsfaelleTest.kt` | update | ein Fall, ruft den Gegenfall |
| `referenzanwendung/src/main/…/komposition/Basiskomposition.kt` | update | ein Speicher je Modul |
| `referenzanwendung/src/durchstich/…/AustrittUeberAlleModuleTest.kt` | neu | Fall des Austritts |
| `harness/sensors/integration-test.md` | update | Inhalt der Einheit |
| `referenzanwendung/src/durchstich/…/PostgresRecordValuesDurchstichTest.kt`, Ressource `durchstich-record-values` | update, neu | Tabellen des Falls deklariert (Review F-1) |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | Fall des Austritts (Review F-2) |
| `stempel/` | update | Stempel der Läufe |

**Bau.** Der Speicher mit Modulressourcen kennt die deklarierten Mandantentabellen (Präfix nicht `blf_installation_`).
Jede Operation des Mandantenpfads (`get`, `insert`, `insertIfAbsent`, `update`, `delete`, `find`, `count`) prüft nach
dem Abgleich von Präfix und Geltungsraum, ob die Tabelle darunter ist, und wirft sonst eine `IllegalArgumentException`
ohne Fehlercode, die keine `ScopeViolation` ist (`SPEC-446` Nr. 3 h)), vor jedem Zugriff auf die Datenbank. Der
Installationspfad bleibt, wie er ist. Der Speicher ohne Modulressourcen bleibt beim Datenbankkatalog; ihn nutzt kein
Hauptcode.

`Basiskomposition` bindet je Modul einen Speicher an genau dessen Artefakt: `blf-catalog` (`TenantAllowlist`,
`RulePackageCatalog`), `blf-process` (`ProcessKernel`, `ProcessInstanceQueries`), `blf-security`
(`AdoptOperatorBindings`, `RecordPseudonymKeyStore`), `open-iam-access` (`AssignmentGate`, Lesesicht der Rollen und
Zugriffe), `open-iam-identity` (Verzeichnis, Zähler, Lebenszyklus, Identity-Profil) und `open-iam-provisioning`
(`DesiredStateRecorder`, `OrderProcessor`). Gegen den Stand gelesen: Jedes dieser Module nennt im Hauptcode allein
Tabellen seiner eigenen Ressource; die Rückführung „blockiert“ aus §4 tritt nicht ein. Die Komposition legt die sechs
Speicher als `recordStores` offen, damit der Löschlauf (`SPEC-301` Nr. 5 b)) `eraseTenant` auf jedem ruft.
`BlfModelComposition` bleibt: ihr Speicher ist an `blf-catalog` gebunden und bedient allein dessen Tabellen.

**Stufe je Fall** ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1): Der Gegenfall bindet allein den
Adapter gegen PostgreSQL und ist Integration der Persistenz, auf dem DDL `referenzschema` mit den Kopien der
Modulressourcen. Der Fall des Austritts bindet die Komposition und ist E2E; er kommt als eigene Klasse in den Quellsatz
`durchstich`.

**Matrix der Stände** (`SPEC-446` Nr. 2 und Nr. 3 h), i)):

| Satz | Stand | Erwartung | Fall |
|---|---|---|---|
| bedient allein deklarierte Tabellen | Tabelle eines anderen Moduls, in der Datenbank vorhanden, je Operation | `IllegalArgumentException`, keine `ScopeViolation`; derselbe Aufruf über den Speicher des Moduls wirkt; Zeile unverändert | `SatzspeicherTabellen` |
| die Tabellen der übrigen Ports erreicht er nicht | `blf_outbox` (Grundschema), je Operation | wie oben; der Speicher ohne Modulressourcen erreicht sie | `SatzspeicherTabellen` |
| deklarierte Tabelle | Tabelle des eigenen Moduls | wirkt | `SatzspeicherTabellen`, `PERS-CT-*` von `record-store` |
| Austritt über alle Module | je Mandantentabelle der sechs Modulressourcen der Installation eine Zeile von A und B | nach `eraseTenant` auf jedem Speicher von `recordStores` bis 0: keine Zeile von A, B unverändert | `AustrittUeberAlleModuleTest` |

Die Liste der Mandantentabellen im Fall des Austritts kommt aus der Datenbank (Tabellen mit `tenant_id`), gekürzt um die
Tabellen ohne Modulressource (Grundschema und Typtabellen aus einer Ableitung ohne Module), nicht aus den Speichern.

**Mutationen** (Wegwerf-Arbeitsbaum): Prüfung der deklarierten Tabelle entfernt (Gegenfall rot); ein Speicher aus
`recordStores` ausgelassen (Austritt rot).

**Benannt statt gebaut:**

- Der Speicher ohne Modulressourcen (Konstruktor ohne Argumente) bedient weiter jede Tabelle des Datenbankkatalogs und
  hat kein `eraseTenant`; ihn rufen allein Fälle im Quellsatz `durchstich`. Ihn abzuschaffen ist der Schnitt aus §4
  „zu groß“ und braucht einen Träger an der Closure (Risiko in §6).
- Die Durchstiche fährt der Implementer nicht; einzelne Klassen, die die Komposition oder einen gebundenen Speicher
  nutzen, fährt er mit `--tests`.

**Gelesen wurden:** `SPEC-446` Nr. 1 (Port je Datensatz) und Nr. 5, `SPEC-301` Nr. 5 b).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): vor oder zusammen mit dem Slice, der den Löschlauf `eraseTenant` verdrahtet
(`SPEC-301` Nr. 5 b)).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Speicher ohne Modulressourcen in den Durchstichen brauchen je eine eigene
  Ressource; dann teilt der Planner Hauptcode und Durchstiche.
- `in-progress` → `open` (blockiert): Ein Modul nutzt Tabellen eines anderen über den Satzspeicher, was Nr. 2 außer im
  Löschlauf ausschließt; die Lücke geht an den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD erfüllt, `make gates` auf `main` grün, Closure-Notiz mit Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Konstruktor ohne Modulressourcen dient vielen Durchstichen; ihn abzuschaffen oder einzugrenzen kann über den
  Schnitt hinausgehen.
- Merge mit [slice-399](../done/wave-012-teststufen/slice-399-systemfaelle-der-persistenz-umstellen.md): Dort zieht
  `PostgresRecordValuesDurchstichTest` in die Integration der Persistenz um, und `DurchstichAltformTest` hält eine
  Modulkopie von `durchstich-record.yaml` gegen die Ressource des Durchstichs. Die Tabellen des Falls deklariert hier
  die eigene Ressource `durchstich-record-values`; beim Merge bekommt der umgezogene Fall dieselbe Bindung, mit einer
  Kopie dieser Ressource unter den Modulkopien seines DDL, und die Kopie von `durchstich-record.yaml` bleibt
  unverändert.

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

- **Was hat funktioniert:** Die Abweisung nicht deklarierter Tabellen griff in jeder Operation des Mandantenpfads; die
  sechs Speicher der Komposition erreichen im Austritt jede Mandantentabelle der Modulressourcen
  (`AustrittUeberAlleModuleTest`). Beide Mutationen der Verifikation schlugen an.
- **Was ging anders als geplant:** Die Bindung an Modulressourcen brach einen Durchstich-Fall außerhalb des Schnitts
  (`PostgresRecordValuesDurchstichTest`); das Review fand es vor der Closure (F-1), die Durchstiche liefen beim ersten
  Lauf grün.
- **Doku-Update:** KDoc von `PostgresRecordStore`; `harness/README.md` §Sensors, `harness/sensors/durchstich.md`,
  `harness/sensors/integration-test.md`.
- **Review:** [Review](../../../reviews/2026-12-12-slice-400-review.md). F-1 (MEDIUM, Tabellen von
  `PostgresRecordValuesDurchstichTest` nicht deklariert) behoben mit der Ressource `durchstich-record-values`; F-2
  (LOW, Fall des Austritts in den Sensor-Beschreibungen) und F-3 (LOW, Hälfte auf `blf_outbox` trennscharf) behoben.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-400-verifikation.md), bestanden. Mutation 1
  (Prüfung der deklarierten Tabelle entfernt) und Mutation 2 (`provisioningRecords` aus `recordStores` entfernt) rot.
- **Belege mit Commit:** `main` zusammengeführt in `29a8e2af9`; `cab29a362` verlinkt
  [ADR-0106](../../adr/0106-steuerbare-uhr-im-testkit.md) im Verifikationsbericht (`docs-check` war nach dem Merge
  rot). Auf `cab29a362` liefen `make gates` (Exit 0) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) nacheinander
  `make durchstich` (Exit 0, 423 Fälle, 0 rot, darin `AustrittUeberAlleModuleTest` 1 Fall und
  `PostgresRecordValuesDurchstichTest` 6 Fälle, 796 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 82 s),
  `make durchstich-ganzer-weg` (Exit 0, 1 Fall, 72 s), `make contract-test` (Exit 0, 556 Fälle PASS, 26 s) und
  `make integration-test` (Exit 0, 4 Einheiten PASS, `ddl-blf-archive-postgresql` als Stichprobe, 3 s).
  `make stempel-check` Exit 0, keine Einheit ohne gültigen Stempel; kein Stempel änderte sich. Danach ändern die
  Commits des Zweigs allein `docs/`.
- **Risiken aus §6:**
  - Konstruktor ohne Modulressourcen: **weiter offen** — ihn rufen allein Testquellsätze; die Bindung an
    Modulressourcen trägt [slice-399](../done/wave-012-teststufen/slice-399-systemfaelle-der-persistenz-umstellen.md)
    beim Umzug der Durchstich-Fälle (Zeile in dessen §6).
  - Merge mit slice-399: **weiter offen** — die Anweisung in §6 oben gilt für den Merge; slice-399 trägt sie.
- **Lerneintrag (geschärfte Regel, Review):** Die Klasse „Durchstich-Fall außerhalb des Schnitts lehrt den alten
  Zustand“ trat zum zweiten Mal auf (nach slice-398). Diesmal fand sie das Review vor der Closure, weil es die Klasse
  über alle Speicher mit Modulressourcen in `src/durchstich`, `src/integration` und `src/test` las statt den einen
  Fall; die Durchstiche liefen im ersten Lauf grün. Ändert ein Slice ein Verhalten, das Testquellsätze voraussetzen,
  gehört deren Lesung in §3 des Plans.
- **Beobachtungs-Register:** neue Beobachtung `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand`
  ([Eintrag](../observations/BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand/observation.md)) mit
  Evidenz `slice-398` und `slice-400`; keine vorhandene passte.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Eine Sub-Area (`*`, Kürzel `ALL`).

**Vorgelagert — offene Beobachtungen sichten:** beim Start.

Alle berührten Sub-Areas GF.
