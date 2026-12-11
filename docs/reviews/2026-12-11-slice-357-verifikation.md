# Verifikation zu slice-357 — 2026-12-11

**Review-Art:** Verifikation gegen Definition of Done, Entscheidungen und Spezifikation (Modul 11). Die Frage ist
„Bauen wir es richtig?“, gegen die Zusage des Plans, nicht gegen den Diff.

**Gegenstand:** `slice-357`, Zweig `slice-357`, Basis `5ca89f22a` (`main`), Commits `d9065c67e` (Spec-Schärfung),
`4f4cec36a` (Fälle), `29b9caa22` (Plan), `30a3f0a09` (Stempel), `4daf1dafe` (Code-Review), `5136a8de6` und `23fdd090e`
(Befunde F-1 und F-2), `f307ff659` (Zusammenführung mit `main` bei `012351320`), `d76acf8d1` (Plan), `adc7e37bc`
(Stempel); verifizierter Stand `adc7e37bc`.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** Claude Opus 5.5 (`claude-opus-5-5`) · **Datum:** 2026-12-11.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-357 §1 (Ziel, Ausdrücklich NICHT), §2 (DoD), §3 (Entscheidung des Architects, Berichtigung zu slice-329 §3,
  Zustandsmatrix, Fälle je Zeile, Mutationsproben, Nachproben, Beleg der Durchstiche), §4, §6.
- [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) (Bezug);
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) (Durchstiche);
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel).
- `SPEC-336` Nr. 1 in der Fassung aus `d9065c67e`, `SPEC-463` Nr. 6 c), `THR-006` mit `SEC-36`.
- AGENTS.md §3.7, §3.8, §3.9, §6 (Beleg mit Commit).
- Code-Review vom 2026-12-11 (Datei `2026-12-11-slice-357-code.md` in diesem Verzeichnis): 3 LOW, 1 INFO.
- Sensor-Belege des Implementers: §3 (Mutationsproben auf `4f4cec36a`, Nachproben auf `23fdd090e`, Durchstiche auf
  `30a3f0a09`), Stempel in `adc7e37bc`.

---

## Eigene Läufe und Proben

Strikt nacheinander. `make gates` im Arbeitsbaum `/Development/ida-open/open-iam-slice-357` unter
`systemd-run --user --scope -p MemoryMax=12G`; Mutationen in einer Wegwerfkopie aus `git archive adc7e37bc` mit
kopiertem `.harness/state/bin` und `.harness/state/tools` (`/Development/ida-open/open-iam-v357-probe`, danach
entfernt), je `make test` unter `MemoryMax=6G`.

| Nr. | Lauf / Probe | Stand | Ergebnis |
|---|---|---|---|
| G1 | `make gates` | `adc7e37bc` | Exit 0 in 74 s. 43 von 45 stempelbaren Test-Einheiten übernommen, Stichprobe `test-blf-policy-jdk21` und `test-open-iam-provisioning-jdk25` `PASS`; `contract-test` 556 Fälle `PASS`; `coverage-check` 22 Module, 0 unter der Untergrenze, `blf-catalog` 90.9 % bei Untergrenze 90; `stempel-check` gültig. `git diff HEAD -- stempel` leer, kein Stempel-Commit nötig; `.harness/state/gates-passed.head` = `adc7e37bc`. Die Zeile „offener Belegentzug; Stempel … geloescht“ stammt aus den gestellten Läufen von `contract-test-probe.sh`, der Stempel im Arbeitsbaum ist unverändert. |
| G2 | Nachrechnung außerhalb des Repos (Python, Ganzzahl-Arithmetik nach RFC 8032 §5.1, `d` gegen die Konstante des Codes geprüft) | — | siehe „Torsionspunkte nachgerechnet“ unten; alle Erwartungswerte stimmen. |
| G3 | Mutation: Untergruppe gestrichen (`return point != IDENTITY`) **und** `KeyFactory.getInstance("Ed25519")` → `"EdDSA"` | `adc7e37bc` | Exit 2; auf JDK 21 und 25 je fünf rote Fälle. Aus den JUnit-Berichten je Punkt: `k-ord2L`, `k-ord4-0`, `k-ord4-1`, `k-ord4L-0`, `k-ord4L-1`, `k-ord8-0` bis `k-ord8-3`, `k-ord8L-0` bis `k-ord8L-3`, dazu der Fall Ordnung 2 und `k-oid-ed448`. Bestätigt die Nachprobe „Untergruppe gestrichen“ aus §3 Punkt für Punkt. |
| G4 | Mutation allein: `KeyFactory.getInstance("Ed25519")` → `"EdDSA"` | `adc7e37bc` | Exit 2; auf JDK 21 und 25 je genau ein roter Fall, `ein Ed25519-Schluessel mit falscher Punktlaenge, ohne SPKI oder mit fremder OID macht die Liste ungueltig`, und darin allein `k-oid-ed448`. Die übrigen 161 Fälle von `:blf-catalog:test` grün. Das Glied „Dekodierung“ hat damit einen Träger im Repo und eine Mutation mit rotem Fall (V-1). |

Nach den Proben ist die Wegwerfkopie entfernt; im Arbeitsbaum liefen allein lesende Befehle, `make gates` und
`make docs-check`.

**Torsionspunkte nachgerechnet (G2).** Erwartung aus dem Wortlaut von `SPEC-336` Nr. 1 („ein Punkt kleiner oder
gemischter Ordnung wird abgewiesen“), nicht aus dem Ist:

- Die Punkte kleiner Ordnung bilden eine zyklische Gruppe der Ordnung 8. Aus `ord8-0` erzeugt, liegen acht verschiedene
  Punkte vor: Ordnung 1 (neutral, `y = 1`), Ordnung 2 (`y = p − 1`), Ordnung 4 (`y = 0`, Vorzeichen 0 und 1),
  Ordnung 8 (`Y_ORD8_A` und `Y_ORD8_B`, je Vorzeichen 0 und 1). Die vier Fälle `ord8-*` sind genau die vier Punkte der
  Ordnung 8; alle liegen auf der Kurve, `4T ≠ O`, `8T = O`.
- Die sieben Punkte gemischter Ordnung `ord2L`, `ord4L-0/1`, `ord8L-0` bis `ord8L-3` dekodieren mit dem im Test
  genannten Vorzeichenbit, liegen auf der Kurve und sind als Menge gleich `{B + T : T kleiner Ordnung, T ≠ O}`;
  Ordnungen 2L, 4L, 4L, 8L, 8L, 8L, 8L.
- `ED25519_B_X` ist das `x` des Basispunkts; B, 3B, 5B, 10B aus den Rohwerten sind die Vielfachen von B.
- Zu `y` = 2, 7, 11, 13 gibt es mit keinem Vorzeichen ein `x`. `y = p + 1` reduziert auf den neutralen Punkt, `y = p`
  auf einen Punkt der Ordnung 4. Von den reduzierten Werten 0 bis 18 (die einzigen mit zweiter Kodierung) liegt allein
  `y = 1` in der Untergruppe — `y = p + 1` ist die einzige zweite Kodierung, die ohne `y < p` angenommen würde.
- Mit `4L` statt `L` bleiben genau `ord8-*` und `ord8L-*` abgewiesen; rot würden Ordnung 2, `ord4-*`, `ord2L`,
  `ord4L-*` — wie die Nachprobe in §3.

## Beleg der Durchstiche

DoD-Punkt 3 verlangt die drei Durchstiche, weil sich Hauptcode ändert (`recoverX` wird `internal`, Commit
`4f4cec36a`). Beleg: `30a3f0a09`, Nachfahre von `4f4cec36a`. Die JUnit-Berichte im Arbeitsbaum unter
`referenzanwendung/build/test-results/` tragen Zeitstempel zwischen dem Commit `30a3f0a09` (14:27) und dem nächsten
Commit `4daf1dafe` (14:51) und nennen `durchstichTest` 434, `keycloakTest` 13, `ganzerWegTest` 1 Fall, je 0
übersprungen, 0 Fehlschläge, 0 Fehler — wie §3.

`git diff --name-only 30a3f0a09 HEAD` nennt allein `TenantAllowlistTest.kt` (Testquelle von `blf-catalog`), den Plan,
den Code-Review, die aus `main` übernommenen Plan-Dokumente (`roadmap.md`, `wave-012-teststufen.md`, slice-382 bis
slice-390) und sechs Stempel von `blf-catalog` und `referenzanwendung`. Keine davon lesen die Durchstiche. Der Beleg
gehört damit nach AGENTS.md §6 zum verifizierten Stand; die Durchstiche liefen nicht neu.

## Abgleich mit der Definition of Done

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| 1 — Entscheidung in `SPEC-336` Nr. 1 mit Historienzeile; ADR nur bei Architektur-Wirkung | erfüllt | `d9065c67e`: Satz zu RFC 8032 §5.1.3 (`y < p`, Wurzel, `x = 0` ohne Vorzeichenbit), Untergruppe primer Ordnung L, kein neutraler Punkt, „ein Punkt kleiner oder gemischter Ordnung wird abgewiesen“; Historienzeile ohne ADR, Slice oder Welle. „Keine ADR“ ist in §3 begründet (kein Baustein, keine Abhängigkeit, keine Schnittstelle). Seit `d9065c67e` unverändert (`git diff d9065c67e HEAD -- spec/` leer). |
| 2 — je Glied ein Fall mit `ALLOWLIST_INVALID` bzw. Übernahme; jedes Glied einzeln mutiert mit rotem Fall; verdeckte Glieder mit trennendem Punkt | erfüllt, mit V-1 | Fälle je Zeile der Matrix liegen vor (Tabelle unten). Mutationen: `y < p`, `x = 0`/Vorzeichen, neutral, Untergruppe, Wurzel nach §3 (Stand `4f4cec36a`); Untergruppe Punkt für Punkt durch G3 bestätigt. „Wurzel“ ist an der Übergabe verdeckt; §3 nennt den trennenden Punkt am Dekodierschritt (`recoverX` mit `y = 2`). „Dekodierung“: §3 sagt, es gebe keine Mutation; G4 zeigt eine mit rotem Fall. |
| 3 — `make gates` grün; Durchstiche bei Hauptcode | erfüllt | G1 auf `adc7e37bc`; Durchstiche siehe oben. Auf `main` nach dem Merge zu wiederholen (§5, A-4). |
| Review mit Report | erfüllt | Code-Review vom 2026-12-11; F-1 bis F-3 geschlossen (Nachschau unten), F-4 ohne Aktion. |
| Doku-Update bei Änderung eines öffentlichen Vertrags | offen | `SPEC-336` Nr. 1 ist geschärft, das Verhalten ist unverändert. `docs/user/autorisierung-einrichten.md` sagt „Eine andere Form führt bei der Übergabe zu `ALLOWLIST_INVALID`“ und nennt die Annahme der Punkte nicht. Weder Plan noch Commits sagen, ob die Nutzer-Doku nachgezogen wird oder warum nicht (V-2, A-2). |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen der Welle | offen | Closure-Pflichten; A-1 bis A-4. |

**DoD gegen „Ausdrücklich NICHT“ und die Grenzen der Vorgänger.** Keine DoD-Zeile sagt zu, was §1 ausschließt:
`validP256Point` und `publicKey` sind unverändert (`git diff 5ca89f22a HEAD -- blf` berührt allein
`Ed25519PublicPoint.kt` und `TenantAllowlistTest.kt`); `spec/lastenheft.md` unberührt; keine Installations-Allowlist.
Die Grenze aus slice-329 §3 („`y >= p` allein äquivalent“) wird in §3 ausdrücklich berichtigt, nicht stillschweigend
übergangen; Code-Review F-4 bestätigt die Berichtigung am Lauf. Ohne Befund an der DoD.

## Matrix ↔ Fall

| Zeile der Matrix | Fall in `TenantAllowlistTest` | Ergebnis |
|---|---|---|
| Basispunkt (Kontrolle) | `Ed25519-Punkte dekodieren auf beiden Wegen der Wurzel und mit beiden Vorzeichen` (B, 3B, 5B, 10B übernommen) | vorhanden; Werte nachgerechnet |
| `y = p + 1` | `ein Ed25519-y ab p ist eine zweite Kodierung …` (dazu `y = p`) | vorhanden; trennt `y < p` (Code-Review F-4) |
| `x = 0` mit Vorzeichenbit | `ein Ed25519-Punkt mit x gleich 0 und gesetztem Vorzeichenbit …` | vorhanden |
| neutraler Punkt | `der neutrale Ed25519-Punkt …` | vorhanden |
| Ordnung 2 | `ein Ed25519-Punkt der Ordnung 2 …` | vorhanden; rot in G3 |
| Ordnung 4 (beide) | `ein Ed25519-Punkt der Ordnung 4 …` (`ord4-0`, `ord4-1`) | vorhanden; je Punkt rot in G3 |
| Ordnung 8 (alle vier) | `ein Ed25519-Punkt der Ordnung 8 …` (`ord8-0` bis `ord8-3`) | vorhanden; je Punkt rot in G3 |
| gemischte Ordnung 2L, 4L, 8L | `ein Ed25519-Punkt gemischter Ordnung …` (sieben Punkte) | vorhanden; je Punkt rot in G3 |
| keine Wurzel | `zu einem Ed25519-y ohne Wurzel gibt es kein x …` (`recoverX` für 2, 7, 11, 13, beide Vorzeichen; Übergabe mit Vorzeichen 0) | vorhanden |
| Dekodierung (Länge, SPKI, OID) | `ein Ed25519-Schluessel mit falscher Punktlaenge, ohne SPKI oder mit fremder OID …` (fünf Schlüssel) | vorhanden; `k-oid-ed448` rot in G4, die übrigen vier weist allein die JDK ab |

Jeder Fall prüft über `rejected` `ALLOWLIST_INVALID`, unveränderten Stand, ein `REJECTED`-Ereignis und die weiter
mögliche Aktivierung; jede Klasse von Punkten steht je Punkt in einer Zusicherung von `assertAll` und nennt im Bruch den
Namen (`k-<name>`), wie G3 zeigt.

## Nachschau der Befunde des Code-Reviews

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 (LOW) — Soll-Menge nur teilweise belegt | geschlossen | `5136a8de6`, `23fdd090e`: alle acht Punkte kleiner Ordnung und alle sieben gemischter Ordnung zu B mit Fall; G2 rechnet die Vollständigkeit nach, G3 zeigt je Punkt rot. |
| F-2 (LOW) — Plan behauptet Fälle der Dekodierung, die fehlen | geschlossen | `5136a8de6`: Fall mit `laenge-31`, `laenge-33`, `ohne-spki`, `oid-x25519`, `oid-ed448`; §3 nennt ihn in der Fall-Tabelle. Die Folgeaussage in §3, die Dekodierung habe keine Mutation, trifft nicht zu (V-1). |
| F-3 (LOW) — `4f4cec36a` löst auf `main` nicht auf | geschlossen in der Form von AGENTS.md §6 | §3 nennt zu jedem Proben-Stand den Vorgänger auf `main` und die Dateien bis zum belegten Stand. Nachgeprüft: `git diff --name-only 5ca89f22a 4f4cec36a` = die vier genannten Dateien; `git diff --name-only 012351320 23fdd090e` = die genannten Dateien samt der sechs Stempel. `5ca89f22a` und `012351320` liegen auf `main`. Die Hashes des Zweigs (`4f4cec36a`, `23fdd090e`, `30a3f0a09`) lösen erst nach einem Merge ohne Rebase auf (A-4). |
| F-4 (INFO) | ohne Aktion | — |

Keine Nachverifikation; eine Wiederholung derselben Befundklasse stellt sich nicht.

## Entscheidungs-Konformität

| Entscheidung | Ergebnis |
|---|---|
| Entscheidung des Architects: Prüfung bleibt, Untergruppe und neutraler Punkt verlangt | eingehalten: `Ed25519PublicPoint.isValid` unverändert bis auf die Sichtbarkeit von `recoverX`; die Zusage steht in `SPEC-336` Nr. 1. |
| P-256 beim Wortlaut | eingehalten: `validP256Point` unverändert. |
| Keine ADR | tragfähig: keine neue Abhängigkeit, kein neuer Baustein, keine neue Schnittstelle; `recoverX` ist `internal` in einem `internal object`. |
| `SPEC-336` Nr. 1 ↔ Code | Jedes Glied des Satzes hat seine Stelle: `y < p` (`y >= FIELD`), Wurzel und `x = 0`/Vorzeichen (`recoverX`), Untergruppe (`multiplyByGroupOrder`), neutral (`point != IDENTITY`); „DER `SubjectPublicKeyInfo` mit Ed25519“ trägt `KeyFactory.getInstance("Ed25519")` mit dem Vergleich der Kodierung. Die Addition in `add` ist die der verdrehten Edwards-Kurve mit `a = −1`. |
| AGENTS.md §3.9 | eingehalten: Gegenfall `y = p + 1` weist vor dem Vergleich ab; nach G2 die einzige zweite Kodierung, die ohne `y < p` angenommen würde. |
| AGENTS.md §3.7 | KDoc von `recoverX` und die KDocs der Fälle nennen, was die Stelle hat; Werte nachgerechnet. |
| AGENTS.md §3.8 | eingehalten: Stempel-Commits `30a3f0a09` und `adc7e37bc` aus Läufen; G1 übernimmt sie ohne Diff. |
| Commits | jede Nachricht mit `slice-357` und [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), keine `SPEC-*`/`ARC-*`. Der Übergang nach `in-progress/` liegt auf `main` (`9567d514e`, `996b1468d`). |

## Plan-vs-Code-Diff

| Plan §3 | Code | Abweichung |
|---|---|---|
| `spec/specification.md` (`SPEC-336` Nr. 1, Historie) | `d9065c67e` | keine |
| `Ed25519PublicPoint.kt`: Prüfung bleibt, `recoverX` `internal` | genau das | keine |
| `TenantAllowlistTest`: Fälle je Glied | Fälle je Zeile der Matrix, Hilfen `rejectedEach`, `rejectedEachKey`, `spki`, `hexBytes`, `hex` | keine |
| `stempel/` | sechs Stempel von `blf-catalog` und `referenzanwendung` | keine |
| „Die Fälle der Dekodierung haben keine Mutation: Die Abweisung leistet `KeyFactory` der JDK, nicht Code des Repos.“ | Die Wahl der `KeyFactory` ist Code des Repos; G4 färbt `k-oid-ed448` rot | V-1 |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | DoD-Punkt 2 verlangt für jedes Glied, auch „Dekodierung“, eine Mutation mit rotem Fall. §3 sagt, die Dekodierung habe keine, weil `KeyFactory` der JDK abweise und kein Code des Repos. Die Wahl `KeyFactory.getInstance("Ed25519")` in `ApprovalKeys.publicKey` ist Code des Repos: Mit `"EdDSA"` dekodiert ein Ed448-SPKI, dessen Punkt-Bytes die von B mit Nullen sind, zu einem `EdECPublicKey` mit `y = y_B`, `isValid` nimmt ihn an, und allein `k-oid-ed448` wird rot (G4, JDK 21 und 25). Die übrigen vier Schlüssel des Falls weist allein die JDK ab. Der Liefer-Punkt ist mit G4 erfüllt; die Aussage in §3 ist es nicht. | slice-357 §2 Punkt 2; AGENTS.md §3.7 (Behauptung gegen die Stelle) | slice-357 §3 · »Die Fälle der Dekodierung haben keine Mutation« | ja — G4 | Mutation eines Glieds für unmöglich erklärt, das einen Träger im Repo hat |
| V-2 | INFO | `SPEC-336` Nr. 1 sagt nun zu, welche Ed25519-Punkte angenommen werden; die Nutzer-Doku `docs/user/autorisierung-einrichten.md` nennt allein die Form. Das Verhalten ist unverändert, und ein Schlüssel aus einer üblichen Schlüsselerzeugung erfüllt die Bedingung immer. Ob das ein Doku-Update verlangt, entscheidet die Closure; der Plan sagt dazu nichts. | DoD „Doku-Update bei Änderung eines öffentlichen Vertrags“ | `docs/user/autorisierung-einrichten.md` · »Eine andere Form führt bei der Übergabe zu `ALLOWLIST_INVALID`.« | nein | DoD-Punkt ohne Aussage |
| V-3 | INFO | Die Testzeile `SEC-36` zu `THR-006` in `spec/specification.md` nennt die ungültigen `publicKey`-Formen (ohne Auffüllzeichen, Restbits), nicht die abgewiesenen Ed25519-Punkte. Kein DoD-Punkt verlangt sie; die Fälle liegen vor. | `SPEC-336` Nr. 1 gegen `SEC-36` | `spec/specification.md` · »Liste mit einem `publicKey` ohne Auffüllzeichen und mit Restbits im letzten Zeichen« | nein | Testzeile des Registers hinter der geschärften Zusage |

## Auflagen an die Closure

- **A-1** — §3 nennt zur Dekodierung die Mutation aus G4 (`"Ed25519"` → `"EdDSA"`, rot allein `k-oid-ed448`) und
  grenzt die vier Schlüssel ab, die allein die JDK abweist; die Closure-Notiz nennt die Finding-Klasse von V-1.
- **A-2** — §7 sagt zu V-2, ob `docs/user/autorisierung-einrichten.md` nachgezogen wird, mit Grund; V-3 bekommt einen
  Ausgang (Nachzug, Slice in `open/` oder ohne Aktion mit Grund).
- **A-3** — Das Risiko aus §6 („Entfällt die Prüfung, sinkt die Abdeckung“) trägt den Ausgang *entfallen*: Die Prüfung
  bleibt, `blf-catalog` steht in G1 bei 90.9 % über der Untergrenze 90. Das Beobachtungs-Register wird fortgeschrieben
  (§8 nennt `BEO-ALL/tragende-stelle-ohne-fall` und `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert`), oder §7
  nennt den Ausgang ohne Beobachtung.
- **A-4** — Merge nach `main` ohne Rebase, damit die Hashes in §3 (`4f4cec36a`, `23fdd090e`, `30a3f0a09`) auflösen;
  sonst nennt §3 die Stände nach AGENTS.md §6 neu. Danach `make gates` auf `main` (§5) und die Finding-Klassen von
  Review und Verifikation im Lerneintrag.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Mutation eines Glieds für unmöglich erklärt, das einen Träger im Repo hat · DoD-Punkt
ohne Aussage · Testzeile des Registers hinter der geschärften Zusage

## Verdikt

**DoD erfüllt, soweit sie vor der Closure prüfbar ist; Merge-blockierend: nein.** Belegt auf `adc7e37bc` sind
Liefer-Punkt 1 (Satz in `SPEC-336` Nr. 1 mit Historie, keine ADR mit Grund), Liefer-Punkt 2 (Fall je Zeile der
Matrix; alle Torsionspunkte und Punkte gemischter Ordnung nachgerechnet und vollständig; Untergruppe je Punkt rot in
G3; Dekodierung rot in G4 entgegen §3, V-1) und Liefer-Punkt 3 (`make gates` grün in G1, Durchstiche auf `30a3f0a09`
mit Exit 0 und tragfähigem Abstand zum Endstand). Die drei LOW des Code-Reviews sind geschlossen. Offen bleiben die
Closure-Pflichten in A-1 bis A-4.

**Übergabe:** an den Planner zur Closure. Dieser Bericht ersetzt kein Review; er prüft Zusage und Beleg, nicht den Diff
gegen Plan und Hard Rules.
