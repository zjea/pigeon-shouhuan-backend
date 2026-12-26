package io.renren.modules.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import io.renren.common.utils.R;
import io.renren.modules.app.entity.*;
import io.renren.modules.app.service.*;
import io.renren.modules.app.utils.JwtUtils;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/oldapp")
@Deprecated
@Api("APP绑定鸽笼接口")
public class AppPigeonCageController {


    @Autowired
    private AppPigeonShedService appPigeonShedService;


    @Autowired
    private ShedService shedService;


    @Autowired
    private AppPigeonCageService appPigeonCageService;

    @Autowired
    private CageService cageService;


    @Autowired
    private AppLayEggRecordService appLayEggRecordService;

    /**
     * 获取鸽笼列表信息
     * @param request
     * @return
     * @throws Exception
     */
    @GetMapping("/getCageList")
    public R getCageList(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String shedIdString = request.getParameter("shedId");
        Long shedId = Long.valueOf(shedIdString);

        // 根据create_user_id、base_id、shedId查询鸽笼列表
        QueryWrapper<Cage> appQueryWrapper = new QueryWrapper<>();
        appQueryWrapper.eq("shed_id",shedId);
        List<Cage> list = cageService.list(appQueryWrapper);

        return R.ok().put("data",list);
    }


    /**
     * 绑定鸽笼
     *
     */
    @RequestMapping("/bindCage")
    public R bindCage(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        // cageId
        String cageIdString = request.getParameter("cageId");
        Long cageId = Long.valueOf(cageIdString);

        // shedId
        String shedIdString = request.getParameter("shedId");
        Long shedId = Long.valueOf(shedIdString);

         String label = request.getParameter("label");

         // 说明标签已绑定
         if (label.equals("error")){
             return R.ok().put("data", null);
         }

         // 先判断这个标签是否已经被绑定了
         QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("panel_code",label)
                .eq("shed_id",shedId);
        List<Cage> list = cageService.list(queryWrapper);
        if (list.size() != 0){
            return R.ok().put("data", null);
        }

        // 根据cageId将绑定的标签清空
        UpdateWrapper<Cage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",cageId)
                .eq("shed_id",shedId)
                .set("panel_code",label);

        return R.ok().put("data",cageService.update(updateWrapper));
    }

    /**
     * 解绑鸽笼
     * @param request
     * @return
     * @throws Exception
     */
    @RequestMapping("/unbindCage")
    public R unbindCage(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String cageIdString = request.getParameter("cageId");
        Long cageId = Long.valueOf(cageIdString);
        // 根据cageId将绑定的标签清空
        UpdateWrapper<Cage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",cageId)
                .set("panel_code",null);

        return R.ok().put("data",cageService.update(updateWrapper));
    }


    /**
     * 获取鸽笼淘汰列表
     */
    @RequestMapping("/getBreedPigeonEliminationList")
    public R getBreedPigeonEliminationList(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String shedIdString = request.getParameter("shedId");
        Long shedId = Long.valueOf(shedIdString);
        return R.ok().put("data",appPigeonCageService.getBreedPigeonEliminationList(userId, shedId));
    }

    /**
     * 淘汰鸽笼
     */
    @RequestMapping("/eliminatCage")
    public R eliminatCage(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String cageIdString = request.getParameter("cageId");
        Long cageId = Long.valueOf(cageIdString);

        UpdateWrapper<AppPigeonCageEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("status",0)
                .set("epoch",0)
                .eq("id",cageId)
                .eq("create_user_id", userId);

        return R.ok().put("data",appPigeonCageService.update(updateWrapper));
    }

    /**
     * 补笼列表
     */
    @RequestMapping("/getBreedAddCageList")
    public R getBreedAddCageList(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String shedIdString = request.getParameter("shedId");
        Long shedId = Long.valueOf(shedIdString);
        QueryWrapper<AppPigeonCageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("create_user_id",userId)
                .eq("shed_id",shedId)
                .eq("status",0);

        return R.ok().put("data",appPigeonCageService.list(queryWrapper));
    }

    /**
     * 补笼操作
     */
    @RequestMapping("/breedAddCub")
    public R breedAddCub(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String shedIdString = request.getParameter("shedId");
        Long shedId = Long.valueOf(shedIdString);
        String cageIdString = request.getParameter("cageId");
        Long cageId = Long.valueOf(cageIdString);

        UpdateWrapper<AppPigeonCageEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("status",1)
                .eq("create_user_id",userId)
                .eq("shed_id",shedId)
                .eq("id",cageId);

        return R.ok().put("data",appPigeonCageService.update(updateWrapper));
    }

    /**
     * 根据手环读取的label数据查询鸽笼信息
     */
    @RequestMapping("/getCageInfoByLabel")
    public R getCageInfoByLabel(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String label = request.getParameter("label");
        String shedIdString = request.getParameter("shedId");
        Long shedId = Long.valueOf(shedIdString);
        QueryWrapper<AppPigeonCageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("create_user_id",userId)
                .eq("label",label)
                .eq("shed_id",shedId)
                .eq("status",1);
        AppPigeonCageEntity pigeonCageEntity = appPigeonCageService.getOne(queryWrapper);

        // 再查询这个鸽笼最新一次产蛋记录
        QueryWrapper<AppLayEggRecordEntity> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.eq("cage_id",pigeonCageEntity.getId())
                .orderByDesc("date")
                .last("LIMIT 1");
        AppLayEggRecordEntity layEggRecordEntity = appLayEggRecordService.getOne(queryWrapper1);

        Map<String,Object> map = new HashMap<>();
        map.put("recordId",layEggRecordEntity.getId());
        map.put("cageCode",pigeonCageEntity.getCageCode());
        return R.ok().put("data",map);
    }

}
