# Open IAM

**English** | [Deutsch](README.de.md)

Open IAM is an open-source IAM/IGA framework in development, extensible in business and technical terms, for modelling,
running and integrating company-specific business logic on top of a generic business logic framework. It is a library
framework for Kotlin and Java applications: you embed it into your own application; no separate IAM server is required.
It is therefore not only a library for software vendors but also a foundation for individually designed enterprise IAM
systems.

> **Status: in development. The first release is pending.** The port contracts and their signature baseline are in
> place. The repository includes a PostgreSQL persistence adapter and an executable reference application with a
> Keycloak provisioning scenario. Requirements, specifications and guides are written in German.

## What sets it apart

- **Business extensibility:** company-specific business logic can be modelled.
- **Declarative business logic model:** rules stay controlled and traceable.
- **Embeddability:** it integrates into existing applications.
- **Infrastructure independence:** the operating and deployment architecture stays flexible.
- **MIT licence:** you are free to use and develop it further.

It can be extended on three levels:

- **Business structure:** your own business objects, attributes and relations, declared as typed code.
- **Business behaviour:** your own rules, calculations and processes, declared rather than programmed.
- **Technical infrastructure:** your own adapters, connectors and integrations.

## What it is meant to do

- **Identities:** lifecycle with joining, suspension and leaving, import from authoritative sources, non-human
  identities, organisational structure with managers
- **Authorization:** its own authorization model with permission queries
- **Governance:** role and entitlement catalogue, access requests with approval, segregation of duties, time-bound
  assignments, recertification, entitlement reports
- **Provisioning:** Keycloak, SCIM 2.0, LDAP, Active Directory, PostgreSQL, AWS IAM, AWS IAM Identity Center,
  Google Workspace / Cloud Identity, Azure RBAC, Kubernetes RBAC, HashiCorp Vault
- **Operations:** multi-tenancy, business audit trail, pseudonymisation of configured attributes

Not included: sign-in, multi-factor authentication and single sign-on (provided by an external identity provider,
connected through OIDC), and a user interface. Scope and limits are defined in the
[requirements specification](spec/lastenheft.md).

## Structure

There are two library families:

- **BLF (`blf-*`):** a generic Kotlin/JVM core, independent of business domain and application framework, for the
  object and rule model, calculation, processes, catalogue and security context. An access decision and a provisioning
  library that work without the IAM libraries are planned as well.
- **Open IAM (`open-iam-*`):** the IAM/IGA libraries built on the ports of the BLF. The dependency points from Open IAM
  to the BLF only, never back.

Principles:

- **Types in code, business logic declarative.** Object types, fields and relations are declared as typed code; a new
  field is a code change and a new release. What is declarative is the customer's business logic: rules, calculated
  values, processes and the authorization model. Customer-submitted scripts, SQL fragments or plugins are never
  executed.
- **Your application forms the composition.** The framework ships building blocks, not a ready-made composition. It runs
  in a single JVM process without a message broker, workflow server, Kubernetes, Spring or Micronaut, and equally in a
  distributed setup with them. The core is usable without a network.
- **Ports and adapters.** Adapters are to be shipped for PostgreSQL, OIDC, OpenTelemetry, Kafka, NATS and Temporal, plus
  integrations for Spring Boot and Micronaut. None of them is mandatory; your own adapters are ordinary code. Some ports
  need an implementation in every application, for example persistence, policy and audit keys.
- **Use only what you need.** One BOM per family keeps versions consistent.

The module layout is defined in the [technical specification](spec/specification.md), the structure is shown in the
[architecture view](spec/architecture.md). The build uses JDK 21 and 25. The default compilation target is JDK 21.
Module-specific targets are listed in the [JDK configuration](gradle/jvm-targets.properties).

## Project status

- The requirements specification is a draft and has not been accepted.
- The [ADR index](docs/plan/adr/README.md) lists the status of each architecture decision.
- The [ports milestone](docs/plan/planning/done/wave-002-ports-results.md) established the port signature baseline and
  contract tests.
- Testing has three levels: unit tests without a test environment, integration tests against PostgreSQL and Keycloak,
  and end-to-end runs of the reference application.
- `make gates` checks documentation, tools, modules, port contracts, port signatures, architecture and design rules,
  test coverage per module, removed or moved test cases and the stamps of the test units. The release API
  compatibility gate is planned for the first release.
- The order of work is described in the [roadmap](docs/plan/planning/in-progress/roadmap.md).

## Guides

They are written in German, describe the **intended** behaviour and make no rules of their own; the technical
specification is authoritative.

- Task index: [Ich will …](docs/user/README.md) (I want to …)
- Getting started: [composition, initialisation and integrations](docs/user/komposition.md),
  [setting up authorization](docs/user/autorisierung-einrichten.md),
  [managing tenants](docs/user/mandanten-verwalten.md)
- Business operations: [managing access](docs/user/zugriffe-verwalten.md),
  [managing identities](docs/user/identitaeten-verwalten.md),
  [targets and sources](docs/user/ziele-und-quellen.md),
  [rule packages](docs/user/regelpakete.md), [pseudonymisation](docs/user/pseudonymisierung.md)
- Operations: [operator inputs, archive and restore](docs/user/betrieb-restore.md),
  [audit and signing keys](docs/user/betrieb-audit.md),
  [message brokers](docs/user/betrieb-messaging.md),
  [limiting rights in target systems](docs/user/betrieb-rechte-im-ziel.md),
  [TLS connections](docs/user/betrieb-transportabsicherung.md)
- Extending: [writing your own adapter](docs/user/eigenen-adapter-schreiben.md)
  and [protecting module writes](docs/user/eigenen-adapter-schreiben.md#einen-driven-adapter-schreiben)

Examples from the reference application (not requirements):
[Kubernetes and Helm](docs/referenzanwendung/kubernetes-helm.md),
[migration step tools](docs/referenzanwendung/schema-werkzeuge.md),
[identity provider and Active Directory](docs/referenzanwendung/identity-provider-und-active-directory.md)

## Contributing

You need `bash`, `git`, GNU `make`, `curl` and Docker with Compose.

**Document checks only:**

```bash
make dcheck-fetch   # fetches the documentation checker, needs network once
make docs-check
```

**Full setup,** needed for `make gates`:

> **Warning:** `.viper.sh` is meant for a machine dedicated to this project. It runs on Linux x86_64 only, downloads
> several hundred megabytes, and links `java`, `javac`, `jar`, `javadoc`, `mvn`, `shellcheck` and `bats` into
> `~/.local/bin`. Those versions then apply to **every project** on the machine.

```bash
./.viper.sh         # pinned tools, build dependencies, documentation checker and Git hooks
make gates          # runs without network
```

Run `make e2e-embedded` to exercise the reference application against PostgreSQL, and `make keycloak-e2e-embedded` to
exercise identity creation, rule evaluation, role assignment, provisioning and revocation against PostgreSQL and
Keycloak. The first run may download the pinned container images.

How the build is set up and tested: [`docs/developer/bauen-und-testen.md`](docs/developer/bauen-und-testen.md)
(German).

Every commit message names an identifier; the `commit-msg` hook checks this (`make hooks-install`). Rules and working
practice are in [`AGENTS.md`](AGENTS.md) and [`harness/README.md`](harness/README.md) (German); `make help` lists all
targets.

## License

[MIT](LICENSE)
