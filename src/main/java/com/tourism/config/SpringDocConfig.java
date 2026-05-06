package com.tourism.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("个性化旅游系统 API 文档")
                        .version("1.0.0")
                        .description("基于 Spring Boot 的个性化旅游系统后端接口文档")
                        .contact(new Contact().name("开发者"))
                        .license(new License().name("Apache 2.0")));
    }
}
