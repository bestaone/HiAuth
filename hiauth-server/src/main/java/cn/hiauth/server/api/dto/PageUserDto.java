package cn.hiauth.server.api.dto;

import cn.hiauth.server.entity.User;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.StringUtils;

@Data
@EqualsAndHashCode(callSuper = true)
public class PageUserDto extends PageBody {

    private Long orgId;

    private String keyword;

    @Override
    public LambdaQueryWrapper<User> toQueryWapper() {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(User::getNo, keyword)
                    .or().like(User::getName, keyword)
                    .or().like(User::getEmail, keyword)
            );
        }
        return queryWrapper;
    }

}
