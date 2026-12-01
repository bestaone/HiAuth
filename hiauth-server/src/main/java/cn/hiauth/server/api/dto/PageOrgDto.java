package cn.hiauth.server.api.dto;

import cn.hiauth.server.entity.Org;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.StringUtils;

@Data
@EqualsAndHashCode(callSuper = true)
public class PageOrgDto extends PageBody {

    private Long pid;

    private String keyword;

    @Override
    public LambdaQueryWrapper<Org> toQueryWapper() {
        LambdaQueryWrapper<Org> queryWrapper = new LambdaQueryWrapper<>();
        if (pid != null) {
            queryWrapper.eq(Org::getPid, pid);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Org::getCode, keyword).or().like(Org::getName, keyword));
        }
        return queryWrapper;
    }

}
