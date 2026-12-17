# Review-Report: Annahme CR Personen im Berechtigungsexport und Entscheidungsvermerke — 2026-12-17

**Review-Art:** Plan/Dokument — Einarbeitung eines angenommenen Change Requests in das Lastenheft (MR-006) und
Entscheidungsvermerke in vier weiteren Anträgen, geprüft gegen Antrag, Lastenheft, Decken-Regel und die Entscheidungen
des Menschen. Die DoD gibt es nicht.

**Gegenstand:** Zweig `cr-personen-annahme`, `git diff 96da8c611..4a0c898f3`, Commits `e506e79c8` (Personen-CR),
`34466448e` (Restore-CR), `6c299a402` (Security-CR), `6eff8fc78` (Policy-CR), `07d049c87` (Provisionierungs-CR),
`6288ea784` (Lastenheft 0.101.0), `4a0c898f3` (Historie mit Titel).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (Abschnitt Spec-Review sinngemäß; Gebiet = die geänderten
Stellen) **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md).
- `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium (Decke, Happy/Boundary/Negative,
  Out-of-Scope).
- `spec/lastenheft.md` am Stand `4a0c898f3`:
  [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) bis j) mit allen Kriterien,
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Wirkungsbereich,
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) ganz,
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) a),
  [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Glossar, Historie.
- Die fünf Anträge unter `docs/plan/cr/` im ganzen (Personen-CR) bzw. Kopf, geänderte Punkte und Verfahrensabschnitt
  (übrige vier).
- Vorbericht `docs/reviews/2026-12-17-cr-restore-personen-und-klarstellungen-review.md` samt Nachschau (Klassen
  „Verweis auf Antrag im normativen Wortlaut“, „Entscheidung des Verfassers nicht als Vorschlag erkennbar“).
- `AGENTS.md` (Hard Rules).

**Vorgegebene Entscheidungen** (des Menschen, kein Befund): Personen-CR alle drei Vorschläge angenommen; Aussteller und
Kennung am Leserecht auf die Zuordnungen; Principals ohne Zuordnung erscheinen nicht. Übrige vier CRs entschieden, alle
Vorschläge angenommen außer P2 (Provisionierungs-CR l) verweist auf die Restore-Anforderung) und P3 (Reihenfolge Restore
→ Security → Policy → Provisionierung); Annahme ins Lastenheft steht aus. Historie nennt den Antrag mit Titel als Text.
Geprüft wurde die Umsetzung, nicht die Richtung.

**Verdikt: annehmbar.** Die Einarbeitung des Personen-CR ist vollständig und bis auf notwendige Umbenennungen
wortgetreu; die Decken-Regel ist am Endstand gewahrt; die vier Entscheidungsvermerke stimmen mit den Entscheidungen
überein, P2 und P3 sind umgesetzt, kein Vorschlagsvermerk ist übrig. Nichts blockiert nach der Regel seit slice-382: M1
ist eine Lesart, kein sicherer Widerspruch, und geht an den Verfasser.

---

## Findings

### HIGH

Keine.

### MEDIUM

**M1 — „Boundary (Pseudonym bei Person)“ lässt offen, welcher Export geprüft wird; in einer Lesart widerspricht es
„Boundary (Pseudonym)“**

- `kategorie`: MEDIUM · nicht blockierend (zwei Lesarten, eine davon widersprüchlich)
- `quelle`: [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) c) und e),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- `pfad`: `spec/lastenheft.md` · „Gegeben: I1 mit einem pseudonymisierten Attribut. Wenn: exportiert wird. Dann:
  enthält der Export das Pseudonym nicht als Klartext und kein Attribut von I1 außer ihrer Kennung.“; dagegen
  „**Boundary (Pseudonym):** Gegeben: Eine Identität mit einem pseudonymisierten Attribut. … Dann: enthalten Bericht und
  Export das Pseudonym und nicht den Klartext.“
- `befund`: Der Name ist eindeutig, der Inhalt nicht. „Wenn: exportiert wird“ nennt nicht, ob nach I1 oder nach I2.
  Beim Export nach I1 ist I1 die berichtete Identität, und „Boundary (Pseudonym)“ verlangt deren Pseudonym im Export,
  das neue Kriterium verbietet jedes Attribut von I1 außer der Kennung; eine Umsetzung kann nicht beide Fälle bestehen.
  Gemeint ist nach e) („fügt einer Identität kein Attribut außer ihrer Kennung hinzu“) wohl I1 in der Rolle der Person
  im Export nach I2; das sagt das Kriterium nicht. Dazu kehrt „das Pseudonym nicht als Klartext“ die Form des
  bestehenden Kriteriums („das Pseudonym und nicht den Klartext“) um und liest sich wörtlich als „das Pseudonym ist
  nicht im Klartext enthalten“. Der Wortlaut stammt unverändert aus dem Antrag („Boundary (Pseudonym)“ dort).
- `verifizierbar`: nein (Gegenlesen der beiden Kriterien)
- `klasse`: Kriterium ohne bestimmten Gegenstand

### LOW

**L1 — Verweis auf einen Antrag im übernommenen Wortlaut (Klasse wiederkehrend)**

- `kategorie`: LOW · `quelle`: [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md) („keine
  Spec-Datei … leitet aus ihr eine Zusage ab“), Decken-Regel
- `pfad`: `CR-fachdomaenenunabhaengige-provisionierung.md` · l) „regelt die Anforderung des Lastenhefts zu
  Einschränkungen über den Restore (eingeführt mit dem Antrag ‚Einschränkungen überdauern den Restore‘)“; §4 Zeile
  „Anforderung der dynamischen Policy (eingeführt mit dem Antrag …) … die fachdomänenunabhängige nach diesem Antrag
  nennen“
- `befund`: l) ist Text für das Lastenheft und nennt einen Antrag. §6 sagt, „aus dem Verweis in l)“ werde bei der
  Annahme „ein Link auf deren Kennung“; ob der Klammerzusatz dabei entfällt, sagt er nicht. Für die §4-Zeile („nach
  diesem Antrag“) gibt es keine solche Anweisung. Wer bei der Annahme wörtlich übernimmt, schreibt einen Antragsnamen
  in den normativen Text. Die Klasse stand schon im Vorbericht und im Bericht vom 2026-12-13 (M7); nach der Regel seit
  slice-330 gilt die Abdeckung für jede Stelle aller noch nicht übernommenen Anträge, deren Lastenhefttext einen anderen
  Antrag oder „diesen Antrag“ nennt. Gefunden sind die zwei genannten.
- `verifizierbar`: teilweise — `make docs-check` fängt einen Link nach `docs/`, nicht den Antragsnamen als Text
- `klasse`: Verweis auf Antrag im normativen Wortlaut

**L2 — „Offene Entscheidungen“ unter dem Status „Entschieden“**

- `kategorie`: LOW · `quelle`: [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md) („der Mensch
  schreibt den Antrag“)
- `pfad`: `CR-kryptografische-identitaetsnachweise.md` · „## 6. Offene Entscheidungen“ und Kopf „Die Punkte in §6
  berührt die Entscheidung nicht.“; `CR-dynamische-blf-policy.md` · „## 7. Offene Entscheidungen und Abnahme“ mit
  „Konsistenz- und Wiederanlaufvertrag für verteilte Entscheidungen, einschließlich externer Sicherungsnachweise.“
- `befund`: Beide Köpfe sagen „Entschieden“ und nehmen die offenen Punkte aus, ohne zu sagen, wer sie entscheidet:
  der Auftraggeber vor der Annahme oder Spezifikation und ADR danach. Der Policy-Punkt zum Wiederanlaufvertrag steht
  zudem neben der entschiedenen Neubewertung f), die den Wiederanlauf regelt.
- `verifizierbar`: nein
- `klasse`: Entscheidung des Verfassers nicht als Vorschlag erkennbar

**L3 — MR-006 sagt „nennt die Datei“, die Historie nennt den Titel**

- `kategorie`: LOW · `quelle`: [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md), Decken-Regel
- `pfad`: `harness/conventions/MR-006-change-requests-im-repository.md` · „dessen Historie nennt die Datei in der Spalte
  „Verweis““; dagegen `spec/lastenheft.md` · „„Verweis“ nennt den angenommenen Change Request mit seinem Titel“
- `befund`: Die Adaption und die neue Praxis weichen voneinander ab. Wer die nächste der vier ausstehenden Annahmen nach
  MR-006 schreibt, setzt die Datei in die Historie, wie es `6288ea784` tat; das bricht die Decken-Regel. MR-006 liegt
  außerhalb des Diffs.
- `verifizierbar`: teilweise — `make docs-check` fängt den Link, nicht den Dateinamen als Text
- `klasse`: Regel und gelebte Form auseinander

### INFO

- **I1 — Kennung eines Principals und Pseudonymisierung.** Der Wirkungsbereich von
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sagt, ein
  pseudonymisiertes Attribut erscheine in Exporten nicht als Klartext. Ist dieselbe E-Mail-Adresse Kennung eines
  Principals, steht sie nach [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) im Export. Die
  Grenze ist in e), im Out-of-Scope („ein Abgleich, ob die Kennung eines Principals ein Personendatum ist“) und in
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) benannt, in
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) nicht. Die Kennung ist
  kein Attribut ([LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a)), daher kein
  Widerspruch. Wer [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) allein
  liest, erwartet mehr. Kein Befund nach dem Skill (benannte Grenze, die keine Zusage aufhebt).
- **I2 — Zwischenstand mit Link.** `6288ea784` trug in der Historie einen Link nach `docs/plan/cr/`; `4a0c898f3` ersetzt
  ihn durch den Titel als Text. Der Endstand hält die Decken-Regel; der Zwischenstand bleibt in der Zweig-Geschichte.
- **I3 — Notwendige Abweichungen vom Antragswortlaut.** Umbenannt sind „Happy Path“ → „Happy Path (Person)“, „Boundary
  (Pseudonym)“ → „Boundary (Pseudonym bei Person)“ in
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) und die drei Kriterien zu j) in
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) mit dem Zusatz „(Abfrage)“, weil beide
  Anforderungen gleichnamige Kriterien schon führen; alle Namen sind je Anforderung eindeutig, die Querverweise sind
  nachgezogen. Der Zusatz in [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c)
  „getrennt von der zum Abruf der Berechtigungsberichte“ geht über die Tabellenzeile des Antrags hinaus, folgt aber aus
  der ersten Entscheidung und aus „Boundary (ohne Leserecht auf Zuordnungen)“; keine Erweiterung.
- **I4 — Policy-CR d) und die Zeit bis zur Provisionierung.** d) nennt jetzt die Provisionierung nach
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung). Deren Gegenstand begrenzt a) auf die IAM-Ziele; bis
  zur Annahme des Provisionierungs-CR hat eine Fachdomäne ohne IAM keinen Weg für dauerhafte Zieländerungen. d) sagt
  „kann“, k) „nutzen“; Policy-CR §7 nennt den Nachzug durch den Provisionierungs-CR, und dessen neue §4-Zeile führt ihn.
  Folge der Reihenfolge P3, kein Widerspruch.
- **I5 — Zwei Commits für die Annahme.** MR-006 verlangt „einen eigenen Commit“, der allein das Lastenheft ändert;
  `6288ea784` und `4a0c898f3` ändern beide allein das Lastenheft.

---

## Prüfungen nach Auftrag

1. **Lastenheft gegen den Personen-CR.** [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) b) und e)
   (drei Absätze, Einzug unter e), damit N5 des Vorberichts behoben), alle zehn Kriterien, Out-of-Scope mit „(Person und
   Principals nach e) zählen nicht dazu)“ und den vier neuen Ausschlüssen;
   [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) Beschreibung „(a) bis h), j))“, j)
   und drei Kriterien; [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) c);
   [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f);
   [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e);
   [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) Pflichtfall und Messmethode;
   [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) Nachweis; Glossar
   „Berechtigungsbericht“ und „IAM-Anwendungsfall“ — vollständig und wortgetreu bis auf I3. Hinzugekommen ist nichts,
   was der Antrag nicht trägt. Jede neue Zusage hat Happy, Boundary und Negative; die Messmethode tragen
   [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) („einschließlich der Kriterien aus
   [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis
   [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte)“, Payload-Scanner über Exporte) und
   [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) für die
   Mandantengrenze. Umbenannte Kriterien: I3, Inhalt M1.
2. **Widersprüche.** Pseudonymisierung: M1, I1. Mandantengrenze: „Negative (Mandant)“ und „Negative (Abfrage)“ folgen
   [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a) (höchstens eine Identität je
   Mandant) und [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung);
   [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) nennt
   beide Wege. Gelöschte Identität: Export ohne, Abfrage mit Ausweis, beides mit Kriterium und in e) begründet (L5 des
   Vorberichts behoben). Datenschutz: [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
   schließt die Kennungen ein.
3. **Decken-Regel.** Der Diff am Lastenheft nennt allein `LH-*`; keine ADR, kein Slice, keine `SPEC-*`/`ARC-*`, kein
   Pfad. Version 0.101.0, Kopfdatum und Historienzeile 2026-12-17 stimmen überein; die Historienzeile nennt alle
   geänderten Stellen. Zwischenstand: I2; Regelwortlaut: L3.
4. **Die vier übrigen CRs.** Status „Entschieden, Annahme in der Reihenfolge nach §… ausstehend (2026-12-17)“ und
   Vermerk je Antrag stimmen mit den Entscheidungen überein. P3: Restore-CR §6, Security-CR §5, Policy-CR §7,
   Provisionierungs-CR §6 nennen dieselbe Reihenfolge, der Personen-CR bleibt unabhängig. P2: l) verweist, Restore-CR §6
   und Provisionierungs-CR §6 tragen die Anweisung für die Annahme (Lücke L1); die Folgeänderung zu
   [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und
   [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) ist „Keine eigene Änderung“, und
   der Restore-CR führt beide in §4. `grep` auf „Vorschlag“ und „offen für“ in `docs/plan/cr/`: kein Treffer. Policy-CR
   d): I4. Neue Folgezeile im Provisionierungs-CR: inhaltlich passend (I4), Wortlaut L1.

## Negativbefunde

- `spec/lastenheft.md`: geprüft, außer M1 ohne Befund.
- `docs/plan/cr/CR-personen-im-berechtigungsexport.md`: geprüft, ohne Befund.
- `docs/plan/cr/CR-einschraenkungen-ueberdauern-den-restore.md`: geprüft, ohne Befund.
- `docs/plan/cr/CR-kryptografische-identitaetsnachweise.md`: geprüft, außer L2 ohne Befund.
- `docs/plan/cr/CR-dynamische-blf-policy.md`: geprüft, außer L2 ohne Befund.
- `docs/plan/cr/CR-fachdomaenenunabhaengige-provisionierung.md`: geprüft, außer L1 ohne Befund.
- Nicht geprüft: der übrige Text der vier noch nicht übernommenen Anträge (im Vorbericht geprüft);
  `spec/specification.md`, `spec/architecture.md` und ADRs (kein Commit berührt sie).

## Wiederkehrende Klassen

- **Verweis auf Antrag im normativen Wortlaut** (Bericht vom 2026-12-13 M7, Vorbericht M4; hier L1). Verlangt ist die
  Abdeckung aller noch nicht übernommenen Anträge, nicht allein von l).
- **Entscheidung des Verfassers nicht als Vorschlag erkennbar** (Vorbericht L3, N6; hier L2), jetzt in der Umkehrung:
  offene Punkte unter einem Status „Entschieden“.

## Verdikt

**Annahme-blockierend:** nein. M1, L1 bis L3 gehen an den Verfasser; L1 und L3 betreffen die nächste Annahme und sind
vor ihr zu entscheiden. Dieser Bericht ist Lauf-Beleg; die Abnahme entscheidet der Auftraggeber.

## Lauf

`make docs-check-host`: 0 Befunde, mit Bericht im Arbeitsbaum.
