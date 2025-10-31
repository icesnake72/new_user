package com.example.user.controller;

import com.example.user.dto.UserApiResponse;
import com.example.user.dto.UserDTO;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

  @GetMapping("")
  public ResponseEntity<UserApiResponse<String>> test(HttpSession session) {
    // 세션에서 로그인 사용자 정보 꺼내기
    UserDTO loginUser = (UserDTO) session.getAttribute("loginUser");

    // 로그인되어 있지 않으면 에러 반환
    if (loginUser == null) {
      UserApiResponse<String> response = new UserApiResponse<>(
          "error",
          "로그인이 필요합니다.",
          null
      );
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // 로그인되어 있으면 데이터 반환
    UserApiResponse<String> response = new UserApiResponse<>(
        "success",
        "로그인 사용자 접근 허용",
        "데이터 전송"
    );
    return ResponseEntity.ok(response);
  }
}
