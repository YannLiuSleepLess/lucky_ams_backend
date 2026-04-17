package com.example.employeeattendance.common.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

/**
 * 雪花算法 ID 生成器。
 */
public class IdGenerator {
    private static final Snowflake ID = IdUtil.getSnowflake(1, 1);

    private IdGenerator() {
    }

    public static long nextId() {
        return ID.nextId();
    }
}

