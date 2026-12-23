package eu.europeana.metis.core.service;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;

class RedisLocksTest {

  @Test
  void prefixesNamesBeforeRedissonCreatesFairLocks() {
    RedissonClient redissonClient = mock(RedissonClient.class);
    RedisLocks redisLocks = new RedisLocks(redissonClient, "metis-core-test");
    redisLocks.getFairLock("datasetCreationLock");
    verify(redissonClient).getFairLock("metis-core-test:datasetCreationLock");
  }

  @Test
  void preservesExistingNamesWithoutPrefix() {
    RedissonClient redissonClient = mock(RedissonClient.class);
    RedisLocks redisLocks = new RedisLocks(redissonClient, "");
    redisLocks.getFairLock("datasetCreationLock");
    verify(redissonClient).getFairLock("datasetCreationLock");
  }
}
