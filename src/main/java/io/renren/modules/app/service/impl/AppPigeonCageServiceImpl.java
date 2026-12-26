package io.renren.modules.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.renren.modules.app.dao.AppPigeonCageDao;
import io.renren.modules.app.entity.AppPigeonCageEntity;
import io.renren.modules.app.form.BreedPigeonElimination;
import io.renren.modules.app.service.AppPigeonCageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("appPigeonCageService")
public class AppPigeonCageServiceImpl extends ServiceImpl<AppPigeonCageDao, AppPigeonCageEntity> implements AppPigeonCageService {

    @Autowired
    private AppPigeonCageDao appPigeonCageDao;


    @Override
    public List<BreedPigeonElimination> getBreedPigeonEliminationList(Long userId, Long shedId) {

        return appPigeonCageDao.getBreedPigeonEliminations(userId,shedId);

    }
}
