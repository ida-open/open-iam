# Review-Report: SEC-24 (d), Umfang der Rückführung — 2026-12-25

**Review-Art:** Spezifikation — gegen Lastenheft, ADR, Decken-Regel und den Code.

**Gegenstand:** Entwurf `s-168-sec24.patch` (SHA-256-Anfang `ea6b24e1`) gegen `main` `c37425f98`: Fehlertabelle
(`REIDENTIFICATION_DENIED`), SPEC-057 (`SEC-24`), SPEC-239 Nr. 3 b) und Nr. 4, SPEC-242 (`PSEUDO-E2E-006`), Historie.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); Kompatibilitätsregel
  der Spezifikation zur API-Versionierung; `THR-029`; SPEC-129; SPEC-239; SPEC-252; SPEC-484; SPEC-496; `E2E-016`
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md);
  [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md)
- `ReidentificationScenarios.kt` mit den Teilen zu Person und Codes, `MemoryReidentification.kt`,
  `docs/user/pseudonymisierung.md`, Pläne zu slice-168, slice-279, slice-512, slice-664, slice-739, slice-740, slice-768

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | `SEC-24` (d) verlangt weder verschiedene Klartexte noch das Leserecht des Anfordernden auf alle vier Werte. Tragen O1 und O2 denselben Wert, besteht der Fall auch, wenn `execute` das falsche Objekt liest. | SPEC-239 Nr. 3 b); `THR-029` | `spec/specification.md`, `SEC-24` | ja, Lesen des Orakels | Orakel unterscheidet den Bruch nicht |
| F-2 | LOW | Die Anwenderdoku nennt „anderes Objekt oder Attribut“ weiter als Ursache von `REIDENTIFICATION_DENIED`. Mit dem Text ist das falsch. | SPEC-239 Nr. 4 in der neuen Fassung | `docs/user/pseudonymisierung.md`, „Wenn es scheitert“ | ja, Suche nach dem Code | Nachzug an einer zweiten Stelle fehlt |
| F-3 | LOW | Der Plan zu slice-168 führt den entfallenen Fall in §1 und in der Dateitabelle („Fixture … mit Freigabe für ein anderes Objekt oder Attribut“). | SPEC-057 in der neuen Fassung | Plan zu slice-168 | ja, Suche nach dem Wortlaut | Nachzug an einer zweiten Stelle fehlt |

Kein Befund blockiert.

## Antworten auf die Fragen

1. **Schutz und Herstellbarkeit: ja.** `THR-029` nennt Selbstfreigabe, fehlende Berechtigung, Wiederverwendung,
   Verlängerung, Massenrückführung und den Weg über den Auftrag; der Schutz „Freigabe je Objekt“ steht in (d) nun als
   gelieferter Umfang statt als nicht auslösbare Abweisung. Das Lastenheft verlangt keine eigene Abweisung für ein
   anderes Objekt. Jeder Teil ist am Port herstellbar: je Freigabe `request` und `decide`, dann `execute` mit
   `grantId`, `read` vor und nach der Freigabe, das Audit. Die zweite Ausführung nutzt eine eigene Freigabe, weil die
   erste `USED` ist. Der Teil über die Schnittstelle ist auf Kompositionen beschränkt, die sie einbinden. Schärfer
   wird das Orakel mit F-1.
2. **Zusatzfelder: verträglich.** Keine Regel weist an der REST-Schnittstelle ein unbekanntes Feld allgemein ab. Die
   Kompatibilitätsregel der Spezifikation zur API-Versionierung lässt einen Consumer unbekannte Felder ignorieren.
   Abgewiesen werden sie nur bei benannten Dokumenten: Regelpaket, Prozessdefinition, Berechtigungsmodell,
   Zielkonfiguration, Quellenkonfiguration, Principal-Zuordnung. `POST /v1/objects/search` weist Query-Parameter ab;
   das gilt allein für diese Operation (SPEC-496). SPEC-252 nennt für `execute` nur `{grantId}` im Pfad und braucht
   keine Änderung. Die Ausführung selbst steht weiter im Audit.
3. **Weitere Nennungen des Zweigs:** allein F-2 und F-3. Der Code `REIDENTIFICATION_DENIED` bleibt für Selbstfreigabe,
   dieselbe Person und den nicht zugelassenen Auftrag; alle anderen Stellen der Spezifikation meinen diese Fälle. Der
   Code auf `main` liefert ihn allein bei der Entscheidung und in eingespielten Verletzungen; kein Fall des Vertrags
   prüft den entfallenen Zweig. slice-279, slice-739, slice-740 und slice-768 nennen ihn nicht, die Sicht auch nicht.
4. **ADR: kein Verstoß.** [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) verlangt, dass `SEC-24`
   besteht, und legt keinen Code für ein anderes Objekt fest; eine Freigabe über mehrere Objekte bleibt dort ein
   Anlass zur Neubewertung.
   [ADR-0078](../plan/adr/0078-hingenommene-handlungen-ueber-zwei-nicht-zugeordnete-identitaeten.md) verweist allein
   auf `SEC-24` (b), das unverändert ist.

## Wortlaut

**Zu F-1**, `SEC-24` (d), Beginn der Angriffsspalte:

> (d) Objekte O1 und O2 desselben Typs mit je zwei rückführbaren Attributen und vier verschiedenen Klartexten, die der
> Anfordernde alle lesen darf; für ihn eine Freigabe für O1 mit dem ersten Attribut und eine für O2 mit beiden, beide
> `APPROVED`; Ausführung der ersten, …

Der Rest von (d) bleibt.

**Zu F-2**, `docs/user/pseudonymisierung.md`, im selben Commit wie die Spezifikation:

> **Wenn es scheitert:** `REIDENTIFICATION_DENIED` (Freigabe durch den Anfordernden oder dieselbe Person),

**Zu F-3**, Plan zu slice-168, Dateitabelle:

> Fixture mit Leserecht je Attribut, zwei Objekten desselben Typs und je zwei rückführbaren Attributen

In §1 entfällt der Satzteil zu (d) „Freigabe für ein anderes Objekt oder Attribut“ samt der Bemerkung zum Port.

## Negativbefunde

- **Decken-Regel:** geprüft an allen geänderten Stellen und der Historie-Zeile; keine ADR, kein Slice, kein Commit.
- **Widerspruch in SPEC-239:** geprüft, ob „liefert genau deren Attribute“ (Nr. 3 b)) gegen „alle Attribute der Freigabe
  oder keines“ (Nr. 4 c)) steht; beides passt zusammen.
- **Schlusssatz von `SEC-24`:** geprüft; „außer in (d) kein Klartext“ nimmt allein die Antwort aus, die Ereignisse
  bleiben ohne Klartext.
- **`PSEUDO-E2E-006`:** geprüft; die Teilnummern bleiben, und die Beschreibung ist am Port herstellbar.
- **Zeilenlänge und Verweise:** `d-check` in einer Wegwerfkopie mit Patch und diesem Bericht, 0 Befunde.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen:** Orakel unterscheidet den Bruch nicht (1); Nachzug an einer zweiten Stelle fehlt (2). Für die zweite
Klasse ist die Suche vollständig: Spezifikation, Sicht, Lastenheft, ADRs, Pläne, Anwenderdoku und Code auf `main`.

## Verdikt

**Frei: ja.** F-1 und F-2 gehören in denselben Commit, F-3 in die Überarbeitung des Plans.

**Übergabe:** Bericht an den Koordinator; F-1 an den Architect, F-2 an den, der den Text übernimmt, F-3 an den Planner.
