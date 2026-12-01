package cn.hiauth.server.service;

import cn.hiauth.server.api.dto.user.UserCreateDto;
import cn.hiauth.server.api.dto.user.UserUpdateDto;
import cn.hiauth.server.api.vo.UserVo;
import cn.hiauth.server.entity.User;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Set;

/**
 * 租户用户
 */
public interface UserService extends IService<User> {

    IPage<User> pageByOrgId(Page<User> p, LambdaQueryWrapper<User> queryWapper, Set<Long> orgIds);

    User lastEnteredTenantAdminByAccountId(Long accountId);

    UserVo create(UserCreateDto dto);

    UserVo modify(Long tid, UserUpdateDto dto);

    boolean del(Long tid, Set<Long> ids);

    void switchTenant(Long accountId, Long tid);

}
