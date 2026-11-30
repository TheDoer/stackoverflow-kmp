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

extension Int64 {
    var formattedDate: String {
        guard self > 0 else { return "" }
        let date = Date(timeIntervalSince1970: TimeInterval(self))
        let formatter = DateFormatter()
        formatter.dateFormat = "MMM d yyyy 'at' HH:mm"
        return formatter.string(from: date)
    }

    var relativeTime: String {
        guard self > 0 else { return "" }
        let date = Date(timeIntervalSince1970: TimeInterval(self))
        let now = Date()
        let diff = now.timeIntervalSince(date)

        let seconds = Int(diff)
        let minutes = seconds / 60
        let hours = minutes / 60
        let days = hours / 24

        switch days {
        case 0:
            if hours > 0 {
                return hours == 1 ? "1 hour ago" : "\(hours) hours ago"
            } else if minutes > 0 {
                return minutes == 1 ? "1 min ago" : "\(minutes) mins ago"
            } else {
                return "just now"
            }
        case 1:
            return "yesterday"
        case 2..<30:
            return "\(days) days ago"
        case 30..<365:
            let months = days / 30
            return months == 1 ? "1 month ago" : "\(months) months ago"
        default:
            let years = days / 365
            return years == 1 ? "1 year ago" : "\(years) years ago"
        }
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
