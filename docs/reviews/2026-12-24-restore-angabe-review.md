# Review-Report: Restore-Angabe entfernen und erneut übergeben — 2026-12-24

**Review-Art:** Design — Spec-Entwurf gegen Spezifikation, Lastenheft und ADRs.

**Gegenstand:** `haupt/restore-angabe-ende.md`, gelesen gegen `plan-start` 22f765019.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** SPEC-428 Nr. 1, 3 bis 6; SPEC-675 Nr. 3 b); SPEC-680; SPEC-222 Nr. 4 und 5; SPEC-357 Nr. 5;
SPEC-226 Nr. 6; SPEC-312 Nr. 8 b); SPEC-346, 347, 366 (je Restore); SPEC-492 Nr. 7; SPEC-557; SPEC-655 Nr. 2 und 3;
SPEC-677 Nr. 3 f); SPEC-988; SPEC-113 Anm. 1; `PRV-CT-105`; DPOL-E2E-018;
[ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md),
[ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md),
[ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md);
[LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) j),
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j);
`docs/user/betrieb-restore.md`, `docs/user/betrieb-audit.md`.

**Belege:** Alles aus Text hergeleitet. Kein Test und kein Gate gefahren.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| E-1 | HIGH, blockiert | „Die übrigen Schritte wirken dabei nicht noch einmal“ stimmt mit `blf-decision` nicht. SPEC-655 Nr. 2 b) erhöht die Epoche, sobald `RestoreNotice` vorliegt, ohne Bezug zur `restoreId`. Das geschieht in SPEC-428 Nr. 3 f); „je `restoreId` einmal“ gilt allein für Nr. 3 d). Szenario: Der Betreiber übergibt die Angabe Tage nach dem Restore erneut. In jedem Mandanten werden alle Entscheidungen ungültig, laufende Zugriffe `INVALIDATED` und alle Aussagen `UNTRUSTED`, bis frische kommen. Die Lücke besteht schon heute bei jedem Start mit der Angabe, auch bei mehreren Instanzen; der Entwurf macht das erneute Übergeben zum vorgesehenen Weg. | SPEC-428 Nr. 6 („lässt unberührt, was seit dem ersten Wirken entstanden ist“), SPEC-655 Nr. 2 b) und e) | Entwurf · Tabelle „Ergebnis“, Zeile 2 | nein, der Fall fehlt | Restore-Schritt ohne Bindung an `restoreId` |
| E-2 | MEDIUM, blockiert | Der ergänzte Teil von `PRV-CT-105` (f) hat keinen eindeutigen Ausgang. In diesem Lauf ist D2 → D3 schon nachgeliefert, D5 fehlt; die Bindung wartet also nicht. Sind die Zuordnungen beim Start ohne Angabe übergeben, läuft der Entzug dort und wird fälschlich `VERIFIED`. Danach kann er nicht mehr „warten“. | Zusage ohne eindeutige Prüfform; SPEC-680 Nr. 2, SPEC-357 Nr. 5 | Entwurf · Abschnitt 3, „ohne Angabe und dann mit dem Nachweis“ | nein | Prüffall ohne nötige Vorbedingung |
| E-3 | MEDIUM, vor der Vorlage zu beheben | Die Frage an den Nutzer nennt zwei Nachteile allein bei der anderen Möglichkeit. Der Vorschlag hat sie beim erneuten Start auch, nur kurz: Sperren in seither angelegten Mandanten und das Audit-Fenster. Mit `blf-decision` lehnt ein solcher Mandant zudem jede externe Entscheidung ab, bis jemand freigibt. | SPEC-428 Nr. 6, SPEC-655 Nr. 3 d) | Entwurf · „Frage an den Nutzer“ | nein | Entscheidungsfrage unvollständig |
| E-4 | LOW | Anleitung und Antwort sagen nicht, dass Nachliefern einen schon als `VERIFIED` geltenden Entzug nicht wieder öffnet. Keine gelesene Stelle sieht das vor. Ein Betreiber könnte das Nachliefern für ausreichend halten, und der Zugang im Ziel bliebe bestehen. | SPEC-677 Nr. 3 f), [ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md) („bevor er die Zuordnungen übergibt“) | Entwurf · Text für `betrieb-restore.md` und Antwort | nein | Restwirkung nicht genannt |
| E-5 | LOW | Die Antwort an Open PAM lässt die Ausnahme weg: Ein unbestimmtes Kennzeichen endet durch keinen Nachweis. | SPEC-675 Nr. 3 b) | Entwurf · „Antwort an Open PAM“ | nein | Ausnahme fehlt in der Auskunft |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **E-1**
  - SPEC-655 Nr. 2 b), erster Satz: „**Epoche:** Ist die größte Epoche der Ablage größer als die der Datenhaltung oder
    hat `RestoreNotice` sie in einem Mandanten des wiederhergestellten Bestands (SPEC-222 Nr. 5 (a)) für diese
    `restoreId` noch nicht erhöht, setzt die Initialisierung die Epoche des Mandanten auf das Maximum beider plus 1 und
    schreibt sie nach Nr. 1. Dass sie für eine `restoreId` erhöht ist, steht in derselben Transaktion fest; eine
    weitere Initialisierung mit derselben Angabe, auch einer anderen Instanz, erhöht sie deshalb nicht erneut.“
  - Ebenda, letzter Satz: „Ohne Unterschied und ohne Angabe bleibt die Epoche“ wird „Sonst bleibt die Epoche“; der
    Bezug auf [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) j) bleibt.
  - Ein bloßes „wenn die Angabe erstmals wirkt“ genügt nicht: Bricht die Initialisierung zwischen Nr. 3 d) und f) ab,
    bliebe die Erhöhung aus.
  - SPEC-428 Nr. 6, nach „Ausgenommen ist das Ergänzen festgehaltener Stände (SPEC-675 Nr. 3 b)).“: „Auch die Epoche
    nach SPEC-655 Nr. 2 b) erhöht die Angabe je `restoreId` einmal.“
  - DPOL-E2E-018, Ablauf: „; Restore mit Angabe, Abbruch nach SPEC-428 Nr. 3 d) und vor f), Wiederholung; danach Sperre
    freigegeben, frische Aussage, offener Zugriff und erneute Initialisierung mit derselben Angabe“. Erwartung: „; die
    Wiederholung erhöht die Epoche einmal; die erneute lässt Epoche, Aussage und Zugriff unverändert. Gegenprobe, rot:
    Jede Initialisierung mit Angabe erhöht die Epoche“. Bauender Slice: `slice-540`.
- **E-2** — `PRV-CT-105` (f), statt des Vorschlags: „erst ohne Angabe, dann mit dem Nachweis und derselben Angabe vor
  der Freigabe der Restore-Sperre erneut initialisiert, die Zuordnungen erst danach übergeben, nennt er D5, und der
  Entzug wartet“.
- **E-3** — Frage an den Nutzer, Ende des Absatzes „Vorschlag“: „Auch dann gilt für die Zeit bis zum erneuten
  Entfernen, was unten zum Audit steht; der Betreiber prüft das Audit deshalb vorher. In Mandanten, die seit der
  Wiederherstellung neu angelegt wurden, hält das System nach diesem Start neue Berechtigungen zurück, bis jemand sie
  freigibt. Ist die Bibliothek für externe Zugriffsentscheidungen eingebunden, lehnt es dort bis zur Freigabe auch jede
  solche Anfrage ab.“
- **E-4** — `betrieb-restore.md`, nach „… kann ein Entzug schon fälschlich als bestätigt gelten“: „; das Nachliefern
  öffnet ihn nicht wieder. Prüfen Sie solche Entzüge im Ziel“.
- **E-5** — steht im Antworttext unten.

## Antworten auf die vier Fragen

1. **Unschädlich?** Nach E-1 ja, mit den genannten Folgen für neue Mandanten.

   | Gegenstand | Bei erneutem Übergeben | Beleg |
   |---|---|---|
   | Schritte nach SPEC-428 Nr. 3 d): Öffnungen, Anforderungen, Läufe, Bindungen, Zustimmungen, `confirmedAt` | kein zweites Mal | SPEC-428 Nr. 6 |
   | Kampagnen | kein zweites Mal; in neuen Mandanten gar nicht | SPEC-312 Nr. 8 b), SPEC-428 Nr. 6 |
   | `iam` | Zeile bleibt, auch freigegeben | SPEC-988 Nr. 2 |
   | Zeitgesteuerte Übergänge | Frist zählt ab dem im Audit erfassten Abschluss, beginnt nicht neu | SPEC-226 Nr. 6 |
   | Prüfpunkt | allein ein ausstehender oder gelöschter entsteht erneut | SPEC-222 Nr. 5 |
   | Neue Mandanten | einmal alle Sperren, auch die externer Freigaben | SPEC-428 Nr. 6, SPEC-655 Nr. 3 d) |
   | Epoche | **erhöht sich jedes Mal** | E-1 |

2. **Nachweise vor der Übergabe?** Ja. Entzüge laufen trotz Restore-Sperre; gehemmt sind sie vorher durch die
   ausstehende Übergabe (SPEC-680 Nr. 2, SPEC-357 Nr. 5). Ein nachgelieferter Nachweis beendet das Warten auch ohne
   Angabe, außer bei unbestimmtem Kennzeichen. Er hält ohne Angabe aber keinen weiteren Stand fest.
3. **Vorschlag vorzuziehen?** Ja. Open PAM sollte nicht abweichen: SPEC-428 Nr. 6 verpflichtet den Betreiber zum
   Entfernen, und die Annahme der Bedrohung in
   [ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) beruht darauf. Technisch
   hindert ihn nichts. Bis ein ausstehender Prüfpunkt nachgeholt ist, bleibt die Angabe zu Recht stehen.
4. **Folge-ADR?** Nein. [ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md) sieht die erneute Initialisierung
   mit derselben Angabe vor. [ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md)
   nimmt die Bedrohung an, „solange der Betreiber die Restore-Angabe übergibt“, mit derselben Bedingung zum Entfernen.
   Auch E-1 braucht keine: [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md)
   verlangt die Erhöhung mit der Angabe eines Restores, nicht bei jedem Start. Das Stehenlassen bis zur Freigabe
   bräuchte eine.

## Geprüfter Antworttext für Open PAM (nach der Freigabe)

> Nein, beide Bedingungen zu verlangen, ist nicht gewollt. Der Betreiber entfernt die Restore-Angabe, sobald jede
> Instanz `READY` ist und kein Prüfpunkt aussteht. Auf die Freigabe der Restore-Sperre wartet er nicht.
>
> Fehlte beim Restore ein Nachweis, übergibt er dieselbe Angabe unverändert noch einmal, auch nach Starts ohne sie. Das
> ergänzt die festgehaltenen Stände, solange die Restore-Sperre des Mandanten und eurer Fachdomäne nicht freigegeben
> ist. Danach entfernt er sie wieder.
>
> Ein Nachweis, der allein das Warten einer Bindung beendet, wirkt auch ohne die Angabe. Ausnahme: Ist das Kennzeichen
> unbestimmt, endet das Warten erst mit einer neu vorgelegten und freigegebenen Fassung.
>
> Wichtig ist die Reihenfolge: Vergleicht die festgehaltenen Stände im Logeintrag mit eurer Aufzeichnung, bevor der
> Betreiber die Zuordnungen wieder übergibt. Entzüge laufen trotz Sperre und könnten sonst zu früh als bestätigt
> gelten; das Nachliefern öffnet sie nicht wieder. Der Bericht zeigt einen fehlenden Stand nicht.
>
> Bitte haltet die Angabe nicht bis zur Freigabe. Jeder Start mit ihr setzt in seither angelegten Mandanten einmal die
> Sperren und signiert einen gelöschten Prüfpunkt des Restores erneut. Wir stellen das in SPEC-428 Nr. 6 klar.

## Negativbefunde

- Der Widerspruch, den Open PAM vermutet, besteht nicht: SPEC-675 Nr. 3 b) verlangt keine ununterbrochene Übergabe.
- „die Angabe des letzten Restores unverändert“ ist nötig und richtig: SPEC-222 Nr. 5 (g) verlangt für das Nachholen
  dieselben Werte, und eine ältere `restoreId` ersetzte die Wiederanlaufsperre (SPEC-988 Nr. 2).
- Merkmal des Brokers: Mit gebundenem Adapter besteht es ohnehin, ohne Adapter legt die Angabe keines an.
- Decken-Regel eingehalten: Kein Wortlaut für die Spezifikation nennt ADR oder Slice.
- Lastenheft nicht berührt; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j)
  sagt nicht, wie lange die Angabe übergeben wird.
- Die Prüfung der Audit-Kette vor dem erneuten Start zeigt einen gelöschten Prüfpunkt (`CHECKPOINT_NEWEST_MISSING`).

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

## Finding-Klassen

Restore-Schritt ohne Bindung an `restoreId` · Prüffall ohne nötige Vorbedingung · Entscheidungsfrage unvollständig ·
Restwirkung nicht genannt · Ausnahme fehlt in der Auskunft. Zu E-1 vollständig gesucht: jede Fundstelle von
`RestoreNotice` außerhalb der Historie, Tabellenzeilen teils nur am Anfang gelesen. Außerhalb von SPEC-428 Nr. 3 d)
wirkt neben der Epoche allein der Zeitpunkt für Assertions eines Proxys erneut (SPEC-553, `restoredAt` der letzten
Initialisierung mit Angabe): Vorher ausgestellte, kurzlebige Assertions werden abgewiesen. Auch die Bestätigung nach
SPEC-557 Nr. 4 läuft erneut und endet mit dem Abgleich vor `READY`. Beides ist hinnehmbar.

## Verdikt

**Vorschlag A ist richtig, aber noch nicht übernahmereif.** E-1 und E-2 vor der Übernahme beheben, E-3 vor der Vorlage
an den Nutzer. E-4 und E-5 sind mit dem Wortlaut oben erledigt.

## Nachschau — 2026-12-24

**Gegenstand:** die Abweichungen vom Bericht in `haupt/restore-angabe-ende.md` (ausstehende Erhöhung der Epoche).
Aus Text hergeleitet, kein Test gefahren.

E-1 bis E-5 sind behoben. Das Festhalten in SPEC-428 Nr. 3 d) ist besser als der Wortlaut dieses Berichts: Es deckt
auch den Folgestart ohne Angabe.

| Fall | Ergebnis |
|---|---|
| Abbruch vor oder in der Transaktion der Sperre | weder Sperre noch Vermerk; die Wiederholung mit Angabe setzt beide |
| Abbruch zwischen d) und f) | Vermerk und Sperre bestehen, bis dahin gilt `DENY`; der nächste Start erhöht, mit und ohne Angabe |
| Abbruch in f) | Erhöhung und Löschen gelingen zusammen oder gar nicht |
| Abbruch nach f), vor dem Eintrag in der Ablage | keine zweite Erhöhung; bis zum bestätigten Eintrag gilt `DENY` (SPEC-655 Nr. 1) |
| Zwei Instanzen zugleich | eine erhöht; danach fehlt der Vermerk, und die Ablage liegt nicht über der Datenhaltung (SPEC-428 Nr. 5) |
| Neuer Mandant | Sperre ohne Vermerk, Epoche unverändert |
| Zweiter Restore, Vermerk des ersten steht noch aus | eine Erhöhung genügt für beide, weil sie über beiden Ständen liegt |
| Ohne `blf-decision` | nichts entsteht; das Modul verlangt die Ablage, daher läuft f) mit ihm immer |

`DPOL-E2E-018` hat einen eindeutigen Ausgang. Den verlorenen Vermerk zeigt der Lauf ohne Angabe.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| E-6 | LOW | Der Halbsatz macht den Rest des Satzes in SPEC-428 Nr. 3 d) falsch lesbar: „…, mit `blf-provisioning` je Fachdomäne außer `iam` die Restore-Sperre“ bezieht sich dann auf „hält … fest“ statt auf „setzt“. | SPEC-428 Nr. 3 d) | Entwurf · Abschnitt 3 | nein | Einschub trennt Verb und Objekt |

**Wortlaut zu E-6:** Den bestehenden Satz unverändert lassen und nach „(SPEC-680 Nr. 4).“ anfügen: „Für die Mandanten
des wiederhergestellten Bestands hält `blf-decision` mit der Sperre zugleich die Erhöhung der Epoche als ausstehend
fest (SPEC-655 Nr. 2 b)).“

**Verdikt:** Nichts blockiert mehr. Mit E-6 kann der Entwurf dem Nutzer vorgelegt werden.
