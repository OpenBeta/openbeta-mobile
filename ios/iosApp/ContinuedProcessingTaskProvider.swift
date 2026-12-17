import BackgroundTasks
import Common
import Foundation

@available(iOS 26.0, *)
final class ContinuedProcessingTaskProvider: BackgroundWorkTaskProvider {
    private let fallback: BackgroundWorkTaskProvider
    private let lock = NSLock()
    private var registeredIdentifiers = Set<String>()
    private var pendingTasks = [String: ContinuedProcessingTask]()

    init(fallback: BackgroundWorkTaskProvider) {
        self.fallback = fallback
    }

    func begin(
        workId: String,
        title: String,
        onExpiration: @escaping () -> KotlinUnit
    ) -> BackgroundWorkTask {
        let identifier = "\(Bundle.main.bundleIdentifier ?? "io.openbeta").work.\(workId)"
        let task = ContinuedProcessingTask(onExpiration: onExpiration)
        lock.withLock {
            pendingTasks[identifier] = task
            if registeredIdentifiers.insert(identifier).inserted {
                BGTaskScheduler.shared.register(forTaskWithIdentifier: identifier, using: nil) { [weak self] systemTask in
                    self?.start(identifier: identifier, systemTask: systemTask)
                }
            }
        }

        let request = BGContinuedProcessingTaskRequest(identifier: identifier, title: title, subtitle: "")
        request.strategy = .fail
        do {
            try BGTaskScheduler.shared.submit(request)
            return task
        } catch {
            lock.withLock { _ = pendingTasks.removeValue(forKey: identifier) }
            return fallback.begin(workId: workId, title: title, onExpiration: onExpiration)
        }
    }

    private func start(identifier: String, systemTask: BGTask) {
        let task = lock.withLock { pendingTasks.removeValue(forKey: identifier) }
        guard let task, let systemTask = systemTask as? BGContinuedProcessingTask else {
            systemTask.setTaskCompleted(success: false)
            return
        }
        task.attach(systemTask)
    }
}

@available(iOS 26.0, *)
private final class ContinuedProcessingTask: BackgroundWorkTask {
    private let onExpiration: () -> KotlinUnit
    private let lock = NSLock()
    private var systemTask: BGContinuedProcessingTask?
    private var progress: (completed: Int64, total: Int64)?
    private var result: Bool?

    init(onExpiration: @escaping () -> KotlinUnit) {
        self.onExpiration = onExpiration
    }

    func attach(_ systemTask: BGContinuedProcessingTask) {
        systemTask.expirationHandler = { [weak self] in
            guard let self else { return }
            _ = self.onExpiration()
            self.end(success: false)
        }
        let (progress, result) = lock.withLock {
            self.systemTask = systemTask
            return (self.progress, self.result)
        }
        if let progress {
            apply(progress: progress, to: systemTask)
        }
        if let result {
            systemTask.setTaskCompleted(success: result)
        }
    }

    func updateProgress(completed: Int64, total: Int64) {
        let systemTask = lock.withLock {
            progress = (completed, total)
            return self.systemTask
        }
        if let systemTask {
            apply(progress: (completed, total), to: systemTask)
        }
    }

    func end(success: Bool) {
        let systemTask = lock.withLock { () -> BGContinuedProcessingTask? in
            guard result == nil else { return nil }
            result = success
            return self.systemTask
        }
        systemTask?.setTaskCompleted(success: success)
    }

    private func apply(progress: (completed: Int64, total: Int64), to systemTask: BGContinuedProcessingTask) {
        systemTask.progress.totalUnitCount = progress.total
        systemTask.progress.completedUnitCount = progress.completed
    }
}
