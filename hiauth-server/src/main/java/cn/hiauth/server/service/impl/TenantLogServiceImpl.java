package cn.hiauth.server.service.impl;

import cn.hiauth.server.entity.TenantLog;
import cn.webestar.scms.security.SessionContextHolder;
import cn.hiauth.server.mapper.TenantLogMapper;
import cn.hiauth.server.service.TenantLogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 企业日志
 */
@Service
public class TenantLogServiceImpl extends ServiceImpl<TenantLogMapper, TenantLog> implements TenantLogService {

    @Override
    public boolean save(TenantLog log) {
        if (log.getTid() == null) {
            log.setTid(SessionContextHolder.getTenantId());
        }
        return super.save(log);
    }

}
