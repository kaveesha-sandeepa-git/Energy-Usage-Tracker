package com.EnergyTracker.device_service.Config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI deviceServiceOpenAPI() {
        return new OpenAPI()
                .info(new io.swagger.v3.oas.models.info.Info()
                        .title("device Service")
                        .description("device Service Api for home energy-tracker")
                        .contact(getContact())
                        .license(getLicense())
                        .version("1.0.0"));
    }

    private static Contact getContact() {
        Contact contact = new Contact();
        contact.setUrl("uri goes here");
        contact.setEmail("email");
        return contact;
    }

    private static License getLicense() {
        License license = new License();
        license.setName("name");
        license.setUrl("uri goes here");
        return license;
    }
//do this to all the services
}
