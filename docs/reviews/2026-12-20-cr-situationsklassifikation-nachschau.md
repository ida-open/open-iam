# Nachschau zum CR über die Situationsklassifikation des Vorab-Abgleichs

**Verdikt: Vor Annahme überarbeiten.** Drei konkrete Gegenproben sind jetzt abgedeckt: das abwesende Ziel
bei Abwesenheitssoll, ein noch bestehender Bedarf und das Schreibverbot bei unlesbarem Ziel. Die überarbeitete
Fassung lässt weiterhin widersprüchliche Ergebnisse für zulässige Aufträge zu.

**Prüfstand:** 2026-12-20, unabhängiger Reviewer (GPT-6), Reviewer-Skill v12.
Unversionierter Antrag mit SHA-256 `5d6abe59f345657e7e03389bf2d74f1bfc523f16c0d3ea562d4517971ba09a9a`,
verglichen mit `main` auf `935a961dc74e44499873f71c8752cc5d2f841b49`.
Die Nachschau prüft die sechs Befunde des Erstberichts. Zeilenangaben beziehen sich auf die neue Fassung.

## Ergebnis je Befund

| Befund | Status | Nachweis an der neuen Fassung |
|---|---|---|
| F-1 HIGH · Eingaben | Teilweise behoben, offen | Z. 67–80 trennen Zielantwort und Bedarf. Die Aussage, der generische Connector melde alle Treffer oder ihre Mehrdeutigkeit, ist weiterhin unbelegt. Z. 31–34 führen dafür weiter den IAM-Port an. |
| F-2 HIGH · Soll und Schreibsperre | Teilweise behoben, offen | Z. 98–104 und 144–150 schützen ein fehlendes Ziel bei gewünschter Abwesenheit und den ungewissen Schreibausgang. Die Bedingung für die Wiederaufnahme ist strenger als die spezifizierten Zielgarantien. Z. 123–125 verlangen die Anlage weiterhin ohne Vorgabe des Sollzustands. |
| F-3 HIGH · Erstübernahme | Teilweise behoben, offen | Z. 81–88, 110–112 und 151–157 nennen die autorisierte Erstübernahme. Z. 87 und 185–187 erklären das Objekt bis zur vollzogenen Übernahme für unangetastet. Wie eine zulässige IAM-Erstübernahme mit ausstehender Schreibdifferenz den Übergang vollzieht, bleibt widersprüchlich. |
| F-4 HIGH · Grundmenge und Vorrang | Teilweise behoben, offen | Z. 89–97 und 135–146 unterscheiden letzten Bedarf und unvollständige Inventur. Ein bestätigtes Ziel ohne Bedarf erfüllt weiter zwei Situationen. Für geteilte Ressourcen verlangt der neue Fall einen unveränderten Gesamtzustand. |
| F-5 MEDIUM · Abnahme | Teilweise behoben, offen | Der Mehrfachtrefferfall in Z. 126–128 prüft Sperre, Meldung und Schreibverbot. Die Fälle in Z. 129–134 und 158–163 prüfen weiter nur einen Teil ihrer Mindestfolgen. |
| F-6 LOW · Verlinkung | Offen | Der aktuelle Lauf von `make docs-check-host` meldet im Antrag 17-mal `id-unlinked`. Die Meldungen zum separaten Erstbericht zählen nicht als Befunde des Antrags. |

## Fachliche Gegenproben

- **F-1.** Ein generischer Connector liefert für die angefragte Ressource `FOUND` gemäß SPEC-678 Nr. 1. Diese
  Antwort trägt weder weitere Kandidaten noch ein Feld für die Vollständigkeit einer Korrelationssuche.
  `list` ist ein eigener, seitenweiser Aufruf; eine unvollständige Seite erlaubt keine Abwesenheitsaussage
  (SPEC-679 Nr. 1). Die Rückfallregel erklärt das Verhalten bei fehlendem Wissen. Für einen konkreten zulässigen
  Connector muss der Antrag zusätzlich zeigen, auf welcher vorhandenen Grundlage er einen eindeutigen Treffer
  von einem unbekannten Kandidatenbestand unterscheidet. Sonst kann selbst der Happy Path gesperrt bleiben.
- **F-2.** Nach einer Anlage mit unbekanntem Ausgang bietet das Ziel nachweislich `IDEMPOTENCY_KEY`.
  Derselbe Schlüssel schließt eine doppelte Wirkung aus, obwohl der erste Aufruf noch wirksam werden kann.
  SPEC-677 Nr. 3 erlaubt die sichere Fortsetzung mit diesem Schlüssel. Den Ausschluss *jeder* verspäteten Wirkung
  aus Z. 100–103 und 147–150 erfüllt das Ziel damit nicht. Die Wiederaufnahme muss je Garantie prüfbar sein.
  Für den Anlagefall in Z. 123–125 fehlt die Vorbedingung `PRESENT`, die Z. 109–110 bereits nennt.
- **F-3.** Ein eindeutiger IAM-Treffer hat eine zulässige Felddifferenz. Die automatische Erstübernahme ist für das
  Ziel freigegeben; alle Voraussetzungen aus SPEC-365 Nr. 2 d) sind erfüllt. SPEC-138 Nr. 8 sieht die Änderung der
  Differenz und **danach** die Bestätigung durch Lesen vor. Der CR erklärt denselben Treffer bis zum Abschluss der
  Übernahme für unangetastet. Ein expliziter Vorrang des autorisierten Übernahmeschritts und ein Fall mit tatsächlicher
  Differenz würden diese Reihenfolge überprüfbar machen. Die Zielkonfiguration und ihre Ausnahmen stehen in
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j).
- **F-4.** Fordert Bedarf A das Mitglied X und Bedarf B das Mitglied Y einer verwalteten Ressource, so muss nach
  Wegfall von A der verbleibende Bedarf B erfüllt bleiben. Bei einem autorisierten, vollständig verwalteten
  Mitgliedersatz lautet der neue Sollbestand gemäß SPEC-676 Nr. 2 jedoch nur noch Y. „Sie bleibt unverändert“
  (Z. 137) würde X erhalten. Für null Bedarfe kann ein eindeutiger, verwalteter Treffer zugleich „bestätigt“ und
  „verwaist“ sein. Die Rückfallklasse „mehrdeutig“ sperrt hier auch die in SPEC-675 Nr. 2 b) definierte Behandlung.
  Hinzu kommt die IAM-Inventur: Ein nicht verwaltetes Konto ohne Identitätstreffer gilt dort als verwaist. Die
  Definition einer *verwalteten* Ressource ohne Bedarf ersetzt diese Berichtsklasse nicht. Maßgeblich sind
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c/h) und
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a).
- **F-5.** Ein Klassifikator kann bei `UNREADABLE` jeden Schreibaufruf unterlassen und dennoch den Auftrag
  ausstehend lassen und keine Meldung erzeugen. Das erfüllt Z. 158–160 und bricht Z. 78–80.
  Beim Fremdtreffer und bei einer Ressource außerhalb des Verwaltungsbereichs ist die nach Z. 110–112 geforderte
  Meldung gleichfalls als beobachtbares Prüfergebnis erforderlich.

Das Ergebnis beruht auf dem Vergleich der eingefrorenen Texte und dem vorliegenden Dokumentationslauf. Es wurde
kein Produktcode geprüft. Der Antrag blieb unverändert.
