# Slice slice-740: Tresor auf den neuen Schlüssel umstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (c),
Boundary „Wechsel des Schlüssels“, „gleichzeitige Anlage“ und „Vernichtung nach dem Wechsel“, Negative „neuer Schlüssel
fehlt einer Instanz“) · [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md)

**Berührte Spec-Stellen:** `SPEC-236` Nr. 5, 7 und 8 j) · `SPEC-239` Nr. 7 ·
`SPEC-241` Nr. 2 b), c) und Nr. 3 · `SPEC-242` (`PSEUDO-E2E-014`, `-020`) · `SPEC-004` · `SPEC-057` (`SEC-116`) ·
`ARC-061` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Lauf `REKEY_VAULT` stellt Siegelung und Suchschlüssel der Tresoreinträge auf die neuen Schlüssel um, ohne
den Objektzustand zu ändern. Das Audit nennt je Lauf die Zahl der Objekte, und der Betreiber erkennt, wann er den alten
Schlüssel vernichten darf.

**Herkunft:** Teil C aus dem [Planreview](../../../reviews/2026-12-24-slice-280-plan-review.md) zu slice-280 (F-2).

**Zusage:** Mit diesem Teil ist der Migrationsauftrag aus
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) gebaut. Der Slice
entfernt die Grenze, die [slice-280](../in-progress/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) und
[slice-739](slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) in der Anwenderdokumentation
gesetzt haben. Zwei Teile belegen andere: die Gleichheitsauswahl und die Rückführung über ihren Port (unten).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Gleichheitsauswahl aus `PSEUDO-E2E-014` und M1, solange `findByAttribute` fehlt — wer von diesem Slice und
  [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) später schließt, fährt sie.
- Nicht die Regel `eq` aus `PSEUDO-E2E-014` —
  [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
- Nicht die Rückführung über `ReidentificationPort` nach dem Lauf (`PSEUDO-E2E-009`, `-020`) —
  [slice-168](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md) folgt auf
  [slice-279](slice-279-produktive-rueckfuehrung-anbinden.md) und auf diesen Slice. Hier öffnet
  `Pseudonymizer.reidentify` den Eintrag; wer von slice-279 und diesem Slice zuerst baut, legt die Funktion an.
- Nicht der Lauf über 501 Objekte — [slice-168](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md);
  hier liegen mehrere Gruppen mit kleiner Gruppengröße.
- Nicht `PSEUDO-E2E-017` und `-021` — [slice-463](slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md)
  schneidet sie zu.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Umstellung:** `REKEY_VAULT` siegelt jeden Eintrag neu und ergänzt seine Suchschlüssel, ohne einen gültigen zu
      verlieren und ohne den Objektzustand zu ändern (C1 bis C5).
- [ ] **Versuche und Audit:** Gezählte und nicht gezählte Versuche sind getrennt; Laufereignis und Ereignis `MIGRATION`
      nennen Ausgang und Zahl ohne Werte (C6, C7, M1, M2).
- [ ] **Betrieb:** `PSEUDO-E2E-014` ohne Regel und Auswahl und `PSEUDO-E2E-020` laufen in der Basiskomposition; `make
      e2e-embedded` belegt `SEC-116` (C8 bis C11).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [ ] Die Kriterien aus **Bezug** tragen je mindestens einen bestandenen Fall mit `@spec`-Tag, der Kennung, Kriterium
      und Teil nennt; den Teil Anlage von „neuer Schlüssel fehlt einer Instanz“ belegt
      [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) (L7).
- [ ] `docs/user/pseudonymisierung.md` führt die Grenze aus slice-280 und slice-739 nicht mehr.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      jedes E2E-Target nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security/src/main/` · `…/security/pseudonym/` | update | Laufart `REKEY_VAULT` im Laufpfad aus slice-739 |
| `…/security/pseudonym/`, Öffnen eines Tresoreintrags (`reidentify`, `SPEC-237` Nr. 5) | neu, wenn slice-279 es noch nicht gebaut hat | Der Lauf und C11 öffnen über dieselbe Funktion; slice-279 nutzt sie danach mit. Wer zuerst baut, legt sie an |
| `PseudonymVault` (`getForUpdate`, `reseal`), gemeinsame Bildung der Siegelung | lesen | gebaut mit [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) und slice-317 |
| `blf/core/blf-security/src/test/`, `blf/testing/blf-testing/src/test/` | neu | Unit-Zellen |
| `referenzanwendung/src/durchstich/` | neu | E2E-Zellen mit zwei Instanzen und gesteuertem Provider |
| `komposition/Basiskomposition.kt` (`referenzanwendung`) | update | Tresor und Provider am Laufpfad binden |
| `tools/repo/process-proof/soll.tsv` | update | abgeleiteter Stand, falls sich die Komposition ändert |
| `docs/user/pseudonymisierung.md` | update | Grenze entfernen |
| `harness/README.md`, `harness/sensors/durchstich.md` | update | neue Fälle der Targets (`AGENTS.md` §4) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Matrix nach Klassen.** Die Zellen sind im
[Planreview](../../../reviews/2026-12-24-slice-739-740-plan-review.md) gelesen, gefahren ist noch
keine. Unit läuft in `make test`, Integration in der PostgreSQL-Einheit, E2E in `make e2e-embedded`.

M1 und M2 stammen aus dem ungeteilten slice-280; M1 trägt die Vorbedingung aus F-5 und führt die Auswahl nach §1 nicht.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| C1 | gebundene Lesung in beiden Reihenfolgen: (a) eine andere Transaktion hält den Eintrag mit geänderter Referenz, dann bindet ihn die Gruppe; (b) die Gruppe hält ihn, dann will ihn die andere ändern | der jeweils Zweite wartet und arbeitet auf dem festgeschriebenen Stand; am Ende neue Siegelung, vollständige Suchschlüssel und die Zahl der Referenzen beider Wirkungen | E2E | `get` statt `getForUpdate` |
| C2 | Erhalt der Suchschlüssel: je ein lesbarer, ein mit `destroyedAt` genannter, ein in dieser Instanz unbekannter | lesbare ergänzt; allein der vernichtete entfernt; der unbekannte bleibt | Unit | Suchschlüssel durch die eigenen ersetzt |
| C3 | Objekt mit mehreren Versionen und Token; Token von zwei Objekten; mehrere Gruppen; Abbruch und Übernahme nach Gruppe 1 | jeder Eintrag einmal umgestellt, Fortsetzung am `cursor`, alter Halter ohne Wirkung; Objektversionen unverändert | E2E | nur die geltende Version; `cursor` vor dem Commit |
| C4 | bisheriger Schlüssel mit `revokedAt`, mit `compromisedFrom`, mit `destroyedAt` | die ersten beiden öffnet der Lauf; beim dritten nach der Festlegung aus §4 Nr. 3 | Unit | widerrufener Schlüssel öffnet nicht |
| C5 | Eintrag zu einer gespeicherten Version fehlt; Konflikt am gelesenen Bestand | nach `SPEC-235` Nr. 3 ohne Wirkung; Konflikt: Gruppe zurückgerollt und wiederholt | Unit | fehlender Eintrag übersprungen |
| C6 | nur der aktive Schlüssel weicht ab, je `MAC` und `VAULT`, öfter als `MAX_RECALC_ATTEMPTS`; danach stellt die Instanz um; Paar: zugleich fehlt ein gebrauchter Schlüssel | `PENDING`, `attempts` wie vor der Übernahme, `nextRunAt` um das Intervall später; danach `COMPLETED`; im Paar zählt der Versuch | Unit | Versuch zählt; abweichender Schlüssel geht vor |
| C7 | Ereignis `MIGRATION`: ohne Quarantäne; Quarantäne nach Gruppe 1 und Wiederaufnahme; Quarantäne ohne Gruppe | je Lauf des Auftrags genau eines, `objectCount` je committete Objekte, Summe gleich der Objektzahl; ohne Klartext und Pseudonym | Unit | Ereignis je Gruppe; Zählung aus `processed` |
| M1 | Der Abgleich auf B hat den Schlüssel als aktiven erfasst (`activatedAt`), bei `VAULT` auch die Zeile; danach fehlt er in `keys` von A, je `MAC` und `VAULT`. A führt den Lauf `REKEY_VAULT` bis `MAX_RECALC_ATTEMPTS` aus; danach Anlage mit demselben Klartext auf Instanz B, je stabil und rückführbar | Jeder Versuch endet mit `PSEUDONYMIZATION_UNAVAILABLE` und zählt (`SPEC-241` Nr. 2 b)), am Ende steht `QUARANTINED`; `cursor`, `processed` und Tresoreinträge bleiben unverändert; die Anlage auf B trägt dasselbe Pseudonym wie zuvor; nach `resume` auf B endet der Lauf `COMPLETED` | E2E | A verarbeitet die Gruppe mit ihrem kürzeren Schlüsselbestand; der Versuch zählt nicht |
| M2 | Ein Lauf endet nach `MAX_RECALC_ATTEMPTS` in `QUARANTINED`, je eigener Lauf: (a) jeder Versuch scheitert mit `TransactionFailed` aus dem Tresor, je eigener Lauf mit `UNAVAILABLE`, mit `OUTCOME_UNKNOWN` und mit `CONFLICT` bis `TRANSACTION_MAX_ATTEMPTS`; (b) der Provider ist jedes Mal nicht verfügbar, je eigener Lauf mit ausgefallenem Aufruf und mit erreichter Siegelungsgrenze (`SPEC-246`); (c) zuerst (b), beim letzten Versuch (a); (d) zuerst (a), beim letzten (b); (e) zuerst (a), beim letzten läuft die Lease ab. Die Ausnahmen der Fälle tragen einen erkennbaren Text | Genau ein Laufereignis am Ende mit `outcome` `QUARANTINED` und `reasonCode` (a) `PERSISTENCE_UNAVAILABLE`, (b) `PSEUDONYMIZATION_UNAVAILABLE`, (c) `PERSISTENCE_UNAVAILABLE`, (d) `PSEUDONYMIZATION_UNAVAILABLE`, (e) `RECALCULATION_ATTEMPTS_EXHAUSTED`; keine Meldung, keine Ursache, kein Wert (`SPEC-241` Nr. 2 c), `SPEC-236` Nr. 5 und Nr. 8, `SPEC-004` e)) | Unit | Jeder Ausfall ist `PSEUDONYMIZATION_UNAVAILABLE`; es gilt der Code des ersten Versuchs; bei (e) gilt der Code des vorletzten; immer `RECALCULATION_ATTEMPTS_EXHAUSTED`; allein `UNAVAILABLE` ergibt `PERSISTENCE_UNAVAILABLE`; die Meldung der Ausnahme steht im Ereignis |
| C8 | `PSEUDO-E2E-014`, stabil: weiteres Objekt mit K, gleichzeitige Anlagen mit K und mit neuem Klartext, O3 ohne `@Unique`, S1 vernichtet | nach `SPEC-242` ohne Regel und Auswahl; nach `PURGE_KEY_FORMS` keine Zeile unter S1, K wird angenommen | E2E | Eindeutigkeit allein unter dem aktiven Schlüssel |
| C9 | `PSEUDO-E2E-014`, rückführbar: Anlage mit K, gleichzeitige Anlagen in beiden Reihenfolgen, Anlage während des Laufs | je Klartext ein Eintrag und ein Token; mit `@Unique` `UNIQUENESS_VIOLATED` | E2E | Suche allein unter dem aktiven Schlüssel |
| C10 | `PSEUDO-E2E-014`, Umstellung: Anlage während der Einführung; S2 fehlt in `keys` einer Instanz: Anlage und Gruppe, auch eines Laufs aus dem Wechsel des Tresorschlüssels; Instanz mit S1 als aktivem | die Einführung hält niemanden an; danach enden Anlage und Gruppe, der Versuch zählt bei fehlendem S2 und zählt nicht bei S1 als aktivem; Scanner ohne Fund; kein Tresoreintrag verliert einen Suchschlüssel unter einem nicht vernichteten Schlüssel | E2E | noch nicht erfasster Schlüssel gilt als gebraucht |
| C11 | `PSEUDO-E2E-020` (a) bis (g), `SEC-116` | `list` und `read` nennen je Schritt die Läufe, aus denen `SPEC-241` Nr. 3 die Vernichtung erlaubt oder nicht; nach V0 und V1 öffnet `reidentify` jeden Eintrag | E2E | `sealKeyId` der aktuellen statt der Zeile bei der Anlage |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-239` Nr. 7: Systemkontext, Klartext nur im Speicher der Gruppe, keine Ausgabe | C7, C10 (Scanner) |
| Nr. 7 a): keine Freigabe je Objekt; kein anderer Lauf öffnet einen Eintrag | C3; Probe: Review am Aufrufer von `reidentify` und Tresor |
| Nr. 7 b): ein Ereignis je Lauf des Auftrags, `objectCount`, Summe | C7 |
| `SPEC-241` Nr. 2 b): Bindung, neue Siegelung, Suchschlüssel, Objektzustand | C1 bis C3 |
| Nr. 2 b): fehlender Eintrag, Konflikt | C5 |
| Nr. 2 b): Voraussetzungen der Gruppe, Vorrang des fehlenden Schlüssels, nicht gezählter Versuch, `nextRunAt` | C6, C10, M1 |
| Nr. 2 b): bleibt ohne umgestellte Instanz in `PENDING` | C6; das fehlende Signal ist die ausgewiesene Grenze |
| Nr. 2 b): Ausfall von Provider oder Tresor und Siegelungsgrenze zählen | M2 (a) und (b) |
| Nr. 2 b): widerrufener und kompromittierter Schlüssel öffnet; vernichteter nach §4 Nr. 3 | C4 |
| Nr. 2 c): Laufereignis und `reasonCode` | M2 |
| Nr. 3: Formen unter neuem und altem Schlüssel, Eindeutigkeit | C8, C9 |
| Nr. 3: gleiche Ergebnisse vor, während und nach dem Lauf | C9, C11; Auswahl nach §1, Rückführung über den Port [slice-168](slice-168-szenarien-der-rueckfuehrung-und-der-laeufe-mit-dem-kern.md) |
| Nr. 3 (1) bis (3) und Beispiel | C11 |
| `SPEC-236` Nr. 8 j): gebundene Lesung | C1 |
| `PSEUDO-E2E-014`: Regel `eq` | Ausnahme: Träger [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md), Zelle E2 |
| `PSEUDO-E2E-014`: Gleichheitsauswahl | Ausnahme mit Bedingung nach §1: [slice-304](slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md), wenn er später schließt; sonst Teilfall in C8 und C10 |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „neuer Schlüssel fehlt einer Instanz“: Migrationsauftrag und Pseudonym auf den anderen Instanzen | M1; Gleichheitsabfrage wie die Zeile darüber |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md), Fitness Function: `VLT-CT-07`; im Lauf Objektzustand und Gruppenfortschritt | erster Teil gebaut mit slice-638; zweiter C1 und C3 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile E2E zu `PSEUDO-E2E-014` | [slice-636](slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md), Fitness Function: `make pseudonymization-e2e-*`, Berichtsprüfung, `make security-negative-test`, `make conformance-check` | Ausnahme: Diese Targets gibt es noch nicht; die Fälle liegen in den Stufen oben. Den formalen Nachweis schneidet [slice-463](slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) zu |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): Kern IAM-frei (`ARCH-NEG-09`); [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): kein Datenbanktreiber im Kern | `make architecture-check` und `make architecture-fixtures` in `make gates` |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): `ARCH-NEG-11`, Zugriff auf Provider und Tresor allein aus `ARC-061`; Abgleich der Verfahren | Review; der Slice führt kein neues Verfahren ein |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): `PERS-CT`, Driving-Port-Szenarien | `make contract-test`; kein Port ändert sich, die Szenarien bindet slice-739 |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): E2E-031 bis -034 | Ausnahme: anderer Gegenstand |
| DoD Umstellung / Versuche und Audit / Betrieb | C1 bis C5 / C6, C7, M1, M2 / C8 bis C11 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-24 nach Angabe des Koordinators freigegeben, nach bestandener Prüfung.
Das [Planreview](../../../reviews/2026-12-24-slice-739-740-plan-review.md) blockiert den Start nicht; eine Nachschau
braucht es nur, wenn eine Antwort des Architects den Schnitt ändert. Entschieden ist auch: kein Release zwischen
slice-280 und slice-740.

**Start** (`next` → `in-progress`), alle drei:

1. [slice-739](slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) liegt in `done/`.
2. Der Architect hat festgelegt, was `total` bei `REKEY_VAULT` zählt und wann es feststeht (`SPEC-241` Nr. 2); der
   Wortlaut auf `main` lässt es offen. C3, C7 und M1 bekommen danach die Erwartung zu `total`.
3. Der Architect hat festgelegt, was der Lauf mit einem Eintrag tut, dessen Tresorschlüssel schon vernichtet ist.
   `SPEC-240` Nr. 3 nennt den Eintrag unlesbar, `SPEC-241` Nr. 2 b) sagt nicht, ob der Lauf ihn übergeht oder in der
   Quarantäne endet. C4 bekommt danach die Erwartung.

slice-304 und slice-615 sind keine Startbedingung: Auswahl und Regel tragen nach §1 andere. Liegt slice-304 beim Start
in `done/`, nimmt §3 die Auswahl als Teilfälle in C8, C10 und M1 auf.

**Rückführungen**

- `in-progress` → `next` (Zerlegung): Die Fälle mit zwei Instanzen (C8 bis C11) passen nicht in einen Lauf; dann bilden
  sie einen eigenen Slice, und die Grenze in der Anwenderdokumentation bleibt bis zu seinem Ende.
- `in-progress` → `open` (blockiert): Der Laufpfad aus slice-739 trennt gezählte und nicht gezählte Versuche nicht und
  braucht dafür eine andere Tabelle.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst.

- Eine übernommene Lease verdoppelt Fortschritt oder die Zahl im Ereignis `MIGRATION`. — **Ausgang:** bei der Closure
  (C3, C7).
- Der Abschluss eines Laufs wird mit einem Schlüsselwechsel verwechselt, obwohl `sealKeyId` die frühere Zeile zeigt. —
  **Ausgang:** bei der Closure (C11).
- Läufe, die seit slice-280 in `PENDING` liegen, tragen ein älteres `sealKeyId` als die Zeile. Sie laufen wie jeder
  andere; der Aufwand für mehrere Läufe je Attribut ist nicht gemessen. — **Ausgang:** bei der Closure.
- Schließen slice-304 und dieser Slice nebeneinander, kann jeder den anderen für den Träger der Auswahl halten. —
  **Ausgang:** bei der Closure; wer als Zweiter nach `main` geht, trägt sie.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-security`, `blf-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md). Beim Anlegen keine passende offene Beobachtung zugeordnet.

Alle berührten Sub-Areas GF.
