package edu.cafuc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.cafuc.mapper.ExchangeRecordMapper;
import edu.cafuc.mapper.RewardMapper;
import edu.cafuc.mapper.UserMapper;
import edu.cafuc.model.ExchangeRecord;
import edu.cafuc.model.Reward;
import edu.cafuc.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PointsMallService {

    @Autowired
    private RewardMapper rewardMapper;

    @Autowired
    private ExchangeRecordMapper exchangeRecordMapper;

    @Autowired
    private UserMapper userMapper;

    // 获取可兑换商品列表
    public List<Reward> getRewards() {
        LambdaQueryWrapper<Reward> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reward::getStatus, 1);
        wrapper.gt(Reward::getStock, 0);
        return rewardMapper.selectList(wrapper);
    }

    // 兑换商品
    @Transactional
    public ExchangeRecord exchange(Long userId, Long rewardId) {
        // 1. 获取商品信息
        Reward reward = rewardMapper.selectById(rewardId);
        if (reward == null) {
            throw new RuntimeException("商品不存在");
        }
        if (reward.getStock() <= 0) {
            throw new RuntimeException("库存不足");
        }

        // 2. 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getPoints() < reward.getPointsCost()) {
            throw new RuntimeException("积分不足，需要 " + reward.getPointsCost() + " 积分");
        }

        // 3. 扣减积分
        user.setPoints(user.getPoints() - reward.getPointsCost());
        userMapper.updateById(user);

        // 4. 扣减库存
        reward.setStock(reward.getStock() - 1);
        rewardMapper.updateById(reward);

        // 5. 生成优惠券码
        String couponCode = "CP" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // 6. 创建兑换记录
        ExchangeRecord record = new ExchangeRecord();
        record.setUserId(userId);
        record.setRewardId(rewardId);
        record.setCouponCode(couponCode);
        record.setPointsCost(reward.getPointsCost());
        record.setStatus("completed");
        record.setCreateTime(LocalDateTime.now());
        exchangeRecordMapper.insert(record);

        System.out.println("用户 " + user.getNickname() + " 兑换了 " + reward.getName() + "，消耗 " + reward.getPointsCost() + " 积分");

        return record;
    }

    // 获取用户的兑换记录
    public List<ExchangeRecord> getUserExchangeRecords(Long userId) {
        LambdaQueryWrapper<ExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExchangeRecord::getUserId, userId);
        wrapper.orderByDesc(ExchangeRecord::getCreateTime);
        return exchangeRecordMapper.selectList(wrapper);
    }
}