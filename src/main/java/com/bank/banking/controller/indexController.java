package com.bank.banking.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

@RestController
@RequestMapping("/")
public class indexController {

    @GetMapping(value = {"/api-docs","/api-doc"})
    public RedirectView  apiDocs(){
        return new RedirectView("/swagger-ui/index.html");
    }

}
