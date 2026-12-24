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

**Berührte Spec-Stellen:** `SPEC-236` Nr. 5 und Nr. 8 · `SPEC-239` · `SPEC-300` · `SPEC-348` · `SPEC-382` · `SPEC-441` ·
`SPEC-443` · `SPEC-484` · `ARC-061` · `ARC-089`
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-247`
— gelesen, nicht geändert.

**Verantwortlich:** —
**Autor:** Codex (Planner). **Datum:** 2026-12-09.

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
  [`slice-168`](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md). Dieser Slice belegt
  die Zustandsübergänge und die einmalige Ausgabe am realen Einstieg.
- Transportabbildung und produktive Zusammenstellung weiterer Kompositionen folgen der bestehenden Aufteilung;
  der Lieferwert ist der aufrufbare BLF-Kernport in der Basiskomposition.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `request`, `read`, `decide` und `execute` erreichen in der Basiskomposition die Kernimplementierung.
      Der produktive Pfad hält Mandant, Rechte je Attribut, `requestedBy`, Vier-Augen-Regel und Prüfreihenfolge.
- [ ] `commandId` für `request` und `decide`, persistierter Ablauf ab `expiresAt`, genau eine erfolgreiche
      Ausführung unter konkurrierenden Aufrufen und `REIDENTIFICATION` in der jeweiligen Transaktion sind
      im gezielten Kern- und PostgreSQL-Fall belegt. Klartext bleibt allein in der erfolgreichen Antwort.
- [ ] Die Kernprobe unterscheidet fehlende Leserechte, stabile Attribute, fehlenden Tresoreintrag, vernichteten
      Schlüssel und Ausfall der Auflösung, dort getrennt nach R1 und R2 in §3. Der folgende Szenario-Slice kann den
      realen Port anbinden.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Positionen [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
      Happy tragen je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der
      ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] Die Stelle `SPEC-247` trägt mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt und der ihren Wortlaut
      prüft; die mit `make spec-abdeckung` erzeugte [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt
      sie nicht mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Unabhängiger Review und Verifikation liegen unter `docs/reviews/` vor. Die Verifikation nennt den geprüften
      Stand; die Läufe nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 (Integrationseinheiten
      und bestehende E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1) nennt die Closure mit Exit und Commit.
- [ ] Doku-Update für die Referenzkomposition, falls sich die Bedienung ändert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. Wenn keine Beobachtung
      anfällt, hält §7 das fest.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — die nächste Welle-Closure prüft sie.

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
| `blf-security` · `…/security/pseudonym/`, Öffnen eines Tresoreintrags (`reidentify`, `SPEC-237` Nr. 5) | neu, wenn [slice-740](slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) es noch nicht gebaut hat | Beide Slices öffnen über dieselbe Funktion; wer zuerst baut, legt sie an, der andere nutzt sie. Keiner ist Vorgänger des anderen |
| Schemaressource in `blf-security` | erweitern | Mandantenbezogene Freigabe und persistierte Zeitgrenze |
| `RecordStore` und `UnitOfWork` | anbinden | Bedingte Zustandswechsel und Commit vor Ausgabe |
| Basiskomposition | anbinden | Objekt-, Schlüssel-, Tresor- und Auditpfad |
| PostgreSQL-Durchstich | erweitern | Gezielte Fälle aus `PSEUDO-E2E-006` und `SEC-24` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- `request` erzeugt `REQUESTED`; ein zulässiges `APPROVE` setzt eine neue Frist ab der Freigabe. Die andere
  Person wird nach dem vorhandenen Vertrag zur Principal-Zuordnung geprüft. `REJECT` folgt seiner eigenen
  Zustandsregel. Die persistierte Fristprüfung läuft nach den Berechtigungen und bei `execute` nach `requestedBy`.
- `execute` prüft die Freigabe vor Schlüsselzugriff und lässt die `APPROVED`-Zeile genau einmal auf `USED` wechseln.
  Signalisierter Verlust von Schlüssel oder Eintrag bleibt vom technischen Ausfall unterscheidbar. Fehlerpfade
  behalten den Freigabezustand mit Ausnahme von `EXPIRED`. Benutze den bestehenden Auditvertrag und liefere Werte
  ausschließlich nach erfolgreichem Commit. Die Antwort von `execute` ist außerhalb des Command-Ledgers.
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

**Start** (`next` → `in-progress`): `wave-004-kern` ist eröffnet, das Referenzschema übernimmt Erweiterungen des
`blf-security`-Moduls und der Plan weist die realen Zugänge zu Policy, pseudonymisiertem Objekt, Tresor, Schlüsseln
und Principal-Zuordnung aus. Der Fall ohne eingebundene Identitätsverwaltung verwendet den Principal aus dem
Sicherheitskontext.
Die produktiven Objekt- und Tresorwerte liefert
[Slice 317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)
(erfüllt am 2026-12-23).

**Rückführungen**

- `in-progress` → `next` (Zerlegung): Der produktive Weg verlangt eine zusätzliche allgemeine Objekt- oder
  Schlüsselverarbeitung mit eigenem Lieferwert.
- `in-progress` → `open` (blockiert): Der Zugriff auf pseudonymisierte Objekte oder die Zuordnung für entscheidende
  Handlungen fehlt am Kernpfad und hat einen eigenen offenen Träger.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Kernport ist in der Basiskomposition gebunden und seine gezielten realen Gegenproben sind grün. Unabhängiger
Review und Verifikation benennen den geprüften Stand. Die Closure-Notiz hält den Lerneintrag und die Übergabe an
[`slice-168`](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md) fest.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Rollback einer abgewiesenen Ausführung verwirft den zuvor festgestellten Ablauf oder ein paralleler Aufruf kann
  dieselbe Freigabe verbrauchen. **Ausgang:** bei Closure.
- Existenzaussagen, Inhalt des Command-Ledgers oder Auditdaten überschreiten die erlaubte Sicht.
  **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** Übergabe bei Closure prüfen.
  [`slice-168`](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md)
- **Risiken aus §6:** offen bis zur Closure.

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
