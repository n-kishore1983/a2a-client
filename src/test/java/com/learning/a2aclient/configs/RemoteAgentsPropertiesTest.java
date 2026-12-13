package com.learning.a2aclient.configs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;

class RemoteAgentsPropertiesTest {

    @Test
    void bindsAgentUrlsFromApplicationYaml() throws IOException {
        var sources = new YamlPropertySourceLoader()
                .load("application", new ClassPathResource("application.yaml"));

        new ApplicationContextRunner()
                .withUserConfiguration(TestConfiguration.class)
                .withInitializer(context -> sources.forEach(
                        source -> context.getEnvironment().getPropertySources().addLast(source)))
                .run(context -> assertThat(context.getBean(RemoteAgentsProperties.class).urls())
                        .containsExactly(
                                "http://localhost:8086/payment-agent/a2a/",
                                "http://localhost:8084/flight-search-agent/a2a/",
                                "http://localhost:8085/car-search-agent/a2a/"));
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(RemoteAgentsProperties.class)
    static class TestConfiguration {
    }
}
