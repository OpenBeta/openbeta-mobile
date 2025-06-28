import SwiftUI
import Common
import Firebase

@main
struct iOSApp: App {

    init() {
        FirebaseApp.configure()
        KoinHelperKt.setUpKoin()
        MapLibreHelperKt.setUpMapLibre()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
