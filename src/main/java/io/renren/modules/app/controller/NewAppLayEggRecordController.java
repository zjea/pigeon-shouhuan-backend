package io.renren.modules.app.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import io.renren.common.ErrorEnu;
import io.renren.common.exception.RRException;
import io.renren.common.utils.R;
import io.renren.modules.app.entity.AppLayEggRecordEntity;
import io.renren.modules.app.entity.Cage;
import io.renren.modules.app.entity.LayEggRecord;
import io.renren.modules.app.entity.vo.DataReportNumVo;
import io.renren.modules.app.form.NewBreedPigeonElimination;
import io.renren.modules.app.form.NewLayEggRecordFrom;
import io.renren.modules.app.form.ViewRecordFrom;
import io.renren.modules.app.service.CageService;
import io.renren.modules.app.service.LayEggRecordService;
import io.renren.modules.app.utils.JwtUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/app")
@Api("APP每日工作接口")
public class NewAppLayEggRecordController {

    @Autowired
    private CageService cageService;

    @Autowired
    private LayEggRecordService layEggRecordService;


    /**
     * 根据Token、鸽棚id、操作人id获取今日产蛋信息
     */
    @GetMapping("/getLayEggFrom")
    @ApiOperation("根据Token、鸽棚id、操作人id获取今日产蛋信息")
    public R getLayEggRecords(String date, String shedId, String cageNumMode, HttpServletRequest request) throws Exception {
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date dateF = dateFormat.parse(date); // 将字符串解析为Date对象

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        // 鸽笼编号模式
        if (cageNumMode == null){
            cageNumMode = "0";  // 0为1号6笼
        }
        System.out.println("当前鸽笼编号模式："+ cageNumMode);
        List<NewLayEggRecordFrom> list = cageService.getLayEggFromByDateAndShedId(shedIdF, dateF, cageNumMode);
        return R.ok().put("data", list);
    }


    /**
     * 录入产蛋信息
     */
    @GetMapping("/addLayEggRecord")
    @ApiOperation("根据Token、鸽棚id、操作人id获取今日产蛋信息")
    public R addLayEggRecord(String date, String shedId, String label, HttpServletRequest request) throws Exception {
        if (date == null || shedId ==null || label == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date dateF = dateFormat.parse(date); // 将字符串解析为Date对象
        System.out.println(dateF);
        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        return R.ok().put("data", cageService.addLayEggRecord(shedIdF, dateF, label));
    }

    /**
     * 获取抽蛋信息
     * @param date  日期
     * @param shedId  鸽棚id
     * @param cageNumMode  鸽笼编号模式（1号）
     * @param type 抽蛋模式（ 0-全抽、1-隔一窝一抽、2-隔两窝一抽）
     * @param isOrder 是否顺序模式（0-顺序、1-从1号鸽笼相邻模式、从156号鸽笼相邻模式）
     * @param request
     * @return
     * @throws Exception
     */
    @GetMapping("/getTakeEggFrom")
    @ApiOperation("获取抽蛋列表信息")
    public R getTakeEggRecords(String date, String shedId, String cageNumMode, Integer type, Integer isOrder,  HttpServletRequest request) throws Exception {
        if (date == null || shedId ==null || cageNumMode== null || type == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        if (isOrder == null){
            isOrder =0; // 默认为顺序模式
        }
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date dateF = dateFormat.parse(date); // 将字符串解析为Date对象
        System.out.println(dateF);
        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);
        List<NewLayEggRecordFrom> list = cageService.getTakeEggRecords(shedIdF, cageNumMode, dateF, type, isOrder);
        return R.ok().put("data", list);
    }

    /**
     * 录入抽蛋信息
     */
    @PostMapping("/addTakeEggRecordList")
    @ApiOperation("录入抽蛋列表信息")
    public R addTakeEggRecordList(@RequestBody List<NewLayEggRecordFrom> list,  HttpServletRequest request) throws Exception {
        // 校验
        if (list.size() == 0){
            return R.ok().put("data", true);
        }

        boolean res = cageService.addTakeEggRecordList(list);
        return R.ok().put("data", res);
    }


    /**
     * 获取照蛋信息
     */
    @GetMapping("/getLightEggFrom")
    @ApiOperation("获取照蛋列表信息")
    public R getLightEggFrom(String date,String cageNumMode, String shedId, Integer isOrder, HttpServletRequest request) throws Exception {
        if (date == null || cageNumMode == null || shedId ==null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        if (isOrder == null){
            isOrder =0; // 默认为顺序模式
        }
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date dateF = dateFormat.parse(date); // 将字符串解析为Date对象
        System.out.println(dateF);
        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);
        List<NewLayEggRecordFrom> list = cageService.getLightEggRecords(shedIdF, cageNumMode, dateF, isOrder);
        return R.ok().put("data", list);
    }

    /**
     * 录入照蛋信息
     */
    @PostMapping("/addLightEggRecordList")
    @ApiOperation("录入照蛋列表信息")
    public R addLightEggRecordList(@RequestBody List<NewLayEggRecordFrom> list,  HttpServletRequest request) throws Exception {
        // 校验
        if (list.size() == 0){
            return R.ok().put("data", true);
        }

        boolean res = cageService.addLightEggRecordList(list);
        return R.ok().put("data", res);
    }

    /**
     * 获取加仔信息
     */
    @GetMapping("/getAddCubFrom")
    @ApiOperation("获取加仔列表信息")
    public R getAddCubFrom(String date, String cageNumMode, String shedId, Integer isOrder, HttpServletRequest request) throws Exception {
        if (date == null || cageNumMode == null || shedId ==null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        if (isOrder == null){
            isOrder =0; // 默认为顺序模式
        }
        // 转为date类型
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式
        Date dateF = dateFormat.parse(date); // 将字符串解析为Date对象

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);
        List<NewLayEggRecordFrom> list = cageService.getAddCubRecords(shedIdF, cageNumMode , dateF, isOrder);
        return R.ok().put("data", list);
    }

    /**
     * 录入加仔信息
     */
    @PostMapping("/addAddCubRecordList")
    @ApiOperation("录入加仔列表信息")
    public R addAddCubRecordList(@RequestBody List<NewLayEggRecordFrom> list,  HttpServletRequest request) throws Exception {
        // 校验
        if (list.size() == 0){
            return R.ok().put("data", true);
        }

        boolean res = cageService.addAddCubRecordList(list);
        return R.ok().put("data", res);
    }


    /**
     *  查看记录
     */
    @GetMapping("/viewRecord")
    @ApiOperation("查看某个鸽笼的以往记录情况")
    public R viewRecord(int number, int leftRight, int position, String shedId, HttpServletRequest request){

        if (number <= 0 || leftRight<0 || position < 0 || position > 2 || shedId == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);
        List<ViewRecordFrom> list = cageService.getViewRecordList(number, leftRight, position, shedIdF);

        return R.ok().put("data", list);
    }

    /**
     *  异常登记
     */
    @GetMapping("/abnormalRegistration")
    @ApiOperation("异常登记")
    public R abnormalRegistration(Integer number, Integer leftRight, Integer position,  String shedId, String errorType, HttpServletRequest request) throws Exception{
        // 参数校验
        if (number <= 0 || leftRight<0 || position < 0 || position > 2 || shedId == null || errorType==null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        return R.ok().put("data", cageService.abnormalRegistration(number, leftRight, position, shedIdF, errorType));
    }

    /**
     *
     * @param id
     * @return
     * 产蛋列表的录入错误时的删除
     */
    @GetMapping("/deleteOneRecord")
    @ApiOperation("产蛋列表的录入错误时的删除")
    @Transactional(rollbackFor = Exception.class)
    public R deleteOneRecord(String id){
        Cage cage = cageService.getById(Long.valueOf(id));

        // 修改cage记录
        UpdateWrapper<Cage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("epoch",cage.getEpoch()-1);
        updateWrapper.set("lay_egg_time",null);
        updateWrapper.set("state",0);
        updateWrapper.eq("id",cage.getId());
        cageService.update(updateWrapper);
        // 删除lay_egg_record表相关记录
        QueryWrapper<LayEggRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("pigeon_id", cage.getPigeonId());
        queryWrapper.eq("cage_id", cage.getId());
        queryWrapper.eq("lay_egg_time", cage.getLayEggTime());
        layEggRecordService.remove(queryWrapper);

        return R.ok().put("data", true);
    }



    /**
     *  获取种鸽淘汰列表
     */
    @GetMapping("/getBreedPigeonEliminationList")
    @ApiOperation("获取种鸽淘汰列表")
    public R getBreedPigeonEliminationList(String shedId, String cageNumMode,  HttpServletRequest request){
        // 参数校验
        if (shedId == null || cageNumMode == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        // 将cageNumMode转为int类型
        Integer cageNumModeF = Integer.valueOf(cageNumMode);

        List<NewBreedPigeonElimination> list = cageService.getBreedPigeonEliminationList(shedIdF, cageNumModeF);
        return R.ok().put("data", list);
    }


    /**
     *  淘汰种鸽
     */
    @GetMapping("/eliminatCage")
    @ApiOperation("淘汰种鸽")
    public R eliminatCage(String cageId, HttpServletRequest request){
        // 参数校验
        if (cageId == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 将shedId转为lond类型
        Long cageIdF = Long.valueOf(cageId);
        boolean res = cageService.eliminatCage(cageIdF);
        return R.ok().put("data", res);
    }

    /**
     *  获取空笼列表
     */
    @GetMapping("/getBreedAddCageList")
    @ApiOperation("获取空笼列表")
    public R getBreedAddCageList(String shedId, String cageNumMode, HttpServletRequest request){
        // 参数校验
        if (shedId == null || cageNumMode == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id","number","left_right","position","if_exist");
        queryWrapper.eq("shed_id", shedIdF);
        // 根据cageNumMode判断鸽笼编号模式
        if (cageNumMode.equals("1")){
            queryWrapper.eq("left_right", 0);
        }
        queryWrapper.eq("if_exist", 1);
        List<Cage> list = cageService.list(queryWrapper);

        return R.ok().put("data", list);
    }

    /**
     *  补笼操作
     */
    @GetMapping("/breedAddCub")
    @ApiOperation("补笼操作")
    public R breedAddCub(String shedId, String cageId, HttpServletRequest request){
        // 参数校验
        if (shedId == null || cageId == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);
        Long cageIdF = Long.valueOf(cageId);

        boolean res = cageService.breedAddCub(shedIdF, cageIdF);

        return R.ok().put("data", res);
    }

    /**
     *  根据标签获取鸽笼信息
     */
    @GetMapping("/getCageInfoByLabel")
    @ApiOperation("淘汰种鸽")
    public R getCageInfoByLabel(String shedId, String label, HttpServletRequest request){
        // 参数校验
        if (StringUtils.isEmpty(shedId) || StringUtils.isEmpty(label)){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "number", "position");
        queryWrapper.eq("shed_id", shedIdF);
        queryWrapper.eq("panel_code", label);
        return R.ok().put("data", cageService.getOne(queryWrapper));
    }

    /**
     * 获取绑定鸽笼的列表信息
     * @param request
     * @return
     * @throws Exception
     */
    @GetMapping("/getCageList")
    @ApiOperation("获取绑定鸽笼的列表信息")
    public R getCageList(HttpServletRequest request) throws Exception{
        Long userId = JwtUtils.getUserIdFromToken(request);
        String shedIdString = request.getParameter("shedId");
        Long shedId = Long.valueOf(shedIdString);
        // 鸽笼编号模式参数：
        // 0：1号6笼
        // 1：1号3笼（只查询lef_right字段为0的鸽笼）
        String cageNumMode = request.getParameter("cageNumMode");

        // 根据create_user_id、base_id、shedId查询鸽笼列表
        QueryWrapper<Cage> appQueryWrapper = new QueryWrapper<>();
        appQueryWrapper.eq("shed_id",shedId);
        appQueryWrapper.orderByAsc("number");
        if (cageNumMode.equals("1")){
            appQueryWrapper.eq("left_right",0);
        }
        List<Cage> list = cageService.list(appQueryWrapper);

        return R.ok().put("data",list);
    }

    /**
     * 绑定鸽笼单条数据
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
     * 绑定鸽笼 多条数据
     *
     */
    @PostMapping("/bandingCageList")
    public R bandingCageList(@RequestBody List<Cage> cageList, HttpServletRequest request) throws Exception{
        // 参数校验
        if (cageList.size() == 0){
            return R.ok().put("data", ErrorEnu.PARAMS_ERROR);
        }
        System.out.println(cageList);
        return R.ok().put("data",cageService.bandingCageList(cageList));
    }

    /**
     * 获取数据报表信息
     */
    @GetMapping("/getDataReport")
    @ApiOperation("获取数据报表信息")
    public R getDataReport(String shedId, String date,  HttpServletRequest request) throws Exception{

        // 参数校验
        if (StringUtils.isEmpty(shedId)){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        DataReportNumVo dataReportNumVo = cageService.getDataReportNum(shedIdF, date);
        return R.ok().put("data", dataReportNumVo);
    }

    /**
     * 获取数据报表中图表中的异常信息
     */
    @GetMapping("/getErrorDatas")
    @ApiOperation("获取数据报表中图表中的异常信息")
    public R getDataReport(String shedId, String date, String errorType, HttpServletRequest request) throws Exception{

        // 参数校验
        if (StringUtils.isEmpty(shedId) || StringUtils.isEmpty(errorType)){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        // 将shedId转为lond类型
        Long shedIdF = Long.valueOf(shedId);

        List<Map<String,Object>> list = cageService.getDataReportErrorDatas(shedIdF, date, errorType);
        return R.ok().put("data", list);
    }

    /**
     * 列出全部笼子近3窝连续的种鸽异常的数据
     *
     * 根据
     *
     */
    @GetMapping("/get3PigeonErrorDatas")
    @ApiOperation("列出全部笼子近3窝连续的种鸽异常的数据")
    public R get3EpochPigeonErrorDatas( String shedId, String cageNumMode, HttpServletRequest request) throws Exception{
        // 将shedId转为lond类型
        Long shedIdL = Long.valueOf(shedId);

        if (cageNumMode == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        Integer cageNumModeF = Integer.valueOf(cageNumMode);

        return R.ok().put("data", layEggRecordService.get3EpochPigeonErrorDatas(shedIdL, cageNumModeF));
    }


}


