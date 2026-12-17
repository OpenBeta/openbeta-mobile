import SwiftUI
import Common
import Firebase

@main
struct iOSApp: App {

    init() {
        FirebaseApp.configure()
        KoinHelperKt.setUpKoin(backgroundWorkTaskProvider: Self.backgroundWorkTaskProvider())
        MapLibreHelperKt.setUpMapLibre()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    DeeplinkHelperKt.handleDeeplink(url: url)
                }
        }
    }

    private static func backgroundWorkTaskProvider() -> BackgroundWorkTaskProvider {
        let fallback = UIApplicationBackgroundWorkTaskProvider()
        if #available(iOS 26.0, *) {
            return ContinuedProcessingTaskProvider(fallback: fallback)
        }
        return fallback
    }
}
