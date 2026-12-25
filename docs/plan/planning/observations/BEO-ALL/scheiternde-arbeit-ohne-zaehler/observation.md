# Eine dauerhaft scheiternde Hintergrundarbeit hat keinen Zähler

**Sub-Area:** `*`

Eine Arbeit wiederholt eine Einheit nach dem Backoff ohne Höchstzahl. Jeder gescheiterte Versuch steht im Log, aber kein
Zähler und kein festgelegtes Signal zeigt, dass dieselbe Einheit immer wieder scheitert; wer das Log nicht liest, merkt
es nicht.
