package com.finance.manager.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.YearMonth;

@Entity
@Table(name = "budgets")
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "预算类型不能为空")
    @Enumerated(EnumType.STRING)
    private BudgetType type; // 假设预算类型枚举为 INCOME/EXPENSE

    @NotNull(message = "预算金额不能为空")
    private BigDecimal amount;

    @NotNull(message = "预算月份不能为空")
    private YearMonth month;

    @NotNull(message = "分类不能为空")
    private String category;

    // 关键修改：允许反序列化时接收 user 对象，但序列化时忽略（避免代理对象问题）
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 用于接收前端直接传递的 userId（可选，与 user.id 二选一）
    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    // Getters 和 Setters（确保 Jackson 能正确访问）
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BudgetType getType() {
        return type;
    }

    public void setType(BudgetType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public YearMonth getMonth() {
        return month;
    }

    public void setMonth(YearMonth month) {
        this.month = month;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            this.userId = user.getId();
        }
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
        if (this.user == null && userId != null) {
            this.user = new User();
            this.user.setId(userId);
        }
    }
}
