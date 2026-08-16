package edu.zstu.controller;

import edu.zstu.dto.LoginRequest;
import edu.zstu.dto.LoginResponse;
import edu.zstu.domain.Result;
import edu.zstu.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}