package edu.cafuc.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderId;
    private Long userId;
    private String customerName;
    private String customerPhone;
    private String coffeeName;
    private BigDecimal coffeePrice;
    private String remark;
    private LocalDateTime pickupTime;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime finishTime;

    public enum OrderStatus {
        PENDING("待制作"),
        MAKING("制作中"),
        FINISHED("已完成"),
        PICKED("已取餐"),
        CANCELLED("已取消");

        private final String description;

        OrderStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
