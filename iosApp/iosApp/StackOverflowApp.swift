import SwiftUI
import Shared

@main
struct StackOverflowApp: App {
    let appComponent: AppComponent
    
    init() {
        appComponent = InjectAppComponent()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView(appComponent: appComponent)
        }
    }
}
