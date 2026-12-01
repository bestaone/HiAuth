package cn.hiauth.server.api.dto;

import cn.hiauth.server.entity.Account;
import cn.webestar.scms.commons.api.PageBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import org.springframework.util.StringUtils;

@Data
public class KeywordPageAccountDto extends PageBody {

    private String keyword;

    @Override
    public LambdaQueryWrapper<Account> toQueryWapper() {
        LambdaQueryWrapper<Account> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Account::getName, keyword);
        }
        return queryWrapper;
    }

}
