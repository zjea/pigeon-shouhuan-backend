package io.renren.modules.app.service.impl;
import java.util.Date;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.renren.common.ErrorEnu;
import io.renren.common.exception.RRException;
import io.renren.modules.app.dao.CageDao;
import io.renren.modules.app.entity.*;
import io.renren.modules.app.entity.vo.DataReportNumVo;
import io.renren.modules.app.form.NewBreedPigeonElimination;
import io.renren.modules.app.form.NewLayEggRecordFrom;
import io.renren.modules.app.form.ViewRecordFrom;
import io.renren.modules.app.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service("cageService")
public class CageServiceImpl extends ServiceImpl<CageDao, Cage> implements CageService {



    @Autowired
    private LayEggRecordService layEggRecordService;

    @Autowired
    private TakeEggRecordService takeEggRecordService;

    @Autowired
    private CheckEggRecordService checkEggRecordService;

    @Autowired
    private AddChildRecordService addChildRecordService;

    @Autowired
    private CageDao cageDao;

    @Resource
    private NeighborCageService neighborCageService;

    /**
     * 根据Token、鸽棚id、操作人id获取今日产蛋信息
     * @param shedId
     * @param date
     * @return
     */
    @Override
    public List<NewLayEggRecordFrom> getLayEggFromByDateAndShedId(Long shedId, Date date, String cageNumMode) {

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shed_id", shedId);
        queryWrapper.eq("state", 1);  // 状态为下蛋的记录
        queryWrapper.eq("if_exist", 0); // 存在成鸽
        // 鸽笼编号模式为0：即1号6笼，查询左、右鸽笼。否则只查询左鸽笼
        if (cageNumMode.equals("1")){
            queryWrapper.eq("left_right", 0);
        }
        queryWrapper.like("lay_egg_time", dateFormat.format(date)); // 日期需要转成String
        List<Cage> cageList = this.list(queryWrapper);

        // 查询所有产蛋日期为今天的产蛋记录
        QueryWrapper<LayEggRecord> layEggqueryWrapper = new QueryWrapper<>();
        layEggqueryWrapper.like("lay_egg_time", dateFormat.format(date));
        List<LayEggRecord> layEggRecordList = layEggRecordService.list(layEggqueryWrapper);

        List<NewLayEggRecordFrom> NewLayEggRecordFromList = new ArrayList<>();

        if (cageList.size() == 0){
            return NewLayEggRecordFromList;
        }

        for (Cage cage : cageList) {
            NewLayEggRecordFrom layEggRecordFrom = new NewLayEggRecordFrom();
            layEggRecordFrom.setId(cage.getId());
            layEggRecordFrom.setPanelCode(cage.getPanelCode());
            layEggRecordFrom.setNumber(cage.getNumber());
            layEggRecordFrom.setLeftRight(cage.getLeftRight());
            layEggRecordFrom.setPosition(cage.getPosition());
            // 产蛋间隔
            long diffInMillies = date.getTime() - cage.getResetTime().getTime();
            // 使用 TimeUnit 转换时间差为天数
            int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
            layEggRecordFrom.setInterval(diffInDays);
            layEggRecordFrom.setState(cage.getState());
            layEggRecordFrom.setLayEggTime(cage.getLayEggTime());
            layEggRecordFrom.setEpoch(cage.getEpoch());

            // 异常信息
            for (LayEggRecord layEggRecord : layEggRecordList) {
                if (Objects.equals(layEggRecord.getCageId(), cage.getId())){
                    layEggRecordFrom.setAbnormal(layEggRecord.getAbnormal());
                }
            }

            NewLayEggRecordFromList.add(layEggRecordFrom);
        }


        return NewLayEggRecordFromList;
    }

    /**
     * 录入产蛋信息
     * @param shedIdF
     * @param dateF
     * @param label
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addLayEggRecord(Long shedIdF, Date dateF, String label) {
        // 校验参数
        if (shedIdF == null || dateF==null || label==null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        // 校验label是否绑定了鸽笼
        QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("panel_code", label);
        Cage cage = this.getOne(queryWrapper);
        if (cage == null){
            throw new RRException(ErrorEnu.LABEL_NOBANDING_ERROR);
        }

        // 判断是否有成鸽（是否空笼）
        if (cage.getIfExist() == 1){
            throw new RRException(ErrorEnu.CAGE_NULL);
        }

        // 修改cage表的状态、epoch轮回次数+1、产蛋日期
        UpdateWrapper<Cage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("state", 1);
        updateWrapper.set("epoch", cage.getEpoch()+1);
        updateWrapper.set("lay_egg_time", dateF);
        updateWrapper.eq("panel_code", label);
        this.update(updateWrapper);

        // lay_egg_record添加一条记录
        LayEggRecord layEggRecord = new LayEggRecord();
        layEggRecord.setEpoch(cage.getEpoch()+1);
        layEggRecord.setPigeonId(cage.getPigeonId());
        layEggRecord.setCageId(cage.getId());
        layEggRecord.setLayEggTime(dateF);
        layEggRecord.setGmtCreate(new Date());
        layEggRecord.setGmtModified(new Date());
        layEggRecord.setVersion(0);
        layEggRecordService.save(layEggRecord);

        return true;
    }

    /**
     * 查看记录
     * @param number
     * @param position
     * @param shedId
     * @return
     */
    @Override
    public List<ViewRecordFrom> getViewRecordList(int number, int leftRight, int position, Long shedId) {
        // 参数校验
        if (number <= 0 || leftRight < 0 || position < 0 || position > 2 || shedId == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        // 鸽笼信息
        QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("number", number);
        queryWrapper.eq("left_right", leftRight);
        queryWrapper.eq("position", position);
        queryWrapper.eq("shed_id", shedId);
        Cage cage = this.getOne(queryWrapper);
        Long cageId = cage.getId();
        // 查询各个记录表
        List<ViewRecordFrom> viewRecordFromList = new ArrayList<>();

        // 产蛋记录
        QueryWrapper<LayEggRecord> layEggQueryWrapper = new QueryWrapper<>();
        layEggQueryWrapper.eq("cage_id", cageId);
        List<LayEggRecord> layEggRecordList = layEggRecordService.list(layEggQueryWrapper);
        // 产蛋记录为空直接返回空列表数据
        if (layEggRecordList.size() == 0){
            return viewRecordFromList;
        }

        // 抽蛋记录
        QueryWrapper<TakeEggRecord> takeEggQueryWrapper = new QueryWrapper<>();
        takeEggQueryWrapper.eq("cage_id", cageId);
        List<TakeEggRecord> takeEggRecordList = takeEggRecordService.list(takeEggQueryWrapper);

        // 照蛋记录
        QueryWrapper<CheckEggRecord> checkEggQueryWrapper = new QueryWrapper<>();
        checkEggQueryWrapper.eq("cage_id", cageId);
        List<CheckEggRecord> checkEggRecordList = checkEggRecordService.list(checkEggQueryWrapper);

        // 加仔记录
        QueryWrapper<AddChildRecord> addChildQueryWrapper = new QueryWrapper<>();
        addChildQueryWrapper.eq("cage_id", cageId);
        List<AddChildRecord> addChildRecordList = addChildRecordService.list(addChildQueryWrapper);

        for (int i = 0; i < layEggRecordList.size(); i++) {
            LayEggRecord layEggRecord = layEggRecordList.get(i);
            ViewRecordFrom viewRecordFrom = new ViewRecordFrom();
            viewRecordFrom.setEpoch(layEggRecord.getEpoch());
            viewRecordFrom.setLayEggTime(layEggRecord.getLayEggTime());
            viewRecordFrom.setAbnormal(layEggRecord.getAbnormal());
            // 第一条记录产蛋间隔为0
            if (i == 0){
                viewRecordFrom.setInterval(0);
            // 第二条记录开始，产蛋间隔为这条产蛋日期-上条产蛋日期
            }else {
                // 产蛋间隔
                long diffInMillies = layEggRecordList.get(i).getLayEggTime().getTime() - layEggRecordList.get(i-1).getLayEggTime().getTime();
                // 使用 TimeUnit 转换时间差为天数
                int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
                viewRecordFrom.setInterval(diffInDays);
            }

            // 留窝情况：根据抽蛋记录中的epoch和产蛋记录的epoch进行对比，相同则说明此次时抽蛋，否则是留窝
            boolean isTakeEgg = false;
            for (TakeEggRecord takeEggRecord : takeEggRecordList) {
                isTakeEgg = Objects.equals(takeEggRecord.getEpoch(), layEggRecord.getEpoch());
            }

            // 抽蛋，则不需要查询对应窝次的照蛋、加仔状况
            if (isTakeEgg){
                viewRecordFrom.setTakeOrHatch(0);
            // 孵蛋，需要查询对应窝次的照蛋、加仔状况
            }else {
                for (CheckEggRecord checkEggRecord : checkEggRecordList) {
                    if (Objects.equals(checkEggRecord.getEpoch(), layEggRecord.getEpoch())){
                        viewRecordFrom.setCheckEgg(checkEggRecord.getEggState());
                    }
                }

                for (AddChildRecord addChildRecord : addChildRecordList) {
                    if (Objects.equals(addChildRecord.getEpoch(), layEggRecord.getEpoch())){
                        viewRecordFrom.setAddChild(addChildRecord.getAddChildNum());
                    }
                }

            }

            viewRecordFromList.add(viewRecordFrom);

        }




        return viewRecordFromList;
    }

    /**
     *  异常登记
     */
    @Override
    public boolean abnormalRegistration(Integer number, Integer leftRight, Integer position, Long shedId, String errorType) {
        // 参数校验
        if (number <= 0 || leftRight<0 || position < 0 || position > 2 || shedId == null || errorType==null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        // 鸽笼信息
        QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("number", number);
        queryWrapper.eq("left_right", leftRight);
        queryWrapper.eq("position", position);
        queryWrapper.eq("shed_id", shedId);
        Cage cage = this.getOne(queryWrapper);

        // 更新
        UpdateWrapper<LayEggRecord> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("abnormal", errorType);
        updateWrapper.set("gmt_modified", new Date());
        updateWrapper.eq("cage_id", cage.getId());
        updateWrapper.eq("epoch", cage.getEpoch());

        return layEggRecordService.update(updateWrapper);
    }

    /**
     * 获取抽蛋信息列表
     * @param shedIdF
     * @param date
     * @return
     */
    @Override
    public List<NewLayEggRecordFrom> getTakeEggRecords(Long shedIdF, String cageNumMode, Date date, Integer type, Integer isOrder) {

        /**
         * type:
         * 0-全抽
         * 1-隔一窝一抽
         * 2-隔两窝一抽
         * 3-todo
         */
        // 参数校验
        if (date == null || shedIdF == null || cageNumMode == null || type == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式

        List<Cage> cageList = new ArrayList<>();
        // isOrder: 0-顺序模式
        // isOrder: 1-从1号鸽笼开始的相邻模式
        // isOrder: 2-从156号鸽笼开始的相邻模式
        if (isOrder == 0){
            // 查询出两天前录入的产蛋信息(默认模式，也就是顺序模式)
            QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("shed_id", shedIdF);
            queryWrapper.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper.isNull("take_or_hatch");
            queryWrapper.eq("if_exist", 0);
            queryWrapper.isNull("check_or_take_egg_time");
            if (cageNumMode.equals("1")){
                queryWrapper.eq("left_right", 0);
            }
            queryWrapper.like("lay_egg_time", dateFormat.format(date)); // 日期需要转成String
            queryWrapper.orderByAsc("number");
            cageList = this.list(queryWrapper);
        }else {
            // 查询出两天前录入的产蛋信息(相邻模式，需要分三次查找，编号为1-39的鸽笼、编号为118-156的鸽笼、其余中间鸽笼)
            // 获取1-39号鸽笼的信息
            QueryWrapper<Cage> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("shed_id", shedIdF);
            queryWrapper1.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper1.isNull("take_or_hatch");
            queryWrapper1.eq("if_exist", 0);
            queryWrapper1.isNull("check_or_take_egg_time");
            if (cageNumMode.equals("1")){
                queryWrapper1.eq("left_right", 0);
            }
            queryWrapper1.like("lay_egg_time", dateFormat.format(date)); // 日期需要转成String
            List<Integer> list1 = IntStream.rangeClosed(1, 39)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper1.in("number", list1);
            queryWrapper1.orderByAsc("number");
            List<Cage> cageList1 = this.list(queryWrapper1);

            // 获取40-117号鸽笼的信息
            QueryWrapper<Cage> queryWrapper2 = new QueryWrapper<>();
            queryWrapper2.eq("shed_id", shedIdF);
            queryWrapper2.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper2.isNull("take_or_hatch");
            queryWrapper2.eq("if_exist", 0);
            queryWrapper2.isNull("check_or_take_egg_time");
            if (cageNumMode.equals("1")){
                queryWrapper2.eq("left_right", 0);
            }
            queryWrapper2.like("lay_egg_time", dateFormat.format(date)); // 日期需要转成String
            List<Integer> list2 = IntStream.rangeClosed(40, 117)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper2.in("number", list2);
            queryWrapper2.orderByAsc("number");
            List<Cage> cageList2 = this.list(queryWrapper2);
            // 将40-117列表转为相邻模式
            List<Cage> cageList2end = getNeighborCagelist40to117(cageList2);

            // 获取118-156号鸽笼的信息
            QueryWrapper<Cage> queryWrapper3 = new QueryWrapper<>();
            queryWrapper3.eq("shed_id", shedIdF);
            queryWrapper3.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper3.isNull("take_or_hatch");
            queryWrapper3.eq("if_exist", 0);
            queryWrapper3.isNull("check_or_take_egg_time");
            if (cageNumMode.equals("1")){
                queryWrapper3.eq("left_right", 0);
            }
            queryWrapper3.like("lay_egg_time", dateFormat.format(date)); // 日期需要转成String
            List<Integer> list3 = IntStream.rangeClosed(118, 156)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper3.in("number", list3);
            queryWrapper3.orderByDesc("number");
            List<Cage> cageList3 = this.list(queryWrapper3);
            // isOrder: 1-从1号鸽笼开始的相邻模式
            if (isOrder == 1){
                cageList.addAll(cageList1);
                cageList.addAll(cageList2end);
                cageList.addAll(cageList3);
            } else if (isOrder == 2) {
                // isOrder: 2-从156号鸽笼开始的相邻模式
                cageList.addAll(cageList3);
                cageList.addAll(cageList2end);
                cageList.addAll(cageList1);
            }
        }

        List<NewLayEggRecordFrom> NewLayEggRecordFromList = new ArrayList<>();
        if (cageList.size() == 0){
            return NewLayEggRecordFromList;
        }

        // 查询所有产蛋日期为今天的产蛋记录
        QueryWrapper<LayEggRecord> layEggqueryWrapper = new QueryWrapper<>();
        layEggqueryWrapper.like("lay_egg_time", dateFormat.format(date));
        List<LayEggRecord> layEggRecordList = layEggRecordService.list(layEggqueryWrapper);

        for (Cage cage : cageList) {
            NewLayEggRecordFrom layEggRecordFrom = new NewLayEggRecordFrom();
            layEggRecordFrom.setId(cage.getId());
            layEggRecordFrom.setPanelCode(cage.getPanelCode());
            layEggRecordFrom.setNumber(cage.getNumber());
            layEggRecordFrom.setLeftRight(cage.getLeftRight());
            layEggRecordFrom.setPosition(cage.getPosition());
            // 产蛋间隔
            long diffInMillies = date.getTime() - cage.getResetTime().getTime();
            // 使用 TimeUnit 转换时间差为天数
            int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
            layEggRecordFrom.setInterval(diffInDays);
            layEggRecordFrom.setState(cage.getState());
            layEggRecordFrom.setLayEggTime(cage.getLayEggTime());
            layEggRecordFrom.setEpoch(cage.getEpoch());
            // 异常信息
            for (LayEggRecord layEggRecord : layEggRecordList) {
                if (Objects.equals(layEggRecord.getCageId(), cage.getId())){
                    layEggRecordFrom.setAbnormal(layEggRecord.getAbnormal());
                }
            }

            QueryWrapper<TakeEggRecord> beforeRecordWrapper = new QueryWrapper<>();
            beforeRecordWrapper.eq("cage_id", cage.getId());
            // 全抽模式
            if (type == 0){
                layEggRecordFrom.setTakeOrHatch(2); // 2表示 推荐抽蛋
            }
            // 隔一窝一抽
            if (type == 1){
                // 1.判断当前产蛋的窝次是否为1，第一窝不进行抽蛋，之后一窝进行抽蛋
                if (cage.getEpoch() == 1){
                    layEggRecordFrom.setTakeOrHatch(3); // 3表示 不推荐抽蛋
                }
                else {
                    // 2.当前窝次不为1，判断上一次是否抽蛋，抽蛋则此次不推荐，否则推荐
                    // 1（留）、2（抽）、3（留）、4（抽）、5（留）、6（抽）、7（留）
                    beforeRecordWrapper.eq("epoch", cage.getEpoch() - 1);
                    TakeEggRecord record = takeEggRecordService.getOne(beforeRecordWrapper);
                    // 抽蛋记录为空，说明上一次是留窝，所以这次需要进行推荐抽蛋
                    if (record == null){
                        layEggRecordFrom.setTakeOrHatch(2);
                        layEggRecordFrom.setCheckOrTakeEggTime(date);
                    }
                    else {
                        layEggRecordFrom.setTakeOrHatch(3);
                    }
                }
            }
            // 隔两窝一抽
            if (type == 2){
                // 1.判断当前产蛋的窝次是否为1或2，前两次不抽蛋，之后一次抽蛋
                if (cage.getEpoch() == 1 || cage.getEpoch() == 2){
                    layEggRecordFrom.setTakeOrHatch(3);
                }
                else if (cage.getEpoch() == 3){ // 第三窝推荐抽
                    layEggRecordFrom.setTakeOrHatch(2);
                }
                // 从第四窝开始
                else{
                    // 1（留）、2（留）、3（抽）、4（留）、5（留）、6（抽）、7（留）
                    beforeRecordWrapper.eq("epoch", cage.getEpoch() - 3);
                    TakeEggRecord record = takeEggRecordService.getOne(beforeRecordWrapper);
                    // 抽蛋记录为空，说明上一次是留窝，所以这次需要进行推荐抽蛋
                    if (record != null){
                        layEggRecordFrom.setTakeOrHatch(2);
                        layEggRecordFrom.setCheckOrTakeEggTime(date);
                    }
                    else {
                        layEggRecordFrom.setTakeOrHatch(3);
                    }
                }
            }
            NewLayEggRecordFromList.add(layEggRecordFrom);
        }
        return NewLayEggRecordFromList;
    }

    /**
     * 用于获取40-117鸽笼操作信息（相邻模式）
     * @param cageList2
     * @return
     */
    private List<Cage> getNeighborCagelist40to117(List<Cage> cageList2) {
        List<NeighborCage> list = neighborCageService.list();
        // 保存相邻关系
        List<Integer> inList = new ArrayList<>();
        int beginNumber = 40;
        for (int i = 40; i <= 117; i++){
            for (NeighborCage neighborCage : list) {
                // 若为40号鸽笼，直接添加到inList
                if (neighborCage.getNumber() == beginNumber){
                    inList.add(neighborCage.getNumber());
                    if (neighborCage.getNextNeedAdd() != null){
                        beginNumber = neighborCage.getNumber() - neighborCage.getNextNeedAdd();
//                        System.out.println("beginNumber: " + beginNumber);
                    }

                }
            }
            if (beginNumber == 79){
                break;
            }
        }
        List<Cage> cageList2end =  new ArrayList<>();
        for (int number : inList){
            for (Cage cage : cageList2) {
                if (cage.getNumber() == number)
                    cageList2end.add(cage);
            }
        }
        return cageList2end;
    }

    /**
     * 录入抽蛋信息
     * @param list
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addTakeEggRecordList(List<NewLayEggRecordFrom> list) {
        // 校验
        if (list.size() == 0){
            return true;
        }
        List<Cage> cageUpdateList = new ArrayList<>();
        List<TakeEggRecord> addTakeEggRecordList = new ArrayList<>();
        List<LayEggRecord> layEggRecordUpdateList = new ArrayList<>();
        for (NewLayEggRecordFrom layEggRecordFrom : list) {

            if (layEggRecordFrom.getTakeOrHatch() == 0){
                // 过滤出需要更新cage的抽蛋记录
                Cage cage = new Cage();
                cage.setId(layEggRecordFrom.getId());
                cage.setPanelCode(layEggRecordFrom.getPanelCode());
                cage.setLayEggTime(layEggRecordFrom.getLayEggTime());
                cage.setTakeOrHatch(0);
                cage.setCheckOrTakeEggTime(new Date());
                cage.setGmtModified(new Date());
                cageUpdateList.add(cage);

                // 过滤出需要添加take_egg_record的抽蛋记录
                TakeEggRecord takeEggRecord = new TakeEggRecord();
                takeEggRecord.setGmtCreate(new Date()); //相当于抽蛋时间
                takeEggRecord.setGmtModified(new Date());
                takeEggRecord.setVersion(0);
                takeEggRecord.setEpoch(layEggRecordFrom.getEpoch());
                takeEggRecord.setCageId(layEggRecordFrom.getId());
                addTakeEggRecordList.add(takeEggRecord);

            }
            // 过滤出需要需要跟新的错误信息的抽蛋记录
            if (layEggRecordFrom.getAbnormal() != null){
                QueryWrapper<LayEggRecord> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("cage_id", layEggRecordFrom.getId());
                queryWrapper.eq("epoch", layEggRecordFrom.getEpoch());
                LayEggRecord layEggRecord = layEggRecordService.getOne(queryWrapper);

                layEggRecord.setAbnormal(layEggRecordFrom.getAbnormal());
                layEggRecord.setGmtModified(new Date());
                layEggRecordUpdateList.add(layEggRecord);
            }

        }
        // 更新cage的take_or_hatch=0,check_or_take_egg_time
        this.saveOrUpdateBatch(cageUpdateList);

        // 更新lay_egg_record中的abnormal字段
        layEggRecordService.saveOrUpdateBatch(layEggRecordUpdateList);

        // 添加take_egg_record记录
        takeEggRecordService.saveBatch(addTakeEggRecordList);

        return true;
    }


    /**
     * 获取需要照蛋的列表
     * @param shedIdF
     * @param dateF
     * @return
     */
    @Override
    public List<NewLayEggRecordFrom> getLightEggRecords(Long shedIdF, String cageNumMode, Date dateF, Integer isOrder) {

        // 参数校验
        if (dateF == null || cageNumMode == null || shedIdF == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式

        List<Cage> cageList = new ArrayList<>();
        // 查询出日期为dateFormat录入的产蛋信息
        if (isOrder == 0){
            QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("shed_id", shedIdF);
            queryWrapper.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper.eq("left_right", 0);
            }
            queryWrapper.isNull("take_or_hatch");
            queryWrapper.isNull("check_or_take_egg_time");
            queryWrapper.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            queryWrapper.orderByAsc("number");
            cageList = this.list(queryWrapper);
        }else {
            // 查询出日期为dateFormat录入的产蛋信息(相邻模式，需要分三次查找，编号为1-39的鸽笼、编号为118-156的鸽笼、其余中间鸽笼)
            // 获取1-39号鸽笼的信息
            QueryWrapper<Cage> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("shed_id", shedIdF);
            queryWrapper1.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper1.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper1.eq("left_right", 0);
            }
            queryWrapper1.isNull("take_or_hatch");
            queryWrapper1.isNull("check_or_take_egg_time");
            queryWrapper1.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            List<Integer> list1 = IntStream.rangeClosed(1, 39)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper1.in("number", list1);
            queryWrapper1.orderByAsc("number");
            List<Cage> cageList1 = this.list(queryWrapper1);

            // 获取40-117号鸽笼的信息
            QueryWrapper<Cage> queryWrapper2 = new QueryWrapper<>();
            queryWrapper2.eq("shed_id", shedIdF);
            queryWrapper2.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper2.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper2.eq("left_right", 0);
            }
            queryWrapper2.isNull("take_or_hatch");
            queryWrapper2.isNull("check_or_take_egg_time");
            queryWrapper2.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            List<Integer> list2 = IntStream.rangeClosed(40, 117)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper2.in("number", list2);
            queryWrapper2.orderByAsc("number");
            List<Cage> cageList2 = this.list(queryWrapper2);
            // 将40-117列表转为相邻模式
            List<Cage> cageList2end = getNeighborCagelist40to117(cageList2);

            // 获取118-156号鸽笼的信息
            QueryWrapper<Cage> queryWrapper3 = new QueryWrapper<>();
            queryWrapper3.eq("shed_id", shedIdF);
            queryWrapper3.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper3.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper3.eq("left_right", 0);
            }
            queryWrapper3.isNull("take_or_hatch");
            queryWrapper3.isNull("check_or_take_egg_time");
            queryWrapper3.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            List<Integer> list3 = IntStream.rangeClosed(118, 156)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper3.in("number", list3);
            queryWrapper3.orderByDesc("number");
            List<Cage> cageList3 = this.list(queryWrapper3);
            // isOrder: 1-从1号鸽笼开始的相邻模式
            if (isOrder == 1){
                cageList.addAll(cageList1);
                cageList.addAll(cageList2end);
                cageList.addAll(cageList3);
            } else if (isOrder == 2) {
                // isOrder: 2-从156号鸽笼开始的相邻模式
                cageList.addAll(cageList3);
                cageList.addAll(cageList2end);
                cageList.addAll(cageList1);
            }
        }


        List<NewLayEggRecordFrom> newLayEggRecordFromList = new ArrayList<>();

        if (cageList.size() == 0){
            return newLayEggRecordFromList;
        }

        // 查询所有产蛋日期为今天的产蛋记录
        QueryWrapper<LayEggRecord> layEggqueryWrapper = new QueryWrapper<>();
        layEggqueryWrapper.like("lay_egg_time", dateFormat.format(dateF));
        List<LayEggRecord> layEggRecordList = layEggRecordService.list(layEggqueryWrapper);

        for (Cage cage : cageList) {
            NewLayEggRecordFrom layEggRecordFrom = new NewLayEggRecordFrom();
            layEggRecordFrom.setId(cage.getId());
            layEggRecordFrom.setPanelCode(cage.getPanelCode());
            layEggRecordFrom.setNumber(cage.getNumber());
            layEggRecordFrom.setLeftRight(cage.getLeftRight());
            layEggRecordFrom.setPosition(cage.getPosition());
            // 产蛋间隔
            long diffInMillies = dateF.getTime() - cage.getResetTime().getTime();
            // 使用 TimeUnit 转换时间差为天数
            int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
            layEggRecordFrom.setInterval(diffInDays);
            layEggRecordFrom.setState(cage.getState());
            layEggRecordFrom.setLayEggTime(cage.getLayEggTime());
            layEggRecordFrom.setEpoch(cage.getEpoch());
            // 异常信息
            for (LayEggRecord layEggRecord : layEggRecordList) {
                if (Objects.equals(layEggRecord.getCageId(), cage.getId())) {
                    layEggRecordFrom.setAbnormal(layEggRecord.getAbnormal());
                }
            }
            newLayEggRecordFromList.add(layEggRecordFrom);
        }

        return newLayEggRecordFromList;
    }


    /**
     * 录入照蛋信息
     * @param list
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addLightEggRecordList(List<NewLayEggRecordFrom> list) {
        // 参数校验
        // 校验
        if (list.size() == 0){
            return true;
        }

        List<Cage> cageUpdateList = new ArrayList<>();
        List<CheckEggRecord> addCheckEggRecordList = new ArrayList<>();
        List<LayEggRecord> layEggRecordUpdateList = new ArrayList<>();


        for (NewLayEggRecordFrom layEggRecordFrom : list) {
            if (layEggRecordFrom.getLightEgg() != null){
                Cage cage = new Cage();
                cage.setId(layEggRecordFrom.getId());
                cage.setPanelCode(layEggRecordFrom.getPanelCode());
                cage.setLayEggTime(layEggRecordFrom.getLayEggTime());
                cage.setTakeOrHatch(1);
                cage.setCheckOrTakeEggTime(new Date());
                cage.setGmtModified(new Date());
                cageUpdateList.add(cage);

                CheckEggRecord checkEggRecord = new CheckEggRecord();
                checkEggRecord.setEggState(layEggRecordFrom.getLightEgg());
                checkEggRecord.setGmtCreate(new Date());
                checkEggRecord.setGmtModified(new Date());
                checkEggRecord.setVersion(0);
                checkEggRecord.setEpoch(layEggRecordFrom.getEpoch());
                checkEggRecord.setCageId(layEggRecordFrom.getId());
                addCheckEggRecordList.add(checkEggRecord);
            }


            // 过滤出需要需要跟新的错误信息的抽蛋记录
            if (layEggRecordFrom.getAbnormal() != null){
                QueryWrapper<LayEggRecord> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("cage_id", layEggRecordFrom.getId());
                queryWrapper.eq("epoch", layEggRecordFrom.getEpoch());
                LayEggRecord layEggRecord = layEggRecordService.getOne(queryWrapper);

                layEggRecord.setAbnormal(layEggRecordFrom.getAbnormal());
                layEggRecord.setGmtModified(new Date());
                layEggRecordUpdateList.add(layEggRecord);
            }
        }

        // 更新cage表check_or_take_egg_time、gmt_modified、take_or_hatch=1
        this.saveOrUpdateBatch(cageUpdateList);
        // 更新lay_egg_record中的abnormal字段
        layEggRecordService.saveOrUpdateBatch(layEggRecordUpdateList);
        // 添加light_egg_record记录
        checkEggRecordService.saveBatch(addCheckEggRecordList);

        return true;
    }

    /**
     * 获取加仔列表
     * @param shedIdF
     * @param dateF
     * @return
     */
    @Override
    public List<NewLayEggRecordFrom> getAddCubRecords(Long shedIdF, String cageNumMode, Date dateF, Integer isOrder) {

        // 参数校验
        if (dateF == null || cageNumMode == null || shedIdF == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 定义日期格式

        List<Cage> cageList = new ArrayList<>();
        if (isOrder == 0){
            // 查询出两天前录入的产蛋信息
            QueryWrapper<Cage> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("shed_id", shedIdF);
            queryWrapper.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper.eq("take_or_hatch", 1); // 孵蛋记录
            queryWrapper.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper.eq("left_right", 0);
            }
            queryWrapper.isNull("add_child_time");
            queryWrapper.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            queryWrapper.orderByAsc("number");
            cageList = this.list(queryWrapper);
        }else {
            // 查询出日期为dateFormat录入的产蛋信息(相邻模式，需要分三次查找，编号为1-39的鸽笼、编号为118-156的鸽笼、其余中间鸽笼)
            // 获取1-39号鸽笼的信息
            QueryWrapper<Cage> queryWrapper1 = new QueryWrapper<>();
            queryWrapper1.eq("shed_id", shedIdF);
            queryWrapper1.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper1.eq("take_or_hatch", 1); // 孵蛋记录
            queryWrapper1.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper1.eq("left_right", 0);
            }
            queryWrapper1.isNull("add_child_time");
            queryWrapper1.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            List<Integer> list1 = IntStream.rangeClosed(1, 39)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper1.in("number", list1);
            queryWrapper1.orderByAsc("number");
            List<Cage> cageList1 = this.list(queryWrapper1);

            // 获取40-117号鸽笼的信息
            QueryWrapper<Cage> queryWrapper2 = new QueryWrapper<>();
            queryWrapper2.eq("shed_id", shedIdF);
            queryWrapper2.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper2.eq("take_or_hatch", 1); // 孵蛋记录
            queryWrapper2.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper2.eq("left_right", 0);
            }
            queryWrapper2.isNull("add_child_time");
            queryWrapper2.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            List<Integer> list2 = IntStream.rangeClosed(40, 117)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper2.in("number", list2);
            queryWrapper2.orderByAsc("number");
            List<Cage> cageList2 = this.list(queryWrapper2);
            // 将40-117列表转为相邻模式
            List<Cage> cageList2end = getNeighborCagelist40to117(cageList2);

            // 获取118-156号鸽笼的信息
            QueryWrapper<Cage> queryWrapper3 = new QueryWrapper<>();
            queryWrapper3.eq("shed_id", shedIdF);
            queryWrapper3.eq("state", 1);  // 状态为下蛋的记录
            queryWrapper3.eq("take_or_hatch", 1); // 孵蛋记录
            queryWrapper3.eq("if_exist", 0);
            if (cageNumMode.equals("1")){
                queryWrapper3.eq("left_right", 0);
            }
            queryWrapper3.isNull("add_child_time");
            queryWrapper3.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            queryWrapper3.like("lay_egg_time", dateFormat.format(dateF)); // 日期需要转成String
            List<Integer> list3 = IntStream.rangeClosed(118, 156)
                    .boxed()
                    .collect(Collectors.toList());
            queryWrapper3.in("number", list3);
            queryWrapper3.orderByDesc("number");
            List<Cage> cageList3 = this.list(queryWrapper3);
            // isOrder: 1-从1号鸽笼开始的相邻模式
            if (isOrder == 1){
                cageList.addAll(cageList1);
                cageList.addAll(cageList2end);
                cageList.addAll(cageList3);
            } else if (isOrder == 2) {
                // isOrder: 2-从156号鸽笼开始的相邻模式
                cageList.addAll(cageList3);
                cageList.addAll(cageList2end);
                cageList.addAll(cageList1);
            }
        }

        List<NewLayEggRecordFrom> newLayEggRecordFromList = new ArrayList<>();

        if (cageList.size() == 0){
            return newLayEggRecordFromList;
        }

        // 查询所有产蛋日期为今天的产蛋记录
        QueryWrapper<LayEggRecord> layEggqueryWrapper = new QueryWrapper<>();
        layEggqueryWrapper.like("lay_egg_time", dateFormat.format(dateF));
        List<LayEggRecord> layEggRecordList = layEggRecordService.list(layEggqueryWrapper);

        // 查询照蛋日期为：产蛋+5天的日期(也就是当前天数-13天)
        // 创建一个日历对象
        Calendar calendar = Calendar.getInstance();
        // 减去13天
        calendar.add(Calendar.DAY_OF_YEAR, -13);
        Date after5Days = calendar.getTime();
        QueryWrapper<CheckEggRecord> checkEggRecordQueryWrapper = new QueryWrapper<>();
        checkEggRecordQueryWrapper.like("gmt_create", dateFormat.format(after5Days));
        List<CheckEggRecord> checkEggRecordList = checkEggRecordService.list(checkEggRecordQueryWrapper);

        for (Cage cage : cageList) {
            NewLayEggRecordFrom layEggRecordFrom = new NewLayEggRecordFrom();
            layEggRecordFrom.setId(cage.getId());
            layEggRecordFrom.setPanelCode(cage.getPanelCode());
            layEggRecordFrom.setNumber(cage.getNumber());
            layEggRecordFrom.setLeftRight(cage.getLeftRight());
            layEggRecordFrom.setPosition(cage.getPosition());
            // 产蛋间隔
            long diffInMillies = dateF.getTime() - cage.getResetTime().getTime();
            // 使用 TimeUnit 转换时间差为天数
            int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
            layEggRecordFrom.setInterval(diffInDays);
            layEggRecordFrom.setState(cage.getState());
            layEggRecordFrom.setLayEggTime(cage.getLayEggTime());
            layEggRecordFrom.setEpoch(cage.getEpoch());

            // 照蛋信息
            for (CheckEggRecord checkEggRecord : checkEggRecordList) {
                if (Objects.equals(checkEggRecord.getCageId(), cage.getId())){
                    layEggRecordFrom.setLightEgg(checkEggRecord.getEggState());
                }
            }

            // 异常信息
            for (LayEggRecord layEggRecord : layEggRecordList) {
                if (Objects.equals(layEggRecord.getCageId(), cage.getId())) {
                    layEggRecordFrom.setAbnormal(layEggRecord.getAbnormal());
                }
            }
            newLayEggRecordFromList.add(layEggRecordFrom);
        }

        return newLayEggRecordFromList;

    }


    /**
     * 录入加仔信息
     * @param list
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addAddCubRecordList(List<NewLayEggRecordFrom> list) {
        // 参数校验
        // 校验
        if (list.size() == 0){
            return true;
        }

        List<Cage> cageUpdateList = new ArrayList<>();
        List<AddChildRecord> addChildRecordList = new ArrayList<>();
        List<LayEggRecord> layEggRecordUpdateList = new ArrayList<>();


        for (NewLayEggRecordFrom layEggRecordFrom : list) {
            if (layEggRecordFrom.getAddChild() != null){
                // lay_egg_time=null、take_or_hatch=null、check_or_take_egg_time=null、add_child_time=null
                Cage cage = new Cage();
                cage.setId(layEggRecordFrom.getId());
                cage.setState(0);
                cage.setPanelCode(layEggRecordFrom.getPanelCode());
                cage.setGmtModified(new Date());
                cage.setCubNumber(0);
                cage.setLayEggTime(null);
                cage.setTakeOrHatch(null);
                cage.setCheckOrTakeEggTime(null);
                cage.setAddChildTime(new Date());
                cageUpdateList.add(cage);

                AddChildRecord addChildRecord = new AddChildRecord();
                addChildRecord.setAddChildNum(layEggRecordFrom.getAddChild());
                addChildRecord.setGmtCreate(new Date());
                addChildRecord.setGmtModified(new Date());
                addChildRecord.setVersion(0);
                addChildRecord.setEpoch(layEggRecordFrom.getEpoch());
                addChildRecord.setCageId(layEggRecordFrom.getId());
                addChildRecordList.add(addChildRecord);
            }

            // 过滤出需要需要跟新的错误信息的抽蛋记录
            if (layEggRecordFrom.getAbnormal() != null){
                QueryWrapper<LayEggRecord> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("cage_id", layEggRecordFrom.getId());
                queryWrapper.eq("epoch", layEggRecordFrom.getEpoch());
                LayEggRecord layEggRecord = layEggRecordService.getOne(queryWrapper);

                layEggRecord.setAbnormal(layEggRecordFrom.getAbnormal());
                layEggRecord.setGmtModified(new Date());
                layEggRecordUpdateList.add(layEggRecord);
            }
        }

        // 更新cage表state=0、gmt_modified、
        // lay_egg_time=null、take_or_hatch=null、check_or_take_egg_time=null、add_child_time=null
        this.saveOrUpdateBatch(cageUpdateList);
        // 更新lay_egg_record中的abnormal字段
        layEggRecordService.saveOrUpdateBatch(layEggRecordUpdateList);
        // 添加light_egg_record记录
        addChildRecordService.saveBatch(addChildRecordList);

        return true;
    }

    /**
     * 获取淘汰列表
     * @param shedId
     * @return
     */
    @Override
    public List<NewBreedPigeonElimination> getBreedPigeonEliminationList(Long shedId, Integer cageNumModeF) {
        return cageDao.getBreedPigeonEliminationList(shedId, cageNumModeF);
    }

    /**
     * 淘汰种鸽
     * @param cageIdF
     * @return
     */
    @Override
    public boolean eliminatCage(Long cageIdF) {

        UpdateWrapper<Cage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("if_exist", 1);
        updateWrapper.set("gmt_modified", new Date());
        updateWrapper.eq("id", cageIdF);
        this.update(updateWrapper);
        return true;
    }

    /**
     * 补笼操作
     * @param shedIdF
     * @param cageIdF
     * @return
     */
    @Override
    public boolean breedAddCub(Long shedIdF, Long cageIdF) {
        // 对鸽笼数据进行重置
        UpdateWrapper<Cage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("state", 0);
        updateWrapper.set("epoch", 0);
        updateWrapper.set("lay_egg_time", null);
        updateWrapper.set("take_or_hatch", null);
        updateWrapper.set("check_or_take_egg_time", null);
        updateWrapper.set("reset_time", new Date());
        updateWrapper.set("if_exist", 0);
        updateWrapper.set("gmt_modified", new Date());
        updateWrapper.set("add_child_time", null);
        updateWrapper.eq("shed_id", shedIdF);
        updateWrapper.eq("id", cageIdF);
        return this.update(updateWrapper);
    }


    /**
     * 获取数据报表信息
     * @param shedId
     * @param date
     * @return
     */
    @Override
    public DataReportNumVo getDataReportNum(Long shedId, String date) {

        DataReportNumVo dataReportNumVo = new DataReportNumVo();
        // 产蛋数量
        Integer layEggNum = cageDao.getLayEggNum(shedId, date);
        dataReportNumVo.setLayEggNum(layEggNum);

        // 抽蛋数量
        Integer takeEggNum = cageDao.getTakeEggNum(shedId, date);
        dataReportNumVo.setTakeEggNum(takeEggNum);

        // 照蛋数量
        Integer lightEggNum = cageDao.getLightEggNum(shedId, date);
        dataReportNumVo.setLightEggNum(lightEggNum);

        // 加仔数量, type=0查询加仔3、type=1查询加仔4
        Integer add3CubNum = cageDao.getAdd3Or4CubNum(shedId, date, 0);
        Integer add4CubNum = cageDao.getAdd3Or4CubNum(shedId, date, 1);
        Integer allAddCubNum = add3CubNum*3 + add4CubNum*4;
        dataReportNumVo.setAddCubNum(allAddCubNum);

        // 异常数量
        Integer errorNum = cageDao.getErrorNum(shedId, date);
        dataReportNumVo.setErrorNum(errorNum);

        // 空笼数量 type=1 空笼
        Integer emptyCageNum = cageDao.getIsEmptyCageNum(shedId, 1);
        dataReportNumVo.setEmptyCageNum(emptyCageNum);

        // 存栏数量（非空笼） type=0 非空笼
        Integer notEmptyCageNum = cageDao.getIsEmptyCageNum(shedId, 0);
        dataReportNumVo.setNotEmptyCageNum(notEmptyCageNum);
        // 存栏数量（非空笼）
        return dataReportNumVo;
    }

    /**
     * 获取数据报表中图表中的异常信息
     * @param shedId
     * @param date
     * @return
     */
    @Override
    public List<Map<String, Object>> getDataReportErrorDatas(Long shedId, String date, String errorType) {
        List<Map<String, Object>> list = cageDao.getDataReportErrorDatas(shedId, date, errorType);
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bandingCageList(List<Cage> cageList) {
        return this.saveOrUpdateBatch(cageList);
    }
}
