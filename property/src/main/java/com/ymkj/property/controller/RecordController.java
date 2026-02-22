package com.ymkj.property.controller;

import com.alibaba.fastjson.JSONObject;
import com.ymkj.property.entity.*;
import com.ymkj.property.entity.app.Member;
import com.ymkj.property.entity.response.PageResult;
import com.ymkj.property.entity.response.Pagination;
import com.ymkj.property.entity.response.ResponseBase;
import com.ymkj.property.feign_client.FaceConnection;
import com.ymkj.property.service.*;
import com.ymkj.property.utils.Base64Util;
import com.ymkj.property.utils.DateUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Map;

/**
 * @author zhengyue
 * @data 2019-07-25 14:34
 */
@Slf4j
@Api(tags = "通行记录管理")
@RestController
@RequestMapping("/record")
public class RecordController {
    @Autowired
    private RecordService recordService;

    @Autowired
    private FaceMachineService faceMachineService;

    @Autowired
    private VisitorService visitorService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private PropertyService propertyService;
    @Autowired
    private RulesRecordService rulesRecordService;
    @Autowired
    private WorkDayRecordService workDayRecordService;
    @Autowired
    private PersonManagerService personManagerService;
    @Autowired
    private FaceConnection faceConnection;


    /**
     * 根据条件获取通行记录列表
     *
     * @param cardId
     * @param name
     * @param sex
     * @param recordAddress
     * @param phone
     * @param recordType
     * @param beginTime
     * @param endTime
     * @param pageSize
     * @param current
     * @return
     */
    @ApiOperation(value = "根据条件获取通行记录列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    public ResponseBase list(HttpServletRequest request,
                             @RequestParam(required = false) String cardId,
                             @RequestParam(required = false) String name,
                             @RequestParam(required = false) Integer sex,
                             @RequestParam(required = false) String recordAddress,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) Integer recordType,
                             @RequestParam(required = false) String beginTime,
                             @RequestParam(required = false) String endTime,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) Integer current) {
        Integer propertyId = (Integer) request.getAttribute("propertyId");
        Property one = propertyService.getOne(propertyId);
        if (one.getRoleId() == 7) {
            propertyId = one.getParentId();
        }
        Date begin = null;
        Date end = null;
        if (StringUtils.isNotBlank(beginTime)) {
            begin = DateUtils.stringToDate(beginTime);
        }
        if (StringUtils.isNotBlank(endTime)) {
            end = DateUtils.stringToDate(endTime);
        }
        Pagination pagination = new Pagination(pageSize, current);
        Page<Record> list = recordService.findList(null, cardId, name, sex, recordAddress, phone, recordType, begin, end, propertyId, pagination);
        pagination.setTotal(list.getTotalElements());
        PageResult<Record> pageResult = new PageResult<Record>(pagination, list.getContent());
        return ResponseBase.success(pageResult);
    }

    @RequestMapping(value = "/getPropertyDetail", method = RequestMethod.GET)
    public String getPropertyDetail(@RequestParam String serialNumber) {
        FaceMachine bySerialNumber = faceMachineService.getBySerialNumber(serialNumber);

        Integer propertyId = null;
        if (bySerialNumber != null) {
            propertyId = bySerialNumber.getPropertyId();
        } else {
            return "其他";
        }
        Property one = propertyService.getOne(propertyId);
        if (one != null) {
            return one.getName();
        } else {
            return "其他";
        }
    }


    @RequestMapping(value = "/saveRecord", method = RequestMethod.POST)
    public String saveRecord(@RequestParam String jsonData) {

        JSONObject json = JSONObject.parseObject(jsonData);
        String serialNumber = (String) json.get("serialNumber");
        String name = (String) json.get("name");
        String sex = (String) json.get("sex");
        String cardId = (String) json.get("cardId");
        Integer type = (Integer) json.get("type");
        String time = (String) json.get("time");
        String photo = (String) json.get("photo");
        String direction = (String) json.get("direction");
        FaceMachine machine = faceMachineService.getFaceMachineBySerialNumber(serialNumber);
        String phone = null;
        String newCardId = null;
        if (cardId.equals("111111111111111111")) {
            Member byName = memberService.getByName(name);
            if (byName != null) {
                newCardId = byName.getCardId();
                phone = byName.getPhone();
            } else {
                Person byName1 = personManagerService.getByName(name);
                if (byName1 != null) {
                    newCardId = byName1.getCardId();
                    phone = byName1.getPhone();
                }
            }
        }
        Record record = Record.builder().
                name(name).
                photo(photo).
                sex(Integer.parseInt(sex)).
                cardId(newCardId).
                recordTime(DateUtils.stringToDate(time)).
                recordAddress(machine.getPosition()).
                propertyId(machine.getPropertyId()).
                recordType(type).
                thirdPropertyId(machine.getThirdProperty()).
                phone(phone).
                serialNumber(serialNumber).
                direction(direction).
                build();
        recordService.saveRecord(record);
        return "success";
    }

    @RequestMapping(value = "/newSaveRecord", method = RequestMethod.POST)
    public String newSaveRecord(@RequestParam String jsonData) {
        JSONObject json = JSONObject.parseObject(jsonData);
        //新人脸机
        String newName = (String) json.get("name");
        String newCardId = (String) json.get("cardId");
        String newPhoto = (String) json.get("photo");
        Integer sex = 1;
        String phone = null;
        Integer proeprtyId = null;
        Member byName = memberService.getByName(newName);
        Person byName1 = null;
        if (byName == null) {
            byName1 = personManagerService.getByName(newName);
            sex = byName1.getSex();
            proeprtyId = byName1.getPropertyId();
            phone = byName1.getPhone();
        } else {
            sex = byName.getSex();
            Property one = propertyService.getOne(byName.getPropertyId());
            proeprtyId = one.getParentId();
            phone = byName.getPhone();
        }
        Record record = Record.builder().
                name(newName).
                photo(newPhoto).
                sex(sex).
                cardId(newCardId).
                recordTime(new Date()).
                propertyId(proeprtyId).
                phone(phone).
                build();
        recordService.saveRecord(record);
        return "success";
    }


    /**
     * 派出所通行记录
     *
     * @param req
     * @param map2
     * @throws Exception
     */
    @SuppressWarnings({"unchecked"})
    @RequestMapping(value = "/faceRecord", method = RequestMethod.POST)
    public void newFaceRecord(HttpServletRequest req, @RequestParam(required = false) Map map2) throws Exception {

        String firstDate = (String) map2.keySet().iterator().next();

        String aa = null;
        //TODO base64转图片
        String[] split = firstDate.split(",");
        for (String s : split) {
            int scenePhoto = s.indexOf("scenePhoto");
            if (scenePhoto == 1) {
                s = "{" + s + "}";
                JSONObject jsonObject1 = JSONObject.parseObject(s);
                aa = (String) jsonObject1.get("scenePhoto");
            }
        }
        try {
            String s = Base64Util.saveImageForOther(aa);
            log.info("图片地址：" + s);
        } catch (Exception e) {
            log.info("图片转换失败");
        }
        System.out.println("请求数据：" + firstDate);
        String[] scenePhotos = firstDate.split("scenePhoto");
        String s = scenePhotos[0].replaceAll(",\"resultStatus\":1,\"", "}");
        String ss = s.replaceAll(",\"resultStatus\":0,\"", "}");
        JSONObject json = JSONObject.parseObject(ss);
        //新人脸机
        String newName = (String) json.get("name");
        String newCardId = (String) json.get("idNum");
        String temp = (String) json.get("Temp");
        Integer sex = 1;
        String phone = null;
        String photo = null;
        Member byName = memberService.getByName(newName);
        Visitor byName1 = visitorService.getByName(newName);
        try {
            if (byName != null) {
                sex = byName.getSex();
                phone = byName.getPhone();
                photo = byName.getPhoto();
            } else {
                sex = byName1.getSex();
                phone = byName1.getPhone();
                photo = byName1.getPhoto();
            }
        } catch (Exception e) {
            log.info("该人员插叙不到数据，人员名字：" + newName);
        }

        Record record = Record.builder().
                name(newName).
                photo(photo).
                sex(sex).
                cardId(newCardId).
                recordTime(new Date()).
                propertyId(224).
                temp(temp).
                phone(phone).
                build();
        recordService.saveRecord(record);
    }

    public static void main(String[] args) {
        String aa = "{\"Temp\":\"36.40\",\"TempState\":\"0\",\"address\":\"\",\"birthday\":\"\",\"depart\":\"\",\"id\":\"1583912326\",\"idNum\":\"155436876945658645\",\"inout\":0,\"mac\":\"00:1E:9E:67:C7:CE\",\"name\":\"q测试88\",\"nation\":\"\",\"openType\":1,\"resultStatus\":1,\"scenePhoto\":\"/9j/4AAQSkZJRgABAQEAGQAZAAD/2wBDAAgGBgcGBQgHBwcJCQgKDBQNDAsLDBkSEw8UHRofHh0aHBwgJC4nICIsIxwcKDcpLDAxNDQ0Hyc5PTgyPC4zNDL/2wBDAQkJCQwLDBgNDRgyIRwhMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjIyMjL/wAARCAF8ARADASIAAhEBAxEB/8QAHwAAAQUBAQEBAQEAAAAAAAAAAAECAwQFBgcICQoL/8QAtRAAAgEDAwIEAwUFBAQAAAF9AQIDAAQRBRIhMUEGE1FhByJxFDKBkaEII0KxwRVS0fAkM2JyggkKFhcYGRolJicoKSo0NTY3ODk6Q0RFRkdISUpTVFVWV1hZWmNkZWZnaGlqc3R1dnd4eXqDhIWGh4iJipKTlJWWl5iZmqKjpKWmp6ipqrKztLW2t7i5usLDxMXGx8jJytLT1NXW19jZ2uHi4 Tl5ufo6erx8vP09fb3 Pn6/8QAHwEAAwEBAQEBAQEBAQAAAAAAAAECAwQFBgcICQoL/8QAtREAAgECBAQDBAcFBAQAAQJ3AAECAxEEBSExBhJBUQdhcRMiMoEIFEKRobHBCSMzUvAVYnLRChYkNOEl8RcYGRomJygpKjU2Nzg5OkNERUZHSElKU1RVVldYWVpjZGVmZ2hpanN0dXZ3eHl6goOEhYaHiImKkpOUlZaXmJmaoqOkpaanqKmqsrO0tba3uLm6wsPExcbHyMnK0tPU1dbX2Nna4uPk5ebn6Onq8vP09fb3 Pn6/9oADAMBAAIRAxEAPwD0GWNbnWLSyXAhtFEjgdM9qZFcDzdR1d/upmKL6D/69Z l PdA1RpI7tG0y7kG12cAqf8AgY4/PFa8unCaws7e0ljltA4Z3Dg7h FUOxSMDx6PaWJ/199Juk h5NW2McmttMQPJ02EhfZiOf0pd4fVrm7YERWcW1Mjv3qiVcaPHF0n1Gbc3rtJz/KgBksbyaLHbDi41W43P67Tyf0FZ9/ZNbza5dwhFtrSNdvH33C8j VbwdP7Zmm48nT4Nq m41CsBlsbGzcfPeT fMP9kHP FDV1YqM3F3RxSxjU7S1W7XybhZQ0kWedw5xj0rbjUz3wjXqAAPqak1XRYLyXUdYh3R3jSpbWjI2OnHI6HPPWqOqSXOk6vfhLaaS2tokeS4jx8jEcjH HrWLhY7I11PQt2SNdLHGVUPLNsO05yAev6V0M58570p/y1lS0j g6/wBaxfDDxyRw3DI0fkW5mKMCCMg461r2ziGKyaXjy4pLuXPqen860jojnqayMbVEF3qd5LZThL2KRY41cZTyxw2f16VRl1O3shBPclI3LebsJxvI9DStcxb4Nj5a4tXlYjjkv/8AXrg/GWvsJhYQAExrt3 gPX86jqbaKGpZ1H4iXUd5vtRk73k 8Nu48Z/KuKvL64vrhprmVncjAJ7D0qoSQfqMinsxB55zWxyC7snHFISM8j8BTST0xSlcD68fSmhC/wAWORS7ueTz9aag4APbtT R249xQAdOck84NSZweOFP86jIOzrwOuRThwoII6U7ATc7cgc lPjUEj36e1QZxgjr3 tPSTB XggdKQF2McfN3/I1r6Pqt1pVwtxaSHKnlSM/gRWLHKrNg42t19j61IrMjnBOR3B/WlYD1Kw8V6RqWopd3yzWN40fltLEdyMB0J4NX7zUorXQp7Mt9oG8eTIDySTkMK8qil3wkZ2nr7Vfs7yTAQclSCFB7ioaHc9t0i7aSL7Of4AG maNUBNtLx/Cf5VzXg/xBFcvcLcNtlcqQPYCutnRZ4mAwQQeaAOX0K4Ask8 VOOmTyB71e1Ld/bEIgYkso5Vc5GKxZ9Ki0 SNjHvDPgllB6j0rX0 3kNxBMbOSJIzkMABx6YzQBakluRp8qzxEIMFX/H0zWfayYvEz2Yj9K1dSnVNOkD4 bIHuc1z0UhF4hY8 YOvvTEdBvHnN7rTHbPOaic4ul54Kmms3HWgDy2ZftLKGMN1/slMSD880WU19pF0o0a/ntJmJJt3ACn8CcH8qSWQvComk3HPAmTBH0cZp8w3CNZTNsJ4S5 6fo4Ix NMLnSxePrpFNrr2nPhh80tup59yv B/Cuksdc07VLqG8trmOZIIyqxx9VPuDyK85dRHMu5fLQj7tw3mRfgwziqs1nB9q80/6E MrNFIzr BByB GKAPVIwX0xbfcPtF9cZkAPIGf8BV2SdUu767H3LSLyo/rjn leX2XiLWtNxI7LfW6HiaPIYe4bGD P510Om LrDUYBaCUKWlEkiOMSHnnqefwoA62CMJJpto3SJDcS/X/JquqC6slDDLahd7zn 4p/wFRtfpMt/cxuA8oWGJCfmx64/GrhZLa6P/POwtP/AB40AMnPnR3rpwbm4W2T/dHB/rVXxAW/szVGg 9IUs4/64/OrNv 6l0 F kELXUv1P8Ak02Ab301ZR8o8y9lz69s/nQ1oNOzuecatrMWnWMNwjjzlh8hVIB2nPP8q81nne4neWR97nJJPetPxLfx32rXBhVRGJHcbRjJZic1jrgYP55qYxsb1KvMkkOzkryen50ocdNtNwWxjH1peRwR0qzAcxJblRwKdGFP4DmmnGOcUKeoxyaYrDjw3BPNPAXaO2epFNycA 9GRuKhRQA4ZIzgcevelGcnsO1M3YHAxng08kAY/WgQobJJA496cuMknHNMBGc7eO30pV6kAfSgY4cE4JxU29t24Hn lQ4B6/8A66cMheTnjFIC7DOVYED8PWraSKGDK2GHI7fhWSjEHI5/pVhZR0BPTFAG3ZXjRSK8bbWXkHPIP4V6J4Y8Wm4cWl2yh24UngfnXlEcvf8AiHarkV0cqysQwPUUWA90vIUkSMsoysimrycLj0rzWy8cXcNkkbwR3DKByWKk/WrLfEW9I TT7YD3djRGLYNnTa2wGkyuf4JM8 hrn4i80qSbeAykc9MGsq98ZX19bvCbe2RX64BJ/U1nQa9e26hUMW0HIyn/ANeq9nIV0ejTH/SY898imE4FcNJ4t1GSRXIgBXpiP/69H/CWakc5MH/fv/69L2cgujAWYiFkVnGP4VO4f98mlEqhFKLjnko V/FDyKpCVm3F9y nmHgfQikEuUy2Djo33sf8CHNSBprIiyK0OwY6mD5x MZ/pUsMjfaXaHIyPma1jP8A48hrLW7EpMgLv5Y53cEfRutSLdxyuXZsehnbBH0Zf60AaEOWMrxrJuySZLYqhH1jNQy28VzaBpIkl2/8tI5MOv1Q/wBKhWRTGzPsPPDSA5/CQf1qd5MpGHGTkbd8YVv AydPzoAdbXmoacVNpdx30Yx 6diXT6cZH6it/T/GtvcLJaXRMEszjzEn4Zsdg3T VYcjs86CXzGYD5RMQj/g44NQzpHdPItyiT kdzLtk/Ajg/jQO56cNTgu1vnRwstwY4I0PXb3/rVDxdqv9l6Rrl2jY8uFbOIj 8R/9evOYZLywCmzvuh/49LgnP8AwE/4GqPibxReahpSaXNDJCBKJZFYg5btg9TQByobIAIBNWY7SQwhgveorWEyXMSkdTng10iRhIwMdqiUrG0I3Rjpp5kTk4PtUclpNGTuXHvW4EAHAo8vcfmHFRzs05Ec4ylSdwxxml6MCM5HatLUIQrrgclfy5qgy4bAB3A4PFbRdzCUbMYCdxPcjBpR8zZ6cc96Q53Z4PHalXIx1556UyROC CSaeuAfvEj60zGBg8kdvWlxkZGRjk80xD9wY4zwO570oxjpimDJBwMg9acDlSOOO1IY8deQMD9aUDK9elIFJHAyoPWjcVyAflJ/OgB2emOP609STnBNRZ57Y9cU/gDGPyoAnWTuc5FWEl bPY1TB6etKrENjdigRs2twQCvHHPNbqS6GEUvHqBc9dpXFclFIfMPPX0rQik3KwzyO1aQ3sJm482iBvkjv8Ab3yy0ebonaK9/FxWNuwKmEbGISblGegJraUeXdgk3sjT83Rcg/Z70j/roP8AGl8/RMf8et4P Bj/ABrL8uRRkqcUzdxSUU9mJ6blIja52qR64SmhiB3HbKkLUr28gJIKv9Bg1X 7kEFT6kAE1zDJVlO7GFx6hjk/lwalWX94xXcDjnAKH/A1WLMCMbvxJpp5UjaMZ6Ff/r0AXFl2INrbSTyN20n hqVHHmqikAH EA8 5U8H8Kz1cptCsQncDGPywakWcEHcMDphcsPrjH8qQGhFIAZMKcY5CoMfih/pThJ/oxTI2E8hSGT8V 8tZ4fKAZ3A9yuf58iphLudGL52jrnp/wACAyPxosIuSbXCR7laFeoZzJHn8BuWuW1wn 0AFBKY4Pmbx B9K31ucZlLEE8K 8gn6MOD Nc5rOReHP3tuclcE/rSKRLocXmXUrsPujj8a3/JOAeazNDWK3tS0jYaRsgE9u1bRmQgHPBrGe51Q0RAI8Umz5qmJA tIeee9SaGfPH5twMn5duP1zWXcLtuGDYA38Y9K32j3MDVS4svOUkffHSrjIzlG5kMhVs8bSMU0Arjnp2Nay2uRsYHA6ZqN9LdW3oMntjtVqZm6ZluCpOSRzn6Ug5Iyxz0PatH7I8ikKpDA9CvIqKWymV8iNuRjIquYlwKxUg8nA tOHBI6t61ZSFwoV1bg8HGePf0qQQlWzwe PWlzj5CgT6jGacGOTxkgcDsatyQBhkDoePaoWhIB56dKrmJcWiPgEAd6f3xTcYXOBnPPFBHzAjIx7VSJHEDGe/TrS42gZBPFJyGJJAyMGlVQO4OPSgRKjEYIP8A9ar1od0jDJ5XI4zWcp3cY4q/YNumxjllIzjp3/pVR3GWeQevNXLcZhXcxZGz8uMgVVKEMVIOQeRTxPKoVQflXsO9bV4uS0NcPOMZe8W0UkBg7KehA6VWcYkI5/GpWukaJiMq4IIBHWmTp8wkH3W5rOjeLszbFRi1eGtgdf8AOKiIPSpIry0usCKZC/8AdY7T Rp7RkE1lc5JRcXqiibaPdkLtJ/u8VC9s DsIb2IxV8rzUZHWmQZpYxkB1ZfrxmgOpByeT09P51fIOMdR6Gq726ehX6Hj8qAK4KlxwMj0xkUqyunzHLE8ZJ5H4gUSRSDJU7gfQ4/SoNxUjIxjrkYoAuLMAe49c5A/wAD NZF8Fa7LYXBHbgVbOD2zk/57UyG2E08xCjaAOvvUsqKuyisx65 7/dqeDUZo2AJ3D3NWmsFyWPcc1VlstmQMgY6VN0be8jTg1JJuCT9CauLcArxXOCExjgjHTOKtwSuuARWcomkZPqb6MeDT8At1/CqkUoIAz2p5lCk1BZawv4UqsoJGelUJLvavBzWe9/ICcL35zxVKJLlY3zInXj6kVG5UkccVzzX05G4HAHcmmtcyjJZ8MelXyEc6N7CkkYximFARjqRxWQl844 YnP61Zhv/mxJjGcGpcGNTTLDRhc8VEU5NXCA65BBGO1Qlef1zQmPcz5UKg46E55qBs5JJBJFXZhu78n9KoyYB6k4/I1smYSQAg9TgZ5FO3cZxzTQCckjHtTgDjnGcevSrIJFwQODya0dI/4/hgcKpY5xyB2rMUNt9MHJrU0pmEryKRnZjkZppNvQqLSd2XWHzE0wjI4NSsCTk96bgV6KWmpi3qR/rUqS7U2upZD6dqQqMetMI9aiVNMqE3HY559pGCOoxz3qSG8urRJGidzGuMg/Moz2oKnAyeBViaIwadaw/wAUxM8g/wBnoM15EZO56uMajCxMmuJyJ4fmHBMZ/of8auR3drOcJMA391xtP6/0rKaFUtLZTjdMWnfPZR0qu9uESJjkEoZnx0AJ4Facx5Z0LxsByCPqKiKnHPSsRZbu0OElbIjDMuepPt0qymsSIxSeEHnblflP9R/KquFi64wDVaY8cjIqRL 0lAKyhCez8fr0ps4 Xg5B6GmBnO2wkKcN6N0/pW1pluU0vzZFwZWz ArFjgNzfRwDOWPp2rsLizikiWJhlEXaAOBWU2bUo9TJmlAPyx/L7uBVKeSNs/IcexDUl9o6Fi0She2M1mPashwIwNpx7GoSTNm7FjAzx19MVLEoY5JwaohZlJO7IzyM5FX7aNjGsuMA80mrDWpeVdq571HI7Z55PpWgkGYNxPPpVK5UKxpDsU3fPB6fWmgDPPemyfeI5zTVfkdB9adxWuPZCxC7cjvxUq24YD5SD65pIpowRuOc1eQwsAN689M8U YlwRQe0UHcBhqgMDIc8n12mtSWIgZHP fWq5AY9OcVSkS4DLaZ4iqO3yg4Gavv8y8dMVSK5zz9eKmhbaqqSMAUOw0MmTK 9UGXLgdweg9K1ZQdvT3rNkBVjzkk9On f/rVUSJjCMgjj6UoDYHB/CmchuD8w5/GpFHGCDx3 laIyH5JBIX6H0rodC06a6tWkjMABJUB5lU8exNYCZ24XP4f/Wrp9IsJ5dKicW5dWyQQy5P5nNXB2dyWi4dB1E/ciRxn GZD/WmNoOq4J/s c8/wgH RpH0u5xu xyY/3Qf60w2N1Hx9nuEz6Rt/Sun2vmLlEk0rUYvv2F0PrC3 FVHtbhPvW8y zRkf0q3m9hOFkvIyPeRaVdX1OEkLqVyAOxlJ/nVKbaE0YFpZx3E4ic8MMYxkn6f/AKquX nm7vJPLcKCqxKMg7UHtwf0pbCJYzJdMv8AqkJBPYngUWkLWo8wyOY4YWdlJyCx6ZBryoo78ZNSqW7Fe7tJJ72SNFXa yCNc4IUYycHn1pk0H2jUGjKkCWcRKMY ROtW7eS6SDznkJWOPcVXjLHpwcj VSJMYVkZwB5UYHQr8zdgOVz FM47GUIlur3zW WKSRpiT/zzTp/KqG3IeYqPliaUj1ZjgVvGBPKmBj8vKC33DjaDyRlcj9BVVrBPKbypN6PIu8ghgqKOmVzjn1qkwsYskDrbtg4yViGPpk1sTwmGzjTJ VQDmktbRri tLZgMqjTyYGeSeB VausQFYWYD5QOgHaqQGf4ctw08l6642jy1 tbcj8H0qCwthZ6XDEOTjcSfU0jE5xjpWE3dnZTVkQTsCc4/Ss VUZjgZNaRi3n3p8Voi8nr6GpKMiKyLfwjb0571aitNpVBnavvWpsQDGBgURxgNkihsCN8RwheOaybvljzx6Vp3MmWJHQVlzHcx6kUIChIm3k0mzzMhCAx79KtbMjB/nS XtcEfdPvTEUfIkVuSDzzyaC9zFwjEqeRnB/nWn5at1/WkFupzlAadxNMzlvLiM7XUZ/2TirC3IcZKsvvjNWfsqngL2oFsFHCii6FqMQh1ypznipFG3oBSiLa2ak2g45ouOwxwSh4zWZPjfnABPWtVhkYrPulKuvHP860izOexXBGMemTjrTlYnYAuT v eKbgl1IA7cetSqpYZ2AnORkdK0MbF2wsvtuS0qQ jOpINekaLYm20qCEsCUUZZD374Necw7o4gqnB7nvXV EtSeO8FjK26Ob7hP8LVlJs0dOyudV5GzJBx2Jz1 uaRbcHOFAB6r6/jirY65B47nH9KXA/wDrf4VN2QU/svyDBbA9OCPxxTHtyQAT9D0H481oYBGf1x0 tJsB6Yz6etNSa2FY8hjJFtbxqSjXMhlbb8uEX6U4XE08CoXJ 1zbsED7i1FNcxbpi9u2UHkK0cmOvoDnFSweQ10NszqIEEWGTjPU8jP8quw229WX2mWOKKFoyTNIXbBxhV5/nSRXVvMsZJKiV2nYMuPkXgetVblZZWneHY5SIQxhHBOSeSR2qG5UqZ4VVhuSOziyMZzjcR tFibF3MZSJyBuCtcsQe7cDpVWWImd4lbcY40iDHkiRzkkHr0qKQpcXT7cgSXCwqRx 7jHNWrKTcv2pznc8t2eeyjCUWAv6KnmXt/MX3RRv5Me7HQDn9a0bxWCsgtZZAR1CjbWTbwm08NxFsh5gZGPqTzWrHdTmztW4w0YLcd6pRbFdLVlaTG2qxXkj8a3BbrLGCbW3bPXDEVE1pHjjTgQPSYj tQ6TN1WVjKA2g9zTQxxzWmLPsNNX15mJ/rQtmgYh7KNc spP9aXsmHtkUE5wM/hTmbahPpWiNOjAJW2cD/YkJqleC3gkEbfaEGOcrnFT7NlqrEyp3wGJqgW54NaEsVvKW8u UHsGQiq32KbqrROPUP/AI0crQ dESn1PHsalA3J1o x3IGfs7n/AHSD/KkJdMiRHQ5/iUipsyrokVRuHGakH8qYhB6HNP5yKLMYuAe1IygD0HakBOcmlPIz0NAxhx1pRnA/rSE4oXOMdeM0xCEEDH9azb7iRDzkVonpz NZ90rSTqqjJ4AHrVRM5bEdtDvm3PnYnzNz Qq0H6/Jwc9D0pSq28gskwxUb5j/ALXYfhT1jIk7n2qpMVKKJU2twPSrVjIYr63cdVlXH5iqifK4AFaOlQ/aNWtkHeZSfw5/pUNmtT3VY9MO3ccZ9vX/AOvTT2/lTgoOeef8/lQU96RyCAjP f1o7/0pNjdjzSZIHIoA8ZiDKbdHG4Ipnk9z2q1ZRqLL7RcKpYkyHI6GqbMXSYqeZXES/Sr93mOxjt1BDSkJ eK2JII1BS1DjGS95Jn07UsEk8SwnzZAFhe5kG49/uii5w5uwvRmS1j4xwOtE7 b5oUcTTJbr/uJyf5UgIvNdYWd1jdooAzFV24d wxjtU8pZLZraNVxIY7QEZyBnJA/Wo4yk06Fhhbi5MpA/uIOK1LOEzavpcG0EJuupPqen86YFzXwFiitk7AIP0FWVXFskfUL8uBVXUT5 tQoeQp3EVfIxET6c1cX7xE/hEjuJYo8kjA4G8VWl1i5QERiAgdzIKlN55cYUgf8BOKz5tRUuTtc /Fdfs7nJ7ddyRtXvHIHm26 wbpU9pNNI5Z3Vh6hgapRaipz 6c8 1aKXsaIuUZQe5GaHTsJVr9S6l88A aNih645rMuNVtWndmdkIOOnSlmljfdsx06qStZkh4b55ADkdQev4Vm6ZqqqJmv7FyQZt/1Wmn zW/gG4nHC4NVyquSWYnJJyUB6/hTDbqcY8rv/CR/I1PsxqsaEcVkTujkkQ/7L 1XEjkAAjvZcHs COlc80ZVyADk9Nsmf51KjyoSQ0y/hkdfapdMpVjdktXJyYrSY piwcY9frUT2adWsFP/AFzlIPT3rOS9uYgB564wSAwx/MVaXUroDLQpIoPYjn9an2Zoq3mOaztxnMd3H CsOPwqNra2ycXgXHaSMjvUw1WM8SRPGM4PWozqccmCAcZwM4NT7MtVyE6ezk XdWrY/wBsj YoOmXgAKor/wC5Ip/rQZoXJ3RRgcFWC9T36UwvbgjaF/AkUnTK9uRtBOpI8lyeRgDNOMX9nW5vZ1/fHiCM8ZPqatxKIpMnGTnOPesa/uXnleSRx8pwuOMAdBUNWNVLmRBalsySPndnLMe5qdpAJFORnGOlRQKfJYDIyanhjRG55Pbipe5rDQlTdy5GABxkVveFtkd 1xJgFVwgPqa58o7NmXhQenrUxmMRARvu856c0E1ZHqEdyCvB9/8A6/8A9enNKsi7WBIPocVwdj4gkhIWY719R1rprTUobpco foeaRzmvB5cAKq0mCc4dy2PxNT7lbJyMe9ZwfcAc59 1ODEY5H4GkB5LE6maON4IjtXcSqkEE wOKstdQveK7JKDEnmAgjGOg49abpo3G4uiPULkd lVkzL5vpPKIgf9kda2JROiwRmH/SSvlgzESIVOW7kjNIYpUWJEkifyomcYkGS7d8HBpsn79pSp/10qxD/AHVpjlZ3c4B864CjPZFpAW7S2dZtjRsvlwrEhYEZZj8xrc0ICbVtTvB9yJRAhPt1rDsovNthOyptZ5JjuGflHAArofDkLW3hlZXYlrhy/wCGcD9KYiCCNn1aeZ1ICqAue a1oIfNKx/3uM lUrUBnmkHOX2g/StqwjzOv yCaPMLX0OWv42huGhkzlTg1nuyk471q I3P9szbQeg6VnxQgDcRz9K9em7wTPCqrlm0OgQL8xH6VKzlnxxSZwOKaMjk9abJixs0hRcYJPXiqZZmPqetWJckHmoE68VjJHRF6DCxPQ4 lAJx/Fn1NKcluBz9KY3XpzSsPmYpd uc5pUmOOnT3qLPPSg9sCk4lcxeF1yAS340pmjbBKJn2X8ao8du/40u5unSlyj5y4WU8jcv0aoiM8byf8AeAJNVzLgY5/E00PknrRyh7Qm8vspXHThcfyqTyyqO/BwDzk1X3HHDGpRI3ln5jjBzk9qiUTSNZbEsEzbGckkqo69 KzmUvxnHrUhmxGVHfGeMcYpoIXg9xXDN6nrU/hHoMfKfw5qwNoGDgUkNoZbFpdwV2bahYHAA71HLa3ioceUwHXDYPv1FKxoprYuRYKGXA/2F/rTGiTn5MZOePWssXV2jcSvsHRWAP8AP lTLqU4I3pEx7blIoJnCTZaaHA4Y 3epbZrmCTdFJhvpVQank4e3I/3XqeDUbMn5jIn 8v GaTMrM7HR9Rup2CTRhTjPmK2R tb2SIjK3Cjkk1xljf2pZQl1EcnGN2P510K6vEEdA2XzwF5zgioA42PTVWzEEE OS2WX8Oahj0W5iMISWGURq2Buxlj3rrm8J3Ccw6mTjoJIgf61C gavFgLLaSgdNwK/0roMrnJf2df2yRYti4iRiNrhsuaqSwTwxonlSK0VvgZQ8ux5rsn03Vo2DNYQuBxmOUA1DHBcyzFXimt1Ucu7A8 gosO5iXQ y6S8K9diwr9e9dTKi2WlW8HRYohn8qyjd6TBdxWpxLMX 8y7gG p4z9KtX sQwRPkfN90HZvH5ZBoANOANvFhg2RuJBzyeTXQacPld/QAVzmlzxNHzMjFRgnG0ZPbBro0dYNOkbIDFS2KSWoPRHKXg 0alPMzDbuIH4VFJhRwKjB81GcZ3ZyDUQeQn5zuI9a9eGkUeFV1m2SNj6H6UzORnH501pAF5U5HpTkeKTjeB9eKG9SUmRP61AuQwGMfSrskLDJBGPaq MNnrWctzaN7DSh681GVBPIOfWrG3cMcVGV5xgCkMhMZ/yaMY79KlHDetKwBHBGfamJ6Fb7vYEGoWLHsBV3bnGc/Wo2h6n lJopMrbTz16UKexP509lbpj8qYQc89frUj0HA0SEsBGuOaaQBgjNRHJ3MRnsDWVWWhvRpc0kKnPJ4z0p PcnH f61Gpxnj2q1ZR/aL6KMDJJBP0rg3Z67dlYXVrqeze2tbeQoY4gzgDqT7VXh1iYAiaNJARg4G04/Cqupzefqt1L1Jk2qP9kcCqyhdxA4 laW0M1KzuaKPaTOFSSSIdxKOP  h/hU0tsYihYYVjgMOVb6GspGyXUHBPXmrmn3bRN5bMfKbqhGR9eaylE6Y1 5M8PoD14yKaYCrdD1xVq4iVbcXMJ3Rq4DqD93PQj2P8 Kj3/uQw6ZHoa53OUdzrhyzV0hhhwnzLj6iukku4ptHaDyWWRU3IyMCR/UViyP 7YbSTgHIPA/pSCZjAYzMwixkIehP4U41O5FSgpNOKPYMgDmqtxeRQKS57dO9aj2qHgg7fUGuZOmsb6bzHJUOQo74ruPJGPezXbbY1IX0FKmnM6gyHOO1aMcUcK4VQB VLvULksAPrQIyLnT0C5ZQccjIzXJ6zaskSqsCzGR8bWz6dsV3c88WCDIn03Cue1CG4uGzFMI48Y QckfWiwyjB4f0IeDZ7u8C21 oLkeadyN2XGefyrM0W9ectDHdXzqsZYxOQyY/E5FOuNDjmiaVdrnPLA5/WqVxps1qyiHzVkf5RtbGaE7Mb10NWAny2BByKgk4fcOPWnW1rNZWSpctulJJYn36UOpOK9WLvFM8KpHlqMgeXsO9MUAYz61HI21yDS4U5xmsmzVIlcAg4OPxqFS Qd7fnRgZwHJ opu4K33lJqS2rFlTIf4vpkUhLDJwvHpSJLj8aZPMEjOe/oKbYiM3Hlk5XJ tMOoIOPJb3wapMXlZiBkZ tAXHSmmJl9b2AgZR1PqBmpFurfoXx35FZ/ljGDn8qUQ 3507k2NJZYGziRM 5pGRWB2lT9DWf5QD57d6PJAbhcfTNJ2KSJZfkHIyPpUWzMB2jpzU3lhRyOfepYFxJgkbTjqeOa56sW1odeHqJS1KOdhyR la2i4t4rm fgRRts uMZ/lS3OiPs861G5CcMndf8A61Sarbz6boqo0bxxzMsak8ZA Yn8TXDax6SdzJWVZk8q8QSqM4k6OvuDVK9snsnT5y0UgzHJjGfY 9SK5PVv16itNIheaLJbv94ElDjoR/n9apPUUkYAPzYz3wcU H5SwHfjkdPrUI3ByrDae fWrEChxyB0wpA702rkJmrYygw3Ad85Cqy9mHPH elRHfDuiLAgHqR1qNFKxK2Dktlh6it3RljntpYJkSQwsNpYAkqRx/I1lOFzqw1dUnqroyzLlcNGM4xwcU2UoSoTIAX3qa jWHUZLeJGUh Pm4OQO1VtrRkh1249RisOWzPXpypySZ2v/C5/D 0/6FqhPb91H/8AF1xN14/WfV7u5jNxFBcNkAxKzIPb5hzXB0V23Pmzt4/G5gl3DUNSlX0eNRj/AMfNWbnxzpepxrFqdvfyxIcqqsBk /Irz inzsDsn13w3HPDLaR6nDtYFkKIw98HdmtdvH2iMPLa0vDF6bFH8nrzaihybKU3y8vQ66 1/RDL5 mx6hbyZyUIXaT653HFbCePdH8yGSW2vndUw2VQ8 3zV5zRSuStD0G/8daXcsfLt7tRtA5Rf/iqqxeMrBUIeG6J9lX/AOKriKK1jiJxVkc8sNTk7s62bxRYyNlYrj8VX/Gm/wDCT2XP7q4/75X/ABrlKKHXmxrD00dSPEtmP Wdx/3yP8ab/wAJHabs7J/  R/jXMUUvbTG6EDqR4mtF6RT9f7o/wAaG8S2hORHP/3yv NctRR7aYlh4I6Y I7Qj/VTfkP8aUeIrPHMU/8A3yP8a5iij20w rwOoHiOyC48qfHptH NL/wkln/zzn/75H/xVctRR7aYfVqZ1H/CR2e7Plz/APfI/wDiqX/hJLIZ/dT/APfI/wDiq5ain7eYfV6Z1L J7ZuBHOAevAz/ADqSPxTZpEFMVxlfunav689K5Kil7aY1QgjvIPHlrb2/lrBcMw4ViBn8eag1PxrBqtukdyty5RcKSo4P51xVFZS11ZvGTirI3xrttjmKU8eg/wAa0LPxTYW1mITFclskkhV7/wDAq5Cigbk2bt1rNrNK0kaSjd1DKOv50sWt2yKoZJTt6YAH9awaKLknSN4htdseyOcMBhgQMEfnVvTvFlpY3RkaO4aNhh1CjJH5 tchRSauO52dz4usJb6SZYbgxyYyroucgfWg LrAqP3Fx1HylVZcfi1cZRU8iNVXmtgoooqzEKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooA//Z\",\"sex\":\"男\",\"time\":\"2020-03-11 15:38:46\",\"validEnd\":\"2020-03-12 15:20:26\",\"validStart\":\"2020-03-11 15:20:26\"}\n";

        String[] split = aa.split(",");
        for (String s : split) {
            int scenePhoto = s.indexOf("scenePhoto");
            if (scenePhoto == 1) {
                s = "{" + s + "}";
                JSONObject jsonObject1 = JSONObject.parseObject(s);
                String scenePhoto1 = (String)jsonObject1.get("scenePhoto");
                System.out.println(scenePhoto1);
                String s1 = Base64Util.saveImageForOther(scenePhoto1);
                System.out.println(s1);
            }
        }


    }

}
