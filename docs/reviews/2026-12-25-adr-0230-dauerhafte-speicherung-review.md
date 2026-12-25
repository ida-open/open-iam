# Review-Report: Dauerhafte Speicherung im Ziel (Entwurf 0230) — 2026-12-25

**Review-Art:** Design — ADR-Entwurf mit Texten für Lastenheft und Spezifikation, dazu ein Antworttext.

**Gegenstand:** Entwurf „Eine Änderung gilt erst als erledigt, wenn sie einen Neustart des Ziels übersteht“ (vorgelegt
als 0231, bei Annahme 0230), Patches zu Lastenheft 0.135.0 und Spezifikation, Historie-Zeile, Bewertung und Antwort an
Open NET. Gelesen gegen `0ead0c0c4`; bis `main` `9c344925c` ändert sich unter `spec/` und `docs/plan/adr/` nichts.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

**Eingangs-Kontext:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h),
i), [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang, Ressource
einer Fachdomäne)“,
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), SPEC-119 Nr. 3, SPEC-210, SPEC-675 Nr. 4, 6 und 7,
SPEC-676 Nr. 3, SPEC-677 Nr. 1, 3, 4, 5, 7 und 9,
SPEC-678 Nr. 1, SPEC-679 Nr. 4, SPEC-682, [ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md),
[ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md).

**Belege:** Beide Patches, ADR, Indexzeile und Historie-Zeile passen auf eine Kopie von `0ead0c0c4`; d-check meldet dort
0 Befunde. Kein Test gefahren, keine Mutation erprobt, kein Zielgerät gemessen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| D-1 | HIGH | Der Neustart, um den es geht, bringt den Auftrag in Quarantäne. Während das Ziel neu startet, ist es nicht lesbar. Jedes solche Lesen erhöht `readRetries`, und „wie nach Nr. 9 e)“ leert dabei `waitingSince`. Mit acht Wiederholungen ab 2 s ist nach etwa vier Minuten `QUARANTINED` erreicht. Auch das erneute Senden zählt: Nach acht Neustarts ist Schluss. Szenario: Ein Gerät ohne `auto-save` braucht sechs Minuten zum Starten. Danach ist der entzogene Zugang wieder da, der Entzug steht in `QUARANTINED` und wartet auf eine Person. Der neue Satz in [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) verlangt das Gegenteil: ohne Höchstzahl, ohne Entscheidung einer Person. `PRV-CT-221` bemerkt es nicht, weil das Ziel dort nie unlesbar ist. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), neu; SPEC-210; `PRV-CT-200` „Abgrenzung“ | SPEC-677 Nr. 4 „Dauerhaft“; ADR, Entscheidung Nr. 3 und 4 | ja, im Test | Regel erfüllt ihre Zusage nicht |
| D-2 | HIGH | Für ein Ziel, das nie speichert oder es nie belegen kann, gibt es keinen Ausgang. `DISCARD` gilt allein in `QUARANTINED`, dorthin kommt der Auftrag nie. `retireBinding` und die Stilllegung mit Rest sind `BINDING_IN_USE`, weil der wartende Entzug als „noch ausführbar“ zählt. Szenario: Ein Connector ohne `PTC-CT-37` entzieht einen Zugang, das Quellobjekt wird gelöscht. Der Auftrag bleibt für immer offen, die Bindung lässt sich nicht stilllegen, und Schlüssel und Mitglieder der Ressource bleiben gespeichert. [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) verlangt dafür das Ende durch Verifikation oder eine berechtigte Entscheidung; die Entscheidung fehlt. Für die Transportabsicherung ist derselbe Fall ausdrücklich ausgenommen. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); SPEC-675 Nr. 7 f) (2); SPEC-679 Nr. 4 d) bis f) | SPEC-675 Nr. 7 f) (2); ADR, Konsequenzen | ja, im Test | Warten ohne Ausgang |
| D-3 | MEDIUM | `PTC-CT-37` (a) ist für manche Ziele nicht ausführbar. (a) gilt immer, `notApplicable` gibt es allein für (b) bis (g). Szenario: Den Dienst eines Cloud-Anbieters kann kein Test neu starten. Der Fall ist nie bestanden, jede Angabe zählt als `UNDETERMINED`, und kein Auftrag an diesem Ziel wird je `VERIFIED`. | SPEC-682, Einleitung | `PTC-CT-37` | ja, im Text | Fall nicht ausführbar |
| D-4 | MEDIUM | Die Lücke bei `iam` ist ehrlich benannt, hat aber keinen Träger, und das Bedrohungsregister kennt die Bedrohung nicht. „Vor dem Bau der nächsten IAM-Connectoren“ lässt Keycloak aus, dessen Connector es schon gibt. Szenario: Keycloak läuft auf einer Datenbank mit `synchronous_commit = off`. Ein Entzug ist `VERIFIED`, die Datenbank stürzt gleich danach ab, und der Zugang ist wieder da. Kein Plan führt das. | [LH-FA-13](../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling); Regelwerk Modul 4 „Bedrohung, Grenze, Ausgang“; [MR-004](../../harness/conventions/MR-004-bedrohungsregister.md) | ADR, Konsequenzen, Grenze zu `iam` | ja, im Text | Offener Punkt ohne Träger |
| D-5 | MEDIUM | „Senden immer, jede Art“ stimmt nicht. Innerhalb einer Sollversion beginnt der erweiternde Auftrag erst, wenn der einschränkende `VERIFIED` ist. Szenario: Eine Regel wird ersetzt, `auto-save` ist aus. Der alte Eintrag ist entfernt, der neue wird nie gesendet. Open NET liest im Antworttext das Gegenteil und sucht den Fehler bei sich. Die Konsequenzen der ADR nennen es, Entscheidung und Antwort nicht. | SPEC-677 Nr. 1 | ADR, Entscheidung Nr. 2; Antworttext Nr. 1 | ja, im Text | Zusage weiter als die Regel |
| D-6 | MEDIUM | Der Rat, der sofort hinausgehen soll, hat die falsche Reihenfolge. `auto-save` speichert den ganzen laufenden Stand. Szenario: Ein Administrator hat eine Probeänderung bewusst nicht gespeichert. Der Betreiber schaltet nach dem Rat `auto-save` ein, der nächste Commit speichert sie mit. Außerdem fehlt, was bei einer Abweichung zu tun ist. | `net-messung10.md`, „Selbst speichern soll K nicht“ | Antworttext, „Vorweg“ | ja, im Text | Rat mit Nebenwirkung |
| D-7 | LOW | Drei Aussagen im Antworttext sind genauer als der Vertrag. Hardware, Stromausfall und Steuerkarte nennt `PTC-CT-37` nicht; das ist Lesart. „`auto-save` aus: nie `PERSISTED`“ gilt nur, solange niemand von Hand speichert. „Sonst wird kein Auftrag fertig“ ebenso. | `PTC-CT-37` (b), (c) | Antworttext Nr. 1 bis 3 | ja, im Text | Zusage weiter als die Regel |
| D-8 | LOW | Die Zeile zu [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in der Nachweistabelle der Spezifikation nennt `PRV-CT-221` und `PTC-CT-37` nicht. | SPEC-682 | Tabelle Anforderung → Nachweis | ja, im Text | Folgestelle fehlt |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **D-1: SPEC-677 Nr. 4 „Dauerhaft“.** Der Teilsatz „sendet der Auftrag unter allen Prüfungen nach Nr. 2 erneut, und
  dieser Versuch zählt“ wird zu „sendet der Auftrag unter allen Prüfungen nach Nr. 2 erneut“. Nach „Nr. 2 erneut.“
  folgt:

  > Hat ein Auftrag so gewartet, gilt abweichend von Nr. 9 e) bis zu seinem Ende: Ist der Stand vorübergehend nicht
  > lesbar (`UNREADABLE` mit `CONNECTOR_RETRYABLE`), etwa während das Ziel neu startet, wartet er ebenso weiter, ohne
  > dass ein Zähler steigt. Vor jedem erneuten Senden, weil ein Lesen seinen Teil nicht mehr zeigt, werden `attempts`
  > und `readRetries` 0; danach zählt der Versuch wie sonst. `waitingSince` und `reasonCode` bleiben in beiden Fällen
  > stehen, auch wenn eine Übernahme allein wegen der manuellen Sperre der Bindung endet. Dieses Warten führt auch aus
  > `IN_PROGRESS` und `RECONCILING` nach `RETRYABLE`.

  `PRV-CT-221`, im Teil „Neustart des Ziels während des Wartens“, am Ende:

  > Das Ziel ist dabei 30 Minuten nicht lesbar: nie `QUARANTINED`, Zähler gleich, `waitingSince` gleich; spätestens
  > 300 s nachdem es wieder lesbar ist, ist erneut gesendet. Mehr Neustarts nacheinander als
  > `PROVISIONING_MAX_ATTEMPTS`: ebenso, ohne Entscheidung. **Abgrenzung:** Das Ziel ist unlesbar, bevor der Auftrag je
  > so gewartet hat: `readRetries` steigt, nach der Höchstzahl `QUARANTINED`.

  Mutationen für die ADR, beide rot in `PRV-CT-221`, Neustart: „Unlesbares Ziel während des Wartens zählt als lesende
  Wiederholung“ und „Zähler beginnen nach einem Verlust nicht neu“.

- **D-2: SPEC-675 Nr. 7 f) (2),** im Satz „Ausgenommen ist einer, …“ wird „einer, dessen Auftrag nach SPEC-677 Nr. 9 f)
  auf die Transportabsicherung wartet, auch unter der manuellen Sperre“ ersetzt:

  > einer, dessen Auftrag nach SPEC-677 Nr. 9 f) auf die Transportabsicherung oder nach SPEC-677 Nr. 4 auf das
  > dauerhafte Speichern wartet, je auch unter der manuellen Sperre

  `PRV-CT-221`, am Ende vor „Fachdomäne `iam`“:

  > **Stilllegung:** Der Entzug wartet, das Quellobjekt ist gelöscht, die Bindung wird manuell gesperrt, eine weitere
  > Übernahme folgt; zwei Personen legen mit Rest still: Bindung `RETIRED`, Auftrag `DISCARDED`, der aufgegebene Entzug
  > gemeldet, danach keine Angabe der Ressource mehr. `retireBinding` vorher: `BINDING_IN_USE`.

  In der ADR lautet die erste negative Konsequenz:

  > Negativ, akzeptiert: Speichert das Ziel nie oder ist es nicht belegbar, bleiben alle Aufträge offen und gemeldet.
  > Ein erweiternder derselben Sollversion wartet auf den einschränkenden und wird nicht gesendet. Stilllegen lässt sich
  > die Bindung dann allein mit Rest, durch zwei Personen unter der manuellen Sperre; das gibt die wartenden Entzüge
  > auf.

  In „Schärft:“ und in der Historie-Zeile kommt SPEC-675 Nr. 7 f) hinzu.

- **D-3: `PTC-CT-37`,** letzter Satz des Orakels:

  > Kann der gespeicherte Stand nicht abweichen, sind (b) bis (g) `notApplicable` mit Grund. (a) ist es allein, wenn der
  > Test das Ziel nicht neu starten kann, weil ein Anbieter es betreibt; der Nachweis nennt dann dessen dokumentierte
  > Zusage, dass eine gezeigte Änderung dauerhaft gespeichert ist. Ohne sie nennt der Connector nie `PERSISTED`.

- **D-4: ADR,** Grenze zu `iam`:

  > Grenze: `iam` ist nicht erfasst, auch Keycloak nicht. Ist die Datenbank oder das Verzeichnis hinter einem Ziel so
  > eingestellt, dass es Änderungen vor dem dauerhaften Speichern bestätigt, kann ein verifizierter Entzug nach einem
  > Absturz zurückgenommen sein. Das ist offen und im Bedrohungsregister geführt.

  Dazu ein Slice in `open/`, vor den nächsten IAM-Connectoren und mit Keycloak. Sein Ziel:

  > Für jedes Ziel der Fachdomäne `iam`, auch Keycloak, sagt die Spezifikation, unter welcher Einstellung eine gelesene
  > Änderung einen Absturz des Ziels übersteht, ob der Betreiber das zusichert oder der Connector es belegt, und was
  > ohne beides gilt. Die Betreiberanleitung nennt die Einstellung.

  Zeile im Bedrohungsregister der Spezifikation mit der nächsten freien Kennung, `SEC`-Fall mit `PRV-CT-221` und
  `PTC-CT-37`:

  > T/E | Ein Neustart oder Absturz des Ziels nimmt einen verifizierten Entzug zurück, und der Zugang besteht wieder,
  > bei DF-135; A-123 | Beide | Hoch | `VERIFIED` allein mit Beleg der dauerhaften Speicherung, sonst Warten mit Meldung
  > und erneutes Senden (SPEC-677 Nr. 4, SPEC-678 Nr. 1). Nicht verhindert: Rückkehr zu einer älteren Sicherung; für
  > `iam` gibt es keine Prüfung

- **D-5: ADR,** Entscheidung Nr. 2:

  > **Senden auch ohne dauerhaftes Speichern,** jede Art. Ein Entzug wirkt so sofort. Es bleibt bei der Reihenfolge
  > innerhalb einer Sollversion: Der erweiternde Auftrag beginnt erst, wenn der einschränkende verifiziert, also auch
  > dauerhaft gespeichert ist.

  Antworttext, statt „**K sendet immer,** … `APPLIED`.“:

  > **K sendet auch ohne `auto-save`,** Entzüge und Anlagen. `apply` meldet wie gewohnt `APPLIED`. Eine Ausnahme liegt
  > bei uns: Gehören zu einer Änderung ein Entzug und eine Anlage am selben Objekt, geben wir euch die Anlage erst,
  > wenn der Entzug dauerhaft gespeichert ist. Ohne Speichern kommt sie also nicht.

- **D-6: Antworttext, „Vorweg“:**

  > **Vorweg für eure heutigen Entzüge über gNMI:** Der Betreiber sollte zuerst den laufenden mit dem gespeicherten
  > Stand
  > vergleichen, auch wegen schon gemeldeter Entzüge. Weichen sie ab, klärt er, was davon bleiben soll, und speichert
  > dann. Danach sollte er `auto-save` auf `true` setzen. Die Reihenfolge ist wichtig: Gespeichert wird immer der ganze
  > laufende Stand, auch ungespeicherte Änderungen anderer. Meldet bis dahin keinen Entzug als erledigt, der nicht auch
  > im gespeicherten Stand fehlt.

- **D-7: Antworttext.** Nr. 1: „sonst wird kein Auftrag fertig, solange niemand von Hand speichert“. Nr. 2: „`auto-save`
  aus und nicht von Hand gespeichert: nie `PERSISTED`“. Nr. 3, vor der Tabelle:

  > Unser Entwurf bindet den Nachweis an Produkt, Version und Konfiguration und verlangt einen Neustart ohne geordnetes
  > Herunterfahren. Hardware und Steuerkarte nennt er nicht ausdrücklich; die Tabelle ist unsere Lesart.

- **D-8:** In der Zeile zu [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
  „`PRV-CT-220`, `PRV-CT-221`“ und „`PTC-CT-36`, `PTC-CT-37`“.

## Was vor der Entscheidung hinausgehen kann

| Teil der Antwort | Vorher? |
|---|---|
| „Vorweg“ | ja, mit dem Wortlaut zu D-6 |
| „Unser heutiger Vertrag kennt den Fall noch nicht“; kein vorhandenes Ergebnis passt | ja |
| Bitte um die Messung beim Einschalten von `auto-save`; Meldung an Nokia | ja |
| Nr. 4, Leserecht vor `commit` und `clear` | ja; beides stimmt mit der vorigen Antwort überein und hängt nicht am Entwurf |
| Übrige Nr. 1, Nr. 2 und Nr. 3 | nein. Der Hinweis „noch nicht entschieden“ ist ehrlich, aber D-1 bis D-3 und D-5 ändern den Inhalt noch |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Herleitung und Ort | geprüft, ohne Befund: [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) verlangt Verifikation durch Lesen, sagt aber nichts über einen Neustart. Die Zusage ist neu und gehört ins Lastenheft; der Weg gehört in die Spezifikation. [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) bleibt, weil `iam` ausdrücklich ausgenommen ist |
| Wortlaut im Lastenheft | geprüft, ohne Befund: keine Technik, kein Verweis nach unten, Kriterium mit prüfbarem Ausgang. D-1 und D-2 sind Mängel der Spezifikation gegen diesen Satz |
| Überholen durch neue Aufträge | geprüft, ohne Befund: Der wartende steht in `RETRYABLE` und hält den jüngeren nicht auf (SPEC-677 Nr. 1 e)); das zu Entfernende trägt der neue |
| Ablösung | geprüft, ohne Befund: Allein `IN_PROGRESS` hindert sie; der wartende Auftrag geht mit Zustand und Code über |
| Schutzmaßnahme | geprüft, ohne Befund: Sie wirkt, daher keine Meldung als blockiert (SPEC-676 Nr. 3) |
| Restore | geprüft, ohne Befund: SPEC-677 Nr. 3 f) geht zuerst, danach gilt das Warten |
| Freigaben | geprüft, ohne Befund: Die Löschfreigabe endet nicht durch Zeitablauf und gilt bis `VERIFIED`; eine bestätigte Entfernung trägt auch das erneute Senden, solange der Stand der gelesene ist |
| Löschen des Mandanten | geprüft, soweit gelesen: Der Löschlauf in SPEC-301 Nr. 5 wartet nicht auf Aufträge, ein wartender hält ihn nicht auf |
| Verlorene Anlage | geprüft, ohne Befund: Sie gilt bis `PERSISTED` als hinzuzufügen, ist also keine Abweichung; `ABSENT` ist nach einem früheren `FOUND` eindeutig |
| Anlagen ohne `auto-save` nicht verweigern | geprüft, richtig: Ein Neustart nimmt nur Zugang weg, der Auftrag bleibt offen und gemeldet, und eine Abweisung führte in Quarantäne |
| Doppelung mit Leserecht und Teilen | keine: „Belegtes Leserecht“ wird für das zweite Lesen angewandt, `partsGuarded` betrifft das Schreiben |
| Last | vertretbar: ein Lesen mehr je Lesen, bei wartenden Aufträgen höchstens etwa alle fünf Minuten je Ressource. Der Bestandslauf liest den gespeicherten Stand mit; bei großen Zielen ist das zu messen |
| Hin und Her mit einem Fremden | hingenommen: Nimmt ein anderer die Änderung vor dem Speichern zurück, sendet der Auftrag erneut, höchstens im Takt des Wartens. Weil `waitingSince` nach D-1 stehen bleibt, wird es gemeldet |
| `iam`: `PERSISTED` ohne Beleg | geprüft, ohne Befund am Text: Er sagt selbst, dass es dort nicht belegt ist. Es fehlt allein der Träger (D-4) |
| Decken-Regel, Historie-Zeile | geprüft, ohne Befund außer dem Zusatz aus D-2 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Regel erfüllt ihre Zusage nicht · Warten ohne Ausgang · Fall nicht ausführbar ·
Offener Punkt ohne Träger · Zusage weiter als die Regel · Rat mit Nebenwirkung · Folgestelle fehlt

„Offener Punkt ohne Träger“ tritt erneut auf, wieder an einer Grenze zu `iam`. Durchgesehen sind alle Grenzen dieser
ADR:
Ohne Träger ist allein die zu `iam`; die ältere Sicherung zeigt die Bestandsaufnahme.

## Verdikt

| Teil | Frei? |
|---|---|
| Lastenheft 0.135.0 | ja, unverändert |
| ADR | nein, bis D-1, D-2, D-4 und D-5 eingearbeitet sind |
| Spezifikation | nein, blockiert durch D-1 und D-2; D-3, D-4 und D-8 im selben Zug |
| Antworttext | nein; „Vorweg“ mit D-6, die Messbitte und Nr. 4 können sofort hinaus |

Die Richtung ist richtig. Die Frage an den Nutzer nennt außerdem, dass Aufträge ohne Speichern offen bleiben, dass eine
Ersetzung dann nur halb ausgeführt ist, wer dann handeln muss und dass Keycloak und die übrigen IAM-Ziele nicht erfasst
sind. Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.

## Nachschau (2026-12-25)

**Gegenstand:** die Zusätze über die Wortlaute oben hinaus in `net-dauerhaft-r2.patch` (`39a2f28b`), die eingearbeitete
ADR (`b45f6572`) samt Index- und Historie-Zeile und die Planwortlaute DS-1 bis DS-16, diese grob. Patch, Patch zum
Lastenheft, ADR, Index, Historie und dieser Bericht passen auf eine Kopie von `main` `8da020439`; d-check meldet dort
0 Befunde. Kein Test gefahren.

| Punkt | Ergebnis |
|---|---|
| D-1 bis D-5, D-8 | wortgleich oder sinngleich eingearbeitet; D-6 und D-7 betreffen den Antworttext und waren nicht Gegenstand |
| SPEC-682, Einleitung: `PTC-CT-37` gilt als bestanden, der Fake-Connector nennt `PERSISTED` | ohne Befund, verdeckt keine Lücke. Der Satz gilt nur, wenn ein Fall nichts anderes sagt; `PRV-CT-221` setzt `TRANSIENT`, `UNDETERMINED` und den fehlenden Nachweis ausdrücklich. Ohne ihn blieben alle übrigen Fälle offen statt `VERIFIED`. Für echte Connectoren gilt `PTC-CT-37` unverändert |
| THR-520, SEC-541 | ohne Befund: Kennungen frei, Zeile und Orakel in der Form von THR-519 und SEC-540; das Orakel nennt Beleg, Meldung und erneuten Entzug, die Grenze zu `iam` steht in THR-520 |
| „Schärft:“, Historie, Nachweistabelle | ohne Befund: SPEC-675 Nr. 7 f), SPEC-057 und SPEC-113 sind überall genannt |
| DS-1 bis DS-16 und Ergänzungen | vollständig bis auf N-1; Stilllegung, `iam` und Bestandsaufnahme haben je einen Träger, der Slice zu `iam` nennt Keycloak |

**N-1, LOW, nicht blockierend — zwei Planzellen fehlen.** Der Planner ergänzt im neuen Slice zur Bibliothek:

| Fall | Träger | Erwartung | Rote Mutation |
|---|---|---|---|
| DS-17 Vorbehaltener Grund | Zusatz nach SPEC-678 Nr. 2 | `reasonCodes` nennt `NOT_PERSISTED`: `CONNECTOR_CONFIGURATION_INVALID` | Der Connector darf den Grund selbst nennen |
| DS-18 Ziel eines Anbieters | `PTC-CT-37` (a), `notApplicable` | Mit dokumentierter Zusage besteht der Nachweis; ohne sie nie `PERSISTED` | `notApplicable` ohne Zusage zählt als bestanden |

**Verdikt der Nachschau: frei.** Lastenheft, ADR und Spezifikation können dem Nutzer vorgelegt werden; eine weitere
Nachschau ist nicht nötig. Der Abschnitt „Verdikt“ darüber gilt für die Fassung davor.
