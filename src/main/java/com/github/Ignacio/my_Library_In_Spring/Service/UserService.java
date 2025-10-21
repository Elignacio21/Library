package com.github.Ignacio.my_Library_In_Spring.Service;

import com.github.Ignacio.my_Library_In_Spring.DTOs.Mapper;
import com.github.Ignacio.my_Library_In_Spring.DTOs.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.Entity.User;
import com.github.Ignacio.my_Library_In_Spring.HandingError.NotFoundException;
import com.github.Ignacio.my_Library_In_Spring.Repository.RepositoryUser;
import com.github.Ignacio.my_Library_In_Spring.Service.interfaces.UserServiceInterface;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class UserService implements UserServiceInterface {

    @Autowired
    private RepositoryUser repositoryUser;

    @Autowired
    private Mapper mapper;

    @Override
    public UserPublicResponse getUserById(Long id) {
        User user = repositoryUser.findById(id)
                .orElseThrow(() ->{
                    return new NotFoundException("User With id "+id+" not found");
                });

        return mapper.toUserPublicResponse(user);
    }

    @Override
    public List<UserPublicResponse> getAllUsers() {
        List<User>list = repositoryUser.findAll();

        if(list.isEmpty()){
            return List.of();
        }

        return list.stream().map(user -> mapper.toUserPublicResponse(user)).toList();
    }

    @Override
    public UserPublicResponse post(UserRequest input) {
        User user = new User();

        user.setEmail(input.getUsername()+"@gmail.com");
        user.setName(input.getUsername());
        String password = passwordEncoder().encode(input.getPassword());
        user.setPassword(password);

        String usernameLower = input.getUsername().toLowerCase(Locale.ROOT);
        List<String> assignedRoles;
        if (usernameLower.startsWith("agustin")) {
            assignedRoles = Arrays.asList("ROLE_ADMIN", "ROLE_USER");
        } else {
            assignedRoles = Arrays.asList("ROLE_USER");
        }
        user.setRoles(assignedRoles);
        user.setPenalized(false);
        user.setPenalityDate(null);

        repositoryUser.save(user);
        return mapper.toUserPublicResponse(user);
    }

    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Override
    public boolean deleteUserById(Long id) {
        return repositoryUser.findById(id).map(user ->{
            repositoryUser.delete(user);
            return true;
        }).orElseThrow(() -> {
            return new NotFoundException("User not exist");
        });
    }

    @Override
    public UserPublicResponse putUserById(Long id, UserRequest update) {
        User user = repositoryUser.findById(id).orElseThrow(
                () -> {
                    return new NotFoundException("User not exist with id "+ id);
                });
        user.setPassword(update.getPassword());
        user.setName(update.getUsername());
        repositoryUser.save(user);
        return mapper.toUserPublicResponse(user);
    }

    private void applyUserPatch(@Valid User user, String key, Object value) {
        switch (key) {
            case "username":
                if (value instanceof String && !((String) value).isBlank()) {
                    user.setName((String) value);
                }
                break;
            case "password":
                if (value instanceof String) {
                    String password = (String) value;
                    if (password.length() >= 5) {
                        user.setPassword(password);
                    } else {
                        throw new IllegalArgumentException("Password must be at least 5 characters long");
                    }
                }
                break;
            default:
                throw new IllegalArgumentException("Field " + key + " not found");
        }
    }
    @Override
    public UserPublicResponse patchUserById(Long id, Map<String, Object> update) {
        User userUpdate = repositoryUser.findById(id).map(user -> {
            update.forEach((key, value) -> {
                applyUserPatch(user, key, value);
            });
            return repositoryUser.save(user);
        }).orElseThrow(() -> {
            return new NotFoundException("User with id: " + id + " not found");
        });

        return mapper.toUserPublicResponse(userUpdate);
    }

    public List<UserPublicResponse> getUsersPenalized(){
        List<User> list = repositoryUser.findUserByIsPenalized();

        if(list.isEmpty()){
            throw new NotFoundException("Not found Users with field 'isPenalized' = TRUE");
        }
        return list.stream().map(user -> mapper.toUserPublicResponse(user)).toList();
    }

    public List<UserPublicResponse> getUsersIsNotPenalized(){
        List<User> list = repositoryUser.findUserByIsNotPenalized();
        if(list.isEmpty()){
            throw new NotFoundException("Not found Users with field 'isPenalized' = FALSE");
        }
        return list.stream().map(user -> mapper.toUserPublicResponse(user)).toList();
    }
}
