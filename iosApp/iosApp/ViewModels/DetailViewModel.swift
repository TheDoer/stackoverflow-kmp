import Foundation
import Shared

@MainActor
class DetailViewModel: ObservableObject {
    @Published private(set) var uiState: DetailUiState
    @Published private(set) var shouldNavigateBack = false
    
    private let stateHolder: DetailStateHolder
    private let scope: ViewModelScope
    private var stateTask: Task<Void, Never>?
    private var navigationTask: Task<Void, Never>?
    
    init(question: Question, getQuestionDetailUseCase: GetQuestionDetailUseCase, networkMonitor: NetworkMonitor) {
        self.scope = ViewModelScope()
        self.stateHolder = DetailStateHolder(
            question: question,
            getQuestionDetailUseCase: getQuestionDetailUseCase,
            networkMonitor: networkMonitor,
            scope: scope
        )
        self.uiState = DetailUiState(
            question: question,
            answers: [],
            isLoading: false,
            error: nil,
            sortOrder: .active
        )
        observeState()
        observeNavigation()
        stateHolder.loadAnswers()
    }
    
    deinit {
        stateTask?.cancel()
        navigationTask?.cancel()
        scope.cancel()
    }
    
    func loadAnswers() {
        stateHolder.loadAnswers()
    }
    
    func retry() {
        stateHolder.retry()
    }
    
    func changeSortOrder(_ sortOrder: AnswerSortOrder) {
        stateHolder.changeSortOrder(sortOrder: sortOrder)
    }
    
    func clearError() {
        stateHolder.clearError()
    }
    
    func navigateBack() {
        stateHolder.navigateBack()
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
            for await _ in self.stateHolder.onNavigateBack {
                self.shouldNavigateBack = true
            }
        }
    }
}
