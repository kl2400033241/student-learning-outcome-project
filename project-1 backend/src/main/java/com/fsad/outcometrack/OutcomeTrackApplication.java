package com.fsad.outcometrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class OutcomeTrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(OutcomeTrackApplication.class, args);
    }
}
