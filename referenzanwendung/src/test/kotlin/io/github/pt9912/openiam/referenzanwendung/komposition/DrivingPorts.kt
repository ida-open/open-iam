package io.github.pt9912.openiam.referenzanwendung.komposition

/**
 * Operationen eines Driving Ports. Ändernd ist jede, die mehr schreibt als ein Audit-Ereignis über ihr eigenes Lesen
 * (SPEC-401 Nr. 3 d)).
 */
internal class Operationen(val lesend: Set<String>, val aendernd: Set<String>)

/** Einordnung der Schnittstellen von `blf-api` und `open-iam-api` nach SPEC-279 Nr. 1. */
internal object DrivingPorts {
    private fun port(name: String, aendernd: String = "", lesend: String = "") =
        name to Operationen(worte(lesend), worte(aendernd))

    private fun worte(text: String) = text.split(Regex("\\s+")).filter(String::isNotEmpty).toSet()

    private val BLF = listOf(
        port("BusinessLogicRuntime", lesend = "validate evaluate analyzeDependencies findByAttribute"),
        port("ObjectCommandPort", "create update delete createRelation deleteRelation"),
        port("ObjectQueryPort", lesend = "get list getRelation listRelations"),
        port("FrameworkLifecycle", "initialize shutdown", "state"),
        port("MessageIntakePort", "receive"),
        port("RuleCatalogPort", "submit activate"),
        port("AllowlistPort", "apply"),
        port("BackgroundWorkPort", "runDue"),
        port("RecalculationJobPort", "resume discard", "list"),
        port("ProcessInstanceQueryPort", lesend = "list get"),
        port("SchemaQueryPort", lesend = "listTypes getType"),
        port("OperatorBindingPort", "apply"),
        port("IssuerRejectionPort", "record"),
        port("IssuerKeyRecordPort", lesend = "isRecorded"),
        port("UndeterminedValuePort", "confirm", "list preview"),
        port("ProcessStepPort", "advance"),
        port("PolicyQueryPort", lesend = "check explain objects identities checkModel simulate"),
        port("AuditQueryPort", lesend = "list"),
        port("AuditVerifier", lesend = "verifyChain verifyInstallationChain"),
        port("AuditRetention", "run runInstallation"),
        port("ReidentificationPort", "request read decide execute"),
        port("PseudonymizationRunPort", "resume", "list read"),
    )

    private val QUELLEN = listOf(
        port("SourcePortConfiguration", "propose approve reject withdraw remove", "change sources"),
        port("SourcePortRuns", "requestRun probe release", "runs report heldValues"),
        port("SourcePortLinks", "unlink liftBlock", "blocks"),
    )

    private val IAM = QUELLEN + ("SourcePort" to Operationen(
        QUELLEN.flatMap { it.second.lesend }.toSet(), QUELLEN.flatMap { it.second.aendernd }.toSet(),
    )) + listOf(
        port("IamBackgroundWorkPort", "runDue"),
        port("AccessGrantPort", "revoke"),
        port("AccessOfferPort", "propose decide withdraw", "get list"),
        port("AccessReportPort", lesend = "byIdentity byRole byOffer export"),
        port(
            "AccessRequestPort", "submit decide withdraw submitBundle withdrawBundle",
            "get list catalog catalogTargets previewBundle",
        ),
        port("DeputyPort", "appoint end", "get list"),
        port("DormancyPort", "confirm", "list"),
        port("IdentityPort", "create assignResponsible", "serviceIdentities responsibilityLosses exitDue"),
        port("IdentityLifecyclePort", "execute", "get"),
        port("InventoryPort", "request assign exempt liftExemption", "report previewAssignment exemptions"),
        port(
            "OrganisationPort", "createUnit renameUnit moveUnit deleteUnit setUnit setManager",
            "get units identitiesWithoutManager",
        ),
        port("PrincipalBootstrapPort", "open close"),
        port(
            "PrincipalLinkPort", "change requestChange approveChange rejectChange withdrawChange",
            "get list listRequests",
        ),
        port("ProvisioningOrderPort", "decide resumeTarget confirmAccountRelease", "read list releasableTargets"),
        port("RecertificationPort", "create start decideStart withdrawStart decide", "previewStart get report"),
        port("RoleAssignmentPort", "assign revoke", "assignments"),
        port("RoleCatalogPort", "propose decide withdraw", "change get list"),
        port("SodExceptionPort", "approve", "conflicts"),
        port(
            "TargetMappingPort", "proposeMapping approve reject withdraw resumeDerivation",
            "read openChange readDerivation",
        ),
        port(
            "TargetAdoptionPort",
            "proposeAutomaticAdoption disableAutomaticAdoption approve reject withdraw resumeDerivation",
            "read openChange readDerivation",
        ),
        port("TargetReferencePort", "remove", "find"),
        port("TenantAdministrationPort", "transition suspendOwn", "get list"),
    )

    val OPERATIONEN: Map<String, Operationen> = (BLF + IAM).toMap()

    /** Driven Ports, Teilnehmer, Sitzungen und Hilfsverträge; keine löst einen Use Case der Anwendungsschicht aus. */
    val UEBRIGE: Set<String> = worte("""
        ActivationParticipant ApplySession AssignmentRevision AuditChainStore AuditKeyProvider AuditLog
        AuditRecovery AuditWriter AuthorizationStep BoundObjectCreator BudgetedPolicyReadView
        CalculatedValuePreview CatalogView Clock CommandLedger CommandStore CounterStore CursorKeyProvider
        DeletionLogArchive DesiredStateParticipant DormancyRecorder DurableMarkArchive DurableMarkLedger
        EffectiveRoleSource EventWriter FieldFlowDirectory IdentityDirectory IdentityLifecycleParticipant
        IdentityRemovalParticipant IdentitySource InitializationParticipant InstallationManifestRead
        InstallationManifestStore InstallationManifestWrite LocalEventConsumer LookupKeyProvider
        MatchAttributeDirectory MessagePublisher ModuleUse ModuleUseStore MultiUserTargetPermissions
        MutationAuthorizationStep MutationGuard MutationParticipant ObjectStore ObjectStoreDeletions
        ObjectStoreReads ObjectStoreWrites ObjectVersionProvenanceStore ObjectWriter ObservabilityPort
        ObservedProcessCandidateEvaluation OpenConditionReads OutboxStore PlannedRelationSource
        PolicyDataSource PolicyModelCompiler PolicyPort PolicyReadView PortableRecalculationBlocks
        PreparedProcessCommand PrincipalIdentity ProcessCandidateCauseEvaluation
        ProcessCandidateCommandHandler ProcessCandidateEvaluation ProcessCommandHandler ProcessExecution
        ProcessStarter ProvisioningTarget PseudonymKeyProvider PseudonymValueEquality PseudonymVault
        RecalculationStore RecalculationStoreBlocks RecalculationStoreInputs RecalculationStoreJobs
        RecalculationStoreStands RecordStore ReferenceSession Registration RelationStore ResponsibilitySource
        RestrictedRelationSource RightsChangeGuard RightsChangeHandle SecretProvider SourceSnapshot Span
        StandCauseStore StepCauseEvaluation StepEvaluation SystemRoleProvider TargetReferences
        TargetRemovalParticipant TenantRegistry Transaction TypeModuleProvider TypedInitializationParticipant
        UnapprovedAssignments UnitOfWork WaitingProcesses WriteHandle
    """)
}
