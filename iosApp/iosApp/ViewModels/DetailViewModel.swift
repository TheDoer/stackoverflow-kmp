import Foundation
import Shared

@MainActor
class DetailViewModel: ObservableObject {
    @Published private(set) var uiState: DetailUiState
    
    private let stateMachine: DetailStateMachine
    private let scope: ViewModelScope
    private var stateTask: Task<Void, Never>?
    
    init(question: Question, getQuestionDetailUseCase: GetQuestionDetailUseCase, networkMonitor: NetworkMonitor) {
        self.scope = ViewModelScope()
        self.stateMachine = DetailStateMachine(
            question: question,
            getQuestionDetailUseCase: getQuestionDetailUseCase,
            networkMonitor: networkMonitor,
            scope: scope
        )
        self.uiState = DetailUiState.companion.initial(question: question)
        observeState()
        stateMachine.onIntent(intent: DetailIntent.LoadAnswers())
    }
    
    deinit {
        stateTask?.cancel()
        scope.cancel()
    }
    
    func onIntent(intent: DetailIntent) {
        stateMachine.onIntent(intent: intent)
    }
    
    func observeEffects(handler: @escaping (DetailEffect) -> Void) async {
        for await effect in stateMachine.effects {
            handler(effect)
        }
    }
    
    private func observeState() {
        stateTask = Task { [weak self] in
            guard let self = self else { return }
            for await newState in self.stateMachine.uiState {
                self.uiState = newState
            }
        }
    }
}
