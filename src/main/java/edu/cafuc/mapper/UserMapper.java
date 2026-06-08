// UserMapper.java
package edu.cafuc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import edu.cafuc.model.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
