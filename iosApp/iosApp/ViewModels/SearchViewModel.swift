import Foundation
import Shared

@MainActor
class SearchViewModel: ObservableObject {
    @Published private(set) var uiState: SearchUiState
    @Published private(set) var selectedQuestion: Question?
    
    private let stateHolder: SearchStateHolder
    private let scope: ViewModelScope
    private var stateTask: Task<Void, Never>?
    private var navigationTask: Task<Void, Never>?
    
    init(searchQuestionsUseCase: SearchQuestionsUseCase, networkMonitor: NetworkMonitor) {
        self.scope = ViewModelScope()
        self.stateHolder = SearchStateHolder(
            searchQuestionsUseCase: searchQuestionsUseCase,
            networkMonitor: networkMonitor,
            scope: scope
        )
        // Get initial state from StateHolder
        self.uiState = stateHolder.uiState.value
        observeState()
        observeNavigation()
    }
    
    deinit {
        stateTask?.cancel()
        navigationTask?.cancel()
        scope.cancel()
    }
    
    func updateQuery(_ query: String) {
        stateHolder.updateQuery(query: query)
    }
    
    func search() {
        stateHolder.search()
    }
    
    func loadMore() {
        stateHolder.loadMore()
    }
    
    func retry() {
        stateHolder.retry()
    }
    
    func clearError() {
        stateHolder.clearError()
    }
    
    func selectQuestion(_ question: Question) {
        stateHolder.selectQuestion(question: question)
    }
    
    func clearSelectedQuestion() {
        selectedQuestion = nil
    }
    
    private func observeState() {
        stateTask = Task { [weak self] in
            guard let self = self else { return }
            for await newState in self.stateHolder.uiState {
                self.uiState = newState
            }
        }
    }
    
    private func observeNavigation() {
        navigationTask = Task { [weak self] in
            guard let self = self else { return }
            for await question in self.stateHolder.navigateToDetail {
                self.selectedQuestion = question
            }
        }
    }
}
