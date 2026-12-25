# ADR-0233: Eine Fachdomäne, die nicht antwortet, verbraucht keine Wiederholung

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** —

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), j),
[ADR-0201](0201-warten-auf-ein-belegtes-ziel.md) — bleibt im geltenden Umfang unverändert; diese Entscheidung ergänzt
sie um eine andere Ursache, [ADR-0220](0220-befund-zur-abweichung-im-rueckruf-schreiben.md) — bleibt; regelt den Fehler
in `DriftHandler`

**Schärft:**
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 2 c) und
h),
[SPEC-674](../../../spec/specification.md#spec-674--module-blf-provisioning-api-und-blf-provisioning-schnitt-und-migration)
Nr. 3, `SPEC-675` Nr. 5 f), `SPEC-119` Nr. 3, `SPEC-120`, `SPEC-165`, `SPEC-678` Nr. 1, `SPEC-679` Nr. 2, `SPEC-681`,
`SPEC-682` (`PRV-CT-222`, `PRV-CT-223`), `SPEC-1004`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Vor jedem Schreibaufruf fragt die Bibliothek die Fachdomäne, ob die Freigabe noch gilt
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e)), und nach einem Restore,
was zurückzuhalten ist (j)). Kann die Fachdomäne ihren Stand gerade nicht lesen, wirft ihre Umsetzung eine Ausnahme. Was
dann mit dem Auftrag geschieht, sagt die Spezifikation nicht. Zählt die Ausnahme, bleibt ein Entzug nach einer kurzen
Störung liegen, bis eine Person ihn fortsetzt.

[ADR-0201](0201-warten-auf-ein-belegtes-ziel.md) trägt den Fall nicht: Sie gilt für ein von anderen belegtes Ziel, und
eine Störung des Ziels zählt dort ausdrücklich weiter. Hier wartet ein Auftrag erstmals wegen eines Fehlers im Code der
Fachdomäne.

**Technik oder Zusage:** Technik. Buchstabe e) der Anforderung verbietet das Schreiben ohne gültige Freigabe, f)
verlangt Quarantäne nach ausgeschöpften Wiederholungen. Vor der Antwort wird nichts wiederholt.

**Bedrohung:** Eine fehlerhafte Fachdomäne hält Aufträge endlos auf, und ein Entzug bleibt unbemerkt aus. Oder eine
Ausnahme gilt als Freigabe.

## Entscheidung

Wir wählen: **Antwortet eine Fachdomäne außer `iam` auf eine Rückfrage vor dem Schreiben mit einer Ausnahme, wartet der
Auftrag ohne Höchstzahl und wird nach fünf bis etwa zehn Minuten gemeldet. Ohne Antwort beginnt kein Schreibaufruf, der
sie braucht.**

1. **Rückfragen:** `ReleaseCheck`, `RestrictionLedger` und `RestoreHold`. Störung und Programmfehler lassen sich nicht
   sicher unterscheiden und werden gleich behandelt.
2. **Entzüge brauchen `RestoreHold` nicht.** Wirft `state`, warten allein die Operationen, die einen Zugang erweitern.
   Wirft `split`, läuft allein ein Auftrag, der nur entzieht.
3. **Kein Zähler steigt durch das Warten.** Was schon gesendet wurde, zählt. Fehlt die Antwort im letzten zulässigen
   Versuch, steht dem Auftrag nach der Antwort genau ein weiterer zu.
4. **Wartezeit, Meldung und Metrik** sind die für ein belegtes Ziel, mit eigenem Grund `DOMAIN_CHECK_FAILED`. Ein
   Logeintrag nennt den Vertrag, nie den Text der Ausnahme.
5. **`ProvisioningAuthority`** wartet nicht: Ohne Antwort wird die Operation mit `POLICY_UNAVAILABLE` abgewiesen.

**Verhältnis zur ADR zum belegten Ziel:** Ergänzung, keine Ablösung. Dort geht es um das Ziel, und eine Störung des
Ziels zählt weiter. Ihr Einwand gegen das Warten nach vorübergehenden Fehlern (dort Alternative D) gilt hier nicht: Die
Ursache liegt in der eigenen Anwendung, und Meldung, Metrik und Logeintrag nennen sie.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Als lesende Wiederholung zählen | Kein neuer Grund; ein Programmfehler endet in Quarantäne | Ein Entzug bleibt nach einer kurzen Störung liegen; eine Entscheidung je Auftrag |
| B — Warten mit Höchstdauer, danach Quarantäne | Kein endloses Warten | Dieselbe Lücke, nur später |
| C — Eigene Antwort `UNAVAILABLE` in `ReleaseCheck` | Störung und Programmfehler getrennt | Eine Ausnahme bliebe trotzdem zu regeln; die Fachdomäne müsste jeden Fehler selbst einordnen |
| D — Nichts festlegen | Nichts zu bauen | Der Ausgang bleibt für die Fachdomäne unvorhersehbar |
| **E — Warten ohne Höchstzahl mit Meldung (gewählt)** | Läuft nach der Störung von selbst weiter; Vorbild vorhanden | Ein Programmfehler hält Aufträge auf, bis ihn jemand behebt |

## Konsequenzen

- Positiv: Nach einer Störung der Fachdomäne läuft ein Auftrag von selbst weiter, und Entzüge laufen, soweit sie die
  Antwort nicht brauchen.
- Negativ, akzeptiert: Ein Programmfehler führt durch das Warten allein nicht in Quarantäne. Bemerkt wird er durch
  Meldung, Metrik und Log.
- Negativ, akzeptiert: Jeder wartende Auftrag fragt spätestens nach jeweils fünf Minuten erneut.
- Grenze: Eine Rückfrage, die hängt statt zu werfen, ist nicht erfasst.
- Folgepflicht: eigener Slice mit den Fällen unten; Anleitung für Fachdomänen.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Ausnahme gilt als `RELEASED` oder als `WITHDRAWN` (je eine) | `PRV-CT-222` | `make contract-test` |
| Ausnahme zählt als Versuch oder als lesende Wiederholung (je eine) | `PRV-CT-222` | `make contract-test` |
| Keine Meldung oder Meldung je Übernahme (je eine) | `PRV-CT-222` | `make contract-test` |
| `RestoreHold` wirft: alle warten, oder die Ausnahme gilt als `NONE` (je eine) | `PRV-CT-222` | `make contract-test` |
| Nach dem letzten Versuch kein weiterer oder beliebig viele (je eine) | `PRV-CT-222` | `make contract-test` |
| Ausnahme aus `ProvisioningAuthority` gilt als `ALLOW` | `PRV-CT-223` | `make contract-test` |

## Re-Evaluierungs-Trigger

Ein Betreiber meldet einen Programmfehler, der trotz Meldung länger als einen Tag Aufträge aufhielt. Ort:
Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-25 | Proposed, Anlass ist ein Wunsch von Open NET | — |
| 2026-12-25 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0233`.
