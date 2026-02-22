package com.ymkj.property.dialect;

import org.hibernate.dialect.MySQLDialect;
import org.hibernate.dialect.function.StandardSQLFunction;

/**
 * @author zhengyue
 * @data 2019-08-06 11:16
 */
public class MyMysqlDialect extends MySQLDialect {

    public MyMysqlDialect() {
        super();
        registerFunction("GROUP_CONCAT", new StandardSQLFunction("GROUP_CONCAT"));
        registerFunction("replace", new StandardSQLFunction("replace"));
    }

    @Override
    public String getTableTypeString() {
        return " ENGINE=InnoDB DEFAULT CHARSET=utf8";
    }
}
