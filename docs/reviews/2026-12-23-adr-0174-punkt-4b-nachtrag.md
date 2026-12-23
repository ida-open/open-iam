# Review-Report: ADR-0174 Punkt 4b, Nachtrag (neue Fassung statt Ablösung) — 2026-12-23

**Review-Art:** Design — Nachtrag zum
[Review von ADR-0174](2026-12-23-adr-0174-externe-fachdomaenen-review.md).

**Gegenstand:** Punkt 4b in [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md)
(`d66ad7293`) gegen Nr. 8 in [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) (`b2abd8167`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** SPEC-675 Nr. 5 bis 7, SPEC-677 Nr. 2, 3 und 6, SPEC-678 Nr. 1 und 2, SPEC-682;
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i) und j). Die Abläufe
sind aus dem Text hergeleitet, keiner ist ausgeführt.

---

## Ergebnis

**Ja, die neue Fassung trägt auch für die geänderte Konfiguration und ersetzt dort die Ablösung.** Sie braucht vier
Ergänzungen, siehe Wortlaut. Das berichtigt mein erstes Review: Dort stand, ein einfacherer sicherer Weg sei nicht
gefunden und ein zweiter vorgelegter Stand wäre ein neuer Zustand mit denselben Prüfungen. Diesen Zustand führt
[ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) ohnehin ein, und gegenüber der Ablösung entfallen neue
Kennung, neue Zuordnung des Betreibers und Übersetzung der Bedarfe.

Voraussetzung ist die Annahme von [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md). Lehnt der Operator
sie ab, bleibt für 4b die Ablösung. Die Reihenfolge der Vorlage ist deshalb: erst 0175, dann 4b.

## Prüfung je Frage

| Frage | Ergebnis |
|---|---|
| Nachweise je Konfiguration | Tragen, wenn die Freigabe den Nachweis für den neuen Wert und `PTC-CT-08` für das Paar verlangt. Ohne `PTC-CT-08` könnte die neue Schreibweise ein eigenes Objekt nicht finden. |
| `lateEffectBound` des alten Aufrufs | Trägt. Der Aufrufkontext hält den alten Wert und dessen Grenze fest, die Schreibsperre bleibt bei der Freigabe bestehen. F-8 des ersten Reviews gilt weiter: Die Grenze kommt aus dem Nachweis, nicht aus dem Deskriptor. |
| Laufender Aufruf bei der Freigabe | Trägt, sogar besser als die Ablösung. Der Aufruf endet unter der alten Session, der nächste beginnt mit der neuen. `BINDING_IN_USE` wegen eines Auftrags in `IN_PROGRESS` entfällt. |
| Rückwechsel | Eine weitere Fassung mit dem früheren Wert. Der Nachweis für das Paar gilt in beide Richtungen, weil `PTC-CT-08` verlangt, dass eine Änderung der einen die andere zeigt. |
| Restore | Es gilt der Wert der Sicherung, wie bei der Ablösung. Die Pflicht, alte Fassungen und Nachweise vorzuhalten, bleibt. |
| Mehrere Instanzen | Der Wert kommt je Aufruf aus der Bindung, nicht aus der Instanz; zwei Werte wirken nicht nebeneinander. **Lücke:** Hat eine Instanz den Nachweis für den freigegebenen Wert noch nicht, endet ein Entzug bei ihr mit `CAPABILITY_MISSING` in `QUARANTINED`, obwohl eine andere ihn ausführen könnte. Das gilt für beide Wege. |
| Falsche Abwesenheit | Die Ablösung behandelt `ABSENT` bis zum ersten Treffer als mehrdeutig. Die Fassung braucht dieselbe Regel. |
| Neue Version des Connectors mit neuem Konfigurationsformat | Die Bindung ist dann `BLOCKED`. Auch die erneute Vorlage muss den Wert ändern dürfen, sonst bleibt nur die Ablösung. |

## Wortlaut

**SPEC-675 Nr. 5 a),** in der Aufzählung dessen, was eine neue Fassung ändern darf: nach `confirmationMaxAge` auch
`configurationDigest`. Der Satz des Entwurfs, der einen anderen Wert bei erneuter Vorlage abweist, entfällt. Hinzu
kommt:

> Auch die erneute Vorlage einer Bindung, die nicht `ACTIVE` ist, darf `configurationDigest` ändern.

**SPEC-675 Nr. 5 b):**

> Die Freigabe verlangt den Nachweis nach SPEC-678 Nr. 2 für genau den vorgelegten `configurationDigest`. Weicht dieser
> vom zuletzt freigegebenen ab, auch von einem leeren, verlangt sie außerdem den bestandenen Fall `PTC-CT-08` für
> Umsetzung und Wert beider Stände. Fehlt eines, ist sie `CAPABILITY_MISSING`, und die geltende Fassung läuft weiter.
> Nach einer solchen Freigabe gilt `ABSENT` für jede Ressource der Bindung wie nach einer Ablösung (Nr. 7 c)) als
> mehrdeutig, bis ein Lesen unter dem neuen Wert sie gezeigt hat, mit den dort genannten Ausnahmen.

**SPEC-675 Nr. 7** bleibt unverändert: `configurationDigest` gehört nicht zu dem, wofür eine Ablösung nötig ist. Eine
Nachfolgerin darf einen anderen Wert tragen; dann gilt `PTC-CT-08` für beide Werte.

**SPEC-677 Nr. 2 a) 4.,** Ergänzung:

> Hat die Instanz für den freigegebenen `configurationDigest` keinen Nachweis, ist das ein lokaler Befund mit
> `CAPABILITY_MISSING`: kein Aufruf, kein verbrauchter Versuch, `RETRYABLE`, nie `QUARANTINED`. Audit und Meldung folgen
> der Regel für eine fehlende Umsetzung.

**SPEC-677 Nr. 3:** unverändert nach dem Entwurf zu 4b, mit F-8 des ersten Reviews.

**Entscheidungstext:** „Wir wählen einen Prüfwert der Konfiguration als Teil der freigegebenen Bindung; eine andere
Konfiguration ist eine neue Fassung derselben Bindung.“ In der Tabelle der Alternativen wird die Ablösung zur
verworfenen Option: „neue Kennung, neue Zuordnung des Betreibers, `BINDING_IN_USE` während jedes laufenden Auftrags“.

**`PRV-CT-105`,** geändert:

> Neue Fassung mit anderem Wert: Bis zur Freigabe laufen Entzug und Erweiterung mit dem alten, danach trägt jede Session
> den neuen; `bindingId`, `accessId` und Eigentum bleiben. Freigabe während eines gesendeten Aufrufs gelingt, der
> nächste Aufruf trägt den neuen Wert. `ABSENT` nach der Freigabe erfüllt keinen Entzug und legt nichts an, bis ein
> `FOUND` vorliegt. Zwei Instanzen, eine ohne Nachweis für den neuen Wert: Übernimmt sie den Entzug zuerst, geht er nach
> `RETRYABLE`, und die andere führt ihn aus. Version des Connectors und Wert zugleich geändert: erneute Vorlage der
> gesperrten Bindung gelingt.

Rote Mutationen dazu: „Freigabe ohne `PTC-CT-08` für das Paar“, „`ABSENT` zählt sofort nach der Freigabe“, „fehlender
Nachweis einer Instanz führt nach `QUARANTINED`“. Die Mutation „Die Vorlage der Nachfolgerin sperrt die Vorgängerin“
heißt nun „Die Vorlage der neuen Fassung sperrt die geltende“.

## Verdikt

4b bleibt nicht vorlagereif, bis dieser Weg und F-7 und F-8 des ersten Reviews eingearbeitet sind. Danach genügt ein
Gegenlesen. An den übrigen Punkten ändert sich nichts.
