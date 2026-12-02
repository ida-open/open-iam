# Slice slice-110: Kanonische Base64-Form im Freigabenachweis

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`.

**Welle:** ohne Welle — es gibt keine Closure-Bedingung, die von der DoD verschieden ist.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

**Berührte Spec-Stellen:** `SPEC-463` Nr. 6 c) · `SPEC-041` e), g) (2) · `SPEC-185` (Schlüssel der Allowlist) ·
`SPEC-336` Nr. 1 (Form der Einträge; die Übernahme bleibt ausgeschlossen)

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-110`)

**Autor:** Planner. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** `SPEC-463` Nr. 6 c) legt `signature` und `publicKey` der Allowlist als Base64 mit Auffüllzeichen
(RFC 4648 Abschnitt 4) fest. `PackageApprovals.decode` in `blf-catalog` ruft `Base64.getDecoder().decode`: Es nimmt
einen Wert ohne Auffüllzeichen und jede nicht kanonische Kodierung desselben Werts an (etwa gesetzte Restbits im
letzten Zeichen). Eine so kodierte, weiter gültige Unterschrift gilt dann als neue Unterschrift und wird festgehalten
(`SPEC-041` g) (2)); wer `rulepackage.submit` hat, bestimmt so ohne Schlüssel, welche gültige Unterschrift einer Rolle
„die zuletzt entgegengenommene“ ist, und blockiert damit höchstens eine Aktivierung, ohne sie zu umgehen. Der Slice
verlangt die kanonische Form: Ein Wert gilt nur, wenn Dekodieren und erneutes Kodieren mit Auffüllzeichen ihn
unverändert ergeben; sonst ist es eine ungültige Unterschrift und endet als `RULE_PACKAGE_INTEGRITY_FAILED`
(`SPEC-041` e)), an der Stelle, an der der Code heute einen unlesbaren Wert abweist (`verify`: Unterschrift und
Schlüssel gelten als ungültige Unterschrift). Er ändert weder die Reihenfolge der Prüfungen noch die Berechtigung vor
dem Inhalt (`SPEC-041` g) (4)).

Der Code handelt anders als die Spezifikation — kein Fehlen ohne Wirkung —, deshalb ein Slice mit Kennung. Löst R-35
von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf. Befund: Review von `slice-066`
INFO-6 ([Report](../../../reviews/2026-12-02-slice-066.md)); `slice-066` §6 und §7.

**Verifikation und Nachschau von `slice-066` haben die Abweichung nicht gesehen:** Sie gilt dort nicht als
verifiziert; `slice-066` trug sie als „weiter offen“ bei `wave-004-kern`, dessen Zeile in der Roadmap sie nicht führt.
Dieser Slice ist ihr Träger.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Vergleich der Unterschriften als Zeichenkette (`matches`), insbesondere die in `s` gespiegelte ECDSA-Unterschrift —
  `wave-004-kern`, deren Zeile den Regelkatalog führt (INFO-6); eine gespiegelte Unterschrift ist kanonisch kodiert
  und trifft diese Prüfung nicht.
- `signedAt` in der Zukunft — `wave-004-kern`, dieselbe Begründung; es ist keine Frage der Kodierung.
- Prüfung der Allowlist bei ihrer Übernahme (`ALLOWLIST_INVALID`, `SPEC-336` Nr. 4) — `wave-004-kern`; hier gilt eine
  Allowlist, die die Komposition übergibt, und ein nicht kanonischer `publicKey` wirkt erst bei der Prüfung einer
  Unterschrift.
- Last der Prüfung beim Laden eines Standes — `slice-049` (`BEO-ALL/last-der-pruefung-beim-laden-ungemessen`); die
  zusätzliche Prüfung ist ein Vergleich von Bytes.

## 2. Definition of Done

- [x] **(1)** `PackageApprovals.decode` verlangt die kanonische Form: Base64 mit Auffüllzeichen, dessen Dekodierung
      erneut kodiert den Wert ergibt; sonst `RULE_PACKAGE_INTEGRITY_FAILED` über den bestehenden Weg von `verify`.
      Fälle je Eingang (Unterschrift des Erstellers, des Freigebenden, `publicKey` eines Allowlist-Eintrags) und je
      Abweichung (Auffüllzeichen fehlen, Restbits im letzten Zeichen), dazu der Fall mit kanonischem Wert, der
      angenommen wird; bei der Entgegennahme, der Aktivierung und beim Laden. Jeder Fall wird rot unter der Mutation
      „Auffüllzeichen und Kanonik nicht prüfen“ (`decode` wie heute).
- [x] **(2)** Spec-Stellen: Zeigt ein Fall eine Lücke in `SPEC-463` Nr. 6 c), `SPEC-041` e) oder `SPEC-185` (etwa den
      Code für einen nicht kanonischen `publicKey`), wird sie in der Closure-Notiz benannt und einem Träger in `open/`
      übergeben; die Spezifikation ändert dieser Slice nicht.
- [x] **(3)** R-35 in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist aufgelöst und in
      der Geschichte vermerkt.
- [x] `make gates` grün; `make durchstich` und `make durchstich-ganzer-weg` grün, wenn Schlüssel oder Nachweise der
      Referenzanwendung ihre Kodierung ändern
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- [x] Review durchgeführt, Report unter `docs/reviews/` (`.harness/skills/reviewer.md`), kein Self-Review.
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben; keine Beobachtung angefallen ist ebenfalls eine
      Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-catalog` · `PackageApprovals.kt` (`decode`, benutzt in `verify` und `publicKey`) | update | kanonische Form verlangen, Fehler auf dem Weg der ungültigen Unterschrift |
| `blf-catalog` · `FreigabenachweisTest.kt`, `CatalogFixture.kt` | update | Fälle je Eingang und Abweichung; die Fixture liefert die abweichenden Formen (`Kodierung`) |

**Ist-Stand der Lösung.** `PackageApprovals.decode` dekodiert mit `Base64.getDecoder()` und kodiert die Bytes mit
`Base64.getEncoder()` (Auffüllzeichen) erneut; weicht das Ergebnis vom Wert ab, wirft es `IllegalArgumentException`.
`verify` fängt sie wie bisher und weist mit `RULE_PACKAGE_INTEGRITY_FAILED` ab (Unterschrift, `publicKey` und der
Schlüsselvergleich laufen über dasselbe `decode`). Entgegennahme, Aktivierung und Laden rufen `verify`; Reihenfolge der
Prüfungen und Berechtigung vor dem Inhalt bleiben. `FreigabenachweisTest` führt je Eingang (Unterschrift des
Erstellers und des Freigebenden, `publicKey` Ed25519 und ECDSA, bei Aktivierung und Laden jeder Schlüssel der
Allowlist) und je Abweichung (Auffüllzeichen fehlen, Restbits im letzten Zeichen) einen Fall; ein Fall, dessen Abweisung
ausbleibt, steht mit Namen in einer Liste, die der Test am Ende prüft. Dazu der kanonische Wert über alle drei Wege und
die erneute Übergabe einer festgehaltenen Unterschrift in anderer Kodierung (nichts wird zusätzlich festgehalten).

**Geprüft, nicht geändert:** `Freigabe.kt` und `messung/Freigeber.kt` der Referenzanwendung erzeugen Unterschriften und
Schlüssel mit `Base64.getEncoder()` (Auffüllzeichen) und geben sie unverändert weiter; kein Wert dort ist nicht
kanonisch.

## 4. Trigger

**Start** (`next` → `in-progress`): frei. `slice-062` ändert `RulePackageCatalog.kt`, dieser Slice
`PackageApprovals.kt`; sie teilen keine Datei.

**Rückführungen:**

- `in-progress` → `open`: `SPEC-463` Nr. 6 c) lässt offen, welcher Code für einen nicht kanonischen `publicKey` der
  Allowlist gilt, und der Architect entscheidet anders als die Lesart „unlesbarer Schlüssel gilt als ungültige
  Unterschrift“.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Code der Abweisung eines nicht kanonischen Werts steht in der Spezifikation nur für die Unterschrift
  (`SPEC-041` e): „ungültige Unterschrift“); für `publicKey` der Allowlist trägt ihn die Lesart des Codes
  (`verify`) — **Ausgang:** bestätigt, die Lesart bleibt (Verifikation, Zeile zu §6); siehe §7.
- Nachweise oder Schlüssel der Referenzanwendung und der Messung tragen heute Werte ohne Auffüllzeichen und fallen
  nach der Änderung durch — **Ausgang:** entfallen: die Annahme war falsch, siehe §7.

## 7. Closure-Notiz

- **Was hat funktioniert:** `PackageApprovals.decode` verlangt die kanonische Form; jeder der sieben Fälle (je Eingang
  und Stelle, je Abweichung) wird unter den Mutationen M1 bis M3 der Verifikation rot (je 7 von 30, JDK 21 und 25), der
  kanonische Wert bleibt grün. `make gates` und die drei Durchstich-Targets enden auf `ecbfec7` mit Exit 0. Review
  (w3) und Verifikation (w1) liefen auf anderen Maschinen als der Bau (w2).
- **Was ging anders als geplant:** Nichts am Code. Die Verifikation fand V-1 (die Übernahme der Allowlist hat nur
  Wellen-Träger) und V-2 (§6 ohne Ausgang); V-3 (Doku) ist mit der Closure nachgezogen.
- **Berichte:** [Review](../../../reviews/2026-12-02-slice-110.md) (0 HIGH, 0 MEDIUM, 0 LOW, 4 INFO),
  [Verifikation](../../../reviews/2026-12-02-slice-110-verifikation.md) (0 HIGH, 0 MEDIUM, 2 LOW, 3 INFO).
- **Benannte Spec-Lücke (DoD (2)):** Die Lücke zum nicht kanonischen `publicKey` der Allowlist ist durch den
  Spec-Commit `4822eb6` an `SPEC-336` Nr. 1 (`ALLOWLIST_INVALID` bei Übernahme) geschlossen. Der Code trägt die
  Übernahme nicht (kein `AllowlistPort`-Pfad, kein `ALLOWLIST_INVALID`); gebaut ist die Hälfte, die wirkt: Ein nicht
  kanonischer `publicKey` fällt bei der Prüfung einer Unterschrift als `RULE_PACKAGE_INTEGRITY_FAILED` durch
  (fail-closed). Träger der Übernahme ist die Zeile `wave-004-kern` der Roadmap, die sie seit `0abfcc3` nennt
  (Verifikation V-1); der Pflichtfall an `SEC-36` liegt beim Architect. Ein Slice in `open/` entsteht hier nicht: Die
  Welle schneidet ihn bei ihrer Eröffnung.
- **Doku (Verifikation V-3):** Zeile zur Kodierung des `publicKey` in `docs/user/autorisierung-einrichten.md`, zu
  `signature` in `docs/user/regelpakete.md`. Offen mit Ausgang: Die KDoc von `AllowlistEntry.publicKey` (`blf-api`
  `Rules.kt`) und `SignatureApproval.signature` sagt „Base64“ ohne „kanonisch, mit Auffüllzeichen“; ändern darf sie
  nur ein Implementer, kein Muss dieses Slice, ohne Träger (INFO, kein Fehlverhalten). Ausgang: weiter offen, Träger
  der Slice, der `Rules.kt` das nächste Mal anfasst.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Legt die
  Spezifikation eine Kodierung fest, prüft der Code die kanonische Form (Dekodieren, erneut Kodieren, Vergleich) und
  hat je Abweichung, die der Decoder annimmt (Auffüllzeichen fehlen, Restbits), einen eigenen Fall; Formen, die der
  Decoder selbst abweist, brauchen keinen (Review INFO-2). Eine Mutation „Prüfung entfernt“ je Abweichung statt einer
  für alle zeigt, dass beide Formen einzeln gefangen sind (M2, M3). Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-110.md`, kein Zähler gesetzt:
  - `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (R-35, Kodierung einer Unterschrift)
  - `BEO-ALL/tragende-stelle-ohne-fall` (die Prüfung der Form hatte keinen Fall; die Klasse ist verkörpert)
- **Folge-Slices:** Keiner. Die Übernahme der Allowlist, der Vergleich der Unterschriften als Zeichenkette (gespiegelte
  ECDSA-Unterschrift) und `signedAt` in der Zukunft tragen `wave-004-kern`.
- **Carveouts:** R-35 in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist aufgelöst und in
  der Geschichte vermerkt.
- **Validation:** nicht nötig. Der Slice schärft die Prüfung der Kodierung eines Freigabenachweises; ein
  End-Nutzer-Wert, gegen den sich das Richtige prüfen ließe, entsteht erst mit der Übernahme der Allowlist
  (`wave-004-kern`).
- **Risiken aus §6:** beide mit Ausgang. (1) Code für den nicht kanonischen `publicKey`: bestätigt, die Lesart bleibt;
  sie deckt sich mit `SPEC-041` e) und bleibt Tiefenverteidigung, wenn die Übernahme gebaut ist. (2) Werte ohne
  Auffüllzeichen in Referenzanwendung und Messung: entfallen, die Annahme war falsch (`Freigabe.kt` kodiert mit
  `Base64.getEncoder()`, `Freigeber.kt` kodiert nichts, kein `withoutPadding` im Produktcode; die Durchstiche sind
  grün). Die ECDSA-Unterschrift ohne eigenen Fall (Review INFO-3, Verifikation V-2/V-5) ist kein Risiko dieses Slice:
  dieselbe Zeile von `decode`, bei Länge 0 modulo 3 keine abweichende Form; die gespiegelte ECDSA-Unterschrift ist
  kanonisch kodiert und weiter offen bei `wave-004-kern`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` — dieselbe
Klasse wie F-2 von `slice-066`, hier an der Kodierung einer Unterschrift; `BEO-ALL/tragende-stelle-ohne-fall` — die
Prüfung der Form hatte keinen Fall.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
