package edu.cafuc.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("coffee")
public class Coffee {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private double price;
    private Integer status;//1-上架  0-下架



}