# Verifikation slice-052: Signaturen der Persistenz-Ports

**Rolle:** Verifier (Subagent, frischer Kontext, gleiche Maschine). **Zählung:** 1 HIGH, 4 MEDIUM, 3 LOW, 4 INFO. H-1
und M-1 sind in der Closure nachgezogen (DoD, §3, §6, §7), der Beleg der Durchstiche liegt vor (`main` f12a9391, Exit
0).

# Verifikation slice-052, Stand f12a9391 (Code 65d819ed, Nacharbeit ec9b4da3)

Gegenstand: DoD §2, Plan §1/§3/§6 der Slice-Datei gegen den Code. Nur gelesen, kein make-Target gefahren.
Bezug: [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
Zählung: 1 HIGH · 4 MEDIUM · 3 LOW · 4 INFO

## HIGH

### H-1 DoD Punkt 3 sagt `CommandRejected` zu; die Datei auf f12a9391 ist noch nicht auf den Entscheid gezogen
- pfad: `docs/plan/planning/in-progress/slice-052-signaturen-der-persistenz-ports.md` · DoD Z. 60 bis 61
  „`CommandRejected` (`SPEC-401` Nr. 3)"; §3 Z. 100 bis 103 „Träger: keiner — die Lücke steht im Bericht an den
  Planner und braucht einen Spec-Slice"; §1 Z. 39 bis 41 nennt CO-008 R-12 unter „Löst … auf".
- befund: Code und Spec sind konform zum Entscheid: `Process.kt` Z. 121 `class CommandRejected(reasonCode, event:
  AuditEventDraft)` bleibt unverändert; SPEC-401 Nr. 3 e) (spec/specification.md Z. 3045, 3068 ff., Commit ae3dbc37)
  führt den Typ mit `event?`; `slice-135` trägt ihn (Z. 69, 98) und CO-008 R-12 zeigt dorthin. Die Zeile der DoD sagt
  aber noch zu, was kein Code liefert, und §3 behauptet „Träger: keiner" und „braucht einen Spec-Slice", was seit
  ae3dbc37 falsch ist. Das ist ein Befund an der DoD, nicht am Code.
- nachzuziehen: `CommandRejected` aus DoD Punkt 3 streichen; §3 auf „Spec-Lücke geschlossen in SPEC-401 Nr. 3 e);
  Träger `slice-135`" umstellen; R-12 aus §1 Z. 40 nehmen.

## MEDIUM

### M-1 §6 trägt nur ein Risiko; das Nichtgebaute und die offenen Review-Befunde haben keinen Ausgang
- pfad: Slice-Datei §6 Z. 149 bis 150 (einziger Eintrag); §3 Z. 104 bis 116; DoD Z. 74 „Jedes Risiko aus §6 trägt
  einen Ausgang"
- befund: Ohne Eintrag stehen: `eventTypes`/`activities`, `validFrom?`/`validTo?` (`AssignmentGate.FIELDS` führt sie
  nicht), `StepInputs.trace` (Code: `decisionId`, Process.kt Z. 36), `CauseSet` Vereinigung/`unknown` mit
  `CAUSES_UNKNOWN`/`PrincipalIdentity`/`onlyBy`, `checked`, `exemptAt` (Typ trägt sie,
  gesetzt wird keines), Typregistratur
  `SPEC-253` Nr. 8. Dazu die Review-Reste M-4 (`ORDER BY convert_to` ohne Fall, der ihn hält) und L-5 (Altformat/Gift-
  Zeile von `CauseSetCodec.read`, Process Kernel Z. 388 und `PostgresRecalculationStore`). Nach dem Entscheid trägt
  keiner dieser Punkte Träger oder Trigger in der Datei. Prüfstand: `slice-145` (`SPEC-253`, Typregistratur) nennt Nr. 8
  als Ziel (Z. 33 ff.); `slice-135`/`slice-136`/`slice-138` und `slice-144` führen weder `CAUSES_UNKNOWN` noch
  `PrincipalIdentity` noch `validFrom` noch `StepInputs.trace` (grep ohne Treffer), `wave-004-kern` hat noch keine
  Welle-Datei (Roadmap Z. 37). Der Ausgang „Träger wave-004-kern, Trigger Start des Slice, der es braucht" hängt damit
  an einer Welle ohne Slice-Liste; ein Beleg für `CAUSES_UNKNOWN`/`PrincipalIdentity` im Umfang von `wave-004-kern`
  steht nirgends.
- nachzuziehen: je Punkt eine Zeile in §6 mit Ausgang „weiter offen", Träger, Trigger; M-4 mit Grenze („unter dem
  Testimage `postgres:19-alpine` fällt Byte- und Kollationsordnung für ASCII-`TenantId` zusammen, kein Fall hält
  `convert_to`"); L-5 als benannte Grenze (Greenfield, Daten leben je Lauf).

### M-2 CO-008 R-3 steht als Ganzes auf `slice-052`, gebaut ist ein Teil
- pfad: `docs/plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md` · R-3 (Z. 112) „allein der Principal als
  freie Art, ohne `origins` und `actors`"; Folge-Slice `slice-052`
- befund: Gebaut sind `origins`, `actors` (`Causes.kt`, `CauseSetCodec.kt`, `SPEC-402` Nr. 1, 2); `unknown` ist als Typ
  da, aber ohne Erzeuger und ohne `CAUSES_UNKNOWN`. Bei Closure zeigte R-3 sonst auf einen Slice in `done/` und sagte
  „offen", oder er gälte als aufgelöst, obwohl Vereinigung, `unknown`-Bildung, `PrincipalIdentity` und Erzeuger fehlen.
  Die Zeile trägt die Beschreibung der Abweichung („ohne `origins` und `actors`"), die nicht mehr stimmt.
- nachzuziehen: R-3 im Muster „aufgelöst mit slice-052 (Rest: …)" mit eigenem Träger für den Rest; Zeilenverweis auf
  `Persistence.kt` Z. 56 trifft nicht mehr (der Typ steht in `Causes.kt`).

### M-3 CO-008 R-13, R-18, R-27 und CO-003: aufgelöst im Code, Dateien noch nicht nachgezogen
- pfad: CO-008 R-13 (Z. 123), R-18 (Z. 128), R-27 (Z. 135); `docs/plan/carveouts/CO-003-…md` (Status „Aktiv", Trigger
  „`slice-052` liegt in `done/`")
- befund (Code gegen Zeile):
  - R-18: `StepEvaluation.evaluate(…, correlationId)` (Process.kt Z. 47 ff.), `ProcessKernel` Z. 216 reicht
    `instance.correlationId`. aufgelöst.
  - R-13: `COMMANDS` kommt in `blf`, `iam`, `referenzanwendung` nicht mehr vor; `RulePackageReader.read(bytes,
    declarations)`, `ProcessDeclarations.of(handlers)`. Aufgelöst für die Felder der Befehle; `eventTypes`/`activities`
    und `validFrom?`/`validTo?` aus `SPEC-457`/`SPEC-401` Nr. 1 fehlen (M-1), R-13 nennt allein die feste Tabelle.
  - R-27: `Basiskomposition.kt` Z. 181 bis 185 `x_given_name`, `x_family_name`, `x_email`, `x_department`,
    `x_display_name`, alle `required = false`; `durchstich.sql` und beide `anzeigename*.json` ziehen nach; kein
    unpräfixtes Attribut in `src/main`. aufgelöst (`SPEC-253` Nr. 8 c));
    die Typregistratur selbst (Nr. 8 a, b, d) bleibt
    `slice-145`.
  - CO-003: `find(tx, tenantId, table, query)` mit `index: String? = null` (Persistence.kt Z. 107, 115), ein `find` in
    `RecordStore`, `list(tx, state: TenantState?)` (Z. 45), `ORDER BY convert_to(tenant_id,'UTF8')`; alle drei
    Aufrufer nennen `state` (`RecalculationRunner` Z. 80, `ProcessKernel` Z. 157: `ACTIVE`; `OrderProcessor` nach
    Nacharbeit `ACTIVE`). Trigger erfüllt, sobald die Datei in `done/` liegt. Die „Geltungs-Konfiguration"-Zeilen
    (Z. 108/114, Z. 122, Z. 42, Z. 59) sind Zeilen des alten Stands.
  - R-12: zeigt auf `slice-135` (Z. 122); stimmt mit dem Entscheid.
- nachzuziehen: bei Closure R-13 (Rest), R-18, R-27 als „aufgelöst mit slice-052" (Rest benennen), CO-003 nach der
  Konvention der aufgelösten Carveouts; die Folge-Slice-Liste im Kopf von CO-008 (Z. 17) behält `slice-052` nur, solange
  ein Punkt auf ihn zeigt.

### M-4 Review-Report und Belege der Durchstiche fehlen auf f12a9391
- pfad: `docs/reviews/` (kein `*slice-052*`); Slice-Datei §7 „offen bis zur Closure"
- befund: Kein Review-Report von `slice-052` im Repo (Bericht liegt im scratchpad, nicht im Commit). Beleg der drei
  Durchstich-Targets (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, Exit 0) auf einem
  Hauptzweig-Commit nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a):
bis jetzt keiner vermerkt (§7 leer, kein Beleg-Eintrag); der Slice ändert
  Code außerhalb von `docs/`, `spec/`, `stempel/` — der Beleg ist Pflicht. Lauf auf f12a9391 läuft laut Auftrag; sein
  Ergebnis fehlt bis dahin. `make gates` und `make test` ebenso: kein Beleg der Läufe im Repo außer den Stempeln
  (`43e1a689`, `f12a9391` ändern allein `stempel/`; die Hashes zu prüfen ist `make stempel-check`, nicht gefahren).
  Der Review-Report nennt den belegten Commit mit `65d819ed`; nach dem Rebase und der Nacharbeit gilt für den Beleg der
  Vorgänger auf dem Hauptzweig (AGENTS.md §6: „Beleg mit Commit … Hauptzweig").

## LOW

### L-1 §3-Tabelle gegen die geänderten Dateien: drei Abweichungen
- pfad: Slice-Datei §3 Tabelle Z. 87 bis 96 gegen `git show --stat 65d819ed ec9b4da3`
- befund: Nicht genannt, aber geändert: `blf-engine` `ProcessStepEvaluation.kt` (trägt `correlationId` und die
  Deklarationen: das Herzstück von R-18, in §3 nur über „`blf-engine` (`RuleStands`)" erreichbar),
  `referenzanwendung/src/messung/…/Pruefung.kt` und `Steuerung.kt`, `blf-security` `SecurityTest`,
  `open-iam-identity` `RecordIdentityDirectoryTest` (unter „Tests der berührten Module"). Alle übrigen Zeilen der
  Tabelle haben ihre Datei im Diff, und kein Eintrag der Tabelle ist ohne Änderung geblieben. Kein Fremdumfang
  (Spec und Docs außerhalb des Slice sind andere Commits). Nacharbeit `ec9b4da3` bleibt in den genannten Modulen.
- nachzuziehen: `ProcessStepEvaluation` und `messung/` in §3 aufnehmen (der Plan darf den Diff nicht unterschreiten).

### L-2 `harness/README.md` §Sensors nennt die neuen Fälle von `make durchstich` nicht
- pfad: `harness/README.md` Zeile `make durchstich` („Identität anlegen, ändern, neu rechnen, …, Aufträge speichern")
- befund: `PersistenzSignaturenTest` (`find` ohne Index, `list` mit allen Zuständen, Outbox, Neuberechnungsauftrag,
  Provisionierungsauftrag) läuft in diesem Target. AGENTS.md §4: „Ändert ein Lauf, was ein Target fährt (neue Fälle …),
  zieht er dessen Zeile … im selben Commit nach." Weder `65d819ed` noch `ec9b4da3` berühren die Datei.
- verifizierbar: ja (`git show --stat`)

### L-3 Review L-5 (Gift-Zeile im Altformat) ist weder behandelt noch als Grenze benannt
- pfad: `blf/core/blf-process/.../ProcessKernel.kt` Z. 390 `CauseSetCodec.read(str("causes"))`; Review r052 L-5
- befund: `ec9b4da3` ändert `read` nur strenger (Fremdschlüssel, Doppelte, Tiefe), womit mehr Texte `CAUSES_MISSING`
  ergeben; die Grenze „Daten leben je Lauf, kein Altbestand" steht in keiner Datei (siehe M-1).

## INFO

- I-1 Review M-1 behandelt durch den Entscheid (siehe H-1); M-2 behandelt (`PersistenzSignaturenTest` hat Fälle für
  `blf_outbox` und `blf_recalculation_job` über `CauseSetCodec.write` und Rückgabe; KDoc sagt, `origin_causes` schreibt
  allein `AssignmentGate`); M-3 behandelt (KDoc `PostgresRecalculationStore`); M-4 nicht in Code, Plan oder §6
  festgehalten (siehe M-1).
- I-2 Review L-1 behandelt (`OrderProcessor` fragt `ACTIVE`, Fall `ein gelöschter Mandant mit Ausfall …` in
  `IamBackgroundWorkPortTest`); L-3 behandelt (`blf-api` ohne Zeile über 120; die Zeilen über 120 in
  `Basiskomposition.kt` liegen unter `referenzanwendung/`); L-4 behandelt (fremder Schlüssel, Doppelte, `\u-001`,
  `\u+041`, Tiefe `MAX_DEPTH = 4` mit Fall über 100000 Ebenen); L-2 (Plan nach dem Code geschrieben) ist am Verlauf
  nicht mehr heilbar und gehört in §7 „Was ging anders als geplant".
- I-3 `ProzessTest.kt` Z. 341 schreibt `origin_causes` weiter als `'[]'` (Review I-3, unverändert; liest niemand).
- I-4 DoD Punkte 1 und 2 gegen Code ohne Abweichung: ein `find` mit `index?` und Primärschlüssel ohne Angabe
  (`PostgresStores.kt` Z. 359 ff., `NULLS LAST`), `list` ohne `state` mit `DELETED` aufsteigend nach UTF-8-Bytes
  (Z. 66 ff.); `CauseSet` mit `origins`/`actors` samt Codec und Fall je `CauseOrigin`; `ProcessDeclarations` und
  `correlationId`; `x_`-Attribute ohne Pflicht in `durchstich.sql`, `anzeigename.json`, `anzeigename-1.1.0.json`.
  Die Aussage „rot unter Mutation" für `list` gilt nicht für die Ordnung (Review M-4, äquivalente Mutation im Aufbau),
  für `state`/`DELETED` ist sie belegt (`PersistenzSignaturenTest`, `IamBackgroundWorkPortTest`).

