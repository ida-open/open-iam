# Review-Report: Übernahme von ADR-0206 und Lastenheft 0.127.0 — 2026-12-23

**Review-Art:** Design — Übernahme angenommener Entscheidungen in Lastenheft und Spezifikation.

**Gegenstand:** auf dem Zweig `plan-start` `3589223bf` (Lastenheft 0.127.0), `a6eac334d`
([ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) gegen den Entwurf in `b8211086e`) und `8e2ee6d90`
(SPEC-119 Nr. 3, Zeile `HELD → PENDING`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
- [ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md),
  [ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md),
  [ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md),
  [ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md)
- SPEC-119 Nr. 3, SPEC-674 bis SPEC-677, SPEC-679, SPEC-680, SPEC-682

**Vorgehen:** Die Diffs sind vollständig gelesen, Entwurf und Spezifikation am Wort-Diff von Hand verglichen. Das
Zusammenspiel ist am Text hergeleitet; Tests sind nicht gefahren.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Übergangsliste nennt für `QUARANTINED → DISCARDED` die manuelle Entscheidung, das Löschen des Quellobjekts und das Entfernen des Ziels. Außer für `iam` gibt es weitere Wege mit `ORDER_SUPERSEDED`. Für die übrigen Zustände verweist der Punkt „überholt“ allein auf die Regel von `iam` | SPEC-675 Nr. 2 c) (3) und Nr. 5 d), SPEC-679 Nr. 4 e) | `spec/specification.md` · SPEC-119 Nr. 3 | nein, Review | Verweis |

Er blockiert nicht: Die geltenden Regeln stehen vollständig an ihren Stellen, und die Liste schließt sie nicht aus.
Die Lücke bestand zum Teil schon vor dieser Übernahme.

## Wortlaut

**F-1,** neuer Punkt in SPEC-119 Nr. 3 nach dem Punkt „`RECONCILING → DISCARDED`: Der Auftrag ist überholt …“:

> `PENDING`, `RETRYABLE`, `HELD` oder `QUARANTINED → DISCARDED`, außer für `iam`: Der Auftrag endet mit
> `ORDER_SUPERSEDED`, wo SPEC-675, SPEC-677 oder SPEC-679 es sagt, ohne manuelle Entscheidung und ohne weiteren
> schreibenden Aufruf. Für `IN_PROGRESS` und `RECONCILING` gilt SPEC-677 Nr. 1 e).

## Antworten

1. **Lastenheft 0.127.0:** in Ordnung. Beide Einschübe in
   [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) stehen im
   vorgeschlagenen Wortlaut; sonst ändern sich allein Version und Historie. Die Historie nennt nichts Tieferes.
2. **[ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md) gegen den Entwurf:**
   inhaltsgleich. Die Absätze (1) bis (7), die Einschübe in SPEC-676, SPEC-677,
   SPEC-679 und SPEC-681 sowie `PRV-CT-58`, `PRV-CT-177`, `PRV-CT-178` und `PRV-CT-182` sind vollständig übernommen.
   Die Ergänzung „außer nach SPEC-676 Nr. 3 b)“ trägt an beiden Stellen: Ohne sie verböte SPEC-677 Nr. 1 den neutralen
   Auftrag, den SPEC-676 Nr. 3 b) für die Übernahme ausnimmt. In Buchstabe f) öffnet sie nicht mehr, weil die Ausnahme
   allein den neutralen Auftrag einer Übernahme mit Marker oder ohne Operation meint. Sie ist die einzige inhaltliche
   Ergänzung.
3. **Zusammenspiel:** kein Widerspruch, siehe unten.
4. **Übergangsliste:** Ein Verweis reicht; Wortlaut unter F-1. Er nimmt `iam` aus, weil dort ein überholter Auftrag in
   `QUARANTINED` bleibt (`LC-E2E-014`). Er nennt die drei Festlegungen statt einzelner Buchstaben, weil neben der
   Übernahme auch SPEC-675 Nr. 2 c) (3) und SPEC-679 Nr. 4 e) diesen Weg gehen.

## Zusammenspiel

- **[ADR-0199](../plan/adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md):** Ohne lesbare Zulassung sendet
  eine Übernahme nur an einer Ressource, die vorher einen Eigentumsnachweis trug, und dort nur einschränkend.
  `RETRYABLE` hält die Absicht offen.
- **[ADR-0200](../plan/adr/0200-uebernahme-beendet-die-loeschfreigabe.md):** Die Löschfreigabe endet mit der Aufnahme
  und lebt nach einem Ende ohne `ADOPTED` nicht auf. Bei laufendem anderem Auftrag oder ungeklärtem Löschen ist `adopt`
  `WRITE_LOCKED`; (2) verweist für Löschaufträge auf diesen Absatz.
- **[ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md):** Ein wartender Auftrag steht in `RETRYABLE`; die
  Absicht bleibt offen, bis er endet oder eine neue `desiredVersion` die Übernahme beendet.
- **[ADR-0205](../plan/adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md):** Die Bestätigung eines
  Entzugs ist bei offener Übernahmeabsicht `WRITE_LOCKED`; beide Wege laufen nie zugleich.
- **`8e2ee6d90`:** stimmt mit SPEC-677 Nr. 6 c) und d) überein: Außer für `iam` bleiben beide Zähler. Das gilt auch nach
  der Restore-Sperre, denn Nr. 6 d) nennt deren Freigabe. Ein Auftrag einer Übernahme behält sie ebenso.

## Negativbefunde

- Decken-Regel: Das Lastenheft nennt keine Spezifikation und keine ADR, die Spezifikation keine ADR und keinen Slice.
- Prüfform: Jede neue Zusage der Übernahme hat einen Fall oder eine Ergänzung eines Falls in SPEC-682.
- Weitere Stellen zu neutralen Aufträgen (SPEC-675 Nr. 3 b), SPEC-677 Nr. 2 a), Nr. 2 e) und Nr. 6, SPEC-680 Nr. 2):
  kein Widerspruch zur Ausnahme.

## Verdikt

Kein blockierender Befund. **`a6eac334d` nach `main`: ja,** samt `3589223bf` und `8e2ee6d90`. F-1 kann vorher oder
später folgen.
