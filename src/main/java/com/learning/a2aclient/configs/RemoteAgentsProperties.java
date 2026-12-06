package com.learning.a2aclient.configs;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Objects;

@ConfigurationProperties(prefix = "remote.agents")
public record RemoteAgentsProperties(List<String> urls) {
    public RemoteAgentsProperties {
        Objects.requireNonNull(urls, "remote.agents.urls must be configured");
    }
}
