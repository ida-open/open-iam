# Slice slice-279: Produktive Rückführung anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) und
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).
· Träger der Positionen
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
Happy nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** `SPEC-236` Nr. 3, 5, 6 und 8 · `SPEC-237` Nr. 5 · `SPEC-239` · `SPEC-300` · `SPEC-348` ·
`SPEC-382` · `SPEC-441` · `SPEC-443` · `SPEC-484` · `ARC-061` · `ARC-089`
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-247`
— gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-279)
**Autor:** Codex (Planner). **Datum:** 2026-12-09; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `blf-security` setzt `ReidentificationPort` für Anforderung, Lesen, Entscheidung und einmalige
Ausführung mit realem Objektbestand, persistierter Freigabe und Audit um. Der Kernpfad ist mit und ohne
eingebundene Identitätsverwaltung nutzbar.

**Ausdrücklich NICHT in diesem Slice**

- Der Schlüsselabgleich gehört zu `slice-280`, die Läufe zu `slice-739` und `slice-740`, da dieser Port einzelne
  Freigaben trägt.
- Die breite Kern-Fixture, der Scanner und die vollständigen E2E-Fälle gehören zu
  [`slice-168`](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md). Dieser Slice belegt
  die Zustandsübergänge und die einmalige Ausgabe am realen Einstieg.
- Transportabbildung und produktive Zusammenstellung weiterer Kompositionen folgen der bestehenden Aufteilung;
  der Lieferwert ist der aufrufbare BLF-Kernport in der Basiskomposition.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `request`, `read`, `decide` und `execute` erreichen in der Basiskomposition die Kernimplementierung.
      Der produktive Pfad hält Mandant, Rechte je Attribut, `requestedBy`, Vier-Augen-Regel und Prüfreihenfolge (G1 bis
      G3, G7).
- [x] `commandId` für `request` und `decide`, persistierter Ablauf ab `expiresAt`, genau eine erfolgreiche
      Ausführung unter konkurrierenden Aufrufen und `REIDENTIFICATION` in der jeweiligen Transaktion sind
      im gezielten Kern- und PostgreSQL-Fall belegt. Klartext bleibt allein in der erfolgreichen Antwort (G4 bis G6, G8,
      G11, G13, G14).
- [x] Die Kernprobe unterscheidet fehlende Leserechte, stabile Attribute, fehlenden Tresoreintrag, vernichteten
      Schlüssel und Ausfall der Auflösung, dort getrennt nach R1 und R2 in §3 (G9, G10, G12, R1, R2). Der folgende
      Szenario-Slice kann den realen Port anbinden.
- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] Die Positionen [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
      Happy tragen je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der
      ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [x] Die Stelle `SPEC-247` trägt mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt
      sie nicht mehr unter „Ohne Nachweis“.
- [x] `make gates` grün.
- [x] Unabhängiger Review und Verifikation liegen unter `docs/reviews/` vor. Die Verifikation nennt den geprüften
      Stand; die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 (Integrationseinheiten
      und bestehende E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1) nennt die Closure mit Exit und Commit.
- [x] Doku-Update für die Referenzkomposition, falls sich die Bedienung ändert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. Wenn keine Beobachtung
      anfällt, hält §7 das fest.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — die nächste Welle-Closure prüft sie.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security` | neu | Kernport, Freigabezustand und Fehlerabbildung |
| `DefaultAuthorizationStep` | anbinden | Zugangsprüfung im Kern |
| `DefaultCommandLedger` und `ChainedAuditWriter` | anbinden | Wiederholung und Commit des Audits |
| `blf-security` · `…/security/pseudonym/`, Öffnen eines Tresoreintrags (`reidentify`, `SPEC-237` Nr. 5) | neu, wenn [slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) es noch nicht gebaut hat | Beide Slices öffnen über dieselbe Funktion; wer zuerst baut, legt sie an, der andere nutzt sie. Keiner ist Vorgänger des anderen |
| Schemaressource in `blf-security` | erweitern | Mandantenbezogene Freigabe und persistierte Zeitgrenze |
| `RecordStore` und `UnitOfWork` | anbinden | Bedingte Zustandswechsel und Commit vor Ausgabe |
| Basiskomposition | anbinden | Objekt-, Schlüssel-, Tresor- und Auditpfad |
| PostgreSQL-Durchstich | erweitern | Gezielte Fälle aus `PSEUDO-E2E-006` und `SEC-24` |
| `DdlFixtureQuellen.kt`, Migrationspaar unter `src/integration/fixtures/ddl/`, `NeutralesUpgradeIntegrationTest.kt`, `ReferenzschemaTest.kt` | update | `blf_reidentification_grant` im Bestand (G13) |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Tabelle der Freigaben nachrüsten. Ist im Bestand ein Nachweis der Modultabellen eingerichtet, spielt der Betreiber das Paar mit `make module-origin-migrate` ein |
| `ModultabellenNachweisIntegrationTest.kt` | update | Der Nachweis der Modultabellen führt die Tabelle nach dem Paar (G13) |
| `docs/user/pseudonymisierung.md` | update | Abschnitt „Einen Klartext zurückführen“ gegen den Bau prüfen; Codes bei gesperrtem Schlüssel und gelöschtem Objekt |
| `ReidentificationScenarios.kt`, `ReidentificationFixture` (`blf-testing`) | update | Kommentar an `deleteObject` („legt die Fixture nicht fest“) nennt `SPEC-239` Nr. 4 c) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- `request` erzeugt `REQUESTED`; ein zulässiges `APPROVE` setzt eine neue Frist ab der Freigabe. Die andere
  Person wird nach dem vorhandenen Vertrag zur Principal-Zuordnung geprüft. `REJECT` folgt seiner eigenen
  Zustandsregel. Die persistierte Fristprüfung läuft nach den Berechtigungen und bei `execute` nach `requestedBy`.
- `execute` prüft die Freigabe vor Schlüsselzugriff und lässt die `APPROVED`-Zeile genau einmal auf `USED` wechseln.
  Signalisierter Verlust von Schlüssel oder Eintrag bleibt vom technischen Ausfall unterscheidbar. Fehlerpfade
  behalten den Freigabezustand mit Ausnahme von `EXPIRED`. Benutze den bestehenden Auditvertrag und liefere Werte
  ausschließlich nach erfolgreichem Commit. Die Antwort von `execute` ist außerhalb des Command-Ledgers.
**Matrix** (A fordert an, B gibt frei, C hat keine Berechtigung; T ist ein `TOKENIZED`-, D ein
`DETERMINISTIC`-Attribut; R1 und R2 stehen unten):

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
| G9 | `sealKeyId` ist a) ruhend (`retiredAt`), b) widerrufen, c) kompromittiert, b) und c) je allein nach `keys` und allein nach dem erfassten Stand, d) vernichtet; e) Tresoreintrag fehlt; f) `request` für D und für T zusammen mit D; g) Freigabe über zwei Attribute, eines nach b), eines nach e) | a) Klartext; b) und c) `PSEUDONYMIZATION_UNAVAILABLE`, `open` nicht gerufen; d) und e) `REIDENTIFICATION_NOT_POSSIBLE`; f) `REIDENTIFICATION_NOT_POSSIBLE`, keine Freigabe; g) `REIDENTIFICATION_NOT_POSSIBLE`, kein Klartext; b) bis e) und g) Freigabe bleibt `APPROVED` | Unit | Schlüsselzustand nicht geprüft; allein eine der beiden Quellen gelesen; ruhender Schlüssel abgewiesen; vorübergehender Grund geht vor; ein Attribut allein geliefert |
| G10 | nach der Freigabe a) Objekt gelöscht, sein Token trägt auch ein zweites Objekt, b) Attribut geleert, c) Attribut mit neuem Wert | a) `OBJECT_NOT_FOUND`; gilt `pseudonym.reidentify.request` oder das Lesen allein am Objekt, `ACCESS_DENIED`; b) `REIDENTIFICATION_NOT_POSSIBLE`; a) und b) Freigabe `APPROVED`; c) der heutige Wert | Unit | Form aus der Freigabe oder allein über das Token gelesen; a) mit `REIDENTIFICATION_NOT_POSSIBLE`; Löschen ändert die Freigabe; früherer Wert geliefert |
| G11 | `REIDENTIFICATION_GRANT_TTL` 59 s, 1 min, 24 h, 24 h und 1 s; ohne Angabe | Ränder außerhalb `PSEUDONYMIZATION_CONFIGURATION_INVALID` am Start; sonst übernommen; 1 h | Unit | Grenze nicht geprüft |
| G12 | je eine erfolgreiche und eine abgewiesene Ausführung mit Beobachtungs-Adapter | `blf.reidentification.count` mit `purpose`, ohne Kennungen; kein Log und kein Trace mit Klartext | Unit | Kennung am Zähler; Wert im Log |
| G13 | Bestand ohne `blf_reidentification_grant`: Migrationspaar, danach ein ganzer Ablauf; Löschen des Mandanten | Ablauf gelingt; die Zeilen des Mandanten sind danach entfernt, die eines anderen nicht; ein vorher eingerichteter Nachweis der Modultabellen führt die Tabelle bei `blf-security` | Integration | Paar fehlt; Tabelle im Löschlauf ausgelassen; Nachweis nicht fortgeschrieben |
| G14 | Objekt gelöscht, solange die Freigabe `REQUESTED` ist: `APPROVE` mit Berechtigung für den Typ und mit einer allein am Objekt; danach Uhr bis zur neuen Frist | mit Berechtigung für den Typ `APPROVED`, `expiresAt` neu ab `approvedAt`, danach `EXPIRED`; allein am Objekt `ACCESS_DENIED`, Zustand unverändert | Unit | `decide` weist wegen des gelöschten Objekts ab; Frist läuft ab `requestedAt` weiter |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-239` Nr. 1; `SPEC-484` Nr. 1: Berechtigungen, Leserecht je Attribut | G2 |
| `SPEC-239` Nr. 2 und Nr. 7: Pfad des Auftrags, Lauf | Ausnahme: [slice-664](../open/slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md); [slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) |
| `SPEC-239` Nr. 3 a), f), g); `SPEC-247` | G4, G11 |
| `SPEC-239` Nr. 3 c); `SPEC-348`: Vier-Augen-Regel, entscheidende Handlung | G3 |
| `SPEC-239` Nr. 3 d), e): einmal, Klartext allein in der Antwort | G1, G5, G6, G8, G12 |
| `SPEC-239` Nr. 4: Abweisungen, Reihenfolge | G2, G7, G9, G10 |
| `SPEC-239` Nr. 5: Audit | G1, G2; Scanner und ein Ereignis je Versuch: Ausnahme, [slice-168](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md) |
| `SPEC-239` Nr. 6: Metrik | G12 |
| `SPEC-236` Nr. 3 b), Nr. 5 und Nr. 8; `SPEC-237` Nr. 5 | G9, R1, R2 |
| `SPEC-484` Nr. 2, 5 und 8 | G8, G7 |
| `SPEC-484` Nr. 3 und 4: Läufe | Ausnahme: [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) |
| `SPEC-441` Nr. 6: Tabelle; Löschen des Mandanten | G13 |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Happy | G1 |
| `SPEC-237` Nr. 5: widerrufener und kompromittierter Schlüssel | G9; Lauf `REKEY_VAULT`: Ausnahme, [slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) (C4); Auftrag: Ausnahme, [slice-665](../open/slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md) (T19) |
| `SPEC-239` Nr. 3 h): Freigabe nach dem Löschen, ihre Grenze | G10, G14 |
| `SPEC-239` Nr. 4 a) und c): Bestehen des Objekts, geltender Stand, alle oder keines | G9, G10, G14 |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

- **Tresorübergabe (freigegeben 2026-12-22):** Die Rückführung verwendet den regulären `get`-Lesevertrag des
  Tresors, die gemeinsame persistierte T1-Siegelungs-/AAD-Bildung aus slice-317 und die vorhandenen
  Berechtigungs-, Freigabe-, Commit-vor-Ausgabe- und Auditpflichten. Ihr regulärer Produktbeleg liest den
  tatsächlich im gemeinsamen Writer gespeicherten Wert im vorgesehenen autorisierten Rückführungsablauf.

- **Planänderung 2026-12-23** (Planner, Folge aus slice-317): Der Ausfall bei `execute` ist nach `SPEC-236` Nr. 8 und
  `SPEC-239` Nr. 4 b) geteilt. Die Zellen gehören zum dritten Liefer-Punkt.

  | Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
  |---|---|---|---|---|
  | R1 | `execute` mit gültiger Freigabe; `get` des Tresors in der Datenhaltung scheitert mit `TransactionFailed` der Art `UNAVAILABLE` | `PERSISTENCE_UNAVAILABLE`; die Freigabe bleibt `APPROVED`; kein Klartext in Antwort, Audit und Log; nach der Behebung gelingt derselbe Aufruf einmal | Unit; E2E mit einem SQL-Fehler der Tresorfunktion | `TransactionFailed` wird zu `PSEUDONYMIZATION_UNAVAILABLE` umgedeutet; die Freigabe wechselt vor der Auflösung auf `USED` |
  | R2 | wie R1; die Schlüsselverwaltung fällt aus oder der Tresor scheitert mit einer anderen Ausnahme | `PSEUDONYMIZATION_UNAVAILABLE`; im Übrigen wie R1 | Unit | der Ausfall wird als `REIDENTIFICATION_NOT_POSSIBLE` gemeldet |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) liegt in `done/`; er ändert
Schemaressource, DDL-Stände und Basiskomposition. Die Antworten des Architect stehen auf `main` in `SPEC-237` Nr. 5,
`SPEC-239` Nr. 3 h) und Nr. 4 und `SPEC-241` Nr. 3 (erfüllt am 2026-12-25). Der Nutzer hat den Bau nach Angabe des
Koordinators am 2026-12-25 freigegeben. Das [Planreview](../../../reviews/2026-12-25-slice-279-plan-review.md) ist
eingearbeitet.

**Berührungen:**
[slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
[slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) ändern ebenfalls `blf-security`; mit
[slice-740](../in-progress/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) gemeinsam ist allein das Öffnen eines
Tresoreintrags, wer zuerst baut, legt es an.
[slice-771](../done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md),
[slice-774](../open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md) und
[slice-316](../open/slice-316-explizite-archivabschaltung-anbinden.md)
erzeugen DDL-Stände; wer später auf `main` geht, erzeugt
sie neu.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Speicher mit Migrationspaar (G13), `request`, `read` und `decide` (G2 bis G4, G7,
  G8, G11) gehen voraus; `execute` folgt mit G1, G5, G6, G9, G10, G12, R1 und R2.
- `in-progress` → `open` (blockiert): Der Zugriff auf pseudonymisierte Objekte oder die Zuordnung für entscheidende
  Handlungen fehlt am Kernpfad und hat einen eigenen offenen Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Kernport ist in der Basiskomposition gebunden und seine gezielten realen Gegenproben sind grün. Unabhängiger
Review und Verifikation benennen den geprüften Stand. Die Closure-Notiz hält den Lerneintrag und die Übergabe an
[`slice-168`](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md) fest.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Rollback einer abgewiesenen Ausführung verwirft den zuvor festgestellten Ablauf oder ein paralleler Aufruf kann
  dieselbe Freigabe verbrauchen. **Ausgang:** entfallen. G4 liest den Ablauf nach Rückstellen der Uhr.
  G5 belegt bei zwei Aufrufen genau eine Ausgabe und ein Erfolgsereignis in PostgreSQL.
- Existenzaussagen, Inhalt des Command-Ledgers oder Auditdaten überschreiten die erlaubte Sicht.
  **Ausgang:** entfallen. G7 vergleicht fremde und unbekannte Kennungen.
  G8 prüft das Ledger, G12 die Metrik und die Ausgaben, G1 die Auditdaten.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene Beobachtung **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**2026-12-28** · Die Basiskomposition bindet die vier Operationen der Rückführung.
Mit Identitätsverwaltung prüft der Kern die Trennung der Personen. Sonst vergleicht er die Principals.
Nur der Antragsteller erhält die Werte. Die
[Anleitung](../../../user/pseudonymisierung.md) beschreibt den Weg nach einem Antwortverlust.
Die [Validierung](../../../reviews/2026-12-28-slice-279-validierung.md) bestätigt den Bedarf am Kernport.
Die persönliche Betreiberabnahme steht aus.

**Prüfung.** Der [Erstbericht](../../../reviews/2026-12-28-slice-279.md) fand beim Wiederholen von Anforderung und
Entscheidung einen erneuten Commit. Bei einem Treffer prüft der Kern die gespeicherten Fragen mit den
aktuellen Rechten und rollt die Transaktion zurück.
Die [Nachschau](../../../reviews/2026-12-28-slice-279-nachschau.md) schließt F-1 bis F-7.
Die [Integrationsprüfung](../../../reviews/2026-12-28-slice-279-integration.md) bestätigt die Bindung nach 073.
Die [Verifikation](../../../reviews/2026-12-28-slice-279-verifikation.md) fand Lücken beim Erfolgszähler
und bei den Gegenproben. Die [Nachverifikation](../../../reviews/2026-12-28-slice-279-nachverifikation.md)
schließt V-1 und V-2. G1 bis G14, R1 und R2 decken die drei Lieferpunkte. Die Matrix belegt den Happy-Fall und
`SPEC-247`.

**Läufe.** Auf `887b4e7e8` endeten `make gates` und die PostgreSQL-Integration mit Exit 0.
Bis `f7a0c3520` folgten nur die Berichte aus Nachverifikation und Validierung.
Die beiden E2E-Läufe folgten nacheinander. Alle Integrations- und Generatoreinheiten hatten gültige Stempel.

| Ziel | Commit | Exit |
|---|---|---|
| `make e2e-embedded` | `f7a0c3520` | 0 |
| `make keycloak-e2e-embedded` | `f7a0c3520` | 0 |
| `make stempel-check` | `f7a0c3520` | 0 |
| `make gates` im Zweig | `f7a0c3520` | 0 |
| `make gates` auf `main` | `f7a0c3520` | 0 |

**Steering-Loop-Eintrag.** Beim Rennen um eine Freigabe haben Erfolg und Abweisung dieselbe Phase.
Eine Probe mit doppeltem Erfolgseintrag muss an der Zahl der Erfolge scheitern.
Für die Bedingung auf dem alten Status braucht es eine zweite Probe direkt am Schreibweg.
Die Sperre vor dem Schreiben kann die fehlende Bedingung im Rennen verdecken.

**Register.** [Ereigniszählung](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-279.md),
[Frist](../observations/BEO-ALL/randwert-ohne-fall/evidence/slice-279.md) und
[Zeilenlänge](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-279.md) sind belegt.
Die nächste Wellen-Closure prüft die drei Paarungen.

**Übergabe.**
[`slice-168`](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md)
übernimmt die breite Vertragsprobe, den Scanner und die Szenarien am gebundenen Port.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL`, `harness/conventions.md`). Kernport,
Referenzkomposition und Durchstich tragen denselben Fachvertrag.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/eingabepruefung-vor-berechtigung` (offen, zwei
Belege): Operation, Kontext, Form der `commandId`, fachliche Berechtigung und Replay-Reihenfolge getrennt prüfen.
`BEO-ALL/pflichtfall-aufbau-nicht-herstellbar` ist verkörpert; die Fälle setzen persistierte Freigaben und echte
Objektzustände über die genannten Kernzugänge auf.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
