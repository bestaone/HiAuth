package cn.hiauth.server.service;

import cn.hiauth.server.entity.Account;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户
 */
public interface AccountService extends IService<Account> {

    void recordLogin(Long accountId, String ipAddress);

}
