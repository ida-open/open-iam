**Vorgang:** slice-289
**Fund:** Auf `92cad4a2c` bestanden die seriellen Closure-Targets alle 216 Fälle, Exit 0.
Die JUnit-Suitezeiten betragen 522,190 s (PostgreSQL), 24,225 s (Keycloak) und 8,835 s (ganzer Weg),
zusammen 555,250 s. Die tatsächliche Wandzeit ist aus den Start-/Abschlussmeldungen der jeweiligen
systemd-Scopes einschließlich Cleanup ermittelt. Der erfolgreiche PG-Lauf dauerte 574,668230 s,
der erfolgreiche Keycloak-Lauf einschließlich ganzem Weg 181,552492 s, zusammen 756,220722 s
(T3: 1200 s). Die beiden roten PostgreSQL-Vorläufer auf `0f32d1c28` und `60ad75c31` beanspruchten
486,137313 s bzw. 524,481249 s. Der tatsächliche Zusatzaufwand beträgt 1010,618562 s. Alle vier
Scope-Intervalle summieren sich auf 1766,839284 s. Die erfolgreiche Abnahme und der Zusatzaufwand
sind getrennt erfasst. Die vier konkreten Scope-IDs, Beginn- und Ende-Zeitstempel stehen in §7.
**Quelle:**
[Slice-Plan](../../../../in-progress/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md) §7.
