package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.Resource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.ResultMap;

import java.util.List;
import java.util.Set;

/**
 * 系统资源
 */
@Mapper
public interface ResourceMapper extends BaseMapper<Resource> {

    void syncTenantByAppId(@Param("appId") Long appId);

    @ResultMap("mybatis-plus_Resource")
    @Select("""
                <script>
                SELECT O.* FROM t_resource O
                LEFT JOIN t_role_resource AS O1 ON O1.resource_id = O.id AND O1.app_id = O.app_id
                WHERE O.app_id=#{appId} AND O1.role_id IN <foreach collection='roleIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>
                </script>
            """)
    List<Resource> findByAppIdAndRoleIds(@Param("appId") Long appId, @Param("roleIds") Set<Long> roleIds);

}
