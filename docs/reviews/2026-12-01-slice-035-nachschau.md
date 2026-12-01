# Nachschau slice-035, Commit c0d9d6b, 2026-12-01

**Ablage:** Der Lauf hat die Datei auftragsgemäß nicht selbst geschrieben. Die ausführende Session hat seinen Text
wortgleich bis auf verlinkte Kennungen und umbrochene Zeilen abgelegt.

Geprüft: allein M-1 bis M-4, L-1 bis L-3 und neue Lücken der Korrektur. Keine Datei geändert, kein
Commit, kein Netz. `make docs-check-host`: 0 Befunde (232 Dateien).

## Stand je Finding

| Finding | Stand | Beleg bzw. Rest |
|---|---|---|
| M-1 Timeout-Fall | behoben | `PSEUDO-E2E-018` (c) bis (f): erneuter Entzug, Abweichung, Abweisung, Ende |
| M-2 reiner Entzugsauftrag | behoben, neue Lücken | SPEC-239 Nr. 2 d), `PSEUDO-E2E-019`; N-H-1, N-M-1, N-M-2 |
| M-3 JDBC-Rollenspalte | behoben | Lastenheft-Tabelle nennt die Bedingung wie SPEC-452 |
| M-4 Ausnahme in p) | behoben | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) samt Akzeptanzkriterium; Weite siehe unten |
| L-1 Zähler und Übergänge | behoben | c) (2), SPEC-119-Übergänge, SPEC-210 |
| L-2 Kernfelder | behoben | `BYPASSRLS`, `REPLICATION` ergänzt; die übrigen bleiben eine Auswahl |
| L-3 [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) "je Ziel" | behoben | Nennt `aws-iam`, `azure`, `kubernetes` als Ausnahmen |

## Antwort auf die zwei Fragen

- VERIFIED trotz Tresorausfall: **Ja**, ein Auftrag kann als erfolgreich gelten, obwohl das Ziel vom
  Sollzustand abweicht (N-H-1, N-M-1). Für verlangte Entzüge selbst habe ich keinen solchen Weg gefunden:
  d) (1) verlangt Ausführung und Nachweis durch Lesen.
- Ausnahme in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p): **so eng wie die Spezifikation.**
  Dieselben drei Zwecke wie SPEC-239 Nr. 2 a)
  (Adressieren, zurückzunehmende Werte, beim Ersetzen nicht geliefertes Feld), allein solange das
  Zusatzwissen fehlt. SPEC c) verweist auf genau diese Zwecke.

## Neue Findings

### N-H-1 (HIGH): VERIFIED ohne Vergleich, obwohl das Ziel einen anderen Wert trägt

- quelle: Korrektheit im Provisionierungsauftrag; [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), "nicht
  in stillschweigendem Erfolg"
- pfad: `spec/specification.md` (um Z. 16175), "Diese Felder vergleicht der"
- befund: d) (3) schließt aus "gleiche Form wie in `lastVerified`", dass das Ziel den Wert trägt.
  `lastVerified` sagt nur, was der letzte **verifizierte** Auftrag verlangte, nicht, was seither im Ziel
  steht. Das Lastenheft kennt für Erfolg ohne Vergleich keine Ausnahme; die neue in p) gilt nur Entzügen.
- Szenario 1: A ist mit Wert 1 verifiziert. B schreibt Wert 2, der Aufruf läuft in ein Timeout mit
  Wirkung; das Attribut geht zurück auf Wert 1, C überholt B. Der Tresor fällt aus. C verlangt die Form
  aus `lastVerified`, vergleicht nicht und wird `VERIFIED`; im Ziel steht Wert 2. SPEC-225 Nr. 3 b)
  sieht vor, dass der jüngere den Ausgang des überholten im Vorab-Abgleich liest.
- Szenario 2: Jemand ändert das Feld im Ziel, die Drift-Prüfung erzeugt einen Auftrag, bei dessen
  Ausführung der Tresor fehlt. Er wird `VERIFIED`, die Abweichung bleibt.
- Grenze: Eine spätere Drift-Prüfung mit Tresor kann es aufdecken. Bis dahin steht ein Erfolg im Audit,
  und `lastVerified` führt einen Wert, den das Ziel nicht trägt. d) verlangt auch keinen Entzug im
  Auftrag, gilt also für jeden Auftrag.
- verifizierbar: nein
- klasse: Erfolg aus dem letzten Soll statt aus dem Istzustand

### N-M-1 (MEDIUM): Einschränkende Felder fallen unter das VERIFIED, die Anwenderdoku sagt das Gegenteil

- quelle: SPEC-239 Nr. 2 d) (3); SPEC-137 Nr. 11 f); SPEC-452 Nr. 2 l) (5)
- pfad: `spec/specification.md`, "kein Feld nach SPEC-137 Nr. 11 f) ist"
- befund: 11 f) erfasst freigeschaltete Felder **ohne** die einschränkenden. Ein einschränkendes Feld aus
  einem `TOKENIZED`-Attribut erfüllt also d) (3) und wird nicht verglichen. `docs/user/ziele-und-quellen.md`
  sagt dagegen "darf nicht in einem freigeschalteten Feld stehen", also auch kein einschränkendes.
- Szenario: `userWorkstations` stammt aus einem solchen Attribut, jemand leert es im Ziel (mehr ist
  erlaubt). Nach SPEC endet der Auftrag bei Tresorausfall `VERIFIED`, nach der Doku wird er wiederholt
  und geht in die Quarantäne. `PSEUDO-E2E-019` (f) unterscheidet das nicht.
- verifizierbar: nein
- klasse: Ausschluss über eine Definition, die die kritische Teilmenge ausnimmt

### N-M-2 (MEDIUM): Kein Pflichtfall prüft Bedingung d) (2)

- quelle: SPEC-239 Nr. 2 d) (2)
- pfad: `spec/specification.md`, "das Lesen jeden übrigen Teil des Sollzustands zeigt"
- befund: `PSEUDO-E2E-018` ändert nur ein `TOKENIZED`-Attribut. `PSEUDO-E2E-019` ändert höchstens dieses
  ((d)) oder legt es in ein freigeschaltetes Feld ((f)). Nirgends steht neben dem Entzug ein offener
  Teil ohne Pseudonym, etwa eine neue Zuordnung, das Aktivieren oder ein Klartext-Attribut.
- Szenario: Eine Umsetzung prüft nur d) (1) und (3). Sie besteht alle Fälle und meldet `VERIFIED`, obwohl
  eine verlangte Änderung nie geschrieben wurde.
- verifizierbar: nein
- klasse: Fehlender Negativfall zu einer Erfolgsbedingung

### INFO

- N-I-1: Die Korrektur schwächt eine Zusage ab (neue Ausnahme in p)), unter derselben Version 0.91.0. Die
  Historie nennt sie. Der Plan (§1, §3) ist nicht nachgeführt und hält keine Entscheidung des Nutzers
  dazu fest; er sollte sie vor der Closure kennen.

## Ungeprüft

- `make gates` als Ganzes; DoD.
- Zusammentreffen von Tresorausfall mit verweigerter oder nicht auswertbarer Rückführungs-Policy.
- Ob die Fälle (c) bis (f) gegen die Familienabschnitte (verzögerte Sichtbarkeit, SPEC-138 Nr. 5) passen.
- Alles außerhalb des Diffs von c0d9d6b, soweit oben nicht genannt.

## Verdikt

M-1, M-3, M-4 und L-1 bis L-3 sind behoben, die Ausnahme in p) ist nicht weiter als die Spezifikation.
M-2 ist für den Entzug selbst geklärt, die Lösung öffnet aber eine neue Lücke: HIGH 1, MEDIUM 2, INFO 1.

**Blockierend** wegen N-H-1. Dies war die eine Nachschau: Vor der Closure braucht N-H-1 eine Entscheidung,
mindestens einen Slice in `open/`; N-M-1 und N-M-2 hängen an derselben Regel d).
