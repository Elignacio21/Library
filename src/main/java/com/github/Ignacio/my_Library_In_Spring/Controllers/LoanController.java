package com.github.Ignacio.my_Library_In_Spring.Controllers;

import com.github.Ignacio.my_Library_In_Spring.DTOs.LoanRequest;
import com.github.Ignacio.my_Library_In_Spring.DTOs.LoanResponse;
import com.github.Ignacio.my_Library_In_Spring.DTOs.MultipleLoanRequest;
import com.github.Ignacio.my_Library_In_Spring.Service.LoanService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loan")
public class LoanController {

    @Autowired
    private LoanService service;

    @PostMapping("/post")
    public ResponseEntity<?> post(@RequestBody @Valid LoanRequest request) throws IllegalAccessException {
        LoanResponse result = service.createLoan(request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/multipleLoan")
    public ResponseEntity<List<LoanResponse>> multipleLoan(@RequestBody @Valid MultipleLoanRequest request){
        List<LoanResponse> result = service.createMultipleLoans(request);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/return/{id}")
    public ResponseEntity<LoanResponse> returnLoan(@PathVariable Long id){
        LoanResponse result = service.returnLoan(id);
        return  ResponseEntity.ok(result);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<?> get(@PathVariable Long id){
        LoanResponse result = service.getLoanById(id);
        return ResponseEntity.ok(result);
    }
}
