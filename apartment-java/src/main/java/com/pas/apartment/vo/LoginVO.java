package com.pas.apartment.vo;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String token;
    private Long userId;
    private String phone;
    private String nickname;
    private String role;
}