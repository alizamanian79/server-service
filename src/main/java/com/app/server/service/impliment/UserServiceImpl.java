package com.app.server.service.impliment;

import com.app.server.dto.request.RegisterRequestDto;
import com.app.server.dto.request.UpdateUserRequestDto;
import com.app.server.dto.response.CustomResponseDto;
import com.app.server.dto.response.RegisterResponseDto;
import com.app.server.exception.AppConflicException;
import com.app.server.exception.AppUnAuthorizedException;
import com.app.server.model.Role;
import com.app.server.model.User;
import com.app.server.repository.UserRepository;
import com.app.server.service.UserService;
import com.github.mfathi91.time.PersianDate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users;
    }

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
       User user = userRepository.findUserByUsername(username).orElseThrow(()->new AppUnAuthorizedException( "کاربر با این نام کاربری پیدا نشد" ,"لیست کاربران را مجدد برسی نمایید"  ));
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
        User existUser = findUserById(id);

        existUser.setUsername(req.getUsername());
        existUser.setPassword(passwordEncoder.encode(req.getPassword()));
        existUser.setRoles(existUser.getRoles());

        return userRepository.save(existUser);
    }

    @Override
    public User findUserById(Long id) {
        User user = userRepository.findUserById(id).orElseThrow(()->new AppUnAuthorizedException("کاربری با این ایدی  پیدا نشد","لیست کاربران را مجدد برسی نمایید"));
        return user;
    }

    @Transactional
    @Override
    public User changeUserRole(Long id, Set<Role> roles) {
        User existUser = findUserById(id);
        existUser.setRoles(roles);
        return userRepository.save(existUser);
    }

    @Override
    public Object deleteUserById(Long id) {
       User user =  findUserById(id);
       userRepository.delete(user);
        CustomResponseDto res = CustomResponseDto.builder()
                .message("کاربر با موفقیت حذف شد")
                .details("")
                .status(200)
                .timestamp(PersianDate.now())
        .build();
        return res;
    }


}
