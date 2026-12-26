package io.renren.modules.app.dao;

import io.renren.modules.app.entity.AppLayEggRecordEntity;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

import java.util.List;


@RunWith(SpringRunner.class)
@SpringBootTest
class AppLayEggRecordDaoTest {


    @Resource
    private AppLayEggRecordDao appLayEggRecordDao;

    @Test
    void get3EpochPigeonErrorDatas() {
        List<AppLayEggRecordEntity> epochPigeonErrorDatas = appLayEggRecordDao.get3EpochPigeonErrorDatas(3l, 1l);

        for (AppLayEggRecordEntity epochPigeonErrorData : epochPigeonErrorDatas) {
            System.out.println(epochPigeonErrorData);
        }

    }
}