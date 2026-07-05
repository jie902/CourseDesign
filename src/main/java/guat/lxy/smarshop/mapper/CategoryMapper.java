package guat.lxy.smarshop.mapper;

import guat.lxy.smarshop.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("select id, name, descp from category order by id")
    List<Category> findAll();

    @Select("select id, name, descp from category where id = #{id}")
    Category findById(Integer id);

    @Insert("insert into category(name, descp) values(#{name}, #{descp})")
    int insert(Category category);

    @Update("update category set name = #{name}, descp = #{descp} where id = #{id}")
    int update(Category category);

    @Delete("delete from category where id = #{id}")
    int deleteById(Integer id);
}
