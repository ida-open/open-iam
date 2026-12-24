# Review-Report: Schaubilder in „Aufträge und Warteschlangen“ (Entwurf) — 2026-12-24

**Review-Art:** Code — Aussagen und Schaubilder des Entwurfs gegen die Spezifikation und die Architektur-Sicht.

**Gegenstand:** Entwurf für `docs/user/auftraege-und-warteschlangen.md`, noch nicht committet; verglichen mit `main` bei
`7d3053aa0`. Neu sind sechs Schaubilder, die Sätze dazu und der Zustand `HELD`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Auftrag: Maßstab ist die Spezifikation als Zielbild, nicht der Baustand; ein Slice-Plan liegt nicht vor
- `spec/specification.md`: SPEC-004, SPEC-026, SPEC-119 Nr. 3, SPEC-124, SPEC-225 Nr. 3, SPEC-454, SPEC-462, SPEC-492,
  SPEC-677 Nr. 6, SPEC-988, SPEC-989, Abschnitt „Recalculation“
- `spec/architecture.md`: ARC-003, ARC-004, ARC-043, Datenfluss mit Messaging-Adapter
- `AGENTS.md` (Hard Rules), [MR-002](../../harness/conventions/MR-002-dokumentation-nach-zielgruppe.md)

Der Vergleich ist Lesen; kein Test und kein Gate lief. Die Ersatzwortlaute gingen mit der Übergabe an den Verfasser.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Satz zu `DISCARDED` gilt nicht für überholte Aufträge in `QUARANTINED`. In der Identitätsverwaltung bleibt ein solcher Auftrag dort, bis ihn jemand verwirft; die Wiederaufnahme wird abgewiesen. Wer dem Satz folgt, wartet vergeblich. | SPEC-225 Nr. 3 c), SPEC-119 Nr. 3 | Entwurf Z. 158–159 | ja — Lesen der Übergänge nach `DISCARDED` | Zusage ohne ihre Grenze |
| F-2 | MEDIUM | Das Übersichtsbild zeigt den Betrieb ohne Broker, ohne es zu sagen. Mit Broker legt der Empfänger der Nachricht die Neuberechnungsaufträge aus Änderungen und die Prozessinstanzen an, nicht die Änderung selbst. | SPEC-026, SPEC-492 Nr. 3, SPEC-124; Datenfluss mit Messaging-Adapter | Entwurf Z. 34–35 | ja — Lesen | Zusage ohne ihre Grenze |
| F-3 | MEDIUM | Der Entwurf verweist für die Bedeutung aller Zustände auf den Absatz „Zustände“; dort fehlt `HELD`. | SPEC-988 Nr. 3 bis 5, SPEC-989 Nr. 3 | Entwurf Z. 129–131; `docs/user/ziele-und-quellen.md` · „Zustände“ | ja — Suche nach `HELD` | Verweis ohne Inhalt am Ziel |
| F-4 | LOW | „beide Wege“ ist sachlich richtig, lässt sich im Bild aber als die Zweige „nein“ und „ja“ lesen. Ohne Verbraucher des Typs genügt die Verarbeitung für die Prozessinstanzen. | SPEC-492 Nr. 3 f) | Entwurf Z. 256 | ja — Lesen | Beschriftung mehrdeutig |
| F-5 | LOW | Im Bild der Prozessinstanz verdeckt „Ende erreicht“ die Beschriftung „nächster Schritt, Wiederholung oder Warten“. Im Bild der Neuberechnung verdeckt „Fehler oder Absturz, später erneut“ die Beschriftung „Worker übernimmt“. | Auftrag „jede Beschriftung“ | Entwurf Z. 71–73, 188–189 | ja — Zeichnen mit Mermaid 11.16.0 | Beschriftung verdeckt |
| F-6 | LOW | „Versuche oder Frist erschöpft“ ist nicht der einzige Weg nach `FAILED`: Die endgültige Abweisung eines Befehls wegen eigener Vorteile führt ohne Wiederholung dorthin. Die Tabelle darüber sagt richtig „etwa“. | SPEC-124 | Entwurf Z. 190 | ja — Lesen | Zusage ohne ihre Grenze |
| F-7 | LOW | „Werte geschrieben“: `COMPLETED` entsteht auch, wenn der Worker Ergebnisse auslässt oder sich nichts ändert. Die Tabelle darüber sagt richtig „die zulässigen Ergebnisse festgeschrieben“. | SPEC-004 j) | Entwurf Z. 72 | ja — Lesen | Zusage ohne ihre Grenze |
| F-8 | INFO | Mermaid dreht die Richtung innerhalb des Hintergrundkastens: Die Bilder mit `flowchart TB` laufen von links nach rechts, das mit `flowchart LR` von oben nach unten. Lesbar sind alle drei. | — | Entwurf Z. 23, 106, 239 | ja — Zeichnen | Richtung weicht vom Quelltext ab |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Neuberechnung | bestätigt: alle Übergänge entsprechen SPEC-004 und ARC-003 |
| Aktivierung | bestätigt: Auftrag je betroffenem Typ, Gruppen, Abschluss erst mit dem letzten Objekt; gilt mit und ohne Broker |
| Provisionierung | bestätigt: jeder gezeichnete Pfeil steht in SPEC-119 Nr. 3 und ARC-043. Weggelassen sind `IN_PROGRESS → PENDING`, `RETRYABLE → RECONCILING`, `RECONCILING → RECONCILING` und die Wege nach `DISCARDED` ohne Entscheidung; „vereinfacht“ deckt das, kein wesentlicher Übergang fehlt |
| `HELD` | bestätigt: Eintritt aus `IN_PROGRESS`, Freigabe nach `PENDING` |
| Prozessinstanz | bestätigt: vier Zustände, drei Endzustände, keine Rückkehr |
| Zustellung | bestätigt: zwei unabhängige Teile, Wiederholung ohne Höchstzahl, mit Broker „versandt“ nach seiner Bestätigung |
| Provisionierung mit Broker | bestätigt: Der Auftrag entsteht im Commit der Änderung, nicht aus einer Nachricht |
| Übrige Textstellen | Der Vergleich zeigt außer der Zustandsliste der Provisionierung nur Ergänzungen |
| Links und Anker | alle lösen relativ zu `docs/user/` auf |
| Mermaid | alle sechs Schaubilder mit dem lokal vorhandenen Mermaid 11.16.0 gezeichnet, ohne Fehler; die Fassung von GitHub ist nicht geprüft |
| Zeilenlänge | über 120 Zeichen nur eine unveränderte Tabellenzeile und die `init`-Zeilen der Schaubilder; solche Zeilen stehen auch in `docs/user/ueberblick.md` auf `main`; `make docs-check-host` lief nicht |
| Baustand, Planung, Chronik | nichts davon in den neuen Teilen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zusage ohne ihre Grenze · Verweis ohne Inhalt am Ziel · Beschriftung mehrdeutig ·
Beschriftung verdeckt · Richtung weicht vom Quelltext ab

Die Klasse „Zusage ohne ihre Grenze“ trat schon im Review des Überblicks vom selben Tag auf. Die neuen Sätze und
Beschriftungen dieses Entwurfs sind deshalb vollständig darauf geprüft; F-1, F-2, F-6 und F-7 sind alle Fundstellen.

## Verdikt

**Merge-blockierend:** ja — F-1 bis F-3 führen den Leser zu einer falschen Erwartung oder ins Leere. Alle sind mit
Textänderungen behebbar. F-4 bis F-8 blockieren nicht.

**Übergabe:** Befunde und Ersatzwortlaute gehen an den Verfasser. Der Report ersetzt keine Verifikation.

**Nachtrag:** F-1 bis F-8 sind mit dem Wortlaut dieses Reports eingearbeitet, im selben Commit wie dieser Report.
