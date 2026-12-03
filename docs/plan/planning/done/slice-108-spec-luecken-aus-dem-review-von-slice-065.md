# Slice slice-108: Spec-Lücken aus dem Review von slice-065

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-137` Nr. 11 c) (2) · `SPEC-220` Nr. 5 b) · `SPEC-185` Anm. 2 ·
`SPEC-041` e) · `SPEC-141` Nr. 5 · `SPEC-220` Nr. 6 a) · `SPEC-450` Nr. 2 (`differences`, `matchValue`) ·
`SPEC-166` · `SPEC-341` Nr. 1 a) — alle in `spec/specification.md`.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-108.

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Zwei Spec-Lücken, die das Review zu `slice-065` offen gelassen hat, haben ihre Fassung in der Spezifikation:
N-2 (zwei Sätze nicht lesbar, LOW) aus der [Nachschau](../../../reviews/2026-12-02-slice-065-nachschau.md) und F-12
(`Difference` ohne Art, INFO) aus dem [Review](../../../reviews/2026-12-02-slice-065.md). Zu F-12: `SPEC-450` Nr. 2
führt `differences[] { kind, name, old?, new? }`, und dieses `kind` benennt die Operation (`ASSIGN`, `REVOKE`, …),
während `SPEC-452` Nr. 3 die Art der Zuordnung (`REALM_ROLE`, `CLIENT_ROLE`, `GROUP`, …) als `kind` des `TargetGrant`
führt. Spezifikation und Port trennen Differenz und Art also schon; offen ist, ob die Differenz einer Zuordnung die Art
mitführt. Ohne sie sind zwei `REVOKE viewer` (Realm-Rolle, Client-Rolle) in einer Auskunft nicht zu unterscheiden.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Code** — die Änderung ist allein ein Text der Spezifikation; ein Code-Träger für `Difference` (falls die
  Festlegung ihn verlangt) wäre ein eigener Slice, weil Code und Spec je einen eigenen Review tragen.
- **Lastenheft und Sicht** — die Sicht ist abgeleitet und ändert sich nicht; das Lastenheft sagt zu, was gilt, und
  verlangt hier nichts Neues (Konfliktregel Lastenheft › Spezifikation › Architektur: die Spezifikation präzisiert).
- **`Retry-After` (N-1 der Nachschau)** — Gegenstand eines anderen Slice, nicht dieses; eine Festlegung zur Wartezeit
  nach 429 ändert `SPEC-166` und den Code und gehört nicht in eine Wortlaut-Korrektur. Der klärende Halbsatz zur
  Formel in `SPEC-166` (DoD Punkt 1) ändert keine Wartezeit und ist davon ausgenommen.
- **Tests und Pflichtfälle (N-3 der Nachschau)** — Gegenstand eines anderen Slice; dieser Slice schreibt keinen
  Pflichtfall, auch keinen zu F-12.
- **Spec-Lücke „abgewiesener Wert“ in `TGT-CT-12` (Review `slice-107` Nr. 5)** — Gegenstand eines anderen Slice,
  [slice-115](../in-progress/slice-115-spec-luecke-abgewiesener-wert-in-tgt-ct-12.md); die Zeile `TGT-CT-12` gehört ihm.
- **Weitere Findings des Reviews zu `slice-065`** — F-1 bis F-9 sind behoben oder geschlossen; F-10, F-11 und F-13 sind
  INFO ohne Spec-Lücke und tragen ihren Ausgang im Review.

## 2. Definition of Done

Drei Liefer-Punkte:

- [x] **(1) Halbsatz in `SPEC-137` Nr. 11 c) (2) (N-2):** Der Halbsatz „statt auf den nächsten Versuch zu warten, wo
      das Ziel dafür getrennte Aufrufe oder Transaktionen kennt, mit ihnen“ ist in zwei lesbare Sätze gefasst: was
      gilt, wo das Ziel getrennte Aufrufe kennt, und was für ein Ziel gilt, das alle Entzüge in einer Transaktion
      sendet. Der Wortlaut folgt der Aussage von `SPEC-450` Nr. 6 f); der Gehalt der Festlegung bleibt.
      Dazu kommt in `SPEC-166` ein klärender Halbsatz: Die Formel mit `Retry-After` gilt für jede Antwort, die das Ziel
      mit einem `r` beantwortet, auch bei unbekanntem Ausgang und nicht lesbarem Istzustand (Review `slice-106`, F-4).
- [x] **(2) Satz in `SPEC-220` Nr. 5 b) (N-2):** „Ihr Entzug fehlt nicht“ nennt, wessen Entzug gemeint ist (der einer
      verlangten Zuordnung, deren Art oder Form das Ziel nicht kennt), und sagt, was daraus folgt; der Satz ist ohne
      Rückgriff auf den vorigen lesbar. Dazu legt die Spezifikation fest, ob ein `revokedAt` gleich dem Zeitpunkt der
      Aktivierung als widerrufen gilt (`SPEC-185` Anm. 2 „`revokedAt` vor der Aktivierung“ und `SPEC-041` e) lassen es
      offen; der Code liest es als widerrufen, `<=`; Spec-Lücke aus der Nacharbeit zu `slice-066`).
      Ebenso legt sie zwei Lücken aus `slice-048` fest: den Vorrang bei einer Weiterleitung auf einen anderen Server und
      zugleich niedrigere Transportsicherheit (`SPEC-141` Nr. 5; gebaut ist `SCOPE_VIOLATION`) und den Ausgang bei der
      Standard-Rolle in der Zielvorgabe (`SPEC-220` Nr. 6 a); gebaut ist `MAPPING_VIOLATION` wie bei unbekannter Art,
      wenn die Positivliste sie nennt; sonst `PRIVILEGE_EXCEEDED`, im Teilfall ohne Treffer und ohne ausstehenden
      Entzug liefert der Code noch `MAPPING_VIOLATION`, Träger `slice-118`).
- [x] **(3) matchValue und subjectPersonIds:** Die Spezifikation legt fest, ob `TargetObject.matchValue`
      nullbar ist (`SPEC-450` Nr. 2 führt es als Wert; der Bau trägt es nullbar: R-42 in CO-008), und was
      `subjectPersonIds` trägt, wenn keine Person gesetzt ist (eine Dienstidentität ohne Ziel von
      `identity_responsible`; Lücke aus dem Review von `slice-110`/`slice-060`: die Spezifikation sagt „nie leer“,
      nicht, was dann gilt). Die Art der Zuordnung in der Differenz (F-12 aus `slice-065`) legt der Spec-Commit der
      Nacharbeit zu `slice-116` fest (Entscheidung des Architect 2026-12-03: `differences` und `rejectedRevocations`
      führen Art und Client des `TargetGrant`); sie entfällt hier.
- [x] `make docs-check-host` grün; `make gates` entfällt (allein Spezifikation, kein Code).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag (benannte Spec-Lücke geschlossen).
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-137` Nr. 11 c) (2), `SPEC-220` Nr. 5 b)) | update | Punkte 1 und 2: Wortlaut |
| `spec/specification.md` (`SPEC-450` Nr. 2, `SPEC-341` Nr. 1 a)) | update | Punkt 3: `matchValue`, `subjectPersonIds` |
| `spec/specification.md` (Historie) | update | eine Zeile je Änderung, ohne ADR- und Slice-Verweis |
| `docs/reviews/<datum>-slice-108-….md` | neu | Review-Report |

**Fortschreibung (Lauf):** Punkte 1 bis 3 stehen in `spec/specification.md`, eine Historie-Zeile je Änderung:
`SPEC-137` Nr. 11 c) (2) (Ziel mit getrennten Aufrufen sendet weiter, Ziel mit einer Transaktion endet den Versuch,
der nächste liest zuerst), `SPEC-166` (Formel gilt für jede Antwort mit r), `SPEC-220` Nr. 5 b) (kein Entzug der
unbekannten Zuordnung; Differenzen der übrigen Entzüge, Lesen scheitert) und Nr. 6 a) (Standard-Rolle in der
Zielvorgabe: `MAPPING_VIOLATION` nach den Entzügen), `SPEC-041` e) und `SPEC-185` Anm. 2 (`revokedAt` gleich dem
Zeitpunkt der Aktivierung gilt als widerrufen), `SPEC-141` Nr. 5 (zwei Verstöße: `SCOPE_VIOLATION`), `SPEC-450` Nr. 2
(`matchValue` nullbar, a2)) und `SPEC-341` Nr. 1 a) (`subjectPersonIds` ohne Ziel von `identity_responsible`: die
Dienstidentität selbst, nach `SPEC-348` Nr. 5). Schon gefasst, nicht erneut: `grant` und Typ von `old`/`new` in
`SPEC-450`, die Art in der Differenz (Entscheidung des Architect). Sensor: `make docs-check-host` grün;
`make gates` entfällt. Die Festlegungen folgen dem Stand des Codes, entschieden vom Architect am 2026-12-03; in
`SPEC-220` Nr. 6 a) sagt der Satz jetzt, dass `PRIVILEGE_EXCEEDED` vor `MAPPING_VIOLATION` geht (SPEC-137 Nr. 8); der
Code folgt ihm im Teilfall ohne Treffer noch nicht (`slice-118`). Neuer Gehalt, nicht nur Wortlaut:
der Satz zum Ziel mit einer Transaktion in `SPEC-137` Nr. 11 c) (2).

Test: kein Code. Der engste Sensor ist `make docs-check-host` (Verweise, Zeilenlänge `SPEC-286`).

**Träger der Pflichtfälle:** der Fall zu `revokedAt` gleich dem Zeitpunkt der Aktivierung (`SPEC-041` e)) steht in der
Roadmap-Zeile von `wave-004-kern`, der Fall zur Weiterleitung mit zwei Verstößen (`SPEC-141` Nr. 5) in der von
`wave-006-adapter`; dieser Slice baut keine Fälle.

**Benannt statt gebaut:** der Code-Träger für eine Art in `Difference` (Feld in `Provisioning.kt`) und ein Pflichtfall
dazu — jeweils ein eigener Slice, falls Punkt 3 mit „ja“ endet.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-065` liegt in `done/`. Die Punkte 1 und 2 stehen in Abschnitten, die
`slice-065` berührt (`SPEC-137`, `SPEC-220`, `SPEC-450`), und Punkt 3 schärft den Stand, den `slice-065` baut; läuft
`slice-065` noch, liest der spätere den Stand des früheren.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Punkt 3 verlangt mehr als eine Feld-Festlegung, etwa eine neue Zusage zum
  Berichtsformat — der Punkt geht als eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): Punkt 3 berührt eine Anforderung des Lastenhefts — das wäre ein Change Request
  und die Entscheidung des Menschen.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make docs-check-host` ist grün, und die Closure-Notiz nennt den
Lerneintrag.

## 6. Risiken und offene Punkte

- Die Neufassung der beiden Sätze ändert ihren Gehalt statt ihres Wortlauts (die Spezifikation erweitert dann) —
  **Ausgang: eingetreten, benannt statt Folge-Slice.** Der Satz zum Ziel mit einer Transaktion in `SPEC-137` Nr. 11 c)
  (2) ist neuer Gehalt (Review F-3); §3 nennt ihn, Review und Verifikation lasen ihn gegen `SPEC-450` Nr. 6 f) und
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ohne Widerspruch. Die Konfliktregel Lastenheft
  › Spezifikation hält. Kein Carveout, kein Folge-Slice.
- Eine Art in `differences` berührt die Sicht über den Port (`ARC-*`) — **Ausgang: entfallen.** Die Art in der
  Differenz entschied der Architect am 2026-12-03 in `slice-116`; dieser Slice ändert sie nicht, und die Sicht blieb
  unberührt (Review, Straten-Prüfung).
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang: eingetreten, Folge-Slice
  `slice-118`.** Die Fassung von `SPEC-220` Nr. 6 a) ließ `PRIVILEGE_EXCEEDED` vor `MAPPING_VIOLATION` gehen, der Code
  liefert im Teilfall ohne Treffer und ohne ausstehenden Entzug noch `MAPPING_VIOLATION` (Verifikation V-1); die Spec
  gilt, der Code folgt in [slice-118](../done/slice-118-standard-rolle-ausserhalb-der-positivliste.md).
- Pflichtfälle `revokedAt` gleich dem Zeitpunkt der Aktivierung (`SPEC-041` e)) und Weiterleitung mit zwei Verstößen
  (`SPEC-141` Nr. 5) (Review F-4) — **Ausgang: weiter offen.** Träger: die Roadmap-Zeilen von `wave-004-kern`
  (`revokedAt`) und `wave-006-adapter` (Weiterleitung); dieser Slice baut keine Fälle.
- Auftragsfall mit der Standard-Rolle außerhalb der Positivliste (Verifikation V-1) — **Ausgang: weiter offen.**
  Träger: `slice-118`.

## 7. Closure-Notiz

- **Was hat funktioniert:** Zwei Leser außerhalb des Bauens (Review w2, Verifikation w3 als zweiter Leser von
  `SPEC-220` Nr. 6 a)) lasen jede geänderte Stelle gegen Quelle, Nachbarn und Code; der Spec-Commit nach dem Review
  (`20ee1e99`) trug einen zweiten Leser (Regel `spec-commit-nach-dem-review`). Die Decken-Regel der Spezifikation hielt
  (kein ADR-, Slice-, Wellen-Verweis im neuen Text). `make docs-check-host`: 0 Befunde.
- **Was ging anders als geplant:** (a) Der Satz zu `SPEC-220` Nr. 6 a) hieß „folgt dem Stand des Codes“, der Code trug
  nur einen Teilfall: Ohne ausstehenden Entzug scheitert schon das Lesen mit `MAPPING_VIOLATION` (V-1); die Spec
  behält `PRIVILEGE_EXCEEDED` zuerst (Entscheidung des Architect 2026-12-03), der Code folgt in `slice-118`.
  (b) Die DoD-Zeile zu `SPEC-166` traf die Ausschlussliste in §1 (F-1), und der Kopf des Plans stand hinter dem Diff
  (F-5, V-4); beides ist nachgezogen. (c) Die Pflichtfälle zu `revokedAt` und zur Weiterleitung hatten keinen Träger
  (F-4); sie stehen jetzt in den Roadmap-Zeilen von `wave-004-kern` und `wave-006-adapter`.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücken geschlossen: zwei nicht lesbare Sätze (`SPEC-137` Nr. 11 c) (2),
  `SPEC-220` Nr. 5 b)), `revokedAt` gleich der Aktivierung, Vorrang bei der Weiterleitung, Standard-Rolle in der
  Zielvorgabe, `matchValue` nullbar, `subjectPersonIds` ohne Person. Geschärfte Regel: Eine Spec-Festlegung, die dem
  Stand des Codes folgt, wird gegen den Code gelesen, bevor sie „folgt dem Code“ heißt — V-1: Der Satz zu Nr. 6 a)
  wurde als Code-Stand gelesen, der Code trug nur einen Teilfall. Der Plan nennt zu jeder solchen Festlegung die
  Stelle des Codes, die er gelesen hat, und den Fall, der sie hält, oder den Träger, der ihn schreibt. Zum Register
  siehe nächste Zeile; eine Verkörperung steht noch aus (neue Klasse, ein Beleg).
- **Beobachtungs-Register (`../observations/`):** Eine weitere Datei `evidence/slice-108.md` in
  `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-2, V-1), `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-5, V-4),
  `BEO-ALL/tragende-stelle-ohne-fall` (F-4, V-1: kein Fall auf Auftragsebene), `BEO-ALL/randwert-ohne-fall`
  (`revokedAt` gleich dem Zeitpunkt; zweites Auftreten, der Träger steht jetzt in der Roadmap) und
  `BEO-ALL/spec-commit-nach-dem-review` (Regel trug); neu: `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung`.
  Der Zähler folgt aus den Dateien.
- **Folge-Slices:** `slice-118` (Standard-Rolle außerhalb der Positivliste, `open/`). Träger der Pflichtfälle:
  `wave-004-kern`, `wave-006-adapter` (Roadmap).
- **Risiken aus §6:** je ein Ausgang, siehe §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` trifft den Gegenstand; der
Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
