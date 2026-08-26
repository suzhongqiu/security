package com.szq.securityanalysis.common.constant;

/**
 * @Author szq
 * @Description TODO
 * @Date 2022/8/18 22:58
 * @Version 1.0.0
 */
public class Constant {

    public static boolean IS_WORK = false;

    public static final String NORMAL_DATE_FORMAT = "yyyy-MM-dd";

    /** FRED 图表数据接口地址，seriesId 通过 URL 参数 sid 传入 */
    public static final String FRED_SERIES_URL = "https://fred.stlouisfed.org/graph/api/series/?obs=true&sid=";

    /** 十年期国债收益率减去两年期国债收益率（10-2 利差） */
    public static final String SERIES_TEN_YEAR_MINUS_TWO_YEAR = "T10Y2Y";

    /** 美国十年期国债收益率 */
    public static final String SERIES_TEN_YEAR_TREASURE = "DGS10";

    /** 美国两年期国债收益率 */
    public static final String SERIES_TWO_YEAR_TREASURE = "DGS2";

    /** 美联储资产负债表 */
    public static final String SERIES_TOTAL_ASSETS = "WALCL";

    /** FRED 图表数据接口请求模板（T10Y2Y），调用时需将其中 T10Y2Y 替换为对应系列 id */
    public static final String FRED_SERIES_PARAM_PATH = "fred/param.json";

    /** FRED 请求模板中的系列 id 占位符，用于替换成实际系列 id */
    public static final String FRED_SERIES_PARAM_SID = "T10Y2Y";

}
