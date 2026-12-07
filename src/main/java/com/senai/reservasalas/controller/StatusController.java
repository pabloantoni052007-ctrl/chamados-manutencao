package com.senai.reservasalas.controller;

import com.senai.reservasalas.dto.StatusResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/status")
public class StatusController {

    @GetMapping
    public StatusResponse status() {
        return new StatusResponse("online");
    }
}
