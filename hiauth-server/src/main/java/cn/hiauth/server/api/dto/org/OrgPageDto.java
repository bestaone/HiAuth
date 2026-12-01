package cn.hiauth.server.api.dto.org;

import cn.hiauth.server.entity.Org;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class OrgPageDto extends PageBody {

    @Schema(description = "租户id")
    private Long tid;

    @Schema(description = "父部门")
    private Long pid;

    @Schema(description = "关键字")
    private String keyword;

    @Schema(description = "部门编码")
    private String code;

    @Schema(description = "部门名称")
    private String name;

    @Schema(description = "状态，0：禁用，1：启用")
    private Integer status;

    @Override
    public LambdaQueryWrapper<Org> toQueryWapper() {
        LambdaQueryWrapper<Org> queryWrapper = new LambdaQueryWrapper<>();
        if (tid != null) {
            queryWrapper.eq(Org::getTid, tid);
        }
        if (pid != null) {
            queryWrapper.eq(Org::getPid, pid);
        }
        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(wrapper -> wrapper.like(Org::getCode, keyword).or().like(Org::getName, keyword));
        }
        if (StringUtils.hasText(code)) {
            queryWrapper.like(Org::getCode, code);
        }
        if (StringUtils.hasText(name)) {
            queryWrapper.like(Org::getName, name);
        }
        if (status != null) {
            queryWrapper.eq(Org::getStatus, status);
        }
        return queryWrapper;
    }

}
