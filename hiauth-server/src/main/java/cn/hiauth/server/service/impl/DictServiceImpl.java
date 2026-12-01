package cn.hiauth.server.service.impl;

import cn.hiauth.server.entity.Dict;
import cn.hiauth.server.mapper.DictMapper;
import cn.hiauth.server.service.DictService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 字典
 */
@Service
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    @Override
    public IPage<Dict> pageByPid(Page<Dict> p, LambdaQueryWrapper<Dict> queryWapper) {
        return baseMapper.pageByPid(p, queryWapper);
    }

    @Override
    public int childCount(Set<Long> ids) {
        return baseMapper.childCount(ids);
    }

}
