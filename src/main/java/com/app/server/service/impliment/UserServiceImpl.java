package com.app.server.service.impliment;

import com.app.server.dto.request.LoginRequestDto;
import com.app.server.dto.request.RegisterRequestDto;
import com.app.server.dto.request.UpdateUserRequestDto;
import com.app.server.dto.response.CustomResponseDto;
import com.app.server.dto.response.RegisterResponseDto;
import com.app.server.exception.AppConflicException;
import com.app.server.model.Role;
import com.app.server.model.User;
import com.app.server.repository.UserRepository;
import com.app.server.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public RegisterResponseDto registerUser(RegisterRequestDto req) {
        // Check existing username
        Boolean existUser = existUserByUsername(req.getUsername());
        if (existUser) {
            throw new AppConflicException("کاربر با این نام کاربری وجود دارد");
        }
        // Register user
        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .roles(Set.of(Role.USER))
                .build();
        userRepository.save(user);
        RegisterResponseDto registerResponseDto= RegisterResponseDto.builder()
                .message("کاربر با نام"+"\s"+user.getUsername()+"\s"+"با موفقیت ایجاد شد")
                .status(HttpStatus.CREATED.value())
                .details("خوش امدید")
                .timestamp(new Date())
                .build();
        return registerResponseDto;
    }

    @Override
    public User findUserByUsername(String username) {
       User user = userRepository.findUserByUsername(username).orElseThrow(()->new UsernameNotFoundException("not found"));
       return user;
    }

    @Override
    public Boolean existUserByUsername(String username) {
        Optional<User> user = userRepository.findUserByUsername(username);
        if (user.isPresent()) {
            return true;
        }
        return false;
    }



    @Override
    @Transactional
    public User updateUser(UpdateUserRequestDto req, Long id) {
        User existUser = userRepository.findUserById(id)
                .orElseThrow(()->new UsernameNotFoundException("not found"));

        existUser.setUsername(req.getUsername());
        existUser.setPassword(passwordEncoder.encode(req.getPassword()));
        existUser.setRoles(existUser.getRoles());

        return userRepository.save(existUser);
    }




}
