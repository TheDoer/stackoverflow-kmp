import Foundation
import Shared

@MainActor
class DetailViewModel: ObservableObject {
    @Published private(set) var state: DetailState
    
    private let stateMachine: DetailStateMachine
    private var stateTask: Task<Void, Never>?
    
    init(question: Question, getQuestionDetailUseCase: GetQuestionDetailUseCase, networkMonitor: NetworkMonitor) {
        let scope = ViewModelScope()
        self.stateMachine = DetailStateMachine(
            question: question,
            getQuestionDetailUseCase: getQuestionDetailUseCase,
            networkMonitor: networkMonitor,
            scope: scope
        )
        self.state = DetailState.companion.initial(question: question)
        observeState()
        stateMachine.onIntent(intent: DetailIntent.LoadAnswers())
    }
    
    deinit {
        stateTask?.cancel()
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
            for await newState in self.stateMachine.state {
                self.state = newState
            }
        }
    }
}
