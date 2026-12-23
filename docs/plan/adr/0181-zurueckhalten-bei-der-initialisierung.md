# ADR-0181: Erweiterungen schon bei der Initialisierung zurückhalten

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j), l),
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md) — ergänzt, kein Teil davon abgelöst

**Schärft:**
[SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 1 und Nr. 6,
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 6,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Nach einem Restore steht die Datenhaltung auf einem alten Stand, und offene Aufträge könnten Zugänge herstellen, die
inzwischen entzogen sind. Mit der Restore-Angabe des Betreibers hält die Restore-Sperre sie zurück (`SPEC-680`). Fehlt
die Angabe, laufen sie mit `READY` sofort an (`SPEC-428` Nr. 3 h)). Eine Fachdomäne, die das an ihrem eigenen Bestand
bemerken könnte, kann nicht eingreifen: `holdExtensions` ist vor `READY` abgewiesen (`SPEC-428` Nr. 2), danach ist es zu
spät. [ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md) nennt den Weg „setzt beim Start die Sperre selbst“,
den die Verträge nicht hergeben. Anlass ist eine Frage der externen Fachdomäne Open NET, Material eines Dritten.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) sagt, dass ein nicht
angegebener Restore als Neustart gilt und die Sperre nach j) dann nicht greift. Dabei bleibt es: Die Bibliothek sperrt
von sich aus nichts. Hält die Fachdomäne ihre eigenen Erweiterungen zurück, beruht das auf e) und i): Sie gibt fachlich
frei und setzt diese Freigabe aus. Dieselbe Sperre darf sie schon heute setzen, auch nach einem Neustart; neu ist allein
der Zeitpunkt. Das Kriterium „Restore ohne Angabe“ verlangt, dass kein Auftrag „nach j)“ gesperrt wird, nicht, dass
jeder läuft. Das Lastenheft bleibt unverändert.

## Entscheidung

Wir wählen **eine Abfrage der Fachdomäne je Zielbindung während der Initialisierung. Nennt sie eine Ursache, setzt die
Bibliothek die vorhandene Sperre für Erweiterungen, bevor ein Worker startet**.

1. **Vertrag.** Die Fachdomäne kann `InitializationHoldCheck` umsetzen. Die Bibliothek fragt sie bei jeder
   Initialisierung je Bindung. Die Antwort ist leer oder ein Code der Fachdomäne. Ohne Umsetzung ändert sich nichts.
2. **Wirkung.** Der Code wird eine Ursache der Sperre nach
   [ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md). Erweiterungen warten in `HELD`, Entzüge und neutrale
   Aufträge laufen. Beendet wird sie wie jede andere mit `releaseExtensions`, durch eine berechtigte Person.
3. **Mehrere Instanzen.** Eine leere Antwort ändert nichts, auch nicht für die anderen Instanzen. Ein gewöhnlicher
   Neustart hält deshalb niemanden an. Eine Ursache gilt für alle, auch für schon laufende, denn der Anlass betrifft den
   gemeinsamen Bestand. Eine schon gesetzte bleibt unverändert, damit weitere Starts die Freigabe nicht stören.
4. **Fehler.** Scheitert die Abfrage selbst, gilt die Bindung als nicht geprüft und erhält die Ursache
   `INITIALIZATION_CHECK_FAILED`. Die Initialisierung läuft weiter, sonst hielte ein Fehler einer Fachdomäne auch alle
   Entzüge und jede andere an.
5. **`iam`** wird nie gefragt; dort gilt allein die Wiederanlaufsperre.

**Woran die Fachdomäne einen Restore erkennt.** Das ist ihre Sache; die Bibliothek sieht ihn der Datenhaltung nicht an.
Ein tragfähiger Weg: Sie führt einen Zähler im eigenen Datensatz, erhöht ihn mit jeder sicherheitsrelevanten Änderung
und schreibt ihn nach dem Commit auch an einen Ort außerhalb der Datenhaltung. Außen wird der Wert nur erhöht, nie
verkleinert. Kann die Komposition ihn nicht lesen, nennt die Fachdomäne eine Ursache. Beim Angleichen setzt sie den
eigenen Zähler mindestens auf den äußeren Wert. Ist der Wert in der Datenhaltung kleiner als der äußere, ist sie
zurückgesetzt. Nach der Prüfung gleicht die Fachdomäne **zuerst** den Zähler an und beendet **danach** die Sperre.
Andersherum setzt der nächste Start sie erneut.

**Vorrang der Angabe.** Der richtige Weg nach einem Restore bleibt `RestoreNotice`. Nur sie erfasst die Lücke im Audit
und schützt auch `iam`, Kampagnen und Öffnungen. Ohne sie kann ein Entzug als erfüllt gelten, obwohl der Zugang
besteht; daran ändert die Abfrage nichts. Die Abfrage ist ein zusätzlicher Schutz der einen Fachdomäne für den Fall,
dass die Angabe vergessen wurde.

### Geprüfte Abläufe

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Restore ohne Angabe, Abfrage nennt eine Ursache, erweiternder Auftrag und Entzug offen | Entzug läuft, Erweiterung `HELD` ohne einen Schreibaufruf | `PRV-CT-118` |
| Neustart einer von zwei Instanzen, Antwort leer | die andere schreibt ohne Unterbrechung weiter | `PRV-CT-118` |
| Zweite Instanz läuft schon, die startende nennt eine Ursache | auch die laufende hält Erweiterungen zurück | `PRV-CT-118` |
| Zwei Instanzen starten, beide nennen dieselbe Ursache | eine Ursache, eine Version, ein Audit-Ereignis | `PRV-CT-119` |
| Zähler angeglichen und Sperre beendet, während eine weitere Instanz startet | keine erneute Sperre | `PRV-CT-119` |
| Sperre beendet, Zähler nicht angeglichen, Neustart | Sperre erneut gesetzt | `PRV-CT-119` |
| Abfrage wirft oder nennt einen unzulässigen Code | Ursache `INITIALIZATION_CHECK_FAILED`, `READY`, Entzug läuft | `PRV-CT-119` |
| Abfrage der startenden Instanz hängt | die laufende führt Entzüge derselben Bindung weiter aus | `PRV-CT-119` |
| Zwei startende Instanzen geraten in Konflikt | Abfrage wiederholt, keine Ursache aus dem Konflikt | `PRV-CT-119` |
| Initialisierung scheitert in einem späteren Schritt | die Sperre bleibt; die Wiederholung ändert sie nicht | `PRV-CT-119` |
| Restore mit Angabe und Ursache | beide Gründe; `HELD`, bis beide beendet sind | `PRV-CT-118` |

### Durchdacht

- **Mehrere Instanzen nach einem Restore:** Jede fragt selbst, bevor ihre Worker starten. Keine verlässt sich darauf,
  dass eine andere schon gefragt hat. Das setzt voraus, dass jede Instanz den Vertrag bindet. Eine mit älterer
  Komposition fragt nicht und kann erweitern, bis eine andere die Ursache gesetzt hat. Nach einem Restore startet der
  Betreiber deshalb keine ältere Komposition; die Betriebsdokumentation nennt es.
- **Bestätigung mit Höchstalter:** Eine Bestätigung der Umgebung beendet die Ursache nicht. Beides wirkt nebeneinander.
- **Neue Bindung nach dem Start:** Sie stammt nicht aus der Sicherung; für sie genügt `holdExtensions`.
- **Entzüge aus der Sicherung** laufen auch dann, wenn sie nach der Sicherung aufgehoben wurden. Das gilt nach j)
  ebenso mit Angabe.
- **Konfigurationswert des Connectors** ([ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md), Entwurf):
  Dort bleibt ein nicht angegebener Restore eine Grenze. Die Sperre setzt das Kennzeichen jener ADR nicht; ein Entzug
  kann das Objekt unter dem alten Wert nicht finden und als erfüllt gelten, obwohl der Zugang besteht. Davor schützt
  allein `RestoreNotice`.
- **Genehmigungen eines Moduls** ([ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md), Entwurf): `lastRestoreId`
  ändert sich ohne Angabe nicht. Solange die Sperre besteht, wirkt keine erweiternde Genehmigung am Ziel. Welche danach
  noch gelten, entscheidet die Fachdomäne vor dem Beenden, über ihre Datensätze oder `ReleaseCheck`.

## Fragen an den Operator

**Technik (diese ADR):** Annahme der Abfrage. **Empfehlung: ja.** Lehnt er ab, bleibt für diesen Fall allein die
Restore-Angabe, und ein Höchstalter hilft nur, wenn die Bestätigung in der Sicherung schon abgelaufen ist. Auch mit der
Abfrage bleibt eine Grenze: Ohne Restore-Angabe kann ein Entzug als erfüllt gelten, obwohl der Zugang besteht.

**Anforderung:** kein Satz nötig, nach der Lesart oben. Liest der Operator j) enger, nämlich so, dass nach einem nicht
angegebenen Restore auch die Fachdomäne nichts zurückhalten darf, gilt diese ADR nicht ohne einen eigenen, getrennt
freizugebenden Satz am Ende von j): „Eine Fachdomäne darf ihre erweiternden Änderungen auch dann selbst zurückhalten.“

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern, auf `RestoreNotice` verweisen | Kein Aufwand | Eine vergessene Angabe bleibt ohne jeden Schutz, auch wo die Fachdomäne den Restore erkennt |
| B — Bestätigung nach jeder Initialisierung verlangen | Braucht keine Erkennung | Der Neustart einer Instanz hält alle an; schon in [ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md) verworfen |
| C — `holdExtensions` vor `READY` zulassen | Keine neue Operation | Bricht die Regel, dass vor `READY` jeder Driving Port abweist; braucht Principal und Policy vor dem Start; die Fachdomäne müsste Mandanten und Bindungen selbst aufzählen |
| D — Sperre über `InitializationParticipant` der Fachdomäne | Vorhandener Vertrag | Er kennt keine Bindungen und keine Transaktion der Bibliothek; Reihenfolge und Audit lägen bei jeder Fachdomäne |
| E — Bibliothek erkennt den Restore selbst | Schützt alle | Braucht einen Stand außerhalb der Datenhaltung für jede Installation und ändert, dass der Betreiber den Restore angibt ([LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)) |
| **F — Abfrage je Bindung durch die Bibliothek (gewählt)** | Eine Operation; Sperre, Prüfstelle, Lesesicht und Freigabe bestehen schon | Die Fachdomäne muss den Restore selbst erkennen |

## Konsequenzen

- Positiv: Vor dem ersten erweiternden Auftrag kann eine Fachdomäne ihren Bestand prüfen lassen, ohne Entzüge
  anzuhalten.
- Negativ: Eine Fachdomäne, die immer eine Ursache nennt, hält mit jedem Neustart alle Instanzen an. Das ist ihre Wahl;
  die Anwenderdokumentation rät davon ab.
- Negativ, akzeptiert: Ging nur verloren, was der Zähler nicht zählt oder was noch nicht nach außen geschrieben war,
  bleibt der Restore unerkannt.
- Negativ: Scheitert die Abfrage einer neuen Fassung beim Start, hält das die Erweiterungen auch der laufenden
  Instanzen an, bis eine berechtigte Person die Sperre beendet; ein gelungener späterer Start beendet sie nicht.
- **Grenze ohne Restore-Angabe:** Die Abfrage hält allein Erweiterungen zurück. Ein Entzug kann als erfüllt gelten,
  obwohl der Zugang im Ziel besteht. Davor schützt allein `RestoreNotice`.
- Negativ, akzeptiert: Der Bericht der Initialisierung nennt die Ursache nicht; `BindingFinding` kennt Sperrgründe der
  Bindung, und diese bleibt `ACTIVE`. Der Betreiber sieht sie im Log, die Fachdomäne im Audit und in der Lesesicht.
- Folgepflicht: Vertrag vor dem ersten Signaturstand der Bibliothek; Anwenderdokumentation mit dem Zähler, der
  Reihenfolge „angleichen, dann beenden“ und dem Vorrang der Restore-Angabe; `docs/user/betrieb-restore.md`, Abschnitt
  „Ohne die Restore-Angabe“: Meldet das Log eine solche Ursache nach einer vergessenen Angabe, entscheidet der
  Betreiber vor dem Beenden der Sperre, ob er mit `RestoreNotice` neu initialisiert.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-118` und `PRV-CT-119`; `PRV-CT-10` ohne Umsetzung des Vertrags; `PRV-CT-94` bis `PRV-CT-97` bleiben | `make test` |
| Signaturstand | `InitializationHoldCheck` in `blf-provisioning-api`; `InitializationParticipant`, `InitializationReport` und `ErrorCode` unverändert | `make port-signaturen-check` |

## Entwurf der Spezifikation

**SPEC-674 Nr. 3,** in den Typblock:

```text
InitializationHoldCheck { causeFor(tx: Transaction, binding: BindingKey): Text? }
```

und nach d):

> - e) `InitializationHoldCheck` setzt eine Fachdomäne um, die Erweiterungen schon bei der Initialisierung zurückhalten
>   will (SPEC-677 Nr. 6 f)), höchstens einmal je Fachdomäne und Komposition; ohne Umsetzung nennt keine Bindung eine
>   Ursache. Eine zweite Umsetzung für dieselbe Fachdomäne ist `PORT_NOT_CONFIGURED` mit `InitializationHoldCheck`.
>   `causeFor` liest allein eigene Datensätze in der übergebenen Transaktion, schreibt nicht und ruft weder ein Ziel
>   noch ein anderes System auf. Einen Vergleichswert von außerhalb der Datenhaltung übergibt ihm die Komposition
>   vor `initialize`. Für die Fachdomäne `iam` wird er nie aufgerufen.

**SPEC-677 Nr. 6,** neu:

> - f) **Bei der Initialisierung:** In jedem `checkBindings` (SPEC-428 Nr. 1), auch ohne `RestoreNotice`, ruft die
>   Bibliothek nach der Prüfung nach SPEC-675 Nr. 3 b) für jede Bindung, die nicht `RETIRED` ist, `causeFor` der
>   Fachdomäne auf. Je Bindung sperrt sie in einer eigenen Transaktion nach dem Rechtezähler und dem Mandantensatz
>   (SPEC-386 Nr. 6) den Datensatz geteilt und fragt danach. Nennt die Fachdomäne eine Ursache, die nicht gesetzt ist,
>   nimmt sie die Schreibsperre und fügt die Ursache hinzu. `causeFor` liest ohne Sperre. Das Hinzufügen wirkt wie
>   `holdExtensions`, ohne Principal und ohne `ProvisioningAuthority`. Für eine neu gesetzte Ursache schreibt sie einen
>   Logeintrag der Stufe `WARN` mit `tenant_id`, Fachdomäne, `bindingId` und dem Code; ist sie schon gesetzt, bleiben
>   Zeitpunkt und `version`, und kein Ereignis entsteht. Ohne Ursache schreibt sie nicht und beendet auch keine
>   frühere. Wirft `causeFor` oder hat der Code nicht die Form nach a), setzt sie nach dem Zurückrollen in einer neuen
>   Transaktion die Ursache `INITIALIZATION_CHECK_FAILED` und schreibt einen Logeintrag der Stufe `WARN` mit
>   `tenant_id`, Fachdomäne und `bindingId`, ohne den Text der Ausnahme; die Initialisierung läuft weiter. Ein
>   `CONFLICT` ist kein solcher Fehler; die Bibliothek beginnt die Transaktion samt Abfrage neu (SPEC-441 Nr. 2 e)),
>   auch wenn `causeFor` ihn abgefangen hat. `UNAVAILABLE`, `OUTCOME_UNKNOWN` und erschöpfte Wiederholungen beenden die
>   Initialisierung nach SPEC-428 Nr. 4. Beendet wird jede dieser Ursachen allein mit `releaseExtensions`. Die
>   Fachdomäne gleicht vorher den Stand an, aus dem ihre Antwort folgt; sonst setzt die nächste Initialisierung die
>   Ursache erneut.

**SPEC-428 Nr. 1,** `checkBindings`, nach „schreibt Sperren mit ihrem Audit“:

> , setzt danach außer für `iam` die Ursachen nach SPEC-677 Nr. 6 f)

und zu `bindingFindings`: „Eine Ursache nach SPEC-677 Nr. 6 ist kein Sperrgrund der Bindung; der Bericht nennt sie
nicht.“

**SPEC-428 Nr. 6,** nach dem Satz „Ohne die Angabe wendet die Initialisierung …“:

> Unabhängig von der Angabe kann eine Fachdomäne außer `iam` ihre erweiternden Aufträge selbst zurückhalten (SPEC-677
> Nr. 6 f)).

**SPEC-679 Nr. 2,** nach „Setzen und Beenden der Sperre nach SPEC-677 Nr. 6“: „, auch das Setzen bei der
Initialisierung mit demselben `actor` wie der Befund einer fehlenden Umsetzung,“; dazu „`cause` ist der
`causeCode` einer solchen Operation oder die Ursache nach SPEC-677 Nr. 6 f).“

**SPEC-682,** `PRV-CT-10`: statt „Keine Sperre“ „Keine `ProvisioningRestoreLock`; ohne `InitializationHoldCheck` und mit
leerer Antwort läuft der erweiternde Auftrag“. Neue Fälle, je mit der Beispiel-Fachdomäne und zwei Instanzen:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-118` | e), i), j) | Restore ohne Angabe, offen ein `ADD_MEMBER` und ein `REMOVE_MEMBER`, `causeFor` nennt `STATE_REWOUND` für B1 und nichts für B2: Nach `READY` ist `REMOVE_MEMBER` `VERIFIED`, `ADD_MEMBER` an B1 `HELD` mit `BINDING_HOLD`, ohne einen erweiternden Aufruf im Journal; B2 arbeitet ganz; B1 ist `ACTIVE` mit gleicher `version`; keine `ProvisioningRestoreLock`; ein Logeintrag `WARN` mit Mandant, Fachdomäne, B1 und `STATE_REWOUND`. Nach `releaseExtensions` läuft der Auftrag. Eine laufende Instanz, eine startende mit leerer Antwort: die laufende schreibt Erweiterungen weiter, der Datensatz ist unverändert. Eine startende mit Ursache: auch die laufende gibt danach keinen erweiternden Aufruf frei. Mit `RestoreNotice` und Ursache: `HELD`, bis beide beendet sind, in beiden Reihenfolgen. Fachdomäne `iam`: `causeFor` nie aufgerufen |
| `PRV-CT-119` | e), h), i) | Zwei Instanzen nennen dieselbe Ursache: ein Eintrag, ein Audit-Ereignis mit `cause` und ohne Werte, `version` um eins erhöht, ein Logeintrag und keiner bei schon gesetzter Ursache; `releaseExtensions` mit dem nach dem ersten Start gelesenen Stand gelingt nach dem zweiten. Zähler angeglichen und Sperre beendet, während eine dritte Instanz am Datensatz wartet: keine neue Ursache. Beendet ohne Angleichen: der nächste Start setzt sie. Start mit leerer Antwort bei gesetzter Ursache: sie bleibt. `causeFor` wirft, nennt einen leeren Code, Kleinbuchstaben oder 65 Zeichen: `INITIALIZATION_CHECK_FAILED`, `READY`, Entzug `VERIFIED`, Log ohne Text der Ausnahme, die übrigen Bindungen geprüft. Während `causeFor` der startenden Instanz angehalten ist, wird ein `REMOVE_MEMBER` der laufenden an derselben Bindung `VERIFIED`. Ein einmaliger `CONFLICT` in `causeFor`, geworfen und abgefangen: neue Abfrage, `READY`, keine Ursache `INITIALIZATION_CHECK_FAILED`. Zwei Umsetzungen für eine Fachdomäne: `PORT_NOT_CONFIGURED`. Scheitern in einem späteren Schritt und Wiederholung: Ursache und `version` unverändert. Bindung in `BLOCKED`: gefragt; in `RETIRED`: nicht gefragt |

**Sicht:** keine Änderung; sie sagt schon, dass eine Fachdomäne Erweiterungen einer Zielbindung zurückhalten kann.

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot | Slice |
|---|---|---|---|
| Vor dem Start | Abfrage erst nach `startWorkers`; Abfrage allein mit `RestoreNotice` | `PRV-CT-118` | 658 |
| Nur Erweiterungen | Ursache hält auch Entzüge an; sie sperrt die Bindung | `PRV-CT-118` | 658 |
| Je Bindung | Antwort für B1 gilt für alle Bindungen | `PRV-CT-118` | 658 |
| Neustart | jeder Start setzt eine Ursache; leere Antwort erhöht `version` | `PRV-CT-118` | 658 |
| Laufende Instanz | Ursache allein im Speicher der startenden | `PRV-CT-118` | 658 |
| `iam` | `causeFor` auch für `iam` | `PRV-CT-118` | 658 |
| Wiederholung | gesetzte Ursache erhöht `version` oder schreibt ein Ereignis | `PRV-CT-119` | 658 |
| Reihenfolge | erst gefragt, dann gesperrt | `PRV-CT-119` | 658 |
| Warten | Schreibsperre schon vor der Abfrage | `PRV-CT-119` | 658 |
| Konflikt | `CONFLICT` gilt als gescheiterte Abfrage; abgefangener Konflikt gilt als Antwort | `PRV-CT-119` | 658 |
| Log | Eintrag fehlt; Eintrag auch bei schon gesetzter Ursache | `PRV-CT-118`, `PRV-CT-119` | 658 |
| Zweite Umsetzung | die zuletzt gebundene gilt | `PRV-CT-119` | 658 |
| Leere Antwort | sie beendet eine gesetzte Ursache | `PRV-CT-119` | 658 |
| Fehler | Initialisierung scheitert; Fehler gilt als leere Antwort; Code ungeprüft; Text der Ausnahme im Log | `PRV-CT-119` | 658 |
| Zustand | `RETIRED` gefragt; `BLOCKED` ausgelassen | `PRV-CT-119` | 658 |
| Audit | Ereignis oder `cause` fehlt | `PRV-CT-119` | 658 |

**Gesucht nach** `RestoreNotice`, „ohne Angabe“, „hält keinen Auftrag“, `checkBindings`, `holdExtensions`,
`BINDING_HOLD`, `blf_prov_extension_hold`, `NOT_INITIALIZED`, `PRV-CT-10`, „Sperrreihenfolge“, `CONFLICT`. Gelesen und
mit ihrem Ausgang: `SPEC-386` Nr. 6 und `SPEC-441` Nr. 2 — bleiben, die Abfrage folgt ihnen; `SPEC-428` Nr. 1 und Nr.
6, `SPEC-674` Nr. 3, `SPEC-677` Nr. 6, `SPEC-679` Nr. 2, `PRV-CT-10` — geändert; `SPEC-428` Nr. 2 — bleibt, der Vertrag
ist kein Driving Port; `SPEC-428` Nr. 3 d) bis h) — bleibt, die Abfrage läuft in `checkBindings`, also nach der
Restore-Sperre und vor den Workern; `SPEC-675` Nr. 3 b) — bleibt, die Ursache ist kein Sperrgrund; `SPEC-677` Nr. 2 f)
— bleibt, je Schreibaufruf wird derselbe Datensatz gelesen; `SPEC-680` Nr. 1 — bleibt, ohne Angabe entsteht keine
Restore-Sperre; `SPEC-674` Nr. 4 c) — bleibt, die Operationen sind für `iam` weiter abgewiesen; `PRV-CT-94` bis
`PRV-CT-97` — bleiben richtig.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet einen Restore ohne Angabe, den ihre Abfrage nicht erkannte, oder einen gewöhnlichen
Neustart, der ihre Erweiterungen anhielt, jeweils festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | `Accepted` durch den Operator | — |
| 2026-12-23 | Befunde F-1 bis F-7 des Reviews eingearbeitet, weiter `Proposed`: geteilte Sperre, Konflikt, Log, Grenzen | [ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md), Entwurf |
| 2026-12-23 | Proposed; Anlass ist eine Frage der externen Fachdomäne Open NET | ergänzt [ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
