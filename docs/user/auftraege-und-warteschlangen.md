# Aufträge und Warteschlangen im Überblick

**Art dieses Dokuments:** Wegweiser. Er enthält keine Anforderungen und keine Festlegungen; verbindlich ist die
[Spezifikation](../../spec/specification.md) des Frameworks. Weicht dieser Wegweiser von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Betreiber und für den Entwickler/Integrator, die wissen wollen, welche Arbeit das Framework im
Hintergrund führt, in welchem Zustand sie stehen kann und wo steht, was bei Gescheitertem zu tun ist.

**Wann Sie das brauchen:** wenn Arbeit liegen bleibt oder ein Zähler steigt und Sie nicht wissen, welche Anleitung zur
Auftragsart gehört. Die Handlung steht jeweils dort, wohin der Abschnitt verweist; dieser Wegweiser wiederholt sie
nicht.

Das Framework führt fünf Arten von Hintergrundarbeit. Für drei benennt die Spezifikation Zustände: Neuberechnung,
Provisionierung und Prozessinstanzen. Für die Aktivierung von Regelpaketen und die Zustellung der Ausgangsnachrichten
benennt sie keine; die Abschnitte sagen, was sie führt. Die Kennungen der Spezifikation und des Lastenhefts je
Hintergrundarbeit stehen auf der [Seite für Entwickler](../developer/auftraege-und-warteschlangen.md).

So entstehen die Aufträge auseinander:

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

**Zustände:** Die Spezifikation benennt keine Zustände dieses Auftrags: Er ist nicht abgeschlossen oder abgeschlossen.

**Wenn es scheitert:** Für den Aktivierungsauftrag führt die Spezifikation keine Sicht, keine Metrik und keine
Entscheidung; der Worker setzt nach einem Abbruch fort, und eine Handlung dafür gibt es nicht. Die
Neuberechnungsaufträge, die er angelegt hat, folgen dem Abschnitt [Neuberechnung](#neuberechnung).

## Provisionierung

Ein Provisionierungsauftrag bringt ein Zielsystem auf den Sollzustand für ein Quellobjekt.

**Zustände:** Die Menge ist geschlossen: `PENDING`, `IN_PROGRESS`, `RETRYABLE`, `RECONCILING`, `VERIFIED`,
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

**Ist-Zustand der Quarantäne:** Die Spezifikation führt keine Metrik, die die Provisionierungsaufträge in
`QUARANTINED` zählt; die Metrik für Neuberechnungsaufträge zählt sie nicht. Sehen Sie sie über die Auftragsliste und
über das Audit-Ereignis, die der verlinkte Abschnitt unter „Überwachen“ nennt.

## Prozessinstanzen

Eine Prozessinstanz führt einen Prozess aus einem aktiven Regelpaket Schritt für Schritt aus.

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
`FAILED`, und ein Entzug bleibt aus.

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
  legen Sie den Abbruch der Definition mit `processAborts` fest; er braucht den alten Stand nicht.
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

**Ist-Zustand von `FAILED`:** Die Spezifikation führt für eine Instanz in `FAILED` keine Wiederaufnahme und keine
Entscheidung. Der Port, über den Sie Instanzen lesen, ändert nichts.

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

**Zustände:** Die Spezifikation benennt keine Zustände dieser Zeilen. Im Prozess ist eine Zeile offen, bis jede
wartende Instanz sie verarbeitet und jeder Verbraucher ihres Typs sie angenommen hat; dann gilt sie als zugestellt.
Mit Adapter gilt sie als versandt, sobald der Broker die Speicherung bestätigt hat.

**Wenn es scheitert:** Bei der Zustellung im Prozess wird nichts verworfen und nichts in Quarantäne gestellt: Sie wird
mit wachsendem Abstand ohne Höchstzahl wiederholt, und ein dauerhaft scheiternder Verbraucher hält höchstens spätere
Zustellungen an ihn auf. Jeder gescheiterte Versuch, einen Verbraucher zu erreichen, zählt in
`blf.events.delivery.failed` und schreibt eine Warnung ins Protokoll; die wartenden Instanzen zählt dieser Zähler
nicht.

- Zustellung im Prozess und das Überwachen der Verbraucher:
  [Alles in einem JVM-Prozess betreiben](komposition.md#alles-in-einem-jvm-prozess-betreiben).
- Rückstände und Aufbewahrung:
  [Rückstände und Aufbewahrung versandter Ereignisse
  überwachen](betrieb-messaging.md#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen).
- Abgewiesene Nachrichten:
  [Abgewiesene Zustellungen untersuchen](betrieb-messaging.md#abgewiesene-zustellungen-untersuchen).
- Eine Installation, die einen Broker nutzte, wieder ohne ihn:
  [Zur Zustellung im Prozess zurückkehren](betrieb-messaging.md#zur-zustellung-im-prozess-zurückkehren).
