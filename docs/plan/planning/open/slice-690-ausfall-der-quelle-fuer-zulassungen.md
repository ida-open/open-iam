# Slice slice-690: Ausfall der Quelle für Zulassungen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) ·
[ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md),
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) (Übernahme)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 3 g) · `SPEC-677` Nr. 2 a) 6. (1), (3) und (4) und Nr. 8 e) · `SPEC-1003` ·
`SPEC-428` Nr. 3 a) · `SPEC-681` · `SPEC-682` (`PRV-CT-182`, `SEC-535` zum Ausfall)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Fällt die Quelle der Zulassungen aus, laufen Lesen und Entzüge eine vom Betreiber begrenzte Zeit weiter.
Erweiterungen warten sofort, und eine bekannte Sperre bleibt bestehen.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md) angelegt. Er ist von slice-689 getrennt,
weil Sperre und Ausfall nicht in ein Review passen. Der Operator hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Sperre, Folge am Auftrag und späte Erzeugung —
  [slice-689](slice-689-zulassung-eines-connectors-durch-die-fachdomaene.md).
- Zweite Umsetzung einer Fachdomäne aus `PRV-CT-182` — slice-689 (ZU-12); Umsetzung für `iam` —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-69).
- Abgleich des Stands zwischen Instanzen — nicht vorgesehen: Stand und Frist gelten je Instanz
  ([ADR-0199](../../adr/0199-zulassung-eines-connectors-durch-die-fachdomaene.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Wirkung im Ausfall:** Was läuft und was wartet; AQ-1 bis AQ-9 sind grün, ihre Mutationen rot.
- [ ] **Frist und Antwort:** Frist, Zeitgrenze, Ausnahme und Neustart; AQ-10 bis AQ-21 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Betreiberdokumentation nennt `outageLimit` mit Höchstwert und Vorgabe 0, die Folge einer
      Frist für eine neue, noch nicht gelesene Sperre und den Neustart im Ausfall.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün. Den Übergangsfall „Ausfall der Quelle bis slice-690“ aus
      slice-689 ersetzen AQ-1, AQ-14 und AQ-16; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
- [ ] Der Slice ändert die Schleife in der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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
| `blf/core/blf-provisioning/` <!-- d-check:ignore (geplante Datei) --> | update | Frist je Instanz mit nicht zurückspringender Uhr, Frage im Arbeitslauf, Zeitgrenze, Richtung im Ausfall; Prüfung von `outageLimit` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-182` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, Betreiberanleitung der Release-Dokumentation | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test` mit
steuerbarer Uhr. Ohne andere Angabe ist `outageLimit` 1 h, die Quelle antwortet zuletzt `ADMITTED`, dann `UNAVAILABLE`.

**Wirkung im Ausfall** (`SPEC-677` Nr. 2 a) 6. (3)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| AQ-1 Entzug | B, `PRV-CT-182` | Läuft und wird `VERIFIED` | Entzug wartet |
| AQ-2 Bestandslauf | B, `PRV-CT-182` | Läuft vollständig | `list` wartet |
| AQ-3 Öffnendes Löschen | B, `PRV-CT-182` | Das Leeren davor läuft; das Löschen liest, schreibt nicht und trägt `ADMISSION_UNAVAILABLE` ohne `lockId` | Öffnendes Löschen läuft als Entzug; Leeren wartet |
| AQ-4 Erweiterung und neutraler Auftrag | B, `PRV-CT-182` | Je gelesen, nicht geschrieben, Grund wie AQ-3 | Erweiterung läuft; neutraler Auftrag läuft |
| AQ-5 Gemischter Auftrag | B, `PRV-CT-182` | Fachdomäne mit `RestoreHold`: Allein der einschränkende Teil geht hinaus und wird verifiziert | Der einschränkende Teil wartet; der erweiternde geht hinaus |
| AQ-6 Übernahme | B, `PRV-CT-182` | Fremdes Objekt: Kein Auftrag der Übernahme sendet, auch der einschränkende nicht. Eigene Ressource: slice-659 | Der einschränkende Auftrag der Übernahme sendet am fremden Objekt |
| AQ-7 Unbekannter Ausgang | B, `PRV-CT-182` | Erweiterung mit unbekanntem Ausgang und Entzug derselben Ressource: gelesen, dann entzogen | Klärendes Lesen wartet und hält den Entzug auf |
| AQ-8 Werte je Versuch | B, `PRV-CT-182` | Fachdomäne mit `AttemptValues`, Erweiterung im Ausfall: kein `prepareComplete` | Zurückgehaltener Auftrag löst Werte auf |
| AQ-9 Offene Klärung mit Werten | B, Zusatz nach `SPEC-677` Nr. 8 e) | Wie AQ-8, ein Aufruf in `calls` ist noch zu klären: Klärung nach `SPEC-677` Nr. 8, der Auftrag schreibt nichts Erweiterndes | Auftrag endet ungeklärt |

**Frist und Antwort** (`SPEC-674` Nr. 3 g), `SPEC-677` Nr. 2 a) 6. (1) und (3)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| AQ-10 Ende der Frist | B, `PRV-CT-182` | Nach genau 1 h läuft der Entzug noch, danach kein Aufruf | Frist endet nie; sie beginnt bei jeder Frage im Ausfall neu |
| AQ-11 Ende zwischen zwei Zielaufrufen | B, `PRV-CT-182` | `STOP`, der zweite geht nicht hinaus | Frist allein vor `apply` geprüft |
| AQ-12 Ohne Auftrag | B, `PRV-CT-182` | Mehr als 1 h kein Auftrag, der Arbeitslauf fragt weiter: Der Entzug läuft nach Beginn des Ausfalls | Arbeitslauf fragt nicht ohne Auftrag |
| AQ-13 Häufigkeit | B, Zusatz nach `SPEC-677` Nr. 2 a) 6. (1) | Mehrere Arbeitsläufe in einer Minute ohne Auftrag: eine Frage je Umsetzung und Prüfwert | Jeder Arbeitslauf fragt |
| AQ-14 `outageLimit` 0 | B, `PRV-CT-182` | Kein Aufruf. 25 h und negativ: `INSTALLATION_CONFIGURATION_INVALID`; ohne Angabe wie 0; 24 h angenommen, die letzten beiden als Zusatz nach `SPEC-674` Nr. 3 g) | Über 24 h angenommen; ohne Angabe gilt eine Frist |
| AQ-15 Bekannte Sperre | B, `PRV-CT-182` | Zuletzt `DENIED` mit L1: bleibt so ohne Frist, L1 am Auftrag | Sperre endet mit der Frist; bei `UNAVAILABLE` |
| AQ-16 Ausnahme aus `admit` | B, `PRV-CT-182` | Mit synthetischem Wert im Text: wie `UNAVAILABLE`, der Wert steht nirgends | Ausnahme gilt als `ADMITTED`; Text im Log |
| AQ-17 Neustart im Ausfall | B, `PRV-CT-182` | `READY` ohne Aufruf; nach `ADMITTED` laufen die Aufträge ohne Neustart | Ohne frühere Antwort gilt `UNAVAILABLE` als zugelassen; Start scheitert |
| AQ-18 Zeitgrenze | B, `PRV-CT-182` | `admit` kehrt nicht zurück: nach 5 s wie `UNAVAILABLE`; der Auftrag einer zweiten Fachdomäne läuft | `admit` ohne Zeitgrenze; hängende Frage hält alle Fachdomänen auf |
| AQ-19 Späte Antwort | B, `PRV-CT-182` | `ADMITTED` nach der Zeitgrenze ändert den Stand nicht | Späte Antwort zählt |
| AQ-20 Offene Frage | B, Zusatz nach `SPEC-674` Nr. 3 g) | Solange die abgelaufene Frage nicht beendet ist: keine weitere an diese Umsetzung, jede gilt sofort als `UNAVAILABLE`; danach wird wieder gefragt | Hängende Fragen häufen sich; nach dem Ende wird nie mehr gefragt |
| AQ-21 Sperre schon am Auftrag | B, Zusatz nach `SPEC-677` Nr. 2 a) 6. (4) | Auftrag trägt `CONNECTOR_NOT_ADMITTED` mit L1; eine Instanz ohne frühere Antwort übernimmt ihn im Ausfall: kein Aufruf, Grund und L1 bleiben, weder Ereignis noch Meldung | `ADMISSION_UNAVAILABLE` ersetzt den Grund; `lockId` wird leer; ein weiteres Ereignis entsteht |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Letzte Antwort | keine · `ADMITTED` · `DENIED` |
| Jetzige Antwort | `UNAVAILABLE` · Ausnahme · keine bis zur Zeitgrenze · späte |
| Seit der letzten Zulassung | innerhalb · genau an · nach der Frist; `outageLimit` leer · 0 · 1 h · 24 h · ungültig |
| Auftrag | einschränkend · neutral · erweiternd · gemischt · öffnendes Löschen · Übernahme · Bestandslauf · klärendes Lesen |
| Instanz | läuft · im Ausfall gestartet |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat AQ-1 bis AQ-21 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-803](slice-803-verlangte-vertraege-je-fachdomaene-pruefen.md) liegt in `done/`, und mit ihm
[slice-689](slice-689-zulassung-eines-connectors-durch-die-fachdomaene.md). Kein Slice in `in-progress/` nennt in §3
`blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-692](slice-692-verlorene-kennung-anzeigen.md) beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Wirkung und Frist gehen nicht in einem Review durch. AQ-10,
  AQ-11 und AQ-14 gehören zum ersten Teil; sonst liefe ein Entzug im Ausfall ohne Ende der Frist.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Hat eine Instanz eine Sperre vor dem Ausfall nicht mehr gelesen, entzieht sie bis zum Ende ihrer Frist weiter, auch
  wenn eine andere die Sperre kennt. Die Entscheidung nimmt das hin; die Dokumentation nennt es. — **Ausgang:** bei der
  Closure.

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
