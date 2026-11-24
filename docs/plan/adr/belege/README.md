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
  solange die ADR eine Aussage trägt, die sich auf ihre Version bezieht; sonst löst die neue sie ab.
- Abgelegt sind Skripte, Eingaben, Protokolle und die Ausgaben, die ein Text der ADR oder das `README.md` des
  Verzeichnisses beim Namen nennt. Was ein Skript beim Lauf neu erzeugt und kein Text zitiert, liegt nicht bei; das
  `README.md` sagt es je Probe.
