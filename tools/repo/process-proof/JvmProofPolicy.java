import java.util.Set;

/** Die geschlossenen tatsächlichen Erzeuger-/Verbraucherfamilien der autoritativen Übergänge. */
final class JvmProofPolicy {
    private static final String BASE = "io/github/pt9912/openiam/";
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
            "applyWithRights", "applyStep", "decided", "retrying", "held", "readLeasedDefinition", "fail", "failurePlan", "finishExpiredLease", "lockPackage", "enqueueCancellation", "definition", "definitions");
    private static final Set<String> CATALOG = Set.of("<init>", "activate", "checkActivation", "publishRegular", "activatedSequence", "transaction", "attempts");
    private static final Set<String> COMMAND = Set.of("execute", "executeHandler", "applyPrepared", "candidate", "undetermined", "proven", "pathChange", "insertFollowUp", "prepare", "lockInstance");
    private static final Set<String> RECORD_WRITES = Set.of("insert", "insertIfAbsent", "update", "delete", "eraseTenant");

    private JvmProofPolicy() { }

    static boolean closed(String owner) { return CLOSED.contains(outer(relative(owner))); }

    static boolean body(JvmClassParser.Method method) {
        String owner = relative(method.owner());
        if (closed(method.owner())) return true;
        if (outer(owner).equals("blf/process/FailurePlan") || outer(owner).equals("blf/process/ProcessClaimBooking")) return true;
        if (owner.startsWith("blf/process/ProcessKernel$commands$") || owner.startsWith("blf/process/ProcessKernel$events$")) return true;
        if (outer(owner).equals("blf/process/ProcessKernel")) return named(method.name(), KERNEL);
        if (outer(owner).equals("blf/catalog/RulePackageCatalog")) return named(method.name(), CATALOG);
        if (outer(owner).equals("blf/catalog/RegularPackageStands")) {
            return named(method.name(), Set.of("activeForPublication", "activeRegularPackage", "abortWitnesses", "readHistorical", "activatedSequence",
                    "metadataKey", "loadRegular", "standReceipt", "standContent", "otherDigestActivated", "lifecycleOf"));
        }
        if (owner.equals("blf/catalog/RulePackageCatalogKt")) return named(method.name(), Set.of("activationCauses"));
        if (outer(owner).equals("blf/model/RulePackageReader")) return named(method.name(), Set.of("read", "content"));
        if (outer(owner).equals("blf/catalog/PackageContentReader")) return named(method.name(), Set.of("regular", "historical", "canonical", "loaded"));
        if (outer(owner).equals("blf/process/ProcessCommandStep")) return named(method.name(), COMMAND);
        if (owner.equals("blf/process/ProcessCommandStepKt")) return named(method.name(), Set.of("reason", "based", "resultsWith"));
        if (outer(owner).equals("blf/process/ProcessClaimPlanner")) return named(method.name(), Set.of("plan"));
        if (outer(owner).equals("blf/process/ProcessWaitingSteps") || outer(owner).equals("blf/process/Wegwechsel")) return true;
        if (outer(owner).equals("blf/engine/BrokerMessageIntake")) return named(method.name(), Set.of("verify", "receiveAdmitted", "kernel"));
        if (outer(owner).equals("blf/engine/OutboxEventWriter")) return true;
        if (outer(owner).equals("blf/persistence/postgresql/PostgresRecordStore")) {
            return named(method.name(), Set.of("<init>", "eraseTenant", "sqlFor")) || method.name().startsWith("_init_$");
        }
        if (owner.equals("blf/persistence/postgresql/JdbcStandCauses")) {
            return named(method.name(), Set.of("<init>", "eraseTenant"));
        }
        if (owner.equals("blf/persistence/postgresql/PostgresStandCauseStore")) {
            return named(method.name(), Set.of("eraseTenant"));
        }
        if (outer(owner).equals("blf/persistence/postgresql/PostgresSchema")) {
            return named(method.name(), Set.of("recordModuleTables", "moduleTables", "read"));
        }
        if (owner.equals("referenzanwendung/Basiskomposition")) {
            return named(method.name(), Set.of("<init>", "resources", "getRecordStores"));
        }
        if (owner.equals("referenzanwendung/ReferenceModuleRegistryKt")) {
            return named(method.name(), Set.of("referenceModuleStores"));
        }
        if (owner.equals("referenzanwendung/Referenzschema")) {
            return named(method.name(), Set.of("<clinit>", "getModule"));
        }
        return owner.startsWith("referenzanwendung/Basiskomposition$")
                && (owner.contains("$catalog$") || owner.contains("$processBrokerHandler$"));
    }

    static boolean observedCall(String module, String target) {
        int separator = target.indexOf('.');
        if (separator <= 0) return false;
        String owner = target.substring(0, separator);
        String name = target.substring(separator + 1).split(":", 2)[0];
        String relative = relative(owner);
        if (closed(owner) || relative.equals("blf/api/ActivationParticipant") || relative.equals("blf/api/ProcessStarter") ||
                relative.equals("blf/api/WaitingProcesses")) return true;
        if (relative.equals("blf/persistence/postgresql/JdbcStandCauses") && named(name, Set.of("eraseTenant"))) return true;
        if (module.equals("blf-process")) {
            if (relative.equals("blf/api/RecordStore") && named(name, RECORD_WRITES)) return true;
            if (relative.equals("blf/api/ProcessCommandHandler") && named(name, Set.of("execute"))) return true;
            if (relative.equals("blf/api/ProcessCandidateCommandHandler") && named(name, Set.of("apply"))) return true;
        }
        return false;
    }

    private static boolean named(String name, Set<String> names) {
        return names.stream().anyMatch(expected -> name.equals(expected) || name.startsWith(expected + "-") ||
                name.startsWith(expected + "$"));
    }
    static boolean authorityField(JvmClassParser.Method member) {
        return !member.descriptor().startsWith("(") && CLOSED.stream().anyMatch(name -> member.descriptor().contains(BASE + name));
    }

    private static String outer(String name) { int i = name.indexOf('$'); return i < 0 ? name : name.substring(0, i); }
    private static String relative(String owner) { return owner.startsWith(BASE) ? owner.substring(BASE.length()) : owner; }
}
