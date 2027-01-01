# Review-Report: Neuschnitt von slice-842 bis slice-845 — 2027-01-01

**Review-Art:** Plan, vor dem Bau; zu slice-842 Nachschau auf die Verkleinerung, slice-844 nur überflogen.

**Gegenstand:** Pläne slice-842 bis slice-845, dazu slice-841, slice-833 und Roadmap, auf `bc78273b5`, samt dem Abgleich
mit dem Entwurf der ADR zu Ergebnissen je Testklasse der Integration. Dieser Entwurf hat seinen eigenen Bericht.

**Skill:** `.harness/skills/reviewer.md` @ Version 19
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

Gelesen, nicht gebaut. Kein Gradle-, Gate-, Integrations- oder E2E-Lauf.

---

## slice-842: bestanden

Die Verkleinerung verliert nichts, was die Integration braucht.

| Herausgenommen | Ergebnis |
|---|---|
| E2E-Messlauf, Laufnachweis, einmalige Arbeit der E2E | reine E2E-Gegenstände, vollständig in slice-845 |
| `gradle.sh`, zusätzlicher E2E-Lauf vor dem Review | tragfähig: Der Build sieht die Umgebung des Aufrufs, und der Start der E2E ändert sich nicht |
| Probe am erzeugten Schema | am eingecheckten DDL ersetzt; den erzeugten Fall prüft slice-845 |
| Agent im Kindprozess, zwei Testprozesse | für die Integration entbehrlich: Ihre Testklassen starten nur `docker` und `keytool`. Trotzdem besser hier, siehe unten |

Ein Fehler, im Plan berichtigt: Die Sonde erfasst Dateien jetzt dort, wo das JDK sie öffnet. Die Gradle-Ablage
`.cache-gradle/` liegt im Arbeitsbaum. Nach dem Wortlaut ergäbe jedes geladene Archiv `DATEI`, und jede Klasse liefe
immer. Ausgenommen sind nun `.cache-gradle/` und der Klassenpfad.

## Sonde vollständig in slice-842

**Ja, das ist einfacher, und es reicht nicht, allein den Kindprozess zu verschieben.** Nach dem Plan ändert slice-845
drei Dinge an der Sonde: Agent im Kindprozess, Ablage je Testprozess und Kennzeichen für den Aufbau der Komposition.
Bleibt eines davon dort, erlischt die Freigabe aus slice-843 trotzdem.

Alle drei sind ohne Docker prüfbar. Der Plan ist entsprechend geändert:

- **slice-842:** A10 prüft eine kleine Kind-JVM im eigenen Testlauf, regulär und hart beendet. A17 prüft zwei
  Testprozesse, A18 einen benannten Abschnitt. Der Abschnitt ersetzt das Kennzeichen: Die Komposition steht als Zeile in
  der Liste der E2E, nicht in der Sonde. Misslingt A10 oder A18, liefert der Slice ohne den Teil und blockiert
  slice-843 nicht.
- **slice-845:** ändert weder Sonde noch Auswertung. A1 prüft die zwei echten E2E-Klassen mit eigener JVM. Die
  Erneuerung der Freigabe bleibt nur für den Fall, dass ein E2E-Lauf einen Fehler der Sonde zeigt.

Preis: slice-842 wächst um zwei Zellen und einen unerprobten Teil. Der Umfang bleibt in dem, was der Nutzer nach dem
Plan für slice-842 samt E2E freigegeben hat.

## Zwei Listen einmaliger Arbeit

**Mit der ADR vereinbar.** Der E2E-Lauf liest allein `einmalig-e2e.tsv`, die Integration allein `einmalig.tsv`.
slice-841 ergänzt nur die erste und lässt die Freigabe der Integration unberührt. Eine Methode, die beide Stufen
ausführen, steht in beiden. Der Text der Spezifikation spricht von „einer Liste“ und braucht einen halben Satz; er steht
im Bericht zur ADR.

## Findings

| # | Slice | Kategorie | Stand | Befund |
|---|---|---|---|---|
| H-1 | 843 | MEDIUM | offen | Die Freigabe setzt Läufe mit Übernahme voraus (B1, B2, C1). Ohne Freigabe ist die Übernahme aus, und ein Probelauf übernimmt nichts. So kann keine Einheit ihre erste Freigabe bekommen. |
| H-2 | 843 | MEDIUM | offen | Die 50 % gelten im Plan für alle Einheiten zusammen, im Entwurf der ADR je Einheit. Archiv und Keycloak-Connector hängen vor allem am Start ihrer Testumgebung und können die Grenze allein verfehlen, ohne dass es auffällt. |
| H-3 | 843 | MEDIUM | offen | Fällt die Testumgebung aus, sind alle Klassen bei gleichem Eingang rot und nach dem nächsten grünen Lauf alle `WECHSELND`. Ein Docker-Fehler schaltet die Übernahme so auf unbestimmte Zeit ab. |
| H-4 | 845 | MEDIUM | behoben | Der Runner löscht den Laufnachweis vor jedem Lauf und verlangt danach einen neuen. A7 verbietet beides; Messung B wäre über ihn gescheitert. Er steht jetzt in Dateitabelle, A7 und Startbedingung. |
| H-5 | 843 | LOW | behoben | DoD A sagte „ändert nie den Exit“, A4 verlangt bei einem Unterschied ohne Grund Exit 2. |

### Ersatztext

**H-1**, slice-843 §3, nach „Freigabe der Einheit“: „**Freigabelauf.** Die Belege entstehen in einem eigenen Target, das
allein auf ausdrücklichen Aufruf in einer Wegwerfkopie läuft. Es zeichnet auf und übernimmt dort ohne Freigabe, aus
einer eigenen, anfangs leeren Ablage, schreibt weder Stempel noch Laufnachweis und gilt nicht als Pflichtlauf. Es fährt
umgekehrte Reihenfolge und eingebaute Fehler und schreibt die Freigabedatei.“ Dateitabelle:
„`tools/repo/aufzeichnung-freigabe.sh`, `repo.mk` | create, update | A, B: Freigabelauf“. Neue Zelle A17: „Freigabelauf
ohne Freigabe: übernimmt allein aus eigener Ablage; `stempel/` und die Einträge des Rechners bleiben byte-gleich. Ein
nicht gefundener eingebauter Fehler: keine Freigabedatei“. Mutation: „Gemeinsame Ablage; Datei trotz Fehlschlag“. Probe.

**H-2**, slice-843 DoD C: „Für die Einheit der Persistenz ist über die Slices des Messberichts, die sie auslösten, die
Summe …“, am Ende: „Für jede andere Einheit gilt dieselbe Grenze. Hält eine sie nicht, bekommt sie keine Freigabe und
bleibt beim Stempel je Projekt; der Slice ist trotzdem erfüllt.“ C1: „je Einheit“.

**H-3**, slice-843, neue Zelle A18: „Dienst der Testumgebung im Lauf beendet oder Einrichtung gescheitert: kein Eintrag
und kein Vermerk, der Dienst ist genannt; nach dem nächsten grünen Lauf ist keine Klasse `WECHSELND`“. Mutation:
„Ausfall als Fehlschlag jeder Klasse vermerkt“. Probe.

## slice-845: Umfang

Er ist der herausgelöste E2E-Teil von slice-842. Hinzu kommen zwei kleine Dinge: der Umgang mit dem Laufnachweis samt
Runner, den das Review verlangt hat, und je ein Vergleichslauf der Keycloak-E2E mit und ohne Schalter (A4). Die im Plan
genannte Baufreigabe deckt den Messlauf; die zwei Zusätze sollte der Nutzer kennen.

## Reihenfolge: eine Frage an den Nutzer

Belegt ist, dass slice-843 vor slice-841 kommt. Der Plan nennt auch slice-844 vor slice-841 eine Entscheidung des
Nutzers; dafür lag kein Beleg vor. slice-844 hängt an slice-845, dessen Messwerten, einer eigenen ADR und einer
Baufreigabe. Bis slice-841 fertig ist, laufen die E2E ohne gültige Freigabe seriell: zuletzt 3.020 bis 4.282 s statt
1.007 bis 1.227 s je Lauf.

**Empfehlung:** slice-841 direkt nach slice-843, slice-844 danach. Nachteil: slice-844 braucht dann wohl einen eigenen
Freigabelauf für zwei Gruppen. Stimmt der Nutzer zu, entfällt slice-844 in slice-841 §4 und in der Roadmap als
Startbedingung.

## slice-844

Überflogen, kein Befund. ADR, Messwerte und Baufreigabe sind Voraussetzung.

## Verdikt

- **slice-842:** bestanden. Er wartet auf keinen offenen Befund.
- **slice-843:** nicht bestanden wegen H-1 bis H-3; der Zuschnitt trägt, der Ersatztext genügt.
- **slice-845:** bestanden mit den eingearbeiteten Änderungen.
