package com.pas.apartment.dto;

import java.io.Serializable;
import lombok.Data;

@Data
public class UserStatusDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer status;

    // public Integer getStatus() {
    //     return status;
    // }

    // public void setStatus(Integer status) {
    //     this.status = status;
    // }
}
