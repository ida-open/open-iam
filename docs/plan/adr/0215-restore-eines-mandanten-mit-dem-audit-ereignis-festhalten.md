# ADR-0215: Der Restore eines Mandanten wird mit dem Audit-Ereignis festgehalten, nicht erst mit dem Prüfpunkt

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md), allein in diesen Festlegungen: die Zeile
`blf_restore` in SPEC-446 Nr. 5 (`sequence` und Transaktion des Prüfpunkts), „die mit der höchsten `sequence`“ in
SPEC-446 Nr. 7 e), der Ablauf „Abbruch beim Erfassen des Restores“ mit dem Ausgang „Prüfpunkt und Restore-Zeile beide
oder keines“, der letzte Satz von `PRV-CT-104` und die Mutation „wählt nach `restoredAt` statt nach `sequence`“. Dazu in
der Zeile „Testkit“ der Fitness Function die Zuordnung von `PRV-CT-104`; der Fall läuft in `make e2e-embedded`. Alles
Übrige gilt fort, auch Nr. 5 der Entscheidung.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) — teilweise abgelöst, siehe `Supersedes`,
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md) — bleibt, ergänzt um eine
hingenommene Bedrohung

**Schärft:** [SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 5 und Nr. 7 e),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (`PRV-CT-104`),
[SPEC-113](../../../spec/specification.md#spec-113--stride-risikoregister) (THR-003) und
[SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 6

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne merkt sich bei jeder Genehmigung, welcher Restore zuletzt erfasst war. Nach einem weiteren Restore gilt
die Genehmigung nicht mehr, denn sie könnte seit der Sicherung verbraucht oder widerrufen sein. Den letzten Restore
liest sie über `lastRestoreId` aus der Tabelle `blf_restore`.

Nach ADR-0179 entsteht die Zeile dort zusammen mit dem signierten Prüfpunkt des Audits. Der Operator hat am 2026-12-24
entschieden, dass das System nach einem Restore auch ohne erreichbaren Signaturschlüssel startet und die Signatur später
nachholt (`SPEC-222` Nr. 5 (g)). Damit klafft eine Lücke:

1. Eine Genehmigung wird nach der Sicherung verbraucht. Der Restore bringt sie unverbraucht zurück.
2. Der Schlüssel ist nicht erreichbar. Das Ereignis `AUDIT_RESTORE` steht, der Prüfpunkt und damit die Zeile fehlen.
3. Das System läuft, `lastRestoreId` nennt den alten Wert, und die Genehmigung lässt sich ein zweites Mal verbrauchen.

Ein zweiter Fehler liegt in der Reihenfolge. Welcher Restore der letzte ist, bestimmt bisher die Nummer des Prüfpunkts.
Steht der Prüfpunkt des ersten Restores noch aus und nennt der zweite eine frühere Uhrzeit, kann der zweite die kleinere
Nummer erhalten. `lastRestoreId` nennte dann den ersten.

## Entscheidung

Wir wählen: **Die Zeile in `blf_restore` entsteht in der Transaktion des Ereignisses `AUDIT_RESTORE` und trägt eine
eigene laufende Nummer.**

1. **Zeitpunkt:** Die Zeile entsteht mit dem Ereignis, gleich ob der Prüfpunkt gelingt. Das Nachholen des Prüfpunkts
   ändert sie nicht und legt keine zweite an.
2. **Reihenfolge:** Die Nummer ist je Mandant die höchste vorhandene + 1, vergeben unter der Sperre des Kettenkopfs, die
   der Restore ohnehin hält. Sie hängt weder an einer Uhr noch an der Nummer des Prüfpunkts.
3. **Umfang:** Einen Mandanten in `DELETED` und einen, für den kein `AUDIT_RESTORE` entsteht (`SPEC-222` Nr. 5 (a)),
   führt die Tabelle nicht. Der eine hat keine Datensätze mehr, der andere war vom Restore nicht betroffen.

| Ablauf | Ausgang | Fall |
|---|---|---|
| Restore, Schlüssel nicht erreichbar, Verbrauch vor dem Nachholen | Genehmigung gilt nicht | `PRV-CT-104` |
| Nachholen des Prüfpunkts | keine zweite Zeile, `lastRestoreId` gleich | `PRV-CT-104` |
| Zweiter Restore mit früherem `restoredAt`, Prüfpunkt des ersten steht aus | `lastRestoreId` nennt den zweiten | `PRV-CT-104` |
| Abbruch vor dem Commit des Ereignisses | weder Ereignis noch Zeile; die Wiederholung ergibt je genau eines | `PRV-CT-104` |

## Zur Annahme durch den Operator

Nach einem Restore darf eine alte Genehmigung nicht wieder gelten. Dafür merkt sich das System, dass ein Restore
stattfand. Bisher sollte es das erst tun, wenn die Audit-Signatur gelungen ist. Da es nun auch ohne Signaturschlüssel
startet, könnte in der Zwischenzeit jemand eine schon verbrauchte Genehmigung erneut nutzen.

**Vorschlag:** Das System merkt sich den Restore sofort, unabhängig von der Signatur. Gebaut ist die Tabelle noch nicht;
es ist also nichts umzustellen.

**Die andere Möglichkeit** wäre, erst nach gelungener Signatur Anfragen anzunehmen. Das widerspricht der Entscheidung
zum Start ohne Schlüssel.

**Zwei Folgen des Starts ohne Schlüssel und der Restore-Angabe:** Bis die Signatur nachgeholt ist, meldet eine Prüfung
mit einer verlorenen Nummer eine Manipulation, obwohl der Restore angegeben ist. Und die Restore-Angabe muss nach dem
Wiederanlauf aus der Konfiguration entfernt werden; bis dahin könnte jemand mit Schreibzugriff auf die Datenbank
Audit-Einträge seit dem Restore ändern, ohne dass die Prüfung es meldet.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Zeile mit dem Ereignis, eigene laufende Nummer (gewählt)** | Schließt beide Fehler; unabhängig von Schlüssel, Uhr und Prüfpunkt | Eine Nummer mehr |
| B — Zeile mit dem Ereignis, Nummer des Prüfpunkts vorab eintragen | Keine eigene Nummer | Die Reihenfolge stimmt nur, wenn die Nummer des Prüfpunkts auch an dieser Tabelle ausgerichtet wird; ein Datensatz ohne Signatur bestimmte dann die Nummern der Prüfpunkte |
| C — `READY` erst nach gelungener Signatur | Keine Änderung an `blf_restore` | Widerspricht der Entscheidung des Operators; ein Ausfall des Schlüssels hielte die ganze Installation an |
| D — `lastRestoreId` aus dem Audit lesen | Keine Tabelle nötig | Das Aufbewahrungsverfahren entfernt das Ereignis nach Ablauf seiner Frist; danach gälte eine alte Genehmigung wieder |

## Konsequenz

- Positiv: Eine Genehmigung aus der Sicherung gilt ab der ersten Anfrage nicht mehr, auch ohne Signaturschlüssel.
- Neutral: Der Prüfpunkt braucht von `blf_restore` nichts, und die Tabelle nichts vom Prüfpunkt. Beide lassen sich
  getrennt bauen.
- Negativ, akzeptiert: Eine ohne Ereignis in die Datenbank geschriebene Zeile macht Genehmigungen ungültig. Sie macht
  keine gültig; wer Zeilen löschen kann, kann auch Genehmigungen ändern.

## Hingenommene Bedrohung

Ergänzt [ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md). Solange der Betreiber die Restore-Angabe
übergibt, signiert ein Neustart einen gelöschten Prüfpunkt des Restores mit derselben Nummer neu. Das Löschen samt der
Änderungen an den Ereignissen seit dem Restore fällt dann auch mit bekannter Nummer nicht auf (`THR-003`, Grenze
`ARC-056`). Tragbar, weil der Betreiber die Angabe entfernt, sobald alle Instanzen `READY` sind und kein Prüfpunkt
aussteht, und ein zweiter Logeintrag mit derselben Nummer es anzeigt. Eine Unterscheidung in der Datenhaltung träfe
derselbe Eingriff. Erneut prüfen, wenn ein solcher Eingriff festgestellt wird (Messgröße: ein Fall; Ort:
Beobachtungs-Register) oder ein Speicher außerhalb der Datenhaltung die letzte Nummer führt.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Zeile entsteht erst mit dem Prüfpunkt | `PRV-CT-104`, Signaturausfall | `make e2e-embedded` |
| Nachholen legt eine zweite Zeile an | `PRV-CT-104`, Signaturausfall | `make e2e-embedded` |
| `lastRestoreId` wählt nach `restoredAt` oder nach der Nummer des Prüfpunkts | `PRV-CT-104`, zweiter Restore | `make e2e-embedded` |
| Zeile entsteht in eigener Transaktion | `PRV-CT-104`, Abbruch | `make e2e-embedded` |

## Text für die Spezifikation

**SPEC-446 Nr. 5,** Zeile `blf_restore`:

> `blf_restore` (erfasste Restores je Mandant, je mit `position`: der höchsten vorhandenen + 1, ab 1, vergeben unter der
> Sperre des Kettenkopfs; geschrieben in der Transaktion des Ereignisses `AUDIT_RESTORE`, auch wenn der Prüfpunkt nach
> SPEC-222 Nr. 5 (g) aussteht; keine Zeile für einen Mandanten in `DELETED`) · Index `position`

**SPEC-446 Nr. 7 e):** „die mit der höchsten `sequence` in `blf_restore`“ wird „die mit der höchsten `position` in
`blf_restore`“.

**`PRV-CT-104`,** statt des letzten Satzes:

> Abbruch nach dem Schreiben der Restore-Zeile, vor dem Commit des Ereignisses `AUDIT_RESTORE`: weder Zeile noch
> Ereignis; die Wiederholung ergibt je genau eines. Signaturausfall beim Restore: Die Genehmigung ist schon vor dem
> Nachholen nicht verwendbar; das Nachholen ergibt keine zweite Zeile. Zweiter Restore mit früherem `restoredAt`,
> während der Prüfpunkt des ersten aussteht: `lastRestoreId` nennt den zweiten

**SPEC-682:** „`PRV-CT-135` bis `PRV-CT-140` laufen auch an PostgreSQL.“ wird „`PRV-CT-104` und `PRV-CT-135` bis
`PRV-CT-140` laufen auch an PostgreSQL.“ `SPEC-113` und `SPEC-428` Nr. 6 führen die hingenommene Bedrohung schon im
Text.

**Gesucht nach:** `blf_restore`, `lastRestoreId`, `AUDIT_RESTORE`, `restoreId`, `PRV-CT-104`. Gelesen: `SPEC-123`,
`SPEC-222` Nr. 5, `SPEC-428` Nr. 3 und Nr. 6, `SPEC-446` Nr. 5 und Nr. 7, `SPEC-682` (`PRV-CT-104`).

## Re-Evaluierungs-Trigger

- Ein Modul außerhalb der Provisionierung braucht neben der Kennung des letzten Restores auch dessen Prüfpunkt. Ort:
  Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed | Spec-Review vom 2026-12-24 zum Restore im Audit, F-1; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Nach der Nachschau ergänzt: hingenommene Bedrohung, zwei Folgen in der Vorlage, Umfang der Ablösung | derselbe Report, Abschnitt „Nachschau“ |
| 2026-12-24 | Accepted durch den Operator, samt der hingenommenen Bedrohung; Index führt ADR-0179 als teils abgelöst | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0215`.
