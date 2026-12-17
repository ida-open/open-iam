# Review-Report: CR Einschränkungen nach Restore, CR Personen im Export und Klarstellungen — 2026-12-17

**Review-Art:** Plan/Dokument (Spec-Review nach MR-005 an Change Requests) — fünf Anträge gegen Lastenheft,
gegeneinander und gegen die Form der Change Requests (MR-006). Die DoD gibt es nicht; ein Antrag ist keine Quelle.

**Gegenstand:** Zweig `cr-ueberarbeitung`, Commits `4f66f8ecd`, `ac7a1935b`, `d6179ed65`, `71824f392`, `171f1ef72` (Diff
`f671b413e..HEAD -- docs/plan/cr/`). Neu: `docs/plan/cr/CR-einschraenkungen-ueberdauern-den-restore.md` (Restore-CR),
`docs/plan/cr/CR-personen-im-berechtigungsexport.md` (Personen-CR). Geändert: `docs/plan/cr/CR-dynamische-blf-policy.md`
(Policy-CR), `docs/plan/cr/CR-kryptografische-identitaetsnachweise.md` (Security-CR),
`docs/plan/cr/CR-fachdomaenenunabhaengige-provisionierung.md` (Provisionierungs-CR). Alle Status „Vorgeschlagen“.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (Abschnitt Spec-Review, sinngemäß; Gebiet = die Kennungen der
Folgeänderungs-Tabellen und der geänderten Absätze) **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- [MR-006](../../harness/conventions/MR-006-change-requests-im-repository.md): Ein CR ist ein Antrag, kein Rang der
  Source Precedence; kein normativer Verweis auf einen anderen Antrag.
- `spec/lastenheft.md`, Wortlaut samt Akzeptanzkriterien:
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) (Beschreibung, Abschnitte „Ablage
  außerhalb der Datenhaltung“ und „Löschung nach Restore“),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) a) bis e) und m),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Beschreibung, d), i) bis k),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) a) bis d),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) f) und g),
  [LH-FA-41](../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) h) und i),
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis g),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Satz zu Sperrvermerken), Glossar
  „Dieselbe Person“, „Security Officer“, „Berechtigungsbericht“.
- `docs/plan/cr/CR-dynamische-blf-policy.md` Neubewertung a) bis k) samt Kriterien, §5 und §8 im ganzen; Security-CR
  „Vertrauensanker, Widerruf und Wiederanlauf“; Provisionierungs-CR j), l), Kriterien und §4.
- Vorbericht `docs/reviews/2026-12-13-cr-dynamische-policy-und-identitaetsnachweise-review.md` (Klassen der Findings M4,
  M5, M7, M8).
- Lastenheft der Zero-Trust-Reference (Arbeitskopie neben dem Repo), nur zur Lesart der Anträge:
  `ZTR-LH-FA-04` <!-- d-check:ignore (Kennung der Zero-Trust-Reference) -->,
  `ZTR-LH-FA-05` <!-- d-check:ignore (Kennung der Zero-Trust-Reference) -->,
  `ZTR-LH-FA-17` <!-- d-check:ignore (Kennung der Zero-Trust-Reference) -->
  und `ZTR-AT-03` <!-- d-check:ignore (Kennung der Zero-Trust-Reference) -->.
- `AGENTS.md` (Hard Rules).

**Vorgegebene Richtung** (Entscheidung des Menschen, kein Befund): Journal der Einschränkungen in der Ablage nach
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) mit Sperre, `LEFT`, gelöster Zuordnung,
beendeter Zuweisung bzw. beendetem Zugriff; Eintrag in der Transaktion, Einschränkung gilt auch ohne Ablage mit
gemeldetem Rückstand; Anwenden bei der Initialisierung vor allem anderen; nach angegebenem Restore Anhalten erlaubender
Aufträge bis zur auditierten Freigabe, Entzüge sofort, RTO unverändert; Personen-Export nach
[LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte); Reihenfolge Restore-CR, Security-CR, Policy-CR,
Personen-CR unabhängig. Geprüft wurde die Umsetzung, nicht die Richtung.

**Budget:** fünf Anträge, rund 1.380 Zeilen, davon 473 neu oder geändert; ein Lauf. Nicht geprüft: der übrige Text von
Policy-CR, Security-CR und Provisionierungs-CR außerhalb der genannten Abschnitte (im Vorbericht geprüft);
`spec/specification.md` und ADRs (kein Antrag berührt eine `SPEC-*` oder ADR normativ).

**Verdikt: annehmbar mit Änderungen.** Personen-CR: annehmbar mit Änderungen (M5, M6, M7). Restore-CR: H3 vor Annahme;
Policy-CR und Provisionierungs-CR: H1 bzw. H2 vor Annahme. Die vorgegebene Richtung ist widerspruchsfrei umgesetzt bis
auf die Stellen, an denen andere Anträge sie weiter auslegen, als sie reicht (H1, H2). Blockierend nach der Regel für
Reviews an einer Spezifikation (seit slice-382): H1, H2, H3 (Widerspruch zum Lastenheft nach Annahme), die mit
„blockiert“ markierten Teile von M5 und M6; alles Übrige geht an den Verfasser.

---

## Findings

### HIGH

**H1 — Policy-CR erklärt den IAM-Stand nach Restore für aktuell und stützt sich auf eine Sperre, die keine Entscheidung
sperrt**

- `kategorie`: HIGH · blockiert (Widerspruch im Lastenheft nach Annahme beider Anträge)
- `quelle`:
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
- `pfad`: `CR-dynamische-blf-policy.md` · „Aktuell ist nach einem Restore der Stand der wiederhergestellten Datenhaltung
  mit der bei der Initialisierung angewendeten Ablage“ (Neubewertung f), Z. 240) und „Die Bestätigung aus der Ablage
  deckt die eigenen Stände des Frameworks; für die IAM-Daten gilt die Wiederanlaufsperre nach“ (j), Z. 273); dagegen
  `CR-einschraenkungen-ueberdauern-den-restore.md` · „eine Sperre der Authentisierung oder der Entscheidungen der Policy
  nach einem Restore“ (§2, Nicht Gegenstand) und „Beziehungen und Attribute, aus denen Rechte folgen“ (Out-of-Scope:
  weiter auf dem Sicherungsstand)
- `befund`: Das Anhalten des Restore-CR hält allein erlaubende Provisionierungsaufträge an und schließt Entscheidungen
  der Policy ausdrücklich aus; Beziehungen, Attribute, Rollenänderungen und Modellstände bleiben auf dem
  Sicherungsstand. Der Policy-CR definiert genau diesen Stand als „aktuell“, sodass keine „nicht auflösbare
  Unsicherheit“ entsteht, und nennt für die IAM-Daten eine Sperre, die keine externe Freigabe sperrt. Versagensfall:
  Eine Beziehung, aus der ein Recht folgt, wird im Verlustfenster entfernt; nach dem Restore stellt der PDP einem PEP
  sofort eine neue Freigabe daraus aus. Das widerspricht dem eigenen Negativkriterium „Nach Restore wird eine alte
  Erlaubnis nicht reaktiviert“ (Z. 315) und der Gegenprobe in §5 „eine nach Neustart, Restore oder Reihenfolgewechsel
  wieder wirksame Erlaubnis lässt den Nachweis fehlschlagen“ (Z. 393): Eine Umsetzung nach Neubewertung f) besteht die
  Gegenprobe nicht, eine nach der Gegenprobe verletzt f). Die Grenze steht im Restore-CR, im Policy-CR ist sie als
  Schutz formuliert.
- `verifizierbar`: nein (Antragstext; Gegenlesen von Neubewertung f), j) gegen Restore-CR §2 und Out-of-Scope)
- `klasse`: Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt

**H2 — Provisionierungs-CR macht die Restore-Sperre nach j) leer und hängt l) an eine noch nicht angenommene Änderung**

- `kategorie`: HIGH · blockiert (Widerspruch innerhalb des Antrags und zum heutigen
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d))
- `quelle`: [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)
- `pfad`: `CR-fachdomaenenunabhaengige-provisionierung.md` · „Maßgebliche Grundlage ist die wiederhergestellte
  Datenhaltung mit der bei der Initialisierung angewendeten Ablage“ (j), Z. 95); „Die Restore-Regel nach j) gilt auch
  für die IAM-Provisionierung“ (l), Z. 110); Kriterium „Negative (Restore-Grundlage)“ (Z. 185) und „Boundary (Restore)“
  (Z. 137)
- `befund`: Für die generische Provisionierung ohne IAM gibt es weder Journal noch Anhalten (beides ist an Identität,
  Konto, Zuordnung und `security-officer` gebunden); die „maßgebliche Grundlage“ steht damit mit der Initialisierung
  fest, und die Sperre „bis zur sicheren Feststellung“ greift nie. Das widerspricht dem Satz „weder der externe
  Istzustand noch die wiederhergestellte Datenhaltung allein beweisen die Gültigkeit“ und dem eigenen Negativkriterium,
  nach dem die Änderung ohne externe Sicherungsnachweise gesperrt bleibt; ein im Verlustfenster vollzogener Entzug lebt
  in einer Fremddomäne ohne Sperre wieder auf. Zudem erklärt l) die Zuordnungen nach
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) für gültige Grundlage; nach dem
  heutigen Wortlaut sind das die wieder aufgelebten Zuordnungen, und der Provisionierungs-CR steht in keiner
  Annahmereihenfolge.
- `verifizierbar`: nein (Antragstext)
- `klasse`: Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt

**H3 — Restore-CR: Eintrag zu einer nicht bestätigten Einschränkung wird bei jeder Initialisierung ohne Policy
angewendet**

- `kategorie`: HIGH · blockiert (Widerspruch zu
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) „Jeder Übergang unterliegt der Policy“ in
  einer der beiden Lesarten)
- `quelle`: [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)
- `pfad`: `CR-einschraenkungen-ueberdauern-den-restore.md` · „Der Eintrag gehört zur Transaktion der Einschränkung.
  Bestätigt wird die Einschränkung, wenn der Eintrag in der Ablage steht“ (c), Z. 87); „Ob ein Eintrag enthalten ist,
  hält die Datenhaltung in der Transaktion der Einschränkung fest“ (d), Z. 95)
- `befund`: Die Ablage ist eine eigene Datenbank; „gehört zur Transaktion“ und „bestätigt, wenn der Eintrag in der
  Ablage steht“ lassen das Schreiben in die Ablage vor dem Abschluss der Transaktion zu. Scheitert die Transaktion
  danach (etwa am Versionskonflikt nach [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)),
  steht ein Eintrag ohne Vermerk in der Datenhaltung; d) wendet jeden nicht enthaltenen Eintrag bei jeder
  Initialisierung an, auch ohne Restore, ohne Erlaubnis der Policy und mit „als erfüllt“ geltenden Bedingungen.
  Versagensfall: ein abgewiesener Austritt wird beim nächsten Neustart vollzogen, die Löschfrist beginnt. Kein Kriterium
  verlangt, dass allein eine bestätigte Einschränkung angewendet wird.
- `verifizierbar`: nein (Antragstext)
- `klasse`: Ausnahme von einer Zusage unausgesprochen

### MEDIUM

**M1 — Kopfzusage „bestätigte Einschränkung gilt nach Restore“ weiter als c) und das eigene Negativkriterium**

- `kategorie`: MEDIUM · `quelle`: [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Steht
  ein Eintrag … noch nicht in der Ablage, wird er nach dem Restore nicht angewendet“)
- `pfad`: Restore-CR · „Eine bestätigte Einschränkung der Rechte einer Identität gilt nach einem Restore“ (Beschreibung,
  Z. 61); c) „ist die Ablage nicht erreichbar, gilt die Einschränkung trotzdem, wird bestätigt“; „Negative (Rückstand)“
  (Z. 178)
- `befund`: Bei nicht erreichbarer Ablage ist die Einschränkung bestätigt und gilt nach einem Restore vor dem Nachholen
  nicht; die Beschreibung sagt das Gegenteil, c) nennt zwei Bedingungen der Bestätigung im selben Absatz. Die Grenze ist
  im Negativkriterium benannt, die Kopfzusage verunklart ihre Reichweite.
- `verifizierbar`: nein · `klasse`: Zusage weiter als ihre benannte Grenze

**M2 — „Stammdaten“ ohne Abgrenzung gegen rechtswirksame Felder**

- `kategorie`: MEDIUM · `quelle`: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) (freigeschaltete
  Felder, „aus denen ein Zielsystem oder ein nachgelagerter Dienst Rechte oder eine Anmeldung ableiten kann“)
- `pfad`: Restore-CR · „Ein Auftrag, der allein Stammdaten ändert, läuft.“ (g), Z. 121)
- `befund`: Ein Auftrag, der ein freigeschaltetes rechtswirksames Feld auf den Wert des Sicherungsstands setzt, ist nach
  der einen Lesart Stammdaten und läuft während des Anhaltens, nach der anderen erlaubend und wartet. „Stammdaten“ ist
  im Lastenheft nur als Beispiel im Keycloak-Gegenstand
  ([LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) a)) genannt, nicht bestimmt.
- `verifizierbar`: nein · `klasse`: Begriff mit Schutzwirkung nicht definiert

**M3 — Journal: Beurlaubung weder enthalten noch ausgeschlossen; Begründung des Ausschlusses widerspricht §1**

- `kategorie`: MEDIUM · `quelle`: Skill „Vollständige Zuordnung“,
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)
- `pfad`: Restore-CR a) (Liste der Einschränkungen); Out-of-Scope · „Der Antrag beschränkt das Journal auf die
  Einschränkungen einer Identität, die das Lastenheft heute ausdrücklich verloren gibt“ (Z. 190)
- `befund`: `TEMPORARY_ABSENCE` deaktiviert die Konten
  ([LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)) und ist eine Einschränkung einer
  Identität; sie steht weder in a) noch unter Out-of-Scope, nach dem Restore reaktiviert der Abgleich die Konten still.
  Die Begründung des Ausschlusses passt nicht zum eigenen §1, nach dem Austritt und beendete Zuweisung gerade nicht
  ausdrücklich verloren gegeben sind, aber im Journal stehen.
- `verifizierbar`: ja (Liste a) und Out-of-Scope gegen die Gründe in
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)) · `klasse`: Folgeänderung lässt betroffene
  Anforderung aus

**M4 — Policy-CR stützt sich auf eine „Wiederanlaufsperre nach
[LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)“, die
nach Annahme dort nicht so heißt**

- `kategorie`: MEDIUM · `quelle`: MR-006,
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
- `pfad`: Policy-CR · „für die IAM-Daten gilt die Wiederanlaufsperre nach“ (j), Z. 274) und Tabelle §4, Zeile
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework);
  Restore-CR · „Wiederanlaufsperre nach … die dieser Antrag einführt“ (§6, Z. 254)
- `befund`: Der normative Text des Restore-CR nennt den Mechanismus „Anhalten“ und „Freigabe“; „Wiederanlaufsperre“
  steht allein in dessen Verfahrensabschnitt. Der Verweis löst damit nur über einen anderen Antrag auf; wird der
  Policy-CR vor oder ohne den Restore-CR angenommen, zeigt er auf nichts. Die Reihenfolge ist als Vorschlag markiert,
  also offen.
- `verifizierbar`: ja (`grep Wiederanlaufsperre` im Lastenheft nach Annahme) · `klasse`: Verweis auf Antrag im
  normativen Wortlaut

**M5 — Folgeänderungen unvollständig (Klasse wiederkehrend, siehe unten)**

- `kategorie`: MEDIUM · `quelle`: Skill „Vollständige Zuordnung“
- `pfad`: Restore-CR „## 4. Folgeänderungen“; Personen-CR „## 4. Folgeänderungen“
- `befund`: Ohne Änderungsauftrag bleibt nach Annahme ein widersprechender oder lückenhafter Satz stehen:
  - [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) Abschnitt „Löschfrist“: „beginnt mit dem
    Übergang nach `DISABLED`“ gegen Restore-CR e) „beginnt mit dem Zeitpunkt des Eintrags“ (blockiert); Abschnitt
    „Audit“: Auslöser „System“ für das Anwenden fehlt in der Aufzählung.
  - [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a): Die Ausnahmen ohne Erlaubnis der Policy
    gelten „bei jeder Umsetzung“ nur für die dort aufgezählten Wege; der Auftrag betrifft allein g). Eine eigene
    Policy-Umsetzung dürfte das Anwenden verweigern (blockiert).
  - [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) Beschreibung: Die Aufzählung der
    Ausnahmen von der Policy nennt das Anwenden nicht.
  - [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b): „seine Daten bleiben unverändert“ bleibt
    neben dem Anwenden im gesperrten Mandanten stehen.
  - [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e): Die
    neue Abfrage angehaltener Aufträge (Restore-CR i)) fehlt unter den Zugriffen über die Mandantengrenze; der
    Personen-CR führt die vergleichbare Ergänzung für seine Abfrage.
  - Glossar „IAM-Anwendungsfall“: Freigabe und Abfrage angehaltener Aufträge fehlen.
  - Personen-CR, [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte): Das Kriterium Happy Path verlangt
    Bericht und Export „übereinstimmend“; nach e) enthält der Export nach Identität auch die übrigen Identitäten der
    Person, der Abruf nicht (blockiert). Out-of-Scope „Auswertungen und Kennzahlen über die Zuweisungen hinaus“ ist
    nicht angepasst.
  - Restore-CR §6 sagt, der Security-CR stütze seinen Wiederanlauf auf das Anhalten; der Security-CR tut das nicht
    (Widerruf c) und h) stützen sich allein auf die Ablage).
  - Überschneidung ohne Nennung: Personen-CR und Restore-CR ändern beide
    [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
    [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
    [LH-QA-37](../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
    [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und das Glossar; „unabhängig“
    nennt diese Stellen nicht.
- `verifizierbar`: ja (Tabelle gegen die genannten Sätze) · `klasse`: Folgeänderung lässt betroffene Anforderung aus

**M6 — Zusagen ohne Kriterium (Klasse wiederkehrend, siehe unten)**

- `kategorie`: MEDIUM · blockiert (Zusage ohne Prüfform) · `quelle`: Skill Prüffrage 4
- `pfad`: siehe Liste
- `befund`: Ohne Happy-, Boundary- oder Negativkriterium stehen:
  - Restore-CR d): Anwenden im gesperrten Mandanten mit ruhenden Aufträgen; Reihenfolge vor Lauf einer führenden Quelle
    und vor zeitgesteuerten Übergängen; Anwenden ohne Erlaubnis der Policy; zweite Initialisierung nach einem Restore,
    nachdem im laufenden Betrieb eine angewendete Einschränkung zurückgenommen wurde (Vermerk des Anwendens).
  - Restore-CR a): Einträge aus einem Lauf einer führenden Quelle und aus einem zeitgesteuerten Übergang; Wechsel des
    Grundes; Beenden eines Zugriffs aus einem Zugriffsangebot
    ([LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte)).
  - Restore-CR e): Löschung geht dem Eintrag vor; Eintrag zu einem nicht geführten Objekt; Beginn der Löschfrist;
    entfallender aktivierender Übergang nach
    [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e).
  - Restore-CR g) und i): Abfrage ohne Berechtigung und über die Mandantengrenze; Meldung angehaltener Aufträge; keine
    verbrauchten Wiederholungen.
  - Personen-CR [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) j): Zuordnung zu einer
    gelöschten Identität „ohne Aussteller und Kennung“.
  - Personen-CR [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e): Austritt der Verantwortlichen
    (die Kriterien prüfen Sperre, Wechsel und Löschen).
- `verifizierbar`: ja · `klasse`: Zusage ohne Prüfform

**M7 — Personen-CR: Export nach Identität zieht fremde Identitäten ohne eigene Leseprüfung**

- `kategorie`: MEDIUM · `quelle`: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
  Beschreibung („Alle Zugriffe (Lesen und Schreiben) auf Objekte“),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) b) („Welche Aktionen auf welchen Objekten … folgen,
  legt das Modell fest“), [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) c)
- `pfad`: Personen-CR · „Ein Export nach Identität enthält alle Identitäten ihrer Person, zusammengefasst unter der
  Person“
- `befund`: Darf ein Principal nach dem Modell den Bericht zu I2, nicht aber zu I1 lesen, liefert der Export nach I2 die
  Zuweisungen von I1 nach der einen Lesart trotzdem, nach der anderen nicht. Für Principals regelt e) das eigene
  Leserecht ausdrücklich, für die hinzugezogenen Identitäten nicht.
- `verifizierbar`: nein · `klasse`: Weg ohne Berechtigungsweg

### LOW

- **L1 — Begriffe „Journal“ und „angehalten“ schon belegt.** Das Lastenheft nennt „das Journal des Ziels“
  ([LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), Effektjournal
  in [LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e)) und den „angehaltenen Lauf“ einer
  führenden Quelle samt Freigabe
  ([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j)). Das Kriterium „Negative
  (Inhalt)“ des Restore-CR sagt nur „im Journal“. `klasse`: Begriff doppelt belegt.
- **L2 — Ort des Ersatzsatzes in [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität).** Der neue
  Satz steht unter `SECURITY_HOLD`, regelt aber auch den Austritt; unter `LEFT` steht nichts. `klasse`: Zusage am
  falschen Absatz.
- **L3 — Nicht markierte Entscheidungen des Verfassers.** Über die vorgegebene Richtung hinaus und ohne Vermerk
  „(Vorschlag, offen für den Auftraggeber)“: Restore-CR a) das Aufheben einer Sperre, der Wechsel des Grundes und
  Einträge aus Läufen und zeitgesteuerten Übergängen; d) das Anwenden im gesperrten Mandanten und ohne Erlaubnis der
  Policy mit „als erfüllt“ geltenden Bedingungen; f); i) die neue Abfrage; die Auswahl im Out-of-Scope. Umgekehrt tragen
  c), g) und die Reihenfolge in §6 den Vermerk, obwohl der Mensch sie entschieden hat. Anker: MR-006 („der Mensch
  schreibt den Antrag“). `klasse`: Entscheidung des Verfassers nicht als Vorschlag erkennbar.
- **L4 — Freigabe ohne zweite Person.** Hat ein Mandant nur eine Person mit `security-officer`, bleiben deren eigene
  Aufträge nach h) unbegrenzt angehalten; weder Grenze noch Out-of-Scope nennen das. Die Glossar-Zusage „mit benannter
  Vertretung“ mildert, sagt aber keine zweite Person zu. `klasse`: Grenze nicht benannt.
- **L5 — Gelöschte Zuordnung im Export und in der Abfrage verschieden.** Personen-CR e) „erscheint nicht“, j) „Eine
  Zuordnung zu einer gelöschten Identität erscheint ohne Aussteller und Kennung“
  ([LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d)). Wer beides auswertet, zählt
  verschieden viele Zuordnungen; beides ist ausdrücklich, die Abweichung unbegründet (Kriterium zu j): M6). `klasse`:
  Zwei Ausgaben derselben Angabe uneinheitlich.

### INFO

- **I1 — Lesart des Architect zum Personen-CR bestätigt.** „Zwei Identitäten, eine verantwortete Dienstidentität“ ist
  eine Identität der Art `PERSON` mit der von ihr verantworteten Dienstidentität. Das deckt sich mit dem Glossar
  „Dieselbe Person“, mit [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) und mit
  der Zero-Trust-Reference, die „entsprechend der kanonischen Personengleichheit“ auf den IAM-Vertrag verweist. Ein
  Mensch mit zwei Identitäten der Art `PERSON` in einem Mandanten wird nicht verbunden; das folgt aus dem Modell des
  Lastenhefts, steht aber in keinem Out-of-Scope. Die Behandlung der nicht wirksamen Verantwortung (Sperre: weiter
  dieselbe Person; Wegfall: ohne Person) stimmt mit
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) überein.
- **I2 — Wiederhergestellte Freigabeberechtigung.** Ob ein Principal angehaltene Aufträge freigeben darf, entscheidet
  der wiederhergestellte Stand von Modell und Systemrolle; eine im Verlustfenster entzogene Erlaubnis lebt dafür wieder
  auf. Der Restore-CR nennt Modellstände im Out-of-Scope; die Systemrolle teilt die Anwendung zu
  ([LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g)).
- **I3 — RTO.** Formal unverändert, weil die Freigabe nach der bestätigten Konsistenzprüfung liegt
  ([LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) Messmethode). Bis zur Freigabe
  entsteht in keinem Mandanten ein neues Konto; das ist Verfügbarkeit im Betrieb, nicht RTO.
- **I4 — Zero-Trust-Kennungen.** Beide neuen Anträge nennen die Zero-Trust-Reference allein in der Motivation und
  erklären sie zum Anlass, nicht zur Voraussetzung; kein normativer Bezug.

---

## Wiederkehrende Klassen

Diese Runde findet vier Klassen des Vorberichts wieder. Nach der Regel dieses Repos (seit slice-330) genügt keine
Einzelkorrektur; verlangt ist die vollständige Abdeckung je Klasse über alle fünf Anträge:

- **Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt** (Vorbericht M4; hier H1, H2): Jeder Antrag, der nach einem
  Restore einen Stand für „aktuell“, „maßgeblich“ oder „gültig“ erklärt oder sich auf eine Sperre stützt, nennt, was
  dieser Stand nicht enthält und welche Sperre für welchen Gegenstand gilt (Aufträge, Entscheidungen, Authentisierung,
  Fremddomäne).
- **Folgeänderung lässt betroffene Anforderung aus** (Vorbericht H1, H2, M5; hier M3, M5): Jede Anforderung, deren Satz
  nach Annahme der Änderung widerspricht, steht in der Tabelle; geprüft je Antrag gegen jede Fundstelle seiner neuen
  Begriffe im Lastenheft.
- **Verweis auf Antrag im normativen Wortlaut** (Vorbericht M7; hier M4): kein Begriff im normativen Text, der erst in
  einem anderen Antrag oder dessen Verfahrensabschnitt bestimmt ist.
- **Zusage ohne Prüfform** (Vorbericht M8; hier M6): jede Zusage mit Schutzwirkung mit Kriterium.

## Antworten auf die Prüffragen

1. **Folgeänderungen gegen den Wortlaut.** Der alte Wortlaut ist bei
   [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) und
   [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) wörtlich zitiert (bis auf die Linkform der
   Kennung [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit)).
   [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework):
   Initialisierung und Restore-Angabe sind treffend benannt; ihr bestehendes Kriterium „Boundary (Restore-Angabe)“
   bleibt richtig. [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b): Das Ruhen der Aufträge, auch
   der Entzüge, bleibt unverändert, wie vorgegeben; offen bleibt „Daten bleiben unverändert“ (M5).
   [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) e): Der Auftrag passt zu
   Aufschub und „Austritte laufen sofort“.
   [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit): a) und Messmethode sind ergänzt, b)
   bleibt; zum RTO I3. Unvollständig: M3, M5.
2. **Schutzwirkung prüfbar.** Happy und die Boundary-Fälle prüfen Sperre, Austritt, gelöste Zuordnung, beendete
   Zuweisung, Anhalten, gemischten Auftrag, Neustart ohne Restore, Restore ohne Angabe und Aufheben; die
   Negativkriterien prüfen Freigabe, Inhalt und Rückstand. Lücken: M6; ein Negativkriterium gegen ein nicht bestätigtes
   Anwenden fehlt (H3).
3. **Widersprüche.** Zwischen den Anträgen H1, H2, M4, M5 (Security-CR); im Antrag H3, M1, L5; zum Lastenheft nach
   Annahme M5.
4. **Normative Verweise auf Anträge.** Kein ausdrücklicher; die Verweise stehen in den Abschnitten „Verfahren“ bzw.
   „Verhältnis zu anderen Anträgen“, die sich als „kein Text für das Lastenheft“ ausweisen. Verdeckt: M4.
5. **13 markierte Vorschläge.** Alle 13 Vermerke im Diff sind als „(Vorschlag, offen für den Auftraggeber)“ erkennbar
   (Restore-CR 6, Personen-CR 3, Policy-CR 2, Provisionierungs-CR 2). Nicht markiert, aber Entscheidung des Verfassers:
   L3.
6. **Lesart des Architect.** Bestätigt, I1.

## Negativbefunde (geprüft, ohne Befund)

- `docs/plan/cr/CR-einschraenkungen-ueberdauern-den-restore.md`: Journal je Mandant und Entfernen mit dem Mandanten
  gegen [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c); Eintrag ohne Personendaten, Principal nicht
  rückrechenbar, gegen [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i); Freigabe als
  entscheidende Handlung mit Systemrolle, Erlaubnis der Policy,
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und k), Abweisung einer
  Dienstidentität nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) — kein
  Befund. Entzüge laufen sofort und das Ruhen im gesperrten Mandanten bleibt, wie vorgegeben. Anwenden vor dem Bedienen
  gegen
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  („Vorher weist jeder Anwendungsfall ab“) — kein Befund. Aufheben im Verlustfenster hebt keine Sperre des
  Sicherungsstands auf — schützend, kein Befund. Austritt mit späterer Rückkehr gilt wieder — benannte Grenze,
  schützend.
- `docs/plan/cr/CR-personen-im-berechtigungsexport.md`: Person nach Glossar „Dieselbe Person“ und
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b); Mandantentrennung nach
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); Pseudonym nach
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute); Principals nur mit
  Leserecht auf Zuordnungen; neuer Punkt j) kollidiert mit keinem Punkt von
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) — kein Befund.
- `docs/plan/cr/CR-kryptografische-identitaetsnachweise.md`: allein §7 geändert; Reihenfolge stimmt mit den beiden
  anderen Anträgen überein; Notfallentzug bleibt Fall der Schutzoperation — kein Befund. Wiederanlauf c), h): Der Stand
  liegt selbst in der Ablage, die Definition von „aktuell“ trägt (anders als H1).
- `docs/plan/cr/CR-dynamische-blf-policy.md` Trust e) und Neubewertung j): Abgrenzung der eigenen Sperrstände gegen die
  Sicherheitssperre nach [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) — kein Befund.
- Decken-Regel: keine `SPEC-*`, `ARC-*`, ADR- oder Slice-Kennung im normativen Teil der neuen Anträge;
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) steht im Provisionierungs-CR allein im
  Architekturauftrag, unverändert.
- Zero-Trust-Kennungen in den Anträgen tragen den Ignorier-Vermerk; die Kennungen dieses Berichts ebenso.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 7 |
| LOW | 5 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt · Ausnahme von einer Zusage
unausgesprochen · Zusage weiter als ihre benannte Grenze · Begriff mit Schutzwirkung nicht definiert · Folgeänderung
lässt betroffene Anforderung aus · Verweis auf Antrag im normativen Wortlaut · Zusage ohne Prüfform · Weg ohne
Berechtigungsweg · Zwei Ausgaben derselben Angabe uneinheitlich · Begriff doppelt belegt · Zusage am falschen Absatz ·
Entscheidung des Verfassers nicht als Vorschlag erkennbar · Grenze nicht benannt

## Verdikt

**Annahme-blockierend:** ja, für Restore-CR (H3, blockierende Teile von M5 und M6), Policy-CR (H1) und
Provisionierungs-CR (H2); Personen-CR blockiert allein mit den markierten Teilen von M5 und M6. Die übrigen MEDIUM, LOW
und INFO gehen an den Verfasser.

**Übergabe:** an den Architect als Verfasser der Anträge; die Finding-Klassen gehen in die Closure des Vorgangs. Dieser
Bericht ist Lauf-Beleg; die Abnahme eines Antrags entscheidet der Auftraggeber.

## Lauf

`make docs-check-host`: 0 Befunde, mit Bericht im Arbeitsbaum.

## Nachschau

Einzige Nachschau nach dem Skill. Basis f4fb7a67c (dieser Bericht); geprüft `git diff f4fb7a67c..1d017ab9a --
docs/plan/cr/` mit den Commits aea0d514d (Restore-CR), 846f10df8 (Personen-CR), f035f2d47 (Policy-CR), e31ed402e
(Security-CR) und 1d017ab9a (Provisionierungs-CR). Lastenheft unverändert.

### Befunde der ersten Runde

- **H1:** ja — Policy-CR Neubewertung f) erklärt den wiederhergestellten Stand ausdrücklich für nicht aktuell und führt
  die Sperre externer Freigaben; j) stützt sich auf sie; Kriterium „Negative (Restore)“
- **H2:** ja — Provisionierungs-CR j): festgestellt ist allein, was die Einträge in der Ablage enthalten; l): eine
  Zuordnung allein aus der Datenhaltung ist keine Grundlage; Antrag steht in der Reihenfolge aller vier Anträge
- **H3:** ja — Restore-CR c): Eintrag erst nach Abschluss der Transaktion, angewendet nur zu bestätigter Einschränkung;
  „Negative (gescheiterte Transaktion)“ mit Gegenprobe
- **M1:** ja — Kopfzusage auf „deren Eintrag in der Ablage steht“ begrenzt, Rückstand ausdrücklich ausgenommen
- **M2:** ja — g): erlaubend ist auch ein Feld, aus dem Rechte oder Anmeldung nach
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) folgen; Kriterium „gemischter Auftrag und Felder“
- **M3:** ja — Beurlaubung im Out-of-Scope, mit Folge für erlaubende Aufträge
- **M4:** ja — „Wiederanlaufsperre“ in g) bestimmt und als Glossareintrag beantragt; Policy-CR mit eigenem Begriff
  „Sperre externer Freigaben“
- **M5 (blockierende Teile):** ja — [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)
  Löschfrist, [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und Happy Path von
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) (e) gilt jetzt für Abruf und Export) in den
  Tabellen
- **M5 (übrige Teile):** ja — [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b),
  [LH-FA-23](../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
  Glossar, Aussage zum Security-CR in §6, Überschneidungen im Personen-CR
- **M6:** ja — Restore-CR: Kriterien zu gesperrtem Mandanten, Reihenfolge mit Lauf und Zeitsteuerung, Zugriff aus
  Zugriffsangebot, Löschung, Löschfrist, Abfrage, zweiter Initialisierung; Personen-CR: gelöschte Identität in j),
  Austritt der Verantwortlichen
- **M7:** ja — weitere Identität nur bei Leserecht zu ihr; Kriterium „Leserecht je Identität“
- **L3:** teilweise — siehe N6

L1, L2, L4 und L5 sind behoben (Begriff „Einschränkungsprotokoll“, „zurückhalten“; Satz am Absatz `SECURITY_HOLD`;
Freigabe eigener Aufträge bei fehlender zweiter Person benannt; gelöschte Zuordnung in der Abfrage ausgewiesen).

### Neue Befunde

**N1 — Restore-Sperre der Provisionierung hält Entzüge an, die der Restore-CR sofort laufen lässt (Klasse
wiederkehrend)**

- `kategorie`: MEDIUM · blockiert (Widerspruch zum Lastenheft nach Annahme des Restore-CR) · `quelle`: Skill Prüffrage 3
- `pfad`: Provisionierungs-CR §3 j) und l); Restore-CR §3 g) und h)
- `befund`: j) sperrt für jede Vorgabe ohne Eintrag in der Ablage auch Änderungen, die „Ressourcen unzulässig entfernen
  … könnten“, bis zur „autorisierten Auflösung“; l) erstreckt das auf die IAM-Provisionierung. Der Restore-CR, nach der
  Reihenfolge vorher angenommen, lässt nach g) Entziehen, Deaktivieren und Löschen sofort laufen (Entscheidung des
  Menschen) und gibt nach h) mit einer Freigabe alle zurückgehaltenen Aufträge frei. Ungünstig gelesen bleibt ein Entzug
  aus einem offenen Auftrag des Sicherungsstands in IAM gesperrt, und eine Zuordnung bleibt nach l) auch nach der
  Freigabe nach h) gesperrt, weil l) nicht sagt, dass diese Freigabe die autorisierte Auflösung ist.
- `vorschlag`: l) bindet die IAM-Provisionierung an Wiederanlaufsperre und Freigabe des Lastenhefts und nimmt Entzüge
  von der Sperre nach j) aus; ein Kriterium dazu.
- `verifizierbar`: ja · `klasse`: Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt

**N2 — „Restore nicht als Neustart“ ohne Bezug zur Restore-Angabe**

- `kategorie`: LOW · `quelle`: Skill Prüffrage 3
- `pfad`: Provisionierungs-CR §3 j) Satz 2
- `befund`: Nach
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  erkennt das Framework einen Restore allein an der Angabe des Betreibers; Policy-CR f) und Restore-CR „Boundary
  (Restore ohne Angabe)“ behandeln einen Restore ohne Angabe als Neustart. j) verlangt ohne Einschränkung, einen Restore
  nicht als Neustart zu behandeln. Bestand aus der ersten Runde, durch die neuen Sätze der anderen Anträge sichtbar.
- `vorschlag`: „Ein Restore mit Angabe nach
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) …“
- `klasse`: Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt

**N3 — Abgrenzung der Policy-Sperre im Restore-CR zweimal verschieden**

- `kategorie`: LOW · `quelle`: Skill Prüffrage 3
- `pfad`: Restore-CR §2 „Nicht Gegenstand“ gegen Out-of-Scope der neuen Anforderung
- `befund`: §2 schließt „eine Sperre … der Entscheidungen der Policy“ aus, das Out-of-Scope nur „eine Sperre interner
  Entscheidungen“; der Policy-CR führt eine Sperre externer Entscheidungen. Normativ ist allein das Out-of-Scope; §2
  sollte ihm folgen.
- `klasse`: Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt

**N4 — Satz ohne Prädikat im Out-of-Scope des Restore-CR**

- `kategorie`: LOW · `quelle`: Skill Prüffrage 2
- `pfad`: Restore-CR §3 Out-of-Scope, vorletzter Satz „Das Kürzen des Protokolls, … und eine Sperre interner
  Entscheidungen nach einem Restore.“
- `befund`: Der Satz nennt Gegenstände, aber nicht, dass sie ausgeschlossen sind; im Lastenheft steht er als Fragment.

**N5 — Absätze nach Punkt e) im Personen-CR nicht als Teil von e) erkennbar**

- `kategorie`: LOW · `quelle`: Skill Prüffrage 2
- `pfad`: Personen-CR §3 Beschreibung
- `befund`: Die zwei Absätze nach „- e)“ stehen ohne Einzug; in
  [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) übernommen, stünden sie nach dem Punkt e) als
  Text der ganzen Anforderung.

**N6 — Vorschlagsvermerk mit unbestimmtem Geltungsumfang (Klasse aus L3)**

- `kategorie`: LOW · `quelle`: Auftrag, Vorgabe zu L3
- `pfad`: Restore-CR §3 c), d), g), h); Provisionierungs-CR §6
- `befund`: Policy-CR §6 und Security-CR §6 begrenzen den Vermerk auf die Stelle der Provisionierung, Restore-CR §6
  ebenso. In c), d), g) und h) des Restore-CR steht der Vermerk dagegen am Ende eines Punktes, der die Entscheidungen
  des Menschen trägt (Eintrag in der Transaktion, Geltung ohne Ablage mit Rückstand, Anwenden vor allem anderen,
  Wiederanlaufsperre, auditierte Freigabe); im Provisionierungs-CR §6 umfasst er auch die vorgegebene Reihenfolge
  Security vor Policy. Wer liest, kann nicht erkennen, welcher Satz offen ist.
- `vorschlag`: Nach der Regel seit slice-330 die ganze Klasse abdecken: in allen fünf Anträgen je Vermerk den
  Geltungsumfang benennen oder die entschiedenen Sätze aus dem Punkt lösen.
- `klasse`: Entscheidung des Verfassers nicht als Vorschlag erkennbar

### Wiederkehrende Klasse

**Wiederanlauf-Vertrag mehrfach und uneinheitlich geführt** (erste Runde H1, H2, M4; hier N1 bis N3). Nach der Regel
seit slice-330 genügt keine Einzelkorrektur an l): Der Verfasser prüft die vier Restore-Regeln (Restore-CR g) und h),
Policy-CR Neubewertung f), Provisionierungs-CR j) und l), Security-CR Widerruf c) und h)) gemeinsam auf vier Fragen: Was
wird angehalten, was läuft sofort, wer gibt frei und mit welcher Berechtigung, gilt es mit oder ohne Restore-Angabe.
Jede Antwort steht in genau einem Antrag, die anderen verweisen nicht normativ darauf (MR-006).

### Geprüft ohne Befund

- Reihenfolge Restore → Provisionierung → Security → Policy, Personen-CR unabhängig: in allen fünf Anträgen gleich.
- Policy-CR f): Verweigerung bis zur Freigabe entspricht
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a); Invalidierungen, Entzüge und Schutzoperationen
  laufen sofort; die Wiederkehr einer im Verlustfenster entfernten Beziehung ist als Grenze benannt. Eine Ausnahme nach
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) braucht die Freigabe nicht, weil
  sie keiner Identität gilt.
- Zwei Freigaben nach einem angegebenen Restore (Restore-CR h), Policy-CR f)) durch dieselbe Systemrolle sind zwei
  Handlungen an verschiedenen Gegenständen, kein Widerspruch.
- Provisionierungs-CR „Boundary (Zuordnung nach Restore)“ gegen das Einschränkungsprotokoll: Fällt der Eintrag aus
  (Rückstand), greift die Sperre der Provisionierung; kein Widerspruch.
- Personen-CR: Austritt der Verantwortlichen folgt
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b); die Kennung von I1 im Fall „Leserecht
  je Identität“ nennt [LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) a) schon heute.
- Decken-Regel: keine neue `SPEC-*`-, `ARC-*`-, ADR- oder Slice-Kennung im normativen Teil.

### Verdikt der Nachschau

**Annehmbar:** Restore-CR, Personen-CR, Security-CR und Policy-CR; N3 bis N6 gehen an den Verfasser.
**Annahme-blockierend:** Provisionierungs-CR wegen N1, samt der Abdeckung der Klasse. Eine weitere Nachschau gibt es
nach dem Skill nicht; ob N1 behoben ist, prüft der Auftraggeber bei der Annahme. Da der Provisionierungs-CR nach dem
Restore-CR und vor dem Security-CR steht, hält N1 die Annahme von Security- und Policy-CR in der vorgeschlagenen
Reihenfolge auf, nicht ihren Inhalt.

`make docs-check-host`: 0 Befunde, mit Nachschau im Arbeitsbaum.