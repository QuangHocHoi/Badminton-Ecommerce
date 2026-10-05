package com.apexmotion.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.apexmotion.dto.request.LoginRequest;
import com.apexmotion.dto.request.RegisterRequest;
import com.apexmotion.dto.request.UpdateProfileRequest;
import com.apexmotion.dto.respone.AuthRespone;
import com.apexmotion.dto.respone.UserRespone;
import com.apexmotion.entity.User;
import com.apexmotion.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	private final AuthService authService;
	
	@PostMapping("/register")
	public ResponseEntity<UserRespone> register (
			@Valid
			@RequestBody
			RegisterRequest request	
			){
		UserRespone respone = authService.register(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(respone);
	}
	@PostMapping("/login")
	public ResponseEntity<AuthRespone> login (@Valid @RequestBody LoginRequest request) {
		AuthRespone respone = authService.login(request);
		return ResponseEntity.ok(respone);
	}
	@PostMapping("refresh")
	public ResponseEntity<AuthRespone> refresh (@RequestBody Map<String, String> request) {
		String refreshToken = request.get("refreshToken");
		AuthRespone respone = authService.refreshToken(refreshToken);
		return ResponseEntity.ok(respone);
	}
	@GetMapping("/me")
	public ResponseEntity<UserRespone> getProfile (@AuthenticationPrincipal User user) {
		UserRespone respone = authService.getProfile(user.getId());
		return ResponseEntity.ok(respone);
	}
	@PutMapping("/me")
	public ResponseEntity<UserRespone> updateProfile (@AuthenticationPrincipal User user, @Valid @RequestBody UpdateProfileRequest request) {
		UserRespone respone = authService.updateProfile(user.getId(), request);
		return ResponseEntity.ok(respone);
	}
	
}
