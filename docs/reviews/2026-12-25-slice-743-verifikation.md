# Verifikations-Report: slice-743 — Freigabeschlüssel der Installation übernehmen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** [slice-743][s743], Zweig `slice-743`, Stand `dfeda61f0`, darin `main` bis `a46e56769`.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Kennungen sind verlinkt, Targets
> stehen als `make <target>`.

**Eingangs-Kontext:**

- Plan §1 bis §8, [Review vom 2026-12-25](2026-12-25-slice-743-review.md), Pläne von [slice-712][s712] und
  [slice-782][s782]
- [SPEC-336][sp336], [SPEC-352][sp352], [SPEC-354][sp354], [SPEC-446][sp446], [SPEC-128][sp128]
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

**Nicht gefahren:** `make gates`, `make test`, JDK 25, Integration, E2E. Die Fälle an PostgreSQL sind gelesen, ihr
Ergebnis stammt aus der Ergebnisdatei des Laufs.

---

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | MEDIUM | Die Satztabelle gibt an [slice-712][s712] ab, dass Aktivierungen in der Installation nach einer gescheiterten Übernahme `RULE_PACKAGE_NOT_APPROVED` ergeben ([SPEC-336][sp336] Nr. 5). Dessen Plan nennt weder [SPEC-336][sp336] noch die Sperre noch diesen Slice als Voraussetzung | Plan von [slice-712][s712], „Berührte Spec-Stellen“, §3, §4 |
| V-2 | LOW | Kein Fall belegt für die Installation, dass eine **ungültige** Liste die Sperre nach einem Fehlschlag nicht aufhebt. Der Code ist richtig; die Mutation M1 bleibt grün. Den Mandanten deckt `TenantAllowlistTest` | `TenantAllowlistInstallationTest.kt` |
| V-3 | LOW | Kein Fall hält den Text der Ausnahme. Mit `keyId`, Principal oder ganzer Liste im Text bleiben alle Fälle grün (M7, M10). Der Code wirft allein den Fehlercode | `TenantAllowlist.kt`, `apply` und `adopt` |

**Zu V-1.** Ohne den Satz im Folgeplan kann die Installation Pakete aktivieren, obwohl die letzte Übernahme, etwa ein
Entzug, gescheitert ist. Heute gibt es dort keinen Weg zu aktivieren, der Code dieses Slice ist also nicht betroffen.
Nachzutragen sind in [slice-712][s712]: [SPEC-336][sp336] Nr. 4 und Nr. 5, je eine Zelle für die Sperre nach einem
Fehlschlag und für eine Aktivierung während einer Übernahme (Gegenstück zu I13), und [slice-743][s743] als
Startbedingung. Das passt zur Beobachtung `BEO-ALL/benannt-statt-gebaut-ohne-traeger`, die der Plan in §8 nennt.

**Zu V-2.** Dieselbe Lücke hatte die Verifikation von [slice-782][s782] beim Mandanten. Eine Zeile in I7 genügt: nach
dem Fehlschlag eine ungültige Liste übergeben, `canActivate` bleibt falsch.

**Zu V-3.** [SPEC-336][sp336] verlangt das Schweigen ausdrücklich nur für `changedBy` im Log, und das ist belegt. Eine
Zusicherung `message == code.name` in I5 und I7 schließt die Lücke.

## Kritikalität

- **Übernahme, Stand und Sperre: sicherheitskritisch.** Die Liste entscheidet, wessen Unterschrift gilt. Ein
  vermischter Stand gäbe einem Mandanten Freigeber der Installation; eine fehlende Sperre ließe entzogene Schlüssel
  weiter gelten.
- **Ereignis und Kette: sicherheitskritisch.** Sie belegen, wer die Freigeber der Installation geändert hat.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Übernahme | erfüllt | Code; I1 bis I8, I11; M8, M9 und M11 rot; fünf E2E-Fälle grün auf `5787223cd` |
| Stand und Sperre | erfüllt | M2 bis M6 rot; am Rand V-2 |
| Nachweis am Kern | erfüllt, E2E auf dem Endstand offen | `AllowlistKernelContractTest` fährt den ganzen Katalog, ohne Mutation grün |
| Satztabelle, jede Zelle rot | erfüllt bis auf V-1 | Zelle oder Ausnahme je Satz; die Proben im Plan nennen Fall und Stand |
| `@spec` und Matrix | erfüllt | in der Kopie neu erzeugt: 0 Befunde, Matrix unverändert |
| `make stempel-check` | erfüllt | Skript selbst gefahren, Exit 0, keine ungültige Einheit |
| Alle E2E-Targets auf dem Stand für `main` | offen | siehe „Läufe an der Closure“ |
| `make gates` | erfüllt auf `dfeda61f0` | Nachweis stimmt mit Commit und Baum überein |
| Review | erfüllt | ohne Befund auf `f2b95a72a`; danach im Code eine Testzeile und der Merge |
| Closure-Notiz, Register, Ausgänge der zwei Risiken | offen | §6 und §7 |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

**Integrations-Stempel nach dem Merge: gültig.** `stempel.sh check` rechnet die Eingänge auf `dfeda61f0` nach und nennt
keine Einheit. Der Merge ändert `blf-policy`, `process-proof` und Doku; seit `5787223cd` ändert sich kein Stempel einer
Integrationseinheit. `make integration-test` muss für diesen Stand nicht erneut laufen.

## Eigene Mutationen

Umschaltbar in einer Wegwerfkopie von `dfeda61f0`, JDK 21. M1 bis M12 gegen `TenantAllowlist*` und
`AllowlistKernelContractTest` (60 Fälle), A1 bis A6 gegen die Unit-Fälle von `blf-persistence-postgresql` (417 Fälle);
ohne Mutation alle grün. Proben des Plans und des Reviews sind nicht wiederholt.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| M1 | Ungültige Liste hebt die Sperre der Installation auf | **grün — V-2** |
| M2 | Sperre nur nach erschöpften Konflikten, nicht nach anderem Fehlschlag | rot |
| M3 | Sperre nicht nach erschöpften Konflikten | rot |
| M4 | Fehlschlag in der Installation sperrt auch Mandanten | rot |
| M5 | Fehlschlag eines Mandanten sperrt auch die Installation | rot |
| M6 | Früherer Stand der Installation liefert den geltenden | rot |
| M7 | `keyId` und Principal im Text zu `ALLOWLIST_INVALID` | **grün — V-3** |
| M8 | `keyId` im Log nach einem Fehlschlag | rot |
| M9 | `keyId` im Log nach einer ungültigen Liste | rot |
| M10 | Ganze Liste im Text zu `PERSISTENCE_UNAVAILABLE` | **grün — V-3** |
| M11 | `installationId` fehlt allein im Ereignis der Abweisung | rot |
| M12 | `ordered` ohne Wirkung für die Installation | grün; Wirkung erst mit der Aktivierung, V-1 |
| A1 | Speicher prüft nicht, ob Tabelle und Geltungsraum zusammenpassen | rot |
| A2 | Speicher nimmt nicht deklarierte Installationstabellen an | rot |
| A3 | Sperrschlüssel ohne Tabelle | rot |
| A4 | Sperrschlüssel ohne Mandanten | rot |
| A5 | Kette nimmt ein Ereignis mit fremdem `tenantId` an | rot |
| A6 | Kette nimmt ein Ereignis mit fremder `installationId` an | grün auf der Unit-Stufe |

18 Mutationen, 13 rot. A6 betrifft Bestand außerhalb des Diffs und ist kein Befund an diesem Slice. `TenantAllowlist`
und Kette erhalten in beiden Kompositionen dieselbe Kennung. Ob ein Integrationsfall A6 fängt, ist nicht geprüft.

## Sätze der Festlegung

| Satz | Urteil |
|---|---|
| [SPEC-336][sp336] Nr. 1: Kennung vor der Liste; Fehlercodes; `REJECTED` mit geltender `version` | erfüllt |
| Nr. 1, [SPEC-128][sp128]: `actor`; genau ein `WARN` mit `scope`, ohne den Wert | erfüllt |
| Nr. 2: Vergleich, Zählung ab 0, leere Übergabe | erfüllt |
| Nr. 3: eine Transaktion, Compare-and-Set, `id` gleich der Kennung | erfüllt |
| Nr. 4: Stand je Aufruf gelesen, Schlüsselhistorie | Lesen erfüllt; Prüfung einer Unterschrift in [slice-712][s712] |
| Nr. 5: Stand bleibt, `PERSISTENCE_UNAVAILABLE`, Sperre | erfüllt bis zur Sperre; deren Wirkung siehe V-1 |
| [SPEC-446][sp446] Nr. 3 a) und Nr. 5: Tabelle ohne Mandant | erfüllt; A1 und A2 rot |
| [SPEC-352][sp352] Nr. 1 und Nr. 6: Kette der Installation | erfüllt |
| [SPEC-354][sp354]: Form der Kennung | erfüllt; eine Form für Übernahme und Freigabenachweis |

## Plan gegen Code

Jede geänderte Datei steht in §3 oder gehört zu Plan und Review, und jede Zeile aus §3 hat ihren Diff.
`make umzugsbilanz` auf dem Stand: 0 Befunde, kein Testfall entfallen. Die Anwenderdoku nennt Stand, Sperre und
`scope=installation` wie der Code.

## Läufe an der Closure

1. `main` mit [slice-805][s805] einmischen.
2. `make gates`; nennt `make stempel-check` eine Integrationseinheit, davor `make integration-test`.
3. `make e2e-embedded` und `make keycloak-e2e-embedded` je einmal, nacheinander, auf dem Stand für `main`. Der Lauf von
   `e2e-embedded` auf `5787223cd` genügt nicht: Danach änderten sich `blf-policy` und ein Fall dieses Slice. Ein Lauf
   von `keycloak-e2e-embedded` ist nicht belegt.
4. §7 nennt je Target Exit und Commit.

V-2 und V-3 kosten am wenigsten vor Schritt 2, weil die Stempel dort ohnehin neu geprüft werden.

## Verdikt

**Frei:** ja. Kein Befund am gebauten Code. V-1 ist vor dem Übergang nach `done/` im Plan von [slice-712][s712]
nachzutragen; V-2 und V-3 blockieren nicht. Dieser Report ist ein Lauf-Beleg.

[s743]: ../plan/planning/in-progress/slice-743-freigabeschluessel-der-installation-uebernehmen.md
[s712]: ../plan/planning/open/slice-712-berechtigungsmodell-der-installation-bauen.md
[s782]: ../plan/planning/done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md
[s805]: ../plan/planning/in-progress/slice-805-weitere-beispiele-und-schaubilder-in-der-anleitung-zur-komposition.md
[sp128]: ../../spec/specification.md#spec-128--logfelder
[sp336]: ../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel
[sp352]: ../../spec/specification.md#spec-352--audit-der-installation
[sp354]: ../../spec/specification.md#3-defaults-und-konstanten
[sp446]: ../../spec/specification.md#spec-446--datensätze-und-recordstore
