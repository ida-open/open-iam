# Slice slice-732: Verbindung nach einer Antwort ohne Text am Keycloak-Connector behalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle (Korrektur am Bestand aus
[slice-714](../done/slice-714-zeitgrenze-ueber-den-ganzen-aufruf-am-keycloak-connector.md), vor `slice-717`).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) ·
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) ·
[ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

**Berührte Spec-Stellen:** gelesen und nicht geändert: `SPEC-135` („Text der Antwort“, Zeilen zu Timeout und
Verbindungsabbruch) · `SPEC-141` Nr. 3 b) · `SPEC-163` · `SPEC-542` Anm. 10 Nr. 6 und Nr. 7

**Verantwortlich:** Claude (Implementer), Zweig slice-732.

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Nach einer Antwort ohne Text nutzt der Keycloak-Connector dieselbe Verbindung für den nächsten Aufruf, auch
unter Last. Eine Gegenstelle, die in HTTP ohne TLS antwortet, endet mit `TRANSPORT_NOT_SECURED`, auch wenn der
`HttpClient` den Fehler verpackt.

**Ergänzt am 2026-12-24, Grund:** Der Durchlauf dieses Slice stieß auf den zweiten Fehler (§3). Er liegt in derselben
Klasse und macht `make test` in jedem Slice unzuverlässig.

**Befund:** `UnneededText` in `Transport.kt` meldete sein Ergebnis vor diesem Slice schon mit den Kopfzeilen. Bei 200
mit `Content-Length: 0` hatte die Plattform die Verbindung dann womöglich noch nicht zurückgelegt, und der nächste
Aufruf baute eine neue auf. Messung des Implementers unter Last: 1112 neue Verbindungen bei 1200 Aufrufen, mit der
Korrektur 0 bei 1200.

**Folge:** Der Fall „eine Antwort ohne Text behält die Verbindung“ (`KeycloakTargetDeadlineTest`) war unter Last rot.
Das KDoc von `UnneededText` und die Zelle Z-13 aus slice-714 stimmten nicht. Ergebnis und Zeitgrenze eines Aufrufs
waren nicht betroffen; im Betrieb kostete es zusätzliche TLS-Handshakes.

**Grundlage:** Die Spezifikation sagt die Wiederverwendung einer Verbindung nicht zu, weder in `SPEC-135` noch in
`SPEC-163`. Der Slice stellt her, was KDoc und Fall des Connectors nennen, und ändert die Spezifikation nicht. Das
dauerhafte Ende ohne TLS verlangen `SPEC-141` Nr. 3 b) und
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) (Negative); neu festgelegt wird
nichts.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Eine Zusage zur Wiederverwendung in der Spezifikation — kein Vertrag hängt daran.
- Eine angekündigte, aber nicht gebrauchte Antwort zu Ende lesen, um ihre Verbindung zu behalten — `SPEC-135` lässt den
  Connector nicht auf sie warten; der Abbruch schließt die Verbindung weiter.
- Die Hülle um den TLS-Fehler in `NeededText.onError` —
  [slice-717](../open/slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) entscheidet darüber.
- Andere verpackte Fehler aus dem TLS-Aufbau, etwa ein Alert `internal_error` der Gegenstelle — `Transport` kann sie
  nicht sicher von einem Fehler nach dem Senden unterscheiden (§3). Sie enden wie bisher als Verbindungsabbruch. Das
  gilt auch für Klartext, dessen erstes Byte einem TLS-Satz gleicht: Die Plattform meldet ihn mit „Unrecognized record
  version …, plaintext connection?“, und diese Meldung kann auch nach dem Handshake fallen. HTTP beginnt nie so.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Verbindung bleibt:** Eine Antwort ohne angekündigten Text endet erst, wenn die Plattform sie abgeschlossen hat.
      V-1 bis V-3 sind grün, ihre Mutationen rot; das KDoc von `UnneededText` nennt genau dieses Verhalten. Der Fall
      „eine Antwort ohne Text behält die Verbindung“ trägt kein `@spec SPEC-135` mehr (§3).
- [x] **Kein Hänger:** Angekündigter Text wird weiter abgebrochen, ein Fehler beendet die Antwort, und die Zeitgrenze
      des Aufrufs gilt; stehen die Kopfzeilen bei ihrem Ablauf fest, zählt ihr Status. V-4 bis V-7 sind grün, ihre
      Mutationen rot.
- [ ] **Gegenstelle ohne TLS:** Eine Gegenstelle, die in HTTP ohne TLS antwortet, endet mit `TRANSPORT_NOT_SECURED`, ob
      der `HttpClient` den Fehler verpackt oder nicht, lesend und schreibend (Ausnahme in §1). Ein Abbruch, nach dem die
      Anfrage gesendet sein kann, behält seine Klasse. V-8 bis V-10 sind grün, ihre Mutationen rot; die Lastmessung aus
      §7 ergibt danach auf JDK 21 und 25 kein `RETRYABLE`.

### Abnahme- und Closure-Pflichten

- [x] Rot vor Grün: V-2 läuft zuerst gegen den unveränderten Ablauf und ist rot. V-1 kann dort ohne Last grün sein;
      dafür steht die Messung.
- [x] Messung, kein Gate: gleiche Zahl Aufrufe unter Last vor und nach der Korrektur, je JDK (21 und 25) und je Antwort
      (200 mit Länge 0, 204). §7 nennt Commit, Aufbau, Last und Zahl der neuen Verbindungen. Nach der Korrektur ist sie
      in jedem Lauf 0.
- [x] Bestand: Kein Fall entfällt oder zieht um (`make umzugsbilanz`); Z-1 bis Z-15 aus slice-714 bleiben grün.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [x] `make test` (JDK 21 und 25), `make contract-test` und `make spec-abdeckung` mit Exit 0; die Matrix ist neu
      erzeugt.
- [x] Integration (`SPEC-542` Anm. 10 Nr. 6 a)): Die Hauptquelle des Connectors ändert sich, sein Integrationsstempel
      wird ungültig. `make integration-test` läuft am Stand der Verifikation, die Stempel sind committet;
      `make stempel-check` nennt danach keine Einheit ohne gültigen Stempel.
- [x] E2E (`SPEC-542` Anm. 10 Nr. 7): Der Diff ändert nach §3 keinen Auslöser, deshalb läuft keines. §7 belegt es mit
      `git diff --name-only` gegen `main`; kommt doch einer hinzu, laufen alle E2E-Targets.
- [ ] `make gates` mit Exit 0. — Exit 0 auf `3395f90ef`; der Lauf auf `main` steht aus, siehe §7.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung angefallen ist.
      Zu prüfen sind `BEO-ALL/kommentar-beschreibt-nicht-den-code` und
      `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`. `BEO-ALL/flackernder-fall-unter-last` passt nicht ohne Weiteres: Die
      Ursache lag hier im geprüften Code.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [ ] Die nächste Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register), auch für wellenlose Arbeit.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/Transport.kt` | update | `UnneededText`: Mit angekündigtem Text ist das Ergebnis sofort da. Ohne einen ist es mit `onComplete` oder `onError` da; KDoc dazu. Für V-2 und V-5 ist die Klasse im Modul sichtbar (`internal`). `Transport.send` merkt sich die Kopfzeilen und liefert nach Ablauf, Abbruch und Unterbrechung deren Status (V-7). `classified` erkennt die verpackte Meldung einer Gegenstelle ohne TLS (V-8) |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/KeycloakTargetDeadlineTest.kt` | update | V-1, V-3, V-4 und V-6; Tag am Fall aus Z-13 |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/UnneededTextTest.kt` | neu | V-2 und V-5 unmittelbar am Empfänger, ohne Netz und ohne Last |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/TransportTest.kt` | neu | V-7 bis V-9 an `Transport` mit einem gestellten `HttpClient`, V-10 an der `SSLEngine` der JDK; ohne Netz und ohne Last |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/io/github/pt9912/openiam/iam/connector/keycloak/TargetTestBase.kt` | update | `VerbatimServer` für V-4 und V-6: Der Server der JDK sendet weder einen Text bis zum Ende der Verbindung noch unvollständige Kopfzeilen |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel allein aus den Läufen |

Träger ist `make test` auf JDK 21 und 25.

| Zelle | Eingang | Erwartung | Rote Mutation |
|---|---|---|---|
| V-1 200 mit Länge 0 | Deaktivieren und zwei Entzüge nacheinander; eigener Lauf: ein lesender Aufruf mit 404 und Länge 0, danach ein weiterer | Alle Aufrufe eines Laufs gehen über dieselbe Verbindung, der Ausgang folgt dem Status | Jede Antwort ohne gebrauchten Text gilt als angekündigt und wird abgebrochen |
| V-2 Ende erst mit dem Abschluss | Empfänger ohne angekündigten Text: `onSubscribe`, danach `onComplete` | Vor `onComplete` ist das Ergebnis nicht fertig, danach leer und fertig | Ergebnis mit den Kopfzeilen fertig (Stand vor diesem Slice); `onComplete` beendet nicht |
| V-3 204 | Wie V-1 mit 204, ohne `Content-Length` | Alle Aufrufe über dieselbe Verbindung | Die Mutation aus V-1 lässt 204 grün (Beleg in slice-714); rot ist: Der Connector meldet nach jeder Antwort `Connection: close` an |
| V-4 Angekündigter Text | Entzug mit 200, je ein Lauf mit Länge größer 0, in Stücken und bis zum Ende der Verbindung; der Text bleibt aus | Ende deutlich vor der Zeitgrenze, angenommen; der Server sieht die Verbindung geschlossen | Wartet auch bei angekündigtem Text auf den Abschluss; bricht nicht ab |
| V-5 Fehler | Empfänger ohne angekündigten Text: `onSubscribe`, danach `onError` | Ergebnis ist leer und fertig: Die Kopfzeilen liegen vor, der Status gilt | `onError` beendet nicht; `onError` macht den Ausgang zum Fehler |
| V-6 Zeitgrenze | Entzug: Kopfzeilen mit 200 und `Content-Length: 0`, die Leerzeile danach fehlt | Ende an der Zeitgrenze mit `OUTCOME_UNKNOWN`, die Verbindung ist geschlossen | Warten auf die Antwort ohne Frist |
| V-7 Ende nach den Kopfzeilen | Kopfzeilen mit Länge 0 und `Retry-After` liegen vor, der Abschluss fehlt; je ein Lauf mit Ablauf, Unterbrechung und Verbindungsabbruch: schreibend 200 und 429, lesend 403 und 200 | Status und `Retry-After` der Antwort; lesend 200 bleibt `RETRYABLE`; die Unterbrechung bleibt gesetzt | Stand vor V-7: Ablauf, Unterbrechung oder Abbruch verwirft den Status; `Retry-After` geht verloren; lesend 200 zählt schon mit den Kopfzeilen; die Unterbrechung geht verloren |
| V-8 Gegenstelle ohne TLS, verpackt | Der `HttpClient` scheitert vor den Kopfzeilen mit `IOException`, Ursache ist die `SSLException` „Unrecognized SSL message, plaintext connection?“; je lesend und schreibend | `PERMANENT` mit `TRANSPORT_NOT_SECURED` | Prüfung nur der äußeren Ausnahme (Stand vor dieser Ergänzung) |
| V-9 Andere Abbrüche | Vor den Kopfzeilen, je lesend und schreibend: `IOException` mit einer anderen `SSLException` (`bad_record_mac`) als Ursache; `IOException` ohne Ursache. Nach den Kopfzeilen: TLS-Fehler im Text einer lesenden 200 | Lesend `RETRYABLE`, schreibend `OUTCOME_UNKNOWN` | Suche nach einer `SSLException` in der ganzen Ursachenkette; jede `SSLException` als direkte Ursache |
| V-10 Meldung der Plattform | `SSLEngine` als Client: Klartext als erste Antwort; Klartext nach vollständigem Handshake, TLS 1.2 und 1.3 | Als erste Antwort genau die Meldung aus V-8; nach dem Handshake eine andere oder keine Ausnahme | Anderer Text in der Konstante |

Lässt sich die Mutation einer Zelle nicht wie genannt herstellen, nennt der Implementer hier eine andere, die dieselbe
Erwartung bricht. Alle ließen sich wie genannt herstellen. Bei V-3 gibt die Mutation dazu die Eigenschaft
`jdk.httpclient.allowRestrictedHeaders` frei, sonst nimmt der `HttpClient` die Kopfzeile `Connection` nicht an.

„Alle Aufrufe eines Laufs“ in V-1 und V-3 sind auch Token, Selbsttest und lesende Aufrufe: Die Fälle verlangen genau
eine Verbindung über alle.

**Tag am Fall aus Z-13:** `@spec SPEC-135` entfällt. Der Fall prüft die Verbindung, und dazu sagt `SPEC-135` nichts. Das
KDoc nennt sie als Eigenschaft des Connectors, die die Spezifikation nicht zusagt. `SPEC-135` verliert keinen Nachweis:
„Klasse nach dem Status, ohne Warten auf den Text“ tragen Z-1, Z-5 und Z-6 aus slice-714. V-4 und V-7 tragen diesen Tag,
V-6 trägt `SPEC-163` und `SPEC-135` (Timeout bei einem schreibenden Aufruf). V-1 bis V-3 und V-5 bleiben ohne Tag,
das ist kein Versäumnis.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD: Antwort ohne angekündigten Text endet mit dem Abschluss | V-1 bis V-3, Unit; Messung |
| DoD: angekündigter Text wird abgebrochen | V-4, Unit; Bestand Z-1 und Z-8 |
| DoD: ein Fehler beendet die Antwort | V-5, Unit |
| `SPEC-135`: Klasse nach dem Status, ohne Warten auf den Text | V-4, V-7; Bestand Z-1, Z-5, Z-6 |
| `SPEC-135`: Timeout bei einem schreibenden Aufruf | V-6 |
| `SPEC-141` Nr. 3 b), [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) Negative: ohne Absicherung dauerhaft `TRANSPORT_NOT_SECURED` | V-8, V-10; Bestand in `KeycloakTargetTest`; Lastmessung |
| `SPEC-135`: Verbindungsabbruch lesend und schreibend | V-9 |
| `SPEC-163`: Budget je Aufruf | V-6; Bestand Z-2 bis Z-4, Z-7 |
| Fitness Function von [ADR-0018](../../adr/0018-provisionierungsziele-connector-vertrag.md) | Vertragsfälle je Connector: Bestand in `make contract-test`, unverändert; die übrigen Zeilen betrifft der Slice nicht |
| Fitness Function von [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | Läufe nach §2; kein eigener Fall |

**Gegenstelle ohne TLS:** `KeycloakTargetTest`, „eine Gegenstelle ohne TLS hinter https ist TRANSPORT_NOT_SECURED …“,
war in `make test` auf `c8bcd9d9d` rot (JDK 21, `reasonCode` fehlt). Den Fehler im Connector hat schon `main`. Antwortet
die Gegenstelle im Klartext, meldet der `HttpClient` der JDK das meist als `SSLException`, selten aber als
`IOException` mit der `SSLException` als Ursache. `Transport.classified` sah nur die äußere Ausnahme und meldete
`RETRYABLE`. Das betrifft jedes Ziel, das so antwortet, nicht allein den Testserver.

**Woran `Transport` ihn erkennt:** Am Typ geht es nicht. Bricht TLS nach dem Senden, kommt dieselbe Hülle um eine
`SSLException`, und schreibend ist der Ausgang dann unbekannt (Messung in §7). Sicher ist allein die Meldung
„Unrecognized SSL message, plaintext connection?“: JDK 21 und 25 werfen sie in `SSLEngineInputRecord` nur, solange die
Gegenstelle noch keinen gültigen TLS-Satz geschickt hat. Bis dahin ist keine Anfrage gesendet. Die Meldung ist keine
dokumentierte Zusage der Plattform; V-10 hält sie auf beiden JDKs. Ändert sie sich, gilt der Fehler wieder als
Verbindungsabbruch, nie umgekehrt. Fehler des Aufbaus mit `SSLHandshakeException` verpackt der `HttpClient` nicht.

**Zustandsraum:**

| Achse | Stände |
|---|---|
| Aufruf | schreibend · lesend mit einem anderen Status als 2xx · lesend mit 2xx (V-7) |
| Text | keiner: Länge 0 (V-1), 204 (V-3) · angekündigt: Länge größer 0, in Stücken, bis zum Ende der Verbindung (V-4) |
| Fehler vor den Kopfzeilen | Gegenstelle ohne TLS, verpackt (V-8), unverpackt (Bestand in `KeycloakTargetTest`) · anderer TLS-Fehler, verpackt (V-9) · Abbruch ohne TLS-Fehler (V-9) |
| Ende der Antwort | Abschluss (V-2) · Fehler (V-5) · Kopfzeilen unvollständig (V-6) · Ablauf, Unterbrechung oder Abbruch nach den Kopfzeilen, vor dem Abschluss (V-7) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Nutzer hat Anlage und Bau am 2026-12-24 freigegeben. Der Slice wartet auf keinen
anderen und auf keine Welle.

**Bindung nach außen:** Er liegt in `done/`, bevor
[slice-717](../open/slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) beginnt; beide ändern den
Connector.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Messung zeigt auch bei 204 neue Verbindungen, und die
  Ursache liegt außerhalb von `UnneededText`; dann trägt ein eigener Slice diesen Teil.
- `in-progress` → `open` (blockiert): Eines der beiden JDKs legt die Verbindung erst nach dem Abschluss zurück; dann
  trägt die Lösung dort nicht, und der Weg ist neu zu entscheiden.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Liefer-Punkte sind belegt, die Messung und die Läufe nach §2 stehen in §7, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Dass die Plattform die Verbindung vor dem Abschluss zurücklegt, ist ihr Verhalten, keine dokumentierte Zusage; ein
  neues JDK kann es ändern. V-1 zeigt das ohne Last womöglich nicht. — **Ausgang:** weiter offen, im Register als
  [Plattformverhalten ohne Zusage](../observations/BEO-ALL/plattformverhalten-ohne-zusage/evidence/slice-732.md). Auf
  den gepinnten JDKs 21.0.13.1 und 25.0.5.1 stimmt die Reihenfolge (Review und Verifikation am Quelltext, Messung in
  §7).
  Ändert sie sich, kostet das TLS-Handshakes; kein Ergebnis eines Aufrufs hängt daran.
- Die Meldung, an der `Transport` eine Gegenstelle ohne TLS erkennt, kann ein neues JDK ändern. V-10 wird dann rot. —
  **Ausgang:** entfallen. V-10 läuft in `make test` auf beiden JDKs und fängt die Änderung ab. Bis dahin endete der
  verpackte Fehler als Verbindungsabbruch, also auf der vorsichtigen Seite.
- Ein anderer Fehler aus dem TLS-Aufbau kann verpackt als Verbindungsabbruch enden (§1). Eine eigene `SSLEngine`, die
  Fehler vor dem Ende des Handshakes selbst kennzeichnet, schlösse das. Träger ist
  [slice-717](../open/slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) (§6 und Zelle TA-13). —
  **Ausgang:** weiter offen, übernommen von `slice-717`: Dessen DoD, Zelle TA-13 und §6 tragen es.

## 7. Closure-Notiz

**Closure, vorbereitet am 2026-12-24.** Nach einer Antwort ohne Text nutzt der Keycloak-Connector dieselbe Verbindung
weiter. Stehen die Kopfzeilen fest, gilt ihr Status auch nach Ablauf, Unterbrechung oder Abbruch. Eine Gegenstelle, die
in HTTP ohne TLS antwortet, endet mit `TRANSPORT_NOT_SECURED`, auch wenn der `HttpClient` den Fehler verpackt.

- **Offen vor `done/`:** Die Verifikation endet bei `9eac3ed35`. V-8 bis V-10 kamen danach und ändern `Transport.kt`.
  Die Nachschau hat Code, Plattform und Fälle gelesen und trägt sie; Fälle, Mutationen und Lastmessung weist sie dem
  Verifier zu. Der Punkt ist sicherheitskritisch, und seine roten Mutationen hat bisher allein der Implementer
  beobachtet. Offen bleiben deshalb der dritte Liefer-Punkt, die Mutationen und „Review und Verifikation“.
- **Was hat funktioniert:** Die Fälle liefen zuerst gegen den unveränderten Ablauf und waren dort rot. Die Messung
  zeigte die Ursache, die ohne Last kaum auftritt.
- **Was ging anders als geplant:**
  - F-1: Ein Ablauf nach den Kopfzeilen verwarf Status und `Retry-After`. Der Slice schließt das mit V-7.
  - Der Umfang wuchs um die Gegenstelle ohne TLS (§1), weil `make test` daran einmal rot war.
- **Läufe und Befunde:** Abschnitte unten. Der Gate-Nachweis nennt `3395f90ef`; danach ändern sich allein
  Markdown-Dateien unter `docs/`. `stempel.sh check` nennt keine Einheit ohne gültigen Stempel. Kein E2E-Auslöser.
- **Ausstehend:** `make gates` auf `main` nach dem Merge dieses Slice, dort auch `make spec-abdeckung`.
- **Übergabe:** [slice-717](../open/slice-717-tls-profil-bauen-und-am-keycloak-connector-durchsetzen.md) übernimmt die
  übrigen verpackten Fehler des TLS-Aufbaus (TA-13).
- **Lerneintrag, benannte Lücke:** Ein seltener roter Lauf von `make test` wurde nachgestellt statt wiederholt und war
  ein Fehler im Connector, den schon `main` hatte: 2 bis 6 von rund 18000 Aufrufen. Der vorhandene Fall traf ihn nur
  zufällig, weil er die Form des Fehlers der Plattform überließ. V-8 stellt sie fest ein.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Ein seltener roter Lauf gilt erst als Fehler des Tests, wenn
  er nachgestellt und die Ursache dort belegt ist. Ändert ein Slice nach der Verifikation Hauptquellen, liest der
  Verifier den neuen Teil, bevor der Slice schließt.
- **Beobachtungs-Register:** Belege zu
  [Fall flackert unter Last](../observations/BEO-ALL/flackernder-fall-unter-last/evidence/slice-732.md) (Gegenstück:
  Ursache im Code),
  [Kommentar neben dem Code](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-732.md) (F-3),
  [Tag nennt mehr als der Fall](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-732.md)
  (Z-13), [DoD sagt Ungebautes zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-732.md) (N-1) und neu
  [Plattformverhalten ohne Zusage](../observations/BEO-ALL/plattformverhalten-ohne-zusage/evidence/slice-732.md).
  F-2, F-4, N-2, N-3 und V-B sind im Slice behoben, F-5 verlangt nichts; ohne Eintrag.
- **Risiken aus §6:** eines entfallen, zwei weiter offen; Ausgänge dort.

### Belege des Baus

**Rot vor Grün:** Commit `5ff04b2b3` trägt die Fälle bei unverändertem Ablauf. Rot sind dort V-2 und V-5, je auf JDK 21
und 25: „fertig vor dem Ende ==> expected: <false> but was: <true>“. V-1, V-3, V-4 und V-6 waren in diesem Lauf grün;
für V-1 steht die Messung.

**Messung:** vorher auf `5ff04b2b3`, nachher auf `9233bdad8`, je in einer Wegwerfkopie. Aufbau: ein `HttpClient` wie im
Connector, ein HTTPS-Server auf `127.0.0.1`, 1200 `DELETE` nacheinander über `Transport.send`; gezählt ist jeder Wechsel
des Client-Ports nach der ersten Verbindung. Last: 40 rechnende Threads in derselben JVM auf 20 Kernen. Auf dem Rechner
liefen daneben andere Builds, auch in den Läufen ohne eigene Last. JDK 21.0.13.1 und 25.0.5.1.

| Antwort | Last | JDK | Neue Verbindungen vorher | Nachher |
|---|---|---|---|---|
| 200, Länge 0 | 40 Threads | 21 | 1097 | 0 |
| 200, Länge 0 | 40 Threads | 25 | 1132 | 0 |
| 200, Länge 0 | keine eigene | 21 | 0 | 0 |
| 200, Länge 0 | keine eigene | 25 | 904 | 0 |
| 204 | 40 Threads | 21 und 25 | 0 | 0 |
| 204 | keine eigene | 21 und 25 | 0 | 0 |

204 war schon vorher unauffällig. Das ganze `apply` aus V-1 und V-3 unter derselben Last, je 100 Läufe, mehr als eine
Verbindung: mit 200 vorher 95 (JDK 21) und 89 (JDK 25), nachher 0; mit 204 vorher und nachher 0.

**Mutationen:** in einer Wegwerfkopie auf `9233bdad8`, je auf JDK 21 und 25 mit `KeycloakTargetDeadlineTest` und
`UnneededTextTest`. Ohne Mutation sind beide Klassen grün.

| Mutation | Rote Fälle |
|---|---|
| V-1: jede Antwort ohne gebrauchten Text gilt als angekündigt | „eine Antwort ohne Text behält die Verbindung“ (mit 200; 204 blieb grün), „ein Lesen mit 404 ohne Text behält die Verbindung“ |
| V-2: Ergebnis mit den Kopfzeilen fertig | „eine Antwort ohne Text endet erst mit dem Abschluss“, „ein Fehler beendet eine Antwort ohne Text ohne Ausnahme“ |
| V-2: `onComplete` beendet nicht | „eine Antwort ohne Text endet erst mit dem Abschluss“, die beiden Fälle aus V-1 und weitere |
| V-3: jeder Aufruf meldet `Connection: close` an | „eine Antwort ohne Text behält die Verbindung“, schon mit 204, und „ein Lesen mit 404 ohne Text behält die Verbindung“ |
| V-4: wartet auch bei angekündigtem Text auf den Abschluss | „einen angekündigten Text bricht der Entzug in jeder Form ab“ und vier Fälle aus slice-714 |
| V-4: bricht den Text nicht ab | „einen angekündigten Text bricht der Entzug in jeder Form ab“, „nach einem Entzug ohne Text ist die Verbindung geschlossen …“ |
| V-4: ein Text in Stücken gilt nicht als angekündigt | „einen angekündigten Text bricht der Entzug in jeder Form ab“ |
| V-4: ein Text bis zum Ende der Verbindung gilt nicht als angekündigt | „einen angekündigten Text bricht der Entzug in jeder Form ab“ |
| V-5: `onError` beendet nicht | „ein Fehler beendet eine Antwort ohne Text ohne Ausnahme“ |
| V-5: `onError` macht den Ausgang zum Fehler | „ein Fehler beendet eine Antwort ohne Text ohne Ausnahme“ |
| V-6: Warten ohne Frist | „ohne das Ende der Kopfzeilen endet ein Entzug mit der Länge 0 an der Zeitgrenze“ und fünf Fälle aus slice-714 |

**V-7, nach dem Review (F-1):** Auf `3736f70f6`, mit den Fällen und dem Ablauf ohne die Korrektur, sind alle drei Fälle
aus `TransportTest` rot, je auf JDK 21 und 25. Auf `b18504072` sind sie grün, ebenso `UnneededTextTest` und alle Klassen
`KeycloakTarget*Test`. Mutationen auf `b18504072`, je auf beiden JDKs rot:

| Mutation | Rote Fälle |
|---|---|
| der Ablauf verwirft den Status | „läuft die Zeitgrenze nach den Kopfzeilen ab, gilt der Status“ |
| die Unterbrechung verwirft den Status | „bei einer Unterbrechung nach den Kopfzeilen gilt der Status“ |
| der Verbindungsabbruch verwirft den Status | „bricht die Verbindung nach den Kopfzeilen ab, gilt der Status“ |
| die Unterbrechung geht verloren | „bei einer Unterbrechung nach den Kopfzeilen gilt der Status“ |
| lesend 200 zählt schon mit den Kopfzeilen | alle drei |
| lesend 403 geht verloren, allein schreibende Aufrufe behalten den Status | alle drei |
| `Retry-After` geht verloren | alle drei |

**Gegenstelle ohne TLS** (§3): Aufbau des Falls aus `KeycloakTargetTest` in einer Wegwerfkopie, `readState` am
Connector gegen den `HttpServer` der JDK, 40 rechnende Threads in derselben JVM.

| Stand | JDK | Aufrufe | `RETRYABLE` statt `TRANSPORT_NOT_SECURED` |
|---|---|---|---|
| `018718840` (`main`) | 21 | 20638 | 4 |
| `018718840` (`main`) | 25 | 18416 | 2 |
| `c8bcd9d9d` | 21 | 17538 | 6 |
| `c8bcd9d9d` | 25 | 18204 | 2 |

In einem Teil dieser Reihen gab die Kopie die Ausnahme aus, 11-mal und immer dieselbe:
`IOException: HTTP/1.1 header parser received no bytes`, Ursache
`SSLException: Unrecognized SSL message, plaintext connection?`. Erzwungene Formen, je Reihe mindestens 20 Aufrufe,
beide JDKs, ruhig und unter Last:

| Gegenstelle | Ausnahme des Clients | Ergebnis des Connectors |
|---|---|---|
| antwortet, danach FIN, RST oder ungelesener Rest | `SSLException` oder `SSLHandshakeException` | `TRANSPORT_NOT_SECURED` |
| schließt ohne Antwort, mit FIN, oder mit RST nach dem Lesen | `SSLHandshakeException` | `TRANSPORT_NOT_SECURED` |
| RST sofort nach der Annahme, mit und ohne Antwort | meist `SSLHandshakeException`, selten `ConnectException` | meist `TRANSPORT_NOT_SECURED`, bei `ConnectException` `RETRYABLE` |

Bei `ConnectException` kam die Verbindung nicht zustande, bevor TLS begann; das ist ein Verbindungsabbruch nach
`SPEC-135`. Ein Zertifikat ohne passenden Anker endete auf beiden Ständen in allen 11120 Aufrufen mit
`TRANSPORT_NOT_SECURED`.

**Korrektur zur Gegenstelle ohne TLS** (V-8 bis V-10): Auf `2d254ecc5`, mit den Fällen ohne die Korrektur, ist V-8 auf
JDK 21 und 25 rot („expected: PERMANENT … but was: RETRYABLE“); V-9 und V-10 sind dort grün. Auf `cbc468235` sind alle
Fälle des Connectors grün, je JDK 211. Mutationen auf `cbc468235`, je auf beiden JDKs rot:

| Mutation | Rote Fälle in `TransportTest` |
|---|---|
| Prüfung nur der äußeren Ausnahme | „eine Gegenstelle ohne TLS ist TRANSPORT_NOT_SECURED, auch wenn der HttpClient den Fehler verpackt“ |
| Suche nach einer `SSLException` in der ganzen Ursachenkette | „ein anderer verpackter TLS-Fehler und ein Abbruch ohne TLS-Fehler sind ein Verbindungsabbruch“, „ein TLS-Fehler im Text einer lesenden 200 ist vorübergehend“ |
| jede `SSLException` als direkte Ursache | dieselben zwei |
| anderer Text in `WITHOUT_TLS` | „allein als erste Antwort meldet die Plattform Klartext als Gegenstelle ohne TLS“ und der Fall zu V-8 |

Lastmessung auf `cbc468235` mit dem Aufbau der ersten Tabelle, dazu ein Zähler am neuen Zweig:

| JDK | Aufrufe | `RETRYABLE` | Verpackt gemeldet und als `TRANSPORT_NOT_SECURED` beendet |
|---|---|---|---|
| 21 | 18432 | 0 | 1 |
| 25 | 17892 | 0 | 3 |

Fehler vor und nach dem Senden, schreibend, TLS 1.2 und 1.3, beide JDKs, unter Last, auf dem Stand vor der Korrektur:
Antwortet die Gegenstelle nach der vollständigen Anfrage mit einem kaputten Satz, meldet der `HttpClient`
`IOException: HTTP/1.1 header parser received no bytes` mit einer `SSLException` als Ursache, also dieselben Typen wie
im verpackten Fall ohne TLS. Die Meldung `WITHOUT_TLS` kam nach dem Senden nie vor, auch nicht bei Klartext. Ein Alert
`internal_error` im Aufbau kam in dieser Messung nur unverpackt an und endete mit `TRANSPORT_NOT_SECURED`.

**Läufe** auf dem Endstand mit allen Korrekturen und `main` (`cb3658e44`, mit slice-631 und slice-634):

| Target | Exit | Commit |
|---|---|---|
| `make test` | 0 | `2cb3e720a` |
| `make contract-test` | 0 | `2cb3e720a` |
| `make integration-test` | 0 | `2cb3e720a` |
| `make spec-abdeckung` | 0 | `2cb3e720a` |
| `make stempel-check` | 0 | `3395f90ef` |
| `make gates` | 0 | `3395f90ef` |

`3395f90ef` trägt Stempel und Matrix. Ein früherer Lauf von `make test` auf `c8bcd9d9d` endete mit Exit 2; rot war
allein der Fall zur Gegenstelle ohne TLS (§3), den V-8 behebt.

**Nachschau zur Gegenstelle ohne TLS:** bestanden, drei Textbefunde. N-1 (§1, §2), N-2 (KDoc von `KeycloakTarget`) und
N-3 (Plan von slice-717) sind eingearbeitet.

**E2E:** Kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `git diff --name-only cb3658e44 3395f90ef` nennt sechs Dateien
unter `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/`, `docs/developer/spec-abdeckung.md`, drei
Berichte unter `docs/reviews/`, diesen Plan, den Plan von slice-717 und Dateien unter `stempel/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default, `ALL`); keine eigene Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** die drei Einträge aus §2; `BEO-ALL/neuer-fall-ohne-tag` trifft nicht zu,
§3 begründet jeden Fall ohne Tag.

**Modus-Begründungsblock:** alle berührten Sub-Areas GF.
