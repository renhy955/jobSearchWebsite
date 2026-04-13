package com.jobsearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateRequest {
    
    @Size(max = 50, message = "名字长度不能超过50个字符")
    private String firstName;
    
    @Size(max = 50, message = "姓氏长度不能超过50个字符")
    private String lastName;
    
    @Size(max = 20, message = "电话长度不能超过20个字符")
    private String phone;
    
    private String avatar;
    
    @Size(max = 500, message = "个人简介不能超过500个字符")
    private String bio;
}
