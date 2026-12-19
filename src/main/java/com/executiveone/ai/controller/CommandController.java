package com.executiveone.ai.controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@CrossOrigin(origins = {
    "http://localhost:3000",
    "http://localhost:5500",
    "http://127.0.0.1:5500"
})
public class CommandController {

    @GetMapping
    public String getDashboard() {

        return "Welcome to ExecutiveOne AI Dashboard! "
             + "Your application is running successfully.";
    }
}
