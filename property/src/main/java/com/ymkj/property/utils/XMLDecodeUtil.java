package com.ymkj.property.utils;

import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.util.List;

/**
 * Author：coderXp
 * Description：xml文件解析工具类(采用dom4j方式)
 * Date：Create in 2018/11/28 16:20
 * Modified By：
 * Reason：
 */
public class XMLDecodeUtil {


    /**
     * 尝试从xml中获取指定的值
     *
     * @param xmlStr       xml字符串
     * @param propertyName 指定的值属性名称
     * @return 指定的value
     */
    public static Element decodeXml(String xmlStr, String propertyName) {
        SAXReader reader = new SAXReader();
        Document document = null;
        try {
            document = reader.read(new ByteArrayInputStream(xmlStr.getBytes("UTF-8")));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        Element root = document.getRootElement();
        List<Element> childElements = root.elements();
        return childElements.stream()
                .filter(childElement -> childElement.getName().equals(propertyName))
                .findFirst().orElse(null);
    }

    public static String XmlGetOne(String strXML, String order) {
        StringBuffer sb = new StringBuffer(strXML);
        String result = "";
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory
                    .newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            org.w3c.dom.Document doc = builder.parse(new InputSource((new StringReader(sb.toString()))));
            NodeList list = doc.getElementsByTagName(order);
            for (int i = 0; i < list.getLength(); i++) {
                Node book = list.item(i);
                result = book.getFirstChild().getNodeValue();
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }


}
