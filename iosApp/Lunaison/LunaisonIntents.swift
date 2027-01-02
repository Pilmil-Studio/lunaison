import AppIntents
import LunaisonUi

// Raccourcis Siri, Spotlight, app Raccourcis et bouton Action. Comme les raccourcis Android, ils ne font qu'ouvrir
// Lunaison sur le bon écran : rien n'est lu ni écrit sans l'appli, et le code est demandé comme d'habitude.
// Les liens sont ceux de l'interface commune (LINK_LOG et LINK_PERIOD dans LunaisonApp.kt).

@available(iOS 16.0, *)
struct LogDayIntent: AppIntent {
    static let title: LocalizedStringResource = "intent.log.title"
    static let description = IntentDescription("intent.log.description")
    static let openAppWhenRun = true

    @MainActor
    func perform() async throws -> some IntentResult {
        MainViewControllerKt.openLink(link: "log")
        return .result()
    }
}

/// Absent des suggestions de Siri et de Spotlight (son nom parle des règles) : on l'ajoute soi-même dans l'app Raccourcis.
@available(iOS 16.0, *)
struct PeriodStartedIntent: AppIntent {
    static let title: LocalizedStringResource = "intent.period.title"
    static let description = IntentDescription("intent.period.description")
    static let openAppWhenRun = true

    @MainActor
    func perform() async throws -> some IntentResult {
        MainViewControllerKt.openLink(link: "regles")
        return .result()
    }
}

/// Seul « Noter ma journée », au libellé neutre, est proposé d'office.
@available(iOS 16.0, *)
struct LunaisonShortcuts: AppShortcutsProvider {
    static var appShortcuts: [AppShortcut] {
        AppShortcut(
            intent: LogDayIntent(),
            phrases: [
                "Note my day in \(.applicationName)",
                "\(.applicationName) note my day",
            ],
            shortTitle: "intent.log.title",
            systemImageName: "square.and.pencil"
        )
    }
}
