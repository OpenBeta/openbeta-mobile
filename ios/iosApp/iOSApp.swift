import SwiftUI
import Common
import Firebase

@main
struct iOSApp: App {

    init() {
        FirebaseApp.configure()
        LoggingHelperKt.setUpLogging()
        KoinHelperKt.setUpKoin()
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
}
