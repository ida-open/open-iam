# Review-Report: Planreview slice-446 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-446 auf `main` `9d7410635`; Zweige slice-280 `2607c6921`, slice-296
`cdc50b01c`, slice-434 `e24f55d9b`, slice-775 `de35dbae9`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-336, SEC-36, SPEC-087, SPEC-299 Nr. 2 d), SPEC-388 Nr. 1 e) (2), SPEC-440 Nr. 6 i);
[ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md);
slice-558 §3 (F46 bis F48, F70, F72 bis F75), slice-602 (P9), slice-743; `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** von den zwölf Nummern keine. `ActingPrincipal` und `FrameworkLog` in `blf-model` stehen bereit
(slice-602). Kein laufender Zweig ändert eine der betroffenen Testdateien, die Freigeberschlüssel
oder `ContractCases.kt`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan bündelt zwölf Nummern in fünf Modulen. slice-743 braucht allein Nr. 11 und Nr. 12, wartet so aber auch auf die Probe der Testinstanz (Nr. 4) und die neue Signatur von `planned` (Nr. 9). Die beiden Teile teilen keinen Hauptcode. | slice-743 §4 | Plan §1, §4 | ja — Dateitabelle | Schnitt hält Folge-Slice auf |
| F-2 | MEDIUM | Nr. 6 entfernt den einzigen Fall dazu, dass ein teilnehmerpflichtiger Typ nicht gelöscht wird. Die Sperre bleibt aber im Code, bis `removing` gebaut ist. Fällt sie bis dahin versehentlich weg, löscht der Objektport eine Identität ohne die Folgen ihres Moduls, und kein Test wird rot. | SPEC-440 Nr. 6 i); Reviewer-Skill, „Tragende Stelle ohne Fall“ | Plan §1 Nr. 6; `ObjectComponent.kt` · „if (deletion.participantRequired) throw“ | ja — Zeile entfernen, `make test` | Schutz ohne Fall |
| F-3 | MEDIUM | Die Namen der zwei Fälle zu Nr. 3 nennen die Zahl der Lesungen; mit der Festlegung ändern sie sich. Ein umbenannter Fall zählt als weggefallen, und §3 führt keine Tabelle „Fall → Ziel“. | SPEC-544 | `TenantAllowlistCatalogTest.kt` · „liest gleiche Schluesselhistorie einmal“, „werden einzeln gelesen“ | ja — `make umzugsbilanz` | Bilanz fehlt |
| F-4 | LOW | Zu Nr. 9 fehlen in §3 die übrigen Umsetzungen und Aufrufer von `planned`, darunter zwei E2E-Klassen. Sie lösen an der Closure alle E2E-Targets aus; §2 nennt das nicht. | SPEC-542 Anm. 10 Nr. 7 | `AccessReadDurchstichTest.kt`, `AccessSourcesContractDurchstichTest.kt`, `GuardFixture.kt`, `ModelRightsGuardWorld.kt` | ja — Übersetzung | Dateien nicht genannt |
| F-5 | LOW | Zu Nr. 4 nennt §3 nicht, wer die Probe umsetzt: die Aufbauten mit Keycloak und mit dem Broker. `PseudonymKeyContract.kt` ruft dieselbe Einstufung selbst auf und ändert sich mit. §5 spricht von elf Nummern. | SPEC-299 Nr. 2 d) (1) | `PseudonymKeyContract.kt` · „isUnreachable(refusal)“; Plan §5 | nein — Review | Umfang nicht genannt |

## Entscheidung zum Schnitt

**Vor dem Start schneiden.** Ein neuer Slice trägt Nr. 11 und Nr. 12, slice-446 behält Nr. 1 bis 10.

| Teil | neuer Slice „Handelnden und Zeichen der Freigeberschlüssel prüfen“ | slice-446 |
|---|---|---|
| Nummern | 11, 12 | 1 bis 10 |
| Code | `TenantAllowlist.kt`, `ApprovalKeys.kt`, `AuditJson.kt`, `Allowlist.kt` (KDoc), Double, Szenarien, `autorisierung-einrichten.md` | Testkit, `AccessSources.kt`, `ModelRightsChangeGuard`, `RecordPlannedAccess`, Fälle |
| Start | sofort | unabhängig davon, auch daneben: keine gemeinsame Quelldatei |
| Folge | slice-743 | slice-523 (Signatur von `planned`) |

## Wortlaute

### Neuer Slice

**Ziel:**

> Eine Angabe `changedBy`, die keinen handelnden Principal nennt, steht nicht mehr als Handelnder im Audit der
> Freigeberschlüssel, und eine Liste mit Zeichen, die ein Audit-Ereignis nicht führen kann, wird abgewiesen, statt die
> Aktivierungen zu sperren.

**Liefer-Punkte:** „**Handelnder** (Nr. 11)“ und „**Zeichen** (Nr. 12)“.

**Zellen und Satztabelle:** Nr. 11 und Nr. 12 aus slice-446 §3 unverändert, mit ihren Nummern; slice-743 verweist auf
die Zelle Nr. 11. Dazu in der Dateitabelle:

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `ApprovalKeys.kt` in `blf-catalog` | update | Nr. 12: `validAllowlist` prüft die Zeichen von `keyId` und `principal` |
| `TenantAllowlist.kt` in `blf-catalog` | update | Nr. 11: Meldung mit `FrameworkLog` wie in `AdoptOperatorBindings`, einmal je Übergabe vor dem ersten Versuch; keine neue Verdrahtung |

**Start:**

> slice-602 liegt in `done/` (erfüllt). Kein Slice in `in-progress/` ändert `blf-catalog` oder `MemoryAllowlist.kt`
> (Ort: die Pläne in `in-progress/`). Der Nutzer gibt den Bau frei.

**Bindung nach außen:** in `done/`, bevor slice-743 beginnt. slice-743 §1, §3 und §4 sowie `wave-004-kern` nennen
statt slice-446 den neuen Slice.

### slice-446

**§1,** Nr. 11 und Nr. 12, ihre Matrizen, ihre Zeilen in Satz- und Dateitabelle und den Ausschluss zur Installation
streichen. In §2 „Nummer 1 bis 12“ durch „Nummer 1 bis 10“ ersetzen, in §5 „elf Nummern“ durch „zehn Nummern“.

**§1, Nr. 6 (F-2),** letzter Satz:

> Der Fall bleibt, bis der Bau-Slice der Zeile `wave-005-iam` `removing` einführt; so lange hält die Object-Komponente
> die Löschung eines teilnehmerpflichtigen Typs auf. Sein KDoc sagt: „Zwischenstand: Ohne `removing` hält der Objektport
> die Löschung an; die Markierung allein weist nach SPEC-440 Nr. 6 i) keine Löschung ab.“ Der Bau-Slice entfernt Sperre
> und Fall zusammen.

Der Ausschluss zu `MutationParticipant.removing` endet dann mit „hier ändert sich allein das KDoc des Falls“; in §2
entfällt „der Fall zu Nr. 6 entfällt mit Ziel F47 in der Umzugsbilanz“. Die Zeile `wave-005-iam` der Roadmap nennt die
Entfernung von Sperre und Fall.

**§3 (F-3),** neuer Abschnitt:

> ### Fall → Ziel
>
| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `TenantAllowlistCatalogTest` „warmer Paketladeaufruf liest gleiche Schluesselhistorie einmal und jeder Folgeaufruf liest neu“ | `TenantAllowlistCatalogTest` „ein entfernter Schluessel wirkt bei der naechsten Aktivierung, ein aktiver Stand laedt weiter“ | Ziel hält alles |
| `TenantAllowlistCatalogTest` „verschiedene historische Versionen werden einzeln gelesen und fruehe Signaturfehler brechen ab“ | `TenantAllowlistCatalogTest` „verschiedene historische Versionen gelten je fuer ihre Unterschrift“ | Ziel hält alles |

Beide Ziele prüfen weiter, dass eine verfälschte Signaturzeit `RULE_PACKAGE_INTEGRITY_FAILED` ergibt. Rote Mutationen:
Die Aktivierung nutzt den Stand, den ein früherer Aufruf gelesen hat; die zweite Unterschrift wird gegen die Liste der
ersten geprüft.

**§2 (F-4),** neuer Haken:

> - [ ] Nr. 9 ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle
>   E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit.

**§3, Dateitabelle (F-4, F-5):**

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `GuardFixture.kt`, `ModelRightsGuardWorld.kt`, `AccessReadDurchstichTest.kt`, `AccessSourcesContractDurchstichTest.kt` | update | Nr. 9: Umsetzungen und Aufrufer von `planned` mit `at` |
| `PseudonymKeyContract.kt` | update | Nr. 4: nutzt dieselbe Einstufung; ein vom Fall erwarteter Ausfall bleibt erwartet |
| Aufbauten der Vertragsfälle mit Keycloak und mit dem Broker | update | Nr. 4: setzen `ContractEnvironment` um |

Zu Nr. 4 gelten die sechs Fälle und fünf Mutationen aus slice-558 §3, Zeile F72.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Zelle Nr. 11 | geprüft gegen SPEC-336 Nr. 1 und Nr. 3 und P9 aus slice-602, ohne Befund |
| Zelle Nr. 12 | ohne Befund; U+0000 in `keyId` ist speicherbar, die Einträge stehen als kanonisches JSON im Text |
| Nr. 1, 2, 5, 7, 8, 10 | Festlegung und Ist stimmen überein; es ändern sich Tags, KDocs und die genannten Gegenfälle |
| Berührungen | slice-280 ändert den Signaturstand wie Nr. 9; wer später auf `main` geht, schreibt ihn neu. slice-296, slice-434, slice-775 ohne Berührung |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Schnitt hält Folge-Slice auf · Schutz ohne Fall · Bilanz fehlt · Dateien nicht genannt · Umfang
nicht genannt

## Verdikt

**Baubar:** ja, geschnitten. Der neue Slice (Nr. 11 und Nr. 12) kann sofort beginnen, sobald er angelegt ist und der
Nutzer den Bau freigibt; danach ist slice-743 frei. slice-446 mit Nr. 1 bis 10 ist baubar, sobald F-2 und F-3
eingearbeitet sind. Eine Nachschau ist nicht nötig, wenn die Wortlaute unverändert übernommen werden.
