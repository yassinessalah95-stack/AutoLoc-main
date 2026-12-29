package tn.esprit.autoloc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Active le support des methodes annotees @Scheduled (Atelier 8). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
