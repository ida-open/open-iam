# ADR-0179: Eigene Datensätze eines externen Moduls über einen Arbeitsbereich

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), e), g), i), j),
[LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt, nichts davon abgelöst

**Schärft:** [SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 1, 2 und 5, neu Nr. 7,
[SPEC-123](../../../spec/specification.md#spec-123--audit-ereignis) a) bis c) und e),
[SPEC-256](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 1, 5 und 11,
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6,
[SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 2,
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 9,
[SPEC-085](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne außerhalb des Frameworks prüft Anträge, erteilt Genehmigungen und erfasst danach Bedarfe über
`DesiredStateRecorder`. Genehmigung und Bedarf müssen in einem Commit stehen; sonst gibt es nach einem Abbruch eine
Genehmigung ohne Wirkung oder einen Bedarf ohne Genehmigung.

Die Spezifikation setzt das schon voraus: Bedarfe entstehen „in der Transaktion ihrer fachlichen Änderung“ (`SPEC-676`
Nr. 1), und die Fachdomäne führt einen „eigenen autoritativen, unveränderlichen Freigabedatensatz“ (`SPEC-675` Nr. 5
c)). Sie sagt aber nicht, wo dieser Datensatz liegt:

- `SPEC-446` kennt Tabellen nur für Module des Frameworks (`blf_`, `iam_`).
- `UnitOfWork` und `RecordStore` sind öffentlich. Wer sie unmittelbar nutzt, muss aber Rechtezähler, Mandantensatz,
  Wiederholung und Audit selbst richtig ordnen und erreicht jede Tabelle der Installation.
- Für ein eigenes Audit-Ereignis gibt es keinen Weg.

Ohne eine Festlegung ist die Bibliothek für externe Fachdomänen kaum nutzbar. Die Entscheidung gehört deshalb vor den
ersten Signaturstand der Provisionierungsbibliothek, auch wenn sie nur `blf-api` ändert.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), g) und i) sagen die Nutzung
durch andere Fachdomänen, die gemeinsame Erfassung und deren fachliche Verantwortung zu. Das Lastenheft bleibt
unverändert.

## Entscheidung

Wir wählen **einen Arbeitsbereich je externem Modul, `ModuleWorkspace`**, weil er die gemeinsame Transaktion erlaubt und
dem Modul zugleich nur seine eigenen Tabellen gibt.

1. **Transaktion:** Das Modul führt seine fachliche Änderung in `execute` aus. Der Arbeitsbereich öffnet die
   Transaktion, nimmt die ersten Sperren in der richtigen Reihenfolge, wiederholt bei Konflikten und schreibt das Audit
   zuletzt. Vor `READY` weist er ab wie jeder Driving Port. Sonst könnte ein Aufruf nach einem Restore eine alte
   Genehmigung verbrauchen, bevor der Restore erfasst ist. Schreiben darf vorher allein ein Teilnehmer, den die
   Initialisierung gerade zum Anwenden der Ablage gerufen hat, und dieser auch in einem gesperrten Mandanten: Eine
   Einschränkung aus der Ablage ginge dort sonst verloren.
2. **Tabellen** heißen `ext_<kürzel>_…` und gehören immer einem Mandanten. So greifen Mandantentrennung, Löschlauf und
   Austragen ohne neuen Mechanismus.
3. **Audit:** eine neue Aktion mit Kennungen und Codes, ohne Freitext und ohne Werte.
4. **Sperren:** eigene Datensätze, danach die der Provisionierungsbibliothek, zuletzt der Kettenkopf. Rückrufe der
   Bibliothek lesen eigene Datensätze ohne Sperre. Die einzige Ausnahme ist ein eigener `OrderStore`; er muss bei der
   Erstübernahme schreiben. Ein dort entstehender Deadlock ist ein Konflikt mit Wiederholung, nie eine Teilwirkung.
5. **Restore:** Genehmigungen stehen nach einem Restore auf dem Stand der Sicherung und könnten inzwischen verbraucht
   oder widerrufen sein. Der Arbeitsbereich nennt deshalb die Kennung des letzten erfassten Restores. Eine Genehmigung
   hält sie bei der Erteilung fest und gilt nur, solange sie gleich ist. Kein Lauf muss dafür Datensätze ändern, und
   gesperrte Mandanten brauchen keinen Sonderweg.
6. **Grenze:** Das schützt vor Versehen, nicht vor bösartigem Code im selben Prozess.

`ModuleWorkspace` ist ein öffentlicher Vertrag, kein Port nach `SPEC-279` Nr. 1: Das externe Modul gehört wie ein
IAM-Modul zur Anwendungsschicht.

### Geprüfte Abläufe

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Fehler nach `record`, vor dem Commit | weder Datensatz noch Bedarf noch Audit | `PRV-CT-103` |
| Zwei Transaktionen über dieselben Ressourcen, umgekehrte Reihenfolge der Eingabe | beide vollständig | `PRV-CT-103` |
| Erstübernahme, Abbruch zwischen Auftrag und Bezug zur Freigabe | keines von beiden | `PRV-CT-103` |
| Genehmigung verbraucht, danach Restore auf den Stand davor | gilt nicht, bis sie erneut erteilt ist | `PRV-CT-104` |
| Zweiter Restore, seine Uhrzeit liegt vor der des ersten | Kennung wechselt trotzdem | `PRV-CT-104` |
| Restore bei gesperrtem Mandanten, danach Aufheben | Genehmigung gilt nicht | `PRV-CT-104` |
| Aufruf der Fachdomäne während der Initialisierung mit Restore | abgewiesen, Genehmigung unverbraucht | `E2E-067` |
| Ablage nennt eine Einschränkung, Mandant gesperrt | Teilnehmer schreibt sie vor `READY` | `E2E-067` |
| Abbruch beim Erfassen des Restores | Prüfpunkt und Restore-Zeile beide oder keines | `PRV-CT-104` |
| Mandant wird gelöscht, Tabellen des Moduls belegt | alle Zeilen entfernt | `E2E-067` |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| `UnitOfWork` und `RecordStore` unmittelbar | Kein neuer Vertrag | Sperren, Wiederholung und Audit je Modul neu; alle Tabellen erreichbar |
| Anträge und Genehmigungen als Objekte | Kein Tabellenpräfix | Mehrere Objekte und die Bedarfe stehen nicht in einem Commit |
| Eigene Datenbank der Fachdomäne | Volle Trennung | Keine gemeinsame Transaktion, gegen [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) g) |
| **Arbeitsbereich je Modul (gewählt)** | Ein kleiner Vertrag, alles Übrige besteht | Ein neuer öffentlicher Vertrag und eine Audit-Aktion |

Für den Restore war die Alternative, dass jedes Modul über `InitializationParticipant.applyRestore` seine offenen
Genehmigungen entwertet. Dafür müsste es alle Mandanten aufzählen und auch in gesperrten schreiben können; ein
vergessener Schritt ließe alte Genehmigungen gelten.

## Konsequenzen

- Positiv: Antrag, Genehmigung, Bedarf und Audit stehen ohne eigene Datenbank in einem Commit.
- Positiv: Kein neuer Port, kein neuer Zustand, kein neuer Fehlercode.
- Negativ: Der Vergleich der Restore-Kennung liegt beim Modul. Das Framework kennt die Bedeutung seiner Datensätze nicht
  und kann ihn nicht erzwingen; die Anwenderdokumentation nennt ihn als Pflicht.
- Negativ, akzeptiert: Ein Restore ohne `RestoreNotice` ändert die Kennung nicht. Das gilt für jede andere Folge eines
  Restores ebenso (`SPEC-428` Nr. 6).
- Pflicht des Betreibers: Jeder Restore braucht eine neue `restoreId`. Enthält die Sicherung die Kennung schon, fehlen
  alle Folgen des Restores, nicht nur diese. Das gilt heute schon; die Betriebsdokumentation nennt es.
- Negativ, akzeptiert: Zwei Module mit gleichem Kürzel fallen nur auf, wenn eine Komposition beide bindet.
- Ausgeschlossen: Tabellen ohne Mandant. Sie ließen sich später ergänzen.
- Folgepflicht: Vertrag und Regeln vor dem ersten Signaturstand der Provisionierungsbibliothek; Kapitel für Fachdomänen
  in der Anwenderdokumentation.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PERS-CT-36`, `PRV-CT-103`, `PRV-CT-104` | `make contract-test`, `make integration-test` |
| E2E | `E2E-067` | `make e2e-embedded` |
| Signaturstand | `ModuleWorkspace`, `ModuleAuditEvent` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Stellen, die der Entwurf nicht nennt,
sind dabei nachgezogen: `SPEC-061` (Inhalt von `blf-api`), `SPEC-446` Nr. 6 und die Zuordnungen zu den Anforderungen.

**SPEC-446 Nr. 1,** Tabelle, neue letzte Zeile: „Datensätze externer Module · `RecordStore` über `ModuleWorkspace` (Nr.
7) · das jeweilige Modul“.

**SPEC-446 Nr. 2,** statt des Satzes zu den Präfixen:

> Tabellen eines Moduls, dessen Artefaktname mit `blf-` beginnt, tragen den Präfix `blf_`, mit `open-iam-` den Präfix
> `iam_`, Tabellen ohne Mandant `blf_installation_` (SPEC-256 Nr. 11). Tabellen jedes anderen Moduls heißen
> `ext_<kürzel>_<name>` mit `<kürzel>` aus `[a-z][a-z0-9]{1,15}`, sind mandantengebunden und tragen alle dasselbe
> Kürzel. Ein anderer Name, eine Tabelle ohne Mandant und ein Kürzel, das zwei Module der Komposition verwenden, sind
> ein Programmfehler beim Binden der Ressourcen (Ausnahme ohne Fehlercode). Deklarationen, die ein Aufrufer dem Testkit
> übergibt, und die Probetabellen (SPEC-441 Nr. 9) sind davon ausgenommen.

**SPEC-446 Nr. 5,** Zeile `blf_restore`: „(erfasste Restores je Mandant, je mit der `sequence` des Prüfpunkts nach
SPEC-222 Nr. 5 (d), geschrieben in der Transaktion dieses Prüfpunkts) · Index `sequence`“.

**SPEC-446 Nr. 7,** neu:

> 7. **Arbeitsbereich eines externen Moduls:** Ein Modul außerhalb des Frameworks erreicht die Datenhaltung allein über
>    den Vertrag `ModuleWorkspace` in `blf-api`, umgesetzt von `blf-engine`. Die Komposition bindet je Modul eine
>    Instanz an dessen Schemaressource und gibt ihm keinen anderen Persistenz-Port.
>
>    ```text
>    ModuleWorkspace {
>      execute<T>(tenantId: TenantId, work: (tx: Transaction) -> T): T
>      records: RecordStore
>      audit(tx: Transaction, tenantId: TenantId, event: ModuleAuditEvent)
>      lastRestoreId(tx: Transaction, tenantId: TenantId): Text?
>    }
>    ModuleAuditEvent { actor: PrincipalRef, correlationId: Text, recordType: Text, recordId: UUID, transition: Text,
>                       outcome: EXECUTED | REJECTED, code: Text? }
>    ```
>
>    - a) Solange `state` nicht `READY` ist, weist `execute` mit `NOT_INITIALIZED` ab, vor jedem Zugriff auf die
>      Datenhaltung (SPEC-428 Nr. 2 a)). Ausgenommen ist ein Aufruf in SPEC-428 Nr. 3 f), mit dem ein Teilnehmer der
>      Fachdomäne die Ablage auf ihren Bestand anwendet (SPEC-676 Nr. 1 d)). Das ist allein ein Aufruf innerhalb von
>      `applyRestrictionLog` oder `applyArchivedMarks`, auf demselben Thread und für den dort übergebenen Mandanten; er
>      gelingt in jedem Zustand, in dem die Initialisierung den Teilnehmer für diesen Mandanten ruft, auch in
>      `SUSPENDED` und `DELETION_PENDING`. `execute` öffnet eine Transaktion des Mandanten, sperrt den Rechtezähler
>      geteilt und danach den Mandantensatz geteilt. Ist der Mandant sonst nicht `ACTIVE`, gilt dessen Code nach
>      SPEC-301, und `work` läuft nicht. Ein Konflikt wiederholt `work` nach SPEC-441 Nr. 2; danach ist er
>      `PERSISTENCE_UNAVAILABLE`. `work` hat deshalb keine Wirkung außerhalb der Transaktion. Ein `execute` in einem
>      anderen ist ein Programmfehler (Ausnahme ohne Fehlercode). Eine Berechtigung prüft `execute` nicht; das tut das
>      Modul vor dem Aufruf.
>    - b) `records` bedient allein die Tabellen der eigenen Ressource; jede andere ist ein Programmfehler ohne Zugriff.
>      `eraseTenant` steht dort nicht zur Verfügung. Datensätze zu einem gelöschten Objekt entfernt das Modul in
>      `applied`, beim Löschprotokoll in `replayDeletion`. `records` und `lastRestoreId` nehmen auch die Transaktion,
>      die `MutationGuard`, `MutationParticipant` und die Verträge der Provisionierungsbibliothek (SPEC-674 Nr. 3)
>      übergeben.
>    - c) `audit` sammelt Ereignisse; `execute` schreibt sie als letzten Schritt. Außerhalb von `execute` ist es ein
>      Programmfehler; schreibt das Modul in einem Vertrag nach b), belegt das das Audit-Ereignis des auslösenden
>      Vorgangs mit derselben `correlationId`. `recordType`, `transition` und `code` bestehen aus Großbuchstaben,
>      Ziffern und Unterstrich, höchstens 64 Zeichen; ein anderer Text ist ein Programmfehler. Eine Abweisung erfasst
>      das Modul in einem eigenen `execute` (SPEC-442).
>    - d) In einer Transaktion schreibt das Modul zuerst eigene Datensätze, aufsteigend nach Tabelle und Schlüssel, und
>      ruft danach `DesiredStateRecorder.record` höchstens einmal. Ein Rückruf der Provisionierungsbibliothek liest
>      eigene Datensätze ohne Sperre. Ausgenommen ist ein `OrderStore` der Fachdomäne (SPEC-675 Nr. 5 c)): Er schreibt
>      in der übergebenen Transaktion nach den Datensätzen der Bibliothek den Bezug des Auftrags zur Freigabe und, wo er
>      die Aufträge selbst hält (SPEC-674 Nr. 3 a)), diese. Ein Deadlock ist dort ein `CONFLICT` und wird wiederholt.
>    - e) `lastRestoreId` nennt die `restoreId` des zuletzt mit `RestoreNotice` erfassten Restores des Mandanten, also
>      die mit der höchsten `sequence` in `blf_restore`, sonst keinen Wert. Eine Genehmigung hält diesen Wert bei der
>      Erteilung fest. Weicht er beim Verbrauch ab, gilt sie nicht, bis sie erneut erteilt ist; auch ein fehlender Wert
>      zählt. Der Löschlauf eines Mandanten (Nr. 3 i)) und das Austragen (SPEC-428 Nr. 8 b)) gelten unverändert; solange
>      eine Tabelle des Moduls Datensätze führt, ist das Austragen `IN_USE`.

**SPEC-428 Nr. 2,** nach dem ersten Satz:

> Dasselbe gilt für `ModuleWorkspace.execute` mit der Ausnahme nach SPEC-446 Nr. 7 a).

**SPEC-386 Nr. 6,** Sperrreihenfolge, nach den Prozessinstanzen:

> Datensätze eines externen Moduls (aufsteigend nach Tabelle und Schlüssel; ausgenommen die eines `OrderStore` der
> Fachdomäne, der sie nach denen der Bibliothek schreibt, SPEC-446 Nr. 7 d)), Datensätze der Provisionierungsbibliothek
> (Ressourcen aufsteigend nach `resourceId`),

**SPEC-123:**

- a) Der Aufbau des Ereignisses führt nach `domainProvisioning?` zusätzlich `domainRecord?`; dazu der Satz:
  „`domainRecord { moduleId, recordType, transition, code? }` steht nur bei `DOMAIN_RECORD_CHANGE` (SPEC-446 Nr. 7 c));
  `moduleId` ist das Kürzel des Moduls.“
- b) neue Aktion `DOMAIN_RECORD_CHANGE`.
- c) neuer Bezug „`DOMAIN_RECORD` für einen Datensatz eines externen Moduls (`id` = `recordId`, ohne `version`, SPEC-446
  Nr. 7)“.
- e) Die Aufzählung der erfassten Abweisungen nennt nach der Provisionierungsbibliothek „die eines externen Moduls
  (SPEC-446 Nr. 7 c))“.

**SPEC-256:** Nr. 1 nennt neben `blf_` und `iam_` die externen Module mit dem Präfix `ext_` (SPEC-446 Nr. 2); Nr. 5 und
Nr. 11 a) führen `ext_` in ihrer Aufzählung.

## Fälle

| Fall | Inhalt |
|---|---|
| `PERS-CT-36` | `RecordStore` mit der Ressource eines externen Moduls: Eigene Tabelle bedient, Mandanten getrennt. Falscher Präfix, zwei Kürzel in einer Ressource, gleiches Kürzel zweier Module, Tabelle ohne Mandant: je Ausnahme beim Binden |
| `E2E-067` | Basiskomposition mit einem Testmodul: (a) `records` weist fremde, `blf_`- und `iam_`-Tabellen und `eraseTenant` ohne Zugriff ab. (b) `execute`: Mandant gesperrt, `work` läuft nicht, `TENANT_SUSPENDED`; Konflikt zweier Transaktionen, `work` läuft erneut, ein Ergebnis und ein Audit-Ereignis; verschachtelt: Ausnahme; Ausnahme in `work` nach `audit`: kein Datensatz, kein Audit; das Anhängen des Ereignisses scheitert: kein Datensatz; der Commit scheitert: kein Audit; Freitext in `code`: Ausnahme; vor `initialize`, während Schritt d) mit `RestoreNotice` und nach `shutdown`: `NOT_INITIALIZED`, `work` läuft nicht. In Schritt f) schreibt der Teilnehmer des Testmoduls in `applyRestrictionLog`, je in einem Mandanten in `ACTIVE`, `SUSPENDED` und `DELETION_PENDING`: gelingt, mit Audit; nach `CANCEL_DELETION` gilt die Einschränkung; zugleich ein Aufruf von einem anderen Thread, und einer des Teilnehmers für einen anderen Mandanten: `NOT_INITIALIZED`. (c) Löschlauf entfernt alle Zeilen des Mandanten, keine eines anderen. (d) Austragen erst `IN_USE`, nach dem Leeren `DEREGISTERED` |
| `PRV-CT-103` | Genehmigung, Bedarf und Audit in einem Commit; Fehler nach `audit` und `record`: nichts davon. Zwei gleichzeitige Transaktionen über dieselben zwei Ressourcen in umgekehrter Eingabereihenfolge: beide Ergebnisse vollständig. Erstübernahme einer einzelnen Ressource durch eine externe Fachdomäne: Auftrag und Bezug zur Freigabe in einem Commit; Abbruch davor: keines von beiden |
| `PRV-CT-104` | Offene Genehmigung, danach Restore mit Angabe: nicht verwendbar, nach erneuter Erteilung verwendbar. Zweiter Restore auf eine Sicherung, die den ersten enthält, mit früherem `restoredAt`: wieder nicht verwendbar. Mandant beim Restore gesperrt, danach aufgehoben: nicht verwendbar. Abbruch nach dem Schreiben der Restore-Zeile, vor dem Commit des Prüfpunkts: keine Zeile; die Wiederholung ergibt genau eine, mit der `sequence` des Prüfpunkts |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Der Speicher nimmt eine `ext_`-Tabelle ohne Mandant an | `PERS-CT-36` |
| `records` reicht jede Tabelle durch | `E2E-067` (a) |
| `execute` prüft den Zustand des Mandanten nicht | `E2E-067` (b) |
| `execute` prüft den Zustand des Frameworks nicht | `E2E-067` (b) |
| Während Schritt f) gelingt jeder Aufruf von `execute` | `E2E-067` (b) |
| Beim Anwenden der Ablage weist `execute` einen gesperrten Mandanten ab | `E2E-067` (b) |
| Die Ausnahme gilt allein in `SUSPENDED` | `E2E-067` (b) |
| Die Zeile in `blf_restore` entsteht in eigener Transaktion | `PRV-CT-104` |
| `audit` schreibt in eigener Transaktion | `E2E-067` (b), `PRV-CT-103` |
| Der Löschlauf übergeht `ext_`-Tabellen | `E2E-067` (c) |
| Der Bezug zur Freigabe entsteht nach dem Commit des Auftrags | `PRV-CT-103` |
| `lastRestoreId` liefert nie einen Wert | `PRV-CT-104` |
| `lastRestoreId` wählt nach `restoredAt` statt nach `sequence` | `PRV-CT-104` |

## Sicht

Die Tabelle der Verträge erhält die Zeile `ModuleWorkspace` (`blf-api`, umgesetzt vom BLF-Kern, gerufen von externen
Fachdomänen).

## Gesucht nach

`RecordStore`, `UnitOfWork`, `blf_installation_`, `iam_`, `blf_restore`, `restoreId`, `RestoreNotice`, `applyRestore`,
`InitializationParticipant`, `OrderStore`, `DesiredStateRecorder`, `Sperrreihenfolge`, `Probetabelle`,
`domainProvisioning`, `eraseTenant`, `NOT_INITIALIZED`, `applyRestrictionLog`, `applyArchivedMarks`. Gelesen:
`SPEC-123`, `SPEC-222` Nr. 5, `SPEC-256` Nr. 1, 5 und 11, `SPEC-279` Nr. 1, `SPEC-299` Nr. 1 und 2, `SPEC-301` Nr. 5,
`SPEC-386` Nr. 6, `SPEC-428` Nr. 1 bis 8, `SPEC-440` Nr. 6, `SPEC-441` Nr. 2 und 9, `SPEC-442`, `SPEC-446`, `SPEC-674`
Nr. 3, `SPEC-675` Nr. 5, `SPEC-676` Nr. 1, `SPEC-680`, `SPEC-984`.

## Trigger für Re-Evaluierung

- Ein externes Modul braucht eine Tabelle ohne Mandant. Ort: Beobachtungs-Register unter
  `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`. Der Inhalt stand zuvor als Punkt 3 in
  [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) und ist dort entfernt.
- 2026-12-23: Befunde des Reviews eingearbeitet: Abweisung vor `READY`, Zeitpunkt der Restore-Zeile, Fälle zum Audit.
- 2026-12-23: Befund des Gegenlesens eingearbeitet: Die Ausnahme gilt auch bei beantragter Löschung des Mandanten.
- 2026-12-23: `Accepted` durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
- Die Make-Targets der Fitness-Function-Tabellen nennen den Soll-Zustand der Gates
  ([`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)); ob ein Target existiert, sagt
  `make help`, und seine Bindung steht in [`harness/README.md`](../../../harness/README.md#sensors-feedback-gates)
  §Sensors.
