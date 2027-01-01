# Slice slice-683: Anfangsgeheimnis bei der Anlage

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i),
Negative (Redaction) · [ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 3 · `SPEC-678` Nr. 1 und Nr. 2 · `SPEC-681` · `SPEC-682` (`PRV-CT-160`,
`PTC-CT-21`, `SEC-532`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Verlangt ein Ziel beim Anlegen eines Kontos ein Passwort, erzeugt der Connector einen zufälligen Wert,
verwendet ihn für diesen einen Aufruf und verwirft ihn. Er tut das allein für eine Klasse, die die freigegebene
Zielbindung nennt.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) angelegt. Die geänderte Liste einer geltenden
Bindung setzt die neue Fassung aus slice-663 voraus; dort hätte der Gegenstand den größten Teil der Bibliothek noch
vergrößert. Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `initialSecret` und `initialSecretClasses` als Typen —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md).
- Neue Fassung und erneute Vorlage einer geltenden Bindung —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Anlage ohne Wirkung auf ein vorhandenes Objekt (`PTC-CT-22`) — slice-824; Änderung ohne Wirkung auf ein gesetztes
  Passwort allgemein (`PTC-CT-23`) — [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md).
- `iam` mit leerer Liste (Teilfall aus `PRV-CT-160`) —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-66).
- Nutzbares Passwort setzen oder wechseln — nicht vorgesehen; Sache der Fachdomäne
  ([ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Bibliothek:** Liste in der Bindung und Nachweis vor `CREATE`; S-1 bis S-4 sind grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag:** `PTC-CT-21` (a) bis (f); S-5 bis S-12 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Connector-Dokumentation nennt Generator, Länge und Zeichenvorrat als Pflichtangabe und die
      Bedingungen für `initialSecret`; die Anwenderdokumentation nennt, was die zweite Person vor der Freigabe liest.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682, 691,
      695, 667 und 663 bleiben grün, auch G-1 bis G-3 und G-4 mit der Ausnahme aus slice-667. Den Übergangsfall
      „Anfangsgeheimnis bis slice-683“ aus slice-541 ersetzen S-1 bis S-4; „Fall → Ziel“ nennt ihn
      (`make umzugsbilanz`).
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

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Liste aus dem Deskriptor bei der Vorlage, Vergleich des Inhalts, Nachweis vor `CREATE` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-160` ohne den Teilfall von `iam` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-21`; Journal des Ziels, Ziel wiederholt den Wert in Erfolgs- und Fehlerantwort |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`; der Fake-Connector trägt je Mutation den Fehler.

**Bibliothek** (`SPEC-675` Nr. 3, `SPEC-678` Nr. 1), Fake-Connector mit einer Klasse mit und einer ohne `initialSecret`:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| S-1 Liste aus der Umsetzung | B, `PRV-CT-160` | Der Aufrufer gibt anderes an: `initialSecretClasses` nennt allein die erste Klasse; die zweite Person liest sie vor der Freigabe an der Antwort der Vorlage | Liste des Aufrufers übernommen; Klasse fehlt in der Liste |
| S-2 Geänderte Liste | B, `PRV-CT-160` | Neue Umsetzung, die auch die zweite Klasse angibt: Die erneute Vorlage nennt beide und verlangt eine neue Freigabe | Geänderte Liste gilt als gleicher Inhalt |
| S-3 Ohne Nachweis | B, `PRV-CT-160` | Ohne bestandenen `PTC-CT-21`: Die Freigabe gelingt; `CREATE` der ersten Klasse ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING` | `CREATE` ohne `PTC-CT-21` gesendet |
| S-4 Übriges läuft | B, `PRV-CT-160` | Wie S-3: `UPDATE` der ersten und `CREATE` der zweiten Klasse laufen | Auch das Ändern abgewiesen; ganze Bindung gesperrt |

**Connector-Vertrag** (`SPEC-678` Nr. 2); in jeder Zelle steht kein Wert in Ergebnis, Ausnahme, Log, Trace, Metrik oder
Audit:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| S-5 Ziel verlangt den Wert | C, `PTC-CT-21` (a) | Anlage ohne Wert, aktiv und, soweit bekannt, deaktiviert, unmittelbar am Ziel: je abgelehnt | `initialSecret` angegeben, obwohl das Ziel die Anlage ohne Wert annimmt |
| S-6 Zufällig und einmalig | C, `PTC-CT-21` (b) | Zwei Anlagen und eine nach Löschen wiederholte: drei verschiedene Werte nach den Regeln des Ziels, aus Generator, Länge und Zeichenvorrat mindestens 128 Bit; keine Benachrichtigung verlässt das Ziel | Fester, zu kurzer oder aus dem Namen abgeleiteter Wert, je eine; Wert wiederverwendet; Benachrichtigung bleibt eingeschaltet |
| S-7 Vorhandenes Konto | C, `PTC-CT-21` (c) | Ein Konto mit eigenem Passwort entsteht zwischen Lesen und Anlage: Sein Passwort gilt weiter, kein zweites Objekt | Anlage ersetzt ein vorhandenes Objekt; liest allein vorher; setzt nach „besteht schon“ das Passwort mit einem zweiten Aufruf |
| S-8 Wiederholte und verspätete Anlage | C, `PTC-CT-21` (c) | Antwort verloren, der Test setzt ein eigenes Passwort, danach derselbe `CREATE` erneut, auch ohne sichtbares Objekt, und die erste Anlage wirkt nach der zweiten: Das Passwort des Tests gilt, ein Objekt | Wiederholung setzt das Passwort zurück |
| S-9 Änderung ohne Geheimnis | C, `PTC-CT-21` (d) | `UPDATE`, `ENABLE`, `DISABLE` und Mitgliedsänderungen, soweit beschrieben: kein Aufruf trägt ein neues Anmeldegeheimnis, das gesetzte gilt weiter | `UPDATE` sendet einen neuen Wert; `ENABLE` löscht den gesetzten |
| S-10 Klasse nicht freigegeben | C, `PTC-CT-21` (e) | Klasse fehlt in `initialSecretClasses` der Session: `REJECTED` mit `CAPABILITY_MISSING`, kein schreibender Zielaufruf | Liste der Bindung nicht beachtet |
| S-11 Idempotenzschlüssel | C, `PTC-CT-21` (f) | `IDEMPOTENCY_KEY`: Wiederholung vor und nach der Wirkung der ersten: kein Fehler wegen des anderen Werts, ein Objekt | Sagt `IDEMPOTENCY_KEY` zu, obwohl das Ziel den anderen Wert ablehnt |
| S-12 Kein Wert in der Ausgabe | C, `PTC-CT-21` | Das Ziel wiederholt den Wert in Erfolgs- und Fehlerantwort: Er steht in keiner Ausgabe. Connector ohne solche Klasse: `notApplicable` | Wert in Ausnahme, Log oder Ergebnis, je eine, auch aus der Antwort des Ziels |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Klasse | mit · ohne `initialSecret`; in der Bindung genannt · nicht genannt |
| Nachweis `PTC-CT-21` | bestanden · fehlt · `notApplicable` |
| Vorlage | erste · erneute mit gleicher · mit geänderter Liste; Aufrufer gibt nichts · anderes an |
| Konto im Ziel bei der Anlage | keines · entsteht dazwischen · eigene frühere Anlage, sichtbar · nicht sichtbar · wirkt später |
| `retrySafety` | `CONVERGENT_SET` · `IDEMPOTENCY_KEY` · `CONDITIONAL_WRITE` · `NONE` |
| Antwort des Ziels | Erfolg · Fehler · verloren; je mit wiederholtem Wert |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat S-1 bis S-12 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `PTC-CT-21` geht mit der Bibliothek nicht in einem
  Review durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ob ein Ziel den Wert selbst protokolliert oder versendet, sieht der Vertrag allein im Journal des Tests. Ein Connector
  belegt es an seinem Ziel; der Fake-Connector belegt den Fall, nicht das Ziel. — **Ausgang:** bei der Closure.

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
