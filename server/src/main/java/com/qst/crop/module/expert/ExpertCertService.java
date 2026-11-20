package com.qst.crop.module.expert;

import com.qst.crop.common.BusinessException;
import com.qst.crop.entity.ExpertCert;
import com.qst.crop.mapper.ExpertCertMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 专家认证：提交/查询/审核，通过后同步专家名片 */
@Service
@RequiredArgsConstructor
public class ExpertCertService {

    private final ExpertCertMapper certMapper;
    private final JdbcTemplate jdbc;

    /** 提交或重新提交认证 */
    @Transactional
    public void submit(ExpertCert cert, String userName) {
        if (isBlank(cert.getRealName()) || isBlank(cert.getTitle()) || isBlank(cert.getFields())) {
            throw new BusinessException("姓名、职称、擅长领域必填");
        }
        cert.setUserName(userName);
        ExpertCert exist = certMapper.selectByUser(userName);
        if (exist == null) {
            certMapper.insert(cert);
        } else {
            if (exist.getStatus() == 1) throw new BusinessException("认证审核中，请耐心等待");
            if (exist.getStatus() == 2) throw new BusinessException("您已通过专家认证，无需重复提交");
            certMapper.resubmit(cert);
        }
    }

    public ExpertCert my(String userName) {
        return certMapper.selectByUser(userName);
    }

    public List<ExpertCert> pending() {
        return certMapper.selectPending();
    }

    /** 审核：通过则升级 role 并写入专家名片 */
    @Transactional
    public void audit(String userName, boolean pass, String remark) {
        ExpertCert cert = certMapper.selectByUser(userName);
        if (cert == null || cert.getStatus() != 1) throw new BusinessException("该认证不在审核中");
        certMapper.audit(userName, pass ? 2 : 3, remark);
        if (pass) {
            jdbc.update("UPDATE tb_user SET role='expert' WHERE user_name=?", userName);
            // 名片已存在则更新，否则插入
            int updated = jdbc.update(
                    "UPDATE tb_expert_profile SET title=?, fields=?, org=?, intro=? WHERE user_name=?",
                    cert.getTitle(), cert.getFields(), cert.getOrg(), cert.getIntro(), userName);
            if (updated == 0) {
                jdbc.update("INSERT INTO tb_expert_profile(user_name, title, fields, org, intro) VALUES(?,?,?,?,?)",
                        userName, cert.getTitle(), cert.getFields(), cert.getOrg(), cert.getIntro());
            }
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
