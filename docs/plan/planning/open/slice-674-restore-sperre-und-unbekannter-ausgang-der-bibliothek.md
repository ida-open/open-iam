# Slice slice-674: Restore-Sperre und unbekannter Ausgang der Bibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), j),
Boundary, Negative · [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
(Wiederaufnahme) · [ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (Anlage nach unbekanntem Ausgang)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 3 d) · `SPEC-446` Nr. 7 d) (`RestoreHold.state`) · `SPEC-676` Nr. 1 d) und
Nr. 3 d) · `SPEC-677` Nr. 1 d), Nr. 2 f), Nr. 3 und Nr. 4 · `SPEC-678` Nr. 1 (Zeitgrenze, letzter Absatz) und Nr. 2 ·
`SPEC-119` Nr. 3 (Lease) · `SPEC-680` Nr. 1 bis Nr. 3 · `SPEC-682` (`PRV-CT-06`, `PRV-CT-08` bis `PRV-CT-10`,
`PRV-CT-17`, `PRV-CT-25`, `PRV-CT-35`, `PRV-CT-36`, `PRV-CT-52` bis `PRV-CT-57`, `PRV-CT-101`, `PRV-CT-130` bis
`PRV-CT-132`, `PRV-CT-161` ohne das Löschen, Teilfall aus `PRV-CT-209`, `PRV-CT-229` (4) Teilfall
`HELD` und (5), `PTC-CT-03`, `PTC-CT-15`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Nach einem Restore laufen Entzüge sofort, erweiternde Aufträge warten auf die Freigabe der Fachdomäne. Nach
einem unbekannten Ausgang setzt die Bibliothek nur mit nachgewiesener Garantie fort, und ein Entzug wartet nicht auf
die Klärung.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 abgetrennt, weil er
für einen Lauf und ein Review zu groß war ([Review](../../../reviews/2026-12-23-plaene-slice-541-666-667-review.md),
F-6).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Beleg und Situationen — [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md);
  Schutzmaßnahme ohne Restore und unbekannten Ausgang —
  [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md).
- Löschen eines eigenen Objekts ohne lokalen Beleg nach dem Restore (`SPEC-680` Nr. 2) —
  [slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md) (N-11). Bis dahin gilt „Merkmalsbefund“
  aus §3.
- Freigegebenes `DELETE` aus `PRV-CT-161` — [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md);
  mit eigenem Merkmal [slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md).
- Umsetzung von `RestoreHold` für `iam` und der Teil von `iam` aus `PRV-CT-130` bis `PRV-CT-132` —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Nachweis, dass `RestoreHold.state` die Zeile bis zum Ende der Transaktion geteilt sperrt (`PRV-CT-210`) —
  [slice-667](slice-667-ueberschneidung-von-zielbindungen-ueber-mandanten.md) (O-19) an PostgreSQL; hier entsteht der
  Aufruf in der Transaktion, und die Anwenderdokumentation verlangt die Sperre.
- Rückführung einer Abweichung unter der Restore-Sperre —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-12). Bis dahin gilt die Zelle „Ohne Vorlage“
  aus slice-840.
- `InitializationHoldCheck`, Teilfall aus `PRV-CT-10`, und die Sperre der Bindung nach `SPEC-677` Nr. 6 —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md).
- Warten einer Bindung nach dem Restore wegen ihrer Konfiguration (`SPEC-675` Nr. 3 b)) —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md). Bis dahin ist jede Vorlage mit Prüfwert
  abgewiesen (Übergangsfall „Umfang und Konfiguration“ aus slice-541).
- Welches Ergebnis eines Zielaufrufs als unbekannt gilt, Zähler und Grund (`SPEC-677` Nr. 9) —
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md). Bis dahin gilt „Ausgang eines Zielaufrufs“ aus
  slice-839. `UNKNOWN` ohne `PROCEED` nach einem stehen gebliebenen Entwurf (X-33) liegt in slice-734: Sperre und Frist
  von hier gelten dann ab diesem Ergebnis, und ohne belegte Grenze bleibt die Ressource gesperrt.
- Verlängern der Lease und Übernahme nach ihrem Ablauf (ZL-1 bis ZL-3, ZL-8) — geliefert mit slice-839; hier kommt
  allein die Folge für den offenen Aufruf hinzu. Zu kurzer Rest der Lease und Zeitgrenze am Connector —
  [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md).
- Wechsel des Zugangs — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); Ablösung —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md). Bis dahin gibt es weder Zuordnung noch
  Operation dafür.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Restore-Sperre:** `ProvisioningRestoreLock`, `ProvisioningRestorePort`, Prüfung f) ohne und mit `RestoreHold`
      und gemischter Auftrag; die Zellen unter „Restore“ sind grün, ihre Mutationen rot.
- [ ] **Unbekannter Ausgang:** Schreibsperre, Entzug, Wiederholung und Wiederaufnahme; die Zellen unter „Unbekannter
      Ausgang“ sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt Sperre und Freigabe nach einem Restore und dass
      `RestoreHold.state` seine Zeile geteilt sperrt, die Connector-Dokumentation, welche Angaben und Fälle eine
      Wiederholung verlangt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673 und 675 bleiben grün, auch G-1 bis G-4. Die Übergangsfälle
      „Unbekannter Ausgang bis slice-674“ aus slice-839, „Nach unbekanntem Ausgang bis slice-674“ (WE-8) aus slice-840
      und „Restore bis slice-674“ aus slice-541 ersetzen die Zellen unten, „Maßnahme unter der Schreibsperre bis
      slice-674“ aus slice-675 ersetzt Z-03; der Ausgang des Auftrags in ZL-2 folgt danach ZL-4; „Fall → Ziel“ nennt sie
      (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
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
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | Prüfung f), offene Aufrufe, Entzug und Wiederholung nach `SPEC-677` Nr. 3 |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/RestoreLock.kt` <!-- d-check:ignore (geplante Datei) --> | neu | `ProvisioningRestoreLock`, `ProvisioningRestorePort`, Teilnahme an `applyRestore` |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Restore-Sperre, offene Aufrufe mit Frist und Aufrufkontext |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Fälle nach dem Kopf dieses Plans, Teilfälle aus `PRV-CT-05`, `PRV-CT-19`, `PRV-CT-26`, `PRV-CT-99` und `PRV-CT-114` nach den Zellen unten; Teilfälle aus `PRV-CT-161`, `PRV-CT-209` und `PRV-CT-229` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningClassificationContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-52` bis `PRV-CT-57`, Teilfälle aus `PRV-CT-42`, `PRV-CT-48` und `PRV-CT-58` |
| Läufe beider Vertragsdateien, Beispiel-Fachdomäne und eine Test-Fachdomäne mit `RestoreHold` | update | Lauf gegen die Bibliothek; Fake-Connector mit steuerbarer Spätwirkung |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-03` und `PTC-CT-15` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ConnectorEvidence.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PTC-CT-03` und `PTC-CT-15` setzen die belegten Werte in `EvidenceGuarantees` (`SPEC-682` Nr. 2 a)); bis dahin stehen sie auf `NONE` und ohne Grenze ([slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md), C-7) |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/eigenen-adapter-schreiben.md` | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`.

**Restore** (`SPEC-680`, `SPEC-677` Nr. 1 d) und Nr. 2 f)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Sperre und Freigabe | B, `PRV-CT-08`, `PRV-CT-25` | Restore mit Angabe: Ein erweiternder Auftrag ist `HELD`, auch wenn der Istzustand lesbar ist; ein neutraler läuft. Nach `release` läuft er mit dem dann geltenden Soll. Freigabe ohne `RESTORE_RELEASE`: `ACCESS_DENIED`; beide auditiert | Lesbarer Istzustand hebt die Sperre auf; neutraler Auftrag wartet; Soll der Sicherung gesendet; Berechtigung nicht geprüft |
| Entzug nach dem Restore | B, `PRV-CT-09` | Entzug mit Eigentum läuft sofort; Entfernen ohne Eigentum und ohne Merkmalsbefund ist `OWNERSHIP_MISSING`, nicht `HELD` | Entzug wartet; fehlendes Eigentum wird zurückgehalten |
| Restore ohne Angabe | B, `PRV-CT-10` | Keine `ProvisioningRestoreLock`, der erweiternde Auftrag läuft | Sperre entsteht ohne Angabe |
| Merkmalsbefund bis slice-677 | B, Übergangsfall ohne Kennung | Restore mit Angabe, eigenes Objekt mit wahrem `ownershipMarker` ohne lokalen Beleg: Sein Entfernen ist `OWNERSHIP_MISSING`, kein `DELETE`. In slice-677 ersetzt N-11 den Fall | `ownershipMarker` gilt ohne Befund als Eigentum |
| Bestätigung aus dem Protokoll | B, Zusatz nach `SPEC-680` Nr. 2 | `RestrictionLedger.confirmed` ist für Ressource und `desiredVersion` wahr: Der erweiternde Auftrag läuft; für eine andere `desiredVersion` ist er `HELD` | Bestätigung gilt für jede Sollversion |
| Übergang nach `HELD` | B, Zusatz nach `SPEC-677` Nr. 2 f) | Test-Fachdomäne mit `RestoreHold`, die Sperre endet zwischen Entzug und Übergang: `PENDING` statt `HELD`, der Auftrag läuft | `state` wird beim Compare-and-Set nicht erneut gelesen |
| Art des Auftrags | B, Zusatz nach `SPEC-677` Nr. 1 d) | Ohne `RestoreHold` je Art ein Auftrag; mit `RestoreHold` ist `kind` `EXTENDING`, sobald `permitting` nicht leer ist, sonst `RESTRICTING` bzw. `NEUTRAL` | `kind` allein aus der ersten Operation |
| `HELD` nach Ende des Grundes | B, `PRV-CT-114` | Der Auftrag läuft nach dem Ende des Grundes | Arbeit übernimmt `HELD` nicht |
| Zähler bei `HELD` | B, Zusatz nach `SPEC-677` Nr. 6 | Mit `attempts` und `readRetries` größer null gespeicherter Auftrag: `HELD` und das Ende des Grundes lassen beide unverändert | `HELD` setzt `readRetries` zurück |
| Älterer Auftrag in `HELD` | B, `PRV-CT-05`, zu Z-15 | Der jüngere Entzug läuft ohne Vorstellen der Uhr | Auftrag in `HELD` hält den Entzug auf |
| NP-5, NP-7: nicht lesbarer Auftrag | B, `PRV-CT-229` (4) Teilfall `HELD`, (5) | `held` nennt ihn ohne `order`, und er zählt in `limit`. Der jüngere Entzug läuft, der alte ist mit dessen Beginn `DISCARDED`. Mit offenem Aufruf des alten läuft der Entzug nach `SPEC-677` Nr. 3 e), eine Erweiterung wartet, `endedAt` ist der Beginn des jüngeren | `held` scheitert an der Zeile; alter hält den Entzug auf; `endedAt` bleibt leer |

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| 677 Nr. 2 a)/f), `PRV-CT-35` | Gültig gebundener Entzug läuft unter Restore-Sperre; fehlende technische Freigabe sichtbar unerledigt mit eindeutigem Auftragsbefund und zusätzlich geschuldeter Sicherheitsmeldung in Audit, Outbox und Metrik | Priorisierter Auftragsbefund, Sicherheitsmeldung oder gültiger Entzug fehlt |
| `SPEC-676` Nr. 1 d), g) Zeilen 9 und 10, `SPEC-680` Nr. 2 (`PRV-CT-48`) | Nach dem Restore läuft der belegte Entzug des Sicherungsstands vor jedem Aufbau; ein in der Sicherung fehlender Beleg fehlt weiter; die Wiederanwendung aus der Ablage wirkt wie Zeile 5, 6 oder 7 | `applyRestore` setzt die Belege zurück |
| `SPEC-676` Nr. 3 d) (`PRV-CT-48`) | Restore und Freigabe der Restore-Sperre lassen die Erweiterungssperre bestehen; der Fake-Connector zeichnet kein `ADD_MEMBER` auf | `ProvisioningRestorePort.release` hebt die Erweiterungssperre auf |

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|---|
| Z-10 | `SPEC-676` Nr. 3 d) (Ablage) | B, `PRV-CT-48` | Der Sicherungsstand kennt die Maßnahme nicht, `ADD_MEMBER` für X steht darin aus; die Fachdomäne wendet die Maßnahme aus der Ablage erneut an: Die Sperre beginnt, X wird auch nach Freigabe der Restore-Sperre nicht hinzugefügt | Erneutes Anwenden erfasst die Maßnahme, ohne die Sperre zu setzen |
| Z-27 | `SPEC-677` Nr. 2 e) letzter Satz, Nr. 2 f) | B, `PRV-CT-25`, `PRV-CT-26` | Der erlaubenden Operation fehlt die Fähigkeit, der Entzug ist zulässig. Getrennte Aufträge: Der Entzug läuft und ist `VERIFIED`. Gemischter Auftrag der Test-Fachdomäne mit `RestoreHold` unter Sperre: Entzug gesendet und verifiziert, danach `HELD` | Prüfungen a) bis e) werten vor dem Entzug den ganzen Auftrag |
| Z-30 | `SPEC-677` Nr. 2 Satz 1, e) letzter Satz und f), Nr. 4 (gemischter Auftrag bei `NONE`) | B, `PRV-CT-26` | Gemischter Auftrag einer Fachdomäne mit `RestoreHold`, `state` ist `NONE`. (1) Alles zulässig: Beide Teile werden gesendet, der Auftrag wird nie `HELD` und endet `VERIFIED`, wenn ein Lesen beide Teile bestätigt. (2) Der erlaubenden Operation fehlt die Fähigkeit: Der Entzug wird gesendet und durch Lesen verifiziert, die erlaubende Operation nicht gesendet; der Auftrag endet `QUARANTINED` mit `CAPABILITY_MISSING`, nie `VERIFIED` und nie `HELD`. Die Sendereihenfolge der beiden Teile außerhalb von `iam` legt die Spezifikation bei `NONE` nicht fest; der Fall prüft sie nicht | Prüfungen werten den ganzen Auftrag und halten den Entzug auf; der Auftrag geht bei `NONE` nach `HELD`; verifizierter Entzug meldet den ganzen Auftrag als `VERIFIED` |

**Unbekannter Ausgang** (`SPEC-677` Nr. 3, `SPEC-678` Nr. 2). Der Fake-Connector wirkt steuerbar verspätet, die Frist
ist 10 Minuten, die Uhr gestellt.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Entzug sofort | B, `PRV-CT-130` | `ADD_MEMBER` a `UNKNOWN`, neues Soll ohne a und mit b: älterer Auftrag `DISCARDED`, Entzug von a sofort gesendet, b nicht hinzugefügt | Entzug wartet auf die Frist; Erweiterung läuft mit |
| Erst nach der Frist bestätigt | B, `PRV-CT-130` | Der Entzug ist vor der Frist nicht `VERIFIED`; wirkt der alte Aufruf, folgt ein zweiter Entzug; nach der Frist und einem Lesen ohne a `VERIFIED`, danach b | `VERIFIED` nach dem ersten Lesen; zurückgekehrtes Recht nicht erneut entzogen; offener Aufruf endet mit dem Verwerfen des Auftrags |
| Anlage ohne Treffer | B, `PRV-CT-130` | Anlage `UNKNOWN`, neues Soll mit `DISABLED`, Lesen ohne Treffer: nicht `VERIFIED`; das Konto erscheint und wird deaktiviert | Kein Treffer erfüllt den Entzug |
| Mitgeschriebene Werte | B, `PRV-CT-130` | Connector schreibt die Mitglieder als Ganzes, Entzug von a `UNKNOWN`, danach Entzug von c: vor der Frist nicht `VERIFIED` | `removesOnly` allein aus der Art der Operation |
| Worker endet ohne Ergebnis | B, `PRV-CT-130` | Nach dem Senden von `ADD_MEMBER` a endet der Worker; nach Ablauf der Lease wird a entzogen, `VERIFIED` erst nach der Frist ab der Übernahme | Offener Aufruf erst mit dem Ergebnis gespeichert; Frist ab dem Senden |
| Zählung der Versuche | B, `PRV-CT-130` | `attempts` steigt allein mit Schreibaufrufen | Erneutes Lesen zählt |
| Derselbe Auftrag | B, `PRV-CT-131` | `ADD_MEMBER` a ohne Wirkung: nach einem Lesen sofort erneut gesendet und `VERIFIED`; die späte Wirkung ändert nichts | Derselbe Auftrag wartet auf die Frist |
| Neuer Bedarf nach Entzug | B, `PRV-CT-131` | `REMOVE_MEMBER` a `UNKNOWN`, Lesen ohne a: sofort `VERIFIED`. Neuer Bedarf mit a und ein neutraler Auftrag warten mit `WRITE_LOCKED` in `RETRYABLE`, `attempts` gleich, eine Meldung, und laufen nach der Frist | Neuer Bedarf läuft vor der Frist; Warten zählt oder endet `QUARANTINED` |
| Ohne sichere Wiederholung | B, `PRV-CT-131` | `NONE`: keine Wiederholung, `QUARANTINED` | `NONE` gilt wie `CONVERGENT_SET` |
| Bedingte Anlage | B, `PRV-CT-161` | `CONDITIONAL_WRITE`: Anlage endet `UNKNOWN`, das Lesen zeigt nichts: keine zweite Anlage, Ressource gesperrt, `QUARANTINED` | Bedingte Anlage gilt als sichere Wiederholung und wird erneut gesendet |
| Wiederholte Anlage | B, `PRV-CT-161` | `CONVERGENT_SET`, Frist 10 Minuten: Die Wiederholung wirkt, `VERIFIED`; die erste Anlage wirkt danach verspätet: ein Objekt | `CONVERGENT_SET` wartet mit der Wiederholung der Anlage auf die Frist |
| Ohne Beleg | B, `PRV-CT-132`, letzter Satz | Connector ohne bestandenen Fall `PTC-CT-15`: Entzug nicht gesendet, `PROTECTIVE_MEASURE_BLOCKED` | Entzug ohne Beleg gesendet |
| Wiederholbare Aufrufe | Connector-Vertrag am Fake-Connector, `PTC-CT-15` | Jede einschränkende Operation zweimal, für `CONVERGENT_SET` auch jede andere samt Anlage: gleicher Endzustand, kein dauerhafter Fehler, kein zweites Objekt | Zweites Entfernen `REJECTED`; zweite Anlage erzeugt ein Objekt |
| Fortsetzung mit geändertem Inhalt | B, `PRV-CT-101`, Connector ohne bestandenen Fall `PTC-CT-15`, je `CONVERGENT_SET`, `IDEMPOTENCY_KEY`, `CONDITIONAL_WRITE` | Schreiben ohne a endet `UNKNOWN`, danach entfernt der Test b. Nach nachgewiesener Fortsetzung: Ist a weg, `VERIFIED` ohne weiteren Aufruf; steht a noch, enthält der nächste Aufruf weder a noch b. Bei `IDEMPOTENCY_KEY` trägt er einen neuen Schlüssel und beginnt erst, wenn der erste Ausgang feststeht | Alter Inhalt erneut gesendet; neuer Inhalt mit altem Schlüssel; Beginn vor feststehendem Ausgang |
| Verspätete Wirkung am Stand je Inhalt | B, `PRV-CT-99` | a entfällt, bevor es bestätigt ist, und steht nach verspäteter Wirkung im Ziel: a wird entfernt. Hinzufügen mit unbekanntem Ausgang, a entfällt, ein Lesen zeigt a nicht, danach wirkt der Aufruf: a wird ohne Vorlage entfernt | Allein bestätigte Inhalte werden zu entfernen; Lesen unter der Schreibsperre ändert den Stand |
| Antwort verloren | B, `PRV-CT-06`; Connector-Vertrag, `PTC-CT-03` | Lesen vor erneutem Schreiben, Wiederholung nur mit Garantie, sonst gesperrt; am Connector je `retrySafety` keine doppelte Wirkung | Erneut geschrieben ohne Lesen; `NONE` wiederholt |
| Erweiterung vor der Frist | B, `PRV-CT-17` | Timeout, erstes Lesen ohne Änderung, neues erweiterndes Soll: gesperrt bis `lateEffectBound` | Erstes Lesen hebt die Sperre auf |
| Übernahme mit unbekanntem Ausgang | B, `PRV-CT-58` | Kein erfolgreicher `ADOPTED`-Beleg; die Wiederaufnahme erzeugt keine zweite Absicht | Unbekannte Übernahme gilt als Eigentum; zweite Absicht entsteht |
| `RESUME` bei ungeklärtem Aufruf | B, `PRV-CT-209`, Überholt | Auftrag 1 ist überholt, sein ungeklärter Aufruf stellt den Zugang her. `RESUME`: 1 `DISCARDED`, der Aufruf bleibt in `calls`. Mit bestandenem `PTC-CT-15` sendet Auftrag 2 seinen Entzug sofort und ist erst `VERIFIED`, wenn der Aufruf geklärt ist; ohne ihn sendet 2 bis dahin nichts. Ein erweiternder Auftrag 2 sendet in beiden Läufen bis dahin nichts | Ungeklärter Aufruf gilt mit dem Ende von 1 als erledigt; Entzug wartet trotz `PTC-CT-15` auf die Klärung |

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| 677 Nr. 3, `PRV-CT-36` | Aufrufkontext über Wechsel persistent, Nachweis sicherer Fortsetzung gebunden | Aufrufkontext oder Sperrgrund im Ergebnis fehlt |

| Zelle | Stelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|---|
| Z-03 | `SPEC-676` Nr. 3 Absatz 1 (Schreibsperre) | B, `PRV-CT-19` | Connector ohne bestandenen Fall `PTC-CT-15`: Unbekannter Ausgang eines früheren Aufrufs, danach vorrangige Schutzmaßnahme, je mit `absentMembers` und mit `DISABLED`: kein Schreibaufruf, `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; nach dem Nachweis sicherer Fortsetzung läuft der Entzug. Mit bestandenem Fall gilt „Entzug sofort“ | Maßnahme umgeht die Schreibsperre; Meldung entfällt |
| Z-14 | `SPEC-677` Nr. 1 e) (abgelaufene Lease) | B, `PRV-CT-05` | Connector ohne bestandenen Fall `PTC-CT-15`: Lease des älteren läuft ab, während sein Aufruf ohne Antwort ist: Die Ressource trägt die Schreibsperre nach Nr. 3, der jüngere Entzug schreibt nicht; ist er eine Schutzmaßnahme, wird `PROTECTIVE_MEASURE_BLOCKED` gemeldet. Mit bestandenem Fall gilt „Worker endet ohne Ergebnis“ | Ablauf der Lease gibt den jüngeren Auftrag ohne Schreibsperre frei |
| ZL-4 Hängender Aufruf nach der Übernahme | `SPEC-678` Nr. 1 letzter Absatz, `SPEC-677` Nr. 3 | B, `PRV-CT-05`, zu Z-14 | Mit dem Ende der Lease übernimmt Worker 2: Der Aufruf bleibt in `calls`, die Frist beginnt mit der Übernahme. Ein Entzug mit bestandenem `PTC-CT-15` wird gesendet, aber nicht vor dem Ende der Frist `VERIFIED`; eine Erweiterung wartet | Frist beginnt mit dem Senden; Übernahme leert `calls`; Entzug wartet weiter auf die Antwort |
| MS-1 Ungeklärter Ausgang in der Sperre | `SPEC-301` Nr. 6 a) (2), `SPEC-677` Nr. 3 und Nr. 9 a) | B, Kriterium „ungeklärter Ausgang während der Sperre“ in [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | ein erweiternder Aufruf ist freigegeben, der Mandant wird gesperrt, der Aufruf endet ohne Antwort; danach Aufheben; eigener Lauf: Ein Entzug desselben Inhalts war schon `VERIFIED`: während der Sperre steht der Aufruf in `calls` mit `endedAt`, der Auftrag ist unverändert, kein weiterer ändernder Aufruf; ein dabei entstandener Auftrag ruht; nach dem Aufheben hält die Schreibsperre, der Entzug läuft und wird erst `VERIFIED`, wenn der Aufruf ihn nicht mehr zurücknehmen kann | Eintrag wegen der Sperre verworfen; Auftrag mitgeschrieben; Folgeauftrag läuft in der Sperre |
| Z-22 | `SPEC-677` Nr. 2 e) (Aufklärung) | B, `PRV-CT-42`, `PRV-CT-53` | Ressource mit mehrdeutigem Befund und zugleich Schreibsperre wegen unbekannten Ausgangs: Ein eindeutiger Befund beendet allein die Situationssperre, kein Schreibaufruf bis zum Nachweis nach Nr. 3, ausgenommen nach Nr. 3 d) und e) | Eindeutiger Befund hebt jede Sperre der Ressource auf |

| Kriterium | Träger | Fallkennung | Fall und Orakel |
|---|---|---|---|
| Boundary (Wiederaufnahme mit Eigentumsbeleg des Auftrags) | B | `PRV-CT-52` | Tatsächlich belegbare Wirkung des konkreten ursprünglichen Aufrufs bei unbekanntem Ausgang: vollständige Sollverifikation statt erneuter Anlage; allgemeines Eigentum ohne Auftragsbezug allein genügt nicht. |
| Negative (unbestimmbarer Auftragsbeleg) | B | `PRV-CT-53` | Nur allgemeiner Eigentumsbeleg ohne Zuordnung zur konkreten Wirkung: unbekannter Ausgang bleibt. Sichere Fortsetzung nur nach gebundenem Nachweis, andernfalls Sperre oder Quarantäne; erwartete Werte allein reichen nicht. |
| Negative (Wiederholung ohne Nachweis) | B | `PRV-CT-54` | Keine nachgewiesene Wiederaufnahmegarantie: gesperrt oder quarantänisiert, keine Wiederholung allein aufgrund Schlüsselgleichheit/Zeitablauf; autorisierte auditierte Entscheidung allein unter geltenden Schutzgrenzen. |
| Boundary (Idempotenzschlüssel) | B | `PRV-CT-55` | Garantierter idempotenter Wiederaufnahmevertrag einschließlich verspäteter Wirkung: eine fachliche Wirkung und tatsächlich feststellbares Ergebnis. |
| Boundary (bedingtes Schreiben) | B | `PRV-CT-56` | Nachgewiesener bedingter Wiederaufnahmevertrag: Bedingungsausgang und Zielzustand verifiziert, keine zweite fachliche Wirkung. |
| Boundary (CONVERGENT_SET) | B | `PRV-CT-57` | Nach nachgewiesener Wirkungsfrist erneut lesen; Ist gleich Soll: verifizieren; Ist abweichend: unter geltenden Schreibprüfungen fortsetzen. Vor der Frist gilt der Schutzvertrag, ausgenommen `SPEC-677` Nr. 3 d) und e). |

**Satztabelle zum hängenden Aufruf** (`SPEC-678` Nr. 1, letzter Absatz):

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| Satz 1 und 2 | kein Abbruch durch die Bibliothek; Warten bis zum Ablauf der Lease | geliefert mit slice-839 (ZL-2) und slice-840 („Laufender Aufruf“), bleibt grün |
| Satz 2 | Übernahme durch einen anderen Worker; der gesendete Aufruf folgt `SPEC-677` Nr. 3 | ZL-4, Z-14, „Worker endet ohne Ergebnis“ |
| übrige Sätze | Senden nach dem Ende der Frist oder nach einem Stillstand; Auftrag bleibt `VERIFIED` | Ausnahme: Grenze der Zusage, kein Verhalten der Bibliothek; slice-716 nennt sie dem Betreiber |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ausgang des Schreibaufrufs | bestätigt und gelesen · nur bestätigt · unbekannt · verspätet wirksam · Worker endet ohne Ergebnis · Aufruf hängt über die Lease hinaus; vor · nach der Frist |
| Älterer Auftrag der Ressource | keiner · ausstehend · Schreibaufruf läuft · Ausgang unbekannt |
| Zielfähigkeit | Wiederholung sicher · nicht sicher |
| Beleg der Wiederholung | `PTC-CT-15` bestanden · nicht; offene Aufrufe allein entfernend · auch anderes |
| Auftragsausgang / Beleg | bekannt · unbekannt; konkrete Wirkung belegbar · allgemeines Eigentum ohne Auftragsbezug · unbestimmbar |
| Garantien der sicheren Wiederaufnahme | nachgewiesener Idempotenzschlüssel · bedingtes Schreiben · `CONVERGENT_SET` · keine; tatsächliche Garantie passend zur Connector-Bindung · nicht nachgewiesen; Wirkungsfrist erreicht · offen; erneuter Istzustand entspricht Soll · weicht ab |
| Initialisierung | mit Restore-Angabe · ohne |
| `RestoreHold` der Fachdomäne | nicht umgesetzt · umgesetzt mit `NONE` · `ACTIVE` · `RETAINED` |
| Operationen eines gemischten Auftrags je Stand von `RestoreHold` | alles zulässig · erlaubender Teil unzulässig; `NONE` (Z-30) · `ACTIVE` und `RETAINED` (Z-27) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat die Zellen gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md) liegt in
`done/`. Über jede vorgelegte ADR, die `SPEC-677` Nr. 2 f), Nr. 3 oder `SPEC-680` ändert, ist entschieden. Kein Slice in
`in-progress/` nennt in §3 `blf-provisioning`. Der Nutzer hat den Bau am 2027-01-01 freigegeben (erfüllt).

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Restore-Sperre und unbekannter Ausgang gehen nicht in
  einem Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Connector mit kleiner Frist und langsamer Zielwirkung meldet einen Entzug zu früh als bestätigt; die Angabe
  `lateEffectBound` verantwortet der Betreiber. — **Ausgang:** bei der Closure.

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
