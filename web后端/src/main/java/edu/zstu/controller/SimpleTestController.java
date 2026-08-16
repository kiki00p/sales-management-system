package edu.zstu.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimpleTestController {

    @GetMapping("/ping")
    public String ping() {
        return "后端跑起来啦！端口是对的！";
    }
}