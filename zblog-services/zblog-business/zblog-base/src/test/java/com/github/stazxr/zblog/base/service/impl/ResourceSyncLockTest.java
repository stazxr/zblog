package com.github.stazxr.zblog.base.service.impl;

import com.github.stazxr.zblog.permission.mapper.ResourceMapper;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** 用独立连接模拟两个节点在资源表为空时同时启动。 */
class ResourceSyncLockTest {
    @Test
    void lockSerializesWritersUntilRollbackOrCommit() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;LOCK_TIMEOUT=150");
        Configuration config = new Configuration(new Environment("test", new JdbcTransactionFactory(), source));
        String path = "mapper/ResourceMapper.xml";
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            new XMLMapperBuilder(in, config, path, config.getSqlFragments()).parse();
        }
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(config);
        try (SqlSession first = factory.openSession(false); SqlSession second = factory.openSession(false)) {
            try (Statement statement = first.getConnection().createStatement()) {
                statement.execute("CREATE TABLE resource_sync_lock (id TINYINT PRIMARY KEY)");
                statement.execute("INSERT INTO resource_sync_lock VALUES (1)");
            }
            first.commit(true);
            ResourceMapper a = first.getMapper(ResourceMapper.class);
            ResourceMapper b = second.getMapper(ResourceMapper.class);
            assertEquals(1, a.lockForSync());
            PersistenceException error = assertThrows(PersistenceException.class, b::lockForSync);
            assertEquals(50200, ((java.sql.SQLException) error.getCause()).getErrorCode());
            second.rollback(true);
            first.rollback(true);
            assertEquals(1, b.lockForSync());
            second.commit(true);
            assertEquals(1, a.lockForSync());
            first.commit(true);
        }
    }
}
