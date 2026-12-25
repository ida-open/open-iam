# ADR-0229: Eine Activity läuft außerhalb jeder Transaktion, ihre Befehle wirken danach gemeinsam

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0021](0021-workflow-engine.md) (das Framework führt jeden Schritt),
[ADR-0046](0046-urheber-und-prozessbefehle.md) Nr. 4 und Nr. 7 (`ProcessCommands` allein für den Schritt, kein Ergebnis
einer Activity) — bleibt,
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md) (Skript ohne Wirkung außerhalb der Transaktion) — bleibt,
[ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (Grenze zu Schlüssen einer Activity aus
einer Abweisung)

**Schärft:**
[SPEC-462](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 5, [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 1 e), Nr. 3 b), d) und e)
und Nr. 4 a) (4),
[SPEC-005](../../../spec/specification.md#spec-005--prozessdefinition) Nr. 4 b),
[SPEC-301](../../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 1 f),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 f),
[SPEC-454](../../../spec/specification.md#spec-454--prozess-port) Nr. 3 c) und Nr. 7,
[SPEC-1010](../../../spec/specification.md#3-defaults-und-konstanten),
[`ARC-087`](../../../spec/architecture.md#arc-087)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Activity ist Code der Anwendung, den ein Prozess aufruft, etwa um ein fremdes System anzusprechen. Sie darf bis zu
86400 Sekunden dauern und kann dabei Befehle geben, die Daten des Frameworks ändern. Festgelegt ist: Alle Wirkungen
eines Schritts entstehen gemeinsam oder gar nicht, ab der Aktivierung eines Abbruchs wirkt nichts mehr, und die Activity
trägt je Wiederholung dieselbe `commandId`. Offen ist, wie ihr Lauf zur Transaktion des Schritts steht.

Drei geltende Regeln schließen einen Lauf innerhalb der Transaktion aus: Das Transaktionsskript hat außerhalb der
Transaktion keine Wirkung, weil es bei `CONFLICT` neu läuft; der Faden einer Transaktion wartet auf keine Arbeit, die
eine zweite Verbindung braucht; und jede ändernde Transaktion eines Mandanten hält den Rechtezähler, sodass Zuweisungen
und Aktivierungen auf sie warten.

## Entscheidung

Wir wählen **drei Abschnitte: Start in einer Transaktion, Lauf ohne Transaktion, Abschluss in einer Transaktion**.

1. **Start.** Eine Transaktion unter der Lease des Versuchs wertet die Parameter aus und prüft Mandant, Abbruch und
   Urheber. Liest ein Parameter ein berechnetes Attribut, das nach einer Schreibung desselben Prozesses noch neu zu
   berechnen ist, wartet der Start wie eine Regelauswertung, ohne Versuch. Mit dem Commit ist die Activity gestartet.
2. **Lauf.** Das Framework hält währenddessen weder Transaktion noch Sperre noch Verbindung.
3. **Befehle.** `ProcessCommands.submit` nimmt einen Befehl entgegen und liefert nichts. Die Befehle liegen bis zum
   Abschluss allein im Speicher.
4. **Abschluss.** Nach der Rückkehr führt eine Transaktion alle Befehle in ihrer Reihenfolge aus und schreibt den
   Übergang der Instanz. Sie prüft Lease, Mandant, Abbruch, Bedingungen und eigene Vorteile am Stand dieser Transaktion.
   Ein `CONFLICT` wiederholt allein sie, nicht die Activity.
5. **Ausführungskontext.** Die Sperre der Driving Ports endet, wenn `execute` der Activity endet. Ein Thread, den sie
   startete und der weiterläuft, gilt danach wie einer eines bestehenden Thread-Pools.
6. **Worker.** Ohne Prozess-Adapter bildet eine Instanz vor einer Activity eine eigene Gruppe. Der Worker führt mehrere
   Fäden, Grundeinstellung und Mindestwert 2; Activities laufen zugleich in höchstens einem weniger.
7. **Sperre des Mandanten.** Wird ein Mandant gesperrt, während ein Schritt übernommen ist, zählt dieser Durchlauf nicht
   als Versuch. Das gilt für jeden Schritt mit Lease, nicht allein für Activities.

Ein Ergebnis eines Befehls erreicht die Activity nicht. Das verliert wenig: Schon bisher galt der Versuch nach einer
Abweisung als gescheitert, auch wenn die Activity sie fing. Hängt eine äußere Wirkung von einem Befehl ab, steht er als
eigener Schritt davor.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Befehle sammeln, nach der Rückkehr gemeinsam ausführen (gewählt)** | Keine Sperre und keine Verbindung während des Laufs; ein Konflikt ruft die Activity nicht erneut; die nötige Sperre steht vor der Transaktion fest; jede geltende Regel bleibt | Die Activity erfährt weder Ergebnis noch Abweisung |
| B — Transaktion ab dem Start, Sperren ab dem ersten Befehl | Die Activity sieht Ergebnis und Abweisung sofort | Belegt eine Verbindung bis zur Frist, bei zehn im Vorrat; ab dem ersten Befehl warten alle Änderungen des Mandanten; `CONFLICT` und Sperrwechsel rufen die Activity erneut; ruft sie aus der offenen Transaktion Code mit eigener Verbindung, kann sie sich selbst blockieren |
| C — Der ganze Schritt in einer Transaktion | Kein neuer Ablauf | Wie B, aber die Sperren gelten von Beginn an; `E2E-024` ist nicht erfüllbar |
| D — Eine Transaktion je Befehl | Kurze Sperren, sofortiges Ergebnis | Wirkungen früherer Befehle blieben nach einer Abweisung oder einem Absturz bestehen |
| E — Befehle dauerhaft ablegen und danach ausführen | Übersteht einen Absturz nach der Rückkehr | Neuer Bestand mit Attributwerten samt Löschpflicht; [ADR-0046](0046-urheber-und-prozessbefehle.md) speichert solche Werte bewusst nicht |

Zum Ende des Ausführungskontexts:

| Option | Pro | Contra |
|---|---|---|
| **A — Er endet mit `execute` der Activity (gewählt)** | Ein Faden, den ein Pool der Anwendung zufällig während der Activity anlegt, arbeitet danach normal | Ein weiterlaufender Thread der Activity kann danach mit eigenem Principal ändern |
| B — Er gilt für gestartete Threads dauerhaft | Auch Nachläufer bleiben gesperrt | Solche Fäden eines Pools wiesen spätere Anfragen anderer Personen ab, bis zum Neustart; über einen schon bestehenden Pool wäre der Weg dennoch offen |

## Konsequenzen

- Positiv: Rechteänderungen, Aktivierungen und das Sperren eines Mandanten warten nie auf eine Activity.
- Positiv: Eine Activity erfährt weder Befehl noch Grund einer Abweisung; die Grenze dazu in
  [ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) wird kleiner. Dass sie erneut gerufen
  wird, sieht sie weiter.
- Negativ, akzeptiert: Die äußere Wirkung kann eintreten, obwohl danach kein Befehl wirkt, etwa nach einer Abweisung,
  einem Abbruch oder einem gesperrten Mandanten. Kein Weg verhindert das, weil das fremde System an keiner Transaktion
  teilnimmt.
- Negativ, akzeptiert: Fällt beim Abschluss die Policy oder die Pseudonymisierung aus, ruft jede Wiederholung die
  Activity erneut, ohne Höchstzahl, mit derselben `commandId`. Wiederholungen muss sie ohnehin vertragen.
- Negativ, akzeptiert: Steht eine Neuberechnung lange aus, beginnt die Activity entsprechend später. Mit dem alten Wert
  zu starten, wäre schlechter: Was sie damit außen bewirkt, lässt sich nicht zurücknehmen. Das Warten hält weder Sperre
  noch Faden.
- Negativ, akzeptiert: Wird ein Mandant während der Activity gesperrt, läuft sie nach dem Aufheben erneut, frühestens
  nach Ablauf der Lease. Der Durchlauf zählt nicht als Versuch, damit eine Sperre keinen Prozess beendet
  ([LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b)).
- Negativ, akzeptiert: Läuft die Frist ab, kann der frühere Aufruf neben dem neuen weiterlaufen, mit derselben
  `commandId`. Im Framework wirkt allein der neue; außen muss die Activity gleichzeitige Aufrufe vertragen.
- Negativ, akzeptiert: Eine Activity ohne eigene Zeitgrenze belegt ihren Platz, solange sie hängt, und ihre
  Wiederholung nach Fristablauf einen weiteren, auch in anderen Replikaten. Sind alle belegt, laufen in diesem Replikat
  keine Activities mehr; die übrigen Schritte laufen weiter, auch Entzüge ohne Activity davor. Das Framework kann
  fremden Code nicht sicher abbrechen; die Anwenderdokumentation verlangt eine Zeitgrenze.
- Grenze, akzeptiert: Mit einem Prozess-Adapter bestimmt die Engine, wie viele Schritte zugleich laufen. Hängende
  Activities können dort alle ihre Plätze belegen; die Dokumentation des Adapters nennt das.
- Folgepflicht bei Annahme: Text der Spezifikation und der Sicht mit Zeile in der Historie. `ProcessCommands` ist noch
  nicht gebaut; kein veröffentlichter Vertrag ändert sich. Der Name `ProcessCommands.execute` im Schlüssel gespeicherter
  Aufzeichnungen bleibt.

**Hingenommene Bedrohungen** (Grenze [`ARC-087`](../../../spec/architecture.md#arc-087)):

| Bedrohung | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|
| Ein Thread, den eine Activity startete, ändert nach ihrem Ende Daten mit eigenem Principal, ohne die auslösenden Personen | Es ist Code der Anwendung mit einem Principal, den sie selbst berechtigt hat; über einen bestehenden Thread-Pool wäre der Weg ohnehin offen | eine Anwendung Änderungen so ausführt (ein Fall) |
| Eine Wiederholung erhält vom fremden System die Antwort eines früheren Versuchs, dessen Parameter eine andere Person gesetzt hatte; sie zählt beim Befehl daraus nicht als auslösend | Was eine Activity außerhalb ihrer Parameter liest, kennt das Framework nicht; die Activity ist Code der Anwendung, das Regelpaket geben zwei Personen frei | eine Activity Rollen oder Rechte aus Antworten eines fremden Systems ableitet (ein Fall) |

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Activity läuft in der Transaktion des Starts oder des Abschlusses (je eine) | Unit-Fall: `UnitOfWork` hat während des Laufs keine offene Transaktion; `REG-E2E-010` | `make test`, `make e2e-embedded` |
| `CONFLICT` im Abschluss ruft die Activity erneut | Unit-Fall mit Zähler der Aufrufe | `make test` |
| Eigene Transaktion je Befehl | Unit-Fall mit abgewiesenem zweiten Befehl; `E2E-055` | `make test`, `make e2e-embedded` |
| Abbruch allein beim Start geprüft | `E2E-024` | `make e2e-embedded` |
| Urheber der Parameter fehlen im Abschluss | Unit-Fall mit eigenem Vorteil | `make test` |
| Kontext endet nicht mit der Activity, oder er gilt nicht für gestartete Threads (je eine) | Unit-Fälle; `SEC-57` | `make test`, `make e2e-embedded` |
| Activities dürfen jeden Faden belegen | Unit-Fall: Eine Activity hängt über ihre Frist hinaus, ein Schritt ohne Activity wirkt dennoch | `make test` |
| Der Start wartet nicht auf die Neuberechnung | Unit-Fall: Aufruf erst mit dem neuen Wert | `make test` |
| Der Platz bleibt nach gescheitertem Start belegt | Unit-Fall: Die nächste Activity beginnt | `make test` |
| Eine Sperre des Mandanten zählt als Versuch | Unit-Fall mit `maxAttempts` 1; `REG-E2E-010` | `make test`, `make e2e-embedded` |
| Weitere Instanzen in der Gruppe einer Activity übernommen | Unit-Fall: Die Lease der zweiten beginnt erst danach | `make test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Anwendung in einer Activity das Ergebnis eines Befehls braucht und zwei Schritte dafür nicht reichen (ein Fall);
- hängende Activities alle Plätze eines Replikats oder eines Prozess-Adapters belegen (ein Fall);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen eintritt.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-25 | Proposed, Anlass ist das Review eines Plans zu registrierten Activities | Review vom 2026-12-25; der Verweis verfällt mit seinem Ziel |
| 2026-12-25 | Nach Review ergänzt: ein Faden ohne Activity, Sperre des Mandanten kein Versuch, gleichzeitige Aufrufe, hingenommene Bedrohungen; Start wartet auf eine Neuberechnung | Review vom 2026-12-25; der Verweis verfällt mit seinem Ziel |
| 2026-12-25 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0229`.
