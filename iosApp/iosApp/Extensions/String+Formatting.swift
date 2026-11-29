import Foundation

extension Int {
    var formattedReputation: String {
        if self >= 1_000_000 {
            return "\(self / 1_000_000)m"
        } else if self >= 1_000 {
            return "\(self / 1_000)k"
        }
        return "\(self)"
    }
}

extension String {
    var htmlStripped: String {
        guard let data = self.data(using: .utf8),
              let attributedString = try? NSAttributedString(
                data: data,
                options: [.documentType: NSAttributedString.DocumentType.html],
                documentAttributes: nil
              ) else {
            return self
        }
        return attributedString.string.trimmingCharacters(in: .whitespacesAndNewlines)
    }
}
