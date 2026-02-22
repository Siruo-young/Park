package com.ymft.ymft_image;

import com.ymft.ymft_image.util.DateUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

//@RunWith(SpringRunner.class)
//@SpringBootTest
public class YmftImageApplicationTests {

    @Test
    public void contextLoads() {
        System.out.println(DateUtil.getDate("yyyyMMdd"));
    }

}
