# Review-Report: Annahme der Anträge Restore, Identitätsnachweise, dynamische Policy und Provisionierung — 2026-12-17

**Review-Art:** Plan/Dokument. Geprüft wird die Einarbeitung von vier angenommenen Change Requests in das Lastenheft
nach [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md). Prüfgrundlage sind die Anträge, das
übrige Lastenheft, die Decken-Regel und die Form nach `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form:
Akzeptanzkriterium. Das Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md) gilt sinngemäß, das
Gebiet sind die geänderten Stellen. Eine DoD gibt es nicht.

**Gegenstand:** Zweig `cr-annahme-vier`, `git diff cea7853c6..ff7d731ca`. Lastenheft 0.102.0 `b3a953390` (Restore),
0.103.0 `35189e69c` (Identitätsnachweise), 0.104.0 `35ce3a274` (dynamische Policy) und 0.105.0 `2a971ca6d`
(Provisionierung). Dazu die Statusvermerke in den Anträgen: `30c9d29f2`, `1257c4245`, `66d90a464` und `ff7d731ca`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- Die vier Anträge unter `docs/plan/cr/` vollständig: Abschnitte 3 bis 5 bzw. 2 bis 6, Folgeänderungen und
  Verfahrensabschnitte.
- `spec/lastenheft.md` am Stand `ff7d731ca`:
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) bis
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise),
  [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) und
  [LH-RB-18](../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile), jeweils vollständig. Von jeder in den
  Folgeänderungen genannten Anforderung die geänderte Stelle, darunter
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), -05, -06, -09, -15, -24, -36, -50,
  -51, [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), -13, -40,
  [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc), §5, das Glossar und die Historie.
- Vorberichte `2026-12-17-cr-personen-annahme-review.md` und
  `2026-12-17-cr-restore-personen-und-klarstellungen-review.md` unter `docs/reviews/` mit den Klassen „Verweis auf
  Antrag im normativen Wortlaut“ und „Entscheidung des Verfassers nicht als Vorschlag erkennbar“.
- `AGENTS.md` §3 (Hard Rules), Decken-Regel (`v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium).

**Vorgegebene Entscheidungen** (vom Menschen getroffen, daher kein Befund): Alle Vorschläge der vier Anträge sind
angenommen. Die Reihenfolge ist Restore, Identitätsnachweise, Policy, Provisionierung. l) des Provisionierungs-Antrags
verweist auf die Restore-Anforderung. Die Historie nennt den Antrag mit seinem Titel als Text. Geprüft wurde die
Umsetzung dieser Entscheidungen, nicht ihre Richtung.

**Verdikt: nicht annehmbar, solange H1 und H2 offen sind.** Beide liegen an derselben Stelle,
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g). Der
Architect hat die Stelle selbst formuliert, und sie geht über den Auftrag der Anträge hinaus. Dabei widerspricht sie
[LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h),
[LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) und
[LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) b). Alles andere ist treu übernommen.
[LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) bis
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) stimmen bis auf die notwendigen
Ersetzungen von Verweisen wörtlich mit den Anträgen überein. Die Form ist vollständig, die Decken-Regel und die Historie
sind eingehalten. Die übrigen Befunde blockieren nicht.

---

## Findings

### HIGH

**H1 — [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g)
verlangt für jede Änderung der Vertrauenskonfiguration eine getrennte Freigabe; der Notfallentzug und die
Schutzoperation kommen ausdrücklich ohne sie aus**

- `kategorie`: HIGH · **merge-blockierend** (Widerspruch, entstanden durch eine Folgeänderung, die der Architect selbst
  formuliert hat)
- `quelle`:
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g),
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c), f) und h),
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k)
- `pfad`: `spec/lastenheft.md` · „Erstellung und Freigabe einer Änderung sind getrennt, und keine Änderung wird allein
  durch die zu prüfende Quelle autorisiert“; dagegen
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) „eine Freigabe durch eine
  zweite Person ist nicht verlangt“
- `befund`: Nach [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) gehören die
  Sperrstände zur Vertrauenskonfiguration („Vertrauenskonfiguration einschließlich Sperrständen“). Ein Notfallentzug
  ändert also die Vertrauenskonfiguration. Das gilt auch für eine Schutzoperation, die „Vertrauen … einschränkt“. g)
  verlangt für jede solche Änderung eine getrennte Erstellung und Freigabe. h) und k) lassen den Security Officer
  dagegen allein auslösen, ohne zweite Person. Eine Umsetzung kann nicht beide Stellen erfüllen. Hält der Verifier g),
  lässt sich der Notfallentzug nicht ohne Freigabe auslösen, und die Schutzwirkung der beiden Kriterien von
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) zum Notfallentzug fällt weg.
  Der Antrag verlangt in
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) allein
  „Audit-Integrität und Privilegientrennung für Änderungen der Vertrauenskonfiguration“. Eine Ausnahme für den
  Notfallentzug fehlt.
- `verifizierbar`: nein (die beiden Stellen nur gegeneinander gelesen)
- `klasse`: Schutzregel über ihren Gegenstand hinaus übertragen

**H2 — „Dasselbe gilt“ überträgt getrennte Freigabe und das Verbot der Autorisierung durch die Quelle auf Signal- und
Entscheidungsregister**

- `kategorie`: HIGH · **merge-blockierend** (geht über den Antrag hinaus und widerspricht
  [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) b) und
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a))
- `quelle`:
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g),
  [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) b),
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a)
- `pfad`: `spec/lastenheft.md` · „Dasselbe gilt für Quellen-, Signal- und Entscheidungsregister der dynamischen Policy
  ([LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) bis
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)).“
- `befund`: Der Policy-Antrag verlangt für
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) nur
  „Isolation und Audit-Integrität für Quellen-, Signal- und Entscheidungsregister“. „Dasselbe“ greift aber den ganzen
  Satz davor auf, also auch die getrennte Erstellung und Freigabe und das Verbot, eine Änderung allein durch die zu
  prüfende Quelle zu autorisieren. Das Signalregister ändert sich nach
  [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) b) durch Aussagen der Quelle selbst,
  nach Prüfung von Authentisierung, Integrität, Bindung und Replay. Das Entscheidungsregister führt nach
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a) jede ausgestellte
  Entscheidung. Nach dem Wortlaut bräuchte jedes Signal und jede Entscheidung eine Freigabe durch eine zweite Rolle.
  Dann kann keine Umsetzung [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) und
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) erfüllen. Für die
  Konfiguration der Quellen gilt der Schutz schon aus
  [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a) und g).
- `verifizierbar`: nein
- `klasse`: Schutzregel über ihren Gegenstand hinaus übertragen

### MEDIUM

**M1 — Der Notfallentzug ist jetzt „ein Fall der Schutzoperation“, die beiden Stellen nennen aber verschiedene
Bedingungen für die Autorisierung**

- `kategorie`: MEDIUM · nicht blockierend (zwei Lesarten)
- `quelle`: [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h),
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- `pfad`: `spec/lastenheft.md` · „er ist ein Fall der Schutzoperation nach
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k)“;
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) „wenn die freigegebene
  Vertrauenskonfiguration ihn vorsieht“,
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) „wenn die freigegebene
  Konfiguration des Mandanten sie als Schutzoperation benennt“
- `befund`: Der Satz stammt aus den Verfahrensabschnitten der beiden Anträge, die ausdrücklich „kein Text für das
  Lastenheft“ sind. Im Lastenheft unterwirft er den Notfallentzug den Bedingungen von k). Offen bleibt, ob sie zu h)
  hinzukommen oder ob h) sie für den Notfallentzug ersetzt. Nach der ersten Lesart braucht ein Notfallentzug zusätzlich
  eine Benennung in der Konfiguration des Mandanten. Ebenso offen ist die Reichweite: Der Security Officer ist eine
  Systemrolle je Mandant. Ein Vertrauensanker oder eine Vertrauensdomäne kann nach
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) aber für mehrere oder
  ausdrücklich alle Mandanten gelten. Ob der Entzug durch den Security Officer eines Mandanten auch in den anderen
  wirkt, sagt keine Stelle. Die Reichweite stammt aus dem Antrag, die Frage nach den Bedingungen erst aus dem Satz des
  Architects.
- `verifizierbar`: nein
- `klasse`: Zusammenführung zweier Zusagen ohne Bestimmung ihrer Bedingungen

**M2 — Seit dem neuen Abgrenzungssatz lässt sich [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) als
reine IAM-Zusage lesen; [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) nennt
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) als „ohne IAM nutzbar“**

- `kategorie`: MEDIUM · nicht blockierend (zwei Lesarten, eine davon widersprüchlich)
- `quelle`: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) Beschreibung,
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e)
- `pfad`: `spec/lastenheft.md` · „Diese Anforderung regelt die Provisionierung der IAM-Module“; dagegen
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) „alle drei bleiben ohne IAM
  nutzbar ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute))“
- `befund`: Der Antrag verlangt nur, „IAM-spezifischen Geltungsbereich ausdrücklich abgrenzen“. Die Formulierung bezieht
  dagegen die ganze Anforderung auf die IAM-Module. [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) sagt
  an zwei Stellen „wo die Identitätsverwaltung eingebunden ist“, und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) erklärt das Freigeben einer
  Rückführung, die Abbildung und die Erstübernahme für ohne IAM nutzbar. Liest man „IAM-Module“ als „mit IAM“, fehlt
  diesen Funktionen in einer Komposition ohne IAM die Zusage. Liest man es als „die Provisionierungs-Module von Open
  IAM“, besteht kein Widerspruch.
- `verifizierbar`: nein
- `klasse`: Abgrenzungssatz enger als der Auftrag

**M3 — [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c)
wendet die TLS-Voreinstellung auf Verbindungen an, die das Framework nicht terminiert; die neuen Grenzen haben keinen
Fall**

- `kategorie`: MEDIUM · nicht blockierend
- `quelle`: [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c),
  [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) c) und Out-of-Scope
- `pfad`: `spec/lastenheft.md` · „Für die TLS-Verbindungen der Nachweisprofile
  ([LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung)) gelten a) und b)
  ebenso.“
- `befund`: a) und b) regeln die Voreinstellung und die Abweichungen der TLS-Verbindungen des Systems. Nach
  [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) c) terminiert die
  Anwendung bzw. ihr Driving Adapter diese Verbindungen; das Framework prüft nur das gelieferte Ergebnis des Handshakes.
  „Terminierung von TLS-Verbindungen“ steht dort im Out-of-Scope. Ob das Framework die Voreinstellung setzen oder das
  Ergebnis des Handshakes gegen sie prüfen soll, bleibt offen. Der Antrag verlangt allgemein „Konfigurationsregeln“. Die
  Zusage im zweiten Satz („ein Nachweis, der eine Grenze überschreitet, wird abgewiesen“) prüft weder ein Kriterium von
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) noch eine
  Messmethode von [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) ausdrücklich.
- `verifizierbar`: nein
- `klasse`: Zusage ohne Prüfform; Geltung über die Systemgrenze unklar

### LOW

**L1 — Zwei Aufzählungen der Ausnahmen von der Policy nennen die Schutzoperation nicht**

- `kategorie`: LOW · `quelle`: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  Beschreibung, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) (Skill §Spec-Review, Vollständige
  Zuordnung)
- `pfad`: `spec/lastenheft.md` · „für die Rückführung bei Entzügen und für das Anwenden des Einschränkungsprotokolls
  ([LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d)) stehen in
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) e) und g)“ sowie in
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) „und das Anwenden des Einschränkungsprotokolls
  ([LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) d)) keine eigene Erlaubnis der
  Policy brauchen (g), mit den dort genannten Grenzen), gilt bei jeder Umsetzung“
- `befund`: Beide Listen zählen die Wege aus [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) auf,
  die ohne Erlaubnis der Policy auskommen. Die Schutzoperation und der Notfallentzug fehlen, obwohl g) sie jetzt nennt.
  Nach [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bleibt damit offen, ob ihre Ausnahme bei
  einer eigenen Umsetzung der Policy gilt. Die Anträge verlangten die Nennung nur in
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und in
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); der Restore-Antrag hatte für das
  Einschränkungsprotokoll beide Listen ausdrücklich ergänzt.
- `verifizierbar`: nein · `klasse`: Aufzählung nach Ergänzung der Quelle nicht nachgezogen

**L2 — [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a): Audit und
Ausnahmeliste nennen allein den Aussteller; „explizite Mandantenbindungen“ in
[LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a) neben „ausdrücklich alle“**

- `kategorie`: LOW · `quelle`: [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
  a), [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a)
- `pfad`: `spec/lastenheft.md` · „weil der Aussteller für den genannten Mandanten nicht gilt, erfasst das Audit der
  Installation die Abweisung“; „und die Erfassung einer Abweisung am Aussteller“;
  [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a) „Globale Quellen benötigen explizite
  Mandantenbindungen“
- `befund`: Die Liste ist wie verlangt eine einzige, und sie erfasst jetzt auch Vertrauensdomänen und Quellen. Der Satz
  zum Audit der Abweisung und der Eintrag in der Ausnahmeliste nennen aber weiter nur den Aussteller. Außerdem lässt
  sich [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a) so lesen, dass eine globale
  Quelle eine Liste braucht. [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)
  erlaubt aber „ausdrücklich alle, mit Begründung“.
- `verifizierbar`: nein · `klasse`: Aufzählung nach Ergänzung der Quelle nicht nachgezogen

**L3 — [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy): Die Übergangsregel nennt nur die
Dauer; Fehlerrate und Lastprofil bleiben unbestimmt**

- `kategorie`: LOW · `quelle`: [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy)
- `pfad`: `spec/lastenheft.md` · „eine fehlende, nicht ausgeführte oder gescheiterte Messung blockiert die
  Veröffentlichung, die gemessene Dauer nicht“; a) „Fehlerrate unter der Grenze des Auftraggebers“; „Quantitative
  Zielwerte, Lastprofile, … sind noch nicht festgelegt“
- `befund`: a) verlangt eine Fehlerrate unter einer Grenze, die noch nicht festgelegt ist. Die Übergangsregel nimmt nur
  die Dauer vom Blockieren aus. [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) nennt
  beides ausdrücklich („blockiert der gemessene Wert die Veröffentlichung nicht“). Außerdem heißt das Lastprofil „noch
  nicht festgelegt“, während a) das von [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) verwendet. Beides
  steht so im Antrag (§5); vorläufig gekennzeichnet sind die Werte, nur der Gegenstand der Übergangsregel ist enger.
- `verifizierbar`: nein · `klasse`: Vorläufiger Wert ohne vollständige Übergangsregel

**L4 — [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc): Der alte Satz bleibt neben der
Ergänzung stehen**

- `kategorie`: LOW · `quelle`: [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc)
- `pfad`: `spec/lastenheft.md` · „Authentisierung erfolgt über OpenID Connect (OIDC); Keycloak ist kein Pflicht-IdP.
  OIDC bleibt Pflichtprofil der Authentisierung; Keycloak bleibt kein Pflicht-IdP.“
- `befund`: Der Antrag sagt „wird ergänzt um“, die Übernahme ist also treu. Jetzt steht aber zweimal, dass Keycloak kein
  Pflicht-IdP ist, und „erfolgt über OIDC“ steht neben „Weitere Nachweisprofile … sind zulässig“. Die Ergänzung löst das
  auf; ohne Wirkung auf das Verhalten.
- `verifizierbar`: nein · `klasse`: Wortlaut ohne Wirkung

**L5 — Formfehler und nicht erklärte Begriffe**

- `kategorie`: LOW · `quelle`: Maintainability
- `pfad`: `spec/lastenheft.md` · in
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) „ - g)
  Änderungen der Vertrauenskonfiguration“ (eingerückt unter f));
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) g) „Der PEP muss“, h)
  „PDP-Entscheidung“, „Security ist allein für kryptografische Vertrauensanker zuständig; Trust autorisiert Aussagen“,
  f) „an Trust/Policy übergeben“
- `befund`: g) ist in
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) als
  Unterpunkt von f) gesetzt. PEP und PDP stehen nicht im Glossar. „Security“ und „Trust“ sind Namen von Bausteinen und
  kommen im Lastenheft sonst nicht vor. Alles stammt wörtlich aus den Anträgen.
- `verifizierbar`: nein · `klasse`: Wortlaut ohne Wirkung

**L6 — Policy-Antrag: Ein Satz zum Status ist überholt**

- `kategorie`: LOW · `quelle`: [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md)
- `pfad`: `docs/plan/cr/CR-dynamische-blf-policy.md` · „Der CR ist entschieden und noch nicht angenommen; das Lastenheft
  ändert erst seine Annahme.“
- `befund`: Der Kopf sagt „Angenommen (2026-12-17), Lastenheft 0.104.0“, §7 sagt noch das Gegenteil. Der Antrag ist
  keine Quelle; das Lastenheft ist davon nicht berührt.
- `verifizierbar`: nein · `klasse`: Statusvermerk an zweiter Stelle nicht nachgezogen

### INFO

- **I1 — Eigene Ergänzungen des Architects sind gedeckt.**
  [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) und
  [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) übernehmen die Tabellen und Absätze aus
  Abschnitt 4 des Identitäts-Antrags bzw. Abschnitt 5 des Policy-Antrags vollständig als Messmethode a) bis f) bzw. a)
  bis h). Dass sie als Release-Gate wirken, stützen die Anträge mit „in jedem Release … blockiert die Veröffentlichung“,
  „Harness-Gates“ und „Release-Nachweis“. Die Form folgt
  [LH-QA-40](../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung). Im Identitäts-Antrag nennt Abschnitt 4 auch
  „Lastprofile“ als festzulegenden Wert. [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise)
  lässt sie weg und misst im Lastprofil von [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance), wie es die
  Zeile Leistung im Antrag selbst tut. Der Glossareintrag „Sperre externer Freigaben“ steht in Abschnitt 4 des
  Policy-Antrags und gibt Neubewertung f) wieder. Das Out-of-Scope von
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) ist aus Abschnitt 2 des Antrags
  abgeleitet. „Eine bestimmte weitere Fachdomäne“ steht dort für „Open NET“, „Framework“ für „BLF“; der Ausschluss wird
  dadurch nicht weiter. Der Satz in
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) ist unter M1 behandelt,
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g) unter
  H1 und H2.
- **I2 — Vorläufige Werte.** [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) und
  [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) kennzeichnen die fehlenden Werte als
  „noch nicht festgelegt“. Sie nennen die Änderung des Lastenhefts als Weg und vor der verbindlichen Abnahme als Frist.
  Prüfbar ist bis dahin, ob gemessen und ausgewiesen wurde; eine Gegenprobe ist genannt. Die Grenze für L3 gilt.
  Abschnitt 6 des Identitäts-Antrags und Abschnitt 7 des Policy-Antrags verlangen, die Werte „bei der Annahme dem
  Menschen vorzulegen“. Das Repository zeigt nicht, ob das geschehen ist; laut den Commits bleiben die Punkte
  unentschieden. Statusalter, Uhrtoleranzen, Rotationsfenster, maximale Gültigkeiten und Eskalationsfristen gelten bis
  zur Festlegung als „dokumentiert“ bzw. „konfiguriert“
  ([LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) und f),
  [LH-FA-59](../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen)
  d)). Gegen diese Werte prüfen die Grenztests.
- **I3 — Zusammenführung des Notfallentzugs mit der Schutzoperation.**
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) i) und j),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und das Glossar führen die Schutzoperation
  einheitlich mit dem Notfallentzug als Fall („auch der Notfallentzug“). Es bleiben nur M1 und L1.
- **I4 — Platzhalter in [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l).**
  „regelt [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) mit ihrer
  Wiederanlaufsperre und deren Freigabe“ meint das Richtige, nämlich
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g) und h). Der Klammerzusatz mit
  dem Antrag ist entfallen, wie es Abschnitt 6 des Antrags verlangt. Die Klasse „Verweis auf Antrag im normativen
  Wortlaut“ aus den Vorberichten tritt nicht erneut auf. Kein Text im Lastenheft nennt einen Antrag, eine ADR, einen
  Slice oder eine `SPEC-*`/`ARC-*`.
- **I5 — Berichtigung in [LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen).** Statt „gehen wie in die
  Entscheidung ein“ steht jetzt „gehen wie in jede Entscheidung nach
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ein“. Der Satz ist damit vollständig und sagt, was
  der Antrag verlangt („Verifizierte Kontextmerkmale nutzen“). Für abwesende Identitäten bleibt f) die speziellere
  Regel. Die Berichtigung von 0.103.0 steht im Commit von 0.104.0; die Commit-Nachricht und die Historie
  ([LH-FA-51](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) in 0.104.0) sagen das offen.
- **I6 — Konsistenz der drei Sperren nach einem Restore.** Wiederanlaufsperre
  ([LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g), h)), Sperre externer
  Freigaben ([LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f)) und Sperre
  der Provisionierung ([LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j), l))
  stehen in
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  nebeneinander. Gemeinsam ist: Die Restore-Angabe ist Pflicht, ohne sie gilt der Restore als Neustart, und
  Einschränkungen laufen sofort. Für die IAM-Provisionierung verweist
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l) auf
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore). Die Authentisierung bleibt nach
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c) und
  [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f) ungesperrt. Ein
  Widerspruch zwischen den Anträgen wurde nicht gefunden.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Treue [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) zum Restore-Antrag, Abschnitt 3, mit allen 17 Folgeänderungen und der Messmethode in [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | geprüft, wortgleich bis auf Verweisform, ohne Befund |
| Treue [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung), [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf), [LH-RB-18](../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) zum Identitäts-Antrag, Abschnitt 2, mit den Folgeänderungen aus Abschnitt 3 | geprüft; Befunde H1, M3, L4, L5 |
| Treue [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung) bis [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) zum Policy-Antrag, Abschnitt 3, mit „Datenhaltung, Begriffe und globaler Ausschluss“ a) bis d) und den Folgeänderungen aus Abschnitt 4 | geprüft; Befunde H2, M1, L1, L2 |
| Treue [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) zum Provisionierungs-Antrag, Abschnitt 3, mit den Folgeänderungen aus Abschnitt 4 ([LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) unverändert wie beantragt) | geprüft; Befund M2 |
| Form: Happy, Boundary, Negative und Out-of-Scope bei [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) bis [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung); Messmethode bei [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) und [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy); Art, Vorgabe und Nachweis bei [LH-RB-18](../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) | geprüft, ohne Befund |
| Kennungen: [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) bis 62, [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise)/43, [LH-RB-18](../../spec/lastenheft.md#lh-rb-18--normen-der-nachweisprofile) lückenlos und eindeutig | geprüft, ohne Befund |
| Decken-Regel in allen hinzugefügten Zeilen (Antrag, ADR, Slice, Welle, `SPEC-*`, `ARC-*`, Links nach `docs/`, Produktnamen der Anträge) | geprüft, ohne Befund |
| Historie 0.102.0 bis 0.105.0: Titel des Antrags als Text ohne Link, Liste der Folgeänderungen | geprüft, ohne Befund |
| MR-006: Lastenheft und Antrag je in eigenem Commit, die Lastenheft-Commits ändern allein `spec/lastenheft.md` | geprüft, ohne Befund |
| Statusvermerke in den vier Anträgen (Kopf, vergebene Kennungen) | geprüft; Befund L6 |

## Summary

Merge-blockierend sind H1 und H2, beide in
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g). Die
Stelle überträgt die getrennte Freigabe und das Verbot, eine Änderung allein durch die zu prüfende Quelle zu
autorisieren, über den Auftrag der Anträge hinaus. Getroffen sind der Notfallentzug und die Schutzoperation sowie die
Signal- und Entscheidungsregister. Damit widerspricht die Stelle
[LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h),
[LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k),
[LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) b) und
[LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a). Die übrigen Befunde gehen
an den Verfasser oder in einen Folge-Slice: M1 bis M3 als Lesarten bzw. als Zusage ohne Fall, L1 bis L6 als Wortlaut.
Nach der Korrektur von
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g) genügt
eine gezielte Nachschau allein dieser Stelle.

---

## Nachschau

**Gegenstand:** `git diff f2ffdfb7d..23bd88239`, Commits `9bf73e5f0` (Lastenheft 0.105.1, Berichtigung nach Review) und
`23bd88239` (Policy-Antrag §7). **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17. Dies ist die einzige Nachschau; was
offen bleibt, geht an einen Folge-Slice oder an den Verfasser.

**Verdikt: merge-blockierend nein.** H1 und H2 sind geschlossen, ebenso M2, M3, L1, L3, L5 und L6. Teilweise offen
bleiben M1 (Reichweite über Mandanten) und L2 (Quellen); L4 ist nicht angefasst. Keiner dieser Reste blockiert.

| Finding | Ausgang | Beleg am Stand `23bd88239` |
|---|---|---|
| H1 | geschlossen | [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g) nennt für die Vertrauenskonfiguration „Audit-Integrität nach b) und die Privilegientrennung nach a)“ und nimmt „den Notfallentzug nach [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) und die Schutzoperation nach [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k)“ von der getrennten Freigabe aus. Das ist der Wortlaut des Identitäts-Antrags („Audit-Integrität und Privilegientrennung für Änderungen der Vertrauenskonfiguration“), aufgelöst über die Definition in a). Der Widerspruch zu [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) und [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k) ist weg. Dass keine Änderung allein durch die zu prüfende Quelle autorisiert wird, steht weiter in [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) a). |
| H2 | geschlossen | Für die Register gilt allein „die Audit-Integrität nach b)“; die Isolation trägt [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), wo die Register genannt sind. Das ist der Auftrag des Policy-Antrags („Isolation und Audit-Integrität“); [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) b) und [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) a) sind nicht mehr berührt. |
| M1 | teilweise | Der Satz „Fall der Schutzoperation“ ist aus [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) entfernt. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Beschreibung, i) und j), [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g), [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und g) und das Glossar führen beide jetzt nebeneinander („eine Schutzoperation … und ein Notfallentzug“), jede mit ihrer eigenen Autorisierung aus h) bzw. k). Das ist widerspruchsfrei. Während der Sperren nach einem Restore laufen beide sofort ([LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) c), [LH-FA-61](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) f) und j)). Offen bleibt die Reichweite eines Notfallentzugs über die Mandanten des Security Officers hinaus. Sie stammt aus dem Antrag und gehört an die Spezifikation. |
| M2 | geschlossen | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) bindet die IAM-Spezifik an „die Festlegungen, die an die Identitätsverwaltung gebunden sind“, und erhält, „was nach ihr ohne IAM nutzbar ist ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j))“. Die Lesart „nur mit IAM“ ist ausgeschlossen. |
| M3 | geschlossen | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c) gilt nur, „soweit ein Driving Adapter des Frameworks sie terminiert“; sonst verweist er auf [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) c). Für die Grenzen gibt es jetzt einen Fall in [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) a). |
| L1 | geschlossen | Die Beschreibung von [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) nennen beide Wege. |
| L2 | teilweise | Der Satz zum Audit der Abweisung und die Ausnahmeliste in [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) nennen jetzt auch die Vertrauensdomäne. Eine abgewiesene Quelle von Sicherheitsinformationen nennen sie nicht. Die Lesart „explizite Mandantenbindungen“ in [LH-FA-60](../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a) gegen „ausdrücklich alle“ bleibt offen. LOW, nicht blockierend. |
| L3 | geschlossen | [LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy): „der gemessene Wert (Dauer und Fehlerrate) nicht; gemessen wird bis dahin im Lastprofil von [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance)“. |
| L4 | offen | [LH-RB-07](../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) ist unverändert. Wortlaut ohne Wirkung, nicht blockierend. |
| L5 | teilweise | g) ist in [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) jetzt richtig eingerückt; PEP, PDP, „Security“ und „Trust“ bleiben unerklärt. |
| L6 | geschlossen | §7 des Policy-Antrags sagt „angenommen (2026-12-17); das Lastenheft führt ihn ab Version 0.104.0“. |

**Zusätze des Architects:**

- **Grenzfälle in [LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise) a)** („je Grenze nach
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c) ein
  Nachweis genau auf der Grenze (angenommen) und einer darüber (abgewiesen)“): gedeckt. Das ist die Prüfform einer
  Zusage, die der Identitäts-Antrag für
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) verlangt
  („Grenzen für Pfadlänge, Statusabfragen und Größe der Nachweise“), in der Form des Kriteriums „Boundary“ von
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz). Es entsteht
  keine neue Zusage.
- **„soweit ein Driving Adapter des Frameworks sie terminiert“ in
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c):** gedeckt
  und keine Erweiterung, sondern eine Engführung. Sie hält den Auftrag „Konfigurationsregeln für die TLS-Verbindungen
  der Nachweisprofile“ mit dem Out-of-Scope von
  [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) („Terminierung von
  TLS-Verbindungen“) zusammen. Für die Verbindung, die die Anwendung terminiert, gelten weiter
  [LH-FA-56](../../spec/lastenheft.md#lh-fa-56--providerneutrale-verifikation-und-principal-bindung) c) und BSI
  TR-02102-2 nach [LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben). INFO:
  Terminiert kein ausgelieferter Driving Adapter TLS, ist der erste Halbsatz leer. Das ist eine benannte Grenze ohne
  Schutzwirkung.

**Form von 0.105.1:** zulässig. Eine Patch-Version für eine Berichtigung hat Vorbild (0.3.1 „Reviewkorrekturen“). Das
Lastenheft ist Draft, und die Berichtigung ist eine eigene, reviewte Änderung, die allein `spec/lastenheft.md` berührt.
Sie vollzieht die Annahme der drei genannten Anträge treu nach und fügt keine neue Zusage hinzu. Die Historienzeile
nennt die drei Anträge mit Titel als Text ohne Link und deckt die geänderten Stellen ab:
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g),
[LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), das Glossar,
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) c),
[LH-QA-42](../../spec/lastenheft.md#lh-qa-42--nachweis-der-identitätsnachweise),
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und
[LH-QA-43](../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy). Die Decken-Regel ist in allen geänderten
Zeilen eingehalten.
