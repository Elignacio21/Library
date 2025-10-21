package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.Service.LoanService;
import com.github.Ignacio.my_Library_In_Spring.Service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService service;

    @Autowired
    private LoanService loanService;

    @GetMapping
    public ResponseEntity<?> getAllUsers(){
        List<UserPublicResponse> list = service.getAllUsers();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id){
        UserPublicResponse user = service.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/isPenalized")
    public ResponseEntity<List<UserPublicResponse>> getUserPenalized(){
        List<UserPublicResponse> response = service.getUsersPenalized();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/isNotPenalized")
    public ResponseEntity<List<UserPublicResponse>> getUserNotPenalized(){
        List<UserPublicResponse> response = service.getUsersIsNotPenalized();
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<?> postUser(@RequestBody @Valid UserRequest request){
        UserPublicResponse user = service.post(request);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patchUser(@PathVariable Long id,@RequestBody Map<String,Object> request){
        UserPublicResponse user = service.patchUserById(id,request);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> putUser(@PathVariable Long id,@RequestBody @Valid UserRequest request){
        UserPublicResponse user = service.putUserById(id,request);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id){
        boolean result = service.deleteUserById(id);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/penalize/{id}")
    public ResponseEntity<?> apply(@PathVariable Long id){
        loanService.applyPenalty(id, LocalDateTime.now().plusDays(30));

        return ResponseEntity.ok(true);
    }
}
