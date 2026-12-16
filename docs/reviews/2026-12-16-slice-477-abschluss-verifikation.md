# Verifikation zu Slice 477 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-477`, Anspruchsbasis `9884d18eca4845881543021cdfd1f9446622c29b` und der nachgezogene Plan
in `a334715c2` für den freien Unit-Quellsatz der Referenzanwendung. Technischer Prüfstand
`78bdac9bab0bcc7c1618985fb6bad33f9056989f` mit getrenntem Vorläufer `2072bcb56` für Coverage-Artefakte.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

**Eingangs-Kontext**

- Slice 477 §1–3 und §5–7, Welle 011 §3 und §5,
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) und d), `SPEC-012`, `SPEC-042`,
  `SPEC-382` Nr. 2, `SPEC-542` Anm. 10 Nr. 6 und 7 und `SPEC-545` Anm. 12.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für
  DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Objektport und Testgrenze.** Zwei gewöhnliche Anlageanfragen ohne Relationen laufen durch
  `ObjectComponent.create`. Wie in der Basiskomposition bindet die echte `IdentityReadAuthorization` die
  Identität vor der Entscheidung durch den echten `DefaultAuthorizationStep`. Die Mandanten- und
  Transaktionsprobe hält die Aufrufe fest. Weitere Proben liefern den zugeordneten Identitätszustand und
  die Policy-Antwort und beobachten die angeschlossenen Persistenzgrenzen.
- **Verweigernde Policy.** Die aktive Identität erreicht genau eine `object.create`-Frage. Die Probe vergleicht
  die Transaktion der Identitätszuordnung mit der Lesesicht, deren Mandantenscope, den Principal und die zugeordnete
  Identität sowie Ressourcentyp und vorgeschlagene fachliche Werte. Der produktive Schritt setzt `DENY` in
  `ACCESS_DENIED` am Aufrufer um.
- **Inaktive zugeordnete Person.** Die Auflösung liefert in derselben Mandantentransaktion die inaktive Person.
  Der produktive Schritt weist sie im vorgelagerten Autorisierungsschritt ab. Die grundsätzlich erlaubende
  Policy-Probe hat anschließend null Anfragen. Das Orakel trennt dadurch beide Ursachengruppen von `SPEC-012`.
- **Fehler und Schreibgrenze.** Beide Tests prüfen die konkrete Ausnahmeklasse, Code, exakte neutrale Nachricht,
  leere Ursachen- und Unterdrückungsfelder. Der zu prüfende Anlagepfad erreicht vier fachliche Schreibgrenzen
  erst nach der Autorisierung. Die Probe an Objektanlage samt Historie, Befehlsbuch, Ereignisübergabe und Audit
  meldet je einen unerwarteten Aufruf direkt als Assertion-Fehler. Beide regulären Ergebnisse setzen das
  Ausbleiben dieser Aufrufe voraus. Historischer Speicherbestand, Systemrollen, Identitätsprovider und
  Transportabbildung haben eigene Prüfträger.
- **Tags und Scope.** Die Tags gehören ausschließlich zu den beiden Zweigen von `SPEC-012`. `SPEC-046` bleibt
  der Verweis. Die neue Testquelle unter `referenzanwendung/` löst nach `SPEC-542` Anm. 10 Nr. 7 die
  seriellen E2E-Pflichtläufe am Lieferstand aus.

## Laufbelege und Verdikt

- Der frühere `blf-testing`-Vorablauf auf `9884d18ec` endete um 18:03:53 MEZ mit Exit 0. Die damaligen Fälle
  bestanden ohne Fall-Tags auf JDK 21 und JDK 25. `verifier-vorprobe.md` hält diesen getrennten Beleg fest.
- `make test` ohne Fall-Tags endete auf der Referenzbasis `a334715c2` mit dem einen Referenz-Unit-Diff um
  18:11:20 MEZ mit Exit 0. Der Lauf protokolliert beide Referenz-Unit-Einheiten als `gelaufen PASS`. Je zwei
  reguläre Fälle der Klasse `ObjectPortAuthorizationTest` bestanden auf beiden JDKs, ohne Fehler oder Auslassung.
- Der erste Taglauf endete um 18:12:38 MEZ mit Exit 2. Die Referenz-Unit-Einheiten meldeten `PASS`. Die
  Coverage-Auswertung meldete für `PostgresOutboxStore` im übernommenen Persistenz-Unit-Beleg `fremde-kennung`.
  Die Wiederholungsmessung erneuerte den Persistenz-Unit-Beleg über eine gezielte reguläre Stichprobe.
- Die wiederholte Auswertung endete um 18:15:02 MEZ mit Exit 0. Die Referenz-XML aus dem Taglauf belegen auf
  JDK 21 und JDK 25 wieder beide Fälle ohne Fehler oder Auslassung. Der unabhängige Vergleich des Git-Stands
  `a334715c2` mit der erzeugten Matrix ergibt 493 auf 492 offene Festlegungen. Einzig `SPEC-012` geht ab.
  Beide direkten Unit-Zuordnungen stehen mit `PASS` in der Fallliste. Zugangs- und Befundlisten sind leer.
  Die drei Integrationseinheiten stehen auf `Einheit PASS`.
- Der Vertragslauf im Vollgate `78bdac9ba` weist 558 bestandene Fälle aus beiden gültig übernommenen Berichten
  aus. Die Integrations- und DDL-Stempel sind gegenüber der veröffentlichten Referenzbasis bytegleich.
- `make gates` lief von 18:16:38 bis 18:23:28 MEZ auf dem sauberen Stand `78bdac9ba` und endete mit Exit 0.
  Das Doku-Gate prüfte 2.825 Dateien ohne Befund. `make stempel-check` meldete gültige Selbstprobe und Stempel.
  Der unabhängig erneut ermittelte Inhalts-Hash
  `b8479c32d21be76fd60c79f89086cf81da495b876064fb4d8820ed8ef20586bf` und die unveränderte Commit-ID
  stimmen mit beiden Gate-Quittungen überein. Das Vollgate hinterließ einen sauberen Arbeitsbaum einschließlich
  der Stempel.

## Empfindlichkeit des Fehlerorakels

Die getrennte Prüfkopie verwendet `78bdac9bab0bcc7c1618985fb6bad33f9056989f`. Der Gegenwertdiff ändert
ausschließlich die gemeinsame Erwartung der neutralen Fehlermeldung zu `POLICY_UNAVAILABLE`. `make test` endete
um 18:20:48 MEZ mit Exit 2. Die archivierten XML-Berichte weisen für beide Fälle auf beiden JDKs exakt den
erwarteten `org.opentest4j.AssertionFailedError` mit `ACCESS_DENIED` als Istwert aus. Die Suiten tragen null
Laufzeitfehler und Auslassungen. Der Testquellendiff der getrennten Arbeitskopie stimmt mit dem archivierten
Gegenwertdiff überein.

## Getrennte Coverage-Nachprüfung für Slice 474

- `2072bcb56` ändert ausschließlich zwei `.abdeckung`-Dateien. Für die Persistenzeinheit ersetzt der nachweislich
  gelaufene Messbeleg die fremde Klassenkennung `55dcb418543acc8e` durch die aktuelle Kennung
  `3461421ea43db672`. Der Git-Blob stimmt mit dem archivierten Beleg der echten Stichprobe überein. Dieser
  Austausch korrigiert die Zuordnung zur übersetzten Klasse bei unveränderter Unit-Rezept-SHA.
- Die Messdatei von `blf-testing` entspricht bytegleich der echten, auf `e64c3e35d` erzeugten und geprüften
  Fassung aus Slice 476. Der Nachlauf ändert keine Produkt- oder Testquelle und keine Integrations- oder
  Generatorstempel.
- `78bdac9ba` enthält gegenüber diesem Vorläufer ausschließlich den Referenztest, die Sensorbindung, die
  erzeugte Matrix und die Referenz-Unit-Stempel. Die eingecheckte Matrix entspricht bytegleich der geprüften
  Ausgabe. Die getrennte Stichprobe auf `a334715c2` ohne den Referenztestdiff bestätigte zunächst die
  Persistenzeinheit als `stichprobe PASS`. Ihre Messdatei ist bytegleich mit dem neuen Blob aus `2072bcb56`.
  Der aggregierte Kontrolllauf endete mit Exit 2 am noch übernommenen Referenz-Messbeleg. Eine anschließende
  Referenz-Stichprobe erneuerte ihn. Die vollständige unabhängige Nachmessung endete um 18:20:12 MEZ mit Exit 0
  und bestätigte 2.227/3.247 Zeilen sowie 1.339/1.990 Zweige für den Ausgang ohne die Referenzfälle dieses Slice.
- Mit den Referenzfällen dieses Slice beträgt die Persistenzmessung 2.234/3.247 Zeilen und 1.342/1.990 Zweige.
  Der Referenzbeleg enthält zusätzlich ausgeführte Codepositionen in `PostgresPolicyDataSource`, dessen
  Lesesicht und `RegisteredObjectLayout`. Das 80-%-Ziel verlangt mindestens 2.598 gedeckte Zeilen. Der Rest
  liegt damit in diesem kombinierten Stand bei 364 und im Ausgang bei 371 Zeilen.

## E2E am exakten Referenz-Lieferstand

Die Testdatei unter `referenzanwendung/` löst die beiden bestehenden Targets nach `SPEC-542` Anm. 10 Nr. 6 b)
und Nr. 7 aus. Der erste Lauf `make e2e-embedded` lief von 18:23:40 bis 18:29:17 MEZ und endete auf
`78bdac9ba` mit Exit 0. `make keycloak-e2e-embedded` lief danach seriell von 18:29:17 bis 18:32:20 MEZ
und endete auf demselben Stand mit Exit 0. Die drei archivierten Laufzettel führen den sauberen Technikcommit
und denselben unabhängig bestätigten Artefakt-Digest wie das Vollgate.

| Prüfträger | XML-Suiten | Bestandene Fälle | Auslassungen, Fehlschläge und Fehler |
|---|---:|---:|---:|
| `durchstichTest` | 42 | 172 | 0 |
| `keycloakTest` | 1 | 12 | 0 |
| `ganzerWegTest` | 1 | 1 | 0 |

Die technische DoD ist auf `78bdac9ba` bestätigt. Dazu gehören die fachlichen Orakel auf beiden JDKs, der eine
Matrixabgang, Gegenprobe, die Vertrags- und Stempelprüfung, das Vollgate und beide seriellen E2E-Pflichtläufe.
Die formale Closure hält Rollenberichte, Risikoausgänge, Registersichtung, Steering-Loop-Lerneintrag und
Lieferabgleich in §7 fest.
