# Slice slice-663: Umfang und Konfiguration einer Zielbindung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), h),
i), j) · [ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Teil A für Teile),
[ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md),
[ADR-0185](../../adr/0185-pruefwert-nach-dem-restore.md)
(ohne Ablösung),
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md)
(ohne `absenceGrants`, Ablösung und Lesesicht),
[ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md) (Merkmal und Teile),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Teile vor der Rückfrage, Felder je Fassung),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ·
[ADR-0226](../../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md) (Teile und Leserecht),
[ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md) (Sperre als Träger der
Angabe),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Feld nach `partField`)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 1 · `SPEC-675` Nr. 1, Nr. 3 und Nr. 5 a), b) · `SPEC-677` Nr. 2 bis 4 und Nr.
7 a) · `SPEC-678` Nr. 1 und Nr. 2 · `SPEC-679` · `ARC-222`, `ARC-223` · `SPEC-681`, `SPEC-682`
(darin `PRV-CT-225`, Form am Feld nach `partField`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Zielbindung umfasst mehrere benannte Teile eines Ziels und eine freigegebene Konfiguration ihres
Connectors; beides ändert sich erst mit der Freigabe durch eine zweite Person, während die geltende Fassung weiterläuft.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil die
angenommenen ADRs ihn zu groß gemacht hätten.

**Reihenfolge:** vor [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md). Er überträgt die Ziele
von `iam` als Teile, und ihre Prüfung auf Überschneidung vergleicht Teile.

**Nachweis eines Nachfolgers:** Die Übergabe der Nachweise aus slice-541 erhält hier `ConnectorProof.successions` mit
`ProvenSuccession`, weil der erste Lauf von `PTC-CT-08` und die erste Regel, die ihn verlangt, hier entstehen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ziele von `iam` (Teile aus `PRV-CT-105`, `PRV-CT-106` und `PTC-CT-13`) —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Der Beleg des Leserechts selbst (`PTC-CT-36`) — geliefert mit
  [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md); hier kommt hinzu, was er für die Teile
  bedeutet.
- `proposed`, `findings` und Bericht —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md), der die Lesesichten baut.
- `accessId` — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); `causes` und `confirmedAt` —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md).
- Nachweis der Transportabsicherung je `configurationDigest` (`PRV-CT-212`) —
  [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (TB-13); hier entsteht der Nachweis je
  Konfiguration.
- Entfernen eines Teils (`PRV-CT-110`) und Ablösung —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md). Bis dahin ist eine Vorlage, der ein bisheriger Teil
  fehlt oder die `leftParts` nennt, `SCHEMA_VALIDATION_FAILED`.
- Das Kennzeichen nach einem Restore bei einer Ablösung (`PRV-CT-105` (d), aus (g) der Restore vor eine Ablösung, aus
  (h) die Ablösungen) — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `PRV-CT-141` für ein `DELETE` mit `absenceGrants` —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md), der die Angabe baut; für `inSync`
  und die Sicht — [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md); für eine
  Ablösung — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Liste nicht nachgewiesener Operationen (`PRV-CT-167`) —
  [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md); Fehlen nach einer anderen
  `connectorVersion` (`PRV-CT-168`) — [slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md).
- Prüfung externer Vertragsmodule — kein Gate dieses Repos sieht sie; die Dokumentation nennt die Bedingungen
  ([ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Teile und Fassungen:** Umfang aus Teilen, Überschneidung je Teil, vorgelegte neben geltender Fassung und
      Schutz der Teile beim Schreiben, auch bei fehlendem Leserecht (TL-1 bis TL-8); die Zellen zu `PRV-CT-34`,
      `PRV-CT-106` bis `PRV-CT-109`, `PRV-CT-111`, `PRV-CT-135`, `PRV-CT-137`, `PRV-CT-141`, `PRV-CT-153`,
      `PRV-CT-157`, `PRV-CT-209`, `PTC-CT-14`, `PTC-CT-16`, `PTC-CT-17` und `PTC-CT-20` sind grün, ihre Mutationen rot.
- [ ] **Konfiguration:** Prüfwert, Nachweise je Wert und Verhalten nach einem Wechsel und nach einem Restore; die Zellen
      zu `PRV-CT-37`, `PRV-CT-105`, `PTC-CT-08` und `PTC-CT-13` sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Umfang aus Teilen, Klassen ohne nachgewiesenes `partsGuarded`, Bedingungen des
      Vertragsmoduls, Bildung des Prüfwerts und die Pflicht, frühere Fassungen der Konfiguration vorzuhalten, stehen in
      der Anwenderdokumentation. Sie sagt auch: Darf das Konto nicht jede Angabe lesen, aus der die Teile folgen, etwa
      an einer Gruppe, steht an allen Ressourcen daran alles still, auch der Entzug; der Zugang bleibt offen und wird
      gemeldet, bis das Recht besteht und eine berechtigte Person jeden Auftrag mit `RESUME` freigibt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682,
      691, 695 und 667 bleiben grün, auch G-1 bis G-3 und G-4 mit der Ausnahme für den Quellsatz `durchstich`. Den
      Übergangsfall „Umfang und Konfiguration bis slice-663“ aus slice-541 ersetzen `PRV-CT-105`, `PRV-CT-106` und
      `PRV-CT-109`, den Lauf `unguardedClasses` aus „Listen des Aufrufers“ (slice-541) `PRV-CT-141`; „Fall → Ziel“ nennt
      beide (`make umzugsbilanz`). Aus „Übrige Nachweise bis zu ihrem Slice“ (slice-839) entfällt der Teil zu
      `PTC-CT-14`.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert die Initialisierung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Vergleich der Teile, Fassungen, Nachweis je `configurationDigest`, Kennzeichen nach einem Restore |
| `blf/ports/blf-provisioning-api/` | update | `ConnectorProof.successions` mit `ProvenSuccession`; sonst die Beschreibung der Angaben, deren Datentypen seit slice-824 und slice-541 stehen |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-08` für zwei Konfigurationen einer Umsetzung, `PTC-CT-13`, `PTC-CT-14`, `PTC-CT-16`, Klasse in `unguardedClasses` aus `PTC-CT-17`, Kopie in einem anderen Teil aus `PTC-CT-20`; Bildung von `successions` aus `PTC-CT-08` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-105` bis `PRV-CT-109`, `PRV-CT-111` und `PRV-CT-141` ohne die Teilfälle späterer Slices, Teilfälle aus `PRV-CT-34`, `PRV-CT-37`, `PRV-CT-135`, `PRV-CT-137`, `PRV-CT-153`, `PRV-CT-157` und `PRV-CT-209` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/eigenen-adapter-schreiben.md` | update | dritter Liefer-Punkt |
| `referenzanwendung/src/durchstich/` | update | Träger P: Teilfälle aus `PRV-CT-135` und `PRV-CT-137` |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`.
Träger P sind dieselben Fälle an PostgreSQL als E2E aus `referenzanwendung/` hinter `make e2e-embedded` (`SPEC-682`).
Sagt eine Zelle nichts anderes, ist `partsGuarded` für jede Klasse mit `partField` nachgewiesen (Vorspann von
`SPEC-682`).

**Bau-Zellen zu den Teilen einer Zielbindung und zur neuen Fassung** (`SPEC-675` Nr. 1, Nr. 3 und Nr. 5, `SPEC-678`,
`SPEC-679`; [ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md)). Der Teil von `iam` liegt in slice-660,
`proposed` in slice-656, `accessId` in slice-657, `peerTrust` in slice-720 und slice-725, `causes` und `confirmedAt`
in slice-658, die vorgelegte Nachfolgerin in slice-659.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Form des Umfangs | B, `PRV-CT-106` | Jede unzulässige Form ist `SCHEMA_VALIDATION_FAILED`, genau an der Grenze gelingt; `*` gilt wörtlich; andere Reihenfolge ergibt dieselbe Ablage | je Regel: Prüfung fehlt; Muster ausgewertet |
| Überschneidung | B, `PRV-CT-106` | Gegen einen anderen Mandanten und eine andere Fachdomäne: letzter Teil gleich, Alias, enthaltend, enthalten, ohne Aussage: `BINDING_OVERLAP` ohne Namen; getrennt nach Aussage je Art gelingt | Allein der erste Teil verglichen; ohne Aussage getrennt |
| Aussage je Art | B, `PRV-CT-106` | Verletzte Form ist `SCHEMA_VALIDATION_FAILED`; Aliasse neben der Aussage und `Prod` gegen `prod` ohne Form sind `BINDING_OVERLAP` | Aussage je Art geht einem Alias vor; Aussage ohne Form trennt |
| Gleichzeitige Freigabe | B, `PRV-CT-106` | Zwei Freigaben mit gemeinsamem Teil: eine gelingt | Prüfung ohne Sperre |
| Teilbaum und Alias über Mandanten | B und P, `PRV-CT-135` | Zwei gleichzeitige Freigaben in zwei Mandanten, je eigener Lauf mit einem Teil im Teilbaum des anderen und mit einem Alias: genau eine wird `ACTIVE`, die andere ist `BINDING_OVERLAP`, bleibt `PROPOSED` und schreibt nicht | Vergleich allein auf Gleichheit; ein Eintrag unter einem Alias wird nicht gelesen |
| Allein vorgelegter Teil | B und P, `PRV-CT-137` | A legt neben der geltenden Fassung eine mit dem weiteren Teil p3 vor: p3 ist frei, eine Freigabe von B in p3 gelingt; die Freigabe der Fassung von A ist danach `BINDING_OVERLAP`, die geltende bleibt | Eine vorgelegte Fassung erhält Einträge |
| Teil im Ziel außerhalb | B, `PRV-CT-107` | Erweiterung, `REMOVE_MEMBER` und `DELETE` ohne Aufruf, `QUARANTINED` mit `FIELD_NOT_MANAGED`, die beiden letzten gemeldet; nach Entfall und `RESUME` `VERIFIED` | Nur die Teile des Solls geprüft; einschränkende Operation übergeht die Prüfung; Entzug nicht gemeldet |
| Wiederaufnahme bei fremdem Teil | B, `PRV-CT-209`, Schutzgrund | Entzug mit `FIELD_NOT_MANAGED` in `QUARANTINED`, der fremde Teil besteht fort, `RESUME`: angenommen, kein Schreibaufruf, erneut `QUARANTINED` | `RESUME` überspringt eine Prüfung nach `SPEC-677` Nr. 2 |
| Teile nicht bestimmbar | B, `PRV-CT-107` | Feld fehlt oder Verhältnis unbekannt: `WRITE_LOCKED`; leere Liste mit Soll in p1 gelingt; Anlage ohne nachgewiesene Bestimmung `CAPABILITY_MISSING` ohne Aufruf | Fehlendes Feld gilt als leer |
| Abweisung durch den Connector | B, `PRV-CT-107` | `FIELD_NOT_MANAGED` bzw. `WRITE_LOCKED`: `QUARANTINED` mit diesem Code, beim Umhängen gemeldet | Abweisung gilt als vorübergehend |
| Bedarf außerhalb | B, `PRV-CT-107` | Wechsel von p1 nach p2 gelingt; Bedarf mit p9 `FIELD_NOT_MANAGED`, fachliche Änderung zurückgerollt | Erfassung prüft Teile nicht |
| Nicht lesbarer Teil | B, `PRV-CT-108` | Lauf `INCOMPLETE`, nichts abwesend oder verwaist, keine Entfernung; danach lesbar `COMPLETE` | Nicht lesbarer Teil übersprungen |
| Geltende neben vorgelegter | B, `PRV-CT-109` | `state`, `version` und Umfang gelten weiter, Entzug und Erweiterung `VERIFIED`, Bedarf im neuen Teil abgewiesen; gleiche Person `FOUR_EYES_VIOLATION` | Vorlage setzt die Bindung auf `PROPOSED` |
| Freigabe zwischen zwei Aufrufen | B, `PRV-CT-109` | Zweiter Aufruf nicht mit alter Session, `attempts` gleich, danach `VERIFIED`; `bindingId`, `resourceId`, Eigentum und Schreibsperre gleich. Ebenso bei allein geändertem `configurationDigest` | Alte Session behalten |
| Stände der Fassungen | B, `PRV-CT-109` | Ersetzte, mit dem Inhalt der geltenden verworfene und nach `blockBinding` oder Versionssperre entfallene Vorlage: Freigabe `OBJECT_VERSION_CONFLICT`, keine `version` doppelt; danach gelingt eine neue. Geänderte Klasse `SCHEMA_VALIDATION_FAILED` | Vorlage überdauert die Sperre; Vorlage verlangt den höchsten statt den geltenden Stand |
| Restore und Schweigen | B, `PRV-CT-111` | Restore vor die Freigabe eines Teils: Umfang der Sicherung gilt, Entzug läuft, Erweiterung `HELD`. Kein Name eines Teils in Audit, Fehlern, Logs und Metriken der Fälle dieses Slice; der Datensatz je `version` zeigt ihre Teile | Audit nennt einen Teil |
| Teile am Connector | Connector-Vertrag am Fake-Connector, `PTC-CT-14` | Wie in `SPEC-682`: je Teil eigene `externalKey`, `UNREADABLE` ohne Leserecht, Teil außerhalb genannt, Anlage und Wechsel mit p9 `REJECTED` ohne schreibenden Aufruf. Die Läufe (a) bis (d) und ihre Gegenprobe: TL-1 bis TL-7 | `externalKey` ohne Teil; Teile bei der Anlage nicht geprüft; Teile außerhalb weggelassen; nicht lesbarer Teil übersprungen |
| Teil eines nicht geführten Objekts | B, Zusatz nach `SPEC-679` Nr. 1 | Ein nicht geführtes Objekt berührt einen Teil außerhalb der Bindung, eigener Lauf: Seine Teile sind nicht bestimmbar. Es zählt in `withheld` und ist nicht genannt | Objekt genannt; unbestimmbare Teile gelten als Teile der Bindung |
| Merkmal und anderer Teil | Connector-Vertrag am Fake-Connector, `PTC-CT-20` | Kopie des eigenen Objekts samt Merkmal in einem anderen Teil: `ownershipMarker` leer in `list` und `read`; das eigene Objekt bleibt wahr | Merkmal ohne den Teil mit der Adresse verglichen |
| Fassung ohne Nachweis des Merkmals | B, `PRV-CT-153` | Befund `OWN` und Löschfreigabe, danach eine neue Fassung mit einer Umsetzung ohne `PTC-CT-20`: kein Aufruf, `OWNERSHIP_MISSING` | `PTC-CT-20` allein im Bestandslauf geprüft |
| Entfallender Teil bis slice-659 | B, Übergangsfall ohne Kennung | Vorlage ohne einen bisherigen Teil und Vorlage mit `leftParts`: `SCHEMA_VALIDATION_FAILED`, geltende Fassung unverändert. In slice-659 ersetzt `PRV-CT-110` den Fall | Vorlage angenommen |

Das Feld nach `partField` hat den Typ `TEXT`; mit mehreren Teilen je Bedarf ist es `UNION`. Fehlt es im Lesen, sind die
Teile nicht bestimmbar: Das ist die Ausnahme in `SPEC-675` Nr. 1 von der Regel, dass ein fehlendes Feld leer ist; „Teile
nicht bestimmbar“ schützt sie.

**Bau-Zellen zum Schutz der Teile beim Schreiben** (`SPEC-675` Nr. 3 und Nr. 5 a), b), `SPEC-677` Nr. 2 e), Nr. 4 und
Nr. 7 a), `SPEC-678` Nr. 1 und Nr. 2; [ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md),
[ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md) Nr. 1).
k1 ist eine Klasse mit, k2 eine ohne Nachweis für `partsGuarded`, beide mit `partField`. Die Bindung führt eine
Fachdomäne mit `RestoreHold`; für `iam` ist die Liste leer (slice-660, U-49), deshalb liegt der gemischte Auftrag hier.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Liste der Vorlage | B, `PRV-CT-141` | `unguardedClasses` nennt allein k2, auch wenn der Aufrufer anderes angibt. Je eigener Lauf: Der Deskriptor nennt wahr, bestanden ist nur `PTC-CT-14` bzw. nur `PTC-CT-16`: genannt | Liste des Aufrufers übernommen; Behauptung zählt ohne `PTC-CT-14`; sie zählt ohne `PTC-CT-16` |
| Schreiben an k1 und k2 | B, `PRV-CT-141` | An k1 laufen alle Operationen. An k2 laufen `REMOVE_MEMBER` und das einschränkende `DELETE` mit Löschfreigabe; Anlage, Erweiterung und neutrale Änderung sind je `CAPABILITY_MISSING` ohne Aufruf | je Anlage, Erweiterung und neutrale Änderung: läuft an k2; Entzug an k2 abgewiesen |
| Gemischter Auftrag | B, `PRV-CT-141` | An k2: Der Entzug ist gesendet und verifiziert, danach `QUARANTINED` mit `CAPABILITY_MISSING` | Auch der Entzug des gemischten Auftrags abgewiesen; Erweiterung gesendet |
| Geheimes Listenfeld | B, `PRV-CT-141` | Feld mit `UNION`, `secret` und `grants` an k2, ein Eintrag entfällt: `CAPABILITY_MISSING` ohne Aufruf und je `desiredVersion` genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED` ohne Wert, auch ohne Schutzmaßnahme (`SPEC-677` Nr. 7 a)) | Die Meldung hängt allein an den Sperren für Erweiterungen; je Versuch gemeldet |
| Erstübernahme | B, `PRV-CT-141` | `adopt` an k2 ist `CAPABILITY_MISSING`, kein Auftrag und keine Übernahmeabsicht. Eine offene Übernahme mit einem zu entfernenden und einem hinzuzufügenden Mitglied, danach nennt eine neue Fassung die Klasse: kein Aufruf, `QUARANTINED` mit `CAPABILITY_MISSING` | `adopt` legt den Auftrag an; das Entfernen der Übernahme wird gesendet |
| Nachweis entfällt | B, `PRV-CT-141` | Zwischen Vorlage und Freigabe entfällt der Nachweis für k1: `CAPABILITY_MISSING`, die geltende Fassung ist unverändert | Freigabe prüft den Nachweis nicht erneut |
| Nachweis kommt hinzu | B, `PRV-CT-141` | Nach der Freigabe kommt der Nachweis für k2 hinzu: Die sonst gleiche Vorlage ist eine neue Fassung mit leerer Liste; nach ihrer Freigabe läuft die Anlage. Kommt er zwischen Vorlage und Freigabe hinzu, gelingt die Freigabe (Zusatz nach `SPEC-675` Nr. 5 b)) | Geänderte Liste gilt als gleicher Inhalt; genannte Klasse mit Nachweis hindert die Freigabe |
| Fremder Teil nach dem Entzug | B, `PRV-CT-141` | Während eines `REMOVE_MEMBER` an k2 erscheint ein fremder Teil: Das Lesen danach bestätigt den Auftrag, eine Meldung `FIELD_NOT_MANAGED` ohne Namen, der nächste Auftrag ohne Aufruf. `inSync` prüft slice-656 | Danach gelesener fremder Teil nicht gemeldet; Meldung nennt den Teil |
| Angabe wahr | Connector-Vertrag am Fake-Connector, `PTC-CT-16` | Je Operation der Beschreibung samt Anlage und `DELETE` kommt der fremde Teil nach dem Lesen des Connectors und vor der Wirkung hinzu: Ziel unverändert, `REJECTED` oder `RETRYABLE`, nie `APPLIED` oder `UNKNOWN`. Steht der Teil in der Adresse: Er lässt sich nicht ändern, oder es entsteht eine andere Ressource, und die geschriebene liegt in der Bindung | Allein der Versionsstand der Ressource abgesichert, nicht die Gruppe; Anlage ohne Absicherung; `DELETE` ohne Absicherung; greifende Absicherung meldet `UNKNOWN` |
| Sperre trägt die Angabe | Connector-Vertrag am Fake-Connector, `PTC-CT-16` | Der Connector liest die Teile unter einer Sperre. Je Operation der Beschreibung samt Anlage und `DELETE` versucht der Test zwischen diesem Lesen und der Wirkung über jeden Schreibweg des Ziels und mit einer zweiten Sitzung desselben Kontos, den fremden Teil zuzuordnen: Das Ziel weist jeden Versuch ab, `APPLIED` | Teile vor der Sperre gelesen; die Sperre lässt einen Schreibweg offen; sie lässt das eigene Konto zu |
| Sperre von einem anderen beendet | Connector-Vertrag am Fake-Connector, `PTC-CT-16`, eigener Lauf | Ein anderer beendet die Sperre in dieser Zeit und ordnet dann den fremden Teil zu: Die Ressource bleibt sonst unverändert, nie `APPLIED`. Kann am Ziel niemand sonst die Sperre beenden, entfällt der Lauf mit diesem Grund | Nach verlorener Sperre übernommen; Lauf entfällt, obwohl ein anderer die Sperre beenden kann |
| Klasse in der Liste | Connector-Vertrag am Fake-Connector, `PTC-CT-16` | Bei jeder Angabe des Deskriptors kommt der fremde Teil nach dem `read` der Bibliothek und vor `apply` hinzu: `REJECTED` mit `FIELD_NOT_MANAGED`; Lesen in `apply` vorübergehend gestört: `RETRYABLE`; je kein schreibender Zielaufruf | Bei Angabe falsch vor einem Entzug nicht gelesen; vor einem `DELETE` nicht gelesen; bei Angabe wahr trotz Eintrag nicht gelesen; gestörtes Lesen übergangen |
| Teile vor der Rückfrage | Connector-Vertrag am Fake-Connector, `PTC-CT-17` | Klasse in `unguardedClasses`: Das Lesen der Teile liegt vor `beforeWrite`, zwischen `PROCEED` und Senden kein Zielaufruf. Damit ist `PTC-CT-17` vollständig, und der Bericht führt ihn (X-34 aus slice-733) | Fake-Connector liest die Teile nach `PROCEED` |
| Fassung mit nicht belegtem Feld | B, `PRV-CT-157` | Neue Fassung einer `ACTIVE`-Bindung mit einem Feld, das der Deskriptor nicht nennt bzw. das ohne bestandenen `PTC-CT-01` ist: `CAPABILITY_MISSING`, die geltende Fassung ist unverändert und läuft weiter | Abgewiesene Freigabe ersetzt oder sperrt die geltende Fassung |
| Beobachtetes `partField` | B, `PRV-CT-157` | Klasse mit beobachtetem `partField` (Beleg `PTC-CT-14`) und einem nur bei der Anlage gesetzten Feld (Beleg `PTC-CT-01`): `ACTIVE`; ohne `PTC-CT-14`: `CAPABILITY_MISSING` | Freigabe verlangt auch für ein beobachtetes Feld `PTC-CT-01`; `partField` ohne Beleg freigegeben |
| Mangel der Konfiguration beim Schreiben | B, Zusatz nach `SPEC-677` Nr. 9 b) | `apply` endet `RETRYABLE` mit `CONNECTOR_CONFIGURATION_INVALID`: Folge nach `SPEC-677` Nr. 2 a) 4., nicht nach X-6 (slice-678) | Gilt wie jedes andere `RETRYABLE` |

**Bau-Zellen zu Teilen und Leserecht** (`SPEC-678` Nr. 1, „Teile und Leserecht“;
[ADR-0226](../../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md)). Die Bindung umfasst p1; k1 und k2 wie
oben. Der Beleg entsteht in slice-681; das Ziel des Fake-Connectors verschweigt hier auch Teile einer Gruppe, die eine
Ressource nennt.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| TL-1 Teil der Gruppe verschwiegen | Connector-Vertrag am Fake-Connector, `PTC-CT-14` (a); Angabe der Teile aus `PTC-CT-36` (e) | Die Gruppe hat p1 und p9, das Ziel zeigt dem Konto allein p1. Anlage an ihr, Wechsel auf sie und an k2 jede weitere Operation, auch `REMOVE_MEMBER` und `DELETE`: `REJECTED` mit `WRITE_LOCKED` und Grund, kein schreibender Zielaufruf. `read` und die Seite von `list` zu einer Ressource, die sie nennt, sind `UNREADABLE` | Eine Gruppe, die allein p1 zeigt, gilt als bestimmt; Beleg allein für die Ressource, nicht für die Gruppe geprüft; Entzug gesendet; `DELETE` gesendet (je eine) |
| TL-2 Beide Belege fehlen | Connector-Vertrag am Fake-Connector, `PTC-CT-14` (a), Lauf mit zwei Mitgliedern | Wie TL-1 an k2; von zwei zu entfernenden Mitgliedern verschweigt das Ziel eines: nichts gesendet, `WRITE_LOCKED` | Das sichtbare Mitglied wird entfernt; Ergebnis `CONNECTOR_PERMANENT_FAILURE` |
| TL-3 Gruppe verschwiegen | Connector-Vertrag am Fake-Connector, `PTC-CT-14` (b) | Das Ziel verschweigt die ganze Gruppe: Ergebnisse wie TL-1 | Verschwiegene Gruppe gilt als „betrifft keinen Teil“ |
| TL-4 Recht wechselt | Connector-Vertrag am Fake-Connector, `PTC-CT-14` (c) | Connector mit Abfrage davor und danach, das Leserecht auf p9 wechselt dazwischen: `read` und die Seite `UNREADABLE`, die Operationen `RETRYABLE` oder `REJECTED`, kein schreibender Zielaufruf. Code als Zusatz nach `SPEC-678` Nr. 1: `CONNECTOR_RETRYABLE` | Rechte allein vor dem Lesen abgefragt; verschiedene Antworten ergeben `WRITE_LOCKED` |
| TL-5 Lesen abgewiesen | Connector-Vertrag am Fake-Connector, `PTC-CT-14` (d) | Das Ziel weist das Lesen der Gruppe mangels Recht ab: Ergebnisse wie TL-1. Vorübergehend gestörtes Lesen bleibt `RETRYABLE` (Zelle „Klasse in der Liste“) | Abweisung mangels Recht gilt als `RETRYABLE` |
| TL-6 Gegenprobe | Connector-Vertrag am Fake-Connector, `PTC-CT-14`, Gegenprobe; verschwiegener neben gezeigtem Teil als Zusatz nach `SPEC-678` Nr. 1 | Volles Leserecht: mit p1 und p9 `FIELD_NOT_MANAGED`, allein mit p1 gelingt jede Operation. Eigener Lauf, das Ziel zeigt p9 und verschweigt p8: ebenso `FIELD_NOT_MANAGED` | Connector meldet immer `WRITE_LOCKED`; ein gezeigter fremder Teil tritt hinter den fehlenden Beleg zurück |
| TL-7 Teile nicht zu bestimmen | Connector-Vertrag am Fake-Connector, Zusatz nach `SPEC-678` Nr. 1 | k1, `partsGuarded` nachgewiesen; das Recht auf die Gruppe entfällt nach dem `read` der Bibliothek: Ein `REMOVE_MEMBER`, das die Teile nicht ändert, endet nicht wegen der Teile mit `WRITE_LOCKED`; für das Mitglied gilt „Belegtes Leserecht“ | Teile vor jedem Schreiben auch an einer Klasse außerhalb der Liste verlangt |
| TL-8 Abgewiesener Entzug | B, `PRV-CT-141` | Der Connector weist an k2 ein `REMOVE_MEMBER` mit `WRITE_LOCKED` ab: `QUARANTINED` mit diesem Code, eine Meldung `PROTECTIVE_MEASURE_BLOCKED`, der Entzug bleibt geschuldet. `inSync` prüft slice-656 | Bibliothek meldet den abgewiesenen Entzug nicht; sie wiederholt ihn; er gilt als erledigt |

| Satz oder Zeile | Zelle oder Ausnahme mit Grund |
|---|---|
| Teile bestimmt allein mit Beleg für jede Angabe, auch an einem anderen Objekt; `read` und `list` | TL-1, TL-3 |
| Kein schreibender Aufruf; `WRITE_LOCKED`, bei verschiedenen Antworten `RETRYABLE` | TL-1, TL-3, TL-5; TL-4 |
| Gezeigter fremder Teil: `FIELD_NOT_MANAGED` | TL-6 |
| Wann die Teile zu bestimmen sind | TL-1: Anlage, Wechsel, jedes Schreiben an k2; sonst nicht: TL-7. Stehen die Teile selbst in der Operation, prüft sie „Teil im Ziel außerhalb“ und „Bedarf außerhalb“ |
| Vorrang vor „Belegtes Leserecht“ | TL-2 |
| `iam` ausgenommen | [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); ob dort etwas gelten soll, klärt [slice-730](slice-730-verschwiegenes-beim-lesen-von-iam-zielen-festlegen.md) |
| Fitness Function [ADR-0226](../../adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md), `make contract-test` | `PTC-CT-14` (a): TL-1, TL-2 · (b): TL-3 · (c): TL-4 · (d): TL-5; `PRV-CT-141`: TL-8, der Lauf liest den Bericht aus `make test` |

**Bau-Zellen zur Konfiguration des Connectors** (`SPEC-674` Nr. 1, `SPEC-675` Nr. 3 b) und Nr. 5 b), `SPEC-678` Nr. 1
und Nr. 2; [ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md)). Befund in Lesesicht und
Bericht prüft slice-656, `accessId` slice-657, `iam` slice-660.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Prüfwert | Connector-Vertrag am Fake-Connector, `PTC-CT-13` | Fehlende, nicht erreichbare, unter gleichem Wert veränderte Konfiguration und Bindung ohne Wert: `CONNECTOR_CONFIGURATION_INVALID` ohne Zielaufruf; andere Adresse in der Konfiguration ohne Wirkung; Ausfall nach dem ersten Zielaufruf nie `RETRYABLE` | Adresse aus der Konfiguration; Name statt SHA-256; Schlüssel und Werte ohne Trennung aneinandergehängt; `RETRYABLE` nach einem Teilschritt |
| Nachweis je Konfiguration | B, `PRV-CT-105` | Zwei Bindungen mit verschiedenen Werten: je Session der eigene, Garantien je Wert; falsche Form `SCHEMA_VALIDATION_FAILED` | Nachweise allein nach `connectorVersion` |
| Freigabe eines anderen Werts | B, `PRV-CT-105` | Ohne Nachweis oder ohne `PTC-CT-08` für das Paar, auch von leer zu einem Wert: `CAPABILITY_MISSING`, die geltende Fassung führt den Entzug aus. Bis zur Freigabe gilt der alte, danach der neue Wert | Freigabe ohne `PTC-CT-08`; Vorlage sperrt die geltende |
| Paar zweier Konfigurationen | Connector-Vertrag am Fake-Connector, `PTC-CT-08` | Die neue Konfiguration liest dieselbe stabile Zielkennung, dieselben Feldwerte und Mitglieder; für einen Rückwechsel nach Restore auch umgekehrt; ebenso bei gleichem Wert unter einer neuen Umsetzung. Liest die frühere an einem Objekt `ownershipMarker` wahr, auch bei einem Merkmal einer noch früheren, liest die neue es ebenso, außer sie unterstützt keine Merkmale; für den Rückwechsel auch umgekehrt. Das Paar einer Ablösung trägt slice-659 | Merkmal der früheren Umsetzung nicht erkannt; andere Schreibweise der Mitglieder; Rückwechsel ohne eigenen Nachweis |
| Abwesenheit nach dem Wechsel | B, `PRV-CT-105` | `ABSENT` erfüllt keinen Entzug und legt nichts an, bis ein `FOUND` vorliegt, auch bei einer gesendeten, unbeantworteten Anlage. Mit `RETRYABLE` beantwortete und nie gesendete Anlagen laufen | `ABSENT` zählt sofort; mehrdeutig auch für nie Angelegtes; unbeantwortet gilt als nie gesendet; abgewiesene Anlage bleibt mehrdeutig |
| Zwei Instanzen | B, `PRV-CT-105` | Instanz ohne Nachweis oder mit `CONNECTOR_CONFIGURATION_INVALID`, bei `read` und `apply`: `RETRYABLE`, `attempts` gleich, keine Sperre; die andere führt aus. Meldet erst der zweite Aufruf den Code nach `UNKNOWN`, bleiben Schreibsperre und Kontext | Fehlender Nachweis endet `QUARANTINED`; nicht verwendbare Konfiguration gilt als mehrdeutig |
| Grenze der Spätwirkung | B, `PRV-CT-105` | Deskriptor 10 s, Nachweis 60 s: gesperrt bis 60 s nach dem Ende, auch nach Freigabe eines Werts mit 10 s | Grenze aus dem Deskriptor; neue Grenze gilt für den alten Aufruf |
| Version und Wert zugleich | B, `PRV-CT-105` | Erneute Vorlage der gesperrten Bindung gelingt; Rückwechsel als neue Fassung | Erneute Vorlage weist den anderen Wert ab |
| Trennung und Garantie im Bestand | B, `PRV-CT-34`, `PRV-CT-37` | Nachgewiesene Trennung nach Teilen lässt die Freigabe zu; eine allein für eine andere Konfiguration belegte Operation ist `CAPABILITY_MISSING`, eine solche Garantie `NONE` | Trennung je Endpunkt statt je Teil; Nachweis ohne Konfiguration geprüft |

**Bau-Zellen zum Stand nach einem Restore** (`SPEC-675` Nr. 3 b), `SPEC-677` Nr. 2 a) 4. und Nr. 3 f), `SPEC-678` Nr. 2;
[ADR-0185](../../adr/0185-pruefwert-nach-dem-restore.md)).
D1 ist der wiederhergestellte Stand, D2 der spätere, D1 → D2 ist belegt; „wartet“ heißt: nichts gesendet, was der
geltende Stand nicht zeigt, und nicht `VERIFIED`. Befund in Lesesicht und Bericht prüft slice-656, die Ablösung
slice-659.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Restore auf früheren Wert | B, `PRV-CT-105` | Der Entzug eines Objekts, das der frühere Wert nicht zeigt, wartet mit `CAPABILITY_MISSING`: nichts gesendet, nicht `VERIFIED`, keine Anlage, kein Bestandslauf; auch nach Freigabe des mittleren von drei Werten; nach der des spätesten `VERIFIED`. Umkehrung belegt oder Rückwechsel vor der Sicherung: Er läuft sofort | Späterer Wert nicht beachtet; allein der nächste Wert zählt |
| Dritter Stand | B, `PRV-CT-105` (a) | D3, allein gegen D1 belegt, je als neue Fassung und als erneute Vorlage einer gesperrten Bindung freigegeben: Der Entzug wartet; mit nachgeliefertem D2 → D3 läuft er ohne neue Freigabe | Verglichen wird mit den vom geltenden statt vom wiederhergestellten Stand aus erreichbaren |
| Wiederhergestellter Stand zählt | B, `PRV-CT-105` (b) | D2 → D4 belegt, D1 → D4 nicht, das Objekt entstand unter D1: Die Freigabe von D4 gelingt, der Entzug wartet | Der wiederhergestellte Stand selbst wird nicht verglichen; eine Kette von Nachweisen genügt |
| Laufender Stand bleibt | B, `PRV-CT-105` (b), eigener Lauf | D2 läuft, die Restore-Sperre ist freigegeben, D2 → D5 kommt hinzu, Initialisierung mit derselben Angabe: D2 läuft weiter, die Freigabe von D5 ist `CAPABILITY_MISSING` | Ein danach gelieferter Nachweis ergänzt die Liste; Wechsel von einem laufenden auf einen wartenden Stand ist möglich |
| Weg zurück | B, `PRV-CT-105` (c) | Von wartendem D3 ohne Nachweis zurück auf D1 bzw. D2: Die Freigabe gelingt; mit D1 wartet er, mit D2 läuft er | Der Rückweg verlangt den Nachweis vom geltenden Stand aus |
| Bestätigung | B, `PRV-CT-105` (e) | Neue Fassung mit D1 und einem weiteren Teil: Er wartet; nach unveränderter erneuter Vorlage und Freigabe liest er und ist `VERIFIED` | Jede Fassung mit gleichem Wert beendet das Kennzeichen; die Bestätigung vergleicht auch `version` oder `proposedBy` |
| Zweiter Restore | B, `PRV-CT-105` (f), erster Lauf | Sicherung mit Kennzeichen, danach D6 freigegeben, zweiter Restore: Er wartet allein wegen D2; eine schon vor dem Restore vorgelegte Fassung mit D3 beendet das nicht; mit D2 → D3 läuft er | Ein zweiter Restore streicht festgehaltene Stände; eine beim Restore schon vorgelegte Fassung bestätigt |
| Stand über einen festgehaltenen | B, `PRV-CT-105` (f), zweiter Lauf | Nach der Sicherung D2 und D5 freigegeben, Objekt unter D5; Restore, D2 → D3 nachgeliefert: Er wartet wegen D5 | Gesucht wird allein vom geltenden Stand aus |
| Nachweis fehlt beim Restore | B, `PRV-CT-105` (f), dritter Lauf | Der Logeintrag nennt D5 nicht. Danach ein Start ohne Angabe, dann einer mit dem Nachweis und derselben Angabe, noch vor der Freigabe der Restore-Sperre: Er nennt D5, und der Entzug wartet. Die Zuordnungen, bis slice-657 der Zugang aus der Testquelle, kommen erst nach dem letzten Start; sonst liefe der Entzug vorher | Die wiederholte Initialisierung ergänzt nichts; ein Start ohne Angabe beendet das Ergänzen; der Logeintrag fehlt |
| Wechsel allein der Umsetzung | B, `PRV-CT-105` (g), letzter Satz | Neue Fassung allein mit anderer `connectorId` ohne Nachweis: `CAPABILITY_MISSING` | Ein Wechsel allein der `connectorId` verlangt keinen Nachweis |
| Nie freigegebene Bindung | B, `PRV-CT-105` (h) | Ihre alte Vorlage, nach dem Restore freigegeben, wartet bis zur Bestätigung; eine nach dem Restore neu vorgelegte wartet nach der Freigabe nicht | Nie freigegeben macht das Kennzeichen nicht unbestimmt; die erste Freigabe einer neuen Vorlage beendet es nicht |
| Entzug während des Wartens | B, `PRV-CT-105` (i), erster Lauf | D1 zeigt a, b nicht: a einmal entzogen, für b nichts gesendet; `RECONCILING` über mehr als `PROVISIONING_MAX_READ_RETRIES` Lesungen, ein `ADD_MEMBER` wartet; ein wieder erscheinendes a wird erneut entzogen. Nach der Freigabe von D2 wird b entzogen, danach `VERIFIED` | Der Entzug wartet ganz; der Entzug wird vor dem Beleg `VERIFIED` |
| Löschen während des Wartens | B, `PRV-CT-105` (i), zweiter Lauf | `DELETE` gesendet, nicht `VERIFIED`; nach der Freigabe von D2 und `ABSENT` `VERIFIED`, nicht `QUARANTINED` | Eine während des Wartens gelöschte Ressource bleibt unter dem neuen Stand mehrdeutig |
| Warten und offene Frist | B, `PRV-CT-105` (i), dritter Lauf | Offener `ADD_MEMBER` unter D1, Frist 10 Minuten: Der Entzug wird gesendet und ist erst `VERIFIED`, wenn Beleg und Ende der Frist da sind, in beiden Reihenfolgen | Nach dem Beleg wird die Frist nicht mehr beachtet; nach der Frist wird der Beleg nicht mehr beachtet |
| Kein Lesen für Gelöschtes | B, Zusatz nach `SPEC-679` Nr. 4 e) | Das Quellobjekt ist gelöscht, ein Aufruf ungeklärt oder die Anlage der Sicherung offen: Solange die Bindung wartet, liest der Arbeitslauf nicht, und nichts gilt als geklärt; danach liest er spätestens nach einer Höchstwartezeit | Der Arbeitslauf liest unter dem wartenden Stand, und die Ressource entfällt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Umfang der Bindung | `target` · ein Teil · mehrere; im Ziel innerhalb · außerhalb · nicht bestimmbar · nicht lesbar |
| Träger der Angabe | Adresse · Transaktion · Sperre; Sperre besteht bis zur Wirkung · von einem anderen beendet |
| Nachweis für `partsGuarded` | vorhanden · fehlt · behauptet ohne `PTC-CT-14` · ohne `PTC-CT-16` · entfällt vor · kommt vor · kommt nach der Freigabe |
| Operation an einer Klasse ohne Nachweis | Anlage · erweiternd · neutral · einschränkend · `DELETE` · gemischt · neue · offene Erstübernahme |
| Fremder Teil im Ziel | keiner · vor dem `read` · zwischen `read` und `apply` · zwischen Lesen des Connectors und Wirkung · nach dem Entzug |
| Leserecht auf die Angabe der Teile | voll · Teil der Gruppe · ganze Gruppe verschwiegen · abgewiesen · wechselt während des Belegs; allein · neben einem verschwiegenen Mitglied · neben einem gezeigten fremden Teil |
| Fassung der Bindung | allein geltende · daneben vorgelegte · ersetzt · entfallen |
| Konfiguration | keine · freigegebener Wert · anderer Wert mit · ohne Nachweis · früherer Wert nach Restore |
| Kennzeichen nach einem Restore | keines · geltender Stand für alle festgehaltenen belegt · einer fehlt · unbestimmt; nach einem · nach zwei Restores; bestätigt |
| Auftrag während des Wartens | Entzug, Inhalt gezeigt · nicht gezeigt · `DELETE` · erweiternd · neutral; ohne · mit offener Frist |
| Zustand der Bindung bei der Vorlage | `PROPOSED` · `ACTIVE` · `BLOCKED` |
| Aufruf bei der Freigabe | keiner · gesendet und unbeantwortet · Ausgang unbekannt |
| Andere Bindung in einem Teil | keine · allein vorgelegte Fassung · freigegeben; im selben · in einem anderen Mandanten; gleicher Teil · Teilbaum · Alias |
| Instanzen | eine · zwei, eine ohne Nachweis oder ohne Konfiguration |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md) liegt
in `done/`, nach der Reihenfolge der Welle also auch
[slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) mit dem Beleg des Leserechts, auf dem TL-1
bis TL-7 aufbauen. [ADR-0185](../../adr/0185-pruefwert-nach-dem-restore.md) ist angenommen, ihr Text steht
gegengelesen in der Spezifikation ([Gegenlesen der
Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0180-0181-0182-0185-review.md)); damit ist F-1 aus dem [Review
der früheren Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0175-0176-0177-0179-review.md) behoben.
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md) ist angenommen, ihr Text steht in der Spezifikation. Ein
Reviewer hat die Zellen zu `PRV-CT-141` und `PTC-CT-16` gegen sie gelesen; der Bericht liegt unter `docs/reviews/`.
Dasselbe gilt für TL-1 bis TL-8 und für die beiden Zellen zur Sperre
([ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md)); sie sind noch ungeprüft. Kein Slice in `in-progress/`
nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-683](slice-683-anfangsgeheimnis-bei-der-anlage.md) beginnt; kein Release der Bibliothek vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Teile und Konfiguration gehen nicht in einem Review durch;
  dann geht der zweite Liefer-Punkt in einen eigenen Slice. Ist allein der erste zu groß, bilden TL-1 bis TL-8 einen
  eigenen Slice direkt danach, in `done/` vor slice-683.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Verlangt der Bau eine Änderung an den Datentypen aus slice-824 oder slice-541, ändert sich der Signaturstand ein
  zweites Mal. Vor dem ersten Release ist das zulässig; die Closure nennt die Änderung. — **Ausgang:** bei der
  Closure.
- Umfang: Mit den Zellen zum Stand nach einem Restore wächst der zweite Liefer-Punkt, mit denen zum Schutz der Teile
  und zum Leserecht der erste. Trägt er vor `next/` nicht, ist die Naht zwischen Teilen und Konfiguration (§4). —
  **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md); die Treffer aus
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) §6 und §8 gelten auch hier.

Alle berührten Sub-Areas GF.
