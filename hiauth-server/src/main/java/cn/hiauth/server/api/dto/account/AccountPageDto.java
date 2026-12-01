package cn.hiauth.server.api.dto.account;

import cn.hiauth.server.entity.Account;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class AccountPageDto extends PageBody {

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号码")
    private String phoneNum;

    @Schema(description = "性别，0：未知，1：男，2：女")
    private Integer gender;

    @Schema(description = "状态，0：禁用，1：启用")
    private Integer status;

    @Schema(description = "注册时间")
    private String[] registeredAt;

    @Schema(description = "是否为系统管理员")
    private Boolean isSysAdmin;

    @Override
    public LambdaQueryWrapper<Account> toQueryWapper() {
        LambdaQueryWrapper<Account> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Account::getName, keyword)
                    .or().like(Account::getUsername, keyword)
                    .or().like(Account::getPhoneNum, keyword)
            );
        }
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Account::getName, name);
        }
        if (StringUtils.hasText(username)) {
            queryWrapper.like(Account::getUsername, username);
        }
        if (StringUtils.hasText(phoneNum)) {
            queryWrapper.like(Account::getPhoneNum, phoneNum);
        }
        if (gender != null) {
            queryWrapper.eq(Account::getGender, gender);
        }
        if (status != null) {
            queryWrapper.eq(Account::getStatus, status);
        }
        if (isSysAdmin != null) {
            queryWrapper.eq(Account::getIsSysAdmin, isSysAdmin);
        }
        if (registeredAt != null && registeredAt.length >= 2) {
            queryWrapper.ge(Account::getRegisteredAt, registeredAt[0]);
            queryWrapper.le(Account::getRegisteredAt, registeredAt[1]);
        }
        return queryWrapper;
    }

}
