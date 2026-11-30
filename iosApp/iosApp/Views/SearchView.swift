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
            searchQuestionsUseCase: appComponent.searchQuestionsUseCase,
            networkMonitor: appComponent.networkMonitor
        ))
    }
    
    var body: some View {
        VStack(spacing: 0) {
            searchBar
            searchContent
        }
        .toolbar {
            ToolbarItem(placement: .navigationBarLeading) {
                Button(action: {}) {
                    Image(systemName: "line.3.horizontal")
                }
                .tint(.primary)
            }
            ToolbarItem(placement: .principal) {
                HStack(spacing: 4) {
                    Image("stackoverflow_logo")
                        .resizable()
                        .scaledToFit()
                        .frame(width: 24, height: 24)
                    Text("stack")
                        .font(.headline)
                    Text("overflow")
                        .font(.headline)
                        .fontWeight(.bold)
                }
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .onChange(of: viewModel.uiState.error) { newValue in
            if let error = newValue, error.isNetworkError {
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
            
            TextField("Search...", text: Binding(
                get: { viewModel.uiState.query },
                set: { viewModel.updateQuery($0) }
            ))
            .textFieldStyle(.plain)
            .submitLabel(.search)
            .onSubmit {
                viewModel.search()
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 12)
        .background(Color(.systemBackground))
        .overlay(
            RoundedRectangle(cornerRadius: 4)
                .stroke(Color.stackOverflowOrange, lineWidth: 2)
        )
        .padding(.horizontal, 16)
        .padding(.top, 8)
    }
    
    @ViewBuilder
    private var searchContent: some View {
        let error = viewModel.uiState.error
        
        if viewModel.uiState.isLoading {
            Spacer()
            ProgressView()
                .tint(Color.stackOverflowOrange)
            Spacer()
        } else if let error = error, !error.isNetworkError {
            Spacer()
            VStack(spacing: 16) {
                Text(error.displayMessage)
                    .foregroundColor(.red)
                Button("Retry") {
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
            Text("Search for Stack Overflow questions")
                .foregroundColor(.secondary)
            Spacer()
        } else {
            questionList
        }
    }
    
    private var emptyView: some View {
        VStack(spacing: 8) {
            Text("No Results")
                .font(.headline)
            Text("No questions found for your search. Try different keywords.")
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
                    .listRowInsets(EdgeInsets(top: 12, leading: 16, bottom: 12, trailing: 16))
                    .listRowSeparator(.visible)
            }
            
            if viewModel.uiState.hasMore {
                HStack {
                    Spacer()
                    if viewModel.uiState.isLoadingMore {
                        ProgressView()
                            .tint(Color.stackOverflowOrange)
                    }
                    Spacer()
                }
                .padding(.vertical, 24)
                .listRowSeparator(.hidden)
                .onAppear {
                    viewModel.loadMore()
                }
            }
        }
        .listStyle(.plain)
    }
}

struct QuestionRow: View {
    let question: Question
    
    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            if question.hasAcceptedAnswer {
                Image(systemName: "checkmark")
                    .foregroundColor(Color.acceptedGreen)
                    .frame(width: 24)
                    .padding(.top, 2)
            } else {
                Spacer()
                    .frame(width: 24)
            }
            
            VStack(alignment: .leading, spacing: 4) {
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
            
            VStack(alignment: .trailing, spacing: 2) {
                Text("\(question.answerCount) answers")
                    .font(.caption2)
                Text("\(question.voteCount) votes")
                    .font(.caption2)
                Text("\(question.viewCount) views")
                    .font(.caption2)
            }
            .foregroundColor(.secondary)
            
            Image(systemName: "chevron.right")
                .foregroundColor(.secondary)
                .font(.caption)
        }
    }
}
