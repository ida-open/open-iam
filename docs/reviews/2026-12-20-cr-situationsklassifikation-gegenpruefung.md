# Gegenprüfung der geänderten Situationsklassifikation

**Verdikt: Überarbeitung vor Annahme.** Die Erstübernahme mit Felddifferenz und die Neuberechnung geteilter
Ressourcen haben jetzt prüfbare Ausgänge. Offen bleiben insbesondere der Eigentumsnachweis ohne Zielmarker,
die sichere Wiederholung und der Vorrang bei gleichzeitig erfüllten Situationen.

**Prüfstand:** 2026-12-20, unabhängiger Reviewer (GPT-6). Abgleich der sechs Befunde aus der Nachschau.
SHA-256 der neuen Einreichung: `0a0d80633e6d249a51e1e57685c619c934909ce7ba464d289d007c947d7765b8`.
Vergleichsfassung: `5d6abe59f345657e7e03389bf2d74f1bfc523f16c0d3ea562d4517971ba09a9a`.
Kanonische Quellen auf `935a961dc74e44499873f71c8752cc5d2f841b49`. Zeilenangaben bezeichnen den neuen Antrag.

| Befund | Status | Geprüfte Änderung und verbleibende Wirkung |
|---|---|---|
| F-1 · Eingangsdaten | Teilweise behoben | Z. 67–83 und 176–179 erlauben einen bestätigten Einzeltreffer ohne Trefferliste. Z. 31–34 nennen weiterhin den IAM-Port als Quelle aller Fakten. Z. 77–78 unterscheiden einen fehlenden Zielmarker nicht von einem fehlenden lokalen Eigentumsnachweis. |
| F-2 · Soll und Wiederaufnahme | Teilweise behoben | Z. 107–115 und 157–167 decken Abwesenheitssoll, eine nachweislich wirksame Anlage und den Fall ohne Garantie ab. Der Fall der sicheren Wiederholung bei noch möglicher später Wirkung bleibt offen. Der Anlagefall Z. 134–136 setzt weiterhin kein Anwesenheitssoll voraus. |
| F-3 · Erstübernahme | Fachlich behoben | Z. 84–95, 121–123 und 168–172 erlauben jetzt die freigegebene Felddifferenz, Verifikation und anschließende Neuklassifikation. Damit besteht der bisherige Gegenfall. Der Überblick Z. 207–209 sollte dieselbe Ausnahme wie Z. 122 nennen. |
| F-4 · Grundmenge und Vorrang | Teilweise behoben | Z. 96–106 und 146–156 erlauben die Neuberechnung nach dem Wegfall eines von zwei Bedarfen. Für ein eindeutig zugeordnetes Ziel ohne verbleibenden Bedarf gelten weiter sowohl Z. 76–78 als auch Z. 96–98. |
| F-5 · Abnahme | Offen im bisherigen Restumfang | Z. 137–139 prüfen Schreibverbot, Sperre und Meldung beim Mehrfachtreffer. Bei Unlesbarkeit und unbestimmbarer Zuordnung verlangen Z. 180–185 nur das Ausbleiben des Schreibens. In Z. 140–145 fehlt die Meldung für Fremdbestand und Bereichsaustritt. |
| F-6 · Verlinkung | Offen | Der Lauf von `make docs-check-host` meldet 17-mal `id-unlinked` im Antrag, etwa in Z. 95, 102–104 und 222. Die übrigen Dateien sind ohne Befund. |

## Konkrete Restkorrekturen

1. **Eigentum und Korrelation.** Bei einem generischen Connector ist `ownershipMarker` optional
   (SPEC-678 Nr. 1). Eine lokal als `ADOPTED` erfasste Ressource kann deshalb beim Lesen unter ihrem gebundenen
   Schlüssel ohne Zielmarker gefunden werden. Z. 77–78 müssen dafür den maßgeblichen lokalen Beleg aus
   SPEC-675 Nr. 4 benennen. Der Mehrfachtrefferfall Z. 137–139 benötigt außerdem einen Träger für die bereits
   beobachtete Kollision; ein einzelnes generisches `FOUND` enthält keine zweite Beobachtung.
2. **Wiederaufnahme je Garantie.** Beispiel: Noch kein Treffer nach einer möglicherweise abgesendeten Anlage,
   nachgewiesene Idempotenz mit demselben Schlüssel, erste Wirkung weiterhin möglich. Nach SPEC-677 Nr. 3 ist die
   Wiederholung mit diesem Schlüssel sicher. Z. 112–115 würden die Ressource weiter sperren und eine manuelle
   Freigabe verlangen. Sichere Fortsetzung je Garantie und den Fall ohne Garantie getrennt abnehmen.
   Der positive Anlagefall Z. 134 braucht die Vorbedingung `PRESENT`.
3. **Vorrang und Auslöser.** Ein Ziel ist eindeutig zugeordnet und verwaltet; sein letzter Bedarf ist entfallen.
   Z. 76–78 ergeben „bestätigt“, Z. 151–154 „verwaist“. Den Vorrang pro Auslöser festlegen. Dabei die IAM-Inventur
   getrennt zuordnen: Dort kann auch ein nie verwaltetes Konto ohne Identitätstreffer verwaist sein.
   Maßgeblich sind SPEC-675 Nr. 2 b) und
   [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) a).
4. **Prüfbare Folgen.** Ein Worker, der bei `UNREADABLE` schweigend auf den nächsten Lauf wartet, besteht
   Z. 180–182 und verletzt Z. 81–82. Im betreffenden Pflichtfall sowohl den Auftragszustand als auch die
   Meldung prüfen. Die Pflichtfälle für Fremdbestand und Bereichsaustritt müssen die Meldung und das Ausbleiben
   eines Zielschreibzugriffs beobachten.
