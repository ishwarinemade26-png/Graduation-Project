package com.hms.user.dto;

import lombok.Data;

import com.hms.user.entity.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    @NotBlank(message = "Name is Mendatory")
    private String name;
    @NotBlank(message = "Email is Mendatory")
    @Email(message = "Email should be valid")
    private String email;
    @NotBlank(message = "Password is Mendatory")
    @Pattern( regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[\\W_]).{8,15}$", message = "Password must contain at least 1 uppercase, 1 lowercase, 1 digit, 1 special character, and be 8-15 characters long")
    private String password;
    private Roles role;
    private Long profileId;

    public User toEntity(){
        return new User(this.id, this.name, this.email, this.password, this.role, this.profileId);
    }
    
}
