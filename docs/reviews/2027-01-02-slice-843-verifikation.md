# Verifikation von slice-843 am Stand ecceda7c4, Teil 1, vorzeitig beendet — 2027-01-02

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `main...ecceda7c4` auf dem Zweig `slice-843`, ohne `stempel/` 107 Dateien.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-02

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:** Plan von slice-843, [ADR-0249](../plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md), `SPEC-542` Anm. 10 Nr. 12 und 13, `AGENTS.md`, das Review von
slice-843 und die beiden Reviews zur Zuordnung der Sonde (slice-845).

---

## Verdikt

**Nicht bestanden: eine Auflage vor der Freigabemessung (V-1), eine vor der Closure (V-2).** V-1 ändert eine Datei, an
deren Prüfsumme die Freigabe hängt. Der Auftrag verlangt dafür den sofortigen Bericht; die Verifikation endet deshalb
vor den restlichen Proben.

## Findings

| Nr. | Stufe | Stelle | Befund |
|---|---|---|---|
| V-1 | MEDIUM, Auflage vor der Messung | `build-logic/src/main/java/openiam/aufzeichnung/Klassenbild.java`, `aufbau` und `Leser` | Der Aufbau ist eine sortierte Menge und verliert die Reihenfolge von Feldern, Schnittstellen, Record-Komponenten und Annotationen. Annotationen an Record-Komponenten liest er gar nicht. Eine Testklasse, deren Ergebnis davon abhängt, wird nach der Änderung mit altem `PASS` übernommen. Kein Fall und keine benannte Grenze deckt das |
| V-2 | LOW, Auflage vor der Closure | `.claude/commands/close-welle.md`, Schritt 1 | Die Anweisung nennt weiter `make integration-test` ohne `VOLLER_LAUF=welle-closure`. DoD und Plan §3 verlangen den Nachzug der Rollen-Anweisungen; der Diff ändert unter `.claude/` nichts. Mit Freigabe führe die Welle-Closure sonst mit Auswahl |

**Beleg zu V-1**, gefahren mit den Helfern der Probe von `klassenauswahl`: erster Lauf grün, dann die Änderung, dann ein
Lauf mit Eintrag und einer mit leerer Ablage. Die Testklasse liest den Typ über Java-Reflexion.

| Änderung am benutzten Typ | Mit Eintrag | Leere Ablage |
|---|---|---|
| Zwei Felder getauscht | übernommen, Exit 0 | Exit 1 |
| Zwei Schnittstellen getauscht | übernommen, Exit 0 | Exit 1 |
| Zwei Komponenten eines Records getauscht | übernommen, Exit 0 | Exit 1 |
| Zwei Record-Komponenten getauscht, gelesen über den Namen des Parameters | übernommen, Exit 0 | Exit 1 |
| Zwei Annotationen der Klasse getauscht | übernommen, Exit 0 | Exit 1 |
| Annotation an einer Record-Komponente entfernt | übernommen, Exit 0 | Exit 1 |
| Gegenprobe: zwei Werte eines `enum` getauscht | fährt, `METHODE`, Exit 1 | Exit 1 |
| Gegenprobe: neues Feld | fährt, `AUFBAU`, Exit 1 | Exit 1 |

**Reichweite heute.** In den Quellen der drei Integrationseinheiten und ihrer Adapter fand eine Textsuche keinen
Test, dessen Ergebnis davon abhängt. `ClassShape` in `blf-catalog` ordnet Felder nach ihrer Reihenfolge zu; die
Build-Dateien der drei Einheiten nennen `blf-catalog` nicht, wohl aber die Referenzanwendung (E2E, slice-844).
`PostgresUnitOfWork` liest Schnittstellen in ihrer Reihenfolge; eine Wirkung auf ein Testergebnis ist nicht belegt. Ein
falsches `PASS` im heutigen Bestand ist also nicht gezeigt. Bibliotheken wurden nicht durchsucht.

**Warum trotzdem Auflage.** `SPEC-542` Anm. 10 zählt Annotationen ohne Ausnahme zum Aufbau; die letzte Zeile vor den
Gegenproben widerspricht dem. Die Reihenfolge nennt die Spezifikation nicht. Eine Korrektur nach der Messung macht die
Freigabe ungültig.

**Was die Behebung zeigen muss.** Jede der sechs Änderungen lässt die Testklasse mit Grund `AUFBAU` fahren, und eine
Mutation je Art (Reihenfolge, Annotation an der Komponente) ist rot. Wer die Reihenfolge stattdessen als Grenze
annimmt, nennt sie in der Sensor-Beschreibung; die Annotation an der Komponente bleibt dann ein Verstoß.

## DoD

| DoD | Verdikt | Grundlage |
|---|---|---|
| **A** Auswahl mit Begründung | nicht bestätigt: V-1. Sonst beim Lesen kein weiterer Fehler; der echte Lauf mit Freigabe wartet auf Messung | Code gelesen, acht eigene Fälle gefahren |
| **B** Sicherheitsnachweis | offen, wartet auf Messung | Nötig: Je Zeile der Fehlerliste macht der volle Lauf mindestens eine Testklasse rot, und der Lauf mit Auswahl macht dieselben rot |
| **C** Messbares Ziel | offen, wartet auf Messung | Nötig: mindestens drei gefahrene Änderungen, zusammen höchstens 50 % der Zeit, höchstens 2 % nicht bestimmbar, umgekehrte Reihenfolge gleich, Werte im Messbericht |
| Einschalten | offen, wartet auf Messung | Nötig: Zeile in `freigabe.tsv`, deren Prüfsummen und Commit zum Stand passen; A14 im echten Lauf |
| `make aufzeichnung-probe`: Teilmuster, Archivinhalt | nicht geprüft | Probe nicht gefahren |
| `make gates`, Mutationen in §7 | `make gates` für diesen Stand plausibel; Mutationen offen | Der Nachweis nennt den Commit vor `ecceda7c4` und einen Dateibaum, der sich allein in fünf Stempeln der Integration unterscheidet. Nach V-1 ist ein neuer Lauf nötig; §7 ist leer |
| `make stempel-check` | offen | Nicht gefahren; die Eingangs-Hashes wurden nicht nachgerechnet. V-1 macht die Stempel der Integration ungültig |
| E2E | offen, Closure | Auf dem Stand, der nach `main` geht |
| Review und Verifikation | Review liegt vor; Verifikation mit diesem Bericht nicht bestanden | `docs/reviews/` |
| Dokumentation | nicht bestätigt: V-2 | Bauanleitung, `AGENTS.md` und Sensor-Beschreibungen gelesen; der Diff von `harness/README.md` nicht |
| §7, Register, Risiken | offen, Closure | §7 ist leer |

**Einstufung.** DoD A und B sind korrektheitskritisch: Ein zu Unrecht übernommenes `PASS` ist eine falsche Freigabe.

## Plan gegen Diff

- **Fehlt:** der Nachzug unter `.claude/` (V-2). Messbericht und Freigabe fehlen erwartbar.
- **Zusätzlich:** die Sonde aus slice-845, übernommen als Stand `ac73d54fb`. Am geprüften Stand weicht
  `Sonde.java` davon ab (16 Zeilen neu, 8 entfernt), durch die Korrektur `224a642bc`.
  Ob der Plan die Übernahme vollständig beschreibt, ist nicht geprüft.
- R2-3 und R2-4 des zweiten Reviews zur Zuordnung sind nach dem Code mit `0f842bfed` umgesetzt; gefahren wurde es nicht.

## Kernfrage

Ja, es gibt einen solchen Weg: V-1. Gelesen und ohne Befund: roter, abgebrochener und hart beendeter Lauf, wechselndes
Ergebnis, Ausfall der Testumgebung, geänderter Stand während des Laufs, unbekannte Angaben der Aufzeichnung,
gleichnamige Ressourcen. Das ist gelesen, nicht durch Mutation belegt.

## Selbst gefahren, nur gelesen, nicht geprüft

- **Selbst gefahren**, in einem eigenen Klon des Stands: acht eigene Fälle der Auswahl in zwei Läufen.
- **Nur gelesen:** Plan, ADR, Spezifikation, Reviews, Kern der Auswahl, Skripte, Teile der Probe, Gate-Nachweis.
- **Nicht geprüft, Teil 2:** beide Proben unverändert; die fünf eigenen Mutationen; je Zusage der ADR und Spezifikation
  ein Fall mit roter Mutation; der Anteil aus slice-845 im Einzelnen; die Änderungen der Testumgebungen; die Stempel.
- Integration, E2E, Docker und `make gates` fuhr die Verifikation nicht.
