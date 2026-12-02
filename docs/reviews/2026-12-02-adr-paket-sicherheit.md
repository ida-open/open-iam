# Review-Report: ADR-Nachzüge Sicherheits-Paket (0023, 0027, 0030) — 2026-12-02

**Review-Art:** Design — Nachzüge von drei `Proposed`-ADRs und die Änderung von Spezifikation und Reviewer-Skill gegen
die Pflichtpunkte der Entscheidungsvorlage [`2026-12-02-adr-annahme-wave-002.md`](2026-12-02-adr-annahme-wave-002.md)
§3.5, gegen Spezifikation, Lastenheft, Sicht und die ADRs
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md), und gegen die Form nach `v7.0.0` ·
`regelwerk/modul-04-adrs.md`. Nicht geprüft wird gegen die DoD (Verifier).

**Gegenstand:** `bbeba29` ([ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)), `e5307fa`
([ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md)), `84e47d5`
([ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md)) und `83de1c4` (`spec/specification.md`
SPEC-082, Reviewer-Skill); Stand `83de1c4`. Gelesen zum Maßstab: die Berichte `2026-12-02-adr-paket-*.md`
(`origin/main`) und `2026-12-02-adr-0073.md` mit Nachschau, besonders F-9.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** Der Auftraggeber (w3) hat keine der drei ADRs und keinen der Nachzüge geschrieben. Er hat die Messung
zu `slice-043` mit verantwortet, auf die [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md)
sich stützt; die Zahlen dort sind deshalb nicht allein aus seinem Bericht übernommen, sondern an
`docs/plan/adr/belege/0023/messbericht-slice-043.md` und `messbericht-slice-001-stufe-1.md` nachgerechnet.

**Eingangs-Kontext:**

- die vier Diffs (`git show <hash>`), die Vorlage §3.5
- `Schärft:` und `Bezug:` je ADR gegen `spec/specification.md`, `spec/architecture.md`, `spec/lastenheft.md` gelesen;
  `SPEC-082`, `SPEC-113` Anm. 1, `SPEC-127`, `SPEC-150`, `SPEC-222`, `SPEC-238`, `SPEC-239`, `SPEC-441` Nr. 7,
  `SPEC-482`, `SPEC-497`, [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [`LH-QA-13`](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
- `.a-check.yml`, `a-check.mk` (Pin v0.25.0), `tools/repo/architecture/beispiele/`,
  `harness/sensors/architecture-check.md`
- `AGENTS.md` §3; Skill Version 8

**Eigene Probe (verifizierbar):** a-check am gepinnten Digest (`a-check.mk`, v0.25.0) lief in einem Wegwerf-Baum mit
einer Zeile unter `constructs` im Muster der vorhandenen Zeile zu `java.sql` (Zone `blf/`) über
`\b(PseudonymKeyProvider|PseudonymVault|AuditChainStore)\b` und einer Datei unter `iam/application/`: zwei Befunde
`construct-leak`, kein Befund in `blf/`. Der Wegwerf-Baum liegt nicht im Repo.

---

## Maßstab und Ergebnis je Frage

1. **Präzisiert oder verschiebt?** Keiner der drei Nachzüge verschiebt eine Entscheidung.
   [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) bringt Zahlen und Zeilen unter
   Konsequenzen und hingenommenen Bedrohungen, die Entscheidung (Hash-Kette je Mandant, signierte Prüfpunkte) bleibt.
   [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 8 gibt `SPEC-238` Nr. 3 e) wieder (Ausnahmen:
   Abweisung ohne Wirkung vor dem Datenzugriff, Ausfall der Datenhaltung), geprüft am Wortlaut.
   [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) gleicht einen Satz an
   [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) und `SPEC-497` an.
2. **Pflichtpunkte der Vorlage:**

  - 0023 — Belege und „Annahme zum Prüfen“ auf den Messstand — geschlossen; Zahlen stimmen, mit F-6 (Vorrat nicht
    genannt)
  - 0023 — THR-003-Restfälle als Zeile mit Trigger — geschlossen als Form; Grenze der zweiten Zeile trägt nicht (F-3)
  - 0023 — Trigger für Nr. 10 — geschlossen; Bedingung am heutigen Stand nicht erfüllt
  - 0023 — Fitness-Zeile der Regel AuditLog/AuditChainStore als Soll — geschlossen als Form; Trigger schon erfüllt
    (F-1), Warum trägt eine Hälfte (F-2)
  - 0027 — `ARCH-NEG-11` als Soll oder Review — geschlossen als Form; Trigger schon erfüllt (F-1)
  - 0027 — Alternative F auf [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) — geschlossen;
    `SPEC-150` Nr. 1 und die Allowlist des Connectors (`open-iam-api`, `blf-api`, `blf-model`) stimmen, die Aussage
    „hält kein Gate“ ist ehrlich
  - 0027 — Nr. 8 an `SPEC-238` Nr. 3 e) — geschlossen
  - 0027 — Trigger zu Nr. 6, 9, 10 — geschlossen; keine der Bedingungen ist am heutigen Stand erfüllt
    ([`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) verlangt die
    Freigabe durch einen anderen, die Wiederaufnahme ist dort keine entscheidende Handlung)
  - 0030 — Z. 189–191 gegen [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md), `SPEC-497` und
    eigenen Text — geschlossen (F-8 LOW)

3. **Neue Fehler:** Die `Schärft:`-Listen sind unverändert; die neu behaupteten Prüfungen, Messwerte und Verweise sind
   unter F-1 bis F-8 aufgeführt. Ein Widerspruch zu Spezifikation, Lastenheft oder einer anderen ADR besteht nicht.
4. **Form nach Modul 4:** Je Teilentscheidung ein Trigger (0023 Nr. 10, 0027 Nr. 6, 9, 10, beide Hinnahmen zu
   `AuditLog` und `PseudonymKeyProvider`); Historie-Zeile mit Verfallsvermerk in allen drei ADRs; keine Kennung eines
   Slice oder einer Welle im Text. Die Historie verlinkt einen Bericht, dessen Dateiname `wave-002` trägt; das ist
   eine Adresse mit Verfallsvermerk, kein Verweis auf die Welle.
5. **Fitness Function:** Review steht nur als akzeptiertes Negativ mit Warum, Trigger und Träger; ein Slice wird nicht
   genannt (F-1). Die Zeilen der Tabellen nennen „Soll, nicht gebaut“ ehrlich.
6. **Schon erfüllte Trigger:** F-1 (a-check-Fähigkeit). Alle übrigen neuen Trigger sind am heutigen Stand offen.

## Findings

F-1 MEDIUM | quelle: [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3,
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4, Baseline `v7.0.0` ·
`regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang | verifizierbar: ja (a-check-Lauf, siehe Probe oben) klasse:
Trigger am heutigen Stand schon erfüllt

- Pfad: `docs/plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md` · „ob a-check 0.25.0 die Regel als Zeile
  unter `constructs` ausdrückt, ist nicht geprüft“; `docs/plan/adr/0027-pseudonymisierung-im-framework.md` · „ob
  a-check 0.25.0 die Regel ausdrückt, ist nicht geprüft“.
- Befund: Beide Hinnahmen nennen als Trigger „a-check drückt die Regel aus“ und als Warum eine ungeprüfte Fähigkeit.
  Eine Zeile unter `constructs`, die einen Typnamen auf eine Zone beschränkt, drückt a-check am Pin v0.25.0 aus
  (Probe; dasselbe Muster trägt die Zeile zu `java.sql`), für Connector und IAM-Modul in `ARCH-NEG-11` und für
  `AuditChainStore` in der Regel zu `AuditLog`; für den Lesepfad außerhalb von `ARC-061` nur, soweit `ARC-061` einen
  Modulpfad hat. `SPEC-082` sagt dazu „das Review, bis ein Slice die Regel samt Beispiel baut“; die ADRs führen
  dasselbe als dauernde Hinnahme ohne Slice.
- Szenario: Der Pin wurde heute gehoben; kein Lauf hat die Release-Notes gegen die Regel gelesen, der Trigger ist nach
  seinem Wortlaut erfüllt, und die Hinnahme gilt weiter. Ein Port-Slice liest „Hinnahme“ statt „Bau samt Beispiel nach
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1“, und der Zugriff aus
  einem Connector bleibt allein dem Review.
- Der Ausgang nach [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b) setzt
  eine Regel voraus, die a-check nicht ausdrückt; für diese hier ist es Nr. 3 c) (Slice in `open/`) oder der Bau nach
  Nr. 1.

F-2 MEDIUM | quelle: [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Nr. 2 und Nr. 7,
`SPEC-441` Nr. 7, `SPEC-113` Anm. 1 | verifizierbar: nein klasse: Warum einer Hinnahme trägt nur eine Hälfte der Regel

- Pfad: `docs/plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md` · „ein schreibender Anwendungsfall
  ändert und entfernt über ihn nichts, und jede Entfernung außerhalb des Verfahrens hat keinen Prüfpunkt und fällt in
  `SEC-13` auf“.
- Befund: „Ändert und entfernt über ihn nichts“ trägt `AuditLog` (nur `append`). Die zweite Hälfte der Regel, dass
  allein das Verfahren `AuditChainStore` nutzt, hat `remove`, `removeCheckpoints` und `saveCheckpoint`; dort sagt das
  Warum „fällt auf“, obwohl dieselbe ADR (Nr. 7, `THR-003`) die Entfernung im Fenster nach dem jüngsten Prüfpunkt und
  das Löschen des jüngsten Prüfpunkts ohne `lastKnownSequence` als nicht erkannt ausweist. `SEC-13` ist ein Test der
  Prüfung, keine Zusage für den Betrieb.
- Szenario: Ein Anwendungsfall ruft `AuditChainStore.remove` für das Kettenende, das Review übersieht es, die Prüfung
  meldet nichts, und [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a)
  (append-only) ist still gebrochen.

F-3 MEDIUM | quelle: [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) (hingenommene
Bedrohung),
[`LH-QA-13`](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) c), `SPEC-222` Nr. 7 |
verifizierbar: nein klasse: Hingenommene Bedrohung nennt eine Grenze, die für das Beispiel nicht besteht

- Pfad: `docs/plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md` · „etwa der Betreiber einer Installation
  ohne getrennte Schlüsselverwaltung“ und „die Wirkung bleibt auf den Mandanten begrenzt, dessen Schlüssel er
  beherrscht“.
- Befund: Die Spalte „Warum tragbar“ trägt den Satz von `SPEC-222` Nr. 7 (je Mandant). Für das genannte Beispiel, den
  Betreiber ohne getrennte Schlüsselverwaltung, beherrscht er die Schlüssel aller Mandanten; die Begrenzung auf einen
  Mandanten besteht dort nicht. Zudem ist der Betreiber zugleich die Partei, die die Trennung „führt“; das Warum ist
  für ihn zirkulär.
- Szenario: Ein Auftraggeber liest „begrenzt“ und nimmt eine Installation ohne Schlüsseltrennung ab, in der die
  Manipulationserkennung nach
  [`LH-QA-13`](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) für
  alle Mandanten zugleich entfällt.

F-4 MEDIUM | quelle: `83de1c4` Reviewer-Skill gegen `SPEC-082`,
[ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) | verifizierbar: nein klasse: Regel, die das Review
hält, ohne Träger im Skill

- Pfad: `.harness/skills/reviewer.md` · „ein Zugriff auf `PseudonymKeyProvider` oder `PseudonymVault` aus einem
  Connector oder IAM-Modul (`ARCH-NEG-11`)“.
- Befund: `SPEC-082` nennt nach dem Nachzug `ARCH-NEG-19` (Modul einer registrierten Activity importiert einen Driving
  Port) als Fall, den das Review hält; der Skill führt ihn nicht. Bei `ARCH-NEG-11` nennt der Skill Connector und
  IAM-Modul, nicht den Lesepfad außerhalb von `ARC-061`, den `SPEC-082` und
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) mitführen.
- Szenario: Der Reviewer sucht im Diff nach den Zeilen des Skills; ein Driving-Port-Import in einer Activity oder ein
  Zugriff auf den Tresor aus einem anderen Lesepfad kommt nicht vor.

F-5 MEDIUM | quelle: Skill-Anker „Stand statt Zielbild in `spec/`“, `AGENTS.md` §3.4 | verifizierbar: nein klasse:
Spezifikation nennt den Slice als Auflöser eines Zwischenstands

- Pfad: `spec/specification.md` · „`-11`, `-19` und `-20` das Review, bis ein Slice die Regel samt Beispiel baut“.
- Befund: SPEC-082 trägt einen Zwischenstand und benennt dafür die Klasse „Slice“ (ohne Kennung, Welle oder Datum).
  Das Doku-Gate fängt nur Kennungsformen. Der Skill zählt eine umschriebene Nennung eines Slice in der Spezifikation
  unter die Decken-Regel (HIGH); ich stufe MEDIUM, weil weder Kennung noch Termin noch Zusage genannt sind, und
  überlasse die Zählung dem Architect.
- Szenario: Der Satz altert, ohne dass eine Stelle ihn aufhebt (`ARCH-NEG-19` und `-20` haben keinen Slice in
  `open/`).

F-6 LOW | quelle: [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
`docs/plan/adr/belege/0023/messbericht-slice-043.md` §4 und §5 | verifizierbar: ja (Bericht) klasse: Messwert nennt
die Bedingung nicht, unter der er gilt

- Pfad: `docs/plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md` · „hielt der Auftrag die Sperre im
  Mittel 1,04 bis 1,14 ms“ und „das Warten am Kettenkopf lag im Median bei 0,09 ms“.
- Befund: Beide Zahlen gelten für die Variante „Verbindungen aus einem Vorrat“. Mit einer Verbindung je Transaktion,
  wie der Durchstich die Komposition verdrahtet, ist die Sperre im Median 1,94 ms gehalten (Anteil seriell 20 % bei
  zwei Replikaten; daraus gerechnet rund 2,1 ms im Mittel, Obergrenze rund 470 je Sekunde) und das Warten 0,29 ms;
  die Quote 2,04 steht im selben Satz. Die Obergrenze „880 bis 960“ ist die des Vorrats. Rechnung und die übrigen
  Zahlen (880 bis 960, 120 bis 250, 4,9 ms, 1,91 bis 2,04, Commit 0,6 ms) stimmen mit den Berichten überein.

F-7 LOW | quelle: [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b),
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) | verifizierbar: ja klasse: Folgepflicht „bei Annahme“
ist am Stand schon erfüllt

- Pfad: `docs/plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md` · „Träger (Folgepflicht, bei Annahme):
  Der Reviewer-Skill“; `docs/plan/adr/0027-pseudonymisierung-im-framework.md` · gleicher Satz.
- Befund: Der Skill führt beide Regeln seit `83de1c4`; die ADRs beschreiben den Träger als künftig.

F-8 LOW | quelle: [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md), `SPEC-497`, `SPEC-127`
Nr. 1 | verifizierbar: nein klasse: Wert der Spezifikation in der ADR wiederholt

- Pfad: `docs/plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md` · „voreingestellt 3000 Bit und von 2048 bis
  4096 Bit einstellbar“.
- Befund: Der Satz wiederholt Voreinstellung und Spanne von `SPEC-497`, statt auf sie zu verweisen; ändert
  [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) (Entscheidung offen, NS5-H-1) die Werte,
  driftet dieser Satz mit. Das Warum der 3000 (Mindestlänge TR-02102-1, Option A und D in
  [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md)) steht nicht in
  [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md); die Werte selbst stimmen mit `SPEC-497`,
  `SPEC-127` Nr. 1 (per Aussteller konfigurierbar) und
  [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) überein.

I-1 INFO | quelle: [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) | Abhängigkeiten der Annahme

- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) berufen sich auf
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 und Nr. 3 (`Proposed`;
  laut Nachschau annehmbar). Annahme mit oder nach
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md).
  [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) hängt von
  [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) nur über Verweise ab (Z. 117 und Option C); der
  offene HIGH von [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) betrifft das Audit der
  Abweichung und neuer Mandanten, nicht Voreinstellung oder Spanne.
  [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) lässt sich vor
  [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) annehmen, der Satz ist danach gegen deren
  endgültige Fassung zu lesen.
- Der Satz in [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) sagt „einstellbar“ ohne den
  Zusatz von `SPEC-497`, dass ein Wert ungleich 3000 eine erfasste Abweichung braucht und bis dahin kein Token des
  Ausstellers angenommen wird.

## Negativbefunde

- `SPEC-082` Liste der Fälle ohne Abweisung durch `architecture-check`: `-03`, `-04`, `-05`, `-07`, `-11`, `-19`,
  `-20`, `-12` Logik gegen [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 4 und die
  Beispiele `B01` bis `B19` samt `erwartet.txt` — geprüft, ohne Befund; die 19 Beispiele decken `-01`, `-02`, `-08`,
  `-09`, `-10`, `-12` Zugriff, `-14` bis `-18`, `-21`, `-22`, `-06` führt `SPEC-076`/`SPEC-081` an `solid-check`
- `SPEC-082` und Historie: Verweis abwärts (ADR, Welle, Hash) — geprüft, ohne Befund (zu „ein Slice“ siehe F-5)
- Aussagen über a-check am heutigen Stand (Pin v0.25.0, `.a-check.yml`: `AuditLog` und `AuditChainStore` stehen nur in
  der Zeile der Port-Namen; kein Muster zu Pseudonym-Schlüsseln) — geprüft, ohne Befund
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Messzahlen (880–960, 1,04–1,14 ms,
  120–250, 4,9 ms, 0,6 ms, Quote 1,91–2,04) — geprüft, stimmen mit den Berichten (Bedingung siehe F-6)
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Trigger zu Nr. 10,
  `lastKnownSequence`, Betreiber mit Daten und Schlüssel — geprüft, am heutigen Stand nicht erfüllt
  ([`LH-QA-13`](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
  verlangt die Erkennung gegen diese Fälle nicht)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Nr. 8 gegen `SPEC-238` Nr. 3 e); Alternative F gegen
  `SPEC-150` Nr. 1 und die Allowlist des Connectors — geprüft, ohne Befund
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) Trigger zu Nr. 6, 9, 10 — geprüft, nicht erfüllt
- [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) Schlüssellänge je Aussteller gegen
  `SPEC-497`, `SPEC-480`, [ADR-0029](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) — geprüft, ohne Befund
  (F-8 LOW)
- Reviewer-Skill: Version und Form — geprüft, ohne Befund (Version bleibt 8 wie bei den vorigen Änderungen)
- `make docs-check` auf `83de1c4` plus diesem Report — grün, Exit 0

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Trigger am heutigen Stand schon erfüllt · Warum einer Hinnahme trägt nur eine Hälfte
der Regel · Hingenommene Bedrohung nennt eine Grenze, die für das Beispiel nicht besteht · Regel, die das Review hält,
ohne Träger im Skill · Spezifikation nennt den Slice als Auflöser eines Zwischenstands · Messwert nennt die Bedingung
nicht, unter der er gilt · Folgepflicht „bei Annahme“ ist am Stand schon erfüllt · Wert der Spezifikation in der ADR
wiederholt

## Verdikt

**HIGH:** keines. Keine Entscheidung ist verschoben, kein Widerspruch zu Spezifikation oder Lastenheft eingeführt.

- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) — mit Nachzug (F-1, F-2, F-3; F-6, F-7
  billig mitzunehmen)
- [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) — mit Nachzug (F-1; F-7)
- [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) — annehmbar (F-8 LOW, I-1)
- `83de1c4` — mit Nachzug (F-4, F-5)

**Annahme-blockierend:** für [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
[ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md) ja wegen F-1 (nach der Annahme änderte nur eine
Folge-ADR den Ausgang); F-2 und F-3 sind Wortlaut der Hinnahme und lassen sich im selben Schritt klären.
[ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md): nein.

**Übergabe:** Die Findings gehen an den Architect (w1). Dieser Report ersetzt keine Verifikation.

