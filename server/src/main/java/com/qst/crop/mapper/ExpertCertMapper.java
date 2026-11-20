package com.qst.crop.mapper;

import com.qst.crop.entity.ExpertCert;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ExpertCertMapper {

    @Select("SELECT * FROM tb_expert_cert WHERE user_name = #{userName}")
    ExpertCert selectByUser(@Param("userName") String userName);

    @Select("SELECT * FROM tb_expert_cert WHERE status = 1 ORDER BY create_time ASC")
    List<ExpertCert> selectPending();

    @Insert("INSERT INTO tb_expert_cert(user_name, real_name, title, fields, org, intro, cert_imgs, status) " +
            "VALUES(#{userName}, #{realName}, #{title}, #{fields}, #{org}, #{intro}, #{certImgs}, 1)")
    int insert(ExpertCert cert);

    @Update("UPDATE tb_expert_cert SET real_name=#{realName}, title=#{title}, fields=#{fields}, org=#{org}, " +
            "intro=#{intro}, cert_imgs=#{certImgs}, status=1, audit_remark=NULL WHERE user_name=#{userName}")
    int resubmit(ExpertCert cert);

    @Update("UPDATE tb_expert_cert SET status=#{status}, audit_remark=#{remark} WHERE user_name=#{userName}")
    int audit(@Param("userName") String userName, @Param("status") int status, @Param("remark") String remark);
}
