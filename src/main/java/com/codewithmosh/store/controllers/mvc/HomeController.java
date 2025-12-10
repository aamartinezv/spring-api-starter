package com.codewithmosh.store.controllers.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

//MVC IS NOT USED BY THE APP, JUST AN EXAMPLE
@Controller
public class HomeController {

    @RequestMapping(value = "/", method = RequestMethod.GET)
    public String index() {
        return "index";
    }

    @RequestMapping(value = "/wlc", method = RequestMethod.GET)
    //The Model is a bag of data that you send to the HTML page (key = "name", value = "eeh")
    public String welcome(Model model) {
        model.addAttribute("name", "eeh");
        return "welcome";
    }

    @RequestMapping(value = "/wlc/{name}", method = RequestMethod.GET)
    public String welcome(@PathVariable String name,  Model model) {
        model.addAttribute("name", name);
        return "welcome";
    }
}
