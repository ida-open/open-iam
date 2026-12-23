# Review-Report: ADR-0205, verlorene Kennung — 2026-12-23

**Review-Art:** Design — Entscheidung, Entwurf der Spezifikation und des Lastenhefts vor der Vorlage.

**Gegenstand:** [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) in `44ff79540` auf
dem Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) und
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) samt Kriterien
- SPEC-675 Nr. 1, 2, 4 bis 7; SPEC-677 Nr. 1 bis 5; SPEC-678 Nr. 1 und 2; SPEC-679 Nr. 1, 3, 4; SPEC-682
- [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) und
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (angenommen),
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) in `6d4deb52c` (`Proposed`)

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

„G“ ist der gemeinsame Teil (`identityUnproven`, `releaseOwnership` abgewiesen).

| ID | Teil | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| F-1 | G | MEDIUM, blockiert | Der gemeinsame Teil hat keine Frage. Er schränkt eine angenommene Operation ein und gilt auch ohne A und B, denn die Falle besteht heute. Sagt der Operator zweimal Nein, ist offen, ob sie geschlossen wird | [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md); `modul-04-adrs.md` | Frage an den Operator | ja, am Text | Frage unvollständig |
| F-2 | A | MEDIUM, blockiert | `expectedIdentity` liefert den Wert auch, wenn ein Bestandslauf das eigene Objekt unter anderem Namen gezeigt hat. Ablauf: Eine Regel wird samt Beschreibung von Platz 10 auf 20 verschoben, auf 10 entsteht eine fremde. Die Person trägt den Wert dort ein, der Entzug trifft die fremde und gilt als `VERIFIED`; der Zugang auf 20 bleibt offen. B, `releaseOwnership` und `confirmAbsence` weisen diesen Fall ab, A nicht und ohne Begründung | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i); SPEC-675 Nr. 4 e) | Entwurf zu SPEC-675 Nr. 4 f), `PRV-CT-191` | ja, `PRV-CT-191` | Schutz fehlt an einer von mehreren gleichen Stellen |
| F-3 | B | MEDIUM, blockiert | Die Anpassung des Lastenhefts ist unvollständig und an einer Stelle falsch. **Fehlt:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) („umgehen keine Schutzgrenzen“) nennt die ADR selbst als Hindernis, ändert es aber nicht; i) verlangt den Eigentumsnachweis und weist „nicht sicher bestimmbare Änderungen“ ab; „Negative (mehrdeutig)“ und „Negative (aktuelle Schutzfakten)“ verbieten das Schreiben bei widersprüchlichem Befund, also auch bei abweichendem Wert. **Falsch:** Die Ausnahme in [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) erlaubt den Entzug an Fremdbestand. Nach j) ist das Objekt mehrdeutig, nicht fremd, und [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) d) lässt an fremden allein die Erstübernahme zu | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), h), i); [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), d) | §Lastenheft | ja, am Text | Widerspruch im Lastenheft |
| F-4 | B | MEDIUM, blockiert | Der Connector prüft nicht den ganzen gelesenen Stand. `confirmedState` nennt weder den gelesenen Wert unter `identityField` noch das Merkmal, und ein beim Lesen leeres Feld ist kein „genanntes“. Drei Änderungen zwischen Lesen und Wirkung bleiben deshalb unbemerkt: ein anderes Objekt mit gleichem Inhalt und eigener Beschreibung, ein inzwischen gesetztes fremdes Merkmal, ein neu gefülltes Feld. Nach dem neuen j) darf bei fremdem Merkmal kein Schreibzugriff erfolgen | Vorgeschlagenes [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j); Entscheidung B Nr. 2 und 3 | Entwurf zu SPEC-675 Nr. 4 g), SPEC-678 Nr. 1, `PTC-CT-26` | ja, `PTC-CT-26` | Bindung an den Stand unvollständig |
| F-5 | B | MEDIUM, blockiert | „Genau der gelesene Stand“ stimmt für geheime Felder nicht. Die Person sieht nur „weicht ab“, der Connector erhält das Feld nie. Der Wechsel von einer Abweichung zur anderen und jede Änderung nach dem Lesen der Bibliothek bleiben unbemerkt. Die ADR nennt die Grenze nicht, das Lastenheft sagt das Gegenteil zu, und `PRV-CT-194` verlangt im dritten Lauf ohne Einschränkung eine neue `findingId` | Vorgeschlagenes [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j) | Konsequenzen, `PRV-CT-194` | ja, `PRV-CT-194` | Bindung an den Stand unvollständig |
| F-6 | B | MEDIUM, blockiert | Der bestätigte Entzug kann einen Zugang öffnen. Steht am Platz inzwischen eine sperrende statt der erlaubenden Regel, gilt ihr Löschen nach der Klasse weiter als einschränkend. j) sagt zu, dass kein Zugang erweitert wird; gehalten wird das allein durch die Aufmerksamkeit der Person und einen Satz in den Konsequenzen, ohne Prüfform. Auch die Begründung für eine Person („der Schaden ist ein Ausfall“) trägt hier nicht. `narrowToWide` gibt der Bibliothek die nötige Angabe schon | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), j); SPEC-675 Nr. 1 | Entwurf zu SPEC-675 Nr. 4 g); Konsequenzen | ja, `PRV-CT-193` | Zusage ohne Prüfform |
| F-7 | B | MEDIUM, blockiert | Das Orakel von `PTC-CT-26` ist nicht erfüllbar. „Ersetztes: `REJECTED`“ gilt auch für ein Objekt mit gleichem Inhalt und ohne Wert; das kann nach der ADR niemand unterscheiden | Geprüfte Abläufe, Zeile 4 | `PTC-CT-26` | ja, am Text | Orakel nicht erfüllbar |
| F-8 | B | MEDIUM, blockiert nicht | SPEC-679 Nr. 1 sagt, Namen von Mitgliedern stünden in keiner Lesesicht. `identityFinding` liefert sie. Die Ausnahme fehlt | SPEC-679 Nr. 1 | Entwurf zu SPEC-679 | ja, am Text | Folgestelle |
| F-9 | B | LOW | Die Bestätigung überlebt einen Umbenennungsbefund und eine neue Löschfreigabe, die danach entstehen. Im zweiten Fall können Freigabe und Bestätigung von derselben Person stammen | SPEC-675 Nr. 2 c) (3) | Entwurf zu SPEC-675 Nr. 4 g) | ja, `PRV-CT-194` | Folgestelle |
| F-10 | B | LOW | „Was er selbst seither entfernt hat, darf fehlen“ deckt ein verengtes Feld nicht. Ein einschränkendes `UPDATE` setzt einen Wert; nach einem Abbruch weicht das Lesen ab, und die Bestätigung endet, entgegen „braucht keine neue Bestätigung“. Auch `removes` nennt den neuen Wert nicht | SPEC-677 Nr. 1 a) | Entwurf zu SPEC-677 Nr. 2 e) | ja, `PRV-CT-194` | — |
| F-11 | G | LOW | Bei geändertem Wert sind `identityChanged` und `identityUnproven` zugleich wahr. Das erste verweist auf `releaseOwnership`, das hier immer abgewiesen ist | SPEC-675 Nr. 4 e), Nr. 5 f) | Entwurf zu SPEC-675 Nr. 4 f) | ja, `PRV-CT-190` | — |

## Wortlaut

**W-1 (F-1).** Eigene Frage vor Teil A; der Satz „Die ADR hat zwei Teile …“ wird zu „drei Teile, die einzeln angenommen
werden können; A und B setzen den gemeinsamen voraus“.

> **Technik, gemeinsamer Teil:** Manche Geräte haben keine eigene Kennung je Objekt. Die Bibliothek erkennt ihr Objekt
> dort an einem Wert, den sie hineingeschrieben hat. Ändert ihn jemand, kann man der Bibliothek heute sagen, das alte
> Objekt gebe es nicht mehr. Danach kann sie das Objekt nie wieder verwalten, auch nicht mit dem richtigen Wert. Soll
> dieser Schritt bei solchen Geräten gesperrt sein, und soll die Bibliothek den fehlenden oder falschen Wert anzeigen?
>
> - **Ja (Empfehlung):** Niemand verliert die Verwaltung aus Versehen. Wurde das Objekt wirklich ersetzt, hilft wie
>   bisher das Löschen am Gerät.
> - **Nein:** Die Falle bleibt und muss in der Anleitung stehen. Teil A und B entfallen.

**W-2 (F-2).** SPEC-675 Nr. 4 f), Teil A:

> Ohne festgehaltene verlorene Kennung und solange ein Umbenennungsbefund besteht (e)), ist es
> `OBJECT_VERSION_CONFLICT`;

`PRV-CT-191`, nach „Objekt abwesend;“: „Bestandslauf zeigt die bisherige Kennung unter anderem Namen;“. Mutation: „Die
Anzeige gelingt trotz Umbenennungsbefund“, rot in `PRV-CT-191`. Entscheidung A Nr. 1, am Ende: „und kein Bestandslauf
das Objekt unter anderem Namen gezeigt hat“. In der Frage zu A, Nachteil: „Wer am Gerät schreiben darf, könnte den
Wert auf ein fremdes Objekt am selben Platz setzen; die Bibliothek verwaltet dann dieses, auch mit neuen Rechten und
Löschen.“

**W-3 (F-3).** Die Änderung an [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
h) entfällt. Dazu kommen:

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), nach „umgehen keine
  Schutzgrenzen“: „; der bestätigte Entzug nach
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j) ist keine Umgehung“
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), nach „Unzulässige oder
  nicht sicher bestimmbare Änderungen werden abgewiesen“: „, außer einem bestätigten Entzug nach
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j)“
- [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) „Negative (mehrdeutig)“
  und „Negative (aktuelle Schutzfakten)“, je nach „Schreibzugriff“ zu mehrdeutig: „außer einem bestätigten Entzug nach
  j)“

In der Aufzählung der Hindernisse ersetzt i) den Verweis auf h).

**W-4 (F-4).** Zwei Typen ändern sich:

```text
ConfirmedState { content: ContentState, identity: Text?, ownershipMarker: Boolean?, versionTag: Text? }
IdentityFinding: nach known das Feld readIdentity: Text?
```

SPEC-675 Nr. 4 g), in der Aufzählung des Befunds:

> die Felder der Klasse, Mitglieder, Aktivsein, der gelesene Wert unter `identityField`, `ownershipMarker` und
> Versionsmerkmal

SPEC-678 Nr. 1, zweiter Satz von „Bestätigter Stand“:

> Der Connector führt die Operation allein aus, wenn das Objekt bis zur Wirkung des Schreibaufrufs jedes genannte Feld,
> genau die genannten Mitglieder, das genannte Aktivsein, unter `identityField` genau `identity` und dieselbe Angabe
> `ownershipMarker` zeigt und, wenn genannt, das Versionsmerkmal trägt. Ein Feld der Klasse ohne `secret`, das
> `content` nicht nennt, muss leer sein, eine leere `identity` ebenso.

`PRV-CT-194`, erster Satz, nach „das der Entzug nicht berührt,“: „oder ein bisher leeres, in einem eigenen den Wert
unter `identityField`,“. Mutationen: „`identity` wird nicht verglichen“; „ein nicht genanntes Feld wird nicht
verglichen“ (je eine), rot in `PRV-CT-194` und `PTC-CT-26`.

**W-5 (F-5).** [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j), nach
„gesehen hat“:

> ; von geheimen Feldern sieht sie allein, ob sie abweichen, und nur daran ist die Bestätigung insoweit gebunden

Konsequenzen: „Negativ, akzeptiert: Ändert sich ein geheimes Feld, das schon abwich, oder eines nach dem Lesen der
Bibliothek, bemerkt es niemand. Entfernt wird dadurch nichts anderes.“ `PRV-CT-194`: statt „in einem dritten ein
geheimes Feld“ „in einem dritten ein geheimes Feld, das bisher nicht abwich, vor dem Lesen der Bibliothek“.

**W-6 (F-6).** SPEC-675 Nr. 4 g), nach „`coordinationRef` trägt“:

> Es entsteht auch keiner, wenn ein Feld mit `narrowToWide` im gelesenen Stand einen Wert zeigt, der dort vor dem
> zuletzt bestätigten steht oder nicht vorkommt, oder leer ist: Das Objekt kann dann sperren statt erlauben, und sein
> Entfernen könnte einen Zugang öffnen. Eine Klasse, deren Objekte im Ziel erlauben oder sperren können, führt das Feld,
> das darüber entscheidet, mit `narrowToWide`; die Beschreibung des Connectors nennt es.

`PRV-CT-193`, nach „`coordinationRef`;“: „Feld mit `narrowToWide` `[DENY, ALLOW]`, zuletzt `ALLOW`, gelesen `DENY`;“.
Mutation: „Bestätigt wird auch ein Objekt, das jetzt sperrt“, rot in `PRV-CT-193`. `PTC-CT-26`, Fall: „Kann ein Objekt
der Klasse erlauben oder sperren, ändert ein Durchgang genau das; `FOUND` zeigt es vorher und nachher in einem Feld.“
Der Satz in den Konsequenzen verweist auf diese Regel.

**W-7 (F-7).** `PTC-CT-26`, Fall: statt „und ersetzt es dort“ „und ersetzt es dort durch eines mit anderem Inhalt und in
einem weiteren durch eines mit gleichem Inhalt und einem anderen Wert unter `identityField`“. Konsequenzen: „Negativ,
akzeptiert: Ein Ersatz mit gleichem Inhalt und ebenfalls ohne Wert ist nicht zu erkennen; der Entzug trifft dann dieses
Objekt.“

**W-8 (F-8, blockiert nicht).** SPEC-679 Nr. 1, nach „keiner Lesesicht“: „außer `identityFinding` (SPEC-675 Nr. 4 g))“.

**W-9 (F-9, blockiert nicht).** SPEC-675 Nr. 4 g), am Ende des ersten Absatzes: „Allein die Bestätigung entfällt mit
einem Umbenennungsbefund und mit einer neuen Löschfreigabe.“

**W-10 (F-10, blockiert nicht).** SPEC-677 Nr. 2 e): „was er selbst seither entfernt hat, darf fehlen, und ein Feld, das
er verengt hat, den geschriebenen Wert zeigen“. `IdentityFinding` erhält nach `removes` das Feld
`sets: Map<Text, TypedValue>` mit den Werten, die ein verengendes `UPDATE` schreibt.

**W-11 (F-11, blockiert nicht).** SPEC-675 Nr. 4 f), vor dem letzten Satz: „Ein Ersatzbefund nach e) entsteht für eine
solche Klasse nicht.“ `PRV-CT-190`: „`identityChanged` falsch“.

## Antworten auf die gestellten Fragen

- **Trägt das Lastenheft A?** Ja. Die Anzeige schreibt nichts, und die Einstufung folgt dem nächsten Lesen.
- **Trägt es B nicht?** Richtig.
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) und h) schließen
  jedes Schreiben aus; eine Lesart genügt nicht.
- **Anforderung und Technik getrennt?** Ja. j) nennt weder Typ noch Operation. Das neue Kriterium deckt Berechtigung,
  Bindung an den Stand und fortbestehende Mehrdeutigkeit. Zwei Personen beim Löschen, fremdes Merkmal und Restore prüfen
  `PRV-CT-192` und `-193`; das genügt.
- **Gelingt `releaseOwnership` heute bei geändertem Wert?** Ja. Eine belegte andere Kennung ergibt den Ersatzbefund.
  Danach gilt das Objekt als fremd, auch mit richtigem Wert, und `adopt` ist bei einem Wert der Anlage immer
  `CAPABILITY_MISSING`.
- **Wirkt der Schluss zu weit?** Er trifft auch echten Ersatz, nimmt dort aber keinen brauchbaren Weg: Übernehmen ließe
  sich das neue Objekt auch danach nicht. Es bleiben das Löschen am Ziel, `KEEP` und, ohne Bedarf, `DISCARD`.
- **Gehört die Korrektur eigens entschieden?** Ja (F-1).
- **Eine Person für den Entzug?** Vertretbar, wenn F-6 geschlossen ist. Beim Löschen sind es immer zwei, weil jedes
  `DELETE` außer für `iam` eine Löschfreigabe braucht.
- **Öffnendes Löschen:** Bleibt gesperrt; es ist erweiternd, allein das Leeren davor einschränkend.
- **Viele Objekte:** Einzeln, sichtbar in `bindingResources`; keine Sammelbestätigung. Richtig.
- **Restore:** Befund und Bestätigung entfallen, und bis zur Freigabe ist der Aufruf abgewiesen.
- **`VERIFIED` und `inSync`:** Stimmig. Der Entzug ist durch Lesen erledigt, die Ressource bleibt mehrdeutig und
  `inSync` falsch, bis sie gelöscht oder der Wert wieder da ist.
- **A, Preisgabe:** Wer am Ziel schreiben darf, kann den Wert meist auch lesen; eigene Berechtigung und Audit vor der
  Ausgabe genügen. Dass keine `commandId` ihn aufzeichnet, ist richtig.
- **Zusammenspiel:** Gegen [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) kein
  Widerspruch. Von [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) weicht B bei der Zahl der
  Personen begründet ab, A beim Umbenennungsbefund unbegründet (F-2).
- **Fragen:** Verständlich. Die Antwort „immer mit zwei Personen“ zu B braucht danach einen eigenen Entwurf; das gehört
  dazu gesagt.

## Negativbefunde

- `PRV-CT-190` bis `-194`, `PTC-CT-26`, `THR-514` und `THR-515` sind in allen lokalen Zweigen frei.
- Die Entwürfe für Spezifikation und Lastenheft nennen weder ADR noch Slice.
- Die Reihenfolge Lesen unter der Sperre, `beforeWrite`, Senden verträgt sich mit SPEC-678 Nr. 1.
- Die übrigen Mutationen treffen den genannten Fall.

## Verdikt

**Gemeinsamer Teil:** noch nicht vorlagereif; mit W-1 ja.

**Teil A:** noch nicht vorlagereif; mit W-2 ja.

**Teil B samt Lastenheft:** noch nicht vorlagereif; mit W-3 bis W-7 ja. F-4 und F-5 haben dieselbe Klasse: Beim
Einarbeiten ist jede Angabe des gelesenen Stands durchzugehen, ob sie geprüft oder als Grenze genannt ist.

Eine weitere Nachschau ist nicht nötig, wenn der Wortlaut übernommen wird.

## Nachtrag: begrenzte Nachschau zu `fe9d2d086`

**Umfang:** allein die Punkte, in denen der Architect über W-1 bis W-11 hinausging, dazu Lastenheft, das Verhältnis zu
angenommenen ADRs und die Trennung der Fragen. Am Text hergeleitet, nichts ausgeführt. Es folgt keine weitere Runde.

| ID | Teil | Kategorie | Befund | Blockiert |
|---|---|---|---|---|
| N-1 | B, Lastenheft | HIGH | Liegen Kennung und Merkmal in demselben Feld (SR Linux), ist nach dem Leeren auch `ownershipMarker` leer (SPEC-678 Nr. 1). SPEC-675 Nr. 4 a) wertet das für sich als mehrdeutig. Der Auftrag endet dann nicht „allein wegen einer verlorenen Kennung“, und es entsteht kein Befund: Teil B trüge seinen Anlass nicht. Im Lastenheft verbietet „Negative (unbestimmbare Markersemantik)“ für genau diese Lage jeden Schreibzugriff; das Kriterium fehlt unter den Anpassungen. Es fehlte schon in W-3 | ja |
| N-2 | B, Lastenheft | MEDIUM | j) sagt, von geheimen Feldern sehe die Person „allein, ob sie abweichen“. `removesSecrets` zeigt ihr außerdem, welche der Entzug entfernt. Für `known` und `sets` fehlt die Regel ganz; SPEC-678 Nr. 3 schließt geheime Werte in Lesesichten nicht aus | ja |
| N-3 | B | MEDIUM | Dass ein Objekt nach zwischenzeitlicher Abwesenheit „als ein anderes“ gilt, steht allein im Text von Teil A. Teil B verweist darauf. Bei Nein zu Frage 2 und Ja zu Frage 3 fehlt ihm die Regel | ja |
| N-4 | G | LOW | Auch `PRV-CT-166` setzt ein gelingendes `releaseOwnership` voraus, fehlt aber neben `PRV-CT-164`, `-165` und `-173`. Der Kopf nennt [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) nur „ergänzt“, obwohl der gemeinsame Teil sie für solche Klassen einschränkt | nein |

### Wortlaute

**W-12 (N-1).** Lastenheft, weitere Anpassung:
[LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) „Negative (unbestimmbare
Markersemantik)“, nach „noch ein sonstiger Schreibzugriff“: „außer einem bestätigten Entzug nach j)“.

SPEC-675 Nr. 4 g), nach dem ersten Satz: „Eine leere Angabe `ownershipMarker` ist dabei kein weiterer Grund.“

`PRV-CT-192`, Anfang: „Wert geleert, `ownershipMarker` danach leer, in einem zweiten Lauf weiter wahr, …“. Mutation:
„Eine leere Angabe `ownershipMarker` verhindert den Befund“, rot in `PRV-CT-192`.

**W-13 (N-2).** Lastenheft j), statt „von geheimen Feldern sieht sie allein, ob sie abweichen, und nur daran“: „von
geheimen Feldern sieht sie nie einen Wert, sondern allein, ob sie abweichen und ob der Entzug sie ändert, und nur an die
Abweichung“.

Entscheidung, Teil B Nr. 1: „Von geheimen Feldern steht dort allein, ob sie abweichen und ob der Entzug sie ändert.“

SPEC-675 Nr. 4 g), im Absatz zu `identityFinding`: „`read`, `known`, `removes` und `sets` nennen nie den Wert eines
Felds mit `secret`; eines, das der Auftrag entfernt oder verengt, steht allein mit Namen in `removesSecrets`.“

**W-14 (N-3).** In SPEC-675 Nr. 4 f), gemeinsamer Teil, vor „Ein Ersatzbefund nach e)“: „Ergab seit dem letzten Lesen
mit der Kennung ein Lesen die Abwesenheit eindeutig oder ist sie nach Nr. 6 bestätigt, gilt das Objekt als ein anderes.“
In Teil A dafür: „ebenso, wenn das Objekt danach als ein anderes gilt.“ Zu den Fällen: „Ohne Teil A entfallen in
`PRV-CT-190` und `PRV-CT-191` die Aufrufe von `expectedIdentity`.“

**W-15 (N-4, blockiert nicht).** „`PRV-CT-164` bis `PRV-CT-166` und der Satz zur anderen Kennung in `PRV-CT-173` gelten
für eine Klasse, deren Kennung das Ziel vergibt.“ Im Kopf zu
[ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md): „für Klassen mit einem Wert der Anlage
als Kennung eingeschränkt“.

### Antworten

- **Gelesener Stand:** Versionsmerkmal und Aktivsein nach eigenem Aufruf, weitere Angaben zu Eigentum und Teilen, das
  zweite Objekt unter demselben Schlüssel, der Ausschluss bei `AttemptValues` und die Grenze für nicht Gezeigtes sind
  stimmig. Vom Architect hinzugefügte Prüfungen weisen im Zweifel ab. Offen ist allein N-2.
- **W-6, Abweichung:** Die Lücke aus F-6 entsteht nicht wieder. Zuletzt `ALLOW`, jetzt `DENY`, leer oder nicht genannt
  ergibt keinen Befund. Neu zugelassen ist allein ein unveränderter Wert außerhalb der Liste; dort hat sich nichts
  gedreht. War das Objekt schon zuletzt sperrend, entscheidet `absenceGrants` wie bei jedem anderen Löschen.
- **W-3, weitere Kriterien:** richtig, aber nicht vollständig (N-1). Durchgesehen ist jede Stelle in
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) und
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs), die bei mehrdeutigen
  Objekten oder fehlendem Eigentumsnachweis ein Schreiben ausschließt. Die übrigen (fremde Merkmale, unvollständige
  Bedarfsermittlung, Restore) schließt j) selbst aus oder sie betreffen einen anderen Grund der Sperre.
- **Lastenheft:** keine Technik, keine Verweise außerhalb der eigenen Reihe. Das Akzeptanzkriterium passt zu j).
- **Regel nach Abwesenheit:** kein Widerspruch zu
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md). Sie beschränkt allein die neuen Operationen;
  Bestätigung und Widerlegung bleiben.
- **`PRV-CT-164` bis `-166`, `-173`:** Der gemeinsame Teil schärft
  [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) für eine Klasse, die sie nicht eigens
  behandelt. Frage 1 legt das dem Operator offen vor; eine Ablösung ist nicht nötig. Die Eingrenzung der Fälle folgt
  daraus und gehört in die Übernahme.
- **Fragen:** „Bei Nein zu 1 entfallen 2 und 3“ stimmt, beide brauchen die festgehaltene verlorene Kennung. 2 und 3 sind
  mit W-14 unabhängig. 3b hängt richtig an 3a.

### Verdikt der Nachschau

**Gemeinsamer Teil und Teil A:** vorlagereif. **Teil B samt Lastenheft:** noch nicht; mit W-12 bis W-14 ja. Eine weitere
Nachschau ist nicht nötig, wenn der Wortlaut übernommen wird.
