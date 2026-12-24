# Review-Report: Nachschau slice-732, Gegenstelle ohne TLS — 2026-12-24

**Review-Art:** Code — Nachschau auf die Ergänzung des Slice. Die DoD prüft der Verifier.

**Gegenstand:** `slice-732-verbindung-nach-einer-antwort-ohne-text-behalten`, Diff `4c1dffc1f..0b7713f8b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Slice-Plan, §1 bis §3, §6 und §7 zur Gegenstelle ohne TLS; Code-Review und Nachschau vom selben Tag
- [SPEC-141](../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction) Nr. 3 b),
  [SPEC-135](../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api)
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)
- `AGENTS.md` (Hard Rules); Plan von `slice-717`
- Quelltext von `java.net.http` und `sun.security.ssl` aus den gepinnten JDKs 21.0.13.1 und 25.0.5.1

**Verfahren:** Diff und Quelltext der Plattform gelesen, dazu eine eigene Probe am `HttpClient` ohne den Connector. Kein
Testlauf des Repos; Fälle, Mutationen und Lastmessung stehen in §7 des Plans und gehören dem Verifier.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | §1 sagt, eine Gegenstelle ohne TLS ende „immer“ mit `TRANSPORT_NOT_SECURED`, die DoD „verpackt oder nicht“. Sieht das erste Byte des Klartexts nach TLS aus (`0x15`, `0x16`, manche ab `0x80`), nennt die Plattform eine andere Meldung („Unrecognized record version … , plaintext connection?“). Verpackt bleibt das ein Verbindungsabbruch. Eine Antwort in HTTP ist nicht betroffen. | SPEC-141 Nr. 3 b); Plan §1 und §2 | Slice-Plan §1 · „Eine Gegenstelle ohne TLS endet immer“; §2 · „verpackt oder nicht“ | nein | DoD sagt mehr zu als gebaut |
| N-2 | LOW | Eine geänderte KDoc-Zeile hat 150 Zeichen; vorher war dort keine über 120. | Reviewer-Skill, Kotlin-Zeile über 120 Zeichen | `KeycloakTarget.kt:52` · „die Grenze nennt [Transport.send]“ | nein | Kotlin-Zeile über 120 Zeichen |
| N-3 | LOW | §6 schlägt die Restgrenze für `slice-717` vor, dessen Plan nennt sie aber nicht. Ohne Eintrag dort hat das Risiko bei der Closure keinen Träger. | Plan §6; `v7.0.0` · `regelwerk/modul-05-planning-harness.md` §Offene Risiken | Slice-Plan §6 · „vorgeschlagen für“ | nein | Restrisiko ohne Träger |

### Vorschläge

- **N-1:** In §1 und §2 „eine Gegenstelle, die in HTTP ohne TLS antwortet“ schreiben und in §1 unter „Andere verpackte
  Fehler“ ergänzen: „auch Klartext, dessen erstes Byte einem TLS-Satz gleicht“. Die zweite Meldung nicht mit erkennen:
  Sie kann auch nach dem Handshake fallen.
- **N-2:** Zeile umbrechen.
- **N-3:** Bis zur Closure im Plan von `slice-717` ergänzen, dass die umhüllende `SSLEngine` Fehler vor dem Ende des
  Handshakes kennzeichnet, mit einem Fall für einen verpackten Alert `internal_error`, lesend und schreibend.

## Antworten

### 1. Erkennung am Meldungstext: vertretbar

- **Kein besseres Merkmal:** Nach dem Senden kommen dieselben Typen in derselben Hülle; der Typ allein ergäbe bei einem
  schreibenden Aufruf ein falsches dauerhaftes Ende.
- **Sicherer Rückfall:** Ändert sich der Text, gilt wieder der Verbindungsabbruch: lesend `RETRYABLE`, schreibend
  `OUTCOME_UNKNOWN`. Ein Geheimnis ist in keinem Fall gesendet.
- **Änderung fällt auf:** V-10 hält den Text an der echten `SSLEngine` beider JDKs, V-8 hält ihn als eigenes Literal.
- **Sprache:** Der Text steht fest im Quelltext und wird nicht übersetzt. Die Probe lief mit deutscher Einstellung.

### 2. Schreibender Aufruf nach dem Senden: nicht betroffen

- Die Meldung fällt nur, solange `formatVerified` nicht gesetzt ist. Der erste TLS-Satz der Gegenstelle setzt es, und
  nichts setzt es zurück. Ohne diesen Satz gibt es keinen Handshake und damit keine gesendete Anfrage; frühe Daten
  sendet der Client der JDK nicht. Beide JDKs sind hier gleich.
- Eine Verbindung aus dem Vorrat hat den Satz schon gesehen, dort kann die Meldung nicht mehr fallen.
- Eine Wiederholung auf einer neuen Verbindung könnte einen früheren, gesendeten Versuch verdecken. Der `HttpClient`
  wiederholt nach dem Senden aber nur `GET` und `HEAD`. Anders wäre es allein mit der Systemeigenschaft
  `jdk.httpclient.enableAllMethodRetry`, die das Projekt nicht setzt.
- Probe mit `DELETE`, TLS 1.2 und 1.3, JDK 21 und 25:

| Gegenstelle | Aufrufe | Meldung |
|---|---|---|
| Klartext als erste Antwort | 6000 | immer `WITHOUT_TLS`, hier stets unverpackt |
| nach der vollständigen Anfrage ein kaputter TLS-Satz | 100 | verpackt, `SSLException` „(bad_record_mac) Tag mismatch“ |
| nach der vollständigen Anfrage Klartext | 100 | verpackt, `IOException` „BUFFER_UNDERFLOW with EOF …“ |

### 3. Fälle und KDoc

- **V-8** belegt die Hülle, lesend und schreibend. **V-9** hält die Gegenrichtung: ein anderer TLS-Fehler und ein
  Abbruch ohne TLS-Fehler behalten ihre Klasse. **V-10** belegt den Text und dass er nach dem Handshake nicht kommt.
- Die gestellte Hülle in V-8 und V-9 gleicht der echten: gleiche Typen, gleiche Meldung.
- Die KDoc-Sätze in `Transport.kt` und `KeycloakTarget.kt` stimmen mit dem Code überein. Dass `SSLHandshakeException`
  nie verpackt wird, wie der Plan sagt, bestätigt der Quelltext beider JDKs.

### 4. Restgrenze

Richtig beschrieben: Andere verpackte Fehler des Aufbaus lassen sich in `Transport` nicht sicher von einem Fehler nach
dem Senden trennen, und sie enden auf der vorsichtigen Seite. Die umhüllende `SSLEngine` ist der passende Weg, und
`slice-717` plant ohnehin eine. Es fehlt der Eintrag dort (N-3).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `Transport.kt` | geprüft, ohne Befund |
| `KeycloakTarget.kt` | geprüft, N-2 |
| `TransportTest.kt` | geprüft, ohne Befund |
| Slice-Plan | geprüft, N-1 und N-3 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** DoD sagt mehr zu als gebaut · Kotlin-Zeile über 120 Zeichen · Restrisiko ohne Träger

## Verdikt

**Merge-blockierend:** nein. Die Korrektur ist richtig und kann einen gesendeten schreibenden Aufruf nicht treffen.
N-1 bis N-3 ändern allein Text und brauchen keine weitere Nachschau.

**Übergabe:** Findings an den Implementer, Finding-Klassen in die Closure §7. Stempel und Matrix stammen vom Stand
davor; die Läufe aus §2 des Plans folgen am Endstand. Der Report ersetzt keine Verifikation.
