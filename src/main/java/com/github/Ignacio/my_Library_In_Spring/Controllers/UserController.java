package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.UserPublicResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.UserRequest;
import com.github.Ignacio.my_Library_In_Spring.Service.LoanService;
import com.github.Ignacio.my_Library_In_Spring.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService service;

    @Autowired
    private LoanService loanService;

    @GetMapping("/all")
    public ResponseEntity<?> getAllUsers(){
        List<UserPublicResponse> list = service.getAllUsers();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id){
        UserPublicResponse user = service.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/post")
    public ResponseEntity<?> postUser(@RequestBody @Valid UserRequest request){
        UserPublicResponse user = service.post(request);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/patch/{id}")
    public ResponseEntity<?> patchUser(@PathVariable Long id,@RequestBody Map<String,Object> request){
        UserPublicResponse user = service.patchUserById(id,request);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/put/{id}")
    public ResponseEntity<?> putUser(@PathVariable Long id,@RequestBody @Valid UserRequest request){
        UserPublicResponse user = service.putUserById(id,request);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Long id){
        boolean result = service.deleteUserById(id);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/applyPenalty/{id}")
    public ResponseEntity<?> apply(@PathVariable Long id){
        loanService.applyPenalty(id, LocalDateTime.now().plusDays(30));

        return ResponseEntity.ok(true);
    }
}
