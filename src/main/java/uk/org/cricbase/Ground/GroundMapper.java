package uk.org.cricbase.Ground;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GroundMapper {
    @Select("SELECT * FROM grounds WHERE id = #{id}")
    Ground findGroundById(long id);
    
    @Select("SELECT * FROM grounds WHERE Name = #{name}")
    Ground findGroundByName(String name);
    
    @Insert("""
            INSERT INTO grounds
            (name, city)
            VALUES
            (#{name}, #{city})
            """)
    @Options (useGeneratedKeys = true, keyProperty = "id")
    void insertGround(Ground ground);
    
    
}
