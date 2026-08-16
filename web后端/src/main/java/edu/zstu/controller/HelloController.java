package edu.zstu.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test") // 统一前缀，和前端代理对应
public class HelloController {

    @GetMapping("/hello")
    public String hello() {
        return "后端返回成功！我是数据";
    }
}