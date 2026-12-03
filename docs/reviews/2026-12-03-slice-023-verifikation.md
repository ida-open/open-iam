# Verifikation slice-023: Seite zu Aufträgen und Warteschlangen — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6)
und [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen). Gegenstand sind die Commits
`542d3a66` (Anwenderseite, Eintrag in `docs/user/README.md`), `0eadc6e4` (Entwicklerseite), `043cc0c1` und `aeee78af`
(Plan) und `c7bacbfd` (Nacharbeit zu den Funden F-1 bis F-9); das Review `2026-12-03-slice-023.md` ist Eingang, nicht
Beleg.

**Vorbehalt:** gleiche Maschine, anderer Kontext. Bau und Review liefen auf Maschine w2 durch Subagenten, die
Verifikation in einem eigenen Arbeitsbaum (`ver-023`) in frischem Kontext. Es hat kein anderer Mensch gebaut, gelesen
oder geprüft; das ist kein unabhängiger Prüfer im Sinn von Modul 8, und diese Verifikation ersetzt keinen. Keine
Aussage des Plans, der Commit-Nachricht oder des Reviews ist ohne eigenes Lesen oder eigenen Lauf übernommen. Es lag
kein Sensor-Beleg des Implementers vor; gefahren ist `make docs-check-host`.

**Stand:** `c7bacbfd`, zugleich `origin/main`. Der Arbeitsbaum trägt zwei ignorierte Symlinks unter `.harness/state/`
(nicht committet); er ist sonst sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Beide Liefer-Punkte der DoD sind im Stand erfüllt: Die Anwenderseite führt je Auftragsart Zustände und
Zeiger auf die Handlung, die Entwicklerseite alle 27 Einträge der beiden Tabellen. Die neun Funde des Reviews sind in
`c7bacbfd` eingearbeitet (F-7 betrifft keinen Repo-Inhalt). Die Nacharbeit führt keinen Widerspruch zu `slice-019`,
`slice-020`, `slice-022` oder zu den verlinkten Abschnitten ein. Befunde: kein HIGH, kein MEDIUM, ein LOW, drei INFO.
Offen bleibt, was erst die Closure liefert.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 1 | 3 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Seite unter `docs/user/`: je Auftragsart nach §1 die Zustände | `docs/user/auftraege-und-warteschlangen.md`: fünf Abschnitte (Neuberechnung, Aktivierung, Provisionierung, Prozessinstanzen, Zustellung). Neuberechnung fünf Zustände gegen `SPEC-004` a) bis f), l); Prozessinstanzen vier Zustände gegen `SPEC-124`/`SPEC-005` Nr. 4; Provisionierung sieben gegen `SPEC-119` Nr. 3; Aktivierung und Zustellung: „keine Zustände“, gegen [LH-FA-03.a](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 und `SPEC-492` gelesen, stimmt. Die Einleitung sagt seit `c7bacbfd`, für welche drei Arten die Spezifikation Zustände benennt | ja, siehe I-1 |
| (1) | Verweis auf den Abschnitt der Handlung bei Gescheitertem | Alle Anker lösen auf (`d-check` ohne Befund) und führen die behauptete Handlung: `komposition.md` (Neuberechnung wiederaufnehmen oder verwerfen mit der Metrik; Prozesse ausführen; Alles in einem JVM-Prozess), `ziele-und-quellen.md` (Provisionierungsaufträge überwachen und entscheiden, mit dem Absatz „Zustände“; Neu stellen), `betrieb-messaging.md` (Rückstände, Abgewiesene Zustellungen, Zur Zustellung im Prozess zurückkehren), `autorisierung-einrichten.md`, `regelpakete.md` (`processAborts`) | ja |
| (1) | „wo es keine gibt, sagt sie es“ | Drei Aussagen gelesen: Aktivierung (keine Sicht, Metrik, Entscheidung; Befund: `SPEC-486` führt nur `RULE_ACTIVATION`, kein Port mit `list`/`decide`); `FAILED` (`SPEC-491` führt `get`/`list`, „ändert nichts“); Quarantäne der Provisionierung (`SPEC-490` zählt Neuberechnungsaufträge; keine weitere Metrik dafür) — jede steht als Ist-Zustand ohne erfundene Sicht | ja |
| (1) | „Ohne Spec-Kennungen“ | `grep -E "SPEC-\|ARC-\|THR-\|SEC-\|E2E-\|ADR\|slice\|wave"` über die Anwenderseite: kein Treffer; der Hinweis auf die Spezifikation im Kopf trägt keine Kennung | ja |
| (2) | Seite unter `docs/developer/`: je Eintrag von `SPEC-486` und `SPEC-531` die Kennungen aus Lastenheft und Spezifikation | 27 Einträge auf der Seite (`grep -c`), 12 (`SPEC-486`) und 15 (`SPEC-531`) in den Tabellen; die Namensmengen sind gleich (`diff` leer). Je Eintrag das Modul der Umsetzung und die Menge der `SPEC-*` der Tabellenzeile maschinell gleich (27 von 27); zusätzlich `SPEC-489` bei `RECALCULATION`, vom Plan §1 so genannt. Lastenheft-Kennungen: siehe Prüfung 2 | ja |
| — | `make gates` grün | nicht gefahren: Der Diff ändert allein Markdown unter `docs/`; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt für diesen Slice keinen Beleg der Durchstiche. Gefahren ist `make docs-check-host`: 927 Dateien, 0 Befunde | teilweise (Doku-Gate ja, `make gates` ungefahren) |
| — | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-023.md` (Reviewer-Subagent auf w2, Skill Version 9); F-1 bis F-9 in `c7bacbfd` bearbeitet, siehe Prüfung 1 | ja |
| — | Doku-Update in `docs/user/` | Seite und Eintrag in `docs/user/README.md` (löst auf, Zeile unter 120 Zeichen) | ja |
| — | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| — | Beobachtungs-Register fortgeschrieben | §7 offen; §8 „keine Treffer“ gilt nur für die Sichtung | nein (offen) |
| — | Jedes Risiko aus §6 trägt einen Ausgang | §6: das eine Risiko hat vorab „akzeptiertes Negativ“ mit Trigger; die drei Ist-Zustands-Aussagen tragen Ausgang und Trigger. Die Bestätigung gehört in die Closure | offen |
| — | Drei Paarungen getragen | von der nächsten Welle-Closure | offen |

Die DoD sagt zu, was §1 „Ausdrücklich NICHT“ und §6 nicht ausschließen: Keine Zeile verlangt eine Sicht, Entscheidung
oder Metrik, die die Spezifikation nicht führt; „wo es keine gibt, sagt sie es“ hält die drei benannten Lücken. Auch
die Vorgänger-Grenzen sind gewahrt (kein Verwerfen auf den Seiten, `slice-020`; keine Rückkehr-Schritte, `slice-019`).

## Prüfungen im Einzelnen

**1. Die Funde des Reviews am Text (`c7bacbfd`).**

| Fund | Stand im Text | bestätigt |
|---|---|---|
| F-1 (MEDIUM) Zustellung nur ohne Broker | „In einer Installation ohne Broker stellt das Framework es im Prozess zu … Nutzt die Installation einen Broker, stellt kein Prozess im Prozess zu, auch keiner ohne Messaging-Adapter: Die Zeilen bleiben für den Broker liegen.“ Gegen `SPEC-486` (Zeilen `EVENT_PROCESSING`, `EVENT_DELIVERY`: „ohne Messaging-Adapter und Broker der Installation“), `SPEC-492` Nr. 7 b) und Nr. 8 a) gelesen: deckungsgleich. Der erklärte Verbraucher steht mit Link auf „Verbraucher neben dem Broker ausdrücklich erklären“ (`SPEC-492` Nr. 8, auch F-9) | ja |
| F-1, Gegenprobe anderer Stellen | `komposition.md` („Nutzt die Installation einen Broker, stellt kein Prozess im Prozess zu, auch keiner ohne Adapter“; Erklärung wirkt bei Prozess ohne Adapter nur ohne Broker), `betrieb-messaging.md` („kein Prozess ohne Adapter stellt im Prozess zu“, Rückkehr), `betrieb-restore.md` (Zeilen 196, 221, 242): jede sagt dasselbe wie die Seite. Eine Stelle sagt es unbedingt, siehe I-2 | ja |
| F-2 (LOW) `CLEANUP` ohne [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | `docs/developer/…`: [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) steht im Eintrag; `SPEC-402` Nr. 3 c) und g) tragen [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | ja |
| F-3 (LOW) Zähler nur für Verbraucher | „Jeder gescheiterte Versuch, einen Verbraucher zu erreichen, zählt in `blf.events.delivery.failed` … die wartenden Instanzen zählt dieser Zähler nicht.“ Gegen `SPEC-493` („an Verbraucher im Prozess“) und `SPEC-492` Nr. 3 e) | ja |
| F-4 (LOW) Zustände nicht wortgleich | Die Seite nennt die geschlossene Menge der sieben Namen und verweist für „Welche selbsttätig weiterlaufen und was sie bedeuten“ auf den Absatz „Zustände“ in `ziele-und-quellen.md` (Zeile 1028, im Abschnitt ab Zeile 948). Die Namensliste bleibt (DoD verlangt Zustände); die Bedeutung steht nur dort | ja |
| F-5 (INFO) Einleitung sagt mehr | Einleitung benennt drei Arten mit Zuständen, zwei ohne | ja |
| F-6 (INFO) Entwicklerseite ohne Verweis | Die Anwenderseite verlinkt sie (Einleitung); die Entwicklerseite verlinkt zurück. Ein Index von `docs/developer/` besteht weiterhin nicht, siehe I-3 | ja, soweit der Plan es verlangt |
| F-7 (INFO) Hash löst nicht auf | betrifft die Anfrage, keinen Repo-Inhalt; die Commits des Gegenstands liegen auf `origin/main` | ja (nichts zu tun) |
| F-8 (INFO) Plan-Kopf | Der Kopf nennt `SPEC-140` bis `SPEC-462` und die Lastenheft-Kennungen der Entwicklerseite. Abgleich per Skript: jede `SPEC-*`/`LH-*`-Kennung der Entwicklerseite steht im Kopf (kein „fehlt“); im Kopf stehen zusätzlich `SPEC-483`, `SPEC-490`, `SPEC-491`, `SPEC-493`, die die Anwenderseite stützen | ja |
| F-9 (INFO) erklärter Verbraucher | der Satz nennt den Fall und verlinkt `komposition.md`; die Nr. 8 gilt nur mit Adapter, wie geschrieben | ja |

**2. Entwicklerseite gegen die Spezifikation, mindestens zehn Einträge gelesen.** Die Lastenheft-Kennungen sind gegen
den Eingangssatz („Technische Ausführung von …“) des jeweiligen `SPEC-*` gelesen:

| Eintrag | Seite nennt | Stelle sagt | Ergebnis |
|---|---|---|---|
| `RECALCULATION` | [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), `SPEC-004`, `SPEC-489` | `SPEC-489`: Ausführung von [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | stimmt |
| `CLEANUP` | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | `SPEC-402`: [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (c, g); `SPEC-443`: [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) | stimmt |
| `EVENT_PROCESSING`, `EVENT_DELIVERY` | [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | `SPEC-492`: Ausführung von [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) und [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung); Nr. 3 a) bzw. b) | stimmt |
| `PROCESS_STEP`, `PROCESS_WAKE` | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `SPEC-454`: Ausführung von [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | stimmt |
| `PROCESS_ABORT` | [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), `SPEC-005` Nr. 4 c) | `SPEC-005`: Ausführung von [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) und weiterem; Nr. 4 c) „Die Instanz geht nach `ABORTED`“ | stimmt (zweite Kennung am Satzumbruch nicht gelesen, siehe Grenzen) |
| `AUDIT_CHECKPOINT` | [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | `SPEC-222`: [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), Restore nach [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) | stimmt |
| `LIFECYCLE_DUE` | [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) | `SPEC-226`: [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) | stimmt |
| `TENANT_ERASURE` | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | `SPEC-301`: Ausführung von [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) | stimmt |
| `PRINCIPAL_LINK_EXPIRY` | [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | `SPEC-346`: [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis g) | stimmt |
| `SOURCE_RUN`, `SOURCE_HOLD_EXPIRY` | [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) | `SPEC-359`: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c), d); `SPEC-360`: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e), m) | stimmt |
| `ASSIGNMENT_DUE` | [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), `-39`, `-40`, `-42`, `-52`, `-06` | `SPEC-315`: [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen), Fristen aus `-39`, `-40`, `-42`; `SPEC-424`: [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | stimmt |
| `ROLE_RECALCULATION` | [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | `SPEC-308`: Ausführung von [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | stimmt |
| `PROVISIONING_ORDER` | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) | `SPEC-451`: Ausführung von [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), Zustände `SPEC-119` Nr. 3 | stimmt |
| `TARGET_DERIVATION` | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), `-06`, `-50` | `SPEC-408`: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) l), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), k), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) | stimmt |
| `INVENTORY_RUN`, `EXEMPTION_EXPIRY` | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) | `SPEC-363` und `SPEC-364`: [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) | stimmt |

Die Einleitung („zwei Driving Ports mit je `runDue(work, scope)`“,
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a))
folgt dem Kopf von `SPEC-486` und `SPEC-531`.
Die Zeile mit 128 Zeichen (Link ohne Leerzeichen) ist vom Gate als ein Wort über der Grenze ausgenommen.

**3. Suche nach neuen Widersprüchen durch die Nacharbeit.**

| Gegen | Prüfung | Ergebnis |
|---|---|---|
| `slice-020` (Verwerfen, `SPEC-004` l), `E2E-050`) | Die Seite beschreibt Verwerfen nicht; sie nennt `DISCARDED` „verworfen, endgültig; der Auftrag rechnet nie“ und „aus dieser Quarantäne holt ihn nur eine berechtigte, auditierte Entscheidung“. Gegen `SPEC-004` f), l) und den Abschnitt in `komposition.md` („Das Framework verwirft nie von selbst“; `DISCARDED` endgültig) | kein Widerspruch |
| `slice-022` (Restore, `SPEC-428` Nr. 3 d)) | `betrieb-restore.md` Zeilen 196, 221, 242 stützen „nutzt die Installation einen Broker“; die Seite behauptet nichts zu Restore, die Fälle „Merkmal fehlt nach Restore“ (`SPEC-492` Nr. 7 a)) liegen im verlinkten Abschnitt | kein Widerspruch |
| `slice-019` (Rückkehr, `SPEC-492` Nr. 7 e)) | Die Seite nennt die Rückkehr nur als Verweis „Eine Installation, die einen Broker nutzte, wieder ohne ihn“; Ziel `betrieb-messaging.md#zur-zustellung-im-prozess-zurückkehren` löst auf, Wirkungs- und Grenzsätze stehen dort | kein Widerspruch |
| Zähler und Verbraucher | `SPEC-492` Nr. 8 e) zählt auch den Broker-Verbraucher in `blf.events.delivery.failed`; der Satz der Seite („einen Verbraucher zu erreichen“) trägt das, ohne es auf den Prozess zu verengen | kein Widerspruch |
| „Mit Adapter gilt sie als versandt“ | `SPEC-402` Nr. 3 b), `SPEC-429`: `sentAt` erst mit Bestätigung des Brokers; ein Verbraucher setzt es nie (`SPEC-492` Nr. 8 b)) | stimmt |
| Neuberechnung „PENDING … auch nach einem Fehler“ | `SPEC-004` d); „Höchstzahl der Versuche“ `MAX_RECALC_ATTEMPTS`, e) | stimmt |

**4. Spezifikation, Lastenheft, Form.** `git diff 4066e27f..HEAD --stat -- spec/lastenheft.md`: leer. Die Spezifikation
und die Sicht haben in diesem Bereich Änderungen anderer Slices (mehrere Commits, darunter `slice-007`, `slice-030`,
`slice-089`); keiner trägt die Kennung `slice-023`, und die Commits des Slice (Dateiliste von `git log` zu den vier
Dateien) berühren kein `spec/`. `d-check`: 927 Dateien, 0 Befunde. Zeilen über 120 Zeichen:
je eine in der Entwicklerseite
(Zeile 97, 128 Zeichen) und im Plan (Zeile 128); beide ein einzelner Link ohne Leerzeichen, ausgenommen. Keine
`THR-`, `SEC-`, `E2E-`, ADR- oder Slice-Kennung im Anwendertext; die Commit-Nachrichten nennen `LH-*`-Kennungen und
keine `SPEC-*`/`ARC-*`. Plan §3 nennt drei Pfade; der Diff berührt diese und den Plan selbst, keine weitere Datei.

## Befunde

| # | Kat. | Befund | Rolle |
|---|---|---|---|
| L-1 | LOW | Plan §2: Die erste DoD-Zeile verlangt „je Auftragsart nach §1 die Zustände“; §1 führt fünf Auftragsarten, für zwei (Aktivierung, Zustellung) benennt die Spezifikation keine. Die Seite löst das ehrlich („keine Zustände“) und die Einleitung sagt es seit `c7bacbfd`; Plan §6 nennt die „es gibt nichts“-Aussage der Zustellung nicht, nur die dreier anderer Stellen. Die DoD-Zeile selbst wäre mit „wo keine benannt sind, sagt sie es“ genauer. Keine Folge für den Beleg | Planner (Wortlaut der DoD und §6) |
| I-1 | INFO | Der Anwenderseite fehlt die Angabe, dass `QUARANTINED` bei Provisionierungsaufträgen auch ohne Entscheidung nach `DISCARDED` gehen kann (Quellobjekt gelöscht); sie steht seit F-4 allein im verlinkten Absatz, wie gewollt. Keine Aktion | — |
| I-2 | INFO | `betrieb-messaging.md` Zeile 12 sagt unbedingt: „Ohne Adapter arbeitet das Framework mit einer persistenten lokalen Warteschlange.“ Das ist dieselbe Fehlerklasse wie F-1 (ohne die Bedingung „ohne Broker der Installation“), steht aber nicht im Diff, nicht in der Seite und nicht im verlinkten Abschnitt; der Satz widerspricht nicht, er lässt die Bedingung aus. Gehört, wenn überhaupt, in einen eigenen Anlass | Implementer der Messaging-Seite |
| I-3 | INFO | `docs/developer/` hat keinen Index; die Entwicklerseite hat nur den Verweis der Anwenderseite. Der Plan verlangt keinen | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md`, `spec/specification.md`, `spec/architecture.md` | durch diesen Slice unberührt, geprüft |
| Anwenderseite: Spec-, `THR-`, `SEC-`, `E2E-`, ADR-, Slice-, Wellen-Kennung | gesucht, nicht gefunden |
| Anwenderseite: Chronik („früher“, „seit“, „nicht mehr“), Ordnung von Paketversionen | gesucht, nicht gefunden |
| Anwenderseite: eine Sicht, Metrik oder Entscheidung, die die Spezifikation nicht führt | gesucht, nicht gefunden |
| Wiederholung der Handlung, Fehlercodes oder Schritte aus den verlinkten Abschnitten | gesucht, nicht gefunden (die sieben Zustandsnamen der Provisionierung stehen weiter, ohne Bedeutung) |
| Eintrag der beiden Ports ohne Zeile auf der Entwicklerseite; Eintrag auf der Seite ohne Zeile in den Tabellen | gesucht, nicht gefunden (27 von 27, Mengen gleich) |
| Anker, der nicht auflöst | gesucht, nicht gefunden (`d-check`) |
| Suppression, gelockerte Schwelle, Stempel von Hand | nicht berührt |
| Widerspruch zu `slice-019`, `slice-020`, `slice-022` | gesucht, nicht gefunden |

## Grenzen dieser Verifikation

- `make gates` und die Durchstiche sind nicht gefahren (nur Markdown; Docker nicht gestartet). Das Doku-Gate ist
  gefahren.
- Bei `PROCESS_ABORT` ist die zweite Lastenheft-Kennung
  ([LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete))
  am Satzumbruch des Eingangssatzes von `SPEC-005`
  nicht im Wortlaut gelesen; die Kette der übrigen Einträge trägt sie nicht.
- Die Bedeutung der Zustände der Provisionierung in `ziele-und-quellen.md` ist nicht gegen `SPEC-119` neu gelesen,
  sondern nur der Verweisanker und die Zustandsmenge.
- Kein anderer Mensch hat gelesen (Vorbehalt oben). Die Closure-Punkte der DoD sind offen und gehören der Closure.

## Summary

0 HIGH, 0 MEDIUM, 1 LOW, 3 INFO. Beide Liefer-Punkte der DoD sind bestätigt: Anwenderseite mit Zuständen je
Auftragsart, Zeigern auf die Handlung und den drei „es gibt nichts“-Aussagen, ohne Spec-Kennungen; Entwicklerseite mit
27 von 27 Einträgen und stimmenden Lastenheft- und Spezifikations-Kennungen. Die Funde F-1 bis F-9 des Reviews sind am
Text bestätigt, besonders F-1 (Zustellung im Prozess nur in einer Installation ohne Broker, gleichlautend in
`komposition.md`, `betrieb-messaging.md`, `betrieb-restore.md`). `make docs-check-host` ist grün; `make gates` ist
für diesen Markdown-Diff nicht verlangt. Offen: Closure-Notiz, Register, Ausgang der Risiken, drei Paarungen.
