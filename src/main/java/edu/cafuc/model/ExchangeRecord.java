package edu.cafuc.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("exchange_record")
public class ExchangeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long rewardId;
    private String couponCode;
    private Integer pointsCost;
    private String status;
    private LocalDateTime createTime;
}