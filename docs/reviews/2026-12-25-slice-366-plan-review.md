# Review-Report: slice-366 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-366 (Principal-Quellen im Modellausdruck lesen), Commit `e13b88804`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-382 Nr. 1 bis 3 und Nr. 6, SPEC-384 Nr. 2 d), Nr. 4 und Nr. 8, SPEC-385 Nr. 3, SPEC-386 Nr. 4 a),
  SPEC-460 Nr. 3 b) und d), `SEC-47`
- [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md); wave-004-kern, Strang `blf-policy` und `blf-model`
- Pläne zu slice-308, slice-391, slice-712, slice-762; Zweige slice-280, slice-296, slice-434, slice-742
- Code: `RulePackage.kt`, `ModelExpressionTypes.kt`, `ModelEvaluation.kt`, `ModelCaseReader.kt`,
  `MutationModelComparison.kt`, `TenantModelPolicy.kt`, `DefaultAuthorizationStep.kt`, `SystemAccess.kt`
- Tests: `CollectionDateExpressionsTest`, `ModelPackageReadTest`, `ModelDecisionTest`, `ModelCaseReadTest`,
  `ChangeKindGuardTest`, `SecurityTest`; Anwenderdokumentation `autorisierung-einrichten.md`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation; Aussagen dazu folgen aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Kern ist gebaut. Seit slice-308 (Commit `43a88e2c2`) nimmt der Parser bei `principal` und `call` Namen mit Großbuchstaben an; Typprüfung und Auswertung lesen alle vier Quellen. Fälle zu Parser und Annahme gibt es. Der Plan beschreibt den Fehler als offen, führt den Parser als ersten Liefer-Punkt und warnt vor einer Änderung an `IDENTIFIER`, die niemand mehr braucht. Offen sind allein Fälle zur Entscheidung und zwei Kommentare, die das Gegenteil sagen. | SPEC-460 Nr. 3 b) und d) | Plan §1, §2 erster Punkt, §3, §6; `RulePackage.kt` · `attributeName`; `ModelEvaluation.kt` · `read` | ja — `make test` | Plan beschreibt Gebautes als offen |
| F-2 | MEDIUM | Der dritte Liefer-Punkt ist hier nicht baubar. `checkCandidate` weist den Geltungsraum der Installation mit `ScopeViolation` ab, und `decideInstallation` antwortet fest mit `DENY`. Das Modell der Installation baut slice-712; dessen Zelle K5 prüft die Abweisung von `principal.systemRoles` schon. | SPEC-384 Nr. 8 | Plan §1 und §2, dritter Punkt; `TenantModelPolicy.kt` · `checkCandidate` | ja — Suche im Hauptquelltext | Erwartung ohne Gegenstand |
| F-3 | MEDIUM | Matrix und Satztabelle fehlen. Ohne sie bleiben die Fälle ungeprüft, an denen die Quellen sicherheitsrelevant sind: `principalType` ist ohne `call` unbekannt, auch wenn der Principal einen Typ trägt; ein Verbot über `systemRoles` trifft in der Frage eines Prozesses zu; der Name `security-officer` in `call.permissions` verleiht nichts. Die Proben P77, P80 und P81 stehen nur noch im Archiv. | wave-004-kern §4; SPEC-385 Nr. 3; SPEC-382 Nr. 3; `SEC-47` | Plan §2 und §3 | nein — Review | Matrix fehlt |
| F-4 | LOW | Die Anwenderdokumentation widerspricht dem Code. Sie sagt, das Modell weise Namen mit Großbuchstaben, `in`, `size`, `isEmpty`, `distinct`, `dateAdd`, `dateDiff` und Literale für `DATE`, `ENUM` und Listen ab. Alles davon nimmt es seit slice-308 an. | SPEC-460 Nr. 3 d) und Nr. 4 | `autorisierung-einrichten.md`, „Felder eines Datensatzes“ und „Bedingung“ | ja — `ModelExpressionTypesTest`, `ModelExpressionValuesTest` | Doku widerspricht dem Code |

## Wortlaut

**F-1, §1 Ziel und den Absatz „Abweichung“ samt „Bündelung“ ersetzen:**

> **Ziel:** Fälle belegen, dass eine Bedingung des Modells `principal.principalId`, `principal.principalType` und
> `principal.systemRoles` nach `SPEC-460` Nr. 3 b) und `SPEC-385` Nr. 3 liest: in der Entscheidung, im Prüffall und
> im Vergleich eigener Vorteile. Die Anwenderdokumentation nennt die Quellen und die zulässigen Ausdrücke.
>
> **Ist, geprüft am 2026-12-25:** slice-308 hat Parser, Typprüfung und Auswertung gebaut. `principal.issuer` ist in der
> Entscheidung belegt, die Annahme aller vier Quellen in `ModelPackageReadTest`. Der Hauptcode bleibt; ein roter Fall
> ist eine Planänderung.

Den Absatz „Gleichlauf mit dem Änderungsvergleich“ ersetzen:

> **Änderungsvergleich:** `principal.*` ist dort offen (`SPEC-386` Nr. 4 a)). `MutationModelComparison` behandelt jeden
> Namen dieser Quelle gleich; Zelle P8 belegt es für `systemRoles`.

**F-2, §1 „Ausdrücklich NICHT“ ergänzen; Liefer-Punkt „Installation“ und den Satz zur Installation im Ziel streichen:**

> - Das Modell der Installation und die Abweisung von `principal.systemRoles` darin (`SPEC-384` Nr. 8) — slice-712,
>   Zelle K5: Bis dahin gibt es keinen Weg, ein solches Modell zu prüfen.

**F-1 bis F-4, §2, die drei Liefer-Punkte ersetzen:**

> - [ ] Entscheidung und Prüffall: Jede Zelle aus §3 hat ihren Fall und wird unter ihrer Mutation rot.
> - [ ] Kommentare: Die Grenzen in `ModelDecisionTest` und an „Principal ohne Eintrag hat keine Identitaet“ in
>       `ModelCaseReadTest` sagen nicht mehr, der Parser nehme die Quellen nicht an.
> - [ ] Anwenderdokumentation: `autorisierung-einrichten.md` nennt Quellen, Funktionen und Literale, wie das Modell sie
>       annimmt.

**F-3, §3, Dateitabelle ersetzen und Matrix einfügen:**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-policy/src/test/` (`ModelDecisionTest`, `ModelCaseReadTest`, `ChangeKindGuardTest`, `DecisionFixture`) | update | Zellen P1 bis P8; `DecisionFixture.subject` nimmt Systemrollen und den Typ des Principals entgegen |
| `blf/testing/blf-testing/src/test/` | neu | Zelle P9: Autorisierungsschritt mit ausgelieferter Policy und `SystemRoleProvider` |
| `docs/user/autorisierung-einrichten.md` | update | F-4 |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix und Stempel aus den Läufen |

| Zelle | Lage | Erwartung | Stufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `eq(principal.principalId, …)` mit eigener und fremder Kennung, als Erlaubnis und als Verbot neben einer Erlaubnis | Erlaubnis `ALLOW` bzw. `DENY`; Verbot `DENY` bzw. `ALLOW` | Unit | `principalId` liest `issuer` |
| P2 | `eq(principal.principalType, "USER")`, mit `call`: gleicher und anderer Typ; als Erlaubnis und als Verbot | wie P1 | Unit | `principalType` liest `principalId` |
| P3 | wie P2, Principal mit Typ `USER`, aber ohne `call`; dazu `exists(principal.principalType)` | Bedingung unbekannt: Erlaubnis `DENY`, Verbot `DENY` | Unit | Bindung von `principalType` an `call` entfällt |
| P4 | mit `call`, aber ohne Typ am Principal | `eq` unbekannt: Erlaubnis `DENY`, Verbot `DENY`; `exists` falsch | Unit | fehlender Typ als leerer Text |
| P5 | `containsItem(principal.systemRoles, "security-officer")`, mit der Systemrolle und ohne; als Erlaubnis und als Verbot | mit: `ALLOW`, Verbot `DENY`; ohne: `DENY`, Verbot `ALLOW` | Unit | `systemRoles` immer leer |
| P6 | ohne Systemrolle; `security-officer` steht in `call.permissions` und als Berechtigungsname einer Katalogrolle | `DENY` | Unit | `systemRoles` liest `call.permissions` |
| P7 | Frage eines Prozesses, Erlaubnis für ihn, dazu ein Verbot ohne `process` über je eine der drei Quellen | `DENY` | Unit | fehlender Principal gilt als leerer Wert |
| P8 | eigene Änderung schafft den Weg zu einer Erlaubnis mit P5 als Bedingung; dasselbe als Verbot | Erlaubnis `OWN_ADVANTAGE_REJECTED`; Verbot zulässig | Unit | `principal.*` im Vergleich nicht offen |
| P9 | Autorisierungsschritt, aktives Modell mit der Erlaubnis aus P5; der Provider teilt die Rolle zu und entzieht sie vor der nächsten Entscheidung; eine Aktion, die nicht vorbehalten ist | erst `ALLOW`, dann `ACCESS_DENIED` | Unit | Systemrollen über die Entscheidung hinaus gehalten; Rollen nicht an den Port gegeben |
| P10 | Prüffälle über `checkCandidate` zu P1, P2, P3 und P5; dazu ein Principal, den `principals` nicht führt | Ergebnis je Fall gleich der Entscheidung; ohne Eintrag keine Systemrolle | Unit | `systemRoles` des Falls nicht übernommen |

Die Menge der Systemrollen ist geschlossen und führt allein `security-officer` (`SPEC-382` Nr. 3). Einen Principal mit
mehreren gibt es nicht; unbekannte und doppelte Einträge im Prüffall weisen `ModelCaseReadTest` und
`ModelCaseSetsTest` schon ab.

| Satz | Zellen |
|---|---|
| `SPEC-460` Nr. 3 b) | P1, P2, P5; `principal.issuer`: Bestand |
| `SPEC-460` Nr. 3 d) | Bestand: `CollectionDateExpressionsTest`, `ModelPackageReadTest` |
| `SPEC-385` Nr. 3 | P3, P7 |
| `SPEC-385` Nr. 4 | P4 |
| `SPEC-382` Nr. 3 und Nr. 6 | P5, P6, P9; Ausfall des Providers: Bestand in `SecurityTest` |
| `SPEC-384` Nr. 4 c) | P10 |
| `SPEC-386` Nr. 4 a) | P8 |
| `SPEC-384` Nr. 8 | Ausnahme: slice-712, K5 |

**F-4, `autorisierung-einrichten.md`:** Unter „Felder eines Datensatzes“ den Absatz „Grenzen“ ersetzen:

> **Grenzen:** Einen Weg (`path`) an einer Regel über Datensätze weist das Modell an seinem ersten Schritt ab; `links`
> eines Datensatzes entscheiden daher nichts.

Unter „Bedingung“ die Sätze von „Ein `ENUM` vergleicht sich nur …“ bis „… und Listen.“ ersetzen:

> Ein `ENUM` vergleicht sich mit demselben Attribut oder mit einer Konstante seiner Werteliste. Für Listen gibt es `in`,
> `containsItem`, `size`, `isEmpty` und `distinct`, für Datumswerte `dateAdd` und `dateDiff`. Literale gibt es für jeden
> Typ, auch `DATE`, `ENUM` und Listen. Über den Handelnden liest eine Bedingung `principal.issuer`,
> `principal.principalId`, `principal.principalType` und `principal.systemRoles`, über den Aufruf `call.time` und
> `call.permissions`. Eine `principalId` ist nur zusammen mit ihrem `issuer` eindeutig: Vergleichen Sie beide.
> `principal.systemRoles` nennt allein, was Ihr `SystemRoleProvider` zuteilt.

**F-1, §4 Start und §6 ersetzen:**

> **Start:** slice-391, slice-377 und slice-308 liegen in `done/`. Der Slice ändert keinen Hauptcode und darf neben
> slice-296, slice-280 und slice-434 laufen. Nach dem Zusammenführen fahren die Test-Einheiten mit ungültigem Stempel
> neu.

> **Risiko:** Ein Fall wird rot, weil die Auswertung abweicht. Dann braucht der Slice Hauptcode in `blf-policy`; er
> wartet auf jeden Slice, der dort ändert. **Ausgang:** bei Closure.

## Antworten zu den Fragen des Auftrags

- **Schon gebaut:** Parser, Typprüfung, Auswertung, Lesen der `systemRoles` im Prüffall, offene Quellen im Vergleich.
- **Kann jemand seine Rollen setzen?** Nein. Zur Laufzeit kommen `systemRoles` allein vom `SystemRoleProvider`, den der
  Betreiber bindet. Der Schritt fragt ihn je Entscheidung; ein Ausfall ist `POLICY_UNAVAILABLE`. Sicherheitskontext,
  Katalogrolle und Modell gehen nicht ein. P6 und P9 belegen das.
- **Eigene Vorteile und Rechtezähler:** kein Bedarf. Systemrollen ändert keine Handlung im Framework, also erhöht auch
  keine den Zähler; im Vergleich sind sie offen, und eine Erlaubnis darüber gilt als möglich.
- **Ungültige Zeichen in Aussteller oder Kennung:** kein Gegenstand dieses Slice. Die Regel gilt vor der Policy am
  Sicherheitskontext, gebaut wird sie in slice-748; das Modell sieht einen solchen Principal dann nicht.
- **slice-296:** ändert in `RulePackage.kt` und `RuleChecker.kt` allein die Prozessschritte. Der neue 366 berührt beide
  Dateien nicht; er lässt sich daneben bauen.
- **slice-434, slice-742, slice-280:** keine gemeinsamen Quelldateien; gemeinsam sind nur Stempel.
- **slice-762:** ändert `ModelEvaluation.kt`; er folgt nach slice-434 und bekommt mit den Fällen hier zusätzliche
  Absicherung. Keine Reihenfolge nötig.
- **slice-736:** ändert den Beginn eines Prozesses, nicht die Quellen der Bedingung; keine Berührung.
- **Größe:** klein, allein Tests und eine Seite der Anwenderdokumentation.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Regel mit `process` und `principal.*` | wird bei der Übergabe abgewiesen; `condition` liest dort allein `resource.*` |
| Verbot über `principal.*` ohne Principal | die Quelle gilt als fehlend, das Verbot trifft zu |
| Anschluss von slice-712 | bleibt; es braucht `principalId` und `principalType`, die gebaut sind |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Plan beschreibt Gebautes als offen (1) · Erwartung ohne Gegenstand (1) · Matrix fehlt (1) ·
Doku widerspricht dem Code (1)

## Verdikt

**In dieser Fassung nicht baubar.** Mit dem Wortlaut zu F-1 bis F-3 sofort baubar, auch neben slice-296; eine
Entscheidung des Architects ist nicht nötig.

**Übergabe:** Planner arbeitet den Wortlaut ein. Der Titel lautet danach besser „Principal-Quellen im Modellausdruck
belegen“.
