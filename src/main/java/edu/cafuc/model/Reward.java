package edu.cafuc.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("reward")
public class Reward {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private Integer pointsCost;
    private Integer stock;
    private Integer status;
    private LocalDateTime createTime;
}