package com.snloc.entity;

public enum Role {
    ADMIN,
    CLIENT,
    
    HOTE;

    public static Role fromString(String value) {
        try {
            return Role.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return null;
        }
    }
}
