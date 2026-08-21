package com.enterProject.enterProject.common.utill;

import com.enterProject.enterProject.auth.application.port.out.IdGeneratorPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * SnowflakeIdGenerator
 * 프로젝트 내부 snowflake 사용 방식 통일
 */
@Component
@RequiredArgsConstructor
public class SnowflakeIdGenerator implements IdGeneratorPort {

    private final Snowflake snowflake = new Snowflake(1L, 1L);

    @Override
    public long nextId() {
        return snowflake.nextId();
    }
}
