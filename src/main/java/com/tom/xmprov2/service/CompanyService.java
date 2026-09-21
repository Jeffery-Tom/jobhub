package com.tom.xmprov2.service;

import com.tom.xmprov2.entity.Company;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.CompanyMapper;
import com.tom.xmprov2.common.UserContext;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompanyService {

    @Resource
    private CompanyMapper companyMapper;

    //HR创建公司
    public Integer create(Company company) {
        Integer userId = UserContext.get();
        if (!"HR".equals(UserContext.getRole())) {
            throw new CustomException("403", "只有招聘者才能创建公司");
        }
        if (companyMapper.selectByHrId(userId) != null) {
            throw new CustomException("500", "你已创建过公司，不能重复创建");
        }
        company.setHrId(userId);          // ★ 从 token 拿，不信前端传的
        companyMapper.insert(company);
        return company.getId();
    }

    // 详情（公开，顺带浏览量+1）原子自增
    public Company detail(Integer id) {
        Company c = companyMapper.selectById(id);
        if (c == null) throw new CustomException("404", "公司不存在");
        companyMapper.incrViews(id);
        return c;
    }

    public List<Company> list() {
        return companyMapper.selectAll();
    }

    // HR 改自己的公司
    public void update(Company company) {
        Company db = companyMapper.selectById(company.getId());
        if (db == null) throw new CustomException("404", "公司不存在");
        checkOwner(db);                   // ★ 越权校验
        companyMapper.update(company);
    }

    public void delete(Integer id) {
        Company db = companyMapper.selectById(id);
        if (db == null) throw new CustomException("404", "公司不存在");
        checkOwner(db);
        companyMapper.deleteById(id);
    }

    // ★ 归属校验：防止 A 改 B 的公司（水平越权）
    private void checkOwner(Company db) {
        if (!db.getHrId().equals(UserContext.get())) {
            throw new CustomException("403", "无权操作别人的公司");
        }
    }
}
