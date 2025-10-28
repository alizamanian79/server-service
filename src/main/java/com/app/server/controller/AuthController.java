package com.app.server.controller;

import com.app.server.dto.request.LoginRequestDto;
import com.app.server.dto.request.RegisterRequestDto;
import com.app.server.dto.response.LoginResponseDto;
import com.app.server.dto.response.RegisterResponseDto;
import com.app.server.exception.AppUnAuthorizedException;
import com.app.server.exception.ErrorResponse;
import com.app.server.model.User;
import com.app.server.service.UserService;
import com.app.server.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequestDto req) {
        RegisterResponseDto user = userService.registerUser(req);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequestDto req) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
            );

            String access_token = jwtService.generateAccessToken(req.getUsername(), authentication.getAuthorities());
            String refresh_token = "";
            if (req.isRefresh_token()) {
                refresh_token = jwtService.generateRefreshToken(req.getUsername(), authentication.getAuthorities());
            }

            LoginResponseDto response = LoginResponseDto.builder()
                    .message("هویت شما تایید شد")
                    .access_token(access_token)
                    .refresh_token(refresh_token)
                    .timestamp(new Date())
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            throw new AppUnAuthorizedException("نام کاربری یا رمز عبور اشتباه است");
        }
    }


}
