package com.chippay.sdk.test;

import com.chippay.sdk.ApiV1;
import com.chippay.sdk.ApiV2;
import com.chippay.sdk.CsvFileResult;
import com.chippay.sdk.util.Utils;
import com.fasterxml.jackson.databind.JsonNode;
import org.testng.SkipException;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

public class TestApi {

    @Test
    public void TestV1Api() throws Exception{
        Map<String,Object> params = new HashMap<>();

        params.put("username","haha");
        params.put("areaCode","86");
        params.put("phone","18900000001");
        params.put("idCardType","1");
        params.put("idCardNum","430524143201097878");
        params.put("kyc",2);
        params.put("companyOrderNum","NB"+System.currentTimeMillis());
        params.put("coinSign","USDT");
        params.put("coinAmount",20);
        params.put("total",200);
        params.put("orderPayChannel",3);
        params.put("payCoinSign","cny");
        params.put("companyId","12511234561");
        params.put("orderTime",System.currentTimeMillis());
        params.put("orderType",1);
        params.put("signType",1);
        params.put("syncUrl","https://demo.chippaytest.com");
        params.put("asyncUrl","https://demo.chippaytest.com");

        ApiV1 apiV1 = new ApiV1("b7ef76e3b52a9d793d98fd6a3d92d6cf");

        String resp = apiV1.call("https://open-v2.chippaytest.com/cola/order/addOrder",params);

        System.out.println(resp);
    }


    @Test
    public void TestV2Api() throws Exception{
        Map<String,Object> params = new HashMap<>();

        params.put("username","haha");
        params.put("areaCode","86");
        params.put("phone","18900000001");
        params.put("idCardType","1");
        params.put("idCardNum","430524143201097878");
        params.put("kyc",2);
        params.put("companyOrderNum","NB"+System.currentTimeMillis());
        params.put("coinSign","USDT");
        params.put("coinAmount",20);
        params.put("total",200);
        params.put("orderPayChannel",3);
        params.put("payCoinSign","cny");
        params.put("companyId","12511234561");
        params.put("orderTime",System.currentTimeMillis());
        params.put("orderType",1);
        params.put("syncUrl","https://demo.chippaytest.com");
        params.put("asyncUrl","https://demo.chippaytest.com");

        ApiV2 apiV2 = new ApiV2("MIICdwIBADANBgkqhkiG9w0BAQEFAASCAmEwggJdAgEAAoGBAIn9F7FILRwSaEhPtI4JzW3Irpi3PPPbgJ/fAa/HMDG/B1E3PL1izd3Ody7foqpqTSr9X2kBOcCSOcxU3JQlkruakE7wRKNHpTlnrBMD9HLgEEItTvyyzGSPHPJ82Ox+DC7h82wS4T5yZJ6ieUxQ7GXlyzI9yQgU2e0aShTPg20JAgMBAAECgYB9ltz5fbeQ1TAUoHa00DcotH40gJH5YM6ws0fVtHUo0bTXNm8R79tvBXt0LhbfA+E4P2OXLoZhvrTcRGB+dbQVtDcJYwl2bHK3ayMF93OzJz75WlXKm0PhF2rIzUW+jHcoQ95YQTXluFI2oJ47DQ28/2sYi9z1eSmXKl2Ug/g0AQJBAMy37/NAIzAEJ/8F/+WOA26FXMeDiKDw3N2GRj/WbsWJd9osZQwpR+MGfXrWzWXl689S7i6f23sAFawzD9R7J9cCQQCsjfGN93sw/2dBQZs+1t7Y4Y3w/dXrVyadfHCq0YwzVf2k3W4rdvjVcfrBo8AbDmZBJcJzME9j4XZiDWkYF/YfAkAec/pA0DiryuJ8QFM5va9rAHG1yC5J6qqgVXobwvVFc1ad4N7DOVzVO8DsxglV8Cbs92QxEVyf5npS3GGtdQiPAkEAldRirIz50R/UPpuC+9uDgPrJTzp5p3HzO8gz5H8zp9fA+Ii1AtS5WE0yGTXgtx2XuHXbFD4ckXPSYW2Xla4orQJBALhuu6sV7TFFFO6hwER0EdCjbTM0FjtIVbZTXPAL+daDsq3FgDLtVQJytv2TEyJiQT6Wj46i+AWAbp47JRXynKw=");

        String resp = apiV2.call("https://open-v2.chippaytest.com/cola/apiOpen/addOrder",params);

        System.out.println(resp);
    }


    private static final String QUERY_ORDER_RECORD_URL = "https://open-v2.chippaytest.com/cola/apiOpen/merchant/queryOrderRecord";
    // one query per merchant every 60 seconds
    private static final long RATE_LIMIT_MILLIS = 60_000L;

    // page/pageSize are for JSON only, CSV ignores them (pass null)
    private Map<String,Object> orderRecordParams(Integer page, Integer pageSize, String outputType) {
        Map<String,Object> params = new HashMap<>();
        params.put("companyId","12511234561");
        params.put("recordType",1); // 1 express order, 2 merchant P2P order, 3 deposit order, 4 asset flow
        params.put("orderType",1); // recordType 1/2 required, 1 buy, 2 sell
        params.put("startTime","2026-10-01 00:00:00"); // UTC+8, inclusive
        params.put("endTime","2026-10-31 00:00:00"); // UTC+8, exclusive, range 10 minutes to 31 days
        params.put("outputType",outputType); // JSON or CSV
        if (page != null) {
            params.put("page",page);
            params.put("pageSize",pageSize); // 1-500
        }
        return params;
    }

    @Test
    public void TestQueryOrderRecordJson() throws Exception{
        ApiV2 apiV2 = new ApiV2(reconciliationPrivateKey());
        int pageSize = 500;
        for (int page = 1; ; page++) {
            JsonNode resp = Utils.mapper.readTree(apiV2.call(QUERY_ORDER_RECORD_URL, orderRecordParams(page, pageSize, "JSON")));
            if (resp.get("code").asInt() != 200) {
                System.out.println("error " + resp.get("code") + " " + resp.get("msg"));
                return;
            }
            JsonNode data = resp.get("data");
            long totalCount = data.get("totalCount").asLong();
            System.out.println("page " + page + " records " + data.get("records").size() + " totalCount " + totalCount);
            if ((long) page * pageSize >= totalCount) {
                return;
            }
            Thread.sleep(RATE_LIMIT_MILLIS);
        }
    }

    // CSV: one request streams all records (no paging) into a file; callCsvToFile checks #END against the data rows
    @Test
    public void TestQueryOrderRecordCsv() throws Exception{
        ApiV2 apiV2 = new ApiV2(reconciliationPrivateKey());
        Map<String,Object> params = orderRecordParams(null, null, "CSV");
        String filePath = "order_record_" + params.get("recordType") + "_"
                + params.get("startTime").toString().substring(0, 10).replace("-", "") + "_"
                + params.get("endTime").toString().substring(0, 10).replace("-", "") + ".csv";
        CsvFileResult result = apiV2.callCsvToFile(QUERY_ORDER_RECORD_URL, params, filePath);
        if (!result.isCsv()) {
            // errors before streaming starts (params, sign, rate limit 8053, busy 6060...) are returned as JSON
            System.out.println("error " + result.getStatus() + " " + result.getJsonBody());
        } else if (result.isComplete()) {
            System.out.println("complete, saved " + result.getFilePath() + " count " + result.getRowCount());
        } else {
            // #ERROR, no #END (timeout or connection closed) or count mismatch: discard and query again
            System.out.println("incomplete: " + result.getMessage() + ", partial file " + result.getFilePath());
        }
    }

    // PKCS8 base64 passed by -Dchippay.privateKey=..., the public key must be uploaded as "reconciliation query" type;
    // without it the order record tests are skipped so that mvn package still works
    private static String reconciliationPrivateKey() {
        String privateKey = System.getProperty("chippay.privateKey");
        if (privateKey == null || privateKey.isEmpty()) {
            throw new SkipException("set -Dchippay.privateKey to run the order record examples");
        }
        return privateKey;
    }
}
