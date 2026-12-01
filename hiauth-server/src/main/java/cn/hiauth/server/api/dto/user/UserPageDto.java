package cn.hiauth.server.api.dto.user;

import cn.hiauth.server.entity.User;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

import java.util.Set;

@Data
public class UserPageDto extends PageBody {

    @Schema(description = "租户ID")
    private Long tid;

    @Schema(description = "部门id")
    private Set<Long> orgIds;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "租户用户号")
    private String no;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "是否为租户管理员")
    private Boolean isTenantAdmin;

    @Override
    public LambdaQueryWrapper<User> toQueryWapper() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (tid != null) {
            queryWrapper.eq(User::getTid, tid);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(User::getNo, keyword)
                    .or().like(User::getName, keyword)
                    .or().like(User::getEmail, keyword));
        }
        if (StringUtils.hasText(no)) {
            queryWrapper.like(User::getNo, no);
        }
        if (StringUtils.hasText(name)) {
            queryWrapper.like(User::getName, name);
        }
        if (StringUtils.hasText(email)) {
            queryWrapper.like(User::getEmail, email);
        }
        if (isTenantAdmin != null) {
            queryWrapper.eq(User::getIsTenantAdmin, isTenantAdmin);
        }
        return queryWrapper;
    }

}
