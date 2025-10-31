package com.example.user.dto;

import com.example.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
  private Long id;
  private String email;
  private String name;

  public static UserDTO fromEntity(User user) {
    return new UserDTO(user.getId(), user.getEmail(), user.getName());
  }
}
