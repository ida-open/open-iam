import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Der normativ geschlossene Fabrik- und Wirkungskreis, unabhängig von den normalisierten Körperformen. */
final class AuthorityRules {
    private static final String BASE = "io/github/pt9912/openiam/";
    private static final String API = "blf/api/";
    private static final String PROC = "blf/process/";
    private static final String CAT = "blf/catalog/";
    private static final String KERNEL = PROC + "ProcessKernel";
    private static final String ABORTS = PROC + "ProcessAborts";
    private static final String BOOKING = PROC + "ProcessClaimBooking";
    private static final String EVENTS = PROC + "ProcessEvents";
    private static final String WAITING = PROC + "ProcessWaitingEvents";
    private static final String ACTIVATION = PROC + "ProcessActivation";
    private static final String COMMAND = PROC + "ProcessCommandStep";
    private static final String CATALOG = CAT + "RulePackageCatalog";
    private static final String INSTANCES = PROC + "ProcessInstances";
    private static final String ORIGINAL = PROC + "OriginalState";
    private static final String RECORD = API + "RecordStore";
    private static final String PG = "blf/persistence/postgresql/";

    /** Nur diese konkreten autoritativen Wirkungsorte bearbeiten Instanz, Aktivierung und Ereignisvormerkung. */
    private static final List<Edge> RECORD_EDGES = List.of(
            edge(ACTIVATION, "activated", RECORD, "insert"),
            edge(ACTIVATION, "applyEffective", RECORD, "delete"), edge(ACTIVATION, "applyEffective", RECORD, "insert"),
            edge(ACTIVATION, "drained", RECORD, "update"),
            edge(PROC + "ProcessAwaiting", "record", RECORD, "insertIfAbsent"),
            edge(PROC + "ProcessAwaiting", "cleanup", RECORD, "delete"),
            edge(PROC + "ProcessDispatch", "claim", RECORD, "update"),
            edge(PROC + "ProcessDispatch", "complete", RECORD, "update"),
            edge(PROC + "ProcessDispatch", "restoreTenant", RECORD, "update"),
            edge(EVENTS, "insertInstance", RECORD, "insert"), edge(INSTANCES, "write", RECORD, "update"));

    private static final List<Edge> CONTEXT_EDGES = List.of(
            edge(CATALOG, "activate", API + "PackageLockAuthority", "exclusive"),
            edge(KERNEL, "lockPackage", API + "PackageLockAuthority", "shared"),
            edge(KERNEL, "eventAuthority", API + "PackageLockAuthority", "eventRights"),
            edge(API + "PackageLockAuthority", "exclusive", API + "PackageHold$Companion", "acquire"),
            edge(API + "PackageLockAuthority", "shared", API + "PackageHold$Companion", "acquire"),
            edge(API + "PackageLockAuthority", "eventRights", API + "EventRightsHold$Companion", "acquire"),
            edge(CATALOG, "checkActivation", API + "PublicationParticipation$Companion", "read"),
            edge(CATALOG, "checkActivation", CAT + "CatalogPublicationProof$Companion", "checked"),
            edge(CATALOG, "checkActivation", CAT + "CatalogPublicationProof", "publication"),
            edge(CAT + "CatalogPublicationProof", "publication", API + "RegularPublication$Companion", "checked"),
            edge(CATALOG, "publishRegular", CAT + "PackageStates", "publish"),
            edge(CATALOG, "activate", CAT + "PackageStates", "publishModel"),
            edge(CATALOG, "publishRegular", API + "ActivationParticipant", "activated"),
            edge("referenzanwendung/Basiskomposition$processActivation$1", "activated", KERNEL, "activated"),
            edge(KERNEL, "activated", ACTIVATION, "activated"),
            edge(KERNEL, "definitions", PROC + "LoadedProcessDefinition$Companion", "read"),
            edge(BOOKING, "claim", PROC + "ContinueProcess$Companion", "checked"),
            edge(ABORTS, "beforeEffect", PROC + "ContinueProcess$Companion", "checked"),
            edge(WAITING, "markOne", PROC + "ContinueProcess$Companion", "checked"),
            edge(KERNEL, "claimGroup", PROC + "AbortProcess$Companion", "checked"),
            edge(KERNEL, "finishExpiredLease", PROC + "AbortProcess$Companion", "checked"),
            edge(ABORTS, "finishMarked", PROC + "AbortProcess$Companion", "checked"),
            edge(ABORTS, "group", PROC + "AbortProcess$Companion", "checked"),
            edge(WAITING, "markWaiting", PROC + "AbortProcess$Companion", "checked"),
            edge(EVENTS, "create", PROC + "ProcessStart$NewStart$Companion", "matching"),
            edge(COMMAND, "insertFollowUp", PROC + "ProcessStart$FollowUp$Companion", "of"),
            edge(COMMAND, "executeHandler", API + "ProcessCommandHandler", "execute"),
            edge(COMMAND, "applyPrepared", API + "ProcessCandidateCommandHandler", "apply"),
            new Edge(BOOKING, "claim", INSTANCES, "write", 4), edge(BOOKING, "defer", INSTANCES, "write"),
            edge(KERNEL, "applyStep", INSTANCES, "write"), edge(KERNEL, "fail", INSTANCES, "write"),
            edge(KERNEL, "finishExpiredLease", INSTANCES, "write"), edge(KERNEL, "enqueueCancellation", INSTANCES, "write"),
            edge(ABORTS, "finishAbort", INSTANCES, "write"), edge(WAITING, "markOne", INSTANCES, "write"),
            edge(EVENTS, "create", EVENTS, "insertInstance"), edge(KERNEL + "$commands$3", "insert", EVENTS, "insertInstance"),
            edge(PG + "PostgresProcessActivationUpgrade", "install", PG + "PostgresProcessActivationUpgrade", "installFromModule"),
            edge(PG + "PostgresProcessActivationUpgrade", "installFromModule", PG + "CreateOnlyProcessSchema", "checked"),
            edge(PG + "PostgresProcessActivationUpgrade", "installFromModule", PG + "ProcessActivationInstallation", "install"),
            edge(PG + "ProcessActivationInstallation", "preflight", PG + "ProcessActivationInstallation$CheckedInstallation", "<init>"),
            edge(PG + "ProcessActivationInstallation", "install", PG + "ProcessActivationInstallation$CheckedInstallation", "execute"),
            edge(PG + "ProcessActivationInstallation$CheckedInstallation", "execute", PG + "CreateOnlyProcessSchema", "ddl"));

    /** Modulressourcen und Standträger haben eigene, geschlossene Erasure-Kanten. */
    private static final List<Edge> ERASURE_EDGES = List.of(
            edge(PG + "PostgresRecordStore", "<init>", PG + "RecordErasure$Companion", "of"),
            edge(PG + "PostgresRecordStore", "eraseTenant", PG + "RecordErasure", "erase"),
            edge(PG + "PostgresStandCauseStore", "eraseTenant", PG + "JdbcStandCauses", "eraseTenant"),
            edge(PG + "JdbcStandCauses", "eraseTenant", PG + "RecordErasure$Companion", "standCauses"),
            edge(PG + "JdbcStandCauses", "eraseTenant", PG + "RecordErasure", "erase"),
            edge(PG + "RecordErasure", "erase", PG + "TableErasure", "erase"));

    /** Einträge der Ereignisgrundlage entstehen aus den Kandidaten desselben Schritts und beim Lesen der Spalte. */
    private static final List<Edge> ORIGINAL_STATE_EDGES = List.of(
            edge(ORIGINAL + "Recording$Prepared", "committed", ORIGINAL + "Entry", "<init>"),
            edge(PROC + "ProcessEvidenceJson", "decodeEntry", ORIGINAL + "Entry", "<init>"),
            edge(ORIGINAL + "Entry", "<init>", ORIGINAL + "Entry", "<init>"),
            edge(ORIGINAL + "Entry", "copy", ORIGINAL + "Entry", "<init>"),
            edge(ORIGINAL + "Entry", "copy", ORIGINAL + "Entry", "copy"),
            edge(PROC + "ProcessStandwahl", "recording", ORIGINAL + "Recording", "<init>"),
            edge(COMMAND, "candidate", ORIGINAL + "Recording", "prepare"),
            edge(ORIGINAL + "Recording", "prepare", ORIGINAL + "Recording$Prepared", "<init>"),
            edge(COMMAND, "candidate", ORIGINAL + "Recording$Prepared", "committed"));

    private static final Set<String> PRIVATE_VALUES = Set.of(
            API + "RegularPublication", API + "PublicationParticipation", API + "PackageHold", API + "EventRightsHold",
            CAT + "CatalogPublicationProof", PROC + "LoadedProcessDefinition", PROC + "ContinueProcess", PROC + "AbortProcess",
            PROC + "ProcessStart$NewStart", PROC + "ProcessStart$FollowUp",
            "blf/persistence/postgresql/CreateOnlyProcessSchema");
    private static final Set<String> RECORD_WRITES = Set.of("insertIfAbsent", "insert", "update", "delete", "eraseTenant");
    private final List<Edge> recordEdges;
    private final List<Edge> contextEdges;
    private final Set<String> privateValues;
    private final Map<Edge, Integer> seen = new HashMap<>();
    private final List<String> findings = new ArrayList<>();

    AuthorityRules() { this(RECORD_EDGES, contextsWithErasure(), PRIVATE_VALUES); }

    private static List<Edge> contextsWithErasure() {
        List<Edge> result = new ArrayList<>(CONTEXT_EDGES);
        result.addAll(ERASURE_EDGES);
        result.addAll(ORIGINAL_STATE_EDGES);
        return result;
    }

    AuthorityRules(List<Edge> contexts, Set<String> values) { this(List.of(), contexts, values); }

    private AuthorityRules(List<Edge> records, List<Edge> contexts, Set<String> values) {
        recordEdges = List.copyOf(records);
        contextEdges = List.copyOf(contexts);
        privateValues = Set.copyOf(values);
    }

    record Edge(String source, String method, String target, String operation, int count) { }
    private record Symbol(String owner, String name, boolean method) {
        static Symbol read(String reference) {
            int dot = reference.indexOf('.');
            if (dot < 0) return new Symbol("", "", false);
            String owner = relative(reference.substring(0, dot));
            String[] member = reference.substring(dot + 1).split(":", 2);
            if (member.length != 2) return new Symbol("", "", false);
            String name = member[0].replace("\"", "");
            return new Symbol(owner, name, member[1].startsWith("("));
        }
    }

    private static Edge edge(String source, String method, String target, String operation) {
        return new Edge(source, method, target, operation, 1);
    }

    void call(String module, JvmClassParser.Method caller, String reference) {
        Symbol target = Symbol.read(reference);
        if (!target.method) return;
        String owner = relative(caller.owner());
        if (target.name.equals("<init>") && privateValues.contains(target.owner)
                && !owner.equals(target.owner) && !owner.equals(target.owner + "$Companion")) {
            findings.add("KONSTRUKTOR " + caller.identity() + " -> " + reference);
        }
        List<Edge> rules = applicable(module, target);
        if (!rules.isEmpty()) observe(rules, owner, caller, reference);
        else if (module.equals("blf-process") && target.owner.equals(RECORD)
                && RECORD_WRITES.stream().anyMatch(name -> named(target.name, name))) {
            findings.add("WIRKUNGSORT " + caller.identity() + " -> " + reference);
        }
    }

    private List<Edge> applicable(String module, Symbol target) {
        List<Edge> candidates = target.owner.equals(RECORD) && module.equals("blf-process")  ? recordEdges : contextEdges;
        return candidates.stream().filter(rule -> rule.target.equals(target.owner) && named(target.name, rule.operation)).toList();
    }

    private void observe(List<Edge> rules, String owner, JvmClassParser.Method caller, String reference) {
        List<Edge> matched = rules.stream().filter(rule -> rule.source.equals(owner) && named(caller.name(), rule.method)).toList();
        if (matched.size() != 1) findings.add("WIRKUNGSORT " + caller.identity() + " -> " + reference);
        else seen.merge(matched.getFirst(), 1, Integer::sum);
    }

    void handle(String module, String owner, String reference) {
        Symbol target = Symbol.read(reference);
        if (!target.method) return;
        if (!applicable(module, target).isEmpty() || (target.name.equals("<init>") && privateValues.contains(target.owner))
                || (module.equals("blf-process") && target.owner.equals(RECORD) && RECORD_WRITES.stream().anyMatch(name -> named(target.name, name)))) {
            findings.add("METHODENHANDLE " + owner + " -> " + reference);
        }
    }

    void type(JvmClassParser.ClassShape type) {
        String owner = relative(type.owner());
        if (owner.equals(ACTIVATION)) checkActivationFields(type);
        if (!privateValues.contains(owner)) return;
        if (type.declaration().lines().filter(line -> line.startsWith("flags:")).noneMatch(line -> line.contains("ACC_FINAL"))) findings.add("TYPFORM " + owner);
        for (JvmClassParser.Method member : type.members()) {
            if (member.name().equals("<init>") && !member.shape().lines().findFirst().orElseThrow().contains("ACC_SYNTHETIC") && !member.shape().lines().findFirst().orElseThrow().contains("ACC_PRIVATE")) {
                findings.add("KONSTRUKTORFORM " + member.identity());
            }
            if (!member.descriptor().startsWith("(") && !member.shape().lines().findFirst().orElseThrow().contains("ACC_FINAL")) {
                findings.add("MUTABLER WERT " + member.identity());
            }
            if (named(member.name(), "copy")) findings.add("ROHKOPIE " + member.identity());
        }
    }

    private void checkActivationFields(JvmClassParser.ClassShape type) {
        Set<String> allowed = Set.of("records", "catalog", "groupSize", "Companion", "ABORT", "EFFECTIVE", "PENDING_INDEX");
        for (JvmClassParser.Method member : type.members()) {
            if (!member.descriptor().startsWith("(") && (!allowed.contains(member.name()) || !member.shape().lines().findFirst().orElseThrow().contains("ACC_FINAL"))) {
                findings.add("ZUSTANDSQUELLE " + member.identity());
            }
        }
    }

    List<String> finish() {
        List<Edge> all = new ArrayList<>(recordEdges);
        all.addAll(contextEdges);
        for (Edge rule : all) {
            int count = seen.getOrDefault(rule, 0);
            if (count != rule.count) findings.add("ANZAHL " + rule + ": " + count);
        }
        return findings.stream().sorted().toList();
    }

    private static boolean named(String name, String expected) {
        return name.equals(expected) || name.startsWith(expected + "$") || name.startsWith(expected + "-");
    }
    private static String relative(String owner) { return owner.startsWith(BASE) ? owner.substring(BASE.length()) : owner; }
}
