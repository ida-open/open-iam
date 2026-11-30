# Review-Report: slice-013-review-autorisierung-audit-mandanten — 2026-11-30, Folgelauf

**Review-Art:** Spec-Review, Folgelauf nach Ende-Regel 2 des Leitfadens. Er prüft allein, was der erste Lauf
(`2026-11-30-slice-013.md`) unter „Ungeprüft und Grenzen des Laufs“ offen gelassen hat:

- a) `SPEC-129`, `SPEC-253`, `SPEC-341`, `SPEC-359`, `SPEC-360`, `SPEC-362`, `SPEC-363`, `SPEC-365`, `SPEC-366`,
  `SPEC-408`, `SPEC-423`, `SPEC-424`, `SPEC-425`, gegen alle fünf Prüffragen;
- b) [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und h) mit `SPEC-386`, `SPEC-401`,
  `SPEC-402`, `SPEC-404`, mit Umgehungs- und Aussperrszenarien
  (Beobachtung `BEO-ALL/urheberregeln-oeffnen-ketten`);
- c) die zuvor nur nach Stichworten durchsuchten Fallreihen, soweit sie Prüffrage 4 entscheiden;
- d) die zuvor auszugsweise gelesenen ADRs und die Belege zum Gebiet.

Findings des ersten Laufs sind nicht wiederholt; wo eines berührt ist, steht seine Kennung (`H-`, `M-`, `L-`, `I-`).

**Gegenstand:** Stand `ab8cdcd` auf `main`; `spec/` unverändert. Nicht festgeschrieben und nicht Gegenstand sind die
Planänderungen an `slice-015` und `slice-024` bis `slice-026` und der Bericht des ersten Laufs.

**Skill:** `.harness/skills/reviewer.md` Version 4 @ `ab8cdcd`
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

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

- `slice-013-review-autorisierung-audit-mandanten` (Plan), §Bezug; Bericht des ersten Laufs
- Lastenheft: [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); soweit eine Prüffrage
  es verlangt [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [`LH-FA-52`](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)
- ADRs (alle `Proposed`), Entscheidung und Konsequenzen:
  [`ADR-0022`](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [`ADR-0023`](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [`ADR-0029`](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md),
  [`ADR-0030`](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md),
  [`ADR-0039`](../plan/adr/0039-keycloak-als-identity-provider-der-referenzanwendung.md),
  [`ADR-0040`](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [`ADR-0043`](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [`ADR-0044`](../plan/adr/0044-vertrag-des-policy-ports.md),
  [`ADR-0045`](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [`ADR-0046`](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [`ADR-0047`](../plan/adr/0047-zielaenderungen-mit-zweiter-person.md),
  [`ADR-0048`](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [`ADR-0049`](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
  [`ADR-0050`](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [`ADR-0051`](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md),
  [`ADR-0052`](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [`ADR-0053`](../plan/adr/0053-genehmigungsstufen-und-vertretung.md),
  [`ADR-0054`](../plan/adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md),
  [`ADR-0062`](../plan/adr/0062-zugangsdaten-ueber-secretprovider.md)
- Belege zu [`ADR-0030`](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) (vollständig) und zu
  [`ADR-0038`](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) (Anfang der Ausgabe)
- Sicht: Stellen, die die Abschnitte unter a) und b) nennen; Slices in `open/` nach Gegenständen durchsucht

**Spalte Quelle:** Sie nennt zuerst die Prüffrage (P1 bis P5).

---

## Findings

### HIGH

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-H-1 | HIGH | Die externe Kennung eines Ziels ist bei LDAP der Distinguished Name und bei Datenbankkonten der Rollenname; sie steht im Auftrag und als `externalId` im Objekt `account`, also in Objektzustand und Historie. Nichts schließt aus, `namingAttribute` oder das Abgleichsmerkmal aus einem pseudonymisierten Attribut zu füllen (etwa dem Anmeldenamen des Happy Path): Dann liegt dessen Klartext in Objektzustand und Auftrag, was das Lastenheft ausschließt. | P1 · [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Wirkungsbereich gegen [`LH-FA-05`](../../spec/lastenheft.md#lh-fa-05--provisionierung) (Auftrag speichert die externe Kennung); `SPEC-253` Nr. 10 b), `SPEC-138` Nr. 1, `SPEC-363` Nr. 8 | `spec/specification.md` · „Schlüsselwerte in kanonischer Textform, bei Datenbankkonten der Rollenname“ | nein — `SEC-23` und `PSEUDO-E2E-007` nennen keine Abbildung, die die Kennung aus dem Attribut bildet | Klartext eines geschützten Werts in einer technischen Kennung |
| F2-H-2 | HIGH | `SPEC-425` Nr. 3 h) sagt, ein Angebot ohne `approvalRequired` habe keine Zustimmenden; das Lastenheft verlangt die Genehmigung jeder Anfrage, auch ohne Kennzeichen, und für Zugriffe sinngemäß. Was ein Antrag auf ein solches Angebot tut, ist nirgends gesagt; wer ihn ohne Zustimmung ausführt, gibt der eigenen Person den Zugriff allein, und `SPEC-402` Nr. 9 a) setzt dann `OWN_ASSIGNMENT`, weil die Bedingung ohne Zustimmende leer erfüllt ist: Die antragstellende Person gilt für die Folgen nicht als auslösend. Gegen die Ausführung ohne Zustimmung sprechen die Übergänge in `SPEC-310` Nr. 2 und `SEC-69`; dann bliebe ein solcher Antrag bis zum Verfall offen, obwohl der Katalog ihn anbietet. | P1 · [`LH-FA-52`](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) d), [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) c), [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) „von anderen genehmigten“; [`ADR-0054`](../plan/adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md) Nr. 4 (dieselben Stufen) | `spec/specification.md` · „ein Angebot ohne `approvalRequired` hat keine Zustimmenden“; „zählende Zustimmende dieselbe Person ist wie er. Zustimmende erhalten kein `onlyBy`.“ | nein — `SEC-69` nennt „Angebot ohne Genehmigung“, legt aber nicht fest, was ein Antrag darauf tut | Genehmigungspflicht und Ausnahme für den Fall ohne Zustimmende offen |
| F2-H-3 | HIGH | Beim Antrag auf Entzug eines eigenen Zugriffs (`REVOKE`) zählt die antragstellende Person bei der Prüfung auf eigene Vorteile nicht. Trägt der Zugriff ein Verbot gegen sie, fällt es mit der Zustimmung einer unbeteiligten Person weg, während direktes Entfernen, `AccessGrantPort.revoke` und der Entzugsantrag einer Rolle mit derselben Wirkung abgewiesen werden. Die Sicht sagt, der Antragsteller sei nicht ausgenommen. | P1 · [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h); `SPEC-425` Nr. 3 d) gegen `SPEC-310` Nr. 4 g), `SPEC-386` Nr. 2 und Nr. 7 b), `spec/architecture.md` (Ausnahme für Zustimmende) | `spec/specification.md` · „des Antragstellers, zählt dieser nicht.“ (`SPEC-425` Nr. 3 d)) | nein — `GOV-E2E-033` nennt allein ein Verbot gegen „die Handelnde“ | Selbstausschluss auf einem von mehreren Wegen ausgenommen |

### MEDIUM

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-M-1 | MEDIUM | Bei der Freigabe einer Rollenänderung zählt der Vorschlagende als Handelnder, bei der Freigabe einer Angebotsänderung nicht. Liest eine Regel einen Wert des Angebots, kann der Vorschlagende zwischen Vorlage und Freigabe die eigene Eingabe ändern (ohne Gewinn am alten Stand) und gewinnt mit der Freigabe, die allein die freigebende Person prüft. | P1 · [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h); `SPEC-386` Nr. 2 gegen `SPEC-423` Nr. 3 c) und `SPEC-402` Nr. 2 (`APPROVAL`) | `spec/specification.md` · „bei einer Rollenänderung, einer Zugriffsanfrage und dem Start einer Kampagne auch die früher an ihr“ | nein | Handelnde je Weg verschieden bestimmt |
| F2-M-2 | MEDIUM | Wird ein Organisationsbefehl, der Rechterelevantes ändert, mit `POLICY_LIMIT_EXCEEDED` oder `POLICY_UNAVAILABLE` abgewiesen, verlangen `SPEC-386` Nr. 5 und `SPEC-388` Nr. 3 ein Audit-Ereignis; `SPEC-341` Nr. 3 führt beide Codes nicht und schickt die übrigen Ablehnungen ins Log. | P1 · [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) h) | `spec/specification.md` · „`SOD_CONFLICT` und die Abweisung einer entscheidenden Handlung der Commands dieser Ports; übrige Ablehnungen“ | nein | Audit einer Abweisung je Abschnitt verschieden |
| F2-M-3 | MEDIUM | Dass eine Änderung eines Angebots zu eigenen Gunsten mit `OWN_ADVANTAGE_REJECTED` abgewiesen wird, prüft kein Fall; `GOV-E2E-029` führt den Code nicht, und `SEC-67` bis `SEC-69` ändern keinen Wert eines Angebots zu eigenen Gunsten. | P4 · `SPEC-423` Nr. 3 c) | `spec/specification.md` · „**Vorteil:** Für die geänderten Werte des Angebots gelten SPEC-386 Nr. 4 und SPEC-404“ | nein | Zusage ohne Kriterium |
| F2-M-4 | MEDIUM | Dass `exemptAt` an den Urhebern entfällt, wenn ein Zugriff anders als durch eine `REVOKE`-Anfrage endet, prüft kein Fall. Ein stiller Ausfall lässt Zustimmende aus den Folgen dieses Endes etwas gewinnen. | P4 · `SPEC-402` Nr. 9 j) | `spec/specification.md` · „einer `REVOKE`-Anfrage, entfällt es an den Urhebern dieses Endes“ | nein | Zusage ohne Kriterium |
| F2-M-5 | MEDIUM | Dass die Quellattribute der Abbildungen nicht abgeschlossener Aufträge geschützt bleiben, prüft kein Fall. Ohne den Schutz ändert eine Person nach einer neuen Abbildung das Merkmal, das ein offener Auftrag noch verwendet. | P4 · `SPEC-365` Nr. 4 b) | `spec/specification.md` · „der Abbildungen nicht abgeschlossener Aufträge, bei berechneten ihre Eingaben“ | nein | Zusage ohne Kriterium |
| F2-M-6 | MEDIUM | Dass ein Lauf ein Abgleichsmerkmal außerhalb von `checkedMatchAttributes` nicht ändert, prüft kein Fall; `QUE-E2E-016` prüft das Zurückhalten für Beteiligte und die Abweisung der Freigabe. | P4 · `SPEC-361` Nr. 4 mit `SPEC-365` Nr. 4 d) | `spec/specification.md` · „nur, wenn es in `checkedMatchAttributes` der Konfiguration steht“ | nein | Zusage ohne Kriterium |
| F2-M-7 | MEDIUM | Dass nach einem Restore laufende und angehaltene Läufe `EXPIRED` mit `RESTORE` werden, nicht mehr freigebbar sind und ihre gehaltenen Werte verlieren, prüft kein Fall; `QUE-E2E-020` führt den Restore allein für Vermerke. | P4 · `SPEC-366` Nr. 8 | `spec/specification.md` · „`HELD` und `APPLYING` werden `EXPIRED` mit `RESTORE`“ | nein | Zusage ohne Kriterium |
| F2-M-8 | MEDIUM | Dass nach einem Restore `autoAdopt` aus ist, prüft kein Fall; `POL-E2E-053` verlangt allein `EXPIRED` der offenen Änderung. Ein stiller Ausfall übernimmt vorhandene Konten ohne neue Freigabe. | P4 · `SPEC-366` Nr. 8, `SPEC-408` Nr. 8 | `spec/specification.md` · „`autoAdopt` ist aus, und offene Änderungen“ | nein | Zusage ohne Kriterium |
| F2-M-9 | MEDIUM | Dass gehaltene Werte beim Ersetzen eines angehaltenen Laufs und beim Entfernen der Quelle entfallen, prüft kein Fall; `QUE-E2E-010` prüft allein den Zustand, `QUE-E2E-012` das Anwenden. | P4 · `SPEC-360` Nr. 9, [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) m) | `spec/specification.md` · „`SUPERSEDED` setzt, mit der Freigabe ihrer Pseudonymformen“ | nein | Zusage ohne Kriterium |

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-L-1 | LOW | `SPEC-382` Nr. 5 nennt für die Verarbeitung bei jeder Umsetzung die Prüfung auf Vorteile nach `SPEC-386` Nr. 8; nach `SPEC-386` entfällt mit eigener Umsetzung die Prüfung der Rechte. Ohne Modell lässt sich ohnehin nichts prüfen. | P1 · [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) | `spec/specification.md` · „für c) gilt SPEC-361, für f) die Prüfung auf Vorteile mit den für die Wirkung auslösenden Urhebern“ | nein | Wortlaut widerspricht sich ohne Wirkung |
| F2-L-2 | LOW | `SPEC-267` Nr. 12 sagt, die Google-Endpunkte böten neben der RSA-Kette eine ECDSA-Kette; der abgelegte Lauf zeigt in beiden Handshakes allein die ECDSA-Kette. Am Verhalten ändert das nichts. | P2 · [`LH-FA-15`](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), Beleg zu [`ADR-0030`](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) | `spec/specification.md` · „bieten neben der RSA-Kette eine ECDSA-Kette“ | nein | Aussage über Fremdsystem ohne Beleg |

### INFO

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F2-I-1 | INFO | Mit eigener Policy fragt die Verarbeitung den Port nicht, und die Rechte prüft niemand: Ein Prozess kann der auslösenden Person über Beziehungen oder Attribute Rechte geben. Nicht gezählt, weil `SPEC-386`, [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und die Konsequenzen von [`ADR-0043`](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) und [`ADR-0045`](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) die Grenze benennen. Die Zeile der hingenommenen Bedrohungen in [`ADR-0046`](../plan/adr/0046-urheber-und-prozessbefehle.md) sagt ohne diese Grenze „bleiben abgewiesen“. | [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `spec/specification.md` · „Mit einer eigenen Umsetzung entfällt die Prüfung der Rechte“ | nein | Benannte Grenze |
| F2-I-2 | INFO | Neu gelesene ADRs zu Findings des ersten Laufs: [`ADR-0022`](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md) benennt das Verhalten aus `M-8` unter Konsequenzen, nicht in der Tabelle der hingenommenen Bedrohungen. [`ADR-0022`](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md) Nr. 6 d) und [`ADR-0023`](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Nr. 5 lassen die Installation die Schlüssel entfernen, [`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md) die Vernichtung außerhalb des Frameworks (zu `H-3`). [`ADR-0029`](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) und [`ADR-0030`](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) bestätigen, dass die Schlüssellänge der Tokens nicht einstellbar ist (zu `M-9`). | Maintainability | `docs/plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md` · „unterliegt ihr nicht“ | nein | Beleg zu früherem Finding |
| F2-I-3 | INFO | `M-10` bis `M-15` sind gegen alle Fallzeilen und die Anmerkungen zu `SEC-05`, `SEC-13`, `SEC-17` und `SEC-29` gehalten und bestehen. | P4 | `spec/specification.md` · „### SPEC-057“ | nein | Bestätigung |

## Befunde außerhalb des Gebiets

Sie behalten ihre Kategorie und blockieren `slice-013` nicht.

| ID | Kategorie | Befund | Quelle | Pfad | Zuständig | Klasse |
|---|---|---|---|---|---|---|
| F2-X-1 | HIGH | Das Lastenheft sagt, kein Lauf lege eine gelöschte Identität neu an; `SPEC-362` Nr. 3 nimmt eine Quelle mit anderem Korrelationsmerkmal aus. | P1 · [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) | `spec/specification.md` · „erkennt eine gelöschte Identität nicht.“ | `slice-014`; schon geführt von `slice-009` (`THR-043`) | Benannte Grenze hebt eine Zusage auf |
| F2-X-2 | MEDIUM | Die Anleitung zur eigenen Policy nennt als fehlend allein die Prüfung bei Änderungen eines Principals und als weiter geltend für die Verarbeitung Konten und Zuordnungen; dass die Verarbeitung auslösenden Personen Rechte geben kann, steht nicht da. | [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a), g) | `docs/user/autorisierung-einrichten.md` · „bei den Änderungen eines Principals, für“ | kein Slice in `open/` | Anwenderdoku nennt eine Grenze zu eng |
| F2-X-3 | LOW | `SPEC-335` Nr. 4 lässt die Policy der Referenzanwendung über die Systemrolle entscheiden; nach `SPEC-382` Nr. 3 und `SPEC-187` Nr. 8 nennt sie allein `SystemRoleProvider`. | P1 | `spec/specification.md` · „`security-officer` (SPEC-202 Nr. 12) entscheidet die Policy der Referenzanwendung.“ | `slice-017` | Wortlaut widerspricht sich ohne Wirkung |

## Je Stelle

„Ohne Finding“ gilt für alle fünf Prüffragen; die Grenzen stehen unter „Ungeprüft“.

| Stelle | Finding | Negativbefund |
|---|---|---|
| `SPEC-129` | — | Codes und Status gegen die Fehlercode-Tabellen abgeglichen: jeder definierte Code hat Status oder steht in der Liste ohne Status |
| `SPEC-253` | F2-H-1 | Typmodul, Registrierung, Erweiterung, Eindeutigkeit, verwaltete Typen, verlangte Typartefakte: ohne Finding |
| `SPEC-341` | F2-M-2 | Ports, Berechtigungen, Ereignisse, Datensätze, Mandant, Löschen, Restore, Serialisierung: ohne Finding |
| `SPEC-359` | — | Auslösen, Planung, Anwenden, Wiederaufnahme, Probelauf, Bericht: ohne Finding |
| `SPEC-360` | F2-M-9 | Zählung, Zeitfenster, Anhalten, Freigabe, Verfall, Löschen: ohne Finding |
| `SPEC-362` | F2-X-1 | Suchwert, Entstehen und Aufheben, Ablage, Anwenden, Mandant: ohne weiteres Finding |
| `SPEC-363` | F2-H-1 | Lesen, Einstufung, Zuordnung, Maskierung, Löschen: ohne weiteres Finding |
| `SPEC-365` | F2-M-5, F2-M-6 | Einstellung, Reihenfolge am gefundenen Objekt, Eigentumsnachweis, Bestätigung, Ablösen: ohne Finding auf Widerspruch |
| `SPEC-366` | F2-M-7, F2-M-8 | Ports, Berechtigungen, Audit, Ereignisse, Datensätze, Mandant, Datenschutz: ohne weiteres Finding |
| `SPEC-408` | F2-M-8 | Vorlegen, Freigabe, Personenvergleich, Neuableitung, kein anderer Weg, Audit: ohne weiteres Finding |
| `SPEC-423` | F2-M-1, F2-M-3 | Definition, Zustände, eigener Zugriff, Selbstbenennung, Löschen: ohne Finding |
| `SPEC-424` | — | Zugriffsschranke, Verantwortliche und Ausschluss, Kardinalität, Zeitsteuerung, Austritt und Löschen: ohne Finding |
| `SPEC-425` | F2-H-2, F2-H-3 | Datensatz, Antrag, Ausnahme für Zustimmende, Ausführung, Entfall: ohne weiteres Finding |
| `SPEC-386` | F2-M-1 | Rechterelevantes, Vergleich, Vorschau berechneter Werte, Nebenläufigkeit, Rollen und Zuweisungen, Vermerk: ohne weiteres Finding |
| `SPEC-401` | — | Befehlsmenge, Bedingungen, Aufrufweg, Activity: ohne Finding |
| `SPEC-402` | F2-H-2, F2-M-4 | Erzeuger, Weitergabe, Frist und Prüfwert, fehlende und gebundene Urheber: ohne weiteres Finding |
| `SPEC-404` | — | Eingaben, Wege, Vergleich, Aufwand, Vertrag, Zielkonfiguration: ohne Finding |
| [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) | F2-H-2, F2-H-3, F2-M-1, F2-I-1 | Kriterien zu den Zusagen von g) und h) vorhanden (P4); kein Satz ohne Zusage und kein Stand (P3) |

## Umgehungs- und Aussperrszenarien

Ohne Finding blieben:

- Umgehung: zwei nur gemeinsam begünstigende Änderungen, auch zwei Zustimmungen mit geteilter Sperre (die Ausführung
  erhöht den Rechtezähler und prüft erneut); Zugriffsantrag auf eine Rolle ohne Genehmigungskennzeichen (er braucht
  Zustimmende); Verlängerung als Verkürzung (`SPEC-315` Nr. 3 a) schließt sie aus); Prozess auf verwaltete Relationen,
  fremde Zuweisungen und geschützte Merkmale; Aktivierung und Zielfreigabe mit früher geprüften Änderungen (im Umfang
  der Ausnahmen des Lastenhefts); Zurückschreiben und Vermerk.
- Aussperrung: Entzüge und zeitgesteuerte Übergänge bei nicht auswertbarer Policy oder fehlenden Urhebern; Vermerk
  (Rückweg über Eingaben und Bestätigen); Wiederholung ohne Versuchszählung.
- Benannt und nicht gezählt: Arbeit einer Activity außerhalb ihres Ausführungskontexts; ein späterer entziehender
  Prozessschritt unterbleibt nach einer Abweisung; Principal ohne zugeordnete Identität.

## Prüffragen: was geprüft wurde

| Prüffrage | Gegenstand | Ergebnis |
|---|---|---|
| P1 Widerspruch | Abschnitte unter a) und b) gegen Lastenheft, `SPEC-310`, `SPEC-348`, `SPEC-382`, `SPEC-388`, Sicht-Stellen und ADRs | F2-H-1 bis F2-H-3, F2-M-1, F2-M-2, F2-L-1, F2-X-1, F2-X-3 |
| P2 Mehr versprochen als belegt | Schutzwirkungen und Verhalten von Fremdsystemen; Beleg zu [`ADR-0030`](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) | F2-L-2; die Zieltabelle in `SPEC-365` Nr. 3 siehe „Ungeprüft“ |
| P3 Keine Zusage | [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h); Abschnitte nach Wörtern eines Standes durchsucht | ohne Befund |
| P4 Prüfbar | Kritische Festlegungen gegen alle Fallzeilen (Volltext, maschinell durchsucht und einschlägige gelesen) | Stellen ohne Prüfung: F2-M-3 bis F2-M-9, jede einzeln; dazu ohne Fall F2-H-1; für F2-H-2 legt kein Fall das Verhalten eines Antrags fest |
| P5 Eigener Weg | Geschlossene Mengen und Verbote: Befehle eines Prozesses, Typergänzungen, ein Angebot je Beziehungsart, Eigentumsnachweis, kein Abbruch eines Laufs (`SPEC-359` Nr. 8; die Sperre des Mandanten hält ihn an) | ohne Befund |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` — Decken-Regel, Stand statt Zielbild in den geprüften Stellen | geprüft, ohne Befund |
| `spec/architecture.md` — Stellen zu den Abschnitten | geprüft, ohne Befund über F2-H-3 hinaus |
| `docs/plan/adr/` — gelesene ADRs | geprüft: keine nimmt F2-H-1 bis F2-H-3 als Bedrohung an |
| `docs/plan/adr/belege/` | geprüft im Umfang unter „Eingangs-Kontext“: ohne Befund über F2-L-2 hinaus |
| `docs/plan/planning/open/` | geprüft: kein Slice außerhalb der Welle führt den Gegenstand eines HIGH oder MEDIUM des Gebiets |

## Ungeprüft und Grenzen des Laufs

- **ADRs:** nicht gelesen sind [`ADR-0002`](../plan/adr/0002-code-first-objektmodell.md),
  [`ADR-0016`](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md),
  [`ADR-0018`](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
  [`ADR-0019`](../plan/adr/0019-web-framework-referenzanwendung-betriebsadapter.md),
  [`ADR-0028`](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md),
  [`ADR-0038`](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) und
  [`ADR-0059`](../plan/adr/0059-sammelanfrage-als-gebuendelte-einzelanfragen.md); nur auszugsweise
  [`ADR-0003`](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [`ADR-0006`](../plan/adr/0006-transaktionale-outbox.md),
  [`ADR-0009`](../plan/adr/0009-zentraler-business-logic-catalog.md),
  [`ADR-0010`](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
  [`ADR-0011`](../plan/adr/0011-threat-modeling-und-security-architecture.md),
  [`ADR-0026`](../plan/adr/0026-lebenszyklus-der-identitaet.md) und
  [`ADR-0060`](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md). Grund: Umfang; sie waren beim ersten Lauf nicht
  auszugsweise gelesen, und die beiden großen zur Provisionierung sind Gegenstand von `slice-015`. Einige ADRs wurden
  darin allein auf F2-H-1 durchsucht.
- **Belege:** zu [`ADR-0016`](../plan/adr/0016-identity-provider-und-provisioning-connector-integration.md) und
  [`ADR-0018`](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) nicht gelesen. Die Zusagen der Zieltabelle
  in `SPEC-365` Nr. 3 über Fremdsysteme sind deshalb nicht gegen Belege gehalten (P2); Grund: Umfang, Gegenstand von
  `slice-015`.
- **Fallreihen:** Die Vertragsfälle in Prosa und die Reihen zu Lebenszyklus, Persistenz und Isolation sind nicht
  zeilenweise gelesen; „kein Fall“ stützt sich auf die Volltextsuche über alle Fallzeilen und die gelesenen Reihen zu
  Autorisierung, Governance, Organisation, Quellen und Bestandsaufnahme (Governance 001 bis 027 gekürzt).
- **Außerhalb des Gebiets:**
  [`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [`LH-FA-46`](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) und
  [`LH-FA-52`](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) sind mitgelesen, nicht
  geprüft.
- **Messungen:** kein Netz, keine Container; Mermaid-Diagramme nur, soweit in den gelesenen Stellen enthalten.

## Summary

| Kategorie | Gebiet | außerhalb |
|---|---|---|
| HIGH | 3 | 1 |
| MEDIUM | 9 | 1 |
| LOW | 2 | 1 |
| INFO | 3 | 0 |

**MEDIUM je Prüffrage:** P1 zwei (F2-M-1, F2-M-2) · P4 sieben (F2-M-3 bis F2-M-9) · P2, P3, P5 keines.

**Finding-Klassen dieses Laufs:** Zusage ohne Kriterium (F2-M-3 bis F2-M-9; derselbe Typ wie `M-10` bis `M-15`) ·
Klartext in technischer Kennung · Ausnahme für den Fall ohne Zustimmende offen · Selbstausschluss auf einem Weg
ausgenommen · Handelnde je Weg verschieden · Audit einer Abweisung je Abschnitt verschieden.

## Verdikt

**Merge-blockierend:** ja — drei HIGH dieses Laufs sind offen, zusätzlich zu den acht des ersten Laufs; keines führt ein
Slice in `open/`.

**Entscheidung des Nutzers nötig:** F2-H-1 (pseudonymisierte Attribute als Quelle einer externen Kennung abweisen oder
die Kennungen im Lastenheft ausnehmen), F2-H-2 (braucht ein Antrag auf ein Angebot ohne Genehmigungskennzeichen
Zustimmende), F2-H-3 (zählt die antragstellende Person beim Entzug des eigenen Zugriffs, oder genügt die fremde
Zustimmung).

**Übergabe:** Findings gehen mit denen des ersten Laufs an den Autor der Korrekturen; die Finding-Klassen in die
Closure-Notiz des Slice. Der Report ersetzt keine Verifikation.
