# Slice slice-280: Produktive Pseudonymisierungsläufe anbinden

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
Boundary nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** `SPEC-004` · `SPEC-213` · `SPEC-236` · `SPEC-239` · `SPEC-241` ·
`SPEC-443` · `SPEC-484` · `SPEC-486` · `ARC-061`
Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4): `SPEC-248`
· `SPEC-495` — gelesen, nicht geändert.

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

**Ziel:** `blf-security` setzt `PseudonymizationRunPort` und den produktiven Laufpfad für
`REKEY_VAULT` und `PURGE_KEY_FORMS` um. Der aus dem Schlüsselbestand abgeleitete Auftrag läuft über
`BackgroundWorkPort`; der Betreiber sieht Fortschritt und kann einen Lauf aus der Quarantäne wieder aufnehmen.

**Ausdrücklich NICHT in diesem Slice**

- Anforderung, Freigabe und ausdrückliche Ausführung einer einzelnen Rückführung gehören zu `slice-279`.
  `REKEY_VAULT` nutzt den in der Spezifikation vorgesehenen eigenen Systemkontext.
- Die breite Szenario-Fixture und der unabhängige 501-Objekt-Nachweis gehören zu
  [`slice-168`](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md). Hier liegt der
  ausführbare Mehrgruppenpfad mit gezielten Prüfungen von Fortschritt, Fehler und Wiederaufnahme.
- Schlüsselverwahrung und Vernichtung durch den Betreiber richten sich nach dem bestehenden Port. Die
  Laufimplementierung beobachtet den Schlüsselbestand und liefert die in der Spezifikation beschriebene Sicht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `list`, `read` und `resume` sind in der Basiskomposition produktiv gebunden. Die Fälle prüfen
      Mandantenisolation, Sortierung und Cursor, Fortschritt, `sealKeyId`, Zugriffsreihenfolge und `commandId`.
- [ ] Eine erfasste Schlüsseländerung erzeugt die vorgesehenen Läufe; der produktive Worker verarbeitet
      Gruppen transaktional mit Cursor und Fencing. Gezielt belegt sind beide Laufarten, Wiederanlauf ab der
      letzten festgeschriebenen Gruppe und die Unterscheidung zwischen verbrauchtem und freigegebenem Versuch.
      Der Schlüsselabgleich bleibt in `SUSPENDED` und vor `erasureStartedAt` in `DELETION_PENDING` wirksam.
      Fälle prüfen dort die erfasste Schlüsseländerung und das Ruhen der Laufgruppen (`SPEC-236`, `SPEC-486`).
      Was der Abgleich beim ersten Erfassen eines Schlüssels festhält, auch ob ein erster Datensatz `activatedAt`
      zugleich mit `retiredAt`, `revokedAt`, `compromisedFrom` oder `destroyedAt` trägt, steht vor dem Code als Satz in
      `SPEC-236` Nr. 4 b), mit Fall (offen aus
      [slice-409](../done/wave-011-testabdeckung/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md)).
      Der erfasste Bestand prüft nicht, was der Abgleich nach `SPEC-236` Nr. 4 c) und Nr. 7 d) selbst hält: das
      Ereignis `PSEUDONYM_KEY_CHANGE` je Änderung, den Wechsel der Zeile allein auf den aktiven Schlüssel seiner Sicht,
      die Läufe `REKEY_VAULT` in derselben Transaktion und keinen ersten Datensatz mit anderem Zweck als `VAULT` für
      die `keyId` der Zeile. Je Punkt ein Fall am Abgleich (offen aus slice-409).
- [ ] Start, Ende und Wiederaufnahme sind auditierbar. Der mehrgruppige Lauf belegt die Migrationszählung nach
      Quarantäne und Wiederaufnahme sowie den unveränderten Objektzustand; Audit und Sicht enthalten keine Werte.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Positionen [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
      Boundary tragen je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und
      der ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
      Negative „neuer Schlüssel fehlt einer Instanz“, Teil Migrationsauftrag und Gleichheitsabfrage, hat einen
      bestandenen Fall in `make e2e-embedded` (Zelle M1 in §3), dessen `@spec`-Tag Kennung, Kriterium und Teil nennt.
      Den Teil Anlage belegt
      [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) (L7).
- [ ] Die Stellen `SPEC-248` und `SPEC-495` tragen je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie nennt
      und der ihren Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] **E2E-Szenarien:** `PSEUDO-E2E-008`, `PSEUDO-E2E-014`, `PSEUDO-E2E-015` laufen vollständig in `make
      e2e-embedded`. Jeder Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die
      Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht. Von `PSEUDO-E2E-014` trägt
      [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) den Vergleich in der Regel;
      hier liegen Eindeutigkeit, gleichzeitige Anlagen, `TOKENIZED` und `REKEY_VAULT`. Die Gleichheitsauswahl daraus
      fährt der spätere der beiden Slices, dieser oder
      [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md).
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
| `blf/core/blf-security` | neu | Fachzustand, Schlüsselabgleich mit eigener Zustandsprüfung und Laufansicht |
| Schemaressource in `blf-security` | erweitern | Persistierter Fortsetzungsstand je Lauf |
| `PseudonymKeyProvider` und `PseudonymVault` | anbinden | Schlüsselstand und Gruppenarbeit |
| `RecordStore` und `UnitOfWork` | anbinden | Cursor und Fortschritt in der Transaktion |
| `blf-security` · `adapter.driving` | anbinden | Lauf beanspruchen und abschließen |
| Basiskomposition | anbinden | Art `PSEUDONYMIZATION_RUN` am `BackgroundWorkPort` |
| PostgreSQL-Durchstich | erweitern | gezielte Gegenproben zu `PSEUDO-E2E-009`, `PSEUDO-E2E-020` und `SEC-116` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |

- Erfasse die Anlage der Läufe in der Schlüsselstand-Transaktion. Binde `sealKeyId` bei Anlage an die
  erfasste Siegelzeile. Ein anderer Auslöser kann `REKEY_VAULT` unter derselben `sealKeyId` anlegen. Nur
  `REKEY_VAULT` führt diese Kennung. Das Sichtmodell zeigt den Schlüsselbezeichner und keine Schlüsselbytes.
- Setze Gruppenfortschritt und Audit an den festgeschriebenen Laufzustand. Verwende die vertragliche
  Lease-Version bis zum Commit. Ein fehlender benötigter Schlüssel verbraucht einen Versuch auch bei zugleich
  abweichender aktiver Sicht. Bei bloß abweichender aktiver Sicht stelle den Versuchszähler unter derselben
  Lease-Version zurück. `resume` setzt `QUARANTINED` auf `PENDING`, lässt den Cursor stehen und wiederholt
  bei gleicher `commandId` nach dem Ledger-Vertrag. `REKEY_VAULT` zählt Migration je beendeter Phase des
  Auftrags anhand committeter Gruppen; `PURGE_KEY_FORMS` entfernt allein Formen des vernichteten MAC-Schlüssels.
- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

- **Gebundene Tresorlesung (freigegeben 2026-12-22):** Der REKEY_VAULT-Worker übernimmt die in
  [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) gelieferte
  `getForUpdate`-Bindung nach SPEC-236 Nr. 8 j) vor Öffnung und Änderung des jeweiligen Eintrags nach
  SPEC-241 Nr. 2 b). Die Gruppen-, Fencing-, Retry- und Fortschrittsregeln sowie der vollständige Erhalt der
  übrigen Suchschlüssel und der Referenzzahl gelten fort. Der reguläre Produkt- und PostgreSQL-Beleg hält
  die neue Siegelung, die vollständigen Suchschlüssel, die Referenzzahl und unveränderte Objektversionen
  am festgeschriebenen Gruppenstand. Die legitime Wiederanwendung der Gruppe belegt den vorhandenen
  Wiederanlaufvertrag. Die gemeinsame AAD-Bildung aus slice-317 wird auch für Öffnen und erneutes Siegeln verwendet.

- **Planänderung 2026-12-23** (Planner, [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)):
  Zu `PURGE_KEY_FORMS` kommt je ein Fall hinzu: Formen je Wert unter dem vernichteten Schlüssel, auch für frühere
  Werte, sind nach dem Lauf entfernt, die unter anderen Schlüsseln bleiben (rote Mutation: Der Lauf endet, sobald die
  Formen des geltenden Stands leer sind); trägt eine Wiederherstellung sie zurück, entfernt der erneut angelegte Lauf
  sie (rote Mutation: Die Prüfung nach der Wiederherstellung liest allein die Formen des geltenden Stands). Die
  Wirkung auf Regeln in `PSEUDO-E2E-014` und `-023` trägt
  [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).

- **Planänderung 2026-12-23** (Planner, Closure von slice-317): Zelle M1 und ihre Zeile in §2 kommen hinzu. Der Fall
  gehört zum zweiten Liefer-Punkt; ein weiterer entsteht nicht.

  | Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
  |---|---|---|---|---|
  | M1 | Der erfasste aktive Schlüssel fehlt in `keys` der Instanz A, je `MAC` und `VAULT`; A führt den Lauf `REKEY_VAULT` bis `MAX_RECALC_ATTEMPTS` aus; danach Gleichheitsabfrage und Anlage mit demselben Klartext auf Instanz B, je stabil und rückführbar | Jeder Versuch endet mit `PSEUDONYMIZATION_UNAVAILABLE` und zählt (`SPEC-241` Nr. 2 b)), am Ende steht `QUARANTINED`; `cursor`, `processed` und Tresoreinträge bleiben unverändert; die Abfrage auf B findet das vorhandene Objekt, die Anlage trägt dasselbe Pseudonym wie zuvor; nach `resume` auf B endet der Lauf `COMPLETED` | E (`make e2e-embedded`) | A verarbeitet die Gruppe mit ihrem kürzeren Schlüsselbestand; der Versuch zählt nicht |

- **Planänderung 2026-12-24** (Architect, Entscheidung des Operators zum `reasonCode`, `SPEC-241` Nr. 2 c)): Zelle M2
  kommt hinzu. Der Fall gehört zum dritten Liefer-Punkt; ein weiterer entsteht nicht.

  | Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
  |---|---|---|---|---|
  | M2 | Ein Lauf endet nach `MAX_RECALC_ATTEMPTS` in `QUARANTINED`, je eigener Lauf: (a) jeder Versuch scheitert mit `TransactionFailed` aus dem Tresor, je eigener Lauf mit `UNAVAILABLE`, mit `OUTCOME_UNKNOWN` und mit `CONFLICT` bis `TRANSACTION_MAX_ATTEMPTS`; (b) der Provider ist jedes Mal nicht verfügbar; (c) zuerst (b), beim letzten Versuch (a); (d) zuerst (a), beim letzten (b); (e) zuerst (a), beim letzten läuft die Lease ab. Die Ausnahmen der Fälle tragen einen erkennbaren Text | Genau ein Laufereignis am Ende mit `outcome` `QUARANTINED` und `reasonCode` (a) `PERSISTENCE_UNAVAILABLE`, (b) `PSEUDONYMIZATION_UNAVAILABLE`, (c) `PERSISTENCE_UNAVAILABLE`, (d) `PSEUDONYMIZATION_UNAVAILABLE`, (e) `RECALCULATION_ATTEMPTS_EXHAUSTED`; keine Meldung, keine Ursache, kein Wert (`SPEC-241` Nr. 2 c), `SPEC-236` Nr. 5 und Nr. 8, `SPEC-004` e)) | U (`make test`) | Jeder Ausfall ist `PSEUDONYMIZATION_UNAVAILABLE`; es gilt der Code des ersten Versuchs; bei (e) gilt der Code des vorletzten; immer `RECALCULATION_ATTEMPTS_EXHAUSTED`; allein `UNAVAILABLE` ergibt `PERSISTENCE_UNAVAILABLE`; die Meldung der Ausnahme steht im Ereignis |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `wave-004-kern` ist eröffnet.
[Slice 318](../done/slice-318-schluesselbestand-und-siegelzeile-persistieren.md) liefert Schlüsselbestand
und Siegelzeile. [Slice 317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) bindet
die produktive Speicherung der Formen für die Laufnachweise.
[slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) liegt in
`done/`: Er liefert Port und Adapter der gebundenen aktuellen Tresorlesung nach SPEC-236 Nr. 8 j), an die der Worker
anschließt.
`BackgroundWorkPort` führt den Lauf über den vorhandenen Claim-/Wiederaufnahme-Vertrag.
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) liegt in `done/`: Der Lauf
`PURGE_KEY_FORMS` entfernt auch die je Wert abgelegten Formen und endet erst, wenn `removeForms` für beide Ablagen 0
meldet.
Erledigt am 2026-12-24: Der Operator hat die Frage zum `reasonCode` aus §6 entschieden; `SPEC-241` Nr. 2 c) trägt sie.
Die Baufreigabe für diesen Slice steht noch aus.

**Rückführungen**

- `in-progress` → `next` (Zerlegung): Erfassung des Schlüsselbestands und Siegelzeile brauchen einen gesonderten
  allgemein nutzbaren Lieferwert vor dem Laufpfad.
- `in-progress` → `open` (blockiert): Der notwendige Schlüsselstand-, Objekt- oder Tresorzugang ist am produktiven
  Kernpfad noch nicht bindbar und sein Träger offen.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Port und Worker sind in der Basiskomposition gebunden. Die gezielten Gegenproben und der Gate-Lauf sind grün.
Unabhängiger Review und Verifikation nennen den geprüften Stand. Der Lerneintrag trägt die Übergabe an
[`slice-168`](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md).

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein übernommener Lease-Verlust verdoppelt Fortschritt oder Migrationszählung. **Ausgang:** bei Closure.
- Der beobachtete Abschluss eines Laufs wird mit einem Schlüsselwechsel verwechselt, obwohl seine `sealKeyId`
  die frühere Siegelzeile zeigt. **Ausgang:** bei Closure.
- `removeForms` sucht bei jedem Aufruf zuerst in der Formtabelle des geltenden Stands; sie hat keinen Index auf `key_id`
  (`SPEC-256` Nr. 9), und der Lauf ruft es wiederholt, bis beide Formtabellen leer sind. Die Laufzeit an einem großen
  Bestand ist nicht gemessen. **Ausgang:** bei Closure.
- Welchen `reasonCode` trägt das Laufereignis, wenn der Lauf wegen `TransactionFailed` aus dem Tresor in `QUARANTINED`
  endet? **Ausgang:** entfallen. Der Operator hat am 2026-12-24 entschieden: den Fehlercode des letzten gescheiterten
  Versuchs, hier `PERSISTENCE_UNAVAILABLE` (`SPEC-241` Nr. 2 c)); Zelle M2 in §3 prüft es.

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
Belege): Zugriff auf Lauf und Cursor sowie Form und Wiederholung der `commandId` werden gegen die jeweils geltende
Prüfreihenfolge belegt. `BEO-ALL/benannt-statt-gebaut-ohne-traeger` ist verkörpert; der produktive Worker und die
nachfolgende breite Szenariosuite erscheinen mit getrennten Lieferpunkten.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
