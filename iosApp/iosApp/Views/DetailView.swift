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
            getQuestionDetailUseCase: appComponent.getQuestionDetailUseCase,
            networkMonitor: appComponent.networkMonitor
        ))
    }
    
    var body: some View {
        detailContent
            .navigationTitle("stackoverflow")
            .navigationBarTitleDisplayMode(.inline)
            .navigationBarBackButtonHidden(true)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { onNavigateBack() }) {
                        Image(systemName: "arrow.left")
                    }
                    .tint(.primary)
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: {}) {
                        Image(systemName: "line.3.horizontal")
                    }
                    .tint(.primary)
                }
            }
            .onChange(of: viewModel.uiState.error) { _, error in
                if error is DetailError.NetworkUnavailable {
                    showNetworkDialog = true
                }
            }
            .sheet(isPresented: $showNetworkDialog) {
                NoNetworkDialog(
                    onDismiss: {
                        showNetworkDialog = false
                        viewModel.onIntent(intent: DetailIntent.ClearError())
                    },
                    onRetry: {
                        viewModel.onIntent(intent: DetailIntent.Retry())
                    }
                )
                .presentationDetents([.medium])
            }
            .task {
                await viewModel.observeEffects { effect in
                    if effect is DetailEffect.NavigateBack {
                        onNavigateBack()
                    }
                }
            }
    }
    
    @ViewBuilder
    private var detailContent: some View {
        if viewModel.uiState.isLoading && viewModel.uiState.answers.isEmpty {
            VStack {
                Spacer()
                ProgressView()
                    .tint(Color.stackOverflowOrange)
                Spacer()
            }
        } else if viewModel.uiState.error != nil && !(viewModel.uiState.error is DetailError.NetworkUnavailable) {
            VStack {
                Spacer()
                errorView
                Spacer()
            }
        } else {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    questionHeader
                    Divider()
                    answersSection
                }
                .padding(.horizontal, 16)
            }
        }
    }
    
    private var errorView: some View {
        VStack(spacing: 16) {
            if let error = viewModel.uiState.error {
                switch error {
                case let apiError as DetailError.ApiError:
                    Text(apiError.message)
                        .foregroundColor(.red)
                default:
                    Text("An unexpected error occurred")
                        .foregroundColor(.red)
                }
            }
            Button("Retry") {
                viewModel.onIntent(intent: DetailIntent.Retry())
            }
            .buttonStyle(.bordered)
        }
    }
    
    private var questionHeader: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(question.title)
                .font(.title2)
                .foregroundColor(Color.linkBlue)
            
            HStack(spacing: 8) {
                AsyncImage(url: URL(string: question.author.profileImageUrl ?? "")) { image in
                    image.resizable().scaledToFill()
                } placeholder: {
                    Circle().fill(Color.secondary.opacity(0.3))
                }
                .frame(width: 24, height: 24)
                .clipShape(Circle())
                
                Text(question.author.displayName)
                    .font(.subheadline)
                    .foregroundColor(Color.linkBlue)
                
                if let rep = question.author.reputation {
                    Text(formatReputation(Int(truncating: rep)))
                        .font(.caption)
                        .foregroundColor(.secondary)
                }
            }
            
            Text("asked \(question.askedDate)")
                .font(.caption)
                .foregroundColor(.secondary)
            
            Text(htmlToPlainText(question.bodyHtml))
                .font(.body)
            
            tagsView
        }
        .padding(.top, 16)
    }
    
    private var tagsView: some View {
        FlowLayout(spacing: 8) {
            ForEach(question.tags, id: \.self) { tag in
                Text(tag)
                    .font(.caption)
                    .foregroundColor(Color.linkBlue)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(Color.tagBackground)
                    .cornerRadius(4)
            }
        }
    }
    
    private var answersSection: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack {
                Text("\(viewModel.uiState.answers.count) Answers")
                    .font(.headline)
                
                Spacer()
                
                Menu {
                    Button("Active") {
                        viewModel.onIntent(intent: DetailIntent.ChangeSortOrder(sortOrder: .active))
                    }
                    Button("Oldest") {
                        viewModel.onIntent(intent: DetailIntent.ChangeSortOrder(sortOrder: .oldest))
                    }
                    Button("Votes") {
                        viewModel.onIntent(intent: DetailIntent.ChangeSortOrder(sortOrder: .votes))
                    }
                } label: {
                    HStack {
                        Text(sortOrderDisplayName(viewModel.uiState.sortOrder))
                        Image(systemName: "chevron.down")
                    }
                    .font(.subheadline)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .overlay(
                        RoundedRectangle(cornerRadius: 4)
                            .stroke(Color.secondary.opacity(0.5), lineWidth: 1)
                    )
                }
            }
            
            ForEach(viewModel.uiState.sortedAnswers, id: \.id) { answer in
                AnswerRow(answer: answer)
                Divider()
            }
        }
    }
    
    private func sortOrderDisplayName(_ order: AnswerSortOrder) -> String {
        switch order {
        case .active: return "Active"
        case .oldest: return "Oldest"
        case .votes: return "Votes"
        default: return "Active"
        }
    }
    
    private func formatReputation(_ rep: Int) -> String {
        if rep >= 1_000_000 {
            return "\(rep / 1_000_000)m"
        } else if rep >= 1_000 {
            return "\(rep / 1_000)k"
        }
        return "\(rep)"
    }
    
    private func htmlToPlainText(_ html: String) -> String {
        guard let data = html.data(using: .utf8),
              let attributedString = try? NSAttributedString(
                data: data,
                options: [.documentType: NSAttributedString.DocumentType.html],
                documentAttributes: nil
              ) else {
            return html
        }
        return attributedString.string.trimmingCharacters(in: .whitespacesAndNewlines)
    }
}

struct AnswerRow: View {
    let answer: Answer
    
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                AsyncImage(url: URL(string: answer.author.profileImageUrl ?? "")) { image in
                    image.resizable().scaledToFill()
                } placeholder: {
                    Circle().fill(Color.secondary.opacity(0.3))
                }
                .frame(width: 32, height: 32)
                .clipShape(Circle())
                
                VStack(alignment: .leading) {
                    Text(answer.author.displayName)
                        .font(.subheadline)
                        .foregroundColor(Color.linkBlue)
                    
                    if let rep = answer.author.reputation {
                        Text(formatReputation(Int(truncating: rep)))
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                
                Spacer()
                
                if answer.isAccepted {
                    HStack(spacing: 4) {
                        Image(systemName: "checkmark")
                        Text("Accepted")
                    }
                    .font(.caption)
                    .foregroundColor(Color.acceptedGreen)
                }
            }
            
            Text("answered \(answer.createdDate)")
                .font(.caption)
                .foregroundColor(.secondary)
            
            Text(htmlToPlainText(answer.bodyHtml))
                .font(.body)
            
            Text("\(answer.voteCount) votes")
                .font(.caption)
                .foregroundColor(.secondary)
        }
        .padding(.vertical, 8)
    }
    
    private func formatReputation(_ rep: Int) -> String {
        if rep >= 1_000_000 {
            return "\(rep / 1_000_000)m"
        } else if rep >= 1_000 {
            return "\(rep / 1_000)k"
        }
        return "\(rep)"
    }
    
    private func htmlToPlainText(_ html: String) -> String {
        guard let data = html.data(using: .utf8),
              let attributedString = try? NSAttributedString(
                data: data,
                options: [.documentType: NSAttributedString.DocumentType.html],
                documentAttributes: nil
              ) else {
            return html
        }
        return attributedString.string.trimmingCharacters(in: .whitespacesAndNewlines)
    }
}

struct FlowLayout: Layout {
    var spacing: CGFloat = 8
    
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
