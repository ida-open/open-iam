# Review-Report: slice-556 (Nachschau) — 2026-12-18

**Review-Art:** Code — gezielte Nachschau der Korrekturen zu F-1 bis F-10 des Code-Reviews und V-1 bis V-8 der
Verifikation gegen Plan, [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md),
Spezifikation und Hard Rules; dazu, unabhängig, der Spec-Commit `400755c5a` gegen Lastenheft, ADR und ungeänderte
Stellen und der Merge `75b2d9eab` auf Verluste.

**Gegenstand:** Zweig `slice-556`, Stand `0051c3cfa`: Nachbesserungen `6e29a1159..0051c3cfa` ohne den Merge selbst
(`5119253b1`, `aa7fbf1fb`, `e1df47db8`, `2c37bcf28`, `63bb9596e`, `0051c3cfa`), Spec-Commit `400755c5a`, Merge
`75b2d9eab`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

- slice-556 am Stand `0051c3cfa`: §2 DoD, §3 mit Zellen P3m, P3r, P7n, Fälle je Zelle, drei Blöcke der
  Mutationsproben, Satztabelle, §6
- Code-Review `docs/reviews/2026-12-18-slice-556-code.md` (F-1 bis F-10) und Verifikation
  `docs/reviews/2026-12-18-slice-556-verifikation.md` (V-1 bis V-8, M1 bis M6)
- [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) (Accepted), ganz gelesen
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), alle Absätze und Akzeptanzkriterien
- Spezifikation: `SPEC-385` Nr. 4 und 4 a), `SPEC-386` Nr. 4 a), `SPEC-388` Nr. 1 b) und Nr. 7 a) bis f) mit
  `PDS-CT-05`, `PDS-CT-06`, `SPEC-236` Nr. 1 und 1 a), `SEC-530`, `ARCH-NEG-40`; Sicht `ARC-061`, `ARC-083`
- Bestand, lesend: `ReadableEqualityForms`, `KeysWithinDeadline`, `SystemRolesAtDecision`, `PolicyQuellen`,
  `Basiskomposition`, `BlfModelComposition`, `DefaultAuthorizationStep.authorize`,
  `TenantModelPolicy.decideForAuthorization`, `MutationConditionReader`, `MutationModelComparison` (`Side`,
  `pseudonym`, `pending`), `PseudonymEquality`; Tests `ReadableEqualityFormsTest`, `PolicyQuellenTest`,
  `PseudonymOwnAdvantageTest`
- `git merge-tree --write-tree 6e29a1159 e902eb9a9` gegen den Baum von `75b2d9eab`
- `AGENTS.md` (Hard Rules §3.2, §3.5, §3.7, §3.8; Zeilenlänge nach Reviewer-Skill)

Mutationen sind nicht nachgefahren; sie sind gegen den Code gelesen.

---

## Ausgang je Befund

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | geschlossen | `PolicyQuellen` bündelt die drei Quellen der Basiskomposition im Dekorator; `PolicyQuellenTest` je Quelle mit einer Form unter einem Schlüssel mit `destroyedAt`, dazu ruhende Beziehungen aus der Komposition. Fehlt der Dekorator an einer Quelle oder ist `keys` `null`, wird der Fall der Quelle rot. `BlfModelComposition` steht als benannte Grenze in §6 (keine pseudonymisierten Attribute, Bau braucht die Datenhaltung). Rest INFO N-3 |
| F-2 | geschlossen | „P3v keys ohne Liste ist POLICY_UNAVAILABLE“ über einen Proxy, der `null` liefert; `null` als leere Liste in `KeysWithinDeadline` oder in `load` macht ihn rot |
| F-3 | geschlossen | `eigenen-adapter-schreiben.md`: ohne Eintrag „offen: Eine Erlaubnis bleibt möglich, und ein möglicher Vorteil … wird abgewiesen“, gleich `SPEC-386` Nr. 4 a) |
| F-4 | geschlossen | KDoc beider Klassen nennt den `Error` als unverändert weitergeworfen; gleich `SystemRolesAtDecision` |
| F-5 | geschlossen | `SPEC-388` Nr. 7 b) legt die leere Liste ohne `keys` fest; Code `tenantId ?: return emptyList()`; Fall P3m mit und ohne Provider, Zahl der Aufrufe 0 |
| F-6 | geschlossen | Grenze in §6 |
| F-7 | geschlossen | Grenze in §6 |
| F-8 | geschlossen | Ziel von slice-514 nennt `SPEC-385` Nr. 4 a) und `SEC-530` (a), (d) als Pflichtfälle des Query-Ports |
| F-9 | geschlossen | `SPEC-388` Nr. 7 b) und e): Sicht des Dekorators stets budgetiert; Code ohne `PlainView`; Fall P3r |
| F-10 | geschlossen | `SPEC-388` Nr. 1 b): die leere Liste eines gesetzten Attributs entscheidet keinen Vergleich; neue Unschärfe dazu: N-1 |
| V-1 | geschlossen | P3v je Randform: `k5` `retiredAt`, `k6` `revokedAt`, `k7` `compromisedFrom` lesbar; Schlüsselwechsel mit gemeinsamer Form je früherem Schlüssel, `k2` ohne. M2 macht beide Fälle rot |
| V-2 | geschlossen | wie F-2 |
| V-3 | geschlossen | wie F-1 |
| V-4 | geschlossen | wie F-3 |
| V-5 | geschlossen | Matrix aus `e1df47db8` und `0051c3cfa` nach dem Merge; beide Integrationseinheiten „Einheit PASS“, kein „Eingangshash weicht ab“. `make spec-abdeckung` ist hier nicht gefahren |
| V-6 | geschlossen | ADR-Geschichte mit Zeile `Accepted`, Slice „Bezug“ und DoD „(Accepted)“ |
| V-7 | geschlossen | Dateitabelle ohne `TenantModelPolicyTest` und `PostgresPolicyDataSourceTest` |
| V-8 | geschlossen | Grenzen (1), (2), (8) in §6 mit Träger |

**Begründung zu „entferntes Attribut als offen in `pending`“ (dritter Block der Mutationsproben):** trägt.
`MutationConditionReader` fragt `pseudonyms` an genau zwei Stellen: in `pseudonyms(call, values)`, das `evaluate`
allein ruft, wenn alle Werte `PseudonymizedValue` sind, und in `residual`, das ohne `PseudonymizedValue` sofort
zurückgibt. Nachher liest `Side.attribute` den Wert aus der Sicht der Überlagerung; ein Attribut, das `after` nicht
mehr trägt, ist dort `null`. `pending` wird für einen solchen Wert also nie gefragt, und jede Änderung seines Zweigs
für ein fehlendes `after` bleibt ohne Verhalten. Die Mutation im Leser („P7n entfernter Wert ist fehlend und nicht
offen“) trifft die Stelle, an der ein entfernter Wert tatsächlich ankommt: Vorher ungleich, nachher als Restausdruck
offen, die Erlaubnis wäre möglich und die Änderung abgewiesen; der Fall erwartet `allowed`.

## Prüfung des Spec-Commits `400755c5a`

| Prüfung | Ergebnis |
|---|---|
| `SPEC-388` Nr. 7 b), Sicht ohne Mandant | Richtig. Jeder Schlüssel gehört einem Mandanten (`SPEC-236` Nr. 1), eine Sicht mit `INSTALLATION` führt keine Objekte (d)); die leere Liste ohne `keys` lässt keinen Vergleich gleich werden und lässt auch keinen scheitern. Kein Widerspruch zu [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) j) oder c) |
| `SPEC-388` Nr. 7 b) und e), Restfrist ohne Budget | Richtig. Ohne die Festlegung bekäme `keys` in einer Entscheidung über einer synchronen Quelle die volle Dauer ab dem Aufruf, und die Entscheidung könnte `POLICY_MAX_DURATION` überschreiten ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)). e) „ein Dekorator, der selbst blockierend zugreift, setzt sie auch über einer Sicht ohne sie um“ passt zu „Eine synchrone Sicht ohne blockierende Zugriffe kann `PolicyReadView` direkt umsetzen“. [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 3 („in der Entscheidung mit ihrer Restfrist“) wird präzisiert, nicht geändert |
| `SPEC-388` Nr. 1 b) und `SPEC-386` Nr. 4 a), leere Liste des Nachherbilds | Für stabile Werte richtig und fail-closed: offen macht eine Erlaubnis möglich und ein Verbot unsicher, beides meldet einen Vorteil ([LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h)); unbekannt ließe ihn durch. [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Wirkungsbereich („für sie ist der Wert vorhanden und unbekannt“) betrifft die Policy des Ports, nicht die Prüfung auf eigene Vorteile ([ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 4). Entfernter Wert als fehlend nach `SPEC-385` Nr. 4 passt zu `SPEC-386` Nr. 4 a) („Fehlende … Werte wirken wie in SPEC-385 Nr. 3 und Nr. 4“). Reichweite für rückführbare Werte: N-1 |
| Widerspruch zu [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) | Keiner. Nr. 4 („fehlen sie, nennt es keine, und der Vergleich nachher ist offen“) spricht von stabilen Werten. Die Zeile `Accepted` in der Geschichte ändert keinen Inhalt (`v7.0.0` · `regelwerk/modul-04-adrs.md` §Nachzug ist keine Überschreibung) |
| Ungeänderte Stellen | `PDS-CT-05`, `PDS-CT-06`, `SEC-530` (d), `ARC-061`, `ARC-083` stehen nicht dagegen |
| Decken-Regel | Gewahrt. Keine ADR, kein Slice, keine Welle, kein Commit im Diff von `spec/`, auch nicht in der Historienzeile |
| Zusage ohne Prüfform | Keine. P3m, P3r, P7n mit Fall |

## Merge `75b2d9eab`

Nichts verloren. Der automatische Merge beider Eltern (`git merge-tree --write-tree 6e29a1159 e902eb9a9`) hat allein
in `spec/specification.md` einen Konflikt, in der Historie: drei Zeilen aus slice-556 gegen drei aus slice-555. Der
Baum von `75b2d9eab` unterscheidet sich vom automatischen Ergebnis allein um die drei Konfliktmarken; beide Seiten
stehen, slice-556 zuerst. Die Historie am Stand `0051c3cfa` führt die Zeilen beider Eltern und am Ende die Zeile aus
`400755c5a`. Die Stempel hat `e1df47db8` nach dem Merge aus Läufen neu geschrieben.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Ein gesetzter rückführbarer Wert (`T1`) fehlt in `afterEqualityForms` immer, weil das Feld allein `DETERMINISTIC`-Attribute nennt; nach dem Wortlaut von `SPEC-388` Nr. 1 b) und `SPEC-386` Nr. 4 a) („Fehlen sie dort, ist ein Vergleich nachher … offen“) ist ein Vergleich nachher mit ihm offen. `MutationModelComparison.pending` hält ihn nur bei `D1.` offen und vergleicht `T1` nach der Form (`SPEC-385` Nr. 4 a)). Zwei Umsetzungen nach dem Text verhalten sich verschieden: Die eine weist jede Änderung, die einen `T1`-Wert unter `eq` setzt und vorher nicht sicher erlaubt war, als Vorteil ab, die andere nicht; ein Fall dazu fehlt (das `D1.`-Glied in `pending` ist ohne roten Fall). Keine Schutzwirkung fällt aus; blockiert nach der Regel für Spec-Reviews (seit slice-382) nicht. | `SPEC-388` Nr. 1 b), `SPEC-386` Nr. 4 a); [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Nr. 4 | `spec/specification.md` · „Die leere Liste eines gesetzten Attributs, das in `afterEqualityForms` fehlt, entscheidet keinen“ | ja — Fall mit gesetztem `T1`-Wert unter `eq` im Vergleich vorher und nachher | Reichweite einer Festlegung ohne Einschränkung auf die Art des Werts |
| N-2 | LOW | §3 nennt in P3m und P3r „**Code weicht ab:** … heute“, die Satztabelle „Abweichung, wird gebaut“ und §6 „der Code reicht die Formen der Quelle heute durch und wird … angeglichen“; seit `2c37bcf28` ist das nicht mehr der Stand. Das Risiko in §6 braucht seinen Ausgang bei der Closure. | AGENTS.md §3.7 (Zustandsfelder) | slice-556 §6 · „der Code reicht die Formen der Quelle heute durch“ | nein | Plan nennt Stand, den der Code nicht mehr hat |
| N-3 | INFO | Drei Stellen haben keinen roten Fall, jede fail-closed und keine aus den Listen der Verifikation: (1) das Zurücksetzen der Frist in `Readable.within` (`finally`) und das Minimum mit einer äußeren Frist; `DefaultAuthorizationStep.authorize` fragt mehrere Entscheidungen über dieselbe Sicht, ohne Zurücksetzen bekäme eine spätere eine verkürzte Restfrist für `keys`. (2) Der weitergeworfene `Error` aus `keys`. (3) Die Argumente in `Basiskomposition` an `PolicyQuellen` (`pseudonymKeys`, Verwendung von `comparison` und `preview`); `null` statt Provider endet in `POLICY_UNAVAILABLE`, nie in `ALLOW`. (1) und (2) lagen schon im geprüften Diff des Code-Reviews; P3r macht (1) auch über Quellen ohne Budget wirksam. | `SPEC-388` Nr. 7 b) und e) | `blf/core/blf-security/.../pseudonym/ReadableEqualityForms.kt` · „deadline = previous“ | ja — Mutation, `make test` | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ReadableEqualityForms` gegen `SPEC-388` Nr. 7 b) und e), `ARCH-NEG-11`, `ARCH-NEG-40` a) | geprüft; Lesbarkeit je Randform, `INSTALLATION` leer ohne `keys`, stets budgetiert, Arbeit einmal, `keys` nur über `frist`; Rest N-3 |
| `KeysWithinDeadline` | geprüft, ohne Befund; Frist ≤ 0 ohne Aufruf, keine Liste, Ablauf, Unterbrechung ergeben `null` |
| `ReadableEqualityFormsTest` gegen die Liste der Verifikation (Zweck, `destroyedAt`, nicht genannt, `retiredAt`, `revokedAt`, `compromisedFrom`; Wurf, Ablauf, keine Liste) und P3m, P3r | geprüft, ohne Befund; jede Randform hat einen Fall, der unter ihrer Mutation rot wird, KDoc je Fall gegen die Zusicherungen gelesen |
| `PolicyQuellen`, `PolicyQuellenTest`, `Basiskomposition`, `BlfModelComposition` | geprüft; jede übergebene Quelle mit Fall, `BlfModelComposition` als Grenze in §6; Rest N-3 |
| `PseudonymOwnAdvantageTest` P7n gegen `MutationConditionReader` und `MutationModelComparison` | geprüft, ohne Befund; Orakel aus `SPEC-386` Nr. 4 a) vor dem Code abgeleitet (vorher ungleich, nachher fehlend, unbekannt, `allowed`) |
| Mutationsproben in §3 (zweiter und dritter Block) gegen den Code gelesen | geprüft, ohne Befund; jede genannte Mutation trifft einen Fall, der sie sieht |
| `docs/user/eigenen-adapter-schreiben.md` | geprüft, ohne Befund |
| `docs/developer/spec-abdeckung.md` | geprüft, ohne Befund |
| slice-514 (Ziel) | geprüft, ohne Befund |
| `spec/specification.md` Diff von `400755c5a` | geprüft; N-1 |
| [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md) Diff von `400755c5a` | geprüft, ohne Befund (Formnachzug der Geschichte) |
| Merge `75b2d9eab` | geprüft, ohne Befund |
| slice-556 Plan im Diff | geprüft; N-2 |
| Kommentare im Diff nach AGENTS.md §3.7 | geprüft, ohne Befund |
| Suppression (`@Suppress`, `@SuppressWarnings`) im Diff | geprüft, ohne Befund |
| Zeilenlänge ≤ 120 in neuen und geänderten Zeilen unter `src/main` | geprüft, ohne Befund |
| Stempel im Diff (AGENTS.md §3.8) | geprüft, ohne Befund; allein in den Commits nach Läufen geändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Reichweite einer Festlegung ohne Einschränkung auf die Art des Werts · Plan nennt
Stand, den der Code nicht mehr hat

Die Klasse „Tragende Stelle ohne Fall“ (`BEO-ALL/tragende-stelle-ohne-fall`) ist für den Dekorator vollständig
abgedeckt, wie Code-Review und Verifikation verlangt haben: jede Randform der Lesbarkeit, jede Randform von `keys` und
jede Quelle, die die Basiskomposition übergibt. Die Korrekturen erzeugen keine neue Lücke dieser Klasse über INFO
hinaus.

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-10 und V-1 bis V-8 sind geschlossen; die Begründung zur überlebenden Mutation
im dritten Block trägt. Der Spec-Commit `400755c5a` widerspricht weder Lastenheft noch ADR, hält die Decken-Regel ein,
und jede Zusage hat einen Fall. N-1 ist MEDIUM, blockiert nach der Regel für Spec-Reviews aber nicht: kein Ausfall
einer Schutzwirkung, kein Widerspruch zu Lastenheft oder ADR. Der Merge hat nichts verloren.

**Übergabe:** N-1 an den Architect (Reichweite für `T1`-Werte festlegen) und mit dem Fall an einen Folge-Slice oder
in diesen. N-2 an die Closure §6 und §7. N-3 ohne Aktion. Die Klassen gehen in die Closure §7. Das ist die einzige
Nachschau; danach wird nach diesem Bericht nichts mehr nachgeprüft.
