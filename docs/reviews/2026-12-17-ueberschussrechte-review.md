# Review-Report: Überschussrechte und Schadensradius der technischen Identitäten — 2026-12-17

**Review-Art:** Spec-Review nach [MR-005](../../harness/conventions/MR-005-spec-review.md), beschränkt auf die
geänderten Stellen und die Stellen, auf die sie sich stützen

**Gegenstand:** Zweig `ueberschussrechte`, ein Commit: `e4a3344bb`, Basis `f93a10916` auf `main`
(`spec/specification.md`: `THR-100` im Register `SPEC-156`, Historie-Zeile; `docs/user/betrieb-rechte-im-ziel.md`:
Abschnitte „Überschussrechte und Schadensradius“ und „Bei Verdacht auf entwendete Zugangsdaten“, Verweis im Hinweis
der Einrichtung; `docs/referenzanwendung/registry-text-upgrade.md`: Hinweis zu den Variablen `OPENIAM_…_JDBC_URL`).
Der Commit liegt bisher nur auf dem Zweig.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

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

- Lastenheft 0.107.1 auf dem Zweig, 0.108.1 auf `main`, wörtlich gelesen:
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) a), d), e) und das Kriterium „Boundary
  (Betreiberanleitung)“, [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) d) bis f)
  mit den Kriterien zur technischen Identität,
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) f) bis h),
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
  Beschreibung,
  [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) (Notfallentzug, Reichweite),
  die Historienzeilen 0.107.0 bis 0.108.1
- Spezifikation: `SPEC-039`, `SPEC-049`, `SPEC-056`, `SPEC-057` (`SEC-14`, `SEC-15`), `SPEC-095` f), `SPEC-112`
  (Assets, Boundaries, Flüsse), `SPEC-113`, `SPEC-114`, `SPEC-137` Nr. 5, `SPEC-138` Nr. 6, `SPEC-139`, `SPEC-141`,
  `SPEC-155` Nr. 8, `SPEC-156`, `SPEC-182`, `SPEC-183`, `SPEC-212` samt „Grenzen je Ziel“
- Betreiberanleitung `docs/user/betrieb-rechte-im-ziel.md` ganz, `MR-004`
- Code und Importe: Keycloak-Connector (`KeycloakTarget.kt`), die drei Realm-Importe mit dem Service-Account des
  Connectors, `SecretValue`, `DateiSecretProvider`, Ablage-Anmeldung (`ArchiveConnection`, `ArchiveLogin`),
  `AuditChainVerification`, `Referenzschema` und die Upgrade-Skripte unter `tools/repo/`
- Anlass: die Anforderung „Mandantentrennung, Least Privilege und Secret-Schutz“ der Zero-Trust-Reference
  (Überschussrechte mit ihrer Konsequenz dokumentieren)
- `AGENTS.md` (Hard Rules), Reviewer-Typ (Blockade bei Spec-Reviews, seit slice-382)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | `THR-100` führt als Gegenmaßnahme das Sperren „in der Secret-Verwaltung“. Gegen den eigenen Angriffsweg des Eintrags („nach Entwendung aus der Secret-Verwaltung“) wirkt das nicht: Wer die Zugangsdaten hat, meldet sich weiter am Ziel an, bis sie dort widerrufen sind. Die Schutzwirkung ist ohne Beleg und Entscheidung zugesagt; die Betreiberanleitung nennt richtig allein den Widerruf im Ziel. | `MR-005` (Schutzwirkung ohne Beleg), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) | `spec/specification.md` · „Sperren der Identität allein durch den Betreiber im Ziel oder in der Secret-Verwaltung“ | nein — Review | Gegenmaßnahme wirkt nicht gegen den eigenen Angriffsweg |
| F-2 | MEDIUM | Die Folge „danach scheitert jeder Auftrag an das Ziel mit `CREDENTIALS_INVALID`“ widerspricht `SPEC-095` f) (2): Scheitert `resolve`, ist das `RETRYABLE`. Auch beim Sperren im Ziel ist der Code nicht für jedes Ziel `CREDENTIALS_INVALID`: Eine deaktivierte oder entrechtete Identität kann das Ziel mit fehlenden Rechten beantworten (`INSUFFICIENT_RIGHTS`). Schritt 2 der Anleitung übernimmt die Aussage. | `MR-005` (Widerspruch zweier Stellen), `SPEC-139`, `SPEC-095` f) | `spec/specification.md` · „danach scheitert jeder Auftrag an das Ziel mit `CREDENTIALS_INVALID` (SPEC-139)“; `docs/user/betrieb-rechte-im-ziel.md` · „Ab dann scheitern die Aufträge an dieses Ziel mit `CREDENTIALS_INVALID`.“ | nein — Review | Folge einer Sperre weiter behauptet als festgelegt |
| F-3 | MEDIUM | Der Schadensradius ist bei mehreren Zielen enger als die Spalte „Nicht begrenzt“ von `SPEC-212`: LDAP wirkt über einen übernommenen DN in Gruppen außerhalb des Teilbaums und über Namen auch außerhalb des Verzeichnisses ([LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) f), g)); JDBC `ACCOUNTS_AND_ROLES` erreicht über übernommene Konten deren Rechte bis zur Superuser-Mitgliedschaft; SCIM hat keine zugesagte Begrenzung, die Pflichtkonfiguration erlaubt das Ändern jeder `Group`; Active Directory nimmt auch Konten außerhalb der Such-Basis in Gruppen der Positivliste auf. Tabelle und `THR-100` nennen diese Wirkungen im Radius nicht; `THR-100` verweist danach auf „nicht begrenzt“, so dass zwei Lesarten entstehen. | `MR-005` (zwei Lesarten), `SPEC-212` „Grenzen je Ziel“, [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) f) | `docs/user/betrieb-rechte-im-ziel.md` · „\| LDAP \| die Teilbäume der Abbildung \|“, „\| JDBC, Konten und Rollen \| die Rollen des ganzen Clusters \|“, „\| SCIM \| der Dienst \| schreibt beliebige Attribute von Benutzern“; `spec/specification.md` · „die Teilbäume der Abbildung (LDAP)“ | nein — Review | Schadensradius enger als die Spalte „Nicht begrenzt“ |
| F-4 | MEDIUM | Außerhalb des Commits: Die Upgrade-Werkzeuge rufen `DriverManager.getConnection(<Variable>)` ohne Fang auf. Ist die Adresse kein gültiger PostgreSQL-URL, etwa nach einem Tippfehler, wirft der JDK „No suitable driver found for“ mit der ganzen Adresse; der Stacktrace gibt damit Zugangsdaten aus, die der neue Hinweis in der Adresse zulässt. `AuditChainVerification` fängt den Fehler und gibt keinen Text aus. | [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz), `harness/README.md` §Safety and scope boundaries | `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Referenzschema.kt` · „DriverManager.getConnection(requiredEnv(\"OPENIAM_REGISTRY_UPGRADE_JDBC_URL\"))“ | nein — Review; ein Fall mit ungültiger Adresse und Kennwort würde es zeigen | Zugangsdaten im Fehlertext eines Werkzeugs |
| F-5 | LOW | Zwei Verweise der Gegenmaßnahme zeigen auf Abschnitte ohne die Festlegung: „je Ziel eine eigene technische Identität“ steht in `SPEC-137` Nr. 5, nicht in `SPEC-212`; „je Versuch aufgelöst“ steht in `SPEC-095` f) (1), nicht in `SPEC-141` Nr. 1. | Maintainability | `spec/specification.md` · „Je Ziel eine eigene technische Identität in der Pflichtkonfiguration (SPEC-212)“ | nein — Review | Verweis auf Abschnitt ohne die Festlegung |
| F-6 | LOW | Register und Anleitung erfassen verschiedene Identitäten: Die Tabelle der Anleitung führt das LDAP-Konto für Verweise, `THR-100` nicht. Die technische Identität der Quelle SAP SuccessFactors, deren Zugangsdaten alle abgebildeten Personaldaten lesen, steht in keinem von beiden. | `MR-005` (vollständige Zuordnung), die Anforderung „Mandantentrennung, Least Privilege und Secret-Schutz“ der Zero-Trust-Reference | `spec/specification.md` · „der Identitätsbestand (HashiCorp Vault)“; `docs/user/betrieb-rechte-im-ziel.md` · „\| LDAP, Konto für Verweise \|“ | nein — Review | Gegenstand von Register und Anleitung verschieden |
| F-7 | INFO | Der Zweig zweigt vor Lastenheft 0.108.0 ab. `git merge-tree` meldet einen Konflikt in der Historie von `spec/specification.md`; inhaltlich ändern 0.108.0 und 0.108.1 nichts, was die neuen Aussagen berührt. | — | `spec/specification.md` · letzte Historie-Zeile | ja — `git merge-tree --write-tree main HEAD` | Zweig hinter `main` |
| F-8 | INFO | Form von `THR-100`: Schema, Kennung (frei), STRIDE `S/E`, Asset `A-01/A-03`, Fluss `DF-07/DF-11` und Einstufung „Kritisch“ entsprechen dem Register und `THR-020`/`THR-037`. Die Negativtests prüfen die Gegenmaßnahmen innerhalb der Aufträge, nicht den Missbrauch außerhalb; der verbleibt kritisch. Nach `SPEC-113`, `SPEC-114` Nr. 4 und `SPEC-056` braucht das Release dafür eine befristete Risikoakzeptanz des Security Owner; Träger ist das Security-Review-Gate nach `SPEC-049` Nr. 1 e), das im Repo noch kein Target hat. Der Commit muss dazu nichts liefern. | `SPEC-039`, `SPEC-056`, `SPEC-113` | `spec/specification.md` · „\| THR-100 \| S/E \|“ | nein — das Gate nach `SPEC-049` hat noch kein Target | — |
| F-9 | INFO | Außerhalb des Commits, an den Architect: Die Tabellen von `SPEC-112` führen keine Boundary und keinen Fluss zwischen Framework und Secret-Verwaltung (Port `SecretProvider`), obwohl `THR-019` und `THR-100` die Entwendung dort nennen. Nach `SPEC-049` Nr. 2 erkennt das Gate das nicht. | `SPEC-049` Nr. 2, `SPEC-112` | `spec/specification.md` · „\| TB-11 \|“ | nein — Review | Vertrauensgrenze nicht im Datenflussmodell |
| F-10 | INFO | Kein Change Request nötig: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) trägt die Aussage (Administrator des Bereichs der Pflichtkonfiguration, „was sie begrenzt und was nicht“). Die Prüfform ist das Kriterium „Boundary (Betreiberanleitung)“ mit der Prüfung der Betreiberanleitung nach `SPEC-155` Nr. 8. Die neuen Abschnitte sind abgeleitet; das Gate prüft sie nicht. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) | `docs/user/betrieb-rechte-im-ziel.md` · „## Überschussrechte und Schadensradius“ | nein — die Prüfung nach `SPEC-155` Nr. 8 hat noch kein Target | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Keycloak gegen [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) e), Connector und Realm-Importe | geprüft, ohne Befund: Der Service-Account trägt in allen drei Importen genau `query-users`, `query-clients`, `query-groups`, `view-users`; die Berechtigungen geben `manage` und `map-roles` an allen Benutzern und `map-role` allein an den Rollen der Positivliste. Zeile und Abschnitt (Übernahme ungeschützter Benutzer, Rollen der Positivliste an sich selbst, Anmeldung als genannte Clients, Realm als Bereich) stimmen damit und mit e) überein. |
| Kubernetes, Vault, JDBC `APPLICATION_TABLES`, Cloud-Ziele, SAP SuccessFactors als Ziel | geprüft, ohne Befund gegen `SPEC-212` und das Nachschlagen |
| Positivliste, Sicherheitssperre, Notfallentzug wirken nicht auf die technische Identität; allein der Betreiber sperrt im Ziel | geprüft, ohne Befund: deckt sich mit [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) (die technische Identität selbst ist ausgenommen), [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel) f) (eigener Service-Account weder zugeordnet noch geändert) und [LH-FA-57](../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) in 0.107.1 und 0.108.1 (Notfallentzug wirkt auf Vertrauensanker und Nachweise) |
| Zugangsdaten in Log, Audit, Ausnahmen, `toString` (Stichprobe) | geprüft: `SecretValue` nennt in `toString` allein die Art, `ArchiveLogin` erbt das; `DateiSecretProvider` meldet Referenz und Pfad; der Keycloak-Connector wirft `Failed` allein mit Fehlerklasse und hält das Token je Aufruf; die Realm-Importe tragen Platzhalter statt Geheimnissen. Befund allein F-4. |
| Prüfung auf Abweichungen (`SPEC-138` Nr. 6, `SPEC-182`, `SPEC-183`) | geprüft, ohne Befund |
| Decken-Regel | geprüft, ohne Befund: `THR-100` und die Historie-Zeile nennen weder ADR noch Slice, Welle oder Commit |
| Zeilenlänge und Links | `make docs-check-host` nach dem Schreiben dieses Reports: 0 Befunde |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Gegenmaßnahme wirkt nicht gegen den eigenen Angriffsweg · Folge einer Sperre weiter
behauptet als festgelegt · Schadensradius enger als die Spalte „Nicht begrenzt“ · Zugangsdaten im Fehlertext eines
Werkzeugs · Verweis auf Abschnitt ohne die Festlegung · Gegenstand von Register und Anleitung verschieden ·
Vertrauensgrenze nicht im Datenflussmodell

## Verdikt

**Merge-blockierend:** nein. Bei einem Review an einer Spezifikation blockieren allein ein Widerspruch zu ADR oder
Lastenheft, ein Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform (Reviewer-Typ, seit slice-382). Keiner der
Befunde ist davon: F-1 widerspricht keinem Lastenheft, es sagt eine Schutzwirkung zu, die nicht besteht; F-2 ist ein
Widerspruch innerhalb der Spezifikation. Die Kategorie HIGH bleibt.

**Empfehlung vor dem Merge:** F-1 bis F-3 sind echte Fehler in Aussagen, auf die sich Betreiber und Security Officer
bei der Bewertung des Restrisikos stützen sollen, und mit Wortlaut zu beheben. F-3 ist eine Klasse: Abzudecken ist jede
Zeile, deren Radius enger ist als ihre Spalte „Nicht begrenzt“, nicht allein die vier genannten.

**Übergabe:** F-1, F-2, F-3, F-5 und F-6 gehen an den Verfasser; F-4 und F-9 liegen außerhalb des Commits und gehen an
einen Folge-Slice bzw. den Architect. Vor dem Merge ist der Zweig auf `main` zu bringen (F-7). Dieser Report ersetzt
keine Verifikation.
