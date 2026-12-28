# Validierung von slice-797

**Rolle** Validator · **Stand** `fac2edced` · **Empfänger** Planner

**Bedarf.** Eine Sachbearbeiterin muss zu einer bekannten privaten E-Mail-Adresse die passenden Objekte ihres
Mandanten finden. Auch nach einem Schlüsselwechsel braucht sie die älteren Treffer. Wer Objekte lesen darf,
könnte durch bloßes Ausprobieren herausfinden, ob eine bestimmte Adresse im Bestand vorkommt. Deshalb braucht
die Suche ein eigenes Recht und jeder fachliche Suchversuch einen Beleg ohne Suchwert oder Pseudonym.
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[SPEC-238](../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)

**Nutzprobe.** Ich habe die Ergebnisberichte von `PseudonymSchluesselabgleichDurchstichTest` und
`ModelRecalculationPostgresTest` im Embedded-Lauf geprüft. Beide Suiten liefen vollständig durch
(14 und 11 Fälle, jeweils ohne Fehler oder Auslassungen). Die Auswahl findet die beiden passenden Kennungen
über den Schlüsselwechsel hinweg bei beiden Schutzarten. Die Sachbearbeiterin kann die nächste Seite aufrufen.
Die fünf Berechtigungsprofile trennen lesbare Treffer von verdeckten Objekten und vom fremden Mandanten.
Die Antwort mit Kennung und Version genügt für die anschließende gezielte Bearbeitung.

**Vertraulichkeit.** Auch bei eigener Policy führt ein verborgenes Suchattribut bei Treffer und Nichttreffer
zur gleichen Ablehnung. Damit kann die anfragende Person aus der Antwort die Existenz des Werts nicht ableiten.
Bei Ausfall der Policy erhält der Betrieb pro Versuch einen Ablehnungsbeleg. Scheitert die Auditablage, bleibt
die Antwort gesperrt. Die [Verifikation](2026-12-28-slice-797-verifikation.md) belegt die Gegenproben und die
Grenze des Mandantennachweises. Die Trennung ist für die gesamte Abfrage belegt.

**Übergabe.** Bedarf in der Basiskomposition erfüllt. Der Nachweis stammt aus dem Aufruf im Prozess mit
PostgreSQL. Die öffentliche Portbindung folgt in slice-304, der REST-Zugang in slice-512. Die persönliche
Abnahme durch den Bedarfsträger steht aus. Die gemessene Dauer der Gesamtabfrage gehört in die Closure.
