# Belege der ADRs

Hier liegen die Proben, auf die sich eine ADR stützt: Eingaben, Skripte und Ausgaben, auch Abfragen im Netz, je ADR ein
Verzeichnis `<NNNN>/` mit einem `README.md`, das jede Probe dem Image (Tag und Digest) und ihrem Unterverzeichnis
zuordnet. Die ADR verweist in ihrem Abschnitt „Belege“ auf dieses Verzeichnis. Die Ablage ist die Adaption
[`MR-001`](../../../../harness/conventions.md#aktive-adaptionen).

Regeln der Ablage:

- Ein Messbericht, der Proben auswertet, liegt als `messbericht-*.md` im Verzeichnis `<NNNN>/`.
- Ein Messbericht leitet keine Zahl ab, die er messen kann; jede abgeleitete Zahl nennt ihre Grundlage, das Feld des
  Protokolls und die Rechnung. Jedes Urteil nennt den Aufbau, auf dem es gilt, und überträgt keine Kennzahl auf eine
  Operation, die nicht gemessen ist. · seit wave-010-durchstich
- Messungen für einen Schwellenentscheid dokumentieren die konkurrierende Arbeit im Messfenster. Eine Störung führt
  zu einer Wiederholung unter den dokumentierten Bedingungen oder zu einer engeren Aussage über den gemessenen
  Aufbau. · seit wave-002-ports
- Eine Probe wird abgelegt, wie sie gelaufen ist. Eine Änderung beim Ablegen nennt das `README.md` des Verzeichnisses.
- Keine Zugangsdaten: Passwörter von Probe-Containern erzeugt das Skript zur Laufzeit, oder es liest sie aus der
  Umgebung.
- Kein Gate führt die Skripte aus. Sie laufen nur mit Docker, jeder Aufruf eines Images nennt dessen Digest, und ein
  Skript, das Container oder Netze anlegt, räumt sie mit einem `trap` auch bei einem Abbruch auf.
- Eine Abfrage im Netz (Registry, Paketquelle, Dokumentation) legt ihr Skript und ihre Ausgabe ab; die Ausgabe nennt das
  Abrufdatum und die Adresse. Die Seite, die sie zeigt, ändert sich; nur die Ausgabe belegt, was am Abrufdatum stand.
- Eine Probe, die ein Fremdwerkzeug betrifft, nennt Image mit Tag und Digest oder den Quelltext am Tag mit Zeile. Wo
  kein Aufruf beiliegt, sagt das `README.md` es: „nicht abgelegt“.
- Eine wiederholte Probe mit einem neuen Image bekommt ein eigenes Unterverzeichnis. Die frühere bleibt liegen,
  solange die ADR eine Aussage trägt, die sich auf ihre Version bezieht; sonst löst die neue sie ab.
- Abgelegt sind Skripte, Eingaben, Protokolle und die Ausgaben, die ein Text der ADR oder das `README.md` des
  Verzeichnisses beim Namen nennt. Was ein Skript beim Lauf neu erzeugt und kein Text zitiert, liegt nicht bei; das
  `README.md` sagt es je Probe.
