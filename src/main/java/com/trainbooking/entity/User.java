package com.trainbooking.entity;

import com.trainbooking.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users",uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class User extends BaseEntity{
    @Column(name = "full_name",nullable = false,length = 100)
    private String fullName;

    @Column(name = "email",nullable = false,length = 150)
    private String email;

    @Column(name = "password",nullable = false)
    private String password;

    @Column(name = "phone",nullable = false,length = 15)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "role",nullable = false,length = 20)
    private Role role;

    @Column(name = "enabled",nullable = false)
    private boolean enabled = true;
}
