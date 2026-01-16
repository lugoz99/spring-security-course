package com.base.spring_security.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class ApiError  {

    private String backedMessage;

    private String message;
    private int httpCode;

    @JsonFormat(pattern = "yyyy/MM/dd")
    private LocalDateTime time;

    private String url;

    private String method;


}
