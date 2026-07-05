package guat.lxy.smarshop.mapper;

import guat.lxy.smarshop.entity.Product;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("""
            <script>
            select p.id, p.name, p.photo_url, p.price, p.descp, p.release_date, p.cat_id,
                   c.name as category_name
            from product p
            left join category c on p.cat_id = c.id
            <where>
                <if test="categoryId != null">
                    and p.cat_id = #{categoryId}
                </if>
                <if test="name != null and name != ''">
                    and p.name like concat('%', #{name}, '%')
                </if>
                <if test="minPrice != null">
                    and p.price &gt;= #{minPrice}
                </if>
                <if test="maxPrice != null">
                    and p.price &lt;= #{maxPrice}
                </if>
            </where>
            order by p.id
            </script>
            """)
    List<Product> findByCondition(@Param("categoryId") Integer categoryId,
                                  @Param("name") String name,
                                  @Param("minPrice") BigDecimal minPrice,
                                  @Param("maxPrice") BigDecimal maxPrice);

    @Select("""
            select p.id, p.name, p.photo_url, p.price, p.descp, p.release_date, p.cat_id,
                   c.name as category_name
            from product p
            left join category c on p.cat_id = c.id
            where p.id = #{id}
            """)
    Product findById(Integer id);

    @Insert("""
            insert into product(name, photo_url, price, descp, release_date, cat_id)
            values(#{name}, #{photoUrl}, #{price}, #{descp}, #{releaseDate}, #{catId})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("""
            update product
            set name = #{name},
                photo_url = #{photoUrl},
                price = #{price},
                descp = #{descp},
                release_date = #{releaseDate},
                cat_id = #{catId}
            where id = #{id}
            """)
    int update(Product product);

    @Delete("delete from product where id = #{id}")
    int deleteById(Integer id);
}
