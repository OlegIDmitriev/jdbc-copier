package com.dmitriev.i.oleg;


import com.dmitriev.i.oleg.service.CopyService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan("com.dmitriev.i.oleg.config.properties")
public class Main {
    static void main(String[] args) {
        var context = SpringApplication.run(Main.class, args);
        var copyService = context.getBean(CopyService.class);
        copyService.start();
    }
}
