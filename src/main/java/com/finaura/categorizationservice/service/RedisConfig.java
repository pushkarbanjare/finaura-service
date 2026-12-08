package com.finaura.categorizationservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.Jedis;

@Component
public class RedisConfig {

    @Value("${spring.data.redis.host}")
    private String host;

    @Value("${spring.data.redis.port}")
    private int port;

    @Value("${spring.data.redis.password}")
    private String password;

    @Value("${redis.ssl.enabled}")
    private boolean sslEnabled;

    public Jedis createClient() {
        DefaultJedisClientConfig config = DefaultJedisClientConfig.builder().password(password).ssl(sslEnabled).build();
        return new Jedis(host, port, config);
    }
}