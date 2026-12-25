package com.devops.movies.controller;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DiagnosticsController {

    // Само тези имена са разрешени. Всичко друго се отказва.
    private static final Map<String, String> ALLOWED_HOSTS = Map.of(
            "local", "localhost",
            "github", "github.com");

    @GetMapping("/api/diagnostics/ping")
    public String ping(@RequestParam String host) throws UnknownHostException {
        String address = ALLOWED_HOSTS.get(host);
        if (address == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Непознат адрес");
        }
        return address + " -> " + InetAddress.getByName(address).getHostAddress();
    }
}
