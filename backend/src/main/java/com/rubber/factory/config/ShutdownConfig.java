package com.rubber.factory.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ShutdownConfig {

    private final ConfigurableApplicationContext context;

    @GetMapping("/api/shutdown")
    public String shutdown() {
        log.info("Shutdown request received, stopping application...");
        new Thread(() -> SpringApplication.exit(context, () -> 0)).start();
        return "系统正在关闭...";
    }
}
