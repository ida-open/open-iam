# Slice slice-357: Untergruppe der Ed25519-Freigabeschlüssel festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).

**Berührte Spec-Stellen:** `SPEC-336` Nr. 1 (Prüfung der Liste) · `SPEC-463` Nr. 6 c) (Schlüsselform).

**Verantwortlich:** Claude (Zweig `slice-357`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `SPEC-336` Nr. 1 sagt, ob ein Ed25519-Schlüssel der Allowlist einen Punkt der Untergruppe primer Ordnung
tragen muss und ob der neutrale Punkt abgewiesen wird; die Prüfung in `blf-catalog` und ihre Fälle folgen dem Satz.

Spec-Lücke 1 aus [slice-329](../done/wave-011-testabdeckung/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md)
§6 (Code-Review F-3): `SPEC-336` Nr. 1 verlangt für einen Ed25519-Schlüssel die SPKI-Form, nicht die Untergruppe primer
Ordnung und nicht die Abweisung des neutralen Punkts. `Ed25519PublicPoint` weist beides ab, ohne Zusage und ohne Fall.
Die Prüfung der Gruppenordnung verdeckt zugleich `y >= p` und die Wurzelprüfung: Mutiert man eines davon allein, bleibt
`:blf-catalog:test` grün, und fiele die Ordnungsprüfung bei einem Umbau weg, färbte keine Probe rot.

Zuerst ein **Architect-Durchgang**: Der Architect entscheidet zwischen zwei Wegen. Entweder verlangt `SPEC-336` Nr. 1
die Untergruppe primer Ordnung und weist den neutralen Punkt ab, oder der Satz stellt beides frei und die Prüfung
entfällt. Danach baut der Implementer die Fälle zu dem Satz, je Glied der Prüfung einen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung an der Prüfung von P-256-Schlüsseln — deren Glieder haben Fälle mit roter Mutation
  (slice-329 §3); die Lücke betrifft allein Ed25519.
- Keine Änderung am Lastenheft — die Frage ist eine technische Festlegung der Schlüsselprüfung; das Lastenheft sagt die
  Freigabe vor Aktivierung zu, nicht die Gruppe des Punkts.
- Keine Installations-Allowlist — ihr Träger ist die Zeile in [wave-004-kern](../wave-004-kern.md) §4
  („Installations-Allowlist der Freigabeschlüssel“).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Eine Entscheidung des Architects legt in `SPEC-336` Nr. 1 fest, ob ein Ed25519-Punkt in der Untergruppe primer
      Ordnung liegen muss und ob der neutrale Punkt abgewiesen wird, mit Zeile in der Historie der Spezifikation; eine
      ADR nur, wenn der Weg Architektur-Wirkung hat, dann mit `SPEC-336` in `Schärft:`.
- [x] `Ed25519PublicPoint` folgt dem Satz; je Glied der Prüfung (Dekodierung, `y >= p`, Wurzel, Gruppenordnung,
      neutraler Punkt) ein Fall zu
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) mit
      `ALLOWLIST_INVALID` bzw. Übernahme, und jedes Glied einzeln mutiert mit rotem Fall in einem eigenen Arbeitsbaum
      (`AGENTS.md` §6); ein Glied, das ein anderes verdeckt, nennt §3 mit dem Punkt, der es trennt.
- [x] `make gates` grün; ändert sich Hauptcode, fährt die Closure die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-336` Nr. 1, Historie) | update | Entscheidung des Architects |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/Ed25519PublicPoint.kt` | update | Die Prüfung bleibt (Entscheidung unten); der Dekodierschritt `recoverX` ist `internal`, damit der Fall der Wurzel ihn erreicht |
| `blf/core/blf-catalog/src/test/` (`TenantAllowlistTest`) | update | Fälle je Glied zu [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und `SPEC-336` Nr. 1 |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Ausgang der Mutationsproben aus slice-329 §3 („Grün geblieben“): `y >= p` allein und die Wurzelprüfung allein sind
  dort gegenüber der Gruppenordnung äquivalent, die Gruppenordnung allein und `point != IDENTITY` allein ohne Zusage.
  Feste Punkte B, 3B, 5B, 10B liegen schon als Fälle vor; ein Punkt kleiner Ordnung und der neutrale Punkt fehlen.

**Entscheidung des Architects (2026-12-11):** `SPEC-336` Nr. 1 verlangt die Dekodierung nach RFC 8032 Abschnitt 5.1.3,
die Untergruppe primer Ordnung und die Abweisung des neutralen Punkts; die Prüfung in `Ed25519PublicPoint` bleibt.
Grund: Zu einem Punkt kleiner Ordnung gibt es keinen geheimen Schlüssel, eine gültige Unterschrift darunter kann jeder
erzeugen, und der Principal des Eintrags trüge eine Unterschrift, die nicht seine ist
([LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), THR-006); ein
Punkt gemischter Ordnung macht die Prüfung einer Unterschrift vom Verfahren des Prüfers abhängig. Mit der Untergruppe
gilt für beide Algorithmen dasselbe: angenommen werden die Punkte der Gruppe primer Ordnung außer dem neutralen.
**Keine ADR:** Der Satz schärft eine Annahmebedingung an bestehender Stelle, ohne Baustein, Abhängigkeit oder
Schnittstelle zu ändern; die Spezifikation ist dafür fortschreibbar. **P-256 bleibt beim Wortlaut** („auf der benannten
Kurve P-256“) — akzeptiertes Negativ: Bei Kofaktor 1 liegt jeder Kurvenpunkt außer dem Punkt im Unendlichen in der
Gruppe primer Ordnung, eine Untergruppen-Frage entsteht nicht, und die Glieder haben Fälle (slice-329 §3).

**Berichtigung zu slice-329 §3:** `y >= p` ist nicht verdeckt. JDK 21 nimmt `y` beim Dekodieren von SPKI unreduziert
an und kodiert ihn gleich zurück; `y = p + 1` ist die zweite Kodierung des neutralen Punkts, besteht ohne das Glied
`y < p` alle übrigen (der Vergleich mit dem neutralen Punkt sieht `y` unreduziert) und trennt es. Verdeckt ist allein
die Wurzel. Die Matrix stammt aus einem Modell der Prüfung (`isValid` je Glied abgeschaltet) und aus einem Lauf von
`KeyFactory("Ed25519")` unter JDK 21; der Implementer belegt jede Zeile mit seinem Fall.

**Zustandsmatrix je Glied** — Eingabe ist `publicKey` als SPKI mit `algorithm = ED25519`, `y` und Vorzeichenbit von
`x` in der Kodierung nach RFC 8032 (p = 2^255 - 19, B der Basispunkt mit `y = 4/5 mod p`). Spalten „ohne …“: Ergebnis,
wenn allein dieses Glied fehlt (A = übernommen, – = `ALLOWLIST_INVALID`).

| Fall | Kodierung (`y`, Vorzeichen) | Soll | ohne `y < p` | ohne Wurzel | ohne `x = 0`/Vorzeichen | ohne Untergruppe | ohne neutral | trennt |
|---|---|---|---|---|---|---|---|---|
| Basispunkt (Kontrolle) | `4/5 mod p`, 0 | A | A | A | A | A | A | — (liegt vor) |
| zweite Kodierung des neutralen Punkts | `p + 1`, 0 | – | **A** | – | – | – | – | `y < p` |
| `x = 0` mit Vorzeichenbit | `1`, 1 | – | – | – | **A** | – | – | `x = 0`/Vorzeichen |
| neutraler Punkt | `1`, 0 | – | – | – | – | – | **A** | neutral |
| Ordnung 2 | `p - 1`, 0 | – | – | – | – | **A** | – | Untergruppe |
| Ordnung 4 (beide Punkte) | `0`, 0 und `0`, 1 | – | – | – | – | **A** | – | Untergruppe |
| Ordnung 8 (alle vier Punkte) | `y8a`, 0 und 1; `y8b`, 0 und 1 | – | – | – | – | **A** | – | Untergruppe |
| gemischte Ordnung 2L (B + Punkt der Ordnung 2) | `p - 4/5 mod p`, 1 | – | – | – | – | **A** | – | Untergruppe |
| gemischte Ordnung 4L (B + je Punkt der Ordnung 4) | zwei Punkte, Konstanten `Y_ORD4L_*` | – | – | – | – | **A** | – | Untergruppe |
| gemischte Ordnung 8L (B + je Punkt der Ordnung 8) | vier Punkte, Konstanten `Y_ORD8L_*` | – | – | – | – | **A** | – | Untergruppe |
| keine Wurzel | `2`, 0 (ebenso 7, 11, 13) | – | – | – | – | – | – | **verdeckt** durch Untergruppe |
| Dekodierung (Punkt mit 31 oder 33 Bytes, Base64 ohne SPKI, OID von X25519 oder Ed448) | — | – | – | – | – | – | – | Ed448: Verfahren `"Ed25519"` in `ApprovalKeys.publicKey`; übrige: `KeyFactory` der JDK |

`y8a` = 55188659117513257062467267217118295137698188065244968500265048394206261417927 (Wert des Code-Reviews F-1,
nachgerechnet: dekodiert mit Vorzeichen 0, `4T` nicht neutral, `8T` neutral), `y8b` =
2707385501144840649318225287225658788936804267575313519463743609750303402022. Die Gruppe der Punkte kleiner Ordnung ist
zyklisch der Ordnung 8; mit dem neutralen Punkt und dem Punkt der Ordnung 2 sind alle acht belegt, und B plus jeder der
sieben außer dem neutralen alle Punkte gemischter Ordnung zu B. Werte und Ordnungen sind außerhalb des Repos mit
Ganzzahl-Arithmetik nach RFC 8032 §5.1 gerechnet (Addition, Vielfache mit 8, 4L, 8L).

- **Wurzel:** Ohne sie entsteht ein `x`, dessen Punkt nicht auf der Kurve liegt; das Vielfache mit L ist dann nicht der
  neutrale Punkt, und die Untergruppe weist ab. Den Punkt, der trennt, gibt es an der Prüfung nicht; getrennt wird
  einen Schritt tiefer: Ein Fall am Dekodierschritt (`y = 2` ergibt kein `x`) färbt sich bei fehlender Wurzelprüfung
  rot. Die Fälle an der Übergabe bleiben dennoch, weil sie `ALLOWLIST_INVALID` an
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) binden.
- **Gleichheit über den Wert** (`AGENTS.md` §3.9): `y = p + 1` ist der Gegenfall einer unzulässigen zweiten Kodierung,
  abgewiesen vor dem Vergleich der Schlüssel.

**Fälle je Zeile der Matrix** (`TenantAllowlistTest`, je Fall `ALLOWLIST_INVALID`, unveränderter Stand, Ereignis
`REJECTED`, Aktivierung weiter möglich):

| Zeile | Fall |
|---|---|
| Basispunkt | `Ed25519-Punkte dekodieren auf beiden Wegen der Wurzel und mit beiden Vorzeichen` (B, 3B, 5B, 10B übernommen) |
| `y = p + 1` | `ein Ed25519-y ab p ist eine zweite Kodierung und macht die Liste ungueltig` (dazu `y = p`) |
| `x = 0` mit Vorzeichenbit | `ein Ed25519-Punkt mit x gleich 0 und gesetztem Vorzeichenbit macht die Liste ungueltig` |
| neutraler Punkt | `der neutrale Ed25519-Punkt macht die Liste ungueltig` |
| Ordnung 2 | `ein Ed25519-Punkt der Ordnung 2 macht die Liste ungueltig` |
| Ordnung 4 | `ein Ed25519-Punkt der Ordnung 4 macht die Liste ungueltig` (`ord4-0`, `ord4-1`) |
| Ordnung 8 | `ein Ed25519-Punkt der Ordnung 8 macht die Liste ungueltig` (`ord8-0` bis `ord8-3`) |
| gemischte Ordnung 2L, 4L, 8L | `ein Ed25519-Punkt gemischter Ordnung macht die Liste ungueltig` (`ord2L`, `ord4L-0`, `ord4L-1`, `ord8L-0` bis `ord8L-3`) |
| keine Wurzel | `zu einem Ed25519-y ohne Wurzel gibt es kein x, und die Liste ist ungueltig` — `recoverX` gibt für `y` = 2, 7, 11, 13 mit beiden Vorzeichenbits `null` und zum Basispunkt dessen `x`; die Liste mit diesen `y` ist ungültig |
| Dekodierung (SPKI, Länge, OID) | `ein Ed25519-Schluessel mit falscher Punktlaenge, ohne SPKI oder mit fremder OID macht die Liste ungueltig` (`laenge-31`, `laenge-33`, `ohne-spki`, `oid-x25519`, `oid-ed448`) |

Jeder Punkt bzw. Schlüssel einer Zeile ist eine eigene Zusicherung in einem `assertAll` und nennt im Bruch seinen Namen;
ein Bruch an einem Punkt verdeckt die übrigen nicht.

**Mutationsproben (2026-12-11, Wegwerfkopie auf `4f4cec36a`, je Probe `make test`, rot auf JDK 21 und 25).** Nach
`AGENTS.md` §6: Vorgänger auf `main` ist `5ca89f22a`; bis zum belegten Stand ändern sich `Ed25519PublicPoint.kt`,
`TenantAllowlistTest.kt`, `spec/specification.md` und dieser Plan. Je Glied
eine Mutation in `Ed25519PublicPoint`; rot wurde genau der Fall der Zeile, die das Glied trennt, kein anderer:

| Glied | Mutation | roter Fall |
|---|---|---|
| `y < p` | `y >= FIELD` gestrichen | `y` ab p |
| `x = 0`/Vorzeichen | `(x.signum() == 0 && odd)` gestrichen | `x = 0` mit Vorzeichenbit |
| neutral | `point != IDENTITY` gestrichen | neutraler Punkt |
| Untergruppe | `multiplyByGroupOrder(point) == IDENTITY` gestrichen | Ordnung 2, Ordnung 4, gemischte Ordnung |
| Wurzel | `square(x) != xSquared` in `recoverX` gestrichen | keine Wurzel, am Dekodierschritt (`y = 2` ergab ein `x`) |

Gegenprobe zur Zelle „verdeckt“: Wurzel gestrichen und die Zusicherungen am Dekodierschritt entfernt, `make test` mit
Exit 0 — an der Übergabe weist die Untergruppe `y` = 2, 7, 11, 13 ab. Äquivalent bleibt `y.signum() < 0` (die JDK
dekodiert `y` vorzeichenlos, slice-329 §3).

**Nachproben zu den Punkten kleiner und gemischter Ordnung (2026-12-11, Wegwerfkopie aus `git archive` des Zweigstands
`23fdd090e`, `make test`, Exit 2, rot auf JDK 21 und 25, je Punkt aus dem Bericht gelesen).** Nach `AGENTS.md` §6:
Vorgänger auf `main` ist `012351320`; bis zum belegten Stand ändern sich `Ed25519PublicPoint.kt`,
`TenantAllowlistTest.kt`, `spec/specification.md`, dieser Plan, der Review-Bericht unter `docs/reviews/` und die
Stempel von `blf-catalog` und `referenzanwendung`.

| Mutation | rote Punkte | grün geblieben, wie gerechnet |
|---|---|---|
| Untergruppe gestrichen | alle: `ord2L`, `ord4-0`, `ord4-1`, `ord4L-0`, `ord4L-1`, `ord8-0` bis `ord8-3`, `ord8L-0` bis `ord8L-3`, dazu Ordnung 2 | — |
| `GROUP_ORDER` mal 4 in `multiplyByGroupOrder` | `ord2L`, `ord4-0`, `ord4-1`, `ord4L-0`, `ord4L-1`, Ordnung 2 | `ord8-*`, `ord8L-*`: ihre Ordnung teilt 4L nicht |

Ein Glied, das allein die neuen Punkte trennen, gibt es nicht; die Punkte belegen die Soll-Menge von `SPEC-336` Nr. 1
(„ein Punkt kleiner oder gemischter Ordnung wird abgewiesen“), nicht die Trennung.

**Dekodierung (Verifikation, Probe G4, Wegwerfkopie aus `git archive adc7e37bc`, `make test`, Exit 2, rot auf JDK 21
und 25).** Das Glied hat einen Träger im Repo: die Wahl des Verfahrens in `ApprovalKeys.publicKey`. Ersetzt `"EdDSA"`
den Wert `"Ed25519"` in `KeyFactory.getInstance`, dekodiert der Schlüssel `oid-ed448` (SPKI mit der OID von Ed448, die
Punkt-Bytes die von B mit Nullen auf 57 Bytes) zu einem Punkt mit `y` von B, `isValid` nimmt ihn an, und allein
`k-oid-ed448` wird rot; die übrigen 161 Fälle von `:blf-catalog:test` bleiben grün. Die vier übrigen Schlüssel des
Falls (`laenge-31`, `laenge-33`, `ohne-spki`, `oid-x25519`) weist allein `KeyFactory` der JDK ab, mit jedem der beiden
Verfahrensnamen; zu ihnen gibt es keine Stelle im Code des Repos, deren Mutation sie annähme. Sie binden die Abweisung
an `ALLOWLIST_INVALID`, eine Mutation trennen sie nicht.

**Beleg der Durchstiche:** `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` liefen auf
`30a3f0a09` mit Exit 0 (753 s, 85 s, 56 s; 434, 13 und 1 Fall, keiner rot oder übersprungen). Bis zum Endstand ändern
sich nach `git diff --name-only 30a3f0a09 HEAD` allein `TenantAllowlistTest.kt` (Testquelle von `blf-catalog`), dieser
Plan, der Review-Bericht unter `docs/reviews/`, die mit `main` zusammengeführten Plan-Dokumente (`roadmap.md`,
`wave-012-teststufen.md`, slice-382 bis slice-390) und die Stempel `test-blf-catalog-jdk21`, `-jdk21.abdeckung`,
`-jdk25` und `test-referenzanwendung-jdk21`, `-jdk21.abdeckung`, `-jdk25`. Keine davon lesen die Durchstiche.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Slice, der `blf-catalog` ändert, liegt in `in-progress/`; aus
`wave-011-testabdeckung` hält kein Slice `in-progress/`, der die Untergrenze von `blf-catalog` anhebt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung berührt außer Ed25519 auch die Prüfung von
  P-256 oder die Freigabe beim Laden; dann trennt der Planner die Teile.
- `in-progress` → `open` (blockiert): Die Entscheidung braucht eine Änderung des Lastenhefts; dann wartet der Slice auf
  den Change Request.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Entfällt die Prüfung, sinkt die Abdeckung von `blf-catalog`; die Untergrenze 90 liegt 13 Zeilen unter dem Ist
  (Nachschau von slice-329, F-9). — **Ausgang:** entfallen: Die Entscheidung des Architects behält die Prüfung;
  `blf-catalog` steht in `make coverage-check` bei 90,9 % über der Untergrenze 90 (Verifikation G1, A-3).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Die Matrix je Glied aus dem Wortlaut von `SPEC-336` Nr. 1, vor dem Code gerechnet, gab
  jedem Glied seinen trennenden Punkt; die Mutationsproben färbten je Glied genau den Fall seiner Zeile rot. Die
  Berichtigung zu slice-329 §3 kam aus der Matrix: `y = p + 1` trennt `y < p`, das slice-329 für verdeckt hielt; das
  Code-Review bestätigte es mit eigener Probe (F-4). Der Gegenfall nach `AGENTS.md` §3.9 stand schon im Plan.
- **Was ging anders als geplant:** Die Soll-Menge der Punkte kleiner und gemischter Ordnung war zuerst nur zum Teil
  belegt (F-1), die Fall-Tabelle nannte Schlüssel der Dekodierung, die kein Fall führte (F-2), und §3 erklärte die
  Dekodierung für nicht mutierbar, obwohl die Wahl des Verfahrens in `ApprovalKeys.publicKey` Code des Repos ist
  (V-1). F-1 und F-2 sind mit neuen Fällen geschlossen, V-1 in §3 berichtigt (Auflage A-1).
- **Doku-Update:** `docs/user/autorisierung-einrichten.md` nennt nach V-2 (Auflage A-2), dass ein Ed25519-Schlüssel nur
  mit einem nach RFC 8032 gültigen Punkt angenommen wird, wie ihn jede übliche Schlüsselerzeugung liefert, und dass
  Punkte kleiner oder gemischter Ordnung und der neutrale Punkt abgewiesen werden. Das Verhalten ist unverändert.
- **V-3 (`SEC-36` zu THR-006):** ohne Aktion. `SEC-36` ist ein Szenario der Läufe `embedded` und `distributed` gegen
  die echten Adapter (`SPEC-053`); die Prüfung des Punkts ist reine Rechnung in `blf-catalog` ohne Adapter, ihre
  Zusage steht in `SPEC-336` Nr. 1 und ihre Fälle in `TenantAllowlistTest`. Die Punkte in `SEC-36` aufzunehmen,
  verlangte sie in beiden Kompositionsläufen; das präzisiert nicht, es weitet den Lauf. Die ungültige Form vertritt in
  `SEC-36` weiter der `publicKey` ohne Auffüllzeichen und mit Restbits.
- **Review:** [Code](../../../reviews/2026-12-11-slice-357-code.md); drei LOW (F-1 bis F-3) geschlossen, F-4 (INFO)
  ohne Aktion.
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-357-verifikation.md); DoD erfüllt bis auf die
  Closure-Pflichten, Auflagen A-1 bis A-4.
- **Belege mit Commit:** Der Merge nach `main` geschieht ohne Rebase; die Hashes in §3 (`4f4cec36a`, `23fdd090e`,
  `30a3f0a09`) und `adc7e37bc` lösen danach auf (Auflage A-4). Auf `adc7e37bc` lief `make gates` mit Exit 0
  (Verifikation G1). Nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
  liefen auf `30a3f0a09` `make durchstich` (434 Fälle, 753 s), `make durchstich-keycloak` (13 Fälle, 85 s) und
  `make durchstich-ganzer-weg` (1 Fall, 56 s), je Exit 0 ohne roten oder übersprungenen Fall. Nach
  `git diff --name-only 30a3f0a09 HEAD` ändern sich bis zum Closure-Stand allein: `TenantAllowlistTest.kt`
  (Testquelle von `blf-catalog`), dieser Plan, Code-Review und Verifikation unter `docs/reviews/`, die mit `main`
  zusammengeführten Plan-Dokumente (`roadmap.md`, `wave-012-teststufen.md`, slice-382 bis slice-390), das
  Beobachtungs-Register, `docs/user/autorisierung-einrichten.md` und Stempel unter `stempel/`. Keine davon lesen die
  Durchstiche; die Nutzer-Doku ist Markdown.
- **Notizen mit Ausgang:**
  - F-1, F-2: behoben mit neuen Fällen (`5136a8de6`, `23fdd090e`), je Punkt rot unter Mutation (Verifikation G3).
  - F-3: behoben in der Form von `AGENTS.md` §6; der Merge ohne Rebase hält die Hashes.
  - F-4: ohne Aktion (INFO); bestätigt die Berichtigung zu slice-329 §3.
  - V-1: behoben, §3 nennt die Mutation aus G4 und grenzt die vier Schlüssel ab, die allein die JDK abweist.
  - V-2: behoben, Nutzer-Doku nachgezogen.
  - V-3: ohne Aktion, Grund oben.
- **Steering-Loop-Eintrag (geschärfte Regel, noch nicht verkörpert):** Ein Urteil, eine Mutation sei äquivalent,
  verdeckt oder unmöglich, braucht eine Probe mit der Randform der Eingabe, keine Annahme darüber, was eine Bibliothek
  normalisiert oder abweist; ein Glied, das eine Bibliothek prüft, wird an seiner Wahl im Code mutiert. Zweimal falsch
  in dieser Kette: `y >= p` „verdeckt“ in slice-329 (F-4) und „Dekodierung ohne Mutation“ in diesem Plan (V-1). Die
  Lehre ergänzt den geplanten zweiten Zielort von `BEO-ALL/tragende-stelle-ohne-fall` in seiner
  [state.md](../observations/BEO-ALL/tragende-stelle-ohne-fall/state.md), den die Closure von `wave-004-kern`
  schreibt, und zählt als neue Beobachtung. Verkörpert ist mit diesem Slice nichts.
  Finding-Klassen aus Review und Verifikation (Auflage A-4): Soll-Menge der Festlegung nur teilweise mit Fall belegt
  (F-1) · Plan behauptet Fall, den der Test nicht hat (F-2) · Commit löst auf main nicht auf (F-3) ·
  Äquivalenz-Urteil ohne Randform der Kodierung (F-4) · Mutation eines Glieds für unmöglich erklärt, das einen Träger
  im Repo hat (V-1) · DoD-Punkt ohne Aussage (V-2) · Testzeile des Registers hinter der geschärften Zusage (V-3).
- **Beobachtungs-Register:** neu `BEO-ALL/mutationsurteil-auf-annahme-ueber-die-bibliothek` (F-4, V-1;
  [Beleg](../observations/BEO-ALL/mutationsurteil-auf-annahme-ueber-die-bibliothek/evidence/slice-357.md); 1×) ·
  `BEO-ALL/abschliessende-liste-unvollstaendig` (F-1;
  [Beleg](../observations/BEO-ALL/abschliessende-liste-unvollstaendig/evidence/slice-357.md); verkörpert) ·
  `BEO-ALL/plan-tabelle-neben-dem-code` (F-2;
  [Beleg](../observations/BEO-ALL/plan-tabelle-neben-dem-code/evidence/slice-357.md); verkörpert) ·
  `BEO-ALL/review-zitiert-stand-vor-dem-rebase` (F-3;
  [Beleg](../observations/BEO-ALL/review-zitiert-stand-vor-dem-rebase/evidence/slice-357.md); verkörpert) ·
  `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (V-2;
  [Beleg](../observations/BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht/evidence/slice-357.md); verkörpert).
  Geprüft und ohne Beleg: `BEO-ALL/tragende-stelle-ohne-fall` — jedes Glied hat einen roten Fall, die Wurzel ist an der
  Übergabe verdeckt und am Dekodierschritt getrennt; fortgeschrieben ist allein der geplante zweite Zielort (oben).
  `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` — die Regel `AGENTS.md` §3.9 trug: Der Gegenfall `y = p + 1`
  stand im Plan, bevor ein Review danach fragte, und der Code vergleicht über den Wert.
  `BEO-ALL/aequivalenz-am-gegenstand-nicht-am-aufrufer` passt nicht auf F-4: Dort trägt der Aufrufer die Form, hier
  fehlte die Probe der Randform. Ohne Register-Eintrag: V-3, weil die Zeile `SEC-36` mit Grund schmaler bleibt als
  die Fälle (oben).
  Lese-Schritt: Kein Eintrag erreicht mit diesem Slice neu 3×; die Klassen über der Schwelle sind schon verkörpert.
- **Folge-Slices:** keine.
- **Risiken aus §6:** eines, entfallen, siehe §6.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt die Spezifikation und
`blf-catalog`.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/tragende-stelle-ohne-fall` (verkörpert) — jedes Glied einzeln mutieren;
`BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (verkörpert, `AGENTS.md` §3.9) — ein Punkt in zweiter Kodierung.

Alle berührten Sub-Areas GF.
