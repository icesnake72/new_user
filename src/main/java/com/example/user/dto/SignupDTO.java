package com.example.user.dto;

import lombok.*;


/**
 * 회원 가입 전용 Data Transfer Object
 * */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString   // for debugging
public class SignupDTO {
  private String email;
  private String password;
  private String name;
}
