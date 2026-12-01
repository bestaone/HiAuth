package cn.hiauth.server.api.dto.dict;

import cn.hiauth.server.entity.Dict;
import cn.webestar.scms.commons.api.LimitBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class DictLimitDto extends LimitBody {

    @Schema(description = "租户id")
    private Long tid;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "pid")
    private Long pid;

    @Override
    public LambdaQueryWrapper<Dict> toQueryWapper() {
        LambdaQueryWrapper<Dict> queryWrapper = new LambdaQueryWrapper<>();
        if (tid != null) {
            queryWrapper.eq(Dict::getTid, tid);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Dict::getName, keyword)
                    .or().like(Dict::getCode, keyword)
            );
        }
        if (pid != null) {
            queryWrapper.eq(Dict::getPid, pid);
        }
        return queryWrapper;
    }

}
