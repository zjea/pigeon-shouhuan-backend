

package io.renren.modules.app.controller;


import io.renren.modules.app.service.UserService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * 注册
 *
 * @author Mark sunlightcs@gmail.com
 */
@RestController
@RequestMapping("/app")
@Api("APP注册接口")
public class AppRegisterController {
    @Autowired
    private UserService userService;

    /**
     * app 不需要注册功能，在管理后台进行注册
     */
//    @PostMapping("register")
//    @ApiOperation("注册")
//    public R register(@RequestBody RegisterForm form){
//        System.out.println(form);
//        //表单校验
//        ValidatorUtils.validateEntity(form);
//
//        UserEntity user = new UserEntity();
//        user.setMobile(form.getMobile());
//        user.setUsername(form.getMobile());
//        user.setPassword(DigestUtils.sha256Hex(form.getPassword()));
//        user.setCreateTime(new Date());
//        userService.save(user);
//
//        return R.ok();
//    }
}
