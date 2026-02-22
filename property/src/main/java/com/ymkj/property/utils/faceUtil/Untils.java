package com.ymkj.property.utils.faceUtil;

import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;

import java.util.*;


@Component
public class Untils {

	/** 
	　　* 把数组所有元素排序，并按照“参数=参数值”的模式用“&”字符拼接成字符串
	　　* @param params 需要排序并参与字符拼接的参数组
	　　* @return 拼接后字符串
	　　* @throws UnsupportedEncodingException 
	　　*/
	public static String createLinkString(Map<String, String> params) {

		
		Map<String, String> mapparams =sortMapByKey(params);
		
		List<String> keys = new ArrayList<String>(mapparams.keySet());
		Collections.sort(keys);
		String prestr = "";
		for (int i = 0; i < keys.size(); i++) {
			String key = keys.get(i);
			String value = mapparams.get(key);
			if (i == keys.size() - 1) {////拼接时，不包括最后一个&字符
				prestr = prestr + key + "=" + value;
			} else {
				prestr = prestr + key + "=" + value + "&";
			}
		}
		return prestr;
	}

	public static void main(String[] args) {
		JSONObject jsonObject1 = new JSONObject();
		jsonObject1.put("Device_No", "2002250099469");
		jsonObject1.put("Device_AppID", "mj564674071ffe6929");
		Map<String, String> map = new HashMap<>();
		map.put("appid", "mj564674071ffe6929");
		map.put("deviceno", "2002250099469");
		map.put("timestemp", "20190111165258365");
		map.put("data", jsonObject1.toJSONString());
		String linkString = Untils.createLinkString(map);
		System.out.println(linkString);
	}
	
	 /**
     * 使用 Map按key进行排序
     * @param map
     * @return
     */
    public static Map<String, String> sortMapByKey(Map<String, String> map) {
        if (map == null || map.isEmpty()) {
            return null;
        }

        Map<String, String> sortMap = new TreeMap<String, String>(new MapKeyComparator());

        sortMap.putAll(map);

        return sortMap;
    }
	
	
	
}
