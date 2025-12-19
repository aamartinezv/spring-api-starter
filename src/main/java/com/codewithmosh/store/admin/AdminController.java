package com.codewithmosh.store.admin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//Can be accessed only by authenticated user with Admin authorization
@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/hello")
    public String adminHome() {
        return "Admin Home";
    }
}
