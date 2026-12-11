
package com.healthdekho.auth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SpaForwardConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {

        // Forward the root URL to the React application
        registry.addViewController("/")
                .setViewName("forward:/index.html");

        // Public React login page
        registry.addViewController("/login")
                .setViewName("forward:/index.html");

        // Protected React customer pages
        registry.addViewController("/dashboard")
                .setViewName("forward:/index.html");

        registry.addViewController("/products")
                .setViewName("forward:/index.html");

        registry.addViewController("/recommendations")
                .setViewName("forward:/index.html");

        registry.addViewController("/register")
                .setViewName("forward:/index.html");

        registry.addViewController("/payments")
                .setViewName("forward:/index.html");

        registry.addViewController("/policy-search")
                .setViewName("forward:/index.html");
    }
}
