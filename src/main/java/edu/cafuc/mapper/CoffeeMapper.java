package edu.cafuc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import edu.cafuc.model.Coffee;
import edu.cafuc.model.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CoffeeMapper extends BaseMapper<Coffee> {

}
