package io.renren.modules.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.renren.modules.app.dao.AppPigeonShedDao;
import io.renren.modules.app.dao.ShedDao;
import io.renren.modules.app.entity.AppPigeonShedEntity;
import io.renren.modules.app.entity.Shed;
import io.renren.modules.app.service.AppPigeonShedService;
import io.renren.modules.app.service.ShedService;
import org.springframework.stereotype.Service;

@Service("shedService")
public class ShedServiceImpl extends ServiceImpl<ShedDao, Shed> implements ShedService {
}
