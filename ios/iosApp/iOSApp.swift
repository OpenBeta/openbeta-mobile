import SwiftUI
import Common
import Firebase

@main
struct iOSApp: App {

    init() {
        FirebaseApp.configure()
        KoinHelperKt.setUpKoin(backgroundWorkTaskProvider: UIApplicationBackgroundWorkTaskProvider())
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
