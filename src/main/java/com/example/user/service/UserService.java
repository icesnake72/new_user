package com.example.user.service;

import com.example.user.dto.LoginDTO;
import com.example.user.dto.RequestUserDTO;
import com.example.user.dto.UserDTO;
import com.example.user.entity.User;
import com.example.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User signup(RequestUserDTO signupDTO) {
        // 이메일 중복 체크
        if (userRepository.existsByEmail(signupDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + signupDTO.getEmail());
        }

        // User 엔티티 생성 (Static Factory Method 사용)
        User user = User.fromDTO(signupDTO);

        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(signupDTO.getPassword());
        user.setPassword(encodedPassword);

        // 저장
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found with email: " + email));
    }

    @Transactional(readOnly = true)
    public UserDTO login(LoginDTO loginDTO) {
      // 1. 사용자 이메일 존재 확인
      User user = userRepository.findByEmail(loginDTO.getEmail())
          .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 이메일입니다"));

      // 2. 비밀번호 비교 (BCrypt)
      if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
        throw new IllegalArgumentException("비밀번호가 일치하지 않습니다");
      }

      // 3. 로그인 성공 → User 반환
      return User.toUserDTO(user);
    }
}