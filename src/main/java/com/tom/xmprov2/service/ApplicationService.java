package com.tom.xmprov2.service;


import com.tom.xmprov2.common.UserContext;
import com.tom.xmprov2.entity.Application;
import com.tom.xmprov2.entity.Position;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.ApplicationMapper;
import com.tom.xmprov2.mapper.PositionMapper;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ApplicationService {

    @Resource
    private ApplicationMapper applicationMapper;

    @Resource
    private PositionMapper positionMapper;

    // ★ 状态机：定义每个状态允许流转到哪些状态
    private static final Map<Integer, Set<Integer>> ALLOWED = Map.of(
            0, Set.of(1, 3),   // 待处理 → 已查看 / 不合适
            1, Set.of(2, 3),   // 已查看 → 邀约面试 / 不合适
            2, Set.of(),       // 邀约面试：终态
            3, Set.of()        // 不合适：终态
    );

    /* 求职者投递 */
    @Transactional
    public Integer apply(Integer positionId){
        //1.检验谁投的?只有求职者SEEKER才能投简历
        Integer userId = UserContext.get();

        if(!"SEEKER".equals(UserContext.getRole())){
            throw new CustomException("403","只有求职者能投简历");
        }

        //2.职位存不存在?职位下没下架?
        Position position = positionMapper.selectById(positionId);
        if(position == null){
            throw new CustomException("403","职位不存在");
        }

        //0 下架   1 上架
        if(position.getStatus() != 1){
            throw new CustomException("403","该职位已下架");
        }

        //满足条件 设置投递记录
        Application app = new Application();
        app.setPositionId(positionId);
        app.setUserId(userId);
        app.setHrId(position.getHrId());//冗余:方便HR查"我收到的"不用join
        app.setStatus(0);//0 待处理

        //不能重复提交(唯一索引uk_user_position) 先查后插的话 会有并发问题
        try{
            applicationMapper.insert(app);//获捕重复提交的异常
        }catch(DuplicateKeyException e){
            throw new CustomException("500", "你已经投递过这个职位了");
        }

        // ⑥ 投递数 +1
        positionMapper.incrApplyCount(positionId);

        return app.getId();

    }

    /** 我投的（求职者） */
    public List<Application> myList() {
        return applicationMapper.selectByUserId(UserContext.get());
    }

    /** 我收到的（HR） */
    public List<Application> receivedList() {
        return applicationMapper.selectByHrId(UserContext.get());
    }

    /** HR 处理投递：状态流转 */
    @Transactional
    public void updateStatus(Integer id, Integer targetStatus) {
        Application app = applicationMapper.selectById(id);
        if (app == null) throw new CustomException("404", "投递记录不存在");
        if (!app.getHrId().equals(UserContext.get())) {
            throw new CustomException("403", "无权处理别人的投递");
        }

        // ★ 状态机校验
        Set<Integer> next = ALLOWED.get(app.getStatus());
        if (next == null || !next.contains(targetStatus)) {
            throw new CustomException("500",
                    "状态流转不合法：" + app.getStatus() + " → " + targetStatus);
        }

        applicationMapper.updateStatus(id, targetStatus);
    }

}
