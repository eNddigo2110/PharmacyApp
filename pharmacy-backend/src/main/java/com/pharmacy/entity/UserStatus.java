package com.pharmacy.entity;

public enum UserStatus {
    PENDING,      // Новая регистрация, ожидает одобрения
    APPROVED,     // Одобрено админом
    REJECTED      // Отклонено админом
}
