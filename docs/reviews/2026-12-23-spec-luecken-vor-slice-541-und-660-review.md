# Review-Report: Spezifikationslücken vor slice-541 und slice-660 — 2026-12-23

**Review-Art:** Spezifikation — ein Vorschlag vor der Übernahme, gegen Lastenheft, ADRs, Spezifikation und Bestand.

**Gegenstand:** Vorschlag des Architects „Spezifikationslücken vor dem Umzug von `iam` auf die Bibliothek“, nicht
committet, SHA-256 beginnt mit `c2cb41bccaac`. Gelesen gegen die Spezifikation am Stand `c0b4ee3b9` auf `plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
- SPEC-082, SPEC-119, SPEC-138, SPEC-202, SPEC-222, SPEC-279, SPEC-299, SPEC-301, SPEC-357, SPEC-363, SPEC-428,
  SPEC-441, SPEC-486, SPEC-531, SPEC-674 bis SPEC-679
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 6 und Nr. 7,
  [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
  [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) (nur Fallnummern)
- slice-541, slice-656, slice-660; Bestand von `open-iam-provisioning`

**Vorgehen:** Gelesen und gesucht, nichts ausgeführt. Die Angaben des Architects zum Bestand sind am Quelltext
nachgeprüft.

---

## Findings

F-1 bis F-3 halten die Übernahme der betroffenen Absätze auf, weil der Wortlaut dort einer geltenden Festlegung
widerspricht oder die Zusage nicht trägt. F-4 bis F-10 arbeitet der Verfasser beim Übernehmen ein.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, vor slice-660, hält Punkt 2a auf | „Ein übernommener Auftrag mit `outcomeUnknown`“ ist nicht bestimmt. Im Bestand bleibt das Kennzeichen auch auf beendeten Aufträgen stehen: `quarantine` nach einer bestätigten Ablehnung, `discard` und das Verwerfen beim Löschen des Quellobjekts setzen es nicht zurück. Zählen nur offene Aufträge, fehlt die Sperre für einen verworfenen Auftrag mit wirklich unbekanntem Ausgang; das löst sie zu früh. Zählen alle, sagt der Text nicht, wer die Sperre eines beendeten Auftrags löst und was bei mehreren gilt. Außerdem bleibt SPEC-677 Nr. 3 („bei unbekanntem früherem Kontext bleibt die Ressource gesperrt“) ohne Ausnahme daneben stehen. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e); SPEC-677 Nr. 3 | Vorschlag Abschnitt 2a; `OrderStateMachine.kt`, `OrderWriter.kt` | ja | Zusage ohne bestimmte Menge |
| F-2 | MEDIUM, vor slice-660, hält Punkt 2a auf | Die Sperre löst sich nur mit einem belegten `lateEffectBound`. Für die Connectoren von `iam` nennt die Spezifikation weder `retrySafety` noch diese Frist; SPEC-674 Nr. 4 verweist auf SPEC-137 und SPEC-138, und dort steht allein das Sichtbarkeitsfenster einiger Familien. Alte Aufträge speichern weder Aufrufzeit noch Versionsstand des Ziels, `CONDITIONAL_WRITE` hilft also nicht. Ohne Festlegung gilt `NONE`: Dann bliebe nicht nur jeder übernommene, sondern nach dem Umzug auch jeder neue unbekannte Ausgang gesperrt. Heute liest der Worker und wiederholt nach SPEC-119 Nr. 3. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und l); SPEC-678 Nr. 2; SPEC-138 Nr. 5 | Vorschlag Abschnitt 2a, „Annahme, im Slice zu belegen“ | ja, Suche nach `lateEffectBound` | Voraussetzung ohne Festlegung |
| F-3 | MEDIUM, vor slice-660, hält Punkt 3 auf | „Die Übergabe prüft eine gesperrte Bindung erneut, auch wenn sie unverändert ist“ widerspricht SPEC-357 Nr. 3: Gleicht die Liste dem Stand, „geschieht nichts“. Beide Sätze lassen sich nicht zugleich bauen, und `PRV-CT-112` verlangt gerade diesen Weg. | SPEC-357 Nr. 3 | Vorschlag Abschnitt 3, SPEC-674 Nr. 4 d) | ja | Folgestelle nicht nachgezogen |
| F-4 | MEDIUM, vor slice-660 | „Die nicht `RETIRED` ist“ schließt `PROPOSED` ein. Ein Vorschlag einer einzelnen Person, den niemand freigegeben hat, sperrte damit bei der nächsten Übergabe ein Ziel von `iam` samt Entzügen. SPEC-674 Nr. 4 b) sagt aber, kein Principal sperre eine Bindung von `iam`. Nötig ist die Sperre nicht: Eine nie freigegebene Bindung schreibt nicht, und ihre Freigabe scheitert später an der aktiven Bindung von `iam`. | SPEC-674 Nr. 4 b); SPEC-675 Nr. 3 a) und Nr. 5 b); [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) und l) | Vorschlag Abschnitt 3 | ja, am Text | Sperre weiter als ihr Zweck |
| F-5 | MEDIUM, vor slice-541 | Der offene Halbsatz betrifft jede gesperrte Bindung, nicht nur `iam`. SPEC-677 Nr. 2 a) 2. nennt für `BINDING_NOT_ACTIVE` weder Auftragszustand noch Versuchsverbrauch noch die einmalige Meldung. „Bleibt `PENDING`“ stimmt auch nicht: Übernommene Aufträge können in jedem offenen Zustand stehen. Für `BINDING_VIOLATION` und `PORT_NOT_CONFIGURED` ist dieselbe Frage dort schon beantwortet. slice-541 baut diese Prüfung. | SPEC-677 Nr. 2 a); [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | Vorschlag Abschnitt 3, „Vor dem Einbau zu prüfen“ | ja | Übergang ohne festgelegten Zustand |
| F-6 | MEDIUM, vor slice-541 | Der Lauf der Bestandsaufnahme wird nun später bearbeitet als angefordert. Fällt dazwischen eine Voraussetzung weg (Bindung `BLOCKED` oder `RETIRED`, Umsetzung oder Zuordnung fehlt), sagt kein Satz, wie er endet; er bliebe `RUNNING` und wäre bei jedem Durchgang wieder fällig. | SPEC-679 Nr. 1; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) | Vorschlag Abschnitt 4a | ja | Übergang ohne festgelegten Zustand |
| F-7 | LOW, vor slice-660 | Ein genannter Lösungsweg ist meist nicht gangbar. Die `coordinationRef` einer freigegebenen Bindung lässt sich weder durch erneute Vorlage noch durch Ablösung ändern. Der Betreiber kann allein an der Bindung von `iam` eine schon vorhandene Referenz der anderen eintragen. Der Text lässt außerdem die nicht sicher feststellbare Abgrenzung aus, die SPEC-675 Nr. 3 a) wie eine Überschneidung behandelt. | SPEC-675 Nr. 5 a) und Nr. 7 a) | Vorschlag Abschnitt 3 | ja | Lösungsweg nicht ausführbar |
| F-8 | LOW, vor slice-541 | SPEC-119 Nr. 3 legt den übernehmenden Worker auf `open-iam-provisioning` fest. Mit der Bibliothek stimmt das für keine Fachdomäne mehr. Der Vorschlag nennt die Stelle nicht. | SPEC-674 Nr. 2 | `spec/specification.md` · SPEC-119 Nr. 3, `PENDING → IN_PROGRESS` | ja | Folgestelle nicht nachgezogen |
| F-9 | LOW, vor slice-541 | SPEC-222 Nr. 1 b) nennt die Schreiber der Auditkette „abschließend“, aber nicht `DOMAIN_PROVISIONING`, das slice-541 schreibt. Es fehlen auch andere Aktionen aus SPEC-123, etwa `RESTRICTION_APPLIED`, `PROVISIONING_HOLD_RELEASE`, `ACCOUNT_RELEASE` und die von `blf-decision`. Der Mangel bestand schon. Eine einzelne Ergänzung reicht nicht, die ganze Liste muss stimmen. | SPEC-123 b) | `spec/specification.md` · SPEC-222 Nr. 1 b) | ja, Mengenvergleich | Abschließende Liste unvollständig |
| F-10 | LOW, vor slice-660 | „Technisch erkennen lässt sie sich nicht“ ist als Begründung zu stark. Ein Ausschluss von `open-iam-provisioning` vor der eigenen Bindung wäre denkbar, verlangte aber neue Verträge und hielte einen späteren Start einer alten Instanz nicht auf. Der Bestand kennt `ModuleUseStore` im Code noch gar nicht. Am Spec-Text und an der Betreiberpflicht ändert das nichts. | SPEC-428 Nr. 8; SPEC-441 Nr. 2 i) | Vorschlag Abschnitt 2, Begründung | ja | Begründung weiter als der Beleg |

## Wortlaut zu den Befunden

**F-1**, SPEC-674 Nr. 4 d), ersetzt den ersten Satz des Absatzes aus Abschnitt 2a:

> Trägt ein übertragener Auftrag, gleich in welchem Zustand, `outcomeUnknown`, setzt die Übertragung für seine Ressource
> die Schreibsperre nach SPEC-677 Nr. 3; ob der Ausgang inzwischen geklärt war, unterscheidet der Bestand nicht. Bei
> mehreren solchen Aufträgen einer Ressource nennt die Sperre den jüngsten und endet erst, wenn der Nachweis für alle
> gilt. Ist der Auftrag schon beendet, führt der nächste Auftrag der Ressource den Nachweis; das Warten auf die Frist
> verbraucht keinen Versuch.

SPEC-677 Nr. 3, nach „insbesondere bei unbekanntem früherem Kontext“ einfügen:

> (für Aufträge aus der Zeit vor der Bibliothek gilt SPEC-674 Nr. 4 d))

`PRV-CT-113`, anfügen:

> Weitere Teilfälle, je mit `outcomeUnknown`: ein Auftrag in `QUARANTINED` und ein beim Löschen des Quellobjekts
> verworfener, danach je ein neuer Entzug derselben Ressource; zwei solche Aufträge einer Ressource. Vor Ablauf der
> Frist zeigt ein Lesen keine Änderung: kein Schreibaufruf. Danach wird der Entzug `VERIFIED`

Rote Mutationen dazu: „Übertragung betrachtet nur offene Aufträge“, „Sperre endet mit dem ersten geklärten Auftrag“,
„Lesen vor Ablauf der Frist hebt die Sperre auf“.

**F-2**, SPEC-674 Nr. 4, nach „der die Garantien nach SPEC-678 Nr. 2 aus SPEC-137 und SPEC-138 meldet“:

> Als `retrySafety` meldet er `CONVERGENT_SET`, wenn die Vertragsfälle der Familie es belegen, mit `lateEffectBound` als
> der je Familie festgelegten Höchstdauer, in der ein abgebrochener Aufruf noch wirken kann; sonst `NONE`. Das
> Sichtbarkeitsfenster nach SPEC-138 Nr. 5 ist diese Frist nicht: Es misst, wann eine Wirkung sichtbar wird.

Den Wert je ausgelieferter Familie legt der Architect vor slice-660 fest. Ist er für eine Familie nicht belegbar, ändert
der Umzug das Verhalten von `iam` bei unbekanntem Ausgang; das gehört dann dem Operator vorgelegt.

**F-3**, SPEC-357 Nr. 3, nach „geschieht nichts“:

> , ausgenommen die erneute Prüfung einer mit `BINDING_OVERLAP` gesperrten Zielbindung der Fachdomäne `iam` (SPEC-674
> Nr. 4 d)); sie ändert allein diese Zielbindung, nicht den Stand der Übergabe, und schreibt kein
> `OPERATOR_BINDING_CHANGE`

**F-4**, SPEC-675 Nr. 3 a), nach „Ausgenommen sind Bindungen in `RETIRED`, für `iam` nach SPEC-674 Nr. 4 b),“:

> für die Prüfung einer Bindung von `iam` auch eine Bindung einer anderen Fachdomäne, die noch nie `ACTIVE` war,

`PRV-CT-112`, anfügen: „Eine nur vorgelegte Bindung im selben Bereich sperrt die von `iam` nicht; ihre Freigabe danach
ist `BINDING_OVERLAP`“. Rote Mutation: „Vorgelegte Bindung zählt“.

**F-5**, SPEC-677 Nr. 2 a) 2., anfügen:

> Der Versuch verbraucht keinen Versuch. Der Auftrag geht nach `RETRYABLE` und wartet die Höchstwartezeit nach SPEC-166,
> nie nach `QUARANTINED`; Teilwirkungen und unbekannte Ausgänge folgen Nr. 3 und 4, und ein Auftrag in `QUARANTINED`
> bleibt es. Trägt er diesen Code schon aus seinem letzten Versuch, entstehen weder Audit-Ereignis noch Meldung erneut,
> auch nicht `PROTECTIVE_MEASURE_BLOCKED`. Wird die Bindung wieder `ACTIVE`, setzt dieselbe Transaktion ihre nach dieser
> Ziffer wartenden Aufträge auf sofort fällig.

In SPEC-674 Nr. 4 d) steht dann statt „bleiben `PENDING` ohne Schreibzugriff“: „bleiben offen ohne Schreibzugriff“. In
`PRV-CT-27`, `PRV-CT-112` und U-4 von slice-660 wird `PENDING` zu „offen mit `BINDING_NOT_ACTIVE`“. slice-541 braucht
dazu eine Zelle: gesperrte Bindung, zwei Durchgänge, eine Meldung, `attempts` unverändert, nach der Freigabe sofort
fällig.

**F-6**, SPEC-679 Nr. 1, an den Absatz aus Abschnitt 4a anfügen:

> Fehlt bei der Bearbeitung eine Voraussetzung, unter der `run` den Lauf nicht beginnen würde, oder ist die Bindung
> nicht `ACTIVE` oder ihre Umsetzung nicht eingebunden, endet er `INCOMPLETE` mit deren Code. Der Datensatz führt keine
> Lease: Zwei Instanzen können das Ziel doppelt lesen, das Ende setzt genau eine. Nach einem Abbruch kann `DriftHandler`
> zu derselben Abweichung erneut gefragt werden.

`PRV-CT-114`, anfügen: „Bindung nach `run` und vor der Bearbeitung gesperrt: Lauf endet `INCOMPLETE` mit
`BINDING_NOT_ACTIVE`“. Rote Mutation: „Lauf bleibt `RUNNING`“.

**F-7**, SPEC-674 Nr. 4 d), die Sätze zu Überschneidung und Lösung:

> Ergibt die Prüfung nach SPEC-675 Nr. 3 a) für zwei bestehende Ziele von `iam` `BINDING_OVERLAP`, werden beide
> Bindungen `BLOCKED`. Ergibt sie es gegenüber einer Bindung einer anderen Fachdomäne, wird allein die von `iam`
> `BLOCKED`.

> Gelöst wird das durch eine Übergabe des Betreibers, die an der Bindung von `iam` einen getrennten `container` oder die
> schon freigegebene `coordinationRef` der anderen Bindung nennt, oder durch Stilllegen der anderen (SPEC-675 Nr. 7) und
> eine anschließende Übergabe. Zwischen zwei Zielen von `iam` genügt auch eine gemeinsame neue `coordinationRef`.

Die Regel, welche Bindung gesperrt wird, gilt ebenso für jede spätere Übergabe. Sie gehört darum nach b), und d)
verweist darauf.

**F-8**, SPEC-119 Nr. 3:

> `PENDING → IN_PROGRESS`: Der Worker der Provisionierungsbibliothek (SPEC-674 Nr. 2) übernimmt den Auftrag, für `iam`
> angestoßen durch `PROVISIONING_ORDER`, sonst durch `DOMAIN_PROVISIONING_ORDER`; einen in `HELD` übernimmt er nicht.

**F-9**, SPEC-222 Nr. 1 b), statt der Aufzählung:

> Die Schreiber sind abschließend die der Aktionen nach SPEC-123 b); den Schreiber einer Aktion nennt ihr Abschnitt.

Die Zusätze der heutigen Aufzählung zu Ort und Schreiber einzelner Aktionen bleiben dahinter stehen.

## Antworten auf die Schwerpunkte

| Punkt | Ergebnis | Vor | ADR |
|---|---|---|---|
| 1 `ARCH-NEG-44` | trägt ohne Befund | slice-660, Regel und Umzug zusammen | nein |
| 2 Alte Instanzen | trägt, F-10 nur zur Begründung | slice-660 | nein |
| 2a Unbekannter Ausgang | trägt erst mit F-1 und F-2 | slice-660 | nein |
| 3 Überschneidung | richtige Wahl, Text erst mit F-3, F-4 und F-7 | slice-660 | nein |
| 3 Zustand und Meldung | F-5 | slice-541 | nein |
| 4 Worker und Anstoß | trägt mit F-8 und F-9 | slice-541 | nein, Trigger vor dem Bau bestätigen |
| 4a Bestandslauf | trägt mit F-6 | slice-541 | nein |
| 5 Kleine Stellen | stimmen | Verbotslisten slice-541, Rest frei | nein |

1. **`ARCH-NEG-44`:** Die Nummer ist frei, ebenso `PRV-CT-112` bis `PRV-CT-114`. In den vier Fachmodulen nennt heute in
   den Hauptquellen allein `OrderProcessor.kt` `ApplySession`. Port-Modul, Keycloak-Connector, Testkit und der Dekorator
   der Referenzanwendung liegen außerhalb. Verboten ist nur die Deklaration von `OrderStateMachine`, die Nutzung der
   Bibliothek bleibt möglich. Paket plus Name reichen: Ohne `ApplySession` schreibt ein zweiter Worker nichts ins Ziel.
   Übergänge unter anderem Namen, heute etwa in `OrderWriter.eraseSource`, hält das Review; der Text sagt das.
2. **Alte Instanzen:** Mit den geltenden Verträgen erkennt die Bibliothek sie nicht. Das Modulverzeichnis und
   `ModuleUseStore` führen Artefaktnamen ohne Version, und die Bindungen verschiedener Kompositionen sind geteilt. Die
   Betreiberpflicht ist nötig.
3. **Überschneidung:** Allein `iam` zu sperren verträgt sich mit dem Lastenheft.
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) verbietet unkoordiniertes
   Schreiben, e) verlangt die Meldung nicht ausführbarer Schutzmaßnahmen.
   [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) lässt Entzüge unter der
   Wiederanlaufsperre sofort laufen und sagt nichts zu einer fehlenden technischen Berechtigung. Eine neue Entscheidung
   des Operators ist nicht nötig: [ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 6 und
   SPEC-674 Nr. 4 b) legen die Sperre schon fest. Die Folge, dass Kontosperren in diesem Ziel bis zur Lösung nicht
   wirken, gehört ihm aber genannt und in die Betreiberanleitung.
4. **Worker und Anstoß:** [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 6 verwarf die
   Erweiterung für IAM, weil Namen der IAM-Module in den Kern kämen. `blf-provisioning` gehört zum Kern, der Grund
   greift hier nicht. Die Arbeiten brauchen weder Sicherheitskontext noch Policy und lösen nur Fälliges früher aus.
   Der Re-Evaluierungs-Trigger tritt ein, sein Ausgang „bestätigt“ genügt. Er gehört vor dem Bau in den Plan von
   slice-541, nicht erst in dessen Closure-Notiz.
5. **Bestandscode:** `writeStarted` setzt das Kennzeichen vor dem ersten schreibenden Aufruf. Ein abgebrochener Auftrag
   ohne Kennzeichen hat also nichts gesendet, und der erste Teil von `PRV-CT-113` stimmt. Die Frist ab der Übertragung
   ist sicher, sofern die alten Instanzen beendet sind.
6. **Kleine Stellen:** `ARCH-NEG-36` und `ARCH-NEG-37` entsprechen SPEC-646 Nr. 5. Die drei Portnamen fehlen in SPEC-279
   Nr. 1 tatsächlich, und kein Worker nennt sie. Die vier Präfixe sind frei.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Widerspruch zu Lastenheft oder ADR | geprüft; keiner in den gewählten Lösungen, F-1 und F-2 berühren die Zusage aus [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und l) |
| Decken-Regel | geprüft; kein Spec-Wortlaut nennt ADR, Slice oder Welle |
| Metrik angehaltener Arbeiten | geprüft; SPEC-992 gilt je Arbeit des Kerns ohne eigene Liste |
| Gesperrter Mandant | geprüft; SPEC-301 Nr. 6 a) erfasst Provisionierung und Bestandsaufnahmen allgemein |
| Fehler im Worker | geprüft; Zuordnung zu SPEC-486 Nr. 5 b) und c) passt zu den Arbeiten von `iam` |
| Angaben fremder Mandanten in `BindingFinding.overlaps` | geprüft; allein im Bericht an den Betreiber |
| Fallnummern gegen [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) | geprüft; dort endet die Reihe bei `PRV-CT-111` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 6 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zusage ohne bestimmte Menge · Voraussetzung ohne Festlegung · Folgestelle nicht
nachgezogen · Sperre weiter als ihr Zweck · Übergang ohne festgelegten Zustand · Lösungsweg nicht ausführbar ·
Abschließende Liste unvollständig · Begründung weiter als der Beleg

„Folgestelle nicht nachgezogen“ (F-3, F-8) kam schon im Bericht zum Schnitt von slice-541 vor. Vor der Übernahme sucht
der Verfasser deshalb jede geänderte Festlegung in der ganzen Spezifikation, nicht nur an den hier genannten Stellen.
Ein Beispiel ist „läuft ohne Unterbrechung“ in der Tabelle zu SPEC-676 Nr. 1 g), Zeile „Upgrade“.

## Verdikt

**Keine ADR nötig: bestätigt.** Übernehmbar sind die Punkte 1, 2, 4 und 5 sowie 4a mit F-6. Für slice-541 müssen F-5,
F-6, F-8 und F-9 stehen. Die Punkte 2a und 3 sind erst mit F-1 bis F-4 und F-7 übernehmbar und bedingen allein
slice-660. Offen bleibt danach nur der Wert von `lateEffectBound` je Familie (F-2). Bei Übernahme des Wortlauts genügt
eine Nachschau auf F-2.

## Nachtrag 2026-12-23: Gegenlesen der Übernahme

**Gegenstand:** `1635cb9fe` (vor slice-541) und `003351f1a` (für slice-660), gelesen aus den Commits. Nichts ausgeführt;
die Schreiberliste hat ein Skript verglichen. F-1 und F-2 sind zurückgestellt und hier nicht geprüft. F-3 bis F-9 sind
in der Spezifikation eingearbeitet.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM, blockiert `003351f1a` | Ob eine fremde Bindung die von `iam` sperrt, hängt daran, ob sie je `ACTIVE` war. Kein Fall prüft das: `PRV-CT-112` kennt allein eine Bindung, die `ACTIVE` ist, und eine nie freigegebene. Eine Umsetzung, die nur den jetzigen Zustand liest, bleibt grün. Sie ließe `iam` in einen Bereich schreiben, in dem eine gesperrte oder erneut vorgelegte Bindung schon Ressourcen führt. | SPEC-675 Nr. 3 a); SPEC-679 Nr. 3; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) | `spec/specification.md` · `PRV-CT-112` | ja | Zusage ohne Teilfall |
| N-2 | LOW | Der Übergang auf eine aktive Nachfolgerin macht wartende Aufträge sofort fällig. Kein Fall prüft das; `PRV-CT-29` deckt allein die Freigabe derselben Bindung. Ohne die Regel wartet ein Entzug höchstens die Höchstwartezeit länger. | SPEC-677 Nr. 2 a) | `spec/specification.md` · `PRV-CT-74` | ja | Zusage ohne Teilfall |
| N-3 | LOW, vor `next/` | Die Baupläne folgen dem neuen Text noch nicht. In slice-541 fehlen Zellen für `PRV-CT-114` und für das Warten mit `BINDING_NOT_ACTIVE`. In slice-660 verlangt U-4 weiter `PENDING`, es fehlen `PRV-CT-112`, `PRV-CT-113` und `ARCH-NEG-44`, und §6 führt die drei beantworteten Fragen als offen. | SPEC-674 Nr. 4; SPEC-677 Nr. 2 a) | slice-541 §3; slice-660 §3 und §6 | ja, Suche | Bauplan nicht nachgezogen |

**N-1,** `PRV-CT-112`, anfügen:

> Je eigener Lauf: Die Bindung der anderen war `ACTIVE` und ist bei der ersten Initialisierung mit `iam` manuell
> gesperrt bzw. nach einer Versionssperre erneut vorgelegt (`PROPOSED`): Die Bindung von `iam` ist `BLOCKED` mit
> `BINDING_OVERLAP`

Rote Mutation: „Die Prüfung liest den jetzigen Zustand statt, ob die Bindung je `ACTIVE` war“.

**N-2,** `PRV-CT-74`, anfügen:

> Eigener Lauf: Die Vorgängerin ist manuell gesperrt, und ihr Entzug wartet mit `BINDING_NOT_ACTIVE`; mit der Freigabe
> der Nachfolgerin samt `BINDING_REOPEN` ist er ohne Vorstellen der Uhr fällig und wird `VERIFIED`

Rote Mutation: „Der Übergang auf die Nachfolgerin lässt den Zeitpunkt des nächsten Versuchs stehen“.

N-1 und N-2 gehören zur selben Klasse. Die übrigen neuen Sätze beider Commits habe ich darauf durchgesehen; weitere
Lücken, die eine falsche Umsetzung mit Folgen für Schreibzugriffe grün ließen, habe ich nicht gefunden.

**Antworten.**

- **Drei Abweichungen:** alle richtig. F-3 zeigt auf SPEC-674 Nr. 4 b), wo die Regel jetzt steht. Das dauerhafte Merkmal
  aus F-4 ist nötig, weil eine freigegebene Bindung über die Versionssperre wieder `PROPOSED` werden kann; es fehlt
  nur der Fall (N-1). F-5 schließt `CONNECTOR_VERSION_CHANGED` richtig aus, das weiter nach `QUARANTINED` führt. Der
  Übergang auf die Nachfolgerin widerspricht SPEC-675 Nr. 7 c) nicht: Dort bleiben Zustand, Code und Versuche, der
  Zeitpunkt ist nicht genannt. Aufträge eines entfernten Ziels von `iam` warten nicht endlos, weil SPEC-357 Nr. 4 c) sie
  verwirft.
- **Schreiberliste:** stimmt. SPEC-123 b) enthält jede Aktion der früheren Aufzählung. Keine andere Stelle der
  Spezifikation nennt eine Aktion, die dort fehlt. Die eigens festgelegten Schreiber sind erhalten.
- **Folgestellen:** SPEC-279 Nr. 1, Nr. 2 b) und d) und Nr. 4, SPEC-486, `ARCH-NEG-23`, SPEC-676 Nr. 1 g), `ARC-101` und
  das Diagramm der Worker stimmen überein. „Ohne Unterbrechung“ steht für den Umzug nirgends mehr, auch das Lastenheft
  sagt es nicht zu.
- **Fälle:** `PRV-CT-29`, `PRV-CT-27`, `PRV-CT-113` und `PRV-CT-114` prüfen, was ihr Text zusagt. `PRV-CT-112` ist, bis
  auf N-1, vollständig.

**Verdikt zum Nachtrag:** `1635cb9fe` ist übernehmbar, N-2 läuft mit. `003351f1a` ist es, sobald der Teilfall aus
N-1 steht. Bei wörtlicher Übernahme ist kein weiteres Gegenlesen nötig.
