package cn.hiauth.server.service.impl;

import cn.hiauth.server.api.dto.appClient.AppClientLimitDto;
import cn.hiauth.server.entity.App;
import cn.hiauth.server.mapper.AppMapper;
import cn.hiauth.server.service.AppService;
import cn.hiauth.server.mapper.ResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 应用
 */
@Service
@RequiredArgsConstructor
public class AppServiceImpl extends ServiceImpl<AppMapper, App> implements AppService {

    private final ResourceMapper resourceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(App app) {
        boolean updated = super.updateById(app);
        if (updated && app.getTid() != null) {
            resourceMapper.syncTenantByAppId(app.getId());
        }
        return updated;
    }

    @Override
    public List<App> limitNotHaveApp(AppClientLimitDto dto) {
        return baseMapper.limitNotHaveApp(dto);
    }

    @Override
    public List<App> limitHaveApp(AppClientLimitDto dto) {
        return baseMapper.limitHaveApp(dto);
    }

    @Override
    public Map<Long, App> findByIds(Set<Long> appIds) {
        List<App> list = baseMapper.selectBatchIds(appIds);
        return list.stream().collect(Collectors.toMap(App::getId, Function.identity()));
    }

//    @Override
//    public List<App> limitAppByAccountId(Long accountId) {
//        return baseMapper.limitAppByAccountId(accountId);
//    }

}
