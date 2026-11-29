import SwiftUI
import Shared

struct ContentView: View {
    var body: some View {
        NavigationStack {
            VStack {
                Text("Stack Overflow KMP")
                    .font(.title)
                Text("Setup Complete")
                    .foregroundColor(.secondary)
            }
        }
    }
}

#Preview {
    ContentView()
}
