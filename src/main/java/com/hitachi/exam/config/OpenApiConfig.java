package com.hitachi.exam.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SmartPark Parking Management API",
                version = "v1",
                description = "REST API for registering parking lots and vehicles, checking vehicles in and out, and viewing parking occupancy.",
                license = @License(name = "Assessment project")
        ),
        servers = @Server(url = "/", description = "Current server")
)
public class OpenApiConfig {
}
