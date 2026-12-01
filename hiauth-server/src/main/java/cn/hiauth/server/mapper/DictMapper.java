package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.Dict;
import cn.webestar.scms.mybatisplus.cache.CacheHelper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Set;

/**
 * 字典
 */
@Mapper
@CacheNamespace(implementation = CacheHelper.class, eviction = CacheHelper.class)
public interface DictMapper extends BaseMapper<Dict> {

    @ResultMap("BaseResultMap")
    @Select("""
            <script>
            SELECT * FROM (
                SELECT O.id, O.tid, O.sort, O.code, O.pid, O.name, O.value, O.enabled, O.created_at, O.created_by, O.updated_at, O.updated_by,
                       EXISTS (SELECT 1 FROM t_dict child WHERE child.pid = O.id AND child.tid IS NOT DISTINCT FROM O.tid) AS has_child
                FROM t_dict O
            ) AS Q ${ew.customSqlSegment}
            </script>
            """)
    IPage<Dict> pageByPid(@Param("page") IPage page, @Param("ew") Wrapper<Dict> queryWrapper);

    @Select("""
            <script>
            SELECT count(O1.id) FROM t_dict O
            LEFT JOIN t_dict O1 ON O1.pid = O.id
            WHERE O.id IN <foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach>
            </script>
            """)
    int childCount(@Param("ids") Set<Long> ids);

}
