# Slice slice-668: Entfernen eines Werts, den das Ziel beim Lesen nicht zeigt

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-006-adapter](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ·
[ADR-0187](../../adr/0187-werte-eines-auftrags-je-versuch.md) (Konsequenzen, „Grenze, schon ohne diese ADR“) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-137` Nr. 11 f) und g) · `SPEC-239` Nr. 2 a) · `SPEC-450` Nr. 2 d), Nr. 3 und Nr. 10
(`TGT-CT-18`) · `SPEC-999` Nr. 1 b) und Nr. 4 · `SPEC-674` Nr. 4

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein Auftrag, der einen Wert entfernt, gilt erst dann als erfolgreich, wenn das Ziel das Entfernen angenommen
hat, auch wenn es das Feld beim Lesen nicht liefert.

**Lücke:** Kennt ein Ziel Teiländerungen und liefert es ein Feld beim Lesen nicht, sagt das heute keine Angabe des
Connectors: `carriedFields` nennt allein Felder von Zielen, die nur das Ersetzen der ganzen Darstellung kennen
(`SPEC-450` Nr. 3). Verlangt der Auftrag dort keinen Wert mehr, sieht das Feld aus wie ein leeres. Der Auftrag kann
`VERIFIED` werden, ohne dass etwas gesendet ist, und der Wert steht noch im Ziel. Das verletzt
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p).

**Betroffenheit, gelesen am Code auf `main` (`7c2a395af`):** Kein vorhandener Connector ist betroffen.
Keycloak ist der einzige mit Code. Er ändert ein Konto in Teilen, schreibt aber allein den Benutzernamen und das
Kennzeichen bei der Anlage, den Zustand und die Zuordnungen; `TargetObject` führt kein Feld für Attribute. Zustand und
Zuordnungen liest er, ein Feld der Abbildung entfernt er nie. Betroffen sein können:

- Keycloak ab [slice-554](slice-554-attribute-loeschen-und-verwaltungsrollen-im-keycloak-connector-bauen.md), der
  Attribute schreibt. Ob das User Profile eines Realms ein Attribut so einstellen kann, dass der Connector es schreiben,
  aber nicht lesen darf, ist nicht geprüft; das klärt dort Teil A Nr. 2.
- Connectoren aus [slice-501](slice-501-scim-connector-als-provisionierungsziel-bauen.md) bis
  [slice-505](slice-505-active-directory-connector-als-provisionierungsziel-bauen.md), sobald eine Abbildung ein Feld
  schreibt, das ihr Ziel nicht zurückgibt.
- Eigene Connectoren und die anderer Fachdomänen.

**Dringlichkeit:** nicht dringend, solange kein Connector Attribute schreibt; fällig vor dem ersten, der es an einem
solchen Ziel tut (§4).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ziele, die nur das Ersetzen der ganzen Darstellung kennen —
  [slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md) mit `carriedFields`.
- Ein Feld mit verlangtem Wert, das das Ziel nicht liefert, und ein Wert, den es ohne Nachfolger nicht hergibt —
  [ADR-0187](../../adr/0187-werte-eines-auftrags-je-versuch.md); Träger sind
  [slice-664](slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) und
  [slice-665](slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md).
- Erkennen, dass jemand den Wert im Ziel von Hand gesetzt hat — das Ziel zeigt ihn nicht, also kann es kein Lesen.
- Die Angabe weiterer Connectoren — jeder nennt seine Felder in seinem eigenen Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Angabe des Connectors:** Der Connector nennt jedes Feld, das er schreibt und das sein Ziel beim Lesen nicht
      liefert, in der Form aus Teil A (§4). Ein verschwiegenes Feld macht den Vertragsfall rot; N-7 und N-8 sind grün,
      ihre Mutationen rot.
- [ ] **Auftrag:** Das Entfernen eines solchen Werts wird gesendet, und der Auftrag wird nie `VERIFIED`, bevor das Ziel
      es angenommen hat; N-1 bis N-6, N-9 und N-10 sind grün, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen, auch der aus Teil A, mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile
      der Fitness Function der zitierten ADRs mit ihrer Teststufe.
- [ ] Bestand: `TGT-CT-18` und die Fälle aus slice-586, slice-664 und slice-665 bleiben grün.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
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

Die Pfade der Bibliothek entstehen mit
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), slice-839 und
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); vor `next/` wird die Tabelle gegen den
Bestand und gegen das Ergebnis aus Teil A gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Vertrag des Connectors (`MappingCheck`; je nach Teil A auch `blf/ports/blf-provisioning-api/`) | update | Angabe der nicht gelieferten Felder; Signaturstand |
| `blf/core/blf-provisioning/` <!-- d-check:ignore (geplante Datei) --> | update, falls Teil A die Bibliothek nennt | Entfernen senden und bestätigen |
| `iam/application/open-iam-provisioning/src/main/` | update | zuletzt bestätigten Wert eines solchen Felds an den Auftrag geben |
| `iam/testing/open-iam-testing/`, `blf/testing/blf-testing/` | update | Double, das ein Feld in Teilen ändert und nicht liefert; Vertragsfall zur Angabe |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/` | update | Angabe, leer oder nach dem Ergebnis aus slice-554 |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ziele-und-quellen.md` | update | Pflicht zur Angabe; was der Betreiber bei einem solchen Feld nicht sehen kann |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix, Stempel aus den Läufen |

**Zellen.** Alle laufen in `make test` am Double. Es ändert ein Konto in Teilen, nimmt Feld F an, liefert es beim Lesen
nie und zeichnet seinen tatsächlichen Inhalt auf. „Bestätigt“ heißt: vom letzten verifizierten Auftrag geschrieben.

| Zelle | Aufbau | Erwartung | Rote Mutation |
|---|---|---|---|
| N-1 Entfernen | F trägt den bestätigten Wert a, der Auftrag verlangt keinen | Das Entfernen wird gesendet; `VERIFIED` erst nach der Annahme, F ist im Ziel leer | Nicht geliefertes Feld gilt als leer: `VERIFIED` ohne Aufruf |
| N-2 Abgewiesen | wie N-1, das Ziel weist das Entfernen ab | nie `VERIFIED`; Zustand und Code nach dem Grund der Abweisung | Lesen ohne F gilt als Bestätigung |
| N-3 Ausgang unbekannt | wie N-1, Zeitüberschreitung, je eigener Lauf mit und ohne Wirkung im Ziel | nicht `VERIFIED`, bevor ein erneuter Aufruf angenommen ist | Lesen nach dem unbekannten Ausgang gilt als Bestätigung |
| N-4 Kein bestätigter Wert | übernommenes Konto, je eigener Lauf mit leerem F und mit fremdem Wert in F | nach Teil A Nr. 2; nie `VERIFIED` ohne Meldung, während F einen Wert trägt | F gilt als leer |
| N-5 Bestätigter Wert getilgt | wie N-1, der Wert ist im früheren Auftrag nach `SPEC-999` getilgt | Entfernen wird gesendet, ohne den Wert zu kennen | Fehlender Wert gilt als leeres Feld |
| N-6 Mehrwertiges Feld | F trägt a und b bestätigt, der Auftrag verlangt b | a wird entfernt, b bleibt; `VERIFIED` erst nach der Annahme | Allein das leere Feld wird geprüft |
| N-7 Verschwiegenes Feld | Connector liefert F nicht und nennt es nicht | Vertragsfall rot | Fehlende Angabe gilt als „alle Felder geliefert“ |
| N-8 Gegenprobe | Ziel liefert F, F ist leer, der Auftrag verlangt keinen Wert | kein Aufruf, `VERIFIED`; F steht nicht in der Angabe | Entfernen wird immer gesendet |
| N-9 Pseudonymisierter Wert | wie N-1 mit `TOKENIZED`-Attribut, Tresor nicht verfügbar | Entfernen läuft ohne Auflösung, danach `VERIFIED` | Entfernen wartet auf den Tresor |
| N-10 Nach dem Entfernen | nach N-1 ein weiterer Auftrag ohne Wert für F | kein erneuter Aufruf für F | Jeder Auftrag sendet das Entfernen erneut |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Feld beim Lesen | geliefert mit Wert · geliefert leer · nicht geliefert und genannt · nicht geliefert und verschwiegen |
| Zuletzt bestätigter Wert | vorhanden · mehrere · entfernt · getilgt · nie bestätigt |
| Verlangter Inhalt | keiner · ein Teil der Werte · derselbe · ein anderer (slice-664, slice-665) |
| Antwort des Ziels | angenommen · abgewiesen · unbekannt mit Wirkung · unbekannt ohne Wirkung |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Teil A — Festlegung durch den Architect, Bedingung für `open` → `next`.** Die Spezifikation hat für diese Lage keine
Angabe. Der Architect legt fest, und der Text steht mit Review in der Spezifikation:

1. Wo der Connector ein solches Feld nennt: in `MappingCheck` neben `carriedFields`, in `ReadResult` der Bibliothek oder
   in beiden, damit auch andere Fachdomänen gedeckt sind.
2. Was gilt, wenn kein bestätigter Wert vorliegt (N-4): Entfernen vorsorglich senden oder melden.
3. Woran der Auftrag das angenommene Entfernen erkennt, auch nach unbekanntem Ausgang und in späteren Aufträgen (N-3,
   N-10), und ob ein Feld am Auftrag dafür nötig ist.
4. Welcher Vertragsfall die Angabe prüft: `TGT-CT-18` erweitert oder ein neuer.

Danach liest ein Reviewer N-1 bis N-10 gegen den Wortlaut.

**Start** (`next` → `in-progress`):
[slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md),
[slice-664](slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) und
[slice-665](slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md) liegen in `done/`, kein Slice in
`in-progress/` ändert die Form des Auftrags, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor ein Slice schließt, dessen Connector ein Konto in Teilen ändert und ein Feld
schreibt, das sein Ziel beim Lesen nicht liefert; das prüft der Planner an der Closure von slice-554 und slice-501 bis
slice-505.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegung verlangt ein neues Feld an vorhandenen
  Aufträgen samt Umstellung des Bestands; dann trägt sie ein eigener Slice davor.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut aus Teil A nicht herstellbar.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Legt Teil A die Angabe in die Bibliothek, ändert sich deren Vertrag nach dem ersten Signaturstand aus slice-824 und
  slice-541. Eine frühe Entscheidung vermeidet das. — **Ausgang:** bei der Closure.
- Ein vorsorgliches Entfernen ohne bestätigten Wert kann einen von Hand gesetzten Wert löschen. — **Ausgang:** bei der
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
