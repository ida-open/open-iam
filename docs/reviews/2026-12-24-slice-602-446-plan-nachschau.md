# Review-Report: slice-602 und slice-446 Nr. 11 — Plan, Nachschau — 2026-12-24

**Review-Art:** Plan — Nachschau der neuen Teile gegen Planreview, Spezifikation, ADR und Code.

**Gegenstand:** `docs/plan/planning`, Diff `e2c197630..6aa017ffe`: `slice-602` (Einarbeitung des Planreviews, Zelle P9)
und `slice-446` (Nr. 11). Beide Pläne sind seither auf `main` unverändert.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- [Planreview zu slice-602](2026-12-24-slice-602-plan-review.md), F-1 bis F-8
- [SPEC-357](../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 2 und Nr. 3,
  [SPEC-336](../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel) Nr. 1 und Nr. 3, SPEC-440 Nr. 6 d),
  SPEC-128, SPEC-455 Nr. 5
- [ADR-0161](../plan/adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md) Nr. 1
- Code: `AdoptOperatorBindings.kt`, `TenantAllowlist.kt`, `MemoryOperatorBindings.kt`, `MemoryAllowlist.kt`,
  `AllowlistScenarios.kt`, `AuditJson.kt`, `FrameworkLog.kt`, `PostgresAuditLog.kt`; Zweig von `slice-280`

**Unabhängigkeit.** Die Befunde des Planreviews und ein Teil der eingearbeiteten Wortlaute stammen von derselben Rolle
im selben Kontext. Geprüft ist hier die Einarbeitung; ein unabhängiges Urteil über die Vorschläge ist das nicht.

**Nicht gefahren.** Dieses Review liest allein; kein Test und kein Gate lief.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | **Falscher Ort für den Test der gemeinsamen Prüfung.** Die Dateitabelle nennt `blf/domain/blf-model/src/test/`. Das Verzeichnis gibt es nicht; die Modelltests liegen im Projekt `:blf-model-tests`. **Szenario:** Wer dem Plan folgt, legt einen neuen Test-Task für `blf-model` an, mit eigenem Stempel und eigener Messdatei, und umgeht die Trennung. | `docs/developer/bauen-und-testen.md`, [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) („ohne Test-Task“) | `slice-602` §3, Dateitabelle | ja — Verzeichnis | Falscher Pfad im Plan |
| F-2 | LOW | **`WARN` hat keine Zelle, wenn die Übergabe vor oder nach der Gültigkeitsprüfung scheitert.** SPEC-357 Nr. 2 und SPEC-336 Nr. 1 verlangen den Eintrag für jede solche Übergabe. P5 prüft den nicht aktiven Mandanten allein ohne `changedBy`, P7 die nicht erfassbare Abweisung ebenso, Nr. 11 keins von beiden. **Szenario:** Der Eintrag steht am Ende von `applyLocked` neben `warnDeclarations`, das nur ohne Ausnahme erreicht wird, und in `reject`. Alle Zellen sind grün, bei `TENANT_SUSPENDED` und `PERSISTENCE_UNAVAILABLE` fehlt er. | SPEC-357 Nr. 2, SPEC-336 Nr. 1 | `slice-602` P5, P7, P9; `slice-446` Nr. 11 | ja — Einheitsfall | Satz ohne Zelle |
| F-3 | LOW | **Weg und Feldwert des Logeintrags sind offen.** P9 verlangt `operation`, nennt aber keinen Wert, und kein Plan sagt, worüber der Eintrag geschrieben wird. Im Code gibt es zwei Wege: `System.Logger` mit Textparametern (`AdoptOperatorBindings.kt`) und `FrameworkLog` in `blf-model` mit benannten Feldern und `scopeFields`. Der Implementer muss raten, und `slice-446` kann anders wählen als `slice-602`. | SPEC-128, SPEC-455 Nr. 5 | `slice-602` §3, Hinweis „Handelnder“; `slice-446` §3 | nein — Lesart am Plan | Offene Bauentscheidung |

## Wortlaut

**Zu F-1**, `slice-602` §3, Zeile der gemeinsamen Prüfung, erste Spalte:

> `blf/domain/blf-model/src/main/`, `blf/testing/blf-model-tests/src/test/`

**Zu F-2**, `slice-602`:

- P5, Klasse, anfügen: „; je ohne `changedBy` und mit leerem `issuer`“. Erwartung, anfügen: „; mit leerem `issuer`
  genau ein `WARN`“. Mutation, anfügen: „; `WARN` erst nach der Prüfung des Mandanten“.
- P7, Klasse, anfügen: „, je ohne `changedBy` und mit leerem `issuer`“. Erwartung, anfügen: „; mit leerem `issuer`
  genau ein `WARN`“. Mutation, anfügen: „; `WARN` allein bei erfasster Abweisung“.
- Satztabelle, Zeile „genau ein Logeintrag `WARN`“, Ausgang: „P1, P5, P7, P9“.

`slice-446`, Nr. 11, Klasse, nach (d) anfügen:

> ; (e) wie (a), der Mandant ist `SUSPENDED`; (f) wie (a), das Ereignis lässt sich nicht erfassen

Erwartung, vor „`actor` ist“ anfügen:

> (e) `TENANT_SUSPENDED`, (f) `PERSISTENCE_UNAVAILABLE`, je ohne Ereignis und mit genau einem `WARN`, wenn die Angabe
> keinen Principal nennt.

**Zu F-3**, `slice-602` §3, an den Hinweis „Handelnder“:

> Den Eintrag schreibt `FrameworkLog` aus `blf-model` ohne `ObservabilityPort` (`SPEC-455` Nr. 5), einmal je Aufruf von
> `apply`, vor der Prüfung des Mandanten und außerhalb der Wiederholung. `operation` ist `applyOperatorBindings`.

`slice-446` §3, unter die Matrix zu Nr. 11:

> Den Eintrag schreibt derselbe Weg wie in `slice-602`; `operation` ist `applyAllowlist`.

Die beiden Werte von `operation` sind ein Vorschlag; die Spezifikation legt keinen fest.

## Stand der Befunde des Planreviews

| Befund | Stand |
|---|---|
| F-1 (HIGH), falscher Fehlercode durch Prüfung vor jeder Wirkung | behoben. Die Prüfung steht jetzt nach `removals` und `store.claims` und vor `store.change` und `notifyRemoval`. Form, Vollständigkeit und Belegung gehen damit vor, der nicht aktive Mandant ebenso. P4 und P5 machen jede falsche Reihenfolge rot. Neue Belegungen rollt die Transaktion zurück (P6) |
| F-2, F-4, F-6, F-7 | behoben in Dateitabelle, Matrix, Satztabelle und Bau-Hinweisen |
| F-3, Identität und Person | behoben: `slice-602` §1 schließt die Auflösung aus, `slice-603` trägt sie mit Liefer-Punkt, Datei und Einheitsfall |
| F-5, Schutz endet nicht | behoben: als Ausnahme mit Träger `slice-603` (`CAU-E2E-21` d)) |
| F-8, `slice-280` | behoben: kein Hindernis, mit Regel für den Konflikt |

## Antworten

**Stimmen P9 und Nr. 11 mit Spezifikation und Code überein?** Ja, bis auf die Lücke aus F-2.

- `AuditJson.kt` weist Surrogate und Nichtzeichen schon ab. Für SPEC-440 Nr. 6 d) genügt der ergänzte Test; Hauptcode
  fehlt dort nicht.
- `PostgresAuditLog.kt` kodiert U+0000 in `principalId`, nicht aber in `issuer`. Die unterschiedliche Regel für beide
  Felder passt dazu.
- `blf-security`, `blf-catalog` und `blf-testing` hängen schon von `blf-model` ab. Die gemeinsame Prüfung braucht keine
  neue Modulkante.
- `TenantAllowlist.kt` weist die Installation mit `PORT_NOT_CONFIGURED` ab. Der Ausschluss in `slice-446` §1 und die
  Bedingung in `wave-004-kern` treffen zu; das Double kennt die Installation, der Vertragsteil von Nr. 11 ist fahrbar.

**Ist `slice-602` klein genug?** Ja. Der Produktcode umfasst eine Prüfung, eine Ausnahme, einen Code und einen
Logeintrag; der Umfang liegt in den Tests. Der Umzug von `BuildNachweisTest.kt` ist als Abspaltung benannt.

**Verträgt er sich mit `slice-280`?** Ja. Dessen neuer Code steht in `Errors.kt` und im Signaturstand an anderer Stelle
als `OPERATOR_BINDING_INVALID`. In `ErrorCodeTest.kt` ist ein Textkonflikt möglich, vor allem an der Summe der Listen;
die Regel in §4 reicht dafür. Kein Plan in `in-progress/` nennt `AdoptOperatorBindings.kt` oder
`OperatorBindingScenarios.kt`.

## Negativbefunde

- Reihenfolge `slice-602` vor `slice-603` und `slice-446`: in beiden Plänen und in `wave-004-kern` gleich.
- P9 (b): Der Weg ohne Änderung schreibt heute kein Ereignis; die Erwartung stimmt.
- P9 (d) und Nr. 11 (d): Beide Klassen wiederholen bei einem Konflikt; der Fall macht einen Eintrag je Versuch rot.
- Vertrag von P9: U in (c) deckt den Fehler des Doubles, das `REJECTED` heute stets dem Systemakteur zuschreibt.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen:** Falscher Pfad im Plan · Satz ohne Zelle · Offene Bauentscheidung. „Satz ohne Zelle“ zum `WARN`
kommt nach dem Review der Spezifikation vom selben Tag wieder. F-2 nennt deshalb jeden Ausgang von `apply`, den P1 und
P9 auslassen: Mandant nicht verfügbar und Persistenz nicht verfügbar.

## Verdikt

**Baubar: ja, beide.** Kein Befund blockiert. `slice-446` startet erst nach `slice-602`. Die drei Wortlaute gehen an den
Planner, am besten vor dem Start von `slice-602`; F-1 und F-3 ersparen dem Implementer eine Rückfrage.
