package com.kordyk.arrangementservice.domain.member.entity;

import lombok.Getter;

@Getter
public enum UserRole {
    ADMIN("admin"),
    MANAGER("manager"),
    MENTOR("mentor"),
    INTERN("intern");

    private final String roleName;

    UserRole(final String roleName) {
        this.roleName = roleName;
    }
}
