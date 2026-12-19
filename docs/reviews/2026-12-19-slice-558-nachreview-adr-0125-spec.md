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

## Nachschau (eine Runde)

**Gegenstand:** Commit `70ff7b095` auf dem Zweig `slice-558`, gelesen mit `git show 70ff7b095` und am Stand dieses
Commits: `spec/specification.md`, die Änderung an
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md), §3 F01 und §6 von
slice-558, §2 und §3 von slice-061. Der spätere Commit `e79714680` (Löschprotokoll) berührt `spec/` nicht
und ist nicht Gegenstand. Dieselbe Rolle, frischer Kontext gegenüber dem Verfasser; die Einschätzungen der
Commit-Nachricht sind nachgerechnet, nicht übernommen.

### Stand der Findings der ersten Runde

- **R-1 (HIGH): geschlossen.** SPEC-441 Nr. 4 g) (1) legt die Ersatzmenge in den Speicher: `read` ohne Träger liefert
  sie, und `unite`, `ObjectStore.insert`/`update` und `RelationStore.insert`/`delete` beginnen jeden Träger mit ihr.
  Damit deckt die Regel jeden Aufrufer (`ObjectWriter`, Zurückschreiben, `DormantRelationWriter`,
  Zuweisungsschranke), ohne dass ein Aufrufer sie kennen muss; SPEC-402 Nr. 7 b) und h) sagen dasselbe. Die verlangte
  Abdeckung der Klasse ist am Port erreicht, nicht je Weg. Nachgerechnet am Beispiel der ersten Runde: Die Menge ist
  `unknown` ∪ {X}. Eine Ausnahme der Wortlaut-Ebene steht unter N-1.
- **R-2 (MEDIUM): geschlossen.** `SEC-53` (a) bis (g) decken die fünf Lücken je mit benannter roter Mutation:
  `NO_EFFECT` (b), Schranke ohne Wirkung (d), `DormantRelationWriter` je Art und Weg (c; SPEC-340 Nr. 1 nennt den Fall
  jetzt), `max` und `$id` des Ziels (e), Ersatz an später angelegten Objekten (f), Einrichtung (g); `PERS-CT-29` prüft
  das erste Anlegen auf jedem Weg.
- **R-3 (MEDIUM): teilweise geschlossen.** `PERS-CT-29` steht in der ersten Spalte der Tabelle unter SPEC-441 Nr. 9
  und ist damit definiert; `stand-cause-store` steht in der Liste der `portId`; die Rückverfolgung von
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) nennt `PERS-CT-01` bis
  `PERS-CT-29`. Offen: N-2.
- **R-4 (MEDIUM): geschlossen.** SPEC-446 Nr. 1 führt „Urhebermengen der Stände, Einrichtungsstand“ über
  `StandCauseStore`; der Einrichtungsstand hat mit `recordSetup` eine Operation.
- **R-5 (MEDIUM): wie gemeldet teilweise geschlossen**, kein erneuter Befund. Die allgemeine Regel in SPEC-402 Nr. 7 f)
  und die Zuordnung von Zugriffsschranke und Antrag stehen. Die drei offenen Zuordnungen (vorgemerkte Zugriffe,
  Verantwortliche des Zielobjekts, geführte und geschützte Attribute) stehen in §6 von slice-558 als offen und gehen an
  eine Folge-Entscheidung.
- **R-6 (LOW): geschlossen.** SPEC-402 Nr. 7 f) nennt SPEC-309 Nr. 3 e). Die Zeile in der ADR ist ein
  Referenz-Nachzug im Sinne von `v7.0.0` · `regelwerk/modul-04-adrs.md` §Nachzug ist keine Überschreibung: Sie
  berichtigt die Nummer einer Fundstelle, die Entscheidung und ihre Begründung bleiben; die Historie nennt den Nachzug.
- **R-7 (LOW): geschlossen.** slice-061 §3 führt die Schranken und den Antrag in `open-iam-access`, den
  `DormantRelationWriter` in `open-iam-identity`. I-1 steht in §6 von slice-558.

### Antworten auf die Prüffragen

- **Ersatzmenge fail-closed:** In den vier genannten Fällen ja.
  - Bestand: `$id` ist `unknown` (Nr. 7 j)), jede Position und Kantenmenge des Einrichtungsstands beginnt damit.
  - Später angelegtes Objekt: Ersatz ist die Menge von `$id`, also die Urheber der Anlage (vorbehaltlich N-1).
  - Zuweisungslage: die Menge von `$id` der Identität, bei einer Identität aus dem Bestand `unknown`.
  - Fehlender Träger von `$id`: `unknown` (Nr. 7 h) (3)).
  - Ein Attribut außerhalb des Einrichtungsstands erhält an einem Objekt der Einrichtung `OPERATION`; sein Wert kann
    erst nach der Einrichtung entstehen, und jeder Schreiber vereinigt sich dazu. Das ist fail-closed. Ein Restfall ist
    es nicht, solange der Einrichtungsstand des Typs besteht; fehlt er, siehe N-3.
- **Kennzeichnung des Einrichtungs-`$id` manipulierbar:** Über die Ports nicht. Keine Operation von
  `StandCauseStore`, `ObjectStore` oder `RelationStore` nimmt eine Kennzeichnung entgegen; allein das Upgrade setzt sie
  (Nr. 7 j)), und Kundenlogik erreicht keinen Port. Manipulierbar ist dagegen der Einrichtungsstand, auf den die
  Kennzeichnung wirkt: `recordSetup` liegt am Port, und der erste Aufruf gewinnt (N-3). Der Wortlaut zur Kennzeichnung
  ist unscharf (N-4).
- **Beispiel `CAUSES_MISSING`/`FAILED` statt `OWN_ADVANTAGE_REJECTED`:** richtig und fail-closed. Die gelesene Menge
  ist `unknown` ∪ {X}; nach SPEC-402 Nr. 8 führt eine Instanz mit `unknown` allein entziehende Befehle aus, und
  `ASSIGN_ROLE` führt sie nach `FAILED` mit `CAUSES_MISSING`. `OWN_ADVANTAGE_REJECTED` setzte voraus, dass U in der
  Menge steht; `unknown` verdeckt U, nennt ihn aber nicht. Die Rolle entsteht nicht, damit hält
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Der Weg bleibt die Zugriffsanfrage (Nr. 7 k)).

### Neue Findings

- **N-1 (MEDIUM) — `$id` beim Anlegen beginnt nach dem Wortlaut mit `unknown`.**
  - Ort: SPEC-441 Nr. 4 g) (1) gegen SPEC-402 Nr. 7 b) und h) (3).
  - Befund: g) (1) lässt jeden Weg, der einen Träger anlegt, „auch `ObjectStore.insert`“, mit der Ersatzmenge
    beginnen. Beim `insert` fehlt der Träger von `$id` des neuen Objekts; seine Ersatzmenge ist nach h) (3) `unknown`.
    Wörtlich gelesen trägt so jedes später angelegte Objekt `unknown`, und jede Instanz, die es liest, endet `FAILED`.
    Nr. 7 b) sagt dagegen, die Menge beginne mit den `causes` der Anlage, und h) schließt mit „an einem später
    angelegten Objekt mit den Urhebern seiner Anlage“.
  - Folge: fail-closed, aber ein Widerspruch innerhalb der Spezifikation, den ein buchstabentreuer Implementer zur
    falschen Seite auflöst. Die Prüfform fängt die Fehllesung: `SEC-53` (f) erwartet `OWN_ADVANTAGE_REJECTED`, nicht
    `CAUSES_MISSING`. Deshalb nicht blockierend.
  - Verlangt: In g) (1) die Ausnahme nennen: `insert` legt `$id` und jede genannte Position mit den `causes` der Anlage
    an, ohne Ersatzmenge.
- **N-2 (MEDIUM, Wiederholung der Klasse „Kennung, die nicht ankommt“) — `StandCauseStore` fehlt in SPEC-299 Nr. 6.**
  - Ort: Tabelle „`portId` und Vertragsfälle der Driven Ports“ in SPEC-299 Nr. 6; die erste Zeile nennt elf Ports der
    Persistenz mit `PERS-CT`, `StandCauseStore`/`stand-cause-store` fehlt.
  - Folge: `OWN-ADAPTER-05` und `make contract-test` prüfen gegen diese Liste, ob ein Driven Port ohne Fall ist. Ein
    Adapter ohne die Fälle von `stand-cause-store` fällt dort nicht auf.
  - Verlangt, weil die Klasse in der Nachschau wiederkehrt: nicht nur diese Zeile, sondern jede Liste, die Ports der
    Persistenz oder ihre `portId` aufzählt, gegen SPEC-441 Nr. 9 halten. Gezählt in diesem Lauf: SPEC-441 Nr. 1 und
    Nr. 9, SPEC-446 Nr. 1, SPEC-299 Nr. 6, die Liste der Driven Ports in SPEC-279 und die Rückverfolgung von
    [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität); allein SPEC-299 Nr. 6 fehlt.
- **N-3 (MEDIUM) — Fehlender Einrichtungsstand eines Typs ergibt `OPERATION` statt `unknown`.**
  - Ort: SPEC-402 Nr. 7 h) (1) und j), SPEC-441 Nr. 4 g) (1).
  - Befund: `OPERATION` gilt, wenn der Träger von `$id` gekennzeichnet ist und der Einrichtungsstand das Attribut „nicht
    nennt“. Fehlt der Einrichtungsstand des Typs, nennt er nichts, und jede Position und Kantenmenge eines Objekts der
    Einrichtung beginnt mit `OPERATION`. Im Beispiel der ersten Runde ergäbe das `OPERATION` ∪ {X}: U fehlt, und die
    Rolle entstünde. Zwei Wege führen dorthin: Kennzeichnung und `recordSetup` sind nicht als eine Transaktion je
    Mandant festgelegt; und `recordSetup` liegt am Port, wo der erste Aufruf mit einer zu kleinen Menge gewinnt und der
    Aufruf der Einrichtung danach nichts ändert.
  - Folge: fail-open gegenüber der ADR (Bestand ohne Urheber ist `unknown`), allein bei fehlerhafter oder fremd
    vorweggenommener Einrichtung; kein Weg für Kundenlogik. Deshalb nicht blockierend.
  - Verlangt: `OPERATION` nur, wenn ein Einrichtungsstand des Typs besteht, sonst `unknown`; Kennzeichnung und
    Einrichtungsstand in derselben Transaktion je Mandant; in `PERS-CT-29` ein gekennzeichnetes Objekt ohne
    Einrichtungsstand seines Typs mit dem Orakel `unknown`.
- **N-4 (LOW) — Wer kennzeichnet, und wie baut der Vertragsfall ein Objekt der Einrichtung.**
  - Ort: SPEC-441 Nr. 4 g) (1) („kennzeichnet der Speicher“) gegen SPEC-402 Nr. 7 j) („schreibt das Upgrade“);
    `PERS-CT-29`.
  - Befund: Der Port hat keine Operation, die einen gekennzeichneten Träger schreibt. `PERS-CT-29` verlangt dennoch
    Fälle an einem Objekt der Einrichtung, gegen jeden Adapter. Das Mittel des Aufbaus fehlt (vgl.
    `ContractWriteFaults` in `PERS-CT-28`). Der Fall am später angelegten Objekt nennt außerdem nicht, dass er ein
    Attribut außerhalb des Einrichtungsstands liest; ohne das bleibt die Mutation „`OPERATION` ohne Kennzeichnung“
    grün.
  - Verlangt: eine Formulierung, wer kennzeichnet; das Mittel des Testkits für den Einrichtungsstand; im Fall am später
    angelegten Objekt ein Attribut außerhalb des Einrichtungsstands und die Mutation „`OPERATION` ohne Kennzeichnung“.

### Negativbefunde der Nachschau

- **Decken-Regel (`spec/`, hinzugefügte Zeilen):** geprüft, ohne Befund: keine ADR-, Slice-, Wellen- oder F-Kennung,
  kein Commit-Hash.
- **Widerspruch zu Lastenheft oder ADR durch die Korrekturen:** geprüft, ohne Befund außer N-3: Die allgemeine Regel in
  Nr. 7 f) erweitert keine Zusage über die ADR hinaus (die ADR verlangt Mengen für jede Befehlsprüfung, die einen
  Stand liest). Die Zuordnung der Zugriffsschranke liest die Angebotsfelder als Positionen, auch bei Freigabe zu
  zweit; das ist fail-closed.
- **Accepted-ADR:** geprüft, ohne Befund: Die Änderung an der ADR ist eine Zeile im Text und eine Zeile Historie,
  beide zur Nummer einer Fundstelle.
- **Mandanten:** geprüft, ohne Befund: `StandKey` trägt jetzt `typeId`, `recordSetup` nimmt `tenantId`;
  `PERS-CT-29` behält zwei Mandanten mit denselben Kennungen.
- **Parallele Arbeit:** geprüft, ohne Befund: `70ff7b095` berührt keine Stelle des Löschprotokolls; der Commit des
  anderen Laufs (`e79714680`) berührt `spec/` nicht.

### Summary der Nachschau

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 (N-1, N-2, N-3) |
| LOW | 1 (N-4) |
| INFO | 0 |

**Verdikt:** blockiert nicht mehr. R-1, R-2, R-4, R-6 und R-7 sind geschlossen, R-3 bis auf N-2, R-5 wie gemeldet
offen mit Folge-Entscheidung. N-1 bis N-4 sind keine Blocker nach dem Adaptions-Block: N-1 fängt die Prüfform, N-3 ist
fail-open allein bei fehlerhafter Einrichtung. Alle vier sind kleine Satzkorrekturen und gehören in slice-558, bevor
slice-061 startet.

**Finding-Klassen der Nachschau:** Kennung, die nicht ankommt (Wiederholung, Abdeckung der Klasse verlangt) ·
allgemeine Regel ohne Ausnahme für die Anlage · Bedingung, deren Fehlen als „nennt nicht“ gelesen wird · Vertragsfall
ohne Mittel des Aufbaus
