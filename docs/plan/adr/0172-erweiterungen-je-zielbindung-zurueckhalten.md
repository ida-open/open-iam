# ADR-0172: Erweiterungen je Zielbindung zurückhalten

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), j), l),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt, kein Teil davon abgelöst: Sie kennt
Zurückhalten allein nach einem Restore

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration) Nr. 3 und Nr. 4 c),
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und Nr. 5,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 f) und
neu Nr. 6, [SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek)
Nr. 2 und Nr. 3, [SPEC-680](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne) Nr. 1 und Nr. 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne gibt eine Zielbindung für eine bestimmte Zielumgebung frei. Ändert sich die Umgebung, etwa weil ein
Cluster Netzwerkregeln nicht mehr durchsetzt, will sie keine neuen Zugänge mehr einrichten, Entzüge aber weiter
ausführen. Kein vorhandener Weg leistet das: `ReleaseCheck` gilt der ganzen `desiredVersion` und verwirft auch den
Entzug (`SPEC-677` Nr. 2 c)), `blockBinding` hält alles an, und `RestoreHold` und `HELD` gehören zum Restore. Anlass ist
ein Anliegen der externen Fachdomäne Open NET, Material eines Dritten.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) verlangt vor jedem
Schreibaufruf eine gültige fachliche Freigabe, und i) gibt die Verantwortung dafür der Fachdomäne. Offen ist, wie sie
einen Teil ihrer Freigabe aussetzt. Das Lastenheft verlangt nirgends, dass eine Erweiterung sofort läuft.

## Entscheidung

Wir wählen **eine gespeicherte Sperre je Zielbindung, die allein Erweiterungen zurückhält. Die Fachdomäne setzt und
beendet sie; zusätzlich kann eine Bindung verlangen, dass die Umgebung regelmäßig bestätigt wird. Zustand `HELD`,
Prüfstelle und Wiederanlauf sind die vorhandenen der Restore-Sperre**.

1. **Setzen und beenden.** Die Fachdomäne setzt die Sperre mit einer Ursache, einem eigenen kurzen Code. Setzen gelingt
   immer; eine zweite Ursache tritt neben die erste. Beendet wird je Ursache, und nur, wer den aktuellen Stand kennt,
   kann es. So beendet niemand die Sperre eines anderen mit.
2. **Wirkung.** Vor jedem Schreibaufruf liest die Bibliothek die Sperre in der Transaktion, die den Aufruf freigibt.
   Erweiternde Aufträge gehen ohne Versuchsverbrauch nach `HELD`. Einschränkende und neutrale laufen. Hat das Setzen
   geantwortet, wird kein erweiternder Aufruf mehr freigegeben; ein vorher freigegebener kann noch gesendet werden und
   wirken, wie [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) es sagt.
3. **Bestätigung mit Höchstalter statt Sperre beim Prozessstart.** Eine Bindung kann ein Höchstalter nennen; es wird mit
   ihr freigegeben. Ohne Bestätigung der Umgebung, die jünger ist, sind Erweiterungen zurückgehalten. Nach einem
   längeren Stillstand ist die Bestätigung abgelaufen, und die Sperre gilt von selbst. Startet nur eine von mehreren
   Instanzen neu, ändert sich nichts.
4. **Mehrere Gründe.** Restore-Sperre, gesetzte Sperre und fehlende Bestätigung wirken nebeneinander. Das Ende eines
   Grunds beendet nur diesen.
5. **Wiederanlauf.** Besteht kein Grund mehr, laufen die Aufträge mit dem dann geltenden Sollzustand, auch wenn der
   Prozess dazwischen abbricht.
6. **Ursache.** Die Lesesicht nennt je zurückgehaltenem Auftrag die Gründe und je Bindung die Ursachen der Fachdomäne.
   `ErrorCode` bleibt geschlossen: Zurückhalten ist kein Fehler.
7. **Verengende Korrekturen** laufen, soweit die Bibliothek sie als einschränkend erkennt. Wie sie Mengen und geordnete
   Werte vergleicht, legt [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) fest. Ohne sie bleibt jede Änderung
   eines berechtigenden Felds erweiternd und wartet.
8. **`iam`** hat diese Sperre nicht; dort gilt allein die Wiederanlaufsperre.

**Zum Wunsch „nach jedem Prozessstart gesperrt“:** Die Entscheidung erfüllt ihn nicht wörtlich. Startet die ganze
Installation schneller neu, als das Höchstalter abläuft, gilt die letzte Bestätigung weiter. Ein Prozessstart sagt
nichts über die Zielumgebung; entscheidend ist, wie alt die letzte Beobachtung ist. Wer es enger will, wählt ein
kürzeres Höchstalter oder setzt beim Start die Sperre selbst.

**Geprüfte Abläufe** — gesucht nach einem Entzug, der hängen bleibt, und einem Zugang, der ohne Freigabe entsteht:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Sperre gesetzt, Entzug und Erweiterung derselben Ressource offen | Entzug läuft, Erweiterung `HELD` | `PRV-CT-94` |
| Sperre zwischen zwei Aufrufen eines erweiternden Auftrags | zweiter Aufruf nicht begonnen, Teilwirkung erfasst, `HELD` | `PRV-CT-94` |
| Erweiterung `HELD`, danach ein Entzug mit neuer Sollversion | Entzug wartet nicht; der alte Auftrag ist überholt | `PRV-CT-94` |
| Aufruf mit unbekanntem Ausgang, dann Sperre | Schreibsperre und Klärung gehen vor; danach `HELD` | `PRV-CT-94` |
| Ende der Sperre, während ein Worker nach `HELD` übergeht | der Übergang liest erneut und schreibt `PENDING`; kein Auftrag bleibt liegen | `PRV-CT-95` |
| Abbruch zwischen Ende der Sperre und Wiederanlauf | der nächste Arbeitslauf findet die Aufträge | `PRV-CT-95` |
| Restore-Freigabe bei gesetzter Sperre, und umgekehrt | bleibt `HELD`, bis beide beendet sind | `PRV-CT-95` |
| Zwei Personen: eine beendet, eine setzt mit neuer Ursache | die Beendigung mit altem Stand scheitert | `PRV-CT-95` |
| Zwei Ursachen, eine wird mit aktuellem Stand beendet | bleibt `HELD`, bis auch die andere beendet ist | `PRV-CT-95` |
| Ein beobachtender Dienst will die Sperre eines Menschen beenden | abgewiesen und auditiert; bestätigen darf er | `PRV-CT-95` |
| Die Uhr des Beobachters geht etwas vor | Bestätigung gilt als jetzt | `PRV-CT-96` |
| Eine Instanz startet neu | keine Wirkung auf die anderen | `PRV-CT-96` |
| Alle Instanzen stehen länger als das Höchstalter | Erweiterungen warten bis zur Bestätigung | `PRV-CT-96` |
| Eine langsame Prüfung meldet eine alte Beobachtung | es zählt der Zeitpunkt der Beobachtung, nicht der Meldung | `PRV-CT-96` |
| Bestätigung bei gesetzter Sperre | die Sperre bleibt | `PRV-CT-96` |
| Restore mit Angabe | keine Bestätigung der Sicherung gilt; eine gesetzte Sperre der Sicherung bleibt | `PRV-CT-97` |
| Ständiges Setzen und Beenden bei einem dauernd scheiternden Auftrag | Versuche bleiben gezählt; die Quarantäne greift | `PRV-CT-95` |

**Durchdacht:**

- **Neutrale Aufträge** laufen wie unter der Restore-Sperre. Was einen Zugang gewährt, sagt die Klasse.
- **Fehlender Connector, Versionssperre, fehlende Zuordnung von Zugangsdaten** werden vorher geprüft und behalten ihre
  Folge. Die neue Sperre ist kein Sperrgrund der Bindung; diese bleibt `ACTIVE`.
- **Verlustfenster:** Eine nach der Sicherung gesetzte Sperre fehlt nach dem Restore. Mit Angabe hält die Restore-Sperre
  die Erweiterungen; die Fachdomäne prüft die Umgebung, bevor sie sie freigibt. Ohne Angabe gilt der Restore nach dem
  Lastenheft als Neustart; dann hilft ein Höchstalter.
- **Ablösung einer Bindung** nach [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md): Die Ursachen gehen
  auf die Nachfolgerin über, eine Bestätigung nicht, denn sie galt der früheren Umsetzung.
- **Uhren:** Das Höchstalter setzt gleich gehende Uhren voraus. Geht die einer Instanz nach, gilt eine Bestätigung dort
  um diese Abweichung länger.
- **Autorisierung:** Wer setzt, beendet und bestätigt, legt die Fachdomäne je Handlung getrennt fest, auch für eine
  Dienstidentität, die die Umgebung beobachtet. Eine zweite Person verlangt die Bibliothek nicht: Die Aufträge selbst
  bleiben freigegeben, und jede Prüfung vor dem Schreiben gilt weiter.

## Fragen an den Operator

Keine.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern; die Fachdomäne sperrt mit `blockBinding` | Vorhanden | Hält auch Entzüge an; die Rückkehr braucht eine neue Freigabe |
| B — `RestoreHold` für alle Fachdomänen öffnen und ihren Zustand frei wählen lassen | Vorhandener Vertrag | Er gilt je Ressource und ersetzt mit seiner Umsetzung die Restore-Sperre der Bibliothek; diese erfährt nie, wann ein Grund endet, und kann Aufträge nicht wieder anlaufen lassen |
| C — Weitere Antwort „nur Einschränkendes“ in `ReleaseCheck` | Sehr klein | Jede Fachdomäne baut Speicher, Audit, Instanzen und Wiederanlauf selbst; Aufträge müssten dauernd nachfragen |
| D — Sperre bei jedem Prozessstart, bis bestätigt ist | Wörtlich der Wunsch | Der Neustart einer Instanz hält alle an; je Instanz geführt, schreibt eine andere weiter, und der Start sagt nichts über die Umgebung |
| **E — Gespeicherte Sperre und Bestätigung mit Höchstalter je Bindung (gewählt)** | Nutzt `HELD`, dessen Prüfstelle und Wiederanlauf; gilt für alle Instanzen; nach Stillstand sicher | Drei Operationen, ein Datensatz; die Fachdomäne muss regelmäßig bestätigen, wenn sie ein Höchstalter wählt |

## Konsequenzen

- Positiv: Eine Fachdomäne kann auf eine veränderte Umgebung reagieren, ohne Entzüge anzuhalten.
- Negativ: Fällt die Beobachtung der Fachdomäne aus, warten nach Ablauf des Höchstalters alle Erweiterungen der Bindung.
  Das ist gewollt und in der Lesesicht zu sehen.
- Negativ, akzeptiert: Der Ablauf einer Bestätigung löst selbst kein Ereignis aus. Sichtbar wird er mit dem ersten
  zurückgehaltenen Auftrag und in der Lesesicht.
- Folgepflicht: Typen im ersten Signaturstand von `blf-provisioning-api`, Datensatz `blf_prov_extension_hold`, Fälle
  `PRV-CT-94` bis `PRV-CT-97`, Anwenderdokumentation mit den gleich gehenden Uhren als Voraussetzung.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-94` bis `PRV-CT-97`; `PRV-CT-08`, `PRV-CT-09`, `PRV-CT-21` und `PRV-CT-25` bleiben | `make test` |
| Signaturstand | drei Operationen am `DomainProvisioningPort`, `ExtensionHold`, `HoldReason`, `TargetBinding.confirmationMaxAge`, drei Werte von `AuthorityOperation` in `blf-provisioning-api`; `ErrorCode` unverändert | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Dabei nachgezogen: `SPEC-677` Nr. 1
nennt Nr. 6 als weiteren Grund für `HELD`, `SPEC-681` die neuen Auslöser von `SCHEMA_VALIDATION_FAILED`, und `reasons`
einer Bindung in `RETIRED` ist leer (`SPEC-675` Nr. 5 f)).

**SPEC-674 Nr. 3,** `AuthorityOperation` zusätzlich `EXTENSION_HOLD | EXTENSION_RELEASE | ENVIRONMENT_CONFIRM`. **Nr. 4
c),** alle drei sind für `iam` für jeden Principal `DENY` mit `ACCESS_DENIED`.

**SPEC-675 Nr. 3,** `TargetBinding` zusätzlich `confirmationMaxAge: Duration?`, nach dem Typblock:

> `confirmationMaxAge` ist größer als null, sonst `SCHEMA_VALIDATION_FAILED`, und für `iam` leer (SPEC-677 Nr. 6). Eine
> erneute Vorlage nach Nr. 5 a) darf es ändern.

**SPEC-675 Nr. 5,** `DomainProvisioningPort` zusätzlich:

```text
holdExtensions(context, commandId, bindingId: Text, causeCode: Text): ExtensionHold
releaseExtensions(context, commandId, bindingId: Text, causeCode: Text, expectedVersion: Long): ExtensionHold
confirmEnvironment(context, commandId, bindingId: Text, observedAt: Instant): ExtensionHold
ExtensionHold { bindingId: Text, causes: Map<Text, Instant>, confirmedAt: Instant?, reasons: Set<HoldReason>,
                version: Long }
HoldReason = RESTORE | BINDING_HOLD | CONFIRMATION_DUE
```

`BindingView` zusätzlich `extensionHold: ExtensionHold`, `OrderSummary` zusätzlich `holds: Set<HoldReason>`; in den
Regeln zum Lesen:

> `reasons` nennt die beim Lesen bestehenden Gründe nach SPEC-677 Nr. 6, `holds` dieselben für einen Auftrag in `HELD`,
> sonst nichts. Für `iam` ist allein `RESTORE` möglich.

**SPEC-677 Nr. 2 f),** am Ende:

> Daneben hält die Bindung nach Nr. 6 zurück. Mit Umsetzung von `RestoreHold` gilt derselbe Ablauf auch, wenn allein ein
> Grund nach Nr. 6 besteht; der Compare-and-Set liest beides erneut und schreibt `PENDING` allein, wenn keiner mehr
> besteht.

**SPEC-677 Nr. 6,** neu:

> 6. **Zurückhalten je Bindung,** außer für `iam`: Ein erweiternder Auftrag beginnt keinen Schreibaufruf, solange für
>    seine Bindung ein Grund besteht; ein einschränkender und ein neutraler laufen. Gründe sind
>    - `BINDING_HOLD`: `causes` enthält mindestens eine Ursache;
>    - `CONFIRMATION_DUE`: Die Bindung führt `confirmationMaxAge`, und `confirmedAt` fehlt oder liegt länger zurück.
>
>    Daneben steht `RESTORE` (SPEC-680).
>    - a) **Operationen:** `holdExtensions` fragt `EXTENSION_HOLD`, `releaseExtensions` `EXTENSION_RELEASE` und
>      `confirmEnvironment` `ENVIRONMENT_CONFIRM`. `causeCode` ist ein Code der Fachdomäne aus Großbuchstaben, Ziffern
>      und Unterstrich, höchstens 64 Zeichen, sonst `SCHEMA_VALIDATION_FAILED`. `holdExtensions` verlangt keinen
>      erwarteten Stand; es fügt die Ursache mit ihrem Zeitpunkt hinzu, eine schon gesetzte behält ihren.
>      `releaseExtensions` entfernt allein die genannte; eine nicht gesetzte ist ohne Wirkung. `releaseExtensions` mit
>      abweichendem `expectedVersion` ist `OBJECT_VERSION_CONFLICT`. Beide erhöhen `version`, nicht die der Bindung.
>      `confirmEnvironment` setzt `confirmedAt = observedAt`, wenn es später als der gespeicherte Wert liegt, ohne
>      `version` zu erhöhen; ein Zeitpunkt bis 60 s nach `now` gilt als `now`, ein späterer ist
>      `SCHEMA_VALIDATION_FAILED`. Es beendet `BINDING_HOLD` nicht. Eine unbekannte Bindung und eine eines anderen
>      Mandanten sind `ACCESS_DENIED`.
>    - b) **Prüfung:** Der Datensatz besteht ab der Vorlage der Bindung. Die Prüfung nach Nr. 2 f) liest ihn je
>      Schreibaufruf mit `FOR SHARE` in der Transaktion, die den Aufruf freigibt; `holdExtensions` sperrt ihn zum
>      Schreiben. Nach seiner Antwort wird deshalb kein erweiternder Aufruf mehr freigegeben; ein vorher freigegebener
>      kann noch gesendet werden und wirken.
>    - c) **`HELD`:** Der Auftrag geht per Compare-and-Set nach `HELD`, der den Datensatz erneut liest. `attempts` und
>      `results` bleiben. Ein unbekannter Ausgang folgt zuerst Nr. 3.
>    - d) **Ende:** Ein Auftrag in `HELD`, für den kein Grund mehr besteht, geht nach `PENDING` und läuft mit dem dann
>      geltenden Sollzustand (SPEC-680 Nr. 3). Die Bibliothek prüft das nach `releaseExtensions`, `confirmEnvironment`
>      und der Freigabe der Restore-Sperre und außerdem in jedem Arbeitslauf, auch nach einem Neustart.
>    - e) **Neue Umsetzung:** `approveBinding` löscht `confirmedAt`; eine gesetzte Sperre bleibt.

**SPEC-679 Nr. 2,** erfasst werden zusätzlich „Setzen und Beenden der Sperre nach SPEC-677 Nr. 6, eine Bestätigung, die
`CONFIRMATION_DUE` beendet, und jede Abweisung dieser Operationen“; der Block `domainProvisioning` erhält `cause: Text?`
mit dem `causeCode`. „Eine Bestätigung, die nichts beendet, erfasst kein Ereignis.“ **Nr. 3,** zusätzlicher Datensatz
`blf_prov_extension_hold`.

**SPEC-680 Nr. 1,** am Ende: „Mit `RestoreNotice` löscht `applyRestore` außerdem jedes `confirmedAt` (SPEC-677 Nr. 6);
eine gesetzte Sperre der Sicherung bleibt.“ **Nr. 3,** nach „danach laufen die gehaltenen Aufträge“: „, für die kein
Grund nach SPEC-677 Nr. 6 besteht,“.

**SPEC-675 Nr. 7 c):** „Die Ursachen nach SPEC-677 Nr. 6 gehen auf die Nachfolgerin über und treten zu deren eigenen,
`confirmedAt` nicht. Für eine Bindung in `RETIRED` sind die drei Operationen `BINDING_NOT_ACTIVE`.“

**SPEC-682,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-94` | e), f) | `holdExtensions` mit `ENV_CHANGED`: Bindung `ACTIVE`, gleiche `version`; `ADD_MEMBER` ist `HELD` ohne Schreibaufruf und mit unveränderten `attempts`; `REMOVE_MEMBER` und ein neutraler Auftrag werden `VERIFIED`; eine zweite Bindung arbeitet ganz. Sperre zwischen zwei Aufrufen: zweiter nicht begonnen, `results` erhalten. Unbekannter Ausgang vor der Sperre: Schreibsperre bleibt, erst nach der Klärung `HELD`. Neue Sollversion mit Entzug: läuft, der alte Auftrag `DISCARDED`. Fachdomäne mit `RestoreHold` und gemischtem Auftrag: Entzüge gesendet, dann `HELD`. Lesesicht: `holds` `BINDING_HOLD`, `causes` nennt `ENV_CHANGED`; `code` des Auftrags leer |
| `PRV-CT-95` | e), i) | Ende der Sperre: Auftrag läuft mit dem inzwischen geänderten Soll. Ende, während der Worker nach `HELD` übergeht: `PENDING`. Prozessabbruch nach dem Ende: Nach dem Neustart läuft er. Restore-Sperre und gesetzte Sperre, je in beiden Reihenfolgen beendet: `HELD` bis zum letzten Ende. Zweites `holdExtensions` mit anderem Code, danach `releaseExtensions` mit altem Stand: `OBJECT_VERSION_CONFLICT`, Sperre bleibt. `INCIDENT` und `MAINTENANCE` gesetzt, `MAINTENANCE` mit aktuellem Stand beendet: `HELD` bis zum Ende von `INCIDENT`. Eine Identität allein mit `ENVIRONMENT_CONFIRM` bestätigt; ihr `releaseExtensions` ist `ACCESS_DENIED`, auditiert. Ohne Berechtigung und für `iam` `ACCESS_DENIED`, auditiert. Setzen und Beenden nach jedem gescheiterten Versuch: nach `PROVISIONING_MAX_ATTEMPTS` `QUARANTINED`. Audit nennt Person und `cause`, keine Werte |
| `PRV-CT-96` | e), j) | `confirmationMaxAge` 10 Minuten, gestellte Uhr: ohne Bestätigung `HELD` mit `CONFIRMATION_DUE`, Entzug läuft; nach `confirmEnvironment` läuft der Auftrag; nach 10 Minuten ohne neue wieder `HELD`. Neustart einer von zwei Instanzen: die andere führt Erweiterungen ohne neue Bestätigung aus. Beide stehen 11 Minuten: `HELD`. `observedAt` vor 9 Minuten: gilt noch eine Minute; älter als der gespeicherte Wert: ohne Wirkung; 60 s nach `now`: gilt als `now`; 61 s: `SCHEMA_VALIDATION_FAILED`. Bestätigung bei gesetzter Sperre: `HELD`. Reine Erneuerung: kein Audit-Ereignis |
| `PRV-CT-97` | j) | Restore mit Angabe und junger Bestätigung in der Sicherung: nach der Freigabe der Restore-Sperre `HELD` mit `CONFIRMATION_DUE`; gesetzte Sperre der Sicherung besteht fort. Neue Freigabe der Bindung nach Versionswechsel: Bestätigung gelöscht, gesetzte Sperre bleibt. Ablösung mit je einer Ursache an beiden Bindungen: beide an der Nachfolgerin, die Bestätigung nicht; Operation an der abgelösten Bindung `BINDING_NOT_ACTIVE` |

**Sicht:** [ARC-222](../../../spec/architecture.md#arc-222), Ablauf, ein Satz: „Eine Fachdomäne kann Erweiterungen einer
Zielbindung zurückhalten oder von einer regelmäßigen Bestätigung der Zielumgebung abhängig machen; Entzüge laufen dabei
weiter.“

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Nur Erweiterungen | Entzug bzw. neutraler Auftrag wartet; Sperre gilt der ganzen Fachdomäne | `PRV-CT-94` |
| Prüfung je Aufruf | nur beim Übernehmen geprüft; ohne `FOR SHARE` | `PRV-CT-94` |
| Kein Sperrgrund | Bindung wird `BLOCKED` oder ihre `version` steigt | `PRV-CT-94` |
| Unbekannter Ausgang | `HELD` vor der Klärung | `PRV-CT-94` |
| Wiederanlauf | Übergang liest nicht erneut; kein Abgleich im Arbeitslauf; alter Sollzustand | `PRV-CT-95` |
| Mehrere Gründe | Ende eines Grunds gibt alle frei; die zweite Ursache ersetzt die erste | `PRV-CT-95` |
| Berechtigung | `releaseExtensions` fragt `ENVIRONMENT_CONFIRM` | `PRV-CT-95` |
| Erwarteter Stand | `releaseExtensions` prüft ihn nicht | `PRV-CT-95` |
| Versuche | beim Zurückhalten auf 0 gesetzt; gezählt | `PRV-CT-94`, `PRV-CT-95` |
| Höchstalter | nicht geprüft; Start einer Instanz löscht die Bestätigung; Zeitpunkt der Meldung statt der Beobachtung; ohne die 60 s oder ohne Grenze danach; Bestätigung beendet die gesetzte Sperre | `PRV-CT-96` |
| Restore und Freigabe | Bestätigung der Sicherung gilt; `approveBinding` behält sie; Ursachen einer der beiden Bindungen gehen bei der Ablösung verloren | `PRV-CT-97` |

**Gesucht nach** `HELD`, `RestoreHold`, `ReleaseCheck`, `RELEASE_WITHDRAWN`, `blockBinding`, `AuthorityOperation`,
`ErrorCode`, „zurückgehalten“, „Restore-Sperre“. Gelesen und mit ihrem Ausgang: `SPEC-674` Nr. 3 und 4 c), `SPEC-675`
Nr. 3 und 5, `SPEC-677` Nr. 2 f), `SPEC-679` Nr. 2 und 3, `SPEC-680` Nr. 1 und 3, `SPEC-682` — geändert; `SPEC-677` Nr.
2 a) bis e) — bleiben, sie gehen f) vor; `SPEC-677` Nr. 1 e) — bleibt, `HELD` hält keinen jüngeren Auftrag auf;
`SPEC-677` Nr. 5 — bleibt, `RESUME` hebt keine Prüfung auf; `SPEC-676` Nr. 3 (Erweiterungssperre je Ressource) — bleibt,
eigener Grund ohne Auftrag; `SPEC-119` Nr. 3, `SPEC-988`, `SPEC-989` und `SPEC-990` — bleiben, sie gelten `iam` und
setzen dort die Versuche auf 0; `HELD` eines Quellenlaufs ist ein anderer Gegenstand.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet, dass sie Erweiterungen je Ressource statt je Bindung zurückhalten muss, oder dass trotz
Höchstalter nach einem schnellen Neustart ein Zugang in eine veränderte Umgebung geschrieben wurde, jeweils festgehalten
als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open NET | unabhängig entscheidbar von [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) |
| 2026-12-23 | Accepted durch den Operator | „Entscheidung“ |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
