# ADR-0190: Form eines Bedarfs, der deaktiviert oder einzelne Inhalte entzieht

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), j), l),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md) — bleiben, werden ergänzt;
[ADR-0156](0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md),
[ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md) — teilweise abgelöst, siehe `Supersedes`

**Supersedes:** [ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md) teilweise, allein in drei Aussagen:
welcher neue Bedarf eine Löschfreigabe beendet (jetzt auch einer mit `DISABLED` ohne `protective`), welches
Deaktivieren sie beendet (allein das nach `onLastDemand = DISABLE`) und dass eine verwaiste Ressource nie einen
lebenden Bedarf hat (jetzt können noch Schutzmaßnahmen leben, und die Freigabe nennt sie);
[ADR-0156](0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) teilweise, allein in
Punkt 1 in der Aussage, dass eine eigene Ressource mit einem belegten lebenden Bedarf immer bestätigt ist: Leben bei
vollständiger Ermittlung allein noch Schutzmaßnahmen ohne `ABSENT`, ist sie verwaist.

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1,
Nr. 2, Nr. 6 und Nr. 7,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1 e), Nr. 2
und Nr. 3,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 1 g),
Nr. 5 und Nr. 7, [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 4,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Schutzmaßnahme ist ein Bedarf, der allein einschränkt. `SPEC-676` Nr. 3 nennt drei Formen: Löschen (`ABSENT`),
Deaktivieren (`DISABLE`) und Entfernen von Mitgliedern. Der Typ `DesiredState` kann davon nur die erste ausdrücken:

| Form | Was `DesiredState` heute bietet | Folge |
|---|---|---|
| Löschen | `presence = ABSENT` | ausdrückbar |
| Deaktivieren | nichts | nicht ausdrückbar, obwohl `SPEC-676` Nr. 3, `SPEC-677` Nr. 7 und `PRV-CT-102` es verlangen |
| Mitglied entfernen | `members` nennt, was verlangt ist, nicht, was fehlen soll | nicht ausdrückbar, obwohl `PRV-CT-19` und `PRV-CT-48` es verlangen |
| Eintrag einer Liste entfernen | wie bei Mitgliedern; `SPEC-677` Nr. 1 f) setzt eine solche Maßnahme voraus | nicht ausdrückbar |

Dazu fehlt die Gegenrichtung: `ReadResult` sagt nicht, ob eine Ressource aktiv ist. Die Bibliothek kann ein
Deaktivieren deshalb weder verifizieren noch `Drift.activeDiffers` bilden.

Das Lastenheft entscheidet, dass es diese Entzüge gibt (Buchstaben e und j). Offen ist allein, wie sie ausgedrückt
werden. Die externe Fachdomäne Open NET stellt gerade ihren Notfallentzug auf diesen Vertrag um; auch dort sollen
einzelne Inhalte entzogen werden.

## Entscheidung

1. **`presence` bekommt einen dritten Wert `DISABLED`:** Die Ressource soll nicht aktiv sein. `DISABLED` legt nie etwas
   an. Fehlt die Ressource, ist es erfüllt.
2. **Was fehlen soll, steht in eigenen Feldern:** `absentMembers` und `absentEntries`. Nur eine Schutzmaßnahme darf sie
   füllen, und sie darf `members` und `fields` nicht füllen. So kann ein vertauschtes Kennzeichen `protective` nie aus
   einem Entzug ein Hinzufügen machen: Der Bedarf wird abgewiesen.
3. **Eine Schutzmaßnahme verlangt nie etwas:** Sie legt nicht an, aktiviert nicht und fügt nichts hinzu. Mit `PRESENT`
   sagt sie über die Ressource selbst nichts und entzieht allein die genannten Inhalte.
4. **`DISABLED` geht auch ohne `protective`,** für ein geplantes Deaktivieren. Es verlangt keine Löschfreigabe, auch
   nicht bei `absenceGrants`: Das Lastenheft verlangt sie für das Löschen, und die Ressource bleibt bestehen. Dort gilt
   aber wie bei jeder erweiternden Entfernung der Vollständigkeitsbeleg und das Leeren zuerst. Ohne Beleg wird auch das
   Deaktivieren ohne `protective` zurückgehalten und gemeldet.
5. **Der Connector meldet `active`** in `ReadResult` und `InventoryItem`, wenn die Klasse `DISABLE` führt. Die
   Fachdomäne `iam` behält ihre Regeln: Dort bleibt der Zustand freiwillig, und sein Fehlen hält nichts auf.
6. **Eine Schutzmaßnahme hält keine Ressource am Leben.** Leben neben ihr keine Bedarfe mehr, gilt der letzte Bedarf als
   entfallen: Die Ressource ist verwaist, wird gemeldet und nach `onLastDemand` behandelt. Die Maßnahme wirkt weiter.
7. **Weder Ablösung noch Stilllegung beendet eine Schutzmaßnahme still.** Kann die Nachfolgeklasse sie nicht mehr
   ausdrücken, wird die Freigabe der Nachfolgerin abgewiesen. Stilllegen lässt sich eine Bindung erst, wenn keine
   Schutzmaßnahme mehr lebt.
8. **Eine später erfasste Schutzmaßnahme entfernt allein, was sie nennt,** auch an einer schon verwaisten Ressource.

**Herleitung zu 6.** Nach [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c)
dient eine Ressource Quellobjekten, und der Wegfall des letzten Bedarfs kann eine Entfernung auslösen.
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) verlangt, dass sie dann
als verwaist gemeldet wird. Eine Schutzmaßnahme braucht die Ressource nicht; sie verlangt nur, dass etwas fehlt. Zählte
sie als Bedarf, hielte gerade ein Notfallentzug einen Zugang aktiv, den niemand mehr verlangt, und keine Meldung nennte
ihn. Es bleibt dabei, dass der Wegfall allein keine Löschfreigabe ist. Die Regel gilt mit Vollständigkeitsbeleg; ohne
ihn bleibt die Ressource bestätigt, damit ein schon belegter Entzug weiterläuft.

Eine Maßnahme mit `ABSENT` nimmt die Regel aus: Sie verlangt das Löschen selbst, dafür gilt schon heute die
Löschfreigabe, und bis dahin ist die Ressource gemeldet und nicht `inSync`.

`Demand.protective`, `priority` und `ABSENT` bleiben, wie sie sind. Ein Notfallentzug mit `protective = true` und
`ABSENT` ändert sich nicht.

## Geprüfte Abläufe

`e` ist ein Bedarf mit `PRESENT`, `m` eine vorrangige Schutzmaßnahme; der Vollständigkeitsbeleg besteht.

| Ablauf | Ergebnis |
|---|---|
| `e` verlangt aktiv, `m` nennt `DISABLED` | ein `DISABLE`, danach kein `ENABLE`; `m` entfällt: `ENABLE` |
| Die Ressource besteht noch nicht, die Anlage steht aus, `m` nennt `DISABLED` | keine Anlage, solange `m` lebt |
| Anlage ging mit unbekanntem Ausgang ab, danach `m` mit `DISABLED` | `DISABLE` sofort, wenn belegt wirkungsgleich; erscheint die Ressource später aktiv, erneut (`SPEC-677` Nr. 3 e), f)) |
| Nach dem Deaktivieren aktiviert jemand von Hand | mit `m` erneut `DISABLE` ohne Vorlage; bei `DISABLED` ohne `protective` eine Abweichung für den `DriftHandler` |
| `e` entfällt, nur `m` mit `absentMembers = {x}` lebt | verwaist und gemeldet; `RETAIN`: bleibt, x fehlt weiter; `DISABLE`: ein `DISABLE`; `REMOVE`: gelöscht allein mit Löschfreigabe, sonst `REMOVAL_NOT_AUTHORIZED` |
| Dort gilt schon eine Löschfreigabe für `{e}`, `m` kam danach hinzu | sie wirkt: `m` verlangt die Ressource nicht |
| Dort wird danach freigegeben oder `KEEP` erklärt | `demands` nennt `m`; nach `KEEP` bleibt die Ressource, x wird weiter entfernt |
| `m` kommt erst nach dem Entfall von `e` hinzu, bei `RETAIN` oder nach `KEEP` | allein x wird entfernt, alles andere bleibt, die Ressource bleibt verwaist |
| Das Quellobjekt von `e` ist gelöscht, `m` lebt, ein Auftrag mit a und x wird mit `DISCARD` verworfen | a ist aufgegeben, x bleibt zu entfernen; zeigt ein Lesen x, entsteht der Entzug neu |
| `m` lebt noch, die Bindung soll stillgelegt werden | `BINDING_IN_USE`, bis `m` entfällt, auch nach `KEEP` |
| Beim Anwenden des Löschprotokolls entfällt `e`, die Behandlung öffnet einen Zugang (`absenceGrants`) | zurückgehalten nach `SPEC-676` Nr. 1 e) (5) wie ohne `m`, bis eine geprüfte Änderung, eine neue Löschfreigabe oder `KEEP` mit `{m}` es beendet |
| Danach entfällt auch `m` | keine zweite Behandlung, kein `ENABLE`, x wird nicht hinzugefügt |
| Danach entsteht ein neuer Bedarf `e2` mit `PRESENT` | nicht mehr verwaist, eine Freigabe und `KEEP` enden, `m` schränkt weiter ein |
| `e` entfällt ohne Vollständigkeitsbeleg | nicht verwaist, keine Behandlung; ein belegter Entzug von `m` läuft weiter |
| Erfülltes `m` mit `DISABLED`, Ablösung auf eine Klasse ohne `DISABLE` | `BINDING_IN_USE`, ohne Wirkung |
| `m` wird mit vertauschtem `protective = false` erfasst | die Transaktion scheitert, x wird nicht hinzugefügt |
| Geltende Löschfreigabe, danach neuer Bedarf mit `DISABLED` ohne `protective` | die Freigabe endet, weil die Ressource bestehen bleiben soll |
| Restore mit Angabe, `m` mit `DISABLED` offen | läuft sofort; mit `absenceGrants` geleert, `DISABLE` bis zur Freigabe `HELD` |

## Fragen an den Operator

1. **Form des Entzugs.** Darf eine Fachdomäne außer mit „löschen“ auch mit „deaktivieren“ und mit „diesen einzelnen
   Eintrag entfernen“ einen Zugang entziehen, so wie es das Lastenheft vorsieht, und darf ich dafür ADR-0190 annehmen
   und in die Spezifikation übernehmen? Ich empfehle Ja. Ohne Ja kann eine Schutzmaßnahme über den Vertrag nur die ganze
   Ressource löschen lassen, und dafür ist zusätzlich eine Löschfreigabe nötig.

   Zur Annahme gehört diese Folge: Steht fest, dass zu einem Zugang nur noch ein solcher Notfallentzug besteht und ihn
   niemand mehr braucht, meldet das System ihn und lässt ihn stehen, deaktiviert ihn oder löscht ihn, wie es die
   Fachdomäne für diesen Fall festgelegt hat. Das gilt nur, wenn alle Bedarfe ermittelt sind. Gelöscht wird weiter nur
   mit ausdrücklicher Freigabe. Verlangt der Notfallentzug selbst das Löschen, bleibt der Zugang bis zu dieser Freigabe
   bestehen und ist gemeldet; wer sofort sperren will, wählt Deaktivieren.
2. **Lesart des Lastenhefts.**
   [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
   a) und e) nennt eine Ressource verwaist, wenn sie keinen Bedarf mehr hat, und bestätigt, wenn einer nachgewiesen ist.
   Einen Notfallentzug nennt es dabei nicht. Darf ich es so lesen: Sind alle Bedarfe ermittelt und besteht nur noch ein
   Notfallentzug, der nicht das Löschen verlangt, ist die Ressource verwaist; sind nicht alle ermittelt, ist sie
   bestätigt, damit der Notfallentzug weiterläuft? Ich empfehle Ja. Ohne Ja bliebe ein Zugang, den niemand mehr braucht,
   wegen des Notfallentzugs aktiv und ungemeldet; Punkt 6 der Entscheidung entfiele, das Übrige bliebe.

## Verglichene Alternativen

| Option | Vorteil | Nachteil | Ergebnis |
|---|---|---|---|
| A: dritter Wert `DISABLED`, eigene Felder für Fehlendes | jede Form eindeutig; ein vertauschtes Kennzeichen wird abgewiesen; gleicher Name wie im Vertrag der IAM-Ziele (`state`) | ein Wert und zwei Felder mehr | gewählt |
| B: `active: Boolean?` neben `presence` | `presence` bleibt zweiwertig | sinnlose Paare wie `ABSENT` und aktiv müssen abgewiesen werden; für Mitglieder ändert sich nichts | verworfen |
| C: `members` und `fields` heißen bei `protective` „soll fehlen“ | kein neues Feld | dasselbe Feld heißt je nach Kennzeichen das Gegenteil; ein Fehler darin stellt entzogenen Zugang her | verworfen |
| D: `DISABLE` aus der Schutzmaßnahme streichen, nur löschen | kein neuer Wert | widerspricht dem Lastenheft, das Deaktivieren als Entzug nennt; jeder Notfallentzug braucht eine Löschfreigabe und verliert die Ressource | verworfen |
| E: Eine Schutzmaßnahme zählt bei der Behandlung als Bedarf (zu 6.) | keine Ausnahme bei „letzter Bedarf“ | ein Notfallentzug hält einen Zugang aktiv, den niemand mehr verlangt, ohne Meldung | verworfen |

## Konsequenzen

- Positiv: Ein Entzug ohne Löschen braucht keine Löschfreigabe und lässt sich ohne Neuanlage zurücknehmen.
- Positiv: `Drift.activeDiffers` und die Verifikation von `DISABLE` haben eine Quelle.
- Aufwand: Jeder Connector mit `DISABLE` liest den Zustand mit. Die Bibliothek ist noch nicht gebaut, eine Migration
  entfällt. Der Vertrag der IAM-Ziele führt den Zustand schon (`ObservedObject.state`).
- Akzeptiert: Den Wert eines einzelnen Felds (`EXCLUSIVE`) oder eines geheimen Felds kann eine Schutzmaßnahme nicht
  entziehen. Einen einzelnen Wert ändert ein Bedarf; bei einem geheimen Feld sind Einträge nicht unterscheidbar. Es
  bleiben `DISABLED` und `ABSENT`.
- Folge von 7.: Wer eine Bindung auf eine Klasse ohne `DISABLE` ablösen will, lässt vorher die Schutzmaßnahmen mit
  `DISABLED` entfallen. Wer eine Bindung stilllegen will, lässt vorher ihre Schutzmaßnahmen entfallen.
- Akzeptiert: Verlangt allein noch eine Schutzmaßnahme mit `ABSENT` das Löschen und fehlt die Löschfreigabe, bleibt die
  Ressource bis dahin, wie sie ist, auch bei `onLastDemand = DISABLE`. Das gilt schon heute und ist gemeldet.
- Akzeptiert: Solange eine Schutzmaßnahme eines anderen Quellobjekts lebt, führt die Bibliothek den Schlüssel der
  Ressource weiter; die Maßnahme nennt ihn selbst.
- Akzeptiert: Bei `DISABLED` wird eine fehlende Ressource nicht gemeldet, weil dann kein Zugang besteht.
- Akzeptiert: Eine Ressource gleich deaktiviert anzulegen ist nicht vorgesehen. Sonst müsste jeder Connector das in
  einem Aufruf können, oder sie wäre kurz aktiv.
- [ADR-0184](0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) bleibt unberührt.

## Fitness Function

| Prüfung | Gate |
|---|---|
| `PRV-CT-155`, `PRV-CT-156`, geänderte Fälle `PRV-CT-19`, `PRV-CT-102` | `make test` |
| `PTC-CT-01` mit `active` | `make contract-test`, je Connector in seiner Integrationseinheit |
| Signaturstand von `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Er weicht an diesen Stellen ab:

- `PRV-CT-156` nennt als Kriterium auch
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), und dessen Zuordnungszeile nennt
  den Fall: Er prüft das Löschen eines Quellobjekts.
- **Vom Operator am 2026-12-23 gesondert angenommen:** eine inhaltliche Ergänzung in `SPEC-679` Nr. 4 a) und e). Lebt
  kein Bedarf ohne `protective` mehr, behält die Ressource Typ und Kennung der Quellobjekte allein der Bedarfe, mit
  denen der letzte solche entfiel; gab es nie einen, die der letzten entfallenen Schutzmaßnahme. Der Wechsel eines
  Bedarfs auf `protective` zählt als Entfall, der umgekehrte als Entstehen. Sind sie gelöscht, gilt e), auch wenn eine
  Schutzmaßnahme erst danach endet. Der angenommene Entwurf ließ offen, wie das Löschen nach
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Angaben eines schon vorher
  entfallenen Bedarfs findet. `PRV-CT-156` prüft das.

**SPEC-675 Nr. 1,** im Absatz zu `partField`, statt „Ein Sollzustand mit Anwesenheit nennt mindestens einen Teil.“:

> Ein Bedarf ohne `protective` mit `PRESENT` oder `DISABLED` nennt mindestens einen Teil.

**SPEC-675 Nr. 2,** im Typblock:

```text
DesiredState { presence: PRESENT | DISABLED | ABSENT, fields: Map<Text, TypedValue>, members: Set<Text>,
               absentEntries: Map<Text, TypedValue>, absentMembers: Set<Text> }
```

Nach dem Typblock, vor a):

> **Sollzustand eines Bedarfs:** Ohne `protective` verlangt `PRESENT`, dass die Ressource besteht und bei einer Klasse
> mit `DISABLE` aktiv ist, `DISABLED`, dass sie nicht aktiv ist und, falls sie besteht, bestehen bleibt, und `ABSENT`,
> dass sie nicht besteht. `DISABLED` legt nichts an: Fehlt die Ressource, ist der Bedarf samt seinen Feldern und
> Mitgliedern erfüllt, bis ein Bedarf ohne `protective` `PRESENT` verlangt; ihr Fehlen ist keine Abweichung.
> `absentEntries` und `absentMembers` sind leer.
>
> Mit `protective` nennt der Bedarf allein, was fehlen soll: bei `ABSENT` die Ressource, bei `DISABLED` ihr Aktivsein,
> bei `PRESENT` keines von beiden; dazu mit `absentEntries` je Feld die Einträge und mit `absentMembers` die Mitglieder.
> `fields` und `members` sind leer. Er legt nichts an, aktiviert nicht und fügt nichts hinzu. Mit `PRESENT` nennt er
> mindestens einen Eintrag oder ein Mitglied, mit `ABSENT` keines. `absentEntries` nennt allein Felder der Klasse mit
> `UNION` ohne `secret`, nicht das Feld nach `partField`.
>
> **Ausdrückbar** ist ein Entzug allein, wenn die Klasse seine Operation deklariert: `DISABLE` für `DISABLED`,
> `REMOVE_MEMBER` für `absentMembers`, `UPDATE` für `absentEntries`. Ein Verstoß gegen diese drei Absätze ist
> `SCHEMA_VALIDATION_FAILED`; die Transaktion der Erfassung scheitert. Ist die Operation deklariert, aber nicht
> freigegeben, gilt SPEC-677 Nr. 2 e).
>
> Für `iam` gilt statt dieser Absätze die Zielvorgabe nach SPEC-225 und SPEC-450 Nr. 2 c); eine ohne `state` verlangt
> weder Aktivsein noch Deaktivieren.

**SPEC-675 Nr. 2 a),** nach „Ein sicher bekannter lebender Bedarf trägt die Aussage, dass der letzte Bedarf nicht
entfallen ist“:

> ; für allein noch lebende Schutzmaßnahmen gilt b)

**SPEC-675 Nr. 2 b),** nach dem ersten Satz:

> Dasselbe gilt, wenn nach vollständiger Bedarfsermittlung allein noch Schutzmaßnahmen leben und keine `ABSENT`
> verlangt: Sie verlangen die Ressource nicht, und der letzte Bedarf gilt als entfallen. Ausgenommen sind Nr. 5 b) und
> Nr. 7: Dort zählt jede lebende Schutzmaßnahme als lebender Bedarf. Die Maßnahmen wirken weiter, und `demands` einer
> Löschfreigabe nennt sie (c)). Eine Freigabe, die eine erst danach erfasste Schutzmaßnahme nicht nennt, bleibt für
> diese Behandlung gültig. Eine Maßnahme mit `DISABLED` braucht für ihr Deaktivieren auch hier keine Löschfreigabe; ist
> es verifiziert, ist eine Behandlung nach `DISABLE` erledigt. Entfällt danach die letzte Maßnahme, beginnt keine neue
> Behandlung.

**SPEC-675 Nr. 2 c) (2),** statt „einen neuen Bedarf mit `presence = PRESENT` und ohne `protective` erfasst“:

> einen neuen Bedarf ohne `protective` erfasst, dessen `presence` nicht `ABSENT` ist

und statt „der von `ABSENT` auf `PRESENT`“: „der von `ABSENT` auf einen anderen Wert“. Statt „mit dem verifizierten
Löschen oder Deaktivieren“:

> mit dem verifizierten Löschen oder dem verifizierten Deaktivieren nach `onLastDemand = DISABLE`

**SPEC-675 Nr. 6,** in Rang 5 statt „ohne lebenden Bedarf“: „ohne lebenden Bedarf oder allein mit Schutzmaßnahmen nach
Nr. 2 b)“; Mindestaktion am Ende: „; ein Entzug einer Schutzmaßnahme läuft weiter“. Rang 6 bleibt: Ohne vollständige
Ermittlung zählt auch eine Schutzmaßnahme als lebender Bedarf. Nach der Tabelle:

> Lesart zu [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) und e):
> Eine Schutzmaßnahme ohne `ABSENT` ist ein lebender Bedarf, aber keiner, der die Ressource verlangt. Bei vollständiger
> Ermittlung geht deshalb verwaist vor bestätigt; ohne sie genügt die Maßnahme für bestätigt, damit ihr schon belegter
> Entzug läuft.

**SPEC-675 Nr. 7 b),** nach (6):

> - (7) die Nachfolgeklasse einen Entzug nicht ausdrücken kann, den eine lebende Schutzmaßnahme oder ein Bedarf mit
>   `DISABLED` verlangt: Sie deklariert die Operation nach Nr. 2 nicht, oder ein Feld aus `absentEntries` entfällt, wird
>   `EXCLUSIVE`, `secret` oder das Feld nach `partField`. Das gilt auch, wenn der Entzug schon verifiziert ist.

**SPEC-675 Nr. 7 c),** nach „und folgt den Umbenennungen der Felder“:

> , ebenso `absentEntries` jedes Bedarfs, auch bei der Übersetzung nach d)

**SPEC-676 Nr. 1 e) (4),** am Ende:

> Auch das Deaktivieren nach einem Bedarf mit `DISABLED` und ohne `protective` wird ohne Beleg nach (1) zurückgehalten
> und gemeldet: Ein nicht ermittelter Bedarf kann Aktivsein verlangen. Eine Schutzmaßnahme ist es nicht, und die
> Erweiterungssperre gilt dafür nicht.

**SPEC-676 Nr. 2,** statt „Ungleiche `EXCLUSIVE`-Werte oder `PRESENT` neben `ABSENT` ohne vorrangige Schutzmaßnahme (Nr.
3) sind ein Konflikt“:

> Ungleiche `EXCLUSIVE`-Werte und verschiedene `presence` zweier Bedarfe ohne `protective` sind ein Konflikt, ebenso
> eine nicht vorrangige Schutzmaßnahme gegen etwas, das ein anderer Bedarf verlangt (Nr. 3)

**SPEC-676 Nr. 3,** erster Satz, statt „eine einschränkende Vorgabe (`ABSENT`, `DISABLE`, Entfernen von Mitgliedern)“:

> eine einschränkende Vorgabe (`ABSENT`, `DISABLED`, Entfernen von Mitgliedern und Einträgen, SPEC-675 Nr. 2)

Im zweiten Absatz „mit `ABSENT` oder `DISABLE`“ wird „mit `ABSENT` oder `DISABLED`“; im dritten „auch ein Mitglied“ wird
„auch ein Mitglied oder einen Eintrag“. Neu am Ende des dritten Absatzes:

> `ABSENT` schränkt alles ein, was ein Bedarf mit `PRESENT` oder `DISABLED` verlangt, `DISABLED` allein das Aktivsein.
> Zwei Schutzmaßnahmen widersprechen einander nicht.

**SPEC-677 Nr. 1 g),** nach „Er verlangt dieselben Voraussetzungen wie das Löschen (SPEC-675 Nr. 2 b))“:

> , für ein Deaktivieren, das ein Bedarf mit `DISABLED` verlangt, aber keine Löschfreigabe,

und am Ende von g):

> Verlangt ein Bedarf `DISABLED`, sind die dafür entfernten Inhalte nicht mehr verlangt, bis der Sollzustand wieder
> Aktivsein verlangt; dann sind sie hinzuzufügen, soweit ein Bedarf sie noch verlangt.

**SPEC-677 Nr. 5,** letzter Satz, nach „gibt auf, was dieser Auftrag trägt“:

> , außer dem Entzug einer lebenden Schutzmaßnahme,

**SPEC-677 Nr. 7,** statt des Satzes „Aktiv zu sein ist verlangt, solange …“:

> Aktiv zu sein ist verlangt, solange ein Bedarf mit `PRESENT` und ohne `protective` lebt und keine Schutzmaßnahme es
> einschränkt. Verlangt ein Bedarf `DISABLED`, ist Aktivsein zu entfernen, auch wenn es nie verlangt war; Anwesenheit
> ist dann nie hinzuzufügen. Nach dem Entfall des letzten Bedarfs, auch nach SPEC-675 Nr. 2 b), gilt a); ein neuer
> Bedarf ist dort allein einer ohne `protective`. Eine Schutzmaßnahme, die danach erfasst wird, entfernt allein, was sie
> nennt. Was eine Schutzmaßnahme entzogen hat, ist nach ihrem Entfall allein hinzuzufügen, wenn ein lebender Bedarf es
> verlangt.

**SPEC-678 Nr. 1,** im Typblock `active: Boolean?` in `FOUND` und in `InventoryItem`; im Text nach „und nie eine kürzere
Menge von Feldern oder Mitgliedern.“:

> `active` sagt bei einer Klasse mit `DISABLE`, ob die Ressource aktiv ist, sonst ist es leer. Kann der Connector es
> dort nicht bestimmen, ist das Ergebnis von `read` `UNREADABLE`; fehlt es dennoch, behandelt die Bibliothek es wie
> `UNREADABLE` mit `CONNECTOR_PERMANENT_FAILURE`. In einem `InventoryItem` bleibt es dann leer, und die Seite bleibt
> lesbar: Das Objekt gilt als vorhanden, und über das Aktivsein einer geführten Ressource folgt aus dem Lauf nichts.
> Für `iam` nennt der Adapter `ObservedObject.state` (SPEC-450), soweit
> es vorliegt. Fehlt es, bleibt `active` leer, und das Ergebnis ist deshalb nicht `UNREADABLE`; über Verifikation und
> Abweichung entscheidet dort weiter der Vergleich des Connectors nach SPEC-138 Nr. 7.

`active` kommt zu den Feldern des Typs hinzu. Mit
[ADR-0189](0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md), das dort `ownershipMarker: Boolean?` ergänzt, trägt
`InventoryItem` beide Felder; die Reihenfolge der Übernahme ändert daran nichts.

**SPEC-679 Nr. 4 e),** am Anfang:

> Leben nach c) allein noch Schutzmaßnahmen nach SPEC-675 Nr. 2 b), gilt dieser Buchstabe statt d); die Maßnahmen und
> ihre Angaben bleiben, und ihr Entzug läuft weiter. Fehlt dabei der Vollständigkeitsbeleg, gilt bis dahin d) und
> dieser Buchstabe ab der Transaktion, die ihn herstellt.

und in f) nach „Mit der Transaktion, nach der nichts mehr aussteht“: „und keine Schutzmaßnahme mehr lebt“; statt „mit
`orphaned` und ohne Bedarf“: „mit `orphaned` und ohne Bedarf außer lebenden Schutzmaßnahmen“; nach „ist aufgegeben, was
dieser Auftrag trägt“:

> , außer dem Entzug einer lebenden Schutzmaßnahme

**SPEC-682:** In `PRV-CT-102` wird „eine Schutzmaßnahme mit `DISABLE`“ zu „eine Schutzmaßnahme mit `DISABLED`“. In
`PRV-CT-19` am Ende: „Dasselbe mit einem Eintrag eines Felds mit `UNION` statt des Mitglieds“. In `PTC-CT-01`, Orakel:
„; nach `DISABLE` ist `active` falsch, nach `ENABLE` wahr, bei `iam` allein, soweit der Adapter `state` nennt“. Neu:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-155` | b), e) | **Abgewiesen,** je eigener Lauf, die Transaktion scheitert mit `SCHEMA_VALIDATION_FAILED`, kein Bedarf, kein Auftrag: `absentMembers = {x}` ohne `protective`; `members = {x}` bzw. ein Feldwert mit `protective`; Schutzmaßnahme mit `PRESENT` ohne Inhalt; `ABSENT` mit `absentMembers`; `absentEntries` zu einem Feld mit `EXCLUSIVE`, mit `secret` und zum Feld nach `partField`; `DISABLED`, `absentMembers`, `absentEntries` je zu einer Klasse, die `DISABLE`, `REMOVE_MEMBER`, `UPDATE` nicht deklariert. **Angenommen:** Schutzmaßnahme mit `DISABLED` ohne Teil bei einer Klasse mit `partField`. `DISABLE` deklariert, nicht freigegeben: `OPERATION_NOT_RELEASED`, `PROTECTIVE_MEASURE_BLOCKED`. **Ablösung,** je eigener Lauf mit erfülltem Entzug: Schutzmaßnahme mit `DISABLED`, Nachfolgeklasse ohne `DISABLE`; `absentMembers`, Nachfolgeklasse ohne `REMOVE_MEMBER`; `absentEntries` zu einem Feld, das entfällt, bzw. `secret` wird: `BINDING_IN_USE`, beide Bindungen und der Bedarf unverändert. Umbenanntes Feld: Ablösung gelingt; den Eintrag, den der Test danach von Hand einfügt, entfernt die Bibliothek unter dem neuen Namen ohne Vorlage |
| `PRV-CT-156` | b), e), j) | Klasse mit `DISABLE` und `ENABLE`, e mit `PRESENT`, Vollständigkeitsbeleg. **Vorrangige Schutzmaßnahme m mit `DISABLED`:** genau ein `DISABLE` ohne `releaseRemoval`, `VERIFIED` erst, wenn das Lesen `active` falsch zeigt; von Hand aktiviert: erneut `DISABLE` ohne Vorlage; m entfällt: ein `ENABLE`. `ENABLE` steht aus, m kommt hinzu: `DISCARDED` mit `ORDER_SUPERSEDED`, kein `ENABLE`. Ohne Beleg und nicht vorrangig: weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED`. Ressource fehlt, Anlage steht aus: kein `CREATE`, solange m lebt. **Ohne `protective`:** e wechselt auf `DISABLED`: ein `DISABLE`; von Hand aktiviert: Abweichung mit `activeDiffers`, kein Aufruf; Ressource fehlt: kein `CREATE`, keine Abweichung, `inSync` wahr, auch wenn e Felder und Mitglieder nennt; ohne Beleg: kein `DISABLE`, `removalWithheld`, mit dem Beleg ein `DISABLE`; zweiter Bedarf mit `PRESENT`: `PROVISIONING_CONFLICT`. Geltende Löschfreigabe, neuer Bedarf mit `DISABLED`: beendet. Freigabe `{d1, m}`, m mit `DISABLED` wird `VERIFIED`, d1 lebt: Freigabe besteht. **`absenceGrants`:** m mit `DISABLED`, danach e entfallen: zuerst geleert, dann `DISABLE`, beides ohne Löschfreigabe. e wechselt auf `DISABLED` und nennt a: geleert, `DISABLE`, danach `inSync` wahr und kein Hinzufügen von a; e wechselt zurück: `ENABLE` und a. **Allein m lebt,** `absentMembers = {x}`, e entfällt, je `onLastDemand`: `orphaned` und `ORPHANED`; `RETAIN`: kein Aufruf, x von Hand eingefügt: entfernt; `DISABLE`: ein `DISABLE`; `REMOVE`: `REMOVAL_NOT_AUTHORIZED`, mit Freigabe `{m}` ein `DELETE`, ebenso mit einer Freigabe `{e}` aus der Zeit vor m; Freigabe mit leerem `demands`: `OBJECT_VERSION_CONFLICT`; `KEEP` mit `{m}`: kein `DELETE`, `retireBinding` ist `BINDING_IN_USE`, nach dem Entfall von m gelingt es; m entfällt: kein Aufruf, x bleibt weg. Ebenso, wenn m erst nach dem Entfall von e erfasst wird, je bei `RETAIN` und nach `KEEP`, Ist `{a, x}`: allein x entfernt, a bleibt, weiter `orphaned`. Dasselbe mit m `DISABLED` und `REMOVE`: `DISABLE` ohne Freigabe, `DELETE` erst mit ihr. Ohne Beleg: nicht `orphaned`, ein vorher belegter Entzug von m läuft. Quellobjekt von e gelöscht: dieselbe Behandlung; nach dem Ende von m entfällt die Ressource; ebenso, wenn beim Löschen der Beleg fehlt und erst danach entsteht. Quellobjekt von e gelöscht, m eines anderen Quellobjekts gegen x lebt, `RETAIN`, ein Auftrag entzieht a und x und wird vom Ziel abgewiesen, `DISCARD`: kein Aufruf, a ist aufgegeben, x bleibt zu entfernen, `inSync` falsch; die nächste Bestandsaufnahme zeigt x: ein neuer Auftrag entzieht allein x und wird `VERIFIED`. Allein m mit `ABSENT` lebt, `onLastDemand = DISABLE`, keine Freigabe: kein Aufruf, `PROTECTIVE_MEASURE_BLOCKED`, `inSync` falsch; mit Freigabe `{m}` ein `DELETE`. Besteht die Ressource nicht: kein Aufruf. `read` ohne `active`: kein Schreibaufruf. `list` mit einem Objekt ohne `active`: Der Lauf ist `COMPLETE`, keine Abweichung zum Aktivsein. **`iam`,** Ziel ohne `disableConvention`, `state` fehlt im Lesen: Der Entzug einer Zuordnung läuft und ist `VERIFIED`; inaktives Konto und Zielvorgabe ohne `state`: kein `ENABLE` |

Die Zeilen zu dieser Anforderung in der Abdeckungstabelle und die Historie nennen die Fälle mit der Annahme. Neue
Fehlercodes, Audit-Aktionen und Datensätze entstehen nicht; `SPEC-679` Nr. 4 erfasst die neuen Angaben schon
als Feldwerte und Mitglieder eines Bedarfs. Die Sicht ändert sich nicht.

## Rote Mutationen

| Mutation | Fall |
|---|---|
| `absentMembers` ohne `protective` wird angenommen | `PRV-CT-155` |
| `members` einer Schutzmaßnahme wird angenommen und hinzugefügt | `PRV-CT-155` |
| Eine der übrigen Formregeln fehlt (je eine) | `PRV-CT-155` |
| Grund (7) der Ablösung fehlt; er gilt nur für offene Entzüge (je eine) | `PRV-CT-155` |
| Die Umbenennung lässt `absentEntries` aus | `PRV-CT-155` |
| Nicht freigegebenes `DISABLE` wird gesendet oder still übergangen | `PRV-CT-155` |
| `ENABLE` läuft neben der Maßnahme | `PRV-CT-156` |
| `DISABLED` verlangt eine Löschfreigabe | `PRV-CT-156` |
| `DISABLED` legt eine fehlende Ressource an | `PRV-CT-156` |
| `VERIFIED` nach der Schreibbestätigung, ohne `active` zu lesen | `PRV-CT-156` |
| Aktivieren von Hand gilt neben der Maßnahme als Abweichung; ohne `protective` nicht als Abweichung (je eine) | `PRV-CT-156` |
| `DISABLED` und `PRESENT` ohne `protective` sind kein Konflikt | `PRV-CT-156` |
| Bedarf mit `DISABLED` beendet die Löschfreigabe nicht | `PRV-CT-156` |
| Allein lebende Schutzmaßnahme zählt als letzter Bedarf: keine Meldung, keine Behandlung | `PRV-CT-156` |
| Dort Löschen ohne Freigabe; Anlegen einer fehlenden Ressource (je eine) | `PRV-CT-156` |
| Dort macht die spätere Maßnahme die Freigabe `{e}` unwirksam; `demands` lässt m aus (je eine) | `PRV-CT-156` |
| Ohne Beleg gilt die Ressource als verwaist, oder der belegte Entzug hält an (je eine) | `PRV-CT-156` |
| Entfall der letzten Maßnahme fügt x hinzu oder behandelt erneut (je eine) | `PRV-CT-156` |
| `retireBinding` übergeht eine lebende Schutzmaßnahme | `PRV-CT-156` |
| Eine nach dem letzten Bedarf erfasste Schutzmaßnahme entfernt auch a | `PRV-CT-156` |
| Der später entstandene Beleg führt nach dem Löschen des Quellobjekts nicht zur Behandlung | `PRV-CT-156` |
| Maßnahme mit `ABSENT` ohne Freigabe: gelöscht, nicht gemeldet oder `inSync` wahr (je eine) | `PRV-CT-156` |
| Ein Objekt ohne `active` macht den Bestandslauf `INCOMPLETE` oder ergibt eine Abweichung (je eine) | `PRV-CT-156` |
| `DISCARD` nach dem Löschen des Quellobjekts gibt auch den Entzug der lebenden Schutzmaßnahme auf | `PRV-CT-156` |
| Das Deaktivieren der Maßnahme beendet die Freigabe `{d1, m}` | `PRV-CT-156` |
| `DISABLED` ohne `protective` läuft ohne Beleg | `PRV-CT-156` |
| Geleerte Inhalte werden unter `DISABLED` wieder hinzugefügt | `PRV-CT-156` |
| Fehlendes `active` gilt auch bei `iam` als `UNREADABLE`; fehlendes `state` der Zielvorgabe als „aktiv“ (je eine) | `PRV-CT-156` |
| `DISABLE` einer Klasse mit `absenceGrants` ohne vorheriges Leeren | `PRV-CT-156` |
| Fehlendes `active` gilt als aktiv oder als inaktiv (je eine) | `PRV-CT-156` |
| Die Ressource behält das Quellobjekt nicht, solange allein m lebt | `PRV-CT-156` |
| Nach dem Entfall von e und m behält die Ressource das Quellobjekt von m statt das von e | `PRV-CT-156` |
| Endet m mit `ABSENT` erst nach dem Löschen des Quellobjekts von e, bleibt die Ressource bestehen | `PRV-CT-156` |
| Der Wechsel von e auf `protective` zählt nicht als Entfall | `PRV-CT-156` |
| Maßnahme gegen einen Eintrag wirkt nicht | `PRV-CT-19` |
| Connector meldet `active` fest | `PTC-CT-01` |

## Gesucht nach

`DesiredState`, `presence`, `PRESENT`, `ABSENT`, `DISABLE`, `ENABLE`, `DISABLED`, `protective`, `members`,
`activeDiffers`, `ReadResult`, `InventoryItem`, `onLastDemand`, `ORPHANED`, „letzter Bedarf“,
„lebender Bedarf“, „Aktivsein“, „aktiviert“, „Schutzmaßnahme“, „Sollzustand mit
Anwesenheit“ in Lastenheft, Spezifikation, Sicht, ADRs und Plänen. Gelesen: `SPEC-428` Nr. 1, `SPEC-450` Nr. 2,
`SPEC-674` bis `SPEC-680`, `SPEC-682` und die Zellen zur Schutzmaßnahme im Plan der Bibliothek.

**Stellen, die an „lebender“, „letzter“ oder „neuer Bedarf“ hängen,** mit ihrem Ausgang:

| Stelle | Ausgang |
|---|---|
| `SPEC-675` Nr. 2 a), b), Nr. 6 Rang 5 bis 7 | geändert; Rang 6 und 7 im Wortlaut unverändert, Lesart ergänzt |
| `SPEC-675` Nr. 2 c) (2) | geändert |
| `SPEC-675` Nr. 2 c) im Übrigen, Nr. 5 (`orphaned`, `inSync`), Nr. 7 (Offen) | gilt im Wortlaut, folgt der Einstufung nach Nr. 2 b) |
| `SPEC-675` Nr. 5 b) (entfallender Teil), Nr. 7 b) (2), Nr. 7 e) | gilt im Wortlaut; jede Schutzmaßnahme zählt als lebender Bedarf |
| `SPEC-676` Nr. 1 a), e) (1) bis (3), (5), Nr. 3 a) bis d) | gilt im Wortlaut |
| `SPEC-676` Nr. 1 f) | `iam`, unberührt |
| `SPEC-677` Nr. 5 | geändert: Der Entzug einer lebenden Schutzmaßnahme wird nie aufgegeben |
| `SPEC-677` Nr. 7 a) | „neuer Bedarf“ geklärt |
| `SPEC-677` Nr. 8 | gilt im Wortlaut; auch ein Entzug nach `DISABLED` ist erst nach Nr. 8 c) `VERIFIED` |
| `SPEC-679` Nr. 4 a), d) | gilt im Wortlaut |
| `SPEC-679` Nr. 4 e), f) | geändert |

Die Fälle `PRV-CT-45`, `-46`, `-50`, `-102`, `-115` bis `-117` und `-121` führen keine allein lebende Schutzmaßnahme mit
`PRESENT` oder `DISABLED` und bleiben.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie eine Ressource deaktiviert anlegen muss.
- Eine Fachdomäne meldet, dass sie mit einer Schutzmaßnahme den Wert eines einzelnen Felds entziehen muss.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine beim Nachziehen der Pläne gefundene Lücke. Das Review gemeinsam
  mit dem Entwurf der Spezifikation steht aus.
- 2026-12-23: Review eingearbeitet, alle neun Befunde. Gegenüber dem Wortlaut des Berichts gilt die Regel zum letzten
  Bedarf auch für Schutzmaßnahmen mit `DISABLED` und allein mit Vollständigkeitsbeleg, und der neue Grund der Ablösung
  nennt seine Fälle abschließend, damit er entfallende Felder gewöhnlicher Bedarfe nicht erfasst.
- 2026-12-23: Nachschau eingearbeitet, N-1 bis N-8, und an die inzwischen übernommenen Entscheidungen
  [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) und
  [ADR-0187](0187-werte-eines-auftrags-je-versuch.md) angeglichen. Über den Wortlaut des Berichts hinaus: die Lesesicht
  nach dem Löschen des Quellobjekts nennt lebende Schutzmaßnahmen.
- 2026-12-23: Ergänzt, dass `DISCARD` nach dem Löschen des Quellobjekts den Entzug einer lebenden Schutzmaßnahme nicht
  aufgibt.
- 2026-12-23: `Accepted` durch den Operator.
- 2026-12-23: Ergänzung zu den behaltenen Quellobjekten (`SPEC-679` Nr. 4 a) und e)) nach dem Review der Übernahme durch
  den Operator angenommen.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
