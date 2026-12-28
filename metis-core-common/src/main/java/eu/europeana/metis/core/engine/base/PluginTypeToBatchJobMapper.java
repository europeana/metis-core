package eu.europeana.metis.core.engine.base;

import eu.europeana.metis.core.workflow.plugins.ExecutablePluginType;
import eu.europeana.metis.core.workflow.plugins.PluginType;
import eu.europeana.metis.sandbox.common.batch.FullBatchJobType;
import java.util.Optional;
import org.jetbrains.annotations.UnknownNullability;

/**
 * Utility class for mapping plugin types to their corresponding full batch job types. This class provides a static method to
 * determine the appropriate {@link FullBatchJobType} based on the provided {@link PluginType}.
 */
public final class PluginTypeToBatchJobMapper {

  private PluginTypeToBatchJobMapper() {
  }

  /**
   * Maps a given {@link PluginType} to its corresponding {@link FullBatchJobType}. This method determines the appropriate job
   * type that aligns with the semantics of the provided plugin type. Certain plugin types may not yet be supported, in which case
   * this method returns {@code null}.
   *
   * @param executablePluginType the plugin type
   * @return the corresponding {@link FullBatchJobType} if a match is found; otherwise, {@code null}.
   */
  public static Optional<FullBatchJobType> map(@UnknownNullability ExecutablePluginType executablePluginType) {

    return Optional.ofNullable(
        switch (executablePluginType) {
          case HTTP_HARVEST -> FullBatchJobType.HARVEST_FILE;
          case OAIPMH_HARVEST -> FullBatchJobType.HARVEST_OAI;
          case DATASET_ADMINISTRATION -> FullBatchJobType.DATASET_ADMINISTRATION;
          case VALIDATION_EXTERNAL -> FullBatchJobType.VALIDATE_EXTERNAL;
          case VALIDATION_INTERNAL -> FullBatchJobType.VALIDATE_INTERNAL;
          case TRANSFORMATION_EXTERNAL -> FullBatchJobType.TRANSFORM_EXTERNAL;
          case TRANSFORMATION -> FullBatchJobType.TRANSFORM_INTERNAL;
          case NORMALIZATION -> FullBatchJobType.NORMALIZE;
          case ENRICHMENT -> FullBatchJobType.ENRICH;
          case MEDIA_PROCESS -> FullBatchJobType.MEDIA;
          case PREVIEW  -> FullBatchJobType.INDEX_PREVIEW;
          case PUBLISH, LINK_CHECKING, DEPUBLISH -> null;
        });
  }
}
