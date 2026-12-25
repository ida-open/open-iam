# Review-Report: SPEC-462 — Sperren im Abschluss einer Activity

**Review-Art:** Spec-Review (Änderung an der Spezifikation vor dem Bau)
**Gegenstand:** `s-297-sperren.patch` (SHA-256 `b924d3a5…`) auf `2e2a37650` nach `s-776-access-denied.patch` und
`s-781-arch-neg-19.patch`; Bau in slice-297
**Skill:** `.harness/skills/reviewer.md` @ Version 18
**Modell:** claude-opus-5-6
**Datum:** 2026-12-25

**Zitier-Form:** `SPEC-NNN Nr. n x)` meint die Spezifikation im gepatchten Stand.

## Eingangs-Kontext

- Befunde F-1 und F-2 der zweiten Planprüfung zu slice-297.
- SPEC-462 Nr. 5 g), SPEC-386 Nr. 6, SPEC-401 Nr. 3 c), SPEC-440 Nr. 5 d), SPEC-441 Nr. 2, Nr. 3 a) und Nr. 4 b),
  SPEC-203 Nr. 1.
- [ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md).
- Code auf `main`, slice-296, slice-434 und slice-280: jede Stelle in den Hauptquellen, die eine Transaktion eines
  Mandanten öffnet, und ob sie den Rechtezähler sperrt. Zwischen den Ständen unterscheidet sich die Liste der
  Transaktionen allein durch `PseudonymKeyWork` auf slice-280.

**Nicht gefahren:** `make gates`, Tests, Datenbank, Mutationen. Kein Deadlock ist nachgestellt; die Aussagen folgen aus
dem Lesen. Gefahren ist allein d-check auf dem Stand mit allen drei Patches.

## Sperrt jede ändernde Transaktion den Rechtezähler zuerst?

Nein, nicht im heutigen Code.

| Weg | Rechtezähler | Folge für den Abschluss |
|---|---|---|
| Objekt- und Relationsports, Neuberechnung (Übernahme, Zurückschreiben, Fehlerbuchung), Nachholen, Aktivierung und ihr Auftrag | ja, zuerst | keine |
| Prozessschritte, Übernahme, Abbruch, `wake`, `EVENT_PROCESSING`, Rollen des Brokers | ja, zuerst | keine |
| Löschen über Ports und aus dem Löschprotokoll, Anwenden der Vermerke und Ausnehmungen, Betreiberbindungen | ja, zuerst | keine |
| Abgleich des Schlüsselbestands (slice-280) | ja, geteilt | keine |
| **`PROVISIONING_ORDER`** (`OrderProcessor`: Übernahme, Fristen, Nachweise, Ergebnis mit Konto und `account_of`) | **nein, an keiner Stelle** | läuft neben dem Abschluss und sperrt Auftrag, Paar, Konto und Kettenkopf |
| `PROCESS_CLEANUP` | nein | sperrt allein abgelaufene erwartete Ereignisse, kein Kreis möglich |
| Übernahme der Allowlist | nein | sperrt zuerst den Mandantensatz ausschließlich; wartet dort, ohne etwas zu halten |
| Ausbuchen an die Ablage (Löschungen, Vermerke) | nein | allein eigene Tabellen, die kein Befehl sperrt |

Läufe der Pseudonymisierung und der Löschlauf eines Mandanten sind noch nicht gebaut.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Begründung „weil keine andere ändernde Transaktion des Mandanten daneben läuft“ gilt nach der Spezifikation, aber nicht im Code: Der Provisionierungs-Worker nimmt den Rechtezähler nie. Ein Abschluss, dessen Befehle Aufträge anlegen oder überholen, kann mit ihm in einen Deadlock geraten. Der endet als `CONFLICT` und wird wiederholt, ohne die Activity zu rufen. Schon ein einzelner Befehl hat heute diese Lage: Der Worker sperrt Auftrag vor Paar, das Überholen Paar vor Auftrag. | SPEC-386 Nr. 6 | `OrderProcessor.kt` · `claim`, `writeTransition`, `whileLeased`, `recordDelivered`; SPEC-462 Nr. 5 g) | ja, Integration | Code weicht von der Sperrregel ab |
| F-2 | LOW | SPEC-401 Nr. 3 c) schickt einen Schritt, der eine Aufzeichnung seiner `commandId` findet, von der erhöhenden zur geteilten Sperre zurück; SPEC-462 Nr. 5 g) sagt „wechselt nicht zurück“. Im Abschluss kommt die Lage nicht vor, weil Aufzeichnungen und Übergang zusammen festgeschrieben werden. Der Text sagt das nicht. | SPEC-401 Nr. 3 c) | SPEC-462 Nr. 5 g) | ja, am Text | Zwei Sätze für einen Fall |
| F-3 | LOW | Der Lastbericht nennt Halte- und Wartezeit allein für Transaktionen, die den Zähler erhöhen. Ein Abschluss mit mehreren Befehlen hält ihn ebenso ausschließlich und fehlt darin. | SPEC-203 Nr. 1 | „Zweite serielle Grenze“ | ja, am Text | Abgeleitete Stelle nicht nachgezogen |

### Wortlaut

**F-1**, SPEC-462 Nr. 5 g), nach „weil keine andere ändernde Transaktion des Mandanten daneben läuft“:

> ; ein Deadlock mit einer Transaktion, die den Rechtezähler nicht sperrt, ist `CONFLICT` und wiederholt allein den
> Abschluss

Dazu ein eigener Slice, nicht slice-297: „Jede ändernde Transaktion von `PROVISIONING_ORDER` sperrt als erste Anweisung
den Rechtezähler geteilt (`SPEC-386` Nr. 6)“, mit einem Fall je Transaktion, rot unter „ohne Rechtezähler“, und einem
Integrationsfall „Überholen eines Auftrags während seiner Übernahme: kein Deadlock“. In slice-297 als Risiko nennen:

> Bis der Provisionierungs-Worker den Rechtezähler sperrt, kann der Abschluss an ihm mit `CONFLICT` scheitern; er wird
> wiederholt, bei erschöpften Wiederholungen zählt ein Versuch.

**F-2**, ebenda, „und wechselt nicht zurück“ ersetzen:

> und wechselt nicht zurück: Eine Aufzeichnung seiner Befehle findet er nie vor, weil sie zusammen mit dem Übergang der
> Instanz festgeschrieben wird

**F-3**, SPEC-203 Nr. 1, „Der Bericht nennt für jede Transaktion, die den Zähler erhöht und committet“ ersetzen:

> Der Bericht nennt für jede Transaktion, die den Zähler erhöht oder ausschließlich sperrt und committet

## Antworten auf die Fragen

- **Trägt die Begründung?** Für das Zielbild ja. Im Code bleibt eine Lücke mit begrenzter Folge: kein falsches
  Ergebnis und kein Teilzustand, höchstens eine Wiederholung.
- **SPEC-401 Nr. 3 c):** verträglich, siehe F-2. Der Wechsel geht höchstens einmal zur erhöhenden Sperre; das Hin und
  Her aus dem Planreview entfällt.
- **SPEC-440 Nr. 5 d) und SPEC-441 Nr. 4 b):** Je Befehl gilt die Reihenfolge weiter. Die Ausnahme über mehrere Befehle
  steht in SPEC-386 Nr. 6.
- **SPEC-441 Nr. 2 und 3:** `EXCLUSIVE` besteht, und ein geteilter Wiedererwerb in derselben Transaktion ist zulässig.
  Nach dem Erwerb liest der Abschluss den Stand nach dem vorigen Halter.
- **Kettenkopf:** Der Prozesskern sammelt die Ereignisse und hängt sie am Ende an; er hält ihn nicht zwischen Befehlen.
- **Stand des Rechtezählers:** bleibt ohne Erhöhung gleich, wie bei geteilter Sperre; für die Beiträge einer
  Neuberechnung ändert sich nichts.
- **[ADR-0229](../plan/adr/0229-activity-ausserhalb-der-transaktion.md):** allein Ausführung. Die Entscheidung
  verlangt eine Transaktion für alle Befehle und sagt nichts über die
  Art der Sperre; während der Activity hält das Framework weiter keine.
- **Durchsatz:** Ein Abschluss mit mehreren Befehlen lässt je Mandant keine andere ändernde Transaktion neben sich zu,
  für die Dauer weniger Schreibvorgänge. Das ist vertretbar; andere Mandanten und Abschlüsse mit höchstens einem Befehl
  sind nicht betroffen.

## Negativbefunde

- Decken-Regel: Der Patchtext nennt keine ADR, keinen Slice und keine Welle.
- Alle drei Patches lassen sich nacheinander anwenden; d-check meldet 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Code weicht von der Sperrregel ab; zwei Sätze für einen Fall; abgeleitete Stelle nicht nachgezogen.

## Verdikt

**Frei.** Der Text widerspricht weder Lastenheft noch ADR. F-1 ist eine Lücke im Bestand, kein Fehler des Patches; der
Halbsatz sollte im selben Zug hinein, der Slice zum Provisionierungs-Worker danach.

## Übergabe

Wortlaute an den Verfasser; F-1 als neuer Slice an den Planner.

## Nachtrag: `s-297-sperren-r3` und `s-prov-sperrfolge`

**Gegenstand:** `s-297-sperren-r3.patch` (SHA-256 `1fb325c4…`) und `s-prov-sperrfolge.patch` (`d6d6700a…`) auf
`2e2a37650` nach `s-776-access-denied-r2` und `s-781-arch-neg-19-r2`; dazu `provisioning-rechtezaehler-planwortlaut.md`.
Gelesen ist auch der Code von `open-iam-provisioning` auf `main` und das Sperren der Enden auf slice-434. Nicht gefahren
sind Tests, Datenbank und `make gates`; kein Deadlock ist nachgestellt.

**`s-297-sperren-r3`:** Die Sätze zu F-1, F-2 und F-3 stehen wörtlich darin.

### Neue Findings, alle zu `s-prov-sperrfolge`

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | MEDIUM | Die Aufträge des IAM stehen jetzt vor den Datensätzen der Provisionierungsbibliothek. Schreibt die Bibliothek sie über den `OrderStore` von `open-iam-provisioning`, verlangt SPEC-446 Nr. 7 d) das Gegenteil: nach denen der Bibliothek. Mit dem Umzug des IAM auf die Bibliothek ist die Folge nicht einhaltbar. | SPEC-446 Nr. 7 d); SPEC-674 Nr. 3 a); SPEC-676 | SPEC-386 Nr. 6 | ja, am Text | Zwei Reihenfolgen für dieselben Zeilen |
| F-5 | MEDIUM | „Zielpaare …, danach deren Aufträge“ verlangt alle Paare vor dem ersten Auftrag, nach Ziel vor Identität. Überholen und Neuableitung arbeiten Paar für Paar, das Überholen je Identität über alle Ziele. Einhaltbar wäre das nur nach einem Umbau, den der Plan nicht nennt; `DesiredStateRecorder.kt` fehlt in der Dateitabelle. Eine Folge je Paar ist ebenso frei von Kreisen. | SPEC-225 Nr. 3; SPEC-408 Nr. 7 d) (3) | SPEC-386 Nr. 6; Planwortlaut, „Dateien“, P4 | ja, `DesiredStateRecorder` · `changed`, `record` | Folge strenger als nötig |
| F-6 | LOW | Beim Anwenden des Löschprotokolls nennt der Teilnehmer die `account` der Identität erst, nachdem er Aufträge und Paare bearbeitet hat. Die Objektzeilen der Konten folgen so auf die Paare. Das ist unschädlich, weil diese Transaktion den Rechtezähler erhöht, widerspricht aber „jeder Transaktion“ und P4. | SPEC-125 g) (7); SPEC-440 Nr. 6 i) | SPEC-386 Nr. 6 | ja, `ProvisioningMutationParticipant` · `replayDeletion` | Ausnahme ungenannt |
| F-7 | LOW | Drei Stellen rufen `applied`, und damit das Sperren der Paare, vor dem Anhängen der Ereignisse: Anlegen und Löschen einer Relation über den Port sowie der Relationsbefehl eines Prozesses. Korrelationskennung und Prozessinstanzen folgen dann auf die Paare. SPEC-440 Nr. 5 l) nennt die Ereignisse zuerst; Anlegen, Ändern und Löschen eines Objekts und das Anwenden des Löschprotokolls halten das. | SPEC-440 Nr. 5 l) | `ObjectComponent.kt` · Zeilen 585 und 634; `ObjectProcessRelationCommands.kt` · `write`; Planwortlaut, „Dateien“ | ja, Unit | Code weicht von der Sperrregel ab |

### Wortlaut

**F-4 und F-5**, SPEC-386 Nr. 6, „Zielpaare des IAM (aufsteigend nach `targetId` und `subjectId`), danach deren Aufträge
(aufsteigend nach `orderId`) und Nachweise der Anlage (`AccountCreation`),“ ersetzen:

> Zielpaare des IAM (aufsteigend nach `subjectId` und `targetId`), je Paar danach seine Aufträge (aufsteigend nach
> `desiredVersion`) und sein Nachweis der Anlage (`AccountCreation`); schreibt die Provisionierungsbibliothek die
> Aufträge über den `OrderStore` des IAM (SPEC-674 Nr. 3 a)), folgen diese Zeilen auf die der Bibliothek (SPEC-446 Nr. 7
> d)),

**F-6**, ebenda, vor „Die Sperren führen die Ports nach SPEC-441 und SPEC-446“:

> Bestimmt erst die Folge einer Löschung weitere Objekte, etwa die `account` einer Identität, sperrt eine Transaktion,
> die den Rechtezähler erhöht, sie auch nach den Zielpaaren: Keine andere ändernde Transaktion des Mandanten läuft
> daneben.

**Planwortlaut**, „Dateien“ ergänzen:

- `DesiredStateRecorder.kt`, update: Ziele je Identität aufsteigend nach `targetId`; Paar, Auftrag, nächstes Paar.
- `ObjectComponent.kt` und `ObjectProcessRelationCommands.kt` in `blf-engine`, update: an allen drei Stellen aus F-7
  die Ereignisse anhängen, bevor `applied` die Paare sperrt (`SPEC-440` Nr. 5 l)).

In P4 „beim Löschen des Quellobjekts“ die Ausnahme nach F-6 nennen und die drei Relationswege aus F-7 aufnehmen.

### Antworten auf die Fragen

- **Übernahme und Abschluss:** einhaltbar. Der Kandidat nennt Ziel und Identität, die Kennung des Kontos folgt aus
  beiden; Paar und Objektzeile lassen sich also vor dem Auftrag sperren.
- **Überholen und Neuableitung:** mit dem Wortlaut zu F-5 einhaltbar, fast ohne Umbau.
- **Stilllegung bzw. Entfernen eines Ziels:** einhaltbar; der Rechtezähler ist dort ausschließlich gehalten.
- **Bestandsaufnahme:** Das Zuordnen betrifft ein Ziel und mehrere Identitäten; die Folge passt. Gebaut ist es nicht.
- **slice-434:** kein Kreis. Es sperrt die Enden einer Relation aufsteigend nach Typ und Kennung, also `account` vor
  `identity`, und alle vor den Paaren.
- **slice-280:** kein Kreis. Der Abgleich sperrt Rechtezähler und Mandantensatz, keine Paare oder Aufträge.
- **Erhöhung:** richtig und hier auch nötig. Das Anlegen von `account_of` sperrt in PostgreSQL über den Fremdschlüssel
  die Zeile der Identität, und zwar nach dem Paar. Unter geteiltem Rechtezähler bliebe damit ein Kreis; die Erhöhung
  schließt ihn.
- **Massenprovisionierung:** Jedes neue oder geänderte Konto läuft je Mandant einzeln, für die Dauer einer kurzen
  Transaktion, nie über einen Zielaufruf. Andere Mandanten und unveränderte Konten sind nicht betroffen. P9 misst
  beides; ein Zielwert besteht nicht.
- **SPEC-441 Nr. 4 b) und SPEC-301 Nr. 6 a):** kein Widerspruch. P10 prüft die Übernahme im gesperrten Mandanten.
- **SPEC-677:** kein Widerspruch zu den Sperren der Bindung; betroffen ist allein die Stelle der Aufträge (F-4).

### Verdikt

- **`s-297-sperren-r3`: frei.**
- **`s-prov-sperrfolge`: nicht frei** wegen F-4. Mit dem Wortlaut zu F-4 und F-5 eingesetzt ist er frei, ohne weitere
  Nachschau. F-6 und F-7 blockieren nicht.

d-check auf dem Stand mit allen vier Patches: 0 Befunde.

## Nachtrag 2: `s-prov-mandantensperre`

**Gegenstand:** `s-prov-mandantensperre.patch` (SHA-256 `4b03a78d…`) nach `s-prov-sperrfolge`; dazu P10 bis P13 im
Planwortlaut. Gelesen sind Text und `OrderProcessor`; Tests, Datenbank und `make gates` sind nicht gefahren.

**Annahme:** Nach Angabe des Koordinators hat der Nutzer entschieden, dass open-iam die Kennung eines gerade angelegten
Kontos trotz Sperre speichern darf.

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-8 | HIGH | Das Lastenheft lässt im gesperrten Mandanten nur zwei Änderungen zu: durch die Ablage und durch zugestellte Ereignisse. (2) ist eine dritte. Die Entscheidung des Nutzers muss deshalb ins Lastenheft; eine „Lesart der Spezifikation“ genügt nicht. Auch die Grenze nach (3) schränkt die Zusage ein, dass Aufträge und Entzüge ruhen. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) | SPEC-301 Nr. 6 a) (2), (3) | ja, am Text | Spezifikation erweitert das Lastenheft |
| F-9 | MEDIUM | (1) gilt auch für die Bibliothek, (2) nennt aber nur den IAM-Fall. Nach SPEC-677 Nr. 9 a) speichert die Bibliothek einen offenen Aufruf auch dann noch, wenn sie das Ergebnis verwirft. Unterbleibt das, kann ein später wirkender Aufruf einen bestätigten Entzug unbemerkt zurücknehmen. Die Entscheidung des Nutzers umfasst das nicht. | SPEC-677 Nr. 3 und Nr. 9 a) | SPEC-301 Nr. 6 a) (2) | ja, Vertragsfall der Bibliothek | Regel nennt nur den IAM-Träger |
| F-10 | MEDIUM | Drei Stellen verlangen nach demselben `STOP` etwas anderes als „bleibt unverändert“: SPEC-677 Nr. 2 auditiert jede Abweisung, Nr. 9 b) ändert den Auftrag danach, und SPEC-357 Nr. 5 macht aus der fehlenden Zielbindung einen Fehler mit `RETRYABLE`. | SPEC-677 Nr. 2, Nr. 9 b); SPEC-357 Nr. 5 | SPEC-301 Nr. 6 a) (1) | ja, am Text | Vorrang ungenannt |
| F-11 | MEDIUM | Nur der Ablauf ohne schreibenden Aufruf bleibt ungezählt. Unterbricht die Sperre den letzten zulässigen Versuch zwischen zwei Aufrufen, ist er verbraucht. Der Auftrag, auch ein Entzug, geht nach `RESUME` in Quarantäne, obwohl nichts gescheitert ist. Für Prozessschritte zählt SPEC-454 Nr. 3 c) einen solchen Versuch nicht. | SPEC-119 Nr. 3, Versuche c) | SPEC-301 Nr. 6 a) (1); P13 | ja, Unit | Sperre verbraucht Versuche |
| F-12 | LOW | (3) begrenzt auch die Wirkung auf die beiden Zeitgrenzen. Ein Ziel kann nach einem Timeout weiterarbeiten; dafür gibt es `lateEffectBound`, das auch unbekannt sein kann. | SPEC-677 Nr. 3 c) | SPEC-301 Nr. 6 a) (3) | ja, am Text | Grenze zu eng |
| F-13 | LOW | `SEC-31` (c) erwartet „kein Zielaufruf“ ohne die Grenze nach (3) und nennt den laufenden Versuch nicht. | SPEC-301 Nr. 6 a) (3) | SPEC-057, `SEC-31` | ja, am Text | Prüffall nicht nachgezogen |

### Wortlaut für das Lastenheft 0.136.0

[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b): „und das Festhalten zugestellter Ereignisse
(…); die daraus entstehenden Aufträge ruhen.“ ersetzen:

```text
, das Festhalten zugestellter Ereignisse (LH-FA-04) und das Festhalten der Kennung eines Kontos, dessen Anlage in einem
Zielsystem vor dem Sperren begonnen hat; die daraus entstehenden Aufträge ruhen.
```

Am Ende von b), nach „Das Ruhen gilt auch für Entzüge.“:

```text
Nach dem Sperren beginnt kein Aufruf an ein Zielsystem mehr, auch nicht für einen Auftrag in Bearbeitung. Ein Aufruf,
den das System vorher freigegeben hat, gilt als begonnen und kann während der Sperre noch wirken. Legt er ein Konto an,
hält das System dessen Kennung fest und, wo das erste Aktivieren aussteht, auch das, damit es das Konto nach dem
Aufheben als eigenes erkennt; der Auftrag selbst bleibt unverändert.
```

Neues Kriterium nach „Happy Path (Sperren)“:

```text
- **Boundary (Sperre während eines Auftrags):** Gegeben: Zwei Aufträge in Bearbeitung; für den einen hat die Anlage
  eines Kontos begonnen, der andere entzieht zwei Zuordnungen, und die erste ist entzogen. Wenn: der Mandant gesperrt
  oder zur Löschung vorgemerkt wird, das Zielsystem danach die Anlage bestätigt und später die Sperre aufgehoben oder
  die Vormerkung zurückgenommen wird. Dann: ist während der Sperre die Kennung des Kontos festgehalten, beide Aufträge
  sind unverändert, kein weiterer Aufruf an ein Zielsystem beginnt, und die zweite Zuordnung besteht fort; danach werden
  beide Aufträge verarbeitet, ohne dass die Unterbrechung als gescheiterter Versuch zählt, im Zielsystem steht genau ein
  Konto, das als eigenes erkannt ist, und beide Zuordnungen sind entzogen.
```

Historie:

```text
| 0.136.0 | 2026-12-25 | Sperre eines Mandanten während eines Auftrags: Nach dem Sperren beginnt kein Aufruf an ein Zielsystem mehr; ein schon begonnener kann noch wirken, und die Kennung eines dabei angelegten Kontos wird festgehalten (LH-FA-37 b), ergänzt, und „Boundary (Sperre während eines Auftrags)“, neu) | — |
```

Über die Entscheidung des Nutzers hinaus gehen drei Aussagen, die er mit dem Wortlaut freigibt: Ein begonnener Aufruf
kann noch wirken, das ausstehende erste Aktivieren wird mit festgehalten, und die Unterbrechung zählt nicht als
gescheiterter Versuch.

### Wortlaut für die Spezifikation

**F-10 und F-11**, SPEC-301 Nr. 6 a) (1), den letzten Satz ersetzen:

> Das ist keine Abweisung nach SPEC-677 Nr. 2 und kein Fehler nach SPEC-357 Nr. 5; Zustand, Zähler und Codes ändern sich
> nicht, und kein Audit-Ereignis entsteht. Begann nach `locks` (Nr. 1 f)) eine Sperre zwischen dem Beginn der Lease
> (`leaseUntil` abzüglich `ORDER_LEASE_DURATION`) und `leaseUntil`, zählt dieser Ablauf nicht als lesende Wiederholung,
> und war der unterbrochene Versuch der letzte zulässige, darf der Auftrag einen weiteren beginnen.

**F-8**, in (2) die Klammer „(Lesart der Spezifikation: … kreuzt)“ durch den Verweis auf
[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) ersetzen.

**F-9**, offene Frage an den Nutzer: Darf die Bibliothek während der Sperre auch festhalten, dass der Ausgang eines
begonnenen Aufrufs ungeklärt ist? Empfehlung: ja. Dann kommt in
[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) nach „bleibt unverändert“ hinzu:

```text
; ebenso hält es fest, dass der Ausgang eines begonnenen Aufrufs ungeklärt ist
```

und in (2): „in der Bibliothek auch den offenen Aufruf und seine Folge nach SPEC-677 Nr. 9 a); daraus entstehende
Aufträge ruhen“. Die Antwort wird vor dem Slice gebraucht, der `beforeWrite` in der Bibliothek baut, nicht vorher.

**F-12**, in (3) „danach gesendet werden und wirken, regulär längstens … nach seiner Freigabe“ ersetzen:

> danach gesendet werden, regulär längstens `TARGET_CONNECT_TIMEOUT` plus `TARGET_REQUEST_TIMEOUT` nach seiner Freigabe;
> wie lange er wirken kann, folgt SPEC-677 Nr. 3

**F-13**, `SEC-31` (c): im Ablauf „auch ein Auftrag in Bearbeitung“ ergänzen; in der Erwartung „kein Zielaufruf“
ersetzen durch „kein Zielaufruf, der nach dem Commit der Sperre freigegeben ist“.

**Planwortlaut:** P13 um den Lauf „`attempts` auf der Höchstzahl, Sperre zwischen zwei schreibenden Aufrufen eines
Entzugs; danach `VERIFIED`“ ergänzen, Mutation „der weitere Versuch entfällt“.

### Antworten auf die Fragen

- **Entzug, der schon gewirkt hat:** Er bleibt wirksam. Der Auftrag bleibt offen, liest nach dem Aufheben zuerst und
  wird ohne zweiten Aufruf `VERIFIED`.
- **Audit während der Sperre:** Das Festhalten der Kennung schreibt im Code kein Ereignis. Das Ergebnis des Auftrags
  steht erst nach dem Aufheben im Audit. Wird der Mandant stattdessen gelöscht, entsteht keines, weil der Auftrag kein
  Ergebnis hat.
- **SPEC-119 und SPEC-450:** Ihre Aufzählungen der Prüfungen vor einem Aufruf nennen den Mandanten nicht. Das ist kein
  Widerspruch; ein Verweis auf SPEC-301 Nr. 6 a) (1) in SPEC-450 Nr. 6 b) hilft dem, der einen Connector baut.
- **Vormerken zur Löschung:** gleiches Verhalten bis zur Rücknahme. Hat die Löschung den Nachweis entfernt, bleibt eine
  späte Kennung ohne Wirkung (SPEC-365 Nr. 3 a)); neu angelegt wird er nicht.
- **Andere Zielaufrufe:** Bestandslauf und Drift-Prüfung ruhen nach Nr. 6 a) ebenfalls; für einen schon laufenden Lauf
  nennt der Patch keine Prüfung je Aufruf. Der Slice, der sie baut, braucht dieselbe Regel wie (1).

### Verdikt

- **Lastenheft nötig: ja,** mit dem Wortlaut oben.
- **`s-prov-mandantensperre`: nicht frei,** solange das Lastenheft den Satz nicht enthält (F-8).
- Frei ist er ohne weitere Nachschau, wenn 0.136.0 vorher auf `main` steht und der Wortlaut zu F-8, F-10 und F-11
  eingesetzt ist. F-9, F-12 und F-13 blockieren nicht.

## Nachtrag 3: Nachschau der Fassungen nach dem Wortlaut

**Gegenstand** auf `2c653cfc4`, in dieser Reihe: `s-297-sperren-r4` (SHA-256 `d6e021d5…`), `s-prov-sperrfolge-r2`
(`996fdce7…`), `lh-0136-mandantensperre` (`ecc69595…`), `s-prov-mandantensperre-r2` (`b3544a35…`) und
`option-f9-ungeklaerter-ausgang` (`c711dca0…`). Geprüft sind allein die Abweichungen vom Wortlaut oben.

**Übernahme:** F-1 bis F-3 stehen unverändert in r4; seine geänderten Zeilen gleichen r3. F-4 bis F-6, F-8 und F-10 bis
F-13 sind in den Patches übernommen. F-7 betrifft den Planwortlaut und war nicht Gegenstand.

### Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-14 | MEDIUM | Bestandslauf und Drift-Prüfung lesen den Mandanten nur vor jedem Lesen des Ziels. Kommt die Sperre nach der letzten Seite, schreiben sie Bericht, Ereignisse und Aufträge noch in den gesperrten Mandanten. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b); SPEC-450 Nr. 8; SPEC-679 Nr. 1 | `s-prov-mandantensperre-r2`, SPEC-301 Nr. 6 a) (1), letzter Satz | ja, Unit | Prüfung vor dem Lesen, nicht vor dem Schreiben |
| F-15 | MEDIUM | Die Ausnahme erlaubt nur, was „die Antwort“ belegt. Ein ungeklärter Ausgang hat gerade keine Antwort; der spätere Satz erlaubt ihn trotzdem. Ein Kriterium dafür fehlt. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) | Optionspatch, Lastenheft | ja, am Text | Ausnahme und Zusage decken sich nicht |
| F-16 | MEDIUM | „Dasselbe gilt für jedes andere Objekt“ und danach der Verweis auf [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) k) stellen auch Ressourcen anderer Fachdomänen unter die Regel des IAM, samt Zuordnung über dessen Bestandsaufnahme. Für sie gilt [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung). | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) | Optionspatch, Lastenheft | ja, am Text | IAM-Regel für alle Fachdomänen |
| F-17 | LOW | „Kein weiterer ändernder Aufruf“ prüft nicht mehr, dass auch kein neues Lesen beginnt; der Text sagt es zu. Eine Antwort ohne Kennung ist nicht geregelt. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) | `lh-0136-mandantensperre` | ja, am Text | Kriterium enger als die Zusage |
| F-18 | LOW | „Das ist keine Abweisung“ steht hinter der Übernahme nach `RESUME` und bezieht sich dem Wortlaut nach auf sie. Der Fehler stammt aus meinem Wortlaut. | SPEC-301 Nr. 6 a) (1) | `s-prov-mandantensperre-r2` | ja, am Text | Bezug unklar |

### Wortlaut

**F-14**, letzter Satz von (1):

> Ein laufender Bestandslauf und eine laufende Drift-Prüfung lesen den Zustand des Mandanten ebenso vor jedem Lesen des
> Ziels und in jeder Transaktion, in der sie schreiben; bei jedem anderen als `ACTIVE` halten sie an und schreiben
> nichts. Ein so angehaltener Bestandslauf beginnt nach `RESUME` von vorn.

**F-15 und F-16**, Optionspatch, Ausnahme in b) ab „und das Festhalten dessen“:

```text
und das Festhalten der Kennung eines Objekts, dessen Anlage in einem Zielsystem vor dem Sperren begonnen hat, sowie
eines ungeklärten Ausgangs eines vor dem Sperren begonnenen Aufrufs; die daraus entstehenden Aufträge ruhen.
```

Letzter Satz von b) im Optionspatch:

```text
Geht die Antwort verloren oder nennt sie keine Kennung, gilt für ein Konto LH-FA-05 k), für jedes andere Objekt
LH-FA-62 e) und f).
```

Neues Kriterium im Optionspatch, dazu die Historie um seinen Namen ergänzen:

```text
- **Boundary (ungeklärter Ausgang während der Sperre):** Gegeben: Eine Fachdomäne ohne IAM und ein vor dem Sperren
  begonnener Aufruf, der ein Recht herstellt. Wenn: der Mandant gesperrt wird, der Aufruf danach ohne Antwort endet und
  die Sperre später aufgehoben wird. Dann: ist während der Sperre festgehalten, dass sein Ausgang ungeklärt ist, und
  kein weiterer ändernder Aufruf an ein Zielsystem beginnt; nach dem Aufheben gilt LH-FA-62 e).
```

**F-17**, `lh-0136-mandantensperre`, letzter Satz von b) ohne den Optionspatch:

```text
Geht die Antwort verloren oder nennt sie keine Kennung, gilt LH-FA-05 k).
```

Im Kriterium „kein weiterer ändernder Aufruf an ein Zielsystem beginnt“ ersetzen:

```text
kein weiterer Aufruf an ein Zielsystem beginnt, außer einem Lesen, das zu einem vorher begonnenen Vorgang gehört
```

**F-18**, in (1) „Das ist keine Abweisung“ ersetzen:

> Das Ende des Versuchs ist keine Abweisung

### Antworten auf die Fragen

- **Lastenheft:** Beide Abweichungen sind richtig. Nicht jedes Ziel liefert die Kennung mit der Antwort, und manche
  Connectoren lesen sie unmittelbar nach der Anlage (SPEC-365 Nr. 3 a)). Der Text nennt keine Technik und verweist nur
  auf das Lastenheft.
- **Option zu SPEC-677 Nr. 9 a):** Der Text der Spezifikation passt. Der Eintrag liegt an der Ressource, der Auftrag
  bleibt unverändert, und die Folgeaufträge ruhen.

### Verdikt

- **`s-297-sperren-r4`: frei.**
- **`s-prov-sperrfolge-r2`: frei.**
- **`lh-0136-mandantensperre`: frei.** F-17 blockiert nicht.
- **`s-prov-mandantensperre-r2`: frei,** nach dem Lastenheft. F-14 und F-18 blockieren nicht: Nr. 6 a) lässt beide Läufe
  schon ruhen. F-14 sollte vor dem Bau dieser Läufe im Text stehen.
- **`option-f9-ungeklaerter-ausgang`: nicht frei** wegen F-15 und F-16. Mit dem Wortlaut oben ist er es ohne weitere
  Nachschau, wenn der Nutzer die Erweiterung freigibt.

Alle fünf Patches lassen sich in dieser Reihe anwenden; d-check meldet ohne und mit Optionspatch 0 Befunde. Tests,
Datenbank und `make gates` sind nicht gefahren.
