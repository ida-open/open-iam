# Review-Report: slice-546 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Plan, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-546` @ `d3fd1444e`, Diff gegen `main` @ `8a734a333` (im Zweig enthalten).

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-546, Code-Review vom selben Tag; dessen Befunde F-1 bis F-4 prüft dieser Bericht mit
- [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
- [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- Lauf- und Mutationsprotokolle des Implementers

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Die neun neuen Fälle tragen keinen `@spec`-Tag. Die Fallliste kennt sie nicht, die Matrix führt den Bezug des Slice weiter unter „Ohne Nachweis“. | [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5 | `ToolConnectionTest` | ja | Neuer Fall ohne Tag |

**Vorschlag.** An der Klasse ein Tag auf
[LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
mit dem Freitext „keine Secret-Ausgabe“, danach die Matrix neu erzeugen. Der Zusatz `Negative` gehört nicht daran: Die
Fälle belegen von diesem Kriterium allein die Ausgabe. Die Datei liegt unter `referenzanwendung/`; ihre Änderung
verlangt beide E2E-Targets erneut. Lohnend ist das vor der Closure nur, wenn sie ohnehin noch einmal laufen.

## DoD-Punkte

Die ersten beiden Punkte sind sicherheitskritisch: Ein Kennwort in Fehlertext oder Protokoll öffnet den Zugang zur
Datenbank.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Gemeinsame Stelle für jedes Profil | erfüllt | Alle zehn Profile öffnen über `connection` und damit über `ToolConnection.open`; Meldung mit Variable und SQLSTATE, ohne Adresse und ohne Ursache. `DriverManager` steht in keiner anderen Klasse der Referenzanwendung |
| Fall in `make test` | erfüllt | `password=` und Benutzerinformation, je ungültige Adresse; Meldung, Stacktrace, Ursache, `nextException` und `suppressed` geprüft. 9 Fälle je JDK, keiner übersprungen |
| Hinweis in der Anleitung | erfüllt | behobener Zustand und Bedeutung der SQLSTATE |
| `make gates` grün | offen | Exit 0 auf `c087b9bc1`; seither Korrekturen aus dem Review und Merge von `main` |
| Review | erfüllt | Bericht liegt vor, nicht blockierend; F-1 bis F-4 behoben |
| Verifikation | erfüllt | dieser Bericht |
| Closure-Notiz, Register, Risiko aus §6 | offen | Sache der Closure |
| Drei Paarungen | offen | Sache der Wellen-Closure |

E2E an der Closure nennt die DoD nicht als eigene Zeile, der Plan nennt es in §3. Es ist geschuldet, weil der Diff
Dateien unter `referenzanwendung/` ändert (SPEC-542 Anm. 10 Nr. 6 b) und Nr. 7), und beim Schreiben dieses Berichts
**offen**: Beide Targets laufen noch.

## Befunde des Reviews

| Befund | Ergebnis |
|---|---|
| F-1 | behoben. Der neue Fall wirft im Treiber eine `IllegalStateException` mit der Adresse; fängt `open` allein `SQLException`, ist genau er rot |
| F-2 | behoben. Die Anleitung nennt `08004` mit der Ursache in der Kennwortdatei |
| F-3 | behoben. `harness/sensors/test.md` nennt die Fälle und den Start als eigener Prozess |
| F-4 | behoben. Das KDoc nennt die Grenze und ihren Grund |

## Rote Belege

Gelesen sind alle elf Mutationen mit Diff und Meldung. Jede ist rot, je am erwarteten Fall: Treibertext übernommen,
Ausnahme als Ursache, Logger nicht angehalten, Stufe nicht zurückgesetzt, SQLSTATE weggelassen, Adresse gekürzt, allein
`SQLException` gefangen, `DriverManager` in `Referenzschema` und in `AuditChainVerification`, Fehler im Profil
verschluckt und der Zustand vor dem Bau. Jede Zeile der Mutationstabelle im Plan ist damit belegt.

Die ersten zehn liefen vor dem Review. Seit `56426436f` ändert sich im Hauptcode des Slice allein eine Zeile KDoc; die
Belege gelten weiter. Eigene Mutationen waren nicht nötig.

## Plan gegen Diff

Der Diff trifft die Dateitabelle genau; dazu kommen Stempel, Plan und Review-Bericht. Die Punkte unter „Ausdrücklich
NICHT“ sind eingehalten: Ausgabe und Status der Audit-Prüfung sind unverändert, die Übergabe des Kennworts auch. Keine
DoD-Zeile sagt einen davon zu.

## Läufe

| Lauf | Stand | Exit |
|---|---|---|
| `make test`, `make spec-abdeckung` | `8b049dd5a` | 0 |
| `make gates` | `c087b9bc1` | 0 |
| `make e2e-embedded`, `make keycloak-e2e-embedded` | `d3fd1444e` | offen |

`d3fd1444e` ändert gegenüber `8b049dd5a` allein Stempel. `main` steht inzwischen auf `5f5b8f51f` und ist noch nicht
gemergt; die vier Commits dort ändern allein Dokumente und verlangen keinen neuen E2E-Lauf.

## Restrisiken

- **Profile mit Migrationspaket:** Sechs Profile startet kein Fall als Prozess. Sie nutzen denselben Weg zur Verbindung,
  belegt am Code und an den Klassendateien. Die Grenze steht im Plan.
- **Fehler nach dem Aufbau:** Ihren Text gibt weiter der Treiber oder der Server. Das ist das Risiko aus §6; das Review
  fand in pgjdbc 42.7.7 keine Stelle, die dabei die Adresse nennt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ToolConnection`, `Referenzschema`, `AuditChainVerification` | geprüft, ohne Befund |
| Exit-Status der Werkzeuge | geprüft, ohne Befund; 1 bei den Profilen, 2 bei der Audit-Prüfung |
| Anleitung und Sensor-Text gegen den Code | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Neuer Fall ohne Tag

## Verdikt

**Merge-blockierend:** nein. Beide Liefer-Punkte und der Hinweis in der Anleitung sind erfüllt. V-1 hält die Closure
nicht auf. Eine Nachverifikation braucht es nicht.

**Vor der Closure fehlen:** beide E2E-Targets mit Exit 0, `make gates` auf dem Stand nach dem letzten Merge, die
Closure-Notiz mit Lerneintrag, das Register, der Ausgang des Risikos und die Häkchen.

**Übergabe:** an den Planner für die Closure.
