package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.RoleResource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Insert;

import java.util.List;

/**
 * 角色应用资源关联关系
 */
@Mapper
public interface RoleResourceMapper extends BaseMapper<RoleResource> {

    @Insert("""
            <script>
                INSERT INTO t_role_resource ( id, app_id, tid, role_id, resource_id, actions ) VALUES
                <foreach collection="list" item="o" separator=",">
                    (#{o.id},#{o.appId},#{o.tid},#{o.roleId},#{o.resourceId}, CAST(#{o.actions,typeHandler=com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler} AS jsonb))
                </foreach>
                ON CONFLICT (role_id, resource_id)
                <choose>
                    <when test="replaceActions">DO UPDATE SET actions = EXCLUDED.actions</when>
                    <otherwise>DO NOTHING</otherwise>
                </choose>
            </script>
            """)
    void auth(@Param("list") List<RoleResource> list, @Param("replaceActions") boolean replaceActions);

}
