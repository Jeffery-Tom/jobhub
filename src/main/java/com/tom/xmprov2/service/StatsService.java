package com.tom.xmprov2.service;

import com.tom.xmprov2.common.UserContext;
import com.tom.xmprov2.entity.Application;
import com.tom.xmprov2.entity.Position;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.ApplicationMapper;
import com.tom.xmprov2.mapper.PositionMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    @Resource
    private PositionMapper positionMapper;

    @Resource
    private ApplicationMapper applicationMapper;

    /** HR 看板：职位总数、总浏览、总投递 + 每个职位的明细 */
    public Map<String, Object> hrStats() {
        if (!"HR".equals(UserContext.getRole())) {
            throw new CustomException("403", "仅招聘者可查看");
        }
        List<Position> list = positionMapper.selectByHrId(UserContext.get());

        int totalViews = 0;
        int totalApply = 0;
        List<Map<String, Object>> positions = new ArrayList<>();
        for (Position p : list) {
            int views = p.getViews() == null ? 0 : p.getViews();
            int apply = p.getApplyCount() == null ? 0 : p.getApplyCount();
            totalViews += views;
            totalApply += apply;

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", p.getTitle());
            item.put("views", views);
            item.put("applyCount", apply);
            positions.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("positionCount", list.size());
        result.put("totalViews", totalViews);
        result.put("totalApply", totalApply);
        result.put("positions", positions);
        return result;
    }

    /** SEEKER 看板：投递状态分布（0待处理 1已查看 2邀约面试 3不合适） */
    public Map<String, Object> seekerStats() {
        if (!"SEEKER".equals(UserContext.getRole())) {
            throw new CustomException("403", "仅求职者可查看");
        }
        List<Application> list = applicationMapper.selectByUserId(UserContext.get());

        int[] cnt = new int[4];
        for (Application a : list) {
            Integer s = a.getStatus();
            if (s != null && s >= 0 && s <= 3) {
                cnt[s]++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("待处理", cnt[0]);
        result.put("已查看", cnt[1]);
        result.put("邀约面试", cnt[2]);
        result.put("不合适", cnt[3]);
        result.put("total", list.size());
        return result;
    }
}
