package com.aman.fitness_app.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
@Data
public class RegisterRequest {
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    @NotBlank(message = "Email required")
    @Email(message = "Invalid email format")
    private String email;
    @NotBlank(message = "Enter your password")
    @Size(min = 6,message = "Password should at least 6 character")
    private String password;

}