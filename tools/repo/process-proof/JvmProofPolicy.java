import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Die geschlossenen tatsächlichen Erzeuger-/Verbraucherfamilien der autoritativen Übergänge. */
final class JvmProofPolicy {
    private static final Set<String> CLOSED = Set.of(
            "blf/api/PackageHold", "blf/api/PackageLockAuthority", "blf/api/EventRightsHold", "blf/api/RegularPublication",
            "blf/api/PublicationParticipation", "blf/model/ProcessStateFacts", "blf/process/ProcessAuthority", "blf/process/ContinueProcess",
            "blf/process/LoadedProcessDefinition", "blf/process/AbortProcess", "blf/process/ProcessStart",
            "blf/process/InstanceTransition", "blf/process/WaitChange", "blf/process/PathProgress", "blf/process/DispatchMaintenance",
            "blf/process/ProcessExecutionAuthorityKt", "blf/process/ProcessActivation", "blf/process/ProcessAborts", "blf/process/ProcessEvents", "blf/process/ProcessWaitingEvents", "blf/process/ProcessInstances",
            "blf/process/ProcessAwaiting", "blf/process/ProcessDispatch",
            "blf/process/OriginalStateRecording",
            "blf/catalog/CatalogPublicationProof", "blf/catalog/PackageStates",
            "blf/persistence/postgresql/PostgresProcessActivationUpgrade", "blf/persistence/postgresql/ProcessActivationInstallation",
            "blf/persistence/postgresql/CreateOnlyProcessSchema", "blf/persistence/postgresql/RecordErasure",
            "blf/persistence/postgresql/JdbcTableErasure", "blf/persistence/postgresql/TableErasure");
    private static final Set<String> KERNEL = Set.of("<init>", "activated", "start", "process", "receive", "eventAuthority", "claimDue", "claimGroup", "claimPlan", "advance", "advanceClaim",
            "applyWithRights", "applyStep", "decided", "retrying", "held", "readLeasedDefinition", "fail", "failurePlan", "finishExpiredLease", "verifyBudget", "lockPackage", "enqueueCancellation", "definition", "definitions");
    private static final Set<String> CATALOG = Set.of("<init>", "activate", "checkActivation", "publishRegular", "activatedSequence", "transaction", "attempts");
    private static final Set<String> COMMAND = Set.of("execute", "executeHandler", "applyPrepared", "candidate",
            "initialAttempt", "revoke", "undetermined", "proven", "pathChange", "insertFollowUp", "prepare", "lockInstance",
            "ownFallback", "omittedAfterRejection", "resume", "advantage", "excluded", "afterFailure", "evaluateRule",
            "revoked", "selectedRule", "select");
    private static final Set<String> RECORD_WRITES = Set.of("insert", "insertIfAbsent", "update", "delete", "eraseTenant");

    private static final List<SelectionEntry> SELECTED = List.of(
            outer("blf/process/FailurePlan"), outer("blf/process/ProcessClaimBooking"),
            SelectionEntry.part("blf/process/ProcessKernel$commands$", ""),
            SelectionEntry.part("blf/process/ProcessKernel$events$", ""),
            outer("blf/process/ProcessKernel", KERNEL),
            exact("blf/process/ProcessEntry", "step"),
            outer("blf/catalog/RulePackageCatalog", CATALOG),
            outer("blf/catalog/RegularPackageStands", Set.of("activeForPublication", "activeRegularPackage",
                    "abortWitnesses", "prove", "loadedWitness", "readHistorical", "activatedSequence", "metadataKey",
                    "loadRegular", "standReceipt", "standContent", "otherDigestActivated", "lifecycleOf")),
            exact("blf/catalog/RulePackageCatalogKt", "activationCauses"),
            outer("blf/model/RulePackageReader", Set.of("read", "content")),
            outer("blf/catalog/PackageContentReader", Set.of("regular", "historical", "canonical", "loaded")),
            outer("blf/process/ProcessCommandStep", COMMAND),
            outer("blf/process/ProcessRejection"), outer("blf/process/ProcessRejectionKt"),
            outer("blf/process/ProcessStandwahl", Set.of("choose", "chooseCommand", "resolved", "failedEvaluation",
                    "decide", "ruleFallback", "chooseOpen", "candidate", "checkedPositions")),
            outer("blf/process/ProcessPathWrite", Set.of("expected")),
            outer("blf/process/ProcessPathWriteKt", Set.of("preview", "recordedPath")),
            outer("blf/process/ProcessVersionHistory", Set.of("foreignChanges", "foreignAt")),
            exact("blf/process/ProcessCommandStepKt", "reason", "based", "resultsWith"),
            outer("blf/process/ProcessClaimPlanner", Set.of("plan", "verify")),
            exact("blf/process/ProcessClaimPlan", "needsVerification"), outer("blf/process/ProcessClaimGroup"),
            outer("blf/process/ProcessWaitingSteps"), outer("blf/process/Wegwechsel"),
            outer("blf/engine/BrokerMessageIntake", Set.of("verify", "receiveAdmitted", "kernel")),
            outer("blf/engine/OutboxEventWriter"),
            outer("blf/persistence/postgresql/PostgresRecordStore", Set.of("<init>", "eraseTenant", "sqlFor", "_init_")),
            exact("blf/persistence/postgresql/JdbcStandCauses", "<init>", "eraseTenant"),
            exact("blf/persistence/postgresql/PostgresStandCauseStore", "eraseTenant"),
            outer("blf/persistence/postgresql/PostgresSchema", Set.of("recordModuleTables", "moduleTables", "read")),
            exact("referenzanwendung/Basiskomposition", "<init>", "resources", "getRecordStores", "objekte",
                    "pseudonymformen"),
            exact("referenzanwendung/Basiskomposition$Zugriff", "<init>"),
            exact("referenzanwendung/WorkAndRestoreSettings", "validate"),
            exact("referenzanwendung/ReferenceModuleRegistryKt", "referenceModuleStores"),
            exact("referenzanwendung/Referenzschema", "<clinit>", "getModule"),
            exact("referenzanwendung/komposition/Datenhaltung", "<init>"),
            exact("referenzanwendung/komposition/Regelkatalog", "<init>"),
            exact("referenzanwendung/komposition/Objektspeicher", "<init>"),
            exact("referenzanwendung/komposition/Objekteinstellungen", "<init>"),
            exact("referenzanwendung/komposition/Objektbeitraege", "<init>"),
            exact("referenzanwendung/komposition/Mutationsbeitraege", "<init>"),
            exact("referenzanwendung/komposition/Pseudonymformen", "<init>"),
            exact("referenzanwendung/komposition/Regelstufe", "<init>"),
            exact("referenzanwendung/komposition/Objekte", "<init>", "stands"),
            SelectionEntry.part("referenzanwendung/komposition/Regelkatalog$", "$catalog$"),
            SelectionEntry.part("referenzanwendung/Basiskomposition$", "$processActivation$"),
            SelectionEntry.part("referenzanwendung/Basiskomposition$", "$processBrokerHandler$"));
    private static final List<SelectionEntry> ENTRIES =
            Stream.concat(CLOSED.stream().map(JvmProofPolicy::outer), SELECTED.stream()).toList();

    /** Beobachtete Aufrufe; ein leeres Modul gilt für jedes. */
    private record Observed(String module, SelectionEntry target) { }

    private static final List<Observed> OBSERVED = List.of(
            observed("", "blf/api/ActivationParticipant", Set.of()),
            observed("", "blf/api/ProcessStarter", Set.of()),
            observed("", "blf/api/WaitingProcesses", Set.of()),
            observed("", "blf/persistence/postgresql/JdbcStandCauses", Set.of("eraseTenant")),
            observed("blf-process", "blf/api/RecordStore", RECORD_WRITES),
            observed("blf-process", "blf/api/ProcessCommandHandler", Set.of("execute")),
            observed("blf-process", "blf/api/ProcessCandidateCommandHandler", Set.of("apply")));

    private JvmProofPolicy() { }

    static boolean closed(String owner) { return CLOSED.contains(SelectionEntry.outer(SelectionEntry.relative(owner))); }

    static List<SelectionEntry> entries() { return ENTRIES; }

    static List<SelectionEntry> calls() { return OBSERVED.stream().map(Observed::target).toList(); }

    static boolean body(JvmClassParser.Method method) { return ENTRIES.stream().anyMatch(entry -> entry.body(method)); }

    static boolean observedCall(String module, String target) {
        int separator = target.indexOf('.');
        if (separator <= 0) return false;
        String owner = target.substring(0, separator);
        String name = target.substring(separator + 1).split(":", 2)[0];
        return closed(owner) || OBSERVED.stream().anyMatch(observed ->
                (observed.module().isEmpty() || observed.module().equals(module)) && observed.target().call(owner, name));
    }

    static boolean authorityField(JvmClassParser.Method member) {
        return !member.descriptor().startsWith("(") && CLOSED.stream().anyMatch(name -> member.descriptor().contains(SelectionEntry.BASE + name));
    }

    private static SelectionEntry outer(String owner) { return SelectionEntry.whole(SelectionEntry.Scope.OUTER, owner); }

    private static SelectionEntry outer(String owner, Set<String> names) {
        return SelectionEntry.named(SelectionEntry.Scope.OUTER, owner, names);
    }

    private static SelectionEntry exact(String owner, String... names) {
        return SelectionEntry.named(SelectionEntry.Scope.EXACT, owner, Set.of(names));
    }

    private static Observed observed(String module, String owner, Set<String> names) {
        return new Observed(module, SelectionEntry.named(SelectionEntry.Scope.CALL, owner, names));
    }
}
