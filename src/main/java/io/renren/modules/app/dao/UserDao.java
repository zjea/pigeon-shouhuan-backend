package io.renren.modules.app.dao;

import io.renren.modules.app.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户
 * 
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2024-05-25 21:46:59
 */
@Mapper
public interface UserDao extends BaseMapper<User> {
	
}
