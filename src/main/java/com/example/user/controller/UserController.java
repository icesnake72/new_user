package com.example.user.controller;

import com.example.user.dto.LoginDTO;
import com.example.user.dto.RequestUserDTO;
import com.example.user.dto.UserApiResponse;
import com.example.user.dto.UserDTO;
import com.example.user.entity.User;
import com.example.user.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/health")
    public ResponseEntity<UserApiResponse<String>> healthCheck() {
        UserApiResponse<String> response = new UserApiResponse<>(
                "success",
                "User service is running",
                "OK"
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/signup")
    public ResponseEntity<UserApiResponse<UserDTO>> signup(@RequestBody RequestUserDTO signupDTO) {
        try {
            // 입력 검증
            if (signupDTO.getEmail() == null || signupDTO.getEmail().isEmpty()) {
                UserApiResponse<UserDTO> response = new UserApiResponse<>(
                        "error",
                        "Email is required",
                        null
                );
                return ResponseEntity.badRequest().body(response);
            }

            // 입력받은 패스워드 검증(null이거나 비어있다면 error)
            if (signupDTO.getPassword() == null || signupDTO.getPassword().isEmpty()) {
                UserApiResponse<UserDTO> response = new UserApiResponse<>(
                        "error",
                        "Password is required",
                        null
                );
                return ResponseEntity.badRequest().body(response);
            }

            // 사용자 이름(별칭)이 null이거나 비어있다면 error
            if (signupDTO.getName() == null || signupDTO.getName().isEmpty()) {
                UserApiResponse<UserDTO> response = new UserApiResponse<>(
                        "error",
                        "Name is required",
                        null
                );
                return ResponseEntity.badRequest().body(response);
            }

            // 회원가입 처리
            User user = userService.signup(signupDTO);

            UserDTO userDTO = User.toUserDTO(user);
            UserApiResponse<UserDTO> response = new UserApiResponse<>(
                    "success",
                    "User registered successfully",
                    userDTO
            );
            return ResponseEntity.status(201).body(response);

        } catch (IllegalArgumentException e) {
            // 이메일 중복 등의 에러
            UserApiResponse<UserDTO> response = new UserApiResponse<>(
                    "error",
                    e.getMessage(),
                    null
            );
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            // 예상치 못한 에러
            UserApiResponse<UserDTO> response = new UserApiResponse<>(
                    "error",
                    "An error occurred during signup: " + e.getMessage(),
                    null
            );
            return ResponseEntity.status(500).body(response);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<UserApiResponse<UserDTO>> login(@RequestBody LoginDTO loginDTO, HttpSession session) {
      System.out.println(loginDTO);
      try {
        // 입력값 검증
        if (loginDTO.getEmail() == null || loginDTO.getPassword()==null) {
          return ResponseEntity.badRequest().body(new UserApiResponse<>("error", "이메일과 비밀번호는 필수입니다.", null));
        }

        // 로그인 검증
        UserDTO userDTO = userService.login(loginDTO);

        // 세션에 사용자 정보 저장
        session.setAttribute("loginUser", userDTO);

        // 사용자 정보 반환
        return ResponseEntity.ok(new UserApiResponse<>("success", "로그인 성공", userDTO));
      } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(
            new UserApiResponse<>("error", e.getMessage(), null)
        );
      } catch (Exception e) {
        return ResponseEntity.internalServerError().body(
            new UserApiResponse<>("error", "처리중에 에러가 발생했습니다. 관리자에게 문의하세요\n에러: "+e.getMessage(), null)
        );
      }
    }

    @GetMapping("/session")
    public ResponseEntity<UserApiResponse<UserDTO>> checkSession(HttpSession session) {
      UserDTO userDTO = (UserDTO) session.getAttribute("loginUser");

      if (userDTO != null) {
        return ResponseEntity.ok(new UserApiResponse<>("success", "이미 로그인한 사용자입니다", userDTO));
      } else {
        return ResponseEntity.status(401)
            .body(new UserApiResponse<>("error", "로그인이 필요합니다", null));
      }
    }

    @PostMapping("/logout")
    public ResponseEntity<UserApiResponse<String>> logout(HttpSession session) {
      session.invalidate();
      return ResponseEntity.ok(new UserApiResponse<>("success", "Logged out successfully", null));
    }


//
//    // 예제 1: 리소스를 찾지 못한 경우 (404 Not Found)
//    @GetMapping("/{id}")
//    public ResponseEntity<UserApiResponse<Object>> getUserById(@PathVariable Long id) {
//        // 사용자를 찾지 못한 경우
//        if (id == 999L) {
//            UserApiResponse<Object> response = new UserApiResponse<>(
//                    "error",
//                    "User not found with id: " + id,
//                    null
//            );
//            return ResponseEntity.status(404).body(response);
//        }
//
//        // 성공 케이스
//        UserApiResponse<Object> response = new UserApiResponse<>(
//                "success",
//                "User retrieved successfully",
//                "User data here"
//        );
//        return ResponseEntity.ok(response);
//    }
//
//    // 예제 2: 잘못된 요청 (400 Bad Request)
//    @GetMapping("/validate")
//    public ResponseEntity<UserApiResponse<Object>> validateUser(
//            @RequestParam(required = false) String email) {
//
//        if (email == null || email.isEmpty()) {
//            UserApiResponse<Object> response = new UserApiResponse<>(
//                    "error",
//                    "Email parameter is required",
//                    null
//            );
//            return ResponseEntity.badRequest().body(response);
//        }
//
//        if (!email.contains("@")) {
//            UserApiResponse<Object> response = new UserApiResponse<>(
//                    "error",
//                    "Invalid email format",
//                    null
//            );
//            return ResponseEntity.badRequest().body(response);
//        }
//
//        UserApiResponse<Object> response = new UserApiResponse<>(
//                "success",
//                "Email is valid",
//                email
//        );
//        return ResponseEntity.ok(response);
//    }
//
//    // 예제 3: 서버 내부 에러 (500 Internal Server Error)
//    @GetMapping("/process")
//    public ResponseEntity<UserApiResponse<Object>> processData() {
//        try {
//            // 비즈니스 로직 수행 중 에러 발생
//            throw new RuntimeException("Database connection failed");
//        } catch (Exception e) {
//            UserApiResponse<Object> response = new UserApiResponse<>(
//                    "error",
//                    "An internal server error occurred: " + e.getMessage(),
//                    null
//            );
//            return ResponseEntity.status(500).body(response);
//        }
//    }
//
//    // 예제 4: 권한 없음 (403 Forbidden)
//    @GetMapping("/admin")
//    public ResponseEntity<UserApiResponse<Object>> adminOnly() {
//        boolean isAdmin = false; // 실제로는 인증 정보에서 가져옴
//
//        if (!isAdmin) {
//            UserApiResponse<Object> response = new UserApiResponse<>(
//                    "error",
//                    "Access denied. Admin privileges required",
//                    null
//            );
//            return ResponseEntity.status(403).body(response);
//        }
//
//        UserApiResponse<Object> response = new UserApiResponse<>(
//                "success",
//                "Admin area accessed",
//                "Admin data"
//        );
//        return ResponseEntity.ok(response);
//    }
//
//    // 예제 5: 인증 실패 (401 Unauthorized)
//    @GetMapping("/secure")
//    public ResponseEntity<UserApiResponse<Object>> secureEndpoint() {
//        String token = null; // 실제로는 헤더에서 가져옴
//
//        if (token == null) {
//            UserApiResponse<Object> response = new UserApiResponse<>(
//                    "error",
//                    "Authentication required. Please provide a valid token",
//                    null
//            );
//            return ResponseEntity.status(401).body(response);
//        }
//
//        UserApiResponse<Object> response = new UserApiResponse<>(
//                "success",
//                "Secure data accessed",
//                "Secure content"
//        );
//        return ResponseEntity.ok(response);
//    }
}
