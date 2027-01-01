# Review-Report: slice-642 — 2027-01-01

**Review-Art:** Plan, gemeinsam mit dem Spezifikationstext vor dem Bau von Teil B.

**Gegenstand:** `4ebbb0411..84725eb6f` auf dem Zweig `slice-642`: `78c53a131` (`spec/specification.md`) und
`84725eb6f` (Pläne von slice-642 und slice-568, Welle 004, Roadmap). Code von Teil B liegt noch nicht vor.

**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-642, §1, §3 B, §4; §4 von slice-568; Pläne von slice-574 und slice-824 auf gemeinsame Pfade
- `SPEC-041`, `SPEC-124`, `SPEC-401`, `SPEC-402`, `SPEC-457`, `SPEC-461`, `SPEC-684`
- [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
- Code in `blf-process` (Standwahl, offene Wege, Fehlerfolge), `blf-engine` (Regelstände, Neuberechnung) und der
  Rechtevergleich in `blf-policy`; Diff von slice-568 bei `833673e95` gegen `a6d4a8a20`

Gelesen, nicht gebaut: Mutationen sind auf Herstellbarkeit am Text und Code beurteilt, keine lief.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Lädt ein aktiver Stand nicht, zählen Personen als auslösend, deren Angabe nicht einging. Erlaubt wird dadurch nichts zu Unrecht, aber die Folge ist endgültig statt vorübergehend. Szenario: U setzte `a`, und ein Eintrag zu `a` trägt U; der Befehl `ASSIGN_ROLE` für U liest allein `k` aus `s`. Ein fremdes Paket lädt kurz nicht. Der Befehl wird mit `OWN_ADVANTAGE_REJECTED` abgewiesen, die Instanz geht ohne Wiederholung nach `FAILED` oder lässt ihn aus. U erhält die Rolle auch danach nicht. Trägt der unbeteiligte Eintrag `unknown`, trifft es jede Person (`CAUSES_MISSING`). Ein Regelresultat und ein neuer Eintrag halten die zu große Menge fest; sie wirkt weiter, wenn der Stand wieder lädt. Auch ein `END_ASSIGNMENT`, das ein Verbot gegen U beendet, kann so endgültig scheitern, entgegen der Begründung des Plans. | [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) „Urheber, vollständig“ („Ein Mehr an Urhebern trifft allein, wer … wirklich beigetragen hat“) und Maßstab; [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md`, `SPEC-457` Nr. 6 i) und `SPEC-401` Nr. 4 a) (3); Plan §3 · „Solange der Stand nicht lädt, kann eine Zuweisung“ | ja — Fall in V2 | vorübergehender Ausfall mit endgültiger Folge |
| F-2 | MEDIUM | Der Ladefehler hinterlässt kein Ereignis, keinen Logeintrag und keinen Zähler. Szenario: Ein aktives Paket wird in der Datenbank verändert; zuerst stößt ein Prozessschritt darauf. Der Schritt läuft weiter, und niemand erfährt von der Veränderung, bis ein anderer Vorgang den Stand lädt. | [`LH-FA-14`](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) Negative („beim Laden … abgelehnt … und der Vorfall wird auditiert“); `SPEC-041` i) | `SPEC-457` Nr. 6 i) · „ein Ereignis nach SPEC-041 i) entsteht aus dieser Frage nicht“ | ja — Fall in V2 | Vorfall ohne Nachweis |
| F-3 | MEDIUM | „Ein Entzug hängt nicht am Stand eines anderen Pakets“ sagt zu viel. `DELETE_RELATION` und `REPLACE_RELATION` prüfen Validierungen, die selbst alle aktiven Stände laden; sie scheitern weiter daran. | `SPEC-461` Nr. 3 d); `ObjectValidations.kt` | `SPEC-457` Nr. 6 i) | nein | Text sagt mehr als die Quelle |
| F-4 | MEDIUM | V1 und V2 lassen Mutationen grün. V1: „Typ oder Mandant vertauscht“ wird nur rot, wenn ein zweiter Typ und ein zweiter Mandant dasselbe Attribut mit anderen Eingängen führen. V2: Eine gescheiterte Typprüfung ist im Code eine gewöhnliche `BlfException`, keine Ladeabweisung; wer allein diese fängt, bleibt grün. Ein schon geladener Stand kommt aus dem Cache, dann scheitert nichts. Der nicht ladbare Stand fehlt an offenen Positionen und für N. | `SPEC-041` d), `SPEC-463` Nr. 5 | Plan §3, V1, V2, W9 | ja — Wortlaut unten | Zustand ohne Zelle |
| F-5 | MEDIUM | `84725eb6f` lässt sich nicht einzeln auf `main` anwenden: zwei Konflikte im Plan von slice-642, weil die Zeilen aus Teil A dort fehlen. Ein Merge des Zweigs brächte den Code aus A mit, entgegen „Kein Teil geht vorab auf `main`“. `78c53a131` passt ohne Konflikt. | Plan §4 „Sperre bis B“ | Plan §4 · „diesen Stand samt der“ | ja, `git merge-tree` mit dem Elterncommit als Basis | Übergabe nicht ausführbar |
| F-6 | LOW | Der Abgleich in §4 nennt allein slice-568. slice-824 ändert ebenfalls `blf-api` und `signaturstand.txt`. Hauptdateien aus §3 B nennt weder slice-824 noch slice-574. | Maintainability | Plan §4 · „Abgleich mit 568“ | ja, Suche in den Plänen | Abgleich unvollständig |
| F-7 | LOW | W7 nennt nicht, was ein werfender oder fehlender `ObservabilityPort` bewirkt. Das Muster `StepDeferralSignals.kt` regelt beides. | `SPEC-455` Nr. 4 und 5 | Plan §3, W7 | ja — Fall unten | Zustand ohne Zelle |

F-4 und F-7 gehören zur Klasse „Zustand ohne Zelle“, die schon die Nachschau vom 2026-12-25 nannte (dort N-1, N-2).
Verlangt ist deshalb die ganze Abdeckung: je Satz aus Nr. 6 i) und je Fehlerart eine Zelle mit roter Mutation, nicht
allein die unten genannten Ergänzungen.

## Korrekturvorschläge

- **F-1 und F-2, `SPEC-457` Nr. 6 i):** Ab „Endet die Frage mit einem der beiden Codes“ bis „entsteht aus dieser Frage
  nicht.“ ersetzen durch:

  > Endet die Frage mit einem der beiden Codes, gilt abweichend von Nr. 2: Ist der fällige Befehl ein
  > `END_ASSIGNMENT`, `DELETE_RELATION` oder `REPLACE_RELATION`, zählen für O die Urheber aller Einträge, und der
  > Schritt läuft weiter; weist seine Vorbereitung ihn mit `OWN_ADVANTAGE_REJECTED` oder `CAUSES_MISSING` ab, wird er
  > stattdessen ohne Versuch wiederholt. Jeder andere Schritt trifft keine Wahl, hält nichts fest und wird ohne Versuch
  > wiederholt (SPEC-124), mit dem Code der Frage in `blf.process.step.deferred`. So erhält niemand ein Recht aus
  > eigener Angabe, niemand verliert eines endgültig, weil ein Stand nicht lädt, und ein fälliger Entzug wartet auf
  > diese Frage nicht. Verlangt SPEC-041 i) ein Ereignis, entsteht es je Durchlauf, auch wenn der Entzug wirkt.

  In `SPEC-401` Nr. 4 a) (3) den neuen Satz ersetzen durch: „Lässt sich nicht feststellen, was in ein berechnetes
  Attribut eingeht, weil ein aktiver Stand nicht lädt, gilt SPEC-457 Nr. 6 i).“ In `SPEC-124` bei den Wiederholungen
  ohne Versuch ergänzen: „und ein Schritt nach SPEC-457 Nr. 6 i), dessen Frage nach den Eingängen an einem nicht
  ladbaren Stand endet“. `SPEC-684` führt beide Codes schon. Historie und Plan („Nicht ladbarer aktiver Stand“)
  nachziehen.
- **F-3:** Mit dem Text oben erledigt: „wartet auf diese Frage nicht“.
- **F-4, V1, Klasse ergänzen:** „; ein zweiter Typ und ein zweiter Mandant führen `k` mit anderen Eingängen“.
- **F-4, V2 ersetzen:** „ein aktiver Stand eines fremden Pakets, in diesem Lauf noch nicht geladen: a) Inhalt fehlt,
  b) weicht vom `digest` ab, c) ist gegen die Typen nicht prüfbar. Im Kern je Code: `ASSIGN_ROLE` für U, deren Eintrag
  nicht eingeht; ein Eintrag mit `unknown`; `EVALUATE_RULE`; ein `END_ASSIGNMENT`, dazu eines, das ein Verbot gegen U
  beendet; je auch mit offener Position über `OpenRoutes` und `OpenRevocations`; danach lädt der Stand wieder“.
  Erwartung: „`END_ASSIGNMENT` wirkt; alles andere `WAIT`, `stepAttempts` unverändert, `stepDeferrals` um 1 höher, kein
  Resultat und kein Eintrag; Ereignis bei fehlendem Inhalt und falschem `digest`, keines bei c); nach dem Laden erhält
  U die Rolle“. Rote Mutationen: „allein die Ladeabweisung fangen; Abweisung endgültig; Regelresultat mit der
  größeren Menge festhalten; Ereignis fehlt; im Vertrag den Stand auslassen“.
- **F-4, W9, Klasse ergänzen:** „, auch wenn ein Stand nicht lädt und ein Entzug weiterläuft“.
- **F-5:** Den Plan für `main` als eigenen Commit auf dem Stand von `main` schreiben, mit vollständigem Text und dem
  Hinweis, dass der Code aus A auf dem Zweig liegt; danach `main` in den Zweig übernehmen.
- **F-6, §4 ergänzen:** „slice-824 ändert in `blf-api` andere Dateien und ebenfalls `signaturstand.txt`; wer als
  Zweiter integriert, erzeugt den Stand mit `make port-signaturen-schreiben` neu. slice-574 berührt keinen Pfad
  aus §3 B.“
- **F-7, W7 ergänzen:** „der Port wirft oder fehlt: Ausgang und Buchung unverändert, ohne Port geht der Eintrag an den
  Logger des JDK“; Mutation „Ausnahme des Ports erreicht den Lauf“.

## Muss der Nutzer entscheiden?

- **Zum vorgeschlagenen Text: nein.** Er folgt der ADR aus F-1 und wendet an, was `SPEC-124` für einen nicht ladbaren
  gebundenen Stand schon festlegt. Preis: Steht der Entzug erst nach einem anderen Schritt an, wartet er mit, sichtbar
  in Zähler und Log. Heute gilt dasselbe bei `POLICY_UNAVAILABLE`.
- **Zum vorliegenden Text: ja.** Soll eine Rolle wegen eines Ladefehlers endgültig ausbleiben, braucht das die
  Entscheidung des Nutzers und eine Folge-ADR zu dieser.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Recht aus eigener Angabe durch die neue Regel | geprüft, ohne Befund: Die Menge ist bei Ladefehler nie zu klein |
| Begründung „sonst ginge ein `END_ASSIGNMENT` verloren“ | geprüft: trifft zu, wenn der Ladefehler ein gezählter Versuch ist; bei Wiederholung ohne Versuch wäre der Entzug nur verzögert. Diese Variante wog der Plan nicht ab |
| [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md) | geprüft, ohne Befund: Bindung und Aufrufgrenze bleiben |
| Vertrag `calculationInputs` | geprüft, ohne Befund: `blf-process` erreicht `blf-engine` allein über `blf-api`; Transaktion und Mandant kommen vom Aufrufer; der Text stimmt mit `ActiveCalculationInputs.forReads` überein |
| Interner Vertrag ohne Fall im ausgelieferten Testkit | geprüft, ohne Befund: zulässig wie bei `evaluateRecorded`; V1 und V2 binden die Umsetzung, die Liste der Doubles ist vollständig |
| V3, W7 mit letzter abgelaufener Lease, W8 | geprüft, ohne Befund außer F-4 und F-7: Mutationen herstellbar, auch zweistufig und an offenen Positionen |
| Ausnahme neben slice-568 | geprüft, ohne Befund: Die fünf genannten Hauptdateien sind genau der Diff; `ObjectWriter.kt` ändert nur KDoc; keine inhaltliche Abhängigkeit. Probeweise zusammengeführt gibt es nur in `harness/README.md` einen Konflikt |
| Decken-Regel | geprüft, ohne Befund: Der Spezifikationstext nennt weder ADR noch Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** vorübergehender Ausfall mit endgültiger Folge · Vorfall ohne Nachweis · Text sagt
mehr als die Quelle · Zustand ohne Zelle · Übergabe nicht ausführbar · Abgleich unvollständig

## Verdikt

**Merge-blockierend:** ja, für F-1 und F-2: F-1 widerspricht der angenommenen ADR und dem Lastenheft, F-2 dem
Lastenheft. F-4 gehört in dieselbe Korrektur, weil V2 die Regel aus F-1 belegt. F-5 hält allein den Weg auf `main` auf.
F-3, F-6 und F-7 blockieren nicht.

**Startreife:** Nach der Korrektur von Spezifikation und Plan und einer Nachschau am Diff kann der Bau neben slice-568
beginnen. W7 hängt an keinem blockierenden Befund. `78c53a131` geht erst mit der Korrektur auf `main`.

**Übergabe:** Die Findings gehen an den Verfasser von Spezifikation und Plan, die Klassen in die Closure §7. Der Report
ersetzt keine Verifikation.
