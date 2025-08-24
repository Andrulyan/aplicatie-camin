package com.proiect.camin_backend.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChangePasswordRequest {
    private String oldPassword;
    private String newPassword;
}
