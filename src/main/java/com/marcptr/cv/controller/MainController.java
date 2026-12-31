package com.marcptr.cv.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.marcptr.cv.dto.request.ContactRequest;

@Controller
public class MainController {
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("contactRequest", new ContactRequest());
        return "index";
    }
}
