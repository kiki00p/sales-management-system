package edu.zstu.service;

import edu.zstu.dto.LoginRequest;
import edu.zstu.dto.LoginResponse;
import edu.zstu.domain.Result;

public interface AuthService {
    Result<LoginResponse> login(LoginRequest request);
}