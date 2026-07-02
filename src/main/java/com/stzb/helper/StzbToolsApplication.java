package com.stzb.helper;

import com.stzb.helper.npcap.NpcapService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class StzbToolsApplication {

    public static void main(String[] args) {
        SpringApplication.run(StzbToolsApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(NpcapService npcapService) {
        return args -> {
            npcapService.startCapture();
        };
    }
}