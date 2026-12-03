import Foundation

enum Strings {
    static let appName = "StackOverflow"
    static let appTitleStack = "stack"
    static let appTitleOverflow = "overflow"

    enum Search {
        static let hint = "Search..."
        static let emptyTitle = "No Results"
        static let emptyMessage = "No questions found for your search. Try different keywords."
        static let initialMessage = "Search for Stack Overflow questions"
    }

    enum Detail {
        static let title = "More Info"
        static let back = "Back"
        static let sortActive = "Active"
        static let sortOldest = "Oldest"
        static let sortVotes = "Votes"
        static let accepted = "Accepted"
        static let loadingAnswers = "Loading Answers…"

        static func answersHeader(_ count: Int) -> String {
            count == 1 ? "1 Answer" : "\(count) Answers"
        }

        static func answeredDate(_ date: String) -> String {
            "Answered \(date)"
        }

        static func askedDate(_ date: String) -> String {
            "Asked \(date)"
        }
    }

    enum Error {
        static let generic = "An unexpected error occurred. Please try again."
    }

    enum NoNetwork {
        static let title = "No Internet Connection"
        static let message = "Please check your internet connection and try again."
        static let dismiss = "OK"
    }

    enum General {
        static let retry = "Retry"
    }

    enum Accessibility {
        static let menu = "Menu"
        static let acceptedAnswer = "Has accepted answer"
        static let navigateBack = "Navigate back"
        static let loading = "Loading"
        static let loadingMore = "Loading more results"
        static let loadingAnswers = "Loading answers"
        static let sortDropdown = "Sort answers"

        static func questionStats(answers: Int32, votes: Int32, views: Int32) -> String {
            "\(answers) answers, \(votes) votes, \(views) views"
        }
    }
}
