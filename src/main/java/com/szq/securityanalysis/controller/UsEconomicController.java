package com.szq.securityanalysis.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.szq.securityanalysis.common.constant.Constant;
import com.szq.securityanalysis.common.response.RequestResult;
import com.szq.securityanalysis.common.response.ResponseCode;
import com.szq.securityanalysis.service.crawData.UsCrawDataService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.conscrypt.Conscrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Author szq
 * @Description TODO
 * @Date 2022/8/18 22:05
 * @Version 1.0.0
 */
@RestController
@Tag(name = "美国经济数据")
@Slf4j
@RequestMapping("/usEconomic")
public class UsEconomicController {

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private static OkHttpClient httpClient;

     @Autowired
    UsCrawDataService usCrawDataService;

    /** FRED 请求模板缓存 */
    private String fredParamTemplate;

    /**
     * 初始化 HTTP 客户端。
     * FRED 的 CDN 会检测 TLS 指纹，只放行 BoringSSL/OpenSSL 等现代指纹，
     * 因此这里注册 Conscrypt（BoringSSL）并使用 okhttp（默认 HTTP/2）发起请求。
     */
    @PostConstruct
    public void init() {
        // 将 Conscrypt 注册为最高优先级 provider，使 okhttp 默认使用 BoringSSL（TLS 指纹可通过 FRED 检测）
        java.security.Security.insertProviderAt(Conscrypt.newProvider(), 1);
        try {
            log.info("Conscrypt registered, default SSLContext provider = {}", javax.net.ssl.SSLContext.getDefault().getProvider().getName());
        } catch (Exception e) {
            log.warn("读取默认 SSLContext provider 失败: {}", e.getMessage());
        }
        httpClient = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
    }

     // @PostConstruct
     public void crawlAll() throws InterruptedException {
         /**
          * 爬两年期和十年期的剪刀差
          */
         log.info("***************** 开始爬两年期和十年期的剪刀差 ************");
         save10Minus2YearRates();
         // Thread.sleep(500);
         /**
          * 爬取美国十年期国债收益率
          */
         log.info("***************** 开始爬美国十年期国债收益率 ************");
         save10YearTreasure();

         log.info("***************** 开始爬美国十年期国债收益率 ************");
         save2YearTreasure();
         // Thread.sleep(500);
         /**
          * 爬取美国资产负债表
          */
         log.info("***************** 开始爬取美国资产负债表 ************");
         saveTotalAssets();
         log.info("***************** 本次爬取更新结束 ************");
     }

    /**
     * 读取 FRED 请求模板，并将模板中的系列 id（T10Y2Y）替换为指定系列 id。
     */
    private String buildFredParam(String seriesId) throws IOException {
        if (fredParamTemplate == null) {
            ClassPathResource resource = new ClassPathResource(Constant.FRED_SERIES_PARAM_PATH);
            try (InputStream in = resource.getInputStream()) {
                byte[] bytes = new byte[in.available()];
                int read = in.read(bytes);
                fredParamTemplate = new String(bytes, 0, read, StandardCharsets.UTF_8);
            }
        }
        return fredParamTemplate.replace(Constant.FRED_SERIES_PARAM_SID, seriesId);
    }

    /**
     * 从 FRED 图表接口拉取序列数据。
     * 接口：POST https://fred.stlouisfed.org/graph/api/series/?obs=true&sid={seriesId}
     * 返回 JSON 中 observations 为数组，其每个元素是一条序列，序列内是 [时间戳, 值] 的数组。
     */
    private Map<Date, Double> fetchFredSeries(String seriesId) throws IOException {
        String url = Constant.FRED_SERIES_URL + seriesId;
        String param = buildFredParam(seriesId);

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(JSON, param))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("FRED 接口返回异常, HTTP " + response.code());
            }
            String bodyString = response.body().string();
            JSONObject usefulJson = JSONObject.parseObject(bodyString);
            if (!"true".equalsIgnoreCase(usefulJson.getString("status"))) {
                throw new IOException("FRED 接口返回异常: " + bodyString);
            }
            JSONArray realData = usefulJson.getJSONArray("observations");
            Map<Date, Double> dataMap = new LinkedHashMap<>();
            if (realData == null || realData.isEmpty()) {
                return dataMap;
            }
            // 取第一条序列（单一 series 场景）
            JSONArray jsonData = realData.getJSONArray(0);
            for (int i = 0; i < jsonData.size(); i++) {
                JSONArray oneData = jsonData.getJSONArray(i);
                Long timeStamp = oneData.getLong(0);
                BigDecimal percent = oneData.getBigDecimal(1);
                Date time = new Date(timeStamp);
                dataMap.put(time, percent == null ? null : percent.doubleValue());
            }
            return dataMap;
        }
    }

    @GetMapping("/save10Minus2YearRates")
    @Operation(summary = "爬取十年期和两年期国债收益率差值")
    public RequestResult save10Minus2YearRates(){
        try {
            Map<Date, Double> dataMap = fetchFredSeries(Constant.SERIES_TEN_YEAR_MINUS_TWO_YEAR);
            usCrawDataService.saveTenYearTreasureMinus2(dataMap);
            return new RequestResult(ResponseCode.OK, null, "success");
        } catch (IOException e) {
            log.error("Exception: ", e);
            return new RequestResult(ResponseCode.INTERNAL_ERROR, null, e.getMessage());
        }
    }



    @GetMapping("/get10Minus2YearRates")
    @Operation(summary = "获得十年期和两年期国债收益率差值以及十年期和两年期国债")
    public RequestResult get10Minus2YearRates(){
        try {
            JSONObject treasure = usCrawDataService.queryAllTenYearTreasureMinus2();
            return new RequestResult( ResponseCode.OK, treasure, "success");
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Exception: ", e);
            return new RequestResult(ResponseCode.INTERNAL_ERROR, null, "接口访问失败");
        }
    }

    @GetMapping("/getUsTotalAssets")
    @Operation(summary = "查询美联储资产负债表")
    @Hidden
    public RequestResult getUsTotalAssets(){
        return new RequestResult(ResponseCode.OK, null, "暂未实现");
    }


    @GetMapping("/save10YearTreasure")
    @Operation(summary = "爬取美国十年期国债收益率")
    public RequestResult save10YearTreasure(){
        try {
            Map<Date, Double> dataMap = fetchFredSeries(Constant.SERIES_TEN_YEAR_TREASURE);
            usCrawDataService.saveTenYearTreasure(dataMap);
            return new RequestResult(ResponseCode.OK, null, "success");
        } catch (IOException e) {
            log.error("Exception: ", e);
            return new RequestResult(ResponseCode.INTERNAL_ERROR, null, e.getMessage());
        }
    }

    @GetMapping("/save2YearTreasure")
    @Operation(summary = "爬取2年期国债收益率")
    public RequestResult save2YearTreasure(){
        try {
            Map<Date, Double> dataMap = fetchFredSeries(Constant.SERIES_TWO_YEAR_TREASURE);
            usCrawDataService.saveTwoYearTreasure(dataMap);
            return new RequestResult(ResponseCode.OK, null, "success");
        } catch (IOException e) {
            log.error("Exception: ", e);
            return new RequestResult(ResponseCode.INTERNAL_ERROR, null, e.getMessage());
        }
    }

    @GetMapping("/saveTotalAssets")
    @Operation(summary = "爬取美联储资产负债表")
    public RequestResult saveTotalAssets(){
        try {
            Map<Date, Double> dataMap = fetchFredSeries(Constant.SERIES_TOTAL_ASSETS);
            Map<Date, Integer> intMap = new LinkedHashMap<>(dataMap.size());
            dataMap.forEach((key, value) -> intMap.put(key, value == null ? null : value.intValue()));
            usCrawDataService.saveTotalAssets(intMap);
            return new RequestResult(ResponseCode.OK, null, "success");
        } catch (IOException e) {
            log.error("Exception: ", e);
            return new RequestResult(ResponseCode.INTERNAL_ERROR, null, e.getMessage());
        }
    }
}
