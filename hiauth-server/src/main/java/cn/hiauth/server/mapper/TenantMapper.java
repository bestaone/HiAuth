package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.Tenant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 租户
 */
@Mapper
public interface TenantMapper extends BaseMapper<Tenant> {

    @Select("SELECT EXISTS (SELECT 1 FROM t_tenant WHERE code = #{code})")
    boolean codeExists(@Param("code") String code);

    @ResultMap("BaseResultMap")
    @Select("""
                <script>
                SELECT O.* FROM t_tenant O
                LEFT JOIN t_user O1 ON O1.tid = O.id
                WHERE O1.account_id=#{accountId} AND O1.is_tenant_admin = true AND O.deleted = false
                ORDER BY O1.last_entered_at DESC NULLS LAST
                </script>
            """)
    List<Tenant> findByAccountId(@Param("accountId") Long accountId);

}
