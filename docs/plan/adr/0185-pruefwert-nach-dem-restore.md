# ADR-0185: Prüfung der Konfiguration nach einem Restore

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), j),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md), [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md) — teilweise abgelöst, siehe `Supersedes`;
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) — bleibt

**Supersedes:** [ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md) teilweise, allein im Entwurf zu
`SPEC-675`: Nr. 3 b), der Absatz „Nach einem Restore“ samt dem Warten der Entzüge und die beiden Sätze zum Nachweis
`PTC-CT-08` davor; Nr. 5 b), wann ein Wechsel diesen Nachweis verlangt; dazu der Punkt „Rückwechsel und Restore“. Alles
Übrige dort gilt weiter.

**Schärft:** [SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 6,
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 b), 5 b), 7 b) und
7 c), [SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2
a) und 3 f),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 3,
[SPEC-680](../../../spec/specification.md#spec-680--restore-sperre-je-fachdomäne) Nr. 2,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Der Prüfwert (`configurationDigest`) sagt, mit welcher Konfiguration ein Connector arbeitet. Nach einem Restore gilt der
Stand der Sicherung. Objekte, die danach unter einem späteren Stand entstanden, kennt die Datenhaltung nicht. Findet der
geltende Stand sie nicht, liest die Bibliothek „nicht vorhanden“ und wertet einen Entzug als erfüllt, obwohl der Zugang
besteht. Deshalb kennzeichnet der Restore die Bindung, und sie wartet, solange ein Nachweis fehlt.

**Stand** heißt hier das Paar aus Umsetzung (`connectorId`) und Prüfwert, auch einem leeren. D1 ist der Stand der
Sicherung, D2 der spätere, D3 ein neuer. Die angenommene Prüfung hat Lücken:

1. **Dritter Stand.** Die Freigabe von D3 verlangt allein den Nachweis D1 → D3, und die Suche beginnt dann bei D3. D2
   kommt nicht mehr vor.
2. **Ablösung.** Eine nach dem Restore vorgelegte Nachfolgerin trägt kein Kennzeichen. Bei einem Restore auf den Stand
   vor einer Ablösung mit gleichem Wert fällt die andere Umsetzung nicht auf.
3. **Unbeabsichtigte Bestätigung.** Das Kennzeichen endet mit jeder Fassung, die den Wert wiederholt, auch mit einer,
   die allein einen Teil hinzufügt.
4. **Kette.** D1 → D2 und D2 → D3 belegen nicht D1 → D3: Der mittlere kann beide Schreibweisen eines Namens lesen, der
   letzte nur die neue. Ohne Restore schadet das nicht, weil die Bibliothek ihre Objekte kennt.
5. **Neuer Nachweis.** Die Suche läuft bei jeder Prüfung neu. Ein Nachweis für eine geplante Umstellung hält so eine
   laufende Bindung an, und ein entfallener nimmt einen Stand aus der Suche.
6. **Wartende Entzüge.** Der Text hält jeden Auftrag an, auch einen Entzug, den der geltende Stand im Ziel sicher zeigt.
   [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) verlangt, dass ein Entzug
   an einer Ressource mit nachgewiesenem Eigentum sofort läuft.

## Entscheidung

Maßstab ist eine Eigenschaft, die jeder erlaubte Wechsel erhält:

> **Jeder Stand, unter dem nach der Sicherung geschrieben worden sein kann, ist festgehalten, oder das Kennzeichen ist
> unbestimmt.**

- **Festgehalten** werden beim Restore der zuletzt freigegebene Stand, die in der Sicherung schon festgehaltenen und
  jeder, der von einem davon aus nach den Nachweisen der Komposition als späterer erreichbar ist. Ein weiterer Restore
  streicht keinen.
- **Unbestimmt** ist das Kennzeichen, wo Nachweise die späteren Stände nicht vollständig nennen können: bei einer nie
  freigegebenen Bindung und bei einer Ablösung mit anderen Klassennamen oder Schlüsseln. Die Bindung wartet dann, bis
  die Fachdomäne bestätigt.
- **Verglichen wird** der geltende Stand mit jedem anderen festgehaltenen. Für jeden braucht es einen unmittelbaren
  Nachweis; eine Kette genügt nicht. Fehlt einer, wartet die Bindung und meldet es.
- **Entzüge laufen auch dann sofort.** Was das Lesen zeigt, wird entzogen. Was es nicht zeigt, gilt nicht als entzogen.
  `VERIFIED` ist ein Entzug erst, wenn das Warten endet und ein Lesen ihn bestätigt. Erweiternde und neutrale Aufträge
  und der Bestandslauf warten; auch ein neutraler könnte ein Objekt, das der geltende Stand nicht findet, ein zweites
  Mal anlegen.
- **Jeder Wechsel braucht einen Nachweis,** auch der allein der `connectorId` bei gleichem Wert. Wartet die Bindung,
  genügt der Nachweis von einem festgehaltenen Stand aus, und ein festgehaltener braucht keinen. So führt auch von einem
  falsch gewählten D3 ein Weg zurück. Läuft sie, wird ein Stand abgewiesen, mit dem sie warten müsste.
- **Eine Ablösung** übernimmt das Kennzeichen.
- **Bestätigung** ist allein eine nach dem letzten Restore vorgelegte Fassung, die mit der geltenden ganz übereinstimmt,
  mit der üblichen Freigabe durch eine zweite Person. Bei einer nie freigegebenen Bindung ist es die erste Freigabe
  einer nach dem Restore vorgelegten Fassung.

**Eine Regel für „gesendet, noch nicht bestätigt“.**
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) lässt einen Entzug sofort senden und hält ihn in
`RECONCILING`, bis kein offener Aufruf ihn mehr zurücknehmen kann. Diese ADR ändert daran nichts. Das Warten nach einem
Restore ist ein zweiter Grund an derselben Stelle (`SPEC-677` Nr. 3 f)), mit demselben Zustand und demselben erneuten
Lesen. Bestehen beide Gründe, müssen beide enden. Kennt die Sicherung den offenen Aufruf, bleiben Sperre und Frist, und
die Frist läuft auch während des Wartens. Kennt sie ihn nicht, bleibt es bei der dort akzeptierten Grenze.

**Warum die Eigenschaft auf jedem Weg gilt:**

| Weg nach der Sicherung oder nach dem Restore | Warum der neue Stand erfasst ist | Fall |
|---|---|---|
| Kein Wechsel | der zuletzt freigegebene ist festgehalten | schon vorhanden |
| Neue Fassung oder erneute Vorlage einer gesperrten Bindung, sie läuft | der Nachweis vom geltenden Stand aus ist verlangt | (a), (b) |
| Dasselbe, sie wartet nach einem früheren Restore | der Nachweis geht vom geltenden oder einem festgehaltenen aus, oder der Stand ist selbst festgehalten; die Sicherung führt diese Liste | (c), (f) |
| Wechsel allein der `connectorId` | der Nachweis ist jetzt auch dafür verlangt | (g) |
| Neue Fassung allein mit anderen Teilen | der Stand bleibt | (e) |
| Ablösung, Klassennamen und Schlüssel gleich | der Nachweis von der Vorgängerin zur Nachfolgerin ist verlangt | (d), (g) |
| Ablösung mit anderen Klassennamen oder Schlüsseln | unbestimmt | (h) |
| Erste Freigabe einer Bindung, auch mit anderem Wert als in der Sicherung | verlangt keinen Nachweis eines Vorgängers, daher unbestimmt | (h) |
| Bestätigung | ändert den Stand nicht | (e), (f) |
| Mehrere Restores, jeder auf dieselbe oder eine ältere Sicherung | jeder Stand nach dem ersten Restore ist von einem festgehaltenen der jüngeren aus erreichbar und dieser von einem der älteren | (f) |
| Restore auf eine Sicherung, die nach einem Restore entstand | sie führt das Kennzeichen; ohne Kennzeichen war bestätigt | (f) |
| Restore auf eine jüngere Sicherung nach einem auf eine ältere | nicht erfasst; Grenze, der Betreiber hält die Zuordnungen zurück | — |
| Stilllegung | eine stillgelegte Bindung schreibt nie wieder | — |

Voraussetzung ist, dass die Komposition beim Restore die Nachweise der benutzten Stände führt. Die Aufbewahrungsregel
verlangt das, die Bibliothek kann es nicht prüfen. Sie nennt deshalb je Bindung die festgehaltenen Stände im Log. Fehlt
einer, ergänzt der Betreiber den Nachweis und initialisiert mit derselben Angabe neu, bevor er die Zuordnungen übergibt.

**Wann läuft die Bindung wieder?**

| Lage | Ergebnis | Fall |
|---|---|---|
| D1 gilt, D2 war in Gebrauch | wartet, bis D2 → D1 belegt, ein passender Stand freigegeben oder D1 bestätigt ist | schon vorhanden |
| Freigabe von D3, D2 → D3 nicht belegt | wartet; mit dem Nachweis läuft sie | (a) |
| D4 nach D2 in Gebrauch, D1 → D4 nicht belegt | Freigabe von D4 gelingt über D2 → D4; wartet, bis D1 → D4 belegt oder D4 bestätigt ist | (b) |
| D2 läuft, neuer Wert D5, allein D2 → D5 belegt | Freigabe abgewiesen, D2 läuft weiter | (b) |
| Zurück von D3 auf D1 oder D2, ohne Nachweis von D3 aus | Freigabe gelingt; mit D2 läuft sie, mit D1 wartet sie | (c) |
| Restore auf den Stand vor einer Ablösung, Wert gleich | wartet, bis die Umkehrung belegt, die Ablösung wiederholt oder der Stand bestätigt ist | (g) |
| Unbestimmtes Kennzeichen | wartet bis zur Bestätigung | (h) |

**Ausweg, wenn ein Nachweis fehlt.** Der dritte steht immer offen; ohne Handeln endet das Warten nicht:

1. **Nachweis erbringen:** Der Betreiber lässt `PTC-CT-08` für das fehlende Paar laufen und liefert das Ergebnis mit der
   Komposition aus. Eine neue Freigabe ist nicht nötig. `findings` zeigt `CAPABILITY_MISSING`. Bei einem unbestimmten
   Kennzeichen hilft dieser Weg nicht.
2. **Den passenden Stand freigeben,** meist den zuletzt benutzten.
3. **Bestätigen:** Die Fachdomäne prüft das Ziel selbst, etwa mit ihrer lesenden Abfrage, bereinigt dort, was der
   geltende Stand nicht findet, und legt die geltende Fassung unverändert neu vor. Eine zweite Person gibt sie frei. Ist
   die Bindung wegen der Version des Connectors gesperrt, sind es zwei Freigaben: erst die neue Version, dann die
   Bestätigung.

Wer nach der Bestätigung oder dem Nachweis einen weiteren Stand freigeben will, wartet vorher einen vollständigen
Bestandslauf ab und klärt, was er meldet. Erst dann kennt die Bibliothek die Objekte, die der neue Stand vielleicht
nicht findet, und wertet ihr Fehlen nicht als Entzug.

## Frage an den Operator

Nach einer Wiederherstellung aus der Sicherung kann eine Zielbindung mit einer älteren Konfiguration laufen, die später
angelegte Zugänge im Ziel nicht findet. Nach der heutigen Regel würde ein Entzug dann in seltenen Fällen fälschlich als
erledigt gelten. **Darf die Bibliothek in diesen Fällen neue Zugänge zurückhalten und Entzüge erst dann als erledigt
melden, wenn der fehlende Nachweis da ist oder zwei Personen bestätigt haben, dass im Ziel nichts übersehen wird?**

**Empfehlung: ja.** Zu wissen ist:

- Entzüge, die die Konfiguration im Ziel erkennt, laufen sofort. Sie gelten nur noch nicht als erledigt.
- Alles andere wartet und ist gemeldet, auch der Entzug eines Zugangs, den die Konfiguration nicht findet. Dieser Zugang
  besteht weiter.
- **Das endet nicht von selbst.** Es dauert unbegrenzt, bis jemand den Nachweis liefert, die passende Konfiguration
  freigibt oder zwei Personen bestätigen. Muss ein nicht gefundener Zugang sofort weg, entzieht ihn die Fachdomäne von
  Hand im Ziel.
- Warten kann auch eine Bindung, die nie eine andere Konfiguration hatte, wenn es für ihre einen Nachweis zu einer
  späteren gibt. Eine Bindung, die in der Sicherung noch nie freigegeben war oder deren Ablösung Klassennamen oder
  Schlüssel ändert, läuft allein nach einer Bestätigung oder einer neuen Vorlage weiter.
- Unabhängig von einer Wiederherstellung verlangt der Wechsel auf einen anderen Connector künftig den Nachweis, dass er
  die Objekte des bisherigen findet. Ohne ihn wird die Freigabe abgewiesen.
- Nach einer Wiederherstellung prüft der Betreiber zuerst einen Logeintrag und übergibt erst danach die Zugangsdaten der
  Ziele. Spielt er nach einer älteren Sicherung wieder eine jüngere ein, prüft vorher auch die Fachdomäne das Ziel.
  Unterbleibt das, bleibt der Fehler in diesen Fällen möglich.

Betroffen sind allein Fachdomänen außer `iam`, das Warten allein nach einer Wiederherstellung mit Angabe. Das Lastenheft
ändert sich nicht. Bei einem Nein bleibt der Fehler, und die Umsetzung von Prüfwert und Ablösung kann nicht beginnen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Regel lassen, Hinweis in der Anleitung | Nichts zu bauen | Ein Entzug gilt als erledigt, obwohl der Zugang besteht |
| B — Ein gemerkter Wert, eine Kette von Nachweisen genügt, eine Ablösung mit gleichem Wert bestätigt | Seltener Warten, kleinste Änderung | Lücken 3 bis 5 bleiben; von einem falsch gewählten Wert führt ohne Nachweis kein geprüfter Weg zurück |
| C — Nach jedem Restore gilt „nicht vorhanden“ für alle Ressourcen als ungeklärt, bis ein Lesen sie zeigt | Kein Vergleich von Ständen | Was nie angelegt wurde, bliebe für immer ungeklärt; fast jeder Restore bräuchte Entscheidungen von Hand |
| D — Wie gewählt, aber auch Entzüge warten ganz | Kein Sonderweg für Entzüge | Sichtbare Zugänge blieben bestehen; das Lastenheft müsste eine Ausnahme bekommen |
| E — Auch frühere Stände in beiden Richtungen festhalten, statt der Prüfung nach der Anleitung | Keine Pflicht des Betreibers | Jeder gewöhnliche Restore nach zwei Wechseln der Konfiguration würde warten |
| **F — Festgehaltene Stände oder unbestimmt, unmittelbare Nachweise, ausdrückliche Bestätigung, Entzüge sofort (gewählt)** | Schließt alle sechs Lücken; Ausweg in jedem Fall; Lastenheft bleibt | Mehr Nachweise oder eine Bestätigung nötig, wenn mehrere Stände im Spiel sind |

## Konsequenzen

- Positiv: Kein erlaubter Wechsel hebt die Prüfung nach einem Restore auf, und sichtbare Zugänge werden ohne Warten
  entzogen.
- Negativ, akzeptiert: Auch ein erprobter, nie freigegebener Stand zählt, wenn sein Nachweis beim Restore vorliegt.
  Unterscheiden kann ihn die Bibliothek nicht; der Ausweg ist die Bestätigung. Behält eine Ablösung Umsetzung und Wert
  und ändert Schlüssel, gilt das auch für einen Restore nach ihr, bis der Nachweis nicht mehr aufbewahrt werden muss.
- Negativ, akzeptiert: Ein Wechsel allein der `connectorId` verlangt jetzt `PTC-CT-08`. Ohne ihn wäre auch ohne Restore
  nicht belegt, dass die neue Umsetzung die Objekte der alten liest.
- Negativ, akzeptiert: Die Bestätigung ist eine Aussage zweier Personen, die die Bibliothek nicht prüft.
- Grenze: Führt die Komposition beim Restore den Nachweis eines benutzten Standes nicht, oder folgt auf eine ältere
  Sicherung eine jüngere, fehlen Stände in der Liste. Die Bibliothek erkennt beides nicht. Nach einem Restore greift
  keine Bindung auf ihr Ziel zu, bevor der Betreiber die Zuordnungen erneut übergibt. Die Betriebsdokumentation verlangt
  deshalb vor dieser Übergabe: den Logeintrag prüfen und fehlende Nachweise mit derselben Angabe nachholen; im zweiten
  Fall prüft und bereinigt außerdem die Fachdomäne das Ziel wie beim dritten Ausweg. Übergibt der Betreiber früher, kann
  ein Entzug fälschlich `VERIFIED` werden.
- Grenze: Eine Bindung, die erst nach der Sicherung entstand, fehlt nach dem Restore ganz. Wird sie neu vorgelegt, sind
  ihre früheren Objekte unbekannter Bestand, wie bei jedem Restore.
- Grenze: Ein Wechsel allein der Version des Connectors verlangt wie bisher keinen Nachweis `PTC-CT-08`; zwei Versionen
  einer Umsetzung mit gleichem Wert sind ein Stand.
- Grenze: Schreibt ein Ziel Mitglieder nur als ganze Liste, kann ein sofort gesendeter Entzug auch ein Mitglied
  entfernen, das der geltende Stand nicht zeigt. Das gilt für jeden solchen Connector auch ohne Restore und erweitert
  keinen Zugang.
- Folgepflicht: Die Betriebsdokumentation zum Restore nennt die drei Auswege, das Warten ohne Ende, die Prüfungen vor
  der erneuten Übergabe der Zuordnungen in dieser Reihenfolge und den Bestandslauf vor einem weiteren Wechsel. Sie
  empfiehlt, `PTC-CT-08` für einen neuen Wert gegen jeden zu fahren, den eine aufbewahrte Sicherung nennt oder der
  danach galt.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-105` mit den Teilfällen (a) bis (i) | `make test` |

## Entwurf der Spezifikation

Gilt erst mit der Annahme; bis dahin bleibt `spec/` unverändert.

**SPEC-428 Nr. 6,** nach „wirken die Schritte nach Nr. 3 d) je `restoreId` einmal.“:

> Ausgenommen ist das Ergänzen festgehaltener Stände (SPEC-675 Nr. 3 b)).

**SPEC-675 Nr. 3 b),** die letzten beiden Sätze des Absatzes zu `configurationDigest`, ab „Ein Nachweis `PTC-CT-08` für
zwei Werte“:

> Ein **Stand** ist das Paar aus `connectorId` und `configurationDigest`, auch einem leeren. Ein Nachweis `PTC-CT-08`
> nennt den früheren und den späteren Stand, ob er auch umgekehrt bestanden ist und ob er für eine Ablösung gilt, die
> einen Klassennamen oder Schlüssel ändert. Die Komposition hält ihn vor, solange eine aufbewahrte Sicherung oder ein
> Kennzeichen nach einem Restore den früheren nennt oder eine aufbewahrte Sicherung einen Stand, von dem aus der frühere
> über solche Nachweise erreichbar ist.

**SPEC-675 Nr. 3 b),** der Absatz „Nach einem Restore“ lautet:

> **Nach einem Restore:** Mit `RestoreNotice` kennzeichnet `applyRestore` jede Bindung einer Fachdomäne außer `iam`, die
> nicht `RETIRED` ist. Das Kennzeichen hält Stände fest: den zuletzt freigegebenen, die eines schon bestehenden
> Kennzeichens und jeden, der von einem davon aus über einen oder mehrere der Nachweise nach `PTC-CT-08`, die die
> Komposition dabei führt, als späterer erreichbar ist. Es ist **unbestimmt**, wenn die Bindung nie freigegeben war, die
> Komposition einen Nachweis mit einem festgehaltenen früheren Stand führt, der für eine Ablösung mit geändertem
> Klassennamen oder Schlüssel gilt, auch wenn beide Stände gleich sind, oder das bestehende es war. Solange die
> Restore-Sperre (SPEC-680) nicht freigegeben ist, ergänzt jede weitere Initialisierung mit derselben `restoreId` ein
> noch bestehendes Kennzeichen nach denselben Regeln; sie streicht nichts, und welche Fassung beim Restore schon
> vorgelegt war, bleibt. Sonst fügen später gelieferte Nachweise keinen Stand hinzu. Jede dieser Initialisierungen
> schreibt je gekennzeichneter Bindung einen Logeintrag der Stufe `WARN` mit `tenant_id`, Fachdomäne, `bindingId`, den
> festgehaltenen Ständen und der Angabe, ob es unbestimmt ist, auch wenn die Bindung nicht wartet.

> Die Bindung **wartet**, solange das Kennzeichen unbestimmt ist oder für einen festgehaltenen Stand, der vom geltenden
> abweicht, nicht belegt ist, dass der geltende die unter ihm angelegten Objekte liest. Der Beleg ist die bestandene
> Umkehrung oder ein Nachweis, der den geltenden als späteren nennt, je unmittelbar für die beiden Stände; eine Kette
> genügt nicht. Solange sie wartet, gilt für jeden erweiternden und neutralen Auftrag SPEC-677 Nr. 2 a) 4. wie ohne
> Nachweis, und kein Bestandslauf beginnt (`CAPABILITY_MISSING`); `findings` und der Initialisierungsbericht zeigen
> denselben Code. Ein einschränkender Auftrag und der einschränkende Teil eines gemischten laufen unter allen übrigen
> Prüfungen und entziehen, was das Lesen zeigt; was es nicht zeigt, gilt nicht als entzogen, und `VERIFIED` ist der
> Auftrag erst nach dem Warten (SPEC-677 Nr. 3 f)).

> Das Kennzeichen endet allein mit der Freigabe einer nach dem letzten Restore vorgelegten Fassung, die in allen
> Angaben, die eine neue Fassung ändern darf (Nr. 5 a)), mit der geltenden übereinstimmt; `leftParts` ist dabei leer.
> Bei einer nie freigegebenen Bindung ohne `replaces` endet es mit der ersten Freigabe einer nach dem letzten Restore
> vorgelegten Fassung. Damit bestätigt die Fachdomäne, dass im Ziel kein unter einem anderen Stand angelegtes Objekt
> besteht, das der geltende nicht findet. Solange es besteht, ist eine Vorlage mit dem Inhalt der geltenden Fassung
> deshalb eine neue Fassung und verwirft keine. Eine Fassung, die beim Restore schon vorgelegt war, beendet es nicht.
> Vor der Freigabe eines weiteren Standes wartet die Fachdomäne einen vollständigen Bestandslauf ab und klärt, was er
> meldet, oder erbringt den Nachweis für jeden vorher festgehaltenen; die Bibliothek prüft das nicht.

**SPEC-675 Nr. 5 a)** bleibt: Die Ausnahme „außer solange das Kennzeichen nach einem Restore besteht“ trägt die
Bestätigung.

**SPEC-675 Nr. 5 b),** im Absatz zum Nachweis der Freigabe, statt „Weicht dieser vom zuletzt freigegebenen ab, auch von
einem leeren, verlangt sie außerdem den bestandenen Fall `PTC-CT-08` für Umsetzung und Wert beider Stände.“:

> Weicht der vorgelegte Stand (Nr. 3 b)) vom zuletzt freigegebenen ab, auch allein in der `connectorId`, verlangt sie
> außerdem den bestandenen Fall `PTC-CT-08` für beide Stände. Wartet die Bindung nach einem Restore, genügt dafür auch
> der Nachweis von einem festgehaltenen Stand aus; ein festgehaltener braucht keinen. Wartet sie nicht und müsste sie es
> mit dem vorgelegten Stand, ist die Freigabe `CAPABILITY_MISSING`.

Der folgende Satz beginnt „Fehlt ein verlangter Nachweis, ist sie `CAPABILITY_MISSING`, …“; „unter dem neuen Wert“ wird
„unter dem neuen Stand“.

**SPEC-675 Nr. 7 b),** nach „und die der Nachfolgerin, sonst `CAPABILITY_MISSING`.“:

> Trägt die Vorgängerin das Kennzeichen nach einem Restore, ist die Freigabe auch dann `CAPABILITY_MISSING`, wenn die
> Vorgängerin nach Nr. 3 b) nicht wartet und die Nachfolgerin es müsste.

**SPEC-675 Nr. 7 c),** nach „und eine Anlage, deren Ausgang nach SPEC-677 Nr. 3 als nicht gewirkt geklärt ist.“:

> Als verifiziert gilt die Abwesenheit hier und in Nr. 6 auch, sobald der löschende Auftrag nach SPEC-677 Nr. 3 f)
> allein noch auf das Ende des Wartens nach einem Restore wartet: Ein Lesen hat das Objekt unter der belegten stabilen
> Zielkennung gezeigt, sein `DELETE` ist `APPLIED`, und ein Lesen danach zeigt es nicht mehr.

**SPEC-675 Nr. 7 c),** nach „und treten zu deren eigenen, `confirmedAt` nicht.“:

> Das Kennzeichen nach einem Restore (Nr. 3 b)) geht mit den festgehaltenen Ständen auf die Nachfolgerin über und
> ersetzt ihr eigenes; trägt die Vorgängerin keines, entfällt auch das der Nachfolgerin. Ändert die Ablösung einen
> Klassennamen oder Schlüssel, ist es danach unbestimmt.

**SPEC-677 Nr. 2 a) 4.,** nach „Wartezeit, Audit und Meldung folgen der Regel für eine fehlende Umsetzung.“:

> Ebenso, solange die Bindung nach einem Restore wartet (SPEC-675 Nr. 3 b)), außer für einen einschränkenden Auftrag und
> den einschränkenden Teil eines gemischten.

**SPEC-677 Nr. 3 f),** am Ende:

> Dasselbe gilt für einen einschränkenden Auftrag, solange seine Bindung nach einem Restore wartet (SPEC-675 Nr. 3 b)),
> auch ohne offenen Aufruf: Er ist erst `VERIFIED`, wenn beides geendet hat und ein Lesen danach ihn bestätigt. Hat er
> nichts gesendet und zeigt das Lesen nichts zu Entziehendes, geht er statt nach `RECONCILING` ohne verbrauchten Versuch
> mit `CAPABILITY_MISSING` nach `RETRYABLE` und liest nach der Höchstwartezeit nach SPEC-166 erneut, nie nach
> `QUARANTINED`; `ABSENT` ergibt für ihn währenddessen keine Situation nach SPEC-675 Nr. 6. Audit und Meldung mit
> `CAPABILITY_MISSING` entstehen je Auftrag einmal, auch wenn er schon gesendet hat, für eine Schutzmaßnahme auch
> `PROTECTIVE_MEASURE_BLOCKED`. Endet das Warten durch eine Freigabe, setzt dieselbe Transaktion die deshalb wartenden
> Aufträge auf sofort fällig; ein nachgelieferter Nachweis wirkt spätestens nach der Höchstwartezeit.

**SPEC-679 Nr. 3,** statt „führt das Kennzeichen nach einem Restore (SPEC-675 Nr. 3 b))“:

> führt das Kennzeichen nach einem Restore mit den festgehaltenen Ständen, der Angabe, ob es unbestimmt ist, und der
> beim letzten Restore schon vorgelegten Fassung (SPEC-675 Nr. 3 b))

**SPEC-680 Nr. 2,** nach „oder SPEC-676 Nr. 1 e) (3).“:

> Wartet die Bindung nach SPEC-675 Nr. 3 b), läuft er ebenso sofort und wird erst danach `VERIFIED`.

**SPEC-681,** `CAPABILITY_MISSING`: „für das Paar zweier Konfigurationen“ wird „für das Paar zweier Stände, auch solange
eine Bindung nach einem Restore wartet“.

**SPEC-682,** `PTC-CT-08`: „für zwei Konfigurationen derselben oder einer neuen Umsetzung“ wird „für zwei Stände
(SPEC-675 Nr. 3 b)), auch bei gleichem Wert unter einer neuen Umsetzung“.

**`PRV-CT-105`,** nach „Nach Freigabe des mittleren wartet er weiter.“:

> D1 ist der wiederhergestellte Stand, D2 der spätere, D1 → D2 ist belegt; „wartet“ heißt: nichts gesendet, nicht
> `VERIFIED`, weil der geltende Stand das Objekt nicht zeigt. (a) Freigabe von D3, nach dem Restore allein gegen D1
> belegt, als neue Fassung und als erneute Vorlage einer gesperrten Bindung: Der Entzug wartet; wird D2 → D3
> nachgeliefert, läuft er ohne neue Freigabe. (b) D2 → D4 ist beim Restore belegt, D1 → D4 nicht, das Objekt entstand
> unter D1 nach der Sicherung, und D4 findet es nicht: Die Freigabe von D4 gelingt, der Entzug wartet. Eigener Lauf ohne
> D4: D2 ist freigegeben und läuft, die Restore-Sperre ist freigegeben, danach kommt D2 → D5 hinzu, und die
> Initialisierung läuft mit derselben Angabe erneut: D2 läuft weiter, die Freigabe von D5 ist `CAPABILITY_MISSING`. (c)
> Aus (a) mit wartendem D3 zurück auf D1 und in eigenem Lauf auf D2, ohne Nachweis von D3 aus: Die Freigabe gelingt; mit
> D1 wartet er, mit D2 läuft er. (d) Ablösung nach dem Restore, mit D1 und in eigenem Lauf mit D3: Er wartet; nach der
> Bestätigung an der Nachfolgerin läuft er. (e) Neue Fassung mit D1 und einem weiteren Teil: Er wartet; nach
> unveränderter erneuter Vorlage und Freigabe liest er und ist `VERIFIED`.

> (f) Sicherung mit Kennzeichen: Es gilt D3, festgehalten sind D1 und D2; D1 → D3 ist belegt, D2 → D3 nicht. Danach D6
> freigegeben, D3 → D6 auch umgekehrt belegt. Zweiter Restore: Der Entzug wartet, allein wegen D2. Eine zur Bestätigung
> schon vor diesem Restore vorgelegte Fassung mit D3 wird freigegeben: Er wartet weiter. Mit D2 → D3 läuft er. Eigener
> Lauf: Nach derselben Sicherung ist D2 und danach D5 freigegeben, D2 → D5 belegt, unter D5 entsteht das Objekt;
> Restore, dann D2 → D3 nachgeliefert: Er wartet wegen D5. Derselbe Lauf, D2 → D5 fehlt beim Restore: Der Logeintrag
> nennt D5 nicht; mit dem Nachweis und derselben Angabe vor der Freigabe der Restore-Sperre erneut initialisiert, nennt
> er D5, und der Entzug wartet. (g) Restore auf den Stand vor einer Ablösung, beide Umsetzungen im Nachweis, beide Werte
> leer, das Objekt entstand unter der neuen: Er wartet; nach der wiederholten Ablösung läuft er. Umkehrung belegt: Er
> läuft sofort. Neue Fassung allein mit anderer `connectorId` ohne Nachweis: `CAPABILITY_MISSING`. (h) Unbestimmt, alle
> übrigen Nachweise vorhanden, je eigener Lauf: Ablösung mit geändertem Schlüssel bei gleicher Umsetzung und gleichem
> Wert nach der Sicherung; dieselbe Ablösung erst nach dem Restore, der Entzug danach; nie freigegebene Bindung, deren
> alte Vorlage nach dem Restore freigegeben wird. Er wartet, nach der Bestätigung nicht mehr; eine nach dem Restore neu
> vorgelegte, nie freigegebene Bindung wartet nach der Freigabe nicht.

> (i) Ressource mit Eigentumsnachweis und Mitgliedern a und b, D1 zeigt a, b nicht, beide zu entziehen, D2 → D1 nicht
> belegt: Der Entzug von a wird während des Wartens einmal gesendet, für b nichts; der Auftrag bleibt in `RECONCILING`
> über mehr als `PROVISIONING_MAX_READ_RETRIES` Lesungen, ein `ADD_MEMBER` wartet. Erscheint a erneut, wird es erneut
> entzogen. Nach der Freigabe von D2 zeigt das Lesen b: Es wird entzogen, danach `VERIFIED`. Eigener Lauf mit `DELETE`:
> gesendet, nicht `VERIFIED`; nach der Freigabe von D2 und `ABSENT` ist er `VERIFIED`, nicht `QUARANTINED`. Eigener
> Lauf, offener `ADD_MEMBER` unter D1 in der Sicherung, Frist 10 Minuten, Operation mit `PTC-CT-15`: Der Entzug wird
> während des Wartens gesendet; kommt der Beleg vor dem Ende der Frist, ist er erst nach der Frist `VERIFIED`, endet die
> Frist zuerst, erst nach dem Beleg.

„Geltender Wert erneut freigegeben: Er läuft.“ wird „Geltende Fassung unverändert erneut vorgelegt und freigegeben: Er
läuft.“

## Rote Mutationen

| Mutation | Rot in `PRV-CT-105` |
|---|---|
| Verglichen wird mit den vom geltenden statt vom wiederhergestellten Stand aus erreichbaren | (a) |
| Der wiederhergestellte Stand selbst wird nicht verglichen | (b) |
| Eine Kette von Nachweisen genügt | (b) |
| Ein nach der Freigabe der Restore-Sperre gelieferter Nachweis ergänzt die Liste | (b) |
| Von einem laufenden Stand ist der Wechsel auf einen wartenden möglich | (b) |
| Der Rückweg verlangt den Nachweis vom geltenden Stand aus | (c) |
| Die Nachfolgerin trägt kein Kennzeichen | (d) |
| Jede Fassung mit gleichem Wert beendet das Kennzeichen | (e) |
| Die Bestätigung vergleicht auch `version` oder `proposedBy` | (e) |
| Ein zweiter Restore streicht die schon festgehaltenen Stände | (f), erster Lauf |
| Gesucht wird allein vom geltenden Stand aus | (f), zweiter Lauf |
| Eine beim Restore schon vorgelegte Fassung bestätigt | (f), erster Lauf nach der Freigabe |
| Die wiederholte Initialisierung ergänzt nichts, oder der Logeintrag fehlt | (f), dritter Lauf |
| Verglichen wird allein der Wert | (g) |
| Ein Wechsel allein der `connectorId` verlangt keinen Nachweis | (g) |
| Einer der Gründe macht das Kennzeichen nicht unbestimmt, auch die Ablösung nach dem Restore | (h), je ein Lauf |
| Der Entzug wartet ganz | (i) |
| Der Entzug wird vor dem Beleg `VERIFIED` | (i) |
| Nach dem Beleg wird die Frist des offenen Aufrufs nicht mehr beachtet, oder umgekehrt | (i), dritter Lauf |
| Eine während des Wartens gelöschte Ressource bleibt unter dem neuen Stand mehrdeutig | (i), zweiter Lauf |

## Sicht

Keine Änderung.

## Gesucht nach

`configurationDigest`, `connectorId`, `PTC-CT-08`, „Kennzeichen“, „Nach einem Restore“, `applyRestore`, `RestoreNotice`,
`restoreId`, `CAPABILITY_MISSING`, `RECONCILING`, „Abwesenheit zuletzt verifiziert“, `confirmedAt`, „neue Fassung“ in
Spezifikation und Sicht. Gelesen: `SPEC-428` Nr. 1, 3 und 6, `SPEC-675` Nr. 3 bis 7, `SPEC-677` Nr. 1 bis 4 und 7,
`SPEC-678`, `SPEC-679` Nr. 2 und 3, `SPEC-680`, `SPEC-681`, `SPEC-682`.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass eine Bindung nach einem Restore wartet, obwohl der spätere Stand nie freigegeben war, und
  die Bestätigung im Betrieb nicht rechtzeitig zu erhalten ist.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist Befund F-1 beim Gegenlesen der Übernahme.
- 2026-12-23: Befunde F-1 bis F-8 des Reviews eingearbeitet: Stand statt Wert, unbestimmtes Kennzeichen, Entzüge laufen
  sofort, Logeintrag.
- 2026-12-23: N-1 bis N-4 der Nachschau übernommen.
- 2026-12-23: `Accepted` durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
