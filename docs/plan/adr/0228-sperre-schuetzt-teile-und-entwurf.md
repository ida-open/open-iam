# ADR-0228: Eine Sperre schützt Teile und Entwurf, und sie endet von selbst

**Status:** Accepted

**Datum:** 2026-12-24

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0186](0186-schutz-der-teile-beim-schreiben.md) teilweise, allein im Wortlaut zu SPEC-678 Nr. 2 die
Aufzählung, was `partsGuarded` tragen kann (eine Sperre kommt hinzu), und bei einer Sperre das Orakel von `PTC-CT-16`.
[ADR-0201](0201-warten-auf-ein-belegtes-ziel.md) teilweise, allein in Entscheidung Nr. 6 und im Wortlaut zu SPEC-678
Nr. 1 und `PTC-CT-27`: dass allein eine Sperre oder offene Änderung anderer das Ziel belegt und ein fehlendes Recht nie
(Ausnahmen: das erste Verwerfen und eine Einstellung, die nach Entscheidung Nr. 5 keine Sperre zulässt), und dass jede
Sperre mit dem Ende des `apply` frei wird (Ausnahme: der Connector kann sie nicht mehr freigeben).
[ADR-0188](0188-ergebnisse-des-connectors-mit-grund.md) teilweise, allein die Aussage, dass den Entwurf nur der Commit
dieses `apply` wirksam machen kann (Ausnahme: ein Rest nach Entscheidung Nr. 2). Alles Übrige gilt fort.

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) und i),
[ADR-0225](0225-leserecht-des-connectors-belegen.md) — bleibt

**Schärft:** [SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 1 und Nr. 2,
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) (`PTC-CT-16`, `PTC-CT-17`,
`PTC-CT-27`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

An manchen Zielen, etwa Netzwerkgeräten, lässt sich Neues nur sicher anlegen, wenn der Connector das ganze Ziel für
kurze Zeit sperrt, unter der Sperre liest, einen Entwurf füllt und ihn übernimmt. Drei Punkte deckt die Spezifikation
dafür nicht:

1. **Teile.** `partsGuarded` nennt als Träger nur die Adresse und eine Transaktion des Ziels, keine Sperre.
2. **Rest.** Bricht ein `apply` ab, kann sein Entwurf im Ziel liegen bleiben. Verlangt ist, dass ihn allein der Commit
   dieses `apply` wirksam machen kann. Manche Ziele schließen jeden Fremden aus, aber nicht das eigene Konto.
3. **Abbruch.** Reißt das Netz ab oder steht der Connector, bleibt die Sperre womöglich bestehen. Dann steht am Ziel
   auch jeder Entzug.

Die externe Fachdomäne Open NET hat das an SR Linux 26.7.2 und 26.3.3 gemessen, im Container, nicht an Hardware (hier
nicht nachgeprüft):

- Die exklusive Sperre weist jedes andere Schreiben ab, auch das einer zweiten Sitzung desselben Kontos.
- Ein Rest bleibt nach jeder Trennung liegen. Verwirft der nächste Lauf ihn zuerst, wird nichts daraus wirksam.
- Fehlt das Leserecht am Rest, weist das Gerät das Verwerfen ab. Mit Terminal läuft die Sitzung danach weiter, die
  Anzeige der offenen Änderungen verschweigt den Rest, und der nächste Commit übernimmt ihn mit.
- Mit einer Einstellung des Geräts endet die Sperre nach einem Netzabbruch von selbst. Es gilt der Wert, der beim
  Verbindungsaufbau stand.
- Beim Verwerfen blieb die Sperre in 59 Durchgängen ohne Lücke, gemessen allein mit Terminal. Ohne Terminal kam die
  Bestätigung bisher erst am Ende der Sitzung an; ob sie vor dem Füllen zu bekommen ist, ist offen.

**Bedrohung:** Eine abgebrochene, vielleicht inzwischen widerrufene Erweiterung wird Tage später mit einem fremden
Auftrag wirksam, und niemand sieht es.

**Technik oder Zusage:** Technik, außer dem Warten.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i) verlangt, dass der Connector
einen fremden Bereich ausschließen kann, nicht womit. Eine Frist für einen Entzug nennt es nicht. Das Warten nach Nr. 3
und Nr. 5 ist eine Zusage: Nach einem dauerhaften Fehler verlangt das Lastenheft eine Wiederaufnahme. Es braucht deshalb
den Satz in f), der diese Fälle ausnimmt, wie bei der Transportabsicherung.

## Entscheidung

1. **Teile:** Auch eine Sperre trägt `partsGuarded`, wenn der Connector die Teile unter ihr liest und sie bis zur
   Wirkung jedes andere Schreiben ausschließt, das die Teile ändern kann.
2. **Rest:** Er darf liegen bleiben, wenn ihn allein das eigene Konto übernehmen kann, das Konto allein diesem Connector
   gehört und jedes `apply`, das den Entwurf benutzt, ihn unter lückenloser Sperre vor dem ersten Füllen verwirft.
3. **Bestätigung:** Gefüllt wird erst nach der ausdrücklichen Antwort des Ziels auf genau dieses Verwerfen. Alles andere
   beendet die Sitzung. Weist das Ziel das Verwerfen ab, wartet der Auftrag wie bei einem belegten Ziel.
4. **Abbruch:** Kann der Connector die Sperre nicht freigeben, endet sie dennoch innerhalb von fünf Minuten. Antwortet
   seine Seite nicht mehr, beendet das Ziel sie. Wartet allein sein Ablauf, trennt er selbst. Hängt das von einer
   Einstellung ab, liest er sie vor dem Aufbau der Sitzung und unter der Sperre.
5. **Falsche Einstellung:** Ist sie abgeschaltet, zu lang oder nicht sichtbar, schreibt der Connector nichts unter einer
   Sperre, und der Auftrag wartet wie bei einem belegten Ziel, auch ein Entzug: nie `QUARANTINED`, sofort ein
   Audit-Ereignis mit dem Grund, die Meldung `TARGET_OCCUPIED` mit dem ersten Versuch nach mehr als fünf Minuten, für
   eine Schutzmaßnahme auch `PROTECTIVE_MEASURE_BLOCKED`. Nach der Korrektur läuft er mit dem nächsten Versuch,
   höchstens fünf Minuten später, ohne Entscheidung einer Person. Vor jedem Versuch prüft die Bibliothek wie immer, ob
   er noch gilt.

**Warum das Warten zu Nr. 5 passt:** Die Ursache liegt am Ziel, nicht am Auftrag, betrifft alle Aufträge zugleich und
endet mit einem Handgriff. Gesendet ist nichts. Den Schaden verdoppelt das Warten nicht: Zeigt schon die erste Lesung
den falschen Wert, nimmt der Connector keine Sperre; zeigt ihn erst die zweite, gibt er sie sofort frei.

| Vorhandene Regel | Passt sie? |
|---|---|
| Belegtes Ziel (SPEC-677 Nr. 9 e)) | Ja. Kein Zähler, eigener Grund, Meldung, Weiterlauf von selbst; ein abgewiesenes Verwerfen (Nr. 3) wartet ebenso |
| Transportabsicherung (Nr. 9 f)) | Nur mit neuem Grund der Bibliothek und neuer Meldung; Alternative G |
| Connector nicht zugelassen (Nr. 2 a) 6.) | Nein. Sie betrifft die Umsetzung des Connectors, nicht das Ziel, und ihren Grund setzt allein die Bibliothek |
| `RETRYABLE` mit `CONNECTOR_RETRYABLE` | Nein. Der Zähler läuft; nach acht Versuchen, etwa vier Minuten, ist es `QUARANTINED` |
| `WRITE_LOCKED` | Nein. Das ist die Sperre der Bibliothek nach Restore oder unbekanntem Ausgang |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Regel lassen | Kein neuer Text | An solchen Zielen laufen allein Entzüge; Anlagen sind nicht möglich |
| B — Neuer Entwurfsname je Auftrag | Kein Auftrag trifft den Rest eines anderen | Reste füllen die begrenzte Zahl der Entwürfe; danach scheitert jedes Schreiben (gemessen) |
| C — Der Betreiber überwacht die Sperre und löst sie | Keine Einstellung nötig | Jeder Entzug am Ziel steht, bis ein Mensch kommt |
| D — Der Connector beendet seine hängende Sitzung über einen zweiten Zugang | Schnell | Braucht ein Recht, das auch fremde Sitzungen beenden kann, und hilft ohne Netz nicht |
| F — Falsche Einstellung und abgewiesenes Verwerfen mit `REJECTED` abweisen | Fällt sofort auf; braucht keinen Satz im Lastenheft | Jeder Auftrag, der den Entwurf bzw. die Sperre braucht, auch ein Entzug, endet in `QUARANTINED` und braucht nach der Korrektur eine Entscheidung |
| G — Falsche Einstellung warten lassen und schon beim ersten Mal melden, wie bei der Transportabsicherung | Betreiber erfährt es fünf bis zehn Minuten früher; Stilllegung mit Rest ließe sich wie dort öffnen | Neuer Grund und neue `transition` in der Bibliothek samt ihren Listen; meldet auch die kurze Zeit nach jeder Änderung |
| **E — Verwerfen zuerst, ausdrücklich bestätigt, Sperre endet von selbst, sonst wartet der Auftrag (gewählt)** | Anlagen werden möglich, kein Rest wird wirksam | Drei Bedingungen am Ziel und eine Zusage des Betreibers |

## Konsequenzen

- Positiv: Ein Ziel mit exklusiver Sperre kann alle Operationen tragen, sobald die Vertragsfälle bestanden sind.
- Negativ, akzeptiert: Ist ein Rest vor dem Konto verborgen, schreibt der Connector über diesen Entwurf nichts, auch
  keinen Entzug, bis das Recht zurück ist oder das Ziel den Rest entfernt. Das wird nach mehr als fünf Minuten gemeldet.
  Andere Klassen, die der Connector ohne diese Sperre schreibt, laufen weiter. An derselben Klasse gibt es keinen
  zweiten Weg: `partsGuarded` gilt für jede Operation, also auch für den Entzug.
- Negativ, akzeptiert: Steht die Einstellung falsch, warten alle Aufträge, die unter der Sperre schreiben, auch Entzüge,
  bis der Betreiber sie korrigiert. Gemeldet wird das erst nach fünf bis etwa zehn Minuten. Andere Klassen, die der
  Connector ohne diese Sperre schreibt, laufen weiter. An derselben Klasse gibt es keinen zweiten Weg: `partsGuarded`
  gilt für jede Operation, also auch für den Entzug.
- Negativ, akzeptiert: Das gilt für jeden Connector, der am Ziel sperrt, auch über NETCONF. Endet eine Sperre dort
  nicht nachweislich von selbst, schreibt er unter ihr an diesem Ziel nichts. Ein Ziel, das ohne Sperre in einer
  Transaktion schreibt, etwa OVN, ist nicht betroffen.
- Negativ, akzeptiert: Ein so wartender Entzug hindert die Stilllegung der Bindung mit Rest wie bei jedem belegten Ziel.
  Lässt sich die Einstellung nie korrigieren, macht der Betreiber den Connector unbrauchbar, etwa indem er die Zuordnung
  der Zugangsdaten entfernt; danach ist sie möglich.
- Grenze, nicht gemessen: Ob SR Linux einen geänderten Wert schon zeigt, bevor er für neue Verbindungen gilt. Bis das
  belegt ist, hat ein Connector dafür den Nachweis nicht.
- Grenze, akzeptiert: Dass das Konto allein diesem Connector gehört, sagt der Betreiber zu; der Connector prüft es
  nicht.
- Grenze, akzeptiert: Wird die Einstellung zwischen den beiden Lesungen erst unzulässig und dann wieder zulässig, gilt
  für diese eine Sitzung der unzulässige Wert, ohne dass der Connector es merkt. Schaden entsteht erst, wenn in
  derselben Sitzung auch das Netz abreißt oder der Prozess steht. Dann bleibt das Ziel gesperrt, bis jemand eingreift;
  gemeldet wird es wie jede Belegung. Die eigene Zeitgrenze hilft dann nicht, weil das Ziel vom Trennen nichts erfährt.
- Grenze, akzeptiert: Steht ein lebender Prozess samt seiner Zeitgrenze, während die Verbindung weiter antwortet, hilft
  allein sein Neustart.
- `iam` ist nicht betroffen: Keycloak kennt weder Entwurf noch Sperre.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Erstes Verwerfen entfällt | `PTC-CT-17` (j) | `make contract-test` |
| Nach abgewiesenem Verwerfen in derselben Sitzung weiter | `PTC-CT-17` (j), gestelltes Ziel | `make contract-test` |
| Eine leere Anzeige offener Änderungen gilt als Bestätigung | `PTC-CT-17` (j), gestelltes Ziel | `make contract-test` |
| Jede oder keine Antwort gilt als Bestätigung | `PTC-CT-17` (j), gestelltes Ziel | `make contract-test` |
| Ein `apply` ohne den Entwurf macht den Rest wirksam | `PTC-CT-17` (j), eigener Lauf | `make contract-test` |
| Sperre nach dem Verwerfen neu genommen | `PTC-CT-17` (j), zweite Sitzung | `make contract-test` |
| Einstellung allein vor dem Aufbau oder allein unter der Sperre gelesen (je eine) | `PTC-CT-17` (k) | `make contract-test` |
| Leere Antwort oder 0 gilt als zulässiger Wert (je eine) | `PTC-CT-17` (k) | `make contract-test` |
| Falsche Einstellung als `REJECTED` oder `RETRYABLE` gemeldet (je eine) | `PTC-CT-17` (k) | `make contract-test` |
| Wert unmittelbar nach einer Änderung als geltend genommen | `PTC-CT-17` (k) | `make contract-test` |
| Warten auf ein belegtes Ziel zählt als Wiederholung; Meldung entfällt (je eine) | `PRV-CT-200`, vorhanden | `make contract-test` |
| Zeitgrenze läuft im selben Ablauf wie `beforeWrite` | `PTC-CT-17` (k) | `make contract-test` |
| Teile vor der Sperre gelesen; nach verlorener Sperre übernommen (je eine) | `PTC-CT-16` | `make contract-test` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne meldet, dass ein Rest trotz bestätigten Verwerfens wirksam wurde.
- Eine Fachdomäne meldet, dass eine zurückgelassene Sperre länger als fünf Minuten bestand.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-24 | Proposed, Anlass sind Messungen von Open NET | Review vom 2026-12-24; der Verweis verfällt mit seinem Ziel |
| 2026-12-24 | Accepted durch den Operator; Index führt ADR-0186, ADR-0188 und ADR-0201 als teils abgelöst durch 0228 | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0228`.
