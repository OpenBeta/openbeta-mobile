import SwiftUI
import Common
import Firebase

@main
struct iOSApp: App {

    init() {
        FirebaseApp.configure()
        KermitHelperKt.setupKermitCrashlyticsIntegration()
        KoinHelperKt.setUpKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
