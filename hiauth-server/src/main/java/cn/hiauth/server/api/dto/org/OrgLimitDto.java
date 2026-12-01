package cn.hiauth.server.api.dto.org;

import cn.hiauth.server.entity.Org;
import cn.webestar.scms.commons.api.LimitBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class OrgLimitDto extends LimitBody {

    @Schema(description = "租户id")
    private Long tid;

    @Schema(description = "关键字")
    private String keyword;

    @Override
    public LambdaQueryWrapper<Org> toQueryWapper() {
        LambdaQueryWrapper<Org> queryWrapper = new LambdaQueryWrapper<>();
        if (tid != null) {
            queryWrapper.eq(Org::getTid, tid);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Org::getCode, keyword).or().like(Org::getName, keyword));
        }
        queryWrapper.last("OFFSET " + this.getOffset() + " LIMIT " + this.getLimit());
        return queryWrapper;
    }

}
