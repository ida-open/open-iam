# Slice slice-667: Überschneidung von Zielbindungen über Mandanten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c),
i), j) · [ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Teil A ohne `iam`; aus Teil C Vertrag und Teilnehmer der Bibliothek),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ·
[ADR-0220](../../adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) (Läufe an PostgreSQL)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 3 d) und e) · `SPEC-428` Nr. 1 und Nr. 3 e) · `SPEC-440` Nr. 6 m) ·
`SPEC-386` Nr. 6 · `SPEC-446` Nr. 7 d) (`PRV-CT-210`) · `SPEC-300` · `SPEC-256` Nr. 11 c) · `SPEC-679` Nr. 3 ·
`ARC-222`, `ARC-223` · `SPEC-681`, `SPEC-682`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Zwei Zielbindungen schreiben nie in denselben Bereich eines Ziels, auch nicht aus zwei Mandanten und auch
nicht nach zwei gleichzeitigen Freigaben; die andere Bindung erfährt allein der Betreiber.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil
er für ein Review zu groß war. Der Operator hat den Schnitt als Planung freigegeben, nicht den Bau.

**Reihenfolge:** vor [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) und
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md): Beide erweitern das Verzeichnis, das hier
entsteht, um Teile und um die Ziele von `iam`. Spätestens mit slice-657 schreibt eine zweite Fachdomäne; vorher genügt
die Prüfung im selben Mandanten aus slice-541, weil ohne Zugangsdaten niemand schreibt (G-1, slice-839).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Teilbaum, Alias und einzelne Teile — [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md), der den
  Umfang aus Teilen baut.
- Stilllegung, Ablösung und entfallender Teil — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Jede Übergabe des Betreibers — sie entsteht allein für `iam`;
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- `contested` und frühere Bereiche von `iam` —
  [slice-679](slice-679-fruehere-bereiche-und-sperre-ueber-mandanten-fuer-iam.md).
- Freigabenummern und der belegte Bereich nach einer Stilllegung mit Rest —
  [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md).
- Bericht der Initialisierung mit `overlaps` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- Der Löschlauf eines Mandanten, der die Teilnehmer nach `SPEC-440` Nr. 6 m) ruft, die Umsetzung in `blf-security` und
  die Prüfung auf fehlende Teilnehmer —
  [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md). Hier entsteht der Vertrag
  `TenantErasureParticipant` in `blf-api` mit der Umsetzung der Bibliothek; ihre Fälle rufen ihn selbst.
- Bindung ohne Klassen (`PRV-CT-180`), auch über Mandanten —
  [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).
- Neue Typen in `blf-provisioning-api`: `BindingFinding.overlaps` steht seit slice-541.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Verzeichnis und Prüfung:** Einträge je freigegebener Bindung, Prüfung unter der gemeinsamen Sperrzeile und
      Befund nach [ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md); O-1 bis
      O-6 und O-13 bis O-17 sind grün, ihre Mutationen rot.
- [ ] **Abgleich und Freigabe:** Abgleich bei der Initialisierung, Verhalten nach einem Restore und Umsetzung von
      `TenantErasureParticipant`; O-7 bis O-12 sind grün, ihre Mutationen rot. Auf dem ersten E2E-Lauf der Bibliothek
      laufen außerdem O-18 und O-19.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677 und 682
      bleiben grün, auch G-1 bis G-3, G-4 mit der Ausnahme für den Quellsatz `durchstich`, und `PRV-CT-20`, `PRV-CT-28`
      und `PRV-CT-34` im selben Mandanten. Den Übergangsfall „Überschneidung über Mandanten bis slice-667“ aus slice-541
      ersetzen O-1 und O-16; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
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
| `blf/ports/blf-api/` | update | Vertrag `TenantErasureParticipant` (`SPEC-440` Nr. 6 m)); er entsteht hier und nicht in slice-541, weil die Bibliothek hier die erste Umsetzung stellt; slice-510 beginnt später |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Tabellen `blf_installation_prov_area` und `blf_installation_prov_lock` ohne `tenant_id`, Prüfung unter der Sperrzeile, Abgleich in `checkBindings`, Umsetzung von `TenantErasureParticipant` (`SPEC-675` Nr. 3 d), `SPEC-679` Nr. 3) |
| `referenzanwendung/src/durchstich/` | update | Träger P: `PRV-CT-135`, `PRV-CT-137` und `PRV-CT-138` mit O-1 bis O-14 an PostgreSQL, dazu `PRV-CT-210` (O-18, O-19) mit einem eigenen Datensatz der Beispiel-Fachdomäne. Allein dieser Quellsatz bindet Bibliothek und Beispiel-Fachdomäne; die Anwendung selbst bindet die Bibliothek erst mit slice-660 |
| `referenzanwendung/build.gradle.kts`, `tools/repo/architecture-referenzanwendung.gradle.kts`, `tools/repo/architecture/beispiele/` | update | Die Kanten auf die zwei Module der Bibliothek allein am Quellsatz `durchstich` bestehen seit slice-541; hier kommt ihr rotes Beispiel (O-17) hinzu, und was die neuen Fälle brauchen. G-4 prüft weiter die Hauptquelle. Build-Datei und Sollform ändern sich gemeinsam (`SPEC-061`) |
| neutrales Schema und DDL für den E2E-Lauf | update | Tabellen der Bibliothek und der Installation |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | `make e2e-embedded` fährt die Überschneidung über Mandanten und den Befund im Rückruf |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Vertragsfälle `PRV-CT-135`, `PRV-CT-137` und `PRV-CT-138` mit den Teilfällen aus O-1 bis O-14, `PRV-CT-20` über Mandanten (O-1) |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `tools/repo/ports/signaturstand.txt` | update | Textstand mit `TenantErasureParticipant` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | `BINDING_OVERLAP` nennt die andere Bindung nicht; der Betreiber findet sie im Log |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, V eine Vertrags-
oder Signaturprüfung.

**Bau-Zellen zur Überschneidung über Mandanten** (`SPEC-675` Nr. 3 d) und e), `SPEC-428` Nr. 1, `SPEC-440` Nr. 6 m),
`SPEC-386` Nr. 6, `SPEC-679` Nr. 3;
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)). A und B sind zwei
Mandanten. Träger P sind dieselben Fälle an PostgreSQL als E2E aus `referenzanwendung/` hinter `make e2e-embedded`
(`SPEC-682`). Die Fitness-Tabelle der ADR nennt ein anderes Target; die Spezifikation geht vor. Die Fachdomäne ist die
Beispiel-Fachdomäne; was `iam` braucht, liegt in slice-660, Teilbaum, Alias und Teile in slice-663, Ablösung und
Stilllegung in slice-659.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| O-1 Gleichzeitige Freigabe | B und P, `PRV-CT-135` | Zwei gleichzeitige Freigaben in A und B, je eigener Lauf mit gleichem Bereich und mit nicht bestimmbarer Abgrenzung: genau eine wird `ACTIVE`; die andere ist `BINDING_OVERLAP`, bleibt `PROPOSED` und schreibt nicht. Teilbaum und Alias trägt slice-663 | Freigabe nimmt die Sperrzeile nicht; sie nimmt sie erst nach dem Lesen des Verzeichnisses; verglichen wird allein mit Einträgen des eigenen Mandanten; „nicht bestimmbar“ gilt als getrennt |
| O-2 Nur vorgelegt | B und P, `PRV-CT-135` | B hat allein vorgelegt: Die Freigabe in A gelingt, die von B danach nicht | Eine nur vorgelegte Bindung erhält einen Eintrag |
| O-3 Antwort und Audit | B und P, `PRV-CT-135` | Beide gleichen bytegenau, bis auf Kennungen und Zeit, denen bei einer überschneidenden Bindung im selben Mandanten | Antwort nennt die andere Bindung; Audit nennt sie |
| O-4 Logeintrag des Betreibers | B und P, `PRV-CT-135` | Ein `WARN` je Abweisung mit beiden `BindingKey`, ohne `endpoint` und Bereich | Eintrag fehlt; er nennt den `endpoint` |
| O-5 Gemeinsame Koordination | B und P, `PRV-CT-135` | Gleiche `coordinationRef` mit Beleg der Komposition: beide `ACTIVE` | Ausnahme gilt nicht zwischen zwei Mandanten |
| O-6 Gesperrt bleibt belegt | B und P, `PRV-CT-137` | Die Bindung von B ist manuell gesperrt bzw. danach erneut vorgelegt: Die Freigabe in A ist `BINDING_OVERLAP` | Manuelle Sperre entfernt den Eintrag |
| O-7 Löschlauf in Gruppen | B und P, `PRV-CT-137` | B ist gesperrt und in `DELETION_PENDING`: belegt. `releaseInstallationRecords` mit `limit` 1 und Abbruch dazwischen: setzt fort und liefert am Ende 0; danach kein Eintrag von B, der Bereich ist in A freigebbar, die Einträge von A sind unverändert. `limit` 0: Ausnahme, nichts entfernt | Teilnehmer entfernt Einträge anderer Mandanten; er entfernt mehr als `limit`; `limit` 0 liefert 0 |
| O-8 Neustart im Löschlauf | B und P, `PRV-CT-137` | `erasureStartedAt` von B ist gesetzt und die erste Gruppe freigegeben: Die Initialisierung legt keinen Eintrag neu an | Abgleich legt für einen Mandanten im Löschlauf an |
| O-9 Restore | B und P, `PRV-CT-137` | Restore mit Angabe: Die Einträge bestehen. Die Belegungen der Zugänge prüft slice-679 (U-34) | `applyRestore` leert das Verzeichnis |
| O-10 Fehlender Eintrag | B und P, `PRV-CT-137` | Kein Schreibaufruf, `BINDING_NOT_ACTIVE`; die nächste Initialisierung legt ihn an, danach läuft der Auftrag | Fehlender Eintrag gilt als frei zum Schreiben; Abgleich fehlt |
| O-11 Fehlender Eintrag, Bereich vergeben | B und P, `PRV-CT-137`, eigener Lauf | Der Eintrag von A fehlt, B wird im selben Bereich `ACTIVE`: A schreibt nicht. Nächste Initialisierung: A `BLOCKED` mit `BINDING_OVERLAP`, auditiert, B unverändert, ab da nie beide `ACTIVE` (§6) | Abgleich legt ohne Prüfung an |
| O-12 Überzähliger Eintrag | B und P, `PRV-CT-137` | Nach der Initialisierung fort; eine zweite schreibt nichts und nimmt die Sperrzeile nicht | Überzähliger Eintrag bleibt; Initialisierung schreibt ohne Abweichung |
| O-13 Sperrreihenfolge | P, `PRV-CT-138` | Die Freigabe in A hält die Sperrzeile, zugleich laufen der Teilnehmer für B und Worker in A und B: Alle enden ohne `40P01`; ein Worker schreibt weiter, während die Sperrzeile gehalten ist. Die Übergabe in B trägt slice-679 (U-35) | Sperrzeile nach den Zielbindungen genommen; der Worker nimmt sie |
| O-14 Überschrittene Sperrzeit | P, `PRV-CT-138` | Die zweite Freigabe wird wiederholt und endet mit `PERSISTENCE_UNAVAILABLE` ohne Wirkung | Überschrittene Sperrzeit endet ohne Wiederholung; der erste Versuch hinterlässt einen Eintrag |
| O-15 Tabellen der Installation | V, `SPEC-256` Nr. 11 c), `make test` | Keine Tabelle `blf_installation_` führt `tenant_id` | `tenant_id` an `blf_installation_prov_area` |
| O-16 Befund über Mandanten | B, Zusatz nach `SPEC-428` Nr. 1 | `checkBindings` nennt bei `BINDING_OVERLAP` in `overlaps` auch die überschneidende Bindung eines anderen Mandanten. Den Befund im selben Mandanten trägt slice-541 | Allein Bindungen des eigenen Mandanten genannt |
| O-17 Kante allein im Quellsatz | V, `make architecture-check` | `durchstich` führt die Kanten, `implementation`, `api` und `runtimeOnly` nicht | Kante in `implementation` eingetragen |
| O-18 Befund im Rückruf | P, `PRV-CT-210` | Der ganze Fall an PostgreSQL, ohne `RestoreHold.state`. Deadlock: Ein gleichzeitiges `execute` hält den Datensatz der Fachdomäne und wartet auf die Ressource: beide Vorgänge vollständig, genau ein Befund. Den Vertragslauf trägt slice-671 (V-25 bis V-31) | `CONFLICT` führt ohne Wiederholung zu `REPORT_ONLY` |
| O-19 `RestoreHold.state` sperrt geteilt | P, `PRV-CT-210`, `RestoreHold.state` | Test-Fachdomäne mit `RestoreHold`: Eine gleichzeitige Änderung der gelesenen Zeile wartet bis zum Ende der Transaktion | `RestoreHold.state` liest ohne Sperre |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Andere Bindung im selben Bereich | keine · nur vorgelegt · `ACTIVE` · manuell gesperrt · erneut vorgelegt; im selben · in einem anderen Mandanten; Freigaben nacheinander · gleichzeitig |
| Eintrag des Bereichs | vorhanden · fehlt, Bereich frei · fehlt, Bereich vergeben · überzählig |
| Mandant der anderen Bindung | `ACTIVE` · gesperrt · `DELETION_PENDING` vor dem Löschlauf · zwischen zwei Gruppen · danach |
| Initialisierung | mit Restore-Angabe · ohne |
| Rückruf an PostgreSQL | kein Konflikt · Deadlock mit einem gleichzeitigen `execute` · Änderung der Zeile während `RestoreHold.state` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat O-1 bis O-19 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-695](slice-695-auftraege-und-ende-einer-uebernahme.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder die Initialisierung in `blf-engine`, und der
Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) beginnt; kein Release der Bibliothek vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der E2E-Lauf braucht für Bibliothek und
  Beispiel-Fachdomäne eine eigene Komposition; dann entsteht sie in einem eigenen Slice davor.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Die Läufe an PostgreSQL verlängern `make e2e-embedded`. — **Ausgang:** bei der Closure.
- Alle Freigaben und Übergaben der Installation warten auf eine gemeinsame Sperrzeile. Die Dauer bei vielen Mandanten
  ist nicht gemessen. — **Ausgang:** bei der Closure.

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
