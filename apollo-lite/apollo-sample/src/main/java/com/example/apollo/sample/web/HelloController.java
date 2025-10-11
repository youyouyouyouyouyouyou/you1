package com.example.apollo.sample.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @Value("${hello.message:hello-default}")
    private String message;

    @GetMapping("/hello")
    public String hello() {
        return message;
    }
}
