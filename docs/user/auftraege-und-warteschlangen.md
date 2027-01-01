# Aufträge und Warteschlangen im Überblick

**Art dieses Dokuments:** Wegweiser. Er enthält keine Anforderungen und keine Festlegungen; verbindlich ist die
[Spezifikation](../../spec/specification.md) des Frameworks. Weicht dieser Wegweiser von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Betreiber und für den Entwickler/Integrator, die wissen wollen, welche Arbeit das Framework im
Hintergrund führt, in welchem Zustand sie stehen kann und wo steht, was bei Gescheitertem zu tun ist.

**Wann Sie das brauchen:** wenn Arbeit liegen bleibt oder ein Zähler steigt und Sie nicht wissen, welche Anleitung zur
Auftragsart gehört. Die Handlung steht jeweils dort, wohin der Abschnitt verweist; dieser Wegweiser wiederholt sie
nicht.

**Ausführlich zeigt diese Seite** diese Hintergrundarbeit:

- [Neuberechnung](#neuberechnung) und [Aktivierung von Regelpaketen](#aktivierung-von-regelpaketen)
- [Provisionierung](#provisionierung) und
  [Neuableitung nach einer Zielfreigabe](#neuableitung-nach-einer-zielfreigabe)
- [Bestandsaufnahme eines Ziels](#bestandsaufnahme-eines-ziels)
- [Läufe führender Quellen](#läufe-führender-quellen)
- [Prozessinstanzen](#prozessinstanzen)
- [Läufe der Pseudonymisierung](#läufe-der-pseudonymisierung)
- [Zustellung der Ausgangsnachrichten](#zustellung-der-ausgangsnachrichten)

Zugriffsanfragen, Kampagnen und das Löschen eines Mandanten haben ebenfalls eigene Zustände. Sie stehen kurz unter
[Weitere Vorgänge](#weitere-vorgänge), zusammen mit der Pflegearbeit, die ohne Ihr Zutun läuft. Bleibt eine ganze Art
von Arbeit stehen, lesen Sie [Wenn eine Arbeit insgesamt steht](#wenn-eine-arbeit-insgesamt-steht).

Die Kennungen der Spezifikation und des Lastenhefts je Hintergrundarbeit stehen auf der
[Seite für Entwickler](../developer/auftraege-und-warteschlangen.md).

So entstehen aus einer Änderung oder einem Regelpaket Aufträge:

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    AEND["Änderung an einem<br/>Objekt oder einer Relation"]
    PAK["Regelpaket<br/>wird aktiviert"]
    NEU["Neuberechnung"]
    AKT["Aktivierungsauftrag"]
    PROZ["Prozessinstanz"]
    AUS["Ausgangsnachricht"]
    PROV["Provisionierung"]
    ZIEL["Zielsystem"]

    AEND -->|"Eingabe einer Regel geändert"| NEU
    AEND -->|"löst einen Prozess aus"| PROZ
    AEND -->|"jedes Ereignis"| AUS
    AEND -->|"Sollzustand im Ziel geändert"| PROV
    PAK -->|"neue oder geänderte Regeln"| AKT
    AKT -->|"je Objekt des Typs"| NEU
    NEU -->|"neuer Wert"| AEND
    PROZ -->|"Befehl"| AEND
    AUS -->|"erwartetes Ereignis"| PROZ
    PROV --> ZIEL
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Ein neu berechneter Wert und der Befehl eines Prozesses sind selbst wieder Änderungen und können weitere Aufträge
auslösen.

Das Bild zeigt den Betrieb ohne Broker. Mit Broker entstehen die Neuberechnungsaufträge aus Änderungen und die
Prozessinstanzen erst, wenn die Ausgangsnachricht über den Broker angekommen ist. Alles andere bleibt gleich.

## Ausfall in einem Mandanten

Scheitert die Neuberechnung, das Nachholen, die Aktivierung, die Ereignisverarbeitung, der Schlüsselabgleich oder die
Provisionierung in einem Mandanten, arbeitet der Aufruf die übrigen Mandanten weiter ab. Erfolgreiche Gruppen bleiben
gespeichert. Der Aufruf meldet am Ende `PERSISTENCE_UNAVAILABLE`. Der Worker versucht die Arbeit nach wachsender
Wartezeit erneut, spätestens nach dem eingestellten Abstand. Die Provisionierung ruft der Betreiber erneut auf.

- **Erkennen:** Bei Provisionierungsaufträgen zählt `iam.work.tenant.failed`, bei den übrigen Arbeiten
  `blf.work.tenant.failed` jedes Scheitern. Die Merkmale sind `work` und, wenn vorhanden, der ursprüngliche `code`.
  Die Warnung nennt `operation`, `tenant_id` und gegebenenfalls `code` höchstens einmal je Replikat, Arbeit, Mandant und
  Code in fünf Minuten. Alarmieren Sie bei fortgesetztem Anstieg.
- **Beheben:** Prüfen Sie beim genannten Mandanten die Verfügbarkeit seiner Datenhaltung und den gemeldeten Code.
  Bei der Regelaktivierung nennt die Warnung etwa den nicht verfügbaren Stand (`RULE_SNAPSHOT_UNAVAILABLE`).

Das gilt für Ausnahmen. Ein `java.lang.Error` zählt in beiden Metriken nicht. Außer bei einem `VirtualMachineError`
arbeitet der Aufruf auch dann die übrigen Mandanten ab. Was danach mit der Arbeit geschieht, steht unter
[Wenn eine Arbeit insgesamt steht](#wenn-eine-arbeit-insgesamt-steht).

## Neuberechnung

Ein Neuberechnungsauftrag rechnet die berechneten Attribute eines Objekts nach, wenn sich eine Eingabe geändert hat
oder ein Regelpaket neue oder geänderte Regeln aktiviert.

**Zustände:**

| Zustand | Bedeutung |
|---|---|
| `PENDING` | wartet auf einen Worker, auch nach einem Fehler bis zum nächsten Versuch |
| `IN_PROGRESS` | ein Worker hat den Auftrag übernommen |
| `COMPLETED` | der Worker hat die zulässigen Ergebnisse festgeschrieben und den Auftrag aus den offenen Einträgen entfernt |
| `QUARANTINED` | die Versuche sind erschöpft; der Auftrag wartet auf eine Entscheidung |
| `DISCARDED` | verworfen, endgültig; der Auftrag rechnet nie |

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Auftrag angelegt
    PENDING --> IN_PROGRESS : Worker übernimmt
    IN_PROGRESS --> COMPLETED : Ergebnis festgeschrieben
    IN_PROGRESS --> PENDING : Fehler, später erneut
    PENDING --> QUARANTINED : Versuche erschöpft
    IN_PROGRESS --> QUARANTINED : Versuche erschöpft
    QUARANTINED --> PENDING : wiederaufnehmen
    QUARANTINED --> DISCARDED : verwerfen
    COMPLETED --> [*]
    DISCARDED --> [*]
  }
```

Der Auftrag verwendet den bei seiner Anlage festgelegten Paketstand. Der Worker lässt ein Attribut aus, wenn die Regel
im aktiven Paket entfallen ist oder bereits ein höherer Stand desselben Pakets festgeschrieben wurde. Die Bestätigung
des unveränderten Werts schreibt den Stand fort und erzeugt keine neue Objektversion.

Ein Fehler setzt den Auftrag mit wachsendem Abstand auf `PENDING` zurück. Erreicht er die Höchstzahl der Versuche,
geht er in `QUARANTINED`. Aus dieser Quarantäne holt ihn nur eine berechtigte, auditierte Entscheidung.
Fällt die Policy aus oder erreicht sie ihre Grenze, wartet der Auftrag, ohne dass ein Versuch zählt.

**Ausfall der Policy:** Endet ein Durchlauf mit `POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`, zählt er nicht als
Versuch. Der Auftrag bleibt `PENDING` und kommt deshalb nicht in `QUARANTINED`; die Wartezeit wächst bis auf höchstens
5 Minuten.

- **Erkennen:** Der Zähler `blf.recalculation.deferred` steigt je Durchlauf um 1; `code` nennt die Ursache. Je Durchlauf
  gibt es einen Logeintrag mit `tenant_id`, `job_id` und `code`. Alarmieren Sie, wenn der Zähler fortgesetzt steigt.
  Ohne gebundenen Beobachtungs-Adapter gibt es nur die Logeinträge.
- **Beheben:** Gehen Sie nach [Wenn die Policy ausfällt](autorisierung-einrichten.md#wenn-die-policy-ausfällt) vor.
  `POLICY_UNAVAILABLE` steht auch dann, wenn das Berechtigungsmodell nicht lädt.
- **Danach** ist nichts zu tun: Der Auftrag läuft spätestens nach 5 Minuten weiter.
- **Ausnahme:** Bricht ein Worker im letzten erlaubten Versuch ab, etwa durch einen Absturz, und fällt danach die Policy
  aus, bleibt der Auftrag in `IN_PROGRESS`, und der Zähler steigt für ihn nicht. Antwortet die Policy wieder, geht er in
  `QUARANTINED`; nehmen Sie ihn dann wieder auf. Lädt dagegen nur das Berechtigungsmodell nicht, gilt die Ausnahme
  nicht: Der Auftrag geht auf `PENDING`, zählt wie oben und läuft weiter, sobald das Modell wieder lädt.

**Wenn es scheitert:** [Gescheiterte Neuberechnungen wiederaufnehmen oder
verwerfen](komposition.md#gescheiterte-neuberechnungen-wiederaufnehmen-oder-verwerfen). Der Abschnitt nennt auch die
Metrik, die die Aufträge in `QUARANTINED` zählt.

## Aktivierung von Regelpaketen

Aktiviert ein Regelpaket neue oder geänderte Regeln berechneter Attribute, legt die Aktivierung je betroffenem Typ einen
Aktivierungsauftrag an; ein Typ ohne neue oder geänderte Regel erhält keinen. Ein Worker legt daraus in Gruppen für
jedes Objekt seines Typs einen Neuberechnungsauftrag an und setzt nach einem Abbruch fort. Der Aktivierungsauftrag ist
erst abgeschlossen, wenn für jedes Objekt seines Typs der Auftrag angelegt ist; die Aufträge eines Stands schließen
unabhängig voneinander ab, und die Aktivierung wartet auf keinen. Wie Sie ein Paket aktivieren, steht unter [Ein
Regelpaket oder Modell freigeben und
aktivieren](autorisierung-einrichten.md#ein-regelpaket-oder-modell-freigeben-und-aktivieren).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart LR
  subgraph BGBOX[" "]
    A["Paket wird aktiviert"] --> B["Aktivierungsauftrag<br/>je betroffenem Typ"]
    B --> C["Worker nimmt die<br/>nächste Gruppe von Objekten"]
    C --> D["je Objekt ein<br/>Neuberechnungsauftrag"]
    D --> E{"noch Objekte<br/>des Typs übrig?"}
    E -->|"ja"| C
    E -->|"nein"| F["Aktivierungsauftrag<br/>abgeschlossen"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

**Zustände:** Einen Zustand zum Ablesen hat dieser Auftrag nicht. Er ist offen, bis für jedes Objekt ein
Neuberechnungsauftrag besteht, und danach abgeschlossen.

**Wenn es scheitert:** Sie müssen nichts tun: Nach einem Abbruch setzt ein Worker den Auftrag selbst fort. Scheitert
eine der Neuberechnungen, die daraus entstanden sind, gilt der Abschnitt [Neuberechnung](#neuberechnung).

## Provisionierung

Ein Provisionierungsauftrag bringt ein Zielsystem auf den Sollzustand für ein Quellobjekt.

**Bei einer [Mandantensperre](mandanten-verwalten.md#einen-mandanten-sperren) oder Löschvormerkung** ruht auch
ein begonnener Auftrag. Er behält Zustand, Zähler und Fehlercodes. Es entsteht kein Auftragsereignis. Ein bereits
freigegebener Aufruf kann noch wirken, auch ein zugehöriges Lesen der Kennung. Bestätigt das Ziel eine Anlage,
hält das Framework die Kennung am Nachweis fest und bei Active Directory am Paar, dass das Aktivieren aussteht.

Nach dem Aufheben und Ablauf der Lease liest der Worker zuerst den Istzustand. Das belegte Konto erkennt er als
eigenes und holt ausstehende Änderungen nach. Begann die Sperre während der Lease, zählt deren Ablauf nicht als
lesende Wiederholung. Auch nach einer Unterbrechung im letzten zulässigen Versuch darf der Worker einen weiteren
beginnen. Eine rein lesende Bestätigung belässt den Zähler beim letzten Versuch. Ist nach dem achten Versuch
noch eine Änderung nötig, zählt der erste weitere Schreibaufruf als neunter Versuch. Ein vorübergehender
Lesefehler verbraucht diese Möglichkeit nicht. Die Grenze für lesende Wiederholungen gilt weiter.
Eine neue Sperre während des neunten Schreibversuchs ermöglicht einen zehnten.

**Zustände:** `PENDING`, `IN_PROGRESS`, `RETRYABLE`, `RECONCILING`, `VERIFIED`,
`QUARANTINED`, `DISCARDED` und, nach einem Restore zurückgehalten, `HELD`. Welche selbsttätig weiterlaufen und was sie
bedeuten, steht im Absatz „Zustände“ von [Provisionierungsaufträge überwachen und
entscheiden](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Auftrag angelegt
    PENDING --> IN_PROGRESS : Worker übernimmt
    IN_PROGRESS --> VERIFIED : Ziel gelesen, Stand passt
    IN_PROGRESS --> RETRYABLE : vorübergehender Fehler
    RETRYABLE --> IN_PROGRESS : Wartezeit vorbei
    IN_PROGRESS --> RECONCILING : Ausgang im Ziel unklar oder Stand weicht ab
    RECONCILING --> VERIFIED : Ziel gelesen, Stand passt
    RECONCILING --> IN_PROGRESS : Stand weicht ab, erneut schreiben
    RECONCILING --> RETRYABLE : Ziel nicht lesbar
    IN_PROGRESS --> QUARANTINED : dauerhafter Fehler oder Versuche erschöpft
    RETRYABLE --> QUARANTINED : Versuche erschöpft
    RECONCILING --> QUARANTINED : dauerhafter Fehler oder Versuche erschöpft
    QUARANTINED --> RECONCILING : wiederaufnehmen
    QUARANTINED --> DISCARDED : verwerfen
    IN_PROGRESS --> HELD : nach einem Restore zurückgehalten
    HELD --> PENDING : Freigabe
    VERIFIED --> [*]
    DISCARDED --> [*]
  }
```

Das Bild ist vereinfacht. Wird das Quellobjekt gelöscht oder das Ziel entfernt, geht ein Auftrag aus jedem Zustand
außer `VERIFIED` nach `DISCARDED`. Dasselbe geschieht, wenn ein jüngerer Auftrag ihn überholt. Ausnahme in der
Identitätsverwaltung: Ein überholter Auftrag in `QUARANTINED` bleibt dort, bis Sie ihn verwerfen.

**Wenn es scheitert:** [Provisionierungsaufträge überwachen und
entscheiden](ziele-und-quellen.md#provisionierungsaufträge-überwachen-und-entscheiden); ein verworfener Auftrag lässt
sich [neu stellen](ziele-und-quellen.md#einen-verworfenen-auftrag-neu-stellen). Der Abschnitt nennt die Ursachencodes
und die Fehlerbilder der Entscheidung.

**Aufträge in `QUARANTINED` finden:** Eine Metrik dafür gibt es nicht; die Metrik der Neuberechnung zählt sie nicht
mit. Sie sehen sie in der Auftragsliste und am Audit-Ereignis, die der verlinkte Abschnitt unter „Überwachen“ nennt. Die
zurückgehaltenen Aufträge (`HELD`) der Identitätsverwaltung zählt `iam.provisioning.held`.

**Andere Fachdomänen:** Aufträge einer eigenen Fachdomäne durchlaufen dieselben Zustände. `HELD` kann dort auch heißen,
dass die Fachdomäne Erweiterungen angehalten hat oder eine verlangte Bestätigung der Umgebung aussteht. Der Auftrag
läuft weiter, sobald kein Grund mehr besteht. Was bei Gescheitertem zu tun ist, sagt die Anwendung, die die Fachdomäne
mitbringt.

## Neuableitung nach einer Zielfreigabe

Geben Sie die Abbildung eines Ziels frei oder schalten Sie die automatische Erstübernahme ein, prüft eine Neuableitung
alle Betroffenen und legt die nötigen Provisionierungsaufträge an.

**Zustände:**

| Zustand | Bedeutung |
|---|---|
| `RUNNING` | die Neuableitung arbeitet, auch solange einzelne Betroffene noch wiederholt werden |
| `COMPLETED` | alle Betroffenen sind verarbeitet |
| `INCOMPLETE` | alle übrigen sind verarbeitet; für einzelne sind die Versuche erschöpft |
| `SUPERSEDED` | abgelöst, etwa durch eine spätere Freigabe oder das Entfernen des Ziels |

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> RUNNING : Freigabe
    RUNNING --> COMPLETED : alle verarbeitet
    RUNNING --> INCOMPLETE : einzelne gescheitert
    INCOMPLETE --> RUNNING : wiederaufnehmen
    RUNNING --> SUPERSEDED : abgelöst
    INCOMPLETE --> SUPERSEDED : abgelöst
    COMPLETED --> [*]
    SUPERSEDED --> [*]
  }
```

Scheitert die Ableitung für einen Betroffenen, hält das die übrigen nicht auf. Er erhält einen eigenen Eintrag:
`PENDING`, solange das Framework es erneut versucht, und `QUARANTINED`, wenn die Versuche erschöpft sind. Gelingt ein
Versuch, entfällt der Eintrag. Die Einträge in `QUARANTINED` zählt `blf.provisioning.derivation.failed`; alarmieren Sie
bei jedem Wert über null.

**Wenn es scheitert:** [Die Neuableitung nach einer Freigabe
verfolgen](ziele-und-quellen.md#die-neuableitung-nach-einer-freigabe-verfolgen). `COMPLETED` sagt nur, dass die Aufträge
angelegt sind; ob sie im Ziel gewirkt haben, zeigt der Abschnitt [Provisionierung](#provisionierung).

## Bestandsaufnahme eines Ziels

Eine Bestandsaufnahme liest die Konten eines Ziels und ordnet sie in einem Bericht ein. Sie ändert im Ziel nichts.

**Zustände:** `RUNNING` (angefordert oder in Arbeit), `COMPLETED` (der Bericht liegt vor) und `FAILED` (das Ziel war
nicht vollständig lesbar, oder ein Entfernen des Ziels oder ein Restore hat den Lauf beendet). Bricht der ausführende
Prozess ab, beginnt der Lauf selbsttätig von vorn. Eine Quarantäne gibt es nicht.

**Wenn es scheitert:** Beheben Sie die Ursache und fordern Sie eine neue an; scheitert das Lesen, bleibt der frühere
Bericht bestehen. Siehe [Vorhandene Konten übernehmen](ziele-und-quellen.md#vorhandene-konten-übernehmen), auch zu
einem Lauf, der in `RUNNING` bleibt.

**Andere Fachdomänen:** Dort heißen die Endzustände `COMPLETE` und `INCOMPLETE`; bei `INCOMPLETE` nennt ein Fehlercode
den Grund.

## Läufe führender Quellen

Ein Lauf übernimmt Identitäten aus einer führenden Quelle, etwa aus dem Personalsystem. Er beginnt auf Anforderung oder
nach dem Zeitplan der Quelle.

**Zustände:**

| Zustand | Bedeutung |
|---|---|
| `RUNNING` | der Lauf liest die Quelle und plant die Änderungen; geändert ist noch nichts |
| `HELD` | angehalten; **er wartet auf eine Freigabe**, und bis dahin ist nichts geändert |
| `APPLYING` | die Änderungen werden angewandt |
| `APPLIED` | abgeschlossen; einzelne Datensätze können abgewiesen sein |
| `PROBED` | ein Probelauf ist fertig; er hat nichts geändert |
| `FAILED` | gescheitert; schon angewandte Änderungen bleiben |
| `EXPIRED` | verfallen, etwa weil niemand den angehaltenen Lauf rechtzeitig freigegeben hat |
| `SUPERSEDED` | ein neu angeforderter Lauf hat den angehaltenen ersetzt |

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> RUNNING : angefordert oder Zeitplan
    RUNNING --> PROBED : Probelauf fertig
    RUNNING --> APPLYING : kein Grund zum Anhalten
    RUNNING --> HELD : Schutzschwelle, erster Lauf oder leere Quelle
    RUNNING --> FAILED : Quelle nicht verwendbar
    HELD --> APPLYING : Freigabe
    HELD --> EXPIRED : Haltefrist abgelaufen
    HELD --> SUPERSEDED : neuer Lauf angefordert
    APPLYING --> APPLIED : alle Datensätze bearbeitet
    APPLYING --> FAILED : nicht vollständig angewandt
    PROBED --> [*]
    APPLIED --> [*]
    FAILED --> [*]
    EXPIRED --> [*]
    SUPERSEDED --> [*]
  }
```

Das Bild ist vereinfacht: Ein Restore beendet jeden offenen Lauf. Das Entfernen der Quelle beendet einen angehaltenen
Lauf und einen offenen Probelauf; während ein anderer Lauf arbeitet, wird es abgewiesen. Einen angehaltenen Lauf
beendet auch das Löschen einer Identität, die er nennt.

Solange ein Lauf in `HELD` steht, ruht der Zeitplan der Quelle, und auch Austritte aus der Quelle wirken nicht.

Bricht der ausführende Prozess einen Probelauf ab, bleibt dieser in `RUNNING` stehen. Er hält nichts auf; starten Sie
einen neuen.

**Wenn es scheitert:** [Einen Lauf der Quelle ausführen und
freigeben](ziele-und-quellen.md#einen-lauf-der-quelle-ausführen-und-freigeben). Der Abschnitt sagt, was Sie vor einer
Freigabe prüfen. Einen Lauf in `FAILED` oder `EXPIRED` nehmen Sie nicht wieder auf. Nach `FAILED` gleicht der
nächste Lauf den Rest ab, sobald die Ursache behoben ist. Nach `EXPIRED` hält der nächste Lauf erneut an, solange der
Grund des Anhaltens besteht; geben Sie ihn dann rechtzeitig frei.

## Prozessinstanzen

Eine Prozessinstanz führt einen Prozess aus einem aktiven Regelpaket Schritt für Schritt aus.

Eine Instanz kann mit `COMPLETED` enden, obwohl sie einen Befehl ausgelassen hat. Scheitert ein Schritt nach
einer Änderung am auslösenden Objekt oder weist die Prüfung einen eigenen Vorteil endgültig ab, kann der Prozess
für einen ausstehenden Entzug mit dem Ereignisstand weiterlaufen. Dabei zählt kein Versuch. Prüfen Sie im
[Audit](betrieb-audit.md#das-audit-eines-mandanten-lesen) bei `REJECTED_FALLBACK` und `RETURN_LIMIT` das Feld
`omitted`. Prüfen Sie bei `true`, ob die Änderung heute noch erforderlich ist. Holen Sie sie gegebenenfalls
von Hand nach. Der Prozess überträgt keinen veralteten Wert. Dazu gelten die
[Grenzen der Standwahl](regelpakete.md#nachschlagen-befehle-eines-prozesses).

Beim Lesen einer eigenen Kopie kann der frühere Wert offen sein, etwa nach dem Löschen des Beziehungsziels.
Ein zulässiger Entzug am aktuellen Stand wirkt auch dann. Kommt der aktuelle Stand bei der
[Wahl des Befehls](regelpakete.md#nachschlagen-befehle-eines-prozesses) nicht zum Zug, kann der Prozess im Zweifel
eine Zuweisung beenden oder eine Beziehung entfernen. Dabei kann auch ein Recht entfallen, das bei sofortiger
Verarbeitung bestanden hätte.
Prüfen Sie beim [Auditgrund](betrieb-audit.md#das-audit-eines-mandanten-lesen) `REVOKED_IN_DOUBT`
das betroffene Recht und gegebenenfalls das Ergebnis der Folgeinstanz.

Fehlt ein möglicher Entzug mit bestehendem Ziel oder weist die Vorbereitung ihn ab, endet die Instanz mit
`PROVENANCE_MISSING` in `FAILED`. Betrifft ein möglicher Befehl eine hinzugekommene Identität und ist der
Auslöser belegt, entsteht die Folgeinstanz auch im Fehlerabschluss.

**Zustände:**

| Zustand | Bedeutung |
|---|---|
| `RUNNING` | die Instanz läuft; Wiederholungen, Wartezeiten und Fristen liegen innerhalb dieses Zustands |
| `COMPLETED` | der Prozess ist durchlaufen |
| `FAILED` | der Prozess ist gescheitert, etwa nach erschöpften Wiederholungen oder Fristen |
| `ABORTED` | abgebrochen, weil ein später aktivierter Stand des Pakets es für die Definition festlegt |

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> RUNNING : Ereignis löst den Prozess aus
    RUNNING --> COMPLETED : Ende erreicht
    RUNNING --> FAILED : gescheitert, etwa Frist erschöpft
    RUNNING --> ABORTED : neuer Paketstand bricht ab
    COMPLETED --> [*]
    FAILED --> [*]
    ABORTED --> [*]
  }
```

`COMPLETED`, `FAILED` und `ABORTED` sind Endzustände; aus keinem führt ein Übergang zurück.

**Warten auf ein Ereignis:** Ohne Broker legt ein Ereignis neue Instanzen im Commit der Änderung an; eine wartende
Instanz setzt erst ein Worker danach fort, also kurz nach der Änderung. Ist der Mandant dann gesperrt oder zur Löschung
vorgemerkt, bleibt das Ereignis offen und wirkt nach der Rückkehr auf `ACTIVE` einmal. Mit Broker geschieht beides erst,
wenn die Nachricht angekommen ist. Für die Frist des Schritts zählt der Zeitpunkt der Verarbeitung: Läuft sie vorher ab,
etwa in der Sperre oder bei einem Rückstand, endet die Instanz mit `FAILED`, auch wenn das Ereignis schon
festgeschrieben war.

**Ausfall der Schlüsselverwaltung oder der Policy:** Scheitert ein Schritt mit `PSEUDONYMIZATION_UNAVAILABLE`,
`POLICY_UNAVAILABLE` oder `POLICY_LIMIT_EXCEEDED`, zählt der Durchlauf nicht als Versuch. Die Instanz bleibt `RUNNING`
und wiederholt den Schritt ohne Höchstzahl; die Wartezeit wächst von 2 Sekunden auf höchstens 5 Minuten. Ein Entzug, der
daran wartet, wirkt nach der Behebung genau einmal, vorher nicht. Abstürze zählen auch während eines Ausfalls als
Versuch: Bricht der ausführende Prozess an einem Schritt so oft ab, wie Versuche erlaubt sind, endet die Instanz
`FAILED`, und ein Entzug bleibt aus. Beginnt nach der Übernahme des Schritts und vor ihrem Ablauf eine Sperre des
Mandanten, zählt dieser Absturz nicht; der Schritt läuft nach dem Aufheben erneut.

- **Erkennen:** Der Zähler `blf.process.step.deferred` steigt je Durchlauf um 1; `code` nennt die Ursache. Je Durchlauf
  gibt es einen Logeintrag mit `tenant_id`, `correlation_id`, `instance_id`, `step_id` und `code`. Alarmieren Sie, wenn
  der Zähler fortgesetzt steigt. Ohne gebundenen Beobachtungs-Adapter gibt es nur die Logeinträge.
- **Beheben:** Bei `PSEUDONYMIZATION_UNAVAILABLE` prüfen Sie Schlüsselverwaltung, Tresor und Schlüsselbestand. Bleibt
  der Code bei einer einzelnen Instanz, obwohl die Schlüsselverwaltung antwortet, kann eine gespeicherte Form beschädigt
  sein. Bei den Codes der Policy gehen Sie nach
  [Wenn die Policy ausfällt](autorisierung-einrichten.md#wenn-die-policy-ausfällt) vor.
- **Danach** ist nichts zu tun: Die Instanz läuft spätestens nach 5 Minuten weiter. Soll sie nicht weiterlaufen, legen
  Sie den Abbruch der Definition mit `processAborts` fest.

**Der Stand einer Instanz lädt nicht:** Fehlt eine Deklaration, ein Befehl oder der Paketstand, an den eine Instanz
gebunden ist, oder besteht sein Inhalt die Prüfung nicht, führt das Framework sie nicht aus. Sie bleibt `RUNNING` in
ihrem Schritt, kein Versuch zählt, und ein Entzug, den sie bewirken soll, steht aus. Alle übrigen Instanzen laufen
weiter, auch die desselben Mandanten.

- **Erkennen:** `blf.process.step.deferred` steigt je Durchlauf um 1, mit einem Logeintrag wie oben. `code` ist
  `RULE_SNAPSHOT_UNAVAILABLE`, wenn Stand, Definition oder Zuordnung fehlt oder der Inhalt zu den gebundenen Modulen
  nicht passt, und `RULE_PACKAGE_INTEGRITY_FAILED`, wenn der Inhalt vom freigegebenen abweicht; dann schreibt jeder
  Durchlauf auch ein Audit-Ereignis.
- **Beheben:** Binden Sie die fehlende Deklaration bzw. den Befehl wieder, oder stellen Sie den Paketstand her. Oder
  legen Sie den Abbruch der Definition mit `processAborts` in einer neuen `version` fest. Das gelingt ohne den alten
  Stand, wenn ein anderer früherer Stand des Pakets lesbar ist und die Definition führte. Führte allein der alte Stand
  sie, gehen Sie in zwei Schritten vor: Aktivieren Sie eine `version`, die die Definition führt, ohne sie abzubrechen,
  und brechen Sie sie mit der nächsten ab. Fehlt die Entgegennahme des alten Stands, stellen Sie sie zuerst wieder her.
- **Danach** ist nichts zu tun: Die Instanz läuft spätestens nach 5 Minuten weiter.

**Der aktive Stand eines anderen Pakets lädt nicht:** Ein Schritt kann auch an einem Regelpaket warten, aus dem sein
Prozess nicht stammt. Hat die Instanz selbst ein Attribut geschrieben und hängt davon ab, wessen Angaben in ein
berechnetes Attribut eingehen, braucht sie dazu alle aktiven Regelpakete des Mandanten. Lädt eines davon nicht, hält der
Schritt nichts fest, kein Versuch zählt, und ein Entzug wartet mit.

- **Erkennen:** `blf.process.step.deferred` steigt je Durchlauf um 1, mit einem Logeintrag wie oben und `code` gleich
  `RULE_SNAPSHOT_UNAVAILABLE` oder `RULE_PACKAGE_INTEGRITY_FAILED`. Fehlt der Inhalt des Stands oder weicht er vom
  freigegebenen ab, nennt ein Audit-Ereignis je Durchlauf Paket und Version.
- **Beheben:** Ist der gespeicherte Inhalt beschädigt oder fehlt er, stellen Sie ihn wieder her, etwa aus der Sicherung.
  Passt der Inhalt nicht zu den gebundenen Modulen, binden Sie die passende Fassung wieder. Oder
  [ersetzen Sie das Paket](regelpakete.md#ein-paket-ersetzen-dessen-aktiver-stand-nicht-lädt) durch eine neue `version`.
- **Danach** ist nichts zu tun: Die Instanz läuft spätestens nach 5 Minuten weiter.

**Die Prozessarbeit eines Mandanten scheitert:** Lässt sich etwa seine Datenhaltung nicht lesen, laufen die übrigen
Mandanten weiter, und das Framework versucht es von selbst erneut.

- **Erkennen:** Der Zähler `blf.work.tenant.failed` steigt je Scheitern um 1, mit `work` und `code`. Der Logeintrag
  nennt `operation`, `tenant_id` und `code`; je Replikat, Arbeit, Mandant und Code gibt es höchstens einen in 5 Minuten.
  Ohne Fehlercode fehlt `code`. Alarmieren Sie, wenn der Zähler fortgesetzt steigt.
- **Beheben:** Beseitigen Sie die Ursache, die `code` nennt. Danach ist nichts zu tun: Der Mandant läuft beim nächsten
  Versuch weiter.

**Unbestimmtes Attribut:** Liest ein Schritt ein unbestimmtes Attribut des auslösenden Objekts, zählt das als
gescheiterter Versuch. Ein Entzug, der schon beim Ereignis feststand, wirkt trotzdem; die Bedingungen stehen unter
[Befehle eines Prozesses](regelpakete.md#nachschlagen-befehle-eines-prozesses).

**Wenn es scheitert:** Prozesse ausführen und den Stand verfolgen: [Prozesse
ausführen](komposition.md#prozesse-ausführen). Den Abbruch legt ein Paketstand mit `processAborts` fest, siehe [Felder
der Datei](regelpakete.md#nachschlagen-felder-der-datei).

**Eine Instanz in `FAILED`** lässt sich nicht wiederaufnehmen. Über den Port für Instanzen lesen Sie nur ihren Stand.

## Läufe der Pseudonymisierung

Wechseln oder vernichten Sie einen Schlüssel der Pseudonymisierung oder melden Sie einen Tresorschlüssel als widerrufen
oder kompromittiert, arbeitet je betroffenem Attribut ein Lauf den Bestand nach: `REKEY_VAULT` stellt die Einträge des
Tresors um, `PURGE_KEY_FORMS` entfernt die Suchformen eines vernichteten Schlüssels.

**Zustände:**

| Zustand | Bedeutung |
|---|---|
| `PENDING` | wartet auf einen Worker, auch nach einem Fehler bis zum nächsten Versuch |
| `RUNNING` | ein Worker hat den Lauf übernommen |
| `COMPLETED` | der Lauf ist fertig |
| `QUARANTINED` | die Versuche sind erschöpft; der Lauf wartet auf eine Entscheidung |

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b","compositeBackground":"#eef2ff","compositeTitleBackground":"#eef2ff","compositeBorder":"#64748b"}}}%%
stateDiagram-v2
  state " " as BGBOX {
    [*] --> PENDING : Schlüssel gewechselt, gemeldet oder vernichtet
    PENDING --> RUNNING : Worker übernimmt
    RUNNING --> COMPLETED : Bestand bearbeitet
    RUNNING --> PENDING : Fehler, später erneut
    PENDING --> QUARANTINED : Versuche erschöpft
    RUNNING --> QUARANTINED : Versuche erschöpft
    QUARANTINED --> PENDING : wiederaufnehmen
    COMPLETED --> [*]
  }
```

**Nach einem schweren Fehler (`Error`):** Trifft er einen übernommenen Lauf, kommt der Lauf nach Ablauf der Übernahme
wieder, und der Versuch zählt. Trifft er den Abgleich des Schlüsselbestands, hält die Instanz der Anwendung beides an,
Abgleich und Läufe, bis zu ihrem Neustart, siehe
[Wenn eine Arbeit insgesamt steht](#wenn-eine-arbeit-insgesamt-steht).

**Ein Lauf kann ohne Meldung stehen bleiben:** `REKEY_VAULT` braucht eine Instanz der Anwendung, die den neuen Schlüssel
schon als aktiven führt. Gibt es keine, bleibt der Lauf ohne Quarantäne `PENDING`. Sie erkennen das allein daran, dass
sein Fortschritt (`processed`) stillsteht. Stellen Sie dann die übrigen Instanzen um, siehe [Einen Schlüssel wechseln
oder vernichten](pseudonymisierung.md#einen-schlüssel-wechseln-oder-vernichten).

**Wenn es scheitert:** [Die Läufe verfolgen und
wiederaufnehmen](pseudonymisierung.md#die-läufe-verfolgen-und-wiederaufnehmen). Verwerfen lässt sich ein Lauf nicht.
Solange `REKEY_VAULT` nicht `COMPLETED` ist, vernichten Sie den alten Schlüssel nicht.

## Zustellung der Ausgangsnachrichten

Jedes Ereignis steht nach dem Commit der Änderung im Ausgang der Datenhaltung. In einer Installation ohne Broker
stellt das Framework es im Prozess zu, den wartenden Prozessinstanzen und den angemeldeten Verbrauchern, in zwei
voneinander unabhängigen Teilen. Nutzt die Installation einen Broker, stellt kein Prozess im Prozess zu, auch keiner
ohne Messaging-Adapter: Die Zeilen bleiben für den Broker liegen. Ein Prozess mit Adapter versendet sie über den
Broker; einen Verbraucher in der eigenen Anwendung ruft er nur, wenn Sie ihn [ausdrücklich
erklären](komposition.md#verbraucher-neben-dem-broker-ausdrücklich-erklären).

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ffffff","primaryTextColor":"#0b1220","primaryBorderColor":"#3730a3","secondaryColor":"#fff7d6","tertiaryColor":"#eef2ff","lineColor":"#1e293b","textColor":"#0b1220","edgeLabelBackground":"#eef2ff","clusterBkg":"#eef2ff","clusterBorder":"#64748b"}}}%%
flowchart TB
  subgraph BGBOX[" "]
    direction TB
    E["Ereignis im Ausgang<br/>der Datenhaltung"] --> Q{"Nutzt die Installation<br/>einen Broker?"}
    Q -->|"nein"| I["Zustellung im Prozess"]
    I --> P["wartende<br/>Prozessinstanzen"]
    I --> V["angemeldete<br/>Verbraucher"]
    P -->|"alle verarbeitet"| Z["zugestellt"]
    V -->|"alle angenommen"| Z
    V -->|"nicht angenommen"| W["später erneut,<br/>ohne Höchstzahl"]
    W --> V
    Q -->|"ja"| M["Prozess mit Messaging-Adapter<br/>versendet"]
    M --> K["Broker bestätigt<br/>die Speicherung"]
    K --> S["versandt"]
  end
  style BGBOX fill:#eef2ff,stroke:#64748b,color:#0b1220
```

Ohne Broker gilt ein Ereignis erst als zugestellt, wenn es für die wartenden Prozessinstanzen verarbeitet ist und alle
Verbraucher seines Typs es angenommen haben. Gibt es keinen solchen Verbraucher, genügt das Erste.

**Zustände:** Einen Zustand zum Ablesen hat eine Ausgangsnachricht nicht. Im Prozess ist sie offen, bis jede
wartende Instanz sie verarbeitet und jeder Verbraucher ihres Typs sie angenommen hat; dann ist sie zugestellt.
Mit Broker ist sie versandt, sobald der Broker die Speicherung bestätigt hat.

**Wenn es scheitert:** Bei der Zustellung im Prozess wird nichts verworfen und nichts in Quarantäne gestellt: Sie wird
mit wachsendem Abstand ohne Höchstzahl wiederholt, und ein dauerhaft scheiternder Verbraucher hält höchstens spätere
Zustellungen an ihn auf. Jeder gescheiterte Versuch, einen Verbraucher zu erreichen, zählt in
`blf.events.delivery.failed` und schreibt eine Warnung ins Protokoll. Scheitert
die Verarbeitung für die wartenden Prozessinstanzen, zählt das in `blf.events.processing.failed`, ebenfalls mit einer
Warnung. Alarmieren Sie, wenn einer der beiden Zähler fortgesetzt steigt.

- Zustellung im Prozess und das Überwachen der Verbraucher:
  [Alles in einem JVM-Prozess betreiben](komposition.md#alles-in-einem-jvm-prozess-betreiben).
- Rückstände und Aufbewahrung:
  [Rückstände und Aufbewahrung versandter Ereignisse
  überwachen](betrieb-messaging.md#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen).
- Abgewiesene Nachrichten:
  [Abgewiesene Zustellungen untersuchen](betrieb-messaging.md#abgewiesene-zustellungen-untersuchen).
- Eine Installation, die einen Broker nutzte, wieder ohne ihn:
  [Zur Zustellung im Prozess zurückkehren](betrieb-messaging.md#zur-zustellung-im-prozess-zurückkehren).

## Weitere Vorgänge

Diese Vorgänge haben eigene Zustände, die eine Anleitung schon beschreibt:

| Vorgang | Worauf Sie achten | Anleitung |
|---|---|---|
| Zugriffsanfrage | Eine genehmigte Anfrage führt das Framework selbst aus und holt das nach einer Störung nach. „Gescheitert“ ist endgültig: Grund beheben und neu beantragen. | [Zustände einer Zugriffsanfrage](zugriffe-verwalten.md#nachschlagen-zustände-einer-zugriffsanfrage) |
| Kampagne zur Rezertifizierung | Eine Kampagne mit automatischem Entzug wartet in `PENDING` auf eine Zustimmung. | [Dem Start einer Kampagne zustimmen](zugriffe-verwalten.md#dem-start-einer-kampagne-mit-automatischem-entzug-zustimmen) |
| Löschen eines Mandanten | Der Mandant bleibt `DELETION_PENDING`, bis der Löschlauf fertig ist. Hält ihn etwas auf, etwa eine fehlende Bestätigung der Schlüsselvernichtung, müssen Sie handeln. | [Fehlerbilder](mandanten-verwalten.md#nachschlagen-fehlerbilder) |

Eine geänderte Rolle berechnet das Framework für alle Inhaber selbst nach. Auch die Drift-Prüfung der Ziele läuft
selbsttätig; was sie findet, wird zu einem Provisionierungsauftrag oder zu einem Audit-Ereignis, siehe [Abweichungen im
Ziel behandeln](ziele-und-quellen.md#abweichungen-im-ziel-drift-behandeln).

Die übrige Hintergrundarbeit ist reine Pflege, etwa Fristen und Abläufe anwenden, Abgelaufenes aufräumen und Prüfpunkte
des Audits schreiben; sie braucht keine Entscheidung von Ihnen.

## Wenn eine Arbeit insgesamt steht

Prüfen Sie zuerst, ob der Mandant gesperrt oder zum Löschen vorgemerkt ist. Dann ruhen seine Aufträge, auch Entzüge, und
laufen erst weiter, wenn er wieder aktiv ist. Ereignisse, die schon festgeschrieben sind, stellt das Framework trotzdem
an Verbraucher und Broker zu.

| Signal | Bedeutung | Was Sie tun |
|---|---|---|
| `blf.work.halted`, `iam.work.halted` über 0 | Eine Instanz der Anwendung hat die genannte Arbeit nach einem schweren Fehler angehalten. | Ursache suchen, beheben und die Instanz neu starten; vorher nimmt sie diese Arbeit nicht wieder auf |
| `blf.work.tenant.failed`, `iam.work.tenant.failed` steigen fortgesetzt | Die genannte Arbeit scheitert in einem Mandanten; die übrigen Mandanten laufen weiter. | Den Logeintrag lesen: Er nennt den Mandanten und, soweit bekannt, den Fehlercode |

`blf` steht für die Arbeiten des Kerns, `iam` für die Provisionierung. Das Merkmal `work` nennt die Arbeit.

Ein schwerer Fehler ist ein `java.lang.Error`. Das Protokoll nennt dazu allein `operation`, die Arbeit, und `error`:

- **`VIRTUAL_MACHINE_ERROR`:** In der Voreinstellung der `Basiskomposition` endet der ganze Prozess sofort. Ihre
  Plattform muss ihn neu starten. Wiederholt sich das, prüfen Sie zuerst den Speicher der JVM.
- **`ERROR`, ohne dass `work.halted` die Arbeit nennt:** Die Arbeit läuft weiter. Der betroffene Auftrag kommt nach
  Ablauf seiner Übernahme wieder und endet, wenn seine Versuche erschöpft sind.
- **`ERROR`, und `work.halted` nennt die Arbeit:** Diese Instanz führt sie bis zu ihrem Neustart nicht mehr aus. So
  lange bleibt auch der Wert 1 stehen; einen Worker zu schließen oder neu zu erzeugen ändert daran nichts. Andere
  Instanzen arbeiten weiter. Treffen sie auf denselben Fehler, halten sie die Arbeit ebenso an.

Den Fehlertext und den Stapel schreibt das Framework nicht ins Protokoll. Einzelheiten je Worker stehen unter
[Alles in einem JVM-Prozess betreiben](komposition.md#alles-in-einem-jvm-prozess-betreiben).
