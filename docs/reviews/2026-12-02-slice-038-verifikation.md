# Verifikation: slice-038 (ADRs für das Build-Gerüst annehmen), nachträglich — 2026-12-02

> **Vorbehalt.** Auftraggeber w3 hat slice-038 nicht gebaut und nicht reviewt.
>
> **Prüfung des Vorbehalts.** Der Git-Verlauf bestätigt das nicht und widerlegt es nicht. Alle Commits des Slice
> (`43a04b5` bis `b7b97c2`, zehn Stück) tragen denselben Autor wie alle 887 Commits des Repos, keinen Maschinenvermerk
> und keinen Trailer. Der Slice nennt als `Verantwortlich:` „Claude Code (Zweig `main`)“, keine Maschine. Die Reports
> sagen von sich: Der Reviewer-Lauf habe die Datei nicht selbst geschrieben, die ausführende Session habe seinen Text
> abgelegt. Die einzige Spur von w3 in den Artefakten des Slice steht in der Ergebnisnotiz von `wave-010-durchstich`
> (`Verantwortlich:` „Planner, open-iam-w3“), also bei der Closure der Welle, nicht beim Bau. Die Zeitstempel helfen
> nicht: Mehrere Commits tragen dieselbe Sekunde, die Annahme folgt der Korrektur nach drei Minuten, der Verlauf
> belegt die Reihenfolge von Korrektur, Prüfung und Annahme nicht. Sie ist allein aus den Feldern „Stand“ der Reports
> ablesbar, und die stimmen (`7f6ca32`, `2a7d9a0`).

**Rolle:** Verifier (Modul 11), frischer Kontext, nachträglich. Der Slice wurde ohne Verifier geschlossen; §7 nennt
keinen Verifikationslauf. Die Kästchen der DoD hat der Slice selbst gesetzt.

**Gegenstand:** `slice-038`, Plan aus `docs/plan/planning/done/wave-010-durchstich/archive.zip` (Stand der Closure,
eingefroren), geprüft gegen `main` auf `7b184e2`. Die Commits des Slice: `43a04b5`, `7f6ca32`, `9727c26`, `2a7d9a0`,
`dad8249`, dazu die Moves und die Roadmap-Marker.

**Modell:** Sonnet 5.5 · **Datum:** 2026-12-02

**Eingangs-Kontext:** Plan von `slice-038` (§1 bis §8); die drei Reports des Slice
(`2026-12-01-slice-038-adr-durchsicht`,
`-adr-nachpruefung`, `-adr-0014`, im Archiv der Welle); die Ergebnisnotiz `wave-010-durchstich-results`; ADRs
[ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md),
[ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md),
[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
[ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md),
[ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md); `AGENTS.md` (Hard Rules).
Nicht Gegenstand: [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) bis
[ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md); sie dienen allein als Beleg zu
Finding V-1.

**Durchstich-Targets:** nicht verlangt. Alle Änderungen des Slice liegen in `docs/` und `spec/` und sind Markdown
(`git show --stat` je Commit); die Regel des Verifier-Typs greift nicht.

---

## Gesamturteil

**DoD bestätigt: teilweise.**

Die Liefer-Punkte sind echt: Die sechs ADRs stehen auf `Accepted`, jeder der 19 Befunde des Reviews (F1 bis F15, K1 bis
K4) ist am Text der ADR oder der Spezifikation nachweisbar behoben, die ADRs sind nach der Annahme nicht mehr berührt.
Schwach sind die Closure-Pflichten, die der Slice selbst abgehakt hat: ein Risiko-Ausgang, der sich nicht trägt und
dem die Lage am selben Tag widerspricht (V-1), und eine Beobachtungs-Antwort, die der eigene §7 widerlegt (V-2). Das
neunte Kästchen steht im Archiv offen. Zählung: **HIGH 0 · MEDIUM 2 · LOW 6 · INFO 4**.

## DoD je Punkt

### 1. Befunde der Durchsicht behoben, ADR-0014 geprüft — bestätigt

Je Befund gegen den Text von `main` gelesen (Diff `7f6ca32`, `2a7d9a0`):

- F1: [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md) führt keine eigene Fixture-Liste mehr, sie verweist auf
  die Prüfmatrix von SPEC-279 Nr. 4; `ARCH-NEG-20` steht dort bei `HEX-03` (`specification.md`).
- F2, F3, F4, F5: [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) entscheidet „hängt von keinem IAM-Modul
  ab“,
  neutrale Begriffe sind zulässig, Verweis auf die Ports in `blf-api` (SPEC-107), Zeile `make dependency-check` ergänzt,
  der doppelte Absatz zusammengeführt. SPEC-025 und SPEC-279 Nr. 1 sind gleichlautend nachgezogen („hängt von keinem
  IAM-Modul ab“, „importiert keine Transport- und keine IAM-Klassen“); „kennt kein IAM“ steht nirgends mehr.
- F6 bis F9: [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) nennt den Geltungsbereich je
  Nummer, SPEC-110 in Nr. 3 und `Schärft:`, die Publikationszeile trägt (h) und (i), die JAR-Ausnahmen stehen in Nr. 8,
  die Messgröße des Triggers ist ablesbar.
- F10 bis F12: [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) sagt keine Auflösungsfehler mehr zu, führt
  die Kotlin-Achse ausdrücklich als offen mit Trigger und Prüfzeitpunkt und nennt zwei Orte; `tool-pins.txt` führt
  `jdk21` und `jdk25`, wie Nr. 3 sagt.
- F13 bis F15: [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) trennt Host-Programme und
  Build-Bezug, nimmt Cluster-Umgebung und Testdoubles aus Nr. 4, Annahme und Konsequenz sind verträglich, SPEC-086 steht
  in `Schärft:`.
- K1 bis K4: [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) trägt Tabelle und Entscheidung in
  dieselbe Richtung, die Regel-ID ist `HEX-01` bis `HEX-06` mit SPEC-279 in `Schärft:`, die Wiedergabe von
  [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) ist
  nachgezogen, „Unter der unbelegten Werkzeugannahme“ steht im Text.
- Die Spec-Änderung zu den Suchbasen ist durchgängig: `referenceScope` ist als eigenes Feld in der Spezifikation
  verschwunden und lebt als Einträge in `settings` der Zielbindung (SPEC-357, SPEC-440, SPEC-501, `SEC-83`);
  `docs/user/ziele-und-quellen.md` und die Fehlertabelle folgen. Keine Spec-Stelle und keine Historie-Zeile nennt eine
  ADR.
- „[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) ist geprüft“: Der Report `-adr-0014` liegt
  vor, Stand `2a7d9a0`, Verdikt annahmefähig.

### 2. Nachprüfung findet nichts Blockierendes — bestätigt (mit L-5)

Der Report `-adr-nachpruefung` (Stand `7f6ca32`) nennt fünf ADRs annahmefähig,
[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) nicht; der Folgereport
(`-adr-0014`, Stand `2a7d9a0`) nennt sie annahmefähig. Die Diffs der Annahme-Commits (`9727c26`, `dad8249`) ändern an
vier ADRs nur Status und Geschichte; an [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) kommt ein Satz
hinzu (L-5).

### 3. ADRs `Accepted`, Index nachgeführt — bestätigt

Alle sechs tragen `**Status:** Accepted`, die Zeile `2026-12-01 | Accepted` in der Geschichte und `Accepted` in
`docs/plan/adr/README.md`. Seit `dad8249` berührt kein Commit mehr eine dieser sechs Dateien (`git log`): Die Hard Rule
§3.5 ist gewahrt. Kein ADR-Bezug zeigt auf eine `Proposed`-ADR: 0008 → 0001, 0012 → 0008, 0014 → 0001/0008/0012,
0057 → 0012, alle `Accepted`. Jede trägt Alternativen, Fitness Function und Re-Evaluierungs-Trigger. Der Start-Trigger
von `slice-003` (diese sechs `Accepted`) ist damit erfüllt.

### 4. `make gates` grün — teilweise (L-6)

§7 nennt keinen Beleg: kein Hash, keine Laufzeit, kein Exit-Code. Selbst gefahren: `make docs-check` auf einer
Wegwerfkopie von `dad8249` (Closure-Stand): `d-check: 243 Datei(en) geprüft, 0 Befund(e)`. Das ist das einzige Gate,
das Markdown-Änderungen dieser Art treffen kann; den Volllauf habe ich nicht gefahren.

### 5. Review durchgeführt, Report liegt vor — teilweise (L-4, I-1)

Drei Reports unter `docs/reviews/` (heute im Archiv der Welle), Läufe getrennt vom Korrigierenden, je Report Stand,
Verdikt, „Ungeprüft“ und Negativbefunde. F1 bis F15 und K1 bis K4 sind ausgeräumt (Punkt 1). Zwei Befunde der
Nachprüfung tragen keinen Ausgang: S1 (LOW) und I3 (INFO), siehe L-4.

### 6. Closure-Notiz mit Steering-Loop-Lerneintrag — teilweise (L-1)

Die Notiz liegt vor, der Lerneintrag ist eine „benannte Spec-Lücke“. Ihr fehlte zur Closure ein Träger (L-1).

### 7. Beobachtungs-Register fortgeschrieben — teilweise (V-2)

Formal erfüllt („keine Beobachtung angefallen“ ist eine zulässige Antwort), inhaltlich widerspricht ihr der eigene §7.

### 8. Jedes Risiko aus §6 trägt einen Ausgang — nicht bestätigt (V-1)

Der Ausgang steht da, trägt sich aber nicht.

### 9. Die drei Paarungen sind getragen — nicht bestätigt (L-2)

Das Kästchen steht im Archiv leer; die „nächste Welle-Closure“ hält die Prüfung nicht fest.

## Plan-vs-Code-Diff (§3)

| Plan §3 | Stand |
|---|---|
| `docs/plan/adr/`, `spec/` | vorhanden: sechs ADRs, `docs/plan/adr/README.md`, `spec/specification.md` |
| `docs/user/ziele-und-quellen.md` | vorhanden, Suchbasen in `settings`, Fehlertabelle nachgezogen |
| „Kein Code, keine Testdatei“ | stimmt: alle Dateien der zehn Commits sind Markdown |
| nicht genannt | `slice-004` (`2a7d9a0`), Roadmap-Marker, die drei Reports (L-3) |

Der Inhalt stimmt mit den Aussagen von §1 überein. Eine Abweichung im Wortlaut: §1 sagt, die Suchbasen „ziehen in den
LDAP-Teil“; gebaut ist ein Eintrag in der Abbildung `settings`, den `open-iam-provisioning` liest (I-3).

## Findings

**V-1 MEDIUM** | quelle: Modul 5 §Offene Risiken,
[ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) | verifizierbar: nein | klasse: Risiko-Ausgang
trägt nicht
- pfad: `slice-038` §6 · „**Ausgang:** entfallen: Die unerprobten Werkzeugannahmen stehen als
  Re-Evaluierungs-Trigger in den ADRs.“
- befund: Ein Trigger macht das Risiko behandelbar, nicht hinfällig; „nur per Folge-ADR änderbar“ bleibt wahr. Nach
  den Zeitstempeln gut neun
  Stunden nach der Closure (06:58 UTC) steht [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) als
  `Proposed` im Repo (16:23 UTC) und löst Stellen von
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) und
  [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md) ab; sein Kontext nennt Messungen am Gebauten
  (Fixtures 614 bis 644 s, a-check deckt von 20 Prüfungen 3 voll). In `wave-001-geruest-und-gates` trat zudem der
  Trigger zu Detekt ein (gebaut ist Detekt, die ADR nennt Konsist), ohne Folge-ADR. Belegbar wäre „eingetreten“ oder
  „weiter offen“, nicht „entfallen“.

**V-2 MEDIUM** | quelle: Modul 5 §Closure- und Lerneintrag-Regeln, `BEO-ALL/korrektur-erzeugt-neue-luecke` |
verifizierbar: nein | klasse: Beobachtungs-Antwort widerspricht dem eigenen Bericht
- pfad: `slice-038` §7 · „**Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen.“
- befund: §8 nennt dieselbe Beobachtung als zu sichten, und §7 („Was ging anders“) beschreibt ihren Fall: Die erste
  Korrektur von [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) erzeugte K1 bis K4 (die
  Tabelle widersprach der korrigierten Entscheidung, die Wiedergabe von
  [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) war nicht nachgezogen); die Durchsicht fand zudem in
  allen fünf ADRs Mängel. Unter `evidence/` des
  Verzeichnisses liegt kein Beleg dieses Slice.

**L-1 LOW** | quelle: Modul 6 §Wellen-Closure-Prozedur (benannte Spec-Lücke), AGENTS.md §3.1 | verifizierbar: nein |
klasse: benannte Lücke ohne Träger
- pfad: `slice-038` §7 · „Benannte Spec-Lücke: `AGENTS.md` §3.1 nennt die Build-Konfiguration nicht als Ort der Pins.“
- befund: Die Lücke liegt in `AGENTS.md`, nicht in einer versionierten Spec; sie trägt keine `LH-*`, und „Folge-Slices:
  keine“. Auf `main` ist sie inzwischen zum Teil geschlossen (ein Absatz zu `verification-metadata.xml` seit
  `wave-001-geruest-und-gates`), der erste Satz von §3.1 nennt weiterhin drei Orte, nicht die Build-Konfiguration; der
  Zusammenhang zu `slice-038` ist nirgends hergestellt.

**L-2 LOW** | quelle: Plan §2, letzter Punkt | verifizierbar: nein | klasse: Prüfung der Closure nicht festgehalten
- pfad: `slice-038` §2 · „- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen“
- befund: Der Slice ging mit leerem Kästchen nach `done/`, vorgesehen war die Prüfung durch die nächste Welle-Closure.
  Das war `wave-010-durchstich`, sie archivierte den Slice; ihre Notiz führt die Paarungen nicht (die von
  `wave-001-geruest-und-gates` schon, die schließt den Slice nicht ein). Meine Probe: vakuös gehalten (kein `liegt in`,
  kein Folge-Slice, keine genannte Beobachtung).

**L-3 LOW** | quelle: Modul 9 (Plan-Tabelle folgt dem Stand), `BEO-ALL/plan-tabelle-neben-dem-code` | verifizierbar:
nein |
klasse: Änderung außerhalb der Datei-Tabelle
- pfad: `docs/plan/planning/open/slice-004-architecture-check.md` · „Vor der Einführung von a-check werden die Annahmen
  aus [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) (Ausgabe, Exit-Codes, Regelnamen,
  Image, Netzbedarf) am gepinnten Stand geprüft“
- befund: `2a7d9a0` ändert den Plan eines anderen Slice (Zeilen, Risiko, Ansatz). §3 nennt ihn nicht, §7 auch nicht,
  nur die Commit-Message. Die Änderung trägt die Annahmen von
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) sinnvoll weiter, das ist der Grund der Zeile.

**L-4 LOW** | quelle: Reviewer-Skill (Befund trägt Ausgang) | verifizierbar: nein | klasse: Befund ohne Ausgang
- pfad: Report `-adr-nachpruefung` · „S1 LOW | … Trennung ohne Pflichtfall“ und „I3 INFO: SPEC-501 verlangt die
  Abweisung auch, wenn nur einer der beiden Schlüssel fehlt“
- befund: Kein Slice, keine ADR und keine Notiz führt S1 (kein Pflichtfall, dass `referenceSearchBaseDns` in der
  Zielkonfiguration nichts öffnet) oder I3 weiter. `SEC-83` nennt den Fall eines fehlenden Schlüssels weiter nicht
  einzeln („ohne `referenceScope`, auch mit leerer Liste oder leerem Eintrag darin“). Der LDAP-Code existiert nicht,
  der Fall bleibt ungetestet.

**L-5 LOW** | quelle: Plan §2 Punkt 2 | verifizierbar: nein | klasse: Text nach der Prüfung geändert
- pfad: [ADR-0008](../plan/adr/0008-generischer-framework-kern.md) · „Die Autorisierung des Frameworks im Kern
  (`blf-policy`) ist in diesem Sinn keine IAM-Fachfunktion.“
- befund: Der Satz kam im Annahme-Commit `9727c26` hinzu, nach dem Stand der Nachprüfung (`7f6ca32`), und beantwortet
  deren INFO I1. Er ist vor dem Status-Wechsel geschrieben, die Hard Rule ist nicht verletzt, aber der angenommene
  Wortlaut ist nicht der geprüfte.

**L-6 LOW** | quelle: Plan §2 Punkt 4, Modul 9 Schritt 8 | verifizierbar: ja | klasse: Gate-Behauptung ohne Beleg
- pfad: `slice-038` §7 · (kein Beleg: §7 nennt keinen Lauf, keinen Hash, keinen Exit-Code)
- befund: Das Kästchen „`make gates` grün“ trägt keinen Anker. Selbst nachgefahren: `make docs-check` auf `dad8249`
  ohne Befund; den Volllauf nicht.

**I-1 INFO** | klasse: Report ist Abschrift
- Alle drei Reports sagen, die ausführende Session habe den Text abgelegt, „wortgleich bis auf verlinkte Kennungen“.
  Das ist offen benannt; der Inhalt ist, wie es der Skill verlangt, ohne Lösungsvorschlag.

**I-2 INFO** | klasse: Spannung zwischen Stratum und ADR
- Das Glossar des Lastenhefts nennt den BLF-Kern „kennt weder IAM noch ein Produkt“;
  [ADR-0008](../plan/adr/0008-generischer-framework-kern.md)
  lässt neutrale Begriffe in Kern-Verträgen zu (Weg A, vom Nutzer entschieden).
  [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  selbst verlangt nur den Aufbau
  ohne IAM-spezifische Abhängigkeiten. Das Glossar zu ändern ist ein Change Request, kein Gegenstand des Slice.

**I-3 INFO** | klasse: Wortlaut des Plans weicher als der Stand
- §1 „in den LDAP-Teil“ gegen gebaut „`settings` der Zielbindung, gelesen von `open-iam-provisioning`“.

**I-4 INFO** | klasse: Trigger-Audit der Welle erfasst nicht alle sechs
- `wave-010-durchstich` prüft die Trigger von [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), 0008 und 0063
  (auf Hinweis des Reviews), `wave-001` den von
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md);
  [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) und
  [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) stehen in keinem Audit. Ihre Trigger nennen kein
  Ergebnis dieser Wellen.

## Negativbefunde (geprüft, ohne Befund)

- `docs/plan/adr/`: sechs ADRs auf Status, Geschichte, Bezug-Richtung, Trigger, Fitness Function; Index-Zeilen.
- `spec/specification.md`: geänderte Abschnitte aus `7f6ca32`; keine ADR-, Slice- oder Wellen-Nennung in der Historie.
- `docs/user/`: `ziele-und-quellen.md` und Verweise aus `betrieb-rechte-im-ziel.md` auf `referenceScope`.
- Hard Rules §3.4, §3.5, §3.6: gewahrt; es wurde kein Gate gelockert.
- Reviews: Stände der Reports gegen die Commits, `5593df3` löst auf.

## Ungeprüft

- Werkzeugverhalten (a-check, Detekt, Konsist, Gradle, Maven); der Volllauf von `make gates`.
- Inhalt von [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) bis
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) über die Zitate in V-1 hinaus.
- Ob der Lauf des Reviewers wirklich in getrenntem Kontext lief; das belegt allein die Aussage der Reports.
