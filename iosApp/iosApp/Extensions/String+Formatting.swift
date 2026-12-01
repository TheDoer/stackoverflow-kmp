import Foundation
import Shared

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

extension Int64 {
    var formattedDate: String {
        DateFormatterKt.toFormattedDate(self)
    }

    var relativeTime: String {
        DateFormatterKt.toRelativeTime(self)
    }
}

extension Int32 {
    var formattedDate: String {
        Int64(self).formattedDate
    }

    var relativeTime: String {
        Int64(self).relativeTime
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
