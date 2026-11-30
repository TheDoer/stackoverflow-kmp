import SwiftUI

struct NoNetworkDialog: View {
    let onDismiss: () -> Void
    let onRetry: (() -> Void)?

    init(onDismiss: @escaping () -> Void, onRetry: (() -> Void)? = nil) {
        self.onDismiss = onDismiss
        self.onRetry = onRetry
    }

    var body: some View {
        VStack(spacing: Dimens.spacingXLarge) {
            Spacer()

            Image(systemName: "wifi.slash")
                .font(.system(size: Dimens.iconXLarge))
                .foregroundColor(.secondary)

            Text(Strings.NoNetwork.title)
                .font(.title2)
                .fontWeight(.semibold)

            Text(Strings.NoNetwork.message)
                .font(.body)
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)

            VStack(spacing: Dimens.spacingMedium) {
                if let onRetry = onRetry {
                    Button(action: {
                        onRetry()
                        onDismiss()
                    }) {
                        Text(Strings.General.retry)
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(Color.stackOverflowOrange)
                }

                Button(action: onDismiss) {
                    Text(Strings.NoNetwork.dismiss)
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.bordered)
            }

            Spacer()
        }
        .padding(Dimens.spacingXLarge)
    }
}

#Preview {
    NoNetworkDialog(onDismiss: {}, onRetry: {})
}
