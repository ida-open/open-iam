# Slice slice-329: Abdeckungslücken in Katalog, Modell und IAM-Ports schließen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) ·
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ·
[ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md).

**Berührte Spec-Stellen:** `SPEC-027`, `SPEC-041`, `SPEC-336` (Regelpaket, Freigabe, Freigeberschlüssel) ·
[LH-FA-14.a](../../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle) ·
[LH-FA-36.a](../../../../spec/specification.md#lh-fa-36a--mandantenkontext-und-isolation) · `SPEC-460` (Ausdrücke) ·
`SPEC-123` (Audit-Ereignis) · `SPEC-358` (Port der führenden Quelle) · `SPEC-338` (Verantwortliche) · `SPEC-539`
(Untergrenzen).

**Verantwortlich:** Claude (Zweig `slice-329`).

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Regelpaket-Katalog, Mandanten-Allowlist und Freigeberschlüssel in `blf-catalog`, Zahlausdrücke und
Audit-Ergänzungen in `blf-model` und die Typen der IAM-Ports in `open-iam-api` und `open-iam-domain` sind mit Unit-Tests
zu ihren Zusagen belegt. Der Slice hat die kleinsten Abstände der Welle und erprobt zuerst den Ablauf aus Fällen,
Mutationsproben je Teil einer Bedingung und Anheben der Untergrenzen.

**Ist und Ziel:** `blf-catalog` 77,6 % (1048 von 1350 Zeilen, Untergrenze 75); `blf-model` 78,3 % (1091 von 1394 Zeilen,
Untergrenze 75); `open-iam-api` 71,7 % (603 von 841 Zeilen, Untergrenze 70); `open-iam-domain` 73,7 % (28 von 38 Zeilen,
Untergrenze 70) im Bericht von `make coverage-check` auf `main` am 2026-12-10; ungedeckt im Gegenstand rund 800 Zeilen.
Ziel: `blf-catalog` erreicht mit diesem Slice mindestens 80 % der Zeilen aus `make test`; `blf-model` erreicht mit
diesem Slice mindestens 80 % der Zeilen aus `make test`; `open-iam-api` erreicht mit diesem Slice mindestens 80 % der
Zeilen aus `make test`; `open-iam-domain` erreicht mit diesem Slice mindestens 80 % der Zeilen aus `make test`. Gemessen
wird allein `make test`; die Durchstiche zählen nicht
([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) aus
[slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Durchstich-Tests als Ersatz — die Fälle liegen im Quellsatz `test` und laufen unter `make test`; das Ziel misst
  allein sie. Was bisher nur ein Durchstich erreicht, bekommt einen Unit-Test. `make durchstich-abdeckung` zeigt diese
  Zeilen als Diagnose, sein Ergebnis zählt nicht.
- Kein Produktionscode außer zwingend nötigen Testnähten — §3 nennt jede Naht mit Grund vor dem Code; eine Naht über
  Sichtbarkeit oder Konstruktor hinaus ist eine Plan-Änderung und geht zurück zur Zerlegung.
- Kein Fall allein für die Prozentzahl — jeder Fall prüft eine Zusage aus den Kriterien der Anforderungen im Bezug oder
  der Spezifikationsstelle, die sie verfeinert; eine ausgeführte Zeile ohne Zusicherung zählt im Gate, belegt aber
  nichts ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), Konsequenz
  „Zeilenabdeckung misst Ausführung“).
- Kein Fall, der ein Verhalten gegen die Spezifikation festschreibt — zeigt ein Fall eine Abweichung, bekommt sie einen
  Träger mit Kennung (Folge-Slice in `open/`), und der Fall prüft die Zusage, nicht das Ist.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Katalog: `RulePackageCatalog`, `TenantAllowlist`, `AllowlistRecords`, `ApprovalKeys` und `Ed25519PublicPoint`
      haben Fälle zu Happy, Boundary und Negative aus
      [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) und
      [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), darunter eine
      abgewiesene Unterschrift und ein fremder Mandant.
- [x] Modell: Zahlausdrücke (`NumericExpressions`) und die Audit-Ergänzungen (`Audit*Supplement`, `AuditJson`) haben
      Fälle zu `SPEC-460` und `SPEC-123`; die Fälle liegen in `blf-model-tests`.
- [x] IAM-Ports: `SourcePort` mit seinen Sichten und die kleineren Typen in `open-iam-api` sowie `RoleOwnerPrincipal` in
      `open-iam-domain` haben Fälle zu
      [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) und
      [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog).
- [x] Untergrenze: Die Zeilen von `blf-catalog`, `blf-model`, `open-iam-api` und `open-iam-domain` in
      `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` sind nach der Sperrklinke
      ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7: größtes Vielfaches
      von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit Zeile in der Historie der
      Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere Untergrenze. `blf-catalog`,
      `blf-model`, `open-iam-api` und `open-iam-domain` liegen bei mindestens 80 % und Untergrenze 80, oder §7 nennt die
      Spec-Lücke mit Träger, die es verhindert.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Mutationsproben: Für jede tragende Bedingung im Gegenstand ist jeder Teil einzeln mutiert — jedes Glied einer Und-
      oder Oder-Verknüpfung, jeder Vergleich, jede Grenze um eins — und mit einem roten Fall beobachtet, in einem
      eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6); die Tabelle aus Stelle, Mutation und rotem Fall steht
      in §3. Ein Teil, dessen Mutation grün bleibt, bekommt einen Fall oder ist in §7 als Spec-Lücke benannt (Lehre aus
      slice-300).
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur `blf/core/blf-catalog/src/test/`,
      `blf/testing/blf-model-tests/src/test/`, `iam/ports/open-iam-api/src/test/`,
      `iam/domain/open-iam-domain/src/test/`, `spec/specification.md` (`SPEC-539`, Historie),
      `tools/repo/coverage/untergrenzen.txt` und `stempel/`, dazu allein die Testnähte aus §3.
- [x] `make gates` grün. Die Closure fährt die drei Durchstiche nach
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), parallel zum Review.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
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
| `blf/core/blf-catalog/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `blf/testing/blf-model-tests/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `iam/ports/open-iam-api/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `iam/domain/open-iam-domain/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

- Gegenstand, nach ungedeckten Zeilen je Klasse beim Neuschnitt (Messdateien unter `stempel/`, ausgewertet mit JaCoCo je
  Klasse): `RulePackageCatalog` (113), `TenantAllowlist` (82), `Ed25519PublicPoint` (31), `AllowlistRecords` (28),
  `ApprovalKeys` (26); `NumericExpressions` (58), `Audit*Supplement` (134), `AuditJson` (34), `RulePackageReader` (45);
  in `open-iam-api` die Sichten der Quelle und kleinere Typen (zusammen 238), `RoleOwnerPrincipal` (10). Die Liste ist
  der Ausgang, nicht die Grenze: §1 hält die Abgrenzung, die Zahlen misst der Lauf beim Start neu.
- Vor dem ersten Fall zeigt `make durchstich-abdeckung` je Modul, wie viele Zeilen die Durchstiche über `make test`
  hinaus erreichen; welche es sind, zeigt er nicht. Der Lauf ist Diagnose, kein Beleg und keine Bedingung der Closure.
- Erwartungen kommen aus den Kriterien der Anforderungen im Bezug und aus den genannten Spec-Stellen, nicht aus der
  Ausgabe des Ist-Codes. Ein Fall, der nur mit dem Ist grün wird, ist ein Befund, kein Fall.
- Fehlt die Zusage für eine ungedeckte Zeile in der Spezifikation, bekommt sie keinen Fall; §7 nennt die Stelle als
  Spec-Lücke mit Träger. Ein Modul, das so unter dem Ziel bleibt, bleibt dort, bis der Träger entschieden ist.
- Testnähte: Keine erwartet. `blf-model` hat keine eigenen Tests, seine Fälle liegen in `blf-model-tests`
  (`make architecture-check`); das ist der vorhandene Ort, keine Naht.
- Mutationsproben (Tabelle im Lauf, je tragender Bedingung jeder Teil): Unterschriftsprüfung der Freigabe immer wahr;
  Allowlist ignoriert den Mandanten; Rundung eines Zahlausdrucks vertauscht; in jeder Prüfung mit mehreren Gliedern
  jedes Glied einzeln.

**Plan des Implementers (2026-12-11, vor dem ersten Fall).**

Neu gemessen mit `make test` auf dem Startstand `8e263ac7f` (Messdateien je Klasse mit JaCoCo ausgewertet):
`blf-catalog` 1048 von 1350, `blf-model` 1091 von 1394, `open-iam-api` 608 von 846, `open-iam-domain` 28 von 38. Für
80 % fehlen 32, 25, 69 und 3 Zeilen. Ungedeckt sind im Gegenstand vor allem `TenantAllowlist` mit `AllowlistRecords`,
`ApprovalKeys` und `Ed25519PublicPoint` (zusammen 166), der Konstruktor von `RulePackageCatalog` mit der übernommenen
Allowlist, `NumericExpressions` (58), die Leser der Audit-Ergänzungen und von `policyChange` (rund 170), die Sichten
und Mengen von `SourcePort` (rund 90) und `RoleOwnerPrincipal` (10).

| Testdatei (neu oder geändert) | Ort | Fälle und Zusage |
|---|---|---|
| TenantAllowlistTest (neu) | `blf/core/blf-catalog/src/test/` | Übernahme nach `SPEC-336` Nr. 1 bis 5 und Prüfung der Liste: erste Version 1 mit `ALLOWLIST_CHANGE`, `changedBy` und `addedKeyIds`; gleiche Liste in anderer Reihenfolge ohne Wirkung; leere Liste vor der ersten Übernahme Version 0; geänderter Principal und entfernter Schlüssel; Actor `system/allowlist` ohne `changedBy`; ungültige Listen (doppelte `keyId`, ein Schlüssel mit zwei Principals auch unter zweiter Kodierung, nicht kanonisches Base64, Kurve und Algorithmus, Punkt außerhalb der Gruppe) mit `ALLOWLIST_INVALID`, `REJECTED` und unverändertem Stand; Mandant gesperrt, gelöscht und unbekannt; nicht initialisiert; fremder Mandant sieht den Stand nicht; `CONFLICT` bis zur Grenze und darüber, mit gesperrter Aktivierung nach Nr. 5 |
| UebernommeneAllowlistTest (neu) | `blf/core/blf-catalog/src/test/` | Katalog mit übernommenem Stand (`SPEC-336` Nr. 4 und 5, `SPEC-041` d) und e)): Aktivierung gegen den übernommenen Stand; abgewiesene Unterschrift nach Entfernen des Schlüssels; die Liste eines fremden Mandanten trägt keine Unterschrift; nach gescheiterter Übernahme `RULE_PACKAGE_NOT_APPROVED`, bis eine gelingt; Laden prüft gegen die Schlüsselhistorie |
| CatalogFixture (geändert) | `blf/core/blf-catalog/src/test/` | `MemoryRecords.find` ordnet bei `descending` absteigend nach Schlüssel, wie der Port es zusagt; die bestehenden Abfragen ohne `descending` bleiben unverändert |
| NumericExpressionsTest (neu) | `blf/testing/blf-model-tests/src/test/` | `SPEC-460` Nr. 4, 6, 7 und 10: Literale, Ergebnistypen und Abweisungen der Signaturen, Rundung von `div` und `round` bei der Hälfte, `floor` und `ceil`, Vergleich nach Zahlenwert, Grenzen 64 Bit und 38 Stellen, Division durch null, `toNumber`, `min` und `max` einer leeren Sammlung |
| AuditStoredGroupsTest (neu; im Lauf statt Änderungen an AuditSupplementTest und AuditJsonTest, die ihre Gruppen unverändert behalten) | `blf/testing/blf-model-tests/src/test/` | `SPEC-123` Manipulationserkennung a) (2) bis (4): gespeicherte Ergänzungen lesen zurück, was sie schrieben, je Gruppe (`allowlistChange`, `ruleApproval`, `tenantChange`, `chainMaintenance`, `confirmation` mit `decisionId` in der Mandantenzeile; `policyChange`, `ruleApproval`, `archiveChange`, `messagingChange` und `rejectionSummary` in der Installationszeile); ein unbekannter, umbenannter oder fehlender Schlüssel, ein JSON-`null` und eine nicht kanonische UUID sind unlesbar |
| SourcePortTypesTest (neu) | `iam/ports/open-iam-api/src/test/` | `SPEC-359` Nr. 1, 6 und 10 a) b), `SPEC-360` Nr. 4 und 6 a), `SPEC-356` Nr. 1, `SPEC-362` Nr. 1 und 4 d): geschlossene Mengen gleich der Spezifikation, 22 paarweise verschiedene Namen von `counts`, Felder der Sichten ohne `tenantId` und die anderen ausgenommenen Felder |
| RoleOwnerPrincipalTest (neu) | `iam/domain/open-iam-domain/src/test/` | `SPEC-308` Nr. 1 b): allein das kanonische JSON-Array `[issuer, principalId]` wird gelesen; aus jeder anderen Form wird kein Principal, `null` und ein Wurf gelten beide |

**Nach dem Code-Review (Befunde F-1 bis F-7).** Neue Fälle: zweite Kodierung eines P-256-Punkts mit `x + p` und
`y + p`, Punkt und Negatives als zwei Schlüssel, feste Ed25519-Punkte B, 3B, 5B, 10B, Compare-and-Set gegen eine
schon geschriebene nächste Version (die Testhilfe `MemoryRecords` führt dafür `staleReads`), `revokedAt` im
gespeicherten Stand, gespeicherter Freigabenachweis mit anderer `keyId` oder anderem Principal; `toNumber`, `div` und
`max` einer Sammlung mit mehr als 38 Stellen; verschachteltes `null`, falsche Wertform, fehlendes Pflichtfeld und
leere optionale Liste im Audit. Die Mengen in SourcePortTypesTest stehen als Mengen; die KDoc von
RoleOwnerPrincipalTest und der Fall `eq` über zwei `TEXT` (`SPEC-460` Nr. 6 und 8) sagen nur, was die Stelle trägt.

**Nach der Verifikation (Befunde V-1 bis V-3).** Neue Fälle mit zwei Mandanten
([LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), `SPEC-336` Nr. 1, 4
und 5): Die gescheiterte Übernahme sperrt allein ihren Mandanten, die gelungene eines anderen hebt die Sperre nicht
auf; der Zustand eines fremden Mandanten hält die Übernahme nicht auf; Historie und Audit-Ereignis gehören dem
Mandanten der Übernahme; im Katalog nimmt ein zweiter Mandant gegen seinen eigenen Stand entgegen, aktiviert und lädt,
während der erste gesperrt bleibt. RoleOwnerPrincipalTest prüft für jede andere Form allein, dass kein Principal
entsteht; `null` und ein Wurf gelten beide.

**Mutationsproben (2026-12-11, Wegwerfkopie auf `9e82f5738`, Nachproben auf `cf71b3df4`, Mandanten-Scope und
RoleOwnerPrincipal auf `23ea1f39e`; je Probe der Test-Task des Moduls mit den neuen Testklassen).** Jede Bedingung der
Klassen, die die Fälle neu decken, ist Teil für Teil mutiert. Eine Zeile nennt die Stelle, die Mutation und den roten
Fall; mit **neu** markierte Zeilen kamen nach dem Code-Review dazu, mit **Mandant** markierte nach der Verifikation.
Grün gebliebene stehen darunter mit Begründung.

| Stelle | Mutation | roter Fall |
|---|---|---|
| `TenantAllowlist.apply` | Initialisierung nicht geprüft; Gültigkeit ignoriert; Freigabe der Aktivierung nach Erfolg entfernt | NOT_INITIALIZED; jede ungültige Liste; CONFLICT bis zur Grenze und gesperrte Aktivierung im Katalog |
| `TenantAllowlist.adopt` | CONFLICT-Bedingung `false`; `>=` statt `>` an `TRANSACTION_MAX_ATTEMPTS`; Sperre auch bei ungültiger Liste; Sperre entfernt; **neu:** Zähler ab 0 | Schreibfehler ohne Wiederholung; fünf CONFLICT; Lesart der ungültigen Liste; gesperrte Aktivierung |
| `requireActive` | je Zustand einzeln herausgenommen (`null`, `DELETED`, `SUSPENDED`, `DELETION_PENDING`); Code vertauscht | nicht aktiver Mandant |
| `apply` (Fehlerart) | `UNAVAILABLE` als `CONFLICT`; **neu:** `CONFLICT` nicht durchgereicht, sondern als `UNAVAILABLE` gefasst | Schreibfehler ohne Wiederholung; schon geschriebene nächste Version |
| `applyToActiveTenant` | gleiche Liste nicht erkannt; ohne Ordnung nach `keyId`; Version +2; Erfassung der ungültigen Liste entfernt; **neu:** `insertIfAbsent` falsch als `UNAVAILABLE`, Ergebnis von `insertIfAbsent` übergangen | leere Übergabe; andere Reihenfolge; erste Übernahme; ungültige Listen; **neu:** schon geschriebene nächste Version |
| **neu:** `current`, `historical` | aufsteigend statt absteigend; ohne `limit = 1`; Schlüssel `version + 1` | Folgeversion mit Historie; CONFLICT-Fälle |
| `changes` und Erfassung | `added`, `removed`, `changed` je leer; Actor statt `changedBy` Systemactor; `reasonCode`, `outcome`, `objectRef.version` | erste Übernahme; Folgeversion mit Historie; ungültige Listen |
| **neu:** `AllowlistRecords` | Principal, `revokedAt` bzw. `validUntil` nicht gespeichert | Folgeversion mit Historie und gleicher Liste danach |
| `ApprovalKeys` | doppelte `keyId`; ein Schlüssel mit zwei Principals; SPKI-Vergleich; Ed25519- und P-256-Punktprüfung; `x >= p`; Kurvengleichung; Parameter P-256; kanonisches Base64 | je der Fall gleichen Namens |
| **neu:** `ApprovalKeys` | `y >= p`; Glied `curve.a * x` bzw. `curve.b` der Kurvengleichung; ohne Fangen von `GeneralSecurityException` bzw. `IllegalArgumentException`; `value` bei Ed25519 allein `y`, bei P-256 allein `x` | zweite Kodierung; Punkte auf der Kurve; Algorithmus und Kurve; Base64; Punkt und Negatives |
| `Ed25519PublicPoint` | `x = 0` bei ungeradem Vorzeichen; `y >= p` zusammen mit der Gruppenordnung; Quadratwurzel zusammen mit der Gruppenordnung; **neu:** Schritt mit der Wurzel aus -1 entfernt; Punktaddition ohne `d` | nicht dekodierbarer Ed25519-Punkt; **neu:** feste Punkte B, 3B, 5B, 10B |
| `PackageApprovals` | `canActivate` übergangen; Laden gegen die heutige statt die Version der Entgegennahme; Aktivierung gegen Version 1; **neu:** ohne übernommenen Stand; Laden ohne Vergleich von Principal bzw. `keyId` | die Katalog-Fälle mit übernommener Liste; **neu:** gespeicherter Nachweis mit anderer `keyId` oder anderem Principal |
| `NumericExpressions` | Literal-Formen, 64 Bit, `toNumber`-Typ und -Form, `min`/`max`-Signatur und -Typ, `div`-Typ, `round`-Typ und Bereich 0 bis 18, `isNumber` je Typ, `abs`/`floor`/`ceil`-Typ, Vergleich nach Wert, `lt`/`le`/`gt`/`ge`, `min`/`max` je Sammlung, Rundungsarten, Skala 18, `longValueExact`, 38 Stellen je Wert und Liste, `add`/`sub`/`mul` | je der Fall gleichen Namens |
| **neu:** `NumericExpressions` | `toNumber`, `represent` und `min`/`max` einer Sammlung ohne Stellenprüfung; Stellenprüfung eines `DECIMAL` `true`; andere Wertform `false`; `ArithmeticException` nicht gefangen; Rückfall von `equal` `false` bzw. `true` | jedes `DECIMAL`-Ergebnis hält 38 Stellen; 38 Stellen; Grundrechenarten; Vergleich |
| Audit-Lesen und -Schreiben | unbekannter Schlüssel; UUID-Form; JSON-`null`; Speicherzeit abgeschnitten; je Gruppe ein vertauschtes oder fehlendes Feld (`allowlistChange`, `ruleApproval`, `archiveChange`, `rejectionSummary`, `gap`, Aufbewahrungsbereich, `confirmation`, `tenantChange`, `headAuditId`, `policyChange`, `reasonCode`, `decisionId`) | Rücklesen je Zeile; Unlesbarkeit |
| **neu:** Audit-Felder | fehlender Wert als `""` geschrieben; leere optionale Liste im Inhalt behalten; `null` als fehlend gelesen; Objekt- bzw. Listenprüfung als Umwandlung; `null`-Element übergangen; fehlendes Pflichtfeld ohne Prüfung | Rücklesen; leere optionale Liste; verschachteltes `null` und falsche Wertform |
| **Mandant:** `TenantAllowlist` | `canActivate` sperrt jeden Mandanten, sobald einer gesperrt ist; Erfolg hebt die Sperre aller Mandanten auf; Sperre, Aufheben und Abfrage je fest auf den ersten Mandanten; `current`, `historical`, Mandantenzustand, Schreiben, Audit-`tenantId` und `objectRef.id` je fest auf den ersten Mandanten | Sperre allein im Mandanten der Übernahme; Stand eines fremden Mandanten; Zustand eines fremden Mandanten; Sperre und Stand der Schlüssel je Mandant |
| **Mandant:** `PackageApprovals`, `RulePackageCatalog` | Bereitschaft zur Aktivierung, Stand bei Entgegennahme und Aktivierung, Historie beim Laden, Stand ohne Allowlist und Bindung bei Entgegennahme und Laden je fest auf den ersten Mandanten; Bereitschaft im Katalog fest auf den ersten Mandanten | Sperre und Stand der Schlüssel je Mandant |
| `RoleOwnerPrincipal` | Länge; Elementtyp je Position; Surrogat je Position; kanonischer Vergleich; **Mandant:** kanonisches Array ohne Principal | je der Fall gleichen Namens |
| `SourcePort`-Typen | `tenantId` an `SourceView`; `causes` an `SourceRunView`; `mac` an `SourceBlockView`; `old`/`new` vertauscht; je Menge ein Wert mehr; Grund `CONFLICT` als `MISSING` | Sicht- und Mengenfälle; 22 verschiedene Namen |

Grün geblieben, mit Begründung:

- `Ed25519PublicPoint`, `y >= p` allein und die Quadratwurzelprüfung allein: beide hält auch die Prüfung der
  Gruppenordnung (bei `y = p` ist `y` gleich 0, der Punkt hat Ordnung 4); zusammen mit ihr mutiert werden sie rot.
- Die Gruppenordnung allein und `point != IDENTITY` allein: ohne Zusage, Spec-Lücke 1 in §6 mit Träger.
- **neu:** `y.signum() < 0` in `Ed25519PublicPoint` und `x.signum() < 0`, `y.signum() < 0` in `ApprovalKeys`:
  äquivalent. Die JDK dekodiert die Koordinaten vorzeichenlos; eine Probe gegen die gepinnte JDK 21 liest einen Punkt
  mit gesetztem höchstem Bit als positive Koordinaten.
- **neu:** `POINT_INFINITY` in `ApprovalKeys`: äquivalent. Dieselbe Probe zeigt, dass die JDK den Punkt `00` und die
  komprimierte Form als ungültigen Schlüssel abweist, bevor die Prüfung läuft.
- **neu:** die vier Teile von `sameParameters` einzeln: äquivalent. Die JDK nimmt nur benannte Kurven an (die Probe
  weist explizite Parameter für P-256 ab); P-384 und P-521 unterscheiden sich von P-256 in Kurve, Erzeuger und
  Ordnung, sodass jeder einzelne Teil allein abweist.
- **neu:** `else -> false` in `canonicalKeyValue` und `else -> throw` in `value`: äquivalent, nicht erreichbar —
  `publicKey` liefert allein `EdECPublicKey` oder `ECPublicKey`.
- **neu:** das Vorzeichen von `x` beim Rückrechnen in `Ed25519PublicPoint`: äquivalent für das Ergebnis von `isValid`;
  ein Punkt und sein Negatives haben dieselbe Ordnung.
- **neu:** die Sperre `ordered` in `TenantAllowlist`: Nebenläufigkeit, kein Fall läuft gleichzeitig (Review F-8,
  INFO). Grenze; Träger [wave-004-kern](../wave-004-kern.md#4-slices-in-dieser-welle), Zeile „aus slice-329 weiter
  offen: die Reihenfolge von Übernahme und Aktivierung desselben Mandanten“ (`SPEC-336` Nr. 5), mit Fall und
  Mutationen; der Versionsschutz der Zeile davor trägt sie nicht (Nachschau R2-3).
- **neu:** Speichern einer leeren optionalen Liste im Audit weglassen, je einzeln an den Aufrufstellen `holdReasons`,
  `evaluations` und `references`: äquivalent nach `SPEC-123` a) (2), eine leere Liste gleicht einer fehlenden. Das
  Rücklesen liefert dann `null` statt `[]`. An der gemeinsamen Stelle `auditOptionalList` mutiert, ist dieselbe
  Mutation rot: `AuditSupplementTest` (leere optionale Liste beim Lebenszyklus).
- **Mandant:** die Sperre `ordered` je fest auf einen Mandanten oder auf eine einzige Sperre (`TenantAllowlist`,
  `PackageApprovals`, `RulePackageCatalog`): äquivalent für die Reihenfolge nach `SPEC-336` Nr. 5. Eine gröbere Sperre
  ordnet die Aufrufe desselben Mandanten ebenso; sie wartet nur auch auf fremde. Nebenläufigkeit siehe die Zeile zur
  Sperre `ordered`, derselbe Träger.
- **Mandant:** `RoleOwnerPrincipal` ohne Fangen der Ausnahme oder mit Fangen einer anderen Ausnahme: äquivalent nach
  `SPEC-308` Nr. 1 b). Aus einem Text ohne JSON wird so oder so kein Principal; ob `read` `null` liefert oder wirft,
  sagt die Spezifikation nicht, und die Fälle lassen beides zu.
- Die Prüfung auf Division durch null in `NumericExpressions` allein: Ohne sie wirft `BigDecimal`, und `evaluate`
  meldet denselben `EVALUATION_ERROR` — äquivalent bis auf die Meldung.
- Ein JSON-Objekt als Werteliste in `RoleOwnerPrincipal` allein: Der kanonische Vergleich weist es ebenso ab.
- **neu, nicht mutierbar:** `TransactionScope.Installation` in `TenantAllowlist` endet mit `PORT_NOT_CONFIGURED`;
  `SPEC-336` Nr. 1 nennt die Übernahme für die Installation. Grenze; Träger
  [wave-004-kern](../wave-004-kern.md) (Installations-Allowlist der Freigabeschlüssel).

**Spec-Lücken aus dem Lauf.** Lücke 1 (Ed25519-Untergruppe) und Lücke 2 (Felder des abgewiesenen
`ALLOWLIST_CHANGE`) stehen mit Wortlaut und Träger in §6. Ob eine gescheiterte Erfassung einer ungültigen Liste die
Aktivierung sperrt, deckt der Wortlaut von `SPEC-336` Nr. 1 („Aktivierungen gegen ihn bleiben möglich“); der Fall hält
diese Lesart fest.

- Grenze bei den Sichten in `open-iam-api`: Der Typ trägt keine Logik; die Fälle prüfen Feldmenge und geschlossene
  Mengen gegen die Spezifikation. Was die Umsetzung mit den Feldern tut, prüfen die Fälle von `open-iam-identity` und
  die Durchstiche, nicht dieser Slice.
- Testnähte im Hauptcode: keine. Die Fälle von `TenantAllowlist` erreichen `current`, `historical` und `canActivate`
  über den Katalog und den Port; `internal` reicht im selben Modul.
- Kriterien der Anforderungen im Bezug:
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
  (Freigabe vor Aktivierung gegen die Liste des Mandanten) und
  [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (fremder Mandant)
  bekommen je einen Fall in den Katalog-Fällen oben; die übrigen Kriterien der Anforderungen im Bezug sind
  Gegenstand anderer Slices und hier nicht zugesagt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md), ist `Accepted`; kein anderer
Slice dieser Welle hält `in-progress/`; keiner aus `wave-004-kern`, der dieselbe Komponente ändert (slice-296,
slice-297, slice-303 für `blf-catalog` und `blf-model`), liegt in `in-progress/`. slice-342 ist keine Bedingung.

**Startvermerk (2026-12-11):** Der Operator lässt den Slice vor der Annahme von
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) und neben slice-328 in
`in-progress/` starten. Für die vier Module dieses Slice steht die Bezugsgröße fest (Ziel gemessen allein an
`make test`); der JDBC-Rand von [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md)
betrifft sie nicht. Die Closure fährt die drei Durchstiche nach
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Fälle eines Liefer-Punkts brauchen eine Naht im Hauptcode,
  die über Sichtbarkeit oder Konstruktor hinausgeht, oder der Gegenstand passt nicht in einen Lauf; dann teilt der
  Planner ihn nach den Klassen aus §3, und ein vorgelagerter Slice trägt einen Umbau.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, `make coverage-check` meldet für `blf-catalog`, `blf-model`,
`open-iam-api` und `open-iam-domain` mindestens 80 % der Zeilen oder §7 nennt die Spec-Lücke, die es verhindert, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen. — **Ausgang:** entfallen: Alle vier Module liegen über dem
  Ziel, `blf-catalog` 90,9 %, `blf-model` 87,7 %, `open-iam-api` 82,7 %, `open-iam-domain` 100 % (Nachschau F-9;
  über Ziel und Untergrenze auf `34180e69a` laut zweiter Verifikation).
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann. — **Ausgang:** eingetreten: `TransactionScope.Installation` endet in `TenantAllowlist` mit
  `PORT_NOT_CONFIGURED`, `SPEC-336` Nr. 1 nennt die Übernahme für die Installation (§3, Nachschau R2-4). Kein Fall
  schreibt das Ist fest, das Ziel ist erreicht; Träger [wave-004-kern](../wave-004-kern.md#4-slices-in-dieser-welle),
  Zeile „Installations-Allowlist der Freigabeschlüssel und vollständige Initialisierung von `AllowlistPort`“.
- Spec-Lücke 1 (Ed25519-Untergruppe): `SPEC-336` Nr. 1 verlangt für einen Ed25519-Schlüssel nicht, dass sein Punkt in
  der Untergruppe primer Ordnung liegt und nicht der neutrale Punkt ist. `Ed25519PublicPoint` weist beides ab, ohne
  Zusage und ohne Fall; die Prüfung verdeckt zugleich `y >= p` und die Wurzelprüfung, sodass ihr Wegfall bei einem Umbau
  keine Probe rot färbt. Gesucht ist ein Satz in `SPEC-336` Nr. 1, der die Untergruppe primer Ordnung verlangt oder
  ausdrücklich freistellt, und danach je Glied ein Fall. — **Ausgang:** eingetreten:
  [slice-357](../done/slice-357-untergruppe-der-ed25519-freigabeschluessel-festlegen.md), Architect-Durchgang,
  dann Fälle je Glied.
- Spec-Lücke 2 (abgewiesene Übergabe): `SPEC-336` Nr. 1 legt für das Ereignis `ALLOWLIST_CHANGE` mit `REJECTED` weder
  `actor` noch `objectRef` fest; der Code setzt `{ system, allowlist }` und `{ ALLOWLIST, tenantId, version }` mit der
  Version des geltenden Stands und lässt `changedBy` unbeachtet. Gesucht sind beide Felder im Wortlaut von Nr. 1 und
  danach ein Fall. — **Ausgang:** eingetreten:
  [slice-358](../done/slice-358-felder-der-abgewiesenen-allowlist-uebergabe-festlegen.md), Architect-Durchgang,
  dann der Fall.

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

- **Was hat funktioniert:** Der Ablauf aus Fällen zu Zusagen, Mutationsproben je Teil einer Bedingung in einer
  Wegwerfkopie und Anheben der Untergrenzen trug für vier Module in einem Lauf. Ohne Änderung am Hauptcode liegen alle
  vier über dem Ziel, die Untergrenzen sind nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 angehoben:
  `blf-catalog` 90, `blf-model` 85, `open-iam-api` 80, `open-iam-domain` 95, in `tools/repo/coverage/untergrenzen.txt`
  und `SPEC-539` gleich. Jeder Fall nennt im KDoc seine `SPEC-*`- oder `LH-*`-Stelle (Verifikation V-2, 66 Fälle).
- **Was ging anders als geplant:** Der Plan nannte als Mutationen die Glieder, Vergleiche und Grenzen einer Bedingung.
  Die erste Nachschau fand zwei Glieder ohne roten Fall (F-1, F-2), die Verifikation nach zwei Review-Runden den
  Mandantenbezug der Aktivierungssperre ohne Fall (V-1): Sperre für alle Mandanten und Freigabe für alle nach Erfolg in
  einem blieben grün, obwohl `SPEC-336` Nr. 5 die Sperre „im Mandanten“ zusagt. Ein Fall hielt das Ist fest: Die Fälle
  zu `RoleOwnerPrincipal` verlangten `null` statt Wurf, wozu `SPEC-308` Nr. 1 b) nichts sagt; zwei Korrekturen
  änderten nur das KDoc (F-5, R2-2, V-3), erst die dritte ließ beide Formen zu.
- **Reiner Test-Slice** (Auflage A-1): `git diff --stat 8e263ac7f aa843a16b -- . ':!stempel' ':!docs'` nennt 15 Dateien,
  1675 Zeilen hinzu, 42 entfernt. Davon brachte der Merge von `main` (`95b383828`, mit dem Merge `00f94e0ff` von
  slice-328) sieben: `harness/README.md`, `harness/sensors/coverage-check.md`,
  `harness/sensors/durchstich-abdeckung.md`, `tools/repo/coverage-check.sh`, `tools/repo/coverage-fixtures.sh`,
  `tools/repo/stempel.sh` und den Anteil von slice-328 an `spec/specification.md` (`git diff --stat 8e263ac7f
  00f94e0ff` nennt dieselben sieben). Der Anteil dieses
  Slice ist der Diff des Merges gegen seinen ersten Vorgänger, `git diff --stat 9a47d8c42 aa843a16b -- . ':!stempel'
  ':!docs'`: neun Dateien, 1555 hinzu, 7 entfernt — `CatalogFixture`, `TenantAllowlistTest`,
  `UebernommeneAllowlistTest` unter `blf/core/blf-catalog/src/test/`, `AuditStoredGroupsTest`, `NumericExpressionsTest`
  unter `blf/testing/blf-model-tests/src/test/`, `SourcePortTypesTest` unter `iam/ports/open-iam-api/src/test/`,
  `RoleOwnerPrincipalTest` unter `iam/domain/open-iam-domain/src/test/`, `spec/specification.md` (`SPEC-539` und eine
  Zeile der Historie) und `tools/repo/coverage/untergrenzen.txt`; dazu 30 Dateien unter `stempel/`. Unter `src/main/`
  ändert sich keine Datei, Testnähte gibt es keine. Die Closure-Commits ändern allein Dokumente unter `docs/`
  (Plan, Register, Verweis-Nachzug) und, was `make gates` schreibt, `stempel/`.
- **Doku-Update:** entfällt, kein öffentlicher Vertrag berührt.
- **Review:** [Code](../../../reviews/2026-12-11-slice-329-code.md) ·
  [Nachschau](../../../reviews/2026-12-11-slice-329-code-r2.md).
- **Verifikation:** [Prüfbericht](../../../reviews/2026-12-11-slice-329-verifikation.md) ·
  [Nachverifikation](../../../reviews/2026-12-11-slice-329-verifikation-r2.md); DoD erfüllt bis auf die
  Closure-Pflichten, Auflagen A-1 bis A-5.
- **Belege mit Commit:** Der Merge `aa843a16b` führt den Zweig nach `main`; sein Inhalt gleicht außerhalb von
  `docs/reviews/` dem Stand `34180e69a` (`git diff 34180e69a aa843a16b` ohne `docs/reviews/` ist leer). Auf `34180e69a`
  liefen `make gates` (Exit 0, 67 s) und nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) `make durchstich` (Exit 0,
  372 Fälle, 446 s), `make durchstich-keycloak` (Exit 0, 13 Fälle, 63 s) und `make durchstich-ganzer-weg` (Exit 0,
  1 Fall, 63 s), je ohne Fehlschlag; zusammen 572 s, der Messwert für den Trigger von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) in
  [Welle §3](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).
- **Notizen mit Ausgang:**
  - F-1, F-2, F-4: behoben, neue Fälle mit roter Mutation (Nachschau, Tabelle der Mutationsproben).
  - F-3: Lücke 1 und 2 → [slice-357](../done/slice-357-untergruppe-der-ed25519-freigabeschluessel-festlegen.md)
    und [slice-358](../done/slice-358-felder-der-abgewiesenen-allowlist-uebergabe-festlegen.md) (Auflage A-2).
    Lücke 3 (gescheiterte Erfassung einer ungültigen Liste) entfallen: Der Wortlaut von `SPEC-336` Nr. 1 („Aktivierungen
    gegen ihn bleiben möglich“) trägt sie, der Fall hält diese Lesart (F-3: tragfähig). Weitere Spec-Lücken nennen §3
    und §6 nicht; die übrigen Zeilen unter „Grün geblieben“ sind äquivalent mit Begründung oder tragen einen Träger.
  - F-5, R2-2, V-3: behoben, der Fall lässt `null` und Wurf zu; die Gegenprobe R-null wird rot.
  - F-6, F-7: behoben laut Nachschau.
  - F-8, R2-3: Die Reihenfolge von Übernahme und Aktivierung desselben Mandanten (`SPEC-336` Nr. 5), die die Sperre
    `ordered` hält, trägt jetzt eine eigene Zeile in [wave-004-kern](../wave-004-kern.md#4-slices-in-dieser-welle) §4
    mit Fall, Mutationen und Trigger; §3 zeigt darauf (Auflage A-3).
  - F-9: hingenommen (INFO); `blf-catalog` liegt 13 Zeilen über der Untergrenze 90 (Nachschau F-9). Wer Code des
    Moduls ändert, bringt die Fälle mit ([Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten)).
  - R2-1: behoben, §3 nennt die drei Aufrufstellen.
  - R2-4: hingenommen (INFO), Grenze und Träger stimmen dem Inhalt nach; siehe Risiko 2 in §6.
  - V-1, V-2: behoben laut Nachverifikation.
  - H-1: nicht Gegenstand; die Hinweise zu `open-iam-access` und `open-iam-identity` heben
    [slice-333](../in-progress/slice-333-identitaeten-und-zugriffssicht-belegen.md) und
    [slice-345](../done/slice-345-identitaet-und-verzeichnis-belegen.md) mit ihren Untergrenzen.
  - H-2 (Auflage A-5): Die Äquivalenz von R07 und R09 gilt für `RoleOwnerPrincipal`, nicht für seinen Aufrufer
    `RoleResponsibilities`, der allein `null` auf `POLICY_UNAVAILABLE` abbildet; an diesem `null`-Vertrag hängt kein
    Fall. Kein eigener Slice: Träger ist
    [slice-333](../in-progress/slice-333-identitaeten-und-zugriffssicht-belegen.md),
    dessen DoD `RoleResponsibilities` schon
    zum Gegenstand hat und jetzt den Fall mit einem unlesbaren Eintrag in `owners` und der Mutation R07 nennt. Ein
    eigener Slice risse aus der Zugriffssicht ein Modul heraus, das slice-333 im selben Lauf misst; erreichbar ist der
    Weg nur mit einem gespeicherten Eintrag, den die Prüfung beim Schreiben nicht zuließe.
- **Steering-Loop-Eintrag (geschärfte Regel, noch nicht verkörpert):** Ein Zustand, der je Mandant gilt, trägt seinen
  Schlüssel als Teil jeder Bedingung, die ihn liest. Die DoD-Zeile „Mutationsproben“ zählte Glieder, Vergleiche und
  Grenzen auf; den Schlüssel probte weder der Implementer noch zwei Review-Runden, die Verifikation fand ihn. Zweite
  Lehre: Sagt die Spezifikation die Form einer Antwort nicht zu, lässt der Fall jede zu, statt die Form des Ist
  festzuschreiben; drei Runden änderten nur das KDoc, bis der Fall selbst geändert war. Beides steht für die übrigen
  Modul-Slices in [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten), und die erste Lehre ergänzt den geplanten
  zweiten Zielort von `BEO-ALL/tragende-stelle-ohne-fall` in seiner
  [state.md](../observations/BEO-ALL/tragende-stelle-ohne-fall/state.md), den die Closure von `wave-004-kern` schreibt.
  Verkörpert als Regel ist mit diesem Slice nichts.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall` (F-1, F-2, F-4, F-8, V-1;
  [Beleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-329.md)) ·
  `BEO-ALL/korrektur-erzeugt-neue-luecke` (F-5 → R2-2 → V-3, R2-1, R2-4;
  [Beleg](../observations/BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-329.md)) ·
  `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` (F-5, F-7, V-3;
  [Beleg](../observations/BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet/evidence/slice-329.md); 4×, verkörpert) ·
  `BEO-ALL/rang-zeiger-traegt-aussage-nicht` (F-5, F-6, R2-2;
  [Beleg](../observations/BEO-ALL/rang-zeiger-traegt-aussage-nicht/evidence/slice-329.md); 2×) ·
  `BEO-ALL/spec-luecke-ohne-traeger` (F-3;
  [Beleg](../observations/BEO-ALL/spec-luecke-ohne-traeger/evidence/slice-329.md)) ·
  `BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt` (R2-3;
  [Beleg](../observations/BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt/evidence/slice-329.md)) · neu
  `BEO-ALL/aequivalenz-am-gegenstand-nicht-am-aufrufer` (H-2;
  [Beleg](../observations/BEO-ALL/aequivalenz-am-gegenstand-nicht-am-aufrufer/evidence/slice-329.md); 1×). Ohne
  Register-Eintrag, weil sie keine Klasse über den Befund hinaus zeigen: V-2 (Fall ohne Stelle im KDoc, die DoD-Zeile
  hält es, behoben), F-9 und H-1 (Abstand und Hinweise zur Untergrenze). Lese-Schritt: Kein Eintrag erreicht mit diesem
  Slice neu 3×; die Klassen über der Schwelle sind schon verkörpert.
- **Folge-Slices:** [slice-357](../done/slice-357-untergruppe-der-ed25519-freigabeschluessel-festlegen.md) und
  [slice-358](../done/slice-358-felder-der-abgewiesenen-allowlist-uebergabe-festlegen.md) in `wave-004-kern`;
  Zeile zur Sperre `ordered` in [wave-004-kern](../wave-004-kern.md#4-slices-in-dieser-welle) §4; Fall zu H-2 in der DoD
  von [slice-333](../in-progress/slice-333-identitaeten-und-zugriffssicht-belegen.md).
- **Risiken aus §6:** eines entfallen, drei eingetreten mit Träger, siehe §6.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-10 durchgegangen. Treffer:
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) — die Mutationsproben laufen in einem eigenen Arbeitsbaum und müssen
rot werden, je Teil einer Bedingung; `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — höchstens drei
Liefer-Punkte; `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Bezugsgröße entscheidet
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) aus slice-328 vor den Fällen;
`BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — `blf-model` misst über die Einheit von
`blf-model-tests`; ein Fall im falschen Projekt zählt dort nicht; verkörpert und weiter zu beachten:
`BEO-ALL/tragende-stelle-ohne-fall`, `BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet`,
`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.

Alle berührten Sub-Areas GF.
