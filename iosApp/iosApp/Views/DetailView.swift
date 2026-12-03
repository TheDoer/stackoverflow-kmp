import SwiftUI
import Shared

struct DetailView: View {
    let question: Question
    let appComponent: AppComponent
    let onNavigateBack: () -> Void

    @StateObject private var viewModel: DetailViewModel
    @State private var showNetworkDialog = false

    init(question: Question, appComponent: AppComponent, onNavigateBack: @escaping () -> Void) {
        self.question = question
        self.appComponent = appComponent
        self.onNavigateBack = onNavigateBack
        _viewModel = StateObject(wrappedValue: DetailViewModel(
            question: question,
            getQuestionDetailUseCase: appComponent.getQuestionDetailUseCase
        ))
    }

    var body: some View {
        detailContent
            .navigationBarTitleDisplayMode(.inline)
            .navigationBarBackButtonHidden(true)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { onNavigateBack() }) {
                        HStack(spacing: Dimens.spacingXSmall) {
                            Image(systemName: "chevron.left")
                                .font(.subheadline)
                            Text(Strings.Detail.back)
                        }
                        .foregroundColor(Color.linkBlue)
                    }
                    .accessibilityLabel(Strings.Detail.back)
                    .accessibilityHint(Strings.Accessibility.navigateBack)
                }
                ToolbarItem(placement: .principal) {
                    Text(Strings.Detail.title)
                        .font(.headline)
                        .fontWeight(.semibold)
                        .accessibilityAddTraits(.isHeader)
                }
            }
            .onChange(of: viewModel.uiState.error?.isNetworkError) { newValue in
                if newValue == true {
                    showNetworkDialog = true
                }
            }
            .onChange(of: viewModel.shouldNavigateBack) { newValue in
                if newValue {
                    onNavigateBack()
                }
            }
            .sheet(isPresented: $showNetworkDialog) {
                NoNetworkDialog(
                    onDismiss: {
                        showNetworkDialog = false
                        viewModel.clearError()
                    },
                    onRetry: {
                        viewModel.retry()
                    }
                )
                .presentationDetents([.medium])
            }
    }

    @ViewBuilder
    private var detailContent: some View {
        if viewModel.uiState.isLoading && viewModel.uiState.question == nil {
            VStack {
                Spacer()
                ProgressView()
                    .tint(Color.stackOverflowOrange)
                    .accessibilityLabel(Strings.Accessibility.loading)
                Spacer()
            }
        } else if let error = viewModel.uiState.error, !error.isNetworkError {
            VStack {
                Spacer()
                VStack(spacing: Dimens.spacingLarge) {
                    Text(error.displayMessage)
                        .foregroundColor(.red)
                        .accessibilityLabel("Error: \(error.displayMessage)")
                    Button(Strings.General.retry) {
                        viewModel.retry()
                    }
                    .buttonStyle(.bordered)
                    .accessibilityHint("Double tap to retry loading")
                }
                Spacer()
            }
        } else if let question = viewModel.uiState.question {
            ScrollView {
                VStack(alignment: .leading, spacing: Dimens.spacingLarge) {
                    questionHeader(question)
                    Divider()
                    answersSection
                }
                .padding(.horizontal, Dimens.spacingLarge)
            }
        }
    }

    private func questionHeader(_ question: Question) -> some View {
        VStack(alignment: .leading, spacing: Dimens.spacingMedium) {
            Text(question.title)
                .font(.title2)
                .fontWeight(.bold)
                .foregroundColor(.primary)
                .accessibilityAddTraits(.isHeader)

            (
                Text("Asked ").font(.caption).foregroundColor(.secondary)
                + Text(question.askedTimestamp.relativeTime).font(.caption).fontWeight(.bold).foregroundColor(.primary)
                + Text("   Active ").font(.caption).foregroundColor(.secondary)
                + Text(question.lastActiveTimestamp.relativeTime).font(.caption).fontWeight(.bold).foregroundColor(.primary)
                + Text("   Viewed ").font(.caption).foregroundColor(.secondary)
                + Text("\(question.viewCount) times").font(.caption).fontWeight(.bold).foregroundColor(.primary)
            )

            ContentBlockView(blocks: question.body)

            tagsView(question.tags)

            HStack(spacing: Dimens.spacingSmall) {
                AsyncImage(url: URL(string: question.author.profileImageUrl ?? "")) { image in
                    image.resizable().scaledToFill()
                } placeholder: {
                    Circle().fill(Color.secondary.opacity(0.3))
                }
                .frame(width: Dimens.avatarMedium, height: Dimens.avatarMedium)
                .clipShape(Circle())
                .accessibilityHidden(true)

                VStack(alignment: .leading, spacing: 2) {
                    Text(question.author.displayName)
                        .font(.subheadline)
                        .foregroundColor(Color.linkBlue)

                    if let rep = question.author.reputation {
                        Text(Int(truncating: rep).formattedReputation)
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                .accessibilityElement(children: .combine)
                .accessibilityLabel(authorAccessibilityLabel(question.author))

                Spacer()

                Text(question.askedTimestamp.formattedDate)
                    .font(.caption)
                    .foregroundColor(.secondary)
            }
        }
        .padding(.top, Dimens.spacingLarge)
    }

    private func authorAccessibilityLabel(_ author: Owner) -> String {
        if let rep = author.reputation {
            return "Asked by \(author.displayName), \(Int(truncating: rep).formattedReputation) reputation"
        }
        return "Asked by \(author.displayName)"
    }

    private func tagsView(_ tags: [String]) -> some View {
        FlowLayout(spacing: Dimens.spacingSmall) {
            ForEach(tags, id: \.self) { tag in
                Text(tag)
                    .font(.caption)
                    .foregroundColor(Color.stackOverflowOrange)
                    .padding(.horizontal, Dimens.spacingSmall)
                    .padding(.vertical, Dimens.spacingXSmall)
                    .background(Color.stackOverflowOrange.opacity(0.15))
                    .overlay(
                        RoundedRectangle(cornerRadius: Dimens.cornerRadiusSmall)
                            .stroke(Color.stackOverflowOrange.opacity(0.3), lineWidth: Dimens.borderWidth)
                    )
                    .cornerRadius(Dimens.cornerRadiusSmall)
                    .accessibilityLabel("Tag: \(tag)")
            }
        }
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Tags")
    }

    private var answersSection: some View {
        VStack(alignment: .leading, spacing: Dimens.spacingLarge) {
            HStack {
                if viewModel.uiState.isLoading && viewModel.uiState.answers.isEmpty {
                    Text(Strings.Detail.loadingAnswers)
                        .font(.headline)
                        .fontWeight(.bold)
                        .accessibilityAddTraits(.isHeader)
                } else {
                    Text(Strings.Detail.answersHeader(viewModel.uiState.answers.count))
                        .font(.headline)
                        .fontWeight(.bold)
                        .accessibilityAddTraits(.isHeader)
                }

                Spacer()

                SegmentedSortControl(
                    selectedOrder: viewModel.uiState.sortOrder,
                    onOrderSelected: { viewModel.changeSortOrder($0) }
                )
            }

            if viewModel.uiState.isLoading && viewModel.uiState.answers.isEmpty {
                HStack {
                    Spacer()
                    ProgressView()
                        .tint(Color.stackOverflowOrange)
                        .accessibilityLabel(Strings.Accessibility.loadingAnswers)
                    Spacer()
                }
                .padding(.vertical, Dimens.spacingXLarge)
            } else if let error = viewModel.uiState.error, !error.isNetworkError, viewModel.uiState.answers.isEmpty {
                HStack {
                    Spacer()
                    VStack(spacing: Dimens.spacingMedium) {
                        Text(error.displayMessage)
                            .foregroundColor(.red)
                        Button(Strings.General.retry) {
                            viewModel.retry()
                        }
                        .buttonStyle(.bordered)
                    }
                    Spacer()
                }
                .padding(.vertical, Dimens.spacingLarge)
            } else {
                ForEach(viewModel.uiState.sortedAnswers, id: \.id) { answer in
                    AnswerRow(answer: answer)
                    Divider()
                }
            }
        }
    }
}

struct SegmentedSortControl: View {
    let selectedOrder: AnswerSortOrder
    let onOrderSelected: (AnswerSortOrder) -> Void

    var body: some View {
        HStack(spacing: 0) {
            ForEach([AnswerSortOrder.active, AnswerSortOrder.oldest, AnswerSortOrder.votes], id: \.self) { order in
                let isSelected = order == selectedOrder
                Button(action: { onOrderSelected(order) }) {
                    Text(displayName(for: order))
                        .font(.caption)
                        .fontWeight(.medium)
                        .foregroundColor(isSelected ? .white : .primary)
                        .padding(.horizontal, Dimens.spacingMedium)
                        .padding(.vertical, 6)
                        .background(isSelected ? Color.primary : Color.clear)
                }
                .accessibilityLabel("Sort by \(displayName(for: order))")
                .accessibilityAddTraits(isSelected ? [.isSelected] : [])
                .accessibilityHint(isSelected ? "Currently selected" : "Double tap to sort by \(displayName(for: order).lowercased())")
            }
        }
        .background(Color(.systemBackground))
        .overlay(
            RoundedRectangle(cornerRadius: Dimens.cornerRadiusSmall)
                .stroke(Color.secondary.opacity(0.3), lineWidth: Dimens.borderWidth)
        )
        .cornerRadius(Dimens.cornerRadiusSmall)
        .accessibilityElement(children: .contain)
        .accessibilityLabel(Strings.Accessibility.sortDropdown)
    }

    private func displayName(for order: AnswerSortOrder) -> String {
        switch order {
        case .active: return Strings.Detail.sortActive
        case .oldest: return Strings.Detail.sortOldest
        case .votes: return Strings.Detail.sortVotes
        default: return Strings.Detail.sortActive
        }
    }
}

struct AnswerRow: View {
    let answer: Answer

    private var accessibilityDescription: String {
        let acceptedText = answer.isAccepted ? "\(Strings.Detail.accepted) answer. " : ""
        let votesText = answer.voteCount == 1 ? "1 vote" : "\(answer.voteCount) votes"
        let bodyText = answer.body.map { block -> String in
            switch onEnum(of: block) {
            case .paragraph(let paragraph):
                return paragraph.text
            case .code(let code):
                return code.code
            case .image(let image):
                return image.alt ?? "Image"
            }
        }.joined(separator: " ")
        return "\(acceptedText)\(votesText). \(bodyText). Answered by \(answer.author.displayName)"
    }

    var body: some View {
        HStack(alignment: .top, spacing: Dimens.spacingMedium) {
            VStack(spacing: Dimens.spacingXSmall) {
                Text("\(answer.voteCount)")
                    .font(.headline)
                    .fontWeight(.bold)
                Text("Votes")
                    .font(.caption2)
                    .foregroundColor(.secondary)
                if answer.isAccepted {
                    Image(systemName: "checkmark")
                        .foregroundColor(Color.acceptedGreen)
                        .font(.title3)
                        .padding(.top, Dimens.spacingXSmall)
                }
            }
            .frame(width: 50)
            .accessibilityHidden(true)

            VStack(alignment: .leading, spacing: Dimens.spacingMedium) {
                ContentBlockView(blocks: answer.body)

                Text(Strings.Detail.answeredDate(answer.createdTimestamp.formattedDate))
                    .font(.caption)
                    .foregroundColor(.secondary)

                HStack(spacing: Dimens.spacingSmall) {
                    AsyncImage(url: URL(string: answer.author.profileImageUrl ?? "")) { image in
                        image.resizable().scaledToFill()
                    } placeholder: {
                        Circle().fill(Color.secondary.opacity(0.3))
                    }
                    .frame(width: Dimens.avatarSmall, height: Dimens.avatarSmall)
                    .clipShape(Circle())

                    VStack(alignment: .leading, spacing: 1) {
                        Text(answer.author.displayName)
                            .font(.caption)
                            .foregroundColor(Color.linkBlue)

                        if let rep = answer.author.reputation {
                            Text(Int(truncating: rep).formattedReputation)
                                .font(.caption2)
                                .foregroundColor(.secondary)
                        }
                    }
                }
            }
            .accessibilityHidden(true)
        }
        .padding(.vertical, Dimens.spacingSmall)
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(accessibilityDescription)
    }
}

struct FlowLayout: Layout {
    var spacing: CGFloat = Dimens.spacingSmall

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let result = layout(proposal: proposal, subviews: subviews)
        return result.size
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let result = layout(proposal: proposal, subviews: subviews)
        for (index, frame) in result.frames.enumerated() {
            subviews[index].place(at: CGPoint(x: bounds.minX + frame.minX, y: bounds.minY + frame.minY), proposal: .unspecified)
        }
    }

    private func layout(proposal: ProposedViewSize, subviews: Subviews) -> (size: CGSize, frames: [CGRect]) {
        let maxWidth = proposal.width ?? .infinity
        var frames: [CGRect] = []
        var x: CGFloat = 0
        var y: CGFloat = 0
        var rowHeight: CGFloat = 0

        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)

            if x + size.width > maxWidth && x > 0 {
                x = 0
                y += rowHeight + spacing
                rowHeight = 0
            }

            frames.append(CGRect(origin: CGPoint(x: x, y: y), size: size))
            rowHeight = max(rowHeight, size.height)
            x += size.width + spacing
        }

        return (CGSize(width: maxWidth, height: y + rowHeight), frames)
    }
}
