import SwiftUI
import Common

@main
struct iOSApp: App {

    init() {
        KoinHelperKt.setUpKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
