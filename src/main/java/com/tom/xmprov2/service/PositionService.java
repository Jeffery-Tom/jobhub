package com.tom.xmprov2.service;


import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tom.xmprov2.common.UserContext;
import com.tom.xmprov2.entity.Company;
import com.tom.xmprov2.entity.Position;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.CompanyMapper;
import com.tom.xmprov2.mapper.PositionMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PositionService {
    @Resource
    private PositionMapper positionMapper;
    @Resource
    private CompanyMapper companyMapper;

    /** HR 发布职位 */
    public Integer create(Position position) {
        Integer userId = UserContext.get();
        if (!"HR".equals(UserContext.getRole())) {
            throw new CustomException("403", "只有招聘者才能发布职位");
        }
        // ★ 公司必须是自己的，不能替别人家公司发职位
        Company company = companyMapper.selectById(position.getCompanyId());
        if (company == null) throw new CustomException("404", "公司不存在");
        if (!company.getHrId().equals(userId)) {
            throw new CustomException("403", "不能替别的公司发布职位");
        }
        position.setHrId(userId);      // 从 token 取，不信前端
        position.setStatus(1);         // 默认上架
        positionMapper.insert(position);
        return position.getId();
    }

    /** 列表：分页 + 条件筛选（公开） */
    public PageInfo<Position> list(String city, String education, String keyword,
                                   Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);          // ① 开启分页
        List<Position> list = positionMapper.selectByCondition(city, education, keyword);  // ② 紧跟查询
        return new PageInfo<>(list);                      // ③ 包装结果
    }

    /** 详情（公开，浏览量+1） */
    public Position detail(Integer id) {
        Position p = positionMapper.selectById(id);
        if (p == null) throw new CustomException("404", "职位不存在");
        positionMapper.incrViews(id);
        return p;
    }

    public void update(Position position) {
        checkOwner(positionMapper.selectById(position.getId()));
        positionMapper.update(position);
    }

    /** 上架/下架 */
    public void updateStatus(Integer id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new CustomException("500", "状态只能是0(下架)或1(上架)");
        }
        checkOwner(positionMapper.selectById(id));
        positionMapper.updateStatus(id, status);
    }

    public void delete(Integer id) {
        checkOwner(positionMapper.selectById(id));
        positionMapper.deleteById(id);
    }

    private void checkOwner(Position db) {
        if (db == null) throw new CustomException("404", "职位不存在");
        if (!db.getHrId().equals(UserContext.get())) {
            throw new CustomException("403", "无权操作别人的职位");
        }
    }
}
