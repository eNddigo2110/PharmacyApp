package com.pharmacy.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserApprovalResponse {
    private Long userId;
    private String email;
    private String firstname;
    private String lastname;
    private String role;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
}
