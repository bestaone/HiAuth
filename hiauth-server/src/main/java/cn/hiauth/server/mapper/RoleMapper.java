package cn.hiauth.server.mapper;

import cn.hiauth.server.entity.Role;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 角色
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    @ResultMap("BaseResultMap")
    @Select("""
                SELECT O.*
                FROM t_role AS O
                LEFT JOIN t_user_role AS O1 ON O1.role_id = O.id
                WHERE O1.user_id = #{userId}
            """)
    List<Role> findByUserId(@Param("userId") Long userId);

    @Delete("""
                <script>
                DELETE FROM t_user_role WHERE user_id=#{userId}
                    <if test="roleIds!=null and roleIds.size() > 0">
                        AND role_id NOT IN 
                        <foreach collection="roleIds" item="roleId" index="index" open="(" separator="," close=")">
                            #{roleId}
                        </foreach>
                    </if>
                </script>
            """)
    void removeUserRole(@Param("userId") Long userId, @Param("roleIds") Set<Long> roleIds);

    @Insert("""
                <script>
                INSERT INTO t_user_role (id, role_id, user_id) VALUES
                <foreach collection="userRoles" item="o" index="index" separator=",">
                    (#{o.id}, #{o.roleId}, #{o.userId})
                </foreach>
                ON CONFLICT (role_id, user_id) DO NOTHING
                </script>
            """)
    void createUserRole(@Param("userRoles") List<Map<String, Object>> userRoles);

}
