// Architektur-Gate (SPEC-076, SPEC-279) am Wurzelprojekt: Task architectureCheck, Einstieg von
// tools/repo/architecture-check.sh. Die Vorpruefung braucht alle Projekte ausgewertet.
import io.github.pt9912.openiam.build.architecture.ArchitectureCheck

val architectureCheck = tasks.register<ArchitectureCheck>("architectureCheck")

gradle.projectsEvaluated {
    ArchitectureCheck.einrichten(rootProject, architectureCheck)
}
