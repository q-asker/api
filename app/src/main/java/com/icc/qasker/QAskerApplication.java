package com.icc.qasker;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@ConfigurationPropertiesScan("com.icc.qasker")
@EnableEncryptableProperties
@EnableScheduling
public class QAskerApplication {

  public static void main(String[] args) {
    SpringApplication.run(QAskerApplication.class, args);
  }
}
