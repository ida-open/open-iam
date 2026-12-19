# Review-Report: slice-558 — 2026-12-19 (Abgleich mit den Change Requests und Nachschau)

**Review-Art:** Spec-Review (MR-005) und Design-Review. Geprüft wird, ob die Änderungen des Zweigs `slice-558` den
neun angenommenen Change Requests unter `docs/plan/cr/` widersprechen; danach eine Nachschau der behobenen Befunde in
einer Runde. Unabhängiger Lauf in frischem Kontext. Blockierend ist allein ein Widerspruch zu ADR oder Lastenheft, ein
Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform; alles Übrige geht an den Verfasser oder einen
Folge-Slice.

**Gegenstand** (Zweig `slice-558`, Arbeitsbaum `open-iam-558`; keiner der Commits liegt auf `main`):

1. Erstbefund: der nicht angewandte Lastenheft-Patch 0.110.0 (`scratchpad/lh/lastenheft-bestaetigung.patch` im
   Scratchpad des Auftraggebers),
   [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md) und
   [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (`Accepted`),
   [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) und
   [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) (`Proposed`),
   die Spec-Sätze SPEC-125 g), SPEC-402 Nr. 7, SPEC-994 und SPEC-428 Nr. 8 sowie N-H1 (`5eb373c27`).
2. Nachschau: `a7685ccca` ([ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md),
   Abgrenzung zur Sicherheitssperre), `deb72682e`
   ([ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) und
   Spezifikation) und der Patch in seiner Fassung vom 2026-12-19 09:31.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) · **Modell:** claude-opus-5-5 · **Datum:**
2026-12-19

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

**Eingangs-Kontext:**

- die neun Change Requests unter `docs/plan/cr/` (Lastenheft 0.101.0 bis 0.109.1)
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0130](../plan/adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
  [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md),
  [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md)
- [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [`LH-FA-37`](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m),
  [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) a) bis i),
  [`LH-FA-62`](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [`LH-QA-15`](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)
- SPEC-061, SPEC-125, SPEC-301 Nr. 5, SPEC-402, SPEC-411, SPEC-428 Nr. 8, SPEC-557, SPEC-655, SPEC-982 bis SPEC-984
- `AGENTS.md` (Hard Rules)

---

## Erstbefund (Abgleich mit den Change Requests)

Je Change Request eine Zeile; (a) Widerspruch, (b) Wechselwirkung mit Präzisierungsbedarf, (c) ohne Bezug.

| Change Request | Ergebnis |
|---|---|
| Einschränkungen überdauern den Restore | (b) B1, (a) B2, (b) B3 |
| Ausweg bei ungültiger Angabe zum Auslöser | (b) B4 |
| Auslöser im Einschränkungsprotokoll | ohne Widerspruch |
| Reichweite des Notfallentzugs | (c) |
| Personen im Export | ohne Widerspruch |
| Fachdomänenunabhängige Provisionierung | (b) B5 |
| Dynamische BLF-Policy | ohne Widerspruch |
| Kryptografische Nachweise | (c) |
| Zeitweise nicht erreichbarer Schlüssel | (c) |

Keine Änderung des Zweigs hebt eine Zusage eines Change Requests auf.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| B1 | HIGH | Das Wiederanwenden des Einschränkungsprotokolls und der Vermerke schreibt Stände mit `OPERATION` und leeren Handelnden; ein im Verlustfenster handelnder Principal fehlt im Stand, fail-open gegen den neuen [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m). SPEC-402 Nr. 2 und Nr. 7 i) widersprechen einander. Dritter Fund derselben Klasse. | [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m), [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) | `spec/specification.md` SPEC-402 Nr. 2 · „sonst leer“ | ja — Einheitsfall je Art der Ablage | Wiederanwenden aus der Ablage ohne Urheber |
| B2 | HIGH | Ohne `RestoreNotice` und bei Aufteilung auf Prozesse nimmt ein Prozess ohne `open-iam-access` Aufträge auf, bevor ein anderer `ASSIGNMENT_END` angewendet hat. Bestand vor dem Zweig. | [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) und f) | SPEC-428 Nr. 8 · „Er wartet nicht darauf“ | ja — Initialisierungsfall | Bindung allein beim Löschprotokoll |
| B3 | MEDIUM | Ein einmal eingetragenes Modul bleibt im Modulverzeichnis ohne Weg zum Austragen; ein stillgelegtes Modul hält jede Mandantenlöschung auf. | [`LH-FA-37`](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) | SPEC-428 Nr. 8 a) · „Kein Weg entfernt einen Eintrag“ | ja — Löschlauf-Fall | Verzeichnis ohne Austragen |
| B4 | LOW | [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) und [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) regeln parallele Zwei-Personen-Wege; ohne Abgrenzungssatz liest sich die Bestätigung als Weg, eine Sperre mit ungültigem Auslöser zu klären. | [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) | Patch, [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) m) | nein — Wortlaut | Abgrenzung paralleler Zwei-Personen-Wege |
| B5 | HIGH | Die Typregel in SPEC-125 g) (8) verlangt `open-iam-*`-Module, sobald ein Typ `role`, `access_offer` oder `identity` heißt; eine BLF-Anwendung ohne IAM mit eigenem Typ dieses Namens scheitert an der Initialisierung. | [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework), Change Request „Fachdomänenunabhängige Provisionierung“, SPEC-061 | SPEC-125 g) (8) · „führt sie eines vom Typ `identity`“ | ja — Initialisierungsfall ohne IAM | IAM-Kennung als Bedingung im BLF-Kern |

## Nachschau (eine Runde)

### Ergebnis je Befund

| ID | Ergebnis | Beleg |
|---|---|---|
| B1 | behoben, Klasse vollständig | SPEC-402 Nr. 7 i) nennt alle drei Ports der Ablage abschließend: Löschprotokoll, Einschränkungsprotokoll, Vermerke jeder Kategorie. SPEC-655 schreibt über `DurableMarkArchive` und fällt damit unter „jeder Kategorie“. SPEC-402 Nr. 2 (`OPERATION`) und SPEC-984 Nr. 4 verweisen auf Nr. 7 i), ein neuer Re-Evaluierungs-Trigger hält die Liste. Die Nennung der Vertrauensstände wiederholt die Kategorien `TRUST_*`, ohne zu widersprechen. |
| B2 | behoben; dabei neu N-1 | SPEC-984 Nr. 1 a) und SPEC-428 Nr. 8 binden nach dem Verzeichnis und sind fail-closed bei fehlendem Modul, unlesbarem Verzeichnis und fehlendem `appliedOf`. Der Mechanismus legt aber IAM-Wissen in den Kern, siehe N-1. |
| B3 | behoben; dabei neu N-2 | `ModuleRegistry.deregister` ist fail-closed: Es läuft in einer Komposition mit dem Modul, liest dessen Tabellen über alle Mandanten unter ausschließlicher Sperre und liefert `IN_USE` bei einem Datensatz oder einer nicht lesbaren Tabelle; kein DDL. Die Grenze zu laufenden Prozessen ist benannt (N-3). |
| B4 | behoben | m) schließt mit dem Abgrenzungssatz, der nur `LH-*` nennt (Decken-Regel gewahrt). „Negative (Sicherheitssperre)“ hat Gegenprobe; [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 1 zählt die Angabe zum Auslöser nicht als Stand. |
| B5 | behoben an dieser Stelle; Klasse kehrt wieder (N-1) | SPEC-125 g) (8) und [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 streichen die Typregel. |

### Zu den Prüffragen

- **(a)** Auf Ebene der Zusage verträglich: Eine BLF ohne IAM führt keinen Eintrag im Einschränkungsprotokoll, und ihr
  Verzeichnis nennt `open-iam-identity` nie; sie braucht das Modul also nicht. Die Negativ-Konsequenz in einer
  IAM-Installation widerspricht keinem Change Request;
  [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) verlangt das Anwenden,
  bevor ein Prozess bedient, und kein `LH-*` sagt eine Aufteilung ohne `open-iam-identity` zu. Unverträglich ist der Weg
  dorthin, siehe N-1.
- **(b)** Ja, die Liste in SPEC-402 Nr. 7 i) ist vollständig: Die Ablage hat genau drei Ports (SPEC-411 Nr. 1,
  SPEC-982 Nr. 1), und „Vermerke jeder Kategorie“ deckt jede Kategorie des `MarkEntry`.
- **(c)** Ja, `deregister` ist fail-closed gegen Daten und gegen unlesbare Tabellen. Gegen einen laufenden Prozess, der
  das Modul bindet, ist es das nicht; das ist als Grenze mit Betreiberanleitung benannt (N-3).
- **(d)** Ein neuer Widerspruch: N-1 gegen
  [`LH-QA-15`](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
  [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  über SPEC-061; er berührt den Change Request „Fachdomänenunabhängige Provisionierung“ nur mittelbar. Gegen die übrigen
  Change Requests entsteht keiner. Die Zusagen d) und f) zum Restore sind mit B2 erst jetzt gedeckt,
  [`LH-FA-37`](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) mit B3.

### Neue Findings der Nachschau

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | Die Initialisierung des generischen Kerns bestimmt ausstehende Einträge mit `appliedOf` des Vertrags `IamRestrictionLedger` aus `open-iam-api` und entscheidet nach dem Artefaktnamen `open-iam-identity`. Ebenso hängt die Pflicht des Ports in `blf-api` am Namen `open-iam-identity`, und [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 6 legt beides fest. Dieselbe Klasse wie B5. | SPEC-061, [`LH-QA-15`](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | SPEC-984 Nr. 1 a) · „bestimmt die Initialisierung je Mandant … mit `appliedOf`“; SPEC-982 Nr. 1 · „das Modulverzeichnis `open-iam-identity` nennt“; [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 6 | ja — `make architecture-check` für eine Kante `blf-engine` → `open-iam-api`; für den Namen nur Review | IAM-Kennung als Bedingung im BLF-Kern |
| N-2 | MEDIUM | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 sagt weiter „kein Weg entfernt einen Eintrag“ und „jedes Modul, das je Daten schreiben konnte“; das widerspricht Nr. 7 und dem Satz „bis es nach 7 ausgetragen ist“ im selben Absatz. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7, SPEC-428 Nr. 8 a) | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 · „kein Weg entfernt einen Eintrag“ | nein — Wortlaut | Restsatz nach Änderung einer Entscheidung |
| N-3 | LOW | Läuft beim Austragen ein Prozess mit dem Modul weiter und schreibt danach, nennt das Verzeichnis das Modul nicht mehr. Ein Löschlauf ohne das Modul erkennt dessen Daten dann nicht. Gehalten ist das allein durch die Betreiberanleitung. | [`LH-FA-37`](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c), [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | SPEC-428 Nr. 8 b) · „Grenze: Ob ein anderer laufender Prozess das Modul bindet, prüft der Lauf nicht“ | nein — Betriebsfehler | benannte Grenze ohne technische Sperre |
| N-4 | LOW | Das Negativ in [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) nennt „in einem Mandanten mit Einträgen“. Die Initialisierung scheitert aber je Prozess: Ein einziger Mandant mit Einträgen genügt, und die Einträge bleiben bis zum Löschen des Mandanten in der Ablage. Faktisch bindet damit jeder Prozess einer IAM-Installation `open-iam-identity`. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Konsequenzen | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) · „In einem Mandanten mit Einträgen im Einschränkungsprotokoll bindet jeder Prozess“ | nein — Wortlaut | Reichweite eines Negativs untertrieben |

**Klasse „IAM-Kennung als Bedingung im BLF-Kern“** (Regel seit slice-330): B5 hat eine Stelle behoben, `deb72682e` legt
zwei neue an. Verlangt ist die Abdeckung der Klasse, keine Einzelkorrektur. Dazu gehören SPEC-984 Nr. 1 a), SPEC-982 Nr.
1 und [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 6.
Ebenso gehören dazu die schon bestehenden Bedingungen „sobald der Typ `identity` registriert ist“ für Ports in `blf-api`
(SPEC-411 Nr. 1, SPEC-982 Nr. 1) und für `open-iam-access` (SPEC-983 Nr. 1).

**Vorschläge** (nicht bindend):

- Zu N-1: Der Teilnehmer meldet über `MutationParticipant`, ob für den Mandanten ein Eintrag aussteht. Der Kern
  bewertet allein generisch: Ist der Port der Ablage gebunden und listet er Einträge des Mandanten, und beantwortet kein
  gebundener Teilnehmer die Frage, gilt jeder Eintrag als ausstehend. Den Port verlangt der Kern, sobald das Verzeichnis
  ein Modul nennt, das sich beim Eintragen als Führer des Einschränkungsprotokolls ausweist; das wäre eine Spalte in
  `blf_installation_module` statt eines Artefaktnamens. Die IAM-Namen dürfen in ADR und Spezifikation als Beispiel
  stehen, nicht als Bedingung des Kerns.
- Zu N-2: In Nr. 3 „kein Weg entfernt einen Eintrag“ ersetzen durch „einen Eintrag entfernt allein das Austragen
  nach 7“.
- Zu N-3: Eine Initialisierung mit dem Modul hält eine geteilte Sperre auf seiner Zeile, solange der Prozess läuft;
  oder das Austragen verlangt, dass die Zeile seit einer Frist von keiner Initialisierung bestätigt wurde. Folge-Slice
  genügt.
- Zu N-4: „In einer Installation mit einem Mandanten mit Einträgen“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel im Patch 0.110.0 (m), Kriterien, Glossar, Historie) | geprüft, ohne Befund — nur `LH-*`, die Historie nennt die Änderung ohne Slice oder ADR |
| Prüfform der neuen Kriterien in [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) | geprüft, ohne Befund — jedes Negative hat Gegenprobe |
| SPEC-402 Nr. 2 gegen Nr. 7 i) | geprüft, ohne Befund |
| SPEC-301 Nr. 5 b) gegen SPEC-428 Nr. 8 b) | geprüft, ohne Befund |
| [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nachweis-Tabelle für 5 bis 7 | geprüft, ohne Befund — je Entscheidung ein Fall mit rotem Gegenstück |
| [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 1 gegen [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) und Patch m) | geprüft, ohne Befund |
| Relationsarten eines Moduls beim Austragen (Tabellen außerhalb seiner Schemadeklaration) | nicht geprüft |

## Summary

B1, B2, B4 und B5 sind behoben, B3 ebenfalls. Die Klasse von B1 ist vollständig abgedeckt. N-1 ist ein Widerspruch zu
[`LH-QA-15`](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
[`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) über
SPEC-061; er steht in
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 6 als
Entscheidung und blockiert deshalb deren Annahme, weil eine `Accepted`-ADR nicht mehr geändert wird. N-2 ist ein Satz
und gehört in dieselbe Korrektur.

**Verdikt:**

- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) ist in der
  Fassung `deb72682e` nicht annahmefähig. Annahmefähig wird sie, wenn Nr. 6 die Bindung generisch fasst (N-1, Klasse
  vollständig) und Nr. 3 berichtigt ist (N-2).
- Der Patch 0.110.0 ist freigabefähig; er hat keinen blockierenden Befund, und B1, an dem er hing, ist behoben.
- N-3 und N-4 gehen an den Verfasser oder einen Folge-Slice.

## Gezielte Prüfung von N-1 bis N-4 (`81f17f241`)

Eine Runde, ohne Gates. Gegenstand: SPEC-984 Nr. 1 a), SPEC-428 Nr. 1 (`keepsRestrictionLog`, `restrictionLogPending`)
und Nr. 8 a) (`keeps_restriction_log`), SPEC-982 Nr. 1, SPEC-411 Nr. 1, SPEC-983 Nr. 1, SPEC-366 Nr. 1 sowie
[ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3, Nr. 6,
Negativ, Grenze und der neue Kernfall.

### Ergebnis je Finding

| ID | Ergebnis | Beleg |
|---|---|---|
| N-1 | behoben im Kern; Klasse in der Spezifikation nicht vollständig (N-5) | SPEC-984 Nr. 1 a) fragt allein `keepsRestrictionLog` und `restrictionLogPending` und liest `keeps_restriction_log`; die IAM-Namen stehen nur noch als Beschreibung des führenden Teilnehmers. SPEC-411, SPEC-982, SPEC-983 und SPEC-366 stellen auf `requiredPorts` um. ADR Nr. 6 ist generisch, der Kernfall ist rot unter „Kern prüft einen Modul- oder Typnamen“. |
| N-2 | behoben | ADR Nr. 3: „einen Eintrag entfernt allein das Austragen nach 7“. |
| N-3 | als Grenze mit Träger benannt, technische Sperre offen | Neuer Re-Evaluierungs-Trigger; die offene Sperre braucht einen Slice in `open/` (Folge, nicht blockierend). |
| N-4 | behoben | Negativ und Alternative I lauten je Installation. |

### Zu den Prüffragen

- **Kern frei von IAM-Namen:** ja, in SPEC-984 Nr. 1 a), SPEC-428 Nr. 1 und Nr. 8 a). **Klasse vollständig:** nein,
  siehe N-5.
- **Fail-closed:** ja. Ist `keeps_restriction_log` gesetzt und fehlt der führende Teilnehmer, ist der Port nach
  SPEC-982 Nr. 1 Pflicht. Ist er gebunden und führt Einträge, beantwortet niemand `restrictionLogPending`; jeder
  Eintrag gilt als ausstehend, das Verzeichnis nennt das führende Modul, und die Initialisierung endet mit
  `PORT_NOT_CONFIGURED`. Ist der Port nicht gebunden, endet sie ebenso. Die Spalte fällt nicht still zurück: Gesetzt
  wird sie bei der ersten Initialisierung des Moduls, also vor jedem seiner Datensätze und Einträge; entfernt wird sie
  allein mit dem Austragen, das leere Tabellen verlangt. Ein Restore auf einen Stand ohne Spalte ist ein Stand ohne
  Daten des Moduls, an dem ein Eintrag nichts mehr beenden kann.
- **Neuer Widerspruch zu einem Change Request oder zum Lastenheft:** keiner.
  [`LH-QA-15`](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene) und
  [`LH-FA-09`](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  sind im Kern gehalten, [`LH-FA-55`](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d) und
  f) bleiben gedeckt. Die zwei neuen Operationen von `InitializationParticipant` haben einen festgelegten Wert für
  unbeteiligte Teilnehmer; vor dem ersten Release ist das keine inkompatible Änderung.

### Neue Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-5 | MEDIUM | SPEC-362 Nr. 5 macht `DurableMarkLedger` weiter über „Ist der Typ `identity` registriert, ist er für `open-iam-provisioning` Pflicht“ zur Pflicht, ohne `requiredPorts`; dieselbe Form hat SPEC-983 Nr. 1 umgestellt bekommen. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 6 | `spec/specification.md` SPEC-362 Nr. 5 · „Ist der Typ `identity` registriert, ist er für `open-iam-provisioning` Pflicht“ | nein — Wortlaut | IAM-Kennung als Bedingung im BLF-Kern |
| N-6 | MEDIUM | Welche Ports `requiredPorts` der IAM-Teilnehmer nennt, steht nirgends als Festlegung; SPEC-411 und SPEC-982 verweisen dafür auf SPEC-341 Nr. 1, das keinen Ablage-Port nennt. Die Pflicht von `DurableMarkArchive` und `RestrictionLogArchive` hängt damit an einer Aussage ohne Ort. | [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 6 | SPEC-411 Nr. 1 · „so der von `open-iam-identity` (SPEC-341 Nr. 1)“ | ja — Initialisierungsfall „`open-iam-identity` ohne Ablage-Port: `PORT_NOT_CONFIGURED`“ | Pflicht ohne festgelegten Träger |

**Klasse „IAM-Kennung als Bedingung im BLF-Kern“:** Mit N-5 ist sie bis auf SPEC-362 Nr. 5 abgedeckt; sonst findet
die Suche nach „Typ `identity` registriert“ nur Stellen, die die Pflicht an `requiredPorts` übergeben.

**Vorschläge:** Zu N-5 denselben Satz wie in SPEC-983 Nr. 1. Zu N-6 in SPEC-366 Nr. 1 oder SPEC-341 Nr. 1 die Menge
`requiredPorts` je IAM-Teilnehmer abschließend nennen und die Verweise in SPEC-411 und SPEC-982 dorthin richten.

### Verdikt der gezielten Prüfung

- [ADR-0132](../plan/adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) ist in der
  Fassung `81f17f241` annahmefähig. N-5 und N-6 sind Spec-Sätze ohne Widerspruch zur Entscheidung; sie gehören vor die
  Annahme in die Spezifikation oder an den Verfasser, blockieren die ADR aber nicht.
- Offener Folgepunkt: die technische Sperre des Austragens (N-3) als Slice in `open/`.
