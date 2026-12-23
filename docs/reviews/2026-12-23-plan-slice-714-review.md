# Review-Report: Plan zu slice-714, Zeitgrenze am Keycloak-Connector — 2026-12-23

**Review-Art:** Plan-Review, zugleich Startreview — gegen Spezifikation, angenommene ADRs und Bestand.

**Gegenstand:** slice-714 am Commit `d58ff9552` auf `plan-start`. Code am Commit `1e2d5d22b` auf `slice-680`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung)
- `SPEC-119` Nr. 3, `SPEC-135`, `SPEC-137` Nr. 11, `SPEC-162`, `SPEC-163`, `SPEC-166`, `SPEC-450` Nr. 6
- `KeycloakTarget.kt`, `OrderProcessor.kt` (`beforeWrite`), der Testserver und die Tests des Connectors
- Review zu slice-680 samt Nachschau (F-2, F-5)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert den Start | Die Lesart zu Z-5 trägt nicht. Liegen die Kopfzeilen vor, steht der Status fest, und `SPEC-135` ordnet die Klasse nach ihm. Der Plan machte aus einem bekannten 401, 403 oder 429 einen unbekannten Ausgang und verwürfe das `Retry-After` eines 503, das `SPEC-166` für jede Antwort verlangt. Bei der Anlage ginge die Kennung aus `Location` verloren. Zudem wartete der Connector bis zu 30 s auf einen Text, den er seit slice-680 nicht wertet. | `SPEC-135`, `SPEC-166` | §2 zweiter Liefer-Punkt, §3 Z-1, Z-2, Z-5, Z-6, §6 | ja — Lesen | Bekannter Status als unbekannt gewertet |
| F-2 | LOW | Der Zustandsraum nennt „Abbruch durch den Server“ als Bestand. Der Testserver bricht aber nur vor den Kopfzeilen ab. Der Abbruch mitten im Text hat keinen Fall. | Plan §3 | §3 Zustandsraum | ja — `TargetTestBase.handle`, `DROP` | Behauptung über den Bestand nicht am Code geprüft |
| F-3 | LOW | „Rot vor Grün“ nennt Z-7 und den ersten Teil von Z-8 nicht. Beide sind am Bestand rot. | Plan §2 | §2 | ja — folgt aus dem Code | Roter Fall nicht verlangt |
| F-4 | LOW | Die Satztabelle sieht `SPEC-119` Nr. 3 eingehalten. Nach einem 401 auf einen schreibenden Aufruf holt der Connector ein Token und sendet erneut, ohne `beforeWrite`. Verlangt ist die Prüfung vor jedem schreibenden Aufruf. Mit der neuen Frist dauert das höchstens drei Aufrufe, also 90 s; die Lease von 300 s hält. Eine Überholung in dieser Zeit bleibt aber unbemerkt. Bestand, nicht durch den Plan verursacht. | `SPEC-119` Nr. 3, `SPEC-450` Nr. 6 b) | §3 Satztabelle; `KeycloakTarget.kt` · `request` | ja — Lesen | Zweites Senden ohne Schreibentscheid |

## Antwort zur Lesart in §6

Sie verträgt sich nicht mit „Status vor Text“. Genügt der Status, soll der Connector nicht auf den Text warten:

| Aufruf | Was die Klasse bestimmt | Text bleibt aus |
|---|---|---|
| schreibend, jeder Status | Status und Kopfzeilen | ohne Wirkung; der Connector schließt den Strom sofort |
| lesend oder Token, kein 2xx | Status und Kopfzeilen | ebenso |
| lesend oder Token, 2xx | der Text | Ablauf der Frist: `RETRYABLE` |
| jeder, keine vollständigen Kopfzeilen | — | Ablauf: schreibend `OUTCOME_UNKNOWN`, sonst `RETRYABLE` (Bestand) |

**Ist das sicher?** Ja. Ein 2xx zählt schon heute allein als angenommen und nie als Nachweis: Das Lesen danach
entscheidet. Bei 503 bleibt der Ausgang unbekannt. 401, 403 und 429 sagen, dass nichts gewirkt hat.

**Was es kostet:** wenig. Gemessen mit dem HTTP-Client der JDK 21 und 25, je 20 Aufrufe mit sofortigem Schließen: Bei
204 bleibt eine Verbindung für alle. Bei einem 403 mit kurzem Text baut der Client 5 (JDK 21) und 11 (JDK 25)
Verbindungen neu auf. Schreibende Aufrufe mit Erfolg enden bei Keycloak mit 204 oder mit 201 ohne Text.

Der Architect entscheidet, weil `SPEC-135` den Fall nicht ausdrücklich nennt. Vorschlag für einen Satz nach der Tabelle:

> Die Klasse folgt dem Status, sobald die Kopfzeilen der Antwort vollständig sind; der Connector wartet dann nicht auf
> ihren Text. Allein eine 2xx auf einen lesenden Aufruf oder am Token braucht ihn: Bleibt er bis zum Ende der Zeitgrenze
> aus oder reißt er ab, gilt die Zeile für lesende Aufrufe. Ohne vollständige Kopfzeilen gelten die Zeilen zu Timeout
> und Verbindungsabbruch.

## Wortlaut zu den Befunden

**F-1,** §2, zweiter Liefer-Punkt:

> **Ausgang nach dem Status:** Nach vollständigen Kopfzeilen bestimmt der Status das Ergebnis, ohne Warten auf den Text;
> allein eine 2xx beim Lesen und am Token braucht ihn, ohne ihn ist das Ergebnis `RETRYABLE`. Z-1 bis Z-6 und Z-9 sind
> grün, ihre Mutationen rot.

In §1 endet das Ziel entsprechend: „Der Ablauf vor den Kopfzeilen ergibt schreibend den unbekannten Ausgang; fehlt beim
Lesen oder am Token der Text, ist es der vorübergehende Fehler.“

**F-1 und F-2,** §3. Z-3 und Z-4 bleiben, gemeint ist jeweils ein 200. Die übrigen Zellen:

> | Z-1 Schreiben mit 200, Text bleibt aus | Entzug: Kopfzeilen mit 200 und angekündigter Länge, danach nichts | Ende
> deutlich vor der Zeitgrenze, angenommen; die neue Zuordnung folgt | Connector wartet auf den Text; Ergebnis ist
> `OUTCOME_UNKNOWN` |
>
> | Z-2 Text tröpfelt | Lesen mit 200, je ein Byte in kurzen Abständen, ohne Ende | Ende innerhalb der Obergrenze,
> `RETRYABLE` | Frist beginnt mit jedem Byte neu |
>
> | Z-5 Status ohne Text | Entzug und, eigener Lauf, Lesen mit 401, 403, 429 und 503, die letzten zwei mit
> `Retry-After`; Text bleibt aus | Ende deutlich vor der Zeitgrenze. 401: neues Token und Wiederholung. 403:
> `INSUFFICIENT_RIGHTS`, beim Entzug in `rejectedRevocations`. 429: `RETRYABLE`. 503: beim Entzug `OUTCOME_UNKNOWN`,
> beim Lesen `RETRYABLE`. 429 und 503 mit ihrem `Retry-After` | Fehlender Text macht den Ausgang unbekannt;
> `Retry-After` geht verloren |
>
> | Z-6 Anlage | 201 mit `Location`, Text bleibt aus | Kennung über `recordDelivered` gemeldet, kein zweites Anlegen |
> Anlage gilt als unbekannt |
>
> | Z-7 Eine Frist für beide Teile | wie im Plan, beim Lesen mit 200 | wie im Plan | wie im Plan |
>
> | Z-8 Nach dem Ende | nach dem Ablauf aus Z-3 und nach Z-1; Unterbrechung während des Lesens | wie im Plan | wie im
> Plan |
>
> | Z-9 Abbruch im Text | Der Server schließt nach den Kopfzeilen und einem Teil des Texts, beim Lesen mit 200 |
> `RETRYABLE` | Unvollständiger Text gilt als `OPERATION_REJECTED` |

In der Satztabelle trägt Z-5 `SPEC-135` „Klasse nach dem Status“ und `SPEC-166`. Die Zeile „Timeout bei schreibendem
Aufruf“ verweist auf den Bestand (`KeycloakTargetKindsTest`, ausbleibende Kopfzeilen).

**F-3:** „Rot vor Grün“ nennt nach diesem Schnitt Z-1 bis Z-8, ohne die Unterbrechung in Z-8 und die Gegenprobe in Z-7.
Beide sind schon grün, ebenso Z-9.

**F-4:** In der Satztabelle „der Aufruf hält das Budget ein“ auf den einzelnen Aufruf beschränken und das zweite Senden
nach 401 als Grenze nennen. Die Korrektur braucht einen eigenen Punkt: `beforeWrite` vor dem zweiten Senden, bei `STOP`
`STOPPED`. Sie passt in diesen Slice oder in slice-660; das wählt der Planner.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Beschreibung des Fehlers und §3 gegen `1e2d5d22b` | geprüft, ohne Befund außer F-2; `transmit` ist die einzige Stelle |
| „Einzige HTTP-Stelle im Hauptcode“ | geprüft, ohne Befund |
| Machbarkeit von Z-8 | gemessen, ohne Befund: Schließt ein anderer Thread den Strom, endet das Lesen nach 7 bis 11 ms. Eine Unterbrechung beendet es nach 1 ms und bleibt gesetzt (JDK 21 und 25) |
| Umfang, Reihenfolge vor slice-660, Rückführungen | geprüft, ohne Befund; eine Datei im Hauptcode, ein Slice |
| Frage zum Vertragsfall für jeden Connector | geprüft, ohne Befund; zu Recht keine Startbedingung. Die Erwartung dort folgt der Entscheidung zu F-1 |
| JDBC-Fristen von Tresor, Persistenz und Archiv | nicht geprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Bekannter Status als unbekannt gewertet · Behauptung über den Bestand nicht am Code
geprüft · Roter Fall nicht verlangt · Zweites Senden ohne Schreibentscheid

## Verdikt

**Noch nicht startbereit.** Es fehlen der Entscheid des Architects zu F-1 und die angepassten Zellen. Der Gegenstand und
der Schnitt sind richtig. F-2 bis F-4 blockieren nicht und gehen mit derselben Änderung ein.

**Läufe:** zwei Messungen am HTTP-Client der JDK 21 und 25 gegen einen gestellten Server. Kein Test des Repos und keine
Mutation gefahren; „rot“ und „grün“ folgen aus dem Code.

## Übergabe

An den Architect: der Satz zu `SPEC-135`. An den Planner: F-1 bis F-4 nach dem Entscheid.
