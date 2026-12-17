# Review-Report: Ausweg bei nicht prüfbarem Auslöser der Sicherheitssperre — 2026-12-17

**Review-Art:** Plan/Dokument. Geprüft wird, ob der angenommene Antrag „Ausweg bei nicht prüfbarem Auslöser der
Sicherheitssperre“ nach [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md), seine Einarbeitung
in Lastenheft 0.108.0, der Nachzug der Spezifikation und der Nachzug in slice-534 der Entscheidung des Operators vom
2026-12-17 folgen. Das Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) gilt sinngemäß; das
Gebiet sind die geänderten Stellen. Bei Spec-Dokumenten blockieren allein ein Widerspruch zu ADR oder Lastenheft, ein
Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform (seit slice-382). Eine DoD gibt es nicht; gegen eine DoD
prüft der Verifier.

**Gegenstand:** Zweig `cr-ausweg-sperre`, `git diff f93a10916..2d0d137b7`, vier Commits: `a981f1966` (Antrag),
`24bf09ec5` (Lastenheft 0.108.0), `894709e37` (Spezifikation), `2d0d137b7` (slice-534).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- Die Entscheidung des Operators vom 2026-12-17 im Wortlaut des Auftrags (Schlüsselwechsel; gemeinsames Aufheben durch
  zwei verschiedene Security Officer); der Antrag vollständig; Befund F-3 im Review vom 2026-12-17 zur Umsetzung der
  Operator-Entscheidungen.
- `spec/lastenheft.md` am Stand `2d0d137b7`:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) mit allen Kriterien,
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) bis k),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (`SECURITY_HOLD`),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (Schlüssel, Wechsel,
  Vernichtung), [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c),
  [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e), Glossar „Security Officer“ und
  „Vier-Augen-Regel“, Historie 0.106.0 bis 0.108.0.
- `spec/specification.md`: `SPEC-224` Nr. 3 und 4, `SPEC-348` Nr. 1, 2, 5, 6 und 8, `THR-025`, `SEC-20`, Szenarien
  `LC-E2E-*`, Historie ab 2026-12-17.
- slice-534 (§1, §2, §3, Risiken), slice-510 (Bezug, Welle); Bestand: `IdentityLifecyclePort` in `open-iam-api` ohne
  Umsetzung der Übergänge in `src/main`.
- `AGENTS.md` §3; `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium und §Ziel-Form: Spezifikation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| A-1 | MEDIUM | Der Satz, jeder der beiden Security Officer erfülle „die übrigen Bedingungen des Aufhebens“ nach [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (Systemrolle, Erlaubnis der Policy, Bedingung nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), nicht für die eigene Person), hat kein Kriterium. „Boundary (gemeinsames Aufheben)“ prüft den Erfolg, „Negative (gemeinsames Aufheben durch dieselbe Person)“ allein k) zwischen den beiden. Failure-Szenario: Eine Umsetzung prüft Berechtigung und Bedingung nur bei der ersten Zustimmung und nimmt die zweite als Bestätigung. Dann vollendet ein Principal ohne `security-officer`, ohne Erlaubnis der Policy, mit fälligem Austritt oder aus der Person der gesperrten Identität das Aufheben, und kein Kriterium wird rot. Die Zustimmung ist ein neuer Entscheidungsweg; die Kriterien des einzelnen Aufhebens in [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) treffen ihn nicht. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e); Spec-Review Prüffrage 4 | `spec/lastenheft.md` · „von denen jeder die übrigen Bedingungen des Aufhebens nach“ | nein | Zusage ohne Prüfform |
| A-2 | MEDIUM | Nach Entscheidung 1 bleibt ein früherer Schlüssel erhalten. Damit wird ein zeitweise nicht verfügbarer Schlüssel der praktisch häufigste Grund einer nicht prüfbaren Angabe. Das Kriterium „Negative (Auslöser nicht prüfbar)“ zählt „ihr Schlüssel nicht verfügbar“ ohne Unterschied dazu, und § 6 des Antrags führt diese Folge nicht als Auslegung. Failure-Szenario: Während eines Ausfalls des Schlüssel-Ports nach dem Restore heben der Auslöser A und ein zweiter Security Officer die Sperre gemeinsam auf; mit verfügbarem Schlüssel wäre A abgewiesen worden. Der Wortlaut der Entscheidung („nicht prüfbare Angabe“) deckt das. Die Sicherheitswirkung hat der Operator aber nicht ausdrücklich gesehen. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e), „Negative (Auslöser nicht prüfbar)“ | `docs/plan/cr/CR-ausweg-bei-nicht-pruefbarem-ausloeser-der-sicherheitssperre.md` · „Ob einer der beiden der Auslöser ist, lässt sich gerade nicht prüfen“ | nein | Auslegung mit Sicherheitswirkung nicht als Auslegung vermerkt |
| A-3 | MEDIUM | slice-534 führt das gemeinsame Aufheben in Bezug, Festlegung 1 d), Liefer-Punkt „Anwenden in der Initialisierung“ (Kriterien aus 0.108.0) und in den Mutationen. §1 schließt aber die Wege des Lebenszyklus aus, die am Start nicht in `src/main` liegen, und verweist sie an slice-510. Übergänge des `IdentityLifecyclePort` hat `src/main` nicht; slice-510 nennt [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) nicht. §3 nennt keine Änderung an `open-iam-api` und am Lebenszyklus-Dienst, obwohl die Zustimmung einen Befehl am Port und einen Zustand der offenen ersten Zustimmung braucht. Den Code des gemeinsamen Aufhebens baut damit kein Slice verbindlich. Der Widerspruch ist **älter**: Er entstand mit dem Nachzug von Lastenheft 0.106.0 (Kriterium „Negative (Aufheben durch den Auslöser nach dem Restore)“ in slice-534, `b3a0c6879`). Dieser Diff vergrößert ihn um einen neuen Befehl samt Zustand. | Maintainability; Skill-MEDIUM „DoD-Zeile sagt zu, was der Plan … ausschließt“ | slice-534 · „Lebenszyklus und Quellenläufe“ | nein | Lieferpunkt ohne Bauweg im Schnitt |
| A-4 | LOW | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) zählt die entscheidenden Handlungen abschließend auf und nennt „das Aufheben einer Sicherheitssperre“, aber nicht die Zustimmung zum gemeinsamen Aufheben. e) erklärt jede Zustimmung zur entscheidenden Handlung mit Verweis auf j), und `SPEC-348` Nr. 1 führt sie als eigene Zeile. Die Lesart „Zustimmung ist Teil des Aufhebens“ trägt; die Aufzählung bleibt unvollständig. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j); Vollständige Zuordnung | `spec/lastenheft.md` · „das Aufheben einer Sicherheitssperre (auch durch den Wechsel nach `LEFT`)“ | nein | Geschlossene Aufzählung nicht nachgezogen |
| A-5 | LOW | `SPEC-348` Nr. 8 (Vergleichsstellen) hat für die Sicherheitssperre nur „Aufhebender mit Auslösendem und gesperrter Identität“. Die neue Vergleichsstelle „zweiter Zustimmender mit erstem Zustimmendem“ fehlt, auch als „noch nicht festgelegt“. Nr. 1 hat dagegen die Zeile erhalten. `SPEC-224` Nr. 3 öffnet „Zustimmungen“ insgesamt, deshalb ist das kein Widerspruch. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) | `spec/specification.md` · „Aufhebender mit Auslösendem und gesperrter Identität“ | nein | Geschlossene Aufzählung nicht nachgezogen |
| A-6 | LOW | [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) sagt weiter ohne Einschränkung, die Sperre werde „weder durch den Principal, der die Sperre ausgelöst hat“, aufgehoben. Der Nachsatz nennt das gemeinsame Aufheben, aber nicht die Grenze aus e) („Ob einer der beiden der Auslöser ist, prüft das Framework dann nicht“). Erreichbar ist die Grenze über den Verweis auf e); `THR-025` führt sie als „Nicht verhindert“. | [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | `spec/lastenheft.md` · „lässt sich der Auslöser nicht prüfen, heben zwei Security Officer verschiedener Personen sie gemeinsam auf“ | nein | Grenze nur an einer von zwei Stellen |
| A-7 | LOW | Der Satz „Haben im Mandanten keine zwei Personen außer der der gesperrten Identität die Systemrolle, bleibt die Sperre, bis die Anwendung einer weiteren Person die Systemrolle zuteilt“ nennt als Abhilfe allein die Systemrolle. Fehlt einer Person mit Systemrolle die Erlaubnis der Policy oder die Bedingung nach j), bleibt die Sperre ebenso, und die Abhilfe ist eine andere. `THR-025` schreibt außerdem „durch zwei verschiedener Personen“ ohne Nomen. | Maintainability | `spec/lastenheft.md` · „bis die Anwendung einer weiteren Person die Systemrolle zuteilt“ | nein | Wortlaut ohne Wirkung |
| A-8 | INFO | slice-534 Festlegung 1 a) legt fest, dass ein früherer Schlüssel „allein mit dem Mandanten vernichtet“ wird. Nach [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) vernichtet das Löschen des Mandanten die Schlüssel der Pseudonymisierung, behält aber die der Absicherung. [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) lässt die Vernichtung eines Schlüssels der Pseudonymisierung auch vorher zu. Die Festlegung braucht deshalb einen Schlüssel, der weder zur Absicherung gehört noch über den Port der Pseudonymisierung vernichtet werden kann. Sonst greift für die Angabe zwar der Ausweg nach e), aber 1 a) hält nicht. Zuständig ist der Architect in Liefer-Punkt 1. | [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) | slice-534 · „wird allein mit dem Mandanten vernichtet“ | nein | Festlegung an zwei Schlüsselklassen nicht verortet |
| A-9 | INFO | Der neue Pflichtfall von [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) (gemeinsames Aufheben) hat wie die Pflichtfälle aus 0.106.0 und 0.107.1 kein Szenario unter `LC-E2E-*`, und `SEC-20` hat keinen Fall dazu. slice-534 nennt `SPEC-085` (`E2E-025`) und `GOV-E2E-019` als Ort. Das Muster ist älter als dieser Diff. | [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e) | `spec/lastenheft.md` · „das gemeinsame Aufheben durch zwei Security Officer verschiedener Personen“ | nein | Pflichtfall ohne Szenario-Zeile |

## Antworten auf die Prüffragen des Auftrags

**Treue zur Entscheidung.**

- **Entscheidung 1 (Schlüsselwechsel):** Treu umgesetzt. Ins Lastenheft geht allein die Zusage, dass ein Wechsel die
  Angabe nicht unprüfbar macht ([LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)
  b)). Das Wie (Erhalt, Vernichtung mit dem Mandanten) steht nach dem Wortlaut des Operators in slice-534 Festlegung
  1 a). Zur Schlüsselklasse siehe A-8.
- **Entscheidung 2 (gemeinsames Aufheben):** Treu umgesetzt. „Zwei verschiedene Security Officer“ wird über
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) zu „verschiedene Personen“. Das
  ist die geltende Lesart von „verschieden“ und keine Erweiterung. „Beide müssen zustimmen“ und das Audit stehen in e)
  und in „Boundary (gemeinsames Aufheben)“.
- **Folgerungen aus §6 des Antrags:**
  - *Gilt auch für `LEFT` und den fälligen Austritt:* gedeckt. Nach
    [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c) steht der Wechsel unter den
    Bedingungen des Aufhebens. Ohne diese Folgerung bliebe die Sackgasse aus F-3 genau für den Austritt bestehen.
  - *Jeder erfüllt die Bedingungen des einzelnen Aufhebens:* gedeckt. „Security Officer“ setzt Systemrolle,
    Erlaubnis der Policy und die Bedingung nach j) schon voraus. Es fehlt allein die Prüfform (A-1).
  - *Ohne zweite Person bleibt die Sperre:* gedeckt. Das folgt aus „nur gemeinsam“ und dem Muster von
    [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h). Zum Wortlaut siehe A-7.
  - *„Ob einer der beiden der Auslöser ist, prüft das Framework dann nicht“:* gedeckt. Der Operator nennt das
    Vier-Augen-Prinzip mit zwei Personen gewahrt; der Satz benennt die Grenze, die daraus folgt, und `THR-025` führt sie
    als „Nicht verhindert“. Zur zweiten Stelle siehe A-6.
  - *Auch bei einem nur zeitweise nicht verfügbaren Schlüssel:* durch den Wortlaut gedeckt („nicht prüfbare Angabe“;
    das Kriterium aus 0.107.1 zählt „Schlüssel nicht verfügbar“ dazu). §6 vermerkt diese Folgerung aber nicht als
    Auslegung, und sie hat Sicherheitswirkung (A-2).

**Form.**

- Kriterien: „Negative (Auslöser nicht prüfbar)“ ist auf „B allein“ beschränkt. „Boundary (gemeinsames Aufheben)“
  prüft Zwischenstand, Endstand, `LEFT` mit Beginn der Löschfrist und das Audit mit beiden. „Negative (gemeinsames
  Aufheben durch dieselbe Person)“ hat eine Gegenprobe gegen einen bloßen Principal-Vergleich. „Negative
  (Schlüsselwechsel)“ hat eine Gegenprobe, die über den zweiten Schritt („B allein … `ACTIVE`“) unterscheidet. Für die
  Bedingungen je Zustimmung fehlt ein Kriterium (A-1).
- Historie: Zeile 0.108.0 nennt in der Spalte Verweis den Antrag mit Titel als Text, ohne Link und ohne Pfad.
- Decken-Regel: eingehalten (Negativbefunde).
- Commit-Schnitt: `24bf09ec5` ändert allein `spec/lastenheft.md`.

**Konsistenz.**

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und k): kein Widerspruch.
  j): unvollständige Aufzählung, kein Widerspruch (A-4).
- [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität): kein Widerspruch. „Nicht für eine
  Identität der eigenen Person“ entspricht „außer der der gesperrten Identität“ in e). Grenze nur an einer Stelle (A-6).
- [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung): kein Widerspruch zum Lastenheft. Mit dem Mandanten
  gehen die Einträge, eine Sperre bleibt nicht zurück. Die Schlüsselklasse für slice-534 steht in A-8.
- [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g): kein Widerspruch. Die Zuteilung
  der Systemrolle bleibt bei der Anwendung.
- [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) c): kein Widerspruch. Beim
  fälligen Austritt führt das Aufheben nach `LEFT`, und das Kriterium prüft genau das.
- [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) h): Der neue Satz folgt dem
  Muster der Freigabe. Kein Widerspruch.
- [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e): Pflichtfall nachgezogen. Die
  Szenario-Zeile fehlt wie schon vorher (A-9).
- `SPEC-224` Nr. 3: mit e) vereinbar. Befehle, Zustimmungen, Fehlerkennung, Audit und der Erhalt früherer Schlüssel
  sind als „noch nicht festgelegt“ ausgewiesen.
- `SPEC-224` Nr. 4: kein Widerspruch. Die Prüfreihenfolge gilt für den einzelnen Befehl; über Nr. 3 ist das gemeinsame
  Aufheben geöffnet.
- `SPEC-348` Nr. 1: Zeile mit „noch nicht festgelegt“ ergänzt. Nr. 8 nicht nachgezogen (A-5).
- `THR-025`: Minderung und Grenze nachgezogen, mit Lastenheft-Verweis aufwärts. Wortlaut siehe A-7.
- Geschlossene Listen, die jetzt widersprechen: keine gefunden. Gelesen wurden `SPEC-224` Nr. 3 und 4 (Tabelle der
  Übergänge, Prüfreihenfolge), `SPEC-348` Nr. 1 und 8, `SEC-20` und die `LC-E2E-*`-Zeilen; die einzige weitere
  Fundstelle der alten Abweisung ist die Spezifikations-Historie vom 2026-12-17, und Historie bleibt Protokoll.

**slice-534.** Der Widerspruch im Schnitt zu slice-510 ist älter als dieser Diff (A-3). Er entstand mit dem Nachzug
von 0.106.0 in `b3a0c6879`: Seitdem sagt slice-534 das Aufheben einer angewendeten Sperre zu und schließt die Wege des
Lebenszyklus zugleich aus. Wer das gemeinsame Aufheben baut: Laut DoD slice-534, Festlegung in Liefer-Punkt 1 d) und
Fälle in „Anwenden in der Initialisierung“. Laut §1 und §3 dagegen niemand, solange slice-510 die Übergänge nicht
gebaut hat und
[LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) e) nicht übernimmt. Das ist vor
dem Start von slice-534 zu entscheiden, entweder als Kante slice-510 → slice-534 mit Übernahme der Befehle in §3, oder
in slice-510.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel, `spec/lastenheft.md` (b), e), Kriterien, `SECURITY_HOLD`, Pflichtfall, Glossar, Historie 0.108.0) | geprüft, ohne Befund: nur `LH-*` und Glossar-Anker; keine `SPEC-*`, keine ADR, kein Slice, kein Pfad |
| Decken-Regel, `spec/specification.md` (`SPEC-224` Nr. 3, `SPEC-348` Nr. 1, `THR-025`, Historie) | geprüft, ohne Befund: nur Verweise aufwärts ins Lastenheft; keine ADR, kein Slice, keine Welle, kein Commit, kein Review |
| Historie des Lastenhefts | geprüft, ohne Befund: Titel als Text ohne Link; Version 0.108.0 im Kopf; Minor-Sprung für geänderte Zusagen |
| Commit-Schnitt nach MR-006 | geprüft, ohne Befund: Antrag, Lastenheft, Spezifikation und Slice je ein Commit; `24bf09ec5` ändert allein `spec/lastenheft.md`; keine `SPEC-*`/`ARC-*` in Commit-Messages; kein `git mv` |
| Zitate des Lastenhefts im Antrag (§3, §4) | geprüft, ohne Befund: Der Wortlaut stimmt mit dem eingearbeiteten Text überein |
| Antrag §6, Trennung Entscheidung/Auslegung | geprüft: Entscheidungen 1 und 2 sind getrennt von den vier Auslegungen geführt; die fünfte Folgerung steht in A-2 |
| slice-534 Risiken | geprüft, ohne Befund: Das Risiko „Kein Ausweg“ ist als *entfallen* mit Anker auf den Antrag und auf b) und e) geschlossen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zusage ohne Prüfform · Auslegung mit Sicherheitswirkung nicht als Auslegung vermerkt
· Lieferpunkt ohne Bauweg im Schnitt · Geschlossene Aufzählung nicht nachgezogen · Grenze nur an einer von zwei
Stellen · Wortlaut ohne Wirkung · Festlegung an zwei Schlüsselklassen nicht verortet · Pflichtfall ohne Szenario-Zeile

**Wiederholte Klassen (seit slice-330):**

- *Zusage ohne Prüfform* trat in der Runde davor als F-2 am selben Absatz auf. Verlangt ist deshalb die vollständige
  Abdeckung: Jeder Satz, den 0.108.0 in
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) b) und e) neu einführt, braucht
  ein Kriterium mit Gegenprobe oder eine benannte Grenze. Offen ist nach dieser Durchsicht allein der Satz zu den
  Bedingungen je Zustimmung (A-1). „Ob einer der beiden der Auslöser ist …“ ist eine benannte Grenze, der Satz zur
  fehlenden zweiten Person folgt aus „Boundary (gemeinsames Aufheben)“.
- *Geschlossene Menge* trat als F-1 auf. A-4 und A-5 sind keine Widersprüche, sondern unvollständige Aufzählungen. Die
  Abdeckung ist trotzdem vollständig zu prüfen: jede Aufzählung der entscheidenden Handlungen und der Vergleichsstellen
  in Lastenheft und Spezifikation gegen die Zustimmung.

## Verdikt

**Merge-blockierend:** ja — A-1.

- **A-1** ist eine Zusage des Lastenhefts ohne Prüfform auf einem neuen Entscheidungsweg. Sie blockiert nach der Regel
  für Spec-Dokumente (seit slice-382). Behoben wird sie mit einem Nachtrag zum angenommenen Antrag, Kriterium samt
  Gegenprobe, und einem eigenen Lastenheft-Commit nach MR-006 (Patch-Version, Zusagen unverändert).

**Nicht blockierend, aber zu entscheiden:**

- **A-2** geht über den Architect an den Operator zur Kenntnis. Der Wortlaut deckt die Folgerung; bestätigt er,
  gehört sie als Auslegung in §6 des Antrags.
- **A-3** geht an den Planner, vor dem Start von slice-534.

A-4 bis A-9 gehen an den Verfasser bzw. an slice-534 Liefer-Punkt 1.

**Übergabe:** Findings an den Verfasser der Änderung; A-2 über den Architect an den Operator; A-3 an den Planner. Der
Report ersetzt keine Verifikation.
