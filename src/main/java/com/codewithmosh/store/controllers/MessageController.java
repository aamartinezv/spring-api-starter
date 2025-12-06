package com.codewithmosh.store.controllers;

import com.codewithmosh.store.entities.Message;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageController {
    @RequestMapping("/data")
    public String getData() {
        return "Hello API";
    }

    //Object like Message are automatically converted to JSON but not the String above.
    @RequestMapping("/data/message")
    public Message getMessage() {
        return new Message("API");
    }
}
