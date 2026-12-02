# Verifikation slice-110: kanonische Base64-Form im Freigabenachweis — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2) und Plan (§3, §6) des
[Slice](../plan/planning/in-progress/slice-110-kanonische-base64-form-im-freigabenachweis.md), Bezug
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

**Vorbehalt:** Gebaut hat w2, reviewt hat w3
([Review](2026-12-02-slice-110.md): 0 HIGH, 0 MEDIUM, 0 LOW, 4 INFO); der Verifier (w1) hat weder gebaut noch
reviewt. Stand `ecbfec7` (Code-Stand `4db9279`, danach nur Doku und Review), Arbeitsbaum
`/Development/open-iam-verif-110` (detached), Maschine w1. Der Report des Reviews trägt hier nur, was ich unten selbst
nachgefahren habe, keine DoD-Zeile. Ich setze kein Kästchen.

## Ergebnis

Die Zusage von DoD (1) ist am Code und an eigenen Mutationen bestätigt, `make gates` und alle drei Durchstich-Targets
sind auf dem Stand grün; offen bleiben die Zeilen, die erst die Closure schreibt (DoD (2), (3), Closure-Notiz,
Beobachtungs-Register, §6), und der Träger der Allowlist-Übernahme nach `SPEC-336` Nr. 1 (V-1).

## DoD Zeile für Zeile

| Nr. | Behauptung (§2) | Beleg | bestätigt |
|---|---|---|---|
| 1 | `decode` verlangt kanonische Form, sonst `RULE_PACKAGE_INTEGRITY_FAILED` über den bestehenden Weg; Fälle je Eingang, je Abweichung, an drei Stellen; jeder Fall rot unter „`decode` wie heute“ | `PackageApprovals.kt` Z. 230–235: `decode` ruft den Decoder und `require`t die gleiche erneute Kodierung; Aufrufer allein `verify` (Unterschrift) und `publicKey(entry)`; `verify` fängt die Ausnahme als ungültige Unterschrift. Ein Dekodieraufruf im ganzen Baum (`grep Base64`). Sieben Fälle je Eingang und Stelle, je beide Abweichungen (Mutationen M1 bis M3) | ja |
| 2 | Lücken in `SPEC-463` Nr. 6 c), `SPEC-041` e), `SPEC-185` stehen in der Closure-Notiz und haben einen Träger in `open/` | Closure-Notiz §7 „offen bis zur Closure“; die Lücke zu `publicKey` ist als Lesart in §6 genannt, ihr Ausgang steht aus; zur Allowlist-Übernahme siehe V-1 | nein, steht aus (V-1) |
| 3 | R-35 in CO-008 aufgelöst und in der Geschichte vermerkt | [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md): Zeile R-35 nennt `slice-110` als Folge-Slice, Grenze „nein“; Geschichte führt nur die Aufnahme am 2026-12-02 | nein, steht aus |
| 4 | `make gates` grün; Durchstiche grün, wenn die Kodierung der Referenzanwendung sich ändert ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)) | `make gates` Exit 0 (siehe Läufe); die Kodierung ändert sich nicht (`Freigabe.kt` kodiert mit `getEncoder`, `Freigeber.kt` kodiert nichts); der Diff berührt dennoch Code, also fordert Nr. 3 a) die drei Durchstiche: alle Exit 0 | ja |
| 5 | Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review | [Report](2026-12-02-slice-110.md) liegt; Reviewer w3, Autor w2 | ja |
| 6 | Doku-Update, falls ein öffentlicher Vertrag berührt ist | Kein neuer Vertrag; `docs/user/regelpakete.md` Z. 96 nennt für `signature` Base64 mit Auffüllzeichen schon; zum `publicKey` siehe V-3 | ja, mit V-3 |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | §7: sechs Zeilen „offen bis zur Closure“ | nein, steht aus |
| 8 | Beobachtungs-Register fortgeschrieben, oder „keine“ in §7 | §7 nennt nichts; §8 nennt zwei Beobachtungen als gesichtet | nein, steht aus |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | Beide Risiken tragen „Ausgang: bei Closure“, also keinen (siehe unten) | nein, steht aus |

### Zu DoD (2) und zur Allowlist-Übernahme, Zeile für Zeile

- **Wortlaut von DoD (2):** bedingt („Zeigt ein Fall eine Lücke …“) und auf `SPEC-463` Nr. 6 c), `SPEC-041` e),
  `SPEC-185` gerichtet. Er verspricht die Übernahme der Allowlist (`ALLOWLIST_INVALID`, `SPEC-336` Nr. 1) **nicht**; §1
  schließt sie aus, §„Berührte Spec-Stellen“ nennt `SPEC-336` Nr. 1 ausdrücklich mit „die Übernahme bleibt
  ausgeschlossen“. Die Formulierung ist daher **nicht zu weit**, und die Abweichung des Codes von `SPEC-336` Nr. 1 macht
  keine Zeile der DoD falsch.
- **Code gegen Spec:** `grep` nach `AllowlistPort`, `ALLOWLIST_INVALID`, `ALLOWLIST_CHANGE` über `blf/` und `iam/`
  liefert nichts; die Komposition übergibt `allowlist: (TenantId) -> List<AllowlistEntry>`. Die Hälfte, die wirkt, ist
  gebaut: Ein nicht kanonischer `publicKey` fällt bei der Prüfung einer Unterschrift mit
  `RULE_PACKAGE_INTEGRITY_FAILED` durch (fail-closed; Test: Entgegennahme, Aktivierung, Laden).
- **Urteil:** DoD (2) ist **noch nicht erfüllt**, aber nicht wegen der Formulierung, sondern weil die Closure-Notiz
  fehlt.
  Die Lücke ist nur auf Wellen-Ebene getragen, nicht als Slice in `open/` (V-1). Träger: `wave-004-kern`; w1 trägt die
  Übernahme dort ein.

### Zu §6, Ausgänge, die der Verifier erwartet

- **„`publicKey`-Code ist Lesart des Codes“:** Ausgang lässt sich bestätigen: `verify` führt `publicKey(entry)` im
  selben
  `try` wie die Unterschrift; die Lesart deckt sich mit `SPEC-041` e) und bleibt auch nach `SPEC-336` Nr. 1 gültig
  (Tiefenverteidigung, falls die Übernahme je einen Wert durchließe). Nicht geschlossen, bis die Closure ihn schreibt.
- **„Referenzanwendung/Messung tragen Werte ohne Auffüllzeichen“:** Die Annahme ist **falsch**; der Ausgang ist
  „entfallen“. Beleg: `grep Base64|base64` über `referenzanwendung/`, `iam/`, `blf/` (ohne Tests): Treffer allein
  `Freigabe.kt` Z. 51 und 62, beide `Base64.getEncoder()`; kein `getUrlEncoder`, kein `withoutPadding` im Produktcode
  (der Treffer unter `docs/plan/adr/belege/0023/` ist ein Beleg einer ADR, kein Produktcode). Die Durchstiche sind
  grün, sie hätten einen Wert ohne Auffüllzeichen abgewiesen.
- **ECDSA-Unterschrift ohne Auffüllzeichen:** Bei 70 bis 72 Byte DER ist die kanonische Form mit Auffüllzeichen,
  außer bei Länge 0 modulo 3 (dort gibt es keines und keine Abweichung). Kein Risiko, kein eigener Fall; die Zeile von
  `decode` ist dieselbe wie bei Ed25519 (Review INFO-3; ich teile das Urteil). Eine gespiegelte ECDSA-Unterschrift
  (`s` ↔ `n-s`) ist kanonisch kodiert und liegt außerhalb dieses Slice (§1: `wave-004-kern`).

## Plan gegen Diff (§3)

`git diff 8da65af 4db9279` ohne `stempel/`: vier Dateien, alle von §3 genannt oder fortgeschrieben.

| §3-Zeile | im Diff | Befund |
|---|---|---|
| `PackageApprovals.kt` (update) | ja, neun Zeilen (`decode` und KDoc von `verify`) | stimmt |
| `FreigabenachweisTest.kt`, `CatalogFixture.kt` (update) | ja, +183 und +21 Zeilen (Objekt `Kodierung`) | stimmt |
| Referenzanwendung „prüfen“, später „geprüft, nicht geändert“ | keine Datei dort im Diff | stimmt |
| nicht in §3 | Slice-Datei (§3 fortgeschrieben, `6789b81`), vier Stempel (`58a6f6e`, `4db9279`) | in Ordnung |

Nichts außerhalb von §1: keine Spec-Datei, kein `AllowlistPort`, kein Vergleich der Unterschriften als Zeichenkette,
kein `signedAt`.

## Mutationen

Wegwerfkopie des committeten Stands (`git archive`) unter
`/tmp/claude-1000/-Development-open-iam/e5b70443-49ac-49ac-809b-84e056d6ebde/scratchpad/mut/`, je Mutation eine Kopie,
`make test` (JDK 21 und 25); nie im Arbeitsbaum. Bezugsgröße: `FreigabenachweisTest` 30 Fälle; das Modul führt
36 Tests (mit `RulePackageCatalogTest`, 6, durchweg grün).

| Nr. | Mutation in `decode` | `make test` | rot in `FreigabenachweisTest` | Welche Abweichung |
|---|---|---|---|---|
| M1 | `require` der erneuten Kodierung entfernt („wie heute“) | Exit 2 | **7 von 30**, auf JDK 21 und 25 | beide: Auffüllzeichen fehlen, Restbits |
| M2 | Auffüllzeichen-Prüfung entfernt (Vergleich ohne `=` an den Enden) | Exit 2 | **7 von 30**, JDK 21 und 25 | allein „Auffüllzeichen fehlen“ (Meldung nennt `k-author`, `k-approver`) |
| M3 | Restbits-Prüfung entfernt (nur `endsWith("=")` oder Länge durch 3 teilbar) | Exit 2 | **7 von 30**, JDK 21 und 25 | allein „Restbits im letzten Zeichen“ |

Die sieben roten Fälle sind in allen drei Mutationen dieselben: Entgegennahme (Unterschrift, `publicKey`), erneute
Übergabe in anderer Kodierung, Aktivierung (Unterschrift, `publicKey`), Laden (Unterschrift, `publicKey`). Die zwei
Abweichungen sind getrennt gefangen: M2 und M3 färben genau die je eigene Form in der Meldung. Die 23 übrigen Fälle,
darunter der kanonische, bleiben grün. Zahl des Reviews (7 von 30 bei M1) bestätigt.

## Läufe

Alle in `/Development/open-iam-verif-110`, seriell nacheinander, auf `ecbfec7`. `docker ps -a` vorher leer, kein
fremdes Compose-Projekt. Die Mutationsläufe liefen daneben (ohne Docker) und haben die Dauer von `make gates`
eher verlängert als verkürzt.

| Target | Exit | Dauer |
|---|---|---|
| `make durchstich` | 0 | 74 s |
| `make durchstich-keycloak` | 0 | 67 s |
| `make durchstich-ganzer-weg` | 0 | 59 s |
| `make gates` | 0 | 68 s |

`make gates`: `solid-check` 8 Befunde, davon 0 FAIL; `stempel-check` gültig. Die Dauer ist kurz, weil Test-Tasks mit
passendem Stempel übernommen wurden (`SPEC-024`, `SPEC-513`); das Ergebnis der Tests belegen in diesem Lauf also Stempel
und meine Mutationsläufe (der blf-catalog-Stempel passt zum Code), nicht ein frischer Lauf jedes Tests.
`make docs-check-host` nach diesem Bericht: siehe Rückmeldung des Auftrags.

## Befunde

| Nr. | Stufe | Befund |
|---|---|---|
| V-1 | LOW | Die Übernahme der Allowlist samt dritter Fall von `ALLOWLIST_INVALID` (`SPEC-336` Nr. 1, Stand `4822eb6`) hat keinen Code und keinen Slice in `open/`; getragen nur von der Welle `wave-004-kern`, deren Zeile in der Roadmap die Übernahme nicht nennt (sie nennt `slice-110` für „Base64-Form, Vergleich, `signedAt`“). `SEC-36` führt keinen nicht kanonisch kodierten Schlüssel auf. DoD (2) verlangt für eine Lücke einen Träger in `open/`; bis dahin ist Zeile 2 nicht bestätigbar. Träger: `wave-004-kern`; w1 trägt ein; ein Slice in `open/` oder die Wellenzeile mit Namen, und der Pflichtfall an `SEC-36` (Architect). Wirkung begrenzt: fail-closed bei der Prüfung |
| V-2 | LOW | §6 trägt für beide Risiken „Ausgang: bei Closure“, also keinen; das zweite Risiko beruht auf einer falschen Annahme (die Referenzanwendung ändert die Kodierung nicht, siehe oben). Die Closure trägt „entfallen“ mit dem Beleg ein; das erste „bestätigt, Lesart bleibt“ |
| V-3 | INFO | `docs/user/autorisierung-einrichten.md` Z. 200 nennt `publicKey` ohne Kodierung; `AllowlistEntry` (`blf-api` `Rules.kt` Z. 31) sagt „in Base64“ und `SignatureApproval` (Z. 8) „`signature` Base64“, beide ohne „kanonisch, mit Auffüllzeichen“. Wirkung wie bei `signature` (`docs/user/regelpakete.md` Z. 96) nennen; kein Muss dieses Slice |
| V-4 | INFO | Zeile R-35 in CO-008 trägt „Grenze im Code: nein“. Mit der Auflösung entfällt die Zeile; bis dahin steht die KDoc von `decode` schon da, die Zelle ist überholt |
| V-5 | INFO | Review INFO-2 (Zeilenumbruch, URL-Alphabet, zu viel Auffüllen ohne Fall) und INFO-3 (ECDSA-Unterschrift ohne eigenen Fall) bestätigt: die Mutationen M1 bis M3 zeigen, dass die zwei Formen, die der JDK-Decoder annimmt, je einzeln gefangen sind; die übrigen weist der Decoder selbst ab. Kein Mangel |

HIGH 0 · MEDIUM 0 · LOW 2 · INFO 3.

## Grenzen

- Nicht bestätigt, weil die Closure sie erst schreibt: DoD (2), (3), Closure-Notiz, Beobachtungs-Register, §6.
- Die Fälle für ECDSA-Unterschrift und die Randformen des Reviews (INFO-2) habe ich nicht eigens erzeugt; ich habe die
  Mutationen und die Meldungen der Fälle gelesen, nicht jede Eingabe einzeln.
- `make gates` übernahm Stempel; ein vollständig frischer Testlauf ohne Stempel ist nicht Teil dieses Belegs, der
  Test des Moduls lief jedoch in M1 bis M3 (auf einem Quelltext mit Mutation) und im Review (30 von 30 grün).
- Der Lauf von w2 für `slice-058` auf einer anderen Maschine berührt diese Läufe nicht; geprüft habe ich den
  Zustand der Docker-Container auf w1 vorher, nicht den der anderen Maschine.
