package com.szq.securityanalysis.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 配置
 * 访问地址: http://localhost:8081/SecurityAnalysis/swagger-ui.html
 * 或者: http://localhost:8081/SecurityAnalysis/swagger-ui/index.html
 * 
 * @Author szq
 * @Date 2024/04/23
 * @Version 1.0.0
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("证券分析 API")
                        .description("证券分析系统 API 文档")
                        .version("V1.0")
                        .contact(new Contact()
                                .name("苏中秋")
                                .email("1300853631@qq.com")
                                .url("http://sxxxx.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://www.apache.org/licenses/LICENSE-2.0")));
    }
}
