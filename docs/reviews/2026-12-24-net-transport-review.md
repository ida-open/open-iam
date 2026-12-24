# Review-Report: Transportabsicherung für Fachdomänen (ADR-0222) — 2026-12-24

**Review-Art:** Design — ADR-Entwurf und Spec-Entwurf gemeinsam, gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** Entwurf zu drei Fragen von Open NET, Spezifikations- und Sichttext mit Einzelpatches,
[ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) (`Proposed`), Nutzerfragen und
Antworttext, gelesen gegen `main` `c79572fdc`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) c),
[LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) a), b), e),
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), SPEC-267 Nr. 1, 10 und
11, SPEC-357 Nr. 2 bis 5, SPEC-674 Nr. 1 und 4 c), SPEC-675 Nr. 3 b), 5 und 7 f), SPEC-677 Nr. 2, 3 und 9, SPEC-678 Nr.
1 und 2, SPEC-682, SPEC-1005,
[ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0216](../plan/adr/0216-tls-je-zielbindung-durch-die-bibliothek.md),
[ADR-0217](../plan/adr/0217-ssh-zu-zielsystemen.md), `AGENTS.md` §3.

**Belege:** Alles aus Text hergeleitet. Kein Test und kein Gate gefahren; keine der Mutationen ist erprobt. Alle fünf
Patches lassen sich auf eine Kopie von `c79572fdc` anwenden.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| T-1 | MEDIUM | Eine einzelne Zeile zählt mit jedem Grund als bestanden. Szenario: Der TLS-Client eines Adapters kann die Mindestlänge nicht prüfen, die Zeile steht mit diesem Grund als `notApplicable`, der Fall gilt als bestanden. Der Adapter sendet Zugangsdaten an eine Gegenstelle, die das Profil abweist. [ADR-0216](../plan/adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) nennt genau diesen Client als Beispiel für `notApplicable`. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), `PTC-CT-29` „Eine Zeile, die es am Ziel nicht gibt“ | Teil 2, SPEC-678 Nr. 1 „mit Grund `notApplicable` ist“ | nein, Pflicht des Nachweisführenden | Ausnahme hebt Zusage auf |
| T-2 | MEDIUM | „Beide gelten allein für die Gegenstellen der Zuordnung“ stimmt nicht für `settings`. Szenario: Der Client der Fachdomäne nimmt keinen `SSLContext`, sie setzt die Werte selbst durch, wie es „TLS je Ziel“ erlaubt. Der Betreiber entfernt die Gegenstelle oder die Bindung wird stillgelegt; die Fachdomäne verbindet sich mit den alten Ankern weiter und erfährt nichts. Offen ist auch, ob `READ` später erneut geprüft wird und wie `host` verglichen wird. | [ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) Nr. 3 und 4, SPEC-678 Nr. 1 „TLS je Ziel“ | Teil 1, SPEC-675 Nr. 5 g) | ja, im Test für den Vergleich | Zusage weiter als die Prüfung |
| T-3 | MEDIUM | Der Antworttext nennt nach einem Restore eine neue `accessId` für einen später hinzugekommenen Zugang. SPEC-357 Nr. 3 sagt ohne Einschränkung das Gegenteil: Derselbe Zugang behält sie, auch nach einem Restore. Außerdem ist `accessId` auch in anderen Lagen leer. Szenario: Open NET wertet leer als „noch nicht übergeben“ und wartet, obwohl der Betreiber die Zuordnung entfernt hat. | SPEC-357 Nr. 3 und Nr. 5, SPEC-675 Nr. 5 f) | Teil 3, Wortlaut, `PRV-CT-87`, Antwort 3 | ja, im Test | Antwort widerspricht der Spezifikation |
| T-4 | MEDIUM | Den Nutzerfragen fehlen Folgen. Zu 2: Solange der Nachweis fehlt, bleibt ein zu entziehender Zugang im Gerät offen, bei dauerhaftem Fehlen bis zum Eingriff von Hand; für IAM-Adapter gilt die Regel nicht. Zu 1: Die Anwendung sieht hinterlegte Zertifizierungsstellen und Ausnahmen, und niemand erzwingt, dass sie die Prüfung verwendet. Szenario: Der Nutzer stimmt zu und hält „wartet“ für folgenlos. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), [ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) „Konsequenz“ | Entwurf Abschnitt 5, [ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) „Zur Annahme“ | nein | Restrisiko unvollständig vorgelegt |
| T-5 | LOW | Zwei Orakel in `PRV-CT-213` sind so nicht erfüllbar: In `BLOCKED` gibt es keine Session zum Vergleichen, und die Vergleichs-Session ruft Connector und `SecretProvider` selbst auf. Es fehlt der gesperrte Mandant. | SPEC-677 Nr. 2 a) 2., SPEC-357 Nr. 5 | Teil 1, `PRV-CT-213` | ja, im Test | Orakel nicht erfüllbar |
| T-6 | LOW | SPEC-267 Nr. 1 und SPEC-1005 gelten nach ihrem Wortlaut allein für Verbindungen eines Connectors. Die neue Verbindung der Fachdomäne fällt nicht darunter, obwohl g) dieselben Pflichten verlangt. | SPEC-267 Nr. 1, SPEC-1005 Einleitung | Teil 1 | nein | Geltung nicht nachgezogen |
| T-7 | LOW | Die akzeptierte Grenze für selbst geschriebene IAM-Connectoren steht allein im Entwurf. `PRV-CT-212` prüft weder zwei Konfigurationen, von denen allein eine den Nachweis hat, noch beide Fälle als `notApplicable`. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) c) „für keinen Connector“, SPEC-267 Nr. 10, SPEC-678 Nr. 2 | Teil 2, SPEC-678 Nr. 1, `PRV-CT-212` | ja, im Test für den zweiten Satz | Grenze nicht festgehalten |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **T-1: SPEC-678 Nr. 1,** „Nachweis der Transportabsicherung“, nach „mit Grund `notApplicable` ist.“:

  > Eine Zeile ist `notApplicable` allein, wenn es ihren Gegenstand am Ziel nicht gibt. Dass der Connector oder sein
  > Client sie nicht erfüllen kann, ist kein Grund; der Fall ist dann nicht bestanden.

  [ADR-0216](../plan/adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) bleibt unverändert. Sein Trigger zeigt sich
  damit an einem nicht bestandenen Fall.

- **T-2: SPEC-675 Nr. 5 g),** statt „prüfen das bei jedem Aufruf neu, `clientContext` nach `host`.“:

  > prüfen das bei jedem Aufruf neu, `clientContext` allein nach `host`, ohne Unterschied der Groß- und
  > Kleinschreibung. `READ` prüft allein `peerSecurity`, nicht jede spätere Frage. `settings` und ein schon gelieferter
  > `SSLContext` ändern sich nicht mehr.

  Im zweiten Absatz nach „`clientContext` ruft sie für jede neue Verbindung erneut auf.“:

  > Nimmt ihr Client keinen `SSLContext` an, setzt sie Profil und `settings` selbst durch und verbindet sich allein,
  > wenn `clientContext` für diese Gegenstelle unmittelbar davor gelungen ist.

  **[ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) Nr. 8,** am Ende: „Auch ein schon
  gelieferter `SSLContext` und gelesene `settings` wirken weiter; deshalb
  fragt die Fachdomäne vor jeder Verbindung erneut.“

- **T-3: SPEC-357 Nr. 3,** nach „ein anderer erhält eine neue.“:

  > Nach einem Restore behält ein Zugang allein eine Kennung, die die wiederhergestellte Datenhaltung führt; kam er erst
  > nach der Sicherung hinzu, erhält er eine neue.

  **`PRV-CT-87`,** am Ende: „; ein Zugang, der erst nach der Sicherung hinzukam, erhält nach dem Restore eine neue, auf
  beiden Instanzen dieselbe“. Rote Mutation: „Zugang aus dem Verlustfenster bleibt ohne Kennung“. Die Zeile der Historie
  nennt zusätzlich SPEC-357 Nr. 3.

  **Antwort 3,** am Ende: „Leer ist `accessId` auch, wenn der Betreiber die Zuordnung entfernt hat, der Mandant gesperrt
  ist oder die letzte Übergabe am Speichern scheiterte. Die Sicht unterscheidet das nicht. Wertet leer deshalb als
  ‚in dieser Instanz gilt derzeit keine Zuordnung‘.“

- **T-4:** Fassung der Fragen im Abschnitt „Nutzerfragen“.
  [ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) „Zur Annahme“ übernimmt die
  Antworten zu Frage 1.

- **T-5: `PRV-CT-213`,** statt „in `PROPOSED` denen der ersten Session nach der Freigabe“:

  > in `PROPOSED` denen der ersten Session nach der Freigabe, in `BLOCKED` denen der letzten vor der Sperre

  Statt „`SecretProvider` und Fake-Connector zeichnen keinen Aufruf auf“:

  > `peerSecurity` und die Fragen an das Ergebnis lösen keinen Aufruf von `SecretProvider` und Fake-Connector aus

  Unter „Leer“ nach „vor der ersten gelungenen Übergabe der Instanz“: „, bei gesperrtem Mandanten“. Unter „Grenze“ am
  Anfang: „andere Schreibweise von `host`: gilt;“.

- **T-6: SPEC-267 Nr. 1,** nach „für jede TLS-Verbindung eines Connectors der Bibliothek gleich welchen Protokolls
  (SPEC-678 Nr. 1)“: „, für eine eigene Lesung der Fachdomäne, soweit sie die Prüfobjekte nach SPEC-675 Nr. 5 g)
  verwendet,“. **SPEC-1005,** Einleitung nach „außer für `iam`“: „, und für eine eigene Lesung der Fachdomäne, soweit
  sie die Prüfobjekte nach SPEC-675 Nr. 5 g) verwendet“.

- **T-7: SPEC-678 Nr. 1,** am Ende desselben Absatzes wie T-1:

  > Für `iam` hält ein fehlender Nachweis keinen Connector an: Die ausgelieferten prüft `SEC-17`, einen eigenen prüft,
  > wer ihn einbindet.

  **`PRV-CT-212`,** nach „**Zählt als bestanden:** `PTC-CT-30` mit Grund `notApplicable`“: „, ebenso beide mit Grund“,
  und danach: „**Je Konfiguration:** Zwei Bindungen einer Umsetzung mit verschiedenen `configurationDigest`, allein eine
  mit beiden Fällen: Allein sie wird gelesen und beschrieben.“ Rote Mutation: „Nachweis allein nach `connectorVersion`
  gewählt“.

## Nutzerfragen (endgültige Fassung)

**Anforderung (Lastenheft):** keine Änderung.

**Frage 1, Technik:** Eine Fachanwendung wie Open NET liest Geräte auch selbst aus. Heute trägt der Betreiber dafür
Schlüssel und Ausnahmen ein zweites Mal ein. Darf unsere Bibliothek ihr stattdessen beantworten, ob sie mit dem
richtigen Gerät spricht?

- **Ja (Empfehlung):** Eine Eingabe gilt für beide, auch schon vor der Freigabe der Bindung. Die Anwendung erhält keine
  Zugangsdaten und kann nur Geräte dieser Bindung prüfen. Sie sieht dabei, welchen Zertifizierungsstellen der Betreiber
  vertraut und welche Ausnahmen gelten; geheim ist das nicht. Ob sie die Prüfung wirklich verwendet, können wir nicht
  erzwingen. Der öffentliche Vertrag bekommt eine Operation mehr, und es braucht einen neuen kleinen Slice.
- **Nein:** Es bleibt bei zwei Eingaben. Vergisst der Betreiber eine, liest die Anwendung nicht mehr oder mit einer
  anderen Einstellung.

**Frage 2, Technik:** Manche Adapter weisen nicht nach, dass sie das Gerät vor der Anmeldung prüfen. Sollen wir sie gar
nicht erst mit dem Gerät sprechen lassen?

- **Ja (Empfehlung):** Eine Bindung mit so einem Adapter lässt sich nicht freigeben. Fehlt der Nachweis später, wartet
  alles und wird gemeldet, auch der Entzug eines Zugangs. **Der Zugang bleibt im Gerät so lange offen.** Mit dem
  Nachweis läuft es nach einem Neustart von selbst weiter. Kommt er nie, müssen zwei Personen die Bindung stilllegen,
  und jemand muss den Zugang am Gerät selbst entfernen. Für IAM-Adapter gilt die Regel nicht: Unsere eigenen testen
  wir, einen selbst geschriebenen muss prüfen, wer ihn einbindet.
- **Nein, Entzüge ausgenommen:** Der Entzug liefe weiter, aber der Adapter könnte dabei Zugangsdaten an ein fremdes
  Gerät senden. Dafür müssten wir das Lastenheft ändern.

**Frage 3:** nichts zu entscheiden, wir stellen es im Text klar.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Mandant, Fachdomäne, Berechtigung zu `peerSecurity` | geprüft, ohne Befund: wie `binding`; fremd und unbekannt sind gleich; `iam` abgewiesen |
| Abfluss von Zugangsdaten | geprüft, ohne Befund: weder Referenz noch Adresse; `settings` zeigt Anker und Werte, die der eigene Connector schon sieht |
| Orakel über `peerTrust` hinaus | geprüft, ohne Befund: Wer fragt, muss den Schlüssel schon haben, und allein für Gegenstellen der eigenen Bindung |
| Ablösung, Stilllegung, Wechsel der Übergabe | geprüft, ohne weiteren Befund neben T-2 |
| Schichtung und Vertragsmodul | geprüft, ohne Befund: Typen in `blf-api`, Operation in `blf-provisioning-api`; die Prüfung nach Gegenstelle gelingt in `blf-provisioning` ohne `blf-security` |
| Fehlender Nachweis und wartende Entzüge | geprüft, ohne Befund: [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) nimmt Entzüge allein von der Sperre nach unbekanntem Ausgang aus. i) verlangt nachgewiesene Garantien und weist nicht sicher ausführbare Operationen ab, ohne Ausnahme |
| „Nein bräuchte eine Lastenheft-Änderung“ | stimmt; tragend ist [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), dazu [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) c) und [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) e) |
| `ConnectorAdmission` | geprüft, ohne Befund: Ziffer 4 steht vor 6; ohne Nachweis wird weder gefragt noch erzeugt |
| Bestandsaufnahme | geprüft, ohne Befund: wie heute ohne Nachweis, `CAPABILITY_MISSING` |
| Stilllegung mit Rest ([ADR-0207](../plan/adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md), [ADR-0218](../plan/adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md)) | geprüft, ohne Befund: Ziffer 4 gehört zu „brauchbar“; `connectorCode` nennt den Grund |
| Alle Zeilen `notApplicable` oder beide Fälle | geregelt; ob es stimmt, prüft die Bibliothek nicht, das ist benannt |
| ADR für Teil 2 | nicht nötig: der Weg steht in [ADR-0177](../plan/adr/0177-vertragsmodul-und-konfiguration-des-connectors.md), [ADR-0216](../plan/adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) und [ADR-0217](../plan/adr/0217-ssh-zu-zielsystemen.md) widersprechen nicht |
| Lesesicht vor der Übergabe | Lesart stimmt, auch nach einem Restore mit und ohne Angabe |
| Übrige Mutationen | treffen den genannten Teil ihres Falls |
| Decken-Regel, Index, Einzelpatches | kein Spec-Text nennt ADR, Slice, Welle oder Commit; jeder Patch ist für sich anwendbar |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausnahme hebt Zusage auf · Zusage weiter als die Prüfung · Antwort widerspricht der
Spezifikation · Restrisiko unvollständig vorgelegt · Orakel nicht erfüllbar · Geltung nicht nachgezogen · Grenze nicht
festgehalten

„Ausnahme hebt Zusage auf“ und „Restrisiko unvollständig vorgelegt“ traten schon im Review zu
[ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) und
[ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) auf.
Zur ersten sind hier alle Stellen mit `notApplicable` in `PTC-CT-28` bis `PTC-CT-30` gelesen; offen ist allein T-1. Die
zweite deckt die Fassung der Nutzerfragen oben vollständig ab.

## Verdikt

- **Teil 1, Prüfobjekte ([ADR-0222](../plan/adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md)): nicht
  blockiert.** T-2, T-5 und T-6 vor der Annahme einarbeiten, T-4 vor der
  Vorlage.
- **Teil 2, fehlender Nachweis: nicht blockiert.** T-1 und T-7 einarbeiten, T-4 vor der Vorlage.
- **Teil 3, Lesesicht: nicht blockiert.** T-3 einarbeiten, bevor die Antwort hinausgeht.

Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.
