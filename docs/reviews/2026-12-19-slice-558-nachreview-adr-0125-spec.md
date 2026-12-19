# Review-Report: slice-558 — 2026-12-19 (Nachreview der Spec-Sätze zu ADR-0125)

**Review-Art:** Spec-Review (MR-005) der Sätze, die
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) nach ihrer Annahme in
Spezifikation und Sicht trägt. Unabhängiger Lauf in frischem Kontext, eine Runde. Blockierend sind nach dem
Adaptions-Block der Rolle allein ein Widerspruch zu ADR oder Lastenheft, ein Verstoß gegen die Decken-Regel und eine
Zusage ohne Prüfform; alles Übrige geht an den Verfasser oder einen Folge-Slice.

**Gegenstand:** Commit `fd5f7a0d4` auf dem Zweig `slice-558` (liegt nicht auf `main`), gelesen mit `git show`
und am Stand dieses Commits (`git show fd5f7a0d4:<pfad>`): `spec/specification.md`, `spec/architecture.md`
(ARC-004), §3 F01/F02 und §6 von slice-558, slice-061. Ungesicherte Änderungen des parallelen Laufs zu
[ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) im Arbeitsbaum sind nicht Gegenstand.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-19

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

- slice-558 §3 (F01, F02) und §6 (Frage 3, Präzisierung beim Schreiben, akzeptiertes Negativ der Form); slice-061
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (`Accepted`),
  Entscheidung Nr. 1 bis 6, Abläufe A-2, A-2', A-3, W-5, Fitness Function und `Schärft:`;
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md),
  [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)
- Spezifikation: SPEC-402 Nr. 1 bis 9; SPEC-004 j), l); SPEC-124; SPEC-125; SPEC-309 Nr. 3; SPEC-340 Nr. 1, 5, 6;
  SPEC-341 Nr. 1 c); SPEC-386 Nr. 8, 9; SPEC-401 Nr. 1 bis 4; SPEC-424 Nr. 2; SPEC-440 Nr. 2, 3, 5, 6;
  SPEC-441 Nr. 4, 9, 10; SPEC-446 Nr. 1; SPEC-462 Nr. 2, 3; SPEC-255 Nr. 4; SPEC-545 Anm. 12 und
  „Bereiche der Vertragskennungen“; SEC-53, THR-046; Sicht ARC-004
- `AGENTS.md` §3 (Hard Rules)

---

## Findings

Form je Finding nach dem §Output-Schema des Skills, als Liste statt Tabelle, damit keine Zeile 120 Zeichen
überschreitet.

### R-1 — HIGH (blockierend: Widerspruch zur ADR, fail-open)

- **Befund:** Ein Träger entsteht mit dem ersten `unite` bzw. der ersten Schreibung allein aus deren `causes`;
  die Ersatzmenge nach SPEC-402 Nr. 7 h) (`$id` des Objekts bzw. der Identität) gilt nur beim Lesen eines
  *fehlenden* Trägers und geht beim Anlegen nicht ein. Nach der Einrichtung (j)) trägt allein `$id` `unknown`:
  Hat U vor der Einrichtung `wunschrolle = R` an der eigenen Identität gesetzt (oder sich über `x_abteilung`
  angehängt) und schreibt X danach denselben Wert (ohne Version) bzw. legt eine weitere Relation dieser Art an,
  lautet die Menge {X}, ohne `unknown`; eine Instanz, die den Stand liest, weist U die Rolle R zu. Nach der ADR
  Nr. 2 und Nr. 6 e) ist die Menge `unknown` ∪ {X}, und die Instanz darf allein entziehen. Dieselbe Lücke trifft
  Kantenmengen und Zuweisungslagen, und an Objekten nach der Einrichtung fehlen einer Position, die die Anlage nicht
  nennt, die `causes` der Anlage, die SPEC-402 Nr. 7 b) als Anfang der Menge zusagt.
- **Quelle:** [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 2
  und Nr. 6 e); [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) („gewinnt sie auch dann
  nicht“)
- **Pfad:** `spec/specification.md` · „`unite` legt den Träger an oder vereinigt ihn“ (SPEC-441 Nr. 4 g) (1)),
  gegen „Sie beginnt mit den `causes` der Anlage des Objekts“ (SPEC-402 Nr. 7 b)) und „Fehlt der Träger einer
  Position oder Kantenmenge, gilt die Menge von `$id`“ (Nr. 7 h))
- **Verifizierbar:** ja — Fall: Bestandsobjekt nach der Einrichtung, erste Schreibung einer Position mit gleichem
  Wert bzw. erste Relation der Art, danach liest eine Instanz den Stand; erwartet allein Entzug. Weder `PERS-CT-29`
  noch `SEC-53` noch die Fitness Function der ADR führen diesen Fall.
- **Klasse:** Urheber eines gelesenen Stands gehen verloren — dieselbe Klasse, die nach dem Kontext der ADR schon
  vier Prüfrunden fanden. Verlangt ist ihre vollständige Abdeckung, nicht die Einzelkorrektur: jeder Weg, der einen
  Träger *anlegt* (`ObjectStore.insert`/`update`, `RelationStore.insert`/`delete`, `unite` aus `ObjectWriter`,
  SPEC-004 j), `DormantRelationWriter`, Zuweisungsschranke), für Position, Kantenmenge und Zuweisungslage.
  Zugleich: Ausnahme, die nicht an der allgemeinen Regel steht (Ersatz allein beim Lesen, nicht beim Anlegen).

### R-2 — MEDIUM (blockierend: Zusage ohne Prüfform)

- **Befund:** Mehrere Zusagen haben keinen benannten Fall mit roter Mutation, obwohl die Fitness Function der ADR
  sie verlangt: (a) Vereinigung in die Kantenmenge bei `NO_EFFECT` eines Anlegens oder Entfernens (SPEC-440 Nr. 6 k));
  `PERS-CT-29` prüft allein die Speicher, die `NO_EFFECT` nie sehen. (b) Vereinigung durch die Zuweisungsschranke
  „auch ohne Wirkung“ (SPEC-309 Nr. 3 k)). (c) `DormantRelationWriter` mit `RENEW`, beim Austritt und beim Ende
  ohne Bestätigung; `SEC-53` nennt allein „angelegt, bestätigt und entfernt“, und der „Vertragsfall“ in SPEC-340
  Nr. 1 hat keine Kennung. (d) Mengen der geprüften Kantenmenge (`max`) und von `$id` bei `CREATE_RELATION` und
  `REPLACE_RELATION`: Hat U die eigene Relation einer Art mit `max` 1 entfernt und legt danach ein Prozess für U
  eine neue an, bleibt die Mutation „Handler vereinigt die geprüfte Kantenmenge nicht“ grün. (e) Ersatz nach Nr. 7 h)
  für ein Objekt nach der Einrichtung (`$id`) und das Upgrade nach j) (`CAUSES_UNKNOWN` je Mandant, Metrik einmal).
- **Quelle:** [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  Fitness Function (Zeilen „Port-Contract-Fall, W-4“, „Fall W-6“); slice-061 DoD („je rot unter den Mutationen der
  Fitness Function“)
- **Pfad:** `spec/specification.md` · „`SEC-53` (SPEC-057) mit Durchstich- und Einheitsfällen, je mit roter
  Mutation“ (SPEC-402 Nr. 7 l)); „Ein Vertragsfall prüft jede Art der Änderung, auch das Entfernen“ (SPEC-340 Nr. 1)
- **Verifizierbar:** ja — Mutationsprobe je Stelle (a) bis (e) auf dem Stand des Baus von slice-061
- **Klasse:** Tragende Stelle ohne Fall

### R-3 — MEDIUM

- **Befund:** `PERS-CT-29` steht allein im Fließtext von SPEC-441 Nr. 4 g) (5). Eine Berichtskennung ist nach
  Anm. 12 Nr. 1 a) und Nr. 2 b) nur in der ersten Spalte einer Tabelle oder über die Tabelle der Bereiche
  definiert; der Vertragsbericht ergibt so `vertrag-kennung-nicht-definiert`, der Fall zählt in der Matrix nicht,
  und die DoD von slice-061 („`make spec-abdeckung` endet mit Exit 0“) ist mit dieser Form nicht erreichbar. Die
  Rückverfolgbarkeit zur Anforderung der Port-Contracts nennt weiter „`PERS-CT-01` bis `PERS-CT-28`“.
  `StandCauseStore` ist ein eigener
  Port, der Fall läuft aber unter den `portId` zweier anderer, und die Liste in SPEC-441 Nr. 9, an der die
  Isolationsfälle nach SPEC-304 Nr. 1 hängen, nennt ihn nicht. Antwort auf die gestellte Frage: Der Ort der Sätze in
  SPEC-402 Nr. 7 trägt (I-2); der Ort von `PERS-CT-29` trägt nicht.
- **Quelle:** SPEC-545 (Anm. 12 Nr. 1 a), Nr. 2 b)); SPEC-441 Nr. 9 und Nr. 10 c); slice-061 DoD
- **Pfad:** `spec/specification.md` · „Nachweis: Vertragsfall `PERS-CT-29` (SPEC-078; `portId` `object-store` und
  `relation-store`)“ (SPEC-441 Nr. 4 g) (5))
- **Verifizierbar:** ja — `make spec-abdeckung` nach dem ersten Bericht mit `PERS-CT-29`
- **Klasse:** Kennung, die nicht ankommt

### R-4 — MEDIUM

- **Befund:** SPEC-446 Nr. 1 sagt zu, dass jeder Datensatz der Installation über genau einen Port geht, und führt
  die Herkunft je Objektversion als eigene Zeile; die Urhebermengen der Stände fehlen dort, und für den
  Einrichtungsstand nach SPEC-402 Nr. 7 j) („hält je Typ die Attribute und Relationsarten … fest“) nennt keine Stelle
  Datensatz, Port oder Modul. Ein Bau erfindet so den Ort des Einrichtungsstands; ein eigener Persistenzadapter nach
  SPEC-299 sieht in der geschlossenen Liste nicht, dass er den Träger umsetzen muss. SPEC-446 steht nicht im
  `Schärft:` der ADR.
- **Quelle:** SPEC-446 Nr. 1;
  [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6 b), e)
- **Pfad:** `spec/specification.md` · „Jeder Datensatz, den die Abschnitte dieser Spezifikation für die Datenhaltung
  der Installation verlangen, geht über genau einen Port“ (SPEC-446 Nr. 1); „(Einrichtungsstand)“ (SPEC-402 Nr. 7 j))
- **Verifizierbar:** nein — Lesen der Liste gegen SPEC-441 Nr. 4 g) und SPEC-402 Nr. 7 j)
- **Klasse:** Schärft-Feld deckt bewegte Stellen nicht; Handlung ohne Port

### R-5 — MEDIUM

- **Befund:** SPEC-402 Nr. 7 f) ordnet die Prüfungen eines Befehls abschließend zu (gelesene Stände oder Ausnahme
  (1) bis (4)); SPEC-401 Nr. 2 nennt als Bedingungen eines Befehls außerdem `MutationGuard` mit der Zugriffsschranke
  und den Verantwortlichen eines Zielobjekts (SPEC-424 Nr. 2 b) bis e): Angebot mit `approvalRequired`,
  `identityKinds`, `maxAccessDays`, bestehender oder vorgemerkter Zugriff) und den Antrag samt Funktionstrennung
  (SPEC-310 Nr. 3). Diese stehen in keiner der beiden Gruppen; das Angebot ist kein Katalog nach (2), obwohl seine
  Änderung ebenso zwei Personen freigeben. Zwei Bauten können sie verschieden behandeln (als Stand mit Menge oder
  als Ausnahme). Der Re-Evaluierungs-Trigger der ADR („ein Befehl prüft einen Zustand außerhalb von Nr. 1 und der
  Ausnahme in Nr. 5 c)“) liegt damit schon bei der Annahme vor; die Lücke steht wortgleich in der ADR, die Sätze
  geben sie treu wieder. Zuständig: Architect.
- **Quelle:** [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 5 c)
  und Re-Evaluierungs-Trigger; SPEC-401 Nr. 2
- **Pfad:** `spec/specification.md` · „Ausgenommen sind Prüfungen, die keinen Stand nach a) lesen, je mit ihrem
  Grund“ (SPEC-402 Nr. 7 f))
- **Verifizierbar:** nein — Abgleich der Bedingungsliste von SPEC-401 Nr. 2 gegen Nr. 7 f)
- **Klasse:** Quantor enger als die Grundmenge (Vollständige Zuordnung)

### R-6 — LOW

- **Befund:** Nr. 7 f) verweist für die Zuweisungslage der genannten Rolle auf SPEC-309 Nr. 3 a); a) ist die
  Serialisierung je Person, die Lage der Rolle liest e) — so nennt es SPEC-309 Nr. 3 k) selbst („die e) und g) …
  lesen“). Der Fehler steht schon in der ADR, Nr. 5 c).
- **Quelle:** Maintainability
- **Pfad:** `spec/specification.md` · „an jeder Identität der Person (SPEC-309 Nr. 3 a) und“ (SPEC-402 Nr. 7 f))
- **Verifizierbar:** nein
- **Klasse:** Verweis, der nicht ankommt

### R-7 — LOW

- **Befund:** slice-061 §3 ordnet die Zuweisungsschranke `open-iam-identity` zu; SPEC-309 legt sie in
  `open-iam-access`, das in der Tabelle fehlt.
- **Quelle:** SPEC-309 (Kopf: „im Modul `open-iam-access`“)
- **Pfad:** slice-061 · „`open-iam-identity` (`DormantRelationWriter`, Zuweisungsschranke)“ (§3)
- **Verifizierbar:** nein
- **Klasse:** falsches Modul im Plan

### I-1 — INFO

- **Befund:** Die Abweichung in Nr. 7 h) trägt: Eine Schemaversion wird mit der Initialisierung wirksam
  (SPEC-255 Nr. 4), eine Transaktion „die diese Schemaversion aktiviert“ (ADR Nr. 6 b)) gibt es nicht. An
  Bestandsobjekten gilt `OPERATION` ohne Handelnde wie in der ADR; an einem später angelegten Objekt gilt die Menge
  seines `$id`, also mindestens die Urheber der Anlage, strenger als die ADR und damit fail-closed. Eine Bestätigung
  des Operators hält §6 nicht fest; der Fall fehlt (R-2 (e)). Zuständig: Operator.
- **Quelle:** [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6 b)
- **Pfad:** `spec/specification.md` · „gilt an einem Objekt, das bei der Einrichtung bestand,“ (SPEC-402 Nr. 7 h))
- **Verifizierbar:** nein
- **Klasse:** —

### I-2 — INFO

- **Befund:** Die Sätze als Absatz mit a) bis l) unter SPEC-402 Nr. 7 liegen im `Schärft:`, jede Stelle ist nach
  Anm. 12 Nr. 1 c) (3) als `SPEC-402 Nr. 7 e)` adressierbar, und keine Stelle außerhalb des Felds wurde bewegt.
  Kosten: Nr. 7 heißt „Felder“ und trägt nun eine Regel über Lesen und Schreiben.
- **Quelle:** Maintainability
- **Pfad:** `spec/specification.md` · „**Urhebermengen gelesener Stände**“ (SPEC-402 Nr. 7)
- **Verifizierbar:** nein
- **Klasse:** —

### I-3 — INFO

- **Befund:** Die ADR setzt in Nr. 6 d) die Durchsetzung „am Port“; `DormantRelationWriter` ist eine Stelle in
  `open-iam-identity`, kein Port in `blf-api`, und „allein über“ ihn sowie die Vereinigung in der Schranke hält kein
  Gate, sondern Fall und Review. Zuständig: Planner von slice-061.
- **Quelle:** [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) Nr. 6 d)
- **Pfad:** `spec/specification.md` · „Ein Eintrag der Art `RELATION` entsteht, erneuert sich und entfällt allein
  über“ (SPEC-340 Nr. 1)
- **Verifizierbar:** nein
- **Klasse:** —

## Negativbefunde

- **Fortpflanzung auf jedem Weg (ADR Nr. 3), außer R-1:** geprüft, ohne Befund. Command, Lauf, Übergang, Löschen
  nach c) (1); Zurückschreiben samt nicht gewähltem Zweig und `UndeterminedValue` nach c) (2) und SPEC-004 j);
  Prozessbefehl und Activity nach c) (3) mit SPEC-401 Nr. 3 a); Ereignis aus Zurückschreiben ohne die Mengen der
  Eingaben, `EMIT_EVENT` mit den Urhebern der Wirkung (SPEC-386 Nr. 8 d)).
- **Schreibwege (Frage 2):** geprüft, ohne Befund außer R-1 und R-2. `ObjectStore.insert`/`update` und
  `RelationStore.insert`/`delete` nehmen `causes` als Pflichtangabe; `ObjectWriter.apply` vereinigt ohne Version, bei
  `NO_EFFECT` und auch ohne `typeId`/`expectedVersion` (Nr. 6 a), k)); Löschen über SPEC-125 j) und
  `RelationStore.delete`, Träger des Objekts entfallen nach Nr. 4 g) (4); `removeForms` ändert keinen Wert und keinen
  Stand nach a), braucht also keine Menge; Zurückschreiben und Bestätigen gleichen Werts nach SPEC-004 j);
  Ruheeinträge allein über `DormantRelationWriter` mit Pflicht-`causes`, Bestätigen nach SPEC-340 Nr. 5 c);
  Zuweisungen allein über die Schranke (SPEC-309 Nr. 3 k)), einziger Schreibweg nach Nr. 3.
- **Abläufe der ADR:** A-2' gerechnet: Schritt 1 schreibt `wunschrolle` ohne Version, Nr. 6 k) vereinigt die
  Urheber der Wirkung samt Menge(I/`x_abteilung`) und Menge(B.`zielrolle`) ∋ U; O verwendet den Wert zu e, liest
  die Menge nach Nr. 7 d) aus dem neuesten Träger ∋ U, ebenso N; abgewiesen. A-3 gerechnet: der Lauf nach Us
  Änderung bestätigt `c` unverändert, SPEC-004 j) vereinigt Menge(`flag`) ∪ Menge(`x`) ∋ U ∪ Menge(`y`); nach Vs
  `flag` schreibt der Lauf `c = x`; die Instanz liest `c` ∋ U; abgewiesen. Beide Ergebnisse gelten an Objekten
  nach der Einrichtung; an Bestandsobjekten gilt R-1.
- **Lesen aus dem neuesten Stand, O und N, Leseordnung:** geprüft, ohne Befund: Nr. 7 d), SPEC-401 Nr. 4 a), b), d)
  (Mengen in die Prüfung, nicht in die hinzugekommene Identität), Träger nach dem Wert in derselben Transaktion,
  am auslösenden Objekt unter Sperre, sonst `unknown`; Fall „nebenläufige Relation zwischen Lesen und Träger“.
- **Zuweisungslage:** geprüft, ohne Befund außer R-1 und R-6: genannte Rolle und Funktionstrennung an jeder
  Identität der Person, Vereinigung beim Beenden, Verkürzen und Ablauf; W-5 führt zu `OWN_ADVANTAGE_REJECTED`.
- **`unknown` nie getilgt:** geprüft, ohne Befund außer R-1: Nr. 7 b), Nr. 8 (Menge des Attributs behält
  `unknown`), SPEC-386 Nr. 9 a) (Ende des Vermerks entfernt nichts aus der Menge), Weitergabe über Entzug nach i),
  Alarm allein beim Entstehen (SPEC-406).
- **Lastenheft (Frage 3):** geprüft, ohne Befund: die Lesart in Nr. 7 stützt sich auf beide Fälle des Satzes
  „Nicht zugesagt ist ferner …“ in [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
  dessen Halbsatz zum Vorteil, wie die ADR; die Ausnahmen über `onlyBy`, `checked` und `exemptAt` bleiben, die
  Zugriffsanfrage für die Begünstigte bleibt zulässig; keine Abweichung zu
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse);
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c): jede Operation von
  `StandCauseStore` nimmt `tenantId`, der Träger führt die Menge je Mandant, `eraseTenant` nach Nr. 4 d),
  `PERS-CT-29` mit zwei Mandanten und denselben Kennungen; die Zuweisungslage ist je Mandant geschlüsselt.
- **Mandantenfall ohne trennende Eingabe:** geprüft, ohne Befund: trennende Eingabe ist `tenantId` an `unite`,
  `read` und `eraseTenant`; der Einrichtungsstand ist installationsweit wie der Snapshot (Ort: R-4).
- **Widersprüche zu [ADR-0127](../plan/adr/0127-handelnde-und-wirkung-des-modulteilnehmers-beim-loeschen.md):**
  geprüft, ohne Befund: Relationen aus `RemovalEffect` entfernt die Object-Komponente über `RelationStore.delete`
  mit den `causes` des Löschens (SPEC-125 j)); Zuweisungen aus der Wirkung betreffen die gelöschte Identität, deren
  Lagen mit ihr entfallen.
- **Widersprüche zu [ADR-0128](../plan/adr/0128-onlyby-der-aktivierung-am-aktivierten-stand.md) und slice-556:**
  geprüft, ohne Befund: Einträge tragen `onlyBy`, `checked`, `exemptAt` unverändert (Nr. 7 c)); ob `onlyBy` gilt,
  liest die Prüfung am Bezug (Nr. 9 e), k)); Wachsen ohne Wert- oder Formvergleich, pseudonymisierte Attribute
  stets als Änderung (SPEC-440 Nr. 2 d)), keine Berührung von SPEC-388.
- **`Schärft:` gegen die bewegten Stellen:** geprüft, ohne Befund: SPEC-004 j); SPEC-124; SPEC-125 j); SPEC-309
  Nr. 3 k); SPEC-340 Nr. 1, 5 c); SPEC-386 Nr. 8 c), d), Nr. 9 a) (der Satz zu `UndeterminedValue` steht in Nr. 9 a));
  SPEC-401 Nr. 2, 3 a), 4 a), b), d); SPEC-402 Nr. 7, 8; SPEC-406; SPEC-440 Nr. 2 d), 3, 6 k); SPEC-441 Nr. 4
  (Signaturen und g)); SPEC-462 Nr. 2 c), 3; SEC-53; THR-046; ARC-004. Nicht bewegt, aber nötig: R-3, R-4.
- **Lastenheft-Punkte der Sätze:** geprüft, ohne Befund: Nr. 7 nennt
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse).
- **Decken-Regel (`spec/`, hinzugefügte Zeilen):** geprüft, ohne Befund: keine ADR-, Slice-, Wellen- oder
  F-Kennung, kein Commit-Hash; ARC-004 ohne ADR-Bezug und ohne eigene Zusage.
- **Sicht ARC-004:** geprüft, ohne Befund: gibt Nr. 7 und SPEC-441 Nr. 4 g) wieder, keine eigene Anforderung.
- **slice-558 §3 F01/F02 und §6, slice-061 §1 bis §3:** geprüft, ohne Befund außer R-3, R-7, I-1 und I-3.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 3 |

**Verdikt:** nicht freigegeben. Blockierend sind R-1 (Widerspruch zur ADR, fail-open an Bestandsobjekten) und R-2
(Zusagen ohne Prüfform). R-3 bis R-5 gehen an den Architect bzw. vor den Start von slice-061.

**Finding-Klassen dieses Laufs:** Urheber eines gelesenen Stands gehen verloren (Wiederholung, Abdeckung der Klasse
verlangt) · Ausnahme, die nicht an der allgemeinen Regel steht · Tragende Stelle ohne Fall · Kennung, die nicht
ankommt · Schärft-Feld deckt bewegte Stellen nicht · Handlung ohne Port · Quantor enger als die Grundmenge ·
Verweis, der nicht ankommt · falsches Modul im Plan
