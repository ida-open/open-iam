# Slice slice-741: Sperre am Ziel endet von selbst

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i) ·
[ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md) (Entscheidungen 4 und 5)

**Berührte Spec-Stellen:** `SPEC-678` Nr. 1 („Ergebnis eines `apply`“, Sperren und belegtes Ziel) · `SPEC-682`
(`PTC-CT-17` (k), ohne `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Kann ein Connector eine Sperre am Ziel nicht mehr freigeben, ist sie nach höchstens fünf Minuten trotzdem weg,
und nichts aus seinem Entwurf wird wirksam. Stellt eine Einstellung des Ziels das nicht sicher, schreibt der Connector
nichts unter einer Sperre und meldet das Ziel als belegt.

**Herkunft:** einer von achtunddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-24 aus
[slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md) abgetrennt: Mit (j) und (k) wäre er für ein
Review zu groß. Grundlage ist [ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md)
mit ihrem [Review](../../../reviews/2026-12-24-adr-0228-review.md). Der Slice ist nur angelegt; den Bau gibt allein der
Nutzer eigens frei.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Entwurf, Verwerfen und liegen gebliebener Rest (`PTC-CT-17` (a) bis (j)) — geliefert mit
  [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md).
- Sperre als Träger von `partsGuarded` (`PTC-CT-16`) —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Warten des Auftrags, Meldung und Weiterlauf nach der Korrektur, Freigabe der Sperre nach `STOP` und nach einem Fehler
  bei stehender Verbindung — [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md) (BZ-19,
  BZ-21, BZ-22).
- Zeitgrenzen je Zielaufruf und die Prüfung vor dem Senden (`PTC-CT-28`) —
  [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md); hier geht es allein um die Sperre.
- Doppelter Wechsel der Einstellung zwischen den beiden Lesungen und ein stehender Prozess bei weiter antwortender
  Verbindung — als Grenze akzeptiert ([ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md)).
- `iam` — Keycloak kennt keine Sperre; [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
  (U-64).
- Umsetzung in den Connectoren externer Fachdomänen — sie liegen außerhalb dieses Repositories; hier entsteht der
  Vertragsfall, gegen den sie laufen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ende der Sperre:** `PTC-CT-17` (k) nach Netzausfall, angehaltenem Prozess und wartendem `beforeWrite`; SP-1 bis
      SP-3 und SP-9 sind grün, ihre Mutationen rot.
- [ ] **Einstellung des Ziels:** zweimal gelesen, falsch oder nicht sichtbar meldet belegt; SP-4 bis SP-8 sind grün,
      ihre Mutationen rot.
- [ ] **Dokumentation:** Die Connector-Dokumentation nennt die Frist, die eigene Zeitgrenze, beide Lesungen und die
      Angabe, ab wann ein geänderter Wert gilt. Die Betriebsdokumentation nennt, dass bei falscher Einstellung alle
      Aufträge warten, die unter der Sperre schreiben, auch Entzüge, wie der Betreiber das behebt und welche Grenzen
      bleiben.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 681, 673, 675, 674, 678 und 733 bleiben grün, auch G-1 bis G-4 und der
      Übergangsfall „Rest der Lease und Startprüfung bis slice-716“.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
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

Den Connector-Vertrag und den Fake-Connector legt
[slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) an, die übrigen Pfade
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md); vor `next/` wird
die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-17` (k). Das Ziel des Fake-Connectors beendet die Sperre einer verstummten Sitzung nach seiner Einstellung; einstellbar sind Wert, Leserecht darauf, Störung beim Lesen und die Zeit, ab der ein geänderter Wert für neue Sitzungen gilt. Das Netz fällt ohne Abmeldung aus, der Ablauf des Connectors lässt sich anhalten und fortsetzen, `beforeWrite` hält steuerbar an |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Läufe in `make contract-test`; Matrix neu erzeugt |

Träger C ist der Connector-Vertrag am Fake-Connector in `make contract-test`, je Operation und mit steuerbarer Uhr an
Ziel und Connector. „Frei“ heißt: Ein anderer kann schreiben, und das nächste `apply` kann beginnen. „Falsche
Einstellung“ heißt: zu lang, abgeschaltet oder nicht sichtbar.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| SP-1 Netz fällt aus | C, `PTC-CT-17` (k) | Ohne Abmeldung, je vor dem Füllen und zwischen Füllen und Commit: spätestens fünf Minuten nach dem Ausfall frei, nichts aus dem Entwurf wirksam | Ziel hält die Sperre einer verstummten Sitzung; Frist über fünf Minuten |
| SP-2 Prozess angehalten | C, `PTC-CT-17` (k) | Je vor dem Füllen und zwischen Füllen und Commit: spätestens fünf Minuten nach dem Anhalten frei. Danach läuft der Prozess weiter: Auch dann wird nichts aus dem Entwurf wirksam | Connector baut nach dem Weiterlaufen eine neue Sitzung auf und übernimmt; Ziel hält die Sperre, bis der Prozess endet |
| SP-3 `beforeWrite` kehrt nicht zurück | C, `PTC-CT-17` (k) | Bei stehender Verbindung: Der Connector trennt selbst, spätestens fünf Minuten nach dem Aufruf ist das Ziel frei. Kehrt `beforeWrite` danach mit `PROCEED` zurück, sendet er nichts mehr | Zeitgrenze läuft im selben Ablauf wie `beforeWrite`; keine eigene Zeitgrenze; sendet nach dem Trennen |
| SP-4 Falsche Einstellung | C, `PTC-CT-17` (k) | Je ein Lauf: Wert zu lang, abgeschaltet, leere Antwort ohne Leserecht: `STOPPED` mit deklariertem Grund, der die Einstellung bezeichnet, `beforeWrite` nicht gerufen, kein Füllen; danach kann ein anderer sofort schreiben. Ist der Wert zulässig und gilt er: derselbe Aufruf `APPLIED` | Zu langer Wert angenommen; 0 gilt als zulässiger Wert; leere Antwort gilt als zulässiger Wert; falsche Einstellung als `REJECTED` gemeldet; als `RETRYABLE` gemeldet; Grund fehlt |
| SP-5 Lesen vorübergehend gestört | C, `PTC-CT-17` (k) | Je bei der ersten und bei der zweiten Lesung: `RETRYABLE` mit `CONNECTOR_RETRYABLE`, `beforeWrite` nicht gerufen, kein Füllen; danach kann ein anderer sofort schreiben | Störung als falsche Einstellung gemeldet (`STOPPED`); mit dem Wert der anderen Lesung weiter |
| SP-6 Wert nach dem ersten Lesen zu lang | C, `PTC-CT-17` (k) | Die zweite Lesung unter der Sperre zeigt ihn: Sperre sofort frei, `STOPPED` wie SP-4 | Einstellung allein vor dem Aufbau gelesen; Sperre nach der zweiten Lesung behalten |
| SP-7 Wert beim Aufbau zu lang | C, `PTC-CT-17` (k) | Vor dem Lesen unter der Sperre wird er zulässig: `STOPPED` wie SP-4 | Einstellung allein unter der Sperre gelesen |
| SP-8 Wert gilt erst später | C, `PTC-CT-17` (k), wiederholt | Der Wert wechselt von abgeschaltet auf zulässig, `apply` beginnt, sobald das Ziel ihn zeigt, danach fällt das Netz aus: Nach fünf Minuten ist das Ziel frei, oder das `apply` hat die Sperre nicht genommen. Das Ziel lässt den Wert für neue Sitzungen einmal sofort, einmal später gelten. Zusatz nach `SPEC-678` Nr. 1: Die Beschreibung des Connectors nennt diese Zeit; kann er nicht ausschließen, dass seine Sitzung in ihr entstand, `STOPPED` wie SP-4 | Wert unmittelbar nach der Änderung als geltend genommen; Beschreibung nennt die Zeit nicht, und der Connector schreibt trotzdem |
| SP-9 Wann (k) entfällt | C, Zusatz nach `SPEC-678` Nr. 2 | Nimmt der Connector am Ziel keine Sperre, steht (k) mit diesem Grund als `notApplicable` im Nachweis. Hängt die Dauer von keiner Einstellung ab, entfallen allein SP-4 bis SP-8 mit Grund. Nimmt er eine Sperre, entfallen SP-1 bis SP-3 nie. Fehlt ein Lauf ohne Grund: X-34 (slice-733) | (k) trotz Sperre als `notApplicable` angenommen; mit den Läufen zur Einstellung entfallen auch SP-1 bis SP-3 |

Alle Zellen sind noch ungeprüft. Nach diesem Slice fehlt `PTC-CT-17` allein der Lauf zu `unguardedClasses` (slice-663);
der Nachweis nennt ihn als ausstehend, und `PTC-CT-17` gilt bis dahin als nicht bestanden (slice-678, „Stand bis
slice-663“).

**Satztabelle** (`SPEC-678` Nr. 1, „belegtes Ziel“ ab „Als belegt gilt es auch“, und `PTC-CT-17` (k)):

| Aussage | Zelle oder Ausnahme mit Grund |
|---|---|
| Belegt, solange eine Einstellung des Ziels keine Sperre zulässt | SP-4 |
| Ein fehlendes Recht ist sonst keine Belegung | Ausnahme: slice-688 (BZ-20) |
| Sperren vor `beforeWrite` nehmen, mit dem Ende des `apply` freigeben | Ausnahme: slice-688 (BZ-17, BZ-19); hier in SP-4 bis SP-7 ohne `beforeWrite` |
| Nicht freigebbar: Ende innerhalb von fünf Minuten | SP-1, SP-2, SP-3 |
| Antwortet seine Seite nicht mehr, beendet das Ziel die Sperre | SP-1, SP-2 |
| Wartet allein sein Ablauf, trennt er, gleich worauf er wartet, und sendet nichts mehr | SP-3; Warten auf eine Antwort des Ziels: slice-716 (ZG-1, ZG-4) |
| Lesen vor dem Aufbau und noch einmal unter der Sperre | SP-6, SP-7 |
| Geänderter Wert gilt später, als das Ziel ihn zeigt | SP-8 |
| Abgeschaltet, zu lang oder nicht gezeigt, auch leer: Sperre nicht nehmen oder sofort freigeben, `STOPPED` mit eigenem Grund | SP-4, SP-6, SP-7 |
| Der Auftrag wartet und läuft nach der Korrektur von selbst weiter | Ausnahme: slice-688 (BZ-21) |
| Lesen vorübergehend gestört: `RETRYABLE` mit `CONNECTOR_RETRYABLE` | SP-5 |
| Nichts aus dem Entwurf wird wirksam, auch nicht nach dem Weiterlaufen | SP-1, SP-2, SP-3 |

**Fitness Function von [ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md)** (alle
`make contract-test`); die übrigen Zeilen ordnet slice-733 zu:

| Mutation | Zelle |
|---|---|
| Einstellung allein vor dem Aufbau · allein unter der Sperre gelesen | SP-6 · SP-7 |
| Leere Antwort · 0 gilt als zulässiger Wert | SP-4 |
| Falsche Einstellung als `REJECTED` · als `RETRYABLE` gemeldet | SP-4 |
| Wert unmittelbar nach einer Änderung als geltend genommen | SP-8 |
| Zeitgrenze läuft im selben Ablauf wie `beforeWrite` | SP-3 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Hindernis | keines · Netz aus · Prozess steht · `beforeWrite` kehrt nicht zurück; danach weiter · nicht |
| Zeitpunkt | vor dem Füllen · zwischen Füllen und Commit |
| Ende der Sperre am Ziel | ohne Einstellung · nach Einstellung |
| Gezeigter Wert, je erste und zweite Lesung | zulässig · zu lang · abgeschaltet · leer · Lesen gestört |
| Geltung eines geänderten Werts | sofort · später, Zeit genannt · nicht genannt |

Paare der beiden Lesungen: Zeigt die erste keinen zulässigen Wert, gibt es keine zweite (SP-4, SP-5, SP-7). Nach einer
zulässigen ersten zeigt die zweite zulässig (SP-4, letzter Lauf), zu lang (SP-6) oder ist gestört (SP-5). Abgeschaltet
und leer bei der zweiten sind je ein Zusatzlauf zu SP-6.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat SP-1 bis SP-9 gegen die Spezifikation gelesen; der Bericht liegt nach
der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Nutzer hat den Bau dieses Slice eigens
freigegeben.

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor [slice-734](slice-734-offenen-aufruf-nach-verlorener-lease-fuehren.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Vertragsfall geht nicht in einem Review durch; die Naht
  liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Lauf ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Das Ziel des Fake-Connectors bildet das Ende der Sperre nach. Ob ein echtes Ziel sich so verhält, belegt erst der
  Vertragslauf seines Connectors. — **Ausgang:** bei der Closure.
- Ob ein Ziel einen geänderten Wert schon zeigt, bevor er gilt, ist an dem Ziel nicht gemessen, das den Anlass gab. Bis
  dahin hat ein Connector dafür den Nachweis nicht. — **Ausgang:** bei der Closure.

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
