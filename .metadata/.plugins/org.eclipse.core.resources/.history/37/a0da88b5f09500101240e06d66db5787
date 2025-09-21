package com.lms.demo.controller;

import com.lms.demo.dto.BorrowRequest;
import com.lms.demo.dto.BorrowResponse;
import com.lms.demo.dto.ReturnRequest;
import com.lms.demo.service.BorrowService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    public ResponseEntity<BorrowResponse> borrowBook(@Valid @RequestBody BorrowRequest req,
                                                     @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(borrowService.borrowBook(req, userDetails.getUsername()));
    }

    @PostMapping("/return")
    public ResponseEntity<BorrowResponse> returnBook(@Valid @RequestBody ReturnRequest req,
                                                     @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(borrowService.returnBook(req, userDetails.getUsername()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<BorrowResponse>> history(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(borrowService.history(userDetails.getUsername()));
    }

    @GetMapping("/active")
    public ResponseEntity<List<BorrowResponse>> activeBorrows(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(borrowService.activeBorrows(userDetails.getUsername()));
    }
}
