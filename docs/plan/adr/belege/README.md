# Belege der ADRs

Hier liegen die Proben, auf die sich eine ADR stützt: Eingaben, Skripte und Ausgaben, je ADR ein Verzeichnis
`<NNNN>/` mit einem `README.md`, das jede Probe dem Image (Tag und Digest) und ihrem Unterverzeichnis zuordnet. Die
ADR verweist in ihrem Abschnitt „Belege“ auf dieses Verzeichnis. Die Ablage ist die Adaption
[`MR-001`](../../../../harness/conventions.md#aktive-adaptionen).

Regeln der Ablage:

- Eine Probe wird abgelegt, wie sie gelaufen ist. Eine Änderung beim Ablegen nennt das `README.md` des Verzeichnisses.
- Keine Zugangsdaten: Passwörter von Probe-Containern erzeugt das Skript zur Laufzeit, oder es liest sie aus der
  Umgebung.
- Kein Gate führt die Skripte aus. Sie laufen nur mit Docker, und jeder Aufruf eines Images nennt dessen Digest.
- Eine wiederholte Probe mit einem neuen Image bekommt ein eigenes Unterverzeichnis. Die frühere bleibt liegen,
  solange die ADR sie nennt.
