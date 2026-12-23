import java.util.Map;
import java.util.Set;

/** Geschlossene tatsächliche Formen der Namens-, Domänen- und Datensatzwertrelation. */
final class ExpressionProofPolicy {
    private static final String BASE = "io/github/pt9912/openiam/";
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
            POLICY + "ModelRule", POLICY + "ModelEvaluation$WhenMappings",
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
                    "settle", "literalExpression", "literal", "scalarLiteral", "listLiteral", "literalValue", "known")),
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
                    "decideFromActive", "checkedActive", "attempt")),
            Map.entry(POLICY + "ModelRules", Set.of("<init>", "decide", "matches", "result", "inputs", "applies",
                    "matchesResource", "resourceValues")),
            Map.entry(POLICY + "ModelEvaluation", Set.of("<init>", "matches", "attributes", "missingSource", "evaluate",
                    "read", "readAttribute", "operation")),
            Map.entry(POLICY + "ExpressionValues", Set.of("<init>", "operationValue", "scalarOperation", "checkedValue",
                    "checked", "apply", "equal", "bool")),
            Map.entry(API + "PropertyDefinition", Set.of("<init>", "getAttributeId", "getDataType",
                    "getEnumValues", "getElementType", "getPseudonymization")),
            Map.entry(API + "SchemaSnapshot", Set.of("<init>", "getTypeId", "getPropertyDefinitions")),
            Map.entry(API + "Resource", Set.of("<init>", "getKind", "getRecordKind", "getRecordId", "getFields")),
            Map.entry(API + "PolicyRequest", Set.of("<init>", "getResource")),
            Map.entry(API + "ModelTestResult", Set.of("<init>", "getActual", "getExpected", "getPassed")),
            Map.entry(API + "ModelCheckReport", Set.of("<init>", "getTestResults")));

    private ExpressionProofPolicy() { }

    static boolean classShape(String owner) {
        return full(owner) || METHODS.containsKey(relative(owner)) || nestedMethod(owner);
    }

    static boolean body(JvmClassParser.Method member) {
        String owner = relative(member.owner());
        if (full(member.owner()) || nestedMethod(member.owner())) return true;
        Set<String> methods = METHODS.get(owner);
        if (methods == null) return false;
        if (!member.descriptor().startsWith("(")) return true;
        String name = member.name().replaceFirst("^access\\$", "");
        return named(name, methods);
    }

    private static boolean full(String owner) {
        String relative = relative(owner);
        return VALUE_FAMILIES.stream().anyMatch(family -> relative.equals(family) || relative.startsWith(family + "$"));
    }

    private static boolean nestedMethod(String owner) {
        String relative = relative(owner);
        int separator = relative.indexOf('$');
        if (separator < 0) return false;
        Set<String> methods = METHODS.get(relative.substring(0, separator));
        return methods != null && named(relative.substring(separator + 1), methods);
    }

    private static boolean named(String name, Set<String> methods) {
        return methods.stream().anyMatch(expected -> name.equals(expected) || name.startsWith(expected + "-") ||
                name.startsWith(expected + "$"));
    }

    private static String relative(String owner) {
        return owner.startsWith(BASE) ? owner.substring(BASE.length()) : owner;
    }
}
