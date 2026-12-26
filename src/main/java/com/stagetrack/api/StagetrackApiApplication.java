package com.stagetrack.api;

import com.stagetrack.api.config.StagetrackProprietes;
import com.stagetrack.api.offre.AdzunaProprietes;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({StagetrackProprietes.class, AdzunaProprietes.class})
public class StagetrackApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(StagetrackApiApplication.class, args);
	}

}
