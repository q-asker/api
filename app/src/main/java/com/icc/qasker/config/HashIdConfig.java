package com.icc.qasker.config;

import com.icc.qasker.config.properties.HashIdProperties;
import lombok.AllArgsConstructor;
import org.hashids.Hashids;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@AllArgsConstructor
public class HashIdConfig {

  private final HashIdProperties hashIdProperties;

  @Bean
  public Hashids hashids() {
    return new Hashids(hashIdProperties.getSalt(), hashIdProperties.getMinLength());
  }
}
