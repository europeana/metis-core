package eu.europeana.metis.core.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import eu.europeana.metis.core.engine.base.EngineTask;
import eu.europeana.metis.core.engine.base.EngineTaskClient;
import eu.europeana.metis.core.engine.base.EngineTaskSettings;
import eu.europeana.metis.core.engine.base.task.report.EngineTaskProgress;
import eu.europeana.metis.core.engine.base.task.report.EngineTaskState;
import eu.europeana.metis.core.workflow.plugins.ExecutionProgress;
import eu.europeana.metis.core.workflow.plugins.OaipmhHarvestPlugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TestEngineTaskMonitor {

  @Test
  @SuppressWarnings("unchecked")
  void updateExecutionProgressRecalculatesPercentageWithCurrentDepublishCounters() {
    OaipmhHarvestPlugin plugin = new OaipmhHarvestPlugin();
    plugin.getExecutionProgress().setExpectedDepublishRecords(9);
    plugin.getExecutionProgress().setProcessedDepublishRecords(2);

    EngineTaskProgress engineTaskProgress = new EngineTaskProgress();
    engineTaskProgress.setEngineTaskState(EngineTaskState.PROCESSED);
    engineTaskProgress.setExpectedRecords(1);
    engineTaskProgress.setProcessedRecords(1);
    engineTaskProgress.setExpectedDepublishRecords(9);
    engineTaskProgress.setProcessedDepublishRecords(9);

    EngineTaskClient<EngineTaskSettings, EngineTask> engineTaskClient = mock(EngineTaskClient.class);
    EngineTaskMonitor<EngineTaskSettings, EngineTask> engineTaskMonitor =
        new EngineTaskMonitor<>(plugin, engineTaskClient);

    engineTaskMonitor.updateExecutionProgress(engineTaskProgress);

    assertEquals(100, plugin.getExecutionProgress().getProgressPercentage());
  }

  @ParameterizedTest
  @CsvSource({"0, -1, 0", "7, -1, 7"})
  @SuppressWarnings("unchecked")
  void updatesOnlyNonNegativeCounters(long previousWarnings, long engineWarnings, long expectedWarnings) {
    OaipmhHarvestPlugin harvestPlugin = new OaipmhHarvestPlugin();
    ExecutionProgress executionProgress = harvestPlugin.getExecutionProgress();
    executionProgress.setWarningRecords(previousWarnings);
    executionProgress.setExpectedRecords(80);
    executionProgress.setProcessedDepublishRecords(10);

    EngineTaskProgress engineTaskProgress = new EngineTaskProgress();
    engineTaskProgress.setEngineTaskState(EngineTaskState.PROCESSED);
    engineTaskProgress.setWarningRecords(engineWarnings);
    engineTaskProgress.setExpectedRecords(-1);
    engineTaskProgress.setProcessedRecords(40);
    engineTaskProgress.setExpectedDepublishRecords(20);
    engineTaskProgress.setProcessedDepublishRecords(-2);

    EngineTaskClient<EngineTaskSettings, EngineTask> engineTaskClient = mock(EngineTaskClient.class);
    EngineTaskMonitor<EngineTaskSettings, EngineTask> engineTaskMonitor =
        new EngineTaskMonitor<>(harvestPlugin, engineTaskClient);

    engineTaskMonitor.updateExecutionProgress(engineTaskProgress);

    assertEquals(expectedWarnings, executionProgress.getWarningRecords());
    assertEquals(80, executionProgress.getExpectedRecords());
    assertEquals(40, executionProgress.getProcessedRecords());
    assertEquals(20, executionProgress.getExpectedDepublishRecords());
    assertEquals(10, executionProgress.getProcessedDepublishRecords());
    assertEquals(50, executionProgress.getProgressPercentage());
    assertEquals(EngineTaskState.PROCESSED.name(), executionProgress.getStatus());
  }
}
