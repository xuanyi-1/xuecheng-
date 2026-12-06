package com.xuecheng.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xuecheng.auth.entity.XcUser;
import com.xuecheng.auth.dto.OrganizationAccount;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface XcUserMapper extends BaseMapper<XcUser> {

    @Select({
        "SELECT u.id, u.username, u.password, cu.company_id AS companyId",
        "FROM xc_user u JOIN xc_company_user cu ON cu.user_id = u.id",
        "WHERE u.username = #{username} AND u.utype = '101002' AND u.status = '1'",
        "AND EXISTS (SELECT 1 FROM xc_user_role ur JOIN xc_role r ON r.id = ur.role_id",
        "            WHERE ur.user_id = u.id AND r.role_code = 'teachmanager' AND r.status = '1')",
        "ORDER BY cu.company_id LIMIT 2"
    })
    List<OrganizationAccount> findOrganizationAccounts(@Param("username") String username);
}
