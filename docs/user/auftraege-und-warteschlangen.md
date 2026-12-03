# Aufträge und Warteschlangen im Überblick

**Art dieses Dokuments:** Wegweiser. Er enthält keine Anforderungen und keine Festlegungen; verbindlich ist die
[Spezifikation](../../spec/specification.md) des Frameworks. Weicht dieser Wegweiser von ihr ab, gilt die
Spezifikation.

**Für wen:** für den Betreiber und für den Entwickler/Integrator, die wissen wollen, welche Arbeit das Framework im
Hintergrund führt, in welchem Zustand sie stehen kann und wo steht, was bei Gescheitertem zu tun ist.

**Wann Sie das brauchen:** wenn Arbeit liegen bleibt oder ein Zähler steigt und Sie nicht wissen, welche Anleitung zur
Auftragsart gehört. Die Handlung steht jeweils dort, wohin der Abschnitt verweist; dieser Wegweiser wiederholt sie
nicht.

Das Framework führt fünf Arten von Hintergrundarbeit mit eigenem Zustand.

## Neuberechnung

Ein Neuberechnungsauftrag rechnet die berechneten Attribute eines Objekts nach, wenn sich eine Eingabe geändert hat
oder ein Regelpaket neue oder geänderte Regeln aktiviert.

**Zustände:**

| Zustand | Bedeutung |
|---|---|
| `PENDING` | wartet auf einen Worker, auch nach einem Fehler bis zum nächsten Versuch |
| `IN_PROGRESS` | ein Worker hat den Auftrag übernommen |
| `COMPLETED` | die Werte sind zurückgeschrieben |
| `QUARANTINED` | die Versuche sind erschöpft; der Auftrag wartet auf eine Entscheidung |
| `DISCARDED` | verworfen, endgültig; der Auftrag rechnet nie |

Ein Fehler setzt den Auftrag mit wachsendem Abstand auf `PENDING` zurück. Erreicht er die Höchstzahl der Versuche,
geht er in `QUARANTINED`. Aus dieser Quarantäne holt ihn nur eine berechtigte, auditierte Entscheidung.

**Wenn es scheitert:** [Gescheiterte Neuberechnungen wiederaufnehmen oder
verwerfen](komposition.md#gescheiterte-neuberechnungen-wiederaufnehmen-oder-verwerfen). Der Abschnitt nennt auch die
Metrik, die die Aufträge in `QUARANTINED` zählt.

## Aktivierung von Regelpaketen

Aktiviert ein Regelpaket neue oder geänderte Regeln berechneter Attribute, legt die Aktivierung je betroffenem Typ
einen Aktivierungsauftrag an. Ein Worker legt daraus in Gruppen für jedes Objekt einen Neuberechnungsauftrag an und
setzt nach einem Abbruch fort. Der Aktivierungsauftrag ist erst abgeschlossen, wenn für jedes Objekt der Auftrag
angelegt ist. Wie Sie ein Paket aktivieren, steht unter [Ein Regelpaket oder Modell freigeben und
aktivieren](autorisierung-einrichten.md#ein-regelpaket-oder-modell-freigeben-und-aktivieren).

**Zustände:** Die Spezifikation benennt keine Zustände dieses Auftrags: Er ist nicht abgeschlossen oder abgeschlossen.

**Wenn es scheitert:** Für den Aktivierungsauftrag führt die Spezifikation keine Sicht, keine Metrik und keine
Entscheidung; der Worker setzt nach einem Abbruch fort, und eine Handlung dafür gibt es nicht. Die
Neuberechnungsaufträge, die er angelegt hat, folgen dem Abschnitt [Neuberechnung](#neuberechnung).

## Provisionierung

Ein Provisionierungsauftrag bringt ein Zielsystem auf den Sollzustand für ein Quellobjekt.

**Zustände:** `PENDING`, `IN_PROGRESS`, `RETRYABLE` und `RECONCILING` laufen selbsttätig weiter; `QUARANTINED` wartet
auf eine Entscheidung; `VERIFIED` und `DISCARDED` sind abgeschlossen.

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

`COMPLETED`, `FAILED` und `ABORTED` sind Endzustände; aus keinem führt ein Übergang zurück.

**Wenn es scheitert:** Prozesse ausführen und den Stand verfolgen: [Prozesse
ausführen](komposition.md#prozesse-ausführen). Den Abbruch legt ein Paketstand mit `processAborts` fest, siehe [Felder
der Datei](regelpakete.md#nachschlagen-felder-der-datei).

**Ist-Zustand von `FAILED`:** Die Spezifikation führt für eine Instanz in `FAILED` keine Wiederaufnahme und keine
Entscheidung. Der Port, über den Sie Instanzen lesen, ändert nichts.

## Zustellung der Ausgangsnachrichten

Jedes Ereignis steht nach dem Commit der Änderung im Ausgang der Datenhaltung. Ohne Messaging-Adapter stellt das
Framework es im Prozess zu, den wartenden Prozessinstanzen und den angemeldeten Verbrauchern, in zwei voneinander
unabhängigen Teilen. Mit Adapter versendet dieser es über den Broker.

**Zustände:** Die Spezifikation benennt keine Zustände dieser Zeilen. Im Prozess ist eine Zeile offen, bis jede
wartende Instanz sie verarbeitet und jeder Verbraucher ihres Typs sie angenommen hat; dann gilt sie als zugestellt.
Mit Adapter gilt sie als versandt, sobald der Broker die Speicherung bestätigt hat.

**Wenn es scheitert:** Bei der Zustellung im Prozess wird nichts verworfen und nichts in Quarantäne gestellt: Sie wird
mit wachsendem Abstand ohne Höchstzahl wiederholt, und ein dauerhaft scheiternder Verbraucher hält höchstens spätere
Zustellungen an ihn auf. Jeder gescheiterte Versuch zählt in `blf.events.delivery.failed` und schreibt eine Warnung
ins Protokoll.

- Zustellung im Prozess und das Überwachen der Verbraucher:
  [Alles in einem JVM-Prozess betreiben](komposition.md#alles-in-einem-jvm-prozess-betreiben).
- Rückstände und Aufbewahrung:
  [Rückstände und Aufbewahrung versandter Ereignisse
  überwachen](betrieb-messaging.md#rückstände-und-aufbewahrung-versandter-ereignisse-überwachen).
- Abgewiesene Nachrichten:
  [Abgewiesene Zustellungen untersuchen](betrieb-messaging.md#abgewiesene-zustellungen-untersuchen).
- Eine Installation, die einen Broker nutzte, wieder ohne ihn:
  [Zur Zustellung im Prozess zurückkehren](betrieb-messaging.md#zur-zustellung-im-prozess-zurückkehren).
