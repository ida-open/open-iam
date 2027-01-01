# Review-Report: slice-642, Nachschau — 2027-01-01

**Review-Art:** Plan, gemeinsam mit dem Spezifikationstext; Nachschau zum Review vom selben Tag.

**Gegenstand:** `6e0e97320..4d577e535` auf dem Zweig `slice-642`: `38c97008a` (`spec/specification.md`),
`1963de5a9` und `4d577e535` (Plan). Dazu `dc1284aa9` auf dem Zweig `642-plan-main`, verglichen mit `a6d4a8a20`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Erster Report, F-1 bis F-7; `SPEC-041`, `SPEC-124`, `SPEC-166`, `SPEC-309`, `SPEC-401`, `SPEC-402`, `SPEC-457`,
  `SPEC-461`, `SPEC-463`
- [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [`LH-FA-12`](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); dazu die in der Tabelle zum Lastenheft
  genannten Anforderungen auf Zusagen zum Entzug
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
- Code: `AssignmentGate.kt`, `RulePackageCatalog.kt`, `RuleStands.kt`, `RecalculationScheduler.kt`, `ProcessKernel.kt`,
  `ProcessStandwahl.kt`, `StepFailure.kt`

Gelesen, nicht gebaut: Mutationen sind auf Herstellbarkeit am Text und Code beurteilt, keine lief.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Ein fälliger Entzug eines Prozesses wartet ohne Höchstzahl, solange ein fremdes Paket nicht lädt. Das Lastenheft verbietet es nicht und erlaubt es nicht ausdrücklich. Szenario: Ein Prozess schrieb eine Angabe, danach soll er U die Rolle beenden; ein anderes Paket ist beschädigt. U behält die Rolle bis zur Reparatur. Das ist eine Abwägung zwischen Entzug und späterem Recht, die der Nutzer trifft. | [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md`, `SPEC-457` Nr. 6 i) (2); Plan §3 · „Allein Entzüge laufen so weiter“ | nein | Sicherheitsabwägung ohne Entscheidung |
| N-2 | MEDIUM | „Oder ein anderer an seiner Stelle aktiv ist“ trifft bei beschädigtem Inhalt nicht zu. Führt die neue Version ein berechnetes Attribut, lädt die Aktivierung den abgelösten Stand desselben Pakets, um geänderte Regeln zu finden, und scheitert daran. Szenario: Der Betreiber gibt eine reparierte Version frei; die Aktivierung wird abgewiesen, und der Entzug wartet weiter. Es hilft dann allein, den gespeicherten Inhalt wiederherzustellen. Ist der Inhalt unversehrt und nur nicht typprüfbar, gelingt die neue Version nach diesem Weg. | `SPEC-463` Nr. 5 | `SPEC-457` Nr. 6 i) (2); Plan §3, V5; `RulePackageCatalog.kt` · `affectedTypes` | ja — Aktivierung über einem Stand mit fehlendem Inhalt | Ausweg nicht belegt |
| N-3 | LOW | Der Vergleich mit `PSEUDONYMIZATION_UNAVAILABLE` trägt nur halb: Beides behebt allein der Betrieb, und `FAILED` verlöre den Entzug. Dort fehlt aber eine Eingabe des Schritts selbst, hier stört ein fremdes Paket. `SPEC-124` sagt für die Übernahme gerade: „einer aus einem anderen Paket wartet nicht auf sie“. Die neue Ausnahme steht dort nicht daneben. | `SPEC-124` „Übernahme nicht möglich“ | Plan §3 · „wie bei `PSEUDONYMIZATION_UNAVAILABLE`“ | nein | zwei Stellen derselben Festlegung ohne Abgleich |

## Korrekturvorschläge

- **N-1:** Vorlage unten. Stimmt der Nutzer zu, bleibt der Text. Plan §3 nennt dann die Entscheidung mit Datum.
- **N-2, `SPEC-457` Nr. 6 i) (2):** „sobald der Stand lädt oder ein anderer an seiner Stelle aktiv ist“ bleibt als Ziel
  richtig. Ein eigener Slice lässt die Aktivierung über einem nicht ladbaren abgelösten Stand desselben Pakets zu: Alle
  berechneten Attribute der neuen Version gelten dann als geändert. Bis dahin nennt `auftraege-und-warteschlangen.md`
  als Abhilfe bei beschädigtem Inhalt allein dessen Wiederherstellung. V5 prüft den Kern gegen ein Double und bleibt.
- **N-3, `SPEC-124`:** Nach „wartet nicht auf sie“ ergänzen: „, außer wenn er die Frage nach SPEC-457 Nr. 6 i) stellen
  muss“.

## Antworten

**Begründung für das Warten.** Sie stimmt, und der Vorschlag aus dem ersten Report, Entzüge mit den Urhebern aller
Einträge laufen zu lassen, war insoweit falsch. `SPEC-402` Nr. 7 b) vereinigt die Urheber jeder schreibenden
Transaktion in den Stand, auch bei `NO_EFFECT`, und entfernt keinen. `AssignmentGate` schreibt beim Beenden die Urheber
in die Zuweisungslage und liest sie bei der nächsten Zuweisung derselben Rolle als auslösende Personen. Wer zu Unrecht
darin steht, erhielte die Rolle aus keinem Prozess mehr.

**Lastenheft.** Kein Widerspruch:

| Stelle | Zusage | Betroffen |
|---|---|---|
| [`LH-FA-12`](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik) | Validierungsregeln halten Austritt, Fristende, Widerruf und Rezertifizierung nicht auf | nein, andere Ursache und andere Wege |
| [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [`LH-FA-41`](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), [`LH-FA-42`](../../spec/lastenheft.md#lh-fa-42--rezertifizierung), [`LH-FA-52`](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) f) und g) | Austritt, Fristende und Entscheidung eines Prüfenden entziehen | nein, sie stellen die Frage nicht |
| [`LH-FA-40`](../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod) d) | kein automatischer Entzug bei einem Konflikt | nein |
| [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | Eine geänderte Angabe des auslösenden Objekts hält einen späteren Entzug nicht auf | nein, hier lädt ein Regelstand nicht |
| [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f) | keine Zwischenspeicherung der Policy verzögert einen Entzug | nein |

**Welche Entzüge warten.** Allein `END_ASSIGNMENT`, `DELETE_RELATION` und `REPLACE_RELATION` eines Prozesses auf
„Objekt geändert“, der schon eine Angabe des Objekts schrieb oder ausließ, und nur, wenn deren Eintrag weitere Urheber
nennt. `DELETE_RELATION` und `REPLACE_RELATION` laden in Validierung und Neuberechnung ohnehin alle aktiven Stände;
für sie ändert sich kaum etwas. Neu ist das Warten für `END_ASSIGNMENT`.

**Andere Wege ohne Warten.** Eine Zuweisung aus einer Regel endet auch durch direkten Entzug (`role.revoke`),
Fristende, Austritt und Rezertifizierung (`SPEC-309` Nr. 5 und 6). Ein dazu Berechtigter kann die Rolle also sofort von
Hand entziehen.

**Dauer und Sichtbarkeit.** Ohne Grenze, bis der Stand lädt; der Abstand wächst bis 300 s. Sichtbar ist es im Zähler mit
Alarm, im Logeintrag und bei fehlendem oder verändertem Inhalt im Audit. Eine Person benachrichtigt das Framework nicht.
Ein solcher Stand fällt aber auch sonst auf: Jede Objektänderung des Mandanten, die Neuberechnungen einplant, lädt alle
aktiven Stände. Ein schon geladener Stand bleibt im Speicher; der Fehler zeigt sich deshalb oft erst nach einem
Neustart.

**Entzug sofort, ohne dauerhaft größere Menge.** Zwei Wege:

| Weg | Folge | Aufwand |
|---|---|---|
| Abhängigkeiten bei der Aktivierung eigens speichern, mit eigenem Prüfwert, und die Frage daraus beantworten | Die Antwort ist genau, auch wenn der Inhalt des Pakets fehlt. Kein Entzug wartet, nichts wird berichtigt | ein Slice mit ADR, Schemaänderung und Übernahme des Bestands |
| Urheber am Stand als offen vermerken und nach der Reparatur berichtigen | Jede spätere Zuweisung muss auf die Berichtigung warten; auch Relation, Ereignis und Folgeaufträge tragen die offene Menge | etwa zwei Slices mit ADR, Port, Schema und Vertragsfällen |

Der erste ist besser und lässt sich später ergänzen, ohne den jetzigen Bau zu ändern.

## Stand der Befunde aus dem ersten Report

| ID | Stand |
|---|---|
| F-1 | behoben: nichts Endgültiges, nichts festgehalten; offen ist allein die Entscheidung zu N-1 |
| F-2 | behoben: Ereignis je Durchlauf, Zähler und Logeintrag; V4 |
| F-3 | behoben: Der Satz ist entfallen |
| F-4 | behoben: V1 bis V5 und W9 decken Typ, Mandant, Typprüfung, `unknown`, offene Positionen und Erholung |
| F-5 | behoben: `642-plan-main` |
| F-6 | behoben |
| F-7 | behoben: W7 |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Bedingung in (1), wann gefragt wird | geprüft, ohne Befund: Ändert kein ungelesener Eintrag die Menge, ist die Antwort ohne Belang |
| V1 bis V5, W7 bis W9, W8 d) | geprüft, ohne Befund: je Zelle ist mindestens eine genannte Mutation am Code herstellbar; W8 d) folgt aus `SPEC-401` Nr. 4 a) (3) |
| `StepFailure.kt` neu im Umfang | geprüft, ohne Befund: Kein anderer laufender Plan nennt die Datei |
| `642-plan-main` | geprüft, ohne Befund: vier Plandateien, keine Zusage und kein Code; ohne Konflikt mit `main` und mit dem Zweig zusammenführbar. Der Abgleich vor A ist nicht zwingend nötig und schadet nicht |
| Decken-Regel | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Sicherheitsabwägung ohne Entscheidung · Ausweg nicht belegt · zwei Stellen derselben
Festlegung ohne Abgleich

## Verdikt

**Merge-blockierend:** N-1 allein für V4 und V5, bis der Nutzer entschieden hat. N-2 und N-3 blockieren nicht.

**Startreife:** W7, V1 bis V3, W8 mit d) und W9 hängen an keiner offenen Frage und können beginnen, sobald
`642-plan-main` auf `main` liegt. Das darf jetzt geschehen. V4 und V5 folgen nach der Entscheidung. Eine weitere
Nachschau ist nicht nötig, wenn der Nutzer dem Text zustimmt.

**Vorlage für den Nutzer:**

> Ein Prozess soll einer Person eine Rolle entziehen, aber ein anderes Regelpaket im selben Mandanten ist beschädigt.
> Dann lässt sich nicht sicher sagen, wessen Angaben zu diesem Schritt geführt haben. Wir schlagen vor, dass der Entzug
> wartet, bis das Paket repariert ist; so lange behält die Person die Rolle, der Betrieb sieht es, und ein Berechtigter
> kann sie sofort von Hand entziehen. Die Alternative ist, sofort zu entziehen; dann könnten Unbeteiligte diese Rolle
> später nie mehr aus einem Prozess erhalten. Soll der Entzug warten?

**Übergabe:** Die Findings gehen an den Verfasser von Spezifikation und Plan, N-1 über die Koordination an den Nutzer.
Der Report ersetzt keine Verifikation.
