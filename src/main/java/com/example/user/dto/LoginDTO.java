package com.example.user.dto;

import lombok.*;


/**
 * 로그인 전용 Data Transfer Object
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString   // for debugging
public class LoginDTO {
  private String email;
  private String password;
}
