# Review-Report: slice-558 — 2026-12-18 (Nachschau Prozesskern)

**Review-Art:** Nachschau zum Spec-Review nach MR-005, Liefer-Punkt 1 „Prozesskern“. Geprüft werden allein die
Korrekturen zu F-1 bis F-18 aus dem Bericht `2026-12-18-slice-558-spec-prozesskern.md`, gegen Lastenheft, die
ungeänderten Stellen der Spezifikation, die Sicht und die Form der ADRs, und die Widersprüche, die die Korrekturen neu
erzeugen.

**Gegenstand:** slice-558, Bereich `f80fb57f7..dd5ff2b71` auf dem Zweig `slice-558`, geprüft am Stand `dd5ff2b71`:
`b621d1e64` (Spezifikation: `SPEC-300` Nr. 5, `SPEC-441` Nr. 1 a) und Nr. 4 c), `SPEC-440` Nr. 6 b), `SPEC-386` Nr. 5,
`SPEC-366` Nr. 1 a), `SPEC-236` Nr. 5 und 5 c), `SPEC-391`, `SPEC-392`, `PERS-CT-25`, `SPEC-401` Nr. 1 e), `E2E-055`,
Historie), `846c9e290` ([ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md),
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), beide `Proposed`),
`dd5ff2b71` (Pläne slice-558 §3 und §6, slice-434, slice-528).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-18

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Vorbericht `2026-12-18-slice-558-spec-prozesskern.md` (F-1 bis F-18); slice-558 §3 „Planänderung 2026-12-18“ und §6
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) b), c), f) samt Kriterien
  „Boundary (Vertragsfälle)“ und „Negative (Objekt eines anderen Mandanten)“;
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) vollständig;
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) c)
- Ungeänderte Nachbarstellen: `SPEC-001`, `SPEC-004` b) und d), `SPEC-119` (Versuche), `SPEC-123`, `SPEC-213`,
  `SPEC-222` Nr. 5, `SPEC-241` Nr. 3 a), `SPEC-300` Nr. 6, `SPEC-304` Nr. 1, `SPEC-308` Nr. 5 b), `SPEC-310` Nr. 6,
  `SPEC-348` Nr. 11, `SPEC-359` Nr. 3 und 8, `SPEC-363` Nr. 2, `SPEC-382` Nr. 5, `SPEC-385` Nr. 6, `SPEC-386` Nr. 1
  bis 4 und 9, `SPEC-387` Nr. 7, `SPEC-401` Nr. 2 und 3 e), `SPEC-402` Nr. 5 bis 8, `SPEC-403` Nr. 2, `SPEC-408`
  Nr. 7 d), `SPEC-440` Nr. 2 d) und e), Nr. 3, `SPEC-441` Nr. 4 a) (2) und f), `SPEC-454` Nr. 3 c), `SPEC-483`,
  `SPEC-486`, `SPEC-489`, `SPEC-492` Nr. 3 d), `SPEC-531`, `SPEC-556` Nr. 2, `SPEC-654`; `spec/architecture.md`
  (`ARC-086`, Tabelle „Verträge zwischen den Modulen“)
- Pläne slice-297 und slice-528 am Stand `dd5ff2b71`; Code der drei Worker am Stand `dd5ff2b71` (allein für §6 F03)
- `AGENTS.md` (Hard Rules)

---

## Ausgang je Befund des Vorberichts

| Befund | Ausgang | Grund |
|---|---|---|
| F-1 | teilweise geschlossen | Lesen nach Kennung, Liste, Fehlercode, Audit und Log tragen jetzt die Antwort für eine nicht vorhandene Kennung. Offen ist die Seite: „zählt wie ein nicht lesbarer Treffer“ setzt in Seiten mit `restrictedToReadable` das Feld (N-1). |
| F-2 | geschlossen | `SPEC-386` Nr. 5 weist Zurückschreiben, zeitgesteuerte Übergänge und Aktivierung weder ab noch wiederholt sie; Nr. 9 a) (3) wiederholt allein bei nicht auswertbarem Modell, wie [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) es für asynchrone Verarbeitung zulässt. Restwortlaut in N-6, Wege ohne Handelnde am `ObjectWriter` in N-3. |
| F-3 | geschlossen | Der Wächter unterscheidet geführte Attribute mit und ohne Pseudonymisierung. |
| F-4 | geschlossen | Regel je meldender Operation; mit der Tabelle in `SPEC-440` Nr. 3 und `SPEC-401` Nr. 3 e) vereinbar (`UNIQUENESS_VIOLATED` aus `CREATE_OBJECT` ist `CommandRejected`). |
| F-5 | teilweise geschlossen | Für Principal und Verarbeitung bestimmt; für Schreibwege im Systemkontext ohne Principal und ohne Verarbeitung nicht (N-3, dieselbe Klasse). |
| F-6 | geschlossen | Nr. 4 ist als Lesart benannt, mit CR-Pfad. Die Begründung der Lesart trägt nicht vollständig (N-5). |
| F-7 | teilweise geschlossen | Die Folge für Bestand ohne Herkunft steht in den Konsequenzen. Der genannte Weg aus dem Altbestand ist so nicht gangbar und hebt `unknown` ohne Prüfung auf (N-2). |
| F-8 | geschlossen | `objectId` allein bei `UPDATE_OBJECT`. |
| F-9 | geschlossen | `SPEC-236` Nr. 5 und 5 c) verweisen auf Nr. 8. |
| F-10 | geschlossen | `SPEC-386` Nr. 5, `SPEC-391` und `SPEC-392` zählen wie `ENGINE_MAX_STEPS`; `SPEC-385` Nr. 6 verweist schon auf diese Zählung. |
| F-11 | geschlossen | `PERS-CT-25` führt `removeBlock`; der Tag steht in der DoD von slice-434. |
| F-12 | geschlossen | Die bedingten Sätze in slice-528 sind entfernt. |
| F-13 | geschlossen | `Schärft:` nennt `ARC-086` und die Tabelle der Sicht; die Folgepflicht nennt die Zeile; die Fitness Function verlangt von a-check nichts, was eine Importregel nicht sieht. |
| F-14 | teilweise geschlossen | Für `APPLY_COMMAND` und `E2E-055` geschlossen; für Objektbefehle aus einer Activity fehlt die Prüfstelle der neuen Pflicht (N-4). |
| F-15 | ohne Aktion | INFO, keine Aktion erwartet. |
| F-16 | geschlossen | Die Empfehlung nennt jetzt, dass ein `Error` den Faden beendet und nicht die JVM. Ihre Annahme (2) prüft N-7. |
| F-17 | geschlossen | Der Grund stützt sich auf [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute). |
| F-18 | geschlossen | Titel von slice-434 geändert. |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Wiederkehr der Klasse von F-1 („Spezifikation widerspricht dem Wortlaut des Lastenhefts ohne benannte Lesart“). Eine fremde Zeile „zählt wie ein nicht lesbarer Treffer“; in den Seiten mit `restrictedToReadable` (`SPEC-489` „Nicht erlaubte fehlen, dann ist `restrictedToReadable` wahr“, ebenso `SPEC-403` Nr. 2, `SPEC-483`, `SPEC-408`) setzt ein nicht lesbarer Treffer das Feld, und nach `SPEC-387` Nr. 7 a) zählt er gegen `POLICY_QUERY_SCAN_SIZE`. Liefert ein Adapter, der die Isolation verletzt, in A einen Auftrag aus B, sieht ein Aufrufer mit vollem Leserecht in A `restrictedToReadable` wahr bzw. eine frühere leere Seite mit `nextCursor` und erfährt so die Existenz eines Datensatzes außerhalb seines Mandanten, entgegen „kein Hinweis auf seine Existenz“ und `SPEC-300` Nr. 6 („weder … eine Anzahl noch eine Reihenfolge“). Verlangt ist die Abdeckung der ganzen Klasse: jedes Feld und jede Zählung einer Antwort, die ein übergangener Treffer beeinflusst. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c); `SPEC-300` Nr. 6 | `spec/specification.md` · „in einer Seite zählt sie wie ein nicht lesbarer Treffer (SPEC-441 Nr. 4 a) (2))“ (`SPEC-300` Nr. 5) | nein — kein Gate liest Spec gegen Lastenheft | Spezifikation widerspricht dem Wortlaut des Lastenhefts ohne benannte Lesart |
| N-2 | HIGH | Nr. 2 nimmt allein die `causes` der gelesenen Version, Nr. 3 schreibt an der Kantenmenge die `causes` der letzten Änderung fest. Ändert U das Attribut `a` von R zu eigenen Gunsten und schreibt danach V ein anderes Attribut von R (oder legt V in derselben Kantenmenge eine weitere Relation an), liest der Schritt `a` mit den Urhebern {V}; U bekommt die Rolle. Das widerspricht Nr. 4 („hängt nicht davon ab, wann die gelesene Änderung geschah“) und dem letzten Satz von [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) unter der Lesart der ADR. Derselbe Mechanismus macht den Weg aus dem Altbestand fail-open: Das Neuschreiben durch eine berechtigte Person ersetzt `unknown` durch diese Person, während die alten Werte stehen bleiben. Das ist die Wirkung, die die ADR der leeren Menge vorwirft. Zudem entsteht beim Schreiben gleicher Werte keine Version (`SPEC-440` Nr. 2 d)) und beim erneuten Anlegen einer bestehenden Relation keine Änderung (Nr. 2 e)). „Einmal neu schreiben“ verlangt also eine echte Änderung, bei einer Kante Entfernen und Anlegen mit ihren Folgen; die Konsequenzen nennen das nicht. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 4 | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Die Urheber eines gelesenen Objekts sind die `causes` der Herkunft der gelesenen Version.“; ebenso „schreibt die gelesenen Objekte bzw. Kantenmengen einmal neu, als berechtigte Person, die dann Urheber ist“ | nein — die Fitness Function fährt allein das Beispiel der Bedrohung | Urheber nur der letzten Änderung eines gelesenen Stands |
| N-3 | MEDIUM | Wiederkehr der Klasse von F-5 („Zugesagte Liste ohne Regel für das Einzelfeld, das sie speist“). `SPEC-440` Nr. 6 b) bestimmt den ersten Eintrag von `actors` allein für einen aufrufenden Principal und für eine Verarbeitung nach `SPEC-348` Nr. 11 und macht leeres `actors` zur verletzten Vorbedingung. Die Module schreiben über `ObjectWriter` (Nr. 6) auch im Systemkontext ohne Principal und ohne Verarbeitung: fällige Übergänge des Lebenszyklus (`SPEC-531` `LIFECYCLE_DUE`, Audit-`actor` `lifecycle-scheduler`), das Einschränkungsprotokoll bei der Initialisierung, Restore. `SPEC-386` Nr. 2 sagt „zeitgesteuerte Übergänge sind keine Handlung“. Liest ein Implementer daraus ein leeres `actors`, scheitert jeder fällige Austritt mit `IllegalArgumentException`. Setzt er den Systemakteur ein, ist der Weg ein „Befehl mit Handelnden“ nach `SPEC-386` Nr. 4 f). Für das Einschränkungsprotokoll, das Nr. 5 nicht ausnimmt, endet er dann ohne Prüfung mit `POLICY_UNAVAILABLE`, obwohl `SPEC-382` Nr. 5 h) ihn auch bei nicht auswertbarer Policy wirken lässt. Offen ist auch, ob die Urheber einer Verarbeitung als weitere Einträge stehen oder allein in `ActorRecord.causes` und `WriteContext.causes`. | `SPEC-123`; `SPEC-382` Nr. 5; [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md` · „Der erste Eintrag von `actors` ist der Handelnde des Aufrufs, der aufrufende Principal bzw. bei einer Verarbeitung der nach SPEC-348 Nr. 11“ (`SPEC-440` Nr. 6 b)) | nein | Zugesagte Liste ohne Regel für das Einzelfeld, das sie speist |
| N-4 | MEDIUM | `properties` ist „bei beiden Pflicht und nennt mindestens ein Attribut“, geprüft „bei der Übergabe“; geprüft werden auch unbekannte und berechnete Attribute und Typen „bei Übergabe und Aktivierung“. Ein Objektbefehl aus einer Activity (`ProcessCommand.fields` mit `properties.<attributeId>`, Nr. 1 e) (4)) durchläuft keine Übergabe. Für ihn sagt keine Stelle, was ohne ein Feld `properties.*`, mit einem unbekannten oder berechneten Attribut oder mit falschem Typ geschieht (`CommandRejected` mit welchem Code, `NO_EFFECT` oder gescheiterter Versuch). slice-297 übernimmt allein die Übergabeform. | Spec-Review Frage 1 und 4; `SPEC-401` Nr. 3 e) | `spec/specification.md` · „fehlt es oder ist es leer, ist das bei der Übergabe `PROCESS_DEFINITION_INVALID`“ (`SPEC-401` Nr. 1 e)) | nein | Pflicht ohne Prüfstelle auf einem zweiten Aufrufweg |
| N-5 | MEDIUM | Die Lesart in Nr. 4 stützt sich auf den Satz „das Ergebnis hängt … nicht davon ab, wann verarbeitet wird“ und schließt Option C deshalb als Ausweichlösung aus. Derselbe Absatz von [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) nimmt aus: „Nicht zugesagt ist ferner, dass vom Zeitpunkt der Verarbeitung unabhängig ist, ob … abgewiesen wird …, wenn … eine frühere eigene Änderung nicht auf eigene Vorteile geprüft wurde“. Das ist der Fall der Bedrohung. Zudem betrifft die Grenze am Auslöser den Zeitpunkt der gelesenen Änderung, nicht den der Verarbeitung. Die Lesart ist zulässig, aber nicht zwingend. Die Antwort des Operators zwischen B, C und CR stützt sich damit auf einen Grund, den der Wortlaut nicht trägt. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Option C ist dann keine Ausweichlösung, weil sie die Zeitunabhängigkeit verletzt“ | nein | Begründung einer Lesart übergeht die Ausnahme derselben Stelle |
| N-6 | LOW | Zwei Wortlautreste an der Korrektur zu F-2: (a) [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und `SPEC-382` Nr. 5 b) zählen den zeitgesteuerten Lauf einer führenden Quelle zu den zeitgesteuerten Übergängen, `SPEC-386` Nr. 5 führt „Änderung eines Laufs“ auf der abweisenden und „zeitgesteuerte Übergänge“ auf der ausgenommenen Seite. Der Lauf steht damit auf beiden Seiten. (b) `SPEC-386` Nr. 9 a) (4) sagt für das Zurückschreiben „Die Prüfung nach Nr. 4 f) gilt für sie wie sonst“, Nr. 5 jetzt „Für sie verlangt Nr. 4 f) die Prüfung im Befehl nicht“. Ohne Wirkung bei einer Umsetzung, die die Prüfung führt. | Maintainability | `spec/specification.md` · „(Befehl mit Handelnden, auch eines Prozesses, und Änderung eines Laufs)“ (`SPEC-386` Nr. 5) | nein | Zwei Aufzählungen derselben Regel überlappen |
| N-7 | MEDIUM | Die Empfehlung zu F03 sagt „Ein Fehler, der bei derselben Einheit wiederkehrt, endet über die gezählten Versuche in `QUARANTINED` bzw. `FAILED`, nicht in einer Schleife“. Annahme (2) trägt sie, und die Spezifikation widerlegt sie für benannte Arbeiten. `INVENTORY_RUN` hat weder Lease noch Versuche (`SPEC-363` Nr. 2: „endet erst mit Entfernen des Ziels oder Restore“). `EVENT_PROCESSING` und `EVENT_DELIVERY` wiederholen „ohne Höchstzahl“ (`SPEC-492` Nr. 3 d)). `AUDIT_CHECKPOINT` wiederholt je Versuch ohne Höchstzahl (`SPEC-222` Nr. 5). Für `RULE_ACTIVATION`, `ROLE_RECALCULATION` (`SPEC-308` Nr. 5 b)), `TENANT_ERASURE` (`SPEC-301` Nr. 5) und `REQUEST_EXECUTION` (`SPEC-310` Nr. 6) nennt die Stelle keinen Zähler, nur das Fortsetzen nach einem Abbruch. Bei der Provisionierung zählt eine abgelaufene Lease ohne schreibenden Aufruf gegen `PROVISIONING_MAX_READ_RETRIES` und nicht als Versuch (`SPEC-119`, Versuche a)). Zuständig: Architect vor der Vorlage an den Operator. | Maintainability | slice-558 §6 · „Ein Fehler, der bei derselben Einheit wiederkehrt, endet über die gezählten Versuche in `QUARANTINED` bzw. `FAILED`, nicht in einer Schleife.“ | nein | Empfehlung stützt sich auf eine Annahme, die die Spezifikation widerlegt |
| N-8 | INFO | `SPEC-300` Nr. 5 sagt das Verhalten „auch“ für einen eigenen Adapter zu, der die Isolation verletzt. Erkennbar ist für den Anwendungsfall allein eine gelieferte Zeile mit `tenantId`. Eine Zählung, ein `UNIQUENESS_VIOLATED` aus einem mandantenübergreifenden Index oder ein angenommenes `RelationStore.insert` auf ein fremdes Ziel sieht er nicht; diese Fälle hält allein der Vertragsfall nach [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) f) („Boundary (Vertragsfälle)“). Die Grenze ist nicht benannt. Zuständig: Architect mit N-1. | Maintainability | `spec/specification.md` · „auch ein eigener Adapter, der diese Pflicht verletzt“ (`SPEC-300` Nr. 5) | nein | Grenze einer Schutzzusage nicht benannt |

## Antwort zu den Annahmen der Empfehlung F03 (§6)

Gefragt war, ob jede Lease-Arbeit von `SPEC-486` und `SPEC-531` den Ablauf ihrer Lease als Versuch zählt.

| Arbeit | Ablauf zählt | Stelle |
|---|---|---|
| `RECALCULATION` | ja | `SPEC-004` b) und d): `attempts` vor der Verarbeitung per Compare-and-Set; „ein Auftrag, der den Worker jedes Mal abstürzen lässt, erreicht so `MAX_RECALC_ATTEMPTS`“ |
| `PROCESS_STEP`, `PROCESS_WAKE` | ja | `SPEC-454` Nr. 3 c): „Ein Absturz oder Ablauf zählt als gescheiterter Versuch“; der Prozess-Adapter zählt nicht selbst (Nr. 2) |
| `PROVISIONING_ORDER` | ja, aber nicht als Versuch | `SPEC-119` Versuche a): Ablauf ohne schreibenden Aufruf zählt gegen `PROVISIONING_MAX_READ_RETRIES` (`SPEC-210`); mit Aufruf als Versuch |
| `TARGET_DERIVATION` | ja, je Paar | `SPEC-408` Nr. 7 d) (5): Ablauf der Lease einer Gruppe leitet die Paare einzeln mit Höchstversuchen ab |
| `PSEUDONYMIZATION_RUN` | ja, mit Ausnahme | `SPEC-241` Nr. 3 a): wie Recalculation-Aufträge (`SPEC-213`, `SPEC-004`); die Ausnahme dort gilt allein dem Zwischenzustand der Umstellung |
| `SOURCE_RUN` | mittelbar | `SPEC-359` Nr. 3 und 8: Lease und Wiederholung nach `JOB_RETRY_POLICY` (`SPEC-213`, verweist auf `SPEC-004`); ein Probelauf führt keine Lease |
| `INVENTORY_RUN` | nein | `SPEC-363` Nr. 2: keine Lease, keine Versuche, beginnt von vorn; endet erst mit Entfernen des Ziels oder Restore |
| `EVENT_PROCESSING`, `EVENT_DELIVERY` | nein | `SPEC-492` Nr. 3 d): erneute Zustellung mit Backoff „ohne Höchstzahl“ |
| `AUDIT_CHECKPOINT` | nein | `SPEC-222` Nr. 5: je gescheitertem Versuch Log und Metrik, ohne Höchstzahl |
| `RULE_ACTIVATION`, `ROLE_RECALCULATION`, `TENANT_ERASURE`, `REQUEST_EXECUTION` | an der Stelle nicht genannt | Aktivierungsauftrag (`E2E-053`), `SPEC-308` Nr. 5 b), `SPEC-301` Nr. 5, `SPEC-310` Nr. 6: idempotent bzw. Fortsetzen nach Abbruch, kein Zähler |
| übrige Arbeiten beider Tabellen | nicht geprüft | Fällige Übergänge und Aufräumarbeiten; die gelesenen Abschnitte `SPEC-226`, `SPEC-315`, `SPEC-346`, `SPEC-364`, `SPEC-424` nennen keine Lease |

Annahme (2) hält damit für Neuberechnung, Prozessschritt, Neuableitung und Pseudonymisierungslauf, für die
Provisionierung über die lesenden Wiederholungen und für den Quellenlauf über den Verweis. Bei Bestandsaufnahme,
Ereigniszustellung und Prüfpunkt hält sie nicht, dort ist die Wiederholung ohne Ende festgelegt; bei vier weiteren
Arbeiten sagt die Stelle nichts (N-7). Annahme (1), die Überwachung jeder Einbettung, ist keine Aussage der
Spezifikation und bleibt Annahme. Die Angabe zum Code (die drei Worker fangen allein `RuntimeException`) ist am Stand
`dd5ff2b71` bestätigt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel (`spec/specification.md` samt Historie, `spec/architecture.md`, `spec/lastenheft.md`) | geprüft, ohne Befund: die geänderten Zeilen nennen keine ADR, keinen Slice, keine Welle und keinen Hash, auch nicht umschrieben; Lastenheft und Sicht unverändert |
| Historie | geprüft, ohne Befund: die neue Zeile vom 2026-12-18 nennt jede geänderte Stelle, `PERS-CT-25` und `E2E-055` eingeschlossen; die frühere Zeile bleibt als Protokoll stehen |
| `SPEC-441` Nr. 4 c) gegen `SPEC-440` Nr. 3, `SPEC-401` Nr. 3 e) und die Module über `ObjectWriter` | geprüft, ohne Befund: jeder Code steht an der Operation, die ihn meldet, und in der Codeliste der aufrufenden Port-Operation; der Prozessbefehl wird `CommandRejected` |
| `SPEC-300` Nr. 5 außer der Seite, `SPEC-441` Nr. 1 a) | geprüft, ohne Befund außer N-1 und N-8: Lesen nach Kennung nach Nr. 6, Liste ohne die Zeile, Log ohne Werte und Kennungen, Audit mit der Kennung des Aufrufers wie bei einer unbenutzten; die Prüfform hält slice-434 Nr. 17 |
| `SPEC-386` Nr. 5 gegen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | geprüft, ohne Befund außer N-3 und N-6: Zurückschreiben, zeitgesteuerte Übergänge und Aktivierung weder abgewiesen noch durch diesen Satz wiederholt; Notfallentzug und Schutzoperation schreiben Sperrdatensätze, keine Eingaben berechneter Attribute |
| `SPEC-366` Nr. 1 a), `SPEC-236` Nr. 5 und 5 c), `SPEC-391`, `SPEC-392`, `PERS-CT-25` | geprüft, ohne Befund |
| `SPEC-401` Nr. 1 e) und `E2E-055` | geprüft, ohne Befund außer N-4: `title` an beiden Typen deklariert, beide Objektbefehle von P2 mit `properties`, Orakel unverändert schlüssig |
| [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) | geprüft, ohne Befund: `ARC-086` und der Anker der Tabelle bestehen; Folgepflicht und Fitness Function stimmen mit dem, was a-check und die gemeinsame Matrix halten können; Status `Proposed`, Geschichte ergänzt |
| [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Form | geprüft, ohne Befund außer N-2 und N-5: Lesart markiert, CR-Pfad nach MR-006, Folge für Bestand ohne Herkunft und Kantenmengen ohne Träger benannt, Annahme durch den Operator ausdrücklich |
| Pläne slice-434, slice-528, slice-558 §3 | geprüft, ohne Befund: Tabelle von slice-434 folgt der Spezifikation, DoD trägt den Tag zu `removeBlock`; slice-528 ohne bedingte Reste; Planänderung nennt je Befund den Ausgang |
| Zeilenlänge und Verweise | geprüft mit `make docs-check-host` am Stand dieses Reports |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 4 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Spezifikation widerspricht dem Wortlaut des Lastenhefts ohne benannte Lesart
(Wiederkehr aus F-1) · Urheber nur der letzten Änderung eines gelesenen Stands · Zugesagte Liste ohne Regel für das
Einzelfeld, das sie speist (Wiederkehr aus F-5) · Pflicht ohne Prüfstelle auf einem zweiten Aufrufweg · Begründung
einer Lesart übergeht die Ausnahme derselben Stelle · Zwei Aufzählungen derselben Regel überlappen · Empfehlung stützt
sich auf eine Annahme, die die Spezifikation widerlegt · Grenze einer Schutzzusage nicht benannt

## Verdikt

**Merge-blockierend:** ja.

- N-1 blockiert nach der Regel für Spec-Reviews, weil es
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) widerspricht. Die Klasse
  kehrt aus F-1 wieder. Verlangt ist die Abdeckung aller Felder und Zählungen einer Antwort, die ein übergangener
  Treffer beeinflusst, nicht allein `restrictedToReadable`.
- N-2 blockiert die Vorlage von
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) an den Operator, nicht
  die Spec-Commits. Gebaut wird gegen die ADR erst nach ihrer Annahme. N-5 geht mit ihr.
- N-3 kehrt aus der Klasse von F-5 wieder. Verlangt ist eine Regel für jeden Schreibweg über `ObjectWriter`, auch im
  Systemkontext, nicht allein für die beiden genannten.
- N-4 zwingt slice-297 zu raten.
- N-7 betrifft eine Operator-Frage; die Empfehlung wird vor der Vorlage richtiggestellt oder nennt die Grenze.
- N-6 und N-8: Annahme oder Begründung durch den Architect.

**Übergabe:** Alle Befunde sind behebbar und gehen an den Architect von slice-558 (Rückkante Review → Spezifikation
bzw. ADR). Nach dieser Nachschau folgt keine weitere. Was in slice-558 nicht korrigiert wird, führt ein Slice in
`open/`, ein offenes HIGH in jedem Fall. Die **Finding-Klassen** gehen in die Closure-Notiz von slice-558 und von
dort in den Zähler. Zwei davon sind Wiederkehrer derselben Klasse. Dieser Report ersetzt keine Verifikation.
