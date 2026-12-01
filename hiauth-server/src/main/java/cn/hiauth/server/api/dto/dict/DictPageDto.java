package cn.hiauth.server.api.dto.dict;

import cn.hiauth.server.entity.Dict;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class DictPageDto extends PageBody {

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "租户ID")
    private Long tid;

    @Schema(description = "编号")
    private String code;

    @Schema(description = "父节点ID")
    private Long pid;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "根节点")
    private Boolean isRoot;

    @Override
    public LambdaQueryWrapper<Dict> toQueryWapper() {
        LambdaQueryWrapper<Dict> queryWrapper = new LambdaQueryWrapper<>();
        if (tid != null) {
            queryWrapper.eq(Dict::getTid, tid);
        }
        if (pid != null) {
            // 通过父节点ID查询字典值
            queryWrapper.eq(Dict::getPid, pid);
        } else if (Boolean.TRUE.equals(isRoot)) {
            // 查询字典分类
            queryWrapper.eq(Dict::getPid, 0L);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Dict::getName, keyword)
                    .or().like(Dict::getCode, keyword));
        }
        if (StringUtils.hasText(code)) {
            queryWrapper.like(Dict::getCode, code);
        }
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Dict::getName, name);
        }
        return queryWrapper;
    }

}
