package com.apexmotion.dto.respone;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRespone {
	private String accessToken;
	private String refreshToken;
	private UserRespone user;   // ← DTO, KHÔNG phải Entity User
}
