import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/** Geschlossene tatsächliche Formen der Namens-, Domänen- und Datensatzwertrelation. */
final class ExpressionProofPolicy {
    private static final String MODEL = "blf/model/";
    private static final String RULES = "blf/rules/";
    private static final String POLICY = "blf/policy/";
    private static final String API = "blf/api/";

    private static final Set<String> VALUE_FAMILIES = Set.of(
            MODEL + "RulePackageReader$ExpressionSink", MODEL + "RulePackageReader$ExpressionPart",
            MODEL + "RulePackageReader$ReportedExpression", MODEL + "EnumExpressionType", MODEL + "Expr$Attr",
            MODEL + "Effect$SetCalculated", MODEL + "Effect$Reject", MODEL + "ManagedTypeIds",
            RULES + "CheckedPackage", RULES + "RuleChecker$ValueType", RULES + "AttributeRef", API + "AttributeRead",
            POLICY + "RecordFields", POLICY + "ExpressionSources",
            POLICY + "ExpressionType", POLICY + "ModelField", POLICY + "ModelViolations", POLICY + "Held",
            POLICY + "ModelPackageReader$RuleResource", POLICY + "ModelCaseRecords", POLICY + "CaseRecord",
            POLICY + "ModelCaseReader$CaseState", POLICY + "ModelCaseReader$Entries",
            POLICY + "ModelCaseReader$RecordRef",
            POLICY + "ModelCaseReader$RequestResource", POLICY + "ModelCaseReader$AskedRequest", POLICY + "ModelCase",
            POLICY + "ModelRule", POLICY + "ModelEvaluation$WhenMappings", API + "Resource$WhenMappings",
            POLICY + "ModelInputs", POLICY + "ModelValues",
            MODEL + "ExpressionValue$Portable", API + "TypedValue$Text", API + "TypedValue$Bool");

    /** Die übrigen Klassen tragen die ausgewählten vollständigen Methodenfamilien samt Kotlin-Brücken. */
    private static final Map<String, Set<String>> METHODS = Map.ofEntries(
            Map.entry(MODEL + "CollectionExpressionsKt", Set.of("expressionValue")),
            Map.entry(MODEL + "ReadPackage", Set.of("<init>", "getContent")),
            Map.entry(MODEL + "RulePackage", Set.of("<init>", "getRules", "getSchemaRefs",
                    "getPackageId", "getProcesses")),
            Map.entry(MODEL + "Rule", Set.of("<init>", "getEffect", "getTypeId", "getRuleId", "getCondition")),
            Map.entry(MODEL + "ProcessDefinition", Set.of("<init>", "getSteps", "getTrigger")),
            Map.entry(MODEL + "Step$ApplyCommand", Set.of("<init>", "getFields", "getCommandType")),
            Map.entry(MODEL + "RulePackageReader", Set.of("<clinit>", "read", "content", "rule", "setCalculatedRule",
                    "readPolicyExpression", "readPolicyExpressionParts", "expr", "attributeExpression", "attributeName",
                    "matches", "relationPath", "str", "strValue", "partsBelow", "arguments", "knownFields", "check",
                    "decideRule", "rejectRule", "condition", "boundedRelationExpression",
                    "process", "step", "commandStep", "properties", "obj", "arr",
                    "settle", "literalExpression", "literal", "scalarLiteral", "listLiteral", "literalValue")),
            Map.entry(MODEL + "RulePackageKt", Set.of("known")),
            Map.entry(RULES + "RuleChecker", Set.of("check", "checkTyped", "assignable",
                    "propertyType", "resultType", "typeOf", "validateProtectedArguments", "reject",
                    "validationCondition", "attrType", "attributeValueType")),
            Map.entry(POLICY + "ModelPackageReader", Set.of("<init>", "read", "cases", "rule",
                    "ruleResource", "condition")),
            Map.entry(POLICY + "ModelPackageReaderKt", Set.of("recordKind", "property", "malformed")),
            Map.entry(POLICY + "ModelExpressionTypes", Set.of("<init>", "<clinit>", "type", "literalType", "sourceType",
                    "attributeType", "callType", "branchType", "protectedOutside", "predicateArguments",
                    "contains", "comparable", "collectionType")),
            Map.entry(POLICY + "ModelCaseReader", Set.of("<init>", "read", "request", "state", "entries", "resource",
                    "recordReference", "kindAndType")),
            Map.entry(POLICY + "ModelCaseReaderKt", Set.of("caseUuid")),
            Map.entry(POLICY + "TenantModelPolicy", Set.of("<init>", "checkCandidate", "evaluate", "check", "decide",
                    "decideForAuthorization", "checkScope", "decideFromActive", "checkedActive", "attempt")),
            Map.entry(POLICY + "ModelRules", Set.of("<init>", "decide", "matches", "result", "inputs", "applies",
                    "matchesResource", "resourceValues")),
            Map.entry(POLICY + "ModelEvaluation", Set.of("<init>", "matches", "attributes", "missingSource", "evaluate",
                    "read", "readAttribute", "operation")),
            Map.entry(POLICY + "ExpressionValues", Set.of("<init>", "operationValue", "scalarOperation", "checkedValue",
                    "checked", "apply", "equal", "bool")),
            Map.entry(API + "PropertyDefinition", Set.of("<init>", "getAttributeId", "getDataType",
                    "getEnumValues", "getElementType", "getPseudonymization")),
            Map.entry(API + "SchemaSnapshot", Set.of("<init>", "getTypeId", "getPropertyDefinitions")),
            Map.entry(API + "Resource", Set.of("<init>", "<clinit>", "getKind", "getRecordKind", "getRecordId",
                    "getFields")),
            Map.entry(API + "PolicyRequest", Set.of("<init>", "getResource")),
            Map.entry(API + "ModelTestResult", Set.of("<init>", "getActual", "getExpected", "getPassed")),
            Map.entry(API + "ModelCheckReport", Set.of("<init>", "getTestResults")));

    private static final List<SelectionEntry> ENTRIES = Stream.concat(
            VALUE_FAMILIES.stream().map(family -> SelectionEntry.whole(SelectionEntry.Scope.FAMILY, family)),
            METHODS.entrySet().stream().map(type ->
                    SelectionEntry.named(SelectionEntry.Scope.RELATION, type.getKey(), type.getValue()))).toList();

    private ExpressionProofPolicy() { }

    static List<SelectionEntry> entries() { return ENTRIES; }

    static boolean classShape(String owner) { return ENTRIES.stream().anyMatch(entry -> entry.type(owner)); }

    static boolean body(JvmClassParser.Method member) { return ENTRIES.stream().anyMatch(entry -> entry.body(member)); }
}
