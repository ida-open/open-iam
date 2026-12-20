# Abgleich der drei Entscheidungen zur Situationsklassifikation

**Verdikt: Zwei fachliche Korrekturen vor Annahme.** Der Nachzug von Zielmerkmalen muss auf unterstützte und
freigegebene Felder begrenzt werden. Die Wiederaufnahme muss alle bereits vereinbarten Garantien berücksichtigen.
Eine rein redaktionelle Auflage reicht für diese Fassung nicht aus.

**Prüfstand:** 2026-12-20, unabhängiger Reviewer. Geprüft wurden die Antworten auf die bisherigen sechs Befunde.
SHA-256 des [Antrags](../plan/cr/CR-situationsklassifikation-des-vorab-abgleichs-antrag-entwurf.md):
`5dc714e84b073b03136466d4ffaf814de8617845ef84b864787370c4c97b7583`.
Kanonischer Stand: `935a961dc74e44499873f71c8752cc5d2f841b49`. Zeilenangaben beziehen sich auf den Antrag.

## Fachlich offen

- **F-1 · teilweise behoben, hoch (Z. 75–87, 197–204, 252–258).** Der lokale Eigentumsbeleg und der Vorrang
  beobachteter Fremdmerkmale sind geregelt. Gegenprobe: Eine lokal als `ADOPTED` erfasste Ressource ist eindeutig
  zugeordnet und weiterhin gewollt. Ihr Connector unterstützt keinen Zielmarker. Der Auftrag soll laut Entscheidung 1
  die fehlenden Merkmale am Ziel nachziehen. Dafür gibt es kein unterstütztes Feld. Auch bei einem schreibbaren
  Zielmarker berechtigt Eigentum allein nicht zum Schreiben außerhalb von `managedFields`. Den lokalen Beleg
  anerkennen und den Nachzug auf unterstützte Felder im freigegebenen Verwaltungsumfang begrenzen.
  [Eigentum und Verwaltungsumfang](../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche),
  [Connector-Vertrag](../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek).
- **F-2 · teilweise behoben, hoch (Z. 117–126, 130–133, 168–178, 205–209, 263–271).** Abwesenheitssoll und
  Wiederholung mit nachgewiesener Schlüsselgarantie sind geklärt. Gegenprobe: Nach einem unbekannten Schreibausgang
  unterstützt der Connector `CONDITIONAL_WRITE`. Der Worker liest den Versionsstand und kann gesichert fortsetzen.
  Die Schreiboperation trägt wie jede andere einen Idempotenzschlüssel, aber das Ziel garantiert Sicherheit über
  die Version. Z. 267–268 verlangen ohne Schlüsselgarantie dennoch Sperre und manuelle Freigabe. Die Aussage
  „andernfalls“ und ihren Test auf die Wiederholung beschränken, die sich allein auf Schlüsselgleichheit stützt.
  Die Wege über Versionsstand sowie über `CONVERGENT_SET` mit Lesen nach der Wirkungsfrist weiter zulassen.
  [Schreibsperre, Nr. 3](../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre).

## Fachlich geschlossen

- **F-3 · Erstübernahme (Z. 89–100, 130–135, 179–186).** Die ausdrücklich freigegebene Übernahme umfasst die
  ausgewiesenen Feldänderungen. Verifikation und Neuklassifikation folgen. Im Überblick Z. 240–242 kann ein Verweis
  auf §3 d die geltende Ausnahme sichtbar machen.
- **F-4 · Vorrang (Z. 101–116, 157–167, 210–213, 273–282).** Beim letzten Bedarf hat „verwaist“ Vorrang.
  Ein verbleibender Bedarf führt zur Neuberechnung. Unvollständige Bedarfsermittlung sperrt Entfernungen.
  Die Entscheidung betrifft verwaltete Ressourcen. Für die IAM-Inventur gilt weiter
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten).
- **F-5 · Abnahme (Z. 84–89, 130–135, 148–156, 191–196).** §3 h fordert die Tests der Mindestaktionen je
  Situation und ihrer Negativfälle. Damit sind Sperre, Meldung und Schreibverbot für unlesbare oder uneindeutige
  Fälle sowie Meldung und Schreibverbot für Fremdbestand ohne Übernahme und Bereichsaustritt verbindlich.

## Dokumentationsprüfung

**F-6 · offen, formal.** Der für diese Fassung gemeldete Lauf von `make docs-check-host` ergab 18 Vorkommen von
`id-unlinked`, sämtlich im Antrag. Die betroffenen Kennungen mit ihren kanonischen Ankern verlinken.

## Abschlussabgleich zur Fassung vom 20. Dezember 2026

SHA-256: `607a6b3cce0118cd0bad520fc52925b1e21d6cb8690f5270e52274bef7888ce8`.

- **F-1 geschlossen (Z. 78–82, 208–216, 263–275).** Ohne Markerunterstützung trägt der lokale Eigentumsbeleg.
  Für den Nachzug bei unterstütztem Marker gilt der freigegebene Verwaltungsumfang nach
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i).
- **F-2 teilweise geschlossen (Z. 247–248, 283–293).** Derselbe Idempotenzschlüssel und bedingtes Schreiben mit
  gelesener Version sind geregelt. Gegenbeispiel zur Beschränkung auf zwei Wege: Ein Connector hat für Produkt,
  Version und Konfiguration die Vertragsfälle für `CONVERGENT_SET` bestanden. Nach einem Timeout liest der Worker
  nach Ablauf von `lateEffectBound` seit Ende des Schreibaufrufs. Der Sollzustand ist noch nicht erreicht.
  Der Vertrag erlaubt jetzt die sichere Fortsetzung ohne manuelle Freigabe. Entscheidung 2 schließt sie aus.
  Vor Annahme die Beschränkung in Entscheidung und Prüfform aufheben. Ein Verweis auf den dritten Vertragsweg genügt.
  [Schreibsperre, Nr. 3](../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre),
  [Connector-Garantien, Nr. 2](../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek).

**Einsetzbarer Satz für Entscheidung 2:** „Bei nachgewiesenem `CONVERGENT_SET` liest der Worker nach Ablauf von
`lateEffectBound` seit Ende des Schreibaufrufs erneut. Weicht der gelesene Zustand vom freigegebenen Soll ab, darf
der Worker unter den geltenden Schreibprüfungen ohne manuelle Freigabe fortsetzen.“ In der Prüfform die Wendung
„die beiden sicheren Wiederholungswege“ durch „die sicheren Wiederholungswege einschließlich dieses Falls“ ersetzen.

**F-6 weiterhin formal offen.** `make docs-check-host` meldet 18 Vorkommen von `id-unlinked`, sämtlich im Antrag.

## Abschlussurteil zur erneut eingereichten Fassung

SHA-256: `72170eb0bf0db51758a90424fdc56fe811c8a4facf728fe1c6eecba55b678250`.

**F-2 geschlossen. Fachliche Annahme mit redaktioneller Auflage möglich.** Z. 129–135 und 295–308 erfassen alle drei
Garantien. Bei nachgewiesenem `CONVERGENT_SET` liest der Worker nach Ablauf von `lateEffectBound` seit Ende des
Schreibaufrufs erneut. Der Abnahmefall Z. 194–199 prüft beide Ausgänge. Bei Sollabweichung darf der Worker unter den
geltenden Schreibprüfungen ohne manuelle Freigabe fortsetzen. Bei erreichtem Soll verifiziert er ohne weiteres
Schreiben. Die Prüfform Z. 257–260 zählt alle drei Wege auf. In Z. 257 kann das Wort „beiden“ entfallen.
[Schreibsperre, Nr. 3](../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre),
[Connector-Garantien, Nr. 2](../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek).

**F-6 formal offen.** Für diesen Prüfstand meldet `make docs-check-host` 18 Vorkommen von `id-unlinked` im Antrag.

## Redaktioneller Abschluss vor dem Commit

SHA-256 des Antrags: `0120e28cd2a8d4a4db6002023197956e73147a44bc1df83b7b2a3af5d262648b`.

Die Prüfform nennt die drei sicheren Wiederholungswege. Alle 18 Verweise führen zur jeweiligen Anforderung im
Lastenheft. Der Wortlautabgleich mit der fachlich geprüften Fassung `72170eb0` bestätigt als einzige Textänderung
„die drei“ anstelle von „die beiden“. Damit sind die redaktionelle Auflage und F-6 erledigt. Der Status bleibt Antrag.
