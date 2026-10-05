package com.apexmotion.service;

import com.apexmotion.exception.BadRequestException;
import com.apexmotion.exception.ResourceNotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.apexmotion.dto.request.LoginRequest;
import com.apexmotion.dto.request.RegisterRequest;
import com.apexmotion.dto.request.UpdateProfileRequest;
import com.apexmotion.dto.respone.AuthRespone;
import com.apexmotion.dto.respone.UserRespone;
import com.apexmotion.entity.Role;
import com.apexmotion.entity.User;
import com.apexmotion.mapper.UserMapper;
import com.apexmotion.repository.UserRepository;
import com.apexmotion.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;  // ← JwtTokenProvider, KHÔNG phải JwtAuthenticationFilter
	private final UserMapper userMapper;

	// ===== ĐĂNG KÝ =====
	public UserRespone register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new BadRequestException("Email da duoc dang ky");
		}
		User user = User.builder()
				.fullName(request.getFullName())
				.email(request.getEmail())
				.passwordHash(passwordEncoder.encode(request.getPassword()))
				.phone(request.getPhone())
				.role(Role.CUSTOMER)
				.isActive(true)
				.build();
		User savedUser = userRepository.save(user);
		return userMapper.toRespone(savedUser);
	}

	// ===== ĐĂNG NHẬP =====
	public AuthRespone login(LoginRequest request) {
		// 1. Tìm user bằng email
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new BadRequestException("Email hoac mat khau khong dung"));

		// 2. Kiểm tra password
		if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
			throw new BadRequestException("Email hoac mat khau khong dung");
		}

		// 3. Kiểm tra account còn active không
		if (!user.isActive()) {
			throw new BadRequestException("Tai khoan da bi khoa");
		}

		// 4. Tạo JWT tokens
		String acessToken = jwtTokenProvider.generateAccessToken(user);
		String refreshToken = jwtTokenProvider.generateRefreshToken(user);

		// 5. Trả về tokens + user info (dùng DTO, KHÔNG trả Entity)
		return AuthRespone.builder()
				.accessToken(acessToken)
				.refreshToken(refreshToken)
				.user(userMapper.toRespone(user))
				.build();
	}
	public AuthRespone refreshToken (String refreshToken) {
		if (!jwtTokenProvider.validateToken(refreshToken)) {
			throw new BadRequestException("Refresh Token khong hop le hoac da het han");
		}
		
		Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User khong ton tai"));
		String newAcessToken = jwtTokenProvider.generateAccessToken(user);
		
		return AuthRespone.builder()
				.accessToken(newAcessToken)
				.refreshToken(refreshToken)
				.user(userMapper.toRespone(user))
				.build();
	}
	// ===== XEM THÔNG TIN CÁ NHÂN =====
	public UserRespone getProfile(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User khong ton tai"));
		return userMapper.toRespone(user);
	}

	// ===== CẬP NHẬT THÔNG TIN =====
	public UserRespone updateProfile(Long userId, UpdateProfileRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User khong ton tai"));
		if (request.getFullName() != null) user.setFullName(request.getFullName());
		if (request.getPhone() != null) user.setPhone(request.getPhone());
		if (request.getAvatar_url() != null) user.setAvatarUrl(request.getAvatar_url());
		return userMapper.toRespone(userRepository.save(user));
	}
}
