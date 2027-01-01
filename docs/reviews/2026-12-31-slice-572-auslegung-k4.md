# Slice 572 · Auslegung zum Ausschluss vor einem Bestandswechsel (K4)

Statisch geprüft an einem separaten Archiv von `21dd2ce457345230c8ff20090f09fda2ba6e4c5b`.
Die Spec und [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) sind gegenüber `main` bei
  `a49c6856b` inhaltsgleich.

## Ergebnis für Schritt 13

**[ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) genügt für eine zusätzliche
  installationsweite Advisory-Sperre im PostgreSQL-Adapter.**
Geteilt verträgt sie sich mit jedem anderen geteilten Erwerb. Exklusiv wird sie nur für einen an sich
zulässigen Altbestandswechsel ohne zuverlässig bestimmbare Menge der betroffenen Module versucht.
Ohne diese Menge lässt sich für keine Bindung die Unbetroffenheit belegen. Der Versuch scheitert bei
Belegung sofort und vor einer Änderung. Für einen belegten Bestand bleiben die konkreten Artefaktnamen
maßgeblich. Eine reine Änderung des Adaptergrundschemas ohne Modulbezug hat eine bekannte leere Menge.

Dies konkretisiert den Ausschluss aus [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
  Nr. 6 und SPEC-256 Nr. 1 innerhalb der Datenhaltung.
Die in Schritt 13 des Implementer-Workflows genannten Eigenschaften von Build und Gates ändern sich
dadurch nicht. Es ändern sich weder Signatur noch zugesagte Ergebnisse des Ports. Die gemeinsame Sperre
belegt keine Herkunft und verleiht weder Schreibberechtigung noch eine Erlaubnis zum Austragen.

## Entscheidungsfälle

| Zustand bei der Bereitstellung | Folge |
|---|---|
| Betroffene Artefakte vor und nach der Änderung sind vollständig bestimmbar | Die Namen beider Seiten einschließlich früherer Layouts und aller beteiligten Eigentümer ausschließen, in aufsteigender Reihenfolge. Eine alleinige Bindung eines fremden Moduls verhindert diesen Ausschluss nicht. |
| Kein gespeicherter Herkunftsnachweis, aber belegte Vor- und Nachinventare oder anderweitig eindeutig vorgegebene betroffene Namen | Dasselbe Verfahren mit konkreten Namen. Eine normale Migration legt keinen erstmaligen Herkunftsnachweis an. |
| Zulässige ältere Migration ohne belastbar bestimmbare Namen | Zusatzsperre ausschließlich und ohne Warten versuchen, bis Commit oder Rollback halten. Keine positive Zuordnung veröffentlichen. Das Austragen bleibt ohne vollständigen Herkunftsnachweis gesperrt. |
| Nachgewiesen keine betroffenen Module | Kein exklusiver Modulausschluss aus K4. Sonstige Regeln des jeweiligen Upgrades gelten weiter. |
| Geltender Nachweis, vorgeschriebene Unterlagen fehlen oder der Ausgangsstand weicht ab, Widerspruch oder Lesefehler | Migration abbrechen. Die Zusatzsperre heilt keinen fehlenden fachlichen Beleg. Für das ausdrücklich vorgesehene Wiederherstellen eines ungültigen Nachweises gilt der eigene Übernahmeweg mit unabhängigen Unterlagen. |

## Trennende Belege

- SPEC-256 Nr. 1 Z. 31142–31169 unterscheidet den Nachweis der Herkunft, die sichere Veröffentlichung
  und den Ausschluss während einer Änderung. Der Wiederanwendungskatalog, heutige Deklarationen und
  Tabellennamen allein tragen keine Artefaktzuordnung. Eine bloße Lücke schließt einen positiven
  Nachweis aus. Bereits belegte Eigentümer und Altlayouts dürfen durch die Migration nicht verloren gehen.
- [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1–5, SPEC-428 Nr. 8 a) und b),
  SPEC-441 Nr. 2 i) und 9 (`PERS-CT-30`) und die Sicht
  `spec/architecture.md` Z. 1883–1890 halten Bindung, Transaktionsschutz und unabhängiges Austragen
  auseinander. Insbesondere muss der Ausschluss eines anderen Namens trotz fremder Bindung gelingen.
  Eine pauschal exklusive Sperre für jeden Wechsel oder jedes Austragen verletzt diese Trennung.
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) tragen Portvertrag, Löschumfang
  und Wiederanwendung beim Restore.
- Slice 771 §3 übergibt den Ausschluss an 572. Der Abschnitt „Schreibwege des Nachweises“ und
  `docs/user/betrieb-restore.md` Z. 486–529 erlauben Migration ohne vorherigen Nachweis und ohne
  Neuanlage. `ModultabellenNachweisIntegrationTest.kt` H7 Z. 271–283 **übergibt auch in diesem Fall**
  über `migrationen` Z. 621–628 ein `PostgresModuleMigration` mit beiden Inventaren. Dieser Fall
  allein belegt daher keinen Wechsel mit unbekannten Namen. H10 Z. 495 ff. prüft Prozessaktivierung
  und Formtabellen ohne Nachweiszeile, ohne Katalogzeile und ohne Nachweistabelle, daneben den
  widersprüchlichen Nachweis. H12 und H13 halten Eigentümer und Ausschluss ausgetragener Module.
- Slice 772 §3 verlangt den nicht wartenden Erwerb, denselben Schlüssel je Modul und die Bestätigung
  der eigenen Sitzung. Slice 571 behandelt andere Persistenzverträge. Sein DDL-Nachzug ist ein
  Testschema und gibt keine neue Migrationsregel vor. Slice 572 §3 B, Tabelle „Schreibwege“ und K4
  binden auch die Bereitstellung vor DDL und vor wartenden Tabellensperren. Die Bestätigung der
  Standursache an `blf_stand_cause` ist dort ausdrücklich als reines Grundschema eingeordnet.

## Folgerungen für die betroffenen Pfade und Gegenproben

- Unter `blf/adapters/driven/blf-persistence-postgresql/src/main/` müssen `PostgresModuleUseStore.kt`
  und `AdvisoryLockKeys.kt` bei dieser Lösung denselben zusätzlichen Schlüssel je Installation nutzen,
  getrennt von den Artefaktnamen. `bind` hält ihn geteilt auf der ursprünglichen physischen Sitzung,
  `protect` zusätzlich auf der Arbeitsverbindung bis zum Transaktionsende, auch nach Schließen bzw.
  Verlust der Sitzung. Die Bestätigung erfolgt erst nach allen Sperren. Bei leerer Modulmenge bleibt
  es ohne Sitzung. `tryExclude` prüft zuerst den Installationsraum und versucht den gemeinsamen
  geteilten Schutz und den konkreten exklusiven Namen ohne Warten. Erst der Erfolg beider rechtfertigt
  `provenEmpty`. Der gemeinsame Schlüssel allein erzeugt keinen Ausschlussbeleg für einen Namen.
- Benannte Änderungen brauchen denselben geteilten Schutz, damit der unerkennbare Altbestand auch
  gegen eine parallel beginnende Bereitstellung gesichert ist. Der exklusive Altwechsel muss ebenso
  neue Bindungen, Werkzeuge und weitere konkurrierende Wechsel abweisen. Wenn ein Vorablesen die
  Sperrwahl bestimmt, muss der Stand unter dem Schutz noch stimmen. Bei Änderung ohne Wirkung abbrechen
  oder auf frischem Stand neu bestimmen. Kein Leser darf zuerst auf einen exklusiven Tabellenzugriff
  eines anderen Bereitstellers warten und danach dessen Belegung übersehen.
- `PostgresReplayCatalogSetup.kt` unterscheidet `migrate`, `migrateModules`, `adopt` und `adoptModules`.
  Bei bestehendem Nachweis prüft `installedModules` die bisherige Zuordnung. `adopt` verlangt seine
  unabhängigen Replay-Unterlagen auch ohne Modulzuordnung. `adoptModules` stellt aus zwei abgeglichenen
  Unterlagen eine Zuordnung her. `ModuleOriginProof.kt` trennt fehlende Zeile von einem ungültigen Stand.
  `PostgresValueFormUpgrade.kt` nimmt schon vor dem DDL eigene Sperren. In der Referenzanwendung
  ruft `ObjectVersionProvenanceUpgrade.install` den Pfad `RegistryTextUpgrade.installBound` auf.
  Dort liegt `withExclusiveAccess` vor dem DDL. Der K4-Ausschluss muss auf allen diesen Wegen
  rechtzeitig greifen. Ein bekannter Eigentümer einer Ressourcentabelle bleibt auch ohne gespeicherte
  Herkunft ein konkreter Sperrname, soweit die betroffenen Namen damit vollständig bestimmt sind.
- Als Gegenproben trennen sich laufende Bindung, offener Transaktionsschutz nach Freigabe der Sitzung,
  Werkzeug und anderer Bestandswechsel, jeweils auch in Gegenrichtung. Daneben gehören ein freier
  Altwechsel ohne neue Nachweiszeile, eine unbeteiligte Bindung bei bekanntem Inventar, Belegung allein
  im Vor- oder Nachstand und die Abweisung einer widersprüchlichen Migration. Vor Einführung sind
  Instanzen mit altem Sperrvertrag stillzulegen
  ([ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 5). Die Vorgaben zum Anhalten
  und Sichern
  aus `docs/referenzanwendung/registry-text-upgrade.md` und der Restore-Anleitung gelten weiter.

**Grenze des Urteils.** Ein genereller installationsweiter Ausschluss bei bekanntem Bestand, eine
veränderte Portsemantik oder eine positive Herkunftsaussage ohne Nachweis wäre von dieser Auslegung
nicht gedeckt. Für den beschriebenen engen Mechanismus ist keine neue Entscheidung erforderlich.
Keine Ausführung von Tests oder Builds und keine Änderung im Repository.
