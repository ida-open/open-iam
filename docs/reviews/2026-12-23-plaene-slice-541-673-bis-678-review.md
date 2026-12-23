# Review-Report: Pläne zu slice-541, 673 bis 678 und den Einträgen aus fünf ADRs — 2026-12-23

**Review-Art:** Plan-Review — gegen Lastenheft, angenommene ADRs und Spezifikation.

**Gegenstand:** `docs/plan/planning` am Commit `e8e102fa030d12412050c3cb1ee3385ebb699fe6` auf `plan-start`: slice-541,
656 bis 660, 663, 665 bis 667, 669 bis 678, Welle 016 und Roadmap; Vergleichsstand ist `7b622cfd6`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
- SPEC-137, SPEC-450, SPEC-674 bis SPEC-682
- [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md),
  [ADR-0189](../plan/adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md),
  [ADR-0190](../plan/adr/0190-form-eines-entziehenden-bedarfs.md),
  [ADR-0191](../plan/adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md),
  [ADR-0192](../plan/adr/0192-wirksame-freigabe-einer-zielbindung-erkennen.md)
- Früherer Report `2026-12-23-plaene-slice-541-666-667-review` (F-1 bis F-9)
- `Rejections.kt` des Keycloak-Connectors und `Provisioning.kt` auf `main`

**Vorgehen:** Texte gelesen. Skripte haben die Fallkennungen aus SPEC-682 den Plänen zugeordnet und die Z-Zellen beider
Stände wortweise verglichen. Kein Test und keine Mutation gefahren.
[ADR-0193](../plan/adr/0193-anfangsgeheimnis-bei-der-anlage.md) ist nach Auftrag nicht geprüft.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM, vor `next/` von slice-541 | Der Signaturstand nennt `active` in `ReadResult.FOUND` und `InventoryItem`, `ownershipMarker` aber nur in `InventoryItem`. Die Spezifikation führt ihn in beiden. slice-673 braucht ihn beim Lesen (`PRV-CT-60`, `-63`, `-65`, `-66`), slice-677 für N-14 und N-15. Nach der Tabelle ergänzt slice-673 nichts und slice-677 allein die Typen zu `findings`. Fehlt das Feld, bricht der Signaturstand gleich im nächsten Slice. | SPEC-678 Nr. 1 | slice-541 §3 „Erster Signaturstand“ | ja, `make port-signaturen-check` | Angabe ohne Träger |
| F-2 | MEDIUM, (a), (b), (c) vor `next/` von slice-541, (d) vor slice-673, (e) vor slice-666 | slice-541 verspricht je nicht beachteter Angabe einen Übergangsfall. An fünf Stellen fehlt der Fall oder der Zwischenstand ist nicht benannt: (a) Ausnahme aus `apply` nach `PROCEED` bis slice-678: `QUARANTINED`, aber keine Schreibsperre genannt; der Aufruf kann noch wirken, während ein neuer Auftrag schon schreibt. (b) Gelöschtes Quellobjekt bis slice-666: Bedarf und Zugang bleiben stehen, nur in §1 gesagt. (c) `DISCARD` bis slice-676: Entzug bleibt geschuldet, nur in §1 gesagt. (d) `onLastDemand = DISABLE` läuft ab slice-673, das Fehlen von `active` beim Lesen prüft erst slice-675 (M-12); dazwischen ist offen, ob der Auftrag `VERIFIED` wird. (e) Quellobjekt gelöscht, während allein eine Schutzmaßnahme lebt, zwischen slice-666 und slice-676: offen, ob die Ressource samt Maßnahme entfällt. Kein Zielsystem ist betroffen, weil G-1 bis G-4 gelten. | SPEC-677 Nr. 3 und Nr. 9, SPEC-678 Nr. 1, SPEC-679 Nr. 4 | slice-541 §1, §3 „Übergänge“; slice-673 §3 „Aktivsein“; slice-666 §1 | ja, Übergangsfall | Zwischenstand ohne Fall |
| F-3 | MEDIUM, vor `next/` von slice-660 | slice-660 passt nicht in ein Review: 68 U-Zellen, dazu die Zellen zu Abweichung und IAM-Anschluss. Die Teilung steht nur als Ausweichweg unter den Risiken, und ihre Naht (U-26 bis U-38) ist nicht sauber: U-8b, U-8c und U-13 brauchen dieselben früheren Bereiche mit `countsUntil`, U-29 braucht sie nicht. | SPEC-674 Nr. 4 b), SPEC-675 Nr. 3 d) | slice-660 §2, §6 „Umfang“ | ja, Lesen | Umfang |
| F-4 | MEDIUM, eigener Slice | U-50 behebt einen bestätigten Fehler auf `main`, liegt aber hinter elf Slices der Kette. `Collected.outcome()` nimmt den ersten nicht dauerhaften Fehler und verdeckt damit einen späteren unbekannten Ausgang. Die Korrektur braucht weder die Bibliothek noch einen neuen Typ: `OUTCOME_UNKNOWN` und der Weg des heutigen Workers bestehen. | SPEC-137 Nr. 11 c) (3); `TGT-CT-14` siebter Fall | slice-660 U-50, §6 | ja, `TGT-CT-14` | Korrektur an den Umzug gebunden |
| F-5 | LOW | Die Einplanung von slice-671 verlangt das Lesen von V-1 bis V-20; die Tabelle reicht bis V-21. | — | slice-671 §4 | ja, Lesen | Zahl nicht nachgezogen |

Kein Befund blockiert den Schnitt oder die Reihenfolge. F-2 ist eine Klasse: Der Planner prüft jedes „bis dahin“ und
jeden Ausschluss in §1 der Slices 541 und 673 bis 677, nicht allein die fünf Stellen.

## Wortlaut zu den Befunden

**F-1,** slice-541 §3 „Erster Signaturstand“, statt „`active` in `ReadResult.FOUND` und `InventoryItem` sowie
`ownershipMarker` in `InventoryItem`“:

> `active` und `ownershipMarker`, je in `ReadResult.FOUND` und `InventoryItem`

**F-2 (a),** slice-541 §3, Zelle „Ausgang eines Zielaufrufs bis slice-678“, Ergänzung in (1):

> Nach einer Ausnahme mit `PROCEED` bleibt außerdem die Schreibsperre wie nach `UNKNOWN`.

Rote Mutation: „Ausnahme nach `PROCEED` lässt die Ressource ohne Schreibsperre“.

**F-2 (b) und (c),** slice-541 §3, zwei neue Zeilen der Übergangstabelle:

> | Gelöschtes Quellobjekt bis slice-666 | B, Übergangsfall ohne Kennung | Das Quellobjekt eines Bedarfs wird gelöscht:
> Bedarf, Aufträge und Zielinhalt bleiben, der Fake-Connector zeichnet nichts auf | Bedarf entfällt ohne Entzug |
>
> | Verworfener Entzug bis slice-676 | B, Übergangsfall ohne Kennung | `DISCARD` eines Entzugs: kein
> `REMOVAL_ABANDONED`, der Inhalt bleibt zu entfernen, die nächste Sollversion entzieht ihn | Entzug gilt als erledigt |

**F-2 (d),** slice-673 §3, Zelle „Aktivsein“, Ergänzung:

> Liefert `read` danach kein `active`: nicht `VERIFIED`. Den Ausgang im Einzelnen trägt slice-675 (M-12).

Rote Mutation: „Fehlendes `active` gilt als inaktiv“.

**F-2 (e),** slice-666 §1, Ergänzung am Punkt zu slice-676, mit einem Übergangsfall in §3, den A-5 ersetzt:

> Bis dahin bleibt eine Ressource, an der allein eine Schutzmaßnahme lebt, nach dem Löschen des Quellobjekts geführt,
> und der Entzug der Maßnahme läuft weiter.

**F-3,** Teilung von slice-660; der neue Slice liegt direkt danach und vor slice-656:

> Der neue Slice trägt frühere Bereiche und `contested`: U-8b, U-8c, U-13, U-26 bis U-28 und U-30 bis U-38. Bis dahin
> bleibt der Bereich eines entfernten, ersetzten oder geänderten Ziels von `iam` belegt, und bei einer Überschneidung
> über Mandanten ist allein die übergebene Bindung `BLOCKED`. Beides hält je ein Übergangsfall in slice-660. Kein
> Release vor slice-659.

U-29 und U-39 bis U-49 bleiben in slice-660. Damit liegen dort noch 53 U-Zellen; der Übergangsfall zur Überschneidung
ersetzt U-26 nicht, sondern endet mit ihm. slice-656 startet dann nach dem neuen Slice, weil er `contested` liest.

**F-4,** neuer kleiner Slice ohne Welle, sofort möglich, sobald ein Platz frei ist:

> Der Keycloak-Connector meldet bei mehreren gescheiterten Entzügen den ersten unbekannten Ausgang, sonst den ersten
> vorübergehenden Fehler, sonst die erste Abweisung. Belegt mit dem siebten Fall von `TGT-CT-14` in beiden Reihenfolgen
> und dem Folgelauf aus U-50 am heutigen Worker.

U-50 bleibt in slice-660 als Bestandsfall. U-55 bis U-65 gehören dorthin, weil sie den Adapter auf die Bibliothek
prüfen.

**F-5,** slice-671 §4: „V-1 bis V-21“.

## Antworten auf die Schwerpunkte

**1. Träger der Fälle.** Kein genannter Fall und kein Teilfall ist weggefallen; keiner hat zwei Träger für dieselbe
Aussage.

| Fall | Träger der Teilfälle |
|---|---|
| `PRV-CT-19` | 675 (Z-01, 02, 04, 06 bis 09, 28, 29, M-3), 674 (Z-03), 671 (V-11), 666 (L-22) |
| `PRV-CT-102` | 673, 675, 671, 676 (A-11), 656, 657, 658, 659; `iam` 660 |
| `PRV-CT-144` | 678 (X-1 bis X-10), Wechsel des Zugangs 657 |
| `PRV-CT-145` | 678 (X-12 bis X-16), nicht lesbare Seite 671 (V-21) |
| `PRV-CT-146` | 660 (U-57 bis U-63) |
| `PRV-CT-150`, `-151` | 677 (N-1 bis N-9), unvollständiger Lauf auch 671 (V-16), `iam` 660 (U-51) |
| `PRV-CT-152` | 677 (N-11, N-12), `absenceGrants` 658 |
| `PRV-CT-153` | 677 (N-13, N-14), Zugang 657, Fassung 663, Ablösung 659 |
| `PRV-CT-155` | 675 (M-1, M-2), Ablösung 659 |
| `PRV-CT-156` | 675, 671 (V-3, V-4, V-20), 666 (L-17, L-20), 676 (A-1 bis A-8), 656, 658, 659; `iam` 660 (U-52) |
| `PRV-CT-157` | 678 (X-17, X-18), geltende Fassung und `partField` 663 |
| `PRV-CT-158` | 676 (A-8 bis A-18), 656, 657, 659 |
| `PRV-CT-159` | 656, nach Stilllegung und Ablösung 659 |
| `PTC-CT-01` | 541 mit `active`, je Feld 678 (X-19), am echten Ziel 660 (U-54) |
| `PTC-CT-08` | zwei Konfigurationen 663, Paar einer Ablösung 659 |
| `PTC-CT-17`, `-18` | 678 (X-20 bis X-25), `unguardedClasses` 663, am echten Ziel 660 (U-64, U-65) |
| `PTC-CT-20` | 677 (N-15), Kopie in einem anderen Teil 663 |
| `TGT-CT-13`, `-14` | zweiter Lauf, vierter und siebter Fall 660 (U-50, U-55, U-56), übrige im Bestand |
| `PSEUDO-E2E-018` (f) | 665 (T7); den Grund des Ziels liefert 660, die Startbedingung nennt es |

Z-Zellen: Jede der dreißig hat am neuen Stand einen Träger. Von den verschobenen sind Z-03, Z-14, Z-28 und Z-29
geändert. Z-29 folgt der neuen Form, Z-28 trägt zusätzlich die Meldung, die übrigen Änderungen sind Verweise. Die aus
slice-673 herausgelösten Sätze zu `PRV-CT-42`, `-44`, `-48`, `-58`, `-60` und `-62` stehen in slice-674 und slice-675.

**2. Übergangsregeln.** Die drei Abweichungen von SPEC-676 und SPEC-677 sind ausdrücklich, haben je Fall, Mutation und
ersetzenden Slice und enden vor slice-660, also bevor eine Hauptquelle die Bibliothek nutzt. Die Lücken nennt F-2. G-1
bis G-3 bis slice-657, danach G-5 bis slice-672 und „kein Release vor slice-659“ greifen in allen Plänen ineinander.

**3. Reihenfolge.** Die Kette ist in Start und „Bindung nach außen“ beidseitig gleich und ohne Kreis, auch mit 669, 670,
672, 661, 507, 535, 664 und 665. Der Signaturstand trägt bis auf F-1 jede Angabe, die ein Connector liest oder nennt;
`TargetSession.endpoints` und die Angaben aus slice-658 folgen begründet, weil vorher kein Connector gebaut wird.

**4. Umfang.** slice-660 teilen (F-3). slice-666 ist mit 50 Zellen der nächste große; seine Naht steht in §4 und ist
sauber. Keiner der kleinen Teile gehört zusammengelegt: slice-676 und slice-677 haben 18 und 15 eigene Zellen, und ein
gemeinsamer Slice mit slice-666 wäre wieder zu groß.

**5. Frühere Befunde.** F-1 bis F-9 sind erledigt:

| Befund | Stand |
|---|---|
| F-1 bis F-4 | unverändert erledigt |
| F-5 `HELD` aus `PRV-CT-143` | slice-658, Zelle „Werte je Versuch unter Sperre“ |
| F-6 Teilung von slice-541 | erledigt mit 673, 674, 675 und 678 |
| F-7 Z-28 (3) | slice-675, mit Meldung und Mutation |
| F-8 sechs fehlende Zellen | 669 (W-21), 670 (S-7, S-14), 671 (V-19), 672 (H-16, H-17) |
| F-9 Text in slice-541 | gekürzt |

## Grenze dieses Reviews

- Satz für Satz abgeglichen sind die genannten Fälle. Die übrigen Fälle aus SPEC-682 sind allein auf das Vorhandensein
  eines Trägers geprüft.
- Nicht neu gelesen sind die O-, S- und W-Zellen sowie die Zellen von slice-656 bis 659 und 663 ohne Bezug zu den fünf
  ADRs.
- Ob die Mutationen rot werden, zeigt erst der Bau.

## Negativbefunde

- Kein Fall und keine Z-Zelle ohne Träger; `PRV-CT-12` und `PTC-CT-05` stehen in den Bereichsangaben von slice-541.
- Keine Bedingung eines Vorgängers widerspricht einem Nachfolger, auch G-4 am Quellsatz `durchstich` nicht.
- Die Zählung der Welle (27 Slices) und „sechzehn Teile“ stimmen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 0 |

## Verdikt

**Schnitt und Reihenfolge sind tragfähig, kein Befund blockiert.** slice-541 geht nach `next/`, sobald F-1 und F-2 (a)
bis (c) eingetragen sind; ein weiteres Review braucht es dafür nicht. slice-660 wird vor `next/` geteilt (F-3), und die
Korrektur am Keycloak-Connector bekommt einen eigenen Slice davor (F-4).

## Nachtrag: Nachschau am Commit `8c2cc6632`

**Gegenstand:** allein die Änderungen an den Plänen zwischen `e8e102fa0` und
`8c2cc6632448b8aba5cf6b2ea2de74822236e8cb`: F-1 bis F-5, die neuen Übergangsfälle und die Teilung von slice-660. Den
Plan zu slice-680 prüft der Report `2026-12-23-plan-slice-680-review`. Kein Test gefahren.

| Befund | Stand |
|---|---|
| F-1 | erledigt: `active` und `ownershipMarker` stehen je in `ReadResult.FOUND` und `InventoryItem` |
| F-2 (a) bis (e) | erledigt, je mit Fall, Mutation und ersetzender Zelle. Die geänderten Ausschlüsse der Slices 666, 671 und 673 bis 678 nennen jetzt den Stand bis dahin |
| F-3 | erledigt mit slice-679 |
| F-4 | erledigt mit slice-680; dessen Plan braucht vor dem Start eine Korrektur (eigener Report, F-1) |
| F-5 | erledigt |

**Übergangsfälle.** Die neuen Fälle in slice-541 (Aktivsein, gelöschtes Quellobjekt, verworfener Entzug, Überschneidung
über Mandanten), 666, 671, 674 und 675 widersprechen weder einander noch den Zellen, die sie ersetzen. Jeder ersetzende
Slice nennt den Fall in seinem Bestand.

**Teilung 660/679.** Ein Skript hat beide Stände verglichen: 76 Zellen vorher, danach 61 in slice-660 und 15 in
slice-679, keine verloren, keine doppelt; der Text der 15 verschobenen ist gleich. In slice-660 bleiben 53 U-Zellen.
Die zwei Übergangsfälle sind sicher: Ein bisheriger Bereich bleibt belegt statt zu früh frei, und bei einer
Überschneidung schreibt allein ein Mandant. slice-656 startet nach slice-679, die Kette bleibt ohne Kreis.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | LOW | O-13 nennt für die Übergabe in B noch slice-660 (U-35); die Zelle liegt in slice-679. | — | slice-667 §3, O-13 | ja, Lesen | Verweis nicht nachgezogen |

**N-1,** Wortlaut: „Die Übergabe in B trägt slice-679 (U-35)“.

**Verdikt der Nachschau:** Kein Befund blockiert. Die Einplanungsbedingung von slice-541 ist aus Sicht dieses Reviews
erfüllt; seine Startbedingungen bleiben davon unberührt.
