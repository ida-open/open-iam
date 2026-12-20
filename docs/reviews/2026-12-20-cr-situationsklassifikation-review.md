# Review des CR-Entwurfs zur Situationsklassifikation des Vorab-Abgleichs

**Verdikt: Überarbeitung vor Annahme.** Die gemeinsame Benennung ist mit der optionalen Provisionierungsbibliothek
vereinbar. Die beantragten Mindestaktionen können jedoch einer zulässigen Erstübernahme entgegenstehen oder bei
bereits erfülltem Abwesenheitssoll eine Anlage verlangen.

**Review-Art:** Design-Review eines externen Lastenheftantrags, 2026-12-20, unabhängiger Reviewer (GPT-6).
**Gegenstand:** `docs/plan/cr/CR-situationsklassifikation-des-vorab-abgleichs-antrag-entwurf.md`, Zeilen 1–149.
Unversionierter Text, SHA-256 `c6c96efccac3589bd62c640a4df7c2040810f8db902ea81609b9e29e27cf9ed1`.
**Vergleichsstand:** `20c218281092ced45c90aabb28ec073bfa018659`, lokaler Reviewer-Skill v12.
**Eingang:** [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
[LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md), SPEC-138, SPEC-365, SPEC-674 bis
SPEC-679 und
SPEC-682. Verglichen wurden außerdem der IAM-Port in `Provisioning.kt` und der angenommene CR zur generischen
Provisionierung. Die Zeilennummern der Findings beziehen sich auf den eingefrorenen Antrag.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).


## Findings

| ID | Schwere | Pfad und Zeile im CR | Befund | Klasse |
|---|---|---|---|---|
| F-1 | HIGH | §1 Z. 31–34, §3 b) Z. 67–69 | Der Antrag setzt für die generische Bibliothek die Informationen des IAM-Ports voraus. Der spezifizierte generische Leseaufruf unterscheidet einen Fund, Abwesenheit und Lesefehler. Er liefert weder eine Treffermenge zur Korrelation noch den verbliebenen fachlichen Bedarf. | Zusage ohne nachweisbare Eingaben |
| F-2 | HIGH | §3 a), g) Z. 60–66, 81–84, 94–96 | Ein freigegebener Sollzustand mit gewünschter Abwesenheit und tatsächlich fehlendem Ziel erfüllt „ziel-fehlend“. Die Mindestaktion fordert Anlage. Ebenso ist ein fehlendes Objekt nach einem früheren Schreibaufruf mit unbekanntem Ausgang kein Beleg für eine sichere Wiederholung. | Mindestaktion widerspricht Soll und Schreibsperre |
| F-3 | HIGH | §3 d), g) Z. 72–74, 81–84, §5 Z. 133–140 | „Fremd“ umfasst auch einen eindeutigen Treffer ohne bisherigen Eigentumsnachweis, für den eine zulässige Erstübernahme freigegeben ist. Die unbedingte Sperre und das unabdingbare Schreibverbot lassen keinen beschriebenen Übergang in die Erstübernahme zu. | Bestehender autorisierter Pfad entfällt |
| F-4 | HIGH | §3 a), e) Z. 60–76, Z. 106–108 | „Eindeutig zugeordnet und verwaltet“ kann zugleich mit „Quelle entfällt“ oder mit „Verwaltungskriterien entfallen“ zutreffen. Es folgen verschiedene Mindestaktionen. Beim verwaisten Zielobjekt wechselt der Antrag zudem vom Vorab-Abgleich einer verwalteten Ressource zur Bestandsaufnahme. | Überlappende Situationen mit verschiedenen Schutzfolgen |
| F-5 | MEDIUM | §3 g), Z. 89–111, §4 Z. 115–125 | Die Negativkriterien zu „fremd“, „außerhalb“ und „nicht klassifizierbar“ prüfen nur Teile der geforderten Sperr- und Meldefolgen. Ein Klassifikator kann alle Beispiele bestehen und dennoch einen Auftrag ungesperrt lassen. | Mindestaktion ohne vollständiges Testorakel |
| F-6 | LOW | Z. 8, 29, 41, 74–79, 87, 125, 139–140, 148 | Der vorhandene Doku-Lauf meldet 14 Referenzen ohne Link auf die definierte Lastenheftkennung. | Dokumentationsgate |

## Gegenbeispiele und notwendige Entscheidungen

1. **Faktenquellen und Fehlerausgänge (F-1).** Der IAM-Port liefert in `TargetState` Treffer oder einen Fehler.
   Der generische `TargetConnector.read` arbeitet nach SPEC-678 Nr. 1 an einem `ResourceRef`; auch
   `ownershipMarker` ist optional. Der generische Bestand hat seitenweise Ergebnisse und kann unvollständig sein.
   Die Bibliothek führt hingegen Bedarfe, Eigentumsbeleg und Verwaltungsumfang bereits lokal (SPEC-675 Nr. 2, 4–5).
   Für jede Situation die nötigen Beobachtungen und deren Träger benennen. Welcher vorhandene Aufruf belegt mehrere
   Kandidaten? Wie bleiben ein nicht lesbares Ziel und eine unvollständige Inventur als solche erkennbar?
   SPEC-679 Nr. 1 verbietet daraus eine Abwesenheitsaussage. Eine Portänderung ist damit weder nötig erklärt
   noch ausgeschlossen. Belegt werden muss die behauptete Herleitbarkeit im jeweiligen Vertrag.
2. **Soll × Ist (F-2).** Der Lebenszyklusfall von
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) verlangt die Verifikation von
   Anwesenheit und Abwesenheit.
   Für dieselbe Beobachtung „fehlt“ sind mindestens zwei Gegenproben erforderlich: gewünschtes ABSENT bereits
   erfüllt, kein Anlegen; gewünschtes PRESENT mit vorangegangenem ungewissem CREATE, keine Wiederholung ohne den
   Nachweis nach SPEC-677 Nr. 3. Auch „bestätigt“ ist kein Schreibauftrag, wenn die freigegebene Differenz leer ist
   (IAM: SPEC-138 Nr. 3–4). Wann ist eine Anlage tatsächlich aktuell, autorisiert und technisch sicher?
3. **Zulässige Erstübernahme (F-3).** [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) j) und SPEC-138
   Nr. 8 erlauben unter ihren Voraussetzungen eine
   bestätigte Zuordnung bzw. eine ausdrücklich eingeschaltete automatische Erstübernahme.
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h/i) und
   SPEC-675 Nr. 4–5 kennen freigegebene Übernahme auch im generischen Modell. Für denselben eindeutigen Treffer
   mit und ohne zulässige Freigabe den Zeitpunkt der Klassifikation und den Übergang einschließlich Verifikation
   festlegen. Ausnehmung und zielspezifisches Übernahmeverbot müssen weiter greifen.
4. **Bezugsobjekt und Vorrang (F-4).** Zwei Quellbedarfe tragen dieselbe Ressource, eine Quelle entfällt.
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) erhält die Wirkung des
   verbleibenden Bedarfs. SPEC-675 Nr. 2 b) behandelt den letzten weggefallenen
   Bedarf abhängig von `onLastDemand`. Eine Ressource kann unter ihrer externen Kennung weiter eindeutig vorhanden
   sein. Welcher Eingang hat Vorrang, und welche Aktion folgt bei null, einem oder mehreren verbleibenden Bedarfen?
   Ferner stuft [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)
   a) ein Konto ohne Identitätstreffer als verwaist ein, auch ohne Eigentumsnachweis.
   Das ist eine eigene Klassifikation einer nur lesenden Bestandsaufnahme. Deren Ergebnis und die
   Auftragsklassifikation jeweils mit Grundmenge und Auslöser definieren. Ein allgemeiner Rückfall auf „mehrdeutig“
   macht gleichzeitige Treffer formal eindeutig, kann aber die vorgeschriebene Behandlung dauerhaft verhindern.
5. **Beobachtbare Abnahme (F-5).** Je Sperrfall klassifizierte Situation, ausbleibende Schreibaufrufe, Zustand des
   Auftrags und Meldung zusammen prüfen. Hat eine Inventur keinen Auftrag, den tatsächlich beobachtbaren Ausgang
   dafür eigens benennen. Ein unveränderter Signaturstand belegt nur die öffentliche Form; die Abbildung der
   tatsächlichen Leseantworten lässt sich am vorhandenen Connector-Vertrag prüfen.
6. **Dokumentationsbefunde (F-6).** Für die vorhandenen Kennungen
   [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) und
   [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) auf die Abschnitte
   im Lastenheft verlinken. Die 14 Meldungen stammen aus dem vorhandenen Lauf von `make gates` im Hauptarbeitsbaum,
   Teilprüfung `docs-check-host`. Die vorläufige Kennung des Antrags bleibt der Entscheidung über seine Annahme
   vorbehalten.

## Negativbefunde und Grenzen

Die Platzierung in der optionalen Provisionierungsbibliothek passt zu
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) k) und
[ADR-0120](../plan/adr/0120-provisionierung-als-optionale-blf-bibliothek.md). Die Trennung von
technischer Prüfung und deklarativer Fachentscheidung entspricht
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d/e) und
[LH-QA-01](../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik). In den untersuchten
Dateien findet sich kein Anlass, für die Klassifikation ausführbare Kunden-Hooks einzuführen. Die externen
Adapter-Lastenhefte und die historische OpenIDM-Analyse aus §§1 und 6 waren keine Prüfgrundlage. Der Review
bewertet den Antrag am Repo-Vertrag. Es wurden weder eine Implementierung noch neue Tests ausgeführt.

## Übergabe

Vor Annahme die vier HIGH-Befunde mit einer Entscheidungstabelle für Auftragsabgleich und Inventur klären.
Die Tabelle soll pro Fall die vorhandenen Eingaben, fachliche Freigabe, zulässige Aktion und beobachtbaren
Ausgang nennen. Der extern eingereichte Antrag blieb unverändert.
