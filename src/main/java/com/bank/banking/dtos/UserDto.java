package com.bank.banking.dtos;

import com.bank.banking.enums.Role;
import com.bank.banking.enums.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Data
class UserDto {

    @Getter @Builder
    public static class UserResponse {
        private String id;
        private String fullName;
        private String email;
        private String phoneNumber;
        private Role role;
        private UserStatus status;
        private LocalDateTime createdAt;
        private List<AccountDto.AccountResponse> accounts;
    }

    @Getter @Setter
    public static class UpdateProfileRequest {
        @NotBlank
        private String fullName;

        @Pattern(regexp = "^\\+?[0-9]{9,15}$")
        private String phoneNumber;
    }

    @Getter
    @Setter
    public static class ChangePasswordRequest {
        @NotBlank
        private String currentPassword;

        @NotBlank @Size(min = 8)
        private String newPassword;
    }
}
