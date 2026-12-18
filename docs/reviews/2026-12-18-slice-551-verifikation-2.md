# Nachverifikation für Slice 551 vom 2026-12-18

**Review-Art:** Verifikation, Nachschau gegen DoD, Spec und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `982c5cf6b` auf Zweig `slice-551`, Nacharbeit `f77194993..982c5cf6b` (`61b01d653`, `55fa8e06b`,
`1ea139441`, `2c6f3f09f`, `982c5cf6b`) zur Verifikation `2026-12-18-slice-551-verifikation.md` (V-1 bis V-5). Die
Code-Nachschau des Reviewers lag während des Laufs unversioniert im Arbeitsbaum; sie ist weder gelesen noch geprüft.

**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- slice-551 §2 und §3 am Stand `982c5cf6b`: „readState vor dem Token“, Zustandsraum, Satztabelle, Mutationen,
  „Lesung der Betreiber-Doku gegen die Grenze“, „Benannt statt gebaut“.
- [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel); `SPEC-220` Nr. 5, Nr. 9 Satz 1,
  f), g), h); `SPEC-135`; `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md).
- `AGENTS.md` §3.7, §3.8, §4, §6.
- Belege des Implementers: Commit-Texte der Nacharbeit, Gate-Nachweis unter `.harness/state/`, Mutationstabelle §3
  (vier Zeilen „Nachschau“).

## Laufbelege

Selbst gefahren:

- **Gate-Nachweis.** `gates-passed.head` nennt `982c5cf6b`. `tools/harness/working-tree-hash.sh` in einer Wegwerfkopie
  genau dieses Commits ergibt `182fea18…71dd`, gleich `gates-passed.diffsha`. Der Nachweis deckt `982c5cf6b`.
- **`make stempel-check`** ohne Docker (gedeckelt 3 GB) im Arbeitsbaum: Exit 0, „Selbstprobe und Stempel gueltig“,
  47 von 49 Einheiten übernommen, Stichprobe `test-blf-engine-jdk25` und `test-referenzanwendung-jdk21` PASS, alle
  fünf Fixture-Sätze übernommen. Keine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). `stempel.sh integration-hash` für
  `integration-open-iam-connector-keycloak-jdk21` ergibt `d2cf5a96…6f77`, gleich dem Stempel aus `982c5cf6b`.
- **Matrix.** `SPEC-220` Unit 76 → 78: die zwei neuen getaggten Fälle (Verbindungsabbruch, `readState` ohne Text).
- **Mutationen** in einer Wegwerfkopie von `982c5cf6b`, je allein `:open-iam-connector-keycloak:test` (eigene Kopie
  des Gradle-Caches, gedeckelt 6 GB; vorher 13 GB verfügbar, genau ein anderer schwerer Lauf):
  - (A) Menge statt Liste (V-2): Namen aus (3) als Liste gegen `REQUIRED_ROLES.toList()`. Rot genau
    „ein doppelter Name und die Reihenfolge ändern die Menge nicht“ (1 von 162).
  - (B) Verbindungsabbruch (V-3): `HttpTimeoutException` bleibt `RETRYABLE`, jede andere `IOException` beim Lesen
    dauerhaft `OPERATION_REJECTED`. Rot genau „ein Verbindungsabbruch im Selbsttest ist RETRYABLE“ (1 von 162).
  - Beide entsprechen der Tabelle in §3. Die Gegenprobe unverändert trägt der gültige Stempel des Test-Tasks.
- **Nachgerechnet gegen `SPEC-220`:**
  - Abfolge f) „jeder folgt allein, wenn der vorige gefunden hat“: `selfTest` prüft die Kennung des Funds aus (1) mit
    `idSegment` vor (2), die aus (2) vor (3). Ein Fund ohne `id`, mit Zahl, leer, `.` oder `..` endet nach g) bzw. der
    Lesart des Plans mit `INSUFFICIENT_RIGHTS` ohne Folgeaufruf; die Fälle erwarten `TOKEN, clients` bzw.
    `TOKEN, clients, account`. Stimmt.
  - g) Verbindungsabbruch `RETRYABLE`: `transmit` fängt `IOException` beim Lesen als `RETRYABLE`; der Fall bricht auf
    (1), (2) und (3) ab und erwartet je Ort das Ende nach genau diesem Aufruf. Die Testbasis führt die Wiederholung
    des JDK-Clients einmal in `trace`. Stimmt.
  - h) „vor dem Token“: `readState` prüft `externalId == null` und Abgleichswert kein Text nach dem Bau von `Call` und
    vor `selfTest`; der Fall belegt `tokens == 0` und leeres `trace`, mit `externalId` beginnt der Auftrag mit Token und
    (1) bis (3). Die Entscheidung folgt allein aus dem Auftrag; dass ein Abgleichswert ohne Text vor jedem Aufruf endet,
    galt schon für die Suche und steht in §3 als Lesart von h). Stimmt.

## Abgleich je DoD-Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Festlegung (Teil A) | erfüllt (unverändert) | Erste Verifikation; die Nacharbeit berührt `spec/` nicht. |
| Fall und Code (Teil B) | erfüllt, mit V-6 | V-2 und V-3 geschlossen: Satztabelle g) nennt den Verbindungsabbruch mit Zelle, die Mutationstabelle die Mutation zum doppelten Namen; beide hier rot nachgefahren. Die neuen Fälle tragen das Tag ihrer Stelle; neue Zellen für den Abbruch nach unbrauchbarem Fund und `readState` vor dem Token stehen in Zustandsraum und Satztabelle. Der Fall zur Lösch-Grenze hat keine benannte Mutation (V-6). |
| `make gates` grün; Stempel; E2E nach Auslöser | erfüllt | Gate-Nachweis deckt `982c5cf6b`; `make stempel-check` ohne Befund; E2E-Auslöser keiner (unten). |
| Review | Report liegt vor | Code-Review `f444e0df4`; die Nachschau dazu lag beim Lauf unversioniert vor. |
| Doku-Update | erfüllt | V-1 geschlossen: §3 „Lesung der Betreiber-Doku gegen die Grenze“ führt je Aussage zu Attributen, Löschen und Konten von Programmen das Ergebnis; jede Aussage, die der Code nicht hält, nennt in beiden Dokumenten die Grenze („Was der Keycloak-Connector noch nicht führt“, „Grenze des Keycloak-Connectors“, Abbildung, Fehlerbilder). Gegen den Code geprüft: Anlage-Rumpf genau `username`, `enabled`, `attributes` mit allein dem Kennzeichen (Fall in `KeycloakTargetOwnershipTest`), Löschauftrag entzieht allein (neuer Fall). Die DoD verlangt Grenze **oder** Träger; drei Punkte haben keinen Träger (V-7). |
| Closure-Notiz, Register, Risiken, Paarungen | offen bis zur Closure | — |

**Plan gegen Diff `f77194993..982c5cf6b`.** Jede geänderte Datei steht in §3 (Hauptquelltext, Testdateien,
Betreiber-Dokumente, Matrix, `stempel/`); keine Abweichung. Die Code-Änderung aus Review F-1 (Kennung des Funds an der
Antwort) und F-6 (`readState` vor dem Token) steht mit Zelle und Mutation in §3.

**DoD gegen „Ausdrücklich NICHT“ und „Benannt statt gebaut“.** Die Nacharbeit sagt weder `listAccounts`,
`administrativeRights` noch das Löschen zu; die Betreiber-Doku nennt sie als Grenze. Keine DoD-Zeile verspricht, was
dort ausgeschlossen ist.

**E2E-Auslöser (`SPEC-542` Anm. 10 Nr. 7): nein.** `git diff --name-only main...982c5cf6b` nennt keine Datei unter
`referenzanwendung/`, keine des Rahmens (`build-logic/`, Wurzel-Build, `gradle/`, `Makefile`, `*.mk`,
`harness/mk/`) und kein Skript unter `tools/repo/`; `stempel/test-referenzanwendung-*` ist kein Auslöser. **Die Closure
fährt kein E2E-Target** ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)).

## Findings

Output-Schema nach `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-6 | LOW | Der neue Fall „ein Auftrag zum Löschen entzieht allein, der Benutzer bleibt bestehen und aktiv“ steht in keiner Zeile der Mutationstabelle; §3 nennt ihn allein als Beleg der Lesung. | slice-551 DoD „Fall und Code“ („unter einer je Fall benannten Mutation rot“) | Plan §3 · „Mutationen (Implementer, 2026-12-18)“ | nein — Verifikation | Fall ohne benannte Mutation |
| V-7 | LOW | Für Attribute der Abbildung, das Löschen (`SPEC-220` Nr. 5, Nr. 8 e)) und Nr. 8 g) in `apply` nennt §3 „ohne Träger“; in `open/` und `next/` trägt sie kein Slice. Der neue Fall hält das heutige Verhalten beim Löschauftrag fest, das von Nr. 5 abweicht. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang („offen“: Slice in `open/`) | Plan §3 · „Ohne Träger in `open/` oder `next/`“ | nein — Closure | Zusage der Spec ohne Träger |

**Wiederkehrende Klasse.** V-6 ist derselbe Befund wie V-2 der ersten Runde („Fall ohne benannte Mutation“). Verlangt
ist die vollständige Abdeckung der Klasse, keine Einzelkorrektur: Jeder Fall, den slice-551 neu anlegt (Unit und
Integration), steht in einer Zeile der Mutationstabelle mit einer Mutation, unter der er rot war. Der Abgleich der
23 neuen Fallnamen gegen die Tabelle ergibt allein den Lösch-Fall ohne Zeile; die Integration „mit der
Pflichteinrichtung besteht“ deckt die Zeile „Reihenfolge (1) vor (2)“ („I: beide Integrationsfälle“).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| V-1 (Lesung der Klasse, Ergebnis in §3, Doku) | geschlossen |
| V-2 (Mutation zum doppelten Namen) | geschlossen; Mutation (A) rot, genau dieser Fall |
| V-3 (Zelle Verbindungsabbruch) | geschlossen; Mutation (B) rot, genau dieser Fall |
| `selfTest` gegen Nr. 9 f): Abbruch nach unbrauchbarem Fund vor dem nächsten Aufruf | geprüft, ohne Befund |
| `readState` gegen Nr. 9 h): `MAPPING_VIOLATION` ohne Token und ohne Aufruf, mit `externalId` Selbsttest zuerst | geprüft, ohne Befund |
| Testbasis `drop`: Abbruch ohne Antwort, `calls` ohne den Aufruf, `trace` einmal | geprüft, ohne Befund |
| Betreiber-Doku gegen Code (Anlage-Rumpf, Löschen, Service-Accounts, `PRIVILEGE_EXCEEDED`) | geprüft, ohne Widerspruch |
| Stempel (`AGENTS.md` §3.8): Hash der Integrationseinheit nachgerechnet | geprüft, ohne Befund |
| Commits: `slice-551` und die Anforderung, keine `SPEC-`/`ARC-`-Kennung | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Fall ohne benannte Mutation · Zusage der Spec ohne Träger

## Verdikt

**Merge-blockierend:** nein. V-1 bis V-3 sind geschlossen; Code, Fälle, Stempel und Gate-Nachweis tragen
[LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e) und das Negative
„Verwaltungs-Realm“. Keine DoD-Verletzung, die den Merge hält.

**Übergabe an den Planner:**

- V-6 vor der Closure: eine Zeile der Mutationstabelle für den Lösch-Fall mit Lauf (etwa Deaktivieren beim
  Löschauftrag).
- V-7 an der Closure: Träger in `open/` für Attribute, Löschen und Nr. 8 g) in `apply`, oder Ausgang in §6.
- Die Closure fährt kein E2E-Target.
