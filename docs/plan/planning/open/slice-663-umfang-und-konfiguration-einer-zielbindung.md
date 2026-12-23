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
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 1 · `SPEC-675` Nr. 1, Nr. 3 und Nr. 5 a), b) · `SPEC-677` Nr. 2 und Nr. 3 ·
`SPEC-678` Nr. 1 und Nr. 2 · `SPEC-679` · `ARC-222`, `ARC-223` · `SPEC-681`, `SPEC-682`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Zielbindung umfasst mehrere benannte Teile eines Ziels und eine freigegebene Konfiguration ihres
Connectors; beides ändert sich erst mit der Freigabe durch eine zweite Person, während die geltende Fassung weiterläuft.

**Herkunft:** zweiter von sieben Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil die
angenommenen ADRs ihn zu groß gemacht hätten.

**Reihenfolge:** vor [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md). Er überträgt die Ziele
von `iam` als Teile, und ihre Prüfung auf Überschneidung vergleicht Teile.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ziele von `iam` (Teile aus `PRV-CT-105`, `PRV-CT-106` und `PTC-CT-13`) —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- `proposed`, `findings` und Bericht —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md), der die Lesesichten baut.
- `accessId` — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); `causes` und `confirmedAt` —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md).
- Entfernen eines Teils (`PRV-CT-110`) und Ablösung —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md). Bis dahin ist eine Vorlage, der ein bisheriger Teil
  fehlt oder die `leftParts` nennt, `SCHEMA_VALIDATION_FAILED`.
- Prüfung externer Vertragsmodule — kein Gate dieses Repos sieht sie; die Dokumentation nennt die Bedingungen
  ([ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Teile und Fassungen:** Umfang aus Teilen, Überschneidung je Teil und vorgelegte neben geltender Fassung; die
      Zellen zu `PRV-CT-34`, `PRV-CT-106` bis `PRV-CT-109`, `PRV-CT-111`, `PRV-CT-135`, `PRV-CT-137` und `PTC-CT-14`
      sind grün, ihre Mutationen rot.
- [ ] **Konfiguration:** Prüfwert, Nachweise je Wert und Verhalten nach einem Wechsel und nach einem Restore; die Zellen
      zu `PRV-CT-37`, `PRV-CT-105`, `PTC-CT-08` und `PTC-CT-13` sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Umfang aus Teilen, Bedingungen des Vertragsmoduls, Bildung des Prüfwerts und die Pflicht,
      frühere Fassungen der Konfiguration vorzuhalten, stehen in der Anwenderdokumentation.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [ ] Bestand: Die Fälle aus slice-541 bleiben grün, auch G-1 bis G-4. Den Übergangsfall „Umfang und Konfiguration bis
      slice-663“ ersetzen `PRV-CT-105`, `PRV-CT-106` und `PRV-CT-109`; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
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

Die Pfade in `blf-provisioning` und `blf-provisioning-api` legt
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an; vor `next/` wird die Tabelle
gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Vergleich der Teile, Fassungen, Nachweis je `configurationDigest`, Kennzeichen nach einem Restore |
| `blf/ports/blf-provisioning-api/` | update | Beschreibung der Angaben; die Datentypen stehen seit slice-541 |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-08` für zwei Konfigurationen einer Umsetzung, `PTC-CT-13`, `PTC-CT-14` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-105` bis `PRV-CT-109` und `PRV-CT-111`, Teilfälle aus `PRV-CT-34`, `PRV-CT-37`, `PRV-CT-135` und `PRV-CT-137` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/eigenen-adapter-schreiben.md` | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, P derselbe
Vertragslauf an PostgreSQL an dem Ort, den slice-541 §3 nennt.

**Bau-Zellen zu den Teilen einer Zielbindung und zur neuen Fassung** (`SPEC-675` Nr. 1, Nr. 3 und Nr. 5, `SPEC-678`,
`SPEC-679`; [ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md)). Der Teil von `iam` liegt in slice-660,
`proposed` in slice-656, `accessId` in slice-657, `causes` und `confirmedAt` in slice-658, die vorgelegte Nachfolgerin
in slice-659.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Form des Umfangs | B, `PRV-CT-106` | Jede unzulässige Form ist `SCHEMA_VALIDATION_FAILED`, genau an der Grenze gelingt; `*` gilt wörtlich; andere Reihenfolge ergibt dieselbe Ablage | je Regel: Prüfung fehlt; Muster ausgewertet |
| Überschneidung | B, `PRV-CT-106` | Gegen einen anderen Mandanten und eine andere Fachdomäne: letzter Teil gleich, Alias, enthaltend, enthalten, ohne Aussage: `BINDING_OVERLAP` ohne Namen; getrennt nach Aussage je Art gelingt | Allein der erste Teil verglichen; ohne Aussage getrennt |
| Aussage je Art | B, `PRV-CT-106` | Verletzte Form ist `SCHEMA_VALIDATION_FAILED`; Aliasse neben der Aussage und `Prod` gegen `prod` ohne Form sind `BINDING_OVERLAP` | Aussage je Art geht einem Alias vor; Aussage ohne Form trennt |
| Gleichzeitige Freigabe | B, `PRV-CT-106` | Zwei Freigaben mit gemeinsamem Teil: eine gelingt | Prüfung ohne Sperre |
| Teilbaum und Alias über Mandanten | B und P, `PRV-CT-135` | Zwei gleichzeitige Freigaben in zwei Mandanten, je eigener Lauf mit einem Teil im Teilbaum des anderen und mit einem Alias: genau eine wird `ACTIVE`, die andere ist `BINDING_OVERLAP`, bleibt `PROPOSED` und schreibt nicht | Vergleich allein auf Gleichheit; ein Eintrag unter einem Alias wird nicht gelesen |
| Allein vorgelegter Teil | B und P, `PRV-CT-137` | A legt neben der geltenden Fassung eine mit dem weiteren Teil p3 vor: p3 ist frei, eine Freigabe von B in p3 gelingt; die Freigabe der Fassung von A ist danach `BINDING_OVERLAP`, die geltende bleibt | Eine vorgelegte Fassung erhält Einträge |
| Teil im Ziel außerhalb | B, `PRV-CT-107` | Erweiterung, `REMOVE_MEMBER` und `DELETE` ohne Aufruf, `QUARANTINED` mit `FIELD_NOT_MANAGED`, die beiden letzten gemeldet; nach Entfall und `RESUME` `VERIFIED` | Nur die Teile des Solls geprüft; einschränkende Operation übergeht die Prüfung; Entzug nicht gemeldet |
| Teile nicht bestimmbar | B, `PRV-CT-107` | Feld fehlt oder Verhältnis unbekannt: `WRITE_LOCKED`; leere Liste mit Soll in p1 gelingt; Anlage ohne nachgewiesene Bestimmung `CAPABILITY_MISSING` ohne Aufruf | Fehlendes Feld gilt als leer |
| Abweisung durch den Connector | B, `PRV-CT-107` | `FIELD_NOT_MANAGED` bzw. `WRITE_LOCKED`: `QUARANTINED` mit diesem Code, beim Umhängen gemeldet | Abweisung gilt als vorübergehend |
| Bedarf außerhalb | B, `PRV-CT-107` | Wechsel von p1 nach p2 gelingt; Bedarf mit p9 `FIELD_NOT_MANAGED`, fachliche Änderung zurückgerollt | Erfassung prüft Teile nicht |
| Nicht lesbarer Teil | B, `PRV-CT-108` | Lauf `INCOMPLETE`, nichts abwesend oder verwaist, keine Entfernung; danach lesbar `COMPLETE` | Nicht lesbarer Teil übersprungen |
| Geltende neben vorgelegter | B, `PRV-CT-109` | `state`, `version` und Umfang gelten weiter, Entzug und Erweiterung `VERIFIED`, Bedarf im neuen Teil abgewiesen; gleiche Person `FOUR_EYES_VIOLATION` | Vorlage setzt die Bindung auf `PROPOSED` |
| Freigabe zwischen zwei Aufrufen | B, `PRV-CT-109` | Zweiter Aufruf nicht mit alter Session, `attempts` gleich, danach `VERIFIED`; `bindingId`, `resourceId`, Eigentum und Schreibsperre gleich. Ebenso bei allein geändertem `configurationDigest` | Alte Session behalten |
| Stände der Fassungen | B, `PRV-CT-109` | Ersetzte, mit dem Inhalt der geltenden verworfene und nach `blockBinding` oder Versionssperre entfallene Vorlage: Freigabe `OBJECT_VERSION_CONFLICT`, keine `version` doppelt; danach gelingt eine neue. Geänderte Klasse `SCHEMA_VALIDATION_FAILED` | Vorlage überdauert die Sperre; Vorlage verlangt den höchsten statt den geltenden Stand |
| Restore und Schweigen | B, `PRV-CT-111` | Restore vor die Freigabe eines Teils: Umfang der Sicherung gilt, Entzug läuft, Erweiterung `HELD`. Kein Name eines Teils in Audit, Fehlern, Logs und Metriken der Fälle dieses Slice; der Datensatz je `version` zeigt ihre Teile | Audit nennt einen Teil |
| Teile am Connector | Connector-Vertrag am Fake-Connector, `PTC-CT-14` | Wie in `SPEC-682`: je Teil eigene `externalKey`, `UNREADABLE` ohne Leserecht, Teil außerhalb genannt, Anlage und Wechsel mit p9 `REJECTED` ohne schreibenden Aufruf | `externalKey` ohne Teil; Teile bei der Anlage nicht geprüft; Teile außerhalb weggelassen; nicht lesbarer Teil übersprungen |
| Entfallender Teil bis slice-659 | B, Übergangsfall ohne Kennung | Vorlage ohne einen bisherigen Teil und Vorlage mit `leftParts`: `SCHEMA_VALIDATION_FAILED`, geltende Fassung unverändert. In slice-659 ersetzt `PRV-CT-110` den Fall | Vorlage angenommen |

**Bau-Zellen zur Konfiguration des Connectors** (`SPEC-674` Nr. 1, `SPEC-675` Nr. 3 b) und Nr. 5 b), `SPEC-678` Nr. 1
und Nr. 2; [ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md)). Befund in Lesesicht und
Bericht prüft slice-656, `accessId` slice-657, `iam` slice-660.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Prüfwert | Connector-Vertrag am Fake-Connector, `PTC-CT-13` | Fehlende, nicht erreichbare, unter gleichem Wert veränderte Konfiguration und Bindung ohne Wert: `CONNECTOR_CONFIGURATION_INVALID` ohne Zielaufruf; andere Adresse in der Konfiguration ohne Wirkung; Ausfall nach dem ersten Zielaufruf nie `RETRYABLE` | Adresse aus der Konfiguration; Name statt SHA-256; Schlüssel und Werte ohne Trennung aneinandergehängt; `RETRYABLE` nach einem Teilschritt |
| Nachweis je Konfiguration | B, `PRV-CT-105` | Zwei Bindungen mit verschiedenen Werten: je Session der eigene, Garantien je Wert; falsche Form `SCHEMA_VALIDATION_FAILED` | Nachweise allein nach `connectorVersion` |
| Freigabe eines anderen Werts | B, `PRV-CT-105` | Ohne Nachweis oder ohne `PTC-CT-08` für das Paar, auch von leer zu einem Wert: `CAPABILITY_MISSING`, die geltende Fassung führt den Entzug aus. Bis zur Freigabe gilt der alte, danach der neue Wert | Freigabe ohne `PTC-CT-08`; Vorlage sperrt die geltende |
| Paar zweier Konfigurationen | Connector-Vertrag am Fake-Connector, `PTC-CT-08` | Die neue Konfiguration liest dieselbe stabile Zielkennung, dieselben Feldwerte und Mitglieder; für einen Rückwechsel nach Restore auch umgekehrt. Das Paar einer Ablösung trägt slice-659 | Andere Schreibweise der Mitglieder; Rückwechsel ohne eigenen Nachweis |
| Abwesenheit nach dem Wechsel | B, `PRV-CT-105` | `ABSENT` erfüllt keinen Entzug und legt nichts an, bis ein `FOUND` vorliegt, auch bei einer gesendeten, unbeantworteten Anlage. Mit `RETRYABLE` beantwortete und nie gesendete Anlagen laufen | `ABSENT` zählt sofort; mehrdeutig auch für nie Angelegtes; unbeantwortet gilt als nie gesendet; abgewiesene Anlage bleibt mehrdeutig |
| Zwei Instanzen | B, `PRV-CT-105` | Instanz ohne Nachweis oder mit `CONNECTOR_CONFIGURATION_INVALID`, bei `read` und `apply`: `RETRYABLE`, `attempts` gleich, keine Sperre; die andere führt aus. Meldet erst der zweite Aufruf den Code nach `UNKNOWN`, bleiben Schreibsperre und Kontext | Fehlender Nachweis endet `QUARANTINED`; nicht verwendbare Konfiguration gilt als mehrdeutig |
| Grenze der Spätwirkung | B, `PRV-CT-105` | Deskriptor 10 s, Nachweis 60 s: gesperrt bis 60 s nach dem Ende, auch nach Freigabe eines Werts mit 10 s | Grenze aus dem Deskriptor; neue Grenze gilt für den alten Aufruf |
| Version und Wert zugleich | B, `PRV-CT-105` | Erneute Vorlage der gesperrten Bindung gelingt; Rückwechsel als neue Fassung | Erneute Vorlage weist den anderen Wert ab |
| Restore auf früheren Wert | B, `PRV-CT-105` | Entzug wartet mit `CAPABILITY_MISSING`, keine Anlage, kein Bestandslauf; auch nach Freigabe des mittleren von drei Werten; nach der des spätesten `VERIFIED`. Umkehrung belegt oder geltender Wert erneut freigegeben: läuft | Späterer Wert nicht beachtet; allein der nächste Wert zählt; jede Freigabe beendet das Kennzeichen |
| Trennung und Garantie im Bestand | B, `PRV-CT-34`, `PRV-CT-37` | Nachgewiesene Trennung nach Teilen lässt die Freigabe zu; eine allein für eine andere Konfiguration belegte Operation ist `CAPABILITY_MISSING`, eine solche Garantie `NONE` | Trennung je Endpunkt statt je Teil; Nachweis ohne Konfiguration geprüft |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Umfang der Bindung | `target` · ein Teil · mehrere; im Ziel innerhalb · außerhalb · nicht bestimmbar · nicht lesbar |
| Fassung der Bindung | allein geltende · daneben vorgelegte · ersetzt · entfallen |
| Konfiguration | keine · freigegebener Wert · anderer Wert mit · ohne Nachweis · früherer Wert nach Restore |
| Zustand der Bindung bei der Vorlage | `PROPOSED` · `ACTIVE` · `BLOCKED` |
| Aufruf bei der Freigabe | keiner · gesendet und unbeantwortet · Ausgang unbekannt |
| Andere Bindung in einem Teil | keine · allein vorgelegte Fassung · freigegeben; im selben · in einem anderen Mandanten; gleicher Teil · Teilbaum · Alias |
| Instanzen | eine · zwei, eine ohne Nachweis oder ohne Konfiguration |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) liegt in `done/`. F-1 aus dem
[Review der Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0175-0176-0177-0179-review.md) ist durch eine
angenommene Folge-ADR zu [ADR-0177](../../adr/0177-vertragsmodul-und-konfiguration-des-connectors.md) behoben: Nach
einem Restore prüft die Bibliothek auch einen dritten Wert der Konfiguration gegen den zuletzt verwendeten, der Satz und
der Teilfall in `PRV-CT-105` stehen in der Spezifikation, und §3 führt ihn mit roter Mutation. Kein Slice in
`in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) beginnt; kein Release der Bibliothek vor
[slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Teile und Konfiguration gehen nicht in einem Review durch;
  dann geht der zweite Liefer-Punkt in einen eigenen Slice.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Verlangt der Bau eine Änderung an den Datentypen aus slice-541, ändert sich der Signaturstand ein zweites Mal. Vor dem
  ersten Release ist das zulässig; die Closure nennt die Änderung. — **Ausgang:** bei der Closure.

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
