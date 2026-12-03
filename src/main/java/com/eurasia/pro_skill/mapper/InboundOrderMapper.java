package com.eurasia.pro_skill.mapper;

import com.eurasia.pro_skill.entity.InboundOrderEntity;
import org.apache.ibatis.annotations.*;

// SQL 只写在这一层。#{属性名} 取的是参数对象上的同名属性。
@Mapper // 让 MyBatis 为这个接口生成实现
public interface InboundOrderMapper {

    @Update("UPDATE inbound_order SET order_no = #{orderNo} WHERE id = #{id}")
    int updateOrderNo(InboundOrderEntity entity); // 改到这一行就返回 1

    // 完成时只改状态。#{status} 是要写成的状态，#{id} 是这张单的主键。
    @Update("UPDATE inbound_order SET status = #{status} WHERE id = #{id}")
    int updateStatus(InboundOrderEntity entity); // 改到这一行就返回 1

    /**
     * 只有数据库里的状态仍等于 currentStatus，才把它改成 nextStatus。
     * 两个请求同时完成同一张单时，先到的更新返回 1；后到的因状态已变更返回 0。
     */
    @Update("UPDATE inbound_order SET status = #{nextStatus} " +
            "WHERE id = #{id} AND status = #{currentStatus}")
    int updateStatusIfCurrent(@Param("id") Long id,
                              @Param("currentStatus") String currentStatus,
                              @Param("nextStatus") String nextStatus);

    // #{id} 是调用时传入的主键，不是写死的 1。查不到返回 null。
    @Select("SELECT * FROM inbound_order WHERE id = #{id}")
    InboundOrderEntity getById(Long id);

    // 插入草稿。列清单里没有 id，id 由 MySQL 自增，useGeneratedKeys 把主键写回 entity.id。
    @Insert("INSERT INTO inbound_order (order_no, status, created_at) VALUES (#{orderNo}, #{status}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(InboundOrderEntity entity);
}
