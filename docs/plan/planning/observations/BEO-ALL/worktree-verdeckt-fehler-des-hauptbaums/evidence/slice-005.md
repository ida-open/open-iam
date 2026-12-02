**Vorgang:** slice-005
**Fund:** Im Worktree des Reviews war `.harness/state` eine Verknüpfung in den Hauptbaum; `make gates` dort schrieb
`gates-passed.head` des Hauptbaums auf den Stand des Worktrees, und `make build-fetch` legte Detekt und Konsist in den
gemeinsamen Cache (Review F-14). Der Stop-Hook des Hauptbaums sieht danach einen fremden Stand.
