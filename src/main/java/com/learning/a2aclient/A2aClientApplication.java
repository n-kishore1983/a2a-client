package com.learning.a2aclient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication(excludeName = "org.springframework.ai.vectorstore.chroma.autoconfigure.ChromaVectorStoreAutoConfiguration")
@ConfigurationPropertiesScan
public class A2aClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(A2aClientApplication.class, args);
    }

}
