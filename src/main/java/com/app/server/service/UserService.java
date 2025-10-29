package com.app.server.service;

import com.app.server.dto.request.LoginRequestDto;
import com.app.server.dto.request.RegisterRequestDto;
import com.app.server.dto.request.UpdateUserRequestDto;
import com.app.server.dto.response.CustomResponseDto;
import com.app.server.dto.response.RegisterResponseDto;
import com.app.server.model.User;

public interface UserService {

    RegisterResponseDto registerUser(RegisterRequestDto req);
    User findUserByUsername(String username);
    Boolean existUserByUsername(String username);
    User updateUser(UpdateUserRequestDto req , Long id);
}
