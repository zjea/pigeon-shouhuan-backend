package io.renren.modules.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;


import io.renren.common.ErrorEnu;
import io.renren.common.exception.RRException;
import io.renren.modules.app.dao.LayEggRecordDao;
import io.renren.modules.app.entity.AppLayEggRecordEntity;
import io.renren.modules.app.entity.Do.LayEggRecordDo;
import io.renren.modules.app.entity.LayEggRecord;
import io.renren.modules.app.entity.vo.NewPigeonErrorVo;

import io.renren.modules.app.entity.vo.PigeonErrorVo;
import io.renren.modules.app.service.LayEggRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author lyj
* @description 针对表【lay_egg_record】的数据库操作Service实现
* @createDate 2025-03-27 21:19:22
*/
@Service("layEggRecordService")
public class LayEggRecordServiceImpl extends ServiceImpl<LayEggRecordDao, LayEggRecord>
    implements LayEggRecordService {

    @Autowired
    private LayEggRecordDao layEggRecordDao;

    @Override
    public List<NewPigeonErrorVo> get3EpochPigeonErrorDatas(Long shedId, Integer cageNumMode) {

        if (cageNumMode == null){
            throw new RRException(ErrorEnu.PARAMS_ERROR);
        }

        // 查询所有的cageId
        LinkedHashSet<Long> cageIdSet = new LinkedHashSet<>();
        LinkedHashSet<Integer> numberSet = new LinkedHashSet<>();
        LinkedHashSet<Integer> leftRightSet = new LinkedHashSet<>();
        LinkedHashSet<Integer> positionSet = new LinkedHashSet<>();

        List<LayEggRecordDo> list = layEggRecordDao.get3EpochPigeonErrorDatas(shedId, cageNumMode);

        for (LayEggRecordDo entity : list) {
            cageIdSet.add(entity.getCageId());
            numberSet.add(entity.getNumber());
            leftRightSet.add(entity.getLeftRight());
            positionSet.add(entity.getPosition());
        }

        Iterator<Long> cageIdIterator = cageIdSet.iterator();
        Iterator<Integer> numberIterator = numberSet.iterator();
        Iterator<Integer> leftRightIterator = leftRightSet.iterator();
        Iterator<Integer> positionIterator = positionSet.iterator();

        List<NewPigeonErrorVo> pigeonErrorVoArrayList = new ArrayList<>();

        while (cageIdIterator.hasNext() && numberIterator.hasNext()){
            NewPigeonErrorVo pigeonErrorVo = new NewPigeonErrorVo();

            pigeonErrorVo.setCageId(cageIdIterator.next());
            pigeonErrorVo.setNumber(numberIterator.next());
            pigeonErrorVo.setLeftRight(leftRightIterator.next());
            pigeonErrorVo.setPosition(positionIterator.next());
            pigeonErrorVo.setNewLayEggRecordFrom(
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
}




