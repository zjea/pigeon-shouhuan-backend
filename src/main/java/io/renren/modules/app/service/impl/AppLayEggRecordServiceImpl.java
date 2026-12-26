package io.renren.modules.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.renren.modules.app.dao.AppLayEggRecordDao;
import io.renren.modules.app.dao.AppPigeonCageDao;
import io.renren.modules.app.entity.AppLayEggRecordEntity;
import io.renren.modules.app.entity.AppPigeonCageEntity;
import io.renren.modules.app.entity.vo.PigeonErrorVo;
import io.renren.modules.app.form.LayEggRecordFrom;
import io.renren.modules.app.service.AppLayEggRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service("appLayEggRecordService")
public class AppLayEggRecordServiceImpl extends ServiceImpl<AppLayEggRecordDao, AppLayEggRecordEntity> implements AppLayEggRecordService {

    @Autowired
    private AppLayEggRecordDao appLayEggRecordDao;

    @Autowired
    private AppPigeonCageDao appPigeonCageDao;

    @Override
    public List<LayEggRecordFrom> getLayEggRecordByDateAndUserId(Long userId, Long shedId, Date date) {
        // 查询出当天录入的产蛋信息，但是信息不包括产蛋间隔
//        QueryWrapper<Object> wrapper = new QueryWrapper<>();

        List<LayEggRecordFrom> list = appLayEggRecordDao.selectList(userId,shedId,date);

        // 进行产蛋间隔计算
        for (LayEggRecordFrom layEggRecordFrom : list){
            // 更具鸽笼id取查询该鸽笼上一次的产蛋记录
            Long cageId = layEggRecordFrom.getCageId();
            QueryWrapper<AppLayEggRecordEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("cage_id",cageId)
                            .orderByAsc(false,"date")
                            .lt("date",date)
                            .last("LIMIT 1");
            AppLayEggRecordEntity appLayEggRecordEntity = appLayEggRecordDao.selectOne(queryWrapper);
            // 若无上一次的产蛋记录，产蛋间隔设置为0
            if (appLayEggRecordEntity == null){
                layEggRecordFrom.setInterval(0);
            }else {
                Date beforeDate = appLayEggRecordEntity.getDate();
                // 得出产蛋间隔，当天产蛋记录的时间-上一次产蛋记录的时间
                long diffInMillies = date.getTime() - beforeDate.getTime();
                // 使用 TimeUnit 转换时间差为天数
                int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
                layEggRecordFrom.setInterval(diffInDays);
            }
        }
        return list;
    }

    @Override
    public String addLayEggRecord(Long userId, Long shedId, Date date, String label) {
        // 先根据label查询出绑定的鸽笼信息
        QueryWrapper<AppPigeonCageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("label",label)
                .eq("shed_id",shedId)
                .eq("create_user_id",userId)
                .eq("status",1);
        AppPigeonCageEntity appPigeonCageEntity = appPigeonCageDao.selectOne(queryWrapper);
//        appLayEggRecordDao.addLayEggRecord();
        AppLayEggRecordEntity layEggRecord = new AppLayEggRecordEntity();

        // 添加产蛋记录,默认添加时pumping_egg为0
        layEggRecord.setId(null);
        layEggRecord.setCageId(appPigeonCageEntity.getId());
        layEggRecord.setDate(date);
        layEggRecord.setCreateUserId(userId);
        layEggRecord.setCreateTime(new Date());
        layEggRecord.setEpoch(appPigeonCageEntity.getEpoch()+1);
        layEggRecord.setCageCode(appPigeonCageEntity.getCageCode());
        layEggRecord.setPumpingEgg(0);
        int insert = appLayEggRecordDao.insert(layEggRecord);
        int update = 0;
        // 添加成功在进行rpoch+1
        if (insert == 1){
            // pigeon_cage的epoch加1
            UpdateWrapper<AppPigeonCageEntity> updateWrapper = new UpdateWrapper<>();
            updateWrapper.set("epoch",appPigeonCageEntity.getEpoch()+1)
                    .eq("id",appPigeonCageEntity.getId());
            update = appPigeonCageDao.update(appPigeonCageEntity, updateWrapper);
        }
        if (insert ==1 && update==1){
            return appPigeonCageEntity.getCageCode();
        }
       return "error";
    }

    @Override
    public List<LayEggRecordFrom> getTakeEggRecordByDateAndUserId(Long userId, Long shedId, Date date) {

        // 查询出两天前录入的产蛋信息
        List<LayEggRecordFrom> list = getLayEggRecordByDateAndUserId(userId,shedId,date);
        /**
         * 一、根据这个规则来设置是否推荐抽蛋
         *
         * 1.加仔后第二次产蛋，12天以内必须抽；12_13可以调；（可抽可留），13天以后留。
         *
         * 2.加仔后第一次产蛋，间隔40天以内必须抽，40-45可以调，45天以后必须留。
         *
         * 3.鸽笼第一次产蛋，必须抽
         * 注意：这里的LayEggRecordFrom实体中pumpingEgg属性只有在抽蛋页面查询数据时，
         * 可以使用2表示推荐抽蛋，3表示不推荐抽蛋，4表示可抽蛋、可不抽
         */
        for (LayEggRecordFrom layEggRecordFrom : list){
            // pumpingEgg为1，直接跳过
            if (layEggRecordFrom.getPumpingEgg() == 1){
                continue;
            }else {
                // 1.根据上面的规则，若现在这个鸽笼的窝次为1，表示鸽笼第一次产蛋，则直接推荐抽蛋
                if (layEggRecordFrom.getEpoch() == 1){
                    layEggRecordFrom.setPumpingEgg(2);
                }else {
                    // 2.需要查这个鸽笼上一次加仔的时候的窝次，再使用现在这个鸽笼的窝次减去上一次加仔的时候的窝次得到：现在是加仔后第一次产蛋还是加仔后第二次产蛋
                    // 2.1 查这个根据鸽笼id查询鸽笼上一次加仔的记录
                    QueryWrapper<AppLayEggRecordEntity> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("cage_id",layEggRecordFrom.getCageId())
                            .isNotNull("add_child")
                            .orderByAsc(false,"date")
                            .lt("date",date)
                            .last("LIMIT 1");
                    AppLayEggRecordEntity appLayEggRecordEntity = appLayEggRecordDao.selectOne(queryWrapper);
                    System.out.println("产蛋间隔为："+layEggRecordFrom.getInterval());
                    // 2.2 得到鸽笼上一次加仔的时候的窝次
                    Integer lastTimeAddChildEpoch = appLayEggRecordEntity.getEpoch();
                    // 2.3 使用现在这个鸽笼的窝次减去上一次加仔的时候的窝次得到：现在是加仔后第一次产蛋还是加仔后第二次产蛋
                    Integer epochDifference =  layEggRecordFrom.getEpoch() - lastTimeAddChildEpoch;
                    // 2.4 判断是加仔后的第几次产蛋
                    if (epochDifference == 1){
                        // 加仔后第一次产蛋，间隔40天以内必须抽，40-45可以调，45天以后必须留。
                        if (layEggRecordFrom.getInterval() < 40){
                            layEggRecordFrom.setPumpingEgg(2);  // 推荐抽蛋
                        }else if (layEggRecordFrom.getInterval() >= 40 && layEggRecordFrom.getInterval() <= 45){
                            layEggRecordFrom.setPumpingEgg(4); // 可抽可留
                        }else if (layEggRecordFrom.getInterval() > 45){
                            layEggRecordFrom.setPumpingEgg(3); // 不推荐抽蛋
                        }
                    }else if (epochDifference == 2){
                        // 加仔后第二次产蛋，12天以内必须抽；12_13可以调；（可抽可留），13天以后留。
                        if (layEggRecordFrom.getInterval() < 12){
                            layEggRecordFrom.setPumpingEgg(2);  // 推荐抽蛋
                        }else if (layEggRecordFrom.getInterval() >= 12 && layEggRecordFrom.getInterval() <= 13){
                            layEggRecordFrom.setPumpingEgg(4); // 可抽可留
                        }else if (layEggRecordFrom.getInterval() > 13){
                            layEggRecordFrom.setPumpingEgg(3); // 不推荐抽蛋
                        }
                    }

                }
            }

        }
        System.out.println(list);
        return list;
    }

    @Override
    public String addTakeEggRecord(Long userId, Long shedId, Date date, String label) {
        // 先根据label查询出绑定的鸽笼信息
        QueryWrapper<AppPigeonCageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("label",label)
                .eq("shed_id",shedId)
                .eq("create_user_id",userId)
                .eq("status",1);
        AppPigeonCageEntity appPigeonCageEntity = appPigeonCageDao.selectOne(queryWrapper);


        UpdateWrapper<AppLayEggRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("pumping_egg",1)
                .eq("date",date)
                .eq("cage_id",appPigeonCageEntity.getId());
        AppLayEggRecordEntity appLayEggRecordEntity = new AppLayEggRecordEntity();
        int update = appLayEggRecordDao.update(appLayEggRecordEntity, updateWrapper);
        if (update == 1){
            return appPigeonCageEntity.getCageCode();
        }

        return "error";
    }

    @Override
    public List<LayEggRecordFrom> getIrradiatedEggRecordByDateAndUserId(Long userId, Long shedId, Date date) {
        // 查询出当天录入的产蛋信息，但是信息不包括产蛋间隔
        List<LayEggRecordFrom> list = appLayEggRecordDao.selectIrradiateList(userId,shedId,date);

        // 进行产蛋间隔计算
        for (LayEggRecordFrom layEggRecordFrom : list){
            // 更具鸽笼id取查询该鸽笼上一次的产蛋记录
            Long cageId = layEggRecordFrom.getCageId();
            QueryWrapper<AppLayEggRecordEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("cage_id",cageId)
                    .orderByAsc(false,"date")
                    .lt("date",date)
                    .last("LIMIT 1");
            AppLayEggRecordEntity appLayEggRecordEntity = appLayEggRecordDao.selectOne(queryWrapper);
            // 若无上一次的产蛋记录，产蛋间隔设置为0
            if (appLayEggRecordEntity == null){
                layEggRecordFrom.setInterval(0);
            }else {
                Date beforeDate = appLayEggRecordEntity.getDate();
                // 得出产蛋间隔，当天产蛋记录的时间-上一次产蛋记录的时间
                long diffInMillies = date.getTime() - beforeDate.getTime();
                // 使用 TimeUnit 转换时间差为天数
                int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
                layEggRecordFrom.setInterval(diffInDays);
            }
        }
        return list;
    }

    @Override
    public String addLightEggRecord(Long userId, Long shedId, Date date, String label, String lightEggType) {
        // 先根据label查询出绑定的鸽笼信息
        QueryWrapper<AppPigeonCageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("label",label)
                .eq("shed_id",shedId)
                .eq("create_user_id",userId)
                .eq("status",1);
        AppPigeonCageEntity appPigeonCageEntity = appPigeonCageDao.selectOne(queryWrapper);


        UpdateWrapper<AppLayEggRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("light_egg",lightEggType)
                .eq("date",date)
                .eq("cage_id",appPigeonCageEntity.getId());
        AppLayEggRecordEntity appLayEggRecordEntity = new AppLayEggRecordEntity();
        int update = appLayEggRecordDao.update(appLayEggRecordEntity, updateWrapper);
        if (update == 1){
            return appPigeonCageEntity.getCageCode();
        }

        return "error";
    }

    @Override
    public List<LayEggRecordFrom> getAddCubRecordByDateAndUserId(Long userId, Long shedId, Date date) {
        // 查询出当天录入的产蛋信息，但是信息不包括产蛋间隔
        List<LayEggRecordFrom> list = appLayEggRecordDao.selectCubList(userId,shedId,date);

        // 进行产蛋间隔计算
        for (LayEggRecordFrom layEggRecordFrom : list){
            // 更具鸽笼id取查询该鸽笼上一次的产蛋记录
            Long cageId = layEggRecordFrom.getCageId();
            QueryWrapper<AppLayEggRecordEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("cage_id",cageId)
                    .orderByAsc(false,"date")
                    .lt("date",date)
                    .last("LIMIT 1");
            AppLayEggRecordEntity appLayEggRecordEntity = appLayEggRecordDao.selectOne(queryWrapper);
            // 若无上一次的产蛋记录，产蛋间隔设置为0
            if (appLayEggRecordEntity == null){
                layEggRecordFrom.setInterval(0);
            }else {
                Date beforeDate = appLayEggRecordEntity.getDate();
                // 得出产蛋间隔，当天产蛋记录的时间-上一次产蛋记录的时间
                long diffInMillies = date.getTime() - beforeDate.getTime();
                // 使用 TimeUnit 转换时间差为天数
                int diffInDays = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
                layEggRecordFrom.setInterval(diffInDays);
            }
        }
        return list;
    }

    @Override
    public String addAddCubRecord(Long userId, Long shedId, Date date, String label, String addCubType) {
        // 先根据label查询出绑定的鸽笼信息
        QueryWrapper<AppPigeonCageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("label",label)
                .eq("shed_id",shedId)
                .eq("create_user_id",userId)
                .eq("status",1);
        AppPigeonCageEntity appPigeonCageEntity = appPigeonCageDao.selectOne(queryWrapper);


        UpdateWrapper<AppLayEggRecordEntity> updateWrapper = new UpdateWrapper<>();
        updateWrapper.set("add_child",addCubType)
                .eq("date",date)
                .eq("cage_id",appPigeonCageEntity.getId());
        AppLayEggRecordEntity appLayEggRecordEntity = new AppLayEggRecordEntity();
        int update = appLayEggRecordDao.update(appLayEggRecordEntity, updateWrapper);
        if (update == 1){
            return appPigeonCageEntity.getCageCode();
        }

        return "error";
    }

    @Override
    public List<LayEggRecordFrom> getViewRecordList(String cageCode, Long shedId, Long userId) {
        // 查询出鸽笼的录入信息，但是信息不包括产蛋间隔,结果按照epoch窝次升序
        List<LayEggRecordFrom> list = appLayEggRecordDao.selectViewRecordList(userId,shedId,cageCode);
        // 进行产蛋间隔计算
        for (int i = 0; i<list.size(); i++){
            // 窝次为1表示其产蛋间隔为0
            if (list.get(i).getEpoch() == 1){
                list.get(i).setInterval(0);
            }else {
                // 否则减去上一次的产蛋日期作为间隔
                long diffInMillies = list.get(i).getDate().getTime() - list.get(i-1).getDate().getTime();
                // 使用 TimeUnit 转换时间差为天数
                int interval = Math.toIntExact(TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS));
                list.get(i).setInterval(interval);
            }
        }
        return list;
    }


    @Override
    public Map<String, Object> getDataReportNum(Long userId, Long shedId, String date) {

        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        // 产蛋数量
        Integer layEggNum = appLayEggRecordDao.getLayEggNum(userId,shedId,date);
        map.put("layEggNum",layEggNum);


        // 抽蛋数量
        Integer takeEggNum = appLayEggRecordDao.getTakeEggNum(userId,shedId,date);
//        Map<String, Object> takeEggMap = new HashMap<>();
        map.put("takeEggNum",takeEggNum);
//        list.add(takeEggMap);

        // 照蛋数量
        Integer lightEggNum = appLayEggRecordDao.getLightEggNum(userId,shedId,date);
//        Map<String, Object> lightEggMap = new HashMap<>();
        map.put("lightEggNum",lightEggNum);
//        list.add(lightEggMap);

        // 加仔数量
        // 加仔4的记录数量
        Integer addCubNum4 = appLayEggRecordDao.getAddCubNum(userId,shedId,date,1);
        // 加仔3的记录数量
        Integer addCubNum3 = appLayEggRecordDao.getAddCubNum(userId,shedId,date,2);
//        Map<String, Object> addCubMap = new HashMap<>();
        map.put("addCubNum",addCubNum4*4+addCubNum3*3);
//        list.add(addCubMap);

        // 异常数量
        Integer errorNum = appLayEggRecordDao.getErrorNum(userId,shedId,date);
//        Map<String, Object> errorMap = new HashMap<>();
        map.put("errorNum",errorNum);
//        list.add(errorMap);

        // 空笼数量
        Integer emptyCageNum = appLayEggRecordDao.getEmptyCageNum(userId,shedId);
//        Map<String, Object> emptyCageMap = new HashMap<>();
        map.put("emptyCageNum",emptyCageNum);
//        list.add(emptyCageMap);

        // 存栏数量
        Integer notEmptyCageNum = appLayEggRecordDao.getNotEmptyCageNum(userId,shedId);
//        Map<String, Object> notEmptyCageMap = new HashMap<>();
        map.put("notEmptyCageNum",notEmptyCageNum);

//        return appLayEggRecordDao.getPumpingEggNum(userId,shedId,date);
        return map;
    }

    @Override
    public List<Map<String, Object>> getErrorDataNum(Long userId, Long shedId, String date,String errorType) {
        List<Map<String, Object>> errorDataNums = appLayEggRecordDao.getErrorDataNum(userId, shedId, date,errorType);
        List<Map<String, Object>> list = new ArrayList<>();
        System.out.println(errorDataNums);
        System.out.println(errorType);
        for (Map<String, Object> map : errorDataNums){
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("name",map.get("abnormal"));
            errorMap.put("value",map.get("num"));
            list.add(errorMap);
        }

        return list;
    }

    @Override
    public List<PigeonErrorVo> get3EpochPigeonErrorDatas(Long userId, Long shedId) {


        LinkedHashSet<Long> cageIdSet = new LinkedHashSet<>();
        LinkedHashSet<String> cageCodeSet = new LinkedHashSet<>();

        List<AppLayEggRecordEntity> list = appLayEggRecordDao.get3EpochPigeonErrorDatas(userId, shedId);

        for (AppLayEggRecordEntity entity : list) {
            cageIdSet.add(entity.getCageId());
            cageCodeSet.add(entity.getCageCode());
        }

        Iterator<Long> cageIdIterator = cageIdSet.iterator();
        Iterator<String> cageCodeIterator = cageCodeSet.iterator();

        List<PigeonErrorVo> pigeonErrorVoArrayList = new ArrayList<>();

        while (cageIdIterator.hasNext() && cageCodeIterator.hasNext()){
            PigeonErrorVo pigeonErrorVo = new PigeonErrorVo();

            pigeonErrorVo.setCageId(cageIdIterator.next());
            pigeonErrorVo.setCageCode(cageCodeIterator.next());
            pigeonErrorVo.setAppLayEggRecordList(
                    list.stream().filter(
                            cord -> {
                                return cord.getCageId().equals(pigeonErrorVo.getCageId());
                            }
                    ).collect(Collectors.toList())
            );
            pigeonErrorVoArrayList.add(pigeonErrorVo);
        }


        System.out.println(pigeonErrorVoArrayList);
        return pigeonErrorVoArrayList;
    }

    @Override
    public boolean addTakeEggRecordList(List<AppLayEggRecordEntity> recordList) {

        return this.updateBatchById(recordList);
    }
}
