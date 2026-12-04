**Vorgang:** slice-203
**Fund:** In einem Wegwerf-Arbeitsbaum, in dem zwei `make test` überlappten, lief `open-iam-testing`
(`ContractGateTest`, `ViolationTests` zu `sod-exception`) einmal rot; in keinem späteren Lauf, auch nicht in den vier
nicht überlappenden der Verifikation. Die Fälle sind deterministisch, die geteilten `build/`-Verzeichnisse sind die
plausible Ursache, belegt ist sie nicht (Plan §6).
