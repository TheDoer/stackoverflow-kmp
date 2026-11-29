import Foundation
import Shared

class ViewModelScope: Kotlinx_coroutines_coreCoroutineScope {
    private let dispatcher = Dispatchers.shared.Main
    private let job = JobKt.Job(parent: nil)
    
    var coroutineContext: Kotlinx_coroutines_coreCoroutineContext {
        return dispatcher.plus(context: job)
    }
    
    func cancel() {
        job.cancel(cause: nil)
    }
}
