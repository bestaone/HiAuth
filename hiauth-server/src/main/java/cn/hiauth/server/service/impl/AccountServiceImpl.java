package cn.hiauth.server.service.impl;

import cn.hiauth.server.entity.Account;
import cn.hiauth.server.mapper.AccountMapper;
import cn.hiauth.server.service.AccountService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

/**
 * 用户
 */
@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Override
    public void recordLogin(Long accountId, String ipAddress) {
        lambdaUpdate().eq(Account::getId, accountId)
                .set(Account::getLastLoginAt, OffsetDateTime.now())
                .set(Account::getLastLoginIp, ipAddress)
                .update();
    }

}
