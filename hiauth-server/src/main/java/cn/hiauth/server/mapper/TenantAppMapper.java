package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.TenantApp;
import cn.hiauth.server.entity.bo.TenantAppInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 租户
 */
@Mapper
public interface TenantAppMapper extends BaseMapper<TenantApp> {

    @Select("""
            <script>
            SELECT
               O1.id		appId,
               O1.name		appName,
               O1.home		appHome,
               O1.remark	appRemark,
               O2.id		tenantId,
               O2.name		tenantName
            FROM t_tenant_app O
            LEFT JOIN t_app AS O1 ON O1.id = O.app_id
            LEFT JOIN t_tenant AS O2 ON O2.id = O.tid
            LEFT JOIN t_user AS O3 ON O3.tid = O.tid
            WHERE O3.account_id = #{accountId} <if test="appId!=null">AND O.app_id=#{appId}</if>
            ORDER BY O3.last_entered_at DESC NULLS LAST
            </script>
            """)
    List<TenantAppInfo> limitTenantAppInfoByAccountId(@Param("accountId") Long accountId, @Param("appId") Long appId);

}
