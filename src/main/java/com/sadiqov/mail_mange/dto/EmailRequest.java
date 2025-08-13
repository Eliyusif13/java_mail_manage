package com.sadiqov.mail_mange.dto;

import lombok.AccessLevel;
import lombok.Data;

import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailRequest {
    String to;
    String subject;
    String text;

}
