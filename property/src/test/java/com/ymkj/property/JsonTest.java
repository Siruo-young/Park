package com.ymkj.property;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.Elevator;
import org.junit.Test;

/**
 * @Author: jianshuai
 * @Date: 2020-02-28 14:54
 */
public class JsonTest {

    @Test
    public void test01(){
        Elevator elevator = new Elevator();
        elevator.setId(1);
        elevator.setName("name");
        elevator.setBuilding(2);
        elevator.setNumber(1);
        elevator.setSn("11111");
        String string = JSONObject.toJSONString(elevator);
        System.out.println(string);
    }
}
