package com.app.server.dto.response;

import lombok.*;

import java.util.Date;

@Data
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDto {
    private String message;
    private String access_token;
    private String refresh_token;
    private Date timestamp;
}
