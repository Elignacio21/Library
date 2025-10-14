package com.github.Ignacio.my_Library_In_Spring.Service.interfaces;

import com.github.Ignacio.my_Library_In_Spring.DTOs.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.UserResponse;

import java.util.List;
import java.util.Map;

public interface UserServiceInterface {
    UserPublicResponse getUserById(Long id);
    List<UserPublicResponse> getAllUsers();

    UserPublicResponse post(UserRequest input);
    boolean deleteUserById(Long id);

    UserPublicResponse putUserById(Long id,UserRequest update);
    UserPublicResponse patchUserById(Long id, Map<String,Object> update);
}
