# ADR-0180: Wirkung und Ende der Löschfreigabe

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), i),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) — ergänzt, kein Teil davon abgelöst

**Schärft:**
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 2 und Nr. 5,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1 a),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 e),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2 und
Nr. 3, `SPEC-681`,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Entfällt der letzte Bedarf einer Ressource und fehlt die Löschvorgabe, entsteht kein Löschauftrag (`SPEC-675` Nr. 2 b)).
Kein Satz sagt, was ein späteres `releaseRemoval` bewirkt, ob es vor dem Entfall gelten darf und wann es endet. Wörtlich
gebaut bliebe die Ressource für immer im Ziel, oder eine alte Freigabe löschte sie später, nachdem ein neuer Bedarf sie
wieder gebraucht hatte. Für die Behandlung nach `DISABLE` verlangt die Spezifikation eine Autorisierung und nennt keinen
Weg. Anlass ist eine Frage der externen Fachdomäne Open NET, Material eines Dritten.

**Technik oder Zusage:** Technik.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) sagt, dass der Wegfall des
letzten Bedarfs eine autorisierte Entfernung auslösen kann und allein keine Löschfreigabe ist;
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) verlangt eine
ausdrückliche Vorgabe und schließt stillschweigendes Löschen aus. Wann die Vorgabe erteilt wird und wie sie endet, lässt
das Lastenheft offen.

## Entscheidung

Wir wählen **eine Löschfreigabe, die die lebenden Bedarfe nennt, mit denen der Freigebende rechnet. Sie wirkt sofort
oder beim Entfall des letzten Bedarfs, und jeder neue Bedarf beendet sie**.

1. **Nachholen.** `releaseRemoval` leitet in seiner Transaktion neu ab. Ist die Ressource verwaist und alles Übrige
   erfüllt, entsteht der Löschauftrag sofort.
2. **Vorab ist erlaubt, aber ausdrücklich.** Der Aufruf nennt die lebenden Bedarfe; eine leere Menge heißt „verwaist“.
   Stimmt die Menge nicht, wird er abgewiesen. Wer eine verwaiste Ressource freigeben will, gibt so nie versehentlich
   eine wieder gebrauchte frei.
3. **Ende.** Ein neuer Bedarf, der die Ressource braucht, beendet die Freigabe, ebenso das verifizierte Löschen und das
   Verwerfen des Auftrags. Danach ist eine neue Freigabe nötig.
4. **Fehlender Vollständigkeitsbeleg.** Die Freigabe wird gespeichert, gelöscht wird nicht. Entsteht der Beleg ohne
   neuen Bedarf, folgt der Auftrag von selbst; bringt die Nachermittlung einen neuen Bedarf, endet die Freigabe.
5. **Sperren.** Die Freigabe hebt keine auf. Der Auftrag entsteht und wartet nach den vorhandenen Regeln.
6. **Wiederholung.** Sie erzeugt keinen zweiten Auftrag. Ein Löschauftrag, der mit `REMOVAL_NOT_AUTHORIZED` in
   `QUARANTINED` steht, wird durch einen neuen ersetzt. Steht er dort aus einem anderen Grund, bleibt es bei der
   manuellen Entscheidung: Die Freigabe ist kein Umweg um sie.
7. **`RETAIN`.** Es gibt nichts freizugeben, der Aufruf wird abgewiesen. Ausgenommen ist eine Ressource, deren
   Abwesenheit ein Bedarf verlangt.
8. **`DISABLE`.** Die Autorisierung ist die Freigabe der Klasse mit der Zielbindung durch eine zweite Person. Das
   Deaktivieren läuft deshalb beim Entfall des letzten Bedarfs ohne weitere Freigabe. Öffnet es einen Zugang
   (`absenceGrants`), verlangt es dieselbe Freigabe wie ein Löschen; sonst fiele beim Ersatz einer Regel der Schutz weg,
   bevor die neue steht.
9. **Ablösung einer Bindung.** Die Freigabe bleibt erhalten. Verlangt die neue Klasse eine andere Behandlung, wirkt sie
   nicht: Freigegeben war etwas anderes.

**Geprüfte Abläufe** — gesucht nach einem Löschen, das niemand mehr will, und nach einer Ressource, die liegen bleibt:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Letzter Bedarf entfallen, Freigabe später | Auftrag entsteht mit der Freigabe | `PRV-CT-115` |
| Freigabe für „verwaist“, zugleich entsteht ein neuer Bedarf | je nach Reihenfolge abgewiesen, oder Freigabe beendet und Auftrag überholt | `PRV-CT-116` |
| Vorab freigegeben, Bedarf entfällt | wird gelöscht | `PRV-CT-116` |
| Vorab freigegeben, neuer Bedarf, alle entfallen | kein Löschen ohne neue Freigabe | `PRV-CT-116` |
| Derselbe Bedarf entfällt und wird erneut erfasst | gilt als neuer; Freigabe beendet | `PRV-CT-116` |
| Aufbau oder Nachermittlung nennt die vorhandenen Bedarfe noch einmal | Freigabe bleibt | `PRV-CT-116` |
| Freigabe ohne Beleg, danach Beleg | Auftrag entsteht mit dem Beleg | `PRV-CT-115` |
| Zwei Personen geben nacheinander frei | ein Auftrag | `PRV-CT-115` |
| Ziel weist das Löschen ab, danach neue Freigabe | bleibt in `QUARANTINED`, bis entschieden ist | `PRV-CT-115` |
| Auftrag verworfen, danach Aufbau | kein neuer Auftrag; erst nach neuer Freigabe | `PRV-CT-115` |
| Schutzmaßnahme verlangt Abwesenheit, danach neuer Bedarf | die Maßnahme wird weiter ausgeführt; ein neuer Bedarf hält sie nicht auf | `PRV-CT-116` |
| Neuer Bedarf, während das Löschen schon gesendet ist | der Aufruf kann wirken; danach wird neu angelegt, wie nach [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | `PRV-CT-05` |
| Verwaist mit `RETAIN`, Ablösung mit `REMOVE` | kein Löschen ohne neue Freigabe | `PRV-CT-117` |

**Durchdacht:**

- **Restore:** Freigabe, Bedarfe und Aufträge gehen gemeinsam auf den Stand der Sicherung. Ein Löschen dieses Stands mit
  Eigentum läuft sofort, wie es
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) verlangt.
- **Widerruf:** Eine eigene Operation entsteht nicht. Vor jedem Schreibaufruf fragt die Bibliothek `ReleaseCheck`; die
  Fachdomäne antwortet dort mit dem Entzug ihrer Freigabe, und die Löschfreigabe endet.
- **`iam`** löscht über seinen eigenen Weg; nichts ändert sich.

## Fragen an den Operator

Keine zum Lastenheft. Zur Annahme gehören zwei Lesarten: Eine Löschfreigabe darf vorab erteilt werden (2.), und die
Freigabe der Klasse autorisiert ein `DISABLE`, das keinen Zugang öffnet (8.).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern; die Fachdomäne erfasst einen Bedarf neu und lässt ihn entfallen | Kein neuer Text | Umweg über einen Bedarf, den es nicht gibt; er kann Inhalte ins Ziel schreiben, und ob die Freigabe dabei gilt, bleibt offen |
| B — Freigabe allein für verwaiste Ressourcen | Kleinste Regel, nie eine alte Freigabe | Jedes geplante Löschen meldet erst `REMOVAL_NOT_AUTHORIZED` und braucht einen zweiten Schritt; eine Schutzmaßnahme, die Abwesenheit neben einem lebenden Bedarf verlangt, wäre nie ausführbar |
| C — Freigabe mit erwarteter `desiredVersion` | Wie andere Operationen | Ein zweiter Bedarf mit gleichem Inhalt muss die Version nicht ändern; nach der ersten Freigabe passt sie nicht mehr, und eine Wiederholung scheitert |
| D — Freigabe mit Frist | Alte Freigaben verschwinden | Eine Frist sagt nichts darüber, ob die Ressource wieder gebraucht wird; zu kurz bleibt die Ressource liegen |
| **E — Freigabe nennt die lebenden Bedarfe und endet mit jedem neuen (gewählt)** | Nachholen und Vorabfreigabe mit einer Regel; ein Wiederaufleben beendet sie | Ein Parameter und zwei Felder mehr; die Fachdomäne liest die Ressource vorher |

## Konsequenzen

- Positiv: Eine liegen gebliebene Ressource wird durch die Freigabe gelöscht, ohne weiteren Schritt.
- Negativ: Nach jedem neuen Bedarf ist eine Vorabfreigabe zu erneuern. Das ist gewollt.
- Negativ, akzeptiert: Eine Freigabe ohne Beleg bewirkt zunächst nichts. Sichtbar ist das in der Lesesicht.
- Folgepflicht: Signatur und Typen im ersten Signaturstand von `blf-provisioning-api`, Datensatz
  `blf_prov_removal_release`, Fälle `PRV-CT-115` bis `PRV-CT-117`, Anwenderdokumentation mit dem Weg nach einem Entfall
  ohne Löschvorgabe.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-115` bis `PRV-CT-117`; `PRV-CT-04`, `PRV-CT-46`, `PRV-CT-74`, `PRV-CT-82`, `PRV-CT-89` und `PRV-CT-102` bleiben | `make test` |
| Signaturstand | `releaseRemoval` mit `demands`, `RemovalRelease`, `ResourceView.removalRelease` in `blf-provisioning-api`; `ErrorCode` unverändert | `make port-signaturen-check` |

## Entwurf der Spezifikation

Vorschlag; die Spezifikation ändert sich erst mit der Annahme.

**SPEC-675 Nr. 2,** Typblock:

```text
RemovalRelease { resourceId: UUID, demands: Set<UUID>, onLastDemand: RETAIN | DISABLE | REMOVE,
                 releasedBy: PrincipalRef, at: Instant }
```

**SPEC-675 Nr. 2 b),** statt „`DISABLE` deaktiviert sie allein nach fachlicher Autorisierung und Operationsfreigabe“:

> `DISABLE` deaktiviert sie mit freigegebener Operation `DISABLE`; fachlich autorisiert ist das durch die Freigabe der
> Klasse mit der Bindung (Nr. 5 b)). Bei einer Klasse mit `absenceGrants` verlangt es zusätzlich dieselben
> Voraussetzungen wie `REMOVE`, sonst `REMOVAL_NOT_AUTHORIZED`

**SPEC-675 Nr. 2 c),** neu:

> - c) **Löschfreigabe:** `releaseRemoval` nennt in `demands` die lebenden Bedarfe der Ressource, für eine Ressource
>   ohne lebenden Bedarf keinen. Nach der Autorisierung mit `RELEASE_REMOVAL` ist der Aufruf, auditiert und ohne
>   Wirkung,
>   - `OBJECT_VERSION_CONFLICT`, wenn die geführten lebenden Bedarfe andere sind,
>   - `OWNERSHIP_MISSING` ohne Eigentumsnachweis,
>   - `OPERATION_NOT_RELEASED`, wenn die freizugebende Operation nicht freigegeben ist oder es keine gibt. Freizugeben
>     ist `DELETE` bei `REMOVE` oder wenn ein lebender Bedarf mit `ABSENT` das Löschen verlangt, und `DISABLE` bei
>     `onLastDemand = DISABLE` mit `absenceGrants`.
>
>   Eine unbekannte `resourceId` und eine eines anderen Mandanten sind `ACCESS_DENIED`.
>   - (1) **Wirkung:** Die Transaktion sperrt die Ressource, speichert die Freigabe und leitet neu ab. Sind alle
>     Voraussetzungen erfüllt, entsteht der Auftrag mit neuer `desiredVersion`, bei `absenceGrants` mit dem Leeren
>     (SPEC-677 Nr. 1 g)). Sonst bleibt die Freigabe gespeichert und wirkt mit der Ableitung, die den letzten Bedarf
>     entfallen lässt oder den Vollständigkeitsbeleg herstellt. Sperren der Ressource und der Bindung verhindern den
>     Auftrag nicht; sie gelten für ihn nach SPEC-677. Auch das Löschen, das ein Bedarf mit `ABSENT` verlangt, braucht
>     die Freigabe.
>   - (2) **Ende:** Sie endet in der Transaktion, die einen neuen Bedarf mit `presence = PRESENT` und ohne `protective`
>     erfasst. Neu ist auch einer, der entfallen war; ein schon geführter ist es nicht, auch wenn er erneut genannt wird
>     oder sich sein Inhalt ändert. Für das Löschen, das eine in `demands` genannte Schutzmaßnahme verlangt, gilt sie
>     weiter, solange diese lebt. Sie endet außerdem mit dem verifizierten Löschen oder Deaktivieren und wenn ein
>     Auftrag dieser Behandlung nach einer Entscheidung oder mit `RELEASE_WITHDRAWN` `DISCARDED` ist, nicht mit
>     `ORDER_SUPERSEDED`. Zeitablauf und Neustart beenden sie nicht. Sie wirkt allein, solange `onLastDemand` der Klasse
>     das gespeicherte ist; ein Löschen wegen `ABSENT` hängt davon nicht ab.
>   - (3) **Wiederholung:** Gilt schon eine Freigabe, liefert der Aufruf sie mit ihrem Urheber und Zeitpunkt. Ein
>     offener Auftrag dieser Behandlung bleibt der einzige, auch in `QUARANTINED`; dort gilt SPEC-677 Nr. 5. Steht er in
>     `QUARANTINED` mit `REMOVAL_NOT_AUTHORIZED` und sind die Voraussetzungen jetzt erfüllt, ist er in derselben
>     Transaktion `DISCARDED` mit `ORDER_SUPERSEDED`, und ein neuer entsteht. Ohne offenen Auftrag leitet der Aufruf
>     nach (1) neu ab.
>   - (4) Für `iam` gilt dieser Buchstabe nicht; dort gibt SPEC-483 Nr. 9 das Löschen frei.

**SPEC-675 Nr. 5,** Signatur und Sicht:

```text
releaseRemoval(context, commandId, resourceId: UUID, demands: Set<UUID>): RemovalRelease
```

`ResourceView` zusätzlich `removalRelease: RemovalRelease?`; in f):

> `removalRelease` ist die geltende Löschfreigabe, leer ohne eine.

**SPEC-676 Nr. 1 a) (3),** nach „erhält eine neue `desiredVersion` und einen Auftrag“:

> , ebenso die Behandlung einer Ressource, für die eine Löschfreigabe gilt (SPEC-675 Nr. 2 c))

**SPEC-677 Nr. 2 e),** statt „ohne erforderliche Löschfreigabe“:

> ohne geltende Löschfreigabe (SPEC-675 Nr. 2 c))

und nach „jede andere erweiternde Entfernung ohne Vollständigkeitsbeleg“:

> und das Deaktivieren einer verwaisten Ressource nach SPEC-675 Nr. 2 b), das die Freigabe verlangt

**SPEC-679 Nr. 2,** in die Liste der erfassten Vorgänge: „Erteilen und Ende einer Löschfreigabe,“. **Nr. 3,** Datensatz
`blf_prov_removal_release`, höchstens einer je Ressource.

**SPEC-681,** Auslöser: `OPERATION_NOT_RELEASED` und `OWNERSHIP_MISSING` zusätzlich „oder `releaseRemoval` (SPEC-675
Nr. 2 c))“; `REMOVAL_NOT_AUTHORIZED` nennt neben `DELETE` das Deaktivieren nach SPEC-675 Nr. 2 b).

**SPEC-682,** `PRV-CT-46`: statt „bei RETAIN und DISABLE entsteht dieser Code nicht“ „bei RETAIN und bei DISABLE ohne
`absenceGrants` entsteht dieser Code nicht“. Neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-115` | b), c), e) | `REMOVE`, letzter Bedarf mit Beleg entfallen: kein Auftrag, `REMOVAL_NOT_AUTHORIZED`. `releaseRemoval` mit leerem `demands`: genau ein Löschauftrag, `VERIFIED`, `removalRelease` danach leer. Ohne Beleg: Freigabe in der Sicht, kein Auftrag; nach der Nachermittlung ohne Bedarf läuft das Löschen ohne weiteren Aufruf. Zweite Person mit anderer `commandId` bei offenem Auftrag: gleiche Antwort, ein `DELETE` im Journal. Auftrag in `QUARANTINED` mit `REMOVAL_NOT_AUTHORIZED`, Beleg besteht wieder: neuer Auftrag läuft, der alte `DISCARDED` mit `ORDER_SUPERSEDED`. `DELETE` vom Ziel `REJECTED`: erneute Freigabe ohne Schreibaufruf, erst nach `RESUME` ein weiterer. `DISCARD`, danach Aufbau: kein Auftrag; nach neuer Freigabe gelöscht. `RELEASE_WITHDRAWN`: ebenso. Schreibsperre bzw. Bindung `BLOCKED`: Auftrag wartet, läuft nach dem Ende. Ohne `DELETE` in `released`, ohne Eigentum, `RETAIN` ohne Bedarf mit `ABSENT`: `OPERATION_NOT_RELEASED`, `OWNERSHIP_MISSING`, `OPERATION_NOT_RELEASED`, je auditiert und ohne gespeicherte Freigabe |
| `PRV-CT-116` | c), e), i) | Freigabe mit `{d1}`, d1 entfällt: gelöscht ohne `REMOVAL_NOT_AUTHORIZED`. Freigabe mit `{d1}`, d2 kommt hinzu, beide entfallen: kein `DELETE`, `REMOVAL_NOT_AUTHORIZED`. d1 entfällt unter fehlendem Beleg und wird mit derselben `demandId` erneut erfasst: Freigabe beendet. Aufbau nennt d1 unverändert, danach mit geändertem Inhalt: Freigabe bleibt. Leeres `demands` bei lebendem d1 und `{d1}` bei verwaister Ressource: `OBJECT_VERSION_CONFLICT`. Freigabe und Erfassung von d2 gleichzeitig, in beiden Reihenfolgen: nie ein `DELETE` nach dem Commit von d2. Schutzmaßnahme m mit `ABSENT`, vorrangig, mit Beleg, neben d1, Freigabe mit `{d1, m}`, danach d2: `DELETE` läuft; entfällt m vor dem Löschen, folgt nach dem Entfall von d1 und d2 keines |
| `PRV-CT-117` | c), j) | `DISABLE` ohne `absenceGrants`: letzter Bedarf entfällt, ein `DISABLE` ohne `releaseRemoval`; der Aufruf ist `OPERATION_NOT_RELEASED`. Mit `absenceGrants`: nichts geleert oder deaktiviert, `REMOVAL_NOT_AUTHORIZED`; nach der Freigabe geleert und deaktiviert. Ablösung: verwaist mit `RETAIN`, neue Klasse `REMOVE`, und Freigabe zu `REMOVE` mit lebendem Bedarf, neue Klasse `DISABLE` mit `absenceGrants`: je kein `DELETE` und kein `DISABLE` ohne neue Freigabe; gleiche Behandlung in der neuen Klasse: Freigabe wirkt weiter |

**Sicht:** keine Änderung.

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot | Slice |
|---|---|---|---|
| Nachholen | `releaseRemoval` speichert allein | `PRV-CT-115` | 541 |
| Beleg später | die Ableitung mit dem Beleg liest die Freigabe nicht; Löschen ohne Beleg | `PRV-CT-115` | 541 |
| Wiederholung | je Aufruf ein Auftrag; der quarantänisierte Auftrag bleibt offen; Freigabe umgeht eine Quarantäne aus anderem Grund | `PRV-CT-115` | 541 |
| Verworfen | Freigabe überdauert `DISCARD` oder `RELEASE_WITHDRAWN`; sie endet auch mit `ORDER_SUPERSEDED` | `PRV-CT-115` | 541 |
| Abweisungen | je Code entfällt die Prüfung; die Freigabe wird trotzdem gespeichert | `PRV-CT-115` | 541 |
| Vorab | Ableitung beim Entfall liest die Freigabe nicht | `PRV-CT-116` | 541 |
| Wiederaufleben | neuer Bedarf beendet sie nicht; erneut erfasster gilt nicht als neu; jede Erfassung beendet sie | `PRV-CT-116` | 541 |
| Erwartete Bedarfe | `demands` nicht verglichen; Vergleich ohne Sperre der Ressource | `PRV-CT-116` | 541 |
| Schutzmaßnahme | neuer Bedarf beendet auch ihre Freigabe; sie gilt nach dem Entfall der Maßnahme weiter | `PRV-CT-116` | 541 |
| Lesesicht | `removalRelease` nennt eine beendete Freigabe | `PRV-CT-115` | 656 |
| Deaktivieren | verlangt immer eine Freigabe; verlangt mit `absenceGrants` keine | `PRV-CT-117` | 541 bzw. 658 |
| Ablösung | Freigabe wirkt für die andere Behandlung; sie geht bei gleicher verloren | `PRV-CT-117` | 659 |

Bis Teil 656 lesen die Fälle die Freigabe über die Antwort des Aufrufs und das Journal des Connectors.

**Gesucht nach** `releaseRemoval`, `RemovalRelease`, `REMOVAL_NOT_AUTHORIZED`, `RELEASE_REMOVAL`, „Löschfreigabe“,
„Löschvorgabe“, `onLastDemand`, `ORPHANED`, `DISABLE`. Gelesen und mit ihrem Ausgang: `SPEC-675` Nr. 2, Nr. 5 und f),
`SPEC-676` Nr. 1 a) (3), `SPEC-677` Nr. 2 e), `SPEC-679` Nr. 2 und Nr. 3, `SPEC-681`, `PRV-CT-46` — geändert; `SPEC-675`
Nr. 6 Rang 5 — bleibt, die Freigabe ist dort schon verlangt; `SPEC-675` Nr. 7 c) — bleibt, die Freigabe wird übernommen;
`SPEC-675` Nr. 7 d) und `PRV-CT-82` — bleiben, `releaseRemoval` wartet auf eine laufende Freigabe der Bindung;
`SPEC-676` Nr. 3 — bleibt, auch der Entzug einer Schutzmaßnahme braucht die Freigabe; `SPEC-677` Nr. 1 g) — bleibt, das
Leeren hat dieselben Voraussetzungen; `SPEC-677` Nr. 5 — bleibt; `SPEC-680` Nr. 2 — bleibt, das Fehlen ist eine
Abweisung; `PRV-CT-04`, `PRV-CT-74`, `PRV-CT-75`, `PRV-CT-89`, `PRV-CT-102` — bleiben richtig; `SPEC-674` Nr. 4 c),
`SPEC-483` — bleiben, sie gelten `iam`.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet, dass sie eine Vorabfreigabe über neue Bedarfe hinweg braucht, oder dass eine Ressource
trotz Löschfreigabe im Ziel liegen blieb, jeweils festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist eine Frage der externen Fachdomäne Open NET | ergänzt [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) und [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
