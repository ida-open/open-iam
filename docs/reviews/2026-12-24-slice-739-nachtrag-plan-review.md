# Review-Report: slice-739 — Nachtrag zur fehlenden Formtabelle der Werte (B16a, B16b) — 2026-12-24

**Review-Art:** Plan — Nachtrag im Slice-Plan gegen Spezifikation und Code.

**Gegenstand:** Plan von `slice-739`, Commit `a1fa7342a`: Zellen B16a und B16b, Satztabelle, Startbedingung, dazu die
Reihenfolge in `wave-004-kern`. Gelesen gegen `main` bei `1559aa23c` und gegen `slice-632` bei `7cba7376c`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-240 Nr. 2 und 3, SPEC-241 Nr. 2 b) bis d), SPEC-441 Nr. 4 d),
  [SPEC-256](../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 9 e) und f)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- Code auf `main`: `PostgresRegisteredObjectStore.kt` · `removeForms`, `PostgresUnitOfWork.kt`, Quellsatz `durchstich`
- `slice-632`: `PostgresValueFormUpgrade.kt`, `Referenzschema.kt`, `value-form-upgrade.sh`, Integrationsfälle, Plan

**Nicht gefahren.** Dieses Review liest allein. Aussagen über rote oder grüne Mutationen sind am Code hergeleitet, nicht
durch einen Lauf belegt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | **B16b ist mit `make value-form-upgrade` in dieser Stufe nicht sinnvoll baubar.** Die Fälle laufen in Gradle; das Target startete darin zweimal Gradle im selben Projekt. Kein Fall des Bestands tut das, andere Upgrades rufen die Funktion in `Referenzschema`. **Fehlerszenario:** Der Implementer lässt den Schritt weg oder baut einen eigenen Weg, und der Fall belegt nicht, was die Zelle sagt. | Skill, Zelle baubar in ihrer Stufe | Plan §3, B16b | ja — Lesart an `StandCauseUpgradePostgresTest.kt` | Zelle nennt nicht baubaren Schritt |
| F-2 | MEDIUM | **Die Mutation ist nur in einer Ausführung rot.** Fängt sie die `SQLException` der fehlenden Tabelle und nennt 0, ist die Transaktion in PostgreSQL schon abgebrochen und `JdbcTransaction` lässt sie nicht mehr abschließen. **Fehlerszenario:** Die Gruppe scheitert weiter, B16a und B16b bleiben grün, und die Mutation gilt als wirkungslos oder der Fall als falsch. Rot wird sie, wenn sie die Tabelle vorher im Katalog abfragt. | Skill, Mutation je Zelle | Plan §3, B16a, B16b | ja — Integrationslauf mit beiden Ausführungen | Mutation ohne Wirkung auf das Orakel |
| F-3 | LOW | **Der Übernahme fehlt in B16b eine Voraussetzung.** Sie bricht ab, solange ein `ObjectChanged.v2` offen ist oder eine Instanz läuft. Legt der Fall seine Objekte über die Komposition an, stehen solche Ereignisse in der Outbox. | SPEC-256 Nr. 9 f) | Plan §3, B16b | ja — E2E-Lauf | Voraussetzung nicht genannt |
| F-4 | LOW | **„Jede Form des Schlüssels“ ist zu weit.** Steht der geltende Wert unter dem vernichteten Schlüssel und hat er eine Form unter einem zweiten, bleibt in `pfv_` eine Zeile mit der `key_id` des zweiten. Ihre `value_form` ist die Form unter dem vernichteten Schlüssel. Das ist richtig, denn `value_form` ist die Form im Objektzustand. Ein Orakel über alle Spalten wäre rot. | SPEC-256 Nr. 9 e), SPEC-241 Nr. 2 b) | Plan §3, B16a, B16b | ja — Lesart an `removeForms` | Erwartung weiter als die Festlegung |
| F-5 | LOW | Der Betreiber sieht in B16b nur `QUARANTINED` mit `PERSISTENCE_UNAVAILABLE`. Kein Punkt des Plans sagt, dass die Anwenderdokumentation die Übernahme als Abhilfe nennt. | SPEC-241 Nr. 2 c) | Plan §2 und §3, `docs/user/pseudonymisierung.md` | ja — Lesart | Abhilfe ohne Anleitung |
| F-6 | INFO | B16a zeigt nicht, dass die Übernahme Formen früherer Versionen eingetragen hat. Ohne Zwischenstand gilt „keine mehr da“ auch, wenn nie eine da war. | Plan §3, B16a | dort | ja — Lesart | Erwartung ohne Zwischenstand |

## Wortlaut für den Plan

**F-1 und F-3**, B16b, Klasse: „derselbe Stand in eigener Datenbank mit dem Lauf `PURGE_KEY_FORMS`; keine Instanz in
`RUNNING`, jedes `ObjectChanged.v2` verarbeitet; danach bei ruhendem Worker die Übernahme aus slice-632 über
`Referenzschema.installValueForms` mit dem DDL des gepinnten Generators, dann `resume`“.

**F-2**, Mutation in B16a und B16b: „`removeForms` fragt vor dem Zugriff den Katalog ab und zählt eine fehlende `pfv_`
als leer“.

**F-4 und F-6**, B16a, Erwartung ab „nach der Übernahme“: „nach der Übernahme führt `pfv_` die Formen des Schlüssels aus
früheren Versionen; die Gruppen bis 0 entfernen jede Zeile mit seiner `key_id` aus `pfm_` und `pfv_`; Zeilen eines
zweiten Schlüssels bleiben, auch wenn ihre `value_form` unter dem vernichteten steht“.

**F-4 und F-5**, B16b, Erwartung: „der Lauf endet nicht `COMPLETED`, nach den Versuchen ist er `QUARANTINED` mit
`reasonCode` `PERSISTENCE_UNAVAILABLE`; nach Übernahme und `resume` `COMPLETED`, und keine Zeile mit der `key_id` des
vernichteten Schlüssels liegt in `pfm_` und `pfv_`“.

**F-5**, DoD-Punkt zu `docs/user/pseudonymisierung.md`, anfügen: „und die Übernahme der Formtabellen als Abhilfe, wenn
ein Lauf ohne `pfv_` in `QUARANTINED` steht“.

**Nach der Einarbeitung**, §3 vor der Matrix: „B16a und B16b kamen danach vom Architect aus slice-632 hinzu; der
[Bericht](2026-12-24-slice-739-nachtrag-plan-review.md) liegt vor.“

## Antworten

- **Sind die Zellen wahr?** Ja, bis auf die Weite in F-4. `removeForms` löscht zuerst aus `pfm_`. Füllt das die Gruppe,
  endet der Aufruf, ohne `pfv_` zu lesen. Die Angabe des Planners stimmt also: Volle Gruppen gelingen ohne `pfv_`.
- **Scheitert die erste nicht volle Gruppe ohne Wirkung?** Ja. Der Zugriff auf die fehlende Tabelle wirft, und
  `PostgresUnitOfWork` rollt die Löschung aus `pfm_` in derselben Transaktion zurück. Das gilt auch bei leerer `pfm_`
  und wenn deren Zeilen genau in volle Gruppen aufgehen: 0 kommt nie zurück. Damit endet der Lauf nach SPEC-241 Nr. 2 d)
  nicht `COMPLETED`. Der Fehler wird `TransactionFailed`, also `PERSISTENCE_UNAVAILABLE`.
- **Räumt der Lauf nach der Übernahme auf?** Ja. Die Übernahme findet das Attribut über die Historie, auch wenn `pfm_`
  schon leer ist, und trägt die Formen früherer Versionen unter ihrer `keyId` ein. `removeForms` entfernt sie danach.
- **Ist B16a baubar?** Ja. Das Schema `formtabellen-vorher`, seine Typen, die Hinwege und die Übernahme liegen mit
  `slice-632` in derselben Integrationseinheit.
- **Ist B16b baubar?** Mit dem Wortlaut oben. `durchstich` sieht die Klassen von `main`; der Generator ist dort schon
  eingebunden, und eigene Datenbanken je Fall gibt es.
- **Wird die Mutation rot?** Mit der Abfrage im Katalog ja: B16a erhält eine Zahl statt des Fehlers, bei leerer `pfm_`
  0; in B16b endet der Lauf `COMPLETED`. Als gefangener Fehler nein (F-2).
- **Passt die Startbedingung?** Ja. Beide Zellen brauchen die Übernahme, und `slice-632` stützt seine Grenze zu
  vernichteten Schlüsseln auf `PURGE_KEY_FORMS`. Einen Kreis gibt es nicht: `slice-632` wartet nicht auf `slice-739`.
  Die Welle nennt dieselbe Reihenfolge. Die Bedingung, dass ein Reviewer beide Zellen gelesen hat, ist mit diesem
  Bericht erfüllt.

## Negativbefunde

- Satztabelle, DoD und Dateitabelle führen beide Zellen; die Kennungen stimmen.
- Kein Widerspruch zu SPEC-240, SPEC-241, SPEC-256 oder zum Lastenheft.
- B16a und B16b überschneiden sich nicht mit B4 und B13a: Dort bestehen beide Tabellen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen:** Zelle nennt nicht baubaren Schritt · Mutation ohne Wirkung auf das Orakel · Voraussetzung nicht
genannt · Erwartung weiter als die Festlegung · Abhilfe ohne Anleitung · Erwartung ohne Zwischenstand

## Verdikt

**Blockiert den Start:** nein, wenn der Wortlaut zu F-1 und F-2 vor dem Bau im Plan steht. Schnitt und Reihenfolge
bleiben.

**Übergabe:** an den Planner. Übernimmt er den Wortlaut, ist keine Nachschau nötig.
