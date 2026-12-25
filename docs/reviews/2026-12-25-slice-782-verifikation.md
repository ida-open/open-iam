# Verifikations-Report: slice-782 — Handelnden und Zeichen der Freigeberschlüssel prüfen — 2026-12-25

**Review-Art:** Verifikation — Stand gegen DoD, Plan, Spezifikation und Entscheidungen
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** `slice-782`, Zweig `slice-782`, Code-Stand `7ebdf12cd`; `6213d31b4` legt allein das Review ab.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-782` §1 bis §8, Code-Review vom 2026-12-25, Zelle P9 von `slice-602`, Plan von `slice-743`
- SPEC-336 Nr. 1 bis Nr. 5, SPEC-382 Nr. 4, SPEC-128, SPEC-542 Anm. 10 Nr. 6 und Nr. 7, `SEC-36`
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- `harness/conventions.md` §Kritikalität von DoD-Punkten

**Nicht gefahren:** `make gates`, `make test`, JDK 25, Integrationseinheiten, E2E-Targets.

---

## Befunde

| ID | Kategorie | Befund | Pfad |
|---|---|---|---|
| V-1 | HIGH | Ein E2E-Fall verlangt das alte Verhalten und muss auf diesem Stand rot werden. Er übergibt eine gültige Liste mit einem Surrogat in `changedBy` und erwartet `PERSISTENCE_UNAVAILABLE`, kein neues Ereignis und eine gesperrte Aktivierung. Nach SPEC-336 Nr. 1 und dem gebauten Code wird die Liste übernommen, mit `system/allowlist` als `actor`. Plan, Implementer und Review nennen den Fall nicht | `TenantAllowlistPostgresTest.kt` · `ungueltiger Auditwert wird zur Persistenzabweisung und der bisherige Stand bleibt wirksam` |
| V-2 | LOW | Kein Fall belegt, dass eine **ungültige** Liste die Sperre nach einem Fehlschlag nicht aufhebt (SPEC-336 Nr. 5: „bis eine Übergabe gelingt“). Der Code ist richtig; die Mutation V7 bleibt grün. Die Lücke ist älter als der Slice, doch er vermehrt die Listen, die als `REJECTED` enden | `TenantAllowlist.kt` · `activationBlocked.remove(tenant.tenantId)` |

**Zu V-1.** Aus dem Quelltext abgeleitet, nicht mit einem E2E-Lauf belegt. Den Gegenbeweis führt der Unit-Fall des
Slice: `principalId` mit Surrogat und geänderter Liste ergibt dort `EXECUTED` mit dem Systemakteur. Den gleich
gebauten Fall in `TenantAllowlistCatalogTest` hat der Implementer angepasst, den im Quellsatz `durchstich` nicht.
`make gates` fährt diesen Quellsatz nicht und bleibt deshalb grün. Ohne Korrektur träfe der Fehler erst den nächsten
Slice mit E2E-Auslöser oder die Wellen-Closure. Vorschlag: Der Fall erwartet die Übernahme, `EXECUTED` mit
`system/allowlist` und eine mögliche Aktivierung; Rücknahme und Sperre bei einem Auditfehler hält schon der Fall davor.
Wird er umbenannt oder entfällt er, verlangt `make umzugsbilanz` die Zeile „Fall → Ziel“ im Plan.

**Zu V-2.** Ein kurzer Fall genügt: Übernahme scheitert, danach eine ungültige Liste, `canActivate` bleibt falsch.
Sonst könnte die Instanz nach einer gescheiterten Entfernung wieder mit dem alten Schlüssel aktivieren.

## Kritikalität

- **Handelnder: sicherheitskritisch.** Ein falscher Urheber im Audit verfälscht den Nachweis, wer Freigeber ändert.
- **Zeichen: sicherheitskritisch.** Die Liste entscheidet, wer Regelpakete freigibt; eine teilweise übernommene Liste
  gäbe andere Freigeber als übergeben, eine unnötige Sperre hielte jede Aktivierung auf.

## DoD

| Punkt | Verdikt | Beleg |
|---|---|---|
| Handelnder (Nr. 11) | Verhalten erfüllt, Bestand nicht nachgezogen | Code und Fälle decken die Sätze; V-1 |
| Zeichen (Nr. 12) | erfüllt | V1 bis V6 und V9 rot; V-2 betrifft den Rand der Sperre |
| Satztabelle, jede Zelle rot | erfüllt | Jeder Satz aus SPEC-336 Nr. 1 zu beiden Punkten hat Zelle oder Ausnahme mit Grund |
| `@spec` und Matrix | erfüllt | In der Kopie neu erzeugt: 0 Befunde, Matrix unverändert |
| `make stempel-check` | erfüllt | Skript selbst gefahren, Exit 0, keine ungültige Einheit |
| `make gates` | erfüllt auf `7ebdf12cd` | Nachweis stimmt mit Commit und Baum überein; auf `main` offen, nach V-1 neu |
| Review | erfüllt, ohne V-1 | 0 blockierende Befunde; der E2E-Quellsatz ist dort nicht genannt |
| Closure-Notiz, Register, Ausgang des Risikos | offen | §6 und §7 |
| Drei Paarungen | offen | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Eigene Mutationen

Umschaltbar in einer Wegwerfkopie von `7ebdf12cd`, JDK 21, `TenantAllowlist*` in `blf-catalog`; ohne Mutation 35 Fälle
grün. Die Mutationen des Plans und des Reviews sind nicht wiederholt.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| V1 | Zeichen allein am ersten Eintrag der Liste geprüft | rot |
| V2 | Zeichen am ersten Eintrag nicht geprüft | rot |
| V3 | Schlüssel ohne `principal` gilt als unzulässig | rot in `TenantAllowlistTest` |
| V4 | U+0000 in `issuer` eines Schlüssels zugelassen | rot |
| V5 | Unzulässige Einträge still entfernt, Rest übernommen | rot |
| V6 | `ALLOWLIST_INVALID` ohne Ereignis `REJECTED` | rot |
| V7 | Ungültige Liste hebt die Sperre nach einem Fehlschlag auf | **grün — V-2** |
| V8 | Meldung mit `INFO` statt `WARN` | rot, beide Fälle zum Logeintrag |
| V9 | Abweisung trägt `allowlistChange` | rot |

9 Mutationen, 8 rot. V7 blieb auch gegen alle Fälle von `blf-catalog` und gegen `TenantAllowlistCatalogTest` grün.

## Sätze der Festlegung

| Satz | Urteil |
|---|---|
| SPEC-336 Nr. 1: `actor` bei `EXECUTED` und `REJECTED`; Angabe ohne Principal nicht im Ereignis, Liste bleibt gültig | erfüllt |
| SPEC-336 Nr. 1: genau ein `WARN` je Übergabe mit `operation` und `tenant_id` bzw. `scope`, ohne den Wert | erfüllt; auch vor der Initialisierung und für die Installation |
| SPEC-336 Nr. 1: Zeichen in `keyId` und `principal`; `REJECTED` ohne `allowlistChange`; Stand gilt weiter | erfüllt |
| SPEC-382 Nr. 4: ausgeschlossene Zeichen eines Principals | erfüllt; eine Regel für `of` und Liste, `system` ist kein Zeichen |
| U+0000 in `keyId` und `principalId` zulässig | erfüllt; der Stand liegt als JSON-Text mit maskierten Steuerzeichen, PostgreSQL erhält kein U+0000 |
| `SEC-36`, Mandant | Fälle der Unit-Stufe decken die neuen Eingaben; die Installation baut `slice-743` |

## Plan gegen Diff und Abweichungen

Jede geänderte Datei steht in §3, und jede Zeile aus §3 hat ihren Diff. Der Plan nummeriert keine Abweichungen, und
die Liste des Implementers lag nicht vor. Aus dem Vergleich des Plans mit seiner ersten Fassung ergeben sich sechs:

| Nr. | Abweichung | Im Plan nachvollziehbar |
|---|---|---|
| 1 | Eigene Testdatei `TenantAllowlistInputTest` | ja, mit Grund |
| 2 | Das Audit in `CatalogFixture` weist unzulässige Ereignisse ab | ja, mit Grund |
| 3 | Bestandsfall in `TenantAllowlistCatalogTest` angepasst | ja; das Gegenstück im E2E fehlt (V-1) |
| 4 | Zeichenregel in `ActingPrincipal`, `isIJsonText` öffentlich | ja, mit Grund |
| 5 | Zelle (g) und der Logeintrag der Installation | ja; die Satztabelle ist nachgezogen |
| 6 | `principal` auch im Vertrag, Gegenprobe `system`; `ALW-SC-09` entfällt | ja; den Wegfall von `ALW-SC-09` trägt allein die Zeile in §3 |

## E2E an der Closure

- **Diff, wie er ist:** kein Auslöser nach SPEC-542 Anm. 10 Nr. 7. Er ändert nichts unter `referenzanwendung/`,
  `referenzanwendung-typen/`, am Rahmen oder an den Skripten der Targets.
- **Nach der Korrektur zu V-1:** Auslöser, denn der Fall liegt unter `referenzanwendung/`. Dann laufen
  `make e2e-embedded` und `make keycloak-e2e-embedded` je einmal und nacheinander auf dem Stand, der nach `main` geht;
  §7 nennt je Target Exit und Commit. Die DoD bekommt dafür eine Zeile.

## Nach dem Einmischen von main mit slice-296

Die Probe des Merges ohne Arbeitsbaum ergab gegen `main` keinen Konflikt, gegen `slice-296` allein in der Matrix.

1. Matrix nicht von Hand auflösen, sondern nach `make test` mit `make spec-abdeckung` neu erzeugen.
2. `make gates`: Beide Slices ändern `blf-model` und `blf-testing`. Die Stempel beider Seiten passen nicht zum
   gemeinsamen Stand; alle Einheiten mit diesen Modulen im Klassenpfad fahren neu.
3. `make integration-test` für die Einheiten von Archiv, Persistenz und Keycloak-Connector, soweit
   `make stempel-check` sie nennt; danach die Stempel committen.
4. Danach beide E2E-Targets, auf dem endgültigen Stand.
5. `make gates` auf `main` nach dem Merge.

## Verdikt

**Closure-blockierend:** ja, wegen V-1. Der gebaute Code entspricht der Spezifikation; nachzuziehen ist der E2E-Fall.
V-2 lässt sich im selben Zug mit einem Fall schließen. Dieser Report ist ein Lauf-Beleg.

## Nachtrag — Stand `e24bc286d`

Geprüft sind allein V-1, V-2 und der Diff seit `6213d31b4`. Er ändert keinen Hauptquelltext. Die Abschnitte darüber
gelten für `7ebdf12cd`; dieser Nachtrag ersetzt ihr Verdikt und die Aussage, der Diff enthalte keinen E2E-Auslöser.

| ID | Stand | Beleg |
|---|---|---|
| V-1 | im Quelltext behoben, Lauf offen | Beide Fälle gelesen, Quellsatz `durchstich` übersetzt ohne Fehler |
| V-2 | behoben | Eigene Mutationen W1 und W2 rot, ohne Mutation 36 Fälle grün |

**Umgebauter Fall (V-1):** Er behält Namen und Zusage und braucht kein `changedBy` mehr. Die gespeicherte Version steht
auf 2^53 − 1, die nächste Übernahme trägt eine Version darüber, und `AuditJson.requireAppendable` weist ihr Ereignis
nach dem Schreiben der Liste ab. Daraus folgen `PERSISTENCE_UNAVAILABLE`, Rücknahme und Sperre. Die Übergabe ohne
Änderung hebt die Sperre auf und meldet die unveränderte Version. Das passt zu SPEC-336 Nr. 5.

**Neuer PostgreSQL-Fall (V-1):** Er übergibt ein Surrogat und den Aussteller `system`, liest drei Ereignisse `EXECUTED`
mit `system/allowlist` aus der Kette und aktiviert nach jeder der beiden Übernahmen. Das passt zu SPEC-336 Nr. 1.

**Neuer Unit-Fall (V-2):** Die gescheiterte Übernahme entfernt einen Schlüssel, danach folgen zwei ungültige Listen.

| Nr. | Mutation | Ergebnis |
|---|---|---|
| W1 | Jede ungültige Liste hebt die Sperre auf | rot, allein im neuen Fall |
| W2 | Allein eine Liste mit ausgeschlossenem Zeichen in `keyId` hebt sie auf | rot, allein im neuen Fall |

**Aussteller `system` an PostgreSQL nicht einzeln rot gesehen: genügt.** Ob eine Angabe einen Principal nennt,
entscheidet `ActingPrincipal.of` vor der Transaktion; die Datenhaltung erhält danach in beiden Fällen denselben
Systemakteur. Die Unterscheidung ist damit eine Zusage der Unit-Stufe und dort rot belegt. Auch der PostgreSQL-Fall
hängt an ihr: Ohne die Regel stünde `system/provisioning-worker` im dritten Ereignis, und der Vergleich schlüge fehl.
Das ist gelesen, nicht gefahren.

**Plan und Nachweise:** Beide Dateien, der Satz aus SPEC-336 Nr. 5 mit roter Mutation und die Zeile der DoD zu den
E2E-Targets stehen im Plan. Das Skript von `make stempel-check` endet mit Exit 0, `make umzugsbilanz` ohne Befund. Der
Nachweis von `make gates` im Arbeitsbaum nennt noch `7ebdf12cd`; für `e24bc286d` fehlt er.

**Neues Verdikt:** Kein Befund blockiert die Closure mehr. Vor `done/` bleiben ihre Pflichten: `make gates` auf dem
Stand nach dem Einmischen von `main`, danach `make e2e-embedded` und `make keycloak-e2e-embedded` nacheinander mit
Exit 0 und Commit in §7. Erst `make e2e-embedded` belegt V-1 durch einen Lauf; wird einer der beiden Fälle dort rot, ist
V-1 wieder offen.
