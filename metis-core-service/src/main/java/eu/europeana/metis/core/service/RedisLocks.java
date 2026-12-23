package eu.europeana.metis.core.service;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

/**
 * Namespaces fair locks and their associated queues within a shared Redis deployment.
 */
public final class RedisLocks {

  private final RedissonClient redissonClient;
  private final String prefix;

  public RedisLocks(RedissonClient redissonClient, String keyPrefix) {
    this.redissonClient = redissonClient;
    this.prefix = keyPrefix.isBlank() ? "" : keyPrefix + ":";
  }

  RLock getFairLock(String lockName) {
    return redissonClient.getFairLock(prefix + lockName);
  }
}
