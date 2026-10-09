package com.tom.xmprov2.mapper;

import com.tom.xmprov2.entity.Position;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface PositionMapper {

    Position selectById(Integer id);            // 联表查，带公司名

    List<Position> selectByCondition(@Param("city") String city,
                                     @Param("education") String education,
                                     @Param("keyword") String keyword);

    // HR 查看自己发布的职位（含下架），联表带公司名
    List<Position> selectByHrId(@Param("hrId") Integer hrId);

    // 全量上架职位（供 AI 建索引拉取）
    List<Position> selectAllOnline();

    void insert(Position position);
    void update(Position position);
    void deleteById(Integer id);

    @Update("update position set views = views + 1 where id = #{id}")
    void incrViews(Integer id);

    @Update("update position set status = #{status} where id = #{id}")
    void updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Update("update position set apply_count = apply_count + 1 where id = #{id}")
    void incrApplyCount(Integer id);

}
