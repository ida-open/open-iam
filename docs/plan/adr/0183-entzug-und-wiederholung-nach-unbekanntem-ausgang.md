# ADR-0183: Entzug und Wiederholung nach unbekanntem Ausgang

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) Entscheidung Nr. 4 allein im Halbsatz
„ohne Garantie sperrt ein unbekannter Ausgang die Ressource bis zur manuellen Entscheidung“, soweit er Entzüge und die
Wiederholung desselben Auftrags erfasst. Alles Übrige der ADR-0120 gilt fort.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), l),
[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f), g),
[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) i), p), q),
[ADR-0169](0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md) — bleiben: Die Schreibsperre endet weiter allein
mit dem dort verlangten Nachweis; welcher Entzug neben ihr läuft, entscheiden sie nicht

**Schärft:**
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 1 e),
Nr. 2 d), Nr. 3 und Nr. 7 a),
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 4, [SPEC-119](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
Nr. 3,
[SPEC-138](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation)
Nr. 5, `SPEC-137` Nr. 11 c) (4), `SPEC-225` Nr. 3, `SPEC-450` Nr. 2 g) (1), `SPEC-451` Nr. 3,
[SPEC-453](../../../spec/specification.md#spec-453--zielkonfiguration-und-wahl-des-connectors) Nr. 1, `SPEC-220`,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek),
[ARC-222](../../../spec/architecture.md#arc-222)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Endet ein Schreibaufruf mit einem Timeout, kann er im Ziel noch wirken. `SPEC-677` Nr. 3 sperrt die Ressource dann für
jeden Aufruf, auch für Entzüge, bis eine Höchstdauer der Spätwirkung (`lateEffectBound`) abgelaufen ist. Für Keycloak
ist keine festgelegt. Ohne sie bliebe nach dem Umzug von `iam` auf die Bibliothek jedes betroffene Konto dauerhaft
gesperrt, auch gegen eine Sicherheitssperre. Heute liest `iam` und wiederholt sofort. Dabei bleibt aber unbemerkt, wenn
ein alter Aufruf später ein entzogenes Recht zurückbringt.

**Was das Lastenheft sagt:**

- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) sperrt „weitere
  Schreibzugriffe“, „bis eine sichere Fortsetzung nachgewiesen ist“, und eine Schutzmaßnahme hebt das nicht auf. f)
  erlaubt eine Wiederholung, wenn eine doppelte Wirkung durch nachgewiesene Fähigkeiten des Ziels ausgeschlossen ist.
- [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) verlangt für `iam`, dass Entzüge trotz eines
  gescheiterten anderen Teils laufen. Die Ausnahmen dort nennen den unbekannten Ausgang nicht. q) sagt gegenüber einem
  verspäteten Aufruf an gemeinsamen Zielobjekten nichts zu.
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) erhält diese Zusagen.
- [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f)
  zählt die Wege einer sicheren Wiederholung abschließend auf. Bei `CONVERGENT_SET` setzt der Weg den Ablauf der
  Höchstdauer voraus, auch für denselben Auftrag. g) stellt das jeder Fachdomäne bereit.
- Die ersten beiden Stellen zusammen lassen offen, was mit einem Entzug geschieht, wenn der ungeklärte Aufruf ein Recht
  gegeben haben kann.

**Technik oder Zusage,** je Fall:

| Fall | Braucht das Lastenheft einen Satz? |
|---|---|
| Derselbe Auftrag sendet dieselbe Änderung noch einmal | **Ja.** Setzt jeder Aufruf einen festen Zustand, ist die doppelte Wirkung ausgeschlossen; [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f) verlangt trotzdem den Ablauf der Höchstdauer |
| Entzug, während allein ein anderer Entzug ungeklärt ist | **Ja.** Beide Reihenfolgen enden gleich; [LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f) lässt den zweiten Entzug trotzdem warten |
| Entzug, während ein Aufruf ungeklärt ist, der ein Recht geben kann | **Ja.** Der späte Aufruf kann den Entzug zurücknehmen. e) und „Boundary (Schutzmaßnahme)“ lassen ihn heute warten |

Die Sätze sind eine eigene Änderung des Lastenhefts und unten getrennt vorgelegt.

## Kann ein verspäteter Aufruf ausgeschlossen werden?

Gelesen im Quelltext von Keycloak, Tag 26.8.2 (die gepinnte Fassung), und in `KeycloakTarget.kt`:

| Weg | Ergebnis |
|---|---|
| Versionsstand lesen und bedingt schreiben | Nein. Die Schnittstelle für Benutzer (`UserResource`) wertet weder ETag noch `If-Match` aus. Ein gelesener Stand zeigt, was gewirkt hat, nie, dass nichts mehr kommt |
| Verbindung abbrechen | Kein Beleg. Der Connector hört nach 30 s auf zu warten; dass der Server dann abbricht, ist nicht zugesagt |
| Ablauf des Tokens | **Ja, für die Wartezeit vor der Bearbeitung.** Der Server prüft das Token erst bei der Bearbeitung und weist ein abgelaufenes ab (`AdminRoot`, `AuthenticationManager.verifyIdentityToken`, `JsonWebToken.isExpired`). Das gilt auch, wenn eine Warteschlange oder ein Proxy den Aufruf hält |
| Zeitgrenze der Transaktion | **Ja, für die Bearbeitung.** Die Transaktion beginnt vor der Prüfung des Tokens; ihre Grenze ist `transaction-default-timeout`, im Standard 5 Minuten |

Die Höchstdauer ist damit herleitbar: **Lebensdauer des Access Tokens plus Zeitgrenze der Transaktion**, dazu ein
Zuschlag für abweichende Uhren der Serverknoten und für einen gerade laufenden Commit. Beide Werte stellt der Betreiber
am Server ein; der Connector kann die Zeitgrenze mit seinen Rechten nicht lesen. Deshalb nennt der Betreiber die Summe.

**Annahmen:** Eine Transaktion über der Zeitgrenze wird nicht mehr festgeschrieben (Verhalten des Transaktionsmanagers,
nicht am laufenden Server erprobt); der Realm speichert Benutzer nicht in einem angebundenen Verzeichnis, das eigene
Zeitgrenzen hat. Hält eine davon nicht, muss der Betreiber einen größeren Wert nennen. Läuft ein Aufruf trotzdem später,
findet ihn erst die Drift-Prüfung, wie heute.

## Entscheidung

Wir wählen **Entzüge sofort zu senden und erst nach Ablauf der Höchstdauer als bestätigt zu werten, denselben Auftrag
sofort wiederholen zu lassen und allein andere Änderungen warten zu lassen**.

1. **Maßstab ist, was der ungeklärte Aufruf noch anrichten kann.** Die Sperre führt jeden offenen Aufruf und ob er
   allein etwas entfernt. Im Zweifel gilt er als gebend.
2. **Entzug.** Er läuft sofort, wenn seine Wiederholung belegt wirkungsgleich ist. Sind allein entfernende Aufrufe
   offen, ist er nach dem Lesen `VERIFIED`. Sonst bleibt er offen, bis die Höchstdauer vorbei ist und ein weiteres Lesen
   ihn bestätigt. Kam das Recht zurück, wird es erneut entzogen.
3. **Derselbe Auftrag.** Er wiederholt nach dem Lesen, was noch fehlt, sofort. Das ist das heutige Verhalten von `iam`.
4. **Alles andere wartet:** eine Erweiterung oder neutrale Änderung eines anderen Auftrags bis zum Ablauf.
5. **Angabe des Betreibers.** Die Höchstdauer ist eine Angabe je Ziel in der Zielkonfiguration, ohne Standardwert.
6. **Fehlt die Angabe,** laufen Entzüge und die Wiederholung desselben Auftrags trotzdem. Ein Entzug neben einem
   möglicherweise gebenden Aufruf bleibt offen und wird wiederholt nachgelesen, höchstens alle 300 s. Eine andere
   Erweiterung dieses Kontos wartet, bis der Betreiber die Angabe nachträgt; sie gilt auch für schon offene Aufrufe. Der
   Bericht der Initialisierung nennt das Ziel. Der Ausweg ist immer die Angabe selbst: Wer die genaue Dauer nicht
   kennt, nennt eine reichlich große, etwa einen Tag. Sie kostet nur Wartezeit, nie Sicherheit.
7. **Alle Fachdomänen.** Die Regeln stehen in der Bibliothek. Für `iam` ist der Entzug schon als wiederholbar
   festgelegt (`SPEC-137` Nr. 11 c) (4)). Eine andere Fachdomäne braucht dafür den bestandenen Vertragsfall ihres
   Connectors; ohne ihn bleibt es bei Sperre und Meldung.
8. **Aufträge aus der Zeit vor der Bibliothek** mit unbekanntem Ausgang zählen als gebend, ihre Frist beginnt mit der
   Übertragung. Ihre Entzüge laufen nach 2. sofort.
9. **Entferntes Ziel.** Dort läuft kein Auftrag mehr, der den Ausgang klären könnte. Für die Prüfung auf Überschneidung
   zählt allein, ob der Aufruf noch wirken kann: Mit dem Ende seiner Frist ist der Bereich frei, ohne Lesen. Fehlte die
   Angabe, trägt der Betreiber sie auch für ein entferntes Ziel in der Zielliste nach; eine Bindung und Zugangsdaten
   braucht er dafür nicht.

**Folge für `iam` gegenüber heute:** Entzüge und Wiederholungen laufen gleich schnell. Neu ist das Nachlesen eines
Entzugs. Langsamer wird allein ein **neues** Recht für ein Konto kurz nach einem Timeout: Es wartet bis zum Ablauf der
Höchstdauer, im Standard von Keycloak gut 5 Minuten, ohne die Angabe bis zu deren Nachtrag.

**Folge ohne die Angabe:** Ein Entzug oder Deaktivieren neben einem gebenden offenen Aufruf wird ausgeführt, aber nie
bestätigt. Eine Identität mit einem solchen Konto lässt sich bis zum Nachtrag nicht löschen (`SPEC-125` i)), und der
Bereich eines entfernten Ziels bleibt belegt. Das gilt nach dem Upgrade für jedes Ziel, bis der Betreiber die Angabe
macht. Er vermeidet es ganz, wenn schon die Zielliste der neuen Komposition die Angabe trägt; der Nachtrag wirkt auch
für Aufrufe, die schon offen sind.

**Geprüfte Abläufe:**

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Rolle geben, Timeout, danach Rolle entziehen; der alte Aufruf wirkt nach dem Entzug | sofort entzogen, nach dem Lesen erneut entzogen, `VERIFIED` erst nach der Frist | `PRV-CT-130` |
| Anlage mit Timeout, danach Sicherheitssperre; das Lesen findet nichts | nicht `VERIFIED`; erscheint das Konto, wird es deaktiviert | `PRV-CT-130` |
| Deaktivieren mit Timeout, Lesen zeigt es deaktiviert | sofort `VERIFIED` | `PRV-CT-131` |
| Rolle geben, Timeout ohne Wirkung, gleicher Auftrag | sofort wiederholt, `VERIFIED`, der späte Aufruf ändert nichts | `PRV-CT-131` |
| Entzug mit Timeout, danach dieselbe Rolle neu | wartet bis zur Frist, sonst nähme der alte Aufruf sie wieder weg | `PRV-CT-131` |
| Connector schreibt Listen als Ganzes, Entzug mit Timeout, danach zweiter Entzug | der erste zählt als gebend, weil er die alte Liste mitschreibt; der zweite wird nachgelesen | `PRV-CT-130` |
| Keine Angabe des Betreibers | Entzug läuft und wird nachgelesen, Erweiterung wartet, nach dem Nachtrag läuft sie ohne Entscheidung einer Person | `PRV-CT-132` |
| Worker endet nach dem Senden ohne Ergebnis, danach Entzug | der Aufruf ist gespeichert; `VERIFIED` erst nach der Frist ab der Übernahme | `PRV-CT-130` |
| Ziel entfernt, während ein Aufruf offen ist | der Bereich ist mit dem Ende der Frist frei | `PRV-CT-79` |
| Jüngerer Auftrag, während der ältere einen offenen Aufruf hat | der ältere endet nach einem Lesen, der offene Aufruf bleibt an der Sperre | `PRV-CT-130` |

## Fragen an den Operator

**1. Lastenheft (eigene Freigabe, zwei Teile).**

- a) Darf ein Entzug sofort laufen, obwohl ein früherer Aufruf noch ungeklärt ist, wenn er erst als bestätigt gilt,
  sobald dieser ihn nicht mehr zurücknehmen kann? **Empfehlung: ja.** Lehnt der Operator ab, warten Entzüge bis zum
  Ablauf der Höchstdauer (Option A); ohne Angabe des Betreibers bleiben sie dann liegen. Der Widerspruch zu
  [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) bliebe offen, und die Entscheidung Nr. 2, Nr. 6
  und Nr. 8 wäre anzupassen.
- b) Darf derselbe Auftrag dieselbe Änderung nach dem Lesen sofort wiederholen? **Empfehlung: ja.** Lehnt der Operator
  ab, wartet auch er bis zum Ablauf der Höchstdauer, `iam` wird bei jedem Timeout langsamer als heute, und die
  Entscheidung Nr. 3 und Nr. 6 wäre anzupassen.

**2. Technik (diese ADR).** Annahme mit der Angabe des Betreibers je Ziel. **Empfehlung: ja.** Sie gilt damit als
Nachweis nach [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f), weil sie aus
zwei Einstellungen des Servers folgt. Zu wissen ist dabei: Es gibt keinen Standardwert. Solange der Betreiber die Angabe
nicht macht, wird ein Deaktivieren neben einem gebenden offenen Aufruf zwar ausgeführt, aber nie bestätigt, und die
Identität lässt sich nicht löschen. Das betrifft nach dem Upgrade jedes Ziel ohne Angabe. Eine Bestätigung im Einzelfall
ist geprüft und nicht gewählt (Option E): Sie verlangt dasselbe Wissen wie die Angabe, nur je Konto neu.

### Vorschlag für das Lastenheft

[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), letzter Satz, statt „Eine
Schutzmaßnahme hebt diese technische Sperre nicht auf; nicht ausführbare Schutzmaßnahmen werden als Sicherheitsproblem
gemeldet.“:

> Eine Schutzmaßnahme hebt diese technische Sperre nicht auf. Ein Entzug, der keinen Zugang erweitert und dessen
> Wiederholung nachweislich keine weitere Wirkung hat, wird trotz der Sperre sofort ausgeführt; er gibt keine andere
> Änderung frei. Kann der ungeklärte Aufruf ihn noch zurücknehmen, gilt der Entzug nicht als verifiziert und wird, wenn
> nötig, wiederholt, bis das ausgeschlossen ist. Nicht ausführbare Schutzmaßnahmen werden als Sicherheitsproblem
> gemeldet.

Akzeptanzkriterien dort:

- „Boundary (Konkurrenz)“: „sperrt weitere Schreibzugriffe“ wird „sperrt weitere Schreibzugriffe außer Entzügen nach
  e)“.
- „Boundary (verspätete Wirkung)“: „Bleibt weiteres Schreiben gesperrt“ wird „Bleibt weiteres Schreiben außer Entzügen
  nach e) gesperrt“, und „ohne Nachweis erfolgt kein weiterer Schreibaufruf“ wird „ohne Nachweis erfolgt sonst kein
  weiterer Schreibaufruf“.
- „Boundary (Schutzmaßnahme)“, letzter Satz: „Bei technisch ungewissem Ausgang bleibt die Schreibsperre bestehen; ein
  Entzug, der nicht nach e) ausgeführt werden kann, wird gemeldet.“
- Neu: „**Boundary (Entzug nach unbekanntem Ausgang):** Gegeben: Ein Aufruf, der ein Recht herstellt, endete ohne
  Antwort und kann noch wirksam werden, und die Wiederholung eines Entzugs hat im Ziel nachweislich keine weitere
  Wirkung. Wenn: Das Recht danach entzogen wird und der erste Aufruf erst nach dem Entzug wirkt. Dann: Ist der Entzug
  sofort ausgeführt, gilt aber nicht als verifiziert; das zurückgekehrte Recht wird erneut entzogen, und verifiziert ist
  der Entzug erst, wenn der erste Aufruf nicht mehr wirken kann.“

[LH-FA-63](../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) f), nach Weg (3), vor
„Eine fehlende Schlüsselgarantie“:

> Den Ablauf von `lateEffectBound` setzen nicht voraus: ein Entzug nach
> [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) und bei nachgewiesenem
> `CONVERGENT_SET` die Wiederholung desselben Inhalts, soweit er noch fehlt, durch denselben Auftrag nach erneutem
> Lesen, solange kein Aufruf eines anderen Auftrags ungeklärt ist. Beide geben keine andere Änderung frei.

Neues Kriterium dort:

> **Boundary (Wiederholung vor Ablauf):** Gegeben: Ein Aufruf endete ohne Antwort, `CONVERGENT_SET` ist nachgewiesen,
> `lateEffectBound` ist nicht abgelaufen oder nicht angegeben, und kein Aufruf eines anderen Auftrags ist ungeklärt.
> Wenn: Der Worker liest und der Zielzustand vom freigegebenen Soll abweicht. Dann: Sendet derselbe Auftrag denselben
> Inhalt, soweit er noch fehlt, sofort erneut, und eine Änderung eines anderen Auftrags wartet, außer einem Entzug nach
> [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e).

[LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) ändert sich nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Alles wartet, bis die vom Betreiber genannte Höchstdauer vorbei ist | Kein Satz im Lastenheft; einfachste Regel | Eine Sicherheitssperre wirkt nach einem Timeout erst gut 5 Minuten später; widerspricht [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) für `iam`; ohne Angabe bleibt der Entzug liegen |
| B — `iam` liest und wiederholt sofort wie heute | Nichts verlangsamt sich, keine Angabe nötig | Ein zurückgekehrtes Recht bleibt bis zur Drift-Prüfung (Standard 24 Stunden) unbemerkt, obwohl der Auftrag `VERIFIED` ist; braucht eine weiter gehende Ausnahme im Lastenheft |
| C — Keine Garantie, dauerhafte Sperre | Kein verspäteter Aufruf trifft auf eine neue Änderung | Nach einem Timeout bleibt das Konto gesperrt, auch gegen Entzüge; `KC-E2E-004` und `KC-E2E-009` scheitern |
| **D — Entzüge und Wiederholung sofort, Entzug nachlesen, anderes wartet (gewählt)** | Kein Zugang bleibt wegen eines Timeouts offen; ein zurückgekehrtes Recht wird bemerkt; `iam` bleibt für Entzüge und Wiederholungen so schnell wie heute | Ein Satz im Lastenheft; eine Angabe je Ziel; neue Rechte warten kurz; die Sperre führt mehr als einen Aufruf |
| E — wie D, dazu bestätigt eine berechtigte Person im Einzelfall auditiert, dass ein Aufruf nicht mehr wirkt | Löst ein einzelnes Konto ohne neuen Start der Komposition | Wer das weiß, kann auch die Höchstdauer nennen, und die gilt für alle Konten und künftige Aufrufe; nach einem Ausfall wäre jedes Konto einzeln zu bestätigen; eine irrige Bestätigung lässt ein zurückgekehrtes Recht unbemerkt; ein neuer Vorgang im öffentlichen Port |

## Konsequenzen

- Positiv: Ein Entzug hängt nie an der Angabe des Betreibers.
- Negativ, akzeptiert: Nennt der Betreiber einen zu kleinen Wert, kann ein später Aufruf unbemerkt bleiben, bis die
  Drift-Prüfung ihn findet. Ist das Ziel entfernt und sein Bereich schon neu vergeben, trifft die Wirkung den neuen
  Verwalter; bemerken kann sie allein dessen Bestandsaufnahme. Die Bibliothek kann den Wert nicht prüfen; die
  Betreiberanleitung nennt die Rechnung.
- Negativ, akzeptiert: Ohne Angabe bleibt ein Entzug neben einem gebenden Aufruf offen und wird dauerhaft nachgelesen,
  höchstens ein Lesen je 300 s und Konto.
- Negativ, akzeptiert: Ohne Angabe lässt sich eine Identität mit einem solchen Entzug nicht löschen, und der Bereich
  eines entfernten Ziels bleibt belegt. Beides endet mit dem Nachtrag.
- Negativ, akzeptiert: Nach einem Restore kennt der Stand Aufrufe nicht, die nach der Sicherung gesendet wurden. Nimmt
  ein solcher Aufruf einen Entzug zurück, findet das erst die Drift-Prüfung.
- Folgepflicht: Betreiberanleitung mit der Rechnung für Keycloak, der Angabe als Schritt des Upgrades und dem Nachtrag
  für ein entferntes Ziel; je Connector-Familie die Festlegungen aus dem Abschnitt
  „Festlegung je Connector-Familie“.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Testkit | `PRV-CT-130` bis `PRV-CT-132`, `PRV-CT-113` erweitert, `PTC-CT-15`; `PRV-CT-57` und `PRV-CT-79` angepasst; `PRV-CT-06`, `PRV-CT-53` bis `PRV-CT-56` und `PRV-CT-99` bleiben | `make test` |
| Integration Keycloak | `PTC-CT-15` am Ziel | `make integration-test-open-iam-connector-keycloak` |
| E2E | `KC-E2E-004`, `KC-E2E-009` unverändert | `make keycloak-e2e-embedded` |

## Entwurf der Spezifikation

**SPEC-677 Nr. 3,** der erste Satz („Endet ein Schreibaufruf … beginnt einen Schreibaufruf.“) wird:

> Endet ein Schreibaufruf ohne bekannten Ausgang (Timeout, Abbruch, `UNKNOWN`), trägt die Ressource `WriteLock {
> resourceId, calls: List<OpenCall> }` mit `OpenCall { orderId, endedAt: Instant?, removesOnly: Boolean }`. Solange
> `calls` nicht leer ist, beginnt kein Auftrag der Ressource, auch kein neuerer und keine Schutzmaßnahme, einen
> Schreibaufruf außer nach d) und e). `removesOnly` ist wahr, wenn der Aufruf nach Nr. 1 allein einschränkt und nichts
> anderes mitschreibt, auch keine unveränderten Werte oder Mitglieder. Bei `iam` ist es wahr, wenn die Zielvorgabe des
> `apply` allein Entzüge verlangte und der Connector das belegt (SPEC-674 Nr. 4). Im Zweifel ist es falsch. Der Eintrag
> wird vor dem Senden mit `removesOnly` und dem Wert von `lateEffectBound` gespeichert und nach einem bekannten Ausgang
> entfernt. Endet der Worker ohne Ergebnis, ist `endedAt` der Zeitpunkt, zu dem ein Worker den Auftrag nach Ablauf der
> Lease übernimmt; bis dahin hat der Aufruf keine Frist. Den Auftrag, der gerade sendet, sperrt sein eigener Eintrag
> nicht.

Buchstabe **c)** wird:

> c) `CONVERGENT_SET`: Jeder Aufruf setzt einen festen Zustand, und eine Wiederholung desselben Aufrufs hat keine
> weitere Wirkung. Die **Frist** eines offenen Aufrufs endet `lateEffectBound` nach `endedAt`, bei verzögerter
> Sichtbarkeit (SPEC-138 Nr. 5) zusätzlich `TARGET_VISIBILITY_WINDOW` später. Ein Lesen nach der Frist klärt ihn.
> Entspricht der Zustand dann dem freigegebenen Soll, wird ohne erneutes Schreiben verifiziert; sonst setzt der Worker
> unter allen Schreibprüfungen ohne weitere Freigabe fort. Ein Lesen davor klärt ihn nicht. Fehlt `lateEffectBound`, hat
> der Aufruf keine Frist. Ein Auftrag, der allein deshalb wartet, geht ohne Versuchsverbrauch mit `WRITE_LOCKED` nach
> `RETRYABLE`, bis zum Ende der Frist, ohne Frist je für die Höchstwartezeit nach SPEC-166, nie nach `QUARANTINED`;
> Audit und Meldung entstehen einmal.

Danach kommen hinzu:

> d) **Derselbe Auftrag:** Gehören alle offenen Aufrufe zum selben Auftrag und gilt `CONVERGENT_SET`, sendet er nach dem
> Lesen erneut, was noch fehlt, ohne die Frist abzuwarten, bei einer Fachdomäne außer `iam` allein Aufrufe gleichen
> Inhalts.
> e) **Entzug:** Ein einschränkender Auftrag und der einschränkende Teil eines gemischten beginnen ihre Aufrufe trotz
> der Sperre, wenn für ihre Operationen `PTC-CT-15` bestanden ist. Für `iam` folgt das aus SPEC-137 Nr. 11 c) (4). Alle
> übrigen Prüfungen nach Nr. 2 gelten. Der Entzug gibt keine andere Änderung frei, und ein Nachweis für den früheren
> Aufruf, die frühere Umsetzung oder das frühere Konto ist für ihn nicht nötig.
> f) **Bestätigung:** Bestätigt das Lesen den Teil eines Auftrags nach d) oder e), ist er `VERIFIED`, wenn kein offener
> Aufruf diesen Teil zurücknehmen kann: bei d) immer, bei e), wenn alle offenen Aufrufe `removesOnly` tragen. Sonst
> bleibt er in `RECONCILING` und liest erneut, spätestens nach jeder Höchstwartezeit nach SPEC-166 und nach dem Ende der
> letzten Frist. Zeigt ein Lesen das Entzogene wieder, sendet er den Entzug erneut. Dass das Ziel nichts zeigt, etwa
> nach einer Anlage mit unbekanntem Ausgang, genügt vorher ebenso wenig. Dieses erneute Lesen zählt weder als Versuch
> noch als lesende Wiederholung; ein gescheitertes Lesen und ein erneuter Schreibaufruf zählen wie sonst.
> g) **Ende:** Ein geklärter Aufruf verlässt `calls`, und `outcomeUnknown` seines Auftrags wird falsch. Ist kein Auftrag
> offen, stellt das spätestens der Vorab-Abgleich des nächsten fest. Ein Auftrag darf enden, bevor sein Aufruf geklärt
> ist; der Aufruf bleibt in `calls`. Wird `lateEffectBound` nachgetragen oder geändert, gilt für jeden offenen Aufruf
> der größere aus dem Wert beim Aufruf und dem aktuellen. Wird die Angabe entfernt, gilt für offene Aufrufe der Wert
> beim Aufruf weiter.

„Fehlt ein Nachweis sicherer Fortsetzung, bleibt die Ressource gesperrt …“ beginnt mit „Fehlt ein Nachweis sicherer
Fortsetzung und gilt weder c) noch e), …“. Der letzte Satz des Absatzes zum Aufrufkontext wird:

> Solange die Ressource gesperrt ist, bleibt ein einschränkender Auftrag ohne den Beleg nach e) ohne Schreibaufruf; die
> Sicherheitsmeldung nach SPEC-676 Nr. 3 gilt.

Nach „insbesondere bei unbekanntem früherem Kontext“: „(für Aufträge aus der Zeit vor der Bibliothek gilt SPEC-674 Nr. 4
d))“. Der Aufrufkontext gilt je Eintrag in `calls`.

**SPEC-677 Nr. 1 e),** nach „auch weil die Lease vorher abläuft, gilt Nr. 3“: „; der ältere geht nach einem Lesen nach
`DISCARDED`, und sein Aufruf bleibt in `calls`“. **Nr. 2 d):** „Schreibsperre der Ressource (Nr. 3), außer in den Fällen
Nr. 3 d) und e),“. **Nr. 7 a),** nach „ändert kein Lesen einen Stand“: „, außer mit dem Ende eines Auftrags in
`VERIFIED` nach Nr. 3 f)“.

**SPEC-674 Nr. 4,** nach „der die Garantien nach SPEC-678 Nr. 2 aus SPEC-137 und SPEC-138 meldet“, als eigene Sätze nach
der Aufzählung:

> `retrySafety` ist `CONVERGENT_SET`, wenn die Vertragsfälle der Familie belegen, dass jeder schreibende Aufruf einen
> Teil der Zielvorgabe setzt und seine Wiederholung keine weitere Wirkung hat, auch die einer Anlage; sonst `NONE`.
> `lateEffectBound` ist die Angabe der Zielkonfiguration (SPEC-453 Nr. 1); sie gilt je Ziel. Das Sichtbarkeitsfenster
> nach SPEC-138 Nr. 5 ist diese Frist nicht: Es misst, wann eine Wirkung sichtbar wird. Fehlt die Angabe bei
> `CONVERGENT_SET`, nennt der Bericht der Initialisierung die Bindung mit `CAPABILITY_MISSING` (`bindingFindings`,
> SPEC-428 Nr. 1); sie bleibt `ACTIVE`. Für `removesOnly` belegt die Familie, dass sie einen Entzug sendet, ohne
> bestehende Werte oder Zuordnungen mitzuschreiben.

**SPEC-674 Nr. 4 b),** am Ende der Regel zur entfernten Bindung („… oder `outcomeUnknown` trägt.“):

> Ein offener Aufruf zählt dabei bis zum Ende seiner Frist (SPEC-677 Nr. 3 c)), auch ohne Auftrag und ohne Lesen; ohne
> Frist, bis er geklärt ist. Für die Überschneidung hat jeder offene Aufruf eine Frist, für dessen Ziel eine Angabe
> besteht, auch bei `NONE` und aus der Zeit vor der Bibliothek; zum Schreiben berechtigt sie dort nicht. Gespeichert ist
> das späteste Ende; fehlt einem Aufruf die Frist, ist keines gespeichert. Nennt die Zielliste das entfernte Ziel
> mit `lateEffectBound`, gilt die Angabe auch für dessen offene Aufrufe; `checkBindings` schreibt das Ende danach fort.
> `outcomeUnknown` des Auftrags bleibt dabei bestehen (SPEC-357 Nr. 4 g)).

**SPEC-674 Nr. 4 d),** anfügen:

> Trägt ein übertragener Auftrag, gleich in welchem Zustand, `outcomeUnknown`, führt die Übertragung für ihn einen
> offenen Aufruf nach SPEC-677 Nr. 3 mit `removesOnly = false` und dem Zeitpunkt der Übertragung als `endedAt`; ob der
> Ausgang inzwischen geklärt war, unterscheidet der Bestand nicht. Mehrere Aufträge einer Ressource ergeben mehrere
> Einträge, und die Sperre endet mit dem letzten. Als Aufrufkontext gilt die eingebundene Umsetzung, sofern ihre
> Nachweise nach SPEC-678 Nr. 2 Aufrufe der vorherigen Fassung einschließen. Schließen sie diese nicht ein, hat der
> Aufruf keine Frist,
> d) gilt für ihn nicht, und der Bericht nennt die Bindung mit `CAPABILITY_MISSING`. Entzüge laufen in jedem Fall nach
> SPEC-677 Nr. 3 e).

**SPEC-453 Nr. 1:** `TargetConfiguration` erhält `lateEffectBound: Duration?`. Dazu:

> `lateEffectBound` ist die Höchstdauer, nach der ein vom Connector aufgegebener Aufruf in diesem Ziel sicher nicht mehr
> wirkt. Der Betreiber sichert sie zu; sie hat keinen Standardwert. Ein Wert, der nicht größer als null ist, ist
> `CONNECTOR_CONFIGURATION_INVALID`. Wie sie sich je Ziel berechnet, nennt die Betreiberanleitung. Die Liste darf ein
> entferntes Ziel dafür weiter oder wieder nennen (SPEC-674 Nr. 4 b)); eine Bindung braucht es nicht.

**SPEC-220, neue Nummer:**

> **Unbekannter Ausgang:** Der Connector ist `CONVERGENT_SET`: Das Aktivieren und Deaktivieren senden allein `enabled`,
> Zuordnungen werden einzeln genannt zugeordnet oder entfernt, und eine zweite Anlage desselben Benutzers weist Keycloak
> mit 409 ab. Entzüge schreiben nichts mit. `lateEffectBound` (SPEC-453 Nr. 1) ist mindestens die Summe aus der
> Lebensdauer der Access Tokens des Clients und der Zeitgrenze der Transaktion des Servers
> (`transaction-default-timeout`), dazu ein Zuschlag für abweichende Uhren der Knoten und einen laufenden Commit:
> Keycloak prüft das Token bei der Bearbeitung, also wartet kein Aufruf länger auf sie, als das Token gilt. Speichert
> der Realm Benutzer in einem angebundenen Verzeichnis, kommt dessen Zeitgrenze hinzu.

**SPEC-119 Nr. 3:**

- `RECONCILING → IN_PROGRESS`: anfügen „Nach einem unbekannten Ausgang gilt SPEC-677 Nr. 3: Derselbe Auftrag und ein
  Entzug schreiben sofort, jede andere Änderung erst nach dem Ende der Frist.“
- `RECONCILING → RECONCILING`: anfügen „ebenso, solange ein offener Aufruf den bestätigten Entzug noch zurücknehmen kann
  (SPEC-677 Nr. 3 f)).“
- `RECONCILING → VERIFIED` und `IN_PROGRESS → VERIFIED`: anfügen „und kein offener Aufruf kann ihn zurücknehmen
  (SPEC-677 Nr. 3 f))“.
- `RECONCILING → DISCARDED`: „bei unbekanntem Ausgang mit dessen Klärung“ wird „auch wenn der Ausgang danach unbekannt
  bleibt; den offenen Aufruf führt die Schreibsperre weiter“.

**SPEC-225 Nr. 3,** nach „findet er keines, endet er ohne Anlage `VERIFIED`“: „, nach einem Aufruf mit unbekanntem
Ausgang erst unter SPEC-677 Nr. 3 f)“. **SPEC-137 Nr. 11 c) (4),** nach „`VERIFIED` entscheidet das Lesen, nicht die
Antwort eines Aufrufs“: „, bei einem offenen Aufruf unter SPEC-677 Nr. 3 f)“. **SPEC-450 Nr. 2 g) (1),** nach „endet
ohne schreibenden Aufruf `VERIFIED`“: „, bei einem offenen Aufruf der Ressource erst unter SPEC-677 Nr. 3 f)“.

**SPEC-225 Nr. 3 b) (3):** Die Klammer „bei unbekanntem Ausgang: sobald es ihn geklärt hat“ wird „auch wenn der Ausgang
danach unbekannt bleibt (SPEC-677 Nr. 3 g))“. **SPEC-138 Nr. 5,** nach „folgt ein erneutes `apply` mit derselben
Command-ID“: „, nach einem unbekannten Ausgang unter SPEC-677 Nr. 3“. **SPEC-451 Nr. 3,** erster Satz: „`outcomeUnknown`
ist wahr, solange ein gesendeter schreibender Aufruf nach SPEC-677 Nr. 3 offen ist.“

**Sicht,** Ablauf nach `ARC-222`: Schreibsperre mit offenen Aufrufen; Entzug und Wiederholung desselben Auftrags laufen,
anderes wartet.

## Fälle

| Fall | Kriterium | Inhalt |
|---|---|---|
| `PRV-CT-130` | e), f), Boundary (Entzug nach unbekanntem Ausgang) | Fake-Connector mit steuerbarer Spätwirkung, Frist 10 Minuten, gestellte Uhr, je für die Beispiel-Fachdomäne und `iam`. `ADD_MEMBER` a endet `UNKNOWN`, neues Soll ohne a und mit b: Der ältere Auftrag wird `DISCARDED`, der Entzug von a wird sofort gesendet, ist nicht `VERIFIED`, und b wird nicht hinzugefügt. Der alte Aufruf wirkt: Das nächste Lesen führt zu einem zweiten Entzug. Nach der Frist und einem Lesen ohne a: `VERIFIED`, danach b. Eigener Lauf: Anlage `UNKNOWN`, neues Soll deaktiviert, Lesen ohne Treffer: nicht `VERIFIED`; das Konto erscheint und wird deaktiviert. Eigener Lauf: Connector, der die Mitglieder als Ganzes schreibt, Entzug von a `UNKNOWN`, danach Entzug von c: nicht `VERIFIED` vor der Frist. Eigener Lauf: Der Worker endet nach dem Senden von `ADD_MEMBER` a ohne Ergebnis; nach Ablauf der Lease wird a entzogen: nicht `VERIFIED` vor Ablauf der Frist ab der Übernahme. Versuche steigen allein mit Schreibaufrufen |
| `PRV-CT-131` | e), f), Boundary (unbekannter Ausgang) | `CONVERGENT_SET`, Frist 10 Minuten. `ADD_MEMBER` a `UNKNOWN` ohne Wirkung, gleicher Auftrag: nach einem Lesen sofort erneut gesendet und `VERIFIED`; der alte Aufruf wirkt danach, der Zustand bleibt. `REMOVE_MEMBER` a `UNKNOWN`: Lesen ohne a, sofort `VERIFIED`; ein neuer Bedarf mit a wartet bis zur Frist mit `WRITE_LOCKED` in `RETRYABLE`, `attempts` gleich, eine Meldung, und läuft danach. Ein neutraler Auftrag wartet ebenso. Mit `NONE`: keine Wiederholung, `QUARANTINED` |
| `PRV-CT-132` | e), f), i) | `CONVERGENT_SET` ohne `lateEffectBound`, `iam`: Der Bericht nennt die Bindung mit `CAPABILITY_MISSING`, sie ist `ACTIVE`. Nach `UNKNOWN` einer Zuordnung läuft ihr Entzug sofort, bleibt offen und wird nach je 300 s gelesen, über mehr als `PROVISIONING_MAX_READ_RETRIES` Lesungen ohne `QUARANTINED`; eine andere Zuordnung wartet. Start mit nachgetragener Angabe: Nach deren Ablauf sind beide `VERIFIED`, ohne Entscheidung einer Person. Kleinerer Wert als beim Aufruf: Die längere Frist gilt. Entfernte Angabe: Der Wert beim Aufruf gilt für den offenen Aufruf weiter. Wert null: `CONNECTOR_CONFIGURATION_INVALID`. Connector einer anderen Fachdomäne ohne `PTC-CT-15`: Entzug nicht gesendet, `PROTECTIVE_MEASURE_BLOCKED` |
| `PRV-CT-113`, anfügen | Boundary (Upgrade `iam`), l) | Je mit `outcomeUnknown` aus der vorherigen Fassung: ein offener Entzug, ein Auftrag in `QUARANTINED` und ein beim Löschen des Quellobjekts verworfener, danach je ein neuer Entzug derselben Ressource; zwei solche Aufträge einer Ressource. Jeder Entzug wird sofort gesendet und erst nach der Frist ab der Übertragung `VERIFIED`; eine neue Zuordnung wartet bis dahin. Ohne Nachweis für die vorherige Fassung: Der Entzug läuft, die Zuordnung wartet, Befund im Bericht |
| `PTC-CT-15` | f), i) | Jede einschränkende Operation zweimal nacheinander, das zweite Mal ohne Wirkung am schon entzogenen Inhalt: gleicher Endzustand, kein dauerhafter Fehler, nichts anderes geändert. Für `CONVERGENT_SET` ebenso jede andere Operation, auch die Anlage: kein zweites Objekt |

Bestehende Fälle: `PRV-CT-57`, letzter Satz: „Vor der Frist gilt der Schutzvertrag, ausgenommen SPEC-677 Nr. 3 d) und
e).“ `PRV-CT-79`, statt „Entferntes Ziel mit unbekanntem Ausgang: … ohne unbekannten Ausgang `ACTIVE`“: „Entferntes
Ziel, je eigener Lauf mit verworfenem und mit zuvor `VERIFIED` beendetem Auftrag und offenem Aufruf: eine Bindung eines
anderen Mandanten im selben Bereich `BINDING_OVERLAP`; Uhr über die Frist, erneute Übergabe: `ACTIVE`, ohne Zielaufruf.
Ohne Angabe: weiter `BINDING_OVERLAP`; Start mit nachgetragener Angabe für das entfernte Ziel, Uhr über die Frist,
erneute Übergabe: `ACTIVE`. Je eigener Lauf mit Angabe: `NONE` und ein Aufruf der vorherigen Fassung ohne Nachweis: nach
der Frist `ACTIVE`; zwei offene Aufrufe: erst nach dem späteren Ende. Ohne offenen Aufruf: sofort `ACTIVE`“. `PRV-CT-17`
„Timeout, erstes Lesen ohne Änderung, neues erweiterndes Soll: weiter gesperrt bis `lateEffectBound`“. `PRV-CT-19` „bei
Schreibsperre ohne den Beleg nach SPEC-677 Nr. 3 e) `PROTECTIVE_MEASURE_BLOCKED`“. `PRV-CT-75` und `PRV-CT-86`: Der
Connector des Falls hat `PTC-CT-15` nicht bestanden; in `PRV-CT-86` zusätzlich ein Lauf mit bestandenem Fall, in dem der
Entzug unter Zugang B sofort gesendet wird.

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Entzug wartet auf das Ende der Frist | `PRV-CT-130`, `PRV-CT-132` |
| Entzug wird nach dem ersten Lesen `VERIFIED` | `PRV-CT-130` |
| Ein zurückgekehrtes Recht wird nicht erneut entzogen | `PRV-CT-130` |
| Kein Treffer nach einer Anlage mit unbekanntem Ausgang erfüllt die Sperre des Kontos | `PRV-CT-130` |
| Mit dem Entzug läuft auch die Erweiterung | `PRV-CT-130` |
| `removesOnly` folgt allein aus der Art der Operation | `PRV-CT-130` (ganze Liste) |
| Der offene Aufruf endet mit dem Verwerfen seines Auftrags | `PRV-CT-130` |
| Derselbe Auftrag wartet auf die Frist | `PRV-CT-131` |
| Ein neuer Bedarf läuft vor der Frist eines offenen Entzugs | `PRV-CT-131` |
| Warten verbraucht einen Versuch oder führt nach `QUARANTINED` | `PRV-CT-131`, `PRV-CT-132` |
| `NONE` wird wie `CONVERGENT_SET` behandelt | `PRV-CT-131` |
| Fehlende Angabe wird durch einen Standardwert ersetzt | `PRV-CT-132` |
| Nachlesen zählt als lesende Wiederholung | `PRV-CT-132` |
| Nachgetragene Angabe gilt allein für neue Aufrufe | `PRV-CT-132` |
| Entzug ohne Beleg der Wiederholbarkeit wird gesendet | `PRV-CT-132` |
| Der offene Aufruf wird erst mit dem Ergebnis gespeichert | `PRV-CT-130` |
| Nach einem Absturz beginnt die Frist mit dem Senden statt mit der Übernahme | `PRV-CT-130` |
| Mit der entfernten Angabe entfällt die Frist offener Aufrufe | `PRV-CT-132` |
| Offener Aufruf hält den Bereich eines entfernten Ziels über die Frist hinaus | `PRV-CT-79` |
| Bereich ist vor dem Ende der Frist frei; ohne Angabe sofort (je eine) | `PRV-CT-79` |
| Nachtrag gilt nicht für ein entferntes Ziel | `PRV-CT-79` |
| `NONE` hat auch für die Überschneidung keine Frist; gespeichert ist das früheste Ende (je eine) | `PRV-CT-79` |
| Übertragung betrachtet allein offene Aufträge | `PRV-CT-113` |
| Sperre endet mit dem ersten geklärten Auftrag | `PRV-CT-113` |
| Lesen vor Ablauf der Frist hebt die Sperre auf | `PRV-CT-113`, `PRV-CT-131` |

## Festlegung je Connector-Familie

Vor dem Bau jedes weiteren IAM-Connectors legt die Spezifikation in seinem Abschnitt fest und belegen seine
Vertragsfälle:

- ob jeder schreibende Aufruf einen festen Zustand setzt und eine Wiederholung keine weitere Wirkung hat, auch die einer
  Anlage (`CONVERGENT_SET`), sonst `NONE`;
- ob ein Entzug nichts anderes mitschreibt; schreibt das Ziel Listen oder Objekte als Ganzes, gilt er als gebend;
- woraus der Betreiber `lateEffectBound` berechnet, mit Fundstelle beim Hersteller. Gibt es keine Grundlage, sagt die
  Betreiberanleitung das; einen Standardwert gibt es nie.

## Gelesene Stellen

**Gesucht nach** `lateEffectBound`, `retrySafety`, `outcomeUnknown`, `WriteLock`, `WRITE_LOCKED`, `Schreibsperre`,
`unbekannte* Ausgang`, `RECONCILING`, `CONVERGENT_SET`, `Aufrufkontext`, `verspätet` in Spezifikation, Sicht, Plänen,
Anleitungen und angenommenen ADRs. Gelesen und bleibend: `SPEC-125` i) (3) (ein offener Aufruf hindert das Löschen
weiter; ein Auftrag, der nach einer Anlage deaktiviert, klärt ihn nach der Frist), `SPEC-137` Nr. 11 im Übrigen und
Nr. 12, `SPEC-135`, `SPEC-357` Nr. 4 g), `SPEC-453` Nr. 2 (verbietet ein entferntes Ziel in der Liste nicht),
`SPEC-676` Nr. 3, `SPEC-677` Nr. 6 c), `SPEC-999` Nr. 3, `PRV-CT-06`, `PRV-CT-52` bis `PRV-CT-56`, `PRV-CT-94`,
`PRV-CT-99`. Der
Entwurf in [ADR-0177](0177-vertragsmodul-und-konfiguration-des-connectors.md) zu `SPEC-677` Nr. 3 verträgt sich: Er
regelt, welcher Wert von `lateEffectBound` bei anderen Fachdomänen gilt.

Mit der Annahme in Lastenheft, Spezifikation und Sicht übernommen; maßgeblich ist seitdem ihr Text. Stellen, die der
Entwurf nicht nennt, sind dabei nachgezogen: `SPEC-677` Nr. 3 (Aufruf mit anderem Inhalt), `SPEC-119` Nr. 3 (Zählung),
`SPEC-210`, `SPEC-428` Nr. 1, `SPEC-678` Nr. 2, `SPEC-679` Nr. 3, die Bedeutung von `CAPABILITY_MISSING`,
`PRV-CT-101`, `PROV-E2E-004` und `LC-E2E-014`.

## Re-Evaluierungs-Trigger

Ein Betreiber meldet, dass ein Aufruf nach der genannten Höchstdauer noch wirkte, oder Keycloak bietet in einer neu
gepinnten Fassung ein bedingtes Schreiben für Benutzer an, oder ein Betreiber kann für ein Ziel keine Höchstdauer
nennen und braucht die Bestätigung im Einzelfall (Option E); festgehalten als Beobachtung im Beobachtungs-Register.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed; Anlass ist die fehlende Höchstdauer der Spätwirkung für Keycloak vor dem Umzug von `iam` | löst [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md) Nr. 4 teilweise ab |
| 2026-12-23 | `Accepted` durch den Operator; die Fragen 1 a), 1 b) und 2 sind mit Ja beantwortet | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
