# ADR-0218: Eine angehaltene Entfernung, die immer Zugang erweitert, hindert die Stilllegung mit Rest nicht

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0207](0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md), allein die Liste der Ausnahmen in
Nr. 3 der Entscheidung und die Zeile zu ADR-0171 in „Berührte Entscheidungen“. Alles Übrige gilt fort, auch die zwei
Personen, der ausgewiesene Rest und die Regeln zum Bereich.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) und i),
[ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) — bleibt; legt fest, wann ein Entfernen Zugang erweitert,
[ADR-0172](0172-erweiterungen-je-zielbindung-zurueckhalten.md) — bleibt; legt das Zurückhalten je Zielbindung fest

**Schärft:**
[SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 7 f) (2),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 6 c),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (`PRV-CT-94`, `PRV-CT-202`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Zielbindung lässt sich mit offenem Rest stilllegen, wenn kein Entzug mehr ausführbar ist. Damit bleibt kein Recht
im Ziel stehen, das der Connector noch entfernen könnte
([ADR-0207](0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) Nr. 3).

Als Entzug zählt dabei jeder Inhalt, der noch zu entfernen ist, auch wenn sein Entfernen den Zugang **erweitert**
(`SPEC-679` Nr. 4 e) (1)). Beispiel aus der Frage von Open PAM, Material eines Dritten: Ein Zugang trägt einen Ablauf.
Das Ziel weist einen neuen Ablauf ab, danach entfällt der Bedarf. Der alte Ablauf ist nun zu entfernen. Ohne ihn gälte
der Zugang unbefristet. Die Fachdomäne hält Erweiterungen an, also wartet das Entfernen. Der Connector ist brauchbar,
deshalb bleibt die Stilllegung `BINDING_IN_USE`. Um sie zu erreichen, müsste die Fachdomäne das Anhalten beenden und
den Zugang öffnen.

Der Grund der Regel trifft hier nicht zu: Das Ausführen nähme nichts weg.

**Technik oder Zusage:** Technik. Das Lastenheft verlangt nirgends, eine erweiternde Entfernung vor der Stilllegung
auszuführen. Es verlangt, dass manuelle Entscheidungen „keine Schutzgrenzen“ umgehen
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f)). Das bleibt gewahrt:
Die Stilllegung ändert im Ziel nichts, und ohne das Entfernen bleibt der Zugang enger als mit ihm.

**Bedrohung:** Jemand nutzt die Ausnahme, um einen Entzug liegen zu lassen, der Zugang nimmt.

## Entscheidung

Wir wählen: **Das Entfernen eines Mitglieds oder Feldwerts, das nach der freigegebenen Klasse immer Zugang erweitert
(`ALWAYS`), hindert die Stilllegung mit Rest nicht, solange Erweiterungen der Bindung zurückgehalten sind. Jeder andere
ausstehende Entzug hindert weiter.**

1. **Maßstab ist die Deklaration,** nicht der Zustand des Auftrags. Was `ALWAYS` trägt, hat die Fachdomäne festgelegt
   und eine zweite Person mit der Bindung freigegeben. Ein Lesen des Ziels ist dafür nicht nötig. Die Ausnahme gilt
   deshalb mit und ohne Auftrag und auch, wenn zuerst gesperrt wird und der Auftrag `HELD` nie erreicht.
2. **Beurteilt wird je Inhalt,** nicht je Ressource oder Auftrag. Ein einschränkender Entzug daneben hindert weiter,
   auch im selben Auftrag.
3. **Grund** ist eine gesetzte Sperre, gleich durch wen, oder eine fehlende Bestätigung der Umgebung. Während der
   Restore-Sperre ist die Stilllegung ohnehin abgewiesen.
4. **`LAST` ist nicht ausgenommen.** Ob dort ein Entfernen erweitert, hängt davon ab, was das Ziel gerade zeigt.
5. **Löschen und Deaktivieren sind nicht ausgenommen,** auch nicht bei `absenceGrants`. Davor kann noch ein Leeren
   ausstehen, das Zugang nimmt. Die Fachdomäne beendet diese Behandlung mit `KEEP`.
6. **Klargestellt:** Zurückgehalten ist allein der Schreibaufruf. Zeigt das Ziel vorher schon, was der Auftrag verlangt,
   wird er `VERIFIED`.

### Kann die Ausnahme einen Entzug freigeben, der Zugang nimmt?

Nein, soweit die Klasse richtig deklariert ist. Möglich bleibt allein ein früherer Aufruf, der noch wirkt. Geprüft:

| Weg | Ergebnis | Fall |
|---|---|---|
| Gemischter Auftrag mit einschränkenden Operationen | Je Inhalt beurteilt; die einschränkenden hindern, bis der Auftrag `VERIFIED` ist | `PRV-CT-202` |
| `LAST`, nie gelesen | Nicht ausgenommen. Bei zwei Einträgen nähme das Entfernen des ersten Zugang | `PRV-CT-202` |
| `LAST` in `HELD`, danach kommt im Ziel von Hand ein Eintrag hinzu | Nicht ausgenommen. `HELD` belegt nur einen alten Stand; das Entfernen nähme jetzt Zugang | `PRV-CT-202` |
| `LAST` in `HELD` bei `AttemptValues` | Nicht ausgenommen. Dieser Auftrag kann ohne Lesen `HELD` erreichen (`SPEC-677` Nr. 8 e)) | wie die Zeile darüber |
| Grund entfällt zwischen erster und zweiter Bestätigung | Der zweite Aufruf prüft neu: `BINDING_IN_USE` | `PRV-CT-202` |
| Grund entfällt, während der zweite Aufruf wirkt | Die Bindung ist manuell gesperrt, niemand sendet. Es gilt eine der beiden Reihenfolgen; aufgegeben wird allein eine Erweiterung | — |
| Sperre allein für die Stilllegung gesetzt | Zulässig und auditiert. Sie nimmt nur Erweiterungen aus; jeder einschränkende Entzug hindert unverändert | `PRV-CT-202`, Mitglied mit `NEVER` |
| Ausstehendes Löschen oder Leeren | Hindert; `KEEP` ist die auditierte Entscheidung dagegen | `PRV-CT-202` |
| Lebende Schutzmaßnahme verlangt das Entfernen | Lebender Bedarf: `BINDING_IN_USE` wie bisher | `PRV-CT-202` |
| Ungeklärter früherer Aufruf an derselben Ressource | Ein Entzug, der Zugang nimmt, hindert weiter. Der Aufruf selbst kann noch wirken und auch erweitern; der Bereich bleibt bis zum Ende seiner Frist belegt, gelesen wird nicht mehr | `PRV-CT-203` |
| Klasse falsch mit `ALWAYS` deklariert | Ein Entzug bliebe liegen. Dieselbe Angabe hält ihn heute schon zurück; zwei Personen sehen den Rest, und er wird gemeldet | — |

### Nebenbefund: Ausnahme für die Transportabsicherung

Die Spezifikation nimmt an derselben Stelle auch einen Entzug aus, der auf eine gesicherte Verbindung zum Ziel wartet.
Diese Ausnahme folgt aus [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f)
„Boundary (Transportabsicherung)“; bis dahin kam ein solcher Auftrag in Quarantäne und war so ausgenommen. Keine ADR
nennt sie bisher als Änderung der Liste in ADR-0207. Diese ADR trägt sie nach und ändert sie nicht. Die Liste umfasst
damit vier Ausnahmen:

1. Der Auftrag steht in `QUARANTINED`.
2. Der Auftrag wartet auf die Transportabsicherung.
3. Der Auftrag wartet allein wegen eines Aufrufs ohne Nachweis sicherer Fortsetzung.
4. Das Entfernen erweitert immer Zugang und ist zurückgehalten (neu).

## Zur Annahme durch den Operator

Eine Verbindung zu einem Zielsystem soll beendet werden. Offen ist nur noch eine Änderung,
die den Zugang weiter machen würde, etwa das Entfernen eines Ablaufdatums. Solche Änderungen sind gerade angehalten,
durch die Fachdomäne oder weil die Umgebung nicht rechtzeitig bestätigt wurde. Dürfen zwei berechtigte Personen die
Verbindung trotzdem beenden?

- **Ja (Empfehlung):** Wir ändern im Zielsystem nichts mehr. Das alte Ablaufdatum bleibt stehen, auch wenn ein
  kürzeres gewünscht war und abgewiesen wurde. Der Rest wird gemeldet und auditiert. Offene Entzüge, die Zugang
  nehmen, verhindern das Beenden weiter. Grenze: Ist unklar, ob eine frühere Änderung angekommen ist, kann sie danach
  noch wirken; der Bereich bleibt so lange belegt.
- **Nein:** Die Fachdomäne muss den Zugang öffnen oder den alten Stand über einen neuen Bedarf bestätigen lassen,
  sonst bleiben Verbindung und Bereich belegt.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts ändern | Nichts zu bauen. Meist gibt es einen Weg: Ein neuer Bedarf verlangt den ganzen verwalteten Inhalt so, wie ihn das Ziel zeigt; es wird nur gelesen, er gilt als bestätigt und bleibt bei `RETAIN` nach dem Ende des Bedarfs stehen | Die Fachdomäne erfasst einen Bedarf, den es nicht gibt, und muss jeden Wert im Ziel kennen; was sie auslässt, wird entfernt; mit `AttemptValues` muss sie das Anhalten nach dem Erfassen beenden, bis der Auftrag `VERIFIED` ist |
| B — Jeder Auftrag in `HELD`, der Vorschlag von Open PAM | Ein kurzer Satz; deckt auch `LAST` | Gibt bei `LAST` und bei gemischten Aufträgen womöglich einen Entzug frei, der Zugang nimmt; greift nicht, wenn zuerst gesperrt wird |
| **C — `ALWAYS` unter bestehendem Grund, je Inhalt (gewählt)** | Folgt allein aus der Deklaration; keine Annahme über das Ziel; unabhängig von der Reihenfolge | `LAST` und gemischte Aufträge bleiben beim heutigen Stand |
| D — wie C, dazu `LAST` in `HELD` | Deckt mehr Fälle | Ein alter Lesestand entscheidet; ein inzwischen einschränkender Entzug würde aufgegeben |
| E — `ALWAYS` immer ausnehmen, auch ohne Zurückhalten | Keine Sperre nötig | Gibt eine Änderung auf, die niemand angehalten hat und die noch liefe |
| F — `DISCARD` auch in `HELD` | Vorhandene Operation | Eine Person genügte; in ADR-0207 als Option B verworfen |

## Konsequenzen

- Positiv: Niemand muss einen Zugang öffnen, um eine Zielbindung zu beenden.
- Positiv: Keine neue Operation, kein neues Feld, kein neuer Fehlercode, kein neues Audit-Ereignis.
- Negativ, akzeptiert: Ein letzter Eintrag mit `LAST` hindert unter der Sperre weiter. Offen bleibt der Weg aus
  Alternative A.
- Negativ, akzeptiert: Bei einer Fachdomäne mit `RestoreHold` hindert ein gemischter Auftrag, der auch einschränkt, bis
  er `VERIFIED` ist, auch wenn er seine Entzüge schon ausgeführt hat.
- Negativ, akzeptiert: Der stehen gebliebene Wert wird danach nicht mehr verwaltet. Die Meldung nennt die Ressource,
  nicht den Wert.
- Negativ, akzeptiert: Einen engeren Wert, den das Ziel abgewiesen hat, setzt niemand mehr durch. Ein früherer Aufruf
  mit unbekanntem Ausgang kann noch wirken; der Bereich bleibt bis zum Ende seiner Frist belegt.
- Folgepflicht: `abandonBinding` erhält die Ausnahme; `PRV-CT-202` und `PRV-CT-94` belegen sie und das Lesen vor `HELD`.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Ausnahme fehlt | `PRV-CT-202`, angehaltene Erweiterung | `make contract-test` |
| Ausnahme hängt am Zustand `HELD` | `PRV-CT-202`, zuerst gesperrt | `make contract-test` |
| Allein die gesetzte Sperre zählt | `PRV-CT-202`, `CONFIRMATION_DUE` | `make contract-test` |
| Ausnahme gilt ohne Grund | `PRV-CT-202`, ohne Grund | `make contract-test` |
| Zweiter Aufruf prüft den Grund nicht neu | `PRV-CT-202`, `releaseExtensions` dazwischen | `make contract-test` |
| Ausnahme gilt der ganzen Ressource | `PRV-CT-202`, Mitglied mit `NEVER` | `make contract-test` |
| Ausnahme gilt dem ganzen Auftrag | `PRV-CT-202`, gemischter Auftrag | `make contract-test` |
| Ausnahme gilt nur für Feldwerte | `PRV-CT-202`, Mitglied mit `ALWAYS` | `make contract-test` |
| `LAST` zählt wie `ALWAYS` | `PRV-CT-202`, `LAST` in `HELD` | `make contract-test` |
| Löschen bei `absenceGrants` ist ausgenommen | `PRV-CT-202`, `absenceGrants` | `make contract-test` |
| `HELD` vor dem Lesen gesetzt | `PRV-CT-94`, Sollzustand schon da | `make contract-test` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne meldet, dass sie eine Zielbindung wegen eines Eintrags mit `LAST` oder wegen eines gemischten Auftrags
  nicht stilllegen kann und der Weg aus Alternative A ihr nicht hilft. Dann ist Alternative D neu vorzulegen.
- Nach einer Stilllegung zeigt sich, dass ein mit `ALWAYS` deklariertes Entfernen Zugang genommen hätte.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Entwurf der Spezifikation

Bis zur Annahme allein Entwurf; danach ist der Text der Spezifikation maßgeblich.

**SPEC-675 Nr. 7 f) (2),** nach „… eine sichere Fortsetzung trägt.“ und vor „Brauchbar ist er, …“:

> Ausgenommen ist auch das Entfernen eines Mitglieds oder Feldwerts, das nach `memberRemovalGrants` bzw. `removalGrants`
> mit `ALWAYS` immer erweitert, solange für die Bindung ein Grund nach SPEC-677 Nr. 6 besteht, mit und ohne Auftrag und
> auch unter der manuellen Sperre. Jeder andere ausstehende Entzug hindert weiter, auch einer derselben Ressource oder
> desselben Auftrags, einer mit `LAST` und jede ausstehende Behandlung nach `DISABLE` oder `REMOVE`.

**SPEC-677 Nr. 6 c),** neu am Anfang:

> Zurückgehalten ist allein der Schreibaufruf: Der Auftrag liest zuvor das Ziel, und zeigt es vor seinem ersten
> Schreibaufruf alles, was er trägt, wird er nach Nr. 4 `VERIFIED`, außer im Fall von Nr. 8 e). Hat ein gemischter
> Auftrag schon etwas gesendet, gilt Nr. 2 f). Steht er in `HELD`, liest er erst wieder, wenn kein Grund mehr besteht.

**SPEC-682, `PRV-CT-202`,** am Ende der Zelle:

> **Angehaltene Erweiterung:** Klasse mit `onLastDemand = RETAIN` und einem Feld mit `EXCLUSIVE`, `grants` und `ALWAYS`;
> das Ziel führt den alten Wert und hat den neuen abgewiesen. `holdExtensions`, dann entfällt der letzte Bedarf: Auftrag
> `HELD`. Nach `blockBinding` P1 `false`, P2 `true`: `RETIRED`, Auftrag `DISCARDED`, ein `REMOVAL_ABANDONED`, kein
> Schreibaufruf, der alte Wert steht im Ziel. Je eigener Lauf ebenso: erst `blockBinding`, dann entfällt der Bedarf;
> allein `CONFIRMATION_DUE`; statt des Felds ein Mitglied mit `memberRemovalGrants = ALWAYS`. **`BINDING_IN_USE`,** je
> eigener Lauf: ohne Grund; `releaseExtensions` zwischen P1 und P2; daneben ein Mitglied mit `NEVER` zu entfernen,
> dessen Auftrag in `RETRYABLE` steht; Fachdomäne mit `RestoreHold`, ein gemischter Auftrag entfernt das Feld und ein
> Mitglied mit `NEVER`; ein letztes Mitglied mit `LAST`, Auftrag in `HELD`, auch wenn der Test danach im Ziel ein
> weiteres hinzufügt; `absenceGrants` mit `REMOVE` ohne Löschfreigabe, nach `KEEP` zulässig

**SPEC-682, `PRV-CT-94`,** am Ende der Zelle:

> **Sollzustand schon da:** Unter `holdExtensions` zeigt das Ziel das zu entfernende Feld nicht mehr: gelesen, kein
> Schreibaufruf, `VERIFIED`, nie `HELD`. Entfernt der Test es erst, nachdem der Auftrag `HELD` ist: bleibt `HELD`, nach
> `releaseExtensions` `VERIFIED` ohne Schreibaufruf. Manuell gesperrte Bindung: kein Lesen, `RETRYABLE` mit
> `BINDING_NOT_ACTIVE`

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed, Anlass ist eine Frage von Open PAM | — |
| 2026-12-24 | Nach Review ohne Blocker ergänzt: Weg ohne Änderung, ungeklärter früherer Aufruf, gemischter Auftrag, Fall für Mitglieder | Review vom 2026-12-24; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator; Index führt ADR-0207 als teils abgelöst | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0218`.
