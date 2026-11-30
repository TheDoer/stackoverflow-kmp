import SwiftUI
import Shared

struct ContentBlockView: View {
    let blocks: [ContentBlock]

    var body: some View {
        VStack(alignment: .leading, spacing: Dimens.spacingMedium) {
            ForEach(Array(blocks.enumerated()), id: \.offset) { _, block in
                switch onEnum(of: block) {
                case .paragraph(let paragraph):
                    Text(paragraph.text)
                        .font(.body)
                        .foregroundColor(.primary)
                case .code(let code):
                    CodeBlockView(code: code.code)
                case .image(let image):
                    AsyncImage(url: URL(string: image.src)) { phase in
                        switch phase {
                        case .empty:
                            ProgressView()
                                .frame(maxWidth: .infinity, minHeight: 100)
                        case .success(let loadedImage):
                            loadedImage
                                .resizable()
                                .aspectRatio(contentMode: .fit)
                                .cornerRadius(Dimens.cornerRadiusSmall)
                        case .failure:
                            Image(systemName: "photo")
                                .foregroundColor(.secondary)
                                .frame(maxWidth: .infinity, minHeight: 100)
                        @unknown default:
                            EmptyView()
                        }
                    }
                }
            }
        }
    }
}

struct CodeBlockView: View {
    let code: String

    var body: some View {
        ScrollView(.horizontal, showsIndicators: true) {
            Text(code)
                .font(.system(.caption, design: .monospaced))
                .foregroundColor(.secondary)
                .padding(Dimens.spacingMedium)
        }
        .background(Color(.systemGray6))
        .cornerRadius(Dimens.cornerRadiusSmall)
    }
}
