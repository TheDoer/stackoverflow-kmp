import SwiftUI

struct NoNetworkDialog: View {
    let onDismiss: () -> Void
    let onRetry: (() -> Void)?
    
    init(onDismiss: @escaping () -> Void, onRetry: (() -> Void)? = nil) {
        self.onDismiss = onDismiss
        self.onRetry = onRetry
    }
    
    var body: some View {
        VStack(spacing: 24) {
            Spacer()
            
            Image(systemName: "wifi.slash")
                .font(.system(size: 64))
                .foregroundColor(.secondary)
            
            Text("No Internet Connection")
                .font(.title2)
                .fontWeight(.semibold)
            
            Text("Please check your internet connection and try again.")
                .font(.body)
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)
            
            VStack(spacing: 12) {
                if let onRetry = onRetry {
                    Button(action: {
                        onRetry()
                        onDismiss()
                    }) {
                        Text("Retry")
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(Color.stackOverflowOrange)
                }
                
                Button(action: onDismiss) {
                    Text("OK")
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)
            }
            
            Spacer()
        }
        .padding(24)
    }
}

#Preview {
    NoNetworkDialog(onDismiss: {}, onRetry: {})
}
