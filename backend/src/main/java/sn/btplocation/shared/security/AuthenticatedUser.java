package sn.btplocation.shared.security;

/** Principal placé dans le SecurityContext après validation du JWT. */
public record AuthenticatedUser(Long id, String role) {

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
