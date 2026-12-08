
package org.example.ems.Config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI employeeManagementAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Employee Management System API")
                        .description(
                                "REST APIs for managing employees. " +
                                        "Includes employee creation, deletion, " +
                                        "updating and searching."
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("EMS Developer")
                        )
                );
    }
}
