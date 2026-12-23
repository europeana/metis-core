package eu.europeana.metis.core.rest.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import eu.europeana.metis.common.config.properties.redis.RedisConfigurationProperties;
import eu.europeana.metis.common.config.properties.redis.RedissonConfigurationProperties;
import java.net.MalformedURLException;
import org.junit.jupiter.api.Test;
import org.redisson.config.SingleServerConfig;

class RedisConfigTest {

  @Test
  void enablesEndpointIdentificationByDefaultAndAllowsExplicitOptOut() throws MalformedURLException {
    RedisConfigurationProperties redisProperties = new RedisConfigurationProperties();
    redisProperties.setHost("localhost");
    redisProperties.setPort("6379");
    redisProperties.setEnableSsl(true);
    redisProperties.setRedisson(new RedissonConfigurationProperties());
    RedisConfig redisConfig = new RedisConfig();

    assertTrue(redisConfig.buildConfig(null, redisProperties).useSingleServer().isSslEnableEndpointIdentification());

    redisProperties.setEnableSslEndpointIdentification(false);
    SingleServerConfig singleServerConfig = redisConfig.buildConfig(null, redisProperties).useSingleServer();
    assertFalse(singleServerConfig.isSslEnableEndpointIdentification());
    assertTrue(singleServerConfig.getAddress().startsWith("rediss://"));
  }
}
