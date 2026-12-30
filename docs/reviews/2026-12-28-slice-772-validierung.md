# Validierung von slice-772

**Rolle** Validator · **Stand** `095fc9365` · **Empfänger** Planner

**Bedarf.** Wer eine eigene Persistenz anbietet, muss mit dem öffentlichen Testkit erkennen können, ob der Adapter
ein Modul während der letzten Schreibarbeit schützt. Ein Betreiber darf beim Wechsel eines Replikats eine verlorene
Bindung nicht weiterverwenden. Eine leere Tabelle allein genügt ihm als Beleg zum Austragen nur dann, wenn er alle
zum Modul gehörenden Tabellen kennt.
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)

**Ergebnis für Adapterautoren.** Die [Anleitung](../user/eigenen-adapter-schreiben.md) nennt beide öffentlichen
Bausteine `ModuleUseContract.run` und `ModuleUseSubject`. Sie beschreibt den Aufbau mit zwei unabhängigen
Transaktionen auf derselben Datenbank. Damit kann der Autor für ein belegtes Modul und ein leeres Nachbarmodul
getrennt prüfen, ob der Adapter den Leerstand richtig zuordnet. Entfernt er die Herkunft, muss die Freigabe
ausbleiben. Der Vertragsfall `PERS-CT-30` bestand im Speicher und auf PostgreSQL. Die
[Verifikation](2026-12-28-slice-772-verifikation.md) belegt, dass eine Freigabe trotz fehlender Herkunft auffällt.

**Betrieb.** Im PostgreSQL-Bericht von `ModuleUseIntegrationTest` habe ich acht bestandene Fälle geprüft.
Nach Sitzungsverlust endet die Berechtigung für neue Schreibarbeit. Bereits aufgenommene Arbeit bleibt bis zum
Transaktionsende geschützt. Auch bei nur einem Platz im Arbeitsvorrat kann sie laufen. Für jede nichtleere
Bindung muss der Betreiber eine separate Sitzung einplanen.

**Übergabe.** Der Bedarf des Adapterautors ist für diesen Port erfüllt. Den Start der Anwendung und die Austragung
durch den Betreiber verbindet
[slice-572](../plan/planning/in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md)
mit dem Port. Die persönliche Betreiberabnahme steht aus.
