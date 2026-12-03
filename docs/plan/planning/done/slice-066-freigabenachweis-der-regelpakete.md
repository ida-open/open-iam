# Slice slice-066: Freigabenachweis der Regelpakete

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete).

**Berührte Spec-Stellen:** `SPEC-041` · `SPEC-185` · `SPEC-463` · `SPEC-113`

**Verantwortlich:** open-iam-w2 (Agent), Zweig `slice-066`

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Regelkatalog nimmt und aktiviert ein Paket allein mit Freigabenachweis nach `SPEC-041`: Digest,
`installationId`, `scope` und die Unterschriften von Ersteller und Freigebendem werden geprüft, die beiden sind
verschiedene Principals mit verschiedenen Schlüsseln aus der Allowlist, und eine fehlende Unterschrift ist
`RULE_PACKAGE_NOT_APPROVED`. Heute nimmt `submit` allein die Bytes, und `activate` aktiviert einen Stand ohne
Unterschriften: Ein Principal mit beiden Rechten aktiviert Kundenlogik allein. Die Bedrohung führt das Register der
Spezifikation als `THR-006` und `THR-051` mit dem Negativtest `SEC-52`, Status offen bis zum bestandenen Test
(`SPEC-113`). Sicherheitsrelevant, deshalb früh in der Reihenfolge (Drift-Log der Roadmap).

Löst R-26 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) auf. Befund: Review der Closure
von `wave-010-durchstich` F-1 b); `slice-040` §3.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Reihenfolge und `RULE_PACKAGE_SUPERSEDED` (`SPEC-041` f)) und die Ereignisse nach h) über `REJECTED` hinaus —
  `wave-004-kern`, deren Zeile den Regelkatalog führt.
- Verwaltung und Wechsel der Allowlist (`SPEC-185` übrige Nummern, `SPEC-336`) — `wave-004-kern`; hier gilt eine
  Allowlist, die die Komposition übergibt.
- Personen hinter den Principals (`SPEC-041` c), zweiter Satz) — `wave-005-iam` mit der Zuordnung nach `SPEC-346`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `submit`, `activate` und das Laden prüfen Digest, `installationId`, `scope` und beide Unterschriften
      (`SPEC-041` a), d)); ein Fehler ist `RULE_PACKAGE_SCOPE_MISMATCH` bzw. `RULE_PACKAGE_INTEGRITY_FAILED` (e)), der
      aktive Stand bleibt unverändert. Fall je Bedingung, rot unter Mutation.
- [x] Eine fehlende Unterschrift, ein Schlüssel ohne Principal, derselbe Schlüssel oder derselbe Principal für beide
      Rollen ist `RULE_PACKAGE_NOT_APPROVED` (`SPEC-041` c), e)); die Fälle aus `SEC-52` für Regelpakete grün.
- [x] Das Paket der Referenzanwendung trägt einen Freigabenachweis mit zwei Schlüsseln, die der Lauf erzeugt; die
      Allowlist übergibt die Komposition; `make durchstich` und `make durchstich-ganzer-weg` grün.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-api` · `Rules.kt`, `Errors.kt` | update | `submit(context, packageFile, approval)` nach `SPEC-041` g); Typen `PackageApproval`, `PackageSignature`, `AllowlistEntry` (Form nach `SPEC-336` Nr. 1, ohne den Port); Codes `RULE_PACKAGE_NOT_APPROVED`, `RULE_PACKAGE_SCOPE_MISMATCH`. Kein neuer Port |
| `blf-model` · `ApprovalTuple.kt` (neu) | new | Unterschriebene Bytes nach `SPEC-463` Nr. 6 über `Jcs`; Prüfvektor aus `SPEC-464` (183 Byte, SHA-256) im Test |
| `blf-catalog` · `PackageApprovals.kt` (neu), `RulePackageCatalog.kt` | new / update | Prüfung bei Entgegennahme, Aktivierung und Laden (`standContent`) mit JDK-`Signature` (`Ed25519`, `SHA256withECDSA`); Unterschriften mit Principal je Entgegennahme in der neuen Spalte `signatures` der Entgegennahme; eigene `INSTALLATION_ID` und Allowlist je Mandant aus dem Konstruktor |
| `blf-catalog` · `CatalogFixture.kt` (neu), `RulePackageCatalogTest.kt`, `FreigabenachweisTest.kt` (neu) | new / update | Gemeinsame Ausstattung der Tests (Speicher, Schlüssel, Nachweis); Fall je Bedingung, Schlüssel erzeugt der Test |
| Referenzanwendung · `Basiskomposition.kt`, `Freigabe.kt` (neu), `schema/durchstich.sql` | update / new | Komposition nimmt `installationId` und Allowlist; `Freigabe` erzeugt je Instanz zwei Ed25519-Paare im Speicher und unterschreibt; Spalte `signatures` |
| Referenzanwendung · `NeuberechnungTest.kt`, `ProzessTest.kt`, `GanzerWegTest.kt` | update | Aufrufer von `submit` mit Nachweis; Fall gegen PostgreSQL: fremde Schlüssel und fehlende Freigabe |
| Referenzanwendung · `messung/` (`Steuerung.kt`, `Replikat.kt`, `Freigeber.kt` neu) | update / new | Die Steuerung legt die öffentlichen Schlüssel unter `MESSUNG_ARBEIT` ab, die Replikate übergeben sie ihrer Komposition |
| `docs/developer/bauen-und-testen.md` | update | Schlüssel des Durchstichs und der Messung |

**Abweichungen vom Plan beim Bauen:** `PackageApprovalsTest.kt` heißt `FreigabenachweisTest.kt` und teilt sich mit
`RulePackageCatalogTest.kt` die neue `CatalogFixture.kt`. `compose-messung.yaml` bleibt unverändert: Die Datei der
Schlüssel liegt unter `/arbeit`, das beide Dienste schon einbinden. Der Vergleich gleicher `keyId` entfällt, ihn deckt
der Vergleich der öffentlichen Schlüssel; ein Fall, der allein ihn rot macht, existiert nicht.

**Referenzanwendung im Diff:** `a668ba4` ändert dort Code (`Basiskomposition.kt`, `durchstich.sql`, drei
Durchstich-Tests) und legt `Freigabe.kt` und `Freigeber.kt` an; allein `0661f4f` berührt sie nur in Stempeln. Der
Pflichtlauf nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) war deshalb
fällig; die Verifikation fuhr `make durchstich`, `make durchstich-ganzer-weg` und `make durchstich-keycloak` auf
`4095987`, alle mit Exit 0.

**Prüfung je Weg:** Entgegennahme — `packageId`, `version`, `digest` des Nachweises gleich der Datei
(`SPEC-463` Nr. 7), `installationId` und `scope` (`SCOPE_MISMATCH`), ein neuer Stand nur mit Unterschrift des
Erstellers (`NOT_APPROVED`), jede mitgegebene Unterschrift gegen die Allowlist zum Zeitpunkt der Übergabe. Aktivierung —
je Rolle die zuletzt entgegengenommene Unterschrift, fehlt eine: `NOT_APPROVED`; Schlüssel unbekannt, abgelaufen
(Zeitpunkt der Aktivierung oder `signedAt`) oder widerrufen bzw. Unterschrift ungültig: `INTEGRITY_FAILED`; ohne
Principal, gleicher öffentlicher Schlüssel (auch unter zwei `keyId`), gleicher Principal (festgehaltene und heutige
Zuordnung): `NOT_APPROVED`. Laden — Digest der gespeicherten Form, festgehaltene `installationId` und `scope`, jede
gespeicherte Unterschrift gegen die Schlüsselhistorie ohne Gültigkeit; hier ist die Schlüsselhistorie die übergebene
Allowlist.

**Kriterien von [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete)
gegen den Weg:** Negative (Unterschriften) — eine Unterschrift, derselbe Schlüssel, derselbe Principal, nicht
zugelassener Schlüssel, ohne Principal, Ersteller auch als Freigebender bei anderer Angabe im Paket: je ein Fall.
Negative (manipuliert, nicht freigegeben) — Fall für Laden nach Änderung des gespeicherten Inhalts und der
Unterschrift, Fall für Aktivierung ohne Freigabe. Negative (anderer Mandant) — Fall für fremden Mandanten, Nachweis der
Installation, andere `installationId`. Negative (früherer Stand) — Fall mit neu geleisteter Unterschrift bleibt
`SUPERSEDED`.

**Benannt statt gebaut** — die DoD sagt diese Punkte nicht zu:

- Dieselbe Person (`SPEC-041` c) zweiter Satz) — `wave-005-iam`, siehe §1.
  Damit hält die DoD von `SEC-52` nur „eine Unterschrift“ und „nach der Freigabe geändert“; der Teil „dieselbe Person“
  und `THR-006`, `THR-051` bleiben nach `SPEC-113` offen, das Register geht nicht auf „bestanden“.
- Übernahme der Allowlist, `ALLOWLIST_INVALID`, `ALLOWLIST_CHANGE` und die Sperre nach gescheiterter Übernahme
  (Negative und Boundary „Freigabeschlüssel“) — `wave-004-kern`, siehe §1.
- `ruleApproval` mit `author` und `approver` im Ereignis (Happy Path „Herkunft im Audit“) und das Ereignis beim Laden
  (`SPEC-041` h), i)) — `wave-004-kern`, siehe §1; der Katalog nennt es als Grenze.
- Pakete und Berechtigungsmodell der Installation — der Katalog führt sie nicht; ein Nachweis mit `scope` der
  Installation ist im Mandanten `SCOPE_MISMATCH`.

**Nach dem Review** (`docs/reviews/2026-12-02-slice-066.md`): Wo ein Befund gehalten wird, steht hier; alle Fälle
liegen in `blf-catalog`, Tests unter `src/test`.

| Befund | Gehalten durch | Mutation, unter der der Fall rot ist |
|---|---|---|
| F-1 | `FreigabenachweisTest` · `beim Laden zaehlt jede festgehaltene Unterschrift jeder Rolle, und beide Rollen muessen vorliegen`: je Rolle die früheste und die letzte Unterschrift einzeln im Speicher verändert, und je Rolle entfernt | nur die letzte Unterschrift je Rolle laden (M4); Unterschrift des Freigebenden beim Laden nicht verifizieren (M5); fehlende Unterschrift des Erstellers beim Laden nicht abweisen (M12) |
| F-2 | `PackageApprovals.keyValue` vergleicht den dekodierten Schlüssel (Punkt der Kurve) statt der Eingabebytes; `FreigabenachweisTest` · `derselbe Schluessel in zwei Kodierungen unter zwei keyId und zwei Principals`, mit `TestKey.publicKeyWithNullParameters` | Vergleich der Bytes der Allowlist-Einträge |
| F-3 | `RulePackageCatalog.submit` prüft die Berechtigung vor `PackageApprovals.checkForm`; `FreigabenachweisTest` · `ohne Berechtigung ist ACCESS_DENIED, auch bei falscher Form des Nachweises` | Form des Nachweises vor der Berechtigung |
| F-4 | `FreigabenachweisTest` · `validFrom gleich Zeitpunkt ...` und `validUntil gleich Zeitpunkt ...` (Zeitpunkt der Aktivierung und `signedAt` auf dem Rand) | `validFrom` als noch nicht gültig (M11); `validUntil` als abgelaufen (M10) |
| V-1 | `FreigabenachweisTest` · `der Nachweis nennt eine andere packageId als die Datei ...` und `... eine andere version ...` (gültig unterschriebener Nachweis eines anderen Standes, Digest der Datei; `INTEGRITY_FAILED`, nichts gespeichert) | `packageId` bzw. `version` bei der Entgegennahme nicht gegen die Datei vergleichen (Y1, X4) |

`revokedAt` gleich dem Zeitpunkt der Aktivierung (M9) hält kein Fall: `SPEC-185` Anm. 2 sagt „`revokedAt` vor der
Aktivierung“, `SPEC-041` e) „widerrufen“ und „kein Schlüssel darf zu diesem Zeitpunkt widerrufen sein“; die Gleichheit
legt keine der beiden Stellen fest. Der Code liest sie als widerrufen (`revokedAt <= Zeitpunkt`).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-062` liegt nicht in `in-progress/`, beide ändern `RulePackageCatalog.kt`.
Der Start läuft parallel zu `slice-054`, nicht danach: Beide teilen keine Datei (`slice-054` ändert das Keycloak-Ziel,
dieser Slice den Katalog der Regelpakete); die Verteilung hat der Mensch am 2026-12-02 freigegeben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Prüfung der Unterschriften verlangt einen Port in `blf-api`; der Port geht in
  einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): `SPEC-463` Nr. 6 legt ein Verfahren fest, das die gepinnte JDK nicht trägt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** eingetreten und im Slice geschlossen: F-1 und V-1 hatten keinen Fall, F-4 nur zum Teil; alle haben ihn
  jetzt (§3, Tabelle „Nach dem Review“). Ausgenommen `revokedAt` gleich dem Zeitpunkt (siehe unten, Träger
  `slice-108`).
- Schlüssel der Unterschriften gelangen ins Repository (`AGENTS.md` §3.1, keine Schlüssel im Repo) —
  **Ausgang:** entfallen: `grep` über die Dateitypen des Repos nach privatem Schlüsselmaterial ohne Treffer
  (Review §5, Verifikation „Hard Rules“); `Freigabe` und die Tests erzeugen die Schlüssel im Speicher, die Datei
  der Messung trägt allein öffentliche.
- Das Laden eines Standes prüft zwei Unterschriften je Aufruf ohne Zwischenspeicher (`RuleStands.of` ruft die
  Prüfung vor dem Lookup); bei 10.000 Aufträgen ist die Zusatzlast nicht gemessen — **Ausgang:** weiter
  offen, Register `BEO-ALL/last-der-pruefung-beim-laden-ungemessen`; `slice-049` misst die Neuberechnung und nennt die
  Prüfung beim Laden nicht, ein Zwischenspeicher je Stand kommt nur dazu, wenn eine Messung es verlangt.
- Das Laden eines geänderten Standes endet mit Fehlercode, ohne Audit-Ereignis (`SPEC-041` i)); die Negative von
  [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ist dort nur
  zum Teil gehalten — **Ausgang:** weiter offen, Träger
  [slice-062](../open/slice-062-pruefungen-von-kern-und-regelpaket.md) (Liefer-Punkt: ein Stand, dessen Laden scheitert,
  erzeugt sein Ereignis) und R-20 von [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md).
- Die Gleichheit von `revokedAt` und Zeitpunkt der Aktivierung ist in `SPEC-185` Anm. 2 und `SPEC-041` e) nicht
  festgelegt; der Katalog weist den Schlüssel ab und kein Fall hält den Rand — **Ausgang:** weiter offen, Träger
  [slice-108](../in-progress/slice-108-spec-luecken-aus-dem-review-von-slice-065.md)
  (führt `SPEC-185` Anm. 2 und `SPEC-041` e)
  unter seinen Spec-Stellen; die Fassung in der Spezifikation kommt vor der Übernahme der Allowlist).
- Die Entgegennahme dekodiert Base64 ohne Auffüllzeichen, obwohl `SPEC-463` Nr. 6 c) sie verlangt, und vergleicht
  Unterschriften als Zeichenkette; eine anders kodierte oder (ECDSA) gespiegelte, weiter gültige Unterschrift gilt als
  neue und wird festgehalten. `signedAt` in der Zukunft weist nichts ab, solange der Schlüssel im Fenster steht; Wirkung
  höchstens die Blockade einer Aktivierung, keine Umgehung — **Ausgang:** weiter offen, Träger `wave-004-kern` (Zeile
  des Regelkatalogs); ein Slice in `open/` trägt diese Zeile nicht, `slice-062` schließt Unterschriften und Allowlist
  ausdrücklich aus.
- Die übergebene Allowlist ist beim Laden zugleich die Schlüsselhistorie: Wird ein Schlüssel aus ihr entfernt, scheitert
  das Laden jedes Standes mit seiner Unterschrift und mit ihm die Aktivierung eines anderen Pakets desselben Mandanten;
  `Basiskomposition` übergibt heute eine feste Liste — **Ausgang:** weiter offen, Träger `wave-004-kern` (Übernahme der
  Allowlist, `SPEC-336` Nr. 4); ein Slice in `open/` trägt sie nicht.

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

- **Was hat funktioniert:** Review (w1), Bau (w2) und Verifikation (w3) liefen auf drei Maschinen. Die Mutationsproben
  des Reviews (20) fanden F-1 und F-2, die des Verifiers V-1; die Nachschau schloss V-1 mit Y1 und X4, je rot mit 1 von
  22 Fällen. Plan §3 ordnet jedem Befund Fall und Mutation zu. `make gates` ist auf `4095987` und auf `59d9be8` grün,
  die drei Durchstich-Targets enden mit Exit 0 auf `4095987`.
- **Was ging anders als geplant:**
  - F-1 (MEDIUM): Das Laden prüfte jede Unterschrift beider Rollen, aber kein Fall wurde unter dem Bruch rot;
    nachgezogen.
  - F-2 (MEDIUM): Die Gleichheit der Schlüssel ging über die Eingabebytes, nicht über den Schlüssel; der Vergleich geht
    jetzt über den Punkt der Kurve.
  - F-3 (LOW): Die Form des Nachweises stand vor der Berechtigung; umgestellt. F-4 (LOW): Die Ränder von `validFrom` und
    `validUntil` haben Fälle. `revokedAt` gleich dem Zeitpunkt hat keinen, weil `SPEC-185` Anm. 2 und `SPEC-041` e) ihn
    offen lassen (Träger `slice-108`).
  - V-1 (MEDIUM): `packageId` und `version` des Nachweises wurden gegen die Datei verglichen, ohne dass ein Fall rot
    wurde; der Fall zum Digest trug sie nicht. Zwei Fälle stehen.
  - Die Aussage, der Diff berühre die Referenzanwendung außer Stempeln nicht, traf allein auf `0661f4f` zu; der
    Pflichtlauf nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) war fällig
    und ist gefahren (V-2).
  - Der Liefer-Punkt 2 sagt „die Fälle aus `SEC-52` für Regelpakete grün“ zu und hält davon „eine Unterschrift“ und
    „nach der Freigabe geändert“ (INFO-4, V-3).
- **Berichte:** [Review](../../../reviews/2026-12-02-slice-066.md),
  [Verifikation](../../../reviews/2026-12-02-slice-066-verifikation.md),
  [Nachschau](../../../reviews/2026-12-02-slice-066-nachschau.md).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Die Mutationsprobe
  eines Vergleichs gegen die Datei läuft je Feld des Vergleichs, nicht einmal für den Vergleich: Der Fall zum Digest
  hielt `packageId` und `version` nicht (V-1), die Probe des Reviews am Digest fand es nicht. Dazu: Eine Gleichheit, die
  die Spezifikation über den Wert verlangt, wird mit einem Fall in einer zweiten Kodierung desselben Werts geprüft
  (F-2); die Berechtigung steht vor jeder Prüfung der Eingabe (F-3); zu einer Grenze gehört ein Fall auf dem Rand (F-4).
  **Benannte Spec-Lücken:** Gleichheit von `revokedAt` und Zeitpunkt der Aktivierung (`SPEC-185` Anm. 2, `SPEC-041` e);
  Träger `slice-108`). **`SEC-52` ist nur zum Teil gehalten:** „dieselbe Person“ ist nicht gebaut (Träger
  `wave-005-iam`, Zuordnung nach `SPEC-346`), `THR-006` und `THR-051` bleiben nach `SPEC-113` im Register der
  Spezifikation offen, es geht nicht auf „bestanden“. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-066.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-1, V-1; die Klasse ist verkörpert, siehe ihren `state.md`)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (Liefer-Punkt 2 und `SEC-52`; mit diesem Slice 2×)
  - `BEO-ALL/gleichheit-ueber-kodierung-statt-ueber-wert` (F-2; neu)
  - `BEO-ALL/eingabepruefung-vor-berechtigung` (F-3; neu)
  - `BEO-ALL/randwert-ohne-fall` (F-4; neu)
  - `BEO-ALL/last-der-pruefung-beim-laden-ungemessen` (Risiko aus §6; neu)
  - Keine Klasse trifft: V-4 (Träger einer Spec-Lücke ohne Kennung), weil `slice-108` ihn trägt; die Klassen
    `zusage-ohne-prueffall` und `waechter-zusage-gilt-am-rand-nicht` treffen nicht.
- **Folge-Slices:** Kein neuer Slice. Träger:
  [slice-108](../in-progress/slice-108-spec-luecken-aus-dem-review-von-slice-065.md) (Gleichheit von `revokedAt`),
  [slice-062](../open/slice-062-pruefungen-von-kern-und-regelpaket.md) (Ereignis beim Laden). Die Zeile
  `wave-004-kern` der Roadmap trägt Base64 mit Auffüllzeichen, Vergleich der Unterschriften, `signedAt` in der Zukunft
  und die Allowlist als Schlüsselhistorie (`SPEC-336` Nr. 4); kein Slice in `open/` trägt sie, und es wird keine
  Kennung erfunden: Die Welle schneidet sie bei ihrer Eröffnung. `wave-005-iam` trägt „dieselbe Person“.
- **Carveouts:** In [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist R-26 aufgelöst; R-20
  (Ereignis beim Laden, `slice-062`) und R-34 bleiben.
- **Validation:** nicht nötig. Der Slice ist interne Wartung der Freigabeprüfung; ein End-Nutzer-Wert, gegen den sich
  das Richtige prüfen ließe, entsteht erst mit der Übernahme der Allowlist und den Personen (`wave-004-kern`,
  `wave-005-iam`).
- **Risiken aus §6:** alle sieben mit Ausgang (siehe §6): eingetreten und geschlossen (Fälle ohne Bruch-Probe);
  entfallen (Schlüssel im Repo); weiter offen mit Register
  `BEO-ALL/last-der-pruefung-beim-laden-ungemessen`; weiter offen mit
  Träger `slice-062`, `slice-108` und zweimal `wave-004-kern`.
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-062` und `slice-108` liegen
  als Dateien in `open/`; die zwei Zeilen bei `wave-004-kern` sind Wellenzeilen. Register: die Dateien oben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/urheberregeln-oeffnen-ketten` (2×) — Ersteller und Freigebender
sind Urheber; die Prüfung c) hält Principals, nicht Personen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
