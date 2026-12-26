

package io.renren.modules.app.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.renren.common.exception.RRException;
import io.renren.common.utils.PageUtils;
import io.renren.common.utils.Query;
import io.renren.common.validator.Assert;
import io.renren.modules.app.dao.UserDao;
import io.renren.modules.app.entity.Shed;
import io.renren.modules.app.entity.User;

import io.renren.modules.app.form.LoginForm;
import io.renren.modules.app.service.ShedService;
import io.renren.modules.app.service.UserService;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Service("userService")
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {



	@Autowired
	private ShedService shedService;



	@Override
	public PageUtils queryPage(Map<String, Object> params) {
		IPage<User> page = this.page(
				new Query<User>().getPage(params),
				new QueryWrapper<User>()
		);
//
		PageUtils pageUtils = new PageUtils(page);
//		// 设置基地名称
//		List<User> records = page.getRecords();
//		Set<Long> baseIds = records.stream().map(UserEntity::getBaseId).collect(Collectors.toSet());
//		if(baseIds.size() == 0){
//			return pageUtils;
//		}
//		List<PigeonBaseEntity> pigeonBaseEntityList = pigeonBaseService.listByIds(baseIds);
//		Map<Long, String> baseMap = pigeonBaseEntityList.stream().collect(Collectors.toMap(PigeonBaseEntity::getId, PigeonBaseEntity::getBaseName));
//		List<UserEntity> collect = records.stream().peek(item -> item.setBaseName(baseMap.get(item.getBaseId()))).collect(Collectors.toList());
//		pageUtils.setList(collect);
		return pageUtils;
	}

	@Override
	public User queryByName(String name) {
		return baseMapper.selectOne(new QueryWrapper<User>().eq("name", name));
	}

	@Override
	public User login(LoginForm form) {
		User user = queryByName(form.getUsername());
		Assert.isNull(user, "用户名或密码错误");

		//密码错误
		if(!user.getPasswd().equals(DigestUtils.md5Hex(form.getPassword()))){
			throw new RRException("用户或密码错误");
		}

		return user;
	}

    @Override
    public User getUserInfo(Long userId) {
		User user = this.getById(userId);
		Shed shed = shedService.getById(user.getShedId());

		List<Shed> shedList = new ArrayList<>();
		shedList.add(shed);
		user.setUserShedList(shedList);
		return user;
	}


}
