# ADR-0180: Wirkung und Ende der Löschfreigabe

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), i),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) — ergänzt, kein Teil davon abgelöst

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3 b),
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 2, Nr. 5
und Nr. 7,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1 a),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 e)
und Nr. 3,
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
oder beim Entfall des letzten Bedarfs, und jeder neue Bedarf beendet sie. Ihr Gegenstück „Behalten“ beendet die
ausstehende Behandlung, ohne das Ziel zu ändern**.

1. **Nachholen.** `releaseRemoval` leitet in seiner Transaktion neu ab. Ist die Ressource verwaist und alles Übrige
   erfüllt, entsteht der Löschauftrag sofort.
2. **Vorab ist erlaubt, aber ausdrücklich.** Der Aufruf nennt die lebenden Bedarfe; eine leere Menge heißt „verwaist“.
   Stimmt die Menge nicht, wird er abgewiesen. Wer eine verwaiste Ressource freigeben will, gibt so nie versehentlich
   eine wieder gebrauchte frei.
3. **Ende.** Ein neuer Bedarf, der die Ressource braucht, beendet die Freigabe, ebenso das verifizierte Löschen und das
   Verwerfen des Auftrags. Als neu gilt auch ein geführter, der jetzt einem anderen Quellobjekt dient oder erst jetzt
   Anwesenheit verlangt. Danach ist eine neue Freigabe nötig.
4. **Fehlender Vollständigkeitsbeleg.** Die Freigabe wird gespeichert, gelöscht wird nicht. Entsteht der Beleg ohne
   neuen Bedarf, folgt der Auftrag von selbst; bringt die Nachermittlung einen neuen Bedarf, endet die Freigabe.
5. **Sperren.** Die Freigabe hebt keine auf. Der Auftrag entsteht und wartet nach den vorhandenen Regeln.
6. **Wiederholung.** Sie erzeugt keinen zweiten Auftrag. Ein Löschauftrag, der mit `REMOVAL_NOT_AUTHORIZED` in
   `QUARANTINED` steht, wird durch einen neuen ersetzt. Steht er dort aus einem anderen Grund, bleibt es bei der
   manuellen Entscheidung: Weder die Freigabe noch ein späterer Aufbau ist ein Umweg um sie. Nennt ein Aufruf andere
   Bedarfe, oder verlangt die Klasse inzwischen eine andere Behandlung, ersetzt er die frühere Freigabe.
7. **`RETAIN`.** Es gibt nichts freizugeben, der Aufruf wird abgewiesen. Ausgenommen ist eine Ressource, deren
   Abwesenheit ein Bedarf verlangt; dieses Löschen trägt die Freigabe allein, wenn sie den Bedarf nennt.
8. **`DISABLE`.** Die Autorisierung ist die Freigabe der Klasse mit der Zielbindung durch eine zweite Person. Das
   Deaktivieren läuft deshalb beim Entfall des letzten Bedarfs ohne weitere Freigabe. Öffnet es einen Zugang
   (`absenceGrants`), verlangt es dieselbe Freigabe wie ein Löschen; sonst fiele beim Ersatz einer Regel der Schutz weg,
   bevor die neue steht.
9. **Ablösung einer Bindung.** Die Freigabe bleibt erhalten. Verlangt die neue Klasse eine andere Behandlung, wirkt sie
   nicht: Freigegeben war etwas anderes.
10. **Behalten.** Wer eine Ressource nicht löschen oder deaktivieren will, ruft dieselbe Operation mit `KEEP` auf, mit
    derselben Berechtigung. Eine Vorabfreigabe endet, ein offener Auftrag der Behandlung ist überholt, und die Ressource
    bleibt stehen, bis ein neuer Bedarf oder eine Freigabe folgt. Sie gilt nicht mehr als offen, sodass die Bindung
    stillgelegt werden kann. Was schon entfernt ist, stellt `KEEP` nicht wieder her.
11. **Freigabeprüfung der Fachdomäne.** Die Bibliothek leitet mit einer Freigabe Sollversionen ab, die die Fachdomäne
    nicht erfasst hat. Ihr `ReleaseCheck` antwortet deshalb nach ihrem fachlichen Stand zur Ressource, nicht nach der
    Nummer.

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
| Ziel weist das Löschen ab, danach Aufbau | kein neuer Aufruf | `PRV-CT-115` |
| Nach dem Entfall soll die Ressource doch bleiben | `KEEP`: kein Löschen, die Bindung lässt sich stilllegen | `PRV-CT-115` |
| `KEEP`, während der Ausgang eines Löschens unbekannt ist | kein weiterer Aufruf; der Arbeitslauf liest, bis der Ausgang geklärt ist; danach lässt sich die Bindung stilllegen | `PRV-CT-115` |
| Freigabe für d1, danach verlangt eine Schutzmaßnahme die Abwesenheit | kein Löschen, bis die Freigabe auch sie nennt | `PRV-CT-116` |
| Auftrag verworfen, danach Aufbau | kein neuer Auftrag; erst nach neuer Freigabe | `PRV-CT-115` |
| Schutzmaßnahme verlangt Abwesenheit, danach neuer Bedarf | die Maßnahme wird weiter ausgeführt; ein neuer Bedarf hält sie nicht auf | `PRV-CT-116` |
| Neuer Bedarf, während das Löschen schon gesendet ist | der Aufruf kann wirken; danach wird neu angelegt, wie nach [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | `PRV-CT-05` |
| Verwaist mit `RETAIN`, Ablösung mit `REMOVE` | kein Löschen ohne neue Freigabe | `PRV-CT-117` |

**Durchdacht:**

- **Restore:** Freigabe, Bedarfe und Aufträge gehen gemeinsam auf den Stand der Sicherung. Ein Löschen dieses Stands mit
  Eigentum läuft sofort, wie es
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) verlangt.
  Hatte eine Freigabe erst nach der Sicherung geendet, gilt sie wieder. Entfällt danach der letzte Bedarf, wird sofort
  gelöscht. Die Anwenderdokumentation nennt das und rät, Vorabfreigaben nach einem Restore zu prüfen.
- **Widerruf:** `KEEP` beendet auch eine Freigabe, zu der noch kein Auftrag besteht. Der Entzug über `ReleaseCheck`
  wirkt weiter, aber erst vor einem Schreibaufruf. Löscht die Fachdomäne ihre Angaben vorher, geht er verloren; sie
  erklärt deshalb zuerst `KEEP`.
- **`iam`** löscht über seinen eigenen Weg: `allowDelete = true` genügt weiter, ohne Löschfreigabe.
- **Löschen des Quellobjekts** ([ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md), Entwurf): `KEEP`
  beendet auch dort die ausstehende Behandlung. Einen Auftrag ohne Freigabe legt die Bibliothek nicht an.
- **Unbekannter Ausgang** ([ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md), Entwurf): Ein Löschen,
  das keinen Zugang öffnet, ist ein Entzug und kann dort trotz Schreibsperre laufen. Die Freigabe gilt bis `VERIFIED`,
  also auch für ein erneutes Senden bis zum Ende der Frist. Ein neuer Bedarf beendet sie; der offene Aufruf bleibt an
  der Sperre, und die neue Anlage wartet auf ihn. Ein überholter Auftrag endet dort vor der Klärung, auch nach `KEEP`;
  ein davon unabhängiger Entzug läuft deshalb sofort. Ist danach kein Auftrag offen, der das Ziel lesen darf, liest der
  Arbeitslauf es, bis der Ausgang geklärt ist.

## Fragen an den Operator

Keine zum Lastenheft. Zur Annahme gehören diese Folgen:

1. **Deaktivieren ohne Rückfrage.** Legt eine Klasse `DISABLE` fest und öffnet das keinen Zugang, deaktiviert das System
   die Ressource nach dem Entfall des letzten Bedarfs ohne weitere Rückfrage. Autorisiert ist das durch die Freigabe der
   Zielbindung, die eine zweite Person erteilt (8.). Wer es im Einzelfall nicht will, erklärt vorher `KEEP`.
2. **Eine Person oder zwei.** Ob eine Löschfreigabe und ein Behalten eine oder zwei Personen brauchen, legt die
   Fachdomäne fest. Die Bibliothek verlangt keine zweite.
3. **Freigabe im Voraus.** Sie ist zulässig, wenn sie die Bedarfe nennt, mit deren Entfall gerechnet wird (2.).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern; die Fachdomäne erfasst einen Bedarf neu und lässt ihn entfallen | Kein neuer Text | Umweg über einen Bedarf, den es nicht gibt; er kann Inhalte ins Ziel schreiben, und ob die Freigabe dabei gilt, bleibt offen |
| B — Freigabe allein für verwaiste Ressourcen | Kleinste Regel, nie eine alte Freigabe | Jedes geplante Löschen meldet erst `REMOVAL_NOT_AUTHORIZED` und braucht einen zweiten Schritt; eine Schutzmaßnahme, die Abwesenheit neben einem lebenden Bedarf verlangt, wäre nie ausführbar |
| C — Freigabe mit erwarteter `desiredVersion` | Wie andere Operationen | Ein zweiter Bedarf mit gleichem Inhalt muss die Version nicht ändern; nach der ersten Freigabe passt sie nicht mehr, und eine Wiederholung scheitert |
| D — Freigabe mit Frist | Alte Freigaben verschwinden | Eine Frist sagt nichts darüber, ob die Ressource wieder gebraucht wird; zu kurz bleibt die Ressource liegen |
| **E — Freigabe nennt die lebenden Bedarfe und endet mit jedem neuen (gewählt)** | Nachholen und Vorabfreigabe mit einer Regel; ein Wiederaufleben beendet sie | Ein Parameter und zwei Felder mehr; die Fachdomäne liest die Ressource vorher |

„Behalten“ als eigene Operation hätte dieselben Prüfungen ein zweites Mal gebraucht. Ein Auftrag in `QUARANTINED` für
jede fehlende Freigabe, den man verwerfen kann, widerspräche `PRV-CT-46` („kein Löschauftrag“).

## Konsequenzen

- Positiv: Eine liegen gebliebene Ressource wird durch die Freigabe gelöscht, ohne weiteren Schritt.
- Negativ: Nach jedem neuen Bedarf ist eine Vorabfreigabe zu erneuern. Das ist gewollt.
- Negativ, akzeptiert: Eine Freigabe ohne Beleg bewirkt zunächst nichts. Sichtbar ist das in der Lesesicht.
- Folgepflicht: Signatur und Typen im ersten Signaturstand von `blf-provisioning-api`, Datensatz
  `blf_prov_removal_release`, Fälle `PRV-CT-115` bis `PRV-CT-117`, Anwenderdokumentation mit dem Weg nach einem Entfall
  ohne Löschvorgabe, mit `KEEP`, auch vor dem Löschen eigener Angaben, der Wahl zwischen einer und zwei Personen, der
  Regel für `ReleaseCheck` und den Folgen eines Restores.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-115` bis `PRV-CT-117`; `PRV-CT-04`, `PRV-CT-46`, `PRV-CT-74`, `PRV-CT-82`, `PRV-CT-89` und `PRV-CT-102` bleiben | `make test` |
| Signaturstand | `releaseRemoval` mit `demands` und `decision`, `RemovalRelease`, `ResourceView.removalRelease` in `blf-provisioning-api`; `ErrorCode` unverändert | `make port-signaturen-check` |

## Entwurf der Spezifikation

Vorschlag; die Spezifikation ändert sich erst mit der Annahme.

**SPEC-675 Nr. 2,** Typblock:

```text
RemovalRelease { resourceId: UUID, decision: RELEASE | KEEP, demands: Set<UUID>,
                 onLastDemand: RETAIN | DISABLE | REMOVE, releasedBy: PrincipalRef, at: Instant }
```

**SPEC-674 Nr. 3 b),** am Ende:

> Leitet die Bibliothek eine Version ab, ohne dass die Fachdomäne etwas erfasst hat, etwa mit einer Löschfreigabe,
> einem Vollständigkeitsbeleg oder dem Löschen eines Quellobjekts, antwortet eine Fachdomäne außer `iam` nach dem Stand
> ihrer letzten Erfassung zu der Ressource: `SUPERSEDED` allein, wenn sie seither eine neuere Änderung hat, `WITHDRAWN`
> allein, wenn sie die Freigabe entzogen hat. Hat sie ihre Angaben zu der Ressource mit dem Quellobjekt gelöscht,
> antwortet sie `RELEASED`. Will sie eine Löschfreigabe zurückziehen, erklärt sie `KEEP` (SPEC-675 Nr. 2 c) (5)), bevor
> sie ihre Angaben löscht; eine allein bei ihr vermerkte Rücknahme überdauert deren Löschen nicht.

**SPEC-675 Nr. 2 b),** statt „`DISABLE` deaktiviert sie allein nach fachlicher Autorisierung und Operationsfreigabe“:

> `DISABLE` deaktiviert sie mit freigegebener Operation `DISABLE`; fachlich autorisiert ist das durch die Freigabe der
> Klasse mit der Bindung (Nr. 5 b)). Bei einer Klasse mit `absenceGrants` verlangt es zusätzlich dieselben
> Voraussetzungen wie `REMOVE`, sonst `REMOVAL_NOT_AUTHORIZED`

**SPEC-675 Nr. 2 c),** neu:

> - c) **Löschfreigabe:** `releaseRemoval` nennt in `demands` die lebenden Bedarfe der Ressource, für eine Ressource
>   ohne lebenden Bedarf keinen. `decision` ist `RELEASE`, die Löschfreigabe nach (1) bis (3), oder `KEEP` nach (5).
>   Nach der Autorisierung mit `RELEASE_REMOVAL` ist der Aufruf, auditiert und ohne Wirkung,
>   - `OBJECT_VERSION_CONFLICT`, wenn die geführten lebenden Bedarfe andere sind,
>   - bei `RELEASE` `OWNERSHIP_MISSING` ohne Eigentumsnachweis,
>   - bei `RELEASE` `OPERATION_NOT_RELEASED`, wenn die freizugebende Operation nicht freigegeben ist oder es keine gibt.
>     Freizugeben ist `DELETE` bei `REMOVE` oder wenn ein lebender Bedarf mit `ABSENT` das Löschen verlangt, und
>     `DISABLE` bei `onLastDemand = DISABLE`; ohne `absenceGrants` ist diese Freigabe nur nach `KEEP` oder einem
>     verworfenen Auftrag nötig.
>
>   Eine unbekannte `resourceId`, auch die einer entfallenen Ressource, und eine eines anderen Mandanten sind bei jeder
>   `decision` `ACCESS_DENIED`. Ein Auftrag dieser Behandlung ist der löschende oder deaktivierende und der, der vorher
>   leert (SPEC-677 Nr. 1 g)).
>   - (1) **Wirkung:** Die Transaktion sperrt die Ressource, speichert die Freigabe und leitet neu ab. Sind alle
>     Voraussetzungen erfüllt, entsteht der Auftrag mit neuer `desiredVersion`, bei `absenceGrants` mit dem Leeren
>     (SPEC-677 Nr. 1 g)). Sonst bleibt die Freigabe gespeichert und wirkt mit der Ableitung, die den letzten Bedarf
>     entfallen lässt oder den Vollständigkeitsbeleg herstellt. Sperren der Ressource und der Bindung verhindern den
>     Auftrag nicht; sie gelten für ihn nach SPEC-677. Auch das Löschen, das ein Bedarf mit `ABSENT` verlangt, braucht
>     die Freigabe. Ein Löschen wegen `ABSENT` trägt die Freigabe allein, wenn `demands` diesen Bedarf nennt.
>   - (2) **Ende:** Sie endet in der Transaktion, die einen neuen Bedarf mit `presence = PRESENT` und ohne `protective`
>     erfasst. Neu ist auch einer, der entfallen war, und ein geführter, dessen `source` wechselt oder der von `ABSENT`
>     auf `PRESENT` oder von `protective` auf nicht `protective` wechselt; ein anderer schon geführter ist es nicht,
>     auch wenn er erneut genannt wird oder sich sein übriger Inhalt ändert. Lebt dabei ein in `demands` genannter
>     Bedarf mit `ABSENT`, bleibt sie allein für dessen Löschen, solange er lebt und Abwesenheit verlangt: `demands`
>     nennt dann nur noch solche Bedarfe, und `onLastDemand` ist `RETAIN`. Sie endet außerdem mit dem verifizierten
>     Löschen oder Deaktivieren und wenn ein Auftrag dieser Behandlung nach einer Entscheidung oder mit
>     `RELEASE_WITHDRAWN` `DISCARDED` ist, nicht mit `ORDER_SUPERSEDED`, und wo eine andere Stelle es sagt. Zeitablauf
>     und Neustart beenden sie nicht. Sie wirkt beim Entfall des letzten Bedarfs allein, solange `onLastDemand` der
>     Klasse das gespeicherte ist; ein Löschen wegen `ABSENT` hängt davon nicht ab.
>   - (3) **Wiederholung:** Gilt schon eine Freigabe mit denselben `demands` und demselben `onLastDemand`, liefert der
>     Aufruf sie mit ihrem Urheber und Zeitpunkt; sonst ersetzt die neue sie, auditiert. Ein offener Auftrag dieser
>     Behandlung bleibt der einzige, auch in `QUARANTINED`; dort gilt SPEC-677 Nr. 5. Ein nach (5) überholter Auftrag
>     zählt dabei nicht, auch nicht für SPEC-676 Nr. 1 a) (3). Steht der offene in `QUARANTINED` mit
>     `REMOVAL_NOT_AUTHORIZED` und sind die Voraussetzungen jetzt erfüllt, ist er in derselben Transaktion
>     `DISCARDED` mit `ORDER_SUPERSEDED`, und ein neuer entsteht. Ohne offenen Auftrag leitet der Aufruf
>     nach (1) neu ab.
>   - (4) Für `iam` gilt dieser Buchstabe nicht; dort gilt SPEC-225 Nr. 4. `KEEP` zu einer Ressource von `iam` ist
>     `OPERATION_NOT_RELEASED`.
>   - (5) **Behalten:** `KEEP` verlangt dieselbe Berechtigung und dieselbe Prüfung von `demands` und wird auditiert.
>     Verlangt ein lebender Bedarf `ABSENT` oder ist `onLastDemand` der Klasse `RETAIN`, ist es
>     `OPERATION_NOT_RELEASED`. Eine freigegebene Operation verlangt es nicht: Es gilt auch, wenn `DELETE` oder
>     `DISABLE` für die Bindung nicht freigegeben ist. Es ersetzt eine geltende Freigabe. Ein offener Auftrag dieser
>     Behandlung ist durch eine neue `desiredVersion` überholt (SPEC-677 Nr. 2 b)); was unabhängig von der Behandlung
>     noch zu entfernen ist, erhält einen Auftrag, was allein ihretwegen zu entfernen war, ist es nicht mehr. Ist der
>     Ausgang eines Aufrufs des überholten Auftrags unbekannt, bleibt die Schreibsperre bis zur Klärung nach SPEC-677
>     Nr. 3; er sendet nichts mehr, und sein Ende folgt dort Nr. 1 e). Die Ressource wird danach wie bei `RETAIN`
>     behandelt, gleich welche Behandlung die Klasse nennt, auch nach einer Ablösung, bis ein neuer Bedarf nach (2)
>     entsteht oder eine Freigabe erteilt wird. Schon Entferntes stellt es nicht wieder her.

**SPEC-675 Nr. 5,** Signatur und Sicht:

```text
releaseRemoval(context, commandId, resourceId: UUID, demands: Set<UUID>, decision: RELEASE | KEEP): RemovalRelease
```

`ResourceView` zusätzlich `removalRelease: RemovalRelease?`; in f):

> `removalRelease` ist die geltende Löschfreigabe oder das geltende Behalten, nach `decision` unterschieden, leer ohne
> beides. Nennt eine Freigabe `RETAIN`, gilt sie allein für das Löschen, das ein genannter Bedarf verlangt.

**SPEC-675 Nr. 7,** Definition von „offen“, nach „ausstehender Behandlung nach `DISABLE` oder `REMOVE` (Nr. 2 b))“: „,
außer nach `KEEP` (Nr. 2 c) (5))“.

**SPEC-675 Nr. 5 b),** Entfallender Teil, allein wenn der Text aus
[ADR-0175](0175-zielbindung-mit-mehreren-teilen.md) übernommen ist: Statt „zählt die ausstehende Behandlung nach
`REMOVE` (Nr. 2 b)) dann nicht als offen“ steht „zählt eine ausstehende Behandlung, der allein die Löschfreigabe nach
Nr. 2 c) fehlen kann (`REMOVE`, bei `absenceGrants` auch `DISABLE`), dann nicht als offen“. Ein offener Auftrag hindert
weiter.

**SPEC-676 Nr. 1 a) (3),** nach „erhält eine neue `desiredVersion` und einen Auftrag“:

> , ebenso die Behandlung einer Ressource, für die eine Löschfreigabe gilt (SPEC-675 Nr. 2 c)), wenn kein Auftrag dieser
> Behandlung offen ist oder der offene mit `REMOVAL_NOT_AUTHORIZED` in `QUARANTINED` steht; den ersetzt er nach dort (3)

**SPEC-677 Nr. 2 e),** statt „ohne erforderliche Löschfreigabe“:

> ohne Löschfreigabe, wo SPEC-675 Nr. 2 c) sie verlangt,

und nach „jede andere erweiternde Entfernung ohne Vollständigkeitsbeleg“:

> und das Deaktivieren einer verwaisten Ressource nach SPEC-675 Nr. 2 b), das die Freigabe verlangt

**SPEC-677 Nr. 3,** neuer Absatz am Ende:

> Ist bei einer Fachdomäne außer `iam` ein Aufruf ungeklärt und kein Auftrag der Ressource offen, der das Ziel lesen
> darf, liest der Arbeitslauf der Aufträge es dafür, höchstens je Höchstwartezeit nach SPEC-166, unter den Prüfungen der
> Bindung und ohne Schreibaufruf.

**SPEC-679 Nr. 2,** in die Liste der erfassten Vorgänge: „Erteilen, Ersetzen und Ende einer
Löschfreigabe, Behalten,“. **Nr. 3,** Datensatz
`blf_prov_removal_release`, höchstens einer je Ressource.

**SPEC-681,** Auslöser: `OPERATION_NOT_RELEASED` und `OWNERSHIP_MISSING` zusätzlich „oder `releaseRemoval` (SPEC-675
Nr. 2 c))“; `REMOVAL_NOT_AUTHORIZED` nennt neben `DELETE` das Deaktivieren nach SPEC-675 Nr. 2 b).

**SPEC-682,** `PRV-CT-46`: statt „bei RETAIN und DISABLE entsteht dieser Code nicht“ „bei RETAIN und bei DISABLE ohne
`absenceGrants` entsteht dieser Code nicht“. `PRV-CT-93`: statt „nach Entfall des Bedarfs läuft das `DELETE`“ „mit
Löschfreigabe, die beide nennt, läuft nach Entfall des Bedarfs das `DELETE`“. Neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-115` | b), c), e) | `REMOVE`, letzter Bedarf mit Beleg entfallen: kein Auftrag, `REMOVAL_NOT_AUTHORIZED`. `releaseRemoval` mit leerem `demands`: genau ein Löschauftrag, `VERIFIED`, `removalRelease` danach leer. Ohne Beleg: Freigabe in der Sicht, kein Auftrag; nach der Nachermittlung ohne Bedarf läuft das Löschen ohne weiteren Aufruf. Zweite Person mit anderer `commandId` bei offenem Auftrag: gleiche Antwort, ein `DELETE` im Journal. Auftrag in `QUARANTINED` mit `REMOVAL_NOT_AUTHORIZED`, Beleg besteht wieder: neuer Auftrag läuft, der alte `DISCARDED` mit `ORDER_SUPERSEDED`. `DELETE` vom Ziel `REJECTED`: erneute Freigabe ohne Schreibaufruf, danach Aufbau und Nachermittlung: ebenso keiner, erst nach `RESUME` ein weiterer. `DISCARD`, danach Aufbau: kein Auftrag; nach neuer Freigabe gelöscht. `RELEASE_WITHDRAWN`: ebenso. Schreibsperre bei einem Connector, der keinen Aufruf trotz Sperre zulässt, bzw. Bindung `BLOCKED`: Auftrag wartet, läuft nach dem Ende. Ohne `DELETE` in `released`, ohne Eigentum, `RETAIN` ohne Bedarf mit `ABSENT`: `OPERATION_NOT_RELEASED`, `OWNERSHIP_MISSING`, `OPERATION_NOT_RELEASED`, je auditiert und ohne gespeicherte Freigabe. Unbekannte und fremde `resourceId`: `ACCESS_DENIED`, auditiert, der andere Mandant unverändert. Erteilen, Ersetzen, Ende und `KEEP` stehen je einmal im Audit, mit Person bei jedem Aufruf. **`KEEP`,** je eigener Lauf: verwaist ohne Auftrag; mit Vorabfreigabe `{d1}`, danach d1 entfallen; Auftrag in `QUARANTINED` nach `REJECTED`; nach `DISCARD`: kein weiteres `DELETE`, Ziel unverändert, danach gelingt `retireBinding`; ohne `KEEP` ist es `BINDING_IN_USE`. Ebenso ohne `DELETE` in `released`: `KEEP` gelingt, danach `retireBinding`. Zusätzlich ein offener Entzug eines Mitglieds: Er wird `VERIFIED`. `KEEP` nach `UNKNOWN` des `DELETE`: kein weiterer Aufruf, `retireBinding` ist bis zur Klärung `BINDING_IN_USE`; der Arbeitslauf liest das Ziel ohne Schreibaufruf, höchstens je Höchstwartezeit, danach gelingt es. Dasselbe mit einem offenen Entzug eines Mitglieds, wenn der Connector ihn trotz Schreibsperre zulässt: Er läuft vor dem Ende der Frist. `RELEASE` nach `KEEP`, während der überholte Auftrag noch offen ist: ein neuer Löschauftrag entsteht mit dem Aufruf. Freigabe `{d1}`, `KEEP`, Quellobjekt gelöscht, `ReleaseCheck` antwortet `RELEASED`: kein `DELETE`. `RELEASE` nach `KEEP`: gelöscht. Neuer Bedarf nach `KEEP`, wieder entfallen: `REMOVAL_NOT_AUTHORIZED`. `KEEP` mit falschen `demands`, bei lebendem `ABSENT`, bei `RETAIN`: `OBJECT_VERSION_CONFLICT`, zweimal `OPERATION_NOT_RELEASED`. `ReleaseCheck`, der nach dem fachlichen Stand antwortet und die abgeleitete Version nicht kennt: gelöscht. `iam`: Konto in `DELETED` mit `allowDelete = true` gelöscht und `VERIFIED` ohne `RemovalRelease` |
| `PRV-CT-116` | c), e), i) | Freigabe mit `{d1}`, d1 entfällt: gelöscht ohne `REMOVAL_NOT_AUTHORIZED`. Freigabe mit `{d1}`, d2 kommt hinzu, beide entfallen: kein `DELETE`, `REMOVAL_NOT_AUTHORIZED`. d1 entfällt unter fehlendem Beleg und wird mit derselben `demandId` erneut erfasst: Freigabe beendet. Aufbau nennt d1 unverändert, danach mit geändertem Inhalt: Freigabe bleibt; mit anderem `source`: beendet. Geführtes m wechselt von `ABSENT` auf `PRESENT` ohne `protective`, bzw. ein Bedarf mit `PRESENT` von `protective` auf nicht `protective`: beendet. Leeres `demands` bei lebendem d1 und `{d1}` bei verwaister Ressource: `OBJECT_VERSION_CONFLICT`. Freigabe und Erfassung von d2 gleichzeitig, in beiden Reihenfolgen: nie ein `DELETE` nach dem Commit von d2. Freigabe `{d1}`, danach Schutzmaßnahme m mit `ABSENT`: kein `DELETE`; Freigabe `{d1, m}` ersetzt sie, `DELETE` läuft. Schutzmaßnahme m mit `ABSENT`, vorrangig, mit Beleg, neben d1, Freigabe mit `{d1, m}`, danach d2: Die Sicht nennt allein m und `RETAIN`, `DELETE` läuft; entfällt m vor dem Löschen, folgt nach dem Entfall von d1 und d2 keines |
| `PRV-CT-117` | c), j) | `DISABLE` ohne `absenceGrants`: letzter Bedarf entfällt, ein `DISABLE` ohne `releaseRemoval`. Vorher `KEEP`: kein `DISABLE`, die Ressource bleibt aktiv; nach `RELEASE` deaktiviert. Mit `absenceGrants`: nichts geleert oder deaktiviert, `REMOVAL_NOT_AUTHORIZED`; nach der Freigabe geleert und deaktiviert. Ablösung: verwaist mit `RETAIN`, neue Klasse `REMOVE`, und Freigabe zu `REMOVE` mit lebendem Bedarf, neue Klasse `DISABLE` mit `absenceGrants`: je kein `DELETE` und kein `DISABLE` ohne neue Freigabe; eine neue Freigabe wirkt; gleiche Behandlung in der neuen Klasse: Freigabe wirkt weiter. `KEEP` vor der Ablösung mit anderer Behandlung: weiter kein Auftrag. Entfallender Teil, den `leftParts` nennt, verwaist mit `DISABLE` und `absenceGrants` ohne Freigabe: Die Freigabe der Fassung gelingt; mit offenem Auftrag `BINDING_IN_USE` |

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
| Quarantäne | Aufbau ersetzt jeden offenen Auftrag | `PRV-CT-115` | 541 |
| Ersetzen | alte Freigabe wird trotz anderer `demands` oder anderer Behandlung zurückgegeben | `PRV-CT-116`, `PRV-CT-117` | 541 bzw. 659 |
| Neues Löschen | `ABSENT` ohne Nennung genügt; Wechsel von `source`, `ABSENT` oder `protective` beendet nicht | `PRV-CT-116` | 541 |
| Behalten | Ressource bleibt offen; Vorabfreigabe bleibt; Auftrag läuft weiter; `KEEP` verlangt ein freigegebenes `DELETE`; auch der übrige Entzug entfällt; neuer Bedarf beendet es nicht | `PRV-CT-115` | 541, `retireBinding` 659 |
| Behalten bei unbekanntem Ausgang | Sperre entfällt mit `KEEP`; kein Lesen ohne offenen Auftrag; überholter Auftrag hält den Entzug des Mitglieds auf | `PRV-CT-115` | 541 |
| Rücknahme vor dem Löschen eigener Angaben | der Entfall von d1 beendet `KEEP` | `PRV-CT-115` | 541 |
| Freigabe nach dem Behalten | der überholte Auftrag gilt als der einzige | `PRV-CT-115` | 541 |
| Freigabeprüfung | falsche `resourceId`; `RELEASED` zu einer abgeleiteten Version gilt nicht | `PRV-CT-115` | 541 |
| `iam` | die Prüfung vor dem Schreiben verlangt auch dort eine `RemovalRelease` | `PRV-CT-115` | 660 |
| Fremde Ressource und Audit | Mandant nicht geprüft; ein Ereignis fehlt | `PRV-CT-115` | 541 |
| Entfallender Teil | allein `REMOVE` ausgenommen; offener Auftrag ausgenommen | `PRV-CT-117` | 659 |
| Lesesicht | `removalRelease` nennt eine beendete Freigabe oder zeigt die auf m verengte als volle | `PRV-CT-115`, `PRV-CT-116` | 656 |
| Deaktivieren | verlangt immer eine Freigabe; verlangt mit `absenceGrants` keine | `PRV-CT-117` | 541 bzw. 658 |
| Ablösung | Freigabe wirkt für die andere Behandlung; sie geht bei gleicher verloren | `PRV-CT-117` | 659 |

Bis Teil 656 lesen die Fälle die Freigabe über die Antwort des Aufrufs und das Journal des Connectors.

**Gesucht nach** `releaseRemoval`, `RemovalRelease`, `REMOVAL_NOT_AUTHORIZED`, `RELEASE_REMOVAL`, „Löschfreigabe“,
„Löschvorgabe“, `onLastDemand`, `ORPHANED`, `DISABLE`, `ReleaseCheck`, `BINDING_IN_USE`, `leftParts`, `allowDelete`.
Gelesen und mit ihrem Ausgang: `SPEC-674` Nr. 3 b), `SPEC-675` Nr. 2, Nr. 5 und f), Nr. 7, `PRV-CT-93`, `SPEC-676` Nr.
1 a) (3), `SPEC-677` Nr. 2 e) und Nr. 3, `SPEC-679` Nr. 2 und Nr. 3, `SPEC-681`, `PRV-CT-46` — geändert; `SPEC-677` Nr.
1 e) — bleibt, es bestimmt das Ende eines überholten Auftrags auch nach `KEEP`; `SPEC-675` Nr. 6 Rang 5 — bleibt, die
Freigabe ist dort schon verlangt; `SPEC-675` Nr. 7 c) — bleibt, die Freigabe wird übernommen; `SPEC-675` Nr. 7 d) und
`PRV-CT-82` — bleiben, `releaseRemoval` wartet auf eine laufende Freigabe der Bindung; `SPEC-676` Nr. 3 — bleibt, auch
der Entzug einer Schutzmaßnahme braucht die Freigabe; `SPEC-677` Nr. 1 g) — bleibt, das Leeren hat dieselben
Voraussetzungen; `SPEC-677` Nr. 5 — bleibt; `SPEC-680` Nr. 2 — bleibt, das Fehlen ist eine Abweisung; `PRV-CT-04`,
`PRV-CT-74`, `PRV-CT-75`, `PRV-CT-89`, `PRV-CT-102` — bleiben richtig; `SPEC-674` Nr. 4 c), `SPEC-225` Nr. 4,
`SPEC-483` — bleiben, sie gelten `iam`.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet, dass sie eine Vorabfreigabe über neue Bedarfe hinweg braucht, oder dass eine Ressource
trotz Löschfreigabe im Ziel liegen blieb, jeweils festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | `Accepted` durch den Operator | — |
| 2026-12-23 | N-1 bis N-3 der Nachschau übernommen, weiter `Proposed`: `KEEP` vor dem Löschen eigener Angaben, Lesen durch den Arbeitslauf statt Ausnahme | [ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md), Entwurf |
| 2026-12-23 | Befunde F-1 bis F-11 des Reviews eingearbeitet, weiter `Proposed`: `KEEP`, Quarantäne bleibt, `iam` unberührt | Entwürfe [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md), [ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md), [ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) |
| 2026-12-23 | Proposed; Anlass ist eine Frage der externen Fachdomäne Open NET | ergänzt [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) und [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
