package sn.btplocation.user;

import java.time.Instant;

public record UserResponse(Long id, AccountType accountType, String firstName, String lastName,
                           String companyName, String phone, String email, Role role,
                           boolean phoneVerified, Instant createdAt) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getAccountType(), u.getFirstName(), u.getLastName(),
                u.getCompanyName(), u.getPhone(), u.getEmail(), u.getRole(), u.isPhoneVerified(),
                u.getCreatedAt());
    }
}
