import SwiftUI
import Shared

@main
struct StackOverflowApp: App {
    let appComponent: AppComponent
    
    init() {
        appComponent = InjectIosAppComponent()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView(appComponent: appComponent)
                .preferredColorScheme(.light)
        }
    }
}
