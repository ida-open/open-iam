# Review-Report: Planreview slice-279 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-279 auf `main` `9d7410635`; Zweig slice-280 `2607c6921`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-239, SPEC-484, SPEC-236 Nr. 3, 5, 6 und 8, SPEC-237 Nr. 5, SPEC-240, SPEC-247, SPEC-441 Nr.
6; SEC-24, PSEUDO-E2E-006; slice-168, slice-740; `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** Port `ReidentificationPort` mit Typen, die Szenarien `PSEUDO-E2E-006.1` bis `.24` samt Double, das
Auditereignis, die Aktionen der Policy, `PrincipalIdentity`, Tresor und Siegelbindung. **Nicht gebaut**, auch auf keinem
Zweig: die Umsetzung in `blf-security`, die Tabelle `blf_reidentification_grant` und das Öffnen eines Tresoreintrags.
Die Anwenderdokumentation beschreibt die Rückführung bereits.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan führt allein zwei Zellen (R1, R2) und keine Satztabelle. Vier-Augen-Regel, einmalige Ausgabe, Ablauf, Prüfreihenfolge, Audit und Mandant stehen nur als Prosa in §2 und §3, ohne Klassen und ohne rote Mutation. | SPEC-239 Nr. 1, 3 bis 5; SPEC-484 | Plan §3 | ja — Matrix | Zusagen ohne Fall |
| F-2 | MEDIUM | Die Übergabe des Klartexts erst nach dem Commit hat keine Zelle. Endet der Commit mit unbekanntem Ausgang oder verliert der Aufruf gegen einen parallelen, darf kein Klartext hinaus. | SPEC-239 Nr. 3 d) „genau einmal“ | Plan §3 · „liefere Werte ausschließlich nach erfolgreichem Commit“ | ja — G5, G6 | Zusage ohne Fall |
| F-3 | MEDIUM | Ein widerrufener oder kompromittierter Tresorschlüssel öffnet allein im Lauf `REKEY_VAULT`. Der Plan nennt nur den vernichteten; ein Bau nach Plan gäbe Klartext unter einem gesperrten Schlüssel aus. Welchen Code `execute` dann liefert, sagt die Spezifikation nicht. | SPEC-236 Nr. 3 b) | Plan §2, dritter Punkt | ja — G9 | Schlüsselzustand übersehen |
| F-4 | MEDIUM | Offen ist, was `execute` liefert, wenn das Objekt nach der Freigabe gelöscht ist oder das Attribut keinen Wert mehr trägt. Die Fixture lässt es ausdrücklich offen. | SPEC-239 Nr. 4; `ReidentificationFixture.deleteObject` | `ReidentificationScenarios.kt` · „legt die Fixture nicht fest“ | ja — G10 | Festlegung fehlt |
| F-5 | MEDIUM | Die neue Tabelle fehlt in vorhandenen Datenbanken; Plan und Dateitabelle nennen weder Migrationspaar noch Anleitung noch die DDL-Stände. slice-280 liefert für seine Tabelle beides. | `docs/referenzanwendung/registry-text-upgrade.md` | Plan §3, Dateitabelle | ja — G13 | Bestand ohne Nachrüstung |
| F-6 | LOW | §4 nennt keine Berührung. slice-280 ändert Schemaressource, DDL-Stände und Basiskomposition und ist nicht als Vorgänger genannt. | `AGENTS.md` §6 | Plan §4 | nein — Review | Berührung nicht genannt |
| F-7 | LOW | Die Metrik `blf.reidentification.count` und die Prüfung von `REIDENTIFICATION_GRANT_TTL` am Start fehlen in Plan und Dateitabelle; für SPEC-247 steht allein ein Haken zum Tag. | SPEC-239 Nr. 6, SPEC-236 Nr. 6 | Plan §2, §3 | ja — G11, G12 | Zusage ohne Fall |

## Fragen an den Architect

1. **Zu F-3:** Welchen Code liefert `execute` bei einem Eintrag, dessen `sealKeyId` `revokedAt` oder `compromisedFrom`
   trägt? Empfehlung: `PSEUDONYMIZATION_UNAVAILABLE`, denn nach dem Lauf `REKEY_VAULT` gelingt die Rückführung wieder.
2. **Zu F-4:** Welchen Code liefert `execute`, wenn das Objekt gelöscht ist oder das Attribut keinen Wert trägt?
   Empfehlung: `REIDENTIFICATION_NOT_POSSIBLE` wie beim fehlenden Tresoreintrag, nach allen vorangehenden Prüfungen; die
   Freigabe bleibt unverändert.

Vorschlag für SPEC-239 Nr. 4 b), am Ende:

> Trägt der Schlüssel unter `sealKeyId` `revokedAt` oder `compromisedFrom`, öffnet `execute` den Eintrag nicht (SPEC-236
> Nr. 3 b)) und endet mit `PSEUDONYMIZATION_UNAVAILABLE`. Besteht das Objekt nicht mehr oder trägt es das Attribut nicht
> mehr, ist das `REIDENTIFICATION_NOT_POSSIBLE` wie ein fehlender Tresoreintrag.

## Wortlaute

**§3, Matrix** (A fordert an, B gibt frei, C hat keine Berechtigung; T ist ein `TOKENIZED`-, D ein
`DETERMINISTIC`-Attribut):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| G1 | A fordert an, B gibt frei, A führt aus; mit und ohne eingebundene Identitätsverwaltung; Wert im gemeinsamen Schreibweg gespeichert | Klartext genau einmal in der Antwort; `USED`; je Phase ein Ereignis `REIDENTIFICATION` mit `grantId`, Zweck und Attributkennungen | Unit, E2E | Phase ohne Ereignis; Wert im Ereignis |
| G2 | `request` und `execute` ohne Berechtigung; ohne Leserecht auf eines von zwei Attributen; `decide` ohne Berechtigung; `read` durch C | je `ACCESS_DENIED`, Ereignis mit `REJECTED` bei `request`, `decide` und `execute`; keine Freigabe bzw. Zustand unverändert; Provider und Tresor nicht gerufen | Unit | Leserecht nur am ersten Attribut geprüft; Tresor vor der Berechtigung gerufen |
| G3 | `APPROVE` durch A; mit Identitätsverwaltung durch einen zweiten Principal derselben Person, ohne Zuordnung und mit nicht aktiver Person; `REJECT` durch A | `REIDENTIFICATION_DENIED`; ebenso; `IDENTITY_CONTEXT_MISSING`; `ACCESS_DENIED`; `REJECT` gelingt | Unit; zweiter Principal derselben Person auch E2E | allein `principalId` verglichen; Person nicht verglichen; Regel auch bei `REJECT` |
| G4 | Uhr kurz vor `expiresAt`, genau darauf und danach, je bei `REQUESTED` und `APPROVED`, für `read`, `decide` und `execute`; danach Uhr zurückgestellt; Aufruf ohne Berechtigung nach Ablauf | davor gültig; ab `expiresAt` `EXPIRED` gespeichert, `REIDENTIFICATION_GRANT_INVALID`; bleibt nach dem Zurückstellen; ohne Berechtigung `ACCESS_DENIED`, Zustand unverändert | Unit | `<=` statt `<`; Ablauf mit der Abweisung zurückgerollt; Frist vor der Berechtigung geprüft |
| G5 | zwei gleichzeitige `execute` derselben Freigabe | genau einer liefert Klartext, der andere `REIDENTIFICATION_GRANT_INVALID`; ein Ereignis mit `EXECUTED` | Integration oder E2E | `USED` ohne Vergleich mit `APPROVED` gesetzt |
| G6 | Commit von `execute` endet a) mit unbekanntem Ausgang, b) scheitert am Audit | `PERSISTENCE_UNAVAILABLE`, kein Klartext; b) Freigabe bleibt `APPROVED` | Unit | Antwort vor dem Commit gebildet und geliefert |
| G7 | `execute` durch B; unbekannte `grantId`; `grantId` eines anderen Mandanten; `REQUESTED`, `REJECTED`, `USED` | die ersten drei `ACCESS_DENIED`, nicht unterscheidbar; die übrigen `REIDENTIFICATION_GRANT_INVALID` | Unit | Zustand vor dem Anfordernden geprüft; Mandant nicht verglichen |
| G8 | `request` und `decide` mit derselben `commandId`: gleicher Inhalt, anderer Inhalt, unzulässige Form; `execute` danach | dieselbe `grantId` bzw. kein zweiter Übergang; `COMMAND_ID_CONFLICT`; `SCHEMA_VALIDATION_FAILED` vor der Berechtigung; im Command-Ledger steht kein Klartext | Unit | zweite Freigabe; Antwort von `execute` aufgezeichnet |
| G9 | `sealKeyId` ist a) ruhend (`retiredAt`), b) widerrufen, c) kompromittiert, d) vernichtet; e) Tresoreintrag fehlt; f) `request` für D und für T zusammen mit D | a) Klartext; b) und c) `PSEUDONYMIZATION_UNAVAILABLE`, `open` nicht gerufen; d) und e) `REIDENTIFICATION_NOT_POSSIBLE`; f) `REIDENTIFICATION_NOT_POSSIBLE`, keine Freigabe; b) bis e) Freigabe bleibt `APPROVED` | Unit | Schlüsselzustand nicht geprüft; ruhender Schlüssel abgewiesen |
| G10 | nach der Freigabe a) Objekt gelöscht, b) Attribut geleert, c) Attribut mit neuem Wert | a) und b) `REIDENTIFICATION_NOT_POSSIBLE`, Freigabe `APPROVED`; c) der heutige Wert | Unit | Ausnahme ohne Code; früherer Wert geliefert |
| G11 | `REIDENTIFICATION_GRANT_TTL` 59 s, 1 min, 24 h, 24 h und 1 s; ohne Angabe | Ränder außerhalb `PSEUDONYMIZATION_CONFIGURATION_INVALID` am Start; sonst übernommen; 1 h | Unit | Grenze nicht geprüft |
| G12 | je eine erfolgreiche und eine abgewiesene Ausführung mit Beobachtungs-Adapter | `blf.reidentification.count` mit `purpose`, ohne Kennungen; kein Log und kein Trace mit Klartext | Unit | Kennung am Zähler; Wert im Log |
| G13 | Bestand ohne `blf_reidentification_grant`: Migrationspaar, danach ein ganzer Ablauf; Löschen des Mandanten | Ablauf gelingt; die Zeilen des Mandanten sind danach entfernt, die eines anderen nicht | Integration | Paar fehlt; Tabelle im Löschlauf ausgelassen |

R1 und R2 bleiben unverändert.

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-239` Nr. 1; `SPEC-484` Nr. 1: Berechtigungen, Leserecht je Attribut | G2 |
| `SPEC-239` Nr. 2 und Nr. 7: Pfad des Auftrags, Lauf | Ausnahme: slice-664; slice-740 |
| `SPEC-239` Nr. 3 a), f), g); `SPEC-247` | G4, G11 |
| `SPEC-239` Nr. 3 c); `SPEC-348`: Vier-Augen-Regel, entscheidende Handlung | G3 |
| `SPEC-239` Nr. 3 d), e): einmal, Klartext allein in der Antwort | G1, G5, G6, G8, G12 |
| `SPEC-239` Nr. 4: Abweisungen, Reihenfolge | G2, G7, G9, G10 |
| `SPEC-239` Nr. 5: Audit | G1, G2; Scanner und ein Ereignis je Versuch: Ausnahme, slice-168 |
| `SPEC-239` Nr. 6: Metrik | G12 |
| `SPEC-236` Nr. 3 b), Nr. 5 und Nr. 8; `SPEC-237` Nr. 5 | G9, R1, R2 |
| `SPEC-484` Nr. 2, 5 und 8 | G8, G7 |
| `SPEC-484` Nr. 3 und 4: Läufe | Ausnahme: slice-739 |
| `SPEC-441` Nr. 6: Tabelle; Löschen des Mandanten | G13 |
| [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Happy | G1 |

**§2:** Die drei Liefer-Punkte nennen ihre Zellen: Ablauf und Rechte G1 bis G3, G7; Einmaligkeit, Frist und
Aufzeichnung G4 bis G6, G8, G11, G13; Auflösung G9, G10, G12, R1, R2. Dazu der Haken „Jede Zelle aus §3 hat ihren Fall
in der genannten Teststufe und wird unter ihrer Mutation rot“.

**§3, Dateitabelle:** ergänzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `DdlFixtureQuellen.kt`, Migrationspaar unter `src/integration/fixtures/ddl/`, `NeutralesUpgradeIntegrationTest.kt`, `ReferenzschemaTest.kt` | update | `blf_reidentification_grant` im Bestand (G13) |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Tabelle der Freigaben nachrüsten |
| `docs/user/pseudonymisierung.md` | update | Abschnitt „Einen Klartext zurückführen“ gegen den Bau prüfen; Codes bei gesperrtem Schlüssel und gelöschtem Objekt |

**§4, Start:**

> slice-280 liegt in `done/`; er ändert
> Schemaressource, DDL-Stände und Basiskomposition. Die zwei Antworten des Architect stehen in `SPEC-239` Nr. 4 b). Der
> Nutzer gibt den Bau frei. **Berührungen:** slice-739 und slice-740 ändern ebenfalls `blf-security`; mit slice-740
> gemeinsam ist allein das Öffnen eines Tresoreintrags, wer zuerst baut, legt es an. slice-771, slice-774 und slice-316
> erzeugen DDL-Stände; wer später auf `main` geht, erzeugt sie neu.

**§4, Rückführung „zu groß“:**

> Speicher mit Migrationspaar (G13), `request`, `read` und `decide` (G2 bis G4, G7, G8, G11) gehen voraus; `execute`
> folgt mit G1, G5, G6, G9, G10, G12, R1 und R2.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| R1, R2 | ohne Befund; decken SPEC-236 Nr. 8 |
| Abgrenzung zu slice-168, slice-664, slice-739, slice-740 | stimmt, keine doppelte Arbeit; slice-168 fährt die 24 Szenarien gegen den Kern |
| Port und Signaturstand | unverändert, der Port genügt |
| Identitätsverwaltung | `PrincipalIdentity` liefert Bedingung und Personenvergleich; kein neuer Port nötig |
| slice-296, slice-434, slice-775 | keine Berührung außer `Basiskomposition.kt` (slice-296) |
| Größe | etwa 8 Kotlin-Dateien im Hauptquelltext, passt in einen Slice |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Zusagen ohne Fall · Schlüsselzustand übersehen · Festlegung fehlt · Bestand ohne Nachrüstung ·
Berührung nicht genannt

## Verdikt

**Baubar:** noch nicht. Es fehlen Matrix und Satztabelle (Wortlaut oben) und zwei kurze Antworten des Architect.
Frühester Start: sobald beides eingearbeitet ist, slice-280 in `done/` liegt und der Nutzer den Bau freigibt. Folgen die
Antworten der Empfehlung, ist keine Nachschau nötig.
