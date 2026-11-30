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
    
    init(
        questionId: Int32,
        initialQuestion: Question?,
        repository: QuestionRepository,
        getQuestionDetailUseCase: GetQuestionDetailUseCase,
        networkMonitor: NetworkMonitor
    ) {
        self.scope = ViewModelScope()
        self.stateHolder = DetailStateHolder(
            questionId: questionId,
            initialQuestion: initialQuestion,
            repository: repository,
            getQuestionDetailUseCase: getQuestionDetailUseCase,
            networkMonitor: networkMonitor,
            scope: scope
        )
        self.uiState = stateHolder.uiState.value
        observeState()
        observeNavigation()
        stateHolder.loadDetail()
    }
    
    deinit {
        stateTask?.cancel()
        navigationTask?.cancel()
        scope.cancel()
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
