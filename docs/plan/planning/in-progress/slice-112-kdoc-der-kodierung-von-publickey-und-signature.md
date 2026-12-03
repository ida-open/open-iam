# Slice slice-112: KDoc der Kodierung von publicKey und signature

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).
Herkunft: Verifikation und Closure von [slice-110](../done/slice-110-kanonische-base64-form-im-freigabenachweis.md).

**Berührte Spec-Stellen:** `SPEC-463` Nr. 6 c) — geändert durch `40d54091` (die `signature` ist kanonisch
kodiert, Nachzug zum Review-Befund F-1) · `SPEC-336` Nr. 1 — nur gelesen, nicht geändert.

**Verantwortlich:** open-iam-w1 (Agent), Zweig slice-112.

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die KDoc der beiden Felder nennt die Kodierung, die die Spezifikation verlangt. `AllowlistEntry.publicKey`
(„DER `SubjectPublicKeyInfo` in Base64“) und `signature` von `PackageSignature` (`signature` Base64) stehen in
`blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Rules.kt`; Verifikation und Closure von `slice-110`
nennen die zweite Stelle `SignatureApproval`, im Code heißt der Typ `PackageSignature`. Verlangt ist die kanonische
Form: Base64 mit Auffüllzeichen nach RFC 4648 Abschnitt 4; der Wert gleicht dem erneut kodierten dekodierten Wert
(`SPEC-463` Nr. 6 c), `SPEC-336` Nr. 1). Ohne den Wortlaut liest ein Aufrufer des Ports „Base64“ als jede Form, die ein
Dekoder annimmt, und baut Einträge, die `slice-110` abweist.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Verhalten** — die Prüfung der kanonischen Form liegt in `PackageApprovals.decode` (`blf-catalog`) seit `slice-110`;
  dieser Slice ändert allein Kommentare (KDoc), keine Zeile Code.
- **Spezifikation und Lastenheft** — das Lastenheft sagt die Form schon; die Spezifikation sagte die Kanonik allein für
  `publicKey` (`SPEC-336` Nr. 1), für die `signature` trug `SPEC-463` Nr. 6 c) nur „Base64 mit Auffüllzeichen“. Der
  Slice zog zunächst den Kommentar nach, nicht die Quelle; die Lücke fand der Review (F-1), und `40d54091` schloss sie
  in der Spezifikation (siehe §3 „Kopf gegen Diff“ und §4).
- **Nutzerdoku (V-3 der Verifikation)** — `docs/user/autorisierung-einrichten.md` ist ein Markdown-Text und gehört in
  einen Doku-Slice; hier steht allein die KDoc.
- **Mutationsbeleg** — entfällt: Der Slice liefert weder einen Wächter noch Verhalten, es gibt nichts zu mutieren.
- **Weitere KDoc in `blf-api`** — andere Felder tragen keine Kodierungsaussage, die gegen die Spezifikation steht.

## 2. Definition of Done

Ein Liefer-Punkt:

- [x] **(1) KDoc der Kodierung:** Die KDoc von `AllowlistEntry.publicKey` und von `PackageSignature.signature` nennt
      „Base64 mit Auffüllzeichen nach RFC 4648 Abschnitt 4, kanonisch: der Wert gleicht dem erneut kodierten
      dekodierten Wert“ und verweist auf `SPEC-463` Nr. 6 c) bzw. `SPEC-336` Nr. 1. Der Diff ändert nur Kommentare.
- [x] `make gates` grün.
- [x] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation. Die Pflicht ist ausgelöst:
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und der
      Verifier-Typ („In diesem Repo“) nehmen allein Dateien unter `docs/`, `spec/`, `stempel/`, `.claude/`,
      `.harness/` und Markdown-Dateien aus; `Rules.kt` ist keine davon, und eine Ausnahme für „nur
      Kommentare“ nennen beide Texte nicht.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Rules.kt` | update | Punkt 1: nur KDoc |
| `docs/reviews/<datum>-slice-112-….md` | neu | Review-Report |

Test: kein neuer. Der engste Sensor ist `make solid-check`, dann `make gates`; die drei Durchstiche laufen an der
Closure.

**Stand (Implementer):** Punkt 1 umgesetzt; DoD-Kästchen setzt die Closure.

| Befehl | Exit | Dauer |
|---|---|---|
| `make gates` | 0 | 2 min 48 s |
| `make durchstich` | 0 | 22 s |
| `make durchstich-keycloak` | 0 | 64 s |
| `make durchstich-ganzer-weg` | 0 | 42 s |

Docker war vor und nach den Läufen ohne Container. `make solid-check`: 7 Befunde, 0 FAIL, alle durch bestehende
Ausnahmen gedeckt, keine neue. `make gates` schrieb die Stempel unter `stempel/` neu (eigener Commit).

**Kopf gegen Diff:** Der Diff in `Rules.kt` ändert allein KDoc-Zeilen (`PackageSignature`, `AllowlistEntry`); der Diff
von `40d54091` ändert `spec/specification.md` (`SPEC-463` Nr. 6 c) und die Historie). Die Aussage der KDoc (Base64 mit
Auffüllzeichen nach RFC 4648 Abschnitt 4, Standard-Alphabet, ohne Zeilenumbrüche, kanonisch) stand zuerst allein für
`publicKey` in `SPEC-336` Nr. 1; für die `signature` trug `SPEC-463` Nr. 6 c) die Kanonik nicht (Review F-1) und sagt
sie seit `40d54091`: „Beide sind kanonisch kodiert … Eine `signature` in anderer Form ist eine ungültige
Unterschrift“. Die Prüfung, die sie beschreibt, ist `decode` und
`verify` in `PackageApprovals`: Eine nicht kanonische Form gilt dort als ungültige Unterschrift. Dass die
Übernahme der Allowlist `ALLOWLIST_INVALID` meldet (`SPEC-336` Nr. 1), nennt die KDoc nicht — im Code liegt dafür
keine Prüfung.

**Gelesen wurden:** dieser Plan, `AGENTS.md`, `harness/README.md`, `harness/conventions.md`,
`.claude/commands/implement-slice.md`,
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3,
`SPEC-463` Nr. 6 c), `SPEC-336` Nr. 1, `Rules.kt`, `PackageApprovals.kt`.

**Gegenprobe:** keine Mutation (§1); ein Wächter fehlt, weil der Diff nur Kommentare ändert.

## 4. Trigger

**Start** (`next` → `in-progress`): frei.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Die KDoc braucht eine Aussage, die weder `SPEC-463` noch `SPEC-336` trägt — das
  wäre eine Spec-Lücke und ein eigener Slice zuerst.
  **Eingetreten** mit Review F-1 (die Kanonik der `signature` stand in keiner der beiden Stellen). **Aufgelöst im
  Slice:** `40d54091` zog die Spezifikation nach, die Zeile ist ein Satz und ein Verhalten, das der Code schon hatte
  (`PackageApprovals.decode`); der Weg über `open` und einen eigenen Spec-Slice entfiel, weil weder neues Verhalten noch
  eine Entscheidung des Menschen offen war.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Diff berührt mehr als Kommentare (Code, Signatur, Import) — **Ausgang:** entfallen: Review (Prüfpunkt 1) und
  Verifikation (§2) lasen den Diff auf Nicht-Kommentar-Zeilen, keine gefunden.
- Die Durchstiche brauchen Docker und beim ersten Lauf Netz — **Ausgang:** entfallen: alle drei liefen mit Exit 0
  (Verifikation §1); Docker war vor jedem Lauf ohne Container.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der Review las jede Aussage der KDoc gegen `PackageApprovals.decode` und gegen die
  Spezifikation und fand den Zeiger, der die Aussage nicht trug (F-1); der Diff von `Rules.kt` blieb Kommentar-only
  (Review Prüfpunkt 1, Verifikation §2). Verifikation: DoD (1), `make gates` und die drei Durchstiche bestätigt.
- **Was ging anders als geplant:** Der Plan nannte `SPEC-463` Nr. 6 c) als Träger der Kanonik der `signature`; sie
  stand dort nicht (F-1). `40d54091` zog die Spezifikation nach, im selben Slice statt über `open` (§4); Kopf, §1 und
  §3 waren dahinter geblieben und sind mit dieser Closure nachgeführt (V-1). Zwei Stempel-Commits statt einem
  (`98ed4110`, `7ea68b40`), ohne Wirkung.
- **Durchstich-Beleg:** `make gates`, `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg`
  je Exit 0 auf `origin/main` `44e566e1` (Verifikation §1, selbst gefahren). Seit diesem Stand ändern sich bis
  `9b9f03bc` allein Markdown-Dateien unter `docs/` und `spec/` und die Inventardatei
  `tools/repo/environment-inventory.txt`; keine Kotlin-, Build- oder Compose-Datei.
- **Ausgang von Review F-1 (MEDIUM, „merge-blockierend: ja“):** behoben mit `40d54091` (Spezifikation) und von der
  Verifikation gegen Code und `SPEC-336` Nr. 1 gelesen (§3 dort); eine Review-Rolle las den Nachzug nicht. Ein
  Zweitleser einer anderen Maschine ist nicht nötig: der Satz schreibt ein Verhalten fest, das der Code schon hat, und
  die Verifikation hat ihn in anderem Kontext gelesen (V-2). F-2 (INFO, `ALLOWLIST_INVALID` ohne Code) bleibt: die
  KDoc behauptet die Abweisung nicht, ein Träger entsteht mit dem Port. V-3 (INFO, 132 Zeichen, kein Gate für Kotlin)
  und V-4 (INFO, Läufe decken den Gesamtstand) ohne Handlung.
- **Steering-Loop-Eintrag:** Benannte Lücke, kein verkörperter Sensor: Eine KDoc, die eine Spezifikationsstelle nennt,
  wird gegen deren Wortlaut gelesen, nicht gegen die Erinnerung an sie; sagt die Stelle die Aussage nicht, ist das eine
  Spec-Lücke und kein Kommentarfehler. Kein Gate liest Zeiger gegen Spec-Wortlaut (Review F-1, „Verifizierbar: nein“);
  die Klasse „Rang-Zeiger trägt die Aussage nicht“ tritt erstmals auf und bekommt ihren eigenen Pfad im Register. Kein
  Eintrag nach `state.md`, kein Zähler gesetzt.
- **Beobachtungs-Register (`../observations/`):** eine neue Klasse,
  `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (F-1); nahe liegt `BEO-ALL/kommentar-beschreibt-nicht-den-code`, die aber
  den Fall meint, dass der Code etwas nicht tut — hier tut der Code es, und die zitierte Spezifikationsstelle trägt
  es nicht. Eine Datei `evidence/slice-112.md`, Zähler 1.
- **Folge-Slices:** keiner; F-2 hat im Port seinen Träger, V-3 und V-4 sind ohne Handlung.
- **Risiken aus §6:** siehe dort, Ausgang gesetzt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer für `Rules.kt` oder die Kodierung
von `publicKey` und `signature`.

Alle berührten Sub-Areas GF.
