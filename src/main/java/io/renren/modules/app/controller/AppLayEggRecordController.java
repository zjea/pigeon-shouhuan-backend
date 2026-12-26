package io.renren.modules.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import io.renren.common.utils.R;
import io.renren.modules.app.entity.AppLayEggRecordEntity;
import io.renren.modules.app.entity.AppPigeonCageEntity;
import io.renren.modules.app.form.LayEggRecordFrom;
import io.renren.modules.app.service.AppLayEggRecordService;
import io.renren.modules.app.service.AppPigeonCageService;
import io.renren.modules.app.utils.JwtUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/oleApp")
@Deprecated
@Api("APP每日工作接口")
public class AppLayEggRecordController {

    @Autowired
    private AppLayEggRecordService appLayEggRecordService;

    @Autowired
    private AppPigeonCageService appPigeonCageService;

    /**
     * 根据Token、鸽棚id、操作人id获取今日产蛋信息
     */
    @RequestMapping("/getLayEggRecordByToken")
    public R getLayEggRecordByToken(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        Long userId = JwtUtils.getUserIdFromToken(request);

        return R.ok().put("data", appLayEggRecordService.getLayEggRecordByDateAndUserId(userId,shedId,date));
    }

    /**
     * 录入产蛋信息
     */
    @RequestMapping("/addLayEggRecord")
    public R addLayEggRecord(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        String label = request.getParameter("label");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        Long userId = JwtUtils.getUserIdFromToken(request);

        // 查询记录，判断鸽笼是否为空笼
        QueryWrapper<AppPigeonCageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("label",label)
                        .eq("create_user_id",userId)
                                .eq("shed_id",shedId);
        AppPigeonCageEntity one = appPigeonCageService.getOne(queryWrapper);
        System.out.println(one);
        if (one == null){
            return R.ok().put("data", "未绑定鸽笼");
        }else if (one.getStatus().equals(0)){
            return R.ok().put("data", "空笼");
        }
//        appLayEggRecordService.addLayEggRecord(userId,shedId,date,label);
        return R.ok().put("data", appLayEggRecordService.addLayEggRecord(userId,shedId,date,label));
    }

    /**
     *
     * @param id
     * @return
     * @throws Exception
     * 产蛋列表的录入错误时的删除
     */
    @RequestMapping("/deleteOneRecord")
    public R deleteOneRecord(Long id) throws Exception{
        AppLayEggRecordEntity layEggRecordEntity = appLayEggRecordService.getById(id);

        // 把epoch-1
        UpdateWrapper<AppPigeonCageEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("epoch",layEggRecordEntity.getEpoch()-1).eq("id",layEggRecordEntity.getCageId());
        boolean b = appPigeonCageService.update(updateWrapper);
        boolean b1 = false;
        if (b){
            b1 = appLayEggRecordService.removeById(id);
        }
        if (b && b1){
            return R.ok().put("data", true);
        }
        return R.ok().put("data", false);
    }


    /**
     * 根据Token、日期、鸽棚id、操作人id获取需要抽蛋的信息
     */
    @ApiOperation("需要抽蛋列表")
    @RequestMapping("/getTakeEggList")
    public R getTakeEggList(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        Long userId = JwtUtils.getUserIdFromToken(request);
        return R.ok().put("data", appLayEggRecordService.getTakeEggRecordByDateAndUserId(userId,shedId,date));
    }

    /**
     * 录入单个抽蛋信息
     */
    @RequestMapping("/addTakeEggRecord")
    public R addTakeEggRecord(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        String label = request.getParameter("label");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        Long userId = JwtUtils.getUserIdFromToken(request);

//        appLayEggRecordService.addLayEggRecord(userId,shedId,date,label);
        return R.ok().put("data", appLayEggRecordService.addTakeEggRecord(userId,shedId,date,label));
    }

    /**
     * 录入抽蛋信息列表
     */
    @PostMapping("/takeEggRecordList")
    public R addTakeEggRecordList(@RequestBody List<AppLayEggRecordEntity> recordList, HttpServletRequest request) throws Exception{


        Long userId = JwtUtils.getUserIdFromToken(request);


        return R.ok().put("data", appLayEggRecordService.addTakeEggRecordList(recordList));
    }


    /**
     *
     * @param id
     * @return
     * @throws Exception
     * 抽蛋列表的录入错误时的删除
     */
    @RequestMapping("/dupdateOneTakeEggRecord")
    public R dupdateOneTakeEggRecord(Long id) throws Exception{
        // 更新记录中的pumping_egg字段为0
        UpdateWrapper<AppLayEggRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("pumping_egg",0)
                .eq("id",id);
        return R.ok().put("data", appLayEggRecordService.update(updateWrapper));
    }


    /**
     * 根据Token、日期、鸽棚id、操作人id获取需要照蛋的信息
     */
    @RequestMapping("/getIrradiatedEggList")
    public R getIrradiatedEggList(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        // 从token中获取
        Long userId = JwtUtils.getUserIdFromToken(request);
        return R.ok().put("data", appLayEggRecordService.getIrradiatedEggRecordByDateAndUserId(userId,shedId,date));
    }

    /**
     * 录入照蛋信息
     */
    @RequestMapping("/addLightEggRecord")
    public R addLightEggRecord(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        String label = request.getParameter("label");
        String lightEggType = request.getParameter("lightEggType");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        // 从token中获取
        Long userId = JwtUtils.getUserIdFromToken(request);
        return R.ok().put("data", appLayEggRecordService.addLightEggRecord(userId,shedId,date,label,lightEggType));
    }

    /**
     *
     * @param id
     * @return
     * @throws Exception
     * 照蛋列表的录入错误时的删除
     */
    @RequestMapping("/dupdateOneLightEggRecord")
    public R dupdateOneLightEggRecord(Long id) throws Exception{
        // 更新记录中的pumping_egg字段为0
        UpdateWrapper<AppLayEggRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("light_egg",null)
                .eq("id",id);
        return R.ok().put("data", appLayEggRecordService.update(updateWrapper));
    }


    /**
     * 根据Token、日期、鸽棚id、操作人id获取需要加仔的信息
     */
    @RequestMapping("/getAddCubList")
    public R getAddCubList(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        // 从token中获取
        Long userId = JwtUtils.getUserIdFromToken(request);
        return R.ok().put("data", appLayEggRecordService.getAddCubRecordByDateAndUserId(userId,shedId,date));
    }

    /**
     * 录入加仔信息
     */
    @RequestMapping("/addAddCubRecord")
    public R addAddCubRecord(HttpServletRequest request) throws Exception{
        String dateString = request.getParameter("date");
        String shedIdString = request.getParameter("shedId");
        String label = request.getParameter("label");
        String addCubType = request.getParameter("addCubType");
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date date = dateFormat.parse(dateString); // 将字符串解析为Date对象
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        // 从token中获取
        Long userId = JwtUtils.getUserIdFromToken(request);
        return R.ok().put("data", appLayEggRecordService.addAddCubRecord(userId,shedId,date,label,addCubType));
    }

    /**
     * 加仔列表的录入错误时的删除
     */
    @RequestMapping("/dupdateOneAddCubRecord")
    public R dupdateOneAddCubRecord(Long id) throws Exception{
        // 更新记录中的pumping_egg字段为0
        UpdateWrapper<AppLayEggRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("add_child",null)
                .eq("id",id);
        return R.ok().put("data", appLayEggRecordService.update(updateWrapper));
    }

    /**
     *  查看记录
     */
    @RequestMapping("/viewRecord")
    public R viewRecord(HttpServletRequest request) throws Exception{
        // 获取cageCode
        String cageCode = request.getParameter("cageCode");
        // 获取shedId
        String shedIdString = request.getParameter("shedId");
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);

        // 从token中获取userId
        Long userId = JwtUtils.getUserIdFromToken(request);

        return R.ok().put("data", appLayEggRecordService.getViewRecordList(cageCode,shedId,userId));
    }

    /**
     *  异常登记
     */
    @RequestMapping("/abnormalRegistration")
    public R abnormalRegistration(HttpServletRequest request) throws Exception{

        // 获取recordId
        String recordIdString = request.getParameter("recordId");
        // 将recordId转为lond类型
        Long recordId = Long.valueOf(recordIdString);
        // 获取异常类型
        String errorType = request.getParameter("errorType");
        // 从token中获取userId
        Long userId = JwtUtils.getUserIdFromToken(request);

        UpdateWrapper<AppLayEggRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("abnormal",errorType)
                .eq("id",recordId)
                .eq("create_user_id",userId);

        return R.ok().put("data", appLayEggRecordService.update(updateWrapper));
    }

    /**
     * 获取数据报表信息
     */
    @RequestMapping("/getDataReport")
    public R getDataReport(HttpServletRequest request) throws Exception{

        // 获取shedId
        String shedIdString = request.getParameter("shedId");
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        // 获取日期
        String dateString = request.getParameter("date");
        // 从token中获取userId
        Long userId = JwtUtils.getUserIdFromToken(request);

        return R.ok().put("data", appLayEggRecordService.getDataReportNum(userId,shedId, dateString));
    }

    /**
     * 获取异常的数据总数
     */
    @RequestMapping("/getErrorDatas")
    public R getErrorDatas(HttpServletRequest request) throws Exception{
        // 获取shedId
        String shedIdString = request.getParameter("shedId");
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);
        // 获取日期
        String dateString = request.getParameter("date");
        // 获取异常类型
        String errorType = request.getParameter("errorType");

        // 从token中获取userId
        Long userId = JwtUtils.getUserIdFromToken(request);

        return R.ok().put("data", appLayEggRecordService.getErrorDataNum(userId,shedId, dateString,errorType));
    }

    /**
     * 列出全部笼子近3窝连续的种鸽异常的数据
     *
     * 根据
     *
     */
    @RequestMapping("/get3EpochPigeonErrorDatas")
    @ApiOperation("列出全部笼子近3窝连续的种鸽异常的数据")
    public R get3EpochPigeonErrorDatas(HttpServletRequest request) throws Exception{
        // 获取shedId
        String shedIdString = request.getParameter("shedId");
        // 将shedId转为lond类型
        Long shedId = Long.valueOf(shedIdString);

        // 从token中获取userId
        Long userId = JwtUtils.getUserIdFromToken(request);

        return R.ok().put("data", appLayEggRecordService.get3EpochPigeonErrorDatas(userId,shedId));
    }
}
