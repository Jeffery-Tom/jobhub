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

    //某HR是否收到过某求职者的投递（简历越权校验用）
    @Select("select count(*) from application where hr_id = #{hrId} and user_id = #{userId}")
    int countByHrIdAndUserId(@Param("hrId") int hrId, @Param("userId") int userId);


    //
    @Update("update application set status = #{status} , update_time = now() where id = #{id}")
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);

}
