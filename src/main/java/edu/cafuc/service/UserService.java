package edu.cafuc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.cafuc.mapper.UserMapper;
import edu.cafuc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    // 微信登录/注册（使用数据库）
    public User login(String openid, String nickname, String avatarUrl) {
        // 查询用户是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            // 新用户注册 - 插入数据库
            user = new User();
            user.setOpenid(openid);
            user.setNickname(nickname);
            user.setAvatarUrl(avatarUrl);
            user.setPoints(100);  // 新用户送100积分
            user.setLevel("普通会员");
            user.setCreateTime(LocalDateTime.now());

            userMapper.insert(user);
            System.out.println("新用户注册：" + nickname + "，ID：" + user.getId());
        } else {
            // 老用户更新信息
            user.setNickname(nickname);
            user.setAvatarUrl(avatarUrl);
            user.setLastLoginTime(LocalDateTime.now());
            userMapper.updateById(user);
            System.out.println("用户登录：" + nickname + "，ID：" + user.getId());
        }

        return user;
    }

    // 获取用户信息
    public User getUser(Long userId) {
        return userMapper.selectById(userId);
    }

    // 根据 openid 获取用户
    public User getUserByOpenid(String openid) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        return userMapper.selectOne(wrapper);
    }

    // 增加积分
    public void addPoints(Long userId, int points) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPoints(user.getPoints() + points);
            updateUserLevel(user);
            userMapper.updateById(user);
        }
    }

    // 更新会员等级
    private void updateUserLevel(User user) {
        int points = user.getPoints();
        if (points >= 1000) {
            user.setLevel("钻石会员");
        } else if (points >= 500) {
            user.setLevel("黄金会员");
        } else if (points >= 200) {
            user.setLevel("白银会员");
        } else {
            user.setLevel("普通会员");
        }
    }
}