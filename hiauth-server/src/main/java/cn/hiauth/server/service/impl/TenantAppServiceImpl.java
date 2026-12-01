package cn.hiauth.server.service.impl;

import cn.hiauth.server.entity.TenantApp;
import cn.hiauth.server.mapper.TenantAppMapper;
import cn.hiauth.server.service.TenantAppService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class TenantAppServiceImpl extends ServiceImpl<TenantAppMapper, TenantApp> implements TenantAppService {

//    @Autowired
//    private TenantAppMapper tenantAppMapper;

//    @Override
//    public List<TenantAppInfo> limitTenantAppInfoByAccountId(Long accountId) {
//        return tenantAppMapper.limitTenantAppInfoByAccountId(accountId);
//    }

}
