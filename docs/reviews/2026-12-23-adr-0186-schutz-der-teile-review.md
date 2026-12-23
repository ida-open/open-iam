# Review-Report: ADR-0186, Schutz der Teile beim Schreiben — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md) in `ad3ff4844` auf dem Zweig
`plan-start`, gelesen gegen Spezifikation und Lastenheft in `243b386e6`, also samt der danach angenommenen
[ADR-0184](../plan/adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) bis d)
- [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md)
- SPEC-675 Nr. 1, 3, 5 bis 7; SPEC-677 Nr. 1 bis 6; SPEC-678; SPEC-681; SPEC-682
- slice-541 und slice-663, die Stellen zu Datentypen und Signaturstand
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt. Die Aussagen zu OVN, SR
Linux und Open vSwitch sind Angaben der Fachdomäne und hier nicht geprüft.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Schreiben bei bekannt offenem Fenster braucht einen Satz im Lastenheft. Die Lesart der ADR trägt nicht. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), Negative (Capability) | ADR · „Verlangt das Lastenheft mehr?“ | nein, Review | Lastenheft durch Lesart geändert |
| F-2 | HIGH, blockiert | Die Frage an den Operator verschweigt die schwerste Folge und eine naheliegende mittlere Antwort. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) | ADR · „Frage an den Operator“ | nein, Review | Entscheidungsfrage unvollständig |
| F-3 | HIGH, blockiert | Der Connector soll erneut lesen, wenn `partsGuarded` „nicht nachgewiesen“ ist. Das weiß er nicht: Die Nachweise hält die Komposition. | SPEC-678 Nr. 1, Nr. 2 | ADR · Entwurf zu SPEC-678 Nr. 1 | ja, `PTC-CT-16` | Bedingung am falschen Ort |
| F-4 | MEDIUM | Misslingt das Lesen bei einer Anlage, gelten zwei Regeln: `REJECTED` mit `WRITE_LOCKED` nach dem Bestand, `RETRYABLE` nach dem Entwurf. | SPEC-678 Nr. 1, `PTC-CT-14` | ADR · Entwurf zu SPEC-678 Nr. 1 | ja, `PTC-CT-16` | Zwei Regeln für einen Fall |
| F-5 | LOW | Greift die Absicherung, verlangt `PTC-CT-16` allein „nicht `APPLIED`“. `UNKNOWN` bestünde den Fall und sperrte die Ressource, obwohl sicher nichts geschehen ist. | SPEC-677 Nr. 3 | ADR · Entwurf zu `PTC-CT-16` | ja, `PTC-CT-16` | Orakel zu weit |

### F-1: Lastenheft

[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt, dass „nicht sicher
ausführbare Operationen“ vor dem Schreiben abgewiesen werden. Das Kriterium „Negative (Capability)“ sagt dasselbe für
eine nicht nachgewiesene Zielfähigkeit: kein Schreibaufruf. Die ADR liest i) so, dass allein gemeint ist, „was vor dem
Aufruf erkennbar unzulässig oder nicht bestimmbar ist“. Genau das leistet aber `partsGuarded`: Falsch heißt, vor dem
Aufruf ist bekannt, dass die Grenze nicht sicher gehalten werden kann. Auch nach dieser Lesart wäre abzuweisen.

Eine Freigabe durch eine zweite Person kann das Lastenheft nicht ersetzen. Das gilt für jede Antwort, bei der ohne
Nachweis geschrieben wird, auch wenn es allein Entzüge sind. Buchstabe j) ist nicht betroffen: Er regelt, was nach einem
Restore wartet, nicht den Umfang. Buchstabe e) ist erfüllt, weil der Umfang vor jedem Aufruf geprüft wird.

Wortlaut für i), nach „werden vor dem Schreiben abgewiesen.“, für die Antwort „Ja“:

> Kann ein Connector nicht ausschließen, dass eine Ressource zwischen der Prüfung und dem Schreibaufruf einen Bereich
> außerhalb der Zielbindung betrifft, gibt er das an. Geschrieben wird dann nur, wenn die Zielbindung diese Art von
> Ressourcen nennt und so freigegeben ist. Der Umfang wird in diesem Fall unmittelbar vor jedem Schreibaufruf erneut
> geprüft; betrifft die Ressource einen fremden Bereich, unterbleibt der Aufruf, auch ein Entzug. Ein Aufruf kann einen
> fremden Bereich dennoch treffen, der erst danach hinzukommt. Zeigt das folgende Lesen ihn, wird das gemeldet; nach
> einem Löschen ist es nicht feststellbar.

Neues Kriterium:

> - **Boundary (Umfang ändert sich vor dem Schreiben):** Gegeben: Ein Connector, der eine Änderung des Umfangs zwischen
>   Prüfung und Schreibaufruf nicht ausschließen kann. Wenn: Eine Zielbindung vorgelegt wird. Dann: Nennt sie die
>   betroffenen Arten von Ressourcen, und ohne Freigabe erfolgt kein Schreibaufruf. Kommt ein fremder Bereich nach dem
>   ersten Abgleich und vor der erneuten Prüfung hinzu, erfolgt kein Schreibaufruf, und die Abweisung wird gemeldet.

Für die mittlere Antwort aus F-2 lautet der zweite Satz: „Dann werden allein Entzüge ausgeführt, und nur, wenn die
Zielbindung diese Art von Ressourcen nennt und so freigegeben ist; jede andere Änderung wird abgewiesen.“ Im Kriterium
steht dann zusätzlich „eine Anlage wird abgewiesen“.

Die ADR ersetzt den Absatz „Verlangt das Lastenheft mehr?“ entsprechend und nimmt den Satz als Voraussetzung auf.

### F-2: Frage an den Operator

„Danach melden“ ist für das Löschen ehrlich beschrieben. Es fehlt der schwerere Fall:

1. Die Bibliothek legt eine Regel an, die Zugang gibt. Zwischen Prüfung und Schreiben kommt ein fremder Port zur Gruppe.
2. Die Regel öffnet jetzt auch dort Zugang. Das Lesen danach meldet es, zurückgenommen wird nichts.
3. Entfällt der Bedarf, findet die Prüfung den fremden Port und weist den Entzug ab (`QUARANTINED` mit
   `FIELD_NOT_MANAGED`). Der Zugang bleibt offen, bis ein Mensch die Gruppe im Ziel ändert.

Außerdem behauptet die Frage „in seltenen Fällen“. Eine Zahl dazu gibt es nicht.

Zwischen „Ja“ und „Nein“ liegt eine Antwort, die weder die Frage noch die Alternativen nennen: Ohne Nachweis laufen
allein Entzüge, angelegt und erweitert wird nichts. Das entspricht der Einschränkung, die
[ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) schon für einen Connector ohne `PTC-CT-14` zieht, und
schließt den Ablauf oben aus. Ein Entzug oder ein Löschen kann den fremden Bereich weiter treffen, nimmt dort aber
höchstens Zugang weg, solange Entfernen nicht erweitert. Der Preis: Auf solchen Zielen entsteht bis zum Nachweis nichts
Neues.

Wortlaut für die Frage:

> Manche Connectoren können nicht ausschließen, dass zwischen Prüfung und Schreiben ein fremder Bereich hinzukommt. Was
> dürfen sie, wenn die Vorlage das nennt und eine zweite Person sie so freigibt?
>
> - **Alles:** Solche Ziele sind voll nutzbar. Eine neue Regel kann aber auch in einem fremden Bereich Zugang öffnen.
>   Das wird gemeldet, und die Bibliothek nimmt es nicht zurück: Auch der spätere Entzug wartet, bis jemand den fremden
>   Bereich im Ziel löst. Ein Entzug oder ein Löschen kann einen fremden Bereich mit treffen; nach einem Löschen fällt
>   das nicht auf.
> - **Allein Entzüge:** Zugang in einem fremden Bereich wird so nicht geöffnet. Ein Entzug oder ein Löschen kann ihn
>   weiter treffen. Neues lässt sich auf diesen Zielen erst mit dem Nachweis anlegen.
> - **Nichts:** Solche Ziele sind bis zum Nachweis nur lesbar. Dann laufen dort auch keine Entzüge.
>
> Wie oft ein fremder Bereich gerade in diesem Zeitraum hinzukommt, ist nicht bekannt.

Welche Antwort die ADR empfiehlt, entscheidet der Architect. Die mittlere Antwort kommt als Option in die Tabelle der
Alternativen. Wird sie gewählt, ist in SPEC-677 Nr. 2 e) zu ergänzen:

> Nennt `unguardedClasses` die Klasse, ist jeder erweiternde und jeder neutrale Auftrag `CAPABILITY_MISSING`, ebenso
> jede Anlage; ein einschränkender läuft.

`PRV-CT-141` prüft dann statt „laufen Erweiterung, Entzug und `DELETE` beider“, dass an der genannten Klasse allein der
Entzug und das einschränkende `DELETE` laufen und die Erweiterung ohne Aufruf `CAPABILITY_MISSING` ist.

### F-3: Bedingung für das erneute Lesen

Ablauf: Der Deskriptor behauptet `partsGuarded = true`, `PTC-CT-16` ist nicht bestanden. Die Bibliothek trägt die Klasse
in `unguardedClasses` ein, und die zweite Person gibt sie im Vertrauen auf das erneute Lesen frei. Der Connector hält
sich selbst für abgesichert und liest nicht. Der Entwurf verlangt es zwar, doch der Connector kann die Bedingung nicht
auswerten. Ein fremder Teil, der nach dem Lesen der Bibliothek hinzukommt, wird getroffen. `PTC-CT-16` sieht das nicht,
weil es den zweiten Teil allein bei „Angabe falsch“ fährt.

Die Session trägt die Bindung, also auch die Liste. Damit genügt eine andere Bedingung. SPEC-678 Nr. 1, statt „Hat die
Klasse ein `partField`, umfasst die Bindung nicht das ganze Ziel und ist `partsGuarded` für die Klasse nicht
nachgewiesen, liest der Connector“:

> Nennt `session.binding.unguardedClasses` die Klasse, liest der Connector, gleich was sein Deskriptor zu `partsGuarded`
> angibt,

`PTC-CT-16`, statt „**Angabe falsch:**“:

> **Klasse in `session.binding.unguardedClasses`,** bei jeder Angabe:

Dazu die rote Mutation „Connector mit Angabe wahr liest trotz Eintrag in `unguardedClasses` nicht“.

### F-4: Misslungenes Lesen bei einer Anlage

SPEC-678 Nr. 1, am Ende des neuen Absatzes:

> Für eine Operation, die ändert, welche Teile die Ressource betrifft, gilt daneben die Regel oben: Nicht bestimmbare
> Teile sind `REJECTED` mit `WRITE_LOCKED`. `RETRYABLE` ist auch dort allein ein vorübergehend gescheitertes Lesen.

`PTC-CT-16`, statt „Lesen in `apply` gestört: `RETRYABLE`“: „Lesen in `apply` vorübergehend gestört: `RETRYABLE`“.

### F-5: Ergebnis bei greifender Absicherung

`PTC-CT-16`, statt „das Ergebnis ist nicht `APPLIED`“: „das Ergebnis ist `REJECTED` oder `RETRYABLE`, nie `APPLIED` oder
`UNKNOWN`“.

## Antworten auf die Prüffragen

- **Kleinste tragende Lösung?** Ja, nach F-3. Einfacher wäre, `unguardedClasses` nicht zu speichern, sondern beim Lesen
  der Bindung aus den Nachweisen abzuleiten; Umsetzung, Version und Konfiguration legen sie fest. Dann wüsste der
  Connector aber nicht, wann er lesen muss, und die Freigabe hielte nicht fest, was die Person gesehen hat. Beide Felder
  haben damit einen eigenen Zweck. Die Angabe je Klasse statt je Operation ist richtig, solange kein Ziel anderes
  braucht.
- **Vereinbar mit c), e), i), j)?** c), e) und j) ja. i) nein, siehe F-1.
- **Frage ehrlich genug?** Zum Löschen ja, zur Anlage nein, siehe F-2.
- **Heute angenommene ADRs,** [ADR-0180](../plan/adr/0180-wirkung-und-ende-der-loeschfreigabe.md) bis
  [ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md): kein Widerspruch gefunden. Der Entzug trotz Schreibsperre
  (SPEC-677 Nr. 3 e)) läuft weiter durch alle übrigen Prüfungen, also auch durch das erneute Lesen. Das erneute
  Wiederholen des geltenden Werts nach einem Restore bleibt möglich, weil die Liste nicht vom Aufrufer kommt. Die
  Zusätze zur geteilten Sperre betreffen andere Stellen.
- **Erster Signaturstand:** passt. Bis slice-663 umfasst jede Bindung das ganze Ziel, die Liste ist dort leer. Nach der
  Annahme gehören beide Felder in die Aufzählung der Datentypen in slice-541 §3, `PTC-CT-16` und `PRV-CT-141` in
  slice-663.
- **Vertragsfall mit OVSDB `wait`:** ausführbar. `wait` auf die gelesenen Mitglieder und die Änderung stehen in einer
  Transaktion; der Test hält sie an, ändert die Gruppe und lässt sie laufen. Schlägt `wait` fehl, bricht die ganze
  Transaktion ab. Eine Absicherung allein über den Stand der Regel wird rot, weil sich die Regel selbst nicht ändert.
- **Vertragsfall ohne Absicherung:** ausführbar. Der fremde Teil kommt zwischen `read` und `apply` hinzu, also an einer
  Stelle, die der Test steuert. Den Rest des Fensters innerhalb von `apply` prüft kein Fall; die ADR benennt ihn.
- **Mutationen:** Jede genannte wird an ihrem Fall rot. Es fehlt die aus F-3.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Neue Fassung, erneute Vorlage und Ablösung mit der neuen Liste (SPEC-675 Nr. 5 und 7) | geprüft, ohne Befund |
| Abweisung durch den Connector: `QUARANTINED` und `PROTECTIVE_MEASURE_BLOCKED` (SPEC-677 Nr. 2 e)) | geprüft, ohne Befund; gilt ohne Änderung auch hier |
| Lesen nach dem Schreiben: Auftrag bestätigt, `inSync` falsch, Meldung ohne Namen des Teils | geprüft, ohne Befund |
| `iam` und Bindungen der Art `target` | geprüft, ohne Befund; Liste leer |
| Kennungen `PTC-CT-16` und `PRV-CT-141` | geprüft, ohne Befund; frei |
| Teilweise Ablösung von [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) | geprüft, ohne Befund; trifft genau die Aussage zum Deskriptor |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 (F-1, F-2, F-3) |
| MEDIUM | 1 (F-4) |
| LOW | 1 (F-5) |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Lastenheft durch Lesart geändert · Entscheidungsfrage unvollständig · Bedingung am
falschen Ort · Zwei Regeln für einen Fall · Orakel zu weit

## Verdikt

**Noch nicht vorlagereif.** Der Ansatz trägt. Vor der Vorlage sind F-1 bis F-3 einzuarbeiten, F-4 und F-5 können mit.
Wird der Wortlaut übernommen, genügt ein Blick auf den Diff.

---

## Nachschau am Stand `90403c24c`

**Gegenstand:** allein der Diff von [ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md) mit der neuen
Empfehlung „Allein Entzüge“, gelesen gegen Spezifikation und Lastenheft desselben Commits. **Datum:** 2026-12-23.

F-1 bis F-5 sind eingearbeitet. Neu:

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH, vor der Vorlage | Das Kriterium „Negative (Capability)“ bleibt unverändert und verlangt weiter, dass auch der Entzug unterbleibt. Die ADR sagt das selbst. Mein Wortlaut zu F-1 hatte die Stelle ausgelassen. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) | ADR · „Wortlaut für das Lastenheft“ | nein, Review | Folgestelle nicht nachgezogen |
| N-2 | MEDIUM, vor der Vorlage | „Ohne `PTC-CT-14` allein entziehen“ steht in der ADR, aber nicht im Entwurf. Besteht ein Connector `PTC-CT-16` und nicht `PTC-CT-14`, fehlt seine Klasse in der Liste, und die alte Regel gilt: Bestehendes darf er ändern. | SPEC-678 Nr. 1, Nr. 2 | ADR · `Supersedes`; Entwurf zu SPEC-678 Nr. 2 | ja, `PRV-CT-141` | Entscheidung nicht im Entwurf |
| N-3 | MEDIUM, vor der Vorlage | Die Erstübernahme ist nicht geregelt. Entfernt sie ein Mitglied und schreibt zugleich ein eigenes Merkmal, liefe das Entfernen, der Rest wäre abgewiesen: Ein fremdes Objekt ist geändert und nicht übernommen. | SPEC-675 Nr. 5 c), d) | ADR · Entwurf zu SPEC-677 Nr. 2 e) | ja, `PRV-CT-141` | Randfall nicht geregelt |
| N-4 | MEDIUM, vor der Vorlage | Beim Ersetzen eines Werts bleibt der alte Zugang offen. Die ADR nennt das, die Frage an den Operator nicht. Bei geheimen Listen bleibt außerdem die Meldung aus, die es für andere Sperren gibt. | SPEC-677 Nr. 1 b), Nr. 7 a) | ADR · Frage 1; „Konsequenzen“ | teils, `PRV-CT-141` | Entscheidungsfrage unvollständig |
| N-5 | LOW | „ein Deaktivieren und ein Löschen, das keinen Zugang erweitert“: Der Nebensatz bezieht sich allein auf das Löschen. Auch ein Deaktivieren kann erweitern. | SPEC-675 Nr. 1, `absenceGrants` | ADR · „Wortlaut für das Lastenheft“ | nein, Review | Wortlaut mehrdeutig |

### Wortlaut

**N-1, Lastenheft,** Kriterium „Negative (Capability)“, letzter Satz:

> Dann: Erfolgt kein Schreibaufruf, außer einem Entzug nach i).

Das gilt auch für „Alles“, dort mit „außer nach i) bei so freigegebener Zielbindung“.

**N-2, SPEC-678 Nr. 2,** statt „Die Zusage gilt nur mit bestandenem Fall `PTC-CT-16`; sonst gilt falsch.“:

> Die Zusage gilt nur, wenn `PTC-CT-14` und `PTC-CT-16` bestanden sind; sonst gilt falsch.

Entscheidung Nr. 2 der ADR nennt ebenfalls beide Fälle. In `PRV-CT-141` nach „Behauptet der Deskriptor wahr ohne
`PTC-CT-16`: genannt.“: „Ebenso mit `PTC-CT-16` und ohne `PTC-CT-14`.“

**N-3, SPEC-677 Nr. 2 e),** am Ende des neuen Absatzes:

> `adopt` zu einer Ressource dieser Klasse ist `CAPABILITY_MISSING`, ohne Auftrag und ohne Übernahmeabsicht. Der Auftrag
> einer schon offenen Übernahme sendet nichts, auch nichts Einschränkendes, und geht mit diesem Code nach `QUARANTINED`.

In `PRV-CT-141`: „`adopt` an der zweiten: `CAPABILITY_MISSING`, kein Auftrag. Offene Übernahme mit einem zu entfernenden
und einem hinzuzufügenden Mitglied, neue Fassung nennt die Klasse: kein Aufruf.“ Rote Mutation: Das Entfernen der
Übernahme wird gesendet.

**N-4, Frage 1,** Antwort „Allein Entzüge“, statt des letzten Satzes:

> Neues lässt sich auf diesen Zielen erst mit dem Nachweis anlegen oder übernehmen, und Bestehendes erst dann erweitern
> oder sonst ändern. Soll ein Wert durch einen anderen ersetzt werden, bleibt bis dahin der alte bestehen, auch wenn er
> Zugang gibt. Beenden lässt er sich nur durch einen eigenen Entzug.

SPEC-677 Nr. 7 a), im Satz zu Feldern mit `secret`, `UNION` und `grants`, statt „Hält eine Sperre für Erweiterungen (Nr.
6, SPEC-676 Nr. 3, SPEC-680) sie zurück“:

> Hält eine Sperre für Erweiterungen (Nr. 6, SPEC-676 Nr. 3, SPEC-680) sie zurück oder weist Nr. 2 e) sie wegen
> `unguardedClasses` ab

**N-5, Lastenheft i),** statt „Dann werden allein Entzüge ausgeführt, auch ein Deaktivieren und ein Löschen, das keinen
Zugang erweitert, und nur, wenn“:

> Dann werden allein Entzüge ausgeführt, auch als Deaktivieren oder Löschen, soweit sie keinen Zugang erweitern, und
> nur, wenn

### Antworten

- **Lastenheft-Satz und Kriterium:** in der Sache richtig, mit N-1 und N-5. Das neue Kriterium ist prüfbar und passt.
- **Gemischte Aufträge:** passt.
  - **Reihenfolge:** Einschränkendes läuft ohnehin zuerst, erweiterndes Entfernen zuletzt. Der Ausgang entspricht der
    Teilwirkung in SPEC-677 Nr. 4. Ein Auftrag in `QUARANTINED` hält einen späteren Entzug nicht auf.
  - **Ersetzen:** Bei Mitgliedern und Listen entfällt der alte Eintrag, der neue wird abgewiesen. Bei einem einzelnen
    Wert bleibt der alte (N-4).
  - **[ADR-0183](../plan/adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md):** Nach einem unbekannten Ausgang
    läuft der Entzug und wartet auf seine Bestätigung; erst danach endet der gemischte Auftrag. Ein früherer
    erweiternder Aufruf wird nicht wiederholt, bleibt aber bis zum Ende seiner Frist als offen geführt. Das ist richtig.
- **Connectoren ohne `PTC-CT-14`:** Die neue Grenze soll auch für sie gelten, und das ist folgerichtig: Wer die Teile
  nicht belegt bestimmen kann, kann sie auch nicht belegt schützen. Im Entwurf steht es erst mit N-2.
- **Fragetext:** Die drei Antworten und die Aufteilung in drei Fragen sind richtig. Es fehlt N-4.

**Verdikt der Nachschau: vorlagereif, sobald N-1 bis N-4 übernommen sind.** N-5 kann mit. Bei Übernahme im Wortlaut ist
keine weitere Nachschau nötig.
