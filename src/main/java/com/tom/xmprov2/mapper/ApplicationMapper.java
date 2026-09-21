package com.tom.xmprov2.mapper;


import com.tom.xmprov2.entity.Application;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ApplicationMapper {

    void insert(Application application);

    @Select("select * from application where id = #{id}")
    Application selectById(Integer id);

    //求职者投出去的 联表查询 带职位名、公司名
    List<Application> selectByUserId(Integer userId);


    //HR收到的
    List<Application> selectByHrId(int hrId);


    //
    @Update("update application set status = #{status} , update_time = now() where id = #{id}")
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);

}
