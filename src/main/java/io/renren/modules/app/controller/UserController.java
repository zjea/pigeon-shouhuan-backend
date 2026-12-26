package io.renren.modules.app.controller;

import io.renren.modules.app.entity.User;
import io.renren.modules.app.service.UserService;
import io.renren.modules.app.utils.JwtUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.renren.common.utils.PageUtils;
import io.renren.common.utils.R;

import javax.servlet.http.HttpServletRequest;


/**
 * 用户
 *
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2024-05-25 21:46:59
 */
@RestController
@RequestMapping("breed/user")
@Api("用户信息接口")
public class UserController {
    @Autowired
    private UserService userService;



    /**
     * 根据Token获取用户信息
     */
    @RequestMapping("/app/getUserInfoByToken")
    @ApiOperation("根据Token获取用户信息")
    public R getUserInfoByToken(HttpServletRequest request) {
        System.out.println(request);
        Long userId = JwtUtils.getUserIdFromToken(request);
        return R.ok().put("data", userService.getUserInfo(userId));
    }



    /**
     * 信息
     */
    @RequestMapping("/info/{userId}")
    @RequiresPermissions("breed:user:info")
    public R info(@PathVariable("userId") Long userId) {
        User user = userService.getUserInfo(userId);
        return R.ok().put("user", user);
    }

//    /**
//     * 保存
//     */
//    @RequestMapping("/save")
//    @RequiresPermissions("breed:user:save")
//    public R save(@RequestBody UserEntity user) {
//        List<UserShedEntity> userShedList = user.getUserShedList();
//        userShedService.updateUserShed(user.getUserId(),userShedList);
//        user.setPassword(DigestUtils.sha256Hex(user.getPassword()));
//        user.setCreateTime(new Date());
//        userService.save(user);
//        return R.ok();
//    }
//
//    /**
//     * 修改
//     */
//    @RequestMapping("/update")
//    @RequiresPermissions("breed:user:update")
//    public R update(@RequestBody UserEntity user) {
//        List<UserShedEntity> userShedList = user.getUserShedList();
//        userShedService.updateUserShed(user.getUserId(),userShedList);
//        user.setPassword(DigestUtils.sha256Hex(user.getPassword()));
//        userService.updateById(user);
//        return R.ok();
//    }


}
