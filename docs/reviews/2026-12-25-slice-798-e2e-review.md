# Review-Report: Prüfung des Mandanten vor der Wahl der Sperrart — 2026-12-25

**Review-Art:** Design (Spezifikation) · **Gegenstand:** `s-798-e2e020.patch` (115c52e1), gelesen gegen `main`
`3db4e3f04`, angewendet auf `5331c5129`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), b),
[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b); SPEC-300 Nr. 3, SPEC-301 Nr. 2 und Nr. 6,
SPEC-302, SPEC-386 Nr. 6, SPEC-440 Nr. 5 a), SPEC-441, SPEC-648, `ISO-07`, `E2E-020`; Sicht;
[ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md); Code der Driving Ports auf `main`.

**Verfahren:** gelesen, kein Testlauf. Weitere ADRs mit „Rechtezähler“ oder „Mandantensatz“ sind nur per Textsuche
durchgesehen. Patch und Gegenvorschlag in einer Wegwerfkopie angewendet, d-check je ohne Befund.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert nicht | d) sagt ohne Ausnahme, eine Abweisung nach b) lese kein Modell, kein Regelpaket und keine Abbildung. Wird der Mandant erst zwischen der vorgezogenen und der zweiten Prüfung gesperrt, hat der Aufruf diese Stände nach e) schon gelesen. Offen bleibt auch, ob die zweite Prüfung vor oder nach dem Versionsvergleich steht. | SPEC-300 Nr. 3 d) gegen e); SPEC-386 Nr. 6 | Patch, SPEC-300 Nr. 3 | ja, Review | Zusage ohne ihre Ausnahme |
| F-2 | LOW | e) nennt als Grundlage der Sperrart nur Modell, Regelstände und Abbildungen. SPEC-648 bestimmt sie aus dem Entscheidungsmodell, die Betreiberbindung aus ihrem Stand. | SPEC-648 | Patch, SPEC-300 Nr. 3 e) | ja, Review | Liste zu eng |
| F-3 | LOW | „liest … den Rechtezähler“ trifft nicht jede Operation. `RuleCatalogPort.activate` erhöht ihn vor der Prüfung des Mandanten; die Abweisung rollt das zurück. | SPEC-386 Nr. 6 | Patch, SPEC-300 Nr. 3 d) | ja, Review | Zusage zu weit |
| F-4 | MEDIUM, für den Bau-Slice | `ObjectComponent.commandAccess` ruft nach dem Rechtezähler zuerst `rightsMutation.verify` und danach die Prüfung des Mandanten. `verify` liest Modell, Regelstände und Abbildungen. Wird der Mandant dazwischen gesperrt, kann der Aufruf statt mit `TENANT_SUSPENDED` mit einem Konflikt oder Modellfehler enden. | SPEC-300 Nr. 3 e) | `ObjectComponent.kt` · `commandAccess` | ja, Unit | Reihenfolge |

F-1 bis F-3 widersprechen weder Lastenheft noch ADR und lassen keine Zusage ohne Prüfform. Sie sollten trotzdem mit in
den Einbau, weil der Bau-Slice sonst zwischen d) und e) wählen muss.

## Wortlaut

Fertig in `s-798-e2e020-r2.patch`; er ersetzt den geprüften Patch.

**SPEC-300 Nr. 3 d), am Ende anfügen:**

> Wird der Mandant erst nach der vorgezogenen Prüfung nach e) gesperrt, weist ihn die zweite ab; gelesen ist dann
> außerdem allein, woraus der Aufruf die Sperrart bestimmt hat. Eine der Prüfung vorangehende Erhöhung des
> Rechtezählers wird zurückgerollt.

**SPEC-300 Nr. 3 e), ab „Bestimmt der Aufruf“:**

> Bestimmt der Aufruf die Sperrart vorab aus Ständen des Mandanten, etwa Modell, Regelständen, Abbildungen oder
> Entscheidungsmodell, prüft er davor b) mit `lock` `NONE`. Wer dort abgewiesen wird, liest diese Stände nicht und
> sperrt den Rechtezähler nicht. Nach dem Rechtezähler gilt b) erneut, vor dem Vergleich der Versionen nach SPEC-386
> Nr. 6 und vor jedem weiteren Lesen. `suspendOwn` folgt SPEC-301 Nr. 2. Eine Sperre des Mandanten wird …

**SPEC-386 Nr. 6:**

> … erst nach der Prüfung des Mandanten (SPEC-300 Nr. 3 e)); nach der Sperre, bei einem solchen Aufruf nach der
> erneuten Prüfung des Mandanten, vergleicht sie deren Versionen und beginnt bei einer Abweichung neu.

Die Historienzeile ist angeglichen.

## Antworten

- **Mandantentrennung und Fail-closed:** nicht schwächer. Vor der ersten Prüfung wird allein der Mandantensatz des
  Aufrufs gelesen; ohne ihn steht nicht fest, ob es den Mandanten gibt.
- **Zweite Prüfung:** bleibt Pflicht, geteilt gesperrt bis zum Commit; `ISO-07` belegt die Folge.
- **Verklemmen:** nein. `NONE` nimmt keine Sperre, die Folge Rechtezähler vor Mandantensatz bleibt.
- **Aufwand:** eine Abfrage je Versuch in der Lesetransaktion, die ohnehin läuft. Zumutbar.
- **Nebenwirkung, erwünscht:** Ein gesperrter Mandant mit defektem Modell erhält `TENANT_SUSPENDED` statt eines
  Modellfehlers.

## Betroffene Ports

Gesucht wurde auf `main` nach `CounterKey.Rights`, `tenants.find`, `prepare` und den Umsetzungen der Driving Ports.
Der Stand `5331c5129` bringt keine weitere Stelle.

**Zu ändern im Bau-Slice**

| Port und Operation | Stelle |
|---|---|
| `ObjectCommandPort` `create`, `update`, `delete`, `createRelation`, `deleteRelation` | `ObjectComponent.plannedMutation`: Prüfung mit `NONE` vor `prepare`, in derselben Lesetransaktion, bei jedem Versuch; `commandAccess`: zweite Prüfung vor `verify` |
| `IdentityPort.create` | `PersonCreation` läuft über `ObjectComponent.create`; damit erledigt, eigener Testfall |
| `OrganisationPort.createUnit` | `OrganisationRootCreation`, ebenso |

**Bestimmt die Sperrart vorab, hält die Regel schon**

| Port | Stelle |
|---|---|
| `OperatorBindingPort.apply` | `AdoptOperatorBindings`: `requireActiveTenant` mit `NONE`, dann Planung, dann Rechtezähler und Mandant |
| `BackgroundWorkPort`, Neuberechnung | `RecalculationRunner`: Die Übernahme prüft den Mandanten vor `prepare`, `complete` prüft erneut. Wird er dazwischen gesperrt, ruht der Auftrag. Keine Änderung nötig |
| `BackgroundWorkPort` und `ProcessStepPort`, Prozessbefehle | `ObjectProcessObjectCommands`, `ObjectProcessRelationCommands`: laufen im Schritt nach Rechtezähler und Prüfung des Mandanten |

**Bestimmt nichts vorab, nicht betroffen:** `ObjectQueryPort`, `RuleCatalogPort`, `SchemaQueryPort`, `AllowlistPort`,
`ProcessInstanceQueryPort`, `MessageIntakePort` (eigener Vertrag, SPEC-301 Nr. 6 c)), `IamBackgroundWorkPort` und die
übrigen Arbeiten von `BackgroundWorkPort`.

**Auf `main` noch ohne Umsetzung:** unter anderem die übrigen Operationen von `IdentityPort` und `OrganisationPort`,
`IdentityLifecyclePort`, `RoleCatalogPort`, `RoleAssignmentPort`, `AccessRequestPort`, `AccessGrantPort`,
`SourcePort`, `InventoryPort`, `TargetMappingPort`, `TargetAdoptionPort`, `TenantAdministrationPort`,
`BusinessLogicRuntime`. Wer dort die Sperrart vorab bestimmt, folgt e) beim Bau.

## Negativbefunde

- Decken-Regel: Der Patch nennt weder ADR noch Slice.
- `E2E-020` prüft die Zusage aus d) für den schon gesperrten und den unbekannten Mandanten; die Gegenprobe belegt die
  Erfassung.
- Kein Widerspruch zu den drei gelesenen ADRs gefunden.

## Summary

HIGH 0 · MEDIUM 2 (davon 1 für den Bau-Slice) · LOW 2 · INFO 0

## Verdikt

**Frei: ja**, empfohlen in der Fassung `s-798-e2e020-r2.patch`. Übergabe von F-4 und der Portliste an den Bau-Slice.
