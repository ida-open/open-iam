# ADR-0171: Entfernen, das einen Zugang erweitert

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), f), i),
j), l), [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) — ergänzt, kein Teil davon abgelöst: Sie entscheidet
nicht, ob ein Entfernen erweitern kann

**Schärft:**
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1 und Nr. 7 b),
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
  Festlegung darf das entscheiden; der Textvorschlag dazu liegt als eigene Änderung des Lastenhefts vor. Diese ADR setzt
  dessen Freigabe voraus.

## Entscheidung

Wir wählen **eine Angabe der Fachdomäne je Klasse und Feld, ob ein Wegfall einen Zugang erweitert. Ein so
gekennzeichnetes Entfernen ist erweiternd; vor dem Löschen entzieht die Bibliothek sofort, was die Ressource an Zugang
gewährt**.

1. **Drei Angaben.** Je Klasse, ob ihr Fehlen oder Deaktivieren einen Zugang erweitert; für Mitglieder und je Feld, ob
   ein Wegfall das nie, nur beim letzten Eintrag oder immer tut. Die erste muss jede Fachdomäne machen; ohne die beiden
   anderen gilt „nie“, die heutige Regel. Sie gehören zur Klasse und werden mit der Zielbindung freigegeben. Wer zwei
   Arten von Regeln unterscheiden muss, führt zwei Klassen.
2. **Erst leeren, dann löschen.** Eine Regel kann zugleich etwas erlauben und durch ihr Bestehen schützen. Hielte man
   ihr Löschen ganz zurück, hinge der Entzug mit. Deshalb entfernt zuerst ein einschränkender Auftrag ihre
   berechtigenden Werte und Mitglieder; er läuft sofort. Das Löschen der leeren Hülle folgt als erweiternder Auftrag.
3. **Kein Weg, kein Schreiben.** Eine Klasse, deren Fehlen einen Zugang erweitert, muss sich mit den freigegebenen
   Operationen leeren lassen. Sonst wird die Bindung bei der Vorlage abgewiesen: Das Leeren scheiterte, und die
   Ressource ließe sich nie löschen.
4. **Öffnendes zuletzt.** Innerhalb einer Ressource steht ein öffnendes Entfernen hinter allem anderen und läuft nur,
   wenn das gelungen ist.
5. **Ersatz.** Der erste Weg ist die Änderung derselben Ressource in einem Aufruf. Braucht der Ersatz eine zweite
   Ressource, lässt die Fachdomäne den alten Bedarf erst entfallen und gibt die Löschung erst frei, wenn der Auftrag der
   neuen `VERIFIED` ist; das zeigt ihr die Lesesicht. Bis dahin bleibt die alte unverändert, und berechtigter Zugang ist
   nicht unterbrochen. Scheitert die neue, bleibt es dabei.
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
| Schutzmaßnahme `ABSENT` auf eine Schutzregel | geleert, nicht gelöscht; bleibt danach etwas Berechtigendes oder gab es nichts zu leeren, als blockiert gemeldet | `PRV-CT-93` |
| Schutzmaßnahme gegen das einzige Mitglied, dessen Entfernen alle zulässt | wartet unter jeder Sperre und ist als blockiert gemeldet | `PRV-CT-93` |
| Liste `{a, b}` wird `{c}` oder leer, leer heißt „alle“, unter einer Sperre | einer von beiden sofort entzogen, der letzte wartet | `PRV-CT-90` |
| Liste `{a}` wird `{b}`, leer heißt „alle“ | ein Aufruf mit `{b}`; nie eine leere Zwischenstufe | `PRV-CT-90` |
| Mitglied a wird durch b ersetzt, das Entfernen des letzten öffnet | erst b, dann a; scheitert b, bleibt a | `PRV-CT-90` |
| Neuer Schutzwert und Wegfall des alten in einem Feld | erst Vereinigung, dann Sollmenge | `PRV-CT-90` |
| Leeren scheitert | Löschen beginnt nicht; der Auftrag ist `QUARANTINED` und gemeldet | `PRV-CT-89` |
| Ersatz durch eine zweite Ressource, die neue scheitert oder wartet | die Fachdomäne gibt das Löschen nicht frei; die alte bleibt ganz bestehen | `PRV-CT-89` |
| Übernommene Ressource mit nicht verwaltetem Feld | das Verwaltete wird geleert, das Löschen läuft | `PRV-CT-93` |
| Connector setzt eine Änderung als Löschen und Neuanlegen um | Operation ohne bestandenen Nachweis nicht ausführbar | `PTC-CT-11` |
| Auftrag beim Ableiten einschränkend, im Ziel steht inzwischen etwas anderes | Operation anderer Art wird nicht gesendet, der fehlende Auftrag entsteht | `PRV-CT-92` |

**Durchdacht:**

- **Letzter Eintrag, und ein neuer kommt nicht infrage:** Entzöge das Entfernen des letzten Eintrags einen Zugriff und
  öffnete zugleich alle, wartet es unter einer Sperre. Das gilt für genau einen Eintrag; alle anderen werden sofort
  entzogen. Es ist gewollt, denn sofort auszuführen hieße, statt eines Zugriffs alle zuzulassen. Der Auftrag ist als
  `HELD` sichtbar. Eine Fachdomäne vermeidet es, indem sie den Zugriff an einem Feld führt, das leer geschlossen ist.
- **Anlegen einer reinen Schutzregel** bleibt neutral und läuft unter der Restore-Sperre.
- **Ablösung einer Bindung** nach [ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md): Die neuen Angaben
  gehören zu dem, was an einer Klasse unverändert bleiben muss, solange etwas offen ist. Unter der Restore-Sperre darf
  keine von ihnen zurückgenommen werden, sonst liefe ein gehaltenes Löschen los.
- **Vergessene oder falsche Angabe:** Ob das Fehlen einer Ressource öffnet, muss jede Fachdomäne je Klasse sagen;
  vergessen lässt es sich nicht. Bei Mitgliedern und Feldern gilt ohne Angabe die heutige Regel. Eine falsche Angabe
  kann die Bibliothek nicht erkennen. Die Person, die die Bindung freigibt, sieht alle Angaben.

## Fragen an den Operator

Keine zur Technik. Voraussetzung war seine Freigabe der Änderung des Lastenhefts, über die er getrennt entschieden hat
(**2026-12-23: ja**, Lastenheft 0.119.0). Vorgelegt war: Darf nach einem Restore ein Löschen oder Entfernen auf die
Freigabe warten, wenn die Fachdomäne festgelegt hat, dass es einen Zugang öffnet, auch wenn damit im Einzelfall ein
Entzug wartet? Lehnt er ab, wird diese ADR nicht angenommen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern; die Fachdomäne löscht Schutzregeln nie | Kein Aufwand | Hüllen sammeln sich; ein Löschauftrag aus einem Fehler oder einer Sicherung öffnet sofort |
| B — Kennzeichen je Klasse, das jedes Entfernen erweiternd macht | Eine Angabe | Auch der Entzug eines erlaubten Eintrags hinge unter der Sperre; das widerspräche dem Lastenheft |
| C — Die Fachdomäne stuft jeden Auftrag über einen Port selbst ein | Kennt „die letzte Regel“ genau | Schutzentscheidung je Aufruf in fremdem Code, nicht Teil der freigegebenen Bindung, kein Orakel für die Bibliothek |
| D — Eine Aufzählung je Richtung statt der bestehenden Kennzeichen | Eine Form für Vorhandensein und Fehlen | Ändert die Bedeutung bestehender Angaben samt Voreinstellung, ohne mehr auszudrücken |
| **E — Zusätzliche Angaben je Klasse und Feld, Leeren vor dem Löschen (gewählt)** | Entzug und Öffnung getrennt; nutzt vorhandene Arten, Reihenfolge und Zustände; kein neuer Zustand oder Code | Zwei Aufrufe beim Löschen gekennzeichneter Klassen; eine falsche Angabe bleibt unbemerkt |
| F — Wie E, dazu nennt die Löschfreigabe eine Nachfolgerin, auf die das Löschen wartet | Die Bibliothek hält die Reihenfolge beim Ersatz ein | Das Warten hat keine Grenze, wenn die neue nie steht; ohne Löschfreigabe wird ohnehin weder geleert noch gelöscht |

## Konsequenzen

- Positiv: Ein Löschen, das öffnet, wartet auf dieselben Freigaben wie jede Erweiterung; der Entzug darin wartet nicht.
- Negativ, akzeptiert: Die Reihenfolge beim Ersatz durch eine zweite Ressource hält die Fachdomäne ein, nicht die
  Bibliothek. Wartet das Löschen danach unter einer Sperre, prüft vor deren Ende niemand die neue erneut.
- Negativ, akzeptiert: Ob ein Wert einen anderen umfasst, etwa zwei Netzbereiche, erkennt die Bibliothek nicht. Sie
  entfernt den alten sofort und hält den neuen gegebenenfalls zurück.
- Folgepflicht: Typen im ersten Signaturstand von `blf-provisioning-api`, Fälle `PRV-CT-89`, `PRV-CT-90`, `PRV-CT-92`,
  `PRV-CT-93` und `PTC-CT-11`, Anwenderdokumentation mit dem Weg für den Ersatz.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-89`, `PRV-CT-90`, `PRV-CT-92`, `PRV-CT-93`, `PTC-CT-11`; `PRV-CT-04`, `PRV-CT-08`, `PRV-CT-09`, `PRV-CT-19` und `PRV-CT-26` bleiben | `make test` |
| Signaturstand | `ResourceClass` mit `absenceGrants` ohne Voreinstellung, `FieldDecl`, `RemovalEffect` in `blf-provisioning-api` | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text. Dabei gilt für den Auftrag nach
`SPEC-677` Nr. 1 f), dass unter der Erweiterungssperre allein ein einschränkender entsteht, und die Zeile
`REMOVAL_NOT_AUTHORIZED` in `SPEC-681` nennt auch die übrigen erweiternden Entfernungen.

**SPEC-675 Nr. 1,** `ResourceClass` zusätzlich `absenceGrants: Boolean, memberRemovalGrants: RemovalEffect`, `FieldDecl`
zusätzlich `removalGrants: RemovalEffect, narrowToWide: List<TypedValue>`, dazu `RemovalEffect = NEVER | LAST | ALWAYS`.
Im Absatz darunter nach „Für die Fachdomäne `iam` sind alle drei `true`.“:

> `absenceGrants`, `memberRemovalGrants` und `removalGrants` sagen, ob das Fehlen oder Deaktivieren der Ressource, das
> Entfernen eines Mitglieds bzw. eines Feldwerts einen Zugang herstellt oder erweitert: `NEVER` nie, `LAST`, wenn danach
> kein Mitglied bzw. Wert bleibt, `ALWAYS` immer. `absenceGrants` ist anzugeben; ohne Angabe gilt für die beiden anderen
> `NEVER`. Für `iam` gelten stets `false` und `NEVER`. `narrowToWide` ordnet Werte eines Felds mit `EXCLUSIVE` vom
> engsten zum weitesten, jeden höchstens einmal, sonst ist es leer. Eine Klasse mit `absenceGrants` muss sich leeren
> lassen (SPEC-677 Nr. 1 g)): Hat sie ein Feld mit `grants` und `removalGrants = NEVER`, ist `UPDATE` freigegeben; hat
> sie `membersGrant` und `memberRemovalGrants = NEVER`, ist `REMOVE_MEMBER` freigegeben. Mit `presenceGrants` hat sie
> außerdem mindestens eines von beiden. Ein Verstoß ist `SCHEMA_VALIDATION_FAILED`.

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
>   `LAST` dazwischen kein Eintrag, lässt der einschränkende Schritt genau einen der gelesenen Einträge stehen,
>   vorzugsweise einen, den keine Schutzmaßnahme entfernt, sonst den in der Zeichenfolge kleinsten; gibt es nur einen,
>   entfällt der Schritt. Den letzten Eintrag entfernt erst der erweiternde Auftrag, bei einem Feld in dem Aufruf, der
>   das Soll setzt. Bei `ALWAYS` kommt zuerst die Vereinigung, dann das Soll. Ein Auftrag sendet allein Operationen
>   seiner Art. Verlangt der gelesene Istzustand eine Operation einer Art, für die in dieser `desiredVersion` kein
>   offener Auftrag besteht, legt die Bibliothek ihn an. Dieser Buchstabe gilt nicht für `iam` (d)).
> - g) **Leeren vor dem Löschen:** Wird eine Ressource einer Klasse mit `absenceGrants` gelöscht oder deaktiviert,
>   entfernt zuvor ein einschränkender Auftrag jeden Wert der verwalteten Felder mit `grants` und `removalGrants =
>   NEVER` und, bei `membersGrant` und `memberRemovalGrants = NEVER`, bei verwalteten Mitgliedern jedes Mitglied. Ein
>   nicht verwalteter Inhalt bleibt bis zum Löschen. Er verlangt dieselben Voraussetzungen wie das Löschen (SPEC-675 Nr.
>   2 b)) und ist `VERIFIED`, wenn das Lesen diese Inhalte nicht mehr zeigt.
> - h) **Reihenfolge erweiternder Entfernungen:** Sie stehen in ihrem Auftrag hinter allen anderen Operationen; ist eine
>   davor nicht `APPLIED`, wird keine von ihnen gesendet. Der Auftrag beginnt außerdem erst, wenn ein etwaiger neutraler
>   derselben Ressource und `desiredVersion` `VERIFIED` ist.

**SPEC-677 Nr. 2 e),** nach „ist `REMOVAL_NOT_AUTHORIZED` in `QUARANTINED`“: „, ebenso jede andere erweiternde
Entfernung ohne Vollständigkeitsbeleg“.

**SPEC-676 Nr. 1 e),** nach „Ein Entzug ist jede einschränkende Operation nach SPEC-677 Nr. 1 a).“:

> Eine erweiternde Entfernung (SPEC-677 Nr. 1 b)) wird wie ein Entzug belegt oder als gefolgert zurückgehalten, verlangt
> den Beleg aber wie das Löschen nach (3) auch beim Schreibaufruf; (2) gilt für sie nicht. Der Wechsel auf einen engeren
> Wert, den ein geführter Bedarf nennt, ist keine gefolgerte Entfernung.

**SPEC-676 Nr. 3,** nach dem ersten Absatz:

> Eine erweiternde Entfernung gehört nicht zum einschränkenden Teil: Eine Schutzmaßnahme mit `ABSENT` oder `DISABLE`
> leert eine Ressource nach SPEC-677 Nr. 1 g), löscht oder deaktiviert sie aber erst, wenn weder Konflikt noch
> Erweiterungssperre besteht. Verlangt eine Schutzmaßnahme eine erweiternde Entfernung, die eine Sperre gleich welcher
> Art zurückhält oder die nach einer gescheiterten Operation nicht gesendet wird, ist sie bis zur Ausführung
> `PROTECTIVE_MEASURE_BLOCKED`, je `desiredVersion` einmal gemeldet. Ausgenommen ist allein das Löschen oder
> Deaktivieren einer Ressource, die nach dem Leeren keinen Wert eines Felds mit `grants` und bei `membersGrant` kein
> Mitglied mehr hat, sofern vorher etwas zu leeren war.

**SPEC-679 Nr. 1,** statt „`RESTORE` erzeugt einen Auftrag zur bestätigten `desiredVersion`“:

> `RESTORE` erzeugt je Art höchstens einen Auftrag zur bestätigten `desiredVersion`, eingestuft nach SPEC-677 Nr. 1 f)

**SPEC-680 Nr. 2,** nach dem ersten Satz:

> Für eine erweiternde Entfernung gilt das ebenso; Eigentum, Löschfreigabe und Vollständigkeitsbeleg prüft die
> Bibliothek davor (SPEC-677 Nr. 2 e)), und ihr Fehlen ist eine Abweisung.

**SPEC-675 Nr. 7 b):** (1) vergleicht zusätzlich `absenceGrants`,
`memberRemovalGrants`, `removalGrants` und `narrowToWide`; (6) gilt auch, wenn eine der ersten drei auf einen Wert
weiter vorn in `NEVER`, `LAST`, `ALWAYS` bzw. von `true` auf `false` wechselt oder `narrowToWide` sich ändert.

**SPEC-682 Nr. 1,** neue Fälle:

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-89` | j) | Klasse mit `absenceGrants` und Feld `rules` (`UNION`, `grants`, `NEVER`), Klasse mit `absenceGrants = false`; Restore mit Angabe, je ein offener Löschauftrag mit Eigentum und Löschfreigabe. Die Einträge der ersten sind sofort entfernt und verifiziert, ihr `DELETE` ist `HELD` ohne Versuchsverbrauch und läuft nach der Freigabe; die zweite ist sofort gelöscht. Ohne Eigentum `OWNERSHIP_MISSING`, ohne Löschfreigabe `REMOVAL_NOT_AUTHORIZED`, nie `HELD`, nichts geleert. Leeren `REJECTED`: `QUARANTINED`, kein `DELETE`. Ohne Restore: Leeren vor Löschen. `DISABLE` ebenso. Ersatz: Neue Ressource `HELD`, Bedarf der alten entfallen, keine Löschfreigabe: die alte bleibt mit allen Einträgen; nach `VERIFIED` der neuen und der Freigabe geleert und gelöscht |
| `PRV-CT-90` | e), f) | Je mit Journal des Fake-Connectors: Feld mit `LAST`, `{a}` nach `{b}`: genau ein Aufruf mit `{b}`; `{a, c}` nach `{b, c}`: erst `{c}`, dann `{b, c}`. Feld mit `ALWAYS`, `{a}` nach `{b}`: erst `{a, b}`, dann `{b}`. Mitglieder mit `LAST`, a durch b ersetzt: `ADD_MEMBER` vor `REMOVE_MEMBER`; `ADD_MEMBER` `REJECTED`: kein `REMOVE_MEMBER`, Teilwirkung erfasst, keine Kompensation. Neutraler Auftrag nicht `VERIFIED`, auch `DISCARDED`: keine erweiternde Entfernung. Unter der Restore-Sperre `{a, b}` nach `{c}` und nach leer: sofort ein Aufruf mit einem der beiden, der Rest `HELD`; ebenso bei Mitgliedern mit `LAST` |
| `PRV-CT-92` | h), j) | Abweichung unter Restore-Sperre mit `RESTORE`: zusätzlicher Eintrag eines Felds mit `grants` wird sofort entfernt, ein fehlender bleibt `HELD`; Feld mit `narrowToWide` `[DENY, ALLOW]`, Ist `ALLOW`, Soll `DENY`: läuft sofort, umgekehrt `HELD`, Wert außerhalb der Liste `HELD`. Ein Auftrag wird einschränkend abgeleitet, vor dem Lesen ändert der Test den Istzustand so, dass die Operation erweitert: nicht gesendet, ein erweiternder Auftrag entsteht |
| `PRV-CT-93` | c), e), i) | Ohne Vollständigkeitsbeleg entsteht keine erweiternde Entfernung; fällt er zwischen Ableitung und Schreibaufruf weg, `REMOVAL_NOT_AUTHORIZED`. Schutzmaßnahme `ABSENT` neben einem Bedarf mit `PRESENT`: geleert, kein `DELETE`; ohne leerbaren Inhalt `PROTECTIVE_MEASURE_BLOCKED`; nach Entfall des Bedarfs läuft das `DELETE`. Schutzmaßnahme gegen das einzige Mitglied bei `LAST`, je unter Restore-Sperre, Erweiterungssperre und der Sperre der Bindung: Mitglied bleibt, einmal `PROTECTIVE_MEASURE_BLOCKED`; nach dem Ende der Sperre entfernt. Ohne das Zurückhalten je Bindung entfällt der dritte Teilfall. `absenceGrants` ohne `presenceGrants`, Feld mit `grants` und `NEVER`, `UPDATE` nicht freigegeben: `SCHEMA_VALIDATION_FAILED`; übernommene Ressource mit nicht verwaltetem Feld: Das Löschen läuft. Vorlage einer Klasse mit `presenceGrants` und `absenceGrants` ohne Weg zum Leeren, mit doppeltem Wert in `narrowToWide` oder mit `narrowToWide` an `UNION`: `SCHEMA_VALIDATION_FAILED`. Für `iam` bleiben Einstufung und Reihenfolge aller bestehenden Fälle |

**SPEC-682 Nr. 2,** neuer Fall:

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-11` | `UPDATE`, `ADD_MEMBER` und `REMOVE_MEMBER` an einer Klasse mit `absenceGrants` oder einem Inhalt mit `LAST` oder `ALWAYS`; das Ziel wird während des Aufrufs beobachtet | Zu keinem Zeitpunkt fehlt das Objekt oder ein Eintrag, der vor und nach dem Aufruf besteht, und ein ersetztes Feld ist nie leer; sonst gilt die Operation für diese Klasse als nicht nachgewiesen (`CAPABILITY_MISSING`) |

**Sicht:** [ARC-222](../../../spec/architecture.md#arc-222), Ablauf, ein Satz: „Erweitert das Entfernen einer
Ressource nach Angabe der Fachdomäne einen Zugang, entfernt die Bibliothek zuerst, was die Ressource gewährt, und
behandelt das Löschen als Erweiterung.“

**Rote Mutationen für den Bau:**

| Zelle | Mutation | rot |
|---|---|---|
| Öffnendes Löschen | `DELETE` bzw. `DISABLE` mit `absenceGrants` als einschränkend eingestuft | `PRV-CT-89` |
| Andere Klassen | Klasse mit `absenceGrants = false` wird zurückgehalten; `absenceGrants` erhält eine Voreinstellung | `PRV-CT-89`, `make port-signaturen-check` |
| Entzug hängt nicht | Leeren fehlt; Leeren im erweiternden Auftrag | `PRV-CT-89` |
| Abweisen vor Zurückhalten | `HELD` vor der Prüfung von Eigentum oder Löschfreigabe; Leeren ohne Löschfreigabe | `PRV-CT-89` |
| Letzter Eintrag | Schnittmenge auch, wenn sie leer ist; `LAST` wie `NEVER`; `LAST` wie `ALWAYS`; der einschränkende Schritt entfällt bei mehreren Einträgen | `PRV-CT-90` |
| Reihenfolge | Entfernung zuerst; Entfernung trotz gescheiterter Operation; `DISCARDED` des neutralen Auftrags genügt | `PRV-CT-90` |
| Ersatz | Leeren oder Löschen ohne Löschfreigabe, sobald der Bedarf entfallen ist | `PRV-CT-89` |
| Verengen | `UNION` als Ganzes verglichen; Rangfolge nicht gelesen oder umgekehrt; Art allein aus der Ableitung | `PRV-CT-92` |
| Beleg | erweiternde Entfernung ohne Beleg abgeleitet; Beleg beim Schreiben nicht geprüft | `PRV-CT-93` |
| Schutzmaßnahme | `DELETE` unter Konflikt; keine Meldung ohne leerbaren Inhalt; Meldung nur bei `ABSENT`; keine Meldung bei `HELD` | `PRV-CT-93` |
| Nicht verwalteter Inhalt | Leeren verlangt ihn mit | `PRV-CT-93` |
| Vorlage | je Regel aus Nr. 1: Prüfung fehlt; Prüfung nur mit `presenceGrants` | `PRV-CT-93` |
| Atomarer Aufruf | Fake-Connector löscht und legt neu an | `PTC-CT-11` |

**Gesucht nach** `presenceGrants`, `membersGrant`, `grants`, `RESTRICTING`, „einschränkend“, „Entfernen eines
Feldwerts“, `onLastDemand`, `RemovalRelease`, `ABSENT`, `DISABLE`, „laufen sofort“ und „läuft sofort“ in Lastenheft und
Spezifikation. Gelesen und mit ihrem Ausgang: `SPEC-674` Nr. 3 (`kind`, `RestrictionLedger`) — bleibt, die Typen ändern
sich nur nach diesem Entwurf; `SPEC-675` Nr. 2 und 5 — bleiben, ohne Löschfreigabe wird weder geleert noch gelöscht;
`SPEC-675` Nr. 1 und 7 b), `SPEC-676` Nr. 1 e) und 3, `SPEC-677` Nr. 1 und 2 e), `SPEC-679` Nr. 1, `SPEC-680` Nr. 2,
`SPEC-682` — geändert; `SPEC-677` Nr. 1 d) und e), Nr. 3 und 4, `SPEC-680` Nr. 1, 3 und 4 — bleiben; `SPEC-137` Nr. 11
e) bis g) — bleibt, dort ist „Ersetzen Entfernen und Schreiben“ und die Änderung eines einschränkenden Felds schon ein
neues Recht, f) folgt derselben Linie; `SPEC-988` Nr. 3 — bleibt, gilt `iam`; die Schutzoperationen der externen
Zugriffsentscheidung sind ein anderer Gegenstand.

## Re-Evaluierungs-Trigger

Eine nutzende Fachdomäne meldet eine Regelart, bei der dieselbe Klasse je Ressource verschieden wirkt und sich nicht in
zwei Klassen trennen lässt; oder ein Löschen mit falscher Angabe hat im Betrieb einen Zugang geöffnet, jeweils
festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist ein Anliegen der externen Fachdomäne Open NET | setzt eine Änderung von [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) voraus |
| 2026-12-23 | Accepted durch den Operator, zusammen mit der Änderung von [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) im Lastenheft 0.119.0 | „Fragen an den Operator“ |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
