package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.User;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.Set;

/**
 * 租户用户
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    @ResultMap("BaseResultMap")
    @Select("""
            <script>
            SELECT DISTINCT * FROM (
                SELECT O.* FROM t_user AS O
                LEFT JOIN t_org_user AS O1 ON O1.user_id = O.id
                <if test="orgIds!=null and orgIds.size()>0">
                WHERE O1.org_id IN <foreach collection='orgIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>
                </if>
                ORDER BY O.created_at DESC
            ) AS Q ${ew.customSqlSegment}
            </script>
            """)
    IPage<User> pageByOrgId(@Param("page") IPage page, @Param("ew") Wrapper<User> queryWrapper, @Param("orgIds") Set<Long> orgIds);

    @ResultMap("BaseResultMap")
    @Select("""
                <script>
                SELECT O.* FROM t_user O
                LEFT JOIN t_tenant_app O1 ON O1.tid = O.tid
                WHERE O.account_id=#{accountId} AND O1.app_id=#{appId}
                    <if test="tenantAdminOnly!=null">
                        AND O.is_tenant_admin=#{tenantAdminOnly}
                    </if>
                ORDER BY O.last_entered_at DESC NULLS LAST
                OFFSET 0 LIMIT 1
                </script>
            """)
    User findOneByAppIdAndAccountId(@Param("appId") Long appId, @Param("accountId") Long accountId, @Param("tenantAdminOnly") Boolean tenantAdminOnly);

}
