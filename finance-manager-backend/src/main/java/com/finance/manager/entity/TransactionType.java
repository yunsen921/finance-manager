package com.finance.manager.entity;

// 确保枚举顺序与数据库中的数值一致（0=INCOME, 1=EXPENSE）
public enum TransactionType {
    INCOME(0),   // 收入对应数据库中的0
    EXPENSE(1);  // 支出对应数据库中的1

    private final int value;

    TransactionType(int value) {
        this.value = value;
    }

    // 从数据库值转换为枚举
    public static TransactionType fromValue(int value) {
        for (TransactionType type : TransactionType.values()) {
            if (type.value == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的交易类型值: " + value);
    }

    // 获取数据库存储的值
    public int getValue() {
        return value;
    }
}