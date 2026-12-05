package com.trainbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "stations",uniqueConstraints = @UniqueConstraint(columnNames = "code"))
public class Station extends BaseEntity{
    @Column(name = "code",nullable = false,length = 10)
    private String code;

    @Column(name = "name",nullable = false,length = 100)
    private String name;

    @Column(name = "city",nullable = false,length = 100)
    private String city;

    @Column(name = "state",nullable = false,length = 100)
    private String state;
}
