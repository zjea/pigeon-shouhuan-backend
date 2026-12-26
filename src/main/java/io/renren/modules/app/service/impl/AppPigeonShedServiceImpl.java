package io.renren.modules.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.renren.modules.app.dao.AppPigeonShedDao;
import io.renren.modules.app.entity.AppPigeonShedEntity;
import io.renren.modules.app.service.AppPigeonShedService;
import org.springframework.stereotype.Service;

@Service("appPigeonShedService")
public class AppPigeonShedServiceImpl extends ServiceImpl<AppPigeonShedDao, AppPigeonShedEntity> implements AppPigeonShedService {
}
