package com.app.server.controller;

import com.app.server.dto.request.UpdateUserRequestDto;
import com.app.server.dto.response.CustomResponseDto;
import com.app.server.dto.response.LoginResponseDto;
import com.app.server.model.User;
import com.app.server.service.JwtService;
import com.app.server.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Date;


@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PreAuthorize("#id == authentication.principal.id")
    @PutMapping("/{id}")
    public ResponseEntity<?> getCurrentUser(Authentication authentication,
                                            @PathVariable Long id,
                                            @RequestBody UpdateUserRequestDto user) {
        User changedUser = userService.updateUser(user,id);

        Authentication newAuth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(changedUser.getUsername(), user.getPassword())
        );


        String accessToken = jwtService.generateAccessToken(changedUser.getUsername(), authentication.getAuthorities());
        String refreshToken = jwtService.generateRefreshToken(changedUser.getUsername(), authentication.getAuthorities());


        LoginResponseDto response = LoginResponseDto.builder()
                .message("اطلاعات به موفقیت اپدیت شد")
                .access_token(accessToken)
                .refresh_token(refreshToken)
                .timestamp(new Date())
                .build();

        return ResponseEntity.ok(response);
    }


}
