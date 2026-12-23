# ADR-0185: Prüfung der Konfiguration nach einem Restore

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), j),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md), [ADR-0175](0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md) — teilweise abgelöst, siehe `Supersedes`;
[ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) — bleibt

**Supersedes:** [ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md) teilweise, allein im Absatz „Nach
einem Restore“ des Entwurfs zu `SPEC-675` Nr. 3 b), im Satz zur Aufbewahrung der Nachweise davor und im Punkt
„Rückwechsel und Restore“: womit nach einem Restore verglichen wird, wann das Kennzeichen endet und was eine Ablösung
übernimmt. Alles Übrige dort gilt weiter.

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 b), 5
a), 5 b), 7 b) und 7 c),
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 3,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Der Prüfwert (`configurationDigest`) sagt, mit welcher Konfiguration ein Connector arbeitet. Nach einem Restore gilt der
Wert der Sicherung. Objekte, die danach unter einem späteren Wert entstanden, kennt die Datenhaltung nicht. Findet der
geltende Wert sie nicht, liest die Bibliothek „nicht vorhanden“ und wertet einen Entzug als erfüllt, obwohl der Zugang
besteht. [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) lässt das nicht zu.
Deshalb kennzeichnet der Restore die Bindung, und sie wartet, solange ein Nachweis fehlt.

Diese Prüfung hat Lücken. D1 ist der Wert der Sicherung, D2 der spätere, D3 ein neuer:

1. **Dritter Wert.** Die Freigabe von D3 verlangt allein den Nachweis D1 → D3, und die Suche beginnt dann bei D3. D2
   kommt nicht mehr vor.
2. **Ablösung.** Eine nach dem Restore vorgelegte Nachfolgerin trägt kein Kennzeichen.
3. **Unbeabsichtigte Bestätigung.** Das Kennzeichen endet mit jeder Fassung, die den Wert wiederholt, auch mit einer,
   die allein einen Teil hinzufügt.
4. **Kette.** D1 → D2 und D2 → D3 belegen nicht D1 → D3: Der mittlere Wert kann beide Schreibweisen eines Namens lesen,
   der letzte nur die neue. Ohne Restore schadet das nicht, weil die Bibliothek ihre Objekte kennt.
5. **Neuer Nachweis.** Die Suche läuft bei jeder Prüfung neu. Liefert der Betreiber später den Nachweis D2 → D5 für eine
   geplante Umstellung aus, hält D5 als möglicher späterer Wert die laufende Bindung an. Umgekehrt verschwindet D2 aus
   der Suche, wenn der Nachweis D1 → D2 mit der letzten Sicherung entfällt.

## Entscheidung

Wir wählen **ein Kennzeichen, das beim Restore alle in Frage kommenden Werte festhält und erst mit einer ausdrücklichen
Bestätigung endet**.

- **Festgehalten** werden beim Restore der geltende Wert und jeder, der von ihm aus nach den Nachweisen der Komposition
  als späterer erreichbar ist. Später gelieferte Nachweise ergänzen die Liste nicht. Ein weiterer Restore ergänzt sie um
  seine Werte und streicht keinen.
- **Verglichen wird** der geltende Wert mit jedem festgehaltenen. Für jeden braucht es einen unmittelbaren Nachweis;
  eine Kette genügt nicht. Fehlt einer, wartet die Bindung, auch mit Entzügen, und meldet es.
- **Eine Ablösung** übernimmt das Kennzeichen. Danach zählen allein Nachweise für die neue Umsetzung.
- **Bestätigung** ist allein eine nach dem Restore vorgelegte Fassung, die mit der geltenden ganz übereinstimmt, mit der
  üblichen Freigabe durch eine zweite Person. Eine Änderung der Teile, der Umsetzung oder eine Ablösung bestätigt
  nichts.
- **Kein Rückschritt:** Läuft die Bindung mit dem geltenden Wert, wird ein Wert abgewiesen, mit dem sie warten müsste.
  Wer ihn will, erbringt den Nachweis oder bestätigt vorher den geltenden.
- **Kein Festhängen:** Wartet sie, darf auf einen anderen Wert gewechselt werden, wenn der Nachweis vom geltenden oder
  von einem festgehaltenen aus besteht. So führt auch von einem falsch gewählten D3 ein Weg zurück.

**Wege, auf denen sich der geltende Wert nach einem Restore ändert:**

| Weg | Ergebnis | Fall |
|---|---|---|
| D1 bleibt, D2 war in Gebrauch | wartet, bis die Umkehrung D2 → D1 belegt, ein passender Wert freigegeben oder D1 bestätigt ist | `PRV-CT-105`, schon vorhanden |
| Freigabe von D2, D1 → D2 belegt | läuft | `PRV-CT-105`, schon vorhanden |
| Freigabe von D3, D2 → D3 nicht belegt | wartet; mit dem Nachweis läuft sie | (a) |
| D4 nach D2 in Gebrauch, D1 → D4 nicht belegt | Freigabe von D4 gelingt über D2 → D4; wartet, bis D1 → D4 belegt oder D4 bestätigt ist | (b) |
| D2 läuft, neuer Wert D5, allein D2 → D5 belegt | Freigabe abgewiesen, D2 läuft weiter | (b) |
| Zurück von D3 auf D1 oder D2, ohne Nachweis von D3 aus | Freigabe gelingt; mit D2 läuft sie, mit D1 wartet sie | (c) |
| Ablösung mit gleichem oder anderem Wert | Kennzeichen geht über; wartet wie die Vorgängerin | (d) |
| Neue Fassung allein mit weiteren Teilen | Kennzeichen bleibt; wartet wie zuvor | (e) |
| Gesperrte Bindung mit anderem Wert erneut vorgelegt | wie eine neue Fassung | (a) |
| Zweiter Restore, Kennzeichen steht in der Sicherung | die früheren und die neuen Werte sind festgehalten | (f) |
| Zweiter Restore auf eine Sicherung ohne Kennzeichen | der Wert dieser Sicherung und alle von ihm aus späteren sind festgehalten | (f) |
| Vorlage zur Bestätigung stand schon vor dem zweiten Restore | bestätigt nichts | (f) |

**Offener Schreibaufruf unter dem alten Wert** ([ADR-0183](0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md)):
Kennt die Sicherung ihn, bleiben seine Sperre und seine Frist unverändert, und die Frist läuft auch, während die Bindung
wartet. Solange sie wartet, beginnt auch kein Entzug trotz Sperre, denn sein Lesen könnte falsch sein. Danach sendet er
sofort und ist erst nach dem Ende der Frist `VERIFIED`. Kennt die Sicherung den Aufruf nicht, bleibt es bei der dort
akzeptierten Grenze; findet der geltende Wert die Objekte nachweislich, zeigt die Drift-Prüfung eine späte Wirkung.

**Ausweg, wenn ein Nachweis fehlt.** Einer von dreien steht immer offen:

1. **Nachweis erbringen:** Der Betreiber lässt `PTC-CT-08` für das fehlende Paar laufen und liefert das Ergebnis mit der
   Komposition aus. Eine neue Freigabe ist nicht nötig. `findings` zeigt `CAPABILITY_MISSING`.
2. **Den passenden Wert freigeben,** meist den zuletzt benutzten.
3. **Bestätigen:** Besteht der Vertragsfall nicht, weil die Werte Namen wirklich verschieden schreiben, prüft die
   Fachdomäne das Ziel selbst, etwa mit ihrer lesenden Abfrage, bereinigt dort, was der geltende Wert nicht findet, und
   legt die geltende Fassung unverändert neu vor. Eine zweite Person gibt sie frei.

Der dritte Weg braucht keinen Nachweis und keinen Zugriff der Bibliothek; dauerhaft hängen bleibt deshalb nichts.

## Frage an den Operator

Nach einer Wiederherstellung aus der Sicherung kann eine Zielbindung mit einer Konfiguration laufen, die später
angelegte Zugänge im Ziel nicht findet. Heute würde ein Entzug dann in seltenen Fällen fälschlich als erledigt gelten.
**Darf die Bibliothek in diesen Fällen warten und melden, statt weiterzuarbeiten, bis der fehlende Nachweis da ist oder
zwei Personen bestätigen, dass im Ziel nichts übersehen wird?**

**Empfehlung: ja.** Zu wissen ist: Solange sie wartet, laufen auch Entzüge dieser Bindung nicht; der Zugang besteht
weiter, ist aber gemeldet. Betroffen sind allein Fachdomänen außer `iam`, allein nach einer Wiederherstellung mit Angabe
und allein, wenn sich die Konfiguration geändert hat. Eine Änderung des Lastenhefts ist nicht nötig. Bei einem Nein
bleibt der Fehler, und Slices, die den Prüfwert oder die Ablösung bauen, können nicht beginnen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Regel lassen, Hinweis in der Anleitung | Nichts zu bauen | Ein Entzug gilt als erledigt, obwohl der Zugang besteht |
| B — Wie im Review vorgeschlagen: ein gemerkter Wert, eine Kette von Nachweisen genügt, eine Ablösung mit gleichem Wert bestätigt | Seltener Warten, kleinste Änderung | Lücken 3 bis 5 bleiben; von einem falsch gewählten Wert führt ohne Nachweis kein geprüfter Weg zurück |
| C — Nach jedem Restore gilt „nicht vorhanden“ für alle Ressourcen als ungeklärt, bis ein Lesen sie zeigt | Kein Vergleich von Werten | Was nie angelegt wurde, bliebe für immer ungeklärt; fast jeder Restore bräuchte Entscheidungen von Hand |
| **D — beim Restore festgehaltene Werte, unmittelbare Nachweise, ausdrückliche Bestätigung (gewählt)** | Schließt alle fünf Lücken; Ausweg in jedem Fall | Mehr Nachweise oder eine Bestätigung nötig, wenn mehrere Werte im Spiel sind |

## Konsequenzen

- Positiv: Kein Wechsel des Werts nach einem Restore hebt die Prüfung unbemerkt auf.
- Negativ, akzeptiert: Auch ein erprobter, nie freigegebener Wert zählt, wenn sein Nachweis beim Restore vorliegt.
  Unterscheiden kann ihn die Bibliothek nicht; der Ausweg ist die Bestätigung.
- Grenze, wie bisher: Beim Restore läuft die Komposition mit den Nachweisen aller späteren Werte. Fehlt dann einer,
  fehlt sein Wert in der Liste auch später. Die Betriebsdokumentation zum Restore sagt das.
- Negativ, akzeptiert: Die Bestätigung ist eine Aussage zweier Personen, die die Bibliothek nicht prüft. Sie gilt für
  die geltende Fassung; vor einem weiteren Wechsel des Werts wartet die Fachdomäne einen vollständigen Bestandslauf ab.
- Grenze: Eine Bindung, die erst nach der Sicherung entstand, fehlt nach dem Restore ganz und trägt kein Kennzeichen.
  Wird sie neu vorgelegt, sind ihre früheren Objekte unbekannter Bestand, wie bei jedem Restore.
- Grenze: Verglichen werden Werte der Konfiguration. Ein Wechsel allein der Version des Connectors bei gleichem Wert
  verlangt wie bisher keinen Nachweis `PTC-CT-08`.
- Folgepflicht: Die Betriebsdokumentation zum Restore nennt die drei Auswege und empfiehlt, `PTC-CT-08` für einen neuen
  Wert gegen jeden zu fahren, den eine aufbewahrte Sicherung nennt oder der danach galt.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-105` mit den Teilfällen (a) bis (f) und dem offenen Aufruf | `make test` |

## Entwurf der Spezifikation

Gilt erst mit der Annahme; bis dahin bleibt `spec/` unverändert.

**SPEC-675 Nr. 3 b),** letzter Satz des Absatzes zu `configurationDigest`, statt „solange eine aufbewahrte Sicherung den
früheren nennt oder einen Wert, …“:

> Die Komposition hält ihn vor, solange eine aufbewahrte Sicherung oder ein Kennzeichen nach einem Restore den früheren
> nennt oder eine aufbewahrte Sicherung einen Wert, von dem aus der frühere über solche Nachweise erreichbar ist.

**SPEC-675 Nr. 3 b),** der Absatz „Nach einem Restore“ lautet:

> **Nach einem Restore:** Mit `RestoreNotice` kennzeichnet `applyRestore` jede Bindung einer Fachdomäne außer `iam`, die
> nicht `RETIRED` ist. Das Kennzeichen hält den zuletzt freigegebenen Wert fest, auch einen leeren, bei einer nie
> freigegebenen Bindung den vorgelegten, und jeden, der von ihm aus über einen oder mehrere der Nachweise nach
> `PTC-CT-08`, die die Komposition dabei führt, als späterer erreichbar ist. Besteht es schon, kommen diese Werte zu den
> festgehaltenen hinzu. Solange es besteht, vergleicht die Bibliothek den geltenden Wert mit jedem anderen
> festgehaltenen; später gelieferte Nachweise fügen keinen hinzu. Ist für einen davon nicht belegt, dass der geltende
> die unter ihm angelegten Objekte liest, gilt für jeden Auftrag SPEC-677 Nr. 2 a) 4. wie ohne Nachweis, auch für einen
> Entzug nach SPEC-677 Nr. 3 e), und kein Bestandslauf beginnt (`CAPABILITY_MISSING`); `findings` und der
> Initialisierungsbericht zeigen denselben Code. Der Beleg ist die bestandene Umkehrung oder ein Nachweis, der den
> geltenden als späteren nennt, je unmittelbar für die beiden Werte; eine Kette genügt nicht. Nach einer Ablösung (Nr.
> 7) zählt allein ein Nachweis für die Umsetzung der Nachfolgerin, auch für einen festgehaltenen Wert, der dem geltenden
> gleicht. Das Kennzeichen endet allein mit der Freigabe einer nach dem letzten Restore vorgelegten Fassung, die in
> jeder Angabe außer `leftParts`, die leer ist, mit der geltenden übereinstimmt. Damit bestätigt die Fachdomäne, dass im
> Ziel kein unter einem anderen Wert angelegtes Objekt besteht, das der geltende nicht findet. Solange es besteht, ist
> eine Vorlage mit dem Inhalt der geltenden Fassung deshalb eine neue Fassung und verwirft keine. Eine Fassung, die beim
> Restore schon vorgelegt war, beendet es nicht.

**SPEC-675 Nr. 5 a)** bleibt: Die Ausnahme „außer solange das Kennzeichen nach einem Restore besteht“ trägt die
Bestätigung.

**SPEC-675 Nr. 5 b),** im Absatz zum Nachweis der Freigabe, nach „für Umsetzung und Wert beider Stände.“:

> Wartet die Bindung nach einem Restore (Nr. 3 b)), genügt dafür auch der Nachweis von einem Wert aus, den das
> Kennzeichen festhält; ein festgehaltener Wert braucht bei gleicher Umsetzung keinen. Wartet sie nicht und müsste sie
> es mit dem vorgelegten Wert, ist die Freigabe `CAPABILITY_MISSING`.

Der folgende Satz beginnt „Fehlt ein verlangter Nachweis, ist sie `CAPABILITY_MISSING`, …“.

**SPEC-675 Nr. 7 b),** nach „und die der Nachfolgerin, sonst `CAPABILITY_MISSING`.“:

> Trägt die Vorgängerin das Kennzeichen nach einem Restore, ist die Freigabe auch dann `CAPABILITY_MISSING`, wenn die
> Vorgängerin nach Nr. 3 b) nicht wartet und die Nachfolgerin es müsste.

**SPEC-675 Nr. 7 c),** nach „und treten zu deren eigenen, `confirmedAt` nicht.“:

> Das Kennzeichen nach einem Restore (Nr. 3 b)) geht mit den festgehaltenen Werten auf die Nachfolgerin über und ersetzt
> ihr eigenes; trägt die Vorgängerin keines, entfällt auch das der Nachfolgerin.

**SPEC-679 Nr. 3,** statt „führt das Kennzeichen nach einem Restore (SPEC-675 Nr. 3 b))“:

> führt das Kennzeichen nach einem Restore mit den dort festgehaltenen Werten und der Angabe, welche vorgelegte Fassung
> beim letzten Restore schon bestand (SPEC-675 Nr. 3 b))

**`PRV-CT-105`,** nach „Nach Freigabe des mittleren wartet er weiter.“:

> D1 ist der wiederhergestellte Wert, D2 der spätere, D1 → D2 ist belegt. (a) Freigabe von D3, nach dem Restore allein
> gegen D1 belegt, als neue Fassung und als erneute Vorlage einer gesperrten Bindung: Der Entzug wartet weiter; wird der
> Nachweis D2 → D3 nachgeliefert, läuft er ohne neue Freigabe. (b) D2 → D4 ist beim Restore belegt, D1 → D4 nicht, das
> Objekt entstand unter D1 nach der Sicherung, und D4 findet es nicht: Die Freigabe von D4 gelingt, der Entzug wartet.
> Eigener Lauf ohne D4: D2 ist freigegeben und läuft, danach kommt der Nachweis D2 → D5 hinzu: D2 läuft weiter, die
> Freigabe von D5 ist `CAPABILITY_MISSING`. (c) Aus (a) mit wartendem D3 zurück auf D1 und in eigenem Lauf auf D2, ohne
> Nachweis von D3 aus: Die Freigabe gelingt; mit D1 wartet er, mit D2 läuft er. (d) Ablösung nach dem Restore, mit D1
> und in eigenem Lauf mit D3: Er wartet; nach der Bestätigung an der Nachfolgerin läuft er. (e) Neue Fassung mit D1 und
> einem weiteren Teil: Er wartet. (f) Sicherung mit Kennzeichen und geltendem D3, danach D6 freigegeben, zweiter
> Restore: Festgehalten sind D1, D2, D3 und D6. Eine zur Bestätigung schon vor diesem Restore vorgelegte Fassung wird
> freigegeben: Er wartet weiter. Offener Aufruf unter D1 in der Sicherung, Operation mit `PTC-CT-15`: Während des
> Wartens kein Aufruf des Entzugs; danach wird er vor dem Ende der Frist gesendet und erst danach `VERIFIED`.

„Geltender Wert erneut freigegeben: Er läuft.“ wird „Geltende Fassung unverändert erneut vorgelegt und freigegeben: Er
läuft.“

## Rote Mutationen

| Mutation | Rot in `PRV-CT-105` |
|---|---|
| Verglichen wird mit den vom geltenden statt vom wiederhergestellten Wert aus erreichbaren | (a) |
| Der wiederhergestellte Wert selbst wird nicht verglichen | (b) |
| Eine Kette von Nachweisen genügt | (b) |
| Ein später gelieferter Nachweis ergänzt die Liste | (b) |
| Von einem laufenden Wert ist der Wechsel auf einen wartenden möglich | (b) |
| Der Rückweg verlangt den Nachweis vom geltenden Wert aus | (c) |
| Die Nachfolgerin trägt kein Kennzeichen | (d) |
| Eine Ablösung mit gleichem Wert beendet das Kennzeichen | (d) |
| Jede Fassung mit gleichem Wert beendet das Kennzeichen | (e) |
| Ein zweiter Restore ersetzt die festgehaltenen Werte | (f) |
| Eine beim Restore schon vorgelegte Fassung bestätigt | (f) |
| Der Entzug trotz Schreibsperre läuft auch ohne Nachweis | offener Aufruf |

## Sicht

Keine Änderung.

## Gesucht nach

`configurationDigest`, `PTC-CT-08`, „Kennzeichen“, „Nach einem Restore“, `applyRestore`, `RestoreNotice`,
`CAPABILITY_MISSING`, `confirmedAt`, „neue Fassung“ in Spezifikation und Sicht. Gelesen: `SPEC-428` Nr. 1, `SPEC-675`
Nr. 3, 5 und 7, `SPEC-677` Nr. 2 bis 4, `SPEC-678` Nr. 2, `SPEC-679` Nr. 2 und 3, `SPEC-680`, `SPEC-681`, `SPEC-682`.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass eine Bindung nach einem Restore wartet, obwohl der spätere Wert nie freigegeben war, und
  die Bestätigung im Betrieb nicht rechtzeitig zu erhalten ist.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist Befund F-1 beim Gegenlesen der Übernahme.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
