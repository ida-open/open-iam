# Review-Report: Folge eines nicht bestandenen `PTC-CT-28` und Meldung einer verlorenen Lease — 2026-12-24

**Review-Art:** Design — Spec-Entwurf gegen Lastenheft, Spezifikation und
[ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md).

**Gegenstand:** `haupt/ptc-ct-28-folge.md`, gelesen gegen `plan-start` `ff26840c0` mit
[ADR-0217](../plan/adr/0217-ssh-zu-zielsystemen.md); Kennungen erneut gegen
`3324d5c1e` geprüft.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f),
i), l) samt „Negative (Capability)“, [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (Anfang), SPEC-119
Nr. 3, SPEC-128,
SPEC-162 bis SPEC-164, SPEC-453, SPEC-674 Nr. 3, SPEC-677 Nr. 1 bis Nr. 3, SPEC-678 Nr. 1, SPEC-682,
[ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md).

**Belege:** Alles aus Text hergeleitet. Kein Test, kein Gate und kein Zielclient gefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| P-1 | MEDIUM, blockiert | Fall (g) weist richtige Connectoren ab. Ein Ziel, das `accept` verzögert, hält den Aufbau nicht auf: Das Betriebssystem nimmt die TCP-Verbindung an und puffert. Ein Connector ohne TLS sendet dann rechtzeitig; das Ziel liest den Aufruf nach dem Ende von `apply` und zeichnet ihn auf. Richtig wäre dort `UNKNOWN`, verlangt ist `RETRYABLE`. Folge nach (a): Der Connector schreibt nichts, auch keinen Entzug. | SPEC-678 Nr. 1 (`UNKNOWN`, sobald etwas gesendet sein kann) | (h), `PTC-CT-28` (g) | ja, im Test | Fall widerspricht Vertrag |
| P-2 | MEDIUM, blockiert | Fall (f) ist bei mehreren schreibenden Aufrufen nicht erfüllbar. Hält der zweite an, hat das Ziel den ersten schon aufgezeichnet; verlangt ist „keinen schreibenden Aufruf“. War der Ausgang des ersten unbekannt, gilt `UNKNOWN` statt `RETRYABLE`. | SPEC-678 Nr. 1 (Rangfolge der Ausgänge) | (h), `PTC-CT-28` (f) | ja, im Test | Fall widerspricht Vertrag |
| P-3 | MEDIUM, blockiert | Kein Fall findet das erneute Senden durch den Zielclient. Szenario: Die Verbindung reißt nach dem Senden ab, der Client hängt und sendet später von selbst erneut, ohne `beforeWrite` und ohne Prüfung. (f) und (g) bleiben grün, `PTC-CT-17` zählt ohne Verbindungsabbruch. Außerdem kann ein Connector (f) als `notApplicable` melden und gilt dann als nachgewiesen. | Zusage ohne Prüfform; SPEC-678 Nr. 1 „vor jedem schreibenden Zielaufruf“ | (a), (h) | ja, im Test | Zusage ohne Prüfform |
| P-4 | MEDIUM, blockiert die Vorlage | Die Grenze ist zu klein benannt. Text, Bedrohung, Nutzerfrage und Antwort nennen nur den Stillstand genau zwischen Prüfung und Senden. Steht die ganze Maschine still, auch vor der Prüfung, zählt die Uhr nach (a) die Zeit womöglich nicht mit; die Prüfung gelingt, der Aufruf geht spät hinaus. Der Entwurf weiß das (Abschnitt 7), der Nutzer erfährt es nicht. | Entwurf Abschnitt 7; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | (b), (g), Abschnitte 4 und 6 | nein | Restrisiko unvollständig vorgelegt |
| P-5 | MEDIUM, blockiert die Vorlage | Die Nutzerfrage lässt zwei Folgen aus: Für einen selbst geschriebenen `iam`-Connector gilt die Pflicht, aber ohne Test hält ihn nichts an. Und ohne Test muss jemand Entzüge von Hand im Ziel ausführen. | [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md), [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) und l) | Abschnitt 4 | nein | Restrisiko unvollständig vorgelegt |
| P-6 | MEDIUM | Die Anleitung kann den zurückgekehrten Zugang übersehen. Nach dem Beenden der Instanz kann ein schon gesendeter Aufruf noch wirken. Eine sofortige Bestandsaufnahme zeigt dann keine Abweichung. Offen ist auch, was gilt, wenn der zweite Eintrag ausbleibt, etwa nach einem Absturz. | SPEC-453 Nr. 1 (`lateEffectBound`) | Abschnitt 5 | nein | Anleitung lückenhaft |
| P-7 | LOW | Nur der Beginn des Aufrufs ist begrenzt. Er kann bis zum Doppelten der Summe dauern; SPEC-164 verlangt nur die einfache Summe unter der Lease. Bei 200 s Summe läuft er bis 400 s, die Frist zählt aber schon ab 300 s. Mit den Vorgaben (35 s) tritt das nicht ein. | SPEC-164, SPEC-677 Nr. 3 | (a) | nein | Grenze unvollständig |
| P-8 | LOW | „bleibt `VERIFIED`, bis eine Bestandsaufnahme die Abweichung zeigt“ sagt, der Auftrag ändere sich danach. `VERIFIED` ist ein Endzustand; die Bestandsaufnahme meldet nur die Abweichung. | SPEC-119 | (b) | nein | Zustand ungenau |
| P-9 | LOW | `SPEC-1005` bis `SPEC-1007` sind belegt ([ADR-0217](../plan/adr/0217-ssh-zu-zielsystemen.md)). Nächste freie Kennung: `SPEC-1008`. `THR-518` und `SEC-539` sind frei. | [ADR-0217](../plan/adr/0217-ssh-zu-zielsystemen.md) | (d), (f) | ja, `grep` | Kennung belegt |

## Wortlaut zu den Findings

- **P-3, P-7: (a), erster Absatz ersetzt durch:**

  > Ein schreibender Zielaufruf beginnt und endet, bevor seit dem Aufruf von `beforeWrite` die Summe beider Zeitgrenzen
  > vergangen ist. Das prüft der Connector unmittelbar vor dem Senden mit einer Uhr, die weiterläuft, wenn der Prozess
  > angehalten ist. Ist die Summe vergangen, sendet er nichts, und das Ergebnis ist `RETRYABLE` mit
  > `CONNECTOR_RETRYABLE`, soweit kein anderer Ausgang vorgeht. Jedes erneute Senden ist ein eigener schreibender
  > Zielaufruf mit eigenem `beforeWrite`, auch nach einem Verbindungsabbruch; eine selbsttätige Wiederholung im
  > Zielclient ist dafür abgeschaltet. Nach dem Ende von `apply` sendet er nichts mehr, auch nicht aus einem eigenen
  > Thread. Das gilt auch für `iam`.

- **P-4, P-8: (b) ersetzt durch:**

  > Sendet der Connector entgegen seinem Vertrag erst nach dem Ende der dortigen Frist, hält keine Sperre das auf.
  > Dasselbe gilt mit bestandenem Fall, wenn der Prozess zwischen der Prüfung und dem Senden steht oder wenn die ganze
  > Maschine nach `beforeWrite` steht und die Uhr diese Zeit nicht mitzählt. Der Auftrag eines so zurückgenommenen
  > Entzugs bleibt `VERIFIED`; die Abweichung zeigt erst eine Bestandsaufnahme.

- **P-4: (g), THR-518, letzter Satz der Maßnahme:** „Nicht verhindert: Stillstand des Prozesses zwischen Prüfung und
  Senden und Stillstand der ganzen Maschine nach `beforeWrite`; für `iam` hält ein fehlender Nachweis nicht an“.

- **P-1 bis P-3: (h), `PTC-CT-28`, Fall:**

  > ; (f) je schreibendem Zielaufruf ein eigener Lauf: Das `beforeWrite` davor kehrt erst nach der Summe beider
  > Zeitgrenzen mit `PROCEED` zurück, jedes frühere sofort, und jeder frühere Aufruf gelingt; (g) wo der Aufbau eine
  > Antwort des Ziels oberhalb von TCP braucht, etwa bei TLS oder SSH: Das Ziel gibt sie bei neuer Verbindung erst nach
  > dem Ende von `apply`; (h) das Ziel empfängt den schreibenden Aufruf ganz und trennt die Verbindung ohne Antwort,
  > `beforeWrite` liefert danach `STOP`. (f) und (h) sind allein bei einem Connector ohne Netzaufruf `notApplicable`

  Erwartung:

  > bei (f) zeichnet das Ziel den angehaltenen Aufruf und jeden weiteren schreibenden bis eine weitere Summe später
  > nicht
  > auf, Ergebnis `RETRYABLE`; bei (g) ebenso keinen über diese Verbindung, Ergebnis `RETRYABLE`, für Keycloak nach
  > SPEC-135; bei (h) genau einen schreibenden Aufruf, Ergebnis `UNKNOWN`

  Zusätzliche rote Mutation: Der Zielclient wiederholt nach dem Abbruch selbst (slice-716, Keycloak slice-660).

- **P-6: Abschnitt 5 ersetzt durch:**

  > 1. Die Instanz zur genannten Kennung finden (Logeintrag ihrer Initialisierung; so lange aufbewahren, wie sie läuft).
  >    Läuft ihr Prozess noch, ihn beenden. Nach einem Absturz oder harten Neustart erscheint die Meldung auch; dann ist
  >    hier nichts zu tun.
  > 2. `lateEffectBound` des Ziels und sein Sichtbarkeitsfenster abwarten. Ein schon gesendeter Aufruf kann bis dahin
  >    noch wirken.
  > 3. Die Zielbindung mit einer Bestandsaufnahme prüfen. Sie zeigt einen zurückgekehrten Zugang als Abweichung; was
  > dann
  >    geschieht, entscheidet die Fachdomäne.
  >
  > Meldet die Instanz für diesen Auftrag `NOT_SENT`, entfallen die Schritte 2 und 3. Bei `SENT_POSSIBLE` und ohne
  > zweiten Eintrag sind sie nötig.

- **P-9:** `SPEC-1005` in (d) und (f) wird `SPEC-1008`, Zeile nach `SPEC-1007`.

## Antworten auf die Schwerpunkte

1. **Lastenheft:** Die Herleitung stimmt.
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) lässt Entzüge nur beim
   Umfang durch, der sich zwischen Prüfung und
   Schreiben ändern kann; „Negative (Capability)“ verweist genau darauf. Der Vorrang in e) gilt für einen Entzug, der
   ausgeführt werden darf. [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) liest es
   ebenso. Der Preis gehört in die Nutzerfrage (P-5).
2. **`iam`:** Mit l) und [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) verträglich, gleich behandelt
   wie `PTC-CT-22` und `PTC-CT-23`. Es ist aber eine Lücke,
   die der Nutzer kennen muss (P-5).
3. **Schranke:** Mit den Vorgaben reicht sie, weil jeder Aufruf vor dem Ende der Lease beginnt. Mehrere Aufrufe sind
   gedeckt, weil jeder sein `beforeWrite` hat. Offen waren Wiederholung im Client (P-3), Stillstand der Maschine (P-4)
   und große Zeitgrenzen (P-7). Voraussetzung bleibt, dass der Betreiber `lateEffectBound` richtig zusichert.
4. **Fälle (f), (g):** So nicht eindeutig (P-1, P-2), mit dem Wortlaut oben schon.
5. **Meldung:** Die frühere Instanz steht im Log, sobald ein anderer Worker übernimmt. Keine Meldung gibt es, solange
   keiner übernimmt oder wenn der Übernehmer zwischen Commit und Logeintrag abstürzt; das ist als Grenze vertretbar.
   Redaction: Eine zufällige UUID und der feste Wert `result` sind unbedenklich. Anleitung: P-6.
6. **Kennungen:** P-9.

## Geprüfte Nutzerfrage

> **Anforderung:** Keine Änderung. Das Lastenheft verlangt schon, dass nicht sicher ausführbare Vorgänge vor dem
> Schreiben abgewiesen werden.
>
> **Technik:** Ein Adapter kann hängen bleiben und eine alte Änderung erst viel später senden. Dann kann ein schon
> bestätigter Entzug wieder aufgehoben werden. Soll ein Adapter nur schreiben dürfen, wenn ein Test belegt, dass er nach
> Ablauf seiner Zeit nichts mehr sendet?
>
> - **A, Ja (Empfehlung):** Ohne den Test schreibt der Adapter nichts, auch keine Entzüge. Die muss dann jemand direkt
> im
>   Zielsystem ausführen; ein als Schutzmaßnahme nötiger Entzug wird gemeldet. Wer die Zielbindung freigibt, sieht das
>   vorher. Bleibt ein Aufruf hängen, nennt das Log die betroffene Instanz, sobald eine andere übernimmt.
> - **B, Ja, aber Entzüge laufen auch ohne Test:** Dringende Entzüge hängen nicht am Test. Dafür muss das Lastenheft
>   geändert werden, und auch ein Entzug kann verspätet eintreffen und etwas neu Vergebenes entfernen.
> - **C, Nur melden:** Der Adapter schreibt weiter, das Risiko bleibt. Das passt nicht zum Lastenheft.
>
> Zwei Grenzen bleiben auch bei A: Steht der Adapter genau vor dem Senden still oder der ganze Rechner während des
> Vorgangs, kann eine alte Änderung trotzdem spät ankommen. Und bei selbst geschriebenen IAM-Adaptern gilt die Regel
> zwar, ein fehlender Test hält sie aber nicht an.

## Geprüfter Antworttext an Open NET (nach der Entscheidung, bei A)

> Ihr habt recht: Bisher hat ein nicht bestandener `PTC-CT-28` keine Folge. Wir ändern das. Ohne den Nachweis gilt die
> Operation als nicht nachgewiesen: Die Bindung nennt sie vor der Freigabe in `unprovenOperations`, und sie sendet
> nichts, auch keinen Entzug (`CAPABILITY_MISSING`). Fehlt der Nachweis für `read`, betrifft das jede Operation. Die
> Freigabe selbst gelingt weiter. So wirkt es auch, wenn der Nachweis erst später entfällt.
>
> `PTC-CT-28` prüfte bisher nur ein verstummendes Ziel, nicht einen hängenden Adapter. Neu gilt: Ein schreibender Aufruf
> beginnt und endet, bevor seit dem Aufruf von `beforeWrite` `connect` plus `request` vergangen sind. Bitte prüft das
> unmittelbar vor dem Senden, bei NETCONF vor dem `commit`. Ist die Zeit vorbei, sendet ihr nichts und meldet
> `RETRYABLE`, soweit kein anderer Ausgang vorgeht. Jedes erneute Senden braucht ein eigenes `beforeWrite`; schaltet
> eine
> selbsttätige Wiederholung in eurer Client-Bibliothek dafür ab. Nach dem Ende von `apply` darf nichts mehr hinausgehen.
> Der Fall prüft das mit.
>
> Zusätzlich nennt das Log die Instanz, die einen Auftrag hielt, sobald nach Ablauf ihrer Lease eine andere ihn
> übernimmt, und ob ihr Aufruf später zurückkehrt. Eine Metrik zählt die Übernahmen. Während der Lease, in der
> Voreinstellung 300 Sekunden, gibt es noch keine Meldung.
>
> Eine Grenze bleibt: Steht euer Prozess genau zwischen Prüfung und Senden still oder die ganze Maschine nach
> `beforeWrite`, kann der Aufruf verspätet ankommen. Dann hilft es, die gemeldete Instanz zu beenden, `lateEffectBound`
> abzuwarten und den Bestand zu prüfen.

## Negativbefunde

- Keine ADR nötig: Die Folge ergibt sich aus dem Lastenheft und nutzt den Weg aus
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md), der Port bleibt gleich.
- Decken-Regel: Der Spec-Wortlaut (a) bis (h) nennt keine ADR und keinen Slice.
- Dass auch ein fehlender Nachweis für `read` jede Operation sperrt, ist schlüssig: Jeder Auftrag liest vor dem
  Schreiben.
- `list` ohne Folge ist vertretbar, es schreibt nichts.
- Fencing, Frist ab `endedAt` und das Verhalten nach `RETRYABLE` bleiben unverändert.

## Summary

HIGH 0 · MEDIUM 6 · LOW 3 · INFO 0

**Finding-Klassen:** Fall widerspricht Vertrag (2) · Restrisiko unvollständig vorgelegt (2) · Zusage ohne Prüfform ·
Anleitung lückenhaft · Grenze unvollständig · Zustand ungenau · Kennung belegt.

## Verdikt

Ansatz richtig, in der gelesenen Fassung **nicht vorlegbar**. Mit dem Wortlaut zu P-1 bis P-5 vorlegbar; eine weitere
Nachschau ist dann nicht nötig, wenn er unverändert übernommen wird. P-6 bis P-9 beim Einsetzen mit übernehmen.
