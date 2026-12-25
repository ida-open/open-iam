# Für den Empfang der Prozessrolle am Broker fehlt eine Festlegung zum gesperrten Mandanten

**Sub-Area:** `*`

Ohne Broker ruht die Verarbeitung wartender Instanzen im gesperrten Mandanten. Mit Broker legt die Rolle `process` dort
weiter Instanzen an und merkt Ereignisse vor. Für Verbraucher neben dem Broker ist die Zustellung festgelegt, für die
Prozessrolle nicht.
