# Review-Report: Offener Aufruf ohne Lease — 2026-12-24

**Review-Art:** Design — Spec-Entwurf und Bewertung, gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** Entwurf „Entwurf steht noch im Ziel, und die Lease ist verloren“ mit Patch zu SPEC-119 Nr. 3, SPEC-677
Nr. 3 und Nr. 9 a), `PRV-CT-05`, Historie-Zeile und Nutzerfrage, gelesen gegen `main` `5e6db6d8c` mit dem Patch zu
`PTC-CT-17` (Recht nach dem Füllen entzogen).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) und
„Boundary (Entzug nach unbekanntem Ausgang)“, SPEC-119 Nr. 3, SPEC-675 Nr. 7, SPEC-677 Nr. 1, 3, 4, 5, 7 und 9,
SPEC-678 Nr. 1, SPEC-679 Nr. 1 und 4, [ADR-0183](../plan/adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
[ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md),
[slice-678](../plan/planning/open/slice-678-ausgang-und-grund-eines-zielaufrufs.md),
[slice-716](../plan/planning/open/slice-716-zeitgrenze-und-lease-je-zielaufruf.md), `AGENTS.md` §3.

**Belege:** Beide Patches lassen sich auf `5e6db6d8c` anwenden. Mit ihnen, den Wortlauten zu N-1 bis N-5 und diesem
Bericht meldet d-check allein eine zu lange Zeile in SPEC-119 Nr. 3; sie kam vom Umbruch in der Prüfkopie, der
Wortlaut ist beim Einsetzen neu umzubrechen. Kein Test gefahren, keine Mutation erprobt; die Wettläufe sind am Text
gelesen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Die erste „akzeptierte Grenze“ widerspricht dem Lastenheft. Ein Entzug, der vor der Rückkehr `VERIFIED` wurde, bleibt es, auch nachdem die Bibliothek den offenen Aufruf kennt. Verlangt ist: Er gilt nicht als verifiziert und wird, wenn nötig, wiederholt. Szenario: Worker 1 füllt „a hinzufügen“, Worker 2 übernimmt, der Entzug von a liest „fehlt“ und ist sofort `VERIFIED`. Worker 1 meldet `UNKNOWN`, danach übernimmt ein Fremder den Entwurf, a hat Zugang. a ist nicht mehr „zu entfernen“, sondern eine Abweichung; antwortet der `DriftHandler` `REPORT_ONLY`, bleibt der Zugang. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) | Entwurf Abschnitt 2, „Akzeptierte Grenzen“; SPEC-677 Nr. 9 a) | ja, im Test | Ausnahme hebt Zusage auf |
| N-2 | MEDIUM | Der Logeintrag, der beide Grenzen tragen soll, entsteht nur nach einer Übernahme. Szenario 1: Das Quellobjekt wird während des Füllens gelöscht, der Auftrag ist ohne Übernahme `DISCARDED`, die Ressource wird nicht mehr geführt: weder Eintrag noch Log. Szenario 2: Das Speichern scheitert, auch mit gültiger Lease; ohne `PROCEED` gibt es keinen früheren Eintrag, und niemand erfährt es. „Mit gültiger Lease besteht die Lücke nicht“ stimmt dann nicht. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | SPEC-119 Nr. 3 · „nachdem ein anderer den Auftrag übernommen hat“ | ja, im Test | Schutzwirkung fällt still aus |
| N-3 | MEDIUM | Der Wettlauf mit dem neuen Worker ist nicht entschieden: Der Text nennt keine gemeinsame Sperre für Eintrag und Bestätigung. Szenario: Worker 2 liest `calls` leer, Worker 1 speichert den Eintrag, Worker 2 schreibt `VERIFIED`. Die Prüfung nach Nr. 3 f) ist umgangen, und keine Seite bemerkt es. | SPEC-677 Nr. 3 f) | SPEC-677 Nr. 9 a) · „speichert die Bibliothek den Eintrag nach der Rückkehr“ | ja, im Test | Wettlauf ohne festgelegte Sperre |
| N-4 | MEDIUM | Für eine Bindung in `RETIRED` ist nichts gesagt. Ohne offenen Aufruf entfallen ihre Bereiche mit der Stilllegung sofort (SPEC-675 Nr. 7 f) (4)). Ein später Eintrag stünde an einer Bindung, die niemand mehr liest, während der Bereich schon vergeben sein kann. Bei einer Ablösung geht die Ressource über; dort trägt der Text. | SPEC-675 Nr. 7 | SPEC-677 Nr. 9 a) · „solange sie die Ressource führt“ | nein | Ablauf nicht abgedeckt |
| N-5 | MEDIUM | Der neue Lauf in `PRV-CT-05` sagt nicht, ob der Entzug vor oder nach der Rückkehr entsteht; nur der leichte Fall ist damit geprüft. Verwerfen ohne Übernahme, `endedAt` und das Zurückkehren des Rechts stehen allein in den Zellen für [slice-678](../plan/planning/open/slice-678-ausgang-und-grund-eines-zielaufrufs.md). Szenario: Eine Umsetzung trägt nur nach einer Übernahme ein und besteht. | SPEC-682 | SPEC-682, `PRV-CT-05` · „ein Entzug ist vor dem Ende der Frist nicht `VERIFIED`“ | ja, im Test | Zusage ohne Prüfform |
| N-6 | MEDIUM | Die Nutzerfrage legt die Grenze aus N-1 als offen vor, ohne zu sagen, dass sie dem Lastenheft widerspricht; der Satz „Das Lastenheft bleibt, wie es ist“ steht davor. Szenario: Der Nutzer sagt Ja und nimmt damit eine Ausnahme von einer Zusage an, ohne es zu wissen. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | Entwurf Abschnitt 7, „Was offen bleibt“ | nein | Restrisiko unvollständig vorgelegt |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **N-1, N-3, N-4: SPEC-677 Nr. 9 a).** Von „Dann speichert die Bibliothek“ bis „ändern sich dann nicht.“ ersetzen:

  > Dann speichert die Bibliothek den Eintrag nach der Rückkehr des `apply` unter der Sperre der Ressource, und
  > `endedAt` ist der Zeitpunkt der Rückkehr. Das tut sie auch, wenn der Worker sein Ergebnis nach SPEC-119 Nr. 3
  > (Fencing) verwirft, solange sie die Ressource führt und die Bindung nicht `RETIRED` ist; Zustand, Zähler und Codes
  > des Auftrags ändern sich dann nicht. Scheitert das Speichern, wiederholt die Instanz es, solange sie läuft. Der
  > Übergang eines Entzugs nach `VERIFIED` prüft `calls` unter derselben Sperre. **Schon bestätigter Entzug,** außer für
  > `iam`: Sollte dieses `apply` einen Inhalt hinzufügen oder erweitern, den ein inzwischen `VERIFIED` Entzug entfernt
  > oder verengt hat und den der Sollzustand weiter nicht verlangt, ist er in derselben Transaktion wieder zu entfernen
  > (Nr. 7 a)). Fehlt dafür ein offener Auftrag, legt sie einen einschränkenden zur aktuellen `desiredVersion` an; für
  > ihn gelten Nr. 3 e) und f). Aufgegebenes bleibt aufgegeben (Nr. 5).

- **N-2: SPEC-119 Nr. 3, „Verlorene Lease“.** Der Satz „Beide Einträge ändern am Auftrag nichts.“ wird ersetzt:

  > Einen Eintrag mit `SENT_POSSIBLE` schreibt sie auch ohne Übernahme, wenn ein `apply` ohne `PROCEED` mit `UNKNOWN`
  > zurückkehrt und sie den offenen Aufruf nicht sofort speichert (SPEC-677 Nr. 9 a)): weil das Speichern scheitert, die
  > Ressource nicht mehr geführt wird oder die Bindung `RETIRED` ist. Kein Logeintrag ändert am Auftrag etwas.

  Die Anleitung in [slice-716](../plan/planning/open/slice-716-zeitgrenze-und-lease-je-zielaufruf.md) beginnt heute
  allein bei einem Anstieg von `blf.provisioning.lease.lost`. Sie nennt einen Eintrag mit `SENT_POSSIBLE` ohne diesen
  Anstieg als eigenen Anlass für die Schritte 2 und 3.

- **N-5: `PRV-CT-05`.** Der Teil „Eigener Lauf: Der erste `apply` füllt allein … nicht `VERIFIED`.“ wird ersetzt:

  > **Entwurf ohne `PROCEED`,** `PTC-CT-15` bestanden: Der erste `apply` soll Mitglied a hinzufügen, füllt allein einen
  > Entwurf und kehrt nach der Übernahme ohne `PROCEED` mit `UNKNOWN` zurück: `SENT_POSSIBLE`, der Aufruf steht in
  > `calls`, `endedAt` ist die Rückkehr. Ein jüngerer Auftrag entzieht a nach der Rückkehr: vor dem Ende der Frist nicht
  > `VERIFIED`, eine Erweiterung wartet; der Entwurf wirkt vor diesem Ende: a wird erneut entzogen, danach `VERIFIED`.
  > Eigener Lauf, außer für `iam`: Der Entzug von a ist schon vor der Rückkehr `VERIFIED`: Mit ihr entsteht ein neuer
  > einschränkender Auftrag zu a, sonst ebenso. Eigener Lauf: Der Auftrag wird während des Füllens `DISCARDED`, ohne
  > Übernahme, ein anderer Bedarf hält die Ressource: Der Aufruf steht in `calls`. Eigener Lauf: Das erste Speichern
  > scheitert: Logeintrag mit `SENT_POSSIBLE`, danach steht der Aufruf in `calls`. Eigener Lauf: Die Ressource wird
  > nicht mehr geführt: allein dieser Logeintrag.

- **N-1: Historie-Zeile.** „…, wenn der Worker den Auftrag inzwischen verloren hat; der Logeintrag nennt“ wird:

  > …, wenn der Worker den Auftrag inzwischen verloren hat; ein Entzug, den er zurücknehmen kann und der schon
  > `VERIFIED` ist, wird außer für `iam` erneut geschuldet. Der Logeintrag nennt

- **N-1: Entwurf Abschnitt 2,** „Akzeptierte Grenzen“ wird ersetzt:

  > - Bis zur Rückkehr kennt die Bibliothek den Entwurf nicht und zeigt einen Entzug womöglich zu früh als bestätigt.
  >   Mit der Rückkehr schuldet sie ihn erneut. So lange schützt die Sperre im Ziel, die der Connector noch hält.
  > - Führt die Bibliothek die Ressource nicht mehr oder ist die Bindung stillgelegt, bleibt allein der Logeintrag.
  > - Für `iam` gilt die erneute Schuld nicht. Kein ausgelieferter Connector dort füllt einen Entwurf.

- **N-6: Nutzerfrage.** Die Absätze „Preis“ bis zur Frage werden ersetzt:

  > **Entzüge:** Hat das System einen Entzug schon als bestätigt gemeldet, bevor der erste Vorgang sich zurückmeldet,
  > nimmt es das zurück: Es prüft den Entzug erneut und wiederholt ihn, wenn nötig.
  >
  > **Preis:** In diesem Fall warten neue Berechtigungen, bis die für das Zielsystem belegte Frist abgelaufen ist. Gibt
  > es keine belegte Frist, warten sie, bis das auf anderem Weg geklärt ist, und auch der Entzug gilt so lange nicht als
  > bestätigt. Ausgeführt wird er sofort, soweit für das Zielsystem belegt ist, dass er sich gefahrlos wiederholen
  > lässt. Dazu kommen einige neue Testfälle.
  >
  > **Was offen bleibt:** Bis zur Rückmeldung kann ein Entzug zu früh als bestätigt erscheinen. Ist das Objekt
  > inzwischen ganz gelöscht oder die Anbindung stillgelegt, sperrt und prüft das System nichts mehr. Dann steht nur
  > eine Warnung im Log, und der Betreiber muss das Zielsystem selbst prüfen.
  >
  > Keycloak ist nicht betroffen.
  >
  > **Empfehlung:** ja. Bei Nein bliebe die Spezifikation im Widerspruch zum Lastenheft.
  >
  > Darf ich diese Klarstellung in die Spezifikation auf main übernehmen?

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Besteht die Lücke? | ja, an beiden Stellen. SPEC-678 Nr. 1 und SPEC-677 Nr. 9 a) kennen `UNKNOWN` ohne `PROCEED`; „Verlorene Lease“ nennt es `NOT_SENT`, und „Fencing“ verbietet den Eintrag |
| Fencing | bleibt wirksam. Der Eintrag ändert weder Zustand noch Zähler, gibt nichts frei und sendet nichts; er sperrt nur. Ein erneutes Schreiben des alten Workers bleibt ausgeschlossen |
| Eintrag, während der neue Worker schreibt | unschädlich: Ein schon gesendeter Aufruf bleibt, sein nächstes `beforeWrite` liefert für eine Erweiterung `STOP` |
| Eintrag nach dem Ende des Auftrags | zulässig, SPEC-677 Nr. 3 g) lässt einen offenen Aufruf an einem beendeten Auftrag zu |
| Doppelter Eintrag | unschädlich. Ein `apply` mit `PROCEED` hat seinen Eintrag schon; zwei Einträge haben je eine Frist und enden mit demselben Lesen |
| Prozess stirbt vor dem Eintrag | gedeckt, soweit das Ziel den Entwurf mit dem Ende der Verbindung verwirft (`PTC-CT-17` (e), (f)); ohne diesen Nachweis ist der Weg nicht zugelassen |
| Frist ab Rückkehr | richtig. Das Füllen endet spätestens mit ihr, und `lateEffectBound` umfasst nach SPEC-678 Nr. 1 die Zeit, in der ein stehen gebliebener Entwurf noch wirken kann. Ab der Übernahme gerechnet wäre die Frist zu kurz |
| Erfährt es der Betreiber über den Auftrag? | nicht über `code` und `reasonCode`, die bleiben. `outcomeUnknown` und die Schreibsperre zeigen es, mit N-1 auch der neue Auftrag; sonst trägt der Logeintrag (N-2) |
| ADR nötig? | nein, auch nicht mit den Wortlauten oben. [ADR-0183](../plan/adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md) entscheidet, dass ein Entzug offen bleibt, solange ein ungeklärter Aufruf ihn zurücknehmen kann, [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md) kennt `UNKNOWN` ohne `PROCEED`. Keine ADR nennt `NOT_SENT` oder die Ausnahme im Fencing |
| Löschumfang | verträglich. Der erneut geschuldete Inhalt steht wie jeder zu entfernende an der Ressource, bis der Entzug `VERIFIED` ist (SPEC-679 Nr. 4 d)) |
| Weitere Stellen | gesucht nach `SENT_POSSIBLE`, `NOT_SENT`, `calls`, `outcomeUnknown`, `lateEffectBound`, `lease.lost`; kein weiterer Widerspruch |
| Decken-Regel, Neutralität, Historie-Zeile | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausnahme hebt Zusage auf · Schutzwirkung fällt still aus · Wettlauf ohne festgelegte
Sperre · Ablauf nicht abgedeckt · Zusage ohne Prüfform · Restrisiko unvollständig vorgelegt

„Ausnahme hebt Zusage auf“, „Zusage ohne Prüfform“ und „Restrisiko unvollständig vorgelegt“ treten im Umfeld von
`PTC-CT-17` erneut auf. Der Wortlaut deckt deshalb alle Wege ab, auf denen der Eintrag spät kommt oder ausbleibt:
Übernahme, Verwerfen, gescheitertes Speichern, Ressource nicht mehr geführt, Bindung stillgelegt.

## Verdikt

**Blockiert durch N-1 und N-5.** Die Lücke besteht, der Eintrag durch den alten Worker ist der richtige Weg, und eine
ADR ist nicht nötig. Die erste Grenze ist aber nicht annehmbar, ohne das Lastenheft zu ändern. N-2 bis N-4 stehen in
denselben Absätzen und gehören in denselben Zug, N-6 vor die Vorlage an den Nutzer.

Der Wortlaut zu N-1 legt mehr fest als der Entwurf, nämlich einen neuen Auftrag. Der Verfasser liest ihn vor der
Übernahme gegen SPEC-677 Nr. 7. Wird er unverändert übernommen, ist keine Nachschau nötig.

## Nachschau — 2026-12-24

**Gegenstand:** allein die Abweichungen des überarbeiteten Entwurfs von den Wortlauten oben, gelesen gegen `main`
`c10347594` mit dem Patch zu `PTC-CT-17`. Mit beiden Patches, den Wortlauten
zu R-1 und diesem Bericht meldet d-check 0 Befunde. Kein Test gefahren.

N-1 bis N-6 sind behoben, für ein verengtes Feld mit R-1.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R-1 | MEDIUM | Für ein verengtes Feld ist die Art des neuen Auftrags offen. „Wieder hinzuzufügen“ lässt sich als erweiternd lesen, und das Ziel zeigt bei der Rückkehr noch keinen Unterschied, aus dem die Art nach Nr. 1 f) folgte. Szenario: Unter der Erweiterungssperre entsteht dann kein Auftrag; ohne sie wartet er bis zum Ende der Frist, ohne Frist dauerhaft. Der Entwurf wirkt, und der weitere Wert bleibt stehen, während die Verengung als `VERIFIED` gilt. Der neue Lauf prüft allein das Ende und zeigt das nicht. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | SPEC-677 Nr. 9 a) · „ist stattdessen dieser wieder hinzuzufügen“; `PRV-CT-05` | ja, im Test | Ablauf nicht abgedeckt |
| R-2 | LOW | Die Nutzerfrage nennt nur Keycloak. Ein fremder Connector für `iam`, der einen Entwurf füllt, nimmt einen schon bestätigten Entzug nicht zurück; das steht allein in Abschnitt 2 des Entwurfs. | Maintainability | Entwurf Abschnitt 7 · „Keycloak ist nicht betroffen.“ | nein | Restrisiko unvollständig vorgelegt |

| Abweichung | Ergebnis |
|---|---|
| Verlangter Wert statt Entfernen | richtig und besser als der Wortlaut oben: Entfernen hätte das Feld geleert. Die Art fehlt (R-1) |
| Maßstab „setzen sollte und das Soll nicht verlangt“ | richtig, kommt ohne Vergleich mit geleerten `operations` des Entzugs aus |
| Auftrag nach Nr. 7 b), Vorrang wie Nr. 7 f) | richtig, höchstens ein offener Auftrag je Art bleibt gewahrt |
| Verweis auf SPEC-675 Nr. 2, Löschfreigabe lebt nicht auf | richtig. Ein erneutes Löschen ohne Freigabe wäre nicht autorisiert, das Ausbleiben ist gemeldet und steht in der Nutzerfrage |
| „deren Bindung“ | richtig, nach einer Ablösung zählt so die Nachfolgerin |
| SPEC-677 Nr. 7 a), Fencing, SPEC-128, Historie-Zeile | richtig und vollständig, keine Kennung einer ADR oder eines Slice |
| `PRV-CT-05`, verengtes Feld | nötig, mit dem Wortlaut zu R-1 auch trennscharf |
| Nutzerfrage | verständlich, Preis und Rest stimmen; ein Satz fehlt (R-2) |

**Wortlaut zu R-1, SPEC-677 Nr. 9 a).** Von „ist stattdessen dieser“ bis „Nr. 3 e) und f).“ ersetzen:

> ist stattdessen dieser wieder hinzuzufügen; wäre der Wechsel vom Wert dieses `apply` auf ihn nach Nr. 1 a)
> einschränkend, trägt ihn der einschränkende Auftrag, auch wenn das Ziel den Wert noch zeigt. Fehlende Aufträge dafür
> legt sie zur aktuellen `desiredVersion` an (Nr. 7 b)), mit demselben Vorrang wie Nr. 7 f); für den einschränkenden
> gelten Nr. 3 e) und f).

**Wortlaut zu R-1, `PRV-CT-05`.** Von „den weiteren Wert setzt“ bis „engere Wert im Ziel.“ ersetzen:

> den weiteren Wert setzt und ein Auftrag danach verengt hat, auch unter der Erweiterungssperre: Mit der Rückkehr
> entsteht ein einschränkender Auftrag, vor dem Ende der Frist nicht `VERIFIED`; der Entwurf wirkt vorher: Der engere
> Wert wird mit dem nächsten Lesen wieder gesetzt.

Zelle E-3 folgt dem; rote Mutation dazu: „Auftrag gilt als erweiternd“.

**Wortlaut zu R-2, Nutzerfrage.** „Keycloak ist nicht betroffen.“ ersetzen:

> Keycloak ist nicht betroffen. Nutzt eine selbst geschriebene IAM-Anbindung solche Vorbereitungen, bleibt ein schon
> bestätigter Entzug dort bestätigt; einen zurückgekehrten Zugang findet erst der regelmäßige Abgleich.

**Verdikt der Nachschau:** R-1 blockiert, bis sein Wortlaut übernommen ist; R-2 vor der Vorlage an den Nutzer. Danach
ist der Entwurf vorlagereif, ohne weitere Nachschau.
