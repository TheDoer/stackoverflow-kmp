import Foundation
import Shared

@MainActor
class SearchViewModel: ObservableObject {
    @Published private(set) var uiState: SearchUiState = SearchUiState.companion.Initial
    
    private let stateMachine: SearchStateMachine
    private let scope: ViewModelScope
    private var stateTask: Task<Void, Never>?
    
    init(searchQuestionsUseCase: SearchQuestionsUseCase, networkMonitor: NetworkMonitor) {
        self.scope = ViewModelScope()
        self.stateMachine = SearchStateMachine(
            searchQuestionsUseCase: searchQuestionsUseCase,
            networkMonitor: networkMonitor,
            scope: scope
        )
        observeState()
    }
    
    deinit {
        stateTask?.cancel()
        scope.cancel()
    }
    
    func onIntent(intent: SearchIntent) {
        stateMachine.onIntent(intent: intent)
    }
    
    func observeEffects(handler: @escaping (SearchEffect) -> Void) async {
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
