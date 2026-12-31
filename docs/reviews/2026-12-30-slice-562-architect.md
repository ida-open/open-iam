# Slice 562 · Auslegung der Objektkennung

Der Architect übergab diese Auslegung am 30.12.2026 an Koordination und Implementer.

**Verdikt.** Der Entscheidungsbezug des Plans gilt.
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) (spec/lastenheft.md, Z. 4216)
verlangt installationsweit eindeutige Objektkennungen. SPEC-300 Nr. 4 c) (spec/specification.md, Z. 3394) und ARC-072
(spec/architecture.md, Z. 4633–4639) bestätigen das. Zwei Objekte verschiedener Typen mit derselben UUID
im selben Mandanten sind kein zulässiger Fachbestand. Für diese Kombination schuldet der Vertrag weder
eine Typauswahl noch ein Zusammenfassen noch eine eigene Fehlerkennung. Keine Vorlage an den Operator,
keine Folge-ADR und keine Änderung von Vertrag oder Repository.

**Folgen.** Das Glossar des Lastenhefts (Objektinstanz, Objekttyp) und SPEC-001 ordnen einer Instanz einen
Typ zu. [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), i), m) verlangt die gemeinsame
Bestätigung je Objekt im Mandanten. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
j), m) regelt die entscheidenden Handlungen und Freigabe.
[ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) Nr. 1, 2 und 6, SPEC-994 Nr. 1–4 und
6 sowie SPEC-441 Nr. 4 g) (6), (7) sind damit vereinbar.

- Bei B6 erscheint ein Objekt mit mindestens einem unbekannten Stand genau einmal als `{ objectId }`.
  Sein Cursor folgt der Objektkennung. Bei B7 stammen `members` vom einzigen Typ dieses Objekts.
  Die Regeln für Ersatzmengen und die Ergänzung durch die Module bleiben bestehen.
- Bei Sperre und Bestätigung gelten die vollständigen `StandKey` einschließlich des Typs bei Positionen
  und Kantenmengen im Mandanten der Transaktion. Eine Bestätigung umfasst alle unbekannten Stände
  eines Gegenstands gemeinsam. Der Anwendungsfall einschließlich der typgebundenen Policy-Prüfung
  (CNF-08) liegt nach §1 des Plans bei 792. 562 liefert dafür die Speicheroperationen.
- SPEC-256 Nr. 2 führt Tabellen je Typ mit Primärschlüssel [tenant_id, id]. Daher kann das Fixture
  `StandCauseStoreContract.typedRemoval` per `legacyObject` zwei Typen mit derselben UUID aufbauen.
  Es prüft die gezielte Löschung samt Erhalt des Nachbarn und beseitigt beide Objekte. Diese Probe
  bleibt erhalten. PERS-CT-29 und CNF-06 verlangen die Mandantentrennung auch mit absichtlich
  identischen Kennungen in A und B. Daraus entsteht kein zusätzlicher zulässiger Schlüssel für die Liste.

**Prüfweg.** Volltextsuche in der Spezifikation und Gegenprobe gegen Lastenheft, Sicht, ADR und Plan.
Suchbegriffe u. a. `Objektkennungen`, `installationsweit eindeutig`, `objectId` im Zusammenhang mit
Typ und Eindeutigkeit, `SPEC-994`, `CauseSubject`, `unknownSubjects`, `unknownStands`, `StandCauseStore`,
`PERS-CT-29`, `CNF-06`, `CNF-08`, `Primärschlüssel`, `typedRemoval`. Tragende Stellen oben sowie
SPEC-300 Nr. 5, SPEC-441 Nr. 4 g) (1), (4) und Nr. 9, Plan 562 §1 und §3 B6/B7. Dokumentenprüfung,
kein Build oder Gate.
