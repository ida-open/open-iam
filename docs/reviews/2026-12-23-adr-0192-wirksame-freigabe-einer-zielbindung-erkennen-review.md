# Review-Report: ADR-0192, wirksame Freigabe einer Zielbindung erkennen — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0192](../plan/adr/0192-wirksame-freigabe-einer-zielbindung-erkennen.md) in `feadcffc4` auf dem
Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation, Lastenheft und Pläne desselben Stands.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i), j)
- SPEC-443 Nr. 5; SPEC-675 Nr. 2 c), Nr. 3, Nr. 5 und Nr. 7; SPEC-679 Nr. 3; SPEC-682
- slice-541, slice-656, slice-659, slice-663 und slice-666 sowie die Reihenfolge in Welle 016
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, blockiert | Zwei der neuen Zusagen haben keine Prüfform. Der Entwurf sagt zu, dass `proposedBy` und `approvedBy` der geltenden Fassung auch das Entfallen einer vorgelegten Fassung und die Ablösung überstehen. `PRV-CT-159` prüft die Personen allein nach `blockBinding`, Versionssperre und `retireBinding`; bei der entfallenden Fassung w und bei der Vorgängerin prüft er nur `approvedVersion`. Eine Umsetzung, die beim Verwerfen von w oder beim Übergang nach `RETIRED` durch Ablösung `approvedBy` leert, bleibt grün | Regel „Zusage ohne Prüfform“ (seit slice-382); SPEC-682 | Entwurf zu SPEC-675 Nr. 5 a) und `PRV-CT-159` | ja, am Text | Zusage ohne Prüfform |
| F-2 | LOW | Die Begründung zu `releaseRemoval` ist zu knapp. „Eine Aussage fehlt nur für eine Freigabe, die nicht mehr wirkt“ gilt nicht, solange der Aufruf noch läuft: Dann ist `removalRelease` ebenfalls leer, und die Freigabe kann noch entstehen. Am Ergebnis ändert das nichts (Antwort 4) | SPEC-675 Nr. 2 c) (1), (5) | „Dieselbe Frage bei anderen Operationen“ | ja, am Text | Genauigkeit |
| F-3 | INFO | slice-656 nennt weder das Feld noch den Fall, und seine Datei-Tabelle führt keine Änderung an Schema und Freigabe. `approvedVersion` entsteht aber in `approveBinding` und steht in `blf_prov_binding` | Pläne | slice-656 §3, slice-659 | ja | Schnitt |

## Wortlaut

**Zu F-1.** In `PRV-CT-159` im Teil „Neue Fassung“ nach „ohne sie v, `proposed` leer,“ einfügen:

> `proposedBy` und `approvedBy` die der Freigabe von v,

Damit das eine eigene Aussage ist, legt in diesem Lauf eine dritte Person w vor. Der Lauf mit wirksamer Freigabe behält
dieselben Personen. Im selben Fall nach „Vorlage mit dem Inhalt der geltenden: v, `proposed` leer“ und im Teil
„Ablösung“ nach „Vorgängerin in `RETIRED` mit ihrem bisherigen“ jeweils anfügen:

> , `proposedBy` und `approvedBy` unverändert

Dazu zwei rote Mutationen, beide rot in `PRV-CT-159`: „Entfallen der vorgelegten Fassung leert oder ersetzt die
Freigabepersonen der geltenden“ und „Ablösung leert `approvedBy` der Vorgängerin“.

**Zu F-2.** Statt „Bei `releaseRemoval` fehlt eine Aussage nur für eine Freigabe, die nicht mehr wirkt; sie bleibt
deshalb ein akzeptiertes Negativ, …“:

> Bei `releaseRemoval` zeigt `removalRelease` jede geltende Freigabe. Ist es leer, gilt keine; ob eine frühere schon
> beendet oder verbraucht ist oder ein noch laufender Aufruf sie erst erteilt, sagt es nicht. Ein laufender Aufruf wirkt
> nicht mehr, sobald sich die lebenden Bedarfe geändert haben. Das bleibt ein akzeptiertes Negativ, …

## Antworten

**1. Eindeutigkeit.** Ja, in jedem gefragten Ablauf. Tragend ist, dass alle Stände einer Bindung aus einem Zähler kommen
und nie doppelt vergeben werden.

| Ablauf | Ergebnis |
|---|---|
| Neue Fassung w neben `ACTIVE`, Freigabe wirkt, danach Sperre | w |
| dieselbe, Sperre zuerst | früherer Wert, `proposed` leer; die Freigabe von w ist `OBJECT_VERSION_CONFLICT` |
| Erste Vorlage v, Sperre vor der Freigabe | leer; die Sperre erhöht den Stand, v ist nicht mehr freigebbar |
| Erneute Vorlage nach Freigabe und Sperre | v bleibt, obwohl `approvedBy` leer ist |
| Ablösung | Der Aufruf nennt die Nachfolgerin, dort steht der Wert; die Vorgängerin behält ihren |
| Stilllegung | bleibt lesbar, auch in `RETIRED` |
| Versionssperre beim Start | trifft allein `ACTIVE`; Wert bleibt, eine daneben vorgelegte Fassung entfällt |
| Kennzeichen nach Restore, Fassung gleichen Inhalts | eigener Stand, deshalb trotz gleichen Inhalts unterscheidbar |
| `iam` | leer, und `READ` ist dort ohnehin verweigert |

**2. „Leer oder kleiner“ und Lesestand.** Beides stimmt. Eine noch nicht festgeschriebene Freigabe zeigt sich als
früherer Wert mit offener Vorlage v, also als „kann noch wirken“. Ist v nicht mehr vorgelegt, scheitert jeder noch
laufende Aufruf am erwarteten Stand. Alle drei Werte stehen an derselben Bindung, und der Entwurf verlangt ausdrücklich
einen Stand; der Teil „Gleichzeitig“ des Falls und eine Mutation prüfen es. Bei einer Vorlage, die ohnehin abgewiesen
würde, ist „kann noch wirken“ vorsichtig, nicht falsch.

**3. Restore.** Ja, `approvedVersion` kann danach fälschlich gleich v sein: Sicherung vor der Vorlage v, Restore, eine
andere Vorlage erhält wieder v und wird freigegeben. Das setzt voraus, dass die Fachdomäne den offenen Aufruf außerhalb
der zurückgesetzten Datenhaltung führt. ADR und Entwurf nennen die Grenze und die Pflicht des Aufrufers; das genügt. Die
Antwort an Open PAM sollte sie nennen, auch für einen Restore ohne Angabe an die Bibliothek.

**4. `releaseRemoval`.** Harmlos; vor dem ersten Signaturstand ist keine Lösung nötig.

- Eine geltende Freigabe ist sichtbar. Ist sie verbraucht, ist das Löschen bestätigt; hat ihr Auftrag noch nicht
  geendet, steht er in `openOrders`.
- Ist sie durch einen neuen Bedarf oder eine Entscheidung beendet, wirkt sie nicht mehr. Wer dann nicht wiederholen
  darf, muss nichts tun.
- Offen bleibt allein ein noch laufender Aufruf. Er scheitert, sobald sich die lebenden Bedarfe geändert haben. `KEEP`
  schützt davor nicht: Ein später festgeschriebenes `RELEASE` mit denselben Bedarfen ersetzt es.
- Ein Feld oder eine Leseoperation lässt sich später ergänzen; kein Connector setzt diese Verträge um. Der Trigger der
  ADR deckt das ab.

**5. Umfang und Slice.** Schlank genug: ein Feld, ein gespeicherter Wert, ein Fall. Das Feld gehört in
slice-656, der `BindingView` anlegt und nach slice-663 läuft, sodass neue Fassung und Kennzeichen dort
schon bestehen. slice-656 braucht dazu die Spalte in `blf_prov_binding`, das Setzen in `approveBinding`
und `PRV-CT-159` ohne Ablösung und Stilllegung; diese beiden Teilfälle trägt slice-659. Den Wert schon
in slice-541 zu speichern ist nicht nötig, weil vor dem letzten Teil nichts veröffentlicht wird. „Ab
dem ersten Schema“ in den Konsequenzen meint dann das erste veröffentlichte.

## Negativbefunde

- **Lastenheft:** kein Widerspruch. Rechte, Vier-Augen-Regel und Wirkung der Freigabe bleiben; eine Änderung ist nicht
  nötig.
- **Decken-Regel:** Der Entwurf der Spezifikation nennt weder ADR noch Slice noch Welle.
- **Accepted-ADRs:** keine wird geändert; die drei genannten werden ergänzt.
- **Wiederholung:** Die Aussage, dass eine Wiederholung mit derselben `commandId` klärt, aber auch freigeben kann, folgt
  aus SPEC-443 Nr. 5.
- **Einfügestellen:** Alle Ankersätze stehen im geprüften Stand; `PRV-CT-159` ist nirgends sonst vergeben.
- **Alternativen:** fünf verworfene, jede mit tragfähigem Nachteil.

## Verdikt

**Übernehmbar mit F-1.** Die Entscheidung trägt, ein falsches Ergebnis ist in keinem Ablauf ohne Restore gefunden. F-1
ist eine Ergänzung am Vertragsfall mit fertigem Wortlaut; eine weitere Runde braucht es dafür nicht. F-2 und F-3
blockieren nicht.

## Gegenlesen der Übernahme

**Gegenstand:** Übernahme in `939c0f7c3`, gelesen gegen den Entwurf in `2b441d878`. Verglichen sind alle Sätze des
Entwurfs mit der Spezifikation, maschinell und danach von Hand; ausgeführt ist nichts.

**Ergebnis:** vollständig und wortgleich übernommen, kein Befund.

- **F-1:** eingearbeitet. `PRV-CT-159` prüft `proposedBy` und `approvedBy` der geltenden Fassung jetzt auch beim
  Entfallen von w, mit einer dritten Person als Vorlegender, bei der Vorlage mit dem Inhalt der geltenden und an der
  abgelösten Vorgängerin. Beide roten Mutationen stehen in der ADR.
- **F-2:** eingearbeitet; der Text zu `releaseRemoval` nennt den noch laufenden Aufruf.
- **Grenze nach einem Restore:** in ADR und SPEC-675 Nr. 5 f) schärfer als im geprüften Entwurf und richtig. Sie gilt
  mit und ohne `RestoreNotice` und allein für einen Vergleich, den der Aufrufer außerhalb der zurückgesetzten
  Datenhaltung führt.
- **SPEC-675 Nr. 5 a) und f):** Beide Einschübe stehen an der vorgesehenen Stelle und widersprechen den Sätzen davor und
  danach nicht. Das Leeren von `approvedBy` beim erneuten Vorlegen bleibt davon unberührt.
- **SPEC-679 Nr. 3:** Der Satz liest sich mit dem Einschub richtig; die übrigen Angaben zu `blf_prov_binding` bleiben.
- **Rückverfolgbarkeit:** Die Zeile zu
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) reicht bis `PRV-CT-159`. Die
  Historie nennt Inhalt, Grenze und alle drei Stellen, ohne ADR oder Slice. Der ADR-Index steht auf `Accepted`.
- **Bekannt, kein Befund:** Die Fitness Function der ADR nennt `make contract-test`; maßgeblich ist `make test` nach
  SPEC-682.
