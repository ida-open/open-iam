# ADR-0201: Ein von anderen belegtes Ziel verbraucht keine Wiederholung

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0188](0188-ergebnisse-des-connectors-mit-grund.md) — bleiben, werden ergänzt

**Supersedes:** — (ADR-0188 legt `STOPPED` ohne Angaben fest. Bedeutung und Zählweise bleiben; hinzu kommen Grund,
Wartezeit und eine Meldung.)

**Schärft:**
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3,
[SPEC-676](../../../spec/specification.md#spec-676--sollzustand-konflikte-und-schutzmaßnahmen) Nr. 3,
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 9,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1,
[SPEC-679](../../../spec/specification.md#spec-679--bestand-abweichungen-audit-und-datensätze-der-bibliothek) Nr. 2 und
Nr. 3, [SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) und die Liste der Metriken

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Manche Ziele lassen sich nur unter einer Sperre ändern, etwa Netzwerkgeräte über NETCONF. Hält ein Mensch oder ein
anderes Programm diese Sperre oder hat dort offene Änderungen hinterlassen, kann der Connector nicht schreiben. Fremde
Änderungen verwirft er nicht. Die externe Fachdomäne Open NET will das als `RETRYABLE` mit eigenem Grund melden.

**Was dann geschieht:**

| Frage | Antwort nach der Spezifikation |
|---|---|
| Welcher Zähler steigt? | `readRetries`: Das Sperren liegt vor `beforeWrite`, es gab kein `PROCEED` (`SPEC-677` Nr. 9 b)) |
| Wann ist Schluss? | Mit dem achten Fehlschlag (`SPEC-210`). Dazwischen liegen sieben Wartezeiten von 2 bis 128 s, zusammen 254 s ±20 % (`SPEC-166`), also etwa vier Minuten |
| Und dann? | `QUARANTINED` mit `RETRIES_EXHAUSTED`, auch für einen Entzug und eine Schutzmaßnahme |
| Nimmt ihn der Bestandslauf wieder auf? | Nein. Ein zu entfernender Inhalt ist keine Abweichung (`SPEC-677` Nr. 7 c)) |
| Nimmt ihn die Regel zur Schutzmaßnahme wieder auf? | Nein, sie legt einen Auftrag nur an, „wenn keiner offen ist“ (`SPEC-677` Nr. 7 f)); auch einer in `QUARANTINED` gilt als offen (`SPEC-675` Nr. 2 c)) |
| Was nimmt ihn sonst wieder auf? | Eine neue Sollversion derselben Ressource, also ein Zufall, oder `RESUME` je Auftrag. Eine gemeinsame Wiederaufnahme aller Aufträge eines Ziels gibt es allein für `iam` |
| Was wird gemeldet? | Je Übergang ein Audit-Ereignis, die `RETRYABLE` mit dem Grund, das letzte mit `RETRIES_EXHAUSTED`. `PROTECTIVE_MEASURE_BLOCKED` verlangt der Text für erschöpfte Wiederholungen **nicht** |

**Zwei Lücken folgen daraus:**

1. Ist das Gerät wieder frei, läuft ein Entzug trotzdem nicht. Betroffen sind alle Aufträge dieses Geräts, die in der
   Zeit fällig waren, und jeder braucht eine eigene Entscheidung.
2. Eine Schutzmaßnahme in `QUARANTINED` wird nicht als Sicherheitsproblem gemeldet. Das Lastenheft sagt es ohne
   Ausnahme zu: „Nicht ausführbare Schutzmaßnahmen werden als Sicherheitsproblem gemeldet“
   ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e)).

**Fast passend vorhanden:** `STOPPED` ohne `STOP` heißt, dass der Connector „wegen einer eigenen Sperre anhielt“. Der
Auftrag geht nach `RETRYABLE`, und kein Zähler steigt. Es trägt den Fall nicht, denn es meint die eigene Sperre, nennt
weder Grund noch Wartezeit, und nichts wird je gemeldet. Ein Connector könnte so schon heute endlos und still warten.

**Bedrohung:** Ein Connector meldet jeden Fehler als „belegt“, und ein Entzug bleibt unbemerkt aus.

## Entscheidung

Wir wählen: **`STOPPED` gilt auch, wenn andere das Ziel belegen. Es nennt Grund und Wartezeit. Der Auftrag wartet ohne
Höchstzahl und läuft von selbst weiter; dauert es an, wird es nach fünf bis etwa zehn Minuten gemeldet.**

1. **Kein neuer Code, kein neues Ergebnis.** `STOPPED` erhält `reasonCode` und `retryAfter`. Den Grund deklariert der
   Connector wie jeden anderen, etwa `CANDIDATE_LOCKED`.
2. **Nur vor dem Schreiben.** Alle Sperren, die ein Schreiben braucht, nimmt der Connector vor `beforeWrite`. Dass
   nichts gesendet wurde, weiß die Bibliothek selbst: Es gab kein `PROCEED`. Gab es eines, zählt es wie bisher.
3. **Für jeden Auftrag,** nicht nur für Entzüge. Sonst landeten Erweiterungen desselben Geräts in Quarantäne.
4. **Wartezeit wächst mit der Dauer:** zuerst 2 s, danach so lange, wie schon gewartet wurde, höchstens 300 s. Nach
   einer kurzen Belegung läuft ein Entzug also schnell, nach einer langen mit dem nächsten Versuch, höchstens fünf
   Minuten später.
5. **Meldung,** damit nichts verdeckt bleibt:
   - sofort ein Audit-Ereignis mit dem Grund,
   - beim ersten Versuch nach mehr als 300 s ein zweites, für eine Schutzmaßnahme als `PROTECTIVE_MEASURE_BLOCKED`,
   - die ganze Zeit eine Metrik mit dem Alter des ältesten Wartens und Alarm über 300 s.
6. **Vertragsfall:** Ein Connector darf `STOPPED` ohne `STOP` nur liefern, wenn eine Sperre oder offene Änderung anderer
   es erzwingt. Verbindungsfehler, abgewiesene Anmeldung und Zeitüberschreitung bleiben Fehler und zählen.
7. **Schutzmaßnahme in Quarantäne:** Endet ihr Auftrag in `QUARANTINED`, gleich warum, wird sie als blockiert gemeldet,
   außer für `iam`: Dort hat ein Zielobjekt genau einen Bedarf, eine eigene Schutzmaßnahme daneben gibt es nicht. Das
   schließt die zweite Lücke, auch für jede andere Ursache.

`iam` bleibt unverändert, auch sein `STOPPED` ohne `STOP`.

**Lastenheft:** Keine Änderung nötig. „Ausgeschöpfte Wiederholungen werden kontrolliert behandelt“ (f)) gilt weiter;
hier ist nichts wiederholt worden, weil nichts gesendet wurde. Eine Frist, in der ein Entzug wirken muss, nennt das
Lastenheft für die Provisionierung nicht. Dass begrenzt wiederholt und nach einer Frist eskaliert wird, verlangt es für
die Durchsetzung von Zugriffsentscheidungen
([LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) i)); auch dem
widerspricht das Warten nicht: Wiederholt ist nichts, weil nichts gesendet wurde, und gemeldet wird es nach fünf bis
etwa zehn Minuten.

## Geprüfte Abläufe

| Ablauf | Ergebnis |
|---|---|
| Jemand hält die Sperre 20 s | Versuche nach etwa 2, 4, 8, 16 und 32 s; der letzte gelingt. Keine Meldung |
| Jemand hält sie zwei Stunden | Meldung nach fünf bis etwa zehn Minuten; nach der Freigabe läuft der Entzug mit dem nächsten Versuch, höchstens fünf Minuten später |
| Mehrere Aufträge der Bibliothek zum selben Gerät, auch aus zwei Instanzen | Einer schreibt, die anderen warten; keiner verbraucht eine Wiederholung |
| Erster Teil eines `apply` geschrieben, dann belegt | Es gab ein `PROCEED`: `RECONCILING`, ein Versuch gezählt, wie heute |
| Belegt, danach Verbindung gestört | Der Fehler zählt als lesende Wiederholung; nach acht `QUARANTINED` |
| Neue Sollversion während des Wartens | Der wartende Auftrag ist überholt, der neue beginnt mit 2 s |
| Neustart oder andere Instanz | Der Beginn steht am Auftrag und bleibt |
| Entzug nach Bestätigung für einen gelesenen Stand (ADR-0205) | Wartet ebenso; ob der Stand noch gilt, prüft das Lesen unter der Sperre |

## Akzeptierte Grenzen

- **Ein ausgefallenes Ziel ist nicht gelöst.** Ist es nicht erreichbar, endet ein Auftrag weiter nach etwa vier Minuten
  in Quarantäne und braucht eine Entscheidung. Das sieht das Lastenheft ausdrücklich so vor
  ([LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) d)).
- Ein Connector, der entgegen seinem Vertrag jeden Fehler als belegt meldet, hält Aufträge auf. Metrik und Meldung
  zeigen es, die Bibliothek beendet es nicht.
- Entstehen laufend neue Sollversionen, beginnt die Zeit jeweils neu. Das gilt auch für die Meldung: Ändert sich die
  Ressource alle paar Minuten, wird eine wartende Schutzmaßnahme nie als blockiert gemeldet.
- Meldet ein Ziel die Belegung erst am schreibenden Aufruf, zählt jeder Fehlschlag weiter als Versuch, und der Auftrag
  endet nach acht in Quarantäne.
- Ein wartender Auftrag lässt sich nicht verwerfen, wie jeder in `RETRYABLE`. Er endet mit einer neuen Sollversion.

## Frage an den Operator

**Anforderung:** Keine. Das Lastenheft bleibt, wie es ist.

**Technik:** Ein Zielgerät ist gerade von jemand anderem gesperrt, und eine Änderung kann deshalb nicht geschrieben
werden. Soll der Auftrag warten und von selbst weiterlaufen, sobald das Gerät frei ist?

- **Ja (Empfehlung):** Der Auftrag versucht es spätestens alle fünf Minuten erneut und läuft, sobald das Gerät dabei
  frei ist, ohne dass jemand eingreift. Warten mehrere Aufträge auf dasselbe Gerät, kann einer dabei noch einmal warten
  müssen. Hält die Sperre an, wird das nach fünf bis etwa zehn Minuten gemeldet, bei einer Schutzmaßnahme als
  Sicherheitsproblem; die Metrik zeigt es ab fünf Minuten. Nachteil: Der Auftrag wartet so lange, wie das Gerät gesperrt
  ist; beenden muss das der Betreiber. Geräte, die eine Sperre erst beim Schreiben melden, sind nicht erfasst.
- **Nein:** Nach etwa vier Minuten bleibt der Auftrag liegen, auch wenn das Gerät danach frei wird. Jemand muss jeden
  einzelnen wieder anstoßen. Später nachzurüsten bräche die Schnittstelle für Open NET und Open PAM.

Mit der Annahme wird außerdem jede Schutzmaßnahme einer Fachdomäne außer der IAM-Provisionierung gemeldet, die in
Quarantäne endet.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — `RESUME` genügt | Nichts zu bauen | Ein Entzug bleibt liegen, obwohl das Gerät frei ist; eine Entscheidung je Auftrag |
| **B — `STOPPED` mit Grund, Wartezeit und Meldung (gewählt)** | Vorhandenes Ergebnis mit passender Zählweise; schließt zugleich das stille Warten | Zwei Angaben am Ergebnis, eine am Auftrag, eine Metrik |
| C — Neuer Fehlercode „Ziel belegt“ an `RETRYABLE`, behandelt wie `CONNECTOR_CONFIGURATION_INVALID` | Ein Connector meldet jede Störung gleich | Ein Code mehr in `blf-api` und seinen Listen; feste 300 s sind nach einer kurzen Belegung zu lang; `STOPPED` ohne `STOP` wartet weiter still |
| D — Entzüge nach vorübergehenden Fehlern ohne Höchstzahl | Hilft auch bei einem Ausfall | Jeder Fehler ließe sich endlos verdecken; Quarantäne nach ausgeschöpften Wiederholungen sagt das Lastenheft zu; Erweiterungen blieben trotzdem liegen |
| E — Der Connector nennt nur `retryAfter` | Geht schon heute | Höchstens 7 × 300 s, also 35 Minuten; ein kurz belegtes Gerät wartet dann unnötig |
| F — Warten mit Höchstdauer, danach Quarantäne | Kein endloses Warten | Dieselbe Lücke, nur später |

## Konsequenzen

- Positiv: Ein belegtes Gerät hinterlässt keine liegengebliebenen Aufträge.
- Negativ, akzeptiert: Alle wartenden Aufträge fragen das Gerät weiter, jeder höchstens alle fünf Minuten.
- Aufwand: zwei Felder an `STOPPED`, eines an `ProvisioningOrder`, eine Spalte, eine Metrik, zwei Vertragsfälle der
  Bibliothek, einer für Connectoren. Die Felder gehören in den ersten Signaturstand von `blf-provisioning-api`.
- Der Adapter von `iam` lässt beide Felder leer.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Warten ohne Zähler, Wartezeit, Meldung, Metrik | `PRV-CT-200` in `make contract-test` |
| Schutzmaßnahme in Quarantäne gemeldet | `PRV-CT-201` in `make contract-test` |
| `STOPPED` allein bei fremder Belegung | `PTC-CT-27` in den Vertragstests des Connectors |
| Signatur vor dem ersten Stand | `make port-signaturen-check` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen; maßgeblich ist seitdem ihr Text.

- Vergeben: Die Metrik `blf.provisioning.target.occupied.age` ist `SPEC-1004`.
- Gekürzt wegen der Zeilenlänge: In der Tabelle zu SPEC-677 Nr. 9 b) steht „außer für `iam` gilt e)“, ohne Änderung des
  Sinns.
- Form: `PTC-CT-27` steht in der Tabelle der Connectoren, die Fall und Orakel trennt; der Inhalt ist auf beide Spalten
  verteilt.

**SPEC-678 Nr. 1,** im Typ `WriteOutcome` statt `STOPPED`:

```text
STOPPED { reasonCode: Text?, retryAfter: Duration? }
```

Statt des Satzes „`STOPPED` heißt, dass er deshalb oder wegen einer eigenen Sperre anhielt und der Ausgang jedes
gesendeten Aufrufs bekannt ist.“:

> `STOPPED` heißt, dass er deshalb, für `iam` wegen einer eigenen Sperre oder für jede andere Fachdomäne wegen eines
> **belegten Ziels** anhielt und der Ausgang jedes gesendeten Aufrufs bekannt ist. Belegt ist das Ziel, wenn es das
> Schreiben nicht zulässt, solange ein anderer eine Sperre hält oder eigene Änderungen offen hat, auch ein anderes
> `apply`. Ein Verbindungsfehler, eine Zeitüberschreitung, eine abgewiesene Anmeldung oder ein fehlendes Recht ist keine
> Belegung. Sperren, die ein Schreiben im Ziel braucht, nimmt der Connector vor `beforeWrite` und gibt sie mit dem Ende
> des `apply` frei, auch nach `STOP` und nach einem Fehler. Offene Änderungen anderer verwirft er nie, und eine fremde
> Sperre bricht er nie. Ohne `STOP` nennt er außer für `iam` einen `reasonCode`; `retryAfter` nennt er nur, wenn das
> Ziel eine Wartezeit angibt. Nach `STOP` und für `iam` sind beide leer.

Der Satz zu `reasonCode` gilt unverändert auch hier.

**SPEC-677 Nr. 9 b),** Zeile „`STOPPED` ohne `STOP`“, Spalte „Ohne `PROCEED`“: „`RETRYABLE`, kein Zähler steigt; für
jede Fachdomäne außer `iam` gilt e)“. **Nr. 9 e),** neu:

> - e) **Belegtes Ziel,** außer für `iam`: Endet eine Übernahme ohne `PROCEED` mit `STOPPED` ohne `STOP`, wartet der
>   Auftrag in `RETRYABLE`, für jede Art und nie mit `QUARANTINED` als Folge. `waitingSince` hält den Beginn fest und
>   wird leer, sobald eine Übernahme anders endet oder der Auftrag ohne Übernahme `DISCARDED` wird. `code` ist
>   `CONNECTOR_RETRYABLE`, `reasonCode` der genannte Grund. Als Backoff nach SPEC-166 gilt die Zeit seit `waitingSince`,
>   mindestens die Anfangswartezeit; Jitter, `retryAfter` und Höchstwartezeit gelten wie dort. Ein Audit-Ereignis
>   entsteht mit dem Beginn und mit einem anderen Grund. Endet eine Übernahme so, wenn seit `waitingSince` mehr als die
>   Höchstwartezeit vergangen ist, meldet die Bibliothek das Warten je Beginn einmal mit `transition = TARGET_OCCUPIED`,
>   eine Schutzmaßnahme außerdem als `PROTECTIVE_MEASURE_BLOCKED`.

**SPEC-674 Nr. 3,** `ProvisioningOrder` erhält nach `visibleUntil` das Feld `waitingSince: Instant?`. Dazu:

> `waitingSince` ist gesetzt, solange der Auftrag auf ein belegtes Ziel wartet (SPEC-677 Nr. 9 e)); für `iam` ist es
> leer.

**SPEC-676 Nr. 3,** nach dem Satz „Dasselbe gilt für eine fachlich autorisierte Schutzmaßnahme, deren Wirkung …“:

> Dasselbe gilt außer für `iam`, wenn der Auftrag einer Schutzmaßnahme in `QUARANTINED` endet, gleich aus welchem Grund,
> je Übergang einmal und nicht neben einer Meldung desselben Übergangs nach einer anderen Regel.

**SPEC-679 Nr. 2,** in der Aufzählung der erfassten Vorgänge:

> das Warten auf ein belegtes Ziel über die Höchstwartezeit hinaus mit `transition = TARGET_OCCUPIED` und dem Grund als
> `cause`,

**SPEC-679 Nr. 3:** `blf_prov_order` führt `waiting_since`, leer ohne Warten.

**SPEC-681,** Auslöser von `PROTECTIVE_MEASURE_BLOCKED` ergänzt: „Auftrag in `QUARANTINED` (SPEC-676 Nr. 3); Warten auf
ein belegtes Ziel über die Höchstwartezeit hinaus (SPEC-677 Nr. 9 e))“.

**Metriken,** neue Zeile in §5; Kennung bei der Übernahme vergeben. Der Name kommt in die Liste der Momentwerte
(`gauge`):

| Signal | Attribute | Grenze |
|---|---|---|
| `blf.provisioning.target.occupied.age` (Sekunden seit dem frühesten `waitingSince` über alle Mandanten, 0 ohne wartenden Auftrag, SPEC-677 Nr. 9 e); Alarm über 300) | — | Keine Kennungen, Principals oder Werte |

**SPEC-682 Nr. 1 und Nr. 2:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-200` | e), f), i) | Fake-Connector liefert `STOPPED` ohne `STOP` mit deklariertem Grund; steuerbare Uhr, Jitter fest. Je ein Entzug, eine Erweiterung und eine Schutzmaßnahme. **Kurz:** frei nach 20 s: Übernahmen nach 2, 4, 8, 16 und 32 s, die letzte `VERIFIED`; `readRetries` und `attempts` vorher 0; ein Audit-Ereignis mit dem Grund, keine Meldung. **Lang:** mehr Übernahmen als beide Höchstzahlen zusammen: nie `QUARANTINED`, Abstand nie über 300 s; nach mehr als 300 s je Auftrag genau einmal `TARGET_OCCUPIED`, für die Schutzmaßnahme genau einmal `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; die Metrik zeigt das Alter und nach dem Ende 0. Danach frei: `VERIFIED` ohne Entscheidung. Quellobjekt während des Wartens gelöscht: `DISCARDED`, `waitingSince` leer, Metrik 0. Andere Instanz übernimmt: `waitingSince` gleich. `retryAfter` größer als der Backoff: Es gilt. Anderer Grund: ein weiteres Audit-Ereignis. **Abgrenzung:** nach einem `PROCEED` derselben Übernahme: `RECONCILING`, `attempts` steigt um eins. Danach `RETRYABLE` ohne `PROCEED`: `waitingSince` leer, `readRetries` steigt, nach der Höchstzahl `QUARANTINED`. Nicht deklarierter Grund: verworfen, sonst gleich. Fachdomäne `iam`: `waitingSince` leer, keine Meldung |
| `PRV-CT-201` | e), Negative (Fehler und Quarantäne) | Schutzmaßnahme, je eigener Lauf: `REJECTED`, erschöpfte lesende Wiederholungen, erschöpfte Versuche: `QUARANTINED` und genau einmal `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik. Wegen der Teile abgewiesen: ebenfalls genau einmal. Nach `RESUME` erneut in `QUARANTINED`: eine zweite Meldung. Gegenprobe: gewöhnlicher Entzug mit `REJECTED`: `QUARANTINED`, keine solche Meldung |
| `PTC-CT-27` | i) | Außer für `iam`, für jedes Ziel, das ein Schreiben wegen einer Sperre oder offener Änderungen anderer ablehnt; je Operation. **Belegt** durch eine fremde Sperre und in eigenem Lauf durch fremde offene Änderungen, je über jeden Schreibweg des Ziels: `STOPPED` mit deklariertem Grund, `beforeWrite` nicht gerufen, Ziel unverändert, die fremden Änderungen und die fremde Sperre bestehen weiter. Kann der Connector die Belegung an diesem Ziel vor dem schreibenden Aufruf weder feststellen noch durch eine eigene Sperre ausschließen, ist `beforeWrite` genau einmal gerufen, alles andere gleich; der Nachweis nennt das. Nach `STOP` und nach einem Fehler vor dem Schreiben kann ein anderer sofort sperren. Danach freigegeben: Derselbe Aufruf ist `APPLIED`. **Nicht belegt:** Verbindung abgelehnt, Zeitüberschreitung, Anmeldung abgewiesen, Recht fehlt: nie `STOPPED` |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Das Warten zählt als lesende Wiederholung | `PRV-CT-200` |
| Allein Entzüge warten ohne Zähler | `PRV-CT-200` |
| Die Wartezeit ist fest 300 s; sie wächst über 300 s (je eine) | `PRV-CT-200` |
| Keine Meldung; Meldung je Übernahme; Meldung sofort (je eine) | `PRV-CT-200` |
| Die Schutzmaßnahme wird beim Warten nicht als blockiert gemeldet | `PRV-CT-200` |
| `waitingSince` beginnt mit jeder Übernahme neu; überdauert ein anderes Ergebnis (je eine) | `PRV-CT-200` |
| `waitingSince` bleibt nach `DISCARDED` ohne Übernahme stehen | `PRV-CT-200` |
| `STOPPED` nach `PROCEED` wartet ohne Zähler | `PRV-CT-200` |
| Die Regel gilt auch für `iam` | `PRV-CT-200` |
| Eine Schutzmaßnahme in `QUARANTINED` wird nicht gemeldet; ein gewöhnlicher Entzug wird als solche gemeldet (je eine) | `PRV-CT-201` |
| Abweisung wegen der Teile meldet zweimal | `PRV-CT-201` |
| Der Connector verwirft fremde Änderungen; bricht die fremde Sperre (je eine) | `PTC-CT-27` |
| Der Connector meldet eine abgelehnte Verbindung als `STOPPED` | `PTC-CT-27` |
| Der Connector sperrt erst nach `beforeWrite` | `PTC-CT-27` |
| Der Connector hält seine Sperre nach `STOP` oder einem Fehler | `PTC-CT-27` |
| Der Connector meldet eine erst beim Schreiben erkannte Belegung als `RETRYABLE` | `PTC-CT-27` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

`STOPPED`, `readRetries`, `attempts`, `RETRIES_EXHAUSTED`, `PROVISIONING_MAX_READ_RETRIES`, `PROVISIONING_BACKOFF`,
`retryAfter`, `CONNECTOR_CONFIGURATION_INVALID`, `PROTECTIVE_MEASURE_BLOCKED`, `RESUME`, „wenn keiner offen ist“,
„Sammel-Wiederaufnahme“, `transition`, `gauge`, „ausgeschöpfte Wiederholungen“, „eskaliert“ in Lastenheft, Spezifikation
und ADRs. Gelesen:

| Stelle | Ausgang |
|---|---|
| `SPEC-119` Nr. 3, `SPEC-165`, `SPEC-166`, `SPEC-210` | unverändert; die Regel verweist auf Anfangs- und Höchstwartezeit |
| `SPEC-450` Nr. 6 g), `SPEC-674` Nr. 4 | unverändert; `STOPPED` für `iam` |
| `SPEC-674` Nr. 3 | ein Feld |
| `SPEC-676` Nr. 3 | Meldung in Quarantäne ergänzt |
| `SPEC-677` Nr. 2 a), Nr. 5, Nr. 7 und Nr. 9 | Nr. 9 ergänzt; die Regeln für wartende Aufträge mit anderem Grund bleiben |
| `SPEC-678` Nr. 1 und 2 | Nr. 1 ergänzt; `reasonCodes` trägt den Grund |
| `SPEC-679` Nr. 1 bis 3, `SPEC-681`, `SPEC-682` | Nr. 2 und 3, ein Auslöser und Fälle ergänzt |

Ergänzte Listen: Vorgänge des Audits (`SPEC-679` Nr. 2), Metriken (§5) und Momentwerte, Auslöser in `SPEC-681`. Ein
neuer Fehlercode entsteht nicht. `PRV-CT-144` prüft weiter, dass bei `STOPPED` ohne `STOP` kein Zähler steigt.

## Trigger für Re-Evaluierung

- Eine Fachdomäne oder ein Betreiber meldet Entzüge, die nach einem Ausfall des Ziels in Quarantäne liegen blieben.
  Dann ist Alternative D mit dem Lastenheft vorzulegen.
- Ein Connector meldet eine Störung als Belegung, obwohl `PTC-CT-27` bestanden ist.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine Frage von Open NET. Befunde des Reviews gemeinsam mit
  dem Entwurf der Spezifikation eingearbeitet.
- 2026-12-23: `Accepted` durch den Operator.
