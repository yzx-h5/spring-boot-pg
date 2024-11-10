package com.book.store.log;

import com.p6spy.engine.spy.appender.CustomLineFormat;

public class LogFactory extends CustomLineFormat {

    private static final SqlPrettyFormatter FORMATTER = new SqlPrettyFormatter();

    @Override
    public String formatMessage(int connectionId, String now, long elapsed, String category, String prepared, String sql, String url) {
        return super.formatMessage(connectionId, now, elapsed, category, prepared, FORMATTER.format(sql), url);
    }
}
