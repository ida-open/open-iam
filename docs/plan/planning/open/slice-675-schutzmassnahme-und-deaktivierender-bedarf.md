# Slice slice-675: Schutzmaßnahme und deaktivierender Bedarf

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), e), j) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) (Schutzmaßnahme) ·
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (mehrere Einträge)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 1, Nr. 2 und Nr. 6 · `SPEC-676` Nr. 1 e), Nr. 2 und Nr. 3 · `SPEC-677` Nr. 1,
Nr. 2 e) und Nr. 7, darin f) · `SPEC-678` Nr. 1 · `SPEC-682` (`PRV-CT-19`, `PRV-CT-155`, `PRV-CT-156` ohne die Teilfälle
späterer Slices, Teilfälle aus `PRV-CT-05`, `PRV-CT-29`, `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-60`, `PRV-CT-62`
und `PRV-CT-102`, aus `PRV-CT-225` die Schutzmaßnahme)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne entzieht mit einer Schutzmaßnahme genau das, was sie nennt, auch gegen widersprechende
Bedarfe, und verlangt mit einem Bedarf, dass eine Ressource deaktiviert ist.

**Herkunft:** einer von achtunddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 aus
[slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md) abgetrennt: Mit den Formen aus
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) trüge er Klassifikation, Beleg und
Schutzmaßnahme zugleich. Der Operator hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Situationen, Vollständigkeitsbeleg und letzter Bedarf ohne Schutzmaßnahme —
  [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md).
- Restore und unbekannter Ausgang (Z-03, Z-10) —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md). Bis dahin gelten der Übergangsfall
  „Restore“ aus slice-541 und „Maßnahme unter der Schreibsperre“ aus §3.
- Vorlage, `RESTORE` und Bestandsaufnahme (V-3, V-4, V-11, V-20) —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md). Bis dahin gilt die Zelle „Ohne Vorlage“ aus
  slice-541.
- Jeder Teilfall mit einer Löschfreigabe: L-17, L-19, L-20 und L-22 in
  [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md), neben einer allein lebenden
  Maßnahme [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md). Bis dahin
  gelten die Übergangsfälle „Löschfreigabe“ aus slice-541 und danach „Allein lebende Schutzmaßnahme“ aus slice-666.
- Öffnende Entfernung für eine Schutzmaßnahme (`PRV-CT-226`) —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md): Die Angaben, an denen sie hängt,
  entstehen dort. Die eigenen Zellen gelten für Inhalte, deren Entfernen nicht öffnet.
- `absenceGrants` — [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md);
  Grund (7) der Ablösung und `retireBinding` — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `inSync`, `orphaned`, `removalWithheld` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md): Dort gilt statt der Form
  die Zielvorgabe.
- Neue Typen: `DesiredState` steht seit slice-541 im Signaturstand, `active` seit slice-824.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Schutzmaßnahme:** Formen, Vorrang, Erweiterungssperre und Meldung; die Zellen Z-01 bis Z-09, Z-26, Z-28, Z-29
      und die beiden Tabellen dazu sind grün, ihre Mutationen rot.
- [ ] **Form und Aktivsein:** Formregeln, Bedarf mit `DISABLED` und allein lebende Schutzmaßnahme; M-1 bis M-17 sind
      grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt die Formen eines entziehenden Bedarfs, was `DISABLED` nicht
      anlegt, und das Ende der Erweiterungssperre allein durch die Fachdomäne.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541 und slice-673 bleiben grün, auch G-1 bis G-4. Den Übergangsfall
      „Schutzmaßnahme und Deaktivieren bis slice-675“ ersetzen M-1 bis M-4 und Z-29; „Fall → Ziel“ nennt ihn (`make
      umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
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

Die Pfade in `blf-provisioning` legt
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` <!-- d-check:ignore (geplante Datei) --> | update | Formregeln, Vorrang, Zusammenführung mit `absent*` und `DISABLED` |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | Erweiterungssperre, `DISABLE` und `ENABLE`, Prüfung von `active` |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/SituationClassification.kt` <!-- d-check:ignore (geplante Datei) --> | update | Verwaist auch bei allein lebenden Schutzmaßnahmen ohne `ABSENT` (`SPEC-675` Nr. 6) |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Erweiterungssperre, `absentEntries` und `absentMembers` am Bedarf |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-19`, `PRV-CT-155`, `PRV-CT-156`, Teilfälle aus `PRV-CT-05`, `PRV-CT-29`, `PRV-CT-102` und `PRV-CT-225` nach den Zellen unten |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Teilfälle mit Schutzmaßnahme aus `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-60` und `PRV-CT-62` |
| Läufe beider Vertragsdateien und die Beispiel-Fachdomäne | update | Klasse mit `DISABLE` und `ENABLE`, Klassen ohne die Operationen aus M-1 |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. Die Kennungen
Z-01 bis Z-29 stammen aus slice-541 und sind unverändert.

**Schutzmaßnahme** (`SPEC-676` Nr. 3). Ihre Form ist `absentMembers`, `absentEntries`, `DISABLED` oder `ABSENT`
(`SPEC-675` Nr. 2); „gegen X“ heißt `absentMembers = {X}`:

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| `SPEC-676` Nr. 3 a) (1), b), c), `SPEC-677` Nr. 1 (`PRV-CT-19`) | Mit Beleg: ausstehendes `ADD_MEMBER` für X und Y endet `DISCARDED` mit `ORDER_SUPERSEDED`; am Fake-Connector allein der Entzug von X, Y erst nach Ende des Widerspruchs | Schutzmaßnahme neben widersprechendem Bedarf gilt nicht als Konflikt; Sperre endet mit dem verifizierten Entzug |
| `SPEC-676` Nr. 1 e) (4), Nr. 3 a) (2), b) (`PRV-CT-48`) | Ohne Beleg, `ADD_MEMBER` für X und für Y stehen aus, die Maßnahme gegen X trägt als einzige die höchste `priority`: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, kein `ADD_MEMBER` am Fake-Connector, weder für X noch für Y; belegter Entzug von Z läuft; `PROTECTIVE_MEASURE_BLOCKED` gemeldet | Erfassen erhöht `desiredVersion` nicht; erweiternder Auftrag entsteht trotz zurückgehaltener Maßnahme; Sperre hält auch den belegten Entzug auf |
| `SPEC-676` Nr. 3 c) (`PRV-CT-48`) | Nach der Nachermittlung zuerst der Entzug von X, dann Y, wenn kein Bedarf X verlangt | Beleg allein beendet sie trotz widersprechenden Bedarfs |

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|---|
| Z-01 | `SPEC-676` Nr. 3 Absatz 1, b) letzter Satz | B, `PRV-CT-19` | Vorrangige Schutzmaßnahme gegen X mit Beleg, daneben zwei Bedarfe mit ungleichem `EXCLUSIVE`-Wert für ein Feld und ein belegter Entzug von Z: Der Fake-Connector zeichnet allein den Entzug von X auf; Feld und Z bleiben bis zur Auflösung unverändert, `PROVISIONING_CONFLICT` ist gemeldet | Konfliktsperre hält auch die vorrangige Maßnahme auf; Maßnahme gibt die übrigen Änderungen der Ressource frei |
| Z-02 | `SPEC-676` Nr. 3 Absatz 2 (nicht vorrangig) | B, `PRV-CT-19` | Schutzmaßnahme gegen X neben einem Bedarf, der X verlangt, je mit niedrigerer und mit gleicher höchster `priority`: kein Schreibaufruf, X bleibt im Ziel, `PROVISIONING_CONFLICT` und `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; verlangt danach kein Bedarf X mehr, läuft der Entzug | Gleichstand zählt als Vorrang; verlangtes Mitglied gegen dessen Entfernen gilt nicht als Konflikt; Sicherheitsmeldung entfällt |
| Z-04 | `SPEC-676` Nr. 3 a) letzter Satz | B, `PRV-CT-19` | Entzug von X ist `VERIFIED`, die Maßnahme lebt; ein neuer Bedarf verlangt X und Y: Die Sperre beginnt mit dessen Transaktion, kein `ADD_MEMBER` für X oder Y, `PROVISIONING_CONFLICT` gemeldet | Sperre wird allein beim Erfassen der Maßnahme geprüft |
| Z-05 | `SPEC-676` Nr. 3 a) (2) | B, `PRV-CT-48` | Ohne Beleg verlangt kein geführter Bedarf X, einer verlangt Y: Nach der Schutzmaßnahme gegen X wird auch Y nicht hinzugefügt | Sperre verlangt einen bekannten widersprechenden Bedarf |
| Z-06 | `SPEC-676` Nr. 3 b), `SPEC-677` Nr. 1 (neutral) | B, `PRV-CT-19` und `PRV-CT-48` | In beiden Fällen nach a): Ein ausstehender neutraler Auftrag (Feld ohne `grants`) endet `DISCARDED` mit `ORDER_SUPERSEDED`; weder er noch eine neue Änderung des Felds führt zu einem Schreibaufruf; mit `RESTORE`: slice-671 (V-11); nach Ende der Sperre wird der geltende Wert geschrieben | Sperre erfasst allein `EXTENDING` |
| Z-07 | `SPEC-676` Nr. 3 b) (offener belegter Entzug) | B, `PRV-CT-19` und `PRV-CT-48` | Der überholte Auftrag trägt einen belegten, noch nicht gesendeten Entzug von Z: Ein neuer einschränkender Auftrag entzieht Z während der Sperre, Z fehlt danach im Ziel | Entzug geht mit dem überholten Auftrag verloren |
| Z-08 | `SPEC-676` Nr. 3 c) (ausdrücklicher Entfall) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt X und Y, die Fachdomäne nennt die Maßnahme in `removed`, je mit und ohne Beleg: Die Sperre endet in dieser Transaktion mit neuer `desiredVersion`, X und Y werden hinzugefügt, das neutrale Feld wird geschrieben. Gegenproben: Eine Erfassung, die die Maßnahme nur nicht nennt, beendet die Sperre nicht; bleibt ein Konflikt nach Nr. 2, folgt kein Schreibaufruf | Sperre endet allein mit dem Beleg; nicht genannte Maßnahme gilt als entfallen; Ende der Sperre hebt auch die Konfliktsperre auf |
| Z-09 | `SPEC-676` Nr. 3 c) letzter Satz | B, `PRV-CT-19` | Vorgestellte Uhr, neu gestarteter Worker, `RESUME` und `DISCARD` eines Auftrags der Ressource: Die Sperre besteht fort, kein erweiternder Schreibaufruf | Sperre steht nur im Arbeitsspeicher; `decide` hebt sie auf; Sperre trägt eine Frist |
| Z-26 | `SPEC-677` Nr. 2 e) (Sicherheitsmeldung), `SPEC-676` Nr. 3 Absatz 1 | B, `PRV-CT-42`, `PRV-CT-44`, `PRV-CT-48`, `PRV-CT-60`, `PRV-CT-62` | Autorisierte Schutzmaßnahme, gesperrt durch mehrdeutig, fremd, außerhalb-der-Verwaltung oder fehlenden Beleg, auch bei schon bestehender Situationssperre: `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik neben unverändertem Situationsbefund und Auftragscode; ohne Auftrag allein die Meldung | Meldung nur beim ersten Befund; Meldung ersetzt den Auftragscode; einer der drei Wege fehlt |
| Z-28 | `SPEC-676` Nr. 3 (Form `ABSENT`) | B, `PRV-CT-19` und `PRV-CT-48` | Ein Bedarf verlangt die Ressource, eine Schutzmaßnahme verlangt `ABSENT`. (1) Mit Löschfreigabe: slice-666 (L-22). (2) Vorrangig, mit Beleg, Ressource nachgewiesen abwesend, `CREATE` steht aus: Der ausstehende Auftrag endet `DISCARDED` mit `ORDER_SUPERSEDED`, kein `CREATE`; aus `RESTORE`: slice-671 (V-11). (3) Vorrangig, mit Beleg, `DELETE` freigegeben, eigene Ressource vorhanden, ohne Löschfreigabe: `REMOVAL_NOT_AUTHORIZED` und Meldung `PROTECTIVE_MEASURE_BLOCKED`, kein `DELETE`; die Sperre besteht fort. (4) Ohne Beleg, je mit vorhandener und mit abwesender Ressource: weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED` gemeldet. (5) Nicht vorrangig: Konfliktsperre, weder `DELETE` noch `CREATE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt die Maßnahme ausdrücklich, folgt in (2) das `CREATE` | Sperre vergleicht allein Mitglieder: `CREATE` läuft neben der Maßnahme; Vorrang der Maßnahme ersetzt die Löschfreigabe; Meldung entfällt, wenn allein die Löschfreigabe fehlt |
| Z-29 | `SPEC-676` Nr. 3 (`DISABLED`), `SPEC-675` Nr. 2 | B, `PRV-CT-156`, `PRV-CT-19`, `PRV-CT-48`, `PRV-CT-102` | Bedarf e verlangt die aktive Ressource. Vorrangige Schutzmaßnahme m mit `DISABLED` und Beleg: genau ein `DISABLE` ohne `releaseRemoval`, `VERIFIED` erst, wenn das Lesen `active` falsch zeigt. Von Hand aktiviert: Der nächste Auftrag sendet erneut `DISABLE` ohne Vorlage; nach einer Bestandsaufnahme: slice-671 (V-3). Steht `ENABLE` aus, wenn m kommt: `DISCARDED` mit `ORDER_SUPERSEDED`, kein `ENABLE`; aus `RESTORE`: slice-671 (V-11). Fehlt die Ressource und steht ihre Anlage aus: kein `CREATE`, solange m lebt. Ohne Beleg und, eigener Lauf, nicht vorrangig: weder `DISABLE` noch `ENABLE`, `PROTECTIVE_MEASURE_BLOCKED`. Entfällt m: genau ein `ENABLE` | `ENABLE` läuft neben der Maßnahme; `DISABLED` verlangt eine Löschfreigabe; `VERIFIED` nach der Schreibbestätigung, ohne `active` zu lesen; Aktivieren von Hand gilt neben der Maßnahme als Abweichung |

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Lebende Schutzmaßnahme | B, `PRV-CT-102` | Von Hand eingefügtes x wird entfernt, b bleibt weg; nach dem Ende der Maßnahme ist x eine Abweichung. Wiederholung nach einer Bestandsaufnahme: slice-671 (V-3) | Wirkt allein in ihrer ersten Sollversion |
| Wartende Schutzmaßnahme | B, `PRV-CT-29` | Gesperrte Bindung, zwei Durchgänge eines Entzugs aus einer Schutzmaßnahme: genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED`, `attempts` unverändert; nach der Freigabe der Bindung `VERIFIED` | Meldung fehlt oder kommt bei jedem Durchgang |
| Warten auf den älteren Auftrag | B, `PRV-CT-05`, zu Z-16 | Der wartende jüngere Auftrag ist der Entzug einer Schutzmaßnahme: keine Meldung `PROTECTIVE_MEASURE_BLOCKED` | Warten meldet die Maßnahme als gesperrt |

**Form und Aktivsein** (`SPEC-675` Nr. 2, `SPEC-676` Nr. 1 e) (4) und Nr. 2, `SPEC-677` Nr. 7;
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md)). Die Klasse führt `DISABLE` und `ENABLE`, wo nichts
anderes steht; e ist ein Bedarf ohne, m einer mit `protective`:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| M-1 Form abgewiesen | B, `PRV-CT-155`, `PRV-CT-225` | Je eigener Lauf scheitert die Transaktion mit `SCHEMA_VALIDATION_FAILED`, kein Bedarf, kein Auftrag: `absentMembers = {x}` ohne `protective`; `members = {x}` bzw. ein Feldwert mit `protective`; Schutzmaßnahme mit `PRESENT` ohne Inhalt; `ABSENT` mit `absentMembers`; `absentEntries` zu einem Feld mit `EXCLUSIVE`, mit `secret` und zum Feld nach `partField` und mit leerer Menge (`PRV-CT-225`, Abgewiesen); `DISABLED`, `absentMembers` und `absentEntries` je zu einer Klasse, die `DISABLE`, `REMOVE_MEMBER` bzw. `UPDATE` nicht deklariert | `absentMembers` ohne `protective` angenommen; `members` einer Schutzmaßnahme angenommen und hinzugefügt; je übrige Formregel: fehlt; leere Menge in `absentEntries` angenommen |
| M-2 Form angenommen | B, `PRV-CT-155` | Schutzmaßnahme mit `DISABLED` ohne Teil bei einer Klasse mit `partField`: erfasst. `DISABLE` deklariert, nicht freigegeben: `OPERATION_NOT_RELEASED` und `PROTECTIVE_MEASURE_BLOCKED`, kein Aufruf | Teil auch von einer Schutzmaßnahme verlangt; nicht freigegebenes `DISABLE` gesendet; still übergangen |
| M-3 Eintrag eines Felds | B, `PRV-CT-19` | Wie die erste Zeile zu `SPEC-676` Nr. 3 a), mit einem Eintrag eines Felds mit `UNION` statt des Mitglieds: allein der Entzug des Eintrags wird gesendet; nach dem Ende des Widerspruchs kommt der andere hinzu, der entzogene nicht | Maßnahme gegen einen Eintrag wirkt nicht |
| M-4 Bedarf mit `DISABLED` | B, `PRV-CT-156` | e wechselt auf `DISABLED`: ein `DISABLE`. Fehlt die Ressource: kein `CREATE`, keine Abweichung, auch wenn e Felder und Mitglieder nennt. Von Hand aktiviert: slice-671 (V-4) | `DISABLED` legt eine fehlende Ressource an; deren Fehlen gilt als Abweichung |
| M-5 `DISABLED` ohne Beleg | B, `PRV-CT-156` | e mit `DISABLED` und ohne Beleg: kein `DISABLE`, gemeldet; mit dem Beleg ein `DISABLE`. `removalWithheld`: slice-656 | `DISABLED` ohne `protective` läuft ohne Beleg |
| M-6 Verschiedene `presence` | B, `PRV-CT-156` | Neben e mit `DISABLED` ein zweiter Bedarf mit `PRESENT`: `PROVISIONING_CONFLICT`, weder `DISABLE` noch `ENABLE` | `DISABLED` und `PRESENT` ohne `protective` sind kein Konflikt |
| M-7 Allein m lebt | B, `PRV-CT-156` | m mit `absentMembers = {x}`, e entfällt mit Beleg, je `onLastDemand`: `ORPHANED` gemeldet. `RETAIN`: kein Aufruf; von Hand eingefügtes x wird entfernt. `DISABLE`: ein `DISABLE`. `REMOVE`: `REMOVAL_NOT_AUTHORIZED`, kein `DELETE`. Entfällt danach m: kein Aufruf, x bleibt weg. Mit Löschfreigabe: slice-676 (A-1) | Allein lebende Schutzmaßnahme zählt als letzter Bedarf: keine Meldung, keine Behandlung; Löschen ohne Freigabe; Entfall der letzten Maßnahme fügt x hinzu; er behandelt erneut |
| M-8 m nach dem letzten Bedarf | B, `PRV-CT-156` | m wird erst nach dem Entfall von e erfasst, `RETAIN`, Ist `{a, x}`: allein x entfernt, a bleibt. Nach `KEEP`: slice-676 (A-2) | Die später erfasste Maßnahme entfernt auch a |
| M-9 Allein m mit `DISABLED` | B, `PRV-CT-156` | `REMOVE`: `DISABLE` ohne Freigabe, kein `DELETE`. Fehlt die Ressource: kein Aufruf | Deaktivieren verlangt hier eine Freigabe; fehlende Ressource wird angelegt |
| M-10 Allein m mit `ABSENT` | B, `PRV-CT-156` | `onLastDemand = DISABLE`, ohne Freigabe: kein Aufruf, `PROTECTIVE_MEASURE_BLOCKED`. Besteht die Ressource nicht: kein Aufruf. Mit Freigabe: slice-676 (A-4) | Ohne Freigabe gelöscht; nicht gemeldet |
| M-11 Allein m ohne Beleg | B, `PRV-CT-156` | e entfällt ohne Beleg: nicht als verwaist gemeldet, keine Behandlung; ein vorher belegter Entzug von m läuft | Ohne Beleg gilt die Ressource als verwaist; der belegte Entzug hält an |
| M-12 Lesen ohne `active` | B, `PRV-CT-156` | Klasse mit `DISABLE`, `read` liefert `FOUND` ohne `active`: wie `UNREADABLE` mit `CONNECTOR_PERMANENT_FAILURE`, kein Schreibaufruf. In `list`: slice-671 (V-20) | Fehlendes `active` gilt als aktiv; es gilt als inaktiv |
| M-13 Inhalt kehrt zurück | B, Zusatz nach `SPEC-677` Nr. 7 f) | Nach dem verifizierten Entzug von x fügt der Test x wieder ein, die Maßnahme lebt; ein Auftrag mit anderem Inhalt liest das Ziel: ein einschränkender Auftrag zur aktuellen `desiredVersion` entfernt x. Eigener Lauf, ein einschränkender ist offen: kein zweiter. Nach einer Bestandsaufnahme: slice-671 (V-3); während einer Übernahme: slice-695 (EA-33) | x bleibt, bis sich der Sollzustand ändert; zweiter offener einschränkender Auftrag; neue `desiredVersion` |
| M-14 Mehrere Einträge | B, `PRV-CT-225`, Schutzmaßnahme, vorrangig | Genau ein `UPDATE` mit {b}, `VERIFIED`; von Hand Eingefügtes ohne Vorlage entfernt | Allein der erste Eintrag entzogen; Fehlen von x verhindert den Entzug; ein Aufruf je Eintrag |
| M-15 Nichts zu entziehen | B, `PRV-CT-225`, kein genannter Eintrag im Ziel | Kein Schreibaufruf, `VERIFIED` | Leerer Aufruf; Auftrag bleibt offen |
| M-16 Nicht vorrangig | B, `PRV-CT-225`, ein Eintrag verlangt | Keiner entzogen, `PROTECTIVE_MEASURE_BLOCKED` | Der unstrittige Teil läuft |
| M-17 Alle Einträge | B, `PRV-CT-225`, Schutzmaßnahme gegen alle Einträge | `UPDATE` mit leerer Menge | `DELETE` oder kein Aufruf |
| Maßnahme unter der Schreibsperre bis slice-674 | B, Übergangsfall ohne Kennung | Unbekannter Ausgang eines früheren Aufrufs, danach eine vorrangige Schutzmaßnahme: kein Schreibaufruf, `PROTECTIVE_MEASURE_BLOCKED` gemeldet, die Maßnahme bleibt offen. In slice-674 ersetzt Z-03 den Fall | Maßnahme schreibt unter der Sperre; Meldung fehlt |
| Schutzmaßnahme in Quarantäne bis slice-688 | B, Übergangsfall ohne Kennung | `REJECTED` an einer Schutzmaßnahme: `QUARANTINED`, noch keine Meldung `PROTECTIVE_MEASURE_BLOCKED`. In slice-688 ersetzt BZ-13 den Fall | Auftrag endet nicht in `QUARANTINED` |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Form der Schutzmaßnahme | Mitglied · ein Eintrag · mehrere · alle, je im Ziel vorhanden · teils · nicht · `DISABLED` · `ABSENT`; je vorrangig mit Beleg · vorrangig ohne Beleg · nicht vorrangig |
| Bedarf ohne `protective` | `PRESENT` · `DISABLED` · `ABSENT` · zwei verschiedene · keiner, entfallen vor · nach dem Erfassen der Maßnahme |
| `onLastDemand` | `RETAIN` · `DISABLE` · `REMOVE` |
| Ausstehender Auftrag | keiner · erweiternd · neutral · mit belegtem Entzug |
| Ende der Maßnahme | lebt · ausdrücklich entfallen · nur nicht genannt |
| Ziel | aktiv · inaktiv · fehlt · `active` nicht geliefert |
| Operation des Entzugs | freigegeben · deklariert, nicht freigegeben · nicht deklariert |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat die Zellen gegen die Spezifikation gelesen, auch M-14 bis M-17; der
Bericht liegt nach der Vorlage unter `docs/reviews/`. M-14 bis M-17 sind noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md)
liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor
[slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Vorrang und Form gehen nicht in einem Review durch; die
  Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) lässt eine
  priorisierte Schutzmaßnahme trotz Konflikt zu; eine falsch priorisierte entscheidet einen fachlichen Konflikt. Die
  Matrix führt das Paar Konflikt und Schutzmaßnahme. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
