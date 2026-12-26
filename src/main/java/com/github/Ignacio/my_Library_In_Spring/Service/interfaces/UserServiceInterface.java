package com.github.Ignacio.my_Library_In_Spring.Service.interfaces;

import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserPatchRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.user.UserRequest;

import java.util.List;

/**
 * Interface for User Service defining user-related operations.
 */
public interface UserServiceInterface {
    UserPublicResponse getUserById(Long id);
    List<UserPublicResponse> getAllUsers();

    UserPublicResponse post(UserRequest input);
    boolean deleteUserById(Long id);

    UserPublicResponse putUserById(Long id,UserRequest update);
    UserPublicResponse patchUserById(Long id, UserPatchRequest update);
}
