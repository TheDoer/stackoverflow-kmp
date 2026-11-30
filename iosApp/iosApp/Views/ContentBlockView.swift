import SwiftUI
import Shared

struct ContentBlockView: View {
    let blocks: [ContentBlock]
    
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            ForEach(Array(blocks.enumerated()), id: \.offset) { _, block in
                if let paragraph = block as? ContentBlock.Paragraph {
                    Text(paragraph.text)
                        .font(.body)
                        .foregroundColor(.primary)
                } else if let code = block as? ContentBlock.Code {
                    CodeBlockView(code: code.code)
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
                .padding(12)
        }
        .background(Color(.systemGray6))
        .cornerRadius(8)
    }
}
