# Validierungsbeleg für den Planner · Slice 699

**Urteil zum 30.12.2026.** Der Prozess erfüllt im geprüften Umfang den Bedarf von Fachbereich, betroffener Person und
Betrieb. Bei der Anleitung für Regelautoren bleibt ein Widerspruch offen (D-1). Er betrifft die Erwartung, ob der
Prozess nach einer Abweisung weiterläuft. Die beobachteten Rechtewirkungen geben keinen Anlass, das Prozessverhalten
zu ändern.

**Grundlage.** Eigenes unverändertes Archiv von `0e26db9ef42b2261211810f8dd66bea7fcdfea85`, Basis auf main
`c8ce827acc454c443c651e0718aaf5cb318e6c62`. Der Verifier bestätigt in `/tmp/699-verifikation-v1.md` alle drei
Lieferpunkte, V-1 geschlossen und 58 gültige Stempel. Die Validierung vergleicht den Bedarf aus
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und „Boundary (Scheitern durch spätere
Änderung)“ sowie [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) mit den
vorliegenden Ergebnissen und den Arbeitsanleitungen. Kein eigener Testlauf, kein Gespräch mit einem Auftraggeber.

## Bedarf und Beobachtung

- **Versetzung.** Wer seine Eingabe nach dem Auslöser ändert, gleich erneut setzt oder entfernt, kann dadurch weder
  die alte Rolle behalten noch sich die neue verschaffen. Eine zulässige Änderung durch einen Dritten kann dagegen zur
  einmaligen Vergabe führen. Eine spätere Änderung von Hand übersteht die Kollision am eindeutigen Feld. Das ist für
  die Sachbearbeitung wesentlich. Sie muss keine fremde Korrektur aus einer früheren Fassung wiederherstellen.
- **Fortsetzung.** Beim Auslassen zählt kein Fehlversuch. Eine spätere Vergabe aus dem stehen gebliebenen Feld wird in
  den belegten Fällen verhindert, auch nach einem Wegwechsel. Eine neue Datenbankverbindung liest die Sperre und das
  ausgelassene Feld wieder. Eine erst beim Schreiben bemerkte konkurrierende Belegung rollt den Schritt zurück. Der
  Vorlauf zeigt den gezählten Versuch und die Fortsetzung im nächsten Lauf. So kann der Betrieb zwischen einer
  übergangenen Arbeit und einem noch offenen Schritt unterscheiden.
- **Audit und Nacharbeit.** `docs/user/auftraege-und-warteschlangen.md` Z. 330–339 und `docs/user/betrieb-audit.md` Z.
  158–194 ergeben zusammen einen brauchbaren Arbeitsweg. Auch bei `COMPLETED` prüft der Betrieb mit `audit.read` in
  `PROCESS_STEP_SELECTION` das Feld `omitted` bei `REJECTED_FALLBACK` und `RETURN_LIMIT`. Die Schrittkennung führt in
  die gebundene Definition. Bei `true` ist anhand des heutigen Stands zu entscheiden, ob die ausgelassene Änderung
  noch erforderlich und zulässig ist. Der Fehlercode darf bei der Lesung einer zuvor ausgelassenen Angabe fehlen. Ein
  Wegwechsel allein belegt keinen vollzogenen Entzug. Die Zuweisung bzw. Beziehung ist gesondert zu prüfen. Die neue
  Auswahl lässt Attributname und Wert weg, die ältere Auswahl bleibt prüfbar.

## D-1 · Anleitung nennt einen endgültigen Fehler trotz möglicher Fortsetzung

`docs/user/regelpakete.md` Z. 268–269 nennt für eine verletzte Validierung stets einen gescheiterten Versuch, Z.
274–275 und 479–482 für `OWN_ADVANTAGE_REJECTED` stets das unmittelbare Ende in `FAILED`. Wer danach nur gescheiterte
Instanzen untersucht, kann Handlungsbedarf bei einem regulären Ende übersehen. Z. 597–621 beschreibt die Ausnahme
zutreffend. Im Fall „der abgewiesene eigene Vorteil beendet die alte Rolle und auditiert die Abweisung“ läuft die
Instanz zum Entzug weiter. SPEC-401 Nr. 4 k) (1), (2) und (6) unterscheidet den abgewiesenen Befehl vom Ausgang der
Instanz.

**Nacharbeit für den Planner.** Die allgemeinen Aussagen zur Validierung und Wiederholung auf den normalen Fehlerweg
begrenzen und auf die Ausnahme bei `ObjectChanged.v2` verweisen. Die Abweisung eines eigenen Vorteils bleibt auch beim
Auslassen im Audit. `CAUSES_MISSING` bleibt ausgenommen. Anschließend die Anleitung anhand desselben Falls mit und
ohne ausstehenden Entzug lesen.

## Belege und Grenzen

- In `/tmp/699-live-evidence/core/blf/core/blf-process/build/test-results/{test,testJdk25}` sind je 28 Fälle in
  `ProcessRejectionTest` und elf in `ProcessFallbackRouteTest` grün. Dazu gehören die zulässige Rollenvergabe durch
  Dritte, der Entzug trotz Eigenvorteilsabweisung, fehlende Herkunft und der Weg hinter einem Warteschritt.
- `/tmp/699-v1/green/blf/adapters/driven/blf-persistence-postgresql/build/test-results/integrationTest` enthält beide
  erfolgreichen Fälle von `ProcessRejectionIntegrationTest`. Unter `/tmp/699-v1/green` melden
  `contract-test/blf-testing/contract-test.json` Z. 67 und
  `integration-test/integration-blf-persistence-postgresql-jdk21/contract-test.json` Z. 30 jeweils PASS für
  `audit-log/PERS-CT-07`. Die Rücklesung alter und neuer Auditdaten ist in der Nachverifikation zu V-1 ausgewiesen.
- `/tmp/699-r1all.xml` enthält sechs erfolgreiche Fälle in `ProzessfortsetzungDurchstichTest` einschließlich der Fälle
  zu POL-E2E-064. Gemäß `/tmp/699-handoff-r3.md` ist dies der Vorlauf auf `26b0e028b304ce4a0e480d9d2be2aa5335964afe`.
  Der E2E-Abschluss auf dem Lieferstand steht aus. Das Wiederlesen nach Neustart belegt hier keinen Absturz zwischen
  Speicherung und Bestätigung.
- Die Fortsetzung setzt einen erreichbaren zulässigen Entzug voraus. Sie garantiert keinen Entzug bei fehlender
  Herkunft, gelöschtem Auslöserobjekt oder Abhängigkeit von der ausgelassenen Arbeit. Eine Beziehung wird nur an
  Stelle einer bestehenden ersetzt. Älteren Instanzen ohne `originalState` fehlt der zusätzliche Schutz bei späterer
  Lesung. Andere Auslöser, eigener Anwendungscode, die noch gesondert behandelten Activity-Eingaben,
  `REQUEST_ASSIGNMENT` und die Erweiterung für `EVALUATION_BASIS_DORMANT` sind von diesem Urteil nicht umfasst.
