package com.tom.xmprov2.mapper;

import com.tom.xmprov2.entity.Company;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CompanyMapper {

    @Select("select * from company where id = #{id}")
    Company selectById(Integer id);

    @Select("select * from company where hr_id = #{hrId}")
    Company selectByHrId(Integer hrId);

    //按热门程度排序公司
    @Select("select * from company order by views desc, create_time desc")
    List<Company> selectAll();

    @Update("update company set views = views + 1 where id = #{id}")
    void incrViews(Integer id);

    void insert(Company company);
    void update(Company company);
    void deleteById(Integer id);

}
