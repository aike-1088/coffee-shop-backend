package edu.cafuc.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@TableName("user")
public class User {
    @TableId(type= IdType.AUTO)
    private Long id;
    private String openid;
    private String nickname;
    private String avatarUrl;
    private Integer points;
    private String level;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime lastLoginTime;

    // 无参构造
    public User() {
        this.points = 0;
        this.level = "普通会员";
        this.createTime = LocalDateTime.now();
    }

    // 全参构造
    public User(Long id, String openid, String nickname, String avatarUrl,
                Integer points, String level, LocalDateTime createTime,
                LocalDateTime lastLoginTime) {
        this.id = id;
        this.openid = openid;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.points = points;
        this.level = level;
        this.createTime = createTime;
        this.lastLoginTime = lastLoginTime;
    }

    // 微信登录专用构造
    public User(String openid, String nickname, String avatarUrl) {
        this.openid = openid;
        this.nickname = nickname;
        this.avatarUrl = avatarUrl;
        this.points = 100;
        this.level = "普通会员";
        this.createTime = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOpenid() { return openid; }
    public void setOpenid(String openid) { this.openid = openid; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getLastLoginTime() { return lastLoginTime; }
    public void setLastLoginTime(LocalDateTime lastLoginTime) { this.lastLoginTime = lastLoginTime; }
}