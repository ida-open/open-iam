# Slice slice-655: Lastenheft: öffnendes Löschen unter der Restore-Sperre

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Zuordnung, vorgeschlagen für
[wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) ·
[ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md) (setzt diese Änderung voraus)

**Verantwortlich:** Claude (Architect, Zweig plan-start)

**Autor:** Claude (Architect). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Das Lastenheft sagt, was nach einem Restore für ein Löschen gilt, das nach Festlegung der Fachdomäne einen
Zugang öffnet. Der Text steht in §3.

**Anlass:** Anliegen der externen Fachdomäne Open NET vom 2026-12-23, Material eines Dritten. Fällt bei Kubernetes die
letzte Netzwerkregel eines Pods weg, ist jeder Verkehr erlaubt.

**Warum eine Zusage und keine Technik:** j) sagt dem Betreiber zu, was nach einem Restore ohne Freigabe geschieht: Ein
Löschen einer eigenen Ressource läuft „sofort“, ohne Bedingung. Im selben Satz sperrt j) jede Änderung, die einen Zugang
erweitert. Für ein öffnendes Löschen widersprechen sich beide Hälften. Hielte die Technik es zurück, nähme sie eine
Zusage zurück; ließe sie es laufen, öffnete sie einen Zugang trotz Sperre. Die Spezifikation darf präzisieren, aber
keine der beiden Hälften streichen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung für `iam`: [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
  g) bleibt; dort öffnet kein Löschen einen Zugang.
- Keine Pflicht der Fachdomäne, etwas festzulegen: Ohne Festlegung gilt der heutige Satz.
- Keine Angaben, Reihenfolgen und Ersatzwege — das ist Technik und steht in
  [ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

### Liefer-Punkte

- [x] Der Text aus §3 steht nach der Freigabe in `spec/lastenheft.md`, mit Versionsschritt und Historie-Zeile.
- [x] Die Spezifikation führt den Zusatz zur Restore-Sperre aus
  [ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md) in der Fassung mit dieser Änderung.

### Abnahme- und Closure-Pflichten

- [x] Freigabe durch den Operator, getrennt von der Annahme der ADR.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; Beobachtungs-Register fortgeschrieben.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan

### Textvorschlag

**Annahme:** Der Operator hat den Text samt Akzeptanzkriterium am 2026-12-23 freigegeben, dazu getrennt die ADR. Er
steht wörtlich im Lastenheft 0.119.0.

**[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j), bisher:**

> Gesperrt sind allein Änderungen, die eine Berechtigung oder einen Zugang herstellen oder erweitern, für jede Vorgabe
> ohne solchen Eintrag und in einer Fachdomäne ohne solche Einträge für alle; ein Entzug, ein Deaktivieren und ein
> Löschen einer Ressource, deren Eigentum nachgewiesen ist, laufen sofort. Das Entfernen einer Ressource ohne
> Eigentumsnachweis ist kein Entzug und wird abgewiesen, nicht zurückgehalten.

**Neu:** Beide Sätze bleiben wörtlich. Zwischen ihnen kommt hinzu:

> Legt eine Fachdomäne fest, dass ein Löschen, Deaktivieren oder Entfernen bei ihr einen Zugang herstellt oder
> erweitert, ist es wie jede solche Änderung gesperrt; was sich dabei entziehen lässt, ohne einen Zugang zu erweitern,
> wird sofort entzogen. Ohne diese Festlegung und für die IAM-Provisionierung bleibt es beim sofortigen Lauf.

**Neues Akzeptanzkriterium,** nach „Boundary (Entzug ohne Einträge in der Ablage)“:

> - **Boundary (Löschen, das einen Zugang öffnet):** Gegeben: Eine Fachdomäne ohne IAM, die für eine Art ihrer
>   Ressourcen festgelegt hat, dass deren Löschen einen Zugang erweitert, und je ein offener, zulässiger Löschauftrag
>   des Sicherungsstands für eine Ressource dieser Art, die selbst einen Zugriff gewährt, und für eine Ressource einer
>   anderen Art, beide mit nachgewiesenem Eigentum. Wenn: Nach dem Restore mit Restore-Angabe die Verarbeitung startet.
>   Dann: Ist der gewährte Zugriff der ersten sofort entzogen, sie selbst besteht aber bis zur autorisierten Auflösung
>   der Sperre fort; die zweite wird sofort gelöscht.

**Historie:** nächste freie Version, „Löschen, das einen Zugang öffnet: Legt eine Fachdomäne das fest, wartet es nach
einem Restore auf die Freigabe; ohne Festlegung und für die IAM-Provisionierung unverändert“, mit der Kennung der
Anforderung und Buchstabe j).

### Bestand

Gesucht nach „laufen sofort“, „läuft sofort“, „Restore-Angabe“ und „Löschen einer Ressource“ in `spec/lastenheft.md`.
Ausgang je Stelle:

| Stelle | Ausgang |
|---|---|
| [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) | ergänzt |
| [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), „Boundary (Entzug ohne Einträge in der Ablage)“ | bleibt: Der Auftrag dort entzieht einen Zugriff |
| [LH-FA-55](../../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) mit Kriterien und die Abnahme der IAM-Provisionierung | bleibt, gilt allein `iam` |
| [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e), f) | bleibt: Löschfreigabe und Abwesenheit als Soll ändern sich nicht |

### Prüfzelle

| Festlegung | Fall | Rote Mutation |
|---|---|---|
| Öffnendes Löschen wartet, der Entzug darin nicht, ohne Festlegung unverändert | `PRV-CT-89` | Löschen läuft sofort; Entzug wartet mit; Ressource ohne Festlegung wartet |

## 4. Trigger

**Start** (`next` → `in-progress`): Der Operator hat den Text freigegeben und
[ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md) angenommen.

## 5. Closure-Trigger

Beide Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Lehnt der Operator die Änderung ab, läuft ein öffnendes Löschen nach einem Restore weiter sofort; die ADR wird dann
  nicht angenommen — **Ausgang:** entfallen. Der Operator hat Text und ADR am 2026-12-23 angenommen.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

- **Ergebnis:** Satz und Kriterium stehen seit `2028c98d8` wörtlich im Lastenheft, Version 0.119.0 mit Historie-Zeile.
  Die Spezifikation führt den Zusatz zur Restore-Sperre seit `2aea39668` in `SPEC-680` Nr. 2, das Leeren vor dem Löschen
  in `SPEC-677` Nr. 1 g) und den Fall `PRV-CT-89` in `SPEC-682` Nr. 1.
- **Was hat funktioniert:** Das [Review](../../../reviews/2026-12-23-adr-0171-adr-0172-slice-655-review.md) las den Text
  zusammen mit [ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md), bevor beides dem Operator vorlag. Der
  [Abgleich](../../../reviews/2026-12-23-adr-0173-review.md) (Teil A) fand den eingetragenen Text gleich dem
  freigegebenen. Die [Prüfung der Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0169-bis-0172-review.md) fand
  das Leeren und das Löschen in der Spezifikation passend zum Lastenheft.
- **Was ging anders als geplant:** Der Entwurf der ADR führte eine Ersatzfassung für den Fall, dass der Operator die
  Änderung ablehnt. Sie trug nicht (F-4 des Reviews) und ist entfallen; die ADR setzte die Freigabe seitdem voraus.
  Die Historie-Zeile nennt über den Vorschlag aus §3 hinaus, dass der Entzug sofort läuft; das gibt den freigegebenen
  Satz wieder.
- **Weg durch den Lifecycle:** Der Text entstand, während der Plan noch in `open/` lag; die Übergänge nach `next/` und
  `in-progress/` sind erst bei der Closure nachgeholt.
- **Gates:** `make gates` ist auf `main` grün gelaufen, Stand `8982cec26`. Dieser Slice ändert seitdem allein
  Markdown-Dateien unter `docs/` und `spec/`; dafür läuft `make docs-check-host`. Einen Auslöser der E2E-Läufe nach
  `SPEC-542` Anm. 10 Nr. 7 berührt er nicht.
- **Steering-Loop-Eintrag (Lerneintrag, geschärfte Regel):** Bietet ein Entwurf eine Ersatzfassung für den Fall an, dass
  eine Änderung des Lastenhefts abgelehnt wird, wird sie wie der Entwurf selbst gegen den dann geltenden Satz geprüft,
  auch für Abläufe, die Entzug und Erweiterung in einem Aufruf verbinden. Trägt sie nicht, setzt der Entwurf die
  Änderung voraus. Anlass ist F-4: Beim Wechsel von `{a}` nach `{b}` hätte der Entzug von a mit der Erweiterung
  gewartet. Die Regel steht bisher allein hier und im Register.
- **Beobachtungs-Register:** neu `BEO-ALL/ersatzfassung-nicht-gegen-die-zusage-geprueft` (F-4).
- **Folge:** Bau und Abnahme von `PRV-CT-89` liegen in slice-658.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert allein Dokumente.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist bei der Closure gesichtet.
Eine passende Beobachtung gab es nicht; `BEO-ALL/ersatzfassung-nicht-gegen-die-zusage-geprueft` ist neu.

Alle berührten Sub-Areas GF.
