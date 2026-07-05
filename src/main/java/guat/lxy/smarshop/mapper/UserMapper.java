package guat.lxy.smarshop.mapper;

import guat.lxy.smarshop.entity.Role;
import guat.lxy.smarshop.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("select id, username, password, active from t_user where username = #{username}")
    User findByUsername(String username);

    @Select("""
            select r.id, r.role
            from t_role r
            inner join t_user_role ur on ur.role_id = r.id
            where ur.user_id = #{userId}
            """)
    List<Role> findRolesByUserId(Integer userId);
}
