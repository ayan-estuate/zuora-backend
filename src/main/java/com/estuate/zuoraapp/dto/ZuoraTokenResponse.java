package com.estuate.zuoraapp.dto;

import lombok.Data;

@Data
public class ZuoraTokenResponse {
    private String access_token;
    private int expires_in;
}
