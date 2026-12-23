# ADR-0171: Entfernen, das einen Zugang erweitert

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), f), i),
j), l), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt, kein Teil davon abgelöst: Sie entscheidet
nicht, ob ein Entfernen erweitern kann

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration) Nr. 3,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1, 2 und 5,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 1 e) und Nr. 3,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 1 und Nr.
2 e), [SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr.
1, [SPEC-680](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne) Nr. 2,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`SPEC-677` Nr. 1 a) stuft `DELETE`, `DISABLE`, `REMOVE_MEMBER` und das Entfernen eines Feldwerts immer als einschränkend
ein. Einschränkende Aufträge laufen zuerst, unter der Restore-Sperre und unter der Erweiterungssperre. Für Schutzregeln
stimmt das nicht: Fällt bei Kubernetes die letzte Netzwerkregel eines Pods weg, ist jeder Verkehr erlaubt. Ebenso kann
eine leere Liste „alle“ heißen. Die Bibliothek öffnete dann einen Zugang, den sie nach ihren eigenen Regeln zurückhalten
müsste. Anlass ist ein Anliegen der externen Fachdomäne Open NET, Material eines Dritten.

**Technik oder Zusage:** Beides, getrennt.

- **Technik** sind Einstufung, Reihenfolge, Erweiterungssperre und Ersatz.
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b) lässt die Fachdomäne ihre
  Klassen und Operationen bestimmen; i) lässt „unzulässige oder nicht sicher bestimmbare Änderungen“ abweisen.
- **Zusage** ist die Wirkung unter der Restore-Sperre. j) sagt ohne Bedingung: „ein Entzug, ein Deaktivieren und ein
  Löschen einer Ressource, deren Eigentum nachgewiesen ist, laufen sofort“. Derselbe Satz sperrt Änderungen, „die eine
  Berechtigung oder einen Zugang herstellen oder erweitern“. Ein öffnendes Löschen fällt unter beides. Keine technische
  Festlegung darf das entscheiden; der Textvorschlag dazu liegt als eigene Änderung des Lastenhefts vor. Bis zu dessen
  Annahme läuft ein öffnendes Löschen unter der Restore-Sperre wie heute sofort; alles Übrige hier hängt nicht daran.

## Entscheidung

Wir wählen **eine Angabe der Fachdomäne je Klasse und Feld, ob ein Wegfall einen Zugang erweitert. Ohne Angabe gilt die
heutige Regel. Ein so gekennzeichnetes Entfernen ist erweiternd; vor dem Löschen entzieht die Bibliothek sofort, was die
Ressource an Zugang gewährt**.

1. **Drei Angaben.** Je Klasse, ob ihr Fehlen oder Deaktivieren einen Zugang erweitert; für Mitglieder und je Feld, ob
   ein Wegfall das nie, nur beim letzten Eintrag oder immer tut. Sie gehören zur Klasse und werden mit der Zielbindung
   freigegeben. Wer zwei Arten von Regeln unterscheiden muss, führt zwei Klassen.
2. **Erst leeren, dann löschen.** Eine Regel kann zugleich etwas erlauben und durch ihr Bestehen schützen. Hielte man
   ihr Löschen ganz zurück, hinge der Entzug mit. Deshalb entfernt zuerst ein einschränkender Auftrag ihre
   berechtigenden Werte und Mitglieder; er läuft sofort. Das Löschen der leeren Hülle folgt als erweiternder Auftrag.
3. **Kein Weg, kein Schreiben.** Eine Klasse, deren Bestehen berechtigt und deren Fehlen ebenfalls, ohne dass sie sich
   leeren lässt, wird bei der Vorlage der Bindung abgewiesen: Ihr Entzug ließe sich nie ohne Öffnung ausführen.
4. **Öffnendes zuletzt.** Innerhalb einer Ressource steht ein öffnendes Entfernen hinter allem anderen und läuft nur,
   wenn das gelungen ist.
5. **Ersatz.** Der erste Weg ist die Änderung derselben Ressource in einem Aufruf. Braucht der Ersatz eine zweite
   Ressource, nennt die Löschfreigabe sie als Nachfolgerin; die alte wird erst gelöscht, wenn die neue nachweislich
   steht. Scheitert die neue, bleibt die alte als leere Schutzregel stehen. Es bleibt also geschlossen; eine
   Kompensation gibt es nicht.
6. **Kein neuer Löschgrund.** Eigentum, Löschfreigabe und vollständig ermittelter Bedarf bleiben Bedingung, und zwar
   bevor ein Auftrag zurückgehalten wird. Ohne Eigentum wird abgewiesen.
7. **Verengen ist Entzug.** Mengen vergleicht die Bibliothek je Eintrag. Für ein Feld mit genau einem Wert kann die
   Fachdomäne die Werte vom engsten zum weitesten ordnen; ein Wechsel auf einen engeren ist dann ein Entzug. Maßgeblich
   ist, was im Ziel steht, nicht was zuletzt gewünscht war. So läuft auch eine Korrektur, die nur verengt, sofort.
8. **`iam`.** Alle drei Angaben sind dort fest auf „nie“. Einstufung und Reihenfolge der ausgelieferten Connectoren
   ändern sich nicht.

**Geprüfte Abläufe** — gesucht nach einem Entzug, der hängen bleibt, und einem Zugang, der ohne Freigabe entsteht:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Restore; Löschauftrag einer Schutzregel mit erlaubten Einträgen aus der Sicherung | Einträge sofort entfernt, Hülle bleibt bis zur Freigabe | `PRV-CT-89` |
| Dasselbe ohne Eigentum oder Löschfreigabe | abgewiesen, nicht zurückgehalten | `PRV-CT-89` |
| Unvollständig ermittelter Bedarf, öffnendes Entfernen | zurückgehalten; auch ein vorher belegtes verlangt den Beleg beim Schreiben erneut | `PRV-CT-93` |
| Schutzmaßnahme `ABSENT` auf eine Schutzregel | geleert, nicht gelöscht; gibt es nichts zu leeren, als blockiert gemeldet | `PRV-CT-93` |
| Liste `{a}` wird `{b}`, leer heißt „alle“ | ein Aufruf mit `{b}`; nie eine leere Zwischenstufe | `PRV-CT-90` |
| Mitglied a wird durch b ersetzt, das Entfernen des letzten öffnet | erst b, dann a; scheitert b, bleibt a | `PRV-CT-90` |
| Neuer Schutzwert und Wegfall des alten in einem Feld | erst Vereinigung, dann Sollmenge | `PRV-CT-90` |
| Leeren scheitert | Löschen beginnt nicht; der Auftrag ist `QUARANTINED` und gemeldet | `PRV-CT-89` |
| Nachfolgerin wird zurückgehalten, scheitert, verschwindet oder verliert ihren Bedarf | alte Hülle bleibt; ihre Einträge sind schon entzogen | `PRV-CT-91` |
| Zwei Ressourcen nennen einander als Nachfolgerin | keine wird gelöscht | `PRV-CT-91` |
| Connector setzt eine Änderung als Löschen und Neuanlegen um | Operation ohne bestandenen Nachweis nicht ausführbar | `PTC-CT-11` |
| Auftrag beim Ableiten einschränkend, im Ziel steht inzwischen etwas anderes | Operation anderer Art wird nicht gesendet, der fehlende Auftrag entsteht | `PRV-CT-92` |

**Durchdacht:**

- **Letzter Eintrag, und ein neuer kommt nicht infrage:** Entzöge das Entfernen des letzten Eintrags einen Zugriff und
  öffnete zugleich alle, wartet es unter einer Sperre. Das ist gewollt; der Auftrag ist als `HELD` sichtbar. Eine
  Fachdomäne vermeidet es, indem sie den Zugriff an einem Feld führt, das leer geschlossen ist.
- **Anlegen einer reinen Schutzregel** bleibt neutral und läuft unter der Restore-Sperre.
- **Ablösung einer Bindung** nach [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md): Die neuen Angaben
  gehören zu dem, was an einer Klasse unverändert bleiben muss, solange etwas offen ist. Unter der Restore-Sperre darf
  keine von ihnen zurückgenommen werden, sonst liefe ein gehaltenes Löschen los.
- **Vergessene Angabe:** Die heutige Regel gilt, das Löschen öffnet. Die Bibliothek kann das nicht erkennen. Die
  Anwenderdokumentation nennt die Frage je Klasse, und die Person, die die Bindung freigibt, sieht die Angaben.

## Fragen an den Operator

Keine zur Technik. Über die Änderung des Lastenhefts entscheidet er getrennt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern; die Fachdomäne löscht Schutzregeln nie | Kein Aufwand | Hüllen sammeln sich; ein Löschauftrag aus einem Fehler oder einer Sicherung öffnet sofort |
| B — Kennzeichen je Klasse, das jedes Entfernen erweiternd macht | Eine Angabe | Auch der Entzug eines erlaubten Eintrags hinge unter der Sperre; das widerspräche dem Lastenheft |
| C — Die Fachdomäne stuft jeden Auftrag über einen Port selbst ein | Kennt „die letzte Regel“ genau | Schutzentscheidung je Aufruf in fremdem Code, nicht Teil der freigegebenen Bindung, kein Orakel für die Bibliothek |
| D — Eine Aufzählung je Richtung statt der bestehenden Kennzeichen | Eine Form für Vorhandensein und Fehlen | Ändert die Bedeutung bestehender Angaben samt Voreinstellung, ohne mehr auszudrücken |
| **E — Zusätzliche Angaben mit heutiger Regel als Voreinstellung, Leeren vor dem Löschen (gewählt)** | Entzug und Öffnung getrennt; nutzt vorhandene Arten, Reihenfolge und Zustände; kein neuer Zustand oder Code | Zwei Aufrufe beim Löschen gekennzeichneter Klassen; eine vergessene Angabe bleibt unbemerkt |

## Konsequenzen

- Positiv: Ein Löschen, das öffnet, wartet auf dieselben Freigaben wie jede Erweiterung; der Entzug darin wartet nicht.
- Negativ: Beim Ersatz durch eine zweite Ressource fehlt berechtigter Zugang, bis die neue steht. Ohne Unterbrechung
  geht es mit einer Änderung derselben Ressource, oder die Fachdomäne lässt den alten Bedarf erst nach der Bestätigung
  der neuen entfallen.
- Negativ, akzeptiert: Zwischen der Prüfung der Nachfolgerin und dem Löschen kann ein Dritter sie entfernen. Das Fenster
  ist ein Aufruf lang; die nächste Bestandsaufnahme meldet es.
- Negativ, akzeptiert: Ob ein Wert einen anderen umfasst, etwa zwei Netzbereiche, erkennt die Bibliothek nicht. Sie
  entfernt den alten sofort und hält den neuen gegebenenfalls zurück.
- Folgepflicht: Typen im ersten Signaturstand von `blf-provisioning-api`, Fälle `PRV-CT-89` bis `PRV-CT-93` und
  `PTC-CT-11`, Anwenderdokumentation.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-89` bis `PRV-CT-93`, `PTC-CT-11`; `PRV-CT-04`, `PRV-CT-08`, `PRV-CT-09`, `PRV-CT-19` und `PRV-CT-26` bleiben | `make test` |
| Signaturstand | `ResourceClass`, `FieldDecl`, `RemovalEffect`, `RemovalRelease`, `releaseRemoval` in `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Gilt erst mit der Annahme; bis dahin bleibt `spec/` unverändert.

**SPEC-675 Nr. 1,** `ResourceClass` zusätzlich `absenceGrants: Boolean, memberRemovalGrants: RemovalEffect`, `FieldDecl`
zusätzlich `removalGrants: RemovalEffect, narrowToWide: List<TypedValue>`, dazu `RemovalEffect = NEVER | LAST | ALWAYS`.
Im Absatz darunter nach „Für die Fachdomäne `iam` sind alle drei `true`.“:

> `absenceGrants`, `memberRemovalGrants` und `removalGrants` sagen, ob das Fehlen oder Deaktivieren der Ressource, das
> Entfernen eines Mitglieds bzw. eines Feldwerts einen Zugang herstellt oder erweitert: `NEVER` nie, `LAST`, wenn danach
> kein Mitglied bzw. Wert bleibt, `ALWAYS` immer. Ohne Angabe gelten `false` und `NEVER`, für `iam` stets.
> `narrowToWide` ordnet Werte eines Felds mit `EXCLUSIVE` vom engsten zum weitesten, jeden höchstens einmal, sonst ist
> es leer. Eine Klasse mit `presenceGrants` und `absenceGrants` muss sich leeren lassen (SPEC-677 Nr. 1 g)): Sie hat
> entweder `membersGrant`, `memberRemovalGrants = NEVER` und freigegebenes `REMOVE_MEMBER` oder ein Feld mit `grants`
> und `removalGrants = NEVER` bei freigegebenem `UPDATE`. Ein Verstoß ist `SCHEMA_VALIDATION_FAILED`.

**SPEC-675 Nr. 2,** `RemovalRelease` zusätzlich `replacedBy: UUID?`; **Nr. 5,** `releaseRemoval(context, commandId,
resourceId: UUID, replacedBy: UUID?)`. In Nr. 2 b) am Ende:

> `replacedBy` nennt eine andere Ressource derselben Bindung als Ersatz (SPEC-677 Nr. 1 i)); eine andere ist
> `SCHEMA_VALIDATION_FAILED`. Eine erneute Löschfreigabe ersetzt die frühere samt dieser Angabe.

**SPEC-677 Nr. 1,** a) und b) statt des bisherigen Wortlauts:

> - a) **einschränkend** (`RESTRICTING`): `REMOVE_MEMBER`, `DISABLE`, `DELETE` und das Entfernen eines Feldwerts, soweit
>   nicht nach b) erweiternd, und der Wechsel eines Felds auf einen Wert, der in `narrowToWide` vor dem bisherigen
>   steht;
> - b) **erweiternd** (`EXTENDING`): `CREATE` und `ENABLE` einer Klasse mit `presenceGrants`, `ADD_MEMBER` mit
>   `membersGrant`, das Setzen oder Ändern eines Felds mit `grants` außer nach a) und die **erweiternde Entfernung**:
>   `DELETE` und `DISABLE` einer Klasse mit `absenceGrants`, `REMOVE_MEMBER` und das Entfernen eines Feldwerts nach
>   `memberRemovalGrants` bzw. `removalGrants` und, bei `ALWAYS`, der Wechsel eines Felds mit `EXCLUSIVE` außer nach a);

Nach e) neu:

> - f) **Maßstab:** Die Art einer Operation folgt aus dem Unterschied zwischen dem im Vorab-Abgleich gelesenen
>   Istzustand und dem Sollzustand. Felder mit `UNION` und Mitglieder werden je Eintrag verglichen: Der einschränkende
>   Auftrag setzt ein Feld auf die gemeinsamen Einträge von Ist und Soll, danach setzt der andere das Soll. Bliebe bei
>   `LAST` dazwischen kein Eintrag, entfällt der einschränkende Schritt, und der Wechsel ist ein erweiternder Aufruf.
>   Bei `ALWAYS` kommt zuerst die Vereinigung, dann das Soll. Ein Auftrag sendet allein Operationen seiner Art. Verlangt
>   der gelesene Istzustand eine Operation einer Art, für die in dieser `desiredVersion` kein offener Auftrag besteht,
>   legt die Bibliothek ihn an. Dieser Buchstabe gilt nicht für `iam` (d)).
> - g) **Leeren vor dem Löschen:** Wird eine Ressource einer Klasse mit `absenceGrants` gelöscht oder deaktiviert,
>   entfernt zuvor ein einschränkender Auftrag jeden Wert der Felder mit `grants` und `removalGrants = NEVER` und, bei
>   `membersGrant` und `memberRemovalGrants = NEVER`, jedes Mitglied. Er verlangt dieselben Voraussetzungen wie das
>   Löschen (SPEC-675 Nr. 2 b)) und ist `VERIFIED`, wenn das Lesen diese Inhalte nicht mehr zeigt.
> - h) **Reihenfolge erweiternder Entfernungen:** Sie stehen in ihrem Auftrag hinter allen anderen Operationen; ist eine
>   davor nicht `APPLIED`, wird keine von ihnen gesendet. Der Auftrag beginnt außerdem erst, wenn ein etwaiger neutraler
>   derselben Ressource und `desiredVersion` `VERIFIED` ist.
> - i) **Ersatz:** Nennt die Löschfreigabe `replacedBy`, beginnt das `DELETE` erst, wenn die genannte Ressource einen
>   lebenden Bedarf mit `PRESENT` und keine Sperre hat, ihr Auftrag zur aktuellen `desiredVersion` `VERIFIED` ist und
>   ein Lesen im selben Versuch ihren Sollzustand zeigt. Bis dahin wartet der Auftrag wie nach e); das Leeren nach g)
>   wartet nicht.

**SPEC-677 Nr. 2 e),** nach „ist `REMOVAL_NOT_AUTHORIZED` in `QUARANTINED`“: „, ebenso jede andere erweiternde
Entfernung ohne Vollständigkeitsbeleg“.

**SPEC-676 Nr. 1 e),** nach „Ein Entzug ist jede einschränkende Operation nach SPEC-677 Nr. 1 a).“:

> Eine erweiternde Entfernung (SPEC-677 Nr. 1 b)) wird wie ein Entzug belegt oder als gefolgert zurückgehalten, verlangt
> den Beleg aber wie das Löschen nach (3) auch beim Schreibaufruf; (2) gilt für sie nicht. Der Wechsel auf einen engeren
> Wert, den ein geführter Bedarf nennt, ist keine gefolgerte Entfernung.

**SPEC-676 Nr. 3,** nach dem ersten Absatz:

> Eine erweiternde Entfernung gehört nicht zum einschränkenden Teil: Eine Schutzmaßnahme mit `ABSENT` oder `DISABLE`
> leert eine Ressource nach SPEC-677 Nr. 1 g), löscht oder deaktiviert sie aber erst, wenn weder Konflikt noch
> Erweiterungssperre besteht. Gibt es nichts zu leeren, ist sie bis dahin `PROTECTIVE_MEASURE_BLOCKED`.

**SPEC-679 Nr. 1,** statt „`RESTORE` erzeugt einen Auftrag zur bestätigten `desiredVersion`“:

> `RESTORE` erzeugt je Art höchstens einen Auftrag zur bestätigten `desiredVersion`, eingestuft nach SPEC-677 Nr. 1 f)

**SPEC-680 Nr. 2,** nach dem ersten Satz, **allein mit der Änderung des Lastenhefts:**

> Für eine erweiternde Entfernung gilt das ebenso; Eigentum, Löschfreigabe und Vollständigkeitsbeleg prüft die
> Bibliothek davor (SPEC-677 Nr. 2 e)), und ihr Fehlen ist eine Abweisung.

Ohne diese Änderung lautet der Zusatz: „Eine erweiternde Entfernung läuft wie ein einschränkender Auftrag.“ und
`PRV-CT-89` prüft das.

**SPEC-675 Nr. 7 b),** wenn die Ablösung einer Zielbindung angenommen ist: (1) vergleicht zusätzlich `absenceGrants`,
`memberRemovalGrants`, `removalGrants` und `narrowToWide`; (6) gilt auch, wenn eine der ersten drei auf einen Wert
weiter vorn in `NEVER`, `LAST`, `ALWAYS` bzw. von `true` auf `false` wechselt oder `narrowToWide` sich ändert.

**SPEC-682 Nr. 1,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-89` | j) | Klasse mit `absenceGrants` und Feld `rules` (`UNION`, `grants`, `NEVER`), Klasse ohne Angabe; Restore mit Angabe, je ein offener Löschauftrag mit Eigentum und Löschfreigabe. Die Einträge der ersten sind sofort entfernt und verifiziert, ihr `DELETE` ist `HELD` ohne Versuchsverbrauch und läuft nach der Freigabe; die zweite ist sofort gelöscht. Ohne Eigentum `OWNERSHIP_MISSING`, ohne Löschfreigabe `REMOVAL_NOT_AUTHORIZED`, nie `HELD`, nichts geleert. Leeren `REJECTED`: `QUARANTINED`, kein `DELETE`. Ohne Restore: Leeren vor Löschen. `DISABLE` ebenso |
| `PRV-CT-90` | e), f) | Je mit Journal des Fake-Connectors: Feld mit `LAST`, `{a}` nach `{b}`: genau ein Aufruf mit `{b}`; `{a, c}` nach `{b, c}`: erst `{c}`, dann `{b, c}`. Feld mit `ALWAYS`, `{a}` nach `{b}`: erst `{a, b}`, dann `{b}`. Mitglieder mit `LAST`, a durch b ersetzt: `ADD_MEMBER` vor `REMOVE_MEMBER`; `ADD_MEMBER` `REJECTED`: kein `REMOVE_MEMBER`, Teilwirkung erfasst, keine Kompensation. Neutraler Auftrag nicht `VERIFIED`, auch `DISCARDED`: keine erweiternde Entfernung |
| `PRV-CT-91` | c), e) | Löschfreigabe mit `replacedBy`: alte Ressource sofort geleert; `DELETE` erst nach `VERIFIED` der neuen und einem Lesen, das ihr Soll zeigt. Neue `HELD`, `QUARANTINED`, im Ziel entfernt, ohne lebenden Bedarf oder gegenseitig genannt: kein `DELETE`, kein Versuch verbraucht. Neue Löschfreigabe mit anderer Nachfolgerin: läuft. Ressource einer anderen Bindung und die Ressource selbst: `SCHEMA_VALIDATION_FAILED` |
| `PRV-CT-92` | h), j) | Abweichung unter Restore-Sperre mit `RESTORE`: zusätzlicher Eintrag eines Felds mit `grants` wird sofort entfernt, ein fehlender bleibt `HELD`; Feld mit `narrowToWide` `[DENY, ALLOW]`, Ist `ALLOW`, Soll `DENY`: läuft sofort, umgekehrt `HELD`, Wert außerhalb der Liste `HELD`. Ein Auftrag wird einschränkend abgeleitet, vor dem Lesen ändert der Test den Istzustand so, dass die Operation erweitert: nicht gesendet, ein erweiternder Auftrag entsteht |
| `PRV-CT-93` | c), e), i) | Ohne Vollständigkeitsbeleg entsteht keine erweiternde Entfernung; fällt er zwischen Ableitung und Schreibaufruf weg, `REMOVAL_NOT_AUTHORIZED`. Schutzmaßnahme `ABSENT` neben einem Bedarf mit `PRESENT`: geleert, kein `DELETE`; ohne leerbaren Inhalt `PROTECTIVE_MEASURE_BLOCKED`; nach Entfall des Bedarfs läuft das `DELETE`. Vorlage einer Klasse mit `presenceGrants` und `absenceGrants` ohne Weg zum Leeren, mit doppeltem Wert in `narrowToWide` oder mit `narrowToWide` an `UNION`: `SCHEMA_VALIDATION_FAILED`. Für `iam` bleiben Einstufung und Reihenfolge aller bestehenden Fälle |

**SPEC-682 Nr. 2,** neuer Fall:

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-11` | `UPDATE`, `ADD_MEMBER` und `REMOVE_MEMBER` an einer Klasse mit `absenceGrants` oder einem Inhalt mit `LAST` oder `ALWAYS`; das Ziel wird während des Aufrufs beobachtet | Zu keinem Zeitpunkt fehlt das Objekt oder ein Eintrag, der vor und nach dem Aufruf besteht, und ein ersetztes Feld ist nie leer; sonst gilt die Operation für diese Klasse als nicht nachgewiesen (`CAPABILITY_MISSING`) |

**Sicht:** [ARC-222](../../../spec/architecture.md#arc-222), Ablauf, zwei Sätze: „Erweitert das Entfernen einer
Ressource nach Angabe der Fachdomäne einen Zugang, entfernt die Bibliothek zuerst, was die Ressource gewährt, und
behandelt das Löschen als Erweiterung. Ein Ersatz steht nachweislich im Ziel, bevor sie die alte Ressource löscht.“

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Öffnendes Löschen | `DELETE` bzw. `DISABLE` mit `absenceGrants` als einschränkend eingestuft | `PRV-CT-89` |
| Voreinstellung | Klasse ohne Angabe wird zurückgehalten | `PRV-CT-89` |
| Entzug hängt nicht | Leeren fehlt; Leeren im erweiternden Auftrag | `PRV-CT-89` |
| Abweisen vor Zurückhalten | `HELD` vor der Prüfung von Eigentum oder Löschfreigabe; Leeren ohne Löschfreigabe | `PRV-CT-89` |
| Letzter Eintrag | Schnittmenge auch, wenn sie leer ist; `LAST` wie `NEVER`; `LAST` wie `ALWAYS` | `PRV-CT-90` |
| Reihenfolge | Entfernung zuerst; Entfernung trotz gescheiterter Operation; `DISCARDED` des neutralen Auftrags genügt | `PRV-CT-90` |
| Ersatz | je Bedingung aus Nr. 1 i): Prüfung fehlt; Leeren wartet mit | `PRV-CT-91` |
| Verengen | `UNION` als Ganzes verglichen; Rangfolge nicht gelesen oder umgekehrt; Art allein aus der Ableitung | `PRV-CT-92` |
| Beleg | erweiternde Entfernung ohne Beleg abgeleitet; Beleg beim Schreiben nicht geprüft | `PRV-CT-93` |
| Schutzmaßnahme | `DELETE` unter Konflikt; keine Meldung ohne leerbaren Inhalt | `PRV-CT-93` |
| Vorlage | je Regel aus Nr. 1: Prüfung fehlt | `PRV-CT-93` |
| Atomarer Aufruf | Fake-Connector löscht und legt neu an | `PTC-CT-11` |

**Gesucht nach** `presenceGrants`, `membersGrant`, `grants`, `RESTRICTING`, „einschränkend“, „Entfernen eines
Feldwerts“, `onLastDemand`, `RemovalRelease`, `ABSENT`, `DISABLE`, „laufen sofort“ und „läuft sofort“ in Lastenheft und
Spezifikation. Gelesen und mit ihrem Ausgang: `SPEC-674` Nr. 3 (`kind`, `RestrictionLedger`) — bleibt, die Typen ändern
sich nur nach diesem Entwurf; `SPEC-675` Nr. 1, 2 und 5, `SPEC-676` Nr. 1 e) und 3, `SPEC-677` Nr. 1 und 2 e),
`SPEC-679` Nr. 1, `SPEC-680` Nr. 2, `SPEC-682` — geändert; `SPEC-677` Nr. 1 d) und e), Nr. 3 und 4, `SPEC-680` Nr. 1, 3
und 4 — bleiben; `SPEC-137` Nr. 11 e) bis g) — bleibt, dort ist „Ersetzen Entfernen und Schreiben“ und die Änderung
eines einschränkenden Felds schon ein neues Recht, f) folgt derselben Linie; `SPEC-988` Nr. 3 — bleibt, gilt `iam`; die
Schutzoperationen der externen Zugriffsentscheidung sind ein anderer Gegenstand.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet eine Regelart, bei der dieselbe Klasse je Ressource verschieden wirkt und sich nicht in
zwei Klassen trennen lässt; oder ein Löschen ohne Angabe hat im Betrieb einen Zugang geöffnet, jeweils festgehalten als
Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open NET | unabhängig entscheidbar von [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md); die Wirkung unter der Restore-Sperre setzt eine Änderung von [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) voraus |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
