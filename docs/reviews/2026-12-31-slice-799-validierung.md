# Validierungsbeleg für slice-799 am 31.12.2026

**Review-Art** · Unabhängige Validierung des Mandantenschutzes auf Portebene.

**Gegenstand** · slice-799, Git-Baum `23d316bef63a844ff5dfc7b901c2554e7423580f` der Verifier-Übergabe.

**Rolle** · Validator gemäß `.claude/agents/validator.md` und `.claude/commands/implement-slice.md` Schritt 23.
**Berichtsform** · `.harness/skills/reviewer.md` @ 18 · **Modell** GPT-6 (Codex) · **Datum** 2026-12-31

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

## Validierung durch den Validator für Slice 799

**Urteil für den Planner.** Der Nutzerbedarf ist für die geprüften Befehle auf Portebene erfüllt.
Wer einen Mandanten sperrt, muss darauf vertrauen können, dass auch ein erneuter Schreibversuch dessen
Daten schützt. Ein Aufrufer darf an der Antwort weder einen Modellfehler noch den Zustand eines anderen
Mandanten erkennen. Maßgeblich sind
[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und b),
[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b) und c) sowie
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
konkretisiert in SPEC-300 Nr. 3 b) bis e), SPEC-301 Nr. 6, SPEC-302 und SPEC-386 Nr. 6 (ARC-071).

- **Abweisung vor dem Lesen.** Bei Objekt- und Relationsbefehlen endet der Aufruf für einen unbekannten
  oder gelöschten Mandanten mit `TENANT_UNKNOWN`, bei Sperre oder Löschvormerkung mit `TENANT_SUSPENDED`.
  Die Vorprüfung liest allein den Mandantensatz. Modell, Regelstände und Abbildungen bleiben ungelesen,
  der Rechtezähler bleibt frei. Auch ein ausgefallenes Modell verdeckt die Sperre nicht.
  Für aktive Mandanten belegt die Gegenprobe beide Prüfungen in Sperrfolge.
- **Sperre während des Aufrufs.** War der Mandant zunächst aktiv, dürfen die zur Sperrwahl benötigten
  Stände bereits gelesen sein. Nach dem Rechtezähler greift die zweite Prüfung vor dem Versionsvergleich.
  Eine inzwischen gesetzte Sperre beendet den Versuch auch bei geänderter Modellversion. Eine Erhöhung
  des Zählers wird zurückgerollt. Bei einer Sperre nach einem Versionskonflikt liest auch der nächste
  Versuch die Stände nicht erneut.
- **Mandantengrenze.** Ein aktiver Mandant B ersetzt keinen fehlenden oder gelöschten A. Liefert die
  Registry für A den Satz von B, brechen die Prüfungen unabhängig von dessen Zustand ab. Eine wertgleiche
  Kennung bleibt gültig. Die Referenzanwendung prüft auch bei `IdentityPort.create` und
  `OrganisationPort.createUnit` vor dem Zugriff auf Modell und Zuordnung.

**Beleg.** Grundlage sind das positive Gesamtergebnis des Verifiers, die Build-Artefakte
`blf-engine.jar`, `blf-security.jar` und `referenzanwendung.jar` sowie die grünen Ergebnisberichte
von `test` und `testJdk25` für `ObjectCommandTenantTest`, `ObjectMutationBindingTest`,
`ObjectMutationPreparationTest`, `ObjectMutationSuspensionTest` und `IdentityMutationTenantTest`.

**Grenze.** Die Berichte belegen die Entscheidungen an den geprüften Ports. Der E2E-Nachweis M7
in Slice 798 bleibt offen. Der Validator hat keinen eigenen E2E-Lauf ausgeführt. Die gleichzeitige
Sperre von A bei weiter nutzbarem B in der Persistenz hat ihren eigenen Vertragsfall ISO-07
(SPEC-304 Nr. 1). Eine Gesamtabnahme aller Zugriffe nach
[LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) folgt daraus nicht.
