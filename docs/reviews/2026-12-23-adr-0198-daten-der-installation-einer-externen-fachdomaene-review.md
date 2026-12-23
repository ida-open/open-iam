# Review-Report: ADR-0198, Daten der Installation einer externen Fachdomäne — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0198](../plan/adr/0198-daten-der-installation-einer-externen-fachdomaene.md) in `06c1eee37` auf dem
Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Zweigs.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), i), j);
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), b);
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)
- SPEC-428 Nr. 1; SPEC-675 Nr. 3, 5 und 7; SPEC-677 Nr. 2, 6 und 9; SPEC-678 Nr. 1; SPEC-679 Nr. 1 bis 3; SPEC-680;
  SPEC-682
- [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md),
  [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) am Entwurf zu `TargetBinding`;
  [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) und
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) allein nach Fundstellen zu `TargetBinding` und
  `connectorVersion`
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

**Umfang:** Während des Laufs teilte der Auftraggeber mit, dass Open PAM geantwortet hat und Teil A Nr. 2 bis 4
überarbeitet wird. Teil B und die Fragen zum Lastenheft sind vollständig geprüft, Teil A allein in den Grundzügen. Er
braucht nach der Überarbeitung eine Nachschau.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | „Nutzen, solange `ACTIVE`“ reicht nach einem Restore nicht. Ablauf: Die Fachdomäne sperrt die Bindung, legt sie still oder gibt einen Teil auf; danach stellt der Betreiber mit Angabe eine ältere Sicherung wieder her. Die Bindung ist wieder `ACTIVE`, mit dem aufgegebenen Teil. Das Kennzeichen nach einem Restore gilt für sie nicht, `findings` ist leer. Nach der Regel richtet Open PAM dort wieder Zugang ein. Geprüft ist allein die Sicherung von vor der Freigabe | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j): Die wiederhergestellte Datenhaltung allein beweist keine Freigabe; SPEC-680 | Teil B Nr. 4; Geprüfte Abläufe; Entwurf zu SPEC-675 Nr. 3 | ja, am Text | Restore stellt eine entzogene Freigabe wieder her |
| F-2 | MEDIUM, Teil A | Der Operator erfährt in den Fragen nicht, dass eine Sperre und schon der Ausfall der Quelle auch Entzüge und Schutzmaßnahmen anhält. Er nähme an, ohne die wichtigste Folge zu kennen: Eine gekündigte Person behält ihren Zugang, bis die Quelle wieder lesbar ist oder jemand am Ziel eingreift. Das steht allein in Teil A Nr. 4 und den Konsequenzen | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | Fragen an den Operator | ja, am Text | Frage unvollständig |
| F-3 | LOW, Teil A | Zwei Mutationen treffen nicht. In `PRV-CT-181` bildet der Fake-Connector die Sperre selbst nach; „Sperre steht je Mandant“ und „steht in der Datenhaltung“ ändern dann den Test und keinen geprüften Code | SPEC-682 | Rote Mutationen, `PRV-CT-181` | ja, am Text | Mutation trifft das Testdouble |
| F-4 | LOW, Teil A | „greift er nicht auf das Ziel zu“ widerspricht der Pflicht, einen gefüllten Entwurf nach einem Halt zu verwerfen. „jedem weiteren schreibenden Zielaufruf“ lässt offen, ob vor dem ersten Commit nach dem Füllen erneut gefragt wird | SPEC-678 Nr. 1 | Entwurf zu SPEC-678 Nr. 1 | ja, am Text | Regel ohne Ausnahme für Aufräumen |
| F-5 | LOW | `Schärft:` nennt SPEC-675 Nr. 5 b) und f); der Entwurf ändert auch Nr. 5 a). Denselben Absatz ergänzt [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md), an anderer Stelle und ohne Widerspruch | Baseline `v7.0.0` · `regelwerk/modul-04-adrs.md` | Kopf | ja, am Text | Kopf nennt nicht alle Stellen |
| F-6 | LOW | Zwei Grenzen fehlen. (a) Beim Wechsel zwischen Bindung mit und ohne Klassen ist der Bereich zwischen Stilllegung und neuer Freigabe frei; ein anderer Mandant kann ihn belegen, und die zweite Freigabe scheitert dann mit `BINDING_OVERLAP`. (b) Eine Bindung ohne Klassen braucht keinen Nachweis und keine Umsetzung: Zwei Personen eines Mandanten können jeden benennbaren Bereich belegen und damit eine spätere Übergabe an `iam` sperren. Der Betreiber sieht es im Logeintrag und im Bericht | SPEC-675 Nr. 3 d), e) und Nr. 7 | Akzeptierte Grenzen; Entwurf zu SPEC-675 Nr. 7 a) | ja, am Text | Grenze nicht benannt |

## Wortlaut

**W-1 (F-1).** SPEC-675 Nr. 3, im Absatz „Bindung ohne Klassen“, statt „Die Fachdomäne nutzt den Bereich allein, solange
`binding` sie in `ACTIVE` zeigt, und beendet“:

> Die Fachdomäne nutzt den Bereich allein, solange `binding` sie in `ACTIVE` zeigt. Enthält `extensionHold.reasons`
> dabei `RESTORE` (SPEC-680), stellt sie dort keinen Zugang her und erweitert keinen; einen Entzug darf sie ausführen.
> Bevor sie die Restore-Sperre freigibt, prüft sie, ob die Bindung und jeder ihrer Teile noch gelten, und legt eine
> nicht mehr geltende still oder gibt den Teil mit einer neuen Fassung auf. Sie beendet

Teil B Nr. 4, erster Satz:

> Die Fachdomäne nutzt den Bereich nur, solange ihre Bindung `ACTIVE` ist. Nach einem Restore mit Angabe richtet sie
> dort erst wieder Zugang ein, wenn sie die Bindung geprüft und die Restore-Sperre freigegeben hat.

Geprüfte Abläufe, neue Zeile:

> Restore auf eine Sicherung von vor einer Sperre, einer Stilllegung oder der Aufgabe eines Teils | Die Bindung ist
> wieder `ACTIVE`. Bis zur Freigabe der Restore-Sperre laufen allein Entzüge; vorher prüft Open PAM, ob sie noch gilt

`PRV-CT-180`, neuer Teil:

> Sicherung von vor der Stilllegung, Restore mit Angabe: `binding` zeigt `ACTIVE` und `reasons` `RESTORE`; die
> Stilllegung gelingt unter der Restore-Sperre, und der Bereich ist danach frei. Ohne Stilllegung ist `reasons` nach der
> Freigabe der Restore-Sperre leer.

Mutation: „`reasons` nennt `RESTORE` an einer Bindung ohne Klassen nicht“, rot in `PRV-CT-180`.

**W-2 (F-2).** Frage 1, nach dem ersten Satz, solange Teil A so bleibt:

> Folge: Solange ein Adapter gesperrt oder die Quelle des Betreibers nicht lesbar ist, ändert dieser Adapter nichts am
> Ziel. Auch entzogene Zugänge bleiben dort bestehen, bis die Sperre endet oder jemand am Ziel eingreift.

Mit befristetem Weiterlaufen einschränkender Aufträge gehört stattdessen die Frist in die Frage und der Satz, dass ein
Adapter in dieser Zeit trotz einer noch unbekannten Sperre schreiben kann.

**W-3 (F-3).** Beide Mutationen gehören zu dem Fall, der die Prüfung der Sperre selbst fährt: Sitzungen zweier Mandanten
nach einer Sperre, beide halten. Dass die Quelle außerhalb der Datenhaltung steht, ist eine Betreiberpflicht nach
SPEC-202 Nr. 6 und braucht keine Mutation.

**W-4 (F-4).** Wer die Sperre prüft, tut es „vor jedem schreibenden Zielaufruf, vor `beforeWrite`“, und „greift nicht
auf das Ziel zu, außer um einen eigenen, nicht übernommenen Entwurf zu verwerfen“.

**W-5 (F-5).** `Schärft:` „SPEC-675 Nr. 3, Nr. 5 a), b), f) und Nr. 7 a)“.

**W-6 (F-6).** Akzeptierte Grenzen, dazu:

> - Beim Wechsel zwischen einer Bindung mit und einer ohne Klassen ist der Bereich kurz frei. Belegt ihn inzwischen ein
>   anderer, scheitert die neue Freigabe mit `BINDING_OVERLAP`.
> - Zwei Personen eines Mandanten können einen Bereich ohne Nachweis belegen und so eine andere Freigabe oder ein Ziel
>   von `iam` aufhalten. Der Betreiber sieht das im Logeintrag und im Bericht der Initialisierung.

## Antworten

**1. Lastenheft.** Ja, es schließt Tabellen ohne Mandant für ein externes Modul aus. Alle drei Listen sind abschließend
formuliert, und eine Zeile ohne Mandant ist nur erlaubt, wo der letzte Satz von
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b) sie nennt. Das Verzeichnis
der Bereiche nennt er. Die Bindung ohne Klassen trägt
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c): Abgegrenzt sein müssen
Verwaltungsbereiche „auch über Zielbindungen, Mandanten und Fachdomänen hinweg“; einen Connector verlangt der Satz
nicht. Eine Änderung des Lastenhefts ist nicht nötig, und Alternative B ist zu Recht getrennt gehalten.

**2. `CONNECTOR_CONFIGURATION_INVALID`.** Am Anfang eines Aufrufs stimmt die Zusage: kein Versuch, `RETRYABLE`, nie
`QUARANTINED`, keine Situationssperre, Meldung einmal. Mitten in `apply` ist der Code richtig ausgeschlossen, denn er
sagt zu, dass nichts gesendet wurde. `STOPPED` „wegen einer eigenen Sperre“ kennt SPEC-678 schon. `inSync` ist falsch,
solange ein Auftrag offen ist; an einer Ressource ohne offenen Auftrag und in `findings` ist die Sperre nicht zu sehen.
Eine Schutzmaßnahme wird `PROTECTIVE_MEASURE_BLOCKED`, ein Bestandslauf endet `INCOMPLETE`.

**3. Sperre hält auch Entzüge.** Bei einer Sperre vertretbar: Ein sofortiger Entzug setzt nach
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) die technische
Ausführungsberechtigung voraus, und die fehlt dem gesperrten Adapter. Beim bloßen Ausfall der Quelle ist es eine
Abwägung, die der Operator kennen muss (F-2).

**4. Bindung ohne Klassen.**

| Thema | Ergebnis |
|---|---|
| Zwei Personen | gilt unverändert, auch für eine neue Fassung |
| Verzeichnis | ein Eintrag je Teil; „wie eine Bindung mit jeder Klasse“ schließt eine Trennung über Klassen aus |
| Ablösung | ausgeschlossen, in beide Richtungen; `scope.classes` und `classes` sind auch in einer neuen Fassung nicht änderbar. Grenze fehlt (F-6) |
| Stilllegung | sofort möglich, weil keine Ressource besteht; der eigene offene Aufruf ist als Grenze genannt |
| Restore | Lücke (F-1) |
| Löschlauf eines Mandanten | Bindung und Eintrag entfallen wie bei jeder anderen |
| Versionssperre, fehlende Umsetzung, Zuordnung | jede Stelle, die `connectorId`, `connectorVersion` oder Zuordnung bei Fachdomänen außer `iam` voraussetzt, ist ausgenommen |
| `BINDING_OVERLAP` | keine Preisgabe; den Schlüssel der anderen Bindung sieht allein der Betreiber |
| `iam` | gesperrt wird allein die Bindung von `iam`, wie bei jeder anderen Fachdomäne |
| Audit, Fehler, Metriken | keine Stelle führt `connectorId` als Pflicht |

**5. Fälle, Fragen, Text.** `PRV-CT-180` und seine Mutationen treffen, mit dem Zusatz aus W-1. Die drei Kennungen sind
frei. Zu `PRV-CT-181` siehe F-3. Die Annahme in Frage 2 ist nach der Antwort von Open PAM anzupassen.

**Text für Open PAM, Teil B:**

> Einen Bereich ohne BLF-Anteil legt ihr als Zielbindung ohne Klassen vor; eine zweite Person gibt sie frei. Nutzt ihn
> nur, solange sie `ACTIVE` ist. Nach einem Restore mit Angabe richtet dort erst wieder Zugang ein, wenn ihr die Bindung
> geprüft und die Restore-Sperre freigegeben habt; Entzüge dürfen vorher laufen. Beendet eigene Zugriffe, bevor ihr die
> Bindung stilllegt oder einen Teil aufgebt.

Zu Teil A gehört in den Text, was bisher fehlt: Die Quelle liegt außerhalb der Datenhaltung der Installation, gefragt
wird vor dem Zugriff auf Zugangsdaten, und nach einem gesendeten Schreibaufruf ist das Ergebnis `STOPPED` oder
`UNKNOWN`, nicht der Code.

## Hinweise für die Überarbeitung von Teil A

Keine Befunde, sondern was der heutige Vertrag für die Antwort von Open PAM hergibt:

- **Befristetes Weiterlaufen:** Weder `TargetSession` noch `WriteOperation` sagt, ob ein Auftrag einschränkt. Ein
  vorgeschalteter Connector kann es nicht sicher erkennen, bei `UPDATE` hängt es am bisherigen Wert. `read` sieht den
  Zweck gar nicht. Die Unterscheidung kann allein die Bibliothek treffen, oder der Vertrag nennt sie.
- **Kennung der Sperre im Audit:** `reasonCode` stammt aus einer festen Liste des Deskriptors und kann keine Kennung
  tragen. Es braucht ein eigenes Feld mit festgelegter Form, damit kein Freitext ins Audit gelangt.
- **Vorgeschalteter Connector:** Er gibt den Deskriptor des Adapters unverändert weiter, sonst entsteht eine
  Versionssperre. Er sieht die einzelnen schreibenden Zielaufrufe allein über `WriteGuard`; dort kann er `STOP`
  antworten. Ob der gesperrte Adapter sich daran hält, erzwingt das nicht.
- **Quelle beim Start nicht lesbar, Adapter nicht eingebunden:** Das ergibt `PORT_NOT_CONFIGURED`. Die Aufträge warten
  ohne Versuch, laufen aber erst nach einem Neustart wieder an.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel im Entwurf der Spezifikation | geprüft, ohne Befund |
| Accepted-ADRs | keine wird geändert |
| Widerspruch zu [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) an `TargetBinding` | geprüft, ohne Befund; ohne Klassen ist auch `unprovenOperations` leer |
| [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md), [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) an `TargetBinding` | an den Fundstellen ohne Befund, nicht vollständig gelesen |
| Alternativen | sechs neben der gewählten, mit tragfähigen Gründen |
| Zeitpunkt der Typänderung | vor dem ersten Signaturstand, richtig |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 0 |

## Verdikt

**Vorlagereif: nein.** Teil B ist richtig entschieden und mit W-1, W-5 und W-6 im Wortlaut vorlagereif, ohne weitere
Nachschau; blockierend ist dort allein F-1. Teil A wartet auf die Überarbeitung nach der Antwort von Open PAM; F-2 bis
F-4 sind dort zu berücksichtigen, und er braucht eine Nachschau.
