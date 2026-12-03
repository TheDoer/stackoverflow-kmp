import SwiftUI
import Shared

struct SearchView: View {
    let appComponent: AppComponent
    let onNavigateToDetail: (Question) -> Void

    @StateObject private var viewModel: SearchViewModel
    @State private var showNetworkDialog = false

    init(appComponent: AppComponent, onNavigateToDetail: @escaping (Question) -> Void) {
        self.appComponent = appComponent
        self.onNavigateToDetail = onNavigateToDetail
        _viewModel = StateObject(wrappedValue: SearchViewModel(
            searchQuestionsUseCase: appComponent.searchQuestionsUseCase
        ))
    }

    var body: some View {
        VStack(spacing: 0) {
            searchBar
            searchContent
        }
        .toolbar {
            ToolbarItem(placement: .principal) {
                HStack(spacing: Dimens.spacingSmall) {
                    Image("StackOverflowLogo")
                        .resizable()
                        .scaledToFit()
                        .frame(width: Dimens.iconMedium, height: Dimens.iconMedium)
                        .accessibilityHidden(true)
                    HStack(spacing: 0) {
                        Text(Strings.appTitleStack)
                            .font(.headline)
                        Text(Strings.appTitleOverflow)
                            .font(.headline)
                            .fontWeight(.bold)
                    }
                }
                .accessibilityElement(children: .combine)
                .accessibilityLabel(Strings.appName)
                .accessibilityAddTraits(.isHeader)
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .onChange(of: viewModel.uiState.error?.isNetworkError) { newValue in
            if newValue == true {
                showNetworkDialog = true
            }
        }
        .onChange(of: viewModel.selectedQuestion) { newValue in
            if let question = newValue {
                onNavigateToDetail(question)
                viewModel.clearSelectedQuestion()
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

    private var searchBar: some View {
        HStack {
            Image(systemName: "magnifyingglass")
                .foregroundColor(Color.stackOverflowOrange)

            TextField(Strings.Search.hint, text: Binding(
                get: { viewModel.uiState.query },
                set: { viewModel.updateQuery($0) }
            ))
            .textFieldStyle(.plain)
            .submitLabel(.search)
            .onSubmit {
                viewModel.search()
            }
        }
        .padding(.horizontal, Dimens.spacingMedium)
        .padding(.vertical, Dimens.spacingMedium)
        .background(Color(.systemBackground))
        .overlay(
            RoundedRectangle(cornerRadius: Dimens.cornerRadiusSmall)
                .stroke(Color.stackOverflowOrange, lineWidth: Dimens.borderWidthThick)
        )
        .padding(.horizontal, Dimens.spacingLarge)
        .padding(.top, Dimens.spacingSmall)
    }

    @ViewBuilder
    private var searchContent: some View {
        let error = viewModel.uiState.error

        if viewModel.uiState.isLoading {
            Spacer()
            ProgressView()
                .tint(Color.stackOverflowOrange)
                .accessibilityLabel(Strings.Accessibility.loading)
            Spacer()
        } else if let error = error, !error.isNetworkError {
            Spacer()
            VStack(spacing: Dimens.spacingLarge) {
                Text(error.displayMessage)
                    .foregroundColor(.red)
                Button(Strings.General.retry) {
                    viewModel.retry()
                }
                .buttonStyle(.bordered)
            }
            Spacer()
        } else if viewModel.uiState.isEmpty {
            Spacer()
            emptyView
            Spacer()
        } else if viewModel.uiState.questions.isEmpty && viewModel.uiState.query.isEmpty {
            Spacer()
            Text(Strings.Search.initialMessage)
                .foregroundColor(.secondary)
            Spacer()
        } else {
            questionList
        }
    }

    private var emptyView: some View {
        VStack(spacing: Dimens.spacingSmall) {
            Text(Strings.Search.emptyTitle)
                .font(.headline)
                .accessibilityAddTraits(.isHeader)
            Text(Strings.Search.emptyMessage)
                .font(.subheadline)
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)
        }
        .padding()
    }

    private var questionList: some View {
        List {
            ForEach(viewModel.uiState.questions, id: \.id) { question in
                QuestionRow(question: question)
                    .contentShape(Rectangle())
                    .onTapGesture {
                        viewModel.selectQuestion(question)
                    }
                    .listRowInsets(EdgeInsets(
                        top: Dimens.listItemVerticalPadding,
                        leading: Dimens.spacingLarge,
                        bottom: Dimens.listItemVerticalPadding,
                        trailing: Dimens.spacingLarge
                    ))
                    .listRowSeparator(.visible)
            }

            if viewModel.uiState.hasMore || viewModel.uiState.loadMoreError != nil {
                HStack {
                    Spacer()
                    if let loadMoreError = viewModel.uiState.loadMoreError {
                        VStack(spacing: Dimens.spacingSmall) {
                            Text(loadMoreError.displayMessage)
                                .font(.caption)
                                .foregroundColor(.red)
                            Button(Strings.General.retry) {
                                viewModel.retryLoadMore()
                            }
                            .buttonStyle(.bordered)
                            .controlSize(.small)
                        }
                    } else if viewModel.uiState.isLoadingMore {
                        ProgressView()
                            .tint(Color.stackOverflowOrange)
                            .accessibilityLabel(Strings.Accessibility.loadingMore)
                    }
                    Spacer()
                }
                .padding(.vertical, Dimens.spacingXLarge)
                .listRowSeparator(.hidden)
                .onAppear {
                    if viewModel.uiState.loadMoreError == nil {
                        viewModel.loadMore()
                    }
                }
            }
        }
        .listStyle(.plain)
    }
}

struct QuestionRow: View {
    let question: Question

    private var accessibilityDescription: String {
        let acceptedText = question.hasAcceptedAnswer ? "\(Strings.Accessibility.acceptedAnswer). " : ""
        return "\(acceptedText)\(question.title). \(question.answerCount) answers, \(question.voteCount) votes, \(question.viewCount) views. Asked by \(question.author.displayName)"
    }

    var body: some View {
        HStack(alignment: .center, spacing: Dimens.spacingSmall) {
            if question.hasAcceptedAnswer {
                Image(systemName: "checkmark")
                    .foregroundColor(Color.stackOverflowOrange)
                    .frame(width: Dimens.iconMedium)
                    .accessibilityHidden(true)
            } else {
                Spacer()
                    .frame(width: Dimens.iconMedium)
            }

            VStack(alignment: .leading, spacing: Dimens.spacingXSmall) {
                (Text("Q: ").foregroundColor(Color.linkBlue) +
                 Text(question.title).foregroundColor(Color.linkBlue))
                    .font(.subheadline)
                    .lineLimit(2)

                Text(question.bodyPreview)
                    .font(.caption)
                    .foregroundColor(.secondary)
                    .lineLimit(2)

                (Text("asked \(question.askedTimestamp.formattedDate) by ") +
                 Text(question.author.displayName).foregroundColor(Color.linkBlue))
                    .font(.caption2)
                    .foregroundColor(.secondary)
            }

            Spacer()

            VStack(alignment: .trailing, spacing: Dimens.spacingXSmall) {
                Text("\(question.answerCount) answers")
                    .font(.caption2)
                Text("\(question.voteCount) votes")
                    .font(.caption2)
                Text("\(question.viewCount) views")
                    .font(.caption2)
            }
            .foregroundColor(.primary)
            .accessibilityHidden(true)

            Image(systemName: "chevron.right")
                .foregroundColor(.secondary)
                .font(.caption)
                .accessibilityHidden(true)
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel(accessibilityDescription)
        .accessibilityAddTraits(.isButton)
    }
}
