# Review-Report: natives Image (Lastenheft-Entwurf 0.111.0) — 2026-12-19

**Review-Art:** Spec-Review eines Lastenheft-Entwurfs (Abschnitt Spec-Review des Reviewer-Skills, fünf Prüffragen)
und Prüfung des Bestandsberichts, auf den der Entwurf sich stützt. Unabhängiger Lauf in frischem Kontext, eine Runde.
Geprüft gegen Lastenheft, Spezifikation, Glossar und Hard Rules, nicht gegen eine DoD. Blockierend sind allein ein
Widerspruch zu Lastenheft oder ADR, ein Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform; jeder andere
Befund geht an den Verfasser oder einen Folge-Slice.

**Gegenstand:** Zweig `lh-nativ`, Commits `6405e4799` (Bestandsbericht
`docs/reviews/2026-12-19-native-image-bestand.md`) und `616207c8f` (Entwurf
[LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image), Lastenheft 0.111.0, Glossar
„Natives Image“, Historie). Beide liegen nicht auf `main`. Gelesen mit `git show` und am Arbeitsbaum desselben
Stands.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-19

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
> Stand des Laufs und darf ihn festhalten.

**Eingangs-Kontext:**

- Lastenheft: [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) ganz; §1 a) bis f)
  und Abgrenzung; [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle);
  [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code);
  [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) bis c) mit Kriterien;
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance),
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Geltung der Werte),
  [LH-QA-09](../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
  [LH-QA-10](../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung); Glossar
  „Basiskomposition“, „Weitere Komposition“, „Komposition“, „Framework“, „Testaufbau“, „Release-Nachweis“
- Spezifikation: SPEC-253 Nr. 1, 4 a) bis g), 7; SPEC-199; SPEC-432 Nr. 1 bis 8; SPEC-446 Nr. 3 g)
- Bestandsbericht ganz; Hauptquellen unter `blf/`, `iam/`, `referenzanwendung/` mit eigenen Suchen (unten)
- `AGENTS.md` §3; `harness/conventions.md` MR-000

**Suche nach jeder Stelle derselben Festlegung** (Skill, · seit slice-365), in `spec/specification.md`:
`Reflection|Reflexion` (11 Treffer), `ServiceLoader` (3), `Proxy|Proxies` (51, ohne Bezug auf
`java.lang.reflect.Proxy`; es sind Proxys der Identitätsnachweise), `Truststore` (0), `JFR` (0),
`DriverManager|sslfactory` (0), `Reihenfolge der Deklaration` (3), `JVM-Prozess` (14),
`Annotationsprozessor|Vorab-Datei|KSP` (4), `PSQLException|ServerErrorMessage` (0), `ZoneId|Zeitzone|tzdb` (29),
`Normalizer|NFC` (10). Gelesen sind die Treffer zu Typregistratur, Integrationen, Basiskomposition und
JVM-Prozess; die übrigen betreffen fremde Gegenstände. Im Lastenheft: `[Nn]ativ|GraalVM|AOT` (nur
[LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image), Glossar,
Historie), `JVM-Prozess`, `Basiskomposition`, `Signaturverfahren` (nur
[LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image)).

---

## Findings

### N-1 — HIGH (blockierend): Die Zusage „Fehler statt anderes Ergebnis“ hat keine Prüfform

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) b) zweiter Satz;
  Prüffrage 4; Bestandsbericht A2, A4, S1 bis S6
- **pfad:** `spec/lastenheft.md` · „ein anderes Ergebnis oder ein anderer Fehler als auf der JVM entsteht daraus nicht“
- **befund:** Die Gegenprobe verlangt nur, dass eine entfernte Angabe „den Lauf fehlschlagen“ lässt. Das erfüllt auch
  ein still abweichendes Ergebnis, das der Ergebnisvergleich der E2E-Matrix auffängt. Ob das Image selbst mit einem
  Fehler endet, prüft kein Kriterium. Ablauf nach Bestandsbericht A2: Dem Image fehlt die Angabe zur
  Parameterannotation `@Pseudonymized` eines Typs der Anwendung. Die Registrierung gelingt, das Attribut wird im
  Klartext gespeichert. Der Release-Lauf bleibt grün, weil die Referenzanwendung ihre Metadaten vollständig mitbringt
  und die Gegenprobe eine beliebige andere Angabe entfernt. Damit fällt eine Schutzwirkung
  ([LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)) still aus.
- **verifizierbar:** nein (kein Kriterium; eine Gegenprobe, die eine Angabe eines stillen Pfads entfernt und einen
  Fehler des Aufrufs verlangt, würde es zeigen)
- **klasse:** Zusage ohne Prüfform; Gegenprobe prüft das Gate, nicht das zugesagte Verhalten

### N-2 — MEDIUM (blockierend): c) hat keine Prüfform und sagt über eine offene Menge mehr zu als belegt

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) c); Prüffragen 2 und
  4
- **pfad:** `spec/lastenheft.md` · „nennt die Anwenderdokumentation es und wie die Anwendung es zur Laufzeit setzt“
- **befund:** Weder Messmethode noch Gegenprobe prüfen den Eintrag in der Anwenderdokumentation (die Gegenproben
  decken nur d)). Die Menge „etwas aus dem JDK, das ein JVM-Prozess erst zur Laufzeit liest“ ist offen. Sie umfasst
  auch die Zeitzonenregeln: `ZoneId.of` mit gespeicherten Zonen liegt im Kern (`AuditIdentitySupplement.kt:53`,
  `RecordIdentityDirectory.kt:111`). Ob eine Anwendung diese zur Laufzeit setzen kann, ist weder belegt noch
  entschieden (Annahme dieses Reviews: nein). Dann ist c) für diese Stelle nicht erfüllbar, und ein Zonenname, den das
  Bau-JDK nicht kennt, wirft im Image einen Fehler. Auf der JVM gilt er bei neuerem Laufzeit-JDK. Das widerspricht b).
  Der Truststore (A3) ist sicherheitsrelevant: Ohne geprüften Eintrag vertraut ein Image dem Zertifikatsstand des Baus.
- **verifizierbar:** nein (kein Kriterium)
- **klasse:** Zusage ohne Prüfform; Quantor über eine offene Menge

### N-3 — MEDIUM (blockierend): Basiskomposition als natives Image widerspricht ihrer Bestimmung im Lastenheft

- **quelle:** Glossar „Basiskomposition“ („alles in einem JVM-Prozess“), Glossar „Natives Image“ („ohne JVM“),
  §1 c), Glossar „Weitere Komposition“,
  [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) e)
- **pfad:** `spec/lastenheft.md` · „wird die Basiskomposition der Referenzanwendung als natives Image gebaut“
- **befund:** Nach Glossar ist die Basiskomposition ein JVM-Prozess, ein natives Image läuft ohne JVM. Zwei Lesarten
  ergeben sich. Nach der ersten ist das Image dieselbe Basiskomposition, dann stimmt ihre Bestimmung nicht mehr. Nach
  der zweiten ist es eine Komposition neben der Basiskomposition, also eine weitere. Für die ist nach §1 c) und
  Glossar auch die Messung nach [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) Release-Gate.
  [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) e) sagt dagegen, die Werte von
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) gelten dort
  nicht. Dasselbe gilt für Parität
  ([LH-QA-10](../../spec/lastenheft.md#lh-qa-10--betriebsmodellübergreifende-konformität)) und
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) „je Komposition“. Zwei Umsetzungen der
  Release-Prüfung
  verhielten sich verschieden.
- **verifizierbar:** nein (Text)
- **klasse:** zwei Stellen derselben Festlegung ohne Abgleich

### N-4 — MEDIUM: a) legt das Wie fest („leitet beim Bau des Images ab“)

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a); Prüffrage 3;
  Modul 3 (Lastenheft sagt was, nicht wie)
- **pfad:** `spec/lastenheft.md` · „Das Framework liest sie und leitet beim Bau des Images ab, was es dafür braucht“
- **befund:** Zugesagt ist, dass die Anwendung zu ihren Typmodulen nichts schreibt. Der Satz legt zusätzlich den Ort
  der Ableitung fest, den Bau des Images. Damit schließt das Lastenheft andere Wege aus, etwa eine Ableitung beim
  Übersetzen des Typmoduls, und macht eine technische Wahl abnahmebindend, die keine ADR mehr schärfen darf.
- **verifizierbar:** nein (Text)
- **klasse:** technisches Wie im Lastenheft

### N-5 — MEDIUM: „Regelpakete … brauchen im Image nichts“ ist eine Behauptung, die der Bestand widerlegt

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a) letzter Satz;
  Prüffrage 3; Bestandsbericht R1
- **pfad:** `spec/lastenheft.md` · „Regelpakete, Prozessdefinitionen und Konfiguration sind Daten und brauchen im Image
  nichts“
- **befund:** Der Satz sagt nichts zu, er begründet. Die Referenzanwendung lädt ihre Regelpakete als Ressourcen aus
  dem Klassenpfad (`regelpakete/*.json`); im Image braucht das eine Angabe zu Ressourcen. Ein Leser kann den Satz als
  Zusage lesen, dass auch solche Ressourcen nichts brauchen, und dann ist offen, wer die Angabe schreibt.
- **verifizierbar:** nein (Text)
- **klasse:** Satz ohne Zusage verunklart die Reichweite einer Zusage

### N-6 — MEDIUM: Welcher Datenbanktreiber gedeckt ist, hat zwei Lesarten

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a) und e);
  [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) Boundary („die BOMs verwalten
  ausschließlich … Artefakte dieses
  Projekts“); Bestandsbericht S1 bis S5, L9
- **pfad:** `spec/lastenheft.md` · „auch für den Datenbanktreiber, den sie binden“
- **befund:** a) sagt Metadaten für den gebundenen Treiber zu, e) nimmt „Treiber der Anwendung“ aus. Der Treiber ist
  `runtimeOnly`, und die BOMs führen ihn nicht; die Anwendung kann eine andere Version auflösen. Ob die Zusage für
  jede auflösbare Version gilt oder nur für die des Adapters, ist offen. S1 bis S5 und L9 hängen an Klassen des
  Treibers; bei einer anderen Version entfällt die `RecordViolation` mit Namen (S2) still.
- **verifizierbar:** nein (Text)
- **klasse:** zwei Lesarten der Reichweite

### N-7 — MEDIUM: Die Prüfform deckt die stillen Pfade der Typregistratur nicht vollständig

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Messmethode
  (Boundary, Negative); [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) a) und c);
  Bestandsbericht A1, A2, A4, S3, S5
- **pfad:** `spec/lastenheft.md` · „Ein Typmodul mit einer Kotlin-Klasse und einem Java-Record“
- **befund:** Die Basiskomposition registriert ihre Typen direkt (`Basiskomposition.kt:647`
  `TypeRegistry.register(...)`), nicht über den `ServiceLoader`. Die Boundary nennt den Ladeweg nicht. Damit bleibt
  A4 ungeprüft: Ein fehlender Diensteintrag ergibt still eine leere Registratur. Ebenfalls ohne Fall sind Relationen,
  die Erweiterung eines Frameworktyps ([LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)
  c)) mit `@Pseudonymized` und eine Java-Klasse, die kein Record ist.
  Bei den Negative-Fällen gilt dasselbe für S3 und S5. Die Prüfform besteht; sie ist nicht ohne Prüfform, aber
  unvollständig.
- **verifizierbar:** nein (kein Fall)
- **klasse:** Quantor der Prüfung enger als die Zusage

### N-8 — MEDIUM: Ein Werkzeug für jede künftige JDK-Version ist ohne Beleg zugesagt

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Anforderung;
  [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle); Prüffrage 2
- **pfad:** `spec/lastenheft.md` · „gebaut mit dem Native-Image-Werkzeug von GraalVM für diese JDK-Version“
- **befund:** Die Zusage gilt je unterstützter JDK-Version, also auch für jede künftige LTS-Version nach
  [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle). Ob es
  dafür ein Native-Image-Werkzeug von GraalVM gibt, belegt nichts. Der Bestandsbericht hatte kein Werkzeug,
  `tool-pins.txt` pinnt keins. Fehlt es zu einer LTS-Version, blockiert das Release-Gate jedes Release. Welche
  Distribution gemeint ist (GraalVM Community, Oracle GraalVM, Mandrel, Liberica NIK), ist offen.
- **verifizierbar:** nein (Fremdsystem)
- **klasse:** Verhalten eines Fremdsystems ohne Beleg zugesagt

### N-9 — LOW: Die vorherige Kotlin-Version ist weder zugesagt noch ausgenommen

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Anforderung und e);
  [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) („die aktuelle und die
  vorherige Kotlin-Minor-Version“)
- **pfad:** `spec/lastenheft.md` · „und mit der aktuellen Kotlin-Version“
- **befund:** Für die vorherige Kotlin-Version schweigt die Anforderung; e) nennt sie nicht unter „Nicht zugesagt“.
- **verifizierbar:** nein
- **klasse:** Ausschluss implizit

### N-10 — LOW: „jedes Signaturverfahren
([LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität))“
verweist auf eine Stelle ohne diese Menge

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Negative;
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
  Vollständige Zuordnung
- **pfad:** `spec/lastenheft.md` · „eine Absicherung des Audits mit jedem Signaturverfahren
  ([LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität))“
- **befund:**
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) nennt
  keine Signaturverfahren; die Menge steht nur eine Schicht tiefer. Der Verweis kommt nicht
  an, der Quantor bleibt im Lastenheft ohne Grundmenge.
- **verifizierbar:** nein
- **klasse:** Verweis trägt die Grundmenge nicht

### N-11 — LOW: Begründungssatz zum Testkit

- **quelle:** Prüffrage 3
- **pfad:** `spec/lastenheft.md` · „Das Testkit läuft in den Tests der Anwendung und ist ausgenommen.“
- **befund:** Die Ausnahme steht schon im ersten Satz; der zweite begründet sie.
- **verifizierbar:** nein
- **klasse:** Begründung im Lastenheft

### N-12 — LOW: Glossar „Natives Image“: Bezug und Reichweite

- **quelle:** Glossar
- **pfad:** `spec/lastenheft.md` · „übersetzte Anwendung samt Framework (GraalVM Native Image), das ohne JVM läuft“
- **befund:** „das“ bezieht sich auf „Programm“, grammatisch näher liegt „Anwendung“. „nur, soweit Metadaten sie beim
  Bau nennen“ beschreibt ein Fremdsystem strenger, als die Messmethode es braucht: Erkennt das Werkzeug einen Aufruf
  mit festem Ziel selbst, ist die Aussage falsch (Annahme dieses Reviews, nicht gemessen).
- **verifizierbar:** nein
- **klasse:** Wortlaut ohne Wirkung auf das Verhalten

### N-13 — LOW: Die Gegenprobe „je Art“ setzt voraus, dass jede Art vorkommt

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Gegenproben
- **pfad:** `spec/lastenheft.md` · „Eine aus den Metadaten eines Artefakts entfernte Angabe je Art (Reflection, Proxy,
  Ressource, Dienst)“
- **befund:** Braucht kein Artefakt eine Angabe einer Art, etwa weil das Werkzeug Dienste selbst aufnimmt, ist die
  Gegenprobe für diese Art nicht ausführbar, und das Release-Gate blockiert.
- **verifizierbar:** nein
- **klasse:** Gegenprobe ohne gesicherten Gegenstand

### N-14 — INFO: Fehlercode eines fehlenden Eintrags

- **quelle:** [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen) („Fehler fremder
  Bibliotheken und der JVM sind ausgenommen“);
  [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) b)
- **pfad:** `spec/lastenheft.md` · „endet der betroffene Aufruf mit einem Fehler“
- **befund:** Ob ein Fehler der Laufzeit des Images unter „der JVM“ fällt, ist offen. Davon hängt ab, ob ein fehlender
  Eintrag einen registrierten Code braucht. Zuständig ist der Verfasser des Entwurfs.
- **verifizierbar:** nein
- **klasse:** Reichweite einer Ausnahme bei neuer Laufzeit

### Bestandsbericht

#### B-1 — MEDIUM: Zeitzonenregeln fehlen in der Suche

- **quelle:** Prüfauftrag (Vollständigkeit der Suche);
  [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) b) und c)
- **pfad:** `docs/reviews/2026-12-19-native-image-bestand.md` · „Sicherheitsdienste, Truststore, JFR,
  Systemeigenschaften“
- **befund:** Die Suche nach Daten, die das JDK zur Laufzeit liest, erfasst den Truststore und nicht die
  Zeitzonenregeln. `ZoneId.of` mit gespeicherten Namen steht in `blf-model` `AuditIdentitySupplement.kt:53` und in
  `open-iam-identity` `RecordIdentityDirectory.kt:111`. Das ist dieselbe Klasse wie A3 und trägt N-2.
- **verifizierbar:** ja (`grep -rnE 'ZoneId\.' <modul>/src/main`)
- **klasse:** Suche nach einer Klasse unvollständig

#### B-2 — LOW: Initialisierung der Klassen beim Bau ist nicht betrachtet

- **quelle:** Prüfauftrag (Annahmen markiert)
- **pfad:** `docs/reviews/2026-12-19-native-image-bestand.md` · „Kein `defineClass`, kein `MethodHandle`“
- **befund:** Der Bericht nimmt still an, dass Klassen zur Laufzeit initialisiert werden. Initialisiert der Bau sie
  (eine Option, die die Ableitung nach
  [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a) nahelegt), stehen Werte
  statischer Felder im Image, etwa
  `SecureRandom` in `KeycloakTarget.kt:654`. Die Hauptquellen führen 145 `companion object` und 17 `by lazy`.
- **verifizierbar:** ja (Suche nach `companion object`, `SecureRandom`, `Instant.now` in statischen Feldern)
- **klasse:** unmarkierte Annahme

#### B-3 — LOW: Vom Compiler erzeugte dynamische Aufrufe, virtuelle Threads und Normalisierung ohne Annahme

- **quelle:** Prüfauftrag (Kotlin-Lambdas)
- **pfad:** `docs/reviews/2026-12-19-native-image-bestand.md` · „kein `LambdaMetafactory` von Hand“
- **befund:** „von Hand“ lässt die vom Kotlin-Compiler erzeugten `invokedynamic`-Aufrufe (Lambdas, Verkettung von
  Text) offen, ohne Annahme. Ebenso fehlen `Thread.ofVirtual` (`KeysWithinDeadline.kt:25`,
  `SystemRolesAtDecision.kt:36`) und `Normalizer.normalize` mit Daten des JDK (`PseudonymEqualityForms.kt:153`,
  `ObjectCommandContent.kt:79`, `KeycloakTarget.kt:730`). Der Weg über `PseudonymEqualityForms` gehört zur
  Pseudonymisierung. Keine Java-Serialisierung und kein `kotlinx.serialization` (nachgefahren, ohne Treffer).
- **verifizierbar:** ja (Suche)
- **klasse:** unmarkierte Annahme

#### B-4 — LOW: „laut“ beruht auf nicht gemessenem Verhalten, ohne Annahme

- **quelle:** Kopfregel des Berichts („wo es auf Verhalten von GraalVM beruht … steht Annahme“)
- **pfad:** `docs/reviews/2026-12-19-native-image-bestand.md` · „laut („No suitable driver“)“
- **befund:** Die Einstufung „laut“ bei L7 bis L16, R1 und R2 beruht ebenso auf nicht gemessenem Verhalten des
  Werkzeugs wie A1 bis A4, trägt aber keine Annahme. Bei L14 ist unklar, ob es überhaupt fehlschlägt. Nimmt das
  Werkzeug Einträge unter `META-INF/services` selbst auf (so auch A4), findet `DriverManager` den Treiber.
- **verifizierbar:** nein (nur durch einen Bau)
- **klasse:** Kopfregel nicht durchgehalten

#### B-5 — LOW: IAM-Abschnitt nennt die Schemaressourcen nicht

- **quelle:** Vollständige Zuordnung
- **pfad:** `docs/reviews/2026-12-19-native-image-bestand.md` · „Der eigene Code braucht keine Reflection. Bedarf
  entsteht an zwei Stellen“
- **befund:** `open-iam-identity`, `open-iam-access` und `open-iam-provisioning` liefern je
  `META-INF/open-iam/schema/<artefakt>.yaml`, gelesen über L11. Die Tabelle zählt sie in den sechs Ressourcen, der
  Text nennt sie nicht als Bedarf.
- **verifizierbar:** ja (`find iam -path '*src/main/resources*'`)
- **klasse:** Zählung und Text weichen ab

#### B-6 — INFO: Basiskomposition umgeht den festgelegten Ladeweg (außerhalb des Gebiets)

- **quelle:** SPEC-253 Nr. 4 („Die Initialisierung … lädt die Typmodule über `ServiceLoader<TypeModuleProvider>`“);
  Gebiet [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)
- **pfad:** `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/
  Basiskomposition.kt` · „TypeRegistry.register(listOf(IdentityTypeModule(), ReferenceIdentityTypes)“
- **befund:** Code und Spezifikation nennen verschiedene Ladewege. Für das native Image ist das der Grund, warum N-7
  den Dienstweg ungeprüft findet. Zuständig ist das Gebiet
  [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code).
- **verifizierbar:** ja (Lesen)
- **klasse:** Code weicht vom festgelegten Weg ab

Nachgefahren ohne Build: die Muster des Berichts über alle Hauptquellsätze, dazu eigene Suchen nach Zeitzonen,
`SecureRandom`, `Locale`, `System.getenv`, Klassenladern, virtuellen Threads, `javax.xml`, `javax.naming`, Charsets,
Normalisierung, `Collator`, Serialisierungsbibliotheken in den Build-Dateien. Stichproben der Zeilenangaben S1
(`PostgresUnitOfWork.kt:286-289`) und S6 stimmen. Markierte Annahmen bei S6, A1 bis A4, L1, L6, L11, L17 und der
Groß- und Kleinschreibung nach Gebietsschema sind als solche erkennbar.

## Was die Spezifikation danach ändern muss

Das Lastenheft sticht; diese Punkte sind keine Befunde am Entwurf, sondern Folgen seiner Freigabe:

1. **SPEC-253 Nr. 4 b):** „ein Annotationsprozessor und eine Vorab-Datei gibt es nicht“ steht gegen die Ableitung
   beim Bau nach [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a). Die
   Spezifikation legt fest, was beim Bau entsteht und dass es keine Datei der Anwendung
   ist. **Nr. 4 g):** „in der Reihenfolge der Deklaration, in der die JVM sie liefert“ hat im Image keine JVM; die
   Zuordnung bei Feldern gleichen Typs (A1) braucht eine Quelle der Reihenfolge, die in beiden gilt. **Nr. 1 c),
   Nr. 4 b):** Lesen per Reflection mit den Angaben, die das Framework mitbringt. **Nr. 4 f) (1):** ein Provider, den
   das Image nicht laden kann.
2. **SPEC-199** `SUPPORTED_RUNTIMES`: Werkzeug und Version für das native Image je JDK-Achse; dazu Pin und
   Prüfform nach AGENTS.md §3.1 und die Laufzeitmatrix (SPEC-064).
3. **SPEC-432 Nr. 4:** Die Auto-Konfiguration von Spring Boot muss zur Verarbeitung beim Bau passen. **Nr. 5:**
   „Das Laden der Typmodule … ist davon unberührt“ gilt im Image nicht mehr ohne die Angaben nach Nr. 1. **Nr. 6
   und 7:** Versionen und Nachweis je Integration im Image oder die Grenze nach
   [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) d).
4. **SPEC-446 Nr. 3 g):** Name der Verletzung im Image; der Weg über Klassen des Treibers (S1) und die Version des
   Treibers, für die Angaben mitkommen (N-6).
5. **Neu:** Fehlercode und Meldung für eine fehlende Angabe
   ([LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) b),
   [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)); Zeitzonen und Truststore nach
   c);
   Diagnose mit JFR (D1, D2) im Image; die Zuordnung von
   [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) in SPEC-280 und die Stellen mit
   „Basiskomposition
   (alles in einem JVM-Prozess)“ (Spezifikation Zeilen um 15357 und 26809) nach der Klärung von N-3.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel ([LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image), Glossar, Historie) | geprüft, ohne Befund: nur `LH-*`-Kennungen, keine `SPEC-*`/`ARC-*`, ADR, Slice oder Datei außerhalb von `spec/` |
| Kennungen in [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) | geprüft, ohne Befund: [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a), [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle), [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-QA-09](../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur), [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance), [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) vorhanden; [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) siehe N-10 |
| Widerspruch zu [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) | geprüft, ohne Befund: „Kotlin/JVM“ bleibt Sprache und Bytecode; natives Image ist kein Betriebsmodell |
| Widerspruch zu [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) | geprüft, ohne Befund: Artefaktmenge und Ausnahmen (Testkit, BOMs) passen zu a) |
| Widerspruch zu [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance), [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) | geprüft, ohne Befund außer N-3: deren Werte gelten nach Abgrenzung für die Referenzanwendung |
| Widerspruch zu [LH-QA-09](../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur) | geprüft, ohne Befund: b) nimmt sie als Maßstab, ersetzt sie nicht |
| §5 Out-of-Scope | geprüft, ohne Befund: „Keine Veröffentlichung von Container-Images“ passt zu e) |
| Prüfform d) | geprüft, ohne Befund: Gegenprobe für Grenze ohne Dokumentation und Release-Nachweis |
| Prüfform a) (Framework-Klassen) | geprüft, ohne Befund: Gegenprobe für eine Metadatendatei der Referenzanwendung |
| Historie 0.111.0 | geprüft, ohne Befund: Verweis „—“ wie bei 0.110.0, Inhalt deckt den Diff |
| Form nach Modul 3 (Anforderung, Messmethode, Gegenproben, Release-Gate) | geprüft, ohne Befund außer N-4, N-5, N-11 |
| Bestandsbericht: Messbefehle | nachgefahren ohne Build; Befunde B-1 bis B-5 |

## Summary

Blockierend sind N-1 (HIGH, Zusage ohne Prüfform mit stillem Ausfall der Pseudonymisierung), N-2 (c) ohne Prüfform,
offene Menge) und N-3 (Basiskomposition als natives Image gegen ihre Bestimmung im Lastenheft). N-4 bis N-8 sind
MEDIUM für den Verfasser, N-9 bis N-13 LOW, N-14 INFO. Der Bestandsbericht ist im Kern tragfähig. Ihm fehlen die
Zeitzonenregeln (B-1, MEDIUM), und drei Annahmen sind nicht markiert (B-2 bis B-4). Die Folgen für die Spezifikation
stehen oben; sie sind keine Befunde am Lastenheft.

**Verdikt:** nicht freigabereif — Korrektur von N-1 bis N-3, danach eine Nachschau allein dieser drei.

## Nachschau

Eine gezielte Runde allein zu N-1 bis N-3. Dazu kam die Frage, ob die Korrektur etwas Neues widerspricht. Gegenstand
sind die Commits `6a4bd2541` (Lastenheft) und `311a5b40e` (Bestandsbericht, nur als Eingang gelesen), Zweig
`lh-nativ`, ohne Build. Suchregel im Lastenheft: `Basiskomposition|je Komposition|jede[rn]? (weitere )?Komposition`
(78 Treffer, die Stellen mit einer Prüfung gelesen), `JVM-Prozess` (§1 c), Abschnitt Nutzung in einem
JVM-Prozess, [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) Happy Path,
[LH-QA-09](../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur), Glossar),
`Zeitzone` ([LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
[LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image)), `JDK-Version`.

| Finding | Ausgang |
|---|---|
| N-1 | behoben: Die Gegenproben entfernen je eine Angabe zu Typdeklaration samt Pseudonymisierung, Name der Verletzung, Ressource und Proxy und verlangen einen Fehler statt eines Ergebnisses („Attribut im Klartext“ ist ausdrücklich rot). |
| N-2 | behoben: c) ist auf den Truststore geschlossen und hat eine Gegenprobe zur Dokumentation und eine TLS-Gegenprobe; die Zeitzonen stehen unter b) mit Negative-Fall (unbekannte Zone, Zeitumstellung). Rest siehe NS-2. |
| N-3 | behoben: Der „native Lauf“ ist ausdrücklich keine weitere Komposition, die Prüfungen je Komposition gelten für ihn nicht. Er heißt nicht Basiskomposition, daher bleibt das Glossar („alles in einem JVM-Prozess“) wahr. Die 78 Treffer nennen keine Prüfung, die ihn trotzdem erfasst. |

### NS-1 — MEDIUM (blockierend): Die neue Ausnahme „kein Werkzeug“ hat keine Prüfform

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Anforderung;
  Prüffrage 4
- **pfad:** `spec/lastenheft.md` · „gilt die Anforderung für sie nicht, und der Release-Nachweis weist das aus“
- **befund:** Die Ausnahme ist neu und nimmt eine ganze JDK-Version aus dem Release-Gate. Keine Gegenprobe verlangt,
  dass ein Release ohne nativen Lauf für eine unterstützte JDK-Version und ohne Ausweis scheitert. Ein Release kann
  den Lauf für JDK 25 also auslassen, ohne dass etwas rot wird.
- **verifizierbar:** nein (kein Kriterium)
- **klasse:** Zusage ohne Prüfform (Ausnahme ohne geprüften Ausweis)

### NS-2 — MEDIUM: „JVM derselben JDK-Version“ hat bei Zeitzonen zwei Lesarten

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) b);
  [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle) („JDK-Version“ meint dort die
  LTS-Version)
- **pfad:** `spec/lastenheft.md` · „wie auf der JVM derselben JDK-Version; das gilt auch für Daten, die das Image beim
  Bau aus dem JDK übernimmt“
- **befund:** Die Zeitzonendaten ändern sich mit Patch-Versionen innerhalb einer LTS-Version. Ein Image, das mit
  21.0.5 gebaut ist, weist eine Zone ab, die eine JVM 21.0.9 kennt. Nach der einen Lesart (gleiche LTS-Version) ist b)
  dann gebrochen, nach der anderen (gleicher Build des JDK) nicht. Die Messmethode vergleicht im selben Lauf und
  sieht den Unterschied nicht. Das ist keine Schutzwirkung, daher nicht blockierend.
- **verifizierbar:** nein
- **klasse:** zwei Lesarten der Reichweite

### NS-3 — LOW: Version des Treibers ohne Prüfform

- **quelle:** [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) a)
- **pfad:** `spec/lastenheft.md` · „in der Version, die die Anwenderdokumentation des Release nennt“
- **befund:** Dass der native Lauf genau diese Version nutzt und dass die Dokumentation sie nennt, prüft keine
  Gegenprobe. N-6 ist damit beantwortet.
- **verifizierbar:** nein
- **klasse:** Bezug ohne Abgleich

Ohne Befund: e) (vorherige Kotlin-Version, Ressourcen der Anwendung, andere Treiberversion) passt zu a) und
[LH-RB-01](../../spec/lastenheft.md#lh-rb-01--plattform-kotlin-jvm-und-betriebsmodelle).
Das Glossar „Natives Image“ ist korrigiert. b) „Fehler der Laufzeit im Sinn von
[LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)“ widerspricht
[LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen)
nicht. Der Verweis auf [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) trägt die Zeitzone der
Installation.

**Verdikt der Nachschau:** nicht freigabereif. Allein NS-1 blockiert; die Korrektur ist eine Gegenprobe. NS-2 und
NS-3 gehen an den Verfasser. Nach der Regel des Spec-Reviews wird danach nichts mehr nachgeschaut.
