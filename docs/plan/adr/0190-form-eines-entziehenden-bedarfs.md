# ADR-0190: Form eines Bedarfs, der deaktiviert oder einzelne Inhalte entzieht

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), e), j),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md),
[ADR-0173](0173-abweichung-und-aenderung-getrennt-ausfuehren.md) — bleiben, werden ergänzt;
[ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md) — teilweise abgelöst, siehe `Supersedes`

**Supersedes:** [ADR-0180](0180-wirkung-und-ende-der-loeschfreigabe.md) teilweise, allein in der Aussage, welcher neue
Bedarf eine Löschfreigabe beendet: jetzt auch einer mit `DISABLED`, nicht nur einer mit `PRESENT`.

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1 und
Nr. 2, [SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 2 und Nr. 3,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 1 g) und
Nr. 7, [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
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
   aber wie bei jeder erweiternden Entfernung der Vollständigkeitsbeleg und das Leeren zuerst.
5. **Der Connector meldet `active`** in `ReadResult` und `InventoryItem`, wenn die Klasse `DISABLE` führt.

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
| `e` entfällt, nur `m` mit `absentMembers = {x}` lebt | x fehlt, die Ressource bleibt; sie wird weder gelöscht noch deaktiviert |
| `m` wird mit vertauschtem `protective = false` erfasst | die Transaktion scheitert, x wird nicht hinzugefügt |
| Geltende Löschfreigabe, danach neuer Bedarf mit `DISABLED` ohne `protective` | die Freigabe endet, weil die Ressource bestehen bleiben soll |
| Restore mit Angabe, `m` mit `DISABLED` offen | läuft sofort; mit `absenceGrants` geleert, `DISABLE` bis zur Freigabe `HELD` |

## Frage an den Operator

Darf eine Fachdomäne außer mit „löschen“ auch mit „deaktivieren“ und mit „diesen einzelnen Eintrag entfernen“ einen
Zugang entziehen, so wie es das Lastenheft vorsieht, und darf ich dafür ADR-0190 annehmen und in die Spezifikation
übernehmen? Ich empfehle Ja. Ohne Ja kann eine Schutzmaßnahme über den Vertrag nur die ganze Ressource löschen lassen,
und dafür ist zusätzlich eine Löschfreigabe nötig.

## Verglichene Alternativen

| Option | Vorteil | Nachteil | Ergebnis |
|---|---|---|---|
| A: dritter Wert `DISABLED`, eigene Felder für Fehlendes | jede Form eindeutig; ein vertauschtes Kennzeichen wird abgewiesen; gleicher Name wie im Vertrag der IAM-Ziele (`state`) | ein Wert und zwei Felder mehr | gewählt |
| B: `active: Boolean?` neben `presence` | `presence` bleibt zweiwertig | sinnlose Paare wie `ABSENT` und aktiv müssen abgewiesen werden; für Mitglieder ändert sich nichts | verworfen |
| C: `members` und `fields` heißen bei `protective` „soll fehlen“ | kein neues Feld | dasselbe Feld heißt je nach Kennzeichen das Gegenteil; ein Fehler darin stellt entzogenen Zugang her | verworfen |
| D: `DISABLE` aus der Schutzmaßnahme streichen, nur löschen | kein neuer Wert | widerspricht dem Lastenheft, das Deaktivieren als Entzug nennt; jeder Notfallentzug braucht eine Löschfreigabe und verliert die Ressource | verworfen |

## Konsequenzen

- Positiv: Ein Entzug ohne Löschen braucht keine Löschfreigabe und lässt sich ohne Neuanlage zurücknehmen.
- Positiv: `Drift.activeDiffers` und die Verifikation von `DISABLE` haben eine Quelle.
- Aufwand: Jeder Connector mit `DISABLE` liest den Zustand mit. Die Bibliothek ist noch nicht gebaut, eine Migration
  entfällt. Der Vertrag der IAM-Ziele führt den Zustand schon (`ObservedObject.state`).
- Akzeptiert: Den Wert eines einzelnen Felds (`EXCLUSIVE`) oder eines geheimen Felds kann eine Schutzmaßnahme nicht
  entziehen. Einen einzelnen Wert ändert ein Bedarf; bei einem geheimen Feld sind Einträge nicht unterscheidbar. Es
  bleiben `DISABLED` und `ABSENT`.
- Akzeptiert: Bei `DISABLED` wird eine fehlende Ressource nicht gemeldet, weil dann kein Zugang besteht.
- Akzeptiert: Eine Ressource gleich deaktiviert anzulegen ist nicht vorgesehen. Sonst müsste jeder Connector das in
  einem Aufruf können, oder sie wäre kurz aktiv.
- [ADR-0184](0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md) bleibt unberührt.

## Fitness Function

| Prüfung | Gate |
|---|---|
| `PRV-CT-155`, `PRV-CT-156`, geänderte Fälle `PRV-CT-19`, `PRV-CT-102` | `make contract-test` |
| `PTC-CT-01` mit `active` | `make contract-test`, je Connector in seiner Integrationseinheit |
| Signaturstand von `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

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
> dass sie nicht besteht. `DISABLED` legt nichts an: Fehlt die Ressource, ist der Bedarf erfüllt, und ihr Fehlen ist
> keine Abweichung. `absentEntries` und `absentMembers` sind leer.
>
> Mit `protective` nennt der Bedarf allein, was fehlen soll: bei `ABSENT` die Ressource, bei `DISABLED` ihr Aktivsein,
> bei `PRESENT` keines von beiden; dazu mit `absentEntries` je Feld die Einträge und mit `absentMembers` die Mitglieder.
> `fields` und `members` sind leer. Er legt nichts an, aktiviert nicht und fügt nichts hinzu. Mit `PRESENT` nennt er
> mindestens einen Eintrag oder ein Mitglied, mit `ABSENT` keines. `absentEntries` nennt allein Felder mit `UNION` ohne
> `secret`, nicht das Feld nach `partField`.
>
> Ein Verstoß dagegen und `DISABLED` zu einer Klasse, die `DISABLE` nicht deklariert, sind `SCHEMA_VALIDATION_FAILED`;
> die Transaktion der Erfassung scheitert. Ist `DISABLE` deklariert, aber nicht freigegeben, gilt SPEC-677 Nr. 2 e).

**SPEC-675 Nr. 2 c) (2),** statt „einen neuen Bedarf mit `presence = PRESENT` und ohne `protective` erfasst“:

> einen neuen Bedarf ohne `protective` erfasst, dessen `presence` nicht `ABSENT` ist

und statt „der von `ABSENT` auf `PRESENT`“: „der von `ABSENT` auf einen anderen Wert“.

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

**SPEC-677 Nr. 7,** statt des Satzes „Aktiv zu sein ist verlangt, solange …“:

> Aktiv zu sein ist verlangt, solange ein Bedarf mit `PRESENT` und ohne `protective` lebt und keine Schutzmaßnahme es
> einschränkt. Verlangt ein Bedarf `DISABLED`, ist Aktivsein zu entfernen, auch wenn es nie verlangt war; Anwesenheit
> ist dann nie hinzuzufügen. Leben allein Schutzmaßnahmen, gelten bestätigte Anwesenheit und bestätigtes Aktivsein
> weiter als verlangt, soweit keine sie einschränkt; hinzuzufügen sind sie nicht. Nach dem Entfall des letzten Bedarfs
> gilt a).

**SPEC-678 Nr. 1,** im Typblock `active: Boolean?` in `FOUND` und in `InventoryItem`; im Text nach „und nie eine kürzere
Menge von Feldern oder Mitgliedern.“:

> `active` sagt bei einer Klasse mit `DISABLE`, ob die Ressource aktiv ist, sonst ist es leer. Kann der Connector es
> dort nicht bestimmen, ist das Ergebnis `UNREADABLE`. Fehlt es dennoch, behandelt die Bibliothek das Ergebnis wie
> `UNREADABLE` mit `CONNECTOR_PERMANENT_FAILURE`. Für `iam` folgt es aus `ObservedObject.state` (SPEC-450).

**SPEC-682:** In `PRV-CT-102` wird „eine Schutzmaßnahme mit `DISABLE`“ zu „eine Schutzmaßnahme mit `DISABLED`“. In
`PRV-CT-19` am Ende: „Dasselbe mit einem Eintrag eines Felds mit `UNION` statt des Mitglieds“. In `PTC-CT-01`, Orakel:
„; nach `DISABLE` ist `active` falsch, nach `ENABLE` wahr“. Neu:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-155` | b), e) | **Abgewiesen,** je eigener Lauf, die Transaktion scheitert mit `SCHEMA_VALIDATION_FAILED`, kein Bedarf, kein Auftrag: `absentMembers = {x}` ohne `protective`; `members = {x}` bzw. ein Feldwert mit `protective`; Schutzmaßnahme mit `PRESENT` ohne Inhalt; `ABSENT` mit `absentMembers`; `absentEntries` zu einem Feld mit `EXCLUSIVE`, mit `secret` und zum Feld nach `partField`; `DISABLED` zu einer Klasse ohne `DISABLE`. **Angenommen:** Schutzmaßnahme mit `DISABLED` ohne Teil bei einer Klasse mit `partField`. `DISABLE` deklariert, nicht freigegeben: `OPERATION_NOT_RELEASED`, `PROTECTIVE_MEASURE_BLOCKED` |
| `PRV-CT-156` | b), e), j) | Klasse mit `DISABLE` und `ENABLE`, e mit `PRESENT`, Vollständigkeitsbeleg. **Vorrangige Schutzmaßnahme m mit `DISABLED`:** genau ein `DISABLE` ohne `releaseRemoval`, `VERIFIED` erst, wenn das Lesen `active` falsch zeigt; von Hand aktiviert: erneut `DISABLE` ohne Vorlage; m entfällt: ein `ENABLE`. `ENABLE` steht aus, m kommt hinzu: `DISCARDED` mit `ORDER_SUPERSEDED`, kein `ENABLE`. Ohne Beleg und nicht vorrangig: weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED`. Ressource fehlt, Anlage steht aus: kein `CREATE`, solange m lebt. **Ohne `protective`:** e wechselt auf `DISABLED`: ein `DISABLE`; von Hand aktiviert: Abweichung mit `activeDiffers`, kein Aufruf; Ressource fehlt: kein `CREATE`, keine Abweichung, `inSync` wahr; zweiter Bedarf mit `PRESENT`: `PROVISIONING_CONFLICT`. Geltende Löschfreigabe, neuer Bedarf mit `DISABLED`: beendet. **`absenceGrants`,** m mit `DISABLED`, danach e entfallen: zuerst geleert, dann `DISABLE`, beides ohne Löschfreigabe. **Allein m lebt,** `absentMembers = {x}`: x entfernt, kein `DELETE`, kein `DISABLE`; besteht die Ressource nicht: kein Aufruf. `read` ohne `active`: kein Schreibaufruf |

Die Zeilen zu dieser Anforderung in der Abdeckungstabelle und die Historie nennen die Fälle mit der Annahme. Neue
Fehlercodes, Audit-Aktionen und Datensätze entstehen nicht; `SPEC-679` Nr. 4 erfasst die neuen Angaben schon
als Feldwerte und Mitglieder eines Bedarfs. Die Sicht ändert sich nicht.

## Rote Mutationen

| Mutation | Fall |
|---|---|
| `absentMembers` ohne `protective` wird angenommen | `PRV-CT-155` |
| `members` einer Schutzmaßnahme wird angenommen und hinzugefügt | `PRV-CT-155` |
| Eine der übrigen Formregeln fehlt (je eine) | `PRV-CT-155` |
| Nicht freigegebenes `DISABLE` wird gesendet oder still übergangen | `PRV-CT-155` |
| `ENABLE` läuft neben der Maßnahme | `PRV-CT-156` |
| `DISABLED` verlangt eine Löschfreigabe | `PRV-CT-156` |
| `DISABLED` legt eine fehlende Ressource an | `PRV-CT-156` |
| `VERIFIED` nach der Schreibbestätigung, ohne `active` zu lesen | `PRV-CT-156` |
| Aktivieren von Hand gilt neben der Maßnahme als Abweichung; ohne `protective` nicht als Abweichung (je eine) | `PRV-CT-156` |
| `DISABLED` und `PRESENT` ohne `protective` sind kein Konflikt | `PRV-CT-156` |
| Bedarf mit `DISABLED` beendet die Löschfreigabe nicht | `PRV-CT-156` |
| Allein lebende Schutzmaßnahme löscht, deaktiviert oder legt an (je eine) | `PRV-CT-156` |
| `DISABLE` einer Klasse mit `absenceGrants` ohne vorheriges Leeren | `PRV-CT-156` |
| Fehlendes `active` gilt als aktiv oder als inaktiv (je eine) | `PRV-CT-156` |
| Maßnahme gegen einen Eintrag wirkt nicht | `PRV-CT-19` |
| Connector meldet `active` fest | `PTC-CT-01` |

## Gesucht nach

`DesiredState`, `presence`, `PRESENT`, `ABSENT`, `DISABLE`, `ENABLE`, `DISABLED`, `protective`, `members`,
`activeDiffers`, `ReadResult`, `InventoryItem`, „Aktivsein“, „aktiviert“, „Schutzmaßnahme“, „Sollzustand mit
Anwesenheit“ in Lastenheft, Spezifikation, Sicht, ADRs und Plänen. Gelesen: `SPEC-428` Nr. 1, `SPEC-450` Nr. 2,
`SPEC-674` bis `SPEC-680`, `SPEC-682` und die Zellen zur Schutzmaßnahme im Plan der Bibliothek.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass sie eine Ressource deaktiviert anlegen muss.
- Eine Fachdomäne meldet, dass sie mit einer Schutzmaßnahme den Wert eines einzelnen Felds entziehen muss.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine beim Nachziehen der Pläne gefundene Lücke. Das Review gemeinsam
  mit dem Entwurf der Spezifikation steht aus.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
