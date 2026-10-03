package com.servicehub.common.audit;

public enum AuditAction {
    LOGIN_SUCCESS,
    LOGIN_FAILED,
    LOGOUT,

    ACCESS_GRANTED,
    ACCESS_DENIED,

    CREATE,
    UPDATE,
    DELETE,
    VIEW,

    STATUS_CHANGE,

    PASSWORD_CHANGE,
    ROLE_CHANGE,

    CONFIG_CHANGE,

    ACCOUNT_LOCKED,
    ACCOUNT_UNLOCKED
}
