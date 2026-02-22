package com.ymkj.property.utils;

import lombok.Data;

/**
 * @Author: lemon
 * @Date: 2020/1/2 17:15
 */
@Data
public class Teacher {
    private String Email;
    private String Name;
    private String Password;
    private String Major;

    public Teacher() {
    }

    public Teacher(String Email, String Password, String Name, String Major) {
        this.Email = Email;
        this.Password = Password;
        this.Name = Name;
        this.Major = Major;
    }
}

