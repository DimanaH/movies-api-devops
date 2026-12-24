package com.devops.movies.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// ДЕМО: нарочно уязвим код за защитата. Да не се слива в master!
@RestController
public class DiagnosticsController {

    @GetMapping("/api/diagnostics/ping")
    public String ping(@RequestParam String host) throws IOException {
        Process process = new ProcessBuilder("sh", "-c", "ping -c 1 " + host).start();
        return new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }
}
