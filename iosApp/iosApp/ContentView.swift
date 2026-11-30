import SwiftUI
import Shared

struct ContentView: View {
    let appComponent: AppComponent
    @State private var navigationPath = NavigationPath()
    
    var body: some View {
        NavigationStack(path: $navigationPath) {
            SearchView(
                appComponent: appComponent,
                onNavigateToDetail: { question in
                    navigationPath.append(question)
                }
            )
            .navigationDestination(for: Question.self) { question in
                DetailView(
                    questionId: question.id,
                    initialQuestion: question,
                    appComponent: appComponent,
                    onNavigateBack: { navigationPath.removeLast() }
                )
            }
        }
    }
}

#Preview {
    ContentView(appComponent: InjectIosAppComponent())
}
