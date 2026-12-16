package eu.europeana.metis.core.execution;

import eu.europeana.metis.core.engine.base.EngineTask;
import eu.europeana.metis.core.engine.base.EngineTaskClient;
import eu.europeana.metis.core.engine.base.EngineTaskSettings;
import eu.europeana.metis.core.engine.base.task.report.EngineTaskProgress;
import eu.europeana.metis.core.workflow.execution.SystemId;
import eu.europeana.metis.core.workflow.plugins.AbstractExecutablePlugin;
import eu.europeana.metis.core.workflow.plugins.ExecutionProgress;
import eu.europeana.metis.exception.ExternalTaskException;
import java.util.function.LongConsumer;
import lombok.extern.slf4j.Slf4j;

/**
 * Monitors and manages the execution of a task in a processing engine.
 *
 * @param <S> The type representing the task settings required for the engine tasks.
 * @param <T> The type representing the tasks to be managed by the engine.
 */
@Slf4j
public class EngineTaskMonitor<S extends EngineTaskSettings, T extends EngineTask> {

  private final AbstractExecutablePlugin<?> plugin;
  private final EngineTaskClient<S, T> engineTaskClient;

  /**
   * Constructor
   *
   * @param plugin The plugin instance to be monitored, of type {@link AbstractExecutablePlugin}.
   * @param engineTaskClient The engine task client for managing and interacting with engine tasks.
   */
  public EngineTaskMonitor(AbstractExecutablePlugin<?> plugin, EngineTaskClient<S, T> engineTaskClient) {
    this.plugin = plugin;
    this.engineTaskClient = engineTaskClient;
  }

  /**
   * Monitors and retrieves the progress of an external task associated with the plugin. Updates the execution progress based on
   * the retrieved task information.
   *
   * @return An instance of {@link EngineTaskProgress} containing the progress details of the external task.
   * @throws ExternalTaskException If an error occurs while interacting with the external resource.
   */
  public EngineTaskProgress monitor() throws ExternalTaskException {
    log.info("Requesting progress information for engineTaskId: {}", plugin.getEngineTaskId());
    EngineTaskProgress engineTaskProgress = engineTaskClient.getEngineTaskProgress(
        plugin.getTopologyName(), plugin.getEngineTaskId(), plugin.getPluginMetadata().getExecutablePluginType());
    log.info("Task information received for engineTaskId: {}", plugin.getEngineTaskId());
    updateExecutionProgress(engineTaskProgress);
    return engineTaskProgress;
  }

  void updateExecutionProgress(EngineTaskProgress engineTaskProgress) {
    ExecutionProgress executionProgress = plugin.getExecutionProgress();
    executionProgress.setStatus(engineTaskProgress.getEngineTaskState().name());
    updateCounter(engineTaskProgress.getExpectedRecords(), executionProgress::setExpectedRecords);
    updateCounter(engineTaskProgress.getProcessedRecords(), executionProgress::setProcessedRecords);
    updateCounter(engineTaskProgress.getSuccessRecords(), executionProgress::setSuccessRecords);
    updateCounter(engineTaskProgress.getFailRecords(), executionProgress::setFailRecords);
    updateCounter(engineTaskProgress.getWarningRecords(), executionProgress::setWarningRecords);
    updateCounter(engineTaskProgress.getDuplicateRecords(), executionProgress::setDuplicateRecords);
    updateCounter(engineTaskProgress.getUnchangedRecords(), executionProgress::setUnchangedRecords);
    updateCounter(engineTaskProgress.getExpectedDepublishRecords(), executionProgress::setExpectedDepublishRecords);
    updateCounter(engineTaskProgress.getSuccessDepublishRecords(), executionProgress::setSuccessDepublishRecords);
    updateCounter(engineTaskProgress.getFailDepublishRecords(), executionProgress::setFailDepublishRecords);
    updateCounter(engineTaskProgress.getProcessedDepublishRecords(), executionProgress::setProcessedDepublishRecords);
    executionProgress.recalculateProgressPercentage();
  }

  // Engine(ECloud) can report unavailable counters (e.g. warnings) as -1. Keep the last known count.
  private static void updateCounter(long engineCount, LongConsumer counterSetter) {
    if (engineCount >= 0) {
      counterSetter.accept(engineCount);
    }
  }

  /**
   * Cancels the execution of an external task associated with the plugin.
   *
   * @param cancelledById Identifier indicating who initiated the cancellation. Either a system identifier or a user identifier.
   * @throws ExternalTaskException If an error occurs while attempting to cancel the task.
   */
  public void cancel(String cancelledById) throws ExternalTaskException {
    log.info("Cancel execution for engineTaskId: {}", plugin.getEngineTaskId());
    String message = SystemId.SYSTEM_MINUTE_CAP_EXPIRE.name().equals(cancelledById) ? "Cancelled By System" : "Cancelled By User";
    engineTaskClient.cancelEngineTask(plugin.getTopologyName(), plugin.getEngineTaskId(), message,
        plugin.getPluginMetadata().getExecutablePluginType());
  }
}
